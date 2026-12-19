# Экраны на MVI разложены по пакетам по единому правилу

**Цель:** записать правило раскладки экрана на Strata в `docs/project/` и перевести на него шесть MVI-экранов сэмплов.
**Архитектура:** у каждого экрана своя папка: `Screen`, рядом `feature/<имя>/`, `router/`, `viewmodel/`, `view/`. `Contract` и `Result` — в отдельном `api`-модуле. `counter` и `payment` становятся фича-модулями `sample/counter` и `sample/payment`.
**Стек:** Kotlin Multiplatform (Android и desktop), Compose, Strata, Kotest с KotestKit, mockk, detekt и Kover из `standards.kotlin`.

---

## Ограничения
- Не трогать: `strata-core`, `strata-screen`, `strata-navigation*` — типы News меняет #144, библиотека в задачу не входит.
- Не переводить на MVI: `sample/tabs`, `sample/list-detail`, `sample/picker`, `sample/picker-api`, `sample/windows`, экраны `app-desktop`, `SheetHome`, `WizardStep`, `DemoScreen` — это #145. `SheetHome` и `WizardStep` меняются только из-за маршрутов и пакета.
- Поведение сэмплов прежнее: тексты, `@SerialName` маршрутов и результатов, порядок экранов. Единственное согласованное отступление: на экране оплаты пропадают строки «Забрать результат» и «Результат: нет».
- `Result` и `Contract` — всегда в отдельном `api`-модуле.
<!-- Упёрся в ограничение — остановись, новый круг обсуждения с пользователем. -->

