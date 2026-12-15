# EchoList module architecture

EchoList targets Android, Desktop/JVM, JavaScript and WasmJS. Each feature is a Kotlin Multiplatform library in the same Gradle multi-project build. iOS targets and the Xcode application have been removed.

## Structure

```text
apps/
  android/          Android activity, manifest, signing and packaging
  desktop/          Desktop entrypoint and native packaging
  web/              JS/Wasm entrypoint and HTML
app/                Composition root, session state and Navigation 3
features/
  browser/          Folder listing and folder operations; previously Home
  taskssummary/     Open tasks in the selected browser directory
  tasklist/         Task-list editor and autosave
  note/             Note editor, cache access and offline synchronization
  login/            Login form and validation
  tasksettings/     Due date, recurrence form and notification preferences
  reminderssummary/ Upcoming dated MainTasks and device-local notification toggles
core/
  designsystem/     Theme, fonts, shared UI components and icons
  files/            Paths, directory-change notifications, desktop storage paths
  tasks/            Shared task models, repository, reminder/completion rules
  recurrence/       Recurrence rule data and RRULE conversion
  deeplinks/        Platform-neutral DeepLink model, target registry and Android intent transport
  notifications/    Platform scheduling, permission handling and task-action port
  session/          Authentication, token storage, refresh and session events
  networking/       Ktor/ConnectRPC, logging, errors and backend URL contract
  protocol/         Wire-generated messages from /proto
  database/         SQLDelight schema and platform drivers
build-logic/        Shared Kotlin/Compose library conventions and architecture check
```

Within a feature, packages use `net.onefivefour.echolist.feature.<feature>` and the four familiar categories:

| Package | Responsibility |
|---|---|
| `domain` | Feature-owned models, operation parameters and repository contracts |
| `data` | Implementations, remote/cache access and mapping |
| `di` | One public Koin module wiring the feature |
| `ui` | Public feature composable, internal ViewModels, states and components |

Only populated layers have packages. Login reuses authentication from `core:session`; tasklist and tasksettings reuse task contracts from `core:tasks`. Empty repositories, use cases or forwarding classes are not added merely to fill a layer. Feature-specific data remains in its feature; sharing requires an actual cross-feature responsibility.

## Dependency rules

```text
platform apps -> app -> features -> core
                   \------------> core
platform apps ------------------> core (platform integration only)
```

- Features never depend on other features. They expose `BrowserFeature`, `TaskListFeature`, `NoteFeature`, `LoginFeature`, `TaskSettingsFeature`, `RemindersSummaryFeature`, `TasksSummaryFeature` and their Koin modules.
- The app owns routes and navigation; features receive values, event callbacks or a typed result stream/sink.
- Core modules never depend on features or the app. Core-to-core dependencies form a directed acyclic graph.
- `ui` depends on domain contracts, not data implementations. `data` implements domain contracts; `di` connects both.
- Domain packages do not import Compose, platform UI, Koin, Ktor, SQLDelight, generated protocol messages, `data`, `di` or `ui`.
- Feature implementation types are `internal`. Runtime dependencies use `implementation`; dependencies appearing in public entrypoints use `api` where needed.
- `verifyArchitecture` checks Gradle project dependencies, cycles, production import boundaries and Kotlin conditional and Boolean naming rules in production code and tests. It is attached to root `check` and release validation. Kotlin visibility provides an additional boundary. The Boolean naming check uses explicit types and source-level inference for common Kotlin, Compose and Kotest patterns. It does not resolve every inferred type from external APIs or generic calls.

Principal core dependencies:

| Module | Other production core modules |
|---|---|
| `designsystem`, `files`, `protocol`, `recurrence`, `notifications` | None |
| `database` | `files` on Desktop |
| `networking` | None |
| `session` | `networking`, `protocol`; `files` on Desktop |
| `tasks` | `networking`, `protocol`, `files`, `notifications` |

