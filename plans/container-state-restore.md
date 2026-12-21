# Состояние контейнера восстанавливается после убийства процесса

**Цель:** состояние фич контейнера и `rememberSaveable` его оболочки переживают убийство процесса и смену вкладки, как у обычного экрана.
**Архитектура:** хост держит по одному хранилищу сохранённого состояния на каждый контейнер дерева, вне `NavDisplay`. Декоратор Nav3 отдаёт это хранилище оболочке в обеих сценах перехода; для `rememberSaveable` у каждой сцены своя копия значений. Слот оболочки получает обратно внешние хранилища.
**Стек:** Kotlin Multiplatform, Compose Multiplatform 1.13.0, Navigation3 1.2.0, Kotest + KotestKit, MockK.

---

## Ограничения
- Не трогать: `strata-screen/src/commonMain`, `strata-screen/src/androidMain` — реестр раздаёт хост, экран уже берёт его правильно.
- Не трогать: `strata-navigation/src/commonMain/kotlin/io/github/nakulov/strata/navigation/host/ContainerOwners.kt` — другая задача и потребитель; повтор очистки по дереву — осознанное дублирование (груминг).
- Публичный API `strata-navigation` и поведение обычных экранов не меняются: все новые классы — `internal`.
- Порог покрытия `strata-navigation` (99) не снижать.
<!-- Упёрся в ограничение — остановись, новый круг обсуждения с пользователем. -->

## Обзор
- Что реализуется: сохранение `SavedStateHandle` и `rememberSaveable` записи-контейнера.
- Какую проблему решает, что даёт: в мастере после убийства процесса отметки сбрасываются в 0; `rememberSaveable` в любой оболочке теряется при смене вкладки.
- Как встраивается: декоратор записей-контейнеров в `rememberTreeNavEntries`, перед декоратором ViewModel.
- Критерии цели:
  - после `TestProcess.restart()` состояние фичи `StrataContainerScreen` на месте;
  - в мастере после перезапуска на месте отметки шагов 1 и 2 и сам шаг;
  - `rememberSaveable` оболочки переживает смену вкладки, перезапуск и экран на всё окно сверху;
  - контейнер закрыт и открыт заново — начальные значения;
  - состояние раскладки в слоте в оболочку не попадает;
  - Android: отметки мастера на шагах 1 и 2 и `rememberSaveable` оболочки целы после `adb shell am kill`.

## Контекст
- Задействованные файлы:
  - `strata-navigation/src/commonMain/kotlin/io/github/nakulov/strata/navigation/host/RememberTreeNavEntries.kt:33` — контейнерам даётся только декоратор ViewModel;
  - `strata-navigation/src/commonMain/kotlin/io/github/nakulov/strata/navigation/host/ContainerShell.kt:23` — оболочка и её слот;
  - `strata-screen/src/commonMain/kotlin/io/github/nakulov/strata/screen/host/RememberConnectedViewModel.kt:44` — `SavedStateHandle` экрана.
- Причина бага подтверждена тестами: без своего `SavedStateRegistryOwner` контейнер берёт реестр окна, и `SavedStateHandle` не находит сохранённого.
- Паттерны: карта по id записи, которая пишется в композиции и чистится по дереву, — `ContainerOwners.kt:13`; фабрика декоратора — `CreateContainerSceneDecorator.kt:9`; «убийство процесса» в тесте — `TestProcess`.
- Зависимости: `strata-navigation` в `desktopTest` берёт `strata-navigation-test`. Цикла нет, проверено сборкой: тот зависит от основного кода модуля, а не от тестов.
- Весь код плана собран и прогнан в отдельном клоне от `a2a8c19`: `check` восьми модулей из «Приёмки» зелёный.

## Структура файлов
Корни: `nav-main` = `strata-navigation/src/commonMain/kotlin/io/github/nakulov/strata/navigation/host`, `nav-common` = `strata-navigation/src/commonTest/kotlin/io/github/nakulov/strata/navigation/host`, `nav-desktop` = `strata-navigation/src/desktopTest/kotlin/io/github/nakulov/strata/navigation/host`.

Карта пакетов `strata-navigation`:
- `io.github.nakulov.strata.navigation.host.saving` — сохранённое состояние записей-контейнеров
- Источник структуры: `COM-PKG` — в документации проекта структуры модулей `strata-*` нет. `host` — плоский пакет со смешанными зонами, старые файлы не переносим. Зависимость одна: `host` → `host.saving`.

PR 1 (18 файлов), хранилище контейнера:
- Создать: `nav-main/saving/ContainerState.kt` — хранилище одной записи-контейнера
- Создать: `nav-main/saving/ContainerStates.kt` — состояния контейнеров дерева по id; вход: `register(containerId, state)`, `require(containerId)`, `retain(containerIds)`
- Создать: `nav-common/saving/ContainerStatesSpec.kt`, `ContainerStatesSpecData.kt` — поиск и удаление по дереву
- Создать: `nav-main/saving/RememberContainerStates.kt` — создаёт хранилища в хосте; вход: `rememberContainerStates(state): ContainerStates`
- Создать: `nav-desktop/saving/RememberContainerStatesSpec.kt`, `RememberContainerStatesSpecData.kt` — `SavedStateHandle` после перезапуска
- Создать: `nav-desktop/saving/CountTestShell.kt`, `SavedCountViewModel.kt` — тестовая оболочка со счётом
- Создать: `nav-main/saving/CreateContainerStateDecorator.kt` — отдаёт хранилище оболочке; вход: `createContainerStateDecorator(containerStates): NavEntryDecorator<Route>`
- Изменить: `nav-main/RememberTreeNavEntries.kt:13` — два декоратора у контейнеров
- Изменить: `strata-navigation/build.gradle.kts:27` — `TestProcess` в тестах
- Изменить: `strata-screen/src/commonTest/kotlin/io/github/nakulov/strata/screen/fixture/view/TestContainerScreen.kt:26` — фича с `Saver`
- Изменить: `strata-screen/src/desktopTest/kotlin/io/github/nakulov/strata/screen/host/StrataContainerScreenSpec.kt:112`, `StrataContainerScreenSpecData.kt:48` — случай с перезапуском
- Изменить: `sample/wizard/src/desktopTest/kotlin/io/github/nakulov/strata/sample/wizard/WizardScreensSpec.kt:34`, `WizardScreensSpecData.kt:9` — отметки после перезапуска
- Создать: `sample/wizard/src/desktopTest/kotlin/io/github/nakulov/strata/sample/wizard/SetProcessHost.kt` — общий хост внутри `TestProcess` для двух случаев с перезапуском

PR 2 (15 файлов), значения оболочки:
- Создать: `nav-main/saving/ShellValues.kt` — значения `rememberSaveable` оболочки по сценам; вход: `addScene(registry)`, `removeScene(registry)`, `getCurrent()`
- Создать: `nav-common/saving/ShellValuesSpec.kt`, `ShellValuesSpecData.kt` — чьи значения сохраняются
- Создать: `nav-main/saving/RememberContainerState.kt` — создаёт `ContainerState` внутри хранилища контейнера
- Создать: `nav-main/saving/SavedShell.kt` — оболочка в одной сцене со своей копией значений
- Изменить: `nav-main/saving/ContainerState.kt`, `RememberContainerStates.kt`, `CreateContainerStateDecorator.kt` — значения оболочки
- Создать: `nav-desktop/saving/CreateContainerStateDecoratorSpec.kt`, `CreateContainerStateDecoratorSpecData.kt` — `rememberSaveable` оболочки
- Создать: `nav-desktop/saving/CountScene.kt`, `CountSceneStrategy.kt` — раскладка в слоте со своим состоянием
- Изменить: `nav-desktop/saving/CountTestShell.kt` — счёт в `rememberSaveable`
- Изменить: `nav-main/ContainerShell.kt:12` — слоту внешние хранилища
- Изменить: `strata-navigation/README.md:104` — ограничение снято

## Прогресс
- `[x]` — сразу после завершения; ➕ — новая задача (только с согласия пользователя); ⚠️ — проблема или блокер.
- Отклонение от объёма — обнови план. Всё — не молча: сообщай пользователю.
- План синхронен с фактической работой.

