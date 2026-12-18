# Список открывает экран поверх детали, не закрывая её

**Цель:** команда `OnTop(push, stack)` открывает экран поверх стека от записи-источника, ничего не снимая, а результат экрана получает источник.
**Архитектура:** `OnTop` — команда уровня `OnSelf` (`NavigationCommand`, не `StackCommand`), её разбирает `CommandReducer.reduceFrom`. Открытая запись хранит ссылку на открывшего: `StackEntry.openerId`. `PopReducer` отдаёт результат по этой ссылке, `PushReducer.replace` переносит её на новую запись. Пример `sample/list-detail` открывает фильтр в sheet поверх пары «список + элемент».
**Стек:** Kotlin Multiplatform, kotlinx.serialization, Compose Multiplatform, Navigation 3, Kotest + KotestKit, mockk, Compose UI test (десктоп).

---

## Ограничения
- Правил проекта (`docs/project/README.md`) нет — действует только банк.
- Первый шаг — опыт: sheet поверх пары «список + элемент» на широком окне. Пара под sheet не видна — остановиться, ⚠️ в «Прогресс», вернуться к пункту 5 груминга с пользователем.
- Публичный API `strata-navigation` меняется (`OnTop`, `TargetStack`, `StackEntry.openerId`) — дамп `.api` Android и десктопа обновляется в той же задаче.
<!-- Упёрся в ограничение — остановись, новый круг обсуждения с пользователем. -->

## Обзор
- Что реализуется: команда `OnTop(push: Push, stack: TargetStack = TargetStack.Self)`, поле `StackEntry.openerId`, доставка результата открывшему, перенос ссылки в `Replace`, фильтр в `sample/list-detail`.
- Какую проблему решает, что даёт: из списка рядом с деталью можно открыть фильтр или редактор, а открытый элемент остаётся. Результат получает список, а не элемент под фильтром.
- Как встраивается: новая ветка в `CommandReducer.reduceFrom`, новый `PushReducer.pushAbove`, получатель результата в `PopReducer.dropAbove`, перенос ссылки в `PushReducer.replace`. Обёртки и `NavigationHolder.execute` `OnTop` не принимают — он не `StackCommand`.
- Критерии цели:
  - `OnTop(Push(Filter))` от списка при `[Items, Item(1)]` даёт `[Items, Item(1), Filter→Items]`, `Pop(result)` фильтра кладёт результат в `Items`;
  - `OnTop` отклоняется, если источника нет, его стек закрыт экраном другого стека или открытый им экран ещё не закрыт;
  - `stack = Root`/`Parent` кладёт запись в нужный стек, результат всё равно получает источник;
  - `IfExists` ищет равную запись только над источником (над его контейнером в стеке выше);
  - открывшего нет в дереве — запись снимается, результат отбрасывается с предупреждением;
  - `Replace` переносит ссылку на новую запись;
  - дерево с `opener_id` сохраняется и читается; старая строка без `opener_id` читается как `null`;
  - в `sample/list-detail` на широком окне элемент виден под sheet фильтра, выбор фильтра показан над списком, элемент на месте.

## Контекст
- Задействованные файлы:
  - `strata-navigation/src/commonMain/kotlin/io/github/nakulov/strata/navigation/command/NavigationCommand.kt` — команды; `OnSelf` (`:85-87`) — образец команды от источника.
  - `.../command/CommandReducer.kt:26-52` — `reduceFrom`: проверки источника, ветки `StackCommand` и `OnSelf`.
  - `.../command/PushReducer.kt` — `push` (`:13-26`), `replace` (`:28-32`), `pushExisting` (`:41-51`).
  - `.../command/PopReducer.kt:57-72` — `dropAbove`: сейчас результат получает запись под снятыми.
  - `.../tree/StackEntry.kt` — сохраняемые поля записи.
  - `.../tree/NavigationState.kt` — `findEntry`, `findLocation`, `findParentAddress`, `withEntry`, `getAllEntries`, `getContainerPath`.
  - `.../holder/Navigator.kt` — KDoc: какие команды принимаются от записи не на вершине.
  - `strata-navigation/README.md:155-214` — «Команды», «Результат».
  - `sample/list-detail/...` — список (`list/ItemList.kt`), деталь, маршруты (`navigation/ListDetailRoute.kt`), регистрация (`ListDetailScreens.kt`), UI-спека.
- Паттерны:
  - решатели чистые, отказ — `Reduction.Rejected(warning)`, лог пишет держатель (`Reduction.kt`);
  - спеки решателей — `withGivens` + `shouldReturnTest`, зависимые решатели — моки `mockk` (`CommandReducerSpec.kt`);
  - результат экрана под sheet — `LocalResultReceiver` + `hasPendingResult` (`sample/sheet/.../home/SheetHome.kt`);
  - sheet — `screen<R, O>(presentation = BottomSheetPresentation())` (`sample/sheet/.../SheetScreens.kt`).
- Зависимости: `sample/list-detail` получает `implementation(projects.strataNavigationMaterial3)`; приложения уже подключают `rememberBottomSheetStrategy()` после `rememberListDetailStrategy()` (`sample/app-desktop/.../DemoApp.kt:16`, `sample/app-android/.../MainActivity.kt:24`).
- Расхождение с телом задачи #116: ссылка `CommandReducer.kt:31` устарела — проверка вершины теперь `CommandReducer.kt:34-38`.

## Структура файлов
Отвечает за команду `OnTop` (PR 1):
- Создать: `strata-navigation/src/commonMain/kotlin/io/github/nakulov/strata/navigation/command/TargetStack.kt` — стек, в котором `OnTop` открывает экран; вход: `sealed interface TargetStack { Self, Parent, Root }`
- Изменить: `.../command/NavigationCommand.kt:79-88` — команда `OnTop(push: Push, stack: TargetStack = TargetStack.Self)`, KDoc интерфейса
- Изменить: `.../command/CommandReducer.kt:26-52` — ветка `OnTop` в `reduceFrom`: отказы, адрес стека, граница
- Изменить: `strata-navigation/src/commonTest/kotlin/io/github/nakulov/strata/navigation/command/CommandReducerSpec.kt`, `CommandReducerSpecData.kt` — случаи `OnTop`
- Изменить: `.../command/PushReducer.kt` — `pushAbove(target, command, boundaryIndex, openerId): Reduction`; `replace` переносит `openerId`
- Изменить: `.../command/PushReducerSpec.kt`, `PushReducerSpecData.kt` — `pushAbove`, перенос в `Replace`
- Изменить: `.../command/PopReducer.kt:57-72` — получатель результата по `openerId` нижней снятой записи
- Изменить: `.../command/PopReducerSpec.kt`, `PopReducerSpecData.kt` — результат открывшему
- Изменить: `.../tree/StackEntry.kt` — поле `openerId`
- Изменить: `.../tree/NavigationStateCodecSpec.kt`, `NavigationStateCodecSpecData.kt` — образец с `opener_id`
- Создать: `strata-navigation/src/commonTest/resources/codec/opener_state.json` — образец дерева со ссылкой
- Изменить: `.../holder/Navigator.kt:5-9` — KDoc: `OnTop` тоже принимается от записи не на вершине
- Изменить: `strata-navigation/api/android/strata-navigation.api`, `strata-navigation/api/desktop/strata-navigation.api` — дамп API (порождённые `updateLegacyAbi`)
- Изменить: `strata-navigation/README.md:155-214` — «Команды», «Результат»

Отвечает за фильтр в примере (PR 2):
- Изменить: `sample/list-detail/build.gradle.kts` — зависимость `strataNavigationMaterial3`
- Изменить: `sample/list-detail/src/commonMain/kotlin/io/github/nakulov/strata/sample/list/detail/navigation/ListDetailRoute.kt` — маршрут `Filter : ResultRoute<FilterResult>`
- Создать: `.../navigation/FilterResult.kt` — результат фильтра
- Создать: `.../filter/ItemFilter.kt` — экран выбора фильтра; пакет `filter` — экран примера, как `list` и `detail` (COM-PKG-1)
- Изменить: `.../list/ItemList.kt` — кнопка «Выбрать фильтр» (`OnTop`), выбранный фильтр над списком
- Изменить: `.../ListDetailScreens.kt` — регистрация `Filter` в `BottomSheetPresentation`, KDoc
- Изменить: `sample/list-detail/src/desktopTest/kotlin/io/github/nakulov/strata/sample/list/detail/ListDetailScreensSpec.kt`, `ListDetailScreensSpecData.kt` — фильтр поверх элемента на широком окне

