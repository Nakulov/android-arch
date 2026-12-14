# Шаги мастера в стеке контейнера с его ViewModel

**Цель:** мастер собирается: Router контейнера кладёт шаг в стек шагов, шаг (и шаг-диалог) достаёт ViewModel контейнера.
**Архитектура:** команда-обёртка `OnChild` адресует активный стек контейнера на вершине. Хост держит реестр «id контейнера → хранилище ViewModel» и даёт каждой записи хранилище ближайшего контейнера; шаг получает его вторым параметром `screen<R> { route, parent -> }`. `strata-screen` достаёт из него ViewModel, не создавая, — `requireViewModel`.
**Стек:** Kotlin Multiplatform, Compose Multiplatform, Navigation 3, androidx.lifecycle ViewModel, Kotest + KotestKit, mockk.

---

## Ограничения
- Не реализуем: `container<R>`, оболочку, `NavigationState.getContainerPath` — подзадача «Контейнер с оболочкой» эпика #6, уже в `dev`; только вызываем.
- Не делаем пример «мастер» — подзадача «Примеры» эпика #6.

## Обзор
- Что реализуется: `NavigationCommand.OnChild`; реестр хранилищ контейнеров в хосте; перегрузка `screen<R> { route, parent -> }`; `ViewModelStoreOwner.requireViewModel<VM>()`.
- Какую проблему решает, что даёт: мастер (контейнер с одним стеком шагов и общей фичей) нельзя было собрать — `Push` контейнера ложился над ним, шаг не видел ViewModel контейнера.
- Как встраивается: `OnChild` — третья обёртка рядом с `OnParent`/`OnRoot` в `CommandReducer`; реестр — в `StrataNavHost` рядом с `HostEntryFactory`; `requireViewModel` — рядом с `StrataViewModel`.
- Критерии цели:
  - `./gradlew :strata-navigation:check :strata-screen:check` — `BUILD SUCCESSFUL`;
  - `OnChild` кладёт в активный стек контейнера; в `Sequence` после `SelectTab` — в выбранную вкладку; не контейнер — ошибка;
  - UI-тест: шаг и шаг-диалог получают ViewModel, созданную оболочкой контейнера;
  - `requireViewModel`: созданная — та же; не созданная — ошибка с сообщением.

## Контекст
- Задействованные файлы:
  - `strata-navigation/src/commonMain/kotlin/io/github/nakulov/strata/navigation/command/CommandReducer.kt:34-46` — `reduceAt`, обёртки `OnParent`/`OnRoot`
  - `…/command/NavigationCommand.kt:49-57` — `OnParent`, `OnRoot`
  - `…/command/TabReducer.kt:6-15` — образец ошибки «на вершине не контейнер»
  - `…/tree/StackAddress.kt:11-14` — `StackAddress.Tab(containerId, tab)`
  - `…/tree/NavigationState.kt:84` — `getContainerPath(entryId)`: контейнеры записи от внешнего к внутреннему
  - `…/host/HostEntryFactory.kt:15-29` — `NavEntry` записи, `CompositionLocalProvider` навигатора и получателя
  - `…/host/RememberTreeNavEntries.kt:20-27` — `createNavEntry` для экранов и контейнеров; контейнеры — только в декораторе ViewModel
  - `…/host/ContainerShell.kt:27-28` — контент записи-контейнера рисуется в оболочке, слот — внутри него
  - `…/host/StrataNavHost.kt:37` — `HostEntryFactory` создаётся в хосте
  - `…/screen/ScreenBuilder.kt:11-23`, `…/screen/LambdaScreenFactory.kt` — `screen<R> { route -> }`
  - `…/screen/LocalContainerScope.kt` — образец internal `CompositionLocal` с ошибкой по умолчанию
  - `strata-screen/src/commonMain/kotlin/io/github/nakulov/strata/screen/host/StrataScreen.kt:79-83` — ViewModel экрана: `viewModel(modelClass = viewModelClass, factory)`, ключ по умолчанию
- Паттерны: решатели команд — `internal`, спека с моками решателей (`CommandReducerSpec`); UI-тесты хоста — `StrataNavHostSpec` (desktopTest) с моком `HostEvents` и тестовыми экранами-composable.
- Зависимости: `androidx.lifecycle` (`ViewModelStore`, `ViewModelStoreOwner`, `ViewModelProvider`, `LocalViewModelStoreOwner`) — уже в `strata-navigation` и `strata-screen`.

## Структура файлов
PR 1 — `OnChild`:
- Изменить: `strata-navigation/src/commonMain/kotlin/io/github/nakulov/strata/navigation/command/NavigationCommand.kt:49` — команда `OnChild`
- Изменить: `strata-navigation/src/commonMain/kotlin/io/github/nakulov/strata/navigation/command/CommandReducer.kt:43` — адрес активного стека контейнера на вершине
- Изменить: `strata-navigation/src/commonTest/kotlin/io/github/nakulov/strata/navigation/command/CommandReducerSpec.kt`, `CommandReducerSpecData.kt` — адрес, `Sequence` после `SelectTab`, не контейнер
- Изменить: `strata-navigation/README.md:136` — `OnChild` в таблице команд, мастер

PR 2 — хост знает хранилище ближайшего контейнера записи:
- Создать: `strata-navigation/src/commonMain/kotlin/io/github/nakulov/strata/navigation/host/ContainerOwners.kt` — реестр «id контейнера → хранилище»; вход: `register(containerId, owner)`, `retainIn(state)`, `createParentOwner(containerId: String?): ViewModelStoreOwner`
- Создать: `strata-navigation/src/commonTest/kotlin/io/github/nakulov/strata/navigation/host/ContainerOwnersSpec.kt`, `ContainerOwnersSpecData.kt` — есть, ушёл из дерева, не в композиции, вне контейнера
- Создать: `strata-navigation/src/commonMain/kotlin/io/github/nakulov/strata/navigation/screen/LocalParentStoreOwner.kt` — хранилище ближайшего контейнера записи в композиции
- Изменить: `strata-navigation/src/commonMain/kotlin/io/github/nakulov/strata/navigation/host/HostEntryFactory.kt:15` — запись-контейнер пишет хранилище в реестр, каждая запись получает хранилище контейнера; вход: `createNavEntry(entry, state)`
- Изменить: `strata-navigation/src/commonMain/kotlin/io/github/nakulov/strata/navigation/host/RememberTreeNavEntries.kt:22,26` — передаёт дерево в `createNavEntry`
- Изменить: `strata-navigation/src/commonMain/kotlin/io/github/nakulov/strata/navigation/host/StrataNavHost.kt:37` — реестр хоста, очистка по дереву
- Изменить: `strata-navigation/src/desktopTest/kotlin/io/github/nakulov/strata/navigation/host/StrataNavHostSpec.kt`, `StrataNavHostSpecData.kt` — запись получает хранилище ближайшего контейнера (вложенные контейнеры)
- Изменить: `strata-navigation/src/desktopTest/kotlin/io/github/nakulov/strata/navigation/host/HostEvents.kt` — событие `onParentViewModel`
- Создать: `strata-navigation/src/desktopTest/kotlin/io/github/nakulov/strata/navigation/host/StepTestScreen.kt` — экран-шаг теста
- Создать: `strata-navigation/src/desktopTest/kotlin/io/github/nakulov/strata/navigation/host/ShellTestViewModel.kt` — ViewModel оболочки в тесте

