# Контейнер остаётся видимым при переходах внутри него

**Цель:** ViewModel контейнера получает `onHidden`, только когда контейнер ушёл с экрана, а не при смене вкладки или переходе внутри неё.
**Архитектура:** общая часть хостов (`rememberConnectedViewModel`) сообщает о видимости не ViewModel экрана, а счётчику показанных сцен `VisibleScenes`. Первая показанная сцена вызывает `dispatchVisible`, последняя скрытая — `dispatchHidden`. Счётчик лежит во внутренней ViewModel той же записи навигации.
**Стек:** Kotlin Multiplatform, Compose, lifecycle-viewmodel-compose; тесты — Kotest, KotestKit, MockK, `runComposeUiTest`.

---

## Ограничения
- Не трогать: `strata-screen/src/commonMain/kotlin/io/github/nakulov/strata/screen/viewmodel/StrataViewModel.kt` — ViewModel не должна знать о сценах, обещание `dispatchVisible` / `dispatchHidden` не меняется
- Не трогать: `strata-screen/src/commonMain/kotlin/io/github/nakulov/strata/screen/visibility/VisibilityTracker.kt` — он верно считает видимость одной сцены
- Не трогать: `strata-screen/src/commonMain/kotlin/io/github/nakulov/strata/screen/host/ResultEffect.kt` — его `isVisible` свой у каждой сцены
- Не трогать: `StrataActivity` и `ActivityConnection.kt` — у Activity одна сцена
- Не трогать: `strata-screen-test/src/commonMain/kotlin/io/github/nakulov/strata/screen/test/ScreenTestScope.kt` — тест экрана вызывает ViewModel напрямую
- Публичный API модуля не меняется: новые классы — `internal`
- Существующие сценарии `StrataScreenSpec` — без правок

## Обзор
- Что реализуется: счётчик показанных сцен экрана в общей части хостов `StrataScreen` и `StrataContainerScreen`.
- Какую проблему решает, что даёт: при переходе внутри контейнера его недолго рисуют две сцены с одной ViewModel. Новая сообщает «видна» — повтор отсекается; затем старая сообщает «скрыта», и ViewModel получает `onHidden`, хотя контейнер на экране. Работа, остановленная в `onHidden`, не возобновляется.
- Как встраивается: `VisibilityEffect` остаётся прежним, меняется только то, кому `rememberConnectedViewModel` передаёт его сигналы.
- Критерии цели:
  - смена вкладки: `onCreate`, `onVisible`, без `onHidden` до ухода контейнера;
  - открытие и закрытие экрана внутри вкладки: то же;
  - тесты на оба случая падают до исправления и проходят после;
  - у двух экранов с разными ViewModel в одной записи видимость своя у каждого;
  - у обычного `StrataScreen` поведение прежнее.

## Контекст
- Задействованные файлы:
  - `strata-screen/src/commonMain/kotlin/io/github/nakulov/strata/screen/host/RememberConnectedViewModel.kt` — общая часть хостов
  - `strata-screen/src/commonMain/kotlin/io/github/nakulov/strata/screen/host/SavedStateHolder.kt` — образец внутренней ViewModel записи
  - `strata-screen/src/desktopTest/kotlin/io/github/nakulov/strata/screen/host/StrataContainerScreenSpec.kt:66-67` — исключение `onHidden` со ссылкой на #164
- Паттерны: внутренняя ViewModel рядом с ViewModel экрана — `SavedStateHolder.kt`.
- Зависимости: пакет `host` уже зависит от `visibility`, обратной зависимости нет и не появляется.
- Расхождение с образцом: `strata-screen/src/commonTest/kotlin/io/github/nakulov/strata/screen/visibility/VisibilityTrackerSpec.kt` лежит в `commonTest` и нарушает KT-NAME-12, новую спеку пишем по банку — в `desktopTest`.
- Код плана проверен на копии репозитория (коммит be719f2): до исправления падают ровно два случая `StrataContainerScreenSpec`, после — `./gradlew check` зелёный.

## Структура файлов
Счётчик сцен:
- Создать: `strata-screen/src/commonMain/kotlin/io/github/nakulov/strata/screen/visibility/VisibleScenes.kt` — сводит показ нескольких сцен к видимости экрана; вход: `show()`, `hide(reason: VisibilityReason)`
- Создать: `strata-screen/src/desktopTest/kotlin/io/github/nakulov/strata/screen/visibility/VisibleScenesSpec.kt` — одна сцена, две внахлёст, повторный показ, лишнее скрытие

