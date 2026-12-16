package de.zettsystems.h3comsim.battle.domain;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Welches der zwei Angebote ein Held beim zufälligen Aufstieg ({@link HeroGrowth}) nimmt. Die
 * Angebote selbst bleiben in beiden Fällen nach den Regeln des Spiels gewürfelt.
 */
@Schema(description = """
        Wahl beim zufälligen Aufstieg: GAME nimmt immer das linke Angebot, wie das Spiel Helden mit
        Start-Erfahrung auflevelt; COMBAT nimmt von den zwei gewürfelten Angeboten das kampfwirksamere
        (Fertigkeiten ohne Wirkung im Kampf zuletzt, Magie nur mit Zauberbuch).
        """, enumAsRef = true)
public enum SkillChoice {
    GAME,
    COMBAT
}
