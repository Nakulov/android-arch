package io.github.nakulov.strata.screen.news

/**
 * Маркер News фичи для навигации: `StrataViewModel` передаёт её Router экрана. Тип навигации экрана — наследник:
 * `sealed interface SearchNavigation : NavigationNews`.
 */
public interface NavigationNews : ScreenNews