Подключение в хосте:
- Создать: `strata-screen/src/commonMain/kotlin/io/github/nakulov/strata/screen/host/VisibleScenesHolder.kt` — хранит счётчик в записи навигации; вход: `scenes: VisibleScenes`
- Изменить: `strata-screen/src/commonMain/kotlin/io/github/nakulov/strata/screen/host/RememberConnectedViewModel.kt:50-60` — видимость идёт через счётчик
- Изменить: `strata-screen/src/desktopTest/kotlin/io/github/nakulov/strata/screen/host/StrataContainerScreenSpec.kt:64-87` — смена вкладки без исключения `onHidden`, новый случай перехода внутри вкладки
- Изменить: `strata-screen/src/desktopTest/kotlin/io/github/nakulov/strata/screen/host/StrataContainerScreenSpecData.kt:26,42` — экран `Next` в контейнере
- Изменить: `strata-screen/src/desktopTest/kotlin/io/github/nakulov/strata/screen/host/StrataScreenSpec.kt:240` — случай двух экранов в одной записи
- Изменить: `strata-screen/src/desktopTest/kotlin/io/github/nakulov/strata/screen/host/StrataScreenSpecData.kt:64` — держатель с двумя экранами

Документация:
- Изменить: `strata-screen/README.md:50-52` — видимость контейнера при переходах внутри него

## Прогресс
- `[x]` — сразу после завершения; ➕ — новая задача (только с согласия пользователя); ⚠️ — проблема или блокер.
- Отклонение от объёма — обнови план. Всё — не молча: сообщай пользователю.
- План синхронен с фактической работой.

## Обзор решения
- Подходы: из груминга — счётчик показанных сцен в общей части хостов.
- Решения:
  - счётчик — в хосте: две сцены появляются из-за хоста, он их и сводит;
  - счётчик — во внутренней ViewModel записи: сцены одной записи получают один экземпляр, поворот его не обнуляет;
  - ключ внутренней ViewModel — с классом ViewModel экрана: с общим ключом второй экран записи не получает `onVisible` (проверено опытом);
  - лишнее «скрыта» — `check`: это ошибка библиотеки, а не приложения.
- Как вписывается в систему: порядок `onCreate` → `onVisible` сохраняется, `rememberConnectedRouter` по-прежнему вызывается до `VisibilityEffect`.
- Обратная совместимость: нужна — API прежний, у экрана с одной сценой последовательность вызовов та же.
- Известное допущение: `VisibilityTracker` сообщает показ на каждый `ON_START` видимого экрана. `LifecycleRegistry` не присылает `ON_START` дважды без `ON_STOP`, поэтому счётчик не завышается.
- Отклонено: счётчик в `StrataViewModel` вместо флага — ViewModel узнаёт о сценах, меняется обещание «повторный вызов подряд ничего не делает», а лишний `visible()` в тесте экрана съедает следующий `hidden()`.

## Технические детали
- Структуры данных и изменения: `VisibleScenes.count` — число показанных сцен; в `SavedStateHandle` не сохраняется, после убийства процесса начинается с нуля вместе с ViewModel.
- Параметры и форматы: ключ — `strata.visible.scenes.<полное имя класса ViewModel>`.
- Поток обработки: 0 → 1 — `dispatchVisible()`; 1 → 0 — `dispatchHidden(reason)` с причиной последней сцены; между ними ViewModel ничего не получает.

## Состав работ
**Шаги реализации** (в этой кодовой базе):
- PR 1: контейнер остаётся видимым при переходах внутри него
  - [x] Задача 1: счётчик показанных сцен
  - [x] Задача 2: хост сообщает о видимости через счётчик
  - [x] Задача 3: README о видимости контейнера
  - [ ] Приёмка

**После завершения** (внешнее, без чекбоксов):
- ручная проверка жеста «назад» на Android — раздел «После завершения» в конце плана

## PR 1: контейнер остаётся видимым при переходах внутри него
**Объём:** `strata-screen/` — счётчик, хост, спеки, README; ≈ 9 файлов

### Задача 1: счётчик показанных сцен
- Создать: `strata-screen/src/commonMain/kotlin/io/github/nakulov/strata/screen/visibility/VisibleScenes.kt` — сводит показ нескольких сцен к видимости экрана
- Создать: `strata-screen/src/desktopTest/kotlin/io/github/nakulov/strata/screen/visibility/VisibleScenesSpec.kt` — переходы счётчика

- [x] 1. Тест: одна сцена, две внахлёст, скрытие обеих, повторный показ, скрытие без показа

