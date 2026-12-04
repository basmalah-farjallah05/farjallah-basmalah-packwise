package com.packwise.api;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Tests d'intégration de l'API (Spring complet + H2 + migrations Flyway) :
 * authentification, CRUD Trip et PackingItem, validations, droits d'accès, alternatives, MCP.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
// ★ NOTION B9 — Tests d'intégration de l'API
//   MockMvc envoie de vraies requêtes HTTP à l'API (base H2 en mémoire) et vérifie les codes et le JSON.
class ApiIntegrationTest {

    @Autowired MockMvc mvc;
    @Autowired ObjectMapper json;

    private String register(String email) throws Exception {
        String body = """
                {"name":"Test","email":"%s","password":"MotDePasse1","confirmPassword":"MotDePasse1"}""".formatted(email);
        String res = mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return "Bearer " + json.readTree(res).get("token").asText();
    }

    private static String trip(String start, String end) {
        return """
                {"destinationId":1,"city":"Kyoto","startDate":"%s","endDate":"%s","tripTypes":["AVENTURE","CULTURE"],
                 "luggageType":"CABINE","activityIds":[1,5],"draft":false}""".formatted(start, end);
    }

    @Test
    void routesPriveesRefuseesSansJeton() throws Exception {
        mvc.perform(get("/api/trips")).andExpect(status().isUnauthorized());
    }