## Прогресс
- `[x]` — сразу после завершения; ➕ — новая задача (только с согласия пользователя); ⚠️ — проблема или блокер.
- Отклонение от объёма — обнови план. Всё — не молча: сообщай пользователю.
- План синхронен с фактической работой.

## Обзор решения
- Подход и архитектура: из груминга — `OnTop(push, stack)` со ссылкой на открывшего в `StackEntry.openerId`. Ссылку получает ровно одна запись — открытая командой.
- Решения:
  - `TargetStack` — отдельный файл `command/TargetStack.kt`, `sealed interface` с `data object Self, Parent, Root` — изменено при плане: на груминге решили вложить в `OnTop`, но KT-CLASS-9 запрещает вложенные классы, кроме наследников `sealed`; вызов `OnTop(push, stack = TargetStack.Root)` тот же.
  - Порядок проверок в `reduceFrom`: источника нет (`SOURCE_GONE`) → стек источника закрыт экраном другого стека (`isStackTopmost`, своё сообщение `ON_TOP_STACK_COVERED`) → в дереве есть запись с `openerId == источник` (`ON_TOP_ALREADY_OPEN`) → адрес → `pushAbove` — из груминга, секция 1/3.
  - Проверка «открытый экран не закрыт» — по всем записям дерева (`getAllEntries`): ссылку на источник может держать только запись над ним, отдельный поиск «над» не нужен.
  - `stack = Parent` от записи корневого стека — ошибка `checkNotNull`, как у `OnParent` (`CommandReducer.kt:80-84`) — решено при плане: это ошибка программиста, а не состояние дерева.
  - Граница `ifExists` — индекс в целевом стеке записи-источника или контейнера, в котором он лежит (`getContainerPath`) — из груминга.
  - `pushAbove` переиспользует логику `push`: общая `createPushedEntries(entries, command, boundaryIndex)`; у `push` граница — `NOT_FOUND`, поведение прежнее. Последняя запись после `Push` — всегда открытая командой (новая, оставшаяся при `PopTo`, перенесённая при `MoveToTop`), она и получает `openerId`.
  - Получатель результата — по нижней из снятых записей: есть `openerId` — открывший (`findEntry` по дереву после снятия), иначе запись под снятыми — из груминга.
  - `StackTrimmer` и `NewStack` не меняются: записи со ссылкой они снимают как любые. Случай груминга «`OnSelf` снимает Filter со ссылкой» отдельным тестом не пишем — решено при плане: `StackTrimmer` полей записи не читает, тест прошёл бы без правки кода, а спека с данными — ещё 2 файла сверх лимита PR 1.
- Как вписывается в систему: `Navigator.execute` принимает любую `NavigationCommand` (`holder/Navigator.kt`), держатель отдаёт её в `reduceFrom` (`holder/NavigationHolder.kt:73`); `RecordingNavigator` записывает любую команду — правок нет.
- Обратная совместимость: нужна для сохранённого дерева — поле `opener_id` необязательное (`= null`), старая строка читается без миграции. API: добавления, ломающих изменений нет; `StackEntry.copy` получает параметр — дамп `.api` обновляется.
- Запасной: нет — подход из груминга; при провале опыта (задача 1) — возврат к пункту 5 груминга.
- Отклонено (из груминга):
  - фильтр в правой панели (`DetailPanePresentation`) — элемент не виден, неотличимо от закрытия;
  - результат записи под закрытой — она его не ждёт, потеря без предупреждения;
  - получатель только в своём стеке — `Container` не ждёт `FilterResult`, результат пропадает;
  - любая `StackCommand` внутри `OnTop` — компилируются команды, закрывающие элемент;
  - отдельные обёртки `OpenOnRoot` и семейства `OnRoot`/`OnParent` — то же, что параметр, двумя именами;
  - таблица `openerIds` в `NavigationState` — каждый решатель обязан её чистить, вторая правда о дереве;
  - не переносить ссылку в `Replace` — результат элементу, который его не ждёт.

## Технические детали
- Структуры данных и изменения: `StackEntry.openerId: String? = null`, `@SerialName("opener_id")`, последним полем (KT-CLASS-7).
- Параметры и форматы: JSON записи — `{"id": "picker", "route": {"type": "picker"}, "opener_id": "home"}`; `null` не пишется (`Json` кодека без `encodeDefaults`).
- Поток обработки:
  1. `Navigator.execute(OnTop(Push(Filter)))` от `Items` → `CommandReducer.reduceFrom(state, itemsId, command)`.
  2. Проверки: источник есть; `isStackTopmost`; нет записи с `openerId == itemsId`.
  3. Адрес: `Self` — стек источника, `Parent` — `findParentAddress`, `Root` — `StackAddress.Root`.
  4. Граница — индекс источника или его контейнера в целевом стеке; `pushAbove` кладёт запись, последняя получает `openerId = itemsId`.
  5. `Pop(result)` от `Filter` → `PopReducer.dropAbove`: нижняя снятая — `Filter` с `openerId` → `findEntry(itemsId)` → `withEntry(itemsId) { copy(result) }`.
  6. `Items` забирает результат через `LocalResultReceiver`.

## Состав работ
**Шаги реализации** (в этой кодовой базе):
- PR 1: команда `OnTop` в движке навигации
  - [x] Задача 1: Опыт — sheet поверх пары «список + элемент»
  - [x] Задача 2: Ссылка на открывшего в записи стека
  - [x] Задача 3: `pushAbove` — `Push` над границей со ссылкой
  - [x] Задача 4: `Replace` переносит ссылку
  - [x] Задача 5: Результат — открывшему
  - [x] Задача 6: Команда `OnTop`
  - [ ] Задача 7: README — `OnTop` в «Командах» и «Результате»
  - [ ] Приёмка
- PR 2: фильтр поверх элемента в примере «список + деталь»
  - [ ] Задача 8: Фильтр в `sample/list-detail`
  - [ ] Приёмка

**После завершения** (внешнее, без чекбоксов):
- Ручная проверка примера на Android и десктопе, широкое и узкое окно.
- В теле задачи #116 ссылку `CommandReducer.kt:31` заменить на `CommandReducer.kt:34-38`.

## PR 1: команда `OnTop` в движке навигации
**Объём:** `strata-navigation` — команда, решатели, запись стека, спеки, образец, дамп API, README; ≈ 19 файлов

### Задача 1: Опыт — sheet поверх пары «список + элемент»
Опыт, не код задачи: тест и правка сборки временные, не коммитятся. Проверяем предположение пункта 5 груминга — стратегия sheet рисует под собой сцену предыдущих записей, и пара «список + элемент» видна.

- Создать (временно): `sample/list-detail/src/desktopTest/kotlin/io/github/nakulov/strata/sample/list/detail/SheetOverPairProbeSpec.kt`
- Изменить (временно): `sample/list-detail/build.gradle.kts` — `desktopTest` получает `strataNavigationMaterial3`

- [x] 1. Временная зависимость — в `getByName(/* name = */ "desktopTest").dependencies { … }` добавить строку:
  ```kotlin
  implementation(projects.strataNavigationMaterial3)
  ```
