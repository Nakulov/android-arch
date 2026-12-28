package io.github.nakulov.strata.dagger.ksp.entry

// Чем закончилось чтение объявления.
internal sealed interface EntryReading {

    data class Ready(
        val entry: ScreenEntryModel,
    ) : EntryReading

    data class ReadyActivityRoute(
        val entry: ActivityRouteModel,
    ) : EntryReading

    // Тип ещё не найден: его может создать другой процессор.
    data object Unresolved : EntryReading

    // В объявлении ошибки: messages — все сразу, чтобы не исправлять их по одной за сборку.
    data class Rejected(
        val messages: List<String>,
    ) : EntryReading
}
