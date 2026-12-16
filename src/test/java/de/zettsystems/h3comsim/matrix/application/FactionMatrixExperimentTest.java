package de.zettsystems.h3comsim.matrix.application;

import de.zettsystems.h3comsim.armybattle.application.DefaultArmyBattleService;
import de.zettsystems.h3comsim.armybattle.application.FactionPresetCatalog;
import de.zettsystems.h3comsim.armybattle.values.StackSpec;
import de.zettsystems.h3comsim.battle.domain.Faction;
import de.zettsystems.h3comsim.battle.domain.SkillChoice;
import de.zettsystems.h3comsim.battle.domain.SolverKind;
import de.zettsystems.h3comsim.battle.domain.Terrain;
import de.zettsystems.h3comsim.matrix.values.FactionArmy;
import de.zettsystems.h3comsim.matrix.values.FactionLeader;
import de.zettsystems.h3comsim.matrix.values.FactionMatrixReport;
import de.zettsystems.h3comsim.matrix.values.FactionMatrixRequest;
import de.zettsystems.h3comsim.matrix.values.FactionPairing;
import de.zettsystems.h3comsim.matrix.values.FactionStanding;
import de.zettsystems.h3comsim.matrix.values.SolverMatrix;
import org.junit.jupiter.api.Test;

