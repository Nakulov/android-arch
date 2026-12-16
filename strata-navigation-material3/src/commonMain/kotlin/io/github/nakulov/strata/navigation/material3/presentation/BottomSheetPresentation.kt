package io.github.nakulov.strata.navigation.material3.presentation

import androidx.navigation3.runtime.NavMetadataKey
import androidx.navigation3.runtime.metadata
import io.github.nakulov.strata.navigation.screen.Presentation

/**
 * Экран в bottom sheet поверх предыдущего экрана; показывает его стратегия `rememberBottomSheetStrategy()` из
 * `StrataNavHost(sceneStrategies = …)`. [isDismissibleOnBack] — закрывается «назад», [isDismissibleOnClickOutside] —
 * касанием вне sheet, [isDismissibleOnSwipe] — свайпом вниз и касанием полоски; без свайпа полоски нет. Закрытие
 * снимает запись sheet без результата. Запрещены все три способа — sheet закрывает только сам экран своим `Pop`:
 * дай пользователю кнопку, иначе он заперт.
 */
public data class BottomSheetPresentation(
    public val isDismissibleOnBack: Boolean = true,
    public val isDismissibleOnClickOutside: Boolean = true,
    public val isDismissibleOnSwipe: Boolean = true,
) : Presentation {

    // По ключу стратегия узнаёт запись, которую показывать в sheet, и её настройки.
    internal companion object Key : NavMetadataKey<BottomSheetPresentation>

    override val metadata: Map<String, Any>
        get() = metadata { put(Key, this@BottomSheetPresentation) }
}
