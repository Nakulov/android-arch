package io.github.nakulov.strata.dagger.gradle.module

import org.gradle.api.Project

// Вызывает moduleConsumer, когда к модулю подключён Kotlin: порядок плагинов в блоке plugins не важен.
internal fun Project.onKotlinModule(moduleConsumer: (KotlinModule) -> Unit) {
    pluginManager.withPlugin(KotlinModule.JVM_PLUGIN) { moduleConsumer(JvmModule()) }
}
