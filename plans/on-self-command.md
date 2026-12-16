# Список управляет открытой над ним деталью

**Цель:** список, видимый рядом с деталью, меняет её командой `OnSelf`, подсвечивает открытый элемент, а оболочка контейнера знает, какие экраны видны.
**Архитектура:** `OnSelf` снимает записи над источником (`StackTrimmer`) и отдаёт вложенную команду прежним решателям; запрет `OnSelf` без источника держит тип `NavigationCommand.StackCommand`. Хост сообщает факты из дерева: `ContainerScope.shownRoutes` — по записям сцены, `LocalRoutesAbove` и `StackKey` — по стеку записи. Ширину окна и панели навигация не знает.
**Стек:** Kotlin Multiplatform, Compose Multiplatform 1.13.0, Navigation 3 1.2.0, Kotest + KotestKit, mockk.

---

## Ограничения
- `strata-navigation` не зависит от Material3 и adaptive — решение груминга #9; две панели в тестах рисует `PairSceneStrategy`.
- Правило вершины для остальных команд не меняется — `CommandReducer.kt:31`.
- Не трогать: `sample/*` — список и деталь в #109; `strata-navigation-material3/*` — sheet; экран поверх детали (`OnTop`) — #116.
<!-- Упёрся в ограничение — остановись, новый круг обсуждения с пользователем. -->

## Обзор
- Что реализуется: команда `OnSelf(command)`, тип `StackCommand`, `ContainerScope.shownRoutes`, `LocalRoutesAbove`, `StackKey`.
- Какую проблему решает, что даёт: тап по списку рядом с деталью сейчас отклоняется (источник не на вершине), нижнюю панель нельзя спрятать только на узком окне, подсветке нужен второй источник правды.
- Как встраивается: новая ветка в `CommandReducer.reduceFrom`, поле в `ContainerScope`, метаданные и CompositionLocal в `HostEntryFactory`.
- Критерии цели:
  1. `./gradlew check` — `BUILD SUCCESSFUL`.
  2. `OnSelf` снимает всё над источником; на вершине работает как вложенная команда; `Add` пересоздаёт деталь, `PopTo` и `MoveToTop` оставляют равную запись с тем же id; `Sequence` и `OnRoot` внутри — без исключений из правила.
  3. `OnSelf` отклонён, если источника нет в дереве или над вкладками открыт экран корня; в фоновой вкладке без экрана сверху — выполняется; вложенная команда отклонена — дерево не меняется.
  4. `OnSelf` внутри другой команды и в `NavigationHolder.execute` не компилируется.
  5. `shownRoutes`: один экран, два экрана, под диалогом, вложенный контейнер, свои значения у уходящей и приходящей сцены.
  6. Панель оболочки, которая есть только в одной из двух сцен перехода, едет со своим экраном без рывка.
  7. `LocalRoutesAbove`: экран поверх детали, после «назад», экран другого стека не входит, вне хоста — пусто.
  8. `StackKey`: значения равны в одном стеке, различны у разных стеков и вкладок.

## Контекст
- Задействованные файлы (все — в `strata-navigation/src/commonMain/kotlin/io/github/nakulov/strata/navigation/`):
  - `command/CommandReducer.kt:23` — `reduceFrom`, источник команды известен только здесь;
  - `command/PushReducer.kt:13` — `push` ищет равную запись с вершины: запись, оставленная на вершине, переиспользуется без правок решателя;
  - `tree/EntryTreeWalker.kt:27` — `findLocationIn` уже знает `isStackTopmost`, но не отдаёт его;
  - `host/ContainerShellScene.kt:24` — оболочки читаются при отрисовке; у уходящей сцены — свои сохранённые;
  - `host/HostEntryFactory.kt:26` — метаданные записи и её CompositionLocal.
- Паттерны: решатели чистые, отказ — `Reduction.Rejected` с текстом для лога; ключ метаданных — `host/NavigatorKey.kt`; CompositionLocal — `host/LocalNavigator.kt`.
- Зависимости: новых нет.
- Код плана собран при планировании в копии репозитория: в итоговом состоянии (после PR 3) `./gradlew check` — `BUILD SUCCESSFUL` по всем модулям, другие модули правок не требуют. После PR 1 и PR 2 отдельно прогнаны только тесты `strata-navigation`; тексты README в копии не проверялись.
- Одна спека: `./gradlew :strata-navigation:desktopTest --tests '*<Имя>Spec*'` — задачи `test` у KMP-модуля нет. Проверки языка: `./gradlew :strata-navigation:check`. `updateLegacyAbi` и `check` — только отдельными запусками: вместе Gradle падает с `implicit dependency`.

## Структура файлов

Пути — от `strata-navigation/`; `main` = `src/commonMain/kotlin/io/github/nakulov/strata/navigation`, `test` = `src/commonTest/kotlin/io/github/nakulov/strata/navigation`, `uiTest` = `src/desktopTest/kotlin/io/github/nakulov/strata/navigation`.

Место записи в дереве:
- Изменить: `main/tree/EntryLocation.kt:5` — признак «стек записи верхний»
- Изменить: `main/tree/EntryTreeWalker.kt:38` — отдаёт признак
- Изменить: `main/tree/NavigationState.kt:83` — адрес стека записи и маршруты над ней; вход: `requireAddress(entryId): StackAddress`, `getRoutesAbove(entryId): List<Route>`
- Изменить: `test/tree/NavigationStateSpec.kt:42`, `NavigationStateSpecData.kt:23` — случаи места и маршрутов над записью

Команда `OnSelf`:
- Изменить: `main/command/NavigationCommand.kt` — `StackCommand` и `OnSelf`
- Создать: `main/command/StackTrimmer.kt` — снимает записи над источником; вход: `trimAbove(target, entryId, command): StackTarget`
- Изменить: `main/command/CommandReducer.kt:17-36` — решает, принять ли команду от источника
- Изменить: `main/holder/CreateNavigationHolder.kt:32` — собирает `StackTrimmer`
- Изменить: `main/holder/NavigationHolder.kt:48` — `execute(StackCommand)`
- Изменить: `main/holder/Navigator.kt:6` — KDoc
- Создать: `test/command/StackTrimmerSpec.kt`, `StackTrimmerSpecData.kt`
- Изменить: `test/command/CommandReducerSpec.kt`, `CommandReducerSpecData.kt` — приём и отказ `OnSelf`
- Изменить: `test/holder/CreateNavigationHolderSpec.kt`, `CreateNavigationHolderSpecData.kt` — `OnSelf` на настоящих решателях
- Изменить: `test/holder/NavigationHolderSpecData.kt:49` — тип команды

Видимые экраны оболочки:
- Изменить: `main/screen/ContainerScope.kt` — `shownRoutes`
- Изменить: `main/host/ContainerShell.kt` — запись, через которую виден экран
- Изменить: `main/host/ContainerShellScene.kt` — показанные маршруты сцены
- Изменить: `main/host/CreateContainerSceneDecorator.kt` — оболочки каждой записи сцены
- Изменить: `main/host/RememberTreeNavEntries.kt:41-61` — сборка оболочек
- Изменить: `test/screen/ScreenSpecData.kt:67` — поле области
- Создать: `uiTest/host/PairSceneStrategy.kt`, `PairScene.kt` — две записи рядом
- Создать: `uiTest/screen/ContainerScopeSpec.kt`, `ContainerScopeSpecData.kt`
- Изменить: `uiTest/host/ContainerPanelSpec.kt`; создать: `ContainerPanelSpecData.kt` — панель в одной из двух сцен

Запись знает свой стек:
- Создать: `main/host/StackKey.kt` — ключ метаданных
- Создать: `main/host/LocalRoutesAbove.kt` — CompositionLocal
- Изменить: `main/host/HostEntryFactory.kt:33-46` — кладёт оба
- Изменить: `test/host/HostEntryFactorySpec.kt`, `HostEntryFactorySpecData.kt:22`
- Создать: `uiTest/host/LocalRoutesAboveSpec.kt`, `LocalRoutesAboveSpecData.kt`

Публичный контракт модуля:
- Изменить: `README.md`, `api/android/strata-navigation.api`, `api/desktop/strata-navigation.api` — в каждом PR
- Изменить: `build.gradle.kts:37` — порог покрытия, PR 3

## Прогресс
- `[x]` — сразу после завершения; ➕ — новая задача (только с согласия пользователя); ⚠️ — проблема или блокер.
- Отклонение от объёма — обнови план. Всё — не молча: сообщай пользователю.
- План синхронен с фактической работой.

## Обзор решения
- Подходы: из груминга — #9 и #108 (`plans/journal/groom-9.md`, `plans/journal/groom-108.md`).
- Решения:
  - `StackCommand` — внутри `NavigationCommand`, а не отдельным файлом: наследники `sealed` объявляются внутри него (KT-NAME-3), и имя стоит рядом с `NavigationCommand.Push`.
  - `OnSelf` — через обрезку стека, а не свой `push`: равная запись остаётся на вершине, и `PushReducer` с `PopTo`/`MoveToTop` сам её переиспользует.
  - `shownRoutes` считает сцена по своим `entries`: что видно, решила `SceneStrategy`, повторно угадывать нечего.
  - `LocalRoutesAbove` — значение на момент создания `NavEntry`: хост пересоздаёт записи при каждой смене дерева, отдельная подписка не нужна (проверено: подсветка меняется в той же сцене после `OnSelf` и после «назад»).
- Опыт `adaptive-navigation3` 1.3.0 выполнен при планировании (2026-12-16), во временной копии, в репозиторий не попал: Gradle поднимает его Navigation 3 с 1.1.0 до наших 1.2.0; `ListDetailSceneStrategy` в `StrataNavHost` рисует пару, `Replace` меняет деталь, «назад» с `BackNavigationBehavior.PopLatest` снимает одну запись.
- Рывок `containerPanel` проверен тогда же: посреди сдвига левый край панели совпадает с краем её экрана (−704 dp при уходе, 320 dp при возврате) — отдельная анимация не нужна.
- Обратная совместимость: не сохраняется, согласовано в груминге (пункт 4/6): команда, объявленная как `NavigationCommand` и вложенная в обёртку или отданная `NavigationHolder.execute`, объявляется `NavigationCommand.StackCommand`. Сохранённое дерево не меняется.
- Запасной: нет — подход не пересматривался.
- Отклонено: ошибка `OnSelf` внутри обёртки при выполнении — падение у пользователя; `shownRoutes` для подсветки — экрана под другим экраном в нём нет; подписка `LocalRoutesAbove` на `holder.state` — второй путь данных к тому же значению.

