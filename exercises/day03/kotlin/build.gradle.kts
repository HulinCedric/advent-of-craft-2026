import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    kotlin("jvm") version "2.2.20"
    id("dev.detekt") version "2.0.0-alpha.7"
}

repositories {
    mavenCentral()
}

dependencies {
    testImplementation(kotlin("test"))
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

tasks.test {
    useJUnitPlatform()
    testLogging {
        events("failed")
        exceptionFormat = org.gradle.api.tasks.testing.logging.TestExceptionFormat.SHORT
    }
}

// The Frost Golem reads cognitive complexity with detekt (CognitiveComplexMethod), and nothing else.
// ./gradlew detekt is the gate (a function at 6 or more fails it); Golem.java swaps in config/golem-size.yml
// (-Pgolem.rules=size) to read every function's score.
val golemRules = findProperty("golem.rules") ?: "gate"

detekt {
    buildUponDefaultConfig = false
    config.setFrom(files("config/golem-$golemRules.yml"))
    ignoreFailures = golemRules == "size"
    source.setFrom(files("src/main/kotlin"))
}
