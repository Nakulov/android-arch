package io.github.nakulov.strata.sample.windows.dialog

import io.github.nakulov.strata.navigation.holder.Navigator
import io.github.nakulov.strata.sample.windows.dialog.feature.dialog.DialogFeature
import io.github.nakulov.strata.sample.windows.dialog.router.DialogRouter
import io.github.nakulov.strata.sample.windows.dialog.view.DialogActions
import io.github.nakulov.strata.sample.windows.dialog.view.DialogView
import io.github.nakulov.strata.sample.windows.dialog.view.model.DialogViewState
import io.github.nakulov.strata.sample.windows.dialog.viewmodel.DialogViewModel
import io.github.nakulov.strata.screen.host.StrataScreen
import io.github.nakulov.strata.screen.log.StrataScreenLogger
import io.github.nakulov.strata.screen.news.NoEvents
import io.github.nakulov.strata.screen.view.StrataView

internal class DialogScreen :
    StrataScreen<DialogViewState, NoEvents, DialogActions, DialogRouter, DialogViewModel>(
        viewModelClass = DialogViewModel::class,
    ) {

    override val view: StrataView<DialogViewState, NoEvents, DialogActions> = DialogView()

    override fun createViewModel(): DialogViewModel {
        return DialogViewModel(DialogFeature())
    }

    override fun createRouter(navigator: Navigator, logger: StrataScreenLogger): DialogRouter {
        return DialogRouter(navigator, logger)
    }
}
