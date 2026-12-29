# EchoList agent instructions

## Start here

- Read `ARCHITECTURE.md` for the current module map and dependency rules. Check `settings.gradle.kts` and the owning module's sources before choosing a location for changes.
- Read `CLAUDE.md` for additional repository context and `.kiro/steering/design-system.md` when changing UI.
- Current code and `ARCHITECTURE.md` take precedence over historical `.kiro/specs` and outdated package paths. Treat unchecked historical tasks as context, not a verified backlog.

## Modules and packages

- Dependency direction: `apps/* -> app -> features/* -> core/*`. Features never depend on other features; core never depends on app or features. Core dependencies must remain acyclic.
- `app` owns composition, authentication state, serializable routes and navigation result channels. `apps/android`, `apps/desktop`, `apps/web` own platform launchers and packaging.
- Feature packages are `net.onefivefour.echolist.feature.<feature>`; shared packages are `net.onefivefour.echolist.core.<concern>`. Use `domain`, `data`, `di`, `ui` only where they own code.
- Features are `browser`, `tasklist`, `note`, `login`, `tasksettings`. App code uses public feature entrypoints and Koin modules; implementation types remain `internal`.
- Shared task models, repository contracts, remote access and mappers belong to `core:tasks`, including queries used by a future upcoming-tasks feature. Do not put shared task data in `features:tasklist`.
- `core:protocol` generates Wire messages from root `proto/`; never edit generated output or introduce generated service clients. `core:networking` owns Ktor/ConnectRPC, while `core:session` owns authentication and authenticated client wiring.
- SQLDelight schema and platform drivers belong to `core:database`; note cache orchestration belongs to `features:note`. Task repositories currently use remote access without a task cache.
- `core:notifications` calls a task-action port implemented by `core:tasks`. Preserve the legacy Android receiver class names documented in `ARCHITECTURE.md`.
- Reminder preferences/history live in `core:notifications`, separate from the note cache. Use its coordinator for scheduling and changes; preserve account isolation, occurrence deduplication and offline catch-up. Due-date reminders do not require recurrence.
- Supported targets are Android, JVM desktop, JS and WasmJS. There is no active iOS target. `composeApp/` is not an included Gradle module; do not use leftover build output as source.

## Naming conventions

- Boolean variables, properties and parameters must use a meaningful predicate prefix such as `is`, `are`, `has`, `can` or `should` (for example `isDesktop`, `isPasswordVisible`, `hasErrors`). Apply this to inferred Boolean types, delegated state and tests as well as explicitly typed Booleans. Name Boolean-returning functions as predicates where appropriate. Preserve names required by external APIs and overrides.

## Kotlin syntax and formatting preferences

- Use the reviewed `features/login` and `features/browser` sources as the style reference for future code. Preserve surrounding formatting when editing; do not reformat unrelated code.
- Prefer descriptive, context-specific parameter and property names such as `loginUiState`, `browserUiState`, `taskListId` and `onFolderClick`. Use `on...` for event callbacks and `navTo...` for navigation callbacks where that distinction is useful. Short local names such as `current`, `value` or `it` are fine when their meaning is clear.
- Prefer named arguments for larger calls and calls where names clarify meaning, especially composables, model construction and Boolean arguments. Keep simple, obvious calls positional when that reads naturally; naming every argument is not required.
- Prefer `when` for conditional value selection, including two-branch choices, and for type/state dispatch. Use `if` for guards, early returns and conditional execution or UI content. Short inline `if` expressions and straightforward `if`/`else` UI branches remain acceptable; do not mechanically convert all conditions.
- Use four-space indentation. Keep short calls and expressions compact; break larger parameter/argument lists across lines, usually one per line. Split long modifier chains into indented dot-prefixed lines. Use blank lines to separate logical steps and sibling UI blocks when helpful.
- Follow local formatting for compact lambdas such as `update { it.copy(...) }`, modifier placement and closing parentheses. Trailing commas and exact wrapping vary in the reference code; do not impose them uniformly. `.editorconfig` allows both compact and multiline signatures and sets a 120-character line limit.

## Boundaries and verification

- EchoList is unreleased. Before the first release, all existing installations and local databases can be recreated and initialized from scratch. Schema changes do not require migrations or compatibility code for pre-release installations.
- UI depends on domain contracts; data implements them; DI wires implementations. Domain must not import UI, platform UI, Koin, Ktor, SQLDelight, generated protocol messages or data implementations.
- Repository operations return `Result<T>`. Preserve coroutine cancellation. Common code uses an injected dispatcher or `Dispatchers.Default`, not `Dispatchers.IO`.
- Use `EchoListTheme.*`, shared design tokens and module-owned resources for UI.
- Read theme values directly at the point of use, for example `EchoListTheme.dimensions.m`,
  `EchoListTheme.materialColors.primary` and `EchoListTheme.isDesktop`. Avoid local aliases.
  When a non-composable block such as a `Canvas` draw lambda needs a theme value, read the
  specific value in the enclosing composable and capture it in the block.
- Keep tests and test doubles in the owning module. When extending a shared interface, update its implementations and test doubles across modules.
- On Windows use `.\gradlew.bat verifyArchitecture` and affected module tests, e.g. `:core:tasks:jvmTest`. Root `jvmTest` runs JVM tests across modules.
- Platform build entrypoints are `:apps:android:assembleDebug`, `:apps:desktop:run`, `:apps:web:jsBrowserDevelopmentRun` and `:apps:web:wasmJsBrowserDevelopmentRun`.
