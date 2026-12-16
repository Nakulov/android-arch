# Экран показывается в bottom sheet

**Цель:** экран подключает bottom sheet через `BottomSheetPresentation`, а приложение показывает его стратегией `rememberBottomSheetStrategy()`.
**Архитектура:** новый артефакт `strata-navigation-material3` рисует верхнюю запись стека в `ModalBottomSheet` через `OverlayScene`. Закрывает sheet `Navigator` самой записи: `strata-navigation` кладёт его в метаданные записи под публичным ключом `NavigatorKey`. MVI экрана о виде показа не знает.
**Стек:** Kotlin Multiplatform (Android, десктоп), Compose Multiplatform 1.13.0, Navigation 3, Material3 1.13.0, Kotest + KotestKit, mockk.

---

## Ограничения
- `material3` — 1.13.0: стабильная, решено в задаче #107.
- Оформление — только в стратегии, не в `BottomSheetPresentation`: одно на приложение.
- Пример — без предметной области.
- UI-тесты Compose — только на десктопе: Android host-тестам нужен Robolectric.
- Жёсткие: новые файлы — в пакетах по смыслу, не плоско; зоны ответственности не смешивать.
<!-- Упёрся в ограничение — остановись, новый круг обсуждения с пользователем. -->

## Обзор
- Что реализуется: артефакт `strata-navigation-material3`, ключ `NavigatorKey` в `strata-navigation`, пример `sample/sheet`, пункт «Пример: sheet» в демо.
- Какую проблему решает, что даёт: каждый проект сам писал `SceneStrategy` для sheet и сам следил, чтобы закрылась нужная запись. Теперь это делает библиотека, а навигация не тянет дизайн-систему.
- Как встраивается: `StrataNavHost(sceneStrategies = …)` уже принимает свои стратегии; sheet — одна из них.
- Критерии цели:
  - `check` новых и изменённых модулей — `BUILD SUCCESSFUL`;
  - свайп, касание мимо и «назад» снимают запись sheet без результата;
  - каждый из трёх запретов закрытия работает;
  - `Pop(result)` отдаёт результат экрану под sheet;
  - закрытие после `Pop` не снимает экран под sheet;
  - оформление задаёт приложение, промежуточную высоту — экран.

## Контекст
- Задействованные файлы:
  - `strata-navigation/src/commonMain/kotlin/io/github/nakulov/strata/navigation/host/HostEntryFactory.kt:36` — собирает `NavEntry`, метаданные берёт у `Presentation`;
  - `strata-navigation/README.md:119` — абзац о `sceneStrategies`;
  - `sample/app-android`, `sample/app-desktop` — демо, меню примеров в `navigation/DemoScreens.kt`.
- Паттерны: `Presentation` с метаданными — `DialogPresentation`; устройство примера — `sample/wizard` и `sample/palette`.
- Зависимости: `org.jetbrains.compose.material3:material3:1.13.0` из Maven Central — новая.
- `SheetBackInput` — третья копия `HostBackInput` / `AppBackInput`. Принято при ревью плана: копия остаётся, у помощников тестов разных модулей нет общего места. Вынос в `strata-navigation-test` — отдельной задачей, с согласия пользователя.
- Образец `strata-navigation/src/desktopTest/kotlin/io/github/nakulov/strata/navigation/host/HostBackInput.kt:6` публичный и нарушает KT-CLASS-6, пишем по банку: классы и composable-помощники тестов — `internal`.

## Структура файлов

PR 1 — запись отдаёт стратегии свой `Navigator`:
- Создать: `strata-navigation/src/commonMain/kotlin/io/github/nakulov/strata/navigation/host/NavigatorKey.kt` — ключ метаданных с `Navigator` записи
- Изменить: `strata-navigation/src/commonMain/kotlin/io/github/nakulov/strata/navigation/host/HostEntryFactory.kt:36` — `Navigator` в метаданных записи
- Создать: `strata-navigation/src/commonTest/kotlin/io/github/nakulov/strata/navigation/host/HostEntryFactorySpec.kt`, `HostEntryFactorySpecData.kt` — `Navigator` в метаданных, метаданные `Presentation` остаются
- Изменить: `strata-navigation/README.md:121` — закрытие записи из своей стратегии
- Изменить (порождённые): `strata-navigation/api/android/strata-navigation.api`, `strata-navigation/api/desktop/strata-navigation.api`

PR 2 — экран показывается в sheet; `M` = `strata-navigation-material3`, `P` = `kotlin/io/github/nakulov/strata/navigation/material3`:
- Изменить: `settings.gradle.kts:67` — модуль в сборке
- Изменить: `gradle/libs.versions.toml:6,30` — версия и библиотека `compose-material3`
- Создать: `M/build.gradle.kts` — сборка модуля
- Создать: `M/README.md` — как подключить
- Создать: `M/src/commonMain/P/presentation/BottomSheetPresentation.kt` — настройки закрытия экрана в sheet
- Создать: `M/src/commonMain/P/scene/BottomSheetCloser.kt` — закрывает запись sheet
- Создать: `M/src/commonMain/P/scene/BottomSheetScene.kt` — рисует запись в `ModalBottomSheet`
- Создать: `M/src/commonMain/P/scene/BottomSheetSceneStrategy.kt` — выбирает запись для sheet
- Создать: `M/src/commonMain/P/scene/RememberBottomSheetStrategy.kt` — вход для приложения: `rememberBottomSheetStrategy(): SceneStrategy<Route>`
- Создать: `M/src/commonTest/P/scene/BottomSheetCloserSpec.kt` — закрытие своей записи
- Создать: `M/src/desktopTest/P/scene/RememberBottomSheetStrategySpec.kt`, `RememberBottomSheetStrategySpecData.kt` — поведение sheet в хосте
- Создать: `M/src/desktopTest/P/scene/SheetTestRoute.kt` — маршруты теста
- Создать: `M/src/desktopTest/P/scene/SheetTestResult.kt` — результат теста
- Создать: `M/src/desktopTest/P/scene/SheetTestScreen.kt` — экран теста
- Создать: `M/src/desktopTest/P/scene/SheetTestHost.kt` — хост со стратегией sheet
- Создать: `M/src/desktopTest/P/scene/SheetBackInput.kt` — «назад» платформы
- Создать: `M/src/desktopTest/P/scene/SheetGestures.kt` — жесты пользователя над sheet
- Создать (порождённые): `M/api/android/strata-navigation-material3.api`, `M/api/desktop/strata-navigation-material3.api`

PR 3 — sheet настраивается:
- Создать: `M/src/commonMain/P/style/BottomSheetStyle.kt` — оформление всех sheet приложения
- Изменить: `BottomSheetScene.kt`, `BottomSheetSceneStrategy.kt`, `RememberBottomSheetStrategy.kt` — оформление доходит до sheet
- Изменить: `BottomSheetPresentation.kt` — `hasPartialHeight`
- Создать: `M/src/commonTest/P/presentation/BottomSheetPresentationSpec.kt` — настройки в метаданных, запрет бессмысленного сочетания
- Изменить: `RememberBottomSheetStrategySpec.kt`, `RememberBottomSheetStrategySpecData.kt`, `SheetTestHost.kt`, `SheetTestScreen.kt`, `SheetGestures.kt` — случаи оформления и высоты
- Изменить: `M/README.md`, `strata-navigation/README.md` — настройки; ссылка на модуль
- Изменить (порождённые): два дампа `M/api`

PR 4 — пример; `S` = `sample/sheet`, `Q` = `kotlin/io/github/nakulov/strata/sample/sheet`:
- Изменить: `settings.gradle.kts:75` — модуль в сборке
- Создать: `S/build.gradle.kts` — сборка модуля
- Создать: `S/src/commonMain/Q/SheetScreens.kt` — экраны примера для приложения: `createSheetScreens(): Set<ScreenFactory<*>>`
- Создать: `S/src/commonMain/Q/navigation/SheetRoute.kt`, `SheetResult.kt`, `SheetNavigation.kt` — маршруты; результат; просьба экрана о переходе
- Создать: `S/src/commonMain/Q/feature/SheetAction.kt`, `SheetState.kt`, `SheetActor.kt`, `SheetFeature.kt` — фича счёта
- Создать: `S/src/commonMain/Q/screen/SheetActions.kt`, `SheetRouter.kt`, `SheetViewModel.kt`, `SheetView.kt`, `SheetScreen.kt` — экран в sheet
- Создать: `S/src/commonMain/Q/home/SheetHome.kt` — экран под sheet
- Создать: `S/src/desktopTest/Q/feature/SheetFeatureSpec.kt`, `S/src/desktopTest/Q/screen/SheetRouterSpec.kt`, `S/src/desktopTest/Q/SheetScreensSpec.kt`, `SheetScreensSpecData.kt` — счёт; результат в `Pop`; пример целиком

PR 5 — пример в демо:
- Изменить: `sample/app-android/build.gradle.kts:8`, `sample/app-desktop/build.gradle.kts:8` — зависимости
- Изменить: `sample/app-android/src/main/kotlin/io/github/nakulov/strata/sample/app/android/MainActivity.kt:20` — стратегия у хоста
- Изменить: `sample/app-android/src/main/kotlin/io/github/nakulov/strata/sample/app/android/navigation/DemoScreens.kt:15,32,44,57` — пункт меню
- Изменить: `sample/app-desktop/src/main/kotlin/io/github/nakulov/strata/sample/app/desktop/DemoApp.kt:14` — стратегия у хоста
- Изменить: `sample/app-desktop/src/main/kotlin/io/github/nakulov/strata/sample/app/desktop/navigation/DemoScreens.kt:13,30,45,58` — пункт меню
- Изменить: `sample/app-desktop/src/test/kotlin/io/github/nakulov/strata/sample/app/desktop/DemoAppSpec.kt:87`, `DemoAppSpecData.kt:18` — пункт открывает пример

## Прогресс
- `[x]` — сразу после завершения; ➕ — новая задача (только с согласия пользователя); ⚠️ — проблема или блокер.
- Отклонение от объёма — обнови план. Всё — не молча: сообщай пользователю.
- План синхронен с фактической работой.

## Обзор решения
- Подход и архитектура: Подходы: из груминга — `ModalBottomSheet` на `OverlayScene`.
- Решения:
  - `Navigator` записи — в её метаданных, ключ `NavigatorKey` публичный (изменено при плане). `LocalNavigator` есть только внутри содержимого записи, а `onBack` из `SceneStrategyScope` снимает любую верхнюю запись. `Pop` через `Navigator` записи, которая снята или накрыта, — `NotExecuted`. Ключ пригодится и своей стратегии проекта.
  - Пять PR вместо двух (изменено при плане): правка `strata-navigation` — отдельный смысл; модуль с оформлением и высотой — 22 файла при лимите 20, поэтому «показывается» и «настраивается» — разные PR; пример и подключение к демо вместе тоже больше лимита.
  - `hasPartialHeight = false` по умолчанию, в отличие от Material3: одно «назад» или один свайп сразу закрывает.
  - Промежуточная высота без свайпа — `require`: развернуть sheet нечем.
  - Без свайпа полоски нет: касание полоски в `ModalBottomSheet` закрывает sheet и при `sheetGesturesEnabled = false`.
  - Единственная запись стека показывается на всё окно: `OverlayScene` требует экран под собой.
  - Над уезжающим sheet открыт другой экран — sheet показывается снова: иначе осталось бы невидимое окно.
  - `hide()` отменяется, если пользователь держит sheet: отмена перехватывается, иначе сцена осталась бы навсегда.
- Как вписывается в систему: `Presentation` — данные экрана, `SceneStrategy` — приложения; обе точки расширения уже есть.
- Обратная совместимость: не нужна — модуль новый, `NavigatorKey` только добавляется. В PR 3 у `rememberBottomSheetStrategy` и `BottomSheetPresentation` появляются параметры с умолчаниями: выпуска между PR нет.
- Запасной: своя вёрстка sheet на `AnchoredDraggable` — переходим, если `ModalBottomSheet` на устройстве не даст закрыть sheet жестом «назад».
- Отклонено:
  - один артефакт на sheet и панели — тянет лишнее в обе стороны, разделить потом — ломающее изменение;
  - оформление в `BottomSheetPresentation` — повтор у каждого экрана;
  - общий `onBack` для закрытия — снимает экран под sheet (опыт: упал UI-тест);
  - флаг «закрыто» в сцене без `Navigator` записи — не видит, что над sheet открыт другой экран.

