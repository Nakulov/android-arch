# Контейнер — экран на Strata

**Цель:** дать контейнеру (вкладки, мастер) свой базовый экран в `strata-screen` и перевести на него примеры `wizard` и `tabs`.
**Архитектура:** `StrataContainerScreen` и `StrataContainerView` повторяют `StrataScreen` и `StrataView`, но получают `ContainerScope` параметром. Общая часть двух хостов — внутренний код `strata-screen`. В `tabs` у оболочки, страницы и заметки — своя фича, Router и View; переходы — только через News.
**Стек:** Kotlin Multiplatform, Compose Multiplatform, Navigation 3, Strata MVI, Kotest (`BehaviorSpec`) + KotestKit, MockK.

---

## Ограничения
- Публичный API `StrataScreen`, `StrataView`, `StrataViewModel`, `Router` не меняется: в дампах `strata-screen.api` только добавленные строки.
- Конструктор `ContainerScope` остаётся `internal`: область создаёт только хост.
- Имена в `@SerialName` прежние (`tabs`, `tabs_page`, `tabs_note`): они попадают в сохранённое дерево.
- #164 (лишний `onHidden` контейнера при смене вкладки) не чиним — отдельная задача.
- Порог покрытия не снижается ни в одном модуле (KT-TEST-7).
<!-- Упёрся в ограничение — остановись, новый круг обсуждения с пользователем. -->

## Обзор
- Что реализуется: экран контейнера в `strata-screen`, его документация, перевод оболочки мастера и всего примера вкладок.
- Какую проблему решает, что даёт: `TabsShell`, `TabPage`, `NoteDialog` сами вызывают `Navigator`, а README учит этому как норме. После задачи у контейнера есть готовый экран, а пример показывает один путь: действие → фича → News → Router.
- Как встраивается: `container { _, scope -> screen.Content(scope) }` — рядом с обычным `screen { … }`.
- Критерии цели:
  - прежние сценарии `TabsScreensSpec` (6) и тесты `wizard` зелёные без изменения ожиданий;
  - новые тесты зелёные: экран контейнера, три фичи, три Router, `PageSaver`, JSON маршрутов, панель, подсветка после «назад» и после восстановления;
  - в `sample/tabs` `Navigator` вызывают только Router-ы.

## Контекст
- Задействованные файлы:
  - `strata-screen/src/commonMain/kotlin/io/github/nakulov/strata/screen/host/StrataScreen.kt` — хост экрана, из него выносится общая часть
  - `strata-screen/src/commonMain/kotlin/io/github/nakulov/strata/screen/view/StrataView.kt` — показ событий, выносится в `EventsEffect`
  - `strata-navigation/src/commonMain/kotlin/io/github/nakulov/strata/navigation/screen/ContainerScope.kt` — область контейнера, меняется только KDoc
  - `sample/wizard/src/commonMain/kotlin/io/github/nakulov/strata/sample/wizard/shell/` — оболочка мастера
  - `sample/tabs/src/commonMain/kotlin/io/github/nakulov/strata/sample/tabs/` — пример вкладок
- Паттерны: экран, фича, Router и их спеки — как в `sample/counter/src/commonMain/kotlin/io/github/nakulov/strata/sample/counter/picker/`.
- Зависимости: `sample/tabs` получает `strata-core`, `strata-screen`, в тестах — `strata-core-test`, `kotestkit.serialization`, `kotlinx.serialization.json`, `kotlinx.coroutines.test`. Все уже есть в каталоге версий.
- Подходы: из груминга — по пунктам.
- Код плана собран и проверен прототипом во временном клоне: все `check` из приёмок зелёные.

Короткие пути в плане:
- `<screen>` = `strata-screen/src/commonMain/kotlin/io/github/nakulov/strata/screen`
- `<screenCommonTest>` = `strata-screen/src/commonTest/kotlin/io/github/nakulov/strata/screen`
- `<screenDesktopTest>` = `strata-screen/src/desktopTest/kotlin/io/github/nakulov/strata/screen`
- `<wizard>` = `sample/wizard/src/commonMain/kotlin/io/github/nakulov/strata/sample/wizard`
- `<tabs>` = `sample/tabs/src/commonMain/kotlin/io/github/nakulov/strata/sample/tabs`
- `<tabsTest>` = `sample/tabs/src/desktopTest/kotlin/io/github/nakulov/strata/sample/tabs`

## Структура файлов
Карта пакетов `sample/tabs` (корень `io.github.nakulov.strata.sample.tabs`):
- `shell` — экран-контейнер с панелью вкладок
- `shell.feature.tabs`, `.model` — фича выбора вкладки и её данные
- `shell.router` — переходы оболочки и её маршрут
- `shell.view`, `.model` — вёрстка оболочки и её состояние
- `shell.viewmodel` — ViewModel оболочки
- `page` — экран страницы; `page.feature.page`, `.model`, `.saving`, `page.router`, `page.view`, `.model`, `page.viewmodel` — те же роли, `saving` — сохранение счёта
- `note` — экран заметки; `note.feature.note`, `.model`, `note.router`, `note.view`, `.model`, `note.viewmodel` — те же роли
- Источник структуры: `docs/project/screen-layout.md` (SCREEN-2…7)

Зависимости: `shell/` не зависит от `page/` и `note/`; `page/` зависит только от `note/router`; связывает всё `createTabsScreens()`.

Экран контейнера (PR 1):
- Создать: `<screen>/host/RememberConnectedViewModel.kt` — общая часть хостов; вход: `rememberConnectedViewModel(viewModelClass, viewModelSupplier, routerFunction): VM`
- Создать: `<screen>/host/StrataContainerScreen.kt` — экран контейнера; вход: `Content(scope: ContainerScope)`
- Создать: `<screen>/view/EventsEffect.kt` — показ событий View; вход: `EventsEffect(events, eventConsumer)`
- Создать: `<screen>/view/StrataContainerView.kt` — View контейнера; вход: `Content(scope, state, actions)`
- Изменить: `<screen>/host/StrataScreen.kt`, `<screen>/view/StrataView.kt` — берут общую часть
- Изменить: `<screen>/viewmodel/RequireViewModel.kt:9`, `<screen>/viewmodel/StrataScreenHostApi.kt` — называют экран контейнера
- Создать: `<screenDesktopTest>/host/StrataContainerScreenSpec.kt`, `StrataContainerScreenSpecData.kt` — сценарии экрана контейнера
- Создать: `<screenCommonTest>/fixture/view/TestContainerScreen.kt`, `TestContainerView.kt` — экран и View для сценариев
- Изменить: `<screenCommonTest>/fixture/view/ScreenTestRoute.kt`, `TestViewTexts.kt`, `<screenCommonTest>/viewmodel/RequireViewModelSpecData.kt` — маршруты, надписи, ожидаемое сообщение
- Изменить (порождённые): `strata-screen/api/android/strata-screen.api`, `strata-screen/api/desktop/strata-screen.api`
- Изменить: `strata-screen/README.md`, `strata-navigation/README.md`, `strata-navigation/src/commonMain/kotlin/io/github/nakulov/strata/navigation/screen/ContainerScope.kt` — документация

Мастер (PR 2):
- Изменить: `<wizard>/WizardScreens.kt`, `<wizard>/shell/WizardShellScreen.kt`, `<wizard>/shell/view/WizardShellView.kt` — оболочка на экране контейнера
- Удалить: `<wizard>/shell/WizardShell.kt`
- Изменить: `sample/wizard/build.gradle.kts:31` — порог покрытия по замеру
- Изменить: `docs/project/screen-layout.md:77` — SCREEN-2 без composable-оболочки

Маршруты вкладок (PR 3):
- Создать: `<tabs>/shell/router/TabsRoute.kt`, `<tabs>/page/router/PageRoute.kt`, `<tabs>/note/router/NoteRoute.kt` — маршрут каждого экрана
- Удалить: `<tabs>/TabsRoute.kt`
- Изменить: `<tabs>/TabsShell.kt`, `TabPage.kt`, `TabsScreens.kt`, оба `DemoScreens.kt`, `sample/tabs/build.gradle.kts`
- Изменить: `<tabsTest>/TabsScreensSpec.kt` — новое имя маршрута; `TabsScreensSpecData.kt` — общие данные спек маршрутов
- Создать: `<tabsTest>/shell/router/TabsRouteSpec.kt`, `<tabsTest>/page/router/PageRouteSpec.kt`, `<tabsTest>/note/router/NoteRouteSpec.kt` — формат каждого маршрута
- Создать: `sample/tabs/src/desktopTest/resources/tabs/{tabs_route,page_route,note_route}.json` — образцы

Заметка (PR 4), страница (PR 5), оболочка (PR 6) — списки в задачах 8–14.

## Прогресс
- `[x]` — сразу после завершения; ➕ — новая задача (только с согласия пользователя); ⚠️ — проблема или блокер.
- Отклонение от объёма — обнови план. Всё — не молча: сообщай пользователю.
- План синхронен с фактической работой.

## Обзор решения
- Подход и архитектура: контейнер — отдельная пара классов `StrataContainerScreen` / `StrataContainerView`, а не наследники обычных: иначе остался бы `Content()` без `scope`.
- Решения:
  - `scope` — параметр — всегда свежий после смены вкладки; в поле и `remember` его не кладут.
  - ViewModel контейнера создаётся до View — вложенный экран находит её, где бы ни стояла панель.
  - Активная вкладка и порядок — из `scope`, в состоянии фичи их нет — «назад», ссылка и восстановление меняют дерево мимо фичи.
  - Надписи вкладок — `TabItem` из `createTabsScreens()`, тот же список задаёт вкладки контейнера — разойтись они не могут. Вкладка без надписи не показывается.
  - Состояние панели и заметки не сохраняется, счёт страницы — через `PageSaver`.
  - Отступление от KT-TEST-5: константы `PageRouterSpec` — приватные в самой спеке, без `PageRouterSpecData.kt`: PR 5 ровно на лимите в 20 файлов.
  - `TabsPanelSpec` берёт `NoteRoute` из `note/`: панели нужны два разных маршрута, а файл с тестовым маршрутом вышел бы за лимит PR 6. Код `shell/` от `note/` не зависит.
  - Вкладка панели — `Modifier.selectable` вместо `clickable`: выбор виден службам доступности и проверяется тестом.
- Как вписывается в систему: `strata-navigation` не меняется, кроме KDoc и README.
- Обратная совместимость: нужна для сохранённого дерева — `@SerialName` прежние, закреплены JSON-образцами. `TabsRoute.Container` → `TabsRoute` — публичное имя примера, меняется вместе с обоими приложениями.
- Запасной: нет.
- Отклонено:
  - `State` со значениями из `scope` в конструкторе View — приём надо помнить, компилятор ошибку не видит.
  - `remember(scope.activeTab) { Screen }` — View теряет состояние при смене вкладки.
  - Надпись из маршрута страницы — оболочка знает экран внутри себя, а текст сохраняется вместе с деревом.
  - Пустой state у панели и заметки — пустые классы скопируют как образец.

## Технические детали
- Вкладка: тап → `TabsAction.Select(tab)` → `TabsNavigation.SelectTab(tab)` → `TabsRouter` → `NavigationCommand.SelectTab(tab)` → дерево → новый `scope` → View.
- Страница: `Increment` → `count`; `OpenDeeper` → `PageNavigation.OpenPage(title, depth + 1)` → `Push`; `OpenNote` → `Push(NoteRoute)`.
- Заметка: `Close` → `NoteNavigation.Closed` → `Pop()` без результата.
- Сохранённый вид страницы: `PageSaved` — `{"count": N}`; название и глубина приходят из маршрута.
- Тест восстановления: `RestorableWindow` — владелец окна, который сохраняет состояние и отдаёт новое окно с сохранённым. `testNavigationHolder` дерево не сохраняет.
- Тест одной спеки — `:<модуль>:desktopTest --tests …`: модули KMP, UI-тесты только на десктопе.
- `updateLegacyAbi` и `check` — двумя запусками: вместе Gradle падает на неявной зависимости задач.

## Состав работ
**Шаги реализации** (в этой кодовой базе):
- PR 1: экран контейнера в `strata-screen`
  - [x] Задача 1: Общая часть хостов экрана
  - [ ] Задача 2: `StrataContainerScreen` и `StrataContainerView`
  - [ ] Задача 3: Сообщения называют экран контейнера
  - [ ] Задача 4: Документация экрана контейнера
  - [ ] Приёмка
- PR 2: мастер на экране контейнера
  - [ ] Задача 5: Оболочка мастера
  - [ ] Задача 6: SCREEN-2 без composable-оболочки
  - [ ] Приёмка
- PR 3: у каждого экрана вкладок свой маршрут
  - [ ] Задача 7: Маршруты по экранам и образцы формата
  - [ ] Приёмка
- PR 4: заметка на `StrataScreen`
  - [ ] Задача 8: Фича и Router заметки
  - [ ] Задача 9: Экран заметки
  - [ ] Приёмка
- PR 5: страница на `StrataScreen`
  - [ ] Задача 10: Фича и Router страницы
  - [ ] Задача 11: Экран страницы
  - [ ] Приёмка
- PR 6: оболочка вкладок на `StrataContainerScreen`
  - [ ] Задача 12: Фича и Router оболочки
  - [ ] Задача 13: Панель вкладок
  - [ ] Задача 14: Экран оболочки
  - [ ] Приёмка

**После завершения** (внешнее, без чекбоксов):
- ручная проверка вкладок и мастера на Android и десктопе — раздел «После завершения»

## PR 1: экран контейнера в `strata-screen`
**Объём:** `strata-screen` — экран, View, тесты, дампы API; README и KDoc `ContainerScope` — документация; 20 файлов

### Задача 1: Общая часть хостов экрана
Рефакторинг без изменения поведения: проверки — прежние `StrataScreenSpec` и `StrataViewSpec`, они не меняются.
- Создать: `<screen>/view/EventsEffect.kt` — показ событий
- Создать: `<screen>/host/RememberConnectedViewModel.kt` — ViewModel, Router, видимость, результат
- Изменить: `<screen>/view/StrataView.kt`, `<screen>/host/StrataScreen.kt` — вызывают общую часть

