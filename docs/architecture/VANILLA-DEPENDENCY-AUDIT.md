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
- `Items.ROTTEN_FLESH`: Scavenger drop and survivor quest/trade material.
- `Items.BREAD`, `Items.IRON_INGOT`, `Items.DIAMOND`, `Items.STICK`, `Items.FURNACE`, and other vanilla ingredients in NPC contracts and shaped recipes.
- Vanilla food, crops, bone, coal, ingots, nuggets, pearls, arrows, bows, leather, and other vanilla loot in DarkBlades chest loot tables.
- Vanilla item textures used by authored item models (e.g. stone sword, nether star, iron ingot).
- Armor material currently uses the vanilla iron armor texture suffix and vanilla equip sound.
- Some world palette and generator routines still use vanilla dirt, grass, stone, clay, packed ice, gravel, logs, planks, leaves, and water as terrain/utility building blocks. Replace these only when an authored equivalent exists and generation/save compatibility is understood.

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
