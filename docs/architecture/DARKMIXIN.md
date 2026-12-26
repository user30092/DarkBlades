# DarkMixin

DarkMixin is the native bytecode integration layer used by DarkBlades on
Minecraft 1.12.2. It replaces the former Sponge Mixin bootstrap and owns the
six vanilla integration groups required by the experimental Tall World Engine.

## Runtime contract

- Minecraft 1.12.2.
- Forge FML Coremod and LaunchWrapper.
- Forge compatibility target: 14.23.5.x.
- Java 8.
- ASM supplied by the active Forge 1.12.2 runtime.
- Automated compilation baseline: Forge 14.23.5.2859.

The runtime implementation does not check for one exact Forge patch number.
Instead it resolves methods and fields through Forge's deobfuscation remapper,
validates descriptors and requires every integration site exactly once.
A missing or ambiguous site fails with a target-specific diagnostic.

## Components

- `DarkMixinTransformer`: LaunchWrapper `IClassTransformer` entry point.
- `DarkMixinRegistry`: explicit ordered registry.
- `DarkAsmClassTransformer`: target identity and transformation error boundary.
- `DarkMethodSelector` and `DarkFieldSelector`: MCP/SRG/Notch-aware member lookup.
- `DarkHeadInjection`: cancellable integer, boolean and reference HEAD hooks.
- `DarkConstantInjection`: exact-count integer constant replacement.
- `DarkInvocationRedirect`: exact-count virtual invocation redirection.
- `DarkMixinAudit`: required-versus-applied injection ledger.

## Active integration groups

1. `World`: validity, build-height checks, light queries, light scheduling, actual height and area-loaded bounds.
2. `Chunk`: entity section allocation, relight handling, block state, height map, precipitation and section light access.
3. `ChunkCache`: cached block and light reads.
4. `WorldServer`: random block tick storage view.
5. `ViewFrustum`: tall client render-section allocation.
6. `RenderGlobal`: vertical render-chunk bounds.

Client integration classes identify client targets by string and descriptor;
common coremod code does not link client-only types. Client-specific hooks accept
`Object` and inspect it only after client-side class loading has already begun.

## Compatibility and failure policy

DarkMixin does not branch on a particular Forge patch number. It relies on
stable 1.12.2 FML/LaunchWrapper contracts, then validates actual target members
at runtime. A Forge build whose mappings or implementation differ so that a
required integration point is missing or ambiguous is rejected clearly; it is
not silently allowed to run with a partially patched Tall World engine.

The distributable JAR must contain no `org.spongepowered.asm` classes, Mixin
configuration/refmap, MixinConfigs manifest attribute or ModLauncher adapter.
The build validates the coremod manifest, DarkMixin entry point and Java 8
class-file versions.

## Validation state

The source migration is complete. Automated compile and existing unit tests
must pass, followed by bytecode-verifier tests, dedicated-server startup,
client startup, and in-world high-Y save/load/render checks. A successful
compile alone does not establish full Tall World runtime correctness.
