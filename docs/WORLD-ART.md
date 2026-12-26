# World Art Direction

## Visual identity
DarkBlades uses restrained, readable 16x16 pixel textures. Materials should feel weathered and grounded rather than glossy or brightly saturated. Large shapes and value contrast matter more than dense noise.

## Terrain palette
| Material | Palette direction | Surface character |
|---|---|---|
| Dead Soil | umber, charcoal, muted ochre | dry, cracked, root-stained earth |
| Rootbound Soil | dark umber, olive, muted gold | compact soil crossed by old roots |
| Marsh Mud / Marshstone | peat brown, deep green, grey | wet, layered, mineral-rich bog |
| Ashstone | warm grey, soot, dusty brown | porous volcanic rock |
| Froststone | cold blue-grey, pale ice | hard frozen mineral |
| Darkstone | charcoal, muted violet, restrained crimson | dense cursed rock |
| Ancient Stone | weathered grey, faded bronze | precise, monumental masonry |
| Ruin Brick | brown-grey, moss and cracks | abandoned human construction |
| Corrupted Stone | charcoal, muted violet and restrained magenta | stone altered by corruption |

## Texture constraints
- Terrain tiles are 16x16 and must tile on all edges.
- Use a small palette per material; avoid random single-pixel noise as the primary detail.
- Keep the top-level silhouette readable at normal gameplay distance.
- Block and inventory models must reference the same material texture.
- Do not use extracted Minecraft textures as the basis for original DarkBlades materials.
- New plant, structure and UI textures should follow the same restrained palette and pixel scale.

## Current asset scope
The original terrain palette now includes biome ground, processed masonry, ancient stone and corruption-marked stone. New blocks use dedicated 16x16 PNG textures and matching block/item model references. These are first-pass pixel assets and still need an in-game visual polish pass. Vegetation, structure-specific props and UI art remain future work.
