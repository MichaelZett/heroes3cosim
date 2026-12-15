package de.zettsystems.h3comsim.battle.domain;

import de.zettsystems.h3comsim.battle.domain.events.Side;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/**
 * Konfiguration einer Schlacht — bis zu 7 Stacks pro Seite. Single-Battle nutzt die
 * Convenience-Konstruktoren mit einem Stack pro Seite (Slot 0); Multi-Stack-Battles
 * konstruieren die Listen vorgängig.
 */
public class BattleSetup {

    private static final Hex DEFAULT_ATTACKER_POSITION = new Hex(0, 5);
    private static final Hex DEFAULT_DEFENDER_POSITION = new Hex(14, 5);

    private final Army attacker;
    private final Army defender;
    private final Battlefield battlefield;
    private final @Nullable Siege siege;
    /** Das Feld je Seite mit den Mauern, zwischengespeichert bis zur nächsten Änderung der Belagerung. */
    private final Map<Side, Battlefield> siegeFields = new EnumMap<>(Side.class);
    private int siegeFieldsVersion = -1;
    /** Recanter's Cloak und Orb of Inhibition: höchste Zauberstufe für beide Helden. */
    private final int maxHeroSpellLevel;
    /** Hourglass of the Evil Hour und Spirit of Oppression bei einem der Helden. */
    private final boolean noLuck;
    private final boolean noPositiveMorale;
    private boolean sodSpellCosts;
    private @Nullable Terrain terrain;
    private final FieldEffects fieldEffects = new FieldEffects();
    private @Nullable List<Set<Hex>> obstacleGroups;
    private final Set<Hex> removedObstacles = new HashSet<>();
    private int cachedEffectsVersion;
    private @Nullable MagicTerrain magicTerrain;

    public BattleSetup(Unit attackerUnit, int attackerCount,
                       Unit defenderUnit, int defenderCount) {
        this(attackerUnit, attackerCount, defenderUnit, defenderCount,
                Battlefield.STANDARD, DEFAULT_ATTACKER_POSITION, DEFAULT_DEFENDER_POSITION);
    }

    public BattleSetup(Unit attackerUnit, int attackerCount,
                       Unit defenderUnit, int defenderCount,
                       Battlefield battlefield, Hex attackerPosition, Hex defenderPosition) {
        this(List.of(new Stack(attackerUnit, attackerCount, attackerPosition, Side.ATTACKER, 0)),
                List.of(new Stack(defenderUnit, defenderCount, defenderPosition, Side.DEFENDER, 0)),
                battlefield);
    }

    public BattleSetup(List<Stack> attackerStacks, List<Stack> defenderStacks, Battlefield battlefield) {
        this(attackerStacks, defenderStacks, battlefield, null, null);
    }

    /**
     * Variante mit Helden. Ein Held führt die ganze Armee, nicht einen einzelnen Stack —
     * deshalb wird er hier auf alle Stacks seiner Seite verteilt, statt beim Stack-Bau
     * mitgegeben zu werden. So kann kein Stack ohne oder mit dem falschen Anführer entstehen.
     *
     * @param attackerHero Held des Angreifers, {@code null} für eine führerlose Armee
     * @param defenderHero Held des Verteidigers, {@code null} für eine führerlose Armee
     */
    public BattleSetup(List<Stack> attackerStacks, List<Stack> defenderStacks,
                       Battlefield battlefield,
                       @Nullable Hero attackerHero, @Nullable Hero defenderHero) {
        this(attackerStacks, defenderStacks, battlefield, attackerHero, CollectedBonus.NONE,
                defenderHero, CollectedBonus.NONE);
    }

