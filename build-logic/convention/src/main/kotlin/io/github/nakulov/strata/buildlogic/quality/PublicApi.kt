package io.github.nakulov.strata.buildlogic.quality

import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension
import org.jetbrains.kotlin.gradle.dsl.abi.ExperimentalAbiValidation

private const val CHECK_TASK = "check"
private const val CHECK_ABI_TASK = "checkLegacyAbi"

// Валидация ABI в KGP экспериментальная; отдельный binary-compatibility-validator отклонён — развитие ушло в KGP.
@OptIn(ExperimentalAbiValidation::class)
internal fun Project.configurePublicApi() {
    extensions.configure<KotlinMultiplatformExtension> {
        explicitApi()
        abiValidation()
    }
    tasks.named(CHECK_TASK) {
        dependsOn(CHECK_ABI_TASK)
    }
}
