# Границы контракта View экрана

**Цель:** у параметров `STATE` и `ACTIONS` экрана есть границы-маркеры `ViewState` и `ViewActions`. Экраны без действий и событий объявляют это заглушками `NoActions` и `NoEvents`, а во View идёт отдельное состояние View, а не состояние фичи.
**Архитектура:** сначала появляются маркеры и заглушки (PR 1), затем потребители переходят на них (сэмплы — PR 2–3, фикстуры тестов — PR 4). Последними ставятся сами границы в классах экрана и `strata-screen-test` (PR 5). Поэтому после каждого PR сборка зелёная.
**Стек:** Kotlin Multiplatform (Android + desktop), Compose, Kotest + KotestKit, MockK, KGP ABI validation (`checkLegacyAbi`).

---

## Ограничения
- Не трогать: `strata-core`, `strata-navigation`, `strata-navigation-adaptive`, `strata-navigation-test` — фича не знает о слое экрана (решение груминга, п. 7).
- Не трогать: `strata-screen/src/commonMain/kotlin/io/github/nakulov/strata/screen/news/Router.kt` — граница `in ACTIONS : ViewActions` дала бы цикл пакетов `news ↔ view` (COM-PKG-3); изменено при плане, см. «Обзор решения».
- Обратная совместимость API `strata-screen` и `strata-screen-test` не нужна: дампы API обновляются `updateLegacyAbi`.
<!-- Упёрся в ограничение — остановись, новый круг обсуждения с пользователем. -->

## Обзор
- Что реализуется:
  - маркеры `ViewState` и `ViewActions` в `screen/view/`;
  - заглушки `NoActions` (`screen/view/`) и `NoEvents` (`screen/news/`);
  - границы `STATE : ViewState` и `ACTIONS : ViewActions` у `StrataViewModel`, `StrataView`, `StrataScreen`, `StrataActivity`, `ActivityConnection.connect`, `ScreenTestScope`, `runScreenTest`; `VS : ViewState` у `viewStateOf` и `createViewState`; `ScreenSnapshot<STATE : ViewState, EVENT : ViewNews>`;
  - перевод сэмплов и фикстур на свои `XViewState` и `XActions`.
- Какую проблему решает, что даёт: контракт экрана проверяет компилятор. Голые `Long`/`Int` как состояние, `Unit` как действия, `Nothing` как события и ViewModel как свои же действия больше не проходят. Состояние фичи не уходит во View как есть.
- Как встраивается: маркеры лежат рядом с `StrataView` и `ViewNews`; `viewStateOf` + маппер остаются механизмом построения состояния View, но преобразование теперь пишется всегда.
- Критерии цели:
  - у `STATE`/`ACTIONS` границы `ViewState`/`ViewActions` в `StrataViewModel`, `StrataView`, `StrataScreen`, `StrataActivity`, `ActivityConnection`, `ScreenTestScope`, `runScreenTest`; `VS : ViewState` у 8 перегрузок `viewStateOf` и `createViewState`; `ScreenSnapshot` ограничен;
  - в библиотеке и сэмплах нет `eventClass = Nothing::class`, `ACTIONS = Unit`, `viewStateOf(…) { state -> state }`; фикстура `SampleViewModel` объявляет свои `ACTIONS`;
  - `StrataViewModelSpec`: `eventClass = NoEvents::class` и чужой `ViewNews` дают исключение «не типа NoEvents»; `RouterSpec`: `onResult` у Router с `NoActions` пишет предупреждение;
  - `./gradlew build` зелёный: тесты, detekt, покрытие, `checkLegacyAbi`, сборка сэмплов.

## Контекст
- Задействованные файлы:
  - `strata-screen/src/commonMain/kotlin/io/github/nakulov/strata/screen/viewmodel/StrataViewModel.kt:34` — параметры без границ, `createViewState` (`:103`), KDoc про `Nothing::class` (`:28-29`);
  - `strata-screen/src/commonMain/kotlin/io/github/nakulov/strata/screen/viewmodel/ViewStateOf.kt:11,21,32,48,73,103,138,175` — 8 перегрузок `viewStateOf`;
  - `strata-screen/src/commonMain/kotlin/io/github/nakulov/strata/screen/view/StrataView.kt:24`, `host/StrataScreen.kt:32-38`, `androidMain/.../host/StrataActivity.kt:30-36`, `androidMain/.../host/ActivityConnection.kt:16`;
  - `strata-screen-test/src/commonMain/kotlin/io/github/nakulov/strata/screen/test/{ScreenTestScope,RunScreenTest,ScreenSnapshot}.kt`;
  - фикстуры `strata-screen/src/commonTest/.../fixture/`, `strata-screen-test/src/desktopTest/.../fixture/viewmodel/`;
  - сэмплы `sample/app-android` (counter, session, payment), `sample/palette`, `sample/sheet`, `sample/wizard`.
- Паттерны:
  - маркер — пустой публичный интерфейс с KDoc, как `news/ViewNews.kt`;
  - экран: ViewModel реализует свои действия — `override val actions: XActions get() = this`.
- Зависимости: пакет `view` уже зависит от `news` (`StrataView.kt:11`), а `host` и `viewmodel` — от обоих. Новые зависимости: `viewmodel → view` (`ViewState`, `ViewActions`), `host → view` уже есть. `news → view` не появляется: `Router.kt` не трогаем.
- Команды проекта (`README.md` корня): `./gradlew :<модуль>:updateLegacyAbi` — после изменения публичного API модуля, порождённые дампы идут в тот же коммит; `./gradlew build` — полная проверка.

## Структура файлов
- Создать: `strata-screen/src/commonMain/kotlin/io/github/nakulov/strata/screen/view/ViewState.kt` — маркер состояния View
- Создать: `strata-screen/src/commonMain/kotlin/io/github/nakulov/strata/screen/view/ViewActions.kt` — маркер действий экрана
- Создать: `strata-screen/src/commonMain/kotlin/io/github/nakulov/strata/screen/view/NoActions.kt` — действия экрана без действий
- Создать: `strata-screen/src/commonMain/kotlin/io/github/nakulov/strata/screen/news/NoEvents.kt` — события View экрана без событий
- Изменить: `strata-screen/api/android/strata-screen.api`, `strata-screen/api/desktop/strata-screen.api` — дампы API (порождённые)
- Создать: `strata-screen/src/commonTest/kotlin/io/github/nakulov/strata/screen/fixture/news/NoActionsRouter.kt` — Router экрана без действий
- Создать: `strata-screen/src/commonTest/kotlin/io/github/nakulov/strata/screen/fixture/viewmodel/TestViewState.kt` — состояние View фикстур
- Изменить: `strata-screen/src/commonTest/kotlin/io/github/nakulov/strata/screen/news/RouterSpec.kt`, `RouterSpecData.kt` — случай `NoActions`
- Создать: `strata-screen/src/desktopTest/kotlin/io/github/nakulov/strata/screen/viewmodel/NoEventsViewModel.kt` — ViewModel экрана без событий
- Изменить: `strata-screen/src/desktopTest/kotlin/io/github/nakulov/strata/screen/viewmodel/StrataViewModelSpec.kt`, `StrataViewModelSpecData.kt` — случай `NoEvents`
- Создать: `sample/app-android/src/main/kotlin/io/github/nakulov/strata/sample/app/android/counter/CounterViewState.kt` — состояние View счётчика
- Изменить: `sample/app-android/.../counter/{CounterActions,CounterViewModel,CounterView,CounterScreen}.kt` — контракт View
- Создать: `sample/app-android/.../session/SessionViewState.kt` — состояние View сессии
- Изменить: `sample/app-android/.../session/{SessionActions,SessionViewModel,SessionView}.kt`, `sample/app-android/.../MainActivity.kt` — контракт View
- Создать: `sample/app-android/.../payment/PaymentViewState.kt` — состояние View оплаты
- Изменить: `sample/app-android/.../payment/{PaymentActions,PaymentViewModel,PaymentView,PaymentActivity}.kt` — контракт View
- Создать: `sample/palette/src/commonMain/kotlin/io/github/nakulov/strata/sample/palette/PaletteViewState.kt` — состояние View палитры
- Изменить: `sample/palette/.../palette/{PaletteActions,PaletteViewModel,PaletteView,PaletteScreen}.kt` — контракт View
- Создать: `sample/sheet/src/commonMain/kotlin/io/github/nakulov/strata/sample/sheet/screen/SheetViewState.kt` — состояние View sheet
- Изменить: `sample/sheet/.../screen/{SheetActions,SheetViewModel,SheetView,SheetScreen}.kt` — контракт View
- Создать: `sample/wizard/src/commonMain/kotlin/io/github/nakulov/strata/sample/wizard/WizardViewState.kt` — состояние View оболочки мастера
- Изменить: `sample/wizard/.../wizard/{WizardViewModel,WizardShellView,WizardShellScreen,WizardRouter}.kt` — `NoActions`, `NoEvents`, состояние View
- Изменить: `sample/wizard/src/desktopTest/kotlin/io/github/nakulov/strata/sample/wizard/WizardViewModelSpec.kt` — ожидаемое состояние View
- Изменить: `strata-screen/src/commonTest/.../fixture/viewmodel/{ScreenTestActions,TestViewModel}.kt`, `fixture/view/{TestView,TestScreen}.kt` — фикстура экрана на контракте View
- Изменить: `strata-screen/src/desktopTest/kotlin/io/github/nakulov/strata/screen/view/StrataViewSpec.kt:39` — состояние View фикстуры
- Создать: `strata-screen/src/desktopTest/kotlin/io/github/nakulov/strata/screen/viewmodel/ArityViewState.kt` — состояние View спеки `viewStateOf`
- Изменить: `strata-screen/src/desktopTest/.../viewmodel/ArityViewModel.kt`, `ViewStateOfSpec.kt` — состояние View вместо строки
- Создать: `strata-screen-test/src/desktopTest/kotlin/io/github/nakulov/strata/screen/test/fixture/viewmodel/SampleActions.kt` — действия фикстуры
- Создать: `strata-screen-test/src/desktopTest/.../fixture/viewmodel/SampleViewState.kt` — состояние View фикстуры
- Изменить: `strata-screen-test/src/desktopTest/.../fixture/viewmodel/{SampleViewModel,SampleRouter}.kt`, `ScreenTestSpecData.kt` — свои действия и состояние View
- Изменить: `strata-screen/src/commonMain/.../viewmodel/StrataViewModel.kt:24-46,103`, `ViewStateOf.kt`, `view/StrataView.kt:24`, `host/StrataScreen.kt:32-38`, `androidMain/.../host/StrataActivity.kt:30-36`, `androidMain/.../host/ActivityConnection.kt:16` — границы
- Изменить: `strata-screen-test/src/commonMain/.../test/{ScreenTestScope,RunScreenTest,ScreenSnapshot}.kt`, `strata-screen-test/api/{android,desktop}/strata-screen-test.api` — границы и дампы
- Изменить: `strata-screen/README.md` — раздел «Контракт View», примеры

