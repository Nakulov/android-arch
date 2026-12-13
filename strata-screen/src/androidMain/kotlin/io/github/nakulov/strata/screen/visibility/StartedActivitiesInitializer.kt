package io.github.nakulov.strata.screen.visibility

import android.app.Application
import android.content.Context
import androidx.startup.Initializer

// androidx.startup создаёт его при запуске процесса (манифест модуля) — до первой Activity; экран берёт тот же
// экземпляр через AppInitializer.
internal class StartedActivitiesInitializer : Initializer<StartedActivities> {

    override fun create(context: Context): StartedActivities {
        val activities = StartedActivities()
        val application = context.applicationContext as Application
        application.registerActivityLifecycleCallbacks(activities)
        return activities
    }

    override fun dependencies(): List<Class<out Initializer<*>>> {
        return emptyList()
    }
}
