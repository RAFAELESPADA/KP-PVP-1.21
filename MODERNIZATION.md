# KP-PVP 1.21 modernization

This branch preserves the existing gameplay and BUILD-207 plugin version while addressing selected infrastructure defects. Target: Java 21, Paper 1.21.11.

## Building

Install JDK 21 and Gradle 8.10+ (no wrapper is bundled yet). Place the **matching, legally obtained compile-time JARs** in an ignored local `libs/` directory, or pass `-PkppvpLibs=/path/to/jars`. Use the original Eclipse classpath as a dependency inventory, not as a portable build definition. In particular, the appropriate Paper API, WorldGuard/WorldEdit, Vault, DecentHolograms, ajLeaderboards, PlaceholderAPI, Bungee API, Adventure, annotations, KPCore and any required JDA/FoliaLib or other dependencies must be available on the compiler classpath. Avoid mixing incompatible Minecraft API versions. Run:

```sh
gradle clean build
```

The output is under `build/libs/`. External JARs are compile-only; they are not bundled. Verify runtime availability of all required libraries before deployment. The previous Eclipse configuration is retained for reference.

## Independent regression check

```sh
mkdir -p build/source-checks
javac --release 21 -d build/source-checks src/me/RafaelAulerDeMeloAraujo/Listeners/BuildVersion.java tests/BuildVersionTest.java
java -cp build/source-checks BuildVersionTest
```

GitHub Actions runs this check. It does not substitute for a complete build, coverage report, or gameplay tests.

## Configuration and operation

- Vault and KPCore are declared required; leaderboard/hologram integrations are optional.
- Optional Discord startup no longer waits for a connection. Use the environment variable KPPVP_DISCORD_TOKEN or the existing BOT-TOKEN setting; never commit a real token.
- Update checking is configurable with CheckUpdates and runs asynchronously with network timeouts.
- Existing custom sounds are preserved; exact legacy defaults migrate individually.
- Training area uses one registered instance and is restored during disable even without active KitPvP players.
- Paper shutdown uses the existing saved-player-state restoration helpers. Folia remains experimental; disable only after all sessions have been exited. Cross-region player restoration during shutdown is not implemented.
- Existing configs, commands and data schema are retained except the explicitly documented changes.

## Production gate

Before merging or installing, compile with the exact deployment libraries and run a staging server with at least two players. Back up the data folder and database. Check startup with Discord disabled, invalid token and valid token; kit selection and cooldowns; Gladiator/Sumo/1v1; death/respawn; inventory and effects restoration; economy and stats; training edits/reset with zero players and shutdown; reload/disable; and optional integrations. Verify network and database thread safety. Do not treat the standalone checks as proof of full compatibility.

Further work: modularize gameplay services, eliminate shared mutable static state and duplicated command logic, add reproducible pinned dependencies and full CI compilation, migrate database operations to explicit repositories, and create integration tests for the entire match lifecycle. No full plugin compilation or gameplay certification has been performed in this branch.

## Second modernization pass

- ShopCatalog centralizes 42 existing visible kits. Prices follow the previous GUI (Milkman 8000, Switcher 6500, Monk 6000); previous inconsistent debit paths and duplicate material handlers are removed. The old hidden Freezer handler was not a visible catalog entry and is not exposed by clicking arbitrary items.
- Shop clicks are cancelled for both inventories and drags are blocked. Purchase requires an active session, a positive debit, a permission grant, and an attempted refund on explicit grant failure. An ambiguous provider exception is logged for manual reconciliation.
- Coins validates amounts, guards integer overflow and missing accounts, checks Vault transaction responses and attempts compensation on failed transfer credit. Persistence is still provided by KPCore/Vault; local synchronization is not a distributed database transaction. Atomic cross-server persistence and crash recovery require changes in KPCore and provider integration.
- Cooldowns use UUIDs and monotonic deadlines with central expiry pruning rather than a delayed removal task per activation.
- Duplicate asynchronous leave attempts are suppressed and stale callbacks are invalidated on quit. Spawn validation and console argument handling were hardened. Full session persistence across restarts and all async join/leave races still require integration testing.
- CI now compiles and runs BuildVersionTest and ModernizationTest without server dependencies. Full plugin compilation remains separate.