`VisibleScenesSpec.kt`:
```kotlin
package io.github.nakulov.strata.screen.visibility

import io.github.nakulov.kotestkit.shouldThrowWithMessageTest
import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.strata.screen.viewmodel.VisibilityReason
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.mockk.confirmVerified
import io.mockk.mockk
import io.mockk.verifySequence

class VisibleScenesSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    val visibleAction = mockk<() -> Unit>(relaxed = true)
    val hiddenConsumer = mockk<(VisibilityReason) -> Unit>(relaxed = true)
    val scenes = VisibleScenes(visibleAction, hiddenConsumer)

    given(name = "одна сцена показана и скрыта") {
        `when` {
            scenes.show()
            scenes.hide(VisibilityReason.AppForeground)
            then {
                verifySequence {
                    visibleAction()
                    hiddenConsumer(VisibilityReason.AppForeground)
                }
            }
        }
    }
    given(name = "новая сцена показана раньше, чем скрыта старая") {
        `when` {
            scenes.show()
            scenes.show()
            scenes.hide(VisibilityReason.Navigation)
            then {
                verifySequence { visibleAction() }
                confirmVerified(hiddenConsumer)
            }
        }
    }
    given(name = "обе сцены скрыты во время перехода") {
        `when` {
            scenes.show()
            scenes.show()
            scenes.hide(VisibilityReason.Navigation)
            scenes.hide(VisibilityReason.AppForeground)
            then {
                // Причина — последней сцены: экран скрыла она.
                verifySequence {
                    visibleAction()
                    hiddenConsumer(VisibilityReason.AppForeground)
                }
            }
        }
    }
    given(name = "сцена показана снова после скрытия") {
        `when` {
            scenes.show()
            scenes.hide(VisibilityReason.Navigation)
            scenes.show()
            then {
                verifySequence {
                    visibleAction()
                    hiddenConsumer(VisibilityReason.Navigation)
                    visibleAction()
                }
            }
        }
    }
    shouldThrowWithMessageTest<IllegalStateException>(message = "Скрыта сцена, которую не показывали") {
        scenes.hide(VisibilityReason.Navigation)
    }
})
```

- [x] 2. Минимальный код: счётчик

`VisibleScenes.kt`:
```kotlin
package io.github.nakulov.strata.screen.visibility

import io.github.nakulov.strata.screen.viewmodel.VisibilityReason

// При переходе внутри контейнера его экран недолго рисуют две сцены, а ViewModel у них одна: новая показана раньше,
// чем скрыта старая. Для ViewModel экран виден, пока показана хотя бы одна сцена.
internal class VisibleScenes(
    private val visibleAction: () -> Unit,
    private val hiddenConsumer: (VisibilityReason) -> Unit,
) {

    private var count = 0

    fun show() {
        count++
        if (count == 1) {
            visibleAction()
        }
    }

    fun hide(reason: VisibilityReason) {
        check(count > 0) { "Скрыта сцена, которую не показывали" }
        count--
        if (count == 0) {
            hiddenConsumer(reason)
        }
    }
}
```

- [x] 3. Запустить `./gradlew :strata-screen:desktopTest --tests '*VisibleScenesSpec*'` — `BUILD SUCCESSFUL`
- [x] 4. Запустить `./gradlew :strata-screen:check` — `BUILD SUCCESSFUL`
- [x] 5. Коммит — тест и код вместе

### Задача 2: хост сообщает о видимости через счётчик
- Изменить: `strata-screen/src/desktopTest/kotlin/io/github/nakulov/strata/screen/host/StrataContainerScreenSpec.kt:64-87` — смена вкладки и переход внутри вкладки
- Изменить: `strata-screen/src/desktopTest/kotlin/io/github/nakulov/strata/screen/host/StrataContainerScreenSpecData.kt:26,42` — экран `Next`
- Изменить: `strata-screen/src/desktopTest/kotlin/io/github/nakulov/strata/screen/host/StrataScreenSpec.kt:240` — два экрана в одной записи
- Изменить: `strata-screen/src/desktopTest/kotlin/io/github/nakulov/strata/screen/host/StrataScreenSpecData.kt:64` — `makeTwoScreensHolder`
- Создать: `strata-screen/src/commonMain/kotlin/io/github/nakulov/strata/screen/host/VisibleScenesHolder.kt` — хранит счётчик в записи навигации
- Изменить: `strata-screen/src/commonMain/kotlin/io/github/nakulov/strata/screen/host/RememberConnectedViewModel.kt:21-22,50-60,69` — видимость через счётчик

- [x] 1. Падающий тест: смена вкладки, открытие и закрытие экрана внутри вкладки; вместе с ними — случай двух экранов в одной записи

