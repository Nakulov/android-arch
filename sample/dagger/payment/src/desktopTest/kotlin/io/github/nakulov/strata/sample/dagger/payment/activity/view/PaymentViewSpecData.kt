package io.github.nakulov.strata.sample.dagger.payment.activity.view

import androidx.compose.foundation.text.BasicText
import io.github.nakulov.strata.screen.view.StackSlot

const val ORDER_TEXT = "Заказ №5"
const val CLOSE_TEXT = "Закрыть"
const val STACK_TEXT = "Стек кассы"

// Своя реализация вместо мока — TEST-1: содержимое composable-области мок не нарисует.
fun makeStackSlot(): StackSlot {
    return StackSlot { modifier -> BasicText(text = STACK_TEXT, modifier = modifier) }
}