Notification code calls `TaskCompletionHandler`; `core:tasks` supplies its implementation. Thus notification infrastructure does not depend on task repositories. Login/refresh use a separate unauthenticated HTTP client, while normal requests use the authenticated client; dependency resolution has no auth-client cycle.

## Adaptive UI foundation

`core:designsystem` uses the official Compose Multiplatform Material 3 Adaptive
library. `EchoListTheme` obtains `currentWindowAdaptiveInfoV2()` once and exposes
the returned `WindowAdaptiveInfo` through `EchoListTheme.adaptiveInfo`. The full
standard window size classes (Compact, Medium, Expanded, Large, Extra-large)
and posture information remain available to all screens on Android, JVM, JS
and WasmJS. There is no custom window measurement, breakpoint classification,
Phone/Desktop enum or extra root layout provider. The former custom 720-dp
boundary has been removed.

Screens select their presentation using the official breakpoint constants;
future navigation/list-detail screens can consume the same information with
the official adaptive navigation and pane scaffolds. Login is a special case:
its large introduction sidebar is shown from Expanded width (840 dp); Compact
and Medium use the form-only layout. Persistent input/focus state stays above
adaptive branches and content scrolls when height is insufficient. Login and browser
keep window-specific layout parts in `ui.desktop` and `ui.phone`, with shared
forms, controls and content in `ui`. Login keeps one shared form container at a stable
composition location and selects padding and arrangement from those packages to
retain field state and focus on resize.

Browse, Due and Reminders share bottom navigation on Compact/Medium windows and a
persistent sidebar from Expanded width. `NavigationSuiteScaffold` owns navigation placement with an explicit
width-only Bar/Rail selection, preserving this boundary even in short windows or tabletop
posture. Its component override uses `NavigationSuiteScaffoldLayout` with the existing
custom floating bottom bar and 264-dp sidebar. Browse adds breadcrumbs to the sidebar
and shows the create action.
The scaffold reserves navigation space; content does not add a duplicate bottom spacer.
The header shows only the current folder as its large title, without an icon (also at
Home). Phone shows a small, clickable ancestor path above nested folder titles;
desktop shows a clickable ancestor trail in its sidebar. Selecting a visited directory
pops back to its last matching BrowserRoute; a directory absent from the stack is pushed
as a new active route. Selecting the current directory is a no-op. Both presentations use the same
folder-navigation callback and backstack behavior.
Main destination changes keep the folder history and display at most one summary above
the most recently opened folder. Browse reveals that folder directly. System back
closes the active summary or returns to the previous folder within Browse.
Its file grid becomes two columns from Large width; narrower windows
keep one column. The browser owns its insets so the sidebar can reach the window edge,
while the summary screens apply their own content padding. Folder cards have a shared compact minimum
height; note/task-list cards have a taller minimum. Cards grow with their content
and use the same spacing and icon sizes in both presentations. `BrowserLayout`
owns adaptive outer spacing and reserves scrollable space for floating actions. Empty loaded folders use the shared
`EmptyFolderContent` illustration and explanation, with adaptive spacing and scrolling
in short windows. It has no action of its own; items are created through the regular
plus button and its folder/note/task-list menu. Loading and error states take precedence. Due opens the cross-folder Due dates overview. It shares the browser’s adaptive navigation
and uses the floating back action to return to the originating folder. Remind opens
Reminders Summary. The Due dates overview groups open dated tasks by source list, shows
each list’s folder path, and orders groups and rows by their earliest due date.
The overview queries `core:tasks` for all dated tasks using the existing global RPC
with an inclusive cutoff of 0000-01-01. The response provides the task list title,
folder path, and recurrence flag used to build the overview in one request.
Completion sends the selected occurrence's due date to `TaskListService/CompleteTask`.
The backend checks it and completes the task atomically. The repository reconciles
the task's reminder directly from the RPC response and signals the affected
browser directory using the returned parent path after a change. The due dates
overview reloads the source list for its group. Completion from a notification
needs only the completion RPC.

