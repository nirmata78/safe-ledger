// Typed transport for the external Wallet Service. Models are generated from api/wallet-service;
// the HTTP calls are hand-written so every call takes an explicit deadline and classifies its
// outcome (success / business rejection / ambiguous / unavailable) instead of throwing.

plugins {
  id("safeledger.java-library")
  id("safeledger.openapi-models")
}

openApiModels {
  spec("walletV1", "wallet-service/v1/openapi.yaml", "io.safeledger.wallet.v1", serverInterfaces = false)
  spec("walletV2", "wallet-service/v2/openapi.yaml", "io.safeledger.wallet.v2", serverInterfaces = false)
}

dependencies {
  api("org.springframework:spring-web")
  api("org.springframework:spring-context") // generated models use @DateTimeFormat
  testImplementation(libs.spring.boot.starter.test)
}
