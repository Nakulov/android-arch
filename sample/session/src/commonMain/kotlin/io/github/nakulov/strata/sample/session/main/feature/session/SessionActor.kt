package io.github.nakulov.strata.sample.session.main.feature.session

import io.github.nakulov.strata.core.actor.Actor
import io.github.nakulov.strata.core.actor.PassThroughHandler
import io.github.nakulov.strata.sample.session.main.feature.session.model.SessionAction
import io.github.nakulov.strata.sample.session.main.feature.session.model.SessionState

// Демо без загрузки: Effect — само действие.
internal class SessionActor : Actor<SessionAction, SessionState, SessionAction>() {

    init {
        handle<SessionAction.SignIn>(PassThroughHandler())
        handle<SessionAction.SignOut>(PassThroughHandler())
        handle<SessionAction.ShowError>(PassThroughHandler())
        handle<SessionAction.DismissError>(PassThroughHandler())
        handle<SessionAction.Record>(PassThroughHandler())
        handle<SessionAction.Pay>(PassThroughHandler())
    }
}
