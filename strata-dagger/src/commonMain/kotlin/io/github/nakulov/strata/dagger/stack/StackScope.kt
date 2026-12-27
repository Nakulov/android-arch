package io.github.nakulov.strata.dagger.stack

import javax.inject.Scope

/**
 * Один объект на стек. Его получают все экраны этого стека.
 *
 * ### Когда
 * Один и тот же объект нужен нескольким экранам стека, например общий сеанс. На View, ViewModel, Router и свой класс
 * экрана не ставится: они принадлежат одному экрану.
 *
 * ### Как работает
 * Объект создаётся, когда его впервые попросят, и живёт до закрытия Activity или окна. Поворот его не пересоздаёт.
 * После убийства процесса он создаётся с нуля. Другое окно получает свой объект.
 *
 * ### Пример
 * ```
 * @StackScope
 * class SearchSession
 * @Inject constructor()
 * ```
 */
@Scope
@Retention(AnnotationRetention.RUNTIME)
public annotation class StackScope
