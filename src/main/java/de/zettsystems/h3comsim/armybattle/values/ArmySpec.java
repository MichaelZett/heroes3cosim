package de.zettsystems.h3comsim.armybattle.values;

import de.zettsystems.h3comsim.battle.domain.Artifact;
import de.zettsystems.h3comsim.battle.domain.ArtifactSlot;
import de.zettsystems.h3comsim.battle.domain.SecondarySkill;
import de.zettsystems.h3comsim.battle.domain.SkillChoice;
import de.zettsystems.h3comsim.battle.domain.SkillLevel;
import de.zettsystems.h3comsim.battle.domain.Spell;
import de.zettsystems.h3comsim.battle.domain.WarMachine;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.jspecify.annotations.Nullable;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Schema(description = "Armee einer Seite: 1..7 Stacks. Reihenfolge in der Liste entspricht dem Slot-Index 0..6.")
public record ArmySpec(
        @Schema(description = "Stack-Slots dieser Seite", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull @Valid @Size(min = 1, max = 7) List<StackSpec> stacks,

        @Schema(description = """
                Held, exakter Name aus `/api/heroes` (z.B. `Crag Hack`). Sein Attack- und
                Defense-Wert wird auf jede Kreatur dieser Armee addiert. Bei null führt der
                Standardheld der Fraktion, die den größten Goldwert der Armee stellt.
                """, example = "Crag Hack", nullable = true)
        @Nullable String heroName,

        @Schema(description = """
                Gesammeltes Glück des Helden aus Gebäuden und Abenteuer-Orten, 0..3 (Artefakte
                über `artifacts`). Addiert sich zur Luck-Fertigkeit; das Armee-Glück wird auf 0..3
                gekappt. Fehlt das Feld oder ist es null, gilt 0.
                """, example = "1", minimum = "0", maximum = "3", nullable = true)
        @Min(0) @Max(3) @Nullable Integer luckBonus,

        @Schema(description = """
                Gesammelte Moral des Helden aus Gebäuden und Abenteuer-Orten, -3..+3.
                Addiert sich zum Moral-Rating der Armee. Fehlt das Feld oder ist es null, gilt 0.
                """, example = "0", minimum = "-3", maximum = "3", nullable = true)
        @Min(-3) @Max(3) @Nullable Integer moraleBonus,

        @Schema(description = """
                Level des Helden, 1..99. Wirkt über die Spezialität: Kreatur-Spezialisten +5 %
                Attack/Defense je angefangene Spanne von (Stufe der Kreatur) Leveln,
                Fertigkeits-Spezialisten +5 % je Level auf den Effekt. Fehlt das Feld, gilt 1.
                """, example = "10", minimum = "1", maximum = "99", nullable = true)
        @Min(1) @Max(MAX_HERO_LEVEL) @Nullable Integer heroLevel,

        @Schema(description = """
                Zusätzliche Attack-Punkte des Helden (Level-Aufstiege), 0..99. Werden wie
                der Grundwert auf jede Kreatur addiert. Fehlt das Feld, gilt 0.
                """, example = "3", minimum = "0", maximum = "99", nullable = true)
        @Min(0) @Max(99) @Nullable Integer attackBonus,

        @Schema(description = "Zusätzliche Defense-Punkte des Helden, analog zu `attackBonus`.",
                example = "2", minimum = "0", maximum = "99", nullable = true)
        @Min(0) @Max(99) @Nullable Integer defenseBonus,

        @Schema(description = """
                Zusätzliche Power-Punkte des Helden, 0..99. Power ist die Spell Power: sie bestimmt
                Schaden und Dauer seiner Zauber. Fehlt das Feld, gilt 0.
                """, example = "2", minimum = "0", maximum = "99", nullable = true)
        @Min(0) @Max(99) @Nullable Integer powerBonus,

        @Schema(description = """
                Zusätzliche Knowledge-Punkte des Helden, 0..99. Jeder Punkt gibt 10 Mana
                (Intelligence hebt das). Fehlt das Feld, gilt 0.
                """, example = "2", minimum = "0", maximum = "99", nullable = true)
        @Min(0) @Max(99) @Nullable Integer knowledgeBonus,

        @Schema(description = """
                Gelernte oder verbesserte Sekundärfertigkeiten, zusätzlich zu den Startfertigkeiten.
                Eine Startfertigkeit lässt sich nur heben, nicht senken; insgesamt höchstens acht.
                """, example = "{\"OFFENSE\": \"EXPERT\"}", nullable = true)
        @Nullable Map<SecondarySkill, SkillLevel> skills,

        @Schema(description = """
                Kriegsmaschinen des Helden: Ballista, Munitionswagen, Sanitätszelt (je höchstens
                eine). Sie stehen nicht auf dem Feld und lassen sich nicht angreifen.
                """, example = "[\"BALLISTA\", \"FIRST_AID_TENT\"]", nullable = true)
        @Nullable Set<WarMachine> warMachines,

        @Schema(description = """
                Zauberbuch des Helden: die Kampfzauber, die er kennt. Ohne Wisdom bis Stufe 2,
                mit Basic/Advanced/Expert Wisdom bis Stufe 3/4/5. Er wirkt einen pro Runde,
                solange das Mana reicht.
                """, example = "[\"MAGIC_ARROW\", \"BLESS\"]", nullable = true)
        @Nullable Set<Spell> spells,

        @Schema(description = """
                Zufälliger Aufstieg: der Held steigt vom Katalog-Stand aus nach den Regeln des Spiels
                bis `heroLevel` auf — Primärwerte nach den Chancen seiner Klasse, Sekundärfertigkeiten
                nach den Angeboten beim Aufstieg (immer das linke, wie bei Helden, die über Level 1
                beginnen), Zauber aus der Magiergilde seiner Fraktion (Stufe 1, ab Level 2 Stufe 2,
                darüber nach Wisdom), auch Abenteuerzauber ohne Wirkung im Kampf. Gewürfelt wird aus
                dem Seed der Schlacht. Die übrigen Aufbau-Felder kommen obendrauf.
                """, example = "true", nullable = true)
        @Nullable Boolean randomGrowth,

        @Schema(description = """
                Armee ohne Helden: neutrale Monster, Garnison einer Stadt. Dann gibt es kein Glück
                (SoD), keine Zauber, kein Tactics, keine Kriegsmaschinen und keine gesammelten Boni;
                die Moral aus der Zusammenstellung wirkt. Schließt `heroName` aus; die übrigen
                Helden-Felder werden ignoriert. Eine Stadt greift nur ein Held an.
                """, example = "false", nullable = true)
        @Nullable Boolean withoutHero,

        @Schema(description = """
                Artefakte des Helden je Platz, wie im Heldenfenster (Katalog: `/api/artifacts`).
                Jedes Artefakt muss auf einen Platz seiner Art, ein Kombi-Artefakt braucht freie
                Plätze für seine übrigen Teile; jedes Artefakt höchstens einmal. Primärwerte,
                Glück und Moral kommen auf den Helden und die übrigen Aufbau-Felder obendrauf.
                """, example = "{\"RIGHT_HAND\": \"SWORD_OF_HELLFIRE\", \"MISC_1\": \"CLOVER_OF_FORTUNE\"}",
                nullable = true)
        @Nullable Map<ArtifactSlot, Artifact> artifacts,

        @Schema(description = """
                Wahl beim zufälligen Aufstieg (`randomGrowth`): GAME immer das linke Angebot wie im
                Spiel, COMBAT von den zwei Angeboten das kampfwirksamere für diese Armee (Archery nur
                mit Schützen, Magie nur mit Zauberbuch, Artillery und First Aid nur mit der Maschine).
                Fehlt das Feld, gilt GAME.
                """, example = "COMBAT", nullable = true)
        @Nullable SkillChoice skillChoice) {

    /** Obergrenze des Simulators, kein Spielwert — Kreatur-Boni wachsen linear weiter. */
    public static final int MAX_HERO_LEVEL = 99;

    public ArmySpec {
        stacks = List.copyOf(stacks);
        luckBonus = Objects.requireNonNullElse(luckBonus, 0);
        moraleBonus = Objects.requireNonNullElse(moraleBonus, 0);
        heroLevel = Objects.requireNonNullElse(heroLevel, 1);
        attackBonus = Objects.requireNonNullElse(attackBonus, 0);
        defenseBonus = Objects.requireNonNullElse(defenseBonus, 0);
        powerBonus = Objects.requireNonNullElse(powerBonus, 0);
        knowledgeBonus = Objects.requireNonNullElse(knowledgeBonus, 0);
        // Ein JSON-Eintrag mit null als Stufe bedeutet „nichts gelernt", kein Fehler.
        skills = skills == null ? Map.of() : skills.entrySet().stream()
                .filter(e -> e.getKey() != null && e.getValue() != null)
                .collect(Collectors.toUnmodifiableMap(Map.Entry::getKey, Map.Entry::getValue));
        warMachines = warMachines == null ? Set.of() : warMachines.stream()
                .filter(Objects::nonNull)
                .collect(Collectors.toUnmodifiableSet());
        randomGrowth = Objects.requireNonNullElse(randomGrowth, false);
        withoutHero = Objects.requireNonNullElse(withoutHero, false);
        spells = spells == null ? Set.of() : spells.stream()
                .filter(Objects::nonNull)
                .collect(Collectors.toUnmodifiableSet());
        // Ein Platz mit null ist leer, kein Fehler.
        artifacts = artifacts == null ? Map.of() : artifacts.entrySet().stream()
                .filter(e -> e.getKey() != null && e.getValue() != null)
                .collect(Collectors.toUnmodifiableMap(Map.Entry::getKey, Map.Entry::getValue));
        skillChoice = Objects.requireNonNullElse(skillChoice, SkillChoice.GAME);
    }

    /** Armee mit Artefakten, Aufstieg wie im Spiel. */
    @SuppressWarnings("java:S107")
    public ArmySpec(List<StackSpec> stacks, @Nullable String heroName, @Nullable Integer luckBonus,
                    @Nullable Integer moraleBonus, @Nullable Integer heroLevel, @Nullable Integer attackBonus,
                    @Nullable Integer defenseBonus, @Nullable Integer powerBonus, @Nullable Integer knowledgeBonus,
                    @Nullable Map<SecondarySkill, SkillLevel> skills, @Nullable Set<WarMachine> warMachines,
                    @Nullable Set<Spell> spells, @Nullable Boolean randomGrowth, @Nullable Boolean withoutHero,
                    @Nullable Map<ArtifactSlot, Artifact> artifacts) {
        this(stacks, heroName, luckBonus, moraleBonus, heroLevel, attackBonus, defenseBonus, powerBonus,
                knowledgeBonus, skills, warMachines, spells, randomGrowth, withoutHero, artifacts, null);
    }

    /** Armee ohne Artefakte. */
    @SuppressWarnings("java:S107")
    public ArmySpec(List<StackSpec> stacks, @Nullable String heroName, @Nullable Integer luckBonus,
                    @Nullable Integer moraleBonus, @Nullable Integer heroLevel, @Nullable Integer attackBonus,
                    @Nullable Integer defenseBonus, @Nullable Integer powerBonus, @Nullable Integer knowledgeBonus,
                    @Nullable Map<SecondarySkill, SkillLevel> skills, @Nullable Set<WarMachine> warMachines,
                    @Nullable Set<Spell> spells, @Nullable Boolean randomGrowth, @Nullable Boolean withoutHero) {
        this(stacks, heroName, luckBonus, moraleBonus, heroLevel, attackBonus, defenseBonus, powerBonus,
                knowledgeBonus, skills, warMachines, spells, randomGrowth, withoutHero, Map.of());
    }

    /** Armee mit Helden, ohne gesammelte Boni. */
    public ArmySpec(List<StackSpec> stacks, @Nullable String heroName) {
        this(stacks, heroName, 0, 0, 1);
    }

    /** Armee mit Helden, gesammeltem Glück/Moral und Level, ohne weiteren Aufbau. */
    public ArmySpec(List<StackSpec> stacks, @Nullable String heroName, int luckBonus,
                    int moraleBonus, int heroLevel) {
        this(stacks, heroName, luckBonus, moraleBonus, heroLevel, 0, 0, 0, 0, Map.of(), Set.of(), Set.of(), false,
                false);
    }

    /** Armee mit dem Standardhelden ihrer Hauptfraktion. */
    public ArmySpec(List<StackSpec> stacks) {
        this(stacks, null);
    }

    /** Armee ohne Helden. */
    public static ArmySpec withoutHero(List<StackSpec> stacks) {
        return new ArmySpec(stacks, null, 0, 0, 1, 0, 0, 0, 0, Map.of(), Set.of(), Set.of(), false, true);
    }
}
