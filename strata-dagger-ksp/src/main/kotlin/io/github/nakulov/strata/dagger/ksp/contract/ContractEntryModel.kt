package io.github.nakulov.strata.dagger.ksp.contract

import com.squareup.kotlinpoet.MemberName
import com.squareup.kotlinpoet.TypeName

// Объявление контракта: функция и тип, который она создаёт. Дальше чтения типы KSP не идут.
internal data class ContractEntryModel(
    val function: MemberName,
    val contract: TypeName,
    // Тот же тип для указателя и поиска повторов: полное имя без typealias.
    val contractName: String,
)