- [x] 1. Тест: новый не нужен — поведение закрыто прежними спеками `strata-screen`, их не трогать.
- [x] 2. Минимальный код.

  `<screen>/view/EventsEffect.kt`:
  ```kotlin
  package io.github.nakulov.strata.screen.view

  import androidx.compose.runtime.Composable
  import androidx.compose.runtime.LaunchedEffect
  import androidx.lifecycle.Lifecycle
  import androidx.lifecycle.LifecycleOwner
  import androidx.lifecycle.compose.LocalLifecycleOwner
  import androidx.lifecycle.repeatOnLifecycle
  import io.github.nakulov.strata.screen.news.ViewNews
  import kotlinx.coroutines.Dispatchers
  import kotlinx.coroutines.flow.Flow
  import kotlinx.coroutines.withContext

  // Показ событий — общий для StrataView и StrataContainerView: по одному и только пока экран виден.
  @Composable
  internal fun <EVENT : ViewNews> EventsEffect(events: Flow<EVENT>, eventConsumer: suspend (EVENT) -> Unit) {
      val lifecycleOwner = LocalLifecycleOwner.current
      LaunchedEffect(events, lifecycleOwner) {
          showEvents(
              events,
              lifecycleOwner,
              eventConsumer,
          )
      }
  }

  private suspend fun <EVENT : ViewNews> showEvents(
      events: Flow<EVENT>,
      lifecycleOwner: LifecycleOwner,
      eventConsumer: suspend (EVENT) -> Unit,
  ) {
      lifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) { collectEvents(events, eventConsumer) }
  }

  // Main.immediate: событие не теряется между получением из очереди и показом.
  private suspend fun <EVENT : ViewNews> collectEvents(events: Flow<EVENT>, eventConsumer: suspend (EVENT) -> Unit) {
      val mainDispatcher = Dispatchers.Main
      withContext(mainDispatcher.immediate) {
          events.collect { event -> eventConsumer(event) }
      }
  }
  ```

  `<screen>/host/RememberConnectedViewModel.kt`:
  ```kotlin
  package io.github.nakulov.strata.screen.host

  import androidx.compose.runtime.Composable
  import androidx.compose.runtime.DisposableEffect
  import androidx.compose.runtime.getValue
  import androidx.compose.runtime.mutableStateOf
  import androidx.compose.runtime.remember
  import androidx.compose.runtime.setValue
  import androidx.lifecycle.createSavedStateHandle
  import androidx.lifecycle.viewmodel.compose.viewModel
  import androidx.lifecycle.viewmodel.viewModelFactory
  import io.github.nakulov.strata.navigation.holder.Navigator
  import io.github.nakulov.strata.navigation.host.LocalNavigator
  import io.github.nakulov.strata.navigation.host.LocalResultReceiver
  import io.github.nakulov.strata.screen.log.LocalStrataScreenLogger
  import io.github.nakulov.strata.screen.log.StrataScreenLogger
  import io.github.nakulov.strata.screen.news.Router
  import io.github.nakulov.strata.screen.view.ViewActions
  import io.github.nakulov.strata.screen.viewmodel.StrataScreenHostApi
  import io.github.nakulov.strata.screen.viewmodel.StrataViewModel
  import io.github.nakulov.strata.screen.visibility.VisibilityEffect
  import kotlin.reflect.KClass

  // Общая часть хостов StrataScreen и StrataContainerScreen: всё, что не зависит от вида View. Хост вызывает её до
  // View, поэтому ViewModel контейнера есть раньше вложенного экрана.
  @OptIn(StrataScreenHostApi::class)
  @Composable
  internal fun <
      ACTIONS : ViewActions,
      ROUTER : Router<*, ACTIONS>,
      VM : StrataViewModel<*, *, ACTIONS, ROUTER>,
      > rememberConnectedViewModel(
      viewModelClass: KClass<VM>,
      viewModelSupplier: () -> VM,
      routerFunction: (Navigator, StrataScreenLogger) -> ROUTER,
  ): VM {
      val factory = remember { viewModelFactory { addInitializer(viewModelClass) { viewModelSupplier() } } }
      val screenViewModel = viewModel(modelClass = viewModelClass, factory = factory)
      val router = rememberConnectedRouter(screenViewModel, routerFunction)
      var isVisible by remember { mutableStateOf(value = false) }
      VisibilityEffect(
          visibleAction = {
              screenViewModel.dispatchVisible()
              isVisible = true
          },
          hiddenConsumer = { reason ->
              isVisible = false
              screenViewModel.dispatchHidden(reason)
          },
      )
      ResultEffect(
          isVisible = isVisible,
          receiver = LocalResultReceiver.current,
          resultConsumer = { result -> router.onResult(result, screenViewModel.actions) },
      )
      return screenViewModel
  }

  // Подключение — эффектом до VisibilityEffect: эффекты применяются по порядку, onCreate раньше onVisible.
  @OptIn(StrataScreenHostApi::class)
  @Composable
  private fun <ACTIONS : ViewActions, ROUTER : Router<*, ACTIONS>> rememberConnectedRouter(
      screenViewModel: StrataViewModel<*, *, ACTIONS, ROUTER>,
      routerFunction: (Navigator, StrataScreenLogger) -> ROUTER,
  ): ROUTER {
      val logger = LocalStrataScreenLogger.current
      val navigator = LocalNavigator.current
      val storage = viewModel { SavedStateHolder(createSavedStateHandle()) }
      val router = remember(navigator, logger) { routerFunction(navigator, logger) }
      DisposableEffect(screenViewModel, router) {
          screenViewModel.connect(
              handle = storage.handle,
              router = router,
              logger = logger,
          )
          onDispose {
              // Router не отключается: News до следующего подключения уходят в Navigator записи.
          }
      }
      return router
  }
  ```

  `<screen>/view/StrataView.kt` — удалить импорты `LaunchedEffect`, `Lifecycle`, `LifecycleOwner`, `LocalLifecycleOwner`, `repeatOnLifecycle`, `Dispatchers`, `withContext` и функции `showEvents`, `collectEvents`; в `Render`:
  ```diff
           val state by viewState.collectAsStateWithLifecycle()
  -        val lifecycleOwner = LocalLifecycleOwner.current
  -        LaunchedEffect(events, lifecycleOwner) { showEvents(events, lifecycleOwner) }
  +        EventsEffect(events) { event -> onEvent(event) }
           Content(state, actions)
       }
  -
  -    private suspend fun showEvents(events: Flow<EVENT>, lifecycleOwner: LifecycleOwner) {
  -        lifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) { collectEvents(events) }
  -    }
  -
  -    // Main.immediate: событие не теряется между получением из очереди и показом.
  -    private suspend fun collectEvents(events: Flow<EVENT>) {
  -        val mainDispatcher = Dispatchers.Main
  -        withContext(mainDispatcher.immediate) {
  -            events.collect { event -> onEvent(event) }
  -        }
  -    }
   }
  ```

  `<screen>/host/StrataScreen.kt` — удалить импорты `DisposableEffect`, `getValue`, `mutableStateOf`, `remember`, `setValue`, `ViewModelProvider`, `createSavedStateHandle`, `viewModel`, `viewModelFactory`, `LocalNavigator`, `LocalResultReceiver`, `LocalStrataScreenLogger`, `VisibilityEffect` и функции `rememberScreenViewModel`, `createViewModelFactory`, `rememberConnectedRouter`; `Content()` целиком:
  ```kotlin
      @OptIn(StrataScreenHostApi::class)
      @Composable
      public fun Content() {
          val screenViewModel = rememberConnectedViewModel(
              viewModelClass = viewModelClass,
              viewModelSupplier = { createViewModel() },
              routerFunction = { navigator, logger -> createRouter(navigator, logger) },
          )
          view.Render(
              viewState = screenViewModel.viewState,
              events = screenViewModel.events,
              actions = screenViewModel.actions,
          )
      }
  ```
- [x] 3. Запустить `./gradlew :strata-screen:desktopTest --tests '*StrataScreenSpec*' --tests '*StrataViewSpec*'` — `BUILD SUCCESSFUL`
- [x] 4. Запустить `./gradlew :strata-screen:check` — `BUILD SUCCESSFUL` (дампы API не изменились)
- [x] 5. Коммит: «Общая часть хостов экрана вынесена из StrataScreen и StrataView»

### Задача 2: `StrataContainerScreen` и `StrataContainerView`
- Создать: `<screen>/host/StrataContainerScreen.kt`, `<screen>/view/StrataContainerView.kt`
- Изменить: `<screen>/host/StrataScreen.kt` — KDoc «Когда»
- Изменить: `<screenCommonTest>/fixture/view/ScreenTestRoute.kt`, `TestViewTexts.kt`
- Создать: `<screenCommonTest>/fixture/view/TestContainerView.kt`, `TestContainerScreen.kt`
- Создать: `<screenDesktopTest>/host/StrataContainerScreenSpec.kt`, `StrataContainerScreenSpecData.kt`
- Изменить (порождённые): `strata-screen/api/android/strata-screen.api`, `strata-screen/api/desktop/strata-screen.api`

Отдельной спеки `StrataContainerView` нет: `ContainerScope` вне хоста не создать, View проверяется через экран.

- [ ] 1. Тест: вкладку сменили News; вкладку сменили мимо фичи (ViewModel та же); результат диалога; вложенный экран над панелью находит ViewModel.

  `ScreenTestRoute.kt` — после `Picker`:
  ```kotlin
      @Serializable
      @SerialName("container")
      data object Container : ScreenTestRoute

      @Serializable
      @SerialName("second_tab")
      data object SecondTab : ScreenTestRoute
  ```

  `TestViewTexts.kt` — в конец:
  ```kotlin
  const val CONTAINER_TAB_PREFIX = "Вкладка: "
  const val CONTAINER_SELECT_LABEL = "Вторая вкладка"
  ```

  `TestContainerView.kt`:
  ```kotlin
  package io.github.nakulov.strata.screen.fixture.view

  import androidx.compose.foundation.clickable
  import androidx.compose.foundation.layout.Column
  import androidx.compose.foundation.text.BasicText
  import androidx.compose.runtime.Composable
  import androidx.compose.ui.Modifier
  import io.github.nakulov.strata.navigation.command.NavigationCommand
  import io.github.nakulov.strata.navigation.screen.ContainerScope
  import io.github.nakulov.strata.screen.fixture.feature.ScreenTestNews
  import io.github.nakulov.strata.screen.fixture.viewmodel.ScreenTestActions
  import io.github.nakulov.strata.screen.fixture.viewmodel.ScreenTestEvents
  import io.github.nakulov.strata.screen.fixture.viewmodel.TestViewState
  import io.github.nakulov.strata.screen.view.StrataContainerView

  // Панель под вложенным экраном: он рисуется раньше неё и всё равно находит ViewModel контейнера.
  class TestContainerView(
      private val events: ScreenTestEvents,
  ) : StrataContainerView<TestViewState, ScreenTestNews.Shown, ScreenTestActions>() {

      @Composable
      override fun Content(
          scope: ContainerScope,
          state: TestViewState,
          actions: ScreenTestActions,
      ) {
          Column {
              scope.Content()
              BasicText(text = CONTAINER_TAB_PREFIX + scope.activeTab)
              BasicText(
                  text = SCREEN_SHOW_LABEL,
                  modifier = Modifier.clickable { actions.emit(ScreenTestNews.Shown(count = state.count)) },
              )
              BasicText(
                  text = CONTAINER_SELECT_LABEL,
                  modifier = Modifier.clickable { actions.emit(createSelectSecondTab()) },
              )
          }
      }

      override suspend fun onEvent(event: ScreenTestNews.Shown) {
          events.onEvent(event)
      }

      private fun createSelectSecondTab(): ScreenTestNews.Opened {
          return ScreenTestNews.Opened(command = NavigationCommand.SelectTab(tab = ScreenTestRoute.SecondTab))
      }
  }
  ```

  `TestContainerScreen.kt`:
  ```kotlin
  package io.github.nakulov.strata.screen.fixture.view

  import io.github.nakulov.strata.navigation.holder.Navigator
  import io.github.nakulov.strata.screen.fixture.feature.ScreenTestFeature
  import io.github.nakulov.strata.screen.fixture.feature.ScreenTestNews
  import io.github.nakulov.strata.screen.fixture.news.TestRouter
  import io.github.nakulov.strata.screen.fixture.viewmodel.ScreenTestActions
  import io.github.nakulov.strata.screen.fixture.viewmodel.ScreenTestEvents
  import io.github.nakulov.strata.screen.fixture.viewmodel.TestViewModel
  import io.github.nakulov.strata.screen.fixture.viewmodel.TestViewState
  import io.github.nakulov.strata.screen.host.StrataContainerScreen
  import io.github.nakulov.strata.screen.log.StrataScreenLogger
  import io.github.nakulov.strata.screen.view.StrataContainerView

  class TestContainerScreen(
      private val events: ScreenTestEvents,
      private val initialCount: Int,
  ) : StrataContainerScreen<TestViewState, ScreenTestNews.Shown, ScreenTestActions, TestRouter, TestViewModel>(
      viewModelClass = TestViewModel::class,
  ) {

      override val view: StrataContainerView<TestViewState, ScreenTestNews.Shown, ScreenTestActions> =
          TestContainerView(events)

      override fun createViewModel(): TestViewModel {
          return TestViewModel(feature = ScreenTestFeature(initialCount = initialCount), screenEvents = events)
      }

      override fun createRouter(navigator: Navigator, logger: StrataScreenLogger): TestRouter {
          return TestRouter(navigator, logger)
      }
  }
  ```

  `StrataContainerScreenSpecData.kt`:
  ```kotlin
  package io.github.nakulov.strata.screen.host

  import androidx.compose.foundation.text.BasicText
  import androidx.compose.runtime.remember
  import io.github.nakulov.strata.navigation.Route
  import io.github.nakulov.strata.navigation.holder.NavigationHolder
  import io.github.nakulov.strata.navigation.log.StrataNavigationLogger
  import io.github.nakulov.strata.navigation.screen.DialogPresentation
  import io.github.nakulov.strata.navigation.screen.ScreenFactory
  import io.github.nakulov.strata.navigation.screen.Screens
  import io.github.nakulov.strata.navigation.screen.container
  import io.github.nakulov.strata.navigation.screen.screen
  import io.github.nakulov.strata.navigation.test.testNavigationHolder
  import io.github.nakulov.strata.screen.fixture.news.ScreenTestResult
  import io.github.nakulov.strata.screen.fixture.view.ScreenTestRoute
  import io.github.nakulov.strata.screen.fixture.view.TestContainerScreen
  import io.github.nakulov.strata.screen.fixture.viewmodel.ScreenTestEvents
  import io.github.nakulov.strata.screen.fixture.viewmodel.TestViewModel
  import io.github.nakulov.strata.screen.viewmodel.requireViewModel

  const val CONTAINER_COUNT = 4
  const val CONTAINER_RESULT_COUNT = 3
  const val CONTAINER_HOME_SHOWN = "Вкладка: Home"
  const val CONTAINER_SECOND_SHOWN = "Вкладка: SecondTab"
  const val CONTAINER_HOME_TITLE = "Экран: Home"
  const val CONTAINER_SECOND_TITLE = "Экран: SecondTab"
  const val CONTAINER_PICKER_TITLE = "Выбор"
  const val CONTAINER_COUNT_SHOWN = "Счёт контейнера: 4"

  private const val CONTAINER_COUNT_PREFIX = "Счёт контейнера: "

  fun makeContainerHolder(events: ScreenTestEvents, navigationLogger: StrataNavigationLogger): NavigationHolder {
      val containerScreen = TestContainerScreen(events = events, initialCount = CONTAINER_COUNT)
      return testNavigationHolder(
          Screens(
              setOf(
                  makeContainer(containerScreen),
                  screen<ScreenTestRoute.Home> { _ -> BasicText(text = CONTAINER_HOME_TITLE) },
                  screen<ScreenTestRoute.SecondTab> { _ -> BasicText(text = CONTAINER_SECOND_TITLE) },
                  makePicker(),
              ),
          ),
          ScreenTestRoute.Container,
          navigationLogger,
      )
  }

  // Вложенный экран берёт ViewModel контейнера: не создана раньше него — requireViewModel падает.
  fun makeSharedContainerHolder(events: ScreenTestEvents, navigationLogger: StrataNavigationLogger): NavigationHolder {
      val containerScreen = TestContainerScreen(events = events, initialCount = CONTAINER_COUNT)
      return testNavigationHolder(
          Screens(
              setOf(
                  makeContainer(containerScreen),
                  screen<ScreenTestRoute.Home> { _, parent ->
                      val state = remember(parent) { parent.requireViewModel<TestViewModel>() }
                          .viewState
                          .value
                      BasicText(text = CONTAINER_COUNT_PREFIX + state.count)
                  },
                  screen<ScreenTestRoute.SecondTab> { _ -> BasicText(text = CONTAINER_SECOND_TITLE) },
              ),
          ),
          ScreenTestRoute.Container,
          navigationLogger,
      )
  }

  private fun makeContainer(containerScreen: TestContainerScreen): ScreenFactory<ScreenTestRoute.Container> {
      return container<ScreenTestRoute.Container>(
          tabsFunction = { _ -> listOf<Route>(ScreenTestRoute.Home, ScreenTestRoute.SecondTab) },
      ) { _, scope -> containerScreen.Content(scope) }
  }

  private fun makePicker(): ScreenFactory<ScreenTestRoute.Picker> {
      return screen<ScreenTestRoute.Picker, ScreenTestResult>(presentation = DialogPresentation()) { _ ->
          BasicText(text = CONTAINER_PICKER_TITLE)
      }
  }
  ```

  `StrataContainerScreenSpec.kt`:
  ```kotlin
  package io.github.nakulov.strata.screen.host

  import androidx.compose.runtime.mutableStateOf
  import androidx.compose.ui.test.ExperimentalTestApi
  import androidx.compose.ui.test.onNodeWithText
  import androidx.compose.ui.test.performClick
  import androidx.compose.ui.test.runComposeUiTest
  import io.github.nakulov.kotestkit.then
  import io.github.nakulov.kotestkit.`when`
  import io.github.nakulov.strata.navigation.command.NavigationCommand
  import io.github.nakulov.strata.navigation.log.StrataNavigationLogger
  import io.github.nakulov.strata.screen.fixture.feature.ScreenTestNews
  import io.github.nakulov.strata.screen.fixture.news.ScreenTestResult
  import io.github.nakulov.strata.screen.fixture.view.CONTAINER_SELECT_LABEL
  import io.github.nakulov.strata.screen.fixture.view.SCREEN_SHOW_LABEL
  import io.github.nakulov.strata.screen.fixture.view.ScreenTestRoute
  import io.github.nakulov.strata.screen.fixture.viewmodel.ScreenTestEvents
  import io.github.nakulov.strata.screen.log.StrataScreenLogger
  import io.github.nakulov.strata.screen.viewmodel.VisibilityReason
  import io.kotest.core.spec.IsolationMode
  import io.kotest.core.spec.style.BehaviorSpec
  import io.mockk.excludeRecords
  import io.mockk.mockk
  import io.mockk.verifySequence
  import kotlinx.coroutines.Dispatchers
  import kotlinx.coroutines.ExperimentalCoroutinesApi
  import kotlinx.coroutines.test.UnconfinedTestDispatcher
  import kotlinx.coroutines.test.resetMain
  import kotlinx.coroutines.test.setMain

  @OptIn(ExperimentalTestApi::class, ExperimentalCoroutinesApi::class)
  class StrataContainerScreenSpec : BehaviorSpec({
      isolationMode = IsolationMode.InstancePerRoot

      // Main нужен StrataContainerView и viewModelScope; на десктопе его нет — подмена до теста, как в StrataScreenSpec.
      Dispatchers.setMain(UnconfinedTestDispatcher())
      afterSpec { Dispatchers.resetMain() }

      val events = mockk<ScreenTestEvents>(relaxUnitFun = true)
      val logger = mockk<StrataScreenLogger>(relaxUnitFun = true)
      // Мок без заглушек: предупреждение держателя роняет тест.
      val navigationLogger = mockk<StrataNavigationLogger>()
      val isShown = mutableStateOf(value = true)

      given(name = "вкладку сменили News фичи") {
          val holder = makeContainerHolder(events, navigationLogger)
          `when` {
              runComposeUiTest {
                  setTestHost(holder, logger, isShown)
                  onNodeWithText(CONTAINER_HOME_SHOWN).assertExists()
                  onNodeWithText(CONTAINER_SELECT_LABEL).performClick()
                  waitForIdle()
                  then {
                      onNodeWithText(CONTAINER_SECOND_SHOWN).assertExists()
                      onNodeWithText(CONTAINER_HOME_SHOWN).assertDoesNotExist()
                      onNodeWithText(CONTAINER_SECOND_TITLE).assertExists()
                  }
              }
          }
      }

      given(name = "вкладку сменили мимо фичи, затем пришло событие View") {
          val holder = makeContainerHolder(events, navigationLogger)
          // При смене вкладки контейнер получает лишний onHidden — баг #164, здесь не проверяется.
          excludeRecords { events.onHidden(any()) }
          `when` {
              runComposeUiTest {
                  setTestHost(holder, logger, isShown)
                  waitForIdle()
                  holder.execute(NavigationCommand.SelectTab(tab = ScreenTestRoute.SecondTab))
                  waitForIdle()
                  onNodeWithText(CONTAINER_SECOND_SHOWN).assertExists()
                  onNodeWithText(SCREEN_SHOW_LABEL).performClick()
                  waitForIdle()
              }
              then {
                  // onCreate один: смена вкладки ViewModel контейнера не пересоздаёт.
                  verifySequence {
                      events.onCreate(count = CONTAINER_COUNT)
                      events.onVisible(VisibilityReason.Navigation)
                      events.onEvent(ScreenTestNews.Shown(count = CONTAINER_COUNT))
                  }
              }
          }
      }

      given(name = "диалог над контейнером закрыт с результатом") {
          val holder = makeContainerHolder(events, navigationLogger)
          `when` {
              runComposeUiTest {
                  setTestHost(holder, logger, isShown)
                  waitForIdle()
                  holder.execute(NavigationCommand.Push(route = ScreenTestRoute.Picker))
                  waitForIdle()
                  holder.execute(NavigationCommand.Pop(result = ScreenTestResult(count = CONTAINER_RESULT_COUNT)))
                  waitForIdle()
                  isShown.value = false
                  waitForIdle()
              }
              then {
                  // Последний onHidden — снятие хоста, как в StrataScreenSpec.
                  verifySequence {
                      events.onCreate(count = CONTAINER_COUNT)
                      events.onVisible(VisibilityReason.Navigation)
                      events.onEvent(ScreenTestNews.Shown(count = CONTAINER_RESULT_COUNT))
                      events.onHidden(VisibilityReason.Navigation)
                  }
              }
          }
      }

      given(name = "вложенный экран над панелью берёт ViewModel контейнера") {
          val holder = makeSharedContainerHolder(events, navigationLogger)
          `when` {
              runComposeUiTest {
                  setTestHost(holder, logger, isShown)
                  waitForIdle()
                  then {
                      onNodeWithText(CONTAINER_COUNT_SHOWN).assertExists()
                  }
              }
          }
      }
  })
  ```
