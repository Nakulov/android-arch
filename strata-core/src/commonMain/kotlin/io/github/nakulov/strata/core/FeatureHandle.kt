package io.github.nakulov.strata.core

import io.github.nakulov.strata.core.action.Action
import io.github.nakulov.strata.core.action.Wish
import io.github.nakulov.strata.core.action.requireSingleMarker
import kotlinx.coroutines.flow.StateFlow

/**
 * Доступ к фиче без права управлять ею: можно читать [state] и отправлять Wish через [accept], нельзя запустить,
 * сохранить или прочитать News.
 *
 * ### Когда
 * Фичей владеет один объект, а пользуются ею и другие. Владелец передаёт им [FeatureHandle] вместо [Feature].
 *
 * ### Как работает
 * [Feature] наследует этот класс, поэтому владелец передаёт саму фичу. Наследовать его в обход [Feature] разрешено
 * только тестовым двойникам, см. [StrataTestApi].
 *
 * @param ACTION тип действий фичи
 * @param STATE тип состояния фичи
 */
@SubclassOptInRequired(StrataTestApi::class)
public abstract class FeatureHandle<in ACTION : Action, out STATE> {

    /**
     * Текущее состояние фичи. Меняется после каждого Effect, который прошёл [Reducer].
     */
    public abstract val state: StateFlow<STATE>

    /**
     * Принимает проверенное действие. Реализуют [Feature] и тестовые двойники.
     *
     * @param action действие ровно с одним маркером: [Wish] или [io.github.nakulov.strata.core.action.Internal]
     */
    protected abstract fun receive(action: ACTION)

    internal fun send(action: ACTION) {
        action.requireSingleMarker()
        receive(action)
    }
}

/**
 * Отправляет фиче действие снаружи. Действие ставится в очередь, вызов не ждёт его выполнения.
 *
 * [io.github.nakulov.strata.core.action.Internal] так не отправить: код не скомпилируется.
 *
 * @param W тип действия: одновременно [Wish] и действие этой фичи
 * @param wish действие
 * @throws IllegalArgumentException если действие помечено и [Wish], и [io.github.nakulov.strata.core.action.Internal]
 */
public fun <W : Wish> FeatureHandle<W, *>.accept(wish: W) {
    send(wish)
}
