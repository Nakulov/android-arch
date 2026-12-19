package io.github.nakulov.strata.sample.app.android.session.feature.session

import io.github.nakulov.strata.core.Reducer
import io.github.nakulov.strata.sample.app.android.session.feature.session.model.SessionAction
import io.github.nakulov.strata.sample.app.android.session.feature.session.model.SessionState

object SessionReducer : Reducer<SessionState, SessionAction> {

    override fun reduce(state: SessionState, effect: SessionAction): SessionState {
        return when (effect) {
            is SessionAction.SignIn -> state.copy(isSignedIn = true)
            is SessionAction.SignOut -> state.copy(isSignedIn = false)
            is SessionAction.ShowError -> state.copy(error = effect.message)
            is SessionAction.DismissError -> state.copy(error = null)
            is SessionAction.Record -> state.copy(history = state.history + effect.entry)
            is SessionAction.Pay -> state
        }
    }
}
