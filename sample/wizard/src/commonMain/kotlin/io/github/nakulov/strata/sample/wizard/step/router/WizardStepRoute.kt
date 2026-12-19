package io.github.nakulov.strata.sample.wizard.step.router

import io.github.nakulov.strata.navigation.Route
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// Без @Serializable у родителя: Screens сохраняет маршруты полиморфно по классам экранов. Имена — с префиксом
// модуля: Screens приложения держит маршруты всех примеров.
internal sealed interface WizardStepRoute : Route {

    @Serializable
    @SerialName("wizard_first")
    data object First : WizardStepRoute

    @Serializable
    @SerialName("wizard_second")
    data object Second : WizardStepRoute

    @Serializable
    @SerialName("wizard_third")
    data object Third : WizardStepRoute
}
