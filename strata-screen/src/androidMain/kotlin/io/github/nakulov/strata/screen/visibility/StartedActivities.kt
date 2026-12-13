package io.github.nakulov.strata.screen.visibility

import android.app.Activity
import android.app.Application
import android.os.Bundle

// Запущенные Activity процесса — сразу, без задержки ProcessLifecycleOwner (700 мс): экран отличает уход приложения
// в фон от Activity поверх в момент своего ON_STOP.
internal class StartedActivities : Application.ActivityLifecycleCallbacks {

    private val activities = mutableSetOf<Activity>()

    override fun onActivityStarted(activity: Activity) {
        activities += activity
    }

    override fun onActivityStopped(activity: Activity) {
        activities -= activity
    }

    override fun onActivityCreated(activity: Activity, savedInstanceState: Bundle?) {
        // Создание Activity не запускает её.
    }

    override fun onActivityResumed(activity: Activity) {
        // Запуск считается по onActivityStarted.
    }

    override fun onActivityPaused(activity: Activity) {
        // Остановка считается по onActivityStopped.
    }

    override fun onActivitySaveInstanceState(activity: Activity, outState: Bundle) {
        // Сохранение состояния запуск не меняет.
    }

    override fun onActivityDestroyed(activity: Activity) {
        // Уничтожению всегда предшествует onActivityStopped.
    }

    // ON_STOP lifecycle экрана приходит раньше onActivityStopped: своя Activity ещё в счёте.
    fun hasStartedExcept(activity: Activity): Boolean {
        return (activities - activity).isNotEmpty()
    }
}
