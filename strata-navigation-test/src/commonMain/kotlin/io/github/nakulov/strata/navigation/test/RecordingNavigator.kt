package io.github.nakulov.strata.navigation.test

import io.github.nakulov.strata.navigation.command.CommandResult
import io.github.nakulov.strata.navigation.command.NavigationCommand
import io.github.nakulov.strata.navigation.holder.Navigator

/**
 * Тестовый двойник [Navigator] для экрана: записывает команды в [commands] (снимок на момент чтения) и отвечает
 * [resultFunction] — по умолчанию `Executed`. Подставляется через `LocalNavigator provides RecordingNavigator()`.
 */
public class RecordingNavigator(
    private val resultFunction: (NavigationCommand) -> CommandResult = { _ -> CommandResult.Executed },
) : Navigator {

    public val commands: List<NavigationCommand>
        get() = receivedCommands.toList()

    private val receivedCommands = mutableListOf<NavigationCommand>()

    override fun execute(command: NavigationCommand): CommandResult {
        receivedCommands += command
        return resultFunction(command)
    }
}
