package io.github.nakulov.strata.sample.sheet.home.view.model

import io.github.nakulov.strata.screen.view.ViewState

// Счёт из последнего завершённого sheet; null — результата нет.
internal data class SheetHomeViewState(
    val count: Int? = null,
) : ViewState
