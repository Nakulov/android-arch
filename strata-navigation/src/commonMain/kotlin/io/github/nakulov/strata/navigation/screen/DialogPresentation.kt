package io.github.nakulov.strata.navigation.screen

import androidx.compose.ui.window.DialogProperties
import androidx.navigation3.scene.DialogSceneStrategy

/**
 * Показывает экран диалогом поверх предыдущего.
 *
 * ### Как работает
 * Экран под диалогом остаётся виден. Если диалог закрыл пользователь, результата нет.
 *
 * ### Пример
 * ```
 * screen<FilterRoute, FilterResult>(presentation = DialogPresentation(isDismissibleOnBack = false)) { _ ->
 *     FilterScreen()
 * }
 * ```
 *
 * @property isDismissibleOnBack закрывается ли диалог по «назад»; по умолчанию — да
 * @property isDismissibleOnClickOutside закрывается ли диалог касанием вне его; по умолчанию — да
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
