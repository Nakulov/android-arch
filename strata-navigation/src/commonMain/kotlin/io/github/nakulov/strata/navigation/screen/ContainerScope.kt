package io.github.nakulov.strata.navigation.screen

import androidx.compose.runtime.Composable
import io.github.nakulov.strata.navigation.Route

/**
 * Область оболочки контейнера: [tabs] — вкладки в порядке регистрации, [activeTab] — показанная, [Content] — её
 * экран. Всё — из дерева навигации: подсветка вкладки не отстаёт от содержимого. Область даёт хост.
 */
public class ContainerScope
internal constructor(
    internal val containerId: String,
    public val tabs: List<Route>,
    public val activeTab: Route,
    private val contentAction: @Composable () -> Unit,
) {

    @Composable
    public fun Content() {
        contentAction()
    }
}
