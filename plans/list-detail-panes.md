# Список и деталь рядом на широком окне

**Цель:** на окне от 840 dp экран-список и открытая над ним деталь стоят рядом, на узком — по одному.
**Архитектура:** новый артефакт `strata-navigation-adaptive`: две роли экрана (`ListPanePresentation`, `DetailPanePresentation`) и своя `SceneStrategy`, которая выбирает пару по верхней записи стека. Рисует пару `ListDetailPaneScaffold` из `adaptive-layout`, смену детали и жест «назад» анимирует своя правая панель. `StrataNavHost` получает правило: верхняя запись та же — перехода нет.
**Стек:** Kotlin Multiplatform (Android, desktop), Compose Multiplatform 1.13.0, Navigation 3 1.2.0, `adaptive-layout` 1.3.0, KotestKit, mockk.

---

## Ограничения
- Типы Google (`PaneScaffoldDirective`, `ThreePaneScaffoldValue`) — не в публичном API: библиотека экспериментальная.
- Без `adaptive-navigation3`: её стратегия берёт последний список и последнюю деталь независимо и не знает про `StackKey`.
- Основной код модуля не зависит от Material3; в `desktopTest` зависимость на `strata-navigation-material3` допустима.
- Пара — только из одного стека (равный `StackKey`).
- Не делать: экран поверх детали по команде из списка — задача #116, идёт после #109.
<!-- Упёрся в ограничение — остановись, новый круг обсуждения с пользователем. -->

## Обзор
- Что реализуется: артефакт `strata-navigation-adaptive`, правило перехода в `StrataNavHost`, пример `sample/list-detail` в демо Android и десктопа.
- Какую проблему решает, что даёт: на планшете, складном и десктопе деталь не закрывает список; приложение описывает только роли экранов.
- Как встраивается: стратегия передаётся в `StrataNavHost(sceneStrategies = …)`, как `rememberBottomSheetStrategy()`; дерево навигации и команды не меняются.
- Критерии цели:
  - к1: пару выбирает верхняя запись — все стеки груминга, включая список во вкладке и деталь в корне;
  - к2: 839 dp — один экран, 840 и 1200 dp — два;
  - к3: «назад» снимает одну запись: настройки → письмо → заглушка, в корне и на нестартовой вкладке;
  - к4: жест «назад» на паре: предпросмотр, отмена, завершение; `shownRoutes` по ходу жеста не меняется;
  - к5: смена детали: список не пересоздаётся, ViewModel старой детали закрывается после анимации, быстрые тапы не оставляют лишних;
  - к6: смена ширины — без перехода, ViewModel и введённое сохраняются;
  - к7: sheet поверх пары — пара видна;
  - к8: README модуля: версия adaptive, ссылка на деталь, готовая команда списка, экран без роли;
  - к9: `sample/list-detail` работает в демо Android и десктопа.

## Контекст
- Задействованные файлы:
  - `strata-navigation/src/commonMain/kotlin/io/github/nakulov/strata/navigation/host/StrataNavHost.kt:77` — `transitionSpec` и `popTransitionSpec` для `NavDisplay`
  - `strata-navigation/README.md:132` — параметры хоста; `:136` — готовая стратегия sheet
  - `settings.gradle.kts:67`, `gradle/libs.versions.toml:8` — модули и версии
  - `sample/app-android`, `sample/app-desktop` — демо, куда подключаются примеры
