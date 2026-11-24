# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Build

- Java 17 baseline, inherited from `com.helger:parent-pom` 3.2.0. Verified to build on JDK 17, 21 and 25.
- `mvn clean install` builds and tests both modules. `genetic-algorithms-tsp` depends on `genetic-algorithms-core`, so
  install the reactor before running a single module with `-pl`.
- Packaging is plain `jar`. The old `maven-bundle-plugin` (OSGi `bundle` packaging) was removed because it no longer
  ran on current JDKs - do not reintroduce it.

## Modules

- `genetic-algorithms-core` - the generic GA framework (chromosomes, crossover, mutation, selectors, decision makers,
  continuation, event handlers).
- `genetic-algorithms-tsp` - Travelling Salesman implementation on top of core, using `ph-matrix` distance matrices.

## Dependencies and API

- ph-commons 12 via `com.helger.commons:ph-commons-bom` (groupId `com.helger.commons`, packages `com.helger.base`,
  `com.helger.collection`, `com.helger.io`, `com.helger.annotation`, ...), plus `com.helger:ph-poi` 7.x (test only).
  Never use the old ph-commons 9 packages (`com.helger.commons.collection.impl`, `javax.annotation`).
- Nullness annotations are JSpecify (`org.jspecify.annotations.NonNull` / `Nullable`). For primitive arrays put them in
  type position like ph-commons does: `final int @NonNull [] aGenes`, `public int @NonNull [] getGeneIntArray ()`,
  `final int @NonNull... aValues`. Object arrays keep the prefix form: `@NonNull final IChromosome [] aChromosomes`.
- Trove (`net.sf.trove4j:core`) provides primitive int lists in the TSP module.

## Tests and runners

- JUnit 4. Only `*Test` classes run in the build.
- The `Main*` classes in `genetic-algorithms-tsp/src/test/java` are manual benchmark runners, not tests. They can run
  for a long time, and the `result/evaluation` ones write XLSX files below `data/` in the working directory
  (gitignored).
- `src/test/resources/tsp/*.tsp` are TSPLIB instances, excluded from the licence header check.
  `AbstractFileBasedTSPRunner` rejects instances with more than 16000 nodes (heap).

## Conventions

- New Java files use the licence header from `src/etc/license-template.txt`.
- No "News and noteworthy" section is maintained for this project (never released).
