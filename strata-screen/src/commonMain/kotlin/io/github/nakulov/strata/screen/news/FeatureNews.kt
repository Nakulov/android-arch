package io.github.nakulov.strata.screen.news

/**
 * Маркер News фичи для ViewModel: `StrataViewModel` передаёт её в `onNews`.
 *
 * ### Когда
 * Одну фичу экрана нужно связать с другой: ViewModel получает News первой и отправляет Wish второй.
 *
 * ### Пример
 * ```
 * sealed interface SearchNews : FeatureNews {
 *
 *     data object FirstFound : SearchNews
 * }
 * ```
 */
public interface FeatureNews : ScreenNews
