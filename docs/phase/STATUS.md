# Phase execution status

Last updated: 2026-12-26

| Phase | Status | Notes |
|---|---|---|
| 00 — Foundation | Implemented; validation pending | ForgeGradle 3.x / Gradle 5.6.4 / Java 8 foundation and CI workflow are in place. |
| 01 — Core | In progress | Versioned player Capability, shared world state, stamina/mana, XP/levels/skill points and client snapshots implemented. Validation deferred. |
| 02 — World | Code package implemented; validation pending | Seven regional biomes, world preset, 21 registered native blocks, dedicated texture/model/localization assets, deterministic surface strata, geology, cave formations, vegetation, ground cover, fallen timber, chunk-safe structures and loot. |
| 03 — Environment | Code package implemented; validation pending | Persistent regional weather across the seven Overworld regions and three custom realms, client sync, fog/ash/snowstorm, realm-specific corruption exposure, thermal exposure, reversible effects, warnings and cleansing tonic. |
| 04 — Combat & Progression | In progress | Stamina-gated weapons, recovery, guard, parry, dodge and attribute effects; consolidated validation and balance remain. |
| 05 — Creatures & Bosses | In progress | Scavenger, Ashling and Marsh Vermin with regional spawns and telegraphed AI; the rare Trial Ground now spawns the persistent Trial Warden boss with a synchronized boss bar, warned shockwave and 50%-health enrage phase. Temporary zombie renderers remain. |
| 06 — Items, Crafting & Magic | In progress | Core consumables, ward charm, regional ore materials, Dark Alloy, Darkforge Blade, complete four-piece Dark Alloy armor set and the first Dark Forge workstation. The Dark Forge repairs DarkBlades weapons and Dark Alloy armor for one Dark Alloy (up to 25% durability restored); broader upgrades and heat-based forging remain. |
| 07 — NPCs, Factions & Story | Expanded foundation implemented; validation pending | Persistent NPC roles, Steve model, barter, five factions, five persistent profession quests (including two multi-stage faction chains), five reputation tiers, reputation-gated trade pricing, daily anti-farming faction offerings, two faction rivalries with derived diplomatic pressure, reputation-aware dialogue, native client narrator integration, synchronized Chronicle journal, persistent settlement atlas with vanilla-village indexing/zoom/pan, and saved day/night routines for generated residents. Faction-vs-faction relations, schedules and full dialogue graphs remain. |
| 08 — Presentation | In progress | HUD, Chronicle quest/faction journal, character attribute screen; art, animation and audio remain. |
| 09 — World Expansion | In progress; Tall World paused | Three custom realms (IDs 71–73), functional gateway blocks and survival recipes, safe return-capable teleporter, realm biomes, chunk-local landmarks/deposits, initial Ashling/Scavenger ecology, realm-specific weather and corruption exposure. **Tall World Engine development is paused by user direction**; CubicChunks remains removed as a runtime dependency. Continue realm content and ordinary-height gameplay without expanding Tall World. |
| 10 — Optimization & Release | Not started | — |
| 11 — Standalone Game Identity & Vanilla Decoupling | In progress | Minecraft remains the technical runtime; standard inventory GUI/hotbar retained. Own creative catalogue, disabled vanilla map-feature structures, authored NPC food/material progression, core equipment recipes and chest loot are in place. Terrain palette, original art/audio and broader content audit remain. |

