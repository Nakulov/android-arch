# strata-navigation

Навигация Strata на Navigation 3: дерево навигации — данные, команды — данные, держатель дерева живёт у Activity
или окна и переживает поворот и убийство процесса.

## Маршруты и экраны

Маршрут — `@Serializable` класс, реализующий `Route`; `@SerialName` — у каждого:

```kotlin
@Serializable
sealed interface AppRoute : Route {

    @Serializable
    @SerialName("list")
    data object List : AppRoute

    @Serializable
    @SerialName("item")
    data class Item(
        @SerialName("id")
        val id: Long,
    ) : AppRoute

    @Serializable
    @SerialName("color_picker")
    data object ColorPicker : AppRoute, ResultRoute<ColorResult>
}
```

Экраны регистрируются в `Screens`; повтор маршрута — ошибка при создании:

```kotlin
val screens = Screens(
    setOf(
        screen<AppRoute.List> { _ -> ListScreen() },
        screen<AppRoute.Item> { route -> ItemScreen(route.id) },
        screen<AppRoute.ColorPicker, ColorResult>(presentation = DialogPresentation()) { _ -> ColorPickerScreen() },
    ),
)
```

Экран с результатом — маршрут `ResultRoute<O>` и `screen<R, O>`: другой тип результата не компилируется. Без `O`
(`screen<R>`) результат не объявлен — `Pop(result = …)` падает при выполнении. Экрану с зависимостями — наследник
`ScreenFactory<R>`; через DI — множество фабрик в `Screens`.

### Контейнер

Контейнер — экран, внутри которого один или несколько стеков, и общий UI вокруг них — оболочка. Как показать стеки —
вкладками, списком разделов или шагами, — решает оболочка. Форм регистрации две:

```kotlin
container<AppRoute.Tabs>(
    stacksFunction = { _ -> listOf(AppRoute.List, AppRoute.Settings) },
) { _, scope ->
    val tabsScreen = remember { TabsScreen() }
    tabsScreen.Content(scope)
}
container<AppRoute.EditFlow, EditResult>(
    startRouteFunction = { route -> AppRoute.EditStep(id = route.itemId) },
) { _, scope -> scope.Content() }
```

- `stacksFunction` — несколько стеков: маршруты первых экранов, первый стек — стартовый.
- `startRouteFunction` — один стек: маршрут первого экрана. Так описывают мастер.

Обе функции получают маршрут контейнера, поэтому первый экран может взять его поля. Имя параметра пишется всегда: без
него компилятор не различит формы. Контейнер с результатом для `Pop(result = …)`, снимающего контейнер, — маршрут
`ResultRoute<O>` и `container<R, O>`.

Оболочку хост рисует вокруг экрана активного стека: `scope.stacks` — стеки, `scope.activeStack` — показанный,
`scope.Content()` — его экран; всё — из дерева навигации. `scope.Content()` рисует только активный стек: два стека
рядом контейнер не показывает. Стек называют маршрутом, с которым он создан, даже когда его первый экран заменён.
Экран анимируется переходом, а панель, помеченная `Modifier.containerPanel(scope)`, стоит на месте. Диалог из стека —
поверх, без оболочки; вложенный контейнер — оболочка в оболочке.

Оболочка — экран контейнера `StrataContainerScreen` из `strata-screen`, `scope` приходит в его View. Вёрстка вкладок:

```kotlin
Column {
    Box(modifier = Modifier.weight(1f)) {
        scope.Content()
    }
    Row(modifier = Modifier.containerPanel(scope)) {
        scope.stacks.forEach { stack ->
            TabButton(
                isSelected = stack == scope.activeStack,
                onClickAction = { actions.selectTab(stack) },
            )
        }
    }
}
```

Тап по вкладке — действие → News → Router контейнера → `NavigationCommand.SelectStack(stack)`. Navigator
записи-контейнера выбирает стек, повторный выбор активного закрывает в нём всё до первого экрана. Экран целиком —
раздел «Контейнер с вкладками» в README `strata-screen`.

«Назад» закрывает верхний экран стека. Куда он ведёт с первого экрана не первого стека, задаёт `stackBack` при
регистрации. Пример — «Настройки» со стеками «Профиль» и «Уведомления», открытые с «Главной»; показаны «Уведомления»:

