import org.jetbrains.kotlin.gradle.ExperimentalWasmDsl

plugins {
    kotlin("multiplatform") version "2.4.0"
    `maven-publish`
}

group = "com.github.h0tk3y.betterParse"
version = providers.gradleProperty("betterParse.version").getOrElse("0.4.4")

repositories {
    mavenCentral()
}

kotlin {
    explicitApi()

    applyDefaultHierarchyTemplate()

    jvm()

    js {
        browser()
        nodejs()
    }

    @OptIn(ExperimentalWasmDsl::class)
    wasmJs { browser() }

    macosX64()
    macosArm64()

    iosArm64()
    iosX64()
    iosSimulatorArm64()

    watchosArm32()
    watchosArm64()
    watchosX64()
    watchosDeviceArm64()
    watchosSimulatorArm64()

    tvosArm64()
    tvosX64()
    tvosSimulatorArm64()

    linuxX64()
    linuxArm64()

    mingwX64()

    sourceSets {
        all {
            languageSettings.optIn("kotlin.ExperimentalMultiplatform")
        }

        jvmMain.dependencies {
            compileOnly("org.jetbrains:annotations:24.1.0")
        }

        commonTest.dependencies {
            implementation(kotlin("test"))
        }
    }
}

tasks.withType(org.jetbrains.kotlin.gradle.tasks.KotlinCompilationTask::class.java) {
    compilerOptions {
        freeCompilerArgs.add("-Xexpect-actual-classes")
    }
}

publishing {
    repositories {
        maven(rootProject.layout.buildDirectory.dir("mvn-repo")) {
            name = "localRepo"
        }
    }
}
