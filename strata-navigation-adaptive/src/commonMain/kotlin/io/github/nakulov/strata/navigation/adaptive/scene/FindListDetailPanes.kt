package io.github.nakulov.strata.navigation.adaptive.scene

import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.get
import io.github.nakulov.strata.navigation.Route
import io.github.nakulov.strata.navigation.adaptive.presentation.DetailPaneKey
import io.github.nakulov.strata.navigation.adaptive.presentation.ListPanePresentation
import io.github.nakulov.strata.navigation.host.StackKey

// Решает верхняя запись, иначе рядом со списком окажется чужая деталь: список — он и заглушка; деталь — она и
// ближайший список под ней, между ними только детали, все — из одного стека. Пары нет — запись занимает всё окно.
internal fun findListDetailPanes(entries: List<NavEntry<Route>>): ListDetailPanes? {
    val top = entries.lastOrNull()
    val base = entries.lastOrNull { entry -> entry.metadata[DetailPaneKey] == null }
    val presentation = base?.metadata
        ?.get(ListPanePresentation.Key)
    if (top == null || base == null || presentation == null) return null
    return ListDetailPanes(
        list = base,
        presentation = presentation,
        detail = top.takeIf { entry -> entry !== base },
    ).takeIf { base.metadata[StackKey] == top.metadata[StackKey] }
}
