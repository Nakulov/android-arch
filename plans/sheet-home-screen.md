# Главный экран примера sheet на StrataScreen

**Цель:** перевести главный экран примера `sheet` на `StrataScreen` так, чтобы результат шторки переживал убийство процесса.
**Архитектура:** результат идёт путём `Router.onResult` → действие → state фичи с `Saver`. Убийство процесса в UI-тестах моделирует общий `TestProcess` из `strata-navigation-test`; он заменяет три существующих дубля.
**Стек:** Kotlin Multiplatform, Compose Multiplatform 1.13.0, Strata (`strata-core`, `strata-screen`, `strata-navigation`), Kotest + KotestKit, MockK.

---

## Ограничения
- Не трогать: `sample/sheet/.../sheet/counter/` — экран счётчика уже на Strata, к задаче не относится.
- Не трогать: основной код `strata-screen` и `strata-navigation` (`src/*Main/`) — задача меняет только тесты и README этих модулей.
- Не менять: `@SerialName("sheet_home")` в `SheetHomeRoute.kt:9` — решение эпика #145, 6/7.
- Не менять: два существующих сценария `SheetScreensSpec` — решение эпика #145, 7/7.
- Не снижать: пороги покрытия `coverageMinBound` — `KT-TEST-7`.
<!-- Упёрся в ограничение — остановись, новый круг обсуждения с пользователем. -->

## Обзор
- Что реализуется: общий `TestProcess` и экран `SheetHomeScreen` вместо composable `SheetHome`.
- Какую проблему решает, что даёт: `SheetHome` сам ждёт результат через `LocalResultReceiver` и хранит его в `rememberSaveable`, мимо MVI. После задачи все экраны примера устроены одинаково, а убийство процесса в тестах моделируется одним способом.
- Как встраивается: маршрут и регистрация в `createSheetScreens()` прежние, приложения-примеры не меняются.
- Критерии цели:
  - шторка завершена, процесс перезапущен — на экране «Результат: 1»;
  - два прежних сценария `SheetScreensSpec` зелёные без правок;
  - `RestorableWindow` и два прежних `TestProcess` удалены, их спеки работают на общем `TestProcess`;
  - переход в шторку — через News фичи, результат — через `Router.onResult`.

## Контекст
- Задействованные файлы:
  - `sample/sheet/.../home/SheetHome.kt` — переводимый экран
  - `sample/tabs/.../RestorableWindow.kt` — основа общего класса: сохраняет состояние Compose и `SavedStateRegistry`
  - `sample/windows/.../TestProcess.kt`, `strata-screen/.../host/TestProcess.kt` — дубли, различаются только `package`
- Паттерны: экран — `sample/sheet/.../counter/`; результат — `sample/palette/.../router/PaletteRouter.kt:26`; `Saver` — `sample/windows/.../feature/windows/saving/WindowsSaver.kt`.
- Зависимости: `strata-navigation-test` уже подключён в тестах `strata-screen`, `sample/windows`, `sample/tabs`, `sample/sheet`.
- Проверено: весь код плана собран во временном клоне, `./gradlew check` — `BUILD SUCCESSFUL`. Без `saver` в `SheetHomeFeature` новый сценарий `SheetScreensSpec` падает.
- `...` в путях — `src/<source set>/kotlin/io/github/nakulov/strata/<пакет модуля>`; полные пути — в задачах.

## Структура файлов
Карта пакетов `strata-navigation-test`:
- `navigation.test.process` — моделирует убийство процесса в UI-тесте
- Источник структуры: `COM-PKG-1` — в документации проекта структуры модулей `strata-*-test` нет. Файлы в корне модуля не трогаем.

Карта пакетов `sample/sheet`, папка экрана `sheet.home`:
- `home.feature.home` — логика экрана
- `home.feature.home.model` — данные фичи
- `home.feature.home.saving` — сохранение состояния фичи
- `home.router` — навигация экрана
- `home.view` — отрисовка экрана
- `home.view.model` — данные для отрисовки
- `home.viewmodel` — связка фичи с View
- Источник структуры: `docs/project/screen-layout.md`

PR 1, убийство процесса в тестах:
- Создать: `strata-navigation-test/src/commonMain/.../process/TestProcess.kt` — процесс, который тест перезапускает; вход: `Content(contentAction)`, `restart()`
- Создать: `strata-navigation-test/src/commonMain/.../process/ProcessWindow.kt` — окно одного процесса; вход: `Content(contentAction)`, `recreate(): ProcessWindow`
- Изменить: `strata-navigation-test/build.gradle.kts` — зависимости класса и UI-тестов
- Изменить: `strata-navigation-test/api/desktop/strata-navigation-test.api`, `strata-navigation-test/api/android/strata-navigation-test.api` — порождённые дампы
- Создать: `strata-navigation-test/src/desktopTest/.../process/TestProcessSpec.kt` — что переживает перезапуск
- Создать: `strata-navigation-test/src/desktopTest/.../process/TestProcessSpecData.kt` — тексты и экраны спеки
- Создать: `strata-navigation-test/src/desktopTest/.../process/ProcessProbe.kt` — счётчики с разным сроком жизни
- Создать: `strata-navigation-test/src/desktopTest/.../process/ProbeViewModel.kt` — ViewModel пробы
- Изменить: `strata-navigation/README.md:293` — упоминание `TestProcess`
- Изменить: `sample/windows/.../WindowsScreensSpec.kt:155` — сценарий на общем классе
- Изменить: `sample/tabs/.../TabsScreensSpec.kt:109` — сценарий на общем классе
- Изменить: `strata-screen/.../host/StrataScreenSpec.kt:70` — сценарий на общем классе
- Удалить: `TestProcess.kt` в `sample/windows` и `strata-screen`, `RestorableWindow.kt` в `sample/tabs`

PR 2, главный экран `sheet`:
- Создать: `home/SheetHomeScreen.kt` — точка входа экрана
- Создать: `home/feature/home/SheetHomeFeature.kt`, `SheetHomeActor.kt` — последний результат шторки
- Создать: `home/feature/home/model/SheetHomeAction.kt`, `SheetHomeState.kt` — данные фичи
- Создать: `home/feature/home/saving/SheetHomeSaver.kt`, `SheetHomeSaved.kt` — сохранение результата
- Создать: `home/router/SheetHomeRouter.kt`, `SheetHomeNavigation.kt` — переход в шторку, приём результата
- Создать: `home/view/SheetHomeView.kt`, `SheetHomeActions.kt`, `home/view/model/SheetHomeViewState.kt` — отрисовка
- Создать: `home/viewmodel/SheetHomeViewModel.kt` — связка фичи с View
- Изменить: `SheetScreens.kt:19` — регистрация экрана
- Создать: `SheetHomeFeatureSpec.kt`, `SheetHomeSaverSpec.kt`, `SheetHomeRouterSpec.kt` — тесты в пакетах своего кода
- Изменить: `SheetScreensSpec.kt:69` — сценарий с убийством процесса
- Удалить: `home/SheetHome.kt`