## Технические детали
- Структуры данных и изменения: метаданные записи = метаданные `Presentation` + `NavigatorKey`. Сохраняемое дерево навигации не меняется: метаданные не сохраняются.
- Параметры и форматы: `BottomSheetPresentation(isDismissibleOnBack = true, isDismissibleOnClickOutside = true, isDismissibleOnSwipe = true, hasPartialHeight = false)`; `rememberBottomSheetStrategy(shape, containerColor, maxWidth, dragHandleAction)` с умолчаниями из `BottomSheetDefaults`. Имя `dragHandleAction` — по KT-NAME-11, как `contentAction` в проекте; в Material3 параметр зовётся `dragHandle`.
- Поток обработки:
  - пользователь закрыл sheet: анимация → `onDismissRequest` → `BottomSheetCloser.close()` → `Pop()` своей записи → `onRemove`;
  - экран закрыл сам: `Pop(result)` → результат у экрана под sheet → `onRemove` помечает запись закрытой → `hide()` → NavDisplay убирает сцену. Поздний `onDismissRequest` ничего не снимает.
- `NavDisplay` держит первую сцену с тем же `key`: оформление читается из `State` при отрисовке, равенство сцены — по `key`.
- Порог покрытия: замеры 98,39 % (PR 2) и 97,75 % (PR 3); порог сразу 97, чтобы не снижать. Пример: 94,44 % после задачи 8, 98,82 % после задачи 9.
- Одна спека в KMP-модуле — `./gradlew :<модуль>:desktopTest --tests '*<Имя>*'`; спеки `commonTest` она тоже запускает.
- `Incremental compilation failed: The following FqNames can't be derived…` после смены API модуля — сбой инкрементальной сборки Kotlin, не кода: в опыте прошёл повтором той же команды.
- Предупреждения сборки об устаревших `compose.desktop.currentOs` и `runComposeUiTest` — как в соседних модулях, не ошибка.

## Состав работ
**Шаги реализации** (в этой кодовой базе):
- PR 1: стратегия показа закрывает именно свою запись
  - [x] Задача 1: `Navigator` записи — в её метаданных
  - [x] Приёмка
- PR 2: экран показывается в bottom sheet
  - [x] Задача 2: модуль и закрытие своей записи
  - [x] Задача 3: запись в `ModalBottomSheet`
  - [x] Задача 4: README модуля
  - [x] Приёмка
- PR 3: sheet настраивается
  - [x] Задача 5: оформление задаёт приложение
  - [x] Задача 6: промежуточную высоту задаёт экран
  - [x] Задача 7: настройки в README
  - [x] Приёмка
- PR 4: пример экрана в sheet
  - [x] Задача 8: фича и Router примера
  - [x] Задача 9: экраны примера
  - [ ] Приёмка
- PR 5: пример открывается из демо
  - [ ] Задача 10: пункт «Пример: sheet»
  - [ ] Приёмка

**После завершения** (внешнее, без чекбоксов):
- ручные проверки на Android и десктопе — раздел «После завершения».

## PR 1: стратегия показа закрывает именно свою запись
**Объём:** `strata-navigation` — ключ с `Navigator` записи; ≈ 7 файлов

### Задача 1: `Navigator` записи — в её метаданных
- Создать: `strata-navigation/src/commonMain/kotlin/io/github/nakulov/strata/navigation/host/NavigatorKey.kt` — ключ метаданных
- Изменить: `strata-navigation/src/commonMain/kotlin/io/github/nakulov/strata/navigation/host/HostEntryFactory.kt:36` — `Navigator` в метаданных
- Изменить: `strata-navigation/README.md:121` — как закрыть запись из своей стратегии
- Изменить: `strata-navigation/api/android/strata-navigation.api`, `strata-navigation/api/desktop/strata-navigation.api` — порождаются командой
- Создать: `strata-navigation/src/commonTest/kotlin/io/github/nakulov/strata/navigation/host/HostEntryFactorySpec.kt`, `HostEntryFactorySpecData.kt`

- [x] 1. Тест: `Navigator` записи в метаданных, метаданные `Presentation` остаются

  `HostEntryFactorySpec.kt`:
  ```kotlin
  package io.github.nakulov.strata.navigation.host

  import androidx.navigation3.runtime.get
  import io.github.nakulov.kotestkit.TestOptions
  import io.github.nakulov.kotestkit.shouldReturnTest
  import io.github.nakulov.strata.navigation.holder.NavigationHolder
  import io.github.nakulov.strata.navigation.holder.NavigationResultReceiver
  import io.github.nakulov.strata.navigation.holder.Navigator
  import io.kotest.core.spec.IsolationMode
  import io.kotest.core.spec.style.BehaviorSpec
  import io.mockk.every
  import io.mockk.mockk

  class HostEntryFactorySpec : BehaviorSpec({
      isolationMode = IsolationMode.InstancePerRoot

      val navigator = mockk<Navigator>()
      val receiver = mockk<NavigationResultReceiver>()
      val holder = mockk<NavigationHolder> {
          every { screens } returns makeEntryFactoryScreens()
          every { createNavigator(ENTRY_FACTORY_ID) } returns navigator
          every { createResultReceiver(ENTRY_FACTORY_ID) } returns receiver
      }
      val entryFactory = HostEntryFactory(holder, ContainerOwners())

      shouldReturnTest(
          expected = navigator,
          options = TestOptions(name = "Navigator записи — в её метаданных"),
      ) {
          entryFactory.createNavEntry(makeEntryFactoryEntry(), makeEntryFactoryState())
              .metadata[NavigatorKey]
      }

      shouldReturnTest(
          expected = ENTRY_FACTORY_PRESENTATION_VALUE,
          options = TestOptions(name = "метаданные Presentation остаются"),
      ) {
          entryFactory.createNavEntry(makeEntryFactoryEntry(), makeEntryFactoryState())
              .metadata[ENTRY_FACTORY_PRESENTATION_KEY]
      }
  })
  ```

  `HostEntryFactorySpecData.kt`:
  ```kotlin
  package io.github.nakulov.strata.navigation.host

  import io.github.nakulov.strata.navigation.TestRoute
  import io.github.nakulov.strata.navigation.screen.Presentation
  import io.github.nakulov.strata.navigation.screen.Screens
  import io.github.nakulov.strata.navigation.screen.screen
  import io.github.nakulov.strata.navigation.tree.NavigationState
  import io.github.nakulov.strata.navigation.tree.StackEntry

  const val ENTRY_FACTORY_ID = "home"
  const val ENTRY_FACTORY_PRESENTATION_KEY = "presentation"
  const val ENTRY_FACTORY_PRESENTATION_VALUE = "своя"

  fun makeEntryFactoryEntry(): StackEntry {
      return StackEntry(id = ENTRY_FACTORY_ID, route = TestRoute.Home)
  }

  fun makeEntryFactoryState(): NavigationState {
      return NavigationState(root = listOf(makeEntryFactoryEntry()))
  }

  fun makeEntryFactoryScreens(): Screens {
      return Screens(setOf(screen<TestRoute.Home>(presentation = makeEntryFactoryPresentation()) { _ -> }))
  }

  private fun makeEntryFactoryPresentation(): Presentation {
      return object : Presentation {

          override val metadata: Map<String, Any> =
              mapOf(ENTRY_FACTORY_PRESENTATION_KEY to ENTRY_FACTORY_PRESENTATION_VALUE)
      }
  }
  ```
- [x] 2. Минимальный код: ключ и `Navigator` в метаданных

  `NavigatorKey.kt`:
  ```kotlin
  package io.github.nakulov.strata.navigation.host

  import androidx.navigation3.runtime.NavMetadataKey
  import io.github.nakulov.strata.navigation.holder.Navigator

  /**
   * Ключ метаданных записи: `entry.metadata[NavigatorKey]` — `Navigator` этой записи для своей `SceneStrategy`. Экран
   * внутри записи берёт [LocalNavigator]; стратегия показа рисует вокруг записи, где его ещё нет. `Pop` этим
   * `Navigator` снимает именно эту запись: запись уже снята или над ней открыт другой экран — `NotExecuted`.
   * `onBack` из `SceneStrategyScope` снимает верхнюю запись, какой бы она ни была.
   */
  public object NavigatorKey : NavMetadataKey<Navigator>
  ```

  `HostEntryFactory.kt` — импорт после `androidx.navigation3.runtime.NavEntry` и строка 36:
  ```diff
   import androidx.navigation3.runtime.NavEntry
  +import androidx.navigation3.runtime.metadata
   import io.github.nakulov.strata.navigation.Route
  @@
  -            metadata = presentation.metadata,
  +            metadata = presentation.metadata + metadata { put(NavigatorKey, navigator) },
  ```

  `strata-navigation/README.md` — новый абзац после строки 121 (`` `StrataTransitions.default`. ``):
  ```markdown

  Своя `SceneStrategy` закрывает запись её же `Navigator` — `entry.metadata[NavigatorKey]`: `Pop` снимает только эту
  запись. `onBack` из `SceneStrategyScope` снимает верхнюю, какой бы она ни была, — после анимации закрытия это уже
  может быть другой экран.
  ```
- [x] 3. Запустить `./gradlew :strata-navigation:desktopTest --tests '*HostEntryFactorySpec*'` — `BUILD SUCCESSFUL`
- [x] 4. Запустить `./gradlew :strata-navigation:updateLegacyAbi` — в обоих дампах появился `NavigatorKey`; затем `./gradlew :strata-navigation:check` — `BUILD SUCCESSFUL`
- [x] 5. Коммит — тест, код, README и дампы вместе

### Приёмка
- [x] Запустить `./gradlew :strata-navigation:check` — `BUILD SUCCESSFUL`
- [x] Что даёт этот PR — проверено: `entry.metadata[NavigatorKey]` отдаёт `Navigator` записи
- [x] Крайние случаи обработаны: метаданные `Presentation` не потеряны
- [x] Документация: `strata-navigation/README.md` — абзац о закрытии из своей стратегии

## PR 2: экран показывается в bottom sheet
**Объём:** `strata-navigation-material3` — новый модуль; ≈ 20 файлов, ровно лимит

### Задача 2: модуль и закрытие своей записи
- Изменить: `settings.gradle.kts:67`, `gradle/libs.versions.toml:6,30` — модуль и Material3
- Создать: `strata-navigation-material3/build.gradle.kts` — сборка модуля
- Создать: `strata-navigation-material3/src/commonMain/kotlin/io/github/nakulov/strata/navigation/material3/scene/BottomSheetCloser.kt` — закрывает запись sheet
- Создать: два дампа `strata-navigation-material3/api` — порождаются командой, пока пустые: публичного API ещё нет
- Создать: `strata-navigation-material3/src/commonTest/kotlin/io/github/nakulov/strata/navigation/material3/scene/BottomSheetCloserSpec.kt`

- [x] 1. Тест: запись снимается один раз; накрытая — не снимается; снятая — `Navigator` не трогаем

  ```kotlin
  package io.github.nakulov.strata.navigation.material3.scene

  import io.github.nakulov.kotestkit.then
  import io.github.nakulov.kotestkit.`when`
  import io.github.nakulov.strata.navigation.command.CommandResult
  import io.github.nakulov.strata.navigation.command.NavigationCommand
  import io.github.nakulov.strata.navigation.holder.Navigator
  import io.kotest.core.spec.IsolationMode
  import io.kotest.core.spec.style.BehaviorSpec
  import io.kotest.matchers.shouldBe
  import io.mockk.confirmVerified
  import io.mockk.every
  import io.mockk.mockk
  import io.mockk.verifySequence

  class BottomSheetCloserSpec : BehaviorSpec({
      isolationMode = IsolationMode.InstancePerRoot

      val navigator = mockk<Navigator>()
      val closer = BottomSheetCloser(navigator)

      given(name = "запись sheet на вершине, просьба закрыть пришла дважды") {
          every { navigator.execute(any()) } returns CommandResult.Executed
          `when` {
              closer.close()
              closer.close()
              then {
                  verifySequence { navigator.execute(NavigationCommand.Pop()) }
                  closer.isClosed shouldBe true
              }
          }
      }

      given(name = "над sheet открыт другой экран") {
          every { navigator.execute(any()) } returns CommandResult.NotExecuted
          `when` {
              closer.close()
              then {
                  verifySequence { navigator.execute(NavigationCommand.Pop()) }
                  closer.isClosed shouldBe false
              }
          }
      }

      given(name = "запись sheet уже снята") {
          `when` {
              closer.markClosed()
              closer.close()
              then {
                  confirmVerified(navigator)
                  closer.isClosed shouldBe true
              }
          }
      }
  })
  ```
