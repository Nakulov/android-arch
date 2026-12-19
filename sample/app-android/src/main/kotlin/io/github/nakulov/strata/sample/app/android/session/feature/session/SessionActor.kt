package io.github.nakulov.strata.sample.app.android.session.feature.session

import io.github.nakulov.strata.core.actor.Actor
import io.github.nakulov.strata.core.actor.PassThroughHandler
import io.github.nakulov.strata.sample.app.android.session.feature.session.model.SessionAction
import io.github.nakulov.strata.sample.app.android.session.feature.session.model.SessionState

// Демо без загрузки: Effect — само действие.
class SessionActor : Actor<SessionAction, SessionState, SessionAction>() {

    init {
        handle<SessionAction.SignIn>(PassThroughHandler())
        handle<SessionAction.SignOut>(PassThroughHandler())
        handle<SessionAction.ShowError>(PassThroughHandler())
        handle<SessionAction.DismissError>(PassThroughHandler())
        handle<SessionAction.Record>(PassThroughHandler())
        handle<SessionAction.Pay>(PassThroughHandler())
    }
}
