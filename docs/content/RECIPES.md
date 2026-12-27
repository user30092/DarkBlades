# Recipes

DarkBlades keeps Minecraft's familiar 3×3 crafting grid and recipe interaction, but the current authored progression uses DarkBlades registry items and blocks as ingredients.

## Gathering progression

1. **Rootbound tier:** Rootbound Log → Rootbound Planks; Rootbound Leaves → Rootbound Fiber; Planks + Fiber → Rootbound Shafts; Shafts/Planks → Rootbound Pickaxe, Axe and Shovel.
2. **Ashen tier:** Ashen Ore Chunks + Rootbound Shafts → Ashen Pickaxe, Axe and Shovel.
3. **Dark Alloy tier:** Ashen Ore Chunks + Frost Crystals + Gloom Shards → Dark Alloy; Dark Alloy + Rootbound Shafts → Dark Alloy Pickaxe, Axe and Shovel.

The corresponding JSON recipes are in `src/main/resources/assets/dark/recipes/`. The resource test checks every authored recipe ingredient starts with `dark:`.

## Equipment and relic recipes

- **Dark Alloy armor:** four shaped recipes, all using Dark Alloy.
- **Oathbreaker:** Gloom Shards, Ancient Seals and Dark Alloy.
- **Ward Charm:** Gloom Shards, Dark Alloy and Ashen Cores.
- **Darkforge Blade:** Dark Alloy, Ancient Seal and Gloom Shard.
- **Cleansing Tonic:** Ashen Core, Frost Crystal and Gloom Shard.
- **Scavenger Knife:** Ashen Ore Chunk and Rootbound Soil.
- **Rusted Sword, Heavy Cleaver:** see their individual JSON files for exact layouts.

## Dark Forge

Dark Forge retains the familiar 3×3 crafting interface. Right-click it while holding a damaged DarkBlades weapon, gathering tool, or Dark Alloy armor piece. One Dark Alloy is consumed and up to 25% of maximum durability is restored. The action is server-authoritative; vanilla equipment and unrelated mod items are not accepted.

## Canonical source

JSON recipe files are authoritative. This document is a readable progression overview and must be updated whenever recipe ingredients or output counts change.
