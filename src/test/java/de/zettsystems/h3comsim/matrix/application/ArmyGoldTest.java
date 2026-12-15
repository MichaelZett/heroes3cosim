package de.zettsystems.h3comsim.matrix.application;

import de.zettsystems.h3comsim.armybattle.values.StackSpec;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ArmyGoldTest {

    // Kosten: Gold Dragon 4000, Grand Elf 250, Centaur Captain 90; zusammen 7010.
    private static final List<StackSpec> ARMY = List.of(
            new StackSpec("Gold Dragon", 1), new StackSpec("Grand Elf", 7), new StackSpec("Centaur Captain", 14));

    @Test
    void gold_is_cost_times_count_over_all_stacks() {
        assertThat(ArmyGold.of(ARMY)).isEqualTo(4000 + 7 * 250 + 14 * 90);
    }

    @Test
    void scaling_keeps_the_order_and_never_exceeds_the_budget() {
        List<StackSpec> scaled = ArmyGold.scaledTo(ARMY, 2 * ArmyGold.of(ARMY));

        assertThat(scaled).extracting(StackSpec::unitName)
                .containsExactly("Gold Dragon", "Grand Elf", "Centaur Captain");
        assertThat(scaled).extracting(StackSpec::count).containsExactly(2, 14, 28);
        assertThat(ArmyGold.of(scaled)).isEqualTo(2 * ArmyGold.of(ARMY));
    }

    @Test
    void the_stack_furthest_behind_its_share_fills_up_until_nothing_fits() {
        // Faktor 1.5: Ziel 1.5 Drachen, 10.5 Elfen, 21 Centauren; abgerundet 1/10/21, 2125 Gold übrig.
        // Der Drache passt nicht mehr; Elfen und Centauren wachsen im gleichen Verhältnis (je +43 %),
        // bis 65 Gold bleiben.
        int budget = ArmyGold.of(ARMY) * 3 / 2;

        List<StackSpec> scaled = ArmyGold.scaledTo(ARMY, budget);

        assertThat(scaled).extracting(StackSpec::count).containsExactly(1, 15, 30);
        assertThat(budget - ArmyGold.of(scaled)).isEqualTo(65);
    }

    @Test
    void what_is_left_is_less_than_the_cheapest_creature() {
        List<StackSpec> scaled = ArmyGold.scaledTo(ARMY, 12_345);

        assertThat(12_345 - ArmyGold.of(scaled)).isBetween(0, 89);
    }

    @Test
    void an_army_at_or_above_the_budget_stays_as_it_is() {
        assertThat(ArmyGold.scaledTo(ARMY, ArmyGold.of(ARMY))).isSameAs(ARMY);
        assertThat(ArmyGold.scaledTo(ARMY, 100)).isSameAs(ARMY);
    }

    @Test
    void unknown_units_are_rejected() {
        List<StackSpec> unknown = List.of(new StackSpec("Nobody", 1));

        assertThatThrownBy(() -> ArmyGold.of(unknown)).isInstanceOf(IllegalArgumentException.class);
    }
}
