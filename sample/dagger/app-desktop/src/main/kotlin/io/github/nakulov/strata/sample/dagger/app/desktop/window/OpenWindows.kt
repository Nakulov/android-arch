package io.github.nakulov.strata.sample.dagger.app.desktop.window

import androidx.compose.runtime.mutableStateMapOf

// Открытые окна приложения: Main рисует Window на каждое. Сначала открыто одно окно магазина. Ключ — номер открытия:
// два окна магазина — разные окна. Карта — snapshot: Main перерисовывает окна при открытии и закрытии.
internal class OpenWindows {

    val windows: Map<Int, WindowKind>
        get() = kindsById.toMap()

    private val kindsById = mutableStateMapOf(0 to WindowKind.SHOP)

    private var nextId = 1

    fun open(kind: WindowKind) {
        kindsById[nextId] = kind
        nextId += 1
    }

    fun close(id: Int) {
        kindsById.remove(id)
    }
}
