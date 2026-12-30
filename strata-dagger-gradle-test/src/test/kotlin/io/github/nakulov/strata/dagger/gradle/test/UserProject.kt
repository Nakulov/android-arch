package io.github.nakulov.strata.dagger.gradle.test

import org.gradle.testkit.runner.BuildResult
import org.gradle.testkit.runner.GradleRunner
import java.io.File

private const val LOCAL_PROPERTIES = "local.properties"
private const val APP_SCRIPT_PATH = "app-desktop/build.gradle.kts"
private const val ANDROID_MODULE_PATH = "app-android/build/generated/ksp/debug/kotlin/user/app/StrataAppModule.kt"
private const val RELEASE_MINIFY = ":app-android:minifyReleaseWithR8"
private const val MAPPING_PATH = "app-android/build/outputs/mapping/release/mapping.txt"
private const val MAPPING_ARROW = " -> "
private const val ROUTE_PREFIX = "route: "
private const val SUGGEST_PREFIX = "suggest: "
private const val CONTRACT_PREFIX = "contract: "
private const val APP_PLUGIN = "io.github.nakulov.strata.dagger.app"
private const val MODULE_PLUGIN = "io.github.nakulov.strata.dagger"
private const val ERROR_PREFIX = "e: "
private const val WARNING_PREFIX = "w: "
private const val UNUSED_TEXT = "никто не использует"
private const val SOURCES_DIR = "/kotlin/"

// Модули экранов и контрактов в списках созданного StrataAppModule.
private val MODULE_SUFFIXES = listOf("EntryModule::class,", "ContractModule::class,")

// Исключение KT-TEST-6: настоящую сборку Gradle не подменить, а её вывод не сравнить целиком — в нём пути и время.
// Поэтому тесты сравнивают исходы задач, экраны и контракты приложений. Android-приложение в тесте не запустить: его
// экраны и контракты — из созданного StrataAppModule. source — папка модуля, из которой копируется проект.
internal class UserProject(
    private val directory: File,
    source: String,
) {

    init {
        File(source).copyRecursively(directory)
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

    // Правка исходников между сборками: путь от корня проекта → новый текст, null — удалить файл.
    fun replaceSources(sources: Map<String, String?>) {
        sources.forEach { (path, text) ->
            val file = directory.resolve(path)
            if (text == null) {
                file.delete()
            } else {
                file.parentFile.mkdirs()
                file.writeText(text)
            }
        }
    }

    // Собирает проект. Аргументы — задачи, как в командной строке Gradle, и свойства `-P`.
    fun createBuild(arguments: List<String>): UserBuild {
        val result = createRunner(arguments).build()
        val outcomes = arguments.filter { argument -> argument.startsWith(prefix = ":") }
            .map { path -> findOutcome(result, path) }
        return UserBuild(
            outcomes = outcomes,
            androidModules = findAndroidModules(arguments),
            desktopRoutes = findPrinted(result, ROUTE_PREFIX),
            suggestRoutes = findPrinted(result, SUGGEST_PREFIX),
            contractRoutes = findPrinted(result, CONTRACT_PREFIX),
        )
    }

    // Собирает проект, который не должен собраться. Возвращает только ошибки процессора Strata, их отличает text: рядом
    // Dagger пишет свои — о том, что StrataAppModule не создан.
    fun findStrataErrors(arguments: List<String>, text: String): List<String> {
        val result = createRunner(arguments).buildAndFail()
        return findMessages(
            result,
            ERROR_PREFIX,
            text,
        )
    }

    // Собирает проект и возвращает предупреждения о классах, которые никто не использует.
    fun findUnusedWarnings(arguments: List<String>): List<String> {
        val result = createRunner(arguments).build()
        return findMessages(
            result,
            WARNING_PREFIX,
            UNUSED_TEXT,
        )
    }

    // Собирает релиз с R8 и возвращает имена классов classes в нём — из карты R8. Удалённого класса в списке нет.
    fun findReleaseNames(classes: List<String>): List<String> {
        createRunner(listOf(RELEASE_MINIFY)).build()
        val lines = directory.resolve(MAPPING_PATH)
            .readLines()
        return classes.flatMap { name -> findMappedNames(lines, prefix = name + MAPPING_ARROW) }
    }

    // Строка класса в карте: `исходное имя -> имя в релизе:`.
    private fun findMappedNames(lines: List<String>, prefix: String): List<String> {
        return lines.filter { line -> line.startsWith(prefix) }
            .map { line -> line.removeSurrounding(prefix, suffix = ":") }
    }

    // Путь папки убран: она у каждого запуска своя.
    private fun findMessages(
        result: BuildResult,
        prefix: String,
        text: String,
    ): List<String> {
        return result.output
            .lines()
            .filter { line -> line.startsWith(prefix) && text in line }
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

    private fun findAndroidModules(arguments: List<String>): List<String> {
        // Файл остаётся от прошлой сборки той же папки: читать его можно, только если приложение собирали сейчас.
        if (ANDROID_ASSEMBLE !in arguments) return emptyList()
        return directory.resolve(ANDROID_MODULE_PATH)
            .readLines()
            .filter { line -> MODULE_SUFFIXES.any { suffix -> line.endsWith(suffix) } }
            .map { line -> line.trim() }
    }

    private fun findPrinted(result: BuildResult, prefix: String): List<String> {
        return result.output
            .lines()
            .filter { line -> line.startsWith(prefix) }
            .map { line -> line.removePrefix(prefix) }
    }

    private fun getRepositoryRoot(): File {
        return File(/* pathname = */ "..").canonicalFile
    }
}
