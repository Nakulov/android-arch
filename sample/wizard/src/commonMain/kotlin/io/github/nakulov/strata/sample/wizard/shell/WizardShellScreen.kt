package io.github.nakulov.strata.sample.wizard.shell

import io.github.nakulov.strata.navigation.holder.Navigator
import io.github.nakulov.strata.sample.wizard.shell.feature.wizard.WizardFeature
import io.github.nakulov.strata.sample.wizard.shell.router.WizardRouter
import io.github.nakulov.strata.sample.wizard.shell.view.WizardShellView
import io.github.nakulov.strata.sample.wizard.shell.view.model.WizardViewState
import io.github.nakulov.strata.sample.wizard.shell.viewmodel.WizardViewModel
import io.github.nakulov.strata.screen.host.StrataScreen
import io.github.nakulov.strata.screen.log.StrataScreenLogger
import io.github.nakulov.strata.screen.news.NoEvents
import io.github.nakulov.strata.screen.view.NoActions
import io.github.nakulov.strata.screen.view.StrataView

// Экран оболочки мастера: создаёт WizardViewModel в хранилище записи-контейнера, Router ведёт шаги.
internal class WizardShellScreen :
    StrataScreen<WizardViewState, NoEvents, NoActions, WizardRouter, WizardViewModel>(
        viewModelClass = WizardViewModel::class,
    ) {

    override val view: StrataView<WizardViewState, NoEvents, NoActions> = WizardShellView()

    override fun createViewModel(): WizardViewModel {
        return WizardViewModel(WizardFeature())
    }

    override fun createRouter(navigator: Navigator, logger: StrataScreenLogger): WizardRouter {
        return WizardRouter(navigator, logger)
    }
}
