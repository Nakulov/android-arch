import org.jetbrains.kotlin.gradle.dsl.abi.ExperimentalAbiValidation

plugins {
    alias(libs.plugins.strata.jvm.library)
}

kotlin {
    // Публикуется и подключается потребителем: публичный API под контролем, как у strata.library.
    @OptIn(ExperimentalAbiValidation::class)
    abiValidation()
}

tasks.check {
    dependsOn("checkLegacyAbi")
}

dependencies {
    implementation(libs.ksp.api)
    implementation(libs.kotlinpoet.ksp)
    implementation(libs.dagger)
    // Созданный код — вход Dagger: потребитель подключает один strata-dagger-ksp, KSP находит оба процессора.
    implementation(libs.dagger.compiler)

    // Процессор ищет классы по полным именам: тесты на настоящей strata-dagger падают, если класс переименован.
    testImplementation(projects.strataDagger)
    testImplementation(libs.kctfork.ksp)
    testImplementation(libs.compose.compiler.plugin)
}

// Порог — замер (KT-TEST-7): поднимается, не снижается.
standards {
    coverageMinBound = 100
}

kover {
    currentProject {
        instrumentation {
            // Тесты запускают компилятор Kotlin внутри JVM: с инструментированием он падает с ClassCastException.
            excludedClasses.add("org.jetbrains.kotlin.*")
        }
    }
}
