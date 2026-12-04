package com.packwise.ai;

import static org.assertj.core.api.Assertions.assertThat;

import com.packwise.ai.skills.Skill;
import com.packwise.ai.skills.SkillRegistry;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Agent Skills : chargement des fichiers SKILL.md et activation selon les activités. */
class SkillRegistryTest {

    private final SkillRegistry registry = new SkillRegistry();

    @BeforeEach
    void setUp() throws Exception {
        TestSupport.load(registry);
    }

    @Test
    void chargeLesDixSkillsAvecLeurFrontmatter() {
        assertThat(registry.all()).extracting(Skill::name)
                .containsExactlyInAnyOrder("essentiels", "randonnee", "camping", "plage", "ski", "visite-culturelle",
                        "type-affaires", "type-culture", "type-detente", "type-famille");
        Skill ski = registry.byName("ski").orElseThrow();
        assertThat(ski.activity()).isEqualTo("SKI");
        assertThat(ski.description()).isNotBlank();
        assertThat(ski.instructions()).isNotEmpty();
        assertThat(ski.items()).extracting(Skill.SkillItem::name).contains("Masque de ski", "Gants de ski");
    }

    @Test
    void activeSeulementLesSkillsDesActivitesPlusLesEssentiels() {
        List<Skill> active = registry.activate(List.of("PLAGE"));
        assertThat(active).extracting(Skill::name).containsExactlyInAnyOrder("essentiels", "plage");
    }
}
