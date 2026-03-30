plugins {
    alias(libs.plugins.kotlin.jvm)
    application
}

kotlin {
    jvmToolchain(25)
}

application {
    mainClass = "com.example.virtualkoroutine.benchmark.BenchmarkRunnerKt"
}

dependencies {
    implementation(project(":common"))
    implementation(project(":virtual-thread"))
    implementation(project(":coroutine"))
}
