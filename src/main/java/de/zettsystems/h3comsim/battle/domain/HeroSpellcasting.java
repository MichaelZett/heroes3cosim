package de.zettsystems.h3comsim.battle.domain;

import de.zettsystems.h3comsim.battle.domain.events.Side;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.function.Predicate;

/**
 * Zauber eines Helden: was er trifft und welchen er wählt.
 *
 * <p>Ein Held zaubert „once per round" (Manual S. 45), und das kostet keinen seiner Stacks die
 * Aktion. Wirkungsbereich nach der Spell Reference (S. 64–79): Fireball und Meteor Shower treffen
 * das Zielfeld und seine Nachbarn, Inferno alles im Umkreis von zwei Feldern, Frost Ring nur die
 * Nachbarn; Chain Lightning springt zum jeweils nächsten Stack und trifft vier (Basic) bzw. fünf
 * Stacks mit jeweils halbem Schaden; Death Ripple trifft alle außer Untoten, Destroy Undead alle
 * Untoten, Armageddon alle. Resurrection und Animate Dead holen auch ganz gefallene Stacks zurück,
 * wenn ihr Feld frei ist. Flächenzauber unterscheiden nicht nach Freund und Feind. Auf Expert
 * wirken die Massenzauber ({@link Spell#massAtExpert()}) auf alle Stacks der Zielseite.
 *
 * <p>Die Wahl ist eine Solver-Heuristik: Jeder bezahlbare Zauber wird auf jedes sinnvolle Ziel
 * bewertet, der beste mit positivem Wert wird gewirkt. Schaden zählt als erwartete vernichtete
 * Kosten (Gegner minus eigene Verluste, mal Erfolgschance gegen Magieresistenz). Ein liegender
 * Zauber zählt als Anteil am Wert des Stacks: {@link #gainPercent} schätzt, um wie viel Prozent
 * er den Stack je Runde stärkt oder schwächt, {@link #ROUND_SHARE} ist der Anteil seines Werts,
 * den ein Stack je Runde im Kampf umsetzt, und die Dauer zählt bis zu {@link #EXPECTED_ROUNDS}
 * Runden. Schutz vor einer Schule und Anti-Magic zählen den Schaden, den der gegnerische Held
 * dem Stack mit seinen Zaubern und seinem Mana höchstens zufügen kann, gewichtet mit dem Anteil
 * des Stacks am eigenen Armeewert, Magic Mirror ebenso für die Zauber auf ein einzelnes Ziel;
 * Dispel zählt die aufgehobenen Wirkungen. Eine Beschwörung zählt den Goldwert der Elementare,
 * abzüglich dessen, was der gegnerische Held ihnen nehmen kann ({@link #summonValue}).
 *
 * <p>Mana: Jeder Wert wird mit der Zahl der Würfe multipliziert, die das Mana in den restlichen
 * Runden (bis {@link #EXPECTED_BATTLE_ROUNDS}) für diesen Zauber hergibt. Bei knappem Mana gewinnt
 * so zweimal Bless gegen einmal Lightning Bolt, bei reichlich Mana zählt nur der Wert. Magi und
 * Arch Magi senken die Kosten der eigenen Zauber um 2, Pegasi und Silver Pegasi heben die des
 * Gegners um 2 (Manual, Tower und Rampart), mindestens 1.
 */
final class HeroSpellcasting {

    /** Anteil seines Werts, den ein Stack je Runde an Schaden umsetzt — grob ein Fünftel. */
    static final double ROUND_SHARE = 0.2;
    /**
     * Runden, die eine Wirkung höchstens zählt. Gemessen im Spiegel-Duell mit zufällig
     * aufgestiegenen Magiern (gleiches Buch auf beiden Seiten): 2 schlägt die frühere 4 auf Level 1,
     * 5, 10, 15 und 25 mit 0.52–0.56; 1, 3 und 6 sowie ein anderer {@link #ROUND_SHARE} brachten
     * nichts Besseres. Mit 4 überschätzte die Wahl liegende Zauber und Beschwörungen gegenüber
     * sofortigem Schaden.
     */
    static final int EXPECTED_ROUNDS = 2;
    /** Runden, für die ein Held sein Mana einteilt. */
    static final int EXPECTED_BATTLE_ROUNDS = 5;
    private static final int COST_MODIFIER = 2;

    private HeroSpellcasting() {
    }

    /**
     * Ein Zauber und wen er trifft. {@code target} ist das gewählte Ziel bei Einzel- und
     * Kettenzaubern, bei Flächen- und Massenzaubern {@code null}; {@code affected} ist die
     * Reihenfolge der Treffer (bei Chain Lightning die Sprungfolge). {@code hexes} sind die Felder
     * eines Feldzaubers (Fire Wall, Force Field, Remove Obstacle), sonst leer.
     */
    record Cast(Spell spell, SkillLevel level, @Nullable Stack target, List<Stack> affected, List<Hex> hexes) {