- [x] 2. Минимальный код: модуль и закрытие

  `settings.gradle.kts`:
  ```diff
   include(":strata-navigation")
  +include(":strata-navigation-material3")
   include(":strata-navigation-test")
  ```

  `gradle/libs.versions.toml`:
  ```diff
   compose-multiplatform = "1.13.0"
  +# Material3 выпускается отдельно от Compose Multiplatform: номера совпадают не всегда.
  +compose-material3 = "1.13.0"
  @@
   compose-animation = { module = "org.jetbrains.compose.animation:animation", version.ref = "compose-multiplatform" }
  +compose-material3 = { module = "org.jetbrains.compose.material3:material3", version.ref = "compose-material3" }
  ```

  `strata-navigation-material3/build.gradle.kts`:
  ```kotlin
  plugins {
      alias(libs.plugins.strata.library)
      alias(libs.plugins.strata.compose)
      // Тесты объявляют маршруты и результат (@Serializable).
      alias(libs.plugins.strata.serialization)
  }

  kotlin {
      sourceSets {
          commonMain.dependencies {
              // Presentation, Route и SceneStrategy — в API модуля.
              api(projects.strataNavigation)
              // Типов Material3 в API модуля нет.
              implementation(libs.compose.material3)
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
      coverageMinBound = 97
  }
  ```

  `BottomSheetCloser.kt`:
  ```kotlin
  package io.github.nakulov.strata.navigation.material3.scene

  import io.github.nakulov.strata.navigation.command.CommandResult
  import io.github.nakulov.strata.navigation.command.NavigationCommand
  import io.github.nakulov.strata.navigation.holder.Navigator

  // Закрывает запись sheet её же Navigator: ModalBottomSheet просит закрыть после анимации, и к этому времени запись
  // может быть уже снята (Pop экрана) или накрыта другим экраном — общий onBack снял бы чужую запись.
  internal class BottomSheetCloser(
      private val navigator: Navigator,
  ) {

      var isClosed: Boolean = false
          private set

      fun close() {
          if (isClosed) return
          isClosed = navigator.execute(NavigationCommand.Pop()) == CommandResult.Executed
      }

      fun markClosed() {
          isClosed = true
      }
  }
  ```
- [x] 3. Запустить `./gradlew :strata-navigation-material3:desktopTest --tests '*BottomSheetCloserSpec*'` — `BUILD SUCCESSFUL`
- [x] 4. Запустить `./gradlew :strata-navigation-material3:updateLegacyAbi` — созданы два пустых дампа; затем `./gradlew :strata-navigation-material3:check` — `BUILD SUCCESSFUL`
- [x] 5. Коммит — тест и код вместе

### Задача 3: запись в `ModalBottomSheet`
Пакет — `io.github.nakulov.strata.navigation.material3`, пути — от `strata-navigation-material3/src`:
- Создать: `commonMain/kotlin/io/github/nakulov/strata/navigation/material3/presentation/BottomSheetPresentation.kt` — настройки закрытия
- Создать: `commonMain/kotlin/io/github/nakulov/strata/navigation/material3/scene/BottomSheetScene.kt` — рисует запись в sheet
- Создать: `commonMain/kotlin/io/github/nakulov/strata/navigation/material3/scene/BottomSheetSceneStrategy.kt` — выбирает запись
- Создать: `commonMain/kotlin/io/github/nakulov/strata/navigation/material3/scene/RememberBottomSheetStrategy.kt` — вход для приложения
- Изменить: два дампа `strata-navigation-material3/api`
- Создать: `desktopTest/kotlin/io/github/nakulov/strata/navigation/material3/scene/` — `RememberBottomSheetStrategySpec.kt`, `RememberBottomSheetStrategySpecData.kt`, `SheetTestRoute.kt`, `SheetTestResult.kt`, `SheetTestScreen.kt`, `SheetTestHost.kt`, `SheetBackInput.kt`, `SheetGestures.kt`

- [x] 1. Тест: три закрытия, три запрета, результат, поздняя просьба закрыть, диалог над уезжающим sheet, sheet поверх sheet, единственная запись

  `RememberBottomSheetStrategySpec.kt`:
  ```kotlin
  package io.github.nakulov.strata.navigation.material3.scene

  import androidx.compose.ui.test.ComposeUiTest
  import androidx.compose.ui.test.ExperimentalTestApi
  import androidx.compose.ui.test.onNodeWithText
  import androidx.compose.ui.test.performClick
  import androidx.compose.ui.test.runComposeUiTest
  import io.github.nakulov.kotestkit.case
  import io.github.nakulov.kotestkit.then
  import io.github.nakulov.kotestkit.`when`
  import io.github.nakulov.kotestkit.withGivens
  import io.github.nakulov.strata.navigation.command.NavigationCommand
  import io.github.nakulov.strata.navigation.log.StrataNavigationLogger
  import io.github.nakulov.strata.navigation.material3.presentation.BottomSheetPresentation
  import io.github.nakulov.strata.navigation.test.testNavigationHolder
  import io.kotest.core.spec.IsolationMode
  import io.kotest.core.spec.style.BehaviorSpec
  import io.mockk.mockk

  @OptIn(ExperimentalTestApi::class)
  class RememberBottomSheetStrategySpec : BehaviorSpec({
      isolationMode = IsolationMode.InstancePerRoot

      val backInput = SheetBackInput()
      val gestures = SheetGestures(backInput)
      // Мок без заглушек: предупреждение держателя об отклонённой команде роняет тест.
      val logger = mockk<StrataNavigationLogger>()
      val holder = testNavigationHolder(
          makeSheetScreens(BottomSheetPresentation()),
          SheetTestRoute.Home,
          logger,
      )

      withGivens(
          nameFn = { case -> "sheet закрыт: ${case.arg1}" },
          case(arg1 = "назад", arg2 = { test: ComposeUiTest -> gestures.back(test) }),
          case(arg1 = "касание мимо", arg2 = { test: ComposeUiTest -> gestures.clickOutside(test) }),
          case(arg1 = "свайп", arg2 = { test: ComposeUiTest -> gestures.swipe(test) }),
      ) { _, dismissConsumer ->
          `when` {
              runComposeUiTest {
                  setContent { SheetTestHost(holder, backInput) }
                  onNodeWithText(HOME_LABEL).performClick()
                  onNodeWithText(UNDER_LABEL).performClick()
                  waitForIdle()
                  dismissConsumer(this)
                  waitForIdle()
                  onNodeWithText(UNDER_NO_RESULT).performClick()
                  waitForIdle()
                  then {
                      onNodeWithText(SHEET_LABEL).assertDoesNotExist()
                      onNodeWithText(UNDER_NO_RESULT).assertExists()
                  }
              }
          }
      }

      withGivens(
          nameFn = { case -> "закрытие запрещено: ${case.arg1}" },
          case(
              arg1 = "назад",
              arg2 = BottomSheetPresentation(isDismissibleOnBack = false),
              arg3 = { test: ComposeUiTest -> gestures.back(test) },
          ),
          case(
              arg1 = "касание мимо",
              arg2 = BottomSheetPresentation(isDismissibleOnClickOutside = false),
              arg3 = { test: ComposeUiTest -> gestures.clickOutside(test) },
          ),
          case(
              arg1 = "свайп",
              arg2 = BottomSheetPresentation(isDismissibleOnSwipe = false),
              arg3 = { test: ComposeUiTest -> gestures.swipe(test) },
          ),
      ) { _, presentation, dismissConsumer ->
          val strictHolder = testNavigationHolder(
              makeSheetScreens(presentation),
              SheetTestRoute.Home,
              logger,
          )
          `when` {
              runComposeUiTest {
                  setContent { SheetTestHost(strictHolder, backInput) }
                  onNodeWithText(HOME_LABEL).performClick()
                  onNodeWithText(UNDER_LABEL).performClick()
                  waitForIdle()
                  dismissConsumer(this)
                  waitForIdle()
                  then {
                      onNodeWithText(SHEET_LABEL).assertExists()
                  }
              }
          }
      }

      given(name = "экран sheet закрылся с результатом") {
          `when` {
              runComposeUiTest {
                  setContent { SheetTestHost(holder, backInput) }
                  onNodeWithText(HOME_LABEL).performClick()
                  onNodeWithText(UNDER_LABEL).performClick()
                  onNodeWithText(SHEET_LABEL).performClick()
                  waitForIdle()
                  onNodeWithText(UNDER_NO_RESULT).performClick()
                  waitForIdle()
                  then {
                      onNodeWithText(SHEET_LABEL).assertDoesNotExist()
                      onNodeWithText(UNDER_RESULT).assertExists()
                  }
              }
          }
      }

      given(name = "запись снята, пока sheet уезжает после касания мимо") {
          `when` {
              runComposeUiTest {
                  setContent { SheetTestHost(holder, backInput) }
                  onNodeWithText(HOME_LABEL).performClick()
                  onNodeWithText(UNDER_LABEL).performClick()
                  waitForIdle()
                  mainClock.autoAdvance = false
                  gestures.clickOutside(this)
                  mainClock.advanceTimeBy(SHEET_HALF_HIDE_MILLIS)
                  holder.execute(NavigationCommand.Pop())
                  mainClock.autoAdvance = true
                  waitForIdle()
                  then {
                      onNodeWithText(SHEET_LABEL).assertDoesNotExist()
                      onNodeWithText(UNDER_LABEL).assertExists()
                  }
              }
          }
      }

      given(name = "над уезжающим sheet открылся диалог") {
          val coveredHolder = testNavigationHolder(
              makeSheetScreens(BottomSheetPresentation()),
              SheetTestRoute.Home,
              mockk<StrataNavigationLogger>(relaxUnitFun = true),
          )
          `when` {
              runComposeUiTest {
                  setContent { SheetTestHost(coveredHolder, backInput) }
                  onNodeWithText(HOME_LABEL).performClick()
                  onNodeWithText(UNDER_LABEL).performClick()
                  waitForIdle()
                  mainClock.autoAdvance = false
                  gestures.clickOutside(this)
                  mainClock.advanceTimeBy(SHEET_HALF_HIDE_MILLIS)
                  coveredHolder.execute(NavigationCommand.Push(route = SheetTestRoute.Dialog))
                  mainClock.autoAdvance = true
                  waitForIdle()
                  onNodeWithText(DIALOG_LABEL).performClick()
                  waitForIdle()
                  onNodeWithText(SHEET_LABEL).performClick()
                  waitForIdle()
                  onNodeWithText(UNDER_NO_RESULT).performClick()
                  waitForIdle()
                  then {
                      onNodeWithText(UNDER_RESULT).assertExists()
                  }
              }
          }
      }

      given(name = "«назад» на sheet поверх другого sheet") {
          `when` {
              runComposeUiTest {
                  setContent { SheetTestHost(holder, backInput) }
                  onNodeWithText(HOME_LABEL).performClick()
                  onNodeWithText(UNDER_LABEL).performClick()
                  waitForIdle()
                  holder.execute(NavigationCommand.Push(route = SheetTestRoute.UpperSheet))
                  waitForIdle()
                  onNodeWithText(UPPER_LABEL).assertExists()
                  gestures.back(this)
                  waitForIdle()
                  then {
                      onNodeWithText(UPPER_LABEL).assertDoesNotExist()
                      onNodeWithText(SHEET_LABEL).assertExists()
                  }
              }
          }
      }

      given(name = "sheet — единственная запись стека") {
          val rootHolder = testNavigationHolder(
              makeSheetScreens(BottomSheetPresentation()),
              SheetTestRoute.Sheet,
              logger,
          )
          `when` {
              runComposeUiTest {
                  setContent { SheetTestHost(rootHolder, backInput) }
                  waitForIdle()
                  then {
                      onNodeWithText(SHEET_LABEL).assertExists()
                  }
              }
          }
      }
  })
  ```

  `RememberBottomSheetStrategySpecData.kt`:
  ```kotlin
  package io.github.nakulov.strata.navigation.material3.scene

  import io.github.nakulov.strata.navigation.command.NavigationCommand
  import io.github.nakulov.strata.navigation.material3.presentation.BottomSheetPresentation
  import io.github.nakulov.strata.navigation.screen.DialogPresentation
  import io.github.nakulov.strata.navigation.screen.Screens
  import io.github.nakulov.strata.navigation.screen.screen

  const val HOME_LABEL = "Главный"
  const val UNDER_LABEL = "Под sheet"
  const val SHEET_LABEL = "Sheet"
  const val DIALOG_LABEL = "Диалог"
  const val UPPER_LABEL = "Верхний sheet"
  const val SHEET_RESULT_SEPARATOR = ": "
  const val UNDER_NO_RESULT = "Под sheet: null"
  const val UNDER_RESULT = "Под sheet: SheetTestResult(id=7)"
  const val SHEET_RESULT_ID = 7L
  const val SHEET_SWIPE_DISTANCE = 600f
  const val SHEET_HALF_HIDE_MILLIS = 64L
  const val SHEET_LOW_HEIGHT = 200

  // Главный открывает экран под sheet, тот — sheet, sheet закрывается с результатом.
  fun makeSheetScreens(presentation: BottomSheetPresentation): Screens {
      return Screens(
          setOf(
              screen<SheetTestRoute.Home> { _ ->
                  SheetTestScreen(
                      label = HOME_LABEL,
                      command = NavigationCommand.Push(route = SheetTestRoute.Under),
                  )
              },
              screen<SheetTestRoute.Under> { _ ->
                  SheetTestScreen(
                      label = UNDER_LABEL,
                      command = NavigationCommand.Push(route = SheetTestRoute.Sheet),
                  )
              },
              screen<SheetTestRoute.Sheet, SheetTestResult>(presentation = presentation) { _ ->
                  SheetTestScreen(
                      label = SHEET_LABEL,
                      command = NavigationCommand.Pop(result = SheetTestResult(id = SHEET_RESULT_ID)),
                  )
              },
              screen<SheetTestRoute.Dialog>(presentation = DialogPresentation()) { _ ->
                  SheetTestScreen(
                      label = DIALOG_LABEL,
                      command = NavigationCommand.Pop(),
                  )
              },
              screen<SheetTestRoute.UpperSheet>(presentation = presentation) { _ ->
                  SheetTestScreen(
                      label = UPPER_LABEL,
                      command = NavigationCommand.Pop(),
                  )
              },
          ),
      )
  }
  ```

  `SheetTestRoute.kt`:
  ```kotlin
  package io.github.nakulov.strata.navigation.material3.scene

  import io.github.nakulov.strata.navigation.ResultRoute
  import io.github.nakulov.strata.navigation.Route
  import kotlinx.serialization.SerialName
  import kotlinx.serialization.Serializable

  @Serializable
  internal sealed interface SheetTestRoute : Route {

      @Serializable
      @SerialName("home")
      data object Home : SheetTestRoute

      @Serializable
      @SerialName("under")
      data object Under : SheetTestRoute

      @Serializable
      @SerialName("sheet")
      data object Sheet : SheetTestRoute, ResultRoute<SheetTestResult>

      @Serializable
      @SerialName("dialog")
      data object Dialog : SheetTestRoute

      @Serializable
      @SerialName("upper_sheet")
      data object UpperSheet : SheetTestRoute
  }
  ```

  `SheetTestResult.kt`:
  ```kotlin
  package io.github.nakulov.strata.navigation.material3.scene

  import io.github.nakulov.strata.navigation.NavigationResult
  import kotlinx.serialization.SerialName
  import kotlinx.serialization.Serializable

  @Serializable
  @SerialName("sheet_test_result")
  internal data class SheetTestResult(
      @SerialName("id")
      val id: Long,
  ) : NavigationResult
  ```

  `SheetTestScreen.kt`:
  ```kotlin
  package io.github.nakulov.strata.navigation.material3.scene

  import androidx.compose.foundation.clickable
  import androidx.compose.foundation.layout.Column
  import androidx.compose.foundation.layout.height
  import androidx.compose.foundation.text.BasicText
  import androidx.compose.runtime.Composable
  import androidx.compose.runtime.getValue
  import androidx.compose.runtime.mutableStateOf
  import androidx.compose.runtime.remember
  import androidx.compose.runtime.setValue
  import androidx.compose.ui.Modifier
  import androidx.compose.ui.unit.dp
  import io.github.nakulov.strata.navigation.NavigationResult
  import io.github.nakulov.strata.navigation.command.NavigationCommand
  import io.github.nakulov.strata.navigation.host.LocalNavigator
  import io.github.nakulov.strata.navigation.host.LocalResultReceiver

  // Экран теста sheet: касание надписи label выполняет команду, касание «label: результат» забирает результат записи.
  @Composable
  internal fun SheetTestScreen(label: String, command: NavigationCommand) {
      val navigator = LocalNavigator.current
      val receiver = LocalResultReceiver.current
      var result by remember { mutableStateOf<NavigationResult?>(value = null) }
      Column(modifier = Modifier.height(SHEET_LOW_HEIGHT.dp)) {
          BasicText(text = label, modifier = Modifier.clickable { navigator.execute(command) })
          BasicText(
              text = label + SHEET_RESULT_SEPARATOR + result,
              modifier = Modifier.clickable { result = receiver.takeResult() },
          )
      }
  }
  ```

  `SheetTestHost.kt`:
  ```kotlin
  package io.github.nakulov.strata.navigation.material3.scene

  import androidx.compose.runtime.Composable
  import androidx.compose.runtime.DisposableEffect
  import androidx.navigationevent.compose.LocalNavigationEventDispatcherOwner
  import io.github.nakulov.strata.navigation.holder.NavigationHolder
  import io.github.nakulov.strata.navigation.host.StrataNavHost

  /** Хост со стратегией sheet; [backInput] подключён к диспетчеру «назад» композиции на время её жизни. */
  @Composable
  internal fun SheetTestHost(holder: NavigationHolder, backInput: SheetBackInput) {
      val owner = checkNotNull(LocalNavigationEventDispatcherOwner.current) { "Нет владельца диспетчера «назад»" }
      val dispatcher = owner.navigationEventDispatcher
      DisposableEffect(dispatcher, backInput) {
          dispatcher.addInput(backInput)
          onDispose { dispatcher.removeInput(backInput) }
      }
      StrataNavHost(holder, sceneStrategies = listOf(rememberBottomSheetStrategy()))
  }
  ```

  `SheetBackInput.kt`:
  ```kotlin
  package io.github.nakulov.strata.navigation.material3.scene

  import androidx.navigationevent.NavigationEventInput

  /** «Назад» платформы для теста: `runComposeUiTest` не передаёт Esc в диспетчер, вход отправляет «назад» напрямую. */
  internal class SheetBackInput : NavigationEventInput() {

      fun back() {
          dispatchOnBackCompleted()
      }
  }
  ```

  `SheetGestures.kt`:
  ```kotlin
  package io.github.nakulov.strata.navigation.material3.scene

  import androidx.compose.ui.geometry.Offset
  import androidx.compose.ui.test.ComposeUiTest
  import androidx.compose.ui.test.ExperimentalTestApi
  import androidx.compose.ui.test.click
  import androidx.compose.ui.test.isRoot
  import androidx.compose.ui.test.onLast
  import androidx.compose.ui.test.onNodeWithText
  import androidx.compose.ui.test.performTouchInput
  import androidx.compose.ui.test.swipeDown

  // Способы, которыми пользователь закрывает sheet. Sheet — последний корень: у него своё окно.
  @OptIn(ExperimentalTestApi::class)
  internal class SheetGestures(
      private val backInput: SheetBackInput,
  ) {

      fun back(test: ComposeUiTest) {
          test.runOnIdle { backInput.back() }
      }

      fun clickOutside(test: ComposeUiTest) {
          test.onAllNodes(isRoot())
              .onLast()
              .performTouchInput { click(position = Offset(x = centerX, y = 1f)) }
      }

      fun swipe(test: ComposeUiTest) {
          test.onNodeWithText(SHEET_LABEL)
              .performTouchInput { swipeDown(startY = top, endY = top + SHEET_SWIPE_DISTANCE) }
      }
  }
  ```