`StrataContainerScreenSpec.kt` — убрать импорт `io.mockk.excludeRecords`. Случай «вкладку сменили мимо фичи, затем пришло событие View» заменить целиком и после него добавить новый:
```kotlin
    given(name = "вкладку сменили мимо фичи, затем пришло событие View") {
        val holder = makeContainerHolder(events, navigationLogger)
        `when` {
            runComposeUiTest {
                setTestHost(holder, logger, isShown)
                waitForIdle()
                holder.execute(NavigationCommand.SelectTab(tab = ScreenTestRoute.SecondTab))
                waitForIdle()
                onNodeWithText(CONTAINER_SECOND_SHOWN).assertExists()
                onNodeWithText(SCREEN_SHOW_LABEL).performClick()
                waitForIdle()
                isShown.value = false
                waitForIdle()
            }
            then {
                // onCreate один: смена вкладки ViewModel контейнера не пересоздаёт. onHidden один — снятие хоста:
                // при смене вкладки контейнер остаётся на экране.
                verifySequence {
                    events.onCreate(count = CONTAINER_COUNT)
                    events.onVisible(VisibilityReason.Navigation)
                    events.onEvent(ScreenTestNews.Shown(count = CONTAINER_COUNT))
                    events.onHidden(VisibilityReason.Navigation)
                }
            }
        }
    }

    given(name = "экран внутри вкладки открыт и закрыт") {
        val holder = makeContainerHolder(events, navigationLogger)
        `when` {
            runComposeUiTest {
                setTestHost(holder, logger, isShown)
                waitForIdle()
                holder.execute(NavigationCommand.OnChild(NavigationCommand.Push(route = ScreenTestRoute.Next)))
                waitForIdle()
                onNodeWithText(CONTAINER_NEXT_TITLE).assertExists()
                onNodeWithText(CONTAINER_HOME_SHOWN).assertExists()
                holder.back()
                waitForIdle()
                onNodeWithText(CONTAINER_NEXT_TITLE).assertDoesNotExist()
                isShown.value = false
                waitForIdle()
            }
            then {
                // Контейнер на экране всё время: onHidden — только снятие хоста.
                verifySequence {
                    events.onCreate(count = CONTAINER_COUNT)
                    events.onVisible(VisibilityReason.Navigation)
                    events.onHidden(VisibilityReason.Navigation)
                }
            }
        }
    }
```

`StrataContainerScreenSpecData.kt` — константа после `CONTAINER_SECOND_TITLE`:
```kotlin
const val CONTAINER_NEXT_TITLE = "Экран: Next"
```
и экран в `makeContainerHolder`, между `SecondTab` и `makePicker()`:
```kotlin
                screen<ScreenTestRoute.Next, ScreenTestResult> { _ -> BasicText(text = CONTAINER_NEXT_TITLE) },
```

`StrataScreenSpec.kt` — перед случаем «хранилище записи с фичами экрана»:
```kotlin
    given(name = "два экрана с разными ViewModel в одной записи") {
        val feature = ScreenTestFeature(initialCount = SCREEN_INITIAL_COUNT)
        val holder = makeTwoScreensHolder(
            NoNavigationScreen(feature, nextCount = SCREEN_RESULT_COUNT),
            makeTestScreen(events),
            navigationLogger,
        )
        `when` {
            runComposeUiTest {
                setTestHost(holder, logger, isShown)
                waitForIdle()
                isShown.value = false
                waitForIdle()
            }
            then {
                // Показ соседнего экрана не заменяет показ этого: видимость у каждой ViewModel своя.
                verifySequence {
                    events.onCreate(count = SCREEN_INITIAL_COUNT)
                    events.onVisible(VisibilityReason.Navigation)
                    events.onHidden(VisibilityReason.Navigation)
                }
            }
        }
    }
```

`StrataScreenSpecData.kt` — перед `makeSavedTestScreen`:
```kotlin
fun makeTwoScreensHolder(
    firstScreen: NoNavigationScreen,
    secondScreen: TestScreen,
    navigationLogger: StrataNavigationLogger,
): NavigationHolder {
    return testNavigationHolder(
        makeScreens {
            firstScreen.Content()
            secondScreen.Content()
        },
        ScreenTestRoute.Home,
        navigationLogger,
    )
}
```

- [x] 2. Запустить `./gradlew :strata-screen:desktopTest --tests '*StrataContainerScreenSpec*' --tests '*StrataScreenSpec*'` — падают ровно два случая `StrataContainerScreenSpec`:
  - «вкладку сменили…»: `calls are not exactly matching verification sequence` — `onHidden(Navigation)` пришёл раньше `onEvent`;
  - «экран внутри вкладки…»: `number of calls happened not matching exact number of verification sequence` — лишние `onHidden`, `onVisible`.

  Случай двух экранов зелёный и до исправления: он ловит общий на запись счётчик.

