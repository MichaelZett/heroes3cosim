import type { ReactNode } from 'react';
import { Trans, useTranslation } from 'react-i18next';
import type { TFunction } from 'i18next';
import type { BattleEvent, Side, WarMachine } from '../../shared/api/types';

export interface SideNames {
  /** Default-Name der Attacker-Seite (Single-Battle: Stack-Name). */
  attacker: string;
  /** Default-Name der Defender-Seite. */
  defender: string;
  /**
   * Optionaler Multi-Stack-Lookup: Key `${side}-${slot}`. Wird bevorzugt vor
   * {@link attacker}/{@link defender}; fehlt der Eintrag, fällt der Lookup auf
   * die Seiten-Defaults zurück.
   */
  bySlot?: ReadonlyMap<string, string>;
}

const SIDE_CLASS: Record<Side, string> = {
  ATTACKER: 'font-semibold text-amber-300',
  DEFENDER: 'font-semibold text-blue-300',
};

function sideName(side: Side, slot: number, names: SideNames): string {
  const perSlot = names.bySlot?.get(`${side}-${slot}`);
  if (perSlot) return perSlot;
  return side === 'ATTACKER' ? names.attacker : names.defender;
}

function sideSpan(side: Side) {
  return <span className={SIDE_CLASS[side]} />;
}

/** Moral mit Vorzeichen: `+1`, `0`, `-2` — das Vorzeichen ist hier die eigentliche Information. */
function signed(morale: number): string {
  return morale > 0 ? `+${morale}` : String(morale);
}

interface EventTextProps {
  event: BattleEvent;
  names: SideNames;
}

function machineList(machines: WarMachine[] | undefined, t: TFunction): string {
  return machines?.length ? machines.map((m) => t(`warMachine.${m}`)).join(', ') : '—';
}

/** Text eines Zauber-Treffers: abgewehrt, Schaden, Heilung oder liegende Wirkung. */
function spellHitKey(
  event: BattleEvent & { type: 'SpellHit' },
):
  | 'events.spellHitResisted'
  | 'events.spellHitDamage'
  | 'events.spellHitHealed'
  | 'events.spellHitEffect'
  | 'events.spellHitSacrificed'
  | 'events.spellHitVanished' {
  if (event.spell === 'CLONE') return 'events.spellHitVanished';
  if (event.spell === 'SACRIFICE' && event.killed > 0) return 'events.spellHitSacrificed';
  if (event.resisted) return 'events.spellHitResisted';
  if (event.damage > 0) return 'events.spellHitDamage';
  if (event.healed > 0) return 'events.spellHitHealed';
  return 'events.spellHitEffect';
}

interface RenderContext {
  t: TFunction;
  names: SideNames;
}

type EventOf<K extends BattleEvent['type']> = Extract<BattleEvent, { type: K }>;
type Renderer<K extends BattleEvent['type']> = (event: EventOf<K>, ctx: RenderContext) => ReactNode;

type ActorKey =
  | 'events.wait'
  | 'events.twoBlows'
  | 'events.twoShots'
  | 'events.goodMorale'
  | 'events.badMorale'
  | 'events.fear'
  | 'events.luckyStrike';

type ActorTargetKey =
  | 'events.petrifying'
  | 'events.cursing'
  | 'events.poisoning'
  | 'events.diseasing'
  | 'events.aging'
  | 'events.bind';

/** Ereignisse, deren Text nur den handelnden Stack nennt. */
function actorOnly(i18nKey: ActorKey) {
  return (event: { actor: Side; actorSlot: number }, { names }: RenderContext) => (
    <Trans
      i18nKey={i18nKey}
      values={{ actor: sideName(event.actor, event.actorSlot ?? 0, names) }}
      components={{ actor: sideSpan(event.actor) }}
    />
  );
}

