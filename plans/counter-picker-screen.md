# Выбор числа — экран модуля counter

**Цель:** диалог выбора числа — второй экран модуля `sample/counter` со своей фичей; счётчик открывает его напрямую, без `CounterPickerContract`.
**Архитектура:** экран лежит в `picker/` рядом с `main/` и собран как обычный `StrataScreen`: View → ViewModel → фича → News → Router → `Pop(CounterPickerResult)`. `CounterRouter` кладёт в стек `CounterPickerRoute`. Вид показа (`DialogPresentation`) задаёт `createCounterScreens()`.
**Стек:** Kotlin Multiplatform, Strata (`strata-core`, `strata-screen`, `strata-navigation`), Compose Foundation, kotlinx.serialization; тесты — Kotest + KotestKit, MockK, Compose UI Test (desktop).

---

## Ограничения
- Не трогать: `sample/app-android/.../navigation/DemoScreen.kt`, `DemoResult.kt` и `DemoRoute.Picker` в `DemoRoute.kt` — ими пользуется главный экран демо.
- Имена `counter_picker` и `counter_picked` в `@SerialName` не меняются.
- `CounterPickerResult` остаётся в `counter-api` (SCREEN-5).
- `main` зависит от `picker`, обратной зависимости нет (SCREEN-7).
- Порог покрытия `sample/counter` (98) не снижается (KT-TEST-7).

## Обзор
- Что реализуется: экран `picker/` в `sample/counter`, прямой переход на него из `CounterRouter`, удаление контракта и диалога из `app-android`.
- Какую проблему решает, что даёт: диалог нужен только счётчику, а рисует его приложение через общий `DemoScreen`. После правки счётчик самодостаточен, а у диалога есть своя фича (SCREEN-9).
- Как встраивается: приложение вызывает `createCounterScreens()` без параметров и получает оба экрана.
- Критерии цели:
  - `CounterPickerContract`, `DemoRoute.CounterPicker` и `CounterPickerTestRoute` удалены, упоминаний в `sample/` нет.
  - «Выбрать 42» в настоящем диалоге даёт «Счёт: 42» — сценарий `CounterScreenSpec`.
  - В диалоге только «Выбор» и «Выбрать 42».
  - Есть спеки фичи и Router диалога.
  - `./gradlew build` зелёный.

## Контекст
- Задействованные файлы (`<counter>` = `sample/counter/src/commonMain/kotlin/io/github/nakulov/strata/sample/counter`, `<counter-android>` — то же в `androidMain`, `<counter-test>` — то же в `desktopTest`, `<app>` = `sample/app-android/src/main/kotlin/io/github/nakulov/strata/sample/app/android/navigation`):
  - `<app>/DemoScreens.kt:102-111` — нынешний диалог; `:53` — сборка контракта
  - `<app>/DemoRoute.kt:31-33` — нынешний маршрут `counter_picker`
  - `<counter>/main/router/CounterRouter.kt:25` — переход через `picker.createRoute()`
  - `<counter-android>/CounterScreens.kt:16` — `createCounterScreens(picker)`
- Паттерны: `sample/sheet/src/commonMain/kotlin/io/github/nakulov/strata/sample/sheet/counter/` — простой экран, который закрывается с результатом.
- Зависимости: новых нет. `DialogPresentation` — в `strata-navigation`, уже подключён.
- Покрытие `sample/counter` до правки — 98,98 %. Непокрытая строка — `errorFunction` актора; у актора диалога будет такая же.

## Структура файлов
Карта пакетов `sample/counter`:
- `picker` — экран выбора числа
- `picker/feature/picker` — поведение фичи выбора
- `picker/feature/picker/model` — данные фичи выбора
- `picker/router` — навигация экрана выбора
- `picker/view` — отображение диалога
- `picker/view/model` — данные для отображения диалога
- `picker/viewmodel` — связь фичи с View
- Источник структуры: `docs/project/screen-layout.md`

PR 1 — фича диалога:
- Создать: `<counter>/picker/feature/picker/CounterPickerFeature.kt` — сборка фичи
- Создать: `<counter>/picker/feature/picker/CounterPickerActor.kt` — превращает действие в Effect
- Создать: `<counter>/picker/feature/picker/model/CounterPickerAction.kt` — действия фичи
- Создать: `<counter>/picker/feature/picker/model/CounterPickerState.kt` — состояние фичи
- Создать: `<counter>/picker/router/CounterPickerNavigation.kt` — News навигации
- Создать: `<counter-test>/picker/feature/picker/CounterPickerFeatureSpec.kt` — News при выборе

PR 1 — закрытие с результатом:
- Создать: `<counter>/picker/router/CounterPickerRouter.kt` — закрывает диалог с результатом; вход: `CounterPickerRouter(navigator: Navigator, logger: StrataScreenLogger)`
- Создать: `<counter>/picker/view/CounterPickerActions.kt` — действия View; вход: `pick()`
- Создать: `<counter-test>/picker/router/CounterPickerRouterSpec.kt` — команда `Pop` с результатом