| `stackBack`                        | «Назад» откроет | Подходит        |
|------------------------------------|-----------------|-----------------|
| `StackBack.ToStart` (по умолчанию) | «Профиль»       | вкладкам        |
| `StackBack.Close`                  | «Главную»       | списку разделов |

С «Профиля», первого стека, «назад» закрывает «Настройки» в обоих случаях. Под контейнером ничего нет — «назад»
получает приложение. У вложенных контейнеров каждый решает по своему `stackBack`.

`scope.shownRoutes` — маршруты стека контейнера, видимые внутри оболочки: один экран или несколько рядом, если так
решила `SceneStrategy`. Вложенный контейнер — своим маршрутом, диалог не входит. Ширину окна навигация не знает —
панель прячет проект. Панель — только пока виден первый экран стека, один или рядом с деталью:

```kotlin
if (scope.activeStack in scope.shownRoutes) {
    BottomBar(modifier = Modifier.containerPanel(scope))
}
```

На узком окне панель уезжает вместе со списком и возвращается с ним. Первый экран стека заменён (`Replace`,
`NewStack`) — проверяется конкретный маршрут: `AppRoute.List in scope.shownRoutes`.

Стеки и активный стек идут во View оболочки из `scope`, мимо `ViewState`, — осознанное исключение: источник правды —
дерево, подсветка не отстаёт от экрана.

`rememberSaveable` и `SavedStateHandle` в оболочке работают как на обычном экране: переживают смену стека, поворот и
убийство процесса, пока контейнер есть в дереве. Во время перехода оболочка рисуется в двух сценах сразу, и у каждой
своя копия `rememberSaveable`: новая начинает со значений прежней, а изменения в уходящей после этого теряются.

Шаг мастера получает хранилище ViewModel ближайшего контейнера вторым параметром — `parent`, и шаг-диалог тоже:

```kotlin
screen<AppRoute.EditStep> { route, parent -> EditStepScreen(route, parent) }
```

Общую ViewModel мастера создаёт оболочка контейнера в хранилище записи-контейнера; шаг её только достаёт —
`requireViewModel` из `strata-screen`. Экран не в контейнере — ошибка при обращении к `parent`.

## Держатель и хост

```kotlin
setContent {
    val holder = rememberNavigationHolder(screens, start = AppRoute.List)
    StrataNavHost(holder)
}
```

Вне композиции — `navigationHolder(owner = this, screens, start)`: ссылка в `onNewIntent`, уведомление —
`holder.execute(NavigationCommand.Push(route = AppRoute.Item(id = 7)))`. Держатель один на Activity или окно.

`start` используется только при первом создании: после убийства процесса берётся сохранённое дерево, а после
поворота живёт тот же держатель; другой `start` дерево не меняет. `screens` нужны всегда — по ним проверяются переходы и читается сохранённое дерево.
Если дерево не прочитать — например, после обновления маршрута больше нет в `screens`, — приложение начинает со
`start`, а в лог пишется предупреждение.

Свои `SceneStrategy` проверяются после диалога. Переходы всех экранов задаёт `StrataNavHost(transitions = …)`; по
умолчанию экраны растворяются друг в друге. Экрану или контейнеру нужен свой переход — он задаётся при регистрации:

```kotlin
screen<AppRoute.Item>(
    transitions = StrataTransitions(
        forwardFunction = { slideInVertically { height -> height } togetherWith fadeOut() },
        backwardFunction = { fadeIn() togetherWith slideOutVertically { height -> height } },
        predictiveBackFunction = { _ -> fadeIn() togetherWith slideOutVertically { height -> height } },
    ),
) { route -> ItemScreen(route.id) }
```

Переход задаёт тот, кого открыли или закрыли; открыли один экран вместо другого — открытый. Контейнер едет целиком,
вместе с оболочкой, а шаг внутри него — со своим переходом. Смена стека экран не открывает — работает переход хоста.
У диалога, bottom sheet и чужой Activity анимация своя.

