# Экран и контейнер открываются со своим переходом

**Цель:** экран и контейнер задают свой переход при регистрации, а не только весь `StrataNavHost`.
**Архитектура:** у `ScreenFactory`, `screen` и `container` появляется параметр `transitions: StrataTransitions? = null`. Хост кладёт в запись Nav3 снимок дерева, а `TransitionSelector` сравнивает снимки двух сцен и берёт переход того, кого открыли или закрыли. Для жеста «назад» дерево «после» заранее считает `BackReducer`.
**Стек:** Kotlin Multiplatform, Compose Animation, Navigation 3 (`navigation3-ui` 1.2.0), Kotest + KotestKit, mockk.

---

## Ограничения
- `StrataTransitions` не остаётся в пакете `host`: `ScreenFactory` лежит в `screen`, а `host` уже зависит от `screen` — вышел бы цикл (COM-PKG-3).
- Не трогать: `strata-navigation/src/androidMain/kotlin/io/github/nakulov/strata/navigation/screen/ActivityBuilder.kt`, `ActivityScreenFactory.kt` — чужую Activity анимирует система.
- Не трогать: `strata-navigation-adaptive/src/commonMain` — у детали внутри двух панелей своя анимация.
<!-- Упёрся в ограничение — остановись, новый круг обсуждения с пользователем. -->

## Обзор
- Что реализуется: параметр `transitions` при регистрации и выбор перехода по дереву навигации.
- Какую проблему решает, что даёт: `Item` выезжает снизу, остальные экраны сдвигаются вбок — без своей `SceneStrategy` и без смены анимации всего приложения.
- Как встраивается: `StrataNavHost` по-прежнему отдаёт в `NavDisplay` три функции перехода, но каждая сначала спрашивает `TransitionSelector`.
- Критерии цели:
  - экран и контейнер со своим `transitions` открываются, закрываются и ведутся жестом «назад» со своим переходом;
  - контейнер едет целиком, вместе с оболочкой, на любом шаге;
  - без параметра, при смене вкладки — переход хоста;
  - верхняя запись та же (окно стало шире) — перехода нет.

## Контекст
- Задействованные файлы:
  - `strata-navigation/src/commonMain/kotlin/io/github/nakulov/strata/navigation/host/StrataNavHost.kt:90` — функции перехода для `NavDisplay`;
  - `strata-navigation/src/commonMain/kotlin/io/github/nakulov/strata/navigation/host/CreateSceneTransform.kt:13` — без перехода, если верхняя запись та же;
  - `strata-navigation/src/commonMain/kotlin/io/github/nakulov/strata/navigation/host/HostEntryFactory.kt:39` — метаданные записи Nav3;
  - `strata-navigation/src/commonMain/kotlin/io/github/nakulov/strata/navigation/holder/NavigationHolder.kt:112` — `canGoBack` уже считает «назад», не меняя дерева;
  - `strata-navigation/src/commonMain/kotlin/io/github/nakulov/strata/navigation/screen/ScreenFactory.kt:37` — описание экрана.
- Паттерны: ключи метаданных — `NavigatorKey`, `StackKey`; подпакет хоста по зоне — `host/saving`; жест в тесте — `PaneBackInput` из `strata-navigation-adaptive`.
- Зависимости: новых нет.
- Источник о жесте: `NavDisplay.kt` 1.2.0 во время жеста вызывает `predictivePopTransitionSpec` (строки 794–797), а `onBack` — после него; до этого держатель дерева не меняет. Вывод из чтения исходников, опытом проверяет тест жеста в задаче 5.

## Структура файлов
Карта пакетов `strata-navigation`:
- `io.github.nakulov.strata.navigation.host.transition` — выбор перехода между двумя сценами хоста
- Источник структуры: `COM-PKG` — в документации проекта структуры нет

Зависимости пакета: `host` → `host.transition` → `holder`, `screen`, `tree`; обратных нет.

Сокращения путей: `NAV` = `strata-navigation/src/commonMain/kotlin/io/github/nakulov/strata/navigation`, `NAV_CT` = `strata-navigation/src/commonTest/kotlin/io/github/nakulov/strata/navigation`, `NAV_DT` = `strata-navigation/src/desktopTest/kotlin/io/github/nakulov/strata/navigation`.

PR 1:
- Перенести: `NAV/host/StrataTransitions.kt` → `NAV/screen/StrataTransitions.kt` — анимации перехода
- Изменить: `NAV/host/StrataNavHost.kt:20` — импорт
- Изменить: `NAV_DT/host/StrataNavHostSpecData.kt:15` — импорт
- Изменить: `strata-screen/src/androidMain/kotlin/io/github/nakulov/strata/screen/host/StrataActivity.kt:16` — импорт
- Порождённые: `strata-navigation/api/android/strata-navigation.api`, `strata-navigation/api/desktop/strata-navigation.api`, `strata-screen/api/android/strata-screen.api`

PR 2:
- Создать: `NAV/host/transition/EntrySnapshot.kt` — запись вместе с деревом, в котором её создал хост; вход: `findRouteMissingIn(otherState: NavigationState): Route?`
- Создать: `NAV/host/transition/EntrySnapshotKey.kt` — ключ снимка в метаданных записи
- Создать: `NAV/host/transition/TransitionSelector.kt` — выбор функции перехода; входы: `selectForward(initial, target)`, `selectBackward(initial, target)`, `selectPredictiveBack(initial)`
- Изменить: `NAV/host/HostEntryFactory.kt:39` — снимок в метаданных записи
- Изменить: `NAV/host/CreateSceneTransform.kt` — переход сцены через `TransitionSelector`
- Изменить: `NAV/host/StrataNavHost.kt:90` — функции перехода
- Изменить: `NAV/holder/NavigationHolder.kt:112` — `findStateAfterBack(state): NavigationState?`
- Изменить: `NAV/screen/ScreenFactory.kt:37` — свойство `transitions`
- Изменить: `NAV/screen/StrataTransitions.kt` — KDoc
- Создать: `NAV_CT/host/transition/EntrySnapshotSpec.kt` — самая внешняя пропавшая запись
- Создать: `NAV_CT/host/transition/TransitionSelectorSpec.kt`, `TransitionSelectorSpecData.kt` — таблица «когда действует» из груминга
- Изменить: `NAV_CT/host/HostEntryFactorySpec.kt:42` — снимок в метаданных
- Изменить: `NAV_CT/holder/NavigationHolderSpec.kt:97` — дерево после «назад»
- Изменить: `NAV_DT/host/StrataNavHostSpec.kt`, `StrataNavHostSpecData.kt`, `HostBackInput.kt` — свой переход в хосте, жест
- Порождённые: оба `strata-navigation.api`

PR 3:
- Изменить: `NAV/screen/ScreenBuilder.kt`, `NAV/screen/LambdaScreenFactory.kt` — параметр у `screen`
- Изменить: `NAV/screen/ContainerBuilder.kt`, `NAV/screen/LambdaContainerFactory.kt` — параметр у `container`
- Изменить: `NAV_CT/screen/ScreenBuilderSpec.kt`, `NAV_CT/screen/ScreenSpecData.kt`, `NAV_DT/screen/ContainerBuilderSpec.kt` — параметр доходит до фабрики
- Изменить: `NAV_DT/host/StrataNavHostSpec.kt`, `StrataNavHostSpecData.kt` — контейнер едет с оболочкой
- Изменить: `strata-navigation/README.md:136`, `strata-navigation-adaptive/README.md:63` — сценарий
- Изменить: `sample/wizard/src/commonMain/kotlin/io/github/nakulov/strata/sample/wizard/WizardScreens.kt` — мастер снизу
- Изменить: `sample/tabs/src/commonMain/kotlin/io/github/nakulov/strata/sample/tabs/TabsScreens.kt` — страница сбоку
- Изменить: `WizardScreensSpec.kt`, `TabsScreensSpec.kt`; создать: `BackInputEffect.kt` в тестах обоих сэмплов — жест «назад»
- Порождённые: оба `strata-navigation.api`

## Прогресс
- `[x]` — сразу после завершения; ➕ — новая задача (только с согласия пользователя); ⚠️ — проблема или блокер.
- Отклонение от объёма — обнови план. Всё — не молча: сообщай пользователю.
- План синхронен с фактической работой.

## Обзор решения
- Подходы: из груминга — параметр `transitions` при регистрации, переход выбирает наш код по дереву навигации.
- Решения:
  - Переход задаёт самая внешняя запись, которую открыли; никого не открыли — самая внешняя закрытая; своего перехода нет или никого не открыли и не закрыли — переход хоста. Почему: контейнер открывают и закрывают командой, как экран, и едет он целиком.
  - Сравниваются верхние записи сцен, а не верх дерева. Почему: диалог поверх `Item` не должен отбирать у `Item` его переход.
  - Дерево «до» и «после» лежит в метаданных записи. Почему: сцена перехода хранит свои записи, поэтому снимок не сбивается, когда дерево меняется посреди анимации, например экран забрал результат.
  - Дерево после жеста считает `BackReducer` через `findStateAfterBack`. Почему: это чистая функция, её уже вызывает `canGoBack`. Предыдущая сцена Nav3 не нужна.
  - Снимка в записи нет (своя `SceneStrategy` заменила метаданные) — переход хоста, без ошибки.
- Как вписывается в систему: проверка «верхняя запись та же» остаётся первой, выбор перехода — после неё.
- Обратная совместимость: не нужна для импорта `StrataTransitions` — тегов выпуска в репозитории нет. Вызовы `screen`, `container` и `ScreenFactory(…)` без нового параметра компилируются как раньше.
- Запасной: закрываемый экран — по предыдущей сцене Nav3 — переходим, если тест жеста в задаче 5 покажет, что дерево к вызову уже изменилось.
- Отклонено:
  - параметр только у экранов — переход мастера был бы описан не у мастера;
  - переход как часть `Presentation` — параметр повторяется в каждом виде показа, контейнеру всё равно нужен отдельный;
  - правило на хосте по паре маршрутов — хост знал бы обо всех экранах;
  - ключи Nav3 (`NavDisplay.TransitionKey`) в метаданных — неверны контейнер, смена вкладки и ширина окна;
  - пакет `transition` для `StrataTransitions` — пакет из одного файла (COM-PKG-1).