## Прогресс
- `[x]` — сразу после завершения; ➕ — новая задача (только с согласия пользователя); ⚠️ — проблема или блокер.
- Отклонение от объёма — обнови план. Всё — не молча: сообщай пользователю.
- План синхронен с фактической работой.

## Обзор решения
- Подходы: из груминга — UI-тест с перезапуском процесса.
- Решения:
  - Класс — в `commonMain`, а не в `desktopMain`: он использует только общий API, `SCREEN-8` и остальные классы модуля устроены так же. Спека — в `desktopTest`: UI-тесты Compose в проекте идут только на десктопе.
  - Два класса: `TestProcess` управляет перезапуском, `ProcessWindow` хранит состояние одного процесса. Второй — `internal`, в публичный API не входит.
  - Пустой кадр `TestProcess` делает сам через `SideEffect`: тест вызывает `restart()` и `waitForIdle()`.
  - Повторный `restart()` до кадра — `IllegalStateException` с подсказкой: иначе второй перезапуск молча потерялся бы.
  - Держатель навигации — внутри `Content` через `rememberNavigationHolder`. Исключение — `StrataScreenSpec`: держатель снаружи, экран подменяется в том же `runOnIdle`.
  - Состояние фичи — `count: Int?`, `null` — результата ещё не было; текст «нет» знает только View.
- Как вписывается в систему: `SheetHomeScreen` повторяет устройство `SheetScreen`, зависимость `home` → `counter` прежняя (`SheetRoute`), цикла нет.
- Обратная совместимость: нужна для имени маршрута `sheet_home` — оно в сохранённом стеке. Формат сохранённого результата не совместим со старым `rememberSaveable` — это пример, данных пользователей нет.
- Запасной: нет — груминг других рабочих вариантов не оставил.
- Отклонено: только тест `Saver` — не заметит, что `Saver` забыли передать в фичу.
- Отклонено: ручная проверка — забытый `Saver` нашла бы только она.
- Отклонено: `RestorableWindow` остаётся в `tabs` рядом с общим `TestProcess` — два способа «убить процесс».
- Отклонено: класс в `strata-screen-test` — модуль сам зависит от `strata-screen`, чьи тесты зависели бы от него.

## Технические детали
- Структуры данных: `SheetHomeState(count: Int?)`, `SheetHomeSaved(count: Int?)` с ключом `count`.
- Поток результата: `SheetRouter` → `Pop(result = SheetResult(count))` → `SheetHomeRouter.onResult` → `actions.showResult(count)` → `SheetHomeAction.ShowResult` → `SheetHomeState` → `SheetHomeViewState`.
- Поток перезапуска: `restart()` сохраняет состояние окна и убирает его → кадр без содержимого → `SideEffect` ставит новое окно → содержимое создаётся с сохранённым.
- Тесты одной спеки запускаются задачей `desktopTest`: у KMP-модуля задачи `test` нет.
- Предупреждение Gradle о `compose.desktop.currentOs` (deprecated) есть и в остальных модулях — не ошибка.

## Состав работ
**Шаги реализации** (в этой кодовой базе):
- PR 1: убийство процесса в UI-тестах моделирует один общий класс
  - [ ] Задача 1: общий `TestProcess`
  - [ ] Задача 2: замена трёх дублей
  - [ ] Приёмка
- PR 2: главный экран примера `sheet` работает на `StrataScreen`
  - [ ] Задача 3: фича с сохранением результата
  - [ ] Задача 4: Router экрана
  - [ ] Задача 5: экран вместо composable
  - [ ] Приёмка

**После завершения** (внешнее, без чекбоксов):
- ручная проверка примера `sheet` на Android

## PR 1: убийство процесса в UI-тестах моделирует один общий класс
**Объём:** `strata-navigation-test` — класс, тесты, дампы; `strata-navigation/README.md` — упоминание; спеки `windows`, `tabs`, `strata-screen` — замена дублей; ≈ 13 файлов

### Задача 1: общий `TestProcess`
- Создать: `strata-navigation-test/src/commonMain/kotlin/io/github/nakulov/strata/navigation/test/process/TestProcess.kt` — процесс, который тест перезапускает
- Создать: `strata-navigation-test/src/commonMain/kotlin/io/github/nakulov/strata/navigation/test/process/ProcessWindow.kt` — окно одного процесса
- Изменить: `strata-navigation-test/build.gradle.kts` — зависимости
- Изменить: `strata-navigation-test/api/desktop/strata-navigation-test.api`, `strata-navigation-test/api/android/strata-navigation-test.api` — порождаются командой
- Изменить: `strata-navigation/README.md:293` — упоминание класса
- Создать: в `strata-navigation-test/src/desktopTest/kotlin/io/github/nakulov/strata/navigation/test/process/` — `TestProcessSpec.kt`, `TestProcessSpecData.kt`, `ProcessProbe.kt`, `ProbeViewModel.kt`