## Технические детали
- `EntryLocation(address, isTopmost, isStackTopmost)`: `isStackTopmost` — каждый контейнер над записью на вершине своего стека.
- Приём команды от записи: записи нет → `SOURCE_GONE`; `StackCommand` и не `isTopmost` → `SOURCE_NOT_ON_TOP`; `OnSelf` и не `isStackTopmost` → `SOURCE_STACK_COVERED`.
- Поток `OnSelf`: `reduceFrom` → `StackTrimmer.trimAbove` → `reduceAt(обрезанный стек, вложенная команда)`. Отказ вложенной — `Rejected`, держатель оставляет прежнее дерево.
- `shownRoutes`: для каждой записи сцены — оболочки её пути; берутся оболочки этого контейнера, их `shownEntry` без повторов по id, маршруты — снизу вверх.

## Состав работ
**Шаги реализации** (в этой кодовой базе):
- PR 1: список меняет деталь командой `OnSelf`
  - [x] Задача 1: Место записи сообщает, верхний ли её стек
  - [x] Задача 2: Команда `OnSelf`
  - [x] Задача 3: `OnSelf` в README
  - [x] Приёмка
- PR 2: оболочка знает видимые экраны
  - [x] Задача 4: `ContainerScope.shownRoutes`
  - [x] Задача 5: Панель в одной из двух сцен перехода
  - [x] Задача 6: `shownRoutes` в README
  - [x] Приёмка
- PR 3: запись знает своё место в стеке
  - [x] Задача 7: `StackKey`
  - [x] Задача 8: `LocalRoutesAbove`
  - [x] Задача 9: README и порог покрытия
  - [x] Приёмка

**После завершения** (внешнее, без чекбоксов):
- Ручная проверка — на `sample/list-detail` в #109.

## PR 1: список меняет деталь командой `OnSelf`
**Объём:** `tree/`, `command/`, `holder/`, их спеки, README, дампы API; 20 файлов

### Задача 1: Место записи сообщает, верхний ли её стек
- Изменить: `main/tree/EntryLocation.kt:5`, `main/tree/EntryTreeWalker.kt:38`
- Изменить: `test/tree/NavigationStateSpec.kt:55`, `test/tree/NavigationStateSpecData.kt:23-33`

- [x] 1. Тест: запись вкладки под экраном корня — и её стек не верхний; в остальных случаях стек верхний

  `NavigationStateSpec.kt` — было:
  ```kotlin
  shouldReturnTest(
      expected = makeFeedLocation(isTopmost = false),
      options = TestOptions(name = "запись вкладки под экраном корня — не на вершине"),
  ) {
  ```
  стало:
  ```kotlin
  shouldReturnTest(
      expected = makeCoveredFeedLocation(),
      options = TestOptions(name = "запись вкладки под экраном корня — не на вершине, и её стек — тоже"),
  ) {
  ```
  `NavigationStateSpecData.kt` — вместо `makeRootLocation`, `makeFeedLocation`, `makeProfileLocation`:
  ```kotlin
  internal fun makeRootLocation(isTopmost: Boolean): EntryLocation {
      return EntryLocation(
          address = StackAddress.Root,
          isTopmost = isTopmost,
          isStackTopmost = true,
      )
  }

  internal fun makeFeedLocation(isTopmost: Boolean): EntryLocation {
      return EntryLocation(
          address = makeFeedAddress(),
          isTopmost = isTopmost,
          isStackTopmost = true,
      )
  }

  internal fun makeProfileLocation(): EntryLocation {
      return EntryLocation(
          address = makeProfileAddress(),
          isTopmost = true,
          isStackTopmost = true,
      )
  }

  // Над контейнером открыт экран корня: стек ленты закрыт целиком.
  internal fun makeCoveredFeedLocation(): EntryLocation {
      return EntryLocation(
          address = makeFeedAddress(),
          isTopmost = false,
          isStackTopmost = false,
      )
  }
  ```
- [x] 2. Минимальный код: новое поле

  `EntryLocation.kt` целиком:
  ```kotlin
  package io.github.nakulov.strata.navigation.tree

  // isTopmost — запись на вершине своего стека и каждый контейнер над ней — на вершине своего: фоновая вкладка
  // принимает команды, экран под диалогом — нет. isStackTopmost — то же про контейнеры, но запись может быть не на
  // вершине: над ней открыты только экраны её стека.
  internal data class EntryLocation(
      val address: StackAddress,
      val isTopmost: Boolean,
      val isStackTopmost: Boolean,
  )
  ```
  `EntryTreeWalker.kt:38` — вместо `EntryLocation(address = address, isTopmost = isTopmost)`:
  ```kotlin
  EntryLocation(
      address = address,
      isTopmost = isTopmost,
      isStackTopmost = isStackTopmost,
  )
  ```
- [x] 3. Запустить `./gradlew :strata-navigation:desktopTest --tests '*NavigationStateSpec*'` — `BUILD SUCCESSFUL`
- [x] 4. Запустить `./gradlew :strata-navigation:check` — `BUILD SUCCESSFUL`
- [x] 5. Коммит — тест и код вместе

### Задача 2: Команда `OnSelf`
- Изменить: `main/command/NavigationCommand.kt`, `main/command/CommandReducer.kt`, `main/holder/CreateNavigationHolder.kt`, `main/holder/NavigationHolder.kt:48`, `main/holder/Navigator.kt`
- Создать: `main/command/StackTrimmer.kt`
- Создать: `test/command/StackTrimmerSpec.kt`, `test/command/StackTrimmerSpecData.kt`
- Изменить: `test/command/CommandReducerSpec.kt`, `CommandReducerSpecData.kt`, `test/holder/CreateNavigationHolderSpec.kt`, `CreateNavigationHolderSpecData.kt`, `NavigationHolderSpecData.kt`
- Изменить: `api/android/strata-navigation.api`, `api/desktop/strata-navigation.api`

Задача одна: `when` по `NavigationCommand` исчерпывающий — тип без ветки решателя не компилируется.

