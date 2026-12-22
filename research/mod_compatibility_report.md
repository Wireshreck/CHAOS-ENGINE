# Minecraft Modpack Inventory & Compatibility Notes

**Target:** `C:\Users\User\AppData\Roaming\.minecraft\modpacks\ed5f19fc-1fe7-30d3-9b17-59bdf3a42c6f`
**Research output:** `C:\Users\User\Documents\ChaosEngine\research\`
**Method:** Read-only inspection. Every top-level file in `mods/` was opened with
`System.IO.Compression.ZipFile` and its `fabric.mod.json` parsed. Nested Fabric API
modules were read from their own `fabric.mod.json` inside `META-INF/jars/`.
`modrinth.index.json`, `config/fabric_loader_dependencies.json`, `options.txt`,
directory listings, and the decompressed log `logs/2026-10-07-3.log.gz` were read.
Nothing in the Minecraft installation was modified, moved, or deleted.

---

## 1. Environment

| Property | Value | Source |
|---|---|---|
| Minecraft | **26.3** (Mojang release 2026-09-15) | log line `Loading Minecraft 26.3 with Fabric Loader 0.19.5`; `modrinth.index.json.dependencies.minecraft` |
| Mod loader | **Fabric Loader 0.19.5** | log line; `modrinth.index.json.dependencies."fabric-loader"` |
| Java | **25** | `java 25` in loaded-mod tree; `fabric-api` / multiple jars declare `java >=25` |
| Modpack | **Fabulously Optimized 15.0.0-alpha.5** | `modrinth.index.json` (`name`, `versionId`) |
| Mods loaded at runtime | **137** (includes nested modules, libraries and `minecraft`/`fabricloader`/`java`) | log line `Loading 137 mods:` |
| Top-level files in `mods/` | **43** — 42 active `.jar` files + 1 disabled `.no` file | directory listing |
| Instance type | Modrinth `.mrpack` installed into a `.minecraft/modpacks/` folder | `modrinth.index.json` present |

Machine context visible in the log: `Intel(R) UHD Graphics`, OpenGL 3.3.0,
LWJGL 3.4.3-snapshot, Mixin 0.8.7 / MixinExtras 0.5.5, user `wireshreck`,
singleplayer "New World" (integrated server). This is the machine that produced
the log — it is a data point, not a compatibility claim.

---

## 2. Inventory — top-level `mods/` files

`Env` is the literal `environment` value from `fabric.mod.json` (`client`,
`server`, `*`, or blank when the field is absent). `MC compat` / `Loader` are the
`depends.minecraft` / `depends.fabricloader` version constraints. "Mixins" and
"Requires" are counts of declared mixin configs and non-Minecraft/non-loader
/non-Java required dependencies. Full name, version, description, authors,
license, contact, all dependency maps, all entrypoints, all mixin config names,
hashes and download URLs are in `mod_inventory.json`.

| # | Jar file | Display name (id) | Version | Env | MC compat | Loader | Mixins | Requires | Modrinth ID |
|---:|---|---|---|---|---|---|---:|---:|---|
| 1 | animatica-0.6.2+26.3.jar | Animatica Refabricated [animatica] | 0.6.2+26.3 | client | ~26.3 | >=0.11.3 | 1 | 0 | xEyZuswh |
| 2 | bbe-fabric-1.3.9+mc26.3-mod.jar | BBE [betterblockentities] | 1.3.9+mc26.3 | client | >=26.3-rc.1 | >=0.16.7 | 2 | 1 | ONZm0H7Y |
| 3 | BetterGrassify-1.8.8+fabric.26.3.jar | BetterGrassify [bettergrass] | 1.8.8+fabric.26.3 | client | >=26.3 | * | 1 | 1 | m5T5xmUy |
| 4 | bettermounthud-1.3.1.jar | Better Mount HUD [bettermounthud] | 1.3.1 | client |  | >=0.11.3 | 1 | 0 | kqJFAPU9 |
| 5 | cape-provider-5.6.1.jar | Cape Provider [cape-provider] | 5.6.1 | client |  |  | 1 | 0 | orXAsira |
| 6 | cloth-config-fabric-26.3.159.jar | Cloth Config v26.3 [cloth-config] | 26.3.159 |  | >=26.3- | >=0.14.0 | 0 | 0 | 9s6osm5g |
| 7 | ConfigManager-fabric-26.1_26.2-1.1.3.jar | Config Manager [config_manager] | 1.1.3 | * | >=26.1 |  | 0 | 0 | jlNms3Jp |
| 8 | continuity-3.0.1+26.3.jar | Continuity [continuity] | 3.0.1+26.3 | client | >=26.3 |  | 1 | 1 | 1IjD5062 |
| 9 | controlify-3.5.3+mc26.3-universal.jar | Controlify [controlify] | 3.5.3+mc26.3 |  | >=26.3 <26.4 | >=0.19 | 4 | 1 | DOUdJVEm |
| 10 | CrashAssistant-fabric-26.2-26.3-1.11.14.jar | Crash Assistant [crash_assistant] | 1.11.14 | * | >=26.2 | >=0.19.3 | 2 | 0 | ix1qq8Ux |
| 11 | debugify-26.3.0.0.jar | Debugify [debugify] | 26.3.0.0 |  | =26.3 | >=0.19 | 2 | 1 | QwxR6Gcd |
| 12 | DistantHorizons-3.3.4-26.3-fabric-neoforge.no **[DISABLED]** | Distant Horizons [distanthorizons] | 3.3.4 | * | 26.3 | >=0.19.5 | 1 | 3 | - |
| 13 | dynamic-fps-3.11.10+minecraft-26.3.0-fabric.jar | Dynamic FPS [dynamic_fps] | 3.11.10 | client | >=26.2.0- | >=0.18.4 | 1 | 2 | LQ3K71Q1 |
| 14 | entity_model_features-3.3.10-26.3-fabric.jar | Entity Model Features [entity_model_features] | 3.3.10 | client | * | * | 1 | 1 | 4I1XuqiY |
| 15 | entity_texture_features-7.2.5-26.3-fabric.jar | Entity Texture Features [entity_texture_features] | 7.2.5 | client | * | * | 1 | 0 | BVzZfTc1 |
| 16 | entityculling-fabric-1.11.2-mc26.3.jar | EntityCulling [entityculling] | 1.11.2 |  | ~26.3 |  | 1 | 1 | NNAgCjsB |
| 17 | fabric-api-0.161.0+26.3.jar | Fabric API [fabric-api] | 0.161.0+26.3 | * | ~26.3- | >=0.19.3 | 0 | 0 | P7dR8mSH |
| 18 | fabric-language-kotlin-1.14.1+kotlin.2.4.20.jar | Fabric Language Kotlin [fabric-language-kotlin] | 1.14.1+kotlin.2.4.20 |  |  | >=0.19.5 | 0 | 0 | Ha28R6CL |
| 19 | ferritecore-9.0.0-fabric.jar | FerriteCore [ferritecore] | 9.0.0 | * | >=26.1 <27 | >=0.14.21 | 5 | 0 | uXXizFIs |
| 20 | ForgeConfigAPIPort-v26.3.1-mc26.3.x-Fabric.jar | Forge Config API Port [forgeconfigapiport] | 26.3.1 | * | ~26.3- | >=0.19.4 | 2 | 1 | ohNO6lps |
| 21 | ImmediatelyFast-Fabric-1.17.1+26.3.jar | ImmediatelyFast [immediatelyfast] | 1.17.1+26.3 | client | 26.3.x | >=0.19.3 | 2 | 0 | 5ZwdcRci |
| 22 | iris-fabric-1.11.7+mc26.3.jar | Iris [iris] | 1.11.7+mc26.3 | client |  | >=0.12.3 | 7 | 1 | YL57xq9U |
| 23 | Ixeris-4.6.8+26.3-fabric.jar | Ixeris [ixeris] | 4.6.8+26.3-fabric | client | >=26.3 | >=0.16.0 | 2 | 0 | p8RJPJIC |
| 24 | lambdynamiclights-4.13.0+26.3.jar | LambDynamicLights [lambdynlights] | 4.13.0+26.3 | client | ~26.3- | >=0.19.5 | 2 | 6 | yBW8D80W |
| 25 | lithium-fabric-0.26.2+mc26.3.jar | Lithium [lithium] | 0.26.2+mc26.3 | * | ~26.3 | >=0.19.5 | 2 | 1 | gvQqBUqZ |
| 26 | main-menu-credits-1.4.0+26.2-universal.jar | Main Menu Credits [main_menu_credits] | 1.4.0+26.2 | client | >=26.2 | >=0.19 | 2 | 0 | qJDfP7WN |
| 27 | mixintrace-1.0-26.1-universal.jar | MixinTrace Reborn [mixintrace] | 1.0 | * | 26.x |  | 1 | 0 | Ok6FyXJ9 |
| 28 | modmenu-21.0.0.jar | Mod Menu [modmenu] | 21.0.0 | client | >=26.3- | >=0.19.2 | 1 | 4 | mOgUt4GM |
| 29 | morechathistory-2.0.0.jar | More Chat History [morechathistory] | 2.0.0 | client | >=26.1 | >=0.18.4 | 1 | 0 | 8qkXwOnk |
| 30 | moreculling-fabric-26.3-1.9.0.jar | More Culling [moreculling] | 1.9.0 | client | >=26.3 | >=0.15.0 | 2 | 1 | 51shyZVL |
| 31 | NoChatReports-FABRIC-26.3-v2.21.0.jar | No Chat Reports [nochatreports] | 26.3-v2.21.0 | * | >=26.3 | >=0.19.5 | 2 | 1 | qQyHxfxd |
| 32 | optigui-2.3.0-beta.10+26.3.jar | OptiGUI [optigui] | 2.3.0-beta.10+26.3 | client | >=26.3 | >=0.15.0 | 1 | 6 | JuksLGBQ |
| 33 | placeholder-api-3.1.0-beta.1+26.2.jar | Placeholder API [placeholder-api] | 3.1.0-beta.1+26.2 | * | >=26.2- | >=0.18.4 | 0 | 0 | eXts2L7r |
| 34 | reeses-sodium-options-fabric-2.2.5+mc26.3.jar | Reese's Sodium Options [reeses-sodium-options] | 2.2.5+mc26.3 | client | ~26.3 |  | 1 | 1 | Bh37bMuy |
| 35 | renice-shot-1.2.1+mc26.3.jar | Renice Shot [renice-shot] | 1.2.1+mc26.3 | client | 26.3 | >=0.19.5 | 1 | 1 | ZDCwiIc3 |
| 36 | rrls-5.2.8+mc.26.3.jar | Remove Reloading Screen [rrls] | 5.2.8+mc.26.3 | client | >=26.3 | >=0.19.5 | 1 | 0 | ZP7xHXtw |
| 37 | skin_overrides-2.7.1+26.3.jar | skin overrides [skin_overrides] | 2.7.1+26.3 |  | >=26.3- | >=0.15.11 | 1 | 1 | - |
| 38 | skyboxify-3.4+26.3-fabric.jar | Skyboxify [skyboxify] | 3.4 | client | 26.3 | >=0.18.4 | 1 | 3 | DWuwk8aA |
| 39 | sodium-extra-fabric-0.9.4+mc26.3.jar | Sodium Extra [sodium-extra] | 0.9.4+mc26.3 | client | 26.3 | >=0.19.5 | 1 | 1 | PtjYWJkn |
| 40 | sodium-fabric-0.9.2+mc26.3.jar | Sodium [sodium] | 0.9.2+mc26.3 | client | 26.3.x | >=0.16.0 | 3 | 3 | AANobbMI |
| 41 | sodium-shadowy-path-blocks-fabric-8.0.0.jar | Sodium Shadowy Path Blocks [sspb] | 8.0.0 | client | >=26.3 | >=0.16.0 | 1 | 1 | EIa1eiMm |
| 42 | yet_another_config_lib_v3-3.9.7+26.3-fabric.jar | YetAnotherConfigLib [yet_another_config_lib_v3] | 3.9.7+26.3-fabric | * | ~26.3 | >=0.18.0 | 2 | 1 | 1eAoo2KR |
| 43 | zoomify-2.16.3+26.3.jar | Zoomify [zoomify] | 2.16.3+26.3 | client | ~26.3 | >=0.18.4 | 1 | 2 | w7ThoJFB |

**Metadata gap status: none.** All 43 files — including the disabled one — contain
a readable `fabric.mod.json`. Fields that are legitimately absent in a given
manifest (for example no `environment` key, or no `depends.minecraft`) are shown
as blank rather than guessed.

### Inventory integrity observations

* **Distant Horizons is present but disabled.** The file is named
  `DistantHorizons-3.3.4-26.3-fabric-neoforge.no` (not `.jar`), so Fabric Loader
  will not scan it. It does **not** appear in the `Loading 137 mods:` tree, and it
  has no entry in `modrinth.index.json`. Its metadata was still read from the
  archive. A `config/DistantHorizons.toml` (37,984 bytes) remains on disk.
* **`skin_overrides-2.7.1+26.3.jar`** is loaded (`skin_overrides 2.7.1+26.3` in
  the log) but has **no entry in `modrinth.index.json`**; a root-level
  `skin_overrides/` directory with `library.json` also exists, so this appears to
  be launcher/locally supplied rather than pack-indexed.
* **Indexed but not installed** (present in `modrinth.index.json` paths, absent
  from `mods/`): `e4mc-fabric-6.2.2-modern.jar`, `fastquit-3.1.5+mc26.2.jar`,
  `language-reload-1.7.8+26.3.jar`, `modernfix-5.27.20-build.2.jar`,
  `puzzle-fabric-2.3.1+26.3.jar`. Corresponding orphan configs remain in
  `config/` (`fastquit.toml`, `modernfix-mixins.properties`, etc.).
* The index also lists `resourcepacks/Chat Reporting Helper.zip` and
  `resourcepacks/SodiumTranslations.zip`; a third pack,
  `resourcepacks/Mod Menu Helper.zip`, is installed but not indexed.

---

## 3. Nested Fabric API modules

`fabric-api-0.161.0+26.3.jar` declares 44 nested jars in its `jars` array. All 44
nested archives were opened and their own `fabric.mod.json` read (no metadata gaps).
These IDs appear in the log's loaded-mod tree under `fabric-api`:

`fabric-advancement-api-v1 1.0.0+38c7a2d55d`, `fabric-api-base 2.0.6+fcdff87f5d`,
`fabric-api-lookup-api-v1 2.0.24+3434d6d95d`, `fabric-biome-api-v1 20.0.9+74ed1ea55d`,
`fabric-block-api-v1 3.1.0+0ae6f9115d`, `fabric-block-getter-api-v2 2.0.9+3434d6d95d`,
`fabric-command-api-v2 3.1.2+fcdff87f5d`, `fabric-content-registries-v0 15.0.4+74ed1ea55d`,
`fabric-convention-tags-v2 4.10.3+6b5b47fd5d`, `fabric-crash-report-info-v1 1.0.7+fcdff87f5d`,
`fabric-creative-tab-api-v1 5.0.21+fcdff87f5d`, `fabric-data-attachment-api-v1 2.2.30+3434d6d95d`,
`fabric-data-generation-api-v1 27.2.4+427eab975d`, `fabric-debug-api-v1 1.0.4+3434d6d95d`,
`fabric-dimensions-v1 5.1.19+47f74c985d`, `fabric-entity-events-v1 6.0.4+3434d6d95d`,
`fabric-events-interaction-v0 5.3.6+3434d6d95d`, `fabric-game-rule-api-v1 4.0.10+fcdff87f5d`,
`fabric-item-api-v1 14.7.0+cf6bc2db5d`, `fabric-key-mapping-api-v1 2.0.8+3434d6d95d` (client),
`fabric-lifecycle-events-v1 4.1.9+ffef5f675d`, `fabric-loot-api-v3 4.0.8+4068fd645d`,
`fabric-menu-api-v1 2.0.27+ed66f0a35d`, `fabric-message-api-v1 7.0.10+3434d6d95d`,
`fabric-model-loading-api-v1 8.0.35+fcdff87f5d` (client), `fabric-networking-api-v1 6.3.8+fcdff87f5d`,
`fabric-object-builder-api-v1 24.1.9+3434d6d95d`, `fabric-particles-v1 5.0.24+3434d6d95d`,
`fabric-permission-api-v1 1.0.8+fcdff87f5d`, `fabric-recipe-api-v1 10.0.8+fcdff87f5d`,
`fabric-registry-sync-v0 8.0.1+fcdff87f5d`, `fabric-renderer-api-v1 17.0.15+79385d0b5d` (client),
`fabric-renderer-indigo 9.1.23+b9d63e335d` (client), `fabric-rendering-fluids-v1 6.0.6+3434d6d95d`,
`fabric-rendering-v1 27.0.14+901a437c5d` (client), `fabric-resource-conditions-api-v1 6.1.5+3434d6d95d`,
`fabric-resource-loader-v0 3.3.26+4fc5413f5d`, `fabric-resource-loader-v1 3.0.4+fcdff87f5d`,
`fabric-screen-api-v1 5.2.4+48607d035d` (client), `fabric-serialization-api-v1 2.0.7+74ed1ea55d`,
`fabric-sound-api-v1 2.0.7+3434d6d95d` (client), `fabric-tag-api-v1 2.1.10+fcdff87f5d`,
`fabric-transfer-api-v1 8.0.25+fcdff87f5d`, `fabric-transitive-access-wideners-v1 8.1.16+52268a0e5d`.

In addition, `.fabric/processedMods/` contains 126 extracted library/companion
jars (Kotlin stdlib/coroutines/serialization, NightConfig, GLSL Transformer,
ANTLR, MixinExtras 0.5.5, mixinsquared, conditional-mixin, yumi commons,
TwelveMonkeys image I/O, etc.). They are listed in full in `mod_inventory.json`
under `directories.processedMods`. The log's 137-mod tree shows these as child
entries of their parent mods.

---

## 4. Directories and options

* **`config/`** — 47 entries (42 files and 5 subdirectories): `cape-provider/`, `controlify/`,
  `crash_assistant/`, `modpack_defaults/`, `NoChatReports/`. Notable files include
  `sodium-options.json`, `sodium-extra-options.json`, `lithium.properties`,
  `iris.properties`, `fabric_loader_dependencies.json`, `yacl.json5`,
  `skyboxify.json`, `moreculling.toml`, `entityculling.json`, `dynamic_fps.json`,
  `immediatelyfast.json`, `zoomify.json`, `rrls.toml`, `ixeris.toml`, plus the
  orphan `DistantHorizons.toml`, `fastquit.toml` and `modernfix-mixins.properties`.
* **`defaultconfigs/`** — empty.
* **`resourcepacks/`** — `Chat Reporting Helper.zip` (74,278 B), `Mod Menu Helper.zip` (89,790 B), `SodiumTranslations.zip` (286,513 B).
* **`shaderpacks/`** — `ComplementaryReimagined_r5.4.zip` (452,405 B), `Pastel-Shaders-Universal-v1.200.zip` (1,023,746 B), directory `ComplementaryReimagined_r5.4 + EuphoriaPatches_1.5.2` and a matching `.txt`.
* **`saves/`** — `New World`, `New World (1)`.
* **`options.txt`** — exists (6,348 B). Key graphics settings: `renderDistance:8`,
  `simulationDistance:8`, `maxFps:120`, `enableVsync:false`, `fullscreen:false`,
  `guiScale:3`, `gamma:1.0`, `fov:0.475`, `ao:true`, `biomeBlendRadius:1`,
  `particles:1`, `mipmapLevels:2`, `entityDistanceScaling:0.75`, `lang:en_us`.
  The log shows Iris active (`[Indigo] Different rendering plugin detected; not
  applying Indigo`) and a resource-manager reload; it does not explicitly log
  which shader pack, if any, was applied at runtime.

---

## 5. Dependency and integration map (from the manifests)

Selected declared relationships, useful when reasoning about a gameplay/chaos mod:

* **Fabric API** is a hard dependency of `bettergrass`, `continuity`, `entityculling`,
  `nochatreports`, `renice-shot`, `skin_overrides`, and (via submodules) `debugify`,
  `lithium`, `modmenu`, `optigui`, `lambdynlights`, `skyboxify`, `moreculling`,
  `forgeconfigapiport`, `dynamic_fps`, `distanthorizons`.
* **Sodium 0.9.2** is required by `betterblockentities` (>=0.9.2-beta.2), `iris`
  (0.9.x), `reeses-sodium-options` (=0.9.2+mc26.3), `sodium-extra` (>=0.9.2+mc26.3)
  and `sspb` (>=0.9.2). Sodium declares a large `breaks` list including old
  Iris, old Sodium Extra/Reese's Options, `embeddium`, `optifabric`, etc. — the
  installed versions satisfy those floors.
* **YetAnotherConfigLib** is required by `controlify`, `skyboxify` and `zoomify`;
  `cloth-config` is required by `moreculling`; `fabric-language-kotlin` by
  `optigui` and `zoomify`; `entity_texture_features` by `entity_model_features`.
* `rrls` declares `conflicts: {"dynamicfps": "*"}`, but the installed Dynamic FPS
  mod id is **`dynamic_fps`**, so the declared conflict string does not match the
  installed mod id. Both are loaded without a loader warning in the captured log.
* `cape-provider` conflicts with `bettercapes`, `minecraftcapes`, `cicada`,
  `capemod` and breaks `capes`; `skin overrides` also handles capes/skins.
* Irris declares a `breaks` entry for `distanthorizons <=3.2.0`; installed DH is
  3.3.4 but disabled. Iris also ships `mixins.iris.compat.dh.json`.
* No mod in this pack declares a dependency on, or conflict with, a chaos-style
  gameplay mod (none is installed).

---

## 6. Potential interactions relevant to a chaos-style gameplay mod

**All of the following are hypotheses based only on the metadata and log lines
inspected. Compatibility is UNTESTED — no chaos mod was installed, injected or
executed for this research.**

Candidate overlap areas, with the concrete evidence that motivates each:

1. **Client tick / world-event hooks.** `fabric-lifecycle-events-v1 4.1.9`,
   `fabric-entity-events-v1 6.0.4` and `fabric-events-interaction-v0 5.3.6` are
   loaded submodules of Fabric API. A chaos mod scheduling randomized events on
   tick/server lifecycle would use the same hooks as `dynamic_fps` (client tick),
   `lambdynlights`, `rrls` and `controlify` (all declare `client`/`main`/`server`
   entrypoints). Priority/order of these callbacks is untested.
2. **Rendering mixins (highest overlap density).** 44 mixin configs are declared
   across the active top-level mods; the heaviest are Iris (7), FerriteCore (5),
   Controlify (4), Sodium (3), and ImmediatelyFast / Lithium / More Culling /
   YACL / EntityCulling / EMF / ETF / Skyboxify (1–2 each). A chaos mod that
   changes lighting, sky, entities or camera would target classes also patched by
   Iris, Sodium, ImmediatelyFast, EntityCulling, More Culling, LambDynamicLights
   and Skyboxify. `mixinsquared 0.2.0`, `conditional-mixin 0.6.3` and
   `com_moulberry_mixinconstraints 1.1.0` are present and active — relevant if a
   new mod also uses MixinExtras/mixin constraint tooling.
3. **Direct evidence of an existing mixin conflict being managed:** the log says
   `Force-disabling mixin 'features.render.world.sky.LevelRendererMixin' as rule
   'mixin.features.render.world.sky' (added by mods [iris]) disables it and children`.
   Sky/world-render mixins from an added mod could be similarly suppressed.
4. **Local-variable injection sensitivity:** the log warns that `sspb` shifts a
   local variable in Sodium's `SmoothLightPipelineMixin` beyond the allowed
   `maxShiftBy`. Chaos events that use `@ModifyVariable`/`@Inject` at HEAD in
   Sodium/ImmediatelyFast rendering paths are plausible conflict points.
5. **Entity/model/texture state:** `entity_model_features` and
   `entity_texture_features` modify ETF render state at runtime (log shows
   `[ETF]: Modifying ETF Render State constructor because: for EMF`), and
   `entityculling` hides entities via async path tracing. Chaos events that spawn,
   mutate or hide entities could interact with culling and model/texture state.
6. **Memory/block-state internals:** FerriteCore (5 mixins incl. blockstate cache,
   fastmap, data components) and Lithium (game mechanics mixins) optimize core
   state; chaos events that rapidly change block states could expose stale-cache
   issues. Untested.
7. **Network/chat:** `nochatreports` rewrites chat signing; a chaos mod sending
   custom messages or using `fabric-networking-api-v1` would share that pipe.
   Relevant only if the chaos events touch chat or networking.
8. **Kotlin runtime:** two installed mods (`optigui`, `zoomify`) require
   `fabric-language-kotlin 1.14.1+kotlin.2.4.20`. A chaos mod written in Kotlin
   must target this exact runtime to avoid a second Kotlin stdlib. Untested.

The pack is a **client-side performance/QoL pack** (Fabulously Optimized): almost
all mods declare `environment: client` or `*`, and there are no content mods in
this instance. A server-side chaos mod would need its own compatibility story;
this inventory provides no evidence for or against it.

---

## 7. Log findings (exact lines)

Source: `logs/2026-10-07-3.log.gz`, decompressed in memory, 561 lines. The
following are every line containing a `/WARN]` or `/ERROR]` marker, verbatim
(timestamp/thread/level preserved). Additional context lines (stack traces)
exist in the log for several entries; the exception type/message is noted where
the header line alone is ambiguous.

```
[13:18:12] [ForkJoinPool-1-worker-10/WARN]: Mod dev_isxander_sdl_sdl-api uses the version release-3.4.14-7 which isn't compatible with Loader's extended semantic version format (Could not parse version number component 'release'!), SemVer is recommended for reliably evaluating dependencies and prioritizing newer version
[13:18:12] [ForkJoinPool-1-worker-3/WARN]: Mod dev_isxander_sdl_sdl-backend-ffm uses the version release-3.4.14-7 which isn't compatible with Loader's extended semantic version format (Could not parse version number component 'release'!), SemVer is recommended for reliably evaluating dependencies and prioritizing newer version
[13:18:12] [main/WARN]: Warnings were found!
[13:18:24] [main/WARN]: Reference map 'entityculling.refmap.mixins.json' for entityculling.mixins.json could not be read. If this is a development environment you can ignore this message
[13:18:25] [main/WARN]: Reference map 'iris.refmap.json' for mixins.iris.json could not be read. If this is a development environment you can ignore this message
[13:18:25] [main/WARN]: Reference map 'iris-fabric.refmap.json' for mixins.iris.fabric.json could not be read. If this is a development environment you can ignore this message
[13:18:25] [main/WARN]: Reference map 'iris.refmap.json' for mixins.iris.vertexformat.json could not be read. If this is a development environment you can ignore this message
[13:18:25] [main/WARN]: Reference map 'iris.refmap.json' for mixins.iris.bettermipmaps.json could not be read. If this is a development environment you can ignore this message
[13:18:25] [main/WARN]: Reference map 'iris.refmap.json' for mixins.iris.compat.sodium.json could not be read. If this is a development environment you can ignore this message
[13:18:25] [main/WARN]: Reference map 'iris.refmap.json' for mixins.iris.fixes.maxfpscrash.json could not be read. If this is a development environment you can ignore this message
[13:18:25] [main/WARN]: Reference map 'ixeris.mixins.refmap.json' for ixeris.mixins.json could not be read. If this is a development environment you can ignore this message
[13:18:26] [main/WARN]: Reference map 'mixintrace-refmap.json' for mixintrace.mixins.json could not be read. If this is a development environment you can ignore this message
[13:18:26] [main/WARN]: Reference map 'reeses-sodium-options.refmap.json' for reeses-sodium-options.mixins.json could not be read. If this is a development environment you can ignore this message
[13:18:26] [main/WARN]: Reference map 'yet_another_config_lib_v3.refmap.json' for yacl.mixins.json could not be read. If this is a development environment you can ignore this message
[13:18:26] [main/WARN]: Reference map 'yet_another_config_lib_v3.refmap.json' for yacl-fabric.mixins.json could not be read. If this is a development environment you can ignore this message
[13:18:33] [main/WARN]: Error loading class: dev/zelo/renderscale/RenderScale (java.lang.ClassNotFoundException: dev/zelo/renderscale/RenderScale)
[13:18:33] [main/WARN]: Force-disabling mixin 'features.render.world.sky.LevelRendererMixin' as rule 'mixin.features.render.world.sky' (added by mods [iris]) disables it and children
[13:19:08] [Download-1/WARN]: Couldn't look up profile properties for 8746a43c-b2c5-3060-91ba-ccb84578f105
[13:19:15] [Render thread/WARN]: Detected unexpected shutdown during last game startup: resetting fullscreen mode
[13:19:15] [Render thread/WARN]: Detected unexpected shutdown during last game startup: resetting preferred graphics API to Default
[13:19:17] [Render thread/WARN]: Intel UHD Graphics or Intel Xe Graphics detected. Force disabling redundant framebuffer switching optimization.
[13:19:18] [Download-1/ERROR]: Failed to fetch Realms feature flags
[13:19:22] [Download-1/ERROR]: Couldn't connect to realms
[13:19:23] [Render thread/WARN]: [SDLNativesLoader] SDL3 NATIVE LIBRARY VERSION MISMATCH! Java bindings are targeting a different version of SDL3 than the loaded native library. This may cause issues.
[13:19:23] [Render thread/ERROR]: [SteamDeckUtil] Skipping Steam Deck checks as steamOS has temporarily broken the enhanced driver.
[13:19:35] [Render thread/WARN]: @ModifyVariable(@At("HEAD")) Shift.BY=1 on sspb.mixins.json:sodium.SmoothLightPipelineMixin from mod sspb::localvar$dmf000$sspb$modifyApplyInsetPartialFaceVertexN2d exceeds the maximum allowed value: 0. Increase the value of maxShiftBy to suppress this warning.
[13:19:36] [Worker-Main-8/INFO]: [STDOUT]: [SKlauncher/ERROR] Failed to fetch data for 8746a43c-b2c5-3060-91ba-ccb84578f105: java.net.UnknownHostException: sessionserver.mojang.com
[13:19:36] [Render thread/WARN]: Requested post effect does not exist: minecraft:end_of_frame
[13:19:36] [Cape-0/WARN]: Failed to process texture[url='https://api.minecraftcapes.net/profile/8746a43cb2c5306091baccb84578f105',profileId='8746a43c-b2c5-3060-91ba-ccb84578f105']
[13:19:36] [Cape-0/WARN]: Failed to process texture[url='https://api.cloaks.gg/users/8746a43c-b2c5-3060-91ba-ccb84578f105/cape',profileId='8746a43c-b2c5-3060-91ba-ccb84578f105']
[13:19:36] [Cape-0/WARN]: Failed to process texture[url='http://s.optifine.net/capes/wireshreck.png',profileId='8746a43c-b2c5-3060-91ba-ccb84578f105']
[13:19:39] [Server thread/WARN]: Can't keep up! Is the server overloaded? Running 2033ms or 40 ticks behind
```

The loader warning block immediately after `Warnings were found!` is a separate
multi-line message; exact text:

```
 - 'Minecraft' (minecraft) 26.3 recommends any version after 15.0.0-alpha.5 of Fabulously Optimized, which is missing!
	 - You should install any version after 15.0.0-alpha.5 of Fabulously Optimized for the optimal experience.
