# View экрана и Activity не знают о навигации

**Цель:** убрать `Route`, `LocalRoutesAbove` и `NavigationHolder` из View списка, оплаты и сессии — навигацию читает тот, кто связывает экран с ней.
**Архитектура:** номер открытого элемента списка читает `ItemListScreen` и передаёт во View функцией `@Composable () -> Int?`. Стек Activity собирает `StrataActivity` и отдаёт View областью `StackSlot` (`createView(stack)`); способы показа и анимации стека задаёт Activity — `createSceneStrategies()` и `transitions`.
**Стек:** Kotlin Multiplatform (Android + desktop), Compose Multiplatform, Navigation 3, Kotest + KotestKit, Compose UI Test, detekt, Kover, валидация ABI KGP (`updateLegacyAbi`).

---

## Ограничения
- Не трогать: `strata-screen/src/commonMain/kotlin/io/github/nakulov/strata/screen/view/StrataView.kt` — View получает область через свой конструктор, базовый класс не меняется (груминг, «Архитектура»).
- Не трогать: публичный API `strata-navigation` — `LocalRoutesAbove` остаётся, меняется только место чтения (решение 1 задачи).
- Поведение подсветки и стека прежнее: `ListDetailScreensSpec`, `PaymentScreensSpec`, `SessionScreensSpec` проходят без изменений.
- Настройки эмулятора при ручной проверке — только после вопроса пользователю.
- Автотеста на `StrataActivity` нет: Robolectric не вводим ради сборки слота, её проверяет ручной прогон (груминг, «Тестирование»).
<!-- Упёрся в ограничение — остановись, новый круг обсуждения с пользователем. -->

## Обзор
- Что реализуется: View списка получает номер открытого элемента вместо чтения маршрутов; View Activity оплаты и сессии получают область стека `StackSlot` вместо `NavigationHolder`; SCREEN-7 и README называют правило без исключений для View экрана и Activity, единственное исключение — оболочка контейнера.
- Какую проблему решает, что даёт: по сэмплам видно одно правило — `Route`, в том числе соседнего экрана, и `NavigationHolder` до View не доходят; View проверяется спекой без держателя навигации и экранов.
- Как встраивается: экран (`StrataScreen`) уже стоит левее `router` в SCREEN-7 и может читать навигацию; `StrataActivity` уже создаёт держатель и теперь сама собирает вокруг него `StrataNavHost`.
- Критерии цели:
  - в `view/` списка, оплаты и сессии нет импортов `io.github.nakulov.strata.navigation`, во `view/` списка — ни `LocalRoutesAbove`, ни `…Route`;
  - подсветка: элемент подсвечен, остаётся подсвеченным под настройками, после «назад» подсветки нет — `ListDetailScreensSpec` без изменений и ручная проверка;
  - `createView` у `StrataActivity` принимает `StackSlot`, стратегии и анимации стека задаёт Activity;
  - `./gradlew build` зелёный, включая дамп API `strata-screen`;
  - SCREEN-7 и `strata-navigation/README.md` описывают правило без исключения для View экрана и Activity; единственное названное исключение — оболочка контейнера с вкладками из `ContainerScope`.

## Контекст
- Задействованные файлы:
  - `sample/list-detail/.../list/view/ItemListView.kt:35` — читает `LocalRoutesAbove` и `ItemDetailRoute`;
  - `sample/list-detail/.../list/ItemListScreen.kt:22` — создаёт `ItemListView()`;
  - `sample/list-detail/.../list/view/ItemRows.kt:18` — рисует строки, принимает `openItemId: Int?`, выбранная строка — `selectable(selected = true)`;
  - `strata-screen/src/androidMain/.../screen/host/StrataActivity.kt:120` — `createView(holder: NavigationHolder)`;
  - `sample/payment/.../main/PaymentActivity.kt:41`, `.../main/view/PaymentView.kt:27,43` — View рисует `StrataNavHost(holder)`;
  - `sample/app-android/.../session/MainActivity.kt:55` — передаёт в `SessionView` холдер и стратегии;
  - `sample/session/.../main/view/SessionView.kt:37-51` — `holder` и `sceneStrategiesSupplier`, `StrataNavHost` внутри;
  - `strata-navigation/README.md:208-217` — чтение `LocalRoutesAbove` во View названо «осознанным исключением»;
  - `strata-screen/README.md:276-302` — раздел «Activity», пример с `createView(holder)`;
  - `docs/project/screen-layout.md:107-114` — SCREEN-7.
- Паттерны: `ContainerScope` (`strata-navigation/.../screen/ContainerScope.kt:38-54`) — область с `@Composable fun Content()`, которую создаёт хост и вызывает оболочка; `StackSlot` повторяет эту форму для Activity.
- Зависимости: `strata-screen` получает `Modifier`, `SceneStrategy`, `StrataNavHost`, `StrataTransitions` через `api(projects.strataNavigation)` (`strata-screen/build.gradle.kts:12`, `strata-navigation/build.gradle.kts:13,15`); новых зависимостей нет.
- Команда теста одной спеки — `desktopTest`: спеки KMP-модулей лежат в `desktopTest` (SCREEN-8), задачи `test` у десктопной цели нет; это имя задачи вместо `test` из «Проверки» банка.
- Дамп API — `./gradlew :strata-screen:updateLegacyAbi` (`README.md:23`), проверка дампа `checkLegacyAbi` входит в `check` (`build-logic/convention/src/main/kotlin/strata.library.gradle.kts:21`).

