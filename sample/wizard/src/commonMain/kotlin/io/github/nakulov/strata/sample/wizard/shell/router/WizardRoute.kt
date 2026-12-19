package io.github.nakulov.strata.sample.wizard.shell.router

import io.github.nakulov.strata.navigation.ResultRoute
import io.github.nakulov.strata.sample.wizard.api.model.WizardResult
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** Маршрут примера «мастер»: контейнер шагов, закрывается результатом [WizardResult]. */
@Serializable
@SerialName("wizard")
data object WizardRoute : ResultRoute<WizardResult>
