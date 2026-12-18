package io.github.nakulov.strata.navigation.command

/** Стек, в котором [NavigationCommand.OnTop] открывает экран, — относительно записи-источника. */
public sealed interface TargetStack {

    /** Стек источника. */
    public data object Self : TargetStack

    /** Стек, где лежит контейнер стека источника; источник в корневом стеке — ошибка. */
    public data object Parent : TargetStack

    /** Корневой стек: экран на всё окно поверх вкладок. */
    public data object Root : TargetStack
}
