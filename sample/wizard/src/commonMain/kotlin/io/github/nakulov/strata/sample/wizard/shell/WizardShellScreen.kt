package io.github.nakulov.strata.sample.wizard.shell

import io.github.nakulov.strata.navigation.Route
import io.github.nakulov.strata.navigation.holder.Navigator
import io.github.nakulov.strata.sample.wizard.shell.feature.wizard.WizardFeature
import io.github.nakulov.strata.sample.wizard.shell.router.WizardRouter
import io.github.nakulov.strata.sample.wizard.shell.view.WizardShellView
import io.github.nakulov.strata.sample.wizard.shell.view.model.WizardViewState
import io.github.nakulov.strata.sample.wizard.shell.viewmodel.WizardViewModel
import io.github.nakulov.strata.screen.host.StrataContainerScreen
import io.github.nakulov.strata.screen.log.StrataScreenLogger
import io.github.nakulov.strata.screen.news.NoEvents
import io.github.nakulov.strata.screen.view.NoActions
import io.github.nakulov.strata.screen.view.StrataContainerView

// Экран-контейнер мастера: создаёт WizardViewModel в хранилище записи-контейнера раньше шага, Router ведёт шаги.
internal class WizardShellScreen(
    private val steps: List<Route>,
) : StrataContainerScreen<WizardViewState, NoEvents, NoActions, WizardRouter, WizardViewModel>(
    viewModelClass = WizardViewModel::class,
) {

    override val view: StrataContainerView<WizardViewState, NoEvents, NoActions> = WizardShellView()

    override fun createViewModel(): WizardViewModel {
        return WizardViewModel(WizardFeature(steps))
    }

    override fun createRouter(navigator: Navigator, logger: StrataScreenLogger): WizardRouter {
        return WizardRouter(navigator, logger)
    }
}
