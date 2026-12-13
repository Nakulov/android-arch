package io.github.nakulov.strata.navigation.test

import io.github.nakulov.strata.navigation.command.NavigationCommand

fun makeRecordedPops(): List<NavigationCommand> {
    return listOf(NavigationCommand.Pop())
}
