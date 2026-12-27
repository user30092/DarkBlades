# Vanilla Dependency Audit

**Scope:** classify direct Minecraft content references before replacing any of them. This is an implementation audit, not a blanket prohibition on Minecraft classes.

## Classification

### Retained engine/mechanics dependencies
- `WorldType`, `BiomeProvider`, `ChunkGeneratorOverworld`, chunk storage, block states, and world-generation interfaces.
- `ItemStack`, `Item`, `ItemSword`, `ItemArmor`, player inventory slots, NBT, and Forge registries.
- `BlockWorkbench` as the current familiar 3×3 station layout. Its crafting interaction may be retained while its visual and progression identity is DarkBlades.
- Vanilla container, chest TileEntity, item-stack, sound, particle, and collision primitives when used as engine behavior rather than as progression content.
- `Blocks.AIR` as the canonical empty block state/sentinel in low-level chunk storage.

### Vanilla world content to isolate or replace
- Vanilla structure generation: disabled in the DarkBlades world preset by constructing the Overworld chunk generator with `mapFeaturesEnabled=false`. DarkBlades structures continue through the ordered `IWorldGenerator` registrations.
- Vanilla biome distribution: DarkBlades world preset supplies its own `DarkBiomeProvider`.
- Vanilla mob ecology: `DarkBiome` directly extends the base `Biome` class whose spawn lists begin empty; `DarkCreatureRegistry` adds DarkBlades creatures to those biomes. The three realms also use DarkBlades biome instances. Verify in a fresh world.
- Vanilla villages in the atlas: `SettlementDiscoveryEvents` can still import villages already present in an old save or supplied by another mod. This is compatibility indexing, not village generation. New DarkBlades preset worlds disable the vanilla map-feature structure pass.

### Direct vanilla progression dependencies to replace
- Scavenger Meat and Field Ration now replace vanilla rotten flesh/bread in Scavenger drops, Survivor quest/trade/donation, and abandoned-hamlet food loot.
- NPC contracts/trades no longer require vanilla bread, rotten flesh, or iron ingots.
- Core weapon, Dark Forge, Scavenger Knife, and Cleansing Tonic recipes now use DarkBlades resources rather than vanilla sticks, iron, diamonds, flint, furnace, ghast tear, or golden carrot.
- All current authored chest loot tables use DarkBlades items/blocks; the loot-table JSON files were rewritten with the new catalogue.
- Vanilla chest loot entries have been replaced with DarkBlades materials, relics, food, and equipment. The seven current authored chest loot tables are covered by a resource validation test; re-audit whenever new structures/loot tables are added.
- Item textures for the 10 core materials/consumables and five weapons are now original DarkBlades 16×16 pixel art. The four formerly vanilla block models (Ashen Ore, Frost Crystal Ore, Gloom Ore, Dark Forge) now use original DarkBlades textures. Remaining visual dependencies are primarily entity/world vegetation textures and vanilla sounds.
- Dark Alloy armor now has original item icons and custom layer 1/layer 2 armor textures, plus Dark Alloy repair material. The equip sound still temporarily uses the vanilla iron armor sound.
- Weapon tiers previously reused vanilla wood/stone/iron/diamond ToolMaterial values; these have now been replaced by five authored DarkBlades ToolMaterial tiers. ItemSword remains only as the underlying combat/item mechanic.
- The biome top/filler palette, regional transition patches, ground cover, and Forgotten Plains road surface now use DarkBlades blocks. Natural tree trunks/canopies and undergrowth now use Rootbound Log, Rootbound Leaves and Rootbound Sprout with original textures and bounded leaf decay. Snow layers, chest TileEntities, glass panes, torches, water, and base underground stone remain vanilla environmental/utility mechanics. Hamlet walls/roofs/foundations and marsh bridge decks/rails now use DarkBlades masonry. Replace only when authored equivalents exist and save compatibility is understood.

## Completed isolation changes
- The DarkBlades main world type now creates `ChunkGeneratorOverworld` with vanilla map features disabled. This removes vanilla village/temple/mineshaft/stronghold-style structure generation from new worlds while retaining the tested chunk/terrain engine.
- The DarkBlades creative catalogue now has its own creative tab. Existing player inventory GUI and hotbar are unchanged.
- DarkBlades items, weapons, armor, blocks, gates, and stations are assigned to that authored tab.
- The standard inventory screen remains the intended inventory UI; character, journal, atlas, dialogue, and specialised station screens remain separate.

## Replacement order

1. Add authored basic resources and survival materials with original registry IDs, models, textures, and localization.
2. Replace Scavenger drops and NPC trades/quests, preserving old quest state semantics and adding migration only where necessary.
3. Replace recipe ingredients, then chest loot pools; verify every progression chain is craftable and no reward becomes unobtainable.
4. Replace remaining vanilla terrain palette blocks with DarkBlades equivalents in small biome-specific passes.
5. Replace model texture references and armor material sound/texture dependencies with original assets.
6. Run save compatibility, fresh-world, multiplayer, and dedicated-server acceptance.