## Обзор
- Что реализуется: правило раскладки, перенос `sheet`, `palette`, оболочки `wizard`, `session`, вынос `counter` и `payment` в модули.
- Какую проблему решает, что даёт: по сэмплам видно, куда класть файлы нового экрана; генератору (#12) есть на что опереться.
- Как встраивается: правило дополняет `COM-PKG` банка и читается через `docs/project/README.md`.
- Критерии цели:
  1. `docs/project/README.md` и `docs/project/screen-layout.md` есть, оглавление ведёт к раскладке.
  2. `sheet`, `palette`, `wizard` (оболочка), `session`, `counter`, `payment` лежат по правилу.
  3. `counter` и `payment` — модули `:sample:counter` и `:sample:payment`, в `app-android` их кода нет.
  4. `SheetResult`, `WizardResult`, `CounterPickerContract`, `CounterPickerResult` лежат в `api`-модулях.
  5. Счётчик не знает `DemoRoute` и `DemoResult`.
  6. У `counter` и `payment` есть спеки и порог покрытия.
  7. `./gradlew build` зелёный.

## Контекст
- Задействованные файлы: `sample/sheet`, `sample/palette`, `sample/wizard`, `sample/app-android`, `sample/app-desktop/.../navigation/DemoScreens.kt`, `settings.gradle.kts`.
- Паттерны:
  - контракт между модулями — `sample/picker-api/.../PickerContract.kt`, вызов — `sample/palette/.../PaletteRouter.kt`;
  - Android-код и манифест в KMP-модуле — `strata-screen/src/androidMain`;
  - исключения Kover для Android-склейки — `strata-screen/build.gradle.kts:40`;
  - спеки: `SheetFeatureSpec`, `PaletteRouterSpec`, `WizardViewModelSpec`, `PickerResultSpec`.
- Зависимости: `deliver` в `StrataViewModel` разводит News по маркерам `NavigationNews` и `ViewNews`.
- Код плана сверен с исходниками, но не компилировался: ошибка сборки в шаге — чинить в рамках шага, отклонение от плана — строкой в «Прогресс».

## Структура файлов
Карта пакетов экрана — одна для всех модулей; `<экран>` — `main`, `home`, `counter`, `shell`, `step`, `confirm`, `session`:
- `<экран>` — точка сборки экрана (`Screen` или `Activity`; у контейнера ещё composable-оболочка)
- `<экран>.feature.<имя>` — поведение MVI-фичи
- `<экран>.feature.<имя>.model` — данные фичи
- `<экран>.feature.<имя>.saving` — сохранение состояния фичи
- `<экран>.router` — навигация экрана
- `<экран>.viewmodel` — связь фичи с View
- `<экран>.view` — отображение экрана
- `<экран>.view.model` — данные отображения
- `api` — контракт открытия экрана; `api.model` — данные контракта (только в `api`-модуле)
- Источник структуры: `docs/project/screen-layout.md` (задача 1), решения — груминг #143

Модули:
- Создать: `sample/sheet-api` — результат шторки
- Создать: `sample/wizard-api` — результат мастера
- Создать: `sample/counter-api` — контракт выбора числа
- Создать: `sample/counter` — экран счётчика
- Создать: `sample/payment` — экран оплаты

Точные файлы — в задачах: таблицы «Перенос» и списки «Создать» и «Изменить».

## Прогресс
- `[x]` — сразу после завершения; ➕ — новая задача (только с согласия пользователя); ⚠️ — проблема или блокер.
- Отклонение от объёма — обнови план. Всё — не молча: сообщай пользователю.
- План синхронен с фактической работой.

## Обзор решения
- Подходы: из груминга — раскладка по частям экрана.
- Решения:
  - Единственный или главный экран модуля лежит в `main/` — одно имя для всех модулей, его легко повторить генератору.
  - `CounterNews` исчезает: `OpenPicker` уходит в `CounterNavigation`, `Saved` — в `CounterEvent`. Общего родителя у них нет, поэтому тип News у `CounterFeature` — `Any`, пока #144 не введёт маркер `News`.
  - `CounterActor` регистрирует действия через `passThrough`, как `PaletteActor`: пять одинаковых блоков иначе снижают покрытие.
  - Тост счётчика — за интерфейсом `SavedCountNotice`: системный вызов за обёрткой, экран проверяется на десктопе.
  - Формат `Intent` оплаты вынесен из `PaymentContract` в `PaymentIntentFormat`: иначе цикл «корень модуля ↔ `main`» (COM-PKG-3).
  - `PaymentContract` — в корне `payment`, а не в `api`-модуле: он создаёт `Intent` на `PaymentActivity`.
  - Шаги мастера получают свой маршрут `WizardStepRoute`, оболочка знает только `Route`: иначе цикл `shell ↔ step`.
  - `DemoRoute.CounterPicker` — отдельный маршрут: `DemoRoute.Picker` с `DemoResult` остаётся главному экрану, его текст не меняется.
- Как вписывается в систему: приложения собирают экраны через `createXScreens()`, как сейчас.
- Обратная совместимость: не нужна — сэмплы не публикуются. Ключи сохранённых фич содержат имя класса с пакетом, поэтому состояние, сохранённое прошлой сборкой сэмпла, не восстановится.
- Запасной: нет. Если KMP-модуль не соберёт Activity из `androidMain` — остановиться и спросить про отдельный плагин Android-библиотеки.
- Отклонено:
  - раскладка `counter` и `payment` на месте, без модулей — нарушает «одна продуктовая фича — один модуль»;
  - `ViewModel` переводит News фичи в типы экрана — дублирует `deliver`;
  - пакет `api/` внутри фича-модуля или `Result` в `router/` — пользователь выбрал всегда отдельный `api`-модуль;
  - счётчик на готовом `PickerContract` — он возвращает цвет, поведение бы изменилось;
  - копия `DemoScreen` в `payment` — дубликат ради неработающей там кнопки.

## Технические детали
**Как переносить.** Строка таблицы «Перенос»: `откуда → куда`, пути от базовой папки задачи.
1. Создай папку: `mkdir -p <папка>`.
2. Перенеси: `git mv <откуда> <куда>`.
3. Через Edit поставь `package` по новой папке.
4. Импортируй каждый класс, который раньше был в том же пакете, а теперь лежит в другом. Новый пакет класса — его папка из таблицы. Старые импорты перенесённых классов замени. Порядок — по алфавиту.

Файл из таблицы без пометки «правка» меняет только `package` и `import`. С пометкой — ниже в задаче есть его код.

**Порог покрытия нового модуля** (KT-TEST-7) — замер:
1. Поставь `coverageMinBound = 100`.
2. Запусти `./gradlew :<модуль>:check`.
3. Порог не выполнен — посмотри непокрытые строки в `build/reports/kover/html`. Нужен случай — добавь его.
4. Остались только `errorFunction` актора, сериализатор или конструктор `Intent` — поставь достигнутое значение, округлив вниз, и назови причину в комментарии над `standards`.

**Покрытие требований:** критерий 1 → задача 1; 2 → 3, 4, 6, 7, 10, 12; 3 → 11, 13; 4 → 2, 5, 8; 5 → 9; 6 → 11, 13; 7 → приёмка каждого PR.

## Состав работ
**Шаги реализации** (в этой кодовой базе):
- PR 1: правило раскладки с первым образцом `sheet`
  - [x] Задача 1: Правило раскладки экрана
  - [x] Задача 2: Модуль `sheet-api`
  - [x] Задача 3: `sheet` по правилу
  - [x] Приёмка
- PR 2: `palette` по правилу
  - [x] Задача 4: `palette` по правилу
  - [x] Приёмка
- PR 3: оболочка `wizard` по правилу
  - [x] Задача 5: Модуль `wizard-api`
  - [x] Задача 6: `wizard` по правилу
  - [x] Приёмка
- PR 4: `session` по правилу
  - [x] Задача 7: `session` по правилу
  - [x] Приёмка
- PR 5: счётчик открывает выбор через контракт
  - [x] Задача 8: Модуль `counter-api`
  - [x] Задача 9: `CounterRouter` на контракте
  - [x] Приёмка
- PR 6: `counter` по правилу
  - [x] Задача 10: `counter` по правилу
  - [x] Приёмка
- PR 7: `counter` отдельным модулем
  - [x] Задача 11: Модуль `counter` со спеками
  - [x] Приёмка
- PR 8: `payment` по правилу
  - [x] Задача 12: `payment` по правилу
  - [x] Приёмка
- PR 9: `payment` отдельным модулем
  - [x] Задача 13: Модуль `payment` со спеками
  - [x] Приёмка

**После завершения** (внешнее, без чекбоксов):
- ручная проверка сэмпла на устройстве — сценарии в разделе «После завершения»

## PR 1: правило раскладки с первым образцом `sheet`
**Объём:** `docs/project/` — правило; `sample/sheet-api` — результат; `sample/sheet` — образец; ≈ 15 файлов без чистых переносов

### Задача 1: Правило раскладки экрана
- Создать: `docs/project/README.md` — оглавление правил проекта
- Создать: `docs/project/screen-layout.md` — раскладка экрана на Strata

Тест: не применим — документация. Проверки языка не применимы.

- [x] 1. Создать `docs/project/README.md`:

```markdown
# Правила проекта

Дополняют банк знаний `engineering-standards`. Найди строку своей работы и прочитай её файл целиком.

| Делаешь | Читай | Запусти |
|---------|-------|---------|
| создаёшь или переносишь файл экрана на Strata, его фичи или `api`-модуля | [screen-layout.md](screen-layout.md) | — |
```

- [x] 2. Создать `docs/project/screen-layout.md`:

````markdown
# Раскладка экрана на Strata — SCREEN

Дополняет `COM-PKG` банка: куда класть файлы экрана на `StrataScreen` или `StrataActivity`.

Пример — вымышленный экран «Каталог товаров» с двумя фичами: у `products` все возможные части, у `cart` — минимум.

```text
модуль :catalog-api
catalog/api/
  CatalogContract                : ScreenContract / ResultScreenContract
  model/
    CatalogInput                 параметры открытия
    CatalogResult                : NavigationResult

модуль :catalog
catalog/
  createCatalogScreens()         регистрация экранов модуля
  createCatalogContract()        реализация контракта
  main/                          папка экрана
    CatalogScreen                : StrataScreen (или StrataActivity)
    feature/
      products/
        ProductsFeature          : Feature
        ProductsActor            : Actor
        ProductsPreProcessor     : PreProcessor
        ProductsReducer          : Reducer
        ProductsPostProcessor    : PostProcessor
        handler/
          LoadProductsHandler    : Handler
        model/
          ProductsAction         : Action
          ProductsState
          ProductsEffect
          ProductsNews           только News для onNews()
        saving/
          ProductsSaver          : Saver
          ProductsSaved
      cart/
        CartFeature
        CartActor
        CartReducer
        model/
          CartAction
          CartState
          CartEffect
    router/
      CatalogRouter              : Router
      CatalogNavigation          : NavigationNews
      CatalogRoute               : Route / ResultRoute
    viewmodel/
      CatalogViewModel           : StrataViewModel
      mapper/
        CatalogViewStateMapper
    view/
      CatalogView                : StrataView
      CatalogActions             : ViewActions
      ProductCard                composable-часть View
      model/
        CatalogViewState         : ViewState
        CatalogEvent             : ViewNews
  filter/                        второй экран модуля, раскладка та же
```

Части, которой у экрана нет, нет и в раскладке: пустые пакеты и файлы не заводятся.

### SCREEN-1. Одна продуктовая фича — один модуль
Почему: фичу можно собрать, проверить и заменить отдельно.
Проверка: ревью
- В модуле один или несколько экранов этой фичи, у экрана одна или несколько MVI-фич.
- Фича-модули не зависят друг от друга: переход между ними — через контракт.
- В корне модуля — только точки входа: `createXScreens()`, `createXContract()`, `ActivityResultContract`.

### SCREEN-2. У каждого экрана своя папка, даже если экран один
Почему: второй экран не требует переносить файлы первого.
Проверка: ревью
- Единственный или главный экран — `main/`, остальные — по роли в фиче: `filter/`, `home/`, `shell/`.
- В корне папки — `Screen` или `Activity`. У контейнера (вкладки, мастер) там же composable-оболочка: она ставит `Screen` и место вложенного экрана.
- Экран в шторке или диалоге — такой же экран. Вид показа (`Presentation`) задаёт `createXScreens()`.

### SCREEN-3. Фича — в `feature/<имя>/`
Почему: у экрана бывает несколько фич, и части одной меняются вместе.
Проверка: ревью
- `Saver` и `Saved` — у фичи, в `saving/`: в `viewmodel/` они дали бы цикл `feature ↔ viewmodel`.
- Фича отправляет `NavigationNews` экрана из `router/` и `ViewNews` из `view/model/`, их разводит `StrataViewModel`. Своя `XNews` — только для `onNews()`.

### SCREEN-4. `router/` — навигация экрана, без `model/`
Почему: файлов мало, и все меняются вместе с переходами.
Проверка: ревью
- `Route` — свой у каждого экрана, общего `Route` на модуль нет.
- Здесь же то, через что Router выходит за пределы стека: интерфейс запуска другой Activity, формат её `Intent`.

### SCREEN-5. `Contract`, `Input` и `Result` — в отдельном `api`-модуле
Почему: вызывающий зависит от контракта, а не от экрана.
Проверка: ревью
- Модуль — `:<фича>-api`, пакеты — `api/` для `Contract` и `api/model/` для `Input` и `Result`. Отдельный модуль нужен и тогда, когда у экрана есть только `Result`.
- `Route` в `api` не входит.
- `ActivityResultContract` остаётся в корне фича-модуля: он ссылается на класс Activity.

### SCREEN-6. Пакет `model` — только в трёх местах
Отступление от `COM-PKG-4` (имя пакета по зоне, а не по виду файла).
Почему: зону называет родительский пакет, а `model` отделяет её данные от поведения.
Проверка: ревью
- Разрешён: `feature/<имя>/model/`, `view/model/`, `api/model/`. В корне модуля или экрана — запрещён.

### SCREEN-7. Зависимости пакетов экрана — в одну сторону
Почему: правило `COM-PKG-3`, цикл не даёт понять и проверить часть отдельно.
Проверка: ревью

```text
Screen → viewmodel → feature → router → view → view/model
```
Пакет может пропустить соседа, но не зависеть от того, кто левее. Экраны одного модуля тоже не образуют цикл.

### SCREEN-8. В KMP-модуле пакет один во всех source set'ах
Почему: место файла не зависит от платформы.
Проверка: ревью
- Код, которому нужен Android, лежит в `androidMain` в том же пакете, остальной — в `commonMain`.
- Спека — в пакете своего кода: для `commonMain` — `desktopTest`, для `androidMain` — `androidHostTest`.
````

- [x] 3. Коммит

### Задача 2: Модуль `sheet-api`
- Создать: `sample/sheet-api/build.gradle.kts` — сборка модуля
- Перенести: `sample/sheet/src/commonMain/kotlin/io/github/nakulov/strata/sample/sheet/navigation/SheetResult.kt` → `sample/sheet-api/src/commonMain/kotlin/io/github/nakulov/strata/sample/sheet/api/model/SheetResult.kt`
- Создать: `sample/sheet-api/src/desktopTest/kotlin/io/github/nakulov/strata/sample/sheet/api/model/SheetResultSpec.kt` — формат результата
- Создать: `sample/sheet-api/src/desktopTest/resources/sheet/result.json` — образец
- Изменить: `settings.gradle.kts:80` — модуль
- Изменить: `sample/sheet/build.gradle.kts` — зависимость
- Изменить импорт `SheetResult`: `SheetScreens.kt`, `home/SheetHome.kt`, `navigation/SheetRoute.kt`, `screen/SheetRouter.kt`, `screen/SheetRouterSpec.kt`

- [x] 1. Тест: результат читается и пишется в прежнем формате

```kotlin
package io.github.nakulov.strata.sample.sheet.api.model

import io.github.nakulov.kotestkit.serialization.withJson
import io.kotest.core.spec.style.BehaviorSpec

class SheetResultSpec : BehaviorSpec({
    // Незабранный результат попадает в сохранённое дерево: образец ловит смену формата.
    withJson {
        shouldDecodeTest(resource = "sheet/result.json", expected = SheetResult(count = 2))
        shouldEncodeTest(value = SheetResult(count = 2), resource = "sheet/result.json")
    }
})
```

`sheet/result.json`:
```json
{
  "count": 2
}
```

- [x] 2. Минимальный код
  - В `settings.gradle.kts` после `include(":sample:sheet")` добавить `include(":sample:sheet-api")`.
  - `sample/sheet-api/build.gradle.kts`:

```kotlin
plugins {
    alias(libs.plugins.strata.sample.library)
    alias(libs.plugins.strata.serialization)
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            // Результат наследует базу навигации: вызывающий видит её через api этого модуля.
            api(projects.strataNavigation)
        }
        getByName(/* name = */ "desktopTest").dependencies {
            implementation(libs.kotestkit.serialization)
            implementation(libs.kotlinx.serialization.json)
        }
    }
}

// Порог — замер (KT-TEST-7): поднимается, не снижается. Не покрыт геттер count: тест образца читает поле напрямую,
// а тест только ради геттера ничего не проверяет.
standards {
    coverageMinBound = 75
}
```

  - Перенести `SheetResult.kt`, пакет — `io.github.nakulov.strata.sample.sheet.api.model`, остальное без правок.
  - В `sample/sheet/build.gradle.kts` после `api(projects.strataNavigation)` добавить:

```kotlin
            // SheetResult приходит экрану, который открыл sheet.
            api(projects.sample.sheetApi)
```

  - В пяти файлах заменить импорт на `io.github.nakulov.strata.sample.sheet.api.model.SheetResult`. В `SheetRoute.kt` его раньше не было — добавить.
- [x] 3. Запустить `./gradlew :sample:sheet-api:check` — `BUILD SUCCESSFUL`; порог — по «Техническим деталям»
- [x] 4. Запустить `./gradlew :sample:sheet:check` — `BUILD SUCCESSFUL`
- [x] 5. Коммит — тест и код вместе

### Задача 3: `sheet` по правилу
Базовая папка кода — `sample/sheet/src/commonMain/kotlin/io/github/nakulov/strata/sample/sheet/`, тестов — `sample/sheet/src/desktopTest/kotlin/io/github/nakulov/strata/sample/sheet/`.

Перенос, код:

| Откуда | Куда |
|--------|------|
| `screen/SheetScreen.kt` | `counter/SheetScreen.kt` |
| `feature/SheetFeature.kt` | `counter/feature/sheet/SheetFeature.kt` |
| `feature/SheetActor.kt` | `counter/feature/sheet/SheetActor.kt` |
| `feature/SheetAction.kt` | `counter/feature/sheet/model/SheetAction.kt` |
| `feature/SheetState.kt` | `counter/feature/sheet/model/SheetState.kt` |
| `screen/SheetRouter.kt` | `counter/router/SheetRouter.kt` |
| `navigation/SheetNavigation.kt` | `counter/router/SheetNavigation.kt` |
| `navigation/SheetRoute.kt` | `counter/router/SheetRoute.kt` — правка |
| `screen/SheetViewModel.kt` | `counter/viewmodel/SheetViewModel.kt` |
| `screen/SheetView.kt` | `counter/view/SheetView.kt` |
| `screen/SheetActions.kt` | `counter/view/SheetActions.kt` |
| `screen/SheetViewState.kt` | `counter/view/model/SheetViewState.kt` |

Перенос, тесты:

| Откуда | Куда |
|--------|------|
| `feature/SheetFeatureSpec.kt` | `counter/feature/sheet/SheetFeatureSpec.kt` |
| `screen/SheetRouterSpec.kt` | `counter/router/SheetRouterSpec.kt` |

- Создать: `home/router/SheetHomeRoute.kt` — маршрут экрана под шторкой
- Изменить: `SheetScreens.kt`, `home/SheetHome.kt`, тест `SheetScreensSpec.kt` — новые маршруты
- Изменить: `DemoScreens.kt` в `sample/app-android/src/main/kotlin/io/github/nakulov/strata/sample/app/android/navigation/` и `sample/app-desktop/src/main/kotlin/io/github/nakulov/strata/sample/app/desktop/navigation/`

- [x] 1. Тест: перенести две спеки; в `SheetScreensSpec.kt` импорт `…sheet.navigation.SheetRoute` заменить на `…sheet.home.router.SheetHomeRoute`, старт держателя `SheetRoute.Home` — на `SheetHomeRoute`. Проверки не меняются
- [x] 2. Минимальный код: перенести файлы по таблице, затем правки

`counter/router/SheetRoute.kt`:
```kotlin
package io.github.nakulov.strata.sample.sheet.counter.router

import io.github.nakulov.strata.navigation.ResultRoute
import io.github.nakulov.strata.sample.sheet.api.model.SheetResult
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// Имя — с префиксом модуля: Screens приложения держит маршруты всех примеров.
@Serializable
@SerialName("sheet_counter")
internal data object SheetRoute : ResultRoute<SheetResult>
```

`home/router/SheetHomeRoute.kt`:
```kotlin
package io.github.nakulov.strata.sample.sheet.home.router

import io.github.nakulov.strata.navigation.Route
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** Маршрут примера «sheet»: экран, который открывает sheet и показывает его результат. */
@Serializable
@SerialName("sheet_home")
data object SheetHomeRoute : Route
```

`SheetScreens.kt`:
```kotlin
package io.github.nakulov.strata.sample.sheet

import androidx.compose.runtime.remember
import io.github.nakulov.strata.navigation.material3.presentation.BottomSheetPresentation
import io.github.nakulov.strata.navigation.screen.ScreenFactory
import io.github.nakulov.strata.navigation.screen.screen
import io.github.nakulov.strata.sample.sheet.api.model.SheetResult
import io.github.nakulov.strata.sample.sheet.counter.SheetScreen
import io.github.nakulov.strata.sample.sheet.counter.router.SheetRoute
import io.github.nakulov.strata.sample.sheet.home.SheetHome
import io.github.nakulov.strata.sample.sheet.home.router.SheetHomeRoute

/**
 * Экраны примера «sheet» для `Screens` приложения; пример открывается маршрутом [SheetHomeRoute]. Приложение
 * передаёт в `StrataNavHost` стратегию `rememberBottomSheetStrategy()` — без неё экран sheet займёт всё окно.
 */
fun createSheetScreens(): Set<ScreenFactory<*>> {
    return setOf(
        screen<SheetHomeRoute> { _ -> SheetHome() },
        screen<SheetRoute, SheetResult>(presentation = BottomSheetPresentation()) { _ ->
            val sheetScreen = remember { SheetScreen() }
            sheetScreen.Content()
        },
    )
}
```

  - `home/SheetHome.kt`: импорт `…sheet.navigation.SheetRoute` → `…sheet.counter.router.SheetRoute`; `Push(route = SheetRoute.Counter)` → `Push(route = SheetRoute)`.
  - Оба `DemoScreens.kt`: импорт `…sheet.navigation.SheetRoute` → `…sheet.home.router.SheetHomeRoute`; `Push(route = SheetRoute.Home)` → `Push(route = SheetHomeRoute)`.
- [x] 3. Запустить `./gradlew :sample:sheet:check` — `BUILD SUCCESSFUL`
- [x] 4. Запустить `./gradlew :sample:app-desktop:check :sample:app-android:assembleDebug` — `BUILD SUCCESSFUL`
- [x] 5. Коммит — тест и код вместе

### Приёмка
- [x] Запустить `./gradlew build` — `BUILD SUCCESSFUL`
- [x] Что даёт этот PR — проверено: папки `feature`, `screen` и `navigation` в корне `sheet` исчезли, `docs/project/README.md` ведёт к раскладке
- [x] Крайние случаи обработаны: `@SerialName` маршрутов и результата прежние (`sheet_home`, `sheet_counter`, `sheet_result`)

## PR 2: `palette` по правилу
**Объём:** `sample/palette` — перенос; ≈ 4 файла без чистых переносов

### Задача 4: `palette` по правилу
Базовая папка кода — `sample/palette/src/commonMain/kotlin/io/github/nakulov/strata/sample/palette/`, тестов — `sample/palette/src/desktopTest/kotlin/io/github/nakulov/strata/sample/palette/`.

Перенос, код:

| Откуда | Куда |
|--------|------|
| `PaletteScreen.kt` | `main/PaletteScreen.kt` |
| `PaletteFeature.kt` | `main/feature/palette/PaletteFeature.kt` |
| `PaletteActor.kt` | `main/feature/palette/PaletteActor.kt` |
| `PaletteAction.kt` | `main/feature/palette/model/PaletteAction.kt` |
| `PaletteState.kt` | `main/feature/palette/model/PaletteState.kt` |
| `PaletteRouter.kt` | `main/router/PaletteRouter.kt` |
| `PaletteNavigation.kt` | `main/router/PaletteNavigation.kt` |
| `PaletteRoute.kt` | `main/router/PaletteRoute.kt` |
| `PaletteViewModel.kt` | `main/viewmodel/PaletteViewModel.kt` |
| `PaletteView.kt` | `main/view/PaletteView.kt` |
| `PaletteActions.kt` | `main/view/PaletteActions.kt` |
| `PaletteViewState.kt` | `main/view/model/PaletteViewState.kt` |

Перенос, тесты:

| Откуда | Куда |
|--------|------|
| `PaletteRouterSpec.kt` | `main/router/PaletteRouterSpec.kt` |
| `PaletteRouterSpecData.kt` | `main/router/PaletteRouterSpecData.kt` |
| `PaletteForeignResult.kt` | `main/router/PaletteForeignResult.kt` |

- Изменить: `PaletteScreens.kt` и тест `PaletteScreensSpec.kt` в корне, два `DemoScreens.kt` — импорты

- [x] 1. Тест: перенести спеки; в `PaletteScreensSpec.kt` добавить импорт `io.github.nakulov.strata.sample.palette.main.router.PaletteRoute`
- [x] 2. Минимальный код: перенести файлы; в `PaletteScreens.kt` добавить импорты

```kotlin
import io.github.nakulov.strata.sample.palette.main.PaletteScreen
import io.github.nakulov.strata.sample.palette.main.router.PaletteRoute
```

  В обоих `DemoScreens.kt` импорт `…palette.PaletteRoute` заменить на `…palette.main.router.PaletteRoute`.
- [x] 3. Запустить `./gradlew :sample:palette:check` — `BUILD SUCCESSFUL`
- [x] 4. Запустить `./gradlew :sample:app-desktop:check :sample:app-android:assembleDebug` — `BUILD SUCCESSFUL`
- [x] 5. Коммит — тест и код вместе

### Приёмка
- [x] Запустить `./gradlew build` — `BUILD SUCCESSFUL`
- [x] Что даёт этот PR — проверено: в корне `palette` остался только `PaletteScreens.kt`
- [x] Крайние случаи обработаны: содержимое перенесённых файлов, кроме `package` и `import`, не менялось

## PR 3: оболочка `wizard` по правилу
**Объём:** `sample/wizard-api` — результат; `sample/wizard` — раскладка и маршруты; ≈ 18 файлов без чистых переносов

### Задача 5: Модуль `wizard-api`
- Создать: `sample/wizard-api/build.gradle.kts` — сборка модуля
- Перенести: `sample/wizard/src/commonMain/kotlin/io/github/nakulov/strata/sample/wizard/WizardResult.kt` → `sample/wizard-api/src/commonMain/kotlin/io/github/nakulov/strata/sample/wizard/api/model/WizardResult.kt`
- Создать: `sample/wizard-api/src/desktopTest/kotlin/io/github/nakulov/strata/sample/wizard/api/model/WizardResultSpec.kt` — формат результата
- Создать: `sample/wizard-api/src/desktopTest/resources/wizard/result.json` — образец
- Изменить: `settings.gradle.kts`, `sample/wizard/build.gradle.kts` — модуль и зависимость
- Изменить (добавить импорт `WizardResult`): `WizardRoute.kt`, `WizardRouter.kt`, `WizardScreens.kt`, `WizardRouterSpec.kt`

- [x] 1. Тест: результат читается и пишется в прежнем формате

```kotlin
package io.github.nakulov.strata.sample.wizard.api.model

import io.github.nakulov.kotestkit.serialization.withJson
import io.kotest.core.spec.style.BehaviorSpec

class WizardResultSpec : BehaviorSpec({
    // Незабранный результат попадает в сохранённое дерево: образец ловит смену формата.
    withJson {
        shouldDecodeTest(resource = "wizard/result.json", expected = WizardResult(marks = 2))
        shouldEncodeTest(value = WizardResult(marks = 2), resource = "wizard/result.json")
    }
})
```

`wizard/result.json`:
```json
{
  "marks": 2
}
```

- [x] 2. Минимальный код
  - В `settings.gradle.kts` после `include(":sample:wizard")` добавить `include(":sample:wizard-api")`.
  - `sample/wizard-api/build.gradle.kts`:

```kotlin
plugins {
    alias(libs.plugins.strata.sample.library)
    alias(libs.plugins.strata.serialization)
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            // Результат наследует базу навигации: вызывающий видит её через api этого модуля.
            api(projects.strataNavigation)
        }
        getByName(/* name = */ "desktopTest").dependencies {
            implementation(libs.kotestkit.serialization)
            implementation(libs.kotlinx.serialization.json)
        }
    }
}

// Порог — замер (KT-TEST-7): поднимается, не снижается. Не покрыт геттер marks: тест образца читает поле напрямую,
// а тест только ради геттера ничего не проверяет.
standards {
    coverageMinBound = 75
}
```

  - Перенести `WizardResult.kt`, пакет — `io.github.nakulov.strata.sample.wizard.api.model`.
  - В `sample/wizard/build.gradle.kts` после `api(projects.strataNavigation)` добавить:

```kotlin
            // WizardResult приходит экрану, который открыл мастер.
            api(projects.sample.wizardApi)
```

  - В четырёх файлах добавить импорт `io.github.nakulov.strata.sample.wizard.api.model.WizardResult`.
- [x] 3. Запустить `./gradlew :sample:wizard-api:check` — `BUILD SUCCESSFUL`; порог — по «Техническим деталям»
- [x] 4. Запустить `./gradlew :sample:wizard:check` — `BUILD SUCCESSFUL`
- [x] 5. Коммит — тест и код вместе

### Задача 6: `wizard` по правилу
Базовая папка кода — `sample/wizard/src/commonMain/kotlin/io/github/nakulov/strata/sample/wizard/`, тестов — `sample/wizard/src/desktopTest/kotlin/io/github/nakulov/strata/sample/wizard/`.

Перенос, код:

| Откуда | Куда |
|--------|------|
| `WizardShellScreen.kt` | `shell/WizardShellScreen.kt` |
| `WizardShell.kt` | `shell/WizardShell.kt` |
| `WizardFeature.kt` | `shell/feature/wizard/WizardFeature.kt` |
| `WizardActor.kt` | `shell/feature/wizard/WizardActor.kt` |
| `WizardAction.kt` | `shell/feature/wizard/model/WizardAction.kt` — правка |
| `WizardState.kt` | `shell/feature/wizard/model/WizardState.kt` |
| `WizardSaver.kt` | `shell/feature/wizard/saving/WizardSaver.kt` |
| `WizardRouter.kt` | `shell/router/WizardRouter.kt` — правка |
| `WizardNavigation.kt` | `shell/router/WizardNavigation.kt` — правка |
| `WizardRoute.kt` | `shell/router/WizardRoute.kt` — правка |
| `WizardViewModel.kt` | `shell/viewmodel/WizardViewModel.kt` |
| `WizardShellView.kt` | `shell/view/WizardShellView.kt` |
| `WizardViewState.kt` | `shell/view/model/WizardViewState.kt` |
| `WizardStep.kt` | `step/WizardStep.kt` — правка |

Перенос, тесты:

| Откуда | Куда |
|--------|------|
| `WizardFeatureSpec.kt` | `shell/feature/wizard/WizardFeatureSpec.kt` — правка |
| `WizardSaverSpec.kt` | `shell/feature/wizard/saving/WizardSaverSpec.kt` |
| `WizardRouterSpec.kt` | `shell/router/WizardRouterSpec.kt` — правка |
| `WizardViewModelSpec.kt` | `shell/viewmodel/WizardViewModelSpec.kt` |

- Создать: `step/router/WizardStepRoute.kt` — маршруты шагов
- Изменить: `WizardScreens.kt`, тест `ResultTestScreen.kt`, два `DemoScreens.kt` — новые маршруты
- Остаются в корне тестов: `WizardScreensSpec.kt`, `WizardScreensSpecData.kt`, `HostTestRoute.kt`

- [x] 1. Тест: перенести спеки и сменить маршруты, проверки прежние
  - `WizardFeatureSpec.kt`, `WizardRouterSpec.kt`: `WizardRoute.Second` → `WizardStepRoute.Second`, импорт `io.github.nakulov.strata.sample.wizard.step.router.WizardStepRoute`.
  - `ResultTestScreen.kt`: `WizardRoute.Container` → `WizardRoute`, импорт `io.github.nakulov.strata.sample.wizard.shell.router.WizardRoute`.
- [x] 2. Минимальный код: перенести файлы, затем правки

`shell/router/WizardRoute.kt`:
```kotlin
package io.github.nakulov.strata.sample.wizard.shell.router

import io.github.nakulov.strata.navigation.ResultRoute
import io.github.nakulov.strata.sample.wizard.api.model.WizardResult
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** Маршрут примера «мастер»: контейнер шагов, закрывается результатом [WizardResult]. */
@Serializable
@SerialName("wizard")
data object WizardRoute : ResultRoute<WizardResult>
```

`step/router/WizardStepRoute.kt`:
```kotlin
package io.github.nakulov.strata.sample.wizard.step.router

import io.github.nakulov.strata.navigation.Route
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// Без @Serializable у родителя: Screens сохраняет маршруты полиморфно по классам экранов. Имена — с префиксом
// модуля: Screens приложения держит маршруты всех примеров.
internal sealed interface WizardStepRoute : Route {

    @Serializable
    @SerialName("wizard_first")
    data object First : WizardStepRoute

    @Serializable
    @SerialName("wizard_second")
    data object Second : WizardStepRoute

    @Serializable
    @SerialName("wizard_third")
    data object Third : WizardStepRoute
}
```

`shell/feature/wizard/model/WizardAction.kt`:
```kotlin
package io.github.nakulov.strata.sample.wizard.shell.feature.wizard.model

import io.github.nakulov.strata.core.action.Action
import io.github.nakulov.strata.core.action.Wish
import io.github.nakulov.strata.navigation.Route

internal sealed interface WizardAction : Action {

    data object Mark : WizardAction, Wish

    // Route, а не маршрут шага: оболочка не зависит от экранов, которые стоят внутри неё.
    data class Open(
        val step: Route,
    ) : WizardAction,
        Wish

    data object Finish : WizardAction, Wish
}
```

`shell/router/WizardNavigation.kt`:
```kotlin
package io.github.nakulov.strata.sample.wizard.shell.router

import io.github.nakulov.strata.navigation.Route
import io.github.nakulov.strata.screen.news.NavigationNews

internal sealed interface WizardNavigation : NavigationNews {

    data class OpenStep(
        val step: Route,
    ) : WizardNavigation

    data class Finished(
        val marks: Int,
    ) : WizardNavigation
}
```

  - `shell/router/WizardRouter.kt`: `private fun openStep(step: WizardRoute)` → `private fun openStep(step: Route)`, импорт `io.github.nakulov.strata.navigation.Route`.
  - `step/WizardStep.kt`: `next: WizardRoute?` → `next: WizardStepRoute?` в `WizardStep` и `goNext`, импорт `io.github.nakulov.strata.sample.wizard.step.router.WizardStepRoute`.

`WizardScreens.kt`:
```kotlin
package io.github.nakulov.strata.sample.wizard

import io.github.nakulov.strata.navigation.screen.DialogPresentation
import io.github.nakulov.strata.navigation.screen.ScreenFactory
import io.github.nakulov.strata.navigation.screen.container
import io.github.nakulov.strata.navigation.screen.screen
import io.github.nakulov.strata.sample.wizard.api.model.WizardResult
import io.github.nakulov.strata.sample.wizard.shell.WizardShell
import io.github.nakulov.strata.sample.wizard.shell.router.WizardRoute
import io.github.nakulov.strata.sample.wizard.step.WizardStep
import io.github.nakulov.strata.sample.wizard.step.router.WizardStepRoute

private const val FIRST_TITLE = "Шаг 1"
private const val SECOND_TITLE = "Шаг 2"
private const val THIRD_TITLE = "Шаг 3"

/**
 * Экраны примера «мастер» для `Screens` приложения; пример открывается маршрутом [WizardRoute] и закрывается
 * результатом [WizardResult] экрану под ним: три шага на общей фиче, второй — диалог.
 */
fun createWizardScreens(): Set<ScreenFactory<*>> {
    return setOf(
        createContainer(),
        screen<WizardStepRoute.First> { _, parent ->
            WizardStep(
                title = FIRST_TITLE,
                next = WizardStepRoute.Second,
                parent = parent,
            )
        },
        screen<WizardStepRoute.Second>(presentation = DialogPresentation()) { _, parent ->
            WizardStep(
                title = SECOND_TITLE,
                next = WizardStepRoute.Third,
                parent = parent,
            )
        },
        screen<WizardStepRoute.Third> { _, parent ->
            WizardStep(
                title = THIRD_TITLE,
                next = null,
                parent = parent,
            )
        },
    )
}

private fun createContainer(): ScreenFactory<WizardRoute> {
    return container<WizardRoute, WizardResult>(
        tabsFunction = { _ -> listOf(WizardStepRoute.First) },
    ) { _, scope -> WizardShell(scope) }
}
```

  - Оба `DemoScreens.kt`: импорт `…wizard.WizardRoute` → `…wizard.shell.router.WizardRoute`; `WizardRoute.Container` → `WizardRoute`.
- [x] 3. Запустить `./gradlew :sample:wizard:check` — `BUILD SUCCESSFUL`
- [x] 4. Запустить `./gradlew :sample:app-desktop:check :sample:app-android:assembleDebug` — `BUILD SUCCESSFUL`
- [x] 5. Коммит — тест и код вместе

### Приёмка
- [x] Запустить `./gradlew build` — `BUILD SUCCESSFUL`
- [x] Что даёт этот PR — проверено: в корне `wizard` остался только `WizardScreens.kt`
- [x] Крайние случаи обработаны: в `shell/` нет импортов из `step/`; `@SerialName` маршрутов прежние (`wizard`, `wizard_first`, `wizard_second`, `wizard_third`)

## PR 4: `session` по правилу
**Объём:** `sample/app-android` — перенос сессии и `MainActivity`; ≈ 1 файл без чистых переносов

### Задача 7: `session` по правилу
Базовая папка — `sample/app-android/src/main/kotlin/io/github/nakulov/strata/sample/app/android/`.

Тест: не применим — переносятся только `package` и `import`, у модуля приложения тестов и detekt нет; проверка — сборка.

Перенос:

| Откуда | Куда |
|--------|------|
| `MainActivity.kt` | `session/MainActivity.kt` |
| `session/SessionFeature.kt` | `session/feature/session/SessionFeature.kt` |
| `session/SessionActor.kt` | `session/feature/session/SessionActor.kt` |
| `session/SessionReducer.kt` | `session/feature/session/SessionReducer.kt` |
| `session/SessionAction.kt` | `session/feature/session/model/SessionAction.kt` |
| `session/SessionState.kt` | `session/feature/session/model/SessionState.kt` |
| `session/SessionSaver.kt` | `session/feature/session/saving/SessionSaver.kt` |
| `session/SessionSaved.kt` | `session/feature/session/saving/SessionSaved.kt` |
| `session/SessionRouter.kt` | `session/router/SessionRouter.kt` |
| `session/SessionNavigation.kt` | `session/router/SessionNavigation.kt` |
| `session/PaymentLauncher.kt` | `session/router/PaymentLauncher.kt` |
| `session/SessionViewModel.kt` | `session/viewmodel/SessionViewModel.kt` |
| `session/SessionView.kt` | `session/view/SessionView.kt` |
| `session/SessionActions.kt` | `session/view/SessionActions.kt` |
| `session/SessionViewState.kt` | `session/view/model/SessionViewState.kt` |

- Изменить: `sample/app-android/src/main/AndroidManifest.xml:6` — имя Activity

- [x] 1. Перенести файлы по таблице
- [x] 2. В манифесте `android:name=".MainActivity"` → `android:name=".session.MainActivity"`
- [x] 3. Запустить `./gradlew :sample:app-android:build` — `BUILD SUCCESSFUL`
- [x] 4. Коммит

### Приёмка
- [x] Запустить `./gradlew build` — `BUILD SUCCESSFUL`
- [x] Что даёт этот PR — проверено: в папке `session` из файлов только `MainActivity.kt`, остальное — в пакетах
- [x] Крайние случаи обработаны: `MainActivity` в манифесте указана по новому пути, запуск приложения — в «После завершения»

## PR 5: счётчик открывает выбор через контракт
**Объём:** `sample/counter-api` — контракт; `sample/app-android` — Router и регистрация; ≈ 11 файлов

### Задача 8: Модуль `counter-api`
- Создать: `sample/counter-api/build.gradle.kts` — сборка модуля
- Создать: `sample/counter-api/src/commonMain/kotlin/io/github/nakulov/strata/sample/counter/api/CounterPickerContract.kt` — открытие выбора числа; вход: `createRoute(): Route`
- Создать: `sample/counter-api/src/commonMain/kotlin/io/github/nakulov/strata/sample/counter/api/model/CounterPickerResult.kt` — выбранное число
- Создать: `sample/counter-api/src/desktopTest/kotlin/io/github/nakulov/strata/sample/counter/api/model/CounterPickerResultSpec.kt` — формат результата
- Создать: `sample/counter-api/src/desktopTest/resources/counter/picked.json` — образец
- Изменить: `settings.gradle.kts` — модуль

- [x] 1. Тест: формат результата

```kotlin
package io.github.nakulov.strata.sample.counter.api.model

import io.github.nakulov.kotestkit.serialization.withJson
import io.kotest.core.spec.style.BehaviorSpec

class CounterPickerResultSpec : BehaviorSpec({
    // Незабранный результат попадает в сохранённое дерево: образец ловит смену формата.
    withJson {
        shouldDecodeTest(resource = "counter/picked.json", expected = CounterPickerResult(id = 42L))
        shouldEncodeTest(value = CounterPickerResult(id = 42L), resource = "counter/picked.json")
    }
})
```

`counter/picked.json`:
```json
{
  "id": 42
}
```

- [x] 2. Минимальный код
  - В `settings.gradle.kts` после `include(":sample:app-desktop")` добавить `include(":sample:counter-api")`.
  - `sample/counter-api/build.gradle.kts`:

```kotlin
plugins {
    alias(libs.plugins.strata.sample.library)
    alias(libs.plugins.strata.serialization)
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            // Контракт и результат наследуют базы навигации: вызывающий видит их через api этого модуля.
            api(projects.strataNavigation)
        }
        getByName(/* name = */ "desktopTest").dependencies {
            implementation(libs.kotestkit.serialization)
            implementation(libs.kotlinx.serialization.json)
        }
    }
}

// Порог — замер (KT-TEST-7): поднимается, не снижается. Не покрыт геттер id: тест образца читает поле напрямую,
// а тест только ради геттера ничего не проверяет.
standards {
    coverageMinBound = 75
}
```

`CounterPickerContract.kt`:
```kotlin
package io.github.nakulov.strata.sample.counter.api

import io.github.nakulov.strata.navigation.contract.ResultScreenContract
import io.github.nakulov.strata.sample.counter.api.model.CounterPickerResult

/**
 * Выбор числа для счётчика: экран выбора даёт приложение, счётчик знает только контракт. Результат —
 * [CounterPickerResult] в `Router.onResult` счётчика.
 */
fun interface CounterPickerContract : ResultScreenContract<Unit, CounterPickerResult>
```

`CounterPickerResult.kt`:
```kotlin
package io.github.nakulov.strata.sample.counter.api.model

import io.github.nakulov.strata.navigation.NavigationResult
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** Число, выбранное для счётчика. */
@Serializable
@SerialName("counter_picked")
data class CounterPickerResult(
    @SerialName("id")
    val id: Long,
) : NavigationResult
```

- [x] 3. Запустить `./gradlew :sample:counter-api:check` — `BUILD SUCCESSFUL`; порог — по «Техническим деталям»
- [x] 4. Коммит — тест и код вместе

### Задача 9: `CounterRouter` на контракте
Базовая папка — `sample/app-android/src/main/kotlin/io/github/nakulov/strata/sample/app/android/`.
- Изменить: `counter/CounterRouter.kt`, `counter/CounterScreen.kt` — контракт параметром
- Изменить: `navigation/DemoRoute.kt`, `navigation/DemoScreens.kt` — экран выбора числа
- Изменить: `sample/app-android/build.gradle.kts` — зависимость

Тест: в этом PR не применим — у `app-android` нет тестов. Спека `CounterRouterSpec` появляется вместе с модулем в задаче 11: модуль нельзя создать раньше, пока счётчик знает `DemoRoute`.

- [x] 1. В `sample/app-android/build.gradle.kts` перед `implementation(projects.sample.listDetail)` добавить `implementation(projects.sample.counterApi)`
- [x] 2. Код

`counter/CounterRouter.kt`:
```kotlin
package io.github.nakulov.strata.sample.app.android.counter

import io.github.nakulov.strata.navigation.NavigationResult
import io.github.nakulov.strata.navigation.command.NavigationCommand
import io.github.nakulov.strata.navigation.contract.createRoute
import io.github.nakulov.strata.navigation.holder.Navigator
import io.github.nakulov.strata.sample.counter.api.CounterPickerContract
import io.github.nakulov.strata.sample.counter.api.model.CounterPickerResult
import io.github.nakulov.strata.screen.log.StrataScreenLogger
import io.github.nakulov.strata.screen.news.Router

// Router счётчика: выбор числа — экран приложения, открывается через контракт; его результат — в действия.
class CounterRouter(
    private val navigator: Navigator,
    logger: StrataScreenLogger,
    private val picker: CounterPickerContract,
) : Router<CounterNavigation, CounterActions>(
    navigationClass = CounterNavigation::class,
    logger = logger,
) {

    override fun onNavigation(news: CounterNavigation) {
        when (news) {
            is CounterNews.OpenPicker -> navigator.execute(NavigationCommand.Push(route = picker.createRoute()))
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

  - `counter/CounterScreen.kt`: параметр `private val picker: CounterPickerContract` после `context: Context`, импорт контракта, `createRouter`:

```kotlin
    override fun createRouter(navigator: Navigator, logger: StrataScreenLogger): CounterRouter {
        return CounterRouter(
            navigator,
            logger,
            picker,
        )
    }
```

  - `navigation/DemoRoute.kt`: после `Picker` добавить, с импортом `io.github.nakulov.strata.sample.counter.api.model.CounterPickerResult`:

```kotlin
    @Serializable
    @SerialName("counter_picker")
    data object CounterPicker : DemoRoute, ResultRoute<CounterPickerResult>
```

  - `navigation/DemoScreens.kt`: импорты `CounterPickerContract` и `CounterPickerResult`; в `demoScreens` после `createPickerScreen()` — `createCounterPickerScreen()`; `createCounterScreen()` заменить и добавить экран выбора:

```kotlin
// Выбор числа для счётчика: тот же диалог, что у главного экрана, но с результатом контракта счётчика.
private fun createCounterPickerScreen(): ScreenFactory<DemoRoute.CounterPicker> {
    return screen<DemoRoute.CounterPicker, CounterPickerResult>(presentation = DialogPresentation()) { _ ->
        DemoScreen(
            title = PICKER_TITLE,
            actions = mapOf(
                PICK + PICKED_ID to NavigationCommand.Pop(result = CounterPickerResult(id = PICKED_ID)),
            ),
        )
    }
}

// Экран — в remember: при перекомпоновке родителя View не создаётся заново.
private fun createCounterScreen(): ScreenFactory<DemoRoute.Counter> {
    val picker = CounterPickerContract { _ -> DemoRoute.CounterPicker }
    return screen<DemoRoute.Counter> { _ ->
        val context = LocalContext.current
        val counterScreen = remember(context) { CounterScreen(context, picker) }
        counterScreen.Content()
    }
}
```

- [x] 3. Запустить `./gradlew :sample:app-android:build` — `BUILD SUCCESSFUL`
- [x] 4. Коммит

### Приёмка
- [x] Запустить `./gradlew build` — `BUILD SUCCESSFUL`
- [x] Что даёт этот PR — проверено: в папке `counter` нет импортов `DemoRoute` и `DemoResult`
- [x] Крайние случаи обработаны: главный экран по-прежнему открывает `DemoRoute.Picker` и получает `DemoResult`
- [x] Вручную, на устройстве, до слияния PR — проверяет пользователь: спек у `app-android` нет. «Экран Strata: счётчик» → «Выбрать в диалоге» → «Выбрать 42» — «Счёт: 42» — ✋ вручную: не автоматизируется, проверяет человек

## PR 6: `counter` по правилу
**Объём:** `sample/app-android/.../counter` — пакеты, `internal`, News по зонам, обёртка тоста; ≈ 18 файлов

### Задача 10: `counter` по правилу
Базовая папка — `sample/app-android/src/main/kotlin/io/github/nakulov/strata/sample/app/android/counter/`.

Тест: не применим — у `app-android` нет тестов; поведение закрывают спеки задачи 11. Форматирование — сразу по detekt модулей: в задаче 11 файлы попадут под проверку.

Перенос, во всех файлах правка — объявление верхнего уровня получает `internal`:

| Откуда | Куда |
|--------|------|
| `CounterScreen.kt` | `main/CounterScreen.kt` — код ниже |
| `CounterFeature.kt` | `main/feature/counter/CounterFeature.kt` — код ниже |
| `CounterActor.kt` | `main/feature/counter/CounterActor.kt` — код ниже |
| `CounterReducer.kt` | `main/feature/counter/CounterReducer.kt` |
| `CounterAction.kt` | `main/feature/counter/model/CounterAction.kt` — код ниже |
| `CounterState.kt` | `main/feature/counter/model/CounterState.kt` |
| `CounterSaver.kt` | `main/feature/counter/saving/CounterSaver.kt` |
| `CounterSaved.kt` | `main/feature/counter/saving/CounterSaved.kt` |
| `CounterRouter.kt` | `main/router/CounterRouter.kt` — правка ниже |
| `CounterNavigation.kt` | `main/router/CounterNavigation.kt` — код ниже |
| `CounterViewModel.kt` | `main/viewmodel/CounterViewModel.kt` — правка ниже |
| `CounterView.kt` | `main/view/CounterView.kt` — код ниже |
| `CounterActions.kt` | `main/view/CounterActions.kt` |
| `CounterViewState.kt` | `main/view/model/CounterViewState.kt` |

- Создать: `main/view/model/CounterEvent.kt` — события View
- Создать: `main/view/SavedCountNotice.kt` — показ сохранённого счёта; вход: `show(count: Int)`
- Создать: `main/view/ToastSavedCountNotice.kt` — показ тостом
- Удалить: `CounterNews.kt`
- Изменить: `../navigation/DemoScreens.kt` — сборка `CounterScreen` с обёрткой тоста

- [x] 1. Перенести файлы, добавить `internal`, создать и заменить:

`main/router/CounterNavigation.kt`:
```kotlin
package io.github.nakulov.strata.sample.app.android.counter.main.router

import io.github.nakulov.strata.screen.news.NavigationNews

internal sealed interface CounterNavigation : NavigationNews {

    data object OpenPicker : CounterNavigation
}
```

`main/view/model/CounterEvent.kt`:
```kotlin
package io.github.nakulov.strata.sample.app.android.counter.main.view.model

import io.github.nakulov.strata.screen.news.ViewNews

internal sealed interface CounterEvent : ViewNews {

    data class Saved(
        val count: Int,
    ) : CounterEvent
}
```

`main/feature/counter/model/CounterAction.kt`:
```kotlin
package io.github.nakulov.strata.sample.app.android.counter.main.feature.counter.model

import io.github.nakulov.strata.core.action.Action
import io.github.nakulov.strata.core.action.Wish

internal sealed interface CounterAction : Action {

    data object Increment : CounterAction, Wish

    data class Pick(
        val count: Int,
    ) : CounterAction,
        Wish

    data class Record(
        val entry: String,
    ) : CounterAction,
        Wish

    data object Save : CounterAction, Wish

    data object OpenPicker : CounterAction, Wish
}
```

`main/feature/counter/CounterActor.kt`:
```kotlin
package io.github.nakulov.strata.sample.app.android.counter.main.feature.counter

import io.github.nakulov.strata.core.actor.Actor
import io.github.nakulov.strata.core.actor.Strategy
import io.github.nakulov.strata.sample.app.android.counter.main.feature.counter.model.CounterAction
import io.github.nakulov.strata.sample.app.android.counter.main.feature.counter.model.CounterState
import kotlinx.coroutines.flow.flowOf

// Демо без загрузки: Effect — само действие.
internal class CounterActor : Actor<CounterAction, CounterState, CounterAction>() {

    init {
        passThrough<CounterAction.Increment>()
        passThrough<CounterAction.Pick>()
        passThrough<CounterAction.Record>()
        passThrough<CounterAction.Save>()
        passThrough<CounterAction.OpenPicker>()
    }

    private inline fun <reified A : CounterAction> passThrough() {
        on<A>(
            strategy = Strategy.Sequential,
            errorFunction = { _ -> null },
        ) { action, _ -> flowOf(action) }
    }
}
```

`main/feature/counter/CounterFeature.kt`:
```kotlin
package io.github.nakulov.strata.sample.app.android.counter.main.feature.counter

import io.github.nakulov.strata.core.Feature
import io.github.nakulov.strata.core.processor.Reaction
import io.github.nakulov.strata.sample.app.android.counter.main.feature.counter.model.CounterAction
import io.github.nakulov.strata.sample.app.android.counter.main.feature.counter.model.CounterState
import io.github.nakulov.strata.sample.app.android.counter.main.feature.counter.saving.CounterSaver
import io.github.nakulov.strata.sample.app.android.counter.main.router.CounterNavigation
import io.github.nakulov.strata.sample.app.android.counter.main.view.model.CounterEvent

// News — Any: навигация и событие View — разные типы, общий маркер News появится в #144.
internal class CounterFeature :
    Feature<CounterAction, CounterState, CounterAction, Any>(
        initialState = CounterState(count = 0, visibilityLog = emptyList()),
        actor = CounterActor(),
        reducer = CounterReducer,
        postProcessor = { state, effect ->
            when (effect) {
                is CounterAction.Save -> listOf(Reaction.Out(news = CounterEvent.Saved(count = state.count)))
                is CounterAction.OpenPicker -> listOf(Reaction.Out(news = CounterNavigation.OpenPicker))
                else -> emptyList()
            }
        },
        saver = CounterSaver(),
    )
```

`main/CounterScreen.kt`:
```kotlin
package io.github.nakulov.strata.sample.app.android.counter.main

import io.github.nakulov.strata.navigation.holder.Navigator
import io.github.nakulov.strata.sample.app.android.counter.main.feature.counter.CounterFeature
import io.github.nakulov.strata.sample.app.android.counter.main.router.CounterRouter
import io.github.nakulov.strata.sample.app.android.counter.main.view.CounterActions
import io.github.nakulov.strata.sample.app.android.counter.main.view.CounterView
import io.github.nakulov.strata.sample.app.android.counter.main.view.SavedCountNotice
import io.github.nakulov.strata.sample.app.android.counter.main.view.model.CounterEvent
import io.github.nakulov.strata.sample.app.android.counter.main.view.model.CounterViewState
import io.github.nakulov.strata.sample.app.android.counter.main.viewmodel.CounterViewModel
import io.github.nakulov.strata.sample.counter.api.CounterPickerContract
import io.github.nakulov.strata.screen.host.StrataScreen
import io.github.nakulov.strata.screen.log.StrataScreenLogger
import io.github.nakulov.strata.screen.view.StrataView

internal class CounterScreen(
    private val picker: CounterPickerContract,
    notice: SavedCountNotice,
) : StrataScreen<CounterViewState, CounterEvent, CounterActions, CounterRouter, CounterViewModel>(
    viewModelClass = CounterViewModel::class,
) {

    override val view: StrataView<CounterViewState, CounterEvent, CounterActions> = CounterView(notice)

    override fun createViewModel(): CounterViewModel {
        return CounterViewModel(CounterFeature())
    }

    override fun createRouter(navigator: Navigator, logger: StrataScreenLogger): CounterRouter {
        return CounterRouter(
            navigator,
            logger,
            picker,
        )
    }
}
```

  - `main/router/CounterRouter.kt`: `is CounterNews.OpenPicker` → `is CounterNavigation.OpenPicker`.
  - `main/viewmodel/CounterViewModel.kt`: `StrataViewModel<CounterViewState, CounterNews.Saved, …>` → `StrataViewModel<CounterViewState, CounterEvent, …>`; `eventClass = CounterNews.Saved::class` → `eventClass = CounterEvent::class`.

`main/view/SavedCountNotice.kt`:
```kotlin
package io.github.nakulov.strata.sample.app.android.counter.main.view

// Показ счёта поверх экрана — системный вызов платформы: View знает только этот интерфейс.
internal fun interface SavedCountNotice {

    fun show(count: Int)
}
```

`main/view/ToastSavedCountNotice.kt`:
```kotlin
package io.github.nakulov.strata.sample.app.android.counter.main.view

import android.content.Context
import android.widget.Toast

private const val SAVED_PREFIX = "Счёт сейчас: "

internal class ToastSavedCountNotice(
    private val context: Context,
) : SavedCountNotice {

    override fun show(count: Int) {
        Toast.makeText(
            context,
            SAVED_PREFIX + count,
            Toast.LENGTH_SHORT,
        )
            .show()
    }
}
```

`main/view/CounterView.kt`:
```kotlin
package io.github.nakulov.strata.sample.app.android.counter.main.view

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import io.github.nakulov.strata.sample.app.android.counter.main.view.model.CounterEvent
import io.github.nakulov.strata.sample.app.android.counter.main.view.model.CounterViewState
import io.github.nakulov.strata.screen.view.StrataView

private const val SCREEN_PADDING = 16
private const val COUNT_PREFIX = "Счёт: "
private const val INCREMENT = "Плюс один"
private const val SAVE = "Показать тост"
private const val PICK = "Выбрать в диалоге"

internal class CounterView(
    private val notice: SavedCountNotice,
) : StrataView<CounterViewState, CounterEvent, CounterActions>() {

    @Composable
    override fun Content(state: CounterViewState, actions: CounterActions) {
        val visibilityLog = state.visibilityLog
        Column(
            modifier = Modifier.background(Color.White)
                .padding(all = SCREEN_PADDING.dp),
        ) {
            BasicText(text = COUNT_PREFIX + state.count)
            BasicText(text = INCREMENT, modifier = Modifier.clickable { actions.increment() })
            BasicText(text = SAVE, modifier = Modifier.clickable { actions.save() })
            BasicText(text = PICK, modifier = Modifier.clickable { actions.openPicker() })
            visibilityLog.forEach { entry -> BasicText(text = entry) }
        }
    }

    override suspend fun onEvent(event: CounterEvent) {
        when (event) {
            is CounterEvent.Saved -> notice.show(event.count)
        }
    }
}
```

  - `../navigation/DemoScreens.kt`: импорт `…counter.CounterScreen` → `…counter.main.CounterScreen`, добавить импорт `…counter.main.view.ToastSavedCountNotice`; в `createCounterScreen()`:

```kotlin
        val counterScreen = remember(context) { CounterScreen(picker, ToastSavedCountNotice(context)) }
```

- [x] 2. Запустить `./gradlew :sample:app-android:build` — `BUILD SUCCESSFUL`
- [x] 3. Коммит

### Приёмка
- [x] Запустить `./gradlew build` — `BUILD SUCCESSFUL`
- [x] Что даёт этот PR — проверено: в папке `counter` только `main/`, `CounterNews` нет, `Context` и `Toast` — только в `ToastSavedCountNotice`
- [x] Крайние случаи обработаны: `when` по `CounterNavigation` и `CounterEvent` без `else`

## PR 7: `counter` отдельным модулем
**Объём:** `sample/counter` — модуль, спеки; `sample/app-android` — подключение; ≈ 17 файлов без чистых переносов

### Задача 11: Модуль `counter` со спеками
Папка-источник `A` — `sample/app-android/src/main/kotlin/io/github/nakulov/strata/sample/app/android/`.
Папки модуля: `C` — `sample/counter/src/commonMain/kotlin/io/github/nakulov/strata/sample/counter/`, `D` — `sample/counter/src/androidMain/kotlin/io/github/nakulov/strata/sample/counter/`, `T` — `sample/counter/src/desktopTest/kotlin/io/github/nakulov/strata/sample/counter/`.

- Перенести: `A/counter/main/view/ToastSavedCountNotice.kt` → `D/main/view/ToastSavedCountNotice.kt`, остальное дерево `A/counter/main/` → `C/main/`; в `package` и `import` `io.github.nakulov.strata.sample.app.android.counter` → `io.github.nakulov.strata.sample.counter`
- Создать: `sample/counter/build.gradle.kts` — сборка модуля
- Создать: `C/main/router/CounterRoute.kt` — маршрут экрана
- Создать: `D/CounterScreens.kt` — вход модуля: `createCounterScreens(picker: CounterPickerContract): Set<ScreenFactory<*>>`
- Создать: `T/main/feature/counter/CounterFeatureSpec.kt`, `T/main/feature/counter/CounterFeatureSpecData.kt`, `T/main/feature/counter/saving/CounterSaverSpec.kt`, `T/main/router/CounterRouterSpec.kt`, `T/main/router/CounterRouterSpecData.kt`, `T/main/router/CounterForeignResult.kt`, `T/main/viewmodel/CounterViewModelSpec.kt`, `T/main/CounterScreenSpec.kt`, `T/main/CounterScreenSpecData.kt`, `T/main/CounterPickerTestRoute.kt`
- Изменить: `settings.gradle.kts`, `sample/app-android/build.gradle.kts`, `A/navigation/DemoRoute.kt`, `A/navigation/DemoScreens.kt`

- [x] 1. Тесты

`CounterFeatureSpecData.kt`:
```kotlin
package io.github.nakulov.strata.sample.counter.main.feature.counter

// Запись журнала видимости при создании экрана: общая для спек фичи, сохранения и ViewModel.
const val CREATED_ENTRY = "onCreate"
```

`CounterFeatureSpec.kt`:
```kotlin
package io.github.nakulov.strata.sample.counter.main.feature.counter

import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.strata.core.accept
import io.github.nakulov.strata.core.test.test
import io.github.nakulov.strata.sample.counter.main.feature.counter.model.CounterAction
import io.github.nakulov.strata.sample.counter.main.feature.counter.model.CounterState
import io.github.nakulov.strata.sample.counter.main.router.CounterNavigation
import io.github.nakulov.strata.sample.counter.main.view.model.CounterEvent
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
class CounterFeatureSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    val newsConsumer = mockk<(List<Any>) -> Unit> {
        justRun { this@mockk(any()) }
    }
    val feature = CounterFeature()

    given(name = "плюс один и показ счёта") {
        `when` {
            runTest {
                feature.test(this) { news ->
                    accept(CounterAction.Increment)
                    accept(CounterAction.Save)
                    advanceUntilIdle()
                    newsConsumer(news)
                }
            }
            then {
                verifySequence { newsConsumer(listOf(CounterEvent.Saved(count = 1))) }
                feature.state
                    .value shouldBe CounterState(count = 1, visibilityLog = emptyList())
            }
        }
    }

    given(name = "открыт выбор") {
        `when` {
            runTest {
                feature.test(this) { news ->
                    accept(CounterAction.OpenPicker)
                    advanceUntilIdle()
                    newsConsumer(news)
                }
            }
            then {
                verifySequence { newsConsumer(listOf(CounterNavigation.OpenPicker)) }
            }
        }
    }

    given(name = "выбрано число, записана видимость") {
        `when` {
            runTest {
                feature.test(this) { news ->
                    accept(CounterAction.Pick(count = 42))
                    accept(CounterAction.Record(entry = CREATED_ENTRY))
                    advanceUntilIdle()
                    newsConsumer(news)
                }
            }
            then {
                verifySequence { newsConsumer(emptyList()) }
                feature.state
                    .value shouldBe CounterState(count = 42, visibilityLog = listOf(CREATED_ENTRY))
            }
        }
    }
})
```

`CounterSaverSpec.kt`:
```kotlin
package io.github.nakulov.strata.sample.counter.main.feature.counter.saving

