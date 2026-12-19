package io.github.nakulov.strata.sample.windows.main.view

import io.github.nakulov.strata.screen.view.ViewActions

internal interface WindowsActions : ViewActions {

    fun changeText(text: String)

    fun showDialog()

    fun openPage()

    fun openWindow()
}
