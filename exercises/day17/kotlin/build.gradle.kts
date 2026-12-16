import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    kotlin("jvm") version "2.2.20"
    application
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

sourceSets {
    main {
        kotlin.srcDir("watchmaker/src/main/kotlin")
        resources.srcDir("watchmaker/src/main/resources")
    }
    test {
        kotlin.srcDir("watchmaker/src/test/kotlin")
    }
}

application {
    mainClass = "town.ReplayKt"
    applicationName = "watchmaker"
}

tasks.test {
    useJUnitPlatform()
}
