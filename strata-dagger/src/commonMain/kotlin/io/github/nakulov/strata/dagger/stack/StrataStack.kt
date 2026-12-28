package io.github.nakulov.strata.dagger.stack

import io.github.nakulov.strata.dagger.StrataDaggerGeneratedApi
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
@OptIn(StrataDaggerGeneratedApi::class)
public class StrataStack
internal constructor(
    internal val component: StackComponent,
    missingRoute: MissingRoute,
) {

    /**
     * Все экраны стека. Набор передают держателю навигации.
     */
    public val screens: Screens = Screens(
        component.getScreens(),
        missingMessageFunction = { route -> missingRoute.createMessage(route) },
    )
}
