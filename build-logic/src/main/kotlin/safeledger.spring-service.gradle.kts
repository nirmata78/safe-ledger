// A deployable Spring Boot service under services/. Produces a layered boot jar and an OCI image.

plugins {
  id("safeledger.java-conventions")
  id("org.springframework.boot")
}

tasks.named<org.springframework.boot.gradle.tasks.bundling.BootBuildImage>("bootBuildImage") {
  imageName = "safe-ledger/${project.name}:${project.version}"
}

// Stable jar name so the Dockerfile does not depend on the version.
tasks.named<org.springframework.boot.gradle.tasks.bundling.BootJar>("bootJar") {
  archiveFileName = "${project.name}.jar"
}
