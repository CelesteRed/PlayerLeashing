# Player Leashing

Leash other players with a lead. Ships as a **Fabric** / **NeoForge** mod and as a
**Bukkit / Spigot / Paper / Purpur** plugin.

## Supported versions

| Minecraft          | Mod loaders      | Plugin (Bukkit / Spigot / Paper / Purpur) |
|--------------------|------------------|-------------------------------------------|
| 26.4               | Fabric           | yes                                       |
| 26.3               | Fabric           | yes                                       |
| 1.21.11            | Fabric, NeoForge | yes                                       |

26.x and newer are Fabric only for mods; NeoForge builds exist for 1.21.11 and older. The
plugin is a single jar for every server from 1.20.1 through 26.4.

## Setup

Drop the `.jar` for your platform into the server's (and optionally the client's) folder:

- **Fabric**: `playerleashing-fabric-<version>+<minecraft>.jar` → `mods/`
- **NeoForge** (1.21.11): `playerleashing-neoforge-<version>+1.21.11.jar` → `mods/`
- **Bukkit / Spigot / Paper / Purpur**: `playerleashing-bukkit-<version>.jar` → `plugins/`

Right-click a player while holding a lead to leash them; right-click them again to take the
lead back.

## Game rules (mod)

- `player_leashing_enabled` (bool, default `true`): master switch
- `player_leashing_distance_min` (int, default `4`): distance before the leash pulls the player back
- `player_leashing_distance_max` (int, default `10`): distance at which the leash snaps
- `player_leashing_allow_leashed_remove_fence_knot` (bool, default `false`): may a leashed player remove fence knots

## Config (plugin)

Plugins cannot register game rules, so the plugin reads the same four settings from
`plugins/PlayerLeashing/config.yml`: `enabled`, `distance-min`, `distance-max` and
`allow-leashed-remove-fence-knot`.

## Building

This is an [Architectury](https://docs.architectury.dev/) multiloader project:

- `common/` - shared logic and mixins (Mojang names)
- `common/src/compat/<era>/` - small per-version API shims; `compat=` in the version file picks one
- `fabric/`, `neoforge/` - loader entrypoints and manifests
- `bukkit/` - the plugin (compiled against the 1.20.1 API so one jar runs everywhere)
- `versions/<minecraft>.properties` - Minecraft, Java and loader pins for each supported version

Each Gradle run builds one Minecraft version (JDK 25 builds all of them):

```sh
./gradlew build                        # default version (mc_version in gradle.properties)
./gradlew build -Pmc_version=26.3      # a specific version
./build-all.sh                         # every version, release jars collected in dist/
```

`settings.gradle` enforces the loader policy: 26.x builds include only `fabric` (no-remap
Loom, unobfuscated), 1.21.11 and older include `fabric` and `neoforge` (remapping Loom with
Mojang mappings). The plugin is built every time.

To add a Minecraft version, add `versions/<minecraft>.properties` (copy the closest one),
and a new `common/src/compat/<era>/` shim if the Minecraft API changed.

## Releasing

Releases go to [Modrinth](https://modrinth.com/project/player-leashing) automatically:

1. Bump `mod_version` in `gradle.properties` and push.
2. Publish a GitHub Release tagged `v<mod_version>` (e.g. `v1.4.0`); its notes become the
   Modrinth changelog, and a pre-release is uploaded as a Modrinth beta.

The `publish` workflow then builds every version in `versions/`, uploads each jar as its own
Modrinth version (`1.4.0+26.4-fabric`, `1.4.0+1.21.11-neoforge`, `1.4.0-bukkit`, ...) and
attaches the jars to the GitHub release. It uses the `MODRINTH_TOKEN` repository secret
(Modrinth PAT with the "Create versions" scope). Versions already on Modrinth are skipped, so
a failed run can simply be re-run.

Manual upload from your machine: `./build-all.sh`, then
`MODRINTH_TOKEN=... ./scripts/publish-modrinth.sh` (`DRY_RUN=1` shows what would be uploaded).

## Incompatibilities

Does not work with Origins.

## License

MIT, see [LICENSE](LICENSE).
