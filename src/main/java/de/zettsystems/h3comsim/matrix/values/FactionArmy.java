package de.zettsystems.h3comsim.matrix.values;

import de.zettsystems.h3comsim.armybattle.values.StackSpec;
import de.zettsystems.h3comsim.battle.domain.Faction;
import io.swagger.v3.oas.annotations.media.Schema;
import org.jspecify.annotations.Nullable;

import java.util.List;

/** Die Armee, mit der eine Fraktion in der Faction-Matrix antritt, ihr Goldwert und ihr Held. */
@Schema(description = "Armee einer Fraktion in der Faction-Matrix: Stacks von Tier 7 abwärts und ihr Goldwert.")
public record FactionArmy(
        @Schema(description = "Fraktion")
        Faction faction,

        @Schema(description = "Goldwert der Armee (Kosten je Kreatur × Anzahl)", example = "14430")
        int gold,

        @Schema(description = "Stacks der Armee, Tier 7 zuerst")
        List<StackSpec> stacks,

        @Schema(description = "Held der Armee (Katalogname), ohne Helden null", example = "Caitlin", nullable = true)
        @Nullable String hero
) {
    public FactionArmy {
        stacks = List.copyOf(stacks);
    }
}