- [ ] 1. Тест: `rememberSaveable` и стек восстанавливаются, `remember` и ViewModel создаются заново, второй перезапуск работает, перезапуск без кадра падает

  `strata-navigation-test/build.gradle.kts` — целиком:
  ```kotlin
  plugins {
      alias(libs.plugins.strata.library)
      // TestProcess — @Composable; тесты объявляют экраны (@Composable-лямбды) и маршруты (@Serializable).
      alias(libs.plugins.strata.compose)
      alias(libs.plugins.strata.serialization)
  }

  kotlin {
      sourceSets {
          commonMain.dependencies {
              api(projects.strataNavigation)
              implementation(libs.lifecycle.viewmodel.savedstate)
              implementation(libs.savedstate)
          }
          // UI-тесты Compose — только на десктопе: Android host-тестам нужен Robolectric.
          getByName(/* name = */ "desktopTest").dependencies {
              implementation(libs.compose.foundation)
              implementation(libs.compose.ui.test)
              implementation(compose.desktop.currentOs)
          }
      }
  }

  // Порог — замер (KT-TEST-7): поднимается, не снижается.
  standards {
      coverageMinBound = 100
  }
  ```

  `ProbeViewModel.kt`:
  ```kotlin
  package io.github.nakulov.strata.navigation.test.process

  import androidx.compose.runtime.mutableStateOf
  import androidx.lifecycle.ViewModel

  class ProbeViewModel : ViewModel() {

      val count = mutableStateOf(value = 0)
  }
  ```

  `ProcessProbe.kt`:
  ```kotlin
  package io.github.nakulov.strata.navigation.test.process

  import androidx.compose.foundation.clickable
  import androidx.compose.foundation.layout.Column
  import androidx.compose.foundation.text.BasicText
  import androidx.compose.runtime.Composable
  import androidx.compose.runtime.getValue
  import androidx.compose.runtime.mutableStateOf
  import androidx.compose.runtime.remember
  import androidx.compose.runtime.saveable.rememberSaveable
  import androidx.compose.runtime.setValue
  import androidx.compose.ui.Modifier
  import androidx.lifecycle.viewmodel.compose.viewModel

  // Исключение KT-TEST-6: три счётчика с разным сроком жизни — по ним видно, что процесс потерял, а что сохранил.
  @Composable
  fun ProcessProbe() {
      var saveableCount by rememberSaveable { mutableStateOf(value = 0) }
      var rememberedCount by remember { mutableStateOf(value = 0) }
      var viewModelCount by viewModel { ProbeViewModel() }.count
      Column {
          BasicText(text = "rememberSaveable: $saveableCount")
          BasicText(text = "remember: $rememberedCount")
          BasicText(text = "ViewModel: $viewModelCount")
          BasicText(
              text = INCREMENT_TEXT,
              modifier = Modifier.clickable {
                  saveableCount++
                  rememberedCount++
                  viewModelCount++
              },
          )
      }
  }
  ```

  `TestProcessSpecData.kt`:
  ```kotlin
  package io.github.nakulov.strata.navigation.test.process

  import androidx.compose.foundation.clickable
  import androidx.compose.foundation.text.BasicText
  import androidx.compose.ui.Modifier
  import io.github.nakulov.strata.navigation.command.NavigationCommand
  import io.github.nakulov.strata.navigation.host.LocalNavigator
  import io.github.nakulov.strata.navigation.screen.Screens
  import io.github.nakulov.strata.navigation.screen.screen
  import io.github.nakulov.strata.navigation.test.SampleRoute

  const val INCREMENT_TEXT = "Плюс один"
  const val SAVEABLE_ONE_TEXT = "rememberSaveable: 1"
  const val SAVEABLE_TWO_TEXT = "rememberSaveable: 2"
  const val REMEMBERED_ZERO_TEXT = "remember: 0"
  const val REMEMBERED_ONE_TEXT = "remember: 1"
  const val VIEW_MODEL_ZERO_TEXT = "ViewModel: 0"
  const val VIEW_MODEL_ONE_TEXT = "ViewModel: 1"
  const val OPEN_SECOND_TEXT = "Открыть второй"
  const val SECOND_TEXT = "Второй экран"
  const val RESTART_IN_PROGRESS_TEXT = "TestProcess ещё перезапускается: дождись кадра через waitForIdle()"

  fun makeStackScreens(): Screens {
      return Screens(
          setOf(
              screen<SampleRoute.First> { _ ->
                  val navigator = LocalNavigator.current
                  BasicText(
                      text = OPEN_SECOND_TEXT,
                      modifier = Modifier.clickable {
                          navigator.execute(NavigationCommand.Push(route = SampleRoute.Second))
                      },
                  )
              },
              screen<SampleRoute.Second> { _ -> BasicText(text = SECOND_TEXT) },
          ),
      )
  }
  ```

  `TestProcessSpec.kt`:
  ```kotlin
  package io.github.nakulov.strata.navigation.test.process

  import androidx.compose.ui.test.ExperimentalTestApi
  import androidx.compose.ui.test.onNodeWithText
  import androidx.compose.ui.test.performClick
  import androidx.compose.ui.test.runComposeUiTest
  import io.github.nakulov.kotestkit.shouldThrowWithMessageTest
  import io.github.nakulov.kotestkit.then
  import io.github.nakulov.kotestkit.`when`
  import io.github.nakulov.strata.navigation.host.StrataNavHost
  import io.github.nakulov.strata.navigation.host.rememberNavigationHolder
  import io.github.nakulov.strata.navigation.log.StrataNavigationLogger
  import io.github.nakulov.strata.navigation.test.SampleRoute
  import io.kotest.core.spec.IsolationMode
  import io.kotest.core.spec.style.BehaviorSpec
  import io.mockk.mockk

  @OptIn(ExperimentalTestApi::class)
  class TestProcessSpec : BehaviorSpec({
      isolationMode = IsolationMode.InstancePerRoot

      // Мок без заглушек: предупреждение держателя роняет тест.
      val logger = mockk<StrataNavigationLogger>()
      val process = TestProcess()

      given(name = "процесс работает без перезапуска") {
          `when` {
              runComposeUiTest {
                  setContent { process.Content { ProcessProbe() } }
                  onNodeWithText(INCREMENT_TEXT).performClick()
                  waitForIdle()
                  then {
                      onNodeWithText(SAVEABLE_ONE_TEXT).assertExists()
                      onNodeWithText(REMEMBERED_ONE_TEXT).assertExists()
                      onNodeWithText(VIEW_MODEL_ONE_TEXT).assertExists()
                  }
              }
          }
      }

      given(name = "процесс перезапущен — осталось только сохранённое") {
          `when` {
              runComposeUiTest {
                  setContent { process.Content { ProcessProbe() } }
                  onNodeWithText(INCREMENT_TEXT).performClick()
                  runOnIdle { process.restart() }
                  waitForIdle()
                  then {
                      onNodeWithText(SAVEABLE_ONE_TEXT).assertExists()
                      onNodeWithText(REMEMBERED_ZERO_TEXT).assertExists()
                      onNodeWithText(VIEW_MODEL_ZERO_TEXT).assertExists()
                  }
              }
          }
      }

      given(name = "процесс перезапущен дважды подряд") {
          `when` {
              runComposeUiTest {
                  setContent { process.Content { ProcessProbe() } }
                  onNodeWithText(INCREMENT_TEXT).performClick()
                  runOnIdle { process.restart() }
                  onNodeWithText(INCREMENT_TEXT).performClick()
                  runOnIdle { process.restart() }
                  waitForIdle()
                  then {
                      onNodeWithText(SAVEABLE_TWO_TEXT).assertExists()
                      onNodeWithText(REMEMBERED_ZERO_TEXT).assertExists()
                      onNodeWithText(VIEW_MODEL_ZERO_TEXT).assertExists()
                  }
              }
          }
      }

      given(name = "открыт второй экран, процесс перезапущен") {
          `when` {
              runComposeUiTest {
                  setContent {
                      process.Content {
                          StrataNavHost(
                              rememberNavigationHolder(
                                  makeStackScreens(),
                                  SampleRoute.First,
                                  logger,
                              ),
                          )
                      }
                  }
                  onNodeWithText(OPEN_SECOND_TEXT).performClick()
                  runOnIdle { process.restart() }
                  waitForIdle()
                  then {
                      onNodeWithText(SECOND_TEXT).assertExists()
                      onNodeWithText(OPEN_SECOND_TEXT).assertDoesNotExist()
                  }
              }
          }
      }

      shouldThrowWithMessageTest<IllegalStateException>(message = RESTART_IN_PROGRESS_TEXT) {
          process.restart()
          process.restart()
      }
  })
  ```
