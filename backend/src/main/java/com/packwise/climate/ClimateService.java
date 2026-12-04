package com.packwise.climate;

import com.packwise.ai.ClimateProfile;
import com.packwise.entity.Destination;
import java.time.LocalDate;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/**
 * Calcule le climat d'une destination pour les dates exactes d'un voyage.
 *
 * 1. Données réelles Open-Meteo (gratuit, sans clé) si le serveur a accès à Internet :
 *    prévisions si le voyage commence dans les 15 jours, sinon observations des 3 dernières
 *    années aux mêmes dates.
 * 2. Sinon (hors ligne, délai dépassé...) : normales climatiques mensuelles stockées en base,
 *    pondérées jour par jour sur la période du voyage.
 */
// ★ NOTION B8 — Climat réel des dates du voyage
//   Open-Meteo (prévisions ou observations) si Internet ; sinon normales mensuelles stockées en base.
@Service
public class ClimateService {

    private static final Logger log = LoggerFactory.getLogger(ClimateService.class);
    static final String NORMALS_SOURCE = "Normales climatiques mensuelles (valeurs moyennes intégrées à PackWise)";

    private final OpenMeteoClient openMeteo;
    /** Cache mémoire : on n'interroge pas Open-Meteo deux fois pour la même destination et les mêmes dates. */
    private final Map<String, ClimateProfile> cache = new ConcurrentHashMap<>();

    public ClimateService(OpenMeteoClient openMeteo) {
        this.openMeteo = openMeteo;
    }

    public ClimateProfile forTrip(Destination d, LocalDate start, LocalDate end) {
        String key = d.getCode() + "|" + start + "|" + end;
        ClimateProfile cached = cache.get(key);
        if (cached != null) return cached;
        ClimateProfile result = live(d, start, end).orElseGet(() -> fromNormals(d, start, end));
        cache.put(key, result);
        return result;
    }

    private Optional<ClimateProfile> live(Destination d, LocalDate start, LocalDate end) {
        if (!openMeteo.isEnabled() || d.getLatitude() == null || d.getLongitude() == null) return Optional.empty();
        try {
            return openMeteo.climate(d.getLatitude(), d.getLongitude(), start, end, LocalDate.now());
        } catch (Exception e) {
            // Pas d'accès réseau ou réponse inattendue : on bascule sur les normales
            log.info("Open-Meteo indisponible pour {} ({}), utilisation des normales climatiques", d.getCode(), e.toString());
            return Optional.empty();
        }
    }

    /**
     * Normales mensuelles pondérées par jour : un voyage du 25 mars au 5 avril
     * compte 7 jours de mars et 5 jours d'avril.
     */
    public static ClimateProfile fromNormals(Destination d, LocalDate start, LocalDate end) {
        double sumHigh = 0, sumLow = 0, rain = 0, minLow = Double.MAX_VALUE;
        int days = 0;
        for (LocalDate day = start; !day.isAfter(end) && days < 366; day = day.plusDays(1)) {
            int m = day.getMonthValue();
            sumHigh += d.highOf(m);
            sumLow += d.lowOf(m);
            minLow = Math.min(minLow, d.lowOf(m));
            rain += d.rainDaysOf(m) / (double) day.lengthOfMonth();   // probabilité de pluie ce jour-là
            days++;
        }
        return new ClimateProfile(round(sumHigh / days), round(sumLow / days), minLow, round(rain), days, NORMALS_SOURCE);
    }

    static double round(double v) {
        return Math.round(v * 10) / 10.0;
    }
}
