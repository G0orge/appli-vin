plugins {
    kotlin("jvm")
    application
}

application {
    mainClass.set("fr.fredo.vin.core.CliKt")
}

java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}

kotlin {
    compilerOptions {
        jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17)
    }
}

dependencies {
    api("com.anthropic:anthropic-java:3.17.0")
    api("com.fasterxml.jackson.module:jackson-module-kotlin:2.19.4")
    testImplementation(kotlin("test"))
}

tasks.test {
    useJUnitPlatform()
}