- [ ] 2. Минимальный код: класс, окно процесса, строка README

  `TestProcess.kt`:
  ```kotlin
  package io.github.nakulov.strata.navigation.test.process

  import androidx.compose.runtime.Composable
  import androidx.compose.runtime.SideEffect
  import androidx.compose.runtime.getValue
  import androidx.compose.runtime.mutableStateOf
  import androidx.compose.runtime.setValue

  private const val RESTART_IN_PROGRESS = "TestProcess ещё перезапускается: дождись кадра через waitForIdle()"

  /**
   * Процесс приложения в UI-тесте: его можно «убить» и запустить снова с тем, что успело сохраниться.
   *
   * ### Когда
   * Тест проверяет, что экран переживает убийство процесса системой.
   *
   * ### Как работает
   * Процесс даёт содержимому своё хранилище ViewModel, `SavedStateRegistry` и `rememberSaveable`. После [restart]
   * содержимое на один кадр пропадает и создаётся заново. Новый процесс получает только сохранённое, а ViewModel и
   * значения `remember` создаются с нуля. Стек навигации восстанавливает держатель из `rememberNavigationHolder`,
   * если он создан внутри [Content].
   *
   * ### Пример
   * ```
   * val process = TestProcess()
   * runComposeUiTest {
   *     setContent { process.Content { StrataNavHost(rememberNavigationHolder(screens, start = SearchRoute)) } }
   *     onNodeWithText(text = "Найти").performClick()
   *     runOnIdle { process.restart() }
   *     waitForIdle()
   *     onNodeWithText(text = "Найдено: 3").assertExists()
   * }
   * ```
   */
  public class TestProcess {

      private var window by mutableStateOf<ProcessWindow?>(ProcessWindow())
      private var restoredWindow: ProcessWindow? = null

      /**
       * Показывает содержимое процесса. Вызывается один раз, в корне `setContent`.
       *
       * ### Пример
       * ```
       * setContent { process.Content { SearchScreen() } }
       * ```
       *
       * @param contentAction содержимое окна приложения
       */
      @Composable
      public fun Content(contentAction: @Composable () -> Unit) {
          val shownWindow = window
          if (shownWindow == null) {
              // Пустой кадр между процессами: без него Compose оставил бы состояние прежнего. key() не подходит —
              // меняет ключи rememberSaveable, и сохранённое не находится.
              SideEffect { window = restoredWindow }
          } else {
              shownWindow.Content(contentAction)
          }
      }

      /**
       * Убивает процесс и запускает новый с сохранённым состоянием. Вызывается в `runOnIdle`, новое содержимое
       * появляется после `waitForIdle()`.
       *
       * @throws IllegalStateException если прошлый перезапуск ещё не показал содержимое
       */
      public fun restart() {
          val killedWindow = checkNotNull(window) { RESTART_IN_PROGRESS }
          restoredWindow = killedWindow.recreate()
          window = null
      }
  }
  ```

  `ProcessWindow.kt`:
  ```kotlin
  package io.github.nakulov.strata.navigation.test.process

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

  // Окно одного процесса: хранит всё, что процесс теряет, и сохраняет то, что получит следующий. Готового способа на
  // десктопе нет: StateRestorationTester из Compose там не реализован (CMP-7992).
  internal class ProcessWindow(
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

      fun recreate(): ProcessWindow {
          val savedRegistry = savedState()
          controller.performSave(savedRegistry)
          return ProcessWindow(savedRegistry, valuesRegistry.performSave())
      }

      private fun createExtras(): CreationExtras {
          val extras = MutableCreationExtras()
          extras[SAVED_STATE_REGISTRY_OWNER_KEY] = this
          extras[VIEW_MODEL_STORE_OWNER_KEY] = this
          return extras
      }
  }
  ```

  `strata-navigation/README.md`, раздел «Тесты» — новый пункт после строки про `testNavigationHolder` (строка 292):
  ```markdown
  - `TestProcess()` — убийство процесса в UI-тесте: содержимое — в `process.Content { … }`, перезапуск —
    `runOnIdle { process.restart() }` и `waitForIdle()`; держатель — `rememberNavigationHolder` внутри `Content`;
  ```
- [ ] 3. Запустить `./gradlew :strata-navigation-test:desktopTest --tests '*TestProcessSpec*'` — `BUILD SUCCESSFUL`
- [ ] 4. Запустить `./gradlew :strata-navigation-test:updateLegacyAbi` — `BUILD SUCCESSFUL`, в обоих файлах `api/` появился `TestProcess`. Отдельным вызовом: вместе с `check` Gradle падает на «implicit dependency»
- [ ] 5. Запустить `./gradlew :strata-navigation-test:check` — `BUILD SUCCESSFUL`
- [ ] 6. Коммит — тест, код, дампы и README вместе