        Cast {
            affected = List.copyOf(affected);
            hexes = List.copyOf(hexes);
        }

        Cast(Spell spell, SkillLevel level, @Nullable Stack target, List<Stack> affected) {
            this(spell, level, target, affected, List.of());
        }
    }

    /** Wie {@link #decide(Hero, Side, int, BattleSetup, int)} in der ersten Runde. */
    static @Nullable Cast decide(@Nullable Hero hero, Side side, int mana, BattleSetup setup) {
        return decide(hero, side, mana, setup, 0);
    }

    /**
     * Der beste bezahlbare Zauber für diese Seite, oder {@code null}, wenn keiner etwas bringt.
     * Ohne Helden, ohne Zauberbuch oder ohne Mana immer {@code null}.
     *
     * @param round Runde ab 0; bestimmt, für wie viele Runden das Mana noch reichen soll
     */
    static @Nullable Cast decide(@Nullable Hero hero, Side side, int mana, BattleSetup setup, int round) {
        return decide(hero, side, mana, setup, round, null);
    }

    /**
     * Wie {@link #decide(Hero, Side, int, BattleSetup, int)}; {@code active} ist der Stack, der
     * gerade am Zug ist — nur ihn kann der Held teleportieren ({@link Teleport}).
     */
    static @Nullable Cast decide(@Nullable Hero hero, Side side, int mana, BattleSetup setup, int round,
                                 @Nullable Stack active) {
        if (hero == null || hero.spells().isEmpty()) {
            return null;
        }
        int roundsLeft = Math.max(1, EXPECTED_BATTLE_ROUNDS - round);
        Cast best = null;
        double bestValue = 0;
        for (Spell spell : hero.spells()) {
            int cost = cost(spell, side, setup);
            if (cost > mana || !castable(spell, setup)) {
                continue;
            }
            int casts = cost == 0 ? roundsLeft : Math.min(roundsLeft, mana / cost);
            List<Cast> candidates = spell == Spell.TELEPORT
                    ? teleportCandidates(hero, side, active, setup)
                    : candidates(hero, side, spell, setup);
            for (Cast cast : candidates) {
                double value = value(hero, side, cast, setup) * casts;
                if (value > bestValue) {
                    best = cast;
                    bestValue = value;
                }
            }
        }
        return best;
    }

    /** Stufe, mit der der Held hier zaubert: seine eigene, auf Magic Plains und den Schul-Geländen Expert. */
    static SkillLevel castLevel(Hero hero, Spell spell, BattleSetup setup) {
        return MagicTerrain.heroLevel(setup.magicTerrain(), spell, hero.castLevel(spell));
    }

    /**
     * Auf Cursed Ground wirken Helden nur Zauber der Stufe 1 (heroes.thelazy.net, SoD); Recanter's
     * Cloak und Orb of Inhibition sperren Zauber für beide Helden ({@link BattleSetup#maxHeroSpellLevel()}).
     */
    static boolean castable(Spell spell, BattleSetup setup) {
        return (setup.magicTerrain() != MagicTerrain.CURSED_GROUND || spell.level() <= 1)
                && spell.level() <= setup.maxHeroSpellLevel();
    }

    /** Teleport nur für den Stack am Zug, und nur, wenn er dabei neben einen Gegner kommt. */
    private static List<Cast> teleportCandidates(Hero hero, Side side, @Nullable Stack active, BattleSetup setup) {
        SkillLevel level = castLevel(hero, Spell.TELEPORT, setup);
        if (active == null || active.side() != side || Teleport.destination(active, level, setup) == null) {
            return List.of();
        }
        return List.of(new Cast(Spell.TELEPORT, level, active, List.of(active)));
    }

    /**
     * Mana-Kosten für diese Seite: Magi im eigenen Heer −2, Pegasi beim Gegner +2, mindestens 1.
     * Teleport kostet je nach Water Magic des Helden 15/12/6/3; mit SoD-Kosten
     * ({@link BattleSetup#sodSpellCosts()}) wird ein Zauber billiger, sobald der Held seine Schule
     * beherrscht ({@link SodSpellCosts}).
     */
    static int cost(Spell spell, Side side, BattleSetup setup) {
        Hero hero = setup.heroOf(side);
        int cost;
        if (spell == Spell.TELEPORT && hero != null) {
            cost = Teleport.cost(hero.levelOf(SecondarySkill.WATER_MAGIC));
        } else if (setup.sodSpellCosts() && hero != null && hero.knowsSchoolOf(spell)) {
            cost = SodSpellCosts.reduced(spell);
        } else {
            cost = spell.cost();
        }
        if (anyAlive(setup.stacksOf(side), UnitSpeciality.SPELL_COST_REDUCTION)) {
            cost -= COST_MODIFIER;
        }
        if (anyAlive(setup.stacksOf(other(side)), UnitSpeciality.SPELL_COST_INCREASE)) {
            cost += COST_MODIFIER;
        }
        // Titan's Lightning Bolt kostet nichts (heroes.thelazy.net), alle übrigen mindestens 1.
        return spell == Spell.TITANS_LIGHTNING_BOLT ? 0 : Math.max(1, cost);
    }

