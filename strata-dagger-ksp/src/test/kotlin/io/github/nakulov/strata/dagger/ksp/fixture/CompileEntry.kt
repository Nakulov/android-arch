package io.github.nakulov.strata.dagger.ksp.fixture

import androidx.compose.compiler.plugins.kotlin.ComposePluginRegistrar
import com.google.devtools.ksp.processing.SymbolProcessorProvider
import com.tschuchort.compiletesting.JvmCompilationResult
import com.tschuchort.compiletesting.KotlinCompilation
import com.tschuchort.compiletesting.SourceFile
import com.tschuchort.compiletesting.configureKsp
import com.tschuchort.compiletesting.kspSourcesDir
import dagger.internal.codegen.KspComponentProcessor
import io.github.nakulov.strata.dagger.ksp.ScreenEntryProcessorProvider
import org.jetbrains.kotlin.compiler.plugin.ExperimentalCompilerApi

private const val ERROR_PREFIX = "e: "
private const val SOURCES_DIR = "/sources/"
private const val KSP_FAILED = "e: Error occurred in KSP, check log for detail"

// Исключение KT-TEST-6: результат компиляции не сравнить с ожидаемым целиком — в нём папки и классы запуска, поэтому
// тесты сравнивают код выхода, строки ошибок и тексты созданных файлов.
@OptIn(ExperimentalCompilerApi::class)
internal fun compileEntry(vararg sources: String): CompiledEntry {
    val compilation = KotlinCompilation()
    compilation.sources = sources.mapIndexed { index, code -> SourceFile.kotlin(name = "Source$index.kt", code) }
    compilation.inheritClassPath = true
    compilation.jvmTarget = "17"
    compilation.compilerPluginRegistrars = listOf(ComposePluginRegistrar())
    compilation.configureKsp {
        symbolProcessorProviders += ScreenEntryProcessorProvider()
        symbolProcessorProviders += KspComponentProcessor.Provider()
        symbolProcessorProviders += SymbolProcessorProvider { environment ->
            OtherProcessor(environment.codeGenerator)
        }
    }
    val result = compilation.compile()
    val files = compilation.kspSourcesDir
        .walkTopDown()
        .filter { file -> file.isFile }
        .associate { file -> file.name to file.readText() }
    val exitCode = result.exitCode
    return CompiledEntry(outcome = listOf(exitCode.name) + result.findErrors(), files)
}

@OptIn(ExperimentalCompilerApi::class)
private fun JvmCompilationResult.findErrors(): List<String> {
    return messages.lines()
        .filter { line -> line.startsWith(ERROR_PREFIX) && line != KSP_FAILED }
        .map { line -> line.substringAfterLast(SOURCES_DIR) }
}
