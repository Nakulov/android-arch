package io.github.nakulov.strata.sample.app.android.session.view.model

import io.github.nakulov.strata.screen.view.ViewState

data class SessionViewState(
    val isSignedIn: Boolean,
    val history: List<String>,
    val error: String? = null,
) : ViewState
