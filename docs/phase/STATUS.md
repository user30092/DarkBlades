# Phase execution status

Last updated: 2026-12-25

| Phase | Status | Notes |
|---|---|---|
| 00 — Foundation | Implemented; validation pending | ForgeGradle 3.x / Gradle 5.6.4 / Java 8 foundation and CI workflow are in place. |
| 01 — Core | In progress | Versioned player Capability, shared world state, stamina/mana, XP/levels/skill points and client snapshots implemented. Validation deferred until phase coding is complete. |
| 02 — World | Code package implemented; validation pending | Seven regional biomes, world preset, terrain and structure blocks, deterministic surface transitions, biome geology, cave formations, vegetation, ground cover, fallen timber, chunk-safe structures and loot are implemented. Fresh-world, chunk-border, save/reload, visual and performance checks remain. |
| 03 — Environment | Code package implemented; validation pending | Persistent regional weather, client weather sync, fog/ash/snowstorm presentation, thermal exposure, corruption progression, reversible effects, warnings and cleansing tonic are implemented. Client/server runtime, rendering, recipe, multiplayer and balance checks remain. |
| 04 — Combat & Progression | In progress | Stamina-gated weapon archetypes, recovery, guard, parry, Strength damage cap and directional dodge are implemented. Damage types, broader attribute/skill integration, balance and validation remain. |
| 05 — Creatures & Bosses | In progress | Scavenger, Ashling and Marsh Vermin have regional spawns and shared telegraphed melee AI with bounded chase and pack alerting. Temporary zombie renderers remain. More archetypes, bespoke visuals, loot and validation remain. |
| 06 — Items, Crafting & Magic | In progress | Ashen Core, Ward Charm, cleansing tonic, models, recipe and RU/EN localization are present. Further consumables, crafting progression and validation remain. |
| 07 — NPCs, Factions & Story | Foundation implemented; validation pending | Persistent settlement humanoid NPC with Trader, Blacksmith and Ash Keeper roles; Steve/ModelPlayer renderer; localized dialogue and server-authoritative barter trades; five persistent faction reputation values with trade-based gains; first persistent quest with one-time reward and faction standing. Quest journal, dialogue trees and settlement population remain. |
| 08 — Presentation | In progress | Initial client-only HUD for stamina, mana and corruption; server-synchronized values, localized labels and hideGUI support. Full menus, responsive layout, effects, animation and audio remain. |
| 09 — World Expansion | Not started | — |
| 10 — Optimization & Release | Not started | — |

Implementation is batched by phase. Consolidated validation follows completion of planned phase coding.
