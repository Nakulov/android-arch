package io.github.nakulov.strata.navigation.holder

import io.github.nakulov.strata.navigation.command.CommandResult
import io.github.nakulov.strata.navigation.command.NavigationCommand

/**
 * Навигация экрана: команды применяются к стеку его записи и принимаются, пока запись на вершине своего стека
 * (фоновая вкладка — тоже); под диалогом — [CommandResult.NotExecuted]. [NavigationCommand.OnSelf] принимается и от
 * записи не на вершине: список рядом с деталью меняет деталь.
 */
public fun interface Navigator {

    public fun execute(command: NavigationCommand): CommandResult
}
