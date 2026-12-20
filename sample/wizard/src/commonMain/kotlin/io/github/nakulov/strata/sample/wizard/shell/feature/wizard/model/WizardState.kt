package io.github.nakulov.strata.sample.wizard.shell.feature.wizard.model

import io.github.nakulov.strata.navigation.Route

// steps — шаги по порядку; один маршрут не встречается дважды: по нему фича находит следующий шаг.
internal data class WizardState(
    val steps: List<Route>,
    val marks: Int,
)
