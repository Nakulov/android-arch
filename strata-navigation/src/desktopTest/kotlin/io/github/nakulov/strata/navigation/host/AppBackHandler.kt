package io.github.nakulov.strata.navigation.host

import androidx.compose.runtime.Composable
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState

/** Обработчик «назад» приложения в окне: стоит до хоста и отмечает в [events], что «назад» дошёл до приложения. */
@Composable
fun AppBackHandler(events: HostEvents) {
    NavigationBackHandler(
        state = rememberNavigationEventState(currentInfo = NavigationEventInfo.None),
        isBackEnabled = true,
        onBackCompleted = { events.onAppBack() },
    )
}
