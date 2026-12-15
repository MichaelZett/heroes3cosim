package de.zettsystems.h3comsim.battle.domain;

import org.jspecify.annotations.Nullable;

/**
 * Was eine Armee jedem ihrer Stacks mitgibt: den führenden Helden, Moral und Glück der Armee und
 * ob ein Artefakt auf dem Feld positives Glück oder positive Moral aufhebt. {@link BattleSetup}
 * ermittelt die Werte je Seite; ein Stack übernimmt sie in einem Schritt
 * ({@link Stack#serveUnder}).
 *
 * @param hero             führender Held oder {@code null}
 * @param morale           Moral-Rating der Armee ({@link ArmyMorale})
 * @param luck             Glücks-Rating der Armee, bereits gekappt ({@link ArmyLuck})
 * @param noLuck           Hourglass of the Evil Hour bei einem der Helden
 * @param noPositiveMorale Spirit of Oppression bei einem der Helden
 */
record ArmyCommand(@Nullable Hero hero, int morale, int luck, boolean noLuck, boolean noPositiveMorale) {

    /** Kriegsmaschinen kennen keine Moral; Held, Glück und Artefakt-Sperren gelten auch für sie. */
    ArmyCommand forWarMachines() {
        return new ArmyCommand(hero, 0, luck, noLuck, noPositiveMorale);
    }
}
