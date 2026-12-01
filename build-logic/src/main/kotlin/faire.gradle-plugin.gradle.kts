import org.jetbrains.kotlin.gradle.dsl.KotlinVersion

plugins {
  id("faire.kotlin")

  kotlin("plugin.assignment")
  kotlin("plugin.sam.with.receiver")

  `java-gradle-plugin`

  id("com.gradle.plugin-publish")
}

assignment {
  annotation("org.gradle.api.SupportsKotlinAssignmentOverloading")
}

samWithReceiver {
  annotation("org.gradle.api.HasImplicitReceiver")
}

kotlin {
  compilerOptions {
    apiVersion.set(KotlinVersion.KOTLIN_2_0)
    languageVersion.set(KotlinVersion.KOTLIN_2_0)
    javaParameters.set(true)
    freeCompilerArgs.addAll(
        "-jvm-default=enable",
        "-Xsam-conversions=class",
        "-Xjsr305=strict",
        "-Xjspecify-annotations=strict",
    )
  }
}

val libs = rootProject.extensions.getByType<VersionCatalogsExtension>().named("libs")

repositories {
  gradlePluginPortal()
}

dependencies {
  compileOnly(gradleApi())

  implementation(gradleKotlinDsl())

  testImplementation(gradleTestKit())

  testImplementation(libs.findLibrary("assertj").get())
  testImplementation(libs.findLibrary("navatwo-gradle-better-testing-junit5").get())
  testImplementation(libs.findLibrary("navatwo-gradle-better-testing-asserts").get())

  testImplementation(libs.findLibrary("junit-jupiter-api").get())
  testRuntimeOnly(libs.findLibrary("junit-jupiter-engine").get())
  testRuntimeOnly(libs.findLibrary("junit-platform-launcher").get())
}

tasks.test {
  useJUnitPlatform()

  systemProperty("junit.jupiter.extensions.autodetection.enabled", "true")
  systemProperty("net.navatwo.gradle.testkit.junit5.testKitDirectory", rootProject.projectDir.resolve(".gradle/testKits").toString())

  inputs.files(fileTree("src/test/projects").exclude("**/build/**"))
}
