# Erkenntnisse aus der Einheiten-Matrix

Stand: 2026-12-15. Die Einheiten-Matrix vergleicht einzelne Stacks ohne
Helden und ohne Zauber. Vier Läufe gegen denselben Pool (63
Upgrade-Einheiten, 9 Fraktionen × 7 Tiers, ohne Neutrale, Stack-Größe 20,
20 Seeds, je Match-up beide Rollen → 1953 Match-ups, ≈ 78 k Kämpfe pro
Modus, zusammen rund 7 Minuten). Neu messen lässt sich das über die
Oberfläche (Matrix-Auswertung) oder `POST /api/experiments/matrix` mit
denselben Einstellungen.

Win-Rate je Fraktion, gemittelt über alle Match-ups ihrer Einheiten:

| Rang   | EQUAL_COUNT       | EQUAL_GOLD         | WEEKLY_PRODUCTION  | EQUAL_GOLD_WEEKLY  |
|--------|-------------------|--------------------|--------------------|--------------------|
| 1      | Castle 52.0 %     | **Rampart 65.2 %** | **Rampart 55.0 %** | **Rampart 65.5 %** |
| 2      | Tower 51.8 %      | Tower 60.9 %       | Tower 54.7 %       | Tower 60.9 %       |
| 3      | Inferno 51.1 %    | Castle 56.3 %      | Castle 54.6 %      | Castle 56.2 %      |
| 4      | Rampart 51.1 %    | Stronghold 53.2 %  | Conflux 51.3 %     | Stronghold 53.6 %  |
| 5      | Dungeon 49.5 %    | Conflux 46.7 %     | Stronghold 49.5 %  | Conflux 46.7 %     |
| 6      | Stronghold 49.3 % | Inferno 46.1 %     | Inferno 46.7 %     | Inferno 45.9 %     |
| 7      | Fortress 49.2 %   | Dungeon 45.2 %     | Fortress 46.0 %    | Dungeon 45.1 %     |
| 8      | Conflux 47.6 %    | Fortress 38.0 %    | Dungeon 45.8 %     | Fortress 38.0 %    |
| 9      | Necropolis 46.5 % | Necropolis 35.2 %  | Necropolis 42.7 %  | Necropolis 35.1 %  |
| Spread | 5.5 pp            | **30.0 pp**        | 12.2 pp            | **30.4 pp**        |

**Was die Modi zeigen**:

- **EQUAL_COUNT** taugt kaum für eine Rangliste der Fraktionen: Alle neun
  liegen in einem Band von 5.5 pp um 50 %. Jede Fraktion hat eine starke
  Tier-7-Einheit (Arch Angel 100 %, Arch Devil 97 %, Ancient Behemoth und
  Titan 96 %, Black Dragon 94 %), und bei gleicher Stack-Größe mittelt
  sich das heraus.
- **EQUAL_GOLD** spreizt stark (30 pp). Rampart und Tower führen, weil
  ihre mittleren Tiers ihr Gold wert sind; die besten Einheiten je Gold
  sind Magic Elemental (97 %), Horned Demon (92 %), War Unicorn (90 %),
  Phoenix (89 %) und Iron Golem (86 %). Necropolis fällt auf 35 %: Lich,
  Black Knight und Ghost Dragon sind gemessen an ihren Werten teuer, und
  ihr eigentlicher Hebel (Necromancy, Animate Dead) wirkt in dieser Matrix
  ohne Helden nicht.
- **WEEKLY_PRODUCTION** bleibt näher an der Tier-Hierarchie (12 pp
  Spread, 7 Anomalien gegenüber 22 bei EQUAL_GOLD), weil die
  Produktionsraten den Abstand der Tiers einpreisen (14 Pikemen, aber nur
  ein Angel pro Woche).
- **EQUAL_GOLD_WEEKLY** ergibt fast dieselbe Rangfolge wie EQUAL_GOLD
  (alle Plätze gleich, höchstens 0.4 pp Unterschied). Das ist zu
  erwarten, weil sich die Wochengewichtung im Budget weitgehend aufhebt;
  der Modus prüft vor allem den Goldvergleich.

**Stabile Befunde**:

- **Rampart und Tower** sind die goldeffizientesten Fraktionen und liegen
  in drei von vier Modi auf den ersten beiden Plätzen.
- **Castle** ist in allen vier Modi unter den ersten drei.
- **Necropolis** ist in allen vier Modi Letzter, weil Necromancy, Animate
  Dead und Skeleton Transformer hier nicht wirken.
- **Magma Elemental, Wraith und Energy Elemental** sind in allen vier
  Modi Anomalien: Sie verlieren mehrheitlich gegen das nächstniedrigere
  Tier.

**Gegenüber der früheren Messung** (vor späteren Regelkorrekturen):
EQUAL_GOLD spreizt stärker (30.0 statt 23.1 pp), Rampart liegt jetzt
auch bei der Wochenproduktion vorn (vorher Castle), Necropolis ist überall
Letzter (vorher bei EQUAL_COUNT Sechster und bei der Wochenproduktion
Achter), und zu Magma Elemental kommen Wraith und Energy Elemental als
durchgehende Anomalien.

**Grenzen des Modells, die diese Zahlen verzerren**:

- Keine Helden und keine Heldenzauber (beides gibt es nur im
  Army-Battle) → Necropolis (Animate Dead), Tower (Zauber der Magi),
  Conflux und Black Dragon (Zauberimmunität) verlieren ihren
  Hauptvorteil aus dem Spiel.
- Necromancy wirkt erst nach dem Kampf und ist nicht abgebildet.
- Im Einzelkampf fehlen die Flächenangriffe gegen mehrere Stacks
  (Cerberus, Feueratem, Magog, Lich); sie wirken erst im
  Army-vs-Army-Modus.

Die Werte gelten also unter Bedingungen ohne Helden und Zauber im
Eins-gegen-eins, nicht als allgemeine Tier-Liste für H3.
