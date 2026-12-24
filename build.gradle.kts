// Плагин Kotlin и плагин Dagger загружаются один раз на всю сборку. Без этого блока модули sample/dagger загрузили бы
// их заново, и Kotlin предупредил бы: «The Kotlin Gradle plugin was loaded multiple times».
plugins {
    alias(libs.plugins.strata.library) apply false
    alias(libs.plugins.strata.dagger) apply false
}

// strata-dagger-gradle — отдельная сборка: команды корня сами в неё не заходят. Без этих задач CI и выпуск
// пропустили бы плагин.
val pluginBuild: IncludedBuild = gradle.includedBuild(/* name = */ "strata-dagger-gradle")

listOf(
    "build",
    "check",
    "publish",
    "publishToMavenLocal",
).forEach { taskName ->
    tasks.register(taskName) {
        dependsOn(pluginBuild.task(":$taskName"))
    }
}
