package io.github.nakulov.strata.dagger.index

import io.github.nakulov.strata.dagger.StrataDaggerGeneratedApi
import kotlin.reflect.KClass

/**
 * Указатель на модуль Dagger одного контракта. По указателям приложение находит контракты подключённых модулей.
 *
 * ### Как работает
 * `strata-dagger-ksp` создаёт указатель рядом с модулем контракта, в одном пакете с указателями экранов. По
 * [contract] приложение при сборке находит контракт, который объявлен дважды.
 *
 * @property module модуль Dagger, который отдаёт контракт
 * @property contract полный тип контракта вместе с параметрами типа, например `filter.api.FilterContract`
 * @property entry полное имя функции с `@ContractEntry`, например `filter.createFilterContract`; его называет текст
 * ошибки
 */
@StrataDaggerGeneratedApi
@Target(AnnotationTarget.CLASS)
@Retention(AnnotationRetention.BINARY)
public annotation class ContractIndex(
    val module: KClass<*>,
    val contract: String,
    val entry: String,
)
