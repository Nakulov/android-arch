package io.github.nakulov.strata.dagger.activity

import io.github.nakulov.strata.dagger.StrataDaggerGeneratedApi

/**
 * Создаёт компонент одной Activity. Фабрику кладёт в граф стека код, созданный `strata-dagger-ksp`.
 */
@StrataDaggerGeneratedApi
public fun interface ActivityComponentFactory {

    /**
     * Создаёт новый компонент.
     *
     * @param params то, что вернула [InjectedActivity.createParams]
     * @return компонент Activity
     */
    public fun create(params: Any): ActivityComponent<*, *, *, *>
}
