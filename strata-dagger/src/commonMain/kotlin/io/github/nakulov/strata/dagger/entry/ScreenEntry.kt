package io.github.nakulov.strata.dagger.entry

/**
 * Помечает объявление экрана: по нему `strata-dagger-ksp` создаёт модуль Dagger, который открывает экран.
 *
 * ### Как работает
 * Ставится на свойство верхнего уровня, значение которого — [screenEntry]. Имя модуля — из имени свойства:
 * `searchEntry` → `SearchEntryModule`. Модуль подключают к компоненту приложения.
 *
 * ### Пример
 * ```
 * @ScreenEntry
 * internal val searchEntry = screenEntry<SearchRoute, SearchView, SearchViewModel>()
 *
 * @Component(modules = [SearchEntryModule::class])
 * interface AppComponent {
 *
 *     fun screens(): Set<ScreenFactory<*>>
 * }
 * ```
 */
@Target(AnnotationTarget.PROPERTY)
@Retention(AnnotationRetention.BINARY)
public annotation class ScreenEntry
