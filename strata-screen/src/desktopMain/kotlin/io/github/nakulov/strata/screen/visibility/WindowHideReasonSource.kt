package io.github.nakulov.strata.screen.visibility

import io.github.nakulov.strata.screen.viewmodel.VisibilityReason

// Десктоп: lifecycle окна опускается ниже STARTED, только когда окно свёрнуто; смены конфигурации нет.
internal object WindowHideReasonSource : HideReasonSource {

    override fun getStopReason(): VisibilityReason = VisibilityReason.AppForeground

    override fun getLeaveReason(): VisibilityReason = VisibilityReason.Navigation
}