## Прогресс
- `[x]` — сразу после завершения; ➕ — новая задача (только с согласия пользователя); ⚠️ — проблема или блокер.
- Отклонение от объёма — обнови план. Всё — не молча: сообщай пользователю.
- План синхронен с фактической работой.

## Обзор решения
- Подход и архитектура: из груминга — маркеры `ViewState`/`ViewActions` границами + заглушки `NoActions`/`NoEvents` + отдельное состояние View.
- Решения:
  - `ViewState`, `ViewActions`, `NoActions` — в `screen/view/` рядом со `StrataView`, в ряд с `ViewNews` (груминг 3/7);
  - `NoEvents : ViewNews` — в `screen/news/` (груминг 5/7);
  - ViewModel реализует свои действия — образец `override val actions: XActions get() = this` (груминг 6/7);
  - преобразование в `viewStateOf` пишется всегда — фича не реализует маркер (груминг; отменяет #1 п. 4);
  - **изменено при плане:** у `Router` границы нет — `Router<NAV : NavigationNews, in ACTIONS>` остаётся. Граница дала бы цикл пакетов `news ↔ view`: `Router.kt` импортировал бы `view.ViewActions`, а `StrataView.kt:11` импортирует `news.ViewNews` (COM-PKG-3). Контракт всё равно проверяется: `StrataViewModel`, `StrataScreen`, `StrataActivity`, `runScreenTest` требуют `ROUTER : Router<*, ACTIONS>` при `ACTIONS : ViewActions`;
  - `NoActions` — `data object`: читаемый `toString` в логе, как у объектов маршрутов проекта; `NoEvents` — `sealed interface` без наследников: у «нет событий» нет значений, фича не может отправить его как событие;
  - фикстура `TestViewModel` переходит с `feature.state` на `viewStateOf` — у `STATE` теперь граница `ViewState`, `Int` не проходит; все спеки, создающие её, подменяют `Dispatchers.Main` на `UnconfinedTestDispatcher` (`StrataViewModelSpec.kt:41`, `StrataScreenSpec.kt:39`, `ActivityConnectionSpec.kt:40`), поэтому `viewState.value` обновляется сразу.
- Как вписывается в систему: только типы; поток данных и обработка ошибок не меняются (`requireEvent` для `NoEvents` — прежнее исключение).
- Обратная совместимость: не нужна — библиотека до первого стабильного выпуска; дампы API обновляются.
- Запасной: маркеры `ViewState`, `ViewActions`, `NoActions` в своём пакете `screen/contract` — переходим, если понадобится граница у `Router`.
- Отклонено:
  - `Any` как граница — запрещает только nullable, контракта не даёт (груминг);
  - состояние фичи реализует маркер — фича зависит от `strata-screen` (груминг);
  - `ScreenState`/`ScreenActions` — «Screen» занято хостом `StrataScreen`, нет симметрии с `ViewNews` (груминг);
  - пустой `interface XActions : ViewActions` в каждом экране без действий — из типа не видно «действий нет» (груминг);
  - ветка «событий нет» в `StrataViewModel` — усложняет базу ради несуществующего случая (груминг);
  - действия отдельным объектом, ViewModel их не реализует — выбор пользователя в пользу краткости образца (груминг);
  - граница у `Router` с циклом `news ↔ view` — нарушает COM-PKG-3 (при плане);
  - перенос `Router` в свой пакет ради границы — вне задачи (при плане).

## Технические детали
- Структуры данных и изменения: `XViewState` — `data class … : ViewState` с полями, которые рисует View; `XActions : ViewActions`.
- Параметры и форматы: `STATE : ViewState`, `EVENT : ViewNews`, `ACTIONS : ViewActions`, `ROUTER : Router<*, ACTIONS>`, `VM : StrataViewModel<STATE, EVENT, ACTIONS, ROUTER>`; `VS : ViewState`.
- Поток обработки: не меняется.

## Состав работ
**Шаги реализации** (в этой кодовой базе):
- PR 1: экран может объявить состояние, действия и их отсутствие типами библиотеки
  - [x] Задача 1: маркеры `ViewState` и `ViewActions`
  - [x] Задача 2: `NoActions` — экран без действий
  - [x] Задача 3: `NoEvents` — экран без событий
  - [x] Приёмка
- PR 2: сэмплы app-android на контракте View
  - [x] Задача 4: счётчик
  - [x] Задача 5: сессия
  - [x] Задача 6: оплата
  - [x] Приёмка
- PR 3: сэмплы palette, sheet, wizard на контракте View
  - [x] Задача 7: палитра
  - [x] Задача 8: sheet
  - [x] Задача 9: оболочка мастера
  - [ ] Приёмка
- PR 4: фикстуры тестов на контракте View
  - [ ] Задача 10: фикстура экрана `strata-screen`
  - [ ] Задача 11: фикстура `viewStateOf`
  - [ ] Задача 12: фикстура `strata-screen-test`
  - [ ] Приёмка
- PR 5: компилятор проверяет контракт экрана
  - [ ] Задача 13: границы в `strata-screen` и `strata-screen-test`
  - [ ] Задача 14: README `strata-screen`
  - [ ] Приёмка

**После завершения** (внешнее, без чекбоксов):
- Ручная проверка сэмпла app-android на устройстве: счётчик, сессия, оплата работают как до изменений.

## PR 1: экран может объявить состояние, действия и их отсутствие типами библиотеки
**Объём:** маркеры и заглушки `strata-screen`, случаи `RouterSpec` и `StrataViewModelSpec`, дампы API; ≈ 13 файлов

### Задача 1: маркеры `ViewState` и `ViewActions`
- Создать: `strata-screen/src/commonMain/kotlin/io/github/nakulov/strata/screen/view/ViewState.kt` — маркер состояния View
- Создать: `strata-screen/src/commonMain/kotlin/io/github/nakulov/strata/screen/view/ViewActions.kt` — маркер действий экрана
- Изменить: `strata-screen/api/android/strata-screen.api`, `strata-screen/api/desktop/strata-screen.api` — дампы

Тест: не применим — пустые интерфейсы без поведения; их проверяет компилятор и дамп API (`checkLegacyAbi`).

- [x] 1. Создать `ViewState.kt`:
  ```kotlin
  package io.github.nakulov.strata.screen.view

  /**
   * Маркер состояния View экрана: то, что рисует `StrataView.Content`. Строит его ViewModel из состояний фич —
   * `viewStateOf(search) { state -> mapper.map(state) }`; фича маркер не реализует и о слое экрана не знает.
   */
  public interface ViewState
  ```
- [x] 2. Создать `ViewActions.kt`:
  ```kotlin
  package io.github.nakulov.strata.screen.view

  /**
   * Маркер действий экрана: их вызывает View, в них Router передаёт результат экрана сверху. Обычно ViewModel
   * реализует их сама — `override val actions: SearchActions get() = this`; экран без действий — `NoActions`.
   */
  public interface ViewActions
  ```
- [x] 3. Запустить `./gradlew :strata-screen:updateLegacyAbi` — `BUILD SUCCESSFUL`, в дампах появились `ViewState` и `ViewActions`
- [x] 4. Запустить `./gradlew :strata-screen:check` — `BUILD SUCCESSFUL`
- [x] 5. Коммит — интерфейсы и дампы вместе

### Задача 2: `NoActions` — экран без действий
- Создать: `strata-screen/src/commonMain/kotlin/io/github/nakulov/strata/screen/view/NoActions.kt` — действия экрана без действий
- Создать: `strata-screen/src/commonTest/kotlin/io/github/nakulov/strata/screen/fixture/news/NoActionsRouter.kt` — Router экрана без действий
- Изменить: `strata-screen/src/commonTest/kotlin/io/github/nakulov/strata/screen/news/RouterSpec.kt`, `RouterSpecData.kt` — случай «результат экрану без действий»
- Изменить: дампы API `strata-screen`

- [x] 1. Тест: фикстура `NoActionsRouter.kt`:
  ```kotlin
  package io.github.nakulov.strata.screen.fixture.news

  import io.github.nakulov.strata.navigation.holder.Navigator
  import io.github.nakulov.strata.screen.fixture.feature.ScreenTestNavigation
  import io.github.nakulov.strata.screen.log.StrataScreenLogger
  import io.github.nakulov.strata.screen.news.Router
  import io.github.nakulov.strata.screen.view.NoActions

  // Router экрана без действий: результат экрана сверху передать некуда — остаётся предупреждение по умолчанию.
  class NoActionsRouter(
      private val navigator: Navigator,
      logger: StrataScreenLogger,
  ) : Router<ScreenTestNavigation, NoActions>(
      navigationClass = ScreenTestNavigation::class,
      logger = logger,
  ) {

      override fun onNavigation(news: ScreenTestNavigation) {
          navigator.execute(news.command)
      }
  }
  ```
  В `RouterSpecData.kt` — константа:
  ```kotlin
  const val ROUTER_NO_ACTIONS_RESULT = "NoActionsRouter: результат не обработан — ScreenTestResult(count=3)"
  ```
  В `RouterSpec.kt` — импорты `io.github.nakulov.strata.screen.fixture.news.NoActionsRouter` (после `import io.github.nakulov.strata.screen.fixture.feature.ScreenTestNews`) и `io.github.nakulov.strata.screen.view.NoActions` (после `import io.github.nakulov.strata.screen.log.StrataScreenLogger`); случай — последним в спеке, после `given(name = "Router не обработал результат")`:
  ```kotlin
      given(name = "результат экрану без действий") {
          val noActionsRouter = NoActionsRouter(navigator, logger)
          `when` {
              noActionsRouter.onResult(ScreenTestResult(count = ROUTER_RESULT_COUNT), NoActions)
              then {
                  verifySequence { logger.warn(ROUTER_NO_ACTIONS_RESULT) }
              }
          }
      }
  ```
- [x] 2. Минимальный код: `NoActions.kt`:
  ```kotlin
  package io.github.nakulov.strata.screen.view

  /**
   * Действия экрана, у которого их нет: `override val actions: NoActions = NoActions`, Router — `Router<NAV, NoActions>`.
   * Результат экрана сверху такой Router не обрабатывает.
   */
  public data object NoActions : ViewActions
  ```
- [x] 3. Запустить `./gradlew :strata-screen:updateLegacyAbi` — `BUILD SUCCESSFUL`, в дампах появился `NoActions`
- [x] 4. Запустить `./gradlew :strata-screen:desktopTest --tests '*RouterSpec*'` — `BUILD SUCCESSFUL`
- [x] 5. Запустить `./gradlew :strata-screen:check` — `BUILD SUCCESSFUL`
- [x] 6. Коммит — тест, код и дампы вместе

### Задача 3: `NoEvents` — экран без событий
- Создать: `strata-screen/src/commonMain/kotlin/io/github/nakulov/strata/screen/news/NoEvents.kt` — события View экрана без событий
- Создать: `strata-screen/src/commonTest/kotlin/io/github/nakulov/strata/screen/fixture/viewmodel/TestViewState.kt` — состояние View фикстур
- Создать: `strata-screen/src/desktopTest/kotlin/io/github/nakulov/strata/screen/viewmodel/NoEventsViewModel.kt` — ViewModel экрана без событий
- Изменить: `strata-screen/src/desktopTest/kotlin/io/github/nakulov/strata/screen/viewmodel/StrataViewModelSpec.kt`, `StrataViewModelSpecData.kt` — случай «экран без событий получил событие View»
- Изменить: дампы API `strata-screen`

- [x] 1. Тест: `TestViewState.kt`:
  ```kotlin
  package io.github.nakulov.strata.screen.fixture.viewmodel

  import io.github.nakulov.strata.screen.view.ViewState

  data class TestViewState(
      val count: Int,
  ) : ViewState
  ```
  `NoEventsViewModel.kt`:
  ```kotlin
  package io.github.nakulov.strata.screen.viewmodel

  import io.github.nakulov.strata.core.accept
  import io.github.nakulov.strata.screen.fixture.feature.ScreenTestAction
  import io.github.nakulov.strata.screen.fixture.feature.ScreenTestFeature
  import io.github.nakulov.strata.screen.fixture.feature.ScreenTestNews
  import io.github.nakulov.strata.screen.fixture.news.NoActionsRouter
  import io.github.nakulov.strata.screen.fixture.viewmodel.TestViewState
  import io.github.nakulov.strata.screen.news.NoEvents
  import io.github.nakulov.strata.screen.view.NoActions
  import kotlinx.coroutines.flow.StateFlow

  // Экран без событий View: eventClass = NoEvents::class — любое событие View от фичи для него чужое.
  class NoEventsViewModel(
      private val feature: ScreenTestFeature,
  ) : StrataViewModel<TestViewState, NoEvents, NoActions, NoActionsRouter>(
      features = listOf(feature),
      eventClass = NoEvents::class,
  ) {

      override val viewState: StateFlow<TestViewState> = viewStateOf(feature) { count -> TestViewState(count = count) }

      override val actions: NoActions = NoActions

      fun emit(news: ScreenTestNews) {
          feature.accept(ScreenTestAction.Emit(news))
      }
  }
  ```
  В `StrataViewModelSpecData.kt` — константа:
  ```kotlin
  const val VIEW_MODEL_NO_EVENTS_FOREIGN = "NoEventsViewModel: событие Shown(count=5) не типа NoEvents"
  ```
  В `StrataViewModelSpec.kt` — импорты `io.github.nakulov.kotestkit.TestOptions` (первым среди `io.github.nakulov.kotestkit.*`) и `io.github.nakulov.strata.screen.fixture.news.NoActionsRouter` (перед `import io.github.nakulov.strata.screen.fixture.news.TestRouter`); случай — последним в спеке:
  ```kotlin
      shouldThrowWithMessageTest<IllegalStateException>(
          message = VIEW_MODEL_NO_EVENTS_FOREIGN,
          options = TestOptions(name = "экран без событий получил событие View"),
      ) {
          val noEvents = NoEventsViewModel(ScreenTestFeature(initialCount = VIEW_MODEL_INITIAL_COUNT))
          runTest {
              noEvents.connect(
                  handle = SavedStateHandle(),
                  router = NoActionsRouter(navigator, logger),
                  logger = logger,
              )
              noEvents.emit(ScreenTestNews.Shown(count = VIEW_MODEL_FOREIGN_COUNT))
          }
      }
  ```
- [x] 2. Минимальный код: `NoEvents.kt`:
  ```kotlin
  package io.github.nakulov.strata.screen.news

  /**
   * События View экрана, у которого их нет: `eventClass = NoEvents::class`, View получает пустой поток. Событие View
   * другого типа от фичи — та же ошибка, что у экрана с событиями. Значений нет — фича не может отправить `NoEvents`
   * как событие.
   */
  public sealed interface NoEvents : ViewNews
  ```
- [x] 3. Запустить `./gradlew :strata-screen:updateLegacyAbi` — `BUILD SUCCESSFUL`, в дампах появился `NoEvents`
- [x] 4. Запустить `./gradlew :strata-screen:desktopTest --tests '*StrataViewModelSpec*'` — `BUILD SUCCESSFUL`
- [x] 5. Запустить `./gradlew :strata-screen:check` — `BUILD SUCCESSFUL`
- [x] 6. Коммит — тест, код и дампы вместе

### Приёмка
- [x] Запустить `./gradlew build` — `BUILD SUCCESSFUL`
- [x] Что даёт этот PR — проверено: `ViewState`, `ViewActions`, `NoActions`, `NoEvents` есть в дампах `strata-screen/api/*/strata-screen.api`
- [x] Крайние случаи обработаны: Router с `NoActions` пишет предупреждение; чужой `ViewNews` у экрана с `NoEvents` — исключение

## PR 2: сэмплы app-android на контракте View
**Объём:** `sample/app-android` — counter, session, payment; ≈ 15 файлов

Тест для задач 4–6 не применим: у `sample/app-android` нет тестовой цели. Поведение проверяется сборкой (`check`) и вручную на устройстве (раздел «После завершения»); логика задач — копирование полей в маппере.

### Задача 4: счётчик
- Создать: `sample/app-android/src/main/kotlin/io/github/nakulov/strata/sample/app/android/counter/CounterViewState.kt` — состояние View счётчика
- Изменить: `.../counter/CounterActions.kt:3` — `: ViewActions`
- Изменить: `.../counter/CounterViewModel.kt:12,18` — состояние View
- Изменить: `.../counter/CounterView.kt:26,29` — тип состояния
- Изменить: `.../counter/CounterScreen.kt:11,15` — параметры экрана

- [x] 1. Создать `CounterViewState.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.app.android.counter

  import io.github.nakulov.strata.screen.view.ViewState

  data class CounterViewState(
      val count: Int,
      val visibilityLog: List<String>,
  ) : ViewState
  ```
- [x] 2. `CounterActions.kt` — импорт `io.github.nakulov.strata.screen.view.ViewActions`, объявление `interface CounterActions : ViewActions {`.
  `CounterViewModel.kt` — объявление и состояние:
  ```kotlin
  ) : StrataViewModel<CounterViewState, CounterNews.Saved, CounterActions, CounterRouter>(
  ```
  ```kotlin
      override val viewState: StateFlow<CounterViewState> = viewStateOf(feature) { state ->
          CounterViewState(count = state.count, visibilityLog = state.visibilityLog)
      }
  ```
  `CounterView.kt`:
  ```kotlin
  ) : StrataView<CounterViewState, CounterNews.Saved, CounterActions>() {

      @Composable
      override fun Content(state: CounterViewState, actions: CounterActions) {
  ```
  `CounterScreen.kt`:
  ```kotlin
  ) : StrataScreen<CounterViewState, CounterNews.Saved, CounterActions, CounterRouter, CounterViewModel>(
  ```
  ```kotlin
      override val view: StrataView<CounterViewState, CounterNews.Saved, CounterActions> = CounterView(context)
  ```
- [x] 3. Запустить `./gradlew :sample:app-android:check` — `BUILD SUCCESSFUL`
- [x] 4. Коммит

### Задача 5: сессия
- Создать: `sample/app-android/.../session/SessionViewState.kt` — состояние View сессии
- Изменить: `.../session/SessionActions.kt:3` — `: ViewActions`
- Изменить: `.../session/SessionViewModel.kt:17-23` — `NoEvents`, состояние View
- Изменить: `.../session/SessionView.kt:36-39,53` — типы
- Изменить: `sample/app-android/.../MainActivity.kt:9-13,21,50` — параметры Activity

- [x] 1. Создать `SessionViewState.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.app.android.session

  import io.github.nakulov.strata.screen.view.ViewState

  data class SessionViewState(
      val isSignedIn: Boolean,
      val history: List<String>,
      val error: String? = null,
  ) : ViewState
  ```
- [x] 2. `SessionActions.kt` — импорт `io.github.nakulov.strata.screen.view.ViewActions`, объявление `interface SessionActions : ViewActions {`.
  `SessionViewModel.kt` — импорт `io.github.nakulov.strata.screen.news.NoEvents`; объявление и состояние:
  ```kotlin
  ) : StrataViewModel<SessionViewState, NoEvents, SessionActions, SessionRouter>(
      features = listOf(feature),
      eventClass = NoEvents::class,
  ),
  ```
  ```kotlin
      override val viewState: StateFlow<SessionViewState> = viewStateOf(feature) { state ->
          SessionViewState(
              isSignedIn = state.isSignedIn,
              history = state.history,
              error = state.error,
          )
      }
  ```
  `SessionView.kt` — импорт `io.github.nakulov.strata.screen.news.NoEvents`:
  ```kotlin
  ) : StrataView<SessionViewState, NoEvents, SessionActions>() {

      @Composable
      override fun Content(state: SessionViewState, actions: SessionActions) {
  ```
  ```kotlin
      private fun SessionBar(state: SessionViewState, actions: SessionActions) {
  ```
  `MainActivity.kt` — импорт `io.github.nakulov.strata.sample.app.android.session.SessionState` заменить на `io.github.nakulov.strata.sample.app.android.session.SessionViewState` (после `SessionView`), добавить `io.github.nakulov.strata.screen.news.NoEvents` (после `io.github.nakulov.strata.screen.log.StrataScreenLogger`):
  ```kotlin
  class MainActivity : StrataActivity<SessionViewState, NoEvents, SessionActions, SessionRouter, SessionViewModel>(
  ```
  ```kotlin
      override fun createView(holder: NavigationHolder): StrataView<SessionViewState, NoEvents, SessionActions> {
  ```
- [x] 3. Запустить `./gradlew :sample:app-android:check` — `BUILD SUCCESSFUL`
- [x] 4. Коммит

### Задача 6: оплата
- Создать: `sample/app-android/.../payment/PaymentViewState.kt` — состояние View оплаты
- Изменить: `.../payment/PaymentActions.kt:3` — `: ViewActions`
- Изменить: `.../payment/PaymentViewModel.kt:10-16` — `NoEvents`, состояние View
- Изменить: `.../payment/PaymentView.kt:27-37` — типы
- Изменить: `.../payment/PaymentActivity.kt:16,37` — параметры Activity

- [x] 1. Создать `PaymentViewState.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.app.android.payment

  import io.github.nakulov.strata.screen.view.ViewState

  data class PaymentViewState(
      val orderId: Long,
  ) : ViewState
  ```
- [x] 2. `PaymentActions.kt` — импорт `io.github.nakulov.strata.screen.view.ViewActions`, объявление `interface PaymentActions : ViewActions {`.
  `PaymentViewModel.kt` — импорт `io.github.nakulov.strata.screen.news.NoEvents`:
  ```kotlin
  ) : StrataViewModel<PaymentViewState, NoEvents, PaymentActions, PaymentRouter>(
      features = listOf(feature),
      eventClass = NoEvents::class,
  ),
  ```
  ```kotlin
      override val viewState: StateFlow<PaymentViewState> = viewStateOf(feature) { orderId ->
          PaymentViewState(orderId = orderId)
      }
  ```
  `PaymentView.kt` — импорт `io.github.nakulov.strata.screen.news.NoEvents`:
  ```kotlin
  ) : StrataView<PaymentViewState, NoEvents, PaymentActions>() {

      @Composable
      override fun Content(state: PaymentViewState, actions: PaymentActions) {
  ```
  ```kotlin
                  BasicText(text = ORDER_PREFIX + state.orderId)
  ```
  `PaymentActivity.kt` — импорт `io.github.nakulov.strata.screen.news.NoEvents` (после `io.github.nakulov.strata.screen.log.StrataScreenLogger`):
  ```kotlin
  class PaymentActivity : StrataActivity<PaymentViewState, NoEvents, PaymentActions, PaymentRouter, PaymentViewModel>(
  ```
  ```kotlin
      override fun createView(holder: NavigationHolder): StrataView<PaymentViewState, NoEvents, PaymentActions> {
  ```
- [x] 3. Запустить `./gradlew :sample:app-android:check` — `BUILD SUCCESSFUL`
- [x] 4. Коммит

### Приёмка
- [x] Запустить `./gradlew build` — `BUILD SUCCESSFUL`
- [x] Что даёт этот PR — проверено: в `sample/app-android` нет `Nothing::class` и `{ state -> state }`
- [x] Крайние случаи обработаны: `SessionViewState.error = null` — попап не рисуется, как раньше

## PR 3: сэмплы palette, sheet, wizard на контракте View
**Объём:** `sample/palette`, `sample/sheet`, `sample/wizard`; ≈ 16 файлов

Задачи 7–8 — рефакторинг без изменения поведения: тесты прежние (`PaletteScreensSpec`, `PaletteRouterSpec`, `SheetScreensSpec`, `SheetRouterSpec`), проверки не меняются и остаются зелёными.

### Задача 7: палитра
- Создать: `sample/palette/src/commonMain/kotlin/io/github/nakulov/strata/sample/palette/PaletteViewState.kt` — состояние View палитры
- Изменить: `.../palette/PaletteActions.kt:4` — `: ViewActions`
- Изменить: `.../palette/PaletteViewModel.kt:10-16` — `NoEvents`, состояние View
- Изменить: `.../palette/PaletteView.kt:20-23` — типы
- Изменить: `.../palette/PaletteScreen.kt:12,16` — параметры экрана

- [x] 1. Создать `PaletteViewState.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.palette

  import io.github.nakulov.strata.screen.view.ViewState

  // Выбранный цвет; null — не выбран.
  internal data class PaletteViewState(
      val color: String? = null,
  ) : ViewState
  ```
- [x] 2. `PaletteActions.kt` — импорт `io.github.nakulov.strata.screen.view.ViewActions`, объявление `internal interface PaletteActions : ViewActions {`.
  `PaletteViewModel.kt` — импорт `io.github.nakulov.strata.screen.news.NoEvents`:
  ```kotlin
  ) : StrataViewModel<PaletteViewState, NoEvents, PaletteActions, PaletteRouter>(
      features = listOf(feature),
      eventClass = NoEvents::class,
  ),
  ```
  ```kotlin
      override val viewState: StateFlow<PaletteViewState> = viewStateOf(feature) { state ->
          PaletteViewState(color = state.color)
      }
  ```
  `PaletteView.kt` — импорт `io.github.nakulov.strata.screen.news.NoEvents`:
  ```kotlin
  internal class PaletteView : StrataView<PaletteViewState, NoEvents, PaletteActions>() {

      @Composable
      override fun Content(state: PaletteViewState, actions: PaletteActions) {
  ```
  `PaletteScreen.kt` — импорт `io.github.nakulov.strata.screen.news.NoEvents`:
  ```kotlin
  ) : StrataScreen<PaletteViewState, NoEvents, PaletteActions, PaletteRouter, PaletteViewModel>(
  ```
  ```kotlin
      override val view: StrataView<PaletteViewState, NoEvents, PaletteActions> = PaletteView()
  ```
- [x] 3. Запустить `./gradlew :sample:palette:desktopTest` — `BUILD SUCCESSFUL`
- [x] 4. Запустить `./gradlew :sample:palette:check` — `BUILD SUCCESSFUL`
- [x] 5. Коммит

### Задача 8: sheet
- Создать: `sample/sheet/src/commonMain/kotlin/io/github/nakulov/strata/sample/sheet/screen/SheetViewState.kt` — состояние View sheet
- Изменить: `.../screen/SheetActions.kt:3` — `: ViewActions`
- Изменить: `.../screen/SheetViewModel.kt:6,13-19` — `NoEvents`, состояние View
- Изменить: `.../screen/SheetView.kt:9,19-22` — типы
- Изменить: `.../screen/SheetScreen.kt:5,11,15` — параметры экрана

- [x] 1. Создать `SheetViewState.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.sheet.screen

  import io.github.nakulov.strata.screen.view.ViewState

  internal data class SheetViewState(
      val count: Int,
  ) : ViewState
  ```
- [x] 2. `SheetActions.kt` — импорт `io.github.nakulov.strata.screen.view.ViewActions`, объявление `internal interface SheetActions : ViewActions {`.
  `SheetViewModel.kt` — импорт `io.github.nakulov.strata.sample.sheet.feature.SheetState` убрать, добавить `io.github.nakulov.strata.screen.news.NoEvents`:
  ```kotlin
  ) : StrataViewModel<SheetViewState, NoEvents, SheetActions, SheetRouter>(
      features = listOf(feature),
      eventClass = NoEvents::class,
  ),
  ```
  ```kotlin
      override val viewState: StateFlow<SheetViewState> = viewStateOf(feature) { state ->
          SheetViewState(count = state.count)
      }
  ```
  `SheetView.kt` — импорт `io.github.nakulov.strata.sample.sheet.feature.SheetState` убрать, добавить `io.github.nakulov.strata.screen.news.NoEvents`:
  ```kotlin
  internal class SheetView : StrataView<SheetViewState, NoEvents, SheetActions>() {

      @Composable
      override fun Content(state: SheetViewState, actions: SheetActions) {
  ```
  `SheetScreen.kt` — импорт `io.github.nakulov.strata.sample.sheet.feature.SheetState` убрать, добавить `io.github.nakulov.strata.screen.news.NoEvents`:
  ```kotlin
      StrataScreen<SheetViewState, NoEvents, SheetActions, SheetRouter, SheetViewModel>(
  ```
  ```kotlin
      override val view: StrataView<SheetViewState, NoEvents, SheetActions> = SheetView()
  ```
- [x] 3. Запустить `./gradlew :sample:sheet:desktopTest` — `BUILD SUCCESSFUL`
- [x] 4. Запустить `./gradlew :sample:sheet:check` — `BUILD SUCCESSFUL`
- [x] 5. Коммит

### Задача 9: оболочка мастера
- Создать: `sample/wizard/src/commonMain/kotlin/io/github/nakulov/strata/sample/wizard/WizardViewState.kt` — состояние View оболочки
- Изменить: `.../wizard/WizardViewModel.kt` — `NoActions`, `NoEvents`, состояние View
- Изменить: `.../wizard/WizardShellView.kt:17-20` — типы
- Изменить: `.../wizard/WizardShellScreen.kt:10,14` — параметры экрана
- Изменить: `.../wizard/WizardRouter.kt:12` — `Router<WizardNavigation, NoActions>`
- Изменить: `sample/wizard/src/desktopTest/kotlin/io/github/nakulov/strata/sample/wizard/WizardViewModelSpec.kt:33,51` — ожидаемое состояние View

Рефакторинг — как новый код: тест под новую сигнатуру с прежними проверками → код → зелёный.

- [x] 1. Тест: в `WizardViewModelSpec.kt` оба `then`:
  ```kotlin
                  snapshot.viewState shouldBe WizardViewState(marks = 1)
  ```
- [x] 2. Минимальный код: `WizardViewState.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.wizard

  import io.github.nakulov.strata.screen.view.ViewState

  internal data class WizardViewState(
      val marks: Int,
  ) : ViewState
  ```
  `WizardViewModel.kt` целиком:
  ```kotlin
  package io.github.nakulov.strata.sample.wizard

  import io.github.nakulov.strata.core.FeatureHandle
  import io.github.nakulov.strata.screen.news.NoEvents
  import io.github.nakulov.strata.screen.view.NoActions
  import io.github.nakulov.strata.screen.viewmodel.StrataViewModel
  import io.github.nakulov.strata.screen.viewmodel.viewStateOf
  import kotlinx.coroutines.flow.StateFlow

  // ViewModel оболочки мастера в хранилище записи-контейнера: держит общую фичу, шаги берут её как FeatureHandle.
  internal class WizardViewModel(
      private val feature: WizardFeature,
  ) : StrataViewModel<WizardViewState, NoEvents, NoActions, WizardRouter>(
      features = listOf(feature),
      eventClass = NoEvents::class,
  ) {

      override val viewState: StateFlow<WizardViewState> = viewStateOf(feature) { state ->
          WizardViewState(marks = state.marks)
      }

      // Своих действий у оболочки нет: шаги работают с фичей через handle.
      override val actions: NoActions = NoActions

      val handle: FeatureHandle<WizardAction, WizardState>
          get() = feature
  }
  ```
  `WizardShellView.kt` — импорты `io.github.nakulov.strata.screen.news.NoEvents`, `io.github.nakulov.strata.screen.view.NoActions` (перед `StrataView`):
  ```kotlin
  internal class WizardShellView : StrataView<WizardViewState, NoEvents, NoActions>() {

      @Composable
      override fun Content(state: WizardViewState, actions: NoActions) {
  ```
  `WizardShellScreen.kt` — импорты `io.github.nakulov.strata.screen.news.NoEvents`, `io.github.nakulov.strata.screen.view.NoActions`:
  ```kotlin
      StrataScreen<WizardViewState, NoEvents, NoActions, WizardRouter, WizardViewModel>(
  ```
  ```kotlin
      override val view: StrataView<WizardViewState, NoEvents, NoActions> = WizardShellView()
  ```
  `WizardRouter.kt` — импорт `io.github.nakulov.strata.screen.view.NoActions`:
  ```kotlin
  ) : Router<WizardNavigation, NoActions>(
  ```
- [x] 3. Запустить `./gradlew :sample:wizard:desktopTest --tests '*WizardViewModelSpec*'` — `BUILD SUCCESSFUL`
- [x] 4. Запустить `./gradlew :sample:wizard:check` — `BUILD SUCCESSFUL`
- [x] 5. Коммит — тест и код вместе

### Приёмка
- [ ] Запустить `./gradlew build` — `BUILD SUCCESSFUL`
- [ ] Что даёт этот PR — проверено: в `sample/palette`, `sample/sheet`, `sample/wizard` нет `Nothing::class`, `Unit` как действий и `{ state -> state }`
- [ ] Крайние случаи обработаны: палитра без выбранного цвета показывает «нет», как раньше (`PaletteScreensSpec`)

## PR 4: фикстуры тестов на контракте View
**Объём:** фикстуры и спеки `strata-screen`, `strata-screen-test`; ≈ 13 файлов

Задачи 10–12 — рефакторинг без изменения поведения: тесты под новую сигнатуру, проверки прежние.

### Задача 10: фикстура экрана `strata-screen`
- Изменить: `strata-screen/src/commonTest/kotlin/io/github/nakulov/strata/screen/fixture/viewmodel/ScreenTestActions.kt:5` — `: ViewActions`
- Изменить: `.../fixture/viewmodel/TestViewModel.kt:16,22,32` — состояние View через `viewStateOf`
- Изменить: `.../fixture/view/TestView.kt:16-24` — тип состояния
- Изменить: `.../fixture/view/TestScreen.kt:19,23` — параметры экрана
- Изменить: `strata-screen/src/desktopTest/kotlin/io/github/nakulov/strata/screen/view/StrataViewSpec.kt:39` — состояние View фикстуры

- [ ] 1. Тест: `StrataViewSpec.kt` — импорт `io.github.nakulov.strata.screen.fixture.viewmodel.TestViewState` (после `ScreenTestEvents`), строка 39:
  ```kotlin
          val viewState = MutableStateFlow(TestViewState(count = VIEW_SHOWN_COUNT))
  ```
- [ ] 2. Минимальный код: `ScreenTestActions.kt`:
  ```kotlin
  package io.github.nakulov.strata.screen.fixture.viewmodel

  import io.github.nakulov.strata.screen.fixture.feature.ScreenTestNews
  import io.github.nakulov.strata.screen.view.ViewActions

  interface ScreenTestActions : ViewActions {

      fun emit(news: ScreenTestNews)
  }
  ```
  `TestViewModel.kt` целиком:
  ```kotlin
  package io.github.nakulov.strata.screen.fixture.viewmodel

  import io.github.nakulov.strata.core.accept
  import io.github.nakulov.strata.screen.fixture.feature.ScreenTestAction
  import io.github.nakulov.strata.screen.fixture.feature.ScreenTestFeature
  import io.github.nakulov.strata.screen.fixture.feature.ScreenTestNews
  import io.github.nakulov.strata.screen.fixture.news.TestRouter
  import io.github.nakulov.strata.screen.viewmodel.StrataViewModel
  import io.github.nakulov.strata.screen.viewmodel.VisibilityReason
  import io.github.nakulov.strata.screen.viewmodel.viewStateOf
  import kotlinx.coroutines.flow.StateFlow

  class TestViewModel(
      private val feature: ScreenTestFeature,
      private val screenEvents: ScreenTestEvents,
      private val newsOnHidden: ScreenTestNews? = null,
  ) : StrataViewModel<TestViewState, ScreenTestNews.Shown, ScreenTestActions, TestRouter>(
      features = listOf(feature),
      eventClass = ScreenTestNews.Shown::class,
  ),
      ScreenTestActions {

      override val viewState: StateFlow<TestViewState> = viewStateOf(feature) { count -> TestViewState(count = count) }

      override val actions: ScreenTestActions
          get() = this

      override fun emit(news: ScreenTestNews) {
          feature.accept(ScreenTestAction.Emit(news))
      }

      override fun onCreate() {
          val state = viewState.value
          screenEvents.onCreate(count = state.count)
      }

      override fun onVisible(reason: VisibilityReason) {
          screenEvents.onVisible(reason)
      }

      // newsOnHidden — News, которую фича выпускает, пока экран скрыт: событие View должно дождаться возврата.
      override fun onHidden(reason: VisibilityReason) {
          screenEvents.onHidden(reason)
          newsOnHidden?.let { news -> emit(news) }
      }
  }
  ```
  `TestView.kt` — импорт `io.github.nakulov.strata.screen.fixture.viewmodel.TestViewState`:
  ```kotlin
  ) : StrataView<TestViewState, ScreenTestNews.Shown, ScreenTestActions>() {

      @Composable
      override fun Content(state: TestViewState, actions: ScreenTestActions) {
          Column {
              BasicText(text = SCREEN_COUNT_PREFIX + state.count)
              BasicText(
                  text = SCREEN_SHOW_LABEL,
                  modifier = Modifier.clickable { actions.emit(ScreenTestNews.Shown(count = state.count)) },
              )
  ```
  `TestScreen.kt` — импорт `io.github.nakulov.strata.screen.fixture.viewmodel.TestViewState`:
  ```kotlin
  ) : StrataScreen<TestViewState, ScreenTestNews.Shown, ScreenTestActions, TestRouter, TestViewModel>(
  ```
  ```kotlin
      override val view: StrataView<TestViewState, ScreenTestNews.Shown, ScreenTestActions> = TestView(events)
  ```
- [ ] 3. Запустить `./gradlew :strata-screen:desktopTest` — `BUILD SUCCESSFUL` (`StrataViewSpec`, `StrataScreenSpec`, `StrataViewModelSpec` зелёные)
- [ ] 4. Запустить `./gradlew :strata-screen:check` — `BUILD SUCCESSFUL` (`ActivityConnectionSpec` в host-тестах Android зелёный)
- [ ] 5. Коммит — тест и код вместе

Если `StrataScreenSpec` упадёт на `onCreate(count = …)` после восстановления (`viewState.value` отстаёт от фичи) — ⚠️ и вопрос пользователю, а не замена на `feature.state.value` молча.

### Задача 11: фикстура `viewStateOf`
- Создать: `strata-screen/src/desktopTest/kotlin/io/github/nakulov/strata/screen/viewmodel/ArityViewState.kt` — состояние View спеки `viewStateOf`
- Изменить: `.../viewmodel/ArityViewModel.kt` — состояние View вместо строки
- Изменить: `.../viewmodel/ViewStateOfSpec.kt:66-73,89` — ожидаемое состояние View

- [ ] 1. Тест: `ViewStateOfSpec.kt` — случаи:
  ```kotlin
      withGivens(
          nameFn = { case -> "состояние ${case.arg1}" },
          case(arg1 = ArityViewState(values = ARITY_STATE_1), arg2 = viewModel.viewState),
          case(arg1 = ArityViewState(values = ARITY_STATE_2), arg2 = viewModel.two),
          case(arg1 = ArityViewState(values = ARITY_STATE_3), arg2 = viewModel.three),
          case(arg1 = ArityViewState(values = ARITY_STATE_4), arg2 = viewModel.four),
          case(arg1 = ArityViewState(values = ARITY_STATE_5), arg2 = viewModel.five),
          case(arg1 = ArityViewState(values = ARITY_STATE_6), arg2 = viewModel.six),
          case(arg1 = ArityViewState(values = ARITY_STATE_7), arg2 = viewModel.seven),
          case(arg1 = ArityViewState(values = ARITY_STATE_8), arg2 = viewModel.eight),
      ) { expected, viewState ->
  ```
  и проверка последней фичи:
  ```kotlin
                  viewModel.eight
                      .value shouldBe ArityViewState(values = ARITY_CHANGED_STATE)
  ```
- [ ] 2. Минимальный код: `ArityViewState.kt`:
  ```kotlin
  package io.github.nakulov.strata.screen.viewmodel

  import io.github.nakulov.strata.screen.view.ViewState

  // Значения фич по порядку одной строкой: проверяет и значения, и их места.
  data class ArityViewState(
      val values: String,
  ) : ViewState
  ```
  `ArityViewModel.kt` — объявление и все состояния:
  ```kotlin
  ) : StrataViewModel<ArityViewState, ScreenTestNews.Shown, ScreenTestActions, TestRouter>(
  ```
  ```kotlin
      override val viewState: StateFlow<ArityViewState> = viewStateOf(feature1) { value1 ->
          ArityViewState(values = "$value1")
      }
      val two: StateFlow<ArityViewState> = viewStateOf(feature1, feature2) { value1, value2 ->
          ArityViewState(values = "$value1$value2")
      }
      val three: StateFlow<ArityViewState> = viewStateOf(
          feature1,
          feature2,
          feature3,
      ) { value1, value2, value3 -> ArityViewState(values = "$value1$value2$value3") }
      val four: StateFlow<ArityViewState> = viewStateOf(
          feature1,
          feature2,
          feature3,
          feature4,
      ) { value1, value2, value3, value4 -> ArityViewState(values = "$value1$value2$value3$value4") }
      val five: StateFlow<ArityViewState> = viewStateOf(
          feature1,
          feature2,
          feature3,
          feature4,
          feature5,
      ) { value1, value2, value3, value4, value5 -> ArityViewState(values = "$value1$value2$value3$value4$value5") }
      val six: StateFlow<ArityViewState> = viewStateOf(
          feature1,
          feature2,
          feature3,
          feature4,
          feature5,
          feature6,
      ) { value1, value2, value3, value4, value5, value6 ->
          ArityViewState(values = "$value1$value2$value3$value4$value5$value6")
      }
      val seven: StateFlow<ArityViewState> = viewStateOf(
          feature1,
          feature2,
          feature3,
          feature4,
          feature5,
          feature6,
          feature7,
      ) { value1, value2, value3, value4, value5, value6, value7 ->
          ArityViewState(values = "$value1$value2$value3$value4$value5$value6$value7")
      }
      val eight: StateFlow<ArityViewState> = viewStateOf(
          feature1,
          feature2,
          feature3,
          feature4,
          feature5,
          feature6,
          feature7,
          feature8,
      ) { value1, value2, value3, value4, value5, value6, value7, value8 ->
          ArityViewState(values = "$value1$value2$value3$value4$value5$value6$value7$value8")
      }
  ```
  Комментарий над классом: «состояние View — строка из значений фич» → «состояние View — значения фич по порядку одной строкой».
- [ ] 3. Запустить `./gradlew :strata-screen:desktopTest --tests '*ViewStateOfSpec*'` — `BUILD SUCCESSFUL`
- [ ] 4. Запустить `./gradlew :strata-screen:check` — `BUILD SUCCESSFUL`
- [ ] 5. Коммит — тест и код вместе

### Задача 12: фикстура `strata-screen-test`
- Создать: `strata-screen-test/src/desktopTest/kotlin/io/github/nakulov/strata/screen/test/fixture/viewmodel/SampleActions.kt` — действия фикстуры
- Создать: `.../fixture/viewmodel/SampleViewState.kt` — состояние View фикстуры
- Изменить: `.../fixture/viewmodel/SampleViewModel.kt` — свои действия, состояние View
- Изменить: `.../fixture/viewmodel/SampleRouter.kt:11` — `Router<SampleNavigation, SampleActions>`
- Изменить: `strata-screen-test/src/desktopTest/kotlin/io/github/nakulov/strata/screen/test/ScreenTestSpecData.kt` — ожидаемые снимки

- [ ] 1. Тест: `ScreenTestSpecData.kt` целиком:
  ```kotlin
  package io.github.nakulov.strata.screen.test

  import io.github.nakulov.strata.screen.test.fixture.feature.SampleNews
  import io.github.nakulov.strata.screen.test.fixture.viewmodel.SampleViewState

  const val SAMPLE_INITIAL_COUNT = 0
  const val SAMPLE_COUNT = 5
  const val SAMPLE_SCENARIO_FAILED = "Сценарий упал"

  fun makeShownSnapshot(): ScreenSnapshot<SampleViewState, SampleNews.Shown> {
      return ScreenSnapshot(
          viewState = SampleViewState(count = SAMPLE_COUNT),
          events = listOf(SampleNews.Shown(count = SAMPLE_COUNT)),
      )
  }

  fun makeRestoredSnapshot(): ScreenSnapshot<SampleViewState, SampleNews.Shown> {
      return ScreenSnapshot(viewState = SampleViewState(count = SAMPLE_COUNT), events = emptyList())
  }
  ```
- [ ] 2. Минимальный код: `SampleViewState.kt`:
  ```kotlin
  package io.github.nakulov.strata.screen.test.fixture.viewmodel

  import io.github.nakulov.strata.screen.view.ViewState

  data class SampleViewState(
      val count: Int,
  ) : ViewState
  ```
  `SampleActions.kt`:
  ```kotlin
  package io.github.nakulov.strata.screen.test.fixture.viewmodel

  import io.github.nakulov.strata.screen.test.fixture.feature.SampleNews
  import io.github.nakulov.strata.screen.view.ViewActions

  interface SampleActions : ViewActions {

      fun count(value: Int)

      fun emit(news: SampleNews)
  }
  ```
  `SampleViewModel.kt` целиком:
  ```kotlin
  package io.github.nakulov.strata.screen.test.fixture.viewmodel

  import io.github.nakulov.strata.core.accept
  import io.github.nakulov.strata.screen.test.fixture.feature.SampleAction
  import io.github.nakulov.strata.screen.test.fixture.feature.SampleFeature
  import io.github.nakulov.strata.screen.test.fixture.feature.SampleNews
  import io.github.nakulov.strata.screen.viewmodel.StrataViewModel
  import io.github.nakulov.strata.screen.viewmodel.VisibilityReason
  import io.github.nakulov.strata.screen.viewmodel.viewStateOf
  import kotlinx.coroutines.flow.StateFlow

  class SampleViewModel(
      private val feature: SampleFeature,
      private val screenEvents: SampleEvents,
  ) : StrataViewModel<SampleViewState, SampleNews.Shown, SampleActions, SampleRouter>(
      features = listOf(feature),
      eventClass = SampleNews.Shown::class,
  ),
      SampleActions {

      override val actions: SampleActions
          get() = this

      override val viewState: StateFlow<SampleViewState> = viewStateOf(feature) { count ->
          SampleViewState(count = count)
      }

      override fun count(value: Int) {
          feature.accept(SampleAction.Count(value))
      }

      override fun emit(news: SampleNews) {
          feature.accept(SampleAction.Emit(news))
      }

      override fun onCreate() {
          val state = viewState.value
          screenEvents.onCreate(count = state.count)
      }

      override fun onVisible(reason: VisibilityReason) {
          screenEvents.onVisible(reason)
      }

      override fun onHidden(reason: VisibilityReason) {
          screenEvents.onHidden(reason)
      }
  }
  ```
  `SampleRouter.kt`:
  ```kotlin
  ) : Router<SampleNavigation, SampleActions>(
  ```
- [ ] 3. Запустить `./gradlew :strata-screen-test:desktopTest --tests '*ScreenTestSpec*'` — `BUILD SUCCESSFUL`
- [ ] 4. Запустить `./gradlew :strata-screen-test:check` — `BUILD SUCCESSFUL`
- [ ] 5. Коммит — тест и код вместе

### Приёмка
- [ ] Запустить `./gradlew build` — `BUILD SUCCESSFUL`
- [ ] Что даёт этот PR — проверено: ни одна фикстура не подставляет `Int`/`String` как состояние и ViewModel как свои действия
- [ ] Крайние случаи обработаны: восстановление после убийства процесса (`StrataViewModelSpec`, `ScreenTestSpec` «убийство процесса») зелёное

## PR 5: компилятор проверяет контракт экрана
**Объём:** границы в `strata-screen` и `strata-screen-test`, дампы API, README; ≈ 14 файлов

Тест для задачи 13 не применим: границы проверяет компилятор, а тестов «не компилируется» в проекте нет (решение груминга). Проверка — сборка всех модулей и сэмплов на новых границах.

### Задача 13: границы в `strata-screen` и `strata-screen-test`
Один коммит на оба модуля: после границ в `strata-screen` модуль `strata-screen-test` не компилируется, пока у `ScreenTestScope` и `runScreenTest` нет тех же границ, — промежуточный коммит был бы красным.

- Изменить: `strata-screen/src/commonMain/kotlin/io/github/nakulov/strata/screen/viewmodel/StrataViewModel.kt:24-46,103` — границы, KDoc
- Изменить: `strata-screen/src/commonMain/kotlin/io/github/nakulov/strata/screen/viewmodel/ViewStateOf.kt` — `VS : ViewState` у 8 перегрузок
- Изменить: `strata-screen/src/commonMain/kotlin/io/github/nakulov/strata/screen/view/StrataView.kt:24` — границы
- Изменить: `strata-screen/src/commonMain/kotlin/io/github/nakulov/strata/screen/host/StrataScreen.kt:32-38` — границы
- Изменить: `strata-screen/src/androidMain/kotlin/io/github/nakulov/strata/screen/host/StrataActivity.kt:30-36` — границы
- Изменить: `strata-screen/src/androidMain/kotlin/io/github/nakulov/strata/screen/host/ActivityConnection.kt:16` — граница `ACTIONS`
- Изменить: дампы API `strata-screen`
- Изменить: `strata-screen-test/src/commonMain/kotlin/io/github/nakulov/strata/screen/test/ScreenSnapshot.kt` — границы
- Изменить: `strata-screen-test/src/commonMain/kotlin/io/github/nakulov/strata/screen/test/RunScreenTest.kt:33-39` — границы
- Изменить: `strata-screen-test/src/commonMain/kotlin/io/github/nakulov/strata/screen/test/ScreenTestScope.kt:23-29` — границы
- Изменить: `strata-screen-test/api/android/strata-screen-test.api`, `strata-screen-test/api/desktop/strata-screen-test.api` — дампы

- [ ] 1. `StrataViewModel.kt` — импорты `io.github.nakulov.strata.screen.view.ViewActions`, `io.github.nakulov.strata.screen.view.ViewState` (после `io.github.nakulov.strata.screen.saving.FeatureStorage`). KDoc класса, предложение про события:
  ```kotlin
   * каждом показе и скрытии экрана. [eventClass] — тип событий View: `SearchEvent::class`, без событий —
   * `NoEvents::class`. Действия экрана — [actions]. Методы жизненного цикла вызывает только хост экрана.
  ```
  Объявление:
  ```kotlin
  public abstract class StrataViewModel<
      STATE : ViewState,
      EVENT : ViewNews,
      ACTIONS : ViewActions,
      ROUTER : Router<*, ACTIONS>,
      >(
      private val features: List<Feature<*, *, *, *>>,
      private val eventClass: KClass<EVENT>,
  ) : ViewModel() {

      /** Состояние View — всегда своё, из состояний фич: `viewStateOf(feature) { state -> mapper.map(state) }`. */
      public abstract val viewState: StateFlow<STATE>

      /**
       * Действия экрана: View вызывает их, Router передаёт в них результат экрана сверху. Обычно ViewModel
       * реализует [ACTIONS] сама — `override val actions: SearchActions get() = this`; экран без действий —
       * `override val actions: NoActions = NoActions`.
       */
      public abstract val actions: ACTIONS
  ```
  `createViewState`:
  ```kotlin
      internal fun <VS : ViewState> createViewState(source: StateSource<VS>): StateFlow<VS> {
  ```
- [ ] 2. `ViewStateOf.kt` — импорт `io.github.nakulov.strata.screen.view.ViewState` (после `io.github.nakulov.strata.core.Feature`); сигнатуры 8 перегрузок:
  ```kotlin
  public fun <S1, VS : ViewState> StrataViewModel<*, *, *, *>.viewStateOf(
  public fun <S1, S2, VS : ViewState> StrataViewModel<*, *, *, *>.viewStateOf(
  public fun <S1, S2, S3, VS : ViewState> StrataViewModel<*, *, *, *>.viewStateOf(
  public fun <S1, S2, S3, S4, VS : ViewState> StrataViewModel<*, *, *, *>.viewStateOf(
  public fun <S1, S2, S3, S4, S5, VS : ViewState> StrataViewModel<*, *, *, *>.viewStateOf(
  public fun <S1, S2, S3, S4, S5, S6, VS : ViewState> StrataViewModel<*, *, *, *>.viewStateOf(
  public fun <S1, S2, S3, S4, S5, S6, S7, VS : ViewState> StrataViewModel<*, *, *, *>.viewStateOf(
  public fun <S1, S2, S3, S4, S5, S6, S7, S8, VS : ViewState> StrataViewModel<*, *, *, *>.viewStateOf(
  ```
- [ ] 3. `StrataView.kt:24`:
  ```kotlin
  public abstract class StrataView<STATE : ViewState, EVENT : ViewNews, ACTIONS : ViewActions> {
  ```
- [ ] 4. `StrataScreen.kt` — импорты `io.github.nakulov.strata.screen.view.ViewActions`, `io.github.nakulov.strata.screen.view.ViewState` (после `io.github.nakulov.strata.screen.view.StrataView`):
  ```kotlin
  public abstract class StrataScreen<
      STATE : ViewState,
      EVENT : ViewNews,
      ACTIONS : ViewActions,
      ROUTER : Router<*, ACTIONS>,
      VM : StrataViewModel<STATE, EVENT, ACTIONS, ROUTER>,
      >(
  ```
- [ ] 5. `StrataActivity.kt` — те же импорты после `io.github.nakulov.strata.screen.view.StrataView`:
  ```kotlin
  public abstract class StrataActivity<
      STATE : ViewState,
      EVENT : ViewNews,
      ACTIONS : ViewActions,
      ROUTER : Router<*, ACTIONS>,
      VM : StrataViewModel<STATE, EVENT, ACTIONS, ROUTER>,
      >(
  ```
- [ ] 6. `ActivityConnection.kt` — импорт `io.github.nakulov.strata.screen.view.ViewActions` (после `io.github.nakulov.strata.screen.news.Router`):
  ```kotlin
      fun <ACTIONS : ViewActions, ROUTER : Router<*, ACTIONS>> connect(
  ```
- [ ] 7. `ScreenSnapshot.kt` целиком:
  ```kotlin
  package io.github.nakulov.strata.screen.test

  import io.github.nakulov.strata.screen.news.ViewNews
  import io.github.nakulov.strata.screen.view.ViewState

  /** Что видит View в конце сценария `runScreenTest`: состояние и события по порядку с начала сценария. */
  public data class ScreenSnapshot<STATE : ViewState, EVENT : ViewNews>(
      public val viewState: STATE,
      public val events: List<EVENT>,
  )
  ```
- [ ] 8. `RunScreenTest.kt` — импорты `io.github.nakulov.strata.screen.view.ViewActions`, `io.github.nakulov.strata.screen.view.ViewState` (после `io.github.nakulov.strata.screen.news.ViewNews`):
  ```kotlin
  public fun <
      STATE : ViewState,
      EVENT : ViewNews,
      ACTIONS : ViewActions,
      ROUTER : Router<*, ACTIONS>,
      VM : StrataViewModel<STATE, EVENT, ACTIONS, ROUTER>,
      > runScreenTest(
  ```
- [ ] 9. `ScreenTestScope.kt` — те же импорты после `io.github.nakulov.strata.screen.news.ViewNews`:
  ```kotlin
  public class ScreenTestScope<
      STATE : ViewState,
      EVENT : ViewNews,
      ACTIONS : ViewActions,
      ROUTER : Router<*, ACTIONS>,
      VM : StrataViewModel<STATE, EVENT, ACTIONS, ROUTER>,
      >
  ```
- [ ] 10. Запустить `./gradlew :strata-screen:updateLegacyAbi :strata-screen-test:updateLegacyAbi` — `BUILD SUCCESSFUL`, в дампах обоих модулей границы `ViewState`/`ViewActions`
- [ ] 11. Запустить `./gradlew :strata-screen:check :strata-screen-test:check` — `BUILD SUCCESSFUL`
- [ ] 12. Коммит — код обоих модулей и дампы вместе

### Задача 14: README `strata-screen`
- Изменить: `strata-screen/README.md:39-40` — действия и `viewStateOf`
- Изменить: `strata-screen/README.md:53` — новый раздел «Контракт View» перед «## News»
- Изменить: `strata-screen/README.md:167,186` — пример `MainActivity`

Тест: не применим — документация.

- [ ] 1. Строки 39–40:
  ```markdown
  - `actions` — действия экрана, которые вызывает View и в которые Router передаёт результат экрана сверху; тип — `ACTIONS` ViewModel. Обычно ViewModel реализует их сама: `override val actions get() = this`. Экран без действий — `override val actions: NoActions = NoActions`, Router — `Router<NAV, NoActions>`.
  - `viewStateOf(f1, …, f8) { s1, …, s8 -> … }` — состояние View из состояний фич. Преобразование пишется всегда: состояние фичи во View не уходит.
  ```
- [ ] 2. После строки 53 (абзац про `@StrataScreenHostApi`), перед `## News`:
  ```markdown
  ## Контракт View

  Параметры экрана ограничены маркерами — контракт экрана проверяет компилятор:
  - `STATE : ViewState` — своё состояние View экрана (`SearchViewState`), а не состояние фичи и не `Int`/`Long`. Фича
    маркер не реализует и от `strata-screen` не зависит.
  - `ACTIONS : ViewActions` — свой интерфейс действий (`SearchActions`), а не сама ViewModel: View видит только
    действия. Экран без действий — `NoActions`.
  - `EVENT : ViewNews` — свой тип событий View. Экран без событий — `NoEvents`, `eventClass = NoEvents::class`.
  ```
- [ ] 3. Пример `MainActivity`, строки 167 и 186:
  ```kotlin
  class MainActivity : StrataActivity<SessionViewState, NoEvents, SessionActions, SessionRouter, SessionViewModel>(
  ```
  ```kotlin
      override fun createView(holder: NavigationHolder): StrataView<SessionViewState, NoEvents, SessionActions> {
  ```
- [ ] 4. Коммит

### Приёмка
- [ ] Запустить `./gradlew build` — `BUILD SUCCESSFUL`
- [ ] Запустить `! grep -rnE 'eventClass = Nothing::class|actions: Unit|Router<[A-Za-z]+, Unit>|\{ state -> state \}' --include=*.kt strata-screen strata-screen-test sample` — вывода нет, код выхода 0
- [ ] Что даёт этот PR — проверено: `StrataViewModel<Int, …>` и `StrataView<…, Unit>` не компилируются (видно по границам в дампах `strata-screen/api/*/strata-screen.api`)
- [ ] Крайние случаи обработаны: `Router` без границы — не трогали (`git diff` по `Router.kt` пуст)
- [ ] Последний блок: критерии цели из «Обзора» — по пунктам
- [ ] Документация: `strata-screen/README.md` — раздел «Контракт View»

## Открыто
- Нет.

## После завершения
- Ручная проверка: собрать `sample:app-android`, на устройстве открыть счётчик (плюс один, тост «Показать тост», выбор в диалоге), войти и выйти в сессии, показать и закрыть ошибку, оплатить заказ и отменить оплату — всё работает как до изменений, журнал видимости пишется.