## Технические детали
- `EntrySnapshot(state, entryId)` — в метаданных каждой записи хоста по ключу `EntrySnapshotKey`.
- Путь записи — контейнеры от внешнего к внутреннему и сама запись: `getContainerPath(entryId) + findEntry(entryId)`.
- Поток: `NavDisplay` → `createForwardTransform` / `createBackwardTransform` / `createPredictiveBackTransform` → снимки верхних записей двух сцен → `TransitionSelector` → функция экрана или хоста.
- Часть `StrataTransitions` выбирается по тому, открыли запись или закрыли, а не по тому, какую функцию спросил Nav3. Направление Nav3 важно только для перехода хоста.

## Состав работ
**Шаги реализации** (в этой кодовой базе):
- PR 1: `StrataTransitions` лежит рядом с описанием экрана
  - [x] Задача 1: перенести `StrataTransitions` в пакет `screen`
  - [x] Приёмка
- PR 2: хост показывает переход, заданный в `ScreenFactory`
  - [x] Задача 2: запись хоста несёт снимок дерева
  - [x] Задача 3: держатель считает дерево после «назад»
  - [x] Задача 4: переход выбирается по двум снимкам
  - [ ] Задача 5: хост показывает выбранный переход
  - [ ] Приёмка
- PR 3: `screen` и `container` принимают свой переход
  - [ ] Задача 6: параметр `transitions` у `screen`
  - [ ] Задача 7: параметр `transitions` у `container`
  - [ ] Задача 8: мастер в сэмпле открывается снизу
  - [ ] Задача 9: страница в сэмпле вкладок открывается сбоку
  - [ ] Задача 10: README описывает свой переход
  - [ ] Приёмка

**После завершения** (внешнее, без чекбоксов):
- ручная проверка сэмплов на Android и десктопе

## PR 1: `StrataTransitions` лежит рядом с описанием экрана
**Объём:** перенос, три импорта и три дампа API; ≈ 7 файлов

### Задача 1: перенести `StrataTransitions` в пакет `screen`
- Перенести: `NAV/host/StrataTransitions.kt` → `NAV/screen/StrataTransitions.kt`
- Изменить: `NAV/host/StrataNavHost.kt:20`, `NAV_DT/host/StrataNavHostSpecData.kt:15`, `strata-screen/src/androidMain/kotlin/io/github/nakulov/strata/screen/host/StrataActivity.kt:16`

Рефакторинг без изменения поведения: прежние случаи `StrataNavHostSpec` («свои переходы») проверяют его с новым импортом.

- [x] 1. Тест: в `StrataNavHostSpecData.kt` добавить импорт после `import io.github.nakulov.strata.navigation.screen.Screens`:
  ```kotlin
  import io.github.nakulov.strata.navigation.screen.StrataTransitions
  ```
- [x] 2. Перенести файл: `git mv strata-navigation/src/commonMain/kotlin/io/github/nakulov/strata/navigation/host/StrataTransitions.kt strata-navigation/src/commonMain/kotlin/io/github/nakulov/strata/navigation/screen/StrataTransitions.kt`. В нём заменить пакет и ссылку KDoc — иначе `screen` снова ссылался бы на `host`:
  ```kotlin
  package io.github.nakulov.strata.navigation.screen
  ```
  ```kotlin
   * Анимации переходов между экранами в `StrataNavHost`.
  ```
  В `StrataNavHost.kt` после `import io.github.nakulov.strata.navigation.holder.NavigationHolder`:
  ```kotlin
  import io.github.nakulov.strata.navigation.screen.StrataTransitions
  ```
  В `StrataActivity.kt` удалить `import io.github.nakulov.strata.navigation.host.StrataTransitions`, а после `import io.github.nakulov.strata.navigation.screen.Screens` добавить:
  ```kotlin
  import io.github.nakulov.strata.navigation.screen.StrataTransitions
  ```
- [x] 3. Запустить `./gradlew :strata-navigation:updateLegacyAbi` — `BUILD SUCCESSFUL`; затем `./gradlew :strata-screen:updateLegacyAbi` — `BUILD SUCCESSFUL`. В дампах сменился только пакет `StrataTransitions`
- [x] 4. Запустить `./gradlew :strata-navigation:desktopTest --tests '*StrataNavHostSpec*'` — `BUILD SUCCESSFUL`
- [x] 5. Запустить `./gradlew :strata-navigation:check` — `BUILD SUCCESSFUL`; затем `./gradlew :strata-screen:check` — `BUILD SUCCESSFUL`
- [x] 6. Коммит: «StrataTransitions лежит в пакете screen» — код, тест и дампы вместе

### Приёмка
- [x] Запустить `./gradlew :strata-navigation:check` — `BUILD SUCCESSFUL`
- [x] Запустить `./gradlew :strata-screen:check` — `BUILD SUCCESSFUL`
- [x] Запустить `./gradlew build` — `BUILD SUCCESSFUL`
- [x] Что даёт этот PR — проверено: `NAV/host/StrataTransitions.kt` нет, пакет `screen` не импортирует `host`
- [x] Крайние случаи обработаны: поведение переходов прежнее, случаи `StrataNavHostSpec` не менялись

## PR 2: хост показывает переход, заданный в `ScreenFactory`
**Объём:** `NAV/host/transition` — выбор перехода, `host`, `holder`, `ScreenFactory`, их спеки, два дампа; ≈ 19 файлов

### Задача 2: запись хоста несёт снимок дерева
- Создать: `NAV/host/transition/EntrySnapshot.kt`, `NAV/host/transition/EntrySnapshotKey.kt`
- Изменить: `NAV/host/HostEntryFactory.kt:39`
- Создать: `NAV_CT/host/transition/EntrySnapshotSpec.kt`
- Изменить: `NAV_CT/host/HostEntryFactorySpec.kt:42`

- [x] 1. Тест: `EntrySnapshotSpec.kt` — какая запись пропала:
  ```kotlin
  package io.github.nakulov.strata.navigation.host.transition

  import io.github.nakulov.kotestkit.TestOptions
  import io.github.nakulov.kotestkit.case
  import io.github.nakulov.kotestkit.shouldReturnTest
  import io.github.nakulov.kotestkit.withGivens
  import io.github.nakulov.strata.navigation.INNER_FEED_ID
  import io.github.nakulov.strata.navigation.ITEM_ID
  import io.github.nakulov.strata.navigation.ITEM_KEY
  import io.github.nakulov.strata.navigation.PICKER_ID
  import io.github.nakulov.strata.navigation.Route
  import io.github.nakulov.strata.navigation.TestRoute
  import io.github.nakulov.strata.navigation.makeCoveredTreeState
  import io.github.nakulov.strata.navigation.makeFeedEntry
  import io.github.nakulov.strata.navigation.makeHomeOnlyState
  import io.github.nakulov.strata.navigation.makeItemEntry
  import io.github.nakulov.strata.navigation.makeNestedTreeState
  import io.github.nakulov.strata.navigation.makeTabState
  import io.github.nakulov.strata.navigation.makeTreeState
  import io.kotest.core.spec.style.BehaviorSpec

  class EntrySnapshotSpec : BehaviorSpec({
      val itemSnapshot = EntrySnapshot(state = makeTreeState(), entryId = ITEM_ID)

      withGivens(
          nameFn = { case -> "чего нет в другом дереве: ${case.arg1}" },
          case(
              arg1 = "контейнера с экраном",
              arg2 = itemSnapshot,
              arg3 = makeHomeOnlyState(),
              arg4 = TestRoute.Tabs,
          ),
          case(
              arg1 = "экрана в контейнере",
              arg2 = itemSnapshot,
              arg3 = makeTabState(listOf(makeFeedEntry()), TestRoute.Feed),
              arg4 = TestRoute.Item(id = ITEM_KEY),
          ),
          case(
              arg1 = "вложенного контейнера — он, а не его экран",
              arg2 = EntrySnapshot(state = makeNestedTreeState(), entryId = INNER_FEED_ID),
              arg3 = makeTreeState(),
              arg4 = TestRoute.Tabs,
          ),
          case(
              arg1 = "экрана корня",
              arg2 = EntrySnapshot(state = makeCoveredTreeState(), entryId = PICKER_ID),
              arg3 = makeTreeState(),
              arg4 = TestRoute.Picker,
          ),
          case(
              arg1 = "ничего — дерево то же",
              arg2 = itemSnapshot,
              arg3 = makeTreeState(),
              arg4 = null,
          ),
          case(
              arg1 = "ничего — экран на фоновой вкладке",
              arg2 = itemSnapshot,
              arg3 = makeTabState(listOf(makeFeedEntry(), makeItemEntry()), TestRoute.Profile),
              arg4 = null,
          ),
      ) { name, snapshot, otherState, expected ->
          shouldReturnTest<Route?>(expected, options = TestOptions(name)) {
              snapshot.findRouteMissingIn(otherState)
          }
      }
  })
  ```
  В `HostEntryFactorySpec.kt` после случая «метаданные Presentation остаются» (импорты `host.transition.EntrySnapshot`, `host.transition.EntrySnapshotKey`):
  ```kotlin
      shouldReturnTest<Any?>(
          expected = EntrySnapshot(state = makeEntryFactoryState(), entryId = ENTRY_FACTORY_ID),
          options = TestOptions(name = "снимок записи и дерева — в её метаданных"),
      ) {
          entryFactory.createNavEntry(makeEntryFactoryEntry(), makeEntryFactoryState())
              .metadata[EntrySnapshotKey]
      }
  ```
