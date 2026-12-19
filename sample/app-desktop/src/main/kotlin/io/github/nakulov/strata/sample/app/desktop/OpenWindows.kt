package io.github.nakulov.strata.sample.app.desktop

import androidx.compose.runtime.mutableStateMapOf
import io.github.nakulov.strata.navigation.Route
import io.github.nakulov.strata.sample.windows.main.router.WindowOpener

// Дополнительные окна приложения: пример просит окно через WindowOpener, Main рисует Window на каждое. Ключ — номер
// открытия: два окна с одним стартом — разные окна. Карта — snapshot: Main перерисовывает окна при открытии и
// закрытии.
class OpenWindows : WindowOpener {

    val windows: Map<Int, Route>
        get() = windowsById.toMap()

    private val windowsById = mutableStateMapOf<Int, Route>()

    private var nextId = 0

    override fun open(start: Route) {
        windowsById[nextId] = start
        nextId += 1
    }

    fun close(id: Int) {
        windowsById.remove(id)
    }
}
