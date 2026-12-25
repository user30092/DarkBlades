# World generation foundation

## Biome registry

The first world-overhaul increment registers seven Forge 1.12.2 biomes: Dead Forest, Black Marsh, Ashen Wastes, Forgotten Plains, Cursed Mountains, Frostlands and Ancient Thicket.

Each biome has an independent registry name, climate profile, terrain profile, water tint and surface/filler states. Forge weighted biome pools are used by the standard 1.12.2 biome provider. Existing vanilla entries remain enabled during this incremental migration; this is not yet a full replacement biome provider.

## Current limitations

- The initial palette uses vanilla block states as temporary terrain materials. Dedicated DarkBlades blocks and textures are a separate increment.
- Custom tree generators, structures, region transitions and a custom WorldType are not yet implemented.
- Biome pool registration affects newly generated chunks/worlds; it does not rewrite existing chunks.
- Existing worlds are not silently converted. Test on a new world and retain backups.

## Acceptance checks

- All seven registry names resolve without duplicate registration.
- New chunks can select custom biomes through Forge biome pools.
- A fixed seed produces repeatable biome placement.
- Existing saved chunks remain untouched.
- Dedicated-server startup succeeds without loading client-only classes.