    /**
     * Variante mit Helden und deren gesammelten Boni (Glück und Moral aus Artefakten, Gebäuden,
     * Abenteuer-Orten). Ein Bonus ohne Helden bleibt wirkungslos. Hat ein Held Tactics im
     * Vorsprung, stellt er hier seine Nahkämpfer auf ({@link Tactics}).
     */
    public BattleSetup(List<Stack> attackerStacks, List<Stack> defenderStacks,
                       Battlefield battlefield,
                       @Nullable Hero attackerHero, CollectedBonus attackerBonus,
                       @Nullable Hero defenderHero, CollectedBonus defenderBonus) {
        this(attackerStacks, defenderStacks, battlefield, attackerHero, attackerBonus, defenderHero, defenderBonus,
                null);
    }

    /**
     * Wie oben, als Belagerung, wenn {@code siege} gesetzt ist: der Verteidiger steht hinter den
     * Mauern ({@link Siege}). Tactics stellt dann nur der Angreifer auf — die Aufstellung des
     * Verteidigers würde seine Nahkämpfer über die Mauer schieben.
     */
    // Je Seite Stacks, Held und Boni, dazu Feld und Belagerung: ein Parameterobjekt würde nur die
    // Aufrufer verlängern, die Konstruktoren darüber decken die üblichen Fälle ab.
    @SuppressWarnings("java:S107")
    public BattleSetup(List<Stack> attackerStacks, List<Stack> defenderStacks,
                       Battlefield battlefield,
                       @Nullable Hero attackerHero, CollectedBonus attackerBonus,
                       @Nullable Hero defenderHero, CollectedBonus defenderBonus,
                       @Nullable Siege siege) {
        this(attackerStacks, defenderStacks, battlefield, attackerHero, attackerBonus, defenderHero, defenderBonus,
                siege, true);
    }

    /**
     * Wie oben; ohne {@code tactics} stellt keine Seite per Tactics auf, etwa in einer
     * Kreaturenbank ({@link CreatureBank}).
     */
    @SuppressWarnings("java:S107")
    public BattleSetup(List<Stack> attackerStacks, List<Stack> defenderStacks,
                       Battlefield battlefield,
                       @Nullable Hero attackerHero, CollectedBonus attackerBonus,
                       @Nullable Hero defenderHero, CollectedBonus defenderBonus,
                       @Nullable Siege siege, boolean tactics) {
        Objects.requireNonNull(attackerStacks, "attackerStacks");
        Objects.requireNonNull(defenderStacks, "defenderStacks");
        if (attackerStacks.isEmpty() || defenderStacks.isEmpty()) {
            throw new IllegalArgumentException("Each side needs at least one stack");
        }
        List<Stack> attackers = new ArrayList<>(attackerStacks);
        List<Stack> defenders = new ArrayList<>(defenderStacks);
        this.battlefield = Objects.requireNonNull(battlefield, "battlefield");
        this.siege = siege;
        fitOnField(attackers, battlefield);
        fitOnField(defenders, battlefield);
        Objects.requireNonNull(attackerBonus, "attackerBonus");
        Objects.requireNonNull(defenderBonus, "defenderBonus");
        this.attacker = new Army(Side.ATTACKER, attackers, attackerHero,
                ArmyMorale.ratingOf(attackers, attackerHero, attackerBonus, defenders),
                ArmyLuck.ratingOf(attackerHero, attackerBonus, defenders),
                tactics ? Tactics.columns(attackerHero, defenderHero) : 0);
        this.defender = new Army(Side.DEFENDER, defenders, defenderHero,
                ArmyMorale.ratingOf(defenders, defenderHero, defenderBonus, attackers),
                ArmyLuck.ratingOf(defenderHero, defenderBonus, attackers),
                tactics && siege == null ? Tactics.columns(defenderHero, attackerHero) : 0);
        Equipment attackerArtifacts = artifactsOf(attackerHero);
        Equipment defenderArtifacts = artifactsOf(defenderHero);
        this.maxHeroSpellLevel = Math.min(attackerArtifacts.maxSpellLevel(), defenderArtifacts.maxSpellLevel());
        this.noLuck = attackerArtifacts.has(ArtifactEffect.NegateLuck.class)
                || defenderArtifacts.has(ArtifactEffect.NegateLuck.class);
        this.noPositiveMorale = attackerArtifacts.has(ArtifactEffect.NegateMorale.class)
                || defenderArtifacts.has(ArtifactEffect.NegateMorale.class);
        attacker.assumeCommand(noLuck, noPositiveMorale);
        defender.assumeCommand(noLuck, noPositiveMorale);
        List<Stack> all = new ArrayList<>(attacker.stacks());
        all.addAll(defender.stacks());
        Tactics.arrange(attacker.stacks(), Side.ATTACKER, attacker.tactics(), fieldFor(Side.ATTACKER), all);
        Tactics.arrange(defender.stacks(), Side.DEFENDER, defender.tactics(), fieldFor(Side.ATTACKER), all);
        if (siege != null && attackerHero != null) {
            placeMachines(Side.ATTACKER, Set.of());
        }
    }