PR 1 — экран диалога:
- Создать: `<counter>/picker/router/CounterPickerRoute.kt` — маршрут диалога
- Создать: `<counter>/picker/view/model/CounterPickerViewState.kt` — состояние View
- Создать: `<counter>/picker/view/CounterPickerView.kt` — разметка диалога
- Создать: `<counter>/picker/viewmodel/CounterPickerViewModel.kt` — связь фичи с View
- Создать: `<counter>/picker/CounterPickerScreen.kt` — сборка экрана; вход: `CounterPickerScreen()`
- Изменить: `<counter-test>/main/CounterScreenSpec.kt:58-72` — выбор кликом в настоящем диалоге
- Изменить: `<counter-test>/main/CounterScreenSpecData.kt` — настоящий диалог вместо заглушки
- Удалить: `<counter-test>/main/CounterPickerTestRoute.kt`

PR 2 — прямой переход:
- Изменить: `<counter>/main/router/CounterRouter.kt` — кладёт `CounterPickerRoute`; вход: `CounterRouter(navigator, logger)`
- Изменить: `<counter>/main/router/CounterRoute.kt:7` — KDoc без контракта
- Изменить: `<counter>/main/CounterScreen.kt` — без `picker`; вход: `CounterScreen(notice)`
- Изменить: `<counter-android>/CounterScreens.kt` — регистрирует оба экрана; вход: `createCounterScreens()`
- Изменить: `<app>/DemoScreens.kt` — без диалога счётчика
- Изменить: `<app>/DemoRoute.kt` — без `CounterPicker`
- Изменить: `<counter-test>/main/router/CounterRouterSpec.kt` — команда `Push(CounterPickerRoute)`
- Изменить: `<counter-test>/main/viewmodel/CounterViewModelSpec.kt:27-31` — Router без контракта
- Изменить: `<counter-test>/main/CounterScreenSpecData.kt` — экран без контракта
- Изменить: `sample/counter/build.gradle.kts` — `kover`: исключён `ComposableSingletons$CounterScreensKt`

PR 2 — удаление контракта:
- Удалить: `sample/counter-api/src/commonMain/kotlin/io/github/nakulov/strata/sample/counter/api/CounterPickerContract.kt`
- Изменить: `sample/counter-api/build.gradle.kts:9` — комментарий без контракта
- Изменить: `sample/counter/build.gradle.kts:9-12` — `counter-api` больше не в публичных сигнатурах

## Прогресс
- `[x]` — сразу после завершения; ➕ — новая задача (только с согласия пользователя); ⚠️ — проблема или блокер.
- Отклонение от объёма — обнови план. Всё — не молча: сообщай пользователю.
- План синхронен с фактической работой.

## Обзор решения
- Подходы: из груминга — второй экран модуля `sample/counter`.
- Решения:
  - Состояние фичи — одно число (`id = 42`), надпись «Выбрать 42» строится из него: число не дублируется во View и Router.
  - `Saver` нет: состояние не меняется.
  - PR 1 оставляет контракт: `CounterScreenSpec` через него открывает настоящий диалог, поэтому View и ViewModel покрыты сразу, без отдельной UI-спеки.
  - Маршрут приложения и маршрут диалога носят одно имя `counter_picker`, поэтому регистрация нового экрана и удаление старого — в одной задаче (4).
  - `counter-api` в `sample/counter` — `implementation`: после удаления контракта `CounterPickerResult` есть только во внутренних классах. Отличие от `sheet` (`api(projects.sample.sheetApi)`) намеренное: приложение этот результат не получает.
- Как вписывается в систему: раскладка `screen-layout.md`, тот же путь News, что у `sheet`.
- Обратная совместимость: имена `@SerialName` прежние, сохранённый стек читается. API сэмпла `createCounterScreens(picker)` меняется — единственный вызов в `app-android`.
- Запасной: нет — вариант один, выбран на груминге.
- Отклонено:
  - список чисел — новое поведение, задача его не требует; выбор из вариантов показывает `palette` → `picker`
  - число с кнопкой «Плюс один» и `Saver` — повторяет счётчик и `sheet/counter`
  - один PR — ≈ 25 файлов при лимите 20

## Технические детали
- Структуры данных и изменения: `CounterPickerState(id: Long)`, `CounterPickerViewState(id: Long)`, News `CounterPickerNavigation.Picked(id: Long)`.
- Параметры и форматы: маршрут — `@SerialName("counter_picker")`, результат — `@SerialName("counter_picked")`, оба прежние.
- Поток обработки: клик «Выбрать 42» → `CounterPickerActions.pick()` → `CounterPickerAction.Pick` → `CounterPickerNavigation.Picked(42)` → `Pop(CounterPickerResult(42))` → `CounterRouter.onResult` → `applyPicked(42)` → «Счёт: 42».
- Команды: модуль — KMP, задачи `test` у него нет; одна спека — `:sample:counter:desktopTest --tests`.