### Задача 2: замена трёх дублей
- Изменить: `sample/windows/src/desktopTest/kotlin/io/github/nakulov/strata/sample/windows/WindowsScreensSpec.kt:155` — сценарий на общем классе
- Изменить: `sample/tabs/src/desktopTest/kotlin/io/github/nakulov/strata/sample/tabs/TabsScreensSpec.kt:109` — сценарий на общем классе
- Изменить: `strata-screen/src/desktopTest/kotlin/io/github/nakulov/strata/screen/host/StrataScreenSpec.kt:70` — сценарий на общем классе
- Удалить: `sample/windows/src/desktopTest/kotlin/io/github/nakulov/strata/sample/windows/TestProcess.kt`
- Удалить: `sample/tabs/src/desktopTest/kotlin/io/github/nakulov/strata/sample/tabs/RestorableWindow.kt`
- Удалить: `strata-screen/src/desktopTest/kotlin/io/github/nakulov/strata/screen/host/TestProcess.kt`

Рефакторинг тестов: имена сценариев и проверки в `then` прежние, меняется только подготовка.

- [ ] 1. `WindowsScreensSpec.kt`: убрать `import androidx.compose.runtime.mutableStateOf`, добавить `import io.github.nakulov.strata.navigation.host.rememberNavigationHolder` и `import io.github.nakulov.strata.navigation.test.process.TestProcess`; сценарий целиком:
  ```kotlin
      given(name = "текст в поле после убийства процесса") {
          val process = TestProcess()
          `when` {
              runComposeUiTest {
                  setContent {
                      process.Content {
                          StrataNavHost(
                              rememberNavigationHolder(
                                  Screens(createWindowsScreens(opener, pageLogger)),
                                  WindowsRoute,
                                  holderLogger,
                              ),
                          )
                      }
                  }
                  onNodeWithText(INPUT_HINT_TEXT).performTextReplacement(TYPED_TEXT)
                  runOnIdle { process.restart() }
                  waitForIdle()
                  then {
                      onNodeWithText(TYPED_TEXT).assertExists()
                  }
              }
          }
      }
  ```
