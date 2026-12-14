package io.github.nakulov.strata.navigation.host

import androidx.navigation3.runtime.NavEntry
import io.github.nakulov.strata.navigation.Route

// Записи дерева для NavDisplay: видимые записи по порядку и оболочки контейнеров вокруг каждой — по contentKey
// записи, от внешнего контейнера к внутреннему.
internal class TreeNavEntries(
    val visibleEntries: List<NavEntry<Route>>,
    val shellsByContentKey: Map<Any, List<ContainerShell>>,
)