## Обзор решения
- Подходы: из груминга — А+ «оболочка сохраняет всё, как обычный экран».
- Решения:
  - Хранилище контейнера — `SaveableStateProvider(id)` вне `NavDisplay`, один раз на контейнер. Почему: по одному ключу дважды он падает, а оболочка при переходе собрана в двух сценах.
  - Создание и очистка — внутри `rememberTreeNavEntries`, а не в `StrataNavHost`. Изменено при плане. Почему: состояние нужно только декоратору контейнеров, `StrataNavHost.kt` не меняется.
  - Оболочка — в `movableContentOf`. Изменено при плане, согласовано с пользователем: груминг отправлял этот случай на новое обсуждение. Почему: прототип показал, что ключи `rememberSaveable` в двух сценах разные — `AnimatedContent` добавляет к ним класс и ключ сцены; внутри `movableContentOf` они равны.
  - Порядок сцен — в отдельном `ShellValues`, а не в `ContainerState`. Почему: одна ответственность, и спека не требует ни композиции, ни навигации.
- Как вписывается в систему: хост → хранилище контейнера → копия значений сцены → декоратор ViewModel Nav3 → содержимое.
- Обратная совместимость: нужна — API прежний. Поведение меняется: состояние контейнеров с `Saver` теперь восстанавливается; назвать в описании PR 1.
- Запасной: если `movableContentOf` мешает панели с общим элементом на устройстве — оставляем PR 1, `rememberSaveable` оболочки возвращается на груминг.
- Отклонено:
  - только фичи и `SavedStateHandle` — `rememberSaveable` в оболочке остаётся ловушкой;
  - свой владелец реестра на контейнер — копия внутреннего `SaveableStateRegistryWrapper` из Compose;
  - чинить только в `strata-screen` — контейнер без `StrataContainerScreen` остался бы сломан.

## Технические детали
- Значения оболочки — `Map<String, List<Any?>>` из `SaveableStateRegistry.performSave()`, одним значением в реестре контейнера. `SaveableStateHolder` сам сохраняет вложенные карты того же вида, поэтому в Bundle они должны лечь так же; тестом на Android это не проверено — проверяется вручную, шаг 5 «После завершения».
- Поток:
  1. первый показ — значений нет, оболочка начинает с начальных;
  2. новая сцена при живой прежней — снимок её текущих значений;
  3. прежняя сцена ушла — сохраняется последняя живая;
  4. «назад» отменён — ушла вошедшая последней, снова сохраняется прежняя;
  5. живых сцен нет — запомнены значения последней ушедшей;
  6. контейнер ушёл из дерева — `removeState(id)`.
- Закрытый контейнер доигрывает анимацию: его сцена держит свой `ContainerState` через `remember`, поэтому удаление из карты её не роняет.
- Принято: изменения `rememberSaveable` в уходящей сцене после снимка теряются. Окно — только анимация.
- Ошибки: состояния контейнера нет при отрисовке — `checkNotNull` с id; несохраняемый тип — обычное исключение Compose через `canBeSaved`.

## Состав работ
**Шаги реализации** (в этой кодовой базе):
- PR 1: состояние фич контейнера переживает убийство процесса
  - [x] Задача 1: Карта состояний контейнеров
  - [x] Задача 2: Хранилище контейнера в хосте
  - [x] Приёмка
- PR 2: `rememberSaveable` оболочки переживает смену вкладки и убийство процесса
  - [x] Задача 3: Значения оболочки по сценам
  - [x] Задача 4: Своя копия значений у каждой сцены
  - [x] Задача 5: README без ограничения
  - [x] Приёмка

**После завершения** (внешнее, без чекбоксов):
- ручная проверка на Android — раздел «После завершения»

## PR 1: состояние фич контейнера переживает убийство процесса
**Объём:** пакет `host/saving`, подключение в `RememberTreeNavEntries.kt`, спеки `strata-navigation`, `strata-screen` и мастера; 18 файлов

### Задача 1: Карта состояний контейнеров
- Создать: `nav-main/saving/ContainerState.kt`, `nav-main/saving/ContainerStates.kt`
- Создать: `nav-common/saving/ContainerStatesSpec.kt`, `nav-common/saving/ContainerStatesSpecData.kt`

- [x] 1. Тест: контейнер в дереве, ушёл из дерева, ушёл один из двух

  `ContainerStatesSpecData.kt`:
  ```kotlin
  package io.github.nakulov.strata.navigation.host.saving

  const val NO_CONTAINER_STATE_MESSAGE = "Нет сохранённого состояния контейнера: записи-контейнера нет в дереве — tabs"
  ```
  `ContainerStatesSpec.kt`:
  ```kotlin
  package io.github.nakulov.strata.navigation.host.saving

  import androidx.compose.runtime.saveable.SaveableStateHolder
  import io.github.nakulov.kotestkit.shouldReturnTest
  import io.github.nakulov.kotestkit.shouldThrowWithMessageTest
  import io.github.nakulov.kotestkit.then
  import io.github.nakulov.kotestkit.`when`
  import io.github.nakulov.strata.navigation.INNER_TABS_ID
  import io.github.nakulov.strata.navigation.TABS_ID
  import io.kotest.core.spec.IsolationMode
  import io.kotest.core.spec.style.BehaviorSpec
  import io.mockk.every
  import io.mockk.justRun
  import io.mockk.mockk
  import io.mockk.verifySequence

  class ContainerStatesSpec : BehaviorSpec({
      isolationMode = IsolationMode.InstancePerRoot

      val state = mockk<ContainerState>()
      val stateHolder = mockk<SaveableStateHolder> {
          every { keys } returns setOf(TABS_ID, INNER_TABS_ID)
          justRun { removeState(any()) }
      }
      val states = ContainerStates(stateHolder)

      given(name = "контейнер остался в дереве") {
          states.register(TABS_ID, state)
          states.retain(setOf(TABS_ID))
          shouldReturnTest(expected = state) {
              states.require(TABS_ID)
          }
      }
      given(name = "контейнер ушёл из дерева") {
          states.register(TABS_ID, state)
          states.retain(emptySet())
          shouldThrowWithMessageTest<IllegalStateException>(message = NO_CONTAINER_STATE_MESSAGE) {
              states.require(TABS_ID)
          }
      }
      given(name = "один из двух контейнеров ушёл — удаляется только его сохранённое") {
          `when` {
              states.retain(setOf(TABS_ID))
              then {
                  verifySequence {
                      stateHolder.keys
                      stateHolder.removeState(INNER_TABS_ID)
                  }
              }
          }
      }
  })
  ```
- [x] 2. Минимальный код

  `ContainerState.kt`:
  ```kotlin
  package io.github.nakulov.strata.navigation.host.saving

  import androidx.savedstate.SavedStateRegistryOwner

  // Хранилище сохранённого состояния одной записи-контейнера: живёт в хосте, пока контейнер в дереве, поэтому одно на
  // обе сцены перехода.
  internal class ContainerState(
      val registryOwner: SavedStateRegistryOwner,
  )
  ```
  `ContainerStates.kt`:
  ```kotlin
  package io.github.nakulov.strata.navigation.host.saving

  import androidx.compose.runtime.saveable.SaveableStateHolder

  private const val NO_CONTAINER_STATE = "Нет сохранённого состояния контейнера: записи-контейнера нет в дереве — "

  // Состояния контейнеров дерева по id записи. Карта не snapshot: пишется и читается в композиции, перекомпозицию не
  // вызывает, как у ContainerOwners.
  internal class ContainerStates(
      private val stateHolder: SaveableStateHolder,
  ) {

      // Ключ — Any: декоратор берёт его из entry.contentKey, а SaveableStateHolder ключует состояния тоже по Any.
      private val statesById = mutableMapOf<Any, ContainerState>()

      fun register(containerId: Any, state: ContainerState) {
          statesById[containerId] = state
      }

      fun require(containerId: Any): ContainerState {
          return checkNotNull(statesById[containerId]) { NO_CONTAINER_STATE + containerId }
      }

      // Ключи — из stateHolder, а не из карты: после убийства процесса в нём есть и ещё не показанные контейнеры.
      fun retain(containerIds: Set<Any>) {
          statesById.keys.retainAll(containerIds)
          stateHolder.keys.filter { containerId -> containerId !in containerIds }
              .forEach { containerId -> stateHolder.removeState(containerId) }
      }
  }
  ```
- [x] 3. Запустить `./gradlew :strata-navigation:desktopTest --tests '*ContainerStatesSpec*'` — `BUILD SUCCESSFUL`
- [x] 4. Запустить `./gradlew :strata-navigation:check` — `BUILD SUCCESSFUL`
- [x] 5. Коммит — тест и код вместе

