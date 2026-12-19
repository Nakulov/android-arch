package io.github.nakulov.strata.sample.app.android.session.feature.session.model

data class SessionState(
    val isSignedIn: Boolean,
    val history: List<String>,
    val error: String? = null,
)
