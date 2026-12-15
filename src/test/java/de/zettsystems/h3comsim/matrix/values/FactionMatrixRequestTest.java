package de.zettsystems.h3comsim.matrix.values;

import de.zettsystems.h3comsim.battle.domain.Faction;
import de.zettsystems.h3comsim.battle.domain.MagicTerrain;
import de.zettsystems.h3comsim.battle.domain.SolverKind;
import de.zettsystems.h3comsim.battle.domain.Terrain;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class FactionMatrixRequestTest {

    private static final Set<Faction> TWO = Set.of(Faction.CASTLE, Faction.TOWER);
    private static final Set<SolverKind> ONE = Set.of(SolverKind.GREEDY);

    @Test
    void defaults_cover_all_towns_and_both_solvers() {
        FactionMatrixRequest request = new FactionMatrixRequestDto(null, null, null, null, null, null, null, null)
                .toApplication();

        assertThat(request.factions()).hasSize(9).doesNotContain(Faction.NEUTRAL);
        assertThat(request.solvers()).containsExactlyInAnyOrder(SolverKind.values());
        assertThat(request.seedsPerPair()).isEqualTo(10);
        assertThat(request.weeks()).isOne();
        assertThat(request.heroes()).isTrue();
        assertThat(request.equalGold()).isFalse();
        assertThat(request.totalSims()).isEqualTo(81 * 10 * 2);
    }

    @Test
    void given_values_replace_the_defaults() {
        FactionMatrixRequest request = new FactionMatrixRequestDto(TWO, ONE, 4, 3, false, true, Terrain.GRASS,
                null).toApplication();

        assertThat(request.factions()).isEqualTo(TWO);
        assertThat(request.solvers()).isEqualTo(ONE);
        assertThat(request.seedsPerPair()).isEqualTo(4);
        assertThat(request.weeks()).isEqualTo(3);
        assertThat(request.heroes()).isFalse();
        assertThat(request.equalGold()).isTrue();
        assertThat(request.terrain()).isEqualTo(Terrain.GRASS);
        FactionMatrixRequest plain = new FactionMatrixRequestDto(TWO, ONE, 4, 3, true, false, null, null)
                .toApplication();
        assertThat(plain.heroes()).isTrue();
        assertThat(plain.equalGold()).isFalse();
    }

    @Test
    void invalid_requests_are_rejected() {
        Set<Faction> one = Set.of(Faction.CASTLE);
        Set<Faction> neutral = Set.of(Faction.CASTLE, Faction.NEUTRAL);
        Set<SolverKind> none = Set.of();
        assertThatThrownBy(() -> new FactionMatrixRequest(one, ONE, 1, 1, true, false, null, null))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new FactionMatrixRequest(neutral, ONE, 1, 1, true, false, null, null))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new FactionMatrixRequest(TWO, none, 1, 1, true, false, null, null))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new FactionMatrixRequest(TWO, ONE, 0, 1, true, false, null, null))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new FactionMatrixRequest(TWO, ONE, 1, 0, true, false, null, null))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new FactionMatrixRequest(TWO, ONE, 1, 1, true, false, Terrain.WATER,
                MagicTerrain.MAGIC_PLAINS)).isInstanceOf(IllegalArgumentException.class);
    }
}
