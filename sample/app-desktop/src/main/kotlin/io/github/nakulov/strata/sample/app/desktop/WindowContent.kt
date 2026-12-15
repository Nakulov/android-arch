package io.github.nakulov.strata.sample.app.desktop

import androidx.compose.runtime.Composable
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import io.github.nakulov.strata.navigation.Route
import io.github.nakulov.strata.navigation.host.StrataNavHost
import io.github.nakulov.strata.navigation.host.rememberNavigationHolder
import io.github.nakulov.strata.navigation.screen.Screens

// Дополнительное окно: держатель — у владельца окна, у окна свой стек. «Назад» на корне стека получает обработчик
// приложения: он зарегистрирован до хоста, и хост отдаёт ему «назад», когда стеку некуда возвращаться.
@Composable
fun WindowContent(
    screens: Screens,
    start: Route,
    rootBackAction: () -> Unit,
) {
    val holder = rememberNavigationHolder(screens, start)
    NavigationBackHandler(
        state = rememberNavigationEventState(currentInfo = NavigationEventInfo.None),
        isBackEnabled = true,
        onBackCompleted = rootBackAction,
    )
    StrataNavHost(holder)
}