import io.github.nakulov.kotestkit.TestOptions
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.strata.sample.counter.main.feature.counter.CREATED_ENTRY
import io.github.nakulov.strata.sample.counter.main.feature.counter.model.CounterState
import io.kotest.core.spec.style.BehaviorSpec

class CounterSaverSpec : BehaviorSpec({
    val saver = CounterSaver()

    shouldReturnTest(
        expected = CounterSaved(count = 2),
        options = TestOptions(name = "save отдаёт счёт без журнала"),
    ) {
        saver.save(CounterState(count = 2, visibilityLog = listOf(CREATED_ENTRY)))
    }

    shouldReturnTest(
        expected = CounterState(count = 3, visibilityLog = emptyList()),
        options = TestOptions(name = "restore берёт сохранённый счёт"),
    ) {
        saver.restore(
            initial = CounterState(count = 0, visibilityLog = emptyList()),
            saved = CounterSaved(count = 3),
        )
    }
})
```

`CounterForeignResult.kt`:
```kotlin
package io.github.nakulov.strata.sample.counter.main.router

import io.github.nakulov.strata.navigation.NavigationResult

// Результат чужого экрана: Router счётчика его не разбирает и пишет предупреждение.
internal data object CounterForeignResult : NavigationResult
```

`CounterRouterSpecData.kt`:
```kotlin
package io.github.nakulov.strata.sample.counter.main.router