    /**
     * Eine zweifeldrige Kreatur auf der Randzelle ragte mit dem Heck über den Rand; sie rückt um
     * ein Feld vor, wie im Spiel der Kopf in der zweiten Spalte steht.
     */
    private static void fitOnField(List<Stack> stacks, Battlefield field) {
        for (Stack stack : stacks) {
            Hex head = stack.position();
            if (stack.isDoubleWide() && !field.contains(Stack.tailOf(head, stack.side()))) {
                stack.moveTo(new Hex(head.q() + (stack.side() == Side.ATTACKER ? 1 : -1), head.r()));
            }
        }
    }

    /**
     * Rüstet eine Seite mit Kriegsmaschinen aus ({@link WarMachine}) und stellt sie auf ihre
     * Felder. Vor {@code simulate} aufzurufen; ein Munitionswagen gibt den Stacks der Seite sofort
     * unbegrenzte Schüsse.
     *
     * @return dieses Setup, zum Verketten
     */
    public BattleSetup equip(Side side, Set<WarMachine> machines) {
        placeMachines(side, machines);
        return this;
    }

    private void placeMachines(Side side, Set<WarMachine> machines) {
        Set<WarMachine> copy = machines.isEmpty() ? EnumSet.noneOf(WarMachine.class) : EnumSet.copyOf(machines);
        if (siege != null && side == Side.DEFENDER) {
            // Der Verteidiger einer Stadt hat keine Ballista auf dem Feld; seine Türme ersetzen sie.
            copy.remove(WarMachine.BALLISTA);
        }
        // Das Katapult hat jeder angreifende Held, aber nur bei einer Belagerung.
        copy.remove(WarMachine.CATAPULT);
        if (siege != null && side == Side.ATTACKER && attacker.hero() != null) {
            copy.add(WarMachine.CATAPULT);
        }
        Map<WarMachine, Stack> placed = new EnumMap<>(WarMachine.class);
        for (WarMachine machine : copy) {
            Stack stack = new Stack(machine.unit(), 1, machine.hex(side, battlefield), side, machine.slot());
            // Die Primärwerte des Helden gelten auch für seine Maschinen (siehe Hero#ballistaAttack),
            // die Ballista schießt mit dem Glück der Armee (Fortune/Misfortune auf ihr verschieben es).
            stack.serveUnder(commandOf(side).forWarMachines());
            placed.put(machine, stack);
        }
        army(side).equip(copy, placed);
    }

    /** Kriegsmaschinen dieser Seite, leer ohne {@link #equip} — auch die schon zerstörten. */
    public Set<WarMachine> warMachinesOf(Side side) {
        return army(side).warMachines();
    }

    /**
     * Zauberkosten nach Shadow of Death statt nach dem RoE-Manual ({@link SodSpellCosts}). Gilt für
     * beide Seiten; ohne Aufruf RoE.
     */
    public BattleSetup sodSpellCosts(boolean sod) {
        this.sodSpellCosts = sod;
        return this;
    }

    public boolean sodSpellCosts() {
        return sodSpellCosts;
    }

