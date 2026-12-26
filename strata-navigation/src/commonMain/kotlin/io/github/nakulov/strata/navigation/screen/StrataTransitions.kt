package io.github.nakulov.strata.navigation.screen

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith

private const val FADE_MILLIS = 300

/**
 * Анимации переходов между экранами в `StrataNavHost`.
 *
 * ### Когда
 * Переход по умолчанию, растворение, не подходит. Переход хоста действует на все экраны, переход в описании экрана
 * или контейнера — только на него.
 *
 * ### Как работает
 * Переход задаёт экран, который открыли или закрыли. Если одной командой закрыли один экран и открыли другой, переход
 * задаёт открытый. Контейнер открывается и закрывается целиком, со своим переходом, а не с переходом шага.
 *
 * Смена стека контейнера экран не открывает, поэтому работает переход хоста. Если верхний экран тот же, а изменилась
 * только раскладка, например окно стало шире, перехода нет.
 *
 * ### Пример
 * ```
 * StrataTransitions(
 *     forwardFunction = { slideInHorizontally { width -> width } togetherWith fadeOut() },
 *     backwardFunction = { fadeIn() togetherWith slideOutHorizontally { width -> width } },
 *     predictiveBackFunction = { _ -> fadeIn() togetherWith fadeOut() },
 * )
 * ```
 *
 * @property forwardFunction переход при открытии экрана
 * @property backwardFunction переход при возврате
 * @property predictiveBackFunction переход, пока пользователь ведёт жест «назад»; получает край экрана, с которого
 * начат жест
 */
public class StrataTransitions(
    public val forwardFunction: AnimatedContentTransitionScope<*>.() -> ContentTransform,
    public val backwardFunction: AnimatedContentTransitionScope<*>.() -> ContentTransform,
    public val predictiveBackFunction: AnimatedContentTransitionScope<*>.(swipeEdge: Int) -> ContentTransform,
) {

    public companion object {

        /**
         * Растворение: новый экран проступает на месте старого. Одинаково для всех направлений.
         */
        public val default: StrataTransitions = StrataTransitions(
            forwardFunction = { createFade() },
            backwardFunction = { createFade() },
            predictiveBackFunction = { _ -> createFade() },
        )

        private fun createFade(): ContentTransform {
            val enter = fadeIn(animationSpec = tween(durationMillis = FADE_MILLIS))
            val exit = fadeOut(animationSpec = tween(durationMillis = FADE_MILLIS))
            return enter togetherWith exit
        }
    }
}
