# Cyclic Fabric

A Fabric port of [Cyclic](https://github.com/Lothrazar/Cyclic) by Lothrazar for Minecraft 26.1.2.

Cyclic is a large, mixed-content mod: machines, item/fluid/energy cables, tools and scepters, charms, food, enchantments, potions, fluids, decorative blocks and much more. This port brings the content of **Cyclic 1.13.7 for Minecraft 1.20.1** to Fabric, keeping the same item/block ids, recipes, config keys and behaviour wherever the game allows.

If you play on Forge or NeoForge, use the original mod: [CurseForge](https://www.curseforge.com/minecraft/mc-mods/cyclic) / [GitHub](https://github.com/Lothrazar/Cyclic).

This port is not affiliated with or supported by Lothrazar. Please report issues [here](https://github.com/IBR1ZEI/Cyclic-Fabric/issues), not on the original repo.

## Status

Beta. The full content compiles and runs, and the core systems (collectors, cables, tanks, GUIs, inventory cake) have been tested in game. Other content has not all been played through yet, so expect bugs and back up your worlds.

## Requirements

| | Version |
|---|---|
| Minecraft | 26.1.2 |
| Fabric Loader | 0.20.1 or newer |
| [Fabric API](https://modrinth.com/mod/fabric-api) | for 26.1.2 |
| Java | 25 |

Team Reborn Energy is bundled in the jar, so you don't need to install it separately.

## Optional integrations

| Mod | What you get |
|---|---|
| JEI | Recipe categories for Cyclic machines, catalysts, recipe transfer, item info pages |
| REI | The same categories and transfer handlers as JEI |
| Trinkets (Updated, `eu.pb4`) | Charms and accessories in trinket slots; replaces Curios from the Forge version |
| Patchouli | The Cyclic guide book |

Botania and CraftTweaker integrations from the Forge version are **not** included, because those mods have no Minecraft 26.1 releases.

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
./gradlew runClient -Prei_runtime=true # with REI instead
./gradlew runServer
```
## Versioning

Versions are `<cyclic version>+fabric.<n>`, for example `1.13.7+fabric.1`. The first part is the original Cyclic release this port follows; `n` counts port releases on top of it and goes back to 1 when the port moves to a new Cyclic version. Both parts are set in `gradle.properties` (`upstream_version`, `fabric_revision`).

## Credits

- **Lothrazar**: original author of [Cyclic](https://github.com/Lothrazar/Cyclic) and [FLib](https://github.com/Lothrazar/FLib), including all original code, textures, models and sounds. If you enjoy the mod, consider [supporting Lothrazar](https://www.patreon.com/Lothrazar).
- **BR1ZE**: Fabric port.

## License

MIT, the same license as the original Cyclic and FLib. See [LICENSE](LICENSE) for the full copyright notices and where each part of the code comes from.