### Задача 2: Хранилище контейнера в хосте
- Создать: `nav-main/saving/RememberContainerStates.kt`, `nav-main/saving/CreateContainerStateDecorator.kt`
- Изменить: `nav-main/RememberTreeNavEntries.kt:13`, `strata-navigation/build.gradle.kts:27`
- Создать: `nav-desktop/saving/RememberContainerStatesSpec.kt`, `RememberContainerStatesSpecData.kt`, `CountTestShell.kt`, `SavedCountViewModel.kt`
- Изменить: `TestContainerScreen.kt`, `StrataContainerScreenSpec.kt`, `StrataContainerScreenSpecData.kt`, `WizardScreensSpec.kt`, `WizardScreensSpecData.kt`

- [x] 1. Падающие тесты: хост, экран контейнера, мастер

  `strata-navigation/build.gradle.kts`, первыми строками `getByName(/* name = */ "desktopTest").dependencies`:
  ```kotlin
              // TestProcess. Цикла нет: strata-navigation-test зависит от основного кода модуля, а не от его тестов.
              implementation(projects.strataNavigationTest)
  ```
  `SavedCountViewModel.kt`:
  ```kotlin
  package io.github.nakulov.strata.navigation.host.saving

  import androidx.lifecycle.SavedStateHandle
  import androidx.lifecycle.ViewModel
  import kotlinx.coroutines.flow.StateFlow

  private const val COUNT_KEY = "count"

  // ViewModel оболочки в тесте: счёт — в SavedStateHandle, как состояние фич у StrataContainerScreen.
  class SavedCountViewModel(
      private val handle: SavedStateHandle,
  ) : ViewModel() {

      val count: StateFlow<Int> = handle.getStateFlow(COUNT_KEY, initialValue = 0)

      fun increment() {
          handle[COUNT_KEY] = count.value + 1
      }
  }
  ```
  `CountTestShell.kt`:
  ```kotlin
  package io.github.nakulov.strata.navigation.host.saving

  import androidx.compose.foundation.clickable
  import androidx.compose.foundation.layout.Column
  import androidx.compose.foundation.text.BasicText
  import androidx.compose.runtime.Composable
  import androidx.compose.runtime.collectAsState
  import androidx.compose.runtime.getValue
  import androidx.compose.ui.Modifier
  import androidx.lifecycle.createSavedStateHandle
  import androidx.lifecycle.viewmodel.compose.viewModel
  import io.github.nakulov.strata.navigation.screen.ContainerScope

  // Исключение KT-TEST-6: оболочка теста сохранения. Клик по счёту увеличивает его; счёт живёт в SavedStateHandle
  // записи-контейнера — на экране видно, что из него восстановилось. label различает оболочки.
  @Composable
  fun CountTestShell(label: String, scope: ContainerScope) {
      val viewModel = viewModel { SavedCountViewModel(createSavedStateHandle()) }
      val count by viewModel.count
          .collectAsState()
      Column {
          BasicText(
              text = "$label · SavedStateHandle: $count",
              modifier = Modifier.clickable { viewModel.increment() },
          )
          scope.Content()
      }
  }
  ```
  `RememberContainerStatesSpecData.kt`:
  ```kotlin
  package io.github.nakulov.strata.navigation.host.saving

  import androidx.compose.foundation.text.BasicText
  import io.github.nakulov.strata.navigation.TestRoute
  import io.github.nakulov.strata.navigation.command.NavigationCommand
  import io.github.nakulov.strata.navigation.screen.ScreenFactory
  import io.github.nakulov.strata.navigation.screen.Screens
  import io.github.nakulov.strata.navigation.screen.container
  import io.github.nakulov.strata.navigation.screen.screen

  const val SAVING_ITEM_ID = 7L
  const val OUTER_HANDLE_ZERO = "Внешний · SavedStateHandle: 0"
  const val OUTER_HANDLE_ONE = "Внешний · SavedStateHandle: 1"
  const val INNER_HANDLE_ZERO = "Внутренний · SavedStateHandle: 0"
  const val INNER_HANDLE_ONE = "Внутренний · SavedStateHandle: 1"
  const val INNER_HANDLE_TWO = "Внутренний · SavedStateHandle: 2"

  private const val OUTER_LABEL = "Внешний"
  private const val INNER_LABEL = "Внутренний"
  private const val HOME_TEXT = "Главный"
  private const val FEED_TEXT = "Лента"
  private const val PROFILE_TEXT = "Профиль"
  private const val ITEM_TEXT = "Элемент"

  // Внешний контейнер — вкладки ленты и профиля, внутренний — мастер с одним шагом; главный экран — вне контейнеров.
  fun makeSavingScreens(): Screens {
      return Screens(
          setOf(
              makeOuterContainer(),
              makeInnerContainer(),
              screen<TestRoute.Home> { _ -> BasicText(text = HOME_TEXT) },
              screen<TestRoute.Feed> { _ -> BasicText(text = FEED_TEXT) },
              screen<TestRoute.Profile> { _ -> BasicText(text = PROFILE_TEXT) },
              screen<TestRoute.Item> { _ -> BasicText(text = ITEM_TEXT) },
          ),
      )
  }

  fun makeOpenInnerCommand(): NavigationCommand.StackCommand {
      return NavigationCommand.Push(route = TestRoute.Flow(itemId = SAVING_ITEM_ID))
  }

  fun makeOpenInnerInTabCommand(): NavigationCommand.StackCommand {
      return NavigationCommand.OnChild(command = makeOpenInnerCommand())
  }

  fun makeSelectFeedCommand(): NavigationCommand.StackCommand {
      return NavigationCommand.SelectTab(tab = TestRoute.Feed)
  }

  fun makeSelectProfileCommand(): NavigationCommand.StackCommand {
      return NavigationCommand.SelectTab(tab = TestRoute.Profile)
  }

  private fun makeOuterContainer(): ScreenFactory<TestRoute.Tabs> {
      return container<TestRoute.Tabs>(tabsFunction = { _ -> listOf(TestRoute.Feed, TestRoute.Profile) }) { _, scope ->
          CountTestShell(OUTER_LABEL, scope)
      }
  }

  private fun makeInnerContainer(): ScreenFactory<TestRoute.Flow> {
      return container<TestRoute.Flow>(
          tabsFunction = { route ->
              listOf(TestRoute.Item(id = route.itemId))
          },
      ) { _, scope -> CountTestShell(INNER_LABEL, scope) }
  }
  ```
  `RememberContainerStatesSpec.kt`:
  ```kotlin
  package io.github.nakulov.strata.navigation.host.saving

  import androidx.compose.ui.test.ExperimentalTestApi
  import androidx.compose.ui.test.onNodeWithText
  import androidx.compose.ui.test.performClick
  import androidx.compose.ui.test.runComposeUiTest
  import io.github.nakulov.kotestkit.then
  import io.github.nakulov.kotestkit.`when`
  import io.github.nakulov.strata.navigation.StrataNavigationTestApi
  import io.github.nakulov.strata.navigation.TestRoute
  import io.github.nakulov.strata.navigation.command.NavigationCommand
  import io.github.nakulov.strata.navigation.holder.createDetachedNavigationHolder
  import io.github.nakulov.strata.navigation.host.StrataNavHost
  import io.github.nakulov.strata.navigation.log.StrataNavigationLogger
  import io.github.nakulov.strata.navigation.test.process.TestProcess
  import io.kotest.core.spec.IsolationMode
  import io.kotest.core.spec.style.BehaviorSpec
  import io.mockk.mockk

  // Держатель живёт дольше процесса: дерево и id записей те же, заново создаётся только сохранённое состояние.
  @OptIn(ExperimentalTestApi::class, StrataNavigationTestApi::class)
  class RememberContainerStatesSpec : BehaviorSpec({
      isolationMode = IsolationMode.InstancePerRoot

      // Мок без заглушек: предупреждение держателя роняет тест.
      val logger = mockk<StrataNavigationLogger>()
      val tabsHolder = createDetachedNavigationHolder(
          makeSavingScreens(),
          TestRoute.Tabs,
          logger,
      )
      val homeHolder = createDetachedNavigationHolder(
          makeSavingScreens(),
          TestRoute.Home,
          logger,
      )
      val process = TestProcess()

      given(name = "процесс убит, контейнер на экране") {
          `when` {
              runComposeUiTest {
                  setContent { process.Content { StrataNavHost(tabsHolder) } }
                  onNodeWithText(OUTER_HANDLE_ZERO).performClick()
                  runOnIdle { process.restart() }
                  waitForIdle()
                  then {
                      onNodeWithText(OUTER_HANDLE_ONE).assertExists()
                  }
              }
          }
      }
      given(name = "процесс убит, вложенный контейнер — на фоновой вкладке") {
          `when` {
              runComposeUiTest {
                  setContent { process.Content { StrataNavHost(tabsHolder) } }
                  runOnIdle { tabsHolder.execute(makeOpenInnerInTabCommand()) }
                  onNodeWithText(INNER_HANDLE_ZERO).performClick()
                  runOnIdle { tabsHolder.execute(makeSelectProfileCommand()) }
                  onNodeWithText(INNER_HANDLE_ONE).assertDoesNotExist()
                  runOnIdle { process.restart() }
                  waitForIdle()
                  runOnIdle { tabsHolder.execute(makeSelectFeedCommand()) }
                  waitForIdle()
                  then {
                      onNodeWithText(INNER_HANDLE_ONE).assertExists()
                      onNodeWithText(OUTER_HANDLE_ZERO).assertExists()
                  }
              }
          }
      }
      given(name = "процесс убит, два контейнера с равным маршрутом") {
          `when` {
              runComposeUiTest {
                  setContent { process.Content { StrataNavHost(homeHolder) } }
                  runOnIdle { homeHolder.execute(makeOpenInnerCommand()) }
                  onNodeWithText(INNER_HANDLE_ZERO).performClick()
                  runOnIdle { homeHolder.execute(makeOpenInnerCommand()) }
                  onNodeWithText(INNER_HANDLE_ZERO).performClick()
                  onNodeWithText(INNER_HANDLE_ONE).performClick()
                  runOnIdle { process.restart() }
                  waitForIdle()
                  onNodeWithText(INNER_HANDLE_TWO).assertExists()
                  runOnIdle { homeHolder.execute(NavigationCommand.Pop()) }
                  waitForIdle()
                  then {
                      onNodeWithText(INNER_HANDLE_ONE).assertExists()
                  }
              }
          }
      }
      given(name = "контейнер закрыт и открыт заново") {
          `when` {
              runComposeUiTest {
                  setContent { process.Content { StrataNavHost(homeHolder) } }
                  runOnIdle { homeHolder.execute(makeOpenInnerCommand()) }
                  onNodeWithText(INNER_HANDLE_ZERO).performClick()
                  runOnIdle { homeHolder.execute(NavigationCommand.Pop()) }
                  onNodeWithText(INNER_HANDLE_ONE).assertDoesNotExist()
                  runOnIdle { process.restart() }
                  waitForIdle()
                  runOnIdle { homeHolder.execute(makeOpenInnerCommand()) }
                  waitForIdle()
                  then {
                      onNodeWithText(INNER_HANDLE_ZERO).assertExists()
                  }
              }
          }
      }
  })
  ```
  `TestContainerScreen.kt` — импорт `io.github.nakulov.strata.screen.fixture.feature.ScreenTestSaver` и функция:
  ```kotlin
      override fun createViewModel(): TestViewModel {
          return TestViewModel(
              feature = ScreenTestFeature(initialCount, saver = ScreenTestSaver()),
              screenEvents = events,
          )
      }
  ```
  `StrataContainerScreenSpecData.kt` — импорт `androidx.compose.runtime.State`; константы рядом с существующими:
  ```kotlin
  const val CONTAINER_SAVED_COUNT_SHOWN = "Счёт контейнера: 7"

  private const val CONTAINER_SAVED_COUNT = 7
  ```
  вместо `makeSharedContainerHolder`:
  ```kotlin
  fun makeTestContainerScreen(events: ScreenTestEvents): TestContainerScreen {
      return TestContainerScreen(events, initialCount = CONTAINER_COUNT)
  }

  fun makeSavedContainerScreen(events: ScreenTestEvents): TestContainerScreen {
      return TestContainerScreen(events, initialCount = CONTAINER_SAVED_COUNT)
  }

  // Вложенный экран берёт ViewModel контейнера: не создана раньше него — requireViewModel падает. Экран контейнера — из
  // State: после «убийства процесса» запись та же, а экран создаётся заново.
  fun makeSharedContainerHolder(
      containerScreen: State<TestContainerScreen>,
      navigationLogger: StrataNavigationLogger,
  ): NavigationHolder {
      return testNavigationHolder(
          Screens(
              setOf(
                  makeContainer { containerScreen.value },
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
  ```
  `makeContainerHolder` берёт экран из `makeTestContainerScreen(events)`. Общий закрытый `makeContainer` — один на оба холдера, список вкладок не дублируется:
  ```kotlin
  private fun makeContainer(
      containerScreenSupplier: () -> TestContainerScreen,
  ): ScreenFactory<ScreenTestRoute.Container> {
      return container<ScreenTestRoute.Container>(
          tabsFunction = { _ -> listOf<Route>(ScreenTestRoute.Home, ScreenTestRoute.SecondTab) },
      ) { _, scope -> containerScreenSupplier().Content(scope) }
  }
  ```
  `StrataContainerScreenSpec.kt` — импорт `io.github.nakulov.strata.navigation.test.process.TestProcess`; в случае «вложенный экран над панелью берёт ViewModel контейнера» вместо строки `val holder = …`:
  ```kotlin
          val containerScreen = mutableStateOf(makeTestContainerScreen(events))
          val holder = makeSharedContainerHolder(containerScreen, navigationLogger)
  ```
  и новый случай последним:
  ```kotlin
      given(name = "состояние фичи контейнера после убийства процесса") {
          val containerScreen = mutableStateOf(makeSavedContainerScreen(events))
          val holder = makeSharedContainerHolder(containerScreen, navigationLogger)
          val process = TestProcess()
          `when` {
              runComposeUiTest {
                  setContent {
                      process.Content {
                          TestHost(
                              holder,
                              logger,
                              isShown = true,
                          )
                      }
                  }
                  runOnIdle {
                      process.restart()
                      containerScreen.value = makeTestContainerScreen(events)
                  }
                  waitForIdle()
                  then {
                      onNodeWithText(CONTAINER_SAVED_COUNT_SHOWN).assertExists()
                  }
              }
          }
      }
  ```
  `WizardScreensSpecData.kt`:
  ```kotlin
  const val SECOND_MARKS_TWO_TEXT = "Шаг 2 · отметок: 2"
  const val HEADER_MARKS_TWO_TEXT = "Мастер · отметок: 2"
  ```
  `SetProcessHost.kt` — хост внутри `TestProcess`, общий для двух случаев с перезапуском:
  ```kotlin
  package io.github.nakulov.strata.sample.wizard

  import androidx.compose.ui.test.ComposeUiTest
  import androidx.compose.ui.test.ExperimentalTestApi
  import io.github.nakulov.strata.navigation.host.StrataNavHost
  import io.github.nakulov.strata.navigation.host.rememberNavigationHolder
  import io.github.nakulov.strata.navigation.log.StrataNavigationLogger
  import io.github.nakulov.strata.navigation.screen.Screens
  import io.github.nakulov.strata.navigation.test.process.TestProcess

  // Хост внутри TestProcess: process.restart() пересоздаёт держатель, как после убийства процесса.
  @OptIn(ExperimentalTestApi::class)
  fun ComposeUiTest.setProcessHost(
      process: TestProcess,
      screens: Screens,
      logger: StrataNavigationLogger,
  ) {
      setContent {
          process.Content {
              StrataNavHost(
                  rememberNavigationHolder(
                      screens,
                      HostTestRoute,
                      logger,
                  ),
              )
          }
      }
  }
  ```
  `WizardScreensSpec.kt` — импорт `io.github.nakulov.strata.navigation.test.process.TestProcess`; вместо создания `holder`:
  ```kotlin
      val screens = Screens(createWizardScreens() + screen<HostTestRoute> { _ -> ResultTestScreen() })
      val holder = testNavigationHolder(
          screens,
          HostTestRoute,
          logger,
      )
  ```
  и два случая последними:
  ```kotlin
      given(name = "отметка на первом шаге, затем процесс убит и восстановлен") {
          val process = TestProcess()
          `when` {
              runComposeUiTest {
                  setProcessHost(process, screens, logger)
                  onNodeWithText(OPEN_WIZARD_TEXT).performClick()
                  onNodeWithText(FIRST_MARK_TEXT).performClick()
                  runOnIdle { process.restart() }
                  waitForIdle()
                  then {
                      onNodeWithText(FIRST_NEXT_TEXT).assertExists()
                      onNodeWithText(HEADER_MARKS_ONE_TEXT).assertExists()
                  }
              }
          }
      }

      given(name = "отметки на двух шагах, затем процесс убит и восстановлен на шаге-диалоге") {
          val process = TestProcess()
          `when` {
              runComposeUiTest {
                  setProcessHost(process, screens, logger)
                  onNodeWithText(OPEN_WIZARD_TEXT).performClick()
                  onNodeWithText(FIRST_MARK_TEXT).performClick()
                  onNodeWithText(FIRST_NEXT_TEXT).performClick()
                  onNodeWithText(SECOND_MARK_TEXT).performClick()
                  runOnIdle { process.restart() }
                  waitForIdle()
                  then {
                      onNodeWithText(SECOND_MARKS_TWO_TEXT).assertExists()
                      onNodeWithText(HEADER_MARKS_TWO_TEXT).assertExists()
                  }
              }
          }
      }
  ```
