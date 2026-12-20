package io.github.nakulov.strata.sample.session.main.view

import io.github.nakulov.strata.sample.session.main.view.model.SessionViewState

const val SIGN_IN_TEXT = "Войти"
const val SIGN_OUT_TEXT = "Выйти"
const val SHOW_ERROR_TEXT = "Показать ошибку"
const val PAY_TEXT = "Оплатить заказ"
const val DISMISS_ERROR_TEXT = "Закрыть"
const val CREATED_ENTRY = "onCreate"
const val ERROR_TEXT = "Сбой"
const val LOGIN_TITLE_TEXT = "Вход: кнопка «Войти» на панели сверху"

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
