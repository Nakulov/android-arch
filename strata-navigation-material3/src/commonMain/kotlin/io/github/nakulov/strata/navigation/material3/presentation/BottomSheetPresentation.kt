package io.github.nakulov.strata.navigation.material3.presentation

import androidx.navigation3.runtime.NavMetadataKey
import androidx.navigation3.runtime.metadata
import io.github.nakulov.strata.navigation.screen.Presentation

private const val PARTIAL_HEIGHT_WITHOUT_SWIPE =
    "Промежуточная высота без свайпа: развернуть sheet пользователю нечем"

/**
 * Показывает экран в bottom sheet поверх предыдущего.
 *
 * ### Как работает
 * Рисует sheet стратегия `rememberBottomSheetStrategy`. Без неё экран займёт всё окно. Экран под sheet остаётся виден.
 * Если sheet закрыл пользователь, результата нет.
 *
 * Если запретить все три способа закрытия, sheet закроет только команда `Pop` самого экрана. Тогда экрану нужна своя
 * кнопка, иначе пользователь не выйдет.
 *
 * ### Пример
 * ```
 * screen<FilterRoute, FilterResult>(presentation = BottomSheetPresentation()) { _ -> FilterScreen() }
 * ```
 *
 * @property isDismissibleOnBack закрывается ли sheet по «назад»; по умолчанию — да
 * @property isDismissibleOnClickOutside закрывается ли sheet касанием вне его; по умолчанию — да
 * @property isDismissibleOnSwipe закрывается ли sheet свайпом вниз и касанием полоски; по умолчанию — да. `false` —
 * полоски тоже нет
 * @property hasPartialHeight открывается ли высокий sheet сначала до половины окна; по умолчанию — сразу целиком.
 * Развёрнутый свайпом sheet первое «назад» сворачивает до половины, следующее — закрывает
 * @throws IllegalArgumentException если [hasPartialHeight] включён, а [isDismissibleOnSwipe] выключен: развернуть sheet
 * было бы нечем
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