    private static boolean anyAlive(List<Stack> stacks, UnitSpeciality speciality) {
        return stacks.stream().anyMatch(s -> s.isAlive() && s.hasSpeciality(speciality));
    }

    /** Alle sinnvollen Ziele eines Zaubers. */
    static List<Cast> candidates(Hero hero, Side side, Spell spell, BattleSetup setup) {
        SkillLevel level = castLevel(hero, spell, setup);
        if (spell == Spell.EARTHQUAKE) {
            return earthquakeCandidates(side, spell, level, setup);
        }
        if (ControlSpells.handles(spell)) {
            return ControlSpells.candidates(hero, side, spell, level, setup);
        }
        if (FieldSpells.handles(spell)) {
            return FieldSpells.candidates(side, spell, level, setup);
        }
        List<Cast> casts = new ArrayList<>();
        if (spell.kind() == Spell.Kind.OTHER) {
            return casts;
        }
        switch (spell) {
            case FIREBALL, METEOR_SHOWER, INFERNO, FROST_RING -> addAreaCasts(spell, level, setup, casts);
            case CHAIN_LIGHTNING -> enemyTargets(side, spell, setup).forEach(e ->
                    casts.add(new Cast(spell, level, e, chain(e, level == SkillLevel.BASIC ? 4 : 5, setup))));
            case SUMMON_AIR_ELEMENTAL, SUMMON_EARTH_ELEMENTAL, SUMMON_FIRE_ELEMENTAL, SUMMON_WATER_ELEMENTAL ->
                    addSummonCast(side, spell, level, setup, casts);
            case RESURRECTION, ANIMATE_DEAD -> {
                List<Stack> targets = new ArrayList<>(alive(setup.stacksOf(side)));
                setup.stacksOf(side).stream().filter(setup::hasFreeCorpse).forEach(targets::add);
                addSingleCasts(spell, level, targets, casts);
            }
            case DISPEL -> addDispelCasts(side, spell, level, setup, casts);
            case DEATH_RIPPLE, DESTROY_UNDEAD, ARMAGEDDON -> addMassDamageCast(side, spell, level, setup, casts);
            default -> addDirectCasts(side, spell, level, setup, casts);
        }
        return casts;
    }

    private static List<Cast> earthquakeCandidates(Side side, Spell spell, SkillLevel level, BattleSetup setup) {
        List<Cast> casts = new ArrayList<>();
        Siege siege = setup.siege();
        if (siege != null && side == Side.ATTACKER && !siege.hasBreach()) {
            casts.add(new Cast(spell, level, null, List.of()));
        }
        return casts;
    }

    /** Lebende Gegner; für Einzelziel-Schadenszauber auch die gegnerischen Kriegsmaschinen, außer für Implosion. */
    private static List<Stack> enemyTargets(Side side, Spell spell, BattleSetup setup) {
        List<Stack> enemies = alive(setup.stacksOf(other(side)));
        if (spell.kind() != Spell.Kind.DAMAGE || !singleTarget(spell)) {
            return enemies;
        }
        List<Stack> withMachines = new ArrayList<>(enemies);
        for (Stack machine : setup.machinesOf(other(side))) {
            if (machine.isAlive() && !SpellResistance.isImmune(machine, spell, side, setup)) {
                withMachines.add(machine);
            }
        }
        return withMachines;
    }

    private static void addSingleCasts(Spell spell, SkillLevel level, List<Stack> targets, List<Cast> casts) {
        targets.forEach(t -> casts.add(new Cast(spell, level, t, List.of(t))));
    }

    private static void addAreaCasts(Spell spell, SkillLevel level, BattleSetup setup, List<Cast> casts) {
        for (Hex center : centers(setup)) {
            List<Stack> hit = inArea(spell, center, setup);
            if (!hit.isEmpty()) {
                casts.add(new Cast(spell, level, null, hit));
            }
        }
    }

    private static void addSummonCast(Side side, Spell spell, SkillLevel level, BattleSetup setup, List<Cast> casts) {
        Unit kind = setup.summonedKindOf(side);
        Unit summoned = summonedUnit(spell);
        if ((kind == null || kind.equals(summoned)) && setup.freeHexFor(side, summoned.doubleWide()) != null) {
            casts.add(new Cast(spell, level, null, List.of()));
        }
    }

