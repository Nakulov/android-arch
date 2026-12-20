# Шаги мастера работают на StrataScreen

**Цель:** перевести шаги мастера с composable `WizardStep` на `StrataScreen` со своими Screen, ViewModel, View и Actions на общей фиче мастера.
**Архитектура:** порядок шагов знает общая фича `WizardFeature(steps)`: шаг отправляет `Next(from = свой маршрут)`, фича отвечает News `OpenStep` или `Finished`, переход делает Router оболочки. Три шага — один `StepScreen` с тремя маршрутами, фича приходит ему как `FeatureHandle` через `sharedFeatures`.
**Стек:** Kotlin Multiplatform, Compose, `strata-core`, `strata-screen`, `strata-navigation`, kotlinx.serialization, Kotest + KotestKit, MockK

---

## Ограничения
- Не трогать: модули `strata-*` и их README — защита от двойного тапа остаётся за компонентами, библиотека не меняется (груминг, пункт 2/2)
- Не трогать: `sample/wizard/src/commonMain/kotlin/io/github/nakulov/strata/sample/wizard/shell/router/` — `WizardRouter` и `WizardNavigation` подходят как есть (груминг, секция 1/5)
- Не трогать: `sample/wizard/src/commonMain/kotlin/io/github/nakulov/strata/sample/wizard/step/router/WizardStepRoute.kt` — имена в `@SerialName` лежат в сохранённом стеке
- Поле `marks` в сохранённом JSON — прежнее: счёт, сохранённый старой версией, должен читаться
- Вёрстка и надписи шага — прежние; три сценария `WizardScreensSpec` не правятся
- `shell/` не зависит от `step/`: для оболочки шаги — `Route` (SCREEN-9)

## Обзор
- Что реализуется: экран шага `StepScreen`, порядок шагов в общей фиче, отдельная сохраняемая модель `WizardSaved`
- Какую проблему решает, что даёт: composable шага больше не достаёт ViewModel оболочки и не отправляет действия фиче; шаг не знает соседей, порядок шагов задан одним списком
- Как встраивается: меняется только модуль `sample/wizard`, его API (`createWizardScreens()`, `WizardRoute`) прежний
- Критерии цели:
  - `WizardStep.kt` удалён, шаг — `StrataScreen` со своими ViewModel, View и Actions
  - порядок шагов задан только в `createWizardScreens()`; `WizardAction.Open` и `WizardAction.Finish` удалены
  - три прежних сценария `WizardScreensSpec` зелёные без правок, добавлен сценарий «назад» → «далее»
  - есть `StepViewModelSpec`: `isLast` у первого и последнего шага, `mark()`, `goNext()`
  - сохранённый ранее счёт `{"marks": 2}` читается
  - `:sample:wizard:check`, `:sample:app-desktop:check`, `:sample:app-android:compileDebugKotlin` проходят

## Контекст
Пути ниже — от двух корней: `main/` = `sample/wizard/src/commonMain/kotlin/io/github/nakulov/strata/sample/wizard/`, `test/` = `sample/wizard/src/desktopTest/kotlin/io/github/nakulov/strata/sample/wizard/`.

- Задействованные файлы:
  - `main/step/WizardStep.kt` — старый composable шага: сам берёт `handle` у `WizardViewModel`
  - `main/WizardScreens.kt:22` — регистрация контейнера и трёх шагов
  - `main/shell/feature/wizard/` — общая фича, её действия, состояние и `Saver`
- Паттерны:
  - экран без переходов — `sample/payment/src/commonMain/kotlin/io/github/nakulov/strata/sample/payment/confirm/`
  - шаг на общей фиче — `strata-screen/README.md`, раздел «Контейнер с общей фичей»
  - сохраняется часть состояния — `PageSaver` и `PageSaved` в `sample/tabs`
  - формат сохранённой модели — `ConfirmSaverSpec` в `sample/payment`
- Зависимости: тестам `sample/wizard` нужны `libs.kotestkit.serialization` и `libs.kotlinx.serialization.json`, как в `sample/payment/build.gradle.kts`
- Блоки «целиком» и новые файлы переносятся как есть; у фрагментов отступ — по месту вставки (лямбда спеки и тело класса — 4 пробела)
- Код плана проверен в копии репозитория: после каждой из четырёх задач `:sample:wizard:check` зелёный, после последней зелёная вся приёмка

## Структура файлов
Карта пакетов `:sample:wizard`, новые пакеты в `step/`:
- `step/viewmodel` — ViewModel шага
- `step/view` — отрисовка шага
- `step/view/model` — данные для отрисовки шага
- Источник структуры: `docs/project/screen-layout.md`

Сохраняет счёт:
- Создать: `main/shell/feature/wizard/saving/WizardSaved.kt` — сохраняемая модель
- Изменить: `main/shell/feature/wizard/saving/WizardSaver.kt` — сохраняет только счёт
- Изменить: `main/shell/feature/wizard/model/WizardState.kt` — без сериализации, с `steps`
- Изменить: `test/shell/feature/wizard/saving/WizardSaverSpec.kt` — счёт и формат JSON
- Создать: `sample/wizard/src/desktopTest/resources/wizard/wizard_saved.json` — образец сохранённого счёта
- Изменить: `sample/wizard/build.gradle.kts:22` — зависимости теста формата

