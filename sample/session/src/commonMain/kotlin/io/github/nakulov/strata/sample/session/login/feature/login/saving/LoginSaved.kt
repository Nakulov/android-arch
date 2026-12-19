package io.github.nakulov.strata.sample.session.login.feature.login.saving

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class LoginSaved(
    @SerialName("isHintShown")
    val isHintShown: Boolean,
)
