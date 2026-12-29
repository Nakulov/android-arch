# strata-dagger

> **В разработке.** Модуль ещё меняется: подключай его, только чтобы попробовать.

Экран Strata на Dagger 2. Экран объявляется одной строкой, а его View, ViewModel, фичи и Router создаёт Dagger:

```kotlin
@ScreenEntry
internal val searchEntry = createScreenEntry<SearchRoute, SearchView, SearchViewModel>()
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

Сам маршрут частям экрана не виден. Нужное из него достаёт `paramsFunction`:

```kotlin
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
@ScreenEntry
internal val homeEntry = createCustomContainerEntry<HomeRoute, HomeStacks, HomeScreen>()
```

## Экран с данными контейнера

Шаги мастера работают с одной фичей, и живёт она в контейнере. Экран берёт её у ViewModel контейнера:

```kotlin
class CategoryParams(val handle: FeatureHandle<FilterAction, FilterState>)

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
@ContractEntry
internal fun createSearchContract(): SearchContract {
    return SearchContract { _ -> SearchRoute }
}
```

Модуль, который открывает экран, получает `SearchContract` через `@Inject` и о модуле экрана не знает.

- Контракт без объявленного экрана соберётся, а переход закончится ошибкой «Экран SearchRoute не объявлен ни в одном
  стеке».
- Контракту нужна зависимость из графа — вместо `@ContractEntry` напиши обычный модуль с `@Provides` и подключи его к
  компоненту приложения.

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

Стек хранит его владелец — Activity или окно: повторный вызов отдаёт тот же стек, поворот его не меняет.
[Activity на Dagger](#activity) находит свой стек сама. В Compose, например в окне desktop:

```kotlin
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

ViewModel, Router и View самой Activity тоже создаёт Dagger:

```kotlin
@ActivityEntry
class SearchActivity :
    InjectedActivity<SearchViewState, NoEvents, SearchActions, SearchRouter, SearchView, SearchViewModel>(
        SearchViewModel::class,
    ) {

    override val startRoute: Route = SearchRoute
}
```

Граф Activity получает из `Application`. Компонент отдаёт `ActivityFactories`, а `Application` реализует
`InjectedApplication`:

```kotlin
@StrataApp
@Component(modules = [StrataAppModule::class])
interface AppComponent {

    fun getActivityFactories(): ActivityFactories
}

class SearchApplication : Application(), InjectedApplication {

    override val activityFactories: ActivityFactories by lazy {
        DaggerAppComponent.create()
            .getActivityFactories()
    }
}
```

- Activity может лежать в любом модуле, а её ViewModel — в другом. Модуль подключается к приложению как модуль экранов.
- Экраны Activity — из стека, названного в `@ActivityEntry(stack = FilterStack::class)`, по умолчанию из `MainStack`.
- Навигацию и `ActivityCloser` получает через `@Inject` только Router, `StackSlot` — только View.
- Модуль Dagger, нужный одной Activity, называют в `@ActivityEntry(modules = […])`.
- Свои базовые классы — `abstract`. `@ActivityEntry` ставят только на последнего наследника.

Данные из `Intent` достаёт `createParams`. Их получает через `@Inject` любая часть Activity:

```kotlin
override fun createParams(intent: Intent): SearchParams {
    return SearchParams(query = intent.dataString.orEmpty())
}
```

- Первый маршрут зависит от `Intent` — пиши `startRoute` через `by lazy` или `get()`: в обычном `val` `intent` ещё пуст.
- `onNewIntent` не вызывает `createParams` снова. Новое из `Intent` передай через `actions`.
- Саму Activity в данные не клади: после поворота она осталась бы в памяти.

Саму Activity создаёт Android, поэтому свои объекты из графа она получает не через конструктор, а полями. Например,
контракт, если первый экран лежит в другом модуле:

```kotlin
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

## Маршрут в другую Activity

Маршрут может открывать не экран, а Activity — свою или чужую:

```kotlin
@ScreenEntry
internal val settingsEntry = createActivityRouteEntry<SettingsRoute>(
    intentFunction = { context, _ -> Intent(context, SettingsActivity::class.java) },
)
```

Когда Activity закроют, стек вернётся на прежний экран. Результата здесь нет, и `onResult` не вызывается. Activity
с результатом объявляют через `ActivityResultContract`, его создаёт Dagger:

```kotlin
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
interface FilterStack : Stack

@ScreenEntry(stack = FilterStack::class)
internal val filterEntry = createScreenEntry<FilterRoute, FilterView, FilterViewModel>()
```

Приложение просит его у компонента рядом с основным и открывает так же:

```kotlin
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
@Component(modules = [SearchEntryModule::class])
interface SearchTestComponent {

    fun screens(): Set<ScreenFactory<*>>
}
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

О ViewModel и своём классе экрана с `@Inject`, которые нигде не объявлены, приложение предупреждает:
«SearchViewModel никто не использует». Сборка при этом проходит: ViewModel из `commonMain` может быть нужна приложению
только одной платформы. Добавь `@ScreenEntry` или `@ActivityEntry` в любом модуле приложения. Базовому классу `@Inject`
не нужен.

При сборке не видно, и ошибка появится только при запуске, если:

- `Application` не реализует `InjectedApplication`;
- модуль с Activity не подключён к приложению;
- к полю Activity с `@Inject` обратились раньше времени: в `createParams`, в обычном `val` или без `InjectedActivity` —
  `UninitializedPropertyAccessException`;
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
