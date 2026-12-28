package io.github.nakulov.strata.dagger.ksp.activity

// Чем закончилось чтение класса с @ActivityEntry.
internal sealed interface ActivityReading {

    data class Ready(
        val entry: ActivityEntryModel,
    ) : ActivityReading

    // Тип ещё не найден: его может создать другой процессор.
    data object Unresolved : ActivityReading

    data class Rejected(
        val messages: List<String>,
    ) : ActivityReading
}
