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