- [ ] 2. Минимальный код.

  `<screen>/view/StrataContainerView.kt`:
  ````kotlin
  package io.github.nakulov.strata.screen.view

  import androidx.compose.runtime.Composable
  import androidx.compose.runtime.getValue
  import androidx.lifecycle.compose.collectAsStateWithLifecycle
  import io.github.nakulov.strata.navigation.screen.ContainerScope
  import io.github.nakulov.strata.screen.news.ViewNews
  import kotlinx.coroutines.flow.Flow
  import kotlinx.coroutines.flow.StateFlow

  /**
   * Базовый класс View контейнера: рисует оболочку вокруг вложенного экрана и показывает разовые события.
   *
   * ### Когда
   * У каждого экрана на `StrataContainerScreen` своя View. Для экрана без вложенных есть [StrataView].
   *
   * ### Как работает
   * Вкладки, показанную вкладку и вложенный экран View берёт из [ContainerScope], остальное — из состояния. Вкладку
   * меняют ещё «назад» и ссылка, поэтому копия в состоянии отставала бы от показанного экрана.
   *
   * ### Пример
   * ```
   * class HomeView : StrataContainerView<HomeViewState, NoEvents, HomeActions>() {
   *
   *     @Composable
   *     override fun Content(scope: ContainerScope, state: HomeViewState, actions: HomeActions) {
   *         Column {
   *             Box(modifier = Modifier.weight(weight = 1f)) { scope.Content() }
   *             HomeTabs(scope.tabs, scope.activeTab, tabConsumer = { tab -> actions.selectTab(tab) })
   *         }
   *     }
   * }
   * ```
   *
   * @param STATE состояние View
   * @param EVENT события View
   * @param ACTIONS действия экрана
   */
  public abstract class StrataContainerView<STATE : ViewState, EVENT : ViewNews, ACTIONS : ViewActions> {

      /**
       * Рисует оболочку. Вложенный экран появляется там, где вызван `scope.Content()`. В превью функцию не вызвать:
       * область создаёт только хост. Для превью панель выносят в отдельную функцию.
       *
       * @param scope вкладки и вложенный экран; при каждой перерисовке новый, хранить его нельзя
       * @param state текущее состояние
       * @param actions что вызвать по действиям пользователя
       */
      @Composable
      public abstract fun Content(
          scope: ContainerScope,
          state: STATE,
          actions: ACTIONS,
      )

      /**
       * Показывает событие. Следующее ждёт, пока функция не завершится. Если событие пришло, пока экран скрыт, оно
       * показывается при возврате. Реализация по умолчанию ничего не делает.
       *
       * @param event событие одной из фич экрана
       */
      public open suspend fun onEvent(event: EVENT) {
          // Контейнеру без событий показывать нечего.
      }

      // internal: рисует только StrataContainerScreen, область контейнера вне хоста не создать.
      @Composable
      internal fun Render(
          scope: ContainerScope,
          viewState: StateFlow<STATE>,
          events: Flow<EVENT>,
          actions: ACTIONS,
      ) {
          val state by viewState.collectAsStateWithLifecycle()
          EventsEffect(events) { event -> onEvent(event) }
          Content(
              scope,
              state,
              actions,
          )
      }
  }
  ````

  `<screen>/host/StrataContainerScreen.kt`:
  ````kotlin
  package io.github.nakulov.strata.screen.host

  import androidx.compose.runtime.Composable
  import io.github.nakulov.strata.navigation.holder.Navigator
  import io.github.nakulov.strata.navigation.screen.ContainerScope
  import io.github.nakulov.strata.screen.log.StrataScreenLogger
  import io.github.nakulov.strata.screen.news.Router
  import io.github.nakulov.strata.screen.news.ViewNews
  import io.github.nakulov.strata.screen.view.StrataContainerView
  import io.github.nakulov.strata.screen.view.ViewActions
  import io.github.nakulov.strata.screen.view.ViewState
  import io.github.nakulov.strata.screen.viewmodel.StrataScreenHostApi
  import io.github.nakulov.strata.screen.viewmodel.StrataViewModel
  import kotlin.reflect.KClass

  /**
   * Базовый класс экрана контейнера: создаёт и связывает ViewModel, Router и View оболочки.
   *
   * ### Когда
   * Экран показывает внутри себя другие экраны: вкладки с панелью или мастер из шагов. Для экрана без вложенных есть
   * [StrataScreen].
   *
   * ### Как работает
   * ViewModel живёт, пока контейнер есть в стеке, и создаётся раньше вложенного экрана. Вкладки и показанный экран View
   * получает в [ContainerScope] при каждой перерисовке. При регистрации экран создают в `remember`, иначе при
   * перерисовке родителя View потеряет своё состояние.
   *
   * ### Пример
   * ```
   * class HomeScreen : StrataContainerScreen<HomeViewState, NoEvents, HomeActions, HomeRouter, HomeViewModel>(
   *     viewModelClass = HomeViewModel::class,
   * ) {
   *
   *     override val view: StrataContainerView<HomeViewState, NoEvents, HomeActions> = HomeView()
   *     override fun createViewModel(): HomeViewModel = HomeViewModel(HomeFeature())
   *     override fun createRouter(navigator: Navigator, logger: StrataScreenLogger): HomeRouter {
   *         return HomeRouter(navigator, logger)
   *     }
   * }
   *
   * container<HomeRoute>(tabsFunction = { _ -> listOf(SearchRoute, FavoritesRoute) }) { _, scope ->
   *     remember { HomeScreen() }.Content(scope)
   * }
   * ```
   *
   * @param STATE состояние View
   * @param EVENT события View
   * @param ACTIONS действия экрана
   * @param ROUTER Router экрана
   * @param VM ViewModel экрана
   * @param viewModelClass класс [VM]: по нему ViewModel находят в хранилище
   */
  public abstract class StrataContainerScreen<
      STATE : ViewState,
      EVENT : ViewNews,
      ACTIONS : ViewActions,
      ROUTER : Router<*, ACTIONS>,
      VM : StrataViewModel<STATE, EVENT, ACTIONS, ROUTER>,
      >(
      private val viewModelClass: KClass<VM>,
  ) {

      /**
       * View оболочки. Одна на всю жизнь объекта экрана.
       */
      public abstract val view: StrataContainerView<STATE, EVENT, ACTIONS>

      /**
       * Создаёт ViewModel вместе с фичами. Вызывается один раз, пока контейнер есть в стеке. Поворот её не пересоздаёт.
       *
       * @return новая ViewModel
       */
      public abstract fun createViewModel(): VM

      /**
       * Создаёт Router. Вызывается заново после поворота и каждый раз, когда контейнер снова появляется в композиции.
       *
       * @param navigator навигация записи контейнера: вкладку переключает `SelectTab`, шаг открывает `OnChild`
       * @param logger лог экрана из `LocalStrataScreenLogger`
       * @return новый Router
       */
      public abstract fun createRouter(navigator: Navigator, logger: StrataScreenLogger): ROUTER

      /**
       * Рисует оболочку с вложенным экраном. Вызывается там, где контейнер зарегистрирован, внутри `StrataNavHost`.
       *
       * @param scope область контейнера, которую передал `container`
       */
      @OptIn(StrataScreenHostApi::class)
      @Composable
      public fun Content(scope: ContainerScope) {
          val screenViewModel = rememberConnectedViewModel(
              viewModelClass = viewModelClass,
              viewModelSupplier = { createViewModel() },
              routerFunction = { navigator, logger -> createRouter(navigator, logger) },
          )
          view.Render(
              scope = scope,
              viewState = screenViewModel.viewState,
              events = screenViewModel.events,
              actions = screenViewModel.actions,
          )
      }
  }
  ````

  `<screen>/host/StrataScreen.kt` — KDoc:
  ```diff
    * ### Когда
  - * Экран открывается навигацией Strata. Для целой Activity есть `StrataActivity`.
  + * Экран открывается навигацией Strata. Для контейнера с вкладками или шагами есть [StrataContainerScreen], для целой
  + * Activity — `StrataActivity`.
  ```
- [ ] 3. Запустить `./gradlew :strata-screen:desktopTest --tests '*StrataContainerScreenSpec*'` — `BUILD SUCCESSFUL`
- [ ] 4. Запустить `./gradlew :strata-screen:updateLegacyAbi` — `BUILD SUCCESSFUL`; в обоих `strata-screen.api` только добавленные строки: классы `StrataContainerScreen` и `StrataContainerView`. Есть удалённые или изменённые — остановиться: нарушено ограничение.
- [ ] 5. Запустить `./gradlew :strata-screen:check` отдельным запуском — `BUILD SUCCESSFUL`
- [ ] 6. Коммит: «Экран контейнера StrataContainerScreen»

### Задача 3: Сообщения называют экран контейнера
- Изменить: `<screenCommonTest>/viewmodel/RequireViewModelSpecData.kt:3` — ожидаемое сообщение
- Изменить: `<screen>/viewmodel/RequireViewModel.kt:9` — сообщение и KDoc
- Изменить: `<screen>/viewmodel/StrataScreenHostApi.kt` — KDoc и сообщение

- [ ] 1. Падающий тест: ViewModel контейнера не создана. `RequireViewModelSpecData.kt`:
  ```kotlin
  const val NOT_CREATED_MESSAGE = "ViewModel контейнера не создана: оболочка мастера — StrataContainerScreen"
  ```
- [ ] 2. Запустить `./gradlew :strata-screen:desktopTest --tests '*RequireViewModelSpec*'` — падает: `Unexpected exception message: expected:<"…оболочка мастера — StrataContainerScreen"> but was:<"…оболочка мастера — StrataScreen">`
- [ ] 3. Минимальный код.

  `RequireViewModel.kt`:
  ```diff
  -private const val NOT_CREATED = "ViewModel контейнера не создана: оболочка мастера — StrataScreen"
  +private const val NOT_CREATED = "ViewModel контейнера не создана: оболочка мастера — StrataContainerScreen"
  ```
  ```diff
  - * Шаг мастера берёт общую ViewModel контейнера. Создаёт её оболочка контейнера, которая наследует `StrataScreen`.
  + * Шаг мастера берёт общую ViewModel контейнера. Создаёт её экран контейнера — наследник `StrataContainerScreen`.
  ```

  `StrataScreenHostApi.kt`:
  ```diff
  - * `StrataActivity` или `runScreenTest`. Код экрана их не вызывает.
  + * `StrataContainerScreen`, `StrataActivity` или `runScreenTest`. Код экрана их не вызывает.
  ```
  ```diff
  -    message = "Служебный вызов хоста экрана: StrataScreen, StrataActivity, strata-screen-test",
  +    message = "Служебный вызов хоста экрана: StrataScreen, StrataContainerScreen, StrataActivity, strata-screen-test",
  ```
- [ ] 4. Запустить `./gradlew :strata-screen:desktopTest --tests '*RequireViewModelSpec*'` — `BUILD SUCCESSFUL`
- [ ] 5. Запустить `./gradlew :strata-screen:check` — `BUILD SUCCESSFUL`
- [ ] 6. Коммит: «Сообщения strata-screen называют экран контейнера»

### Задача 4: Документация экрана контейнера
- Изменить: `strata-screen/README.md` — раздел «Контейнер с вкладками», хосты, мастер
- Изменить: `strata-navigation/README.md:47-105` — норма для оболочки
- Изменить: `strata-navigation/src/commonMain/kotlin/io/github/nakulov/strata/navigation/screen/ContainerScope.kt` — KDoc

- [ ] 1. Тест: не применим — только документация.
- [ ] 2. Правки.

  `strata-screen/README.md` — хосты:
  ```diff
  -`@StrataScreenHostApi`: их вызывает хост экрана — `StrataScreen`, `StrataActivity`, `strata-screen-test`; код
  -экрана их не вызывает.
  +`@StrataScreenHostApi`: их вызывает хост экрана — `StrataScreen`, `StrataContainerScreen`, `StrataActivity`,
  +`strata-screen-test`; код экрана их не вызывает.
  ```

  Перед «### Контейнер с общей фичей» — новый раздел:
  ````markdown
  ### Контейнер с вкладками

  Экран контейнера — `StrataContainerScreen`, его View — `StrataContainerView`. Отличие от обычного экрана одно: и
  экран, и View получают `ContainerScope` — вкладки, активную вкладку и место вложенного экрана.

  ```kotlin
  class HomeView : StrataContainerView<HomeViewState, NoEvents, HomeActions>() {

      @Composable
      override fun Content(scope: ContainerScope, state: HomeViewState, actions: HomeActions) {
          Column {
              Box(modifier = Modifier.weight(1f)) { scope.Content() }
              HomeTabs(
                  tabs = scope.tabs,
                  activeTab = scope.activeTab,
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
              is HomeNavigation.SelectTab -> navigator.execute(NavigationCommand.SelectTab(tab = news.tab))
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

  container<AppRoute.Home>(tabsFunction = { _ -> tabs.map { tab -> tab.route } }) { _, scope ->
      val homeScreen = remember { HomeScreen(tabs) }
      homeScreen.Content(scope)
  }
  ```

  - Тап по вкладке: `actions.selectTab(tab)` → Wish фичи → News `HomeNavigation.SelectTab` → Router → `SelectTab`.
  - Активная вкладка — из `scope`, в состоянии фичи её нет: «назад», ссылка и восстановление меняют дерево мимо фичи.
  - `scope` — параметр, в поле и в `remember` не сохраняется: после смены вкладки приходит новый.
  - ViewModel контейнера создаётся раньше вложенного экрана, где бы во View ни стоял `scope.Content()`, и одна на все
    вкладки.
  ````

  В «### Контейнер с общей фичей»:
  ```diff
  -Мастер — контейнер с общей фичей шагов. Оболочка контейнера — `StrataScreen`, даже без видимого UI: она создаёт
  +Мастер — контейнер с общей фичей шагов. Оболочка — тоже `StrataContainerScreen`, даже без видимого UI: она создаёт
  ```

  `strata-navigation/README.md` — регистрация:
  ```diff
   container<AppRoute.Tabs>(tabsFunction = { _ -> listOf(AppRoute.List, AppRoute.Settings) }) { _, scope ->
  -    TabsShell(scope)
  +    val tabsScreen = remember { TabsScreen() }
  +    tabsScreen.Content(scope)
   }
  ```

  Блок с `fun TabsShell(scope: ContainerScope)` заменить целиком на:
  ````markdown
  Оболочка — экран контейнера `StrataContainerScreen` из `strata-screen`, `scope` приходит в его View. Вёрстка:

  ```kotlin
  Column {
      Box(modifier = Modifier.weight(1f)) {
          scope.Content()
      }
      Row(modifier = Modifier.containerPanel(scope)) {
          scope.tabs.forEach { tab ->
              TabButton(
                  isSelected = tab == scope.activeTab,
                  onClickAction = { actions.selectTab(tab) },
              )
          }
      }
  }
  ```

  Тап по вкладке — действие → News → Router контейнера → `NavigationCommand.SelectTab(tab)`. Navigator
  записи-контейнера выбирает вкладку в своём стеке, повторный выбор активной — корень вкладки. Экран целиком — раздел
  «Контейнер с вкладками» в README `strata-screen`.
  ````

  Абзац «Оболочка без логики — простой composable, как выше: …» заменить целиком на:
  ```markdown
  Вкладки и активная вкладка идут во View оболочки из `scope`, мимо `ViewState`, — осознанное исключение: источник
  правды — дерево, подсветка не отстаёт от экрана. У записи-контейнера нет `rememberSaveable`: во время перехода
  оболочка рисуется в двух сценах сразу. Состояние оболочки — из дерева или ViewModel контейнера.
  ```

  `ContainerScope.kt` — KDoc класса от «### Как работает» до конца примера (`StrataScreen` не называть — KDOC-5):
  ````kotlin
   * ### Как работает
   * Все значения взяты из дерева навигации, поэтому подсветка вкладки не отстаёт от показанного экрана. Во время
   * перехода оболочка рисуется дважды. У уходящей и у новой свои значения.
   *
   * Сама область вкладку не переключает. Оболочка сообщает о выборе наружу, а вкладку меняет команда `SelectTab`.
   *
   * ### Пример
   * ```
   * @Composable
   * fun HomeShell(scope: ContainerScope, tabConsumer: (Route) -> Unit) {
   *     Column {
   *         Box(modifier = Modifier.weight(weight = 1f)) { scope.Content() }
   *         HomeTabs(
   *             tabs = scope.tabs,
   *             activeTab = scope.activeTab,
   *             tabConsumer = tabConsumer,
   *             modifier = Modifier.containerPanel(scope),
   *         )
   *     }
   * }
   * ```
  ````
