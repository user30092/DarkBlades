# World Art Direction

## Visual identity
DarkBlades uses restrained, readable 16x16 pixel textures. Materials should feel weathered and grounded rather than glossy or brightly saturated. Large shapes and value contrast matter more than dense noise.

## Terrain palette
| Material | Palette direction | Surface character |
|---|---|---|
| Dead Soil | umber, charcoal, muted ochre | dry, cracked, root-stained earth |
| Marsh Mud | deep green, peat brown, near-black | damp, organic, uneven mud |
| Ashstone | warm grey, soot, dusty brown | porous volcanic rock |
| Froststone | cold blue-grey, pale ice | hard frozen mineral |
| Darkstone | charcoal, muted violet, restrained crimson | dense cursed rock |

## Texture constraints
- Terrain tiles are 16x16 and must tile on all edges.
- Use a small palette per material; avoid random single-pixel noise as the primary detail.
- Keep the top-level silhouette readable at normal gameplay distance.
- Block and inventory models must reference the same material texture.
- Do not use extracted Minecraft textures as the basis for original DarkBlades materials.
- New plant, structure and UI textures should follow the same restrained palette and pixel scale.

## Current asset scope
The five native terrain blocks have original 16x16 texture files and matching block/item model references. These are first-pass procedural pixel textures; they still need a hand-authored polish pass. Vegetation, structure, creature and UI art remain future work.