Implementation is batched by phase. Consolidated validation follows completion of planned phase coding.
- Regional ore materials now have a crafting sink: Dark Alloy, Darkforge Blade and the four-piece Dark Alloy armor set. The Dark Forge provides the standard 3×3 crafting interface and a dedicated Dark Alloy repair action; heat-based forging and broader upgrade operations remain future work.
- Phase 07 now contains three server-authoritative repeat-proof quests: Last Rations (8 Scavenger Meat for 4 Field Rations), Tempered Edge (6 Ashen Ore Chunks for 2 Dark Alloy), and Ashen Remnants (3 Ashen Cores for a Ward Charm). Each grants +8 standing with its associated faction.
- Quest state is persisted in PlayerData and the complete three-quest snapshot is synchronized to the Chronicle journal.
- Phase 07 diplomacy now maps reputation to five standing tiers. Hostile standing blocks profession trades and quest interactions; unfriendly standing raises barter costs; friendly/allied standing lowers costs.
- Phase 08 attribute allocation and server-side validation are implemented; runtime validation pending.
- Strength, Agility and Vitality have bounded gameplay effects; Intellect and Willpower affect mana and corruption exposure.
- Generated hamlets can contain one persistent profession NPC.
- Added the persistent Settlement Atlas: generated hamlets and vanilla villages known to `VillageCollection` receive stable region-aware names; server-side proximity discovery charts nearby known settlements, saved discovery survives reloads, and the M-key atlas displays discovered markers and coordinates. Unsupported third-party village systems still need explicit adapters; live runtime validation remains outstanding.
- Ancient Seal is available as rare chest loot; Oathbreaker is craftable only after finding a seal.
- Trial Grounds are generated from a dedicated deterministic placement slot; the chest has its own balanced loot table. No boss encounter is claimed yet.
- Phase 07 profession offerings are implemented: Field Ration to the Survivor (+2), Dark Alloy to the Blacksmith (+3), Cleansing Tonic to the Ash Keeper (+2); each faction accepts one offering per player per in-game day, persisted in PlayerData data version 6.
- Phase 07 now includes Void Acolyte and Ancient Sentinel professions. Their two-stage quests use Gloom Shards/Ashen Cores and Frost Crystals/Dark Alloy respectively; rewards are Cleansing Tonics and an Ancient Seal, with +12 faction reputation.
- Quest state supports 0..3 while preserving state 2 as completion for the original three one-stage quests. The two new chain states are synchronized and displayed separately in the Chronicle.
- Phase 07 diplomacy now applies rival pressure to effective NPC standing without mutating saved reputation: Order of Ash/Cult of the Void and Cult of the Void/Ancient Guardians are rivals. Friendly/Allied rivals reduce standing; hostile rivals provide limited relief.

### Phase 09 — native Tall World engine selected
- Removed `required-after:cubicchunks` from Forge metadata and removed CubicChunks from `mcmod.info` dependencies.
- README and the retired integration guide now direct development to the native Tall World engine; do not install/configure CubicChunks for DarkBlades.
- The native engine remains experimental: its logical 24-section storage is parallel to vanilla Chunk storage and does not yet provide complete vanilla gameplay/rendering above Y=255.
- Existing CubicChunks saves are not automatically migrated; preserve backups and do not assume compatibility.
- Runtime validation of the native engine remains outstanding.


### Phase 10 — native Tall World Engine foundation (2026-12-26)
- Added the canonical vertical coordinate contract: Y=0..383, exclusive upper bound 384, 24 sections of 16 blocks.
- Added checked Y-to-section/local-Y conversions and a dimension policy limited to DarkBlades IDs 71–73.
- Added architecture documents for engine integration, storage, network protocol, client rendering and lighting, plus the Phase 10 implementation checklist.
- Repository inspection confirmed that the three realm providers still inherit WorldProviderSurface and the realm generator remains a legacy IWorldGenerator surface/population pass. The current implementation does not generate a complete 3D terrain volume.
- CubicChunks was removed from Forge metadata and mcmod.info by user decision; native Tall World is the sole development target, but remains incomplete.
- The new coordinate/registry classes are a foundation only. No replacement chunk storage, persistence codec, custom lighting, tall chunk network protocol, renderer transformation or runtime height support is claimed.
- No build or runtime checks have been run for this package. Consolidated validation remains deferred until the first substantial storage/lifecycle implementation package is complete.


### Phase 10.3 — first logical section-storage package (2026-12-26)
- Added `TallChunkStorage`: a dimension-validated, 24-slot logical storage adapter backed by vanilla `ExtendedBlockStorage`.
- Implemented lazy section allocation on first non-air write, block-state reads/writes, empty-section release, section access and defensive section-array copying.
- The adapter enforces chunk-local X/Z in 0..15 and world Y in 0..383. It is intentionally not wired into vanilla `Chunk` yet.
- Documented remaining lifecycle responsibilities: height map, TileEntity, dirty-state, entity persistence, light propagation and native save/load.
- No build or runtime tests have been run; validation remains consolidated for the first complete storage/lifecycle package.


