package io.github.nakulov.strata.screen.news

/**
 * Маркер News, по которой экран куда-то переходит. Её получает [Router.onNavigation]. У экрана один общий тип таких
 * News, обычно `sealed interface`. Экран без переходов — [NoNavigation].
 *
 * ### Когда
 * Фича отправляет её из `preProcessor`: переходу обычно не важно новое состояние. Если переходу нужно новое
 * состояние, News отправляет `postProcessor`.
 */
public interface NavigationNews : ScreenNews
