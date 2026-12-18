package io.github.nakulov.strata.navigation.adaptive.scene

import androidx.navigationevent.NavigationEvent
import androidx.navigationevent.NavigationEventInput

// Жест «назад» платформы для теста: на десктопе его нет, вход отправляет шаги жеста в диспетчер напрямую.
internal class PaneBackInput : NavigationEventInput() {

    fun swipe(progress: Float) {
        dispatchOnBackStarted(NavigationEvent())
        dispatchOnBackProgressed(NavigationEvent(progress = progress))
    }

    fun cancel() {
        dispatchOnBackCancelled()
    }

    fun complete() {
        dispatchOnBackCompleted()
    }
}
