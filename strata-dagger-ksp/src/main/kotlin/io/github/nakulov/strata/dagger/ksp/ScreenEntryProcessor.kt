package io.github.nakulov.strata.dagger.ksp

import com.google.devtools.ksp.processing.CodeGenerator
import com.google.devtools.ksp.processing.Dependencies
import com.google.devtools.ksp.processing.KSPLogger
import com.google.devtools.ksp.processing.Resolver
import com.google.devtools.ksp.processing.SymbolProcessor
import com.google.devtools.ksp.symbol.KSAnnotated
import com.google.devtools.ksp.symbol.KSPropertyDeclaration
import com.squareup.kotlinpoet.ksp.writeTo
import io.github.nakulov.strata.dagger.ksp.code.EntryNames
import io.github.nakulov.strata.dagger.ksp.code.createEntryFile
import io.github.nakulov.strata.dagger.ksp.code.createIndexFile
import io.github.nakulov.strata.dagger.ksp.entry.EntryReading
import io.github.nakulov.strata.dagger.ksp.entry.ScreenEntryModel
import io.github.nakulov.strata.dagger.ksp.entry.ScreenEntryReader

private const val SCREEN_ENTRY = "io.github.nakulov.strata.dagger.entry.ScreenEntry"
private const val NOT_SCREEN_ENTRY = "@ScreenEntry ставится на свойство верхнего уровня со значением screenEntry<…>(…)"

internal class ScreenEntryProcessor(
    private val codeGenerator: CodeGenerator,
    private val logger: KSPLogger,
) : SymbolProcessor {

    private val reader = ScreenEntryReader()

    // Возвращает объявления, у которых тип ещё не найден: KSP покажет их на следующем проходе. Тип не появился —
    // ошибку на исходной строке показывает компилятор.
    override fun process(resolver: Resolver): List<KSAnnotated> {
        val readings = resolver.getSymbolsWithAnnotation(SCREEN_ENTRY)
            .filterIsInstance<KSPropertyDeclaration>()
            .associateWith { property -> reader.read(property) }
        readings.forEach { (property, reading) -> applyReading(property, reading) }
        return readings.filterValues { reading -> reading == EntryReading.Unresolved }
            .keys
            .toList()
    }

    private fun applyReading(property: KSPropertyDeclaration, reading: EntryReading) {
        when (reading) {
            is EntryReading.Ready -> generate(property, reading.entry)
            is EntryReading.NotScreenEntry -> logger.error(NOT_SCREEN_ENTRY, property)
            is EntryReading.Unresolved -> Unit
        }
    }

    private fun generate(property: KSPropertyDeclaration, entry: ScreenEntryModel) {
        // aggregating: объявление читается при каждой правке модуля. Иначе после правки одного @Component KSP не
        // покажет Dagger созданный раньше модуль экрана, и сборка упадёт.
        val source = requireNotNull(property.containingFile)
        val dependencies = Dependencies(aggregating = true, source)
        val names = EntryNames(entry.property)
        createEntryFile(entry, names).writeTo(codeGenerator, dependencies)
        createIndexFile(names.module).writeTo(codeGenerator, dependencies)
    }
}
