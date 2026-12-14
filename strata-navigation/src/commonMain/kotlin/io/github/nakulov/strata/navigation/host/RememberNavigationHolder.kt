package io.github.nakulov.strata.navigation.host

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner
import io.github.nakulov.strata.navigation.Route
import io.github.nakulov.strata.navigation.holder.NavigationHolder
import io.github.nakulov.strata.navigation.holder.navigationHolder
import io.github.nakulov.strata.navigation.log.StrataNavigationLogger
import io.github.nakulov.strata.navigation.log.createPlatformLogger
import io.github.nakulov.strata.navigation.screen.Screens

private const val NO_OWNER = "Нет LocalViewModelStoreOwner: держатель навигации создаётся в Activity или окне"

/** Держатель дерева навигации владельца композиции — Activity или окна; см. [navigationHolder]. */
@Composable
public fun rememberNavigationHolder(
    screens: Screens,
    start: Route,
    logger: StrataNavigationLogger = createPlatformLogger(),
): NavigationHolder {
    val owner = checkNotNull(LocalViewModelStoreOwner.current) { NO_OWNER }
    return remember(owner) {
        navigationHolder(
            owner = owner,
            screens = screens,
            start = start,
            logger = logger,
        )
    }
}