### Phase 10.3 — logical chunk payload and section codec (2026-12-26)
- Added `TallHeightMap`: a 16×16 map of exclusive top-Y values with strict versioned NBT validation.
- Added `TallChunkData`: dimension-bound logical chunk data, block/light access facade, dirty tracking and height-map maintenance.
- Added `TallChunkSectionCodec`: registry-name/property block-state palette, 4096 block indices, fixed-size block-light/skylight nibble arrays, per-section CRC32 and strict bounds checks.
- Added transactional chunk-payload decoding: all sections are decoded into temporary storage; duplicate/out-of-range sections, missing block registry entries, invalid arrays, palette references, checksums and inconsistent height maps are rejected before live storage is replaced.
- Added checked chunk-local/world X/Z conversion through `TallChunkPos`, validated section restoration, and section occupancy-mask generation.
- The payload is still not attached to vanilla `Chunk` or AnvilChunkLoader. No playable 384-block world, world-level block access, TileEntity lifecycle, cross-chunk lighting, custom packet transport or client rendering is claimed.
- No build or runtime tests have been run. The whole Phase 10 storage/lifecycle package still requires consolidated compilation, round-trip, corruption, dedicated-server and client/server validation.


### Phase 10.3 — first Forge compilation pass (2026-12-26)
- Ran the repository GitHub Actions Gradle 5.6.4 / Java 8 build.
- The build reached `compileJava` and reported 16 errors in existing item, block and legacy world-generation sources outside `com.darkworld.world.tall`.
- No compiler diagnostics referenced the new `world.tall` classes in this pass. This is useful initial evidence, but it is not a successful build or a substitute for dedicated tests.
- The build remains red; the remaining repository-wide compatibility errors must be resolved before claiming a successful mod build. The tall-world implementation remains detached from vanilla Chunk and is not playable yet.



### Phase 10 — native tall-world implementation package (2026-12-26)
- Attached `TallChunkData` to Forge `Chunk` instances in dimensions 71–73 using `AttachCapabilitiesEvent<Chunk>`.
- Registered the capability in mod pre-initialization and connected mutation dirty notifications to the owning chunk.
- Integrated the versioned 24-section payload into Forge chunk capability serialization, so the parallel tall data follows the owning chunk's save/load lifecycle.
- Added `TallWorldAccess` for explicit high-Y reads/writes. TileEntity blocks are rejected until their own lifecycle/storage bridge is implemented.
- Added `TallBlockAccess`, a read-only `IBlockAccess` adapter for future custom rendering.
- Added `TallTerrainGenerator`: deterministic 3D realm base terrain across Y=0..383, dimension-specific materials, noise-carved cave pockets, seven deterministic ore veins per chunk, Abyss monoliths/Ashen bastions/Forgotten courts, height-map generation and direct skylight initialization above terrain.
- Registered the tall terrain pass before existing realm decoration passes. Legacy generators have not yet been ported from vanilla world access.
- Added full tall-chunk snapshot synchronization on `ChunkWatchEvent.Watch` and server-authoritative block-state delta packets for changes made through `TallWorldAccess`.
- Added client-thread handlers for snapshot and block-delta application.
- Added `docs/architecture/TALL-WORLD-GENERATION.md` and updated storage/network/rendering/engine/phase documentation.
- No GitHub Actions, build, or tests were run in this coding stage, as requested. Debugging and consolidated validation are deferred.
- This is still a parallel capability-backed storage layer: vanilla Chunk's own 16-section array, `World.getBlockState`, entity collision integration, vanilla light integration, TileEntity lifecycle and visible rendering are not yet tall-aware. CubicChunks is not a dependency.


### Phase 10.6 — first logical light propagation package (2026-12-26)
- Added a 384-high logical skylight/block-light rebuild engine over all 24 capability-backed sections.
- Direct skylight follows per-column block opacity; block light begins at block emission; both channels use separate breadth-first propagation queues.
- The scheduler processes one loaded chunk per world tick and queues adjacent loaded chunks after chunk load, terrain generation, snapshot receipt and high-Y block changes.
- The pass imports light from loaded horizontal neighbors without force-loading them.
- Fine-grained incremental darkening/reseeding, per-tick node budgeting, guaranteed cross-chunk convergence, vanilla World/Chunk light-query integration and renderer integration remain outstanding.
- No build, tests or GitHub Actions were run in this coding stage. Validation remains deferred.


