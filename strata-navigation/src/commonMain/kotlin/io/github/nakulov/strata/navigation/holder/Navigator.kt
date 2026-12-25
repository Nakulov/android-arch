package io.github.nakulov.strata.navigation.holder

import io.github.nakulov.strata.navigation.command.CommandResult
import io.github.nakulov.strata.navigation.command.NavigationCommand

/**
 * Навигация одного экрана: отправляет команды от его имени.
 *
 * ### Когда
 * Экран берёт свой [Navigator] из `LocalNavigator`. Команды от имени приложения отправляет [NavigationHolder].
 *
 * ### Как работает
 * Обычная команда принимается, пока экран на вершине своего стека. Экран фонового стека команды принимает, экран
 * под диалогом — нет. [NavigationCommand.OnSelf] и [NavigationCommand.OnTop] принимаются и от экрана под другими.
 */
public fun interface Navigator {

    /**
     * Выполняет команду в стеке экрана.
     *
     * @param command команда
     * @return выполнена ли команда
     * @throws IllegalStateException если команде не подходит стек: например, `OnParent` в корневом стеке
     * @throws IllegalArgumentException если `NewStack` пуст или стека нет в контейнере
     */
    public fun execute(command: NavigationCommand): CommandResult
}
