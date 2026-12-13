package io.github.nakulov.strata.navigation.tree

internal fun makeFeedTarget(): StackTarget {
    return StackTarget(state = makeTreeState(), address = makeFeedAddress())
}
