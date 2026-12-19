# Выбор цвета — экран на Strata, действия без обработки — PassThroughHandler

**Цель:** перевести выбор цвета (`sample/picker`) на `StrataScreen` со своей фичей; обработчик «Effect — само действие» взять из `strata-core`, а не писать в каждом примере.
**Архитектура:** в `strata-core` появляется публичный `PassThroughHandler`, на него переходят 10 акторов примеров. `PickerInput` и `PickerResult` переезжают в `api/model/`. Выбор цвета собирается по `screen-layout.md`: фича отправляет News, Router закрывает диалог с результатом контракта.
**Стек:** Kotlin Multiplatform, Compose, kotlinx.coroutines, kotlinx.serialization, Kotest + KotestKit, mockk, Kover.

---

## Ограничения
- Не трогать: `sample/windows` — его меняет #168; замена его копии `PassThroughHandler` остаётся за #168.
- Не трогать: `strata-screen-test/…/SampleActor.kt`, `strata-screen/…/ScreenTestActor.kt` — тестовые фикстуры, в объём груминга не входят.
- Имена `color_picker`, `picker_picked`, `picker_cleared` в `@SerialName` не меняются — ими записано сохранённое дерево.
- Три сценария `PickerScreensSpec` не меняются; меняется только подготовка спеки: `StrataView` нужен `Dispatchers.Main`.
- Пороги покрытия не снижаются (KT-TEST-7).
<!-- Упёрся в ограничение — остановись, новый круг обсуждения с пользователем. -->

## Обзор
- Что реализуется: `PassThroughHandler` в `strata-core`; выбор цвета на `StrataScreen`.
- Какую проблему решает, что даёт: `PickerScreen` сам закрывается через `Navigator`, хотя это пример связи модулей; одинаковый `passThrough` скопирован по примерам.
- Как встраивается: `createPickerScreens()` и `createPickerContract()` остаются точками входа, приложения и палитра экран вызывают как раньше.
- Критерии цели:
  - в 10 акторах примеров нет локальных `passThrough` и `echo` и нет `flowOf(action)`;
  - выбор цвета закрывается через News фичи → `PickerRouter`, `LocalNavigator` в `sample/picker/src/commonMain` не используется;
  - `PickerInput` и `PickerResult` лежат в `api/model/`;
  - три сценария `PickerScreensSpec` проходят без изменения сценариев;
  - `./gradlew check` зелёный.

## Контекст
- Задействованные файлы: `strata-core/src/commonMain/kotlin/io/github/nakulov/strata/core/actor/Handler.kt:37` — база обработчика; `Actor.kt:95` — регистрация `handle(handler)`.
- Паттерны: диалог с результатом — `sample/counter/…/counter/picker/`; спека маршрута — `sample/tabs/…/page/router/PageRouteSpec.kt`.
- Зависимости: #168 файлы этой задачи не меняет.
- Подходы: из груминга — публичный класс `PassThroughHandler` в `strata-core`.

## Структура файлов
Карта пакетов `sample/picker`, пакет `io.github.nakulov.strata.sample.picker`:
- корень — точки входа модуля
- `main` — сборка экрана
- `main.feature.picker` — логика выбора цвета
- `main.feature.picker.model` — данные фичи
- `main.router` — навигация экрана
- `main.viewmodel` — связь фичи с View
- `main.view` — показ выбора
- `main.view.model` — данные View

Карта пакетов `sample/picker-api`, пакет `io.github.nakulov.strata.sample.picker.api`:
- корень — контракт открытия
- `model` — данные контракта
- Источник структуры: `docs/project/screen-layout.md`

PR 1 — 5 файлов:
- Создать: `strata-core/src/commonMain/kotlin/io/github/nakulov/strata/core/actor/PassThroughHandler.kt` — обработчик, который отдаёт само действие; вход: `PassThroughHandler<A : Action>()`
- Создать: `strata-core/src/commonTest/kotlin/io/github/nakulov/strata/core/actor/PassThroughHandlerSpec.kt` — тест обработчика
- Изменить: `strata-core/api/android/strata-core.api`, `strata-core/api/desktop/strata-core.api` — дампы API (порождённые)
- Изменить: `strata-core/README.md:56` — готовый обработчик

PR 2 — 15 файлов:
- Изменить: `CounterActor.kt`, `CounterPickerActor.kt`, `PaletteActor.kt`, `SheetActor.kt`, `WizardActor.kt`, `PaymentActor.kt`, `NoteActor.kt`, `PageActor.kt`, `TabsActor.kt`, `SessionActor.kt` — регистрация через `PassThroughHandler` (полные пути — в задачах 2 и 3)
- Изменить: `sample/{counter,palette,sheet,wizard,payment}/build.gradle.kts` — порог покрытия по замеру

PR 3 — 8 файлов, перенос 5 файлов не считается:
- Перенести: `PickerInput.kt`, `PickerResult.kt`, `PickerInputSpec.kt`, `PickerResultSpec.kt`, `PickerResultSpecData.kt` — в `api/model/`
- Изменить: `PickerContract.kt` и импорты в `sample/picker` (4 файла) и `sample/palette` (3 файла)

PR 4 — 20 файлов; перенос `PickerRoute.kt` и удаление старого `PickerScreen.kt` не считаются:
- Создать: `main/PickerScreen.kt` — сборка экрана; вход: `PickerScreen(selected: String?)`
- Создать: `main/feature/picker/PickerFeature.kt` — логика выбора; вход: `PickerFeature(selected: String?)`
- Создать: `main/feature/picker/PickerActor.kt` — обработка действий
- Создать: `main/feature/picker/model/PickerAction.kt`, `PickerState.kt` — данные фичи
- Создать: `main/router/PickerNavigation.kt`, `PickerRouter.kt` — закрытие с результатом
- Перенести: `PickerRoute.kt` → `main/router/`
- Создать: `main/viewmodel/PickerViewModel.kt` — связь фичи с View
- Создать: `main/view/PickerView.kt`, `PickerActions.kt`, `main/view/model/PickerViewState.kt` — показ
- Создать: `PickerFeatureSpec.kt`, `PickerRouterSpec.kt`, `PickerRouteSpec.kt`, `PickerRouteSpecData.kt`, `resources/picker/route.json` — тесты
- Изменить: `CreatePickerContract.kt`, `PickerScreens.kt`, `PickerScreensSpec.kt`, `build.gradle.kts`
- Удалить: `PickerScreen.kt` в корне пакета

## Прогресс
- `[x]` — сразу после завершения; ➕ — новая задача (только с согласия пользователя); ⚠️ — проблема или блокер.
- Отклонение от объёма — обнови план. Всё — не молча: сообщай пользователю.
- План синхронен с фактической работой.

