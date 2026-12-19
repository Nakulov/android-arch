package io.github.nakulov.strata.sample.windows.dialog.feature.dialog

import io.github.nakulov.strata.core.actor.Actor
import io.github.nakulov.strata.core.actor.PassThroughHandler
import io.github.nakulov.strata.sample.windows.dialog.feature.dialog.model.DialogAction
import io.github.nakulov.strata.sample.windows.dialog.feature.dialog.model.DialogState

internal class DialogActor : Actor<DialogAction, DialogState, DialogAction>() {

    init {
        handle(PassThroughHandler<DialogAction.Close>())
    }
}
