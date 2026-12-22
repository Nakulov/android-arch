package io.github.nakulov.strata.sample.session.main.view

import androidx.compose.foundation.text.BasicText
import io.github.nakulov.strata.sample.session.main.view.model.SessionViewState
import io.github.nakulov.strata.screen.view.StackSlot

const val SIGN_IN_TEXT = "Войти"
const val SIGN_OUT_TEXT = "Выйти"
const val SHOW_ERROR_TEXT = "Показать ошибку"
const val PAY_TEXT = "Оплатить заказ"
const val DISMISS_ERROR_TEXT = "Закрыть"
const val CREATED_ENTRY = "onCreate"
const val ERROR_TEXT = "Сбой"
const val STACK_TEXT = "Стек сессии"

fun makeSignedOutViewState(): SessionViewState {
    return SessionViewState(isSignedIn = false, history = listOf(CREATED_ENTRY))
}

fun makeSignedInViewState(): SessionViewState {
    return SessionViewState(isSignedIn = true, history = emptyList())
}

fun makeErrorViewState(): SessionViewState {
    return SessionViewState(
        isSignedIn = false,
        history = emptyList(),
        error = ERROR_TEXT,
    )
}

// Своя реализация вместо мока — TEST-1: содержимое composable-области мок не нарисует.
fun makeStackSlot(): StackSlot {
    return StackSlot { modifier -> BasicText(text = STACK_TEXT, modifier = modifier) }
}
