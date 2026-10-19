// Contract-first helper. A module applying this plugin declares which specs under api/ it consumes
// and gets generated sources wired into its main source set. Generated code is never committed.
//
//   openApiModels {
//     spec("walletV1", "wallet-service/v1/openapi.yaml", "io.safeledger.wallet.v1", serverInterfaces = false)
//   }

import org.openapitools.generator.gradle.plugin.tasks.GenerateTask

plugins { id("safeledger.java-conventions") }

abstract class OpenApiModelsExtension(private val project: Project) {
  fun spec(name: String, specPath: String, basePackage: String, serverInterfaces: Boolean) {
    val outDir = project.layout.buildDirectory.dir("generated/openapi/$name")
    val apiRoot = project.rootProject.layout.projectDirectory.dir("api")
    val task =
      project.tasks.register<GenerateTask>("openApiGenerate${name.replaceFirstChar(Char::uppercase)}") {
        group = "openapi"
        description = "Generates Java sources from api/$specPath"
        generatorName = "spring"
        inputSpec = apiRoot.file(specPath)
        outputDir = outDir
        apiPackage = "$basePackage.api"
        modelPackage = "$basePackage.model"
        validateSpec = true
        cleanupOutput = true
        // Server side: interfaces only, the service implements them. Client side: models only,
        // the transport is hand-written so that deadlines and resilience stay under our control.
        globalProperties =
          if (serverInterfaces) mapOf("apis" to "", "models" to "", "supportingFiles" to "ApiUtil.java")
          else mapOf("models" to "")
        configOptions =
          mapOf(
            "interfaceOnly" to "true",
            "skipDefaultInterface" to "true",
            "useSpringBoot4" to "true",
            "useJakartaEe" to "true",
            "useTags" to "true",
            "useResponseEntity" to "true",
            "openApiNullable" to "false",
            "documentationProvider" to "none",
            "annotationLibrary" to "none",
            "useBeanValidation" to "true",
            "performBeanValidation" to "false",
            "hideGenerationTimestamp" to "true",
            "dateLibrary" to "java8",
            "sourceFolder" to "src/main/java",
          )
      }
    project.extensions.getByType<SourceSetContainer>().named("main") {
      java.srcDir(project.files(outDir.map { it.dir("src/main/java") }).builtBy(task))
    }
  }
}

extensions.create<OpenApiModelsExtension>("openApiModels", project)

dependencies {
  "implementation"("com.fasterxml.jackson.core:jackson-annotations")
  "implementation"("jakarta.validation:jakarta.validation-api")
  "implementation"("jakarta.annotation:jakarta.annotation-api")
}
