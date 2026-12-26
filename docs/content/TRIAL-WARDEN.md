# Trial Warden encounter

## Placement and persistence

- A Trial Ground is still a rare, chunk-contained structure generated in the Forgotten Plains or Cursed Mountains.
- A successful arena generation creates exactly one persistent `dark:trial_warden` at a reserved clear point inside the arena.
- The Warden is not part of ordinary biome spawning and is not repeatedly respawned by proximity or player ticks.
- The Warden is saved as a persistent entity and retains its active shockwave timing through entity NBT.

## Combat

- The Warden has 160 health, 8 armor, 8 melee damage and high knockback resistance.
- Its melee attacks use the shared telegraphed melee AI: a visible wind-up, a current reach/line-of-sight check at impact and a recovery window.
- Its shockwave begins with a 30-tick warning. The warning is sent as an entity status event and rendered client-side as a ground ring.
- The standard shockwave has a 4.5-block radius, deals 6 damage and applies controlled knockback.
- At or below 50% health the Warden becomes enraged: the shockwave radius increases to 6.5 blocks, damage to 8, knockback increases and the cooldown shortens.
- Shockwave damage and target selection are server-authoritative. The client only renders warning/impact feedback.
- The vanilla boss bar is synchronized to players tracking the entity.

## Rewards

- Defeating the Warden currently grants its configured experience reward. A separate non-equipment reward and journal entry can be added as part of the wider story progression pass.

## Presentation and remaining work

- The current renderer uses the vanilla iron-golem model and stone texture as a temporary guardian silhouette. Its entity-dependent vanilla animation hook is bypassed because that hook assumes the rendered entity is a vanilla iron golem; the final Warden still needs its own model, texture and animation set.
- A dedicated model, texture, animation set, sound set, arena-specific ambient audio and more varied boss attack patterns remain planned.
- Automated tests cover the pure health-phase profile and its tuning invariants.
- CI compilation and live in-game encounter validation are still required; no runtime behavior is claimed until tested in a real client/server world.