## Обзор решения
- Подход и архитектура: `PassThroughHandler<A : Action> : Handler<A, Any?, A>(Strategy.Sequential)`; `STATE` у `Handler` — `in`, `EFFECT` — `out`, поэтому один класс подходит любой фиче, где Effect — само действие.
- Решения:
  - класс, а не функция в `Actor`, — `A` должен быть и `ACTION`, и `EFFECT`, а два ограничения с параметром типа Kotlin не разрешает;
  - `onError` — `null`: ошибка не ожидалась, приложение падает, а не прячет её;
  - список цветов — в состоянии фичи: что предложить, решает логика, а не View;
  - `PickerResult` знает только Router: фича не зависит от `picker-api`;
  - `Saver` не нужен: `selected` приходит из восстановленного маршрута.
- Как вписывается в систему: палитра открывает выбор через `PickerContract`, как раньше.
- Обратная совместимость: формат сохранённого дерева не меняется; пакет `PickerInput` и `PickerResult` меняется — это пример, внешних потребителей нет.
- Запасной: нет — вариант выбран на груминге, остальные отклонены.
- Отклонено: `on` с `errorFunction` в одну строку — порог 100 сходится из-за форматирования, а не из-за тестов.
- Отклонено: свой `PassThroughHandler` в `sample/picker` — копия класса из `sample/windows`.
- Отклонено: `PassThroughHandler` отдельной задачей — решение пользователя: делаем в этой.

## Технические детали
- Поток выбора: `pick(color)` → `PickerAction.Pick` → `PassThroughHandler` → `PickerNavigation.Picked` → `PickerRouter` → `Pop(PickerResult.Picked)`. Сброс — так же через `Clear` и `Cleared`.
- Esc, «назад» и касание вне диалога — навигация, мимо фичи, без результата.
- Быстрый двойной тап: второй `Pop` отбрасывает навигация, своей защиты в экране нет.

## Состав работ
**Шаги реализации** (в этой кодовой базе):
- PR 1: готовый обработчик `PassThroughHandler` в `strata-core`
  - [x] Задача 1: `PassThroughHandler`
  - [x] Приёмка
- PR 2: акторы примеров без своих копий обработчика
  - [x] Задача 2: акторы модулей с порогом ниже 100
  - [x] Задача 3: акторы `tabs` и `app-android`
  - [x] Приёмка
- PR 3: данные контракта выбора цвета в `api/model/`
  - [x] Задача 4: перенос `PickerInput` и `PickerResult`
  - [x] Приёмка
- PR 4: выбор цвета на `StrataScreen`
  - [ ] Задача 5: фича выбора
  - [ ] Задача 6: маршрут в `main/router/`
  - [ ] Задача 7: Router выбора
  - [ ] Задача 8: экран на `StrataScreen`
  - [ ] Приёмка

**После завершения** (внешнее, без чекбоксов):
- ручная проверка на Android и десктопе

## PR 1: готовый обработчик `PassThroughHandler` в `strata-core`
**Объём:** класс, спека, два дампа API, README; 5 файлов

### Задача 1: `PassThroughHandler`
- Создать: `strata-core/src/commonMain/kotlin/io/github/nakulov/strata/core/actor/PassThroughHandler.kt` — обработчик, который отдаёт само действие
- Создать: `strata-core/src/commonTest/kotlin/io/github/nakulov/strata/core/actor/PassThroughHandlerSpec.kt` — тест обработчика
- Изменить: `strata-core/api/android/strata-core.api`, `strata-core/api/desktop/strata-core.api`
- Изменить: `strata-core/README.md:56` — абзац о готовом обработчике перед этим заголовком

- [x] 1. Тест: `handle` отдаёт то же действие, `onError` — `null`

Файл `strata-core/src/commonTest/kotlin/io/github/nakulov/strata/core/actor/PassThroughHandlerSpec.kt`:
```kotlin
package io.github.nakulov.strata.core.actor

import io.github.nakulov.kotestkit.TestOptions
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.strata.core.fixture.FIRST_ID
import io.github.nakulov.strata.core.fixture.INITIAL_STATE
import io.github.nakulov.strata.core.fixture.TestAction
import io.kotest.core.spec.style.BehaviorSpec
import kotlinx.coroutines.flow.toList

class PassThroughHandlerSpec : BehaviorSpec({
    val handler = PassThroughHandler<TestAction.Load>()

    shouldReturnTest(
        expected = listOf(TestAction.Load(id = FIRST_ID)),
        options = TestOptions(name = "handle отдаёт само действие"),
    ) {
        handler.handle(TestAction.Load(id = FIRST_ID), INITIAL_STATE)
            .toList()
    }

    shouldReturnTest(expected = null, options = TestOptions(name = "onError не прячет ошибку")) {
        handler.onError(TestAction.Load(id = FIRST_ID), IllegalStateException(FAIL_MESSAGE))
    }
})
```

- [x] 2. Минимальный код: класс с KDoc (KDOC-1…4) и абзац в README

Файл `strata-core/src/commonMain/kotlin/io/github/nakulov/strata/core/actor/PassThroughHandler.kt`:
```kotlin
package io.github.nakulov.strata.core.actor

import io.github.nakulov.strata.core.action.Action
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

/**
 * Готовый обработчик, который отдаёт в Effect само действие.
 *
 * ### Когда
 * Действию не нужны запросы и таймеры: состояние по нему меняет Reducer, а News отправляет Processor. Подходит, только
 * когда тип Effect фичи включает само действие. Для остальных случаев есть свой [Handler].
 *
 * ### Как работает
 * На каждое действие приходит ровно один Effect. Действия обрабатываются по очереди. Ошибка здесь не ожидается, поэтому
 * она не превращается в Effect, а роняет приложение.
 *
 * ### Пример
 * ```
 * class FilterActor : Actor<FilterAction, FilterState, FilterAction>() {
 *
 *     init {
 *         handle<FilterAction.Select>(PassThroughHandler())
 *         handle<FilterAction.Reset>(PassThroughHandler())
 *     }
 * }
 * ```
 *
 * @param A тип действия, он же тип Effect
 */
public class PassThroughHandler<A : Action> : Handler<A, Any?, A>(Strategy.Sequential) {

    override fun handle(action: A, state: Any?): Flow<A> {
        return flowOf(action)
    }

    override fun onError(action: A, error: Throwable): A? {
        return null
    }
}
```

Заменить в `strata-core/README.md`:
```text
## Соглашение: наследник только передаёт части
```
на:
```text
Действию не нужны запросы и таймеры, а Effect — само действие, — обработчик готовый:
`handle<FilterAction.Select>(PassThroughHandler())`.

## Соглашение: наследник только передаёт части
```

- [x] 3. Запустить `./gradlew :strata-core:updateLegacyAbi` — `BUILD SUCCESSFUL`, в обоих дампах появился `PassThroughHandler`
- [x] 4. Запустить `./gradlew :strata-core:desktopTest --tests '*PassThroughHandlerSpec*'` — `BUILD SUCCESSFUL`
- [x] 5. Запустить `./gradlew :strata-core:check` — `BUILD SUCCESSFUL`
- [x] 6. Коммит — тест, код, дампы и README вместе

