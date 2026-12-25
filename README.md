# DarkBlades

Dark fantasy sandbox/RPG total conversion for **Minecraft Java 1.12.2**.

## Target toolchain

- Minecraft: 1.12.2
- Forge: 14.23.5.2861
- Java: 8
- ForgeGradle: 3.x (UserDev 3 compatible)
- Gradle: 5.6.4
- Mod ID: `dark`
- Main package: `com.darkworld`

## Build

Install a full JDK 8 and Gradle 5.6.4, then run:

```bash
gradle clean build
```

The distributable JAR is written to `build/libs/`.

For development, generate/run the client or server configurations with:

```bash
gradle genIntellijRuns
gradle runClient
gradle runServer
```

Forge 1.12.2's current Maven artifacts use the UserDev 3 format. ForgeGradle 2.3 expects the older `-userdev.jar` artifact and cannot consume those artifacts; this project therefore uses ForgeGradle 3.x and the matching Gradle 5.6.4 toolchain.

## Current implementation

The initial foundation includes the Forge entry point, sided proxies, configuration bootstrap, player-data capability, NBT persistence, and server-to-client state synchronization. Gameplay systems are added incrementally according to [the phase plan](docs/phase/README.md).

## Project rules

- Server-authoritative gameplay and packet validation.
- Client-only rendering/UI code stays out of dedicated-server class loading.
- Persistent data is versioned and migrated explicitly.
- Original DarkBlades assets only; do not assume Minecraft-derived assets are available for redistribution.
