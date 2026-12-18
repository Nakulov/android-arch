package io.github.nakulov.strata.sample.app.android.session

import io.github.nakulov.strata.core.accept
import io.github.nakulov.strata.screen.viewmodel.StrataViewModel
import io.github.nakulov.strata.screen.viewmodel.VisibilityReason
import io.github.nakulov.strata.screen.viewmodel.viewStateOf
import kotlinx.coroutines.flow.StateFlow

private const val ERROR_MESSAGE = "Сервис недоступен — попробуйте позже"

// Журнал видимости Activity — для ручной проверки причин onCreate / onVisible / onHidden на устройстве.
class SessionViewModel(
    private val feature: SessionFeature,
) : StrataViewModel<SessionState, Nothing, SessionActions, SessionRouter>(
    features = listOf(feature),
    eventClass = Nothing::class,
),
    SessionActions {

    override val viewState: StateFlow<SessionState> = viewStateOf(feature) { state -> state }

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
