package de.zettsystems.h3comsim.battle.values;

import de.zettsystems.h3comsim.battle.domain.Artifact;
import de.zettsystems.h3comsim.battle.domain.Hero;
import de.zettsystems.h3comsim.battle.domain.HeroSpecialty;
import de.zettsystems.h3comsim.battle.domain.SecondarySkill;
import de.zettsystems.h3comsim.battle.domain.Spell;
import de.zettsystems.h3comsim.battle.domain.Unit;

import java.util.List;

public final class HeroMapper {

    private HeroMapper() {
    }

    public static HeroDto toDto(Hero hero) {
        return new HeroDto(
                hero.name(),
                hero.heroClass(),
                hero.faction(),
                hero.attack(),
                hero.defense(),
                hero.power(),
                hero.knowledge(),
                hero.skills(),
                toDto(hero.specialty()),
                hero.level(),
                List.copyOf(hero.spells()),
                hero.artifacts().artifacts().stream().map(Artifact::displayName).toList());
    }

    static HeroSpecialtyDto toDto(HeroSpecialty specialty) {
        boolean effective = specialty.effectiveInCombat();
        return switch (specialty) {
            case HeroSpecialty.Creature(Unit creature) -> new HeroSpecialtyDto(HeroSpecialtyDto.Kind.CREATURE,
                    creature.name(), creature.tier(), null, 0, 0, 0, null, effective);
            case HeroSpecialty.Skill(SecondarySkill skill) -> new HeroSpecialtyDto(HeroSpecialtyDto.Kind.SKILL,
                    null, 0, skill, 0, 0, 0, null, effective);
            case HeroSpecialty.FixedCreature(Unit creature, int attack, int defense, int damage) ->
                    new HeroSpecialtyDto(HeroSpecialtyDto.Kind.FIXED_CREATURE,
                            creature.name(), creature.tier(), null, attack, defense, damage, null, effective);
            case HeroSpecialty.Ballista _ -> new HeroSpecialtyDto(HeroSpecialtyDto.Kind.BALLISTA,
                    null, 0, null, 0, 0, 0, null, effective);
            case HeroSpecialty.CommonSpell(Spell spell, int fixedPercent) -> new HeroSpecialtyDto(HeroSpecialtyDto.Kind.SPELL,
                    null, 0, null, fixedPercent, 0, 0, spell.name(), effective);
            case HeroSpecialty.UniqueSpell(Spell spell) -> new HeroSpecialtyDto(HeroSpecialtyDto.Kind.SPELL_UNIQUE,
                    null, 0, null, 0, 0, 0, spell.name(), effective);
            case HeroSpecialty.Other(String description) -> new HeroSpecialtyDto(HeroSpecialtyDto.Kind.OTHER,
                    null, 0, null, 0, 0, 0, description, effective);
        };
    }
}
