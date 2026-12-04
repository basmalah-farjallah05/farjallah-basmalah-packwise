package com.packwise.ai.rag;

import java.util.List;

/**
 * Morceau ("chunk") d'un document de la base documentaire : une section "## ..." d'un fichier .md.
 *
 * @param document nom du fichier (ex. japon.md)
 * @param title    titre du document (frontmatter)
 * @param country  code pays si le document concerne une destination précise, sinon chaîne vide
 * @param tags     mots-clés du document (frontmatter), utilisés pour l'indexation
 * @param section  titre de la section
 * @param text     texte de la section (sans les lignes @objet)
 * @param items    objets suggérés par la section (lignes "@objet: Nom | Catégorie | Poids | Quantité")
 */
public record KnowledgeChunk(String document, String title, String country, String tags, String section, String text, List<SuggestedItem> items) {

    /** Le passage s'applique-t-il à cette destination ? (documents thématiques : toujours) */
    public boolean appliesTo(String destinationCode) {
        return country.isEmpty() || country.equalsIgnoreCase(destinationCode);
    }

    public record SuggestedItem(String name, String category, int weightGrams, int quantity) {}
}
