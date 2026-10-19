plugins {
  id("safeledger.spring-service")
  id("safeledger.openapi-models")
}

openApiModels {
  spec("transactionV1", "transaction-service/v1/openapi.yaml", "io.safeledger.transaction.v1", serverInterfaces = true)
}

dependencies {
  implementation(project(":libs:wallet-client"))

  implementation(libs.spring.boot.starter.webmvc)
  implementation(libs.spring.boot.starter.restclient)
  implementation(libs.spring.boot.starter.validation)
  implementation(libs.spring.boot.starter.jdbc)
  implementation(libs.spring.boot.starter.flyway)
  implementation(libs.spring.boot.starter.actuator)
  implementation(libs.resilience4j.spring.boot4)
  implementation(libs.resilience4j.micrometer)
  runtimeOnly(libs.flyway.postgresql)
  runtimeOnly(libs.postgresql)
  runtimeOnly(libs.micrometer.prometheus)

  testImplementation(libs.spring.boot.starter.test)
  testImplementation(libs.spring.boot.resttestclient)
  testImplementation(libs.spring.boot.testcontainers)
  testImplementation(libs.testcontainers.junit)
  testImplementation(libs.testcontainers.postgresql)
}