/** Ereignisse, deren Text nur Handelnden und Ziel nennt (Fähigkeiten ohne Zahlen). */
function actorOnTarget(i18nKey: ActorTargetKey) {
  return (
    event: { actor: Side; actorSlot: number; target: Side; targetSlot: number },
    { names }: RenderContext,
  ) => (
    <Trans
      i18nKey={i18nKey}
      values={{
        actor: sideName(event.actor, event.actorSlot ?? 0, names),
        target: sideName(event.target, event.targetSlot ?? 0, names),
      }}
      components={{ actor: sideSpan(event.actor), target: sideSpan(event.target) }}
    />
  );
}

function renderBattleStart(event: EventOf<'BattleStart'>, { t, names }: RenderContext): ReactNode {
  // Moral nur zeigen, wenn eine Seite überhaupt eine hat — bei 0 zu 0 wäre die
  // Zeile reines Rauschen.
  const attackerMorale = event.attackerMorale ?? 0;
  const defenderMorale = event.defenderMorale ?? 0;
  const attackerLuck = event.attackerLuck ?? 0;
  const defenderLuck = event.defenderLuck ?? 0;
  return (
    <>
      <Trans
        i18nKey="events.battleStart"
        values={{
          attacker: names.attacker,
          attackerCount: event.attacker.count,
          defender: names.defender,
          defenderCount: event.defender.count,
        }}
        components={{ actor: sideSpan('ATTACKER'), target: sideSpan('DEFENDER') }}
      />
      {(event.terrain || event.magicTerrain) && (
        <>
          {' '}
          {t('events.battleStartTerrain', {
            terrain: [
              event.terrain ? t(`terrain.${event.terrain}`) : null,
              event.magicTerrain ? t(`magicTerrain.${event.magicTerrain}`) : null,
            ]
              .filter(Boolean)
              .join(', '),
          })}
        </>
      )}
      {(event.attackerHero || event.defenderHero) && (
        <>
          {' '}
          <Trans
            i18nKey="events.battleStartHeroes"
            values={{
              attackerHero: event.attackerHero ?? '—',
              defenderHero: event.defenderHero ?? '—',
            }}
            components={{ actor: sideSpan('ATTACKER'), target: sideSpan('DEFENDER') }}
          />
        </>
      )}
      {Boolean(event.attackerWarMachines?.length || event.defenderWarMachines?.length) && (
        <>
          {' '}
          <Trans
            i18nKey="events.battleStartWarMachines"
            values={{
              attacker: machineList(event.attackerWarMachines, t),
              defender: machineList(event.defenderWarMachines, t),
            }}
            components={{ actor: sideSpan('ATTACKER'), target: sideSpan('DEFENDER') }}
          />
        </>
      )}
      {(attackerLuck !== 0 || defenderLuck !== 0) && (
        <>
          {' '}
          <Trans
            i18nKey="events.battleStartLuck"
            values={{
              attackerLuck: signed(attackerLuck),
              defenderLuck: signed(defenderLuck),
            }}
            components={{ actor: sideSpan('ATTACKER'), target: sideSpan('DEFENDER') }}
          />
        </>
      )}
      {(attackerMorale !== 0 || defenderMorale !== 0) && (
        <>
          {' '}
          <Trans
            i18nKey="events.battleStartMorale"
            values={{
              attackerMorale: signed(attackerMorale),
              defenderMorale: signed(defenderMorale),
            }}
            components={{ actor: sideSpan('ATTACKER'), target: sideSpan('DEFENDER') }}
          />
        </>
      )}
    </>
  );
}

function renderMove(event: EventOf<'Move'>, { names }: RenderContext): ReactNode {
  return (
    <Trans
      i18nKey="events.move"
      values={{
        actor: sideName(event.actor, event.actorSlot ?? 0, names),
        fromQ: event.fromQ,
        fromR: event.fromR,
        toQ: event.toQ,
        toR: event.toR,
      }}
      components={{ actor: sideSpan(event.actor) }}
    />
  );
}

