# DarkMixin

DarkMixin is the constrained bytecode transformation layer for DarkBlades on
Minecraft 1.12.2. Its runtime contract is Forge 1.12.2's LaunchWrapper
`IClassTransformer` API, not ModLauncher.

## Compatibility policy

- Target Minecraft: 1.12.2 only.
- Runtime loader: LaunchWrapper / FML coremod.
- Forge compatibility target: the Forge 1.12.2 `14.23.5.x` line.
- Java runtime: Java 8.
- Bytecode API: the ASM generation supplied by the active Forge 1.12.2 runtime.
- The development workspace may compile against 14.23.5.2859, but that is not
  a runtime version gate. Runtime compatibility is established by checking
  target classes, method names/descriptors and injection counts.

## Architecture

- `DarkMixinTransformer`: LaunchWrapper entry point.
- `DarkMixinRegistry`: deterministic ordered transformation registry.
- `DarkClassTransformer`: one class transformation operation.
- `DarkMixinAudit`: expected-versus-applied injection ledger.

Transformations must be explicit and narrowly scoped. A transformer must return
the original class bytes when it does not change the target. It must not load
Minecraft target classes reflectively during coremod construction.

## Migration status

The LaunchWrapper entry point and registry are introduced first. Existing
Sponge Mixin handlers remain enabled during migration; removing their runtime
dependency before all six Tall World handlers have equivalent DarkMixin
transformations would break the experimental tall-world implementation.

Migration order:

1. World height and validity hooks.
2. Chunk storage and height/light hooks.
3. World tick and chunk-cache hooks.
4. Client view-frustum and render-global hooks.
5. Remove Sponge Mixin, Mixingradle, annotation processing and shaded runtime
   classes after the migrated transformer set passes build and runtime checks.

## Compatibility diagnostics

Every required injection must declare an expected application count and record
its actual application. Missing or duplicate injection points must be reported
with the target class and method descriptor. Do not silently fall back to
vanilla behavior for a required Tall World patch.
