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
    data object ColorPicker : AppRoute
}
```

Экраны регистрируются в `Screens`; повтор маршрута — ошибка при создании:

```kotlin
val screens = Screens(
    setOf(
        screen<AppRoute.List> { _ -> ListScreen() },
        screen<AppRoute.Item> { route -> ItemScreen(route.id) },
        screen<AppRoute.ColorPicker>(
            presentation = DialogPresentation(),
            result = ResultType.of<ColorResult>(),
        ) { _ -> ColorPickerScreen() },
    ),
)
```

Экрану с зависимостями — наследник `ScreenFactory<R>`; через DI — множество фабрик в `Screens`.

## Держатель и хост

```kotlin
setContent {
    val holder = rememberNavigationHolder(screens, start = AppRoute.List)
    StrataNavHost(holder)
}
```

Вне композиции — `navigationHolder(owner = this, screens, start)`: ссылка в `onNewIntent`, уведомление —
`holder.execute(NavigationCommand.Push(route = AppRoute.Item(id = 7)))`. Держатель один на Activity или окно.

`start` используется только при первом создании: после поворота и убийства процесса берётся сохранённое дерево,
другой `start` его не меняет. `screens` нужны всегда — по ним проверяются переходы и читается сохранённое дерево;
маршрут из сохранённого дерева, которого нет в `screens`, — ошибка при восстановлении.

`StrataNavHost(holder, modifier, sceneStrategies, transitions)`: свои `SceneStrategy` — после диалога,
переходы — `StrataTransitions(forwardFunction, backwardFunction, predictiveBackFunction)`, по умолчанию —
`StrataTransitions.default`.

Запись видит lifecycle владельца хоста — Activity или окна — в `LocalNavHostLifecycleOwner`: свой `LocalLifecycleOwner`
записи Navigation 3 останавливает и при переходе, раньше ухода записи из композиции; lifecycle владельца
останавливается, только когда остановлен он сам. Так `strata-screen` отличает переход от ухода в фон.

Хост держит ViewModel и `rememberSaveable` каждой записи дерева, пока она в дереве: фоновая вкладка контейнера
возвращается в прежнем состоянии. «Назад» идёт по дереву: снимает верхнюю запись активного пути, с корня
нестартовой вкладки — на стартовую (жестом — без предпросмотра); на корне без контейнера — уходит платформе.

## Команды

Экран берёт `LocalNavigator.current` и выполняет команды на стеке своей записи:

| Команда                                   | Что делает                                                       |
|-------------------------------------------|------------------------------------------------------------------|
| `Push(route, ifExists)`                   | новая запись; `IfExists` — что делать с равным маршрутом в стеке |
| `Pop(result)`                             | снять верхнюю запись, результат — записи под ней                 |
| `Replace(route)`                          | заменить верхнюю запись                                          |
| `PopTo(routeClass, isInclusive, result)`  | снять записи до маршрута класса                                  |
| `NewStack(routes)`                        | заменить стек                                                    |
| `Sequence(commands)`                      | несколько команд как одна: отказ шага — отказ всей               |
| `OnParent(command)`, `OnRoot(command)`    | команда стеку уровнем выше или корню                             |
| `SelectTab(tab)`                          | вкладка контейнера                                               |

`execute` возвращает `CommandResult`: `NotExecuted` — дерево не изменилось (в стеке одна запись, цели нет, экран
ушёл из стека или над ним открыт другой); причина — в логе держателя (`StrataNavigationLogger`). Выход из
приложения на `Pop` корня решает вызывающий.

## Результат

Экран объявляет тип результата при регистрации (`result = ResultType.of<ColorResult>()`; несколько — `sealed`
родитель) и закрывается `Pop(result = ColorResult.Picked(color))`. Экран под ним забирает результат один раз:
`LocalResultReceiver.current.takeResult()`. Пока результат не забран, `hasPendingResult` отдаёт `true`: экран под
диалогом виден и забирает результат по этому сигналу (`strata-screen`). Незабранный результат переживает убийство процесса; новый заменяет
незабранный с предупреждением в лог.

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
- `testNavigationHolder(screens, start, logger)` — держатель без Activity для `StrataNavHost` в UI-тесте; `logger` — мок `StrataNavigationLogger`.