- [x] 2. Временный тест: стек `[Items, Item(1), Probe]` — то же дерево, что даст `OnTop`, без ссылки
  ```kotlin
  package io.github.nakulov.strata.sample.list.detail

  import androidx.compose.foundation.text.BasicText
  import androidx.compose.ui.test.ExperimentalTestApi
  import androidx.compose.ui.test.onNodeWithText
  import androidx.compose.ui.test.performClick
  import androidx.compose.ui.test.runSkikoComposeUiTest
  import io.github.nakulov.kotestkit.then
  import io.github.nakulov.kotestkit.`when`
  import io.github.nakulov.strata.navigation.Route
  import io.github.nakulov.strata.navigation.adaptive.scene.rememberListDetailStrategy
  import io.github.nakulov.strata.navigation.command.NavigationCommand
  import io.github.nakulov.strata.navigation.host.StrataNavHost
  import io.github.nakulov.strata.navigation.log.StrataNavigationLogger
  import io.github.nakulov.strata.navigation.material3.presentation.BottomSheetPresentation
  import io.github.nakulov.strata.navigation.material3.scene.rememberBottomSheetStrategy
  import io.github.nakulov.strata.navigation.screen.Screens
  import io.github.nakulov.strata.navigation.screen.screen
  import io.github.nakulov.strata.navigation.test.testNavigationHolder
  import io.github.nakulov.strata.sample.list.detail.navigation.ListDetailRoute
  import io.kotest.core.spec.style.BehaviorSpec
  import io.mockk.mockk
  import kotlinx.serialization.SerialName
  import kotlinx.serialization.Serializable

  @Serializable
  @SerialName("probe_sheet")
  data object ProbeRoute : Route

  @OptIn(ExperimentalTestApi::class)
  class SheetOverPairProbeSpec : BehaviorSpec({
      val probe = screen<ProbeRoute>(presentation = BottomSheetPresentation()) { _ -> BasicText(text = "Проба sheet") }
      val holder = testNavigationHolder(
          Screens(createListDetailScreens() + probe),
          ListDetailRoute.Container,
          mockk<StrataNavigationLogger>(),
      )

      given(name = "sheet поверх пары") {
          `when` {
              runSkikoComposeUiTest(size = makeWideWindow()) {
                  setContent {
                      StrataNavHost(
                          holder,
                          sceneStrategies = listOf(rememberListDetailStrategy(), rememberBottomSheetStrategy()),
                      )
                  }
                  onNodeWithText(OPEN_FIRST_TEXT).performClick()
                  waitForIdle()
                  holder.execute(NavigationCommand.OnChild(command = NavigationCommand.Push(route = ProbeRoute)))
                  waitForIdle()
                  then {
                      onNodeWithText("Проба sheet").assertExists()
                      onNodeWithText(FIRST_ITEM_TEXT).assertExists()
                      onNodeWithText(OPEN_SECOND_TEXT).assertExists()
                  }
              }
          }
      }
  })
  ```
- [x] 3. Запустить `./gradlew :sample:list-detail:desktopTest --tests '*SheetOverPairProbeSpec*'` — ожидание `BUILD SUCCESSFUL`: sheet, элемент и список видны вместе. Упал на `FIRST_ITEM_TEXT` или `OPEN_SECOND_TEXT` (`could not find any node`) — пара под sheet не рисуется: ⚠️ в «Прогресс», остановиться, вернуться к пункту 5 груминга с пользователем.
- [x] 4. Убрать опыт: удалить `SheetOverPairProbeSpec.kt`, вернуть сборку — `git restore sample/list-detail/build.gradle.kts`; `git status --short` — пусто. Коммита нет.

### Задача 2: Ссылка на открывшего в записи стека
- Изменить: `strata-navigation/src/commonMain/kotlin/io/github/nakulov/strata/navigation/tree/StackEntry.kt` — поле `openerId`
- Создать: `strata-navigation/src/commonTest/resources/codec/opener_state.json` — образец
- Изменить: `.../tree/NavigationStateCodecSpecData.kt`, `NavigationStateCodecSpec.kt` — образец со ссылкой туда и обратно
- Изменить: `strata-navigation/api/android/strata-navigation.api`, `strata-navigation/api/desktop/strata-navigation.api` — дамп

Старая строка без `opener_id` → `null` уже проверяет `shouldDecodeTest(resource = CODEC_RESOURCE, …)`: в `codec/state.json` ключа нет, `makeCodecState()` — без ссылки.

- [x] 1. Тест: образец со ссылкой.
  `strata-navigation/src/commonTest/resources/codec/opener_state.json`:
  ```json
  {
    "root": [
      {
        "id": "home",
        "route": {"type": "home"}
      },
      {
        "id": "picker",
        "route": {"type": "picker"},
        "opener_id": "home"
      }
    ]
  }
  ```
  `NavigationStateCodecSpecData.kt` — константа после `CODEC_TABS_RESOURCE` и функция в конце файла:
  ```kotlin
  const val CODEC_OPENER_RESOURCE = "codec/opener_state.json"
  ```
  ```kotlin
  // Выбор открыт командой OnTop от home: ссылка на открывшего сохраняется с деревом.
  fun makeCodecOpenerState(): NavigationState {
      return NavigationState(
          root = listOf(
              StackEntry(id = HOME_ID, route = TestRoute.Home),
              StackEntry(
                  id = "picker",
                  route = TestRoute.Picker,
                  openerId = HOME_ID,
              ),
          ),
      )
  }
  ```
  `"picker"` уже есть в `makeCodecState()` — вынести в константу `const val CODEC_PICKER_ID = "picker"` (KT-CLASS-3) и подставить в обе функции.
  `NavigationStateCodecSpec.kt` — в `withJson` после строк `CODEC_TABS_RESOURCE`:
  ```kotlin
          shouldDecodeTest(resource = CODEC_OPENER_RESOURCE, expected = makeCodecOpenerState())
          shouldEncodeTest(value = makeCodecOpenerState(), resource = CODEC_OPENER_RESOURCE)
  ```
- [x] 2. Минимальный код: поле в `StackEntry.kt`; KDoc и класс целиком:
  ```kotlin
  /**
   * Запись стека: [id] — ключ её ViewModel и сохранённого состояния, [route] — экран с аргументами; у записи-контейнера
   * — [container] со стеками вкладок; [result] — результат экрана, снятого над записью, пока экран его не забрал;
   * [openerId] — id записи, открывшей эту командой `OnTop`: результат этой записи получит она.
   */
  @Serializable
  public data class StackEntry(
      @SerialName("id")
      public val id: String,
      @SerialName("route")
      public val route: Route,
      @SerialName("container")
      public val container: EntryContainer? = null,
      @SerialName("result")
      public val result: NavigationResult? = null,
      @SerialName("opener_id")
      public val openerId: String? = null,
  )
  ```
- [x] 3. Запустить `./gradlew :strata-navigation:updateLegacyAbi` — `BUILD SUCCESSFUL`; в `api/android` и `api/desktop` у `StackEntry` появились `getOpenerId` и параметр `copy`.
- [x] 4. Запустить `./gradlew :strata-navigation:desktopTest --tests '*NavigationStateCodecSpec*'` — `BUILD SUCCESSFUL`.
- [x] 5. Запустить `./gradlew :strata-navigation:check` — `BUILD SUCCESSFUL`.
- [x] 6. Коммит — тест, образец, код и дамп API вместе.

### Задача 3: `pushAbove` — `Push` над границей со ссылкой
- Изменить: `.../command/PushReducer.kt` — `pushAbove`, общая `createPushedEntries`
- Изменить: `.../command/PushReducerSpec.kt`, `PushReducerSpecData.kt` — случаи `pushAbove`

