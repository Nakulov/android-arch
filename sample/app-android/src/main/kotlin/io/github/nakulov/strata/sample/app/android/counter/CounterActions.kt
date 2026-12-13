package io.github.nakulov.strata.sample.app.android.counter

interface CounterActions {

    fun increment()

    fun save()

    fun openPicker()

    fun applyPicked(id: Long)
}
