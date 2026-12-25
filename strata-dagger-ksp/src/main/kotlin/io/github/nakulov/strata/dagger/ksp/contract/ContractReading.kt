package io.github.nakulov.strata.dagger.ksp.contract

// Чем закончилось чтение объявления контракта.
internal sealed interface ContractReading {

    data class Ready(
        val entry: ContractEntryModel,
    ) : ContractReading

    // Тип ещё не найден: его может создать другой процессор.
    data object Unresolved : ContractReading

    data class Rejected(
        val message: String,
    ) : ContractReading
}
