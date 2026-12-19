package io.github.nakulov.strata.navigation.screen

import androidx.compose.runtime.Composable
import io.github.nakulov.strata.navigation.Route

/**
 * Что знает оболочка контейнера о своих вкладках. Её создаёт `StrataNavHost` и передаёт в `container`.
 *
 * ### Как работает
 * Все значения взяты из дерева навигации, поэтому подсветка вкладки не отстаёт от показанного экрана. Во время
 * перехода оболочка рисуется дважды. У уходящей и у новой свои значения.
 *
 * Сама область вкладку не переключает. Оболочка сообщает о выборе наружу, а вкладку меняет команда `SelectTab`.
 *
 * ### Пример
 * ```
 * @Composable
 * fun HomeShell(scope: ContainerScope, tabConsumer: (Route) -> Unit) {
 *     Column {
 *         Box(modifier = Modifier.weight(weight = 1f)) { scope.Content() }
 *         HomeTabs(
 *             tabs = scope.tabs,
 *             activeTab = scope.activeTab,
 *             tabConsumer = tabConsumer,
 *             modifier = Modifier.containerPanel(scope),
 *         )
 *     }
 * }
 * ```
 *
 * @property containerId id записи контейнера
 * @property tabs маршруты вкладок в порядке регистрации
 * @property activeTab маршрут показанной вкладки
 * @property shownRoutes маршруты стека контейнера, которые сейчас видны, снизу вверх; их несколько, когда экраны стоят
 * рядом. Вложенный контейнер представлен своим маршрутом, диалог сюда не входит
 * @param contentAction рисует экран активной вкладки
 */
public class ContainerScope
internal constructor(
    internal val containerId: String,
    public val tabs: List<Route>,
    public val activeTab: Route,
    public val shownRoutes: List<Route>,
    private val contentAction: @Composable () -> Unit,
) {

    /**
     * Рисует экран показанной вкладки. Оболочка вызывает его там, где должен быть экран.
     */
    @Composable
    public fun Content() {
        contentAction()
    }
}
