package io.github.nakulov.strata.screen.visibility

import androidx.activity.compose.LocalActivity
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.startup.AppInitializer

private const val NO_ACTIVITY = "Нет LocalActivity: экран Strata на Android рисуется внутри Activity"

// Счёт запущенных Activity — тот же экземпляр, что создал androidx.startup при запуске процесса.
@Composable
internal actual fun rememberHideReasonSource(): HideReasonSource {
    val activity = checkNotNull(LocalActivity.current) { NO_ACTIVITY }
    return remember(activity) {
        val startedActivities = AppInitializer.getInstance(activity)
            .initializeComponent(StartedActivitiesInitializer::class.java)
        ActivityHideReasonSource(activity, startedActivities)
    }
}
