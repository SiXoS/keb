@file:OptIn(ExperimentalWasmDsl::class)

import org.jetbrains.kotlin.gradle.ExperimentalWasmDsl

plugins {
    alias(libs.plugins.kotlinMultiplatform)
}

group = "me.user"
version = "1.0-SNAPSHOT"

repositories {
    mavenCentral()
}

kotlin {
    wasmJs {
        browser()
    }
    sourceSets {
        val generateData = tasks.register<nu.keb.build.StateClassGeneration>("generateData") {

            sourcePackageName = "nu.keb.template.data"

            val dataDefinitionsBuild = project(":dataDefinitions").layout.buildDirectory
            val classesDir = dataDefinitionsBuild.dir("classes/kotlin/main")

            dependsOn(project(":dataDefinitions").tasks.named("classes"))

            sources.from(classesDir)
        }

        kotlin.sourceSets.named("wasmJsMain") {
            kotlin.srcDir(generateData.map { it.outputDirectory })
        }

        wasmJsMain.dependencies {
            implementation(project(":keb-core"))
        }
    }
}