## Состав работ
**Шаги реализации** (в этой кодовой базе):
- PR 1: экран выбора числа в модуле `sample/counter`
  - [x] Задача 1: Фича выбора числа
  - [x] Задача 2: Закрытие диалога с результатом
  - [x] Задача 3: Экран диалога
  - [x] Приёмка
- PR 2: счётчик открывает свой диалог напрямую
  - [x] Задача 4: Прямой переход из счётчика
  - [x] Задача 5: Удаление `CounterPickerContract`
  - [x] Приёмка

**После завершения** (внешнее, без чекбоксов):
- ручная проверка диалога на устройстве

## PR 1: экран выбора числа в модуле `sample/counter`
**Объём:** 12 файлов `picker/`, 2 новые спеки, `CounterScreenSpec.kt` и `CounterScreenSpecData.kt`; ≈ 16 файлов. Приложение новый экран ещё не открывает.

### Задача 1: Фича выбора числа
- Создать: `<counter>/picker/feature/picker/CounterPickerFeature.kt`, `CounterPickerActor.kt`, `model/CounterPickerAction.kt`, `model/CounterPickerState.kt`
- Создать: `<counter>/picker/router/CounterPickerNavigation.kt`
- Создать: `<counter-test>/picker/feature/picker/CounterPickerFeatureSpec.kt`

- [x] 1. Тест: выбор отправляет News с числом, состояние не меняется

`CounterPickerFeatureSpec.kt`:
```kotlin
package io.github.nakulov.strata.sample.counter.picker.feature.picker

import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.strata.core.accept
import io.github.nakulov.strata.core.test.test
import io.github.nakulov.strata.sample.counter.picker.feature.picker.model.CounterPickerAction
import io.github.nakulov.strata.sample.counter.picker.feature.picker.model.CounterPickerState
import io.github.nakulov.strata.sample.counter.picker.router.CounterPickerNavigation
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
class CounterPickerFeatureSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    val newsConsumer = mockk<(List<CounterPickerNavigation>) -> Unit> {
        justRun { this@mockk(any()) }
    }
    val feature = CounterPickerFeature()

    given(name = "число выбрано") {
        `when` {
            runTest {
                feature.test(this) { news ->
                    accept(CounterPickerAction.Pick)
                    advanceUntilIdle()
                    newsConsumer(news)
                }
            }
            then {
                verifySequence { newsConsumer(listOf(CounterPickerNavigation.Picked(id = 42L))) }
                feature.state
                    .value shouldBe CounterPickerState(id = 42L)
            }
        }
    }
})
```

- [x] 2. Минимальный код: фича с одним действием

`model/CounterPickerAction.kt`:
```kotlin
package io.github.nakulov.strata.sample.counter.picker.feature.picker.model

import io.github.nakulov.strata.core.action.Action
import io.github.nakulov.strata.core.action.Wish

internal sealed interface CounterPickerAction : Action {

    data object Pick : CounterPickerAction, Wish
}
```

`model/CounterPickerState.kt`:
```kotlin
package io.github.nakulov.strata.sample.counter.picker.feature.picker.model

// Не сохраняется: число задано фичей и не меняется.
internal data class CounterPickerState(
    val id: Long,
)
```

`router/CounterPickerNavigation.kt`:
```kotlin
package io.github.nakulov.strata.sample.counter.picker.router

import io.github.nakulov.strata.screen.news.NavigationNews

internal sealed interface CounterPickerNavigation : NavigationNews {

    data class Picked(
        val id: Long,
    ) : CounterPickerNavigation
}
```

`CounterPickerActor.kt`:
```kotlin
package io.github.nakulov.strata.sample.counter.picker.feature.picker

import io.github.nakulov.strata.core.actor.Actor
import io.github.nakulov.strata.core.actor.Strategy
import io.github.nakulov.strata.sample.counter.picker.feature.picker.model.CounterPickerAction
import io.github.nakulov.strata.sample.counter.picker.feature.picker.model.CounterPickerState
import kotlinx.coroutines.flow.flowOf

// Демо без загрузки: Effect — само действие.
internal class CounterPickerActor : Actor<CounterPickerAction, CounterPickerState, CounterPickerAction>() {

    init {
        on<CounterPickerAction.Pick>(
            strategy = Strategy.Sequential,
            errorFunction = { _ -> null },
        ) { action, _ -> flowOf(action) }
    }
}
```

