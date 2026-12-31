plugins {
    id("org.jetbrains.kotlin.multiplatform")
}

kotlin {
    jvm()
    @OptIn(org.jetbrains.kotlin.gradle.ExperimentalWasmDsl::class)
    wasmJs {
        browser()
    }
    sourceSets {
        commonMain {
            dependencies {
                api(project(":core"))
                api(project(":render"))
                api(project(":audio"))
            }
        }
    }
}
