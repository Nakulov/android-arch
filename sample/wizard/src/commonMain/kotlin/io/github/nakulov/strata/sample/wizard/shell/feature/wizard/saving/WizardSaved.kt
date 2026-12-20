package io.github.nakulov.strata.sample.wizard.shell.feature.wizard.saving

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class WizardSaved(
    @SerialName("marks")
    val marks: Int,
)
