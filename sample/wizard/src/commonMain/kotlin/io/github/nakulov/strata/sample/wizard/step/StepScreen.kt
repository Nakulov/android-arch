package io.github.nakulov.strata.sample.wizard.step

import io.github.nakulov.strata.core.FeatureHandle
import io.github.nakulov.strata.navigation.Route
import io.github.nakulov.strata.navigation.holder.Navigator
import io.github.nakulov.strata.sample.wizard.shell.feature.wizard.model.WizardAction
import io.github.nakulov.strata.sample.wizard.shell.feature.wizard.model.WizardState
import io.github.nakulov.strata.sample.wizard.step.view.StepActions
import io.github.nakulov.strata.sample.wizard.step.view.StepView
import io.github.nakulov.strata.sample.wizard.step.view.model.StepViewState
import io.github.nakulov.strata.sample.wizard.step.viewmodel.StepViewModel
import io.github.nakulov.strata.screen.host.StrataScreen
import io.github.nakulov.strata.screen.log.StrataScreenLogger
import io.github.nakulov.strata.screen.news.NoEvents
import io.github.nakulov.strata.screen.news.NoNavigationRouter
import io.github.nakulov.strata.screen.view.StrataView

// Один экран на все шаги мастера. Переходы ведёт Router оболочки по News общей фичи.
internal class StepScreen(
    private val route: Route,
    private val title: String,
    private val wizard: FeatureHandle<WizardAction, WizardState>,
) : StrataScreen<StepViewState, NoEvents, StepActions, NoNavigationRouter, StepViewModel>(
    viewModelClass = StepViewModel::class,
) {

    override val view: StrataView<StepViewState, NoEvents, StepActions> = StepView()

    override fun createViewModel(): StepViewModel {
        return StepViewModel(
            route,
            title,
            wizard,
        )
    }

    override fun createRouter(navigator: Navigator, logger: StrataScreenLogger): NoNavigationRouter {
        return NoNavigationRouter(logger)
    }
}