- [ ] 3. Запустить `./gradlew :strata-navigation:check` — `BUILD SUCCESSFUL`
- [ ] 4. Коммит: «Документация экрана контейнера»

### Приёмка
- [ ] Запустить `./gradlew :strata-screen:check :strata-navigation:check :strata-screen-test:check :sample:wizard:check` — `BUILD SUCCESSFUL`
- [ ] Что даёт этот PR — проверено: контейнер можно написать наследником `StrataContainerScreen`
- [ ] Крайние случаи обработаны: вкладку сменили мимо фичи; вложенный экран выше панели; результат диалога над контейнером
- [ ] В дампах API нет удалённых и изменённых строк

## PR 2: мастер на экране контейнера
**Объём:** `sample/wizard` — оболочка; `screen-layout.md` — правило; 5 файлов и 1 удалённый

### Задача 5: Оболочка мастера
Рефакторинг без изменения поведения: проверки — прежние спеки `wizard`, их не трогать.
- Изменить: `<wizard>/shell/WizardShellScreen.kt`, `<wizard>/shell/view/WizardShellView.kt`, `<wizard>/WizardScreens.kt`
- Изменить: `sample/wizard/build.gradle.kts:31` — порог покрытия
- Удалить: `<wizard>/shell/WizardShell.kt`

- [ ] 1. Тест: новый не нужен — сценарии `WizardScreensSpec` закрывают заголовок, шаги и завершение.
- [ ] 2. Минимальный код.

  `WizardShellScreen.kt`:
  ```diff
  -import io.github.nakulov.strata.screen.host.StrataScreen
  +import io.github.nakulov.strata.screen.host.StrataContainerScreen
  ```
  ```diff
  -import io.github.nakulov.strata.screen.view.StrataView
  +import io.github.nakulov.strata.screen.view.StrataContainerView
  ```
  ```diff
  -// Экран оболочки мастера: создаёт WizardViewModel в хранилище записи-контейнера, Router ведёт шаги.
  +// Экран-контейнер мастера: создаёт WizardViewModel в хранилище записи-контейнера раньше шага, Router ведёт шаги.
   internal class WizardShellScreen :
  -    StrataScreen<WizardViewState, NoEvents, NoActions, WizardRouter, WizardViewModel>(
  +    StrataContainerScreen<WizardViewState, NoEvents, NoActions, WizardRouter, WizardViewModel>(
           viewModelClass = WizardViewModel::class,
       ) {

  -    override val view: StrataView<WizardViewState, NoEvents, NoActions> = WizardShellView()
  +    override val view: StrataContainerView<WizardViewState, NoEvents, NoActions> = WizardShellView()
  ```

  `WizardShellView.kt` целиком:
  ```kotlin
  package io.github.nakulov.strata.sample.wizard.shell.view

  import androidx.compose.foundation.background
  import androidx.compose.foundation.layout.Box
  import androidx.compose.foundation.layout.Column
  import androidx.compose.foundation.layout.fillMaxSize
  import androidx.compose.foundation.layout.fillMaxWidth
  import androidx.compose.foundation.layout.padding
  import androidx.compose.foundation.text.BasicText
  import androidx.compose.runtime.Composable
  import androidx.compose.ui.Modifier
  import androidx.compose.ui.graphics.Color
  import androidx.compose.ui.unit.dp
  import io.github.nakulov.strata.navigation.host.containerPanel
  import io.github.nakulov.strata.navigation.screen.ContainerScope
  import io.github.nakulov.strata.sample.wizard.shell.view.model.WizardViewState
  import io.github.nakulov.strata.screen.news.NoEvents
  import io.github.nakulov.strata.screen.view.NoActions
  import io.github.nakulov.strata.screen.view.StrataContainerView

  private const val HEADER_PADDING = 16
  private const val MARKS_PREFIX = "Мастер · отметок: "

  // Оболочка мастера: заголовок со счётом общей фичи стоит на месте при переходах шагов, под ним — шаг.
  internal class WizardShellView : StrataContainerView<WizardViewState, NoEvents, NoActions>() {

      @Composable
      override fun Content(
          scope: ContainerScope,
          state: WizardViewState,
          actions: NoActions,
      ) {
          Column(
              modifier = Modifier.fillMaxSize()
                  .background(Color.White),
          ) {
              BasicText(
                  text = MARKS_PREFIX + state.marks,
                  modifier = Modifier.containerPanel(scope)
                      .fillMaxWidth()
                      .background(Color.LightGray)
                      .padding(all = HEADER_PADDING.dp),
              )
              Box(modifier = Modifier.weight(weight = 1f)) {
                  scope.Content()
              }
          }
      }
  }
  ```

  `WizardScreens.kt` — добавить `import androidx.compose.runtime.remember`, импорт `shell.WizardShell` заменить на `shell.WizardShellScreen`:
  ```diff
  -    ) { _, scope -> WizardShell(scope) }
  +    ) { _, scope ->
  +        val shellScreen = remember { WizardShellScreen() }
  +        shellScreen.Content(scope)
  +    }
  ```

  Удалить `<wizard>/shell/WizardShell.kt`.

  `sample/wizard/build.gradle.kts:31` — порог по замеру (после правки — 99,19%):
  ```diff
  -    coverageMinBound = 97
  +    coverageMinBound = 99
  ```
- [ ] 3. Запустить `./gradlew :sample:wizard:desktopTest --tests '*WizardScreensSpec*'` — `BUILD SUCCESSFUL`
- [ ] 4. Запустить `./gradlew :sample:wizard:check` — `BUILD SUCCESSFUL`
- [ ] 5. Коммит: «Оболочка мастера — на StrataContainerScreen»

### Задача 6: SCREEN-2 без composable-оболочки
- Изменить: `docs/project/screen-layout.md:77`

- [ ] 1. Тест: не применим — только документация.
- [ ] 2. Правка:
  ```diff
  -- В корне папки — `Screen` или `Activity`. У контейнера (вкладки, мастер) там же composable-оболочка: она ставит `Screen` и место вложенного экрана.
  +- В корне папки — `Screen` или `Activity`. У контейнера (вкладки, мастер) это `StrataContainerScreen`, а его View — `StrataContainerView`: панель и место вложенного экрана рисует она, отдельной composable-оболочки нет.
  ```
- [ ] 3. Коммит: «SCREEN-2: контейнер — экран без отдельной оболочки»

### Приёмка
- [ ] Запустить `./gradlew :sample:wizard:check :sample:app-desktop:check :sample:app-android:compileDebugKotlin` — `BUILD SUCCESSFUL`
- [ ] Что даёт этот PR — проверено: ожидания спек `wizard` не менялись
- [ ] Крайние случаи обработаны: шаг-диалог находит ViewModel оболочки (прежний сценарий)

## PR 3: у каждого экрана вкладок свой маршрут
**Объём:** `sample/tabs` — маршруты и образцы; `DemoScreens.kt` двух приложений — новое имя; 17 файлов и 1 удалённый

### Задача 7: Маршруты по экранам и образцы формата
Рефакторинг: имена в сохранённом дереве прежние, их закрепляют новые JSON-образцы.
- Создать: `<tabs>/shell/router/TabsRoute.kt`, `<tabs>/page/router/PageRoute.kt`, `<tabs>/note/router/NoteRoute.kt`
- Удалить: `<tabs>/TabsRoute.kt`
- Изменить: `<tabs>/TabsShell.kt`, `<tabs>/TabPage.kt`, `<tabs>/TabsScreens.kt`
- Изменить: `sample/app-android/src/main/kotlin/io/github/nakulov/strata/sample/app/android/navigation/DemoScreens.kt:63`, `sample/app-desktop/src/main/kotlin/io/github/nakulov/strata/sample/app/desktop/navigation/DemoScreens.kt:63`
- Изменить: `sample/tabs/build.gradle.kts`
- Изменить: `<tabsTest>/TabsScreensSpec.kt`, `<tabsTest>/TabsScreensSpecData.kt`
- Создать: `<tabsTest>/shell/router/TabsRouteSpec.kt`, `<tabsTest>/page/router/PageRouteSpec.kt`, `<tabsTest>/note/router/NoteRouteSpec.kt`
- Создать: `sample/tabs/src/desktopTest/resources/tabs/tabs_route.json`, `page_route.json`, `note_route.json`

- [ ] 1. Тест: формат трёх маршрутов в обе стороны; прежние 6 сценариев — с новым именем маршрута.

  `sample/tabs/build.gradle.kts` — в зависимости `desktopTest` после `projects.strataNavigationTest`:
  ```kotlin
              implementation(libs.kotestkit.serialization)
              implementation(libs.kotlinx.serialization.json)
  ```

  `tabs_route.json`:
  ```json
  {
    "type": "tabs"
  }
  ```
  `page_route.json`:
  ```json
  {
    "type": "tabs_page",
    "title": "Первая",
    "depth": 1
  }
  ```
  `note_route.json`:
  ```json
  {
    "type": "tabs_note"
  }
  ```

  `TabsScreensSpecData.kt` — импорты и конец файла (прежние константы остаются):
  ```kotlin
  import io.github.nakulov.kotestkit.serialization.DefaultTestJson
  import io.github.nakulov.strata.navigation.Route
  import io.github.nakulov.strata.sample.tabs.note.router.NoteRoute
  import io.github.nakulov.strata.sample.tabs.page.router.PageRoute
  import io.github.nakulov.strata.sample.tabs.shell.router.TabsRoute
  import kotlinx.serialization.json.Json
  import kotlinx.serialization.modules.SerializersModule
  import kotlinx.serialization.modules.polymorphic
  import kotlinx.serialization.modules.subclass

  const val TABS_ROUTE_RESOURCE = "tabs/tabs_route.json"
  const val PAGE_ROUTE_RESOURCE = "tabs/page_route.json"
  const val NOTE_ROUTE_RESOURCE = "tabs/note_route.json"

  // Как в сохранённом дереве: маршрут — полиморфный Route, его имя — в поле type.
  fun makeRoutesJson(): Json {
      return Json(DefaultTestJson) {
          serializersModule = SerializersModule {
              polymorphic(Route::class) {
                  subclass(TabsRoute::class)
                  subclass(PageRoute::class)
                  subclass(NoteRoute::class)
              }
          }
      }
  }

  internal fun makeDeeperPageRoute(): PageRoute {
      return PageRoute(title = FIRST_TAB_TEXT, depth = 1)
  }
  ```

  `TabsScreensSpec.kt` — добавить `import io.github.nakulov.strata.sample.tabs.shell.router.TabsRoute`, `TabsRoute.Container` → `TabsRoute`.

  `TabsRouteSpec.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.tabs.shell.router

  import io.github.nakulov.kotestkit.serialization.withJson
  import io.github.nakulov.strata.navigation.Route
  import io.github.nakulov.strata.sample.tabs.TABS_ROUTE_RESOURCE
  import io.github.nakulov.strata.sample.tabs.makeRoutesJson
  import io.kotest.core.spec.style.BehaviorSpec

  class TabsRouteSpec : BehaviorSpec({
      // Маршрут попадает в сохранённое дерево: образец ловит смену имени и формата.
      withJson(json = makeRoutesJson()) {
          shouldDecodeTest<Route>(resource = TABS_ROUTE_RESOURCE, expected = TabsRoute)
          shouldEncodeTest<Route>(value = TabsRoute, resource = TABS_ROUTE_RESOURCE)
      }
  })
  ```

  `PageRouteSpec.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.tabs.page.router

  import io.github.nakulov.kotestkit.serialization.withJson
  import io.github.nakulov.strata.navigation.Route
  import io.github.nakulov.strata.sample.tabs.PAGE_ROUTE_RESOURCE
  import io.github.nakulov.strata.sample.tabs.makeDeeperPageRoute
  import io.github.nakulov.strata.sample.tabs.makeRoutesJson
  import io.kotest.core.spec.style.BehaviorSpec

  class PageRouteSpec : BehaviorSpec({
      // Маршрут попадает в сохранённое дерево: образец ловит смену имени и формата.
      withJson(json = makeRoutesJson()) {
          shouldDecodeTest<Route>(resource = PAGE_ROUTE_RESOURCE, expected = makeDeeperPageRoute())
          shouldEncodeTest<Route>(value = makeDeeperPageRoute(), resource = PAGE_ROUTE_RESOURCE)
      }
  })
  ```

  `NoteRouteSpec.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.tabs.note.router

  import io.github.nakulov.kotestkit.serialization.withJson
  import io.github.nakulov.strata.navigation.Route
  import io.github.nakulov.strata.sample.tabs.NOTE_ROUTE_RESOURCE
  import io.github.nakulov.strata.sample.tabs.makeRoutesJson
  import io.kotest.core.spec.style.BehaviorSpec

  class NoteRouteSpec : BehaviorSpec({
      // Маршрут попадает в сохранённое дерево: образец ловит смену имени и формата.
      withJson(json = makeRoutesJson()) {
          shouldDecodeTest<Route>(resource = NOTE_ROUTE_RESOURCE, expected = NoteRoute)
          shouldEncodeTest<Route>(value = NoteRoute, resource = NOTE_ROUTE_RESOURCE)
      }
  })
  ```