- [x] 2. Минимальный код: настройки экрана, стратегия, сцена

  `BottomSheetPresentation.kt`:
  ```kotlin
  package io.github.nakulov.strata.navigation.material3.presentation

  import androidx.navigation3.runtime.NavMetadataKey
  import androidx.navigation3.runtime.metadata
  import io.github.nakulov.strata.navigation.screen.Presentation

  /**
   * Экран в bottom sheet поверх предыдущего экрана; показывает его стратегия `rememberBottomSheetStrategy()` из
   * `StrataNavHost(sceneStrategies = …)`. [isDismissibleOnBack] — закрывается «назад», [isDismissibleOnClickOutside] —
   * касанием вне sheet, [isDismissibleOnSwipe] — свайпом вниз и касанием полоски; без свайпа полоски нет. Закрытие
   * снимает запись sheet без результата. Запрещены все три способа — sheet закрывает только сам экран своим `Pop`:
   * дай пользователю кнопку, иначе он заперт.
   */
  public data class BottomSheetPresentation(
      public val isDismissibleOnBack: Boolean = true,
      public val isDismissibleOnClickOutside: Boolean = true,
      public val isDismissibleOnSwipe: Boolean = true,
  ) : Presentation {

      // По ключу стратегия узнаёт запись, которую показывать в sheet, и её настройки.
      internal companion object Key : NavMetadataKey<BottomSheetPresentation>

      override val metadata: Map<String, Any>
          get() = metadata { put(Key, this@BottomSheetPresentation) }
  }
  ```

  `BottomSheetScene.kt`:
  ```kotlin
  package io.github.nakulov.strata.navigation.material3.scene

  import androidx.compose.material3.BottomSheetDefaults
  import androidx.compose.material3.ExperimentalMaterial3Api
  import androidx.compose.material3.ModalBottomSheet
  import androidx.compose.material3.ModalBottomSheetProperties
  import androidx.compose.material3.SheetState
  import androidx.compose.material3.SheetValue
  import androidx.compose.material3.rememberBottomSheetState
  import androidx.compose.runtime.Composable
  import androidx.compose.runtime.CompositionLocalProvider
  import androidx.compose.runtime.SideEffect
  import androidx.compose.runtime.rememberCoroutineScope
  import androidx.lifecycle.compose.LocalLifecycleOwner
  import androidx.navigation3.runtime.NavEntry
  import androidx.navigation3.scene.OverlayScene
  import io.github.nakulov.strata.navigation.Route
  import io.github.nakulov.strata.navigation.material3.presentation.BottomSheetPresentation
  import kotlinx.coroutines.CancellationException
  import kotlinx.coroutines.currentCoroutineContext
  import kotlinx.coroutines.ensureActive
  import kotlinx.coroutines.launch

  // Запись в ModalBottomSheet поверх предыдущих. Равенство — по записи: новая сцена той же записи — тот же sheet.
  @OptIn(ExperimentalMaterial3Api::class)
  internal class BottomSheetScene(
      private val entry: NavEntry<Route>,
      override val previousEntries: List<NavEntry<Route>>,
      private val presentation: BottomSheetPresentation,
      private val closer: BottomSheetCloser,
  ) : OverlayScene<Route> {

      override val key: Any = entry.contentKey
      override val entries: List<NavEntry<Route>> = listOf(entry)
      override val overlaidEntries: List<NavEntry<Route>> = previousEntries
      override val content: @Composable () -> Unit = { SheetContent() }

      private var shownSheetState: SheetState? = null

      // Запись снята: sheet уезжает, потом NavDisplay убирает сцену. Пользователь держит sheet — hide отменяется;
      // отмена здесь оставила бы сцену на экране навсегда, поэтому sheet уходит без анимации.
      override suspend fun onRemove() {
          closer.markClosed()
          try {
              shownSheetState?.hide()
          } catch (_: CancellationException) {
              currentCoroutineContext().ensureActive()
          }
      }

      override fun equals(other: Any?): Boolean {
          return other is BottomSheetScene && key == other.key
      }

      override fun hashCode(): Int {
          return key.hashCode()
      }

      @Composable
      private fun SheetContent() {
          val lifecycleOwner = LocalLifecycleOwner.current
          val scope = rememberCoroutineScope()
          val sheetState = rememberBottomSheetState(
              initialValue = SheetValue.Hidden,
              enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded),
          )
          val dragHandleAction: @Composable () -> Unit = { BottomSheetDefaults.DragHandle() }
          SideEffect { shownSheetState = sheetState }
          ModalBottomSheet(
              onDismissRequest = {
                  closer.close()
                  // Над sheet открыт другой экран: спрятанный sheet остался бы невидимым окном — показываем снова.
                  if (!closer.isClosed) {
                      scope.launch { sheetState.show() }
                  }
              },
              sheetState = sheetState,
              sheetGesturesEnabled = presentation.isDismissibleOnSwipe,
              // Касание полоски в ModalBottomSheet закрывает sheet и при выключенных жестах: без свайпа её нет.
              dragHandle = dragHandleAction.takeIf { presentation.isDismissibleOnSwipe },
              properties = ModalBottomSheetProperties(
                  shouldDismissOnBackPress = presentation.isDismissibleOnBack,
                  shouldDismissOnClickOutside = presentation.isDismissibleOnClickOutside,
              ),
          ) {
              // Окно sheet подменяет LocalLifecycleOwner: записи нужен lifecycle её сцены.
              CompositionLocalProvider(LocalLifecycleOwner provides lifecycleOwner) {
                  entry.Content()
              }
          }
      }
  }
  ```

  `BottomSheetSceneStrategy.kt`:
  ```kotlin
  package io.github.nakulov.strata.navigation.material3.scene

  import androidx.navigation3.runtime.NavEntry
  import androidx.navigation3.runtime.get
  import androidx.navigation3.scene.Scene
  import androidx.navigation3.scene.SceneStrategy
  import androidx.navigation3.scene.SceneStrategyScope
  import io.github.nakulov.strata.navigation.Route
  import io.github.nakulov.strata.navigation.host.NavigatorKey
  import io.github.nakulov.strata.navigation.material3.presentation.BottomSheetPresentation

  private const val NO_NAVIGATOR = "Нет Navigator в метаданных записи: sheet показан вне StrataNavHost"

  // Верхнюю запись с BottomSheetPresentation показывает в sheet поверх остальных. Под sheet должен быть экран — этого
  // требует OverlayScene: единственная запись стека показывается на всё окно следующей стратегией.
  internal class BottomSheetSceneStrategy : SceneStrategy<Route> {

      override fun SceneStrategyScope<Route>.calculateScene(entries: List<NavEntry<Route>>): Scene<Route>? {
          val previousEntries = entries.dropLast(n = 1)
          if (previousEntries.isEmpty()) return null
          val entry = entries.last()
          return entry.metadata[BottomSheetPresentation.Key]?.let { presentation ->
              BottomSheetScene(
                  entry = entry,
                  previousEntries = previousEntries,
                  presentation = presentation,
                  closer = BottomSheetCloser(checkNotNull(entry.metadata[NavigatorKey]) { NO_NAVIGATOR }),
              )
          }
      }
  }
  ```

  `RememberBottomSheetStrategy.kt`:
  ```kotlin
  package io.github.nakulov.strata.navigation.material3.scene

  import androidx.compose.runtime.Composable
  import androidx.compose.runtime.remember
  import androidx.navigation3.scene.SceneStrategy
  import io.github.nakulov.strata.navigation.Route

  /**
   * Стратегия показа экранов с `BottomSheetPresentation` в `ModalBottomSheet` — для `StrataNavHost(sceneStrategies = …)`.
   * Оформление — из `MaterialTheme`: вызывай внутри темы приложения.
   */
  @Composable
  public fun rememberBottomSheetStrategy(): SceneStrategy<Route> {
      return remember { BottomSheetSceneStrategy() }
  }
  ```
