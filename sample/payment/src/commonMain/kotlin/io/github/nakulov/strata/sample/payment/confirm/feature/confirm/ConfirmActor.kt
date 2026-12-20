package io.github.nakulov.strata.sample.payment.confirm.feature.confirm

import io.github.nakulov.strata.core.actor.Actor
import io.github.nakulov.strata.core.actor.PassThroughHandler
import io.github.nakulov.strata.sample.payment.confirm.feature.confirm.model.ConfirmAction
import io.github.nakulov.strata.sample.payment.confirm.feature.confirm.model.ConfirmState

// Пример без загрузки: Effect — само действие.
internal class ConfirmActor : Actor<ConfirmAction, ConfirmState, ConfirmAction>() {

    init {
        handle<ConfirmAction.ToggleHint>(PassThroughHandler())
    }
}