- [x] 2. Минимальный код. `EntrySnapshot.kt`:
  ```kotlin
  package io.github.nakulov.strata.navigation.host.transition

  import io.github.nakulov.strata.navigation.Route
  import io.github.nakulov.strata.navigation.tree.NavigationState

  // Запись и дерево, в котором хост её создал. Сцена перехода хранит свои записи, поэтому снимки двух сцен — деревья
  // до и после команды, даже если дерево успело измениться посреди анимации.
  internal data class EntrySnapshot(
      val state: NavigationState,
      val entryId: String,
  ) {

      // Путь — от внешнего контейнера к самой записи: контейнер открывают и закрывают целиком, поэтому он важнее шага.
      fun findRouteMissingIn(otherState: NavigationState): Route? {
          val path = state.getContainerPath(entryId) + listOfNotNull(state.findEntry(entryId))
          return path.firstOrNull { entry -> otherState.findEntry(entry.id) == null }
              ?.route
      }
  }
  ```
  `EntrySnapshotKey.kt`:
  ```kotlin
  package io.github.nakulov.strata.navigation.host.transition

  import androidx.navigation3.runtime.NavMetadataKey

  // Ключ снимка в метаданных записи: по нему хост выбирает переход между двумя сценами.
  internal object EntrySnapshotKey : NavMetadataKey<EntrySnapshot>
  ```
  В `HostEntryFactory.kt` — импорты `host.transition.EntrySnapshot`, `host.transition.EntrySnapshotKey` и метаданные:
  ```kotlin
          val hostMetadata = metadata {
              put(NavigatorKey, navigator)
              put(StackKey, state.requireAddress(entry.id))
              put(EntrySnapshotKey, EntrySnapshot(state = state, entryId = entry.id))
          }
  ```
- [x] 3. Запустить `./gradlew :strata-navigation:desktopTest --tests '*EntrySnapshotSpec*' --tests '*HostEntryFactorySpec*'` — `BUILD SUCCESSFUL`
- [x] 4. Запустить `./gradlew :strata-navigation:check` — `BUILD SUCCESSFUL`
- [x] 5. Коммит: «Запись хоста хранит снимок дерева» — тест и код вместе

### Задача 3: держатель считает дерево после «назад»
- Изменить: `NAV/holder/NavigationHolder.kt:112` — `findStateAfterBack`
- Изменить: `NAV_CT/holder/NavigationHolderSpec.kt:97`

- [x] 1. Тест: после случаев «можно ли „назад“» (импорт `io.github.nakulov.strata.navigation.tree.NavigationState`):
  ```kotlin
      withGivens(
          nameFn = { case -> "дерево после «назад»: ${case.arg1}" },
          case(arg1 = "запись снята", arg2 = makeHolderBackApplied(), arg3 = makeHolderNextState()),
          case(arg1 = "возвращаться некуда", arg2 = makeHolderRejected(), arg3 = null),
      ) { name, reduction, expected ->
          shouldReturnTest<NavigationState?>(expected, options = TestOptions(name)) {
              every { backReducer.back(makeHolderStartState()) } returns reduction
              holder.findStateAfterBack(makeHolderStartState())
          }
      }
  ```
- [x] 2. Минимальный код — заменить `canGoBack` вместе с комментарием:
  ```kotlin
      // Хост спрашивает на каждой рекомпозиции: дерево не меняется, отказ не пишется в лог.
      internal fun canGoBack(state: NavigationState): Boolean {
          return findStateAfterBack(state) != null
      }

      // Каким станет дерево, если жест «назад» завершат; null — возвращаться некуда.
      internal fun findStateAfterBack(state: NavigationState): NavigationState? {
          return when (val reduction = backReducer.back(state)) {
              is Reduction.Applied -> reduction.state
              is Reduction.Rejected -> null
          }
      }
  ```
- [x] 3. Запустить `./gradlew :strata-navigation:desktopTest --tests '*NavigationHolderSpec*'` — `BUILD SUCCESSFUL`
- [x] 4. Запустить `./gradlew :strata-navigation:check` — `BUILD SUCCESSFUL`
- [x] 5. Коммит: «Держатель считает дерево после «назад»» — тест и код вместе

### Задача 4: переход выбирается по двум снимкам
- Создать: `NAV/host/transition/TransitionSelector.kt`
- Изменить: `NAV/screen/ScreenFactory.kt:37` — свойство `transitions`
- Создать: `NAV_CT/host/transition/TransitionSelectorSpec.kt`, `NAV_CT/host/transition/TransitionSelectorSpecData.kt`