- [x] 3. Запустить `./gradlew :strata-navigation-material3:desktopTest --tests '*RememberBottomSheetStrategySpec*'` — `BUILD SUCCESSFUL`
- [x] 4. Запустить `./gradlew :strata-navigation-material3:updateLegacyAbi` — в дампах `BottomSheetPresentation` и `rememberBottomSheetStrategy`; затем `./gradlew :strata-navigation-material3:check` — `BUILD SUCCESSFUL`
- [x] 5. Коммит — тест, код и дампы вместе

### Задача 4: README модуля
- Создать: `strata-navigation-material3/README.md` — как подключить

Тест: не применим — документация.
- [x] 1. Создать `README.md`:
  ````markdown
  # strata-navigation-material3

  Экран Strata в bottom sheet Material3. Отдельный артефакт: `strata-navigation` дизайн-систему не тянет.

  ## Подключение

  Экран говорит, что показывается в sheet:

  ```kotlin
  screen<AppRoute.Filter, FilterResult>(presentation = BottomSheetPresentation()) { _ -> FilterScreen() }
  ```

  Приложение передаёт стратегию хосту — внутри своей `MaterialTheme`:

  ```kotlin
  StrataNavHost(holder, sceneStrategies = listOf(rememberBottomSheetStrategy()))
  ```

  Без стратегии экран займёт всё окно. Так же показывается sheet — единственная запись стека: под ним нет экрана.
  MVI экрана о sheet не знает: тот же экран без `BottomSheetPresentation` — обычный.

  ## Закрытие

  | Кто закрывает                         | Что происходит                                                   |
  |---------------------------------------|------------------------------------------------------------------|
  | пользователь: «назад», касание, свайп | sheet уезжает, запись снята без результата                       |
  | экран: `Pop(result = …)`              | результат у экрана под sheet сразу, sheet уезжает с анимацией    |

  Экран под sheet виден и забирает результат по сигналу `hasPendingResult`, как под диалогом.

  Способ закрытия запрещает экран: `isDismissibleOnBack`, `isDismissibleOnClickOutside`, `isDismissibleOnSwipe`. Без
  свайпа нет и полоски: её касание тоже закрывает sheet. Запрещены все три — закрывает только сам экран: дай
  пользователю кнопку, иначе он заперт.

  Закрытие снимает только запись sheet: пока он уезжал, запись сняли — ничего не происходит; открыли другой экран
  поверх — sheet остаётся под ним. Sheet открывает другой sheet — «назад» закрывает верхний, нижний на месте.
  ````
- [x] 2. Коммит

### Приёмка
- [x] Запустить `./gradlew :strata-navigation-material3:check` — `BUILD SUCCESSFUL`
- [x] Что даёт этот PR — проверено: экран с `BottomSheetPresentation` открывается в sheet
- [x] Крайние случаи обработаны: запись снята во время анимации; над sheet открыт диалог; sheet поверх sheet — «назад» закрывает верхний; sheet — единственная запись. Не обрабатываем показ вне `StrataNavHost`: записи с `NavigatorKey` создаёт только `HostEntryFactory`, `checkNotNull` в стратегии — защита с понятным текстом, без теста
- [x] Документация: `strata-navigation-material3/README.md`

## PR 3: sheet настраивается
**Объём:** `strata-navigation-material3` — оформление у приложения, промежуточная высота у экрана; ≈ 15 файлов

### Задача 5: оформление задаёт приложение
Пути — от `strata-navigation-material3/src`, пакет тот же:
- Создать: `commonMain/kotlin/io/github/nakulov/strata/navigation/material3/style/BottomSheetStyle.kt` — оформление всех sheet
- Изменить: `BottomSheetScene.kt`, `BottomSheetSceneStrategy.kt`, `RememberBottomSheetStrategy.kt` — оформление из `State`
- Изменить: `RememberBottomSheetStrategySpec.kt`, `RememberBottomSheetStrategySpecData.kt`, `SheetTestHost.kt`
- Изменить: два дампа `strata-navigation-material3/api`

- [x] 1. Тест: смена оформления видна в открытом sheet; без свайпа полоски нет

  `RememberBottomSheetStrategySpecData.kt` — после `UPPER_LABEL`:
  ```kotlin
  const val SHEET_HANDLE = "Полоска"
  const val SHEET_NEW_HANDLE = "Новая полоска"
  ```

  `SheetTestHost.kt` — целиком:
  ```kotlin
  package io.github.nakulov.strata.navigation.material3.scene

  import androidx.compose.foundation.text.BasicText
  import androidx.compose.runtime.Composable
  import androidx.compose.runtime.DisposableEffect
  import androidx.navigationevent.compose.LocalNavigationEventDispatcherOwner
  import io.github.nakulov.strata.navigation.holder.NavigationHolder
  import io.github.nakulov.strata.navigation.host.StrataNavHost

  /**
   * Хост со стратегией sheet; [backInput] подключён к диспетчеру «назад» композиции на время её жизни, [handleText] —
   * полоска приложения вместо полоски Material3.
   */
  @Composable
  internal fun SheetTestHost(
      holder: NavigationHolder,
      backInput: SheetBackInput,
      handleText: String = SHEET_HANDLE,
  ) {
      val owner = checkNotNull(LocalNavigationEventDispatcherOwner.current) { "Нет владельца диспетчера «назад»" }
      val dispatcher = owner.navigationEventDispatcher
      DisposableEffect(dispatcher, backInput) {
          dispatcher.addInput(backInput)
          onDispose { dispatcher.removeInput(backInput) }
      }
      val strategy = rememberBottomSheetStrategy(dragHandleAction = { BasicText(text = handleText) })
      StrataNavHost(holder, sceneStrategies = listOf(strategy))
  }
  ```

  `RememberBottomSheetStrategySpec.kt` — импорт `androidx.compose.runtime.mutableStateOf` первым; перед `given(name = "«назад» на sheet поверх другого sheet")`:
  ```kotlin
      given(name = "оформление приложения сменилось при открытом sheet") {
          val handleText = mutableStateOf(SHEET_HANDLE)
          `when` {
              runComposeUiTest {
                  setContent {
                      SheetTestHost(
                          holder,
                          backInput,
                          handleText.value,
                      )
                  }
                  onNodeWithText(HOME_LABEL).performClick()
                  onNodeWithText(UNDER_LABEL).performClick()
                  waitForIdle()
                  handleText.value = SHEET_NEW_HANDLE
                  waitForIdle()
                  then {
                      onNodeWithText(SHEET_HANDLE).assertDoesNotExist()
                      onNodeWithText(SHEET_NEW_HANDLE).assertExists()
                  }
              }
          }
      }

      given(name = "свайп запрещён — полоски нет") {
          val strictHolder = testNavigationHolder(
              makeSheetScreens(BottomSheetPresentation(isDismissibleOnSwipe = false)),
              SheetTestRoute.Home,
              logger,
          )
          `when` {
              runComposeUiTest {
                  setContent { SheetTestHost(strictHolder, backInput) }
                  onNodeWithText(HOME_LABEL).performClick()
                  onNodeWithText(UNDER_LABEL).performClick()
                  waitForIdle()
                  then {
                      onNodeWithText(SHEET_LABEL).assertExists()
                      onNodeWithText(SHEET_HANDLE).assertDoesNotExist()
                  }
              }
          }
      }

  ```
- [x] 2. Минимальный код: оформление в `State`, сцена читает его при отрисовке

  `BottomSheetStyle.kt`:
  ```kotlin
  package io.github.nakulov.strata.navigation.material3.style

  import androidx.compose.runtime.Composable
  import androidx.compose.ui.graphics.Color
  import androidx.compose.ui.graphics.Shape
  import androidx.compose.ui.unit.Dp

  // Оформление всех sheet приложения; dragHandleAction = null — без полоски.
  internal data class BottomSheetStyle(
      val shape: Shape,
      val containerColor: Color,
      val maxWidth: Dp,
      val dragHandleAction: @Composable (() -> Unit)? = null,
  )
  ```

  `RememberBottomSheetStrategy.kt` — целиком:
  ```kotlin
  package io.github.nakulov.strata.navigation.material3.scene

  import androidx.compose.material3.BottomSheetDefaults
  import androidx.compose.material3.ExperimentalMaterial3Api
  import androidx.compose.runtime.Composable
  import androidx.compose.runtime.remember
  import androidx.compose.runtime.rememberUpdatedState
  import androidx.compose.ui.graphics.Color
  import androidx.compose.ui.graphics.Shape
  import androidx.compose.ui.unit.Dp
  import androidx.navigation3.scene.SceneStrategy
  import io.github.nakulov.strata.navigation.Route
  import io.github.nakulov.strata.navigation.material3.style.BottomSheetStyle

  /**
   * Стратегия показа экранов с `BottomSheetPresentation` в `ModalBottomSheet` — для `StrataNavHost(sceneStrategies = …)`.
   * Оформление — одно на все sheet приложения, по умолчанию из `MaterialTheme`: [shape] — форма, [containerColor] — фон,
   * [maxWidth] — максимальная ширина, [dragHandleAction] — полоска, `null` — без неё. Смена оформления видна и в
   * открытом sheet. Вызывай внутри `MaterialTheme` приложения.
   */
  @OptIn(ExperimentalMaterial3Api::class)
  @Composable
  public fun rememberBottomSheetStrategy(
      shape: Shape = BottomSheetDefaults.ExpandedShape,
      containerColor: Color = BottomSheetDefaults.ContainerColor,
      maxWidth: Dp = BottomSheetDefaults.SheetMaxWidth,
      dragHandleAction: @Composable (() -> Unit)? = { BottomSheetDefaults.DragHandle() },
  ): SceneStrategy<Route> {
      val styleState = rememberUpdatedState(
          BottomSheetStyle(
              shape = shape,
              containerColor = containerColor,
              maxWidth = maxWidth,
              dragHandleAction = dragHandleAction,
          ),
      )
      return remember(styleState) { BottomSheetSceneStrategy(styleState) }
  }
  ```

  `BottomSheetSceneStrategy.kt`:
  ```diff
  +import androidx.compose.runtime.State
   import androidx.navigation3.runtime.NavEntry
  @@
   import io.github.nakulov.strata.navigation.material3.presentation.BottomSheetPresentation
  +import io.github.nakulov.strata.navigation.material3.style.BottomSheetStyle
  @@
  -internal class BottomSheetSceneStrategy : SceneStrategy<Route> {
  +internal class BottomSheetSceneStrategy(
  +    private val styleState: State<BottomSheetStyle>,
  +) : SceneStrategy<Route> {
  @@
                   presentation = presentation,
  +                styleState = styleState,
                   closer = BottomSheetCloser(checkNotNull(entry.metadata[NavigatorKey]) { NO_NAVIGATOR }),
  ```

  `BottomSheetScene.kt`:
  ```diff
  -import androidx.compose.material3.BottomSheetDefaults
   import androidx.compose.material3.ExperimentalMaterial3Api
  @@
   import androidx.compose.runtime.SideEffect
  +import androidx.compose.runtime.State
   import androidx.compose.runtime.rememberCoroutineScope
  @@
   import io.github.nakulov.strata.navigation.material3.presentation.BottomSheetPresentation
  +import io.github.nakulov.strata.navigation.material3.style.BottomSheetStyle
  @@
  -// Запись в ModalBottomSheet поверх предыдущих. Равенство — по записи: новая сцена той же записи — тот же sheet.
  +// Запись в ModalBottomSheet поверх предыдущих. NavDisplay держит первую сцену записи, пока sheet на экране, поэтому
  +// оформление читается из State при отрисовке, а равенство — по записи: новая сцена той же записи — тот же sheet.
  @@
       private val presentation: BottomSheetPresentation,
  +    private val styleState: State<BottomSheetStyle>,
       private val closer: BottomSheetCloser,
  @@
  -        val dragHandleAction: @Composable () -> Unit = { BottomSheetDefaults.DragHandle() }
           SideEffect { shownSheetState = sheetState }
  +        val style = styleState.value
           ModalBottomSheet(
  @@
               sheetState = sheetState,
  +            sheetMaxWidth = style.maxWidth,
               sheetGesturesEnabled = presentation.isDismissibleOnSwipe,
  +            shape = style.shape,
  +            containerColor = style.containerColor,
               // Касание полоски в ModalBottomSheet закрывает sheet и при выключенных жестах: без свайпа её нет.
  -            dragHandle = dragHandleAction.takeIf { presentation.isDismissibleOnSwipe },
  +            dragHandle = style.dragHandleAction.takeIf { presentation.isDismissibleOnSwipe },
  ```
