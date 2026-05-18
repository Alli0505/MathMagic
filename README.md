# Math Magic 🧮

Native Android app version of the Math Magic math game for kids (ages 6–9), built with Jetpack Compose and Clean Architecture.

## Features

- **4 Classic game modes** — Counting, Add & Subtract, Multiply & Divide, Fractions
- **4 Challenge modes** — Type It (numpad input), Memory Flash, Number Grid, Speed Blitz
- **Difficulty toggle** — Easy / Hard
- **Countdown timer** with color-coded circular ring
- **Streak tracking** and time-bonus point system
- **Top-5 high scores** per mode/difficulty, persisted in Room database

## Architecture

```
Presentation  →  Domain  ←  Data
(Compose UI)     (Pure Kotlin)  (Room DB)
```

- **Presentation**: Jetpack Compose screens + Hilt ViewModels with `StateFlow`
- **Domain**: Use cases, models, `QuestionGenerator` (pure Kotlin, no Android deps)
- **Data**: Room database, DAOs, `HighScoreRepositoryImpl`
- **DI**: Hilt with `@HiltAndroidApp`, `@HiltViewModel`, `@Inject`

## Tech Stack

| Layer | Technology |
|-------|-----------|
| UI | Jetpack Compose + Material3 |
| Navigation | Navigation Compose |
| State | `StateFlow` + `collectAsStateWithLifecycle` |
| DI | Hilt |
| Database | Room |
| Async | Kotlin Coroutines |
| Build | Gradle KTS + Version Catalog |

## Build

Requires **Java 17** and Android SDK 26+.

```bash
JAVA_HOME=/path/to/jdk-17 ./gradlew assembleDebug
```

## Game Modes

| Mode | Description |
|------|-------------|
| Counting | Count emoji objects, find how many more |
| Add & Subtract | Addition, subtraction, missing number |
| Multiply & Divide | Times tables, division, missing factor |
| Fractions | Identify fractions from pie chart, compare fractions |
| Type It! | No multiple choice — type the answer on a numpad |
| Memory Flash | Equation is shown briefly then hidden — recall the answer |
| Number Grid | Select grid cells that sum to the target number |
| Speed Blitz | 20 questions, fast timer, maximum speed |
