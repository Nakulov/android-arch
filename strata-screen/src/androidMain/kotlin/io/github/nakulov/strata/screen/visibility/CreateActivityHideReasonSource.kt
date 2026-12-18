package io.github.nakulov.strata.screen.visibility

import android.app.Activity
import androidx.startup.AppInitializer

// Счёт запущенных Activity — тот же экземпляр, что создал androidx.startup при запуске процесса; источник один для
// экрана записи и для StrataActivity.
internal fun createActivityHideReasonSource(activity: Activity): HideReasonSource {
    val startedActivities = AppInitializer.getInstance(activity)
        .initializeComponent(StartedActivitiesInitializer::class.java)
    return ActivityHideReasonSource(activity, startedActivities)
}
