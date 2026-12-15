# Erkenntnisse aus den Matrix-Läufen

## Einheiten-Matrix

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
  Hauptvorteil aus dem Spiel. Wie die Standardhelden die Fraktionen
  verschieben, zeigt die Faction-Matrix unten.
- Necromancy wirkt erst nach dem Kampf und ist nicht abgebildet.
- Im Einzelkampf fehlen die Flächenangriffe gegen mehrere Stacks
  (Cerberus, Feueratem, Magog, Lich); sie wirken erst im
  Army-vs-Army-Modus.

Die Werte gelten also unter Bedingungen ohne Helden und Zauber im
Eins-gegen-eins, nicht als allgemeine Tier-Liste für H3.

## Faction-Matrix mit und ohne Helden

Stand: 2026-12-15. Die Faction-Matrix lässt die Wochenproduktion jeder
Fraktion (Presets, eine Woche) gegen die jeder anderen antreten, auf einem
Feld ohne Gelände, mit Hindernissen wie im Army-Battle. Zwei Läufe mit denselben Seeds: einmal führt jede Armee den
Standardhelden ihrer Fraktion, einmal kämpfen beide ohne Helden. Je Lauf
40 Seeds je geordneter Paarung und beide Solver → 6480 Kämpfe, rund 35 s.
Je Fraktion 640 Kämpfe gegen die acht anderen (ohne Spiegel). Neu messen
über die Oberfläche (Faction-Matrix) oder `POST /api/experiments/faction-matrix`
mit `{"seedsPerPair": 40, "heroes": true}` bzw. `false`.

Win-Rate je Fraktion, Δ = mit minus ohne Helden. σ rechnet wie bei
unabhängigen Stichproben; weil beide Läufe dieselben Seeds nutzen, sind
die σ-Werte eher zu klein als zu groß.

| Fraktion   | Standardheld (Fertigkeiten)        | Strategic mit | ohne  | Δ      | σ    | Greedy mit | ohne  | Δ      | σ    |
|------------|------------------------------------|---------------|-------|--------|------|------------|-------|--------|------|
| Conflux    | Fiur (Adv. Offense)                | 0.953         | 0.881 | +0.072 | +4.7 | 0.753      | 0.670 | +0.083 | +3.3 |
| Tower      | Neela (Basic Scholar, Armorer)     | 0.850         | 0.959 | −0.109 | −6.8 | 0.947      | 0.992 | −0.045 | −4.8 |
| Castle     | Sorsha (Basic Leadership, Offense) | 0.711         | 0.736 | −0.025 | −1.0 | 0.805      | 0.836 | −0.031 | −1.5 |
| Dungeon    | Damacon (Adv. Offense)             | 0.542         | 0.522 | +0.020 | +0.7 | 0.542      | 0.547 | −0.005 | −0.2 |
| Stronghold | Crag Hack (Adv. Offense)           | 0.503         | 0.392 | +0.111 | +4.0 | 0.461      | 0.389 | +0.072 | +2.6 |
| Rampart    | Jenova (Adv. Archery)              | 0.273         | 0.389 | −0.116 | −4.4 | 0.372      | 0.405 | −0.033 | −1.2 |
| Fortress   | Tazar (Adv. Armorer)               | 0.266         | 0.178 | +0.087 | +3.8 | 0.205      | 0.128 | +0.077 | +3.7 |
| Necropolis | Tamika (Basic Necromancy, Offense) | 0.233         | 0.314 | −0.081 | −3.3 | 0.125      | 0.317 | −0.192 | −8.5 |
| Inferno    | Nymus (Adv. Offense)               | 0.147         | 0.105 | +0.042 | +2.3 | 0.264      | 0.173 | +0.091 | +3.9 |

Spannweite Strategic 0.806 mit, 0.855 ohne Helden; Greedy 0.822 bzw.
0.864. Seitenlast im Spiegel: Strategic 0.075 in beiden Läufen, Greedy
0.175 mit und 0.233 ohne Helden.

**Was die Messung zeigt**:

- **Die Helden ordnen die Fraktionen kaum um.** Oben stehen in beiden
  Läufen Tower, Conflux und Castle, unten Fortress, Necropolis und
  Inferno. Die Spannweite von über 0.8 kommt aus der Wochenproduktion
  selbst; die Helden verringern sie nur um rund 0.05.
- **Gewinner sind die Fraktionen, deren Held eine kampfrelevante
  Fertigkeit auf Advanced mitbringt**: Conflux, Stronghold, Inferno
  (Offense) und Fortress (Armorer), jeweils +0.04 bis +0.11 und bei
  beiden Solvern in dieselbe Richtung. Damacon (Dungeon) hat ebenfalls
  Advanced Offense, bleibt aber neutral.
- **Verlierer sind die Fraktionen mit schwachem oder unpassendem
  Helden**: Tower (Neela, nur Basic, die halbe Ausstattung ist Scholar),
  Necropolis (Tamika, Necromancy wirkt erst nach dem Kampf) und Rampart
  (Jenova, Archery hilft nur den Grand Elves). Necropolis unter Greedy
  verliert am stärksten (−0.19, −8.5 σ) und rutscht auf den letzten Platz.
- **Castle** bleibt neutral: Sorshas Basic Leadership und Offense heben
  sich gegen Gegner mit Advanced-Fertigkeiten ungefähr auf.
- Die Rangliste mit Helden misst damit zu einem guten Teil die Wahl der
  Standardhelden, nicht nur die Fraktion. Wer Fraktionen vergleichen will,
  liest besser den Lauf ohne Helden; wer wissen will, wie stark ein
  typischer Start ist, den mit.

**Gegenüber der Messung vom 2026-10-23** (5 Seeds, nur Trends, vor dem
Umbau des Strategic-Solvers und vor Kriegsmaschinen, Teleport und den
Kreatur-Fähigkeiten): Die Richtung hält bei Tower, Necropolis, Rampart
und Inferno (Strategic damals 0.76 → 0.48, 0.41 → 0.29, 0.43 → 0.30,
0.21 → 0.45), die Größe ist jetzt meist kleiner, bei Inferno deutlich
(+0.04 statt +0.24). Dungeon gewinnt nicht mehr (damals +0.12). Conflux
bleibt vorn, Fortress hinten.

**Grenzen**: eine Woche Produktion, Standardhelden auf Level 1 ohne
Zauber, Artefakte und Kriegsmaschinen, ohne Gelände. Mit mehr Wochen, anderen Helden
oder Zaubern kann sich das Bild verschieben.
