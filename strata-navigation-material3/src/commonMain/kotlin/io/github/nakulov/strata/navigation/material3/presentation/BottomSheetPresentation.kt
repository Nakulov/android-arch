package io.github.nakulov.strata.navigation.material3.presentation

import androidx.navigation3.runtime.NavMetadataKey
import androidx.navigation3.runtime.metadata
import io.github.nakulov.strata.navigation.screen.Presentation

private const val PARTIAL_HEIGHT_WITHOUT_SWIPE =
    "Промежуточная высота без свайпа: развернуть sheet пользователю нечем"

/**
 * Экран в bottom sheet поверх предыдущего экрана; показывает его стратегия `rememberBottomSheetStrategy()` из
 * `StrataNavHost(sceneStrategies = …)`. [isDismissibleOnBack] — закрывается «назад», [isDismissibleOnClickOutside] —
 * касанием вне sheet, [isDismissibleOnSwipe] — свайпом вниз и касанием полоски; без свайпа полоски нет. Закрытие
 * снимает запись sheet без результата. Запрещены все три способа — sheet закрывает только сам экран своим `Pop`:
 * дай пользователю кнопку, иначе он заперт.
 *
 * [hasPartialHeight] — высокий sheet открывается до половины окна и разворачивается свайпом; «назад» на развёрнутом
 * сначала сворачивает его до половины, следующее — закрывает. Без свайпа не работает.
 */
public data class BottomSheetPresentation(
    public val isDismissibleOnBack: Boolean = true,
    public val isDismissibleOnClickOutside: Boolean = true,
    public val isDismissibleOnSwipe: Boolean = true,
    public val hasPartialHeight: Boolean = false,
) : Presentation {

    // По ключу стратегия узнаёт запись, которую показывать в sheet, и её настройки.
    internal companion object Key : NavMetadataKey<BottomSheetPresentation>

    override val metadata: Map<String, Any>
        get() = metadata { put(Key, this@BottomSheetPresentation) }

    init {
        require(isDismissibleOnSwipe || !hasPartialHeight) { PARTIAL_HEIGHT_WITHOUT_SWIPE }
    }
}