`CounterPickerFeature.kt`:
```kotlin
package io.github.nakulov.strata.sample.counter.picker.feature.picker

import io.github.nakulov.strata.core.Feature
import io.github.nakulov.strata.core.processor.Reaction
import io.github.nakulov.strata.sample.counter.picker.feature.picker.model.CounterPickerAction
import io.github.nakulov.strata.sample.counter.picker.feature.picker.model.CounterPickerState
import io.github.nakulov.strata.sample.counter.picker.router.CounterPickerNavigation

private const val PICKED_ID = 42L

// Фича выбора: предлагает одно число; выбор — News в Router. О том, что экран показан диалогом, фича не знает.
internal class CounterPickerFeature :
    Feature<CounterPickerAction, CounterPickerState, CounterPickerAction, CounterPickerNavigation>(
        initialState = CounterPickerState(id = PICKED_ID),
        actor = CounterPickerActor(),
        reducer = { state, _ -> state },
        postProcessor = { state, effect ->
            when (effect) {
                is CounterPickerAction.Pick -> listOf(Reaction.Out(CounterPickerNavigation.Picked(id = state.id)))
            }
        },
    )
```
- [x] 3. Запустить `./gradlew :sample:counter:desktopTest --tests '*CounterPickerFeatureSpec*'` — `BUILD SUCCESSFUL`
- [x] 4. Запустить `./gradlew :sample:counter:check` — `BUILD SUCCESSFUL`
- [x] 5. Коммит — тест и код вместе: «Фича выбора числа для счётчика»

### Задача 2: Закрытие диалога с результатом
- Создать: `<counter>/picker/router/CounterPickerRouter.kt`
- Создать: `<counter>/picker/view/CounterPickerActions.kt`
- Создать: `<counter-test>/picker/router/CounterPickerRouterSpec.kt`

- [x] 1. Тест: выбранное число уходит результатом `Pop`

`CounterPickerRouterSpec.kt`:
```kotlin
package io.github.nakulov.strata.sample.counter.picker.router

import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.strata.navigation.command.NavigationCommand
import io.github.nakulov.strata.navigation.test.RecordingNavigator
import io.github.nakulov.strata.sample.counter.api.model.CounterPickerResult
import io.github.nakulov.strata.screen.log.StrataScreenLogger
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.kotest.matchers.shouldBe
import io.mockk.mockk

class CounterPickerRouterSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    // Мок без заглушек: предупреждение экрана роняет тест.
    val logger = mockk<StrataScreenLogger>()
    val navigator = RecordingNavigator()
    val router = CounterPickerRouter(navigator, logger)

    given(name = "число выбрано") {
        `when` {
            router.onNavigation(CounterPickerNavigation.Picked(id = 7L))
            then {
                navigator.commands shouldBe listOf(NavigationCommand.Pop(result = CounterPickerResult(id = 7L)))
            }
        }
    }
})
```

- [x] 2. Минимальный код: действия View и Router

`view/CounterPickerActions.kt`:
```kotlin
package io.github.nakulov.strata.sample.counter.picker.view

import io.github.nakulov.strata.screen.view.ViewActions

internal interface CounterPickerActions : ViewActions {

    fun pick()
}
```

`CounterPickerRouter.kt`:
```kotlin
package io.github.nakulov.strata.sample.counter.picker.router

import io.github.nakulov.strata.navigation.command.NavigationCommand
import io.github.nakulov.strata.navigation.holder.Navigator
import io.github.nakulov.strata.sample.counter.api.model.CounterPickerResult
import io.github.nakulov.strata.sample.counter.picker.view.CounterPickerActions
import io.github.nakulov.strata.screen.log.StrataScreenLogger
import io.github.nakulov.strata.screen.news.Router

// Router выбора числа: снимает свою запись с результатом.
internal class CounterPickerRouter(
    private val navigator: Navigator,
    logger: StrataScreenLogger,
) : Router<CounterPickerNavigation, CounterPickerActions>(
    navigationClass = CounterPickerNavigation::class,
    logger = logger,
) {

    override fun onNavigation(news: CounterPickerNavigation) {
        when (news) {
            is CounterPickerNavigation.Picked -> finish(news.id)
        }
    }

    private fun finish(id: Long) {
        navigator.execute(NavigationCommand.Pop(result = CounterPickerResult(id = id)))
    }
}
```
- [x] 3. Запустить `./gradlew :sample:counter:desktopTest --tests '*CounterPickerRouterSpec*'` — `BUILD SUCCESSFUL`
- [x] 4. Запустить `./gradlew :sample:counter:check` — `BUILD SUCCESSFUL`
- [x] 5. Коммит — тест и код вместе: «Выбор числа закрывается с результатом»