- [x] 1. Тест: `pushAbove` — `Add`, `PopTo` и `MoveToTop` над границей, равная запись под границей не считается.
  `PushReducerSpecData.kt` — id записей вынести в константы (повторяются в новых функциях, KT-CLASS-3), в существующих `makePushItemEntry`, `makePushSecondItemEntry`, `makePushPickerEntry` заменить литералы id на `PUSH_ITEM_ID`, `PUSH_SECOND_ITEM_ID`, `PUSH_PICKER_ID`, остальное в них не менять; добавить константы и новые функции:
  ```kotlin
  const val PUSH_ITEM_ID = "item"
  const val PUSH_SECOND_ITEM_ID = "item-2"
  const val PUSH_PICKER_ID = "picker"
  const val PUSH_BOUNDARY_HOME = 0
  const val PUSH_BOUNDARY_ITEM = 1

  fun makePushOpenedPickerEntry(): StackEntry {
      return StackEntry(
          id = PUSH_PICKER_ID,
          route = TestRoute.Picker,
          openerId = HOME_ID,
      )
  }

  fun makePushOpenedItemEntry(): StackEntry {
      return StackEntry(
          id = PUSH_ITEM_ID,
          route = makePushItemRoute(),
          openerId = HOME_ID,
      )
  }

  fun makePushOpenedSecondItemEntry(): StackEntry {
      return StackEntry(
          id = PUSH_SECOND_ITEM_ID,
          route = makePushItemRoute(),
          openerId = HOME_ID,
      )
  }

  fun makePushHomeItemOpenedPickerStack(): List<StackEntry> {
      return listOf(
          makePushHomeEntry(),
          makePushItemEntry(),
          makePushOpenedPickerEntry(),
      )
  }

  fun makePushHomeOpenedItemStack(): List<StackEntry> {
      return listOf(makePushHomeEntry(), makePushOpenedItemEntry())
  }

  fun makePushHomeItemPickerOpenedSecondItemStack(): List<StackEntry> {
      return listOf(
          makePushHomeEntry(),
          makePushItemEntry(),
          makePushPickerEntry(),
          makePushOpenedSecondItemEntry(),
      )
  }

  fun makePushHomePickerOpenedItemStack(): List<StackEntry> {
      return listOf(
          makePushHomeEntry(),
          makePushPickerEntry(),
          makePushOpenedItemEntry(),
      )
  }
  ```
  `PushReducerSpec.kt` — после первого `withGivens` (импорт `io.github.nakulov.strata.navigation.HOME_ID`):
  ```kotlin
      withGivens(
          nameFn = { case -> "pushAbove ${case.arg1}, граница ${case.arg3}" },
          case(
              arg1 = NavigationCommand.Push(route = TestRoute.Picker),
              arg2 = makePushHomeItemStack(),
              arg3 = PUSH_BOUNDARY_HOME,
              arg4 = makePushHomeItemOpenedPickerStack(),
          ),
          case(
              arg1 = NavigationCommand.Push(route = makePushItemRoute(), ifExists = IfExists.PopTo),
              arg2 = makePushHomeItemPickerStack(),
              arg3 = PUSH_BOUNDARY_HOME,
              arg4 = makePushHomeOpenedItemStack(),
          ),
          case(
              arg1 = NavigationCommand.Push(route = makePushItemRoute(), ifExists = IfExists.PopTo),
              arg2 = makePushHomeItemPickerStack(),
              arg3 = PUSH_BOUNDARY_ITEM,
              arg4 = makePushHomeItemPickerOpenedSecondItemStack(),
          ),
          case(
              arg1 = NavigationCommand.Push(route = makePushItemRoute(), ifExists = IfExists.MoveToTop),
              arg2 = makePushHomeItemPickerStack(),
              arg3 = PUSH_BOUNDARY_HOME,
              arg4 = makePushHomePickerOpenedItemStack(),
          ),
      ) { command, entries, boundaryIndex, expected ->
          shouldReturnTest(expected = makeApplied(expected)) {
              reducer.pushAbove(
                  target = makeRootTarget(entries),
                  command = command,
                  boundaryIndex = boundaryIndex,
                  openerId = HOME_ID,
              )
          }
      }
  ```
- [x] 2. Минимальный код: `PushReducer.kt` — `push` через общую функцию, новая `pushAbove`; `replace`, `newStack`, `pushExisting` без изменений:
  ```kotlin
      fun push(target: StackTarget, command: NavigationCommand.Push): Reduction {
          val pushed = createPushedEntries(
              target.entries,
              command,
              PopReducer.NOT_FOUND,
          )
          return Reduction.Applied(state = target.withEntries(pushed))
      }

      // OnTop: равная запись ищется только над границей — источником или его контейнером. Открытая командой запись
      // всегда последняя (новая, оставшаяся при PopTo, перенесённая при MoveToTop) — она и получает ссылку.
      fun pushAbove(
          target: StackTarget,
          command: NavigationCommand.Push,
          boundaryIndex: Int,
          openerId: String,
      ): Reduction {
          val pushed = createPushedEntries(
              target.entries,
              command,
              boundaryIndex,
          )
          val opened = pushed.last()
              .copy(openerId = openerId)
          return Reduction.Applied(state = target.withEntries(pushed.dropLast(n = 1) + opened))
      }
  ```
  и приватная функция перед `pushExisting`:
  ```kotlin
      private fun createPushedEntries(
          entries: List<StackEntry>,
          command: NavigationCommand.Push,
          boundaryIndex: Int,
      ): List<StackEntry> {
          val index = entries.indexOfLast { entry -> entry.route == command.route }
          return if (index > boundaryIndex) {
              pushExisting(
                  entries,
                  index,
                  command,
              )
          } else {
              entries + entryFactory.createEntry(command.route)
          }
      }
  ```
- [x] 3. Запустить `./gradlew :strata-navigation:desktopTest --tests '*PushReducerSpec*'` — `BUILD SUCCESSFUL`.
- [x] 4. Запустить `./gradlew :strata-navigation:check` — `BUILD SUCCESSFUL`.
- [x] 5. Коммит — тест и код вместе.

### Задача 4: `Replace` переносит ссылку
- Изменить: `.../command/PushReducer.kt:28-32` — `replace` копирует `openerId` заменённой записи
- Изменить: `.../command/PushReducerSpec.kt`, `PushReducerSpecData.kt` — случай `Replace` записи со ссылкой

- [x] 1. Падающий тест: `[Home, Picker→home]` + `Replace(Item)` → `[Home, Item-2→home]`.
  `PushReducerSpecData.kt`:
  ```kotlin
  fun makePushHomeOpenedPickerStack(): List<StackEntry> {
      return listOf(makePushHomeEntry(), makePushOpenedPickerEntry())
  }

  fun makePushHomeOpenedSecondItemStack(): List<StackEntry> {
      return listOf(makePushHomeEntry(), makePushOpenedSecondItemEntry())
  }
  ```
  `PushReducerSpec.kt` — после теста `replace`:
  ```kotlin
      shouldReturnTest(
          expected = makeApplied(makePushHomeOpenedSecondItemStack()),
          options = TestOptions(name = "Replace записи со ссылкой — ссылка у новой"),
      ) {
          reducer.replace(
              makeRootTarget(makePushHomeOpenedPickerStack()),
              NavigationCommand.Replace(route = makePushItemRoute()),
          )
      }
  ```
  (импорт `io.github.nakulov.kotestkit.TestOptions`)
- [x] 2. Запустить `./gradlew :strata-navigation:desktopTest --tests '*PushReducerSpec*'` — падает на случае «Replace записи со ссылкой»: `expected:<Applied(state=…openerId=home…)> but was:<Applied(state=…openerId=null…)>`.
- [x] 3. Минимальный код: `replace`:
  ```kotlin
      fun replace(target: StackTarget, command: NavigationCommand.Replace): Reduction {
          val entries = target.entries
          // Новая запись занимает место заменённой в потоке: результат получит тот же открывший.
          val created = entryFactory.createEntry(command.route)
              .copy(openerId = entries.last().openerId)
          val replaced = entries.dropLast(n = 1) + created
          return Reduction.Applied(state = target.withEntries(replaced))
      }
  ```
- [x] 4. Запустить `./gradlew :strata-navigation:desktopTest --tests '*PushReducerSpec*'` — `BUILD SUCCESSFUL`.
- [x] 5. Запустить `./gradlew :strata-navigation:check` — `BUILD SUCCESSFUL`.
- [x] 6. Коммит — тест и код вместе.

### Задача 5: Результат — открывшему
- Изменить: `.../command/PopReducer.kt:57-72` — получатель по `openerId` нижней снятой записи; открывшего нет — предупреждение
- Изменить: `.../command/PopReducerSpec.kt`, `PopReducerSpecData.kt` — случаи со ссылкой

