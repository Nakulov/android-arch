package io.github.nakulov.strata.navigation.command

/** Выполнена ли команда навигации. */
public enum class CommandResult {
    /** Команда применена к дереву. */
    Executed,

    /**
     * Дерево не изменилось: в стеке одна запись, цели `PopTo` нет, экран ушёл из стека или над ним открыт другой;
     * причина — в логе держателя (`StrataNavigationLogger`). Выход из приложения на `Pop` корня Router решает сам.
     */
    NotExecuted,
}
