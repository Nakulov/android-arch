package io.github.nakulov.strata.sample.palette

import io.github.nakulov.strata.screen.view.ViewActions

// Действия палитры: View открывает выбор, Router передаёт в них результат выбора.
internal interface PaletteActions : ViewActions {

    fun openPicker()

    fun select(color: String)

    fun clear()
}
