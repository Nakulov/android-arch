package io.github.nakulov.strata.screen.news

/**
 * Навигация экрана, который никуда не переходит: Router такого экрана — [NoNavigationRouter]. Значений нет — фича
 * не может отправить `NoNavigation` как News.
 */
public sealed interface NoNavigation : NavigationNews
