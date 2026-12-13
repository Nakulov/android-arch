package io.github.nakulov.strata.screen.visibility

import androidx.lifecycle.Lifecycle
import io.github.nakulov.strata.screen.viewmodel.VisibilityReason

// Экран виден, пока View в композиции и lifecycle ≥ STARTED; трекер сообщает только переходы.
internal class VisibilityTracker(
    private val reasonSource: HideReasonSource,
    private val visibleAction: () -> Unit,
    private val hiddenConsumer: (VisibilityReason) -> Unit,
) {

    private var isInComposition = false
    private var isStarted = false

    fun enterComposition() {
        isInComposition = true
        showIfVisible()
    }

    fun leaveComposition() {
        if (isVisible()) {
            hiddenConsumer(reasonSource.getLeaveReason())
        }
        isInComposition = false
    }

    fun onLifecycleEvent(event: Lifecycle.Event) {
        when (event) {
            Lifecycle.Event.ON_START -> start()

            Lifecycle.Event.ON_STOP -> stop()

            else -> {
                // Видимость меняют только ON_START и ON_STOP.
            }
        }
    }

    private fun start() {
        isStarted = true
        showIfVisible()
    }

    private fun stop() {
        if (isVisible()) {
            hiddenConsumer(reasonSource.getStopReason())
        }
        isStarted = false
    }

    private fun showIfVisible() {
        if (isVisible()) {
            visibleAction()
        }
    }

    private fun isVisible(): Boolean = isInComposition && isStarted
}
