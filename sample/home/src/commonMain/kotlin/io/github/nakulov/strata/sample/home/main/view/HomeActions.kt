package io.github.nakulov.strata.sample.home.main.view

import io.github.nakulov.strata.screen.view.ViewActions

internal interface HomeActions : ViewActions {

    fun openItem(id: String)
}
