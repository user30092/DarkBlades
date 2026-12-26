# Consolidated CI validation

The Tall World Engine Mixin integration, 24-section storage, random-tick section view, and TileEntity snapshot/delta synchronization have reached the first consolidated validation checkpoint.

Run the repository's Legacy Forge build workflow on this revision. The workflow performs `gradle --no-daemon clean build` on Java 8 / Gradle 5.6.4 and uploads the resulting mod JAR on success.

This checkpoint is intended to expose compile, annotation-processing, resource-packaging, and unit-test failures. It does not by itself establish in-game correctness; client and dedicated-server runtime validation remains a separate acceptance step.
