package io.github.nakulov.strata.dagger.scope

import javax.inject.Scope

/**
 * Один объект на открытый экран: его получают все части этого экрана.
 *
 * ### Когда
 * Один и тот же объект нужен двум частям экрана, например двум фичам. На View и Router не ставится: они создаются
 * заново при каждом появлении экрана.
 *
 * ### Как работает
 * Объект живёт столько же, сколько ViewModel: поворот его не пересоздаёт, закрытие экрана отпускает. После убийства
 * процесса он создаётся с нуля. Тот же экран, открытый второй раз, получает свой объект.
 *
 * ### Пример
 * ```
 * @ScreenScope
 * class SearchSession
 * @Inject constructor()
 * ```
 */
@Scope
@Retention(AnnotationRetention.RUNTIME)
public annotation class ScreenScope
