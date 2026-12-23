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
