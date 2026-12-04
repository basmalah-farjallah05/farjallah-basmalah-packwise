package com.packwise.ai.skills;

import java.util.List;

/**
 * Un Agent Skill chargé depuis un fichier skills/&lt;nom&gt;/SKILL.md.
 *
 * @param name         identifiant du skill (frontmatter "name")
 * @param description  quand l'utiliser (frontmatter "description")
 * @param activity     code d'activité déclencheur, ou "*" pour un skill toujours actif
 * @param instructions règles à appliquer (section "## Instructions")
 * @param items        objets recommandés (section "## Objets")
 * @param tips         conseils affichés à l'utilisateur (section "## Conseils")
 * @param content      contenu complet du fichier (exposé via MCP et donné au LLM optionnel)
 */
public record Skill(String name, String description, String activity,
                    List<String> instructions, List<SkillItem> items, List<String> tips, String content) {

    public boolean alwaysActive() {
        return "*".equals(activity);
    }

    /**
     * Ligne de la section Objets : "Nom | Catégorie | Poids (g) | Quantité | Condition".
     * quantityRule : "2", "jour" ou "jour/3" ; conditions : toutes, froid, doux, chaud, long.
     */
    public record SkillItem(String name, String category, int weightGrams, String quantityRule, List<String> conditions) {}
}
