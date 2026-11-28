package com.packwise.ai;

import com.packwise.ai.rag.KnowledgeChunk.SuggestedItem;
import com.packwise.ai.rag.RagService;
import com.packwise.ai.rag.RagService.ScoredChunk;
import com.packwise.ai.skills.Skill;
import com.packwise.ai.skills.Skill.SkillItem;
import com.packwise.ai.skills.SkillRegistry;
import com.packwise.entity.ItemSource;
import java.util.*;
import org.springframework.stereotype.Component;

/**
 * Génère la checklist d'un voyage en trois étapes, toutes explicables :
 *  1. Agent Skills : chaque skill activé (essentiels + un par activité) apporte ses objets,
 *     filtrés selon le climat et la durée, avec une quantité calculée.
 *  2. RAG : les passages récupérés pour la destination peuvent suggérer des objets (lignes @objet).
 *  3. Règle de base : adaptateur universel si les prises diffèrent des prises C/E et qu'aucun
 *     document n'en a déjà proposé un.
 * Les doublons (même nom) sont fusionnés en gardant la plus grande quantité.
 */
// ★ NOTION B7 — Génération de la valise
//   Assemble climat + Skills + RAG : chaque objet garde sa source pour être expliqué à l'utilisateur.
@Component
public class ChecklistGenerator {

    /** Nombre maximum de passages RAG utilisés. */
    static final int RAG_TOP_K = 5;
    /** Score cosinus minimal pour qu'un passage soit jugé pertinent. */
    static final double RAG_MIN_SCORE = 0.12;
    /** Au-delà de 7 jours, on compte sur une lessive plutôt que sur plus de vêtements. */
    static final int MAX_DAYS_FOR_CLOTHES = 7;

    private final SkillRegistry skills;
    private final RagService rag;

    public ChecklistGenerator(SkillRegistry skills, RagService rag) {
        this.skills = skills;
        this.rag = rag;
    }

    public record GeneratedItem(String name, String category, int weightGrams, int quantity,
                                ItemSource source, String sourceDetail) {}

    public record GenerationResult(List<GeneratedItem> items, List<Skill> activatedSkills, List<ScoredChunk> sources) {}

    public GenerationResult generate(GenerationContext ctx) {
        // LinkedHashMap : garde l'ordre d'ajout et permet de dédoublonner par nom
        Map<String, GeneratedItem> items = new LinkedHashMap<>();

        // 1. Agent Skills
        List<Skill> active = skills.activate(ctx.activityCodes());
        for (Skill skill : active) {
            for (SkillItem si : skill.items()) {
                if (!matches(si.conditions(), ctx)) continue;
                ItemSource source = skill.alwaysActive() ? ItemSource.BASE : ItemSource.SKILL;
                add(items, new GeneratedItem(si.name(), si.category(), si.weightGrams(),
                        quantity(si.quantityRule(), ctx.days()), source, "skill " + skill.name()));
            }
        }

        // 2. RAG : récupération des passages pertinents pour cette destination
        List<ScoredChunk> sources = retrieveSources(ctx);
        for (ScoredChunk sc : sources) {
            for (SuggestedItem s : sc.chunk().items()) {
                add(items, new GeneratedItem(s.name(), s.category(), s.weightGrams(), s.quantity(),
                        ItemSource.RAG, sc.chunk().document()));
            }
        }

        // 3. Règle de base : adaptateur si nécessaire
        boolean hasAdapter = items.keySet().stream().anyMatch(n -> n.contains("adaptateur"));
        if (!hasAdapter && needsAdapter(ctx.plugType())) {
            add(items, new GeneratedItem("Adaptateur universel", "Électronique", 120, 1,
                    ItemSource.BASE, "prises " + ctx.plugType()));
        }
        return new GenerationResult(new ArrayList<>(items.values()), active, sources);
    }

    /** Passages RAG filtrés : on écarte les documents qui concernent un autre pays. */
    public List<ScoredChunk> retrieveSources(GenerationContext ctx) {
        return rag.retrieve(ctx.ragQuery(), RAG_TOP_K * 2, RAG_MIN_SCORE).stream()
                .filter(sc -> sc.chunk().appliesTo(ctx.countryCode()))
                .limit(RAG_TOP_K)
                .toList();
    }

    /** Les prises françaises / tunisiennes sont de type C et E. */
    static boolean needsAdapter(String plugType) {
        String types = plugType.replaceAll("\\(.*\\)", "");
        return !(types.contains("C") || types.contains("E"));
    }

    /**
     * Une condition est remplie si "toutes", si elle fait partie des conditions climatiques du voyage
     * (chaud, doux, froid, nuits_fraiches, gel, pluie) ou "long" pour 7 jours et plus.
     */
    static boolean matches(List<String> conditions, GenerationContext ctx) {
        Set<String> climate = ctx.climate().conditions();
        for (String c : conditions) {
            if (c.equals("toutes") || climate.contains(c)) return true;
            if (c.equals("long") && ctx.days() >= 7) return true;
        }
        return false;
    }

    /** "2" -> 2 ; "jour" -> 1 par jour (max 7) ; "jour/3" -> 1 pour 3 jours (arrondi supérieur, min 1). */
    static int quantity(String rule, int days) {
        int d = Math.min(days, MAX_DAYS_FOR_CLOTHES);
        if (rule.equals("jour")) return Math.max(1, d);
        if (rule.startsWith("jour/")) {
            int n = Integer.parseInt(rule.substring(5));
            return Math.max(1, (int) Math.ceil(d / (double) n));
        }
        return Integer.parseInt(rule);
    }

    private static void add(Map<String, GeneratedItem> items, GeneratedItem item) {
        items.merge(item.name().toLowerCase(), item,
                (old, neu) -> neu.quantity() > old.quantity() ? neu : old);
    }
}