- [x] 1. Падающий тест: результат — открывшему в своём стеке, в другом стеке, по нижней снятой при `PopTo`; открывшего нет — снятие с предупреждением.
  `PopReducerSpecData.kt` (импорты `FEED_ID`, `TABS_ID`, `tree.EntryContainer`, `tree.TabStack`):
  ```kotlin
  const val RESULT_OPENER_GONE_MESSAGE =
      "Результат экрана, открытого OnTop: открывшего нет в дереве — результат не доставлен"
  const val POP_GONE_OPENER_ID = "missing"

  fun makePopOpenedPickerEntry(openerId: String): StackEntry {
      return StackEntry(
          id = "picker",
          route = TestRoute.Picker,
          openerId = openerId,
      )
  }

  fun makePopSecondItemEntry(): StackEntry {
      return StackEntry(id = "item-2", route = TestRoute.Item(id = ITEM_KEY))
  }

  fun makePopHomeItemOpenedPickerStack(): List<StackEntry> {
      return listOf(
          makePopHomeEntry(),
          makePopItemEntry(),
          makePopOpenedPickerEntry(openerId = HOME_ID),
      )
  }

  fun makePopHomeItemOpenedPickerSecondItemStack(): List<StackEntry> {
      return listOf(
          makePopHomeEntry(),
          makePopItemEntry(),
          makePopOpenedPickerEntry(openerId = HOME_ID),
          makePopSecondItemEntry(),
      )
  }

  fun makePopHomeWithResultItemStack(): List<StackEntry> {
      return listOf(makePopHomeWithResultEntry(), makePopItemEntry())
  }

  fun makePopHomeGoneOpenerPickerStack(): List<StackEntry> {
      return listOf(makePopHomeEntry(), makePopOpenedPickerEntry(openerId = POP_GONE_OPENER_ID))
  }

  internal fun makePopOpenerGoneApplied(): Reduction {
      return Reduction.Applied(
          state = NavigationState(root = makePopHomeStack()),
          warnings = listOf(RESULT_OPENER_GONE_MESSAGE),
      )
  }

  // Лента во вкладке открыла выбор на всё окно: OnTop(stack = Root), выбор — в корне над вкладками.
  fun makePopTabsOpenedPickerStack(): List<StackEntry> {
      return listOf(makePopTabsEntry(makePopFeedEntry(result = null)), makePopOpenedPickerEntry(openerId = FEED_ID))
  }

  fun makePopTabsWithResultStack(): List<StackEntry> {
      return listOf(makePopTabsEntry(makePopFeedEntry(result = makePopPickedResult())))
  }

  private fun makePopFeedEntry(result: TestResult?): StackEntry {
      return StackEntry(
          id = FEED_ID,
          route = TestRoute.Feed,
          result = result,
      )
  }

  private fun makePopTabsEntry(feedEntry: StackEntry): StackEntry {
      return StackEntry(
          id = TABS_ID,
          route = TestRoute.Tabs,
          container = EntryContainer(
              tabs = listOf(TabStack(tab = TestRoute.Feed, entries = listOf(feedEntry))),
              activeTab = TestRoute.Feed,
          ),
      )
  }
  ```
  `"picker"` и `"item"` теперь повторяются — вынести в `const val POP_PICKER_ID = "picker"`, `const val POP_ITEM_ID = "item"` и подставить в `makePopItemEntry`, `makePopPickerEntry`, `makePopOpenedPickerEntry` (KT-CLASS-3); `"item-2"` — `const val POP_SECOND_ITEM_ID = "item-2"`.
  `PopReducerSpec.kt` — в блок мока `screens` строка (верх `PopTo` ниже — запись `Item`):
  ```kotlin
          justRun { requireDeclaredResult(TestRoute.Item(id = ITEM_KEY), picked) }
  ```
  (импорт `io.github.nakulov.strata.navigation.ITEM_KEY`, `io.github.nakulov.kotestkit.TestOptions`); в конец спеки:
  ```kotlin
      withGivens(
          nameFn = { case -> "Pop со ссылкой на открывшего: ${case.arg1}" },
          case(
              arg1 = makePopHomeItemOpenedPickerStack(),
              arg2 = makeApplied(makePopHomeWithResultItemStack()),
          ),
          case(
              arg1 = makePopTabsOpenedPickerStack(),
              arg2 = makeApplied(makePopTabsWithResultStack()),
          ),
          case(
              arg1 = makePopHomeGoneOpenerPickerStack(),
              arg2 = makePopOpenerGoneApplied(),
          ),
      ) { entries, expected ->
          shouldReturnTest(expected) {
              reducer.pop(makeRootTarget(entries), makePopPickedResult())
          }
      }
      shouldReturnTest(
          expected = makeApplied(makePopHomeWithResultItemStack()),
          options = TestOptions(name = "PopTo нескольких — получатель по нижней снятой"),
      ) {
          reducer.popTo(
              makeRootTarget(makePopHomeItemOpenedPickerSecondItemStack()),
              NavigationCommand.PopTo(
                  routeClass = TestRoute.Picker::class,
                  isInclusive = true,
                  result = makePopPickedResult(),
              ),
          )
      }
  ```
- [x] 2. Запустить `./gradlew :strata-navigation:desktopTest --tests '*PopReducerSpec*'` — падает на случаях со ссылкой: результат у `Item` (`expected:<…id=home…result=Picked…> but was:<…id=item…result=Picked…>`), у контейнера `tabs` вместо `feed`, без предупреждения `RESULT_OPENER_GONE`.
- [x] 3. Минимальный код: `PopReducer.kt` — константа после `RESULT_DROPPED`, `dropAbove` и новая `deliverResult` (импорт `tree.NavigationState`); комментарий класса — «результат получает открывший (OnTop) или запись, ставшая верхней»:
  ```kotlin
  private const val RESULT_OPENER_GONE =
      "Результат экрана, открытого OnTop: открывшего нет в дереве — результат не доставлен"
  ```
  ```kotlin
      // Получатель — по нижней снятой записи: открытая OnTop отдаёт результат открывшему, в каком бы стеке он ни лежал,
      // остальные — записи под снятыми.
      private fun dropAbove(
          target: StackTarget,
          keptCount: Int,
          result: NavigationResult?,
      ): Reduction {
          if (result == null) return Reduction.Applied(state = target.withEntries(target.entries.take(keptCount)))
          if (keptCount == target.entries.size) {
              return Reduction.Applied(state = target.state, warnings = listOf(RESULT_DROPPED))
          }
          val entries = target.entries
          screens.requireDeclaredResult(entries.last().route, result)
          val receiverId = entries[keptCount].openerId ?: entries[keptCount - 1].id
          return deliverResult(
              target.withEntries(entries.take(keptCount)),
              receiverId,
              result,
          )
      }

      private fun deliverResult(
          state: NavigationState,
          receiverId: String,
          result: NavigationResult,
      ): Reduction {
          val receiver = state.findEntry(receiverId) ?: return Reduction.Applied(
              state = state,
              warnings = listOf(RESULT_OPENER_GONE),
          )
          val warnings = if (receiver.result != null) listOf(RESULT_REPLACED) else emptyList()
          val delivered = state.withEntry(receiverId) { entry -> entry.copy(result = result) }
          return Reduction.Applied(state = delivered, warnings = warnings)
      }
  ```
  Проверка `requireDeclaredResult` стоит до снятия, как раньше: `entries.last()` — верх стека до снятия.
- [x] 4. Запустить `./gradlew :strata-navigation:desktopTest --tests '*PopReducerSpec*'` — `BUILD SUCCESSFUL` (прежние случаи — тоже: без ссылки получатель — `entries[keptCount - 1]`).
- [x] 5. Запустить `./gradlew :strata-navigation:check` — `BUILD SUCCESSFUL`.
- [x] 6. Коммит — тест и код вместе.

### Задача 6: Команда `OnTop`
- Создать: `.../command/TargetStack.kt` — стек, в котором `OnTop` открывает экран
- Изменить: `.../command/NavigationCommand.kt:7-17`, `:79-88` — KDoc интерфейса и `StackCommand`, команда `OnTop`
- Изменить: `.../command/CommandReducer.kt` — ветка `OnTop` в `reduceFrom`
- Изменить: `.../command/CommandReducerSpec.kt`, `CommandReducerSpecData.kt` — случаи `OnTop`
- Изменить: `.../holder/Navigator.kt:5-9` — KDoc
- Изменить: `strata-navigation/api/android/strata-navigation.api`, `strata-navigation/api/desktop/strata-navigation.api` — дамп