- [x] 2. Запустить `./gradlew --continue :strata-navigation:desktopTest --tests '*RememberContainerStatesSpec*' :strata-screen:desktopTest --tests '*StrataContainerScreenSpec*' :sample:wizard:desktopTest --tests '*WizardScreensSpec*'` — падают шесть случаев на `assertExists`: не найдены «Внешний · SavedStateHandle: 1», «Внутренний · SavedStateHandle: 1», «Внутренний · SavedStateHandle: 2», «Счёт контейнера: 7», «Мастер · отметок: 1», «Шаг 2 · отметок: 2». Случай «контейнер закрыт и открыт заново» зелёный и до исправления — он сторожит очистку
- [x] 3. Минимальный код

  `RememberContainerStates.kt`:
  ```kotlin
  package io.github.nakulov.strata.navigation.host.saving

  import androidx.compose.runtime.Composable
  import androidx.compose.runtime.SideEffect
  import androidx.compose.runtime.key
  import androidx.compose.runtime.remember
  import androidx.compose.runtime.saveable.rememberSaveableStateHolder
  import androidx.savedstate.compose.LocalSavedStateRegistryOwner
  import io.github.nakulov.strata.navigation.tree.NavigationState

  // Вызывается до NavDisplay: SaveableStateProvider по одному ключу дважды падает, а оболочка при переходе рисуется в
  // двух сценах, — поэтому хранилище контейнера создаётся один раз здесь, а сцены берут готовое. Контейнеры — все из
  // дерева, а не только видимые: фоновая вкладка сохраняется вместе со своими.
  @Composable
  internal fun rememberContainerStates(state: NavigationState): ContainerStates {
      val stateHolder = rememberSaveableStateHolder()
      val containerStates = remember(stateHolder) { ContainerStates(stateHolder) }
      val containerIds = state.getAllEntries()
          .filter { entry -> entry.container != null }
          .map { entry -> entry.id }
      containerIds.forEach { containerId ->
          key(containerId) {
              stateHolder.SaveableStateProvider(containerId) {
                  containerStates.register(containerId, ContainerState(LocalSavedStateRegistryOwner.current))
              }
          }
      }
      // Эффект — после onDispose ушедшего SaveableStateProvider: тот пишет состояние, эффект его удаляет.
      SideEffect { containerStates.retain(containerIds.toSet()) }
      return containerStates
  }
  ```
  `CreateContainerStateDecorator.kt`:
  ```kotlin
  package io.github.nakulov.strata.navigation.host.saving

  import androidx.compose.runtime.CompositionLocalProvider
  import androidx.compose.runtime.remember
  import androidx.navigation3.runtime.NavEntryDecorator
  import androidx.savedstate.compose.LocalSavedStateRegistryOwner
  import io.github.nakulov.strata.navigation.Route

  // Даёт записи-контейнеру её хранилище сохранённого состояния. remember: закрытый контейнер уходит из containerStates
  // сразу, а его сцена ещё доигрывает анимацию.
  internal fun createContainerStateDecorator(containerStates: ContainerStates): NavEntryDecorator<Route> {
      return NavEntryDecorator { entry ->
          val state = remember { containerStates.require(entry.contentKey) }
          CompositionLocalProvider(LocalSavedStateRegistryOwner provides state.registryOwner) {
              entry.Content()
          }
      }
  }
  ```
  `RememberTreeNavEntries.kt` — импорты `io.github.nakulov.strata.navigation.host.saving.createContainerStateDecorator` и `io.github.nakulov.strata.navigation.host.saving.rememberContainerStates`; комментарий над функцией:
  ```kotlin
  // Декораторы Nav3 очищают ViewModel и rememberSaveable записи, ушедшей из их списка, — поэтому в список идут все
  // записи дерева, а не только видимые: фоновая вкладка живёт, пока она в дереве. Записям-контейнерам
  // декоратор rememberSaveable Nav3 не подходит: оболочка при переходе рисуется в двух сценах сразу, а
  // SaveableStateProvider по одному ключу дважды падает. Их хранилища — в rememberContainerStates, одно на обе сцены.
  // Порядок декораторов важен: ViewModel берёт SavedStateHandle из хранилища, которое дал предыдущий.
  ```
  после `val viewModelDecorator = …`:
  ```kotlin
      val containerStates = rememberContainerStates(state)
      val containerStateDecorator = remember(containerStates) { createContainerStateDecorator(containerStates) }
  ```
  и список декораторов контейнеров:
  ```kotlin
      val decoratedContainers = rememberDecoratedNavEntries(
          entries = containerEntries,
          entryDecorators = listOf(containerStateDecorator, viewModelDecorator),
      )
  ```
