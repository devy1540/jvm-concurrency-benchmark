plugins {
    alias(libs.plugins.kotlin.jvm)
    `java-library`
}

kotlin {
    jvmToolchain(25)
}

dependencies {
    api(libs.hikaricp)
    runtimeOnly(libs.mysql.connector)
}