function renderMoveBack(event: EventOf<'MoveBack'>, { names }: RenderContext): ReactNode {
  return (
    <Trans
      i18nKey="events.moveBack"
      values={{
        actor: sideName(event.actor, event.actorSlot ?? 0, names),
        toQ: event.toQ,
        toR: event.toR,
      }}
      components={{ actor: sideSpan(event.actor) }}
    />
  );
}

function renderShoot(event: EventOf<'Shoot'>, { names }: RenderContext): ReactNode {
  return (
    <Trans
      i18nKey="events.shoot"
      values={{
        actor: sideName(event.actor, event.actorSlot ?? 0, names),
        target: sideName(event.target, event.targetSlot ?? 0, names),
        distance: event.distance,
        damage: event.damage,
        killed: event.killed,
      }}
      components={{ actor: sideSpan(event.actor), target: sideSpan(event.target) }}
    />
  );
}

function renderMelee(event: EventOf<'Melee'>, { names }: RenderContext): ReactNode {
  return (
    <Trans
      i18nKey="events.melee"
      values={{
        actor: sideName(event.actor, event.actorSlot ?? 0, names),
        target: sideName(event.target, event.targetSlot ?? 0, names),
        damage: event.damage,
        killed: event.killed,
      }}
      components={{ actor: sideSpan(event.actor), target: sideSpan(event.target) }}
    />
  );
}

function renderRetaliation(event: EventOf<'Retaliation'>, { names }: RenderContext): ReactNode {
  return (
    <Trans
      i18nKey="events.retaliation"
      values={{
        retaliator: sideName(event.retaliator, event.retaliatorSlot ?? 0, names),
        damage: event.damage,
        killed: event.killed,
      }}
      components={{ retaliator: sideSpan(event.retaliator) }}
    />
  );
}

function renderSpellCast(event: EventOf<'SpellCast'>, { t, names }: RenderContext): ReactNode {
  return (
    <Trans
      i18nKey={event.resisted ? 'events.spellResisted' : 'events.spellCast'}
      values={{
        actor: sideName(event.actor, event.actorSlot, names),
        spell: t(`spell.${event.spell}`),
        target: sideName(event.target, event.targetSlot, names),
      }}
      components={{ actor: sideSpan(event.actor), target: sideSpan(event.target) }}
    />
  );
}

function renderHeroSpell(event: EventOf<'HeroSpell'>, { t }: RenderContext): ReactNode {
  return (
    <Trans
      i18nKey="events.heroSpell"
      values={{
        spell: t(`spell.${event.spell}`),
        level: t(`army.skillLevel${event.level}`),
        mana: event.manaLeft,
      }}
      components={{ actor: sideSpan(event.actor) }}
      context={event.actor === 'ATTACKER' ? 'attacker' : 'defender'}
    />
  );
}

function renderArtifactSpell(event: EventOf<'ArtifactSpell'>, { t }: RenderContext): ReactNode {
  return (
    <Trans
      i18nKey="events.artifactSpell"
      values={{
        artifact: event.artifactName,
        spell: t(`spell.${event.spell}`),
        level: t(`army.skillLevel${event.level}`),
      }}
      components={{ actor: sideSpan(event.actor) }}
      context={event.actor === 'ATTACKER' ? 'attacker' : 'defender'}
    />
  );
}

function renderSpellHit(event: EventOf<'SpellHit'>, { t, names }: RenderContext): ReactNode {
  return (
    <>
      {event.reflected && `${t('events.spellMirrored')} `}
      <Trans
        i18nKey={spellHitKey(event)}
        values={{
          spell: t(`spell.${event.spell}`),
          target: sideName(event.target, event.targetSlot, names),
          damage: event.damage,
          killed: event.killed,
          healed: event.healed,
        }}
        components={{ target: sideSpan(event.target) }}
      />
    </>
  );
}

