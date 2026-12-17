package io.github.nakulov.strata.navigation.adaptive.presentation

import androidx.compose.runtime.Composable
import androidx.navigation3.runtime.NavMetadataKey
import androidx.navigation3.runtime.metadata
import io.github.nakulov.strata.navigation.screen.Presentation

/**
 * Экран-список: на широком окне стоит слева, справа — деталь, открытая над ним в том же стеке, или
 * [placeholderAction], пока деталь не открыта. Показывает его стратегия `rememberListDetailStrategy()`.
 *
 * Заглушка только показывает: у неё нет маршрута, своей ViewModel и команд навигации.
 */
public class ListPanePresentation(
    internal val placeholderAction: @Composable () -> Unit,
) : Presentation {

    // По ключу стратегия узнаёт список и берёт его заглушку.
    internal companion object Key : NavMetadataKey<ListPanePresentation>

    override val metadata: Map<String, Any>
        get() = metadata { put(Key, this@ListPanePresentation) }
}
