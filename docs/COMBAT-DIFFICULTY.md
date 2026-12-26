# DarkBlades — Combat Difficulty & Player Power Philosophy

**Status:** design contract for Phases 04 and 05. This document defines intended behavior; it does not claim that the mechanics are implemented.

## Core pillar: the world does not respect the player

The opening hours must feel hostile, humbling and uncertain. The player starts as an untrained survivor, not a chosen hero. Even common wildlife and low-tier hostile creatures can defeat a careless player. Early combat is a decision with consequences, not the default way to clear every path.

The intended emotional arc:
1. **Helplessness:** the player learns that unfamiliar territory, darkness and groups are dangerous.
2. **Caution:** the player learns to read enemies, prepare supplies, use terrain and retreat.
3. **Competence:** the player recognizes attack patterns and can reliably handle familiar threats.
4. **Mastery:** the player gains options and can challenge dangerous territory deliberately.
5. **Power with limits:** the player becomes formidable, but elite enemies, groups and environmental hazards remain relevant.

This is not a request for arbitrary one-shot damage, unavoidable attacks or inflated enemy health.

## Fair brutality — non-negotiable rules

- Every damaging attack has a readable tell: animation, sound, posture, projectile or environmental cue.
- Common enemies can punish mistakes severely, but their attacks remain avoidable or blockable with the correct response.
- No hit through solid walls, silent damage, impossible tracking or attacks that ignore their advertised range.
- Enemy movement and attack recovery must leave meaningful counterplay.
- Multiple enemies are dangerous through positioning, pressure and attack timing, not by all dealing multiplied damage.
- Retreat is a valid survival decision. Leash, pursuit timeout and pathfinding limits prevent endless world-wide pursuit.
- Spawn placement must not create unavoidable damage immediately after loading, respawning or entering a menu.
- Difficulty must not secretly scale enemy damage to the player's current health or equipment.
- Accessibility and configuration options may tune challenge, but the default identity remains deliberately demanding.

## Early-game rules

- The player begins with poor equipment and limited combat options.
- Stamina is a meaningful constraint: sprinting, blocking, dodging and heavy attacks compete for the same resource.
- A depleted stamina bar creates vulnerability, but must never trap the player in a guaranteed-hit loop.
- Basic armor reduces mistakes' cost; it does not grant immunity.
- Healing and recovery require planning and have clear limits.
- A player can avoid, distract or escape some encounters instead of being forced to kill everything.
- The first safe area teaches movement, reading tells, stamina management and retreat without pretending that the wider world is safe.

## Enemy threat model

Threat comes from distinct behavior, not only larger numbers.

| Threat pattern | Pressure on the player | Intended counterplay |
|---|---|---|
| Quick harasser | interrupts careless recovery and healing | spacing, quick defense, terrain |
| Heavy telegraphed attacker | punishes panic and mistimed blocks | read the tell, dodge or block, punish recovery |
| Pack flanker | attacks from multiple angles | break line of sight, funnel, retreat |
| Ambusher | punishes inattentive traversal | observe signs, listen, avoid blind corners |
| Territorial guardian | controls a local area | leave its territory or prepare deliberately |
| Ranged harrier | denies open approaches | cover, approach timing, pressure source |

Low-tier enemies should remain mechanically relevant after progression: they may still punish exhaustion, surround the player or exploit a poor position. Their baseline health should not be inflated just to keep them relevant.

## Progression without erasing danger

- Attributes improve defined capabilities, not every combat outcome at once.
- Equipment grants trade-offs: protection, mobility, stamina burden, noise and resistance.
- Skills unlock new answers (parry windows, weapon techniques, recovery tools, traversal options), not only additive damage.
- Early enemies become familiar and manageable through player knowledge and improved options.
- New regions introduce different attack patterns, environmental pressure and coordinated threats.
- Avoid level-scaling rubber bands that make every enemy match the player indefinitely.
- Avoid damage sponges. Difficulty should come from behavior, space, timing and resource decisions.

## Initial tuning targets (design targets, not implemented numbers)

- A careless player can lose a fight to one common hostile.
- A prepared player can defeat an isolated common enemy consistently by reading its behavior.
- Two or three enemies create a serious positioning problem, but do not produce unavoidable simultaneous hits.
- A heavy enemy attack is clearly signaled and has a punishable recovery window.
- Blocking repeatedly without stamina has a clear cost and a way to disengage.
- A retreating player can break pursuit using distance, obstacles or safe-zone boundaries.
- No enemy is balanced solely by giving it extreme health or damage.

## Telemetry and balancing

During Phase 10, record opt-in aggregate test metrics: damage taken by source, deaths by region/creature, encounter duration, stamina spent, successful blocks/dodges, pursuit duration and escape rate. Do not collect personal data. Balance against representative play sessions rather than a single idealized build.

## Phase ownership

- **Phase 04:** stamina economy, defense, dodge, block/parry, damage pipeline, equipment burden and progression trade-offs.
- **Phase 05:** creature archetypes, telegraphs, pack coordination, territorial behavior, pursuit/leash, spawn rules and boss phases.
- **Phase 08:** animations, audio and visual cues that make attacks readable.
- **Phase 10:** performance, difficulty options, telemetry and final balance.

## Acceptance criteria

The opening is genuinely dangerous but never arbitrary; common enemies have distinct counterplay; player growth is felt through options and mastery; no hidden player-level scaling invalidates progression; and multiplayer uses server-authoritative combat decisions.