Знает порядок шагов:
- Изменить: `main/shell/feature/wizard/model/WizardAction.kt` — `Next(from: Route)` вместо `Open` и `Finish`
- Изменить: `main/shell/feature/wizard/WizardActor.kt:12` — обработчик `Next`
- Изменить: `main/shell/feature/wizard/WizardFeature.kt` — следующий шаг по списку; вход: `WizardFeature(steps: List<Route>)`
- Изменить: `main/shell/WizardShellScreen.kt:16` — передаёт шаги фиче; вход: `WizardShellScreen(steps: List<Route>)`
- Изменить: `test/shell/feature/wizard/WizardFeatureSpec.kt` — `Next` от первого, последнего и чужого шага
- Изменить: `test/shell/viewmodel/WizardViewModelSpec.kt` — фича со списком шагов

Показывает шаг:
- Создать: `main/step/StepScreen.kt` — экран шага; вход: `StepScreen(route: Route, title: String, wizard: FeatureHandle<WizardAction, WizardState>)`
- Создать: `main/step/viewmodel/StepViewModel.kt` — связь View шага с общей фичей; вход: тот же
- Создать: `main/step/view/StepView.kt` — вёрстка шага
- Создать: `main/step/view/StepActions.kt` — действия шага; вход: `mark()`, `goNext()`
- Создать: `main/step/view/model/StepViewState.kt` — состояние View шага
- Удалить: `main/step/WizardStep.kt`
- Создать: `test/step/viewmodel/StepViewModelSpec.kt` — состояние и действия шага

Регистрирует экраны:
- Изменить: `main/WizardScreens.kt` — один список шагов, шаги на `StepScreen`
- Изменить: `test/WizardScreensSpec.kt:73` — новый сценарий «назад» → «далее»

## Прогресс
- `[x]` — сразу после завершения; ➕ — новая задача (только с согласия пользователя); ⚠️ — проблема или блокер.
- Отклонение от объёма — обнови план. Всё — не молча: сообщай пользователю.
- План синхронен с фактической работой.

## Обзор решения
- Подходы: из груминга — «по пунктам»
- Решения:
  - Порядок шагов знает общая фича — порядок задан одним списком, шаг не знает соседей. Меняет решение эпика 4/7
  - «Далее» и «готово» — одно действие `Next(from)`: последний шаг или нет, решает фича, надпись выбирает View по `isLast`
  - `steps` не сохраняется — список приходит из `createWizardScreens()` при каждом создании
  - `Next` от шага не из списка — `IllegalStateException` «Шага нет в мастере: <маршрут>»: ошибка сборки мастера, приложение падает
  - `Open` и `Finish` удаляются последней задачей — до неё старый `WizardStep` собирается, каждый коммит зелёный
- Как вписывается в систему: шаг — обычный экран Strata на общей фиче (SCREEN-9)
- Обратная совместимость: нужна для сохранённых данных — имена маршрутов и поле `marks` прежние
- Отклонено: `next` знает ViewModel шага — порядок разбросан по трём регистрациям
- Отклонено: `IfExists.PopTo` в Router и условие `from` у `OnChild` против двойного тапа — библиотека решала бы задачу кнопки

## Технические детали
- Состояние фичи: `WizardState(steps: List<Route>, marks: Int)`; сохраняется `WizardSaved(marks: Int)` → `{"marks": 2}`
- «Далее»: `StepActions.goNext()` → `WizardAction.Next(from = route)` → `OpenStep(step)` → `OnChild(Push(step))`; от последнего шага → `Finished(marks)` → `Pop(WizardResult)`
- Отметка: `StepActions.mark()` → `WizardAction.Mark` → `marks + 1` → оболочка и все живые шаги
- `isLast` — маршрут шага равен последнему в `steps`
- Исключение из `postProcessor` в тесте фичи: `feature.test(this)` отдаёт его в `runTest`, тот бросает его дальше — ловит `shouldThrowWithMessageTest` вокруг `runTest`

## Состав работ
**Шаги реализации** (в этой кодовой базе):
- PR 1: шаги мастера — экраны Strata
  - [ ] Задача 1: Сохраняется только счёт мастера
  - [ ] Задача 2: Порядок шагов знает общая фича
  - [ ] Задача 3: Шаг — экран на StrataScreen
  - [ ] Задача 4: Старые действия фичи удалены
  - [ ] Приёмка

**После завершения** (внешнее, без чекбоксов):
- ручная проверка мастера на Android и десктопе

## PR 1: шаги мастера — экраны Strata
**Объём:** `sample/wizard` — экран шага, общая фича, их тесты; 20 файлов (удалённый `WizardStep.kt` не считается)

### Задача 1: Сохраняется только счёт мастера
Рефакторинг: состояние фичи и сохраняемая модель разделены, формат JSON прежний.
- Создать: `main/shell/feature/wizard/saving/WizardSaved.kt` — сохраняемая модель
- Изменить: `main/shell/feature/wizard/saving/WizardSaver.kt` — сохраняет только счёт
- Изменить: `main/shell/feature/wizard/model/WizardState.kt` — без сериализации
- Изменить: `sample/wizard/build.gradle.kts:22` — зависимости теста формата
- Изменить: `test/shell/feature/wizard/saving/WizardSaverSpec.kt` — счёт и формат JSON
- Создать: `sample/wizard/src/desktopTest/resources/wizard/wizard_saved.json` — образец

