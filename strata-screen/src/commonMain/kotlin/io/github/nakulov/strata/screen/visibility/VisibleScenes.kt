package io.github.nakulov.strata.screen.visibility

import io.github.nakulov.strata.screen.viewmodel.VisibilityReason

// При переходе внутри контейнера его экран недолго рисуют две сцены, а ViewModel у них одна: новая показана раньше,
// чем скрыта старая. Для ViewModel экран виден, пока показана хотя бы одна сцена.
internal class VisibleScenes(
    private val visibleAction: () -> Unit,
    private val hiddenConsumer: (VisibilityReason) -> Unit,
) {

    private var count = 0

    fun show() {
        count++
        if (count == 1) {
            visibleAction()
        }
    }

    fun hide(reason: VisibilityReason) {
        check(count > 0) { "Скрыта сцена, которую не показывали" }
        count--
        if (count == 0) {
            hiddenConsumer(reason)
        }
    }
}
