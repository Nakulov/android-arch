# Контейнер с оболочкой

**Цель:** контейнер регистрируется сборщиком `container<R>(tabsFunction) { route, scope -> … }`, хост рисует его оболочку вокруг экрана активной вкладки, а панель, помеченная `Modifier.containerPanel(scope)`, стоит на месте при переходах.
**Архитектура:** вкладки — функция маршрута контейнера (`ScreenFactory.findTabs(route)`). Оболочка — `SceneDecoratorStrategy` Nav3: сцену записи вкладки оборачивает цепочка оболочек её контейнеров (`NavigationState.getContainerPath`), область `ContainerScope` — из дерева. Панель — общий элемент Compose по id контейнера внутри `SharedTransitionScope` хоста.
**Стек:** Kotlin Multiplatform, Compose Multiplatform 1.13.0 (`animation`), Navigation 3 1.2.0 (`navigation3-ui`), Kotest + KotestKit, `runComposeUiTest`.

---

## Ограничения
- Не трогать: версию Compose — до alpha не поднимать без решения пользователя: alpha навязывается потребителям библиотеки (решение 7 #68).
- Не трогать: жизнь записей вне видимого списка, декораторы записей-контейнеров (`RememberTreeNavEntries.kt:27-35` — только чтение их результата), `OnChild`, `requireViewModel`, примеры — подзадачи «Фоновые вкладки», «Мастер», «Примеры» эпика #6.
- Не трогать: бейзлайн detekt — не пополняется; порог покрытия `coverageMinBound = 96` (`strata-navigation/build.gradle.kts:37`) — не снижается.
- Принцип: правильно и удобно важнее дёшево (решение пользователя).
<!-- Упёрся в ограничение — остановись, новый круг обсуждения с пользователем. -->

## Обзор
- Что реализуется: сборщик `container<R>`, область `ContainerScope`, оболочка контейнера вокруг сцен Nav3, вложенные оболочки, `Modifier.containerPanel`.
- Какую проблему решает, что даёт: контейнер сейчас нельзя зарегистрировать (только `internal open val tabs`, `ScreenFactory.kt:21-23`), записи вкладок рисуются без общего UI; приложение получает вкладки с аргументами, нижнюю панель и мастер-шаги поверх одного механизма.
- Как встраивается: `EntryFactory` (`EntryFactory.kt:17`) уже строит стеки вкладок по `Screens.findTabs`; хост (`StrataNavHost.kt:49`) добавляет декоратор сцены и `SharedTransitionScope`; записи-контейнеры уже собираются отдельно (`RememberTreeNavEntries.kt:23-35`).
- Критерии цели:
  - `./gradlew :strata-navigation:check` — `BUILD SUCCESSFUL`;
  - `findTabs` контейнера отдаёт вкладки от маршрута;
  - UI-тест: экран вкладки — внутри оболочки; диалог из вкладки — без оболочки; смена вкладки и переход внутри вкладки — без падения; вложенный контейнер — две оболочки;
  - UI-тест: панель с `containerPanel` посреди перехода — на прежнем месте;
  - README `strata-navigation` описывает регистрацию контейнера, оболочку и панель.

## Контекст
- Задействованные файлы:
  - `strata-navigation/src/commonMain/kotlin/io/github/nakulov/strata/navigation/screen/ScreenFactory.kt` — фабрика экрана; `tabs` (стр. 21-23), `RouteContent` с приведением к `R` (стр. 28-34)
  - `…/screen/Screens.kt` — реестр; `findTabs` (стр. 45-47)
  - `…/screen/ScreenBuilder.kt`, `LambdaScreenFactory.kt` — образец сборщика `screen<R>`
  - `…/command/EntryFactory.kt:16-30` — стеки вкладок по `findTabs`, стартовая — первая
  - `…/tree/EntryTreeWalker.kt` — рекурсивный обход дерева; `NavigationState.kt` — операции дерева
  - `…/host/StrataNavHost.kt` — `NavDisplay` по видимым записям; `RememberTreeNavEntries.kt` — декорированные записи; `HostEntryFactory.kt` — `NavEntry` записи с её `LocalNavigator`
  - `…/host/CreateSceneStrategy.kt` — образец фабрики стратегии Nav3 функцией
  - тесты: `commonTest/…/screen/ScreenBuilderSpec.kt`, `ScreenSpecData.kt`, `ScreensSpec.kt`; `commonTest/…/tree/NavigationStateSpec.kt`, `commonTest/…/NavigationSpecData.kt` (деревья `makeTreeState`, `makeNestedTreeState`); `desktopTest/…/host/StrataNavHostSpec.kt`, `StrataNavHostSpecData.kt`, `RouteTestScreen.kt`
- Паттерны: сборщик `inline reified` + `@PublishedApi internal` фабрика (`ScreenBuilder.kt`, `LambdaScreenFactory.kt`); `CompositionLocal` с ошибкой по умолчанию (`LocalNavigator.kt`); стратегия Nav3 — функцией `create…` (`CreateSceneStrategy.kt`); UI-тест хоста — `runComposeUiTest` + события `HostEvents` + `verifySequence`.
- Зависимости (проверено по исходникам в кеше Gradle, 2026-12-14):
  - Nav3 1.2.0: `fun interface SceneDecoratorStrategy<T>` с `SceneDecoratorStrategyScope<T>.decorateScene(scene)`; `NavDisplay(entries, …, sceneDecoratorStrategies, sharedTransitionScope, …)`; `OverlayScene` не декорируется самим Nav3 (`SceneState.kt`, `provideScene`: `scene as? OverlayScene ?: decorateScene(…)`); `LocalNavAnimatedContentScope`.
  - Compose animation 1.13.0: `SharedTransitionScope(content: SharedTransitionScope.(Modifier) -> Unit)` — без своего layout; `SharedTransitionScope.SharedContentConfig(permitTransformDuringDeferredTransition: Boolean)`; KDoc флага (`SharedTransitionScope.kt:975-987`): `true` (по умолчанию) — элемент движется с контейнером в отложенной фазе, `false` — стоит на месте; API без `@Experimental…`.

## Структура файлов
Пути — от `strata-navigation/src/`; `…` — `kotlin/io/github/nakulov/strata/navigation`.

Регистрация контейнера (PR 1):
- Изменить: `commonMain/…/screen/ScreenFactory.kt:21-23` — `tabs` → `internal open fun findTabs(route: R): List<Route>?`; новый `internal fun findRouteTabs(route: Route): List<Route>?`
- Изменить: `commonMain/…/screen/Screens.kt:45-47` — `findTabs` зовёт `findRouteTabs(route)`
- Создать: `commonMain/…/screen/ContainerScope.kt` — область оболочки: вкладки, активная, слот; вход: `ContainerScope(containerId, tabs, activeTab, contentAction)`, `Content()`
- Создать: `commonMain/…/screen/LocalContainerScope.kt` — `CompositionLocal` области для фабрики контейнера
- Создать: `commonMain/…/screen/ContainerBuilder.kt` — сборщик `container<R>(tabsFunction, result, contentConsumer)`
- Создать: `commonMain/…/screen/LambdaContainerFactory.kt` — фабрика контейнера: вкладки — функция маршрута, проверка вкладок
- Создать: `desktopTest/…/screen/ContainerBuilderSpec.kt` — свойства фабрики, вкладки от маршрута, неверные вкладки, отрисовка с областью хоста и ошибка без неё (`desktopTest` — нужен `runComposeUiTest`; данные `commonTest` ему видны)
- Изменить: `commonTest/…/screen/ScreenSpecData.kt` — фабрики контейнеров, область и ожидания
- Изменить: `commonTest/…/TestRoute.kt` — маршрут-контейнер с полем `Flow(itemId)`
- Изменить: `desktopTest/…/host/StrataNavHostSpecData.kt:106-121` — тестовый контейнер на `container<…>`

Путь контейнеров записи (PR 2):
- Изменить: `commonMain/…/tree/EntryTreeWalker.kt` — `findContainerPathIn`
- Изменить: `commonMain/…/tree/NavigationState.kt` — `getContainerPath(entryId): List<StackEntry>`
- Изменить: `commonTest/…/tree/NavigationStateSpec.kt` — путь записи корня, вкладки, вложенного контейнера, отсутствующей

Оболочка вокруг сцен (PR 3):
- Создать: `commonMain/…/host/ContainerShell.kt` — одна оболочка: запись-контейнер под своей областью; вход: `Content(slotAction)`
- Создать: `commonMain/…/host/ContainerShellScene.kt` — сцена в цепочке оболочек
- Создать: `commonMain/…/host/CreateContainerSceneDecorator.kt` — `SceneDecoratorStrategy` оболочек; вход: `createContainerSceneDecorator(shellsState)`
- Создать: `commonMain/…/host/TreeNavEntries.kt` — видимые записи и оболочки по `contentKey`
- Изменить: `commonMain/…/host/RememberTreeNavEntries.kt:17-37` — отдаёт `TreeNavEntries`
- Изменить: `commonMain/…/host/StrataNavHost.kt:35-57` — декоратор сцены
- Создать: `desktopTest/…/host/ContainerTestShell.kt` — тестовая оболочка
- Изменить: `desktopTest/…/host/StrataNavHostSpec.kt`, `StrataNavHostSpecData.kt` — оболочка, смена вкладки, вложенный контейнер, диалог

Панель без анимации (PR 4):
- Создать: `commonMain/…/host/ContainerPanelTransition.kt` — модификатор общего элемента панели
- Создать: `commonMain/…/host/LocalContainerPanelTransition.kt` — `CompositionLocal` перехода панели
- Создать: `commonMain/…/host/ContainerPanel.kt` — публичный `Modifier.containerPanel(scope)`
- Создать: `desktopTest/…/host/ContainerPanelSpec.kt` — `containerPanel` вне хоста — ошибка
- Изменить: `commonMain/…/host/StrataNavHost.kt` — `SharedTransitionScope` вокруг `NavDisplay`
- Изменить: `commonMain/…/host/ContainerShellScene.kt`, `CreateContainerSceneDecorator.kt` — уходящая сцена дорисовывает оболочки, с которыми её создали
- Изменить: `desktopTest/…/host/ContainerTestShell.kt` — панель с тегом
- Изменить: `desktopTest/…/host/StrataNavHostSpec.kt`, `StrataNavHostSpecData.kt` — панели внешней и вложенной оболочек на месте посреди перехода, уходящий экран при смене вкладки — в оболочке
- Изменить: `strata-navigation/README.md:46` — раздел «Контейнер» (README целиком в PR 4 — решение пользователя 2026-12-14: README для PR 1 не влезал в лимит; PR 1-3 сливаются в long-ветку, в `dev` всё попадает вместе)

## Прогресс
- `[x]` — сразу после завершения; ➕ — новая задача (только с согласия пользователя); ⚠️ — проблема или блокер.
- Отклонение от объёма — обнови план. Всё — не молча: сообщай пользователю.
- План синхронен с фактической работой.

## Обзор решения
- Подход и архитектура: из груминга (#68, решения 1-9; `groom-6.md`, п. 3/6 и 4/6) — оболочка как `SceneDecoratorStrategy`, панель — общий элемент.
- Решения:
  - вкладки — `findTabs(route: R)` у `ScreenFactory`, приведение к `R` — в `findRouteTabs`, как `RouteContent` — аргументы вкладок только полями маршрута (решение 1);
  - пустые или повторяющиеся вкладки — `IllegalArgumentException` с именем маршрута в `LambdaContainerFactory.findTabs` — иначе `EntryFactory.kt:28` падает на `first()`, а `EntryContainer.requireTab` (`EntryContainer.kt:19`) молча берёт первую из повторов (крайний случай, добавлено при плане);
  - `ContainerScope` — класс с `internal constructor`; слот — лямбда `contentAction` в конструкторе: область создаёт оболочка, внутри которой известен слот (решение 3);
  - декоратор — функция `createContainerSceneDecorator` с SAM-лямбдой `SceneDecoratorStrategy { scene -> … }`, как `createSceneStrategy` — переопределение расширения-члена внутри класса нарушало бы KT-FUN-1 (изменено при плане: файл `ContainerSceneDecorator.kt` → `CreateContainerSceneDecorator.kt`, плюс `ContainerShellScene.kt` по KT-NAME-3);
  - оболочки декоратор и сцена читают из `State` карты «`contentKey` записи → оболочки» при отрисовке — `NavDisplay` пересчитывает сцены только по записям и стратегиям (`SceneState.kt`: `remember(sceneStrategies, decoratedEntries)`), декоратор в ключ не входит; так активная вкладка в оболочке всегда из текущего дерева (изменено при плане: карта у хоста — `State`, а не значение);
  - карта оболочек — только по видимым записям; сцена хранит оболочки, с которыми её создал декоратор (`shownShells`), и рисует их, когда её записи в карте нет: после смены вкладки запись старой вкладки становится фоновой, а её сцена ещё уходит. Уходящая сцена — объект `transition.currentState` `NavDisplay`, посреди перехода он не пересоздаётся. Без этого с первого кадра смены вкладки старый экран теряет оболочку (содержимое прыгает вверх), панель остаётся без пары общего элемента и въезжает со слайдом. Карта по всем записям отклонена: она строит оболочки каждой записи дерева, а нужны они только уходящей сцене (изменено при выполнении, решение пользователя 2026-12-14);
  - своей проверки `OverlayScene` в декораторе нет — Nav3 оверлеи не декорирует (`SceneState.kt`, `provideScene`); диалог из вкладки — без оболочки штатно (решение 4, изменено при плане);
  - `permitTransformDuringDeferredTransition = false` — по KDoc `false` держит элемент на месте в отложенной фазе (изменено при плане, решение пользователя 2026-12-14: в решении 6 было `true`; отложенную фазу — predictive back — подтверждает ручная проверка в «Примерах»);
  - оболочки сцены — по её последней записи: сцена из нескольких записей (своя `sceneStrategies`, например две панели) получает оболочки последней — записи одной сцены по смыслу лежат в одном контейнере, а оболочка вокруг части сцены разорвала бы её раскладку; своих многопанельных сцен в Strata нет;
  - тестовая отрисовка `Content` фабрики контейнера — уже в PR 1 (`ContainerBuilderSpec`, `desktopTest`) — иначе строки PR 1 без теста до PR 3 (KT-TEST-7);
  - хост оборачивает `NavDisplay` в `SharedTransitionScope { rootModifier -> … }` (без своего `Box`, модификатор хоста остаётся у `NavDisplay`) и не передаёт `sharedTransitionScope` в `NavDisplay` — иначе Nav3 оборачивает каждую запись в `sharedElement` по её `contentKey` (`SharedEntryInSceneNavEntryDecorator.kt`), панели это не нужно (изменено при плане, решение пользователя 2026-12-14);
  - область общих элементов панель получает через `ContainerPanelTransition` — класс, делегирующий `SharedTransitionScope`: `sharedElement` — расширение-член, без `with` (KT-FMT-7) его не вызвать;
  - ключ общего элемента — `PANEL_KEY + containerId`, а не голый id — не пересекается с ключами записей Nav3.
- Как вписывается в систему: `LocalNavigator` в оболочке — Navigator записи-контейнера (`HostEntryFactory.kt:19-27`): `SelectTab(tab)` идёт в её стек, где контейнер на вершине (`TabReducer.kt:13-16`) — решение 8.
- Обратная совместимость: не нужна — `tabs` внутренний, контейнеров у потребителей ещё нет.
- Запасной (декоратор): SAM-лямбда для `fun interface` с методом-расширением не компилируется — класс `ContainerSceneDecorator : SceneDecoratorStrategy<Route>` с `override fun SceneDecoratorStrategyScope<Route>.decorateScene(…)` и комментарием-причиной исключения из KT-FUN-1 (переопределение API Nav3); переходим, если шаг 4 задачи 4 падает на компиляции SAM.
- Запасной (панель): если делегирование `SharedTransitionScope` не компилируется — `ContainerPanelTransition` хранит `@Composable (Modifier, ContainerScope) -> Modifier`, созданную внутри лямбды `SharedTransitionScope { … }`, где область — получатель; переходим, если `class … : SharedTransitionScope by …` не собирается.
- Отклонено (из груминга #68): статичный список вкладок; активная вкладка через `StateFlow` от Navigator; своя анимация содержимого в слоте; панель вне `NavDisplay`; вся оболочка — общий элемент. При плане: проверка вкладок «вкладки от маршрута» на `TestRoute.Item` — `Item` — экран, а не контейнер, тест читается как подмена; `getContainerPath` в PR 1 — PR над лимитом и с двумя целями.

## Технические детали
- Структуры данных и изменения: `ContainerScope(containerId: String, tabs: List<Route>, activeTab: Route, contentAction: @Composable () -> Unit)`; `TreeNavEntries(visibleEntries: List<NavEntry<Route>>, shellsByContentKey: Map<Any, List<ContainerShell>>)`; `ContainerShell(entry: NavEntry<Route>, containerId: String, container: EntryContainer)`; `ContainerShellScene(scene, contentKey, shellsState, shownShells)` — `data class`, ключ, записи, `previousEntries` и метаданные — исходной сцены; `shownShells` — оболочки при создании сцены, на случай если её записи уже нет в карте.
- Параметры и форматы: ключ панели — `"strata-container-panel:" + containerId`; сообщение о вкладках — `"Вкладки контейнера пусты или повторяются: <Имя маршрута>"`.
- Поток обработки: `Push(Tabs)` → `EntryFactory` → `Screens.findTabs` → `LambdaContainerFactory.findTabs(route)` → стеки вкладок. Хост: `rememberTreeNavEntries` → видимые записи + карта оболочек (`getContainerPath` по каждой видимой записи) → `NavDisplay` → стратегия сцены → декоратор: у последней записи сцены есть оболочки — `ContainerShellScene` → при отрисовке `ShellsContent`: внешняя оболочка `entry.Content()` под `LocalContainerScope`, `scope.Content()` — следующая оболочка или `scene.content()`.

## Состав работ
**Шаги реализации** (в этой кодовой базе):
- PR 1: регистрация контейнера сборщиком `container<R>`
  - [x] Задача 1: вкладки — функция маршрута в `ScreenFactory`
  - [x] Задача 2: сборщик `container<R>` и область оболочки
  - [x] Приёмка
- PR 2: путь контейнеров записи в дереве
  - [x] Задача 3: `NavigationState.getContainerPath`
  - [x] Приёмка
- PR 3: оболочка контейнера вокруг сцен
  - [x] Задача 4: декоратор сцены с оболочками контейнеров
  - [x] Приёмка
- PR 4: панель оболочки на месте при переходах
  - [x] Задача 5: опыт и `Modifier.containerPanel`
  - [x] Задача 6: README — контейнер, оболочка, панель
  - [ ] Приёмка

**После завершения** (внешнее, без чекбоксов):
- ручная проверка анимации панели и predictive back на устройстве — в подзадаче «Примеры» эпика #6.

## PR 1: регистрация контейнера сборщиком `container<R>`
**Объём:** `ScreenFactory.kt`, `Screens.kt`, `ContainerScope.kt`, `LocalContainerScope.kt`, `ContainerBuilder.kt`, `LambdaContainerFactory.kt`, `ContainerBuilderSpec.kt`, `ScreenSpecData.kt`, `TestRoute.kt`, `StrataNavHostSpecData.kt`; ≈ 10 файлов

### Задача 1: вкладки — функция маршрута в `ScreenFactory`
- Изменить: `commonMain/…/screen/ScreenFactory.kt:21-23` — `findTabs(route: R)`, `findRouteTabs(route: Route)`
- Изменить: `commonMain/…/screen/Screens.kt:45-47` — зовёт `findRouteTabs`
- Изменить: `desktopTest/…/host/StrataNavHostSpecData.kt:113-114` — тестовый контейнер под новую сигнатуру

Рефакторинг без изменения поведения: прежние проверки (`ScreensSpec.kt:25-27` — `findTabs(Home)` → `null`, `EntryFactorySpec`, вкладки в `StrataNavHostSpec`) под новую сигнатуру.

- [x] 1. Тест под новую сигнатуру: `StrataNavHostSpecData.kt:113-114` — свойство → функция маршрута
  ```kotlin
          override fun findTabs(route: TestRoute.Tabs): List<Route> {
              return listOf(TestRoute.Feed, TestRoute.Profile)
          }
  ```
- [x] 2. Минимальный код: `ScreenFactory.kt` — вместо стр. 21-23 и после `RouteContent`
  ```kotlin
      // Вкладки задаёт регистрация контейнера от его маршрута; обычный экран — не контейнер.
      internal open fun findTabs(route: R): List<Route>? {
          return null
      }
  ```
  ```kotlin
      internal fun findRouteTabs(route: Route): List<Route>? {
          // Как в RouteContent: фабрика взята по классу маршрута (Screens.requireFactory) — приведение к R проверено
          // реестром; подавление согласовано планом #68 (KT-DOC-7).
          @Suppress("UNCHECKED_CAST")
          return findTabs(route as R)
      }
  ```
  `Screens.kt:45-47`:
  ```kotlin
      internal fun findTabs(route: Route): List<Route>? {
          return requireFactory(route).findRouteTabs(route)
      }
  ```
- [x] 3. Запустить `./gradlew :strata-navigation:desktopTest --tests '*ScreensSpec*' --tests '*EntryFactorySpec*' --tests '*StrataNavHostSpec*'` — `BUILD SUCCESSFUL`
- [x] 4. Запустить `./gradlew :strata-navigation:check` — `BUILD SUCCESSFUL`
- [x] 5. Коммит — тест и код вместе: «Вкладки контейнера — функция его маршрута»

### Задача 2: сборщик `container<R>` и область оболочки
- Создать: `commonMain/…/screen/ContainerScope.kt` — область оболочки
- Создать: `commonMain/…/screen/LocalContainerScope.kt` — `CompositionLocal` области
- Создать: `commonMain/…/screen/ContainerBuilder.kt` — сборщик
- Создать: `commonMain/…/screen/LambdaContainerFactory.kt` — фабрика контейнера
- Создать: `desktopTest/…/screen/ContainerBuilderSpec.kt` — свойства фабрики, вкладки, отрисовка
- Изменить: `commonTest/…/screen/ScreenSpecData.kt` — данные контейнеров и области
- Изменить: `commonTest/…/TestRoute.kt` — `Flow(itemId)`
- Изменить: `desktopTest/…/host/StrataNavHostSpecData.kt:106-121` — `container<TestRoute.Tabs>`
- Изменить: `strata-navigation/api/**/*.api` — ABI-дамп

- [x] 1. Тест: `TestRoute.kt` — после `Profile`
  ```kotlin
      @Serializable
      @SerialName("flow")
      data class Flow(
          @SerialName("item_id")
          val itemId: Long,
      ) : TestRoute
  ```
  `ScreenSpecData.kt` — комментарий стр. 8 → двумя строками (до 120 символов): «// Общие данные ScreensSpec, ScreenBuilderSpec и ContainerBuilderSpec: сборщики проверяются на тех же фабриках,» и «// что регистрирует реестр.»; в конец файла (импорты `io.github.nakulov.strata.navigation.ITEM_KEY`, `io.github.nakulov.strata.navigation.Route`):
  ```kotlin
  const val INVALID_TABS_MESSAGE = "Вкладки контейнера пусты или повторяются: Tabs"

  // Мастер: первый шаг получает поле маршрута контейнера.
  fun makeFlowContainer(): ScreenFactory<TestRoute.Flow> {
      return container<TestRoute.Flow>(
          tabsFunction = { route -> listOf(TestRoute.Item(id = route.itemId)) },
          result = ResultType.of<TestResult>(),
      ) { _, _ -> }
  }

  fun makeFlowRoute(): TestRoute.Flow {
      return TestRoute.Flow(itemId = ITEM_KEY)
  }

  fun makeFlowTabs(): List<Route> {
      return listOf(TestRoute.Item(id = ITEM_KEY))
  }

  fun makeFlowRouteSerializer(): KSerializer<TestRoute.Flow> {
      return serializer<TestRoute.Flow>()
  }

  fun makeEmptyTabsContainer(): ScreenFactory<TestRoute.Tabs> {
      return container<TestRoute.Tabs>(tabsFunction = { _ -> emptyList() }) { _, _ -> }
  }

  fun makeRepeatedTabsContainer(): ScreenFactory<TestRoute.Tabs> {
      return container<TestRoute.Tabs>(tabsFunction = { _ -> listOf(TestRoute.Feed, TestRoute.Feed) }) { _, _ -> }
  }

  const val NO_CONTAINER_SCOPE_MESSAGE =
      "Нет области контейнера: оболочку рисует StrataNavHost — контейнер вызван вне хоста"
  const val CONTAINER_SLOT = "slot"

  // Оболочка рисует слот активной вкладки из области, которую дал хост.
  fun makeSlotContainer(): ScreenFactory<TestRoute.Tabs> {
      return container<TestRoute.Tabs>(tabsFunction = { _ -> listOf(TestRoute.Feed) }) { _, scope ->
          scope.Content()
      }
  }

  // Область, как её даёт хост; слот отмечает, что его нарисовали.
  fun makeSlotScope(shownSlots: MutableSet<String>): ContainerScope {
      return ContainerScope(
          containerId = TABS_ID,
          tabs = listOf(TestRoute.Feed),
          activeTab = TestRoute.Feed,
          contentAction = { shownSlots += CONTAINER_SLOT },
      )
  }

  fun makeShownSlots(): Set<String> {
      return setOf(CONTAINER_SLOT)
  }
  ```
  (импорт `io.github.nakulov.strata.navigation.TABS_ID`.)
  `desktopTest/…/screen/ContainerBuilderSpec.kt`:
  ```kotlin
  package io.github.nakulov.strata.navigation.screen

  import androidx.compose.runtime.CompositionLocalProvider
  import androidx.compose.ui.test.ExperimentalTestApi
  import androidx.compose.ui.test.runComposeUiTest
  import io.github.nakulov.kotestkit.case
  import io.github.nakulov.kotestkit.shouldReturnTest
  import io.github.nakulov.kotestkit.shouldThrowWithMessageTest
  import io.github.nakulov.kotestkit.then
  import io.github.nakulov.kotestkit.`when`
  import io.github.nakulov.kotestkit.withGivens
  import io.github.nakulov.strata.navigation.TestResult
  import io.github.nakulov.strata.navigation.TestRoute
  import io.kotest.core.spec.style.BehaviorSpec
  import io.kotest.matchers.shouldBe

  @OptIn(ExperimentalTestApi::class)
  class ContainerBuilderSpec : BehaviorSpec({
      val factory = makeFlowContainer()

      shouldReturnTest(expected = TestRoute.Flow::class) {
          factory.routeClass
      }
      shouldReturnTest(expected = makeFlowRouteSerializer()) {
          factory.routeSerializer
      }
      shouldReturnTest(expected = FullScreenPresentation) {
          factory.presentation
      }
      shouldReturnTest(expected = TestResult::class) {
          factory.resultType
              ?.resultClass
      }
      shouldReturnTest(expected = makeFlowTabs()) {
          factory.findTabs(makeFlowRoute())
      }
      withGivens(
          nameFn = { case -> "неверные вкладки: ${case.arg1}" },
          case(arg1 = "пустые", arg2 = makeEmptyTabsContainer()),
          case(arg1 = "с повтором", arg2 = makeRepeatedTabsContainer()),
      ) { _, invalidFactory ->
          shouldThrowWithMessageTest<IllegalArgumentException>(message = INVALID_TABS_MESSAGE) {
              invalidFactory.findTabs(TestRoute.Tabs)
          }
      }
      given(name = "контейнер получает область от хоста и рисует её слот") {
          val shownSlots = mutableSetOf<String>()
          val scope = makeSlotScope(shownSlots)
          `when` {
              runComposeUiTest {
                  setContent {
                      CompositionLocalProvider(LocalContainerScope provides scope) {
                          makeSlotContainer().Content(TestRoute.Tabs)
                      }
                  }
                  waitForIdle()
              }
              then {
                  shownSlots shouldBe makeShownSlots()
              }
          }
      }
      shouldThrowWithMessageTest<IllegalStateException>(message = NO_CONTAINER_SCOPE_MESSAGE) {
          runComposeUiTest {
              setContent { makeSlotContainer().Content(TestRoute.Tabs) }
              waitForIdle()
          }
      }
  })
  ```
  `StrataNavHostSpecData.kt:106-121` — фабрика-наследник → сборщик (функция `makeHostTabsFactory` используется только в `makeHostTabsScreens`, стр. 87 — становится приватной `makeHostTabsContainer`; импорты `Composable`, `Route`, `serializer` убрать, `screen.container` добавить):
  ```kotlin
  private fun makeHostTabsContainer(): ScreenFactory<TestRoute.Tabs> {
      return container<TestRoute.Tabs>(tabsFunction = { _ -> listOf(TestRoute.Feed, TestRoute.Profile) }) { _, scope ->
          scope.Content()
      }
  }
  ```
  и в `makeHostTabsScreens` (стр. 87) `makeHostTabsFactory()` → `makeHostTabsContainer()`. Приватная функция — после публичных, рядом с `makeSelectTabCommand`.
- [x] 2. Минимальный код: `ContainerScope.kt`
  ```kotlin
  package io.github.nakulov.strata.navigation.screen

  import androidx.compose.runtime.Composable
  import io.github.nakulov.strata.navigation.Route

  /**
   * Область оболочки контейнера: [tabs] — вкладки в порядке регистрации, [activeTab] — показанная, [Content] — её
   * экран. Всё — из дерева навигации: подсветка вкладки не отстаёт от содержимого. Область даёт хост.
   */
  public class ContainerScope
  internal constructor(
      internal val containerId: String,
      public val tabs: List<Route>,
      public val activeTab: Route,
      private val contentAction: @Composable () -> Unit,
  ) {

      @Composable
      public fun Content() {
          contentAction()
      }
  }
  ```
  `LocalContainerScope.kt`:
  ```kotlin
  package io.github.nakulov.strata.navigation.screen

  import androidx.compose.runtime.ProvidableCompositionLocal
  import androidx.compose.runtime.compositionLocalOf

  private const val NO_CONTAINER_SCOPE =
      "Нет области контейнера: оболочку рисует StrataNavHost — контейнер вызван вне хоста"

  // Область даёт хост вокруг записи-контейнера; меняется с активной вкладкой — поэтому не static.
  internal val LocalContainerScope: ProvidableCompositionLocal<ContainerScope> = compositionLocalOf {
      error(NO_CONTAINER_SCOPE)
  }
  ```
  `ContainerBuilder.kt`:
  ```kotlin
  package io.github.nakulov.strata.navigation.screen

  import androidx.compose.runtime.Composable
  import io.github.nakulov.strata.navigation.Route
  import kotlinx.serialization.serializer

  /**
   * Фабрика контейнера: [tabsFunction] — вкладки от маршрута контейнера, первая — стартовая;
   * `container<Tabs>(tabsFunction = { _ -> listOf(Feed, Profile) }) { _, scope -> TabsShell(scope) }`. Оболочку
   * вокруг экрана вкладки рисует хост, `scope.Content()` — экран активной вкладки. [result] — тип результата для
   * `Pop(result = …)`, снимающего контейнер. Контейнер — всегда полный экран.
   */
  public inline fun <reified R : Route> container(
      noinline tabsFunction: (R) -> List<Route>,
      result: ResultType<*>? = null,
      noinline contentConsumer: @Composable (R, ContainerScope) -> Unit,
  ): ScreenFactory<R> {
      return LambdaContainerFactory(
          routeClass = R::class,
          routeSerializer = serializer<R>(),
          resultType = result,
          tabsFunction = tabsFunction,
          contentConsumer = contentConsumer,
      )
  }
  ```
  `LambdaContainerFactory.kt`:
  ```kotlin
  package io.github.nakulov.strata.navigation.screen

  import androidx.compose.runtime.Composable
  import io.github.nakulov.strata.navigation.Route
  import kotlinx.serialization.KSerializer
  import kotlin.reflect.KClass

  private const val INVALID_TABS = "Вкладки контейнера пусты или повторяются: "

  // @PublishedApi — её создаёт inline-сборщик container<R> { … } в коде приложения. Пустые вкладки уронили бы выбор
  // стартовой, повторы — выбор стека вкладки: ошибка — сразу с именем маршрута.
  @PublishedApi
  internal class LambdaContainerFactory<R : Route>(
      routeClass: KClass<R>,
      routeSerializer: KSerializer<R>,
      resultType: ResultType<*>?,
      private val tabsFunction: (R) -> List<Route>,
      private val contentConsumer: @Composable (R, ContainerScope) -> Unit,
  ) : ScreenFactory<R>(
      routeClass = routeClass,
      routeSerializer = routeSerializer,
      resultType = resultType,
  ) {

      override fun findTabs(route: R): List<Route> {
          val tabs = tabsFunction(route)
          require(tabs.isNotEmpty() && tabs.distinct() == tabs) { INVALID_TABS + routeClass.simpleName }
          return tabs
      }

      @Composable
      override fun Content(route: R) {
          contentConsumer(route, LocalContainerScope.current)
      }
  }
  ```
- [x] 3. Запустить `./gradlew :strata-navigation:desktopTest --tests '*ContainerBuilderSpec*' --tests '*StrataNavHostSpec*'` — `BUILD SUCCESSFUL`
- [x] 4. Запустить `./gradlew :strata-navigation:updateKotlinAbi`
- [x] 5. Запустить `./gradlew :strata-navigation:check` — `BUILD SUCCESSFUL`
- [x] 6. Коммит — тест и код вместе: «Сборщик container<R> и область оболочки контейнера»

### Приёмка
- [x] Запустить `./gradlew :strata-navigation:check` — `BUILD SUCCESSFUL`
- [x] Что даёт этот PR — проверено: `container<R>` регистрирует контейнер, вкладки — от маршрута
- [x] Крайние случаи обработаны: пустые и повторяющиеся вкладки — ошибка с именем маршрута; контейнер вне хоста — ошибка `NO_CONTAINER_SCOPE` (тесты `ContainerBuilderSpec`)

## PR 2: путь контейнеров записи в дереве
**Объём:** `EntryTreeWalker.kt`, `NavigationState.kt`, `NavigationStateSpec.kt`; ≈ 3 файла

### Задача 3: `NavigationState.getContainerPath`
- Изменить: `commonMain/…/tree/EntryTreeWalker.kt` — `findContainerPathIn` и приватный `findContainerPathInTabs`
- Изменить: `commonMain/…/tree/NavigationState.kt:79-81` — `getContainerPath` после `getAllEntries`
- Изменить: `commonTest/…/tree/NavigationStateSpec.kt` — случаи пути

- [x] 1. Тест: `NavigationStateSpec.kt` — после теста `getAllEntries` вложенного контейнера (стр. 111); импорты `INNER_FEED_ID`, `makeInnerTabsEntry` уже есть, добавить нет
  ```kotlin
      withGivens(
          nameFn = { case -> "путь контейнеров: ${case.arg1}" },
          case(arg1 = HOME_ID, arg2 = emptyList<StackEntry>()),
          case(arg1 = TABS_ID, arg2 = emptyList<StackEntry>()),
          case(arg1 = ITEM_ID, arg2 = listOf(makeTreeTabsEntry())),
          case(arg1 = MISSING_ID, arg2 = emptyList<StackEntry>()),
      ) { entryId, expected ->
          shouldReturnTest(expected) {
              state.getContainerPath(entryId)
          }
      }
      shouldReturnTest(
          expected = listOf(makeNestedTabsEntry(), makeInnerTabsEntry()),
          options = TestOptions(name = "путь контейнеров — от внешнего к вложенному"),
      ) {
          makeNestedTreeState().getContainerPath(INNER_FEED_ID)
      }
  ```
  (импорт `io.github.nakulov.strata.navigation.INNER_FEED_ID` добавить.)
- [x] 2. Минимальный код: `EntryTreeWalker.kt` — после `findEntryIn` (стр. 15)
  ```kotlin
      fun findContainerPathIn(entries: List<StackEntry>, entryId: String): List<StackEntry>? {
          return entries.firstNotNullOfOrNull { entry ->
              if (entry.id == entryId) {
                  emptyList()
              } else {
                  findContainerPathInTabs(entry, entryId)
              }
          }
      }
  ```
  и после `findEntryInContainer` (стр. 88):
  ```kotlin
      private fun findContainerPathInTabs(entry: StackEntry, entryId: String): List<StackEntry>? {
          val tabs = entry.container?.tabs ?: return null
          val innerPath = tabs.firstNotNullOfOrNull { tab -> findContainerPathIn(tab.entries, entryId) }
          return innerPath?.let { path -> listOf(entry) + path }
      }
  ```
  `NavigationState.kt` — после `getAllEntries`:
  ```kotlin
      // Записи-контейнеры, в стеках которых лежит запись, — от внешнего к внутреннему; записи нет в дереве — пусто.
      internal fun getContainerPath(entryId: String): List<StackEntry> {
          return EntryTreeWalker.findContainerPathIn(root, entryId)
              .orEmpty()
      }
  ```
- [x] 3. Запустить `./gradlew :strata-navigation:desktopTest --tests '*NavigationStateSpec*'` — `BUILD SUCCESSFUL`
- [x] 4. Запустить `./gradlew :strata-navigation:check` — `BUILD SUCCESSFUL`
- [x] 5. Коммит — тест и код вместе: «Путь контейнеров записи в дереве навигации»

### Приёмка
- [x] Запустить `./gradlew :strata-navigation:check` — `BUILD SUCCESSFUL`
- [x] Что даёт этот PR — проверено: путь — от внешнего контейнера к вложенному
- [x] Крайние случаи обработаны: запись корня, сама запись-контейнер, отсутствующая запись — пустой путь

## PR 3: оболочка контейнера вокруг сцен
**Объём:** `ContainerShell.kt`, `ContainerShellScene.kt`, `CreateContainerSceneDecorator.kt`, `TreeNavEntries.kt`, `RememberTreeNavEntries.kt`, `StrataNavHost.kt`, `ContainerTestShell.kt`, `StrataNavHostSpec.kt`, `StrataNavHostSpecData.kt`; ≈ 9 файлов

### Задача 4: декоратор сцены с оболочками контейнеров
- Создать: `commonMain/…/host/ContainerShell.kt`, `ContainerShellScene.kt`, `CreateContainerSceneDecorator.kt`, `TreeNavEntries.kt`
- Изменить: `commonMain/…/host/RememberTreeNavEntries.kt:17-37` — отдаёт `TreeNavEntries`
- Изменить: `commonMain/…/host/StrataNavHost.kt:35-57` — декоратор в `NavDisplay`
- Создать: `desktopTest/…/host/ContainerTestShell.kt`
- Изменить: `desktopTest/…/host/StrataNavHostSpec.kt`, `StrataNavHostSpecData.kt`

Изменение поведения хоста: тест компилируется на старом коде (`container<R>` и `ContainerScope` — из PR 1).

- [x] 1. Падающий тест: `ContainerTestShell.kt`
  ```kotlin
  package io.github.nakulov.strata.navigation.host

  import androidx.compose.foundation.clickable
  import androidx.compose.foundation.layout.Column
  import androidx.compose.foundation.text.BasicText
  import androidx.compose.runtime.Composable
  import androidx.compose.ui.Modifier
  import androidx.compose.ui.platform.testTag
  import io.github.nakulov.strata.navigation.command.NavigationCommand
  import io.github.nakulov.strata.navigation.screen.ContainerScope

  // Оболочка контейнера для теста хоста, как RouteTestScreen — экран. Подписывает активную вкладку именем маршрута и по клику
  // выполняет tabCommand Navigator-ом записи-контейнера; под подписью — экран вкладки, всё — под тегом оболочки.
  @Composable
  fun ContainerTestShell(
      scope: ContainerScope,
      tag: String,
      tabCommand: NavigationCommand,
  ) {
      val navigator = LocalNavigator.current
      Column(modifier = Modifier.testTag(tag)) {
          BasicText(
              text = scope.activeTab.toString(),
              modifier = Modifier.clickable { navigator.execute(tabCommand) },
          )
          scope.Content()
      }
  }
  ```
  `StrataNavHostSpecData.kt` — константы к остальным и функции (публичные — перед приватными); импорты `container`, `DialogPresentation`, `ResultType`, `TestResult`, `NavigationCommand` в файле уже есть (PR 1 и стр. 12-19), новых не нужно:
  ```kotlin
  const val HOST_OUTER_SHELL_TAG = "outer-shell"
  const val HOST_INNER_SHELL_TAG = "inner-shell"
  // Подпись вкладки в ContainerTestShell — имя маршрута-объекта.
  const val HOST_FEED_TAB = "Feed"
  const val HOST_PROFILE_TAB = "Profile"

  // Вкладки в оболочке: лента открывает вложенный контейнер, профиль — диалог; оболочка по клику выбирает профиль.
  fun makeHostShellScreens(events: HostEvents): Screens {
      return Screens(
          setOf(
              makeOuterShellContainer(),
              makeInnerShellContainer(),
              makeShellFeedScreen(events),
              makeShellProfileScreen(events),
              makeShellItemScreen(events),
              makeShellPickerScreen(events),
          ),
      )
  }

  private fun makeOuterShellContainer(): ScreenFactory<TestRoute.Tabs> {
      return container<TestRoute.Tabs>(tabsFunction = { _ -> listOf(TestRoute.Feed, TestRoute.Profile) }) { _, scope ->
          ContainerTestShell(
              scope,
              HOST_OUTER_SHELL_TAG,
              NavigationCommand.SelectTab(tab = TestRoute.Profile),
          )
      }
  }

  private fun makeInnerShellContainer(): ScreenFactory<TestRoute.Flow> {
      return container<TestRoute.Flow>(tabsFunction = { route -> listOf(TestRoute.Item(id = route.itemId)) }) { _, scope ->
          ContainerTestShell(
              scope,
              HOST_INNER_SHELL_TAG,
              NavigationCommand.SelectTab(tab = TestRoute.Item(id = HOST_ITEM_KEY)),
          )
      }
  }

  private fun makeShellFeedScreen(events: HostEvents): ScreenFactory<TestRoute.Feed> {
      return screen<TestRoute.Feed> { _ ->
          RouteTestScreen(
              HOST_FEED_LABEL,
              NavigationCommand.Push(route = TestRoute.Flow(itemId = HOST_ITEM_KEY)),
              events,
          )
      }
  }

  private fun makeShellProfileScreen(events: HostEvents): ScreenFactory<TestRoute.Profile> {
      return screen<TestRoute.Profile> { _ ->
          RouteTestScreen(
              HOST_PROFILE_LABEL,
              makeOpenPickerCommand(),
              events,
          )
      }
  }

  // Элемент открывает такой же элемент: переход внутри вкладки вложенного контейнера.
  private fun makeShellItemScreen(events: HostEvents): ScreenFactory<TestRoute.Item> {
      return screen<TestRoute.Item> { _ ->
          RouteTestScreen(
              HOST_ITEM_LABEL,
              makeOpenItemCommand(),
              events,
          )
      }
  }

  private fun makeShellPickerScreen(events: HostEvents): ScreenFactory<TestRoute.Picker> {
      return screen<TestRoute.Picker>(presentation = DialogPresentation(), result = ResultType.of<TestResult>()) { _ ->
          RouteTestScreen(
              HOST_PICKER_LABEL,
              NavigationCommand.Pop(result = makeHostPickedResult()),
              events,
          )
      }
  }
  ```
  `StrataNavHostSpec.kt` — в начало спеки после `tabsHolder`:
  ```kotlin
      val shellHolder = createDetachedNavigationHolder(
          makeHostShellScreens(events),
          TestRoute.Tabs,
          logger,
      )
  ```
  и сценарии перед «два равных маршрута подряд» (импорты `hasAnyAncestor`, `hasTestTag`, `hasText` из `androidx.compose.ui.test`):
  ```kotlin
      given(name = "экран вкладки — внутри оболочки контейнера") {
          excludeRecords {
              events.equals(any())
              events.onResult(any())
              events.onExecuted(any())
          }
          `when` {
              runComposeUiTest {
                  setContent { StrataNavHost(shellHolder) }
                  waitForIdle()
                  onNode(hasText(HOST_FEED_LABEL) and hasAnyAncestor(hasTestTag(HOST_OUTER_SHELL_TAG))).assertExists()
              }
              then {
                  verifySequence { events.onShown(label = HOST_FEED_LABEL, count = HOST_FIRST_SHOW) }
              }
          }
      }
      given(name = "вкладка выбрана из оболочки — оболочка показывает новую активную вкладку") {
          excludeRecords {
              events.equals(any())
              events.onResult(any())
              events.onExecuted(any())
          }
          `when` {
              runComposeUiTest {
                  setContent { StrataNavHost(shellHolder) }
                  onNodeWithText(HOST_FEED_TAB).performClick()
                  waitForIdle()
                  onNode(hasText(HOST_PROFILE_TAB) and hasAnyAncestor(hasTestTag(HOST_OUTER_SHELL_TAG))).assertExists()
                  onNode(hasText(HOST_PROFILE_LABEL) and hasAnyAncestor(hasTestTag(HOST_OUTER_SHELL_TAG))).assertExists()
              }
              then {
                  verifySequence {
                      events.onShown(label = HOST_FEED_LABEL, count = HOST_FIRST_SHOW)
                      events.onShown(label = HOST_PROFILE_LABEL, count = HOST_FIRST_SHOW)
                  }
              }
          }
      }
      given(name = "переход внутри вкладки во вложенный контейнер — экран в двух оболочках") {
          excludeRecords {
              events.equals(any())
              events.onResult(any())
              events.onExecuted(any())
          }
          `when` {
              runComposeUiTest {
                  setContent { StrataNavHost(shellHolder) }
                  onNodeWithText(HOST_FEED_LABEL).performClick()
                  waitForIdle()
                  onNode(
                      hasText(HOST_ITEM_LABEL) and
                          hasAnyAncestor(hasTestTag(HOST_OUTER_SHELL_TAG)) and
                          hasAnyAncestor(hasTestTag(HOST_INNER_SHELL_TAG)),
                  ).assertExists()
              }
              then {
                  verifySequence {
                      events.onShown(label = HOST_FEED_LABEL, count = HOST_FIRST_SHOW)
                      events.onShown(label = HOST_ITEM_LABEL, count = HOST_FIRST_SHOW)
                  }
              }
          }
      }
      given(name = "диалог из вкладки — поверх, без оболочки") {
          excludeRecords {
              events.equals(any())
              events.onResult(any())
              events.onExecuted(any())
          }
          `when` {
              runComposeUiTest {
                  setContent { StrataNavHost(shellHolder) }
                  onNodeWithText(HOST_FEED_TAB).performClick()
                  waitForIdle()
                  onNodeWithText(HOST_PROFILE_LABEL).performClick()
                  waitForIdle()
                  onNode(hasText(HOST_PROFILE_LABEL) and hasAnyAncestor(hasTestTag(HOST_OUTER_SHELL_TAG))).assertExists()
                  onNodeWithText(HOST_PICKER_LABEL).assertExists()
                  onNode(hasText(HOST_PICKER_LABEL) and hasAnyAncestor(hasTestTag(HOST_OUTER_SHELL_TAG)))
                      .assertDoesNotExist()
              }
              then {
                  verifySequence {
                      events.onShown(label = HOST_FEED_LABEL, count = HOST_FIRST_SHOW)
                      events.onShown(label = HOST_PROFILE_LABEL, count = HOST_FIRST_SHOW)
                      events.onShown(label = HOST_PICKER_LABEL, count = HOST_FIRST_SHOW)
                  }
              }
          }
      }
  ```
- [x] 2. Запустить `./gradlew :strata-navigation:desktopTest --tests '*StrataNavHostSpec*'` — падает на проверке: `AssertionError: Failed: assertExists. Reason: Expected exactly '1' node but could not find any node that satisfies: ((Text + EditableText contains 'Лента' …) && (HasAnyAncestor …'outer-shell'))` — оболочка не рисуется; упало на компиляции или иначе — разобраться до кода
- [x] 3. Минимальный код: `ContainerShell.kt`
  ```kotlin
  package io.github.nakulov.strata.navigation.host

  import androidx.compose.runtime.Composable
  import androidx.compose.runtime.CompositionLocalProvider
  import androidx.navigation3.runtime.NavEntry
  import io.github.nakulov.strata.navigation.Route
  import io.github.nakulov.strata.navigation.screen.ContainerScope
  import io.github.nakulov.strata.navigation.screen.LocalContainerScope
  import io.github.nakulov.strata.navigation.tree.EntryContainer

  // Оболочка одного контейнера: запись-контейнер рисуется под своей областью — вкладки и активная из дерева, слот —
  // то, что внутри контейнера: следующая оболочка или экран вкладки.
  internal class ContainerShell(
      private val entry: NavEntry<Route>,
      private val containerId: String,
      private val container: EntryContainer,
  ) {

      @Composable
      fun Content(slotAction: @Composable () -> Unit) {
          val scope = ContainerScope(
              containerId = containerId,
              tabs = container.tabs.map { stack -> stack.tab },
              activeTab = container.activeTab,
              contentAction = slotAction,
          )
          CompositionLocalProvider(LocalContainerScope provides scope) {
              entry.Content()
          }
      }
  }
  ```
  `ContainerShellScene.kt`:
  ```kotlin
  package io.github.nakulov.strata.navigation.host

  import androidx.compose.runtime.Composable
  import androidx.compose.runtime.State
  import androidx.navigation3.runtime.NavEntry
  import androidx.navigation3.scene.Scene
  import io.github.nakulov.strata.navigation.Route

  // Сцена в оболочках контейнеров. Ключ, записи и метаданные — исходной сцены: NavDisplay анимирует переходы как без
  // оболочек. Оболочки читаются из State при отрисовке — активная вкладка в них всегда из текущего дерева.
  internal data class ContainerShellScene(
      private val scene: Scene<Route>,
      private val contentKey: Any,
      private val shellsState: State<Map<Any, List<ContainerShell>>>,
  ) : Scene<Route> {

      override val key: Any = scene.key
      override val entries: List<NavEntry<Route>> = scene.entries
      override val previousEntries: List<NavEntry<Route>> = scene.previousEntries
      override val metadata: Map<String, Any> = scene.metadata
      override val content: @Composable () -> Unit = {
          ShellsContent(
              shellsState.value[contentKey]
                  .orEmpty(),
          )
      }

      // Внешняя оболочка — первой; её слот — остальные оболочки, внутри последней — экран исходной сцены.
      @Composable
      private fun ShellsContent(shells: List<ContainerShell>) {
          val outerShell = shells.firstOrNull()
          if (outerShell == null) {
              scene.content()
          } else {
              outerShell.Content { ShellsContent(shells.drop(1)) }
          }
      }
  }
  ```
  `CreateContainerSceneDecorator.kt`:
  ```kotlin
  package io.github.nakulov.strata.navigation.host

  import androidx.compose.runtime.State
  import androidx.navigation3.scene.SceneDecoratorStrategy
  import io.github.nakulov.strata.navigation.Route

  // Сцену записи вкладки оборачивает в оболочки её контейнеров, сцену вне контейнеров отдаёт как есть. Оверлеи
  // (диалог) Nav3 сюда не передаёт — они рисуются поверх, без оболочки.
  internal fun createContainerSceneDecorator(
      shellsState: State<Map<Any, List<ContainerShell>>>,
  ): SceneDecoratorStrategy<Route> {
      return SceneDecoratorStrategy { scene ->
          val contentKey = scene.entries
              .last()
              .contentKey
          val shells = shellsState.value[contentKey]
              .orEmpty()
          if (shells.isEmpty()) {
              scene
          } else {
              ContainerShellScene(
                  scene = scene,
                  contentKey = contentKey,
                  shellsState = shellsState,
              )
          }
      }
  }
  ```
  `TreeNavEntries.kt`:
  ```kotlin
  package io.github.nakulov.strata.navigation.host

  import androidx.navigation3.runtime.NavEntry
  import io.github.nakulov.strata.navigation.Route

  // Записи дерева для NavDisplay: видимые записи по порядку и оболочки контейнеров вокруг каждой — по contentKey
  // записи, от внешнего контейнера к внутреннему.
  internal class TreeNavEntries(
      val visibleEntries: List<NavEntry<Route>>,
      val shellsByContentKey: Map<Any, List<ContainerShell>>,
  )
  ```
  `RememberTreeNavEntries.kt` — функция отдаёт `TreeNavEntries` (комментарий стр. 12-15 — без изменений):
  ```kotlin
  @Composable
  internal fun rememberTreeNavEntries(state: NavigationState, entryFactory: HostEntryFactory): TreeNavEntries {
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
      val entriesByContentKey = (decoratedScreens + decoratedContainers).associateBy { entry -> entry.contentKey }
      val visibleEntries = state.getVisibleEntries()
      return TreeNavEntries(
          visibleEntries = visibleEntries.map { entry -> entriesByContentKey.getValue(entry.id) },
          shellsByContentKey = visibleEntries.associate { entry ->
              entry.id to createShells(state.getContainerPath(entry.id), entriesByContentKey)
          },
      )
  }

  // В пути только записи-контейнеры: let лишь сужает тип container.
  private fun createShells(
      containerPath: List<StackEntry>,
      entriesByContentKey: Map<Any, NavEntry<Route>>,
  ): List<ContainerShell> {
      return containerPath.mapNotNull { containerEntry ->
          containerEntry.container?.let { container ->
              ContainerShell(
                  entry = entriesByContentKey.getValue(containerEntry.id),
                  containerId = containerEntry.id,
                  container = container,
              )
          }
      }
  }
  ```
  (импорт `io.github.nakulov.strata.navigation.tree.StackEntry`.)
  `StrataNavHost.kt:35-57` — записи и декоратор:
  ```kotlin
      val treeEntries = rememberTreeNavEntries(state, entryFactory)
      val visibleEntries = treeEntries.visibleEntries
      // Декоратор один на хост: NavDisplay не пересчитывает сцены по смене декоратора, поэтому оболочки он читает из
      // State при отрисовке.
      val shellsState = rememberUpdatedState(treeEntries.shellsByContentKey)
      val sceneDecorator = remember(shellsState) { createContainerSceneDecorator(shellsState) }
      val sceneStrategy = remember(sceneStrategies) { createSceneStrategy(sceneStrategies) }
  ```
  (строки `entriesById` и `visibleEntries` стр. 36-38 удалить; импорт `androidx.compose.runtime.rememberUpdatedState`), в `NavDisplay` после `sceneStrategies`:
  ```kotlin
              sceneDecoratorStrategies = listOf(sceneDecorator),
  ```
  KDoc хоста (стр. 18-24) — дополнить: «Экран вкладки контейнера — внутри оболочки контейнера, вложенный — в оболочке каждого; диалог — поверх, без оболочки.»
- [x] 4. Запустить `./gradlew :strata-navigation:desktopTest --tests '*StrataNavHostSpec*'` — `BUILD SUCCESSFUL`, прежние сценарии вкладок — тоже зелёные
- [x] 5. Запустить `./gradlew :strata-navigation:check` — `BUILD SUCCESSFUL`
- [x] 6. Коммит — тест и код вместе: «Оболочка контейнера вокруг экранов вкладок»

### Приёмка
- [x] Запустить `./gradlew :strata-navigation:check` — `BUILD SUCCESSFUL`
- [x] Что даёт этот PR — проверено: экран вкладки — в оболочке, вложенный — в двух
- [x] Крайние случаи обработаны: диалог из вкладки — без оболочки; экран вне контейнера — сцена без изменений (прежние сценарии `StrataNavHostSpec`)

## PR 4: панель оболочки на месте при переходах
**Объём:** `ContainerPanelTransition.kt`, `LocalContainerPanelTransition.kt`, `ContainerPanel.kt`, `ContainerPanelSpec.kt`, `StrataNavHost.kt`, `ContainerShellScene.kt`, `CreateContainerSceneDecorator.kt`, `ContainerTestShell.kt`, `StrataNavHostSpec.kt`, `StrataNavHostSpecData.kt`, `api/*.api`, `README.md`; ≈ 13 файлов

### Задача 5: опыт и `Modifier.containerPanel`
- Создать: `commonMain/…/host/ContainerPanelTransition.kt`, `LocalContainerPanelTransition.kt`, `ContainerPanel.kt`
- Создать: `desktopTest/…/host/ContainerPanelSpec.kt` — ошибка вне хоста
- Изменить: `commonMain/…/host/StrataNavHost.kt` — `SharedTransitionScope` вокруг `NavDisplay`
- Изменить: `commonMain/…/host/ContainerShellScene.kt`, `CreateContainerSceneDecorator.kt` — оболочки, с которыми сцену создали
- Изменить: `desktopTest/…/host/ContainerTestShell.kt` — подпись вкладки — панель
- Изменить: `desktopTest/…/host/StrataNavHostSpec.kt`, `StrataNavHostSpecData.kt` — панель и уходящий экран посреди перехода
- Изменить: `strata-navigation/api/desktop/strata-navigation.api`, `api/android/strata-navigation.api` — `containerPanel` (`updateKotlinAbi`)

Задача — и опыт решения 7: шаг 7 зелёный — флаг держит панель при смене вкладки и переходе внутри вкладки. Predictive back на desktop не проверить (`HostBackInput` — Esc без хода жеста) — ручная проверка в подзадаче «Примеры» эпика #6. Шаги 4–6 добавлены при выполнении: при смене вкладки уходящая сцена рисовалась без оболочки, и опыт с панелью падал не из-за флага (решение пользователя 2026-12-14, «Обзор решения»).

- [x] 1. Падающий тест: `StrataNavHostSpecData.kt` (импорты `slideInHorizontally`, `slideOutHorizontally`, `tween`, `IntOffset`):
  ```kotlin
  const val HOST_SLIDE_MILLIS = 400
  const val HOST_HALF_SLIDE_MILLIS = 200L
  const val HOST_OUTER_PANEL_TAG = "outer-panel"
  const val HOST_INNER_PANEL_TAG = "inner-panel"

  // Сдвиг вбок: посреди перехода оболочки старой и новой сцены смещены — панель без общего элемента уехала бы с ними.
  fun makeHostSlideTransitions(): StrataTransitions {
      return StrataTransitions(
          forwardFunction = { makeHostSlide() },
          backwardFunction = { makeHostSlide() },
          predictiveBackFunction = { _ -> makeHostSlide() },
      )
  }

  private fun makeHostSlide(): ContentTransform {
      val spec = tween<IntOffset>(durationMillis = HOST_SLIDE_MILLIS)
      val enter = slideInHorizontally(animationSpec = spec, initialOffsetX = { fullWidth -> fullWidth })
      val exit = slideOutHorizontally(animationSpec = spec, targetOffsetX = { fullWidth -> -fullWidth })
      return enter togetherWith exit
  }
  ```
  `makeOuterShellContainer` и `makeInnerShellContainer` — четвёртый, последний аргумент `ContainerTestShell`: `HOST_OUTER_PANEL_TAG` и `HOST_INNER_PANEL_TAG`.
  `ContainerTestShell.kt` — параметр `panelTag: String` последним, после `tabCommand`; подпись вкладки — панель (импорт `containerPanel` не нужен — тот же пакет):
  ```kotlin
          BasicText(
              text = scope.activeTab.toString(),
              modifier = Modifier.containerPanel(scope)
                  .testTag(panelTag)
                  .clickable { navigator.execute(tabCommand) },
          )
  ```
  На шаге 1 `containerPanel` ещё нет — вместо `Modifier.containerPanel(scope)` пиши `Modifier`, на шаге 3 замени.
  `StrataNavHostSpec.kt` — сценарии после «диалог из вкладки» (импорты `onAllNodesWithTag`, `onLast`, `assertLeftPositionInRootIsEqualTo`, `androidx.compose.ui.unit.dp`); `withGivens` — один сценарий на два перехода:
  ```kotlin
      withGivens(
          nameFn = { case -> "панель оболочки на месте посреди перехода: ${case.arg1}" },
          case(arg1 = "смена вкладки", arg2 = HOST_FEED_TAB),
          case(arg1 = "переход внутри вкладки", arg2 = HOST_FEED_LABEL),
      ) { _, clickedText ->
          excludeRecords {
              events.equals(any())
              events.onResult(any())
              events.onExecuted(any())
              events.onShown(any(), any())
          }
          `when` {
              runComposeUiTest {
                  setContent { StrataNavHost(holder = shellHolder, transitions = makeHostSlideTransitions()) }
                  waitForIdle()
                  mainClock.autoAdvance = false
                  onNodeWithText(clickedText).performClick()
                  mainClock.advanceTimeBy(HOST_HALF_SLIDE_MILLIS)
                  onAllNodesWithTag(HOST_OUTER_PANEL_TAG).onFirst()
                      .assertLeftPositionInRootIsEqualTo(0.dp)
                  onAllNodesWithTag(HOST_OUTER_PANEL_TAG).onLast()
                      .assertLeftPositionInRootIsEqualTo(0.dp)
              }
              then {
                  confirmVerified(events)
              }
          }
      }
      given(name = "переход во вложенном контейнере — панели обеих оболочек на месте") {
          excludeRecords {
              events.equals(any())
              events.onResult(any())
              events.onExecuted(any())
              events.onShown(any(), any())
          }
          `when` {
              runComposeUiTest {
                  setContent { StrataNavHost(holder = shellHolder, transitions = makeHostSlideTransitions()) }
                  onNodeWithText(HOST_FEED_LABEL).performClick()
                  waitForIdle()
                  mainClock.autoAdvance = false
                  onNodeWithText(HOST_ITEM_LABEL).performClick()
                  mainClock.advanceTimeBy(HOST_HALF_SLIDE_MILLIS)
                  onAllNodesWithTag(HOST_OUTER_PANEL_TAG).onFirst()
                      .assertLeftPositionInRootIsEqualTo(0.dp)
                  onAllNodesWithTag(HOST_OUTER_PANEL_TAG).onLast()
                      .assertLeftPositionInRootIsEqualTo(0.dp)
                  onAllNodesWithTag(HOST_INNER_PANEL_TAG).onFirst()
                      .assertLeftPositionInRootIsEqualTo(0.dp)
                  onAllNodesWithTag(HOST_INNER_PANEL_TAG).onLast()
                      .assertLeftPositionInRootIsEqualTo(0.dp)
              }
              then {
                  confirmVerified(events)
              }
          }
      }
  ```
  `desktopTest/…/host/ContainerPanelSpec.kt` — данные `makeSlotScope` — общие из `ScreenSpecData` (PR 1):
  ```kotlin
  package io.github.nakulov.strata.navigation.host

  import androidx.compose.foundation.layout.Box
  import androidx.compose.ui.Modifier
  import androidx.compose.ui.test.ExperimentalTestApi
  import androidx.compose.ui.test.runComposeUiTest
  import io.github.nakulov.kotestkit.shouldThrowWithMessageTest
  import io.github.nakulov.strata.navigation.screen.makeSlotScope
  import io.kotest.core.spec.style.BehaviorSpec

  private const val NO_PANEL_TRANSITION_MESSAGE =
      "Нет перехода панели: containerPanel работает только в оболочке StrataNavHost"

  @OptIn(ExperimentalTestApi::class)
  class ContainerPanelSpec : BehaviorSpec({
      shouldThrowWithMessageTest<IllegalStateException>(message = NO_PANEL_TRANSITION_MESSAGE) {
          runComposeUiTest {
              setContent { Box(modifier = Modifier.containerPanel(makeSlotScope(shownSlots = mutableSetOf()))) }
              waitForIdle()
          }
      }
  })
  ```
  На шаге 1 `containerPanel` ещё нет — `ContainerPanelSpec` создаётся на шаге 3 вместе с кодом (новый код, красного шага нет).
- [x] 2. Запустить `./gradlew :strata-navigation:desktopTest --tests '*StrataNavHostSpec*'` — падает на проверке: `AssertionError: Actual left is …dp, expected 0.0.dp` — панель уехала со сценой; упало иначе — разобраться до кода
- [x] 3. Минимальный код: `ContainerPanelTransition.kt`
  ```kotlin
  package io.github.nakulov.strata.navigation.host

  import androidx.compose.animation.SharedTransitionScope
  import androidx.compose.runtime.Composable
  import androidx.compose.ui.Modifier
  import androidx.navigation3.ui.LocalNavAnimatedContentScope
  import io.github.nakulov.strata.navigation.screen.ContainerScope

  private const val PANEL_KEY = "strata-container-panel:"

  // Панель — общий элемент по id контейнера: в старой и новой сцене это одна панель, она стоит на месте, пока сцена
  // анимируется. Делегирование даёт sharedElement без with (KT-FMT-7). permitTransformDuringDeferredTransition = false —
  // и в отложенной фазе predictive back панель не движется с контейнером (KDoc SharedContentConfig).
  internal class ContainerPanelTransition(
      sharedTransitionScope: SharedTransitionScope,
  ) : SharedTransitionScope by sharedTransitionScope {

      @Composable
      fun createPanelModifier(modifier: Modifier, scope: ContainerScope): Modifier {
          val contentState = rememberSharedContentState(
              key = PANEL_KEY + scope.containerId,
              config = SharedContentConfig(permitTransformDuringDeferredTransition = false),
          )
          return modifier.sharedElement(
              sharedContentState = contentState,
              animatedVisibilityScope = LocalNavAnimatedContentScope.current,
          )
      }
  }
  ```
  `LocalContainerPanelTransition.kt`:
  ```kotlin
  package io.github.nakulov.strata.navigation.host

  import androidx.compose.runtime.ProvidableCompositionLocal
  import androidx.compose.runtime.staticCompositionLocalOf

  private const val NO_PANEL_TRANSITION = "Нет перехода панели: containerPanel работает только в оболочке StrataNavHost"

  internal val LocalContainerPanelTransition: ProvidableCompositionLocal<ContainerPanelTransition> =
      staticCompositionLocalOf { error(NO_PANEL_TRANSITION) }
  ```
  `ContainerPanel.kt`:
  ```kotlin
  package io.github.nakulov.strata.navigation.host

  import androidx.compose.runtime.Composable
  import androidx.compose.ui.Modifier
  import io.github.nakulov.strata.navigation.screen.ContainerScope

  /**
   * Помечает панель оболочки контейнера [scope]: при смене вкладки и переходе внутри вкладки панель стоит на месте,
   * а экран вкладки анимируется. Работает только в оболочке, которую рисует `StrataNavHost`.
   */
  @Composable
  public fun Modifier.containerPanel(scope: ContainerScope): Modifier {
      return LocalContainerPanelTransition.current.createPanelModifier(this, scope)
  }
  ```
  `StrataNavHost.kt` — вместо `CompositionLocalProvider(LocalNavHostLifecycleOwner …) { NavDisplay(…) }` (стр. после `val hostLifecycleOwner = LocalLifecycleOwner.current` — она уже есть, не дублировать; импорт `androidx.compose.animation.SharedTransitionScope`):
  ```kotlin
      // SharedTransitionScope без своего layout: модификатор хоста остаётся у NavDisplay. В NavDisplay область не
      // передаётся — иначе Nav3 обернёт каждую запись в sharedElement, а общий элемент нужен только панели.
      SharedTransitionScope { rootModifier ->
          val panelTransition = remember(this) { ContainerPanelTransition(this) }
          CompositionLocalProvider(
              LocalNavHostLifecycleOwner provides hostLifecycleOwner,
              LocalContainerPanelTransition provides panelTransition,
          ) {
              NavDisplay(
                  entries = visibleEntries,
                  modifier = modifier.then(rootModifier),
                  sceneStrategies = listOf(sceneStrategy),
                  sceneDecoratorStrategies = listOf(sceneDecorator),
                  transitionSpec = transitions.forwardFunction,
                  popTransitionSpec = transitions.backwardFunction,
                  predictivePopTransitionSpec = transitions.predictiveBackFunction,
                  onBack = { holder.back() },
              )
          }
      }
  ```
  `ContainerTestShell.kt` — `Modifier` → `Modifier.containerPanel(scope)` (шаг 1).
- [x] 4. Попутно — находки detekt от шага 1, иначе шаг 9 красный: `StrataNavHostSpec.kt` — импорт `assertLeftPositionInRootIsEqualTo` по алфавиту, после `ExperimentalTestApi` (`ImportOrdering`); `StrataNavHostSpecData.kt` — у `ContainerTestShell(…)` в `makeOuterShellContainer` и `makeInnerShellContainer` четыре аргумента, все с именами (KT-FUN-5), например:
  ```kotlin
          ContainerTestShell(
              scope = scope,
              tag = HOST_OUTER_SHELL_TAG,
              tabCommand = NavigationCommand.SelectTab(tab = TestRoute.Profile),
              panelTag = HOST_OUTER_PANEL_TAG,
          )
  ```
  Падающий тест: `StrataNavHostSpec.kt` — сценарий после «диалог из вкладки», перед `withGivens` панели (импорты уже есть):
  ```kotlin
      given(name = "смена вкладки — уходящий экран посреди перехода в оболочке") {
          excludeRecords {
              events.equals(any())
              events.onResult(any())
              events.onExecuted(any())
              events.onShown(any(), any())
          }
          `when` {
              runComposeUiTest {
                  setContent { StrataNavHost(holder = shellHolder, transitions = makeHostSlideTransitions()) }
                  waitForIdle()
                  mainClock.autoAdvance = false
                  onNodeWithText(HOST_FEED_TAB).performClick()
                  mainClock.advanceTimeBy(HOST_HALF_SLIDE_MILLIS)
                  onNode(hasText(HOST_FEED_LABEL) and hasAnyAncestor(hasTestTag(HOST_OUTER_SHELL_TAG))).assertExists()
              }
              then {
                  confirmVerified(events)
              }
          }
      }
  ```
- [x] 5. Запустить `./gradlew :strata-navigation:desktopTest --tests '*StrataNavHostSpec*'` — падает на проверке: `AssertionError: Failed: assertExists. Reason: Expected exactly '1' node but could not find any node that satisfies: ((Text + InputText + EditableText contains 'Лента' …) && (hasAnyAncestorThat(TestTag = 'outer-shell')))` — уходящий экран посреди перехода без оболочки. С той же причиной падает «панель оболочки на месте посреди перехода: смена вкладки» (`Actual left is 19.0.dp, expected 0.0.dp`). Упало иначе — разобраться до кода
- [x] 6. Минимальный код: `ContainerShellScene.kt` — комментарий, параметры и `content` (стр. 9-26):
  ```kotlin
  // Сцена в оболочках контейнеров. Ключ, записи и метаданные — исходной сцены: NavDisplay анимирует переходы как без
  // оболочек. Оболочки читаются из State при отрисовке — активная вкладка в них всегда из текущего дерева. Карта — по
  // видимым записям: после смены вкладки записи уходящей сцены в ней нет, и сцена дорисовывает оболочки, с которыми её
  // создали, — иначе посреди перехода экран теряет оболочку, а панель — пару общего элемента.
  internal data class ContainerShellScene(
      private val scene: Scene<Route>,
      private val contentKey: Any,
      private val shellsState: State<Map<Any, List<ContainerShell>>>,
      private val shownShells: List<ContainerShell>,
  ) : Scene<Route> {

      override val key: Any = scene.key
      override val entries: List<NavEntry<Route>> = scene.entries
      override val previousEntries: List<NavEntry<Route>> = scene.previousEntries
      override val metadata: Map<String, Any> = scene.metadata
      override val content: @Composable () -> Unit = {
          ShellsContent(shellsState.value[contentKey] ?: shownShells)
      }
  ```
  `ShellsContent` не меняется. `CreateContainerSceneDecorator.kt` — оболочки, которые декоратор уже прочитал, идут в сцену (стр. 21-25):
  ```kotlin
              ContainerShellScene(
                  scene = scene,
                  contentKey = contentKey,
                  shellsState = shellsState,
                  shownShells = shells,
              )
  ```
- [x] 7. Запустить `./gradlew :strata-navigation:desktopTest --tests '*StrataNavHostSpec*' --tests '*ContainerPanelSpec*'` — `BUILD SUCCESSFUL`, сценарий шага 4 — тоже зелёный. Это и есть опыт: падает на `assertLeftPositionInRootIsEqualTo` — панель не держится в CMP 1.13.0 → ⚠️ стоп и вопрос пользователю: Compose до alpha (alpha навязывается потребителям, запись в README) или своя анимация в слоте; Compose молча не поднимать. Падает на `onFirst`/`onLast` из-за скрытой копии общего элемента — ⚠️ стоп: форма проверки — вопрос пользователю, код не менять.
- [x] 8. Запустить `./gradlew :strata-navigation:updateKotlinAbi` — в ABI `containerPanel`
- [x] 9. Запустить `./gradlew :strata-navigation:check` — `BUILD SUCCESSFUL`
- [x] 10. Коммит — тест и код вместе: «Панель оболочки контейнера стоит на месте при переходах»

### Задача 6: README — контейнер, оболочка, панель
- Изменить: `strata-navigation/README.md:46` — после абзаца «Экрану с зависимостями…» — подраздел «Контейнер»

Тест: не применим — текст документации; проверки языка не применимы.

- [x] 1. Текст: после стр. 46
  ````markdown
  ### Контейнер

  Контейнер — экран со стеками вкладок и общим UI вокруг них — оболочкой. Вкладки — функция маршрута контейнера:
  вкладки и первый шаг мастера получают поля его маршрута; первая вкладка — стартовая. `result` — тип результата для
  `Pop(result = …)`, снимающего контейнер:

  ```kotlin
  container<AppRoute.Tabs>(tabsFunction = { _ -> listOf(AppRoute.List, AppRoute.Settings) }) { _, scope ->
      TabsShell(scope)
  }
  container<AppRoute.EditFlow>(
      tabsFunction = { route -> listOf(AppRoute.EditStep(id = route.itemId)) },
      result = ResultType.of<EditResult>(),
  ) { _, scope -> scope.Content() }
  ```

  Оболочку хост рисует вокруг экрана вкладки: `scope.tabs` — вкладки, `scope.activeTab` — показанная,
  `scope.Content()` — её экран; всё — из дерева навигации. Экран вкладки анимируется переходом, а панель, помеченная
  `Modifier.containerPanel(scope)`, стоит на месте. Диалог из вкладки — поверх, без оболочки; вложенный контейнер —
  оболочка в оболочке.

  ```kotlin
  @Composable
  fun TabsShell(scope: ContainerScope) {
      val navigator = LocalNavigator.current
      Column {
          Box(modifier = Modifier.weight(1f)) {
              scope.Content()
          }
          Row(modifier = Modifier.containerPanel(scope)) {
              scope.tabs.forEach { tab ->
                  TabButton(
                      isSelected = tab == scope.activeTab,
                      onClickAction = { navigator.execute(NavigationCommand.SelectTab(tab = tab)) },
                  )
              }
          }
      }
  }
  ```

  Оболочка без логики — простой composable, как выше: Navigator записи-контейнера выбирает вкладку в своём стеке,
  повторный тап по активной — корень вкладки. Оболочка со своей логикой — `StrataScreen`: тап → действие → News →
  Router контейнера → `SelectTab(tab)`. Вкладки и активная вкладка идут в её View из `scope`, мимо `ViewState`, —
  осознанное исключение: источник правды — дерево, подсветка не отстаёт от экрана. У записи-контейнера нет
  `rememberSaveable`: во время перехода оболочка рисуется в двух сценах сразу. Состояние оболочки — из дерева или
  ViewModel контейнера.
  ````
- [x] 2. Проверка: примеры README — по API задач 1-5 (`container`, `ContainerScope.tabs/activeTab/Content`, `containerPanel`, `SelectTab(tab = …)`), `grep -n "container<\|containerPanel" strata-navigation/README.md` — 3 строки примеров и 1 текста
- [x] 3. Коммит: «README: контейнер, оболочка и панель»

### Приёмка
- [ ] Запустить `./gradlew :strata-navigation:check` — `BUILD SUCCESSFUL`
- [ ] Что даёт этот PR — проверено: панель на месте при смене вкладки и переходе внутри вкладки
- [ ] Крайние случаи обработаны: вложенный контейнер — панели обеих оболочек на месте (сценарий «переход во вложенном контейнере», ключ по id контейнера); уходящий экран при смене вкладки — в своей оболочке посреди перехода, хотя его запись уже фоновая (сценарий «смена вкладки — уходящий экран посреди перехода в оболочке», `shownShells`); `containerPanel` вне хоста — ошибка `NO_PANEL_TRANSITION` (`ContainerPanelSpec`)
- [ ] Последний блок: критерии цели из «Обзора» — по пунктам
- [ ] Документация: README `strata-navigation` — раздел «Контейнер»

## Открыто
- Держит ли `permitTransformDuringDeferredTransition = false` панель в CMP 1.13.0 — опыт, задача 5 шаг 7 — при «нет» решает пользователь
- Predictive back с панелью — ручная проверка на устройстве — подзадача «Примеры» эпика #6

## После завершения
- Ручная проверка: в подзадаче «Примеры» эпика #6 — пример «вкладки»: смена вкладки, переход внутри вкладки и predictive back жестом — панель стоит на месте, экран вкладки анимируется.
