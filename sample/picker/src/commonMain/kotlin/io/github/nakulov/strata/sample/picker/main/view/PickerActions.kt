package io.github.nakulov.strata.sample.picker.main.view

import io.github.nakulov.strata.screen.view.ViewActions

internal interface PickerActions : ViewActions {

    fun pick(color: String)

    fun clear()
}