- Паттерны: модуль стратегии — `strata-navigation-material3` (`BottomSheetPresentation`, `rememberBottomSheetStrategy()`, UI-спека на десктопе); пример — `sample/tabs` (экраны без MVI, панель с `containerPanel`).
- Зависимости: `StackKey` и `OnSelf` (#120), `LocalRoutesAbove`, `testNavigationHolder` из `strata-navigation-test`.
- Опыты до плана (пройдены в копии проекта): предпросмотр жеста не меняет `shownRoutes`; смена ширины без правила в хосте растворяет экран (через 64 мс список почти прозрачен), с правилом — сразу на месте. Код плана собран и прогнан там же: `check` зелёный после каждого PR и после задачи 2; «красные» прогоны дали указанные в задачах причины.

## Структура файлов
Карта пакетов `strata-navigation-adaptive`:
- `io.github.nakulov.strata.navigation.adaptive.presentation` — роли экранов в паре
- `io.github.nakulov.strata.navigation.adaptive.scene` — показ пары
- Источник структуры: `COM-PKG` банка; те же зоны у `strata-navigation-material3`

Карта пакетов `sample/list-detail`:
- `io.github.nakulov.strata.sample.list.detail` — вход примера для приложений
- `….navigation` — маршруты примера
- `….shell` — оболочка с панелью вкладок
- `….list` — экран списка
- `….detail` — экраны правой панели
- Источник структуры: `COM-PKG` банка

PR 1 — правило перехода в хосте (5 файлов):
- Создать: `strata-navigation/src/commonMain/kotlin/io/github/nakulov/strata/navigation/host/CreateSceneTransform.kt` — выбирает переход между сценами; вход: `createSceneTransform(transitionFunction): ContentTransform`
- Изменить: `strata-navigation/src/commonMain/kotlin/io/github/nakulov/strata/navigation/host/StrataNavHost.kt:77` — переходы через `createSceneTransform`
- Создать: `strata-navigation/src/desktopTest/kotlin/io/github/nakulov/strata/navigation/host/CreateSceneTransformSpec.kt`, `CreateSceneTransformSpecData.kt` — та же верхняя запись и сменившаяся
- Изменить: `strata-navigation/README.md:134` — правило для приложений

PR 2 — список и деталь рядом (20 файлов):
- Изменить: `gradle/libs.versions.toml:8`, `settings.gradle.kts:68` — библиотека и модуль
- Создать: `strata-navigation-adaptive/build.gradle.kts` — сборка модуля
- Создать (порождается): `strata-navigation-adaptive/api/android/strata-navigation-adaptive.api`, `strata-navigation-adaptive/api/desktop/strata-navigation-adaptive.api` — дампы публичного API
- Создать: `strata-navigation-adaptive/src/commonMain/kotlin/io/github/nakulov/strata/navigation/adaptive/presentation/ListPanePresentation.kt` — роль «список»
- Создать: `…/presentation/DetailPanePresentation.kt` — роль «деталь»
- Создать: `…/presentation/DetailPaneKey.kt` — ключ роли «деталь» в metadata
- Создать: `strata-navigation-adaptive/src/commonMain/kotlin/io/github/nakulov/strata/navigation/adaptive/scene/ListDetailPanes.kt` — содержимое панелей
- Создать: `…/scene/FindListDetailPanes.kt` — выбор пары; вход: `findListDetailPanes(entries): ListDetailPanes?`
- Создать: `…/scene/ListDetailSceneStrategy.kt` — решает, хватает ли ширины
- Создать: `…/scene/ListDetailScene.kt` — раскладка двух панелей
- Создать: `…/scene/RememberListDetailStrategy.kt` — вход приложения; `rememberListDetailStrategy(): SceneStrategy<Route>`
- Создать: `strata-navigation-adaptive/src/commonTest/kotlin/io/github/nakulov/strata/navigation/adaptive/scene/FindListDetailPanesSpec.kt`, `FindListDetailPanesSpecData.kt` — стеки груминга
- Создать: `strata-navigation-adaptive/src/desktopTest/kotlin/io/github/nakulov/strata/navigation/adaptive/scene/RememberListDetailStrategySpec.kt`, `RememberListDetailStrategySpecData.kt` — ширина, «назад», sheet, смена ширины
- Создать: `…/scene/PaneTestRoute.kt`, `PaneTestScreen.kt`, `PaneTestHost.kt` (`desktopTest`) — маршруты, экран и хост теста

PR 3 — проявление детали и жест «назад» (11 файлов):
- Создать: `strata-navigation-adaptive/src/commonMain/kotlin/io/github/nakulov/strata/navigation/adaptive/scene/DetailPane.kt` — правая панель; вход: `DetailPane(detail, previousDetail, placeholderAction, onBackAction)`
- Изменить: `…/scene/ListDetailScene.kt`, `…/scene/ListDetailSceneStrategy.kt` — деталь под верхней и «назад» доходят до панели
- Создать: `strata-navigation-adaptive/src/desktopTest/kotlin/io/github/nakulov/strata/navigation/adaptive/scene/DetailPaneSpec.kt`, `DetailPaneSpecData.kt` — жест и смена детали
- Создать: `…/scene/PaneBackInput.kt`, `PaneBackInputEffect.kt` (`desktopTest`) — жест «назад» для теста
- Создать: `…/scene/PaneEvents.kt`, `PaneTestViewModel.kt` (`desktopTest`) — жизнь ViewModel экранов теста
- Создать: `strata-navigation-adaptive/README.md` — как подключить и как ведёт себя пара
- Изменить: `strata-navigation/README.md:141` — ссылка на готовую стратегию

PR 4 — пример в демо (19 файлов):
- Изменить: `settings.gradle.kts` — модуль примера
- Создать: `sample/list-detail/build.gradle.kts`; в `sample/list-detail/src/commonMain/kotlin/io/github/nakulov/strata/sample/list/detail/`: `ListDetailScreens.kt` (вход: `createListDetailScreens(): Set<ScreenFactory<*>>`), `navigation/ListDetailRoute.kt`, `shell/ListDetailShell.kt`, `list/ItemList.kt`, `detail/ItemDetail.kt`, `detail/ItemSettings.kt`, `detail/EmptyItem.kt`
- Создать: `sample/list-detail/src/desktopTest/kotlin/io/github/nakulov/strata/sample/list/detail/ListDetailScreensSpec.kt`, `ListDetailScreensSpecData.kt` — замена детали, подсветка, вкладки, узкое окно
- Изменить: `sample/app-android/build.gradle.kts`, `MainActivity.kt`, `navigation/DemoScreens.kt` — пример в демо Android
- Изменить: `sample/app-desktop/build.gradle.kts`, `DemoApp.kt`, `navigation/DemoScreens.kt`, `DemoAppSpec.kt`, `DemoAppSpecData.kt` — пример в демо десктопа

## Прогресс
- `[x]` — сразу после завершения; ➕ — новая задача (только с согласия пользователя); ⚠️ — проблема или блокер.
- Отклонение от объёма — обнови план. Всё — не молча: сообщай пользователю.
- План синхронен с фактической работой.

## Обзор решения
- Подходы: из груминга — своя стратегия и сцена, раскладка Google.
- Решения:
  - Решает верхняя запись. Деталь — вниз через другие детали того же стека до ближайшего списка; встретился обычный экран или дно — деталь на всё окно. Список — он и заглушка. Почему: рядом не окажется чужая деталь.
  - Порог — из `calculatePaneScaffoldDirective`: две панели от 840 dp ширины окна; от 1200 dp тоже две. Почему: то же условие, что у других приложений.
  - Ключ сцены — список. Почему: при смене детали `NavDisplay` видит ту же сцену, и список стоит на месте.
  - «Назад» при открытой детали ловит правая панель. Почему: сцены до и после «назад» для `NavDisplay` одинаковы по ключу, и жест показал бы мгновенную замену.
  - Правило «верхняя запись та же — без перехода» — в хосте, отдельным PR (решено при плане). Почему: на узком окне сцену рисует сам Navigation 3, и из стратегии отличить смену ширины от навигации нельзя.
  - Четыре PR, long-ветка (решено при плане).
- Как вписывается в систему: стратегия стоит в списке рядом с sheet; sheet и диалог в выборе пары не участвуют и рисуются поверх.
- Обратная совместимость: публичный API `strata-navigation` не меняется; новое поведение хоста видно только стратегиям, которые показывают одну верхнюю запись по-разному.
- Обработка ошибок: не применима — стратегия только показывает экраны, экран без роли занимает всё окно.
- Запасной: всё своё на `Row` — переходим, если `adaptive-layout` сломает раскладку в новой версии или не обойдёт сгиб на складном эмуляторе.
- Отклонено:
  - обёртка над стратегией Google — подгонка под её внутреннее устройство, после обновления рядом молча окажется чужой экран;
  - параметр порога — никто не просил, добавить можно позже, не ломая;
  - считать место под панели вместо окна — появление бокового меню само переключало бы раскладку;
  - мгновенная замена детали — жесту «назад» нечего показать;
  - параметр анимации панелей — никто не просил;
  - список на всё окно, пока деталь не открыта, — при первом тапе резко сужается;
  - достраивать список под деталь — стратегия не знает маршрут;
  - пропускать обычный экран между списком и деталью — «назад» ведёт на экран, которого не было видно;
  - один артефакт с sheet — приложению без Material3 он не нужен.

## Технические детали
- Структуры данных: `ListDetailPanes(list, presentation, detail?)`; роль лежит в `NavEntry.metadata` под ключом `ListPanePresentation.Key` или `DetailPaneKey`.
- Параметры: растворение детали — 300 мс; порог — 840 dp.
- Поток: `StrataNavHost` → `ListDetailSceneStrategy.calculateScene(entries)` → `findListDetailPanes` → `ListDetailScene` → `ListDetailPaneScaffold` → `DetailPane`. Пары нет или окно узкое — `null`, запись показывает следующая стратегия.
- Material3: `adaptive-layout` 1.3.0 его не тянет — в `desktopRuntimeClasspath` модуля `material3` нет (проверено `./gradlew :strata-navigation-adaptive:dependencies --configuration desktopRuntimeClasspath` в копии проекта).
- README модуля — в PR 3, когда поведение окончательное: ветка long, в `dev` модуль без README не попадёт.
- Окно теста: мок `WindowInfo` (`makeWindowInfo`) подменяет `LocalWindowInfo`, из него размер читает `currentWindowAdaptiveInfoV2()`; плотность в `runComposeUiTest` — 1, пиксели равны dp. В `sample/list-detail` размер задаёт `runSkikoComposeUiTest(size = …)`.
- Дампы API: `updateLegacyAbi` и `check` — двумя запусками: в одном Gradle ругается на неявную зависимость задач.

## Состав работ
**Шаги реализации** (в этой кодовой базе):
- PR 1: хост не анимирует смену раскладки
  - [x] Задача 1: Та же верхняя запись — без перехода
  - [x] Приёмка
- PR 2: список и деталь стоят рядом на широком окне
  - [x] Задача 2: Роли экранов и выбор пары
  - [x] Задача 3: Показ пары
  - [x] Приёмка
- PR 3: деталь сменяется плавно
  - [x] Задача 4: Правая панель с проявлением и жестом «назад»
  - [x] Приёмка
- PR 4: пример «список + деталь» в демо
  - [x] Задача 5: Модуль `sample/list-detail`
  - [x] Задача 6: Пример в демо Android и десктопа
  - [x] Приёмка

**После завершения** (внешнее, без чекбоксов):
- Ручная проверка на Android, складном эмуляторе и десктопе — раздел «После завершения» в конце плана

## PR 1: хост не анимирует смену раскладки
**Объём:** `strata-navigation` — правило перехода, спека, README; ≈ 5 файлов

### Задача 1: Та же верхняя запись — без перехода
- Создать: `strata-navigation/src/desktopTest/kotlin/io/github/nakulov/strata/navigation/host/CreateSceneTransformSpec.kt`, `CreateSceneTransformSpecData.kt` — та же верхняя запись и сменившаяся
- Создать: `strata-navigation/src/commonMain/kotlin/io/github/nakulov/strata/navigation/host/CreateSceneTransform.kt` — выбор перехода
- Изменить: `strata-navigation/src/commonMain/kotlin/io/github/nakulov/strata/navigation/host/StrataNavHost.kt:77` — переходы через правило
- Изменить: `strata-navigation/README.md:134` — правило

`PairSceneStrategy`, `TestRoute`, `createDetachedNavigationHolder` уже есть в тестах и коде модуля.

Тест на `popTransitionSpec` не пишется: pop в Navigation 3 — это новый список записей, короче старого и его префикс, поэтому верхняя запись при pop всегда меняется, и правило «та же верхняя запись» в этом направлении не срабатывает. Состояние недостижимо; правило в `popTransitionSpec` стоит ради симметрии с `transitionSpec`.

- [x] 1. Падающий тест: стратегия показала ту же верхнюю запись иначе — старой сцены нет сразу; верхняя сменилась — переход идёт

  `CreateSceneTransformSpecData.kt`:
  ```kotlin
  package io.github.nakulov.strata.navigation.host

  import androidx.compose.foundation.text.BasicText
  import io.github.nakulov.strata.navigation.TestRoute
  import io.github.nakulov.strata.navigation.command.NavigationCommand
  import io.github.nakulov.strata.navigation.screen.Screens
  import io.github.nakulov.strata.navigation.screen.screen

  const val TRANSFORM_LIST = "Список"
  const val TRANSFORM_ITEM = "Элемент"

  // Начало перехода: растворение длится 300 мс, уходящий экран ещё на месте.
  const val TRANSFORM_START_MILLIS = 64L

  fun makeTransformScreens(): Screens {
      return Screens(
          setOf(
              screen<TestRoute.Feed> { _ -> BasicText(text = TRANSFORM_LIST) },
              screen<TestRoute.Item> { _ -> BasicText(text = TRANSFORM_ITEM) },
          ),
      )
  }

  fun makeTransformOpenItem(): NavigationCommand.StackCommand {
      return NavigationCommand.Push(route = TestRoute.Item(id = 1))
  }
  ```

  `CreateSceneTransformSpec.kt`:
  ```kotlin
  package io.github.nakulov.strata.navigation.host

  import androidx.compose.runtime.mutableStateOf
  import androidx.compose.ui.test.ExperimentalTestApi
  import androidx.compose.ui.test.onNodeWithText
  import androidx.compose.ui.test.runComposeUiTest
  import androidx.navigation3.scene.SceneStrategy
  import io.github.nakulov.kotestkit.then
  import io.github.nakulov.kotestkit.`when`
  import io.github.nakulov.strata.navigation.Route
  import io.github.nakulov.strata.navigation.StrataNavigationTestApi
  import io.github.nakulov.strata.navigation.TestRoute
  import io.github.nakulov.strata.navigation.holder.createDetachedNavigationHolder
  import io.github.nakulov.strata.navigation.log.StrataNavigationLogger
  import io.kotest.core.spec.IsolationMode
  import io.kotest.core.spec.style.BehaviorSpec
  import io.mockk.mockk

  @OptIn(ExperimentalTestApi::class, StrataNavigationTestApi::class)
  class CreateSceneTransformSpec : BehaviorSpec({
      isolationMode = IsolationMode.InstancePerRoot

      // Мок без заглушек: предупреждение держателя роняет тест.
      val logger = mockk<StrataNavigationLogger>()
      val holder = createDetachedNavigationHolder(
          makeTransformScreens(),
          TestRoute.Feed,
          logger,
      )
      val strategies = mutableStateOf<List<SceneStrategy<Route>>>(listOf(PairSceneStrategy()))

      given(name = "стратегия показала ту же верхнюю запись иначе") {
          holder.execute(makeTransformOpenItem())
          `when` {
              runComposeUiTest {
                  setContent { StrataNavHost(holder = holder, sceneStrategies = strategies.value) }
                  waitForIdle()
                  onNodeWithText(TRANSFORM_LIST).assertExists()
                  mainClock.autoAdvance = false
                  strategies.value = emptyList()
                  mainClock.advanceTimeBy(TRANSFORM_START_MILLIS)
                  then {
                      onNodeWithText(TRANSFORM_LIST).assertDoesNotExist()
                      onNodeWithText(TRANSFORM_ITEM).assertExists()
                  }
              }
          }
      }

      given(name = "верхняя запись сменилась") {
          strategies.value = emptyList()
          `when` {
              runComposeUiTest {
                  setContent { StrataNavHost(holder = holder, sceneStrategies = strategies.value) }
                  waitForIdle()
                  mainClock.autoAdvance = false
                  holder.execute(makeTransformOpenItem())
                  mainClock.advanceTimeBy(TRANSFORM_START_MILLIS)
                  then {
                      onNodeWithText(TRANSFORM_LIST).assertExists()
                      onNodeWithText(TRANSFORM_ITEM).assertExists()
                  }
              }
          }
      }
  })
  ```
- [x] 2. Запустить `./gradlew :strata-navigation:desktopTest --tests '*CreateSceneTransformSpec*'` — падает случай «стратегия показала ту же верхнюю запись иначе»: `Failed: assertDoesNotExist`; второй случай зелёный
- [x] 3. Минимальный код

  `CreateSceneTransform.kt`:
  ```kotlin
  package io.github.nakulov.strata.navigation.host

  import androidx.compose.animation.AnimatedContentTransitionScope
  import androidx.compose.animation.ContentTransform
  import androidx.compose.animation.EnterTransition
  import androidx.compose.animation.ExitTransition
  import androidx.compose.animation.togetherWith
  import androidx.navigation3.scene.Scene
  import io.github.nakulov.strata.navigation.Route

  // Верхняя запись у обеих сцен одна — это не навигация: стратегия показала те же экраны иначе, например окно стало
  // шире и список встал рядом с деталью. Такая смена — сразу, без перехода приложения.
  internal fun AnimatedContentTransitionScope<Scene<Route>>.createSceneTransform(
      transitionFunction: AnimatedContentTransitionScope<*>.() -> ContentTransform,
  ): ContentTransform {
      return if (initialState.getTopKey() == targetState.getTopKey()) {
          EnterTransition.None togetherWith ExitTransition.None
      } else {
          transitionFunction()
      }
  }

  private fun Scene<Route>.getTopKey(): Any {
      return entries.last()
          .contentKey
  }
  ```

  `StrataNavHost.kt`, вызов `NavDisplay`:
  ```kotlin
  // было
                  transitionSpec = transitions.forwardFunction,
                  popTransitionSpec = transitions.backwardFunction,
  // стало
                  transitionSpec = { createSceneTransform(transitions.forwardFunction) },
                  popTransitionSpec = { createSceneTransform(transitions.backwardFunction) },
  ```
  `predictivePopTransitionSpec` не меняется: жест «назад» всегда меняет верхнюю запись.

  `strata-navigation/README.md`, после абзаца «`StrataNavHost(holder, modifier, sceneStrategies, transitions)`…», отдельным абзацем:
  ```markdown
  Переход — только между разными верхними записями. Стратегия показала ту же верхнюю запись иначе (окно стало шире, и
  список встал рядом с деталью) — раскладка меняется сразу, без анимации.
  ```
- [x] 4. Запустить `./gradlew :strata-navigation:desktopTest --tests '*CreateSceneTransformSpec*'` — `BUILD SUCCESSFUL`
- [x] 5. Запустить `./gradlew :strata-navigation:check` — `BUILD SUCCESSFUL`
- [x] 6. Коммит — тест и код вместе

### Приёмка
- [x] Запустить `./gradlew check` — `BUILD SUCCESSFUL`
- [x] Что даёт этот PR — проверено: та же верхняя запись показана иначе без перехода
- [x] Крайние случаи обработаны: сменилась верхняя запись — переход приложения остался
- [x] Документация: `strata-navigation/README.md` — правило перехода

## PR 2: список и деталь стоят рядом на широком окне
**Объём:** `strata-navigation-adaptive` — модуль со спеками; `settings.gradle.kts`, `gradle/libs.versions.toml` — подключение; ≈ 20 файлов

### Задача 2: Роли экранов и выбор пары
- Изменить: `gradle/libs.versions.toml:8` — версия и библиотека; `settings.gradle.kts:68` — модуль
- Создать: `strata-navigation-adaptive/build.gradle.kts` — сборка
- Создать: `…/presentation/ListPanePresentation.kt`, `DetailPanePresentation.kt`, `DetailPaneKey.kt` — роли
- Создать: `…/scene/ListDetailPanes.kt` — содержимое панелей; `…/scene/FindListDetailPanes.kt` — выбор пары
- Создать: `…/scene/FindListDetailPanesSpec.kt`, `FindListDetailPanesSpecData.kt` (`commonTest`) — стеки груминга
- Создать (порождается): дампы API `api/android`, `api/desktop`

- [x] 1. Тест: стеки груминга

  `strata-navigation-adaptive/src/commonTest/kotlin/io/github/nakulov/strata/navigation/adaptive/scene/FindListDetailPanesSpecData.kt`:
  ```kotlin
  package io.github.nakulov.strata.navigation.adaptive.scene

  import androidx.navigation3.runtime.NavEntry
  import androidx.navigation3.runtime.metadata
  import io.github.nakulov.strata.navigation.Route
  import io.github.nakulov.strata.navigation.host.StackKey
  import io.github.nakulov.strata.navigation.screen.Presentation
  import io.mockk.mockk

  private const val TAB_STACK = "вкладка"
  private const val ROOT_STACK = "корень"

  fun makePaneEntry(key: String, presentation: Presentation): NavEntry<Route> {
      return makeStackEntry(
          key,
          presentation,
          TAB_STACK,
      )
  }

  fun makeRootPaneEntry(key: String, presentation: Presentation): NavEntry<Route> {
      return makeStackEntry(
          key,
          presentation,
          ROOT_STACK,
      )
  }

  private fun makeStackEntry(
      key: String,
      presentation: Presentation,
      stack: String,
  ): NavEntry<Route> {
      return NavEntry(
          key = mockk<Route>(),
          contentKey = key,
          metadata = presentation.metadata + metadata { put(StackKey, stack) },
      ) { _ -> }
  }
  ```

  `FindListDetailPanesSpec.kt` (там же):
  ```kotlin
  package io.github.nakulov.strata.navigation.adaptive.scene

  import io.github.nakulov.kotestkit.case
  import io.github.nakulov.kotestkit.shouldReturnTest
  import io.github.nakulov.kotestkit.withGivens
  import io.github.nakulov.strata.navigation.adaptive.presentation.DetailPanePresentation
  import io.github.nakulov.strata.navigation.adaptive.presentation.ListPanePresentation
  import io.github.nakulov.strata.navigation.screen.FullScreenPresentation
  import io.kotest.core.spec.IsolationMode
  import io.kotest.core.spec.style.BehaviorSpec

  class FindListDetailPanesSpec : BehaviorSpec({
      isolationMode = IsolationMode.InstancePerRoot

      val presentation = ListPanePresentation {}
      val mail = makePaneEntry(key = "Почта", presentation)
      val archive = makePaneEntry(key = "Архив", presentation)
      val firstLetter = makePaneEntry(key = "Письмо 1", DetailPanePresentation)
      val secondLetter = makePaneEntry(key = "Письмо 2", DetailPanePresentation)
      val search = makePaneEntry(key = "Поиск", FullScreenPresentation)
      val rootLetter = makeRootPaneEntry(key = "Письмо в корне", DetailPanePresentation)

      withGivens(
          nameFn = { case -> case.arg1 },
          case(
              arg1 = "список — он и заглушка",
              arg2 = listOf(mail),
              arg3 = ListDetailPanes(list = mail, presentation = presentation),
          ),
          case(
              arg1 = "деталь над списком",
              arg2 = listOf(mail, firstLetter),
              arg3 = ListDetailPanes(
                  list = mail,
                  presentation = presentation,
                  detail = firstLetter,
              ),
          ),
          case(
              arg1 = "деталь над деталью — верхняя",
              arg2 = listOf(
                  mail,
                  firstLetter,
                  secondLetter,
              ),
              arg3 = ListDetailPanes(
                  list = mail,
                  presentation = presentation,
                  detail = secondLetter,
              ),
          ),
          case(
              arg1 = "второй список со своей деталью",
              arg2 = listOf(
                  mail,
                  firstLetter,
                  archive,
                  secondLetter,
              ),
              arg3 = ListDetailPanes(
                  list = archive,
                  presentation = presentation,
                  detail = secondLetter,
              ),
          ),
          case(
              arg1 = "второй список без детали — заглушка, а не чужая деталь",
              arg2 = listOf(
                  mail,
                  firstLetter,
                  archive,
              ),
              arg3 = ListDetailPanes(list = archive, presentation = presentation),
          ),
          case(
              arg1 = "между списком и деталью обычный экран",
              arg2 = listOf(
                  mail,
                  search,
                  firstLetter,
              ),
              arg3 = null,
          ),
          case(
              arg1 = "деталь без списка",
              arg2 = listOf(firstLetter),
              arg3 = null,
          ),
          case(
              arg1 = "обычный экран над деталью",
              arg2 = listOf(
                  mail,
                  firstLetter,
                  search,
              ),
              arg3 = null,
          ),
          case(
              arg1 = "список и деталь из разных стеков",
              arg2 = listOf(mail, rootLetter),
              arg3 = null,
          ),
          case(
              arg1 = "под деталью корня — деталь и список вкладки",
              arg2 = listOf(
                  mail,
                  firstLetter,
                  rootLetter,
              ),
              arg3 = null,
          ),
      ) { _, entries, expected ->
          shouldReturnTest(expected) {
              findListDetailPanes(entries)
          }
      }
  })
  ```
- [x] 2. Минимальный код

  `gradle/libs.versions.toml`, в `[versions]` после `compose-material3 = "1.13.0"`:
  ```toml
  # Библиотека экспериментальная: новую версию проверяют тесты strata-navigation-adaptive, номер — и в README модуля.
  compose-adaptive = "1.3.0"
  ```
  в `[libraries]` после `compose-material3`:
  ```toml
  adaptive-layout = { module = "org.jetbrains.compose.material3.adaptive:adaptive-layout", version.ref = "compose-adaptive" }
  ```

  `settings.gradle.kts`, после `include(":strata-navigation")`:
  ```kotlin
  include(":strata-navigation-adaptive")
  ```

  `strata-navigation-adaptive/build.gradle.kts`:
  ```kotlin
  plugins {
      alias(libs.plugins.strata.library)
      alias(libs.plugins.strata.compose)
      // Тесты объявляют маршруты (@Serializable).
      alias(libs.plugins.strata.serialization)
  }

  kotlin {
      sourceSets {
          commonMain.dependencies {
              // Presentation, Route и SceneStrategy — в API модуля.
              api(projects.strataNavigation)
              // Типов adaptive в API модуля нет: библиотека экспериментальная.
              implementation(libs.adaptive.layout)
          }
          // UI-тесты Compose — только на десктопе: Android host-тестам нужен Robolectric.
          getByName(/* name = */ "desktopTest").dependencies {
              implementation(projects.strataNavigationMaterial3)
              implementation(projects.strataNavigationTest)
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

  `strata-navigation-adaptive/src/commonMain/kotlin/io/github/nakulov/strata/navigation/adaptive/presentation/ListPanePresentation.kt`:
  ```kotlin
  package io.github.nakulov.strata.navigation.adaptive.presentation

  import androidx.compose.runtime.Composable
  import androidx.navigation3.runtime.NavMetadataKey
  import androidx.navigation3.runtime.metadata
  import io.github.nakulov.strata.navigation.screen.Presentation

  /**
   * Экран-список: на широком окне стоит слева, справа — деталь, открытая над ним в том же стеке, или
   * [placeholderAction], пока деталь не открыта. Показывает его стратегия `rememberListDetailStrategy()`.
   *
   * Заглушка только показывает: у неё нет маршрута, своей ViewModel и команд навигации.
   */
  public class ListPanePresentation(
      internal val placeholderAction: @Composable () -> Unit,
  ) : Presentation {

      // По ключу стратегия узнаёт список и берёт его заглушку.
      internal companion object Key : NavMetadataKey<ListPanePresentation>

      override val metadata: Map<String, Any>
          get() = metadata { put(Key, this@ListPanePresentation) }
  }
  ```

  `strata-navigation-adaptive/src/commonMain/kotlin/io/github/nakulov/strata/navigation/adaptive/presentation/DetailPanePresentation.kt`:
  ```kotlin
  package io.github.nakulov.strata.navigation.adaptive.presentation

  import androidx.navigation3.runtime.metadata
  import io.github.nakulov.strata.navigation.screen.Presentation

  /**
   * Экран-деталь: на широком окне стоит справа от ближайшего списка под ним в том же стеке. Между ними — только другие
   * детали; списка под деталью нет — она занимает всё окно.
   */
  public data object DetailPanePresentation : Presentation {

      override val metadata: Map<String, Any>
          get() = metadata { put(DetailPaneKey, DetailPanePresentation) }
  }
  ```

  `DetailPaneKey.kt` (там же):
  ```kotlin
  package io.github.nakulov.strata.navigation.adaptive.presentation

  import androidx.navigation3.runtime.NavMetadataKey

  internal object DetailPaneKey : NavMetadataKey<DetailPanePresentation>
  ```

  `strata-navigation-adaptive/src/commonMain/kotlin/io/github/nakulov/strata/navigation/adaptive/scene/ListDetailPanes.kt`:
  ```kotlin
  package io.github.nakulov.strata.navigation.adaptive.scene

  import androidx.navigation3.runtime.NavEntry
  import io.github.nakulov.strata.navigation.Route
  import io.github.nakulov.strata.navigation.adaptive.presentation.ListPanePresentation

  // presentation — у списка: заглушка, которая стоит справа без detail, своя у каждого списка.
  internal data class ListDetailPanes(
      val list: NavEntry<Route>,
      val presentation: ListPanePresentation,
      val detail: NavEntry<Route>? = null,
  )
  ```

  `FindListDetailPanes.kt` (там же):
  ```kotlin
  package io.github.nakulov.strata.navigation.adaptive.scene

  import androidx.navigation3.runtime.NavEntry
  import androidx.navigation3.runtime.get
  import io.github.nakulov.strata.navigation.Route
  import io.github.nakulov.strata.navigation.adaptive.presentation.DetailPaneKey
  import io.github.nakulov.strata.navigation.adaptive.presentation.ListPanePresentation
  import io.github.nakulov.strata.navigation.host.StackKey

  // Решает верхняя запись, иначе рядом со списком окажется чужая деталь: список — он и заглушка; деталь — она и
  // ближайший список под ней, между ними только детали, все — из одного стека. Пары нет — запись занимает всё окно.
  internal fun findListDetailPanes(entries: List<NavEntry<Route>>): ListDetailPanes? {
      val top = entries.lastOrNull()
      val base = entries.lastOrNull { entry -> entry.metadata[DetailPaneKey] == null }
      val presentation = base?.metadata
          ?.get(ListPanePresentation.Key)
      if (top == null || base == null || presentation == null) return null
      return ListDetailPanes(
          list = base,
          presentation = presentation,
          detail = top.takeIf { entry -> entry !== base },
      ).takeIf { base.metadata[StackKey] == top.metadata[StackKey] }
  }
  ```
- [x] 3. Запустить `./gradlew :strata-navigation-adaptive:desktopTest --tests '*FindListDetailPanesSpec*'` — `BUILD SUCCESSFUL`
- [x] 4. Запустить `./gradlew :strata-navigation-adaptive:updateLegacyAbi` — `BUILD SUCCESSFUL`; появились `strata-navigation-adaptive/api/android/strata-navigation-adaptive.api` и `api/desktop/strata-navigation-adaptive.api`, в них только `ListPanePresentation` и `DetailPanePresentation`
- [x] 5. Запустить `./gradlew :strata-navigation-adaptive:check` — `BUILD SUCCESSFUL`
- [x] 6. Коммит — тест, код и дампы вместе

### Задача 3: Показ пары
- Создать: `…/scene/ListDetailSceneStrategy.kt`, `…/scene/ListDetailScene.kt`, `…/scene/RememberListDetailStrategy.kt` — показ
- Создать: `…/scene/RememberListDetailStrategySpec.kt`, `RememberListDetailStrategySpecData.kt`, `PaneTestRoute.kt`, `PaneTestScreen.kt`, `PaneTestHost.kt` (`desktopTest`) — ширина, «назад», sheet, смена ширины
- Изменить (порождается): дампы API

- [x] 1. Тест — файлы в `strata-navigation-adaptive/src/desktopTest/kotlin/io/github/nakulov/strata/navigation/adaptive/scene/`

  `PaneTestRoute.kt`:
  ```kotlin
  package io.github.nakulov.strata.navigation.adaptive.scene

  import io.github.nakulov.strata.navigation.Route
  import kotlinx.serialization.SerialName
  import kotlinx.serialization.Serializable

  @Serializable
  internal sealed interface PaneTestRoute : Route {

      @Serializable
      @SerialName("tabs")
      data object Tabs : PaneTestRoute

      @Serializable
      @SerialName("mail")
      data object Mail : PaneTestRoute

      @Serializable
      @SerialName("archive")
      data object Archive : PaneTestRoute

      @Serializable
      @SerialName("letter")
      data class Letter(
          @SerialName("id")
          val id: Int,
      ) : PaneTestRoute

      @Serializable
      @SerialName("settings")
      data object Settings : PaneTestRoute

      @Serializable
      @SerialName("sheet")
      data object Sheet : PaneTestRoute
  }
  ```

  `PaneTestScreen.kt`:
  ```kotlin
  package io.github.nakulov.strata.navigation.adaptive.scene

  import androidx.compose.foundation.layout.Column
  import androidx.compose.foundation.text.BasicText
  import androidx.compose.foundation.text.BasicTextField
  import androidx.compose.runtime.Composable
  import androidx.compose.runtime.getValue
  import androidx.compose.runtime.mutableStateOf
  import androidx.compose.runtime.saveable.rememberSaveable
  import androidx.compose.runtime.setValue
  import androidx.compose.ui.Modifier
  import androidx.compose.ui.platform.testTag

  // Экран теста: надпись label и поле с тегом label — введённое в него хранит запись.
  @Composable
  internal fun PaneTestScreen(label: String) {
      var text by rememberSaveable { mutableStateOf(value = "") }
      Column {
          BasicText(text = label)
          BasicTextField(
              value = text,
              onValueChange = { value -> text = value },
              modifier = Modifier.testTag(label),
          )
      }
  }
  ```

  `PaneTestHost.kt`:
  ```kotlin
  package io.github.nakulov.strata.navigation.adaptive.scene

  import androidx.compose.runtime.Composable
  import androidx.compose.runtime.CompositionLocalProvider
  import androidx.compose.runtime.remember
  import androidx.compose.ui.platform.LocalWindowInfo
  import io.github.nakulov.strata.navigation.holder.NavigationHolder
  import io.github.nakulov.strata.navigation.host.StrataNavHost
  import io.github.nakulov.strata.navigation.material3.scene.rememberBottomSheetStrategy

  // Хост со стратегиями «список + деталь» и sheet в окне шириной windowWidth dp.
  @Composable
  internal fun PaneTestHost(holder: NavigationHolder, windowWidth: Int) {
      val windowInfo = remember(windowWidth) { makeWindowInfo(windowWidth) }
      CompositionLocalProvider(LocalWindowInfo provides windowInfo) {
          StrataNavHost(
              holder = holder,
              sceneStrategies = listOf(rememberListDetailStrategy(), rememberBottomSheetStrategy()),
          )
      }
  }
  ```

  `RememberListDetailStrategySpecData.kt`:
  ```kotlin
  package io.github.nakulov.strata.navigation.adaptive.scene

  import androidx.compose.foundation.text.BasicText
  import androidx.compose.ui.platform.WindowInfo
  import androidx.compose.ui.unit.IntSize
  import io.github.nakulov.strata.navigation.adaptive.presentation.DetailPanePresentation
  import io.github.nakulov.strata.navigation.adaptive.presentation.ListPanePresentation
  import io.github.nakulov.strata.navigation.command.NavigationCommand
  import io.github.nakulov.strata.navigation.material3.presentation.BottomSheetPresentation
  import io.github.nakulov.strata.navigation.screen.Screens
  import io.github.nakulov.strata.navigation.screen.container
  import io.github.nakulov.strata.navigation.screen.screen
  import io.mockk.every
  import io.mockk.mockk

  const val MAIL = "Почта"
  const val ARCHIVE = "Архив"
  const val MAIL_PLACEHOLDER = "Выберите письмо"
  const val ARCHIVE_PLACEHOLDER = "Архив пуст"
  const val LETTER = "Письмо 1"
  const val SETTINGS = "Настройки"
  const val SHEET = "Sheet"
  const val TYPED = "черновик"
  const val NARROW_WIDTH = 839
  const val WIDE_WIDTH = 840
  const val LARGE_WIDTH = 1200

  // Начало перехода: растворение длится 300 мс, уходящий экран ещё был бы на месте.
  const val PANE_START_MILLIS = 64L

  private const val WINDOW_HEIGHT = 700

  // Плотность в `runComposeUiTest` — 1: пиксели равны dp.
  fun makeWindowInfo(width: Int): WindowInfo {
      return mockk<WindowInfo> {
          every { isWindowFocused } returns true
          every { containerSize } returns IntSize(width, WINDOW_HEIGHT)
      }
  }

  internal fun makePaneScreens(): Screens {
      return Screens(
          setOf(
              container<PaneTestRoute.Tabs>(
                  tabsFunction = { _ -> listOf(PaneTestRoute.Mail, PaneTestRoute.Archive) },
              ) { _, scope -> scope.Content() },
              screen<PaneTestRoute.Mail>(
                  presentation = ListPanePresentation { BasicText(text = MAIL_PLACEHOLDER) },
              ) { _ -> PaneTestScreen(MAIL) },
              screen<PaneTestRoute.Archive>(
                  presentation = ListPanePresentation { BasicText(text = ARCHIVE_PLACEHOLDER) },
              ) { _ -> PaneTestScreen(ARCHIVE) },
              screen<PaneTestRoute.Letter>(presentation = DetailPanePresentation) { _ -> PaneTestScreen(LETTER) },
              screen<PaneTestRoute.Settings>(presentation = DetailPanePresentation) { _ -> PaneTestScreen(SETTINGS) },
              screen<PaneTestRoute.Sheet>(presentation = BottomSheetPresentation()) { _ -> PaneTestScreen(SHEET) },
          ),
      )
  }

  internal fun makeOpenLetter(): NavigationCommand.StackCommand {
      return NavigationCommand.Push(route = PaneTestRoute.Letter(id = 1))
  }

  internal fun makeOpenLetterAndSettings(): NavigationCommand.StackCommand {
      return NavigationCommand.Sequence(
          commands = listOf(makeOpenLetter(), NavigationCommand.Push(route = PaneTestRoute.Settings)),
      )
  }

  internal fun makeOpenLetterAndSettingsInArchive(): NavigationCommand.StackCommand {
      return NavigationCommand.Sequence(
          commands = listOf(
              NavigationCommand.SelectTab(tab = PaneTestRoute.Archive),
              NavigationCommand.OnChild(command = makeOpenLetterAndSettings()),
          ),
      )
  }

  internal fun makeOpenSheet(): NavigationCommand.StackCommand {
      return NavigationCommand.Push(route = PaneTestRoute.Sheet)
  }
  ```

  `RememberListDetailStrategySpec.kt`:
  ```kotlin
  package io.github.nakulov.strata.navigation.adaptive.scene

  import androidx.compose.runtime.mutableIntStateOf
  import androidx.compose.ui.test.ExperimentalTestApi
  import androidx.compose.ui.test.assertCountEquals
  import androidx.compose.ui.test.assertTextEquals
  import androidx.compose.ui.test.onAllNodesWithText
  import androidx.compose.ui.test.onNodeWithTag
  import androidx.compose.ui.test.onNodeWithText
  import androidx.compose.ui.test.performTextInput
  import androidx.compose.ui.test.runComposeUiTest
  import io.github.nakulov.kotestkit.case
  import io.github.nakulov.kotestkit.then
  import io.github.nakulov.kotestkit.`when`
  import io.github.nakulov.kotestkit.withGivens
  import io.github.nakulov.strata.navigation.log.StrataNavigationLogger
  import io.github.nakulov.strata.navigation.test.testNavigationHolder
  import io.kotest.core.spec.IsolationMode
  import io.kotest.core.spec.style.BehaviorSpec
  import io.mockk.mockk

  @OptIn(ExperimentalTestApi::class)
  class RememberListDetailStrategySpec : BehaviorSpec({
      isolationMode = IsolationMode.InstancePerRoot

      // Мок без заглушек: предупреждение держателя об отклонённой команде роняет тест.
      val logger = mockk<StrataNavigationLogger>()
      val holder = testNavigationHolder(
          makePaneScreens(),
          PaneTestRoute.Mail,
          logger,
      )
      val tabsHolder = testNavigationHolder(
          makePaneScreens(),
          PaneTestRoute.Tabs,
          logger,
      )

      withGivens(
          nameFn = { case -> "ширина окна ${case.arg1}, письмо открыто: списков на экране ${case.arg2}" },
          case(arg1 = NARROW_WIDTH, arg2 = 0),
          case(arg1 = WIDE_WIDTH, arg2 = 1),
          case(arg1 = LARGE_WIDTH, arg2 = 1),
      ) { windowWidth, listCount ->
          holder.execute(makeOpenLetter())
          `when` {
              runComposeUiTest {
                  setContent { PaneTestHost(holder, windowWidth) }
                  waitForIdle()
                  then {
                      onAllNodesWithText(MAIL).assertCountEquals(listCount)
                      onNodeWithText(LETTER).assertExists()
                  }
              }
          }
      }

      withGivens(
          nameFn = { case -> "ширина окна ${case.arg1}, письмо не открыто: заглушек на экране ${case.arg2}" },
          case(arg1 = NARROW_WIDTH, arg2 = 0),
          case(arg1 = WIDE_WIDTH, arg2 = 1),
      ) { windowWidth, placeholderCount ->
          `when` {
              runComposeUiTest {
                  setContent { PaneTestHost(holder, windowWidth) }
                  waitForIdle()
                  then {
                      onNodeWithText(MAIL).assertExists()
                      onAllNodesWithText(MAIL_PLACEHOLDER).assertCountEquals(placeholderCount)
                  }
              }
          }
      }

      withGivens(
          nameFn = { case -> "«назад» снимает по одной записи: ${case.arg1}" },
          case(
              arg1 = "корень",
              arg2 = holder,
              arg3 = makeOpenLetterAndSettings(),
              arg4 = MAIL_PLACEHOLDER,
          ),
          case(
              arg1 = "нестартовая вкладка",
              arg2 = tabsHolder,
              arg3 = makeOpenLetterAndSettingsInArchive(),
              arg4 = ARCHIVE_PLACEHOLDER,
          ),
      ) { _, caseHolder, command, placeholder ->
          caseHolder.execute(command)
          `when` {
              runComposeUiTest {
                  setContent { PaneTestHost(caseHolder, WIDE_WIDTH) }
                  waitForIdle()
                  onNodeWithText(SETTINGS).assertExists()
                  caseHolder.back()
                  waitForIdle()
                  onNodeWithText(LETTER).assertExists()
                  caseHolder.back()
                  waitForIdle()
                  then {
                      onNodeWithText(placeholder).assertExists()
                      onNodeWithText(LETTER).assertDoesNotExist()
                  }
              }
          }
      }

      given(name = "письмо открыто в корне над вкладками") {
          tabsHolder.execute(makeOpenLetter())
          `when` {
              runComposeUiTest {
                  setContent { PaneTestHost(tabsHolder, WIDE_WIDTH) }
                  waitForIdle()
                  then {
                      onNodeWithText(LETTER).assertExists()
                      onNodeWithText(MAIL).assertDoesNotExist()
                  }
              }
          }
      }

      given(name = "sheet над парой") {
          holder.execute(makeOpenLetter())
          holder.execute(makeOpenSheet())
          `when` {
              runComposeUiTest {
                  setContent { PaneTestHost(holder, WIDE_WIDTH) }
                  waitForIdle()
                  then {
                      onNodeWithText(SHEET).assertExists()
                      onNodeWithText(MAIL).assertExists()
                      onNodeWithText(LETTER).assertExists()
                  }
              }
          }
      }

      given(name = "окно сузили и расширили при открытом письме") {
          holder.execute(makeOpenLetter())
          val windowWidth = mutableIntStateOf(WIDE_WIDTH)
          `when` {
              runComposeUiTest {
                  setContent { PaneTestHost(holder, windowWidth.value) }
                  onNodeWithTag(MAIL).performTextInput(TYPED)
                  onNodeWithTag(LETTER).performTextInput(TYPED)
                  waitForIdle()
                  mainClock.autoAdvance = false
                  windowWidth.value = NARROW_WIDTH
                  mainClock.advanceTimeBy(PANE_START_MILLIS)
                  onNodeWithText(MAIL).assertDoesNotExist()
                  onNodeWithTag(LETTER).assertTextEquals(TYPED)
                  mainClock.autoAdvance = true
                  windowWidth.value = WIDE_WIDTH
                  waitForIdle()
                  then {
                      onNodeWithTag(MAIL).assertTextEquals(TYPED)
                      onNodeWithTag(LETTER).assertTextEquals(TYPED)
                  }
              }
          }
      }
  })
  ```
- [x] 2. Минимальный код — файлы в `strata-navigation-adaptive/src/commonMain/kotlin/io/github/nakulov/strata/navigation/adaptive/scene/`

  `ListDetailSceneStrategy.kt`:
  ```kotlin
  package io.github.nakulov.strata.navigation.adaptive.scene

  import androidx.compose.material3.adaptive.layout.PaneScaffoldDirective
  import androidx.navigation3.runtime.NavEntry
  import androidx.navigation3.scene.Scene
  import androidx.navigation3.scene.SceneStrategy
  import androidx.navigation3.scene.SceneStrategyScope
  import io.github.nakulov.strata.navigation.Route

  private const val PANE_COUNT = 2

  internal class ListDetailSceneStrategy(
      private val directive: PaneScaffoldDirective,
  ) : SceneStrategy<Route> {

      override fun SceneStrategyScope<Route>.calculateScene(entries: List<NavEntry<Route>>): Scene<Route>? {
          if (directive.maxHorizontalPartitions < PANE_COUNT) return null
          return findListDetailPanes(entries)?.let { panes ->
              ListDetailScene(
                  panes = panes,
                  previousEntries = entries.dropLast(n = 1),
                  directive = directive,
              )
          }
      }
  }
  ```

  `ListDetailScene.kt`:
  ```kotlin
  package io.github.nakulov.strata.navigation.adaptive.scene

  import androidx.compose.foundation.layout.Box
  import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
  import androidx.compose.material3.adaptive.layout.ListDetailPaneScaffold
  import androidx.compose.material3.adaptive.layout.PaneAdaptedValue
  import androidx.compose.material3.adaptive.layout.PaneScaffoldDirective
  import androidx.compose.material3.adaptive.layout.ThreePaneScaffoldValue
  import androidx.compose.runtime.Composable
  import androidx.navigation3.runtime.NavEntry
  import androidx.navigation3.scene.Scene
  import io.github.nakulov.strata.navigation.Route

  // Ключ — список: смена детали меняет содержимое той же сцены, и NavDisplay её не анимирует — список стоит на месте.
  @OptIn(ExperimentalMaterial3AdaptiveApi::class)
  internal data class ListDetailScene(
      private val panes: ListDetailPanes,
      override val previousEntries: List<NavEntry<Route>>,
      private val directive: PaneScaffoldDirective,
  ) : Scene<Route> {

      override val key: Any = panes.list
          .contentKey
      override val entries: List<NavEntry<Route>> = listOfNotNull(panes.list, panes.detail)
      override val content: @Composable () -> Unit = {
          ListDetailPaneScaffold(
              directive = directive,
              value = ThreePaneScaffoldValue(
                  primary = PaneAdaptedValue.Expanded,
                  secondary = PaneAdaptedValue.Expanded,
                  tertiary = PaneAdaptedValue.Hidden,
              ),
              listPane = { Box { panes.list.Content() } },
              detailPane = { Box { DetailContent(panes) } },
          )
      }
  }

  @Composable
  private fun DetailContent(panes: ListDetailPanes) {
      if (panes.detail == null) {
          panes.presentation
              .placeholderAction()
      } else {
          panes.detail
              .Content()
      }
  }
  ```

  `RememberListDetailStrategy.kt`:
  ```kotlin
  package io.github.nakulov.strata.navigation.adaptive.scene

  import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
  import androidx.compose.material3.adaptive.currentWindowAdaptiveInfoV2
  import androidx.compose.material3.adaptive.layout.calculatePaneScaffoldDirective
  import androidx.compose.runtime.Composable
  import androidx.compose.runtime.remember
  import androidx.navigation3.scene.SceneStrategy
  import io.github.nakulov.strata.navigation.Route

  /**
   * Стратегия «список + деталь» для `StrataNavHost(sceneStrategies = …)`: на окне от 840 dp экран с
   * `ListPanePresentation` и открытая над ним деталь с `DetailPanePresentation` стоят рядом, на узком — по одному.
   * «Назад» на любом окне снимает одну запись.
   */
  @OptIn(ExperimentalMaterial3AdaptiveApi::class)
  @Composable
  public fun rememberListDetailStrategy(): SceneStrategy<Route> {
      val directive = calculatePaneScaffoldDirective(currentWindowAdaptiveInfoV2())
      return remember(directive) { ListDetailSceneStrategy(directive) }
  }
  ```
- [x] 3. Запустить `./gradlew :strata-navigation-adaptive:desktopTest` — `BUILD SUCCESSFUL`
- [x] 4. Запустить `./gradlew :strata-navigation-adaptive:updateLegacyAbi` — `BUILD SUCCESSFUL`; в дампах добавился только `rememberListDetailStrategy`
- [x] 5. Запустить `./gradlew :strata-navigation-adaptive:check` — `BUILD SUCCESSFUL`
- [x] 6. Коммит — тест, код и дампы вместе

### Приёмка
- [x] Запустить `./gradlew check` — `BUILD SUCCESSFUL`
- [x] Что даёт этот PR — проверено: от 840 dp список и деталь рядом, смена детали пока мгновенная
- [x] Крайние случаи обработаны: список во вкладке и деталь в корне, второй список без детали, sheet над парой, смена ширины

## PR 3: деталь сменяется плавно
**Объём:** `strata-navigation-adaptive` — правая панель, сцена, спеки, README; `strata-navigation/README.md` — ссылка; ≈ 11 файлов

### Задача 4: Правая панель с проявлением и жестом «назад»
- Создать: `…/scene/DetailPane.kt` — правая панель
- Изменить: `…/scene/ListDetailScene.kt`, `…/scene/ListDetailSceneStrategy.kt` — деталь под верхней и «назад»
- Создать: `…/scene/DetailPaneSpec.kt`, `DetailPaneSpecData.kt`, `PaneBackInput.kt`, `PaneBackInputEffect.kt`, `PaneEvents.kt`, `PaneTestViewModel.kt` (`desktopTest`)
- Создать: `strata-navigation-adaptive/README.md`
- Изменить: `strata-navigation/README.md:141` — ссылка

- [x] 1. Падающий тест — файлы в `strata-navigation-adaptive/src/desktopTest/kotlin/io/github/nakulov/strata/navigation/adaptive/scene/`

  `PaneBackInput.kt`:
  ```kotlin
  package io.github.nakulov.strata.navigation.adaptive.scene

  import androidx.navigationevent.NavigationEvent
  import androidx.navigationevent.NavigationEventInput

  // Жест «назад» платформы для теста: на десктопе его нет, вход отправляет шаги жеста в диспетчер напрямую.
  internal class PaneBackInput : NavigationEventInput() {

      fun swipe(progress: Float) {
          dispatchOnBackStarted(NavigationEvent())
          dispatchOnBackProgressed(NavigationEvent(progress = progress))
      }

      fun cancel() {
          dispatchOnBackCancelled()
      }

      fun complete() {
          dispatchOnBackCompleted()
      }
  }
  ```

  `PaneBackInputEffect.kt`:
  ```kotlin
  package io.github.nakulov.strata.navigation.adaptive.scene

  import androidx.compose.runtime.Composable
  import androidx.compose.runtime.DisposableEffect
  import androidx.navigationevent.compose.LocalNavigationEventDispatcherOwner

  // Подключает input к диспетчеру «назад» композиции на время её жизни.
  @Composable
  internal fun PaneBackInputEffect(input: PaneBackInput) {
      val owner = checkNotNull(LocalNavigationEventDispatcherOwner.current) { "Нет владельца диспетчера «назад»" }
      val dispatcher = owner.navigationEventDispatcher
      DisposableEffect(dispatcher, input) {
          dispatcher.addInput(input)
          onDispose { dispatcher.removeInput(input) }
      }
  }
  ```

  `PaneEvents.kt`:
  ```kotlin
  package io.github.nakulov.strata.navigation.adaptive.scene

  // Жизнь ViewModel экранов теста: тест проверяет события моком.
  internal interface PaneEvents {

      fun onCreated(label: String)

      fun onCleared(label: String)
  }
  ```

  `PaneTestViewModel.kt`:
  ```kotlin
  package io.github.nakulov.strata.navigation.adaptive.scene

  import androidx.lifecycle.ViewModel

  internal class PaneTestViewModel(
      private val label: String,
      private val events: PaneEvents,
  ) : ViewModel() {

      init {
          events.onCreated(label)
      }

      override fun onCleared() {
          events.onCleared(label)
      }
  }
  ```

  `DetailPaneSpecData.kt`:
  ```kotlin
  package io.github.nakulov.strata.navigation.adaptive.scene

  import androidx.compose.foundation.layout.Column
  import androidx.compose.foundation.text.BasicText
  import androidx.lifecycle.viewmodel.compose.viewModel
  import io.github.nakulov.strata.navigation.adaptive.presentation.DetailPanePresentation
  import io.github.nakulov.strata.navigation.adaptive.presentation.ListPanePresentation
  import io.github.nakulov.strata.navigation.command.NavigationCommand
  import io.github.nakulov.strata.navigation.screen.Screens
  import io.github.nakulov.strata.navigation.screen.container
  import io.github.nakulov.strata.navigation.screen.screen

  const val FIRST_LETTER_ID = 1
  const val SECOND_LETTER_ID = 2
  const val THIRD_LETTER_ID = 3
  const val FIRST_LETTER = "Письмо 1"
  const val SECOND_LETTER = "Письмо 2"
  const val THIRD_LETTER = "Письмо 3"
  const val SHOWN_SECOND_LETTER = "Видны: [Mail, Letter(id=2)]"
  const val SHOWN_FIRST_LETTER = "Видны: [Mail, Letter(id=1)]"
  const val HALF_SWIPE = 0.5f

  // Экраны со своей ViewModel; оболочка вкладок подписана видимыми маршрутами.
  internal fun makeTrackedScreens(events: PaneEvents): Screens {
      return Screens(
          setOf(
              container<PaneTestRoute.Tabs>(tabsFunction = { _ -> listOf(PaneTestRoute.Mail) }) { _, scope ->
                  Column {
                      BasicText(text = "Видны: ${scope.shownRoutes}")
                      scope.Content()
                  }
              },
              screen<PaneTestRoute.Mail>(
                  presentation = ListPanePresentation { BasicText(text = MAIL_PLACEHOLDER) },
              ) { _ ->
                  viewModel { PaneTestViewModel(MAIL, events) }
                  BasicText(text = MAIL)
              },
              screen<PaneTestRoute.Letter>(presentation = DetailPanePresentation) { route ->
                  val label = "Письмо ${route.id}"
                  viewModel { PaneTestViewModel(label, events) }
                  BasicText(text = label)
              },
          ),
      )
  }

  internal fun makePushLetter(id: Int): NavigationCommand.StackCommand {
      return NavigationCommand.OnChild(command = NavigationCommand.Push(route = PaneTestRoute.Letter(id)))
  }

  internal fun makeReplaceLetter(id: Int): NavigationCommand.StackCommand {
      return NavigationCommand.OnChild(command = NavigationCommand.Replace(route = PaneTestRoute.Letter(id)))
  }
  ```

  `DetailPaneSpec.kt`:
  ```kotlin
  package io.github.nakulov.strata.navigation.adaptive.scene

  import androidx.compose.runtime.mutableIntStateOf
  import androidx.compose.ui.test.ExperimentalTestApi
  import androidx.compose.ui.test.onNodeWithText
  import androidx.compose.ui.test.runComposeUiTest
  import io.github.nakulov.kotestkit.then
  import io.github.nakulov.kotestkit.`when`
  import io.github.nakulov.strata.navigation.log.StrataNavigationLogger
  import io.github.nakulov.strata.navigation.test.testNavigationHolder
  import io.kotest.core.spec.IsolationMode
  import io.kotest.core.spec.style.BehaviorSpec
  import io.mockk.mockk
  import io.mockk.verifyAll
  import io.mockk.verifySequence

  @OptIn(ExperimentalTestApi::class)
  class DetailPaneSpec : BehaviorSpec({
      isolationMode = IsolationMode.InstancePerRoot

      val events = mockk<PaneEvents>(relaxUnitFun = true)
      val backInput = PaneBackInput()
      // Мок без заглушек: предупреждение держателя об отклонённой команде роняет тест.
      val holder = testNavigationHolder(
          makeTrackedScreens(events),
          PaneTestRoute.Tabs,
          mockk<StrataNavigationLogger>(),
      )

      given(name = "жест «назад» на полпути") {
          holder.execute(makePushLetter(FIRST_LETTER_ID))
          holder.execute(makePushLetter(SECOND_LETTER_ID))
          `when` {
              runComposeUiTest {
                  setContent {
                      PaneBackInputEffect(backInput)
                      PaneTestHost(holder, WIDE_WIDTH)
                  }
                  waitForIdle()
                  backInput.swipe(HALF_SWIPE)
                  waitForIdle()
                  then {
                      onNodeWithText(FIRST_LETTER).assertExists()
                      onNodeWithText(SECOND_LETTER).assertExists()
                      onNodeWithText(SHOWN_SECOND_LETTER).assertExists()
                  }
              }
          }
      }

      given(name = "жест «назад» отменён") {
          holder.execute(makePushLetter(FIRST_LETTER_ID))
          `when` {
              runComposeUiTest {
                  setContent {
                      PaneBackInputEffect(backInput)
                      PaneTestHost(holder, WIDE_WIDTH)
                  }
                  waitForIdle()
                  backInput.swipe(HALF_SWIPE)
                  waitForIdle()
                  onNodeWithText(MAIL_PLACEHOLDER).assertExists()
                  backInput.cancel()
                  waitForIdle()
                  then {
                      onNodeWithText(FIRST_LETTER).assertExists()
                      onNodeWithText(MAIL_PLACEHOLDER).assertDoesNotExist()
                  }
              }
          }
      }

      given(name = "жест «назад» завершён") {
          holder.execute(makePushLetter(FIRST_LETTER_ID))
          holder.execute(makePushLetter(SECOND_LETTER_ID))
          `when` {
              runComposeUiTest {
                  setContent {
                      PaneBackInputEffect(backInput)
                      PaneTestHost(holder, WIDE_WIDTH)
                  }
                  waitForIdle()
                  backInput.swipe(HALF_SWIPE)
                  waitForIdle()
                  backInput.complete()
                  waitForIdle()
                  then {
                      onNodeWithText(FIRST_LETTER).assertExists()
                      onNodeWithText(SECOND_LETTER).assertDoesNotExist()
                      onNodeWithText(SHOWN_FIRST_LETTER).assertExists()
                  }
              }
          }
      }

      given(name = "письмо сменилось — началась анимация") {
          `when` {
              runComposeUiTest {
                  setContent { PaneTestHost(holder, WIDE_WIDTH) }
                  waitForIdle()
                  holder.execute(makePushLetter(FIRST_LETTER_ID))
                  waitForIdle()
                  mainClock.autoAdvance = false
                  holder.execute(makeReplaceLetter(SECOND_LETTER_ID))
                  mainClock.advanceTimeBy(PANE_START_MILLIS)
                  then {
                      onNodeWithText(FIRST_LETTER).assertExists()
                      onNodeWithText(SECOND_LETTER).assertExists()
                      verifySequence {
                          events.onCreated(MAIL)
                          events.onCreated(FIRST_LETTER)
                          events.onCreated(SECOND_LETTER)
                      }
                  }
              }
          }
      }

      given(name = "окно сузили и расширили при открытом письме") {
          val windowWidth = mutableIntStateOf(WIDE_WIDTH)
          `when` {
              runComposeUiTest {
                  setContent { PaneTestHost(holder, windowWidth.value) }
                  waitForIdle()
                  holder.execute(makePushLetter(FIRST_LETTER_ID))
                  waitForIdle()
                  windowWidth.value = NARROW_WIDTH
                  waitForIdle()
                  windowWidth.value = WIDE_WIDTH
                  waitForIdle()
                  then {
                      verifySequence {
                          events.onCreated(MAIL)
                          events.onCreated(FIRST_LETTER)
                      }
                  }
              }
          }
      }

      given(name = "быстрые тапы по письмам") {
          `when` {
              runComposeUiTest {
                  setContent { PaneTestHost(holder, WIDE_WIDTH) }
                  waitForIdle()
                  holder.execute(makePushLetter(FIRST_LETTER_ID))
                  waitForIdle()
                  mainClock.autoAdvance = false
                  holder.execute(makeReplaceLetter(SECOND_LETTER_ID))
                  mainClock.advanceTimeBy(PANE_START_MILLIS)
                  holder.execute(makeReplaceLetter(THIRD_LETTER_ID))
                  mainClock.autoAdvance = true
                  waitForIdle()
                  then {
                      onNodeWithText(THIRD_LETTER).assertExists()
                      // Отступление от KT-KIT-4: ушедшие письма Compose закрывает в любом порядке.
                      verifyAll {
                          events.onCreated(MAIL)
                          events.onCreated(FIRST_LETTER)
                          events.onCreated(SECOND_LETTER)
                          events.onCreated(THIRD_LETTER)
                          events.onCleared(FIRST_LETTER)
                          events.onCleared(SECOND_LETTER)
                      }
                  }
              }
          }
      }
  })
  ```
- [x] 2. Запустить `./gradlew :strata-navigation-adaptive:desktopTest --tests '*DetailPaneSpec*'` — падают четыре случая из шести (≈ 3 минуты). Два зелёных: «окно сузили и расширили…» закрепляет поведение PR 1 и PR 2, «быстрые тапы по письмам» — что после анимации не остаётся лишних ViewModel (сейчас деталь сменяется мгновенно, и состав событий тот же):
  - три случая жеста — `UncompletedCoroutinesError: After waiting for 1m, the test body did not run to completion`: жест ведёт `NavDisplay`, сцена та же, и `waitForIdle` покоя не дожидается;
  - «письмо сменилось — началась анимация» — `AssertionError`: старое письмо пропало мгновенно
- [x] 3. Минимальный код — файлы в `strata-navigation-adaptive/src/commonMain/kotlin/io/github/nakulov/strata/navigation/adaptive/scene/`

  `DetailPane.kt`:
  ```kotlin
  package io.github.nakulov.strata.navigation.adaptive.scene

  import androidx.compose.animation.AnimatedContent
  import androidx.compose.animation.core.SeekableTransitionState
  import androidx.compose.animation.core.rememberTransition
  import androidx.compose.animation.core.tween
  import androidx.compose.animation.fadeIn
  import androidx.compose.animation.fadeOut
  import androidx.compose.animation.togetherWith
  import androidx.compose.runtime.Composable
  import androidx.compose.runtime.LaunchedEffect
  import androidx.compose.runtime.remember
  import androidx.navigation3.runtime.NavEntry
  import androidx.navigationevent.NavigationEventInfo
  import androidx.navigationevent.NavigationEventTransitionState
  import androidx.navigationevent.compose.NavigationBackHandler
  import androidx.navigationevent.compose.rememberNavigationEventState
  import io.github.nakulov.strata.navigation.Route

  private const val FADE_MILLIS = 300

  // Правая панель. «Назад» при открытой детали ловит сама: сцена списка с деталью и без неё для NavDisplay одна и та же,
  // и жест он показал бы мгновенной заменой. previousDetail видна только по ходу жеста и в записи сцены не входит.
  @Composable
  internal fun DetailPane(
      detail: NavEntry<Route>?,
      previousDetail: NavEntry<Route>?,
      placeholderAction: @Composable () -> Unit,
      onBackAction: () -> Unit,
  ) {
      val backState = rememberNavigationEventState(currentInfo = NavigationEventInfo.None)
      NavigationBackHandler(
          state = backState,
          isBackEnabled = detail != null,
          onBackCompleted = onBackAction,
      )
      val shownState = remember { SeekableTransitionState(detail) }
      val gesture = backState.transitionState
      if (gesture is NavigationEventTransitionState.InProgress) {
          val progress = gesture.latestEvent
              .progress
          LaunchedEffect(progress, previousDetail) { shownState.seekTo(progress, previousDetail) }
      } else {
          // Завершённый жест доигрывает с того же места, отменённый и обычная смена — от текущего к нужному.
          LaunchedEffect(detail) { shownState.animateTo(detail) }
      }
      rememberTransition(shownState).AnimatedContent(
          transitionSpec = { fadeIn(tween(FADE_MILLIS)) togetherWith fadeOut(tween(FADE_MILLIS)) },
          contentKey = { shownDetail -> shownDetail?.contentKey },
      ) { shownDetail ->
          if (shownDetail == null) {
              placeholderAction()
          } else {
              shownDetail.Content()
          }
      }
  }
  ```

  `ListDetailScene.kt` — целиком (`DetailContent` уходит):
  ```kotlin
  package io.github.nakulov.strata.navigation.adaptive.scene

  import androidx.compose.foundation.layout.Box
  import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
  import androidx.compose.material3.adaptive.layout.ListDetailPaneScaffold
  import androidx.compose.material3.adaptive.layout.PaneAdaptedValue
  import androidx.compose.material3.adaptive.layout.PaneScaffoldDirective
  import androidx.compose.material3.adaptive.layout.ThreePaneScaffoldValue
  import androidx.compose.runtime.Composable
  import androidx.navigation3.runtime.NavEntry
  import androidx.navigation3.scene.Scene
  import io.github.nakulov.strata.navigation.Route

  // Ключ — список: смена детали меняет содержимое той же сцены, и NavDisplay её не анимирует — список стоит на месте,
  // анимирует только DetailPane.
  @OptIn(ExperimentalMaterial3AdaptiveApi::class)
  internal data class ListDetailScene(
      private val panes: ListDetailPanes,
      override val previousEntries: List<NavEntry<Route>>,
      private val previousDetail: NavEntry<Route>?,
      private val directive: PaneScaffoldDirective,
      private val onBackAction: () -> Unit,
  ) : Scene<Route> {

      override val key: Any = panes.list
          .contentKey
      override val entries: List<NavEntry<Route>> = listOfNotNull(panes.list, panes.detail)
      override val content: @Composable () -> Unit = {
          ListDetailPaneScaffold(
              directive = directive,
              value = ThreePaneScaffoldValue(
                  primary = PaneAdaptedValue.Expanded,
                  secondary = PaneAdaptedValue.Expanded,
                  tertiary = PaneAdaptedValue.Hidden,
              ),
              listPane = { Box { panes.list.Content() } },
              detailPane = {
                  Box {
                      DetailPane(
                          detail = panes.detail,
                          previousDetail = previousDetail,
                          placeholderAction = panes.presentation
                              .placeholderAction,
                          onBackAction = onBackAction,
                      )
                  }
              },
          )
      }
  }
  ```

  `ListDetailSceneStrategy.kt`, тело `calculateScene`:
  ```kotlin
          if (directive.maxHorizontalPartitions < PANE_COUNT) return null
          return findListDetailPanes(entries)?.let { panes ->
              val previousEntries = entries.dropLast(n = 1)
              ListDetailScene(
                  panes = panes,
                  previousEntries = previousEntries,
                  previousDetail = findListDetailPanes(previousEntries)?.detail,
                  directive = directive,
                  onBackAction = onBack,
              )
          }
  ```

  `strata-navigation-adaptive/README.md`:
  ````markdown
  # strata-navigation-adaptive

  Список и деталь Strata рядом на широком окне. Отдельный артефакт: приложению с одной панелью он не нужен. Раскладку
  рисует `org.jetbrains.compose.material3.adaptive:adaptive-layout` — она экспериментальная, Strata проверена с
  версией 1.3.0. Типов этой библиотеки в API модуля нет, Material3 он не тянет.

  ## Подключение

  Экраны говорят, кто из них список, а кто деталь; у списка — своя заглушка:

  ```kotlin
  screen<AppRoute.Mail>(presentation = ListPanePresentation { EmptyLetter() }) { _ -> MailScreen() }
  screen<AppRoute.Letter>(presentation = DetailPanePresentation) { route -> LetterScreen(route.id) }
  ```

  Приложение передаёт стратегию хосту:

  ```kotlin
  StrataNavHost(holder, sceneStrategies = listOf(rememberListDetailStrategy()))
  ```

  Без стратегии экраны открываются по одному. Со стратегией для bottom sheet порядок в списке не важен: sheet и диалог
  показываются поверх пары.

  Список меняет деталь командой на свою запись: сам он на вершине стека, только пока деталь не открыта.

  ```kotlin
  navigator.execute(
      NavigationCommand.OnSelf(
          command = NavigationCommand.Push(route = AppRoute.Letter(id), ifExists = IfExists.PopTo),
      ),
  )
  ```

  Открытую деталь подсвечивает `LocalRoutesAbove`.

  ## Когда видны две панели

  Окно — от 840 dp в ширину. Высота не важна; сгиб складного устройства раскладка обходит. Что стоит рядом, решает
  верхняя запись стека:

  | Стек                                  | На широком окне      |
  |---------------------------------------|----------------------|
  | `[Почта]`                             | Почта и её заглушка  |
  | `[Почта, Письмо 1, Письмо 2]`         | Почта и Письмо 2     |
  | `[Почта, Письмо 1, Архив]`            | Архив и его заглушка |
  | `[Почта, Поиск, Письмо]`              | Письмо на всё окно   |
  | `[Письмо]`                            | Письмо на всё окно   |
  | Почта — во вкладке, Письмо — в корне  | Письмо на всё окно   |

  Экран без роли занимает всё окно — это не ошибка.

  Смена ширины окна — без перехода: экраны, их ViewModel и `rememberSaveable` те же.

  ## Анимация и «назад»

  «Назад» на любом окне снимает одну запись: настройки письма → письмо → заглушка.

  На широком окне меняется только правая панель: новая деталь проявляется, список стоит на месте. Жест «назад»
  показывает предыдущую деталь или заглушку по ходу пальца, отмена возвращает как было; `shownRoutes` меняется только
  после завершения. ViewModel ушедшей детали закрывается, когда анимация закончилась.

  Обычный экран поверх пары и узкое окно — переходы приложения из `StrataTransitions`.

  ## Заглушка

  Видна справа, пока деталь не открыта; на узком окне её нет. Она только показывает: у неё нет маршрута, ViewModel и
  команд навигации.

  ## Ссылка на деталь

  Список под деталь стратегия не достраивает: маршрут знает приложение. Ссылка открывает оба экрана:

  ```kotlin
  holder.execute(NavigationCommand.NewStack(listOf(AppRoute.Mail, AppRoute.Letter(id = 7))))
  ```
  ````

  `strata-navigation/README.md`, абзац «Стратегия, которая показывает записи рядом (список и деталь)…» — в конец:
  ```markdown
  Готовая стратегия «список + деталь» — `strata-navigation-adaptive`.
  ```
- [x] 4. Запустить `./gradlew :strata-navigation-adaptive:desktopTest` — `BUILD SUCCESSFUL`
- [x] 5. Запустить `./gradlew :strata-navigation-adaptive:check` — `BUILD SUCCESSFUL`; дампы API не меняются
- [x] 6. Коммит — тест и код вместе

### Приёмка
- [x] Запустить `./gradlew check` — `BUILD SUCCESSFUL`
- [x] Что даёт этот PR — проверено: деталь проявляется, жест «назад» ведёт правую панель
- [x] Крайние случаи обработаны: отмена жеста, предпросмотр заглушки, быстрые тапы
- [x] Документация: `strata-navigation-adaptive/README.md`, `strata-navigation/README.md`

## PR 4: пример «список + деталь» в демо
**Объём:** `sample/list-detail` — пример; `sample/app-android`, `sample/app-desktop` — подключение; ≈ 19 файлов

### Задача 5: Модуль `sample/list-detail`
- Изменить: `settings.gradle.kts` — модуль
- Создать: `sample/list-detail/build.gradle.kts` и 7 файлов примера
- Создать: `ListDetailScreensSpec.kt`, `ListDetailScreensSpecData.kt` — замена детали, подсветка, вкладки, узкое окно

- [x] 1. Тест — файлы в `sample/list-detail/src/desktopTest/kotlin/io/github/nakulov/strata/sample/list/detail/`

  `ListDetailScreensSpecData.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.list.detail

  import androidx.compose.ui.geometry.Size

  const val SECOND_TAB_TEXT = "Вкладка: Второй список"
  const val SECOND_LIST_TEXT = "Второй список"
  const val EMPTY_TEXT = "Выберите элемент"
  const val OPEN_FIRST_TEXT = "Открыть элемент 1"
  const val OPEN_SECOND_TEXT = "Открыть элемент 2"
  const val FIRST_ITEM_TEXT = "Элемент 1"
  const val SECOND_ITEM_TEXT = "Элемент 2"
  const val INCREMENT_TEXT = "Плюс один"
  const val COUNT_ONE_TEXT = "Счёт: 1"
  const val OPEN_SETTINGS_TEXT = "Настройки элемента"
  const val SETTINGS_TEXT = "Настройки поверх элемента"
  const val CLOSE_SETTINGS_TEXT = "Назад к элементу"

  fun makeWideWindow(): Size {
      return Size(width = 1000f, height = 700f)
  }

  fun makeNarrowWindow(): Size {
      return Size(width = 400f, height = 700f)
  }
  ```

  `ListDetailScreensSpec.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.list.detail

  import androidx.compose.ui.test.ExperimentalTestApi
  import androidx.compose.ui.test.assertIsNotSelected
  import androidx.compose.ui.test.assertIsSelected
  import androidx.compose.ui.test.onNodeWithText
  import androidx.compose.ui.test.performClick
  import androidx.compose.ui.test.runSkikoComposeUiTest
  import io.github.nakulov.kotestkit.then
  import io.github.nakulov.kotestkit.`when`
  import io.github.nakulov.strata.navigation.adaptive.scene.rememberListDetailStrategy
  import io.github.nakulov.strata.navigation.host.StrataNavHost
  import io.github.nakulov.strata.navigation.log.StrataNavigationLogger
  import io.github.nakulov.strata.navigation.screen.Screens
  import io.github.nakulov.strata.navigation.test.testNavigationHolder
  import io.github.nakulov.strata.sample.list.detail.navigation.ListDetailRoute
  import io.kotest.core.spec.IsolationMode
  import io.kotest.core.spec.style.BehaviorSpec
  import io.mockk.mockk

  @OptIn(ExperimentalTestApi::class)
  class ListDetailScreensSpec : BehaviorSpec({
      isolationMode = IsolationMode.InstancePerRoot

      // Мок без заглушек: предупреждение держателя роняет тест.
      val logger = mockk<StrataNavigationLogger>()
      val holder = testNavigationHolder(
          Screens(createListDetailScreens()),
          ListDetailRoute.Container,
          logger,
      )

      given(name = "широкое окно: второй элемент вместо первого") {
          `when` {
              runSkikoComposeUiTest(size = makeWideWindow()) {
                  setContent { StrataNavHost(holder, sceneStrategies = listOf(rememberListDetailStrategy())) }
                  onNodeWithText(EMPTY_TEXT).assertExists()
                  onNodeWithText(OPEN_FIRST_TEXT).performClick()
                  onNodeWithText(OPEN_SECOND_TEXT).performClick()
                  waitForIdle()
                  then {
                      onNodeWithText(SECOND_ITEM_TEXT).assertExists()
                      onNodeWithText(FIRST_ITEM_TEXT).assertDoesNotExist()
                      onNodeWithText(OPEN_SECOND_TEXT).assertIsSelected()
                      onNodeWithText(OPEN_FIRST_TEXT).assertIsNotSelected()
                      onNodeWithText(SECOND_TAB_TEXT).assertExists()
                  }
              }
          }
      }

      given(name = "широкое окно: тап по уже открытому элементу") {
          `when` {
              runSkikoComposeUiTest(size = makeWideWindow()) {
                  setContent { StrataNavHost(holder, sceneStrategies = listOf(rememberListDetailStrategy())) }
                  onNodeWithText(OPEN_FIRST_TEXT).performClick()
                  onNodeWithText(INCREMENT_TEXT).performClick()
                  onNodeWithText(OPEN_FIRST_TEXT).performClick()
                  waitForIdle()
                  then {
                      onNodeWithText(COUNT_ONE_TEXT).assertExists()
                  }
              }
          }
      }

      given(name = "широкое окно: настройки поверх элемента и обратно") {
          `when` {
              runSkikoComposeUiTest(size = makeWideWindow()) {
                  setContent { StrataNavHost(holder, sceneStrategies = listOf(rememberListDetailStrategy())) }
                  onNodeWithText(OPEN_FIRST_TEXT).performClick()
                  onNodeWithText(OPEN_SETTINGS_TEXT).performClick()
                  waitForIdle()
                  onNodeWithText(SETTINGS_TEXT).assertExists()
                  onNodeWithText(OPEN_FIRST_TEXT).assertIsSelected()
                  onNodeWithText(CLOSE_SETTINGS_TEXT).performClick()
                  waitForIdle()
                  then {
                      onNodeWithText(SETTINGS_TEXT).assertDoesNotExist()
                      onNodeWithText(FIRST_ITEM_TEXT).assertExists()
                  }
              }
          }
      }

      given(name = "широкое окно: вторая вкладка") {
          `when` {
              runSkikoComposeUiTest(size = makeWideWindow()) {
                  setContent { StrataNavHost(holder, sceneStrategies = listOf(rememberListDetailStrategy())) }
                  onNodeWithText(SECOND_TAB_TEXT).performClick()
                  waitForIdle()
                  then {
                      onNodeWithText(SECOND_LIST_TEXT).assertExists()
                      onNodeWithText(EMPTY_TEXT).assertExists()
                  }
              }
          }
      }

      given(name = "узкое окно: элемент на всё окно, панели вкладок нет") {
          `when` {
              runSkikoComposeUiTest(size = makeNarrowWindow()) {
                  setContent { StrataNavHost(holder, sceneStrategies = listOf(rememberListDetailStrategy())) }
                  onNodeWithText(SECOND_TAB_TEXT).assertExists()
                  onNodeWithText(OPEN_FIRST_TEXT).performClick()
                  waitForIdle()
                  then {
                      onNodeWithText(FIRST_ITEM_TEXT).assertExists()
                      onNodeWithText(OPEN_FIRST_TEXT).assertDoesNotExist()
                      onNodeWithText(SECOND_TAB_TEXT).assertDoesNotExist()
                  }
              }
          }
      }
  })
  ```
- [x] 2. Минимальный код

  `settings.gradle.kts`, после `include(":sample:app-desktop")`:
  ```kotlin
  include(":sample:list-detail")
  ```

  `sample/list-detail/build.gradle.kts`:
  ```kotlin
  plugins {
      alias(libs.plugins.strata.sample.library)
      alias(libs.plugins.strata.serialization)
  }

  kotlin {
      sourceSets {
          commonMain.dependencies {
              // ScreenFactory и Route — в API модуля: приложение кладёт фабрики в свой Screens.
              api(projects.strataNavigation)
              implementation(projects.strataNavigationAdaptive)
              implementation(libs.compose.foundation)
          }
          // UI-тесты Compose — только на десктопе: Android host-тестам нужен Robolectric.
          getByName(/* name = */ "desktopTest").dependencies {
              implementation(projects.strataNavigationTest)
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

  Файлы примера — в `sample/list-detail/src/commonMain/kotlin/io/github/nakulov/strata/sample/list/detail/`.

  `navigation/ListDetailRoute.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.list.detail.navigation

  import io.github.nakulov.strata.navigation.Route
  import kotlinx.serialization.SerialName
  import kotlinx.serialization.Serializable

  // Без @Serializable у родителя: Screens сохраняет маршруты полиморфно по классам экранов. Имена — с префиксом
  // модуля: Screens приложения держит маршруты всех примеров.
  sealed interface ListDetailRoute : Route {

      @Serializable
      @SerialName("list_detail")
      data object Container : ListDetailRoute

      @Serializable
      @SerialName("list_detail_items")
      data class Items(
          @SerialName("title")
          val title: String,
      ) : ListDetailRoute

      @Serializable
      @SerialName("list_detail_item")
      data class Item(
          @SerialName("id")
          val id: Int,
      ) : ListDetailRoute

      @Serializable
      @SerialName("list_detail_settings")
      data object Settings : ListDetailRoute
  }
  ```

  `ListDetailScreens.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.list.detail

  import io.github.nakulov.strata.navigation.adaptive.presentation.DetailPanePresentation
  import io.github.nakulov.strata.navigation.adaptive.presentation.ListPanePresentation
  import io.github.nakulov.strata.navigation.screen.ScreenFactory
  import io.github.nakulov.strata.navigation.screen.container
  import io.github.nakulov.strata.navigation.screen.screen
  import io.github.nakulov.strata.sample.list.detail.detail.EmptyItem
  import io.github.nakulov.strata.sample.list.detail.detail.ItemDetail
  import io.github.nakulov.strata.sample.list.detail.detail.ItemSettings
  import io.github.nakulov.strata.sample.list.detail.list.ItemList
  import io.github.nakulov.strata.sample.list.detail.navigation.ListDetailRoute
  import io.github.nakulov.strata.sample.list.detail.shell.ListDetailShell

  private const val FIRST_TAB = "Первый список"
  private const val SECOND_TAB = "Второй список"

  /**
   * Экраны примера «список + деталь» для `Screens` приложения; пример открывается маршрутом
   * [ListDetailRoute.Container]: две вкладки со списками, деталь и её настройки — справа на широком окне. Хосту нужна
   * стратегия `rememberListDetailStrategy()`, без неё экраны открываются по одному.
   */
  fun createListDetailScreens(): Set<ScreenFactory<*>> {
      return setOf(
          createContainer(),
          screen<ListDetailRoute.Items>(presentation = ListPanePresentation { EmptyItem() }) { route ->
              ItemList(route.title)
          },
          screen<ListDetailRoute.Item>(presentation = DetailPanePresentation) { route -> ItemDetail(route.id) },
          screen<ListDetailRoute.Settings>(presentation = DetailPanePresentation) { _ -> ItemSettings() },
      )
  }

  private fun createContainer(): ScreenFactory<ListDetailRoute.Container> {
      return container<ListDetailRoute.Container>(
          tabsFunction = { _ ->
              listOf(ListDetailRoute.Items(title = FIRST_TAB), ListDetailRoute.Items(title = SECOND_TAB))
          },
      ) { _, scope -> ListDetailShell(scope) }
  }
  ```

  `shell/ListDetailShell.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.list.detail.shell

  import androidx.compose.foundation.background
  import androidx.compose.foundation.clickable
  import androidx.compose.foundation.layout.Box
  import androidx.compose.foundation.layout.Column
  import androidx.compose.foundation.layout.Row
  import androidx.compose.foundation.layout.fillMaxSize
  import androidx.compose.foundation.layout.fillMaxWidth
  import androidx.compose.foundation.layout.padding
  import androidx.compose.foundation.text.BasicText
  import androidx.compose.runtime.Composable
  import androidx.compose.ui.Modifier
  import androidx.compose.ui.graphics.Color
  import androidx.compose.ui.unit.dp
  import io.github.nakulov.strata.navigation.Route
  import io.github.nakulov.strata.navigation.command.NavigationCommand
  import io.github.nakulov.strata.navigation.host.LocalNavigator
  import io.github.nakulov.strata.navigation.host.containerPanel
  import io.github.nakulov.strata.navigation.screen.ContainerScope
  import io.github.nakulov.strata.sample.list.detail.navigation.ListDetailRoute

  private const val TAB_PADDING = 16
  private const val TAB_MARK = "Вкладка: "
  private val PANEL_COLOR = Color.LightGray
  private val ACTIVE_TAB_COLOR = Color.White

  // Панель вкладок видна, пока виден список: на узком окне открытая деталь занимает всё окно, и панель уезжает с ним.
  @Composable
  internal fun ListDetailShell(scope: ContainerScope) {
      Column(modifier = Modifier.fillMaxSize()) {
          Box(modifier = Modifier.weight(weight = 1f)) {
              scope.Content()
          }
          if (scope.activeTab in scope.shownRoutes) {
              TabsPanel(scope)
          }
      }
  }

  @Composable
  private fun TabsPanel(scope: ContainerScope) {
      val navigator = LocalNavigator.current
      Row(
          modifier = Modifier.containerPanel(scope)
              .fillMaxWidth()
              .background(PANEL_COLOR),
      ) {
          scope.tabs
              .forEach { tab ->
                  val tabColor = if (tab == scope.activeTab) ACTIVE_TAB_COLOR else PANEL_COLOR
                  BasicText(
                      text = getTabTitle(tab),
                      modifier = Modifier.background(tabColor)
                          .clickable { navigator.execute(NavigationCommand.SelectTab(tab = tab)) }
                          .padding(all = TAB_PADDING.dp),
                  )
              }
      }
  }

  private fun getTabTitle(tab: Route): String {
      return if (tab is ListDetailRoute.Items) TAB_MARK + tab.title else ""
  }
  ```

  `list/ItemList.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.list.detail.list

  import androidx.compose.foundation.background
  import androidx.compose.foundation.layout.Column
  import androidx.compose.foundation.layout.fillMaxSize
  import androidx.compose.foundation.layout.fillMaxWidth
  import androidx.compose.foundation.layout.padding
  import androidx.compose.foundation.selection.selectable
  import androidx.compose.foundation.text.BasicText
  import androidx.compose.runtime.Composable
  import androidx.compose.ui.Modifier
  import androidx.compose.ui.graphics.Color
  import androidx.compose.ui.unit.dp
  import io.github.nakulov.strata.navigation.command.IfExists
  import io.github.nakulov.strata.navigation.command.NavigationCommand
  import io.github.nakulov.strata.navigation.host.LocalNavigator
  import io.github.nakulov.strata.navigation.host.LocalRoutesAbove
  import io.github.nakulov.strata.sample.list.detail.navigation.ListDetailRoute

  private const val ITEM_COUNT = 5
  private const val ITEM_PADDING = 16
  private const val ITEM_TITLE = "Открыть элемент "
  private val SELECTED_COLOR = Color.LightGray

  // Список меняет деталь через OnSelf: над ним на вершине стека открыта другая. PopTo — тап по открытому элементу
  // оставляет его как есть. Подсветка — из дерева: верна после «назад» и когда над деталью открыты настройки.
  @Composable
  internal fun ItemList(title: String) {
      val navigator = LocalNavigator.current
      val openItem = LocalRoutesAbove.current
          .filterIsInstance<ListDetailRoute.Item>()
          .firstOrNull()
      Column(
          modifier = Modifier.fillMaxSize()
              .background(Color.White),
      ) {
          BasicText(text = title, modifier = Modifier.padding(all = ITEM_PADDING.dp))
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

  private fun createOpenCommand(route: ListDetailRoute.Item): NavigationCommand {
      return NavigationCommand.OnSelf(
          command = NavigationCommand.Push(route = route, ifExists = IfExists.PopTo),
      )
  }
  ```

  `detail/ItemDetail.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.list.detail.detail

  import androidx.compose.foundation.background
  import androidx.compose.foundation.clickable
  import androidx.compose.foundation.layout.Column
  import androidx.compose.foundation.layout.fillMaxSize
  import androidx.compose.foundation.layout.padding
  import androidx.compose.foundation.text.BasicText
  import androidx.compose.runtime.Composable
  import androidx.compose.runtime.getValue
  import androidx.compose.runtime.mutableIntStateOf
  import androidx.compose.runtime.saveable.rememberSaveable
  import androidx.compose.runtime.setValue
  import androidx.compose.ui.Modifier
  import androidx.compose.ui.graphics.Color
  import androidx.compose.ui.unit.dp
  import io.github.nakulov.strata.navigation.command.NavigationCommand
  import io.github.nakulov.strata.navigation.host.LocalNavigator
  import io.github.nakulov.strata.sample.list.detail.navigation.ListDetailRoute

  private const val SCREEN_PADDING = 16
  private const val TITLE = "Элемент "
  private const val COUNT_PREFIX = "Счёт: "
  private const val INCREMENT = "Плюс один"
  private const val OPEN_SETTINGS = "Настройки элемента"

  // Счёт — в rememberSaveable: тап по уже открытому элементу и смена ширины окна его не сбрасывают.
  @Composable
  internal fun ItemDetail(id: Int) {
      val navigator = LocalNavigator.current
      var count by rememberSaveable { mutableIntStateOf(value = 0) }
      Column(
          modifier = Modifier.fillMaxSize()
              .background(Color.White)
              .padding(all = SCREEN_PADDING.dp),
      ) {
          BasicText(text = TITLE + id)
          BasicText(text = COUNT_PREFIX + count)
          BasicText(text = INCREMENT, modifier = Modifier.clickable { count++ })
          BasicText(
              text = OPEN_SETTINGS,
              modifier = Modifier.clickable {
                  navigator.execute(NavigationCommand.Push(route = ListDetailRoute.Settings))
              },
          )
      }
  }
  ```

  `detail/ItemSettings.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.list.detail.detail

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
  import io.github.nakulov.strata.navigation.command.NavigationCommand
  import io.github.nakulov.strata.navigation.host.LocalNavigator

  private const val SCREEN_PADDING = 16
  private const val TITLE = "Настройки поверх элемента"
  private const val BACK = "Назад к элементу"

  @Composable
  internal fun ItemSettings() {
      val navigator = LocalNavigator.current
      Column(
          modifier = Modifier.fillMaxSize()
              .background(Color.White)
              .padding(all = SCREEN_PADDING.dp),
      ) {
          BasicText(text = TITLE)
          BasicText(text = BACK, modifier = Modifier.clickable { navigator.execute(NavigationCommand.Pop()) })
      }
  }
  ```

  `detail/EmptyItem.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.list.detail.detail

  import androidx.compose.foundation.background
  import androidx.compose.foundation.layout.Box
  import androidx.compose.foundation.layout.fillMaxSize
  import androidx.compose.foundation.text.BasicText
  import androidx.compose.runtime.Composable
  import androidx.compose.ui.Alignment
  import androidx.compose.ui.Modifier
  import androidx.compose.ui.graphics.Color

  private const val EMPTY = "Выберите элемент"

  @Composable
  internal fun EmptyItem() {
      Box(
          modifier = Modifier.fillMaxSize()
              .background(Color.White),
          contentAlignment = Alignment.Center,
      ) {
          BasicText(text = EMPTY)
      }
  }
  ```
- [x] 3. Запустить `./gradlew :sample:list-detail:desktopTest` — `BUILD SUCCESSFUL`
- [x] 4. Запустить `./gradlew :sample:list-detail:check` — `BUILD SUCCESSFUL`
- [x] 5. Коммит — тест и код вместе

### Задача 6: Пример в демо Android и десктопа
- Изменить: `sample/app-desktop/src/test/kotlin/io/github/nakulov/strata/sample/app/desktop/DemoAppSpec.kt:103`, `DemoAppSpecData.kt:21` — пункт демо
- Изменить: `sample/app-desktop/build.gradle.kts:9`, `sample/app-desktop/src/main/kotlin/io/github/nakulov/strata/sample/app/desktop/DemoApp.kt:15`, `navigation/DemoScreens.kt` — десктоп
- Изменить: `sample/app-android/build.gradle.kts:9`, `sample/app-android/src/main/kotlin/io/github/nakulov/strata/sample/app/android/MainActivity.kt:21`, `navigation/DemoScreens.kt` — Android

- [x] 1. Падающий тест: пункт «Пример: список и деталь» открывает пару

  `DemoAppSpecData.kt`, перед `const val OPEN_WINDOWS_SAMPLE`:
  ```kotlin
  const val OPEN_LIST_DETAIL_SAMPLE = "Пример: список и деталь"
  const val OPEN_FIRST_ITEM = "Открыть элемент 1"
  const val OPENED_ITEM = "Элемент 1"
  ```

  `DemoAppSpec.kt`, перед `given(name = "пункт «Пример: окна»")`:
  ```kotlin
      given(name = "пункт «Пример: список и деталь»") {
          `when` {
              runComposeUiTest {
                  setContent { DemoApp(screens) }
                  onNodeWithText(OPEN_LIST_DETAIL_SAMPLE).performClick()
                  waitForIdle()
                  onNodeWithText(OPEN_FIRST_ITEM).performClick()
                  waitForIdle()
                  then {
                      onNodeWithText(OPEN_FIRST_ITEM).assertExists()
                      onNodeWithText(OPENED_ITEM).assertExists()
                  }
              }
          }
      }

  ```
- [x] 2. Запустить `./gradlew :sample:app-desktop:test --tests '*DemoAppSpec*'` — падает случай «пункт «Пример: список и деталь»»: узла с текстом «Пример: список и деталь» нет
- [x] 3. Минимальный код

  `sample/app-desktop/build.gradle.kts`, в `dependencies`: после `implementation(projects.strataNavigation)` — первая строка, перед `implementation(projects.sample.sheet)` — вторая:
  ```kotlin
      implementation(projects.strataNavigationAdaptive)
      implementation(projects.sample.listDetail)
  ```

  `DemoApp.kt` — импорт перед `…host.StrataNavHost` и хост:
  ```kotlin
  import io.github.nakulov.strata.navigation.adaptive.scene.rememberListDetailStrategy
  ```
  ```kotlin
      StrataNavHost(holder, sceneStrategies = listOf(rememberListDetailStrategy(), rememberBottomSheetStrategy()))
  ```

  `sample/app-desktop/…/navigation/DemoScreens.kt`:
  ```kotlin
  // импорты — перед io.github.nakulov.strata.sample.palette.PaletteRoute
  import io.github.nakulov.strata.sample.list.detail.createListDetailScreens
  import io.github.nakulov.strata.sample.list.detail.navigation.ListDetailRoute
  ```
  ```kotlin
  // после OPEN_SHEET_SAMPLE
  private const val OPEN_LIST_DETAIL_SAMPLE = "Пример: список и деталь"
  ```
  ```kotlin
  // createDemoScreens
      val sampleScreens = createTabsScreens() + createWizardScreens() + createSheetScreens() +
          createListDetailScreens() + createWindowsScreens(opener, logger)
  ```
  ```kotlin
  // createHomeScreen, после строки OPEN_SHEET_SAMPLE
                  OPEN_LIST_DETAIL_SAMPLE to NavigationCommand.Push(route = ListDetailRoute.Container),
  ```

  `sample/app-android/build.gradle.kts`, в `dependencies`: после `implementation(projects.strataNavigation)` — первая строка, перед `implementation(projects.sample.sheet)` — вторая:
  ```kotlin
      implementation(projects.strataNavigationAdaptive)
      implementation(projects.sample.listDetail)
  ```

  `MainActivity.kt` — импорт перед `…host.StrataNavHost` и хост:
  ```kotlin
  import io.github.nakulov.strata.navigation.adaptive.scene.rememberListDetailStrategy
  ```
  ```kotlin
              StrataNavHost(
                  holder = holder,
                  sceneStrategies = listOf(rememberListDetailStrategy(), rememberBottomSheetStrategy()),
              )
  ```

  `sample/app-android/…/navigation/DemoScreens.kt` — импорты, константа и пункт `createHomeScreen` как на десктопе; `createDemoScreens`:
  ```kotlin
      val sampleScreens = createTabsScreens() + createWizardScreens() + createSheetScreens() +
          createListDetailScreens()
  ```
- [x] 4. Запустить `./gradlew :sample:app-desktop:test --tests '*DemoAppSpec*'` — `BUILD SUCCESSFUL`
- [x] 5. Запустить `./gradlew :sample:app-desktop:check :sample:app-android:check :sample:app-android:assembleDebug` — `BUILD SUCCESSFUL`
- [x] 6. Коммит — тест и код вместе

### Приёмка
- [x] Запустить `./gradlew check` — `BUILD SUCCESSFUL`
- [x] Запустить `./gradlew :sample:app-android:assembleDebug` — `BUILD SUCCESSFUL`
- [x] Что даёт этот PR — проверено: пример открывается в обоих демо (`DemoAppSpec` десктопа, стратегия подключена в `MainActivity`, `assembleDebug` зелёный)
- [x] Крайние случаи обработаны: тап по открытому элементу, настройки поверх элемента, узкое окно (случаи `ListDetailScreensSpec`)
- [x] Критерии цели из «Обзора» — по пунктам к1–к9 (к1–к7 — спеки PR 1–3, к8 — README модуля, к9 — спеки примера и демо)

## Открыто
- Нет

## После завершения
- Android, окно от 840 dp (планшет): «Пример: список и деталь» → элемент → «Настройки элемента» → жест «назад» наполовину: справа проступает элемент, список на месте; отпустить обратно — настройки вернулись; довести — остался элемент. Ещё раз «назад» — заглушка, подсветки в списке нет.
- Android, складной эмулятор: открыть элемент в развёрнутом и полусогнутом виде — сгиб не перекрывает ни список, ни деталь.
- Android, узкое окно (телефон): открыть элемент — деталь на всё окно, панель вкладок уезжает вместе со списком без рывка; «назад» — возвращается.
- Десктоп, `./gradlew :sample:app-desktop:run`: открыть элемент, нажать «Плюс один», сузить окно меньше 840 dp и расширить — раскладка меняется сразу, без растворения, счёт прежний.
- Десктоп: тапы по разным элементам — справа новая деталь, подсветка на ней; «назад» — подсветка верна.