PR 3 — шаг получает хранилище контейнера:
- Изменить: `strata-navigation/src/commonMain/kotlin/io/github/nakulov/strata/navigation/screen/ScreenBuilder.kt` — перегрузка `screen<R> { route, parent -> }`
- Изменить: `strata-navigation/src/commonMain/kotlin/io/github/nakulov/strata/navigation/screen/LambdaScreenFactory.kt` — контент с `parent`
- Изменить: `strata-navigation/src/desktopTest/kotlin/io/github/nakulov/strata/navigation/host/StrataNavHostSpec.kt`, `StrataNavHostSpecData.kt` — шаг и шаг-диалог мастера видят ViewModel оболочки
- Изменить: `strata-navigation/README.md:94` — шаг мастера

PR 4 — `requireViewModel`:
- Создать: `strata-screen/src/commonMain/kotlin/io/github/nakulov/strata/screen/viewmodel/RequireViewModel.kt` — достать созданную ViewModel; вход: `ViewModelStoreOwner.requireViewModel<VM>(): VM`
- Создать: `strata-screen/src/commonTest/kotlin/io/github/nakulov/strata/screen/viewmodel/RequireViewModelSpec.kt`, `RequireViewModelSpecData.kt` — есть / нет
- Создать: `strata-screen/src/commonTest/kotlin/io/github/nakulov/strata/screen/fixture/viewmodel/ContainerTestViewModel.kt` — тестовая ViewModel
- Изменить: `strata-screen/README.md:141` — контейнер с общей фичей

## Прогресс
- `[x]` — сразу после завершения; ➕ — новая задача (только с согласия пользователя); ⚠️ — проблема или блокер.
- Отклонение от объёма — обнови план. Всё — не молча: сообщай пользователю.
- План синхронен с фактической работой.
- ➕ PR 2 «шаг видит хранилище контейнера» задачи #69 разделён на PR 2 и PR 3 при плане: ≈ 14 файлов при лимите 10 — согласовано 2026-12-14.
- ➕ PR 2 — ≈ 12 файлов сверх лимита 10: UI-тест хоста перенесён в задачу 4 по ревью плана — решение пользователя 2026-12-14.