- [x] 1. Тест. `TransitionSelectorSpecData.kt`:
  ```kotlin
  package io.github.nakulov.strata.navigation.host.transition

  import io.github.nakulov.strata.navigation.FEED_ID
  import io.github.nakulov.strata.navigation.HOME_ID
  import io.github.nakulov.strata.navigation.INNER_FEED_ID
  import io.github.nakulov.strata.navigation.ITEM_ID
  import io.github.nakulov.strata.navigation.ITEM_KEY
  import io.github.nakulov.strata.navigation.PICKER_ID
  import io.github.nakulov.strata.navigation.PROFILE_ID
  import io.github.nakulov.strata.navigation.TABS_ID
  import io.github.nakulov.strata.navigation.TestRoute
  import io.github.nakulov.strata.navigation.makeFeedEntry
  import io.github.nakulov.strata.navigation.makeHomeEntry
  import io.github.nakulov.strata.navigation.makeInnerFeedEntry
  import io.github.nakulov.strata.navigation.makeItemEntry
  import io.github.nakulov.strata.navigation.makePickerEntry
  import io.github.nakulov.strata.navigation.makeProfileEntry
  import io.github.nakulov.strata.navigation.screen.StrataTransitions
  import io.github.nakulov.strata.navigation.tree.EntryContainer
  import io.github.nakulov.strata.navigation.tree.NavigationState
  import io.github.nakulov.strata.navigation.tree.StackEntry
  import io.github.nakulov.strata.navigation.tree.TabStack
  import io.mockk.mockk

  const val SELECTOR_FLOW_ID = "flow"

  // Моки различаются: у лямбд без захвата был бы один экземпляр на всех, и чужой переход сошёл бы за свой.
  fun makeSelectorTransitions(): StrataTransitions {
      return StrataTransitions(
          forwardFunction = mockk(),
          backwardFunction = mockk(),
          predictiveBackFunction = mockk(),
      )
  }

  fun makeSelectorFlowRoute(): TestRoute {
      return TestRoute.Flow(itemId = ITEM_KEY)
  }

  fun makeSelectorItemRoute(): TestRoute {
      return TestRoute.Item(id = ITEM_KEY)
  }

  internal fun makeHomeSnapshot(): EntrySnapshot {
      return EntrySnapshot(state = NavigationState(root = listOf(makeHomeEntry())), entryId = HOME_ID)
  }

  internal fun makeItemSnapshot(): EntrySnapshot {
      return EntrySnapshot(state = NavigationState(root = listOf(makeHomeEntry(), makeItemEntry())), entryId = ITEM_ID)
  }

  // Поверх элемента открыт выбор на всё окно.
  internal fun makePickerOverItemSnapshot(): EntrySnapshot {
      val root = listOf(
          makeHomeEntry(),
          makeItemEntry(),
          makePickerEntry(),
      )
      return EntrySnapshot(state = NavigationState(root = root), entryId = PICKER_ID)
  }

  // Выбор — на месте элемента.
  internal fun makePickerInsteadSnapshot(): EntrySnapshot {
      return EntrySnapshot(
          state = NavigationState(root = listOf(makeHomeEntry(), makePickerEntry())),
          entryId = PICKER_ID,
      )
  }

  internal fun makePickerStackSnapshot(): EntrySnapshot {
      return EntrySnapshot(state = NavigationState(root = listOf(makePickerEntry())), entryId = PICKER_ID)
  }

  // Экран без своего перехода поверх главного.
  internal fun makeProfileSnapshot(): EntrySnapshot {
      return EntrySnapshot(
          state = NavigationState(root = listOf(makeHomeEntry(), makeProfileEntry())),
          entryId = PROFILE_ID,
      )
  }

  internal fun makeFlowFirstStepSnapshot(): EntrySnapshot {
      val root = listOf(makeHomeEntry(), makeFlowEntry(listOf(makeInnerFeedEntry())))
      return EntrySnapshot(state = NavigationState(root = root), entryId = INNER_FEED_ID)
  }

  internal fun makeFlowSecondStepSnapshot(): EntrySnapshot {
      val root = listOf(makeHomeEntry(), makeFlowEntry(listOf(makeInnerFeedEntry(), makeItemEntry())))
      return EntrySnapshot(state = NavigationState(root = root), entryId = ITEM_ID)
  }

  // Активна лента, на фоновой вкладке профиля сверху элемент.
  internal fun makeFeedTabSnapshot(): EntrySnapshot {
      return EntrySnapshot(
          state = makeTabsState(
              listOf(makeFeedEntry()),
              listOf(makeProfileEntry(), makeItemEntry()),
              TestRoute.Feed,
          ),
          entryId = FEED_ID,
      )
  }

  internal fun makeItemTabSnapshot(): EntrySnapshot {
      return EntrySnapshot(
          state = makeTabsState(
              listOf(makeFeedEntry()),
              listOf(makeProfileEntry(), makeItemEntry()),
              TestRoute.Profile,
          ),
          entryId = ITEM_ID,
      )
  }

  // На вкладке профиля элемент ещё не открыт.
  internal fun makeFeedTabOnlySnapshot(): EntrySnapshot {
      return EntrySnapshot(
          state = makeTabsState(
              listOf(makeFeedEntry()),
              listOf(makeProfileEntry()),
              TestRoute.Feed,
          ),
          entryId = FEED_ID,
      )
  }

  // Мастер открыт внутри вкладки ленты.
  internal fun makeFlowInTabSnapshot(): EntrySnapshot {
      return EntrySnapshot(
          state = makeTabsState(
              listOf(makeFeedEntry(), makeFlowEntry(listOf(makeInnerFeedEntry()))),
              listOf(makeProfileEntry()),
              TestRoute.Feed,
          ),
          entryId = INNER_FEED_ID,
      )
  }

  private fun makeFlowEntry(steps: List<StackEntry>): StackEntry {
      return StackEntry(
          id = SELECTOR_FLOW_ID,
          route = makeSelectorFlowRoute(),
          container = EntryContainer(
              tabs = listOf(TabStack(tab = TestRoute.Feed, entries = steps)),
              activeTab = TestRoute.Feed,
          ),
      )
  }

  private fun makeTabsState(
      feedEntries: List<StackEntry>,
      profileEntries: List<StackEntry>,
      activeTab: TestRoute,
  ): NavigationState {
      val tabsEntry = StackEntry(
          id = TABS_ID,
          route = TestRoute.Tabs,
          container = EntryContainer(
              tabs = listOf(
                  TabStack(tab = TestRoute.Feed, entries = feedEntries),
                  TabStack(tab = TestRoute.Profile, entries = profileEntries),
              ),
              activeTab = activeTab,
          ),
      )
      return NavigationState(root = listOf(tabsEntry))
  }
  ```
  `TransitionSelectorSpec.kt`:
  ```kotlin
  package io.github.nakulov.strata.navigation.host.transition

  import io.github.nakulov.kotestkit.TestOptions
  import io.github.nakulov.kotestkit.case
  import io.github.nakulov.kotestkit.shouldReturnTest
  import io.github.nakulov.kotestkit.withGivens
  import io.github.nakulov.strata.navigation.TestRoute
  import io.github.nakulov.strata.navigation.holder.NavigationHolder
  import io.github.nakulov.strata.navigation.screen.Screens
  import io.kotest.core.spec.IsolationMode
  import io.kotest.core.spec.style.BehaviorSpec
  import io.mockk.every
  import io.mockk.mockk

  class TransitionSelectorSpec : BehaviorSpec({
      isolationMode = IsolationMode.InstancePerRoot

      val hostTransitions = makeSelectorTransitions()
      val itemTransitions = makeSelectorTransitions()
      val pickerTransitions = makeSelectorTransitions()
      val flowTransitions = makeSelectorTransitions()
      val registeredScreens = mockk<Screens> {
          every { requireFactory(any()).transitions } returns null
          every { requireFactory(makeSelectorItemRoute()).transitions } returns itemTransitions
          every { requireFactory(TestRoute.Picker).transitions } returns pickerTransitions
          every { requireFactory(makeSelectorFlowRoute()).transitions } returns flowTransitions
      }
      val holder = mockk<NavigationHolder> {
          every { screens } returns registeredScreens
      }
      val selector = TransitionSelector(holder, hostTransitions)

      withGivens(
          nameFn = { case -> "открытие: ${case.arg1}" },
          case(
              arg1 = "экран",
              arg2 = makeHomeSnapshot(),
              arg3 = makeItemSnapshot(),
              arg4 = itemTransitions.forwardFunction,
          ),
          case(
              arg1 = "экран поверх экрана со своим переходом",
              arg2 = makeItemSnapshot(),
              arg3 = makePickerOverItemSnapshot(),
              arg4 = pickerTransitions.forwardFunction,
          ),
          case(
              arg1 = "замена экрана",
              arg2 = makeItemSnapshot(),
              arg3 = makePickerInsteadSnapshot(),
              arg4 = pickerTransitions.forwardFunction,
          ),
          case(
              arg1 = "новый стек",
              arg2 = makeItemSnapshot(),
              arg3 = makePickerStackSnapshot(),
              arg4 = pickerTransitions.forwardFunction,
          ),
          case(
              arg1 = "контейнер, а не его шаг",
              arg2 = makeHomeSnapshot(),
              arg3 = makeFlowSecondStepSnapshot(),
              arg4 = flowTransitions.forwardFunction,
          ),
          case(
              arg1 = "вложенный контейнер",
              arg2 = makeFeedTabOnlySnapshot(),
              arg3 = makeFlowInTabSnapshot(),
              arg4 = flowTransitions.forwardFunction,
          ),
          case(
              arg1 = "шаг внутри контейнера",
              arg2 = makeFlowFirstStepSnapshot(),
              arg3 = makeFlowSecondStepSnapshot(),
              arg4 = itemTransitions.forwardFunction,
          ),
          case(
              arg1 = "смена вкладки и экран на ней",
              arg2 = makeFeedTabOnlySnapshot(),
              arg3 = makeItemTabSnapshot(),
              arg4 = itemTransitions.forwardFunction,
          ),
          case(
              arg1 = "только смена вкладки",
              arg2 = makeFeedTabSnapshot(),
              arg3 = makeItemTabSnapshot(),
              arg4 = hostTransitions.forwardFunction,
          ),
          case(
              arg1 = "экран без своего перехода",
              arg2 = makeHomeSnapshot(),
              arg3 = makeProfileSnapshot(),
              arg4 = hostTransitions.forwardFunction,
          ),
          case(
              arg1 = "у прежней записи нет снимка",
              arg2 = null,
              arg3 = makeItemSnapshot(),
              arg4 = hostTransitions.forwardFunction,
          ),
          case(
              arg1 = "у новой записи нет снимка",
              arg2 = makeHomeSnapshot(),
              arg3 = null,
              arg4 = hostTransitions.forwardFunction,
          ),
      ) { name, initial, target, expected ->
          shouldReturnTest(expected, options = TestOptions(name)) {
              selector.selectForward(initial, target)
          }
      }
      withGivens(
          nameFn = { case -> "закрытие: ${case.arg1}" },
          case(
              arg1 = "экран",
              arg2 = makeItemSnapshot(),
              arg3 = makeHomeSnapshot(),
              arg4 = itemTransitions.backwardFunction,
          ),
          case(
              arg1 = "экран поверх экрана со своим переходом",
              arg2 = makePickerOverItemSnapshot(),
              arg3 = makeItemSnapshot(),
              arg4 = pickerTransitions.backwardFunction,
          ),
          case(
              arg1 = "несколько экранов — верхний",
              arg2 = makePickerOverItemSnapshot(),
              arg3 = makeHomeSnapshot(),
              arg4 = pickerTransitions.backwardFunction,
          ),
          case(
              arg1 = "контейнер на втором шаге",
              arg2 = makeFlowSecondStepSnapshot(),
              arg3 = makeHomeSnapshot(),
              arg4 = flowTransitions.backwardFunction,
          ),
          case(
              arg1 = "экран без своего перехода",
              arg2 = makeProfileSnapshot(),
              arg3 = makeHomeSnapshot(),
              arg4 = hostTransitions.backwardFunction,
          ),
      ) { name, initial, target, expected ->
          shouldReturnTest(expected, options = TestOptions(name)) {
              selector.selectBackward(initial, target)
          }
      }
      withGivens(
          nameFn = { case -> "жест «назад»: ${case.arg1}" },
          case(
              arg1 = "экран",
              arg2 = makeItemSnapshot(),
              arg3 = makeHomeSnapshot().state,
              arg4 = itemTransitions.predictiveBackFunction,
          ),
          case(
              arg1 = "контейнер на первом шаге",
              arg2 = makeFlowFirstStepSnapshot(),
              arg3 = makeHomeSnapshot().state,
              arg4 = flowTransitions.predictiveBackFunction,
          ),
          case(
              arg1 = "экран без своего перехода",
              arg2 = makeProfileSnapshot(),
              arg3 = makeHomeSnapshot().state,
              arg4 = hostTransitions.predictiveBackFunction,
          ),
          case(
              arg1 = "возвращаться некуда",
              arg2 = makeItemSnapshot(),
              arg3 = null,
              arg4 = hostTransitions.predictiveBackFunction,
          ),
      ) { name, initial, stateAfterBack, expected ->
          every { holder.findStateAfterBack(initial.state) } returns stateAfterBack
          shouldReturnTest(expected, options = TestOptions(name)) {
              selector.selectPredictiveBack(initial)
          }
      }
      shouldReturnTest(
          expected = hostTransitions.predictiveBackFunction,
          options = TestOptions(name = "жест «назад»: у записи нет снимка"),
      ) {
          selector.selectPredictiveBack(initial = null)
      }
  })
  ```
- [x] 2. Минимальный код. `ScreenFactory.kt` — строка KDoc после `@property resultType` и последний параметр конструктора:
  ```kotlin
   * @property transitions переход, с которым экран открывается, закрывается и ведётся жестом «назад»; `null` —
   * переход хоста. Экрану, показанному диалогом или bottom sheet, не действует: у них своя анимация
  ```
  ```kotlin
      public val resultType: ResultType<*>? = null,
      public val transitions: StrataTransitions? = null,
  ) {
  ```
  `TransitionSelector.kt`:
  ```kotlin
  package io.github.nakulov.strata.navigation.host.transition

  import androidx.compose.animation.AnimatedContentTransitionScope
  import androidx.compose.animation.ContentTransform
  import io.github.nakulov.strata.navigation.Route
  import io.github.nakulov.strata.navigation.holder.NavigationHolder
  import io.github.nakulov.strata.navigation.screen.StrataTransitions

  internal typealias TransitionFunction = AnimatedContentTransitionScope<*>.() -> ContentTransform
  internal typealias PredictiveBackFunction = AnimatedContentTransitionScope<*>.(swipeEdge: Int) -> ContentTransform

  // Переход задаёт тот, кого открыли, а если никого не открыли — кого закрыли. Nav3 этого не знает: он видит только
  // верхний экран сцены, без контейнеров и вкладок. Своего перехода нет или только сменилась вкладка — переход хоста.
  // Снимка нет, если своя SceneStrategy заменила метаданные записи.
  internal class TransitionSelector(
      private val holder: NavigationHolder,
      private val hostTransitions: StrataTransitions,
  ) {

      fun selectForward(initial: EntrySnapshot?, target: EntrySnapshot?): TransitionFunction {
          return findOwnFunction(initial, target) ?: hostTransitions.forwardFunction
      }

      fun selectBackward(initial: EntrySnapshot?, target: EntrySnapshot?): TransitionFunction {
          return findOwnFunction(initial, target) ?: hostTransitions.backwardFunction
      }

      // Пока жест не завершён, дерево прежнее — каким оно станет, считает держатель.
      fun selectPredictiveBack(initial: EntrySnapshot?): PredictiveBackFunction {
          val ownTransitions = initial?.let { snapshot -> findClosedByBack(snapshot) }
              ?.let { route -> findTransitions(route) }
          return ownTransitions?.predictiveBackFunction ?: hostTransitions.predictiveBackFunction
      }

      private fun findOwnFunction(initial: EntrySnapshot?, target: EntrySnapshot?): TransitionFunction? {
          if (initial == null || target == null) return null
          val openedRoute = target.findRouteMissingIn(initial.state)
          val closedRoute = initial.findRouteMissingIn(target.state)
          return when {
              openedRoute != null -> findTransitions(openedRoute)?.forwardFunction
              closedRoute != null -> findTransitions(closedRoute)?.backwardFunction
              else -> null
          }
      }

      private fun findClosedByBack(snapshot: EntrySnapshot): Route? {
          return holder.findStateAfterBack(snapshot.state)
              ?.let { stateAfterBack -> snapshot.findRouteMissingIn(stateAfterBack) }
      }

      private fun findTransitions(route: Route): StrataTransitions? {
          val screens = holder.screens
          return screens.requireFactory(route)
              .transitions
      }
  }
  ```
