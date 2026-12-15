package io.github.nakulov.strata.sample.palette

// Действия палитры: View открывает выбор, Router передаёт в них результат выбора.
internal interface PaletteActions {

    fun openPicker()

    fun select(color: String)

    fun clear()
}
