package io.github.nakulov.strata.sample.app.desktop

import androidx.navigationevent.NavigationEventInput

/** «Назад» платформы для теста: `runComposeUiTest` не передаёт Esc в диспетчер, вход отправляет «назад» напрямую. */
class AppBackInput : NavigationEventInput() {

    fun back() {
        dispatchOnBackCompleted()
    }
}