- [x] 1. Тест: обрезка стека, приём и отказ, `OnSelf` на настоящих решателях

  `StackTrimmerSpec.kt`:
  ```kotlin
  package io.github.nakulov.strata.navigation.command

  import io.github.nakulov.kotestkit.TestOptions
  import io.github.nakulov.kotestkit.case
  import io.github.nakulov.kotestkit.shouldReturnTest
  import io.github.nakulov.kotestkit.withGivens
  import io.github.nakulov.strata.navigation.HOME_ID
  import io.github.nakulov.strata.navigation.ITEM_ID
  import io.kotest.core.spec.style.BehaviorSpec

  class StackTrimmerSpec : BehaviorSpec({
      val trimmer = StackTrimmer()

      withGivens(
          nameFn = { case -> "над источником: ${case.arg1}" },
          case(
              arg1 = makeTrimItemPush(IfExists.Add),
              arg2 = makePushHomeItemStack(),
              arg3 = makeTrimHomeStack(),
          ),
          case(
              arg1 = makeTrimItemPush(IfExists.PopTo),
              arg2 = makePushHomeItemPickerStack(),
              arg3 = makePushHomeItemStack(),
          ),
          case(
              arg1 = makeTrimItemPush(IfExists.MoveToTop),
              arg2 = makePushHomeItemPickerStack(),
              arg3 = makePushHomeItemStack(),
          ),
          case(
              arg1 = makeTrimItemPush(IfExists.PopTo),
              arg2 = makePushHomePickerStack(),
              arg3 = makeTrimHomeStack(),
          ),
          case(
              arg1 = makeTrimItemPush(IfExists.PopTo),
              arg2 = makePushHomeItemSecondItemStack(),
              arg3 = makeTrimHomeSecondItemStack(),
          ),
          case(
              arg1 = NavigationCommand.Sequence(commands = listOf(makeTrimItemPush(IfExists.PopTo))),
              arg2 = makePushHomeItemStack(),
              arg3 = makeTrimHomeStack(),
          ),
          case(
              arg1 = NavigationCommand.OnRoot(command = makeTrimItemPush(IfExists.PopTo)),
              arg2 = makePushHomeItemStack(),
              arg3 = makeTrimHomeStack(),
          ),
          case(
              arg1 = NavigationCommand.Pop(),
              arg2 = makeTrimHomeStack(),
              arg3 = makeTrimHomeStack(),
          ),
      ) { command, entries, expected ->
          shouldReturnTest(expected = makeRootTarget(expected)) {
              trimmer.trimAbove(
                  makeRootTarget(entries),
                  HOME_ID,
                  command,
              )
          }
      }
      shouldReturnTest(
          expected = makeRootTarget(makePushHomeItemStack()),
          options = TestOptions(name = "записи под источником остаются"),
      ) {
          trimmer.trimAbove(
              makeRootTarget(makePushHomeItemPickerStack()),
              ITEM_ID,
              NavigationCommand.Pop(),
          )
      }
  })
  ```
  `StackTrimmerSpecData.kt` (`makePush…` — `test/command/PushReducerSpecData.kt`):
  ```kotlin
  package io.github.nakulov.strata.navigation.command

  import io.github.nakulov.strata.navigation.tree.StackEntry

  fun makeTrimItemPush(ifExists: IfExists): NavigationCommand.StackCommand {
      return NavigationCommand.Push(route = makePushItemRoute(), ifExists = ifExists)
  }

  fun makeTrimHomeStack(): List<StackEntry> {
      return listOf(makePushHomeEntry())
  }

  fun makeTrimHomeSecondItemStack(): List<StackEntry> {
      return listOf(makePushHomeEntry(), makePushSecondItemEntry())
  }
  ```
  `CommandReducerSpec.kt` — импорт `io.github.nakulov.strata.navigation.FEED_ID`; создание решателя:
  ```kotlin
  val stackTrimmer = mockk<StackTrimmer>()
  val reducer = CommandReducer(
      pushReducer = pushReducer,
      popReducer = popReducer,
      tabReducer = tabReducer,
      stackTrimmer = stackTrimmer,
  )
  val state = makeCommandTreeState()
  val pop = NavigationCommand.Pop()
  val onSelfPop = NavigationCommand.OnSelf(command = pop)
  ```
  и перед последним `withGivens` («Sequence: отказ на шаге»):
  ```kotlin
  withGivens(
      nameFn = { case -> "OnSelf: ${case.arg1}" },
      case(
          arg1 = "источник под экраном своего стека",
          arg2 = makeCommandFeedTarget(),
          arg3 = FEED_ID,
      ),
      case(
          arg1 = "источник на вершине",
          arg2 = makeCommandFeedTarget(),
          arg3 = ITEM_ID,
      ),
      case(
          arg1 = "фоновая вкладка без экрана сверху",
          arg2 = makeBackgroundFeedTarget(),
          arg3 = FEED_ID,
      ),
  ) { _, target, entryId ->
      every {
          stackTrimmer.trimAbove(
              target,
              entryId,
              pop,
          )
      } returns makeHomeOnlyRootTarget()
      every { popReducer.pop(makeHomeOnlyRootTarget(), result = null) } returns makeFirstApplied()
      shouldReturnTest(expected = makeFirstApplied()) {
          reducer.reduceFrom(
              target.state,
              entryId,
              onSelfPop,
          )
      }
  }
  shouldReturnTest(
      expected = makeRejected(REJECTED_WARNING),
      options = TestOptions(name = "OnSelf: вложенная команда отклонена — отказ"),
  ) {
      every {
          stackTrimmer.trimAbove(
              makeCommandFeedTarget(),
              FEED_ID,
              pop,
          )
      } returns makeHomeOnlyRootTarget()
      every { popReducer.pop(makeHomeOnlyRootTarget(), result = null) } returns makeRejected(REJECTED_WARNING)
      reducer.reduceFrom(
          state,
          FEED_ID,
          onSelfPop,
      )
  }
  withGivens(
      nameFn = { case -> "OnSelf отклонён: ${case.arg1}" },
      case(
          arg1 = "источника нет в дереве",
          arg2 = COMMAND_MISSING_ID,
          arg3 = makeRejected(SOURCE_GONE_MESSAGE),
      ),
      case(
          arg1 = "над вкладками экран корня",
          arg2 = FEED_ID,
          arg3 = makeRejected(SOURCE_STACK_COVERED_MESSAGE),
      ),
  ) { _, entryId, expected ->
      shouldReturnTest(expected) {
          reducer.reduceFrom(
              makeCoveredTreeState(),
              entryId,
              onSelfPop,
          )
      }
  }
  ```
  `CommandReducerSpecData.kt` — тип результата `makeTwoPopsSequence`, `makeOnRootThenPopSequence`, `makePopThenOnParentSequence`, `makeSelectProfileThenStepSequence`: `NavigationCommand` → `NavigationCommand.StackCommand`; после `SOURCE_NOT_ON_TOP_MESSAGE`:
  ```kotlin
  const val SOURCE_STACK_COVERED_MESSAGE =
      "OnSelf от записи, стек которой закрыт: над контейнером открыт экран другого стека"
  ```
  перед `makeSelectProfileThenStepSequence`:
  ```kotlin
  // Стек ленты, пока активен профиль: вкладка фоновая, экрана над вкладками нет.
  internal fun makeBackgroundFeedTarget(): StackTarget {
      return StackTarget(
          state = makeProfileTreeState(),
          address = StackAddress.Tab(containerId = TABS_ID, tab = TestRoute.Feed),
      )
  }
  ```
  `NavigationHolderSpecData.kt:49` — `fun makeHolderCommand(): NavigationCommand.StackCommand {`

  `CreateNavigationHolderSpec.kt` — импорты `io.github.nakulov.kotestkit.case`, `io.github.nakulov.kotestkit.withGivens`, `…navigation.command.CommandResult`, `…navigation.command.IfExists`; перед `given(name = "сохранённое дерево не читается")`:
  ```kotlin
  withGivens(
      nameFn = { case -> "список открывает ту же деталь через OnSelf: ${case.arg1}" },
      case(arg1 = IfExists.Add, arg2 = CREATE_HOLDER_CREATED_ID),
      case(arg1 = IfExists.PopTo, arg2 = CREATE_HOLDER_DETAIL_ID),
      case(arg1 = IfExists.MoveToTop, arg2 = CREATE_HOLDER_DETAIL_ID),
  ) { ifExists, detailId ->
      val holder = createNavigationHolder(
          screens = makeCreateHolderScreens(),
          start = TestRoute.Home,
          savedText = CREATE_HOLDER_DETAIL_JSON,
          logger = logger,
          idSupplier = idSupplier,
      )
      `when` {
          val result = holder.createNavigator(CREATE_HOLDER_SAVED_ID)
              .execute(makeCreateHolderDetailOnSelf(ifExists))
          then {
              result shouldBe CommandResult.Executed
              holder.state
                  .value shouldBe makeCreateHolderDetailState(detailId)
          }
      }
  }
  withGivens(
      nameFn = { case -> "OnSelf от списка: ${case.arg1}" },
      case(
          arg1 = "список на вершине — как обычный Push",
          arg2 = CREATE_HOLDER_SAVED_JSON,
          arg3 = makeCreateHolderDetailOnSelf(IfExists.Add),
      ),
      case(
          arg1 = "Sequence — шаги по очереди после снятия детали",
          arg2 = CREATE_HOLDER_DETAIL_JSON,
          arg3 = makeCreateHolderSequenceOnSelf(),
      ),
  ) { _, savedText, command ->
      val holder = createNavigationHolder(
          screens = makeCreateHolderScreens(),
          start = TestRoute.Home,
          savedText = savedText,
          logger = logger,
          idSupplier = idSupplier,
      )
      `when` {
          val result = holder.createNavigator(CREATE_HOLDER_SAVED_ID)
              .execute(command)
          then {
              result shouldBe CommandResult.Executed
              holder.state
                  .value shouldBe makeCreateHolderDetailState(CREATE_HOLDER_CREATED_ID)
          }
      }
  }
  ```
  `CreateNavigationHolderSpecData.kt` — импорты `…navigation.command.IfExists`, `…navigation.command.NavigationCommand`; вместо `makeCreateHolderScreens`:
  ```kotlin
  const val CREATE_HOLDER_DETAIL_ID = "detail"
  const val CREATE_HOLDER_DETAIL_KEY = 7L
  const val CREATE_HOLDER_STEP_KEY = 8L
  const val CREATE_HOLDER_DETAIL_JSON =
      """{"root":[{"id":"$CREATE_HOLDER_SAVED_ID","route":{"type":"home"}},""" +
          """{"id":"$CREATE_HOLDER_DETAIL_ID","route":{"type":"item","id":$CREATE_HOLDER_DETAIL_KEY}}]}"""

  fun makeCreateHolderScreens(): Screens {
      return Screens(setOf(screen<TestRoute.Home> { _ -> }, screen<TestRoute.Item> { _ -> }))
  }

  fun makeCreateHolderDetailOnSelf(ifExists: IfExists): NavigationCommand {
      val push = NavigationCommand.Push(route = TestRoute.Item(id = CREATE_HOLDER_DETAIL_KEY), ifExists = ifExists)
      return NavigationCommand.OnSelf(command = push)
  }

  // Порядок шагов виден по итогу: Replace до Push заменил бы сам список.
  fun makeCreateHolderSequenceOnSelf(): NavigationCommand {
      val sequence = NavigationCommand.Sequence(
          commands = listOf(
              NavigationCommand.Push(route = TestRoute.Item(id = CREATE_HOLDER_STEP_KEY)),
              NavigationCommand.Replace(route = TestRoute.Item(id = CREATE_HOLDER_DETAIL_KEY)),
          ),
      )
      return NavigationCommand.OnSelf(command = sequence)
  }

  // Список и открытая над ним деталь; id детали говорит, та же это запись или новая.
  fun makeCreateHolderDetailState(detailId: String): NavigationState {
      return NavigationState(
          root = listOf(
              StackEntry(id = CREATE_HOLDER_SAVED_ID, route = TestRoute.Home),
              StackEntry(id = detailId, route = TestRoute.Item(id = CREATE_HOLDER_DETAIL_KEY)),
          ),
      )
  }
  ```
