package io.github.nakulov.strata.navigation.command

import io.github.nakulov.strata.navigation.tree.StackEntry

fun makeTrimItemPush(ifExists: IfExists): NavigationCommand.StackCommand {
    return NavigationCommand.Push(route = makePushItemRoute(), ifExists = ifExists)
}

fun makeTrimHomeStack(): List<StackEntry> {
    return listOf(makePushHomeEntry())
}

fun makeTrimHomeSecondItemStack(): List<StackEntry> {
    return listOf(makePushHomeEntry(), makePushSecondItemEntry())
}
