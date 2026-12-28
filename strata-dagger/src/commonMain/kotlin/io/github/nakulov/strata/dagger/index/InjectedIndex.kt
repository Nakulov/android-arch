package io.github.nakulov.strata.dagger.index

import io.github.nakulov.strata.dagger.StrataDaggerGeneratedApi

/**
 * Указатель на класс, который Dagger создаёт для экрана: ViewModel или свой класс экрана. По указателям приложение
 * находит классы, которые никто не использует.
 *
 * ### Как работает
 * `strata-dagger-ksp` создаёт указатель для каждого такого класса с `@Inject`. Модуль сам ничего не проверяет:
 * объявление может лежать в другом модуле. Сверяет приложение, с классами из [ModuleIndex.uses].
 *
 * @property name полное имя класса, например `search.SearchViewModel`
 * @property viewModel полное имя ViewModel, если [name] — свой класс экрана; у самой ViewModel пусто
 */
@StrataDaggerGeneratedApi
@Target(AnnotationTarget.CLASS)
@Retention(AnnotationRetention.BINARY)
public annotation class InjectedIndex(
    val name: String,
    val viewModel: String,
)
