package io.github.nakulov.strata.screen.visibility

import io.github.nakulov.strata.screen.viewmodel.VisibilityReason

// Причина скрытия зависит от платформы: Android — смена конфигурации и другие Activity, десктоп — окно.
internal interface HideReasonSource {

    // Хост экрана — Activity или окно — остановлен, lifecycle экрана опустился ниже STARTED вместе с ним.
    fun getStopReason(): VisibilityReason

    // View экрана ушла из композиции.
    fun getLeaveReason(): VisibilityReason
}