- [x] 2. Минимальный код: типы команд, обрезка стека, ветка решателя

  `NavigationCommand.kt` целиком:
  ```kotlin
  package io.github.nakulov.strata.navigation.command

  import io.github.nakulov.strata.navigation.NavigationResult
  import io.github.nakulov.strata.navigation.Route
  import kotlin.reflect.KClass

  /**
   * Команда навигации — данные без логики: Router отдаёт её `Navigator.execute`, тест Router сравнивает команды через
   * `equals`. Применяется к стеку записи, от которой пришла; [OnParent] и [OnRoot] — к стеку выше и к корню,
   * [OnChild] — к активному стеку контейнера на вершине, [OnSelf] — к стеку записи, даже если она не на вершине.
   */
  public sealed interface NavigationCommand {

      /**
       * Команда стеку: ей нужен только стек, а не запись-источник. Обёртки и `NavigationHolder.execute` принимают
       * только её: [OnSelf] без источника или внутри другой команды не компилируется.
       */
      public sealed interface StackCommand : NavigationCommand

      /** Открывает [route]; [ifExists] — что делать, если равный маршрут уже в стеке (ближайший сверху). */
      public data class Push(
          public val route: Route,
          public val ifExists: IfExists = IfExists.Add,
      ) : StackCommand

      /** Снимает верхнюю запись; [result] получает запись, ставшая верхней. В стеке одна запись — не выполнено. */
      public data class Pop(
          public val result: NavigationResult? = null,
      ) : StackCommand

      /** Заменяет верхнюю запись новой — со своим id и ViewModel. */
      public data class Replace(
          public val route: Route,
      ) : StackCommand

      /**
       * Снимает записи над ближайшей сверху записью класса [routeClass], [isInclusive] — и её; [result] получает
       * запись, ставшая верхней. Записи этого класса нет — не выполнено.
       */
      public data class PopTo(
          public val routeClass: KClass<out Route>,
          public val isInclusive: Boolean = false,
          public val result: NavigationResult? = null,
      ) : StackCommand

      /** Заменяет весь стек записями [routes], не пустой. */
      public data class NewStack(
          public val routes: List<Route>,
      ) : StackCommand

      /** Применяет [commands] по очереди как одну: шаг не выполнен — дерево не меняется. */
      public data class Sequence(
          public val commands: List<StackCommand>,
      ) : StackCommand

      /** [command] — стеку, где лежит контейнер этого стека; в корне — ошибка. */
      public data class OnParent(
          public val command: StackCommand,
      ) : StackCommand

      /** [command] — корневому стеку. */
      public data class OnRoot(
          public val command: StackCommand,
      ) : StackCommand

      /**
       * [command] — активному стеку контейнера на вершине стека: Router мастера кладёт шаг `OnChild(Push(step))`.
       * Адрес — от дерева на этом шаге `Sequence`: после `SelectTab` — выбранная вкладка. Не контейнер — ошибка.
       */
      public data class OnChild(
          public val command: StackCommand,
      ) : StackCommand

      /** Показывает вкладку [tab] контейнера на вершине стека; повтор активной — снимает её стек до корня. */
      public data class SelectTab(
          public val tab: Route,
      ) : StackCommand

      /**
       * Снимает всё над записью-источником и выполняет [command] на её стеке — список рядом с деталью меняет деталь:
       * `OnSelf(Push(Item(2)))`. Если [command] — сразу [Push] с [IfExists.PopTo] или [IfExists.MoveToTop], ближайшая
       * сверху равная запись над источником остаётся со своей ViewModel. [command] не выполнена — дерево не меняется.
       * Источника нет в дереве или его стек закрыт экраном другого стека — не выполнено.
       */
      public data class OnSelf(
          public val command: StackCommand,
      ) : NavigationCommand
  }
  ```
  `StackTrimmer.kt`:
  ```kotlin
  package io.github.nakulov.strata.navigation.command

  import io.github.nakulov.strata.navigation.tree.StackEntry
  import io.github.nakulov.strata.navigation.tree.StackTarget

  // Готовит стек для OnSelf: снимает записи над источником. Равную запись оставляет только ради Push, который сам её
  // переиспользует (PopTo, MoveToTop): PushReducer находит её на вершине и не создаёт новую.
  internal class StackTrimmer {

      fun trimAbove(
          target: StackTarget,
          entryId: String,
          command: NavigationCommand.StackCommand,
      ): StackTarget {
          val entries = target.entries
          val keptCount = entries.indexOfFirst { entry -> entry.id == entryId } + 1
          val reusedEntry = findReusedEntry(entries.drop(keptCount), command)
          val kept = entries.take(keptCount) + listOfNotNull(reusedEntry)
          return target.copy(state = target.withEntries(kept))
      }

      private fun findReusedEntry(entriesAbove: List<StackEntry>, command: NavigationCommand.StackCommand): StackEntry? {
          if (command !is NavigationCommand.Push || command.ifExists == IfExists.Add) return null
          return entriesAbove.lastOrNull { entry -> entry.route == command.route }
      }
  }
  ```
  `CommandReducer.kt` — после `SOURCE_NOT_ON_TOP`:
  ```kotlin
  private const val SOURCE_STACK_COVERED =
      "OnSelf от записи, стек которой закрыт: над контейнером открыт экран другого стека"
  ```
  последним параметром конструктора — `private val stackTrimmer: StackTrimmer,`; `reduceFrom` и сигнатура `reduceAt` (тело `reduceAt` прежнее):
  ```kotlin
  fun reduceFrom(
      state: NavigationState,
      entryId: String,
      command: NavigationCommand,
  ): Reduction {
      val location = state.findLocation(entryId) ?: return Reduction.Rejected(warning = SOURCE_GONE)
      val target = StackTarget(state = state, address = location.address)
      return when (command) {
          is NavigationCommand.StackCommand -> if (location.isTopmost) {
              reduceAt(target, command)
          } else {
              Reduction.Rejected(warning = SOURCE_NOT_ON_TOP)
          }

          is NavigationCommand.OnSelf -> if (location.isStackTopmost) {
              val stackCommand = command.command
              val trimmedTarget = stackTrimmer.trimAbove(
                  target,
                  entryId,
                  stackCommand,
              )
              reduceAt(trimmedTarget, stackCommand)
          } else {
              Reduction.Rejected(warning = SOURCE_STACK_COVERED)
          }
      }
  }

  fun reduceAt(target: StackTarget, command: NavigationCommand.StackCommand): Reduction {
  ```
  `CreateNavigationHolder.kt` — импорт `io.github.nakulov.strata.navigation.command.StackTrimmer` и в `CommandReducer(…)`:
  ```kotlin
  tabReducer = TabReducer(),
  stackTrimmer = StackTrimmer(),
  ```
  `NavigationHolder.kt:48`:
  ```kotlin
  public fun execute(command: NavigationCommand.StackCommand): CommandResult {
  ```
  `Navigator.kt` — KDoc:
  ```kotlin
  /**
   * Навигация экрана: команды применяются к стеку его записи и принимаются, пока запись на вершине своего стека
   * (фоновая вкладка — тоже); под диалогом — [CommandResult.NotExecuted]. [NavigationCommand.OnSelf] принимается и от
   * записи не на вершине: список рядом с деталью меняет деталь.
   */
  ```
- [x] 3. Запустить `./gradlew :strata-navigation:desktopTest --tests '*StackTrimmerSpec*' --tests '*CommandReducerSpec*' --tests '*CreateNavigationHolderSpec*' --tests '*NavigationHolderSpec*'` — `BUILD SUCCESSFUL`
- [x] 4. Запустить `./gradlew :strata-navigation:updateLegacyAbi` — `BUILD SUCCESSFUL`; в дампах — `NavigationCommand$StackCommand` и `NavigationCommand$OnSelf`
- [x] 5. Запустить `./gradlew :strata-navigation:check` — `BUILD SUCCESSFUL`
- [x] 6. Коммит — тест, код и дампы вместе

### Задача 3: `OnSelf` в README
- Изменить: `README.md:135` — раздел «Команды»

Тест: не применим — текст; проверки языка — тоже.

- [x] 1. Строка таблицы после `OnChild(command)`:
  ```markdown
  | `OnSelf(command)`                         | снять всё над экраном-источником и выполнить команду на его стеке |
  ```
- [x] 2. После абзаца про мастер:
  ````markdown
  Список и деталь рядом лежат в одном стеке, на вершине — деталь, поэтому обычная команда от списка отклоняется. Деталь
  из списка меняет `OnSelf`:

  ```kotlin
  navigator.execute(OnSelf(Push(route = AppRoute.Item(id = 2), ifExists = IfExists.PopTo)))
  ```

  Стек `[List, Item(1)]` становится `[List, Item(2)]`; на узком окне список на вершине, и команда работает как обычный
  `Push`. С `PopTo` и `MoveToTop` тап по уже открытому элементу оставляет его с той же ViewModel, с `Add` — открывает
  заново. Это действует, только когда внутри сразу `Push`: остальные команды, и `Sequence` тоже, выполняются после снятия
  всего над списком. Список под экраном другого стека (экран корня над вкладками) — `NotExecuted`. `OnSelf` — для замены
  детали по тапу: экран, открытый им (фильтр, настройки), закроет деталь, а команда после загрузки закроет и то, что
  пользователь открыл за это время.

  Обёртки и `holder.execute` принимают `NavigationCommand.StackCommand` — любую команду, кроме `OnSelf`: ей нужен
  экран-источник. Функция, которая возвращает команду для обёртки, объявляет этот тип.
  ````
- [x] 3. Коммит

### Приёмка
- [x] Запустить `./gradlew check` — `BUILD SUCCESSFUL`
- [x] Что даёт этот PR — проверено: `CreateNavigationHolderSpec`, случаи «список открывает ту же деталь через OnSelf»
- [x] Крайние случаи обработаны: критерии 2–4 из «Обзора»; критерий 4 проверяет компилятор — обёртки и `NavigationHolder.execute` принимают `StackCommand`, теста нет
- [x] Документация: `README.md`, раздел «Команды»

## PR 2: оболочка знает видимые экраны
**Объём:** `host/`, `screen/`, их спеки, README, дампы API; 15 файлов

### Задача 4: `ContainerScope.shownRoutes`
- Изменить: `main/screen/ContainerScope.kt`, `main/host/ContainerShell.kt`, `main/host/ContainerShellScene.kt`, `main/host/CreateContainerSceneDecorator.kt`, `main/host/RememberTreeNavEntries.kt:41-61`
- Изменить: `test/screen/ScreenSpecData.kt:70`
- Создать: `uiTest/host/PairSceneStrategy.kt`, `uiTest/host/PairScene.kt`, `uiTest/screen/ContainerScopeSpec.kt`, `uiTest/screen/ContainerScopeSpecData.kt`
- Изменить: `api/android/strata-navigation.api`, `api/desktop/strata-navigation.api`