- [ ] 1. Тест: сохраняется только счёт, прежний JSON читается

  `sample/wizard/build.gradle.kts`, зависимости `desktopTest` — добавить две строки вокруг `kotlinx.coroutines.test`:
  ```kotlin
            implementation(libs.kotestkit.serialization)
            implementation(libs.kotlinx.coroutines.test)
            implementation(libs.kotlinx.serialization.json)
  ```
  `sample/wizard/src/desktopTest/resources/wizard/wizard_saved.json`:
  ```json
  {
    "marks": 2
  }
  ```
  `WizardSaverSpec.kt` — целиком:
  ```kotlin
  package io.github.nakulov.strata.sample.wizard.shell.feature.wizard.saving

  import io.github.nakulov.kotestkit.TestOptions
  import io.github.nakulov.kotestkit.serialization.withJson
  import io.github.nakulov.kotestkit.shouldReturnTest
  import io.github.nakulov.strata.sample.wizard.shell.feature.wizard.model.WizardState
  import io.kotest.core.spec.style.BehaviorSpec

  class WizardSaverSpec : BehaviorSpec({
      val saver = WizardSaver()

      shouldReturnTest(expected = WizardSaved(marks = 2), options = TestOptions(name = "save отдаёт только счёт")) {
          saver.save(WizardState(marks = 2))
      }

      shouldReturnTest(
          expected = WizardState(marks = 2),
          options = TestOptions(name = "restore берёт сохранённый счёт"),
      ) {
          saver.restore(initial = WizardState(marks = 0), saved = WizardSaved(marks = 2))
      }

      // Сохранённый счёт переживает смену версии: до WizardSaved в этом же формате сохранялось само состояние.
      withJson {
          shouldDecodeTest(resource = "wizard/wizard_saved.json", expected = WizardSaved(marks = 2))
          shouldEncodeTest(value = WizardSaved(marks = 2), resource = "wizard/wizard_saved.json")
      }
  })
  ```
- [ ] 2. Минимальный код: `WizardSaved` и перевод в него

  `WizardSaved.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.wizard.shell.feature.wizard.saving

  import kotlinx.serialization.SerialName
  import kotlinx.serialization.Serializable

  @Serializable
  internal data class WizardSaved(
      @SerialName("marks")
      val marks: Int,
  )
  ```
  `WizardSaver.kt` — целиком:
  ```kotlin
  package io.github.nakulov.strata.sample.wizard.shell.feature.wizard.saving

  import io.github.nakulov.strata.core.saving.Saver
  import io.github.nakulov.strata.sample.wizard.shell.feature.wizard.model.WizardState
  import kotlinx.serialization.serializer

  // Сохраняется только счёт: остальное состояние фича получает заново при создании.
  internal class WizardSaver : Saver<WizardState, WizardSaved>(serializer<WizardSaved>()) {

      override fun save(state: WizardState): WizardSaved {
          return WizardSaved(marks = state.marks)
      }

      override fun restore(initial: WizardState, saved: WizardSaved): WizardState {
          return initial.copy(marks = saved.marks)
      }
  }
  ```
  `WizardState.kt` — целиком:
  ```kotlin
  package io.github.nakulov.strata.sample.wizard.shell.feature.wizard.model

  internal data class WizardState(
      val marks: Int,
  )
  ```
- [ ] 3. Запустить `./gradlew :sample:wizard:desktopTest --tests '*WizardSaverSpec*'` — `BUILD SUCCESSFUL`
- [ ] 4. Запустить `./gradlew :sample:wizard:check` — `BUILD SUCCESSFUL`
- [ ] 5. Коммит — тест и код вместе

### Задача 2: Порядок шагов знает общая фича
Новое действие `Next`; `Open` и `Finish` остаются до задачи 4, иначе не соберётся старый `WizardStep`.
- Изменить: `main/shell/feature/wizard/model/WizardState.kt` — поле `steps`
- Изменить: `main/shell/feature/wizard/model/WizardAction.kt:17` — действие `Next`
- Изменить: `main/shell/feature/wizard/WizardActor.kt:14` — обработчик `Next`
- Изменить: `main/shell/feature/wizard/WizardFeature.kt` — следующий шаг по списку
- Изменить: `main/shell/WizardShellScreen.kt:16` — параметр `steps`
- Изменить: `main/WizardScreens.kt` — список шагов
- Изменить: `test/shell/feature/wizard/WizardFeatureSpec.kt` — случаи `Next`
- Изменить: `test/shell/feature/wizard/saving/WizardSaverSpec.kt` — состояние со списком
- Изменить: `test/shell/viewmodel/WizardViewModelSpec.kt` — фича со списком

