package de.zettsystems.h3comsim.battle.domain;

import de.zettsystems.h3comsim.battle.domain.events.Side;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Eine Seite der Schlacht: ihre Stacks unter einem Helden (oder führerlos), mit Moral, Glück,
 * Tactics, Mana, Kriegsmaschinen und der Elementar-Art, die sie beschworen hat. Alles, was nur
 * eine Seite betrifft, ändert sich hier; {@link BattleSetup} hält die beiden Armeen und das Feld.
 *
 * <p>Die Stacks bleiben eigenständige Entities mit eigenem Zustand (Lebenspunkte, Zauber,
 * Position); was die Armee ihnen mitgibt, übernehmen sie über {@link Stack#serveUnder}.
 */
final class Army {

    private final Side side;
    /** Veränderlich nur für Beschwörungen ({@link #enlistSummoned}); nach außen unveränderlich. */
    private final List<Stack> stacks;
    private final @Nullable Hero hero;
    private final int morale;
    private final int luck;
    private final int tactics;
    private int mana;
    private Set<WarMachine> warMachines = EnumSet.noneOf(WarMachine.class);
    /** Die Maschinen als Stacks auf dem Feld; nicht Teil der Stack-Liste. */
    private Map<WarMachine, Stack> machines = new EnumMap<>(WarMachine.class);
    private @Nullable Unit summonedKind;

    /**
     * @param morale  Moral-Rating der Armee ({@link ArmyMorale}), ungekappt
     * @param luck    Glücks-Rating der Armee, bereits gekappt ({@link ArmyLuck})
     * @param tactics Breite der Tactics-Zone in Hex-Spalten, 0 ohne Aufstellungsphase
     */
    Army(Side side, List<Stack> stacks, @Nullable Hero hero, int morale, int luck, int tactics) {
        this.side = side;
        this.stacks = new ArrayList<>(stacks);
        this.hero = hero;
        this.morale = morale;
        this.luck = luck;
        this.tactics = tactics;
        this.mana = hero == null ? 0 : hero.maxMana();
    }

    Side side() {
        return side;
    }

    List<Stack> stacks() {
        return Collections.unmodifiableList(stacks);
    }

    @Nullable Hero hero() {
        return hero;
    }

    int morale() {
        return morale;
    }

    int luck() {
        return luck;
    }

    int tactics() {
        return tactics;
    }

    /** Was die Armee jedem ihrer Stacks mitgibt; die Artefakt-Sperren gelten für beide Seiten. */
    ArmyCommand command(boolean noLuck, boolean noPositiveMorale) {
        return new ArmyCommand(hero, morale, luck, noLuck, noPositiveMorale);
    }

    /** Der Held übernimmt die Führung aller Stacks der Armee ({@link Stack#serveUnder}). */
    void assumeCommand(boolean noLuck, boolean noPositiveMorale) {
        ArmyCommand command = command(noLuck, noPositiveMorale);
        stacks.forEach(stack -> stack.serveUnder(command));
    }

    /** Mana, das der Held noch hat; zu Beginn {@link Hero#maxMana()}, ohne Helden 0. */
    int mana() {
        return mana;
    }

    void spendMana(int amount) {
        mana = Math.max(0, mana - amount);
    }

    /** Mana dazu, ohne Obergrenze (Familiar); nur mit einem Helden. */
    void gainMana(int amount) {
        if (hero != null && amount > 0) {
            mana += amount;
        }
    }

    /** Nimmt einen beschworenen Stack auf; seine Art ist ab jetzt die einzige, die die Seite beschwören darf. */
    void enlistSummoned(Stack stack) {
        stacks.add(stack);
        summonedKind = stack.unit();
    }

    /** Elementar-Art, die diese Armee bereits beschworen hat, oder {@code null}. */
    @Nullable Unit summonedKind() {
        return summonedKind;
    }

    /** Nächster freier Slot (beschworene Stacks bekommen Slots ab 7). */
    int nextSlot() {
        return stacks.stream().mapToInt(Stack::slot).max().orElse(-1) + 1;
    }

    /** Lebt noch ein eigener, nicht beschworener Stack? */
    boolean hasOwnTroops() {
        return stacks.stream().anyMatch(st -> st.isAlive() && !st.isSummoned());
    }

    /** Überlebende Kreaturen ohne Beschworene — sie verschwinden nach dem Kampf. */
    int survivors() {
        return stacks.stream().filter(st -> !st.isSummoned()).mapToInt(Stack::getCount).sum();
    }

    boolean isAlive() {
        return stacks.stream().anyMatch(Stack::isAlive);
    }

    int count() {
        return stacks.stream().mapToInt(Stack::getCount).sum();
    }

    /**
     * Stellt die Kriegsmaschinen auf; ein Munitionswagen gibt allen Stacks der Armee sofort
     * unbegrenzte Schüsse.
     */
    void equip(Set<WarMachine> kinds, Map<WarMachine, Stack> placed) {
        warMachines = kinds.isEmpty() ? EnumSet.noneOf(WarMachine.class) : EnumSet.copyOf(kinds);
        machines = placed.isEmpty() ? new EnumMap<>(WarMachine.class) : new EnumMap<>(placed);
        if (warMachines.contains(WarMachine.AMMO_CART)) {
            stacks.forEach(Stack::grantUnlimitedAmmo);
        }
    }

    /** Kriegsmaschinen der Armee, auch die schon zerstörten. */
    Set<WarMachine> warMachines() {
        return Collections.unmodifiableSet(warMachines);
    }

    /** Die Maschinen als Stacks auf dem Feld, auch die zerstörten. */
    List<Stack> machines() {
        return List.copyOf(machines.values());
    }

    /** Die stehende Maschine dieser Art, oder {@code null}. */
    @Nullable Stack working(WarMachine machine) {
        Stack stack = machines.get(machine);
        return stack != null && stack.isAlive() ? stack : null;
    }

    /**
     * Nach einem Treffer auf eine eigene Maschine: ist der Munitionswagen zerstört, zählen die
     * Schüsse der Armee ab jetzt wieder (heroes.thelazy.net, <em>Ammo Cart</em>).
     */
    void machineHit(Stack machine) {
        if (!machine.isAlive() && machine.unit().equals(WarMachine.AMMO_CART.unit())) {
            stacks.forEach(Stack::revokeUnlimitedAmmo);
        }
    }
}
