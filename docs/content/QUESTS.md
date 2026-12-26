# Quests and settlement contracts

This page describes the currently implemented repeat-proof settlement questlines for Minecraft 1.12.2.

All three contracts use stable IDs and the same persisted state model:

| State | Meaning |
|---:|---|
| 0 | Not discovered |
| 1 | Accepted; objective is active |
| 2 | Completed for the original one-stage contracts; second stage for the new faction chains |
| 3 | Completed; reward has already been claimed (multi-stage chains) |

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

## Void Pilgrimage

- **Quest ID:** void_pilgrimage
- **NPC:** Void Acolyte / Cult of the Void
- **Stage 1:** deliver 3 Gloom Shards.
- **Stage 2:** deliver 2 Ashen Cores.
- **Reward:** 2 Cleansing Tonics and +12 Cult of the Void reputation.

The acolyte treats the shards as a first key and the cores as the fuel for a controlled rite. Dialogue changes with faction standing and the current quest stage.

## Oath of Stone

- **Quest ID:** oath_of_stone
- **NPC:** Ancient Sentinel / Ancient Guardians
- **Stage 1:** deliver 4 Frost Crystals.
- **Stage 2:** deliver 2 Dark Alloy.
- **Reward:** 1 Ancient Seal and +12 Ancient Guardians reputation.

The sentinel tests whether the player can recover materials from hostile regions and the old craft traditions.

## Persistence and multiplayer rules

- Quest state is stored in the player's `PlayerData` capability and serialized to NBT.
- The server alone checks inventory requirements, removes objective items, completes the quest and grants its reward.
- The completion state is committed before the reward is delivered, preventing repeat claims.
- If the inventory cannot accept the reward, the remaining reward stack is dropped beside the player.
- All five quest states are included in the player-data synchronization packet and displayed by the Chronicle journal. The two faction chains distinguish their second stage from completion without changing state 2 for existing one-stage quests.
- Existing saves remain compatible: absent quest keys resolve to state 0.

## Faction access

Quest interaction is checked against the profession's faction standing. Hostile standing (-50 or lower) prevents new quest interactions until the player rebuilds reputation. Other standing levels retain normal quest access. See [FACTIONS.md](FACTIONS.md) for the full reputation and trade rules.

## Planned, not yet implemented

World-event triggers, quest markers and deeper faction diplomacy remain future work. The first reputation-aware faction dialogue and two multi-stage faction contracts are now implemented.