### Задача 3: Экран диалога
- Создать: `<counter>/picker/router/CounterPickerRoute.kt`, `<counter>/picker/view/model/CounterPickerViewState.kt`, `<counter>/picker/view/CounterPickerView.kt`, `<counter>/picker/viewmodel/CounterPickerViewModel.kt`, `<counter>/picker/CounterPickerScreen.kt`
- Изменить: `<counter-test>/main/CounterScreenSpec.kt:58-72`, `CounterScreenSpecData.kt`
- Удалить: `<counter-test>/main/CounterPickerTestRoute.kt`

- [x] 1. Тест: число выбирается кликом в настоящем диалоге

`CounterScreenSpec.kt` — удалить импорты `io.github.nakulov.strata.navigation.command.NavigationCommand` и `io.github.nakulov.strata.sample.counter.api.model.CounterPickerResult`, второй сценарий заменить на:
```kotlin
    given(name = "число выбрано в диалоге") {
        `when` {
            runComposeUiTest {
                setContent { StrataNavHost(holder) }
                onNodeWithText(OPEN_PICKER_TEXT).performClick()
                waitForIdle()
                onNodeWithText(PICK_TEXT).performClick()
                waitForIdle()
                then {
                    onNodeWithText(COUNT_PICKED_TEXT).assertExists()
                    onNodeWithText(PICKER_TITLE_TEXT).assertDoesNotExist()
                }
            }
        }
    }
```

`CounterScreenSpecData.kt` — целиком:
```kotlin
package io.github.nakulov.strata.sample.counter.main

import androidx.compose.runtime.remember
import io.github.nakulov.strata.navigation.screen.DialogPresentation
import io.github.nakulov.strata.navigation.screen.Screens
import io.github.nakulov.strata.navigation.screen.screen
import io.github.nakulov.strata.sample.counter.api.CounterPickerContract
import io.github.nakulov.strata.sample.counter.api.model.CounterPickerResult
import io.github.nakulov.strata.sample.counter.main.router.CounterRoute
import io.github.nakulov.strata.sample.counter.main.view.SavedCountNotice
import io.github.nakulov.strata.sample.counter.picker.CounterPickerScreen
import io.github.nakulov.strata.sample.counter.picker.router.CounterPickerRoute

const val INCREMENT_TEXT = "Плюс один"
const val SAVE_TEXT = "Показать тост"
const val OPEN_PICKER_TEXT = "Выбрать в диалоге"
const val PICKER_TITLE_TEXT = "Выбор"
const val PICK_TEXT = "Выбрать 42"
const val COUNT_ONE_TEXT = "Счёт: 1"
const val COUNT_PICKED_TEXT = "Счёт: 42"

internal fun makeCounterWithPickerScreens(notice: SavedCountNotice): Screens {
    val picker = CounterPickerContract { _ -> CounterPickerRoute }
    return Screens(
        setOf(
            screen<CounterRoute> { _ ->
                val counterScreen = remember { CounterScreen(picker, notice) }
                counterScreen.Content()
            },
            screen<CounterPickerRoute, CounterPickerResult>(presentation = DialogPresentation()) { _ ->
                val pickerScreen = remember { CounterPickerScreen() }
                pickerScreen.Content()
            },
        ),
    )
}
```

Удалить `CounterPickerTestRoute.kt`.

- [x] 2. Минимальный код: маршрут, View, ViewModel и Screen

`router/CounterPickerRoute.kt`:
```kotlin
package io.github.nakulov.strata.sample.counter.picker.router

import io.github.nakulov.strata.navigation.ResultRoute
import io.github.nakulov.strata.sample.counter.api.model.CounterPickerResult
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// Имя — с префиксом модуля: Screens приложения держит маршруты всех примеров.
@Serializable
@SerialName("counter_picker")
internal data object CounterPickerRoute : ResultRoute<CounterPickerResult>
```

`view/model/CounterPickerViewState.kt`:
```kotlin
package io.github.nakulov.strata.sample.counter.picker.view.model

import io.github.nakulov.strata.screen.view.ViewState

internal data class CounterPickerViewState(
    val id: Long,
) : ViewState
```

`view/CounterPickerView.kt`:
```kotlin
package io.github.nakulov.strata.sample.counter.picker.view

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import io.github.nakulov.strata.sample.counter.picker.view.model.CounterPickerViewState
import io.github.nakulov.strata.screen.news.NoEvents
import io.github.nakulov.strata.screen.view.StrataView

private const val SCREEN_PADDING = 16
private const val TITLE = "Выбор"
private const val PICK_PREFIX = "Выбрать "

// Фон свой: DialogPresentation показывает содержимое без подложки.
internal class CounterPickerView : StrataView<CounterPickerViewState, NoEvents, CounterPickerActions>() {

    @Composable
    override fun Content(state: CounterPickerViewState, actions: CounterPickerActions) {
        Column(
            modifier = Modifier.background(Color.White)
                .padding(all = SCREEN_PADDING.dp),
        ) {
            BasicText(text = TITLE)
            BasicText(text = PICK_PREFIX + state.id, modifier = Modifier.clickable { actions.pick() })
        }
    }
}
```

