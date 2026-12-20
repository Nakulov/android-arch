package io.github.nakulov.strata.sample.payment.confirm.feature.confirm.saving

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class ConfirmSaved(
    @SerialName("isHintShown")
    val isHintShown: Boolean,
)