### Phase 10.6 — budgeted tall-world lighting (2026-12-26)
- Converted tall lighting into resumable jobs with a strict 4096-operation per-world-tick budget.
- Added staged clearing, direct skylight, emission seeding, horizontal neighbor import and separate sky/block flood queues.
- Opaque cells block indirect light propagation.
- Changed horizontal light borders enqueue only affected neighbors, allowing iterative convergence across loaded chunks.
- Active jobs are cancelled on chunk unload; scheduler state is cleaned up on world unload.
- Still not incremental removal/reseed: a rebuild temporarily clears old light. Vanilla light queries and rendering are not integrated. No runtime tests/build/Actions were run.


### Phase 10.6 — tall-aware light query API (2026-12-26)
- Added TallWorldAccess.getLightFor and getCombinedLight, plus TallBlockAccess.getLightFor for custom tall-aware systems.
- These methods expose logical 384-high light values but do not redirect vanilla World or stock renderer queries.


### Forge 1.12.2 compile correction pass (2026-12-26)
- Corrected Chunk coordinate access to the World#getChunk(x,z) API used by this mapping set.
- Corrected ChunkEvent.Load and ChunkWatchEvent.Watch handling to use their ChunkPos payloads.
- Adapted TallChunkData's void writeToNBT contract at capability and network serialization boundaries.
- Corrected EnumAction package and legacy translation-key calls to the 1.12 mapping names.
- Validation run requested after these changes; no result is assumed until CI reports it.


### Phase 10 — Tall World follow-up correction (2026-12-26)
- Corrected tall IBlockAccess behavior: TileEntity lookup and strong-power queries no longer silently fail above Y=255; combined-light input is clamped.
- Corrected top-boundary neighbor-brightness handling so Y=384 behaves as open sky only in skylight dimensions.
- Updated Tall World storage/rendering documentation to distinguish implemented Mixin facade hooks from still-unverified vanilla runtime behavior.
- GitHub Actions runs 602–604 passed `gradle --no-daemon clean build` after the source changes, including the unit-test task. Live client/server and actual Mixin injection behavior remain unverified.


### Phase 10 — client prediction synchronization (2026-12-26)
- Client-side predicted tall block writes no longer consume authoritative chunk revisions or dirty persistent chunk data.
- Server deltas can confirm an already-predicted state while advancing the revision stream; TileEntity NBT is applied independently of whether the block state changed.
- Added revision/prediction regression tests. Validation is deferred until the current coding batch is complete.


- Tall chunk snapshot reception now rejects out-of-range chunk coordinates and never force-loads a client chunk to apply a delayed packet.


- Expanded the 24-slot entity section list for both Chunk constructor overloads, including ChunkPrimer-backed chunk generation/loading. Live entity tracking remains unverified.


## Tall section-array bridge — 2026-12-26

A proposed global interception of `Chunk.getBlockStorageArray()` was withdrawn after reviewing the vanilla Anvil save/load path: that accessor may be used by the legacy serializer, so returning 24 entries there could create incompatible `Sections` NBT and break reloads. The accessor remains vanilla. The 24-slot capability array is exposed only through explicit tall-aware hooks, including the dedicated server random-tick redirect. Rendering must consume tall block/light data through the patched `ChunkCache`/`TallBlockAccess` path rather than relying on a global section-array replacement.

This is a safer source-level boundary, not proof of renderer correctness. Renderer, lighting, third-party mod iteration, and save/reload behavior still require the deferred consolidated runtime validation pass.


## Loaded block validity bridge — 2026-12-26

`World.isValid(BlockPos)` is now dimension-gated for the three native tall dimensions. It accepts Y in `[0, 384)` only when the corresponding X/Z chunk is already loaded, using `ChunkProvider.getLoadedChunk` rather than a loading accessor. This closes a vanilla precondition that could otherwise reject positions above Y=255 before the patched Chunk facade is reached. Non-tall dimensions retain vanilla behavior. The exact Mixin target is configured with `require = 1`; runtime injection remains part of the deferred acceptance pass.


### Phase 05 — Trial Warden encounter (2026-12-26)
- Added the persistent `dark:trial_warden` boss entity and registered it as entity ID 5 without changing existing entity IDs.
- Successful Trial Ground generation now creates one Warden at a reserved clear point inside the arena; it is not a random biome spawn.
- Added 160-health / 8-armor boss attributes, telegraphed melee attacks, server-authoritative warned shockwaves and a vanilla boss bar.
- The shockwave has a 30-tick warning. At or below 50% health the Warden enters an enraged phase with a larger radius, higher damage/knockback and shorter cooldown.
- The encounter currently grants its configured experience reward; a separate story-oriented reward remains planned.
- Added an immutable combat-profile class and unit tests for the phase threshold and tuning invariants.
- The current renderer uses the vanilla iron-golem model/texture as a temporary stone guardian silhouette; its vanilla entity-specific animation hook is bypassed safely. Dedicated boss art, animation/audio and in-game validation remain outstanding.


