package io.github.nakulov.strata.navigation.host

import androidx.navigationevent.NavigationEvent
import androidx.navigationevent.NavigationEventInput

/** «Назад» платформы для теста: `runComposeUiTest` не передаёт Esc в диспетчер, вход отправляет «назад» напрямую. */
class HostBackInput : NavigationEventInput() {

    fun back() {
        dispatchOnBackCompleted()
    }

    /** Ведёт жест «назад» до [progress] и не завершает его. */
    fun swipe(progress: Float) {
        dispatchOnBackStarted(NavigationEvent())
        dispatchOnBackProgressed(NavigationEvent(progress = progress))
    }
}
