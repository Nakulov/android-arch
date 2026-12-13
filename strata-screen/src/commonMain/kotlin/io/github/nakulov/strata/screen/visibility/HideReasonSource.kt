package io.github.nakulov.strata.screen.visibility

import io.github.nakulov.strata.screen.viewmodel.VisibilityReason

// Причина скрытия зависит от платформы: Android — смена конфигурации и другие Activity, десктоп — окно.
internal interface HideReasonSource {

    // lifecycle экрана опустился ниже STARTED.
    fun getStopReason(): VisibilityReason

    // View экрана ушла из композиции.
    fun getLeaveReason(): VisibilityReason
}
