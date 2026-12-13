package io.github.nakulov.strata.navigation.host

import io.github.nakulov.strata.navigation.command.CommandResult

interface HostEvents {

    fun onBack(result: CommandResult)
}