Additional staging checks: repeated click/drag/shift-click on shop, Wasp vs Monk, disabled kits, denied permissions, insufficient coins, failed credit/refund, two concurrent sessions, disconnect during teleport, console commands, cooldown renewal/expiry, and database reconnect.

## Third modernization pass

- Selected ability state uses UUIDs, no insertion on read and value-based default comparison. Existing facade method names are retained; the internal legacy public map was removed.
- Updated kit identity comparisons in multiple listeners and abilities.
- Ninja uses UUID targets, a single cooldown, valid combat participants, same-world distance checks and protected-zone validation.
- TimeLord freeze state is UUID-keyed and overlapping activations cannot be cleared by an earlier callback. Frozen players can look around but cannot move position.
- Phantom tracks one flight activation with cloned armor and prior flight flags. Replaces server-wide particle scanning with per-activation countdown and particles once per second. Inventory movement is blocked during temporary flight; quit restores the saved kit armor.
- Monk uses the storage inventory only, never armor/offhand, avoids selecting the held slot and validates both players and protected zones.
- Thor, Stomper, Sonic and Deshfire cooldown completion callbacks no longer remove a newer cooldown.
- Transient cleanup runs on kit changes and quit; selected and cooldown registries are cleared on disable.
- CI adds independent AbilityRegistryTest. This tests state transitions only, not Bukkit event behavior.

Remaining validation: full plugin build with exact external dependencies; testing kit selection, death, respawn, kit change, protected regions, NPC targets, flight/armor restoration, cross-world teleport and overlapping freezes in Paper. Folia cross-region behavior is not certified. Other legacy ability state and delayed equipment changes still need review. The old public internal state fields removed in this pass may affect third-party extensions that referenced them directly.

## Fourth modernization pass

- Local UUID-based pending return journal records destination after normal disconnect restoration and when shutdown return teleport fails. The journal is read on subsequent login and deleted only after successful teleport. Atomic rename is attempted; filesystems without support fall back to replacement. This is not a full crash-safe inventory transaction; no inventory is serialized to disk by this change.
- Explicit exit, world-change exit and exit-item interactions share the existing guarded leave flow. Kicks are handled through actual disconnect events instead of destructive early kick callbacks.
- Centralized null-safe KPCore statistics access and removed redundant KDR lookups from the Discord stats command. SQL read failures now return a temporary unavailable message. No database schema migration, distributed transaction or connection pool change is claimed.
- Sonic and Deshfire use a shared dash activation service. A conditional activation token protects later sessions against stale armor restoration; original armor is cloned rather than replaced by hard-coded iron armor. Protected zones and invalid targets are skipped. Sonic selection now verifies its permission.
- SessionPersistenceTest checks local journal round-trip, replacement, deletion, malformed inputs and activation token isolation.

Still required: full plugin build, database integration and multiplayer tests, crash-safe inventory recovery, and cross-region Folia certification. The return journal records local world UUIDs, not cross-server routes. WorldGuard, exact dependency versions, and combat event behavior must be validated in staging.

## Fifth modernization pass
- X1 and Sumo use one reserved round per configured arena, with UUID identity, countdown state, and conditional exactly-once in-memory completion. Invitation expiry checks activation identity. Round start checks both teleports on Paper; countdown timers verify the current round, and disconnect removes both sides of the old match.
- Combat isolation rejects outside direct and player-projectile hits and blocks countdown damage. Sumo keeps zero-damage hits and water defeat; duplicate movement events cannot award the same round twice. Statistics persistence errors are logged; database writes are not atomic across accounts.
- Gladiator tracks the dynamic glass shell and original locations by match, checks available space/world height, protects owned glass from block break and explosions, blocks arena block placement and restores the survivor to that player's own origin. Shutdown removes owned glass. The old 2400/4800-tick Wither/timeout timing remains. Crash recovery of dynamic arena blocks has not been implemented.
- X1 and Sumo return to their respective waiting areas after respawn, and kit resets/disconnects route through cleanup. Because region-safe multi-player/world mutation is not certified, new rounds in these three modes are explicitly restricted to Paper. Synchronous match teleports can load chunks and should be profiled.
- RoundRegistryTest exercises reservation, countdown, opponent validation, concurrent completion and stale callback rejection. CI compiles only independent Java classes, not Bukkit integration.

