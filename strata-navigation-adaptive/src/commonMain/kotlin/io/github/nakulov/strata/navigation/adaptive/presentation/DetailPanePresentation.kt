package io.github.nakulov.strata.navigation.adaptive.presentation

import androidx.navigation3.runtime.metadata
import io.github.nakulov.strata.navigation.screen.Presentation

/**
 * Помечает экран как деталь: на широком окне он стоит справа от списка.
 *
 * ### Как работает
 * Список — ближайший под деталью экран с [ListPanePresentation] в том же стеке. Между ними могут лежать только другие
 * детали. Если списка нет, деталь занимает всё окно. Рядом экраны ставит `rememberListDetailStrategy`.
 */
public data object DetailPanePresentation : Presentation {

    override val metadata: Map<String, Any>
        get() = metadata { put(DetailPaneKey, DetailPanePresentation) }
}