    /** Basic nur auf eigene Stacks, Advanced auf jeden, Expert auf alle (Manual S. 76). */
    private static void addDispelCasts(Side side, Spell spell, SkillLevel level, BattleSetup setup, List<Cast> casts) {
        if (level == SkillLevel.EXPERT) {
            casts.add(new Cast(spell, level, null, setup.aliveStacks()));
        } else {
            addSingleCasts(spell, level, level == SkillLevel.BASIC ? alive(setup.stacksOf(side)) : setup.aliveStacks(),
                    casts);
        }
    }

    private static void addMassDamageCast(Side side, Spell spell, SkillLevel level, BattleSetup setup,
                                          List<Cast> casts) {
        List<Stack> hit = setup.spellTargets().stream()
                .filter(s -> !SpellResistance.isImmune(s, spell, side, setup))
                .filter(s -> spell == Spell.ARMAGEDDON
                        || (spell == Spell.DESTROY_UNDEAD) == s.unit().isUndead())
                .toList();
        if (!hit.isEmpty()) {
            casts.add(new Cast(spell, level, null, hit));
        }
    }

    private static void addDirectCasts(Side side, Spell spell, SkillLevel level, BattleSetup setup, List<Cast> casts) {
        List<Stack> targets = new ArrayList<>(spell.beneficial() ? alive(setup.stacksOf(side))
                : enemyTargets(side, spell, setup));
        if (BallistaSpells.SPELLS.contains(spell)) {
            Stack ballista = setup.working(spell.beneficial() ? side : other(side), WarMachine.BALLISTA);
            if (ballista != null) {
                targets.add(ballista);
            }
        }
        if (spell.massAtExpert() && level == SkillLevel.EXPERT) {
            casts.add(new Cast(spell, level, null, targets));
        } else {
            addSingleCasts(spell, level, targets, casts);
        }
    }

    /**
     * Glückspunkte, die Fortune bringt: der Zauberwert oder der Spezialistenbonus, höchstens bis zum Glücksmaximum.
     * Bewusst kein {@code Math.clamp}: Bei vollem Glück liegt die Obergrenze unter der Untergrenze, das Ergebnis ist 0.
     */
    static int fortuneLuckGain(SkillLevel level, int bonus, int currentLuck) {
        int gain = Math.max(SpellDamage.byLevel(level, 1, 2, 2), bonus);
        int headroom = ArmyLuck.MAX - currentLuck;
        return Math.min(headroom, gain);
    }

    /** Mittelpunkte für Flächenzauber: die Felder aller Stacks und Maschinen und deren Nachbarn. */
    private static Set<Hex> centers(BattleSetup setup) {
        Set<Hex> centers = new LinkedHashSet<>();
        for (Stack stack : setup.spellTargets()) {
            for (Hex own : stack.hexes()) {
                centers.add(own);
                for (Hex n : own.neighbors()) {
                    if (setup.battlefield().contains(n)) {
                        centers.add(n);
                    }
                }
            }
        }
        return centers;
    }

    static List<Stack> inArea(Spell spell, Hex center, BattleSetup setup) {
        int min = spell == Spell.FROST_RING ? 1 : 0;
        int max = spell == Spell.INFERNO ? 2 : 1;
        return setup.spellTargets().stream()
                .filter(s -> {
                    int d = s.distanceTo(center);
                    return d >= min && d <= max;
                })
                .toList();
    }

    /**
     * Sprungfolge von Chain Lightning: vom Ziel jeweils zum nächsten noch nicht getroffenen Stack,
     * gleich welcher Seite, Kriegsmaschinen eingeschlossen; bei gleichem Abstand der zuerst
     * gelistete.
     */
    // s != current: Identitätsvergleich auf der mutable Stack-Entity.
    @SuppressWarnings("ReferenceEquality")
    static List<Stack> chain(Stack first, int strikes, BattleSetup setup) {
        List<Stack> hit = new ArrayList<>();
        hit.add(first);
        Stack current = first;
        while (hit.size() < strikes) {
            Stack next = null;
            int bestDistance = Integer.MAX_VALUE;
            for (Stack s : setup.spellTargets()) {
                int d = s.distanceTo(current);
                if (!hit.contains(s) && d < bestDistance) {
                    next = s;
                    bestDistance = d;
                }
            }
            if (next == null) {
                break;
            }
            hit.add(next);
            current = next;
        }
        return hit;
    }

    /** Grundschaden für den {@code index}-ten Treffer: bei Chain Lightning je Sprung halbiert. */
    static int baseDamage(Cast cast, int power, int index) {
        int base = SpellDamage.base(cast.spell(), cast.level(), power);
        return cast.spell() == Spell.CHAIN_LIGHTNING ? base >> index : base;
    }

    /** Holen Gefallene zurück, auch ganz gefallene Stacks. */
    static boolean revives(Spell spell) {
        return spell == Spell.RESURRECTION || spell == Spell.ANIMATE_DEAD;
    }

