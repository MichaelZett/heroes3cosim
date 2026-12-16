package de.zettsystems.h3comsim.battle.domain;

import java.util.Collection;
import java.util.Set;

/**
 * Kampfwert der Sekundärfertigkeiten für einen Helden und seine Armee, für den kampf-optimierten
 * Aufstieg ({@link SkillChoice#COMBAT}): von zwei Angeboten nimmt der Held das mit dem höheren Wert,
 * bei Gleichstand das linke. Eine feste Rangliste, keine Simulation.
 *
 * <ul>
 *   <li>Ohne Wirkung im Kampf (Estates, Scouting, Logistics …) und Necromancy (wirkt nach dem
 *       Kampf): 0.</li>
 *   <li>Wisdom, die Magieschulen, Sorcery und Intelligence nur mit Zauberbuch; dann vor den
 *       übrigen, weil sie die Zauber freischalten bzw. auf Expert alle Stacks treffen lassen.</li>
 *   <li>Archery nur mit Schützen in der Armee, Leadership nur, wenn ein Stack Moral hat,
 *       Artillery nur mit Ballista, First Aid nur mit Sanitätszelt. Ballistics wirkt nur bei
 *       Belagerungen und steht deshalb knapp über 0.</li>
 * </ul>
 */
public record CombatSkills(boolean spellbook, boolean shooters, boolean morale, boolean ballista, boolean tent) {

    /** Die Bewertung für diesen Helden mit dieser Armee und diesen Kriegsmaschinen. */
    public static CombatSkills forArmy(Hero hero, Collection<Unit> units, Set<WarMachine> machines) {
        return new CombatSkills(HeroGrowth.hasSpellbook(hero),
                units.stream().anyMatch(unit -> unit.shots() > 0),
                units.stream().anyMatch(unit -> !unit.hasFixedZeroMorale()),
                machines.contains(WarMachine.BALLISTA),
                machines.contains(WarMachine.FIRST_AID_TENT));
    }

    /** Kampfwert der Fertigkeit, höher ist besser; 0 heißt ohne Wirkung. */
    public int value(SecondarySkill skill) {
        return switch (skill) {
            case WISDOM -> spellbook ? 13 : 0;
            case EARTH_MAGIC, AIR_MAGIC -> spellbook ? 12 : 0;
            case FIRE_MAGIC, WATER_MAGIC -> spellbook ? 11 : 0;
            case OFFENSE -> 10;
            case ARMORER -> 9;
            case TACTICS -> 8;
            case ARCHERY -> shooters ? 8 : 0;
            case LUCK -> 7;
            case SORCERY -> spellbook ? 7 : 0;
            case LEADERSHIP -> morale ? 6 : 0;
            case INTELLIGENCE -> spellbook ? 5 : 0;
            case ARTILLERY -> ballista ? 5 : 0;
            case RESISTANCE -> 4;
            case FIRST_AID -> tent ? 3 : 0;
            case BALLISTICS -> 1;
            case LOGISTICS, PATHFINDING, SCOUTING, NAVIGATION, ESTATES, DIPLOMACY, LEARNING, MYSTICISM,
                 SCHOLAR, EAGLE_EYE, NECROMANCY -> 0;
        };
    }
}