- [ ] 2. Минимальный код.

  `<tabs>/shell/router/TabsRoute.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.tabs.shell.router

  import io.github.nakulov.strata.navigation.Route
  import kotlinx.serialization.SerialName
  import kotlinx.serialization.Serializable

  /** Маршрут примера «вкладки»: контейнер с двумя вкладками. */
  @Serializable
  @SerialName("tabs")
  data object TabsRoute : Route
  ```

  `<tabs>/page/router/PageRoute.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.tabs.page.router

  import io.github.nakulov.strata.navigation.Route
  import kotlinx.serialization.SerialName
  import kotlinx.serialization.Serializable

  // Имя — с префиксом модуля: Screens приложения держит маршруты всех примеров.
  @Serializable
  @SerialName("tabs_page")
  internal data class PageRoute(
      @SerialName("title")
      val title: String,
      @SerialName("depth")
      val depth: Int,
  ) : Route
  ```

  `<tabs>/note/router/NoteRoute.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.tabs.note.router

  import io.github.nakulov.strata.navigation.Route
  import kotlinx.serialization.SerialName
  import kotlinx.serialization.Serializable

  // Имя — с префиксом модуля: Screens приложения держит маршруты всех примеров.
  @Serializable
  @SerialName("tabs_note")
  internal data object NoteRoute : Route
  ```

  Удалить `<tabs>/TabsRoute.kt`.

  `TabsShell.kt` — добавить `import io.github.nakulov.strata.sample.tabs.page.router.PageRoute`:
  ```diff
  -    return if (tab is TabsRoute.Page) tab.title else ""
  +    return if (tab is PageRoute) tab.title else ""
  ```

  `TabPage.kt` — добавить импорты `note.router.NoteRoute`, `page.router.PageRoute`:
  ```diff
  -internal fun TabPage(route: TabsRoute.Page) {
  +internal fun TabPage(route: PageRoute) {
  ```
  ```diff
  -            modifier = Modifier.clickable { navigator.execute(NavigationCommand.Push(route = TabsRoute.Note)) },
  +            modifier = Modifier.clickable { navigator.execute(NavigationCommand.Push(route = NoteRoute)) },
  ```

  `TabsScreens.kt` целиком:
  ```kotlin
  package io.github.nakulov.strata.sample.tabs

  import io.github.nakulov.strata.navigation.screen.DialogPresentation
  import io.github.nakulov.strata.navigation.screen.ScreenFactory
  import io.github.nakulov.strata.navigation.screen.container
  import io.github.nakulov.strata.navigation.screen.screen
  import io.github.nakulov.strata.sample.tabs.note.router.NoteRoute
  import io.github.nakulov.strata.sample.tabs.page.router.PageRoute
  import io.github.nakulov.strata.sample.tabs.shell.router.TabsRoute

  private const val FIRST_TAB = "Первая"
  private const val SECOND_TAB = "Вторая"
  private const val ROOT_DEPTH = 0

  /**
   * Экраны примера «вкладки» для `Screens` приложения; пример открывается маршрутом [TabsRoute]: две вкладки
   * со своими стеками, панель вкладок и диалог из вкладки.
   */
  fun createTabsScreens(): Set<ScreenFactory<*>> {
      return setOf(
          createContainer(),
          screen<PageRoute> { route -> TabPage(route) },
          screen<NoteRoute>(presentation = DialogPresentation()) { _ -> NoteDialog() },
      )
  }

  private fun createContainer(): ScreenFactory<TabsRoute> {
      return container<TabsRoute>(
          tabsFunction = { _ ->
              listOf(
                  PageRoute(title = FIRST_TAB, depth = ROOT_DEPTH),
                  PageRoute(title = SECOND_TAB, depth = ROOT_DEPTH),
              )
          },
      ) { _, scope -> TabsShell(scope) }
  }
  ```

  Оба `DemoScreens.kt` — импорт `sample.tabs.TabsRoute` заменить на `sample.tabs.shell.router.TabsRoute` (после `createTabsScreens`):
  ```diff
  -                OPEN_TABS_SAMPLE to NavigationCommand.Push(route = TabsRoute.Container),
  +                OPEN_TABS_SAMPLE to NavigationCommand.Push(route = TabsRoute),
  ```
- [ ] 3. Запустить `./gradlew :sample:tabs:desktopTest --tests '*TabsScreensSpec*' --tests '*RouteSpec*'` — `BUILD SUCCESSFUL`
- [ ] 4. Запустить `./gradlew :sample:tabs:check :sample:app-desktop:check :sample:app-android:compileDebugKotlin` — `BUILD SUCCESSFUL`
- [ ] 5. Коммит: «Маршруты примера вкладок — по экранам»

### Приёмка
- [ ] Запустить `./gradlew :sample:tabs:check :sample:app-desktop:check :sample:app-android:compileDebugKotlin` — `BUILD SUCCESSFUL`
- [ ] Что даёт этот PR — проверено: маршрут каждого экрана лежит в его `router/`
- [ ] Крайние случаи обработаны: имена в JSON-образцах — `tabs`, `tabs_page`, `tabs_note`, как до правки

## PR 4: заметка на `StrataScreen`
**Объём:** `sample/tabs/note/` — экран с фичей и тестами; 16 файлов и 1 удалённый

### Задача 8: Фича и Router заметки
- Изменить: `sample/tabs/build.gradle.kts` — зависимости Strata
- Создать: `<tabs>/note/feature/note/model/NoteAction.kt`, `NoteState.kt`; `<tabs>/note/feature/note/NoteActor.kt`, `NoteFeature.kt` — закрытие заметки
- Создать: `<tabs>/note/router/NoteNavigation.kt`, `NoteRouter.kt` — снятие записи
- Создать: `<tabs>/note/view/NoteActions.kt` — действия экрана
- Создать: `<tabsTest>/note/feature/note/NoteFeatureSpec.kt`, `<tabsTest>/note/router/NoteRouterSpec.kt`

- [ ] 1. Тест: закрытие заметки.

  `sample/tabs/build.gradle.kts` — блок `sourceSets` целиком:
  ```kotlin
      sourceSets {
          commonMain.dependencies {
              // ScreenFactory и Route — в API модуля: приложение кладёт фабрики в свой Screens.
              api(projects.strataNavigation)
              implementation(projects.strataCore)
              implementation(projects.strataScreen)
              implementation(libs.compose.foundation)
          }
          // UI-тесты Compose — только на десктопе: Android host-тестам нужен Robolectric.
          getByName(/* name = */ "desktopTest").dependencies {
              implementation(projects.strataCoreTest)
              implementation(projects.strataNavigationTest)
              implementation(libs.kotestkit.serialization)
              implementation(libs.kotlinx.coroutines.test)
              implementation(libs.kotlinx.serialization.json)
              implementation(libs.compose.ui.test)
              implementation(compose.desktop.currentOs)
          }
      }
  ```

  `NoteFeatureSpec.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.tabs.note.feature.note

  import io.github.nakulov.kotestkit.then
  import io.github.nakulov.kotestkit.`when`
  import io.github.nakulov.strata.core.accept
  import io.github.nakulov.strata.core.test.test
  import io.github.nakulov.strata.sample.tabs.note.feature.note.model.NoteAction
  import io.github.nakulov.strata.sample.tabs.note.feature.note.model.NoteState
  import io.github.nakulov.strata.sample.tabs.note.router.NoteNavigation
  import io.kotest.core.spec.IsolationMode
  import io.kotest.core.spec.style.BehaviorSpec
  import io.kotest.matchers.shouldBe
  import io.mockk.justRun
  import io.mockk.mockk
  import io.mockk.verifySequence
  import kotlinx.coroutines.ExperimentalCoroutinesApi
  import kotlinx.coroutines.test.advanceUntilIdle
  import kotlinx.coroutines.test.runTest

  @OptIn(ExperimentalCoroutinesApi::class)
  class NoteFeatureSpec : BehaviorSpec({
      isolationMode = IsolationMode.InstancePerRoot

      val newsConsumer = mockk<(List<NoteNavigation>) -> Unit> {
          justRun { this@mockk(any()) }
      }
      val feature = NoteFeature()

      given(name = "заметку закрыли") {
          `when` {
              runTest {
                  feature.test(this) { news ->
                      accept(NoteAction.Close)
                      advanceUntilIdle()
                      newsConsumer(news)
                  }
              }
              then {
                  verifySequence { newsConsumer(listOf(NoteNavigation.Closed)) }
                  feature.state
                      .value shouldBe NoteState(text = "Заметка поверх вкладок")
              }
          }
      }
  })
  ```

  `NoteRouterSpec.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.tabs.note.router

  import io.github.nakulov.kotestkit.then
  import io.github.nakulov.kotestkit.`when`
  import io.github.nakulov.strata.navigation.command.NavigationCommand
  import io.github.nakulov.strata.navigation.test.RecordingNavigator
  import io.github.nakulov.strata.screen.log.StrataScreenLogger
  import io.kotest.core.spec.IsolationMode
  import io.kotest.core.spec.style.BehaviorSpec
  import io.kotest.matchers.shouldBe
  import io.mockk.mockk

  class NoteRouterSpec : BehaviorSpec({
      isolationMode = IsolationMode.InstancePerRoot

      // Мок без заглушек: предупреждение экрана роняет тест.
      val logger = mockk<StrataScreenLogger>()
      val navigator = RecordingNavigator()
      val router = NoteRouter(navigator, logger)

      given(name = "заметка закрыта") {
          `when` {
              router.onNavigation(NoteNavigation.Closed)
              then {
                  navigator.commands shouldBe listOf(NavigationCommand.Pop())
              }
          }
      }
  })
  ```
- [ ] 2. Минимальный код.

  `NoteAction.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.tabs.note.feature.note.model

  import io.github.nakulov.strata.core.action.Action
  import io.github.nakulov.strata.core.action.Wish

  internal sealed interface NoteAction : Action {

      data object Close : NoteAction, Wish
  }
  ```

  `NoteState.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.tabs.note.feature.note.model

  // Не сохраняется: текст задан фичей и не меняется.
  internal data class NoteState(
      val text: String,
  )
  ```

  `NoteActor.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.tabs.note.feature.note

  import io.github.nakulov.strata.core.actor.Actor
  import io.github.nakulov.strata.core.actor.Strategy
  import io.github.nakulov.strata.sample.tabs.note.feature.note.model.NoteAction
  import io.github.nakulov.strata.sample.tabs.note.feature.note.model.NoteState
  import kotlinx.coroutines.flow.flowOf

  // Пример без загрузки: Effect — само действие.
  internal class NoteActor : Actor<NoteAction, NoteState, NoteAction>() {

      init {
          on<NoteAction.Close>(Strategy.Sequential, errorFunction = { _ -> null }) { action, _ -> flowOf(action) }
      }
  }
  ```

  `NoteFeature.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.tabs.note.feature.note

  import io.github.nakulov.strata.core.Feature
  import io.github.nakulov.strata.core.processor.Reaction
  import io.github.nakulov.strata.sample.tabs.note.feature.note.model.NoteAction
  import io.github.nakulov.strata.sample.tabs.note.feature.note.model.NoteState
  import io.github.nakulov.strata.sample.tabs.note.router.NoteNavigation

  private const val NOTE = "Заметка поверх вкладок"

  // Фича заметки: закрытие — News в Router. О том, что экран показан диалогом, фича не знает.
  internal class NoteFeature :
      Feature<NoteAction, NoteState, NoteAction, NoteNavigation>(
          initialState = NoteState(text = NOTE),
          actor = NoteActor(),
          reducer = { state, _ -> state },
          postProcessor = { _, effect ->
              when (effect) {
                  is NoteAction.Close -> listOf(Reaction.Out(news = NoteNavigation.Closed))
              }
          },
      )
  ```

  `NoteNavigation.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.tabs.note.router

  import io.github.nakulov.strata.screen.news.NavigationNews

  internal sealed interface NoteNavigation : NavigationNews {

      data object Closed : NoteNavigation
  }
  ```

  `NoteRouter.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.tabs.note.router

  import io.github.nakulov.strata.navigation.command.NavigationCommand
  import io.github.nakulov.strata.navigation.holder.Navigator
  import io.github.nakulov.strata.sample.tabs.note.view.NoteActions
  import io.github.nakulov.strata.screen.log.StrataScreenLogger
  import io.github.nakulov.strata.screen.news.Router

  // Router заметки: снимает свою запись без результата.
  internal class NoteRouter(
      private val navigator: Navigator,
      logger: StrataScreenLogger,
  ) : Router<NoteNavigation, NoteActions>(
      navigationClass = NoteNavigation::class,
      logger = logger,
  ) {

      override fun onNavigation(news: NoteNavigation) {
          when (news) {
              is NoteNavigation.Closed -> navigator.execute(NavigationCommand.Pop())
          }
      }
  }
  ```

  `NoteActions.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.tabs.note.view

  import io.github.nakulov.strata.screen.view.ViewActions

  internal interface NoteActions : ViewActions {

      fun close()
  }
  ```
- [ ] 3. Запустить `./gradlew :sample:tabs:desktopTest --tests '*NoteFeatureSpec*' --tests '*NoteRouterSpec*'` — `BUILD SUCCESSFUL`
- [ ] 4. Запустить `./gradlew :sample:tabs:check` — `BUILD SUCCESSFUL`
- [ ] 5. Коммит: «Фича и Router заметки»

### Задача 9: Экран заметки
Рефакторинг: сценарии «заметка из вкладки» и «заметка закрыта» остаются с прежними проверками.
- Создать: `<tabs>/note/NoteScreen.kt`, `<tabs>/note/viewmodel/NoteViewModel.kt`, `<tabs>/note/view/NoteView.kt`, `<tabs>/note/view/model/NoteViewState.kt`
- Изменить: `<tabs>/TabsScreens.kt` — регистрация
- Удалить: `<tabs>/NoteDialog.kt`
- Изменить: `<tabsTest>/TabsScreensSpec.kt` — подмена `Dispatchers.Main`

- [ ] 1. Тест: `TabsScreensSpec.kt` — импорты `kotlinx.coroutines.Dispatchers`, `kotlinx.coroutines.ExperimentalCoroutinesApi`, `kotlinx.coroutines.test.UnconfinedTestDispatcher`, `kotlinx.coroutines.test.resetMain`, `kotlinx.coroutines.test.setMain`; сценарии не меняются:
  ```diff
  -@OptIn(ExperimentalTestApi::class)
  +@OptIn(ExperimentalTestApi::class, ExperimentalCoroutinesApi::class)
   class TabsScreensSpec : BehaviorSpec({
       isolationMode = IsolationMode.InstancePerRoot

  +    // Main нужен StrataView и viewModelScope; на десктопе его нет — подмена до теста, как в WizardScreensSpec.
  +    Dispatchers.setMain(UnconfinedTestDispatcher())
  +    afterSpec { Dispatchers.resetMain() }
  +
  ```
- [ ] 2. Минимальный код.

  `NoteViewState.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.tabs.note.view.model

  import io.github.nakulov.strata.screen.view.ViewState

  internal data class NoteViewState(
      val text: String,
  ) : ViewState
  ```

  `NoteView.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.tabs.note.view

  import androidx.compose.foundation.background
  import androidx.compose.foundation.clickable
  import androidx.compose.foundation.layout.Column
  import androidx.compose.foundation.layout.padding
  import androidx.compose.foundation.text.BasicText
  import androidx.compose.runtime.Composable
  import androidx.compose.ui.Modifier
  import androidx.compose.ui.graphics.Color
  import androidx.compose.ui.unit.dp
  import io.github.nakulov.strata.sample.tabs.note.view.model.NoteViewState
  import io.github.nakulov.strata.screen.news.NoEvents
  import io.github.nakulov.strata.screen.view.StrataView

  private const val DIALOG_PADDING = 16
  private const val CLOSE = "Закрыть"

  // Фон свой: DialogPresentation показывает содержимое без подложки.
  internal class NoteView : StrataView<NoteViewState, NoEvents, NoteActions>() {

      @Composable
      override fun Content(state: NoteViewState, actions: NoteActions) {
          Column(
              modifier = Modifier.background(Color.White)
                  .padding(all = DIALOG_PADDING.dp),
          ) {
              BasicText(text = state.text)
              BasicText(text = CLOSE, modifier = Modifier.clickable { actions.close() })
          }
      }
  }
  ```

  `NoteViewModel.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.tabs.note.viewmodel

  import io.github.nakulov.strata.core.accept
  import io.github.nakulov.strata.sample.tabs.note.feature.note.NoteFeature
  import io.github.nakulov.strata.sample.tabs.note.feature.note.model.NoteAction
  import io.github.nakulov.strata.sample.tabs.note.router.NoteRouter
  import io.github.nakulov.strata.sample.tabs.note.view.NoteActions
  import io.github.nakulov.strata.sample.tabs.note.view.model.NoteViewState
  import io.github.nakulov.strata.screen.news.NoEvents
  import io.github.nakulov.strata.screen.viewmodel.StrataViewModel
  import io.github.nakulov.strata.screen.viewmodel.viewStateOf
  import kotlinx.coroutines.flow.StateFlow

  internal class NoteViewModel(
      private val feature: NoteFeature,
  ) : StrataViewModel<NoteViewState, NoEvents, NoteActions, NoteRouter>(
      features = listOf(feature),
      eventClass = NoEvents::class,
  ),
      NoteActions {

      override val viewState: StateFlow<NoteViewState> = viewStateOf(feature) { state ->
          NoteViewState(text = state.text)
      }

      override val actions: NoteActions
          get() = this

      override fun close() {
          feature.accept(NoteAction.Close)
      }
  }
  ```

  `NoteScreen.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.tabs.note

  import io.github.nakulov.strata.navigation.holder.Navigator
  import io.github.nakulov.strata.sample.tabs.note.feature.note.NoteFeature
  import io.github.nakulov.strata.sample.tabs.note.router.NoteRouter
  import io.github.nakulov.strata.sample.tabs.note.view.NoteActions
  import io.github.nakulov.strata.sample.tabs.note.view.NoteView
  import io.github.nakulov.strata.sample.tabs.note.view.model.NoteViewState
  import io.github.nakulov.strata.sample.tabs.note.viewmodel.NoteViewModel
  import io.github.nakulov.strata.screen.host.StrataScreen
  import io.github.nakulov.strata.screen.log.StrataScreenLogger
  import io.github.nakulov.strata.screen.news.NoEvents
  import io.github.nakulov.strata.screen.view.StrataView

  internal class NoteScreen :
      StrataScreen<NoteViewState, NoEvents, NoteActions, NoteRouter, NoteViewModel>(
          viewModelClass = NoteViewModel::class,
      ) {

      override val view: StrataView<NoteViewState, NoEvents, NoteActions> = NoteView()

      override fun createViewModel(): NoteViewModel {
          return NoteViewModel(NoteFeature())
      }

      override fun createRouter(navigator: Navigator, logger: StrataScreenLogger): NoteRouter {
          return NoteRouter(navigator, logger)
      }
  }
  ```

  `TabsScreens.kt` — добавить импорты `androidx.compose.runtime.remember`, `io.github.nakulov.strata.sample.tabs.note.NoteScreen`:
  ```diff
  -        screen<NoteRoute>(presentation = DialogPresentation()) { _ -> NoteDialog() },
  +        screen<NoteRoute>(presentation = DialogPresentation()) { _ ->
  +            val noteScreen = remember { NoteScreen() }
  +            noteScreen.Content()
  +        },
  ```

  Удалить `<tabs>/NoteDialog.kt`.