    /**
     * Grund- und magisches Gelände; beides {@code null} ist ein Feld ohne Gelände (keine
     * Heimatboni). Gilt für alle Stacks und Maschinen, auch später beschworene.
     */
    public BattleSetup ground(@Nullable Terrain terrain, @Nullable MagicTerrain magic) {
        this.terrain = terrain;
        this.magicTerrain = magic;
        for (Army army : List.of(attacker, defender)) {
            army.stacks().forEach(s -> s.assignGround(terrain, magic));
            army.machines().forEach(s -> s.assignGround(terrain, magic));
        }
        return this;
    }

    public @Nullable Terrain terrain() {
        return terrain;
    }

    public @Nullable MagicTerrain magicTerrain() {
        return magicTerrain;
    }

    /** Die Maschinen dieser Seite als Stacks auf dem Feld, auch die zerstörten. */
    public List<Stack> machinesOf(Side side) {
        return army(side).machines();
    }

    /** Hat die Seite diese Maschine, und steht sie noch? */
    public boolean hasWorking(Side side, WarMachine machine) {
        return army(side).working(machine) != null;
    }

    /** Die stehende Maschine dieser Art auf dieser Seite, oder {@code null}. */
    public @Nullable Stack working(Side side, WarMachine machine) {
        return army(side).working(machine);
    }

    /** Die stehende Maschine auf diesem Feld, oder {@code null}. */
    public @Nullable Stack machineAt(Hex hex) {
        for (Army army : List.of(attacker, defender)) {
            for (Stack machine : army.machines()) {
                if (machine.isAlive() && machine.occupies(hex)) {
                    return machine;
                }
            }
        }
        return null;
    }

    /**
     * Alles, was Flächenzauber und Chain Lightning treffen können: die lebenden Stacks beider
     * Seiten und die stehenden Kriegsmaschinen (heroes.thelazy.net, <em>War Machine</em>).
     */
    public List<Stack> spellTargets() {
        List<Stack> targets = new ArrayList<>(aliveStacks());
        for (Side side : Side.values()) {
            machinesOf(side).stream().filter(Stack::isAlive).forEach(targets::add);
        }
        return targets;
    }

    /** Die stehenden Maschinen der Gegenseite dieses Stacks. */
    public List<Stack> enemyMachinesOf(Stack stack) {
        Side enemy = stack.side() == Side.ATTACKER ? Side.DEFENDER : Side.ATTACKER;
        return machinesOf(enemy).stream().filter(Stack::isAlive).toList();
    }

    /**
     * Nach einem Treffer auf eine Maschine: ist der Munitionswagen zerstört, zählen die Schüsse
     * der Seite ab jetzt wieder (heroes.thelazy.net, <em>Ammo Cart</em>).
     */
    void machineHit(Stack machine) {
        army(machine.side()).machineHit(machine);
    }

    /**
     * Halbiert die Mauer diesen Schuss? Die Hindernis-Strafe gibt es nur bei Belagerungen, wenn
     * die Schusslinie über eine stehende Mauer führt (heroes.thelazy.net, <em>Obstacle
     * penalty</em>); gewöhnliche Hindernisse halbieren nichts.
     */
    boolean shotCrossesWall(Stack shooter, Stack target) {
        return siege != null && siege.crossesWall(shooter.position(), target.position(), battlefield);
    }

    /** Die Belagerung, oder {@code null} für eine Feldschlacht. */
    public @Nullable Siege siege() {
        return siege;
    }

    /**
     * Das Feld aus Sicht dieser Seite: bei einer Belagerung mit den Mauern als Hindernis, für den
     * Angreifer auch mit dem geschlossenen Tor.
     */
    public Battlefield battlefieldFor(Side side) {
        return fieldFor(side);
    }