`viewmodel/CounterPickerViewModel.kt`:
```kotlin
package io.github.nakulov.strata.sample.counter.picker.viewmodel

import io.github.nakulov.strata.core.accept
import io.github.nakulov.strata.sample.counter.picker.feature.picker.CounterPickerFeature
import io.github.nakulov.strata.sample.counter.picker.feature.picker.model.CounterPickerAction
import io.github.nakulov.strata.sample.counter.picker.router.CounterPickerRouter
import io.github.nakulov.strata.sample.counter.picker.view.CounterPickerActions
import io.github.nakulov.strata.sample.counter.picker.view.model.CounterPickerViewState
import io.github.nakulov.strata.screen.news.NoEvents
import io.github.nakulov.strata.screen.viewmodel.StrataViewModel
import io.github.nakulov.strata.screen.viewmodel.viewStateOf
import kotlinx.coroutines.flow.StateFlow

internal class CounterPickerViewModel(
    private val feature: CounterPickerFeature,
) : StrataViewModel<CounterPickerViewState, NoEvents, CounterPickerActions, CounterPickerRouter>(
    features = listOf(feature),
    eventClass = NoEvents::class,
),
    CounterPickerActions {

    override val viewState: StateFlow<CounterPickerViewState> = viewStateOf(feature) { state ->
        CounterPickerViewState(id = state.id)
    }

    override val actions: CounterPickerActions
        get() = this

    override fun pick() {
        feature.accept(CounterPickerAction.Pick)
    }
}
```

`CounterPickerScreen.kt`:
```kotlin
package io.github.nakulov.strata.sample.counter.picker

import io.github.nakulov.strata.navigation.holder.Navigator
import io.github.nakulov.strata.sample.counter.picker.feature.picker.CounterPickerFeature
import io.github.nakulov.strata.sample.counter.picker.router.CounterPickerRouter
import io.github.nakulov.strata.sample.counter.picker.view.CounterPickerActions
import io.github.nakulov.strata.sample.counter.picker.view.CounterPickerView
import io.github.nakulov.strata.sample.counter.picker.view.model.CounterPickerViewState
import io.github.nakulov.strata.sample.counter.picker.viewmodel.CounterPickerViewModel
import io.github.nakulov.strata.screen.host.StrataScreen
import io.github.nakulov.strata.screen.log.StrataScreenLogger
import io.github.nakulov.strata.screen.news.NoEvents
import io.github.nakulov.strata.screen.view.StrataView

internal class CounterPickerScreen :
    StrataScreen<CounterPickerViewState, NoEvents, CounterPickerActions, CounterPickerRouter, CounterPickerViewModel>(
        viewModelClass = CounterPickerViewModel::class,
    ) {

    override val view: StrataView<CounterPickerViewState, NoEvents, CounterPickerActions> = CounterPickerView()

    override fun createViewModel(): CounterPickerViewModel {
        return CounterPickerViewModel(CounterPickerFeature())
    }

    override fun createRouter(navigator: Navigator, logger: StrataScreenLogger): CounterPickerRouter {
        return CounterPickerRouter(navigator, logger)
    }
}
```
- [x] 3. Запустить `./gradlew :sample:counter:desktopTest --tests '*CounterScreenSpec*'` — `BUILD SUCCESSFUL`
- [x] 4. Запустить `./gradlew :sample:counter:check` — `BUILD SUCCESSFUL`
- [x] 5. Коммит — тест и код вместе: «Экран выбора числа в модуле counter»

### Приёмка
- [x] Запустить `./gradlew build` — `BUILD SUCCESSFUL`
- [x] Что даёт этот PR — проверено: `CounterScreenSpec` выбирает число в `CounterPickerScreen`
- [x] Крайние случаи обработаны: в `picker/` нет импортов из `main/` (SCREEN-7)

## PR 2: счётчик открывает свой диалог напрямую
**Объём:** 4 файла кода `sample/counter`, 2 файла `app-android`, 2 `build.gradle.kts`, 3 файла тестов; ≈ 11 файлов, удалённый контракт не считается

### Задача 4: Прямой переход из счётчика
- Изменить: `<counter>/main/router/CounterRouter.kt`, `CounterRoute.kt:7`, `<counter>/main/CounterScreen.kt`, `<counter-android>/CounterScreens.kt`
- Изменить: `<app>/DemoScreens.kt`, `DemoRoute.kt`
- Изменить: `sample/counter/build.gradle.kts` (исключение `ComposableSingletons$CounterScreensKt` из `kover`)
- Изменить: `<counter-test>/main/router/CounterRouterSpec.kt`, `<counter-test>/main/viewmodel/CounterViewModelSpec.kt`, `<counter-test>/main/CounterScreenSpecData.kt`

