package io.github.nakulov.strata.sample.sheet.home.view

import io.github.nakulov.strata.screen.view.ViewActions

// Действия экрана под sheet: View открывает sheet, Router передаёт в них его результат.
internal interface SheetHomeActions : ViewActions {

    fun openSheet()

    fun showResult(count: Int)
}
