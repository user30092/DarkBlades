# Settlement Atlas

## Purpose

The Settlement Atlas is a persistent, server-authoritative record of DarkBlades-generated hamlets. It is opened with **M** and shows the player's position, discovered hamlets, stable settlement names and coordinates.

## Registration and naming

- A hamlet is registered only after its structure generation has passed site validation and the generator has placed the hamlet.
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
- The client renders a schematic parchment map centered on the player's current X/Z, gold settlement markers, and a nearest-first name/coordinate list.
- The client never decides discovery state and cannot submit arbitrary settlement coordinates.

## Current scope and follow-up

- The current registry covers DarkBlades-generated hamlets created by `DarkSettlementWorldGenerator`; vanilla village structures and third-party village generators are not yet indexed.
- The existing generator creates small abandoned hamlets in Forgotten Plains and Ancient Thicket, so those are the initial map entries.
- Planned extensions: register additional DarkBlades settlement types through a shared structure-registration API, add settlement categories/condition states, and allow map selection to open detailed settlement records.
- Runtime acceptance still requires a new world, generation of at least two nearby hamlets, proximity discovery, relog/restart persistence, and dedicated-server synchronization.