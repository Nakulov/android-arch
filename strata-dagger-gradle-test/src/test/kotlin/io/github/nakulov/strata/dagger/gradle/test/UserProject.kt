package io.github.nakulov.strata.dagger.gradle.test

import org.gradle.testkit.runner.BuildResult
import org.gradle.testkit.runner.GradleRunner
import java.io.File

private const val PROJECT_DIR = "project"
private const val APP_MODULE_PATH = "app-desktop/build/generated/ksp/main/kotlin/user/app/StrataAppModule.kt"

// Исключение KT-TEST-6: настоящую сборку Gradle не подменить, а её вывод не сравнить целиком — в нём пути и время.
// Поэтому тесты сравнивают исходы задач и список экранов в созданном StrataAppModule.
internal class UserProject(
    private val directory: File,
) {

    init {
        File(PROJECT_DIR).copyRecursively(directory)
    }

    // Собирает проект. Аргументы — задачи, как в командной строке Gradle, и свойства `-P`.
    fun createBuild(arguments: List<String>): UserBuild {
        val result = createRunner(arguments).build()
        val outcomes = arguments.filter { argument -> argument.startsWith(prefix = ":") }
            .map { path -> findOutcome(result, path) }
        return UserBuild(outcomes = outcomes, screens = readAppScreens())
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
