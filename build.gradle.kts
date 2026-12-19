import org.jetbrains.kotlin.gradle.tasks.KotlinCompile
import org.jlleitschuh.gradle.ktlint.KtlintExtension
import org.openapitools.generator.gradle.plugin.tasks.GenerateTask

plugins {
  id("uk.gov.justice.hmpps.gradle-spring-boot") version "11.1.5"
  id("org.openapi.generator") version "7.28.0"
  kotlin("plugin.spring") version "2.5.0"
}

dependencies {
  // HMPPS dependencies
  implementation("uk.gov.justice.service.hmpps:hmpps-kotlin-spring-boot-starter:3.1.0")

  // Spring boot dependencies
  implementation("org.springframework.boot:spring-boot-starter-webflux")
  implementation("org.springframework.boot:spring-boot-starter-security")
  implementation("org.springframework.boot:spring-boot-starter-webclient")
  implementation("org.springframework.boot:spring-boot-starter-validation")

  // Feature switch dependencies
  implementation("io.flipt:flipt-client-java:1.4.0")

  // OpenAPI dependencies
  val springDocVersion = "3.3.0"
  implementation("org.springdoc:springdoc-openapi-starter-webmvc-api:$springDocVersion")
  implementation("org.springdoc:springdoc-openapi-starter-webmvc-ui:$springDocVersion")
  implementation("org.springdoc:springdoc-openapi-starter-common:$springDocVersion")

  implementation("io.opentelemetry.instrumentation:opentelemetry-instrumentation-annotations:2.34.0")

  implementation("com.fasterxml.jackson.datatype:jackson-datatype-jsr310:2.23.1")
  implementation("javax.xml.bind:jaxb-api:2.3.1")

  // Test dependencies
  testImplementation("uk.gov.justice.service.hmpps:hmpps-kotlin-spring-boot-starter-test:3.1.0")
  testImplementation("org.springframework.security:spring-security-test:7.2.1")
  testImplementation("org.springframework.boot:spring-boot-starter-webmvc-test")
  testImplementation("org.springframework.boot:spring-boot-starter-webflux-test")
  testImplementation("org.springframework.boot:spring-boot-starter-webclient-test")
  testImplementation("io.jsonwebtoken:jjwt-impl:0.13.0")
  testImplementation("io.jsonwebtoken:jjwt-jackson:0.13.0")

  // Wiremock
  testImplementation("org.wiremock:wiremock-standalone:3.13.3")

  testImplementation("net.javacrumbs.json-unit:json-unit:6.4.1")
  testImplementation("net.javacrumbs.json-unit:json-unit-assertj:6.4.1")
  testImplementation("net.javacrumbs.json-unit:json-unit-json-path:5.1.2")

  testImplementation("org.mockito:mockito-inline:5.2.0")

  testImplementation("io.swagger.parser.v3:swagger-parser-v3:2.1.49")
}

kotlin {
  jvmToolchain(25)
}

// ---------------------------------------------------------------------------
// OpenAPI code generation
// ---------------------------------------------------------------------------

val configValues = mapOf(
  "dateLibrary" to "java8-localdatetime",
  "serializationLibrary" to "jackson",
  "enumPropertyNaming" to "original",
)

val buildDirectory: Directory = layout.buildDirectory.get()

tasks.register("buildBtPinPhoneApiModel", GenerateTask::class) {
  description = "Build BT Pin Phone API model"
  generatorName.set("kotlin")
  inputSpec.set("openapi-specs/bt-pin-phone-api.json")
  outputDir.set("$buildDirectory/generated/btpinphoneapi")
  modelPackage.set("uk.gov.justice.digital.hmpps.pinphoneapi.client.btPinPhoneClient.generated")
  configOptions.set(configValues)
  globalProperties.set(mapOf("models" to ""))
}

tasks.register("buildMedusaApiModel", GenerateTask::class) {
  description = "Build Medusa API model"
  generatorName.set("kotlin")
  inputSpec.set("openapi-specs/medusa-api.json")
  outputDir.set("$buildDirectory/generated/medusaapi")
  modelPackage.set("uk.gov.justice.digital.hmpps.pinphoneapi.client.medusaapiclient.generated")
  configOptions.set(configValues)
  globalProperties.set(mapOf("models" to ""))
}

tasks.register("buildPrisonApiModel", GenerateTask::class) {
  description = "Build Prison API model"
  generatorName.set("kotlin")
  inputSpec.set("openapi-specs/prison-api.json")
  outputDir.set("$buildDirectory/generated/prisonapi")
  modelPackage.set("uk.gov.justice.digital.hmpps.pinphoneapi.client.prisonfinance.generated")
  configOptions.set(configValues)
  globalProperties.set(mapOf("models" to ""))
}

tasks.register("buildPrisonerSearchApiModel", GenerateTask::class) {
  description = "Build Prisoner Search API model"
  generatorName.set("kotlin")
  inputSpec.set("openapi-specs/prisoner-search-api.json")
  outputDir.set("$buildDirectory/generated/prisonersearchapi")
  modelPackage.set("uk.gov.justice.digital.hmpps.pinphoneapi.client.prisonerSearch.generated")
  configOptions.set(configValues)
  globalProperties.set(mapOf("models" to ""))
}

tasks.register("buildPrisonerAdjudicationsApiModel", GenerateTask::class) {
  description = "Build Adjudications API model"
  generatorName.set("kotlin")
  inputSpec.set("openapi-specs/manage-adjudications-api.json")
  outputDir.set("$buildDirectory/generated/prisoneradjudicationsapi")
  modelPackage.set("uk.gov.justice.digital.hmpps.pinphoneapi.client.prisoneradjudications.generated")
  configOptions.set(configValues)
  globalProperties.set(mapOf("models" to ""))
  skipValidateSpec.set(true)
}

val generatedProjectDirs = listOf("btpinphoneapi", "prisonapi", "prisonersearchapi", "prisoneradjudicationsapi", "medusaapi")

kotlin {
  generatedProjectDirs.forEach { generatedProject ->
    sourceSets["main"].apply {
      kotlin.srcDir("$buildDirectory/generated/$generatedProject/src/main/kotlin")
    }
  }
}

tasks {
  withType<KotlinCompile> {
    dependsOn("buildBtPinPhoneApiModel", "buildPrisonApiModel", "buildPrisonerSearchApiModel", "buildPrisonerAdjudicationsApiModel", "buildMedusaApiModel")
    compilerOptions.jvmTarget = org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_25
  }
}

tasks.withType<Test>().configureEach {
  jvmArgs("--enable-native-access=ALL-UNNAMED")
}

tasks.withType<JavaExec>().configureEach {
  jvmArgs("--enable-native-access=ALL-UNNAMED")
}

tasks.named("runKtlintCheckOverMainSourceSet") {
  dependsOn("buildBtPinPhoneApiModel", "buildPrisonApiModel", "buildPrisonerSearchApiModel", "buildPrisonerAdjudicationsApiModel", "buildMedusaApiModel")
}

configure<KtlintExtension> {
  filter {
    generatedProjectDirs.forEach { generatedProject ->
      exclude { element ->
        element.file.path.contains("build/generated/$generatedProject/src/main/")
      }
    }
  }
}
