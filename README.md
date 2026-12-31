# Shopping App Architectures

A simple Android shopping list app implemented in four common architectures,
with unit tests for each, to compare code size, testability and complexity.

The app is intentionally small. The goal is not a feature-rich product but a
fair, side-by-side comparison of architectures built on the same data layer.

## Architectures

| Module  | Architecture                      | Status  |
|---------|-----------------------------------|---------|
| `mvvm`  | MVVM                              | Done    |
| `mvp`   | MVP                               | Planned |
| `mvi`   | MVI                               | Planned |
| `clean` | MVVM + Clean Architecture         | Planned |

## The app

Users keep several shopping lists grouped by category (for example the group
"Food" holds "Weekly shopping" and "Barbecue"). Inside a list they tick off the
items they have bought. Prices are not tracked.

- **My lists**: lists under their group headers, progress per list (3/8),
  a check mark on completed lists, a group filter and a button for a new list.
  A new group gets one of 14 colors. Swiping a list to the right deletes it,
  and a long press on a group deletes the group with all its lists.
- **List detail**: items with a checkbox and quantity, bought items struck
  through at the bottom, quick add field, "Delete list" and "Delete bought".
  Quantities can be in pieces, packs or units of weight and volume.

## Tech stack

Kotlin, Jetpack Compose, Room, Coroutines and Flow, JUnit.

## Building

Requirements: JDK 17 and the Android SDK (API 36).

```sh
./gradlew build
```

## Measuring

```sh
python scripts/metrics.py
```

prints a table with size, complexity, tests and coverage of every
architecture. See [docs/metrics.md](docs/metrics.md) for what the numbers
mean.

## License

[MIT](LICENSE)
