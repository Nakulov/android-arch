package io.github.nakulov.strata.dagger.stack

import io.github.nakulov.strata.dagger.StrataDaggerGeneratedApi
import io.github.nakulov.strata.navigation.screen.ScreenFactory
import io.github.nakulov.strata.navigation.screen.Screens

/**
 * Один стек экранов. Его создаёт [StackFactory].
 *
 * ### Пример
 * ```
 * val stack = appComponent.getMainStack()
 *     .create()
 * val screens = stack.screens
 * ```
 *
 * @param factories описания экранов, по одному на класс маршрута
 * @throws IllegalArgumentException если два экрана открываются одним маршрутом
 */
public class StrataStack
@StrataDaggerGeneratedApi
public constructor(
    factories: Set<ScreenFactory<*>>,
) {

    /**
     * Все экраны стека. Набор передают держателю навигации.
     */
    public val screens: Screens = Screens(factories)
}