- [x] 4. Запустить команду шага 2 — `BUILD SUCCESSFUL`
- [x] 5. Запустить `./gradlew :strata-navigation:check :strata-screen:check :sample:wizard:check` — `BUILD SUCCESSFUL`
- [x] 6. Коммит — тесты и код вместе

### Приёмка
- [x] Запустить `./gradlew :strata-navigation:check :strata-navigation-test:check :strata-navigation-material3:check :strata-navigation-adaptive:check :strata-screen:check :sample:wizard:check :sample:tabs:check :sample:list-detail:check` — `BUILD SUCCESSFUL`
- [x] Состояние фич контейнера восстанавливается: спеки хоста, экрана контейнера и мастера зелёные
- [x] Крайние случаи: фоновая вкладка, два равных маршрута, закрыт и открыт заново
- [x] В описании PR: состояние контейнеров с `Saver` теперь восстанавливается — ✋ вручную: описание PR пишет человек при создании PR

## PR 2: `rememberSaveable` оболочки переживает смену вкладки и убийство процесса
**Объём:** пакет `host/saving`, слот в `ContainerShell.kt`, README `strata-navigation`; 15 файлов

### Задача 3: Значения оболочки по сценам
- Создать: `nav-main/saving/ShellValues.kt`
- Создать: `nav-common/saving/ShellValuesSpec.kt`, `nav-common/saving/ShellValuesSpecData.kt`

- [x] 1. Тест: сцен не было, вошла вторая, ушла первая, «назад» отменён, ушли все

  `ShellValuesSpecData.kt`:
  ```kotlin
  package io.github.nakulov.strata.navigation.host.saving

  private const val VALUE_KEY = "count"

  fun makeSavedValues(): Map<String, List<Any?>> {
      return mapOf(VALUE_KEY to listOf(element = "сохранённое"))
  }

  fun makeFirstSceneValues(): Map<String, List<Any?>> {
      return mapOf(VALUE_KEY to listOf(element = "первая сцена"))
  }

  fun makeSecondSceneValues(): Map<String, List<Any?>> {
      return mapOf(VALUE_KEY to listOf(element = "вторая сцена"))
  }
  ```
  `ShellValuesSpec.kt`:
  ```kotlin
  package io.github.nakulov.strata.navigation.host.saving

  import androidx.compose.runtime.saveable.SaveableStateRegistry
  import io.github.nakulov.kotestkit.TestOptions
  import io.github.nakulov.kotestkit.shouldReturnTest
  import io.kotest.core.spec.IsolationMode
  import io.kotest.core.spec.style.BehaviorSpec
  import io.mockk.every
  import io.mockk.mockk

  class ShellValuesSpec : BehaviorSpec({
      isolationMode = IsolationMode.InstancePerRoot

      val firstScene = mockk<SaveableStateRegistry> {
          every { performSave() } returns makeFirstSceneValues()
      }
      val secondScene = mockk<SaveableStateRegistry> {
          every { performSave() } returns makeSecondSceneValues()
      }
      val shellValues = ShellValues(makeSavedValues())

      shouldReturnTest(expected = makeSavedValues(), options = TestOptions(name = "сцен ещё не было")) {
          shellValues.getCurrent()
      }
      given(name = "вторая сцена вошла при живой первой") {
          shellValues.addScene(firstScene)
          shellValues.addScene(secondScene)
          shouldReturnTest(expected = makeSecondSceneValues()) {
              shellValues.getCurrent()
          }
      }
      given(name = "переход закончен — первая сцена ушла") {
          shellValues.addScene(firstScene)
          shellValues.addScene(secondScene)
          shellValues.removeScene(firstScene)
          shouldReturnTest(expected = makeSecondSceneValues()) {
              shellValues.getCurrent()
          }
      }
      given(name = "«назад» отменён — вторая сцена ушла") {
          shellValues.addScene(firstScene)
          shellValues.addScene(secondScene)
          shellValues.removeScene(secondScene)
          shouldReturnTest(expected = makeFirstSceneValues()) {
              shellValues.getCurrent()
          }
      }
      given(name = "ушли все сцены — остались значения последней") {
          shellValues.addScene(firstScene)
          shellValues.addScene(secondScene)
          shellValues.removeScene(firstScene)
          shellValues.removeScene(secondScene)
          shouldReturnTest(expected = makeSecondSceneValues()) {
              shellValues.getCurrent()
          }
      }
  })
  ```
