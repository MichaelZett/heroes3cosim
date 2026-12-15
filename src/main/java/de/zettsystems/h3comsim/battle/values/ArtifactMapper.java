package de.zettsystems.h3comsim.battle.values;

import de.zettsystems.h3comsim.battle.domain.Artifact;
import de.zettsystems.h3comsim.battle.domain.ArtifactEffect;
import de.zettsystems.h3comsim.battle.domain.MagicSchool;
import de.zettsystems.h3comsim.battle.domain.SkillLevel;
import de.zettsystems.h3comsim.battle.domain.Spell;
import de.zettsystems.h3comsim.battle.values.ArtifactEffectDto.EffectType;

import java.util.List;
import java.util.Set;

public final class ArtifactMapper {

    private ArtifactMapper() {
    }

    public static ArtifactDto toDto(Artifact artifact) {
        return new ArtifactDto(
                artifact,
                artifact.displayName(),
                artifact.kind(),
                artifact.rarity(),
                artifact.value(),
                artifact.stats().attack(),
                artifact.stats().defense(),
                artifact.stats().power(),
                artifact.stats().knowledge(),
                artifact.components(),
                artifact.blocks(),
                artifact.effects().stream().map(ArtifactMapper::toDto).toList());
    }

    static ArtifactEffectDto toDto(ArtifactEffect effect) {
        return switch (effect) {
            case ArtifactEffect.Luck(int value) -> number(EffectType.LUCK, value);
            case ArtifactEffect.Morale(int value) -> number(EffectType.MORALE, value);
            case ArtifactEffect.SpellDuration(int rounds) -> number(EffectType.SPELL_DURATION, rounds);
            case ArtifactEffect.MagicResistance(int percent) -> number(EffectType.MAGIC_RESISTANCE, percent);
            case ArtifactEffect.Archery(int percent) -> number(EffectType.ARCHERY, percent);
            case ArtifactEffect.Speed(int value) -> number(EffectType.SPEED, value);
            case ArtifactEffect.Health(int value) -> number(EffectType.HEALTH, value);
            case ArtifactEffect.LivingVitality(int percent) -> number(EffectType.LIVING_VITALITY, percent);
            case ArtifactEffect.SpellDamage(MagicSchool school, int percent) ->
                    new ArtifactEffectDto(EffectType.SPELL_DAMAGE, percent, school, List.of(), null);
            case ArtifactEffect.SchoolSpells(MagicSchool school) ->
                    new ArtifactEffectDto(EffectType.SCHOOL_SPELLS, null, school, List.of(), null);
            case ArtifactEffect.LevelSpells(int level) -> number(EffectType.LEVEL_SPELLS, level);
            case ArtifactEffect.GrantsSpell(Spell spell, SkillLevel level) ->
                    new ArtifactEffectDto(EffectType.GRANTS_SPELL, null, null, List.of(spell), level);
            case ArtifactEffect.SpellImmunity(Set<Spell> spells) -> new ArtifactEffectDto(EffectType.SPELL_IMMUNITY, null,
                    null, spells.stream().sorted().toList(), null);
            case ArtifactEffect.LevelImmunity(int maxLevel) -> number(EffectType.LEVEL_IMMUNITY, maxLevel);
            case ArtifactEffect.MindImmunity _ -> flag(EffectType.MIND_IMMUNITY);
            case ArtifactEffect.BlockMagic(int maxLevel) -> number(EffectType.BLOCK_MAGIC, maxLevel);
            case ArtifactEffect.NegateImmunities _ -> flag(EffectType.NEGATE_IMMUNITIES);
            case ArtifactEffect.NegateLuck _ -> flag(EffectType.NEGATE_LUCK);
            case ArtifactEffect.NegateMorale _ -> flag(EffectType.NEGATE_MORALE);
            case ArtifactEffect.NoShootingPenalty _ -> flag(EffectType.NO_SHOOTING_PENALTY);
            case ArtifactEffect.FreeShooting _ -> flag(EffectType.FREE_SHOOTING);
            case ArtifactEffect.DragonBonus(int value) -> number(EffectType.DRAGON_BONUS, value);
            case ArtifactEffect.OpeningSpell(Spell spell, int rounds) ->
                    new ArtifactEffectDto(EffectType.OPENING_SPELL, rounds, null, List.of(spell), null);
            case ArtifactEffect.AlignmentMix _ -> flag(EffectType.ALIGNMENT_MIX);
        };
    }

    private static ArtifactEffectDto number(EffectType type, int value) {
        return new ArtifactEffectDto(type, value, null, List.of(), null);
    }

    private static ArtifactEffectDto flag(EffectType type) {
        return new ArtifactEffectDto(type, null, null, List.of(), null);
    }
}
