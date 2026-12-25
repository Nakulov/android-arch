package io.github.nakulov.strata.navigation.command

/**
 * Стек, в котором [NavigationCommand.OnTop] открывает экран. Отсчитывается от экрана-источника.
 */
public sealed interface TargetStack {

    /**
     * Стек, в котором лежит источник.
     */
    public data object Self : TargetStack

    /**
     * Стек уровнем выше: в нём лежит контейнер источника. Если источник в корневом стеке — ошибка
     * [IllegalStateException] при выполнении команды.
     */
    public data object Parent : TargetStack

    /**
     * Корневой стек: экран откроется на всё окно, поверх контейнеров.
     */
    public data object Root : TargetStack
}
