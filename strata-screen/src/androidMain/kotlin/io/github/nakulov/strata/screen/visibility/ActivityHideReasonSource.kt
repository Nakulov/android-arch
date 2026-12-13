package io.github.nakulov.strata.screen.visibility

import android.app.Activity
import io.github.nakulov.strata.screen.viewmodel.VisibilityReason

// Обёртка над Activity: смена конфигурации и другие запущенные Activity — только здесь.
internal class ActivityHideReasonSource(
    private val activity: Activity,
    private val startedActivities: StartedActivities,
) : HideReasonSource {

    override fun getStopReason(): VisibilityReason {
        if (activity.isChangingConfigurations) return VisibilityReason.ConfigurationChange
        return if (startedActivities.hasStartedExcept(activity)) {
            VisibilityReason.Navigation
        } else {
            VisibilityReason.AppForeground
        }
    }

    override fun getLeaveReason(): VisibilityReason {
        return if (activity.isChangingConfigurations) {
            VisibilityReason.ConfigurationChange
        } else {
            VisibilityReason.Navigation
        }
    }
}