const val COUNTER_UNHANDLED_MESSAGE = "CounterRouter: результат не обработан — CounterForeignResult"
```

`CounterRouterSpec.kt`:
```kotlin
package io.github.nakulov.strata.sample.counter.main.router

import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.strata.navigation.command.NavigationCommand
import io.github.nakulov.strata.navigation.test.FakeContractRoute
import io.github.nakulov.strata.navigation.test.RecordingNavigator
import io.github.nakulov.strata.sample.counter.api.CounterPickerContract
import io.github.nakulov.strata.sample.counter.api.model.CounterPickerResult
import io.github.nakulov.strata.sample.counter.main.view.CounterActions
import io.github.nakulov.strata.screen.log.StrataScreenLogger
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.kotest.matchers.shouldBe
import io.mockk.confirmVerified
import io.mockk.mockk
import io.mockk.verifySequence

class CounterRouterSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    val logger = mockk<StrataScreenLogger>(relaxUnitFun = true)
    val actions = mockk<CounterActions>(relaxUnitFun = true)
    val navigator = RecordingNavigator()
    val router = CounterRouter(
        navigator,
        logger,
        CounterPickerContract { input -> FakeContractRoute(input = input) },
    )

    given(name = "открыт выбор") {
        `when` {
            router.onNavigation(CounterNavigation.OpenPicker)
            then {
                navigator.commands shouldBe listOf(
                    NavigationCommand.Push(route = FakeContractRoute(input = Unit)),
                )
            }
        }
    }

    given(name = "выбрано число") {
        `when` {
            router.onResult(CounterPickerResult(id = 42L), actions)
            then {
                verifySequence { actions.applyPicked(id = 42L) }
            }
        }
    }

    given(name = "результат чужого экрана") {
        `when` {
            router.onResult(CounterForeignResult, actions)
            then {
                verifySequence { logger.warn(message = COUNTER_UNHANDLED_MESSAGE) }
                confirmVerified(actions)
            }
        }
    }
})
```

`CounterViewModelSpec.kt`:
```kotlin
package io.github.nakulov.strata.sample.counter.main.viewmodel

