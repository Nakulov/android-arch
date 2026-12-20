package io.github.nakulov.strata.sample.wizard.step.view

import io.github.nakulov.strata.screen.view.ViewActions

internal interface StepActions : ViewActions {

    fun mark()

    fun goNext()
}
