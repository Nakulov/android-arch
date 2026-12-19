package io.github.nakulov.strata.sample.wizard.api.model

import io.github.nakulov.strata.navigation.NavigationResult
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** Результат мастера экрану под ним: сколько отметок сделали шаги. */
@Serializable
@SerialName("wizard_result")
data class WizardResult(
    @SerialName("marks")
    val marks: Int,
) : NavigationResult
