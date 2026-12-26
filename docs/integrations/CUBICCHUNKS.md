# Legacy CubicChunks integration (retired)

**CubicChunks is no longer a DarkBlades runtime dependency.** The Forge `@Mod` metadata and `mcmod.info` no longer declare it. DarkBlades development now targets its own native Tall World engine exclusively.

This file is retained only as historical migration context. Do not install CubicChunks or apply the configuration below for new DarkBlades development worlds.

## Current native-engine status

- Target: Minecraft 1.12.2 / Forge 14.23.5.2861.
- DarkBlades realms: dimension IDs 71–73; intended block range Y=0..383 (384 blocks), 24 sections.
- Implemented: logical 24-section capability storage, NBT codec/persistence hook, initial terrain writes, custom chunk snapshot/delta transport, logical light propagation and unit tests.
- Not yet implemented: replacing vanilla Chunk storage and APIs, complete world bounds, collision/physics, TileEntity lifecycle, vanilla light integration, full client rendering/frustum, tall-aware network section protocol, and end-to-end save/reload validation.

**Consequently, removing the dependency does not mean the native engine is complete.** The current tall layer is parallel to vanilla Chunk storage and cannot yet provide a fully playable 384-block world. Continue implementation against [Phase 10](../phase/PHASE-10-TALL-WORLD-ENGINE.md) and [Tall World architecture](../architecture/TALL-WORLD-ENGINE.md).

## Existing saves

No automatic migration is provided between CubicChunks world storage and the native DarkBlades capability format. Keep backups. Do not open an important CubicChunks save with the native engine and assume data above vanilla height will be preserved.
