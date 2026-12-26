package io.github.nakulov.strata.navigation.tree

// isTopmost — запись на вершине своего стека и каждый контейнер над ней — на вершине своего: экран фонового стека
// принимает команды, экран под диалогом — нет. isStackTopmost — то же про контейнеры, но запись может быть не на
// вершине: над ней открыты только экраны её стека.
internal data class EntryLocation(
    val address: StackAddress,
    val isTopmost: Boolean,
    val isStackTopmost: Boolean,
)
