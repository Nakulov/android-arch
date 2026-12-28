package io.github.nakulov.strata.sample.dagger.app.desktop.window

import androidx.compose.runtime.mutableStateMapOf
import javax.inject.Inject
import javax.inject.Singleton

// Открытые окна приложения: Main рисует Window на каждое. Сначала открыто одно окно магазина. Ключ — номер открытия:
// два окна магазина — разные окна. Карта — snapshot: Main перерисовывает окна при открытии и закрытии.
// Один на приложение и лежит в графе: окна открывает не только меню, но и экран — через PaymentOpener.
@Singleton
internal class OpenWindows
@Inject constructor() {

    val windows: Map<Int, WindowContent>
        get() = contentById.toMap()

    private val contentById = mutableStateMapOf<Int, WindowContent>(0 to WindowContent.Shop)

    private var nextId = 1

    fun open(content: WindowContent) {
        contentById[nextId] = content
        nextId += 1
    }

    fun close(id: Int) {
        contentById.remove(id)
    }
}
