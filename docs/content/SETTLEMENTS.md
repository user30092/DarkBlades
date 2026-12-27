# Settlement life and resident schedules

Settlement residents have persistent home/work anchors. Their schedule is evaluated from world time on the server and selected by profession.

| Profession | Work window | Daily behavior |
|---|---:|---|
| Trader | 1000–13999 | Opens late morning and remains at the market into the evening |
| Blacksmith | 0–11999 | Works through daylight |
| Ash Keeper | 2000–9999 | Keeps shorter daytime hours |
| Void Acolyte | 6000–17999 | Works from midday into the night |
| Ancient Sentinel | 12000–23999 | Keeps the night watch |

Windows use the 24000-tick day; start is inclusive and end is exclusive. Outside the work window residents return to their saved home anchor. Day normalization uses floor-modulo, so schedules repeat deterministically.

The AI uses the resident's saved anchors and navigator. Failed routes are retried after a delay; the schedule does not teleport residents or force-load chunks. Existing NPCs without saved routine anchors retain free-wander behavior.

Automated tests cover profession boundaries, day rollover, null/default compatibility and negative timestamps. Pathfinding, unloaded-chunk behavior, and save/reload continuity still require in-game verification.


## Regional profession distribution

Generated hamlet residents are selected from a weighted, deterministic table rather than uniformly from all professions. Forgotten Plains favor traders and blacksmiths; Ancient Thicket favors Ash Keepers, Void Acolytes and Ancient Sentinels. A seeded world-generation roll selects the profession, and the pure selection function is covered by boundary and wraparound tests.


Generated residents also receive profession-specific home and work anchors: the west hut serves as a resident home or acolyte workplace, the east and southern huts are assigned to craft/keeper routines, and the central plaza is used as the market or watch point. The AI follows these anchors using normal navigation; actual reachability through the generated hut openings remains an in-game acceptance check.


## Stable unique settlement names

Generated settlements now receive a unique display name within their dimension. If a deterministic regional name is already in use, a numeric suffix is added without changing the generated settlement's coordinates or discovery state. Existing saved maps are normalized during load so legacy duplicate names are resolved in registry order; identically named settlements in different dimensions remain independent. Case-insensitive comparisons prevent visual duplicates that differ only by capitalization.


## Daily resident trade stock

Trader and Ash Keeper residents now keep a small, resident-specific stock ledger for their repeatable consumable exchanges. Traders can complete up to eight ration exchanges per world day; Ash Keepers can complete up to four tonic exchanges per world day. The quota is shared by every player trading with that resident, persists in the resident's entity NBT, and refreshes when the world day changes. The stock is consumed only after the server has validated the player's faction standing and payment inventory. Other professions are not affected by this ledger. Automated tests cover quota boundaries, independent professions, daily restock, NBT persistence and malformed saved values; multiplayer and save/reload behavior still need in-game verification.