Folder creation and renaming share one ViewModel-owned inline editor, independent
of loaded entries. Creation inserts a blank draft at the start of the folder grid,
including in otherwise empty directories. Long-pressing an existing folder edits
that item in place, prefilled with its entire name selected. Normal clicks still
open the folder. The current-folder rename toolbar action has been removed;
rename a directory through its item in the parent listing.

Both operations request focus and the keyboard, and persist only on explicit valid
confirmation (button, Enter or IME Done). Confirmation trims the name, hides the
keyboard and locks editing and browser navigation during the request. Confirming
an unchanged folder name closes the editor without a redundant request. Failures
retain the edited name with an inline error; focus loss does not save. Cancel/Escape
or leaving the browser discards unconfirmed changes. Configuration recreation
retains the name and editor without triggering persistence. Starting another create
or rename action preserves and refocuses the active input rather than replacing it.
System back and incoming reminder navigation also wait while a folder is saving.

`FileMapper` normalizes incoming folder paths to relative paths without leading or
trailing separators. Create/Update responses include a trailing slash while ListFiles
omits it; both must identify the same folder before UI reconciliation. Note and task-list
paths are preserved as supplied by their existing contracts.

Successful responses replace the editor using the backend name and normalized path, preserving
folder metadata on rename and reapplying the normal listing sort. Local mutations
are merged with refresh results until the server listing acknowledges them; pending
renames suppress the old paths, including intermediate paths of successive renames.
Read revisions reject obsolete responses. A refresh that removes the original folder
cannot silently discard an active rename editor. The shared `BrowserLayout` keeps
the grid at a stable composition location across adaptive changes, retaining focus.
The former create/rename dialogs, states and separate ViewModels have been removed.

Browser entries sort folders first by case-insensitive name, then notes and task lists
together by ascending backend `updated_at`. Equal timestamps preserve server order;
missing timestamps use the protocol's epoch fallback (`0`). Shared `DueCountPill` components
render urgency summaries. Per-list urgency counts come from the optional
`overdue_task_count` and `due_soon_task_count` fields in `TaskListMetadata`; missing
or zero counts hide the corresponding pill. Each listing request supplies the current
local calendar date as `reference_date`, which the backend requires to include counts.
The browser ViewModel carries these
metadata through its existing file-entry state. The sidebar due badge is hidden until the
backend supplies a global due-task count. Load and delete failures are typed `BrowserError`
values mapped to localized messages; raw exception text is not shown.

## Navigation and results

`app` defines `TasksSummaryRoute`, `BrowserRoute`, `EditNoteRoute`, `EditTaskListRoute`, `MainTaskSettingsRoute` and `RemindersSummaryRoute`. The browser route preserves the former serialized HomeRoute name for saved-state compatibility.

Every task-list navigation entry has a persistent `taskListScreenId`. The app's `MainTaskSettingsResults` ViewModel owns one queue per open task-list screen, surviving configuration changes. Settings send `TaskSettingsChanges` through `senderTo(taskListScreenId)` to the calling screen. This supports unsaved task IDs, queues results while the editor is covered, and isolates two screens of the same task list. Popping a screen closes its queue and the next authenticated back stack discards leftovers (`discardExcept`); a late permission response cannot recreate it. The former application-wide result bus exists only as a local test fixture.

The Reminders Summary screen is a separate feature reached from the browser's bell button.
It lists open MainTasks with a due date strictly after today's UTC calendar date, whether
recurring or one-time. It uses `TaskListRepository.listUpcomingMainTasks(fromDate)` in
`core:tasks`, backed by `TaskListService/ListUpcomingMainTasks`, with tomorrow's UTC date
as the inclusive cutoff. The API excludes completed and undated tasks; the repository
preserves server order and fails the whole query on invalid due dates. There is no folder
traversal or per-task-list fetch for this screen. The UI displays each task's next due date
as the shared design-system pill with localized relative time and urgency colors, and sorts
tasks by due date ascending, preserving server order for equal dates. Tasklist uses the same
pill and platform formatters. The upcoming response supplies the optional `is_recurring`
flag, which is preserved in the shared domain model and drives the pill's recurrence icon.
A missing flag from an older backend remains unknown and does not display the icon.

