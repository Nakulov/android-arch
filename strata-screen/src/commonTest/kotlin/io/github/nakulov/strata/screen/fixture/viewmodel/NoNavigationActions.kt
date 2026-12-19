package io.github.nakulov.strata.screen.fixture.viewmodel

import io.github.nakulov.strata.screen.view.ViewActions

interface NoNavigationActions : ViewActions {

    fun changeCount(value: Int)
}
