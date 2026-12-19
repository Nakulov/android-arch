package io.github.nakulov.strata.sample.sheet.counter.feature.sheet.model

import io.github.nakulov.strata.core.action.Action
import io.github.nakulov.strata.core.action.Wish

internal sealed interface SheetAction : Action {

    data object Increment : SheetAction, Wish

    data object Finish : SheetAction, Wish
}
