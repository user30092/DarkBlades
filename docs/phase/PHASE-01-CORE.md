# Phase 01 — Core Systems

**Goal:** complete the reusable infrastructure for player/world state, networking, configuration, and persistence before content systems depend on it.

## Player data
- [x] Server-owned player Capability with versioned NBT.
- [x] Five base attributes and corruption value.
- [x] Stamina and mana pools with attribute-derived maximums.
- [x] Server-side stamina drain while sprinting and timed resource regeneration.
- [x] Experience, levels, and skill-point awards.
- [x] Version 1 to version 2 NBT migration defaults.
- [x] Client snapshot synchronization on login, respawn, dimension change, and periodic resource updates.
- [ ] Runtime verification of save/reload, death, and multiplayer synchronization.
- [ ] Gameplay consumers for stamina/mana and skill allocation UI.

## World data
- [x] Versioned WorldSavedData shared through overworld storage.
- [x] Global corruption value and persistent world flags.
- [ ] Runtime save/reload and cross-dimension verification.

## Networking and lifecycle
- [x] Client-only player mutation is scheduled on the client thread.
- [x] Server-side resource updates; client packets are snapshots only.
- [ ] Dedicated-server launch and malformed-packet tests.

## Acceptance criteria
1. Player data survives reconnect and respawn.
2. Version 1 player NBT loads with safe defaults for new fields.
3. Sprinting consumes stamina; standing/walking restores it.
4. Mana regenerates on the server and cannot be client-authored.
5. Level-ups award skill points without integer overflow.
6. All dimensions share one world-state record.
7. Dedicated server starts without loading client-only classes.

A compile passing in CI is necessary but does not replace runtime acceptance testing.