import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class FactionMatrixExperimentTest {

    private final FactionMatrixExperiment experiment =
            new FactionMatrixExperiment(new DefaultArmyBattleService(), new FactionPresetCatalog(), 50);

    @Test
    void every_ordered_pairing_and_the_mirror_are_played_per_solver() {
        FactionMatrixRequest request = new FactionMatrixRequest(
                Set.of(Faction.TOWER, Faction.CASTLE, Faction.INFERNO), EnumSet.allOf(SolverKind.class),
                2, 1, FactionLeader.STANDARD, 1, SkillChoice.GAME, false, false, null, null, false);
        AtomicInteger progress = new AtomicInteger();

        FactionMatrixReport report = experiment.run(request, (completed, total) -> progress.accumulateAndGet(completed, Math::max));

        assertThat(progress).hasValue(request.totalSims()).hasValue(3 * 3 * 2 * 2);
        assertThat(report.factions()).containsExactly(Faction.CASTLE, Faction.TOWER, Faction.INFERNO);
        assertThat(report.matrices()).extracting(SolverMatrix::solver)
                .containsExactly(SolverKind.GREEDY, SolverKind.STRATEGIC);
        for (SolverMatrix matrix : report.matrices()) {
            assertThat(matrix.pairings()).hasSize(9);
            for (FactionPairing cell : matrix.pairings()) {
                // Ohne Spiegel beide Rollen, im Spiegel nur eine Folge von Seeds.
                assertThat(cell.sims()).isEqualTo(cell.faction() == cell.opponent() ? 2 : 4);
                assertThat(cell.wins() + cell.losses() + cell.draws()).isEqualTo(cell.sims());
                FactionPairing back = cell(matrix, cell.opponent(), cell.faction());
                if (cell.faction() != cell.opponent()) {
                    assertThat(back.wins()).isEqualTo(cell.losses());
                }
            }
            assertThat(matrix.standings()).extracting(FactionStanding::sims).containsOnly(8);
            assertThat(matrix.standings()).isSortedAccordingTo(
                    (a, b) -> Double.compare(b.winRate(), a.winRate()));
            assertThat(matrix.mirrorSideBias()).isBetween(0.0, 0.5);
        }
    }

    @Test
    void same_seeds_give_same_result_and_options_reach_the_battles() {
        FactionMatrixRequest heroes = new FactionMatrixRequest(Set.of(Faction.RAMPART, Faction.DUNGEON),
                Set.of(SolverKind.STRATEGIC), 3, 1, FactionLeader.STANDARD, 1, SkillChoice.GAME, false, false,
                Terrain.GRASS, null, false);
        FactionMatrixRequest bare = new FactionMatrixRequest(Set.of(Faction.RAMPART, Faction.DUNGEON),
                Set.of(SolverKind.STRATEGIC), 3, 2, FactionLeader.NONE, 1, SkillChoice.GAME, false, true,
                Terrain.GRASS, null, false);

        List<FactionPairing> first = experiment.run(heroes, ProgressListener.NOOP).matrices().getFirst().pairings();
        List<FactionPairing> again = experiment.run(heroes, ProgressListener.NOOP).matrices().getFirst().pairings();
        FactionMatrixReport other = experiment.run(bare, ProgressListener.NOOP);

        assertThat(again).containsExactlyElementsOf(first);
        assertThat(other.weeks()).isEqualTo(2);
        assertThat(other.leader()).isEqualTo(FactionLeader.NONE);
        assertThat(other.equalGold()).isTrue();
        assertThat(other.terrain()).isEqualTo(Terrain.GRASS);
        assertThat(other.matrices().getFirst().pairings()).hasSize(4);
    }

    @Test
    void armies_are_the_weekly_production_unless_equal_gold_tops_them_up() {
        Set<Faction> towns = Set.of(Faction.TOWER, Faction.RAMPART, Faction.STRONGHOLD);
        FactionMatrixRequest weekly = new FactionMatrixRequest(towns, Set.of(SolverKind.GREEDY), 1, 2,
                FactionLeader.NONE, 1, SkillChoice.GAME, false, false, null, null, false);
        FactionMatrixRequest equal = new FactionMatrixRequest(towns, Set.of(SolverKind.GREEDY), 1, 2,
                FactionLeader.NONE, 1, SkillChoice.GAME, false, true, null, null, false);

        List<FactionArmy> plain = experiment.run(weekly, ProgressListener.NOOP).armies();
        List<FactionArmy> topped = experiment.run(equal, ProgressListener.NOOP).armies();

        assertThat(plain).extracting(FactionArmy::faction)
                .containsExactly(Faction.RAMPART, Faction.TOWER, Faction.STRONGHOLD);
        assertThat(plain.getFirst().stacks()).extracting(StackSpec::count).containsExactly(2, 4, 6, 10, 14, 16, 28);
        int budget = plain.stream().mapToInt(FactionArmy::gold).max().orElseThrow();
        assertThat(plain).extracting(FactionArmy::gold).doesNotHaveDuplicates();
        assertThat(topped.get(1)).isEqualTo(plain.get(1));
        assertThat(topped).extracting(FactionArmy::gold)
                .allSatisfy(gold -> assertThat(gold).isBetween(budget - 100, budget));
    }

    @Test
    void mages_level_up_with_machines_on_the_home_terrain_of_the_defender() {
        Set<Faction> towns = Set.of(Faction.TOWER, Faction.FORTRESS);
        FactionMatrixRequest standard = new FactionMatrixRequest(towns, Set.of(SolverKind.STRATEGIC), 4, 1,
                FactionLeader.STANDARD, 1, SkillChoice.GAME, false, false, null, null, false);
        FactionMatrixRequest mages = new FactionMatrixRequest(towns, Set.of(SolverKind.STRATEGIC), 4, 1,
                FactionLeader.MAGE, 8, SkillChoice.GAME, true, false, null, null, true);

        FactionMatrixReport fighters = experiment.run(standard, ProgressListener.NOOP);
        FactionMatrixReport first = experiment.run(mages, ProgressListener.NOOP);
        FactionMatrixReport again = experiment.run(mages, ProgressListener.NOOP);

        assertThat(fighters.armies()).extracting(FactionArmy::hero).containsExactly("Neela", "Tazar");
        assertThat(first.armies()).extracting(FactionArmy::hero).containsExactly("Aine", "Andra");
        assertThat(first.leader()).isEqualTo(FactionLeader.MAGE);
        assertThat(first.heroLevel()).isEqualTo(8);
        assertThat(first.warMachines()).isTrue();
        assertThat(first.homeTerrain()).isTrue();
        // Der Aufstieg würfelt aus dem Seed: derselbe Lauf gibt dasselbe Ergebnis.
        assertThat(again.matrices().getFirst().pairings())
                .containsExactlyElementsOf(first.matrices().getFirst().pairings());
        assertThat(first.matrices().getFirst().pairings())
                .isNotEqualTo(fighters.matrices().getFirst().pairings());
    }

    @Test
    void combat_optimised_level_ups_reach_the_battles() {
        Set<Faction> towns = Set.of(Faction.CASTLE, Faction.STRONGHOLD);
        FactionMatrixRequest game = new FactionMatrixRequest(towns, Set.of(SolverKind.STRATEGIC), 6, 1,
                FactionLeader.STANDARD, 15, SkillChoice.GAME, false, false, null, null, false);
        FactionMatrixRequest combat = new FactionMatrixRequest(towns, Set.of(SolverKind.STRATEGIC), 6, 1,
                FactionLeader.STANDARD, 15, SkillChoice.COMBAT, false, false, null, null, false);

        FactionMatrixReport left = experiment.run(game, ProgressListener.NOOP);
        FactionMatrixReport better = experiment.run(combat, ProgressListener.NOOP);

        assertThat(better.skillChoice()).isEqualTo(SkillChoice.COMBAT);
        assertThat(better.matrices().getFirst().pairings())
                .isNotEqualTo(left.matrices().getFirst().pairings());
    }

    @Test
    void without_heroes_the_armies_have_none() {
        FactionMatrixRequest bare = new FactionMatrixRequest(Set.of(Faction.CASTLE, Faction.INFERNO),
                Set.of(SolverKind.GREEDY), 1, 1, FactionLeader.NONE, 1, SkillChoice.GAME, false, false, null, null,
                false);

        assertThat(experiment.run(bare, ProgressListener.NOOP).armies()).extracting(FactionArmy::hero)
                .containsOnlyNulls();
    }

    @Test
    void parallelism_must_be_a_percentage() {
        DefaultArmyBattleService service = new DefaultArmyBattleService();
        FactionPresetCatalog presets = new FactionPresetCatalog();

        assertThatThrownBy(() -> new FactionMatrixExperiment(service, presets, 0))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new FactionMatrixExperiment(service, presets, 101))
                .isInstanceOf(IllegalArgumentException.class);
    }

    private static FactionPairing cell(SolverMatrix matrix, Faction faction, Faction opponent) {
        return matrix.pairings().stream()
                .filter(p -> p.faction() == faction && p.opponent() == opponent)
                .findFirst().orElseThrow();
    }
}