- [x] 1. Тест: один и два экрана, под диалогом, вложенный контейнер, посреди перехода

  `PairSceneStrategy.kt`:
  ```kotlin
  package io.github.nakulov.strata.navigation.host

  import androidx.navigation3.runtime.NavEntry
  import androidx.navigation3.scene.Scene
  import androidx.navigation3.scene.SceneStrategy
  import androidx.navigation3.scene.SceneStrategyScope
  import io.github.nakulov.strata.navigation.Route

  private const val PAIR_SIZE = 2

  // Исключение KT-TEST-6: две верхние записи рядом — как список и деталь на широком окне, без зависимости от adaptive.
  class PairSceneStrategy : SceneStrategy<Route> {

      override fun SceneStrategyScope<Route>.calculateScene(entries: List<NavEntry<Route>>): Scene<Route>? {
          if (entries.size < PAIR_SIZE) return null
          return PairScene(entries = entries.takeLast(PAIR_SIZE), previousEntries = entries.dropLast(n = 1))
      }
  }
  ```
  `PairScene.kt`:
  ```kotlin
  package io.github.nakulov.strata.navigation.host

  import androidx.compose.foundation.layout.Row
  import androidx.compose.runtime.Composable
  import androidx.navigation3.runtime.NavEntry
  import androidx.navigation3.scene.Scene
  import io.github.nakulov.strata.navigation.Route

  // Исключение KT-TEST-6: сцена из двух записей рядом — без зависимости от adaptive. Ключ — нижняя запись пары: замена
  // верхней меняет содержимое той же сцены, как деталь рядом со списком.
  data class PairScene(
      override val entries: List<NavEntry<Route>>,
      override val previousEntries: List<NavEntry<Route>>,
  ) : Scene<Route> {

      override val key: Any = entries.first()
          .contentKey
      override val content: @Composable () -> Unit = {
          Row {
              entries.forEach { entry -> entry.Content() }
          }
      }
  }
  ```
  `ContainerScopeSpecData.kt`:
  ```kotlin
  package io.github.nakulov.strata.navigation.screen

  import androidx.compose.foundation.layout.Column
  import androidx.compose.foundation.text.BasicText
  import androidx.navigation3.scene.SceneStrategy
  import io.github.nakulov.strata.navigation.Route
  import io.github.nakulov.strata.navigation.TestRoute
  import io.github.nakulov.strata.navigation.command.NavigationCommand
  import io.github.nakulov.strata.navigation.host.PairSceneStrategy

  const val SCOPE_ITEM_KEY = 7L
  const val SCOPE_SHOWN_FEED = "Вкладки: [Feed]"
  const val SCOPE_SHOWN_ITEM = "Вкладки: [Item(id=7)]"
  const val SCOPE_SHOWN_PAIR = "Вкладки: [Feed, Item(id=7)]"
  const val SCOPE_SHOWN_FLOW = "Вкладки: [Flow(itemId=7)]"
  const val SCOPE_SHOWN_STEP = "Мастер: [Item(id=7)]"

  // Оболочки подписывают себя показанными маршрутами: вкладки и мастер — вложенный контейнер.
  fun makeScopeScreens(): Screens {
      return Screens(
          setOf(
              container<TestRoute.Tabs>(tabsFunction = { _ -> listOf(TestRoute.Feed) }) { _, scope ->
                  Column {
                      BasicText(text = "Вкладки: ${scope.shownRoutes}")
                      scope.Content()
                  }
              },
              container<TestRoute.Flow>(
                  tabsFunction = { route -> listOf(TestRoute.Item(id = route.itemId)) },
              ) { _, scope ->
                  Column {
                      BasicText(text = "Мастер: ${scope.shownRoutes}")
                      scope.Content()
                  }
              },
              screen<TestRoute.Feed> { _ -> BasicText(text = "Лента") },
              screen<TestRoute.Item> { _ -> BasicText(text = "Элемент") },
              screen<TestRoute.Picker>(presentation = DialogPresentation()) { _ -> BasicText(text = "Выбор") },
          ),
      )
  }

  fun makeScopePairStrategies(): List<SceneStrategy<Route>> {
      return listOf(PairSceneStrategy())
  }

  fun makeScopePushItem(): NavigationCommand.StackCommand {
      return NavigationCommand.OnChild(
          command = NavigationCommand.Push(route = TestRoute.Item(id = SCOPE_ITEM_KEY)),
      )
  }

  fun makeScopePushFlow(): NavigationCommand.StackCommand {
      return NavigationCommand.OnChild(
          command = NavigationCommand.Push(route = TestRoute.Flow(itemId = SCOPE_ITEM_KEY)),
      )
  }

  fun makeScopePushDialog(): NavigationCommand.StackCommand {
      return NavigationCommand.OnChild(command = NavigationCommand.Push(route = TestRoute.Picker))
  }
  ```
  `ContainerScopeSpec.kt` (`makeHostSlideTransitions`, `HOST_HALF_SLIDE_MILLIS` — `uiTest/host/StrataNavHostSpecData.kt`):
  ```kotlin
  package io.github.nakulov.strata.navigation.screen

  import androidx.compose.ui.test.ExperimentalTestApi
  import androidx.compose.ui.test.onNodeWithText
  import androidx.compose.ui.test.runComposeUiTest
  import androidx.navigation3.scene.SceneStrategy
  import io.github.nakulov.kotestkit.case
  import io.github.nakulov.kotestkit.then
  import io.github.nakulov.kotestkit.`when`
  import io.github.nakulov.kotestkit.withGivens
  import io.github.nakulov.strata.navigation.Route
  import io.github.nakulov.strata.navigation.StrataNavigationTestApi
  import io.github.nakulov.strata.navigation.TestRoute
  import io.github.nakulov.strata.navigation.holder.createDetachedNavigationHolder
  import io.github.nakulov.strata.navigation.host.HOST_HALF_SLIDE_MILLIS
  import io.github.nakulov.strata.navigation.host.StrataNavHost
  import io.github.nakulov.strata.navigation.host.makeHostSlideTransitions
  import io.github.nakulov.strata.navigation.log.StrataNavigationLogger
  import io.kotest.core.spec.IsolationMode
  import io.kotest.core.spec.style.BehaviorSpec
  import io.mockk.confirmVerified
  import io.mockk.mockk

  @OptIn(ExperimentalTestApi::class, StrataNavigationTestApi::class)
  class ContainerScopeSpec : BehaviorSpec({
      isolationMode = IsolationMode.InstancePerRoot

      val logger = mockk<StrataNavigationLogger>(relaxUnitFun = true)
      val holder = createDetachedNavigationHolder(
          makeScopeScreens(),
          TestRoute.Tabs,
          logger,
      )

      withGivens(
          nameFn = { case -> "показанные маршруты: ${case.arg1}" },
          case(
              arg1 = SCOPE_SHOWN_ITEM,
              arg2 = makeScopePushItem(),
              arg3 = emptyList<SceneStrategy<Route>>(),
          ),
          case(
              arg1 = SCOPE_SHOWN_PAIR,
              arg2 = makeScopePushItem(),
              arg3 = makeScopePairStrategies(),
          ),
          case(
              arg1 = SCOPE_SHOWN_FEED,
              arg2 = makeScopePushDialog(),
              arg3 = makeScopePairStrategies(),
          ),
          case(
              arg1 = SCOPE_SHOWN_FLOW,
              arg2 = makeScopePushFlow(),
              arg3 = emptyList<SceneStrategy<Route>>(),
          ),
          case(
              arg1 = SCOPE_SHOWN_STEP,
              arg2 = makeScopePushFlow(),
              arg3 = emptyList<SceneStrategy<Route>>(),
          ),
      ) { expected, command, strategies ->
          `when` {
              runComposeUiTest {
                  setContent { StrataNavHost(holder = holder, sceneStrategies = strategies) }
                  holder.execute(command)
                  waitForIdle()
                  onNodeWithText(expected).assertExists()
              }
              then {
                  confirmVerified(logger)
              }
          }
      }
      given(name = "посреди перехода у уходящей и приходящей оболочки — свои показанные маршруты") {
          `when` {
              runComposeUiTest {
                  setContent { StrataNavHost(holder = holder, transitions = makeHostSlideTransitions()) }
                  waitForIdle()
                  mainClock.autoAdvance = false
                  holder.execute(makeScopePushItem())
                  mainClock.advanceTimeBy(HOST_HALF_SLIDE_MILLIS)
                  onNodeWithText(SCOPE_SHOWN_FEED).assertExists()
                  onNodeWithText(SCOPE_SHOWN_ITEM).assertExists()
              }
              then {
                  confirmVerified(logger)
              }
          }
      }
  })
  ```
  `ScreenSpecData.kt`, `makeSlotScope` — после `activeTab = TestRoute.Feed,`:
  ```kotlin
  shownRoutes = listOf(TestRoute.Feed),
  ```
