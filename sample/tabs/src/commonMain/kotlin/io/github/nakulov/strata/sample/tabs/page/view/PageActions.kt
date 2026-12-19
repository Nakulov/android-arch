package io.github.nakulov.strata.sample.tabs.page.view

import io.github.nakulov.strata.screen.view.ViewActions

internal interface PageActions : ViewActions {

    fun increment()

    fun openDeeper()

    fun openNote()
}
