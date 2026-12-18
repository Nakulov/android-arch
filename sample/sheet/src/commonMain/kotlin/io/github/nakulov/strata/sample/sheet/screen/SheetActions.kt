package io.github.nakulov.strata.sample.sheet.screen

import io.github.nakulov.strata.screen.view.ViewActions

internal interface SheetActions : ViewActions {

    fun increment()

    fun finish()
}
