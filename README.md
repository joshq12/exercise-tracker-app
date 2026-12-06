# Exercise Tracker

[![Build and test](https://github.com/joshq12/exercise-tracker-app/actions/workflows/build.yml/badge.svg)](https://github.com/joshq12/exercise-tracker-app/actions/workflows/build.yml)

A Kotlin console app for logging weight-training workouts. Users log which exercises
they did, with sets, reps, weight and time. The app reports totals, a leaderboard and
personal bests, and can search users, exercises and workouts.

## Features

**Users**
- Add a user (name, email, gender, height in cm or feet/inches, weight)
- List and delete users (deleting a user also deletes their workouts)
- Checks every input: no empty names, valid and unique emails, numbers within sensible ranges

**Workouts** (full CRUD on the many-to-many link between users and exercises)
- Log a workout: pick a user and an exercise, enter sets, reps, weight, duration and rest
- List all workouts, or only one user's workouts
- Update and delete workouts
- List exercises and add new ones (5 starter exercises are included)

**Reports**
- Totals for a user: BMI, workouts, sets, reps, volume lifted, time and calories burned
- Leaderboard of all users by calories burned
- Most popular exercises
- Personal bests (heaviest weight per exercise)

**Search**
- Users by name or email
- Exercises by name, muscle group, equipment or difficulty
- Workouts for an exercise
- Workouts between two dates

Menus and messages are colour-coded: green for success, red for errors, yellow for notes.

## Data model

```
User 1 ──< UserWeightWorkout >── 1 WeightExercise
```

| Class | Fields |
|---|---|
| `User` | id, name, email, gender, heightCm, currentWeightKg |
| `WeightExercise` | id, name, muscleGroup, equipment, difficultyLevel, caloriesPerMin |
| `UserWeightWorkout` | workoutId (PK), userId (FK), exerciseId (FK), workoutDate, sets, reps, weightKg, durationMinutes, restSeconds |

## Project structure

```
src/main/kotlin/
├── Main.kt              main menu and the user screens
├── ReportMenu.kt        report and search screens
├── models/              data classes (User, WeightExercise, UserWeightWorkout)
├── service/             UserAPI, WeightExerciseAPI, WorkoutAPI, ReportAPI (data and logic, no printing)
└── utils/
    ├── WorkoutMenu.kt   workout and exercise screens
    ├── Colors.kt coloured output (AnsiColor, printMenu, success, failure...)
    └── vaildators.kt    email validation
src/test/kotlin/         JUnit tests
```

The `service` classes hold the data and do the calculations. The menu files only read
input and print results. This keeps the logic easy to test.

## Running it

Needs JDK 25. Gradle downloads itself through the wrapper.

In IntelliJ: open `Main.kt` and click the green ▶ next to `fun main()`.

From a terminal:

```bash
./gradlew run --console=plain
```

On Windows, use `gradlew.bat` instead of `./gradlew`.

## Testing

```bash
./gradlew test
```

This runs all JUnit tests and writes a JaCoCo coverage report to
`build/reports/jacoco/test/html/index.html`.

## Continuous integration

`.github/workflows/build.yml` runs on every push and pull request. It builds the
project, runs the tests and uploads the test results, the coverage report and the
runnable app as downloadable artifacts on the Actions tab.

## AI use

Claude was used to help write and fix parts of this project, including
the service classes, menus, colour output, reports and search, the tests, this README
and the GitHub workflow.