- [x] 3. Запустить `./gradlew :strata-navigation:updateLegacyAbi` — `BUILD SUCCESSFUL`; в дампах — `getTransitions` и новый конструктор `ScreenFactory`
- [x] 4. Запустить `./gradlew :strata-navigation:desktopTest --tests '*TransitionSelectorSpec*'` — `BUILD SUCCESSFUL`
- [x] 5. Запустить `./gradlew :strata-navigation:check` — `BUILD SUCCESSFUL`
- [x] 6. Коммит: «Переход выбирается по открытому или закрытому экрану» — тест, код и дампы вместе

### Задача 5: хост показывает выбранный переход
- Изменить: `NAV/host/CreateSceneTransform.kt`, `NAV/host/StrataNavHost.kt:90`, `NAV/screen/StrataTransitions.kt`
- Изменить: `NAV_DT/host/HostBackInput.kt`, `NAV_DT/host/StrataNavHostSpec.kt`, `NAV_DT/host/StrataNavHostSpecData.kt`

- [ ] 1. Падающий тест: свой переход при открытии, «назад» и жесте. `HostBackInput.kt` целиком:
  ```kotlin
  package io.github.nakulov.strata.navigation.host

  import androidx.navigationevent.NavigationEvent
  import androidx.navigationevent.NavigationEventInput

  /** «Назад» платформы для теста: `runComposeUiTest` не передаёт Esc в диспетчер, вход отправляет «назад» напрямую. */
  class HostBackInput : NavigationEventInput() {

      fun back() {
          dispatchOnBackCompleted()
      }

      /** Ведёт жест «назад» до [progress] и не завершает его. */
      fun swipe(progress: Float) {
          dispatchOnBackStarted(NavigationEvent())
          dispatchOnBackProgressed(NavigationEvent(progress = progress))
      }
  }
  ```
  В `StrataNavHostSpecData.kt` — импорты `androidx.compose.runtime.Composable`, `kotlinx.serialization.serializer`; константы:
  ```kotlin
  const val HOST_PREDICTIVE_BACK = "predictive-back"
  const val HOST_OWN_FORWARD = "own-forward"
  const val HOST_OWN_BACKWARD = "own-backward"
  const val HOST_OWN_PREDICTIVE_BACK = "own-predictive-back"
  const val HOST_HALF_SWIPE = 0.5f
  ```
  В `makeHostTransitions` жест тоже записывается — иначе чужой переход жеста остался бы незамеченным:
  ```kotlin
          predictiveBackFunction = { _ ->
              calledTransitions += HOST_PREDICTIVE_BACK
              makeHostFade()
          },
  ```
  Новые функции после `makeHostTransitions`:
  ```kotlin
  // Свой переход экрана: записывает вызовы в то же множество, что и переход хоста.
  fun makeOwnTransitions(calledTransitions: MutableSet<String>): StrataTransitions {
      return StrataTransitions(
          forwardFunction = {
              calledTransitions += HOST_OWN_FORWARD
              makeHostFade()
          },
          backwardFunction = {
              calledTransitions += HOST_OWN_BACKWARD
              makeHostFade()
          },
          predictiveBackFunction = { _ ->
              calledTransitions += HOST_OWN_PREDICTIVE_BACK
              makeHostFade()
          },
      )
  }

  fun makeCalledOwnTransitions(): Set<String> {
      return setOf(HOST_OWN_FORWARD, HOST_OWN_BACKWARD)
  }

  fun makeCalledOwnGesture(): Set<String> {
      return setOf(HOST_OWN_FORWARD, HOST_OWN_PREDICTIVE_BACK)
  }

  fun makeCalledTabTransitions(): Set<String> {
      return setOf(HOST_FORWARD)
  }

  fun makeOwnItemCommand(): NavigationCommand.StackCommand {
      return NavigationCommand.Push(route = TestRoute.Item(id = HOST_ITEM_KEY))
  }

  // Главный экран — с переходом хоста, элемент — со своим.
  fun makeOwnItemScreens(events: HostEvents, itemTransitions: StrataTransitions): Screens {
      return Screens(
          setOf(
              screen<TestRoute.Home> { _ ->
                  RouteTestScreen(
                      HOST_HOME_LABEL,
                      makeOpenItemCommand(),
                      events,
                  )
              },
              makeOwnItemScreen(events, itemTransitions),
          ),
      )
  }

  // Обе вкладки — со своим переходом: смена вкладки их не открывает.
  fun makeOwnTabsScreens(events: HostEvents, tabTransitions: StrataTransitions): Screens {
      return Screens(
          setOf(
              makeHostTabsContainer(),
              makeOwnFeedScreen(events, tabTransitions),
              makeOwnProfileScreen(events, tabTransitions),
          ),
      )
  }

  private fun makeOwnItemScreen(events: HostEvents, itemTransitions: StrataTransitions): ScreenFactory<TestRoute.Item> {
      return object : ScreenFactory<TestRoute.Item>(
          routeClass = TestRoute.Item::class,
          routeSerializer = serializer<TestRoute.Item>(),
          transitions = itemTransitions,
      ) {

          @Composable
          override fun Content(route: TestRoute.Item) {
              RouteTestScreen(
                  HOST_ITEM_LABEL,
                  NavigationCommand.Pop(),
                  events,
              )
          }
      }
  }

  private fun makeOwnFeedScreen(events: HostEvents, tabTransitions: StrataTransitions): ScreenFactory<TestRoute.Feed> {
      return object : ScreenFactory<TestRoute.Feed>(
          routeClass = TestRoute.Feed::class,
          routeSerializer = serializer<TestRoute.Feed>(),
          transitions = tabTransitions,
      ) {

          @Composable
          override fun Content(route: TestRoute.Feed) {
              RouteTestScreen(
                  HOST_FEED_LABEL,
                  makeSelectTabCommand(TestRoute.Profile),
                  events,
              )
          }
      }
  }

  private fun makeOwnProfileScreen(
      events: HostEvents,
      tabTransitions: StrataTransitions,
  ): ScreenFactory<TestRoute.Profile> {
      return object : ScreenFactory<TestRoute.Profile>(
          routeClass = TestRoute.Profile::class,
          routeSerializer = serializer<TestRoute.Profile>(),
          transitions = tabTransitions,
      ) {

          @Composable
          override fun Content(route: TestRoute.Profile) {
              RouteTestScreen(
                  HOST_PROFILE_LABEL,
                  makeSelectTabCommand(TestRoute.Feed),
                  events,
              )
          }
      }
  }
  ```
  В `StrataNavHostSpec.kt` после `val backInput = HostBackInput()` — общее множество вызовов: по нему экраны строятся ещё в `case`, а `InstancePerRoot` даёт каждому корневому тесту своё:
  ```kotlin
      val ownCalls = mutableSetOf<String>()
  ```
  и после случая «свои переходы» (импорты `androidx.compose.runtime.mutableStateOf`, `androidx.navigation3.scene.SceneStrategy`, `io.github.nakulov.strata.navigation.Route`):
  ```kotlin
      withGivens(
          nameFn = { case -> "свой переход — открытие и «назад»: ${case.arg1}" },
          case(arg1 = "экран", arg2 = makeOwnItemScreens(events, makeOwnTransitions(ownCalls))),
      ) { _, ownScreens ->
          val ownHolder = createDetachedNavigationHolder(
              ownScreens,
              TestRoute.Home,
              logger,
          )
          `when` {
              runComposeUiTest {
                  setContent {
                      HostBackInputEffect(backInput)
                      StrataNavHost(holder = ownHolder, transitions = makeHostTransitions(ownCalls))
                  }
                  onNodeWithText(HOST_HOME_LABEL).performClick()
                  waitForIdle()
                  backInput.back()
                  waitForIdle()
              }
              then {
                  ownCalls shouldBe makeCalledOwnTransitions()
              }
          }
      }
      given(name = "свой переход экрана — жест «назад» на полпути") {
          val calledTransitions = mutableSetOf<String>()
          val ownHolder = createDetachedNavigationHolder(
              makeOwnItemScreens(events, makeOwnTransitions(calledTransitions)),
              TestRoute.Home,
              logger,
          )
          `when` {
              runComposeUiTest {
                  setContent {
                      HostBackInputEffect(backInput)
                      StrataNavHost(holder = ownHolder, transitions = makeHostTransitions(calledTransitions))
                  }
                  onNodeWithText(HOST_HOME_LABEL).performClick()
                  waitForIdle()
                  backInput.swipe(HOST_HALF_SWIPE)
                  waitForIdle()
              }
              then {
                  calledTransitions shouldBe makeCalledOwnGesture()
              }
          }
      }
      given(name = "смена вкладки — переход хоста, а не экрана вкладки") {
          val calledTransitions = mutableSetOf<String>()
          val ownHolder = createDetachedNavigationHolder(
              makeOwnTabsScreens(events, makeOwnTransitions(calledTransitions)),
              TestRoute.Tabs,
              logger,
          )
          `when` {
              runComposeUiTest {
                  setContent {
                      StrataNavHost(holder = ownHolder, transitions = makeHostTransitions(calledTransitions))
                  }
                  onNodeWithText(HOST_FEED_LABEL).performClick()
                  waitForIdle()
              }
              then {
                  calledTransitions shouldBe makeCalledTabTransitions()
              }
          }
      }
      given(name = "экран со своим переходом показан иначе — перехода нет") {
          val calledTransitions = mutableSetOf<String>()
          val strategies = mutableStateOf<List<SceneStrategy<Route>>>(listOf(PairSceneStrategy()))
          val ownHolder = createDetachedNavigationHolder(
              makeOwnItemScreens(events, makeOwnTransitions(calledTransitions)),
              TestRoute.Home,
              logger,
          )
          ownHolder.execute(makeOwnItemCommand())
          `when` {
              runComposeUiTest {
                  setContent {
                      StrataNavHost(
                          holder = ownHolder,
                          sceneStrategies = strategies.value,
                          transitions = makeHostTransitions(calledTransitions),
                      )
                  }
                  waitForIdle()
                  strategies.value = emptyList()
                  waitForIdle()
              }
              then {
                  calledTransitions shouldBe emptySet()
              }
          }
      }
  ```
