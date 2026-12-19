package io.github.nakulov.strata.sample.app.android.counter.main.view

import io.github.nakulov.strata.screen.view.ViewActions

internal interface CounterActions : ViewActions {

    fun increment()

    fun save()

    fun openPicker()

    fun applyPicked(id: Long)
}
