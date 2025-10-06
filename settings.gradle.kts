rootProject.name = "keb"

pluginManagement {
    resolutionStrategy {
        repositories {
            gradlePluginPortal()
        }
    }
}

include("keb-core")
include("data")
include("dataDefinitions")
include("wasm")
