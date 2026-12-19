package io.github.nakulov.strata.sample.sheet.counter.view

import io.github.nakulov.strata.screen.view.ViewActions

internal interface SheetActions : ViewActions {

    fun increment()

    fun finish()
}
