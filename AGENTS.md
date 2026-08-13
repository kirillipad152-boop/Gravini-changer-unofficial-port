# AGENTS.md

Fabric mod — directional-gravity mod for **Minecraft 1.21.11**, distributed anonymously. Not a git repo (`.git` absent, don't rely on git status/diff for change detection).

## Build & verify
- Jar only: `./gradlew build -x test` (fast; artifact in `build/libs/`).
- Unit tests: `./gradlew test` (JUnit 5; pure-logic tests on util/config/animation classes, run without a game client — they pass). CI (`.github/workflows/build.yml`) runs full `./gradlew build` on JDK 25.
- Local JVM is Java 26; project targets Java 21 (`options.release = 21`). Do not bump this.
- Gradle caches deps in `~/.gradle`; first build needs network.

## Mappings — critical
- Source uses **official Mojang mappings** (`loom.officialMojangMappings()`). The `yarn_mappings` line in `gradle.properties` is legacy/unused — ignore it.
- All code and mixin target strings are Mojang names (`Entity.move`, `Camera.setup`, `Level`, ...). Mixin `@At`/`@Inject` descriptors must match MC 1.21.11 exactly.
- There is **no refmap** in the built jar. If a `@Inject/@ModifyVariable` handler signature doesn't match the target method, the game hard-crashes at startup with `Invalid descriptor ... Expected (...) but found (...)`.

## Intentional obfuscation — do NOT "fix"
- Output jar is `Gravini-changer-unofficial-port.jar` (both `tasks.jar` and `remapJar` `archiveFileName` in `build.gradle.kts`).
- `fabric.mod.json`: `name` = `Gravini-changer-unofficial-port`, `description` = `Gravini changer unofficial port`, `icon` field removed, icon PNG deleted, `license` field removed (no license). Mod id = `nr`, package `com.moigferdsrte.n`, version `1.0.0`.

## Mixin setup
- 3 configs: `nr.mixins.json` (required, common+client), `nr.bedrockify.mixins.json` + `nr.seamlessportals.mixins.json` (optional; shared plugin `NMixinPlugin` gates them by mod presence).
- `PlayerDirectionalCollisionMixin` is applied **only when seamlessportals is NOT loaded** (it conflicts). If editing it, remember the conditional.
- Known landmine: `client.CameraMixin` must inject `Camera.setup` with handler `(Level, Entity, boolean, boolean, float, CallbackInfo)` — a `(float, CallbackInfo)` variant crashes on 1.21.11. Old crashes exist in Prism instance `Simply Optimized Forked/minecraft/crash-reports/` if you need a reference.

## Gravity model
- Direction = attribute `nr:gravity_direction` (`DirectionalAttribute`, values 0..5 = DOWN,UP,NORTH,SOUTH,WEST,EAST). Strength = `nr:gravity_strength` (5..15, default 9.8).
- Core helper: `GravityDirectionUtil` (`getGravityDirection`, `getOwnGravityDirection`, `getGravityVector`, `applyGravity`, ...). Coordinate transforms in `RotationUtil` (world<->player space per direction).
- Entity collision/physics are remapped in `mixin/EntityMixin`, `LivingEntityMixin`, `PlayerMixin`, server-side `ServerGamePacketListenerImplMixin`.

## Gravity zones (`/gravityzone` commands, permission level 2)
- Commands: `create`, `createworld`, `remove`, `list`, `clear` (see `command/GravityZoneCommand`). Zones persist via `GravityZoneSavedData` (overworld data storage; old file name `nr_zones.dat`).
- **Positional stateless model** (`zone/GravityZoneManager`): a zone affects an entity/particle only if it is within the zone's XZ box **and** its Y is above `planeY = (minY+maxY)/2` (`getZoneDirection` / `getZoneDirectionAt`). Direction is computed on the fly from coordinates — the persistent `nr:gravity_direction` attribute is **never** touched by zones, so it survives restarts and leaving a zone simply falls back to the attribute (that refactor fixed the old "whole world stuck in one gravity after restart" bug).
- Zone list cache refreshed by `tick()` every 2 server ticks; `updateZones()` bumps a `version` — `init/ModEvents` broadcasts `network/GravityZoneSyncPayload` (S2C) to all players when it changes and on player JOIN. Client stores zones via `NClient.onInitializeClient()` (receiver registered there).
- `getOwnGravityDirection` checks the zone direction **first**, then the attribute — the zone wins for any entity (incl. `FallingBlockEntity`, items) without writing the attribute.
- **Falling blocks (sand/gravel) in zones**: `mixin/FallingBlockEntityMixin` redirects the hard-coded `Direction.DOWN`/`blockPos.below()` in `FallingBlockEntity.tick()` so the support side, placement context and fall direction follow the zone gravity direction — sand now places "as a normal block in the gravity direction" instead of dropping as an item.
- **Particles in zones**: `mixin/client/ParticleMixin` targets `Particle` (NOT `FallingDustParticle`) and wraps `Particle.move(DDD)V` via MixinExtras `@WrapMethod`, gated by `instanceof FallingDustParticle`. It adds a per-direction gravity increment (`0.003`) toward the zone gravity direction with a terminal-velocity clamp (0.14), then stores `this.yd = newYd + 0.003` so the vanilla trailing world-down statements in `FallingDustParticle.tick()` (`yd -= 0.003`, `yd = max(yd, -0.14)`) net out and fall-dust keeps drifting the zone way.
- **Landmine (fixed 2026-08-11)**: a previous `FallingDustParticleMixin` crash-booted the client (`@Shadow field field_3851 was not located in the target class net.minecraft.class_682`) because Sponge, with no refmap, will **not** resolve a plain `@Shadow` for a field inherited from a superclass — it only looks at the target class's own declared fields. `field_3851`/`field_3874`/`field_3854`/`field_3871`/`field_3869` (= Particle `level`/`x`/`y`/`z`/`yd`) all live on `class_703` (Particle), so the mixin must target `Particle` itself (or use an @Accessor interface). If you ever `@Shadow` fields again, verify via `intermediary.tiny` which class declares them. Vanilla `FallingDustParticle.tick()` gravity constants fold to `0.003000000026077032D` / `-0.14000000059604645D`.