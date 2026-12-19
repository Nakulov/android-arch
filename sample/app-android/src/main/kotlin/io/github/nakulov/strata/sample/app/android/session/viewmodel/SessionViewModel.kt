package io.github.nakulov.strata.sample.app.android.session.viewmodel

import io.github.nakulov.strata.core.accept
import io.github.nakulov.strata.sample.app.android.session.feature.session.SessionFeature
import io.github.nakulov.strata.sample.app.android.session.feature.session.model.SessionAction
import io.github.nakulov.strata.sample.app.android.session.router.SessionRouter
import io.github.nakulov.strata.sample.app.android.session.view.SessionActions
import io.github.nakulov.strata.sample.app.android.session.view.model.SessionViewState
import io.github.nakulov.strata.screen.news.NoEvents
import io.github.nakulov.strata.screen.viewmodel.StrataViewModel
import io.github.nakulov.strata.screen.viewmodel.VisibilityReason
import io.github.nakulov.strata.screen.viewmodel.viewStateOf
import kotlinx.coroutines.flow.StateFlow

private const val ERROR_MESSAGE = "Сервис недоступен — попробуйте позже"
private const val DEMO_ORDER_ID = 7L
private const val PAID_PREFIX = "оплачен заказ "
private const val PAYMENT_CANCELLED = "оплата отменена"

// Журнал видимости Activity — для ручной проверки причин onCreate / onVisible / onHidden на устройстве.
class SessionViewModel(
    private val feature: SessionFeature,
) : StrataViewModel<SessionViewState, NoEvents, SessionActions, SessionRouter>(
    features = listOf(feature),
    eventClass = NoEvents::class,
),
    SessionActions {

    override val viewState: StateFlow<SessionViewState> = viewStateOf(feature) { state ->
        SessionViewState(
            isSignedIn = state.isSignedIn,
            history = state.history,
            error = state.error,
        )
    }

    override val actions: SessionActions
        get() = this

    override fun signIn() {
        feature.accept(SessionAction.SignIn)
    }

    override fun signOut() {
        feature.accept(SessionAction.SignOut)
    }

    override fun showError() {
        feature.accept(SessionAction.ShowError(message = ERROR_MESSAGE))
    }

    override fun dismissError() {
        feature.accept(SessionAction.DismissError)
    }

    override fun pay() {
        feature.accept(SessionAction.Pay(orderId = DEMO_ORDER_ID))
    }

    // Результат — в журнал рядом с onVisible: на устройстве видно, что пришло раньше.
    override fun applyPayment(paidOrderId: Long?) {
        val entry = paidOrderId?.let { orderId -> PAID_PREFIX + orderId } ?: PAYMENT_CANCELLED
        feature.accept(SessionAction.Record(entry = entry))
    }

    override fun onCreate() {
        feature.accept(SessionAction.Record(entry = "onCreate"))
    }

    override fun onVisible(reason: VisibilityReason) {
        feature.accept(SessionAction.Record(entry = "onVisible($reason)"))
    }

    override fun onHidden(reason: VisibilityReason) {
        feature.accept(SessionAction.Record(entry = "onHidden($reason)"))
    }
}
