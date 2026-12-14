package io.github.nakulov.strata.sample.wizard

import io.github.nakulov.strata.navigation.holder.Navigator
import io.github.nakulov.strata.screen.host.StrataScreen
import io.github.nakulov.strata.screen.log.StrataScreenLogger
import io.github.nakulov.strata.screen.view.StrataView

// Экран оболочки мастера: создаёт WizardViewModel в хранилище записи-контейнера, Router ведёт шаги.
internal class WizardShellScreen :
    StrataScreen<WizardState, Nothing, Unit, WizardRouter, WizardViewModel>(
        viewModelClass = WizardViewModel::class,
    ) {

    override val view: StrataView<WizardState, Nothing, Unit> = WizardShellView()

    override fun createViewModel(): WizardViewModel {
        return WizardViewModel(WizardFeature())
    }

    override fun createRouter(navigator: Navigator, logger: StrataScreenLogger): WizardRouter {
        return WizardRouter(navigator, logger)
    }
}