Сигнатура конструктора меняется, поэтому на старом коде тест не компилируется — шаги как у нового кода.

- [x] 1. Тест: счётчик кладёт в стек `CounterPickerRoute`

`CounterRouterSpec.kt` — удалить импорты `FakeContractRoute` и `CounterPickerContract`, добавить:
```kotlin
import io.github.nakulov.strata.sample.counter.picker.router.CounterPickerRoute
```
Router и первый сценарий:
```kotlin
    val router = CounterRouter(navigator, logger)

    given(name = "открыт выбор") {
        `when` {
            router.onNavigation(CounterNavigation.OpenPicker)
            then {
                navigator.commands shouldBe listOf(NavigationCommand.Push(route = CounterPickerRoute))
            }
        }
    }
```

`CounterViewModelSpec.kt` — удалить импорты `FakeContractRoute` и `CounterPickerContract`, Router:
```kotlin
    val router = CounterRouter(RecordingNavigator(), logger)
```

`CounterScreenSpecData.kt` — удалить импорт `CounterPickerContract`, функция:
```kotlin
internal fun makeCounterWithPickerScreens(notice: SavedCountNotice): Screens {
    return Screens(
        setOf(
            screen<CounterRoute> { _ ->
                val counterScreen = remember { CounterScreen(notice) }
                counterScreen.Content()
            },
            screen<CounterPickerRoute, CounterPickerResult>(presentation = DialogPresentation()) { _ ->
                val pickerScreen = remember { CounterPickerScreen() }
                pickerScreen.Content()
            },
        ),
    )
}
```

- [x] 2. Минимальный код: переход без контракта, регистрация обоих экранов, приложение без своего диалога

`CounterRouter.kt` — целиком:
```kotlin
package io.github.nakulov.strata.sample.counter.main.router

import io.github.nakulov.strata.navigation.NavigationResult
import io.github.nakulov.strata.navigation.command.NavigationCommand
import io.github.nakulov.strata.navigation.holder.Navigator
import io.github.nakulov.strata.sample.counter.api.model.CounterPickerResult
import io.github.nakulov.strata.sample.counter.main.view.CounterActions
import io.github.nakulov.strata.sample.counter.picker.router.CounterPickerRoute
import io.github.nakulov.strata.screen.log.StrataScreenLogger
import io.github.nakulov.strata.screen.news.Router

// Router счётчика: выбор числа — второй экран модуля, открывается своим маршрутом; его результат — в действия.
internal class CounterRouter(
    private val navigator: Navigator,
    logger: StrataScreenLogger,
) : Router<CounterNavigation, CounterActions>(
    navigationClass = CounterNavigation::class,
    logger = logger,
) {

    override fun onNavigation(news: CounterNavigation) {
        when (news) {
            is CounterNavigation.OpenPicker -> navigator.execute(NavigationCommand.Push(route = CounterPickerRoute))
        }
    }

    override fun onResult(result: NavigationResult, actions: CounterActions) {
        when (result) {
            is CounterPickerResult -> actions.applyPicked(result.id)
            else -> super.onResult(result, actions)
        }
    }
}
```

`CounterRoute.kt:7`:
```kotlin
/** Маршрут счётчика: экран с сохранением, событием View и выбором числа в своём диалоге. */
```

`CounterScreen.kt` — удалить импорт `CounterPickerContract`, класс:
```kotlin
internal class CounterScreen(
    notice: SavedCountNotice,
) : StrataScreen<CounterViewState, CounterEvent, CounterActions, CounterRouter, CounterViewModel>(
    viewModelClass = CounterViewModel::class,
) {

    override val view: StrataView<CounterViewState, CounterEvent, CounterActions> = CounterView(notice)

    override fun createViewModel(): CounterViewModel {
        return CounterViewModel(CounterFeature())
    }

    override fun createRouter(navigator: Navigator, logger: StrataScreenLogger): CounterRouter {
        return CounterRouter(navigator, logger)
    }
}
```

`CounterScreens.kt` — целиком:
```kotlin
package io.github.nakulov.strata.sample.counter

import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import io.github.nakulov.strata.navigation.screen.DialogPresentation
import io.github.nakulov.strata.navigation.screen.ScreenFactory
import io.github.nakulov.strata.navigation.screen.screen
import io.github.nakulov.strata.sample.counter.api.model.CounterPickerResult
import io.github.nakulov.strata.sample.counter.main.CounterScreen
import io.github.nakulov.strata.sample.counter.main.router.CounterRoute
import io.github.nakulov.strata.sample.counter.main.view.ToastSavedCountNotice
import io.github.nakulov.strata.sample.counter.picker.CounterPickerScreen
import io.github.nakulov.strata.sample.counter.picker.router.CounterPickerRoute

/**
 * Экраны счётчика для `Screens` приложения: счётчик открывается маршрутом [CounterRoute], выбор числа — диалог,
 * который открывает сам счётчик.
 */
fun createCounterScreens(): Set<ScreenFactory<*>> {
    return setOf(
        // Экран — в remember: при перекомпоновке родителя View не создаётся заново.
        screen<CounterRoute> { _ ->
            val context = LocalContext.current
            val counterScreen = remember(context) { CounterScreen(ToastSavedCountNotice(context)) }
            counterScreen.Content()
        },
        screen<CounterPickerRoute, CounterPickerResult>(presentation = DialogPresentation()) { _ ->
            val pickerScreen = remember { CounterPickerScreen() }
            pickerScreen.Content()
        },
    )
}
```

