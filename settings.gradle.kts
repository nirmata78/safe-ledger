pluginManagement {
  // Convention plugins: the monorepo's equivalent of shared Bazel macros.
  includeBuild("build-logic")
  repositories { gradlePluginPortal() }
}

dependencyResolutionManagement {
  repositoriesMode = RepositoriesMode.FAIL_ON_PROJECT_REPOS
  repositories { mavenCentral() }
}

rootProject.name = "safe-ledger"

// Libraries: reusable, no main(), no Spring Boot plugin.
include(":libs:wallet-client")

// Deployables: one Spring Boot application each.
include(":services:transaction-service")
