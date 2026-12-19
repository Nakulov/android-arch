package io.github.nakulov.strata.sample.session.login.feature.login

import io.github.nakulov.strata.core.actor.Actor
import io.github.nakulov.strata.core.actor.PassThroughHandler
import io.github.nakulov.strata.sample.session.login.feature.login.model.LoginAction
import io.github.nakulov.strata.sample.session.login.feature.login.model.LoginState

// Пример без загрузки: Effect — само действие.
internal class LoginActor : Actor<LoginAction, LoginState, LoginAction>() {

    init {
        handle<LoginAction.ToggleHint>(PassThroughHandler())
    }
}
