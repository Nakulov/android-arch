package io.github.nakulov.strata.dagger.gradle.module

import com.android.build.api.dsl.KotlinMultiplatformAndroidLibraryTarget
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension

// Dagger создаёт фабрики на Java: без этого Android-цель KMP их не скомпилирует. Отдельный файл: в модуле без
// Android-плагина его классов нет, и упоминать их можно только в коде, который там не выполняется.
internal fun enableAndroidJava(kotlin: KotlinMultiplatformExtension) {
    kotlin.targets
        .withType(KotlinMultiplatformAndroidLibraryTarget::class.java)
        .configureEach { target -> target.withJava() }
}
