package com.packwise.climate;

import static org.assertj.core.api.Assertions.assertThat;

import com.packwise.ai.ClimateProfile;
import com.packwise.entity.Destination;
import com.sun.net.httpserver.HttpServer;
import java.io.OutputStream;
import java.lang.reflect.Field;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

/** Climat des dates du voyage : normales pondérées et client Open-Meteo (serveur HTTP local simulé). */
class ClimateServiceTest {

    private HttpServer server;
    private final List<String> requests = new ArrayList<>();

    /** Destination de test : Paris (normales réelles arrondies). */
    static Destination paris() throws Exception {
        Destination d = new Destination();
        set(d, "code", "FR-PAR");
        set(d, "latitude", 48.86);
        set(d, "longitude", 2.35);
        set(d, "climateHigh", "7,8,12,16,20,23,25,25,21,16,11,8");
        set(d, "climateLow", "3,3,5,7,11,14,16,16,13,10,6,3");
        set(d, "climateRainDays", "10,9,10,9,9,8,7,7,8,10,10,11");
        return d;
    }

    private static void set(Object o, String field, Object value) throws Exception {
        Field f = o.getClass().getDeclaredField(field);
        f.setAccessible(true);
        f.set(o, value);
    }

    @AfterEach
    void stop() {
        if (server != null) server.stop(0);
    }

    @Test
    void lesNormalesSontPondereesJourParJour() throws Exception {
        // 7 jours en mars (max 12) + 5 jours en avril (max 16)
        ClimateProfile c = ClimateService.fromNormals(paris(), LocalDate.of(2030, 3, 25), LocalDate.of(2030, 4, 5));
        assertThat(c.days()).isEqualTo(12);
        assertThat(c.avgHigh()).isEqualTo(13.7);           // (7*12 + 5*16) / 12
        assertThat(c.minLow()).isEqualTo(5);
        assertThat(c.rainyDays()).isBetween(3.5, 4.0);       // environ 1 jour sur 3
        assertThat(c.conditions()).contains("froid", "nuits_fraiches", "pluie").doesNotContain("chaud", "gel");
    }

    @Test
    void sansReseauOnUtiliseLesNormales() throws Exception {
        // URL injoignable : le service bascule sur les normales sans lever d'erreur
        ClimateService service = new ClimateService(new OpenMeteoClient(true, "http://127.0.0.1:9", "http://127.0.0.1:9"));
        ClimateProfile c = service.forTrip(paris(), LocalDate.of(2031, 7, 1), LocalDate.of(2031, 7, 7));
        assertThat(c.source()).startsWith("Normales climatiques");
        assertThat(c.avgHigh()).isEqualTo(25.0);
        assertThat(c.conditions()).contains("chaud");
    }

    @Test
    void observationsOpenMeteoDesTroisDernieresAnnees() throws Exception {
        startServer("""
                {"daily":{"time":["d1","d2"],"temperature_2m_max":[30.0,32.0],"temperature_2m_min":[8.0,6.0],"precipitation_sum":[0.0,3.2]}}""");
        String base = "http://127.0.0.1:" + server.getAddress().getPort();
        OpenMeteoClient client = new OpenMeteoClient(true, base, base);
        LocalDate today = LocalDate.of(2026, 11, 26);
        ClimateProfile c = client.climate(31.1, -4.0, LocalDate.of(2027, 4, 10), LocalDate.of(2027, 4, 11), today).orElseThrow();

        assertThat(requests).hasSize(3);                    // 3 années d'archives
        assertThat(requests.get(0)).startsWith("/v1/archive").contains("start_date=2026-04-10");
        assertThat(requests.get(2)).contains("start_date=2024-04-10");
        assertThat(c.avgHigh()).isEqualTo(31.0);
        assertThat(c.minLow()).isEqualTo(6.0);
        assertThat(c.rainyDays()).isEqualTo(1.0);           // 1 jour >= 1 mm par voyage
        assertThat(c.source()).contains("Observations Open-Meteo", "2026, 2025, 2024");
        assertThat(c.conditions()).contains("chaud", "nuits_fraiches");
    }

    @Test
    void previsionsPourUnVoyageProche() throws Exception {
        startServer("""
                {"daily":{"temperature_2m_max":[5.0,3.0,null],"temperature_2m_min":[-1.0,-3.0,null],"precipitation_sum":[0.0,0.0,null]}}""");
        String base = "http://127.0.0.1:" + server.getAddress().getPort();
        LocalDate today = LocalDate.of(2026, 11, 26);
        ClimateProfile c = new OpenMeteoClient(true, base, base)
                .climate(45.9, 6.9, today.plusDays(2), today.plusDays(4), today).orElseThrow();
        assertThat(requests).singleElement().asString().startsWith("/v1/forecast");
        assertThat(c.days()).isEqualTo(2);                  // le jour sans donnée est ignoré
        assertThat(c.conditions()).contains("froid", "gel");
        assertThat(c.source()).startsWith("Prévisions météo Open-Meteo");
    }

    private void startServer(String body) throws Exception {
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/", exchange -> {
            requests.add(exchange.getRequestURI().toString());
            byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
            exchange.sendResponseHeaders(200, bytes.length);
            try (OutputStream os = exchange.getResponseBody()) { os.write(bytes); }
        });
        server.start();
    }
}
