package io.github.nakulov.strata.sample.app.android.session.feature.session.saving

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class SessionSaved(
    @SerialName("isSignedIn")
    val isSignedIn: Boolean,
)
