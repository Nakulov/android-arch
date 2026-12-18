package io.github.nakulov.strata.sample.app.android.counter

import io.github.nakulov.strata.screen.view.ViewActions

interface CounterActions : ViewActions {

    fun increment()

    fun save()

    fun openPicker()

    fun applyPicked(id: Long)
}