- [ ] 1. Тест: `Next` от первого шага, от последнего и от шага не из списка

  `WizardFeatureSpec.kt`:
  - добавить импорт `io.github.nakulov.kotestkit.shouldThrowWithMessageTest` (первым);
  - `val feature = WizardFeature()` заменить на:
    ```kotlin
    val steps = listOf(WizardStepRoute.First, WizardStepRoute.Second)
    val feature = WizardFeature(steps)
    ```
  - `WizardState(marks = 1)` → `WizardState(steps = steps, marks = 1)`, `WizardState(marks = 0)` → `WizardState(steps = steps, marks = 0)`;
  - случай «шаг отметил и завершил мастер» заменить на три случая:
    ```kotlin
    given(name = "«далее» от первого шага") {
        `when` {
            runTest {
                feature.test(this) { news ->
                    accept(WizardAction.Next(from = WizardStepRoute.First))
                    advanceUntilIdle()
                    newsConsumer(news)
                }
            }
            then {
                verifySequence { newsConsumer(listOf(WizardNavigation.OpenStep(step = WizardStepRoute.Second))) }
                feature.state
                    .value shouldBe WizardState(steps = steps, marks = 0)
            }
        }
    }

    given(name = "отметка и «далее» от последнего шага") {
        `when` {
            runTest {
                feature.test(this) { news ->
                    accept(WizardAction.Mark)
                    accept(WizardAction.Next(from = WizardStepRoute.Second))
                    advanceUntilIdle()
                    newsConsumer(news)
                }
            }
            then {
                verifySequence { newsConsumer(listOf(WizardNavigation.Finished(marks = 1))) }
            }
        }
    }

    shouldThrowWithMessageTest<IllegalStateException>(message = "Шага нет в мастере: Third") {
        runTest {
            feature.test(this) {
                accept(WizardAction.Next(from = WizardStepRoute.Third))
                advanceUntilIdle()
            }
        }
    }
    ```

  `WizardSaverSpec.kt`:
  - добавить импорт `io.github.nakulov.strata.sample.wizard.step.router.WizardStepRoute` (после `WizardState`);
  - после `val saver = WizardSaver()` добавить `val steps = listOf(WizardStepRoute.First, WizardStepRoute.Second)`;
  - два случая `shouldReturnTest` заменить на:
    ```kotlin
    shouldReturnTest(expected = WizardSaved(marks = 2), options = TestOptions(name = "save отдаёт только счёт")) {
        saver.save(WizardState(steps = steps, marks = 2))
    }

    shouldReturnTest(
        expected = WizardState(steps = steps, marks = 2),
        options = TestOptions(name = "restore берёт счёт, шаги — из начального состояния"),
    ) {
        saver.restore(initial = WizardState(steps = steps, marks = 0), saved = WizardSaved(marks = 2))
    }
    ```

  `WizardViewModelSpec.kt`:
  - добавить импорт `io.github.nakulov.strata.sample.wizard.step.router.WizardStepRoute` (после `WizardViewState`);
  - после `val router = …` добавить `val steps = listOf(WizardStepRoute.First, WizardStepRoute.Second)`;
  - `WizardViewModel(WizardFeature())` → `WizardViewModel(WizardFeature(steps))`, два места.
