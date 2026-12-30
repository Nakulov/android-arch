# strata-screen

Экран Strata: ViewModel с фичами, View на Compose и Router навигации. Экран не пишет подписку на состояние, связку
News и обработку жизненного цикла — их делает библиотека.

Проект на Dagger — начни с [strata-dagger](../strata-dagger/README.md): части экрана, которые здесь создаются руками, там
создаёт Dagger.

## ViewModel

```kotlin
class SearchViewModel(
    private val search: SearchFeature,
    private val mapper: SearchViewStateMapper,
) : StrataViewModel<SearchViewState, SearchEvent, SearchActions, SearchRouter>(
    features = listOf(search),
    eventClass = SearchEvent::class,
), SearchActions {

    override val viewState = viewStateOf(search) { state -> mapper.map(state) }

    override val actions: SearchActions
        get() = this

    override fun search(query: String) {
        search.accept(SearchAction.Query(query))
    }

    override fun onCreate() {
        search.accept(SearchAction.LoadRecent)
    }

    override fun onVisible(reason: VisibilityReason) {
        if (reason == VisibilityReason.ConfigurationChange) return
        search.accept(SearchAction.Refresh)
    }
}
```

- `features` — фичи экрана: библиотека восстанавливает их после убийства процесса, запускает в `viewModelScope` и
  сохраняет.
- `sharedFeatures` — общие фичи контейнера, по умолчанию пусто. Экран читает их состояние и отправляет им Wish;
  запускает, сохраняет их и разводит их News только ViewModel контейнера. Своя фича здесь не запустится — её место в
  `features`.
- `actions` — действия экрана, которые вызывает View и в которые Router передаёт результат экрана сверху; тип — `ACTIONS` ViewModel. Обычно ViewModel реализует их сама: `override val actions get() = this`. Экран без действий — `override val actions: NoActions = NoActions`, Router — `Router<NAV, NoActions>`.
- `viewStateOf(f1, …, f8) { s1, …, s8 -> … }` — состояние View из состояний фич. Преобразование пишется всегда: состояние фичи во View не уходит. Фичи — из `features` и `sharedFeatures` в любом сочетании; фичи нет ни в одном списке — ошибка при создании.
- `onCreate()` — один раз за жизнь ViewModel: одноразовая загрузка. `onVisible(reason)` / `onHidden(reason)` —
  каждый показ и скрытие: обновление и остановка.
- Причина `VisibilityReason`: `Navigation` — переход по стеку, `AppForeground` — фон (десктоп — свёрнутое окно),
  `ConfigurationChange` — поворот, тема, язык на Android. `onVisible` получает причину предыдущего скрытия; первый
  показ — `Navigation`.

Видимость — View в композиции и lifecycle ≥ STARTED. При переходе вперёд `onVisible(B)` приходит раньше
`onHidden(A)`: A скрывается после конца анимации; при возврате B скрывается сразу, в начале анимации, раньше
`onVisible(A)`. Экран под диалогом виден — `onHidden` не получает. Контейнер виден, пока он на экране: смена стека
и переходы внутри стека `onHidden` ему не присылают.

Служебные вызовы ViewModel (`restore`, `connect`, `dispatchVisible`, `dispatchHidden`, `events`) помечены
`@StrataScreenHostApi`: их вызывает хост экрана — `StrataScreen`, `StrataContainerScreen`, `StrataActivity`,
`strata-screen-test`; код экрана их не вызывает.

## Контракт View

Параметры экрана ограничены маркерами — контракт экрана проверяет компилятор:
- `STATE : ViewState` — своё состояние View экрана (`SearchViewState`), а не состояние фичи и не `Int`/`Long`. Фича
  маркер не реализует и от `strata-screen` не зависит.
- `ACTIONS : ViewActions` — свой интерфейс действий (`SearchActions`), а не сама ViewModel: View видит только
  действия. Экран без действий — `NoActions`.
- `EVENT : ViewNews` — свой тип событий View. Экран без событий — `NoEvents`, `eventClass = NoEvents::class`.

## News

Каждая News экрана — `ScreenNews` одного из трёх типов, по получателю. Фича, у News которой получателя нет, в
`features` не компилируется.

- `NavigationNews` — в Router экрана; тип навигации Router — `navigationClass`, другой — ошибка. Фича отправляет её
  из `preProcessor`, а если нужно новое состояние — из `postProcessor`.
- `ViewNews` — во View, один раз, когда экран виден; пока экран повёрнут, в фоне или скрыт переходом, событие ждёт.
  При возврате событие может быть давним: устаревающее событие — поле состояния, а не News. Событие, которое
  должно пережить убийство процесса, — поле состояния и Wish «показано».
