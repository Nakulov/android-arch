package io.github.nakulov.strata.dagger.ksp.entry

// Чем закончилось чтение объявления.
internal sealed interface EntryReading {

    data class Ready(
        val entry: ScreenEntryModel,
    ) : EntryReading

    // Тип ещё не найден: его может создать другой процессор.
    data object Unresolved : EntryReading

    // Аннотация стоит не на объявлении экрана.
    data object NotScreenEntry : EntryReading
}
