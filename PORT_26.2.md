# Port plan: Minecraft 26.1.2 -> 26.2

Working doc for the 26.2 port. Tick boxes as steps finish, and add findings to the log at the bottom.
PORTING.md stays the record of the 1.20.1 -> 26.1.2 port and of the accepted divergences; do not reintroduce them.

## Ground rules
- Work on branch `port/26.2`. `main` stays 26.1.2 so it can ship hotfixes until the 26.2 release (see Phase 6 for the branch switch).
- Let the compiler drive: bump versions, run `gradlew compileJava`, fix errors one package at a time.
- Look up every API change in the primer or the 26.2 sources (Loom genSources) before fixing it. Never guess a renamed method.
- Keep gameplay behaviour identical. Change only the code that has to change for the new API.
- Optional compat (JEI, REI, Trinkets) must never block the core build. If one compat package is stuck, stub it and note it here.

## References
- Fabric 26.2 post: https://fabricmc.net/2026/06/15/262.html
- Fabric porting docs: https://docs.fabricmc.net/26.2/develop/porting/
- NeoForge 26.1 -> 26.2 primer (vanilla changes): https://docs.neoforged.net/primer/docs/26.2/
- Fabric example mod, 26.2 branch: https://github.com/FabricMC/fabric-example-mod

## Target versions (checked against the maven repos on 2026-12-16)
| Property | Now (26.1.2) | 26.2 | Source |
|---|---|---|---|
| minecraft_version | 26.1.2 | 26.2 | |
| loader_version | 0.20.1 | 0.20.1 (latest) | maven.fabricmc.net |
| loom_version | 1.20.2 | 1.20.2 (latest stable, needs >= 1.17) | maven.fabricmc.net |
| Gradle wrapper | 9.9.0 | keep (needs >= 9.5.1) | |
| fabric_api_version | 0.155.4+26.1.2 | 0.161.2+26.2 (last 26.2 build) | maven.fabricmc.net |
| energy_version | 5.0.0 | 5.0.0 (declares `minecraft >=26.1-`) | maven.fabricmc.net |
| jei_mc_version / jei_version | 26.1.2 / 29.54.0.123 | 26.2 / 30.48.0.244 | maven.blamejared.com `jei-26.2-*` |
| rei_version | 26.1.819 | 26.2.821 | maven.shedaniel.me |
| architectury (compileOnly) | 20.0.6 | 21.0.2 (what the REI 26.2.821 pom names) | REI pom |
| cloth basic-math | 0.6.1 | check the REI 26.2.821 pom, keep if it resolves | |
| trinkets_version | 4.0.1+26.1 | 4.1.1+26.2 | maven.nucleoid.xyz |
| patchouli_version | 26.1-94-beta | no 26.2 build (Modrinth latest = 26.1-94-beta) | api.modrinth.com |
| Java | 25 | 25 (no change stated; confirm Minecraft 26.2 does not need newer) | |

## Known 26.2 changes that touch us
From the Fabric post. The primer has the full list; read it before Phase 3.
- **GUI split:** GUI and HUD methods moved from `Minecraft` into the new `Gui` and `Hud` classes. `Minecraft.getInstance().setScreen()` becomes `Minecraft.getInstance().gui.setScreen()`. A grep finds `Minecraft...screen` in 3 files. Expect `Minecraft.screen` reads and HUD overlays (`lib/client`, the builder/noclip HUD text, the spectral HUD) to break.
- **Registration ids:** block and item ids now live in `BlockIds`, `BlockItemIds` and `ItemIds`, and data generation uses those keys. `valueLookupBuilder` is gone. We don't use `valueLookupBuilder`, but check `DeferredRegister` emulation in `lib/` and `registry/`.
- **Rendering:** this is the main focus of 26.2, and raw OpenGL now has to go through Blaze3D because of the Vulkan backend. Grep hits: 2 files with `GL11`/`GlStateManager`/`RenderSystem.`, 31 with `SubmitNodeCollector`, 33 with `BlockEntityRenderer`.
- **New Fabric API, optional:** a `"fabric:remove"` key in tag JSON, `EntityFluidInteractionRegistry` (could replace custom fluid swim and boat logic later), and enum extensions. None of these is needed for the port.

## Phases

