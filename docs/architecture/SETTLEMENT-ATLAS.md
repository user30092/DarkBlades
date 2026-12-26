# Settlement Atlas

## Purpose

The Settlement Atlas is a persistent, server-authoritative record of DarkBlades-generated hamlets. It is opened with **M** and shows the player's position, discovered hamlets, stable settlement names and coordinates.

## Registration and naming

- A hamlet is registered only after its structure generation has passed site validation and the generator has placed the hamlet.
- Compatibility only: already-existing villages are indexed from the world's `VillageCollection` (for old saves or third-party worlds); each village center becomes an atlas entry. New DarkBlades preset worlds disable vanilla map-feature structure generation, so this is not a source of new vanilla villages. The scan is throttled per world to once every 100 world ticks, and annihilated villages are ignored.
- DarkBlades-generated hamlets and vanilla villages use different region-aware name pools, while the seed/coordinate-derived random seed keeps each generated name stable.
- The record stores dimension, center X/Z, generated name, region key and discovery state.
- Names are derived from world seed and settlement coordinates, so they remain stable across reloads and do not depend on the order in which chunks are explored.
- Registration and discovery data are stored in `dark_settlement_map` in the overworld `MapStorage`, shared by dimensions.

## Discovery

- Server-side player tick processing checks proximity once every 20 ticks.
- Entering a 96-block radius of an uncharted settlement discovers it.
- When a settlement is discovered, all already registered settlements in the same dimension within 768 blocks of its center are charted at the same time.
- Newly generated nearby settlements become visible when the player discovers one of them or approaches them later.
- Discovery is permanent and saved; leaving the area or restarting the world does not remove a marker.

## Client and network

- Pressing **M** opens the non-pausing atlas and requests a snapshot from the server.
- The server sends only discovered settlements in the player's current dimension.
- Snapshots are limited to 256 nearest entries within 4096 blocks to keep network payloads and rendering bounded.
- The client renders a schematic parchment map centered on the player's current X/Z, gold settlement markers, and a nearest-first name/region/coordinate list.
- The map supports mouse-wheel zoom and left-button drag panning. Zoom is clamped to a bounded range, and panning changes only the client view center; it never changes discovery state or server data.
- Atlas UI strings and known biome/settlement region labels are localized in English and Russian.
- The client never decides discovery state and cannot submit arbitrary settlement coordinates.

## Current scope and follow-up

- The registry covers DarkBlades-generated hamlets and, for backwards compatibility, pre-existing vanilla villages known to Minecraft's `VillageCollection`. The DarkBlades world preset does not generate new vanilla villages. Third-party village generators that do not register with the vanilla village system are not automatically indexed.
- The existing generator creates small abandoned hamlets in Forgotten Plains and Ancient Thicket, so those are the initial map entries.
- Planned extensions: register additional DarkBlades settlement types through a shared structure-registration API, add settlement categories/condition states, index supported third-party settlements through explicit adapters, and allow map selection to open detailed settlement records.
- Runtime acceptance still requires a new world, generation of at least two nearby hamlets, proximity discovery, relog/restart persistence, and dedicated-server synchronization.