- [ ] 2. Минимальный код: фича находит следующий шаг по списку

  `WizardState.kt` — целиком:
  ```kotlin
  package io.github.nakulov.strata.sample.wizard.shell.feature.wizard.model

  import io.github.nakulov.strata.navigation.Route

  // steps — шаги по порядку; один маршрут не встречается дважды: по нему фича находит следующий шаг.
  internal data class WizardState(
      val steps: List<Route>,
      val marks: Int,
  )
  ```
  `WizardAction.kt` — после `Finish`:
  ```kotlin
    // Шаг называет себя, а следующий за ним выбирает фича.
    data class Next(
        val from: Route,
    ) : WizardAction,
        Wish
  ```
  `WizardActor.kt` — в `init` после `Finish`:
  ```kotlin
        handle<WizardAction.Next>(PassThroughHandler())
  ```
  `WizardFeature.kt` — целиком:
  ```kotlin
  package io.github.nakulov.strata.sample.wizard.shell.feature.wizard

  import io.github.nakulov.strata.core.Feature
  import io.github.nakulov.strata.core.processor.Reaction
  import io.github.nakulov.strata.navigation.Route
  import io.github.nakulov.strata.sample.wizard.shell.feature.wizard.model.WizardAction
  import io.github.nakulov.strata.sample.wizard.shell.feature.wizard.model.WizardState
  import io.github.nakulov.strata.sample.wizard.shell.feature.wizard.saving.WizardSaver
  import io.github.nakulov.strata.sample.wizard.shell.router.WizardNavigation

  // Общая фича шагов мастера: живёт во ViewModel оболочки, шаги видят её как FeatureHandle. Порядок шагов знает она;
  // переход и завершение — News в Router оболочки.
  internal class WizardFeature(
      steps: List<Route>,
  ) : Feature<WizardAction, WizardState, WizardAction, WizardNavigation>(
      initialState = WizardState(steps = steps, marks = 0),
      actor = WizardActor(),
      reducer = { state, effect ->
          when (effect) {
              is WizardAction.Mark -> state.copy(marks = state.marks + 1)
              is WizardAction.Open -> state
              is WizardAction.Finish -> state
              is WizardAction.Next -> state
          }
      },
      postProcessor = { state, effect ->
          when (effect) {
              is WizardAction.Open -> listOf(Reaction.Out(news = WizardNavigation.OpenStep(step = effect.step)))
              is WizardAction.Finish -> listOf(Reaction.Out(news = WizardNavigation.Finished(marks = state.marks)))
              is WizardAction.Next -> listOf(Reaction.Out(news = createNextNavigation(state, effect.from)))
              is WizardAction.Mark -> emptyList()
          }
      },
      saver = WizardSaver(),
  )

  private fun createNextNavigation(state: WizardState, from: Route): WizardNavigation {
      val index = state.steps
          .indexOf(from)
      check(index >= 0) { "Шага нет в мастере: $from" }
      val next = state.steps
          .getOrNull(index + 1)
      return if (next == null) {
          WizardNavigation.Finished(marks = state.marks)
      } else {
          WizardNavigation.OpenStep(step = next)
      }
  }
  ```
  `WizardShellScreen.kt` — добавить импорт `io.github.nakulov.strata.navigation.Route` (первым), класс целиком:
  ```kotlin
  // Экран-контейнер мастера: создаёт WizardViewModel в хранилище записи-контейнера раньше шага, Router ведёт шаги.
  internal class WizardShellScreen(
      private val steps: List<Route>,
  ) : StrataContainerScreen<WizardViewState, NoEvents, NoActions, WizardRouter, WizardViewModel>(
      viewModelClass = WizardViewModel::class,
  ) {

      override val view: StrataContainerView<WizardViewState, NoEvents, NoActions> = WizardShellView()

      override fun createViewModel(): WizardViewModel {
          return WizardViewModel(WizardFeature(steps))
      }

      override fun createRouter(navigator: Navigator, logger: StrataScreenLogger): WizardRouter {
          return WizardRouter(navigator, logger)
      }
  }
  ```
  `WizardScreens.kt`:
  - добавить импорт `io.github.nakulov.strata.navigation.Route` (после `androidx.compose.runtime.remember`);
  - в `createWizardScreens()` перед `return setOf(` добавить список, а `createContainer()` заменить на `createContainer(steps)`:
    ```kotlin
    val steps = listOf(
        WizardStepRoute.First,
        WizardStepRoute.Second,
        WizardStepRoute.Third,
    )
    ```
  - `createContainer` — целиком:
    ```kotlin
    // Порядок шагов задаёт steps: первый — стартовый, после последнего мастер завершается.
    private fun createContainer(steps: List<Route>): ScreenFactory<WizardRoute> {
        return container<WizardRoute, WizardResult>(
            tabsFunction = { _ -> listOf(steps.first()) },
        ) { _, scope ->
            val shellScreen = remember { WizardShellScreen(steps) }
            shellScreen.Content(scope)
        }
    }
    ```
- [ ] 3. Запустить `./gradlew :sample:wizard:desktopTest --tests '*WizardFeatureSpec*'` — `BUILD SUCCESSFUL`
- [ ] 4. Запустить `./gradlew :sample:wizard:check` — `BUILD SUCCESSFUL`
- [ ] 5. Коммит — тест и код вместе

### Задача 3: Шаг — экран на StrataScreen
- Создать: `main/step/StepScreen.kt` — экран шага
- Создать: `main/step/viewmodel/StepViewModel.kt` — связь View с общей фичей
- Создать: `main/step/view/StepView.kt` — вёрстка шага
- Создать: `main/step/view/StepActions.kt` — действия шага
- Создать: `main/step/view/model/StepViewState.kt` — состояние View шага
- Изменить: `main/WizardScreens.kt` — шаги на `StepScreen`
- Удалить: `main/step/WizardStep.kt`
- Создать: `test/step/viewmodel/StepViewModelSpec.kt` — состояние и действия шага
- Изменить: `test/WizardScreensSpec.kt:73` — сценарий «назад» → «далее»

