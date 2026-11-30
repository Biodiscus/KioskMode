# KioskMode

An Android APK that sets up kiosk mode: the device opens a given URL and stays on it.

**Tablet only.** Don't design for phones or other form factors: no phone layouts, no foldable or watch support,
no compact-width handling. Assume a tablet-sized screen.

## Working rules

- **Never commit or push.** Edit files only; the user reviews, commits and pushes. When a commit message would
  help, suggest one.
- **Never put secrets, credentials or `.env` files in tracked files, and never print them.** Exception: if the
  repo's own instructions say secrets are kept inline on purpose, follow that.
- Read existing code before changing it and follow its patterns.
- Make the smallest change that fully solves the task. Don't refactor or reformat unrelated code, mention it
  instead. Leave the code you touch cleaner than you found it, within the scope of the task.
- Run the relevant tests and linters before declaring work done.
- Ask before destructive or hard-to-reverse actions (deleting data, force-pushing, rewriting history).
- If requirements are ambiguous, ask rather than guess.

## Clean Code

Clean Code is the main quality bar. When in doubt, choose the more readable option.

- **Write for a junior developer new to the codebase.** Plain and obvious over clever: no dense one-liners or deep
  chains; use a named intermediate value or an extracted method instead.
- Use the standard library and well-known patterns first. Avoid advanced language features when a simple one
  works; when the code truly needs one, isolate it in a small, well-named method.
- **Names:** intention-revealing, using domain words, not `data`, `item`, `manager`, `helper`, `util`. No
  abbreviations or single-letter names (outside tiny loops). Same word for the same concept everywhere. Functions
  are verbs, types and variables are nouns, booleans read as questions (`isReady`). If you can't name a function
  precisely, it does too much.
- **Functions:** small, one purpose, one level of abstraction. Few parameters (ideally 0-3), grouped into a type
  when related. No flag arguments or hidden side effects; separate commands (change state) from queries (return
  data). Prefer pure functions; keep side effects (I/O, state changes) at the edges. Early returns, shallow nesting.
- **Design:** KISS/YAGNI, no "just in case" flexibility. DRY only once a pattern appears three times. Single
  responsibility per module, type and function. Depend on abstractions at boundaries (I/O, network, DB) and keep
  business logic free of infrastructure. Prefer composition over inheritance. Keep the public surface small. Avoid long call chains (`a->b()->c()->d()`, Law of Demeter).
- Let the standard formatter decide style, match the surrounding code's conventions, use named constants instead of
  magic numbers and strings.
- **A comment is a missing method.** Extract the block into a method named for what the comment would say, then
  delete the comment. Only comment a decision the code can't show (why, a platform workaround, an outside
  constraint), in one line. Never write doc comments that restate the name, parameters or behavior.
- No dead code, commented-out code, changelog or author comments (git has that), or TODOs left behind.
- Before finishing, reread the code as a newcomer would; rename or simplify any line that makes you pause.

## Error handling

- Fail fast and explicitly; never silently swallow errors. Add context when propagating them.
- Validate input at system boundaries; trust internal data.
- Avoid defensive guards and fallbacks (nil/existence checks, redundant validation) unless absolutely needed. If one
  seems needed, ask first.
- Don't use errors or exceptions for normal control flow.

## Testing

- Write tests for new behavior. A bug fix starts with a failing test that reproduces it.
- Tests are fast, independent, deterministic (no real network, clock or sleeping) and readable: arrange, act,
  assert, separated by blank lines.
- Test behavior, not implementation details. One logical concept per test, named after the behavior it verifies.
- Design for testability: if a method is hard to test, extract the logic into a small pure method and test that.

## Git

- The main branch is `main`; work happens on feature branches.
- Suggested commit messages are short and imperative, with lowercase conventional-style prefixes: `fix: …`,
  `feat: …`, `setup: …`, `chore: …` (e.g. `setup: Authelia Home Assistant client`).

## Kotlin

- Immutable by default: `val`, `data class`, read-only collections.
- Expression bodies for one-liners; sealed types for closed sets of states; no `!!`.
- Avoid heavy generics, operator overloading, reflection, stacked scope functions (`let`/`run`/`apply`/`also`) and
  unnamed `Flow` operator chains. When a coroutine operator or Compose side effect is needed, isolate it in a small,
  well-named method.
- KDoc on public API only if the contract isn't clear from the signature.

## Kotlin testing

- Name tests in plain words with backticks: ``fun `formats a volume of 0.5 as 50 percent`()``.
- **No mocking libraries.** Use hand-written test doubles that implement the real interface. Keep shared ones in a
  `testing/` package under the test source set (e.g. a `MainDispatcherRule` for ViewModel tests).
- Inject a clock or dispatcher instead of using real ones; use Turbine for `Flow`.
- Code that needs real hardware or network stays thin and is not unit tested; test the logic around it through
  small pure functions and fakes.
- Keep tests as clean as production code: small well-named helpers for test data, no copy-pasted setup.
- Unit tests mirror the package of the class under test. UI tests are for wiring, not for logic that could be a
  unit test.

## Android

- **Follow the `claude-android-skill`** (installed in `.claude/skills/`) for architecture, Compose, modularization,
  Gradle and testing. Read the matching reference in its `references/` folder before working on a topic:
  `architecture.md`, `compose-patterns.md`, `modularization.md`, `gradle-setup.md`, `testing.md`.
- **The project's own files win over the skill.** Its version numbers are placeholders: take real versions from
  `gradle/libs.versions.toml`. Check the build files before assuming a dependency (Room, networking, ...) exists and
  add it to the version catalog when a task needs it.
- If the app is a single module, keep packages laid out like the skill's modules (`feature` -> `core`, never the
  reverse, never feature to feature) so a later split is mostly moving packages. Mark things `internal` unless
  Android or Hilt must see them.
- **Never test on a device or emulator**, the user does that. Don't run `connectedDebugAndroidTest`, `installDebug`,
  `adb` or anything needing a device. When a change can only be verified on real hardware, say so and list what to try.
- Verify with `./gradlew testDebugUnitTest` (green before reporting done). Run `assembleDebug` / `lintDebug` only
  when asked: they are slow.
- Never commit a keystore or signing secrets.
- If Android Studio is a Flatpak, it has a private `/tmp`: a Gradle daemon started from a terminal can't see the
  IDE's init scripts and the next IDE sync fails with `initialization script '/tmp/ijMapper1.gradle' does not exist`.
  Run `./gradlew --stop` after terminal builds, or use `--no-daemon`.
