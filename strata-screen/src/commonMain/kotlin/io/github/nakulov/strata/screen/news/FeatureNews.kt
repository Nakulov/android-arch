package io.github.nakulov.strata.screen.news

/**
 * Маркер News фичи для ViewModel: `StrataViewModel` передаёт её в `onNews` — так ViewModel связывает фичи экрана.
 * Тип News фичи — наследник: `sealed interface SearchNews : FeatureNews`.
 */
public interface FeatureNews : ScreenNews