```

This is explained by `config/fabric_loader_dependencies.json`, which injects
`+recommends` on `minecraft` for `Fabulously Optimized >15.0.0-alpha.5`; it is not
a missing jar. Other diagnoses visible in the log: most `ERROR` lines are
**network-related** (`sessionserver.mojang.com`, `pc.realms.minecraft.net`,
`api.minecraftcapes.net`, `api.cloaks.gg`, `s.optifine.net` —
`UnknownHostException` / `UnresolvedAddressException`; the session ran offline).
The `[Worker-Main-8/INFO]: [STDOUT]: [SKlauncher/ERROR] ...` line originates from
an injected launcher component, not from a mod in `mods/`. The SDL3 version
mismatch and Intel framebuffer note are Controlify/Ixeris runtime messages. The
`Can't keep up!` line is a performance observation during world generation.
No crash or fatal mod-loading error occurs in this log; the game reaches the
main menu, starts a world and shuts down normally.

Counts across all nine `logs/*.log.gz` files (header lines only):

| Log | WARN | ERROR |
|---|---:|---:|
| 2026-10-05-1.log.gz | 26 | 3 |
| 2026-10-05-2.log.gz | 19 | 2 |
| 2026-10-06-1.log.gz | 17 | 0 |
| 2026-10-06-2.log.gz | 29 | 6 |
| 2026-10-06-3.log.gz | 25 | 3 |
| 2026-10-06-4.log.gz | 32 | 6 |
| 2026-10-07-1.log.gz | 34 | 5 |
| 2026-10-07-2.log.gz | 20 | 2 |
| 2026-10-07-3.log.gz | 28 | 4 |

