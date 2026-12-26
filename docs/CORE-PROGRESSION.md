# Core progression API

`PlayerProgressionService` is the server-authoritative entry point for systems that grant XP or allocate an attribute point.

- `awardExperience(EntityPlayer, int)` rejects client-side calls, non-server players, invalid amounts and missing capabilities. It synchronizes only when progression changes.
- `upgradeAttribute(EntityPlayer, PlayerAttribute)` validates the server player, available skill points and the per-attribute cap (1000), then synchronizes the updated snapshot.
- `PlayerAttribute` uses stable enum identifiers rather than client-provided strings.
- Attribute allocation currently changes persistent progression values. Derived combat/movement effects are deferred until their balancing and modifier lifecycle are implemented together.

These methods are APIs for future quest, exploration and combat systems; no arbitrary XP source is enabled by default.
