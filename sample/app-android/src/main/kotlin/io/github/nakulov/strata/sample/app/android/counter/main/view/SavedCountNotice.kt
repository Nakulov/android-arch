package io.github.nakulov.strata.sample.app.android.counter.main.view

// Показ счёта поверх экрана — системный вызов платформы: View знает только этот интерфейс.
internal fun interface SavedCountNotice {

    fun show(count: Int)
}
