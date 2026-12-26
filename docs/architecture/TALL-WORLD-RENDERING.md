# Tall World Rendering

Status: vanilla render pipeline is now extended in source through client Mixins; actual mesh compilation and runtime rendering remain unverified.

## Vanilla 1.12.2 surface

Forge Javadocs expose ViewFrustum(World, renderDistanceChunks, RenderGlobal, IRenderChunkFactory), a RenderChunk[] array and countChunksY. RenderChunk is a 16-block-high render unit in the vanilla pipeline. Vertical view-frustum construction and indexing are direct constraints, not merely a world-provider setting.

## Planned integration

- Keep all client references under a client-only package and load them only from the client proxy.
- TallViewFrustumMixin changes vanilla countChunksY from 16 to 24 only in dimensions 71–73; vanilla's existing RenderChunk allocation, indexing and update loops then use the expanded count.
- Recalculate section origin and index using shared TallWorldHeight conversions.
- Mark only affected sections dirty on block, neighbor and light changes.
- TallRenderGlobalMixin changes the fixed vertical render bound to the active dimension's build height. TileEntity render bounds and dispatcher visibility still need validation.
- Preserve frustum culling; do not force-render every section.
- On dimension change, rebuild the tall frustum and release old render resources.

## Required tests

Render at Y=0, 127, 255, 256, 319 and 383; move vertically while crossing section boundaries; place/remove blocks and TileEntities; test chunk borders and empty sections; compare frame time with a 16-section vanilla world. Dedicated-server class loading must not resolve client renderer classes.

## Outstanding

`TallBlockAccess` exposes the 0..383 logical block and light data through `IBlockAccess`, but it is not connected to `BlockRendererDispatcher`, `RenderGlobal` or a custom chunk mesh manager. No ViewFrustum/RenderChunk transformer or custom renderer exists. Upper blocks cannot currently be claimed visible.