## Структура файлов
- Изменить: `sample/list-detail/src/commonMain/kotlin/io/github/nakulov/strata/sample/list/detail/list/ItemListScreen.kt:22` — читает открытый элемент из дерева навигации
- Изменить: `sample/list-detail/src/commonMain/kotlin/io/github/nakulov/strata/sample/list/detail/list/view/ItemListView.kt:26,35` — получает `openItemIdSupplier: @Composable () -> Int?`
- Изменить: `sample/list-detail/src/desktopTest/kotlin/io/github/nakulov/strata/sample/list/detail/list/view/ItemListViewSpec.kt` — подсветка по номеру и без номера
- Изменить: `sample/list-detail/src/desktopTest/kotlin/io/github/nakulov/strata/sample/list/detail/list/view/ItemListViewSpecData.kt` — номер и текст второй строки
- Изменить: `docs/project/screen-layout.md:114` — SCREEN-7: `Route` и `NavigationHolder` до View не доходят
- Изменить: `strata-navigation/README.md:208-217` — подсветку читает экран, исключения нет
- Создать: `strata-screen/src/commonMain/kotlin/io/github/nakulov/strata/screen/view/StackSlot.kt` — область стека для View Activity; вход: `fun interface StackSlot { @Composable fun Content(modifier: Modifier) }`
- Изменить: `strata-screen/api/android/strata-screen.api`, `strata-screen/api/desktop/strata-screen.api` — порождённый дамп API
- Изменить: `strata-screen/src/androidMain/kotlin/io/github/nakulov/strata/screen/host/StrataActivity.kt:120,136` — собирает `StackSlot`; `createView(stack)`, `createSceneStrategies()`, `transitions`
- Изменить: `strata-screen/README.md:276-302` — раздел «Activity» под `StackSlot`
- Изменить: `sample/payment/src/commonMain/kotlin/io/github/nakulov/strata/sample/payment/main/view/PaymentView.kt:27,43` — рисует стек через `StackSlot`
- Изменить: `sample/payment/src/androidMain/kotlin/io/github/nakulov/strata/sample/payment/main/PaymentActivity.kt:41` — передаёт `StackSlot`
- Изменить: `sample/payment/src/desktopTest/kotlin/io/github/nakulov/strata/sample/payment/main/view/PaymentViewSpec.kt` — заглушка стека вместо держателя
- Изменить: `sample/payment/src/desktopTest/kotlin/io/github/nakulov/strata/sample/payment/main/view/PaymentViewSpecData.kt` — заглушка `makeStackSlot()` и её текст
- Изменить: `sample/session/src/commonMain/kotlin/io/github/nakulov/strata/sample/session/main/view/SessionView.kt:37-51` — рисует стек через `StackSlot`
- Изменить: `sample/app-android/src/main/kotlin/io/github/nakulov/strata/sample/app/android/session/MainActivity.kt:55` — стратегии в `createSceneStrategies()`, во View — `StackSlot`
- Изменить: `sample/session/src/desktopTest/kotlin/io/github/nakulov/strata/sample/session/main/view/SessionViewSpec.kt` — заглушка стека вместо держателя
- Изменить: `sample/session/src/desktopTest/kotlin/io/github/nakulov/strata/sample/session/main/view/SessionViewSpecData.kt` — заглушка `makeStackSlot()` и её текст
- Создать: `docs/project/testing.md` — отступления спек проекта от банка (TEST-1: заглушка composable-области)
- Изменить: `docs/project/README.md:9` — строка таблицы для спек Kotlin → `testing.md`

## Прогресс
- `[x]` — сразу после завершения; ➕ — новая задача (только с согласия пользователя); ⚠️ — проблема или блокер.
- Отклонение от объёма — обнови план. Всё — не молча: сообщай пользователю.
- План синхронен с фактической работой.

