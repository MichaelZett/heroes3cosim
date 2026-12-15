package de.zettsystems.h3comsim.armybattle.application;

import de.zettsystems.h3comsim.armybattle.values.FactionPresetDto;
import de.zettsystems.h3comsim.armybattle.values.StackSpec;
import de.zettsystems.h3comsim.battle.domain.Faction;
import de.zettsystems.h3comsim.battle.domain.Hero;
import de.zettsystems.h3comsim.battle.domain.HeroCatalog;
import de.zettsystems.h3comsim.battle.domain.UnitCatalog;
import de.zettsystems.h3comsim.battle.domain.UnitWeeklyProduction;
import org.springframework.stereotype.Component;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * Wochenproduktion je Fraktion als Armee: die Upgrade-Einheit jedes Tiers, Slot-Reihenfolge T7 → T1
 * (stärkster Tier auf Slot 0 / oberster Spawn-Reihe r=0). NEUTRAL hat keinen Preset.
 *
 * <p>Die Stückzahlen kommen aus {@link UnitWeeklyProduction} (Standard-Dwellings ohne
 * Horde-Gebäude), damit Faction-Matrix und Einheiten-Matrix dieselbe Woche meinen.
 */
@Component
public class FactionPresetCatalog {

    private final Map<Faction, FactionPresetDto> presets = new EnumMap<>(Faction.class);

    public FactionPresetCatalog() {
        presets.put(Faction.CASTLE, preset(Faction.CASTLE, List.of(
                "Arch Angel", "Champion", "Zealot", "Crusader",
                "Royal Griffin", "Marksman", "Halberdier")));

        presets.put(Faction.RAMPART, preset(Faction.RAMPART, List.of(
                "Gold Dragon", "War Unicorn", "Dendroid Soldier", "Silver Pegasus",
                "Grand Elf", "Battle Dwarf", "Centaur Captain")));

        presets.put(Faction.TOWER, preset(Faction.TOWER, List.of(
                "Titan", "Naga Queen", "Master Genie", "Arch Magi",
                "Iron Golem", "Obsidian Gargoyle", "Master Gremlin")));

        presets.put(Faction.INFERNO, preset(Faction.INFERNO, List.of(
                "Arch Devil", "Efreet Sultan", "Pit Lord", "Horned Demon",
                "Cerberus", "Magog", "Familiar")));

        presets.put(Faction.NECROPOLIS, preset(Faction.NECROPOLIS, List.of(
                "Ghost Dragon", "Dread Knight", "Power Lich", "Vampire Lord",
                "Wraith", "Zombie", "Skeleton Warrior")));

        presets.put(Faction.DUNGEON, preset(Faction.DUNGEON, List.of(
                "Black Dragon", "Scorpicore", "Minotaur King", "Medusa Queen",
                "Evil Eye", "Harpy Hag", "Infernal Troglodyte")));

        presets.put(Faction.STRONGHOLD, preset(Faction.STRONGHOLD, List.of(
                "Ancient Behemoth", "Cyclops King", "Thunderbird", "Ogre Magi",
                "Orc Chieftain", "Wolf Raider", "Hobgoblin")));

        presets.put(Faction.FORTRESS, preset(Faction.FORTRESS, List.of(
                "Chaos Hydra", "Wyvern Monarch", "Mighty Gorgon", "Greater Basilisk",
                "Serpent Fly", "Lizard Warrior", "Gnoll Marauder")));

        presets.put(Faction.CONFLUX, preset(Faction.CONFLUX, List.of(
                "Phoenix", "Magic Elemental", "Magma Elemental", "Energy Elemental",
                "Ice Elemental", "Storm Elemental", "Sprite")));
    }

    public List<FactionPresetDto> all() {
        return List.copyOf(presets.values());
    }

    public FactionPresetDto byFaction(Faction faction) {
        FactionPresetDto preset = presets.get(faction);
        if (preset == null) {
            throw new IllegalArgumentException("No preset for faction " + faction);
        }
        return preset;
    }

    /**
     * Der vorgeschlagene Held kommt aus dem {@link HeroCatalog} statt hier hartkodiert zu
     * stehen — so bleibt die Zuordnung Faktion → Held an genau einer Stelle.
     */
    private static FactionPresetDto preset(Faction faction, List<String> units) {
        List<StackSpec> stacks = units.stream()
                .map(name -> new StackSpec(name, UnitWeeklyProduction.forUnit(UnitCatalog.byName(name).orElseThrow())))
                .toList();
        return new FactionPresetDto(faction, stacks,
                HeroCatalog.defaultFor(faction).map(Hero::name).orElse(null));
    }
}