function renderSummon(event: EventOf<'Summon'>): ReactNode {
  return (
    <Trans
      i18nKey={event.spell === 'CLONE' ? 'events.clone' : 'events.summon'}
      values={{ count: event.count, unit: event.stack.unitName }}
      components={{ actor: sideSpan(event.actor) }}
      context={event.actor === 'ATTACKER' ? 'attacker' : 'defender'}
    />
  );
}

function renderDispel(event: EventOf<'Dispel'>, { names }: RenderContext): ReactNode {
  return (
    <Trans
      i18nKey="events.dispel"
      values={{
        actor: sideName(event.actor, event.actorSlot, names),
        target: sideName(event.target, event.targetSlot, names),
        count: event.removed,
      }}
      components={{ actor: sideSpan(event.actor), target: sideSpan(event.target) }}
    />
  );
}

function renderBallistaShot(
  event: EventOf<'BallistaShot'>,
  { t, names }: RenderContext,
): ReactNode {
  return (
    <Trans
      i18nKey="events.ballistaShot"
      values={{
        target: sideName(event.target, event.targetSlot, names),
        damage: event.damage,
        killed: event.killed,
        extra: [
          event.doubled ? t('events.ballistaDoubled') : '',
          event.lucky ? t('events.ballistaLucky') : '',
        ]
          .filter(Boolean)
          .join(', '),
      }}
      components={{ actor: sideSpan(event.actor), target: sideSpan(event.target) }}
      context={event.actor === 'ATTACKER' ? 'attacker' : 'defender'}
    />
  );
}

function renderCatapultShot(
  event: EventOf<'CatapultShot'>,
  { t, names }: RenderContext,
): ReactNode {
  if (event.shooterSlot != null) {
    return (
      <Trans
        i18nKey="events.wallShot"
        values={{
          shooter: sideName('ATTACKER', event.shooterSlot, names),
          aimed: t(`wallPart.${event.aimed}`),
          hit: t(`wallPart.${event.hit}`),
          damage: event.damage,
          health: event.healthAfter,
        }}
        components={{ actor: sideSpan('ATTACKER') }}
      />
    );
  }
  return t('events.catapultShot', {
    aimed: t(`wallPart.${event.aimed}`),
    hit: t(`wallPart.${event.hit}`),
    damage: event.damage,
    health: event.healthAfter,
  });
}

function renderTowerShot(event: EventOf<'TowerShot'>, { t, names }: RenderContext): ReactNode {
  return (
    <Trans
      i18nKey="events.towerShot"
      values={{
        tower: t(`wallPart.${event.tower}`),
        target: sideName('ATTACKER', event.targetSlot, names),
        damage: event.damage,
        killed: event.killed,
      }}
      components={{ target: sideSpan('ATTACKER') }}
    />
  );
}

function renderQuakeHit(event: EventOf<'QuakeHit'>, { t }: RenderContext): ReactNode {
  return t('events.quakeHit', { hit: t(`wallPart.${event.hit}`), health: event.healthAfter });
}

function renderDrawbridge(event: EventOf<'Drawbridge'>, { t }: RenderContext): ReactNode {
  return t(`events.drawbridge_${event.state}`);
}

function renderMoatDamage(event: EventOf<'MoatDamage'>, { names }: RenderContext): ReactNode {
  return (
    <Trans
      i18nKey={event.mine ? 'events.mineDamage' : 'events.moatDamage'}
      values={{
        target: sideName(event.side, event.slot, names),
        damage: event.damage,
        killed: event.killed,
      }}
      components={{ target: sideSpan(event.side) }}
    />
  );
}

function renderFirstAid(event: EventOf<'FirstAid'>, { names }: RenderContext): ReactNode {
  return (
    <Trans
      i18nKey="events.firstAid"
      values={{ target: sideName(event.actor, event.targetSlot, names), healed: event.healed }}
      components={{ actor: sideSpan(event.actor), target: sideSpan(event.actor) }}
      context={event.actor === 'ATTACKER' ? 'attacker' : 'defender'}
    />
  );
}

