# Фоновые вкладки живут, «назад» на корне контейнера ведёт на стартовую

**Цель:** хост декорирует все записи дерева, поэтому ViewModel и `rememberSaveable` фоновой вкладки живут, пока запись в дереве; «назад» на корне контейнера с нестартовой вкладки возвращает на стартовую.
**Архитектура:** `NavigationState.getAllEntries()` обходит всё дерево. `rememberTreeNavEntries` декорирует записи экранов декораторами ViewModel и `rememberSaveable`, записи-контейнеры — только декоратором ViewModel. `StrataNavHost` отдаёт в `NavDisplay` только видимые записи, взятые из декорированных по `contentKey`. Свой `NavigationBackHandler` включён только тогда, когда встроенный обработчик `NavDisplay` выключен (видима одна запись) и дерево может сделать «назад» (`NavigationHolder.canGoBack`).
**Стек:** Kotlin Multiplatform, Compose Multiplatform, Navigation 3 1.2.0 (`rememberDecoratedNavEntries`), `lifecycle-viewmodel-navigation3`, `navigationevent-compose` 1.1.1, Kotest + KotestKit, `runComposeUiTest`.

---

## Ограничения
- Не трогать регистрацию `container<R>`, оболочку и панель — это подзадача «Контейнер с оболочкой» эпика #6; тестовый контейнер — фабрика-наследник в данных спеки.
- Не трогать `OnChild` и хранилище контейнера у шага — подзадача «Мастер» эпика #6.
- Не трогать десктопный `BackHandler` и клавиши — #8.
- Правильно и удобно важнее дёшево: решение не упрощается ради меньшего объёма.

## Обзор
- Что реализуется: декорирование всех записей дерева навигации; «назад» по дереву на корне контейнера.
- Какую проблему решает, что даёт: сейчас при переключении вкладок ViewModel и `rememberSaveable` фоновой вкладки очищаются, а «назад» на корне контейнера с нестартовой вкладки закрывает приложение. После задачи вкладка возвращается в прежнем состоянии, а «назад» ведёт на стартовую вкладку.
- Как встраивается: меняются только хост (`host/`), обход дерева (`tree/`) и держатель (`holder/`); API модуля не меняется.
- Критерии цели:
  - `./gradlew :strata-navigation:check` — `BUILD SUCCESSFUL`
  - UI-тест: переключение вкладок туда и обратно — ViewModel фоновой вкладки не очищена, счётчик `rememberSaveable` продолжается
  - UI-тест: «назад» на корне контейнера с нестартовой вкладки — стартовая вкладка; на корне без контейнера — платформе

## Контекст
- Задействованные файлы:
  - `strata-navigation/src/commonMain/kotlin/io/github/nakulov/strata/navigation/tree/EntryTreeWalker.kt` — рекурсивный обход дерева, `flattenVisible` (:68)
  - `.../tree/NavigationState.kt:75` — `getVisibleEntries()`
  - `.../host/StrataNavHost.kt` — сейчас сам строит `NavEntry` видимых записей и декорирует их
  - `.../host/HostEntryFactory.kt:23` — `contentKey = entry.id`
  - `.../holder/NavigationHolder.kt:55-57` — `back()` через `backReducer.back(current)`
  - `.../command/BackReducer.kt:16-21` — чистый `back(state): Reduction`
  - `.../command/EntryFactory.kt:17-28` — у маршрута с `tabs` фабрики создаётся запись-контейнер; у каждой вкладки — стек из одной записи с маршрутом вкладки, активна первая
  - `.../command/TabReducer.kt` — `SelectTab` выполняется на стеке с контейнером на вершине; из вкладки — `OnParent(SelectTab)`
  - `.../screen/ScreenFactory.kt:22` — `internal open val tabs: List<Route>?`
  - `strata-navigation/src/desktopTest/.../host/StrataNavHostSpec.kt`, `StrataNavHostSpecData.kt`, `RouteTestScreen.kt` — UI-тесты хоста: экран отмечает показ (`onShown(label, count)`, счётчик — `rememberSaveable`) и очистку ViewModel (`onViewModelCleared`)
- Паттерны:
  - «Назад» с клавиатуры в тесте — `HostBackInputEffect(backInput)` и `backInput.back()`.
  - Спека держателя мокает `BackReducer`; заглушки на случай стоят внутри `given`.