- [ ] 3. Запустить `./gradlew :sample:tabs:desktopTest --tests '*TabsScreensSpec*'` — `BUILD SUCCESSFUL`
- [ ] 4. Запустить `./gradlew :sample:tabs:check` — `BUILD SUCCESSFUL`
- [ ] 5. Коммит: «Заметка — на StrataScreen»

### Приёмка
- [ ] Запустить `./gradlew :sample:tabs:check :sample:app-desktop:check :sample:app-android:compileDebugKotlin` — `BUILD SUCCESSFUL`
- [ ] Что даёт этот PR — проверено: заметку закрывает News, а не View
- [ ] Крайние случаи обработаны: после закрытия видна страница вкладки (прежний сценарий)

## PR 5: страница на `StrataScreen`
**Объём:** `sample/tabs/page/` — экран с фичей, сохранением и тестами; 20 файлов и 1 удалённый

### Задача 10: Фича и Router страницы
- Создать: `<tabs>/page/feature/page/model/PageAction.kt`, `PageState.kt`; `<tabs>/page/feature/page/PageActor.kt`, `PageReducer.kt`, `PageFeature.kt` — счёт и переходы
- Создать: `<tabs>/page/feature/page/saving/PageSaved.kt`, `PageSaver.kt` — сохранение счёта
- Создать: `<tabs>/page/router/PageNavigation.kt`, `PageRouter.kt`; `<tabs>/page/view/PageActions.kt`
- Создать: `<tabsTest>/page/feature/page/PageFeatureSpec.kt`, `PageFeatureSpecData.kt`, `<tabsTest>/page/feature/page/saving/PageSaverSpec.kt`, `PageSaverSpecData.kt`, `<tabsTest>/page/router/PageRouterSpec.kt`

- [ ] 1. Тест: счёт, глубина следующей страницы, заметка, сохранение.

  `PageFeatureSpecData.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.tabs.page.feature.page

  import io.github.nakulov.strata.sample.tabs.page.feature.page.model.PageState
  import io.github.nakulov.strata.sample.tabs.page.router.PageNavigation

  const val PAGE_TITLE = "Первая"
  const val PAGE_DEPTH = 2

  internal fun makeOpenedPage(): PageState {
      return makePage(count = 0)
  }

  internal fun makeIncrementedPage(): PageState {
      return makePage(count = 1)
  }

  internal fun makeDeeperAndNoteNews(): List<PageNavigation> {
      return listOf(PageNavigation.OpenPage(title = PAGE_TITLE, depth = 3), PageNavigation.OpenNote)
  }

  private fun makePage(count: Int): PageState {
      return PageState(
          title = PAGE_TITLE,
          depth = PAGE_DEPTH,
          count = count,
      )
  }
  ```

  `PageFeatureSpec.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.tabs.page.feature.page

  import io.github.nakulov.kotestkit.then
  import io.github.nakulov.kotestkit.`when`
  import io.github.nakulov.strata.core.accept
  import io.github.nakulov.strata.core.test.test
  import io.github.nakulov.strata.sample.tabs.page.feature.page.model.PageAction
  import io.github.nakulov.strata.sample.tabs.page.router.PageNavigation
  import io.kotest.core.spec.IsolationMode
  import io.kotest.core.spec.style.BehaviorSpec
  import io.kotest.matchers.shouldBe
  import io.mockk.justRun
  import io.mockk.mockk
  import io.mockk.verifySequence
  import kotlinx.coroutines.ExperimentalCoroutinesApi
  import kotlinx.coroutines.test.advanceUntilIdle
  import kotlinx.coroutines.test.runTest

  @OptIn(ExperimentalCoroutinesApi::class)
  class PageFeatureSpec : BehaviorSpec({
      isolationMode = IsolationMode.InstancePerRoot

      val newsConsumer = mockk<(List<PageNavigation>) -> Unit> {
          justRun { this@mockk(any()) }
      }
      val feature = PageFeature(title = PAGE_TITLE, depth = PAGE_DEPTH)

      given(name = "плюс один") {
          `when` {
              runTest {
                  feature.test(this) { news ->
                      accept(PageAction.Increment)
                      advanceUntilIdle()
                      newsConsumer(news)
                  }
              }
              then {
                  verifySequence { newsConsumer(emptyList()) }
                  feature.state
                      .value shouldBe makeIncrementedPage()
              }
          }
      }

      given(name = "открыта страница глубже, затем заметка") {
          `when` {
              runTest {
                  feature.test(this) { news ->
                      accept(PageAction.OpenDeeper)
                      accept(PageAction.OpenNote)
                      advanceUntilIdle()
                      newsConsumer(news)
                  }
              }
              then {
                  verifySequence { newsConsumer(makeDeeperAndNoteNews()) }
                  feature.state
                      .value shouldBe makeOpenedPage()
              }
          }
      }
  })
  ```

  `PageSaverSpecData.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.tabs.page.feature.page.saving

  import io.github.nakulov.strata.sample.tabs.page.feature.page.model.PageState

  internal fun makeNewPage(): PageState {
      return makePage(count = 0)
  }

  internal fun makeCountedPage(): PageState {
      return makePage(count = 2)
  }

  private fun makePage(count: Int): PageState {
      return PageState(
          title = "Первая",
          depth = 1,
          count = count,
      )
  }
  ```

  `PageSaverSpec.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.tabs.page.feature.page.saving

  import io.github.nakulov.kotestkit.TestOptions
  import io.github.nakulov.kotestkit.shouldReturnTest
  import io.kotest.core.spec.style.BehaviorSpec

  class PageSaverSpec : BehaviorSpec({
      val saver = PageSaver()

      shouldReturnTest(expected = PageSaved(count = 2), options = TestOptions(name = "save отдаёт только счёт")) {
          saver.save(makeCountedPage())
      }

      shouldReturnTest(
          expected = makeCountedPage(),
          options = TestOptions(name = "restore берёт счёт, остальное — из маршрута"),
      ) {
          saver.restore(initial = makeNewPage(), saved = PageSaved(count = 2))
      }
  })
  ```

  `PageRouterSpec.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.tabs.page.router

  import io.github.nakulov.kotestkit.then
  import io.github.nakulov.kotestkit.`when`
  import io.github.nakulov.strata.navigation.command.NavigationCommand
  import io.github.nakulov.strata.navigation.test.RecordingNavigator
  import io.github.nakulov.strata.sample.tabs.note.router.NoteRoute
  import io.github.nakulov.strata.screen.log.StrataScreenLogger
  import io.kotest.core.spec.IsolationMode
  import io.kotest.core.spec.style.BehaviorSpec
  import io.kotest.matchers.shouldBe
  import io.mockk.mockk

  private const val PAGE_TITLE = "Первая"
  private const val PAGE_DEPTH = 3

  class PageRouterSpec : BehaviorSpec({
      isolationMode = IsolationMode.InstancePerRoot

      // Мок без заглушек: предупреждение экрана роняет тест.
      val logger = mockk<StrataScreenLogger>()
      val navigator = RecordingNavigator()
      val router = PageRouter(navigator, logger)

      given(name = "открыта страница глубже") {
          `when` {
              router.onNavigation(PageNavigation.OpenPage(title = PAGE_TITLE, depth = PAGE_DEPTH))
              then {
                  navigator.commands shouldBe listOf(
                      NavigationCommand.Push(route = PageRoute(title = PAGE_TITLE, depth = PAGE_DEPTH)),
                  )
              }
          }
      }

      given(name = "открыта заметка") {
          `when` {
              router.onNavigation(PageNavigation.OpenNote)
              then {
                  navigator.commands shouldBe listOf(NavigationCommand.Push(route = NoteRoute))
              }
          }
      }
  })
  ```
- [ ] 2. Минимальный код.

  `PageAction.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.tabs.page.feature.page.model

  import io.github.nakulov.strata.core.action.Action
  import io.github.nakulov.strata.core.action.Wish

  internal sealed interface PageAction : Action {

      data object Increment : PageAction, Wish

      data object OpenDeeper : PageAction, Wish

      data object OpenNote : PageAction, Wish
  }
  ```

  `PageState.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.tabs.page.feature.page.model

  internal data class PageState(
      val title: String,
      val depth: Int,
      val count: Int,
  )
  ```

  `PageActor.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.tabs.page.feature.page

  import io.github.nakulov.strata.core.actor.Actor
  import io.github.nakulov.strata.core.actor.Strategy
  import io.github.nakulov.strata.sample.tabs.page.feature.page.model.PageAction
  import io.github.nakulov.strata.sample.tabs.page.feature.page.model.PageState
  import kotlinx.coroutines.flow.flowOf

  // Пример без загрузки: Effect — само действие.
  internal class PageActor : Actor<PageAction, PageState, PageAction>() {

      init {
          on<PageAction.Increment>(Strategy.Sequential, errorFunction = { _ -> null }) { action, _ -> flowOf(action) }
          on<PageAction.OpenDeeper>(Strategy.Sequential, errorFunction = { _ -> null }) { action, _ -> flowOf(action) }
          on<PageAction.OpenNote>(Strategy.Sequential, errorFunction = { _ -> null }) { action, _ -> flowOf(action) }
      }
  }
  ```
  Общей функции `passThrough`, как в `CounterActor`, здесь нет: kover считает тело `inline`-функции непокрытым, порог модуля — 100.

  `PageReducer.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.tabs.page.feature.page

  import io.github.nakulov.strata.core.Reducer
  import io.github.nakulov.strata.sample.tabs.page.feature.page.model.PageAction
  import io.github.nakulov.strata.sample.tabs.page.feature.page.model.PageState

  internal object PageReducer : Reducer<PageState, PageAction> {

      override fun reduce(state: PageState, effect: PageAction): PageState {
          return when (effect) {
              is PageAction.Increment -> state.copy(count = state.count + 1)
              is PageAction.OpenDeeper -> state
              is PageAction.OpenNote -> state
          }
      }
  }
  ```

  `PageSaved.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.tabs.page.feature.page.saving

  import kotlinx.serialization.SerialName
  import kotlinx.serialization.Serializable

  @Serializable
  internal data class PageSaved(
      @SerialName("count")
      val count: Int,
  )
  ```

  `PageSaver.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.tabs.page.feature.page.saving

  import io.github.nakulov.strata.core.saving.Saver
  import io.github.nakulov.strata.sample.tabs.page.feature.page.model.PageState
  import kotlinx.serialization.serializer

  // Название и глубина не сохраняются: они приходят из маршрута страницы.
  internal class PageSaver : Saver<PageState, PageSaved>(serializer<PageSaved>()) {

      override fun save(state: PageState): PageSaved {
          return PageSaved(count = state.count)
      }

      override fun restore(initial: PageState, saved: PageSaved): PageState {
          return initial.copy(count = saved.count)
      }
  }
  ```

  `PageFeature.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.tabs.page.feature.page

  import io.github.nakulov.strata.core.Feature
  import io.github.nakulov.strata.core.processor.Reaction
  import io.github.nakulov.strata.sample.tabs.page.feature.page.model.PageAction
  import io.github.nakulov.strata.sample.tabs.page.feature.page.model.PageState
  import io.github.nakulov.strata.sample.tabs.page.feature.page.saving.PageSaver
  import io.github.nakulov.strata.sample.tabs.page.router.PageNavigation

  // Фича страницы: счёт сохраняется, глубину следующей страницы считает она, а не Router.
  internal class PageFeature(
      title: String,
      depth: Int,
  ) : Feature<PageAction, PageState, PageAction, PageNavigation>(
      initialState = PageState(
          title = title,
          depth = depth,
          count = 0,
      ),
      actor = PageActor(),
      reducer = PageReducer,
      postProcessor = { state, effect ->
          when (effect) {
              is PageAction.Increment -> emptyList()
              is PageAction.OpenDeeper -> listOf(Reaction.Out(news = createOpenDeeper(state)))
              is PageAction.OpenNote -> listOf(Reaction.Out(news = PageNavigation.OpenNote))
          }
      },
      saver = PageSaver(),
  )

  private fun createOpenDeeper(state: PageState): PageNavigation {
      return PageNavigation.OpenPage(title = state.title, depth = state.depth + 1)
  }
  ```

  `PageNavigation.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.tabs.page.router

  import io.github.nakulov.strata.screen.news.NavigationNews

  internal sealed interface PageNavigation : NavigationNews {

      data class OpenPage(
          val title: String,
          val depth: Int,
      ) : PageNavigation

      data object OpenNote : PageNavigation
  }
  ```

  `PageRouter.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.tabs.page.router

  import io.github.nakulov.strata.navigation.Route
  import io.github.nakulov.strata.navigation.command.NavigationCommand
  import io.github.nakulov.strata.navigation.holder.Navigator
  import io.github.nakulov.strata.sample.tabs.note.router.NoteRoute
  import io.github.nakulov.strata.sample.tabs.page.view.PageActions
  import io.github.nakulov.strata.screen.log.StrataScreenLogger
  import io.github.nakulov.strata.screen.news.Router

  // Router страницы: следующая страница и заметка ложатся в стек её вкладки.
  internal class PageRouter(
      private val navigator: Navigator,
      logger: StrataScreenLogger,
  ) : Router<PageNavigation, PageActions>(
      navigationClass = PageNavigation::class,
      logger = logger,
  ) {

      override fun onNavigation(news: PageNavigation) {
          when (news) {
              is PageNavigation.OpenPage -> push(PageRoute(title = news.title, depth = news.depth))
              is PageNavigation.OpenNote -> push(NoteRoute)
          }
      }

      private fun push(route: Route) {
          navigator.execute(NavigationCommand.Push(route = route))
      }
  }
  ```

  `PageActions.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.tabs.page.view

  import io.github.nakulov.strata.screen.view.ViewActions

  internal interface PageActions : ViewActions {

      fun increment()

      fun openDeeper()

      fun openNote()
  }
  ```
- [ ] 3. Запустить `./gradlew :sample:tabs:desktopTest --tests '*PageFeatureSpec*' --tests '*PageSaverSpec*' --tests '*PageRouterSpec*'` — `BUILD SUCCESSFUL`
- [ ] 4. Запустить `./gradlew :sample:tabs:check` — `BUILD SUCCESSFUL`
- [ ] 5. Коммит: «Фича и Router страницы вкладки»

### Задача 11: Экран страницы
Рефакторинг: сценарии счёта и перехода вглубь остаются с прежними проверками.
- Создать: `<tabs>/page/PageScreen.kt`, `<tabs>/page/viewmodel/PageViewModel.kt`, `<tabs>/page/view/PageView.kt`, `<tabs>/page/view/model/PageViewState.kt`
- Изменить: `<tabs>/TabsScreens.kt` — регистрация
- Удалить: `<tabs>/TabPage.kt`