import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.strata.navigation.test.FakeContractRoute
import io.github.nakulov.strata.navigation.test.RecordingNavigator
import io.github.nakulov.strata.sample.counter.api.CounterPickerContract
import io.github.nakulov.strata.sample.counter.main.feature.counter.CREATED_ENTRY
import io.github.nakulov.strata.sample.counter.main.feature.counter.CounterFeature
import io.github.nakulov.strata.sample.counter.main.router.CounterRouter
import io.github.nakulov.strata.sample.counter.main.view.model.CounterEvent
import io.github.nakulov.strata.sample.counter.main.view.model.CounterViewState
import io.github.nakulov.strata.screen.log.StrataScreenLogger
import io.github.nakulov.strata.screen.test.ScreenSnapshot
import io.github.nakulov.strata.screen.test.runScreenTest
import io.github.nakulov.strata.screen.viewmodel.VisibilityReason
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.kotest.matchers.shouldBe
import io.mockk.mockk

class CounterViewModelSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    // Мок без заглушек: предупреждение экрана роняет тест.
    val logger = mockk<StrataScreenLogger>()
    val router = CounterRouter(
        RecordingNavigator(),
        logger,
        CounterPickerContract { input -> FakeContractRoute(input = input) },
    )

    given(name = "плюс один и показ счёта") {
        `when` {
            val snapshot = runScreenTest(
                router = router,
                logger = logger,
                viewModelSupplier = { CounterViewModel(CounterFeature()) },
            ) {
                create()
                viewModel.increment()
                viewModel.save()
            }
            then {
                snapshot shouldBe ScreenSnapshot(
                    viewState = CounterViewState(count = 1, visibilityLog = listOf(CREATED_ENTRY)),
                    events = listOf(CounterEvent.Saved(count = 1)),
                )
            }
        }
    }

    given(name = "экран показан и скрыт") {
        `when` {
            val snapshot = runScreenTest(
                router = router,
                logger = logger,
                viewModelSupplier = { CounterViewModel(CounterFeature()) },
            ) {
                create()
                visible()
                hidden(VisibilityReason.AppForeground)
            }
            then {
                snapshot.viewState shouldBe CounterViewState(
                    count = 0,
                    visibilityLog = listOf(
                        CREATED_ENTRY,
                        "onVisible(Navigation)",
                        "onHidden(AppForeground)",
                    ),
                )
            }
        }
    }

    given(name = "убийство процесса после выбора числа") {
        `when` {
            val snapshot = runScreenTest(
                router = router,
                logger = logger,
                viewModelSupplier = { CounterViewModel(CounterFeature()) },
            ) {
                create()
                viewModel.applyPicked(id = 42L)
                saveAndRecreate()
            }
            then {
                // Журнал начинается заново: сохраняется только счёт.
                snapshot.viewState shouldBe CounterViewState(count = 42, visibilityLog = listOf(CREATED_ENTRY))
            }
        }
    }
})
```

`CounterPickerTestRoute.kt`:
```kotlin
package io.github.nakulov.strata.sample.counter.main