## Sixth modernization pass
- One kit-selection renderer and 47 catalog entries replace duplicated legacy menus. The menu uses a per-viewer holder with slot bindings, cancels all inventory movement, checks current session and permissions again before dispatching one kit command, and hides kits whose disabled configuration flag is set. The old duplicate Monk command is consolidated to kmonk. Selection is restricted to waiting players without an active kit.
- Scoreboard skips players lacking the PvP objective or account instead of aborting all updates; only changed suffixes are written. Level arithmetic tolerates nonpositive requirements and missing prefixes. XP access handles missing accounts and bounded values.
- The ranking renderer generates the existing top-15 placeholders in a loop. Refresh no longer changes LuckPerms exclusions automatically; administrators control exclusions. Hologram integration still requires server testing.
- Gradle configures JUnit 5 and JaCoCo 0.8.13. The existing independent regression suites are also exposed through JUnit. The full-project LINE coverage verification has a minimum of 0.86, without excluding gameplay classes. This is a goal, NOT a measured result.
- The external compile dependency set is still absent. Use JDK 21 and Gradle 8.10+ and supply matching server API and integration JARs (including KP-Core) in libs/ or via -PkppvpLibs. Do not commit private binaries. With an approved dependency set, run:
  - `gradle writeDependencyManifest` to record the exact local SHA-256 hashes.
  - `gradle clean build -PrequireDependencyLock` to compile, run JUnit and generate the full-plugin JaCoCo report under build/reports/jacoco/test.
  - `gradle verifyRelease -PrequireDependencyLock` to enforce the 86% line coverage release gate.
- The source-checks CI still executes dependency-free tests only; it cannot certify compilation against Paper/KP-Core or 86% overall coverage. The manifest is not populated until the real binaries are supplied. No complete JAR has been verified.

## Public Maven dependency migration
The previous requirement to supply all public API JARs manually is superseded. Gradle now resolves Paper 1.21.11, VaultAPI 1.7.1, WorldGuard 7.0.15, WorldEdit 7.3.19, PlaceholderAPI 2.12.2, DecentHolograms 2.9.10, ajLeaderboards 2.11.0, annotations and Lombok via public Maven repositories. Paper provides its transitive Adventure and Bungee chat APIs. KPCore 5.2 contains the JDA and FoliaLib packages used by KP-PVP. Lombok annotation processing is configured.

The supplied KP-CORE-v5.2.jar remains local: copy it to libs/ and run `gradle clean build -PrequireDependencyLock`. Its SHA-256 is recorded in dependencies.sha256. This locks the private binary only; public snapshot and transitive artifacts are not yet fully locked. Do not commit the private JAR. Additional local JARs are not expected; if required, update the manifest with verified files.

`gradle resolvePublicDependencies` downloads and copies public APIs to build/public-dependencies without requiring KPCore or compiling the plugin. The new GitHub Actions workflow exercises that task and records resolved hashes. Successful resolution is not equivalent to a successful plugin compilation, runtime compatibility or 86% coverage. Stable WorldEdit/WorldGuard versions were selected for Paper 1.21.11 instead of the legacy Eclipse classpath's newer server API and beta dependencies; validate against the deployed plugins. No local Maven network access was available during this change.

## Coverage target: 93% (supersedes 86%)
- Whole-project JaCoCo LINE threshold is now 0.93 with no gameplay exclusions. It is a release gate, not a measured result.
- Added EconomyIntegrationTest, CoinCommandsTest, ProgressionIntegrationTest and RegistryEdgeCasesTest, exercising transaction outcomes, compensation, command authorization and validation, failed persistence, XP arithmetic, UUID isolation, clock wraparound, stale activation tokens and invalid journals. Mockito tests exercise plugin code with simulated providers, not live multiplayer or a live database.
- Resolved conflicting strict runtime constraints between WorldGuard and WorldEdit by declaring their Bukkit and core APIs nontransitive; Paper supplies shared server libraries. GitHub public dependency resolution run 46998649255 passed.
- Public JARs are now exported as a short-lived CI artifact; private KPCore remains local. Full build, execution of the new dependency-backed tests and measured 93% coverage still require an environment with both KPCore and resolved APIs. The independent source-check workflow does not measure full coverage.
- Run `gradle clean verifyRelease -PrequireDependencyLock` with KP-CORE-v5.2.jar in libs/. Inspect build/reports/jacoco/test/html/index.html and the XML/CSV report to prioritize uncovered gameplay branches. Do not publish a release until compilation and the coverage gate pass.

