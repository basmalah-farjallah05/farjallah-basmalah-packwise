package com.packwise.ai;

import static org.assertj.core.api.Assertions.assertThat;

import com.packwise.ai.rag.RagService;
import com.packwise.ai.rag.RagService.ScoredChunk;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** RAG : indexation TF-IDF de la base documentaire et récupération par similarité cosinus. */
class RagServiceTest {

    private final RagService rag = new RagService();

    @BeforeEach
    void setUp() throws Exception {
        TestSupport.load(rag);
    }

    @Test
    void indexeToutesLesSectionsDesDocuments() {
        assertThat(rag.size()).isGreaterThan(30);
    }

    @Test
    void retrouveLeBonPassagePourUneQuestion() {
        List<ScoredChunk> results = rag.retrieve("prise électrique Japon adaptateur", 3, 0.05);
        assertThat(results).isNotEmpty();
        assertThat(results.get(0).chunk().document()).isEqualTo("japon.md");
        assertThat(results.get(0).chunk().section()).contains("Électricité");
        // Le passage contient une suggestion d'objet (ligne @objet)
        assertThat(results.get(0).chunk().items()).extracting(i -> i.name()).contains("Adaptateur prise type A");
    }

    @Test
    void lesResultatsSontTriesParScoreDecroissant() {
        List<ScoredChunk> results = rag.retrieve("ski altitude soleil neige", 5, 0.0);
        for (int i = 1; i < results.size(); i++) {
            assertThat(results.get(i - 1).score()).isGreaterThanOrEqualTo(results.get(i).score());
        }
    }

    @Test
    void uneRequeteSansRapportNeRenvoieRien() {
        assertThat(rag.retrieve("xyzabc qwerty", 5, 0.05)).isEmpty();
    }
}