    /**
     * Lebenspunkte, die {@code amount} dem Stack zurückgibt: höchstens, was ihm fehlt; ein ganz
     * gefallener Stack braucht mindestens eine ganze Kreatur ({@link Stack#heal}).
     */
    static int restorable(Stack s, int amount) {
        if (!s.isAlive() && amount < s.maxHealth()) {
            return 0;
        }
        return Math.min(amount, s.missingHealth());
    }

    /** Heilung des Helden auf dieses Ziel, mit dem Aufschlag seiner Spezialität. */
    static int healing(Hero hero, Spell spell, SkillLevel level, Stack target) {
        return healing(spell, level, hero.spellPower())
                * (100 + hero.specialty().spellEffectPercent(spell, hero.level(), target.unit())) / 100;
    }

    /** Heilung von Cure, Animate Dead und Resurrection (Manual S. 64 ff.). */
    static int healing(Spell spell, SkillLevel level, int power) {
        return switch (spell) {
            case CURE -> power * 5 + SpellDamage.byLevel(level, 10, 20, 30);
            case ANIMATE_DEAD -> power * 50 + SpellDamage.byLevel(level, 30, 60, 160);
            case RESURRECTION -> power * 50 + SpellDamage.byLevel(level, 40, 80, 160);
            default -> 0;
        };
    }

    /** Das Elementar, das ein Beschwörungszauber ruft. */
    static Unit summonedUnit(Spell spell) {
        return switch (spell) {
            case SUMMON_AIR_ELEMENTAL -> UnitCatalog.AIR_ELEMENTAL;
            case SUMMON_EARTH_ELEMENTAL -> UnitCatalog.EARTH_ELEMENTAL;
            case SUMMON_FIRE_ELEMENTAL -> UnitCatalog.FIRE_ELEMENTAL;
            case SUMMON_WATER_ELEMENTAL -> UnitCatalog.WATER_ELEMENTAL;
            default -> throw new IllegalArgumentException(spell + " summons nothing");
        };
    }

    /**
     * Was eine Beschwörung bringt: der Goldwert der Elementare, je Runde mit {@link #ROUND_SHARE}
     * umgesetzt, abzüglich dessen, was der gegnerische Held ihnen mit seinem schlimmsten Zauber
     * nimmt. So fallen Elementare aus, die gegen seine Zauber empfindlich sind (Fire gegen Ice
     * Bolt, Air gegen Lightning Bolt), und immune gewinnen. Das Tempo zählt nicht: eine Fassung,
     * die schnelle Elementare gegen Schützen bevorzugte, verlor gegen „immer Earth" 0.386
     * (−4.77 σ, {@code SpellImpactTest}).
     */
    static double summonValue(Spell spell, SkillLevel level, Hero hero, Side side, BattleSetup setup) {
        Hex hex = setup.freeHexFor(side, summonedUnit(spell).doubleWide());
        if (hex == null) {
            return 0;
        }
        Stack probe = new Stack(summonedUnit(spell), summonCount(level, hero.spellPower()), hex, side,
                setup.nextSlot(side));
        double value = stackValue(probe);
        double harmShare = value == 0 ? 0 : Math.min(1, threat(probe, s -> true, setup) / value);
        return value * ROUND_SHARE * EXPECTED_ROUNDS * (1 - harmShare);
    }

    /**
     * Earthquake lohnt, wenn es eine Bresche schlägt: dann kommen die eigenen Nahkämpfer am Boden
     * früher an den Feind. Bewertet wie eine Beschwörung — ihr Wert, ein Rundenanteil davon für die
     * erwarteten Runden — mal der Chance, dass die Treffer ein Segment oder das Tor einreißen.
     */
    static double earthquakeValue(SkillLevel level, Side side, BattleSetup setup) {
        Siege siege = setup.siege();
        if (siege == null) {
            return 0;
        }
        double waiting = setup.stacksOf(side).stream().filter(WallShots::waitsOutside)
                .mapToDouble(HeroSpellcasting::stackValue).sum();
        return Earthquake.breachChance(siege, Earthquake.hits(level)) * waiting * ROUND_SHARE * EXPECTED_ROUNDS;
    }

    /** Power × 2/3/4 Elementare (Manual S. 66 ff.). */
    static int summonCount(SkillLevel level, int power) {
        return power * SpellDamage.byLevel(level, 2, 3, 4);
    }

    /** Magic Mirror (Manual S. 66): 20/30/40 % Chance, einen feindlichen Zauber umzulenken. */
    static int mirrorPercent(ActiveSpell mirror) {
        return mirror.byLevel(20, 30, 40);
    }

    /**
     * Wirkt der Zauber auf genau ein gewähltes Ziel? Nur solche lenkt Magic Mirror um: Magic
     * Arrow, die Bolts, Implosion und feindliche Wirkungen, wenn sie nicht als Massenzauber kommen.
     */
    static boolean singleTarget(Spell spell) {
        return switch (spell) {
            case MAGIC_ARROW, LIGHTNING_BOLT, ICE_BOLT, IMPLOSION -> true;
            default -> spell.kind() == Spell.Kind.EFFECT && !spell.beneficial();
        };
    }

