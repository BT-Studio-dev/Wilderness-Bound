# WildernessBoundCore

Custom Paper 26.3 / Java 25 core plugin for **Wilderness Bound**:

- **ChestGuard** — anti chesting-hacker engine (illegal chest reach / line-of-sight, chest stealer VLs, hidden chest ESP honeypot decoys, LibertyBans auto-ban hook)
- **Lobby Hub** — `/lobby` teleport, safe survival inventory preservation, hub hotbar protections
- **`/wb`** admin command (`status`, `ac`, `honeypot`, `setlobbyspawn`, `reload`)

## Build

The JAR is built automatically by GitHub Actions
(`.github/workflows/build-wildernessboundcore.yml`) on every push that
changes this folder:

1. Installs JDK 25 (Temurin) + latest Gradle
2. Runs `gradle build` (resolves `paper-api` and Adventure from
   `repo.papermc.io` / Maven Central)
3. Commits `build-artifacts/WildernessBoundCore-1.0.0.jar` back onto the
   branch — download it via:

```
https://raw.githubusercontent.com/BT-Studio-dev/Wilderness-Bound/arena/3e7a7c63-wilderness-bound/build-artifacts/WildernessBoundCore-1.0.0.jar
```

Local build (needs JDK 25):

```bash
cd plugins-src/WildernessBoundCore
gradle build   # or: ./gradlew build
```

> CI output is committed to `build-artifacts/` on this branch.
