package io.github.nakulov.strata.dagger.ksp

import com.google.devtools.ksp.processing.CodeGenerator
import com.google.devtools.ksp.processing.Dependencies
import com.google.devtools.ksp.processing.Resolver
import com.google.devtools.ksp.processing.SymbolProcessor
import com.google.devtools.ksp.symbol.KSAnnotated
import com.google.devtools.ksp.symbol.KSPropertyDeclaration
import com.squareup.kotlinpoet.ksp.writeTo
import io.github.nakulov.strata.dagger.ksp.code.createEntryFile
import io.github.nakulov.strata.dagger.ksp.entry.ScreenEntryReader

private const val SCREEN_ENTRY = "io.github.nakulov.strata.dagger.entry.ScreenEntry"

internal class ScreenEntryProcessor(
    private val codeGenerator: CodeGenerator,
) : SymbolProcessor {

    private val reader = ScreenEntryReader()

    override fun process(resolver: Resolver): List<KSAnnotated> {
        resolver.getSymbolsWithAnnotation(SCREEN_ENTRY)
            .filterIsInstance<KSPropertyDeclaration>()
            .forEach { property -> generate(property) }
        return emptyList()
    }

    private fun generate(property: KSPropertyDeclaration) {
        val file = createEntryFile(reader.read(property))
        // aggregating: объявление читается при каждой правке модуля. Иначе после правки одного @Component KSP не
        // покажет Dagger созданный раньше модуль экрана, и сборка упадёт.
        val source = requireNotNull(property.containingFile)
        file.writeTo(codeGenerator, Dependencies(aggregating = true, source))
    }
}