- [ ] 1. Тест: состояние и действия шага, возврат на шаг

  `StepViewModelSpec.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.wizard.step.viewmodel

  import io.github.nakulov.kotestkit.case
  import io.github.nakulov.kotestkit.then
  import io.github.nakulov.kotestkit.`when`
  import io.github.nakulov.kotestkit.withGivens
  import io.github.nakulov.strata.core.test.FakeFeatureHandle
  import io.github.nakulov.strata.sample.wizard.shell.feature.wizard.model.WizardAction
  import io.github.nakulov.strata.sample.wizard.shell.feature.wizard.model.WizardState
  import io.github.nakulov.strata.sample.wizard.step.router.WizardStepRoute
  import io.github.nakulov.strata.sample.wizard.step.view.model.StepViewState
  import io.github.nakulov.strata.screen.log.StrataScreenLogger
  import io.github.nakulov.strata.screen.news.NoNavigationRouter
  import io.github.nakulov.strata.screen.test.runScreenTest
  import io.kotest.core.spec.IsolationMode
  import io.kotest.core.spec.style.BehaviorSpec
  import io.kotest.matchers.shouldBe
  import io.mockk.mockk

  class StepViewModelSpec : BehaviorSpec({
      isolationMode = IsolationMode.InstancePerRoot

      // Мок без заглушек: предупреждение экрана роняет тест.
      val logger = mockk<StrataScreenLogger>()
      val router = NoNavigationRouter(logger)
      val title = "Шаг"
      val steps = listOf(WizardStepRoute.First, WizardStepRoute.Second)
      val wizard = FakeFeatureHandle<WizardAction, WizardState>(initial = WizardState(steps = steps, marks = 2))

      withGivens(
          nameFn = { case -> "открыт шаг ${case.arg1}, последний: ${case.arg2}" },
          case(arg1 = WizardStepRoute.First, arg2 = false),
          case(arg1 = WizardStepRoute.Second, arg2 = true),
      ) { route, isLast ->
          `when` {
              val snapshot = runScreenTest(
                  router = router,
                  logger = logger,
                  viewModelSupplier = {
                      StepViewModel(
                          route,
                          title,
                          wizard,
                      )
                  },
              ) {
                  create()
              }
              then {
                  snapshot.viewState shouldBe StepViewState(
                      title = title,
                      marks = 2,
                      isLast = isLast,
                  )
              }
          }
      }

      given(name = "отметка") {
          `when` {
              runScreenTest(
                  router = router,
                  logger = logger,
                  viewModelSupplier = {
                      StepViewModel(
                          WizardStepRoute.First,
                          title,
                          wizard,
                      )
                  },
              ) {
                  create()
                  viewModel.actions
                      .mark()
              }
              then {
                  wizard.wishes shouldBe listOf(WizardAction.Mark)
              }
          }
      }

      given(name = "«далее»") {
          `when` {
              runScreenTest(
                  router = router,
                  logger = logger,
                  viewModelSupplier = {
                      StepViewModel(
                          WizardStepRoute.First,
                          title,
                          wizard,
                      )
                  },
              ) {
                  create()
                  viewModel.actions
                      .goNext()
              }
              then {
                  wizard.wishes shouldBe listOf(WizardAction.Next(from = WizardStepRoute.First))
              }
          }
      }
  })
  ```
  `WizardScreensSpec.kt` — перед случаем «мастер завершён, экран под ним забирает результат»:
  ```kotlin
    given(name = "«назад» со второго шага и снова «далее»") {
        `when` {
            runComposeUiTest {
                setContent { StrataNavHost(holder) }
                onNodeWithText(OPEN_WIZARD_TEXT).performClick()
                onNodeWithText(FIRST_NEXT_TEXT).performClick()
                onNodeWithText(SECOND_MARK_TEXT).performClick()
                runOnIdle { holder.back() }
                onNodeWithText(SECOND_MARKS_ONE_TEXT).assertDoesNotExist()
                onNodeWithText(FIRST_NEXT_TEXT).performClick()
                waitForIdle()
                then {
                    onNodeWithText(SECOND_MARKS_ONE_TEXT).assertExists()
                    onNodeWithText(HEADER_MARKS_ONE_TEXT).assertExists()
                }
            }
        }
    }
  ```