- [ ] 1. Тест: новый не нужен — сценарии `TabsScreensSpec` про счёт, глубину и заметку закрывают экран.
- [ ] 2. Минимальный код.

  `PageViewState.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.tabs.page.view.model

  import io.github.nakulov.strata.screen.view.ViewState

  internal data class PageViewState(
      val title: String,
      val depth: Int,
      val count: Int,
  ) : ViewState
  ```

  `PageView.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.tabs.page.view

  import androidx.compose.foundation.background
  import androidx.compose.foundation.clickable
  import androidx.compose.foundation.layout.Column
  import androidx.compose.foundation.layout.fillMaxSize
  import androidx.compose.foundation.layout.padding
  import androidx.compose.foundation.text.BasicText
  import androidx.compose.runtime.Composable
  import androidx.compose.ui.Modifier
  import androidx.compose.ui.graphics.Color
  import androidx.compose.ui.unit.dp
  import io.github.nakulov.strata.sample.tabs.page.view.model.PageViewState
  import io.github.nakulov.strata.screen.news.NoEvents
  import io.github.nakulov.strata.screen.view.StrataView

  private const val SCREEN_PADDING = 16
  private const val DEPTH_SEPARATOR = " · глубина "
  private const val COUNT_PREFIX = "Счёт: "
  private const val INCREMENT = "Плюс один"
  private const val DEEPER = "Глубже"
  private const val OPEN_NOTE = "Заметка"

  // Страница вкладки: «Глубже» кладёт страницу в стек вкладки, «Заметка» открывает диалог поверх оболочки.
  internal class PageView : StrataView<PageViewState, NoEvents, PageActions>() {

      @Composable
      override fun Content(state: PageViewState, actions: PageActions) {
          Column(
              modifier = Modifier.fillMaxSize()
                  .background(Color.White)
                  .padding(all = SCREEN_PADDING.dp),
          ) {
              BasicText(text = state.title + DEPTH_SEPARATOR + state.depth)
              BasicText(text = COUNT_PREFIX + state.count)
              BasicText(text = INCREMENT, modifier = Modifier.clickable { actions.increment() })
              BasicText(text = DEEPER, modifier = Modifier.clickable { actions.openDeeper() })
              BasicText(text = OPEN_NOTE, modifier = Modifier.clickable { actions.openNote() })
          }
      }
  }
  ```

  `PageViewModel.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.tabs.page.viewmodel

  import io.github.nakulov.strata.core.accept
  import io.github.nakulov.strata.sample.tabs.page.feature.page.PageFeature
  import io.github.nakulov.strata.sample.tabs.page.feature.page.model.PageAction
  import io.github.nakulov.strata.sample.tabs.page.router.PageRouter
  import io.github.nakulov.strata.sample.tabs.page.view.PageActions
  import io.github.nakulov.strata.sample.tabs.page.view.model.PageViewState
  import io.github.nakulov.strata.screen.news.NoEvents
  import io.github.nakulov.strata.screen.viewmodel.StrataViewModel
  import io.github.nakulov.strata.screen.viewmodel.viewStateOf
  import kotlinx.coroutines.flow.StateFlow

  internal class PageViewModel(
      private val feature: PageFeature,
  ) : StrataViewModel<PageViewState, NoEvents, PageActions, PageRouter>(
      features = listOf(feature),
      eventClass = NoEvents::class,
  ),
      PageActions {

      override val viewState: StateFlow<PageViewState> = viewStateOf(feature) { state ->
          PageViewState(
              title = state.title,
              depth = state.depth,
              count = state.count,
          )
      }

      override val actions: PageActions
          get() = this

      override fun increment() {
          feature.accept(PageAction.Increment)
      }

      override fun openDeeper() {
          feature.accept(PageAction.OpenDeeper)
      }

      override fun openNote() {
          feature.accept(PageAction.OpenNote)
      }
  }
  ```

  `PageScreen.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.tabs.page

  import io.github.nakulov.strata.navigation.holder.Navigator
  import io.github.nakulov.strata.sample.tabs.page.feature.page.PageFeature
  import io.github.nakulov.strata.sample.tabs.page.router.PageRoute
  import io.github.nakulov.strata.sample.tabs.page.router.PageRouter
  import io.github.nakulov.strata.sample.tabs.page.view.PageActions
  import io.github.nakulov.strata.sample.tabs.page.view.PageView
  import io.github.nakulov.strata.sample.tabs.page.view.model.PageViewState
  import io.github.nakulov.strata.sample.tabs.page.viewmodel.PageViewModel
  import io.github.nakulov.strata.screen.host.StrataScreen
  import io.github.nakulov.strata.screen.log.StrataScreenLogger
  import io.github.nakulov.strata.screen.news.NoEvents
  import io.github.nakulov.strata.screen.view.StrataView

  internal class PageScreen(
      private val route: PageRoute,
  ) : StrataScreen<PageViewState, NoEvents, PageActions, PageRouter, PageViewModel>(
      viewModelClass = PageViewModel::class,
  ) {

      override val view: StrataView<PageViewState, NoEvents, PageActions> = PageView()

      override fun createViewModel(): PageViewModel {
          return PageViewModel(PageFeature(route.title, route.depth))
      }

      override fun createRouter(navigator: Navigator, logger: StrataScreenLogger): PageRouter {
          return PageRouter(navigator, logger)
      }
  }
  ```

  `TabsScreens.kt` — добавить импорт `io.github.nakulov.strata.sample.tabs.page.PageScreen`:
  ```diff
  -        screen<PageRoute> { route -> TabPage(route) },
  +        screen<PageRoute> { route ->
  +            val pageScreen = remember { PageScreen(route) }
  +            pageScreen.Content()
  +        },
  ```

  Удалить `<tabs>/TabPage.kt`.
- [ ] 3. Запустить `./gradlew :sample:tabs:desktopTest --tests '*TabsScreensSpec*'` — `BUILD SUCCESSFUL`
- [ ] 4. Запустить `./gradlew :sample:tabs:check` — `BUILD SUCCESSFUL`
- [ ] 5. Коммит: «Страница вкладки — на StrataScreen»

### Приёмка
- [ ] Запустить `./gradlew :sample:tabs:check :sample:app-desktop:check :sample:app-android:compileDebugKotlin` — `BUILD SUCCESSFUL`
- [ ] Что даёт этот PR — проверено: счёт и переходы страницы идут через её фичу
- [ ] Крайние случаи обработаны: счёт фоновой вкладки возвращается (прежний сценарий)

## PR 6: оболочка вкладок на `StrataContainerScreen`
**Объём:** `sample/tabs/shell/` — экран-контейнер с панелью и тестами; 20 файлов и 1 удалённый

### Задача 12: Фича и Router оболочки
- Создать: `<tabs>/shell/feature/tabs/model/TabItem.kt`, `TabsAction.kt`, `TabsState.kt`; `<tabs>/shell/feature/tabs/TabsActor.kt`, `TabsFeature.kt` — выбор вкладки
- Создать: `<tabs>/shell/router/TabsNavigation.kt`, `TabsRouter.kt`; `<tabs>/shell/view/TabsActions.kt`
- Создать: `<tabsTest>/shell/feature/tabs/TabsFeatureSpec.kt`, `<tabsTest>/shell/router/TabsRouterSpec.kt`

- [ ] 1. Тест: выбор вкладки.

  `TabsFeatureSpec.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.tabs.shell.feature.tabs

  import io.github.nakulov.kotestkit.then
  import io.github.nakulov.kotestkit.`when`
  import io.github.nakulov.strata.core.accept
  import io.github.nakulov.strata.core.test.test
  import io.github.nakulov.strata.sample.tabs.shell.feature.tabs.model.TabItem
  import io.github.nakulov.strata.sample.tabs.shell.feature.tabs.model.TabsAction
  import io.github.nakulov.strata.sample.tabs.shell.feature.tabs.model.TabsState
  import io.github.nakulov.strata.sample.tabs.shell.router.TabsNavigation
  import io.github.nakulov.strata.sample.tabs.shell.router.TabsRoute
  import io.kotest.core.spec.IsolationMode
  import io.kotest.core.spec.style.BehaviorSpec
  import io.kotest.matchers.shouldBe
  import io.mockk.justRun
  import io.mockk.mockk
  import io.mockk.verifySequence
  import kotlinx.coroutines.ExperimentalCoroutinesApi
  import kotlinx.coroutines.test.advanceUntilIdle
  import kotlinx.coroutines.test.runTest

  @OptIn(ExperimentalCoroutinesApi::class)
  class TabsFeatureSpec : BehaviorSpec({
      isolationMode = IsolationMode.InstancePerRoot

      val newsConsumer = mockk<(List<TabsNavigation>) -> Unit> {
          justRun { this@mockk(any()) }
      }
      val tabs = listOf(TabItem(title = "Вкладка", route = TabsRoute))
      val feature = TabsFeature(tabs)

      given(name = "выбрана вкладка") {
          `when` {
              runTest {
                  feature.test(this) { news ->
                      accept(TabsAction.Select(tab = TabsRoute))
                      advanceUntilIdle()
                      newsConsumer(news)
                  }
              }
              then {
                  verifySequence { newsConsumer(listOf(TabsNavigation.SelectTab(tab = TabsRoute))) }
                  feature.state
                      .value shouldBe TabsState(tabs = tabs)
              }
          }
      }
  })
  ```

  `TabsRouterSpec.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.tabs.shell.router

  import io.github.nakulov.kotestkit.then
  import io.github.nakulov.kotestkit.`when`
  import io.github.nakulov.strata.navigation.command.NavigationCommand
  import io.github.nakulov.strata.navigation.test.RecordingNavigator
  import io.github.nakulov.strata.screen.log.StrataScreenLogger
  import io.kotest.core.spec.IsolationMode
  import io.kotest.core.spec.style.BehaviorSpec
  import io.kotest.matchers.shouldBe
  import io.mockk.mockk

  class TabsRouterSpec : BehaviorSpec({
      isolationMode = IsolationMode.InstancePerRoot

      // Мок без заглушек: предупреждение экрана роняет тест.
      val logger = mockk<StrataScreenLogger>()
      val navigator = RecordingNavigator()
      val router = TabsRouter(navigator, logger)

      given(name = "выбрана вкладка") {
          `when` {
              router.onNavigation(TabsNavigation.SelectTab(tab = TabsRoute))
              then {
                  navigator.commands shouldBe listOf(NavigationCommand.SelectTab(tab = TabsRoute))
              }
          }
      }
  })
  ```
- [ ] 2. Минимальный код.

  `TabItem.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.tabs.shell.feature.tabs.model

  import io.github.nakulov.strata.navigation.Route

  // Route, а не маршрут страницы: оболочка не зависит от экранов, которые стоят внутри неё.
  internal data class TabItem(
      val title: String,
      val route: Route,
  )
  ```

  `TabsAction.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.tabs.shell.feature.tabs.model

  import io.github.nakulov.strata.core.action.Action
  import io.github.nakulov.strata.core.action.Wish
  import io.github.nakulov.strata.navigation.Route

  internal sealed interface TabsAction : Action {

      data class Select(
          val tab: Route,
      ) : TabsAction,
          Wish
  }
  ```

  `TabsState.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.tabs.shell.feature.tabs.model

  // Не сохраняется: вкладки с надписями заданы при регистрации и не меняются.
  internal data class TabsState(
      val tabs: List<TabItem>,
  )
  ```

  `TabsActor.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.tabs.shell.feature.tabs

  import io.github.nakulov.strata.core.actor.Actor
  import io.github.nakulov.strata.core.actor.Strategy
  import io.github.nakulov.strata.sample.tabs.shell.feature.tabs.model.TabsAction
  import io.github.nakulov.strata.sample.tabs.shell.feature.tabs.model.TabsState
  import kotlinx.coroutines.flow.flowOf

  // Пример без загрузки: Effect — само действие.
  internal class TabsActor : Actor<TabsAction, TabsState, TabsAction>() {

      init {
          on<TabsAction.Select>(Strategy.Sequential, errorFunction = { _ -> null }) { action, _ -> flowOf(action) }
      }
  }
  ```

  `TabsFeature.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.tabs.shell.feature.tabs

  import io.github.nakulov.strata.core.Feature
  import io.github.nakulov.strata.core.processor.Reaction
  import io.github.nakulov.strata.sample.tabs.shell.feature.tabs.model.TabItem
  import io.github.nakulov.strata.sample.tabs.shell.feature.tabs.model.TabsAction
  import io.github.nakulov.strata.sample.tabs.shell.feature.tabs.model.TabsState
  import io.github.nakulov.strata.sample.tabs.shell.router.TabsNavigation

  // Фича оболочки: выбор вкладки — News в Router. Активной вкладки в состоянии нет: ей владеет дерево навигации.
  internal class TabsFeature(
      tabs: List<TabItem>,
  ) : Feature<TabsAction, TabsState, TabsAction, TabsNavigation>(
      initialState = TabsState(tabs = tabs),
      actor = TabsActor(),
      reducer = { state, _ -> state },
      postProcessor = { _, effect ->
          when (effect) {
              is TabsAction.Select -> listOf(Reaction.Out(news = TabsNavigation.SelectTab(tab = effect.tab)))
          }
      },
  )
  ```

  `TabsNavigation.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.tabs.shell.router

  import io.github.nakulov.strata.navigation.Route
  import io.github.nakulov.strata.screen.news.NavigationNews

  internal sealed interface TabsNavigation : NavigationNews {

      data class SelectTab(
          val tab: Route,
      ) : TabsNavigation
  }
  ```

  `TabsRouter.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.tabs.shell.router

  import io.github.nakulov.strata.navigation.command.NavigationCommand
  import io.github.nakulov.strata.navigation.holder.Navigator
  import io.github.nakulov.strata.sample.tabs.shell.view.TabsActions
  import io.github.nakulov.strata.screen.log.StrataScreenLogger
  import io.github.nakulov.strata.screen.news.Router

  // Router оболочки: Navigator записи-контейнера выбирает вкладку; повторный выбор активной снимает её стек до корня.
  internal class TabsRouter(
      private val navigator: Navigator,
      logger: StrataScreenLogger,
  ) : Router<TabsNavigation, TabsActions>(
      navigationClass = TabsNavigation::class,
      logger = logger,
  ) {

      override fun onNavigation(news: TabsNavigation) {
          when (news) {
              is TabsNavigation.SelectTab -> navigator.execute(NavigationCommand.SelectTab(tab = news.tab))
          }
      }
  }
  ```

  `TabsActions.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.tabs.shell.view

  import io.github.nakulov.strata.navigation.Route
  import io.github.nakulov.strata.screen.view.ViewActions

  internal interface TabsActions : ViewActions {

      fun selectTab(tab: Route)
  }
  ```
- [ ] 3. Запустить `./gradlew :sample:tabs:desktopTest --tests '*TabsFeatureSpec*' --tests '*TabsRouterSpec*'` — `BUILD SUCCESSFUL`
- [ ] 4. Запустить `./gradlew :sample:tabs:check` — `BUILD SUCCESSFUL`
- [ ] 5. Коммит: «Фича и Router оболочки вкладок»

### Задача 13: Панель вкладок
- Создать: `<tabs>/shell/view/TabsPanel.kt` — ряд вкладок с подсветкой
- Создать: `<tabsTest>/shell/view/TabsPanelSpec.kt`, `TabsPanelSpecData.kt` — вкладка без надписи не показана

- [ ] 1. Тест: у одной из двух вкладок нет надписи.

  `TabsPanelSpecData.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.tabs.shell.view

  import io.github.nakulov.strata.navigation.Route
  import io.github.nakulov.strata.sample.tabs.note.router.NoteRoute
  import io.github.nakulov.strata.sample.tabs.shell.router.TabsRoute

  const val TITLED_TAB = "Заметка"

  fun makePanelTabs(): List<Route> {
      return listOf(NoteRoute, TabsRoute)
  }

  // Надпись — только у первой вкладки.
  fun makePanelTitles(): Map<Route, String> {
      return mapOf(NoteRoute to TITLED_TAB)
  }
  ```

  `TabsPanelSpec.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.tabs.shell.view

  import androidx.compose.ui.test.ExperimentalTestApi
  import androidx.compose.ui.test.assertCountEquals
  import androidx.compose.ui.test.assertIsSelected
  import androidx.compose.ui.test.isSelectable
  import androidx.compose.ui.test.onNodeWithText
  import androidx.compose.ui.test.performClick
  import androidx.compose.ui.test.runComposeUiTest
  import io.github.nakulov.kotestkit.then
  import io.github.nakulov.kotestkit.`when`
  import io.github.nakulov.strata.navigation.Route
  import io.github.nakulov.strata.sample.tabs.note.router.NoteRoute
  import io.kotest.core.spec.IsolationMode
  import io.kotest.core.spec.style.BehaviorSpec
  import io.mockk.mockk
  import io.mockk.verifySequence

  @OptIn(ExperimentalTestApi::class)
  class TabsPanelSpec : BehaviorSpec({
      isolationMode = IsolationMode.InstancePerRoot

      val tabConsumer = mockk<(Route) -> Unit>(relaxed = true)

      given(name = "у второй вкладки нет надписи") {
          `when` {
              runComposeUiTest {
                  setContent {
                      TabsPanel(
                          tabs = makePanelTabs(),
                          activeTab = NoteRoute,
                          titles = makePanelTitles(),
                          tabConsumer = tabConsumer,
                      )
                  }
                  onNodeWithText(TITLED_TAB).performClick()
                  waitForIdle()
                  then {
                      onNodeWithText(TITLED_TAB).assertIsSelected()
                      onAllNodes(isSelectable()).assertCountEquals(expectedSize = 1)
                      verifySequence { tabConsumer(NoteRoute) }
                  }
              }
          }
      }
  })
  ```
- [ ] 2. Минимальный код. `TabsPanel.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.tabs.shell.view

  import androidx.compose.foundation.background
  import androidx.compose.foundation.layout.Row
  import androidx.compose.foundation.layout.fillMaxWidth
  import androidx.compose.foundation.layout.padding
  import androidx.compose.foundation.selection.selectable
  import androidx.compose.foundation.text.BasicText
  import androidx.compose.runtime.Composable
  import androidx.compose.ui.Modifier
  import androidx.compose.ui.graphics.Color
  import androidx.compose.ui.semantics.Role
  import androidx.compose.ui.unit.dp
  import io.github.nakulov.strata.navigation.Route

  private const val TAB_PADDING = 16
  private val PANEL_COLOR = Color.LightGray
  private val ACTIVE_TAB_COLOR = Color.White

  // Вкладка без надписи не показывается: она пришла из сохранённого дерева, а в примере её больше нет.
  @Composable
  internal fun TabsPanel(
      tabs: List<Route>,
      activeTab: Route,
      titles: Map<Route, String>,
      tabConsumer: (Route) -> Unit,
      modifier: Modifier = Modifier,
  ) {
      Row(
          modifier = modifier.fillMaxWidth()
              .background(PANEL_COLOR),
      ) {
          tabs.forEach { tab ->
              titles[tab]?.let { title ->
                  TabButton(
                      title = title,
                      isActive = tab == activeTab,
                      onClickAction = { tabConsumer(tab) },
                  )
              }
          }
      }
  }

  @Composable
  private fun TabButton(
      title: String,
      isActive: Boolean,
      onClickAction: () -> Unit,
  ) {
      BasicText(
          text = title,
          modifier = Modifier.background(if (isActive) ACTIVE_TAB_COLOR else PANEL_COLOR)
              .selectable(
                  selected = isActive,
                  role = Role.Tab,
                  onClick = onClickAction,
              )
              .padding(all = TAB_PADDING.dp),
      )
  }
  ```