function renderTacticsPhase(event: EventOf<'TacticsPhase'>): ReactNode {
  return (
    <Trans
      i18nKey="events.tacticsPhase"
      values={{ columns: event.columns }}
      components={{ actor: sideSpan(event.actor) }}
      context={event.actor === 'ATTACKER' ? 'attacker' : 'defender'}
    />
  );
}

function renderFieldSpell(event: EventOf<'FieldSpell'>, { t }: RenderContext): ReactNode {
  return t(event.removed ? 'events.fieldSpellRemoved' : 'events.fieldSpell', {
    spell: t(`spell.${event.spell}`),
    count: event.hexes.length,
  });
}

function renderFieldTrigger(
  event: EventOf<'FieldTrigger'>,
  { t, names }: RenderContext,
): ReactNode {
  return (
    <Trans
      i18nKey={
        event.spell === 'QUICKSAND' ? 'events.fieldTriggerQuicksand' : 'events.fieldTriggerDamage'
      }
      values={{
        target: sideName(event.side, event.slot, names),
        spell: t(`spell.${event.spell}`),
        damage: event.damage,
        killed: event.killed,
      }}
      components={{ target: sideSpan(event.side) }}
    />
  );
}

function renderAcidBreath(event: EventOf<'AcidBreath'>, { names }: RenderContext): ReactNode {
  return (
    <Trans
      i18nKey={event.damage > 0 ? 'events.acidBreathDamage' : 'events.acidBreath'}
      values={{
        actor: sideName(event.actor, event.actorSlot ?? 0, names),
        target: sideName(event.target, event.targetSlot ?? 0, names),
        damage: event.damage,
        killed: event.killed,
      }}
      components={{ actor: sideSpan(event.actor), target: sideSpan(event.target) }}
    />
  );
}

function renderDeathStare(event: EventOf<'DeathStare'>, { names }: RenderContext): ReactNode {
  return (
    <Trans
      i18nKey="events.deathStare"
      values={{
        actor: sideName(event.actor, event.actorSlot ?? 0, names),
        target: sideName(event.target, event.targetSlot ?? 0, names),
        kills: event.kills,
      }}
      components={{ actor: sideSpan(event.actor), target: sideSpan(event.target) }}
    />
  );
}

function renderThunderbolts(event: EventOf<'Thunderbolts'>, { names }: RenderContext): ReactNode {
  return (
    <Trans
      i18nKey="events.thunderbolts"
      values={{
        actor: sideName(event.actor, event.actorSlot ?? 0, names),
        target: sideName(event.target, event.targetSlot ?? 0, names),
        damage: event.damage,
      }}
      components={{ actor: sideSpan(event.actor), target: sideSpan(event.target) }}
    />
  );
}

function renderFireShield(event: EventOf<'FireShield'>, { names }: RenderContext): ReactNode {
  return (
    <Trans
      i18nKey="events.fireShield"
      values={{
        shielded: sideName(event.shielded, event.shieldedSlot ?? 0, names),
        attacker: sideName(event.attacker, event.attackerSlot ?? 0, names),
        damage: event.damage,
      }}
      components={{
        shielded: sideSpan(event.shielded),
        attacker: sideSpan(event.attacker),
      }}
    />
  );
}

function renderRebirth(event: EventOf<'Rebirth'>, { names }: RenderContext): ReactNode {
  return (
    <Trans
      i18nKey="events.rebirth"
      values={{
        actor: sideName(event.actor, event.actorSlot ?? 0, names),
        count: event.restoredCount,
      }}
      components={{ actor: sideSpan(event.actor) }}
    />
  );
}

