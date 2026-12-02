plugins {
    alias(libs.plugins.kotlinJvm)
    alias(libs.plugins.ktlint)
    alias(libs.plugins.detekt)
}

dependencies {
    testImplementation(libs.konsist)
    testImplementation(libs.kotlin.test)
}

tasks.test {
    // The rules read the sources of the other modules, which Gradle does not know about.
    listOf("shared/domain", "shared/data", "designsystem", "composeApp").forEach { module ->
        inputs.dir(rootProject.file("$module/src"))
    }
}

detekt {
    source.setFrom("src")
    config.setFrom(rootProject.file("config/detekt/detekt.yml"))
    buildUponDefaultConfig = true
}
