package io.github.nakulov.strata.dagger.activity

import dagger.MembersInjector
import io.github.nakulov.strata.dagger.StrataDaggerGeneratedApi

/**
 * Компонент Dagger одной Activity. От него наследует компонент, который создаёт `strata-dagger-ksp`.
 *
 * ### Как работает
 * Компонент живёт вместе с ViewModel Activity. Router и View он сам не хранит, а отдаёт их фабрики: в каждом `onCreate`
 * они новые.
 *
 * @param V View Activity
 * @param VM ViewModel Activity
 * @param ROUTER Router Activity
 * @param ACTIVITY сама Activity
 */
@StrataDaggerGeneratedApi
public interface ActivityComponent<V, VM, ROUTER, ACTIVITY> {

    /**
     * Создаёт ViewModel. Activity вызывает его один раз, поворот его не повторяет.
     *
     * @return новая ViewModel
     */
    public fun createViewModel(): VM

    /**
     * Отдаёт фабрику Router.
     *
     * @return фабрика Router
     */
    public fun getRouterFactory(): ActivityRouterFactory<ROUTER>

    /**
     * Отдаёт фабрику View.
     *
     * @return фабрика View
     */
    public fun getViewFactory(): ActivityViewFactory<V>

    /**
     * Отдаёт объект, который заполняет поля Activity с `@Inject`.
     *
     * @return заполняет поля самой Activity и её базовых классов
     */
    public fun getMembersInjector(): MembersInjector<ACTIVITY>
}
