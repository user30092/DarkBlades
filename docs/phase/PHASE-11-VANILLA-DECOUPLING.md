# Phase 11 — Standalone Game Identity & Vanilla Decoupling

**Goal:** evolve DarkBlades from a content-heavy mod into a coherent standalone dark-fantasy block-world RPG while retaining Minecraft 1.12.2 as the technical runtime.

**Product contract:** `docs/architecture/GAME-IDENTITY.md`.

## Explicitly retained
- Vanilla player inventory GUI, hotbar, slot interaction, item stacks, and equipment slots.
- Core block-world mechanics: placing/breaking, collision, containers, chunk/world persistence, networking, and entity ticking.
- Minecraft/Forge runtime and compatibility infrastructure.

## Work packages

### 11.1 Identity and documentation
- [x] Record standalone-game direction and retained/replaced boundaries.
- [x] Record explicit decision to retain vanilla inventory GUI and hotbar.
- [ ] Align README and all phase docs with the new product contract.
- [ ] Audit every direct dependency on vanilla content and classify it as engine, retained mechanic, temporary compatibility dependency, or content to replace.

### 11.2 Authored content presentation
- [x] Add a dedicated DarkBlades creative tab.
- [x] Move existing DarkBlades items, weapons, armor, blocks, and stations into that tab.
- [ ] Add consistent categories and complete localization for the authored catalogue.
- [ ] Verify tab icon, registry order, and client creative inventory at runtime.

### 11.3 World isolation
- [ ] Audit biome spawn lists and ensure only DarkBlades-authored ecology appears in the DarkBlades preset.
- [ ] Ensure vanilla structures and village generation are absent from fresh DarkBlades worlds unless explicitly integrated as DarkBlades content.
- [ ] Replace remaining vanilla terrain palette and vegetation dependencies where needed.
- [ ] Verify all DarkBlades realms have deliberate biome, structure, and spawn configuration.

### 11.4 Progression decoupling
- [ ] Replace vanilla ingredients in core recipes, NPC trades, and quests with authored materials.
- [ ] Add authored early-game gathering, food, processing, and tool progression.
- [ ] Audit mob drops and loot tables for vanilla progression dependencies.
- [ ] Ensure the critical progression path can be completed without unrelated vanilla resources.

### 11.5 Save and compatibility policy
- [ ] Preserve old registry IDs and loadability.
- [ ] Add versioned migration for any content that must be replaced.
- [ ] Verify existing player inventories, containers, and world saves survive upgrades.

### 11.6 Completion and validation
- [ ] Fresh-world gameplay pass from spawn through first settlement and first realm gate.
- [ ] Multiplayer and dedicated-server validation.
- [ ] Full build/test pass after the implementation package.
- [ ] Runtime acceptance checklist and release notes.

## Current implementation note
The first code package only establishes a dedicated creative category for existing DarkBlades content. It does **not** yet remove vanilla mobs, structures, recipes, items, or blocks. Those changes are intentionally staged behind the dependency audit and save-compatibility work.
