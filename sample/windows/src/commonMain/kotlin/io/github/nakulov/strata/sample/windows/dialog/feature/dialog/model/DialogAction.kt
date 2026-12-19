package io.github.nakulov.strata.sample.windows.dialog.feature.dialog.model

import io.github.nakulov.strata.core.action.Action
import io.github.nakulov.strata.core.action.Wish

internal sealed interface DialogAction : Action {

    data object Close : DialogAction, Wish
}
