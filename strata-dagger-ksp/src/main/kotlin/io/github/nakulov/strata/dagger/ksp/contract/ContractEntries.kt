package io.github.nakulov.strata.dagger.ksp.contract

import com.google.devtools.ksp.processing.CodeGenerator
import com.google.devtools.ksp.processing.Dependencies
import com.google.devtools.ksp.processing.KSPLogger
import com.google.devtools.ksp.processing.Resolver
import com.google.devtools.ksp.symbol.KSFunctionDeclaration
import com.squareup.kotlinpoet.ksp.writeTo
import io.github.nakulov.strata.dagger.ksp.symbol.StrataTypes

// Контракты самого модуля: для каждого объявления создаёт модуль Dagger.
internal class ContractEntries(
    private val codeGenerator: CodeGenerator,
    private val logger: KSPLogger,
) {

    private val reader = ContractEntryReader()

    // Создаёт код объявлений этого прохода. Возвращает те, тип которых ещё не найден: KSP покажет их на следующем.
    fun processNew(resolver: Resolver): List<KSFunctionDeclaration> {
        val readings = resolver.getSymbolsWithAnnotation(StrataTypes.CONTRACT_ENTRY)
            .filterIsInstance<KSFunctionDeclaration>()
            .associateWith { function -> reader.read(function) }
        readings.forEach { (function, reading) -> applyReading(function, reading) }
        return readings.filterValues { reading -> reading == ContractReading.Unresolved }
            .keys
            .toList()
    }

    private fun applyReading(function: KSFunctionDeclaration, reading: ContractReading) {
        when (reading) {
            is ContractReading.Ready -> generate(function, reading.entry)
            is ContractReading.Rejected -> logger.error(reading.message, function)
            is ContractReading.Unresolved -> Unit
        }
    }

    private fun generate(function: KSFunctionDeclaration, entry: ContractEntryModel) {
        // aggregating — как у модуля экрана: иначе после правки одного @Component Dagger не увидит созданный модуль.
        val source = requireNotNull(function.containingFile)
        val dependencies = Dependencies(aggregating = true, source)
        val names = ContractNames(entry.function)
        createContractFile(entry, names).writeTo(codeGenerator, dependencies)
    }
}