- [x] 2. Минимальный код — `ShellValues.kt`:
  ```kotlin
  package io.github.nakulov.strata.navigation.host.saving

  import androidx.compose.runtime.saveable.SaveableStateRegistry

  // Значения rememberSaveable оболочки. При переходе она собрана в двух сценах, и у каждой своя копия: новая начинает
  // со значений прежней, сохраняется последняя живая. Живых нет — значения последней ушедшей ждут возвращения.
  internal class ShellValues(
      savedValues: Map<String, List<Any?>>,
  ) {

      private val sceneRegistries = mutableListOf<SaveableStateRegistry>()
      private var lastValues = savedValues

      fun addScene(registry: SaveableStateRegistry) {
          sceneRegistries += registry
      }

      fun removeScene(registry: SaveableStateRegistry) {
          sceneRegistries -= registry
          if (sceneRegistries.isEmpty()) {
              lastValues = registry.performSave()
          }
      }

      fun getCurrent(): Map<String, List<Any?>> {
          return sceneRegistries.lastOrNull()
              ?.performSave()
              ?: lastValues
      }
  }
  ```
- [x] 3. Запустить `./gradlew :strata-navigation:desktopTest --tests '*ShellValuesSpec*'` — `BUILD SUCCESSFUL`
- [x] 4. Запустить `./gradlew :strata-navigation:check` — `BUILD SUCCESSFUL`
- [x] 5. Коммит — тест и код вместе

### Задача 4: Своя копия значений у каждой сцены
- Создать: `nav-main/saving/RememberContainerState.kt`, `nav-main/saving/SavedShell.kt`
- Изменить: `nav-main/saving/ShellValues.kt`, `ContainerState.kt`, `RememberContainerStates.kt`, `CreateContainerStateDecorator.kt`, `nav-main/ContainerShell.kt:12`
- Создать: `nav-desktop/saving/CreateContainerStateDecoratorSpec.kt`, `CreateContainerStateDecoratorSpecData.kt`, `CountScene.kt`, `CountSceneStrategy.kt`
- Изменить: `nav-desktop/saving/CountTestShell.kt`