- [x] 1. Тест: адрес `Self`/`Parent`/`Root` и граница; отказы; `Parent` от корня — ошибка.
  `CommandReducerSpecData.kt` — константы после `ON_CHILD_NOT_CONTAINER_MESSAGE`; `"picker"` вынести в `COMMAND_PICKER_ID` и подставить в `makePickerOnlyCommandState`:
  ```kotlin
  const val COMMAND_PICKER_ID = "picker"
  const val ON_TOP_STACK_COVERED_MESSAGE =
      "OnTop от записи, стек которой закрыт: над контейнером открыт экран другого стека"
  const val ON_TOP_ALREADY_OPEN_MESSAGE =
      "OnTop от записи, открытый ею экран ещё не закрыт (двойной тап, другая кнопка, запоздалая команда)"
  const val ON_TOP_PARENT_AT_ROOT_MESSAGE = "OnTop(stack = Parent) в корневом стеке: у корня нет уровня выше"
  const val ON_TOP_FEED_BOUNDARY = 0
  const val ON_TOP_TABS_BOUNDARY = 1

  // Лента открыла выбор поверх элемента командой OnTop, выбор ещё не закрыт.
  fun makeCommandOpenedTreeState(): NavigationState {
      val tabs = StackEntry(
          id = TABS_ID,
          route = TestRoute.Tabs,
          container = EntryContainer(
              tabs = listOf(
                  TabStack(
                      tab = TestRoute.Feed,
                      entries = listOf(
                          StackEntry(id = FEED_ID, route = TestRoute.Feed),
                          StackEntry(id = ITEM_ID, route = TestRoute.Item(id = ITEM_KEY)),
                          StackEntry(
                              id = COMMAND_PICKER_ID,
                              route = TestRoute.Picker,
                              openerId = FEED_ID,
                          ),
                      ),
                  ),
              ),
              activeTab = TestRoute.Feed,
          ),
      )
      return NavigationState(root = listOf(StackEntry(id = HOME_ID, route = TestRoute.Home), tabs))
  }
  ```
  `CommandReducerSpec.kt` — после случаев `OnSelf отклонён`:
  ```kotlin
      val onTopPush = NavigationCommand.Push(route = TestRoute.Picker)
      withGivens(
          nameFn = { case -> "OnTop: ${case.arg1}" },
          case(
              arg1 = TargetStack.Self,
              arg2 = makeCommandFeedTarget(),
              arg3 = ON_TOP_FEED_BOUNDARY,
          ),
          case(
              arg1 = TargetStack.Parent,
              arg2 = makeCommandRootTarget(),
              arg3 = ON_TOP_TABS_BOUNDARY,
          ),
          case(
              arg1 = TargetStack.Root,
              arg2 = makeCommandRootTarget(),
              arg3 = ON_TOP_TABS_BOUNDARY,
          ),
      ) { stack, target, boundaryIndex ->
          every {
              pushReducer.pushAbove(
                  target = target,
                  command = onTopPush,
                  boundaryIndex = boundaryIndex,
                  openerId = FEED_ID,
              )
          } returns makeFirstApplied()
          shouldReturnTest(expected = makeFirstApplied()) {
              reducer.reduceFrom(
                  state,
                  FEED_ID,
                  NavigationCommand.OnTop(push = onTopPush, stack = stack),
              )
          }
      }
      withGivens(
          nameFn = { case -> "OnTop от ${case.arg2}: ${case.arg3}" },
          case(
              arg1 = makeCommandTreeState(),
              arg2 = COMMAND_MISSING_ID,
              arg3 = makeRejected(SOURCE_GONE_MESSAGE),
          ),
          case(
              arg1 = makeCoveredTreeState(),
              arg2 = FEED_ID,
              arg3 = makeRejected(ON_TOP_STACK_COVERED_MESSAGE),
          ),
          case(
              arg1 = makeCommandOpenedTreeState(),
              arg2 = FEED_ID,
              arg3 = makeRejected(ON_TOP_ALREADY_OPEN_MESSAGE),
          ),
      ) { treeState, entryId, expected ->
          shouldReturnTest(expected) {
              reducer.reduceFrom(
                  treeState,
                  entryId,
                  NavigationCommand.OnTop(push = onTopPush),
              )
          }
      }
      shouldThrowWithMessageTest<IllegalStateException>(message = ON_TOP_PARENT_AT_ROOT_MESSAGE) {
          reducer.reduceFrom(
              state,
              HOME_ID,
              NavigationCommand.OnTop(push = onTopPush, stack = TargetStack.Parent),
          )
      }
  ```
  Случай «экран списка закрыт, над деталью свой экран — выполняется» — `Self`: над лентой `Item` без ссылки, команда идёт в `pushAbove`.
- [x] 2. Минимальный код.
  `command/TargetStack.kt`:
  ```kotlin
  package io.github.nakulov.strata.navigation.command

  /** Стек, в котором [NavigationCommand.OnTop] открывает экран, — относительно записи-источника. */
  public sealed interface TargetStack {

      /** Стек источника. */
      public data object Self : TargetStack

      /** Стек, где лежит контейнер стека источника; источник в корневом стеке — ошибка. */
      public data object Parent : TargetStack

      /** Корневой стек: экран на всё окно поверх вкладок. */
      public data object Root : TargetStack
  }
  ```
  `NavigationCommand.kt` — KDoc интерфейса, последнее предложение:
  ```kotlin
   * [OnChild] — к активному стеку контейнера на вершине, [OnSelf] и [OnTop] — к стеку записи, даже если она не на
   * вершине.
  ```
  KDoc `StackCommand`:
  ```kotlin
      /**
       * Команда стеку: ей нужен только стек, а не запись-источник. Обёртки и `NavigationHolder.execute` принимают
       * только её: [OnSelf] и [OnTop] без источника или внутри другой команды не компилируются.
       */
  ```
  KDoc `OnSelf` — фраза «экран поверх детали, не закрывая её, открывает [OnTop]» в конце; после `OnSelf`:
  ```kotlin
      /**
       * Открывает [push] в стеке [stack] от записи-источника, ничего не снимая: список рядом с деталью открывает фильтр,
       * деталь остаётся — `OnTop(Push(Filter))`. Результат открытого экрана получает источник, в каком бы стеке он ни
       * лежал; источника уже нет — результат отбрасывается с предупреждением. [IfExists] ищет равную запись только над
       * источником, в стеке выше — над его контейнером. Не выполнено: источника нет в дереве, его стек закрыт экраном
       * другого стека, открытый им экран ещё не закрыт.
       */
      public data class OnTop(
          public val push: Push,
          public val stack: TargetStack = TargetStack.Self,
      ) : NavigationCommand
  ```
  `CommandReducer.kt` — константы после `ON_CHILD_NOT_CONTAINER`:
  ```kotlin
  private const val ON_TOP_STACK_COVERED =
      "OnTop от записи, стек которой закрыт: над контейнером открыт экран другого стека"
  private const val ON_TOP_ALREADY_OPEN =
      "OnTop от записи, открытый ею экран ещё не закрыт (двойной тап, другая кнопка, запоздалая команда)"
  private const val ON_TOP_PARENT_AT_ROOT = "OnTop(stack = Parent) в корневом стеке: у корня нет уровня выше"
  ```
  в `reduceFrom` — третья ветка `when` после `OnSelf`:
  ```kotlin
              is NavigationCommand.OnTop -> reduceOnTop(
                  state = state,
                  entryId = entryId,
                  location = location,
                  command = command,
              )
  ```
  приватные функции после `reduceSequence` (импорты `tree.EntryLocation`):
  ```kotlin
      // Источник уже открыл экран, и тот не закрыт — отказ: двойной тап, другая кнопка, запоздалая команда. Ссылку на
      // источник держит только запись над ним, поэтому хватает поиска по всему дереву.
      private fun reduceOnTop(
          state: NavigationState,
          entryId: String,
          location: EntryLocation,
          command: NavigationCommand.OnTop,
      ): Reduction {
          if (!location.isStackTopmost) return Reduction.Rejected(warning = ON_TOP_STACK_COVERED)
          val isAlreadyOpen = state.getAllEntries()
              .any { entry -> entry.openerId == entryId }
          if (isAlreadyOpen) return Reduction.Rejected(warning = ON_TOP_ALREADY_OPEN)
          val address = findOnTopAddress(
              state,
              location.address,
              command.stack,
          )
          val target = StackTarget(state = state, address = address)
          val boundaryIds = state.getContainerPath(entryId)
              .map { container -> container.id } + entryId
          val boundaryIndex = target.entries.indexOfLast { entry -> entry.id in boundaryIds }
          return pushReducer.pushAbove(
              target = target,
              command = command.push,
              boundaryIndex = boundaryIndex,
              openerId = entryId,
          )
      }

      private fun findOnTopAddress(
          state: NavigationState,
          address: StackAddress,
          stack: TargetStack,
      ): StackAddress {
          return when (stack) {
              TargetStack.Self -> address
              TargetStack.Parent -> checkNotNull(state.findParentAddress(address)) { ON_TOP_PARENT_AT_ROOT }
              TargetStack.Root -> StackAddress.Root
          }
      }
  ```
  `holder/Navigator.kt` — KDoc:
  ```kotlin
  /**
   * Навигация экрана: команды применяются к стеку его записи и принимаются, пока запись на вершине своего стека
   * (фоновая вкладка — тоже); под диалогом — [CommandResult.NotExecuted]. [NavigationCommand.OnSelf] и
   * [NavigationCommand.OnTop] принимаются и от записи не на вершине: список рядом с деталью меняет деталь или открывает
   * экран поверх неё.
   */
  ```
