# Contributing

Rules for branches, commits and code style in this repository.

## Branches

| Branch            | Purpose                                                    |
|-------------------|------------------------------------------------------------|
| `main`            | Stable, finished work only. Nothing is committed directly. |
| `feature/core`    | Shared modules: `core:data`, `core:ui`, `core:testing`.    |
| `feature/mvvm`    | MVVM implementation.                                       |
| `feature/mvp`     | MVP implementation.                                        |
| `feature/mvi`     | MVI implementation.                                        |
| `feature/clean`   | MVVM + Clean Architecture implementation.                  |

- Every feature branch starts from `main`.
- A branch is merged into `main` once it is complete, builds and all tests
  pass.
- Merge with a merge commit (`git merge --no-ff`), never squash, so the
  individual commits stay visible in the history.
- After an architecture is merged, tag the merge commit: `mvvm-v1`, `mvp-v1`,
  `mvi-v1`, `clean-v1`. Change-cost experiments start from these tags.

## Commits

Messages follow [Conventional Commits](https://www.conventionalcommits.org/)
without a scope, and the rules from
[Writing Good Commit Messages](https://www.freecodecamp.org/news/writing-good-commit-messages-a-practical-guide/):

```
<type>: <subject>

<body>
```

- **Subject**: imperative mood ("add", not "added"), lowercase after the
  type, at most 50 characters, no period at the end.
- **Body** (optional): a blank line after the subject, then what changed and
  why, not how. Wrap lines at 72 characters.
- **Atomic**: one logical change per commit. The project builds and all tests
  pass after every commit.
- **Tests** go in the same commit as the code they cover, or in the commit
  right after it.

| Type       | Use for                                        |
|------------|------------------------------------------------|
| `feat`     | A new feature                                  |
| `fix`      | A bug fix                                      |
| `test`     | Adding or changing tests                       |
| `refactor` | A code change that does not change behaviour   |
| `build`    | Gradle, dependencies, modules                  |
| `ci`       | GitHub Actions workflows                       |
| `docs`     | README, CONTRIBUTING, wiki                     |
| `chore`    | Anything else, such as configuration files     |

Examples:

```
feat: add Room entities for lists and items
test: cover cascade delete of list items
fix: keep bought items at the bottom of the list
refactor: extract progress ring into core ui
```

## Code style

- Official Kotlin code style, enforced through `.editorconfig`.
- Code, commit messages and documentation are written in English.
- User-facing text is in Croatian and lives in `strings.xml`.
- Package root: `io.github.karlobucic.shopping`. Each module adds its own
  segment, for example `io.github.karlobucic.shopping.mvvm`.