The screen reads and writes device-local preferences through `NotificationCoordinator`
and requests the existing notification synchronization after enabling a task. Disabled
upcoming tasks remain visible so notifications can be enabled again. This screen's future
cutoff does not change reminder synchronization, which also handles overdue tasks for
offline catch-up. A future upcoming-tasks screen can reuse the same `core:tasks` query
and open tasksettings through the app without depending on `features:tasklist`.

## Device reminders

`core:notifications` owns device-local preferences, reminder metadata, delivery history and synchronization diagnostics. Android and Desktop use a dedicated SQLDelight `NotificationDatabase` (`echolist-notifications.db` on Android, `~/.echolist/notifications.db` on Desktop); browsers persist the same snapshot in localStorage. This database is independent of the note cache in `core:database`. Preferences are scoped by backend/user and task ID, and survive process restarts. The existing default for tasks without an explicit local preference remains enabled; the future first-login wizard can set those preferences explicitly.

`NotificationCoordinator` serializes preference changes, task-list updates, alarm delivery and session transitions. A revision and outstanding-mutation guard prevent an older remote snapshot from overwriting more recent local changes. Only a fully validated successful snapshot can cancel missing tasks. Failed fetches retain existing schedules and permit offline catch-up from stored metadata. Each task keeps its delivered due dates, so a repeated refresh does not notify again for the same occurrence. Already visible notifications survive ordinary cleanup of old schedules; explicit task completion, disabling or logout dismisses them.

The coordinator retains the single mutex, revision checks, persistence writes and platform effects. Internal pure helpers separate metadata validation/merging (`ReminderReconciler`), pending/future/due delivery decisions (`ReminderDeliveryPolicy`) and preview metadata preparation (`ReminderPreview`). These helpers have no independent locks or store access; network fetches still run outside the coordinator lock and their results are checked again before application.

The shared `NotificationSyncHandler` is implemented in `core:tasks`, through a port owned by notifications; notifications never depends on the task repository. The notification-specific query requests the full supported date range from `0000-01-01`, rather than a moving today cutoff, so missed and remotely backdated open tasks are included. User-facing dates retain the calendar day from the protocol and become local-midnight instants only at the scheduling boundary. Stored synchronization timestamps and all transmitted dates use UTC conventions. Once due, a reminder is delivered at the next opportunity, including after a missed day or restored permission. Recurrence is optional; a valid due date and device preference are sufficient.

Android uses one inexact AlarmManager alarm per account/task, identified by a URI containing the full IDs, plus a unique daily WorkManager synchronization job targeted at the next local midnight. App login/resume and successful task-list mutations request the same synchronization. Periodic work has no network constraint so cached reminders can be delivered offline; network failures retry with WorkManager backoff. Boot, app replacement and clock/timezone broadcasts restore from persisted state and recalculate the next local midnight. Native alarms are validated against current account, preference, due date and delivery history before posting. Notification tags use the complete account/task identity; hash-based IDs are only used to retire legacy alarms.

Android notification actions enqueue unique persistent work constrained to network availability. Account and occurrence checks prevent late actions or retries from completing a different user or the next recurring occurrence. User notification/channel permissions remain authoritative. OS notification posting and database writes cannot form a single transaction: deterministic notification tags and `setOnlyAlertOnce` limit duplicate visible alerts in the small crash window after posting and before saving history.

Tapping an Android reminder opens its task list through an explicit activity PendingIntent
carrying a generic `DeepLink` (`core:deeplinks`). The notification module builds the link
(`ReminderDeepLink`); the Android launcher only transports it (`DeepLinkIntents`), handling cold
starts and new intents and retaining the unconsumed link across recreation and login.
Modules register a `DeepLinkTarget` via Koin (`tasklist` registers `TaskListDeepLinkTarget`),
which validates a link and returns a `DeepLinkDestination` (here `OpenTaskListDestination` from
`core:tasks`). `DeepLinkHandler` asks all targets; the app then checks the current account,
maps the destination to routes and reuses an existing task-list editor when possible. This does not invoke completion; the separate Done action still enqueues
the existing completion worker. These internal links do not register a public URI handler.

