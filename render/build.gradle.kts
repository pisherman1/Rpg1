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
            kotlin.srcDir("src/main/kotlin")
            dependencies {
                api(project(":core"))
            }
        }
        jvmTest {
            kotlin.srcDir("src/test/kotlin")
            // The core test sources provide the game-playing Bot used by render tests.
            kotlin.srcDir("../core/src/test/kotlin")
            dependencies {
                implementation(kotlin("test"))
            }
        }
    }
}

tasks.named<Test>("jvmTest") {
    useJUnitPlatform()
    filter { includeTestsMatching("com.rpg1.render.*") }
}
