package io.github.nakulov.strata.sample.wizard.shell.feature.wizard.model

import io.github.nakulov.strata.core.action.Action
import io.github.nakulov.strata.core.action.Wish
import io.github.nakulov.strata.navigation.Route

internal sealed interface WizardAction : Action {

    data object Mark : WizardAction, Wish

    // Route, а не маршрут шага: оболочка не зависит от экранов, которые стоят внутри неё.
    data class Open(
        val step: Route,
    ) : WizardAction,
        Wish

    data object Finish : WizardAction, Wish

    // Шаг называет себя, а следующий за ним выбирает фича.
    data class Next(
        val from: Route,
    ) : WizardAction,
        Wish
}
