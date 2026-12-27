package io.github.nakulov.strata.dagger.stack

import io.github.nakulov.strata.navigation.screen.ScreenFactory
import io.github.nakulov.strata.navigation.screen.Screens

/**
 * Один стек экранов. Его даёт [StackFactory].
 *
 * ### Пример
 * ```
 * val stack = rememberStack(appComponent.getMainStack())
 * val screens = stack.screens
 * ```
 */
public class StrataStack
internal constructor(
    factories: Set<ScreenFactory<*>>,
    missingRoute: MissingRoute,
) {

    /**
     * Все экраны стека. Набор передают держателю навигации.
     */
    public val screens: Screens = Screens(
        factories = factories,
        missingMessageFunction = { route -> missingRoute.createMessage(route) },
    )
}
