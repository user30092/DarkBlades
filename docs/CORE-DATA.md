# Core persistent data

## Player state

Player progression is attached through a Forge Capability named PlayerData. The server owns persisted values; the client receives a compact snapshot for presentation. The NBT schema is versioned. Malformed numeric values are clamped, missing fields use defaults, and unknown future schema versions are not reinterpreted.

## Shared world state

WorldData extends WorldSavedData and stores save-wide state in the overworld MapStorage. All dimensions resolve the same object, avoiding divergent copies of global corruption and world flags.

Initial schema:
- GlobalCorruption: bounded 0–100 world-wide value.
- Flags: boolean story/world switches; keys are limited to 64 characters.

Call WorldData.get(world) from logical-server code only. It returns null on client worlds or when no server/overworld is available. Mutations call markDirty() only when a value changes.

## Networking thread rule

Forge SimpleNetworkWrapper message handlers may execute off the main game thread. The client proxy schedules player access with Minecraft.addScheduledTask. Common network code must not directly reference client-only classes.

## Runtime acceptance checks still required

1. Save, stop, restart, and verify player values and world flags persist.
2. Change dimensions and verify every dimension reads the same world-state values.
3. Verify a client cannot mutate WorldData directly.
4. Verify player sync works after login, respawn, and dimension change without off-thread access.
5. Launch a dedicated server to detect accidental client class loading.
