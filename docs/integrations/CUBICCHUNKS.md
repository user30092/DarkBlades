# CubicChunks technical reference (not a runtime dependency)

CubicChunks is retired as a DarkBlades runtime dependency. It is now used only as a technical reference and a source of selectively reusable implementation patterns for the native Tall World Engine.

## DarkBlades target

- Minecraft 1.12.2 / Forge 14.23.5.2859.
- Dimensions 71–73.
- Fixed range Y=0..383, exactly 24 sections.
- Own TallChunkData storage and own network/persistence schema.
- No CubicChunks mod dependency, cube provider, infinite-height semantics or cube save format.

## Upstream review

Repository: https://github.com/OpenCubicChunks/CubicChunks
Reference branch: MC_1.12
Reviewed commit: f002581b58cbba7d27ad2d9f84e9bec6d353ceca
Main project license: MIT. See upstream license.txt and NOTICE.md.

The most useful upstream engineering patterns are Mixin-based vanilla integration, dimension-gated world-height behavior, Chunk facade routing, entity/TileEntity lifecycle handling, lighting propagation, vertical render-section indexing and packet ordering. The native engine adapts these ideas to a fixed 24-section model rather than importing CubicChunks' cube/column architecture.

See the detailed reference and implementation notes in ../architecture/TALL-WORLD-CUBICCHUNKS-REFERENCE.md.

## Licensing

No CubicChunks source code is copied into DarkBlades by this reference integration. If source code is copied or substantially adapted later, preserve the applicable MIT copyright and permission notice, record the upstream file path, and retain separate notices for components with their own licenses. Do not copy the Forge-derived asynchronous chunk I/O component under LGPL-2.1 without a separate license review.

## Current status

The Mixin bridge has been implemented in source, but it has not yet been built or launched. Mixin AP/refmap generation, all injection points, client rendering, dedicated-server startup, TileEntity lifecycle and multiplayer persistence remain unverified. Keep the engine experimental until the acceptance checklist passes.
