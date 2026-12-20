package io.github.nakulov.strata.sample.session.login.view

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import io.github.nakulov.strata.sample.session.login.view.model.LoginViewState
import io.github.nakulov.strata.screen.news.NoEvents
import io.github.nakulov.strata.screen.view.StrataView

private const val SCREEN_PADDING = 16
private const val TITLE = "Вход: кнопка «Войти» на панели сверху"
private const val SHOW_HINT = "Подробнее"
private const val HIDE_HINT = "Скрыть"
private const val HINT = "Вход — часть сессии: «Войти» меняет стек целиком, «назад» сюда не вернёт"

internal class LoginView : StrataView<LoginViewState, NoEvents, LoginActions>() {

    @Composable
    override fun Content(state: LoginViewState, actions: LoginActions) {
        val toggleLabel = if (state.isHintShown) HIDE_HINT else SHOW_HINT
        Column(
            modifier = Modifier.background(Color.White)
                .padding(all = SCREEN_PADDING.dp),
        ) {
            BasicText(text = TITLE)
            BasicText(text = toggleLabel, modifier = Modifier.clickable { actions.toggleHint() })
            if (state.isHintShown) {
                BasicText(text = HINT)
            }
        }
    }
}