- [ ] 3. Запустить `./gradlew :sample:tabs:desktopTest --tests '*TabsPanelSpec*'` — `BUILD SUCCESSFUL`
- [ ] 4. Запустить `./gradlew :sample:tabs:check` — `BUILD SUCCESSFUL`
- [ ] 5. Коммит: «Панель вкладок»

### Задача 14: Экран оболочки
Изменение поведения: активная вкладка сообщает о выборе (`Selected`), надписи — не из маршрута.
- Создать: `<tabs>/shell/TabsShellScreen.kt`, `<tabs>/shell/viewmodel/TabsViewModel.kt`, `<tabs>/shell/view/TabsShellView.kt`, `<tabs>/shell/view/model/TabsViewState.kt`
- Изменить: `<tabs>/TabsScreens.kt` — список вкладок и регистрация
- Удалить: `<tabs>/TabsShell.kt`
- Создать: `<tabsTest>/RestorableWindow.kt` — окно, которое переживает убийство процесса
- Изменить: `<tabsTest>/TabsScreensSpec.kt` — подсветка после «назад» и после восстановления

- [ ] 1. Падающий тест.

  `RestorableWindow.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.tabs

  import androidx.compose.runtime.Composable
  import androidx.compose.runtime.CompositionLocalProvider
  import androidx.compose.runtime.saveable.LocalSaveableStateRegistry
  import androidx.compose.runtime.saveable.SaveableStateRegistry
  import androidx.lifecycle.HasDefaultViewModelProviderFactory
  import androidx.lifecycle.Lifecycle
  import androidx.lifecycle.LifecycleRegistry
  import androidx.lifecycle.SAVED_STATE_REGISTRY_OWNER_KEY
  import androidx.lifecycle.VIEW_MODEL_STORE_OWNER_KEY
  import androidx.lifecycle.ViewModelProvider
  import androidx.lifecycle.ViewModelStore
  import androidx.lifecycle.ViewModelStoreOwner
  import androidx.lifecycle.compose.LocalLifecycleOwner
  import androidx.lifecycle.enableSavedStateHandles
  import androidx.lifecycle.viewmodel.CreationExtras
  import androidx.lifecycle.viewmodel.MutableCreationExtras
  import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner
  import androidx.savedstate.SavedState
  import androidx.savedstate.SavedStateRegistry
  import androidx.savedstate.SavedStateRegistryController
  import androidx.savedstate.SavedStateRegistryOwner
  import androidx.savedstate.compose.LocalSavedStateRegistryOwner
  import androidx.savedstate.savedState

  // Исключение KT-TEST-6: окно, которое переживает убийство процесса. Готового способа на десктопе нет:
  // testNavigationHolder дерево не сохраняет. recreate() отдаёт новое окно с тем, что сохранило прежнее.
  class RestorableWindow(
      savedRegistry: SavedState? = null,
      savedValues: Map<String, List<Any?>>? = null,
  ) : ViewModelStoreOwner,
      SavedStateRegistryOwner,
      HasDefaultViewModelProviderFactory {

      override val viewModelStore: ViewModelStore = ViewModelStore()
      override val lifecycle: Lifecycle
          get() = lifecycleRegistry
      override val savedStateRegistry: SavedStateRegistry
          get() = controller.savedStateRegistry

      // Фабрику передаёт тот, кто создаёт ViewModel; окно нужно ради ключей SavedStateHandle.
      override val defaultViewModelProviderFactory: ViewModelProvider.Factory = object : ViewModelProvider.Factory {}
      override val defaultViewModelCreationExtras: CreationExtras
          get() = createExtras()

      // Без проверки потока: тест не на главном.
      private val lifecycleRegistry = LifecycleRegistry.createUnsafe(this)
      private val controller = SavedStateRegistryController.create(this)
      private val valuesRegistry = SaveableStateRegistry(restoredValues = savedValues, canBeSaved = { _ -> true })

      init {
          controller.performAttach()
          enableSavedStateHandles()
          controller.performRestore(savedRegistry)
          lifecycleRegistry.currentState = Lifecycle.State.RESUMED
      }

      @Composable
      fun Content(contentAction: @Composable () -> Unit) {
          CompositionLocalProvider(
              LocalViewModelStoreOwner provides this,
              LocalSavedStateRegistryOwner provides this,
              LocalLifecycleOwner provides this,
              LocalSaveableStateRegistry provides valuesRegistry,
              content = contentAction,
          )
      }

      fun recreate(): RestorableWindow {
          val savedRegistry = savedState()
          controller.performSave(savedRegistry)
          return RestorableWindow(savedRegistry, valuesRegistry.performSave())
      }

      private fun createExtras(): CreationExtras {
          val extras = MutableCreationExtras()
          extras[SAVED_STATE_REGISTRY_OWNER_KEY] = this
          extras[VIEW_MODEL_STORE_OWNER_KEY] = this
          return extras
      }
  }
  ```

  `TabsScreensSpec.kt` — импорты `androidx.compose.runtime.mutableStateOf`, `androidx.compose.ui.test.assertIsNotSelected`, `androidx.compose.ui.test.assertIsSelected`, `io.github.nakulov.strata.navigation.host.rememberNavigationHolder`. В сценарий «„назад“ на корне нестартовой вкладки» — две проверки и после него новый сценарий:
  ```diff
                       onNodeWithText(FIRST_ROOT_TEXT).assertExists()
                       onNodeWithText(SECOND_ROOT_TEXT).assertDoesNotExist()
  +                    onNodeWithText(FIRST_TAB_TEXT).assertIsSelected()
  +                    onNodeWithText(SECOND_TAB_TEXT).assertIsNotSelected()
                   }
               }
           }
       }
  ```
  ```kotlin
      given(name = "счёт на второй вкладке, затем процесс убит и восстановлен") {
          `when` {
              val window = mutableStateOf<RestorableWindow?>(RestorableWindow())
              runComposeUiTest {
                  setContent {
                      window.value
                          ?.Content {
                              StrataNavHost(
                                  rememberNavigationHolder(
                                      Screens(createTabsScreens()),
                                      TabsRoute,
                                      logger,
                                  ),
                              )
                          }
                  }
                  onNodeWithText(SECOND_TAB_TEXT).performClick()
                  onNodeWithText(INCREMENT_TEXT).performClick()
                  val restoredWindow = runOnIdle {
                      window.value
                          ?.recreate()
                  }
                  // Через пустое окно: прежние ViewModel и держатель уходят из композиции, остаётся только сохранённое.
                  window.value = null
                  waitForIdle()
                  window.value = restoredWindow
                  waitForIdle()
                  then {
                      onNodeWithText(SECOND_ROOT_TEXT).assertExists()
                      onNodeWithText(COUNT_ONE_TEXT).assertExists()
                      onNodeWithText(SECOND_TAB_TEXT).assertIsSelected()
                      onNodeWithText(FIRST_TAB_TEXT).assertIsNotSelected()
                  }
              }
          }
      }
  ```
- [ ] 2. Запустить `./gradlew :sample:tabs:desktopTest --tests '*TabsScreensSpec*'` — падают два сценария (после «назад» и после восстановления): `Failed to assert the following: (Selected = 'true')`
- [ ] 3. Минимальный код.

  `TabsViewState.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.tabs.shell.view.model

  import io.github.nakulov.strata.navigation.Route
  import io.github.nakulov.strata.screen.view.ViewState

  // Только надписи: состав вкладок и активную View берёт из ContainerScope.
  internal data class TabsViewState(
      val titles: Map<Route, String>,
  ) : ViewState
  ```

  `TabsShellView.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.tabs.shell.view

  import androidx.compose.foundation.layout.Box
  import androidx.compose.foundation.layout.Column
  import androidx.compose.foundation.layout.fillMaxSize
  import androidx.compose.runtime.Composable
  import androidx.compose.ui.Modifier
  import io.github.nakulov.strata.navigation.host.containerPanel
  import io.github.nakulov.strata.navigation.screen.ContainerScope
  import io.github.nakulov.strata.sample.tabs.shell.view.model.TabsViewState
  import io.github.nakulov.strata.screen.news.NoEvents
  import io.github.nakulov.strata.screen.view.StrataContainerView

  // Оболочка вкладок: сверху страница, под ней панель. Панель помечена containerPanel — стоит на месте при переходах.
  internal class TabsShellView : StrataContainerView<TabsViewState, NoEvents, TabsActions>() {

      @Composable
      override fun Content(
          scope: ContainerScope,
          state: TabsViewState,
          actions: TabsActions,
      ) {
          Column(modifier = Modifier.fillMaxSize()) {
              Box(modifier = Modifier.weight(weight = 1f)) {
                  scope.Content()
              }
              TabsPanel(
                  tabs = scope.tabs,
                  activeTab = scope.activeTab,
                  titles = state.titles,
                  tabConsumer = { tab -> actions.selectTab(tab) },
                  modifier = Modifier.containerPanel(scope),
              )
          }
      }
  }
  ```

  `TabsViewModel.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.tabs.shell.viewmodel

  import io.github.nakulov.strata.core.accept
  import io.github.nakulov.strata.navigation.Route
  import io.github.nakulov.strata.sample.tabs.shell.feature.tabs.TabsFeature
  import io.github.nakulov.strata.sample.tabs.shell.feature.tabs.model.TabsAction
  import io.github.nakulov.strata.sample.tabs.shell.router.TabsRouter
  import io.github.nakulov.strata.sample.tabs.shell.view.TabsActions
  import io.github.nakulov.strata.sample.tabs.shell.view.model.TabsViewState
  import io.github.nakulov.strata.screen.news.NoEvents
  import io.github.nakulov.strata.screen.viewmodel.StrataViewModel
  import io.github.nakulov.strata.screen.viewmodel.viewStateOf
  import kotlinx.coroutines.flow.StateFlow

  internal class TabsViewModel(
      private val feature: TabsFeature,
  ) : StrataViewModel<TabsViewState, NoEvents, TabsActions, TabsRouter>(
      features = listOf(feature),
      eventClass = NoEvents::class,
  ),
      TabsActions {

      override val viewState: StateFlow<TabsViewState> = viewStateOf(feature) { state ->
          TabsViewState(
              titles = state.tabs
                  .associate { item -> item.route to item.title },
          )
      }

      override val actions: TabsActions
          get() = this

      override fun selectTab(tab: Route) {
          feature.accept(TabsAction.Select(tab = tab))
      }
  }
  ```

  `TabsShellScreen.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.tabs.shell

  import io.github.nakulov.strata.navigation.holder.Navigator
  import io.github.nakulov.strata.sample.tabs.shell.feature.tabs.TabsFeature
  import io.github.nakulov.strata.sample.tabs.shell.feature.tabs.model.TabItem
  import io.github.nakulov.strata.sample.tabs.shell.router.TabsRouter
  import io.github.nakulov.strata.sample.tabs.shell.view.TabsActions
  import io.github.nakulov.strata.sample.tabs.shell.view.TabsShellView
  import io.github.nakulov.strata.sample.tabs.shell.view.model.TabsViewState
  import io.github.nakulov.strata.sample.tabs.shell.viewmodel.TabsViewModel
  import io.github.nakulov.strata.screen.host.StrataContainerScreen
  import io.github.nakulov.strata.screen.log.StrataScreenLogger
  import io.github.nakulov.strata.screen.news.NoEvents
  import io.github.nakulov.strata.screen.view.StrataContainerView

  internal class TabsShellScreen(
      private val tabs: List<TabItem>,
  ) : StrataContainerScreen<TabsViewState, NoEvents, TabsActions, TabsRouter, TabsViewModel>(
      viewModelClass = TabsViewModel::class,
  ) {

      override val view: StrataContainerView<TabsViewState, NoEvents, TabsActions> = TabsShellView()

      override fun createViewModel(): TabsViewModel {
          return TabsViewModel(TabsFeature(tabs))
      }

      override fun createRouter(navigator: Navigator, logger: StrataScreenLogger): TabsRouter {
          return TabsRouter(navigator, logger)
      }
  }
  ```

  `TabsScreens.kt` целиком:
  ```kotlin
  package io.github.nakulov.strata.sample.tabs

  import androidx.compose.runtime.remember
  import io.github.nakulov.strata.navigation.screen.DialogPresentation
  import io.github.nakulov.strata.navigation.screen.ScreenFactory
  import io.github.nakulov.strata.navigation.screen.container
  import io.github.nakulov.strata.navigation.screen.screen
  import io.github.nakulov.strata.sample.tabs.note.NoteScreen
  import io.github.nakulov.strata.sample.tabs.note.router.NoteRoute
  import io.github.nakulov.strata.sample.tabs.page.PageScreen
  import io.github.nakulov.strata.sample.tabs.page.router.PageRoute
  import io.github.nakulov.strata.sample.tabs.shell.TabsShellScreen
  import io.github.nakulov.strata.sample.tabs.shell.feature.tabs.model.TabItem
  import io.github.nakulov.strata.sample.tabs.shell.router.TabsRoute

  private const val FIRST_TAB = "Первая"
  private const val SECOND_TAB = "Вторая"
  private const val ROOT_DEPTH = 0

  /**
   * Экраны примера «вкладки» для `Screens` приложения; пример открывается маршрутом [TabsRoute]: две вкладки
   * со своими стеками, панель вкладок и диалог из вкладки.
   */
  fun createTabsScreens(): Set<ScreenFactory<*>> {
      return setOf(
          createContainer(listOf(createTabItem(FIRST_TAB), createTabItem(SECOND_TAB))),
          screen<PageRoute> { route ->
              val pageScreen = remember { PageScreen(route) }
              pageScreen.Content()
          },
          screen<NoteRoute>(presentation = DialogPresentation()) { _ ->
              val noteScreen = remember { NoteScreen() }
              noteScreen.Content()
          },
      )
  }

  // Один список на вкладки контейнера и на надписи панели: разойтись они не могут.
  private fun createContainer(tabs: List<TabItem>): ScreenFactory<TabsRoute> {
      return container<TabsRoute>(tabsFunction = { _ -> tabs.map { item -> item.route } }) { _, scope ->
          val shellScreen = remember { TabsShellScreen(tabs) }
          shellScreen.Content(scope)
      }
  }

  private fun createTabItem(title: String): TabItem {
      return TabItem(title = title, route = PageRoute(title = title, depth = ROOT_DEPTH))
  }
  ```

  Удалить `<tabs>/TabsShell.kt`.
- [ ] 4. Запустить `./gradlew :sample:tabs:desktopTest --tests '*TabsScreensSpec*'` — `BUILD SUCCESSFUL`
- [ ] 5. Запустить `./gradlew :sample:tabs:check` — `BUILD SUCCESSFUL`
- [ ] 6. Коммит: «Оболочка вкладок — на StrataContainerScreen»

### Приёмка
- [ ] Запустить `./gradlew :strata-navigation:check :strata-screen:check :strata-screen-test:check :sample:wizard:check :sample:tabs:check :sample:app-desktop:check :sample:app-android:compileDebugKotlin` — `BUILD SUCCESSFUL`
- [ ] Что даёт этот PR — проверено: вкладку переключает News, подсветка идёт за деревом
- [ ] Крайние случаи обработаны: «назад» на корне второй вкладки; восстановление на второй вкладке; вкладка без надписи
- [ ] Критерий цели: 6 прежних сценариев `TabsScreensSpec` и спеки `wizard` зелёные, прежние проверки в них не изменены
- [ ] Критерий цели: новые спеки зелёные — экран контейнера, три фичи, три Router, `PageSaver`, маршруты, панель, подсветка
- [ ] Критерий цели, навигацию вызывают только Router: Запустить `! grep -rnE 'navigator\.execute|LocalNavigator' sample/tabs/src/commonMain --include='*.kt' --exclude='*Router.kt'` — пустой вывод, код выхода 0

## Открыто
- нет

## После завершения
- Ручная проверка, Android и десктоп, пример вкладок: «Плюс один» в первой вкладке → вторая вкладка → назад в первую. Ожидание: счёт на месте, панель при смене вкладки не едет, активная вкладка подсвечена.
- Ручная проверка, Android и десктоп, мастер: пройти шаги до конца. Ожидание: заголовок стоит на месте, счёт отметок растёт, мастер закрывается с результатом.
- Ручная проверка, Android: вторая вкладка → «Плюс один» → поворот; затем «Не сохранять операции» в настройках разработчика → свернуть и вернуться. Ожидание: открыта вторая вкладка, она подсвечена, счёт прежний.