- [x] 3. Запустить `./gradlew :strata-navigation:updateLegacyAbi` — `BUILD SUCCESSFUL`; в дампе — `NavigationCommand$OnTop`, `TargetStack`, `TargetStack$Self`, `$Parent`, `$Root`.
- [x] 4. Запустить `./gradlew :strata-navigation:desktopTest --tests '*CommandReducerSpec*'` — `BUILD SUCCESSFUL`.
- [x] 5. Над `class CommandReducerSpec` — подавление по решению пользователя (спеку не делить, настройки detekt не менять):
  ```kotlin
  // Одна спека на CommandReducer: по given на команду, поэтому класс длиннее порога; подавление разрешил пользователь.
  @Suppress("LargeClass")
  class CommandReducerSpec : BehaviorSpec({
  ```
  Запустить `./gradlew :strata-navigation:check` — `BUILD SUCCESSFUL`.
- [x] 6. Коммит — тест, код и дамп API вместе.

### Задача 7: README — `OnTop` в «Командах» и «Результате»
Тест: не применим — текст документации; проверки языка не применимы.

- Изменить: `strata-navigation/README.md:155-214`

- [ ] 1. Таблица «Команды»: строку `Pop(result)` заменить на
  `| \`Pop(result)\` | снять верхнюю запись, результат — записи под ней или открывшей (\`OnTop\`) |`,
  после строки `OnSelf(command)` добавить
  `| \`OnTop(push, stack)\` | открыть экран поверх, ничего не снимая над источником; результат — источнику |`;
  колонки выровнять по самой длинной ячейке.
- [ ] 2. Конец абзаца про `OnSelf` (`README.md:186-188`): после «…закроет и то, что пользователь открыл за это время.» добавить «Экран поверх детали открывает `OnTop`.» и новый абзац с примером:
  ````markdown
  Экран поверх детали, не закрывая её, список открывает `OnTop`:

  ```kotlin
  navigator.execute(OnTop(push = Push(route = AppRoute.Filter)))
  ```

  Стек `[List, Item(1)]` становится `[List, Item(1), Filter]`, `Pop(result)` фильтра отдаёт результат списку, а не
  элементу под фильтром: запись помнит, кто её открыл (`StackEntry.openerId`), `Replace` передаёт это новой записи.
  Пока открытый списком экран не закрыт, повторный `OnTop` от списка — `NotExecuted`: двойной тап не откроет второй
  фильтр, второй экран поверх первого открывает сам первый обычным `Push`. `IfExists` ищет равную запись только над
  списком. Экран на всё окно поверх вкладок — `OnTop(push, stack = TargetStack.Root)`, результат всё равно получает
  список во вкладке; `TargetStack.Parent` — стек уровнем выше. Открывший ушёл из дерева — результат отбрасывается с
  предупреждением в лог. Список под экраном другого стека — `NotExecuted`, как у `OnSelf`.
  ````
- [ ] 3. Абзац про обёртки (`README.md:201-202`): «…любую команду, кроме `OnSelf`: ей нужен экран-источник» → «…любую команду, кроме `OnSelf` и `OnTop`: им нужен экран-источник».
- [ ] 4. «Результат» (`README.md:210-211`): «Экран под ним забирает результат один раз» → «Экран под ним (открытый `OnTop` — экран, который его открыл) забирает результат один раз».
- [ ] 5. Коммит.

### Приёмка
- [ ] Запустить `./gradlew :strata-navigation:check` — `BUILD SUCCESSFUL`
- [ ] Что даёт этот PR — проверено: `OnTop` открывает экран над источником со ссылкой, результат — открывшему
- [ ] Крайние случаи обработаны: источника нет, стек закрыт, экран уже открыт, `Parent` от корня, равная запись под границей, открывшего нет, открывший в другом стеке, `PopTo` нескольких, `Replace`
- [ ] Документация: `strata-navigation/README.md` — «Команды», «Результат»

## PR 2: фильтр поверх элемента в примере «список + деталь»
**Объём:** `sample/list-detail` — маршрут, результат, экран фильтра, список, регистрация, сборка, UI-спека; ≈ 8 файлов

### Задача 8: Фильтр в `sample/list-detail`
- Изменить: `sample/list-detail/build.gradle.kts` — зависимость `strataNavigationMaterial3`
- Изменить: `.../navigation/ListDetailRoute.kt` — маршрут `Filter`
- Создать: `.../navigation/FilterResult.kt` — результат фильтра
- Создать: `.../filter/ItemFilter.kt` — экран выбора фильтра
- Изменить: `.../list/ItemList.kt` — кнопка `OnTop`, фильтр над списком
- Изменить: `.../ListDetailScreens.kt` — регистрация, KDoc
- Изменить: `.../desktopTest/.../ListDetailScreensSpec.kt`, `ListDetailScreensSpecData.kt` — фильтр поверх элемента

Тест компилируется на старом коде после правки сборки (шаг 1): он ищет узлы по тексту.

- [ ] 1. Падающий тест.
  `build.gradle.kts` — в `commonMain.dependencies` после `strataNavigationAdaptive`:
  ```kotlin
              implementation(projects.strataNavigationMaterial3)
  ```
  `ListDetailScreensSpecData.kt`:
  ```kotlin
  const val OPEN_FILTER_TEXT = "Выбрать фильтр"
  const val EVEN_FILTER_TEXT = "Чётные"
  const val EVEN_FILTER_SELECTED_TEXT = "Фильтр: Чётные"
  ```
  `ListDetailScreensSpec.kt` — после случая «настройки поверх элемента и обратно» (импорт `io.github.nakulov.strata.navigation.material3.scene.rememberBottomSheetStrategy`):
  ```kotlin
      given(name = "широкое окно: фильтр поверх элемента, результат — списку") {
          `when` {
              runSkikoComposeUiTest(size = makeWideWindow()) {
                  setContent {
                      StrataNavHost(
                          holder,
                          sceneStrategies = listOf(rememberListDetailStrategy(), rememberBottomSheetStrategy()),
                      )
                  }
                  onNodeWithText(OPEN_FIRST_TEXT).performClick()
                  onNodeWithText(OPEN_FILTER_TEXT).performClick()
                  waitForIdle()
                  onNodeWithText(FIRST_ITEM_TEXT).assertExists()
                  onNodeWithText(EVEN_FILTER_TEXT).performClick()
                  waitForIdle()
                  then {
                      onNodeWithText(EVEN_FILTER_SELECTED_TEXT).assertExists()
                      onNodeWithText(EVEN_FILTER_TEXT).assertDoesNotExist()
                      onNodeWithText(FIRST_ITEM_TEXT).assertExists()
                      onNodeWithText(OPEN_FIRST_TEXT).assertIsSelected()
                  }
              }
          }
      }
  ```
