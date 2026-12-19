package io.github.nakulov.strata.sample.app.android.session.feature.session

import io.github.nakulov.strata.core.actor.Actor
import io.github.nakulov.strata.core.actor.Strategy
import io.github.nakulov.strata.sample.app.android.session.feature.session.model.SessionAction
import io.github.nakulov.strata.sample.app.android.session.feature.session.model.SessionState
import kotlinx.coroutines.flow.flowOf

// Демо без загрузки: Effect — само действие.
class SessionActor : Actor<SessionAction, SessionState, SessionAction>() {

    init {
        echo<SessionAction.SignIn>()
        echo<SessionAction.SignOut>()
        echo<SessionAction.ShowError>()
        echo<SessionAction.DismissError>()
        echo<SessionAction.Record>()
        echo<SessionAction.Pay>()
    }

    private inline fun <reified A : SessionAction> echo() {
        on<A>(
            strategy = Strategy.Sequential,
            errorFunction = { _ -> null },
        ) { action, _ -> flowOf(action) }
    }
}
