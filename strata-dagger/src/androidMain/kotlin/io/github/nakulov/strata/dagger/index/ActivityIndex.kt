package io.github.nakulov.strata.dagger.index

import io.github.nakulov.strata.dagger.StrataDaggerGeneratedApi
import io.github.nakulov.strata.dagger.stack.Stack
import kotlin.reflect.KClass

/**
 * Указатель на модуль Dagger одной Activity. По указателям приложение находит Activity подключённых модулей.
 *
 * ### Как работает
 * `strata-dagger-ksp` создаёт указатель рядом с модулем Activity, в одном пакете с указателями экранов.
 *
 * @property module модуль Dagger, который отдаёт фабрику Activity
 * @property activity полное имя класса Activity, каким его знает JVM: сам класс может быть `internal`
 * @property stack стек, экраны которого открывает Activity
 * @property uses полные имена классов, из которых собрана Activity: её ViewModel
 */
@StrataDaggerGeneratedApi
@Target(AnnotationTarget.CLASS)
@Retention(AnnotationRetention.BINARY)
public annotation class ActivityIndex(
    val module: KClass<*>,
    val activity: String,
    val stack: KClass<out Stack>,
    val uses: Array<String>,
)
