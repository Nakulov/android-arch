package io.github.nakulov.strata.navigation.adaptive.presentation

import androidx.navigation3.runtime.metadata
import io.github.nakulov.strata.navigation.screen.Presentation

/**
 * Экран-деталь: на широком окне стоит справа от ближайшего списка под ним в том же стеке. Между ними — только другие
 * детали; списка под деталью нет — она занимает всё окно.
 */
public data object DetailPanePresentation : Presentation {

    override val metadata: Map<String, Any>
        get() = metadata { put(DetailPaneKey, DetailPanePresentation) }
}