- `FeatureNews` — в `onNews(news)` ViewModel: связь между фичами. Не переопределён — предупреждение в лог экрана.

Переход из фичи. `Open` — и действие, и Effect: `data class Open(val id: Long) : SearchAction, SearchEffect, Wish`,
обработчик у него готовый — `handle<SearchAction.Open>(PassThroughHandler())`. Навигацию отправляет `preProcessor`:

```kotlin
class SearchFeature(
    actor: SearchActor,
) : Feature<SearchAction, SearchState, SearchEffect, SearchNavigation>(
    initialState = SearchState(),
    actor = actor,
    reducer = SearchReducer,
    preProcessor = createReactions {
        on<SearchAction.Open> { open, _ -> out(SearchNavigation.OpenItem(open.id)) }
    },
)
```

Фича с News разных получателей объявляет `Feature<…, ScreenNews>`: `ScreenNews` — `sealed`, своего общего типа у таких
News нет. Навигацию или событие другого экрана компилятор в ней не заметит — это ошибка при запуске.

## Router

```kotlin
class SearchRouter(
    private val navigator: Navigator,
    logger: StrataScreenLogger,
) : Router<SearchNavigation, SearchActions>(SearchNavigation::class, logger) {

    override fun onNavigation(news: SearchNavigation) {
        when (news) {
            is SearchNavigation.OpenItem -> navigator.execute(NavigationCommand.Push(route = AppRoute.Item(news.id)))
        }
    }

    override fun onResult(result: NavigationResult, actions: SearchActions) {
        when (result) {
            is FilterResult -> actions.applyFilter(result.filter)
            else -> super.onResult(result, actions)
        }
    }
}
```

Результат экрана сверху (`Pop(result = …)`) Router получает один раз — при показе экрана и, пока экран виден, по
сигналу записи (закрылся диалог над ним). Необработанный результат — предупреждение в лог. Router не хранит
Activity и `actions`: после поворота экран создаёт новый.

Экран никуда не переходит — свой Router не нужен, готовый `NoNavigationRouter` подходит к любым действиям:

```kotlin
override fun createRouter(navigator: Navigator, logger: StrataScreenLogger): NoNavigationRouter {
    return NoNavigationRouter(logger)
}
```

`NavigationNews` от фичи такого экрана — ошибка, результат экрана сверху — предупреждение в лог. Экран без переходов
ждёт результат — свой `Router<NoNavigation, SearchActions>(NoNavigation::class, logger)` с `onResult`.

## View

```kotlin
class SearchView(
    private val snackbarHostState: SnackbarHostState,
) : StrataView<SearchViewState, SearchEvent, SearchActions>() {

    @Composable
    override fun Content(state: SearchViewState, actions: SearchActions) {
        // …
    }

    override suspend fun onEvent(event: SearchEvent) {
        snackbarHostState.showSnackbar(event.message)
    }
}
```

`onEvent` — `suspend`: следующее событие ждёт завершения предыдущего. Строки и цвета из ресурсов приложения
разрешаются во View: иначе при смене языка или темы они не обновятся. Превью —
`SearchView(previewSnackbar).Content(previewState, previewActions)`.

## Экран

```kotlin
class SearchScreen(
    private val repository: SearchRepository,
    snackbarHostState: SnackbarHostState,
) : StrataScreen<SearchViewState, SearchEvent, SearchActions, SearchRouter, SearchViewModel>(SearchViewModel::class) {

    override val view = SearchView(snackbarHostState)

    override fun createViewModel(): SearchViewModel {
        return SearchViewModel(SearchFeature(repository), SearchViewStateMapper())
    }

    override fun createRouter(navigator: Navigator, logger: StrataScreenLogger): SearchRouter {
        return SearchRouter(navigator, logger)
    }
}

val screens = Screens(
    setOf(
        screen<AppRoute.Search> { _ ->
            val searchScreen = remember { SearchScreen(repository, snackbarHostState) }
            searchScreen.Content()
        },
    ),
)
```

Экран — в `remember`: при перекомпоновке родителя View с её состоянием не создаётся заново.

### Контейнер с вкладками

Экран контейнера — `StrataContainerScreen`, его View — `StrataContainerView`. Отличие от обычного экрана одно: и
экран, и View получают `ContainerScope` — стеки, активный стек и место вложенного экрана. Каждая вкладка — стек
контейнера.

