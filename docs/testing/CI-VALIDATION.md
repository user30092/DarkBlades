# Consolidated CI validation

The Tall World Engine Mixin integration, 24-section storage, random-tick section view, and TileEntity snapshot/delta synchronization have reached the first consolidated validation checkpoint.

Run the repository's Legacy Forge build workflow on this revision. The workflow performs `gradle --no-daemon clean build` on Java 8 / Gradle 5.6.4 and uploads the resulting mod JAR on success.

This checkpoint is intended to expose compile, annotation-processing, resource-packaging, and unit-test failures. It does not by itself establish in-game correctness; client and dedicated-server runtime validation remains a separate acceptance step.


## First validation result and build-system correction

The first consolidated run reached Java compilation and failed because the standalone Mixin annotation processor had no ForgeGradle SRG mapping inputs. Injector targets and shadow members therefore could not be remapped. The build now applies MixinGradle 0.7-SNAPSHOT, registers the main source set/refmap and mixin config, and declares the production mixin config in the JAR manifest. The next CI run checks that this supplies the expected ForgeGradle mapping inputs and packages the refmap correctly.
