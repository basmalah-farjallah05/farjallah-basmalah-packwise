package com.packwise.ai.skills;

import com.packwise.ai.skills.Skill.SkillItem;
import jakarta.annotation.PostConstruct;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.stereotype.Component;

/**
 * Registre des Agent Skills.
 *
 * Chaque skill est un dossier contenant un fichier SKILL.md (même format que les Agent Skills
 * d'Anthropic : un frontmatter YAML "name" / "description" suivi d'instructions en Markdown).
 * Le registre lit ces fichiers au démarrage, puis {@link #activate} sélectionne
 * uniquement les skills pertinents pour les activités d'un voyage.
 */
// ★ NOTION B7 — Skills (règles de valise en fichiers SKILL.md)
//   Charge les fichiers resources/skills/*/SKILL.md et choisit ceux des activités et types du voyage.
@Component
public class SkillRegistry {

    private static final Logger log = LoggerFactory.getLogger(SkillRegistry.class);

    private final Map<String, Skill> skills = new LinkedHashMap<>();

    @PostConstruct
    void load() throws IOException {
        Resource[] files = new PathMatchingResourcePatternResolver().getResources("classpath*:skills/*/SKILL.md");
        for (Resource file : files) {
            try (InputStream in = file.getInputStream()) {
                Skill skill = parse(new String(in.readAllBytes(), StandardCharsets.UTF_8));
                skills.put(skill.name(), skill);
            }
        }
        log.info("{} Agent Skills chargés : {}", skills.size(), skills.keySet());
    }

    /** Tous les skills (métadonnées + contenu). */
    public Collection<Skill> all() {
        return skills.values();
    }

    public Optional<Skill> byName(String name) {
        return Optional.ofNullable(skills.get(name));
    }

    /** Skill associé à un code d'activité (ex. RANDONNEE -> randonnee). */
    public Optional<Skill> forActivity(String activityCode) {
        return skills.values().stream().filter(s -> s.activity().equalsIgnoreCase(activityCode)).findFirst();
    }

    /** Skills activés pour un voyage : les skills toujours actifs + ceux de chaque activité. */
    public List<Skill> activate(Collection<String> activityCodes) {
        List<Skill> active = new ArrayList<>();
        for (Skill s : skills.values()) {
            if (s.alwaysActive() || activityCodes.stream().anyMatch(code -> code.equalsIgnoreCase(s.activity()))) {
                active.add(s);
            }
        }
        return active;
    }

    /** Analyse un fichier SKILL.md : frontmatter puis sections "## Instructions", "## Objets", "## Conseils". */
    static Skill parse(String content) {
        Map<String, String> meta = new HashMap<>();
        String body = content;
        if (content.startsWith("---")) {
            int end = content.indexOf("---", 3);
            for (String line : content.substring(3, end).split("\\R")) {
                int colon = line.indexOf(':');
                if (colon > 0) {
                    meta.put(line.substring(0, colon).trim(), line.substring(colon + 1).trim().replace("\"", ""));
                }
            }
            body = content.substring(end + 3);
        }

        List<String> instructions = new ArrayList<>();
        List<SkillItem> items = new ArrayList<>();
        List<String> tips = new ArrayList<>();
        String section = "";
        for (String raw : body.split("\\R")) {
            String line = raw.trim();
            if (line.startsWith("## ")) {
                section = line.substring(3).trim().toLowerCase();
            } else if (line.startsWith("- ")) {
                String value = line.substring(2).trim();
                switch (section) {
                    case "instructions" -> instructions.add(value);
                    case "objets" -> items.add(parseItem(value));
                    case "conseils" -> tips.add(value);
                    default -> { }
                }
            }
        }
        return new Skill(meta.getOrDefault("name", "inconnu"), meta.getOrDefault("description", ""),
                meta.getOrDefault("activity", "*"), instructions, items, tips, content);
    }

    private static SkillItem parseItem(String line) {
        String[] p = line.split("\\|");
        if (p.length < 5) throw new IllegalArgumentException("Ligne d'objet invalide dans un SKILL.md : " + line);
        List<String> conditions = Arrays.stream(p[4].split(",")).map(String::trim).map(String::toLowerCase).toList();
        return new SkillItem(p[0].trim(), p[1].trim(), Integer.parseInt(p[2].trim()), p[3].trim(), conditions);
    }
}
