package io.github.nakulov.strata.sample.app.android.session

data class SessionState(
    val isSignedIn: Boolean,
    val history: List<String>,
    val error: String? = null,
)
