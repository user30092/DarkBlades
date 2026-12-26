# Faction diplomacy

## Reputation and standing

Each faction stores an independent reputation value from -100 to +100. The Chronicle displays that raw value, while NPC reactions use an effective standing derived from both reputation and faction rivalries.

| Standing | Reputation |
|---|---:|
| Hostile | -100 to -50 |
| Unfriendly | -49 to -20 |
| Neutral | -19 to 24 |
| Friendly | 25 to 59 |
| Allied | 60 to 100 |

## Faction relations

Faction relations are world-lore rules, not player reputation values. They are defined centrally in `DarkFactionRelations` and do not require save migration.

| Faction | Rival factions |
|---|---|
| Order of Ash | Cult of the Void |
| Cult of the Void | Order of Ash; Ancient Guardians |
| Ancient Guardians | Cult of the Void |
| Blacksmiths | — |
| Last Humans | — |

A player's standing with a faction is adjusted by their reputation with its rivals:
- A rival at Friendly standing reduces the target faction's effective standing by one tier.
- A rival at Allied standing reduces it by two tiers.
- A rival at Hostile standing improves it by one tier (a shared enemy can open a path to cooperation).
- Multiple rival pressures stack, but the result is clamped to the five available tiers.

Raw reputation is never changed by this calculation. It remains independently persisted and visible in the Chronicle. This makes diplomatic consequences reversible: changing relations with a rival changes the effective response without rewriting past actions.

## NPC consequences

| Profession | Faction |
|---|---|
| Survivor / Trader | Last Humans |
| Blacksmith | Blacksmiths |
| Ash Keeper | Order of Ash |
| Void Acolyte | Cult of the Void |
| Ancient Sentinel | Ancient Guardians |

Effective standing controls hostile refusal, barter prices and reputation-sensitive dialogue. Hostile standing blocks barter and quest interactions; Unfriendly adds one payment item; Friendly reduces cost by one; Allied reduces cost by two (minimum one).

## Reputation sources

- Completing a one-stage profession contract: +8 with its faction.
- Completing either stage chain: +12 with its faction, awarded only on final completion.
- Successful barter: +2 with its faction.
- Profession offerings: one matching offering per faction per in-game day, with the daily limit persisted in PlayerData.

Reputation is clamped to -100..100. Offerings remain a slow reconciliation path even at hostile standing. At maximum raw reputation, the offering is not consumed.

## Server authority and persistence

Raw reputation, quest state, donation limits, inventory checks and rewards are server-authoritative and stored in PlayerData. Effective standing is a deterministic derived value; it is not separately persisted or synchronized. The Chronicle derives it from the synchronized raw reputation snapshot.

## Planned extensions

Regional faction control, patrols, guards, attack-on-sight behavior, reputation decay, faction shops and full selectable branching dialogue remain future work.
