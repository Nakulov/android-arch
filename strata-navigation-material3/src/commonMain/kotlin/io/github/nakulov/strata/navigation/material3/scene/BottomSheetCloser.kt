package io.github.nakulov.strata.navigation.material3.scene

import io.github.nakulov.strata.navigation.command.CommandResult
import io.github.nakulov.strata.navigation.command.NavigationCommand
import io.github.nakulov.strata.navigation.holder.Navigator

// Закрывает запись sheet её же Navigator: ModalBottomSheet просит закрыть после анимации, и к этому времени запись
// может быть уже снята (Pop экрана) или накрыта другим экраном — общий onBack снял бы чужую запись.
internal class BottomSheetCloser(
    private val navigator: Navigator,
) {

    var isClosed: Boolean = false
        private set

    fun close() {
        if (isClosed) return
        isClosed = navigator.execute(NavigationCommand.Pop()) == CommandResult.Executed
    }

    fun markClosed() {
        isClosed = true
    }
}
