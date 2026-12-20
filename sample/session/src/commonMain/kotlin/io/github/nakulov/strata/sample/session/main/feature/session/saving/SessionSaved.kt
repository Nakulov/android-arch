package io.github.nakulov.strata.sample.session.main.feature.session.saving

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class SessionSaved(
    @SerialName("isSignedIn")
    val isSignedIn: Boolean,
)