- [ ] 2. Запустить `./gradlew :sample:list-detail:desktopTest --tests '*ListDetailScreensSpec*'` — падает на новом случае: `could not find any node that satisfies: (Text + EditableText contains 'Выбрать фильтр' …)`.
- [ ] 3. Минимальный код.
  `navigation/FilterResult.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.list.detail.navigation

  import io.github.nakulov.strata.navigation.NavigationResult
  import kotlinx.serialization.SerialName
  import kotlinx.serialization.Serializable

  /** Результат фильтра списку, который его открыл: название выбранного фильтра. */
  @Serializable
  @SerialName("list_detail_filter_result")
  data class FilterResult(
      @SerialName("name")
      val name: String,
  ) : NavigationResult
  ```
  `navigation/ListDetailRoute.kt` — после `Settings` (импорт `io.github.nakulov.strata.navigation.ResultRoute`):
  ```kotlin
      @Serializable
      @SerialName("list_detail_filter")
      data object Filter : ListDetailRoute, ResultRoute<FilterResult>
  ```
  `filter/ItemFilter.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.list.detail.filter

  import androidx.compose.foundation.background
  import androidx.compose.foundation.clickable
  import androidx.compose.foundation.layout.Column
  import androidx.compose.foundation.layout.fillMaxWidth
  import androidx.compose.foundation.layout.padding
  import androidx.compose.foundation.text.BasicText
  import androidx.compose.runtime.Composable
  import androidx.compose.ui.Modifier
  import androidx.compose.ui.graphics.Color
  import androidx.compose.ui.unit.dp
  import io.github.nakulov.strata.navigation.command.NavigationCommand
  import io.github.nakulov.strata.navigation.host.LocalNavigator
  import io.github.nakulov.strata.sample.list.detail.navigation.FilterResult

  private const val SCREEN_PADDING = 16
  private const val TITLE = "Фильтр списка"
  private val FILTER_NAMES = listOf("Все", "Чётные", "Нечётные")

  // Выбор закрывает sheet с результатом: его получает список, открывший фильтр, а не элемент под sheet.
  @Composable
  internal fun ItemFilter() {
      val navigator = LocalNavigator.current
      Column(
          modifier = Modifier.fillMaxWidth()
              .background(Color.White)
              .padding(all = SCREEN_PADDING.dp),
      ) {
          BasicText(text = TITLE)
          FILTER_NAMES.forEach { name ->
              BasicText(
                  text = name,
                  modifier = Modifier.clickable {
                      navigator.execute(NavigationCommand.Pop(result = FilterResult(name = name)))
                  },
              )
          }
      }
  }
  ```
  `list/ItemList.kt` — целиком:
  ```kotlin
  package io.github.nakulov.strata.sample.list.detail.list

  import androidx.compose.foundation.background
  import androidx.compose.foundation.clickable
  import androidx.compose.foundation.layout.Column
  import androidx.compose.foundation.layout.fillMaxSize
  import androidx.compose.foundation.layout.fillMaxWidth
  import androidx.compose.foundation.layout.padding
  import androidx.compose.foundation.selection.selectable
  import androidx.compose.foundation.text.BasicText
  import androidx.compose.runtime.Composable
  import androidx.compose.runtime.LaunchedEffect
  import androidx.compose.runtime.getValue
  import androidx.compose.runtime.mutableStateOf
  import androidx.compose.runtime.saveable.rememberSaveable
  import androidx.compose.runtime.setValue
  import androidx.compose.ui.Modifier
  import androidx.compose.ui.graphics.Color
  import androidx.compose.ui.unit.dp
  import io.github.nakulov.strata.navigation.command.IfExists
  import io.github.nakulov.strata.navigation.command.NavigationCommand
  import io.github.nakulov.strata.navigation.host.LocalNavigator
  import io.github.nakulov.strata.navigation.host.LocalResultReceiver
  import io.github.nakulov.strata.navigation.host.LocalRoutesAbove
  import io.github.nakulov.strata.sample.list.detail.navigation.FilterResult
  import io.github.nakulov.strata.sample.list.detail.navigation.ListDetailRoute
  import kotlinx.coroutines.flow.filter

  private const val ITEM_COUNT = 5
  private const val ITEM_PADDING = 16
  private const val ITEM_TITLE = "Открыть элемент "
  private const val FILTER_PREFIX = "Фильтр: "
  private const val DEFAULT_FILTER = "Все"
  private const val OPEN_FILTER = "Выбрать фильтр"
  private val SELECTED_COLOR = Color.LightGray

  // Список меняет деталь через OnSelf, а фильтр открывает через OnTop: над ним на вершине стека открыта деталь, и она
  // должна остаться. PopTo — тап по открытому элементу оставляет его как есть. Подсветка — из дерева: верна после
  // «назад» и когда над деталью открыты настройки.
  @Composable
  internal fun ItemList(title: String) {
      val navigator = LocalNavigator.current
      val filterName = rememberFilterName()
      val openItem = LocalRoutesAbove.current
          .filterIsInstance<ListDetailRoute.Item>()
          .firstOrNull()
      Column(
          modifier = Modifier.fillMaxSize()
              .background(Color.White),
      ) {
          BasicText(text = title, modifier = Modifier.padding(all = ITEM_PADDING.dp))
          BasicText(text = FILTER_PREFIX + filterName, modifier = Modifier.padding(all = ITEM_PADDING.dp))
          BasicText(
              text = OPEN_FILTER,
              modifier = Modifier.clickable { navigator.execute(createFilterCommand()) }
                  .padding(all = ITEM_PADDING.dp),
          )
          repeat(ITEM_COUNT) { index ->
              val route = ListDetailRoute.Item(id = index + 1)
              val isOpen = route == openItem
              BasicText(
                  text = ITEM_TITLE + route.id,
                  modifier = Modifier.fillMaxWidth()
                      .background(if (isOpen) SELECTED_COLOR else Color.White)
                      .selectable(
                          selected = isOpen,
                          onClick = { navigator.execute(createOpenCommand(route)) },
                      )
                      .padding(all = ITEM_PADDING.dp),
              )
          }
      }
  }

  // Фильтр — результат экрана, открытого OnTop: список забирает его по сигналу, пока sheet ещё уезжает.
  @Composable
  private fun rememberFilterName(): String {
      val receiver = LocalResultReceiver.current
      var filterName by rememberSaveable { mutableStateOf(DEFAULT_FILTER) }
      LaunchedEffect(receiver) {
          receiver.hasPendingResult
              .filter { hasResult -> hasResult }
              .collect {
                  val result = receiver.takeResult()
                  if (result is FilterResult) {
                      filterName = result.name
                  }
              }
      }
      return filterName
  }

  private fun createOpenCommand(route: ListDetailRoute.Item): NavigationCommand {
      return NavigationCommand.OnSelf(
          command = NavigationCommand.Push(route = route, ifExists = IfExists.PopTo),
      )
  }

  private fun createFilterCommand(): NavigationCommand {
      return NavigationCommand.OnTop(push = NavigationCommand.Push(route = ListDetailRoute.Filter))
  }
  ```
  `ListDetailScreens.kt` — KDoc и регистрация (импорты `io.github.nakulov.strata.navigation.material3.presentation.BottomSheetPresentation`, `io.github.nakulov.strata.sample.list.detail.filter.ItemFilter`, `io.github.nakulov.strata.sample.list.detail.navigation.FilterResult`):
  ```kotlin
  /**
   * Экраны примера «список + деталь» для `Screens` приложения; пример открывается маршрутом
   * [ListDetailRoute.Container]: две вкладки со списками, деталь и её настройки — справа на широком окне, фильтр списка
   * — в sheet поверх обеих панелей. Хосту нужны стратегии `rememberListDetailStrategy()` и
   * `rememberBottomSheetStrategy()`: без первой экраны открываются по одному, без второй фильтр займёт всё окно.
   */
  ```
  в `setOf(…)` после `Settings`:
  ```kotlin
          screen<ListDetailRoute.Filter, FilterResult>(presentation = BottomSheetPresentation()) { _ -> ItemFilter() },
  ```
- [ ] 4. Запустить `./gradlew :sample:list-detail:desktopTest --tests '*ListDetailScreensSpec*'` — `BUILD SUCCESSFUL`.
- [ ] 5. Запустить `./gradlew :sample:list-detail:check` — `BUILD SUCCESSFUL` (порог покрытия модуля — 100).
- [ ] 6. Коммит — тест и код вместе.

### Приёмка
- [ ] Запустить `./gradlew build` — `BUILD SUCCESSFUL`
- [ ] Что даёт этот PR — проверено: на широком окне элемент виден под sheet фильтра, выбор показан над списком
- [ ] Крайние случаи обработаны: элемент на месте и подсвечен после выбора фильтра
- [ ] Последний блок: критерии цели из «Обзора» — по пунктам

## Открыто
- нет

## После завершения
- Ручная проверка: в приложении на десктопе и Android открыть «список + деталь».
  - Широкое окно: открыть элемент 1 → «Выбрать фильтр» → sheet поверх обеих панелей, элемент виден → «Чётные» → sheet закрыт, над списком «Фильтр: Чётные», элемент 1 открыт и подсвечен. Двойной тап по «Выбрать фильтр» открывает один sheet.
  - Узкое окно: из списка «Выбрать фильтр» → sheet над списком → выбор → «Фильтр: …» над списком.
- Тело задачи #116: ссылку `CommandReducer.kt:31` заменить на `CommandReducer.kt:34-38`.