    private Battlefield fieldFor(Side side) {
        if (siege == null && fieldEffects.isEmpty() && removedObstacles.isEmpty()) {
            return battlefield;
        }
        int siegeVersion = siege == null ? 0 : siege.version();
        if (siegeFieldsVersion != siegeVersion || cachedEffectsVersion != fieldEffects.version()) {
            siegeFields.clear();
            siegeFieldsVersion = siegeVersion;
            cachedEffectsVersion = fieldEffects.version();
        }
        return siegeFields.computeIfAbsent(side, s -> {
            Set<Hex> blocked = new HashSet<>(battlefield.obstacles());
            blocked.removeAll(removedObstacles);
            if (siege != null) {
                blocked.addAll(siege.blockedFor(s));
            }
            blocked.addAll(fieldEffects.blockedFor(s, seesHidden(s)));
            return battlefield.withObstacles(blocked);
        });
    }

    /** Die Zauber-Felder (Fire Wall, Force Field, Quicksand, Land Mine). */
    FieldEffects fieldEffects() {
        return fieldEffects;
    }

    /**
     * Sieht die Seite verborgene Felder der Gegenseite? Ja, wenn sie zu Kampfbeginn einen Stack auf
     * seinem Heimatgelände hatte (heroes.thelazy.net, <em>Quicksand</em>, <em>Land Mine</em>).
     */
    final boolean seesHidden(Side side) {
        return army(side).stacks().stream().anyMatch(Stack::onNativeTerrain);
    }

    /** Entfernt ein natürliches Hindernis (Remove Obstacle). */
    void removeObstacle(Set<Hex> hexes) {
        removedObstacles.addAll(hexes);
        fieldEffects.touch();
    }

    /**
     * Die Hindernisse, die Remove Obstacle als Ganzes entfernen kann; ohne Angabe ist jedes
     * Hindernisfeld eines (zufällige Felsen).
     */
    public BattleSetup obstacleGroups(List<Set<Hex>> groups) {
        this.obstacleGroups = groups.stream().map(Battlefield::ordered).toList();
        return this;
    }

    List<Set<Hex>> obstacleGroups() {
        List<Set<Hex>> groups = obstacleGroups;
        return groups != null ? groups : battlefield.obstacles().stream().map(Set::of).toList();
    }

    /** Die Hindernisse, wie sie gerade stehen: ohne die entfernten. */
    Set<Hex> standingObstacles() {
        Set<Hex> standing = new HashSet<>(battlefield.obstacles());
        standing.removeAll(removedObstacles);
        return standing;
    }


    /**
     * Führt die Zugbrücke nach dem Stand auf dem Feld nach; gefallene Stacks zählen mit.
     *
     * @return der neue Zustand, wenn er sich geändert hat, sonst {@code null}
     */
    Siege.@Nullable Gate updateGate() {
        if (siege == null) {
            return null;
        }
        Set<Hex> occupied = new HashSet<>();
        Set<Hex> defenders = new HashSet<>();
        attacker.stacks().forEach(s -> occupied.addAll(s.hexes()));
        for (Stack s : defender.stacks()) {
            occupied.addAll(s.hexes());
            if (s.isAlive()) {
                defenders.addAll(s.hexes());
            }
        }
        return siege.updateGate(occupied, defenders) ? siege.gate() : null;
    }

    /** Das Feld ohne Mauern, mit den Hindernissen, wie sie zu Kampfbeginn gemeldet werden. */
    public Battlefield baseBattlefield() {
        return battlefield;
    }

    /** Mana, das der Held dieser Seite noch hat; zu Beginn {@link Hero#maxMana()}, ohne Helden 0. */
    public int manaOf(Side side) {
        return army(side).mana();
    }

    void spendMana(Side side, int amount) {
        army(side).spendMana(amount);
    }

    /** Mana dazu, ohne Obergrenze (Familiar); nur für eine Seite mit Helden. */
    void gainMana(Side side, int amount) {
        army(side).gainMana(amount);
    }

    /**
     * Breite der Tactics-Zone dieser Seite in Hex-Spalten (Manual S. 42), 0 ohne
     * Aufstellungsphase. Höchstens eine Seite hat eine.
     */
    public int tacticsOf(Side side) {
        return army(side).tactics();
    }

