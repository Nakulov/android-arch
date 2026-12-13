package io.github.nakulov.strata.screen.viewmodel

/**
 * Почему экран стал виден или скрылся; реагировать ли — решает ViewModel экрана.
 */
public enum class VisibilityReason {
    /** Переход по стеку: экран открыли, закрыли или перекрыли другим. */
    Navigation,

    /** Приложение ушло в фон или вернулось; на десктопе — окно свернули или развернули. */
    AppForeground,

    /** Смена конфигурации на Android — поворот, тема, язык, размер окна; ViewModel та же. */
    ConfigurationChange,
}