- Зависимости:
  - `rememberDecoratedNavEntries(entries, entryDecorators)` (Nav3 1.2.0, `DecoratedNavEntries.kt`) вызывает `onPop` декораторов, когда запись ушла из своего списка и вышла из композиции. Поэтому запись живёт, пока она в списке.
  - `NavigationBackHandler(state, isBackEnabled = true, onBackCancelled: () -> Unit = {}, onBackCompleted)` и `rememberNavigationEventState(currentInfo, backInfo = emptyList(), forwardInfo = emptyList())` — из `navigationevent-compose` 1.1.1 (исходники `NavigationEventHandler.kt` в кеше Gradle); у `onBackCancelled` есть значение по умолчанию, поэтому шаг задачи 4 его не передаёт.
  - Пакет `androidx.navigationevent.compose` попадает на classpath `commonMain` транзитивно через `api(libs.navigation3.ui)`: `navigation3-ui-1.2.0.module` объявляет `navigationevent-compose` в `metadataApiElements` (там `requires 1.1.0`, сборка разрешает до 1.1.1 — версия в кеше; компиляцию проверит шаг 3 задачи 4).

## Структура файлов
PR 1 — все записи дерева живут:
- Изменить: `strata-navigation/src/commonMain/kotlin/io/github/nakulov/strata/navigation/tree/EntryTreeWalker.kt:68` — `flattenAll`: обход всех записей дерева
- Изменить: `strata-navigation/src/commonMain/kotlin/io/github/nakulov/strata/navigation/tree/NavigationState.kt:75` — `getAllEntries()`
- Изменить: `strata-navigation/src/commonTest/kotlin/io/github/nakulov/strata/navigation/tree/NavigationStateSpec.kt` — случай всех записей
- Изменить: `strata-navigation/src/commonTest/kotlin/io/github/nakulov/strata/navigation/NavigationSpecData.kt` — `makeTreeTabsEntry()`
- Создать: `strata-navigation/src/commonMain/kotlin/io/github/nakulov/strata/navigation/host/RememberTreeNavEntries.kt` — декорирование записей дерева; вход: `rememberTreeNavEntries(state: NavigationState, entryFactory: HostEntryFactory): List<NavEntry<Route>>`
- Изменить: `strata-navigation/src/commonMain/kotlin/io/github/nakulov/strata/navigation/host/StrataNavHost.kt` — видимые записи берутся из декорированных
- Изменить: `strata-navigation/src/desktopTest/kotlin/io/github/nakulov/strata/navigation/host/StrataNavHostSpec.kt` — случай фоновой вкладки
- Изменить: `strata-navigation/src/desktopTest/kotlin/io/github/nakulov/strata/navigation/host/StrataNavHostSpecData.kt` — экраны с контейнером вкладок

PR 2 — «назад» по дереву:
- Изменить: `strata-navigation/src/commonMain/kotlin/io/github/nakulov/strata/navigation/holder/NavigationHolder.kt:55` — `canGoBack(state)`
- Изменить: `strata-navigation/src/commonTest/kotlin/io/github/nakulov/strata/navigation/holder/NavigationHolderSpec.kt` — случаи `canGoBack`
- Изменить: `strata-navigation/src/commonMain/kotlin/io/github/nakulov/strata/navigation/host/StrataNavHost.kt` — обработчик «назад» на корне
- Изменить: `strata-navigation/src/desktopTest/kotlin/io/github/nakulov/strata/navigation/host/StrataNavHostSpec.kt` — «назад» на корне контейнера
- Изменить: `strata-navigation/README.md:68` — раздел «Держатель и хост»: фоновые вкладки и «назад» на корне контейнера

PR 2 ≈ 5 файлов вместо ≈ 6 в «Объёме изменений» #67: данные тестового контейнера появляются в PR 1, и `StrataNavHostSpecData.kt` в PR 2 не меняется. `StrataNavHost.kt` и `StrataNavHostSpec.kt` входят в оба PR.

## Прогресс
- `[x]` — сразу после завершения; ➕ — новая задача (только с согласия пользователя); ⚠️ — проблема или блокер.
- Отклонение от объёма — обнови план. Всё — не молча: сообщай пользователю.
- План синхронен с фактической работой.