    /** Erwarteter Nutzen in Gold; eigene Verluste zählen negativ. */
    static double value(Hero hero, Side side, Cast cast, BattleSetup setup) {
        Spell spell = cast.spell();
        if (spell.kind() == Spell.Kind.SUMMON) {
            return summonValue(spell, cast.level(), hero, side, setup);
        }
        if (spell == Spell.EARTHQUAKE) {
            return earthquakeValue(cast.level(), side, setup);
        }
        if (spell == Spell.TELEPORT) {
            return Teleport.value(Objects.requireNonNull(cast.target()), setup);
        }
        if (ControlSpells.handles(spell)) {
            return ControlSpells.value(hero, side, cast, setup);
        }
        if (FieldSpells.handles(spell)) {
            return FieldSpells.value(hero, side, cast, setup);
        }
        double total = 0;
        for (int i = 0; i < cast.affected().size(); i++) {
            Stack s = cast.affected().get(i);
            double chance = successChance(spell, s, side, setup);
            if (chance > 0) {
                total += chance * valueOn(hero, side, cast, i, s, setup);
            }
        }
        return total;
    }

    /** Nutzen auf dem {@code index}-ten getroffenen Stack, falls der Zauber wirkt. */
    private static double valueOn(Hero hero, Side side, Cast cast, int index, Stack s, BattleSetup setup) {
        Spell spell = cast.spell();
        if (spell == Spell.DISPEL) {
            return dispelValue(s, side, setup);
        }
        double value = switch (spell.kind()) {
            case DAMAGE -> damageValue(hero, side, spell, baseDamage(cast, hero.spellPower(), index), s, setup);
            case INSTANT -> instantValue(hero, spell, cast.level(), s);
            case EFFECT -> effectValue(hero, spell, cast.level(), s, setup);
            case SUMMON, OTHER -> 0;
        };
        return (s.side() == side ? -1 : 1) * (spell.beneficial() ? -1 : 1) * value;
    }

    /**
     * Chance, dass der Zauber dieser Seite auf dem Stack wirkt: 0 bei Immunität, sonst gegen die
     * Resistenz; Dispel auf eigene Stacks würfelt nicht.
     */
    static double successChance(Spell spell, Stack target, Side casterSide, BattleSetup setup) {
        if (SpellResistance.isImmune(target, spell, casterSide, setup)) {
            return 0;
        }
        if (spell.beneficial() || (spell == Spell.DISPEL && target.side() == casterSide)) {
            return 1;
        }
        return (100 - SpellResistance.resistancePercent(target, casterSide, setup)) / 100.0;
    }

    private static double damageValue(Hero caster, Side casterSide, Spell spell, int baseDamage, Stack s,
                                      BattleSetup setup) {
        return Math.min(SpellDamage.toTarget(spell, baseDamage, caster, s, casterSide, setup), totalHealth(s))
                * costPerHealth(s);
    }

    /**
     * Dispel hebt alle Zauber auf: auf einem eigenen Stack zählen die negativen als Gewinn und die
     * nützlichen als Verlust, auf einem gegnerischen umgekehrt.
     */
    private static double dispelValue(Stack s, Side casterSide, BattleSetup setup) {
        double net = 0;
        for (ActiveSpell active : s.activeSpells()) {
            double v = lastingValue(active, s, setup);
            net += active.spell().beneficial() ? v : -v;
        }
        return s.side() == casterSide ? -net : net;
    }

    private static double instantValue(Hero hero, Spell spell, SkillLevel level, Stack s) {
        int amount = healing(hero, spell, level, s);
        return switch (spell) {
            case CURE -> {
                double negatives = 0;
                for (ActiveSpell active : s.activeSpells()) {
                    if (!active.spell().beneficial()) {
                        negatives += lastingValue(active, s, null);
                    }
                }
                yield Math.min(amount, s.topMissingHealth()) * costPerHealth(s) + negatives;
            }
            case ANIMATE_DEAD -> s.unit().isUndead() ? restorable(s, amount) * costPerHealth(s) : 0;
            case RESURRECTION -> s.unit().isResurrectable() ? restorable(s, amount) * costPerHealth(s) : 0;
            default -> 0;
        };
    }

