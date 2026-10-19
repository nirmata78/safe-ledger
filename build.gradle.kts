// Root project carries no code. Per-module behaviour lives in build-logic/ convention plugins.

val presubmit =
  tasks.register("presubmit") {
    group = "verification"
    description = "Everything CI runs on a pull request: format check, compile, unit + integration tests."
  }

// Every Java module contributes its `check` (Spotless + tests); grouping dirs like :libs do not.
subprojects { plugins.withId("java") { presubmit.configure { dependsOn(tasks.named("check")) } } }
