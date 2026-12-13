package io.github.nakulov.strata.navigation.screen

import androidx.compose.ui.window.DialogProperties
import androidx.navigation3.scene.DialogSceneStrategy

/**
 * Экран-диалог поверх предыдущего экрана: [isDismissibleOnBack] — закрывается «назад», [isDismissibleOnClickOutside] —
 * касанием вне диалога. Закрытие снимает запись диалога без результата.
 */
public data class DialogPresentation(
    public val isDismissibleOnBack: Boolean = true,
    public val isDismissibleOnClickOutside: Boolean = true,
) : Presentation {

    override val metadata: Map<String, Any>
        get() = DialogSceneStrategy.dialog(
            DialogProperties(
                dismissOnBackPress = isDismissibleOnBack,
                dismissOnClickOutside = isDismissibleOnClickOutside,
            ),
        )
}
