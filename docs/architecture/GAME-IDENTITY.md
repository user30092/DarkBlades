# DarkBlades — Game Identity & Vanilla Boundary

**Status:** accepted product direction, implementation in progress.

DarkBlades is a standalone dark-fantasy block-world RPG built on Minecraft Java 1.12.2 and Forge as its technical runtime. It is not intended to feel like vanilla Minecraft with a content pack attached. Minecraft supplies proven low-level mechanics; DarkBlades owns the world, rules, content, progression, and player-facing identity.

## Product pillars
- A persistent, explorable, fully block-based world with mining, placing, construction, containers, and chunk streaming.
- A hostile dark-fantasy setting with original regions, materials, landmarks, settlements, creatures, factions, and realms.
- RPG progression built around attributes, stamina, mana, corruption, equipment, skills, quests, and faction standing.
- A coherent survival/exploration/crafting loop: explore, gather, process, craft, prepare, travel, fight, discover, and progress.
- Server-authoritative mechanics in single-player and multiplayer.

## Minecraft systems intentionally retained
These are foundations, not design failures. Do not rewrite or remove them merely to make the project appear independent.
- Minecraft 1.12.2 / Forge runtime, lifecycle, registries, event bus, and mod packaging.
- Chunk loading, world ticking, block-state storage, world saves, NBT, dimensions, and networking primitives.
- Block placement, breaking, collision, ray tracing, fluids, light, and ordinary block interaction as baseline voxel mechanics.
- The player inventory, standard inventory screen, hotbar, selected slot, item stacks, equipment slots, and ordinary slot interactions.
- Container/slot infrastructure and familiar storage interactions. A DarkBlades station may use a standard container layout where that improves usability.
- Entity ticking, navigation primitives, attributes, sounds, particles, and other engine facilities where appropriate.

**Explicit inventory decision:** keep the vanilla player inventory and its GUI. Do not replace the inventory screen as part of the total-conversion work. DarkBlades may add dedicated screens for character attributes, journal, atlas, dialogue, and specialised crafting, but they coexist with the standard inventory.

## Systems owned by DarkBlades
- Main-world preset, biome distribution, terrain palette, geology, vegetation, structures, roads, dungeons, and settlement generation.
- Materials, ores, resources, food, consumables, weapons, armor, tools, relics, crafting chains, and loot.
- Creature roster, spawn ecology, AI, bosses, drops, and encounter design.
- NPC professions, dialogue, schedules, settlements, factions, reputation, trade, and quest progression.
- Character attributes, skills, stamina/mana/corruption rules, combat, magic, and progression balance.
- The game's narrative, terminology, localization, visual identity, audio identity, and custom interfaces outside the retained inventory.

## Vanilla-content policy
The objective is to remove vanilla Minecraft content from the intended DarkBlades gameplay loop, not to unregister Minecraft's engine classes.
- New DarkBlades worlds must not depend on vanilla biome distribution, vanilla structures, vanilla biome decoration (ores/vegetation/dungeons), or vanilla mob ecology.
- Vanilla hostile/passive mobs, villages, loot, recipes, and advancement progression are not default DarkBlades content. Replace them with authored equivalents where required.
- DarkBlades materials and equipment should become the normal progression path.
- Vanilla blocks/items may remain as internal implementation dependencies or compatibility fallbacks while replacements are built. They must not be silently deleted if doing so would break world loading, existing saves, recipes, or player inventories.
- Functional Minecraft mechanics (inventory, block interaction, containers, item stacks, and chunk/world infrastructure) are not considered unwanted vanilla content.
- Existing worlds and player saves must remain loadable. Content removal requires migration or compatibility handling; never invalidate saved registry IDs casually.
- Third-party compatibility is preserved where it does not compromise the intended new-world experience.

## UI boundary
- Keep the standard Minecraft inventory screen and hotbar.
- Keep familiar slot behavior and equipment slots.
- Add DarkBlades-specific interfaces for character progression, journal/quests, dialogue, atlas, and specialised stations.
- Consolidate DarkBlades items and blocks into a dedicated creative tab; this does not remove vanilla creative tabs or unregister vanilla content.
- The HUD may be themed and expanded, but must remain readable and configurable.

## Implementation strategy
1. Identity and boundary: document retained engine mechanics versus replaced gameplay content. Audit all direct vanilla content dependencies.
2. Content presentation: give DarkBlades content its own creative category and consistent registry/localization conventions.
3. World isolation: ensure the DarkBlades preset uses only authored biomes, terrain, structures, and creature ecology.
4. Progression independence: replace vanilla ingredients, drops, rewards, and recipes in the critical progression path with DarkBlades resources.
5. Gameplay completion: fill missing tool, armor, weapon, food, utility, crafting, magic, creature, boss, NPC, and world systems.
6. Presentation: preserve inventory while completing all other game-specific screens, HUD, models, textures, sounds, and localization.
7. Compatibility and release: migrate old saves safely, verify multiplayer/dedicated server, fresh-world generation, and full gameplay progression.

## Engineering rules
- No mass unregistering of vanilla registry entries.
- No fake or placeholder gameplay responses.
- Keep server authority for inventory transactions, crafting, combat, quest rewards, and progression.
- Keep client-only GUI/render classes out of dedicated-server loading.
- Use deterministic, testable logic for generation and progression.
- Mark a feature complete only after code, resource registration, localization, build/tests, and required runtime acceptance checks are complete.
- Tall World Engine work is explicitly paused while the rest of the game continues; do not expand that subsystem unless requested.

## Acceptance criteria
- The standard player inventory and hotbar remain accessible and functional.
- DarkBlades items and blocks are presented as one coherent authored content set.
- A fresh DarkBlades world does not populate with unintended vanilla structures or mob ecology.
- Core progression can be completed using DarkBlades-authored resources and recipes, without accidental reliance on unrelated vanilla survival progression.
- Existing saves remain loadable and are migrated safely.
- Dedicated server and multiplayer behavior remain valid.
- No phase is declared complete solely because compilation succeeds.