## Обзор решения
- Подход и архитектура: из груминга — маршрут читает `ItemListScreen`, во View — функция номера; для Activity — вариант В, `StackSlot` вместо `NavigationHolder` в `createView`.
- Решения:
  - функция `@Composable () -> Int?`, а не значение в `ViewState` — копия в state врёт после «назад» (груминг #145), источник подсветки — дерево навигации;
  - `StackSlot` — `fun interface` в `commonMain` `strata-screen`, пакет `view`: его получает View, а `SessionView` лежит в `commonMain`; `fun interface` даёт заглушку в спеке одной строкой;
  - `createSceneStrategies()` — `@Composable protected open fun`: стратегии создаются через `remember…`, вызов идёт внутри композиции хоста; имя с `create…` по KT-NAME-9 (в журнале груминга — рабочее `sceneStrategies()`, изменено при плане после ревью);
  - `transitions` — `protected open val`, по умолчанию `StrataTransitions.default`, как у `StrataNavHost`;
  - PR 2 сначала переводит View на `StackSlot` с временной обёрткой в Activity (задачи 4–5), затем переносит сборку слота в `StrataActivity` (задача 6): каждый коммит собирается, а несовместимая правка API — отдельной задачей.
- Как вписывается в систему: SCREEN-7 расширяется с пакетов на типы навигации; `ContainerScope` для контейнера и `StackSlot` для Activity — одна форма «хост даёт область, View решает, где она стоит».
- Обратная совместимость: не нужна — библиотека до `1.0`, наследники `StrataActivity` в проекте только `PaymentActivity` и `MainActivity`; несовместимость фиксирует дамп API.
- Отступление от банка: заглушка `StackSlot` в данных спек — ручная реализация, а не `mockk` (KT-KIT-3): содержимое composable-области мок не нарисует, а спеке нужно видеть, где стоит стек; согласовано на груминге («Тестирование»). Проект называет отступление правилом TEST-1 в новом `docs/project/testing.md` (задача 4, после ревью плана), комментарий у `makeStackSlot()` ссылается на него.
- Исключение SCREEN-7 для оболочки контейнера (после ревью плана): View оболочки уже получает вкладки маршрутами из `ContainerScope` (`sample/tabs/.../shell/view/TabsPanel.kt:23-26`, `TabsActions.kt:8`, `model/TabsViewState.kt:8`); без названного исключения правило стало бы ложным для двух сэмплов. Это не отклонённое «исключение для View экрана»: маршруты оболочке даёт библиотека, а не соседний экран.
- Запасной: SAM-лямбда `StackSlot { modifier -> … }` не компилируется (composable-метод в `fun interface`) — переходим на `object : StackSlot { @Composable override fun Content(modifier: Modifier) { … } }` в тех же местах; сигнатура `StackSlot` не меняется.
- Отклонено:
  - исключение для View в SCREEN-7 — View зависит от навигации, за исключение зацепятся другие экраны;
  - отдельная задача для Activity (вариант А) — в сэмплах остались бы два способа рисовать вложенный стек;
  - слот из Activity без правки API (вариант Б) — обходит API, который сам выдаёт `holder`;
  - базовый класс `StrataActivityView.Content(stack, state, actions)` — второй двойник со своей связкой `Render`;
  - Activity рисует стек сама, View — только панель — View теряет раскладку (`SessionView.kt:44-45` кладёт стек в `Box` с наложением).

## Технические детали
- Структуры данных и изменения: новый `StackSlot`; `StrataActivity.createView(stack: StackSlot)`; новые `protected open` члены `createSceneStrategies()` и `transitions`; `ItemListView(openItemIdSupplier)`, `PaymentView(stack)`, `SessionView(stack)`.
- Параметры и форматы: `openItemIdSupplier` возвращает номер открытого элемента или `null` — подсветки нет (вне хоста `LocalRoutesAbove` — пустой список).
- Поток обработки:
  - список: `ItemListScreen` → `ItemListView(openItemIdSupplier = { LocalRoutesAbove… ?.id })` → `Content` вызывает функцию → `ItemRows(openItemId)`;
  - Activity: `onCreate` → `holder` → `StackSlot { modifier -> StrataNavHost(holder, modifier, createSceneStrategies(), transitions) }` → `createView(stack)` в каждом `onCreate` → View вызывает `stack.Content(modifier)` там, где стек.

## Состав работ
**Шаги реализации** (в этой кодовой базе):
- PR 1: View списка не знает о маршрутах
  - [x] Задача 1: номер открытого элемента читает экран
  - [x] Задача 2: SCREEN-7 и README навигации без исключения для View
  - [x] Приёмка
- PR 2: View Activity рисует стек через `StackSlot`
  - [x] Задача 3: область стека `StackSlot`
  - [x] Задача 4: View оплаты рисует стек через `StackSlot`
  - [ ] Задача 5: View сессии рисует стек через `StackSlot`
  - [ ] Задача 6: `StrataActivity` собирает стек и отдаёт его View
  - [ ] Приёмка

**После завершения** (внешнее, без чекбоксов):
- Ручная проверка на десктопе и эмуляторе — раздел «После завершения».

## PR 1: View списка не знает о маршрутах
**Объём:** `sample/list-detail/.../list/ItemListScreen.kt`, `.../list/view/ItemListView.kt`, `ItemListViewSpec.kt`, `ItemListViewSpecData.kt` — подсветка через экран; `docs/project/screen-layout.md`, `strata-navigation/README.md` — правило без исключения; ≈ 6 файлов

### Задача 1: номер открытого элемента читает экран
- Изменить: `sample/list-detail/src/commonMain/kotlin/io/github/nakulov/strata/sample/list/detail/list/view/ItemListView.kt:26,35` — получает функцию номера
- Изменить: `sample/list-detail/src/commonMain/kotlin/io/github/nakulov/strata/sample/list/detail/list/ItemListScreen.kt:22` — читает `LocalRoutesAbove`
- Изменить: `sample/list-detail/src/desktopTest/kotlin/io/github/nakulov/strata/sample/list/detail/list/view/ItemListViewSpec.kt` — подсветка по номеру
- Изменить: `sample/list-detail/src/desktopTest/kotlin/io/github/nakulov/strata/sample/list/detail/list/view/ItemListViewSpecData.kt` — данные второй строки

Рефакторинг с новым параметром — как новый код: спека под новую сигнатуру не компилируется на старом коде.

- [x] 1. Тест: прежний случай прокрутки под новую сигнатуру; «открыт второй элемент» — выбрана ровно строка 2; «открытого элемента нет» — выбранных строк нет.

  `ItemListViewSpecData.kt` — целиком:
  ```kotlin
  package io.github.nakulov.strata.sample.list.detail.list.view

  import io.github.nakulov.strata.sample.list.detail.api.model.ItemFilter
  import io.github.nakulov.strata.sample.list.detail.list.view.model.ItemListViewState

  // Размер низкого окна из бага: шапка и пять элементов в него не помещаются.
  const val LOW_WINDOW_WIDTH = 614
  const val LOW_WINDOW_HEIGHT = 280
  const val LAST_ITEM_TEXT = "Открыть элемент 5"
  const val SECOND_ROW_TEXT = "Открыть элемент 2"
  const val SECOND_ITEM = 2
  const val THIRD_ITEM = 3
  const val FOURTH_ITEM = 4
  const val FIFTH_ITEM = 5

  internal fun makeFiveItemsViewState(): ItemListViewState {
      return ItemListViewState(
          title = "Первый список",
          items = listOf(
              1,
              SECOND_ITEM,
              THIRD_ITEM,
              FOURTH_ITEM,
              FIFTH_ITEM,
          ),
          filter = ItemFilter.All,
      )
  }
  ```

  `ItemListViewSpec.kt` — целиком:
  ```kotlin
  package io.github.nakulov.strata.sample.list.detail.list.view

  import androidx.compose.foundation.layout.Box
  import androidx.compose.foundation.layout.size
  import androidx.compose.ui.Modifier
  import androidx.compose.ui.test.ExperimentalTestApi
  import androidx.compose.ui.test.assertCountEquals
  import androidx.compose.ui.test.assertTextEquals
  import androidx.compose.ui.test.isSelected
  import androidx.compose.ui.test.onNodeWithText
  import androidx.compose.ui.test.performClick
  import androidx.compose.ui.test.performScrollTo
  import androidx.compose.ui.test.runComposeUiTest
  import androidx.compose.ui.unit.dp
  import io.github.nakulov.kotestkit.then
  import io.github.nakulov.kotestkit.`when`
  import io.kotest.core.spec.IsolationMode
  import io.kotest.core.spec.style.BehaviorSpec
  import io.mockk.mockk
  import io.mockk.verifySequence

  @OptIn(ExperimentalTestApi::class)
  class ItemListViewSpec : BehaviorSpec({
      isolationMode = IsolationMode.InstancePerRoot

      val actions = mockk<ItemListActions>(relaxUnitFun = true)

      given(name = "пять элементов в низком окне") {
          val view = ItemListView(openItemIdSupplier = { null })
          `when` {
              runComposeUiTest {
                  setContent {
                      Box(modifier = Modifier.size(width = LOW_WINDOW_WIDTH.dp, height = LOW_WINDOW_HEIGHT.dp)) {
                          view.Content(state = makeFiveItemsViewState(), actions = actions)
                      }
                  }
                  onNodeWithText(LAST_ITEM_TEXT).performScrollTo()
                      .performClick()
                  waitForIdle()
                  then {
                      verifySequence { actions.openItem(id = FIFTH_ITEM) }
                  }
              }
          }
      }

      given(name = "открыт второй элемент") {
          val view = ItemListView(openItemIdSupplier = { SECOND_ITEM })
          `when` {
              runComposeUiTest {
                  setContent { view.Content(state = makeFiveItemsViewState(), actions = actions) }
                  waitForIdle()
                  then {
                      // onNode падает, если выбранных строк больше одной.
                      onNode(isSelected()).assertTextEquals(SECOND_ROW_TEXT)
                  }
              }
          }
      }

      given(name = "открытого элемента нет") {
          val view = ItemListView(openItemIdSupplier = { null })
          `when` {
              runComposeUiTest {
                  setContent { view.Content(state = makeFiveItemsViewState(), actions = actions) }
                  waitForIdle()
                  then {
                      onAllNodes(isSelected()).assertCountEquals(expectedSize = 0)
                  }
              }
          }
      }
  })
  ```
- [x] 2. Минимальный код: View получает функцию номера, экран читает маршруты.

  `ItemListView.kt` — целиком:
  ```kotlin
  package io.github.nakulov.strata.sample.list.detail.list.view

  import androidx.compose.foundation.background
  import androidx.compose.foundation.clickable
  import androidx.compose.foundation.layout.Column
  import androidx.compose.foundation.layout.fillMaxSize
  import androidx.compose.foundation.layout.padding
  import androidx.compose.foundation.rememberScrollState
  import androidx.compose.foundation.text.BasicText
  import androidx.compose.foundation.verticalScroll
  import androidx.compose.runtime.Composable
  import androidx.compose.ui.Modifier
  import androidx.compose.ui.graphics.Color
  import androidx.compose.ui.unit.dp
  import io.github.nakulov.strata.sample.list.detail.filter.view.getFilterTitle
  import io.github.nakulov.strata.sample.list.detail.list.view.model.ItemListViewState
  import io.github.nakulov.strata.screen.news.NoEvents
  import io.github.nakulov.strata.screen.view.StrataView

  private const val FILTER_PREFIX = "Фильтр: "
  private const val OPEN_FILTER = "Выбрать фильтр"

  // Номер открытого элемента даёт экран: маршруты до View не доходят (SCREEN-7).
  internal class ItemListView(
      private val openItemIdSupplier: @Composable () -> Int?,
  ) : StrataView<ItemListViewState, NoEvents, ItemListActions>() {

      companion object {

          internal const val ITEM_PADDING = 16
      }

      @Composable
      override fun Content(state: ItemListViewState, actions: ItemListActions) {
          Column(
              modifier = Modifier.fillMaxSize()
                  .background(Color.White)
                  .verticalScroll(rememberScrollState()),
          ) {
              BasicText(text = state.title, modifier = Modifier.padding(all = ITEM_PADDING.dp))
              BasicText(
                  text = FILTER_PREFIX + getFilterTitle(state.filter),
                  modifier = Modifier.padding(all = ITEM_PADDING.dp),
              )
              BasicText(
                  text = OPEN_FILTER,
                  modifier = Modifier.clickable { actions.openFilter() }
                      .padding(all = ITEM_PADDING.dp),
              )
              ItemRows(
                  items = state.items,
                  openItemId = openItemIdSupplier(),
                  itemConsumer = { id -> actions.openItem(id) },
              )
          }
      }
  }
  ```

  `ItemListScreen.kt` — целиком:
  ```kotlin
  package io.github.nakulov.strata.sample.list.detail.list

  import io.github.nakulov.strata.navigation.holder.Navigator
  import io.github.nakulov.strata.navigation.host.LocalRoutesAbove
  import io.github.nakulov.strata.sample.list.detail.detail.router.ItemDetailRoute
  import io.github.nakulov.strata.sample.list.detail.list.feature.list.ItemListFeature
  import io.github.nakulov.strata.sample.list.detail.list.router.ItemListRoute
  import io.github.nakulov.strata.sample.list.detail.list.router.ItemListRouter
  import io.github.nakulov.strata.sample.list.detail.list.view.ItemListActions
  import io.github.nakulov.strata.sample.list.detail.list.view.ItemListView
  import io.github.nakulov.strata.sample.list.detail.list.view.model.ItemListViewState
  import io.github.nakulov.strata.sample.list.detail.list.viewmodel.ItemListViewModel
  import io.github.nakulov.strata.screen.host.StrataScreen
  import io.github.nakulov.strata.screen.log.StrataScreenLogger
  import io.github.nakulov.strata.screen.news.NoEvents
  import io.github.nakulov.strata.screen.view.StrataView

  internal class ItemListScreen(
      private val route: ItemListRoute,
  ) : StrataScreen<ItemListViewState, NoEvents, ItemListActions, ItemListRouter, ItemListViewModel>(
      viewModelClass = ItemListViewModel::class,
  ) {

      // Подсветка — из дерева: верна после «назад» и когда над элементом открыты настройки.
      override val view: StrataView<ItemListViewState, NoEvents, ItemListActions> = ItemListView(
          openItemIdSupplier = {
              LocalRoutesAbove.current
                  .filterIsInstance<ItemDetailRoute>()
                  .firstOrNull()
                  ?.id
          },
      )

      override fun createViewModel(): ItemListViewModel {
          return ItemListViewModel(ItemListFeature(route.title))
      }

      override fun createRouter(navigator: Navigator, logger: StrataScreenLogger): ItemListRouter {
          return ItemListRouter(navigator, logger)
      }
  }
  ```
- [x] 3. Запустить `./gradlew :sample:list-detail:desktopTest --tests '*ItemListViewSpec*'` — `BUILD SUCCESSFUL`
- [x] 4. Запустить `./gradlew :sample:list-detail:check` — `BUILD SUCCESSFUL`; `ListDetailScreensSpec` (подсветка через хост) проходит без изменений
- [x] 5. Коммит — тест и код вместе: «Номер открытого элемента списка читает экран, а не View»

### Задача 2: SCREEN-7 и README навигации без исключения для View
- Изменить: `docs/project/screen-layout.md:114` — уточнение SCREEN-7 про `Route`
- Изменить: `strata-navigation/README.md:208-217` — подсветку читает экран

Тест: не применим — правка документации без логики; проверки языка — тоже не применимы.

- [x] 1. `docs/project/screen-layout.md` — после строки `Пакет может пропустить соседа, но не зависеть от того, кто левее. Экраны одного модуля тоже не образуют цикл.` добавить:
  ```markdown
  - `Route`, в том числе соседнего экрана, до View не доходит. Что View нужно из навигации, читает `Screen` и передаёт готовым значением: номер открытого элемента — функцией `@Composable () -> Int?`.
  - Исключение — View оболочки контейнера (`StrataContainerView`): вкладки и активную вкладку она получает маршрутами из `ContainerScope` и по ним подписывает и переключает вкладки.
  ```
- [x] 2. `strata-navigation/README.md` — заменить абзацы от `Открытый элемент список подсвечивает по \`LocalRoutesAbove\`` до `Вне хоста (превью, тест экрана) — пустой список.` включительно на:
  ````markdown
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
  вкладки и активную вкладку ей даёт `ContainerScope`.
  ````
- [x] 3. Запустить `grep -n "то же осознанное исключение" strata-navigation/README.md` — вывода нет, код выхода 1
- [x] 4. Коммит: «SCREEN-7 и README навигации: маршрут до View не доходит»

### Приёмка
- [x] Запустить `./gradlew build` — `BUILD SUCCESSFUL`
- [x] Запустить `! grep -rq "io.github.nakulov.strata.navigation" sample/list-detail/src/commonMain/kotlin/io/github/nakulov/strata/sample/list/detail/list/view` — код выхода 0
- [x] Запустить `! grep -rqE "LocalRoutesAbove|Route\b" sample/list-detail/src/commonMain/kotlin/io/github/nakulov/strata/sample/list/detail/list/view` — код выхода 0
- [x] Что даёт этот PR — проверено: View списка не импортирует навигацию, подсветку даёт экран
- [x] Крайние случаи обработаны: открытого элемента нет и вне хоста — `null`, подсветки нет; над деталью открыты настройки — `LocalRoutesAbove` содержит деталь, подсветка остаётся (`ListDetailScreensSpec`)
- [x] Документация: SCREEN-7, `strata-navigation/README.md` — обновлены в задаче 2

## PR 2: View Activity рисует стек через `StackSlot`
**Объём:** `strata-screen` — `StackSlot.kt`, `StrataActivity.kt`, два дампа `.api`, `README.md`; `sample/payment` — `PaymentActivity.kt`, `PaymentView.kt`, `PaymentViewSpec.kt`, `PaymentViewSpecData.kt`; `sample/session` — `SessionView.kt`, `SessionViewSpec.kt`, `SessionViewSpecData.kt`; `sample/app-android` — `MainActivity.kt`; `docs/project/screen-layout.md`, `docs/project/testing.md`, `docs/project/README.md`; ≈ 16 файлов

PR 2 идёт после слияния PR 1: задача 6 дописывает SCREEN-7 под строкой, которую добавляет задача 2.

### Задача 3: область стека `StackSlot`
- Создать: `strata-screen/src/commonMain/kotlin/io/github/nakulov/strata/screen/view/StackSlot.kt` — область стека для View Activity
- Изменить: `strata-screen/api/android/strata-screen.api`, `strata-screen/api/desktop/strata-screen.api` — порождённый дамп

Тест: не применим — `fun interface` без логики; SAM-заглушку `StackSlot { … }` компилируют и рисуют спеки задач 4–5.

- [x] 1. Создать `StackSlot.kt`:
  ```kotlin
  package io.github.nakulov.strata.screen.view

  import androidx.compose.runtime.Composable
  import androidx.compose.ui.Modifier

  /**
   * Область, в которой View Activity рисует стек экранов. Её создаёт `StrataActivity` и передаёт в `createView`.
   *
   * ### Как работает
   * Внутри — хост навигации Activity с её экранами, способами показа и анимациями. View не знает о навигации. Она
   * решает только, где в раскладке стоит стек.
   */
  public fun interface StackSlot {

      /**
       * Рисует стек экранов. View вызывает его один раз там, где должен быть стек.
       *
       * @param modifier размер и место стека в раскладке View
       */
      @Composable
      public fun Content(modifier: Modifier)
  }
  ```
- [x] 2. Запустить `./gradlew :strata-screen:updateLegacyAbi` — `BUILD SUCCESSFUL`; в обоих дампах появился класс `io/github/nakulov/strata/screen/view/StackSlot`
- [x] 3. Запустить `./gradlew :strata-screen:check` — `BUILD SUCCESSFUL`
- [x] 4. Коммит — код и дампы вместе: «Область стека StackSlot для View Activity»

### Задача 4: View оплаты рисует стек через `StackSlot`
- Изменить: `sample/payment/src/commonMain/kotlin/io/github/nakulov/strata/sample/payment/main/view/PaymentView.kt:27,43` — `StackSlot` вместо `NavigationHolder`
- Изменить: `sample/payment/src/androidMain/kotlin/io/github/nakulov/strata/sample/payment/main/PaymentActivity.kt:41` — временно оборачивает `holder` в `StackSlot` (до задачи 6)
- Изменить: `sample/payment/src/desktopTest/kotlin/io/github/nakulov/strata/sample/payment/main/view/PaymentViewSpec.kt` — заглушка стека
- Изменить: `sample/payment/src/desktopTest/kotlin/io/github/nakulov/strata/sample/payment/main/view/PaymentViewSpecData.kt` — `makeStackSlot()`, `STACK_TEXT`
- Создать: `docs/project/testing.md` — правило TEST-1
- Изменить: `docs/project/README.md:9` — строка для спек Kotlin

Рефакторинг — как новый код: спека под новую сигнатуру с прежними проверками; текст экрана подтверждения заменяет текст заглушки. Правило TEST-1 — в этой задаче: здесь появляется первая заглушка, которую оно разрешает.

- [x] 0. Правило проекта для заглушки.

  `docs/project/testing.md` — создать:
  ```markdown
  # Спеки — TEST

  Дополняет `KT-KIT` и `KT-TEST` банка: отступления спек проекта.

  ### TEST-1. Composable-область в спеке View — своя реализация `fun interface`, а не мок
  Отступление от `KT-KIT-3` банка (подмена зависимости — только `mockk`).
  Почему: содержимое composable-области мок `mockk` не нарисует, а спеке View нужно видеть, где область стоит в раскладке.
  Проверка: ревью
  - Заглушка — функция `make…` в `<Имя>SpecData.kt`, она рисует текст-константу: `StackSlot { modifier -> BasicText(text = STACK_TEXT, modifier = modifier) }`.
  - Спека проверяет, что текст заглушки виден рядом с остальной View. Вызовы области не проверяются.
  ```

  `docs/project/README.md` — после строки `| пишешь или правишь публичный API модуля \`strata-*\` | [kdoc.md](kdoc.md) | \`./gradlew :<модуль>:check\` — до коммита |` добавить:
  ```markdown
  | пишешь или правишь спеку Kotlin | [testing.md](testing.md) | — |
  ```
- [x] 1. Тест под новую сигнатуру.

  `PaymentViewSpecData.kt` — целиком:
  ```kotlin
  package io.github.nakulov.strata.sample.payment.main.view

  import androidx.compose.foundation.text.BasicText
  import io.github.nakulov.strata.screen.view.StackSlot

  const val ORDER_TEXT = "Заказ №7"
  const val PAY_TEXT = "Оплатить"
  const val CANCEL_TEXT = "Отменить"
  const val STACK_TEXT = "Стек оплаты"

  // Своя реализация вместо мока — TEST-1: содержимое composable-области мок не нарисует.
  fun makeStackSlot(): StackSlot {
      return StackSlot { modifier -> BasicText(text = STACK_TEXT, modifier = modifier) }
  }
  ```

  `PaymentViewSpec.kt` — целиком:
  ```kotlin
  package io.github.nakulov.strata.sample.payment.main.view

  import androidx.compose.ui.test.ExperimentalTestApi
  import androidx.compose.ui.test.onNodeWithText
  import androidx.compose.ui.test.performClick
  import androidx.compose.ui.test.runComposeUiTest
  import io.github.nakulov.kotestkit.then
  import io.github.nakulov.kotestkit.`when`
  import io.github.nakulov.strata.sample.payment.main.view.model.PaymentViewState
  import io.kotest.core.spec.IsolationMode
  import io.kotest.core.spec.style.BehaviorSpec
  import io.mockk.excludeRecords
  import io.mockk.mockk
  import io.mockk.verifySequence

  @OptIn(ExperimentalTestApi::class)
  class PaymentViewSpec : BehaviorSpec({
      isolationMode = IsolationMode.InstancePerRoot

      val actions = mockk<PaymentActions>(relaxUnitFun = true)
      // Действия — параметр composable: Compose сравнивает их equals, это не вызов действия.
      excludeRecords { actions.equals(any()) }
      val view = PaymentView(makeStackSlot())

      given(name = "заказ показан, нажато «Оплатить»") {
          `when` {
              runComposeUiTest {
                  setContent { view.Content(PaymentViewState(orderId = 7L), actions) }
                  onNodeWithText(PAY_TEXT).performClick()
                  waitForIdle()
                  then {
                      onNodeWithText(ORDER_TEXT).assertExists()
                      onNodeWithText(STACK_TEXT).assertExists()
                      verifySequence { actions.pay() }
                  }
              }
          }
      }

      given(name = "нажато «Отменить»") {
          `when` {
              runComposeUiTest {
                  setContent { view.Content(PaymentViewState(orderId = 7L), actions) }
                  onNodeWithText(CANCEL_TEXT).performClick()
                  waitForIdle()
                  then {
                      verifySequence { actions.cancel() }
                  }
              }
          }
      }
  })
  ```
  `Dispatchers.setMain` уходит: он был нужен экрану подтверждения из настоящего стека, заглушка `Main` не требует. Упал на `Module with the Main dispatcher is missing` — вернуть `Dispatchers.setMain(UnconfinedTestDispatcher())` и `afterSpec { Dispatchers.resetMain() }` с прежними импортами и комментарием «Main нужен StrataView и viewModelScope; на десктопе его нет — подмена до теста.».
- [x] 2. Минимальный код.

  `PaymentView.kt` — целиком:
  ```kotlin
  package io.github.nakulov.strata.sample.payment.main.view

  import androidx.compose.foundation.background
  import androidx.compose.foundation.clickable
  import androidx.compose.foundation.layout.Arrangement
  import androidx.compose.foundation.layout.Column
  import androidx.compose.foundation.layout.Row
  import androidx.compose.foundation.layout.fillMaxSize
  import androidx.compose.foundation.layout.padding
  import androidx.compose.foundation.text.BasicText
  import androidx.compose.runtime.Composable
  import androidx.compose.ui.Modifier
  import androidx.compose.ui.graphics.Color
  import androidx.compose.ui.unit.dp
  import io.github.nakulov.strata.sample.payment.main.view.model.PaymentViewState
  import io.github.nakulov.strata.screen.news.NoEvents
  import io.github.nakulov.strata.screen.view.StackSlot
  import io.github.nakulov.strata.screen.view.StrataView

  private const val BAR_PADDING = 8
  private const val ORDER_PREFIX = "Заказ №"
  private const val PAY = "Оплатить"
  private const val CANCEL = "Отменить"

  // View Activity оплаты: панель заказа, свой стек под ней.
  internal class PaymentView(
      private val stack: StackSlot,
  ) : StrataView<PaymentViewState, NoEvents, PaymentActions>() {

      @Composable
      override fun Content(state: PaymentViewState, actions: PaymentActions) {
          Column(modifier = Modifier.fillMaxSize()) {
              Row(
                  modifier = Modifier.background(Color.LightGray)
                      .padding(all = BAR_PADDING.dp),
                  horizontalArrangement = Arrangement.spacedBy(BAR_PADDING.dp),
              ) {
                  BasicText(text = ORDER_PREFIX + state.orderId)
                  BasicText(text = PAY, modifier = Modifier.clickable { actions.pay() })
                  BasicText(text = CANCEL, modifier = Modifier.clickable { actions.cancel() })
              }
              stack.Content(modifier = Modifier.weight(weight = 1f))
          }
      }
  }
  ```

  `PaymentActivity.kt` — заменить `createView` и добавить импорты `io.github.nakulov.strata.navigation.host.StrataNavHost`, `io.github.nakulov.strata.screen.view.StackSlot`:
  ```kotlin
      override fun createView(holder: NavigationHolder): StrataView<PaymentViewState, NoEvents, PaymentActions> {
          return PaymentView(StackSlot { modifier -> StrataNavHost(holder, modifier) })
      }
  ```
- [x] 3. Запустить `./gradlew :sample:payment:desktopTest --tests '*PaymentViewSpec*'` — `BUILD SUCCESSFUL`
- [x] 4. Запустить `./gradlew :sample:payment:check` — `BUILD SUCCESSFUL`; `PaymentScreensSpec` проходит без изменений, `androidMain` с `PaymentActivity` компилируется
- [x] 5. Коммит — тест, код и правило TEST-1 вместе: «View оплаты рисует стек через StackSlot»

### Задача 5: View сессии рисует стек через `StackSlot`
- Изменить: `sample/session/src/commonMain/kotlin/io/github/nakulov/strata/sample/session/main/view/SessionView.kt:37-51` — `StackSlot` вместо `holder` и `sceneStrategiesSupplier`
- Изменить: `sample/app-android/src/main/kotlin/io/github/nakulov/strata/sample/app/android/session/MainActivity.kt:55` — временно собирает `StackSlot` со стратегиями (до задачи 6)
- Изменить: `sample/session/src/desktopTest/kotlin/io/github/nakulov/strata/sample/session/main/view/SessionViewSpec.kt` — заглушка стека
- Изменить: `sample/session/src/desktopTest/kotlin/io/github/nakulov/strata/sample/session/main/view/SessionViewSpecData.kt` — `makeStackSlot()`, `STACK_TEXT` вместо `LOGIN_TITLE_TEXT`

Рефакторинг — как новый код, как в задаче 4.

- [ ] 1. Тест под новую сигнатуру.

  `SessionViewSpecData.kt` — целиком:
  ```kotlin
  package io.github.nakulov.strata.sample.session.main.view

  import androidx.compose.foundation.text.BasicText
  import io.github.nakulov.strata.sample.session.main.view.model.SessionViewState
  import io.github.nakulov.strata.screen.view.StackSlot

  const val SIGN_IN_TEXT = "Войти"
  const val SIGN_OUT_TEXT = "Выйти"
  const val SHOW_ERROR_TEXT = "Показать ошибку"
  const val PAY_TEXT = "Оплатить заказ"
  const val DISMISS_ERROR_TEXT = "Закрыть"
  const val CREATED_ENTRY = "onCreate"
  const val ERROR_TEXT = "Сбой"
  const val STACK_TEXT = "Стек сессии"

  fun makeSignedOutViewState(): SessionViewState {
      return SessionViewState(isSignedIn = false, history = listOf(CREATED_ENTRY))
  }

  fun makeSignedInViewState(): SessionViewState {
      return SessionViewState(isSignedIn = true, history = emptyList())
  }

  fun makeErrorViewState(): SessionViewState {
      return SessionViewState(
          isSignedIn = false,
          history = emptyList(),
          error = ERROR_TEXT,
      )
  }

  // Своя реализация вместо мока — TEST-1: содержимое composable-области мок не нарисует.
  fun makeStackSlot(): StackSlot {
      return StackSlot { modifier -> BasicText(text = STACK_TEXT, modifier = modifier) }
  }
  ```

  `SessionViewSpec.kt` — заменить шапку спеки (строки 1–48) на:
  ```kotlin
  package io.github.nakulov.strata.sample.session.main.view

  import androidx.compose.ui.geometry.Offset
  import androidx.compose.ui.test.ExperimentalTestApi
  import androidx.compose.ui.test.click
  import androidx.compose.ui.test.onNodeWithText
  import androidx.compose.ui.test.onRoot
  import androidx.compose.ui.test.performClick
  import androidx.compose.ui.test.performTouchInput
  import androidx.compose.ui.test.runComposeUiTest
  import io.github.nakulov.kotestkit.then
  import io.github.nakulov.kotestkit.`when`
  import io.kotest.core.spec.IsolationMode
  import io.kotest.core.spec.style.BehaviorSpec
  import io.mockk.excludeRecords
  import io.mockk.mockk
  import io.mockk.verify
  import io.mockk.verifySequence

  @OptIn(ExperimentalTestApi::class)
  class SessionViewSpec : BehaviorSpec({
      isolationMode = IsolationMode.InstancePerRoot

      val actions = mockk<SessionActions>(relaxUnitFun = true)
      // Действия — параметр composable: Compose сравнивает их equals, это не вызов действия.
      excludeRecords { actions.equals(any()) }
      val view = SessionView(makeStackSlot())
  ```
  и в случаях «вход не выполнен, нажато «Войти»» (строка 59) и «попап ошибки закрыт кнопкой» (строка 106) заменить `onNodeWithText(LOGIN_TITLE_TEXT).assertExists()` на `onNodeWithText(STACK_TEXT).assertExists()`. Остальные случаи не меняются. `Dispatchers.setMain` уходит, как в задаче 4; упал на `Module with the Main dispatcher is missing` — вернуть с прежним комментарием «Main нужен экрану входа под панелью; на десктопе его нет — подмена до теста, как в CounterScreenSpec.».
- [ ] 2. Минимальный код.

  `SessionView.kt` — заменить строки 1–55 (импорты, комментарий, объявление класса и `Content`) на:
  ```kotlin
  package io.github.nakulov.strata.sample.session.main.view

  import androidx.compose.foundation.background
  import androidx.compose.foundation.clickable
  import androidx.compose.foundation.layout.Arrangement
  import androidx.compose.foundation.layout.Box
  import androidx.compose.foundation.layout.Column
  import androidx.compose.foundation.layout.Row
  import androidx.compose.foundation.layout.fillMaxSize
  import androidx.compose.foundation.layout.padding
  import androidx.compose.foundation.text.BasicText
  import androidx.compose.runtime.Composable
  import androidx.compose.ui.Alignment
  import androidx.compose.ui.Modifier
  import androidx.compose.ui.graphics.Color
  import androidx.compose.ui.unit.dp
  import io.github.nakulov.strata.sample.session.main.view.model.SessionViewState
  import io.github.nakulov.strata.screen.news.NoEvents
  import io.github.nakulov.strata.screen.view.StackSlot
  import io.github.nakulov.strata.screen.view.StrataView

  private const val BAR_PADDING = 8
  private const val POPUP_PADDING = 24
  private const val SCRIM_ALPHA = 0.5f
  private const val SIGN_IN = "Войти"
  private const val SIGN_OUT = "Выйти"
  private const val SHOW_ERROR = "Показать ошибку"
  private const val PAY = "Оплатить заказ"
  private const val DISMISS_ERROR = "Закрыть"

  // View Activity: панель сессии и журнал, стек под ними, попап ошибки поверх всего. Попап — не запись стека:
  // экраны под ним видны и onHidden не получают; касание вне попапа закрывает его. Способы показа стека задаёт
  // Activity приложения: они нужны её экранам, а не сессии.
  class SessionView(
      private val stack: StackSlot,
  ) : StrataView<SessionViewState, NoEvents, SessionActions>() {

      @Composable
      override fun Content(state: SessionViewState, actions: SessionActions) {
          Box(modifier = Modifier.fillMaxSize()) {
              Column(modifier = Modifier.fillMaxSize()) {
                  SessionBar(state, actions)
                  stack.Content(modifier = Modifier.weight(weight = 1f))
              }
              state.error?.let { message -> ErrorPopup(message, actions) }
          }
      }
  ```
  `SessionBar` и `ErrorPopup` (строки 57–95) не меняются.

  `MainActivity.kt` — заменить `createView` и добавить импорты `io.github.nakulov.strata.navigation.host.StrataNavHost`, `io.github.nakulov.strata.screen.view.StackSlot`:
  ```kotlin
      override fun createView(holder: NavigationHolder): StrataView<SessionViewState, NoEvents, SessionActions> {
          return SessionView(
              StackSlot { modifier ->
                  StrataNavHost(
                      holder,
                      modifier = modifier,
                      sceneStrategies = listOf(rememberListDetailStrategy(), rememberBottomSheetStrategy()),
                  )
              },
          )
      }
  ```
- [ ] 3. Запустить `./gradlew :sample:session:desktopTest --tests '*SessionViewSpec*'` — `BUILD SUCCESSFUL`
- [ ] 4. Запустить `./gradlew :sample:session:check :sample:app-android:compileDebugKotlin` — `BUILD SUCCESSFUL`; `SessionScreensSpec` проходит без изменений
- [ ] 5. Коммит — тест и код вместе: «View сессии рисует стек через StackSlot»

### Задача 6: `StrataActivity` собирает стек и отдаёт его View
- Изменить: `strata-screen/src/androidMain/kotlin/io/github/nakulov/strata/screen/host/StrataActivity.kt:25-58,83,120,136` — `createView(stack)`, `createSceneStrategies()`, `transitions`, сборка `StackSlot`, KDoc и пример
- Изменить: `strata-screen/api/android/strata-screen.api` — порождённый дамп
- Изменить: `sample/payment/src/androidMain/kotlin/io/github/nakulov/strata/sample/payment/main/PaymentActivity.kt` — `createView(stack)` без обёртки
- Изменить: `sample/app-android/src/main/kotlin/io/github/nakulov/strata/sample/app/android/session/MainActivity.kt` — `createSceneStrategies()`, `createView(stack)`
- Изменить: `strata-screen/README.md:276-302` — раздел «Activity»
- Изменить: `docs/project/screen-layout.md` — SCREEN-7 про `NavigationHolder`

Тест: не применим — автотеста на `StrataActivity` нет (ограничение плана); сборку проверяют `check` модулей и компиляция `app-android`, поведение — ручная проверка из «После завершения».

- [ ] 1. `StrataActivity.kt`:
  - импорты добавить: `androidx.compose.runtime.Composable`, `androidx.navigation3.scene.SceneStrategy`, `io.github.nakulov.strata.navigation.host.StrataNavHost`, `io.github.nakulov.strata.navigation.host.StrataTransitions`, `io.github.nakulov.strata.screen.view.StackSlot`;
  - в KDoc класса раздел «Как работает» — заменить строку `Всё связано до первой отрисовки, поэтому News работают сразу. Стек экранов View рисует сама через \`StrataNavHost\`.` на:
    ```kotlin
     * Всё связано до первой отрисовки, поэтому News работают сразу. Стек экранов собирает база из [screens],
     * [createSceneStrategies] и [transitions]. View получает его областью [StackSlot] и решает, где он стоит.
    ```
  - в примере KDoc класса заменить строку `*     override fun createView(holder: NavigationHolder): MainView = MainView(holder)` на `*     override fun createView(stack: StackSlot): MainView = MainView(stack)`;
  - после `protected abstract val startRoute: Route` добавить:
    ```kotlin

        /**
         * Анимации переходов стека Activity. По умолчанию — растворение.
         */
        protected open val transitions: StrataTransitions = StrataTransitions.default
    ```
  - заменить `createView` с KDoc:
    ```kotlin
        /**
         * Создаёт View. Вызывается в каждом `onCreate`, в том числе после поворота.
         *
         * @param stack стек экранов Activity; View вызывает `stack.Content` один раз там, где должен быть стек
         * @return новая View
         */
        protected abstract fun createView(stack: StackSlot): StrataView<STATE, EVENT, ACTIONS>
    ```
  - в `onCreate` заменить `val view = createView(holder)` на `val view = createView(createStackSlot(holder))`;
  - после `onActivityCreated` добавить:
    ```kotlin

        /**
         * Свои способы показа экранов стека по порядку проверки, например список и деталь рядом. Вызывается внутри
         * композиции стека, поэтому `remember` в нём работает.
         *
         * @return способы показа; пустой список — экраны открываются на всё окно
         */
        @Composable
        protected open fun createSceneStrategies(): List<SceneStrategy<Route>> {
            return emptyList()
        }
    ```
  - перед `showContent` добавить:
    ```kotlin
        private fun createStackSlot(holder: NavigationHolder): StackSlot {
            return StackSlot { modifier ->
                StrataNavHost(
                    holder = holder,
                    modifier = modifier,
                    sceneStrategies = createSceneStrategies(),
                    transitions = transitions,
                )
            }
        }
    ```
- [ ] 2. `PaymentActivity.kt` — заменить `createView` на код ниже, убрать импорт `io.github.nakulov.strata.navigation.host.StrataNavHost` (импорт `StackSlot` остаётся из задачи 4):
  ```kotlin
      override fun createView(stack: StackSlot): StrataView<PaymentViewState, NoEvents, PaymentActions> {
          return PaymentView(stack)
      }
  ```
- [ ] 3. `MainActivity.kt` — заменить `createView` на код ниже, убрать импорт `io.github.nakulov.strata.navigation.host.StrataNavHost`, добавить `androidx.compose.runtime.Composable`, `androidx.navigation3.scene.SceneStrategy`:
  ```kotlin
      override fun createView(stack: StackSlot): StrataView<SessionViewState, NoEvents, SessionActions> {
          return SessionView(stack)
      }

      @Composable
      override fun createSceneStrategies(): List<SceneStrategy<Route>> {
          return listOf(rememberListDetailStrategy(), rememberBottomSheetStrategy())
      }
  ```
- [ ] 4. `strata-screen/README.md`, раздел «Activity»:
  - заменить предложение `View Activity рисует стек сама.` на `Стек экранов база собирает сама: View получает область \`StackSlot\` и вызывает \`stack.Content(modifier)\` там, где он стоит. Способы показа и анимации стека задают \`createSceneStrategies()\` и \`transitions\` Activity.` (перенос строк — по ширине 120, как в соседних абзацах);
  - в примере заменить
    ```kotlin
        override fun createView(holder: NavigationHolder): StrataView<SessionViewState, NoEvents, SessionActions> {
            return SessionView(holder) // StrataNavHost(holder) внутри Content
        }
    ```
    на
    ```kotlin
        override fun createView(stack: StackSlot): StrataView<SessionViewState, NoEvents, SessionActions> {
            return SessionView(stack) // stack.Content(modifier) внутри Content
        }
    ```
- [ ] 5. `docs/project/screen-layout.md` — после строки про `Route`, добавленной в задаче 2, добавить:
  ```markdown
  - `NavigationHolder` до View не доходит: стек Activity View рисует через `StackSlot` из `createView(stack)`.
  ```
- [ ] 6. Запустить `./gradlew :strata-screen:updateLegacyAbi` — `BUILD SUCCESSFUL`; в `api/android/strata-screen.api` у `StrataActivity` — `createView (Lio/github/nakulov/strata/screen/view/StackSlot;)`, `getTransitions`, `createSceneStrategies`
- [ ] 7. Запустить `./gradlew :strata-screen:check :sample:payment:check :sample:session:check :sample:app-android:compileDebugKotlin` — `BUILD SUCCESSFUL`
- [ ] 8. Коммит — код, дамп и документация вместе: «StrataActivity собирает стек и отдаёт его View через StackSlot»

### Приёмка
- [ ] Запустить `./gradlew build` — `BUILD SUCCESSFUL`
- [ ] Запустить `./gradlew :strata-screen:check` — `BUILD SUCCESSFUL`
- [ ] Запустить `! grep -rq "io.github.nakulov.strata.navigation" sample/payment/src/commonMain/kotlin/io/github/nakulov/strata/sample/payment/main/view sample/session/src/commonMain/kotlin/io/github/nakulov/strata/sample/session/main/view sample/list-detail/src/commonMain/kotlin/io/github/nakulov/strata/sample/list/detail/list/view` — код выхода 0
- [ ] Что даёт этот PR — проверено: View оплаты и сессии получают `StackSlot`, стек собирает `StrataActivity`
- [ ] Крайние случаи обработаны: пустые `createSceneStrategies()` — стек на всё окно (по умолчанию у `PaymentActivity`); поворот — `createView(stack)` в каждом `onCreate`, holder прежний
- [ ] Последний блок: критерии цели из «Обзора» — по пунктам
- [ ] Документация: `strata-screen/README.md`, KDoc `StrataActivity` и `StackSlot`, SCREEN-7 — обновлены в задачах 3 и 6; TEST-1 и строка `docs/project/README.md` — в задаче 4

## Открыто
- Нет

## После завершения
- Ручная проверка, десктоп (`./gradlew :sample:app-desktop:run`), широкое окно, пример «список и деталь»: открыть элемент 2 — он подсвечен; открыть над ним настройки — подсветка остаётся; «назад» до списка — подсветки нет.
- Ручная проверка, эмулятор (`sample/app-android`), настройки эмулятора — только после вопроса:
  - сессия: панель сессии сверху, стек под ней; в широком окне список и деталь рядом; шторка открывается снизу; попап ошибки поверх стека;
  - оплата: «Оплатить заказ» открывает Activity оплаты — панель заказа и экран подтверждения под ней; «Оплатить» возвращает результат; поворот экрана — стек и панель на месте.
