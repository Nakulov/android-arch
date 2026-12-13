package io.github.nakulov.strata.navigation.command

/** Что делает `Push`, если равный маршрут (`equals`) уже в стеке. */
public enum class IfExists {
    /** Открыть ещё одну запись — по умолчанию. */
    Add,

    /** Снять записи над существующей. */
    PopTo,

    /** Перенести существующую запись наверх вместе с её ViewModel. */
    MoveToTop,
}
