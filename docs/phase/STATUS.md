# Phase execution status

Last updated: 2026-12-26

| Phase | Status | Notes |
|---|---|---|
| 00 — Foundation | Implemented; validation pending | ForgeGradle 3.x / Gradle 5.6.4 / Java 8 foundation and CI workflow are in place. |
| 01 — Core | In progress | Versioned player Capability, shared world state, stamina/mana, XP/levels/skill points and client snapshots implemented. Validation deferred. |
| 02 — World | Code package implemented; validation pending | Seven regional biomes, world preset, 21 registered native blocks, dedicated texture/model/localization assets, deterministic surface strata, geology, cave formations, vegetation, ground cover, fallen timber, chunk-safe structures and loot. |
| 03 — Environment | Code package implemented; validation pending | Persistent regional weather, client sync, fog/ash/snowstorm, thermal exposure, corruption, reversible effects, warnings and cleansing tonic. |
| 04 — Combat & Progression | In progress | Stamina-gated weapons, recovery, guard, parry, dodge and attribute effects; consolidated validation and balance remain. |
| 05 — Creatures & Bosses | In progress | Scavenger, Ashling and Marsh Vermin with regional spawns and telegraphed AI; temporary zombie renderers remain. |
| 06 — Items, Crafting & Magic | In progress | Core consumables, ward charm, regional ore materials, Dark Alloy, Darkforge Blade, complete four-piece Dark Alloy armor set and the first Dark Forge workstation. The Dark Forge now also repairs DarkBlades weapons and Dark Alloy armor for one Dark Alloy (up to 25% durability restored); broader upgrades and heat-based forging remain. |
| 07 — NPCs, Factions & Story | Foundation implemented; validation pending | Persistent NPC roles, Steve model, barter, five factions and first persistent quest. |
| 08 — Presentation | In progress | HUD, Chronicle quest/faction journal, character attribute screen; art, animation and audio remain. |
| 09 — World Expansion | In progress | Hamlet survivors, Ancient Seal relic loot, Oathbreaker progression and Trial Grounds exploration arena; dimensions and active endgame encounters remain. |
| 10 — Optimization & Release | Not started | — |

Implementation is batched by phase. Consolidated validation follows completion of planned phase coding.
- Regional ore materials now have a crafting sink: Dark Alloy, Darkforge Blade and the four-piece Dark Alloy armor set. The Dark Forge provides the standard 3×3 crafting interface and a dedicated Dark Alloy repair action; heat-based forging and broader upgrade operations remain future work.

- Phase 08 attribute allocation and server-side validation are implemented; runtime validation pending.
- Strength, Agility and Vitality have bounded gameplay effects; Intellect and Willpower affect mana and corruption exposure.
- Generated hamlets can contain one persistent profession NPC.
- Ancient Seal is available as rare chest loot; Oathbreaker is craftable only after finding a seal.
- Trial Grounds are generated from a dedicated deterministic placement slot; the chest has its own balanced loot table. No boss encounter is claimed yet.