Переход — только между разными верхними записями. Стратегия показала ту же верхнюю запись иначе (окно стало шире, и
список встал рядом с деталью) — раскладка меняется сразу, без анимации.

Своя `SceneStrategy` закрывает запись её же `Navigator` — `entry.metadata[NavigatorKey]`: `Pop` снимает только эту
запись. `onBack` из `SceneStrategyScope` снимает верхнюю, какой бы она ни была, — после анимации закрытия это уже
может быть другой экран. Готовая стратегия для bottom sheet — `strata-navigation-material3`.

Стратегия, которая показывает записи рядом (список и деталь), собирает пару только из одного стека — при равных
`entry.metadata[StackKey]`: `OnSelf` и «назад» работают внутри стека. Значение ключа только сравнивают.
Готовая стратегия «список + деталь» — `strata-navigation-adaptive`.

Запись видит lifecycle владельца хоста — Activity или окна — в `LocalNavHostLifecycleOwner`: свой `LocalLifecycleOwner`
записи Navigation 3 останавливает и при переходе, раньше ухода записи из композиции; lifecycle владельца
останавливается, только когда остановлен он сам. Так `strata-screen` отличает переход от ухода в фон.

Хост держит ViewModel и `rememberSaveable` каждой записи дерева, пока она в дереве: фоновый стек контейнера
возвращается в прежнем состоянии. «Назад» идёт по дереву: снимает верхнюю запись активного пути, с первого экрана не
первого стека — по `stackBack` контейнера; на корне — уходит платформе. Жест показывает экран, который откроется, а
возврат на первый стек идёт без предпросмотра.

## Команды

Экран берёт `LocalNavigator.current` и выполняет команды на стеке своей записи:

| Команда                                  | Что делает                                                                   |
|------------------------------------------|------------------------------------------------------------------------------|
| `Push(route, ifExists)`                  | новая запись; `IfExists` — что делать с равным маршрутом в стеке             |
| `Pop(result)`                            | снять верхнюю запись, результат — записи под ней или открывшей (`OnTop`)     |
| `Replace(route)`                         | заменить верхнюю запись                                                      |
| `PopTo(routeClass, isInclusive, result)` | снять записи до маршрута класса                                              |
| `NewStack(routes)`                       | заменить стек                                                                |
| `Sequence(commands)`                     | несколько команд как одна: отказ шага — отказ всей                           |
| `OnParent(command)`, `OnRoot(command)`   | команда стеку уровнем выше или корню                                         |
| `OnChild(command)`                       | команда активному стеку контейнера на вершине                                |
| `OnSelf(command)`                        | снять всё над экраном-источником и выполнить команду на его стеке            |
| `OnTop(push, stack)`                     | открыть экран поверх, ничего не снимая над источником; результат — источнику |
| `SelectStack(stack)`                     | показать стек контейнера; уже показан — закрыть в нём всё до первого экрана  |

Мастер — контейнер с одним стеком шагов: Router контейнера кладёт шаг `OnChild(Push(step))` и завершает мастер
`Pop(result = …)` — контейнер на вершине своего стека, `OnParent` не нужен. Выбор стека и экран в нём —
`Sequence(SelectStack(stack), OnChild(Push(route)))`. На вершине не контейнер — ошибка, как у `SelectStack`.

Список и деталь рядом лежат в одном стеке, на вершине — деталь, поэтому обычная команда от списка отклоняется. Деталь
из списка меняет `OnSelf`:

```kotlin
navigator.execute(OnSelf(Push(route = AppRoute.Item(id = 2), ifExists = IfExists.PopTo)))
```

Стек `[List, Item(1)]` становится `[List, Item(2)]`; на узком окне список на вершине, и команда работает как обычный
`Push`. С `PopTo` и `MoveToTop` тап по уже открытому элементу оставляет его с той же ViewModel, с `Add` — открывает
заново. Это действует, только когда внутри сразу `Push`: остальные команды, и `Sequence` тоже, выполняются после снятия
всего над списком. Список под экраном другого стека (экран корня над контейнером) — `NotExecuted`. `OnSelf` — для замены
детали по тапу: экран, открытый им (фильтр, настройки), закроет деталь, а команда после загрузки закроет и то, что
пользователь открыл за это время. Экран поверх детали открывает `OnTop`.