## Обзор решения
- Подход и архитектура: из груминга — «все записи декорируются, в `NavDisplay` только видимые; свой обработчик „назад“ по дереву, когда встроенный выключен».
- Решения:
  - Все записи дерева идут в `rememberDecoratedNavEntries`. Запись живёт, пока она в дереве, а `onPop` декораторов срабатывает, только когда запись ушла из дерева. Так делает рецепт Nav3 multiple-backstacks (#67, решение 1).
  - Записи-контейнеры получают только декоратор ViewModel. Оболочка контейнера при переходе рисуется в двух сценах сразу, и `SaveableStateProvider` по одному `contentKey` упал бы. Экземпляр декоратора ViewModel один на оба вызова (#67, решение 2).
  - Декорирование вынесено в `rememberTreeNavEntries` в `host/`. Так `StrataNavHost` не вырастает за 40 строк (KT-FUN-7), а в подзадаче «Контейнер с оболочкой» функция отдаст ещё и оболочки (#67, решение 3).
  - `NavigationHolder.canGoBack(state)` возвращает `backReducer.back(state) is Reduction.Applied`: можно ли «назад», решает дерево, как и в `back()`. Функция `internal`: её вызывает только хост (KT-CLASS-6). В лог она не пишет: на корне её вызывает каждая рекомпозиция (#67, решение 4).
  - `NavigationBackHandler` включён при `видимых одна && canGoBack`. В остальных случаях работает встроенный обработчик `NavDisplay` с predictive back (#67, решение 5).
  - Тестовый контейнер — фабрика-наследник `ScreenFactory<TestRoute.Tabs>` с `override val tabs`, созданная в `make…` данных спеки (#67, решение 6).
- Как вписывается в систему: публичный API не меняется. `StrataNavHost` сохраняет сигнатуру, `HostEntryFactory` не меняется.
- Обратная совместимость: не нужна — поведение исправляется, API прежний.
- Запасной: держать запись в декорированном списке до конца перехода — переходим, если ViewModel записи, ушедшей из дерева, перестанет очищаться после анимации выхода (случай «Esc над полноэкранной записью» в `StrataNavHostSpec`).
- Отклонено:
  - Свои декораторы с хранилищем по id у держателя — повторяют декораторы Nav3 (отклонено в #1) и требуют своего сохранения `SavedStateHandle`.
  - Все записи в `NavDisplay` со скрытием стратегией — «назад» и анимации `NavDisplay` считаются по списку.
  - Только свой обработчик «назад» — теряется встроенный predictive back `NavDisplay`.

## Технические детали
- Структуры данных и изменения: новых типов нет. `EntryTreeWalker.flattenAll` возвращает записи в прямом порядке: запись, затем записи всех её вкладок по порядку вкладок.
- Параметры и форматы: `contentKey` декорированной записи равен `StackEntry.id` (`HostEntryFactory.kt:23`). По нему хост выбирает видимые записи.
- Поток обработки:
  1. `state.getAllEntries()` → `NavEntry` каждой записи (`HostEntryFactory`).
  2. Записи экранов декорируются `rememberSaveable` и ViewModel, записи-контейнеры — только ViewModel.
  3. `state.getVisibleEntries()` → декорированные по id → `NavDisplay`.
  4. Видима одна запись и `holder.canGoBack(state)` → `NavigationBackHandler` включён и вызывает `holder.back()`.
- Команда тестов модуля: модуль KMP с целью `desktop`, поэтому одна спека запускается `./gradlew :strata-navigation:desktopTest --tests '*<Имя>Spec*'`, а не `:test` из README кодстайла (у KMP-модуля задачи `test` нет). Спеки `commonTest` идут в том же `desktopTest`.

## Состав работ
**Шаги реализации** (в этой кодовой базе):
- PR 1: все записи дерева живут
  - [x] Задача 1: обход всех записей дерева
  - [ ] Задача 2: хост декорирует все записи дерева
  - [ ] Приёмка
- PR 2: «назад» по дереву на корне контейнера
  - [ ] Задача 3: держатель отвечает, можно ли «назад»
  - [ ] Задача 4: хост обрабатывает «назад» на корне контейнера
  - [ ] Приёмка

**После завершения** (внешнее, без чекбоксов):
- Ручная проверка на примере «вкладки» — в подзадаче «Примеры» эпика #6.

## PR 1: все записи дерева живут
**Объём:** `tree/EntryTreeWalker.kt`, `tree/NavigationState.kt`, `NavigationStateSpec.kt`, `NavigationSpecData.kt`, `host/RememberTreeNavEntries.kt`, `host/StrataNavHost.kt`, `StrataNavHostSpec.kt`, `StrataNavHostSpecData.kt`; ≈ 8 файлов

### Задача 1: обход всех записей дерева
- Изменить: `strata-navigation/src/commonMain/kotlin/io/github/nakulov/strata/navigation/tree/EntryTreeWalker.kt:68` — `flattenAll`
- Изменить: `strata-navigation/src/commonMain/kotlin/io/github/nakulov/strata/navigation/tree/NavigationState.kt:75` — `getAllEntries()`
- Изменить: `strata-navigation/src/commonTest/kotlin/io/github/nakulov/strata/navigation/NavigationSpecData.kt` — `makeTreeTabsEntry()`
- Изменить: `strata-navigation/src/commonTest/kotlin/io/github/nakulov/strata/navigation/tree/NavigationStateSpec.kt` — случай всех записей

- [x] 1. Тест: все записи дерева «главная + вкладки» в прямом порядке — главная, контейнер, лента, элемент, профиль.
  В `NavigationSpecData.kt` — после `makeTreeState()`:
  ```kotlin
  fun makeTreeTabsEntry(): StackEntry {
      return makeTabsEntry(listOf(makeFeedEntry(), makeItemEntry()), TestRoute.Feed)
  }
  ```
  В `NavigationStateSpec.kt` — импорт `io.github.nakulov.strata.navigation.makeTreeTabsEntry` и случай после теста `state.getVisibleEntries()`:
  ```kotlin
  shouldReturnTest(
      expected = listOf(
          makeHomeEntry(),
          makeTreeTabsEntry(),
          makeFeedEntry(),
          makeItemEntry(),
          makeProfileEntry(),
      ),
  ) {
      state.getAllEntries()
  }
  ```
- [x] 2. Минимальный код: обход и функция дерева.
  В `EntryTreeWalker.kt` — после `flattenVisible`:
  ```kotlin
  fun flattenAll(entries: List<StackEntry>): List<StackEntry> {
      return entries.flatMap { entry ->
          val tabs = entry.container
              ?.tabs
              .orEmpty()
          val tabEntries = tabs.flatMap { tab -> flattenAll(tab.entries) }
          listOf(entry) + tabEntries
      }
  }
  ```
  В `NavigationState.kt` — после `getVisibleEntries()`:
  ```kotlin
  internal fun getAllEntries(): List<StackEntry> {
      return EntryTreeWalker.flattenAll(root)
  }
  ```
- [x] 3. Запустить `./gradlew :strata-navigation:desktopTest --tests '*NavigationStateSpec*'` — `BUILD SUCCESSFUL`
- [x] 4. Запустить `./gradlew :strata-navigation:check` — `BUILD SUCCESSFUL`
- [x] 5. Коммит — тест и код вместе: «Обход всех записей дерева навигации»

### Задача 2: хост декорирует все записи дерева
- Создать: `strata-navigation/src/commonMain/kotlin/io/github/nakulov/strata/navigation/host/RememberTreeNavEntries.kt` — декорирование записей дерева
- Изменить: `strata-navigation/src/commonMain/kotlin/io/github/nakulov/strata/navigation/host/StrataNavHost.kt` — видимые записи из декорированных
- Изменить: `strata-navigation/src/desktopTest/kotlin/io/github/nakulov/strata/navigation/host/StrataNavHostSpecData.kt` — экраны с контейнером вкладок
- Изменить: `strata-navigation/src/desktopTest/kotlin/io/github/nakulov/strata/navigation/host/StrataNavHostSpec.kt` — случай фоновой вкладки

- [ ] 1. Падающий тест: Лента → Профиль → Лента — лента показана второй раз со счётчиком 2, ViewModel ленты не очищена.
  В `StrataNavHostSpecData.kt` — константы после `HOST_BACKWARD`:
  ```kotlin
  const val HOST_FEED_LABEL = "Лента"
  const val HOST_PROFILE_LABEL = "Профиль"
  ```
  Функции после `makeHostLifecycleScreens`; импорты `androidx.compose.runtime.Composable`, `io.github.nakulov.strata.navigation.Route`, `io.github.nakulov.strata.navigation.screen.ScreenFactory`, `kotlinx.serialization.serializer`:
  ```kotlin
  // Лента и профиль — вкладки контейнера; каждая по клику выбирает другую вкладку через контейнер (OnParent).
  fun makeHostTabsScreens(events: HostEvents): Screens {
      return Screens(
          setOf(
              makeHostTabsFactory(),
              screen<TestRoute.Feed> { _ ->
                  RouteTestScreen(
                      HOST_FEED_LABEL,
                      makeSelectTabCommand(TestRoute.Profile),
                      events,
                  )
              },
              screen<TestRoute.Profile> { _ ->
                  RouteTestScreen(
                      HOST_PROFILE_LABEL,
                      makeSelectTabCommand(TestRoute.Feed),
                      events,
                  )
              },
          ),
      )
  }

  // Регистрации container<R> ещё нет — контейнер задаёт фабрика-наследник со своими вкладками.
  fun makeHostTabsFactory(): ScreenFactory<TestRoute.Tabs> {
      return object : ScreenFactory<TestRoute.Tabs>(
          routeClass = TestRoute.Tabs::class,
          routeSerializer = serializer<TestRoute.Tabs>(),
      ) {

          override val tabs: List<Route>
              get() = listOf(TestRoute.Feed, TestRoute.Profile)

          @Composable
          override fun Content(route: TestRoute.Tabs) {
              // Оболочки контейнера ещё нет: хост показывает записи активной вкладки, а не запись-контейнер.
          }
      }
  }

  private fun makeSelectTabCommand(tab: TestRoute): NavigationCommand {
      return NavigationCommand.OnParent(command = NavigationCommand.SelectTab(tab = tab))
  }
  ```
  В `StrataNavHostSpec.kt` — держатель после `itemHolder`:
  ```kotlin
  val tabsHolder = createDetachedNavigationHolder(
      makeHostTabsScreens(events),
      TestRoute.Tabs,
      logger,
  )
  ```
  Случай после «два равных маршрута подряд — отдельные ViewModel и состояние»:
  ```kotlin
  given(name = "вкладки переключены туда и обратно — фоновая вкладка сохраняет ViewModel и состояние") {
      excludeRecords {
          events.equals(any())
          events.onResult(any())
          events.onExecuted(any())
      }
      `when` {
          runComposeUiTest {
              setContent { StrataNavHost(tabsHolder) }
              onNodeWithText(HOST_FEED_LABEL).performClick()
              waitForIdle()
              onNodeWithText(HOST_PROFILE_LABEL).performClick()
              waitForIdle()
          }
          then {
              verifySequence {
                  events.onShown(label = HOST_FEED_LABEL, count = HOST_FIRST_SHOW)
                  events.onShown(label = HOST_PROFILE_LABEL, count = HOST_FIRST_SHOW)
                  events.onShown(label = HOST_FEED_LABEL, count = HOST_SECOND_SHOW)
              }
          }
      }
  }
  ```
- [ ] 2. Запустить `./gradlew :strata-navigation:desktopTest --tests '*StrataNavHostSpec*'` — падает новый случай: `Verification failed: calls are not exactly matching verification sequence`. Вместо `onShown(Лента, 2)` записаны `onViewModelCleared(Лента)` и `onShown(Лента, 1)`: фоновая вкладка уходит из списка декораторов.
- [ ] 3. Минимальный код: декорирование всего дерева и выбор видимых.
  Новый файл `RememberTreeNavEntries.kt`:
  ```kotlin
  package io.github.nakulov.strata.navigation.host

  import androidx.compose.runtime.Composable
  import androidx.compose.runtime.remember
  import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
  import androidx.navigation3.runtime.NavEntry
  import androidx.navigation3.runtime.rememberDecoratedNavEntries
  import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
  import io.github.nakulov.strata.navigation.Route
  import io.github.nakulov.strata.navigation.tree.NavigationState

  // Декораторы Nav3 очищают ViewModel и rememberSaveable записи, ушедшей из их списка, — поэтому в список идут все
  // записи дерева, а не только видимые: фоновая вкладка живёт, пока она в дереве. Записям-контейнерам — только
  // ViewModel: оболочка контейнера при переходе рисуется в двух сценах сразу, а SaveableStateProvider по одному
  // ключу дважды падает.
  @Composable
  internal fun rememberTreeNavEntries(state: NavigationState, entryFactory: HostEntryFactory): List<NavEntry<Route>> {
      val allEntries = state.getAllEntries()
      val screenEntries = remember(allEntries) {
          allEntries.filter { entry -> entry.container == null }
              .map { entry -> entryFactory.createNavEntry(entry) }
      }
      val containerEntries = remember(allEntries) {
          allEntries.filter { entry -> entry.container != null }
              .map { entry -> entryFactory.createNavEntry(entry) }
      }
      val viewModelDecorator = rememberViewModelStoreNavEntryDecorator<Route>()
      val decoratedScreens = rememberDecoratedNavEntries(
          entries = screenEntries,
          entryDecorators = listOf(rememberSaveableStateHolderNavEntryDecorator(), viewModelDecorator),
      )
      val decoratedContainers = rememberDecoratedNavEntries(
          entries = containerEntries,
          entryDecorators = listOf(viewModelDecorator),
      )
      return decoratedScreens + decoratedContainers
  }
  ```
  `StrataNavHost.kt` — KDoc и тело целиком. Импорты `rememberViewModelStoreNavEntryDecorator`, `rememberDecoratedNavEntries`, `rememberSaveableStateHolderNavEntryDecorator` удаляются:
  ```kotlin
  /**
   * Рисует дерево навигации [holder] через Navigation 3: у каждой записи дерева — свои ViewModel и `rememberSaveable`,
   * запись фоновой вкладки хранит их, пока она в дереве. «Назад» и predictive back — `holder.back()`; на корне «назад»
   * уходит платформе. [sceneStrategies] — свои стратегии показа после диалога, [transitions] — переходы. Записи видят
   * lifecycle владельца хоста — [LocalNavHostLifecycleOwner].
   */
  @Composable
  public fun StrataNavHost(
      holder: NavigationHolder,
      modifier: Modifier = Modifier,
      sceneStrategies: List<SceneStrategy<Route>> = emptyList(),
      transitions: StrataTransitions = StrataTransitions.default,
  ) {
      val state by holder.state
          .collectAsState()
      val entryFactory = remember(holder) { HostEntryFactory(holder) }
      val treeEntries = rememberTreeNavEntries(state, entryFactory)
      val entriesById = treeEntries.associateBy { entry -> entry.contentKey }
      val visibleEntries = state.getVisibleEntries()
          .map { entry -> entriesById.getValue(entry.id) }
      val sceneStrategy = remember(sceneStrategies) { createSceneStrategy(sceneStrategies) }
      val hostLifecycleOwner = LocalLifecycleOwner.current
      CompositionLocalProvider(LocalNavHostLifecycleOwner provides hostLifecycleOwner) {
          NavDisplay(
              entries = visibleEntries,
              modifier = modifier,
              sceneStrategies = listOf(sceneStrategy),
              transitionSpec = transitions.forwardFunction,
              popTransitionSpec = transitions.backwardFunction,
              predictivePopTransitionSpec = transitions.predictiveBackFunction,
              onBack = { holder.back() },
          )
      }
  }
  ```
- [ ] 4. Запустить `./gradlew :strata-navigation:desktopTest --tests '*StrataNavHostSpec*'` — `BUILD SUCCESSFUL`, включая «Esc над полноэкранной записью — «назад» NavDisplay» (ViewModel ушедшей записи очищается). Упал этот случай — ⚠️, переход на запасной вариант только с согласия пользователя.
- [ ] 5. Запустить `./gradlew :strata-navigation:check` — `BUILD SUCCESSFUL`
- [ ] 6. Коммит — тест и код вместе: «Хост декорирует все записи дерева: фоновая вкладка сохраняет состояние»

### Приёмка
- [ ] Запустить `./gradlew :strata-navigation:check` — `BUILD SUCCESSFUL`
- [ ] Что даёт этот PR — проверено: случай «вкладки переключены туда и обратно» зелёный
- [ ] Крайние случаи обработаны: запись, ушедшая из дерева, очищается («Esc над полноэкранной записью», «диалог закрыт по Esc»); два равных маршрута — отдельные состояния

## PR 2: «назад» по дереву на корне контейнера
**Объём:** `holder/NavigationHolder.kt`, `NavigationHolderSpec.kt`, `host/StrataNavHost.kt`, `StrataNavHostSpec.kt`, `README.md`; ≈ 5 файлов (`StrataNavHost.kt` и `StrataNavHostSpec.kt` — повторно после PR 1)

### Задача 3: держатель отвечает, можно ли «назад»
- Изменить: `strata-navigation/src/commonMain/kotlin/io/github/nakulov/strata/navigation/holder/NavigationHolder.kt:55` — `canGoBack(state)`
- Изменить: `strata-navigation/src/commonTest/kotlin/io/github/nakulov/strata/navigation/holder/NavigationHolderSpec.kt` — случаи `canGoBack`

- [ ] 1. Тест: результат по ответу `BackReducer`; проверка не меняет дерево и не пишет в лог.
  В `NavigationHolderSpec.kt` — импорты `io.github.nakulov.kotestkit.TestOptions`, `io.github.nakulov.kotestkit.case`, `io.github.nakulov.kotestkit.withGivens`; случаи после ««назад» отклонено»:
  ```kotlin
  withGivens(
      nameFn = { case -> "можно ли «назад»: ${case.arg1}" },
      case(arg1 = "дерево снимает запись", arg2 = makeHolderBackApplied(), arg3 = true),
      case(arg1 = "дерево отказывает", arg2 = makeHolderRejected(), arg3 = false),
  ) { name, reduction, expected ->
      shouldReturnTest(expected, options = TestOptions(name)) {
          every { backReducer.back(makeHolderStartState()) } returns reduction
          holder.canGoBack(makeHolderStartState())
      }
  }
  given(name = "проверка «назад» при возможном «назад»") {
      every { backReducer.back(makeHolderStartState()) } returns makeHolderBackApplied()
      `when` {
          holder.canGoBack(makeHolderStartState())
          then {
              holder.state
                  .value shouldBe makeHolderStartState()
          }
      }
  }
  given(name = "проверка «назад» на корне") {
      every { backReducer.back(makeHolderStartState()) } returns makeHolderRejected()
      `when` {
          holder.canGoBack(makeHolderStartState())
          then {
              confirmVerified(logger)
          }
      }
  }
  ```
- [ ] 2. Минимальный код: в `NavigationHolder.kt` — после `back()`:
  ```kotlin
  // Хост спрашивает на каждой рекомпозиции: дерево не меняется, отказ не пишется в лог.
  internal fun canGoBack(state: NavigationState): Boolean {
      return backReducer.back(state) is Reduction.Applied
  }
  ```
- [ ] 3. Запустить `./gradlew :strata-navigation:desktopTest --tests '*NavigationHolderSpec*'` — `BUILD SUCCESSFUL`
- [ ] 4. Запустить `./gradlew :strata-navigation:check` — `BUILD SUCCESSFUL`
- [ ] 5. Коммит — тест и код вместе: «Держатель отвечает, можно ли «назад» по дереву»

### Задача 4: хост обрабатывает «назад» на корне контейнера
- Изменить: `strata-navigation/src/commonMain/kotlin/io/github/nakulov/strata/navigation/host/StrataNavHost.kt` — `NavigationBackHandler`
- Изменить: `strata-navigation/src/desktopTest/kotlin/io/github/nakulov/strata/navigation/host/StrataNavHostSpec.kt` — случай «назад» на корне контейнера
- Изменить: `strata-navigation/README.md:68` — «Держатель и хост»

- [ ] 1. Падающий тест: вкладка Профиль, «назад» — лента показана снова, в лог ничего.
  В `StrataNavHostSpec.kt` — после случая «вкладки переключены туда и обратно…»:
  ```kotlin
  given(name = "«назад» на корне контейнера с нестартовой вкладки — стартовая вкладка") {
      excludeRecords {
          events.equals(any())
          events.onResult(any())
          events.onExecuted(any())
      }
      `when` {
          runComposeUiTest {
              setContent {
                  HostBackInputEffect(backInput)
                  StrataNavHost(tabsHolder)
              }
              onNodeWithText(HOST_FEED_LABEL).performClick()
              waitForIdle()
              backInput.back()
              waitForIdle()
          }
          then {
              verifySequence {
                  events.onShown(label = HOST_FEED_LABEL, count = HOST_FIRST_SHOW)
                  events.onShown(label = HOST_PROFILE_LABEL, count = HOST_FIRST_SHOW)
                  events.onShown(label = HOST_FEED_LABEL, count = HOST_SECOND_SHOW)
              }
              confirmVerified(logger)
          }
      }
  }
  ```
  Случай «на корне без контейнера — платформе» уже есть: ««назад» на корне уходит платформе, а не держателю». Он остаётся без изменений и проверяет, что новый обработчик там выключен.
- [ ] 2. Запустить `./gradlew :strata-navigation:desktopTest --tests '*StrataNavHostSpec*'` — падает новый случай: `Verification failed: calls are not exactly matching verification sequence`. Не записан `onShown(Лента, 2)`: «назад» ушло платформе мимо `holder.back()`.
- [ ] 3. Минимальный код: обработчик «назад» в `StrataNavHost.kt`.
  Импорты `androidx.navigationevent.NavigationEventInfo`, `androidx.navigationevent.compose.NavigationBackHandler`, `androidx.navigationevent.compose.rememberNavigationEventState`. KDoc и тело целиком:
  ```kotlin
  /**
   * Рисует дерево навигации [holder] через Navigation 3: у каждой записи дерева — свои ViewModel и `rememberSaveable`,
   * запись фоновой вкладки хранит их, пока она в дереве. «Назад» и predictive back — `holder.back()`; на корне
   * контейнера с нестартовой вкладкой «назад» возвращает на стартовую, на корне без контейнера — уходит платформе.
   * [sceneStrategies] — свои стратегии показа после диалога, [transitions] — переходы. Записи видят lifecycle владельца
   * хоста — [LocalNavHostLifecycleOwner].
   */
  @Composable
  public fun StrataNavHost(
      holder: NavigationHolder,
      modifier: Modifier = Modifier,
      sceneStrategies: List<SceneStrategy<Route>> = emptyList(),
      transitions: StrataTransitions = StrataTransitions.default,
  ) {
      val state by holder.state
          .collectAsState()
      val entryFactory = remember(holder) { HostEntryFactory(holder) }
      val treeEntries = rememberTreeNavEntries(state, entryFactory)
      val entriesById = treeEntries.associateBy { entry -> entry.contentKey }
      val visibleEntries = state.getVisibleEntries()
          .map { entry -> entriesById.getValue(entry.id) }
      val sceneStrategy = remember(sceneStrategies) { createSceneStrategy(sceneStrategies) }
      // NavDisplay включает свой «назад», только когда видимых записей больше одной; на корне контейнера видима одна,
      // и «назад» на стартовую вкладку решает дерево — без предпросмотра жеста.
      NavigationBackHandler(
          state = rememberNavigationEventState(currentInfo = NavigationEventInfo.None),
          isBackEnabled = visibleEntries.size == 1 && holder.canGoBack(state),
          onBackCompleted = { holder.back() },
      )
      val hostLifecycleOwner = LocalLifecycleOwner.current
      CompositionLocalProvider(LocalNavHostLifecycleOwner provides hostLifecycleOwner) {
          NavDisplay(
              entries = visibleEntries,
              modifier = modifier,
              sceneStrategies = listOf(sceneStrategy),
              transitionSpec = transitions.forwardFunction,
              popTransitionSpec = transitions.backwardFunction,
              predictivePopTransitionSpec = transitions.predictiveBackFunction,
              onBack = { holder.back() },
          )
      }
  }
  ```
  В `README.md` — после абзаца «Запись видит lifecycle владельца хоста…» (строки 68–70) новый абзац:
  ```markdown
  Хост держит ViewModel и `rememberSaveable` каждой записи дерева, пока она в дереве: фоновая вкладка контейнера
  возвращается в прежнем состоянии. «Назад» идёт по дереву: снимает верхнюю запись активного пути, с корня
  нестартовой вкладки — на стартовую (жестом — без предпросмотра); на корне без контейнера — уходит платформе.
  ```
- [ ] 4. Запустить `./gradlew :strata-navigation:desktopTest --tests '*StrataNavHostSpec*'` — `BUILD SUCCESSFUL`
- [ ] 5. Запустить `./gradlew :strata-navigation:check` — `BUILD SUCCESSFUL`
- [ ] 6. Коммит — тест и код вместе: «Хост: «назад» на корне контейнера ведёт на стартовую вкладку»

### Приёмка
- [ ] Запустить `./gradlew :strata-navigation:check` — `BUILD SUCCESSFUL`
- [ ] Что даёт этот PR — проверено: случай «назад» на корне контейнера зелёный
- [ ] Крайние случаи обработаны: «назад» на корне без контейнера уходит платформе, в лог ничего (существующий случай); при видимых записях больше одной «назад» обрабатывает `NavDisplay` с predictive back (случаи диалога и полноэкранной записи)
- [ ] Последний блок: критерии цели из «Обзора» — по пунктам
- [ ] Документация: `strata-navigation/README.md` — «Держатель и хост»

## Открыто
Нет

## После завершения
- Ручная проверка: на примере «вкладки» (подзадача «Примеры» эпика #6). Переключить вкладку, вернуться — состояние ленты на месте; на вкладке Профиль нажать «назад» — открыта Лента, повторное «назад» закрывает приложение.
