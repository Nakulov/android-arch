package io.github.nakulov.strata.dagger.ksp.contract

import com.google.devtools.ksp.isPrivate
import com.google.devtools.ksp.symbol.FunctionKind
import com.google.devtools.ksp.symbol.KSClassDeclaration
import com.google.devtools.ksp.symbol.KSFunctionDeclaration
import com.google.devtools.ksp.symbol.KSType
import com.squareup.kotlinpoet.ksp.toTypeName
import io.github.nakulov.strata.dagger.ksp.symbol.expandAlias
import io.github.nakulov.strata.dagger.ksp.symbol.findSuperClass
import io.github.nakulov.strata.dagger.ksp.symbol.getExpandedName
import io.github.nakulov.strata.dagger.ksp.symbol.getQualifiedName
import io.github.nakulov.strata.dagger.ksp.symbol.isUnresolved
import io.github.nakulov.strata.dagger.ksp.symbol.toMemberName

private const val SCREEN_CONTRACT = "io.github.nakulov.strata.navigation.contract.ScreenContract"
private const val NOT_CONTRACT_ENTRY =
    "@ContractEntry ставится на функцию верхнего уровня без параметров с результатом ScreenContract"
private const val PRIVATE_ENTRY = "Контракт не может быть private: сделай его internal"

// Читает функцию с @ContractEntry в модель.
internal class ContractEntryReader {

    fun read(function: KSFunctionDeclaration): ContractReading {
        val contract = requireNotNull(function.returnType).resolve()
        if (contract.isUnresolved()) return ContractReading.Unresolved
        val message = findMessage(function, contract)
        return if (message == null) {
            val entry = ContractEntryModel(
                function = function.toMemberName(),
                contract = contract.expandAlias()
                    .toTypeName(),
                contractName = contract.getExpandedName(),
            )
            ContractReading.Ready(entry = entry)
        } else {
            ContractReading.Rejected(message = message)
        }
    }

    private fun findMessage(function: KSFunctionDeclaration, contract: KSType): String? {
        return when {
            !isPlainFunction(function) || !isContract(contract) -> NOT_CONTRACT_ENTRY
            function.isPrivate() -> PRIVATE_ENTRY
            else -> null
        }
    }

    // Созданный модуль вызывает функцию без аргументов: получателя и параметров типа взять неоткуда.
    private fun isPlainFunction(function: KSFunctionDeclaration): Boolean {
        return function.functionKind == FunctionKind.TOP_LEVEL &&
            function.parameters.isEmpty() &&
            function.typeParameters.isEmpty() &&
            function.extensionReceiver == null
    }

    private fun isContract(type: KSType): Boolean {
        val expanded = type.expandAlias()
        val declaration = expanded.declaration as? KSClassDeclaration ?: return false
        val isScreenContract = expanded.getQualifiedName() == SCREEN_CONTRACT
        val isNullable = type.isMarkedNullable || expanded.isMarkedNullable
        return !isNullable && (isScreenContract || declaration.findSuperClass(SCREEN_CONTRACT) != null)
    }
}