Экран поверх детали, не закрывая её, список открывает `OnTop`:

```kotlin
navigator.execute(OnTop(push = Push(route = AppRoute.Filter)))
```

Стек `[List, Item(1)]` становится `[List, Item(1), Filter]`, `Pop(result)` фильтра отдаёт результат списку, а не
элементу под фильтром: запись помнит, кто её открыл (`StackEntry.openerId`), `Replace` передаёт это новой записи.
Пока открытый списком экран не закрыт, повторный `OnTop` от списка — `NotExecuted`: двойной тап не откроет второй
фильтр, второй экран поверх первого открывает сам первый обычным `Push`. `IfExists` ищет равную запись только над
списком. Экран на всё окно поверх контейнера — `OnTop(push, stack = TargetStack.Root)`, результат всё равно получает
список внутри контейнера; `TargetStack.Parent` — стек уровнем выше. Открывший ушёл из дерева — результат отбрасывается с
предупреждением в лог. Список под экраном другого стека — `NotExecuted`, как у `OnSelf`.

Открытый элемент список подсвечивает по `LocalRoutesAbove` — маршрутам над собой в своём стеке. Читает их тот, кто
связывает экран с навигацией, — экран, а не View: View получает готовый номер.

```kotlin
ItemListView(
    openItemIdSupplier = {
        LocalRoutesAbove.current
            .filterIsInstance<AppRoute.Item>()
            .firstOrNull()
            ?.id
    },
)
```

Значение — из дерева: верно после «назад», ссылки и восстановления, и когда над деталью открыт ещё один экран. Вне
хоста (превью, тест экрана) — пустой список, подсветки нет. Маршруты во View получает только оболочка контейнера:
стеки и активный стек ей даёт `ContainerScope`.

Обёртки и `holder.execute` принимают `NavigationCommand.StackCommand` — любую команду, кроме `OnSelf` и `OnTop`: им
нужен экран-источник. Функция, которая возвращает команду для обёртки, объявляет этот тип.

`execute` возвращает `CommandResult`: `NotExecuted` — дерево не изменилось (в стеке одна запись, цели нет, экран
ушёл из стека или над ним открыт другой); причина — в логе держателя (`StrataNavigationLogger`). Выход из
приложения на `Pop` корня решает вызывающий.

## Результат

Экран объявляет тип результата на маршруте (`data object ColorPicker : AppRoute, ResultRoute<ColorResult>`;
несколько — `sealed` родитель), регистрируется `screen<R, O>` и закрывается `Pop(result = ColorResult.Picked(color))`. Экран под ним (открытый `OnTop` — экран, который его открыл) забирает результат один раз:
`LocalResultReceiver.current.takeResult()`. Пока результат не забран, `hasPendingResult` отдаёт `true`: экран под
диалогом виден и забирает результат по этому сигналу (`strata-screen`). Незабранный результат переживает убийство процесса; новый заменяет
незабранный с предупреждением в лог.

Экран, открытый командой `Push` держателя (`holder.execute`, в том числе внутри `Sequence`), отдаёт результат не
экрану под ним, а хосту — Activity или окну: `holder.createHostResultReceiver()`. `StrataActivity` передаёт его в
`onResult` своего Router сама. Незабранный результат хоста тоже переживает убийство процесса. Экран, который `Push`
с `PopTo` или `MoveToTop` нашёл в стеке, отдаёт результат прежнему получателю.

## Чужая Activity

Другая Activity, от которой ждут ответа (сканер штрихкода для поиска, выбор файла), — тоже маршрут:
`data class ScanBarcodeRoute(val hint: String) : AppRoute, ResultRoute<BarcodeResult>`. На Android её регистрируют
`activity<ScanBarcodeRoute, BarcodeResult>(ScanBarcodeContract())`, где контракт —
`ActivityResultContract<ScanBarcodeRoute, BarcodeResult>`. Router открывает её `Push`, ответ приходит в `onResult`,
как результат экрана. Router не знает, экран это или Activity, и остаётся в общем коде.

