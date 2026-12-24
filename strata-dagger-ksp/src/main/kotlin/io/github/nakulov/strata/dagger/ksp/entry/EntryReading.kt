package io.github.nakulov.strata.dagger.ksp.entry

import com.squareup.kotlinpoet.ClassName

// Чем закончилось чтение объявления.
internal sealed interface EntryReading {

    data class Ready(
        val entry: ScreenEntryModel,
    ) : EntryReading

    // Тип ещё не найден: его может создать другой процессор.
    data object Unresolved : EntryReading

    // В объявлении ошибки: messages — все сразу, чтобы не исправлять их по одной за сборку. viewModel — чтобы не
    // назвать её экран ещё и необъявленным; null — аннотация стоит не на объявлении экрана.
    data class Rejected(
        val messages: List<String>,
        val viewModel: ClassName? = null,
    ) : EntryReading
}
