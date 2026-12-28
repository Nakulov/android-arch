package io.github.nakulov.strata.sample.dagger.payment.confirm.viewmodel

import io.github.nakulov.strata.core.accept
import io.github.nakulov.strata.sample.dagger.payment.confirm.feature.confirm.ConfirmFeature
import io.github.nakulov.strata.sample.dagger.payment.confirm.feature.confirm.model.ConfirmAction
import io.github.nakulov.strata.sample.dagger.payment.confirm.feature.confirm.model.ConfirmParams
import io.github.nakulov.strata.sample.dagger.payment.confirm.router.ConfirmRouter
import io.github.nakulov.strata.sample.dagger.payment.confirm.view.ConfirmActions
import io.github.nakulov.strata.sample.dagger.payment.confirm.view.model.ConfirmViewState
import io.github.nakulov.strata.sample.dagger.payment.session.PaymentSession
import io.github.nakulov.strata.screen.news.NoEvents
import io.github.nakulov.strata.screen.viewmodel.StrataViewModel
import io.github.nakulov.strata.screen.viewmodel.viewStateOf
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject

internal class ConfirmViewModel
@Inject constructor(
    private val feature: ConfirmFeature,
    params: ConfirmParams,
    session: PaymentSession,
) : StrataViewModel<ConfirmViewState, NoEvents, ConfirmActions, ConfirmRouter>(
    features = listOf(feature),
    eventClass = NoEvents::class,
),
    ConfirmActions {

    override val viewState: StateFlow<ConfirmViewState> = viewStateOf(feature) { state ->
        ConfirmViewState(
            sessionId = session.id,
            isBackShown = params.isOpenedFromList,
            order = state.order,
        )
    }

    override val actions: ConfirmActions
        get() = this

    override fun onCreate() {
        feature.accept(ConfirmAction.Observe)
    }

    override fun pay() {
        feature.accept(ConfirmAction.Pay)
    }

    override fun close() {
        feature.accept(ConfirmAction.Close)
    }
}
