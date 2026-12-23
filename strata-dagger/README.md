# strata-dagger

> **В разработке.** Модуль ещё меняется: подключай его, только чтобы попробовать.

Экран Strata на Dagger 2. Экран объявляется одной строкой, а его View, ViewModel, фичи и Router создаёт Dagger:

```kotlin
@ScreenEntry
internal val searchEntry = screenEntry<SearchRoute, SearchView, SearchViewModel>()
```

По объявлению `strata-dagger-ksp` при сборке создаёт модуль Dagger. Имя модуля — из имени объявления:
`searchEntry` → `SearchEntryModule`.

## Подключение

Нужны плагин KSP и два артефакта. Сам Dagger и его процессор приходят вместе с ними:

```kotlin
plugins {
    id("com.google.devtools.ksp") version "<версия>"
}

dependencies {
    implementation("io.github.nakulov.strata:strata-dagger:<версия>")
    ksp("io.github.nakulov.strata:strata-dagger-ksp:<версия>")
}
```

В KMP-модуле процессор подключается к каждой цели: `kspAndroid`, `kspDesktop`. Модуль с экранами компилируется под JVM 17
или новее: `kotlin { jvmToolchain(17) }`.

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

Модуль каждого экрана вписывается в `@Component`, а набор экранов передаётся в `Screens`:

```kotlin
@Component(modules = [SearchEntryModule::class, FoundItemEntryModule::class])
interface AppComponent {

    fun screens(): Set<ScreenFactory<*>>
}

val screens = Screens(appComponent.screens())
```

- Модуль не вписан — приложение соберётся, а переход на этот экран закончится ошибкой «Экран не зарегистрирован в
  Screens».
- Компонент приложения создаётся один раз: в `Application` или в `main`, не в Activity.

## Сколько живут части экрана

| Часть                                   | Поворот | Экран закрыт | Убийство процесса |
|-----------------------------------------|---------|--------------|-------------------|
| ViewModel, фичи, объекты `@ScreenScope` | те же   | отпускаются  | создаются с нуля  |
| View, Router                            | новые   | отпускаются  | создаются с нуля  |

`@ScreenScope` — один объект на весь экран, например общий для двух фич. На View и Router его не ставь. С Router сборка
упадёт, а с View пройдёт, но View переживёт поворот и останется со старыми данными.