## Обзор решения
- Подход и архитектура: из груминга — реестр хранилищ контейнеров в хосте и `requireViewModel` «только достаёт» (задача #69, «Решение» 1–8).
- Решения:
  - `OnChild` считает адрес на своём шаге `Sequence` от текущего дерева — `findChild` читает вершину `target.entries`, `reduceSequence` передаёт обновлённое дерево; поэтому `Sequence(SelectTab(Profile), OnChild(Push(…)))` кладёт в `Profile`.
  - Запись-контейнер пишет хранилище в реестр прямо в композиции, а не эффектом: слот с шагом собирается в той же композиции позже и уже находит его.
  - Хранилище родителя ищется при обращении (`createParentOwner` отдаёт посредника): `NavEntry` создаётся в `remember` раньше, чем контейнер входит в композицию.
  - Очистка — `SideEffect { retainIn(state) }` по дереву, а не `onDispose` контента контейнера: оболочка при переходе рисуется в двух сценах, уход одной из композиции не значит уход контейнера.
  - `parent` попадает в `LambdaScreenFactory` через internal `LocalParentStoreOwner` — `ScreenFactory.Content(route)` публичный и без него; образец — `LocalContainerScope`.
  - `requireViewModel` — `ViewModelProvider` с фабрикой-отказом и ключом по умолчанию (`get(KClass)`), тот же ключ у `viewModel(modelClass = …)` в `StrataScreen.kt:82`.
- Как вписывается в систему: навигация не знает `StrataScreen` — `parent` типа `ViewModelStoreOwner`; `strata-screen` зависит от навигации, не наоборот.
- Обратная совместимость: нужна для `screen<R> { route -> }` — существующие регистрации не меняются; новая ветка `when` в `CommandReducer` — `NavigationCommand` sealed, внешних `when` по нему нет (`grep "is NavigationCommand"` — только `CommandReducer.kt`).
  - Риск: фабрика `screen` теперь читает `LocalParentStoreOwner` — нарисованная вне `StrataNavHost`, она падает с «Нет хранилища контейнера». Внутри хоста значение есть всегда; тесты и примеры вне хоста фабрики не рисуют (ревью плана).
- Запасной: нет. Упал UI-тест шага-диалога с «Хранилище контейнера не найдено» (шаг-диалог собран раньше сцены под ним) — ⚠️ стоп, вопрос пользователю.
- Отклонено (груминг #69):
  - шаги ведут стек сами — асинхронный исход общей фичи до шага не доходит, порядок шагов размазан;
  - «достать или создать» — два места создания, шаг без маршрута контейнера создаст ViewModel с другими аргументами;
  - хранилище родителя через `CompositionLocal` оболочки — не доходит до шага-диалога.

## Технические детали
- Структуры данных: `ContainerOwners.ownersById: MutableMap<String, ViewModelStoreOwner>` — обычная карта: пишется и читается в композиции одного потока, перекомпозицию не вызывает.
- Сообщения ошибок:
  - `OnChild` не контейнер: «OnChild: на вершине стека не контейнер — стек шагов адресует Router контейнера»
  - `parent` вне контейнера: «Запись не в контейнере: хранилище контейнера есть только у шага контейнера»
  - контейнера нет в реестре: «Хранилище контейнера не найдено: запись-контейнер ещё не в композиции — <id>»
  - `requireViewModel`: «ViewModel контейнера не создана: оболочка мастера — StrataScreen»
- Поток: Router контейнера → `OnChild(Push(Step))` → `CommandReducer.reduceAt` → `StackAddress.Tab(top.id, activeTab)` → `PushReducer.push`. Хост: контент записи-контейнера → `register(id, LocalViewModelStoreOwner.current)` → слот → шаг → `LocalParentStoreOwner.current` → `parent.viewModelStore` → реестр по id ближайшего контейнера.

## Состав работ
**Шаги реализации** (в этой кодовой базе):
- PR 1: команда стеку шагов контейнера
  - [x] Задача 1: `OnChild` — активный стек контейнера на вершине
  - [x] Задача 2: README — `OnChild` и мастер
  - [x] Приёмка
- PR 2: хост знает хранилище ближайшего контейнера записи
  - [x] Задача 3: реестр хранилищ контейнеров
  - [x] Задача 4: хост пишет и раздаёт хранилища контейнеров
  - [x] Приёмка
- PR 3: шаг получает хранилище контейнера
  - [x] Задача 5: `screen<R> { route, parent -> }`
  - [x] Задача 6: README — шаг мастера
  - [ ] Приёмка
- PR 4: ViewModel контейнера достаётся без создания
  - [ ] Задача 7: `requireViewModel`
  - [ ] Задача 8: README — контейнер с общей фичей
  - [ ] Приёмка

**После завершения** (внешнее, без чекбоксов):
- ручная проверка на примере «мастер» — подзадача «Примеры» эпика #6

## PR 1: команда стеку шагов контейнера
**Объём:** `NavigationCommand.kt`, `CommandReducer.kt` — обёртка; `CommandReducerSpec.kt`, `CommandReducerSpecData.kt` — тесты; `strata-navigation/README.md` — таблица команд; ≈ 5 файлов

### Задача 1: `OnChild` — активный стек контейнера на вершине
- Изменить: `strata-navigation/src/commonMain/kotlin/io/github/nakulov/strata/navigation/command/NavigationCommand.kt:8-9,49` — команда
- Изменить: `strata-navigation/src/commonMain/kotlin/io/github/nakulov/strata/navigation/command/CommandReducer.kt:11,43,59` — адрес
- Изменить: `strata-navigation/src/commonTest/kotlin/io/github/nakulov/strata/navigation/command/CommandReducerSpec.kt`, `CommandReducerSpecData.kt` — случаи

- [x] 1. Тест: `OnChild` — активный стек; `Sequence` после `SelectTab` — выбранная вкладка; не контейнер — ошибка.
  `CommandReducerSpecData.kt` — импорты общих данных `io.github.nakulov.strata.navigation.makeFeedEntry`, `io.github.nakulov.strata.navigation.makeProfileEntry`; в конец констант:
  ```kotlin
  const val ON_CHILD_NOT_CONTAINER_MESSAGE =
      "OnChild: на вершине стека не контейнер — стек шагов адресует Router контейнера"
  ```
  в конец файла:
  ```kotlin
  // Контейнер с лентой и профилем, активен профиль: дерево после SelectTab(Profile).
  fun makeProfileTreeState(): NavigationState {
      val tabs = StackEntry(
          id = TABS_ID,
          route = TestRoute.Tabs,
          container = EntryContainer(
              tabs = listOf(
                  TabStack(tab = TestRoute.Feed, entries = listOf(makeFeedEntry())),
                  TabStack(tab = TestRoute.Profile, entries = listOf(makeProfileEntry())),
              ),
              activeTab = TestRoute.Profile,
          ),
      )
      return NavigationState(root = listOf(tabs))
  }

  internal fun makeProfileApplied(): Reduction {
      return Reduction.Applied(state = makeProfileTreeState(), warnings = listOf(FIRST_WARNING))
  }

  internal fun makeCommandProfileTarget(): StackTarget {
      return StackTarget(
          state = makeProfileTreeState(),
          address = StackAddress.Tab(containerId = TABS_ID, tab = TestRoute.Profile),
      )
  }

  fun makeSelectProfileThenStepSequence(): NavigationCommand {
      return NavigationCommand.Sequence(
          commands = listOf(
              NavigationCommand.SelectTab(tab = TestRoute.Profile),
              NavigationCommand.OnChild(command = NavigationCommand.Push(route = TestRoute.Picker)),
          ),
      )
  }
  ```
  `CommandReducerSpec.kt` — после `shouldThrowWithMessageTest` для `ON_PARENT_AT_ROOT_MESSAGE` (строка 88):
  ```kotlin
  shouldReturnTest(
      expected = makeFirstApplied(),
      options = TestOptions(name = "OnChild — активный стек контейнера"),
  ) {
      every { popReducer.pop(makeCommandFeedTarget(), result = null) } returns makeFirstApplied()
      reducer.reduceAt(makeCommandRootTarget(), NavigationCommand.OnChild(command = NavigationCommand.Pop()))
  }
  shouldThrowWithMessageTest<IllegalStateException>(message = ON_CHILD_NOT_CONTAINER_MESSAGE) {
      reducer.reduceAt(makeCommandFeedTarget(), NavigationCommand.OnChild(command = NavigationCommand.Pop()))
  }
  shouldReturnTest(
      expected = makeSequenceApplied(),
      options = TestOptions(name = "Sequence: OnChild после SelectTab — в выбранную вкладку"),
  ) {
      val push = NavigationCommand.Push(route = TestRoute.Picker)
      every { tabReducer.selectTab(makeCommandRootTarget(), TestRoute.Profile) } returns makeProfileApplied()
      every { pushReducer.push(makeCommandProfileTarget(), push) } returns makeSecondApplied()
      reducer.reduceAt(makeCommandRootTarget(), makeSelectProfileThenStepSequence())
  }
  ```
  `makeCommandRootTarget()` — корень `[Home, Tabs]`, на вершине контейнер `TABS_ID` с активной `Feed`; `makeCommandFeedTarget()` — на вершине `Item`, не контейнер.
- [x] 2. Минимальный код.
  `NavigationCommand.kt` — KDoc интерфейса (строки 7-10):
  ```kotlin
  /**
   * Команда навигации — данные без логики: Router отдаёт её `Navigator.execute`, тест Router сравнивает команды через
   * `equals`. Применяется к стеку записи, от которой пришла; [OnParent] и [OnRoot] — к стеку выше и к корню,
   * [OnChild] — к активному стеку контейнера на вершине.
   */
  ```
  после `OnRoot` (строка 57):
  ```kotlin

      /**
       * [command] — активному стеку контейнера на вершине стека: Router мастера кладёт шаг `OnChild(Push(step))`.
       * Адрес — от дерева на этом шаге `Sequence`: после `SelectTab` — выбранная вкладка. Не контейнер — ошибка.
       */
      public data class OnChild(
          public val command: NavigationCommand,
      ) : NavigationCommand
  ```
  `CommandReducer.kt` — константа после `ON_PARENT_AT_ROOT` (строка 11):
  ```kotlin
  private const val ON_CHILD_NOT_CONTAINER =
      "OnChild: на вершине стека не контейнер — стек шагов адресует Router контейнера"
  ```
  ветка в `reduceAt` после `OnRoot` (строка 44):
  ```kotlin
              is NavigationCommand.OnChild -> reduceAt(findChild(target), command.command)
  ```
  функция после `findParent`:
  ```kotlin

      private fun findChild(target: StackTarget): StackTarget {
          val top = target.entries.last()
          val container = checkNotNull(top.container) { ON_CHILD_NOT_CONTAINER }
          return target.copy(address = StackAddress.Tab(containerId = top.id, tab = container.activeTab))
      }
  ```
- [x] 3. Запустить `./gradlew :strata-navigation:desktopTest --tests '*CommandReducerSpec*'` — `BUILD SUCCESSFUL`
- [x] 4. Запустить `./gradlew :strata-navigation:check` — `BUILD SUCCESSFUL`
- [x] 5. Коммит — тест и код вместе: «OnChild — команда активному стеку контейнера на вершине»

### Задача 2: README — `OnChild` и мастер
- Изменить: `strata-navigation/README.md:136-137` — строка таблицы и абзац

Тест: не применим — документация.
- [x] 1. Строка таблицы после `OnParent`/`OnRoot` (строка 136):
  ```markdown
  | `OnChild(command)`                        | команда активному стеку контейнера на вершине                    |
  ```
- [x] 2. Абзац после таблицы, перед «`execute` возвращает…» (строка 139):
  ```markdown
  Мастер — контейнер с одним стеком шагов: Router контейнера кладёт шаг `OnChild(Push(step))` и завершает мастер
  `Pop(result = …)` — контейнер на вершине своего стека, `OnParent` не нужен. Выбор вкладки и шаг в ней —
  `Sequence(SelectTab(tab), OnChild(Push(route)))`. На вершине не контейнер — ошибка, как у `SelectTab`.
  ```
- [x] 3. Коммит: «README: OnChild и шаги мастера»

### Приёмка
- [x] Запустить `./gradlew :strata-navigation:check` — `BUILD SUCCESSFUL`
- [x] Что даёт этот PR — проверено: `OnChild` адресует активный стек контейнера на вершине
- [x] Крайние случаи обработаны: не контейнер — ошибка; в `Sequence` — адрес от дерева шага
- [x] Документация: `strata-navigation/README.md` — таблица команд

## PR 2: хост знает хранилище ближайшего контейнера записи
**Объём:** `ContainerOwners.kt` + спека и данные — реестр; `LocalParentStoreOwner.kt` — хранилище в композиции; `HostEntryFactory.kt`, `RememberTreeNavEntries.kt`, `StrataNavHost.kt` — запись и чтение; `StrataNavHostSpec.kt`, `StrataNavHostSpecData.kt`, `HostEvents.kt`, `StepTestScreen.kt`, `ShellTestViewModel.kt` — UI-тест; ≈ 12 файлов — сверх лимита 10 по решению пользователя

### Задача 3: реестр хранилищ контейнеров
- Создать: `strata-navigation/src/commonMain/kotlin/io/github/nakulov/strata/navigation/host/ContainerOwners.kt` — реестр
- Создать: `strata-navigation/src/commonTest/kotlin/io/github/nakulov/strata/navigation/host/ContainerOwnersSpec.kt`, `ContainerOwnersSpecData.kt` — случаи

- [x] 1. Тест.
  `ContainerOwnersSpecData.kt`:
  ```kotlin
  package io.github.nakulov.strata.navigation.host

  const val NOT_IN_CONTAINER_MESSAGE = "Запись не в контейнере: хранилище контейнера есть только у шага контейнера"
  const val CONTAINER_NOT_COMPOSED_MESSAGE =
      "Хранилище контейнера не найдено: запись-контейнер ещё не в композиции — tabs"
  ```
  Дерево с контейнером — общие `TABS_ID` и `makeTreeState()` (`strata-navigation/src/commonTest/kotlin/io/github/nakulov/strata/navigation/NavigationSpecData.kt:10,43`).
  `ContainerOwnersSpec.kt`:
  ```kotlin
  package io.github.nakulov.strata.navigation.host

  import androidx.lifecycle.ViewModelStore
  import androidx.lifecycle.ViewModelStoreOwner
  import io.github.nakulov.kotestkit.TestOptions
  import io.github.nakulov.kotestkit.shouldReturnTest
  import io.github.nakulov.kotestkit.shouldThrowWithMessageTest
  import io.github.nakulov.strata.navigation.TABS_ID
  import io.github.nakulov.strata.navigation.makeHomeOnlyState
  import io.github.nakulov.strata.navigation.makeTreeState
  import io.kotest.core.spec.IsolationMode
  import io.kotest.core.spec.style.BehaviorSpec
  import io.mockk.every
  import io.mockk.mockk

  class ContainerOwnersSpec : BehaviorSpec({
      isolationMode = IsolationMode.InstancePerRoot

      val store = ViewModelStore()
      val owner = mockk<ViewModelStoreOwner> {
          every { viewModelStore } returns store
      }
      val owners = ContainerOwners()

      given(name = "контейнер в композиции") {
          owners.register(TABS_ID, owner)
          shouldReturnTest(expected = store) {
              owners.createParentOwner(TABS_ID)
                  .viewModelStore
          }
      }
      given(name = "контейнер остался в дереве") {
          owners.register(TABS_ID, owner)
          owners.retainIn(makeTreeState())
          shouldReturnTest(expected = store) {
              owners.createParentOwner(TABS_ID)
                  .viewModelStore
          }
      }
      given(name = "контейнер ушёл из дерева") {
          owners.register(TABS_ID, owner)
          owners.retainIn(makeHomeOnlyState())
          shouldThrowWithMessageTest<IllegalStateException>(message = CONTAINER_NOT_COMPOSED_MESSAGE) {
              owners.createParentOwner(TABS_ID)
                  .viewModelStore
          }
      }
      shouldThrowWithMessageTest<IllegalStateException>(
          message = CONTAINER_NOT_COMPOSED_MESSAGE,
          options = TestOptions(name = "контейнер ещё не в композиции"),
      ) {
          owners.createParentOwner(TABS_ID)
              .viewModelStore
      }
      shouldThrowWithMessageTest<IllegalStateException>(message = NOT_IN_CONTAINER_MESSAGE) {
          owners.createParentOwner(containerId = null)
              .viewModelStore
      }
  })
  ```
- [x] 2. Минимальный код: `ContainerOwners.kt`
  ```kotlin
  package io.github.nakulov.strata.navigation.host

  import androidx.lifecycle.ViewModelStore
  import androidx.lifecycle.ViewModelStoreOwner
  import io.github.nakulov.strata.navigation.tree.NavigationState

  private const val NOT_IN_CONTAINER = "Запись не в контейнере: хранилище контейнера есть только у шага контейнера"
  private const val CONTAINER_NOT_COMPOSED = "Хранилище контейнера не найдено: запись-контейнер ещё не в композиции — "

  // Хранилище ViewModel записи-контейнера даёт декоратор Nav3 только в её композиции, а шаг-диалог рисуется без
  // оболочки контейнера: хранилище идёт к шагу через хост по id контейнера. Карта не snapshot: пишется и читается в
  // композиции, перекомпозицию не вызывает.
  internal class ContainerOwners {

      private val ownersById = mutableMapOf<String, ViewModelStoreOwner>()

      fun register(containerId: String, owner: ViewModelStoreOwner) {
          ownersById[containerId] = owner
      }

      fun retainIn(state: NavigationState) {
          val containerIds = state.getAllEntries()
              .filter { entry -> entry.container != null }
              .map { entry -> entry.id }
          ownersById.keys.retainAll(containerIds.toSet())
      }

      // Посредник ищет хранилище при обращении: запись создаётся раньше, чем её контейнер входит в композицию.
      fun createParentOwner(containerId: String?): ViewModelStoreOwner {
          return object : ViewModelStoreOwner {
              override val viewModelStore: ViewModelStore
                  get() = requireOwner(containerId).viewModelStore
          }
      }

      private fun requireOwner(containerId: String?): ViewModelStoreOwner {
          val id = checkNotNull(containerId) { NOT_IN_CONTAINER }
          return checkNotNull(ownersById[id]) { CONTAINER_NOT_COMPOSED + id }
      }
  }
  ```
- [x] 3. Запустить `./gradlew :strata-navigation:desktopTest --tests '*ContainerOwnersSpec*'` — `BUILD SUCCESSFUL`
- [x] 4. Запустить `./gradlew :strata-navigation:check` — `BUILD SUCCESSFUL`
- [x] 5. Коммит — тест и код вместе: «Реестр хранилищ ViewModel контейнеров»

### Задача 4: хост пишет и раздаёт хранилища контейнеров
- Создать: `strata-navigation/src/commonMain/kotlin/io/github/nakulov/strata/navigation/screen/LocalParentStoreOwner.kt`
- Изменить: `strata-navigation/src/commonMain/kotlin/io/github/nakulov/strata/navigation/host/HostEntryFactory.kt` — целиком
- Изменить: `strata-navigation/src/commonMain/kotlin/io/github/nakulov/strata/navigation/host/RememberTreeNavEntries.kt:22,26`
- Изменить: `strata-navigation/src/commonMain/kotlin/io/github/nakulov/strata/navigation/host/StrataNavHost.kt:37`
- Изменить: `strata-navigation/src/desktopTest/kotlin/io/github/nakulov/strata/navigation/host/HostEvents.kt:17` — событие
- Создать: `strata-navigation/src/desktopTest/kotlin/io/github/nakulov/strata/navigation/host/ShellTestViewModel.kt`
- Создать: `strata-navigation/src/desktopTest/kotlin/io/github/nakulov/strata/navigation/host/StepTestScreen.kt`
- Изменить: `strata-navigation/src/desktopTest/kotlin/io/github/nakulov/strata/navigation/host/StrataNavHostSpec.kt`, `StrataNavHostSpecData.kt` — ближайший контейнер во вложенных контейнерах

- [x] 1. Тест: запись получает хранилище ближайшего контейнера — во внешнем контейнере внешнего, во вложенном внутреннего.
  `HostEvents.kt` — после `onViewModelCleared`:
  ```kotlin

      fun onParentViewModel(label: String, parentLabel: String)
  ```
  `ShellTestViewModel.kt`:
  ```kotlin
  package io.github.nakulov.strata.navigation.host

  import androidx.lifecycle.ViewModel

  // ViewModel оболочки контейнера: label показывает экрану, чью ViewModel он получил.
  class ShellTestViewModel(
      val label: String,
  ) : ViewModel()
  ```
  `StepTestScreen.kt`:
  ```kotlin
  package io.github.nakulov.strata.navigation.host

  import androidx.compose.foundation.clickable
  import androidx.compose.foundation.text.BasicText
  import androidx.compose.runtime.Composable
  import androidx.compose.runtime.LaunchedEffect
  import androidx.compose.runtime.remember
  import androidx.compose.ui.Modifier
  import androidx.lifecycle.ViewModelProvider
  import androidx.lifecycle.ViewModelStoreOwner
  import androidx.lifecycle.viewmodel.viewModelFactory
  import io.github.nakulov.strata.navigation.command.NavigationCommand

  // Исключение KT-TEST-6: экран-шаг теста хоста. Берёт ViewModel оболочки из parent фабрикой без инициализаторов —
  // в чужом хранилище ViewModel нет, и фабрика уронит тест — и отмечает её подпись; по клику выполняет команду.
  @Composable
  fun StepTestScreen(
      label: String,
      parent: ViewModelStoreOwner,
      command: NavigationCommand,
      events: HostEvents,
  ) {
      val navigator = LocalNavigator.current
      val shellViewModel = remember(parent) {
          ViewModelProvider.create(parent.viewModelStore, viewModelFactory { })
              .get(ShellTestViewModel::class)
      }
      LaunchedEffect(Unit) {
          events.onParentViewModel(label, shellViewModel.label)
      }
      BasicText(
          text = label,
          modifier = Modifier.clickable { events.onExecuted(navigator.execute(command)) },
      )
  }
  ```
  `StrataNavHostSpecData.kt` — импорты `androidx.lifecycle.viewmodel.compose.viewModel`, `io.github.nakulov.strata.navigation.screen.LocalParentStoreOwner`; константы:
  ```kotlin
  const val HOST_OUTER_SHELL_LABEL = "Внешний"
  const val HOST_INNER_SHELL_LABEL = "Внутренний"
  ```
  функции после `makeHostShellScreens`:
  ```kotlin
  // Лента во внешнем контейнере открывает вложенный, элемент — во вложенном; хранилище контейнера — из хоста.
  fun makeHostParentScreens(events: HostEvents): Screens {
      return Screens(
          setOf(
              makeOuterParentContainer(),
              makeInnerParentContainer(),
              screen<TestRoute.Feed> { _ ->
                  StepTestScreen(
                      label = HOST_FEED_LABEL,
                      parent = LocalParentStoreOwner.current,
                      command = NavigationCommand.Push(route = TestRoute.Flow(itemId = HOST_ITEM_KEY)),
                      events = events,
                  )
              },
              screen<TestRoute.Item> { _ ->
                  StepTestScreen(
                      label = HOST_ITEM_LABEL,
                      parent = LocalParentStoreOwner.current,
                      command = NavigationCommand.Pop(),
                      events = events,
                  )
              },
          ),
      )
  }

  // Оболочка создаёт ViewModel в хранилище записи-контейнера раньше слота, как StrataScreen контейнера.
  private fun makeOuterParentContainer(): ScreenFactory<TestRoute.Tabs> {
      return container<TestRoute.Tabs>(tabsFunction = { _ -> listOf(TestRoute.Feed) }) { _, scope ->
          viewModel { ShellTestViewModel(label = HOST_OUTER_SHELL_LABEL) }
          scope.Content()
      }
  }

  private fun makeInnerParentContainer(): ScreenFactory<TestRoute.Flow> {
      return container<TestRoute.Flow>(
          tabsFunction = { route ->
              listOf(TestRoute.Item(id = route.itemId))
          },
      ) { _, scope ->
          viewModel { ShellTestViewModel(label = HOST_INNER_SHELL_LABEL) }
          scope.Content()
      }
  }
  ```
  `StrataNavHostSpec.kt` — после `given(name = "диалог из вкладки — поверх, без оболочки")`:
  ```kotlin
  given(name = "запись получает хранилище ближайшего контейнера") {
      val parentHolder = createDetachedNavigationHolder(
          makeHostParentScreens(events),
          TestRoute.Tabs,
          logger,
      )
      excludeRecords {
          events.equals(any())
          events.onExecuted(any())
      }
      `when` {
          runComposeUiTest {
              setContent { StrataNavHost(parentHolder) }
              onNodeWithText(HOST_FEED_LABEL).performClick()
              waitForIdle()
              onNodeWithText(HOST_ITEM_LABEL).assertExists()
          }
          then {
              verifySequence {
                  events.onParentViewModel(label = HOST_FEED_LABEL, parentLabel = HOST_OUTER_SHELL_LABEL)
                  events.onParentViewModel(label = HOST_ITEM_LABEL, parentLabel = HOST_INNER_SHELL_LABEL)
              }
          }
      }
  }
  ```
- [x] 2. Минимальный код — `LocalParentStoreOwner.kt`:
  ```kotlin
  package io.github.nakulov.strata.navigation.screen

  import androidx.compose.runtime.ProvidableCompositionLocal
  import androidx.compose.runtime.staticCompositionLocalOf
  import androidx.lifecycle.ViewModelStoreOwner

  private const val NO_PARENT_OWNER = "Нет хранилища контейнера: его даёт StrataNavHost — экран вызван вне хоста"

  // Хранилище ближайшего контейнера записи даёт хост; посредник у записи один на всю её жизнь — поэтому static.
  internal val LocalParentStoreOwner: ProvidableCompositionLocal<ViewModelStoreOwner> = staticCompositionLocalOf {
      error(NO_PARENT_OWNER)
  }
  ```
- [x] 3. Минимальный код — `HostEntryFactory.kt` целиком:
  ```kotlin
  package io.github.nakulov.strata.navigation.host

  import androidx.compose.runtime.Composable
  import androidx.compose.runtime.CompositionLocalProvider
  import androidx.lifecycle.ViewModelStoreOwner
  import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner
  import androidx.navigation3.runtime.NavEntry
  import io.github.nakulov.strata.navigation.Route
  import io.github.nakulov.strata.navigation.holder.NavigationHolder
  import io.github.nakulov.strata.navigation.screen.LocalParentStoreOwner
  import io.github.nakulov.strata.navigation.tree.NavigationState
  import io.github.nakulov.strata.navigation.tree.StackEntry

  private const val NO_ENTRY_OWNER = "Нет хранилища записи-контейнера: запись не обёрнута декоратором ViewModel Nav3"

  // Ключ Nav3 — маршрут, contentKey — id записи: равные маршруты — разные записи со своими ViewModel и
  // rememberSaveable. Результат в ключ не входит — его появление не выглядит для Nav3 новой записью.
  // Запись-контейнер пишет своё хранилище в реестр прямо в композиции, а не эффектом: слот с шагом собирается в той
  // же композиции позже и уже находит его.
  internal class HostEntryFactory(
      private val holder: NavigationHolder,
      private val containerOwners: ContainerOwners,
  ) {

      fun createNavEntry(entry: StackEntry, state: NavigationState): NavEntry<Route> {
          val screens = holder.screens
          val factory = screens.requireFactory(entry.route)
          val presentation = factory.presentation
          val navigator = holder.createNavigator(entry.id)
          val receiver = holder.createResultReceiver(entry.id)
          val parentOwner = containerOwners.createParentOwner(findNearestContainerId(state, entry.id))
          val isContainer = entry.container != null
          return NavEntry(
              key = entry.route,
              contentKey = entry.id,
              metadata = presentation.metadata,
          ) { route ->
              if (isContainer) {
                  containerOwners.register(entry.id, requireEntryOwner())
              }
              CompositionLocalProvider(
                  LocalNavigator provides navigator,
                  LocalResultReceiver provides receiver,
                  LocalParentStoreOwner provides parentOwner,
              ) {
                  factory.RouteContent(route)
              }
          }
      }

      private fun findNearestContainerId(state: NavigationState, entryId: String): String? {
          return state.getContainerPath(entryId)
              .lastOrNull()
              ?.id
      }

      @Composable
      private fun requireEntryOwner(): ViewModelStoreOwner {
          return checkNotNull(LocalViewModelStoreOwner.current) { NO_ENTRY_OWNER }
      }
  }
  ```
- [x] 4. Минимальный код — `RememberTreeNavEntries.kt`, оба вызова (строки 22 и 26):
  ```kotlin
              .map { entry -> entryFactory.createNavEntry(entry, state) }
  ```
- [x] 5. Минимальный код — `StrataNavHost.kt`: импорт `androidx.compose.runtime.SideEffect`; строки 37-38:
  ```kotlin
      val containerOwners = remember(holder) { ContainerOwners() }
      val entryFactory = remember(holder) { HostEntryFactory(holder, containerOwners) }
      val treeEntries = rememberTreeNavEntries(state, entryFactory)
      // Не onDispose контента контейнера: оболочка при переходе рисуется в двух сценах, уход одной — не уход контейнера.
      SideEffect { containerOwners.retainIn(state) }
  ```
- [x] 6. Запустить `./gradlew :strata-navigation:desktopTest --tests '*StrataNavHostSpec*'` — `BUILD SUCCESSFUL`
- [x] 7. Запустить `./gradlew :strata-navigation:check` — `BUILD SUCCESSFUL`
- [x] 8. Коммит — тест и код вместе: «Хост раздаёт записям хранилище ближайшего контейнера»

### Приёмка
- [x] Запустить `./gradlew :strata-navigation:check` — `BUILD SUCCESSFUL`
- [x] Что даёт этот PR — проверено: реестр пишется контейнерами, чистится по дереву; запись получает хранилище ближайшего контейнера (UI-тест на вложенных контейнерах)
- [x] Крайние случаи обработаны: запись вне контейнера, контейнер не в композиции, контейнер ушёл из дерева

## PR 3: шаг получает хранилище контейнера
**Объём:** `ScreenBuilder.kt`, `LambdaScreenFactory.kt` — перегрузка; `StrataNavHostSpec.kt`, `StrataNavHostSpecData.kt` — UI-тест мастера; `strata-navigation/README.md` — шаг мастера; ≈ 5 файлов

### Задача 5: `screen<R> { route, parent -> }`
- Изменить: `strata-navigation/src/commonMain/kotlin/io/github/nakulov/strata/navigation/screen/ScreenBuilder.kt` — целиком
- Изменить: `strata-navigation/src/commonMain/kotlin/io/github/nakulov/strata/navigation/screen/LambdaScreenFactory.kt` — целиком
- Изменить: `strata-navigation/src/desktopTest/kotlin/io/github/nakulov/strata/navigation/host/StrataNavHostSpec.kt`, `StrataNavHostSpecData.kt` — сценарий мастера

- [x] 1. Тест. `StepTestScreen`, `ShellTestViewModel`, `makeInnerParentContainer()` и `HostEvents.onParentViewModel` — из задачи 4.
  `StrataNavHostSpecData.kt` — функция после `makeHostParentScreens`:
  ```kotlin
  // Мастер: элемент — полноэкранный шаг, открывает выбор — шаг-диалог в том же стеке; оба берут ViewModel оболочки.
  fun makeHostWizardScreens(events: HostEvents): Screens {
      return Screens(
          setOf(
              makeInnerParentContainer(),
              screen<TestRoute.Item> { _, parent ->
                  StepTestScreen(
                      label = HOST_ITEM_LABEL,
                      parent = parent,
                      command = makeOpenPickerCommand(),
                      events = events,
                  )
              },
              screen<TestRoute.Picker>(presentation = DialogPresentation()) { _, parent ->
                  StepTestScreen(
                      label = HOST_PICKER_LABEL,
                      parent = parent,
                      command = NavigationCommand.Pop(),
                      events = events,
                  )
              },
          ),
      )
  }
  ```
  `StrataNavHostSpec.kt` — после `given(name = "запись получает хранилище ближайшего контейнера")`:
  ```kotlin
  given(name = "шаг и шаг-диалог мастера получают ViewModel оболочки контейнера") {
      val wizardHolder = createDetachedNavigationHolder(
          makeHostWizardScreens(events),
          TestRoute.Flow(itemId = HOST_ITEM_KEY),
          logger,
      )
      excludeRecords {
          events.equals(any())
          events.onExecuted(any())
      }
      `when` {
          runComposeUiTest {
              setContent { StrataNavHost(wizardHolder) }
              onNodeWithText(HOST_ITEM_LABEL).performClick()
              waitForIdle()
              onNodeWithText(HOST_PICKER_LABEL).assertExists()
          }
          then {
              verifySequence {
                  events.onParentViewModel(label = HOST_ITEM_LABEL, parentLabel = HOST_INNER_SHELL_LABEL)
                  events.onParentViewModel(label = HOST_PICKER_LABEL, parentLabel = HOST_INNER_SHELL_LABEL)
              }
          }
      }
  }
  ```
- [x] 2. Минимальный код.
  `ScreenBuilder.kt` — целиком:
  ```kotlin
  package io.github.nakulov.strata.navigation.screen

  import androidx.compose.runtime.Composable
  import androidx.lifecycle.ViewModelStoreOwner
  import io.github.nakulov.strata.navigation.Route
  import kotlinx.serialization.serializer

  /**
   * Фабрика экрана без зависимостей: `screen<Item> { route -> ItemScreen(route.id) }`. [presentation] — вид показа,
   * [result] — тип результата экрана для `Pop(result = …)`.
   */
  public inline fun <reified R : Route> screen(
      presentation: Presentation = FullScreenPresentation,
      result: ResultType<*>? = null,
      noinline contentConsumer: @Composable (R) -> Unit,
  ): ScreenFactory<R> {
      return screen<R>(presentation, result) { route, _ -> contentConsumer(route) }
  }

  /**
   * Фабрика шага контейнера: `screen<EditStep> { route, parent -> EditStepScreen(route, parent) }`. [parent] —
   * хранилище ViewModel ближайшего контейнера записи, и у шага-диалога тоже: шаг мастера берёт из него ViewModel
   * оболочки. Запись не в контейнере — ошибка при обращении к [parent].
   */
  public inline fun <reified R : Route> screen(
      presentation: Presentation = FullScreenPresentation,
      result: ResultType<*>? = null,
      noinline contentConsumer: @Composable (R, ViewModelStoreOwner) -> Unit,
  ): ScreenFactory<R> {
      return LambdaScreenFactory(
          routeClass = R::class,
          routeSerializer = serializer<R>(),
          presentation = presentation,
          resultType = result,
          contentConsumer = contentConsumer,
      )
  }
  ```
  `LambdaScreenFactory.kt` — целиком:
  ```kotlin
  package io.github.nakulov.strata.navigation.screen

  import androidx.compose.runtime.Composable
  import androidx.lifecycle.ViewModelStoreOwner
  import io.github.nakulov.strata.navigation.Route
  import kotlinx.serialization.KSerializer
  import kotlin.reflect.KClass

  // @PublishedApi — её создаёт inline-сборщик screen<R> { … } в коде приложения. Хранилище контейнера — из хоста:
  // публичный Content(route) его не принимает.
  @PublishedApi
  internal class LambdaScreenFactory<R : Route>(
      routeClass: KClass<R>,
      routeSerializer: KSerializer<R>,
      presentation: Presentation,
      resultType: ResultType<*>?,
      private val contentConsumer: @Composable (R, ViewModelStoreOwner) -> Unit,
  ) : ScreenFactory<R>(
      routeClass = routeClass,
      routeSerializer = routeSerializer,
      presentation = presentation,
      resultType = resultType,
  ) {

      @Composable
      override fun Content(route: R) {
          contentConsumer(route, LocalParentStoreOwner.current)
      }
  }
  ```
  Компиляция `screen<R> { _ -> }` и `screen<R> { _, parent -> }` рядом (`StrataNavHostSpecData.kt`) — проверка открытого вопроса. `Overload resolution ambiguity` — ⚠️ стоп, вопрос пользователю об отдельном имени.
- [x] 3. Запустить `./gradlew :strata-navigation:desktopTest --tests '*StrataNavHostSpec*'` — `BUILD SUCCESSFUL`; падение «Хранилище контейнера не найдено» у шага-диалога — ⚠️ стоп (см. «Запасной»)
- [x] 4. Запустить `./gradlew :strata-navigation:check` — `BUILD SUCCESSFUL`
- [x] 5. Коммит — тест и код вместе: «Шаг контейнера получает хранилище контейнера: screen { route, parent -> }»

### Задача 6: README — шаг мастера
- Изменить: `strata-navigation/README.md:94` — абзац после «Состояние оболочки — из дерева или ViewModel контейнера.»

Тест: не применим — документация.
- [x] 1. Абзац:
  ````markdown

  Шаг мастера получает хранилище ViewModel ближайшего контейнера вторым параметром — `parent`, и шаг-диалог тоже:

  ```kotlin
  screen<AppRoute.EditStep> { route, parent -> EditStepScreen(route, parent) }
  ```

  Общую ViewModel мастера создаёт оболочка контейнера в хранилище записи-контейнера; шаг её только достаёт —
  `requireViewModel` из `strata-screen`. Экран не в контейнере — ошибка при обращении к `parent`.
  ````
- [x] 2. Коммит: «README: шаг мастера получает хранилище контейнера»

### Приёмка
- [ ] Запустить `./gradlew :strata-navigation:check` — `BUILD SUCCESSFUL`
- [ ] Что даёт этот PR — проверено: шаг и шаг-диалог получают ViewModel оболочки (UI-тест)
- [ ] Крайние случаи обработаны: шаг-диалог без оболочки; `screen<R> { route -> }` не изменился (все прежние UI-тесты зелёные)
- [ ] Документация: `strata-navigation/README.md` — шаг мастера

## PR 4: ViewModel контейнера достаётся без создания
**Объём:** `RequireViewModel.kt` — новый; `RequireViewModelSpec.kt`, `RequireViewModelSpecData.kt`, `ContainerTestViewModel.kt` — тест; `strata-screen/README.md` — контейнер с общей фичей; ≈ 5 файлов

### Задача 7: `requireViewModel`
- Создать: `strata-screen/src/commonMain/kotlin/io/github/nakulov/strata/screen/viewmodel/RequireViewModel.kt`
- Создать: `strata-screen/src/commonTest/kotlin/io/github/nakulov/strata/screen/viewmodel/RequireViewModelSpec.kt`, `RequireViewModelSpecData.kt`
- Создать: `strata-screen/src/commonTest/kotlin/io/github/nakulov/strata/screen/fixture/viewmodel/ContainerTestViewModel.kt`

- [ ] 1. Тест.
  `ContainerTestViewModel.kt`:
  ```kotlin
  package io.github.nakulov.strata.screen.fixture.viewmodel

  import androidx.lifecycle.ViewModel

  class ContainerTestViewModel : ViewModel()
  ```
  `RequireViewModelSpecData.kt`:
  ```kotlin
  package io.github.nakulov.strata.screen.viewmodel

  const val NOT_CREATED_MESSAGE = "ViewModel контейнера не создана: оболочка мастера — StrataScreen"
  ```
  `RequireViewModelSpec.kt`:
  ```kotlin
  package io.github.nakulov.strata.screen.viewmodel

  import androidx.lifecycle.ViewModelProvider
  import androidx.lifecycle.ViewModelStore
  import androidx.lifecycle.ViewModelStoreOwner
  import androidx.lifecycle.viewmodel.initializer
  import androidx.lifecycle.viewmodel.viewModelFactory
  import io.github.nakulov.kotestkit.shouldReturnTest
  import io.github.nakulov.kotestkit.shouldThrowWithMessageTest
  import io.github.nakulov.strata.screen.fixture.viewmodel.ContainerTestViewModel
  import io.kotest.core.spec.IsolationMode
  import io.kotest.core.spec.style.BehaviorSpec
  import io.mockk.every
  import io.mockk.mockk

  class RequireViewModelSpec : BehaviorSpec({
      isolationMode = IsolationMode.InstancePerRoot

      val store = ViewModelStore()
      val owner = mockk<ViewModelStoreOwner> {
          every { viewModelStore } returns store
      }

      given(name = "ViewModel создала оболочка — ключом по умолчанию, как StrataScreen") {
          val created = ContainerTestViewModel()
          ViewModelProvider.create(store, viewModelFactory { initializer { created } })
              .get(ContainerTestViewModel::class)
          shouldReturnTest(expected = created) {
              owner.requireViewModel<ContainerTestViewModel>()
          }
      }
      shouldThrowWithMessageTest<IllegalStateException>(message = NOT_CREATED_MESSAGE) {
          owner.requireViewModel<ContainerTestViewModel>()
      }
  })
  ```
- [ ] 2. Минимальный код: `RequireViewModel.kt`
  ```kotlin
  package io.github.nakulov.strata.screen.viewmodel

  import androidx.lifecycle.ViewModel
  import androidx.lifecycle.ViewModelProvider
  import androidx.lifecycle.ViewModelStoreOwner
  import androidx.lifecycle.viewmodel.CreationExtras
  import kotlin.reflect.KClass

  private const val NOT_CREATED = "ViewModel контейнера не создана: оболочка мастера — StrataScreen"

  /**
   * ViewModel [VM], которую уже создал владелец хранилища: шаг мастера берёт ViewModel контейнера —
   * `parent.requireViewModel<EditViewModel>()`. Ключ — тот же, что у `StrataScreen`. Не создана — ошибка: создаёт её
   * только оболочка контейнера, у неё маршрут контейнера.
   */
  public inline fun <reified VM : ViewModel> ViewModelStoreOwner.requireViewModel(): VM {
      return requireViewModel(VM::class)
  }

  // @PublishedApi — её вызывает inline requireViewModel<VM>() в коде приложения. Фабрика-отказ: ViewModel в хранилище
  // есть — провайдер вернёт её, не спрашивая фабрику; нет — фабрика бросает вместо создания.
  @PublishedApi
  internal fun <VM : ViewModel> ViewModelStoreOwner.requireViewModel(viewModelClass: KClass<VM>): VM {
      val refusingFactory = object : ViewModelProvider.Factory {
          override fun <T : ViewModel> create(modelClass: KClass<T>, extras: CreationExtras): T {
              error(NOT_CREATED)
          }
      }
      return ViewModelProvider.create(viewModelStore, refusingFactory)
          .get(viewModelClass)
  }
  ```
- [ ] 3. Запустить `./gradlew :strata-screen:desktopTest --tests '*RequireViewModelSpec*'` — `BUILD SUCCESSFUL`
- [ ] 4. Запустить `./gradlew :strata-screen:check` — `BUILD SUCCESSFUL`
- [ ] 5. Коммит — тест и код вместе: «requireViewModel — ViewModel контейнера без создания»

### Задача 8: README — контейнер с общей фичей
- Изменить: `strata-screen/README.md:141` — раздел после «Экран — в `remember`…»

Тест: не применим — документация.
- [ ] 1. Раздел:
  ````markdown

  ### Контейнер с общей фичей

  Мастер — контейнер с общей фичей шагов. Оболочка контейнера — `StrataScreen`, даже без видимого UI: она создаёт
  ViewModel с общей фичей в хранилище записи-контейнера, её Router ведёт шаги — `OnChild(Push(step))`, завершает —
  `Pop(result = …)`. Шаг достаёт эту ViewModel из `parent` и передаёт своей ViewModel `FeatureHandle` общей фичи:

  ```kotlin
  screen<AppRoute.EditStep> { route, parent ->
      val edit = remember(parent) { parent.requireViewModel<EditViewModel>() }
      val stepScreen = remember { EditStepScreen(route, edit.handle) }
      stepScreen.Content()
  }
  ```

  `requireViewModel` только достаёт: создаёт ViewModel один владелец — оболочка, у неё маршрут контейнера. Не
  создана — `IllegalStateException` при первом открытии шага.
  ````
- [ ] 2. Коммит: «README: контейнер с общей фичей и requireViewModel»

### Приёмка
- [ ] Запустить `./gradlew :strata-navigation:check :strata-screen:check` — `BUILD SUCCESSFUL`
- [ ] Что даёт этот PR — проверено: созданная ViewModel — та же, не созданная — ошибка с сообщением
- [ ] Крайние случаи обработаны: ViewModel нет — фабрика не создаёт, а бросает
- [ ] Последний блок: критерии цели из «Обзора» — по пунктам
- [ ] Документация: `strata-screen/README.md` — контейнер с общей фичей

## Открыто
- Различает ли компилятор перегрузки `screen<R> { route -> }` и `screen<R> { route, parent -> }` по числу параметров лямбды — ассистент компиляцией в задаче 5; не различает — пользователь решает об отдельном имени — до коммита задачи 5.

## После завершения
- Ручная проверка: в подзадаче «Примеры» эпика #6 — мастер из трёх шагов: шаг 2 видит данные шага 1 через общую фичу, шаг-диалог видит их же, завершение возвращает результат экрану под мастером.
