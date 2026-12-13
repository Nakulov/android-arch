package io.github.nakulov.strata.navigation.tree

// isTopmost — запись на вершине своего стека и каждый контейнер над ней — на вершине своего: фоновая вкладка
// принимает команды, экран под диалогом — нет.
internal data class EntryLocation(
    val address: StackAddress,
    val isTopmost: Boolean,
)
