rootProject.name = "virtual-koroutine"

pluginManagement {
    repositories {
        gradlePluginPortal()
        mavenCentral()
    }
}

include("common", "virtual-thread", "coroutine", "benchmark", "app")