- [x] 2. Минимальный код: поле области, запись под контейнером, маршруты сцены

  `ContainerScope.kt` целиком:
  ```kotlin
  package io.github.nakulov.strata.navigation.screen

  import androidx.compose.runtime.Composable
  import io.github.nakulov.strata.navigation.Route

  /**
   * Область оболочки контейнера: [tabs] — вкладки в порядке регистрации, [activeTab] — показанная, [Content] — её
   * экран. Всё — из дерева навигации: подсветка вкладки не отстаёт от содержимого. Область даёт хост.
   *
   * [shownRoutes] — маршруты стека этого контейнера, которые видны внутри оболочки, снизу вверх: один экран или
   * несколько рядом, если так решила `SceneStrategy`. Вложенный контейнер — своим маршрутом, диалог не входит. Во
   * время перехода у уходящей и приходящей оболочки — свои значения.
   */
  public class ContainerScope
  internal constructor(
      internal val containerId: String,
      public val tabs: List<Route>,
      public val activeTab: Route,
      public val shownRoutes: List<Route>,
      private val contentAction: @Composable () -> Unit,
  ) {

      @Composable
      public fun Content() {
          contentAction()
      }
  }
  ```
  `ContainerShell.kt` целиком:
  ```kotlin
  package io.github.nakulov.strata.navigation.host

  import androidx.compose.runtime.Composable
  import androidx.compose.runtime.CompositionLocalProvider
  import androidx.navigation3.runtime.NavEntry
  import io.github.nakulov.strata.navigation.Route
  import io.github.nakulov.strata.navigation.screen.ContainerScope
  import io.github.nakulov.strata.navigation.screen.LocalContainerScope
  import io.github.nakulov.strata.navigation.tree.EntryContainer
  import io.github.nakulov.strata.navigation.tree.StackEntry

  // Оболочка одного контейнера: запись-контейнер рисуется под своей областью — вкладки и активная из дерева, слот —
  // то, что внутри контейнера: следующая оболочка или экран вкладки. shownEntry — запись стека этого контейнера, через
  // которую виден экран: сам экран или вложенный контейнер.
  internal class ContainerShell(
      val containerId: String,
      val shownEntry: StackEntry,
      private val entry: NavEntry<Route>,
      private val container: EntryContainer,
  ) {

      @Composable
      fun Content(shownRoutes: List<Route>, slotAction: @Composable () -> Unit) {
          val scope = ContainerScope(
              containerId = containerId,
              tabs = container.tabs.map { stack -> stack.tab },
              activeTab = container.activeTab,
              shownRoutes = shownRoutes,
              contentAction = slotAction,
          )
          CompositionLocalProvider(LocalContainerScope provides scope) {
              entry.Content()
          }
      }
  }
  ```
  `ContainerShellScene.kt` целиком:
  ```kotlin
  package io.github.nakulov.strata.navigation.host

  import androidx.compose.runtime.Composable
  import androidx.compose.runtime.State
  import androidx.navigation3.runtime.NavEntry
  import androidx.navigation3.scene.Scene
  import io.github.nakulov.strata.navigation.Route

  // Сцена в оболочках контейнеров. Ключ, записи и метаданные — исходной сцены: NavDisplay анимирует переходы как без
  // оболочек. Оболочки читаются из State при отрисовке — активная вкладка в них всегда из текущего дерева. Карта — по
  // видимым записям: после смены вкладки записи уходящей сцены в ней нет, и сцена дорисовывает оболочки, с которыми её
  // создали, — иначе посреди перехода экран теряет оболочку, а панель — пару общего элемента. createdShells — оболочки
  // каждой записи сцены: по ним уходящая сцена знает и свои показанные маршруты.
  internal data class ContainerShellScene(
      private val scene: Scene<Route>,
      private val contentKey: Any,
      private val shellsState: State<Map<Any, List<ContainerShell>>>,
      private val createdShells: Map<Any, List<ContainerShell>>,
  ) : Scene<Route> {

      override val key: Any = scene.key
      override val entries: List<NavEntry<Route>> = scene.entries
      override val previousEntries: List<NavEntry<Route>> = scene.previousEntries
      override val metadata: Map<String, Any> = scene.metadata
      override val content: @Composable () -> Unit = {
          ShellsContent(findShells(contentKey))
      }

      // Внешняя оболочка — первой; её слот — остальные оболочки, внутри последней — экран исходной сцены.
      @Composable
      private fun ShellsContent(shells: List<ContainerShell>) {
          val outerShell = shells.firstOrNull()
          if (outerShell == null) {
              scene.content()
          } else {
              outerShell.Content(getShownRoutes(outerShell.containerId)) { ShellsContent(shells.drop(n = 1)) }
          }
      }

      private fun findShells(entryKey: Any): List<ContainerShell> {
          return (shellsState.value[entryKey] ?: createdShells[entryKey]).orEmpty()
      }

      // Два экрана вложенного контейнера видны через одну его запись — в списке она один раз.
      private fun getShownRoutes(containerId: String): List<Route> {
          return entries.flatMap { entry -> findShells(entry.contentKey) }
              .filter { shell -> shell.containerId == containerId }
              .map { shell -> shell.shownEntry }
              .distinctBy { entry -> entry.id }
              .map { entry -> entry.route }
      }
  }
  ```
  `CreateContainerSceneDecorator.kt` — функция:
  ```kotlin
  internal fun createContainerSceneDecorator(
      shellsState: State<Map<Any, List<ContainerShell>>>,
  ): SceneDecoratorStrategy<Route> {
      return SceneDecoratorStrategy { scene ->
          val sceneEntries = scene.entries
          val contentKey = sceneEntries.last()
              .contentKey
          val shellsByContentKey = shellsState.value
          if (shellsByContentKey[contentKey].isNullOrEmpty()) {
              scene
          } else {
              ContainerShellScene(
                  scene = scene,
                  contentKey = contentKey,
                  shellsState = shellsState,
                  createdShells = sceneEntries.associate { entry ->
                      entry.contentKey to shellsByContentKey[entry.contentKey].orEmpty()
                  },
              )
          }
      }
  }
  ```
  `RememberTreeNavEntries.kt` — `shellsByContentKey` и `createShells`:
  ```kotlin
          shellsByContentKey = visibleEntries.associate { entry ->
              entry.id to createShells(
                  entry,
                  state.getContainerPath(entry.id),
                  entriesByContentKey,
              )
          },
      )
  }

  // В пути только записи-контейнеры: let лишь сужает тип container. Под каждым контейнером — следующий в пути, под
  // последним — сам экран.
  private fun createShells(
      visibleEntry: StackEntry,
      containerPath: List<StackEntry>,
      entriesByContentKey: Map<Any, NavEntry<Route>>,
  ): List<ContainerShell> {
      val shownEntries = containerPath.drop(n = 1) + visibleEntry
      return containerPath.zip(shownEntries)
          .mapNotNull { (containerEntry, shownEntry) ->
              containerEntry.container?.let { container ->
                  ContainerShell(
                      containerId = containerEntry.id,
                      shownEntry = shownEntry,
                      entry = entriesByContentKey.getValue(containerEntry.id),
                      container = container,
                  )
              }
          }
  }
  ```
- [x] 3. Запустить `./gradlew :strata-navigation:desktopTest --tests '*ContainerScopeSpec*' --tests '*StrataNavHostSpec*' --tests '*ContainerBuilderSpec*'` — `BUILD SUCCESSFUL`
- [x] 4. Запустить `./gradlew :strata-navigation:updateLegacyAbi` — `BUILD SUCCESSFUL`; в дампах — `getShownRoutes`
- [x] 5. Запустить `./gradlew :strata-navigation:check` — `BUILD SUCCESSFUL`
- [x] 6. Коммит — тест, код и дампы вместе

### Задача 5: Панель в одной из двух сцен перехода
- Изменить: `uiTest/host/ContainerPanelSpec.kt`
- Создать: `uiTest/host/ContainerPanelSpecData.kt`

Кода нет: тест закрепляет поведение, от которого зависит рецепт README из задачи 6.

- [x] 1. Тест: панель уезжает и приезжает вместе со своим экраном

  `ContainerPanelSpecData.kt`:
  ```kotlin
  package io.github.nakulov.strata.navigation.host

  import androidx.compose.foundation.layout.Column
  import androidx.compose.foundation.layout.fillMaxWidth
  import androidx.compose.foundation.text.BasicText
  import androidx.compose.ui.Modifier
  import androidx.compose.ui.platform.testTag
  import io.github.nakulov.strata.navigation.TestRoute
  import io.github.nakulov.strata.navigation.command.NavigationCommand
  import io.github.nakulov.strata.navigation.screen.Screens
  import io.github.nakulov.strata.navigation.screen.container
  import io.github.nakulov.strata.navigation.screen.screen

  const val PANEL_TAG = "panel"
  const val PANEL_FEED_TAG = "feed"
  const val PANEL_ITEM_KEY = 7L

  // Панель — только пока виден корень вкладки: у элемента на всё окно её нет.
  fun makePanelScreens(): Screens {
      return Screens(
          setOf(
              container<TestRoute.Tabs>(tabsFunction = { _ -> listOf(TestRoute.Feed) }) { _, scope ->
                  Column {
                      if (scope.activeTab in scope.shownRoutes) {
                          BasicText(
                              text = "Панель",
                              modifier = Modifier.containerPanel(scope)
                                  .fillMaxWidth()
                                  .testTag(PANEL_TAG),
                          )
                      }
                      scope.Content()
                  }
              },
              screen<TestRoute.Feed> { _ ->
                  BasicText(
                      text = "Лента",
                      modifier = Modifier.fillMaxWidth()
                          .testTag(PANEL_FEED_TAG),
                  )
              },
              screen<TestRoute.Item> { _ -> BasicText(text = "Элемент", modifier = Modifier.fillMaxWidth()) },
          ),
      )
  }

  fun makePanelPushItem(): NavigationCommand.StackCommand {
      return NavigationCommand.OnChild(
          command = NavigationCommand.Push(route = TestRoute.Item(id = PANEL_ITEM_KEY)),
      )
  }

  fun makePanelPopItem(): NavigationCommand.StackCommand {
      return NavigationCommand.OnChild(command = NavigationCommand.Pop())
  }
  ```
  `ContainerPanelSpec.kt` целиком:
  ```kotlin
  package io.github.nakulov.strata.navigation.host

  import androidx.compose.foundation.layout.Box
  import androidx.compose.ui.Modifier
  import androidx.compose.ui.test.ExperimentalTestApi
  import androidx.compose.ui.test.getUnclippedBoundsInRoot
  import androidx.compose.ui.test.onNodeWithTag
  import androidx.compose.ui.test.runComposeUiTest
  import io.github.nakulov.kotestkit.shouldThrowWithMessageTest
  import io.github.nakulov.kotestkit.then
  import io.github.nakulov.kotestkit.`when`
  import io.github.nakulov.strata.navigation.StrataNavigationTestApi
  import io.github.nakulov.strata.navigation.TestRoute
  import io.github.nakulov.strata.navigation.holder.createDetachedNavigationHolder
  import io.github.nakulov.strata.navigation.log.StrataNavigationLogger
  import io.github.nakulov.strata.navigation.screen.makeSlotScope
  import io.kotest.core.spec.IsolationMode
  import io.kotest.core.spec.style.BehaviorSpec
  import io.kotest.matchers.shouldBe
  import io.mockk.confirmVerified
  import io.mockk.mockk

  private const val NO_PANEL_TRANSITION_MESSAGE =
      "Нет перехода панели: containerPanel работает только в оболочке StrataNavHost"

  @OptIn(ExperimentalTestApi::class, StrataNavigationTestApi::class)
  class ContainerPanelSpec : BehaviorSpec({
      isolationMode = IsolationMode.InstancePerRoot

      val logger = mockk<StrataNavigationLogger>(relaxUnitFun = true)
      val holder = createDetachedNavigationHolder(
          makePanelScreens(),
          TestRoute.Tabs,
          logger,
      )

      shouldThrowWithMessageTest<IllegalStateException>(message = NO_PANEL_TRANSITION_MESSAGE) {
          runComposeUiTest {
              setContent { Box(modifier = Modifier.containerPanel(makeSlotScope(shownSlots = mutableSetOf()))) }
              waitForIdle()
          }
      }
      given(name = "панели нет в приходящей сцене — панель уезжает вместе со своим экраном") {
          `when` {
              runComposeUiTest {
                  setContent { StrataNavHost(holder = holder, transitions = makeHostSlideTransitions()) }
                  waitForIdle()
                  mainClock.autoAdvance = false
                  holder.execute(makePanelPushItem())
                  mainClock.advanceTimeBy(HOST_HALF_SLIDE_MILLIS)
                  val panelBounds = onNodeWithTag(PANEL_TAG).getUnclippedBoundsInRoot()
                  val screenBounds = onNodeWithTag(PANEL_FEED_TAG).getUnclippedBoundsInRoot()
                  panelBounds.left shouldBe screenBounds.left
              }
              then {
                  confirmVerified(logger)
              }
          }
      }
      given(name = "панели нет в уходящей сцене — панель приезжает вместе со своим экраном") {
          `when` {
              runComposeUiTest {
                  setContent { StrataNavHost(holder = holder, transitions = makeHostSlideTransitions()) }
                  holder.execute(makePanelPushItem())
                  waitForIdle()
                  mainClock.autoAdvance = false
                  holder.execute(makePanelPopItem())
                  mainClock.advanceTimeBy(HOST_HALF_SLIDE_MILLIS)
                  val panelBounds = onNodeWithTag(PANEL_TAG).getUnclippedBoundsInRoot()
                  val screenBounds = onNodeWithTag(PANEL_FEED_TAG).getUnclippedBoundsInRoot()
                  panelBounds.left shouldBe screenBounds.left
              }
              then {
                  confirmVerified(logger)
              }
          }
      }
  })
  ```