---

## 7b. Separate environment (not analysed in depth)

A second, unrelated modpack instance exists at
`C:\Users\User\AppData\Roaming\.minecraft\modpacks\376db120-5dff-31aa-980e-2b7b54539849`.
It is a **Minecraft 1.21.1 content modpack** (309 `.jar` files in `mods/`, with
`modrinth.index.json`, `modlist.html`, `datapacks/`, `patchouli_books/`,
`fancymenu_data/`, `xaero/` etc.). Examples seen in its `mods/` folder include Aether,
Biomes O' Plenty, Chipped, Balm, Architectury, Cardinal Components, Accessories,
and many others. It is a different Minecraft version and dependency graph; it was
**not** inventoried here and must not be treated as compatible with the 26.3
Fabulously Optimized instance.

---

## 8. Compatibility statement

**UNTESTED.** This document is an inventory and a risk-analysis based on
manifests, index metadata and one captured client log. No new mod was added, no
launch was performed with a chaos mod present, and no runtime compatibility test
was run. The only runtime evidence is the existing 2026-10-07-3 session, which
loaded cleanly apart from the warnings/errors listed above. Any statement that a
chaos-style gameplay mod will or will not work with this pack would be speculation
and is explicitly not made here. To establish compatibility, a controlled test
install in a copy of this instance would be required.
