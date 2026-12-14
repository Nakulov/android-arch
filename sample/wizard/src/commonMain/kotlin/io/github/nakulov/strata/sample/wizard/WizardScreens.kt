package io.github.nakulov.strata.sample.wizard

import io.github.nakulov.strata.navigation.screen.DialogPresentation
import io.github.nakulov.strata.navigation.screen.ResultType
import io.github.nakulov.strata.navigation.screen.ScreenFactory
import io.github.nakulov.strata.navigation.screen.container
import io.github.nakulov.strata.navigation.screen.screen

private const val FIRST_TITLE = "Шаг 1"
private const val SECOND_TITLE = "Шаг 2"
private const val THIRD_TITLE = "Шаг 3"

/**
 * Экраны примера «мастер» для `Screens` приложения; пример открывается маршрутом [WizardRoute.Container] и
 * закрывается результатом [WizardResult] экрану под ним: три шага на общей фиче, второй — диалог.
 */
fun createWizardScreens(): Set<ScreenFactory<*>> {
    return setOf(
        createContainer(),
        screen<WizardRoute.First> { _, parent ->
            WizardStep(
                title = FIRST_TITLE,
                next = WizardRoute.Second,
                parent = parent,
            )
        },
        screen<WizardRoute.Second>(presentation = DialogPresentation()) { _, parent ->
            WizardStep(
                title = SECOND_TITLE,
                next = WizardRoute.Third,
                parent = parent,
            )
        },
        screen<WizardRoute.Third> { _, parent ->
            WizardStep(
                title = THIRD_TITLE,
                next = null,
                parent = parent,
            )
        },
    )
}

private fun createContainer(): ScreenFactory<WizardRoute.Container> {
    return container<WizardRoute.Container>(
        tabsFunction = { _ -> listOf(WizardRoute.First) },
        result = ResultType.of<WizardResult>(),
    ) { _, scope -> WizardShell(scope) }
}
