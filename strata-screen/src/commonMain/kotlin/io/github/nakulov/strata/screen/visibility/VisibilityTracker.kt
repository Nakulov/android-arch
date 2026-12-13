package io.github.nakulov.strata.screen.visibility

import androidx.lifecycle.Lifecycle
import io.github.nakulov.strata.screen.viewmodel.VisibilityReason

// Экран виден, пока View в композиции и lifecycle ≥ STARTED; трекер сообщает только переходы.
// hostLifecycle — lifecycle владельца хоста (Activity, окно): Navigation 3 останавливает lifecycle записи и при
// переходе, раньше ухода из композиции; хост при этом работает.
internal class VisibilityTracker(
    private val reasonSource: HideReasonSource,
    private val hostLifecycle: Lifecycle,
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
            hiddenConsumer(getStopReason())
        }
        isStarted = false
    }

    // LifecycleRegistry хоста меняет состояние до рассылки событий: остановка хоста видна уже на ON_STOP записи.
    private fun getStopReason(): VisibilityReason {
        val isHostStarted = hostLifecycle.currentState.isAtLeast(Lifecycle.State.STARTED)
        return if (isHostStarted) VisibilityReason.Navigation else reasonSource.getStopReason()
    }

    private fun showIfVisible() {
        if (isVisible()) {
            visibleAction()
        }
    }

    private fun isVisible(): Boolean = isInComposition && isStarted
}