### Development focus adjustment (2026-12-26)
- Per user direction, pause all further Tall World Engine implementation and debugging for now.
- Continue work on the rest of DarkBlades: world content, settlements, NPCs, factions, quests, creatures, presentation and progression.
- Do not interpret the pause as a removal of the native engine code; preserve the current branch and documentation for later resumption.

- The Settlement Atlas UI now localizes its labels and region names and supports mouse-wheel zoom plus drag panning without changing server-authoritative discovery.

- Generated hamlet residents now persist home/work anchors and follow a world-time schedule; schedule boundary tests are included. Live pathfinding validation remains pending.


### Phase 11 — standalone game identity and vanilla decoupling (2026-12-27)
- Product direction is now explicit: DarkBlades is a standalone dark-fantasy block-world RPG using Minecraft 1.12.2/Forge as its technical runtime. The standard Minecraft player inventory screen, hotbar, slots and item-stack mechanics are intentionally retained.
- Added `docs/architecture/GAME-IDENTITY.md`, `docs/architecture/VANILLA-DEPENDENCY-AUDIT.md`, and `docs/phase/PHASE-11-VANILLA-DECOUPLING.md`. Phase 08 now explicitly forbids replacing the standard inventory screen.
- Added the dedicated DarkBlades creative tab and moved existing authored blocks, items, stations, weapons, armor and consumables into it; English/Russian labels are present.
- The DarkBlades world preset now creates the Overworld chunk generator with vanilla map features disabled. DarkBlades' own ordered world generators remain active. Base DarkBiome spawn lists are empty and receive only DarkBlades creature entries; runtime fresh-world verification remains pending.
- Added Scavenger Meat and Field Ration as authored ItemFood items. Scavenger drops, Survivor trades/donations/Last Rations, and hamlet food loot now use these items.
- Blacksmith contracts/trades now use Ashen Ore Chunks rather than vanilla iron ingots.
- Current authored chest loot tables have been converted to DarkBlades items/materials/relics.
- Core weapon, Dark Forge, Scavenger Knife and Cleansing Tonic recipes now use DarkBlades materials rather than vanilla sticks, iron, diamond, flint, furnace, ghast tear or golden carrot.
- Replaced vanilla wood/stone/iron/diamond weapon material tiers with five authored DarkBlades ToolMaterial definitions. The ItemSword class remains as a mechanical base.
- Still outstanding: full recipe/loot audit, remaining vanilla terrain palette and texture/audio dependencies, original food/item/armor textures, authored basic tools and ranged weapons, save migration policy, fresh-world/multiplayer/dedicated-server runtime validation.
- Tall World Engine remains paused; no Phase 10 expansion was made in this package.


### Phase 11 — recipe/loot and regional content pass (2026-12-27)
- Replaced all vanilla ingredient IDs in the 23 current DarkBlades recipe JSON files with DarkBlades items/blocks. Minecraft's shaped/shapeless recipe type and grid remain the retained crafting mechanics.
- Replaced all vanilla item IDs in the seven current authored chest loot tables (hamlet, ruins, crypt, trial, fortress, watchtower, shrine) with DarkBlades items/blocks.
- Added `DarkContentResourceTest` to parse every authored recipe/loot JSON and fail if a vanilla item ID is introduced into the authored progression.
- Replaced biome top/filler states and regional transition/ground-cover/road patches with DarkBlades block materials.
- Rebuilt generated hamlet masonry and marsh bridge deck/rails from DarkBlades blocks; functional chest, torch and glass-pane blocks remain as technical interactions.
- Added client item-model registration for Scavenger Meat and Field Ration.
- Forge CI for the complete current code/resource package is running; do not treat it as passed until all three Forge matrix jobs complete successfully.