    @Test
    void inscriptionRefuseUnEmailDejaUtilise() throws Exception {
        register("double@test.fr");
        mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"X\",\"email\":\"double@test.fr\",\"password\":\"MotDePasse1\",\"confirmPassword\":\"MotDePasse1\"}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Cet email est déjà utilisé"));
    }

    @Test
    void crudCompletDUnVoyage() throws Exception {
        String token = register("crud@test.fr");
        // CREATE : statut Planifié + valise générée
        String created = mvc.perform(post("/api/trips").header("Authorization", token)
                        .contentType(MediaType.APPLICATION_JSON).content(trip("2030-03-10", "2030-03-19")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("PLANIFIE"))
                .andExpect(jsonPath("$.durationDays").value(10))
                .andExpect(jsonPath("$.title").value("Japon – Mars 2030"))
                .andExpect(jsonPath("$.tripTypes", hasSize(2)))
                .andExpect(jsonPath("$.climate.avgHigh").value(14.0))   // normales de mars à Tokyo
                .andExpect(jsonPath("$.climate.source", containsString("Normales climatiques")))
                .andExpect(jsonPath("$.itemCount", greaterThan(10)))
                .andReturn().getResponse().getContentAsString();
        long id = json.readTree(created).get("id").asLong();
        // READ
        mvc.perform(get("/api/trips").header("Authorization", token)).andExpect(jsonPath("$", hasSize(1)));
        mvc.perform(get("/api/trips/" + id).header("Authorization", token)).andExpect(jsonPath("$.city").value("Kyoto"));
        // UPDATE
        mvc.perform(put("/api/trips/" + id).header("Authorization", token).contentType(MediaType.APPLICATION_JSON)
                        .content(trip("2030-03-10", "2030-03-12").replace("Kyoto", "Osaka")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.city").value("Osaka"))
                .andExpect(jsonPath("$.durationDays").value(3));
        // DELETE (objets supprimés en cascade)
        mvc.perform(delete("/api/trips/" + id).header("Authorization", token)).andExpect(status().isNoContent());
        mvc.perform(get("/api/trips/" + id).header("Authorization", token)).andExpect(status().isNotFound());
    }

    @Test
    void validationDesDatesEtDesActivites() throws Exception {
        String token = register("valid@test.fr");
        mvc.perform(post("/api/trips").header("Authorization", token).contentType(MediaType.APPLICATION_JSON)
                        .content(trip("2030-05-10", "2030-05-01").replace("[1,5]", "[]")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.endDate").exists())
                .andExpect(jsonPath("$.fieldErrors.activityIds").value("Choisissez au moins une activité"));
    }

    @Test
    void unVoyageurNePeutPasLireLeVoyageDUnAutre() throws Exception {
        String alice = register("alice@test.fr");
        String bob = register("bob@test.fr");
        String created = mvc.perform(post("/api/trips").header("Authorization", alice)
                        .contentType(MediaType.APPLICATION_JSON).content(trip("2030-06-01", "2030-06-05")))
                .andReturn().getResponse().getContentAsString();
        long id = json.readTree(created).get("id").asLong();
        mvc.perform(get("/api/trips/" + id).header("Authorization", bob)).andExpect(status().isForbidden());
        mvc.perform(delete("/api/trips/" + id).header("Authorization", bob)).andExpect(status().isForbidden());
    }

    @Test
    void crudDesObjetsPoidsMaximumEtAlternatives() throws Exception {
        String token = register("items@test.fr");
        String created = mvc.perform(post("/api/trips").header("Authorization", token)
                        .contentType(MediaType.APPLICATION_JSON).content(trip("2030-03-10", "2030-03-13").replace("CABINE", "SOUTE")))
                .andReturn().getResponse().getContentAsString();
        long tripId = json.readTree(created).get("id").asLong();

        // CREATE manuel
        String item = mvc.perform(post("/api/trips/" + tripId + "/items").header("Authorization", token).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Livre\",\"categoryId\":3,\"quantity\":1,\"weightGrams\":300}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.source").value("MANUAL"))
                .andReturn().getResponse().getContentAsString();
        long itemId = json.readTree(item).get("id").asLong();
        // UPDATE + cocher
        mvc.perform(put("/api/items/" + itemId).header("Authorization", token).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Roman\",\"categoryId\":3,\"quantity\":2,\"weightGrams\":250}"))
                .andExpect(jsonPath("$.name").value("Roman")).andExpect(jsonPath("$.quantity").value(2));
        mvc.perform(patch("/api/items/" + itemId + "/packed").param("value", "true").header("Authorization", token))
                .andExpect(jsonPath("$.packed").value(true));
        // Quantité nulle refusée
        mvc.perform(put("/api/items/" + itemId).header("Authorization", token).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Roman\",\"categoryId\":3,\"quantity\":0,\"weightGrams\":250}"))
                .andExpect(status().isBadRequest());
        // Poids maximum (23 kg en soute) dépassé
        mvc.perform(post("/api/trips/" + tripId + "/items").header("Authorization", token).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Enclume\",\"categoryId\":8,\"quantity\":1,\"weightGrams\":20000}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message", startsWith("Poids maximum dépassé")));

        // Régénération : l'objet manuel est conservé et non dupliqué
        mvc.perform(post("/api/trips/" + tripId + "/generate").header("Authorization", token)).andExpect(status().isOk());
        mvc.perform(get("/api/trips/" + tripId + "/items").header("Authorization", token))
                .andExpect(jsonPath("$[?(@.name == 'Roman')]", hasSize(1)));

        // Objet manquant -> alternatives -> choix
        JsonNode items = json.readTree(mvc.perform(get("/api/trips/" + tripId + "/items").header("Authorization", token))
                .andReturn().getResponse().getContentAsString());
        long lampId = 0;
        for (JsonNode n : items) if (n.get("name").asText().equals("Lampe frontale")) lampId = n.get("id").asLong();
        mvc.perform(patch("/api/items/" + lampId + "/owned").param("value", "false").header("Authorization", token))
                .andExpect(jsonPath("$.owned").value(false));
        mvc.perform(get("/api/trips/" + tripId + "/items").param("missing", "true").header("Authorization", token))
                .andExpect(jsonPath("$", hasSize(1)));
        String alts = mvc.perform(get("/api/items/" + lampId + "/alternatives").header("Authorization", token))
                .andExpect(jsonPath("$", hasSize(3)))
                .andReturn().getResponse().getContentAsString();
        long altId = json.readTree(alts).get(0).get("id").asLong();
        mvc.perform(post("/api/items/" + lampId + "/alternatives/" + altId).header("Authorization", token))
                .andExpect(jsonPath("$.replacedFrom").value("Lampe frontale"))
                .andExpect(jsonPath("$.owned").value(true));

        // DELETE
        mvc.perform(delete("/api/items/" + itemId).header("Authorization", token)).andExpect(status().isNoContent());
    }

    @Test
    void conseilsEnModeLocalSansCleLlm() throws Exception {
        String token = register("advice@test.fr");
        String created = mvc.perform(post("/api/trips").header("Authorization", token)
                        .contentType(MediaType.APPLICATION_JSON).content(trip("2030-03-10", "2030-03-13")))
                .andReturn().getResponse().getContentAsString();
        long id = json.readTree(created).get("id").asLong();
        mvc.perform(get("/api/trips/" + id + "/advice").header("Authorization", token))
                .andExpect(jsonPath("$.mode").value("LOCAL"))
                .andExpect(jsonPath("$.summary").doesNotExist())
                .andExpect(jsonPath("$.skills", hasItems("essentiels", "randonnee", "visite-culturelle")))
                .andExpect(jsonPath("$.sources", not(empty())));
    }

    @Test
    void serveurMcpRepondAuProtocoleJsonRpc() throws Exception {
        mvc.perform(post("/mcp").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"jsonrpc\":\"2.0\",\"id\":1,\"method\":\"initialize\",\"params\":{\"protocolVersion\":\"2025-06-18\"}}"))
                .andExpect(jsonPath("$.result.protocolVersion").value("2025-06-18"))
                .andExpect(jsonPath("$.result.capabilities.tools").exists());
        mvc.perform(post("/mcp").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"jsonrpc\":\"2.0\",\"method\":\"notifications/initialized\"}"))
                .andExpect(status().isAccepted());
        mvc.perform(post("/mcp").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"jsonrpc\":\"2.0\",\"id\":2,\"method\":\"tools/list\"}"))
                .andExpect(jsonPath("$.result.tools[*].name", hasItems("get_destination_info", "list_activities", "list_categories", "search_travel_knowledge")));
        mvc.perform(post("/mcp").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"jsonrpc\":\"2.0\",\"id\":3,\"method\":\"tools/call\",\"params\":{\"name\":\"get_destination_info\",\"arguments\":{\"country\":\"Japon\"}}}"))
                .andExpect(jsonPath("$.result.isError").value(false))
                .andExpect(jsonPath("$.result.content[0].text", containsString("A (100 V)")));
        mvc.perform(post("/mcp").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"jsonrpc\":\"2.0\",\"id\":4,\"method\":\"tools/call\",\"params\":{\"name\":\"get_destination_info\",\"arguments\":{\"country\":\"Atlantide\"}}}"))
                .andExpect(jsonPath("$.result.isError").value(true));
        mvc.perform(post("/mcp").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"jsonrpc\":\"2.0\",\"id\":5,\"method\":\"inconnue\"}"))
                .andExpect(jsonPath("$.error.code").value(-32601));
    }

    @Test
    void swaggerEstAccessible() throws Exception {
        mvc.perform(get("/api-docs")).andExpect(status().isOk()).andExpect(jsonPath("$.info.title").value("PackWise API"));
    }

    @Test
    void destinationsEnrichiesEtPhotoIndisponibleHorsLigne() throws Exception {
        mvc.perform(get("/api/destinations"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(40)))
                .andExpect(jsonPath("$[?(@.code=='FR-PAR')].country").value("France"))
                .andExpect(jsonPath("$[0].climateHigh", hasSize(12)));
        // Photos désactivées dans le profil de test : 204, l'interface affiche l'illustration
        mvc.perform(get("/api/destinations/1/photo")).andExpect(status().isNoContent());
        mvc.perform(get("/api/destinations/999/photo")).andExpect(status().isNotFound());
    }

    @Test
    void auMoinsUnTypeDeVoyageEstObligatoire() throws Exception {
        String token = register("types@test.fr");
        mvc.perform(post("/api/trips").header("Authorization", token).contentType(MediaType.APPLICATION_JSON)
                        .content(trip("2030-05-01", "2030-05-03").replace("[\"AVENTURE\",\"CULTURE\"]", "[]")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.tripTypes").value("Choisissez au moins un type de voyage"));
    }
}
