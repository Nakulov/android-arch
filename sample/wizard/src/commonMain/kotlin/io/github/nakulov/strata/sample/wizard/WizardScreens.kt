package io.github.nakulov.strata.sample.wizard

import androidx.compose.animation.ContentTransform
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.lifecycle.ViewModelStoreOwner
import io.github.nakulov.strata.navigation.Route
import io.github.nakulov.strata.navigation.screen.DialogPresentation
import io.github.nakulov.strata.navigation.screen.ScreenFactory
import io.github.nakulov.strata.navigation.screen.StrataTransitions
import io.github.nakulov.strata.navigation.screen.container
import io.github.nakulov.strata.navigation.screen.screen
import io.github.nakulov.strata.sample.wizard.api.model.WizardResult
import io.github.nakulov.strata.sample.wizard.shell.WizardShellScreen
import io.github.nakulov.strata.sample.wizard.shell.router.WizardRoute
import io.github.nakulov.strata.sample.wizard.shell.viewmodel.WizardViewModel
import io.github.nakulov.strata.sample.wizard.step.StepScreen
import io.github.nakulov.strata.sample.wizard.step.router.WizardStepRoute
import io.github.nakulov.strata.screen.viewmodel.requireViewModel

private const val FIRST_TITLE = "Шаг 1"
private const val SECOND_TITLE = "Шаг 2"
private const val THIRD_TITLE = "Шаг 3"

/**
 * Экраны примера «мастер» для `Screens` приложения; пример открывается маршрутом [WizardRoute] и закрывается
 * результатом [WizardResult] экрану под ним: три шага на общей фиче, второй — диалог.
 */
fun createWizardScreens(): Set<ScreenFactory<*>> {
    val steps = listOf(
        WizardStepRoute.First,
        WizardStepRoute.Second,
        WizardStepRoute.Third,
    )
    return setOf(
        createContainer(steps),
        screen<WizardStepRoute.First> { route, parent ->
            StepContent(
                route,
                FIRST_TITLE,
                parent,
            )
        },
        screen<WizardStepRoute.Second>(presentation = DialogPresentation()) { route, parent ->
            StepContent(
                route,
                SECOND_TITLE,
                parent,
            )
        },
        screen<WizardStepRoute.Third> { route, parent ->
            StepContent(
                route,
                THIRD_TITLE,
                parent,
            )
        },
    )
}

// Порядок шагов задаёт steps: первый — стартовый, после последнего мастер завершается.
private fun createContainer(steps: List<Route>): ScreenFactory<WizardRoute> {
    return container<WizardRoute, WizardResult>(
        tabsFunction = { _ -> listOf(steps.first()) },
        transitions = createWizardTransitions(),
    ) { _, scope ->
        val shellScreen = remember { WizardShellScreen(steps) }
        shellScreen.Content(scope)
    }
}

// Мастер выезжает снизу и уходит вниз целиком, с заголовком; шаги внутри — с переходом хоста.
private fun createWizardTransitions(): StrataTransitions {
    return StrataTransitions(
        forwardFunction = {
            slideInVertically(initialOffsetY = { fullHeight -> fullHeight }) togetherWith fadeOut()
        },
        backwardFunction = { createWizardClosing() },
        predictiveBackFunction = { _ -> createWizardClosing() },
    )
}

private fun createWizardClosing(): ContentTransform {
    return fadeIn() togetherWith slideOutVertically(targetOffsetY = { fullHeight -> fullHeight })
}

// Общую фичу шаг получает от ViewModel оболочки: parent — хранилище записи-контейнера.
@Composable
private fun StepContent(
    route: Route,
    title: String,
    parent: ViewModelStoreOwner,
) {
    val wizard = remember(parent) { parent.requireViewModel<WizardViewModel>() }
    val stepScreen = remember {
        StepScreen(
            route,
            title,
            wizard.handle,
        )
    }
    stepScreen.Content()
}