## Safety and compatibility constraints
- Never unregister vanilla registry entries globally.
- Do not change the registry IDs or item identity of existing DarkBlades content without an explicit migration.
- Keep vanilla item/block references that serve as engine mechanics or compatibility bridges until a replacement is ready.
- Old saves may contain vanilla structures and inventory items; the new-world policy must not invalidate those saves.
- Source review and CI compilation are not substitutes for runtime validation.

## Additional completed progression decoupling
- Added `dark:scavenger_meat` and `dark:field_ration` as registered `ItemFood` entries with EN/RU names and models.
- Scavengers now drop Scavenger Meat; Survivor contracts and trade use Scavenger Meat and Field Rations.
- Blacksmith contracts/trades use Ashen Ore Chunks instead of vanilla iron ingots.
- Abandoned hamlet food loot now uses DarkBlades food and materials.
- Temporary model texture references still point to vanilla beef/bread; visual asset replacement remains open.

- The standard crafting recipe type and grid remain Minecraft mechanics; the ingredients and outputs in the core DarkBlades progression path are now authored resources.

- The nine authored biome/realm definitions now use DarkBlades top/filler block states; surface transition, regional ground cover, and Forgotten Plains road generators write the authored block palette rather than vanilla dirt/grass/gravel/clay.

- Generated hamlets now use DarkBlades stone foundations, ruin-brick walls, ancient-stone pillars and ashstone roofs; their chest/torch/glass-pane utility blocks remain vanilla mechanics. Marsh bridges now use Marshstone decks and Ancient Stone Brick rails.

- The 23 current recipe JSON files and seven current chest loot JSON files are now covered by `DarkContentResourceTest`, which validates JSON structure and rejects vanilla item IDs in authored recipes/loot.

## Validation
- Automated resource tests parse the current 23 recipe JSON files and seven chest loot tables and reject vanilla item IDs in authored ingredients/loot.
- Forge CI run 52010417080 passed the 1.12.2 build/test matrix on 14.23.5.2768, 14.23.5.2847 and 14.23.5.2859.
- This does not replace runtime validation of fresh world generation, structure placement, model rendering, food use, NPC transactions or multiplayer.

- Original pixel-art textures are bundled for Scavenger Meat, Field Ration, Ashen Core, Frost Crystal, Gloom Shard, Dark Alloy, Ancient Seal, Ward Charm, Cleansing Tonic, Ashen Ore Chunk, Scavenger Knife, Rusted Sword, Heavy Cleaver, Darkforge Blade and Oathbreaker.

- The Dark Alloy armor material uses a custom `ItemDarkArmor#getArmorTexture` hook and bundled 64×32 layer textures. Its repair material is Dark Alloy; only the equip sound remains borrowed from vanilla.
- Rootbound, Ashen and Dark Alloy gathering tools now form three authored harvest tiers (1/2/3) with DarkBlades-only recipes, repair materials, icons, and localization. Dark Forge repair accepts all nine gathering tools.

- All current authored item models (19) and the four ore/forge block models are tested to reference bundled original DarkBlades PNGs; Dark Alloy armor has its own layer 1/2 textures.

- The natural-tree, fallen-timber and vegetation generators now use authored Rootbound Log/Leaves/Sprout blocks; Rootbound Leaves decay after nearby trunks are removed. Snow layers remain vanilla environmental cover.

- Rootbound Log/Leaves/Sprout registrations, blockstates, models, translations, and natural-world generator integration compile and pass the current Forge CI matrix. In-game placement/rendering/decay is still unverified.

- Rootbound Planks/Fiber/Shafts and three starter tools provide a complete first tool progression using only DarkBlades ingredients; Minecraft tool classes remain as mechanical bases.

- The starter tool progression is now two-tier and internally reachable: Rootbound harvest level 1 unlocks Ashen Ore; Ashen harvest level 2 unlocks Frost Crystal and Gloom Ore. Both tiers have original icons and DarkBlades-only recipes/repair materials.

- The underground ore pass now replaces both initial vanilla stone and DarkBlades regional host rocks, preventing ore generation from depending on Forge generator ordering. Biome filler layers now use authored regional stone/soil blocks instead of vanilla dirt, stone and packed ice.

- The Overworld geology pass now replaces vanilla stone from just above bedrock through the underground body with a region-specific DarkBlades rock (Ashstone, Corrupted Stone, Darkstone, Froststone, Marshstone or Ancient Stone). Ore veins are then embedded into both initial vanilla and authored host rock, independent of generator ordering.

- Regional geology now has authored mining gates: Darkstone uses harvest level 1, while Corrupted Stone and Ancient Stone families require harvest level 3. The Dark Alloy tool tier therefore unlocks endgame stone materials used in realm progression.

- `DarkBiomeDecorator` now suppresses the vanilla biome decoration pass entirely for DarkBlades biomes. Vanilla ore veins, trees, flowers, grass, reeds, random gravel/sand/clay patches, and vanilla biome dungeons no longer populate new DarkBlades regions; authored IWorldGenerator passes own those features.
