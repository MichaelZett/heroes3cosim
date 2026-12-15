package de.zettsystems.h3comsim.matrix.values;

import de.zettsystems.h3comsim.armybattle.values.StackSpec;
import de.zettsystems.h3comsim.battle.domain.Faction;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

/** Die Armee, mit der eine Fraktion in der Faction-Matrix antritt, und ihr Goldwert. */
@Schema(description = "Armee einer Fraktion in der Faction-Matrix: Stacks von Tier 7 abwärts und ihr Goldwert.")
public record FactionArmy(
        @Schema(description = "Fraktion")
        Faction faction,

        @Schema(description = "Goldwert der Armee (Kosten je Kreatur × Anzahl)", example = "14430")
        int gold,

        @Schema(description = "Stacks der Armee, Tier 7 zuerst")
        List<StackSpec> stacks
) {
    public FactionArmy {
        stacks = List.copyOf(stacks);
    }
}
