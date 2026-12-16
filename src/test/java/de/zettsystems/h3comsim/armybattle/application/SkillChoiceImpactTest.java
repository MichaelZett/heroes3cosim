package de.zettsystems.h3comsim.armybattle.application;

import de.zettsystems.h3comsim.armybattle.values.ArmyBattleRequest;
import de.zettsystems.h3comsim.armybattle.values.ArmySpec;
import de.zettsystems.h3comsim.armybattle.values.StackSpec;
import de.zettsystems.h3comsim.battle.domain.BattleResult;
import de.zettsystems.h3comsim.battle.domain.Faction;
import de.zettsystems.h3comsim.battle.domain.Hero;
import de.zettsystems.h3comsim.battle.domain.HeroCatalog;
import de.zettsystems.h3comsim.battle.domain.SkillChoice;
import de.zettsystems.h3comsim.battle.domain.SolverKind;
import de.zettsystems.h3comsim.battle.domain.events.Winner;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.LongAdder;
import java.util.function.Function;

/**
 * Was bringt der kampf-optimierte Aufstieg ({@link SkillChoice#COMBAT})?
 *
 * <p>Spiegel-Duell über den Army-Battle-Endpunkt: dieselbe Wochenproduktion auf beiden Seiten,
 * derselbe Held auf demselben Level, beide steigen zufällig auf; eine Seite nimmt das kampfwirksamere
 * Angebot, die andere wie im Spiel immer das linke. Jeder Seed läuft mit getauschten Rollen, damit
 * beide Seiten jeden Zufallsstrom des Aufstiegs einmal bekommen. Je Standardheld (Kämpfer) und
 * Magier der Fraktion, Level 10 und 20.
 *
 * <p>Aktivieren: {@code .\gradlew.bat test --tests "*SkillChoiceImpactTest" "-Ph3.harness=skill-choice"}.
 * Report unter {@code build/reports/skill-choice.md}.
 */
@EnabledIfSystemProperty(named = "h3.harness", matches = "skill-choice")
// Report-Generator: schreibt einen Bericht und assertiert bewusst nichts.
@SuppressWarnings("java:S2699")
class SkillChoiceImpactTest {

    private static final int SEEDS = 80;

    private static final List<Integer> LEVELS = List.of(10, 20);

    private static final List<Faction> FACTIONS = List.of(
            Faction.CASTLE, Faction.RAMPART, Faction.TOWER, Faction.INFERNO,
            Faction.NECROPOLIS, Faction.DUNGEON, Faction.STRONGHOLD, Faction.FORTRESS,
            Faction.CONFLUX);

    private enum Leader {
        STANDARD(HeroCatalog::defaultFor),
        MAGE(HeroCatalog::mageFor);

        private final Function<Faction, Optional<Hero>> catalog;

        Leader(Function<Faction, Optional<Hero>> catalog) {
            this.catalog = catalog;
        }

        String of(Faction faction) {
            return catalog.apply(faction).orElseThrow().name();
        }
    }

    @Test
    void combat_choice_versus_left_offer() throws Exception {
        DefaultArmyBattleService battles = new DefaultArmyBattleService();
        FactionPresetCatalog presets = new FactionPresetCatalog();
        StringBuilder sb = new StringBuilder(4096);
        sb.append("# Kampf-optimierter Aufstieg gegen das linke Angebot\n\n")
                .append("Spiegel-Duell: dieselbe Armee und derselbe Held auf beiden Seiten, beide zufällig ")
                .append("aufgestiegen; eine Seite wählt kampf-optimiert, die andere wie im Spiel. ")
                .append(SEEDS).append(" Seeds je Fraktion, jeder mit getauschten Rollen. Solver: Strategic.\n\n")
                .append("**Lesart**: Win-Rate der kampf-optimierten Seite über entschiedene Kämpfe, ")
                .append("0.500 = kein Unterschied.\n\n");
        for (Leader leader : Leader.values()) {
            for (int level : LEVELS) {
                Map<Faction, Tally> tallies = new EnumMap<>(Faction.class);
                Tally overall = new Tally();
                try (ExecutorService pool = Executors.newWorkStealingPool()) {
                    for (Faction faction : FACTIONS) {
                        Tally tally = new Tally();
                        tallies.put(faction, tally);
                        List<StackSpec> stacks = presets.byFaction(faction).stacks();
                        String hero = leader.of(faction);
                        for (int s = 0; s < SEEDS; s++) {
                            long seed = faction.ordinal() * 7919L + level * 131L + s;
                            for (boolean combatAttacks : List.of(true, false)) {
                                pool.execute(() -> {
                                    ArmySpec combat = army(stacks, hero, level, SkillChoice.COMBAT);
                                    ArmySpec game = army(stacks, hero, level, SkillChoice.GAME);
                                    ArmyBattleRequest request = combatAttacks
                                            ? new ArmyBattleRequest(combat, game, seed)
                                            : new ArmyBattleRequest(game, combat, seed);
                                    BattleResult result = battles.outcome(request, seed, SolverKind.STRATEGIC);
                                    tally.add(result.winner(), combatAttacks);
                                    overall.add(result.winner(), combatAttacks);
                                });
                            }
                        }
                    }
                }
                sb.append("## ").append(leader == Leader.STANDARD ? "Kämpfer" : "Magier").append(", Level ")
                        .append(level).append("\n\n")
                        .append("| Fraktion | Held | Siege | Niederlagen | Remis | Win-Rate | Sigma |\n")
                        .append("|--|--|--|--|--|--|--|\n");
                for (Faction faction : FACTIONS) {
                    sb.append("| ").append(faction.name()).append(" | ").append(leader.of(faction));
                    tallies.get(faction).row(sb);
                }
                sb.append("| **gesamt** | ");
                overall.row(sb);
                sb.append('\n');
            }
        }
        String report = sb.toString();
        Path reportsDir = Path.of("build", "reports");
        Files.createDirectories(reportsDir);
        Path out = reportsDir.resolve("skill-choice.md");
        Files.writeString(out, report);
        IO.println("Skill-Choice-Report: " + out.toAbsolutePath());
        IO.println(report);
    }

    private static ArmySpec army(List<StackSpec> stacks, String hero, int level, SkillChoice choice) {
        return new ArmySpec(stacks, hero, 0, 0, level, 0, 0, 0, 0, Map.of(), Set.of(), Set.of(), true, false,
                Map.of(), choice);
    }

    private static final class Tally {
        private final LongAdder wins = new LongAdder();
        private final LongAdder losses = new LongAdder();
        private final LongAdder draws = new LongAdder();

        void add(Winner winner, boolean combatAttacks) {
            if (winner == Winner.DRAW) {
                draws.increment();
            } else if ((winner == Winner.ATTACKER) == combatAttacks) {
                wins.increment();
            } else {
                losses.increment();
            }
        }

        void row(StringBuilder sb) {
            long w = wins.sum();
            long l = losses.sum();
            long decided = w + l;
            double rate = decided == 0 ? 0.5 : (double) w / decided;
            double sigma = decided == 0 ? 0 : (w - decided / 2.0) / Math.sqrt(decided / 4.0);
            sb.append(" | ").append(w).append(" | ").append(l).append(" | ").append(draws.sum())
                    .append(" | ").append(String.format(Locale.ROOT, "%.3f", rate))
                    .append(" | ").append(String.format(Locale.ROOT, "%+.2f", sigma)).append(" |\n");
        }
    }
}
