# Phase execution status

Last updated: 2026-12-25

| Phase | Status | Notes |
|---|---|---|
| 00 — Foundation | Implemented; validation pending | ForgeGradle 3.x / Gradle 5.6.4 / Java 8 foundation and CI workflow are in place. |
| 01 — Core | In progress | Versioned player Capability, shared world state, stamina/mana, XP/levels/skill points and client snapshots implemented. Validation deferred. |
| 02 — World | Code package implemented; validation pending | Seven regional biomes, world preset, terrain and structure blocks, deterministic surface transitions, geology, cave formations, vegetation, ground cover, fallen timber, chunk-safe structures and loot. |
| 03 — Environment | Code package implemented; validation pending | Persistent regional weather, client sync, fog/ash/snowstorm, thermal exposure, corruption, reversible effects, warnings and cleansing tonic. |
| 04 — Combat & Progression | In progress | Stamina-gated weapons, recovery, guard, parry and directional dodge; broader attribute/skill integration and balance remain. |
| 05 — Creatures & Bosses | In progress | Scavenger, Ashling and Marsh Vermin with regional spawns and telegraphed AI; temporary zombie renderers remain. |
| 06 — Items, Crafting & Magic | In progress | Ashen Core, Ward Charm, cleansing tonic, models, recipe and localization; more consumables and crafting progression remain. |
| 07 — NPCs, Factions & Story | Foundation implemented; validation pending | Persistent NPC roles, Steve model, barter, five persistent factions, trade reputation and first persistent quest with one-time reward. |
| 08 — Presentation | In progress | HUD and J-key Chronicle screen for quest state and faction standing; sync payload extended for these values. Art, animation, audio and remaining screens remain. |
| 09 — World Expansion | Not started | — |
| 10 — Optimization & Release | Not started | — |

Implementation is batched by phase. Consolidated validation follows completion of planned phase coding.

- Phase 08: Character attribute screen and server-validated skill-point spending added; runtime validation pending.

- Attribute gameplay effects implemented: Strength damage, Agility movement speed, Vitality maximum health; Intellect and Willpower already affect resource/environment systems. Runtime validation pending.

- Settlement worldgen now has a deterministic chance to place one persistent survivor NPC in a generated hamlet; runtime validation pending.
