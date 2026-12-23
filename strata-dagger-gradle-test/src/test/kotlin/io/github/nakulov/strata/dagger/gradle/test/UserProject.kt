package io.github.nakulov.strata.dagger.gradle.test

import org.gradle.testkit.runner.BuildResult
import org.gradle.testkit.runner.GradleRunner
import java.io.File

private const val PROJECT_DIR = "project"
private const val LOCAL_PROPERTIES = "local.properties"
private const val APP_SCRIPT_PATH = "app-desktop/build.gradle.kts"
private const val APP_MODULE_PATH = "app-desktop/build/generated/ksp/main/kotlin/user/app/StrataAppModule.kt"
private const val APP_PLUGIN = "io.github.nakulov.strata.dagger.app"
private const val MODULE_PLUGIN = "io.github.nakulov.strata.dagger"
private const val ERROR_PREFIX = "e: "
private const val STRATA_APP = "@StrataApp"
private const val SOURCES_DIR = "/kotlin/"

// Исключение KT-TEST-6: настоящую сборку Gradle не подменить, а её вывод не сравнить целиком — в нём пути и время.
// Поэтому тесты сравнивают исходы задач и список экранов в созданном StrataAppModule.
internal class UserProject(
    private val directory: File,
) {

    init {
        File(PROJECT_DIR).copyRecursively(directory)
        // Путь к Android SDK: на машине разработчика — из local.properties репозитория, в CI — из ANDROID_HOME.
        val localProperties = getRepositoryRoot().resolve(LOCAL_PROPERTIES)
        if (localProperties.exists()) {
            localProperties.copyTo(directory.resolve(LOCAL_PROPERTIES))
        }
    }

    // Частая ошибка: приложение подключает плагин модуля экранов вместо плагина приложения.
    fun replaceAppPlugin() {
        val script = directory.resolve(APP_SCRIPT_PATH)
        val text = script.readText()
        script.writeText(text.replace(APP_PLUGIN, MODULE_PLUGIN))
    }

    // Собирает проект. Аргументы — задачи, как в командной строке Gradle, и свойства `-P`.
    fun createBuild(arguments: List<String>): UserBuild {
        val result = createRunner(arguments).build()
        val outcomes = arguments.filter { argument -> argument.startsWith(prefix = ":") }
            .map { path -> findOutcome(result, path) }
        return UserBuild(outcomes = outcomes, screens = readAppScreens())
    }

    // Собирает проект, который не должен собраться. Возвращает только ошибки процессора Strata: рядом Dagger пишет
    // свои — о том, что StrataAppModule не создан. Путь папки убран: она у каждого запуска своя.
    fun findStrataErrors(arguments: List<String>): List<String> {
        val result = createRunner(arguments).buildAndFail()
        return result.output
            .lines()
            .filter { line -> line.startsWith(ERROR_PREFIX) && STRATA_APP in line }
            .map { line -> line.substringAfterLast(SOURCES_DIR) }
    }

    private fun createRunner(arguments: List<String>): GradleRunner {
        val root = getRepositoryRoot()
        val version = System.getProperty(/* key = */ "strata.version")
        val modules = System.getProperty(/* key = */ "strata.modules")
        // Без кеша сборки: иначе исход задачи зависел бы от того, что уже собирали на этой машине.
        val options = listOf(
            "-PstrataRoot=$root",
            "-PstrataVersion=$version",
            "-PstrataModules=$modules",
            "--no-build-cache",
        )
        // Папка Gradle — как у самой сборки: иначе тест каждый раз скачивал бы Android-плагин и Compose заново.
        return GradleRunner.create()
            .withProjectDir(directory)
            .withTestKitDir(File(System.getProperty(/* key = */ "strata.gradleHome")))
            .withArguments(arguments + options)
    }

    private fun findOutcome(result: BuildResult, path: String): String {
        val task = result.task(path)
        return task?.outcome
            .toString()
    }

    private fun readAppScreens(): List<String> {
        return directory.resolve(APP_MODULE_PATH)
            .readLines()
            .filter { line -> line.endsWith(suffix = "EntryModule::class,") }
            .map { line -> line.trim() }
    }

    private fun getRepositoryRoot(): File {
        return File(/* pathname = */ "..").canonicalFile
    }
}
