package de.zettsystems.h3comsim.matrix.values;

import de.zettsystems.h3comsim.armybattle.values.ArmySpec;
import de.zettsystems.h3comsim.battle.domain.Faction;
import de.zettsystems.h3comsim.battle.domain.MagicTerrain;
import de.zettsystems.h3comsim.battle.domain.SkillChoice;
import de.zettsystems.h3comsim.battle.domain.SolverKind;
import de.zettsystems.h3comsim.battle.domain.Terrain;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import org.jspecify.annotations.Nullable;

import java.util.Arrays;
import java.util.EnumSet;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Request-DTO für {@code POST /api/experiments/faction-matrix}. Alle Felder sind optional —
 * werden Defaults eingesetzt, wenn nicht gesetzt.
 */
@Schema(description = "Konfiguration einer Faction-Matrix. Alle Felder sind optional; nicht gesetzte Felder fallen auf Defaults.")
public record FactionMatrixRequestDto(
        @Schema(description = "Teilnehmende Fraktionen (mindestens zwei, ohne NEUTRAL). Default: alle neun Städte.",
                example = "[\"CASTLE\", \"TOWER\", \"INFERNO\"]", nullable = true)
        @Nullable @Size(min = 2) Set<Faction> factions,

        @Schema(description = "Solver, mit denen die Matrix gerechnet wird; jeder führt beide Seiten. Default: beide.",
                example = "[\"STRATEGIC\"]", nullable = true)
        @Nullable @Size(min = 1) Set<SolverKind> solvers,

        @Schema(description = "Seeds je geordneter Paarung; mit beiden Rollen kämpft jedes Fraktionspaar doppelt so oft.",
                example = "10", minimum = "1", maximum = "100", defaultValue = "10", nullable = true)
        @Nullable @Min(1) @Max(100) Integer seedsPerPair,

        @Schema(description = "Wochen Produktion je Armee (Vielfaches der Wochenproduktion aus den Presets).",
                example = "1", minimum = "1", maximum = "20", defaultValue = "1", nullable = true)
        @Nullable @Min(1) @Max(20) Integer weeks,

        @Schema(description = "Wer jede Armee führt. Default: STANDARD, der Standardheld der Fraktion wie im Army-Battle.",
                example = "MAGE", defaultValue = "STANDARD", nullable = true)
        @Nullable FactionLeader leader,

        @Schema(description = "Level der Helden. Über 1 steigen sie zufällig nach den Regeln des Spiels auf "
                + "(Primärwerte, Fertigkeiten, Zauber aus der Magiergilde), gewürfelt je Kampf aus dessen Seed. "
                + "Nur mit Helden.", example = "10", minimum = "1", maximum = "99", defaultValue = "1",
                nullable = true)
        @Nullable @Min(1) @Max(ArmySpec.MAX_HERO_LEVEL) Integer heroLevel,

        @Schema(description = "Wahl beim Aufstieg über Level 1: GAME das linke Angebot wie im Spiel, COMBAT das "
                + "kampfwirksamere der zwei Angebote. Default: GAME.", example = "COMBAT", defaultValue = "GAME",
                nullable = true)
        @Nullable SkillChoice skillChoice,

        @Schema(description = "Jeder Held bringt Ballista, Munitionswagen und Sanitätszelt mit. Nur mit Helden. "
                + "Default: aus.", example = "true", defaultValue = "false", nullable = true)
        @Nullable Boolean warMachines,

        @Schema(description = "Jede Armee auf den Goldwert der teuersten gewählten Wochenproduktion aufstocken, "
                + "Zusammensetzung beibehalten. Default: aus, jede Armee ist ihre Wochenproduktion.",
                example = "false", defaultValue = "false", nullable = true)
        @Nullable Boolean equalGold,

        @Schema(description = "Grundgelände wie im Army-Battle; bei null ein Feld ohne Gelände.",
                example = "GRASS", nullable = true)
        @Nullable Terrain terrain,

        @Schema(description = "Magisches Gelände wie im Army-Battle, sonst null. Nicht auf Wasser.",
                example = "MAGIC_PLAINS", nullable = true)
        @Nullable MagicTerrain magicTerrain,

        @Schema(description = "Jeder Kampf auf dem Heimatgelände des Verteidigers; schließt terrain und "
                + "magicTerrain aus. Default: aus.", example = "true", defaultValue = "false", nullable = true)
        @Nullable Boolean homeTerrain
) {
    public FactionMatrixRequest toApplication() {
        return new FactionMatrixRequest(
                factions != null ? factions : towns(),
                solvers != null ? solvers : EnumSet.allOf(SolverKind.class),
                seedsPerPair != null ? seedsPerPair : 10,
                weeks != null ? weeks : 1,
                leader != null ? leader : FactionLeader.STANDARD,
                heroLevel != null ? heroLevel : 1,
                skillChoice != null ? skillChoice : SkillChoice.GAME,
                Boolean.TRUE.equals(warMachines),
                Boolean.TRUE.equals(equalGold),
                terrain,
                magicTerrain,
                Boolean.TRUE.equals(homeTerrain));
    }

    private static Set<Faction> towns() {
        return Arrays.stream(Faction.values())
                .filter(f -> f != Faction.NEUTRAL)
                .collect(Collectors.toUnmodifiableSet());
    }
}