import io.github.nakulov.strata.navigation.ResultRoute
import io.github.nakulov.strata.sample.counter.api.model.CounterPickerResult
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// Маршрут выбора числа в UI-тесте: в приложении экран выбора даёт само приложение.
@Serializable
@SerialName("counter_test_picker")
internal data object CounterPickerTestRoute : ResultRoute<CounterPickerResult>
```

`CounterScreenSpecData.kt`:
```kotlin
package io.github.nakulov.strata.sample.counter.main

import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.remember
import io.github.nakulov.strata.navigation.screen.DialogPresentation
import io.github.nakulov.strata.navigation.screen.Screens
import io.github.nakulov.strata.navigation.screen.screen
import io.github.nakulov.strata.sample.counter.api.CounterPickerContract
import io.github.nakulov.strata.sample.counter.api.model.CounterPickerResult
import io.github.nakulov.strata.sample.counter.main.router.CounterRoute
import io.github.nakulov.strata.sample.counter.main.view.SavedCountNotice

const val INCREMENT_TEXT = "Плюс один"
const val SAVE_TEXT = "Показать тост"
const val OPEN_PICKER_TEXT = "Выбрать в диалоге"
const val PICKER_TITLE_TEXT = "Выбор"
const val COUNT_ONE_TEXT = "Счёт: 1"
const val COUNT_PICKED_TEXT = "Счёт: 42"

internal fun makeCounterWithPickerScreens(notice: SavedCountNotice): Screens {
    val picker = CounterPickerContract { _ -> CounterPickerTestRoute }
    return Screens(
        setOf(
            screen<CounterRoute> { _ ->
                val counterScreen = remember { CounterScreen(picker, notice) }
                counterScreen.Content()
            },
            screen<CounterPickerTestRoute, CounterPickerResult>(presentation = DialogPresentation()) { _ ->
                BasicText(text = PICKER_TITLE_TEXT)
            },
        ),
    )
}
```

`CounterScreenSpec.kt`:
```kotlin
package io.github.nakulov.strata.sample.counter.main

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.runComposeUiTest
import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.strata.navigation.command.NavigationCommand
import io.github.nakulov.strata.navigation.host.StrataNavHost
import io.github.nakulov.strata.navigation.log.StrataNavigationLogger
import io.github.nakulov.strata.navigation.test.testNavigationHolder
import io.github.nakulov.strata.sample.counter.api.model.CounterPickerResult
import io.github.nakulov.strata.sample.counter.main.router.CounterRoute
import io.github.nakulov.strata.sample.counter.main.view.SavedCountNotice
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.mockk.mockk
import io.mockk.verifySequence
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalTestApi::class, ExperimentalCoroutinesApi::class)
class CounterScreenSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    // Main нужен StrataView и viewModelScope; на десктопе его нет — подмена до теста, как в WizardScreensSpec.
    Dispatchers.setMain(UnconfinedTestDispatcher())
    afterSpec { Dispatchers.resetMain() }

    val notice = mockk<SavedCountNotice>(relaxUnitFun = true)
    // Мок без заглушек: предупреждение держателя роняет тест.
    val logger = mockk<StrataNavigationLogger>()
    val holder = testNavigationHolder(
        makeCounterWithPickerScreens(notice),
        CounterRoute,
        logger,
    )

    given(name = "плюс один и показ счёта") {
        `when` {
            runComposeUiTest {
                setContent { StrataNavHost(holder) }
                onNodeWithText(INCREMENT_TEXT).performClick()
                onNodeWithText(SAVE_TEXT).performClick()
                waitForIdle()
                then {
                    onNodeWithText(COUNT_ONE_TEXT).assertExists()
                    verifySequence { notice.show(count = 1) }
                }
            }
        }
    }

    given(name = "число выбрано в диалоге") {
        `when` {
            runComposeUiTest {
                setContent { StrataNavHost(holder) }
                onNodeWithText(OPEN_PICKER_TEXT).performClick()
                waitForIdle()
                holder.execute(NavigationCommand.Pop(result = CounterPickerResult(id = 42L)))
                waitForIdle()
                then {
                    onNodeWithText(COUNT_PICKED_TEXT).assertExists()
                    onNodeWithText(PICKER_TITLE_TEXT).assertDoesNotExist()
                }
            }
        }
    }
})
```

- [x] 2. Минимальный код
  - `settings.gradle.kts`: перед `include(":sample:counter-api")` добавить `include(":sample:counter")`.
  - `sample/counter/build.gradle.kts`:

```kotlin
plugins {
    alias(libs.plugins.strata.sample.library)
    alias(libs.plugins.strata.serialization)
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            // ScreenFactory и Route — в API модуля: приложение кладёт фабрики в свой Screens; CounterPickerContract —
            // в сигнатуре createCounterScreens.
            api(projects.strataNavigation)
            api(projects.sample.counterApi)
            implementation(projects.strataCore)
            implementation(projects.strataScreen)
            implementation(libs.compose.foundation)
        }
        // UI-тесты Compose — только на десктопе: Android host-тестам нужен Robolectric.
        getByName(/* name = */ "desktopTest").dependencies {
            implementation(projects.strataCoreTest)
            implementation(projects.strataScreenTest)
            implementation(projects.strataNavigationTest)
            implementation(libs.kotlinx.coroutines.test)
            implementation(libs.compose.ui.test)
            implementation(compose.desktop.currentOs)
        }
    }
}

// Порог — замер (KT-TEST-7): поднимается, не снижается. Не покрыт errorFunction актора: действия без загрузки не падают.
standards {
    coverageMinBound = 98
}

kover {
    reports {
        filters {
            excludes {
                // Склейка Android: @Composable берёт LocalContext, в host-тестах без Robolectric его не вызвать;
                // экран проверяет CounterScreenSpec.
                classes(
                    "io.github.nakulov.strata.sample.counter.CounterScreensKt",
                    "io.github.nakulov.strata.sample.counter.CounterScreensKt\$*",
                )
                // Обёртка системного вызова без логики — тест проверял бы Android.
                classes("io.github.nakulov.strata.sample.counter.main.view.ToastSavedCountNotice")
            }
        }
    }
}
```

`C/main/router/CounterRoute.kt`:
```kotlin
package io.github.nakulov.strata.sample.counter.main.router

import io.github.nakulov.strata.navigation.Route
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** Маршрут счётчика: экран с сохранением, событием View и выбором числа через контракт. */
@Serializable
@SerialName("counter")
data object CounterRoute : Route
```

`D/CounterScreens.kt`:
```kotlin
package io.github.nakulov.strata.sample.counter

import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import io.github.nakulov.strata.navigation.screen.ScreenFactory
import io.github.nakulov.strata.navigation.screen.screen
import io.github.nakulov.strata.sample.counter.api.CounterPickerContract
import io.github.nakulov.strata.sample.counter.main.CounterScreen
import io.github.nakulov.strata.sample.counter.main.router.CounterRoute
import io.github.nakulov.strata.sample.counter.main.view.ToastSavedCountNotice

/**
 * Экраны счётчика для `Screens` приложения: открывается маршрутом [CounterRoute], выбор числа — через [picker],
 * экран выбора даёт приложение.
 */
