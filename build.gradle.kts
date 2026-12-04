plugins {
    kotlin("jvm") version "2.4.10"
    // Plugin for Dokka - KDoc generating tool
    id("org.jetbrains.dokka") version "2.2.0"
    application
}

group = "ie.setu"
version = "1.0-SNAPSHOT"

repositories {
    mavenCentral()
}

dependencies {
    implementation("io.github.oshai:kotlin-logging-jvm:8.0.4")
    implementation("org.slf4j:slf4j-simple:2.0.18")

    // For saving and loading JSON data
    implementation("tools.jackson.core:jackson-databind:3.1.8")
    implementation("tools.jackson.module:jackson-module-kotlin:3.1.8")
    implementation("tools.jackson.dataformat:jackson-dataformat-xml:3.1.8")

    // For generating a Dokka Site from KDoc
    implementation("org.jetbrains.dokka:dokka-gradle-plugin:2.2.0")

    testImplementation(kotlin("test"))
}

kotlin {
    jvmToolchain(26)
}

tasks.test {
    useJUnitPlatform()
}