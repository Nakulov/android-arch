package io.github.nakulov.strata.navigation.command

/**
 * Что делает [NavigationCommand.Push], если равный маршрут уже есть в стеке. Маршруты сравниваются через `equals`, из
 * нескольких равных берётся ближайший к вершине.
 */
public enum class IfExists {

    /**
     * Открыть ещё один такой же экран со своей ViewModel.
     */
    Add,

    /**
     * Вернуться к открытому экрану, закрыв всё над ним.
     */
    PopTo,

    /**
     * Перенести открытый экран на вершину вместе с его ViewModel. Экраны, которые были над ним, остаются.
     */
    MoveToTop,
}