fun createCounterScreens(picker: CounterPickerContract): Set<ScreenFactory<*>> {
    return setOf(
        // Экран — в remember: при перекомпоновке родителя View не создаётся заново.
        screen<CounterRoute> { _ ->
            val context = LocalContext.current
            val counterScreen = remember(context, picker) { CounterScreen(picker, ToastSavedCountNotice(context)) }
            counterScreen.Content()
        },
    )
}
```

  - `sample/app-android/build.gradle.kts`: `implementation(projects.sample.counterApi)` → `implementation(projects.sample.counter)`; контракт приходит через `api`.
  - `A/navigation/DemoRoute.kt`: удалить `Counter`.
  - `A/navigation/DemoScreens.kt`:
    - удалить `createCounterScreen()`, его вызов в `demoScreens`, импорты `remember`, `LocalContext`, `CounterScreen`, `ToastSavedCountNotice`;
    - добавить импорты `io.github.nakulov.strata.sample.counter.createCounterScreens` и `io.github.nakulov.strata.sample.counter.main.router.CounterRoute`;
    - `DemoRoute.Counter` → `CounterRoute`;
    - сборка модулей:

```kotlin
    // Контракты выбора приложение собирает само: палитра и счётчик видят только api выбора.
    val moduleScreens = createPickerScreens() + createPaletteScreens(createPickerContract()) +
        createCounterScreens(CounterPickerContract { _ -> DemoRoute.CounterPicker })
```

- [x] 3. Запустить `./gradlew :sample:counter:check` — `BUILD SUCCESSFUL`; порог — по «Техническим деталям»
- [x] 4. Запустить `./gradlew :sample:app-android:build` — `BUILD SUCCESSFUL`
- [x] 5. Коммит — тест и код вместе

### Приёмка
- [x] Запустить `./gradlew build` — `BUILD SUCCESSFUL`
- [x] Что даёт этот PR — проверено: папки `counter` в `app-android` нет, приложение открывает счётчик через `createCounterScreens`
- [x] Крайние случаи обработаны: чужой результат — предупреждение; после убийства процесса остаётся только счёт

## PR 8: `payment` по правилу
**Объём:** `sample/app-android/.../payment` — пакеты, `internal`, свой экран подтверждения; ≈ 16 файлов

### Задача 12: `payment` по правилу
Базовая папка — `sample/app-android/src/main/kotlin/io/github/nakulov/strata/sample/app/android/payment/`.

Тест: не применим — у `app-android` нет тестов; поведение закрывают спеки задачи 13. Форматирование — сразу по detekt модулей.

Перенос, во всех файлах правка — объявление верхнего уровня получает `internal`:

| Откуда | Куда |
|--------|------|
| `PaymentActivity.kt` | `main/PaymentActivity.kt` — правка ниже |
| `PaymentFeature.kt` | `main/feature/payment/PaymentFeature.kt` — код ниже |
| `PaymentActor.kt` | `main/feature/payment/PaymentActor.kt` |
| `PaymentAction.kt` | `main/feature/payment/model/PaymentAction.kt` |
| `PaymentRouter.kt` | `main/router/PaymentRouter.kt` — правка ниже |
| `PaymentNavigation.kt` | `main/router/PaymentNavigation.kt` |
| `PaymentViewModel.kt` | `main/viewmodel/PaymentViewModel.kt` |
| `PaymentView.kt` | `main/view/PaymentView.kt` |
| `PaymentActions.kt` | `main/view/PaymentActions.kt` |
| `PaymentViewState.kt` | `main/view/model/PaymentViewState.kt` |
| `PaymentRoute.kt` | `confirm/router/PaymentRoute.kt` |

- Создать: `main/router/PaymentIntentFormat.kt` — формат `Intent` оплаты
- Создать: `confirm/PaymentConfirm.kt` — экран подтверждения под панелью
- Изменить: `PaymentContract.kt` — остаётся в корне, публичный
- Изменить: `sample/app-android/src/main/AndroidManifest.xml:14` — имя Activity

- [x] 1. Перенести файлы, добавить `internal`, создать и заменить:

`main/router/PaymentIntentFormat.kt`:
```kotlin
package io.github.nakulov.strata.sample.app.android.payment.main.router

import android.content.Intent

private const val ORDER_ID = "orderId"
private const val PAID_ORDER_ID = "paidOrderId"
private const val NO_ORDER = 0L

// Формат обмена с Activity оплаты: вход — номер заказа, результат — номер оплаченного заказа.
internal object PaymentIntentFormat {

    fun putOrderId(intent: Intent, orderId: Long): Intent {
        return intent.putExtra(ORDER_ID, orderId)
    }

    fun getOrderId(intent: Intent): Long {
        return intent.getLongExtra(ORDER_ID, NO_ORDER)
    }

    fun createPaidIntent(orderId: Long): Intent {
        return Intent().putExtra(PAID_ORDER_ID, orderId)
    }

    fun getPaidOrderId(intent: Intent): Long {
        return intent.getLongExtra(PAID_ORDER_ID, NO_ORDER)
    }
}
```

`PaymentContract.kt`:
```kotlin
package io.github.nakulov.strata.sample.app.android.payment

import android.app.Activity
import android.content.Context
import android.content.Intent
import androidx.activity.result.contract.ActivityResultContract
import io.github.nakulov.strata.sample.app.android.payment.main.PaymentActivity
import io.github.nakulov.strata.sample.app.android.payment.main.router.PaymentIntentFormat

/**
 * Открытие оплаты: вход — номер заказа, результат — номер оплаченного заказа, отмена и «назад» — `null`.
 */
class PaymentContract : ActivityResultContract<Long, Long?>() {

    override fun createIntent(context: Context, input: Long): Intent {
        return PaymentIntentFormat.putOrderId(Intent(context, PaymentActivity::class.java), input)
    }

    override fun parseResult(resultCode: Int, intent: Intent?): Long? {
        if (resultCode != Activity.RESULT_OK) return null
        return intent?.let { paidIntent -> PaymentIntentFormat.getPaidOrderId(paidIntent) }
    }
}
```

`main/feature/payment/PaymentFeature.kt`:
```kotlin
package io.github.nakulov.strata.sample.app.android.payment.main.feature.payment

import io.github.nakulov.strata.core.Feature
import io.github.nakulov.strata.core.processor.Reaction
import io.github.nakulov.strata.sample.app.android.payment.main.feature.payment.model.PaymentAction
import io.github.nakulov.strata.sample.app.android.payment.main.router.PaymentNavigation

// Состояние — номер заказа из Intent: Intent система хранит сама, сохранять фичу не нужно.
internal class PaymentFeature(
    orderId: Long,
) : Feature<PaymentAction, Long, PaymentAction, PaymentNavigation>(
    initialState = orderId,
    actor = PaymentActor(),
    reducer = { state, _ -> state },
    postProcessor = { state, effect ->
        when (effect) {
            is PaymentAction.Pay -> listOf(Reaction.Out(news = PaymentNavigation.Paid(orderId = state)))
            is PaymentAction.Cancel -> listOf(Reaction.Out(news = PaymentNavigation.Cancelled))
        }
    },
)
```

`confirm/PaymentConfirm.kt`:
```kotlin
package io.github.nakulov.strata.sample.app.android.payment.confirm

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private const val SCREEN_PADDING = 16
private const val CONFIRM_TITLE = "Подтвердите оплату на панели сверху"

// Экран в стеке Activity оплаты: кнопки — на панели PaymentView над ним.
@Composable
internal fun PaymentConfirm() {
    Column(
        modifier = Modifier.background(Color.White)
            .padding(all = SCREEN_PADDING.dp),
    ) {
        BasicText(text = CONFIRM_TITLE)
    }
}
```

  - `main/PaymentActivity.kt`: удалить `CONFIRM_TITLE` и импорт `DemoScreen`, добавить импорты `…payment.confirm.PaymentConfirm`, `…payment.confirm.router.PaymentRoute`, `…payment.main.router.PaymentIntentFormat`; заменить:

```kotlin
    override val screens: Screens = Screens(setOf(screen<PaymentRoute> { _ -> PaymentConfirm() }))
    override val startRoute: Route = PaymentRoute

    override fun createViewModel(): PaymentViewModel {
        return PaymentViewModel(PaymentFeature(orderId = PaymentIntentFormat.getOrderId(intent)))
    }
```

  - `main/router/PaymentRouter.kt`: `PaymentContract.createPaidIntent(news.orderId)` → `PaymentIntentFormat.createPaidIntent(news.orderId)`.
  - Манифест: `android:name=".payment.PaymentActivity"` → `android:name=".payment.main.PaymentActivity"`.
- [x] 2. Запустить `./gradlew :sample:app-android:build` — `BUILD SUCCESSFUL`
- [x] 3. Коммит

### Приёмка
- [x] Запустить `./gradlew build` — `BUILD SUCCESSFUL`
- [x] Что даёт этот PR — проверено: в корне `payment` только `PaymentContract.kt`, импорта `DemoScreen` нет
- [x] Крайние случаи обработаны: отмена и «назад» дают `null`; в `main/` и `confirm/` нет импорта `PaymentContract`

## PR 9: `payment` отдельным модулем
**Объём:** `sample/payment` — модуль и спеки; `sample/app-android` — подключение; ≈ 14 файлов без чистых переносов

### Задача 13: Модуль `payment` со спеками
Папка-источник `A` — `sample/app-android/src/main/kotlin/io/github/nakulov/strata/sample/app/android/`.
Папки модуля, хвост пути общий — `kotlin/io/github/nakulov/strata/sample/payment/`: `C` — в `sample/payment/src/commonMain/`, `D` — в `sample/payment/src/androidMain/`, `T` — в `sample/payment/src/desktopTest/`, `H` — в `sample/payment/src/androidHostTest/`.

Перенос; в `package` и `import` `io.github.nakulov.strata.sample.app.android.payment` → `io.github.nakulov.strata.sample.payment`:

| Из `A/payment/` | Куда |
|-----------------|------|
| `PaymentContract.kt` | `D/PaymentContract.kt` |
| `main/PaymentActivity.kt` | `D/main/PaymentActivity.kt` |
| `main/router/PaymentRouter.kt` | `D/main/router/PaymentRouter.kt` |
| `main/router/PaymentIntentFormat.kt` | `D/main/router/PaymentIntentFormat.kt` |
| `main/viewmodel/PaymentViewModel.kt` | `D/main/viewmodel/PaymentViewModel.kt` |
| `main/router/PaymentNavigation.kt` | `C/main/router/PaymentNavigation.kt` |
| `main/feature/payment/PaymentFeature.kt` | `C/main/feature/payment/PaymentFeature.kt` |
| `main/feature/payment/PaymentActor.kt` | `C/main/feature/payment/PaymentActor.kt` |
| `main/feature/payment/model/PaymentAction.kt` | `C/main/feature/payment/model/PaymentAction.kt` |
| `main/view/PaymentView.kt` | `C/main/view/PaymentView.kt` |
| `main/view/PaymentActions.kt` | `C/main/view/PaymentActions.kt` |
| `main/view/model/PaymentViewState.kt` | `C/main/view/model/PaymentViewState.kt` |
| `confirm/PaymentConfirm.kt` | `C/confirm/PaymentConfirm.kt` |
| `confirm/router/PaymentRoute.kt` | `C/confirm/router/PaymentRoute.kt` |

`PaymentViewModel` — в `androidMain`: его тип Router — `PaymentRouter`, а тому нужен `ActivityCloser`.

- Создать: `sample/payment/build.gradle.kts` — сборка модуля
- Создать: `sample/payment/src/androidMain/AndroidManifest.xml` — объявление Activity
- Создать: `T/main/feature/payment/PaymentFeatureSpec.kt`, `T/main/view/PaymentViewSpec.kt`, `T/main/view/PaymentViewSpecData.kt`
- Создать: `H/PaymentContractSpec.kt`, `H/main/router/PaymentRouterSpec.kt`, `H/main/router/PaymentIntentFormatSpec.kt`, `H/main/router/PaymentIntentFormatSpecData.kt`, `H/main/viewmodel/PaymentViewModelSpec.kt`
- Изменить: `settings.gradle.kts`, `sample/app-android/build.gradle.kts`, `sample/app-android/src/main/AndroidManifest.xml`, `A/session/MainActivity.kt`

- [x] 1. Тесты

`PaymentFeatureSpec.kt`:
```kotlin
package io.github.nakulov.strata.sample.payment.main.feature.payment

import io.github.nakulov.kotestkit.case
import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.kotestkit.withGivens
import io.github.nakulov.strata.core.accept
import io.github.nakulov.strata.core.test.test
import io.github.nakulov.strata.sample.payment.main.feature.payment.model.PaymentAction
import io.github.nakulov.strata.sample.payment.main.router.PaymentNavigation
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.mockk.justRun
import io.mockk.mockk
import io.mockk.verifySequence
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest

@OptIn(ExperimentalCoroutinesApi::class)
class PaymentFeatureSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    val newsConsumer = mockk<(List<PaymentNavigation>) -> Unit> {
        justRun { this@mockk(any()) }
    }
    val feature = PaymentFeature(orderId = 7L)

    withGivens(
        nameFn = { case -> "действие: ${case.arg1}" },
        case(arg1 = PaymentAction.Pay, arg2 = PaymentNavigation.Paid(orderId = 7L)),
        case(arg1 = PaymentAction.Cancel, arg2 = PaymentNavigation.Cancelled),
    ) { action, expected ->
        `when` {
            runTest {
                feature.test(this) { news ->
                    accept(action)
                    advanceUntilIdle()
                    newsConsumer(news)
                }
            }
            then {
                verifySequence { newsConsumer(listOf(expected)) }
            }
        }
    }
})
```

`PaymentViewSpecData.kt`:
```kotlin
package io.github.nakulov.strata.sample.payment.main.view

