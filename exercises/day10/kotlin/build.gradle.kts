import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    kotlin("jvm") version "2.5.0"
    jacoco
    id("info.solidsoft.pitest") version "1.19.0"
}

repositories {
    mavenCentral()
}

dependencies {
    testImplementation(kotlin("test"))
    testImplementation(platform("org.junit:junit-bom:5.14.4"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testImplementation("io.mockk:mockk:1.14.13")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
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
    jvmArgs("-XX:+EnableDynamicAgentLoading", "-Xshare:off")
    finalizedBy(tasks.jacocoTestReport)
}

pitest {
    junit5PluginVersion = "1.2.3"
    pitestVersion = "1.30.2"
    targetClasses = setOf("com.christmastown.sleighdispatch.SleighDispatcher")
    targetTests = setOf("com.christmastown.sleighdispatch.*")
    outputFormats = setOf("HTML", "CSV")
    timestampedReports = false
    jvmArgs = listOf("-XX:+EnableDynamicAgentLoading", "-Xshare:off")
}