### Приёмка
- [x] Запустить `./gradlew check` — `BUILD SUCCESSFUL`
- [x] Что даёт этот PR — проверено: обработчик доступен из `strata-core`
- [x] Крайние случаи обработаны: состояние `null` допустимо (`Any?`)

## PR 2: акторы примеров без своих копий обработчика
**Объём:** 10 акторов, 5 порогов покрытия; 15 файлов

### Задача 2: акторы модулей с порогом ниже 100
- Изменить: акторы `counter` (2), `palette`, `sheet`, `wizard`, `payment` — обработчик из `strata-core`
- Изменить: `build.gradle.kts` тех же пяти модулей — порог по замеру
- Тест: новых нет — поведение не меняется, его проверяют прежние спеки фич

- [x] 1. Запустить `./gradlew :sample:counter:check :sample:palette:check :sample:sheet:check :sample:wizard:check :sample:payment:check` до правки — `BUILD SUCCESSFUL`
- [x] 2. Код акторов

Файл `sample/counter/src/commonMain/kotlin/io/github/nakulov/strata/sample/counter/main/feature/counter/CounterActor.kt`:
```kotlin
package io.github.nakulov.strata.sample.counter.main.feature.counter

import io.github.nakulov.strata.core.actor.Actor
import io.github.nakulov.strata.core.actor.PassThroughHandler
import io.github.nakulov.strata.sample.counter.main.feature.counter.model.CounterAction
import io.github.nakulov.strata.sample.counter.main.feature.counter.model.CounterState

// Демо без загрузки: Effect — само действие.
internal class CounterActor : Actor<CounterAction, CounterState, CounterAction>() {

    init {
        handle<CounterAction.Increment>(PassThroughHandler())
        handle<CounterAction.Pick>(PassThroughHandler())
        handle<CounterAction.Record>(PassThroughHandler())
        handle<CounterAction.Save>(PassThroughHandler())
        handle<CounterAction.OpenPicker>(PassThroughHandler())
    }
}
```

Файл `sample/counter/src/commonMain/kotlin/io/github/nakulov/strata/sample/counter/picker/feature/picker/CounterPickerActor.kt`:
```kotlin
package io.github.nakulov.strata.sample.counter.picker.feature.picker

import io.github.nakulov.strata.core.actor.Actor
import io.github.nakulov.strata.core.actor.PassThroughHandler
import io.github.nakulov.strata.sample.counter.picker.feature.picker.model.CounterPickerAction
import io.github.nakulov.strata.sample.counter.picker.feature.picker.model.CounterPickerState

// Демо без загрузки: Effect — само действие.
internal class CounterPickerActor : Actor<CounterPickerAction, CounterPickerState, CounterPickerAction>() {

    init {
        handle<CounterPickerAction.Pick>(PassThroughHandler())
    }
}
```

Файл `sample/palette/src/commonMain/kotlin/io/github/nakulov/strata/sample/palette/main/feature/palette/PaletteActor.kt`:
```kotlin
package io.github.nakulov.strata.sample.palette.main.feature.palette

import io.github.nakulov.strata.core.actor.Actor
import io.github.nakulov.strata.core.actor.PassThroughHandler
import io.github.nakulov.strata.sample.palette.main.feature.palette.model.PaletteAction
import io.github.nakulov.strata.sample.palette.main.feature.palette.model.PaletteState

// Пример без загрузки: Effect — само действие.
internal class PaletteActor : Actor<PaletteAction, PaletteState, PaletteAction>() {

    init {
        handle<PaletteAction.OpenPicker>(PassThroughHandler())
        handle<PaletteAction.Select>(PassThroughHandler())
        handle<PaletteAction.Clear>(PassThroughHandler())
    }
}
```

Файл `sample/sheet/src/commonMain/kotlin/io/github/nakulov/strata/sample/sheet/counter/feature/sheet/SheetActor.kt`:
```kotlin
package io.github.nakulov.strata.sample.sheet.counter.feature.sheet

import io.github.nakulov.strata.core.actor.Actor
import io.github.nakulov.strata.core.actor.PassThroughHandler
import io.github.nakulov.strata.sample.sheet.counter.feature.sheet.model.SheetAction
import io.github.nakulov.strata.sample.sheet.counter.feature.sheet.model.SheetState

// Пример без загрузки: Effect — само действие.
internal class SheetActor : Actor<SheetAction, SheetState, SheetAction>() {

    init {
        handle<SheetAction.Increment>(PassThroughHandler())
        handle<SheetAction.Finish>(PassThroughHandler())
    }
}
```

Файл `sample/wizard/src/commonMain/kotlin/io/github/nakulov/strata/sample/wizard/shell/feature/wizard/WizardActor.kt`:
```kotlin
package io.github.nakulov.strata.sample.wizard.shell.feature.wizard

import io.github.nakulov.strata.core.actor.Actor
import io.github.nakulov.strata.core.actor.PassThroughHandler
import io.github.nakulov.strata.sample.wizard.shell.feature.wizard.model.WizardAction
import io.github.nakulov.strata.sample.wizard.shell.feature.wizard.model.WizardState

// Пример без загрузки: Effect — само действие.
internal class WizardActor : Actor<WizardAction, WizardState, WizardAction>() {

    init {
        handle<WizardAction.Mark>(PassThroughHandler())
        handle<WizardAction.Open>(PassThroughHandler())
        handle<WizardAction.Finish>(PassThroughHandler())
    }
}
```

Файл `sample/payment/src/commonMain/kotlin/io/github/nakulov/strata/sample/payment/main/feature/payment/PaymentActor.kt`:
```kotlin
package io.github.nakulov.strata.sample.payment.main.feature.payment

import io.github.nakulov.strata.core.actor.Actor
import io.github.nakulov.strata.core.actor.PassThroughHandler
import io.github.nakulov.strata.sample.payment.main.feature.payment.model.PaymentAction

// Демо без оплаты: Effect — само действие.
internal class PaymentActor : Actor<PaymentAction, Long, PaymentAction>() {

    init {
        handle<PaymentAction.Pay>(PassThroughHandler())
        handle<PaymentAction.Cancel>(PassThroughHandler())
    }
}
```

- [x] 3. Пороги покрытия. 100 — замер пробной сборки этого кода 2026-12-19: `koverVerify` прошёл у всех пяти модулей. Порог упал — остановись и найди непокрытую строку в `build/reports/kover/html`, не снижай его (KT-TEST-7)

Заменить в `sample/counter/build.gradle.kts`:
```kotlin
// Порог — замер (KT-TEST-7): поднимается, не снижается. Не покрыт errorFunction актора: действия без загрузки не падают.
standards {
    coverageMinBound = 98
}
```
на:
```kotlin
// Порог — замер (KT-TEST-7): поднимается, не снижается.
standards {
    coverageMinBound = 100
}
```

