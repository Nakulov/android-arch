package io.github.nakulov.strata.navigation.test

import io.github.nakulov.strata.navigation.command.CommandResult
import io.github.nakulov.strata.navigation.command.NavigationCommand
import io.github.nakulov.strata.navigation.holder.Navigator

/**
 * Тестовый двойник [Navigator]: записывает команды экрана, но ничего не открывает.
 *
 * ### Когда
 * Тест проверяет, какие команды отправил Router или экран. Экрану его передают через `LocalNavigator`.
 *
 * ### Как работает
 * Стека внутри нет: любая команда записывается в [commands], а ответ на неё задаёт тест.
 *
 * ### Пример
 * ```
 * val navigator = RecordingNavigator()
 * SearchRouter(navigator, logger).onNavigation(SearchNavigation.OpenFilter)
 *
 * navigator.commands shouldBe listOf(NavigationCommand.Push(route = FilterRoute))
 * ```
 *
 * @param resultFunction по команде возвращает ответ; по умолчанию каждая команда выполнена
 */
public class RecordingNavigator(
    private val resultFunction: (NavigationCommand) -> CommandResult = { _ -> CommandResult.Executed },
) : Navigator {

    /**
     * Отправленные команды по порядку. Каждое чтение возвращает новый список, прежний не меняется.
     */
    public val commands: List<NavigationCommand>
        get() = receivedCommands.toList()

    private val receivedCommands = mutableListOf<NavigationCommand>()

    override fun execute(command: NavigationCommand): CommandResult {
        receivedCommands += command
        return resultFunction(command)
    }
}