```kotlin
class HomeView : StrataContainerView<HomeViewState, NoEvents, HomeActions>() {

    @Composable
    override fun Content(scope: ContainerScope, state: HomeViewState, actions: HomeActions) {
        Column {
            Box(modifier = Modifier.weight(1f)) { scope.Content() }
            HomeTabs(
                tabs = scope.stacks,
                activeTab = scope.activeStack,
                titles = state.titles,
                tabConsumer = { tab -> actions.selectTab(tab) },
                modifier = Modifier.containerPanel(scope),
            )
        }
    }
}

class HomeRouter(
    private val navigator: Navigator,
    logger: StrataScreenLogger,
) : Router<HomeNavigation, HomeActions>(HomeNavigation::class, logger) {

    override fun onNavigation(news: HomeNavigation) {
        when (news) {
            is HomeNavigation.SelectTab -> navigator.execute(NavigationCommand.SelectStack(stack = news.tab))
        }
    }
}

class HomeScreen(
    private val tabs: List<HomeTab>,
) : StrataContainerScreen<HomeViewState, NoEvents, HomeActions, HomeRouter, HomeViewModel>(HomeViewModel::class) {

    override val view = HomeView()

    override fun createViewModel(): HomeViewModel {
        return HomeViewModel(HomeFeature(tabs))
    }

    override fun createRouter(navigator: Navigator, logger: StrataScreenLogger): HomeRouter {
        return HomeRouter(navigator, logger)
    }
}

container<AppRoute.Home>(stacksFunction = { _ -> tabs.map { tab -> tab.route } }) { _, scope ->
    val homeScreen = remember { HomeScreen(tabs) }
    homeScreen.Content(scope)
}
```

- Тап по вкладке: `actions.selectTab(tab)` → Wish фичи → News `HomeNavigation.SelectTab` → Router → `SelectStack`.
- Активная вкладка — из `scope`, в состоянии фичи её нет: «назад», ссылка и восстановление меняют дерево мимо фичи.
- `scope` — параметр, в поле и в `remember` не сохраняется: после смены вкладки приходит новый.
- ViewModel контейнера создаётся раньше вложенного экрана, где бы во View ни стоял `scope.Content()`, и одна на все
  вкладки.

### Контейнер со списком разделов

Список разделов слева, справа — экран раздела. Экран контейнера тот же, что у вкладок; отличаются вёрстка и «назад».
Разделы равны, поэтому «назад» с любого из них закрывает весь контейнер, а не возвращает к первому разделу:

```kotlin
container<AppRoute.Settings>(
    stacksFunction = { _ -> listOf(AppRoute.Profile, AppRoute.Notifications) },
    stackBack = StackBack.Close,
) { _, scope ->
    val settingsScreen = remember { SettingsScreen() }
    settingsScreen.Content(scope)
}
```

Вёрстка во View:

```kotlin
Row {
    SectionList(
        sections = scope.stacks,
        activeSection = scope.activeStack,
        sectionConsumer = { section -> actions.selectSection(section) },
        modifier = Modifier.containerPanel(scope),
    )
    Box(modifier = Modifier.weight(1f)) { scope.Content() }
}
```

### Контейнер с общей фичей

Мастер — контейнер с общей фичей шагов. Оболочка — тоже `StrataContainerScreen`, даже без видимого UI: она создаёт
ViewModel с общей фичей в хранилище записи-контейнера, её Router ведёт шаги — `OnChild(Push(step))`, завершает —
`Pop(result = …)`. Шаг достаёт эту ViewModel из `parent` и передаёт своей ViewModel `FeatureHandle` общей фичи:

```kotlin
screen<AppRoute.EditStep> { route, parent ->
    val edit = remember(parent) { parent.requireViewModel<EditViewModel>() }
    val stepScreen = remember { EditStepScreen(route, edit.handle) }
    stepScreen.Content()
}
```

ViewModel шага объявляет общую фичу в `sharedFeatures`; своих фич у шага нет — `features` пуст:

```kotlin
class EditStepViewModel(
    private val edit: FeatureHandle<EditAction, EditState>,
    mapper: EditStepViewStateMapper,
) : StrataViewModel<EditStepViewState, NoEvents, EditStepActions, NoNavigationRouter>(
    features = emptyList(),
    sharedFeatures = listOf(edit),
    eventClass = NoEvents::class,
), EditStepActions {

    override val viewState = viewStateOf(edit) { state -> mapper.map(state) }
    override val actions: EditStepActions get() = this

    override fun next() {
        edit.accept(EditAction.Next)
    }
}
```

Переход ведёт Router оболочки по News общей фичи, поэтому Router шага — `NoNavigationRouter`.

`requireViewModel` только достаёт: создаёт ViewModel один владелец — оболочка, у неё маршрут контейнера. Не
создана — `IllegalStateException` при первом открытии шага.

## Activity