    /** Was die Armee dieser Seite jedem ihrer Stacks mitgibt. */
    private ArmyCommand commandOf(Side side) {
        return army(side).command(noLuck, noPositiveMorale);
    }

    /** Glücks-Rating der Armee (Manual S. 44), 0..3. Ohne Helden immer 0. */
    public int luckOf(Side side) {
        return army(side).luck();
    }

    /**
     * Moral-Rating der Armee (Manual S. 43), ohne den individuellen Bonus der einzelnen
     * Kreatur. Zu Kampfbeginn aus der Zusammenstellung berechnet und danach fest — dass ein
     * Stack im Verlauf fällt, ändert die Moral der Überlebenden in H3 nicht.
     */
    public int moraleOf(Side side) {
        return army(side).morale();
    }

    public @Nullable Hero attackerHero() {
        return attacker.hero();
    }

    public @Nullable Hero defenderHero() {
        return defender.hero();
    }

    public @Nullable Hero heroOf(Side side) {
        return army(side).hero();
    }

    private static Equipment artifactsOf(@Nullable Hero hero) {
        return hero == null ? Equipment.NONE : hero.artifacts();
    }

    /** Artefakte des Helden dieser Seite, leer ohne Helden. */
    public Equipment artifactsOf(Side side) {
        return artifactsOf(heroOf(side));
    }

    /**
     * Höchste Zauberstufe, die ein Held in dieser Schlacht wirken darf: 5, mit Recanter's Cloak
     * bei einem der beiden 2, mit Orb of Inhibition 0 (heroes.thelazy.net: „Prevents either hero").
     */
    public int maxHeroSpellLevel() {
        return maxHeroSpellLevel;
    }

    /**
     * Orb of Inhibition hält auch fast alle zaubernden Kreaturen ab; nur die Faerie Dragons und
     * die Zauber der Artefakte wirken weiter (heroes.thelazy.net, <em>Orb of Inhibition</em>).
     */
    public boolean creatureMagicBlocked() {
        return maxHeroSpellLevel == 0;
    }

    /**
     * Orb of Vulnerability: Zaubert sein Besitzer, zählen natürliche Immunitäten und
     * Magieresistenz bei keinem Ziel; zaubert der Gegner, nur bei den Truppen des Besitzers
     * (heroes.thelazy.net, <em>How it works</em>).
     */
    public boolean negatesImmunities(Side caster, Side target) {
        return artifactsOf(caster).has(ArtifactEffect.NegateImmunities.class)
                || artifactsOf(target).has(ArtifactEffect.NegateImmunities.class);
    }

    public List<Stack> attackerStacks() {
        return attacker.stacks();
    }

    public List<Stack> defenderStacks() {
        return defender.stacks();
    }

    public List<Stack> stacksOf(Side side) {
        return army(side).stacks();
    }

    /**
     * Elementar-Art, die diese Seite bereits beschworen hat — „Only one type of elemental can be
     * summoned" (Manual S. 66 ff.) —, oder {@code null}.
     */
    public @Nullable Unit summonedKindOf(Side side) {
        return army(side).summonedKind();
    }

    /**
     * Nimmt einen beschworenen Stack in die Armee auf: unter dem Helden der Seite, mit deren Moral
     * und Glück, im nächsten freien Slot.
     */
    void addSummoned(Stack stack) {
        stack.serveUnder(commandOf(stack.side()));
        stack.assignGround(terrain, magicTerrain);
        stack.markSummoned();
        army(stack.side()).enlistSummoned(stack);
    }

    /** Nächster freier Slot dieser Seite (beschworene Stacks bekommen Slots ab 7). */
    int nextSlot(Side side) {
        return army(side).nextSlot();
    }

    private Army army(Side side) {
        return side == Side.ATTACKER ? attacker : defender;
    }

    /**
     * Freies Feld für einen beschworenen Stack: am eigenen Rand, von der Mitte nach außen, dann
     * eine Spalte weiter innen; {@code null}, wenn das Feld voll ist.
     */
    @Nullable Hex freeHexFor(Side side) {
        return freeHexFor(side, false);
    }

