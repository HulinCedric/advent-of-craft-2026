import org.gradle.api.tasks.testing.logging.TestExceptionFormat
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    kotlin("jvm") version "2.3.21"
    kotlin("plugin.serialization") version "2.3.21"
    application
}

repositories {
    mavenCentral()
}

dependencies {
    implementation("io.ktor:ktor-server-netty:3.6.3")
    implementation("io.ktor:ktor-server-content-negotiation:3.6.3")
    implementation("io.ktor:ktor-serialization-kotlinx-json:3.6.3")
    runtimeOnly("org.slf4j:slf4j-nop:2.0.17")
    testImplementation(kotlin("test"))
    testImplementation("com.microsoft.playwright:playwright:1.66.0")
}

java {
    sourceCompatibility = JavaVersion.VERSION_21
    targetCompatibility = JavaVersion.VERSION_21
}

kotlin {
    compilerOptions {
        jvmTarget = JvmTarget.JVM_21
    }
}

application {
    mainClass = "town.ControlCenterKt"
}

tasks.withType<Test>().configureEach {
    useJUnitPlatform()
    // The tests drive a running dashboard: run them every time, even when no Kotlin file changed.
    outputs.upToDateWhen { false }
    testLogging { exceptionFormat = TestExceptionFormat.FULL }
}

tasks.register<Test>("ci") {
    description = "Runs the tests the way the pipeline does: GitHub sets CI=true on its runners."
    group = "verification"
    testClassesDirs = sourceSets.test.get().output.classesDirs
    classpath = sourceSets.test.get().runtimeClasspath
    environment("CI", "true")
}

tasks.register<JavaExec>("playwright") {
    description = "The Playwright command line, for example --args=\"install chromium\"."
    group = "verification"
    classpath = sourceSets.test.get().runtimeClasspath
    mainClass = "com.microsoft.playwright.CLI"
}