- [x] 1. Падающие тесты: смена вкладки, перезапуск, экран сверху, фоновая вкладка, закрыт и открыт, слот

  `CountTestShell.kt` целиком:
  ```kotlin
  package io.github.nakulov.strata.navigation.host.saving

  import androidx.compose.foundation.clickable
  import androidx.compose.foundation.layout.Column
  import androidx.compose.foundation.text.BasicText
  import androidx.compose.runtime.Composable
  import androidx.compose.runtime.collectAsState
  import androidx.compose.runtime.getValue
  import androidx.compose.runtime.mutableIntStateOf
  import androidx.compose.runtime.saveable.rememberSaveable
  import androidx.compose.runtime.setValue
  import androidx.compose.ui.Modifier
  import androidx.lifecycle.createSavedStateHandle
  import androidx.lifecycle.viewmodel.compose.viewModel
  import io.github.nakulov.strata.navigation.screen.ContainerScope

  // Исключение KT-TEST-6: оболочка теста сохранения. Клик по счёту увеличивает его; один счёт живёт в SavedStateHandle
  // записи-контейнера, другой — в rememberSaveable: на экране видно, что восстановилось. label различает оболочки.
  @Composable
  fun CountTestShell(label: String, scope: ContainerScope) {
      val viewModel = viewModel { SavedCountViewModel(createSavedStateHandle()) }
      val handleCount by viewModel.count
          .collectAsState()
      var saveableCount by rememberSaveable { mutableIntStateOf(value = 0) }
      Column {
          BasicText(
              text = "$label · SavedStateHandle: $handleCount",
              modifier = Modifier.clickable { viewModel.increment() },
          )
          BasicText(
              text = "$label · rememberSaveable: $saveableCount",
              modifier = Modifier.clickable { saveableCount += 1 },
          )
          scope.Content()
      }
  }
  ```
  `CountScene.kt`:
  ```kotlin
  package io.github.nakulov.strata.navigation.host.saving

  import androidx.compose.foundation.clickable
  import androidx.compose.foundation.layout.Column
  import androidx.compose.foundation.text.BasicText
  import androidx.compose.runtime.Composable
  import androidx.compose.runtime.getValue
  import androidx.compose.runtime.mutableIntStateOf
  import androidx.compose.runtime.saveable.rememberSaveable
  import androidx.compose.runtime.setValue
  import androidx.compose.ui.Modifier
  import androidx.navigation3.runtime.NavEntry
  import androidx.navigation3.scene.Scene
  import io.github.nakulov.strata.navigation.Route

  // Исключение KT-TEST-6, отступление от KT-KIT-3, как у PairScene: настоящая сцена со своим rememberSaveable — как
  // раскладка панелей рядом со списком. Рисуется в слоте оболочки; клик по счёту увеличивает его.
  data class CountScene(
      private val entry: NavEntry<Route>,
      override val previousEntries: List<NavEntry<Route>>,
  ) : Scene<Route> {

      override val key: Any = entry.contentKey
      override val entries: List<NavEntry<Route>> = listOf(entry)
      override val content: @Composable () -> Unit = {
          var count by rememberSaveable { mutableIntStateOf(value = 0) }
          Column {
              BasicText(text = "Раскладка: $count", modifier = Modifier.clickable { count += 1 })
              entry.Content()
          }
      }
  }
  ```
  `CountSceneStrategy.kt`:
  ```kotlin
  package io.github.nakulov.strata.navigation.host.saving

  import androidx.navigation3.runtime.NavEntry
  import androidx.navigation3.scene.Scene
  import androidx.navigation3.scene.SceneStrategy
  import androidx.navigation3.scene.SceneStrategyScope
  import io.github.nakulov.strata.navigation.Route

  // Отступление от KT-KIT-3, как у PairSceneStrategy: стратегия должна собирать настоящую сцену.
  class CountSceneStrategy : SceneStrategy<Route> {

      override fun SceneStrategyScope<Route>.calculateScene(entries: List<NavEntry<Route>>): Scene<Route> {
          return CountScene(entry = entries.last(), previousEntries = entries.dropLast(n = 1))
      }
  }
  ```
  `CreateContainerStateDecoratorSpecData.kt`:
  ```kotlin
  package io.github.nakulov.strata.navigation.host.saving

  import io.github.nakulov.strata.navigation.TestRoute
  import io.github.nakulov.strata.navigation.command.NavigationCommand

  const val OUTER_SAVEABLE_ZERO = "Внешний · rememberSaveable: 0"
  const val OUTER_SAVEABLE_ONE = "Внешний · rememberSaveable: 1"
  const val INNER_SAVEABLE_ZERO = "Внутренний · rememberSaveable: 0"
  const val INNER_SAVEABLE_ONE = "Внутренний · rememberSaveable: 1"
  const val LAYOUT_ZERO = "Раскладка: 0"
  const val LAYOUT_ONE = "Раскладка: 1"

  // Экран на всё окно поверх контейнера: сцен оболочки не остаётся.
  fun makeCoverCommand(): NavigationCommand.StackCommand {
      return NavigationCommand.Push(route = TestRoute.Home)
  }
  ```
  `CreateContainerStateDecoratorSpec.kt`:
  ```kotlin
  package io.github.nakulov.strata.navigation.host.saving

  import androidx.compose.ui.test.ExperimentalTestApi
  import androidx.compose.ui.test.onNodeWithText
  import androidx.compose.ui.test.performClick
  import androidx.compose.ui.test.runComposeUiTest
  import io.github.nakulov.kotestkit.then
  import io.github.nakulov.kotestkit.`when`
  import io.github.nakulov.strata.navigation.StrataNavigationTestApi
  import io.github.nakulov.strata.navigation.TestRoute
  import io.github.nakulov.strata.navigation.command.NavigationCommand
  import io.github.nakulov.strata.navigation.holder.createDetachedNavigationHolder
  import io.github.nakulov.strata.navigation.host.StrataNavHost
  import io.github.nakulov.strata.navigation.log.StrataNavigationLogger
  import io.github.nakulov.strata.navigation.test.process.TestProcess
  import io.kotest.core.spec.IsolationMode
  import io.kotest.core.spec.style.BehaviorSpec
  import io.mockk.mockk

  // rememberSaveable оболочки. Смена вкладки — новая сцена: оболочка собирается заново, прежняя доигрывает анимацию.
  @OptIn(ExperimentalTestApi::class, StrataNavigationTestApi::class)
  class CreateContainerStateDecoratorSpec : BehaviorSpec({
      isolationMode = IsolationMode.InstancePerRoot

      // Мок без заглушек: предупреждение держателя роняет тест.
      val logger = mockk<StrataNavigationLogger>()
      val tabsHolder = createDetachedNavigationHolder(
          makeSavingScreens(),
          TestRoute.Tabs,
          logger,
      )
      val homeHolder = createDetachedNavigationHolder(
          makeSavingScreens(),
          TestRoute.Home,
          logger,
      )
      val process = TestProcess()

      given(name = "вкладка сменилась") {
          `when` {
              runComposeUiTest {
                  setContent { StrataNavHost(tabsHolder) }
                  onNodeWithText(OUTER_SAVEABLE_ZERO).performClick()
                  runOnIdle { tabsHolder.execute(makeSelectProfileCommand()) }
                  waitForIdle()
                  then {
                      onNodeWithText(OUTER_SAVEABLE_ONE).assertExists()
                  }
              }
          }
      }
      given(name = "процесс убит") {
          `when` {
              runComposeUiTest {
                  setContent { process.Content { StrataNavHost(tabsHolder) } }
                  onNodeWithText(OUTER_SAVEABLE_ZERO).performClick()
                  runOnIdle { process.restart() }
                  waitForIdle()
                  then {
                      onNodeWithText(OUTER_SAVEABLE_ONE).assertExists()
                  }
              }
          }
      }
      given(name = "процесс убит сразу после смены вкладки") {
          `when` {
              runComposeUiTest {
                  setContent { process.Content { StrataNavHost(tabsHolder) } }
                  onNodeWithText(OUTER_SAVEABLE_ZERO).performClick()
                  runOnIdle { tabsHolder.execute(makeSelectProfileCommand()) }
                  runOnIdle { process.restart() }
                  waitForIdle()
                  then {
                      onNodeWithText(OUTER_SAVEABLE_ONE).assertExists()
                  }
              }
          }
      }
      given(name = "контейнер закрыт экраном на всё окно, процесс убит, экран закрыт") {
          `when` {
              runComposeUiTest {
                  setContent { process.Content { StrataNavHost(tabsHolder) } }
                  onNodeWithText(OUTER_SAVEABLE_ZERO).performClick()
                  runOnIdle { tabsHolder.execute(makeCoverCommand()) }
                  onNodeWithText(OUTER_SAVEABLE_ONE).assertDoesNotExist()
                  runOnIdle { process.restart() }
                  waitForIdle()
                  runOnIdle { tabsHolder.execute(NavigationCommand.Pop()) }
                  waitForIdle()
                  then {
                      onNodeWithText(OUTER_SAVEABLE_ONE).assertExists()
                  }
              }
          }
      }
      given(name = "вложенный контейнер ушёл на фоновую вкладку и вернулся") {
          `when` {
              runComposeUiTest {
                  setContent { StrataNavHost(tabsHolder) }
                  runOnIdle { tabsHolder.execute(makeOpenInnerInTabCommand()) }
                  onNodeWithText(INNER_SAVEABLE_ZERO).performClick()
                  runOnIdle { tabsHolder.execute(makeSelectProfileCommand()) }
                  onNodeWithText(INNER_SAVEABLE_ONE).assertDoesNotExist()
                  runOnIdle { tabsHolder.execute(makeSelectFeedCommand()) }
                  waitForIdle()
                  then {
                      onNodeWithText(INNER_SAVEABLE_ONE).assertExists()
                      onNodeWithText(OUTER_SAVEABLE_ZERO).assertExists()
                  }
              }
          }
      }
      given(name = "контейнер закрыт и открыт заново") {
          `when` {
              runComposeUiTest {
                  setContent { StrataNavHost(homeHolder) }
                  runOnIdle { homeHolder.execute(makeOpenInnerCommand()) }
                  onNodeWithText(INNER_SAVEABLE_ZERO).performClick()
                  runOnIdle { homeHolder.execute(NavigationCommand.Pop()) }
                  onNodeWithText(INNER_SAVEABLE_ONE).assertDoesNotExist()
                  runOnIdle { homeHolder.execute(makeOpenInnerCommand()) }
                  waitForIdle()
                  then {
                      onNodeWithText(INNER_SAVEABLE_ZERO).assertExists()
                  }
              }
          }
      }
      given(name = "состояние раскладки в слоте при смене вкладки в оболочку не попадает") {
          `when` {
              runComposeUiTest {
                  setContent { StrataNavHost(tabsHolder, sceneStrategies = listOf(CountSceneStrategy())) }
                  onNodeWithText(LAYOUT_ZERO).performClick()
                  onNodeWithText(LAYOUT_ONE).assertExists()
                  runOnIdle { tabsHolder.execute(makeSelectProfileCommand()) }
                  waitForIdle()
                  then {
                      onNodeWithText(LAYOUT_ZERO).assertExists()
                  }
              }
          }
      }
  })
  ```
