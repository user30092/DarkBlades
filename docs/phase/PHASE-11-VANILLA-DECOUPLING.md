# Phase 11 — Standalone Game Identity & Vanilla Decoupling

**Goal:** evolve DarkBlades from a content-heavy mod into a coherent standalone dark-fantasy block-world RPG while retaining Minecraft 1.12.2 as the technical runtime.

**Product contract:** `docs/architecture/GAME-IDENTITY.md`.

## Explicitly retained
- Vanilla player inventory GUI, hotbar, slot interaction, item stacks, and equipment slots.
- Core block-world mechanics: placing/breaking, collision, containers, chunk/world persistence, networking, and entity ticking.
- Minecraft/Forge runtime and compatibility infrastructure.

## Work packages

### 11.1 Identity and documentation
- [x] Record standalone-game direction and retained/replaced boundaries.
- [x] Record explicit decision to retain vanilla inventory GUI and hotbar.
- [x] Align README and Phase 08 inventory policy with the new product contract.
- [x] Add a vanilla dependency audit documenting engine dependencies versus gameplay content.
- [ ] Audit every direct dependency on vanilla content and classify it as engine, retained mechanic, temporary compatibility dependency, or content to replace.

### 11.2 Authored content presentation
- [x] Add a dedicated DarkBlades creative tab.
- [x] Move existing DarkBlades items, weapons, armor, blocks, and stations into that tab.
- [x] Move the current authored items, blocks, weapons, armor, and stations into one DarkBlades creative tab.
- [x] Add English and Russian creative-tab localization.
- [ ] Add further catalogue categories only if the content volume justifies them.
- [x] Replace vanilla weapon material tiers with authored DarkBlades tool-material balance.
- [ ] Verify tab icon, registry order, and client creative inventory at runtime.

### 11.3 World isolation
- [x] Source audit: DarkBiome uses the base Biome spawn lists (empty by default); DarkCreatureRegistry adds only DarkBlades creatures.
- [ ] Verify in a fresh world that no vanilla mobs spawn.
- [x] Disable the vanilla map-feature structure pass in the DarkBlades world preset.
- [x] Disable vanilla biome decoration for DarkBlades biomes; authored world generators own vegetation, ores and cave/settlement features.
- [ ] Verify in a fresh world that no vanilla structures or villages generate.
- [ ] Verify in a fresh world that vanilla ore veins, trees, flowers, grass, reeds and random biome patches are absent.
- [x] Replace biome top/filler states and regional transition/ground-cover/road patches with DarkBlades blocks.
- [x] Replace settlement building masonry and bridge deck/rails with DarkBlades blocks.
- [x] Replace vanilla tree trunks, leaves, fallen timber, deadbush/tallgrass/mushroom/reed/flower generator output with Rootbound Log, Rootbound Leaves and Rootbound Sprout.
- [x] Replace vanilla underground stone substrate with biome-specific DarkBlades geology; retain bedrock as an engine boundary.
- [ ] Replace vanilla snow layers and remaining environmental/utility blocks only where a DarkBlades equivalent improves the game.
- [ ] Verify all DarkBlades realms have deliberate biome, structure, and spawn configuration.

### 11.4 Progression decoupling
- [x] Replace vanilla food and iron dependencies in NPC trades/quests with authored items/materials.
- [x] Replace vanilla ingredients in core DarkBlades equipment/consumable recipes and current authored chest loot with DarkBlades resources.
- [x] Audit all 23 current recipes and seven current chest loot tables for vanilla item dependencies; add automated regression tests.
- [ ] Keep the audit current as new recipes and loot tables are introduced.
- [x] Add authored early-game gathering, food, processing, and three-tier tool progression (Rootbound → Ashen → Dark Alloy).
- [ ] Audit mob drops and loot tables for vanilla progression dependencies.
- [ ] Ensure the critical progression path can be completed without unrelated vanilla resources.

### 11.5 Save and compatibility policy
- [ ] Preserve old registry IDs and loadability.
- [ ] Add versioned migration for any content that must be replaced.
- [ ] Verify existing player inventories, containers, and world saves survive upgrades.

### 11.6 Completion and validation
- [ ] Fresh-world gameplay pass from spawn through first settlement and first realm gate.
- [ ] Multiplayer and dedicated-server validation.
- [ ] Full build/test pass after the implementation package.
- [ ] Runtime acceptance checklist and release notes.

## Current implementation note
The first code package establishes a dedicated creative category and disables vanilla map-feature structures in the DarkBlades world preset. DarkBiome spawn lists are authored from the base Biome class and currently receive only DarkBlades entity entries. This does **not** yet remove vanilla recipe ingredients, mob drops, loot, terrain palette blocks, or model textures. Those changes are staged behind the dependency audit and save-compatibility work. The standard inventory GUI remains unchanged.

### Validation snapshot (2026-12-27)
- GitHub Actions run [52010417080](https://github.com/user30092/DarkBlades/actions/runs/52010417080) passed all three supported Forge builds: 14.23.5.2768, 14.23.5.2847 and 14.23.5.2859.
- The new resource regression tests passed, including JSON parsing and the no-vanilla-item boundary for the 23 current recipes and seven current chest loot tables.
- In-game fresh-world, settlement placement, NPC trade, item model, dedicated-server and multiplayer checks remain pending.

- Added a client resource test that checks all 15 custom item models resolve to their own `dark:items/*` PNG files.

- Added `ItemDarkArmor`, custom layer 1/2 textures, four original armor icons, and a Dark Alloy repair-material binding. Resource tests check all armor textures are bundled.

- Added original block textures for the three regional ores and Dark Forge; automated tests verify their model bindings and bundled PNG resources.

- Rootbound Log, Leaves and Sprout now have original block textures/models, EN/RU names and client registration; tree/vegetation generators use them instead of vanilla logs/leaves/plant blocks.

- Forge CI run [52012374431](https://github.com/user30092/DarkBlades/actions/runs/52012374431) passed all three supported Forge builds after Rootbound tree and undergrowth integration.

- The first complete starter tool loop is now implemented: Rootbound Log → Planks/Fiber → Shafts → Pickaxe/Axe/Shovel; the pickaxe harvest level is aligned to the first regional ore tier.

- Ashen second-tier tools now bridge the resource progression: Rootbound Pickaxe mines Ashen Ore; Ashen Pickaxe mines Frost Crystal and Gloom Ore; all ingredients are DarkBlades resources.

- Added the third gathering tier, Dark Alloy tools (harvest level 3), crafted from the alloy produced by combining all three regional resources. All three tiers use authored materials, models and repair ingredients.

- The Dark Forge now repairs all nine authored gathering tools in addition to DarkBlades weapons and armor. The ore generator recognizes authored regional host rock, and biome filler strata no longer fall back to vanilla dirt/stone/packed ice in the replaced regions.

- The underground substrate pass now replaces stone above bedrock with authored regional geology in all seven main-world regions; the ore pass runs after it and supports every regional host rock. Cave formations now recognize Corrupted Stone and Ancient Stone as natural cave surfaces.

- Added harvest-level gates to authored geology: Darkstone requires tier 1; Corrupted Stone and Ancient Stone families require tier 3. This gives Dark Alloy tools a concrete late-game mining role.

- Added `DarkBiomeDecorator`, an empty decorator used by every authored biome. The Overworld chunk generator remains the technical terrain engine, while vanilla biome feature decoration is disabled and the authored generator pipeline owns geology, ores, vegetation and structures.
