import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    id("java-library")
    alias(libs.plugins.jetbrains.kotlin.jvm)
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

dependencies {
    // Public API of this module references KSP types (SymbolProcessorProvider, KSPLogger).
    api(libs.ksp.api)
    // KSP2 standalone runner; keeps the Analysis-API stack aligned with the
    // version used by the Gradle KSP plugin (libs.versions.kspVersion).
    implementation(libs.ksp.aa.embeddable)
    implementation(libs.ksp.common.deps)
    // symbol-processing-aa-embeddable does not bundle coroutines.
    implementation(libs.kotlinx.coroutines.core)
}
