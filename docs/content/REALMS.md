# DarkBlades Realms

## Realm identity

| Realm | Dimension ID | Biome | Identity |
|---|---:|---|---|
| Бездонье / Abyss | 71 | abyssal_reach | A corrupted, fractured frontier tied to the Veil and the spread of corruption. |
| Пепельный предел / Ashen Limit | 72 | ashen_limit | A scorched remnant of the ancient catastrophe. |
| Забытое царство / Forgotten Kingdom | 73 | forgotten_kingdom | The remains of a lost civilization and its old guardians. |

## Current implementation

- Each realm has a registered DimensionType and dedicated WorldProvider.
- Each provider assigns a dedicated BiomeProviderSingle, uses a realm-specific fog color and returns players to the Overworld on death.
- Three gateway blocks provide direct dimension travel. The gateway transfer uses a dedicated teleporter that finds a solid landing surface, checks headroom and clears movement/fall state.
- Realm feature generation is restricted to the owning chunk. It adds Abyss monolith clusters, Ashen Bastion remnants and Forgotten Kingdom courts, plus deposits of Gloom Ore, Ashen Ore and Frost Crystal Ore.
- Initial creature ecology is registered: Ashlings appear in the Abyss and Ashen Limit; Scavengers appear in the Forgotten Kingdom.
- Realm biomes and gateway names have English and Russian localization.
- Dimension IDs are fixed to keep world save-folder identities stable. If another mod already occupies one of these IDs, DarkBlades currently stops with an explicit error. Do not silently remap IDs in an existing world.

## Current terrain baseline

The first pass uses Minecraft's surface chunk generator with a realm-specific single biome, surface palette, fog and post-generation features. This is infrastructure for travel and content iteration, not the final terrain design. The realms still need dedicated noise-based terrain, cave systems, biome variation, structures, native flora, creature ecology, weather and sky presentation.

## Access and progression status

Gateway blocks currently have no survival recipe and are available through the creative inventory. Natural portal complexes, activation requirements, quest unlocks, return-gate placement and the progression connecting the three realms are not implemented yet. These must be designed as part of the next Phase 09 implementation batch rather than treated as complete.

## Acceptance checklist

- [ ] Dedicated server starts with all three dimension registrations.
- [ ] A player can travel through each gateway and return without losing inventory or player capability data.
- [ ] Landing search always finds safe terrain and does not place players inside blocks or liquids.
- [ ] Each realm generates only its own features and deposits.
- [ ] Save/reload preserves each realm's chunks and dimension identity.
- [ ] Fixed dimension IDs are checked against the supported modpack.
- [ ] Dedicated terrain, caves, structures, creatures, weather and progression are completed.