Запись ничего не рисует, под ней виден открывший. Activity запускается один раз. Поворот и убийство процесса запуск
не повторяют, ответ придёт после восстановления. Ответ снимает только эту запись. Экраны, открытые над ней (ссылка
из `onNewIntent`), остаются. Отмена — тоже результат: тип ответа контракта не nullable. Если запись уже снята
(`PopTo`, «назад»), ответ отбрасывается с предупреждением. `Replace` и `NewStack` на такой маршрут —
`IllegalStateException`.

Ответ не нужен (настройки поиска в своей Activity) — ни контракта, ни `ResultRoute`, только `Intent`:

```kotlin
activity<SearchSettingsRoute> { context, route ->
    Intent(context, SearchSettingsActivity::class.java).putExtra(EXTRA_SECTION, route.section)
}
```

Закрытая Activity возвращает к открывшему экрану, `onResult` не вызывается. Остальное — как у Activity с ответом.

## Контракт экрана

Экран другого модуля открывается через контракт: вызывающий не видит маршрут экрана и типы его аргументов. Контракт,
вход и результат — в api-модуле экрана; маршрут — `internal` в модуле экрана, реализация контракта там же:

```kotlin
// :color-picker-api
fun interface ColorPickerContract : ResultScreenContract<ColorPickerInput, ColorResult>

data class ColorPickerInput(
    val selected: String? = null,
)

// :color-picker
@Serializable
@SerialName("color_picker")
internal data class ColorPickerRoute(
    @SerialName("selected")
    val selected: String? = null,
) : ResultRoute<ColorResult>

fun createColorPickerScreens(): Set<ScreenFactory<*>> {
    return setOf(screen<ColorPickerRoute, ColorResult> { route -> ColorPickerScreen(route.selected) })
}

fun createColorPickerContract(): ColorPickerContract {
    return ColorPickerContract { input -> ColorPickerRoute(selected = input.selected) }
}
```

Экран без входа — `ScreenContract<Unit>` и `contract.createRoute()`; появился вход — меняется только `Unit`. Вход не
обязан быть `@Serializable`: сохраняется маршрут. Тип результата контракта и маршрута не совпадает — ошибка
компиляции.

Модуль вызывающего получает контракт параметром (`createListScreens(picker: ColorPickerContract)`) и открывает экран
из Router: `navigator.execute(Push(route = picker.createRoute(ColorPickerInput(selected))))`. Приложение кладёт в
`Screens` фабрики обоих модулей и передаёт контракт вызывающему. Контракт без `create…Screens()` в `Screens` —
ошибка при первом открытии.

Результат приходит в `Router.onResult` вызывающего: `when` по типу, решает вызывающий — свой контекст он знает.
Разный контекст — свой экран со своим `sealed`-результатом. Общий экран (например, ошибка сети: текст и кнопки во
входе) отдаёт результат с действием из своего api — `ErrorResult(action = Retry | Close)`; действие уходит в
ViewModel вызывающего, что повторять — решает он.

## Лог

Предупреждения — в лог держателя: параметр `logger` у `navigationHolder` и `rememberNavigationHolder`, по умолчанию —
`Log.w` с тегом `Strata` на Android и `System.err` на десктопе. Свой лог — одной строкой:

```kotlin
val holder = rememberNavigationHolder(
    screens,
    start = AppRoute.List,
    logger = StrataNavigationLogger { message -> appLog.warn(message) },
)
```

## Тесты

`strata-navigation-test`:
- `RecordingNavigator(resultFunction = …)` — записывает команды экрана: `LocalNavigator provides navigator`;
- `testNavigationHolder(screens, start, logger)` — держатель без Activity для `StrataNavHost` в UI-тесте; `logger` — мок `StrataNavigationLogger`;
- `TestProcess()` — убийство процесса в UI-тесте: содержимое — в `process.Content { … }`, перезапуск —
  `runOnIdle { process.restart() }` и `waitForIdle()`; держатель — `rememberNavigationHolder` внутри `Content`;
- `FakeContractRoute(input)` — маршрут фейкового контракта для теста Router:
  `ColorPickerContract { input -> FakeContractRoute(input) }`, проверка — `Push(route = FakeContractRoute(ColorPickerInput(…)))`.
