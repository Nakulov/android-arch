package io.github.nakulov.strata.navigation.screen

import androidx.compose.runtime.Composable
import io.github.nakulov.strata.navigation.Route

/**
 * Область оболочки контейнера: [tabs] — вкладки в порядке регистрации, [activeTab] — показанная, [Content] — её
 * экран. Всё — из дерева навигации: подсветка вкладки не отстаёт от содержимого. Область даёт хост.
 *
 * [shownRoutes] — маршруты стека этого контейнера, которые видны внутри оболочки, снизу вверх: один экран или
 * несколько рядом, если так решила `SceneStrategy`. Вложенный контейнер — своим маршрутом, диалог не входит. Во
 * время перехода у уходящей и приходящей оболочки — свои значения.
 */
public class ContainerScope
internal constructor(
    internal val containerId: String,
    public val tabs: List<Route>,
    public val activeTab: Route,
    public val shownRoutes: List<Route>,
    private val contentAction: @Composable () -> Unit,
) {

    @Composable
    public fun Content() {
        contentAction()
    }
}