## Whole-project validation and 100% coverage target

The JaCoCo release verification now requires **100% line coverage** (minimum = 1.0), superseding 93%. This is not the current coverage.

For the first time in this modernization, the entire source was compiled locally with the supplied KP-CORE-v5.2.jar (verified SHA-256), Java 21, and real public Maven dependencies downloaded through GitHub Actions. Compilation identified and fixed an invalid negation expression in Main.java and incorrect superclass constructor calls in CooldownStartEvent and CooldownFinishEvent. Cooldown no longer inherits the unrelated legacy API static initialization. Added tests for combat isolation, projectiles, cooldown events, update checker responses/timeouts, and pending return locations.

Measured locally using JUnit Platform 1.11.4 and JaCoCo 0.8.13, with all project class files in the report:
- 165 Java source files; 191 analyzed compiled classes.
- 27 JUnit tests passed, 0 failed. These include the seven standalone regression groups with 533 checks.
- Line coverage: 419 / 10,722 = **3.91%** (10,303 lines not covered).
- Branch coverage: 244 / 4,878 = 5.00%.
- Instruction coverage: 3,204 / 54,967 = 5.83%.

Measured source snapshot: 9440fb19ce58fc001bb580c1ed3497c9c558bda0 plus Cooldown source change 76ddcb8512510f726ffb5294db4d87fd797cc516. The previous measured baseline before the new tests was 274 / 10,719 lines (2.56%), 20 JUnit tests passed.

The CI artifact named offline-validation contains source, public dependencies and test/coverage tools, but not private KP-Core. Extract it and run `bash offline-coverage.sh /path/to/KP-CORE-v5.2.jar`. The script validates the hash, compiles the whole source, executes tests, produces reports and fails when the coverage requirement is unmet. No classes were excluded from the coverage denominator.

Largest uncovered classes: Kits (824 lines), TrainingArea (764), Menu (487), Main (446), Join (377), X1 (301), Sumo (286), CrateInventory (247), Streak (196), API (151). Cover their actual behavior and failure paths with meaningful unit and integration tests. The current suite passes, but the 100% gate fails; live Paper/Folia multiplayer and database testing are still outstanding. Do not equate test success, configured target, or source-check workflow success with achieved coverage.

## Measured coverage milestone: 10% exceeded
Added 34 parameterized JUnit kit-selection cases covering 14 legacy Kits commands and 20 dedicated executors. They assert that selection outside KitPvP does not clear the inventory or register an ability, and that valid selection registers the expected kit and delivers equipment. Paper registries, inventories and external side effects are simulated using Mockito; this is not a live-server integration test. The tests exposed Shielder incorrectly registering as Basic; the kit identity and feedback were corrected.

Local Java 21 + actual dependencies + JaCoCo 0.8.13, no production class exclusions:
- 61/61 JUnit tests passed, 0 failures.
- Lines: 1,879 / 10,722 = 17.52% (8,843 remaining).
- Branches: 544 / 4,878 = 11.15%.
- Instructions: 11,024 / 54,967 = 20.06%.
- Kits.java: 586 / 824 lines covered (71.12%).
- Previous line coverage 3.91%; improvement 13.62 percentage points using unrounded ratios.
The requested interim milestone of 10% is exceeded. The ultimate 100% gate remains unmet. Measured snapshot: offline-validation at 9440fb19ce58fc001bb580c1ed3497c9c558bda0, plus Cooldown decoupling and the Shielder fix and KitSelectionTest through commit 768bd8ce5b2a40b3cc14f884ee4846e20d9c5bff. Reports are generated from the local compiled classes; no live multiplayer certification is claimed.