- [ ] 2. Запустить `./gradlew :strata-navigation:desktopTest --tests '*StrataNavHostSpec*'` — падают два случая — «свой переход — открытие и „назад“: экран» и «свой переход экрана — жест „назад“ на полпути»: ожидались `own-forward` и `own-backward` (`own-predictive-back`), вызваны `forward` и `backward` (`predictive-back`). Случаи про вкладку и раскладку зелёные: они держат прежнее поведение
- [ ] 3. Минимальный код. `CreateSceneTransform.kt` целиком:
  ```kotlin
  package io.github.nakulov.strata.navigation.host

  import androidx.compose.animation.AnimatedContentTransitionScope
  import androidx.compose.animation.ContentTransform
  import androidx.compose.animation.EnterTransition
  import androidx.compose.animation.ExitTransition
  import androidx.compose.animation.togetherWith
  import androidx.navigation3.runtime.NavEntry
  import androidx.navigation3.runtime.get
  import androidx.navigation3.scene.Scene
  import io.github.nakulov.strata.navigation.Route
  import io.github.nakulov.strata.navigation.host.transition.EntrySnapshot
  import io.github.nakulov.strata.navigation.host.transition.EntrySnapshotKey
  import io.github.nakulov.strata.navigation.host.transition.TransitionFunction
  import io.github.nakulov.strata.navigation.host.transition.TransitionSelector

  internal fun AnimatedContentTransitionScope<Scene<Route>>.createForwardTransform(
      selector: TransitionSelector,
  ): ContentTransform {
      return createSceneTransform(selector.selectForward(initialState.findTopSnapshot(), targetState.findTopSnapshot()))
  }

  internal fun AnimatedContentTransitionScope<Scene<Route>>.createBackwardTransform(
      selector: TransitionSelector,
  ): ContentTransform {
      return createSceneTransform(selector.selectBackward(initialState.findTopSnapshot(), targetState.findTopSnapshot()))
  }

  internal fun AnimatedContentTransitionScope<Scene<Route>>.createPredictiveBackTransform(
      selector: TransitionSelector,
      swipeEdge: Int,
  ): ContentTransform {
      val transitionFunction = selector.selectPredictiveBack(initialState.findTopSnapshot())
      return transitionFunction(this, swipeEdge)
  }

  // Верхняя запись у обеих сцен одна — это не навигация: стратегия показала те же экраны иначе, например окно стало
  // шире и список встал рядом с деталью. Такая смена — сразу, без перехода приложения.
  private fun AnimatedContentTransitionScope<Scene<Route>>.createSceneTransform(
      transitionFunction: TransitionFunction,
  ): ContentTransform {
      return if (initialState.getTopEntry().contentKey == targetState.getTopEntry().contentKey) {
          EnterTransition.None togetherWith ExitTransition.None
      } else {
          transitionFunction(this)
      }
  }

  private fun Scene<Route>.findTopSnapshot(): EntrySnapshot? {
      return getTopEntry().metadata[EntrySnapshotKey]
  }

  private fun Scene<Route>.getTopEntry(): NavEntry<Route> {
      return entries.last()
  }
  ```
  В `StrataNavHost.kt` — импорт `io.github.nakulov.strata.navigation.host.transition.TransitionSelector`; после `val sceneStrategy = …`:
  ```kotlin
      val transitionSelector = remember(holder, transitions) { TransitionSelector(holder, transitions) }
  ```
  и функции `NavDisplay`:
  ```kotlin
                  transitionSpec = { createForwardTransform(transitionSelector) },
                  popTransitionSpec = { createBackwardTransform(transitionSelector) },
                  predictivePopTransitionSpec = { swipeEdge ->
                      createPredictiveBackTransform(transitionSelector, swipeEdge)
                  },
  ```
  KDoc `@param transitions` там же:
  ```kotlin
   * @param transitions анимации переходов экранов, у которых нет своей; по умолчанию — растворение
  ```
  KDoc `StrataTransitions.kt` — разделы «Когда» и «Как работает»:
  ```kotlin
   * ### Когда
   * Переход по умолчанию, растворение, не подходит. Переход хоста действует на все экраны, переход в описании экрана
   * или контейнера — только на него.
   *
   * ### Как работает
   * Переход задаёт экран, который открыли или закрыли. Если одной командой закрыли один экран и открыли другой, переход
   * задаёт открытый. Контейнер открывается и закрывается целиком, со своим переходом, а не с переходом шага.
   *
   * Смена вкладки экран не открывает, поэтому работает переход хоста. Если верхний экран тот же, а изменилась только
   * раскладка, например окно стало шире, перехода нет.
  ```
- [ ] 4. Запустить `./gradlew :strata-navigation:desktopTest --tests '*StrataNavHostSpec*' --tests '*CreateSceneTransformSpec*'` — `BUILD SUCCESSFUL`. Случай жеста красный — остановиться и сообщить: дерево к вызову уже изменилось, нужен запасной вариант
- [ ] 5. Запустить `./gradlew :strata-navigation:check` — `BUILD SUCCESSFUL`
- [ ] 6. Коммит: «Хост показывает переход открытого или закрытого экрана» — тест и код вместе

### Приёмка
- [ ] Запустить `./gradlew :strata-navigation:check` — `BUILD SUCCESSFUL`
- [ ] Запустить `./gradlew build` — `BUILD SUCCESSFUL`
- [ ] Что даёт этот PR — проверено: `ScreenFactory(transitions = …)` действует при открытии, «назад» и жесте
- [ ] Крайние случаи обработаны: смена вкладки, та же верхняя запись, запись без снимка, экран без своего перехода

## PR 3: `screen` и `container` принимают свой переход
**Объём:** функции регистрации, их спеки, README, сэмплы `wizard` и `tabs`, два дампа; ≈ 19 файлов

### Задача 6: параметр `transitions` у `screen`
- Изменить: `NAV/screen/ScreenBuilder.kt`, `NAV/screen/LambdaScreenFactory.kt`
- Изменить: `NAV_CT/screen/ScreenBuilderSpec.kt`, `NAV_CT/screen/ScreenSpecData.kt`

- [ ] 1. Тест. В `ScreenSpecData.kt` после `makePickerStepScreen`:
  ```kotlin
  fun makeTransitionScreen(): ScreenFactory<TestRoute.Home> {
      return screen<TestRoute.Home>(transitions = StrataTransitions.default) { _ -> }
  }

  fun makeTransitionStepScreen(): ScreenFactory<TestRoute.Home> {
      return screen<TestRoute.Home>(transitions = StrataTransitions.default) { _, _ -> }
  }

  fun makeTransitionPickerScreen(): ScreenFactory<TestRoute.Picker> {
      return screen<TestRoute.Picker, TestResult>(transitions = StrataTransitions.default) { _ -> }
  }

  fun makeTransitionPickerStepScreen(): ScreenFactory<TestRoute.Picker> {
      return screen<TestRoute.Picker, TestResult>(transitions = StrataTransitions.default) { _, _ -> }
  }
  ```
  В `ScreenBuilderSpec.kt` в конец спеки:
  ```kotlin
      withGivens(
          nameFn = { case -> "свой переход: ${case.arg1}" },
          case(arg1 = "экран", arg2 = makeTransitionScreen(), arg3 = StrataTransitions.default),
          case(arg1 = "шаг контейнера", arg2 = makeTransitionStepScreen(), arg3 = StrataTransitions.default),
          case(arg1 = "экран с результатом", arg2 = makeTransitionPickerScreen(), arg3 = StrataTransitions.default),
          case(
              arg1 = "шаг контейнера с результатом",
              arg2 = makeTransitionPickerStepScreen(),
              arg3 = StrataTransitions.default,
          ),
          case(arg1 = "не задан", arg2 = makePickerScreen(), arg3 = null),
      ) { name, transitionFactory, expected ->
          shouldReturnTest(expected, options = TestOptions(name)) {
              transitionFactory.transitions
          }
      }
  ```
