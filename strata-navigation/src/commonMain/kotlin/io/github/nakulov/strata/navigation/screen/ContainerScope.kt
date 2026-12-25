package io.github.nakulov.strata.navigation.screen

import androidx.compose.runtime.Composable
import io.github.nakulov.strata.navigation.Route

/**
 * Что знает оболочка контейнера о своих стеках. Её создаёт `StrataNavHost` и передаёт в `container`.
 *
 * ### Как работает
 * Все значения взяты из дерева навигации, поэтому подсветка вкладки или раздела не отстаёт от показанного экрана. Во
 * время перехода оболочка рисуется дважды. У уходящей и у новой свои значения.
 *
 * Стек называют маршрутом, с которым он создан, даже если его первый экран заменён командой `Replace`.
 *
 * Сама область стек не переключает. Оболочка сообщает о выборе наружу, а стек меняет команда `SelectStack`.
 *
 * ### Пример
 * ```
 * @Composable
 * fun HomeShell(scope: ContainerScope, tabConsumer: (Route) -> Unit) {
 *     Column {
 *         Box(modifier = Modifier.weight(weight = 1f)) { scope.Content() }
 *         HomeTabs(
 *             tabs = scope.stacks,
 *             activeTab = scope.activeStack,
 *             tabConsumer = tabConsumer,
 *             modifier = Modifier.containerPanel(scope),
 *         )
 *     }
 * }
 * ```
 *
 * @property containerId id записи контейнера
 * @property stacks маршруты, с которыми созданы стеки, в порядке регистрации
 * @property activeStack маршрут, с которым создан показанный стек
 * @property shownRoutes маршруты стека контейнера, которые сейчас видны, снизу вверх; их несколько, когда экраны стоят
 * рядом. Вложенный контейнер представлен своим маршрутом, диалог сюда не входит
 * @param contentAction рисует экран активного стека
 */
public class ContainerScope
internal constructor(
    internal val containerId: String,
    public val stacks: List<Route>,
    public val activeStack: Route,
    public val shownRoutes: List<Route>,
    private val contentAction: @Composable () -> Unit,
) {

    /**
     * Рисует экран активного стека. Оболочка вызывает его там, где должен быть экран.
     */
    @Composable
    public fun Content() {
        contentAction()
    }
}
