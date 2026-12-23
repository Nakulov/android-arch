package io.github.nakulov.strata.dagger.gradle.module

import org.gradle.api.Project

// Вызывает moduleConsumer, когда к модулю подключён Kotlin: порядок плагинов в блоке plugins не важен.
internal fun Project.onKotlinModule(moduleConsumer: (KotlinModule) -> Unit) {
    pluginManager.withPlugin(KotlinModule.MULTIPLATFORM_PLUGIN) { moduleConsumer(MultiplatformModule(project)) }
    pluginManager.withPlugin(KotlinModule.JVM_PLUGIN) { moduleConsumer(JvmModule(project)) }
    pluginManager.withPlugin(KotlinModule.ANDROID_APP_PLUGIN) { moduleConsumer(AndroidModule(project)) }
    pluginManager.withPlugin(KotlinModule.ANDROID_LIBRARY_PLUGIN) { moduleConsumer(AndroidModule(project)) }
}