Заменить в `sample/palette/build.gradle.kts`:
```kotlin
// Порог — замер (KT-TEST-7): errorFunction актора не вызывается — у примера нет ошибок; поднимается, не снижается.
standards {
    coverageMinBound = 98
}
```
на:
```kotlin
// Порог — замер (KT-TEST-7): поднимается, не снижается.
standards {
    coverageMinBound = 100
}
```

Заменить в `sample/sheet/build.gradle.kts`:
```kotlin
    coverageMinBound = 98
```
на:
```kotlin
    coverageMinBound = 100
```

Заменить в `sample/wizard/build.gradle.kts`:
```kotlin
    coverageMinBound = 99
```
на:
```kotlin
    coverageMinBound = 100
```

Заменить в `sample/payment/build.gradle.kts`:
```kotlin
// Порог — замер (KT-TEST-7): поднимается, не снижается. Не покрыт errorFunction актора.
standards {
    coverageMinBound = 98
}
```
на:
```kotlin
// Порог — замер (KT-TEST-7): поднимается, не снижается.
standards {
    coverageMinBound = 100
}
```

- [x] 4. Запустить `./gradlew :sample:counter:check :sample:palette:check :sample:sheet:check :sample:wizard:check :sample:payment:check` — `BUILD SUCCESSFUL`
- [x] 5. Коммит — акторы и пороги вместе

### Задача 3: акторы `tabs` и `app-android`
- Изменить: `NoteActor.kt`, `PageActor.kt`, `TabsActor.kt`, `SessionActor.kt` — обработчик из `strata-core`
- Тест: новых нет — поведение не меняется; порог `tabs` уже 100, у `app-android` порога нет

- [x] 1. Запустить `./gradlew :sample:tabs:check :sample:app-android:check` до правки — `BUILD SUCCESSFUL`
- [x] 2. Код акторов

Файл `sample/tabs/src/commonMain/kotlin/io/github/nakulov/strata/sample/tabs/note/feature/note/NoteActor.kt`:
```kotlin
package io.github.nakulov.strata.sample.tabs.note.feature.note

import io.github.nakulov.strata.core.actor.Actor
import io.github.nakulov.strata.core.actor.PassThroughHandler
import io.github.nakulov.strata.sample.tabs.note.feature.note.model.NoteAction
import io.github.nakulov.strata.sample.tabs.note.feature.note.model.NoteState

// Пример без загрузки: Effect — само действие.
internal class NoteActor : Actor<NoteAction, NoteState, NoteAction>() {

    init {
        handle<NoteAction.Close>(PassThroughHandler())
    }
}
```

Файл `sample/tabs/src/commonMain/kotlin/io/github/nakulov/strata/sample/tabs/page/feature/page/PageActor.kt`:
```kotlin
package io.github.nakulov.strata.sample.tabs.page.feature.page

import io.github.nakulov.strata.core.actor.Actor
import io.github.nakulov.strata.core.actor.PassThroughHandler
import io.github.nakulov.strata.sample.tabs.page.feature.page.model.PageAction
import io.github.nakulov.strata.sample.tabs.page.feature.page.model.PageState

// Пример без загрузки: Effect — само действие.
internal class PageActor : Actor<PageAction, PageState, PageAction>() {

    init {
        handle<PageAction.Increment>(PassThroughHandler())
        handle<PageAction.OpenDeeper>(PassThroughHandler())
        handle<PageAction.OpenNote>(PassThroughHandler())
    }
}
```

Файл `sample/tabs/src/commonMain/kotlin/io/github/nakulov/strata/sample/tabs/shell/feature/tabs/TabsActor.kt`:
```kotlin
package io.github.nakulov.strata.sample.tabs.shell.feature.tabs

import io.github.nakulov.strata.core.actor.Actor
import io.github.nakulov.strata.core.actor.PassThroughHandler
import io.github.nakulov.strata.sample.tabs.shell.feature.tabs.model.TabsAction
import io.github.nakulov.strata.sample.tabs.shell.feature.tabs.model.TabsState

// Пример без загрузки: Effect — само действие.
internal class TabsActor : Actor<TabsAction, TabsState, TabsAction>() {

    init {
        handle<TabsAction.Select>(PassThroughHandler())
    }
}
```

Файл `sample/app-android/src/main/kotlin/io/github/nakulov/strata/sample/app/android/session/feature/session/SessionActor.kt`:
```kotlin
package io.github.nakulov.strata.sample.app.android.session.feature.session

import io.github.nakulov.strata.core.actor.Actor
import io.github.nakulov.strata.core.actor.PassThroughHandler
import io.github.nakulov.strata.sample.app.android.session.feature.session.model.SessionAction
import io.github.nakulov.strata.sample.app.android.session.feature.session.model.SessionState

// Демо без загрузки: Effect — само действие.
class SessionActor : Actor<SessionAction, SessionState, SessionAction>() {

    init {
        handle<SessionAction.SignIn>(PassThroughHandler())
        handle<SessionAction.SignOut>(PassThroughHandler())
        handle<SessionAction.ShowError>(PassThroughHandler())
        handle<SessionAction.DismissError>(PassThroughHandler())
        handle<SessionAction.Record>(PassThroughHandler())
        handle<SessionAction.Pay>(PassThroughHandler())
    }
}
```

- [x] 3. Запустить `./gradlew :sample:tabs:check :sample:app-android:check` — `BUILD SUCCESSFUL`
- [x] 4. Коммит — четыре актора

### Приёмка
- [x] Запустить `./gradlew check` — `BUILD SUCCESSFUL`
- [x] Запустить `! git grep -nE 'fun <reified A.*(passThrough|echo)\(|flowOf\(action\)' -- sample ':!sample/windows'` — пустой вывод, код выхода 0
- [x] Что даёт этот PR — проверено: локальных `passThrough` и `echo` в примерах нет

## PR 3: данные контракта выбора цвета в `api/model/`
**Объём:** перенос 5 файлов, импорты в 8 файлах

### Задача 4: перенос `PickerInput` и `PickerResult`
- Перенести из `…/sample/picker/api/` в `…/sample/picker/api/model/`: `PickerInput.kt`, `PickerResult.kt` (`sample/picker-api/src/commonMain`), `PickerInputSpec.kt`, `PickerResultSpec.kt`, `PickerResultSpecData.kt` (`sample/picker-api/src/desktopTest`)
- Изменить: импорты в 8 файлах
- Тест: новых нет — формат и вход проверяют перенесённые спеки; образцы `resources/picker/*.json` на месте

- [x] 1. Перенести пять файлов командой `git mv`, каждому — строка `package`

