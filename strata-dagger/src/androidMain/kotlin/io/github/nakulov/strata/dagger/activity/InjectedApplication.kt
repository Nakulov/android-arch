package io.github.nakulov.strata.dagger.activity

/**
 * Application, у которого [InjectedActivity] берёт свои части. Его реализует класс `Application` приложения.
 *
 * ### Как работает
 * Activity создаёт система, поэтому передать ей граф через конструктор нельзя. Activity находит его сама, через
 * `Application`.
 *
 * ### Пример
 * ```
 * class SearchApplication : Application(), InjectedApplication {
 *
 *     override val activityFactories: ActivityFactories by lazy {
 *         DaggerAppComponent.create()
 *             .getActivityFactories()
 *     }
 * }
 * ```
 */
public interface InjectedApplication {

    /**
     * Фабрики всех Activity приложения. Их отдаёт компонент с `@StrataApp`. Объект один на всё приложение.
     */
    public val activityFactories: ActivityFactories
}
