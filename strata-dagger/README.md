# strata-dagger

Экран Strata на Dagger 2. Экран объявляется одной строкой, а его View, ViewModel, фичи и Router создаёт Dagger:

```kotlin
import io.github.nakulov.strata.dagger.entry.ScreenEntry
import io.github.nakulov.strata.dagger.entry.createScreenEntry

@ScreenEntry
internal val searchEntry = createScreenEntry<SearchRoute, SearchView, SearchViewModel>()
```

По объявлению `strata-dagger-ksp` при сборке создаёт модуль Dagger. Имя модуля — из имени объявления:
`searchEntry` → `SearchEntryModule`.

Рабочий пример на Android и desktop — магазин в `sample/dagger`, как его запустить — в
[README репозитория](../README.md#магазин-на-dagger).

## Подключение

Модулю экранов нужен один плагин Strata. Библиотеку, KSP, Dagger и его процессор он подключает сам — ко всем платформам
и к тестам. `build.gradle.kts` модуля целиком:

```kotlin
plugins {
    id(/* id = */ "org.jetbrains.kotlin.multiplatform") version "<версия Kotlin>"
    id(/* id = */ "org.jetbrains.kotlin.plugin.compose") version "<версия Kotlin>"
    id(/* id = */ "org.jetbrains.kotlin.plugin.serialization") version "<версия Kotlin>"
    id(/* id = */ "com.android.kotlin.multiplatform.library") version "<версия Android-плагина>"
    id(/* id = */ "io.github.nakulov.strata.dagger") version "<версия Strata>"
}

kotlin {
    jvmToolchain(jdkVersion = 17)
    jvm(name = "desktop")
    android {
        namespace = "com.example.search"
        compileSdk {
            version = release(version = 37) { minorApiLevel = 1 }
        }
        minSdk = 24
    }
    sourceSets {
        commonMain.dependencies {
            implementation(dependencyNotation = "org.jetbrains.compose.foundation:foundation:<версия Compose>")
        }
    }
}
```

Модулю приложения — другой:

```kotlin
plugins {
    id(/* id = */ "com.android.application") version "<версия Android-плагина>"
    id(/* id = */ "org.jetbrains.kotlin.plugin.compose") version "<версия Kotlin>"
    id(/* id = */ "io.github.nakulov.strata.dagger.app") version "<версия Strata>"
}

android {
    namespace = "com.example.app"
    compileSdk {
        version = release(version = 37) { minorApiLevel = 1 }
    }
    defaultConfig {
        applicationId = "com.example.app"
        minSdk = 24
    }
}

kotlin {
    jvmToolchain(jdkVersion = 17)
}

dependencies {
    implementation(project(path = ":search"))
}
```

- `compileSdk` — не ниже 37.1, `minSdk` — не ниже 24: этого требует Compose 1.13.0, на котором собрана Strata.
  Платформу 37.1 Android-плагин скачает сам.
- Strata собрана на Kotlin 2.5.0 и Android-плагине 9.5.3.
- `org.jetbrains.kotlin.plugin.compose` нужен для View, `org.jetbrains.kotlin.plugin.serialization` — для маршрутов
  и `Saver`. Приложению нужен первый, если View его Activity лежит в нём.
- Библиотеку UI, например `org.jetbrains.compose.foundation:foundation`, модуль подключает сам.
- Плагины работают в Kotlin Multiplatform, Android и Kotlin JVM. Kotlin и Android-плагин подключает проект, KSP — нет.
- Плагины лежат в том же репозитории, что и модули Strata: добавь его и в `pluginManagement { repositories { … } }`.
- Плагин приложения показывает ему зависимости его зависимостей: Dagger собирает в нём граф целиком. Модули экранов
  поэтому оставляют свои зависимости в `implementation`.
- Модуль с экранами компилируется под JVM 17 или новее: `kotlin { jvmToolchain(jdkVersion = 17) }`.

Если проект проверяет detekt, исключи папку `build/generated`: созданный код под стиль проекта не подстраивается.

## Первый экран целиком

Экран поиска с переключателем «Только в наличии». Фича сохраняет его через `Saver`, поэтому он переживает и убийство
процесса. Классы показаны одним блоком, в проекте у каждого свой файл. Импортов своих классов в примерах нет: они
зависят от твоих пакетов. Фича:

```kotlin
import io.github.nakulov.strata.core.Feature
import io.github.nakulov.strata.core.Reducer
import io.github.nakulov.strata.core.action.Action
import io.github.nakulov.strata.core.action.Wish
import io.github.nakulov.strata.core.actor.Actor
import io.github.nakulov.strata.core.actor.PassThroughHandler
import io.github.nakulov.strata.core.saving.Saver
import io.github.nakulov.strata.screen.news.NoNavigation
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.serializer
import javax.inject.Inject

data class SearchState(
    val isInStockOnly: Boolean = false,
)

sealed interface SearchAction : Action {

    data object ToggleInStock : SearchAction, Wish
}

class SearchActor
@Inject constructor() : Actor<SearchAction, SearchState, SearchAction>() {

    init {
        handle<SearchAction.ToggleInStock>(PassThroughHandler())
    }
}

class SearchReducer
@Inject constructor() : Reducer<SearchState, SearchAction> {

    override fun reduce(state: SearchState, effect: SearchAction): SearchState {
        return when (effect) {
            is SearchAction.ToggleInStock -> state.copy(isInStockOnly = !state.isInStockOnly)
        }
    }
}

@Serializable
data class SearchSaved(
    @SerialName("is_in_stock_only")
    val isInStockOnly: Boolean,
)

class SearchSaver
@Inject constructor() : Saver<SearchState, SearchSaved>(serializer<SearchSaved>()) {

    override fun save(state: SearchState): SearchSaved {
        return SearchSaved(isInStockOnly = state.isInStockOnly)
    }

    override fun restore(initial: SearchState, saved: SearchSaved): SearchState {
        return initial.copy(isInStockOnly = saved.isInStockOnly)
    }
}

class SearchFeature
@Inject constructor(
    actor: SearchActor,
    reducer: SearchReducer,
    saver: SearchSaver,
) : Feature<SearchAction, SearchState, SearchAction, NoNavigation>(
    initialState = SearchState(),
    actor = actor,
    reducer = reducer,
    saver = saver,
)
```

Маршрут, ViewModel, View и объявление:

```kotlin
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import io.github.nakulov.strata.core.accept
import io.github.nakulov.strata.dagger.entry.ScreenEntry
import io.github.nakulov.strata.dagger.entry.createScreenEntry
import io.github.nakulov.strata.navigation.Route
import io.github.nakulov.strata.screen.news.NoEvents
import io.github.nakulov.strata.screen.news.NoNavigationRouter
import io.github.nakulov.strata.screen.view.StrataView
import io.github.nakulov.strata.screen.view.ViewActions
import io.github.nakulov.strata.screen.view.ViewState
import io.github.nakulov.strata.screen.viewmodel.StrataViewModel
import io.github.nakulov.strata.screen.viewmodel.viewStateOf
import kotlinx.coroutines.flow.StateFlow
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import javax.inject.Inject

@Serializable
@SerialName("search")
data object SearchRoute : Route

data class SearchViewState(
    val isInStockOnly: Boolean,
) : ViewState

interface SearchActions : ViewActions {

    fun toggleInStock()
}

class SearchViewModel
@Inject constructor(
    private val search: SearchFeature,
) : StrataViewModel<SearchViewState, NoEvents, SearchActions, NoNavigationRouter>(
    features = listOf(search),
    eventClass = NoEvents::class,
),
    SearchActions {

    override val viewState: StateFlow<SearchViewState> = viewStateOf(search) { state ->
        SearchViewState(isInStockOnly = state.isInStockOnly)
    }

    override val actions: SearchActions
        get() = this

    override fun toggleInStock() {
        search.accept(SearchAction.ToggleInStock)
    }
}

class SearchView
@Inject constructor() : StrataView<SearchViewState, NoEvents, SearchActions>() {

    @Composable
    override fun Content(state: SearchViewState, actions: SearchActions) {
        val answer = if (state.isInStockOnly) "да" else "нет"
        BasicText(
            text = "Только в наличии: $answer",
            modifier = Modifier.safeDrawingPadding()
                .clickable { actions.toggleInStock() },
        )
    }
}

@ScreenEntry
internal val searchEntry = createScreenEntry<SearchRoute, SearchView, SearchViewModel>()
```

- `accept` и `viewStateOf` — функции-расширения: без импорта компилятор их не найдёт.
- Фиче без News тип News всё равно нужен — `NoNavigation`.
- Что умеет каждая часть — в [strata-core](../strata-core/README.md) и [strata-screen](../strata-screen/README.md).

Дальше экрану нужны [компонент приложения](#компонент-приложения) и [Activity](#activity). Этому экрану хватит
`LaunchActivity` из конца раздела об Activity.

## Экран

Части экрана получают зависимости через `@Inject`:

```kotlin
import io.github.nakulov.strata.screen.viewmodel.StrataViewModel
import javax.inject.Inject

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

Сам маршрут частям экрана не виден. Нужное из него достаёт `paramsFunction`:

```kotlin
import io.github.nakulov.strata.dagger.entry.ScreenEntry
import io.github.nakulov.strata.dagger.entry.createScreenEntry

@ScreenEntry
internal val foundItemEntry = createScreenEntry<FoundItemRoute, FoundItemParams, FoundItemView, FoundItemViewModel>(
    paramsFunction = { route -> FoundItemParams(route.id) },
)
```

`FoundItemParams` получает любая часть экрана через `@Inject`. После убийства процесса `paramsFunction` вызывается снова,
поэтому результат должен зависеть только от маршрута.

## Свой класс экрана

Нужен, когда у экрана есть свой код или общий с другими экранами базовый класс. Экрану без своего кода хватает
`createScreenEntry`.

```kotlin
import io.github.nakulov.strata.dagger.entry.ScreenEntry
import io.github.nakulov.strata.dagger.entry.createCustomScreenEntry
import io.github.nakulov.strata.dagger.screen.InjectedScreen
import io.github.nakulov.strata.dagger.screen.ScreenParts
import javax.inject.Inject

class SearchScreen
@Inject constructor(
    parts: ScreenParts<SearchView, SearchViewModel, SearchRouter>,
    analytics: Analytics,
) : InjectedScreen<SearchViewState, SearchEvent, SearchActions, SearchRouter, SearchViewModel>(
    viewModelClass = SearchViewModel::class,
    parts,
) {

    init {
        analytics.onScreenShown(name = "search")
    }
}

@ScreenEntry
internal val searchEntry = createCustomScreenEntry<SearchRoute, SearchScreen>()
```

- Данные из маршрута — вторым типом и `paramsFunction`, как у `createScreenEntry`.
- Объект класса создаётся заново при повороте и при возврате на экран. Состояние в его полях не храни: ему место во
  ViewModel. Код в `init` может сработать несколько раз.
- Базовых классов может быть несколько. `@Inject` нужен только последнему, базовые — `abstract`.

## Контейнер

Контейнер — экран, внутри которого открываются другие экраны: вкладки с общей панелью, список разделов, мастер. Внутри
один или несколько стеков, и с какого экрана начинается каждый, говорит класс стеков:

```kotlin
import io.github.nakulov.strata.dagger.container.ContainerStacks
import io.github.nakulov.strata.dagger.entry.ScreenEntry
import io.github.nakulov.strata.dagger.entry.createContainerEntry
import io.github.nakulov.strata.navigation.Route
import io.github.nakulov.strata.navigation.contract.createRoute
import javax.inject.Inject

class HomeStacks
@Inject constructor(
    private val search: SearchContract,
    private val favorites: FavoritesContract,
) : ContainerStacks<HomeRoute> {

    override fun createStartRoutes(route: HomeRoute): List<Route> {
        return listOf(search.createRoute(), favorites.createRoute())
    }
}

@ScreenEntry
internal val homeEntry = createContainerEntry<HomeRoute, HomeStacks, HomeView, HomeViewModel>()
```

`HomeView` наследует `StrataContainerView`: рисует панель, а экран активного стека показывает там, где вызван
`scope.Content()`. Экраны внутри контейнера объявляются как обычно, в своих модулях. Их маршруты контейнер узнаёт из
[контрактов](#контракты).

- `HomeStacks` создаётся раньше контейнера. Он видит граф приложения и [общие объекты](#общие-объекты-стека) своего
  стека, но не данные из `paramsFunction` и не модули из `@ScreenEntry`. Маршрут контейнера приходит параметром.
- Состояние в `HomeStacks` не храни: у навигации и у фичи, которая получила его через `@Inject`, объекты разные.
- Данные из маршрута — третьим типом, после стеков, и `paramsFunction`.
- Куда ведёт «назад» с первого экрана не первого стека, настраивается в объявлении — через `stackBack`.
- После убийства процесса стеки восстанавливаются сами, `HomeStacks` не спрашивают. Поэтому после обновления приложения
  восстановленный контейнер показывает прежний состав стеков, пока его не закроют.

Контейнеру со своим кодом нужен свой класс — наследник `InjectedContainerScreen`. Объявляет его
`createCustomContainerEntry`, а всё остальное — как у [своего класса экрана](#свой-класс-экрана):

```kotlin
import io.github.nakulov.strata.dagger.entry.ScreenEntry
import io.github.nakulov.strata.dagger.entry.createCustomContainerEntry

@ScreenEntry
internal val homeEntry = createCustomContainerEntry<HomeRoute, HomeStacks, HomeScreen>()
```

## Экран с данными контейнера

Шаги мастера работают с одной фичей, и живёт она в контейнере. Экран берёт её у ViewModel контейнера:

```kotlin
import io.github.nakulov.strata.core.FeatureHandle
import io.github.nakulov.strata.dagger.entry.ScreenEntry
import io.github.nakulov.strata.dagger.entry.createNestedScreenEntry

class CategoryParams(
    val handle: FeatureHandle<FilterAction, FilterState>,
)

@ScreenEntry
internal val categoryEntry =
    createNestedScreenEntry<CategoryRoute, FilterViewModel, CategoryParams, CategoryView, CategoryViewModel>(
        paramsFunction = { _, filter -> CategoryParams(filter.handle) },
    )
```

`FilterViewModel` — ViewModel контейнера. `CategoryParams` экран получает через `@Inject`, как обычные
[данные из маршрута](#данные-из-маршрута). Экрану со своим классом — `createCustomNestedScreenEntry`.

- Контейнер — ближайший, в котором открыт экран. Открыть экран в другом контейнере — ошибка при показе: «FilterViewModel
  не найдена в ближайшем контейнере».
- Экрану, которому от контейнера ничего не нужно, хватает `createScreenEntry`: внутри контейнера он работает так же, как
  вне его.

## Модули экрана

Зависимость, которую Dagger не создаст сам, отдаёт модуль. Если она нужна одному экрану, назови модуль в объявлении:

```kotlin
import io.github.nakulov.strata.dagger.entry.ScreenEntry
import io.github.nakulov.strata.dagger.entry.createScreenEntry

@ScreenEntry(modules = [SearchFormatModule::class])
internal val searchEntry = createScreenEntry<SearchRoute, SearchView, SearchViewModel>()
```

Что где подключать:

| Зависимость                                       | Где                                                     |
|---------------------------------------------------|---------------------------------------------------------|
| База, HTTP-клиент, всё общее для экранов          | `modules` компонента приложения                         |
| Нужна экранам одного стека                        | `@StackModules` на этом стеке                           |
| Нужна одному экрану                               | `modules` в `@ScreenEntry`                              |
| Данные из маршрута                                | `paramsFunction` объявления                             |
| Два разных объекта одного типа, например клиента  | свой `@Qualifier` у каждого                             |

- Модуль, названный у двух экранов, даёт каждому свои объекты. Один объект на оба экрана — в компоненте приложения или
  [в стеке](#общие-объекты-стека).
- Один объект на экран — `@ScreenScope` у функции модуля.
- Подменить такой модуль в тесте нельзя: он часть экрана. Зависимость, которую тест подменяет, подключай в компоненте.

## Контракты

Экран открывают из другого модуля через `ScreenContract`. Функция с `@ContractEntry` кладёт контракт в граф приложения
сама:

```kotlin
import io.github.nakulov.strata.dagger.contract.ContractEntry

@ContractEntry
internal fun createSearchContract(): SearchContract {
    return SearchContract { _ -> SearchRoute }
}
```

Модуль, который открывает экран, получает `SearchContract` через `@Inject` и о модуле экрана не знает.

Поэтому интерфейс контракта лежит в отдельном api-модуле. Плагин Strata ему не нужен, только навигация:

```kotlin
plugins {
    id(/* id = */ "org.jetbrains.kotlin.multiplatform") version "<версия Kotlin>"
    id(/* id = */ "com.android.kotlin.multiplatform.library") version "<версия Android-плагина>"
}

kotlin {
    jvmToolchain(jdkVersion = 17)
    jvm(name = "desktop")
    android {
        namespace = "com.example.search.api"
        compileSdk {
            version = release(version = 37) { minorApiLevel = 1 }
        }
        minSdk = 24
    }
    sourceSets {
        commonMain.dependencies {
            api(dependencyNotation = "io.github.nakulov.strata:strata-navigation:<версия Strata>")
        }
    }
}
```

```kotlin
import io.github.nakulov.strata.navigation.contract.ScreenContract

fun interface SearchContract : ScreenContract<Unit>
```

Модуль экрана и модуль, который его открывает, подключают api-модуль:
`commonMain.dependencies { implementation(project(path = ":search-api")) }`.

Например, каталог открывает поиск. Действие доходит до `preProcessor` фичи, он отправляет News, а Router по ней
открывает маршрут из контракта:

```kotlin
import io.github.nakulov.strata.core.Feature
import io.github.nakulov.strata.core.action.Action
import io.github.nakulov.strata.core.action.Wish
import io.github.nakulov.strata.core.actor.Actor
import io.github.nakulov.strata.core.actor.PassThroughHandler
import io.github.nakulov.strata.core.processor.createReactions
import io.github.nakulov.strata.navigation.command.NavigationCommand
import io.github.nakulov.strata.navigation.contract.createRoute
import io.github.nakulov.strata.navigation.holder.Navigator
import io.github.nakulov.strata.screen.log.StrataScreenLogger
import io.github.nakulov.strata.screen.news.NavigationNews
import io.github.nakulov.strata.screen.news.Router
import io.github.nakulov.strata.screen.view.ViewActions
import javax.inject.Inject

data object CatalogState

sealed interface CatalogAction : Action {

    data object OpenSearch : CatalogAction, Wish
}

sealed interface CatalogNavigation : NavigationNews {

    data object OpenSearch : CatalogNavigation
}

class CatalogActor
@Inject constructor() : Actor<CatalogAction, CatalogState, CatalogAction>() {

    init {
        handle<CatalogAction.OpenSearch>(PassThroughHandler())
    }
}

class CatalogFeature
@Inject constructor(
    actor: CatalogActor,
) : Feature<CatalogAction, CatalogState, CatalogAction, CatalogNavigation>(
    initialState = CatalogState,
    actor = actor,
    reducer = { state, _ -> state },
    preProcessor = createReactions {
        on<CatalogAction.OpenSearch> { _, _ -> out(CatalogNavigation.OpenSearch) }
    },
)

interface CatalogActions : ViewActions {

    fun openSearch()
}

class CatalogRouter
@Inject constructor(
    private val navigator: Navigator,
    private val search: SearchContract,
    logger: StrataScreenLogger,
) : Router<CatalogNavigation, CatalogActions>(navigationClass = CatalogNavigation::class, logger) {

    override fun onNavigation(news: CatalogNavigation) {
        when (news) {
            is CatalogNavigation.OpenSearch -> {
                navigator.execute(NavigationCommand.Push(route = search.createRoute()))
            }
        }
    }
}
```

Остальное — как у [первого экрана](#первый-экран-целиком), только вместо `NoNavigationRouter` стоит `CatalogRouter`:

```kotlin
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import io.github.nakulov.strata.core.accept
import io.github.nakulov.strata.dagger.entry.ScreenEntry
import io.github.nakulov.strata.dagger.entry.createScreenEntry
import io.github.nakulov.strata.navigation.Route
import io.github.nakulov.strata.screen.news.NoEvents
import io.github.nakulov.strata.screen.view.StrataView
import io.github.nakulov.strata.screen.view.ViewState
import io.github.nakulov.strata.screen.viewmodel.StrataViewModel
import io.github.nakulov.strata.screen.viewmodel.viewStateOf
import kotlinx.coroutines.flow.StateFlow
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import javax.inject.Inject

@Serializable
@SerialName("catalog")
data object CatalogRoute : Route

data object CatalogViewState : ViewState

class CatalogViewModel
@Inject constructor(
    private val catalog: CatalogFeature,
) : StrataViewModel<CatalogViewState, NoEvents, CatalogActions, CatalogRouter>(
    features = listOf(catalog),
    eventClass = NoEvents::class,
),
    CatalogActions {

    override val viewState: StateFlow<CatalogViewState> = viewStateOf(catalog) { _ -> CatalogViewState }

    override val actions: CatalogActions
        get() = this

    override fun openSearch() {
        catalog.accept(CatalogAction.OpenSearch)
    }
}

class CatalogView
@Inject constructor() : StrataView<CatalogViewState, NoEvents, CatalogActions>() {

    @Composable
    override fun Content(state: CatalogViewState, actions: CatalogActions) {
        BasicText(
            text = "Открыть поиск",
            modifier = Modifier.safeDrawingPadding()
                .clickable { actions.openSearch() },
        )
    }
}

@ScreenEntry
internal val catalogEntry = createScreenEntry<CatalogRoute, CatalogView, CatalogViewModel>()
```

Приложение подключает оба модуля экранов: `implementation(project(path = ":catalog"))` и
`implementation(project(path = ":search"))`.

- Контракт без объявленного экрана соберётся, а переход закончится ошибкой «Экран SearchRoute не объявлен ни в одном
  стеке».
- Контракту нужна зависимость из графа — вместо `@ContractEntry` напиши обычный модуль с `@Provides` и подключи его к
  компоненту приложения.
- Маршрут контракта без параметра — `search.createRoute()`. Это функция-расширение из
  `io.github.nakulov.strata.navigation.contract`: без импорта компилятор пишет «No value passed for parameter 'input'».

## Компонент приложения

Экраны приложение находит само: при сборке появляется `StrataAppModule` со всеми экранами самого приложения и его модулей,
в том числе подключённых через другой модуль:

```kotlin
import dagger.Component
import io.github.nakulov.strata.dagger.activity.ActivityFactories
import io.github.nakulov.strata.dagger.app.StrataApp

@StrataApp
@Component(modules = [StrataAppModule::class])
interface AppComponent {

    fun getActivityFactories(): ActivityFactories
}
```

`StrataAppModule` создаётся в пакете компонента, импорт ему не нужен. Методы компонента зависят от того, чем приложение
открывает экраны. Нужны несколько — добавь их в тот же компонент:

| Чем открываются экраны                                   | Метод компонента                                  |
|----------------------------------------------------------|---------------------------------------------------|
| [Activity на Dagger](#activity)                          | `fun getActivityFactories(): ActivityFactories`   |
| Окно desktop, Compose или Activity без `InjectedActivity` | `fun getMainStack(): StackFactory<MainStack>`     |
| [Другой стек](#несколько-стеков), например `FilterStack` | `fun getFilterStack(): StackFactory<FilterStack>` |

`StackFactory` и `MainStack` лежат в `io.github.nakulov.strata.dagger.stack`.

Стек хранит его владелец — Activity или окно: повторный вызов отдаёт тот же стек, поворот его не меняет.
[Activity на Dagger](#activity) находит свой стек сама. В Compose, например в окне desktop:

```kotlin
import io.github.nakulov.strata.dagger.stack.rememberStack
import io.github.nakulov.strata.navigation.host.StrataNavHost
import io.github.nakulov.strata.navigation.host.rememberNavigationHolder

val stack = rememberStack(appComponent.getMainStack())
StrataNavHost(rememberNavigationHolder(stack.screens, SearchRoute))
```

- Компонент приложения создаётся один раз: в `Application` или в `main`, не в Activity.
- Новый модуль экранов — строка в `dependencies` приложения. Не подключён совсем — приложение соберётся, а переход на его
  экран закончится ошибкой «Экран не объявлен ни в одном стеке».
- В одном пакете — один компонент с `@StrataApp`: `StrataAppModule` создаётся в пакете компонента.
- Activity без `InjectedActivity` берёт экраны через `getMainStack().getOrCreate(owner = this).screens` — в главном
  потоке и не раньше `onCreate`.

## Activity

ViewModel, Router и View самой Activity тоже создаёт Dagger. `Search…` в примерах ниже — части самой Activity, а не
[первого экрана](#первый-экран-целиком): у неё свой `SearchRouter`, а `SearchView` получает `StackSlot` и рисует в нём
стек. Нужно только показать стек — возьми `LaunchActivity` из конца раздела.

```kotlin
import io.github.nakulov.strata.dagger.activity.ActivityEntry
import io.github.nakulov.strata.dagger.activity.InjectedActivity
import io.github.nakulov.strata.navigation.Route
import io.github.nakulov.strata.screen.news.NoEvents

@ActivityEntry
class SearchActivity :
    InjectedActivity<SearchViewState, NoEvents, SearchActions, SearchRouter, SearchView, SearchViewModel>(
        SearchViewModel::class,
    ) {

    override val startRoute: Route = SearchRoute
}
```

Граф Activity получает из `Application`. [Компонент приложения](#компонент-приложения) отдаёт `ActivityFactories`,
а `Application` реализует `InjectedApplication`:

```kotlin
import android.app.Application
import io.github.nakulov.strata.dagger.activity.ActivityFactories
import io.github.nakulov.strata.dagger.activity.InjectedApplication

class SearchApplication :
    Application(),
    InjectedApplication {

    override val activityFactories: ActivityFactories by lazy {
        DaggerAppComponent.create()
            .getActivityFactories()
    }
}
```

`Application` и Activity, с которой начинается приложение, указывают в `AndroidManifest.xml`:

```xml
<manifest xmlns:android="http://schemas.android.com/apk/res/android">
    <application android:name=".SearchApplication">
        <activity
            android:name=".LaunchActivity"
            android:exported="true">
            <intent-filter>
                <action android:name="android.intent.action.MAIN" />
                <category android:name="android.intent.category.LAUNCHER" />
            </intent-filter>
        </activity>
    </application>
</manifest>
```

- Activity может лежать в любом модуле, а её ViewModel — в другом. Модуль подключается к приложению как модуль экранов.
- Экраны Activity — из стека, названного в `@ActivityEntry(stack = FilterStack::class)`, по умолчанию из `MainStack`.
- Навигацию и `ActivityCloser` получает через `@Inject` только Router, `StackSlot` — только View.
- Модуль Dagger, нужный одной Activity, называют в `@ActivityEntry(modules = […])`.
- Свои базовые классы — `abstract`. `@ActivityEntry` ставят только на последнего наследника.

Данные из `Intent` достаёт `createParams`. Их получает через `@Inject` любая часть Activity:

```kotlin
import android.content.Intent

override fun createParams(intent: Intent): SearchParams {
    return SearchParams(
        query = intent.dataString
            .orEmpty(),
    )
}
```

- Первый маршрут зависит от `Intent` — пиши `startRoute` через `by lazy` или `get()`: в обычном `val` `intent` ещё пуст.
- `onNewIntent` не вызывает `createParams` снова. Новое из `Intent` передай через `actions`.
- Саму Activity в данные не клади: после поворота она осталась бы в памяти.

Саму Activity создаёт Android, поэтому свои объекты из графа она получает не через конструктор, а полями. Например,
контракт, если первый экран лежит в другом модуле:

```kotlin
import io.github.nakulov.strata.dagger.activity.ActivityEntry
import io.github.nakulov.strata.dagger.activity.InjectedActivity
import io.github.nakulov.strata.navigation.Route
import io.github.nakulov.strata.navigation.contract.createRoute
import io.github.nakulov.strata.screen.news.NoEvents
import javax.inject.Inject

@ActivityEntry
class SearchActivity :
    InjectedActivity<SearchViewState, NoEvents, SearchActions, SearchRouter, SearchView, SearchViewModel>(
        SearchViewModel::class,
    ) {

    override val startRoute: Route
        get() = search.createRoute()

    @Inject
    lateinit var search: SearchContract
}
```

- Поля, в том числе базовых классов, заполняются в каждом `onCreate` до `startRoute`. В `onNewIntent` они уже готовы.
- Маршрут берётся из поля — пиши `startRoute` через `get()` или `by lazy`: обычный `val` вычисляется раньше.
- В `createParams` поля ещё пустые: графу сначала нужны эти данные.
- После поворота поля получает новая Activity. Объект без scope создаётся заново, а с `@ScreenScope`, `@StackScope` или
  `@Singleton` остаётся прежним. Саму Activity такому объекту не отдавай: после поворота старая осталась бы в памяти.

Activity, у которой нет своего состояния, только показывает стек. View, ViewModel и фича ей всё равно нужны, фича —
пустая:

```kotlin
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import io.github.nakulov.strata.core.Feature
import io.github.nakulov.strata.core.action.Action
import io.github.nakulov.strata.core.actor.Actor
import io.github.nakulov.strata.dagger.activity.ActivityEntry
import io.github.nakulov.strata.dagger.activity.InjectedActivity
import io.github.nakulov.strata.navigation.Route
import io.github.nakulov.strata.screen.news.NoEvents
import io.github.nakulov.strata.screen.news.NoNavigation
import io.github.nakulov.strata.screen.news.NoNavigationRouter
import io.github.nakulov.strata.screen.view.NoActions
import io.github.nakulov.strata.screen.view.StackSlot
import io.github.nakulov.strata.screen.view.StrataView
import io.github.nakulov.strata.screen.view.ViewState
import io.github.nakulov.strata.screen.viewmodel.StrataViewModel
import io.github.nakulov.strata.screen.viewmodel.viewStateOf
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject

data object LaunchState

sealed interface LaunchAction : Action

class LaunchActor
@Inject constructor() : Actor<LaunchAction, LaunchState, LaunchAction>()

class LaunchFeature
@Inject constructor(
    actor: LaunchActor,
) : Feature<LaunchAction, LaunchState, LaunchAction, NoNavigation>(
    initialState = LaunchState,
    actor = actor,
    reducer = { state, _ -> state },
)

data object LaunchViewState : ViewState

class LaunchViewModel
@Inject constructor(
    launch: LaunchFeature,
) : StrataViewModel<LaunchViewState, NoEvents, NoActions, NoNavigationRouter>(
    features = listOf(launch),
    eventClass = NoEvents::class,
) {

    override val viewState: StateFlow<LaunchViewState> = viewStateOf(launch) { _ -> LaunchViewState }

    override val actions: NoActions = NoActions
}

class LaunchView
@Inject constructor(
    private val stack: StackSlot,
) : StrataView<LaunchViewState, NoEvents, NoActions>() {

    @Composable
    override fun Content(state: LaunchViewState, actions: NoActions) {
        stack.Content(Modifier)
    }
}

@ActivityEntry
class LaunchActivity :
    InjectedActivity<LaunchViewState, NoEvents, NoActions, NoNavigationRouter, LaunchView, LaunchViewModel>(
        LaunchViewModel::class,
    ) {

    override val startRoute: Route = SearchRoute
}
```

## Маршрут в другую Activity

Маршрут может открывать не экран, а Activity — свою или чужую:

```kotlin
import android.content.Intent
import io.github.nakulov.strata.dagger.entry.ScreenEntry
import io.github.nakulov.strata.dagger.entry.createActivityRouteEntry

@ScreenEntry
internal val settingsEntry = createActivityRouteEntry<SettingsRoute>(
    intentFunction = { context, _ -> Intent(context, SettingsActivity::class.java) },
)
```

Когда Activity закроют, стек вернётся на прежний экран. Результата здесь нет, и `onResult` не вызывается. Activity
с результатом объявляют через `ActivityResultContract`, его создаёт Dagger:

```kotlin
import androidx.activity.result.contract.ActivityResultContract
import io.github.nakulov.strata.dagger.entry.ScreenEntry
import io.github.nakulov.strata.dagger.entry.createActivityRouteEntry
import javax.inject.Inject

class ScanContract
@Inject constructor() : ActivityResultContract<ScanRoute, ScanResult>()

@ScreenEntry
internal val scanEntry = createActivityRouteEntry<ScanRoute, ScanResult, ScanContract>()
```

Объявление лежит в `androidMain`.

## Несколько стеков

Стек — набор экранов, которые открываются в одном окне или Activity. Экраны без указания стека лежат в основном,
`MainStack`. Другому окну со своими экранами нужен свой стек:

```kotlin
import io.github.nakulov.strata.dagger.entry.ScreenEntry
import io.github.nakulov.strata.dagger.entry.createScreenEntry
import io.github.nakulov.strata.dagger.stack.Stack

interface FilterStack : Stack

@ScreenEntry(stack = FilterStack::class)
internal val filterEntry = createScreenEntry<FilterRoute, FilterView, FilterViewModel>()
```

Приложение просит его у компонента рядом с основным и открывает так же:

```kotlin
import io.github.nakulov.strata.dagger.stack.StackFactory

fun getFilterStack(): StackFactory<FilterStack>
```

- У каждого окна свой экземпляр стека: два окна с `MainStack` ходят по экранам независимо.
- Экран, который нужен в двух стеках, объявляют дважды: маршрут один, а `stack` разный. Дважды в одном стеке — ошибка
  сборки.
- Перейти на экран другого стека нельзя: при запуске будет ошибка «Экран FilterRoute объявлен в FilterStack, а открыт в
  MainStack».
- Контейнер и экраны с его данными — в одном стеке. Иначе сборка упадёт.
- Первый маршрут стека пишет приложение, когда создаёт навигацию.

## Общие объекты стека

Объект, один на все экраны стека, помечают `@StackScope`. Например, сеанс поиска с сервером:

```kotlin
import io.github.nakulov.strata.dagger.stack.StackLifecycle
import io.github.nakulov.strata.dagger.stack.StackScope
import javax.inject.Inject

@StackScope
class SearchSession
@Inject constructor(
    private val client: SearchClient,
    lifecycle: StackLifecycle,
) {

    init {
        lifecycle.onClose { client.disconnect() }
    }
}
```

Любой экран стека получает его через `@Inject`. Объект создаётся, когда его впервые попросят, и у каждого окна он свой.

`onClose` вызывается один раз, когда закрыты Activity или окно, и уже после экранов: их фичи не обратятся к закрытому
объекту. Поворот его не вызывает, убийство процесса — тоже. Стек уже закрыт — действие выполнится сразу.

Зависимость, которую Dagger не создаст сам, отдаёт модуль стека:

```kotlin
import io.github.nakulov.strata.dagger.stack.Stack
import io.github.nakulov.strata.dagger.stack.StackModules

@StackModules(SearchClientModule::class)
interface FilterStack : Stack
```

Модули основного стека подключают в компоненте приложения. Зависимость общего объекта другого стека держи в его
`@StackModules`, а не в компоненте: тогда экран чужого стека, который попросит этот объект, не соберётся.

- После убийства процесса объект создаётся с нуля: он должен уметь начать заново. Важное сохраняет фича через `Saver`,
  а не `onClose`.
- Объект не держит Activity и её `Context`: он переживает поворот, а Activity — нет.
- Данные одного экрана в общий объект не кладут: ими владеет фича экрана.
- Экран на `onClose` не подписывается: он остался бы в памяти до закрытия стека. Своё он освобождает во ViewModel.
- Все зависимости объекта Dagger создаёт и без `@StackModules` — экран другого стека получит свой, второй объект, и
  ошибки не будет. Объект, один на всё приложение, помечают `@Singleton`.
- На ViewModel, View, Router и свой класс экрана `@StackScope` не ставят: сборка упадёт.

## Граф в тесте

`@StrataApp` берёт все экраны, которые видит модуль. Для теста одного экрана хватит обычного компонента с его модулем:

```kotlin
import dagger.Component
import io.github.nakulov.strata.navigation.screen.ScreenFactory

@Component(modules = [SearchEntryModule::class])
interface SearchTestComponent {

    fun getScreens(): Set<ScreenFactory<*>>
}
```

## Релизная сборка

R8 включается как в любом Android-приложении. Правила для Strata писать не нужно: они приходят вместе с библиотекой.

```kotlin
android {
    buildTypes {
        release {
            isMinifyEnabled = true
            proguardFiles(getDefaultProguardFile(/* name = */ "proguard-android-optimize.txt"))
        }
    }
}
```

Маршруты, стеки и фичи сохраняют в релизе свои имена: по ним ошибка называет экран и стек, а фича находит сохранённое
состояние. Остальные классы R8 переименовывает, поэтому ViewModel и Router в логах релиза — под короткими именами.

Проект отключает правила библиотек — добавь эти в свой файл правил. Пары с `-if` нужны маршруту,
вложенному в другой класс:

```proguard
-keepnames class * implements io.github.nakulov.strata.navigation.Route
-keepnames class * implements io.github.nakulov.strata.dagger.stack.Stack
-keepnames class * extends io.github.nakulov.strata.core.Feature
-if class **$* implements io.github.nakulov.strata.navigation.Route
-keep class <1>
-if class **$*$* implements io.github.nakulov.strata.navigation.Route
-keep class <1>$<2>
```

## Ошибки сборки

Ошибку в объявлении сборка показывает на строке объявления, ошибку приложения — на компоненте с `@StrataApp`:

| Ошибка                                              | Что исправить                                                         |
|-----------------------------------------------------|-----------------------------------------------------------------------|
| `@ScreenEntry ставится на свойство верхнего уровня` | вынеси объявление из класса; его значение создаёт функция, например `createScreenEntry<…>(…)` |
| `Объявление экрана не может быть private`           | сделай его `internal`: его читает созданный код                       |
| `SearchView не подходит к SearchViewModel`          | укажи View и ViewModel одни и те же состояние, события и действия     |
| `Убери @ScreenScope с SearchView`                   | убери аннотацию: View создаётся заново при каждом повороте            |
| `Маршрут search.SearchRoute объявлен в MainStack дважды` | оставь одно объявление: все они названы в тексте ошибки          |
| `Стек FilterStack не может быть private`            | сделай его `public`: его видит приложение                             |
| `Стек FilterStack — internal в подключённом модуле` | сделай его `public`; `internal` можно только стеку самого приложения  |
| `@StackModules ставится на стек`                    | унаследуй интерфейс от `Stack`                                        |
| `Убери @StackScope с SearchViewModel`               | убери аннотацию: один объект достался бы всем экранам стека           |
| `Экран ItemRoute объявлен в MainStack, а его контейнер с FilterViewModel — в FilterStack` | укажи экрану и контейнеру один стек |
| `В FilterStack нет экранов`                         | добавь `@ScreenEntry(stack = FilterStack::class)` или подключи модуль с такими экранами |
| `Модуль из @StackModules не найден`                 | исправь ошибку компилятора в этом стеке                               |
| `Добавь @ActivityEntry классу SearchActivity`       | поставь аннотацию; базовый класс сделай `abstract`                    |
| `@ActivityEntry ставится на Activity`               | унаследуй класс от `InjectedActivity`                                 |
| `@ActivityEntry ставится на саму Activity`          | перенеси аннотацию с базового класса на наследника                    |
| `SearchActivity не может быть private`              | сделай её `internal`: её читает созданный код                         |
| `Тип в объявлении Activity не найден`               | исправь ошибку компилятора в этом классе                              |
| `Dagger does not support injection into private fields` | убери `private` у поля Activity с `@Inject`                       |
| `ActivityCloser cannot be provided without an @Inject constructor` | убери поле: навигацию и `ActivityCloser` получает Router, `StackSlot` — View |
| `Добавь @Inject конструктору SearchScreen`          | поставь `@Inject`: свой класс экрана создаёт Dagger                   |
| `Убери @ScreenScope с SearchScreen`                 | убери аннотацию: экран создаётся заново при каждом повороте           |
| `Добавь @Inject конструктору HomeStacks`            | поставь `@Inject`: стеки контейнера создаёт Dagger                    |
| `Убери @ScreenScope с HomeStacks`                   | убери аннотацию: стеки создаются раньше контейнера                    |
| `@ContractEntry ставится на функцию верхнего уровня`| вынеси функцию из класса, убери параметры, верни `ScreenContract`     |
| `Контракт не может быть private`                    | сделай функцию `internal`: её вызывает созданный код                  |
| `Контракт orders.OrdersContract объявлен дважды`    | оставь одну функцию: все они названы в тексте ошибки                  |
| `Тип в объявлении экрана не найден`                 | исправь ошибку компилятора в этом объявлении                          |
| `Тип контракта не найден`                           | исправь ошибку компилятора в этой функции                             |
| `@StrataApp — только в модуле приложения`           | подключи приложению плагин `io.github.nakulov.strata.dagger.app`      |
| `StrataAppModule в этом пакете уже есть`            | перенеси второй компонент с `@StrataApp` в другой пакет               |

Маршрут или контракт, объявленный в двух модулях, видит только приложение: сборка модулей пройдёт, а ошибка появится на
компоненте с `@StrataApp`. Так же проверяется, что контейнер есть в стеке экрана: его мог объявить другой модуль.

Рядом может быть сообщение Dagger о том, что `StrataAppModule` не найден. Это следствие: сначала исправь ошибку Strata.
Ошибки Strata в выводе нет — проверь импорт `@StrataApp`: без него Strata компонент не видит.

О ViewModel и своём классе экрана с `@Inject`, которые нигде не объявлены, приложение предупреждает:
«SearchViewModel никто не использует». Сборка при этом проходит: ViewModel из `commonMain` может быть нужна приложению
только одной платформы. Добавь `@ScreenEntry` или `@ActivityEntry` в любом модуле приложения. Базовому классу `@Inject`
не нужен.

При сборке не видно, и ошибка появится только при запуске, если:

- `Application` не реализует `InjectedApplication`;
- модуль с Activity не подключён к приложению;
- к полю Activity с `@Inject` обратились раньше времени: в `createParams`, в обычном `val` или без `InjectedActivity`;
- модуль экрана не подключён к приложению совсем;
- экран открыт не в своём стеке;
- у экрана нет объявления, а у его ViewModel нет `@Inject`;
- экран открывается по двум маршрутам, а объявлен один;
- экран с данными контейнера открыт в другом контейнере.

## Сколько живут части экрана

| Часть                                   | Поворот | Экран закрыт | Убийство процесса |
|-----------------------------------------|---------|--------------|-------------------|
| ViewModel, фичи, объекты `@ScreenScope` | те же   | отпускаются  | создаются с нуля  |
| View, Router, свой класс экрана         | новые   | отпускаются  | создаются с нуля  |

`@ScreenScope` — один объект на весь экран, например общий для двух фич. На View и Router его не ставь: сборка упадёт.

[Общие объекты стека](#общие-объекты-стека) живут дольше: закрытый экран их не отпускает, их отпускает закрытие Activity
или окна.
