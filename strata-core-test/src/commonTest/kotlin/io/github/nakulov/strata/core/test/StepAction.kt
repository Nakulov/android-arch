package io.github.nakulov.strata.core.test

import io.github.nakulov.strata.core.action.Action
import io.github.nakulov.strata.core.action.Wish

sealed interface StepAction : Action {

    data object Continue : StepAction, Wish
}
