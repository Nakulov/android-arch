package io.github.nakulov.strata.screen.host

import io.github.nakulov.strata.screen.log.StrataScreenLogger
import io.github.nakulov.strata.screen.news.Router
import io.github.nakulov.strata.screen.view.ViewActions
import io.github.nakulov.strata.screen.viewmodel.StrataScreenHostApi
import io.github.nakulov.strata.screen.viewmodel.StrataViewModel
import io.github.nakulov.strata.screen.visibility.VisibilityTracker

// Связка Activity по порядку: ViewModel (восстановление, запуск фич, onCreate) → видимость на lifecycle Activity →
// createdAction (контент и хук наследника). Видимость подключается после connect: onCreate раньше onVisible.
@OptIn(StrataScreenHostApi::class)
internal class ActivityConnection(
    private val port: ActivityPort,
) {

    fun <ACTIONS : ViewActions, ROUTER : Router<*, ACTIONS>> connect(
        viewModel: StrataViewModel<*, *, ACTIONS, ROUTER>,
        router: ROUTER,
        logger: StrataScreenLogger,
        createdAction: () -> Unit,
    ) {
        viewModel.connect(
            port.getSavedStateHandle(),
            router,
            logger,
        )
        val tracker = VisibilityTracker(
            reasonSource = port.getHideReasonSource(),
            hostLifecycle = port.lifecycle,
            visibleAction = { viewModel.dispatchVisible() },
            hiddenConsumer = { reason -> viewModel.dispatchHidden(reason) },
        )
        // View Activity в композиции всю её жизнь: видимость меняет только lifecycle Activity.
        tracker.enterComposition()
        port.observeLifecycle { event -> tracker.onLifecycleEvent(event) }
        createdAction()
    }
}