- [x] 2. Запустить `./gradlew :strata-navigation:desktopTest --tests '*ContainerPanelSpec*'` — `BUILD SUCCESSFUL`
- [x] 3. Запустить `./gradlew :strata-navigation:check` — `BUILD SUCCESSFUL`
- [x] 4. Коммит

### Задача 6: `shownRoutes` в README
- Изменить: `README.md:64` — раздел «Контейнер»

Тест: не применим — текст; поведение рецепта закреплено задачей 5.

- [x] 1. После примера `TabsShell`:
  ````markdown
  `scope.shownRoutes` — маршруты стека контейнера, видимые внутри оболочки: один экран или несколько рядом, если так
  решила `SceneStrategy`. Вложенный контейнер — своим маршрутом, диалог не входит. Ширину окна навигация не знает —
  панель прячет проект. Панель — только пока виден корень вкладки, один или рядом с деталью:

  ```kotlin
  if (scope.activeTab in scope.shownRoutes) {
      BottomBar(modifier = Modifier.containerPanel(scope))
  }
  ```

  На узком окне панель уезжает вместе со списком и возвращается с ним. Корень вкладки заменён (`Replace`, `NewStack`) —
  проверяется конкретный маршрут: `AppRoute.List in scope.shownRoutes`.
  ````
- [x] 2. Коммит

### Приёмка
- [x] Запустить `./gradlew check` — `BUILD SUCCESSFUL`
- [x] Что даёт этот PR — проверено: `ContainerScopeSpec`, случай `[Feed, Item(id=7)]`
- [x] Крайние случаи обработаны: критерии 5 и 6 из «Обзора»
- [x] Документация: `README.md`, раздел «Контейнер»

## PR 3: запись знает своё место в стеке
**Объём:** `host/`, `tree/`, их спеки, README, дампы API, порог покрытия; 15 файлов

### Задача 7: `StackKey`
- Создать: `main/host/StackKey.kt`
- Изменить: `main/tree/NavigationState.kt:88`, `main/host/HostEntryFactory.kt:33-38`
- Изменить: `test/tree/NavigationStateSpec.kt`, `NavigationStateSpecData.kt`, `test/host/HostEntryFactorySpec.kt`, `HostEntryFactorySpecData.kt:22`, `uiTest/host/PairSceneStrategy.kt`
- Изменить: `api/android/strata-navigation.api`, `api/desktop/strata-navigation.api`

- [x] 1. Тест: значение — стек записи; пара собирается по равным ключам

  `HostEntryFactorySpec.kt` — последним в спеке:
  ```kotlin
  withGivens(
      nameFn = { case -> "стек записи в её метаданных: ${case.arg1.id}" },
      case(arg1 = makeHomeEntry(), arg2 = StackAddress.Root),
      case(arg1 = makeFeedEntry(), arg2 = StackAddress.Tab(containerId = TABS_ID, tab = TestRoute.Feed)),
      case(arg1 = makeItemEntry(), arg2 = StackAddress.Tab(containerId = TABS_ID, tab = TestRoute.Feed)),
      case(arg1 = makeProfileEntry(), arg2 = StackAddress.Tab(containerId = TABS_ID, tab = TestRoute.Profile)),
  ) { entry, expected ->
      every { holder.createNavigator(entry.id) } returns navigator
      every { holder.createResultReceiver(entry.id) } returns receiver
      shouldReturnTest<Any?>(expected) {
          entryFactory.createNavEntry(entry, makeTreeState())
              .metadata[StackKey]
      }
  }
  ```
  импорты:
  ```kotlin
  import io.github.nakulov.kotestkit.case
  import io.github.nakulov.kotestkit.withGivens
  import io.github.nakulov.strata.navigation.TABS_ID
  import io.github.nakulov.strata.navigation.TestRoute
  import io.github.nakulov.strata.navigation.holder.NavigationHolder
  import io.github.nakulov.strata.navigation.holder.NavigationResultReceiver
  import io.github.nakulov.strata.navigation.holder.Navigator
  import io.github.nakulov.strata.navigation.makeFeedEntry
  import io.github.nakulov.strata.navigation.makeHomeEntry
  import io.github.nakulov.strata.navigation.makeItemEntry
  import io.github.nakulov.strata.navigation.makeProfileEntry
  import io.github.nakulov.strata.navigation.makeTreeState
  import io.github.nakulov.strata.navigation.tree.StackAddress
  ```
  `HostEntryFactorySpecData.kt`:
  ```kotlin
  fun makeEntryFactoryScreens(): Screens {
      return Screens(
          setOf(
              screen<TestRoute.Home>(presentation = makeEntryFactoryPresentation()) { _ -> },
              screen<TestRoute.Feed> { _ -> },
              screen<TestRoute.Item> { _ -> },
              screen<TestRoute.Profile> { _ -> },
          ),
      )
  }
  ```
  `NavigationStateSpec.kt` — перед `withGivens` «уровень выше»:
  ```kotlin
  shouldThrowWithMessageTest<IllegalStateException>(message = ENTRY_GONE_MESSAGE) {
      state.requireAddress(MISSING_ID)
  }
  ```
  `NavigationStateSpecData.kt` — после `EMPTY_ROOT_MESSAGE`:
  ```kotlin
  const val ENTRY_GONE_MESSAGE = "Записи нет в дереве: missing"
  ```
  `PairSceneStrategy.kt` — импорт `androidx.navigation3.runtime.get`, класс:
  ```kotlin
  // Исключение KT-TEST-6: две верхние записи одного стека рядом — как список и деталь на широком окне, без зависимости
  // от adaptive.
  class PairSceneStrategy : SceneStrategy<Route> {

      override fun SceneStrategyScope<Route>.calculateScene(entries: List<NavEntry<Route>>): Scene<Route>? {
          val pair = entries.takeLast(PAIR_SIZE)
          val stacks = pair.map { entry -> entry.metadata[StackKey] }
          if (pair.size < PAIR_SIZE || stacks.first() != stacks.last()) return null
          return PairScene(entries = pair, previousEntries = entries.dropLast(n = 1))
      }
  }
  ```
- [x] 2. Минимальный код: ключ, адрес стека, метаданные

  `StackKey.kt`:
  ```kotlin
  package io.github.nakulov.strata.navigation.host

  import androidx.navigation3.runtime.NavMetadataKey

  /**
   * Ключ метаданных записи: `entry.metadata[StackKey]` — стек, в котором лежит запись. Значение непрозрачное: его
   * только сравнивают. Своя `SceneStrategy` показывает записи рядом, только когда их значения равны: `OnSelf` и
   * «назад» работают внутри одного стека, запись другого стека рядом ими не управляется.
   */
  public object StackKey : NavMetadataKey<Any>
  ```
  `NavigationState.kt` — после `STACK_GONE`:
  ```kotlin
  private const val ENTRY_GONE = "Записи нет в дереве: "
  ```
  перед `requireContainer`:
  ```kotlin
  internal fun requireAddress(entryId: String): StackAddress {
      val location = checkNotNull(findLocation(entryId)) { ENTRY_GONE + entryId }
      return location.address
  }
  ```
  `HostEntryFactory.kt` — перед `val isContainer`:
  ```kotlin
  val hostMetadata = metadata {
      put(NavigatorKey, navigator)
      put(StackKey, state.requireAddress(entry.id))
  }
  ```
  и в `NavEntry(…)`:
  ```kotlin
  metadata = presentation.metadata + hostMetadata,
  ```
- [x] 3. Запустить `./gradlew :strata-navigation:desktopTest --tests '*HostEntryFactorySpec*' --tests '*NavigationStateSpec*' --tests '*ContainerScopeSpec*'` — `BUILD SUCCESSFUL`
- [x] 4. Запустить `./gradlew :strata-navigation:updateLegacyAbi` — `BUILD SUCCESSFUL`; в дампах — `host/StackKey`
- [x] 5. Запустить `./gradlew :strata-navigation:check` — `BUILD SUCCESSFUL`
- [x] 6. Коммит — тест, код и дампы вместе

### Задача 8: `LocalRoutesAbove`
- Создать: `main/host/LocalRoutesAbove.kt`
- Изменить: `main/tree/NavigationState.kt`, `main/host/HostEntryFactory.kt:33-46`
- Изменить: `test/tree/NavigationStateSpec.kt`
- Создать: `uiTest/host/LocalRoutesAboveSpec.kt`, `uiTest/host/LocalRoutesAboveSpecData.kt`
- Изменить: `api/android/strata-navigation.api`, `api/desktop/strata-navigation.api`