Перенести `sample/picker-api/src/commonMain/kotlin/io/github/nakulov/strata/sample/picker/api/PickerInput.kt` → `sample/picker-api/src/commonMain/kotlin/io/github/nakulov/strata/sample/picker/api/model/PickerInput.kt`
Перенести `sample/picker-api/src/commonMain/kotlin/io/github/nakulov/strata/sample/picker/api/PickerResult.kt` → `sample/picker-api/src/commonMain/kotlin/io/github/nakulov/strata/sample/picker/api/model/PickerResult.kt`
Перенести `sample/picker-api/src/desktopTest/kotlin/io/github/nakulov/strata/sample/picker/api/PickerInputSpec.kt` → `sample/picker-api/src/desktopTest/kotlin/io/github/nakulov/strata/sample/picker/api/model/PickerInputSpec.kt`
Перенести `sample/picker-api/src/desktopTest/kotlin/io/github/nakulov/strata/sample/picker/api/PickerResultSpec.kt` → `sample/picker-api/src/desktopTest/kotlin/io/github/nakulov/strata/sample/picker/api/model/PickerResultSpec.kt`
Перенести `sample/picker-api/src/desktopTest/kotlin/io/github/nakulov/strata/sample/picker/api/PickerResultSpecData.kt` → `sample/picker-api/src/desktopTest/kotlin/io/github/nakulov/strata/sample/picker/api/model/PickerResultSpecData.kt`

В каждом из пяти: `package io.github.nakulov.strata.sample.picker.api` → `package io.github.nakulov.strata.sample.picker.api.model`.

- [x] 2. Импорты

Заменить в `sample/picker-api/src/commonMain/kotlin/io/github/nakulov/strata/sample/picker/api/PickerContract.kt`:
```kotlin
import io.github.nakulov.strata.navigation.contract.ResultScreenContract
```
на:
```kotlin
import io.github.nakulov.strata.navigation.contract.ResultScreenContract
import io.github.nakulov.strata.sample.picker.api.model.PickerInput
import io.github.nakulov.strata.sample.picker.api.model.PickerResult
```

Заменить импорт `io.github.nakulov.strata.sample.picker.api.PickerInput` на `io.github.nakulov.strata.sample.picker.api.model.PickerInput`, а `io.github.nakulov.strata.sample.picker.api.PickerResult` на `io.github.nakulov.strata.sample.picker.api.model.PickerResult` — где они есть:
- `sample/picker/src/commonMain/kotlin/io/github/nakulov/strata/sample/picker/PickerScreens.kt:6` — `PickerResult`
- `sample/picker/src/commonMain/kotlin/io/github/nakulov/strata/sample/picker/PickerScreen.kt:15` — `PickerResult`
- `sample/picker/src/commonMain/kotlin/io/github/nakulov/strata/sample/picker/PickerRoute.kt:4` — `PickerResult`
- `sample/picker/src/desktopTest/kotlin/io/github/nakulov/strata/sample/picker/PickerHostTestScreen.kt:18` — `PickerInput`
- `sample/palette/src/commonMain/kotlin/io/github/nakulov/strata/sample/palette/main/router/PaletteRouter.kt:8` — `PickerInput`, `:9` — `PickerResult`
- `sample/palette/src/desktopTest/kotlin/io/github/nakulov/strata/sample/palette/main/router/PaletteRouterSpec.kt:9` — `PickerResult`
- `sample/palette/src/desktopTest/kotlin/io/github/nakulov/strata/sample/palette/main/router/PaletteRouterSpecData.kt:5` — `PickerInput`

- [x] 3. Запустить `./gradlew :sample:picker-api:check :sample:picker:check :sample:palette:check` — `BUILD SUCCESSFUL`
- [x] 4. Коммит — перенос и импорты вместе

### Приёмка
- [x] Запустить `./gradlew check` — `BUILD SUCCESSFUL`
- [x] Что даёт этот PR — проверено: в `api/` остался только `PickerContract`
- [x] Крайние случаи обработаны: `PickerResultSpec` подтверждает прежний JSON

## PR 4: выбор цвета на `StrataScreen`
**Объём:** 20 файлов — экран, его тесты, сборка модуля

### Задача 5: фича выбора
- Создать: `PickerAction.kt`, `PickerState.kt`, `PickerNavigation.kt`, `PickerActor.kt`, `PickerFeature.kt`
- Создать: `PickerFeatureSpec.kt` — начальное состояние и News
- Изменить: `sample/picker/build.gradle.kts:8` — зависимости экрана и тестов; `kotestkit.serialization` и `kotlinx.serialization.json` нужны задаче 6

- [ ] 1. Тест: текущий цвет — в начальном состоянии; выбор и сброс — News

Файл `sample/picker/src/desktopTest/kotlin/io/github/nakulov/strata/sample/picker/main/feature/picker/PickerFeatureSpec.kt`:
```kotlin
package io.github.nakulov.strata.sample.picker.main.feature.picker

import io.github.nakulov.kotestkit.TestOptions
import io.github.nakulov.kotestkit.case
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.kotestkit.withGivens
import io.github.nakulov.strata.core.accept
import io.github.nakulov.strata.core.test.test
import io.github.nakulov.strata.sample.picker.main.feature.picker.model.PickerAction
import io.github.nakulov.strata.sample.picker.main.feature.picker.model.PickerState
import io.github.nakulov.strata.sample.picker.main.router.PickerNavigation
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.mockk.justRun
import io.mockk.mockk
import io.mockk.verifySequence
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest

private const val RED_COLOR = "красный"
private const val GREEN_COLOR = "зелёный"

@OptIn(ExperimentalCoroutinesApi::class)
class PickerFeatureSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    val newsConsumer = mockk<(List<PickerNavigation>) -> Unit> {
        justRun { this@mockk(any()) }
    }
    val feature = PickerFeature(selected = RED_COLOR)

    shouldReturnTest(
        expected = PickerState(colors = listOf(RED_COLOR, GREEN_COLOR), selected = RED_COLOR),
        options = TestOptions(name = "текущий цвет — в начальном состоянии"),
    ) {
        feature.state.value
    }

    withGivens(
        nameFn = { case -> "действие: ${case.arg1}" },
        case(arg1 = PickerAction.Pick(color = GREEN_COLOR), arg2 = PickerNavigation.Picked(color = GREEN_COLOR)),
        case(arg1 = PickerAction.Clear, arg2 = PickerNavigation.Cleared),
    ) { action, navigation ->
        `when` {
            runTest {
                feature.test(this) { news ->
                    accept(action)
                    advanceUntilIdle()
                    newsConsumer(news)
                }
            }
            then {
                verifySequence { newsConsumer(listOf(navigation)) }
            }
        }
    }
})
```

- [ ] 2. Минимальный код: зависимости, данные, News, актор, фича

Заменить в `sample/picker/build.gradle.kts`:
```kotlin
            api(projects.sample.pickerApi)
            implementation(libs.compose.foundation)
```
на:
```kotlin
            api(projects.sample.pickerApi)
            implementation(projects.strataCore)
            implementation(projects.strataScreen)
            implementation(libs.compose.foundation)
```