`StrataActivity` (только Android) — второй хост той же связки: ViewModel, Router и View те же, что у экрана. В
`onCreate` база создаёт держатель навигации `navigationHolder(this, screens, startRoute)` и ViewModel в хранилище
Activity и подключает их до первой композиции: News работают с первого `onCreate`. Стек экранов база собирает сама: View
получает область `StackSlot` и вызывает `stack.Content(modifier)` там, где он стоит. Способы показа и анимации стека
задают `createSceneStrategies()` и `transitions` Activity.

```kotlin
class MainActivity : StrataActivity<SessionViewState, NoEvents, SessionActions, SessionRouter, SessionViewModel>(
    viewModelClass = SessionViewModel::class,
) {

    override val screens: Screens = createAppScreens()
    override val startRoute: Route = AppRoute.Login

    override fun createViewModel(): SessionViewModel {
        return SessionViewModel(SessionFeature(repository))
    }

    override fun createRouter(
        holder: NavigationHolder,
        closer: ActivityCloser,
        logger: StrataScreenLogger,
    ): SessionRouter {
        return SessionRouter(holder, logger)
    }

    override fun createView(stack: StackSlot): StrataView<SessionViewState, NoEvents, SessionActions> {
        return SessionView(stack) // stack.Content(modifier) внутри Content
    }
}
```

- Router Activity командует корнем держателя: `holder.execute(NavigationCommand.NewStack(…))`. Записи у Activity
  нет — `OnSelf` не компилируется. Результат экрана, открытого `Push` так, приходит в `onResult` Router Activity,
  пока Activity видна.
- `onCreate` закрыт: своя настройка — `onActivityCreated(savedInstanceState)`, после связки (`enableEdgeToEdge()`).
- Лог — `screenLogger`; база отдаёт его экранам стека через `LocalStrataScreenLogger`.
- Видимость Activity — её lifecycle: причины те же, `onVisible` после поворота получает `ConfigurationChange`.
- Глобальная ошибка — поле состояния фичи Activity: View рисует попап поверх стека, экраны под ним видны.
- Вторая Activity — маршрут: Router открывает её `Push(PaymentRoute(order))`, ответ приходит в `onResult` Router
  Activity (`strata-navigation`, «Чужая Activity»). Закрывает её Router через `ActivityCloser`: `close()` —
  отмена, `close(resultIntent)` — результат; формат `resultIntent` — контракт приложения.

## Сохранение

Фича с `Saver` сохраняется в `SavedStateHandle` записи стека: ключ — `strata.feature.<класс>#<номер среди фич
класса>`; после убийства процесса новая ViewModel восстанавливает фичи до первой отрисовки: View сразу показывает
сохранённое. Затем фичи запускаются, и ViewModel получает `onCreate()`.

Имя класса фичи R8 в релизе не меняет: правило приходит вместе с библиотекой. Переименуешь или перенесёшь класс сам —
сохранённое под прежним ключом состояние не найдётся, и фича начнёт с начального.

## Лог

Предупреждения экрана — `LocalStrataScreenLogger`, по умолчанию `Log.w` с тегом `Strata` на Android и
`System.err` на десктопе. Свой лог — в корне рядом со `StrataNavHost`:

```kotlin
CompositionLocalProvider(LocalStrataScreenLogger provides StrataScreenLogger { message -> appLog.warn(message) }) {
    StrataNavHost(holder)
}
```

## Тесты

`strata-screen-test` — сценарий ViewModel без Compose. Фичи — настоящие, с подменёнными зависимостями
(репозиторий — мок): ViewModel запускает и сохраняет фичи, фейк `FeatureHandle` из `strata-core-test` для этого
не подходит.

```kotlin
val snapshot = runScreenTest(
    router = SearchRouter(navigator, logger),
    logger = logger,
    viewModelSupplier = { SearchViewModel(SearchFeature(repository), SearchViewStateMapper()) },
) {
    create()
    visible()
    viewModel.search(query = "kotlin")
}
snapshot.viewState shouldBe expectedState
snapshot.events shouldBe listOf(SearchEvent.NotFound)
navigator.commands shouldBe listOf(NavigationCommand.Push(route = AppRoute.Item(id = 7)))
```

`navigator` — `RecordingNavigator` из `strata-navigation-test`. ViewModel создаёт `viewModelSupplier`: сценарий
подменяет `Dispatchers.Main` до её создания. `saveAndRecreate()` — убийство процесса: следующая ViewModel — той же
фабрикой; на Android `SavedStateHandle` — `Bundle`: в тестах десктопа или с Robolectric. View —
`Content(state, actions)`, скриншот- и UI-тесты без помощи библиотеки.

На Android причина `AppForeground` считается по запущенным Activity: модуль регистрирует `Initializer`
`androidx.startup` в своём манифесте.
