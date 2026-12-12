package io.github.nakulov.strata.core.test

import io.github.nakulov.strata.core.Action
import io.github.nakulov.strata.core.Wish

sealed interface StepAction : Action {

    data object Continue : StepAction, Wish
}