Заменить в `sample/picker/build.gradle.kts`:
```kotlin
            implementation(projects.strataNavigationTest)
```
на:
```kotlin
            implementation(projects.strataCoreTest)
            implementation(projects.strataNavigationTest)
            implementation(libs.kotestkit.serialization)
            implementation(libs.kotlinx.coroutines.test)
            implementation(libs.kotlinx.serialization.json)
```

Файл `sample/picker/src/commonMain/kotlin/io/github/nakulov/strata/sample/picker/main/feature/picker/model/PickerAction.kt`:
```kotlin
package io.github.nakulov.strata.sample.picker.main.feature.picker.model

import io.github.nakulov.strata.core.action.Action
import io.github.nakulov.strata.core.action.Wish

internal sealed interface PickerAction : Action {

    data class Pick(
        val color: String,
    ) : PickerAction,
        Wish

    data object Clear : PickerAction, Wish
}
```

Файл `sample/picker/src/commonMain/kotlin/io/github/nakulov/strata/sample/picker/main/feature/picker/model/PickerState.kt`:
```kotlin
package io.github.nakulov.strata.sample.picker.main.feature.picker.model

// Не сохраняется: selected приходит из маршрута, colors задаёт фича.
internal data class PickerState(
    val colors: List<String>,
    val selected: String? = null,
)
```

Файл `sample/picker/src/commonMain/kotlin/io/github/nakulov/strata/sample/picker/main/router/PickerNavigation.kt`:
```kotlin
package io.github.nakulov.strata.sample.picker.main.router

import io.github.nakulov.strata.screen.news.NavigationNews

internal sealed interface PickerNavigation : NavigationNews {

    data class Picked(
        val color: String,
    ) : PickerNavigation

    data object Cleared : PickerNavigation
}
```

Файл `sample/picker/src/commonMain/kotlin/io/github/nakulov/strata/sample/picker/main/feature/picker/PickerActor.kt`:
```kotlin
package io.github.nakulov.strata.sample.picker.main.feature.picker

import io.github.nakulov.strata.core.actor.Actor
import io.github.nakulov.strata.core.actor.PassThroughHandler
import io.github.nakulov.strata.sample.picker.main.feature.picker.model.PickerAction
import io.github.nakulov.strata.sample.picker.main.feature.picker.model.PickerState

// Пример без загрузки: Effect — само действие.
internal class PickerActor : Actor<PickerAction, PickerState, PickerAction>() {

    init {
        handle<PickerAction.Pick>(PassThroughHandler())
        handle<PickerAction.Clear>(PassThroughHandler())
    }
}
```

Файл `sample/picker/src/commonMain/kotlin/io/github/nakulov/strata/sample/picker/main/feature/picker/PickerFeature.kt`:
```kotlin
package io.github.nakulov.strata.sample.picker.main.feature.picker

import io.github.nakulov.strata.core.Feature
import io.github.nakulov.strata.core.processor.Reaction
import io.github.nakulov.strata.sample.picker.main.feature.picker.model.PickerAction
import io.github.nakulov.strata.sample.picker.main.feature.picker.model.PickerState
import io.github.nakulov.strata.sample.picker.main.router.PickerNavigation

private val COLORS = listOf("красный", "зелёный")

// Фича выбора: предлагает цвета; выбор и сброс — News в Router. О результате контракта и диалоге фича не знает.
internal class PickerFeature(
    selected: String?,
) : Feature<PickerAction, PickerState, PickerAction, PickerNavigation>(
    initialState = PickerState(colors = COLORS, selected = selected),
    actor = PickerActor(),
    reducer = { state, _ -> state },
    postProcessor = { _, effect ->
        when (effect) {
            is PickerAction.Pick -> listOf(Reaction.Out(PickerNavigation.Picked(color = effect.color)))
            is PickerAction.Clear -> listOf(Reaction.Out(PickerNavigation.Cleared))
        }
    },
)
```

- [ ] 3. Запустить `./gradlew :sample:picker:desktopTest --tests '*PickerFeatureSpec*'` — `BUILD SUCCESSFUL`
- [ ] 4. Запустить `./gradlew :sample:picker:check` — `BUILD SUCCESSFUL`
- [ ] 5. Коммит — тест и код вместе

### Задача 6: маршрут в `main/router/`
- Перенести: `PickerRoute.kt` → `main/router/PickerRoute.kt`
- Изменить: `CreatePickerContract.kt:3`, `PickerScreens.kt:6` — импорт маршрута
- Создать: `PickerRouteSpec.kt`, `PickerRouteSpecData.kt`, `sample/picker/src/desktopTest/resources/picker/route.json` — имя и поле маршрута

- [ ] 1. Тест: маршрут в JSON — `color_picker` с полем `selected`

Файл `sample/picker/src/desktopTest/resources/picker/route.json`:
```json
{
  "type": "color_picker",
  "selected": "красный"
}
```

Файл `sample/picker/src/desktopTest/kotlin/io/github/nakulov/strata/sample/picker/main/router/PickerRouteSpecData.kt`:
```kotlin
package io.github.nakulov.strata.sample.picker.main.router

import io.github.nakulov.kotestkit.serialization.DefaultTestJson
import io.github.nakulov.strata.navigation.Route
import kotlinx.serialization.json.Json
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.polymorphic
import kotlinx.serialization.modules.subclass

const val PICKER_ROUTE_RESOURCE = "picker/route.json"

// Как в сохранённом дереве: маршрут — полиморфный Route, его имя — в поле type.
fun makePickerRouteJson(): Json {
    return Json(DefaultTestJson) {
        serializersModule = SerializersModule {
            polymorphic(Route::class) {
                subclass(PickerRoute::class)
            }
        }
    }
}

internal fun makeRedPickerRoute(): PickerRoute {
    return PickerRoute(selected = "красный")
}
```

Файл `sample/picker/src/desktopTest/kotlin/io/github/nakulov/strata/sample/picker/main/router/PickerRouteSpec.kt`:
```kotlin
package io.github.nakulov.strata.sample.picker.main.router

import io.github.nakulov.kotestkit.serialization.withJson
import io.github.nakulov.strata.navigation.Route
import io.kotest.core.spec.style.BehaviorSpec

class PickerRouteSpec : BehaviorSpec({
    // Маршрут попадает в сохранённое дерево: образец ловит смену имени и формата.
    withJson(json = makePickerRouteJson()) {
        shouldDecodeTest<Route>(resource = PICKER_ROUTE_RESOURCE, expected = makeRedPickerRoute())
        shouldEncodeTest<Route>(value = makeRedPickerRoute(), resource = PICKER_ROUTE_RESOURCE)
    }
})
```

- [ ] 2. Перенос командой `git mv`, строка `package` и импорты

Перенести `sample/picker/src/commonMain/kotlin/io/github/nakulov/strata/sample/picker/PickerRoute.kt` → `sample/picker/src/commonMain/kotlin/io/github/nakulov/strata/sample/picker/main/router/PickerRoute.kt`

В нём: `package io.github.nakulov.strata.sample.picker` → `package io.github.nakulov.strata.sample.picker.main.router`.

