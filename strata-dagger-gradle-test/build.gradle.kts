// Проверяет плагин целиком, как у пользователя: собирает проекты из папок project/ и desktop-project/ (без Android) на
// опубликованных модулях. Отдельный модуль, а не тесты плагина: его сборка не видит модулей корня и не опубликовала бы
// их. Не публикуется.
plugins {
    alias(libs.plugins.strata.jvm)
}

val pluginModule = "strata-dagger-gradle"
val publishTask = "publishAllPublicationsToTestKitRepository"
val publishedModules = listOf(
    "strata-core",
    "strata-navigation",
    "strata-screen",
    "strata-dagger",
    "strata-dagger-ksp",
)

dependencies {
    testImplementation(gradleTestKit())
}

tasks.test {
    publishedModules.forEach { module -> dependsOn(":$module:$publishTask") }
    val pluginBuild = gradle.includedBuild(pluginModule)
    dependsOn(pluginBuild.task(":$publishTask"))
    // Публикация меняет имена и даты файлов при каждом запуске, а содержимое — нет. Тесты сравнивают содержимое,
    // поэтому без правок кода берутся из кеша.
    val repositories = (publishedModules + pluginModule)
        .map { module -> rootDir.resolve("$module/build/testkit-repository") }
    val artifacts = repositories.map { repository ->
        fileTree(repository).matching {
            include(
                "**/*.jar",
                "**/*.aar",
                "**/*.pom",
                // По ним Gradle выбирает вариант модуля: на вариантах держится плагин приложения.
                "**/*.module",
            )
        }
    }
    val testProject = layout.projectDirectory
        .dir(/* path = */ "project")
    val desktopProject = layout.projectDirectory
        .dir(/* path = */ "desktop-project")
    val gradleHome = gradle.gradleUserHomeDir
    inputs.files(artifacts)
        .withPropertyName(/* propertyName = */ "publishedModules")
        .withPathSensitivity(PathSensitivity.NONE)
    inputs.dir(testProject)
        .withPropertyName(/* propertyName = */ "testProject")
        .withPathSensitivity(PathSensitivity.RELATIVE)
    inputs.dir(desktopProject)
        .withPropertyName(/* propertyName = */ "desktopProject")
        .withPathSensitivity(PathSensitivity.RELATIVE)
    inputs.file(rootDir.resolve(relative = "gradle/libs.versions.toml"))
        .withPropertyName(/* propertyName = */ "versions")
        .withPathSensitivity(PathSensitivity.NONE)
    systemProperty(/* name = */ "strata.version", version.toString())
    systemProperty(/* name = */ "strata.modules", publishedModules.joinToString(separator = ","))
    systemProperty(/* name = */ "strata.gradleHome", gradleHome.path)
}

// Своего кода у модуля нет: порог покрытия — ноль.
standards {
    coverageMinBound = 0
}
