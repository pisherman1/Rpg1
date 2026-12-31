plugins {
    id("org.jetbrains.kotlin.multiplatform")
}

kotlin {
    @OptIn(org.jetbrains.kotlin.gradle.ExperimentalWasmDsl::class)
    wasmJs {
        moduleName = "dungeon-delver"
        browser {
            commonWebpackConfig {
                outputFileName = "dungeon-delver.js"
            }
        }
        binaries.executable()
    }
    sourceSets {
        wasmJsMain {
            dependencies {
                implementation(project(":ui"))
                implementation("org.jetbrains.kotlinx:kotlinx-browser:0.3")
            }
        }
    }
}