Заменить в `sample/picker/src/commonMain/kotlin/io/github/nakulov/strata/sample/picker/CreatePickerContract.kt`:
```kotlin
import io.github.nakulov.strata.sample.picker.api.PickerContract
```
на:
```kotlin
import io.github.nakulov.strata.sample.picker.api.PickerContract
import io.github.nakulov.strata.sample.picker.main.router.PickerRoute
```

Заменить в `sample/picker/src/commonMain/kotlin/io/github/nakulov/strata/sample/picker/PickerScreens.kt`:
```kotlin
import io.github.nakulov.strata.sample.picker.api.model.PickerResult
```
на:
```kotlin
import io.github.nakulov.strata.sample.picker.api.model.PickerResult
import io.github.nakulov.strata.sample.picker.main.router.PickerRoute
```

- [ ] 3. Запустить `./gradlew :sample:picker:desktopTest --tests '*PickerRouteSpec*'` — `BUILD SUCCESSFUL`
- [ ] 4. Запустить `./gradlew :sample:picker:check` — `BUILD SUCCESSFUL`
- [ ] 5. Коммит — тест и перенос вместе

### Задача 7: Router выбора
- Создать: `main/view/PickerActions.kt` — действия экрана, их тип нужен Router
- Создать: `main/router/PickerRouter.kt` — закрытие с результатом контракта
- Создать: `PickerRouterSpec.kt` — News → команда навигации

- [ ] 1. Тест: выбор и сброс закрывают экран своим результатом

Файл `sample/picker/src/desktopTest/kotlin/io/github/nakulov/strata/sample/picker/main/router/PickerRouterSpec.kt`:
```kotlin
package io.github.nakulov.strata.sample.picker.main.router

import io.github.nakulov.kotestkit.case
import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.kotestkit.withGivens
import io.github.nakulov.strata.navigation.command.NavigationCommand
import io.github.nakulov.strata.navigation.test.RecordingNavigator
import io.github.nakulov.strata.sample.picker.api.model.PickerResult
import io.github.nakulov.strata.screen.log.StrataScreenLogger
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.kotest.matchers.shouldBe
import io.mockk.mockk

private const val GREEN_COLOR = "зелёный"

class PickerRouterSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    // Мок без заглушек: предупреждение экрана роняет тест.
    val logger = mockk<StrataScreenLogger>()
    val navigator = RecordingNavigator()
    val router = PickerRouter(navigator, logger)

    withGivens(
        nameFn = { case -> "новость: ${case.arg1}" },
        case(arg1 = PickerNavigation.Picked(color = GREEN_COLOR), arg2 = PickerResult.Picked(color = GREEN_COLOR)),
        case(arg1 = PickerNavigation.Cleared, arg2 = PickerResult.Cleared),
    ) { news, result ->
        `when` {
            router.onNavigation(news)
            then {
                navigator.commands shouldBe listOf(NavigationCommand.Pop(result = result))
            }
        }
    }
})
```

- [ ] 2. Минимальный код: действия и Router

Файл `sample/picker/src/commonMain/kotlin/io/github/nakulov/strata/sample/picker/main/view/PickerActions.kt`:
```kotlin
package io.github.nakulov.strata.sample.picker.main.view

import io.github.nakulov.strata.screen.view.ViewActions

internal interface PickerActions : ViewActions {

    fun pick(color: String)

    fun clear()
}
```

Файл `sample/picker/src/commonMain/kotlin/io/github/nakulov/strata/sample/picker/main/router/PickerRouter.kt`:
```kotlin
package io.github.nakulov.strata.sample.picker.main.router

import io.github.nakulov.strata.navigation.command.NavigationCommand
import io.github.nakulov.strata.navigation.holder.Navigator
import io.github.nakulov.strata.sample.picker.api.model.PickerResult
import io.github.nakulov.strata.sample.picker.main.view.PickerActions
import io.github.nakulov.strata.screen.log.StrataScreenLogger
import io.github.nakulov.strata.screen.news.Router

// Router выбора цвета: закрывает экран результатом контракта — о нём знает только Router.
internal class PickerRouter(
    private val navigator: Navigator,
    logger: StrataScreenLogger,
) : Router<PickerNavigation, PickerActions>(
    navigationClass = PickerNavigation::class,
    logger = logger,
) {

    override fun onNavigation(news: PickerNavigation) {
        when (news) {
            is PickerNavigation.Picked -> finish(PickerResult.Picked(color = news.color))
            is PickerNavigation.Cleared -> finish(PickerResult.Cleared)
        }
    }

    private fun finish(result: PickerResult) {
        navigator.execute(NavigationCommand.Pop(result = result))
    }
}
```

- [ ] 3. Запустить `./gradlew :sample:picker:desktopTest --tests '*PickerRouterSpec*'` — `BUILD SUCCESSFUL`
- [ ] 4. Запустить `./gradlew :sample:picker:check` — `BUILD SUCCESSFUL`
- [ ] 5. Коммит — тест и код вместе

### Задача 8: экран на `StrataScreen`
- Создать: `PickerViewState.kt`, `PickerView.kt`, `PickerViewModel.kt`, `main/PickerScreen.kt`
- Изменить: `PickerScreens.kt` — регистрация `StrataScreen`
- Удалить: `sample/picker/src/commonMain/kotlin/io/github/nakulov/strata/sample/picker/PickerScreen.kt`
- Изменить: `PickerScreensSpec.kt:17` — `Dispatchers.Main` для `StrataView`; сценарии прежние

- [ ] 1. Тест: подготовка спеки; три сценария не меняются

Заменить в `sample/picker/src/desktopTest/kotlin/io/github/nakulov/strata/sample/picker/PickerScreensSpec.kt`:
```kotlin
import io.mockk.mockk

@OptIn(ExperimentalTestApi::class)
class PickerScreensSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

```
на:
```kotlin
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalTestApi::class, ExperimentalCoroutinesApi::class)
class PickerScreensSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    // Main нужен StrataView и viewModelScope; на десктопе его нет — подмена до теста, как в WizardScreensSpec.
    Dispatchers.setMain(UnconfinedTestDispatcher())
    afterSpec { Dispatchers.resetMain() }

```

- [ ] 2. Код: View, ViewModel, экран, регистрация; старый `PickerScreen.kt` удалить командой `git rm`

Файл `sample/picker/src/commonMain/kotlin/io/github/nakulov/strata/sample/picker/main/view/model/PickerViewState.kt`:
```kotlin
package io.github.nakulov.strata.sample.picker.main.view.model

import io.github.nakulov.strata.screen.view.ViewState

internal data class PickerViewState(
    val colors: List<String>,
    val selected: String? = null,
) : ViewState
```

