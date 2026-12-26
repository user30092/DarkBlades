# Changelog

## 0.1.2 — 2026-12-26

### Changed
- Embed the Mixin 0.8.5 runtime in the DarkBlades distributable JAR.
- Restore a Forge-discovered loading plugin that initializes Mixin before mixin application.
- Remove the separate MixinBootstrap installation requirement.
- Keep Mixin configuration discovery in the JAR manifest and omit legacy TweakClass/TweakOrder attributes.

### Notes
- Requires Minecraft 1.12.2, Forge 14.23.5.2859 and Java 8.
- This packaging change requires a clean Forge launch test; successful compilation alone does not establish runtime compatibility.
- The native Tall World engine remains experimental.

## 0.1.1 — 2026-12-26

### Fixed
- Removed the embedded Mixin runtime and early custom coremod bootstrap that failed during Forge 1.12.2 startup.
- Switched the runtime integration to the separate MixinBootstrap 1.1.1 mod, with Mixin configuration discovered through the manifest.
- Removed obsolete bundled-coremod metadata and updated runtime installation instructions.

### Notes
- Requires Minecraft 1.12.2, Forge 14.23.5.2859, Java 8 and MixinBootstrap 1.1.1.
- The native Tall World engine remains experimental; a successful build does not establish in-game compatibility or full 384-block world behavior.
