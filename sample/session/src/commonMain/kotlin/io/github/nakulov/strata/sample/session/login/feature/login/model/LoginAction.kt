package io.github.nakulov.strata.sample.session.login.feature.login.model

import io.github.nakulov.strata.core.action.Action
import io.github.nakulov.strata.core.action.Wish

internal sealed interface LoginAction : Action {

    data object ToggleHint : LoginAction, Wish
}
