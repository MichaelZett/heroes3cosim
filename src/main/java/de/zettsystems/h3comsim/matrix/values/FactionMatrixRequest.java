package de.zettsystems.h3comsim.matrix.values;

import de.zettsystems.h3comsim.armybattle.values.ArmySpec;
import de.zettsystems.h3comsim.battle.domain.Faction;
import de.zettsystems.h3comsim.battle.domain.MagicTerrain;
import de.zettsystems.h3comsim.battle.domain.SkillChoice;
import de.zettsystems.h3comsim.battle.domain.SolverKind;
import de.zettsystems.h3comsim.battle.domain.Terrain;
import org.jspecify.annotations.Nullable;

import java.util.Set;

/**
 * Eingabe für die Faction-Matrix: die Wochenproduktion jeder gewählten Fraktion kämpft gegen die
 * jeder anderen, in beiden Rollen und mit {@code seedsPerPair} Seeds je Rolle, einmal je Solver.
 * {@code weeks} vervielfacht die Wochenproduktion; {@code leader} wählt, wer jede Armee führt. Über
 * Level 1 steigt der Held zufällig nach den Regeln des Spiels auf ({@code heroLevel}), dabei nimmt
 * er das linke Angebot wie im Spiel oder das kampfwirksamere ({@code skillChoice}); mit
 * {@code warMachines} bringt er Ballista, Munitionswagen und Sanitätszelt mit. Mit {@code equalGold}
 * wird jede Armee auf den Goldwert der teuersten gewählten Wochenproduktion aufgestockt. Gekämpft
 * wird auf {@code terrain}, oder mit {@code homeTerrain} auf dem Heimatgelände des Verteidigers.
 */
public record FactionMatrixRequest(
        Set<Faction> factions,
        Set<SolverKind> solvers,
        int seedsPerPair,
        int weeks,
        FactionLeader leader,
        int heroLevel,
        SkillChoice skillChoice,
        boolean warMachines,
        boolean equalGold,
        @Nullable Terrain terrain,
        @Nullable MagicTerrain magicTerrain,
        boolean homeTerrain
) {
    public FactionMatrixRequest {
        if (factions.size() < 2 || factions.contains(Faction.NEUTRAL)) {
            throw new IllegalArgumentException("factions must name at least two towns, was " + factions);
        }
        if (solvers.isEmpty()) {
            throw new IllegalArgumentException("solvers must not be empty");
        }
        if (seedsPerPair < 1) {
            throw new IllegalArgumentException("seedsPerPair must be >= 1, was " + seedsPerPair);
        }
        if (weeks < 1) {
            throw new IllegalArgumentException("weeks must be >= 1, was " + weeks);
        }
        if (heroLevel < 1 || heroLevel > ArmySpec.MAX_HERO_LEVEL) {
            throw new IllegalArgumentException("heroLevel must be 1.." + ArmySpec.MAX_HERO_LEVEL + ", was " + heroLevel);
        }
        if (leader == FactionLeader.NONE && (heroLevel > 1 || warMachines)) {
            throw new IllegalArgumentException("Hero level and war machines need a hero");
        }
        if (terrain == Terrain.WATER && magicTerrain != null) {
            throw new IllegalArgumentException("There is no magical terrain at sea");
        }
        if (homeTerrain && (terrain != null || magicTerrain != null)) {
            throw new IllegalArgumentException("The home terrain of the defender excludes a chosen terrain");
        }
        factions = Set.copyOf(factions);
        solvers = Set.copyOf(solvers);
    }

    /** Einzelsimulationen des ganzen Laufs: jede geordnete Paarung samt Spiegel, je Seed und Solver. */
    public int totalSims() {
        return factions.size() * factions.size() * seedsPerPair * solvers.size();
    }
}
