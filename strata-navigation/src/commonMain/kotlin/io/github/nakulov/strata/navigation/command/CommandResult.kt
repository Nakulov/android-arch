package io.github.nakulov.strata.navigation.command

/**
 * Выполнена ли команда навигации.
 */
public enum class CommandResult {

    /**
     * Команда выполнена.
     */
    Executed,

    /**
     * Команда отклонена, стек не изменился. Причина пишется в лог навигации. Обычные причины: в стеке один экран,
     * экрана для `PopTo` нет, экран-источник уже закрыт или перекрыт другим.
     */
    NotExecuted,
}
