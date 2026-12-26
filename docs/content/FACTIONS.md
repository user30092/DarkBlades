# Faction diplomacy

## Reputation scale

Each faction keeps an independent integer reputation value in the range -100..100. Values are mapped to five deterministic standing bands:

| Standing | Reputation | NPC / trade effect |
|---|---:|---|
| Hostile | -100 to -50 | Profession NPC refuses barter and new quest interaction. |
| Unfriendly | -49 to -20 | Barter costs one additional payment item. |
| Neutral | -19 to 24 | Standard barter prices and normal quest access. |
| Friendly | 25 to 59 | Barter costs one fewer payment item, never below one. |
| Allied | 60 to 100 | Barter costs two fewer payment items, never below one. |

The standing band is derived from reputation and is not separately persisted. Existing player saves therefore retain their current reputation without migration.

## Sources of reputation

- Completing a profession contract: +8 with that profession's faction.
- Completing a successful barter: +2 with that profession's faction.

Reputation is clamped to -100..100. It is not possible to gain standing with a faction by trading with a different profession.

## Current NPC mapping

| Profession | Faction |
|---|---|
| Survivor / Trader | Last Humans |
| Blacksmith | Blacksmiths |
| Ash Keeper | Order of Ash |

The Cult of the Void and Ancient Guardians already have independent reputation storage and journal display, but do not yet have settlement NPC professions or active diplomatic content.

## Offerings and anti-farming

Sneak-use while holding the matching offering donates one item to the NPC's faction. Each faction accepts at most one offering per in-game day per player. The donation day and per-faction mask are persisted in PlayerData (data version 6), so reconnecting or restarting does not reset the limit. Donations remain available at hostile standing as a slow reconciliation path; reputation still cannot exceed +100. At maximum reputation, the item is not consumed.

## Server authority

Trade prices, hostility checks, inventory validation, item removal, daily donation limits and reputation rewards are evaluated on the logical server. The Chronicle only displays the synchronized reputation and derives the same standing band locally for presentation.

## Planned extensions

This is the first functional diplomacy layer, not the final faction simulation. Faction-vs-faction relations, regional control, patrols, guards, attack-on-sight behavior, reputation decay, bribes, gifts, faction-specific shops and branching dialogue remain future work.