    /** Wie {@link #freeHexFor(Side)}; für eine zweifeldrige Kreatur muss auch das Heck frei sein. */
    @Nullable Hex freeHexFor(Side side, boolean doubleWide) {
        List<Integer> rows = rowsFromCenter();
        for (int column = 0; column < battlefield.width(); column++) {
            for (int r : rows) {
                int q = side == Side.ATTACKER ? battlefield.leftmostQ(r) + column : battlefield.rightmostQ(r) - column;
                Hex hex = new Hex(q, r);
                if (isFree(hex) && (!doubleWide || isFree(Stack.tailOf(hex, side)))) {
                    return hex;
                }
            }
        }
        return null;
    }

    /** Reihen von der Mitte nach außen, oben vor unten. */
    private List<Integer> rowsFromCenter() {
        int center = battlefield.centerRow();
        List<Integer> rows = new ArrayList<>(battlefield.height());
        rows.add(center);
        for (int offset = 1; rows.size() < battlefield.height(); offset++) {
            if (center - offset >= 0) {
                rows.add(center - offset);
            }
            if (center + offset < battlefield.height()) {
                rows.add(center + offset);
            }
        }
        return rows;
    }

    /**
     * Lässt sich der ganz gefallene Stack zurückholen? Nur, wenn sein Feld frei ist („corpse" in
     * H3, heroes.thelazy.net) und er nicht beschworen war.
     */
    boolean hasFreeCorpse(Stack stack) {
        return !stack.isAlive() && stack.startCount() > 0 && stack.leavesCorpse() && isFree(stack.position());
    }

    boolean isFree(Hex hex) {
        return battlefield().isPassable(hex) && machineAt(hex) == null
                && aliveStacks().stream().noneMatch(st -> st.occupies(hex));
    }

    /**
     * Die Kopffelder, von denen aus {@code mover} {@code target} im Nahkampf erreicht und auf denen
     * er Platz hat: neben jedem Feld des Ziels, eine zweifeldrige Kreatur auch so, dass ihr Heck
     * daneben steht. Reihenfolge in Blickrichtung des Movers ({@link Hex#neighbors(boolean)}).
     */
    public List<Hex> attackHeads(Stack mover, Stack target) {
        List<Hex> result = new ArrayList<>();
        for (Hex head : headCandidates(mover, target)) {
            if (mover.hexesAt(head).stream().noneMatch(target::occupies) && touches(mover, head, target)
                    && fits(mover, head)) {
                result.add(head);
            }
        }
        return result;
    }

    /** Die freien Nachbarn der Zielfelder, für Zweifeldrige dazu die Köpfe, deren Heck dort läge. */
    private static Set<Hex> headCandidates(Stack mover, Stack target) {
        boolean leftward = Hex.isLeftward(mover.position(), target.position());
        int forward = mover.side() == Side.ATTACKER ? 1 : -1;
        Set<Hex> heads = new LinkedHashSet<>();
        for (Hex own : target.hexes()) {
            for (Hex n : own.neighbors(leftward)) {
                if (target.occupies(n)) {
                    continue;
                }
                heads.add(n);
                if (mover.isDoubleWide()) {
                    heads.add(new Hex(n.q() + forward, n.r()));
                }
            }
        }
        return heads;
    }

    /** Stünde {@code mover} mit dem Kopf auf {@code head} neben {@code target}? */
    public static boolean touches(Stack mover, Hex head, Stack target) {
        return mover.hexesAt(head).stream().anyMatch(h -> target.distanceTo(h) == 1);
    }

