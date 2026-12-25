# Phase execution status

Last updated: 2026-12-25

| Phase | Status | Notes |
|---|---|---|
| 00 — Foundation | Implemented; validation pending | ForgeGradle 3.x / Gradle 5.6.4 / Java 8 foundation and CI workflow are in place. |
| 01 — Core | In progress | Versioned player Capability, shared world state, stamina/mana, XP/levels/skill points and client snapshots implemented. Validation deferred until phase coding is complete. |
| 02 — World | Code package implemented; validation pending | Seven regional biomes, world preset, terrain and structure blocks with textures and model bindings, deterministic surface strata and transitions, biome-specific underground geology and cave formations, vegetation, ground cover, fallen timber, chunk-safe structures, continuous road grid, loot tables and deterministic structure spacing are implemented. Fresh-world, chunk-border, save/reload, visual and performance checks remain. |
| 03 — Environment | Code package implemented; validation pending | Persistent regional weather, client weather sync, fog/ash/snowstorm presentation, thermal exposure and stress, corruption progression, reversible threshold effects, player warnings and a craftable cleansing tonic are implemented in code. Client/server runtime, rendering, recipe, multiplayer synchronization and balance checks remain. |
| 04 — Combat & Progression | In progress | Three stamina-gated weapon archetypes, attack recovery, stamina-draining frontal guard with regeneration suppression, timed parry, capped Strength weapon-damage bonus and server-authoritative directional dodge (V, 22 stamina, 30-tick cooldown, 4 combat iframe ticks) are implemented in code. Damage types, broader attribute/skill integration, balance and validation remain. |
| 05 — Creatures & Bosses | In progress | Scavenger, Ashling and Marsh Vermin registered in their regional biomes. Shared melee AI includes telegraphed wind-up, line-of-sight/range recheck at impact, recovery, bounded chase and limited same-species pack alerting; temporary zombie renderers remain. Further archetypes, bespoke visuals, loot and validation remain. |
| 06 — Items, Crafting & Magic | In progress | Ashen Core drops from Ashling; reusable Ward Charm uses 25 mana for a short defensive buff with a 10-second cooldown; cleansing tonic remains. Models, recipe and RU/EN localization added. Validation pending. |
| 07 — NPCs, Factions & Story | Not started | NPCs are planned to use the standard Steve player model/skin as the initial baseline. |
| 08 — Presentation | Not started | — |
| 09 — World Expansion | Not started | — |
| 10 — Optimization & Release | Not started | — |

Implementation is batched by phase. Consolidated validation follows completion of planned phase coding.
