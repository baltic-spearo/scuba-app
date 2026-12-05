plugins {
    kotlin("jvm") version "2.4.10"
    id("org.jetbrains.dokka") version "2.2.0"
    jacoco
    application
    // Plugin for K tlint
    id("org.jlleitschuh.gradle.ktlint") version "14.0.1"
    // Plugin for checking dependency updates
    id("com.github.ben-manes.versions") version "0.66.0"
    // Plugin for third-party dependency license reporting
    id("com.github.jk1.dependency-license-report") version "3.1.5"
}

group = "ie.setu"
version = "1.0"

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
    // Report is always generated after tests run
    finalizedBy(tasks.jacocoTestReport)
}

ktlint {
    version.set("1.8.0")
}

tasks.jar {
    manifest {
        attributes["Main-Class"] = "MainKt"
    }
    // for building a fat jar - include all dependencies
    duplicatesStrategy = DuplicatesStrategy.EXCLUDE
    from(sourceSets.main.get().output)
    dependsOn(configurations.runtimeClasspath)
    from({
        configurations.runtimeClasspath
            .get()
            .filter { it.name.endsWith("jar") }
            .map { zipTree(it) }
    })
}

tasks.register<JavaExec>("verifyExecutableJar") {
    group = "verification"
    description = "Verifies that the executable JAR runs successfully"

    dependsOn(tasks.jar)
    classpath = files(tasks.jar)
    standardInput = "0\n".byteInputStream()
}