- [ ] 2. Минимальный код: экран шага и его регистрация

  `StepViewState.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.wizard.step.view.model

  import io.github.nakulov.strata.screen.view.ViewState

  internal data class StepViewState(
      val title: String,
      val marks: Int,
      val isLast: Boolean,
  ) : ViewState
  ```
  `StepActions.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.wizard.step.view

  import io.github.nakulov.strata.screen.view.ViewActions

  internal interface StepActions : ViewActions {

      fun mark()

      fun goNext()
  }
  ```
  `StepView.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.wizard.step.view

  import androidx.compose.foundation.background
  import androidx.compose.foundation.clickable
  import androidx.compose.foundation.layout.Column
  import androidx.compose.foundation.layout.padding
  import androidx.compose.foundation.text.BasicText
  import androidx.compose.runtime.Composable
  import androidx.compose.ui.Modifier
  import androidx.compose.ui.graphics.Color
  import androidx.compose.ui.unit.dp
  import io.github.nakulov.strata.sample.wizard.step.view.model.StepViewState
  import io.github.nakulov.strata.screen.news.NoEvents
  import io.github.nakulov.strata.screen.view.StrataView

  private const val STEP_PADDING = 16
  private const val MARKS_SEPARATOR = " · отметок: "
  private const val MARK_SUFFIX = " · отметить"
  private const val NEXT_SUFFIX = " · далее"
  private const val FINISH_SUFFIX = " · готово"

  // Тексты — с заголовком шага: шаг под диалогом остаётся на экране.
  internal class StepView : StrataView<StepViewState, NoEvents, StepActions>() {

      @Composable
      override fun Content(state: StepViewState, actions: StepActions) {
          val nextSuffix = if (state.isLast) FINISH_SUFFIX else NEXT_SUFFIX
          Column(
              modifier = Modifier.background(Color.White)
                  .padding(all = STEP_PADDING.dp),
          ) {
              BasicText(text = state.title)
              BasicText(text = state.title + MARKS_SEPARATOR + state.marks)
              BasicText(text = state.title + MARK_SUFFIX, modifier = Modifier.clickable { actions.mark() })
              BasicText(text = state.title + nextSuffix, modifier = Modifier.clickable { actions.goNext() })
          }
      }
  }
  ```
  `StepViewModel.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.wizard.step.viewmodel

  import io.github.nakulov.strata.core.FeatureHandle
  import io.github.nakulov.strata.core.accept
  import io.github.nakulov.strata.navigation.Route
  import io.github.nakulov.strata.sample.wizard.shell.feature.wizard.model.WizardAction
  import io.github.nakulov.strata.sample.wizard.shell.feature.wizard.model.WizardState
  import io.github.nakulov.strata.sample.wizard.step.view.StepActions
  import io.github.nakulov.strata.sample.wizard.step.view.model.StepViewState
  import io.github.nakulov.strata.screen.news.NoEvents
  import io.github.nakulov.strata.screen.news.NoNavigationRouter
  import io.github.nakulov.strata.screen.viewmodel.StrataViewModel
  import io.github.nakulov.strata.screen.viewmodel.viewStateOf
  import kotlinx.coroutines.flow.StateFlow

  // Своей фичи у шага нет: данные и переходы — у общей фичи мастера, шаг знает только свой маршрут и заголовок.
  internal class StepViewModel(
      private val route: Route,
      title: String,
      private val wizard: FeatureHandle<WizardAction, WizardState>,
  ) : StrataViewModel<StepViewState, NoEvents, StepActions, NoNavigationRouter>(
      features = emptyList(),
      sharedFeatures = listOf(wizard),
      eventClass = NoEvents::class,
  ),
      StepActions {

      override val viewState: StateFlow<StepViewState> = viewStateOf(wizard) { state ->
          StepViewState(
              title = title,
              marks = state.marks,
              isLast = state.steps
                  .last() == route,
          )
      }

      override val actions: StepActions
          get() = this

      override fun mark() {
          wizard.accept(WizardAction.Mark)
      }

      override fun goNext() {
          wizard.accept(WizardAction.Next(from = route))
      }
  }
  ```
  `StepScreen.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.wizard.step

  import io.github.nakulov.strata.core.FeatureHandle
  import io.github.nakulov.strata.navigation.Route
  import io.github.nakulov.strata.navigation.holder.Navigator
  import io.github.nakulov.strata.sample.wizard.shell.feature.wizard.model.WizardAction
  import io.github.nakulov.strata.sample.wizard.shell.feature.wizard.model.WizardState
  import io.github.nakulov.strata.sample.wizard.step.view.StepActions
  import io.github.nakulov.strata.sample.wizard.step.view.StepView
  import io.github.nakulov.strata.sample.wizard.step.view.model.StepViewState
  import io.github.nakulov.strata.sample.wizard.step.viewmodel.StepViewModel
  import io.github.nakulov.strata.screen.host.StrataScreen
  import io.github.nakulov.strata.screen.log.StrataScreenLogger
  import io.github.nakulov.strata.screen.news.NoEvents
  import io.github.nakulov.strata.screen.news.NoNavigationRouter
  import io.github.nakulov.strata.screen.view.StrataView

  // Один экран на все шаги мастера. Переходы ведёт Router оболочки по News общей фичи.
  internal class StepScreen(
      private val route: Route,
      private val title: String,
      private val wizard: FeatureHandle<WizardAction, WizardState>,
  ) : StrataScreen<StepViewState, NoEvents, StepActions, NoNavigationRouter, StepViewModel>(
      viewModelClass = StepViewModel::class,
  ) {

      override val view: StrataView<StepViewState, NoEvents, StepActions> = StepView()

      override fun createViewModel(): StepViewModel {
          return StepViewModel(
              route,
              title,
              wizard,
          )
      }

      override fun createRouter(navigator: Navigator, logger: StrataScreenLogger): NoNavigationRouter {
          return NoNavigationRouter(logger)
      }
  }
  ```
  `WizardScreens.kt` — целиком:
  ```kotlin
  package io.github.nakulov.strata.sample.wizard

  import androidx.compose.runtime.Composable
  import androidx.compose.runtime.remember
  import androidx.lifecycle.ViewModelStoreOwner
  import io.github.nakulov.strata.navigation.Route
  import io.github.nakulov.strata.navigation.screen.DialogPresentation
  import io.github.nakulov.strata.navigation.screen.ScreenFactory
  import io.github.nakulov.strata.navigation.screen.container
  import io.github.nakulov.strata.navigation.screen.screen
  import io.github.nakulov.strata.sample.wizard.api.model.WizardResult
  import io.github.nakulov.strata.sample.wizard.shell.WizardShellScreen
  import io.github.nakulov.strata.sample.wizard.shell.router.WizardRoute
  import io.github.nakulov.strata.sample.wizard.shell.viewmodel.WizardViewModel
  import io.github.nakulov.strata.sample.wizard.step.StepScreen
  import io.github.nakulov.strata.sample.wizard.step.router.WizardStepRoute
  import io.github.nakulov.strata.screen.viewmodel.requireViewModel

  private const val FIRST_TITLE = "Шаг 1"
  private const val SECOND_TITLE = "Шаг 2"
  private const val THIRD_TITLE = "Шаг 3"

  /**
   * Экраны примера «мастер» для `Screens` приложения; пример открывается маршрутом [WizardRoute] и закрывается
   * результатом [WizardResult] экрану под ним: три шага на общей фиче, второй — диалог.
   */
  fun createWizardScreens(): Set<ScreenFactory<*>> {
      val steps = listOf(
          WizardStepRoute.First,
          WizardStepRoute.Second,
          WizardStepRoute.Third,
      )
      return setOf(
          createContainer(steps),
          screen<WizardStepRoute.First> { route, parent ->
              StepContent(
                  route,
                  FIRST_TITLE,
                  parent,
              )
          },
          screen<WizardStepRoute.Second>(presentation = DialogPresentation()) { route, parent ->
              StepContent(
                  route,
                  SECOND_TITLE,
                  parent,
              )
          },
          screen<WizardStepRoute.Third> { route, parent ->
              StepContent(
                  route,
                  THIRD_TITLE,
                  parent,
              )
          },
      )
  }

  // Порядок шагов задаёт steps: первый — стартовый, после последнего мастер завершается.
  private fun createContainer(steps: List<Route>): ScreenFactory<WizardRoute> {
      return container<WizardRoute, WizardResult>(
          tabsFunction = { _ -> listOf(steps.first()) },
      ) { _, scope ->
          val shellScreen = remember { WizardShellScreen(steps) }
          shellScreen.Content(scope)
      }
  }

  // Общую фичу шаг получает от ViewModel оболочки: parent — хранилище записи-контейнера.
  @Composable
  private fun StepContent(
      route: Route,
      title: String,
      parent: ViewModelStoreOwner,
  ) {
      val wizard = remember(parent) { parent.requireViewModel<WizardViewModel>() }
      val stepScreen = remember {
          StepScreen(
              route,
              title,
              wizard.handle,
          )
      }
      stepScreen.Content()
  }
  ```
  Удалить `main/step/WizardStep.kt`.