`DemoScreens.kt` — удалить импорты `CounterPickerContract` и `CounterPickerResult`, строку `createCounterPickerScreen(),` (`:49`) и функцию `createCounterPickerScreen()` с комментарием (`:101-111`); строки `:51-53` заменить на:
```kotlin
    // Контракт выбора приложение собирает само: палитра видит только api выбора.
    val moduleScreens = createPickerScreens() + createPaletteScreens(createPickerContract()) + createCounterScreens()
```

`DemoRoute.kt` — удалить импорт `CounterPickerResult` и маршрут `CounterPicker` (`:31-33`) с пустой строкой перед ним.

`sample/counter/build.gradle.kts` — в `kover.reports.filters.excludes` к исключениям `CounterScreensKt` добавить `ComposableSingletons` (лямбда без захвата `context` лежит в нём; порог 98 не меняется):
```kotlin
                classes(
                    "io.github.nakulov.strata.sample.counter.CounterScreensKt",
                    "io.github.nakulov.strata.sample.counter.CounterScreensKt\$*",
                    "io.github.nakulov.strata.sample.counter.ComposableSingletons\$CounterScreensKt",
                )
```
- [x] 3. Запустить `./gradlew :sample:counter:desktopTest` — `BUILD SUCCESSFUL`
- [x] 4. Запустить `./gradlew :sample:counter:check :sample:app-android:check` — `BUILD SUCCESSFUL`
- [x] 5. Коммит — тест и код вместе: «Счётчик открывает выбор числа напрямую»

### Задача 5: Удаление `CounterPickerContract`
- Удалить: `sample/counter-api/src/commonMain/kotlin/io/github/nakulov/strata/sample/counter/api/CounterPickerContract.kt`
- Изменить: `sample/counter-api/build.gradle.kts:9`, `sample/counter/build.gradle.kts:9-12`

Тест: не применим — удаляется неиспользуемый интерфейс без логики; проверка — сборка.

- [x] 1. Удалить `CounterPickerContract.kt`
- [x] 2. Поправить зависимости и комментарии

`sample/counter-api/build.gradle.kts` — строку 9 (комментарий) заменить на:
```kotlin
            // Результат наследует базу навигации: вызывающий видит её через api этого модуля.
```

`sample/counter/build.gradle.kts` — строки 9-12 (комментарий и обе зависимости `api`) заменить на три строки; `strataCore`, `strataScreen` и `compose.foundation` ниже не трогать:
```kotlin
            // ScreenFactory и Route — в API модуля: приложение кладёт фабрики в свой Screens.
            api(projects.strataNavigation)
            implementation(projects.sample.counterApi)
```
- [x] 3. Запустить `./gradlew :sample:counter-api:check :sample:counter:check :sample:app-android:check` — `BUILD SUCCESSFUL`
- [x] 4. Коммит: «Удалить контракт выбора числа»

### Приёмка
- [x] Запустить `./gradlew build` — `BUILD SUCCESSFUL`
- [x] Что даёт этот PR — проверено: `CounterRouterSpec` ждёт `Push(CounterPickerRoute)`
- [x] Крайние случаи обработаны: имя `counter_picker` в `sample/` объявлено один раз
- [x] Критерий: `CounterPickerContract`, `DemoRoute.CounterPicker`, `CounterPickerTestRoute` не упоминаются в `sample/`
- [x] Критерий: «Выбрать 42» даёт «Счёт: 42» — `CounterScreenSpec`
- [x] Критерий: в `CounterPickerView` только «Выбор» и «Выбрать 42»
- [x] Критерий: есть `CounterPickerFeatureSpec` и `CounterPickerRouterSpec`

## Открыто
- нет

## После завершения
- Ручная проверка на устройстве: «Экран Strata: счётчик» → «Выбрать в диалоге» — диалог на белом фоне, в нём только «Выбор» и «Выбрать 42»; нажать «Выбрать 42» — «Счёт: 42».
- Ручная проверка на устройстве: открыть диалог и нажать «назад» — диалог закрыт, счёт прежний.
