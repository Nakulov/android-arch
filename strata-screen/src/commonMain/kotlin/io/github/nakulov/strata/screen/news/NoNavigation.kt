package io.github.nakulov.strata.screen.news

/**
 * Навигация экрана, который никуда не переходит.
 *
 * ### Когда
 * У экрана нет переходов: его Router — [NoNavigationRouter].
 *
 * ### Как работает
 * У интерфейса нет значений, поэтому фича не может отправить `NoNavigation` как News.
 */
public sealed interface NoNavigation : NavigationNews
