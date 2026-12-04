package com.packwise.mcp;

import com.fasterxml.jackson.databind.JsonNode;
import com.packwise.ai.ChecklistGenerator;
import com.packwise.ai.GenerationContext;
import com.packwise.ai.rag.RagService;
import com.packwise.ai.skills.Skill;
import com.packwise.ai.skills.SkillRegistry;
import com.packwise.climate.ClimateService;
import com.packwise.dto.ReferenceDtos.DestinationDto;
import com.packwise.entity.Activity;
import com.packwise.entity.Destination;
import com.packwise.entity.LuggageType;
import com.packwise.entity.Season;
import com.packwise.repository.ActivityRepository;
import com.packwise.repository.CategoryRepository;
import com.packwise.repository.DestinationRepository;
import java.text.Normalizer;
import java.time.LocalDate;
import java.util.*;
import org.springframework.stereotype.Component;

/**
 * Outils exposés par le serveur MCP de PackWise.
 * Chaque outil a un nom, une description, un schéma JSON d'entrée (inputSchema) et une méthode d'exécution.
 * Ils lisent les mêmes données que l'API REST : destinations, activités/Skills, catégories, base RAG.
 */
@Component
public class McpTools {

    /** Définition d'un outil telle que renvoyée par "tools/list". */
    public record ToolDefinition(String name, String description, Map<String, Object> inputSchema) {}

    private final DestinationRepository destinations;
    private final ActivityRepository activities;
    private final CategoryRepository categories;
    private final SkillRegistry skills;
    private final RagService rag;
    private final ChecklistGenerator generator;

    public McpTools(DestinationRepository destinations, ActivityRepository activities, CategoryRepository categories,
                    SkillRegistry skills, RagService rag, ChecklistGenerator generator) {
        this.destinations = destinations;
        this.activities = activities;
        this.categories = categories;
        this.skills = skills;
        this.rag = rag;
        this.generator = generator;
    }

    public List<ToolDefinition> definitions() {
        return List.of(
            new ToolDefinition("list_destinations",
                "Liste les destinations connues de PackWise (code pays, nom, drapeau).",
                schema(Map.of(), List.of())),
            new ToolDefinition("get_destination_info",
                "Informations d'une destination : températures moyennes par saison, type de prise électrique, conseils pratiques.",
                schema(Map.of("country", prop("string", "Code ISO (JP) ou nom du pays (Japon)")), List.of("country"))),
            new ToolDefinition("list_activities",
                "Liste les activités (randonnée, camping, plage, ski, visite culturelle) et l'Agent Skill associé à chacune.",
                schema(Map.of(), List.of())),
            new ToolDefinition("get_activity_skill",
                "Renvoie le contenu complet du SKILL.md d'une activité : instructions, objets recommandés, conseils.",
                schema(Map.of("activity", prop("string", "Code (RANDONNEE) ou nom de l'activité (Randonnée)")), List.of("activity"))),
            new ToolDefinition("list_categories",
                "Liste les catégories d'objets utilisées dans les valises PackWise.",
                schema(Map.of(), List.of())),
            new ToolDefinition("search_travel_knowledge",
                "Recherche dans la base documentaire de PackWise (RAG, similarité TF-IDF) et renvoie les passages les plus pertinents.",
                schema(Map.of("query", prop("string", "Question ou mots-clés, ex. 'prise électrique japon'"),
                              "limit", prop("integer", "Nombre maximum de passages (défaut 3)")), List.of("query"))),
            new ToolDefinition("preview_checklist",
                "Calcule la valise recommandée pour un voyage (Skills + RAG) sans rien enregistrer.",
                schema(Map.of("country", prop("string", "Code ou nom du pays"),
                              "activities", Map.of("type", "array", "items", Map.of("type", "string"), "description", "Codes d'activités, ex. [\"RANDONNEE\"]"),
                              "start_date", prop("string", "Date de départ AAAA-MM-JJ"),
                              "days", prop("integer", "Durée en jours"),
                              "luggage", prop("string", "CABINE ou SOUTE (défaut CABINE)")),
                       List.of("country", "activities", "start_date", "days")))
        );
    }