- [ ] 3. Запустить `./gradlew :sample:wizard:desktopTest --tests '*StepViewModelSpec*' --tests '*WizardScreensSpec*'` — `BUILD SUCCESSFUL`
- [ ] 4. Запустить `./gradlew :sample:wizard:check` — `BUILD SUCCESSFUL`
- [ ] 5. Коммит — тест и код вместе

### Задача 4: Старые действия фичи удалены
Рефакторинг: `Open` и `Finish` после задачи 3 никто не отправляет.
- Изменить: `main/shell/feature/wizard/model/WizardAction.kt` — только `Mark` и `Next`
- Изменить: `main/shell/feature/wizard/WizardActor.kt:13` — без обработчиков `Open` и `Finish`
- Изменить: `main/shell/feature/wizard/WizardFeature.kt` — без веток `Open` и `Finish`
- Изменить: `test/shell/feature/wizard/WizardFeatureSpec.kt` — без их случаев

- [ ] 1. Тест: из `WizardFeatureSpec.kt` удалить случаи «шаг открыл следующий» и «мастер завершён без отметок» — их поведение проверяют случаи `Next` из задачи 2
- [ ] 2. Минимальный код: удалить действия и их ветки

  `WizardAction.kt` — целиком:
  ```kotlin
  package io.github.nakulov.strata.sample.wizard.shell.feature.wizard.model

  import io.github.nakulov.strata.core.action.Action
  import io.github.nakulov.strata.core.action.Wish
  import io.github.nakulov.strata.navigation.Route

  internal sealed interface WizardAction : Action {

      data object Mark : WizardAction, Wish

      // Шаг называет себя, а следующий за ним выбирает фича. Route, а не маршрут шага: оболочка не зависит от экранов,
      // которые стоят внутри неё.
      data class Next(
          val from: Route,
      ) : WizardAction,
          Wish
  }
  ```
  `WizardActor.kt` — `init` целиком:
  ```kotlin
    init {
        handle<WizardAction.Mark>(PassThroughHandler())
        handle<WizardAction.Next>(PassThroughHandler())
    }
  ```
  `WizardFeature.kt` — `reducer` и `postProcessor` целиком:
  ```kotlin
    reducer = { state, effect ->
        when (effect) {
            is WizardAction.Mark -> state.copy(marks = state.marks + 1)
            is WizardAction.Next -> state
        }
    },
    postProcessor = { state, effect ->
        when (effect) {
            is WizardAction.Next -> listOf(Reaction.Out(news = createNextNavigation(state, effect.from)))
            is WizardAction.Mark -> emptyList()
        }
    },
  ```
- [ ] 3. Запустить `./gradlew :sample:wizard:desktopTest --tests '*WizardFeatureSpec*'` — `BUILD SUCCESSFUL`
- [ ] 4. Запустить `./gradlew :sample:wizard:check` — `BUILD SUCCESSFUL`
- [ ] 5. Коммит — тест и код вместе

### Приёмка
- [ ] Запустить `./gradlew :sample:wizard:check :sample:app-desktop:check :sample:app-android:compileDebugKotlin` — `BUILD SUCCESSFUL`
- [ ] Что даёт этот PR — проверено: шаги мастера — экраны Strata
- [ ] Крайние случаи обработаны: последний шаг, шаг не из списка, «назад» и снова «далее», прежний сохранённый JSON
- [ ] Критерии цели из «Обзора» — по пунктам

## Открыто
- нет

## После завершения
- Ручная проверка, Android и десктоп: открыть мастер, отметить на первом шаге, «далее» до третьего, «готово» — экран под мастером получает счёт 1
- Ручная проверка, Android: на втором шаге с отметкой повернуть экран, затем убить процесс и вернуться — открыт второй шаг, счёт прежний
