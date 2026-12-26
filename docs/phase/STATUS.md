# Phase execution status

Last updated: 2026-12-26

| Phase | Status | Notes |
|---|---|---|
| 00 — Foundation | Implemented; validation pending | ForgeGradle 3.x / Gradle 5.6.4 / Java 8 foundation and CI workflow are in place. |
| 01 — Core | In progress | Versioned player Capability, shared world state, stamina/mana, XP/levels/skill points and client snapshots implemented. Validation deferred. |
| 02 — World | Code package implemented; validation pending | Seven regional biomes, world preset, 21 registered native blocks, dedicated texture/model/localization assets, deterministic surface strata, geology, cave formations, vegetation, ground cover, fallen timber, chunk-safe structures and loot. |
| 03 — Environment | Code package implemented; validation pending | Persistent regional weather across the seven Overworld regions and three custom realms, client sync, fog/ash/snowstorm, realm-specific corruption exposure, thermal exposure, reversible effects, warnings and cleansing tonic. |
| 04 — Combat & Progression | In progress | Stamina-gated weapons, recovery, guard, parry, dodge and attribute effects; consolidated validation and balance remain. |
| 05 — Creatures & Bosses | In progress | Scavenger, Ashling and Marsh Vermin with regional spawns and telegraphed AI; temporary zombie renderers remain. |
| 06 — Items, Crafting & Magic | In progress | Core consumables, ward charm, regional ore materials, Dark Alloy, Darkforge Blade, complete four-piece Dark Alloy armor set and the first Dark Forge workstation. The Dark Forge repairs DarkBlades weapons and Dark Alloy armor for one Dark Alloy (up to 25% durability restored); broader upgrades and heat-based forging remain. |
| 07 — NPCs, Factions & Story | Expanded foundation implemented; validation pending | Persistent NPC roles, Steve model, barter, five factions, five persistent profession quests (including two multi-stage faction chains), five reputation tiers, reputation-gated trade pricing, daily anti-farming faction offerings, two faction rivalries with derived diplomatic pressure, reputation-aware dialogue, native client narrator integration and a synchronized Chronicle journal. Faction-vs-faction relations, schedules and full dialogue graphs remain. |
| 08 — Presentation | In progress | HUD, Chronicle quest/faction journal, character attribute screen; art, animation and audio remain. |
| 09 — World Expansion | In progress | Hamlet survivors, Ancient Seal relic loot, Oathbreaker progression, Trial Grounds, and the first registered pass of three custom realms with functional gateway blocks and survival recipes, safe return-capable teleporter, realm biomes, chunk-local landmarks/deposits, initial Ashling/Scavenger ecology, realm-specific weather, corruption exposure, fog, cloud heights and day lengths. Dedicated terrain generators, natural portal complexes, quest-gated progression, expanded realm structures/creatures and endgame encounters remain. |
| 10 — Optimization & Release | Not started | — |

Implementation is batched by phase. Consolidated validation follows completion of planned phase coding.
- Regional ore materials now have a crafting sink: Dark Alloy, Darkforge Blade and the four-piece Dark Alloy armor set. The Dark Forge provides the standard 3×3 crafting interface and a dedicated Dark Alloy repair action; heat-based forging and broader upgrade operations remain future work.
- Phase 07 now contains three server-authoritative repeat-proof quests: Last Rations (8 Rotten Flesh for 4 Bread), Tempered Edge (6 Iron Ingots for 2 Dark Alloy), and Ashen Remnants (3 Ashen Cores for a Ward Charm). Each grants +8 standing with its associated faction.
- Quest state is persisted in PlayerData and the complete three-quest snapshot is synchronized to the Chronicle journal.
- Phase 07 diplomacy now maps reputation to five standing tiers. Hostile standing blocks profession trades and quest interactions; unfriendly standing raises barter costs; friendly/allied standing lowers costs.
- Phase 08 attribute allocation and server-side validation are implemented; runtime validation pending.
- Strength, Agility and Vitality have bounded gameplay effects; Intellect and Willpower affect mana and corruption exposure.
- Generated hamlets can contain one persistent profession NPC.
- Ancient Seal is available as rare chest loot; Oathbreaker is craftable only after finding a seal.
- Trial Grounds are generated from a dedicated deterministic placement slot; the chest has its own balanced loot table. No boss encounter is claimed yet.
- Phase 07 profession offerings are implemented: Bread to the Survivor (+2), Dark Alloy to the Blacksmith (+3), Cleansing Tonic to the Ash Keeper (+2); each faction accepts one offering per player per in-game day, persisted in PlayerData data version 6.
- Phase 07 now includes Void Acolyte and Ancient Sentinel professions. Their two-stage quests use Gloom Shards/Ashen Cores and Frost Crystals/Dark Alloy respectively; rewards are Cleansing Tonics and an Ancient Seal, with +12 faction reputation.
- Quest state supports 0..3 while preserving state 2 as completion for the original three one-stage quests. The two new chain states are synchronized and displayed separately in the Chronicle.

- Phase 07 diplomacy now applies rival pressure to effective NPC standing without mutating saved reputation: Order of Ash/Cult of the Void and Cult of the Void/Ancient Guardians are rivals. Friendly/Allied rivals reduce standing; hostile rivals provide limited relief.

- Phase 09 dimension foundation: registered the Abyss (ID 71), Ashen Limit (ID 72) and Forgotten Kingdom (ID 73), with custom surface providers, single-biome providers, fog colors, functional gateway blocks with survival recipes and return travel, safe arrival placement, realm-specific chunk landmarks and ore deposits, initial realm spawn lists, weather cycles, corruption exposure, fog colors, cloud heights and day lengths. Custom terrain noise, natural portal complexes, quest unlocks, unique realm mobs/bosses and full realm structures remain planned.


### Latest implementation — NPC dialogue foundation
- Implemented localized dialogue GUI, server-authoritative choice handling, attribute-gated insight responses, profession lore, quest/trade options and persistent story memory flags.
- PlayerData schema advanced to version 7; prior data versions continue to load through the existing migration path.
- Added dialogue protocol and documentation. Build/runtime validation is intentionally deferred until the larger coding batch is complete.
- Added `SystemNarratorProvider`, which routes NPC dialogue openings through Minecraft 1.12.2 `NarratorChatListener` on the client; controlled by `enableNpcNarration` (default true), with no bundled TTS engine or cloud dependency. Narrator mode and host speech backend remain user/system controlled.
