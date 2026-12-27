# From Java 8 to Java 25

Before the migration, the project targeted Java 8 and used a Gradle 4.7 wrapper. It was moved to Java 25 in stages:

| Stage | Gradle | Main changes |
|-------|--------|--------------|
| Java 8 → 11 | 4.7 → 8.14.9 | Added the OpenRewrite plugin (`Java8toJava11` recipe). Replaced the removed `compile`/`testCompile` configurations with `implementation`/`testImplementation`. Updated the SonarQube plugin and removed CircleCI. |
| Quality gates | 8.14.9 | Replaced SonarQube with PMD and JaCoCo checks requiring 90% line and branch coverage. Resolved or suppressed PMD findings and chained the causes of factory exceptions. |
| Java 11 → 21 | 8.14.9 | Switched to a Java toolchain and the `UpgradeToJava21` recipe. Adopted pattern matching for `instanceof`, `getFirst()` and `@Serial`. Moved repositories to `settings.gradle`, upgraded JUnit to 4.13.2 and removed the JetBrains annotations. |
| Java 21 → 25 | 8.14.9 → 9.9.4 | Raised the toolchain and release target, switched to the `UpgradeToJava25` recipe and upgraded the Gradle wrapper. No source changes were needed. |

The OpenRewrite plugin was only a migration aid and was removed once the project reached Java 25.

## OpenRewrite setup used for the migration

To run the recipes again, add the following to `build.gradle`. The `plugins` entry goes inside the existing `plugins` block:

```groovy
plugins {
    id 'org.openrewrite.rewrite' version '7.39.0'
}

rewrite {
    activeRecipe('org.openrewrite.java.migrate.UpgradeToJava25')
}

dependencies {
    rewrite 'org.openrewrite.recipe:rewrite-migrate-java:3.42.0'
}
```

The stages above used `Java8toJava11`, `UpgradeToJava21` and `UpgradeToJava25` in turn as the active recipe. Both artifacts resolve from the public repositories without credentials.

```bash
./gradlew rewriteDryRun   # preview: writes build/reports/rewrite/rewrite.patch if there are changes
./gradlew rewriteRun      # applies the changes to the sources
```

When migrating from the Java 8 baseline, upgrade the Gradle wrapper first: this project added the plugin together with Gradle 8.14.9 and never ran it on Gradle 4.7. Review the changes and run `./gradlew check` after each stage.
