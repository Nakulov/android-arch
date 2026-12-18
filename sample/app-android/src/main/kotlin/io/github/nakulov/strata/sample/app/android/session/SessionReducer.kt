package io.github.nakulov.strata.sample.app.android.session

import io.github.nakulov.strata.core.Reducer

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