- [x] 3. Запустить `./gradlew :strata-navigation-material3:desktopTest --tests '*RememberBottomSheetStrategySpec*'` — `BUILD SUCCESSFUL`
- [x] 4. Запустить `./gradlew :strata-navigation-material3:updateLegacyAbi`, затем `./gradlew :strata-navigation-material3:check` — `BUILD SUCCESSFUL`
- [x] 5. Коммит — тест, код и дампы вместе

### Задача 6: промежуточную высоту задаёт экран
- Изменить: `BottomSheetPresentation.kt` — `hasPartialHeight` и запрет сочетания
- Изменить: `BottomSheetScene.kt` — высоты sheet
- Изменить: `RememberBottomSheetStrategySpec.kt`, `RememberBottomSheetStrategySpecData.kt`, `SheetTestScreen.kt`, `SheetGestures.kt`
- Изменить: два дампа `strata-navigation-material3/api`
- Создать: `strata-navigation-material3/src/commonTest/kotlin/io/github/nakulov/strata/navigation/material3/presentation/BottomSheetPresentationSpec.kt`

- [x] 1. Тест: настройки доходят до метаданных; высота без свайпа — ошибка; «назад» сначала сворачивает, потом закрывает

  `BottomSheetPresentationSpec.kt`:
  ```kotlin
  package io.github.nakulov.strata.navigation.material3.presentation

  import androidx.navigation3.runtime.get
  import io.github.nakulov.kotestkit.shouldReturnTest
  import io.github.nakulov.kotestkit.shouldThrowWithMessageTest
  import io.kotest.core.spec.style.BehaviorSpec

  class BottomSheetPresentationSpec : BehaviorSpec({
      shouldReturnTest(expected = BottomSheetPresentation(isDismissibleOnBack = false, hasPartialHeight = true)) {
          BottomSheetPresentation(isDismissibleOnBack = false, hasPartialHeight = true)
              .metadata[BottomSheetPresentation.Key]
      }

      shouldThrowWithMessageTest<IllegalArgumentException>(
          message = "Промежуточная высота без свайпа: развернуть sheet пользователю нечем",
      ) {
          BottomSheetPresentation(isDismissibleOnSwipe = false, hasPartialHeight = true)
      }
  })
  ```

  `RememberBottomSheetStrategySpecData.kt`:
  ```diff
   const val SHEET_LOW_HEIGHT = 200

  +// Выше половины окна теста: у sheet есть промежуточная высота.
  +const val SHEET_TALL_HEIGHT = 700
  +
   // Главный открывает экран под sheet, тот — sheet, sheet закрывается с результатом.
  -fun makeSheetScreens(presentation: BottomSheetPresentation): Screens {
  +fun makeSheetScreens(presentation: BottomSheetPresentation, sheetHeight: Int = SHEET_LOW_HEIGHT): Screens {
  @@
                       command = NavigationCommand.Pop(result = SheetTestResult(id = SHEET_RESULT_ID)),
  +                    height = sheetHeight,
                   )
  ```

  `SheetTestScreen.kt`:
  ```diff
  -internal fun SheetTestScreen(label: String, command: NavigationCommand) {
  +internal fun SheetTestScreen(
  +    label: String,
  +    command: NavigationCommand,
  +    height: Int = SHEET_LOW_HEIGHT,
  +) {
  @@
  -    Column(modifier = Modifier.height(SHEET_LOW_HEIGHT.dp)) {
  +    Column(modifier = Modifier.height(height.dp)) {
  ```

  `SheetGestures.kt` — импорт `androidx.compose.ui.test.swipeUp` последним; метод после `swipe`:
  ```kotlin

      fun expand(test: ComposeUiTest) {
          test.onNodeWithText(SHEET_LABEL)
              .performTouchInput { swipeUp(startY = top, endY = top - SHEET_SWIPE_DISTANCE) }
      }
  ```

  `RememberBottomSheetStrategySpec.kt` — перед `given(name = "оформление приложения сменилось при открытом sheet")`:
  ```kotlin
      given(name = "«назад» на развёрнутом sheet с промежуточной высотой") {
          val tallHolder = testNavigationHolder(
              makeSheetScreens(BottomSheetPresentation(hasPartialHeight = true), SHEET_TALL_HEIGHT),
              SheetTestRoute.Home,
              logger,
          )
          `when` {
              runComposeUiTest {
                  setContent { SheetTestHost(tallHolder, backInput) }
                  onNodeWithText(HOME_LABEL).performClick()
                  onNodeWithText(UNDER_LABEL).performClick()
                  waitForIdle()
                  gestures.expand(this)
                  waitForIdle()
                  gestures.back(this)
                  waitForIdle()
                  onNodeWithText(SHEET_LABEL).assertExists()
                  gestures.back(this)
                  waitForIdle()
                  then {
                      onNodeWithText(SHEET_LABEL).assertDoesNotExist()
                      onNodeWithText(UNDER_LABEL).assertExists()
                  }
              }
          }
      }

  ```
- [x] 2. Минимальный код: настройка и высоты

  `BottomSheetPresentation.kt`:
  ```diff
   import io.github.nakulov.strata.navigation.screen.Presentation

  +private const val PARTIAL_HEIGHT_WITHOUT_SWIPE =
  +    "Промежуточная высота без свайпа: развернуть sheet пользователю нечем"
  +
   /**
  @@
    * дай пользователю кнопку, иначе он заперт.
  + *
  + * [hasPartialHeight] — высокий sheet открывается до половины окна и разворачивается свайпом; «назад» на развёрнутом
  + * сначала сворачивает его до половины, следующее — закрывает. Без свайпа не работает.
    */
  @@
       public val isDismissibleOnSwipe: Boolean = true,
  +    public val hasPartialHeight: Boolean = false,
   ) : Presentation {
  @@
           get() = metadata { put(Key, this@BottomSheetPresentation) }
  +
  +    init {
  +        require(isDismissibleOnSwipe || !hasPartialHeight) { PARTIAL_HEIGHT_WITHOUT_SWIPE }
  +    }
   }
  ```

  `BottomSheetScene.kt`:
  ```diff
  -            enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded),
  +            enabledValues = getEnabledValues(),
  ```
  и последним методом класса:
  ```kotlin

      private fun getEnabledValues(): Set<SheetValue> {
          return if (presentation.hasPartialHeight) {
              setOf(SheetValue.Hidden, SheetValue.PartiallyExpanded, SheetValue.Expanded)
          } else {
              setOf(SheetValue.Hidden, SheetValue.Expanded)
          }
      }
  ```
- [x] 3. Запустить `./gradlew :strata-navigation-material3:desktopTest` — `BUILD SUCCESSFUL`
- [x] 4. Запустить `./gradlew :strata-navigation-material3:updateLegacyAbi`, затем `./gradlew :strata-navigation-material3:check` — `BUILD SUCCESSFUL`
- [x] 5. Коммит — тест, код и дампы вместе

### Задача 7: настройки в README
- Изменить: `strata-navigation-material3/README.md` — оформление и высота
- Изменить: `strata-navigation/README.md` — ссылка на модуль

Тест: не применим — документация.
- [x] 1. `strata-navigation-material3/README.md` — в конец:
  ````markdown

  ## Высота

  По умолчанию sheet открывается целиком, и одно «назад» его закрывает. `hasPartialHeight = true` — высокий sheet
  открывается до половины окна и разворачивается свайпом; «назад» на развёрнутом сначала сворачивает его до половины,
  следующее — закрывает. Вместе с `isDismissibleOnSwipe = false` — ошибка: развернуть sheet нечем.

  ## Оформление

  Одно на все sheet приложения — параметры стратегии, по умолчанию из `MaterialTheme`:

  ```kotlin
  rememberBottomSheetStrategy(
      shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
      containerColor = MaterialTheme.colorScheme.surface,
      maxWidth = 480.dp,
      dragHandleAction = null,
  )
  ```

  Смена темы видна и в открытом sheet. Отступы и содержимое — дело экрана.
  ````
- [x] 2. `strata-navigation/README.md` — в конец абзаца о `NavigatorKey` из задачи 1:
  ```markdown
  Готовая стратегия для bottom sheet — `strata-navigation-material3`.
  ```
- [x] 3. Коммит

### Приёмка
- [x] Запустить `./gradlew :strata-navigation-material3:check` — `BUILD SUCCESSFUL`
- [x] Что даёт этот PR — проверено: параметры стратегии меняют вид sheet, `hasPartialHeight` — высоту
- [x] Крайние случаи обработаны: оформление сменилось при открытом sheet; высота без свайпа — ошибка
- [x] Документация: оба README

## PR 4: пример экрана в sheet
**Объём:** `sample/sheet` — полный MVI; ≈ 20 файлов, ровно лимит

### Задача 8: фича и Router примера
Пути — от `sample/sheet/src`, пакет `io.github.nakulov.strata.sample.sheet`:
- Изменить: `settings.gradle.kts:75`
- Создать: `sample/sheet/build.gradle.kts`
- Создать: `commonMain/kotlin/io/github/nakulov/strata/sample/sheet/feature/` — `SheetAction.kt`, `SheetState.kt`, `SheetActor.kt`, `SheetFeature.kt`
- Создать: `commonMain/kotlin/io/github/nakulov/strata/sample/sheet/navigation/` — `SheetNavigation.kt`, `SheetResult.kt`
- Создать: `commonMain/kotlin/io/github/nakulov/strata/sample/sheet/screen/` — `SheetActions.kt`, `SheetRouter.kt`
- Создать: `desktopTest/kotlin/io/github/nakulov/strata/sample/sheet/feature/SheetFeatureSpec.kt`, `desktopTest/kotlin/io/github/nakulov/strata/sample/sheet/screen/SheetRouterSpec.kt`

- [x] 1. Тест: счёт растёт и уходит в News; Router закрывает sheet с результатом

  `SheetFeatureSpec.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.sheet.feature

  import io.github.nakulov.kotestkit.then
  import io.github.nakulov.kotestkit.`when`
  import io.github.nakulov.strata.core.accept
  import io.github.nakulov.strata.core.test.test
  import io.github.nakulov.strata.sample.sheet.navigation.SheetNavigation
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
  class SheetFeatureSpec : BehaviorSpec({
      isolationMode = IsolationMode.InstancePerRoot

      val newsConsumer = mockk<(List<SheetNavigation>) -> Unit> {
          justRun { this@mockk(any()) }
      }
      val feature = SheetFeature()

      given(name = "плюс один и готово") {
          `when` {
              runTest {
                  feature.test(this) { news ->
                      accept(SheetAction.Increment)
                      accept(SheetAction.Finish)
                      advanceUntilIdle()
                      newsConsumer(news)
                  }
              }
              then {
                  verifySequence { newsConsumer(listOf(SheetNavigation.Finished(count = 1))) }
                  feature.state
                      .value shouldBe SheetState(count = 1)
              }
          }
      }
  })
  ```

  `SheetRouterSpec.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.sheet.screen

  import io.github.nakulov.kotestkit.then
  import io.github.nakulov.kotestkit.`when`
  import io.github.nakulov.strata.navigation.command.NavigationCommand
  import io.github.nakulov.strata.navigation.test.RecordingNavigator
  import io.github.nakulov.strata.sample.sheet.navigation.SheetNavigation
  import io.github.nakulov.strata.sample.sheet.navigation.SheetResult
  import io.github.nakulov.strata.screen.log.StrataScreenLogger
  import io.kotest.core.spec.IsolationMode
  import io.kotest.core.spec.style.BehaviorSpec
  import io.kotest.matchers.shouldBe
  import io.mockk.mockk

  class SheetRouterSpec : BehaviorSpec({
      isolationMode = IsolationMode.InstancePerRoot

      // Мок без заглушек: предупреждение экрана роняет тест.
      val logger = mockk<StrataScreenLogger>()
      val navigator = RecordingNavigator()
      val router = SheetRouter(navigator, logger)

      given(name = "счёт завершён") {
          `when` {
              router.onNavigation(SheetNavigation.Finished(count = 2))
              then {
                  navigator.commands shouldBe listOf(NavigationCommand.Pop(result = SheetResult(count = 2)))
              }
          }
      }
  })
  ```
