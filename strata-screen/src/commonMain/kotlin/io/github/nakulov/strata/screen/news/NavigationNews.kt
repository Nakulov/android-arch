package io.github.nakulov.strata.screen.news

/**
 * Маркер News, по которой экран куда-то переходит. Её получает [Router.onNavigation]. У экрана один общий тип таких
 * News, обычно `sealed interface`.
 */
public interface NavigationNews