- [ ] 2. `TabsScreensSpec.kt`: убрать `import androidx.compose.runtime.mutableStateOf`, добавить `import io.github.nakulov.strata.navigation.test.process.TestProcess`; сценарий целиком:
  ```kotlin
      given(name = "счёт на второй вкладке, затем процесс убит и восстановлен") {
          val process = TestProcess()
          `when` {
              runComposeUiTest {
                  setContent {
                      process.Content {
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
                  runOnIdle { process.restart() }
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
- [ ] 3. `StrataScreenSpec.kt`: добавить `import io.github.nakulov.strata.navigation.test.process.TestProcess` (`mutableStateOf` остаётся — нужен `isShown` и `homeScreen`); сценарий целиком:
  ```kotlin
      given(name = "первый кадр после убийства процесса") {
          val homeScreen = mutableStateOf(makeSavedTestScreen(events))
          val holder = makeProcessTestHolder(homeScreen, navigationLogger)
          val process = TestProcess()
          `when` {
              runComposeUiTest {
                  setContent {
                      process.Content {
                          TestHost(
                              holder = holder,
                              logger = logger,
                              isShown = true,
                          )
                      }
                  }
                  runOnIdle {
                      process.restart()
                      homeScreen.value = makeTestScreen(events)
                  }
                  waitForIdle()
                  then {
                      onNodeWithText(SCREEN_SAVED_TEXT).assertExists()
                      onNodeWithText(SCREEN_FIRST_SAVED_TEXT).assertExists()
                  }
              }
          }
      }
  ```
- [ ] 4. Удалить три файла-дубля из списка выше
- [ ] 5. Запустить `./gradlew :sample:windows:check :sample:tabs:check :strata-screen:check` — `BUILD SUCCESSFUL`
- [ ] 6. Коммит — спеки и удаление дублей вместе

### Приёмка
- [ ] Запустить `./gradlew check` — `BUILD SUCCESSFUL`
- [ ] Что даёт этот PR — проверено: `git grep -nwE "class TestProcess|RestorableWindow" -- "*.kt"` выводит одну строку — объявление в `strata-navigation-test/.../process/TestProcess.kt`
- [ ] Крайние случаи обработаны: второй перезапуск подряд, перезапуск без кадра

## PR 2: главный экран примера `sheet` работает на `StrataScreen`
**Объём:** `sample/sheet/.../home/` — экран, фича, Router, View, тесты; `SheetScreens.kt` — регистрация; `SheetScreensSpec.kt` — сценарий; ≈ 18 файлов

Пути этого PR: `<main>` — `sample/sheet/src/commonMain/kotlin/io/github/nakulov/strata/sample/sheet`, `<test>` — `sample/sheet/src/desktopTest/kotlin/io/github/nakulov/strata/sample/sheet`.

### Задача 3: фича с сохранением результата
- Создать: `<main>/home/feature/home/SheetHomeFeature.kt`, `<main>/home/feature/home/SheetHomeActor.kt` — последний результат шторки
- Создать: `<main>/home/feature/home/model/SheetHomeAction.kt`, `<main>/home/feature/home/model/SheetHomeState.kt` — данные фичи
- Создать: `<main>/home/feature/home/saving/SheetHomeSaver.kt`, `<main>/home/feature/home/saving/SheetHomeSaved.kt` — сохранение результата
- Создать: `<main>/home/router/SheetHomeNavigation.kt` — переход, который просит фича
- Создать: `<test>/home/feature/home/SheetHomeFeatureSpec.kt` — переход и замена результата
- Создать: `<test>/home/feature/home/saving/SheetHomeSaverSpec.kt` — сохранение с результатом и без него

- [ ] 1. Тест: открытие шторки, второй результат заменяет первый, `Saver` в обе стороны

  `SheetHomeFeatureSpec.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.sheet.home.feature.home

  import io.github.nakulov.kotestkit.then
  import io.github.nakulov.kotestkit.`when`
  import io.github.nakulov.strata.core.accept
  import io.github.nakulov.strata.core.test.test
  import io.github.nakulov.strata.sample.sheet.home.feature.home.model.SheetHomeAction
  import io.github.nakulov.strata.sample.sheet.home.feature.home.model.SheetHomeState
  import io.github.nakulov.strata.sample.sheet.home.router.SheetHomeNavigation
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
  class SheetHomeFeatureSpec : BehaviorSpec({
      isolationMode = IsolationMode.InstancePerRoot

      val newsConsumer = mockk<(List<SheetHomeNavigation>) -> Unit> {
          justRun { this@mockk(any()) }
      }
      val feature = SheetHomeFeature()

      given(name = "открыт sheet") {
          `when` {
              runTest {
                  feature.test(this) { news ->
                      accept(SheetHomeAction.OpenSheet)
                      advanceUntilIdle()
                      newsConsumer(news)
                  }
              }
              then {
                  verifySequence { newsConsumer(listOf(SheetHomeNavigation.OpenSheet)) }
                  feature.state
                      .value shouldBe SheetHomeState(count = null)
              }
          }
      }

      given(name = "второй результат заменяет первый") {
          `when` {
              runTest {
                  feature.test(this) { news ->
                      accept(SheetHomeAction.ShowResult(count = 1))
                      accept(SheetHomeAction.ShowResult(count = 2))
                      advanceUntilIdle()
                      newsConsumer(news)
                  }
              }
              then {
                  verifySequence { newsConsumer(emptyList()) }
                  feature.state
                      .value shouldBe SheetHomeState(count = 2)
              }
          }
      }
  })
  ```

  `SheetHomeSaverSpec.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.sheet.home.feature.home.saving

  import io.github.nakulov.kotestkit.case
  import io.github.nakulov.kotestkit.shouldReturnTest
  import io.github.nakulov.kotestkit.withGivens
  import io.github.nakulov.strata.sample.sheet.home.feature.home.model.SheetHomeState
  import io.kotest.core.spec.style.BehaviorSpec

  class SheetHomeSaverSpec : BehaviorSpec({
      val saver = SheetHomeSaver()

      withGivens(
          nameFn = { case -> "состояние ${case.arg1}" },
          case(arg1 = SheetHomeState(count = 1), arg2 = SheetHomeSaved(count = 1)),
          case(arg1 = SheetHomeState(count = null), arg2 = SheetHomeSaved(count = null)),
      ) { state, saved ->
          shouldReturnTest(expected = saved) {
              saver.save(state)
          }
          shouldReturnTest(expected = state) {
              saver.restore(initial = SheetHomeState(), saved = saved)
          }
      }
  })
  ```
- [ ] 2. Минимальный код: фича, её данные и сохранение

  `SheetHomeNavigation.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.sheet.home.router

  import io.github.nakulov.strata.screen.news.NavigationNews

  internal sealed interface SheetHomeNavigation : NavigationNews {

      data object OpenSheet : SheetHomeNavigation
  }
  ```

  `SheetHomeAction.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.sheet.home.feature.home.model

  import io.github.nakulov.strata.core.action.Action
  import io.github.nakulov.strata.core.action.Wish

  internal sealed interface SheetHomeAction : Action {

      data object OpenSheet : SheetHomeAction, Wish

      data class ShowResult(
          val count: Int,
      ) : SheetHomeAction,
          Wish
  }
  ```

  `SheetHomeState.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.sheet.home.feature.home.model

  // Счёт из последнего завершённого sheet; null — sheet ещё не завершали.
  internal data class SheetHomeState(
      val count: Int? = null,
  )
  ```

  `SheetHomeSaved.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.sheet.home.feature.home.saving

  import kotlinx.serialization.SerialName
  import kotlinx.serialization.Serializable

  @Serializable
  internal data class SheetHomeSaved(
      @SerialName("count")
      val count: Int? = null,
  )
  ```

  `SheetHomeSaver.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.sheet.home.feature.home.saving

  import io.github.nakulov.strata.core.saving.Saver
  import io.github.nakulov.strata.sample.sheet.home.feature.home.model.SheetHomeState
  import kotlinx.serialization.serializer

  // Результат sheet приходит один раз: без сохранения убийство процесса его бы потеряло.
  internal class SheetHomeSaver : Saver<SheetHomeState, SheetHomeSaved>(serializer<SheetHomeSaved>()) {

      override fun save(state: SheetHomeState): SheetHomeSaved {
          return SheetHomeSaved(count = state.count)
      }

      override fun restore(initial: SheetHomeState, saved: SheetHomeSaved): SheetHomeState {
          return initial.copy(count = saved.count)
      }
  }
  ```

  `SheetHomeActor.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.sheet.home.feature.home

  import io.github.nakulov.strata.core.actor.Actor
  import io.github.nakulov.strata.core.actor.PassThroughHandler
  import io.github.nakulov.strata.sample.sheet.home.feature.home.model.SheetHomeAction
  import io.github.nakulov.strata.sample.sheet.home.feature.home.model.SheetHomeState

  // Пример без загрузки: Effect — само действие.
  internal class SheetHomeActor : Actor<SheetHomeAction, SheetHomeState, SheetHomeAction>() {

      init {
          handle<SheetHomeAction.OpenSheet>(PassThroughHandler())
          handle<SheetHomeAction.ShowResult>(PassThroughHandler())
      }
  }
  ```

  `SheetHomeFeature.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.sheet.home.feature.home

  import io.github.nakulov.strata.core.Feature
  import io.github.nakulov.strata.core.processor.Reaction
  import io.github.nakulov.strata.sample.sheet.home.feature.home.model.SheetHomeAction
  import io.github.nakulov.strata.sample.sheet.home.feature.home.model.SheetHomeState
  import io.github.nakulov.strata.sample.sheet.home.feature.home.saving.SheetHomeSaver
  import io.github.nakulov.strata.sample.sheet.home.router.SheetHomeNavigation

  // Фича экрана под sheet: последний результат sheet; открытие sheet — News в Router.
  internal class SheetHomeFeature :
      Feature<SheetHomeAction, SheetHomeState, SheetHomeAction, SheetHomeNavigation>(
          initialState = SheetHomeState(),
          actor = SheetHomeActor(),
          reducer = { state, effect ->
              when (effect) {
                  is SheetHomeAction.ShowResult -> state.copy(count = effect.count)
                  is SheetHomeAction.OpenSheet -> state
              }
          },
          postProcessor = { _, effect ->
              when (effect) {
                  is SheetHomeAction.OpenSheet -> listOf(Reaction.Out(news = SheetHomeNavigation.OpenSheet))
                  is SheetHomeAction.ShowResult -> emptyList()
              }
          },
          saver = SheetHomeSaver(),
      )
  ```
- [ ] 3. Запустить `./gradlew :sample:sheet:desktopTest --tests '*SheetHome*Spec*'` — `BUILD SUCCESSFUL`
- [ ] 4. Запустить `./gradlew :sample:sheet:check` — `BUILD SUCCESSFUL`
- [ ] 5. Коммит — тест и код вместе

### Задача 4: Router экрана
- Создать: `<main>/home/router/SheetHomeRouter.kt` — переход в шторку, приём результата
- Создать: `<main>/home/view/SheetHomeActions.kt` — действия экрана
- Создать: `<test>/home/router/SheetHomeRouterSpec.kt` — переход, свой и чужой результат

- [ ] 1. Тест: открытие шторки, её результат, результат чужого экрана
  ```kotlin
  package io.github.nakulov.strata.sample.sheet.home.router

  import io.github.nakulov.kotestkit.then
  import io.github.nakulov.kotestkit.`when`
  import io.github.nakulov.strata.navigation.NavigationResult
  import io.github.nakulov.strata.navigation.command.NavigationCommand
  import io.github.nakulov.strata.navigation.test.RecordingNavigator
  import io.github.nakulov.strata.sample.sheet.api.model.SheetResult
  import io.github.nakulov.strata.sample.sheet.counter.router.SheetRoute
  import io.github.nakulov.strata.sample.sheet.home.view.SheetHomeActions
  import io.github.nakulov.strata.screen.log.StrataScreenLogger
  import io.kotest.core.spec.IsolationMode
  import io.kotest.core.spec.style.BehaviorSpec
  import io.kotest.matchers.shouldBe
  import io.mockk.confirmVerified
  import io.mockk.mockk
  import io.mockk.verifySequence

  class SheetHomeRouterSpec : BehaviorSpec({
      isolationMode = IsolationMode.InstancePerRoot

      val logger = mockk<StrataScreenLogger>(relaxUnitFun = true)
      val actions = mockk<SheetHomeActions>(relaxUnitFun = true)
      val navigator = RecordingNavigator()
      val router = SheetHomeRouter(navigator, logger)

      given(name = "открыт sheet") {
          `when` {
              router.onNavigation(SheetHomeNavigation.OpenSheet)
              then {
                  navigator.commands shouldBe listOf(NavigationCommand.Push(route = SheetRoute))
              }
          }
      }

      given(name = "sheet завершён") {
          `when` {
              router.onResult(SheetResult(count = 2), actions)
              then {
                  verifySequence { actions.showResult(count = 2) }
                  confirmVerified(logger)
              }
          }
      }

      // Текст предупреждения — поведение базового Router, его проверяет спека strata-screen.
      given(name = "результат чужого экрана") {
          `when` {
              router.onResult(mockk<NavigationResult>(), actions)
              then {
                  verifySequence { logger.warn(any()) }
                  confirmVerified(actions)
              }
          }
      }
  })
  ```
- [ ] 2. Минимальный код: действия и Router

  `SheetHomeActions.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.sheet.home.view

  import io.github.nakulov.strata.screen.view.ViewActions

  // Действия экрана под sheet: View открывает sheet, Router передаёт в них его результат.
  internal interface SheetHomeActions : ViewActions {

      fun openSheet()

      fun showResult(count: Int)
  }
  ```

  `SheetHomeRouter.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.sheet.home.router

  import io.github.nakulov.strata.navigation.NavigationResult
  import io.github.nakulov.strata.navigation.command.NavigationCommand
  import io.github.nakulov.strata.navigation.holder.Navigator
  import io.github.nakulov.strata.sample.sheet.api.model.SheetResult
  import io.github.nakulov.strata.sample.sheet.counter.router.SheetRoute
  import io.github.nakulov.strata.sample.sheet.home.view.SheetHomeActions
  import io.github.nakulov.strata.screen.log.StrataScreenLogger
  import io.github.nakulov.strata.screen.news.Router

  // Router экрана под sheet: открывает sheet, его результат — в действия.
  internal class SheetHomeRouter(
      private val navigator: Navigator,
      logger: StrataScreenLogger,
  ) : Router<SheetHomeNavigation, SheetHomeActions>(
      navigationClass = SheetHomeNavigation::class,
      logger = logger,
  ) {

      override fun onNavigation(news: SheetHomeNavigation) {
          when (news) {
              is SheetHomeNavigation.OpenSheet -> navigator.execute(NavigationCommand.Push(route = SheetRoute))
          }
      }

      override fun onResult(result: NavigationResult, actions: SheetHomeActions) {
          when (result) {
              is SheetResult -> actions.showResult(result.count)
              else -> super.onResult(result, actions)
          }
      }
  }
  ```
- [ ] 3. Запустить `./gradlew :sample:sheet:desktopTest --tests '*SheetHomeRouterSpec*'` — `BUILD SUCCESSFUL`
- [ ] 4. Запустить `./gradlew :sample:sheet:check` — `BUILD SUCCESSFUL`
- [ ] 5. Коммит — тест и код вместе

### Задача 5: экран вместо composable
- Создать: `<main>/home/SheetHomeScreen.kt` — точка входа экрана
- Создать: `<main>/home/view/SheetHomeView.kt`, `<main>/home/view/model/SheetHomeViewState.kt` — отрисовка
- Создать: `<main>/home/viewmodel/SheetHomeViewModel.kt` — связка фичи с View
- Изменить: `<main>/SheetScreens.kt:19` — регистрация экрана
- Удалить: `<main>/home/SheetHome.kt`
- Изменить: `<test>/SheetScreensSpec.kt:69` — сценарий с убийством процесса

Красного прогона нет: на старом экране сценарий тоже проходит, его `rememberSaveable` переживает процесс. Сценарий защищает от забытого `Saver`.

- [ ] 1. Тест: в `SheetScreensSpec.kt` добавить `import io.github.nakulov.strata.navigation.host.rememberNavigationHolder` и `import io.github.nakulov.strata.navigation.test.process.TestProcess`; после сценария «sheet завершён — экран под ним показывает результат» — новый:
  ```kotlin
      given(name = "sheet завершён, затем процесс убит и восстановлен") {
          val process = TestProcess()
          `when` {
              runComposeUiTest {
                  setContent {
                      process.Content {
                          StrataNavHost(
                              rememberNavigationHolder(
                                  Screens(createSheetScreens()),
                                  SheetHomeRoute,
                                  logger,
                              ),
                              sceneStrategies = listOf(rememberBottomSheetStrategy()),
                          )
                      }
                  }
                  onNodeWithText(OPEN_SHEET_TEXT).performClick()
                  onNodeWithText(INCREMENT_TEXT).performClick()
                  onNodeWithText(FINISH_TEXT).performClick()
                  runOnIdle { process.restart() }
                  waitForIdle()
                  then {
                      onNodeWithText(RESULT_ONE_TEXT).assertExists()
                  }
              }
          }
      }
  ```
- [ ] 2. Минимальный код: экран, регистрация, удаление `SheetHome.kt`

  `SheetHomeViewState.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.sheet.home.view.model

  import io.github.nakulov.strata.screen.view.ViewState

  // Счёт из последнего завершённого sheet; null — результата нет.
  internal data class SheetHomeViewState(
      val count: Int? = null,
  ) : ViewState
  ```

  `SheetHomeView.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.sheet.home.view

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
  import io.github.nakulov.strata.sample.sheet.home.view.model.SheetHomeViewState
  import io.github.nakulov.strata.screen.news.NoEvents
  import io.github.nakulov.strata.screen.view.StrataView

  private const val SCREEN_PADDING = 16
  private const val OPEN_SHEET = "Открыть sheet"
  private const val RESULT_PREFIX = "Результат: "
  private const val NO_RESULT = "нет"

  // Экран под sheet: виден, пока sheet открыт.
  internal class SheetHomeView : StrataView<SheetHomeViewState, NoEvents, SheetHomeActions>() {

      @Composable
      override fun Content(state: SheetHomeViewState, actions: SheetHomeActions) {
          Column(
              modifier = Modifier.fillMaxSize()
                  .background(Color.White)
                  .padding(all = SCREEN_PADDING.dp),
          ) {
              BasicText(text = OPEN_SHEET, modifier = Modifier.clickable { actions.openSheet() })
              BasicText(text = RESULT_PREFIX + (state.count ?: NO_RESULT))
          }
      }
  }
  ```

  `SheetHomeViewModel.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.sheet.home.viewmodel

  import io.github.nakulov.strata.core.accept
  import io.github.nakulov.strata.sample.sheet.home.feature.home.SheetHomeFeature
  import io.github.nakulov.strata.sample.sheet.home.feature.home.model.SheetHomeAction
  import io.github.nakulov.strata.sample.sheet.home.router.SheetHomeRouter
  import io.github.nakulov.strata.sample.sheet.home.view.SheetHomeActions
  import io.github.nakulov.strata.sample.sheet.home.view.model.SheetHomeViewState
  import io.github.nakulov.strata.screen.news.NoEvents
  import io.github.nakulov.strata.screen.viewmodel.StrataViewModel
  import io.github.nakulov.strata.screen.viewmodel.viewStateOf
  import kotlinx.coroutines.flow.StateFlow

  internal class SheetHomeViewModel(
      private val feature: SheetHomeFeature,
  ) : StrataViewModel<SheetHomeViewState, NoEvents, SheetHomeActions, SheetHomeRouter>(
      features = listOf(feature),
      eventClass = NoEvents::class,
  ),
      SheetHomeActions {

      override val viewState: StateFlow<SheetHomeViewState> = viewStateOf(feature) { state ->
          SheetHomeViewState(count = state.count)
      }

      override val actions: SheetHomeActions
          get() = this

      override fun openSheet() {
          feature.accept(SheetHomeAction.OpenSheet)
      }

      override fun showResult(count: Int) {
          feature.accept(SheetHomeAction.ShowResult(count = count))
      }
  }
  ```

  `SheetHomeScreen.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.sheet.home

  import io.github.nakulov.strata.navigation.holder.Navigator
  import io.github.nakulov.strata.sample.sheet.home.feature.home.SheetHomeFeature
  import io.github.nakulov.strata.sample.sheet.home.router.SheetHomeRouter
  import io.github.nakulov.strata.sample.sheet.home.view.SheetHomeActions
  import io.github.nakulov.strata.sample.sheet.home.view.SheetHomeView
  import io.github.nakulov.strata.sample.sheet.home.view.model.SheetHomeViewState
  import io.github.nakulov.strata.sample.sheet.home.viewmodel.SheetHomeViewModel
  import io.github.nakulov.strata.screen.host.StrataScreen
  import io.github.nakulov.strata.screen.log.StrataScreenLogger
  import io.github.nakulov.strata.screen.news.NoEvents
  import io.github.nakulov.strata.screen.view.StrataView

  internal class SheetHomeScreen :
      StrataScreen<SheetHomeViewState, NoEvents, SheetHomeActions, SheetHomeRouter, SheetHomeViewModel>(
          viewModelClass = SheetHomeViewModel::class,
      ) {

      override val view: StrataView<SheetHomeViewState, NoEvents, SheetHomeActions> = SheetHomeView()

      override fun createViewModel(): SheetHomeViewModel {
          return SheetHomeViewModel(SheetHomeFeature())
      }

      override fun createRouter(navigator: Navigator, logger: StrataScreenLogger): SheetHomeRouter {
          return SheetHomeRouter(navigator, logger)
      }
  }
  ```

  `SheetScreens.kt` — вместо `import …sheet.home.SheetHome` — `import io.github.nakulov.strata.sample.sheet.home.SheetHomeScreen`; вместо строки 19:
  ```kotlin
          screen<SheetHomeRoute> { _ ->
              val homeScreen = remember { SheetHomeScreen() }
              homeScreen.Content()
          },
  ```
- [ ] 3. Запустить `./gradlew :sample:sheet:desktopTest --tests '*SheetScreensSpec*'` — `BUILD SUCCESSFUL`, три сценария
- [ ] 4. Запустить `./gradlew :sample:sheet:check` — `BUILD SUCCESSFUL`
- [ ] 5. Коммит — тест, код и удаление `SheetHome.kt` вместе

### Приёмка
- [ ] Запустить `./gradlew check` — `BUILD SUCCESSFUL`
- [ ] Что даёт этот PR — проверено: `git grep -nE "LocalResultReceiver|rememberSaveable" -- sample/sheet/src` ничего не выводит (код выхода 1 — так и должно быть)
- [ ] Крайние случаи обработаны: результата ещё нет, второй результат, результат чужого экрана, убийство процесса
- [ ] Критерии цели из «Обзора» — по пунктам

## Открыто
- Нет

## После завершения
- Ручная проверка: в `sample/app-android` открыть пример `sheet` → «Открыть sheet» → «Плюс один» → «Готово» — на экране «Результат: 1». Свернуть приложение, убить процесс (`adb shell am kill <пакет приложения>`), вернуться из списка недавних — «Результат: 1» на месте.