- [ ] 2. Минимальный код. `LambdaScreenFactory.kt` — параметр после `resultType` и передача в `ScreenFactory`:
  ```kotlin
      resultType: ResultType<*>?,
      transitions: StrataTransitions?,
      private val contentConsumer: @Composable (R, ViewModelStoreOwner) -> Unit,
  ) : ScreenFactory<R>(
      routeClass = routeClass,
      routeSerializer = routeSerializer,
      presentation = presentation,
      resultType = resultType,
      transitions = transitions,
  ) {
  ```
  `ScreenBuilder.kt` — у всех четырёх `screen` параметр после `presentation`:
  ```kotlin
      presentation: Presentation = FullScreenPresentation,
      transitions: StrataTransitions? = null,
  ```
  и строка KDoc после `@param presentation`:
  ```kotlin
   * @param transitions переход, с которым экран открывается, закрывается и ведётся жестом «назад»; `null` — переход
   * хоста. Экрану, показанному диалогом или bottom sheet, не действует: у них своя анимация
  ```
  Две функции с одним параметром лямбды передают его дальше:
  ```kotlin
      return screen<R>(presentation, transitions) { route, _ -> contentConsumer(route) }
  ```
  ```kotlin
      return screen<R, O>(presentation, transitions) { route, _ -> contentConsumer(route) }
  ```
  Две функции с `LambdaScreenFactory(…)` — строкой после `resultType = …`:
  ```kotlin
          transitions = transitions,
  ```
- [ ] 3. Запустить `./gradlew :strata-navigation:updateLegacyAbi` — `BUILD SUCCESSFUL`; в дампах — новый конструктор `LambdaScreenFactory`
- [ ] 4. Запустить `./gradlew :strata-navigation:desktopTest --tests '*ScreenBuilderSpec*'` — `BUILD SUCCESSFUL`
- [ ] 5. Запустить `./gradlew :strata-navigation:check` — `BUILD SUCCESSFUL`
- [ ] 6. Коммит: «screen принимает свой переход» — тест, код и дампы вместе

### Задача 7: параметр `transitions` у `container`
- Изменить: `NAV/screen/ContainerBuilder.kt`, `NAV/screen/LambdaContainerFactory.kt`
- Изменить: `NAV_CT/screen/ScreenSpecData.kt`, `NAV_DT/screen/ContainerBuilderSpec.kt`, `NAV_DT/host/StrataNavHostSpec.kt`, `NAV_DT/host/StrataNavHostSpecData.kt`

- [ ] 1. Тест. В `ScreenSpecData.kt` после `makeFlowContainer`:
  ```kotlin
  fun makeTransitionContainer(): ScreenFactory<TestRoute.Tabs> {
      return container<TestRoute.Tabs>(
          tabsFunction = { _ -> listOf(TestRoute.Feed) },
          transitions = StrataTransitions.default,
      ) { _, _ -> }
  }

  fun makeTransitionFlowContainer(): ScreenFactory<TestRoute.Flow> {
      return container<TestRoute.Flow, TestResult>(
          tabsFunction = { _ -> listOf(TestRoute.Feed) },
          transitions = StrataTransitions.default,
      ) { _, _ -> }
  }
  ```
  В `ContainerBuilderSpec.kt` после случая «контейнер без результата»:
  ```kotlin
      withGivens(
          nameFn = { case -> "свой переход: ${case.arg1}" },
          case(arg1 = "контейнер", arg2 = makeTransitionContainer(), arg3 = StrataTransitions.default),
          case(
              arg1 = "контейнер с результатом",
              arg2 = makeTransitionFlowContainer(),
              arg3 = StrataTransitions.default,
          ),
          case(arg1 = "не задан", arg2 = makeFlowContainer(), arg3 = null),
      ) { name, transitionFactory, expected ->
          shouldReturnTest(expected, options = TestOptions(name)) {
              transitionFactory.transitions
          }
      }
  ```
  В `StrataNavHostSpecData.kt` после `makeOwnTabsScreens`:
  ```kotlin
  // Главный экран открывает мастер со своим переходом; у шага мастера перехода нет.
  fun makeOwnFlowScreens(events: HostEvents, flowTransitions: StrataTransitions): Screens {
      return Screens(
          setOf(
              screen<TestRoute.Home> { _ ->
                  RouteTestScreen(
                      HOST_HOME_LABEL,
                      NavigationCommand.Push(route = TestRoute.Flow(itemId = HOST_ITEM_KEY)),
                      events,
                  )
              },
              makeOwnFlowContainer(flowTransitions),
              makeShellItemScreen(events),
          ),
      )
  }

  private fun makeOwnFlowContainer(flowTransitions: StrataTransitions): ScreenFactory<TestRoute.Flow> {
      return container<TestRoute.Flow>(
          tabsFunction = { route -> listOf(TestRoute.Item(id = route.itemId)) },
          transitions = flowTransitions,
      ) { _, scope ->
          ContainerTestShell(
              scope = scope,
              tag = HOST_INNER_SHELL_TAG,
              tabCommand = NavigationCommand.SelectTab(tab = TestRoute.Item(id = HOST_ITEM_KEY)),
              panelTag = HOST_INNER_PANEL_TAG,
          )
      }
  }
  ```
  В `StrataNavHostSpec.kt` — второй `case` в `withGivens` «свой переход — открытие и „назад“» из задачи 5:
  ```kotlin
          case(arg1 = "контейнер", arg2 = makeOwnFlowScreens(events, makeOwnTransitions(ownCalls))),
  ```
  и после случаев задачи 5 (импорты `androidx.compose.ui.test.getUnclippedBoundsInRoot`, `androidx.compose.ui.test.onNodeWithTag`, `io.kotest.matchers.comparables.shouldBeGreaterThan`):
  ```kotlin
      given(name = "контейнер открывается сбоку — оболочка едет вместе с шагом") {
          val flowHolder = createDetachedNavigationHolder(
              makeOwnFlowScreens(events, makeHostSlideTransitions()),
              TestRoute.Home,
              logger,
          )
          `when` {
              runComposeUiTest {
                  setContent { StrataNavHost(flowHolder) }
                  waitForIdle()
                  mainClock.autoAdvance = false
                  onNodeWithText(HOST_HOME_LABEL).performClick()
                  mainClock.advanceTimeBy(HOST_HALF_SLIDE_MILLIS)
                  then {
                      val panelBounds = onNodeWithTag(HOST_INNER_PANEL_TAG).getUnclippedBoundsInRoot()
                      panelBounds.left shouldBeGreaterThan 0.dp
                  }
              }
          }
      }
  ```
- [ ] 2. Минимальный код. `LambdaContainerFactory.kt`:
  ```kotlin
      resultType: ResultType<*>?,
      transitions: StrataTransitions?,
      private val tabsFunction: (R) -> List<Route>,
      private val contentConsumer: @Composable (R, ContainerScope) -> Unit,
  ) : ScreenFactory<R>(
      routeClass = routeClass,
      routeSerializer = routeSerializer,
      resultType = resultType,
      transitions = transitions,
  ) {
  ```
  `ContainerBuilder.kt` — у обеих `container` параметр после `tabsFunction`, строка KDoc после `@param tabsFunction` и аргумент после `resultType = …`:
  ```kotlin
      noinline tabsFunction: (R) -> List<Route>,
      transitions: StrataTransitions? = null,
  ```
  ```kotlin
   * @param transitions переход, с которым контейнер открывается, закрывается и ведётся жестом «назад» — целиком, вместе
   * с оболочкой, на любом шаге; `null` — переход хоста. Экраны внутри контейнера открываются со своими переходами
  ```
  ```kotlin
          transitions = transitions,
  ```
- [ ] 3. Запустить `./gradlew :strata-navigation:updateLegacyAbi` — `BUILD SUCCESSFUL`; в дампах — новый конструктор `LambdaContainerFactory`
- [ ] 4. Запустить `./gradlew :strata-navigation:desktopTest --tests '*ContainerBuilderSpec*' --tests '*StrataNavHostSpec*'` — `BUILD SUCCESSFUL`
- [ ] 5. Запустить `./gradlew :strata-navigation:check` — `BUILD SUCCESSFUL`
- [ ] 6. Коммит: «container принимает свой переход» — тест, код и дампы вместе

### Задача 8: мастер в сэмпле открывается снизу
- Изменить: `sample/wizard/src/commonMain/kotlin/io/github/nakulov/strata/sample/wizard/WizardScreens.kt`
- Изменить: `sample/wizard/src/desktopTest/kotlin/io/github/nakulov/strata/sample/wizard/WizardScreensSpec.kt`
- Создать: `sample/wizard/src/desktopTest/kotlin/io/github/nakulov/strata/sample/wizard/BackInputEffect.kt` — подключение входа «назад»

- [ ] 1. Падающий тест: жест «назад» на полпути сдвигает мастер вниз. `BackInputEffect.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.wizard

  import androidx.compose.runtime.Composable
  import androidx.compose.runtime.DisposableEffect
  import androidx.navigationevent.NavigationEventInput
  import androidx.navigationevent.compose.LocalNavigationEventDispatcherOwner

  // Подключает input к диспетчеру «назад» композиции на время её жизни: на десктопе жеста нет.
  @Composable
  internal fun BackInputEffect(input: NavigationEventInput) {
      val owner = checkNotNull(LocalNavigationEventDispatcherOwner.current) { "Нет владельца диспетчера «назад»" }
      val dispatcher = owner.navigationEventDispatcher
      DisposableEffect(dispatcher, input) {
          dispatcher.addInput(input)
          onDispose { dispatcher.removeInput(input) }
      }
  }
  ```
  В `WizardScreensSpec.kt` в конец спеки (импорты `androidx.compose.ui.test.getUnclippedBoundsInRoot`, `androidx.navigationevent.DirectNavigationEventInput`, `androidx.navigationevent.NavigationEvent`, `io.kotest.matchers.comparables.shouldBeGreaterThan`):
  ```kotlin
      given(name = "жест «назад» на первом шаге — мастер уходит вниз") {
          val backInput = DirectNavigationEventInput()
          `when` {
              runComposeUiTest {
                  setContent {
                      BackInputEffect(backInput)
                      StrataNavHost(holder)
                  }
                  onNodeWithText(OPEN_WIZARD_TEXT).performClick()
                  waitForIdle()
                  val settledBounds = onNodeWithText(FIRST_NEXT_TEXT).getUnclippedBoundsInRoot()
                  backInput.backStarted(NavigationEvent())
                  backInput.backProgressed(NavigationEvent(progress = 0.5f))
                  waitForIdle()
                  then {
                      val draggedBounds = onNodeWithText(FIRST_NEXT_TEXT).getUnclippedBoundsInRoot()
                      draggedBounds.top shouldBeGreaterThan settledBounds.top
                      onNodeWithText(OPEN_WIZARD_TEXT).assertExists()
                  }
              }
          }
      }
  ```
