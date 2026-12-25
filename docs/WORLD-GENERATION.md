# World generation

## Biome registry

The first world pass registers seven biomes and adds them to Forge's biome pools. This is an integration with the default 1.12.2 biome provider, not yet a custom world type or dimension provider. Existing chunks are not retroactively changed; create a new world to inspect biome distribution.

## Natural features — first pass

`DarkNaturalWorldGenerator` is registered once through `GameRegistry.registerWorldGenerator` and runs only on the server in the Overworld. It uses the world-generation random source and chunk coordinates, so feature placement is reproducible for a given seed and generation order.

| Biome | Initial natural features |
|---|---|
| Dead Forest | Bare, branching dead trees and sparse dead bushes |
| Ancient Thicket | Oak-like leafy trees with asymmetric branches |
| Black Marsh | Lower-density leafy trees |
| Ashen Wastes | Small cobblestone/mossy-cobblestone boulder clusters |
| Cursed Mountains | Small exposed-rock boulder clusters |
| Forgotten Plains | No dedicated feature pass yet |
| Frostlands | No dedicated feature pass yet |

The first pass deliberately uses vanilla block states as temporary materials. Custom logs, leaves, plants, rocks, block models and textures remain a later asset/block-registration task.

## Placement constraints

- Only Overworld server generation is modified.
- Each attempt checks the biome at the selected surface position.
- Trees require grass, dirt or mycelium ground and clear vertical space.
- Boulder placement requires stone, grass or dirt ground and only fills air.
- Leaf decay is disabled for generated canopy blocks.
- The generator does not edit already-generated chunks.

## Validation still required

CI compilation is necessary but does not prove correct in-game placement. Create fresh worlds with multiple seeds; inspect each biome, chunk edges, tree clearance, surface collisions, save/reload behavior and generation performance. Existing worlds will not gain features in already-generated chunks.
