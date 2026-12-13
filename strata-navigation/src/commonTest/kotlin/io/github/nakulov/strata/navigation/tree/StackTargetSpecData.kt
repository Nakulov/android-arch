package io.github.nakulov.strata.navigation.tree

import io.github.nakulov.strata.navigation.makeTreeState

internal fun makeFeedTarget(): StackTarget {
    return StackTarget(state = makeTreeState(), address = makeFeedAddress())
}
