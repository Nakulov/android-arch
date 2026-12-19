package io.github.nakulov.strata.screen.viewmodel

/**
 * Почему экран скрылся или снова стал виден.
 */
public enum class VisibilityReason {

    /**
     * Переход между экранами: экран открыли, закрыли или перекрыли другим. На Android сюда относится и другая Activity
     * приложения поверх этой.
     */
    Navigation,

    /**
     * Приложение ушло в фон или вернулось. На десктопе — окно свернули или развернули.
     */
    AppForeground,

    /**
     * Android пересоздал Activity: поворот, смена темы, языка или размера окна. ViewModel остаётся прежней. На десктопе
     * не бывает.
     */
    ConfigurationChange,
}
