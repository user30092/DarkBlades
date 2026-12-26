# DarkBlades Realms

## Realm identity

| Realm | Dimension ID | Biome | Identity |
|---|---:|---|---|
| Бездонье / Abyss | 71 | abyssal_reach | A corrupted, fractured frontier tied to the Veil and the spread of corruption. |
| Пепельный предел / Ashen Limit | 72 | ashen_limit | A scorched remnant of the ancient catastrophe. |
| Забытое царство / Forgotten Kingdom | 73 | forgotten_kingdom | The remains of a lost civilization and its old guardians. |

## Current implementation

- Each realm has a registered DimensionType and dedicated WorldProvider.
- Each provider assigns a dedicated BiomeProviderSingle, uses a realm-specific fog color, cloud height and day length, and returns players to the Overworld on death.
- Three gateway blocks provide direct dimension travel. The gateway transfer uses a dedicated teleporter that finds a solid landing surface, checks headroom and clears movement/fall state.
- Realm feature generation is restricted to the owning chunk. It adds Abyss monolith clusters, Ashen Bastion remnants and Forgotten Kingdom courts, plus deposits of Gloom Ore, Ashen Ore and Frost Crystal Ore.
- Initial creature ecology is registered: Ashlings appear in the Abyss and Ashen Limit; Scavengers appear in the Forgotten Kingdom.
- The persistent regional weather service now advances realm-specific cycles: fog/heavy rain in the Abyss, ashfall/fog in the Ashen Limit, and fog/rain in the Forgotten Kingdom. Corruption exposure also differs by realm.
- Realm biomes and gateway names have English and Russian localization.
- Survival recipes are available: Corrupted Stone + Gloom Shard for the Abyss gate; Ashstone Bricks + Ashen Core for the Ashen gate; Ancient Stone Bricks + Ancient Seal for the Forgotten gate.
- Dimension IDs are fixed to keep world save-folder identities stable. If another mod already occupies one of these IDs, DarkBlades currently stops with an explicit error. Do not silently remap IDs in an existing world.

## Current terrain baseline

The first pass uses Minecraft's surface chunk generator with a realm-specific single biome, surface palette, fog and post-generation features. This is infrastructure for travel and content iteration, not the final terrain design. The realms still need dedicated noise-based terrain, cave systems, biome variation, structures, native flora, creature ecology, expanded weather, creature ecology and sky presentation.

## Access and progression status

Gateway blocks can be crafted and are also available through the creative inventory. Right-clicking a gateway enters its realm; using that same gateway block in the realm returns the player to the Overworld. Natural portal complexes, quest unlocks, realm-to-realm progression and automatic return-gate placement are not implemented yet. The gate recipes are an initial access path, not the final story progression.

## Acceptance checklist

- [ ] Dedicated server starts with all three dimension registrations.
- [ ] A player can travel through each gateway and return without losing inventory or player capability data.
- [ ] Landing search always finds safe terrain and does not place players inside blocks or liquids.
- [ ] Each realm generates only its own features and deposits.
- [ ] Save/reload preserves each realm's chunks and dimension identity.
- [ ] Fixed dimension IDs are checked against the supported modpack.
- [ ] Dedicated terrain, caves, structures, creatures, weather and progression are completed.


Gateway arrival placement searches near the source X/Z coordinates for a solid landing column with three blocks of headroom. The search is bounded to 64 blocks and falls back to the destination spawn column if no nearby safe column is found.