    private static double effectValue(Hero hero, Spell spell, SkillLevel level, Stack s, BattleSetup setup) {
        if (spell != Spell.DISRUPTING_RAY && s.hasSpell(spell)) {
            return 0;
        }
        int rounds = Math.min(spell == Spell.DISRUPTING_RAY ? EXPECTED_ROUNDS : hero.spellDuration(), EXPECTED_ROUNDS);
        if (spell == Spell.ANTI_MAGIC || spell == Spell.MAGIC_MIRROR || protectedSchool(spell) != null) {
            return protectionValue(spell, level, s, setup) * rounds;
        }
        int bonus = hero.specialty().spellEffectBonus(spell, hero.level(), s.unit());
        if (s.isWarMachine()) {
            return BallistaSpells.gainPercent(spell, level, bonus, s, setup) / 100
                    * BallistaSpells.roundValue(s, setup) * rounds;
        }
        double gain = gainPercent(spell, level, bonus, s, setup);
        return gain <= 0 ? 0 : gain / 100 * ROUND_SHARE * stackValue(s) * rounds;
    }

    /** Wert eines liegenden Zaubers für seine restlichen Runden. */
    private static double lastingValue(ActiveSpell active, Stack s, @Nullable BattleSetup setup) {
        Spell spell = active.spell();
        int bonus = spell == Spell.DISRUPTING_RAY ? active.amount() - active.byLevel(3, 4, 5) : active.amount();
        return Math.max(0, gainPercent(spell, active.level(), bonus, s, setup)) / 100 * ROUND_SHARE
                * stackValue(s) * Math.min(active.roundsLeft(), EXPECTED_ROUNDS);
    }

    private static @Nullable MagicSchool protectedSchool(Spell spell) {
        return switch (spell) {
            case PROTECTION_FROM_AIR -> MagicSchool.AIR;
            case PROTECTION_FROM_EARTH -> MagicSchool.EARTH;
            case PROTECTION_FROM_FIRE -> MagicSchool.FIRE;
            case PROTECTION_FROM_WATER -> MagicSchool.WATER;
            default -> null;
        };
    }

    /**
     * Was Schutz vor einer Schule, Anti-Magic oder Magic Mirror je Runde abwendet: der schlimmste Zauber, den der
     * gegnerische Held bezahlen kann, gewichtet mit dem Anteil des Stacks am eigenen Armeewert —
     * so wahrscheinlich trifft es gerade ihn.
     */
    private static double protectionValue(Spell spell, SkillLevel level, Stack s, BattleSetup setup) {
        MagicSchool school = protectedSchool(spell);
        double averted;
        if (school != null) {
            int percent = SpellDamage.byLevel(level, 30, 50, 50);
            averted = threat(s, e -> e.kind() == Spell.Kind.DAMAGE && e.school() == school, setup) * percent / 100;
        } else if (spell == Spell.MAGIC_MIRROR) {
            // Was umgelenkt wird, trifft obendrein einen Gegner — hier nur das Abgewendete gezählt.
            int percent = SpellDamage.byLevel(level, 20, 30, 40);
            averted = threat(s, HeroSpellcasting::singleTarget, setup) * percent / 100;
        } else {
            int maxLevel = SpellDamage.byLevel(level, 3, 4, 5);
            averted = threat(s, e -> e.level() <= maxLevel, setup);
        }
        return averted * ownShare(s, setup);
    }

    /**
     * Der größte Schaden in Gold, den der gegnerische Held diesem Stack mit einem der erfassten
     * feindlichen Zauber zufügen kann, solange sein Mana reicht; 0 ohne gegnerischen Helden.
     */
    static double threat(Stack s, Predicate<Spell> which, BattleSetup setup) {
        Side enemy = other(s.side());
        Hero foe = setup.heroOf(enemy);
        if (foe == null) {
            return 0;
        }
        int mana = setup.manaOf(enemy);
        double worst = 0;
        for (Spell spell : foe.spells()) {
            if (spell.beneficial() || !which.test(spell) || cost(spell, enemy, setup) > mana
                    || !castable(spell, setup)) {
                continue;
            }
            SkillLevel level = castLevel(foe, spell, setup);
            double harm = switch (spell.kind()) {
                case DAMAGE -> damageValue(foe, enemy, spell, SpellDamage.base(spell, level, foe.spellPower()), s, setup);
                case EFFECT -> Math.max(0, gainPercent(spell, level,
                        foe.specialty().spellEffectBonus(spell, foe.level(), s.unit()), s, setup))
                        / 100 * ROUND_SHARE * stackValue(s);
                case INSTANT, SUMMON, OTHER -> 0;
            };
            worst = Math.max(worst, harm * successChance(spell, s, enemy, setup));
        }
        return worst;
    }

    private static double ownShare(Stack s, BattleSetup setup) {
        double all = 0;
        for (Stack ally : setup.stacksOf(s.side())) {
            all += ally.isAlive() ? stackValue(ally) : 0;
        }
        return all == 0 ? 0 : stackValue(s) / all;
    }

