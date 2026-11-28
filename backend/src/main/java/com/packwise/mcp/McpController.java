package com.packwise.mcp;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.JsonNodeFactory;
import com.fasterxml.jackson.databind.node.ObjectNode;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import java.util.Map;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Serveur MCP (Model Context Protocol) de PackWise, transport "Streamable HTTP" en mode sans état.
 *
 * Un client MCP (MCP Inspector, Claude Desktop, Claude Code...) envoie des messages JSON-RPC 2.0
 * en POST sur /mcp :
 *  - "initialize"               : négociation de version et des capacités (ici : outils) ;
 *  - "notifications/initialized": notification, réponse 202 sans corps ;
 *  - "tools/list"               : liste des outils et de leur schéma d'entrée ;
 *  - "tools/call"               : exécution d'un outil, résultat sous forme de contenu texte.
 * Le serveur ne pousse jamais de messages (pas de flux SSE) : GET /mcp renvoie 405, ce que la spécification autorise.
 */
// ★ NOTION B7 — Serveur MCP
//   POST /mcp reçoit des messages JSON-RPC : un assistant IA externe peut appeler les 7 outils de PackWise.
@RestController
@RequestMapping("/mcp")
@SecurityRequirements
@Tag(name = "4. Serveur MCP", description = "Point d'entrée JSON-RPC du serveur Model Context Protocol (outils : destinations, activités/Skills, catégories, RAG)")
public class McpController {

    static final List<String> SUPPORTED_VERSIONS = List.of("2025-11-25", "2025-06-18", "2025-03-26");

    private final McpTools tools;
    private final ObjectMapper mapper;

    public McpController(McpTools tools, ObjectMapper mapper) {
        this.tools = tools;
        this.mapper = mapper;
    }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Message JSON-RPC MCP",
            description = "Exemple : {\"jsonrpc\":\"2.0\",\"id\":1,\"method\":\"tools/list\"}. Méthodes : initialize, ping, tools/list, tools/call.")
    @ApiResponse(responseCode = "200", description = "Réponse JSON-RPC")
    @ApiResponse(responseCode = "202", description = "Notification acceptée (pas de corps)")
    public ResponseEntity<?> handle(@RequestBody JsonNode message) {
        String method = message.path("method").asText("");
        JsonNode id = message.get("id");

        // Une notification (sans id) n'attend pas de réponse
        if (id == null || id.isNull()) {
            return ResponseEntity.accepted().build();
        }
        try {
            Object result = switch (method) {
                case "initialize" -> initialize(message.path("params"));
                case "ping" -> Map.of();
                case "tools/list" -> Map.of("tools", tools.definitions());
                case "tools/call" -> callTool(message.path("params"));
                default -> null;
            };
            if (result == null) return ResponseEntity.ok(error(id, -32601, "Méthode inconnue : " + method));
            ObjectNode response = JsonNodeFactory.instance.objectNode();
            response.put("jsonrpc", "2.0");
            response.set("id", id);
            response.set("result", mapper.valueToTree(result));
            return ResponseEntity.ok(response);
        } catch (McpTools.UnknownToolException e) {
            return ResponseEntity.ok(error(id, -32602, e.getMessage()));
        }
    }

    @GetMapping
    @Operation(summary = "Flux SSE (non proposé)", description = "Ce serveur sans état ne propose pas de flux serveur : 405.")
    @ApiResponse(responseCode = "405", description = "Méthode non autorisée")
    public ResponseEntity<Void> stream() {
        return ResponseEntity.status(405).header("Allow", "POST").build();
    }

    private Map<String, Object> initialize(JsonNode params) {
        String requested = params.path("protocolVersion").asText("");
        String version = SUPPORTED_VERSIONS.contains(requested) ? requested : SUPPORTED_VERSIONS.get(1);
        return Map.of(
                "protocolVersion", version,
                "capabilities", Map.of("tools", Map.of("listChanged", false)),
                "serverInfo", Map.of("name", "packwise-mcp", "version", "1.0.0"),
                "instructions", "Outils PackWise : informations sur les destinations, activités (Agent Skills), "
                        + "catégories d'objets, recherche documentaire (RAG) et aperçu d'une valise.");
    }

    /** Les erreurs d'exécution d'un outil sont renvoyées dans le résultat (isError=true), comme le prévoit MCP. */
    private Map<String, Object> callTool(JsonNode params) {
        String name = params.path("name").asText("");
        JsonNode args = params.path("arguments");
        if (args.isMissingNode() || args.isNull()) args = JsonNodeFactory.instance.objectNode();
        try {
            Object value = tools.call(name, args);
            String text = value instanceof String s ? s : mapper.writerWithDefaultPrettyPrinter().writeValueAsString(value);
            return Map.of("content", List.of(Map.of("type", "text", "text", text)), "isError", false);
        } catch (McpTools.UnknownToolException e) {
            throw e;
        } catch (Exception e) {
            return Map.of("content", List.of(Map.of("type", "text", "text", "Erreur : " + e.getMessage())), "isError", true);
        }
    }

    private ObjectNode error(JsonNode id, int code, String message) {
        ObjectNode response = JsonNodeFactory.instance.objectNode();
        response.put("jsonrpc", "2.0");
        response.set("id", id);
        ObjectNode err = response.putObject("error");
        err.put("code", code);
        err.put("message", message);
        return response;
    }
}
