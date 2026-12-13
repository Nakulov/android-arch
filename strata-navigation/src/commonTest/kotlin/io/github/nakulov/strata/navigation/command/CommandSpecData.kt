package io.github.nakulov.strata.navigation.command

import io.github.nakulov.strata.navigation.makeHomeEntry
import io.github.nakulov.strata.navigation.tree.NavigationState
import io.github.nakulov.strata.navigation.tree.StackAddress
import io.github.nakulov.strata.navigation.tree.StackEntry
import io.github.nakulov.strata.navigation.tree.StackTarget

// Общие данные спек редьюсеров: цель — корневой стек, результаты — применено и отказ.
internal fun makeRootTarget(entries: List<StackEntry>): StackTarget {
    return StackTarget(state = NavigationState(root = entries), address = StackAddress.Root)
}

internal fun makeHomeOnlyRootTarget(): StackTarget {
    return makeRootTarget(listOf(makeHomeEntry()))
}

internal fun makeApplied(entries: List<StackEntry>): Reduction {
    return Reduction.Applied(state = NavigationState(root = entries))
}

internal fun makeRejected(warning: String): Reduction {
    return Reduction.Rejected(warning = warning)
}