- [x] 1. Тест: маршруты из дерева и подсветка списка в хосте

  `NavigationStateSpec.kt` — импорты `io.github.nakulov.strata.navigation.ITEM_KEY`, `io.github.nakulov.strata.navigation.Route`; после случаев места записи:
  ```kotlin
  withGivens(
      nameFn = { case -> "маршруты над записью: ${case.arg1}" },
      case(arg1 = HOME_ID, arg2 = listOf<Route>(TestRoute.Tabs, TestRoute.Picker)),
      case(arg1 = FEED_ID, arg2 = listOf<Route>(TestRoute.Item(id = ITEM_KEY))),
      case(arg1 = ITEM_ID, arg2 = emptyList<Route>()),
  ) { entryId, expected ->
      shouldReturnTest(expected) {
          makeCoveredTreeState().getRoutesAbove(entryId)
      }
  }
  ```
  `LocalRoutesAboveSpecData.kt`:
  ```kotlin
  package io.github.nakulov.strata.navigation.host

  import androidx.compose.foundation.clickable
  import androidx.compose.foundation.text.BasicText
  import androidx.compose.ui.Modifier
  import io.github.nakulov.strata.navigation.TestRoute
  import io.github.nakulov.strata.navigation.command.NavigationCommand
  import io.github.nakulov.strata.navigation.screen.DialogPresentation
  import io.github.nakulov.strata.navigation.screen.Screens
  import io.github.nakulov.strata.navigation.screen.container
  import io.github.nakulov.strata.navigation.screen.screen

  const val ABOVE_FIRST_KEY = 1L
  const val ABOVE_SECOND_KEY = 2L
  const val ABOVE_NOTHING = "Над списком: []"
  const val ABOVE_FIRST_ITEM = "Над списком: [Item(id=1)]"
  const val ABOVE_SECOND_ITEM = "Над списком: [Item(id=2)]"
  const val ABOVE_ITEM_AND_DIALOG = "Над списком: [Item(id=1), Picker]"

  // Список подписывает себя маршрутами над собой; касание меняет открытую деталь на вторую.
  fun makeAboveScreens(): Screens {
      return Screens(
          setOf(
              container<TestRoute.Tabs>(tabsFunction = { _ -> listOf(TestRoute.Feed) }) { _, scope -> scope.Content() },
              screen<TestRoute.Feed> { _ ->
                  val navigator = LocalNavigator.current
                  BasicText(
                      text = "Над списком: ${LocalRoutesAbove.current}",
                      modifier = Modifier.clickable { navigator.execute(makeAboveOpenSecondItem()) },
                  )
              },
              screen<TestRoute.Item> { route -> BasicText(text = "Элемент ${route.id}") },
              screen<TestRoute.Picker>(presentation = DialogPresentation()) { _ -> BasicText(text = "Выбор") },
          ),
      )
  }

  fun makeAbovePushFirstItem(): NavigationCommand.StackCommand {
      return NavigationCommand.OnChild(command = makeAbovePushItem(ABOVE_FIRST_KEY))
  }

  fun makeAbovePushItemAndDialog(): NavigationCommand.StackCommand {
      return NavigationCommand.Sequence(
          commands = listOf(
              makeAbovePushFirstItem(),
              NavigationCommand.OnChild(command = NavigationCommand.Push(route = TestRoute.Picker)),
          ),
      )
  }

  // Диалог — в корневом стеке, над вкладками.
  fun makeAbovePushRootDialog(): NavigationCommand.StackCommand {
      return NavigationCommand.Push(route = TestRoute.Picker)
  }

  private fun makeAboveOpenSecondItem(): NavigationCommand {
      return NavigationCommand.OnSelf(command = makeAbovePushItem(ABOVE_SECOND_KEY))
  }

  private fun makeAbovePushItem(itemId: Long): NavigationCommand.StackCommand {
      return NavigationCommand.Push(route = TestRoute.Item(id = itemId))
  }
  ```
  `LocalRoutesAboveSpec.kt`:
  ```kotlin
  package io.github.nakulov.strata.navigation.host

  import androidx.compose.foundation.text.BasicText
  import androidx.compose.ui.test.ExperimentalTestApi
  import androidx.compose.ui.test.onNodeWithText
  import androidx.compose.ui.test.performClick
  import androidx.compose.ui.test.runComposeUiTest
  import io.github.nakulov.kotestkit.case
  import io.github.nakulov.kotestkit.then
  import io.github.nakulov.kotestkit.`when`
  import io.github.nakulov.kotestkit.withGivens
  import io.github.nakulov.strata.navigation.StrataNavigationTestApi
  import io.github.nakulov.strata.navigation.TestRoute
  import io.github.nakulov.strata.navigation.holder.createDetachedNavigationHolder
  import io.github.nakulov.strata.navigation.log.StrataNavigationLogger
  import io.kotest.core.spec.IsolationMode
  import io.kotest.core.spec.style.BehaviorSpec
  import io.mockk.confirmVerified
  import io.mockk.mockk

  @OptIn(ExperimentalTestApi::class, StrataNavigationTestApi::class)
  class LocalRoutesAboveSpec : BehaviorSpec({
      isolationMode = IsolationMode.InstancePerRoot

      val logger = mockk<StrataNavigationLogger>(relaxUnitFun = true)
      val holder = createDetachedNavigationHolder(
          makeAboveScreens(),
          TestRoute.Tabs,
          logger,
      )
      val strategies = listOf(PairSceneStrategy())

      withGivens(
          nameFn = { case -> case.arg1 },
          case(
              arg1 = "над списком деталь",
              arg2 = makeAbovePushFirstItem(),
              arg3 = ABOVE_FIRST_ITEM,
          ),
          case(
              arg1 = "над деталью ещё один экран",
              arg2 = makeAbovePushItemAndDialog(),
              arg3 = ABOVE_ITEM_AND_DIALOG,
          ),
          case(
              arg1 = "экран другого стека не входит",
              arg2 = makeAbovePushRootDialog(),
              arg3 = ABOVE_NOTHING,
          ),
      ) { _, command, expected ->
          `when` {
              runComposeUiTest {
                  setContent { StrataNavHost(holder = holder, sceneStrategies = strategies) }
                  waitForIdle()
                  holder.execute(command)
                  waitForIdle()
                  onNodeWithText(expected).assertExists()
              }
              then {
                  confirmVerified(logger)
              }
          }
      }
      given(name = "«назад» снял деталь — над списком пусто") {
          `when` {
              runComposeUiTest {
                  setContent { StrataNavHost(holder = holder, sceneStrategies = strategies) }
                  holder.execute(makeAbovePushFirstItem())
                  waitForIdle()
                  holder.back()
                  waitForIdle()
                  onNodeWithText(ABOVE_NOTHING).assertExists()
              }
              then {
                  confirmVerified(logger)
              }
          }
      }
      given(name = "список рядом с деталью меняет её через OnSelf") {
          `when` {
              runComposeUiTest {
                  setContent { StrataNavHost(holder = holder, sceneStrategies = strategies) }
                  holder.execute(makeAbovePushFirstItem())
                  waitForIdle()
                  onNodeWithText(ABOVE_FIRST_ITEM).performClick()
                  waitForIdle()
                  onNodeWithText(ABOVE_SECOND_ITEM).assertExists()
              }
              then {
                  confirmVerified(logger)
              }
          }
      }
      given(name = "вне хоста — пустой список") {
          `when` {
              runComposeUiTest {
                  setContent { BasicText(text = "Над списком: ${LocalRoutesAbove.current}") }
                  onNodeWithText(ABOVE_NOTHING).assertExists()
              }
              then {
                  confirmVerified(logger)
              }
          }
      }
  })
  ```
- [x] 2. Минимальный код: CompositionLocal и маршруты из дерева

  `LocalRoutesAbove.kt`:
  ```kotlin
  package io.github.nakulov.strata.navigation.host

  import androidx.compose.runtime.ProvidableCompositionLocal
  import androidx.compose.runtime.compositionLocalOf
  import io.github.nakulov.strata.navigation.Route

  /**
   * Маршруты над записью в её стеке, снизу вверх, — из дерева навигации: список подсвечивает открытый над ним элемент,
   * и подсветка верна после «назад», ссылки и восстановления. Видны эти экраны или нет, не учитывается; записи других
   * стеков не входят. Вне `StrataNavHost` (превью, тест экрана) — пустой список.
   */
  public val LocalRoutesAbove: ProvidableCompositionLocal<List<Route>> = compositionLocalOf { emptyList() }
  ```
  `NavigationState.kt` — импорт `io.github.nakulov.strata.navigation.Route`; после `requireAddress`:
  ```kotlin
  // Маршруты над записью в её стеке, снизу вверх.
  internal fun getRoutesAbove(entryId: String): List<Route> {
      return getStack(requireAddress(entryId)).takeLastWhile { entry -> entry.id != entryId }
          .map { entry -> entry.route }
  }
  ```
  `HostEntryFactory.kt` — перед `val hostMetadata`:
  ```kotlin
  val routesAbove = state.getRoutesAbove(entry.id)
  ```
  в `CompositionLocalProvider(…)` после `LocalParentStoreOwner provides parentOwner,`:
  ```kotlin
  LocalRoutesAbove provides routesAbove,
  ```
- [x] 3. Запустить `./gradlew :strata-navigation:desktopTest --tests '*LocalRoutesAboveSpec*' --tests '*NavigationStateSpec*'` — `BUILD SUCCESSFUL`
- [x] 4. Запустить `./gradlew :strata-navigation:updateLegacyAbi` — `BUILD SUCCESSFUL`; в дампах — `LocalRoutesAboveKt`
- [x] 5. Запустить `./gradlew :strata-navigation:check` — `BUILD SUCCESSFUL`
- [x] 6. Коммит — тест, код и дампы вместе

### Задача 9: README и порог покрытия
- Изменить: `README.md` — разделы «Держатель и хост» и «Команды»
- Изменить: `build.gradle.kts:37` — `coverageMinBound`

Тест: не применим — текст и настройка; порог проверяет `koverVerify` внутри `check`.

- [x] 1. «Держатель и хост», после абзаца про `NavigatorKey`:
  ```markdown
  Стратегия, которая показывает записи рядом (список и деталь), собирает пару только из одного стека — при равных
  `entry.metadata[StackKey]`: `OnSelf` и «назад» работают внутри стека. Значение ключа только сравнивают.
  ```
- [x] 2. «Команды», после текста про `OnSelf` из задачи 3:
  ````markdown
  Открытый элемент список подсвечивает по `LocalRoutesAbove` — маршрутам над собой в своём стеке:

  ```kotlin
  val openItem = LocalRoutesAbove.current.filterIsInstance<AppRoute.Item>().firstOrNull()
  ItemRow(item, isSelected = item.id == openItem?.id)
  ```

  Значение — из дерева: верно после «назад», ссылки и восстановления, и когда над деталью открыт ещё один экран. В View
  оно идёт мимо `ViewState` — то же осознанное исключение, что у вкладок оболочки. Вне хоста (превью, тест экрана) —
  пустой список.
  ````
- [x] 3. Запустить `./gradlew :strata-navigation:koverLog` — `application line coverage: 99.…%`
- [x] 4. `build.gradle.kts` — `coverageMinBound = 96` → `coverageMinBound = 99`: замер с округлением вниз (KT-TEST-7)
- [x] 5. Запустить `./gradlew :strata-navigation:check` — `BUILD SUCCESSFUL`
- [x] 6. Коммит

### Приёмка
- [x] Запустить `./gradlew check` — `BUILD SUCCESSFUL`
- [x] Что даёт этот PR — проверено: `LocalRoutesAboveSpec`, случай «список рядом с деталью меняет её через OnSelf»
- [x] Крайние случаи обработаны: критерии 7 и 8 из «Обзора»
- [x] Критерии цели из «Обзора» — по пунктам 1–8
- [x] Документация: `README.md`, разделы «Держатель и хост», «Команды»

## Открыто
- Нет: совместимость `adaptive-navigation3` и рывок `containerPanel` проверены при планировании — «Обзор решения».

## После завершения
- Ручная проверка: `sample/list-detail` в #109 — тап по списку на широком окне меняет деталь, подсветка верна после «назад», нижняя панель уезжает с экраном на узком окне.
