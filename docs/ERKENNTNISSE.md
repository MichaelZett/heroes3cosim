# Erkenntnisse aus den Matrix-Läufen

Die Kurzfassung steht in der [README](../README.md#ergebnisse-in-kürze);
hier die Läufe im Einzelnen:

- [Einheiten-Matrix](#einheiten-matrix): Stacks ohne Helden, je Stück
  und je Gold.
- [Faction-Matrix: Helden und gleiches Gold](#faction-matrix-helden-und-gleiches-gold):
  Wochenproduktion mit und ohne Standardhelden, 1 und 4 Wochen.
- [Faction-Matrix: Magier, Heldenlevel, Kriegsmaschinen, Gelände](#faction-matrix-magier-heldenlevel-kriegsmaschinen-gelände).
- [Faction-Matrix: kampf-optimierter Aufstieg, mit und ohne gleiches Gold](#faction-matrix-kampf-optimierter-aufstieg-mit-und-ohne-gleiches-gold).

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

## Faction-Matrix: Helden und gleiches Gold

Stand: 2026-12-15. Die Faction-Matrix lässt die Armee jeder Fraktion gegen
die jeder anderen antreten, auf einem Feld ohne Gelände, mit Hindernissen
wie im Army-Battle. Acht Läufe mit denselben Seeds, je 40 Seeds je
geordneter Paarung und beide Solver (6480 Kämpfe je Lauf, 45–70 s):

- **Woche**: jede Armee ist ihre Wochenproduktion (Upgrade-Einheit jedes
  Tiers, Stückzahlen aus `UnitWeeklyProduction`).
- **Gold** (`equalGold`): jede Armee in ihrer Zusammensetzung auf den
  Goldwert der teuersten Woche (Tower) aufgestockt; alle liegen danach
  höchstens 55 Gold (1 Woche) bzw. 40 Gold (4 Wochen) darunter.
- **Held**: jede Armee führt den Standardhelden ihrer Fraktion (Level 1,
  ohne Zauber und Artefakte): Sorsha (Castle, Basic Leadership und
  Offense), Jenova (Rampart, Advanced Archery), Neela (Tower, Basic
  Scholar und Armorer), Nymus (Inferno), Damacon (Dungeon), Crag Hack
  (Stronghold) und Fiur (Conflux) je Advanced Offense, Tamika
  (Necropolis, Basic Necromancy und Offense), Tazar (Fortress, Advanced
  Armorer).
- **1 W / 4 W**: eine oder vier Wochen Produktion. Bei einer Woche
  verschiebt schon eine Kreatur mehr in einem kleinen Stack auf Tier 6/7
  einzelne Werte um bis zu 0.1; vier Wochen sind die robustere Lesart.

Je Fraktion 640 Kämpfe gegen die acht anderen (ohne Spiegel), eine
Differenz von 0.05 sind knapp 2 σ. Neu messen über die Oberfläche
(Faction-Matrix) oder `POST /api/experiments/faction-matrix` mit
`{"seedsPerPair": 40, "weeks": 1, "heroes": false, "equalGold": true}`
und den übrigen Kombinationen.

Gold der Wochenproduktion: Tower 14 680, Castle 14 430, Conflux 14 100,
Inferno 13 430, Dungeon 13 375, Necropolis 13 250, Rampart 12 760,
Fortress 12 740, Stronghold 12 065. Die billigste Woche hat also 18 %
weniger Gold als die teuerste.

**Strategic** (Win-Rate, Rang in Klammern; sortiert nach 1 W: Gold)

| Fraktion | 1 W: Woche | 1 W: Gold | 1 W: Held + Woche | 1 W: Held + Gold | 4 W: Woche | 4 W: Gold | 4 W: Held + Woche | 4 W: Held + Gold |
|---|---|---|---|---|---|---|---|---|
| Tower | 0.96 (1) | 0.82 (1) | 0.85 (2) | 0.57 (5) | 0.96 (1) | 0.77 (2) | 0.82 (2) | 0.47 (6) |
| Conflux | 0.88 (2) | 0.76 (2) | 0.95 (1) | 0.89 (1) | 0.71 (3) | 0.69 (5) | 0.79 (3) | 0.79 (2) |
| Stronghold | 0.38 (6) | 0.64 (3) | 0.50 (5) | 0.69 (2) | 0.37 (6) | 0.79 (1) | 0.47 (5) | 0.89 (1) |
| Castle | 0.74 (3) | 0.63 (4) | 0.71 (3) | 0.65 (3) | 0.87 (2) | 0.70 (4) | 0.90 (1) | 0.75 (3) |
| Rampart | 0.40 (5) | 0.55 (5) | 0.30 (6) | 0.38 (6) | 0.51 (4) | 0.70 (3) | 0.44 (6) | 0.56 (4) |
| Dungeon | 0.51 (4) | 0.46 (6) | 0.54 (4) | 0.58 (4) | 0.48 (5) | 0.40 (6) | 0.54 (4) | 0.51 (5) |
| Necropolis | 0.33 (7) | 0.30 (7) | 0.22 (8) | 0.19 (9) | 0.37 (7) | 0.22 (7) | 0.23 (7) | 0.17 (8) |
| Fortress | 0.17 (8) | 0.25 (8) | 0.26 (7) | 0.32 (7) | 0.10 (9) | 0.13 (8) | 0.09 (9) | 0.17 (9) |
| Inferno | 0.11 (9) | 0.08 (9) | 0.15 (9) | 0.20 (8) | 0.11 (8) | 0.10 (9) | 0.18 (8) | 0.18 (7) |

Seitenlast im Spiegel: 1 W ohne Woche 0.067, 1 W ohne Gold 0.056, 1 W Held Woche 0.075, 1 W Held Gold 0.081, 4 W ohne Woche 0.089, 4 W ohne Gold 0.083, 4 W Held Woche 0.153, 4 W Held Gold 0.069

**Greedy** (Win-Rate, Rang in Klammern; sortiert nach 1 W: Gold)

| Fraktion | 1 W: Woche | 1 W: Gold | 1 W: Held + Woche | 1 W: Held + Gold | 4 W: Woche | 4 W: Gold | 4 W: Held + Woche | 4 W: Held + Gold |
|---|---|---|---|---|---|---|---|---|
| Tower | 0.99 (1) | 0.88 (1) | 0.94 (1) | 0.76 (1) | 0.95 (1) | 0.73 (4) | 0.87 (2) | 0.57 (5) |
| Rampart | 0.44 (5) | 0.74 (2) | 0.40 (6) | 0.62 (5) | 0.52 (5) | 0.79 (2) | 0.45 (6) | 0.63 (4) |
| Castle | 0.84 (2) | 0.72 (3) | 0.80 (2) | 0.74 (2) | 0.90 (2) | 0.79 (1) | 0.92 (1) | 0.82 (1) |
| Stronghold | 0.39 (6) | 0.60 (4) | 0.45 (5) | 0.65 (4) | 0.47 (6) | 0.78 (3) | 0.50 (5) | 0.81 (2) |
| Dungeon | 0.55 (4) | 0.51 (5) | 0.54 (4) | 0.54 (6) | 0.58 (3) | 0.46 (6) | 0.54 (4) | 0.52 (6) |
| Conflux | 0.67 (3) | 0.50 (6) | 0.75 (3) | 0.66 (3) | 0.55 (4) | 0.50 (5) | 0.65 (3) | 0.67 (3) |
| Necropolis | 0.31 (7) | 0.31 (7) | 0.12 (9) | 0.19 (7) | 0.17 (8) | 0.17 (8) | 0.07 (9) | 0.07 (9) |
| Inferno | 0.16 (8) | 0.13 (8) | 0.27 (7) | 0.18 (8) | 0.31 (7) | 0.22 (7) | 0.38 (7) | 0.30 (7) |
| Fortress | 0.12 (9) | 0.07 (9) | 0.19 (8) | 0.15 (9) | 0.05 (9) | 0.04 (9) | 0.10 (8) | 0.09 (8) |

Seitenlast im Spiegel: 1 W ohne Woche 0.239, 1 W ohne Gold 0.233, 1 W Held Woche 0.181, 1 W Held Gold 0.225, 4 W ohne Woche 0.250, 4 W ohne Gold 0.289, 4 W Held Woche 0.211, 4 W Held Gold 0.272

**Was die Messung zeigt** (Strategic, wo nicht anders gesagt):

- **Ein guter Teil der Rangliste ist der Goldunterschied der Wochen.**
  Mit gleichem Gold steigen die billigen Wochen: Stronghold 0.38 → 0.64,
  Platz 6 → 3 (vier Wochen 0.37 → 0.79, Platz 1), Rampart 0.40 → 0.55
  (vier Wochen 0.51 → 0.70, Platz 4 → 3), Fortress leicht. Die teuren
  fallen: Tower 0.96 → 0.82 (vier Wochen 0.77), Castle um 0.11 bis 0.17,
  Conflux bei einer Woche um 0.12, bei vier kaum. Ohne Helden schrumpft
  der Abstand zwischen Erstem und Letztem von rund 0.85 auf 0.69 bis
  0.74, bleibt aber groß.
- **Rampart** liegt in der Woche nur in der Mitte, weil seine Woche 13 %
  weniger Gold hat als die von Tower. Mit gleichem Gold ist es in der
  oberen Hälfte (ohne Helden Strategic Platz 3 bis 5, Greedy Platz 2),
  aber nicht vorn wie in der Einheiten-Matrix. Dort gewinnen seine
  Einheiten einzeln je Gold; in der Armee zählen vermutlich Schützen,
  Flächenangriffe und Fokus mehr, und Rampart hat nur einen
  Schützen-Stack (nicht zerlegt). Mit Jenova fällt es um 0.07 bis 0.17
  zurück, weil Advanced Archery nur den Grand Elves hilft.
- **Helden** verschieben vor allem nach der Wahl des Standardhelden:
  Fraktionen mit Advanced Offense oder Armorer gewinnen (Conflux,
  Stronghold, Inferno, Fortress), Tower (Neela), Rampart (Jenova) und
  Necropolis (Tamika) verlieren. Mit Held und gleichem Gold fällt Tower
  bis auf Platz 5 bis 6.
- **Unten bleiben in allen acht Läufen und bei beiden Solvern**
  Necropolis, Fortress und Inferno (Win-Rate höchstens 0.38). Ohne
  Animate Dead, Necromancy und Zauber fehlt Necropolis sein Hebel; auch
  gleiches Gold hebt keine der drei über Platz 7.
- **Greedy** stimmt in der Richtung mit Strategic überein, hat aber eine
  viel größere Seitenlast im Spiegel (0.18 bis 0.29 gegen 0.06 bis 0.09;
  Ausreißer Strategic 4 W mit Held und Woche 0.153). Für Ranglisten ist
  Strategic die verlässlichere Spalte.

**Gegenüber der ersten Messung vom selben Tag** (vor der Korrektur des
Presets): Rampart bekam bis dahin 4 statt 5 Silver Pegasi. Die Korrektur
hebt Rampart um bis zu 0.034 (Strategic ohne Held 0.389 → 0.397), alle
anderen ändern sich um höchstens 0.016.

**Gegenüber der Messung vom 2026-10-23** (5 Seeds, nur Trends, vor dem
Umbau des Strategic-Solvers und vor Kriegsmaschinen, Teleport und den
Kreatur-Fähigkeiten): Die Richtung des Heldeneffekts hält bei Tower,
Necropolis, Rampart und Inferno, die Größe ist meist kleiner (Inferno
+0.04 statt +0.24). Dungeon gewinnt mit Held nicht mehr (damals +0.12).

**Grenzen**: Helden auf Level 1 ohne Zauber, Artefakte und
Kriegsmaschinen, kein Gelände. Gleiches Gold misst den Kaufpreis der
Kreaturen, nicht die Kosten der Gebäude oder die Ressourcen außer Gold.

## Faction-Matrix: Magier, Heldenlevel, Kriegsmaschinen, Gelände

Stand: 2026-12-16. Dieselbe Faction-Matrix wie oben, jetzt mit den Helden,
die der Simulator schon kann. Nur Strategic, 40 Seeds je geordneter
Paarung, gleiches Gold, wo nicht anders gesagt (32 Läufe, je 20–70 s).
Je Fraktion 640 Kämpfe ohne Spiegel, eine Differenz von 0.05 sind knapp
2 σ.

- **K / M**: Anführer ist der Standardheld (Kämpfer ohne Zauberbuch, wie
  oben) oder der Magier der Fraktion (`HeroCatalog.mageFor`: Caitlin,
  Elleshar, Aine, Ayden, Nagash, Sephinroth, Dessa, Andra, Gelare; mit
  Zauberbuch aus der Magiergilde).
- **L1 / L10 / L20**: Heldenlevel. Über Level 1 steigt der Held je Kampf
  zufällig auf wie im Spiel (Primärwerte, Fertigkeiten, Zauber aus der
  Gilde), gewürfelt aus dem Seed des Kampfes.
- **KM**: jeder Held mit Ballista, Munitionswagen und Sanitätszelt.
- **Heim**: jeder Kampf auf dem Heimatgelände des Verteidigers (Bonus für
  dessen Kreaturen, Hindernisse des Geländes); beide Rollen werden
  gespielt, jede Fraktion kämpft also gleich oft daheim.
- **Woche**: ohne gleiches Gold, jede Armee ist ihre Wochenproduktion.

K L1 ist bitgleich zur Spalte „Held + Gold“ der Tabelle oben.
Neu messen über die Oberfläche oder `POST /api/experiments/faction-matrix`
mit z. B. `{"seedsPerPair": 40, "solvers": ["STRATEGIC"], "weeks": 4,
"equalGold": true, "leader": "MAGE", "heroLevel": 20, "warMachines": true,
"homeTerrain": true}`.

**1 Woche, gleiches Gold: Kämpfer und Magier** (Win-Rate, Rang in Klammern; sortiert nach M L20)

| Fraktion | K L1 | K L10 | K L20 | M L1 | M L10 | M L20 |
|---|---|---|---|---|---|---|
| Conflux | 0.89 (1) | 0.79 (2) | 0.75 (2) | 0.96 (1) | 0.89 (1) | 0.88 (1) |
| Dungeon | 0.58 (4) | 0.48 (5) | 0.46 (6) | 0.54 (5) | 0.76 (2) | 0.79 (2) |
| Rampart | 0.38 (6) | 0.25 (7) | 0.28 (7) | 0.62 (4) | 0.70 (3) | 0.68 (3) |
| Tower | 0.57 (5) | 0.63 (4) | 0.65 (3) | 0.66 (2) | 0.56 (4) | 0.51 (4) |
| Inferno | 0.20 (8) | 0.20 (8) | 0.18 (8) | 0.03 (9) | 0.43 (6) | 0.45 (5) |
| Castle | 0.65 (3) | 0.68 (3) | 0.60 (4) | 0.64 (3) | 0.43 (5) | 0.41 (6) |
| Necropolis | 0.19 (9) | 0.18 (9) | 0.14 (9) | 0.40 (7) | 0.39 (7) | 0.31 (7) |
| Stronghold | 0.69 (2) | 0.82 (1) | 0.87 (1) | 0.44 (6) | 0.11 (9) | 0.20 (8) |
| Fortress | 0.32 (7) | 0.44 (6) | 0.55 (5) | 0.20 (8) | 0.16 (8) | 0.13 (9) |

Seitenlast im Spiegel: K L1 0.081, K L10 0.061, K L20 0.056, M L1 0.094, M L10 0.050, M L20 0.083

**4 Wochen, gleiches Gold: Kämpfer und Magier** (Win-Rate, Rang in Klammern; sortiert nach M L20)

| Fraktion | K L1 | K L10 | K L20 | M L1 | M L10 | M L20 |
|---|---|---|---|---|---|---|
| Conflux | 0.79 (2) | 0.72 (3) | 0.68 (3) | 0.69 (4) | 0.81 (1) | 0.80 (1) |
| Dungeon | 0.51 (5) | 0.46 (5) | 0.44 (6) | 0.38 (6) | 0.62 (3) | 0.67 (2) |
| Rampart | 0.56 (4) | 0.41 (6) | 0.38 (7) | 0.61 (5) | 0.74 (2) | 0.66 (3) |
| Tower | 0.47 (6) | 0.55 (4) | 0.62 (4) | 0.80 (1) | 0.56 (4) | 0.51 (4) |
| Stronghold | 0.89 (1) | 0.94 (1) | 0.95 (1) | 0.77 (2) | 0.54 (6) | 0.49 (5) |
| Castle | 0.75 (3) | 0.77 (2) | 0.70 (2) | 0.71 (3) | 0.56 (5) | 0.47 (6) |
| Inferno | 0.18 (7) | 0.15 (8) | 0.14 (8) | 0.12 (9) | 0.29 (7) | 0.43 (7) |
| Necropolis | 0.17 (8) | 0.14 (9) | 0.11 (9) | 0.26 (7) | 0.27 (8) | 0.33 (8) |
| Fortress | 0.17 (9) | 0.35 (7) | 0.48 (5) | 0.14 (8) | 0.09 (9) | 0.07 (9) |

Seitenlast im Spiegel: K L1 0.069, K L10 0.069, K L20 0.067, M L1 0.131, M L10 0.053, M L20 0.053

**1 Woche: Kriegsmaschinen und Gelände** (Win-Rate, Rang in Klammern; sortiert nach M L20 + KM + Heim)

| Fraktion | K L20 + KM | K L20 + KM + Heim | M L20 + KM | M L20 + KM + Heim | M L10 + KM + Heim, Woche | ohne Held + Heim |
|---|---|---|---|---|---|---|
| Conflux | 0.72 (2) | 0.72 (2) | 0.87 (1) | 0.86 (1) | 0.90 (1) | 0.80 (1) |
| Dungeon | 0.50 (6) | 0.46 (6) | 0.78 (2) | 0.77 (2) | 0.74 (2) | 0.53 (6) |
| Rampart | 0.34 (7) | 0.34 (7) | 0.66 (3) | 0.70 (3) | 0.64 (3) | 0.58 (4) |
| Inferno | 0.22 (8) | 0.27 (8) | 0.45 (5) | 0.48 (4) | 0.42 (6) | 0.15 (9) |
| Tower | 0.61 (3) | 0.61 (3) | 0.49 (4) | 0.47 (5) | 0.58 (4) | 0.74 (2) |
| Castle | 0.54 (5) | 0.53 (5) | 0.43 (6) | 0.42 (6) | 0.48 (5) | 0.61 (3) |
| Necropolis | 0.12 (9) | 0.11 (9) | 0.32 (7) | 0.29 (7) | 0.38 (7) | 0.25 (7) |
| Stronghold | 0.89 (1) | 0.85 (1) | 0.28 (8) | 0.27 (8) | 0.17 (8) | 0.57 (5) |
| Fortress | 0.56 (4) | 0.60 (4) | 0.11 (9) | 0.13 (9) | 0.12 (9) | 0.23 (8) |

Seitenlast im Spiegel: K L20 + KM 0.061, K L20 + KM + Heim 0.069, M L20 + KM 0.069, M L20 + KM + Heim 0.044, M L10 + KM + Heim, Woche 0.042, ohne Held + Heim 0.097

**4 Wochen: Kriegsmaschinen und Gelände** (Win-Rate, Rang in Klammern; sortiert nach M L20 + KM + Heim)

| Fraktion | K L20 + KM | K L20 + KM + Heim | M L20 + KM | M L20 + KM + Heim | M L10 + KM + Heim, Woche | ohne Held + Heim |
|---|---|---|---|---|---|---|
| Conflux | 0.70 (2) | 0.69 (2) | 0.79 (1) | 0.78 (1) | 0.84 (1) | 0.70 (2) |
| Rampart | 0.39 (7) | 0.39 (7) | 0.68 (2) | 0.71 (2) | 0.64 (4) | 0.68 (3) |
| Dungeon | 0.42 (6) | 0.40 (6) | 0.63 (3) | 0.64 (3) | 0.62 (5) | 0.41 (6) |
| Stronghold | 0.95 (1) | 0.94 (1) | 0.54 (4) | 0.53 (4) | 0.26 (8) | 0.79 (1) |
| Tower | 0.60 (4) | 0.57 (4) | 0.49 (5) | 0.49 (5) | 0.69 (3) | 0.68 (4) |
| Castle | 0.69 (3) | 0.64 (3) | 0.49 (6) | 0.45 (6) | 0.71 (2) | 0.63 (5) |
| Inferno | 0.17 (8) | 0.20 (8) | 0.45 (7) | 0.45 (7) | 0.34 (6) | 0.15 (9) |
| Necropolis | 0.07 (9) | 0.13 (9) | 0.31 (8) | 0.29 (8) | 0.29 (7) | 0.24 (7) |
| Fortress | 0.50 (5) | 0.52 (5) | 0.07 (9) | 0.11 (9) | 0.09 (9) | 0.19 (8) |

Seitenlast im Spiegel: K L20 + KM 0.064, K L20 + KM + Heim 0.111, M L20 + KM 0.064, M L20 + KM + Heim 0.075, M L10 + KM + Heim, Woche 0.047, ohne Held + Heim 0.089

**Was die Messung zeigt**:

- **Conflux ist die stärkste Fraktion, über alle Einstellungen.** In 31
  der 32 Läufe unter den ersten drei, 17-mal vorn, nie schlechter als
  Platz 4; Mittel 0.79 (mit Kämpfern 0.74, mit Magiern 0.84). Keine
  andere Fraktion hält sich so stabil oben.
- **Den zweiten Platz entscheidet die Heldenklasse.** Mit Kämpfern liegt
  Stronghold vorn und wird mit dem Level stärker (4 W: 0.89 → 0.95 von
  L1 zu L20): Crag Hack ist Offense-Spezialist, sein Bonus wächst mit dem
  Level. Mit Magiern fällt Stronghold ab (1 W L10 0.11, 4 W L20 0.49):
  Dessa ist schwach, die Gilde endet bei Stufe 3. Umgekehrt steigen
  Dungeon und Rampart mit Magiern in die Spitze (4 W L20 0.67 / 0.66,
  mit Kämpfern 0.44 / 0.38). Castle ist mit Kämpfern Zweiter bis
  Dritter, mit Magiern Mittelfeld.
- **Zauber sind der größte Hebel**, größer als Level, Maschinen und
  Gelände. Schon auf Level 1 hebt das Startbuch Tower (4 W: 0.47 →
  0.80, vor allem Magic Arrow mit Library); ab Level 10 ordnet die
  Magierwahl die Rangliste neu.
- **Unten bleibt Necropolis in allen 32 Läufen** (Platz 7 bis 9,
  höchstens 0.41). Inferno und Fortress sind fast immer unten, mit je
  einer Ausnahme: Fortress mit Kämpfer ab Level 20 (Tazar,
  Armorer-Spezialist, 0.48 bis 0.60), Inferno mit Magier ab Level 20
  (0.43 bis 0.48).
- **Kriegsmaschinen** verschieben meist um höchstens 0.06. Am meisten
  gewinnt Stronghold, mit beiden Heldenklassen (1 W L10 Kämpfer 0.82 →
  0.90, Magier 0.11 → 0.21; vermutlich, weil der Schaden der Ballista
  mit dem Angriff des Helden wächst). Necropolis verliert mit Kämpfer
  0.02 bis 0.06, mit Magier nicht (Ursache nicht untersucht).
- **Heimatgelände** verschiebt um höchstens 0.06, ohne Helden etwas mehr:
  Tower verliert gegenüber dem Feld ohne Gelände 0.08 bis 0.09, Castle
  0.07.
- **Mit dem Gold der Wochenproduktion** (M L10 + KM + Heim, Woche) bleibt
  Conflux vorn (0.90 / 0.84); bei 4 Wochen rücken die teuren Wochen
  Castle und Tower auf Platz 2 und 3, Stronghold fällt mit der billigsten
  Woche und dem schwachen Magier auf 0.26.

**Grenzen**: je Fraktion ein fester Held je Klasse; mit einem anderen
Magier oder Kämpfer kann sich die Mitte deutlich verschieben (Dessa,
Crag Hack). Keine Artefakte, keine Greedy-Spalte, kein Necromancy und
keine Kosten der Gebäude. Welche Wochenzahl zu welchem Level passt, legt
die Messung nicht fest; 1 und 4 Wochen zeigen dieselbe Richtung.

## Faction-Matrix: kampf-optimierter Aufstieg, mit und ohne gleiches Gold

Stand: 2026-12-16, nach dem kampf-optimierten Aufstieg (`skillChoice`
COMBAT, siehe [MECHANIK.md](MECHANIK.md)). 40 Läufe: Kämpfer und Magier,
Level 1, 10 und 20, 1 und 4 Wochen, jeweils mit dem Gold der
Wochenproduktion und mit gleichem Gold, über Level 1 je einmal mit
Aufstieg wie im Spiel (GAME) und kampf-optimiert (COMBAT). Ohne
Kriegsmaschinen und ohne Gelände; Strategic, 40 Seeds. Die Läufe mit
GAME und gleichem Gold sind bitgleich zu denen des Abschnitts davor. Die
Tabellen zeigen COMBAT (auf Level 1 gibt es keinen Aufstieg).

**1 Woche, Gold der Wochenproduktion, Aufstieg kampf-optimiert** (Win-Rate, Rang in Klammern; sortiert nach M L20)

| Fraktion | K L1 | K L10 | K L20 | M L1 | M L10 | M L20 |
|---|---|---|---|---|---|---|
| Conflux | 0.95 (1) | 0.88 (1) | 0.79 (2) | 0.99 (1) | 0.93 (1) | 0.89 (1) |
| Dungeon | 0.54 (4) | 0.49 (5) | 0.42 (6) | 0.58 (4) | 0.76 (2) | 0.76 (2) |
| Rampart | 0.30 (6) | 0.30 (7) | 0.32 (7) | 0.40 (6) | 0.61 (4) | 0.65 (3) |
| Tower | 0.85 (2) | 0.78 (2) | 0.82 (1) | 0.83 (2) | 0.64 (3) | 0.56 (4) |
| Castle | 0.71 (3) | 0.76 (3) | 0.73 (3) | 0.77 (3) | 0.48 (5) | 0.45 (5) |
| Inferno | 0.15 (9) | 0.14 (9) | 0.12 (9) | 0.04 (9) | 0.37 (7) | 0.45 (6) |
| Necropolis | 0.22 (8) | 0.18 (8) | 0.14 (8) | 0.41 (5) | 0.40 (6) | 0.30 (7) |
| Stronghold | 0.50 (5) | 0.62 (4) | 0.72 (4) | 0.29 (7) | 0.08 (9) | 0.17 (8) |
| Fortress | 0.26 (7) | 0.34 (6) | 0.44 (5) | 0.17 (8) | 0.15 (8) | 0.09 (9) |

Seitenlast im Spiegel: K L1 0.075, K L10 0.072, K L20 0.075, M L1 0.086, M L10 0.064, M L20 0.067

**4 Wochen, Gold der Wochenproduktion, Aufstieg kampf-optimiert** (Win-Rate, Rang in Klammern; sortiert nach M L20)

| Fraktion | K L1 | K L10 | K L20 | M L1 | M L10 | M L20 |
|---|---|---|---|---|---|---|
| Conflux | 0.79 (3) | 0.75 (2) | 0.67 (4) | 0.73 (3) | 0.82 (1) | 0.82 (1) |
| Dungeon | 0.54 (4) | 0.49 (5) | 0.42 (5) | 0.46 (5) | 0.63 (4) | 0.66 (2) |
| Tower | 0.82 (2) | 0.75 (3) | 0.81 (2) | 0.96 (1) | 0.77 (2) | 0.65 (3) |
| Castle | 0.90 (1) | 0.87 (1) | 0.84 (1) | 0.85 (2) | 0.72 (3) | 0.60 (4) |
| Rampart | 0.44 (6) | 0.39 (6) | 0.38 (7) | 0.48 (4) | 0.59 (5) | 0.57 (5) |
| Inferno | 0.18 (8) | 0.11 (9) | 0.10 (9) | 0.12 (9) | 0.27 (7) | 0.44 (6) |
| Necropolis | 0.23 (7) | 0.19 (8) | 0.13 (8) | 0.34 (7) | 0.35 (6) | 0.36 (7) |
| Stronghold | 0.47 (5) | 0.68 (4) | 0.75 (3) | 0.40 (6) | 0.21 (8) | 0.23 (8) |
| Fortress | 0.09 (9) | 0.26 (7) | 0.40 (6) | 0.16 (8) | 0.11 (9) | 0.07 (9) |

Seitenlast im Spiegel: K L1 0.153, K L10 0.056, K L20 0.092, M L1 0.158, M L10 0.056, M L20 0.058

**1 Woche, gleiches Gold, Aufstieg kampf-optimiert** (Win-Rate, Rang in Klammern; sortiert nach M L20)

| Fraktion | K L1 | K L10 | K L20 | M L1 | M L10 | M L20 |
|---|---|---|---|---|---|---|
| Conflux | 0.89 (1) | 0.81 (1) | 0.72 (2) | 0.96 (1) | 0.89 (1) | 0.87 (1) |
| Dungeon | 0.58 (4) | 0.52 (5) | 0.42 (7) | 0.54 (5) | 0.76 (2) | 0.78 (2) |
| Rampart | 0.38 (6) | 0.40 (7) | 0.43 (6) | 0.62 (4) | 0.68 (3) | 0.70 (3) |
| Tower | 0.57 (5) | 0.56 (4) | 0.61 (3) | 0.66 (2) | 0.59 (4) | 0.49 (4) |
| Inferno | 0.20 (8) | 0.22 (8) | 0.18 (8) | 0.03 (9) | 0.41 (6) | 0.46 (5) |
| Castle | 0.65 (3) | 0.64 (3) | 0.60 (4) | 0.64 (3) | 0.43 (5) | 0.40 (6) |
| Necropolis | 0.19 (9) | 0.12 (9) | 0.09 (9) | 0.40 (7) | 0.40 (7) | 0.32 (7) |
| Stronghold | 0.69 (2) | 0.80 (2) | 0.88 (1) | 0.44 (6) | 0.11 (9) | 0.21 (8) |
| Fortress | 0.32 (7) | 0.42 (6) | 0.55 (5) | 0.20 (8) | 0.15 (8) | 0.10 (9) |

Seitenlast im Spiegel: K L1 0.081, K L10 0.044, K L20 0.075, M L1 0.094, M L10 0.067, M L20 0.072

**4 Wochen, gleiches Gold, Aufstieg kampf-optimiert** (Win-Rate, Rang in Klammern; sortiert nach M L20)

| Fraktion | K L1 | K L10 | K L20 | M L1 | M L10 | M L20 |
|---|---|---|---|---|---|---|
| Conflux | 0.79 (2) | 0.72 (2) | 0.63 (3) | 0.69 (4) | 0.79 (1) | 0.80 (1) |
| Rampart | 0.56 (4) | 0.52 (4) | 0.52 (5) | 0.61 (5) | 0.70 (2) | 0.67 (2) |
| Dungeon | 0.51 (5) | 0.49 (6) | 0.39 (7) | 0.38 (6) | 0.64 (3) | 0.65 (3) |
| Tower | 0.47 (6) | 0.49 (5) | 0.61 (4) | 0.80 (1) | 0.53 (6) | 0.49 (4) |
| Castle | 0.75 (3) | 0.70 (3) | 0.66 (2) | 0.71 (3) | 0.54 (5) | 0.47 (5) |
| Stronghold | 0.89 (1) | 0.92 (1) | 0.95 (1) | 0.77 (2) | 0.60 (4) | 0.45 (6) |
| Inferno | 0.18 (7) | 0.15 (8) | 0.14 (8) | 0.12 (9) | 0.28 (7) | 0.42 (7) |
| Necropolis | 0.17 (8) | 0.12 (9) | 0.10 (9) | 0.26 (7) | 0.26 (8) | 0.35 (8) |
| Fortress | 0.17 (9) | 0.38 (7) | 0.49 (6) | 0.14 (8) | 0.13 (9) | 0.09 (9) |

Seitenlast im Spiegel: K L1 0.069, K L10 0.061, K L20 0.056, M L1 0.131, M L10 0.056, M L20 0.042

**Was die Messung zeigt**:

- **Conflux bleibt vorn, auch ohne gleiches Gold.** Mit dem Gold der
  Wochenproduktion im Mittel 0.83, in 12 von 20 Läufen Erster, nie
  schlechter als Platz 4; mit gleichem Gold 0.79, 11-mal Erster, ebenfalls
  nie schlechter als Platz 4.
- **Ohne gleiches Gold sind Tower und Castle Zweiter und Dritter**
  (Mittel 0.76 / 0.71, je viermal Erster): sie haben die teuersten
  Wochen. Mit Kämpfern auf 4 Wochen liegt Castle sogar vorn (0.84 bis
  0.90), mit dem Magier auf Level 1 Tower (4 W 0.96). Stronghold und
  Rampart mit den billigsten Wochen fallen ins Mittelfeld (0.43 / 0.45),
  Stronghold mit Magier bis auf 0.08.
- **Kampf-optimiert verschiebt die Rangliste wenig**, weil alle Helden
  davon profitieren: Kämpfer meist um höchstens 0.07, Magier um höchstens
  0.06. Klar gewinnt nur Rampart mit Kämpfer (+0.08 bis +0.15 in allen
  acht Läufen): Jenova verschwendet im Spiel besonders viele Aufstiege.
  Necropolis mit Kämpfer verliert 0.01 bis 0.06, weil Leadership für
  Untote nichts wert ist und die anderen mehr gewinnen.
- **Unten bleiben Necropolis, Inferno und Fortress** in beiden
  Goldvarianten (Mittel 0.22 bis 0.27).
