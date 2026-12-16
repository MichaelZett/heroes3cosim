package de.zettsystems.h3comsim.matrix.values;

import io.swagger.v3.oas.annotations.media.Schema;

/** Wer die Armeen der Faction-Matrix führt: niemand, der Standardheld oder der Magier der Fraktion. */
@Schema(description = """
        Anführer jeder Armee: NONE ohne Helden, STANDARD der Standardheld der Fraktion (Kämpfer ohne
        Zauberbuch), MAGE der Magier der Fraktion (magische Klasse mit Zauberbuch aus der Magiergilde).
        """, enumAsRef = true)
public enum FactionLeader {
    NONE,
    STANDARD,
    MAGE
}