    /**
     * Geschätzte Wirkung je Runde in Prozent: wie viel mehr Schaden der Stack macht bzw. wie viel
     * weniger er nimmt. Grundlage sind die Werte der Spell Reference und die Faustregel 5 % je
     * Punkt Attack, 2,5 % je Punkt Defense (Manual S. 33). 0, wo der Zauber nichts bewirkt.
     */
    static double gainPercent(Spell spell, SkillLevel level, Stack s, @Nullable BattleSetup setup) {
        return gainPercent(spell, level, 0, s, setup);
    }

    /**
     * Wie {@link #gainPercent(Spell, SkillLevel, Stack, BattleSetup)}, mit den Zusatzpunkten einer
     * Spezialität ({@link HeroSpecialty#spellEffectBonus}).
     */
    static double gainPercent(Spell spell, SkillLevel level, int bonus, Stack s, @Nullable BattleSetup setup) {
        Unit unit = s.unit();
        boolean shooter = s.canShoot();
        double spread = unit.minDamage() < unit.maxDamage()
                ? 100.0 * (unit.maxDamage() - unit.minDamage()) / (unit.maxDamage() + unit.minDamage()) : 0;
        int attackPoints = SpellDamage.byLevel(level, 3, 6, 6) + bonus;
        return switch (spell) {
            case BLESS -> spread + bonus;
            case CURSE -> spread;
            case BLOODLUST -> shooter ? 0 : 5.0 * attackPoints;
            case PRECISION -> shooter ? 5.0 * attackPoints : 0;
            case WEAKNESS -> 5.0 * attackPoints;
            case SHIELD -> SpellDamage.byLevel(level, 15, 30, 30);
            case HASTE -> 5.0 * (SpellDamage.byLevel(level, 3, 5, 5) + bonus);
            case STONE_SKIN -> 2.5 * attackPoints;
            case AIR_SHIELD -> SpellDamage.byLevel(level, 25, 50, 50) * shooterShare(s, setup);
            case PRAYER -> 10.0 * (SpellDamage.byLevel(level, 2, 4, 4) + bonus);
            case FORTUNE -> 4.0 * fortuneLuckGain(level, bonus, s.getLuck());
            case MISFORTUNE -> 4.0 * Math.min(s.getLuck() - ArmyLuck.MIN, SpellDamage.byLevel(level, 1, 2, 2));
            case MIRTH -> !unit.hasFixedZeroMorale() && s.getMorale() < ArmyMorale.MAX
                    ? SpellDamage.byLevel(level, 4, 8, 8) : 0;
            case SORROW -> !unit.hasFixedZeroMorale() && s.getMorale() > ArmyMorale.MIN
                    ? SpellDamage.byLevel(level, 4, 8, 8) : 0;
            case COUNTERSTRIKE -> s.hasSpeciality(UnitSpeciality.COUNTERSTRIKE_UNLIMITED) || shooter
                    ? 0 : SpellDamage.byLevel(level, 10, 20, 20);
            case FIRE_SHIELD -> shooter ? 0 : 10;
            case SLAYER -> 5.0 * (8 + bonus) * slayerShare(s, level, setup);
            case SLOW -> shooter ? 5 : SpellDamage.byLevel(level, 30, 50, 50);
            case BLIND -> s.isAbleToAct() ? 70 : 0;
            case DISRUPTING_RAY -> 5.0 * (SpellDamage.byLevel(level, 3, 4, 5) + bonus);
            case FORGETFULNESS -> shooter ? SpellDamage.byLevel(level, 50, 80, 80) : 0;
            default -> 0;
        };
    }

    /** Anteil der Gegner (nach Wert), die schießen — wogegen Air Shield schützt. */
    private static double shooterShare(Stack s, @Nullable BattleSetup setup) {
        return enemyShare(s, setup, Stack::canShoot);
    }

    private static double slayerShare(Stack s, SkillLevel level, @Nullable BattleSetup setup) {
        return enemyShare(s, setup, e -> Stack.isSlayerTarget(e.unit(), level));
    }

    private static double enemyShare(Stack s, @Nullable BattleSetup setup, Predicate<Stack> which) {
        if (setup == null) {
            return 0;
        }
        double all = 0;
        double matching = 0;
        for (Stack e : setup.opponentsOf(s)) {
            double v = stackValue(e);
            all += v;
            if (which.test(e)) {
                matching += v;
            }
        }
        return all == 0 ? 0 : matching / all;
    }

    static int totalHealth(Stack s) {
        return s.isAlive() ? (s.getCount() - 1) * s.maxHealth() + s.getCurrentHealth() : 0;
    }

    static double costPerHealth(Stack s) {
        return (double) s.unit().cost() / s.maxHealth();
    }

    static double stackValue(Stack s) {
        return totalHealth(s) * costPerHealth(s);
    }

    private static List<Stack> alive(List<Stack> stacks) {
        return stacks.stream().filter(Stack::isAlive).toList();
    }

    static Side other(Side side) {
        return side == Side.ATTACKER ? Side.DEFENDER : Side.ATTACKER;
    }
}
