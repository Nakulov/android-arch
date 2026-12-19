package io.github.nakulov.strata.sample.wizard

import io.github.nakulov.strata.navigation.ResultRoute
import io.github.nakulov.strata.navigation.Route
import io.github.nakulov.strata.sample.wizard.api.model.WizardResult
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// Без @Serializable у родителя: Screens сохраняет маршруты полиморфно по классам экранов. Имена — с префиксом
// модуля: Screens приложения держит маршруты всех примеров.
sealed interface WizardRoute : Route {

    @Serializable
    @SerialName("wizard")
    data object Container : WizardRoute, ResultRoute<WizardResult>

    @Serializable
    @SerialName("wizard_first")
    data object First : WizardRoute

    @Serializable
    @SerialName("wizard_second")
    data object Second : WizardRoute

    @Serializable
    @SerialName("wizard_third")
    data object Third : WizardRoute
}
