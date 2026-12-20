package io.github.nakulov.strata.sample.session.main.view

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.navigation3.scene.SceneStrategy
import io.github.nakulov.strata.navigation.Route
import io.github.nakulov.strata.navigation.holder.NavigationHolder
import io.github.nakulov.strata.navigation.host.StrataNavHost
import io.github.nakulov.strata.sample.session.main.view.model.SessionViewState
import io.github.nakulov.strata.screen.news.NoEvents
import io.github.nakulov.strata.screen.view.StrataView

private const val BAR_PADDING = 8
private const val POPUP_PADDING = 24
private const val SCRIM_ALPHA = 0.5f
private const val SIGN_IN = "Войти"
private const val SIGN_OUT = "Выйти"
private const val SHOW_ERROR = "Показать ошибку"
private const val PAY = "Оплатить заказ"
private const val DISMISS_ERROR = "Закрыть"

// View Activity: панель сессии и журнал, стек под ними, попап ошибки поверх всего. Попап — не запись стека:
// экраны под ним видны и onHidden не получают; касание вне попапа закрывает его. Стратегии сцен передаёт
// приложение: они нужны его экранам, а не сессии.
class SessionView(
    private val holder: NavigationHolder,
    private val sceneStrategiesSupplier: @Composable () -> List<SceneStrategy<Route>>,
) : StrataView<SessionViewState, NoEvents, SessionActions>() {

    @Composable
    override fun Content(state: SessionViewState, actions: SessionActions) {
        Box(modifier = Modifier.fillMaxSize()) {
            Column(modifier = Modifier.fillMaxSize()) {
                SessionBar(state, actions)
                StrataNavHost(
                    holder,
                    modifier = Modifier.weight(weight = 1f),
                    sceneStrategies = sceneStrategiesSupplier(),
                )
            }
            state.error?.let { message -> ErrorPopup(message, actions) }
        }
    }

    @Composable
    private fun SessionBar(state: SessionViewState, actions: SessionActions) {
        Column(
            modifier = Modifier.background(Color.LightGray)
                .padding(all = BAR_PADDING.dp),
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(BAR_PADDING.dp)) {
                if (state.isSignedIn) {
                    BasicText(text = SIGN_OUT, modifier = Modifier.clickable { actions.signOut() })
                } else {
                    BasicText(text = SIGN_IN, modifier = Modifier.clickable { actions.signIn() })
                }
                BasicText(text = SHOW_ERROR, modifier = Modifier.clickable { actions.showError() })
                BasicText(text = PAY, modifier = Modifier.clickable { actions.pay() })
            }
            state.history.forEach { entry -> BasicText(text = entry) }
        }
    }

    @Composable
    private fun ErrorPopup(message: String, actions: SessionActions) {
        Box(
            modifier = Modifier.fillMaxSize()
                .background(Color.Black.copy(alpha = SCRIM_ALPHA))
                .clickable { actions.dismissError() },
            contentAlignment = Alignment.Center,
        ) {
            Column(
                // Пустой clickable гасит касание: оно не доходит до скрима и не закрывает попап.
                modifier = Modifier.clickable {}
                    .background(Color.White)
                    .padding(all = POPUP_PADDING.dp),
            ) {
                BasicText(text = message)
                BasicText(text = DISMISS_ERROR, modifier = Modifier.clickable { actions.dismissError() })
            }
        }
    }
}