- [x] 3. Минимальный код: счётчик во внутренней ViewModel и его подключение

`VisibleScenesHolder.kt`:
```kotlin
package io.github.nakulov.strata.screen.host

import androidx.lifecycle.ViewModel
import io.github.nakulov.strata.screen.visibility.VisibleScenes

// Счётчик сцен живёт столько же, сколько ViewModel экрана: сцены одной записи берут общий счётчик, а поворот его
// не обнуляет.
internal class VisibleScenesHolder(
    val scenes: VisibleScenes,
) : ViewModel()
```

`RememberConnectedViewModel.kt` — импорт после `VisibilityEffect` и константа перед комментарием «Общая часть хостов»:
```kotlin
import io.github.nakulov.strata.screen.visibility.VisibilityEffect
import io.github.nakulov.strata.screen.visibility.VisibleScenes
import kotlin.reflect.KClass

private const val VISIBLE_SCENES_KEY_PREFIX = "strata.visible.scenes."
```
в `rememberConnectedViewModel` строки от `val router` до конца `VisibilityEffect(…)`:
```kotlin
    val router = rememberConnectedRouter(screenViewModel, routerFunction)
    val scenes = getVisibleScenes(viewModelClass, screenViewModel)
    var isVisible by remember { mutableStateOf(value = false) }
    VisibilityEffect(
        visibleAction = {
            scenes.show()
            isVisible = true
        },
        hiddenConsumer = { reason ->
            isVisible = false
            scenes.hide(reason)
        },
    )
```
и функция между `rememberConnectedViewModel` и комментарием к `rememberConnectedRouter`:
```kotlin
// Ключ — с классом ViewModel экрана: у экранов с разными ViewModel в одной записи счётчики свои.
@OptIn(StrataScreenHostApi::class)
@Composable
private fun getVisibleScenes(viewModelClass: KClass<*>, screenViewModel: StrataViewModel<*, *, *, *>): VisibleScenes {
    val holder = viewModel(key = VISIBLE_SCENES_KEY_PREFIX + viewModelClass.qualifiedName) {
        VisibleScenesHolder(
            VisibleScenes(
                visibleAction = { screenViewModel.dispatchVisible() },
                hiddenConsumer = { reason -> screenViewModel.dispatchHidden(reason) },
            ),
        )
    }
    return holder.scenes
}
```

- [x] 4. Запустить `./gradlew :strata-screen:desktopTest --tests '*StrataContainerScreenSpec*' --tests '*StrataScreenSpec*'` — `BUILD SUCCESSFUL`
- [x] 5. Запустить `./gradlew :strata-screen:check` — `BUILD SUCCESSFUL`
- [x] 6. Коммит — тест и код вместе

### Задача 3: README о видимости контейнера
- Изменить: `strata-screen/README.md:50-52` — абзац «Видимость»

Тест: не применим — текст документации; проверки языка — тоже.

- [x] 1. Заменить последнее предложение абзаца «Видимость»

Было:
```
`onVisible(A)`. Экран под диалогом виден — `onHidden` не получает.
```
Стало:
```
`onVisible(A)`. Экран под диалогом виден — `onHidden` не получает. Контейнер виден, пока он на экране: смена вкладки
и переходы внутри вкладки `onHidden` ему не присылают.
```

- [x] 2. Коммит

### Приёмка
- [ ] Запустить `./gradlew check` — `BUILD SUCCESSFUL`
- [ ] Что даёт этот PR — проверено: оба сценария `StrataContainerScreenSpec` зелёные, исключения `onHidden` в спеке нет
- [ ] Крайние случаи обработаны: скрытие обеих сцен во время перехода — один `onHidden`; скрытие без показа — ошибка; два экрана в одной записи — счётчики свои
- [ ] Критерии цели из «Обзора» — по пунктам
- [ ] Документация: `strata-screen/README.md` — абзац «Видимость»

## Открыто
- нет

## После завершения
- Ручная проверка на Android, сэмпл вкладок (`sample/tabs`). Для проверки временно, без коммита, добавить в `TabsViewModel` переопределения `onVisible` и `onHidden` с `println`:
  1. Открыть сэмпл вкладок — в логе один `onVisible`.
  2. Сменить вкладку — новых строк нет.
  3. Открыть экран внутри вкладки, начать жест «назад» с предпросмотром и отменить — новых строк нет.
  4. Повторить жест и завершить — новых строк нет, предыдущий экран вкладки на месте.
  5. Свернуть приложение — один `onHidden(AppForeground)`; вернуть — один `onVisible(AppForeground)`.
