package io.github.nakulov.strata.sample.wizard.shell.feature.wizard.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// Состояние — и сохраняемая модель: в нём только счёт отметок, переводить нечего.
@Serializable
internal data class WizardState(
    @SerialName("marks")
    val marks: Int,
)
