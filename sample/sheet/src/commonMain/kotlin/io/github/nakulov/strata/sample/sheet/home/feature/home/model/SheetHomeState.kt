package io.github.nakulov.strata.sample.sheet.home.feature.home.model

// Счёт из последнего завершённого sheet; null — sheet ещё не завершали.
internal data class SheetHomeState(
    val count: Int? = null,
)