Android debug builds additionally wire a long press on the task settings' "Erinnern" label
to a coordinator preview of the saved task, fetched directly from its owning task list.
Any open MainTask with a valid due date is eligible, with or without recurrence and even
before its first upcoming-task synchronization. The coordinator records its current
occurrence metadata so Done can validate the action; session/revision checks reject stale
fetches. It uses the same platform delivery
and actions, bypassing only due-date timing and delivery deduplication without changing
history or scheduled alarms. Account, permission and enabled-preference checks still apply.
The Android release source set supplies no callback, so release has no long-press gesture
or debug action implementation. Unsaved settings are not used for preview delivery.

Desktop and browser targets perform the shared reconciliation and local-midnight checks while the application is running, with catch-up after reopening. They do not gain Android-style background execution when the desktop process or browser tab is closed. Browser persistence currently assumes one active app instance per origin. No first-install wizard is included in this change.

## Platform and persistence boundaries

Every library convention defines Android, JVM, JS and WasmJS targets. Platform implementations remain in their corresponding source sets. Database schema/package, storage names and desktop storage locations are preserved. Note cache orchestration stays in `features:note`; database schema and drivers stay in `core:database`.

Database queries use SQLDelight's asynchronous API so the same cache works with Web Workers. `DatabaseProvider` waits for initialization once before publishing the database. Android and Desktop adapt the same schema to their synchronous drivers. Web bundles include the SQL.js worker and its Wasm binary; both browser targets have a real worker round-trip test. This follows the [SQLDelight worker setup](https://sqldelight.github.io/sqldelight/2.3.2/js_sqlite/sqljs_worker/) and [multiplatform asynchronous driver setup](https://sqldelight.github.io/sqldelight/2.3.2/js_sqlite/multiplatform/).

The Android notification receivers deliberately retain their original fully qualified names, `net.onefivefour.echolist.data.notification.TaskDoneReceiver` and `TaskReminderReceiver`, to preserve existing PendingIntent targets. Their source code belongs to `core:notifications`.

## Build and verification

Use `./gradlew` on Unix or `.\gradlew.bat` on Windows:

```text
verifyArchitecture
jvmTest
:features:browser:assemble
:features:tasklist:assemble
:features:note:assemble
:features:login:assemble
:features:tasksettings:assemble
:features:reminderssummary:assemble
:features:note:jvmTest
:core:database:jsBrowserTest
:core:database:wasmJsBrowserTest
:apps:android:assembleDebug
:apps:desktop:run
:apps:desktop:createDistributable
:apps:web:jsBrowserDevelopmentRun
:apps:web:wasmJsBrowserDevelopmentRun
:apps:web:jsBrowserDevelopmentWebpack
:apps:web:wasmJsBrowserDevelopmentWebpack
:apps:web:jsBrowserDistribution
:apps:web:wasmJsBrowserDistribution
```

A feature's `assemble` builds that library and required core libraries, without building the app or sibling features. `jvmTest` from the root executes tests across modules. Feature tests and resources live with their owners. Test doubles are local to each module, keeping test-only code out of production APIs. Calendar and persistence regressions test the shared settings contract on either side of the feature boundary.

Browser database tests require Chrome; set `CHROME_BIN` to its executable if it is not discovered automatically. Both production web distributions include `index.html` pointing to `web.js` and can be served from their respective `apps/web/build/dist/<target>/productionExecutable` directories.

`release-build.ps1` and `release-build.sh` target the platform projects and run `verifyArchitecture` plus all JVM tests unless explicitly skipped. Existing Detekt and ktlint tasks remain available.
