package io.github.nakulov.strata.dagger.ksp.contract

import com.google.devtools.ksp.processing.CodeGenerator
import com.google.devtools.ksp.processing.Dependencies
import com.google.devtools.ksp.processing.KSPLogger
import com.google.devtools.ksp.processing.Resolver
import com.google.devtools.ksp.symbol.KSFunctionDeclaration
import com.squareup.kotlinpoet.ksp.writeTo
import io.github.nakulov.strata.dagger.ksp.code.createContractIndexFile
import io.github.nakulov.strata.dagger.ksp.duplicate.OwnDeclarations
import io.github.nakulov.strata.dagger.ksp.index.IndexedContract
import io.github.nakulov.strata.dagger.ksp.symbol.StrataTypes

// Контракты самого модуля: для каждого объявления создаёт модуль Dagger и указатель.
internal class ContractEntries(
    private val codeGenerator: CodeGenerator,
    private val logger: KSPLogger,
    private val ownDeclarations: OwnDeclarations,
) {

    val contracts: Set<IndexedContract>
        get() = ownContracts

    // Объявления последнего прохода, тип которых ещё не найден: KSP покажет их на следующем.
    val unresolved: List<KSFunctionDeclaration>
        get() = unresolvedFunctions

    private val reader = ContractEntryReader()
    private val ownContracts = mutableSetOf<IndexedContract>()
    private var unresolvedFunctions = emptyList<KSFunctionDeclaration>()

    // Создаёт код объявлений этого прохода.
    fun processNew(resolver: Resolver) {
        val readings = resolver.getSymbolsWithAnnotation(StrataTypes.CONTRACT_ENTRY)
            .filterIsInstance<KSFunctionDeclaration>()
            .associateWith { function -> reader.read(function) }
        readings.forEach { (function, reading) -> applyReading(function, reading) }
        unresolvedFunctions = readings.filterValues { reading -> reading == ContractReading.Unresolved }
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
        val contractFunction = entry.function
        val names = ContractNames(contractFunction)
        val ownContract = IndexedContract(
            module = names.module,
            contract = entry.contractName,
            entry = contractFunction.canonicalName,
        )
        val indexFile = createContractIndexFile(
            ownContract.module,
            ownContract.contract,
            ownContract.entry,
        )
        createContractFile(entry, names).writeTo(codeGenerator, dependencies)
        indexFile.writeTo(codeGenerator, dependencies)
        ownContracts += ownContract
        ownDeclarations.add(ownContract.declared)
    }
}
