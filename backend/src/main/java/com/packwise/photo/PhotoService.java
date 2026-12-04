package com.packwise.photo;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.packwise.dto.ReferenceDtos.PhotoDto;
import com.packwise.entity.Destination;
import com.packwise.exception.NotFoundException;
import com.packwise.repository.DestinationRepository;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Photo de couverture d'une destination, trouvée sur Wikimedia Commons (photos sous licence libre).
 *
 * - Recherche par mots-clés (colonne photo_query, ex. « Eiffel Tower Paris »), en privilégiant
 *   les « images remarquables » puis les « images de qualité » de Commons.
 * - On ne garde qu'une photo JPEG horizontale sous licence CC BY, CC BY-SA, CC0 ou domaine public.
 * - Le résultat (URL, auteur, licence) est enregistré en base : une seule recherche par destination.
 * - Sans Internet, aucune photo n'est renvoyée et l'interface affiche l'illustration de secours.
 */
@Service
public class PhotoService {

    private static final Logger log = LoggerFactory.getLogger(PhotoService.class);
    private static final List<String> FILTERS = List.of(
            " incategory:\"Featured_pictures_on_Wikimedia_Commons\"", " incategory:\"Quality_images\"", "");
    private static final Duration RETRY_AFTER_FAILURE = Duration.ofMinutes(10);
    private static final Duration RETRY_AFTER_NOTHING_FOUND = Duration.ofDays(7);

    private final DestinationRepository destinations;
    private final boolean enabled;
    private final String commonsUrl;
    private final ObjectMapper json = new ObjectMapper();
    private final HttpClient http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(3)).build();
    /** Dernier échec réseau par destination : évite de réessayer à chaque affichage. */
    private final Map<Long, Instant> failures = new ConcurrentHashMap<>();

    public PhotoService(DestinationRepository destinations,
                        @Value("${packwise.photos.enabled:true}") boolean enabled,
                        @Value("${packwise.photos.commons-url:https://commons.wikimedia.org}") String commonsUrl) {
        this.destinations = destinations;
        this.enabled = enabled;
        this.commonsUrl = commonsUrl;
    }

    @Transactional
    public Optional<PhotoDto> photoFor(Long destinationId) {
        Destination d = destinations.findById(destinationId).orElseThrow(() -> new NotFoundException("Destination introuvable"));
        if (d.getPhotoUrl() != null) return Optional.of(toDto(d));
        boolean recentlyChecked = d.getPhotoCheckedAt() != null
                && d.getPhotoCheckedAt().isAfter(LocalDateTime.now().minus(RETRY_AFTER_NOTHING_FOUND));
        Instant failed = failures.get(destinationId);
        boolean recentFailure = failed != null && failed.isAfter(Instant.now().minus(RETRY_AFTER_FAILURE));
        if (!enabled || d.getPhotoQuery() == null || recentlyChecked || recentFailure) return Optional.empty();

        try {
            Optional<PhotoDto> found = search(d.getPhotoQuery());
            found.ifPresentOrElse(p -> d.setPhoto(p.url(), p.author(), p.license(), p.sourcePage()),
                    () -> d.setPhoto(null, null, null, null));
            failures.remove(destinationId);
            return found;
        } catch (Exception e) {
            log.info("Wikimedia Commons indisponible pour {} : {}", d.getCode(), e.toString());
            failures.put(destinationId, Instant.now());
            return Optional.empty();
        }
    }

    /** Essaie les filtres du plus exigeant au plus large et renvoie la première photo acceptable. */
    Optional<PhotoDto> search(String query) throws Exception {
        for (String filter : FILTERS) {
            Optional<PhotoDto> photo = firstAcceptable(query(query + filter + " filetype:bitmap"));
            if (photo.isPresent()) return photo;
        }
        return Optional.empty();
    }

    private JsonNode query(String search) throws Exception {
        String url = commonsUrl + "/w/api.php?action=query&format=json&generator=search&gsrnamespace=6&gsrlimit=15"
                + "&prop=imageinfo&iiprop=url%7Cextmetadata%7Csize%7Cmime&iiurlwidth=1280&gsrsearch="
                + URLEncoder.encode(search, StandardCharsets.UTF_8);
        HttpRequest req = HttpRequest.newBuilder(URI.create(url)).timeout(Duration.ofSeconds(6))
                .header("User-Agent", "PackWise/1.0 (projet etudiant ; photos de destinations)").GET().build();
        HttpResponse<String> res = http.send(req, HttpResponse.BodyHandlers.ofString());
        if (res.statusCode() != 200) throw new IllegalStateException("Commons a répondu " + res.statusCode());
        return json.readTree(res.body());
    }

    /** Parcourt les résultats dans l'ordre de pertinence et applique les critères (format, taille, licence). */
    static Optional<PhotoDto> firstAcceptable(JsonNode root) {
        List<JsonNode> pages = new ArrayList<>();
        root.path("query").path("pages").forEach(pages::add);
        pages.sort(Comparator.comparingInt(p -> p.path("index").asInt(Integer.MAX_VALUE)));
        for (JsonNode page : pages) {
            JsonNode info = page.path("imageinfo").path(0);
            JsonNode meta = info.path("extmetadata");
            String license = meta.path("LicenseShortName").path("value").asText("");
            boolean landscape = info.path("width").asInt() > info.path("height").asInt() * 1.15;
            boolean jpeg = "image/jpeg".equals(info.path("mime").asText());
            if (!jpeg || !landscape || info.path("width").asInt() < 1200 || !isFreeLicense(license)) continue;
            String author = stripHtml(meta.path("Artist").path("value").asText("Auteur inconnu"));
            return Optional.of(new PhotoDto(info.path("thumburl").asText(), author, license,
                    info.path("descriptionurl").asText()));
        }
        return Optional.empty();
    }

    static boolean isFreeLicense(String license) {
        String l = license.toLowerCase(Locale.ROOT);
        return l.startsWith("cc by") || l.startsWith("cc0") || l.contains("public domain") || l.startsWith("pd");
    }

    static String stripHtml(String html) {
        String text = html.replaceAll("<[^>]*>", "").replaceAll("\\s+", " ").trim();
        return text.length() > 120 ? text.substring(0, 117) + "..." : text;
    }

    private static PhotoDto toDto(Destination d) {
        return new PhotoDto(d.getPhotoUrl(), d.getPhotoAuthor(), d.getPhotoLicense(), d.getPhotoPage());
    }
}
