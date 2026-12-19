package io.github.nakulov.strata.sample.counter.main.view

// Показ счёта поверх экрана — системный вызов платформы: View знает только этот интерфейс.
internal fun interface SavedCountNotice {

    fun show(count: Int)
}
