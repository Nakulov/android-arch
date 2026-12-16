package io.github.nakulov.strata.navigation.material3.scene

import androidx.navigationevent.NavigationEventInput

/** «Назад» платформы для теста: `runComposeUiTest` не передаёт Esc в диспетчер, вход отправляет «назад» напрямую. */
internal class SheetBackInput : NavigationEventInput() {

    fun back() {
        dispatchOnBackCompleted()
    }
}
