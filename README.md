# heroes3-combat-simulator

[![Build](https://github.com/MichaelZett/heroes3cosim/actions/workflows/ci.yml/badge.svg?branch=master)](https://github.com/MichaelZett/heroes3cosim/actions/workflows/ci.yml?query=branch%3Amaster)
[![Quality Gate](https://sonarcloud.io/api/project_badges/measure?project=MichaelZett_heroes3cosim&metric=alert_status)](https://sonarcloud.io/project/overview?id=MichaelZett_heroes3cosim)
[![Coverage](https://sonarcloud.io/api/project_badges/measure?project=MichaelZett_heroes3cosim&metric=coverage)](https://sonarcloud.io/component_measures?id=MichaelZett_heroes3cosim&metric=coverage)

Ein **Kampfsimulator für *Heroes of Might and Magic III***: Zwei Armeen
rein, Ergebnis und vollständiges Replay raus. Die Engine rechnet nach den
Regeln des Spiels (RoE-Manual, heroes.thelazy.net, VCMI). Kämpfe laufen
ohne Spielereingabe über einen Auto-Solver und sind deterministisch:
Derselbe Seed ergibt denselben Ablauf.

Ziel sind belastbare Vergleiche von Truppen, Helden und Fraktionen über
viele Kämpfe: Welche Einheit ist ihr Gold wert, welche Fraktion gewinnt im
Schnitt?

## Was drin ist

- **Alle Kreaturen**: 126 Einheiten der neun Fraktionen plus 15 neutrale,
  mit ihren Spezialfähigkeiten.
- **Alle Helden** aus RoE und Armageddon's Blade mit Fertigkeiten,
  Spezialitäten, Zauberbuch und Artefakten; Armeen auch ohne Helden.
- **Kampfregeln**: Moral, Glück, Tactics, Kriegsmaschinen, Gelände und
  magisches Gelände, Belagerung, Seeschlacht, Kreaturenbanken.
- **Vier Modi**: Einzelkampf (ein Stack gegen einen), Armee gegen Armee
  (bis zu 7 Stacks je Seite), Einheiten-Matrix (jeder gegen jeden) und
  Fraktions-Matrix (Wochenproduktion gegen Wochenproduktion, auf Wunsch
  mit gleichem Gold, ohne Helden, mit Kämpfer oder Magier auf beliebigem
  Level, Kriegsmaschinen und Gelände).
- **Zwei Solver**: `GreedyAutoSolver` und `StrategicAutoSolver` mit
  Fokusfeuer je Runde.
- **Replay-Oberfläche** mit Hex-Feld, Schritt-für-Schritt-Wiedergabe und
  Kampflog, auf Deutsch und Englisch.
- **HTTP-API** mit Swagger-UI.

Alle Regeln im Detail mit Quellen und Messungen:
[docs/MECHANIK.md](docs/MECHANIK.md). Ergebnisse der
Einheiten- und Faction-Matrix: [docs/ERKENNTNISSE.md](docs/ERKENNTNISSE.md).

## Ergebnisse in Kürze

Stand 2026-12-16, aus rund 80 Läufen der Faction-Matrix (je Lauf jede
Fraktion 640 Kämpfe gegen die acht anderen) und der Einheiten-Matrix.
Zahlen, Tabellen und Grenzen in [docs/ERKENNTNISSE.md](docs/ERKENNTNISSE.md).

- **Conflux ist die stärkste Fraktion.** In praktisch jeder Einstellung
  unter den ersten drei, nie schlechter als Platz 4, im Mittel rund 0.8
  Win-Rate, mit dem Gold der Wochenproduktion wie mit gleichem Gold, mit
  Kämpfer wie mit Magier.
- **Dahinter entscheidet die Einstellung.** Mit der Wochenproduktion, wie
  sie ist, folgen Tower und Castle (die teuersten Wochen). Mit gleichem
  Gold und Kämpfern als Helden folgt Stronghold, mit Magiern Dungeon und
  Rampart.
- **Unten liegen Necropolis, Inferno und Fortress**, in fast allen
  Einstellungen auf den Plätzen 7 bis 9; Necropolis fehlt ohne Necromancy
  sein Hebel aus dem Spiel.
- **Zauber sind der größte Hebel**, größer als Heldenlevel,
  Kriegsmaschinen oder Gelände: Ein Magier statt eines Kämpfers ordnet
  die Rangliste ab Level 10 neu.
- **Je Gold** gewinnen im Eins-gegen-eins ohne Helden die Einheiten von
  Rampart und Tower; in der Armee reicht das für Rampart nur fürs obere
  Mittelfeld.
- **Beim Aufstieg nach den Regeln des Spiels** (immer das linke Angebot)
  verschenken Kämpfer 71 % ihrer neuen Fertigkeiten an Wirkungsloses wie
  Estates oder Wisdom ohne Zauberbuch. Kampf-optimiert gewählt schlägt
  derselbe Held sich selbst mit 0.65 (Level 10) bzw. 0.74 (Level 20).

Grenzen: ein fester Held je Fraktion und Klasse, keine Artefakte in der
Matrix, kein Necromancy, keine Gebäudekosten.

## Schnellstart

Voraussetzung ist ein JDK 25; Node ist nicht nötig, Gradle baut das
Frontend selbst.

```pwsh
.\gradlew.bat bootRun
```

Danach unter `http://localhost:8080`: die Oberfläche unter `/`, die API
unter `/api/**`, Swagger-UI unter `/swagger-ui.html`.

Konsolen-Demo ohne Oberfläche (Grand Elf gegen Arch Angel mit Kampflog):

```pwsh
.\gradlew.bat bootRun --args='--spring.profiles.active=cli'
```

## API

| Endpunkt | Zweck |
|---|---|
| `GET /api/units`, `/factions`, `/heroes`, `/artifacts`, `/creature-banks` | Kataloge |
| `POST /api/battles/simulate` | Einzelkampf |
| `POST /api/army-battles/simulate`, `GET /api/army-battles/presets` | Armee gegen Armee |
| `POST /api/experiments/matrix`, `/faction-matrix` | Matrix-Läufe, asynchron; Ergebnis unter `…/{jobId}` |

Antworten enthalten das Ergebnis und den Ereignisstrom des Kampfs für das
Replay.

## Entwickeln

```pwsh
.\gradlew.bat build              # Build, Tests, Coverage-Gate, SpotBugs
cd frontend; npm run dev         # Vite auf :5173, /api geht an :8080
cd frontend; npm test            # Vitest
.\gradlew.bat dependencyUpdates  # Versionsprüfung
```

Berichte liegen unter `build/reports/`.

**Stack**: Java 25, Spring Boot 4, ErrorProne mit NullAway, SpotBugs,
JaCoCo (Line ≥ 80 %, Branch ≥ 60 %), JUnit 6 und AssertJ. Frontend mit
React 19, Vite 8, TypeScript 6, Tailwind 4, TanStack Query, Zustand,
React Router 7, react-i18next, Vitest, Testing Library und MSW. Die CI
(GitHub Actions) baut und testet, analysiert mit SonarQube Cloud und
CodeQL.

## Architektur

Pakete nach Fachlichkeit, darunter nach Technik (`<fachlich>.<technisch>`)
unter `de.zettsystems.h3comsim`:

- **`battle`**: die Kampfdomäne ohne Spring, mit `Battle` als Ablauf,
  `BattleSetup` mit beiden Armeen und den Solvern.
- **`singlebattle`**, **`armybattle`**: Einzelkampf und Armee gegen Armee.
- **`matrix`**: Auswertungen über viele Kämpfe, parallel und asynchron.
- **`setup`**, **`config`**: Kataloge, Konsolen-Demo, Weiterleitung für
  die Oberfläche.
- **`frontend/`**: Vite-Projekt, vom Gradle-Build mit ausgeliefert.

## Quellen

- Handbücher von RoE, Armageddon's Blade und Shadow of Death sowie das
  Creature Compendium unter `files/`.
- Spezialfähigkeiten, Artefakte, Gelände, Belagerung:
  https://heroes.thelazy.net
- Wo Handbuch und Wiki schweigen: das Verhalten von VCMI.
