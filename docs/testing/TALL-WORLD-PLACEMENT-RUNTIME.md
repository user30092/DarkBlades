# Tall World block-placement runtime test

This is a focused runtime verification for the fixed 24-section (Y=0..383) engine. It does not change the world format or add a CubicChunks dependency.

## Required build

Use the artifact from the current successful CI run for the matching Forge line. Install the same DarkBlades build on the client and dedicated server when testing multiplayer.

## Test matrix

In each DarkBlades tall dimension (71, 72 and 73), test ordinary block placement at:
- Y=255 (vanilla boundary control)
- Y=256 (first block above the vanilla limit)
- Y=300 (middle of the extended range)
- Y=383 (top valid block)

Test both a single-player integrated server and a dedicated server. Use ordinary placeable blocks and a normal player interaction; a direct command or world-edit operation does not exercise the ItemBlock path.

## Expected diagnostic messages

The coremod should report successful target rewrites:
- `[DarkMixin] transformed net.minecraft.world.World`
- `[DarkMixin] transformed net.minecraft.world.chunk.Chunk`

At Y >= 256, the diagnostic path should include:
- `[TallWorldTrace] hook=World.setBlockState ... state=...` — emitted at the actual world mutation entry, not by ordinary block reads.
- `[TallWorldTrace] hook=World.isOutsideBuildHeight ... result=inside` — the build-height gate was reached and accepted the position.
- `[TallWorldTrace] hook=Chunk.setBlockState ... capability=true` — the custom chunk write path was reached and the capability exists.

The trace is intentionally emitted at most once per hook per logical side, not once per placement. The dedicated World.setBlockState trace is separate from the height-check trace, so ordinary high-Y block reads cannot consume the actual mutation-entry diagnostic.

## Interpreting failures

| Observed result | Next investigation |
|---|---|
| No World/Chunk transformation lines | Coremod bootstrap, transformer registration/order, or class-loading path |
| World transformed, but no World.setBlockState trace | The player interaction did not call World.setBlockState, or the targeted method transform was not reached; inspect ItemBlock and server interaction handling |
| World.setBlockState trace appears, but no height trace | Inspect the transformed method body and any alternate call path; the mutation entry was reached but the bounds gate was not observed |
| Height trace says `result=outside` at Y=256..383 | Dimension registration or bounds constants |
| Height trace is inside, but no Chunk write trace | World.setBlockState did not reach the expected Chunk overload, or Chunk transformation did not apply |
| Chunk trace says `capability=false` | Chunk capability attachment/lifecycle and event registration |
| Chunk trace says `capability=true`, but placement fails | Inspect the returned block state, TileEntity lifecycle, post-write World notifications, and server-side player interaction result |
| Client reaches Chunk write but server does not | Server-side dimension, capability, or packet/interaction path |

## What to attach to a bug report

Include:
1. Forge version and whether the test is integrated or dedicated server.
2. Dimension ID and exact target Y.
3. All `[DarkMixin]` lines.
4. All `[TallWorldTrace]` lines.
5. The complete server log excerpt around the placement attempt and any client-side error.

Do not remove the diagnostic lines until the root cause is confirmed. They are low-volume one-shot messages and can be removed or moved behind a debug setting after verification.
