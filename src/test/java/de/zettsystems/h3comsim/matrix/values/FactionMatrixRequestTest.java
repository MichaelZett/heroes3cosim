package de.zettsystems.h3comsim.matrix.values;

import de.zettsystems.h3comsim.battle.domain.Faction;
import de.zettsystems.h3comsim.battle.domain.MagicTerrain;
import de.zettsystems.h3comsim.battle.domain.SkillChoice;
import de.zettsystems.h3comsim.battle.domain.SolverKind;
import de.zettsystems.h3comsim.battle.domain.Terrain;
import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class FactionMatrixRequestTest {

    private static final Set<Faction> TWO = Set.of(Faction.CASTLE, Faction.TOWER);
    private static final Set<SolverKind> ONE = Set.of(SolverKind.GREEDY);

    @Test
    void defaults_cover_all_towns_and_both_solvers() {
        FactionMatrixRequest request = new FactionMatrixRequestDto(null, null, null, null, null, null, null, null,
                null, null, null, null).toApplication();

        assertThat(request.factions()).hasSize(9).doesNotContain(Faction.NEUTRAL);
        assertThat(request.solvers()).containsExactlyInAnyOrder(SolverKind.values());
        assertThat(request.seedsPerPair()).isEqualTo(10);
        assertThat(request.weeks()).isOne();
        assertThat(request.leader()).isEqualTo(FactionLeader.STANDARD);
        assertThat(request.heroLevel()).isOne();
        assertThat(request.skillChoice()).isEqualTo(SkillChoice.GAME);
        assertThat(request.warMachines()).isFalse();
        assertThat(request.equalGold()).isFalse();
        assertThat(request.homeTerrain()).isFalse();
        assertThat(request.totalSims()).isEqualTo(81 * 10 * 2);
    }

    @Test
    void given_values_replace_the_defaults() {
        FactionMatrixRequest request = new FactionMatrixRequestDto(TWO, ONE, 4, 3, FactionLeader.MAGE, 12, SkillChoice.COMBAT, true,
                true, Terrain.GRASS, null, false).toApplication();

        assertThat(request.factions()).isEqualTo(TWO);
        assertThat(request.solvers()).isEqualTo(ONE);
        assertThat(request.seedsPerPair()).isEqualTo(4);
        assertThat(request.weeks()).isEqualTo(3);
        assertThat(request.leader()).isEqualTo(FactionLeader.MAGE);
        assertThat(request.heroLevel()).isEqualTo(12);
        assertThat(request.skillChoice()).isEqualTo(SkillChoice.COMBAT);
        assertThat(request.warMachines()).isTrue();
        assertThat(request.equalGold()).isTrue();
        assertThat(request.terrain()).isEqualTo(Terrain.GRASS);
        FactionMatrixRequest home = new FactionMatrixRequestDto(TWO, ONE, 4, 3, FactionLeader.NONE, null, null, false,
                false, null, null, true).toApplication();
        assertThat(home.leader()).isEqualTo(FactionLeader.NONE);
        assertThat(home.homeTerrain()).isTrue();
    }

    @Test
    void invalid_requests_are_rejected() {
        Set<Faction> one = Set.of(Faction.CASTLE);
        Set<Faction> neutral = Set.of(Faction.CASTLE, Faction.NEUTRAL);
        Set<SolverKind> none = Set.of();
        assertThatThrownBy(() -> standard(one, ONE, 1, 1)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> standard(neutral, ONE, 1, 1)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> standard(TWO, none, 1, 1)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> standard(TWO, ONE, 0, 1)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> standard(TWO, ONE, 1, 0)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> terrain(Terrain.WATER, MagicTerrain.MAGIC_PLAINS, false))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void hero_options_need_a_hero_and_a_valid_level() {
        assertThatThrownBy(() -> hero(FactionLeader.STANDARD, 0, false))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> hero(FactionLeader.MAGE, 100, false))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> hero(FactionLeader.NONE, 5, false))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> hero(FactionLeader.NONE, 1, true))
                .isInstanceOf(IllegalArgumentException.class);
        assertThat(hero(FactionLeader.MAGE, 99, true).heroLevel()).isEqualTo(99);
    }

    @Test
    void home_terrain_excludes_a_chosen_terrain() {
        assertThatThrownBy(() -> terrain(Terrain.GRASS, null, true)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> terrain(null, MagicTerrain.CURSED_GROUND, true))
                .isInstanceOf(IllegalArgumentException.class);
        assertThat(terrain(null, null, true).homeTerrain()).isTrue();
    }

    private static FactionMatrixRequest standard(Set<Faction> factions, Set<SolverKind> solvers, int seeds,
                                                 int weeks) {
        return new FactionMatrixRequest(factions, solvers, seeds, weeks, FactionLeader.STANDARD, 1, SkillChoice.GAME, false, false,
                null, null, false);
    }

    private static FactionMatrixRequest hero(FactionLeader leader, int level, boolean machines) {
        return new FactionMatrixRequest(TWO, ONE, 1, 1, leader, level, SkillChoice.GAME, machines, false, null, null, false);
    }

    private static FactionMatrixRequest terrain(@Nullable Terrain terrain, @Nullable MagicTerrain magic,
                                                boolean home) {
        return new FactionMatrixRequest(TWO, ONE, 1, 1, FactionLeader.STANDARD, 1, SkillChoice.GAME, false, false, terrain, magic,
                home);
    }
}
