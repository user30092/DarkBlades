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
| Forgotten Plains | Reserved for roads, ruins and open-landmark generation |
| Frostlands | No dedicated feature pass yet |

## Structures — first pass

`DarkRuinWorldGenerator` adds rare, small stone ruins to Dead Forest, Forgotten Plains and Ancient Thicket.

- One deterministic candidate is evaluated per generated chunk; the placement roll is intentionally low.
- The full 7×7 footprint is checked for biome continuity, near-level terrain, valid ground and clear vertical space before any blocks are changed.
- Ruins contain a broken stone floor, a central marker, uneven corner pillars and interrupted low walls.
- The structure is kept inside its candidate chunk footprint; it does not place blocks into neighboring chunks.
- Loot, spawners, larger buildings, structure templates and configurable spacing are not implemented yet.

## Placement constraints

- Only Overworld server generation is modified.
- Each attempt checks the biome at the selected surface position.
- Trees require grass, dirt or mycelium ground and clear vertical space.
- Boulder placement requires stone, grass or dirt ground and only fills air.
- Leaf decay is disabled for generated canopy blocks.
- Ruin placement validates its complete footprint before writing.
- The generators do not edit already-generated chunks.

## Validation still required

CI compilation is necessary but does not prove correct in-game placement. Create fresh worlds with multiple seeds; inspect each biome, chunk edges, tree clearance, surface collisions, ruin spacing, save/reload behavior and generation performance. Existing worlds will not gain features in already-generated chunks.