### Phase 0: prep
- [x] Commit or stash the uncommitted publishing work on `main` (`build.gradle` publishMods, `.github/`, `gradlew`) so the port starts from a clean tree. Ask the user first. (Done in a7addb2.)
- [x] Create branch `port/26.2`.
- [x] Read the NeoForge 26.2 primer. List here every section that touches packages we use (screens/GUI, HUD, rendering/BER, registries, items/components, recipes, fluids, entities, menus, networking).
  Primer sections: Pack Changes; Too Many Rendering Changes (Vulkan, Blend Factors, GPU Formats, Rewriting Vertex Formats,
  Multiple Color Target States, Bind Group Layouts, Render Areas, Replacing `ChatFormatting` in Components, Gui Reorganization,
  Font Preparations, Submitting Gizmos, Feature Rendering: The Takeover, Dispatching Picture-In-Picture, Shape Outlines Feature);
  Object Collections; Advancements and Entity Sub Predicates; More Resource Keys and Separating Registry Objects (Tags Provider
  Changes); Minor Migrations. Only the start and the end of the page could be read verbatim, so the middle (registries, items,
  object collections) is looked up in the 26.2 sources instead. Notes that touch us:
  - Gui reorganization: `Minecraft.screen` -> `Minecraft.gui.screen()`, `Minecraft.setScreen` -> `Minecraft.gui.setScreen`,
    `gui.setOverlayMessage` -> `gui.hud.setOverlayMessage`. HUD state lives in `Hud`, reached through `Gui`.
  - Fonts: `Font` draw methods removed; use `submitText` on the collector, or `Font.prepareText` + `Font.GlyphVisitor`.
  - Shape outlines: `OrderedSubmitNodeCollector#submitShapeOutline` replaces `ShapeRenderer`.
  - Vertex formats and pipelines: `VertexFormat.Mode` -> `PrimitiveTopology`, `VertexFormat.IndexType` -> `IndexType`,
    `RenderPipeline.Builder` `withVertexFormat` -> `withVertexBinding`, `withUniform`/`withSampler` -> `withBindGroupLayout`.
  - Feature rendering: `FeatureRenderDispatcher.prepareFrame` -> `PreparedFrame` (`executeSolid`, `executeTranslucent`, ...).
  - Minor: `Holder` sealed; `BlockPos#getCenter`/`getBottomCenter` reported removed; `net.minecraft.util.Tuple` reported
    removed; `MagmaCube`/`Slime` moved to `.monster.cubemob`; `EntityType#immuneTo` takes a `TagKey`;
    `AbstractFurnaceMenu` no longer takes a `RecipeType`.
  - Fabric docs: HUD via `HudElementRegistry` (`GuiGraphicsExtractor`), world rendering events in
    `net.fabricmc.fabric.api.client.rendering.v1.level` (`LevelRenderEvents`, `LevelExtractionEvents`); Loom >= 1.17,
    Gradle >= 9.5.1.

### Phase 1: build files
- [x] gradle.properties: set the versions from the table, and the Minecraft target: `mc_label=26.2`, `mc_supported=26.2`, `mc_dependency=~26.2`.
- [x] build.gradle: architectury `20.0.6` -> `21.0.2`. Drop `localRuntime` Patchouli for now; it has no 26.2 build. Update the Patchouli comment.
- [x] fabric.mod.json: nothing to do, the `minecraft` range comes from `mc_dependency` in gradle.properties.
- [x] `gradlew --refresh-dependencies genSources`, so the 26.2 sources are there to look things up in.
- [x] Check that `cyclic.classtweaker` entries still resolve (Loom reports bad entries at build time).

### Phase 2: core compile (no compat)
- [ ] Temporarily exclude `compat/jei`, `compat/rei` and `compat/trinkets` from compilation (sourceSets exclude) so core errors come first.
- [ ] `gradlew compileJava` and record the error count per package here.
- [ ] Fix in this order: `lib/` (the NeoForge emulation everything depends on), `registry/`, `mixin/` (check that every injection target still exists; a failed mixin only shows up at runtime), then blocks/items/tiles, then client (screens, HUD, renderers).
- [ ] Mixins: for each of the 23 mixin classes, confirm the target method signature against the 26.2 sources, not just that it compiles.

### Phase 3: compat
- [ ] Put the compat packages back.
- [ ] JEI 29 -> 30: fix `compat/jei` (8 files). Check the JEI changelog for 30.x API breaks.
- [ ] REI 26.2.821: fix `compat/rei` (5 files).
- [ ] Trinkets 4.1.1: `compat/trinkets/TrinketsCompat`, plus the `data/trinkets` slot JSON format.
- [ ] Team Reborn Energy: no code change expected (3 files use `EnergyStorage`). Confirm it loads with the Fabric API 26.2 transfer API (8.0.14).
- [ ] Patchouli: the data stays (the recipe has a load condition). Recheck Modrinth for a 26.2 build before release.

### Phase 4: data and resources
- [ ] runData or runServer: look for recipe, loot table, tag and model JSON load errors in the log, since 26.2 may change data formats (check the primer).
- [ ] `sh tools/build_all.sh` validate steps, if the formats changed.

### Phase 5: runtime
- [ ] `gradlew runServer`: clean start, no mixin apply failures, no registry errors.
- [ ] `gradlew runClient` with JEI, then `-Prei_runtime=true` with REI.
- [ ] Smoke test: one of each kind: machines with GUIs (melter, solidifier, packager), cables, tank, collectors, sliders, BER previews (structure builder, scepters), HUD text, inventory cake key, trinket slots, JEI/REI pages, shields, fluids (swim, slime flow).
- [ ] Try the experimental Vulkan backend once, to catch leftover raw GL calls.

### Phase 6: release
- [ ] `fabric_revision` starts at 1 for 26.2 (it is counted per Minecraft target). Version and tag: `1.13.7+fabric.1.mc26.2`, see README, Versioning.
- [ ] Branch switch: create `mc/26.1` from `main` (26.1.2 keeps getting fixes there), then merge `port/26.2` into `main` through a pull request.
- [ ] Update README and PORTING.md, and record the 26.2 divergences.
- [ ] Release only after the user approves.

## Log
- 2026-12-16: Plan written. Dependency versions checked on the maven repos. Next: Phase 0.
- 2026-12-16: Phase 0 done (publishing work was already in a7addb2; branch `port/26.2` from main 5544caf).
- 2026-12-16: Phase 1. Rechecked: Minecraft 26.2 release (rc-2 before it) needs Java 25; fabric-api 0.161.2+26.2 is the
  latest 26.2 build; JEI 30.48.0.244, REI 26.2.821, Trinkets 4.1.1+26.2, energy 5.0.0 are the latest. The REI 26.2.821
  poms name architectury-fabric 21.0.2 and cloth-config 26.2.155, no basic-math, so basic-math 0.6.1 stays.
  Patchouli has no 26.2 build, `localRuntime` commented out. genSources ran; `validateAccessWidener` passed, so every
  `cyclic.classtweaker` entry resolves on 26.2.
