package com.packwise.service;

import com.packwise.ai.ChecklistGenerator;
import com.packwise.ai.GenerationContext;
import com.packwise.ai.llm.LlmClient;
import com.packwise.ai.rag.RagService.ScoredChunk;
import com.packwise.ai.skills.Skill;
import com.packwise.ai.skills.SkillRegistry;
import com.packwise.dto.AdviceDto;
import com.packwise.dto.AdviceDto.Source;
import com.packwise.entity.Trip;
import java.util.ArrayList;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Conseils de voyage (US13 + US15).
 * Récupération (RAG) -> conseils des Skills activés -> synthèse LLM facultative.
 */
@Service
public class AdviceService {

    private static final Logger log = LoggerFactory.getLogger(AdviceService.class);

    private final TripService tripService;
    private final SkillRegistry skills;
    private final ChecklistGenerator generator;
    private final LlmClient llm;

    public AdviceService(TripService tripService, SkillRegistry skills, ChecklistGenerator generator, LlmClient llm) {
        this.tripService = tripService;
        this.skills = skills;
        this.generator = generator;
        this.llm = llm;
    }

    @Transactional(readOnly = true)
    public AdviceDto forTrip(Long tripId) {
        Trip trip = tripService.findOwned(tripId);
        GenerationContext ctx = TripService.contextOf(trip);

        // 1. Récupération des passages pertinents (RAG)
        List<ScoredChunk> chunks = generator.retrieveSources(ctx);
        List<Source> sources = chunks.stream()
                .map(c -> new Source(c.chunk().document(), c.chunk().section(), c.chunk().text(),
                        Math.round(c.score() * 100) / 100.0))
                .toList();

        // 2. Conseils des Skills activés + informations de la destination
        List<Skill> active = skills.activate(ctx.activityCodes());
        List<String> tips = new ArrayList<>();
        tips.add("Climat attendu pendant le voyage : " + ctx.climate().summary() + " (source : " + ctx.climate().source() + ").");
        if (!trip.getDestination().getTips().isBlank()) tips.add(trip.getDestination().getTips());
        active.forEach(s -> tips.addAll(s.tips()));
        List<String> skillNames = active.stream().map(Skill::name).toList();

        // 3. Synthèse par LLM, uniquement si une clé est configurée
        if (!llm.isEnabled()) {
            return new AdviceDto("LOCAL", null, tips, skillNames, sources,
                    "Conseils issus des Skills et passages documentaires retrouvés par le RAG, sans IA générative.");
        }
        try {
            String summary = llm.complete(systemPrompt(active), userPrompt(trip, ctx, sources));
            return new AdviceDto("LLM", summary, tips, skillNames, sources,
                    "Synthèse rédigée par le modèle " + llm.getModel() + " à partir des passages ci-dessous.");
        } catch (Exception e) {
            log.warn("Appel LLM impossible, repli en mode local : {}", e.getMessage());
            return new AdviceDto("LOCAL", null, tips, skillNames, sources,
                    "Le LLM n'a pas répondu : affichage des passages documentaires (mode local).");
        }
    }

    private static String systemPrompt(List<Skill> active) {
        StringBuilder sb = new StringBuilder("""
                Tu es l'assistant de préparation de bagages PackWise. Réponds en français, en 5 conseils courts \
                sous forme de liste. Appuie-toi uniquement sur les passages documentaires fournis et sur les \
                instructions des skills ci-dessous ; cite le document source entre crochets, par exemple [japon.md]. \
                Si une information manque, ne l'invente pas.

                Instructions des skills activés :
                """);
        active.forEach(s -> {
            sb.append("\n### ").append(s.name()).append('\n');
            s.instructions().forEach(i -> sb.append("- ").append(i).append('\n'));
        });
        return sb.toString();
    }

    private static String userPrompt(Trip trip, GenerationContext ctx, List<Source> sources) {
        StringBuilder sb = new StringBuilder();
        sb.append("Voyage : ").append(trip.getTitle()).append(", ").append(ctx.days()).append(" jours, saison : ")
                .append(ctx.season().getLabel()).append(", climat attendu : ").append(ctx.climate().summary()).append(", activités : ")
                .append(String.join(", ", ctx.activityNames())).append(", bagage ").append(ctx.luggageType()).append(".\n\n");
        sb.append("Passages documentaires :\n");
        sources.forEach(s -> sb.append("[").append(s.document()).append(" — ").append(s.section()).append("] ")
                .append(s.excerpt()).append("\n"));
        sb.append("\nDonne les 5 conseils les plus utiles pour préparer la valise de ce voyage.");
        return sb.toString();
    }
}
