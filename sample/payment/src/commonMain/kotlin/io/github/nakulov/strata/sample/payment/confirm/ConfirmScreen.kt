package io.github.nakulov.strata.sample.payment.confirm

import io.github.nakulov.strata.navigation.holder.Navigator
import io.github.nakulov.strata.sample.payment.confirm.feature.confirm.ConfirmFeature
import io.github.nakulov.strata.sample.payment.confirm.view.ConfirmActions
import io.github.nakulov.strata.sample.payment.confirm.view.ConfirmView
import io.github.nakulov.strata.sample.payment.confirm.view.model.ConfirmViewState
import io.github.nakulov.strata.sample.payment.confirm.viewmodel.ConfirmViewModel
import io.github.nakulov.strata.screen.host.StrataScreen
import io.github.nakulov.strata.screen.log.StrataScreenLogger
import io.github.nakulov.strata.screen.news.NoEvents
import io.github.nakulov.strata.screen.news.NoNavigationRouter
import io.github.nakulov.strata.screen.view.StrataView

// Экран в стеке Activity оплаты: кнопки — на панели PaymentView над ним.
internal class ConfirmScreen :
    StrataScreen<ConfirmViewState, NoEvents, ConfirmActions, NoNavigationRouter, ConfirmViewModel>(
        viewModelClass = ConfirmViewModel::class,
    ) {

    override val view: StrataView<ConfirmViewState, NoEvents, ConfirmActions> = ConfirmView()

    override fun createViewModel(): ConfirmViewModel {
        return ConfirmViewModel(ConfirmFeature())
    }

    override fun createRouter(navigator: Navigator, logger: StrataScreenLogger): NoNavigationRouter {
        return NoNavigationRouter(logger)
    }
}
