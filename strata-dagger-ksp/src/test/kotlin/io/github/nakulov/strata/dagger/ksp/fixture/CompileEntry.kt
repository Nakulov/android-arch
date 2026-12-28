package io.github.nakulov.strata.dagger.ksp.fixture

import androidx.compose.compiler.plugins.kotlin.ComposePluginRegistrar
import com.google.devtools.ksp.processing.SymbolProcessorProvider
import com.tschuchort.compiletesting.JvmCompilationResult
import com.tschuchort.compiletesting.KotlinCompilation
import com.tschuchort.compiletesting.SourceFile
import com.tschuchort.compiletesting.configureKsp
import com.tschuchort.compiletesting.kspProcessorOptions
import com.tschuchort.compiletesting.kspSourcesDir
import dagger.internal.codegen.KspComponentProcessor
import io.github.nakulov.strata.dagger.ksp.ScreenEntryProcessorProvider
import org.jetbrains.kotlin.compiler.plugin.ExperimentalCompilerApi
import java.io.File

private const val ERROR_PREFIX = "e: "
private const val KSP_WARNING_PREFIX = "w: [ksp] "
private const val SOURCES_DIR = "/sources/"
private const val ANDROID_CLASSPATH = "strata.androidClasspath"
private const val KSP_FAILED = "e: Error occurred in KSP, check log for detail"

// Исключение KT-TEST-6: результат компиляции не сравнить с ожидаемым целиком — в нём папки и классы запуска, поэтому
// тесты сравнивают код выхода, строки ошибок и тексты созданных файлов.
internal fun compileEntry(vararg sources: String): CompiledEntry {
    return compile(sources.toList())
}

// Как compileEntry, но с собранным раньше модулем в classpath — так приложение или другой модуль видит подключённый
// модуль — и с настройками, которые процессору передаёт Gradle-плагин.
internal fun compileWithLibrary(
    library: CompiledEntry,
    vararg sources: String,
    options: Map<String, String> = emptyMap(),
): CompiledEntry {
    return compile(
        sources.toList(),
        library.classpath,
        options,
    )
}

// Как compileEntry, но на классах Android вместо десктопных: объявления Activity есть только там.
internal fun compileAndroid(vararg sources: String): CompiledEntry {
    val classpath = System.getProperty(ANDROID_CLASSPATH)
        .split(File.pathSeparator)
        .map { path -> File(path) }
    return compile(
        sources.toList(),
        classpath,
        isDesktop = false,
    )
}

// Как compileAndroid, но с собранным раньше модулем в classpath; классы Android в нём уже есть.
internal fun compileAndroidWithLibrary(library: CompiledEntry, vararg sources: String): CompiledEntry {
    return compile(
        sources.toList(),
        library.classpath,
        isDesktop = false,
    )
}

@OptIn(ExperimentalCompilerApi::class)
private fun compile(
    sources: List<String>,
    classpath: List<File> = emptyList(),
    options: Map<String, String> = emptyMap(),
    isDesktop: Boolean = true,
): CompiledEntry {
    val compilation = KotlinCompilation()
    compilation.sources = sources.mapIndexed { index, code -> SourceFile.kotlin(name = "Source$index.kt", code) }
    compilation.inheritClassPath = isDesktop
    compilation.classpaths = classpath
    compilation.jvmTarget = "17"
    compilation.compilerPluginRegistrars = listOf(ComposePluginRegistrar())
    compilation.configureKsp {
        symbolProcessorProviders += ScreenEntryProcessorProvider()
        symbolProcessorProviders += KspComponentProcessor.Provider()
        symbolProcessorProviders += SymbolProcessorProvider { environment ->
            OtherProcessor(environment.codeGenerator)
        }
    }
    compilation.kspProcessorOptions = options.toMutableMap()
    val result = compilation.compile()
    val files = compilation.kspSourcesDir
        .walkTopDown()
        .filter { file -> file.isFile }
        .associate { file -> file.name to file.readText() }
    val exitCode = result.exitCode
    return CompiledEntry(
        outcome = listOf(exitCode.name) + result.findProblems(),
        files,
        classpath = classpath + result.outputDirectory,
    )
}

@OptIn(ExperimentalCompilerApi::class)
private fun JvmCompilationResult.findProblems(): List<String> {
    return messages.lines()
        .filter { line -> isProblem(line) }
        .map { line -> line.substringAfterLast(SOURCES_DIR) }
}

// Предупреждения — только процессоров: предупреждения компилятора о коде случая спекам не нужны.
private fun isProblem(line: String): Boolean {
    val isError = line.startsWith(ERROR_PREFIX) && line != KSP_FAILED
    return isError || line.startsWith(KSP_WARNING_PREFIX)
}