    /**
     * Passt {@code mover} mit dem Kopf auf {@code head}? Alle seine Felder müssen für seine Seite
     * begehbar sein und frei von anderen Stacks und Maschinen; was er selbst schon belegt, zählt
     * als frei.
     */
    // st != mover: Identitätsvergleich auf der mutable Stack-Entity.
    @SuppressWarnings("ReferenceEquality")
    public boolean fits(Stack mover, Hex head) {
        Battlefield field = battlefieldFor(mover.side());
        for (Hex hex : mover.hexesAt(head)) {
            Stack machine = machineAt(hex);
            if (!field.isPassable(hex) || (machine != null && machine != mover)
                    || aliveStacks().stream().anyMatch(st -> st != mover && st.occupies(hex))) {
                return false;
            }
        }
        return true;
    }

    /**
     * Hat die Seite noch eigene, nicht beschworene Truppen? „If you killed all enemies but lost all
     * your army besides the summoned elementals, both sides lose the battle" (heroes.thelazy.net).
     */
    public boolean hasOwnTroops(Side side) {
        return army(side).hasOwnTroops();
    }

    /** Überlebende Kreaturen ohne Beschworene — sie verschwinden nach dem Kampf. */
    public int survivorsOf(Side side) {
        return army(side).survivors();
    }

    public List<Stack> aliveStacks() {
        List<Stack> alive = new ArrayList<>();
        for (Army army : List.of(attacker, defender)) {
            army.stacks().stream().filter(Stack::isAlive).forEach(alive::add);
        }
        return alive;
    }

    /**
     * Die lebenden Gegner dieses Stacks: wer nicht von derselben Seite gesteuert wird — ein
     * hypnotisierter Stack wechselt die Seite (Hypnotize), behält aber seinen Platz in der Liste.
     */
    public List<Stack> opponentsOf(Stack stack) {
        Side controller = stack.controller();
        List<Stack> first = stack.side() == Side.ATTACKER ? defender.stacks() : attacker.stacks();
        List<Stack> second = stack.side() == Side.ATTACKER ? attacker.stacks() : defender.stacks();
        List<Stack> alive = new ArrayList<>(first.size());
        for (List<Stack> list : List.of(first, second)) {
            for (Stack s : list) {
                if (s.isAlive() && s.controller() != controller) {
                    alive.add(s);
                }
            }
        }
        return alive;
    }


    /**
     * Single-Battle-Convenience: liefert den ersten Attacker-Stack. Im Multi-Stack-Pfad
     * sollte stattdessen {@link #attackerStacks()} verwendet werden.
     */
    public Stack getAttacker() {
        return attacker.stacks().getFirst();
    }

    /**
     * Single-Battle-Convenience: liefert den ersten Defender-Stack.
     */
    public Stack getDefender() {
        return defender.stacks().getFirst();
    }

    /** Das Feld mit den Mauern aus Sicht des Angreifers — das vorsichtigere der beiden. */
    public Battlefield battlefield() {
        return battlefieldFor(Side.ATTACKER);
    }

    public String getAttackerName() {
        return getAttacker().getName();
    }

    public String getDefenderName() {
        return getDefender().getName();
    }

    public boolean isAttackerAlive() {
        return attacker.isAlive();
    }

    public boolean isDefenderAlive() {
        return defender.isAlive();
    }

    public boolean bothAlive() {
        return isAttackerAlive() && isDefenderAlive();
    }

    public int getAttackerCount() {
        return attacker.count();
    }

    public int getDefenderCount() {
        return defender.count();
    }

    /**
     * Single-Battle-Convenience: liefert den einzigen lebenden Gegner. Wirft, wenn die Seite
     * mehr als einen lebenden Stack hat (Multi-Stack-Pfad soll {@link #opponentsOf(Stack)} nutzen).
     */
    public Stack getTarget(Stack activeStack) {
        List<Stack> opponents = opponentsOf(activeStack);
        if (opponents.size() != 1) {
            throw new IllegalStateException(
                    "getTarget(...) ist nur für 1-vs-1-Pfade definiert; gefunden: " + opponents.size()
                            + " lebende Gegner. Im Multi-Stack-Pfad opponentsOf(...) nutzen.");
        }
        return opponents.getFirst();
    }
}
