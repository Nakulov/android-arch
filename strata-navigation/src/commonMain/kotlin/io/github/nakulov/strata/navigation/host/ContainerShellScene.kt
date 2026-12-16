package io.github.nakulov.strata.navigation.host

import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.scene.Scene
import io.github.nakulov.strata.navigation.Route

// Сцена в оболочках контейнеров. Ключ, записи и метаданные — исходной сцены: NavDisplay анимирует переходы как без
// оболочек. Оболочки читаются из State при отрисовке — активная вкладка в них всегда из текущего дерева. Карта — по
// видимым записям: после смены вкладки записи уходящей сцены в ней нет, и сцена дорисовывает оболочки, с которыми её
// создали, — иначе посреди перехода экран теряет оболочку, а панель — пару общего элемента. createdShells — оболочки
// каждой записи сцены: по ним уходящая сцена знает и свои показанные маршруты.
internal data class ContainerShellScene(
    private val scene: Scene<Route>,
    private val contentKey: Any,
    private val shellsState: State<Map<Any, List<ContainerShell>>>,
    private val createdShells: Map<Any, List<ContainerShell>>,
) : Scene<Route> {

    override val key: Any = scene.key
    override val entries: List<NavEntry<Route>> = scene.entries
    override val previousEntries: List<NavEntry<Route>> = scene.previousEntries
    override val metadata: Map<String, Any> = scene.metadata
    override val content: @Composable () -> Unit = {
        ShellsContent(findShells(contentKey))
    }

    // Внешняя оболочка — первой; её слот — остальные оболочки, внутри последней — экран исходной сцены.
    @Composable
    private fun ShellsContent(shells: List<ContainerShell>) {
        val outerShell = shells.firstOrNull()
        if (outerShell == null) {
            scene.content()
        } else {
            outerShell.Content(getShownRoutes(outerShell.containerId)) { ShellsContent(shells.drop(n = 1)) }
        }
    }

    private fun findShells(entryKey: Any): List<ContainerShell> {
        return (shellsState.value[entryKey] ?: createdShells[entryKey]).orEmpty()
    }

    // Два экрана вложенного контейнера видны через одну его запись — в списке она один раз.
    private fun getShownRoutes(containerId: String): List<Route> {
        return entries.flatMap { entry -> findShells(entry.contentKey) }
            .filter { shell -> shell.containerId == containerId }
            .map { shell -> shell.shownEntry }
            .distinctBy { entry -> entry.id }
            .map { entry -> entry.route }
    }
}