- Validation completed for the Phase 11 source/resource package: GitHub Actions run [52010417080](https://github.com/user30092/DarkBlades/actions/runs/52010417080) passed all three Forge 1.12.2 matrix builds (14.23.5.2768, 14.23.5.2847, 14.23.5.2859), including `compileJava`, `testClasses`, and `test`. This confirms build/test compatibility, not in-game runtime behavior.

- Added original 16×16 pixel-art icons and model bindings for 10 core materials/consumables and five weapons. Automated tests now assert each model points to its bundled DarkBlades PNG.

- Added original pixel-art icons for all five weapons and all four Dark Alloy armor pieces, plus custom 64×32 armor layer textures. Added original 16×16 block textures for Ashen Ore, Frost Crystal Ore, Gloom Ore and Dark Forge; model bindings and automated resource checks are included.

- Replaced vanilla tree trunks/leaves, fallen timber and generated undergrowth with original Rootbound Log, Rootbound Leaves and Rootbound Sprout blocks; Rootbound Leaves now decay after trunk removal. Only snow layers remain in the vegetation generator as a vanilla environmental layer.

- The Rootbound ecology package passed all three Forge CI jobs in [run 52012374431](https://github.com/user30092/DarkBlades/actions/runs/52012374431): 14.23.5.2768, 14.23.5.2847 and 14.23.5.2859, including compile and tests. Runtime world generation/leaf decay still needs in-game verification.

- Added the second authored gathering tier: Ashen Pickaxe/Axe/Shovel (harvest level 2, repairable with Ashen Ore Chunks), which unlocks Frost Crystal and Gloom Ore after Rootbound tools mine Ashen Ore. Original icons, recipes, EN/RU names and automated resource coverage are included.

- Added Dark Alloy Pickaxe/Axe/Shovel as the third tool tier (harvest level 3, 900 durability, efficiency 7.5), with original icons, EN/RU names and recipes. The alloy recipe consumes Ashen Ore Chunks, Frost Crystals and Gloom Shards, tying endgame gathering to all three regional biomes.

- Replaced the main-world underground stone substrate above bedrock with biome-specific DarkBlades rock across the authored regions; regional ore veins are placed into the new host blocks, and cave formations support the expanded geology palette.

- Added an isolated DarkBiomeDecorator: vanilla biome decoration no longer generates vanilla ores, trees, flowers, grass, reeds, random patches or biome dungeons in DarkBlades regions. Authored world generators now own the feature layer.


### Settlement life — profession-aware resident routines (2026-12-27)
- Replaced the single shared day/night work window with profession-specific schedules for Trader, Blacksmith, Ash Keeper, Void Acolyte and Ancient Sentinel.
- The server-side resident AI now selects its saved work/home anchor using the resident's profession; no teleportation or chunk force-loading was added.
- Added deterministic boundary tests for every profession, day rollover, null/default compatibility and negative timestamps.
- Added `docs/content/SETTLEMENTS.md` documenting schedule semantics and outstanding runtime checks.
- Automated build/test validation is pending the current GitHub Actions run. Resident pathfinding and persistence still need in-game verification.


- Settlement NPCs now use profession-specific work windows, and generated hamlet residents are weighted by region rather than selected uniformly. Their saved home/work anchors are assigned to role-appropriate huts or the central plaza.
- Added deterministic tests for schedule boundaries, day rollover, null/default compatibility, negative timestamps and regional profession-selection boundaries.
- Forge validation for the schedule/weighted-profession test correction is in progress; the subsequent anchor-assignment commit has its own three-target CI run. In-game pathfinding and save/reload verification remain outstanding.


- Settlement atlas naming now enforces case-insensitive uniqueness per dimension. Newly generated collisions receive deterministic numeric suffixes; legacy duplicate names are normalized while loading saved data, without coupling names across dimensions.
- Added tests for collision suffixes, case-insensitive matching, maximum display-name length, and legacy NBT normalization. CI validation is pending.


### Settlement economy — daily resident stock (2026-12-27)
- Added a per-resident trade-stock ledger for Trader and Ash Keeper consumable exchanges: eight ration exchanges and four tonic exchanges per world day.
- Stock is shared across players for the same resident, persisted in entity NBT, refreshed by world-day rollover and consumed only after server-side faction/payment validation.
- Added bounded NBT restoration and unit tests for independent quotas, exhaustion, restock, persistence and malformed counts.
- Added English/Russian restock feedback and updated settlement documentation.
- Forge CI and in-game multiplayer/save-reload verification are pending.