- [ ] 2. Запустить `./gradlew :sample:wizard:desktopTest --tests '*WizardScreensSpec*'` — падает новый случай на `shouldBeGreaterThan`: мастер растворяется на месте, `top` не изменился
- [ ] 3. Минимальный код в `WizardScreens.kt` — импорты `androidx.compose.animation.ContentTransform`, `androidx.compose.animation.fadeIn`, `androidx.compose.animation.fadeOut`, `androidx.compose.animation.slideInVertically`, `androidx.compose.animation.slideOutVertically`, `androidx.compose.animation.togetherWith`, `io.github.nakulov.strata.navigation.screen.StrataTransitions`; контейнер:
  ```kotlin
      return container<WizardRoute, WizardResult>(
          tabsFunction = { _ -> listOf(steps.first()) },
          transitions = createWizardTransitions(),
      ) { _, scope ->
  ```
  и функции после `createContainer`:
  ```kotlin
  // Мастер выезжает снизу и уходит вниз целиком, с заголовком; шаги внутри — с переходом хоста.
  private fun createWizardTransitions(): StrataTransitions {
      return StrataTransitions(
          forwardFunction = {
              slideInVertically(initialOffsetY = { fullHeight -> fullHeight }) togetherWith fadeOut()
          },
          backwardFunction = { createWizardClosing() },
          predictiveBackFunction = { _ -> createWizardClosing() },
      )
  }

  private fun createWizardClosing(): ContentTransform {
      return fadeIn() togetherWith slideOutVertically(targetOffsetY = { fullHeight -> fullHeight })
  }
  ```
- [ ] 4. Запустить `./gradlew :sample:wizard:desktopTest --tests '*WizardScreensSpec*'` — `BUILD SUCCESSFUL`
- [ ] 5. Запустить `./gradlew :sample:wizard:check` — `BUILD SUCCESSFUL`
- [ ] 6. Коммит: «Мастер в сэмпле открывается снизу» — тест и код вместе

### Задача 9: страница в сэмпле вкладок открывается сбоку
- Изменить: `sample/tabs/src/commonMain/kotlin/io/github/nakulov/strata/sample/tabs/TabsScreens.kt`
- Изменить: `sample/tabs/src/desktopTest/kotlin/io/github/nakulov/strata/sample/tabs/TabsScreensSpec.kt`
- Создать: `sample/tabs/src/desktopTest/kotlin/io/github/nakulov/strata/sample/tabs/BackInputEffect.kt` — подключение входа «назад»

- [ ] 1. Падающий тест: жест «назад» на полпути сдвигает страницу вбок. `BackInputEffect.kt` — как в задаче 8, с пакетом `io.github.nakulov.strata.sample.tabs`.
  В `TabsScreensSpec.kt` в конец спеки (те же импорты, что в задаче 8):
  ```kotlin
      given(name = "жест «назад» на глубине — страница уходит вбок") {
          val backInput = DirectNavigationEventInput()
          `when` {
              runComposeUiTest {
                  setContent {
                      BackInputEffect(backInput)
                      StrataNavHost(holder)
                  }
                  onNodeWithText(DEEPER_TEXT).performClick()
                  waitForIdle()
                  val settledBounds = onNodeWithText(FIRST_DEEPER_TEXT).getUnclippedBoundsInRoot()
                  backInput.backStarted(NavigationEvent())
                  backInput.backProgressed(NavigationEvent(progress = 0.5f))
                  waitForIdle()
                  then {
                      val draggedBounds = onNodeWithText(FIRST_DEEPER_TEXT).getUnclippedBoundsInRoot()
                      draggedBounds.left shouldBeGreaterThan settledBounds.left
                      onNodeWithText(FIRST_ROOT_TEXT).assertExists()
                  }
              }
          }
      }

      given(name = "«назад» на глубине — страница закрыта") {
          `when` {
              runComposeUiTest {
                  setContent { StrataNavHost(holder) }
                  onNodeWithText(DEEPER_TEXT).performClick()
                  runOnIdle { holder.back() }
                  waitForIdle()
                  then {
                      onNodeWithText(FIRST_ROOT_TEXT).assertExists()
                      onNodeWithText(FIRST_DEEPER_TEXT).assertDoesNotExist()
                  }
              }
          }
      }
  ```
- [ ] 2. Запустить `./gradlew :sample:tabs:desktopTest --tests '*TabsScreensSpec*'` — падает случай жеста на `shouldBeGreaterThan`: страница растворяется на месте, `left` не изменился. Случай «страница закрыта» зелёный: он держит прежнее поведение
- [ ] 3. Минимальный код в `TabsScreens.kt` — импорты `androidx.compose.animation.ContentTransform`, `androidx.compose.animation.fadeIn`, `androidx.compose.animation.fadeOut`, `androidx.compose.animation.slideInHorizontally`, `androidx.compose.animation.slideOutHorizontally`, `androidx.compose.animation.togetherWith`, `io.github.nakulov.strata.navigation.screen.StrataTransitions`; страница:
  ```kotlin
          screen<PageRoute>(transitions = createPageTransitions()) { route ->
  ```
  и функции после `createContainer`:
  ```kotlin
  // Страница — и корень вкладки, и экран внутри неё: вглубь она выезжает сбоку, а смена вкладки остаётся переходом хоста.
  private fun createPageTransitions(): StrataTransitions {
      return StrataTransitions(
          forwardFunction = {
              slideInHorizontally(initialOffsetX = { fullWidth -> fullWidth }) togetherWith fadeOut()
          },
          backwardFunction = { createPageClosing() },
          predictiveBackFunction = { _ -> createPageClosing() },
      )
  }

  private fun createPageClosing(): ContentTransform {
      return fadeIn() togetherWith slideOutHorizontally(targetOffsetX = { fullWidth -> fullWidth })
  }
  ```
- [ ] 4. Запустить `./gradlew :sample:tabs:desktopTest --tests '*TabsScreensSpec*'` — `BUILD SUCCESSFUL`
- [ ] 5. Запустить `./gradlew :sample:tabs:check` — `BUILD SUCCESSFUL`
- [ ] 6. Коммит: «Страница в сэмпле вкладок открывается сбоку» — тест и код вместе

### Задача 10: README описывает свой переход
- Изменить: `strata-navigation/README.md:136`, `strata-navigation-adaptive/README.md:63`

Тест: не применим — текст без логики; проверки языка — тоже.

- [ ] 1. В `strata-navigation/README.md` абзацы «Свои `SceneStrategy` проверяются…» и «Переход — только между…» заменить на:
  ````markdown
  Свои `SceneStrategy` проверяются после диалога. Переходы всех экранов задаёт `StrataNavHost(transitions = …)`; по
  умолчанию экраны растворяются друг в друге. Экрану или контейнеру нужен свой переход — он задаётся при регистрации:

  ```kotlin
  screen<AppRoute.Item>(
      transitions = StrataTransitions(
          forwardFunction = { slideInVertically { height -> height } togetherWith fadeOut() },
          backwardFunction = { fadeIn() togetherWith slideOutVertically { height -> height } },
          predictiveBackFunction = { _ -> fadeIn() togetherWith slideOutVertically { height -> height } },
      ),
  ) { route -> ItemScreen(route.id) }
  ```

  Переход задаёт тот, кого открыли или закрыли; открыли один экран вместо другого — открытый. Контейнер едет целиком,
  вместе с оболочкой, а шаг внутри него — со своим переходом. Смена вкладки экран не открывает — работает переход хоста.
  У диалога, bottom sheet и чужой Activity анимация своя.

  Переход — только между разными верхними записями. Стратегия показала ту же верхнюю запись иначе (окно стало шире, и
  список встал рядом с деталью) — раскладка меняется сразу, без анимации.
  ````
- [ ] 2. В `strata-navigation-adaptive/README.md` строку «Обычный экран поверх пары и узкое окно — переходы приложения из `StrataTransitions`.» заменить на:
  ```markdown
  Обычный экран поверх пары и узкое окно — переход самого экрана, а если его нет — переход хоста.
  ```
- [ ] 3. Коммит: «README описывает свой переход экрана»

### Приёмка
- [ ] Запустить `./gradlew :strata-navigation:check` — `BUILD SUCCESSFUL`
- [ ] Запустить `./gradlew build` — `BUILD SUCCESSFUL`
- [ ] Что даёт этот PR — проверено: `transitions` принимают все четыре `screen` и обе `container`
- [ ] Крайние случаи обработаны: без параметра — `null` и переход хоста; контейнер едет с оболочкой
- [ ] Критерии цели из «Обзора» — по пунктам
- [ ] Документация: README `strata-navigation` и `strata-navigation-adaptive`, KDoc `StrataTransitions`, `StrataNavHost`, `ScreenFactory`, `screen`, `container`

## Открыто
- нет

## После завершения
- Ручная проверка на Android, сэмпл «мастер»: открыть — выезжает снизу с заголовком; вести жест «назад» на первом шаге — уходит вниз; отменить на полпути — возвращается на место; пройти до третьего шага и завершить — мастер уходит вниз целиком.
- Ручная проверка на Android, сэмпл «вкладки»: «Глубже» — страница выезжает сбоку, панель стоит на месте; жест «назад» и его отмена на полпути; сменить вкладку, на которой открыта глубокая страница, — растворение, а не сдвиг.
- То же на десктопе (`./gradlew :sample:app-desktop:run`), без жеста: «назад» — клавишей Esc.