- [x] 2. Минимальный код: модуль, фича, Router

  `settings.gradle.kts`:
  ```diff
   include(":sample:picker-api")
  +include(":sample:sheet")
   include(":sample:tabs")
  ```

  `sample/sheet/build.gradle.kts`:
  ```kotlin
  plugins {
      alias(libs.plugins.strata.sample.library)
      alias(libs.plugins.strata.serialization)
  }

  kotlin {
      sourceSets {
          commonMain.dependencies {
              // ScreenFactory, Route и NavigationResult — в API модуля: приложение кладёт фабрики в свой Screens.
              api(projects.strataNavigation)
              implementation(projects.strataCore)
              implementation(projects.strataNavigationMaterial3)
              implementation(projects.strataScreen)
              implementation(libs.compose.foundation)
          }
          // UI-тесты Compose — только на десктопе: Android host-тестам нужен Robolectric.
          getByName(/* name = */ "desktopTest").dependencies {
              implementation(projects.strataCoreTest)
              implementation(projects.strataNavigationTest)
              implementation(libs.kotlinx.coroutines.test)
              implementation(libs.compose.ui.test)
              implementation(compose.desktop.currentOs)
          }
      }
  }

  // Порог — замер (KT-TEST-7): поднимается, не снижается.
  standards {
      coverageMinBound = 94
  }
  ```

  `feature/SheetAction.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.sheet.feature

  import io.github.nakulov.strata.core.action.Action
  import io.github.nakulov.strata.core.action.Wish

  internal sealed interface SheetAction : Action {

      data object Increment : SheetAction, Wish

      data object Finish : SheetAction, Wish
  }
  ```

  `feature/SheetState.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.sheet.feature

  // Не сохраняется: пример показывает экран в sheet, сохранение состояния — пример мастера.
  internal data class SheetState(
      val count: Int,
  )
  ```

  `feature/SheetActor.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.sheet.feature

  import io.github.nakulov.strata.core.actor.Actor
  import io.github.nakulov.strata.core.actor.Strategy
  import kotlinx.coroutines.flow.flowOf

  // Пример без загрузки: Effect — само действие.
  internal class SheetActor : Actor<SheetAction, SheetState, SheetAction>() {

      init {
          passThrough<SheetAction.Increment>()
          passThrough<SheetAction.Finish>()
      }

      private inline fun <reified A : SheetAction> passThrough() {
          on<A>(
              strategy = Strategy.Sequential,
              errorFunction = { _ -> null },
          ) { action, _ -> flowOf(action) }
      }
  }
  ```

  `feature/SheetFeature.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.sheet.feature

  import io.github.nakulov.strata.core.Feature
  import io.github.nakulov.strata.core.processor.Reaction
  import io.github.nakulov.strata.sample.sheet.navigation.SheetNavigation

  // Фича экрана в sheet: счёт; завершение — News в Router. О том, что экран показан в sheet, фича не знает.
  internal class SheetFeature :
      Feature<SheetAction, SheetState, SheetAction, SheetNavigation>(
          initialState = SheetState(count = 0),
          actor = SheetActor(),
          reducer = { state, effect ->
              when (effect) {
                  is SheetAction.Increment -> state.copy(count = state.count + 1)
                  is SheetAction.Finish -> state
              }
          },
          postProcessor = { state, effect ->
              when (effect) {
                  is SheetAction.Finish -> listOf(Reaction.Out(news = SheetNavigation.Finished(count = state.count)))
                  is SheetAction.Increment -> emptyList()
              }
          },
      )
  ```

  `navigation/SheetNavigation.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.sheet.navigation

  import io.github.nakulov.strata.screen.news.NavigationNews

  internal sealed interface SheetNavigation : NavigationNews {

      data class Finished(
          val count: Int,
      ) : SheetNavigation
  }
  ```

  `navigation/SheetResult.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.sheet.navigation

  import io.github.nakulov.strata.navigation.NavigationResult
  import kotlinx.serialization.SerialName
  import kotlinx.serialization.Serializable

  /** Результат sheet экрану под ним: до скольких досчитали. */
  @Serializable
  @SerialName("sheet_result")
  data class SheetResult(
      @SerialName("count")
      val count: Int,
  ) : NavigationResult
  ```

  `screen/SheetActions.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.sheet.screen

  internal interface SheetActions {

      fun increment()

      fun finish()
  }
  ```

  `screen/SheetRouter.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.sheet.screen

  import io.github.nakulov.strata.navigation.command.NavigationCommand
  import io.github.nakulov.strata.navigation.holder.Navigator
  import io.github.nakulov.strata.sample.sheet.navigation.SheetNavigation
  import io.github.nakulov.strata.sample.sheet.navigation.SheetResult
  import io.github.nakulov.strata.screen.log.StrataScreenLogger
  import io.github.nakulov.strata.screen.news.Router

  // Router экрана в sheet — такой же, как у экрана на всё окно: снимает свою запись с результатом.
  internal class SheetRouter(
      private val navigator: Navigator,
      logger: StrataScreenLogger,
  ) : Router<SheetNavigation, SheetActions>(
      navigationClass = SheetNavigation::class,
      logger = logger,
  ) {

      override fun onNavigation(news: SheetNavigation) {
          when (news) {
              is SheetNavigation.Finished -> finish(news.count)
          }
      }

      private fun finish(count: Int) {
          navigator.execute(NavigationCommand.Pop(result = SheetResult(count = count)))
      }
  }
  ```
- [x] 3. Запустить `./gradlew :sample:sheet:desktopTest` — `BUILD SUCCESSFUL`
- [x] 4. Запустить `./gradlew :sample:sheet:check` — `BUILD SUCCESSFUL`
- [x] 5. Коммит — тест и код вместе

### Задача 9: экраны примера
Пути — от `sample/sheet/src`:
- Создать: `commonMain/kotlin/io/github/nakulov/strata/sample/sheet/navigation/SheetRoute.kt` — маршруты
- Создать: `commonMain/kotlin/io/github/nakulov/strata/sample/sheet/screen/` — `SheetViewModel.kt`, `SheetView.kt`, `SheetScreen.kt`
- Создать: `commonMain/kotlin/io/github/nakulov/strata/sample/sheet/home/SheetHome.kt` — экран под sheet
- Создать: `commonMain/kotlin/io/github/nakulov/strata/sample/sheet/SheetScreens.kt` — вход для приложения
- Изменить: `sample/sheet/build.gradle.kts` — порог покрытия
- Создать: `desktopTest/kotlin/io/github/nakulov/strata/sample/sheet/SheetScreensSpec.kt`, `SheetScreensSpecData.kt`

- [x] 1. Тест: sheet поверх экрана; завершён — экран под ним показывает результат

  `SheetScreensSpecData.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.sheet

  const val OPEN_SHEET_TEXT = "Открыть sheet"
  const val INCREMENT_TEXT = "Плюс один"
  const val COUNT_ONE_TEXT = "Счёт: 1"
  const val FINISH_TEXT = "Готово"
  const val NO_RESULT_TEXT = "Результат: нет"
  const val RESULT_ONE_TEXT = "Результат: 1"
  ```

  `SheetScreensSpec.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.sheet

  import androidx.compose.ui.test.ExperimentalTestApi
  import androidx.compose.ui.test.onNodeWithText
  import androidx.compose.ui.test.performClick
  import androidx.compose.ui.test.runComposeUiTest
  import io.github.nakulov.kotestkit.then
  import io.github.nakulov.kotestkit.`when`
  import io.github.nakulov.strata.navigation.host.StrataNavHost
  import io.github.nakulov.strata.navigation.log.StrataNavigationLogger
  import io.github.nakulov.strata.navigation.material3.scene.rememberBottomSheetStrategy
  import io.github.nakulov.strata.navigation.screen.Screens
  import io.github.nakulov.strata.navigation.test.testNavigationHolder
  import io.github.nakulov.strata.sample.sheet.navigation.SheetRoute
  import io.kotest.core.spec.IsolationMode
  import io.kotest.core.spec.style.BehaviorSpec
  import io.mockk.mockk
  import kotlinx.coroutines.Dispatchers
  import kotlinx.coroutines.ExperimentalCoroutinesApi
  import kotlinx.coroutines.test.UnconfinedTestDispatcher
  import kotlinx.coroutines.test.resetMain
  import kotlinx.coroutines.test.setMain

  @OptIn(ExperimentalTestApi::class, ExperimentalCoroutinesApi::class)
  class SheetScreensSpec : BehaviorSpec({
      isolationMode = IsolationMode.InstancePerRoot

      // Main нужен StrataView и viewModelScope; на десктопе его нет — подмена до теста, как в WizardScreensSpec.
      Dispatchers.setMain(UnconfinedTestDispatcher())
      afterSpec { Dispatchers.resetMain() }

      // Мок без заглушек: предупреждение держателя роняет тест.
      val logger = mockk<StrataNavigationLogger>()
      val holder = testNavigationHolder(
          Screens(createSheetScreens()),
          SheetRoute.Home,
          logger,
      )

      given(name = "sheet открыт, счёт изменён") {
          `when` {
              runComposeUiTest {
                  setContent { StrataNavHost(holder, sceneStrategies = listOf(rememberBottomSheetStrategy())) }
                  onNodeWithText(OPEN_SHEET_TEXT).performClick()
                  onNodeWithText(INCREMENT_TEXT).performClick()
                  waitForIdle()
                  then {
                      onNodeWithText(COUNT_ONE_TEXT).assertExists()
                      onNodeWithText(NO_RESULT_TEXT).assertExists()
                  }
              }
          }
      }

      given(name = "sheet завершён — экран под ним показывает результат") {
          `when` {
              runComposeUiTest {
                  setContent { StrataNavHost(holder, sceneStrategies = listOf(rememberBottomSheetStrategy())) }
                  onNodeWithText(OPEN_SHEET_TEXT).performClick()
                  onNodeWithText(INCREMENT_TEXT).performClick()
                  onNodeWithText(FINISH_TEXT).performClick()
                  waitForIdle()
                  then {
                      onNodeWithText(COUNT_ONE_TEXT).assertDoesNotExist()
                      onNodeWithText(RESULT_ONE_TEXT).assertExists()
                  }
              }
          }
      }
  })
  ```
