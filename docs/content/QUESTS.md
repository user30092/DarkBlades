# Quests and settlement contracts

This page describes the currently implemented repeat-proof settlement questlines for Minecraft 1.12.2.

All three contracts use stable IDs and the same persisted state model:

| State | Meaning |
|---:|---|
| 0 | Not discovered |
| 1 | Accepted; objective is active |
| 2 | Completed; reward has already been claimed |

Sneak-interact with the matching profession NPC to accept, check progress, or turn in an active contract. Normal right-click remains the existing barter interaction.

## Last Rations

- **Quest ID:** `last_rations`
- **NPC:** Survivor / Trader
- **Objective:** deliver 8 Rotten Flesh.
- **Reward:** 4 Bread.
- **Faction:** +8 Last Humans reputation.

The survivor is trying to keep the remaining inhabitants fed. The contract is deliberately an early-game supply exchange and does not require rare materials.

## Tempered Edge

- **Quest ID:** `tempered_edge`
- **NPC:** Blacksmith
- **Objective:** deliver 6 Iron Ingots.
- **Reward:** 2 Dark Alloy.
- **Faction:** +8 Blacksmiths reputation.

The blacksmith reclaims usable iron to reinforce the settlement's equipment stores. Dark Alloy gives the player a meaningful first step toward Dark Forge equipment and repairs.

## Ashen Remnants

- **Quest ID:** `ashen_remnants`
- **NPC:** Ash Keeper
- **Objective:** deliver 3 Ashen Cores.
- **Reward:** 1 Ashen Ward Charm.
- **Faction:** +8 Order of Ash reputation.

The Ash Keeper uses the recovered cores in a protective rite.

## Persistence and multiplayer rules

- Quest state is stored in the player's `PlayerData` capability and serialized to NBT.
- The server alone checks inventory requirements, removes objective items, completes the quest and grants its reward.
- The completion state is committed before the reward is delivered, preventing repeat claims.
- If the inventory cannot accept the reward, the remaining reward stack is dropped beside the player.
- The three quest states are included in the player-data synchronization packet and displayed by the Chronicle journal.
- Existing saves remain compatible: absent quest keys resolve to state 0.

## Faction access

Quest interaction is checked against the profession's faction standing. Hostile standing (-50 or lower) prevents new quest interactions until the player rebuilds reputation. Other standing levels retain normal quest access. See [FACTIONS.md](FACTIONS.md) for the full reputation and trade rules.

## Planned, not yet implemented

Branching dialogue, multi-stage objectives, quest chains, world-event triggers, quest markers and deeper faction diplomacy are not part of this implementation yet.
