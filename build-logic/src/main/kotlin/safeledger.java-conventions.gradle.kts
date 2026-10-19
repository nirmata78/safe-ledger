// Baseline for every Java module: toolchain, compiler flags, tests, formatting, BOM alignment.

plugins {
  java
  id("com.diffplug.spotless")
}

val libs = extensions.getByType<VersionCatalogsExtension>().named("libs")

java { toolchain { languageVersion = JavaLanguageVersion.of(libs.findVersion("java").get().requiredVersion) } }

dependencies {
  // One BOM for the whole repo: Spring Boot's dependency management is the version authority
  // for everything it manages; libs.versions.toml covers the rest.
  implementation(platform(libs.findLibrary("spring-boot-dependencies").get()))
  testImplementation(platform(libs.findLibrary("spring-boot-dependencies").get()))
  testImplementation(platform(libs.findLibrary("testcontainers-bom").get()))
  compileOnly(libs.findLibrary("jspecify").get())
  testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

tasks.withType<JavaCompile>().configureEach {
  options.encoding = "UTF-8"
  options.release = libs.findVersion("java").get().requiredVersion.toInt()
  // -deprecation: generated OpenAPI code uses the deprecated org.springframework.lang.Nullable.
  options.compilerArgs.addAll(listOf("-parameters", "-Xlint:all,-processing,-serial,-deprecation"))
}

tasks.withType<Test>().configureEach {
  useJUnitPlatform()
  testLogging { events("failed", "skipped") }
}

spotless {
  java {
    target("src/**/*.java")
    googleJavaFormat(libs.findVersion("google-java-format").get().requiredVersion)
    removeUnusedImports()
  }
}
