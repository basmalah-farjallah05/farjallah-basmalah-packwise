package com.packwise.ai;

import static org.assertj.core.api.Assertions.assertThat;

import com.packwise.ai.ChecklistGenerator.GeneratedItem;
import com.packwise.ai.ChecklistGenerator.GenerationResult;
import com.packwise.entity.ItemSource;
import com.packwise.entity.LuggageType;
import com.packwise.entity.Season;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Règles de génération de la checklist (Skills + RAG + règle de base). */
class ChecklistGeneratorTest {

    private ChecklistGenerator generator;

    @BeforeEach
    void setUp() throws Exception {
        generator = TestSupport.generator();
    }

    /** Contexte de test : climat centré sur temp (max = temp + 4, min = temp - 4), sans pluie. */
    private static GenerationContext ctx(String code, String name, String plug, int temp, int days, List<String> codes, List<String> names) {
        return ctx(code, name, plug, new ClimateProfile(temp + 4, temp - 4, temp - 6, 0, days, "test"), days, codes, names);
    }

    private static GenerationContext ctx(String code, String name, String plug, ClimateProfile climate, int days, List<String> codes, List<String> names) {
        return new GenerationContext(code, code, name, plug, Season.PRINTEMPS, climate, days, codes, names, LuggageType.CABINE);
    }

    private static Optional<GeneratedItem> find(GenerationResult r, String name) {
        return r.items().stream().filter(i -> i.name().equals(name)).findFirst();
    }

    @Test
    void calculeLesQuantitesSelonLaDuree() {
        assertThat(ChecklistGenerator.quantity("2", 10)).isEqualTo(2);
        assertThat(ChecklistGenerator.quantity("jour", 3)).isEqualTo(3);
        assertThat(ChecklistGenerator.quantity("jour", 15)).isEqualTo(7);   // plafonné à 7 jours
        assertThat(ChecklistGenerator.quantity("jour/2", 5)).isEqualTo(3);  // arrondi supérieur
        assertThat(ChecklistGenerator.quantity("jour/4", 1)).isEqualTo(1);  // jamais 0
    }

    @Test
    void lesObjetsDependentDesActivitesEtDuClimat() {
        GenerationResult chaud = generator.generate(ctx("GR", "Grèce", "C, F (230 V)", 28, 5, List.of("PLAGE"), List.of("Plage")));
        assertThat(find(chaud, "Maillot de bain")).isPresent();
        assertThat(find(chaud, "Short")).isPresent();
        assertThat(find(chaud, "Manteau chaud")).isEmpty();
        assertThat(find(chaud, "Chaussures de randonnée")).isEmpty();

        GenerationResult froid = generator.generate(ctx("CH", "Suisse", "J (230 V)", 1, 5, List.of("SKI"), List.of("Ski")));
        assertThat(find(froid, "Manteau chaud")).isPresent();
        assertThat(find(froid, "Masque de ski")).get().extracting(GeneratedItem::source).isEqualTo(ItemSource.SKILL);
        assertThat(find(froid, "Short")).isEmpty();
    }

    @Test
    void neDupliquePasUnObjetProposeParPlusieursSkills() {
        // "Gourde" est dans essentiels et randonnee, "Lampe frontale" dans randonnee et camping
        GenerationResult r = generator.generate(ctx("FR", "France", "C, E (230 V)", 14, 4,
                List.of("RANDONNEE", "CAMPING"), List.of("Randonnée", "Camping")));
        assertThat(r.items().stream().filter(i -> i.name().equals("Gourde"))).hasSize(1);
        assertThat(r.items().stream().filter(i -> i.name().equals("Lampe frontale"))).hasSize(1);
    }

