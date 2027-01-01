import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import java.util.Properties

plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.androidMultiplatformLibrary)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.ksp)
    alias(libs.plugins.room)
}

abstract class GenerateServerUrlTask : DefaultTask() {
    @get:Input
    @get:Optional
    abstract val serverUrl: Property<String>

    @get:OutputDirectory
    abstract val outputDir: DirectoryProperty

    @TaskAction
    fun generate() {
        val url = serverUrl.orNull?.trim()?.removeSuffix("/")
        if (url == null || !url.matches(Regex("https?://[A-Za-z0-9.:\\[\\]-]+"))) {
            throw GradleException(
                "Set the backend address in local.properties, for example: server.url=http://localhost:8080"
            )
        }
        outputDir.file("ServerUrl.kt").get().asFile.writeText(
            """
            package com.yehorsk.medical_platform_mobile.core.data.network

            internal const val SERVER_URL = "$url"
            """.trimIndent() + "\n"
        )
    }
}

val generateServerUrl by tasks.registering(GenerateServerUrlTask::class) {
    serverUrl = providers
        .fileContents(rootProject.layout.projectDirectory.file("local.properties"))
        .asText
        .map { text -> Properties().apply { load(text.reader()) }.getProperty("server.url").orEmpty() }
    outputDir = layout.buildDirectory.dir("generated/serverUrl")
}

kotlin {
    
    jvm("desktop")
    
    android {
       namespace = "com.yehorsk.medical_platform_mobile.shared"
       compileSdk = libs.versions.android.compileSdk.get().toInt()
       minSdk = libs.versions.android.minSdk.get().toInt()

       androidResources.enable = true
    
       compilerOptions {
           jvmTarget = JvmTarget.JVM_11
       }
       androidResources {
           enable = true
       }
       withHostTest {
           isIncludeAndroidResources = true
       }
    }
    
    sourceSets {
        val desktopMain by getting{
            dependencies {
                implementation(libs.ktor.client.okhttp)
            }
        }
        androidMain.dependencies {
            implementation(libs.androidx.lifecycle.process)
            implementation(libs.compose.uiToolingPreview)
            implementation(libs.koin.android)
            implementation(libs.ktor.client.okhttp)
            implementation(libs.koin.androidx.navigation)
            implementation(libs.koin.androidx.compose)
            implementation(libs.androidx.activity.compose)

            // Firebase
            implementation(project.dependencies.platform(libs.firebase.bom))
            implementation(libs.firebase.messaging)

            implementation(libs.androidx.paging.runtime)
        }
        commonMain.configure {
            kotlin.srcDir(generateServerUrl)
        }
        commonMain.dependencies {
            implementation(libs.compose.runtime)
            implementation(libs.compose.foundation)
            implementation(libs.compose.material3)
            implementation(libs.compose.ui)
            implementation(libs.compose.components.resources)
            implementation(libs.compose.uiToolingPreview)
            implementation(libs.androidx.lifecycle.viewmodelCompose)
            implementation(libs.androidx.lifecycle.runtimeCompose)

            implementation(libs.kotlinx.datetime)

            implementation(libs.koin.core)
            implementation(libs.koin.compose)
            implementation(libs.koin.compose.viewmodel)

            implementation(libs.jetbrains.compose.navigation)
            implementation(libs.jetbrains.compose.backhandler)

            implementation(libs.datastore.preferences)

            implementation(libs.bundles.ktor.common)

            implementation(libs.touchlab.kermit)

            implementation(libs.kizitonwose.calendar)

            implementation(libs.androidx.paging.common)
            implementation(libs.androidx.paging.compose)

            implementation(libs.jetbrains.navigationevent)

            implementation(libs.material3.adaptive)
            implementation(libs.material3.adaptive.layout)
            implementation(libs.material3.adaptive.navigation)
            implementation(libs.material3.adaptive.navigation.suite)
            implementation(libs.material3.window.size.class1)
            implementation(libs.material.icons)

            implementation(libs.filekit.core)
            implementation(libs.filekit.coil)
            implementation(libs.filekit.dialogs)
            implementation(libs.filekit.dialogs.compose)

            implementation(libs.androidx.room.runtime)
            implementation(libs.androidx.sqlite.bundled)

            implementation(libs.nucleus.pdfium)
        }
        commonTest.dependencies {
            implementation(libs.kotlin.test)
        }
        val desktopTest by getting {
            dependencies {
                implementation(compose.desktop.currentOs)
                implementation(libs.kotlinx.coroutinesSwing)
            }
        }
    }
}

compose.resources {
    publicResClass = true
    nameOfResClass = "UiRes"
    packageOfResClass = "medicalplatformmobile.shared.generated.resources"
}

room {
    schemaDirectory("$projectDir/schemas")
}

dependencies {
    androidRuntimeClasspath(libs.compose.uiTooling)
    add("kspAndroid", libs.androidx.room.compiler)
    add("kspDesktop", libs.androidx.room.compiler)
}