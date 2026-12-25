package io.github.nakulov.strata.dagger.entry

/**
 * Помечает объявление экрана. По нему `strata-dagger-ksp` создаёт модуль Dagger, который открывает экран.
 *
 * ### Как работает
 * Ставится на свойство верхнего уровня, значение которого — [createScreenEntry] или [createCustomScreenEntry]. Имя
 * модуля — из имени свойства: `searchEntry` → `SearchEntryModule`. В компонент приложения с `@StrataApp` модуль
 * попадает сам.
 *
 * ### Пример
 * ```
 * @ScreenEntry
 * internal val searchEntry = createScreenEntry<SearchRoute, SearchView, SearchViewModel>()
 * ```
 */
@Target(AnnotationTarget.PROPERTY)
@Retention(AnnotationRetention.BINARY)
public annotation class ScreenEntry