function renderResurrection(event: EventOf<'Resurrection'>, { names }: RenderContext): ReactNode {
  return (
    <Trans
      i18nKey="events.resurrection"
      values={{
        actor: sideName(event.actor, event.actorSlot ?? 0, names),
        target: sideName(event.target, event.targetSlot ?? 0, names),
        count: event.restoredCount,
      }}
      components={{ actor: sideSpan(event.actor), target: sideSpan(event.target) }}
    />
  );
}

function renderRaiseDemons(event: EventOf<'RaiseDemons'>, { names }: RenderContext): ReactNode {
  return (
    <Trans
      i18nKey="events.raiseDemons"
      values={{
        actor: sideName(event.actor, event.actorSlot ?? 0, names),
        count: event.raisedCount,
      }}
      components={{ actor: sideSpan(event.actor) }}
    />
  );
}

function renderBattleEnd(event: EventOf<'BattleEnd'>, { t, names }: RenderContext): ReactNode {
  const winnerName = event.winner === 'DRAW' ? t('events.draw') : sideName(event.winner, 0, names);
  const winnerClass =
    event.winner === 'DRAW' ? 'font-semibold text-slate-300' : SIDE_CLASS[event.winner];
  return (
    <Trans
      i18nKey="events.battleEnd"
      values={{
        winner: winnerName,
        turns: event.turns,
        attackerSurvivors: event.attackerSurvivors,
        defenderSurvivors: event.defenderSurvivors,
      }}
      components={{ winner: <span className={winnerClass} /> }}
    />
  );
}

const RENDERERS: { [K in BattleEvent['type']]: Renderer<K> } = {
  BattleStart: renderBattleStart,
  Move: renderMove,
  MoveBack: renderMoveBack,
  Wait: actorOnly('events.wait'),
  Shoot: renderShoot,
  Melee: renderMelee,
  Retaliation: renderRetaliation,
  TwoBlows: actorOnly('events.twoBlows'),
  TwoShots: actorOnly('events.twoShots'),
  GoodMorale: actorOnly('events.goodMorale'),
  SpellCast: renderSpellCast,
  HeroSpell: renderHeroSpell,
  ArtifactSpell: renderArtifactSpell,
  SpellHit: renderSpellHit,
  Summon: renderSummon,
  Dispel: renderDispel,
  BallistaShot: renderBallistaShot,
  CatapultShot: renderCatapultShot,
  TowerShot: renderTowerShot,
  QuakeHit: renderQuakeHit,
  Drawbridge: renderDrawbridge,
  MoatDamage: renderMoatDamage,
  FirstAid: renderFirstAid,
  TacticsPhase: renderTacticsPhase,
  LuckyStrike: actorOnly('events.luckyStrike'),
  FieldSpell: renderFieldSpell,
  FieldTrigger: renderFieldTrigger,
  Fear: actorOnly('events.fear'),
  AcidBreath: renderAcidBreath,
  BadMorale: actorOnly('events.badMorale'),
  DeathStare: renderDeathStare,
  Thunderbolts: renderThunderbolts,
  Petrifying: actorOnTarget('events.petrifying'),
  Cursing: actorOnTarget('events.cursing'),
  Poisoning: actorOnTarget('events.poisoning'),
  Diseasing: actorOnTarget('events.diseasing'),
  Aging: actorOnTarget('events.aging'),
  Bind: actorOnTarget('events.bind'),
  FireShield: renderFireShield,
  Rebirth: renderRebirth,
  Resurrection: renderResurrection,
  RaiseDemons: renderRaiseDemons,
  BattleEnd: renderBattleEnd,
};

function renderEvent<K extends BattleEvent['type']>(
  event: EventOf<K>,
  ctx: RenderContext,
): ReactNode {
  const render: Renderer<K> = RENDERERS[event.type as K];
  return render(event, ctx);
}

export function EventText({ event, names }: Readonly<EventTextProps>) {
  const { t } = useTranslation();
  return <>{renderEvent(event, { t, names })}</>;
}