    @Test
    void ajouteUnAdaptateurQuandLesPrisesDiffèrent() {
        GenerationResult suisse = generator.generate(ctx("CH", "Suisse", "J (230 V)", 9, 4, List.of("RANDONNEE"), List.of("Randonnée")));
        assertThat(suisse.items()).anyMatch(i -> i.name().toLowerCase().contains("adaptateur"));

        GenerationResult france = generator.generate(ctx("FR", "France", "C, E (230 V)", 12, 4, List.of("RANDONNEE"), List.of("Randonnée")));
        assertThat(france.items()).noneMatch(i -> i.name().toLowerCase().contains("adaptateur"));
    }

    @Test
    void leRagAjouteDesObjetsSpecifiquesALaDestination() {
        GenerationResult r = generator.generate(ctx("IS", "Islande", "C, F (230 V)", 4, 6, List.of("RANDONNEE"), List.of("Randonnée")));
        assertThat(r.sources()).isNotEmpty();
        assertThat(r.items()).anyMatch(i -> i.source() == ItemSource.RAG && i.sourceDetail().equals("islande.md"));
        // aucun passage d'un autre pays n'est utilisé
        assertThat(r.sources()).allMatch(s -> s.chunk().appliesTo("IS"));
    }

    @Test
    void desertChaudLeJourEtFroidLaNuit() {
        // Désert : 30 °C le jour, 6 °C la nuit -> short ET pull, mais pas de manteau d'hiver
        ClimateProfile desert = new ClimateProfile(30, 6, 3, 0, 5, "test");
        GenerationResult r = generator.generate(ctx("TN-SUD", "Désert du Sud tunisien", "C, E (230 V)", desert, 5,
                List.of("CAMPING"), List.of("Camping")));
        assertThat(find(r, "Short")).isPresent();
        assertThat(find(r, "Pull")).isPresent();
        assertThat(find(r, "Manteau chaud")).isEmpty();
    }

    @Test
    void laPluieEtLeGelAjoutentDesObjets() {
        ClimateProfile pluvieux = new ClimateProfile(9, 2, -1, 4, 6, "test");
        GenerationResult r = generator.generate(ctx("NO-FJO", "Fjords norvégiens", "C, F (230 V)", pluvieux, 6,
                List.of("RANDONNEE"), List.of("Randonnée")));
        assertThat(find(r, "Parapluie compact")).isPresent();
        assertThat(find(r, "Pantalon de pluie")).isPresent();
        assertThat(find(r, "Gants")).isPresent();

        ClimateProfile sec = new ClimateProfile(25, 15, 12, 0, 6, "test");
        GenerationResult r2 = generator.generate(ctx("GR", "Grèce", "C, F (230 V)", sec, 6, List.of("PLAGE"), List.of("Plage")));
        assertThat(find(r2, "Parapluie compact")).isEmpty();
        assertThat(find(r2, "Gants")).isEmpty();
    }

    @Test
    void lesTypesDeVoyageActiventLeursSkills() {
        GenerationResult r = generator.generate(ctx("FR-PAR", "Paris", "C, E (230 V)", 15, 3,
                List.of("VISITE_CULTURELLE", "TYPE_AFFAIRES", "TYPE_CULTURE"), List.of("Visite culturelle")));
        assertThat(find(r, "Tenue habillée")).isPresent();
        assertThat(find(r, "Foulard couvrant")).isPresent();
        assertThat(r.activatedSkills()).extracting(s -> s.name()).contains("type-affaires", "type-culture");
    }

    @Test
    void sousZeroLesPrecipitationsSontDeLaNeige() {
        ClimateProfile laponie = new ClimateProfile(-9, -17, -20, 3, 7, "test");
        assertThat(laponie.conditions()).contains("neige", "gel", "froid").doesNotContain("pluie");
        GenerationResult r = generator.generate(ctx("FI-LAP", "Laponie", "C, F (230 V)", laponie, 7, List.of("SKI"), List.of("Ski")));
        assertThat(find(r, "Bottes de neige")).isPresent();
        assertThat(find(r, "Parapluie compact")).isEmpty();
    }
}
