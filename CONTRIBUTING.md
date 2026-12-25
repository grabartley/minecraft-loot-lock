# Contributing to Loot Lock

Thanks for helping improve Loot Lock. The [shared mod standards](https://github.com/grabartley/grabartley-plugins/blob/main/plugins/minecraft-modding/standards.md) apply here. This page covers what is specific to Loot Lock.

## Development Environment Setup

1. Install Java `21` (`.java-version` pins it for jenv and similar tools).
2. Clone the repository.
3. Run `./gradlew build` once to download dependencies and verify local setup.
4. Use the included Gradle tasks for all validation.

## Required Validation

Run this before opening or updating a PR:

- `./gradlew check`

This includes formatting checks, the no-comments rule, unit and client tests, coverage, side-safety verification, and checks that the built jar holds no gametests, no other mod and no unmapped Minecraft names.

## Side-Safety Rules

Loot Lock supports dedicated server operation. `src/main` must stay server-safe.

- `src/main/java` must not reference `net.minecraft.client.*`
- `src/main/java` must not reference `com.grahambartley.lootlock.client.*`
- Client UI, keybinds, networking senders, and rendering code must stay in `src/client/java`, under `com.grahambartley.lootlock.client`
- Client-side tests live in `src/clientTest/java`

## Validation Commands

- Side-safety only: `./gradlew verifyMainSourceSideSafety`
- Full verification: `./gradlew check`
- Unit tests only: `./gradlew test`
- Client tests only: `./gradlew clientTest`
- Coverage report (unit and client tests): `./gradlew test clientTest` writes `build/reports/jacoco/test/html/index.html`
- Gametests: `./gradlew runGametest` (report at `build/gametest-results.xml`)
- Dedicated server: `./gradlew runServerSmoke` starts one in `build/server-smoke`, the same run CI boots, waits on and stops. The first run stops at the Minecraft EULA: set `eula=true` in `build/server-smoke/eula.txt` and run it again. Type `stop` to end it

## Settings And Player Files

- Server policy lives in `<world>/lootlock/server-policy.json`. It holds one field, `allowDeleteRejectedItems`, which defaults to `true`. A missing file, invalid JSON, or a value that is not `true` or `false` gives the default. The file is only written when an operator or the world's host changes the policy, which replaces a bad one. This differs from the shared standards, which write the defaults, log a bad file and keep it.
- Player data lives in `<world>/lootlock/players/<uuid>.json`. A file that cannot be read is moved aside as `<uuid>.broken.<timestamp>.json`, and the player starts from defaults. If the move fails, that is logged and the next save overwrites the file. See [ADR 0002](docs/adr/0002-per-player-json-store.md).
- A `LevelStorage` mixin opens a `WorldSession` before the server exists. It loads the policy and creates the player store and pickup guard, and writes nothing until the first player data save. `SERVER_STARTED` opens a session only if that world has none, and `SERVER_STOPPED` closes it.
- `/lootlock policy` and `/lootlock player <target> ...` need permission level 2. The policy packet needs it too, except from the host of a singleplayer or LAN world, who can always change the policy from Settings. See [ADR 0005](docs/adr/0005-the-world-host-can-change-the-server-policy.md). Players manage their own profiles without it.
- Everything that affects filtering has a `/lootlock` command. Profile rename and colour are panel-only, since neither changes what gets picked up.
- Players without the mod are fully supported. Filtering runs on the server, and an operator can manage their profiles through `/lootlock player <target>`.

## Gametests

- They live in `src/gametest`, a small mod of its own that only the gametest runs load, so players never download it.
- Each class is named after the class it exercises with a `GameTest` suffix, and is listed under the `fabric-gametest` entrypoint in `src/gametest/resources/fabric.mod.json`.
- Structure templates live in `src/gametest/resources/data/loot-lock/gametest/structure`.
- A test for anything that moves or destroys items asserts where every item ended up: in the inventory, on the ground, or deliberately deleted.

## Translations

Every string a player sees has a key in `LootLockLang`. The lang files live in `src/main/resources/assets/loot-lock/lang/`, so text sent by the server resolves too. `en_us.json` is the source of truth, and `LootLockLangTest` fails if a key and an English value do not match up. Nothing tests the other languages, so check them in review.

## Recipe Viewers

JEI and REI are optional. Each integration is one class under `client/compat`, loaded through that mod's own entrypoint. Their shared logic lives in `RecipeViewerBridge`, which uses none of their types.

## The Build

Loot Lock builds with the Gradle plugin from [Minecraft Shared](https://github.com/grabartley/minecraft-shared/blob/main/docs/releasing.md#building-a-mod-with-the-plugin). The plugin sets the Minecraft, Fabric Loader, Fabric API and Loom versions, the formatting and style rules, the test setup and the store upload. `build.gradle` holds only what belongs to this mod.

To move to another version of the plugin, change it in `settings.gradle` and in the workflow tags in `ci.yml` and `cicd.yml` together. The minimum Loader and Fabric API versions in `fabric.mod.json` follow the plugin, so update the ones in `README.md` too.

## CI And Releases

Every pull request and push to `main` runs `.github/workflows/ci.yml`. It calls the shared mod workflow: `check`, the gametests, a boot of a real dedicated server, and a snapshot jar, each as its own job. The `checks / ci` job passes only when all of them do.

A release is a manual run of `.github/workflows/cicd.yml` with a bump (patch, minor or major) and a type (alpha, beta or stable). After the same checks it:

1. Bumps the version of the latest GitHub release.
2. Builds the jar, tags `v<version>` and creates the GitHub release. Alpha and beta are marked as prereleases.
3. Publishes the jar to Modrinth.
4. Adds every issue closed by a pull request merged since the last release to a `v<version>` milestone and closes it. A failure here never fails the release.

Tick `dry_run` to build and check the upload without tagging, releasing or uploading anything.

The release sets the version with `-Pversion`. The one in `gradle.properties` is for local builds.