Файл `sample/picker/src/commonMain/kotlin/io/github/nakulov/strata/sample/picker/main/view/PickerView.kt`:
```kotlin
package io.github.nakulov.strata.sample.picker.main.view

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import io.github.nakulov.strata.sample.picker.main.view.model.PickerViewState
import io.github.nakulov.strata.screen.news.NoEvents
import io.github.nakulov.strata.screen.view.StrataView

private const val SCREEN_PADDING = 16
private const val TITLE_PREFIX = "Выбор цвета · сейчас: "
private const val NOTHING_SELECTED = "нет"
private const val PICK_PREFIX = "Выбрать: "
private const val CLEAR = "Сбросить"

// Фон свой: DialogPresentation показывает содержимое без подложки.
internal class PickerView : StrataView<PickerViewState, NoEvents, PickerActions>() {

    @Composable
    override fun Content(state: PickerViewState, actions: PickerActions) {
        Column(
            modifier = Modifier.background(Color.White)
                .padding(all = SCREEN_PADDING.dp),
        ) {
            BasicText(text = TITLE_PREFIX + (state.selected ?: NOTHING_SELECTED))
            state.colors.forEach { color ->
                BasicText(text = PICK_PREFIX + color, modifier = Modifier.clickable { actions.pick(color) })
            }
            BasicText(text = CLEAR, modifier = Modifier.clickable { actions.clear() })
        }
    }
}
```

Файл `sample/picker/src/commonMain/kotlin/io/github/nakulov/strata/sample/picker/main/viewmodel/PickerViewModel.kt`:
```kotlin
package io.github.nakulov.strata.sample.picker.main.viewmodel

import io.github.nakulov.strata.core.accept
import io.github.nakulov.strata.sample.picker.main.feature.picker.PickerFeature
import io.github.nakulov.strata.sample.picker.main.feature.picker.model.PickerAction
import io.github.nakulov.strata.sample.picker.main.router.PickerRouter
import io.github.nakulov.strata.sample.picker.main.view.PickerActions
import io.github.nakulov.strata.sample.picker.main.view.model.PickerViewState
import io.github.nakulov.strata.screen.news.NoEvents
import io.github.nakulov.strata.screen.viewmodel.StrataViewModel
import io.github.nakulov.strata.screen.viewmodel.viewStateOf
import kotlinx.coroutines.flow.StateFlow

internal class PickerViewModel(
    private val feature: PickerFeature,
) : StrataViewModel<PickerViewState, NoEvents, PickerActions, PickerRouter>(
    features = listOf(feature),
    eventClass = NoEvents::class,
),
    PickerActions {

    override val viewState: StateFlow<PickerViewState> = viewStateOf(feature) { state ->
        PickerViewState(colors = state.colors, selected = state.selected)
    }

    override val actions: PickerActions
        get() = this

    override fun pick(color: String) {
        feature.accept(PickerAction.Pick(color = color))
    }

    override fun clear() {
        feature.accept(PickerAction.Clear)
    }
}
```

Файл `sample/picker/src/commonMain/kotlin/io/github/nakulov/strata/sample/picker/main/PickerScreen.kt`:
```kotlin
package io.github.nakulov.strata.sample.picker.main

import io.github.nakulov.strata.navigation.holder.Navigator
import io.github.nakulov.strata.sample.picker.main.feature.picker.PickerFeature
import io.github.nakulov.strata.sample.picker.main.router.PickerRouter
import io.github.nakulov.strata.sample.picker.main.view.PickerActions
import io.github.nakulov.strata.sample.picker.main.view.PickerView
import io.github.nakulov.strata.sample.picker.main.view.model.PickerViewState
import io.github.nakulov.strata.sample.picker.main.viewmodel.PickerViewModel
import io.github.nakulov.strata.screen.host.StrataScreen
import io.github.nakulov.strata.screen.log.StrataScreenLogger
import io.github.nakulov.strata.screen.news.NoEvents
import io.github.nakulov.strata.screen.view.StrataView

// selected — текущий цвет вызывающего из маршрута, null — не выбран.
internal class PickerScreen(
    private val selected: String?,
) : StrataScreen<PickerViewState, NoEvents, PickerActions, PickerRouter, PickerViewModel>(
    viewModelClass = PickerViewModel::class,
) {

    override val view: StrataView<PickerViewState, NoEvents, PickerActions> = PickerView()

    override fun createViewModel(): PickerViewModel {
        return PickerViewModel(PickerFeature(selected))
    }

    override fun createRouter(navigator: Navigator, logger: StrataScreenLogger): PickerRouter {
        return PickerRouter(navigator, logger)
    }
}
```

Файл `sample/picker/src/commonMain/kotlin/io/github/nakulov/strata/sample/picker/PickerScreens.kt`:
```kotlin
package io.github.nakulov.strata.sample.picker

import androidx.compose.runtime.remember
import io.github.nakulov.strata.navigation.screen.DialogPresentation
import io.github.nakulov.strata.navigation.screen.ScreenFactory
import io.github.nakulov.strata.navigation.screen.screen
import io.github.nakulov.strata.sample.picker.api.model.PickerResult
import io.github.nakulov.strata.sample.picker.main.PickerScreen
import io.github.nakulov.strata.sample.picker.main.router.PickerRoute

/**
 * Экраны выбора цвета для `Screens` приложения: выбор — диалог, открывается через `createPickerContract()`. Без
 * этих фабрик в `Screens` маршрут контракта — ошибка при первом открытии.
 */
fun createPickerScreens(): Set<ScreenFactory<*>> {
    return setOf(
        // Экран — в remember: при перекомпоновке родителя View не создаётся заново.
        screen<PickerRoute, PickerResult>(presentation = DialogPresentation()) { route ->
            val pickerScreen = remember(route) { PickerScreen(route.selected) }
            pickerScreen.Content()
        },
    )
}
```

Удалить `sample/picker/src/commonMain/kotlin/io/github/nakulov/strata/sample/picker/PickerScreen.kt`

- [ ] 3. Запустить `./gradlew :sample:picker:desktopTest --tests '*PickerScreensSpec*'` — `BUILD SUCCESSFUL`
- [ ] 4. Запустить `./gradlew :sample:picker:check :sample:palette:check` — `BUILD SUCCESSFUL`
- [ ] 5. Коммит — тест и код вместе

### Приёмка
- [ ] Запустить `./gradlew check` — `BUILD SUCCESSFUL`
- [ ] Запустить `! git grep -n 'LocalNavigator' -- sample/picker/src/commonMain` — пустой вывод, код выхода 0
- [ ] Что даёт этот PR — проверено: выбор цвета закрывается через фичу и Router
- [ ] Крайние случаи обработаны: выбор без текущего цвета показывает «нет» (`PaletteScreensSpec`), сброс отдаёт `Cleared`
- [ ] Критерии цели из «Обзора» — по пунктам

## Открыто
- нет

## После завершения
- Ручная проверка на Android и десктопе: в палитре открыть выбор и выбрать цвет — палитра показывает его; открыть снова — в заголовке текущий цвет; сбросить — «нет»; открыть и закрыть через «назад» или Esc — цвет не меняется.
