# Cyclic Fabric [![](https://cf.way2muchnoise.eu/1873337.svg)](https://www.curseforge.com/minecraft/mc-mods/cyclic-fabric) [![](https://cf.way2muchnoise.eu/versions/1873337.svg)](https://www.curseforge.com/minecraft/mc-mods/cyclic-fabric)

A Fabric port of [Cyclic](https://github.com/Lothrazar/Cyclic) by Lothrazar for Minecraft 26.4, 26.3, 26.2 and 26.1.2.

Cyclic is a large, mixed-content mod: machines, item/fluid/energy cables, tools and scepters, charms, food, enchantments, potions, fluids, decorative blocks and much more. This port brings the content of **Cyclic 1.13.7 for Minecraft 1.20.1** to Fabric, keeping the same item/block ids, recipes, config keys and behaviour wherever the game allows.

If you play on Forge or NeoForge, use the original mod: [CurseForge](https://www.curseforge.com/minecraft/mc-mods/cyclic) / [GitHub](https://github.com/Lothrazar/Cyclic).

This port is not affiliated with or supported by Lothrazar. Please report issues [here](https://github.com/IBR1ZEI/Cyclic-Fabric/issues), not on the original repo.

## Status

Beta. The full content compiles and runs, and the core systems (collectors, cables, tanks, GUIs, inventory cake) have been tested in game. Other content has not all been played through yet, so expect bugs and back up your worlds.

## Versions

| Minecraft | Branch | Status | Latest release |
|---|---|---|---|
| 26.4, 26.4.1 | [`mc/26.4`](https://github.com/IBR1ZEI/Cyclic-Fabric/tree/mc/26.4) | Current | [`v1.13.7+fabric.1.mc26.4`](https://github.com/IBR1ZEI/Cyclic-Fabric/releases/tag/v1.13.7%2Bfabric.1.mc26.4) |
| 26.3 | [`mc/26.3`](https://github.com/IBR1ZEI/Cyclic-Fabric/tree/mc/26.3) | Maintained | [`v1.13.7+fabric.1.mc26.3`](https://github.com/IBR1ZEI/Cyclic-Fabric/releases/tag/v1.13.7%2Bfabric.1.mc26.3) |
| 26.2 | [`mc/26.2`](https://github.com/IBR1ZEI/Cyclic-Fabric/tree/mc/26.2) | Frozen | [`v1.13.7+fabric.3.mc26.2`](https://github.com/IBR1ZEI/Cyclic-Fabric/releases/tag/v1.13.7%2Bfabric.3.mc26.2) |
| 26.1.2 | [`mc/26.1`](https://github.com/IBR1ZEI/Cyclic-Fabric/tree/mc/26.1) | Frozen | [`v1.13.7+fabric.3.mc26.1.2`](https://github.com/IBR1ZEI/Cyclic-Fabric/releases/tag/v1.13.7%2Bfabric.3.mc26.1.2) |

Downloads are on [CurseForge](https://www.curseforge.com/minecraft/mc-mods/cyclic-fabric) and on the [GitHub releases](https://github.com/IBR1ZEI/Cyclic-Fabric/releases) page. What each status means is described under [Supported Minecraft versions](#supported-minecraft-versions).

## Requirements

| | Version |
|---|---|
| Minecraft | one of the versions above |
| Fabric Loader | 0.20.1 or newer |
| [Fabric API](https://modrinth.com/mod/fabric-api) | for your Minecraft version |
| Java | 25 |

Team Reborn Energy is bundled in the jar, so you don't need to install it separately.

## Optional integrations

| Mod | What you get |
|---|---|
| JEI | Recipe categories for Cyclic machines, catalysts, recipe transfer, item info pages. On Minecraft 26.4.1 JEI needs [MezzConfig](https://modrinth.com/mod/mezzconfig) 0.7.5 or newer |
| REI | The same categories and transfer handlers as JEI. Not in the 26.4 build: REI has no Minecraft 26.4 release yet |
| Trinkets (Updated, `eu.pb4`) | Charms and accessories in trinket slots; replaces Curios from the Forge version |
| Patchouli | The Cyclic guide book (Patchouli has no Minecraft 26.4 release yet; the book appears once it does) |

Botania and CraftTweaker integrations from the Forge version are **not** included, because those mods have no Minecraft 26.4 releases.

## Differences from the original Cyclic

- **Content follows Cyclic 1.13.7 (Minecraft 1.20.1), not the 26.1.2 NeoForge release.** The newer original versions renamed or removed some content; this port keeps the 1.20.1 set and ids. Worlds and recipes made for the original 26.1.2 version are not guaranteed to be compatible.
- The mod id is still `cyclic`, so datapacks, recipes and configs written for Cyclic 1.20.1 keep working. Don't install this together with the original Cyclic (for example through a Forge-on-Fabric compatibility layer); the two will conflict.
- Curios slots are replaced by Trinkets slots.
- Settings cards and filter cards stack to 64 (the original limits them to 1). The settings card recipe still makes 4. Cable and item collector filter slots hold one card.
- Known accepted divergences: the hopper blocks tick on the server only, and the sound muffler counts both muffler types together.

## Building

```
./gradlew build
```

The jar is written to `build/libs/`. You need JDK 25. If Gradle doesn't pick it up, set `JAVA_HOME`, or add `org.gradle.java.home=<path to JDK 25>` to your user-level `~/.gradle/gradle.properties` (not the project's).

Development runs:

```
./gradlew runClient                    # with JEI
./gradlew runClient -Prei_runtime=true # with REI instead (needs rei_version in gradle.properties)
./gradlew runServer
```

Add `--args="--graphicsBackend VULKAN"` to `runClient` to test the Vulkan renderer.

## Versioning

Versions are `<cyclic version>+fabric.<n>.mc<minecraft>`, for example `1.13.7+fabric.1.mc26.1.2`:

- `1.13.7`: the original Cyclic release this port follows (`upstream_version`).
- `fabric.<n>`: port releases on top of it, counted separately for each Minecraft target; back to 1 when the port moves to a new Cyclic version (`fabric_revision`).
- `mc<minecraft>`: the Minecraft target, one version (`mc26.1.2`) or a whole line when one jar covers several (`mc26.1`) (`mc_label`).

The same Cyclic release can then ship for several Minecraft versions without clashing: `v1.13.7+fabric.1.mc26.1.2` and `v1.13.7+fabric.1.mc26.2` are different tags. The jar is named `cyclic-fabric-<minecraft>-<cyclic version>+fabric.<n>.jar`.

All of it is set in `gradle.properties`, together with `mc_supported` (the Minecraft versions listed on CurseForge) and `mc_dependency` (the `minecraft` range in `fabric.mod.json`).

### Branches and releases

- Every Minecraft version has its own `mc/<version>` branch, for example `mc/26.4` and `mc/26.3`. There is no `main`.
- The default branch is the newest supported version. When the port moves to a new Minecraft version, its branch is created from the previous one and becomes the default.
- Changes go in through pull requests to the branch of the version they are for. Fixes for older versions are cherry-picked into their branches, also through pull requests.
- To release, bump the version in `gradle.properties` on the branch of that Minecraft version, then publish a GitHub release from that branch with the tag `v<version>`, for example `v1.13.7+fabric.2.mc26.1.2`. The publish workflow checks that the tag matches the mod version, attaches the jar and uploads it to CurseForge.

### Supported Minecraft versions

| Status | Which versions | What they get |
|---|---|---|
| Current | the newest version, on the default branch | new features, fixes, ports of new Cyclic releases |
| Maintained | the previous version, on its `mc/<version>` branch | bug fixes only |
| Frozen | everything older | nothing; the branch and its releases stay available |

- At most two versions are supported at a time: current and maintained.
- When the port moves to a new Minecraft version, the old current version becomes maintained and the old maintained one is frozen.
- Maintained versions get fixes for crashes, data loss, broken items or blocks, and security issues. New content, config changes and balance changes stay on current.
- A fix is made on the current version's branch first, then cherry-picked into the maintained branch, unless the bug exists only there.
- A version that many modpacks stay on (as 1.20.1 and 1.21.1 did) can be kept as a long-term version instead of being frozen. That is decided when it would be frozen and noted in this section.

## Credits

- **Lothrazar**: original author of [Cyclic](https://github.com/Lothrazar/Cyclic) and [FLib](https://github.com/Lothrazar/FLib), including all original code, textures, models and sounds. If you enjoy the mod, consider [supporting Lothrazar](https://www.patreon.com/Lothrazar).
- **BR1ZE**: Fabric port.

## License

MIT, the same license as the original Cyclic and FLib. See [LICENSE](LICENSE) for the full copyright notices and where each part of the code comes from.
