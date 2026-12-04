package com.packwise.climate;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.packwise.ai.ClimateProfile;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * Client de l'API météo Open-Meteo (https://open-meteo.com) : gratuite, sans clé,
 * données sous licence CC BY 4.0.
 *
 * - Voyage dans les 15 prochains jours : API de prévisions (/v1/forecast).
 * - Voyage plus lointain : API d'archives (/v1/archive, réanalyse ERA5) sur les mêmes dates
 *   des 3 dernières années disponibles, pour obtenir le climat réellement observé à cette période.
 */
@Component
public class OpenMeteoClient {

    static final int FORECAST_DAYS = 15;
    static final int YEARS = 3;
    static final int MAX_DAYS = 60;

    private final boolean enabled;
    private final String forecastUrl;
    private final String archiveUrl;
    private final ObjectMapper json = new ObjectMapper();
    private final HttpClient http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(3)).build();

    public OpenMeteoClient(@Value("${packwise.climate.live-enabled:true}") boolean enabled,
                           @Value("${packwise.climate.forecast-url:https://api.open-meteo.com}") String forecastUrl,
                           @Value("${packwise.climate.archive-url:https://archive-api.open-meteo.com}") String archiveUrl) {
        this.enabled = enabled;
        this.forecastUrl = forecastUrl;
        this.archiveUrl = archiveUrl;
    }

    public boolean isEnabled() {
        return enabled;
    }

    /** Climat réel pour les dates du voyage, ou vide si le voyage est déjà passé. */
    public Optional<ClimateProfile> climate(double lat, double lon, LocalDate start, LocalDate end, LocalDate today)
            throws IOException, InterruptedException {
        if (end.isBefore(start)) return Optional.empty();
        LocalDate last = start.plusDays(Math.min(MAX_DAYS, end.toEpochDay() - start.toEpochDay()));

        // 1. Prévisions : tout le voyage tient dans les 15 prochains jours
        if (!start.isBefore(today) && !last.isAfter(today.plusDays(FORECAST_DAYS))) {
            Daily d = fetch(forecastUrl + "/v1/forecast", lat, lon, start, last);
            return Optional.of(d.toProfile(1, "Prévisions météo Open-Meteo pour les dates du voyage"));
        }

        // 2. Observations des 3 dernières années aux mêmes dates (archives disponibles à J-6)
        int shift = 1;
        while (!last.minusYears(shift).isBefore(today.minusDays(6))) shift++;
        Daily all = new Daily();
        List<String> years = new ArrayList<>();
        for (int k = 0; k < YEARS; k++) {
            int y = shift + k;
            all.addAll(fetch(archiveUrl + "/v1/archive", lat, lon, start.minusYears(y), last.minusYears(y)));
            years.add(String.valueOf(start.minusYears(y).getYear()));
        }
        return Optional.of(all.toProfile(YEARS, "Observations Open-Meteo (ERA5) aux mêmes dates en " + String.join(", ", years)));
    }

    private Daily fetch(String base, double lat, double lon, LocalDate from, LocalDate to)
            throws IOException, InterruptedException {
        String url = String.format(Locale.ROOT,
                "%s?latitude=%.4f&longitude=%.4f&start_date=%s&end_date=%s&daily=temperature_2m_max,temperature_2m_min,precipitation_sum&timezone=auto",
                base, lat, lon, from, to);
        HttpRequest req = HttpRequest.newBuilder(URI.create(url)).timeout(Duration.ofSeconds(5))
                .header("User-Agent", "PackWise/1.0 (projet etudiant)").GET().build();
        HttpResponse<String> res = http.send(req, HttpResponse.BodyHandlers.ofString());
        if (res.statusCode() != 200) throw new IOException("Open-Meteo a répondu " + res.statusCode());
        JsonNode daily = json.readTree(res.body()).path("daily");
        Daily d = new Daily();
        JsonNode max = daily.path("temperature_2m_max"), min = daily.path("temperature_2m_min"), rain = daily.path("precipitation_sum");
        for (int i = 0; i < max.size(); i++) {
            if (max.get(i).isNull() || min.get(i).isNull()) continue;   // jour sans donnée
            d.add(max.get(i).asDouble(), min.get(i).asDouble(), rain.path(i).asDouble(0));
        }
        if (d.highs.isEmpty()) throw new IOException("Open-Meteo : aucune donnée journalière");
        return d;
    }

    /** Valeurs journalières accumulées puis résumées en un ClimateProfile. */
    static class Daily {
        final List<Double> highs = new ArrayList<>();
        final List<Double> lows = new ArrayList<>();
        final List<Double> rains = new ArrayList<>();

        void add(double high, double low, double rain) {
            highs.add(high);
            lows.add(low);
            rains.add(rain);
        }

        void addAll(Daily o) {
            highs.addAll(o.highs);
            lows.addAll(o.lows);
            rains.addAll(o.rains);
        }

        /** years = nombre d'années cumulées : les jours de pluie sont ramenés à un seul voyage. */
        ClimateProfile toProfile(int years, String source) {
            double avgHigh = highs.stream().mapToDouble(Double::doubleValue).average().orElse(0);
            double avgLow = lows.stream().mapToDouble(Double::doubleValue).average().orElse(0);
            double minLow = lows.stream().mapToDouble(Double::doubleValue).min().orElse(0);
            long rainyDays = rains.stream().filter(r -> r >= 1.0).count();   // jour de pluie = au moins 1 mm
            int days = highs.size() / years;
            return new ClimateProfile(ClimateService.round(avgHigh), ClimateService.round(avgLow),
                    ClimateService.round(minLow), ClimateService.round(rainyDays / (double) years), days, source);
        }
    }
}
