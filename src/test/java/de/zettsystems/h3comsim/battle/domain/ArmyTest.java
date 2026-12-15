package de.zettsystems.h3comsim.battle.domain;

import de.zettsystems.h3comsim.battle.domain.events.Side;
import org.junit.jupiter.api.Test;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class ArmyTest {

    private static Stack stack(Unit unit, int count, int slot) {
        return new Stack(unit, count, new Hex(0, slot), Side.ATTACKER, slot);
    }

    @Test
    void the_hero_brings_mana_and_only_an_army_with_a_hero_gains_more() {
        Hero hero = HeroCatalog.SORSHA;
        Army led = new Army(Side.ATTACKER, List.of(stack(UnitCatalog.PIKEMAN, 10, 0)), hero, 0, 0, 0);
        Army leaderless = new Army(Side.ATTACKER, List.of(stack(UnitCatalog.PIKEMAN, 10, 0)), null, 0, 0, 0);

        assertThat(led.mana()).isEqualTo(hero.maxMana());
        led.spendMana(led.mana() + 5);
        assertThat(led.mana()).as("nie unter 0").isZero();
        led.gainMana(3);
        assertThat(led.mana()).isEqualTo(3);

        leaderless.gainMana(3);
        assertThat(leaderless.mana()).isZero();
    }

    @Test
    void the_command_carries_hero_morale_luck_and_the_negations() {
        Army army = new Army(Side.DEFENDER, List.of(stack(UnitCatalog.PIKEMAN, 10, 0)), HeroCatalog.SORSHA, 2, 1, 0);

        assertThat(army.command(true, false)).isEqualTo(new ArmyCommand(HeroCatalog.SORSHA, 2, 1, true, false));
        army.assumeCommand(false, false);
        assertThat(army.stacks().getFirst().commander()).isEqualTo(HeroCatalog.SORSHA);
    }

    @Test
    void summoned_stacks_join_the_army_but_do_not_count_as_survivors() {
        Army army = new Army(Side.ATTACKER, List.of(stack(UnitCatalog.PIKEMAN, 10, 0)), null, 0, 0, 0);
        Stack elementals = stack(UnitCatalog.FIRE_ELEMENTAL, 4, 7);
        elementals.markSummoned();

        army.enlistSummoned(elementals);

        assertThat(army.stacks()).hasSize(2);
        assertThat(army.summonedKind()).isEqualTo(UnitCatalog.FIRE_ELEMENTAL);
        assertThat(army.nextSlot()).isEqualTo(8);
        assertThat(army.count()).isEqualTo(14);
        assertThat(army.survivors()).isEqualTo(10);

        army.stacks().getFirst().takeDamage(10_000, Set.of());
        assertThat(army.isAlive()).isTrue();
        assertThat(army.hasOwnTroops()).as("nur noch Beschworene").isFalse();
    }

    @Test
    void an_ammo_cart_lasts_only_as_long_as_it_stands() {
        Stack marksmen = stack(UnitCatalog.MARKSMAN, 10, 0);
        Army army = new Army(Side.ATTACKER, List.of(marksmen), null, 0, 0, 0);
        Stack cart = new Stack(WarMachine.AMMO_CART.unit(), 1, new Hex(0, 1), Side.ATTACKER, 21);
        Map<WarMachine, Stack> placed = new EnumMap<>(WarMachine.class);
        placed.put(WarMachine.AMMO_CART, cart);

        army.equip(Set.of(WarMachine.AMMO_CART), placed);
        int shots = marksmen.shotsRemaining();
        marksmen.useShot();
        assertThat(marksmen.shotsRemaining()).isEqualTo(shots);
        assertThat(army.working(WarMachine.AMMO_CART)).isSameAs(cart);

        cart.takeDamage(10_000, Set.of());
        army.machineHit(cart);
        marksmen.useShot();
        assertThat(marksmen.shotsRemaining()).isEqualTo(shots - 1);
        assertThat(army.working(WarMachine.AMMO_CART)).isNull();
        assertThat(army.warMachines()).containsExactly(WarMachine.AMMO_CART);
        assertThat(army.machines()).containsExactly(cart);
    }
}