    /** Exécute un outil. Lève IllegalArgumentException si les arguments sont invalides. */
    public Object call(String name, JsonNode args) {
        return switch (name) {
            case "list_destinations" -> destinations.findAllByOrderByNameAsc().stream()
                    .map(d -> Map.of("code", d.getCode(), "name", d.getName(), "flag", d.getFlag())).toList();
            case "get_destination_info" -> DestinationDto.from(findDestination(text(args, "country")));
            case "list_activities" -> activities.findAll().stream().map(a -> {
                Map<String, Object> m = new LinkedHashMap<>();
                m.put("code", a.getCode());
                m.put("name", a.getName());
                skills.forActivity(a.getCode()).ifPresent(s -> {
                    m.put("skill", s.name());
                    m.put("skillDescription", s.description());
                });
                return m;
            }).toList();
            case "get_activity_skill" -> {
                Activity a = findActivity(text(args, "activity"));
                Skill s = skills.forActivity(a.getCode())
                        .orElseThrow(() -> new IllegalArgumentException("Aucun skill pour " + a.getName()));
                yield s.content();
            }
            case "list_categories" -> categories.findAllByOrderBySortOrderAsc().stream()
                    .map(c -> Map.of("name", c.getName(), "icon", c.getIcon())).toList();
            case "search_travel_knowledge" -> {
                int limit = args.hasNonNull("limit") ? args.get("limit").asInt(3) : 3;
                yield rag.retrieve(text(args, "query"), Math.max(1, Math.min(limit, 10)), 0.05).stream()
                        .map(sc -> Map.of("document", sc.chunk().document(), "section", sc.chunk().section(),
                                "score", Math.round(sc.score() * 100) / 100.0, "text", sc.chunk().text()))
                        .toList();
            }
            case "preview_checklist" -> previewChecklist(args);
            default -> throw new UnknownToolException(name);
        };
    }

    private Object previewChecklist(JsonNode args) {
        Destination d = findDestination(text(args, "country"));
        LocalDate start;
        try {
            start = LocalDate.parse(text(args, "start_date"));
        } catch (Exception e) {
            throw new IllegalArgumentException("start_date doit être au format AAAA-MM-JJ");
        }
        int days = args.path("days").asInt(0);
        if (days < 1) throw new IllegalArgumentException("days doit être supérieur ou égal à 1");
        List<Activity> acts = new ArrayList<>();
        args.path("activities").forEach(n -> acts.add(findActivity(n.asText())));
        if (acts.isEmpty()) throw new IllegalArgumentException("Indiquez au moins une activité");
        LuggageType luggage = "SOUTE".equalsIgnoreCase(args.path("luggage").asText()) ? LuggageType.SOUTE : LuggageType.CABINE;
        Season season = Season.of(start, d.getHemisphere());
        // Outil MCP en lecture seule : normales climatiques (pas d'appel réseau)
        var climate = ClimateService.fromNormals(d, start, start.plusDays(days - 1L));
        var ctx = new GenerationContext(d.getCode(), d.getCountryCode(), d.getName(), d.getPlugType(), season, climate, days,
                acts.stream().map(Activity::getCode).toList(), acts.stream().map(Activity::getName).toList(), luggage);
        var result = generator.generate(ctx);
        int total = result.items().stream().mapToInt(i -> i.weightGrams() * i.quantity()).sum();
        return Map.of(
                "season", season.getLabel(),
                "averageTemperature", ctx.temperature(),
                "climate", climate.summary(),
                "conditions", climate.conditions(),
                "skills", result.activatedSkills().stream().map(Skill::name).toList(),
                "ragSources", result.sources().stream().map(s -> s.chunk().document() + " — " + s.chunk().section()).toList(),
                "totalWeightKg", Math.round(total / 100.0) / 10.0,
                "items", result.items());
    }

    // ------------------------------------------------------------------ utilitaires

    private Destination findDestination(String value) {
        return destinations.findByCodeIgnoreCase(value)
                .or(() -> destinations.findAll().stream().filter(d -> normalize(d.getName()).equals(normalize(value))).findFirst())
                .orElseThrow(() -> new IllegalArgumentException("Destination inconnue : " + value));
    }

    private Activity findActivity(String value) {
        return activities.findByCodeIgnoreCase(value)
                .or(() -> activities.findAll().stream().filter(a -> normalize(a.getName()).equals(normalize(value))).findFirst())
                .orElseThrow(() -> new IllegalArgumentException("Activité inconnue : " + value));
    }

    private static String text(JsonNode args, String field) {
        JsonNode n = args.get(field);
        if (n == null || n.asText().isBlank()) throw new IllegalArgumentException("Argument obligatoire manquant : " + field);
        return n.asText().trim();
    }

    private static String normalize(String s) {
        return Normalizer.normalize(s.toLowerCase(), Normalizer.Form.NFD).replaceAll("\\p{M}", "");
    }

    private static Map<String, Object> prop(String type, String description) {
        return Map.of("type", type, "description", description);
    }

    private static Map<String, Object> schema(Map<String, Object> properties, List<String> required) {
        Map<String, Object> s = new LinkedHashMap<>();
        s.put("type", "object");
        s.put("properties", properties);
        s.put("required", required);
        return s;
    }

    /** Outil demandé inexistant (erreur de protocole JSON-RPC, pas une erreur d'exécution). */
    public static class UnknownToolException extends RuntimeException {
        public UnknownToolException(String name) {
            super("Outil inconnu : " + name);
        }
    }
}
