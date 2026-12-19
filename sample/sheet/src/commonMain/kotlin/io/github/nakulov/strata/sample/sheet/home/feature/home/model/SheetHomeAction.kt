package io.github.nakulov.strata.sample.sheet.home.feature.home.model

import io.github.nakulov.strata.core.action.Action
import io.github.nakulov.strata.core.action.Wish

internal sealed interface SheetHomeAction : Action {

    data object OpenSheet : SheetHomeAction, Wish

    data class ShowResult(
        val count: Int,
    ) : SheetHomeAction,
        Wish
}