- [x] 2. Запустить `./gradlew :strata-navigation:desktopTest --tests '*CreateContainerStateDecoratorSpec*'` — падают четыре случая из семи на `assertExists`: «вкладка сменилась», «процесс убит сразу после смены вкладки», «контейнер закрыт экраном на всё окно…» — не найден «Внешний · rememberSaveable: 1»; «вложенный контейнер ушёл на фоновую вкладку…» — не найден «Внутренний · rememberSaveable: 1». Остальные три зелёные: «процесс убит» — тест идёт в той же JVM, и ключ сцены не меняется; «закрыт и открыт» и «слот» сторожат новый код
- [x] 3. Минимальный код

  `ShellValues.kt` — импорт `androidx.compose.runtime.saveable.Saver` и первым в теле класса (в задаче 3 его нет: без вызова он роняет порог покрытия):
  ```kotlin
      companion object {

          val saver: Saver<ShellValues, Map<String, List<Any?>>> = Saver(
              save = { shellValues -> shellValues.getCurrent() },
              restore = { savedValues -> ShellValues(savedValues) },
          )
      }
  ```
  `ContainerState.kt` целиком:
  ```kotlin
  package io.github.nakulov.strata.navigation.host.saving

  import androidx.compose.runtime.saveable.SaveableStateRegistry
  import androidx.savedstate.SavedStateRegistryOwner

  // Хранилище сохранённого состояния одной записи-контейнера: живёт в хосте, пока контейнер в дереве, поэтому одно на
  // обе сцены перехода. canBeSavedPredicate — проверка типа платформой: несохраняемое значение падает сразу, как у
  // экрана.
  internal class ContainerState(
      val registryOwner: SavedStateRegistryOwner,
      val shellValues: ShellValues,
      private val canBeSavedPredicate: (Any) -> Boolean,
  ) {

      fun createSceneRegistry(): SaveableStateRegistry {
          return SaveableStateRegistry(restoredValues = shellValues.getCurrent(), canBeSaved = canBeSavedPredicate)
      }
  }
  ```
  `RememberContainerState.kt`:
  ```kotlin
  package io.github.nakulov.strata.navigation.host.saving

  import androidx.compose.runtime.Composable
  import androidx.compose.runtime.remember
  import androidx.compose.runtime.saveable.LocalSaveableStateRegistry
  import androidx.compose.runtime.saveable.rememberSaveable
  import androidx.savedstate.compose.LocalSavedStateRegistryOwner

  private const val NO_REGISTRY = "Нет SaveableStateRegistry: состояние контейнера создаётся внутри SaveableStateProvider"

  // Вызывается внутри SaveableStateProvider контейнера: значения оболочки сохраняются в его реестр одним значением.
  @Composable
  internal fun rememberContainerState(): ContainerState {
      val registryOwner = LocalSavedStateRegistryOwner.current
      val registry = checkNotNull(LocalSaveableStateRegistry.current) { NO_REGISTRY }
      val shellValues = rememberSaveable(saver = ShellValues.saver) { ShellValues(savedValues = emptyMap()) }
      return remember(registryOwner, registry, shellValues) {
          ContainerState(
              registryOwner,
              shellValues,
              canBeSavedPredicate = { value -> registry.canBeSaved(value) },
          )
      }
  }
  ```
  `SavedShell.kt`:
  ```kotlin
  package io.github.nakulov.strata.navigation.host.saving

  import androidx.compose.runtime.Composable
  import androidx.compose.runtime.CompositionLocalProvider
  import androidx.compose.runtime.DisposableEffect
  import androidx.compose.runtime.movableContentOf
  import androidx.compose.runtime.remember
  import androidx.compose.runtime.saveable.LocalSaveableStateRegistry
  import androidx.compose.runtime.snapshots.Snapshot
  import androidx.savedstate.compose.LocalSavedStateRegistryOwner

  // Оболочка контейнера в одной сцене: со своей копией значений rememberSaveable и общим на обе сцены хранилищем записи.
  // movableContentOf — ради ключей: rememberSaveable берёт ключ из места в композиции, а NavDisplay добавляет к нему
  // класс и ключ сцены, и новая сцена не нашла бы значений прежней. Внутри movableContentOf отсчёт ключей начинается
  // заново, и в обеих сценах они равны.
  @Composable
  internal fun SavedShell(state: ContainerState, contentAction: @Composable () -> Unit) {
      // Без наблюдения: копия снимается один раз, следить за состоянием прежней сцены новой незачем.
      val sceneRegistry = remember(state) { Snapshot.withoutReadObservation { state.createSceneRegistry() } }
      val shell = remember { movableContentOf<@Composable () -> Unit> { shellAction -> shellAction() } }
      CompositionLocalProvider(
          LocalSaveableStateRegistry provides sceneRegistry,
          LocalSavedStateRegistryOwner provides state.registryOwner,
      ) {
          shell(contentAction)
      }
      // После содержимого: onDispose идут в обратном порядке, и значения снимаются до ухода rememberSaveable оболочки.
      DisposableEffect(sceneRegistry) {
          state.shellValues.addScene(sceneRegistry)
          onDispose { state.shellValues.removeScene(sceneRegistry) }
      }
  }
  ```
  `CreateContainerStateDecorator.kt` целиком:
  ```kotlin
  package io.github.nakulov.strata.navigation.host.saving

  import androidx.compose.runtime.remember
  import androidx.navigation3.runtime.NavEntryDecorator
  import io.github.nakulov.strata.navigation.Route

  // Даёт записи-контейнеру её хранилище сохранённого состояния. remember: закрытый контейнер уходит из containerStates
  // сразу, а его сцена ещё доигрывает анимацию.
  internal fun createContainerStateDecorator(containerStates: ContainerStates): NavEntryDecorator<Route> {
      return NavEntryDecorator { entry ->
          val state = remember { containerStates.require(entry.contentKey) }
          SavedShell(state) { entry.Content() }
      }
  }
  ```
  `RememberContainerStates.kt` — убрать импорт `androidx.savedstate.compose.LocalSavedStateRegistryOwner`, тело `SaveableStateProvider`:
  ```kotlin
                  containerStates.register(containerId, rememberContainerState())
  ```
  `ContainerShell.kt` целиком:
  ```kotlin
  package io.github.nakulov.strata.navigation.host

  import androidx.compose.runtime.Composable
  import androidx.compose.runtime.CompositionLocalProvider
  import androidx.compose.runtime.saveable.LocalSaveableStateRegistry
  import androidx.navigation3.runtime.NavEntry
  import androidx.savedstate.compose.LocalSavedStateRegistryOwner
  import io.github.nakulov.strata.navigation.Route
  import io.github.nakulov.strata.navigation.screen.ContainerScope
  import io.github.nakulov.strata.navigation.screen.LocalContainerScope
  import io.github.nakulov.strata.navigation.tree.EntryContainer
  import io.github.nakulov.strata.navigation.tree.StackEntry

  // Оболочка одного контейнера: запись-контейнер рисуется под своей областью — вкладки и активная из дерева, слот —
  // то, что внутри контейнера: следующая оболочка или экран вкладки. shownEntry — запись стека этого контейнера, через
  // которую виден экран: сам экран или вложенный контейнер. Слот получает хранилища, которые были снаружи оболочки:
  // состояние раскладки вокруг экранов — не состояние оболочки.
  internal class ContainerShell(
      val containerId: String,
      val shownEntry: StackEntry,
      private val entry: NavEntry<Route>,
      private val container: EntryContainer,
  ) {

      @Composable
      fun Content(shownRoutes: List<Route>, slotAction: @Composable () -> Unit) {
          val outerRegistry = LocalSaveableStateRegistry.current
          val outerRegistryOwner = LocalSavedStateRegistryOwner.current
          val scope = ContainerScope(
              containerId = containerId,
              tabs = container.tabs.map { stack -> stack.tab },
              activeTab = container.activeTab,
              shownRoutes = shownRoutes,
              contentAction = {
                  CompositionLocalProvider(
                      LocalSaveableStateRegistry provides outerRegistry,
                      LocalSavedStateRegistryOwner provides outerRegistryOwner,
                      content = slotAction,
                  )
              },
          )
          CompositionLocalProvider(LocalContainerScope provides scope) {
              entry.Content()
          }
      }
  }
  ```
- [x] 4. Запустить `./gradlew :strata-navigation:desktopTest --tests '*host.saving*'` — `BUILD SUCCESSFUL`
- [x] 5. Запустить `./gradlew :strata-navigation:check` — `BUILD SUCCESSFUL`
- [x] 6. Коммит — тесты и код вместе

### Задача 5: README без ограничения
- Изменить: `strata-navigation/README.md:104` — `rememberSaveable` в оболочке работает

- [x] 1. Заменить две фразы «У записи-контейнера нет `rememberSaveable`… Состояние оболочки — из дерева или ViewModel контейнера.»; абзац кончается словами «подсветка не отстаёт от экрана.», новый — следом:
  ```markdown
  `rememberSaveable` и `SavedStateHandle` в оболочке работают как на обычном экране: переживают смену вкладки, поворот и
  убийство процесса, пока контейнер есть в дереве. Во время перехода оболочка рисуется в двух сценах сразу, и у каждой
  своя копия `rememberSaveable`: новая начинает со значений прежней, а изменения в уходящей после этого теряются.
  ```
  Тест: не применим — документация без логики.
- [x] 2. Коммит

### Приёмка
- [x] Запустить `./gradlew :strata-navigation:check :strata-navigation-test:check :strata-navigation-material3:check :strata-navigation-adaptive:check :strata-screen:check :sample:wizard:check :sample:tabs:check :sample:list-detail:check` — `BUILD SUCCESSFUL`
- [x] `rememberSaveable` оболочки переживает смену вкладки и перезапуск: `CreateContainerStateDecoratorSpec` зелёная
- [x] Крайние случаи: отменённый «назад», нет живых сцен, закрыт и открыт заново, раскладка в слоте
- [x] Критерии цели из «Обзора» — по пунктам, кроме проверки на Android
- [x] Документация: `strata-navigation/README.md`

## Открыто
- Нет

## После завершения
- Ручная проверка на Android (настройки эмулятора не менять):
  1. «Пример: мастер», на шаге 1 «отметить», свернуть, `adb shell am kill <пакет>`, вернуться из недавних — «Мастер · отметок: 1».
  2. Шаг 2, «отметить», снова свернуть и убить — открыт шаг 2, отметок 2.
  3. Повернуть экран — отметки на месте; после поворота снова убить процесс — тоже на месте.
  4. «Пример: вкладки» — при смене вкладки панель стоит на месте, без рывка.
  5. После PR 2, `rememberSaveable` оболочки. Временно, без коммита, добавить в оболочку мастера счёт с кликом: `var count by rememberSaveable { mutableIntStateOf(value = 0) }`. Нажать, свернуть, `adb shell am kill <пакет>`, вернуться из недавних — счёт прежний; перейти на шаг 2 — счёт прежний. Правку откатить. Падение или 0 — значения оболочки не легли в Bundle: критерий PR 2 не выполнен, вернуться к обсуждению.
