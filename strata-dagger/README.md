# strata-dagger

> **В разработке.** Модуль ещё меняется: подключай его, только чтобы попробовать.

Экран Strata на Dagger 2. Экран объявляется одной строкой, а его View, ViewModel, фичи и Router создаёт Dagger:

```kotlin
@ScreenEntry
internal val searchEntry = screenEntry<SearchRoute, SearchView, SearchViewModel>()
```

По объявлению `strata-dagger-ksp` при сборке создаёт модуль Dagger. Имя модуля — из имени объявления:
`searchEntry` → `SearchEntryModule`.

Рабочий пример на Android и desktop — магазин в `sample/dagger`, как его запустить — в
[README репозитория](../README.md#магазин-на-dagger).

## Подключение

Модулю экранов нужен один плагин. Библиотеку, KSP, Dagger и его процессор он подключает сам — ко всем платформам и к
тестам:

```kotlin
plugins {
    id("org.jetbrains.kotlin.multiplatform")
    id("io.github.nakulov.strata.dagger") version "<версия>"
}
```

Модулю приложения — другой:

```kotlin
plugins {
    id("com.android.application")
    id("io.github.nakulov.strata.dagger.app") version "<версия>"
}
```

- Плагины работают в Kotlin Multiplatform, Android и Kotlin JVM. Kotlin и Android-плагин подключает проект, KSP — нет.
- Плагины лежат в том же репозитории, что и модули Strata: добавь его и в `pluginManagement { repositories { … } }`.
- Плагин приложения показывает ему зависимости его зависимостей: Dagger собирает в нём граф целиком. Модули экранов
  поэтому оставляют свои зависимости в `implementation`.
- Модуль с экранами компилируется под JVM 17 или новее: `kotlin { jvmToolchain(17) }`.

Если проект проверяет detekt, исключи папку `build/generated`: созданный код под стиль проекта не подстраивается.

## Экран

Части экрана получают зависимости через `@Inject`:

```kotlin
class SearchViewModel
@Inject constructor(
    queryFeature: QueryFeature,
) : StrataViewModel<SearchViewState, SearchEvent, SearchActions, SearchRouter>(
    features = listOf(queryFeature),
    eventClass = SearchEvent::class,
)
```

`Navigator` и `StrataScreenLogger` может получить только Router. Экрану без навигации свой Router не нужен: укажи во
ViewModel `NoNavigationRouter`.

Объявление — свойство верхнего уровня, `internal` или `public`. Экрану, который открывается по двум маршрутам, нужны два
объявления.

## Данные из маршрута

Сам маршрут частям экрана не виден. Нужное из него достаёт `params`:

```kotlin
@ScreenEntry
internal val foundItemEntry = screenEntry<FoundItemRoute, FoundItemParams, FoundItemView, FoundItemViewModel>(
    params = { route -> FoundItemParams(route.id) },
)
```

`FoundItemParams` получает любая часть экрана через `@Inject`. После убийства процесса `params` вызывается снова, поэтому
результат должен зависеть только от маршрута.

## Компонент приложения

Экраны приложение находит само: при сборке появляется `StrataAppModule` со всеми экранами самого приложения и его модулей,
в том числе подключённых через другой модуль:

```kotlin
@StrataApp
@Component(modules = [StrataAppModule::class])
interface AppComponent {

    fun getMainStack(): StackFactory<MainStack>
}
```

Каждый `create()` даёт новый стек, поэтому его экраны хранят. В Activity:

```kotlin
private val screens: Screens by lazy {
    appComponent.getMainStack()
        .create()
        .screens
}
```

В окне desktop:

```kotlin
val screens = remember {
    appComponent.getMainStack()
        .create()
        .screens
}
```

- Компонент приложения создаётся один раз: в `Application` или в `main`, не в Activity.
- Новый модуль экранов — строка в `dependencies` приложения. Не подключён совсем — приложение соберётся, а переход на его
  экран закончится ошибкой «Экран не зарегистрирован в Screens».
- В одном пакете — один компонент с `@StrataApp`: `StrataAppModule` создаётся в пакете компонента.

Экран, собранный руками, приложение кладёт в граф само:

```kotlin
@Module
object AboutModule {

    @Provides
    @IntoSet
    fun provideAbout(): ScreenFactory<*> {
        return screen<AboutRoute> { _ -> AboutContent() }
    }
}
```

Модуль подключают рядом: `@Component(modules = [StrataAppModule::class, AboutModule::class])`.

## Граф в тесте

`@StrataApp` берёт все экраны, которые видит модуль. Для теста одного экрана хватит обычного компонента с его модулем:

```kotlin
@Component(modules = [SearchEntryModule::class])
interface SearchTestComponent {

    fun screens(): Set<ScreenFactory<*>>
}
```

## Сколько живут части экрана

| Часть                                   | Поворот | Экран закрыт | Убийство процесса |
|-----------------------------------------|---------|--------------|-------------------|
| ViewModel, фичи, объекты `@ScreenScope` | те же   | отпускаются  | создаются с нуля  |
| View, Router                            | новые   | отпускаются  | создаются с нуля  |

`@ScreenScope` — один объект на весь экран, например общий для двух фич. На View и Router его не ставь. С Router сборка
упадёт, а с View пройдёт, но View переживёт поворот и останется со старыми данными.