import io.github.nakulov.strata.navigation.screen.Screens
import io.github.nakulov.strata.navigation.screen.screen
import io.github.nakulov.strata.sample.payment.confirm.PaymentConfirm
import io.github.nakulov.strata.sample.payment.confirm.router.PaymentRoute

const val ORDER_TEXT = "Заказ №7"
const val PAY_TEXT = "Оплатить"
const val CANCEL_TEXT = "Отменить"
const val CONFIRM_TEXT = "Подтвердите оплату на панели сверху"

fun makeConfirmScreens(): Screens {
    return Screens(setOf(screen<PaymentRoute> { _ -> PaymentConfirm() }))
}
```

`PaymentViewSpec.kt`:
```kotlin
package io.github.nakulov.strata.sample.payment.main.view

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.runComposeUiTest
import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.strata.navigation.log.StrataNavigationLogger
import io.github.nakulov.strata.navigation.test.testNavigationHolder
import io.github.nakulov.strata.sample.payment.confirm.router.PaymentRoute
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
    // Мок без заглушек: предупреждение держателя роняет тест.
    val logger = mockk<StrataNavigationLogger>()
    val holder = testNavigationHolder(
        makeConfirmScreens(),
        PaymentRoute,
        logger,
    )
    val view = PaymentView(holder)

    given(name = "заказ показан, нажато «Оплатить»") {
        `when` {
            runComposeUiTest {
                setContent { view.Content(PaymentViewState(orderId = 7L), actions) }
                onNodeWithText(PAY_TEXT).performClick()
                waitForIdle()
                then {
                    onNodeWithText(ORDER_TEXT).assertExists()
                    onNodeWithText(CONFIRM_TEXT).assertExists()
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

`PaymentIntentFormatSpecData.kt`:
```kotlin
package io.github.nakulov.strata.sample.payment.main.router

const val ORDER_ID_KEY = "orderId"
const val PAID_ORDER_ID_KEY = "paidOrderId"
const val MISSING_ORDER_ID = 0L
const val INTENT_ORDER_ID = 7L
```

`PaymentIntentFormatSpec.kt`:
```kotlin
package io.github.nakulov.strata.sample.payment.main.router

import android.content.Intent
import io.github.nakulov.kotestkit.TestOptions
import io.github.nakulov.kotestkit.shouldReturnTest
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkConstructor

class PaymentIntentFormatSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    val intent = mockk<Intent>()

    shouldReturnTest(expected = intent, options = TestOptions(name = "номер заказа записан")) {
        every { intent.putExtra(ORDER_ID_KEY, INTENT_ORDER_ID) } returns intent
        PaymentIntentFormat.putOrderId(intent, INTENT_ORDER_ID)
    }

    given(name = "конструктор Intent подменён") {
        mockkConstructor(Intent::class) {
            every { anyConstructed<Intent>().putExtra(PAID_ORDER_ID_KEY, INTENT_ORDER_ID) } returns intent
            shouldReturnTest(expected = intent, options = TestOptions(name = "номер оплаченного заказа записан")) {
                PaymentIntentFormat.createPaidIntent(INTENT_ORDER_ID)
            }
        }
    }

    shouldReturnTest(expected = INTENT_ORDER_ID, options = TestOptions(name = "номер заказа прочитан")) {
        every { intent.getLongExtra(ORDER_ID_KEY, MISSING_ORDER_ID) } returns INTENT_ORDER_ID
        PaymentIntentFormat.getOrderId(intent)
    }

    shouldReturnTest(expected = INTENT_ORDER_ID, options = TestOptions(name = "номер оплаченного заказа прочитан")) {
        every { intent.getLongExtra(PAID_ORDER_ID_KEY, MISSING_ORDER_ID) } returns INTENT_ORDER_ID
        PaymentIntentFormat.getPaidOrderId(intent)
    }
})
```

`PaymentContractSpec.kt`:
```kotlin
package io.github.nakulov.strata.sample.payment

import android.app.Activity
import android.content.Context
import android.content.Intent
import io.github.nakulov.kotestkit.TestOptions
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.strata.sample.payment.main.router.INTENT_ORDER_ID
import io.github.nakulov.strata.sample.payment.main.router.MISSING_ORDER_ID
import io.github.nakulov.strata.sample.payment.main.router.ORDER_ID_KEY
import io.github.nakulov.strata.sample.payment.main.router.PAID_ORDER_ID_KEY
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkConstructor

class PaymentContractSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    val paidIntent = mockk<Intent>()
    val contract = PaymentContract()

    given(name = "конструктор Intent подменён") {
        mockkConstructor(Intent::class) {
            every { anyConstructed<Intent>().putExtra(ORDER_ID_KEY, INTENT_ORDER_ID) } returns paidIntent
            shouldReturnTest(expected = paidIntent, options = TestOptions(name = "вход оплаты")) {
                contract.createIntent(mockk<Context>(), INTENT_ORDER_ID)
            }
        }
    }

    shouldReturnTest(expected = INTENT_ORDER_ID, options = TestOptions(name = "заказ оплачен")) {
        every { paidIntent.getLongExtra(PAID_ORDER_ID_KEY, MISSING_ORDER_ID) } returns INTENT_ORDER_ID
        contract.parseResult(Activity.RESULT_OK, paidIntent)
    }

    shouldReturnTest(expected = null, options = TestOptions(name = "оплата отменена")) {
        contract.parseResult(Activity.RESULT_CANCELED, intent = null)
    }

    shouldReturnTest(expected = null, options = TestOptions(name = "успех без данных")) {
        contract.parseResult(Activity.RESULT_OK, intent = null)
    }
})
```

`PaymentRouterSpec.kt`:
```kotlin
package io.github.nakulov.strata.sample.payment.main.router

import android.content.Intent
import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.strata.screen.host.ActivityCloser
import io.github.nakulov.strata.screen.log.StrataScreenLogger
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkObject
import io.mockk.verifySequence

class PaymentRouterSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    // Мок без заглушек: предупреждение экрана роняет тест.
    val logger = mockk<StrataScreenLogger>()
    val closer = mockk<ActivityCloser>(relaxUnitFun = true)
    val router = PaymentRouter(closer, logger)

    given(name = "заказ оплачен") {
        val paidIntent = mockk<Intent>()
        // Конструктор Intent в host-тесте падает: подменяется формат, который его вызывает.
        mockkObject(PaymentIntentFormat) {
            every { PaymentIntentFormat.createPaidIntent(orderId = 7L) } returns paidIntent
            `when` {
                router.onNavigation(PaymentNavigation.Paid(orderId = 7L))
                then {
                    verifySequence { closer.close(paidIntent) }
                }
            }
        }
    }

    given(name = "оплата отменена") {
        `when` {
            router.onNavigation(PaymentNavigation.Cancelled)
            then {
                verifySequence { closer.close() }
            }
        }
    }
})
```

`PaymentViewModelSpec.kt`:
```kotlin
package io.github.nakulov.strata.sample.payment.main.viewmodel

import android.content.Intent
import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.strata.sample.payment.main.feature.payment.PaymentFeature
import io.github.nakulov.strata.sample.payment.main.router.PaymentIntentFormat
import io.github.nakulov.strata.sample.payment.main.router.PaymentRouter
import io.github.nakulov.strata.sample.payment.main.view.model.PaymentViewState
import io.github.nakulov.strata.screen.host.ActivityCloser
import io.github.nakulov.strata.screen.log.StrataScreenLogger
import io.github.nakulov.strata.screen.test.runScreenTest
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.kotest.matchers.shouldBe
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkObject
import io.mockk.verifySequence

class PaymentViewModelSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    // Мок без заглушек: предупреждение экрана роняет тест.
    val logger = mockk<StrataScreenLogger>()
    val closer = mockk<ActivityCloser>(relaxUnitFun = true)
    val router = PaymentRouter(closer, logger)

    given(name = "экран открыт с заказом") {
        `when` {
            val snapshot = runScreenTest(
                router = router,
                logger = logger,
                viewModelSupplier = { PaymentViewModel(PaymentFeature(orderId = 7L)) },
            ) {
                create()
            }
            then {
                snapshot.viewState shouldBe PaymentViewState(orderId = 7L)
            }
        }
    }

    given(name = "View берёт действия у модели") {
        `when` {
            var same = false
            runScreenTest(
                router = router,
                logger = logger,
                viewModelSupplier = { PaymentViewModel(PaymentFeature(orderId = 7L)) },
            ) {
                create()
                same = viewModel.actions === viewModel
            }
            then {
                same shouldBe true
            }
        }
    }

    given(name = "нажато «Оплатить»") {
        val paidIntent = mockk<Intent>()
        // Конструктор Intent в host-тесте падает: подменяется формат, который его вызывает.
        mockkObject(PaymentIntentFormat) {
            every { PaymentIntentFormat.createPaidIntent(orderId = 7L) } returns paidIntent
            `when` {
                runScreenTest(
                    router = router,
                    logger = logger,
                    viewModelSupplier = { PaymentViewModel(PaymentFeature(orderId = 7L)) },
                ) {
                    create()
                    viewModel.pay()
                }
                then {
                    verifySequence { closer.close(paidIntent) }
                }
            }
        }
    }

    given(name = "нажато «Отменить»") {
        `when` {
            runScreenTest(
                router = router,
                logger = logger,
                viewModelSupplier = { PaymentViewModel(PaymentFeature(orderId = 7L)) },
            ) {
                create()
                viewModel.cancel()
            }
            then {
                verifySequence { closer.close() }
            }
        }
    }
})
```

- [x] 2. Минимальный код
  - `settings.gradle.kts`: после `include(":sample:palette")` добавить `include(":sample:payment")`.
  - `sample/payment/build.gradle.kts`:

```kotlin
plugins {
    alias(libs.plugins.strata.sample.library)
    alias(libs.plugins.strata.serialization)
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(projects.strataCore)
            implementation(projects.strataNavigation)
            implementation(projects.strataScreen)
            implementation(libs.compose.foundation)
        }
        androidMain.dependencies {
            // PaymentContract наследует ActivityResultContract: супертип публичного класса нужен приложению.
            api(libs.androidx.activity.compose)
        }
        // UI-тесты Compose — только на десктопе: Android host-тестам нужен Robolectric.
        getByName(/* name = */ "desktopTest").dependencies {
            implementation(projects.strataCoreTest)
            implementation(projects.strataNavigationTest)
            implementation(libs.kotlinx.coroutines.test)
            implementation(libs.compose.ui.test)
            implementation(compose.desktop.currentOs)
        }
        getByName(/* name = */ "androidHostTest").dependencies {
            implementation(projects.strataScreenTest)
        }
    }
}

// Порог — замер (KT-TEST-7): поднимается, не снижается. Не покрыт errorFunction актора.
standards {
    coverageMinBound = 98
}

kover {
    reports {
        filters {
            excludes {
                // Точка входа Android: Activity создаёт система, в host-тестах без Robolectric её не вызвать.
                classes(
                    "io.github.nakulov.strata.sample.payment.main.PaymentActivity",
                    "io.github.nakulov.strata.sample.payment.main.PaymentActivity\$*",
                    "io.github.nakulov.strata.sample.payment.main.ComposableSingletons\$PaymentActivityKt",
                )
            }
        }
    }
}
```

  - `sample/payment/src/androidMain/AndroidManifest.xml`:

```xml
<?xml version="1.0" encoding="utf-8"?>
<manifest xmlns:android="http://schemas.android.com/apk/res/android">

    <application>
        <activity
            android:name=".main.PaymentActivity"
            android:exported="false" />
    </application>
</manifest>
```

  - Из манифеста `app-android` удалить `<activity android:name=".payment.main.PaymentActivity" … />`.
  - `sample/app-android/build.gradle.kts`: после `implementation(projects.sample.palette)` добавить `implementation(projects.sample.payment)`.
  - `A/session/MainActivity.kt`: импорт `…app.android.payment.PaymentContract` → `io.github.nakulov.strata.sample.payment.PaymentContract`.
- [x] 3. Запустить `./gradlew :sample:payment:check` — `BUILD SUCCESSFUL`; порог — по «Техническим деталям»
- [x] 4. Запустить `./gradlew :sample:app-android:build` — `BUILD SUCCESSFUL`
- [x] 5. Коммит — тест и код вместе

### Приёмка
- [x] Запустить `./gradlew build` — `BUILD SUCCESSFUL`
- [x] Что даёт этот PR — проверено: папки `payment` в `app-android` нет, Activity объявлена в манифесте модуля
- [x] Крайние случаи обработаны: отмена, «назад» и успех без данных дают `null`
- [x] Последний блок: критерии цели из «Обзора» — по пунктам 1–7
- [x] Документация: `docs/project/screen-layout.md` сверена с итоговой раскладкой шести экранов

## Открыто
- Нет.

## После завершения
- Ручная проверка на устройстве, `sample/app-android`:
  1. Запустить приложение — открывается экран входа: `MainActivity` найдена по новому пути.
  2. «Войти» → «Экран Strata: счётчик» → «Плюс один» → «Показать тост» — тост «Счёт сейчас: 1».
  3. «Выбрать в диалоге» → «Выбрать 42» — «Счёт: 42».
  4. «Оплатить заказ» → «Оплатить» — в журнале сессии «оплачен заказ 7». Повторить с «Отменить» и «назад» — «оплата отменена».
  5. На экране оплаты только строка «Подтвердите оплату на панели сверху», без «Забрать результат».
  6. Открыть примеры: sheet, мастер, между модулями — работают как раньше.
