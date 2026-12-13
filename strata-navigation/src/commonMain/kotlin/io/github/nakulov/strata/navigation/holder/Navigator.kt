package io.github.nakulov.strata.navigation.holder

import io.github.nakulov.strata.navigation.command.CommandResult
import io.github.nakulov.strata.navigation.command.NavigationCommand

/**
 * Навигация экрана: команды применяются к стеку его записи и принимаются, пока запись на вершине своего стека
 * (фоновая вкладка — тоже); под диалогом — [CommandResult.NotExecuted].
 */
public fun interface Navigator {

    public fun execute(command: NavigationCommand): CommandResult
}
