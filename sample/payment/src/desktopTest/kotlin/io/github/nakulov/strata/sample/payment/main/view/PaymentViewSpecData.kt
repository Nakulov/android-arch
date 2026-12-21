package io.github.nakulov.strata.sample.payment.main.view

import androidx.compose.foundation.text.BasicText
import io.github.nakulov.strata.screen.view.StackSlot

const val ORDER_TEXT = "Заказ №7"
const val PAY_TEXT = "Оплатить"
const val CANCEL_TEXT = "Отменить"
const val STACK_TEXT = "Стек оплаты"

// Своя реализация вместо мока — TEST-1: содержимое composable-области мок не нарисует.
fun makeStackSlot(): StackSlot {
    return StackSlot { modifier -> BasicText(text = STACK_TEXT, modifier = modifier) }
}