- [x] 2. Минимальный код: маршруты, экран в sheet, экран под ним

  `sample/sheet/build.gradle.kts`:
  ```diff
  -    coverageMinBound = 94
  +    coverageMinBound = 98
  ```

  `navigation/SheetRoute.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.sheet.navigation

  import io.github.nakulov.strata.navigation.ResultRoute
  import io.github.nakulov.strata.navigation.Route
  import kotlinx.serialization.SerialName
  import kotlinx.serialization.Serializable

  // Без @Serializable у родителя: Screens сохраняет маршруты полиморфно по классам экранов. Имена — с префиксом
  // модуля: Screens приложения держит маршруты всех примеров.
  sealed interface SheetRoute : Route {

      @Serializable
      @SerialName("sheet_home")
      data object Home : SheetRoute

      @Serializable
      @SerialName("sheet_counter")
      data object Counter : SheetRoute, ResultRoute<SheetResult>
  }
  ```

  `screen/SheetViewModel.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.sheet.screen

  import io.github.nakulov.strata.core.accept
  import io.github.nakulov.strata.sample.sheet.feature.SheetAction
  import io.github.nakulov.strata.sample.sheet.feature.SheetFeature
  import io.github.nakulov.strata.sample.sheet.feature.SheetState
  import io.github.nakulov.strata.screen.viewmodel.StrataViewModel
  import io.github.nakulov.strata.screen.viewmodel.viewStateOf
  import kotlinx.coroutines.flow.StateFlow

  internal class SheetViewModel(
      private val feature: SheetFeature,
  ) : StrataViewModel<SheetState, Nothing, SheetActions, SheetRouter>(
      features = listOf(feature),
      eventClass = Nothing::class,
  ),
      SheetActions {

      override val viewState: StateFlow<SheetState> = viewStateOf(feature) { state -> state }

      override val actions: SheetActions
          get() = this

      override fun increment() {
          feature.accept(SheetAction.Increment)
      }

      override fun finish() {
          feature.accept(SheetAction.Finish)
      }
  }
  ```

  `screen/SheetView.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.sheet.screen

  import androidx.compose.foundation.clickable
  import androidx.compose.foundation.layout.Column
  import androidx.compose.foundation.layout.padding
  import androidx.compose.foundation.text.BasicText
  import androidx.compose.runtime.Composable
  import androidx.compose.ui.Modifier
  import androidx.compose.ui.unit.dp
  import io.github.nakulov.strata.sample.sheet.feature.SheetState
  import io.github.nakulov.strata.screen.view.StrataView

  private const val SCREEN_PADDING = 16
  private const val COUNT_PREFIX = "Счёт: "
  private const val INCREMENT = "Плюс один"
  private const val FINISH = "Готово"

  // Фона нет: его даёт sheet из стратегии приложения.
  internal class SheetView : StrataView<SheetState, Nothing, SheetActions>() {

      @Composable
      override fun Content(state: SheetState, actions: SheetActions) {
          Column(modifier = Modifier.padding(all = SCREEN_PADDING.dp)) {
              BasicText(text = COUNT_PREFIX + state.count)
              BasicText(text = INCREMENT, modifier = Modifier.clickable { actions.increment() })
              BasicText(text = FINISH, modifier = Modifier.clickable { actions.finish() })
          }
      }
  }
  ```

  `screen/SheetScreen.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.sheet.screen

  import io.github.nakulov.strata.navigation.holder.Navigator
  import io.github.nakulov.strata.sample.sheet.feature.SheetFeature
  import io.github.nakulov.strata.sample.sheet.feature.SheetState
  import io.github.nakulov.strata.screen.host.StrataScreen
  import io.github.nakulov.strata.screen.log.StrataScreenLogger
  import io.github.nakulov.strata.screen.view.StrataView

  internal class SheetScreen :
      StrataScreen<SheetState, Nothing, SheetActions, SheetRouter, SheetViewModel>(
          viewModelClass = SheetViewModel::class,
      ) {

      override val view: StrataView<SheetState, Nothing, SheetActions> = SheetView()

      override fun createViewModel(): SheetViewModel {
          return SheetViewModel(SheetFeature())
      }

      override fun createRouter(navigator: Navigator, logger: StrataScreenLogger): SheetRouter {
          return SheetRouter(navigator, logger)
      }
  }
  ```

  `home/SheetHome.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.sheet.home

  import androidx.compose.foundation.background
  import androidx.compose.foundation.clickable
  import androidx.compose.foundation.layout.Column
  import androidx.compose.foundation.layout.fillMaxSize
  import androidx.compose.foundation.layout.padding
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
  import io.github.nakulov.strata.navigation.command.NavigationCommand
  import io.github.nakulov.strata.navigation.host.LocalNavigator
  import io.github.nakulov.strata.navigation.host.LocalResultReceiver
  import io.github.nakulov.strata.sample.sheet.navigation.SheetResult
  import io.github.nakulov.strata.sample.sheet.navigation.SheetRoute
  import kotlinx.coroutines.flow.filter

  private const val SCREEN_PADDING = 16
  private const val OPEN_SHEET = "Открыть sheet"
  private const val RESULT_PREFIX = "Результат: "
  private const val NO_RESULT = "нет"

  // Экран под sheet: виден, пока sheet открыт, и забирает результат по сигналу — sheet в это время ещё уезжает.
  @Composable
  internal fun SheetHome() {
      val navigator = LocalNavigator.current
      val receiver = LocalResultReceiver.current
      var resultText by rememberSaveable { mutableStateOf(NO_RESULT) }
      LaunchedEffect(receiver) {
          receiver.hasPendingResult
              .filter { hasResult -> hasResult }
              .collect {
                  val result = receiver.takeResult()
                  if (result is SheetResult) {
                      resultText = result.count.toString()
                  }
              }
      }
      Column(
          modifier = Modifier.fillMaxSize()
              .background(Color.White)
              .padding(all = SCREEN_PADDING.dp),
      ) {
          BasicText(
              text = OPEN_SHEET,
              modifier = Modifier.clickable { navigator.execute(NavigationCommand.Push(route = SheetRoute.Counter)) },
          )
          BasicText(text = RESULT_PREFIX + resultText)
      }
  }
  ```

  `SheetScreens.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.sheet

  import androidx.compose.runtime.remember
  import io.github.nakulov.strata.navigation.material3.presentation.BottomSheetPresentation
  import io.github.nakulov.strata.navigation.screen.ScreenFactory
  import io.github.nakulov.strata.navigation.screen.screen
  import io.github.nakulov.strata.sample.sheet.home.SheetHome
  import io.github.nakulov.strata.sample.sheet.navigation.SheetResult
  import io.github.nakulov.strata.sample.sheet.navigation.SheetRoute
  import io.github.nakulov.strata.sample.sheet.screen.SheetScreen

  /**
   * Экраны примера «sheet» для `Screens` приложения; пример открывается маршрутом [SheetRoute.Home]. Приложение
   * передаёт в `StrataNavHost` стратегию `rememberBottomSheetStrategy()` — без неё экран sheet займёт всё окно.
   */
  fun createSheetScreens(): Set<ScreenFactory<*>> {
      return setOf(
          screen<SheetRoute.Home> { _ -> SheetHome() },
          screen<SheetRoute.Counter, SheetResult>(presentation = BottomSheetPresentation()) { _ ->
              val sheetScreen = remember { SheetScreen() }
              sheetScreen.Content()
          },
      )
  }
  ```
- [x] 3. Запустить `./gradlew :sample:sheet:desktopTest --tests '*SheetScreensSpec*'` — `BUILD SUCCESSFUL`
- [x] 4. Запустить `./gradlew :sample:sheet:check` — `BUILD SUCCESSFUL`
- [x] 5. Коммит — тест и код вместе

### Приёмка
- [ ] Запустить `./gradlew :sample:sheet:check` — `BUILD SUCCESSFUL`
- [ ] Что даёт этот PR — проверено: пример показывает экран с фичей, ViewModel и Router в sheet
- [ ] Крайние случаи обработаны: результат приходит экрану, который виден под sheet

## PR 5: пример открывается из демо
**Объём:** `sample/app-android`, `sample/app-desktop` — пункт меню и стратегия; ≈ 8 файлов

### Задача 10: пункт «Пример: sheet»
- Изменить: `sample/app-android/build.gradle.kts:8`, `sample/app-desktop/build.gradle.kts:8`
- Изменить: `sample/app-android/src/main/kotlin/io/github/nakulov/strata/sample/app/android/MainActivity.kt:20`
- Изменить: `sample/app-android/src/main/kotlin/io/github/nakulov/strata/sample/app/android/navigation/DemoScreens.kt:15,32,44,57`
- Изменить: `sample/app-desktop/src/main/kotlin/io/github/nakulov/strata/sample/app/desktop/DemoApp.kt:14`
- Изменить: `sample/app-desktop/src/main/kotlin/io/github/nakulov/strata/sample/app/desktop/navigation/DemoScreens.kt:13,30,45,58`
- Изменить: `sample/app-desktop/src/test/kotlin/io/github/nakulov/strata/sample/app/desktop/DemoAppSpec.kt:87`, `DemoAppSpecData.kt:18`

`WindowContent.kt` не меняется: второе окно открывает только страницы примера «окна», sheet из него недоступен.

- [ ] 1. Падающий тест: пункт открывает пример, результат возвращается

  `DemoAppSpecData.kt` — перед `OPEN_WINDOWS_SAMPLE`:
  ```kotlin
  const val OPEN_SHEET_SAMPLE = "Пример: sheet"
  const val OPEN_SHEET = "Открыть sheet"
  const val SHEET_FINISH = "Готово"
  const val SHEET_RESULT = "Результат: 0"
  ```

  `DemoAppSpec.kt` — перед `given(name = "пункт «Пример: окна»")`:
  ```kotlin
      given(name = "пункт «Пример: sheet»") {
          `when` {
              runComposeUiTest {
                  setContent { DemoApp(screens) }
                  onNodeWithText(OPEN_SHEET_SAMPLE).performClick()
                  onNodeWithText(OPEN_SHEET).performClick()
                  onNodeWithText(SHEET_FINISH).performClick()
                  waitForIdle()
                  then {
                      onNodeWithText(SHEET_FINISH).assertDoesNotExist()
                      onNodeWithText(SHEET_RESULT).assertExists()
                  }
              }
          }
      }

  ```
- [ ] 2. Запустить `./gradlew :sample:app-desktop:test --tests '*DemoAppSpec*'` — падает: в меню нет узла с текстом «Пример: sheet»
- [ ] 3. Минимальный код: зависимости, стратегия, пункт меню

  `sample/app-android/build.gradle.kts`:
  ```diff
       implementation(projects.strataNavigation)
  +    implementation(projects.strataNavigationMaterial3)
       implementation(projects.strataScreen)
  +    implementation(projects.sample.sheet)
       implementation(projects.sample.tabs)
  ```

  `sample/app-desktop/build.gradle.kts`:
  ```diff
       implementation(projects.strataNavigation)
  +    implementation(projects.strataNavigationMaterial3)
  +    implementation(projects.sample.sheet)
       implementation(projects.sample.tabs)
  ```

  `MainActivity.kt`:
  ```diff
   import io.github.nakulov.strata.navigation.host.rememberNavigationHolder
  +import io.github.nakulov.strata.navigation.material3.scene.rememberBottomSheetStrategy
  @@
  -            StrataNavHost(holder)
  +            StrataNavHost(holder, sceneStrategies = listOf(rememberBottomSheetStrategy()))
  ```

  `DemoApp.kt`:
  ```diff
   import io.github.nakulov.strata.navigation.host.rememberNavigationHolder
  +import io.github.nakulov.strata.navigation.material3.scene.rememberBottomSheetStrategy
  @@
  -    StrataNavHost(holder)
  +    StrataNavHost(holder, sceneStrategies = listOf(rememberBottomSheetStrategy()))
  ```

  `DemoScreens.kt` в `app-android`:
  ```diff
  +import io.github.nakulov.strata.sample.sheet.createSheetScreens
  +import io.github.nakulov.strata.sample.sheet.navigation.SheetRoute
   import io.github.nakulov.strata.sample.tabs.TabsRoute
  @@
   private const val OPEN_MODULES_SAMPLE = "Пример: между модулями"
  +private const val OPEN_SHEET_SAMPLE = "Пример: sheet"
  @@
  -    return Screens(demoScreens + createTabsScreens() + createWizardScreens() + moduleScreens)
  +    val sampleScreens = createTabsScreens() + createWizardScreens() + createSheetScreens()
  +    return Screens(demoScreens + sampleScreens + moduleScreens)
  @@
                   OPEN_MODULES_SAMPLE to NavigationCommand.Push(route = PaletteRoute),
  +                OPEN_SHEET_SAMPLE to NavigationCommand.Push(route = SheetRoute.Home),
  ```

  `DemoScreens.kt` в `app-desktop`:
  ```diff
  +import io.github.nakulov.strata.sample.sheet.createSheetScreens
  +import io.github.nakulov.strata.sample.sheet.navigation.SheetRoute
   import io.github.nakulov.strata.sample.tabs.TabsRoute
  @@
   private const val OPEN_MODULES_SAMPLE = "Пример: между модулями"
  +private const val OPEN_SHEET_SAMPLE = "Пример: sheet"
  @@
  -    val sampleScreens = createTabsScreens() + createWizardScreens() + createWindowsScreens(opener, logger)
  +    val sampleScreens = createTabsScreens() + createWizardScreens() + createSheetScreens() +
  +        createWindowsScreens(opener, logger)
       return Screens(demoScreens + sampleScreens + moduleScreens)
  @@
                   OPEN_MODULES_SAMPLE to NavigationCommand.Push(route = PaletteRoute),
  +                OPEN_SHEET_SAMPLE to NavigationCommand.Push(route = SheetRoute.Home),
  ```
- [ ] 4. Запустить `./gradlew :sample:app-desktop:test --tests '*DemoAppSpec*'` — `BUILD SUCCESSFUL`
- [ ] 5. Запустить `./gradlew :sample:app-desktop:check :sample:app-android:check` — `BUILD SUCCESSFUL`
- [ ] 6. Коммит — тест и код вместе

### Приёмка
- [ ] Запустить `./gradlew build` — `BUILD SUCCESSFUL`
- [ ] Что даёт этот PR — проверено: «Пример: sheet» открывается в обоих демо
- [ ] Крайние случаи обработаны: остальные пункты меню работают — `DemoAppSpec` зелёная
- [ ] Критерии цели из «Обзора» — по пунктам

## Открыто
Нет.

## После завершения
- Ручная проверка, Android: демо → «Пример: sheet» → «Открыть sheet». Свайп вниз закрывает sheet, «Результат: нет». Открыть снова, жест «назад» — закрывается только sheet, экран под ним на месте. Открыть снова, «Плюс один», «Готово» — «Результат: 1».
- Ручная проверка, десктоп: `./gradlew :sample:app-desktop:run` → «Пример: sheet» → «Открыть sheet» → Esc — закрывается только sheet.
