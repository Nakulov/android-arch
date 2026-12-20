# Пример списка и детали работает на StrataScreen

**Цель:** перевести пять экранов примера `sample/list-detail` на `StrataScreen` и `StrataContainerScreen`.
**Архитектура:** у каждого экрана своя папка, фича, Router и маршрут; переходы идут только через News. Результат фильтра несёт значение `ItemFilter` и лежит в новом модуле `sample/list-detail-api`. Экраны переводятся по одному, после каждого блока пример работает.
**Стек:** Kotlin Multiplatform, Compose, `strata-core`, `strata-screen`, `strata-navigation`, kotlinx.serialization, Kotest + KotestKit, MockK.

---

## Ограничения
- Не трогать: публичный API `strata-*` — задача про пример.
- Не трогать: `sample/tabs`, `sample/sheet`, `sample/sheet-api` — примеры независимы; общий модуль с ними не заводить.
- Имена в `@SerialName` маршрутов и `FilterResult` — прежние: они лежат в сохранённом дереве.
- Порог покрытия `sample/list-detail` — 100, не снижается.
<!-- Упёрся в ограничение — остановись, новый круг обсуждения с пользователем. -->

## Обзор
- Что реализуется: оболочка, список, деталь, настройки и фильтр на `StrataScreen`; модуль `sample/list-detail-api`.
- Какую проблему решает, что даёт: сейчас экраны сами вызывают `Navigator` и забирают результат; после задачи пример показывает тот же путь, что библиотека предлагает пользователям.
- Как встраивается: `createListDetailScreens()` остаётся точкой входа; приложения открывают пример маршрутом `ListDetailRoute`.
- Критерии цели:
  - у каждого из пяти экранов своя фича, переходы идут только через News
  - 6 прежних и 4 новых UI-сценария `ListDetailScreensSpec` зелёные
  - есть тесты пяти фич, пяти Router, двух `Saver`, панели вкладок и образцы JSON пяти маршрутов и трёх значений `FilterResult`
  - `check` модулей `list-detail`, `list-detail-api` и обоих приложений проходит

## Контекст
- Задействованные файлы: `sample/list-detail/src/commonMain` — девять файлов прежнего примера; `ListDetailScreensSpec.kt` — UI-сценарии; `DemoScreens.kt` двух приложений — открывают пример.
- Паттерны: оболочка — `sample/tabs/.../shell/`; страница с `Saver` — `sample/tabs/.../page/`; приём результата — `sample/sheet/.../home/`; `api`-модуль — `sample/sheet-api`.
- Зависимости: `PassThroughHandler` из `strata-core`, `StrataContainerScreen` из `strata-screen`, `TestProcess` и `RecordingNavigator` из `strata-navigation-test`.

## Структура файлов
Сокращения путей — во всём плане:
- `КОД` = `sample/list-detail/src/commonMain/kotlin/io/github/nakulov/strata/sample/list/detail`
- `ТЕСТ` = `sample/list-detail/src/desktopTest/kotlin/io/github/nakulov/strata/sample/list/detail`
- `JSON` = `sample/list-detail/src/desktopTest/resources/list_detail`
- `API` = `sample/list-detail-api/src/commonMain/kotlin/io/github/nakulov/strata/sample/list/detail/api/model`
- `API_ТЕСТ` = `sample/list-detail-api/src/desktopTest/kotlin/io/github/nakulov/strata/sample/list/detail/api/model`
- `API_JSON` = `sample/list-detail-api/src/desktopTest/resources/list_detail`

Карта пакетов `sample/list-detail`:
- корень — регистрация экранов
- `shell/` — оболочка с вкладками
- `list/` — список элементов
- `detail/` — открытый элемент
- `settings/` — настройки элемента
- `filter/` — выбор фильтра
- внутри каждого: `feature/<имя>/` — логика, `router/` — переходы, `view/` — отрисовка, `viewmodel/` — связь фичи и View
- Источник структуры: `docs/project/screen-layout.md`

Карта пакетов `sample/list-detail-api`:
- `api/model/` — результат фильтра для вызывающего

Зависимости между экранами: `list/` → `detail/router/`, `filter/router/`, `filter/view/`; `detail/` → `settings/router/`. `shell/` экранов внутри себя не знает.

Отвечает за результат фильтра:
- Создать: `sample/list-detail-api/build.gradle.kts` — сборка модуля
- Создать: `API/ItemFilter.kt` — значения фильтра
- Создать: `API/FilterResult.kt` — результат экрана фильтра
- Создать: `API_ТЕСТ/FilterResultSpec.kt`, `FilterResultSpecData.kt`, `API_JSON/filter_result_all.json`, `filter_result_even.json`, `filter_result_odd.json` — формат результата
- Изменить: `settings.gradle.kts:77` — новый модуль

Отвечает за сборку примера:
- Изменить: `КОД/ListDetailScreens.kt` — регистрация экранов
- Изменить: `sample/list-detail/build.gradle.kts` — зависимости
- Изменить: `ТЕСТ/ListDetailScreensSpec.kt`, `ListDetailScreensSpecData.kt` — UI-сценарии, `Json` маршрутов
- Изменить: `sample/app-android/src/main/kotlin/io/github/nakulov/strata/sample/app/android/navigation/DemoScreens.kt:11,66` — маршрут примера
- Изменить: `sample/app-desktop/src/main/kotlin/io/github/nakulov/strata/sample/app/desktop/navigation/DemoScreens.kt:10,67` — маршрут примера
- Удалить: `КОД/navigation/ListDetailRoute.kt`, `КОД/navigation/FilterResult.kt`

Отвечает за оболочку, `КОД/shell/`:
- Создать: `ListDetailShellScreen.kt`, `feature/shell/` (`ListDetailShellFeature`, `ListDetailShellActor`, `model/TabItem`, `model/ListDetailShellAction`, `model/ListDetailShellState`), `router/` (`ListDetailRoute`, `ListDetailShellNavigation`, `ListDetailShellRouter`), `view/` (`ListDetailShellActions`, `ListDetailShellView`, `TabsPanel`, `model/ListDetailShellViewState`), `viewmodel/ListDetailShellViewModel`
- Создать: спеки фичи, маршрута, Router и панели, `TabsPanelSpecData.kt`, `JSON/list_detail_route.json`
- Удалить: `ListDetailShell.kt`

Отвечает за список, `КОД/list/`:
- Создать: `ItemListScreen.kt`, `feature/list/` (`ItemListFeature`, `ItemListActor`, `ItemListReducer`, `model/ItemListAction`, `model/ItemListState`, `saving/ItemListSaved`, `saving/ItemListSaver`), `router/` (`ItemListRoute`, `ItemListNavigation`, `ItemListRouter`), `view/` (`ItemListActions`, `ItemListView`, `ItemRows`, `EmptyItem`, `model/ItemListViewState`), `viewmodel/ItemListViewModel`
- Создать: спеки фичи, `Saver`, маршрута и Router, `ItemListFeatureSpecData.kt` (состояния списка — для спек фичи и `Saver`), `JSON/item_list_route.json`
- Удалить: `ItemList.kt`, `КОД/detail/EmptyItem.kt`

Отвечает за деталь, `КОД/detail/`:
- Создать: `ItemDetailScreen.kt`, `feature/detail/` (`ItemDetailFeature`, `ItemDetailActor`, `ItemDetailReducer`, `model/ItemDetailAction`, `model/ItemDetailState`, `saving/ItemDetailSaved`, `saving/ItemDetailSaver`), `router/` (`ItemDetailRoute`, `ItemDetailNavigation`, `ItemDetailRouter`), `view/` (`ItemDetailActions`, `ItemDetailView`, `model/ItemDetailViewState`), `viewmodel/ItemDetailViewModel`
- Создать: спеки фичи, `Saver`, маршрута и Router, `JSON/item_detail_route.json`
- Удалить: `ItemDetail.kt`

Отвечает за настройки, `КОД/settings/`:
- Создать: `ItemSettingsScreen.kt`, `feature/settings/` (`ItemSettingsFeature`, `ItemSettingsActor`, `model/ItemSettingsAction`, `model/ItemSettingsState`), `router/` (`ItemSettingsRoute`, `ItemSettingsNavigation`, `ItemSettingsRouter`), `view/` (`ItemSettingsActions`, `ItemSettingsView`, `model/ItemSettingsViewState`), `viewmodel/ItemSettingsViewModel`
- Создать: спеки фичи, маршрута и Router, `JSON/item_settings_route.json`
- Удалить: `КОД/detail/ItemSettings.kt`

Отвечает за фильтр, `КОД/filter/`:
- Создать: `ItemFilterScreen.kt`, `feature/filter/` (`ItemFilterFeature`, `ItemFilterActor`, `model/ItemFilterAction`, `model/ItemFilterState`), `router/` (`ItemFilterRoute`, `ItemFilterNavigation`, `ItemFilterRouter`), `view/` (`GetFilterTitle`, `ItemFilterActions`, `ItemFilterView`, `model/ItemFilterViewState`), `viewmodel/ItemFilterViewModel`
- Создать: спеки надписи, фичи, маршрута и Router, `JSON/item_filter_route.json`
- Удалить: `ItemFilter.kt`

## Прогресс
- `[x]` — сразу после завершения; ➕ — новая задача (только с согласия пользователя); ⚠️ — проблема или блокер.
- Отклонение от объёма — обнови план. Всё — не молча: сообщай пользователю.
- План синхронен с фактической работой.

## Обзор решения
- Подходы: из груминга — по пунктам (`plans/journal/groom-174.md`).
- Решения:
  - результат фильтра — значение, а не надпись — смена надписи не ломает сохранённое состояние
  - надпись фильтра — одна функция в `filter/view/` — список и фильтр не разойдутся
  - подсветка — из `LocalRoutesAbove` во View списка — один источник правды, дерево
  - один список `TabItem` на вкладки контейнера и надписи панели — разойтись они не могут
  - вкладка — `selectable` с `Role.Tab`, как в `sample/tabs` — выбранная вкладка видна службам доступности и тестам
  - шторка фильтра закрыта без выбора — отдельной обработки нет: без `Pop(result = …)` список результата не получает, фильтр остаётся прежним
  - у View, ViewModel и Screen своих спек нет (решение груминга) — их проверяют сценарии `ListDetailScreensSpec` и порог покрытия 100
  - общие данные спек маршрутов лежат в `ListDetailScreensSpecData.kt`, как в `sample/tabs` — `Json` со всеми маршрутами нужен пяти спекам
  - новые UI-сценарии пишутся первыми, на прежнем коде — они страхуют все следующие блоки
  - сначала маршруты, потом экраны — иначе оболочка, деталь и список выходят за лимит блока
  - маршруты детали, настроек и фильтра раньше маршрута контейнера — иначе в `ListDetailScreens.kt` встречаются два `ListDetailRoute`
- Как вписывается в систему: `createListDetailScreens()` не меняется для приложений, меняется только маршрут входа.
- Обратная совместимость: формат `FilterResult` меняется (`name` → `filter`) без миграции — это пример; остальные форматы прежние.
- Запасной: нет — альтернативы отклонены на груминге.
- Отклонено: надписи параметром `createListDetailScreens()` — текст интерфейса остаётся в результате и в `Saver`
- Отклонено: маршруты элементов в state списка — фича начинает решать, что открыть
- Отклонено: общий модуль с `sample/tabs` — примеры зависели бы друг от друга

## Технические детали
- Структуры данных и изменения: `FilterResult(name: String)` → `FilterResult(filter: ItemFilter)`; JSON — `{"filter": "even"}`. `ItemListSaved(filter)`, `ItemDetailSaved(count)`.
- Параметры и форматы: имена маршрутов — `list_detail`, `list_detail_items`, `list_detail_item`, `list_detail_settings`, `list_detail_filter`.
- Поток обработки: View → Actions → ViewModel → Feature → News → Router → `Navigator`; результат фильтра — `Router.onResult` → `actions.applyFilter` → state списка → `Saver`.
- Действия над файлами в шагах: «Создать» — файл целиком; «Заменить в» — первый блок на второй, остальное не трогать; «Удалить» — файл целиком.
- Коммиты — `task commit --message-file <файл>`, текст — в последнем шаге задачи.

## Состав работ
**Шаги реализации** (в этой кодовой базе):
- PR 1: результат фильтра несёт значение, а не надпись
  - [x] Задача 1: новые UI-сценарии на прежнем коде
  - [ ] Задача 2: модуль `list-detail-api`
  - [ ] Задача 3: список и фильтр работают со значением
  - [ ] Приёмка
- PR 2: у детали, настроек и фильтра свои маршруты
  - [ ] Задача 4: маршруты трёх экранов
  - [ ] Приёмка
- PR 3: у контейнера и списка свои маршруты
  - [ ] Задача 5: маршруты контейнера и списка
  - [ ] Приёмка
- PR 4: настройки работают на `StrataScreen`
  - [ ] Задача 6: фича и Router настроек
  - [ ] Задача 7: экран настроек
  - [ ] Приёмка
- PR 5: фильтр работает на `StrataScreen`
  - [ ] Задача 8: фича и Router фильтра
  - [ ] Задача 9: экран фильтра
  - [ ] Приёмка
- PR 6: деталь работает на `StrataScreen`
  - [ ] Задача 10: фича, `Saver` и Router детали
  - [ ] Задача 11: экран детали
  - [ ] Приёмка
- PR 7: список работает на `StrataScreen`
  - [ ] Задача 12: фича, `Saver` и Router списка
  - [ ] Задача 13: экран списка
  - [ ] Приёмка
- PR 8: оболочка работает на `StrataContainerScreen`
  - [ ] Задача 14: фича и Router оболочки
  - [ ] Задача 15: экран оболочки
  - [ ] Приёмка

**После завершения** (внешнее, без чекбоксов):
- ручная проверка на Android и десктопе — раздел «После завершения»

## PR 1: результат фильтра несёт значение, а не надпись
**Объём:** `sample/list-detail-api` — новый модуль; `settings.gradle.kts` — его подключение; `sample/list-detail` — фильтр и список на значении, новые UI-сценарии; ≈ 17 файлов

### Задача 1: новые UI-сценарии на прежнем коде
- Изменить: `ТЕСТ/ListDetailScreensSpec.kt` — четыре сценария

Поведение не меняется: сценарии закрепляют его до перевода экранов, поэтому зелёные сразу.

- [x] 1. Тест: «назад» с детали, два убийства процесса, «назад» на узком окне

Заменить в `ТЕСТ/ListDetailScreensSpec.kt`:
```kotlin
import io.github.nakulov.strata.navigation.host.StrataNavHost
```
на:
```kotlin
import io.github.nakulov.strata.navigation.host.StrataNavHost
import io.github.nakulov.strata.navigation.host.rememberNavigationHolder
```

Заменить в `ТЕСТ/ListDetailScreensSpec.kt`:
```kotlin
import io.github.nakulov.strata.navigation.test.testNavigationHolder
```
на:
```kotlin
import io.github.nakulov.strata.navigation.test.process.TestProcess
import io.github.nakulov.strata.navigation.test.testNavigationHolder
```

Заменить в `ТЕСТ/ListDetailScreensSpec.kt`:
```kotlin
    given(name = "узкое окно: элемент на всё окно, панели вкладок нет") {
```
на:
```kotlin
    given(name = "широкое окно: «назад» с элемента") {
        `when` {
            runSkikoComposeUiTest(size = makeWideWindow()) {
                setContent { StrataNavHost(holder, sceneStrategies = listOf(rememberListDetailStrategy())) }
                onNodeWithText(OPEN_FIRST_TEXT).performClick()
                runOnIdle { holder.back() }
                waitForIdle()
                then {
                    onNodeWithText(EMPTY_TEXT).assertExists()
                    onNodeWithText(FIRST_ITEM_TEXT).assertDoesNotExist()
                    onNodeWithText(OPEN_FIRST_TEXT).assertIsNotSelected()
                }
            }
        }
    }

    given(name = "широкое окно: счёт элемента и фильтр, затем процесс убит и восстановлен") {
        val process = TestProcess()
        `when` {
            runSkikoComposeUiTest(size = makeWideWindow()) {
                setContent {
                    process.Content {
                        StrataNavHost(
                            rememberNavigationHolder(
                                Screens(createListDetailScreens()),
                                ListDetailRoute.Container,
                                logger,
                            ),
                            sceneStrategies = listOf(rememberListDetailStrategy(), rememberBottomSheetStrategy()),
                        )
                    }
                }
                onNodeWithText(OPEN_FIRST_TEXT).performClick()
                onNodeWithText(INCREMENT_TEXT).performClick()
                onNodeWithText(OPEN_FILTER_TEXT).performClick()
                waitForIdle()
                onNodeWithText(EVEN_FILTER_TEXT).performClick()
                waitForIdle()
                runOnIdle { process.restart() }
                waitForIdle()
                then {
                    onNodeWithText(FIRST_ITEM_TEXT).assertExists()
                    onNodeWithText(COUNT_ONE_TEXT).assertExists()
                    onNodeWithText(EVEN_FILTER_SELECTED_TEXT).assertExists()
                    onNodeWithText(OPEN_FIRST_TEXT).assertIsSelected()
                }
            }
        }
    }

    given(name = "широкое окно: вторая вкладка, затем процесс убит и восстановлен") {
        val process = TestProcess()
        `when` {
            runSkikoComposeUiTest(size = makeWideWindow()) {
                setContent {
                    process.Content {
                        StrataNavHost(
                            rememberNavigationHolder(
                                Screens(createListDetailScreens()),
                                ListDetailRoute.Container,
                                logger,
                            ),
                            sceneStrategies = listOf(rememberListDetailStrategy()),
                        )
                    }
                }
                onNodeWithText(SECOND_TAB_TEXT).performClick()
                waitForIdle()
                runOnIdle { process.restart() }
                waitForIdle()
                then {
                    onNodeWithText(SECOND_LIST_TEXT).assertExists()
                }
            }
        }
    }

    given(name = "узкое окно: «назад» с элемента возвращает список и панель") {
        `when` {
            runSkikoComposeUiTest(size = makeNarrowWindow()) {
                setContent { StrataNavHost(holder, sceneStrategies = listOf(rememberListDetailStrategy())) }
                onNodeWithText(OPEN_FIRST_TEXT).performClick()
                waitForIdle()
                runOnIdle { holder.back() }
                waitForIdle()
                then {
                    onNodeWithText(OPEN_FIRST_TEXT).assertExists()
                    onNodeWithText(SECOND_TAB_TEXT).assertExists()
                    onNodeWithText(FIRST_ITEM_TEXT).assertDoesNotExist()
                }
            }
        }
    }

    given(name = "узкое окно: элемент на всё окно, панели вкладок нет") {
```
- [x] 2. Запустить `./gradlew :sample:list-detail:desktopTest --tests '*ListDetailScreensSpec*'` — `BUILD SUCCESSFUL`, 10 сценариев
- [x] 3. Запустить `./gradlew :sample:list-detail:check` — `BUILD SUCCESSFUL`
- [x] 4. Коммит: «UI-сценарии примера списка и детали: назад и убийство процесса»

### Задача 2: модуль `list-detail-api`
- Создать: `sample/list-detail-api/build.gradle.kts` — сборка модуля
- Создать: `API/ItemFilter.kt` — значения фильтра
- Создать: `API/FilterResult.kt` — результат экрана фильтра
- Создать: `API_ТЕСТ/FilterResultSpec.kt`, `FilterResultSpecData.kt` и три образца — имя и формат результата
- Изменить: `settings.gradle.kts:77` — подключение модуля

- [ ] 1. Тест: образец на каждое значение фильтра

Создать `API_ТЕСТ/FilterResultSpec.kt`:
```kotlin
package io.github.nakulov.strata.sample.list.detail.api.model

import io.github.nakulov.kotestkit.serialization.withJson
import io.github.nakulov.strata.navigation.NavigationResult
import io.kotest.core.spec.style.BehaviorSpec

private const val ALL_RESOURCE = "list_detail/filter_result_all.json"
private const val EVEN_RESOURCE = "list_detail/filter_result_even.json"
private const val ODD_RESOURCE = "list_detail/filter_result_odd.json"

class FilterResultSpec : BehaviorSpec({
    // Незабранный результат попадает в сохранённое дерево: образец ловит смену имени и формата.
    withJson(json = makeResultsJson()) {
        shouldDecodeTest<NavigationResult>(resource = ALL_RESOURCE, expected = FilterResult(filter = ItemFilter.All))
        shouldDecodeTest<NavigationResult>(resource = EVEN_RESOURCE, expected = FilterResult(filter = ItemFilter.Even))
        shouldDecodeTest<NavigationResult>(resource = ODD_RESOURCE, expected = FilterResult(filter = ItemFilter.Odd))
        shouldEncodeTest<NavigationResult>(value = FilterResult(filter = ItemFilter.All), resource = ALL_RESOURCE)
        shouldEncodeTest<NavigationResult>(value = FilterResult(filter = ItemFilter.Even), resource = EVEN_RESOURCE)
        shouldEncodeTest<NavigationResult>(value = FilterResult(filter = ItemFilter.Odd), resource = ODD_RESOURCE)
    }
})
```

Создать `API_ТЕСТ/FilterResultSpecData.kt`:
```kotlin
package io.github.nakulov.strata.sample.list.detail.api.model

import io.github.nakulov.kotestkit.serialization.DefaultTestJson
import io.github.nakulov.strata.navigation.NavigationResult
import kotlinx.serialization.json.Json
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.polymorphic
import kotlinx.serialization.modules.subclass

// Как в сохранённом дереве: результат — полиморфный NavigationResult, его имя — в поле type.
fun makeResultsJson(): Json {
    return Json(DefaultTestJson) {
        serializersModule = SerializersModule {
            polymorphic(NavigationResult::class) {
                subclass(FilterResult::class)
            }
        }
    }
}
```

Создать `API_JSON/filter_result_all.json`:
```json
{
  "type": "list_detail_filter_result",
  "filter": "all"
}
```

Создать `API_JSON/filter_result_even.json`:
```json
{
  "type": "list_detail_filter_result",
  "filter": "even"
}
```

Создать `API_JSON/filter_result_odd.json`:
```json
{
  "type": "list_detail_filter_result",
  "filter": "odd"
}
```
- [ ] 2. Минимальный код: модуль с результатом

Заменить в `settings.gradle.kts`:
```kotlin
include(":sample:list-detail")
```
на:
```kotlin
include(":sample:list-detail")
include(":sample:list-detail-api")
```

Создать `sample/list-detail-api/build.gradle.kts`:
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

// Порог — замер (KT-TEST-7): поднимается, не снижается. Не покрыт геттер filter: тест образца сравнивает результат
// целиком, а тест только ради геттера ничего не проверяет.
standards {
    coverageMinBound = 88
}
```

Создать `API/ItemFilter.kt`:
```kotlin
package io.github.nakulov.strata.sample.list.detail.api.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** Фильтр списка. Надписи для него — дело экранов: в результате и в сохранённом состоянии лежит значение. */
@Serializable
enum class ItemFilter {
    @SerialName("all")
    All,

    @SerialName("even")
    Even,

    @SerialName("odd")
    Odd,
}
```

Создать `API/FilterResult.kt`:
```kotlin
package io.github.nakulov.strata.sample.list.detail.api.model

import io.github.nakulov.strata.navigation.NavigationResult
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** Результат фильтра списку, который его открыл: выбранное значение. */
@Serializable
@SerialName("list_detail_filter_result")
data class FilterResult(
    @SerialName("filter")
    val filter: ItemFilter,
) : NavigationResult
```
- [ ] 3. Запустить `./gradlew :sample:list-detail-api:desktopTest --tests '*FilterResultSpec*'` — `BUILD SUCCESSFUL`
- [ ] 4. Запустить `./gradlew :sample:list-detail-api:check` — `BUILD SUCCESSFUL`
- [ ] 5. Коммит: «Модуль list-detail-api с результатом фильтра»

### Задача 3: список и фильтр работают со значением
- Создать: `КОД/filter/view/GetFilterTitle.kt` — надпись значения фильтра
- Создать: `ТЕСТ/filter/view/GetFilterTitleSpec.kt` — надпись на каждое значение
- Изменить: `КОД/filter/ItemFilter.kt` — выбор значения
- Изменить: `КОД/list/ItemList.kt` — хранит значение, показывает надпись
- Изменить: `КОД/ListDetailScreens.kt:15`, `КОД/navigation/ListDetailRoute.kt:36` — импорт результата
- Изменить: `sample/list-detail/build.gradle.kts` — зависимость от `list-detail-api`
- Удалить: `КОД/navigation/FilterResult.kt`

- [ ] 1. Тест: надписи фильтра

Создать `ТЕСТ/filter/view/GetFilterTitleSpec.kt`:
```kotlin
package io.github.nakulov.strata.sample.list.detail.filter.view

import io.github.nakulov.kotestkit.case
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.kotestkit.withGivens
import io.github.nakulov.strata.sample.list.detail.api.model.ItemFilter
import io.kotest.core.spec.style.BehaviorSpec

class GetFilterTitleSpec : BehaviorSpec({
    withGivens(
        nameFn = { case -> "фильтр ${case.arg2}" },
        case(arg1 = "Все", arg2 = ItemFilter.All),
        case(arg1 = "Чётные", arg2 = ItemFilter.Even),
        case(arg1 = "Нечётные", arg2 = ItemFilter.Odd),
    ) { expected, filter ->
        shouldReturnTest(expected) {
            getFilterTitle(filter)
        }
    }
})
```
- [ ] 2. Минимальный код: функция надписи, экраны на значении

Создать `КОД/filter/view/GetFilterTitle.kt`:
```kotlin
package io.github.nakulov.strata.sample.list.detail.filter.view

import io.github.nakulov.strata.sample.list.detail.api.model.ItemFilter

private const val ALL_TITLE = "Все"
private const val EVEN_TITLE = "Чётные"
private const val ODD_TITLE = "Нечётные"

// Одна надпись на список и на фильтр: разойтись они не могут.
internal fun getFilterTitle(filter: ItemFilter): String {
    return when (filter) {
        ItemFilter.All -> ALL_TITLE
        ItemFilter.Even -> EVEN_TITLE
        ItemFilter.Odd -> ODD_TITLE
    }
}
```

Заменить в `sample/list-detail/build.gradle.kts`:
```kotlin
            api(projects.strataNavigation)
```
на:
```kotlin
            api(projects.strataNavigation)
            implementation(projects.sample.listDetailApi)
```

Заменить в `КОД/filter/ItemFilter.kt`:
```kotlin
import io.github.nakulov.strata.sample.list.detail.navigation.FilterResult

private const val SCREEN_PADDING = 16
private const val TITLE = "Фильтр списка"
internal const val ALL_FILTER = "Все"
private val FILTER_NAMES = listOf(ALL_FILTER, "Чётные", "Нечётные")
```
на:
```kotlin
import io.github.nakulov.strata.sample.list.detail.api.model.FilterResult
import io.github.nakulov.strata.sample.list.detail.api.model.ItemFilter
import io.github.nakulov.strata.sample.list.detail.filter.view.getFilterTitle

private const val SCREEN_PADDING = 16
private const val TITLE = "Фильтр списка"
```

Заменить в `КОД/filter/ItemFilter.kt`:
```kotlin
        FILTER_NAMES.forEach { name ->
            BasicText(
                text = name,
                modifier = Modifier.clickable {
                    navigator.execute(NavigationCommand.Pop(result = FilterResult(name = name)))
                },
            )
        }
```
на:
```kotlin
        ItemFilter.entries.forEach { filter ->
            BasicText(
                text = getFilterTitle(filter),
                modifier = Modifier.clickable {
                    navigator.execute(NavigationCommand.Pop(result = FilterResult(filter = filter)))
                },
            )
        }
```

Заменить в `КОД/list/ItemList.kt`:
```kotlin
import io.github.nakulov.strata.sample.list.detail.filter.ALL_FILTER
import io.github.nakulov.strata.sample.list.detail.navigation.FilterResult
```
на:
```kotlin
import io.github.nakulov.strata.sample.list.detail.api.model.FilterResult
import io.github.nakulov.strata.sample.list.detail.api.model.ItemFilter
import io.github.nakulov.strata.sample.list.detail.filter.view.getFilterTitle
```

Заменить в `КОД/list/ItemList.kt`:
```kotlin
    val filterName = rememberFilterName()
```
на:
```kotlin
    val selectedFilter = rememberSelectedFilter()
```

Заменить в `КОД/list/ItemList.kt`:
```kotlin
        BasicText(text = FILTER_PREFIX + filterName, modifier = Modifier.padding(all = ITEM_PADDING.dp))
```
на:
```kotlin
        BasicText(
            text = FILTER_PREFIX + getFilterTitle(selectedFilter),
            modifier = Modifier.padding(all = ITEM_PADDING.dp),
        )
```

Заменить в `КОД/list/ItemList.kt`:
```kotlin
private fun rememberFilterName(): String {
    val receiver = LocalResultReceiver.current
    var filterName by rememberSaveable { mutableStateOf(ALL_FILTER) }
```
на:
```kotlin
private fun rememberSelectedFilter(): ItemFilter {
    val receiver = LocalResultReceiver.current
    var selectedFilter by rememberSaveable { mutableStateOf(ItemFilter.All) }
```

Заменить в `КОД/list/ItemList.kt`:
```kotlin
                    filterName = result.name
```
на:
```kotlin
                    selectedFilter = result.filter
```

Заменить в `КОД/list/ItemList.kt`:
```kotlin
    return filterName
```
на:
```kotlin
    return selectedFilter
```

Заменить в `КОД/ListDetailScreens.kt`:
```kotlin
import io.github.nakulov.strata.sample.list.detail.detail.EmptyItem
```
на:
```kotlin
import io.github.nakulov.strata.sample.list.detail.api.model.FilterResult
import io.github.nakulov.strata.sample.list.detail.detail.EmptyItem
```

Заменить в `КОД/ListDetailScreens.kt`:
```kotlin
import io.github.nakulov.strata.sample.list.detail.navigation.FilterResult
import io.github.nakulov.strata.sample.list.detail.navigation.ListDetailRoute
```
на:
```kotlin
import io.github.nakulov.strata.sample.list.detail.navigation.ListDetailRoute
```

Заменить в `КОД/navigation/ListDetailRoute.kt`:
```kotlin
import io.github.nakulov.strata.navigation.Route
```
на:
```kotlin
import io.github.nakulov.strata.navigation.Route
import io.github.nakulov.strata.sample.list.detail.api.model.FilterResult
```

Удалить `КОД/navigation/FilterResult.kt`
- [ ] 3. Запустить `./gradlew :sample:list-detail:desktopTest --tests '*GetFilterTitleSpec*' --tests '*ListDetailScreensSpec*'` — `BUILD SUCCESSFUL`
- [ ] 4. Запустить `./gradlew :sample:list-detail:check` — `BUILD SUCCESSFUL`
- [ ] 5. Коммит: «Фильтр списка передаёт значение, а не надпись»

### Приёмка
- [ ] Запустить `./gradlew :sample:list-detail:check :sample:list-detail-api:check` — `BUILD SUCCESSFUL`
- [ ] Запустить `./gradlew :sample:app-android:check :sample:app-desktop:check` — `BUILD SUCCESSFUL`
- [ ] Что даёт этот PR — проверено: в `FilterResult` и в `rememberSaveable` списка лежит `ItemFilter`
- [ ] Крайние случаи обработаны: образец JSON есть на каждое значение

## PR 2: у детали, настроек и фильтра свои маршруты
**Объём:** `detail/router/`, `settings/router/`, `filter/router/` — маршруты и образцы JSON; места использования; ≈ 15 файлов

### Задача 4: маршруты трёх экранов
- Создать: `КОД/detail/router/ItemDetailRoute.kt` — маршрут элемента
- Создать: `КОД/settings/router/ItemSettingsRoute.kt` — маршрут настроек
- Создать: `КОД/filter/router/ItemFilterRoute.kt` — маршрут фильтра с результатом
- Создать: спеки маршрутов и образцы JSON
- Изменить: `ТЕСТ/ListDetailScreensSpecData.kt` — `Json` маршрутов, пути образцов
- Изменить: `КОД/ListDetailScreens.kt`, `КОД/list/ItemList.kt`, `КОД/detail/ItemDetail.kt` — новые маршруты
- Изменить: `КОД/navigation/ListDetailRoute.kt` — остаются контейнер и список
- Изменить: `sample/list-detail/build.gradle.kts` — тестовые зависимости JSON

- [ ] 1. Тест: образец JSON на каждый маршрут

Создать `ТЕСТ/detail/router/ItemDetailRouteSpec.kt`:
```kotlin
package io.github.nakulov.strata.sample.list.detail.detail.router

import io.github.nakulov.kotestkit.serialization.withJson
import io.github.nakulov.strata.navigation.Route
import io.github.nakulov.strata.sample.list.detail.ITEM_DETAIL_ROUTE_RESOURCE
import io.github.nakulov.strata.sample.list.detail.makeRoutesJson
import io.kotest.core.spec.style.BehaviorSpec

class ItemDetailRouteSpec : BehaviorSpec({
    // Маршрут попадает в сохранённое дерево: образец ловит смену имени и формата.
    withJson(json = makeRoutesJson()) {
        shouldDecodeTest<Route>(resource = ITEM_DETAIL_ROUTE_RESOURCE, expected = ItemDetailRoute(id = 2))
        shouldEncodeTest<Route>(value = ItemDetailRoute(id = 2), resource = ITEM_DETAIL_ROUTE_RESOURCE)
    }
})
```

Создать `ТЕСТ/settings/router/ItemSettingsRouteSpec.kt`:
```kotlin
package io.github.nakulov.strata.sample.list.detail.settings.router

import io.github.nakulov.kotestkit.serialization.withJson
import io.github.nakulov.strata.navigation.Route
import io.github.nakulov.strata.sample.list.detail.ITEM_SETTINGS_ROUTE_RESOURCE
import io.github.nakulov.strata.sample.list.detail.makeRoutesJson
import io.kotest.core.spec.style.BehaviorSpec

class ItemSettingsRouteSpec : BehaviorSpec({
    // Маршрут попадает в сохранённое дерево: образец ловит смену имени и формата.
    withJson(json = makeRoutesJson()) {
        shouldDecodeTest<Route>(resource = ITEM_SETTINGS_ROUTE_RESOURCE, expected = ItemSettingsRoute)
        shouldEncodeTest<Route>(value = ItemSettingsRoute, resource = ITEM_SETTINGS_ROUTE_RESOURCE)
    }
})
```

Создать `ТЕСТ/filter/router/ItemFilterRouteSpec.kt`:
```kotlin
package io.github.nakulov.strata.sample.list.detail.filter.router

import io.github.nakulov.kotestkit.serialization.withJson
import io.github.nakulov.strata.navigation.Route
import io.github.nakulov.strata.sample.list.detail.ITEM_FILTER_ROUTE_RESOURCE
import io.github.nakulov.strata.sample.list.detail.makeRoutesJson
import io.kotest.core.spec.style.BehaviorSpec

class ItemFilterRouteSpec : BehaviorSpec({
    // Маршрут попадает в сохранённое дерево: образец ловит смену имени и формата.
    withJson(json = makeRoutesJson()) {
        shouldDecodeTest<Route>(resource = ITEM_FILTER_ROUTE_RESOURCE, expected = ItemFilterRoute)
        shouldEncodeTest<Route>(value = ItemFilterRoute, resource = ITEM_FILTER_ROUTE_RESOURCE)
    }
})
```

Создать `JSON/item_detail_route.json`:
```json
{
  "type": "list_detail_item",
  "id": 2
}
```

Создать `JSON/item_settings_route.json`:
```json
{
  "type": "list_detail_settings"
}
```

Создать `JSON/item_filter_route.json`:
```json
{
  "type": "list_detail_filter"
}
```

Заменить в `ТЕСТ/ListDetailScreensSpecData.kt`:
```kotlin
import androidx.compose.ui.geometry.Size
```
на:
```kotlin
import androidx.compose.ui.geometry.Size
import io.github.nakulov.kotestkit.serialization.DefaultTestJson
import io.github.nakulov.strata.navigation.Route
import io.github.nakulov.strata.sample.list.detail.detail.router.ItemDetailRoute
import io.github.nakulov.strata.sample.list.detail.filter.router.ItemFilterRoute
import io.github.nakulov.strata.sample.list.detail.settings.router.ItemSettingsRoute
import kotlinx.serialization.json.Json
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.polymorphic
import kotlinx.serialization.modules.subclass
```

Заменить в `ТЕСТ/ListDetailScreensSpecData.kt`:
```kotlin
const val EVEN_FILTER_SELECTED_TEXT = "Фильтр: Чётные"
```
на:
```kotlin
const val EVEN_FILTER_SELECTED_TEXT = "Фильтр: Чётные"

const val ITEM_DETAIL_ROUTE_RESOURCE = "list_detail/item_detail_route.json"
const val ITEM_SETTINGS_ROUTE_RESOURCE = "list_detail/item_settings_route.json"
const val ITEM_FILTER_ROUTE_RESOURCE = "list_detail/item_filter_route.json"

// Как в сохранённом дереве: маршрут — полиморфный Route, его имя — в поле type.
fun makeRoutesJson(): Json {
    return Json(DefaultTestJson) {
        serializersModule = SerializersModule {
            polymorphic(Route::class) {
                subclass(ItemDetailRoute::class)
                subclass(ItemSettingsRoute::class)
                subclass(ItemFilterRoute::class)
            }
        }
    }
}
```

Заменить в `sample/list-detail/build.gradle.kts`:
```kotlin
            implementation(projects.strataNavigationTest)
```
на:
```kotlin
            implementation(projects.strataNavigationTest)
            implementation(libs.kotestkit.serialization)
            implementation(libs.kotlinx.serialization.json)
```
- [ ] 2. Минимальный код: три маршрута и их использование

Создать `КОД/detail/router/ItemDetailRoute.kt`:
```kotlin
package io.github.nakulov.strata.sample.list.detail.detail.router

import io.github.nakulov.strata.navigation.Route
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// Имя — с префиксом модуля: Screens приложения держит маршруты всех примеров.
@Serializable
@SerialName("list_detail_item")
internal data class ItemDetailRoute(
    @SerialName("id")
    val id: Int,
) : Route
```

Создать `КОД/settings/router/ItemSettingsRoute.kt`:
```kotlin
package io.github.nakulov.strata.sample.list.detail.settings.router

import io.github.nakulov.strata.navigation.Route
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// Имя — с префиксом модуля: Screens приложения держит маршруты всех примеров.
@Serializable
@SerialName("list_detail_settings")
internal data object ItemSettingsRoute : Route
```

Создать `КОД/filter/router/ItemFilterRoute.kt`:
```kotlin
package io.github.nakulov.strata.sample.list.detail.filter.router

import io.github.nakulov.strata.navigation.ResultRoute
import io.github.nakulov.strata.sample.list.detail.api.model.FilterResult
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// Имя — с префиксом модуля: Screens приложения держит маршруты всех примеров.
@Serializable
@SerialName("list_detail_filter")
internal data object ItemFilterRoute : ResultRoute<FilterResult>
```

Заменить в `КОД/navigation/ListDetailRoute.kt`:
```kotlin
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

    @Serializable
    @SerialName("list_detail_filter")
    data object Filter : ListDetailRoute, ResultRoute<FilterResult>
}
```
на:
```kotlin
    ) : ListDetailRoute
}
```

Заменить в `КОД/navigation/ListDetailRoute.kt`:
```kotlin
import io.github.nakulov.strata.navigation.ResultRoute
import io.github.nakulov.strata.navigation.Route
import io.github.nakulov.strata.sample.list.detail.api.model.FilterResult
```
на:
```kotlin
import io.github.nakulov.strata.navigation.Route
```

Заменить в `КОД/ListDetailScreens.kt`:
```kotlin
        screen<ListDetailRoute.Item>(presentation = DetailPanePresentation) { route -> ItemDetail(route.id) },
        screen<ListDetailRoute.Settings>(presentation = DetailPanePresentation) { _ -> ItemSettings() },
        screen<ListDetailRoute.Filter, FilterResult>(presentation = BottomSheetPresentation()) { _ -> ItemFilter() },
```
на:
```kotlin
        screen<ItemDetailRoute>(presentation = DetailPanePresentation) { route -> ItemDetail(route.id) },
        screen<ItemSettingsRoute>(presentation = DetailPanePresentation) { _ -> ItemSettings() },
        screen<ItemFilterRoute, FilterResult>(presentation = BottomSheetPresentation()) { _ -> ItemFilter() },
```

Заменить в `КОД/ListDetailScreens.kt`:
```kotlin
import io.github.nakulov.strata.sample.list.detail.filter.ItemFilter
import io.github.nakulov.strata.sample.list.detail.list.ItemList
import io.github.nakulov.strata.sample.list.detail.navigation.ListDetailRoute
```
на:
```kotlin
import io.github.nakulov.strata.sample.list.detail.detail.router.ItemDetailRoute
import io.github.nakulov.strata.sample.list.detail.filter.ItemFilter
import io.github.nakulov.strata.sample.list.detail.filter.router.ItemFilterRoute
import io.github.nakulov.strata.sample.list.detail.list.ItemList
import io.github.nakulov.strata.sample.list.detail.navigation.ListDetailRoute
import io.github.nakulov.strata.sample.list.detail.settings.router.ItemSettingsRoute
```

Заменить в `КОД/detail/ItemDetail.kt`:
```kotlin
import io.github.nakulov.strata.sample.list.detail.navigation.ListDetailRoute
```
на:
```kotlin
import io.github.nakulov.strata.sample.list.detail.settings.router.ItemSettingsRoute
```

Заменить в `КОД/detail/ItemDetail.kt`:
```kotlin
                navigator.execute(NavigationCommand.Push(route = ListDetailRoute.Settings))
```
на:
```kotlin
                navigator.execute(NavigationCommand.Push(route = ItemSettingsRoute))
```

Заменить в `КОД/list/ItemList.kt`:
```kotlin
import io.github.nakulov.strata.sample.list.detail.filter.view.getFilterTitle
import io.github.nakulov.strata.sample.list.detail.navigation.ListDetailRoute
```
на:
```kotlin
import io.github.nakulov.strata.sample.list.detail.detail.router.ItemDetailRoute
import io.github.nakulov.strata.sample.list.detail.filter.router.ItemFilterRoute
import io.github.nakulov.strata.sample.list.detail.filter.view.getFilterTitle
```

Заменить в `КОД/list/ItemList.kt`:
```kotlin
        .filterIsInstance<ListDetailRoute.Item>()
```
на:
```kotlin
        .filterIsInstance<ItemDetailRoute>()
```

Заменить в `КОД/list/ItemList.kt`:
```kotlin
            val route = ListDetailRoute.Item(id = index + 1)
```
на:
```kotlin
            val route = ItemDetailRoute(id = index + 1)
```

Заменить в `КОД/list/ItemList.kt`:
```kotlin
private fun createOpenCommand(route: ListDetailRoute.Item): NavigationCommand {
```
на:
```kotlin
private fun createOpenCommand(route: ItemDetailRoute): NavigationCommand {
```

Заменить в `КОД/list/ItemList.kt`:
```kotlin
    return NavigationCommand.OnTop(push = NavigationCommand.Push(route = ListDetailRoute.Filter))
```
на:
```kotlin
    return NavigationCommand.OnTop(push = NavigationCommand.Push(route = ItemFilterRoute))
```
- [ ] 3. Запустить `./gradlew :sample:list-detail:desktopTest --tests '*RouteSpec*' --tests '*ListDetailScreensSpec*'` — `BUILD SUCCESSFUL`
- [ ] 4. Запустить `./gradlew :sample:list-detail:check` — `BUILD SUCCESSFUL`
- [ ] 5. Коммит: «У детали, настроек и фильтра свои маршруты»

### Приёмка
- [ ] Запустить `./gradlew :sample:list-detail:check` — `BUILD SUCCESSFUL`
- [ ] Что даёт этот PR — проверено: в `navigation/ListDetailRoute.kt` остались только контейнер и список
- [ ] Крайние случаи обработаны: имена маршрутов в образцах JSON прежние

## PR 3: у контейнера и списка свои маршруты
**Объём:** `shell/router/`, `list/router/` — маршруты и образцы JSON; `DemoScreens.kt` двух приложений; ≈ 12 файлов

### Задача 5: маршруты контейнера и списка
- Создать: `КОД/shell/router/ListDetailRoute.kt` — маршрут примера, публичный
- Создать: `КОД/list/router/ItemListRoute.kt` — маршрут списка
- Создать: спеки маршрутов и образцы JSON
- Изменить: `КОД/ListDetailScreens.kt`, `КОД/shell/ListDetailShell.kt`, `DemoScreens.kt` двух приложений — новые маршруты
- Изменить: `ТЕСТ/ListDetailScreensSpec.kt`, `ТЕСТ/ListDetailScreensSpecData.kt` — маршрут старта, образцы
- Удалить: `КОД/navigation/ListDetailRoute.kt`

- [ ] 1. Тест: образцы JSON двух маршрутов, старт UI-сценариев с `ListDetailRoute`

Создать `ТЕСТ/shell/router/ListDetailRouteSpec.kt`:
```kotlin
package io.github.nakulov.strata.sample.list.detail.shell.router

import io.github.nakulov.kotestkit.serialization.withJson
import io.github.nakulov.strata.navigation.Route
import io.github.nakulov.strata.sample.list.detail.LIST_DETAIL_ROUTE_RESOURCE
import io.github.nakulov.strata.sample.list.detail.makeRoutesJson
import io.kotest.core.spec.style.BehaviorSpec

class ListDetailRouteSpec : BehaviorSpec({
    // Маршрут попадает в сохранённое дерево: образец ловит смену имени и формата.
    withJson(json = makeRoutesJson()) {
        shouldDecodeTest<Route>(resource = LIST_DETAIL_ROUTE_RESOURCE, expected = ListDetailRoute)
        shouldEncodeTest<Route>(value = ListDetailRoute, resource = LIST_DETAIL_ROUTE_RESOURCE)
    }
})
```

Создать `ТЕСТ/list/router/ItemListRouteSpec.kt`:
```kotlin
package io.github.nakulov.strata.sample.list.detail.list.router

import io.github.nakulov.kotestkit.serialization.withJson
import io.github.nakulov.strata.navigation.Route
import io.github.nakulov.strata.sample.list.detail.ITEM_LIST_ROUTE_RESOURCE
import io.github.nakulov.strata.sample.list.detail.SECOND_LIST_TEXT
import io.github.nakulov.strata.sample.list.detail.makeRoutesJson
import io.kotest.core.spec.style.BehaviorSpec

class ItemListRouteSpec : BehaviorSpec({
    // Маршрут попадает в сохранённое дерево: образец ловит смену имени и формата.
    withJson(json = makeRoutesJson()) {
        shouldDecodeTest<Route>(resource = ITEM_LIST_ROUTE_RESOURCE, expected = ItemListRoute(title = SECOND_LIST_TEXT))
        shouldEncodeTest<Route>(value = ItemListRoute(title = SECOND_LIST_TEXT), resource = ITEM_LIST_ROUTE_RESOURCE)
    }
})
```

Создать `JSON/list_detail_route.json`:
```json
{
  "type": "list_detail"
}
```

Создать `JSON/item_list_route.json`:
```json
{
  "type": "list_detail_items",
  "title": "Второй список"
}
```

Заменить в `ТЕСТ/ListDetailScreensSpecData.kt`:
```kotlin
import io.github.nakulov.strata.sample.list.detail.settings.router.ItemSettingsRoute
```
на:
```kotlin
import io.github.nakulov.strata.sample.list.detail.list.router.ItemListRoute
import io.github.nakulov.strata.sample.list.detail.settings.router.ItemSettingsRoute
import io.github.nakulov.strata.sample.list.detail.shell.router.ListDetailRoute
```

Заменить в `ТЕСТ/ListDetailScreensSpecData.kt`:
```kotlin
const val ITEM_DETAIL_ROUTE_RESOURCE = "list_detail/item_detail_route.json"
```
на:
```kotlin
const val LIST_DETAIL_ROUTE_RESOURCE = "list_detail/list_detail_route.json"
const val ITEM_LIST_ROUTE_RESOURCE = "list_detail/item_list_route.json"
const val ITEM_DETAIL_ROUTE_RESOURCE = "list_detail/item_detail_route.json"
```

Заменить в `ТЕСТ/ListDetailScreensSpecData.kt`:
```kotlin
                subclass(ItemDetailRoute::class)
```
на:
```kotlin
                subclass(ListDetailRoute::class)
                subclass(ItemListRoute::class)
                subclass(ItemDetailRoute::class)
```

Заменить в `ТЕСТ/ListDetailScreensSpec.kt`:
```kotlin
import io.github.nakulov.strata.sample.list.detail.navigation.ListDetailRoute
```
на:
```kotlin
import io.github.nakulov.strata.sample.list.detail.shell.router.ListDetailRoute
```

Заменить везде в `ТЕСТ/ListDetailScreensSpec.kt`:
```kotlin
ListDetailRoute.Container,
```
на:
```kotlin
ListDetailRoute,
```
- [ ] 2. Минимальный код: два маршрута и их использование

Создать `КОД/shell/router/ListDetailRoute.kt`:
```kotlin
package io.github.nakulov.strata.sample.list.detail.shell.router

import io.github.nakulov.strata.navigation.Route
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** Маршрут примера «список и деталь»: контейнер с двумя вкладками. */
@Serializable
@SerialName("list_detail")
data object ListDetailRoute : Route
```

Создать `КОД/list/router/ItemListRoute.kt`:
```kotlin
package io.github.nakulov.strata.sample.list.detail.list.router

import io.github.nakulov.strata.navigation.Route
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// Имя — с префиксом модуля: Screens приложения держит маршруты всех примеров.
@Serializable
@SerialName("list_detail_items")
internal data class ItemListRoute(
    @SerialName("title")
    val title: String,
) : Route
```

Удалить `КОД/navigation/ListDetailRoute.kt`

Заменить в `КОД/ListDetailScreens.kt`:
```kotlin
import io.github.nakulov.strata.sample.list.detail.navigation.ListDetailRoute
import io.github.nakulov.strata.sample.list.detail.settings.router.ItemSettingsRoute
import io.github.nakulov.strata.sample.list.detail.shell.ListDetailShell
```
на:
```kotlin
import io.github.nakulov.strata.sample.list.detail.list.router.ItemListRoute
import io.github.nakulov.strata.sample.list.detail.settings.router.ItemSettingsRoute
import io.github.nakulov.strata.sample.list.detail.shell.ListDetailShell
import io.github.nakulov.strata.sample.list.detail.shell.router.ListDetailRoute
```

Заменить в `КОД/ListDetailScreens.kt`:
```kotlin
 * Экраны примера «список + деталь» для `Screens` приложения; пример открывается маршрутом
 * [ListDetailRoute.Container]: две вкладки со списками, деталь и её настройки — справа на широком окне, фильтр списка
 * — в sheet поверх обеих панелей. Хосту нужны стратегии `rememberListDetailStrategy()` и
 * `rememberBottomSheetStrategy()`: без первой экраны открываются по одному, без второй фильтр займёт всё окно.
```
на:
```kotlin
 * Экраны примера «список + деталь» для `Screens` приложения; пример открывается маршрутом [ListDetailRoute]:
 * две вкладки со списками, деталь и её настройки — справа на широком окне, фильтр списка — в sheet поверх обеих
 * панелей. Хосту нужны стратегии `rememberListDetailStrategy()` и `rememberBottomSheetStrategy()`: без первой экраны
 * открываются по одному, без второй фильтр займёт всё окно.
```

Заменить в `КОД/ListDetailScreens.kt`:
```kotlin
        screen<ListDetailRoute.Items>(presentation = ListPanePresentation { EmptyItem() }) { route ->
```
на:
```kotlin
        screen<ItemListRoute>(presentation = ListPanePresentation { EmptyItem() }) { route ->
```

Заменить в `КОД/ListDetailScreens.kt`:
```kotlin
private fun createContainer(): ScreenFactory<ListDetailRoute.Container> {
    return container<ListDetailRoute.Container>(
        tabsFunction = { _ ->
            listOf(ListDetailRoute.Items(title = FIRST_TAB), ListDetailRoute.Items(title = SECOND_TAB))
        },
    ) { _, scope -> ListDetailShell(scope) }
}
```
на:
```kotlin
private fun createContainer(): ScreenFactory<ListDetailRoute> {
    return container<ListDetailRoute>(
        tabsFunction = { _ -> listOf(ItemListRoute(title = FIRST_TAB), ItemListRoute(title = SECOND_TAB)) },
    ) { _, scope -> ListDetailShell(scope) }
}
```

Заменить в `КОД/shell/ListDetailShell.kt`:
```kotlin
import io.github.nakulov.strata.sample.list.detail.navigation.ListDetailRoute
```
на:
```kotlin
import io.github.nakulov.strata.sample.list.detail.list.router.ItemListRoute
```

Заменить в `КОД/shell/ListDetailShell.kt`:
```kotlin
    return if (tab is ListDetailRoute.Items) TAB_MARK + tab.title else ""
```
на:
```kotlin
    return if (tab is ItemListRoute) TAB_MARK + tab.title else ""
```

Заменить в `sample/app-android/src/main/kotlin/io/github/nakulov/strata/sample/app/android/navigation/DemoScreens.kt`:
```kotlin
import io.github.nakulov.strata.sample.list.detail.navigation.ListDetailRoute
```
на:
```kotlin
import io.github.nakulov.strata.sample.list.detail.shell.router.ListDetailRoute
```

Заменить в `sample/app-android/src/main/kotlin/io/github/nakulov/strata/sample/app/android/navigation/DemoScreens.kt`:
```kotlin
NavigationCommand.Push(route = ListDetailRoute.Container)
```
на:
```kotlin
NavigationCommand.Push(route = ListDetailRoute)
```

Заменить в `sample/app-desktop/src/main/kotlin/io/github/nakulov/strata/sample/app/desktop/navigation/DemoScreens.kt`:
```kotlin
import io.github.nakulov.strata.sample.list.detail.navigation.ListDetailRoute
```
на:
```kotlin
import io.github.nakulov.strata.sample.list.detail.shell.router.ListDetailRoute
```

Заменить в `sample/app-desktop/src/main/kotlin/io/github/nakulov/strata/sample/app/desktop/navigation/DemoScreens.kt`:
```kotlin
NavigationCommand.Push(route = ListDetailRoute.Container)
```
на:
```kotlin
NavigationCommand.Push(route = ListDetailRoute)
```
- [ ] 3. Запустить `./gradlew :sample:list-detail:desktopTest --tests '*RouteSpec*' --tests '*ListDetailScreensSpec*'` — `BUILD SUCCESSFUL`
- [ ] 4. Запустить `./gradlew :sample:list-detail:check` — `BUILD SUCCESSFUL`
- [ ] 5. Коммит: «У контейнера и списка свои маршруты»

### Приёмка
- [ ] Запустить `./gradlew :sample:list-detail:check` — `BUILD SUCCESSFUL`
- [ ] Запустить `./gradlew :sample:app-android:check :sample:app-desktop:check` — `BUILD SUCCESSFUL`
- [ ] Что даёт этот PR — проверено: пакета `navigation/` в примере нет, публичный маршрут один — `ListDetailRoute`
- [ ] Крайние случаи обработаны: имена маршрутов в образцах JSON прежние

## PR 4: настройки работают на `StrataScreen`
**Объём:** `settings/` — экран; `build.gradle.kts` — зависимости `strata-core` и `strata-screen`; `ListDetailScreensSpec.kt` — главный поток; ≈ 16 файлов

### Задача 6: фича и Router настроек
- Создать: `КОД/settings/feature/settings/` — фича, Actor, действие, состояние
- Создать: `КОД/settings/router/ItemSettingsNavigation.kt`, `ItemSettingsRouter.kt` — закрытие экрана
- Создать: `КОД/settings/view/ItemSettingsActions.kt` — действия экрана
- Создать: спеки фичи и Router
- Изменить: `sample/list-detail/build.gradle.kts` — `strata-core`, `strata-screen` и тестовые зависимости

- [ ] 1. Тест: закрытие — News, Router снимает экран

Создать `ТЕСТ/settings/feature/settings/ItemSettingsFeatureSpec.kt`:
```kotlin
package io.github.nakulov.strata.sample.list.detail.settings.feature.settings

import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.strata.core.accept
import io.github.nakulov.strata.core.test.test
import io.github.nakulov.strata.sample.list.detail.settings.feature.settings.model.ItemSettingsAction
import io.github.nakulov.strata.sample.list.detail.settings.feature.settings.model.ItemSettingsState
import io.github.nakulov.strata.sample.list.detail.settings.router.ItemSettingsNavigation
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
class ItemSettingsFeatureSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    val newsConsumer = mockk<(List<ItemSettingsNavigation>) -> Unit> {
        justRun { this@mockk(any()) }
    }
    val feature = ItemSettingsFeature()

    given(name = "настройки закрыли") {
        `when` {
            runTest {
                feature.test(this) { news ->
                    accept(ItemSettingsAction.Close)
                    advanceUntilIdle()
                    newsConsumer(news)
                }
            }
            then {
                verifySequence { newsConsumer(listOf(ItemSettingsNavigation.Closed)) }
                feature.state
                    .value shouldBe ItemSettingsState(title = "Настройки поверх элемента")
            }
        }
    }
})
```

Создать `ТЕСТ/settings/router/ItemSettingsRouterSpec.kt`:
```kotlin
package io.github.nakulov.strata.sample.list.detail.settings.router

import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.strata.navigation.command.NavigationCommand
import io.github.nakulov.strata.navigation.test.RecordingNavigator
import io.github.nakulov.strata.screen.log.StrataScreenLogger
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.kotest.matchers.shouldBe
import io.mockk.mockk

class ItemSettingsRouterSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    // Мок без заглушек: предупреждение экрана роняет тест.
    val logger = mockk<StrataScreenLogger>()
    val navigator = RecordingNavigator()
    val router = ItemSettingsRouter(navigator, logger)

    given(name = "настройки закрыты") {
        `when` {
            router.onNavigation(ItemSettingsNavigation.Closed)
            then {
                navigator.commands shouldBe listOf(NavigationCommand.Pop())
            }
        }
    }
})
```
- [ ] 2. Минимальный код: зависимости, фича, Router

Заменить в `sample/list-detail/build.gradle.kts`:
```kotlin
            implementation(projects.strataNavigationAdaptive)
            implementation(projects.strataNavigationMaterial3)
```
на:
```kotlin
            implementation(projects.strataCore)
            implementation(projects.strataNavigationAdaptive)
            implementation(projects.strataNavigationMaterial3)
            implementation(projects.strataScreen)
```

Заменить в `sample/list-detail/build.gradle.kts`:
```kotlin
            implementation(projects.strataNavigationTest)
            implementation(libs.kotestkit.serialization)
```
на:
```kotlin
            implementation(projects.strataCoreTest)
            implementation(projects.strataNavigationTest)
            implementation(libs.kotestkit.serialization)
            implementation(libs.kotlinx.coroutines.test)
```

Создать `КОД/settings/feature/settings/model/ItemSettingsAction.kt`:
```kotlin
package io.github.nakulov.strata.sample.list.detail.settings.feature.settings.model

import io.github.nakulov.strata.core.action.Action
import io.github.nakulov.strata.core.action.Wish

internal sealed interface ItemSettingsAction : Action {

    data object Close : ItemSettingsAction, Wish
}
```

Создать `КОД/settings/feature/settings/model/ItemSettingsState.kt`:
```kotlin
package io.github.nakulov.strata.sample.list.detail.settings.feature.settings.model

// Не сохраняется: текст задан фичей и не меняется.
internal data class ItemSettingsState(
    val title: String,
)
```

Создать `КОД/settings/feature/settings/ItemSettingsActor.kt`:
```kotlin
package io.github.nakulov.strata.sample.list.detail.settings.feature.settings

import io.github.nakulov.strata.core.actor.Actor
import io.github.nakulov.strata.core.actor.PassThroughHandler
import io.github.nakulov.strata.sample.list.detail.settings.feature.settings.model.ItemSettingsAction
import io.github.nakulov.strata.sample.list.detail.settings.feature.settings.model.ItemSettingsState

// Пример без загрузки: Effect — само действие.
internal class ItemSettingsActor : Actor<ItemSettingsAction, ItemSettingsState, ItemSettingsAction>() {

    init {
        handle<ItemSettingsAction.Close>(PassThroughHandler())
    }
}
```

Создать `КОД/settings/feature/settings/ItemSettingsFeature.kt`:
```kotlin
package io.github.nakulov.strata.sample.list.detail.settings.feature.settings

import io.github.nakulov.strata.core.Feature
import io.github.nakulov.strata.core.processor.Reaction
import io.github.nakulov.strata.sample.list.detail.settings.feature.settings.model.ItemSettingsAction
import io.github.nakulov.strata.sample.list.detail.settings.feature.settings.model.ItemSettingsState
import io.github.nakulov.strata.sample.list.detail.settings.router.ItemSettingsNavigation

private const val TITLE = "Настройки поверх элемента"

// Фича настроек: закрытие — News в Router. О том, что под экраном лежит элемент, фича не знает.
internal class ItemSettingsFeature :
    Feature<ItemSettingsAction, ItemSettingsState, ItemSettingsAction, ItemSettingsNavigation>(
        initialState = ItemSettingsState(title = TITLE),
        actor = ItemSettingsActor(),
        reducer = { state, _ -> state },
        postProcessor = { _, effect ->
            when (effect) {
                is ItemSettingsAction.Close -> listOf(Reaction.Out(news = ItemSettingsNavigation.Closed))
            }
        },
    )
```

Создать `КОД/settings/router/ItemSettingsNavigation.kt`:
```kotlin
package io.github.nakulov.strata.sample.list.detail.settings.router

import io.github.nakulov.strata.screen.news.NavigationNews

internal sealed interface ItemSettingsNavigation : NavigationNews {

    data object Closed : ItemSettingsNavigation
}
```

Создать `КОД/settings/router/ItemSettingsRouter.kt`:
```kotlin
package io.github.nakulov.strata.sample.list.detail.settings.router

import io.github.nakulov.strata.navigation.command.NavigationCommand
import io.github.nakulov.strata.navigation.holder.Navigator
import io.github.nakulov.strata.sample.list.detail.settings.view.ItemSettingsActions
import io.github.nakulov.strata.screen.log.StrataScreenLogger
import io.github.nakulov.strata.screen.news.Router

// Router настроек: снимает свою запись без результата, под ней остаётся элемент.
internal class ItemSettingsRouter(
    private val navigator: Navigator,
    logger: StrataScreenLogger,
) : Router<ItemSettingsNavigation, ItemSettingsActions>(
    navigationClass = ItemSettingsNavigation::class,
    logger = logger,
) {

    override fun onNavigation(news: ItemSettingsNavigation) {
        when (news) {
            is ItemSettingsNavigation.Closed -> navigator.execute(NavigationCommand.Pop())
        }
    }
}
```

Создать `КОД/settings/view/ItemSettingsActions.kt`:
```kotlin
package io.github.nakulov.strata.sample.list.detail.settings.view

import io.github.nakulov.strata.screen.view.ViewActions

internal interface ItemSettingsActions : ViewActions {

    fun close()
}
```
- [ ] 3. Запустить `./gradlew :sample:list-detail:desktopTest --tests '*ItemSettings*'` — `BUILD SUCCESSFUL`
- [ ] 4. Запустить `./gradlew :sample:list-detail:check` — `BUILD SUCCESSFUL`
- [ ] 5. Коммит: «Фича и Router настроек элемента»

### Задача 7: экран настроек
- Создать: `КОД/settings/ItemSettingsScreen.kt` — сборка экрана
- Создать: `КОД/settings/view/ItemSettingsView.kt`, `view/model/ItemSettingsViewState.kt` — отрисовка
- Создать: `КОД/settings/viewmodel/ItemSettingsViewModel.kt` — действия View в фичу
- Изменить: `КОД/ListDetailScreens.kt` — регистрация
- Изменить: `ТЕСТ/ListDetailScreensSpec.kt` — подмена `Dispatchers.Main`
- Удалить: `КОД/detail/ItemSettings.kt`

Новый сценарий не нужен: экран проверяет «широкое окно: настройки поверх элемента и обратно».

- [ ] 1. Тест: главный поток для `StrataView` и `viewModelScope`

Заменить в `ТЕСТ/ListDetailScreensSpec.kt`:
```kotlin
import io.mockk.mockk

@OptIn(ExperimentalTestApi::class)
class ListDetailScreensSpec : BehaviorSpec({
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
class ListDetailScreensSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    // Main нужен StrataView и viewModelScope; на десктопе его нет — подмена до теста.
    Dispatchers.setMain(UnconfinedTestDispatcher())
    afterSpec { Dispatchers.resetMain() }

```
- [ ] 2. Минимальный код: экран и регистрация

Создать `КОД/settings/view/model/ItemSettingsViewState.kt`:
```kotlin
package io.github.nakulov.strata.sample.list.detail.settings.view.model

import io.github.nakulov.strata.screen.view.ViewState

internal data class ItemSettingsViewState(
    val title: String,
) : ViewState
```

Создать `КОД/settings/view/ItemSettingsView.kt`:
```kotlin
package io.github.nakulov.strata.sample.list.detail.settings.view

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
import io.github.nakulov.strata.sample.list.detail.settings.view.model.ItemSettingsViewState
import io.github.nakulov.strata.screen.news.NoEvents
import io.github.nakulov.strata.screen.view.StrataView

private const val SCREEN_PADDING = 16
private const val CLOSE = "Назад к элементу"

internal class ItemSettingsView : StrataView<ItemSettingsViewState, NoEvents, ItemSettingsActions>() {

    @Composable
    override fun Content(state: ItemSettingsViewState, actions: ItemSettingsActions) {
        Column(
            modifier = Modifier.fillMaxSize()
                .background(Color.White)
                .padding(all = SCREEN_PADDING.dp),
        ) {
            BasicText(text = state.title)
            BasicText(text = CLOSE, modifier = Modifier.clickable { actions.close() })
        }
    }
}
```

Создать `КОД/settings/viewmodel/ItemSettingsViewModel.kt`:
```kotlin
package io.github.nakulov.strata.sample.list.detail.settings.viewmodel

import io.github.nakulov.strata.core.accept
import io.github.nakulov.strata.sample.list.detail.settings.feature.settings.ItemSettingsFeature
import io.github.nakulov.strata.sample.list.detail.settings.feature.settings.model.ItemSettingsAction
import io.github.nakulov.strata.sample.list.detail.settings.router.ItemSettingsRouter
import io.github.nakulov.strata.sample.list.detail.settings.view.ItemSettingsActions
import io.github.nakulov.strata.sample.list.detail.settings.view.model.ItemSettingsViewState
import io.github.nakulov.strata.screen.news.NoEvents
import io.github.nakulov.strata.screen.viewmodel.StrataViewModel
import io.github.nakulov.strata.screen.viewmodel.viewStateOf
import kotlinx.coroutines.flow.StateFlow

internal class ItemSettingsViewModel(
    private val feature: ItemSettingsFeature,
) : StrataViewModel<ItemSettingsViewState, NoEvents, ItemSettingsActions, ItemSettingsRouter>(
    features = listOf(feature),
    eventClass = NoEvents::class,
),
    ItemSettingsActions {

    override val viewState: StateFlow<ItemSettingsViewState> = viewStateOf(feature) { state ->
        ItemSettingsViewState(title = state.title)
    }

    override val actions: ItemSettingsActions
        get() = this

    override fun close() {
        feature.accept(ItemSettingsAction.Close)
    }
}
```

Создать `КОД/settings/ItemSettingsScreen.kt`:
```kotlin
package io.github.nakulov.strata.sample.list.detail.settings

import io.github.nakulov.strata.navigation.holder.Navigator
import io.github.nakulov.strata.sample.list.detail.settings.feature.settings.ItemSettingsFeature
import io.github.nakulov.strata.sample.list.detail.settings.router.ItemSettingsRouter
import io.github.nakulov.strata.sample.list.detail.settings.view.ItemSettingsActions
import io.github.nakulov.strata.sample.list.detail.settings.view.ItemSettingsView
import io.github.nakulov.strata.sample.list.detail.settings.view.model.ItemSettingsViewState
import io.github.nakulov.strata.sample.list.detail.settings.viewmodel.ItemSettingsViewModel
import io.github.nakulov.strata.screen.host.StrataScreen
import io.github.nakulov.strata.screen.log.StrataScreenLogger
import io.github.nakulov.strata.screen.news.NoEvents
import io.github.nakulov.strata.screen.view.StrataView

internal class ItemSettingsScreen :
    StrataScreen<ItemSettingsViewState, NoEvents, ItemSettingsActions, ItemSettingsRouter, ItemSettingsViewModel>(
        viewModelClass = ItemSettingsViewModel::class,
    ) {

    override val view: StrataView<ItemSettingsViewState, NoEvents, ItemSettingsActions> = ItemSettingsView()

    override fun createViewModel(): ItemSettingsViewModel {
        return ItemSettingsViewModel(ItemSettingsFeature())
    }

    override fun createRouter(navigator: Navigator, logger: StrataScreenLogger): ItemSettingsRouter {
        return ItemSettingsRouter(navigator, logger)
    }
}
```

Заменить в `КОД/ListDetailScreens.kt`:
```kotlin
        screen<ItemSettingsRoute>(presentation = DetailPanePresentation) { _ -> ItemSettings() },
```
на:
```kotlin
        screen<ItemSettingsRoute>(presentation = DetailPanePresentation) { _ ->
            val settingsScreen = remember { ItemSettingsScreen() }
            settingsScreen.Content()
        },
```

Заменить в `КОД/ListDetailScreens.kt`:
```kotlin
import io.github.nakulov.strata.sample.list.detail.detail.ItemSettings
import io.github.nakulov.strata.sample.list.detail.detail.router.ItemDetailRoute
```
на:
```kotlin
import io.github.nakulov.strata.sample.list.detail.detail.router.ItemDetailRoute
```

Заменить в `КОД/ListDetailScreens.kt`:
```kotlin
import io.github.nakulov.strata.sample.list.detail.settings.router.ItemSettingsRoute
```
на:
```kotlin
import io.github.nakulov.strata.sample.list.detail.settings.ItemSettingsScreen
import io.github.nakulov.strata.sample.list.detail.settings.router.ItemSettingsRoute
```

Заменить в `КОД/ListDetailScreens.kt`:
```kotlin
import io.github.nakulov.strata.navigation.adaptive.presentation.DetailPanePresentation
```
на:
```kotlin
import androidx.compose.runtime.remember
import io.github.nakulov.strata.navigation.adaptive.presentation.DetailPanePresentation
```

Удалить `КОД/detail/ItemSettings.kt`
- [ ] 3. Запустить `./gradlew :sample:list-detail:desktopTest --tests '*ListDetailScreensSpec*'` — `BUILD SUCCESSFUL`
- [ ] 4. Запустить `./gradlew :sample:list-detail:check` — `BUILD SUCCESSFUL`
- [ ] 5. Коммит: «Настройки элемента работают на StrataScreen»

### Приёмка
- [ ] Запустить `./gradlew :sample:list-detail:check` — `BUILD SUCCESSFUL`
- [ ] Запустить `! grep -rq "LocalNavigator" sample/list-detail/src/commonMain/kotlin/io/github/nakulov/strata/sample/list/detail/settings` — код выхода 0
- [ ] Что даёт этот PR — проверено: настройки закрываются через News
- [ ] Крайние случаи обработаны: под настройками остаётся элемент и подсветка

## PR 5: фильтр работает на `StrataScreen`
**Объём:** `filter/` — экран; ≈ 14 файлов

### Задача 8: фича и Router фильтра
- Создать: `КОД/filter/feature/filter/` — фича, Actor, действие, состояние
- Создать: `КОД/filter/router/ItemFilterNavigation.kt`, `ItemFilterRouter.kt` — закрытие с результатом
- Создать: `КОД/filter/view/ItemFilterActions.kt` — действия экрана
- Создать: спеки фичи и Router

- [ ] 1. Тест: выбор — News со значением, Router закрывает экран с результатом

Создать `ТЕСТ/filter/feature/filter/ItemFilterFeatureSpec.kt`:
```kotlin
package io.github.nakulov.strata.sample.list.detail.filter.feature.filter

import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.strata.core.accept
import io.github.nakulov.strata.core.test.test
import io.github.nakulov.strata.sample.list.detail.api.model.ItemFilter
import io.github.nakulov.strata.sample.list.detail.filter.feature.filter.model.ItemFilterAction
import io.github.nakulov.strata.sample.list.detail.filter.feature.filter.model.ItemFilterState
import io.github.nakulov.strata.sample.list.detail.filter.router.ItemFilterNavigation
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
class ItemFilterFeatureSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    val newsConsumer = mockk<(List<ItemFilterNavigation>) -> Unit> {
        justRun { this@mockk(any()) }
    }
    val feature = ItemFilterFeature()

    given(name = "выбраны чётные") {
        `when` {
            runTest {
                feature.test(this) { news ->
                    accept(ItemFilterAction.Select(filter = ItemFilter.Even))
                    advanceUntilIdle()
                    newsConsumer(news)
                }
            }
            then {
                verifySequence { newsConsumer(listOf(ItemFilterNavigation.Selected(filter = ItemFilter.Even))) }
                feature.state
                    .value shouldBe ItemFilterState(
                    filters = listOf(
                        ItemFilter.All,
                        ItemFilter.Even,
                        ItemFilter.Odd,
                    ),
                )
            }
        }
    }
})
```

Создать `ТЕСТ/filter/router/ItemFilterRouterSpec.kt`:
```kotlin
package io.github.nakulov.strata.sample.list.detail.filter.router

import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.strata.navigation.command.NavigationCommand
import io.github.nakulov.strata.navigation.test.RecordingNavigator
import io.github.nakulov.strata.sample.list.detail.api.model.FilterResult
import io.github.nakulov.strata.sample.list.detail.api.model.ItemFilter
import io.github.nakulov.strata.screen.log.StrataScreenLogger
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.kotest.matchers.shouldBe
import io.mockk.mockk

class ItemFilterRouterSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    // Мок без заглушек: предупреждение экрана роняет тест.
    val logger = mockk<StrataScreenLogger>()
    val navigator = RecordingNavigator()
    val router = ItemFilterRouter(navigator, logger)

    given(name = "фильтр выбран") {
        `when` {
            router.onNavigation(ItemFilterNavigation.Selected(filter = ItemFilter.Odd))
            then {
                navigator.commands shouldBe listOf(
                    NavigationCommand.Pop(result = FilterResult(filter = ItemFilter.Odd)),
                )
            }
        }
    }
})
```
- [ ] 2. Минимальный код: фича и Router

Создать `КОД/filter/feature/filter/model/ItemFilterAction.kt`:
```kotlin
package io.github.nakulov.strata.sample.list.detail.filter.feature.filter.model

import io.github.nakulov.strata.core.action.Action
import io.github.nakulov.strata.core.action.Wish
import io.github.nakulov.strata.sample.list.detail.api.model.ItemFilter

internal sealed interface ItemFilterAction : Action {

    data class Select(
        val filter: ItemFilter,
    ) : ItemFilterAction,
        Wish
}
```

Создать `КОД/filter/feature/filter/model/ItemFilterState.kt`:
```kotlin
package io.github.nakulov.strata.sample.list.detail.filter.feature.filter.model

import io.github.nakulov.strata.sample.list.detail.api.model.ItemFilter

// Не сохраняется: набор значений задан фичей и не меняется.
internal data class ItemFilterState(
    val filters: List<ItemFilter>,
)
```

Создать `КОД/filter/feature/filter/ItemFilterActor.kt`:
```kotlin
package io.github.nakulov.strata.sample.list.detail.filter.feature.filter

import io.github.nakulov.strata.core.actor.Actor
import io.github.nakulov.strata.core.actor.PassThroughHandler
import io.github.nakulov.strata.sample.list.detail.filter.feature.filter.model.ItemFilterAction
import io.github.nakulov.strata.sample.list.detail.filter.feature.filter.model.ItemFilterState

// Пример без загрузки: Effect — само действие.
internal class ItemFilterActor : Actor<ItemFilterAction, ItemFilterState, ItemFilterAction>() {

    init {
        handle<ItemFilterAction.Select>(PassThroughHandler())
    }
}
```

Создать `КОД/filter/feature/filter/ItemFilterFeature.kt`:
```kotlin
package io.github.nakulov.strata.sample.list.detail.filter.feature.filter

import io.github.nakulov.strata.core.Feature
import io.github.nakulov.strata.core.processor.Reaction
import io.github.nakulov.strata.sample.list.detail.api.model.ItemFilter
import io.github.nakulov.strata.sample.list.detail.filter.feature.filter.model.ItemFilterAction
import io.github.nakulov.strata.sample.list.detail.filter.feature.filter.model.ItemFilterState
import io.github.nakulov.strata.sample.list.detail.filter.router.ItemFilterNavigation

// Фича фильтра: выбор — News в Router. О том, что экран показан в sheet, фича не знает.
internal class ItemFilterFeature :
    Feature<ItemFilterAction, ItemFilterState, ItemFilterAction, ItemFilterNavigation>(
        initialState = ItemFilterState(filters = ItemFilter.entries),
        actor = ItemFilterActor(),
        reducer = { state, _ -> state },
        postProcessor = { _, effect ->
            when (effect) {
                is ItemFilterAction.Select -> listOf(
                    Reaction.Out(news = ItemFilterNavigation.Selected(filter = effect.filter)),
                )
            }
        },
    )
```

Создать `КОД/filter/router/ItemFilterNavigation.kt`:
```kotlin
package io.github.nakulov.strata.sample.list.detail.filter.router

import io.github.nakulov.strata.sample.list.detail.api.model.ItemFilter
import io.github.nakulov.strata.screen.news.NavigationNews

internal sealed interface ItemFilterNavigation : NavigationNews {

    data class Selected(
        val filter: ItemFilter,
    ) : ItemFilterNavigation
}
```

Создать `КОД/filter/router/ItemFilterRouter.kt`:
```kotlin
package io.github.nakulov.strata.sample.list.detail.filter.router

import io.github.nakulov.strata.navigation.command.NavigationCommand
import io.github.nakulov.strata.navigation.holder.Navigator
import io.github.nakulov.strata.sample.list.detail.api.model.FilterResult
import io.github.nakulov.strata.sample.list.detail.api.model.ItemFilter
import io.github.nakulov.strata.sample.list.detail.filter.view.ItemFilterActions
import io.github.nakulov.strata.screen.log.StrataScreenLogger
import io.github.nakulov.strata.screen.news.Router

// Router фильтра: результат получает список, открывший фильтр, а не элемент под sheet.
internal class ItemFilterRouter(
    private val navigator: Navigator,
    logger: StrataScreenLogger,
) : Router<ItemFilterNavigation, ItemFilterActions>(
    navigationClass = ItemFilterNavigation::class,
    logger = logger,
) {

    override fun onNavigation(news: ItemFilterNavigation) {
        when (news) {
            is ItemFilterNavigation.Selected -> finish(news.filter)
        }
    }

    private fun finish(filter: ItemFilter) {
        navigator.execute(NavigationCommand.Pop(result = FilterResult(filter = filter)))
    }
}
```

Создать `КОД/filter/view/ItemFilterActions.kt`:
```kotlin
package io.github.nakulov.strata.sample.list.detail.filter.view

import io.github.nakulov.strata.sample.list.detail.api.model.ItemFilter
import io.github.nakulov.strata.screen.view.ViewActions

internal interface ItemFilterActions : ViewActions {

    fun select(filter: ItemFilter)
}
```
- [ ] 3. Запустить `./gradlew :sample:list-detail:desktopTest --tests '*ItemFilter*'` — `BUILD SUCCESSFUL`
- [ ] 4. Запустить `./gradlew :sample:list-detail:check` — `BUILD SUCCESSFUL`
- [ ] 5. Коммит: «Фича и Router фильтра списка»

### Задача 9: экран фильтра
- Создать: `КОД/filter/ItemFilterScreen.kt` — сборка экрана
- Создать: `КОД/filter/view/ItemFilterView.kt`, `view/model/ItemFilterViewState.kt` — отрисовка
- Создать: `КОД/filter/viewmodel/ItemFilterViewModel.kt` — действия View в фичу
- Изменить: `КОД/ListDetailScreens.kt` — регистрация
- Удалить: `КОД/filter/ItemFilter.kt`

- [ ] 1. Тест: не применим новый — экран проверяют сценарии «фильтр поверх элемента, результат — списку» и «счёт элемента и фильтр, затем процесс убит» в `ListDetailScreensSpec`
- [ ] 2. Минимальный код: экран и регистрация

Создать `КОД/filter/view/model/ItemFilterViewState.kt`:
```kotlin
package io.github.nakulov.strata.sample.list.detail.filter.view.model

import io.github.nakulov.strata.sample.list.detail.api.model.ItemFilter
import io.github.nakulov.strata.screen.view.ViewState

internal data class ItemFilterViewState(
    val filters: List<ItemFilter>,
) : ViewState
```

Создать `КОД/filter/view/ItemFilterView.kt`:
```kotlin
package io.github.nakulov.strata.sample.list.detail.filter.view

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import io.github.nakulov.strata.sample.list.detail.filter.view.model.ItemFilterViewState
import io.github.nakulov.strata.screen.news.NoEvents
import io.github.nakulov.strata.screen.view.StrataView

private const val SCREEN_PADDING = 16
private const val TITLE = "Фильтр списка"

internal class ItemFilterView : StrataView<ItemFilterViewState, NoEvents, ItemFilterActions>() {

    @Composable
    override fun Content(state: ItemFilterViewState, actions: ItemFilterActions) {
        Column(
            modifier = Modifier.fillMaxWidth()
                .background(Color.White)
                .padding(all = SCREEN_PADDING.dp),
        ) {
            BasicText(text = TITLE)
            state.filters
                .forEach { filter ->
                    BasicText(
                        text = getFilterTitle(filter),
                        modifier = Modifier.clickable { actions.select(filter) },
                    )
                }
        }
    }
}
```

Создать `КОД/filter/viewmodel/ItemFilterViewModel.kt`:
```kotlin
package io.github.nakulov.strata.sample.list.detail.filter.viewmodel

import io.github.nakulov.strata.core.accept
import io.github.nakulov.strata.sample.list.detail.api.model.ItemFilter
import io.github.nakulov.strata.sample.list.detail.filter.feature.filter.ItemFilterFeature
import io.github.nakulov.strata.sample.list.detail.filter.feature.filter.model.ItemFilterAction
import io.github.nakulov.strata.sample.list.detail.filter.router.ItemFilterRouter
import io.github.nakulov.strata.sample.list.detail.filter.view.ItemFilterActions
import io.github.nakulov.strata.sample.list.detail.filter.view.model.ItemFilterViewState
import io.github.nakulov.strata.screen.news.NoEvents
import io.github.nakulov.strata.screen.viewmodel.StrataViewModel
import io.github.nakulov.strata.screen.viewmodel.viewStateOf
import kotlinx.coroutines.flow.StateFlow

internal class ItemFilterViewModel(
    private val feature: ItemFilterFeature,
) : StrataViewModel<ItemFilterViewState, NoEvents, ItemFilterActions, ItemFilterRouter>(
    features = listOf(feature),
    eventClass = NoEvents::class,
),
    ItemFilterActions {

    override val viewState: StateFlow<ItemFilterViewState> = viewStateOf(feature) { state ->
        ItemFilterViewState(filters = state.filters)
    }

    override val actions: ItemFilterActions
        get() = this

    override fun select(filter: ItemFilter) {
        feature.accept(ItemFilterAction.Select(filter = filter))
    }
}
```

Создать `КОД/filter/ItemFilterScreen.kt`:
```kotlin
package io.github.nakulov.strata.sample.list.detail.filter

import io.github.nakulov.strata.navigation.holder.Navigator
import io.github.nakulov.strata.sample.list.detail.filter.feature.filter.ItemFilterFeature
import io.github.nakulov.strata.sample.list.detail.filter.router.ItemFilterRouter
import io.github.nakulov.strata.sample.list.detail.filter.view.ItemFilterActions
import io.github.nakulov.strata.sample.list.detail.filter.view.ItemFilterView
import io.github.nakulov.strata.sample.list.detail.filter.view.model.ItemFilterViewState
import io.github.nakulov.strata.sample.list.detail.filter.viewmodel.ItemFilterViewModel
import io.github.nakulov.strata.screen.host.StrataScreen
import io.github.nakulov.strata.screen.log.StrataScreenLogger
import io.github.nakulov.strata.screen.news.NoEvents
import io.github.nakulov.strata.screen.view.StrataView

internal class ItemFilterScreen :
    StrataScreen<ItemFilterViewState, NoEvents, ItemFilterActions, ItemFilterRouter, ItemFilterViewModel>(
        viewModelClass = ItemFilterViewModel::class,
    ) {

    override val view: StrataView<ItemFilterViewState, NoEvents, ItemFilterActions> = ItemFilterView()

    override fun createViewModel(): ItemFilterViewModel {
        return ItemFilterViewModel(ItemFilterFeature())
    }

    override fun createRouter(navigator: Navigator, logger: StrataScreenLogger): ItemFilterRouter {
        return ItemFilterRouter(navigator, logger)
    }
}
```

Заменить в `КОД/ListDetailScreens.kt`:
```kotlin
        screen<ItemFilterRoute, FilterResult>(presentation = BottomSheetPresentation()) { _ -> ItemFilter() },
```
на:
```kotlin
        screen<ItemFilterRoute, FilterResult>(presentation = BottomSheetPresentation()) { _ ->
            val filterScreen = remember { ItemFilterScreen() }
            filterScreen.Content()
        },
```

Заменить в `КОД/ListDetailScreens.kt`:
```kotlin
import io.github.nakulov.strata.sample.list.detail.filter.ItemFilter
```
на:
```kotlin
import io.github.nakulov.strata.sample.list.detail.filter.ItemFilterScreen
```

Удалить `КОД/filter/ItemFilter.kt`
- [ ] 3. Запустить `./gradlew :sample:list-detail:desktopTest --tests '*ListDetailScreensSpec*'` — `BUILD SUCCESSFUL`
- [ ] 4. Запустить `./gradlew :sample:list-detail:check` — `BUILD SUCCESSFUL`
- [ ] 5. Коммит: «Фильтр списка работает на StrataScreen»

### Приёмка
- [ ] Запустить `./gradlew :sample:list-detail:check` — `BUILD SUCCESSFUL`
- [ ] Запустить `! grep -rq "LocalNavigator" sample/list-detail/src/commonMain/kotlin/io/github/nakulov/strata/sample/list/detail/filter` — код выхода 0
- [ ] Что даёт этот PR — проверено: выбор фильтра закрывает экран через News
- [ ] Крайние случаи обработаны: результат получает список, элемент под sheet остаётся открытым; шторка закрыта без выбора — обработки нет, список результата не получает

## PR 6: деталь работает на `StrataScreen`
**Объём:** `detail/` — экран, счёт в `Saver`; ≈ 18 файлов

### Задача 10: фича, `Saver` и Router детали
- Создать: `КОД/detail/feature/detail/` — фича, Actor, Reducer, действие, состояние, сохранение
- Создать: `КОД/detail/router/ItemDetailNavigation.kt`, `ItemDetailRouter.kt` — открытие настроек
- Создать: `КОД/detail/view/ItemDetailActions.kt` — действия экрана
- Создать: спеки фичи, `Saver` и Router

- [ ] 1. Тест: счёт в состоянии, настройки — News, сохраняется только счёт

Создать `ТЕСТ/detail/feature/detail/ItemDetailFeatureSpec.kt`:
```kotlin
package io.github.nakulov.strata.sample.list.detail.detail.feature.detail

import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.strata.core.accept
import io.github.nakulov.strata.core.test.test
import io.github.nakulov.strata.sample.list.detail.detail.feature.detail.model.ItemDetailAction
import io.github.nakulov.strata.sample.list.detail.detail.feature.detail.model.ItemDetailState
import io.github.nakulov.strata.sample.list.detail.detail.router.ItemDetailNavigation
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
class ItemDetailFeatureSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    val newsConsumer = mockk<(List<ItemDetailNavigation>) -> Unit> {
        justRun { this@mockk(any()) }
    }
    val feature = ItemDetailFeature(id = 2)

    given(name = "плюс один") {
        `when` {
            runTest {
                feature.test(this) { news ->
                    accept(ItemDetailAction.Increment)
                    advanceUntilIdle()
                    newsConsumer(news)
                }
            }
            then {
                verifySequence { newsConsumer(emptyList()) }
                feature.state
                    .value shouldBe ItemDetailState(id = 2, count = 1)
            }
        }
    }

    given(name = "открыты настройки") {
        `when` {
            runTest {
                feature.test(this) { news ->
                    accept(ItemDetailAction.OpenSettings)
                    advanceUntilIdle()
                    newsConsumer(news)
                }
            }
            then {
                verifySequence { newsConsumer(listOf(ItemDetailNavigation.OpenSettings)) }
                feature.state
                    .value shouldBe ItemDetailState(id = 2, count = 0)
            }
        }
    }
})
```

Создать `ТЕСТ/detail/feature/detail/saving/ItemDetailSaverSpec.kt`:
```kotlin
package io.github.nakulov.strata.sample.list.detail.detail.feature.detail.saving

import io.github.nakulov.kotestkit.TestOptions
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.strata.sample.list.detail.detail.feature.detail.model.ItemDetailState
import io.kotest.core.spec.style.BehaviorSpec

class ItemDetailSaverSpec : BehaviorSpec({
    val saver = ItemDetailSaver()

    shouldReturnTest(
        expected = ItemDetailSaved(count = 2),
        options = TestOptions(name = "save отдаёт только счёт"),
    ) {
        saver.save(ItemDetailState(id = 1, count = 2))
    }

    shouldReturnTest(
        expected = ItemDetailState(id = 1, count = 2),
        options = TestOptions(name = "restore берёт счёт, номер — из маршрута"),
    ) {
        saver.restore(initial = ItemDetailState(id = 1, count = 0), saved = ItemDetailSaved(count = 2))
    }
})
```

Создать `ТЕСТ/detail/router/ItemDetailRouterSpec.kt`:
```kotlin
package io.github.nakulov.strata.sample.list.detail.detail.router

import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.strata.navigation.command.NavigationCommand
import io.github.nakulov.strata.navigation.test.RecordingNavigator
import io.github.nakulov.strata.sample.list.detail.settings.router.ItemSettingsRoute
import io.github.nakulov.strata.screen.log.StrataScreenLogger
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.kotest.matchers.shouldBe
import io.mockk.mockk

class ItemDetailRouterSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    // Мок без заглушек: предупреждение экрана роняет тест.
    val logger = mockk<StrataScreenLogger>()
    val navigator = RecordingNavigator()
    val router = ItemDetailRouter(navigator, logger)

    given(name = "открыты настройки") {
        `when` {
            router.onNavigation(ItemDetailNavigation.OpenSettings)
            then {
                navigator.commands shouldBe listOf(NavigationCommand.Push(route = ItemSettingsRoute))
            }
        }
    }
})
```
- [ ] 2. Минимальный код: фича, `Saver`, Router

Создать `КОД/detail/feature/detail/model/ItemDetailAction.kt`:
```kotlin
package io.github.nakulov.strata.sample.list.detail.detail.feature.detail.model

import io.github.nakulov.strata.core.action.Action
import io.github.nakulov.strata.core.action.Wish

internal sealed interface ItemDetailAction : Action {

    data object Increment : ItemDetailAction, Wish

    data object OpenSettings : ItemDetailAction, Wish
}
```

Создать `КОД/detail/feature/detail/model/ItemDetailState.kt`:
```kotlin
package io.github.nakulov.strata.sample.list.detail.detail.feature.detail.model

internal data class ItemDetailState(
    val id: Int,
    val count: Int,
)
```

Создать `КОД/detail/feature/detail/saving/ItemDetailSaved.kt`:
```kotlin
package io.github.nakulov.strata.sample.list.detail.detail.feature.detail.saving

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class ItemDetailSaved(
    @SerialName("count")
    val count: Int,
)
```

Создать `КОД/detail/feature/detail/saving/ItemDetailSaver.kt`:
```kotlin
package io.github.nakulov.strata.sample.list.detail.detail.feature.detail.saving

import io.github.nakulov.strata.core.saving.Saver
import io.github.nakulov.strata.sample.list.detail.detail.feature.detail.model.ItemDetailState
import kotlinx.serialization.serializer

// Номер не сохраняется: он приходит из маршрута элемента.
internal class ItemDetailSaver : Saver<ItemDetailState, ItemDetailSaved>(serializer<ItemDetailSaved>()) {

    override fun save(state: ItemDetailState): ItemDetailSaved {
        return ItemDetailSaved(count = state.count)
    }

    override fun restore(initial: ItemDetailState, saved: ItemDetailSaved): ItemDetailState {
        return initial.copy(count = saved.count)
    }
}
```

Создать `КОД/detail/feature/detail/ItemDetailActor.kt`:
```kotlin
package io.github.nakulov.strata.sample.list.detail.detail.feature.detail

import io.github.nakulov.strata.core.actor.Actor
import io.github.nakulov.strata.core.actor.PassThroughHandler
import io.github.nakulov.strata.sample.list.detail.detail.feature.detail.model.ItemDetailAction
import io.github.nakulov.strata.sample.list.detail.detail.feature.detail.model.ItemDetailState

// Пример без загрузки: Effect — само действие.
internal class ItemDetailActor : Actor<ItemDetailAction, ItemDetailState, ItemDetailAction>() {

    init {
        handle<ItemDetailAction.Increment>(PassThroughHandler())
        handle<ItemDetailAction.OpenSettings>(PassThroughHandler())
    }
}
```

Создать `КОД/detail/feature/detail/ItemDetailReducer.kt`:
```kotlin
package io.github.nakulov.strata.sample.list.detail.detail.feature.detail

import io.github.nakulov.strata.core.Reducer
import io.github.nakulov.strata.sample.list.detail.detail.feature.detail.model.ItemDetailAction
import io.github.nakulov.strata.sample.list.detail.detail.feature.detail.model.ItemDetailState

internal object ItemDetailReducer : Reducer<ItemDetailState, ItemDetailAction> {

    override fun reduce(state: ItemDetailState, effect: ItemDetailAction): ItemDetailState {
        return when (effect) {
            is ItemDetailAction.Increment -> state.copy(count = state.count + 1)
            is ItemDetailAction.OpenSettings -> state
        }
    }
}
```

Создать `КОД/detail/feature/detail/ItemDetailFeature.kt`:
```kotlin
package io.github.nakulov.strata.sample.list.detail.detail.feature.detail

import io.github.nakulov.strata.core.Feature
import io.github.nakulov.strata.core.processor.Reaction
import io.github.nakulov.strata.sample.list.detail.detail.feature.detail.model.ItemDetailAction
import io.github.nakulov.strata.sample.list.detail.detail.feature.detail.model.ItemDetailState
import io.github.nakulov.strata.sample.list.detail.detail.feature.detail.saving.ItemDetailSaver
import io.github.nakulov.strata.sample.list.detail.detail.router.ItemDetailNavigation

// Фича элемента: счёт сохраняется, открытие настроек — News в Router.
internal class ItemDetailFeature(
    id: Int,
) : Feature<ItemDetailAction, ItemDetailState, ItemDetailAction, ItemDetailNavigation>(
    initialState = ItemDetailState(id = id, count = 0),
    actor = ItemDetailActor(),
    reducer = ItemDetailReducer,
    postProcessor = { _, effect ->
        when (effect) {
            is ItemDetailAction.Increment -> emptyList()
            is ItemDetailAction.OpenSettings -> listOf(Reaction.Out(news = ItemDetailNavigation.OpenSettings))
        }
    },
    saver = ItemDetailSaver(),
)
```

Создать `КОД/detail/router/ItemDetailNavigation.kt`:
```kotlin
package io.github.nakulov.strata.sample.list.detail.detail.router

import io.github.nakulov.strata.screen.news.NavigationNews

internal sealed interface ItemDetailNavigation : NavigationNews {

    data object OpenSettings : ItemDetailNavigation
}
```

Создать `КОД/detail/router/ItemDetailRouter.kt`:
```kotlin
package io.github.nakulov.strata.sample.list.detail.detail.router

import io.github.nakulov.strata.navigation.command.NavigationCommand
import io.github.nakulov.strata.navigation.holder.Navigator
import io.github.nakulov.strata.sample.list.detail.detail.view.ItemDetailActions
import io.github.nakulov.strata.sample.list.detail.settings.router.ItemSettingsRoute
import io.github.nakulov.strata.screen.log.StrataScreenLogger
import io.github.nakulov.strata.screen.news.Router

// Router элемента: настройки ложатся поверх элемента в тот же стек.
internal class ItemDetailRouter(
    private val navigator: Navigator,
    logger: StrataScreenLogger,
) : Router<ItemDetailNavigation, ItemDetailActions>(
    navigationClass = ItemDetailNavigation::class,
    logger = logger,
) {

    override fun onNavigation(news: ItemDetailNavigation) {
        when (news) {
            is ItemDetailNavigation.OpenSettings -> navigator.execute(NavigationCommand.Push(route = ItemSettingsRoute))
        }
    }
}
```

Создать `КОД/detail/view/ItemDetailActions.kt`:
```kotlin
package io.github.nakulov.strata.sample.list.detail.detail.view

import io.github.nakulov.strata.screen.view.ViewActions

internal interface ItemDetailActions : ViewActions {

    fun increment()

    fun openSettings()
}
```
- [ ] 3. Запустить `./gradlew :sample:list-detail:desktopTest --tests '*ItemDetail*'` — `BUILD SUCCESSFUL`
- [ ] 4. Запустить `./gradlew :sample:list-detail:check` — `BUILD SUCCESSFUL`
- [ ] 5. Коммит: «Фича, Saver и Router элемента»

### Задача 11: экран детали
- Создать: `КОД/detail/ItemDetailScreen.kt` — сборка экрана
- Создать: `КОД/detail/view/ItemDetailView.kt`, `view/model/ItemDetailViewState.kt` — отрисовка
- Создать: `КОД/detail/viewmodel/ItemDetailViewModel.kt` — действия View в фичу
- Изменить: `КОД/ListDetailScreens.kt` — регистрация
- Удалить: `КОД/detail/ItemDetail.kt`

- [ ] 1. Тест: не применим новый — экран проверяют сценарии «тап по уже открытому элементу», «настройки поверх элемента и обратно» и «счёт элемента и фильтр, затем процесс убит» в `ListDetailScreensSpec`
- [ ] 2. Минимальный код: экран и регистрация

Создать `КОД/detail/view/model/ItemDetailViewState.kt`:
```kotlin
package io.github.nakulov.strata.sample.list.detail.detail.view.model

import io.github.nakulov.strata.screen.view.ViewState

internal data class ItemDetailViewState(
    val id: Int,
    val count: Int,
) : ViewState
```

Создать `КОД/detail/view/ItemDetailView.kt`:
```kotlin
package io.github.nakulov.strata.sample.list.detail.detail.view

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
import io.github.nakulov.strata.sample.list.detail.detail.view.model.ItemDetailViewState
import io.github.nakulov.strata.screen.news.NoEvents
import io.github.nakulov.strata.screen.view.StrataView

private const val SCREEN_PADDING = 16
private const val TITLE = "Элемент "
private const val COUNT_PREFIX = "Счёт: "
private const val INCREMENT = "Плюс один"
private const val OPEN_SETTINGS = "Настройки элемента"

internal class ItemDetailView : StrataView<ItemDetailViewState, NoEvents, ItemDetailActions>() {

    @Composable
    override fun Content(state: ItemDetailViewState, actions: ItemDetailActions) {
        Column(
            modifier = Modifier.fillMaxSize()
                .background(Color.White)
                .padding(all = SCREEN_PADDING.dp),
        ) {
            BasicText(text = TITLE + state.id)
            BasicText(text = COUNT_PREFIX + state.count)
            BasicText(text = INCREMENT, modifier = Modifier.clickable { actions.increment() })
            BasicText(text = OPEN_SETTINGS, modifier = Modifier.clickable { actions.openSettings() })
        }
    }
}
```

Создать `КОД/detail/viewmodel/ItemDetailViewModel.kt`:
```kotlin
package io.github.nakulov.strata.sample.list.detail.detail.viewmodel

import io.github.nakulov.strata.core.accept
import io.github.nakulov.strata.sample.list.detail.detail.feature.detail.ItemDetailFeature
import io.github.nakulov.strata.sample.list.detail.detail.feature.detail.model.ItemDetailAction
import io.github.nakulov.strata.sample.list.detail.detail.router.ItemDetailRouter
import io.github.nakulov.strata.sample.list.detail.detail.view.ItemDetailActions
import io.github.nakulov.strata.sample.list.detail.detail.view.model.ItemDetailViewState
import io.github.nakulov.strata.screen.news.NoEvents
import io.github.nakulov.strata.screen.viewmodel.StrataViewModel
import io.github.nakulov.strata.screen.viewmodel.viewStateOf
import kotlinx.coroutines.flow.StateFlow

internal class ItemDetailViewModel(
    private val feature: ItemDetailFeature,
) : StrataViewModel<ItemDetailViewState, NoEvents, ItemDetailActions, ItemDetailRouter>(
    features = listOf(feature),
    eventClass = NoEvents::class,
),
    ItemDetailActions {

    override val viewState: StateFlow<ItemDetailViewState> = viewStateOf(feature) { state ->
        ItemDetailViewState(id = state.id, count = state.count)
    }

    override val actions: ItemDetailActions
        get() = this

    override fun increment() {
        feature.accept(ItemDetailAction.Increment)
    }

    override fun openSettings() {
        feature.accept(ItemDetailAction.OpenSettings)
    }
}
```

Создать `КОД/detail/ItemDetailScreen.kt`:
```kotlin
package io.github.nakulov.strata.sample.list.detail.detail

import io.github.nakulov.strata.navigation.holder.Navigator
import io.github.nakulov.strata.sample.list.detail.detail.feature.detail.ItemDetailFeature
import io.github.nakulov.strata.sample.list.detail.detail.router.ItemDetailRoute
import io.github.nakulov.strata.sample.list.detail.detail.router.ItemDetailRouter
import io.github.nakulov.strata.sample.list.detail.detail.view.ItemDetailActions
import io.github.nakulov.strata.sample.list.detail.detail.view.ItemDetailView
import io.github.nakulov.strata.sample.list.detail.detail.view.model.ItemDetailViewState
import io.github.nakulov.strata.sample.list.detail.detail.viewmodel.ItemDetailViewModel
import io.github.nakulov.strata.screen.host.StrataScreen
import io.github.nakulov.strata.screen.log.StrataScreenLogger
import io.github.nakulov.strata.screen.news.NoEvents
import io.github.nakulov.strata.screen.view.StrataView

internal class ItemDetailScreen(
    private val route: ItemDetailRoute,
) : StrataScreen<ItemDetailViewState, NoEvents, ItemDetailActions, ItemDetailRouter, ItemDetailViewModel>(
    viewModelClass = ItemDetailViewModel::class,
) {

    override val view: StrataView<ItemDetailViewState, NoEvents, ItemDetailActions> = ItemDetailView()

    override fun createViewModel(): ItemDetailViewModel {
        return ItemDetailViewModel(ItemDetailFeature(route.id))
    }

    override fun createRouter(navigator: Navigator, logger: StrataScreenLogger): ItemDetailRouter {
        return ItemDetailRouter(navigator, logger)
    }
}
```

Заменить в `КОД/ListDetailScreens.kt`:
```kotlin
        screen<ItemDetailRoute>(presentation = DetailPanePresentation) { route -> ItemDetail(route.id) },
```
на:
```kotlin
        screen<ItemDetailRoute>(presentation = DetailPanePresentation) { route ->
            val detailScreen = remember { ItemDetailScreen(route) }
            detailScreen.Content()
        },
```

Заменить в `КОД/ListDetailScreens.kt`:
```kotlin
import io.github.nakulov.strata.sample.list.detail.detail.ItemDetail
```
на:
```kotlin
import io.github.nakulov.strata.sample.list.detail.detail.ItemDetailScreen
```

Удалить `КОД/detail/ItemDetail.kt`
- [ ] 3. Запустить `./gradlew :sample:list-detail:desktopTest --tests '*ListDetailScreensSpec*'` — `BUILD SUCCESSFUL`
- [ ] 4. Запустить `./gradlew :sample:list-detail:check` — `BUILD SUCCESSFUL`
- [ ] 5. Коммит: «Элемент списка работает на StrataScreen»

### Приёмка
- [ ] Запустить `./gradlew :sample:list-detail:check` — `BUILD SUCCESSFUL`
- [ ] Запустить `! grep -rq "LocalNavigator" sample/list-detail/src/commonMain/kotlin/io/github/nakulov/strata/sample/list/detail/detail` — код выхода 0
- [ ] Что даёт этот PR — проверено: счёт сохраняет `ItemDetailSaver`
- [ ] Крайние случаи обработаны: повторный тап и убийство процесса счёт не сбрасывают

## PR 7: список работает на `StrataScreen`
**Объём:** `list/` — экран, фильтр в `Saver`, подсветка из дерева; ≈ 20 файлов; `EmptyItem` — перенос без правок, не считается

### Задача 12: фича, `Saver` и Router списка
- Создать: `КОД/list/feature/list/` — фича, Actor, Reducer, действие, состояние, сохранение
- Создать: `КОД/list/router/ItemListNavigation.kt`, `ItemListRouter.kt` — открытие элемента и фильтра, приём результата
- Создать: `КОД/list/view/ItemListActions.kt` — действия экрана
- Создать: спеки фичи, `Saver` и Router

- [ ] 1. Тест: фильтр в состоянии, переходы — News, чужой результат — в лог

Создать `ТЕСТ/list/feature/list/ItemListFeatureSpecData.kt`:
```kotlin
package io.github.nakulov.strata.sample.list.detail.list.feature.list

import io.github.nakulov.strata.sample.list.detail.api.model.ItemFilter
import io.github.nakulov.strata.sample.list.detail.list.feature.list.model.ItemListState

const val LIST_TITLE = "Первый список"
const val THIRD_ITEM = 3
const val FOURTH_ITEM = 4
const val FIFTH_ITEM = 5

internal fun makeNewList(): ItemListState {
    return makeList(ItemFilter.All)
}

internal fun makeEvenList(): ItemListState {
    return makeList(ItemFilter.Even)
}

private fun makeList(filter: ItemFilter): ItemListState {
    return ItemListState(
        title = LIST_TITLE,
        items = listOf(
            1,
            2,
            THIRD_ITEM,
            FOURTH_ITEM,
            FIFTH_ITEM,
        ),
        filter = filter,
    )
}
```

Создать `ТЕСТ/list/feature/list/ItemListFeatureSpec.kt`:
```kotlin
package io.github.nakulov.strata.sample.list.detail.list.feature.list

import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.strata.core.accept
import io.github.nakulov.strata.core.test.test
import io.github.nakulov.strata.sample.list.detail.api.model.ItemFilter
import io.github.nakulov.strata.sample.list.detail.list.feature.list.model.ItemListAction
import io.github.nakulov.strata.sample.list.detail.list.router.ItemListNavigation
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
class ItemListFeatureSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    val newsConsumer = mockk<(List<ItemListNavigation>) -> Unit> {
        justRun { this@mockk(any()) }
    }
    val feature = ItemListFeature(title = LIST_TITLE)

    given(name = "применён фильтр") {
        `when` {
            runTest {
                feature.test(this) { news ->
                    accept(ItemListAction.ApplyFilter(filter = ItemFilter.Even))
                    advanceUntilIdle()
                    newsConsumer(news)
                }
            }
            then {
                verifySequence { newsConsumer(emptyList()) }
                feature.state
                    .value shouldBe makeEvenList()
            }
        }
    }

    given(name = "открыт элемент, затем фильтр") {
        `when` {
            runTest {
                feature.test(this) { news ->
                    accept(ItemListAction.OpenItem(id = 2))
                    accept(ItemListAction.OpenFilter)
                    advanceUntilIdle()
                    newsConsumer(news)
                }
            }
            then {
                verifySequence {
                    newsConsumer(listOf(ItemListNavigation.OpenItem(id = 2), ItemListNavigation.OpenFilter))
                }
                feature.state
                    .value shouldBe makeNewList()
            }
        }
    }
})
```

Создать `ТЕСТ/list/feature/list/saving/ItemListSaverSpec.kt`:
```kotlin
package io.github.nakulov.strata.sample.list.detail.list.feature.list.saving

import io.github.nakulov.kotestkit.TestOptions
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.strata.sample.list.detail.api.model.ItemFilter
import io.github.nakulov.strata.sample.list.detail.list.feature.list.makeEvenList
import io.github.nakulov.strata.sample.list.detail.list.feature.list.makeNewList
import io.kotest.core.spec.style.BehaviorSpec

class ItemListSaverSpec : BehaviorSpec({
    val saver = ItemListSaver()

    shouldReturnTest(
        expected = ItemListSaved(filter = ItemFilter.Even),
        options = TestOptions(name = "save отдаёт только фильтр"),
    ) {
        saver.save(makeEvenList())
    }

    shouldReturnTest(
        expected = makeEvenList(),
        options = TestOptions(name = "restore берёт фильтр, остальное — начальное"),
    ) {
        saver.restore(initial = makeNewList(), saved = ItemListSaved(filter = ItemFilter.Even))
    }
})
```

Создать `ТЕСТ/list/router/ItemListRouterSpec.kt`:
```kotlin
package io.github.nakulov.strata.sample.list.detail.list.router

import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.strata.navigation.NavigationResult
import io.github.nakulov.strata.navigation.command.IfExists
import io.github.nakulov.strata.navigation.command.NavigationCommand
import io.github.nakulov.strata.navigation.test.RecordingNavigator
import io.github.nakulov.strata.sample.list.detail.api.model.FilterResult
import io.github.nakulov.strata.sample.list.detail.api.model.ItemFilter
import io.github.nakulov.strata.sample.list.detail.detail.router.ItemDetailRoute
import io.github.nakulov.strata.sample.list.detail.filter.router.ItemFilterRoute
import io.github.nakulov.strata.sample.list.detail.list.view.ItemListActions
import io.github.nakulov.strata.screen.log.StrataScreenLogger
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.kotest.matchers.shouldBe
import io.mockk.confirmVerified
import io.mockk.mockk
import io.mockk.verifySequence

class ItemListRouterSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    val logger = mockk<StrataScreenLogger>(relaxUnitFun = true)
    val actions = mockk<ItemListActions>(relaxUnitFun = true)
    val navigator = RecordingNavigator()
    val router = ItemListRouter(navigator, logger)

    given(name = "открыт элемент") {
        `when` {
            router.onNavigation(ItemListNavigation.OpenItem(id = 2))
            then {
                navigator.commands shouldBe listOf(
                    NavigationCommand.OnSelf(
                        command = NavigationCommand.Push(
                            route = ItemDetailRoute(id = 2),
                            ifExists = IfExists.PopTo,
                        ),
                    ),
                )
            }
        }
    }

    given(name = "открыт фильтр") {
        `when` {
            router.onNavigation(ItemListNavigation.OpenFilter)
            then {
                navigator.commands shouldBe listOf(
                    NavigationCommand.OnTop(push = NavigationCommand.Push(route = ItemFilterRoute)),
                )
            }
        }
    }

    given(name = "фильтр выбран") {
        `when` {
            router.onResult(FilterResult(filter = ItemFilter.Even), actions)
            then {
                verifySequence { actions.applyFilter(ItemFilter.Even) }
                confirmVerified(logger)
            }
        }
    }

    // Текст предупреждения — поведение базового Router, его проверяет спека strata-screen.
    given(name = "результат чужого экрана") {
        `when` {
            router.onResult(mockk<NavigationResult>(), actions)
            then {
                verifySequence { logger.warn(any()) }
                confirmVerified(actions)
            }
        }
    }
})
```
- [ ] 2. Минимальный код: фича, `Saver`, Router

Создать `КОД/list/feature/list/model/ItemListAction.kt`:
```kotlin
package io.github.nakulov.strata.sample.list.detail.list.feature.list.model

import io.github.nakulov.strata.core.action.Action
import io.github.nakulov.strata.core.action.Wish
import io.github.nakulov.strata.sample.list.detail.api.model.ItemFilter

internal sealed interface ItemListAction : Action {

    data class OpenItem(
        val id: Int,
    ) : ItemListAction,
        Wish

    data object OpenFilter : ItemListAction, Wish

    data class ApplyFilter(
        val filter: ItemFilter,
    ) : ItemListAction,
        Wish
}
```

Создать `КОД/list/feature/list/model/ItemListState.kt`:
```kotlin
package io.github.nakulov.strata.sample.list.detail.list.feature.list.model

import io.github.nakulov.strata.sample.list.detail.api.model.ItemFilter

// Открытого элемента в состоянии нет: им владеет дерево навигации.
internal data class ItemListState(
    val title: String,
    val items: List<Int>,
    val filter: ItemFilter,
)
```

Создать `КОД/list/feature/list/saving/ItemListSaved.kt`:
```kotlin
package io.github.nakulov.strata.sample.list.detail.list.feature.list.saving

import io.github.nakulov.strata.sample.list.detail.api.model.ItemFilter
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class ItemListSaved(
    @SerialName("filter")
    val filter: ItemFilter,
)
```

Создать `КОД/list/feature/list/saving/ItemListSaver.kt`:
```kotlin
package io.github.nakulov.strata.sample.list.detail.list.feature.list.saving

import io.github.nakulov.strata.core.saving.Saver
import io.github.nakulov.strata.sample.list.detail.list.feature.list.model.ItemListState
import kotlinx.serialization.serializer

// Результат фильтра приходит один раз: без сохранения убийство процесса его бы потеряло.
internal class ItemListSaver : Saver<ItemListState, ItemListSaved>(serializer<ItemListSaved>()) {

    override fun save(state: ItemListState): ItemListSaved {
        return ItemListSaved(filter = state.filter)
    }

    override fun restore(initial: ItemListState, saved: ItemListSaved): ItemListState {
        return initial.copy(filter = saved.filter)
    }
}
```

Создать `КОД/list/feature/list/ItemListActor.kt`:
```kotlin
package io.github.nakulov.strata.sample.list.detail.list.feature.list

import io.github.nakulov.strata.core.actor.Actor
import io.github.nakulov.strata.core.actor.PassThroughHandler
import io.github.nakulov.strata.sample.list.detail.list.feature.list.model.ItemListAction
import io.github.nakulov.strata.sample.list.detail.list.feature.list.model.ItemListState

// Пример без загрузки: Effect — само действие.
internal class ItemListActor : Actor<ItemListAction, ItemListState, ItemListAction>() {

    init {
        handle<ItemListAction.OpenItem>(PassThroughHandler())
        handle<ItemListAction.OpenFilter>(PassThroughHandler())
        handle<ItemListAction.ApplyFilter>(PassThroughHandler())
    }
}
```

Создать `КОД/list/feature/list/ItemListReducer.kt`:
```kotlin
package io.github.nakulov.strata.sample.list.detail.list.feature.list

import io.github.nakulov.strata.core.Reducer
import io.github.nakulov.strata.sample.list.detail.list.feature.list.model.ItemListAction
import io.github.nakulov.strata.sample.list.detail.list.feature.list.model.ItemListState

internal object ItemListReducer : Reducer<ItemListState, ItemListAction> {

    override fun reduce(state: ItemListState, effect: ItemListAction): ItemListState {
        return when (effect) {
            is ItemListAction.ApplyFilter -> state.copy(filter = effect.filter)
            is ItemListAction.OpenItem -> state
            is ItemListAction.OpenFilter -> state
        }
    }
}
```

Создать `КОД/list/feature/list/ItemListFeature.kt`:
```kotlin
package io.github.nakulov.strata.sample.list.detail.list.feature.list

import io.github.nakulov.strata.core.Feature
import io.github.nakulov.strata.core.processor.Reaction
import io.github.nakulov.strata.sample.list.detail.api.model.ItemFilter
import io.github.nakulov.strata.sample.list.detail.list.feature.list.model.ItemListAction
import io.github.nakulov.strata.sample.list.detail.list.feature.list.model.ItemListState
import io.github.nakulov.strata.sample.list.detail.list.feature.list.saving.ItemListSaver
import io.github.nakulov.strata.sample.list.detail.list.router.ItemListNavigation

private const val ITEM_COUNT = 5

// Фича списка: выбранный фильтр сохраняется, переходы — News в Router. Фильтр меняет только надпись: элементы пример
// не отбирает.
internal class ItemListFeature(
    title: String,
) : Feature<ItemListAction, ItemListState, ItemListAction, ItemListNavigation>(
    initialState = ItemListState(
        title = title,
        items = List(ITEM_COUNT) { index -> index + 1 },
        filter = ItemFilter.All,
    ),
    actor = ItemListActor(),
    reducer = ItemListReducer,
    postProcessor = { _, effect ->
        when (effect) {
            is ItemListAction.OpenItem -> listOf(Reaction.Out(news = ItemListNavigation.OpenItem(id = effect.id)))
            is ItemListAction.OpenFilter -> listOf(Reaction.Out(news = ItemListNavigation.OpenFilter))
            is ItemListAction.ApplyFilter -> emptyList()
        }
    },
    saver = ItemListSaver(),
)
```

Создать `КОД/list/router/ItemListNavigation.kt`:
```kotlin
package io.github.nakulov.strata.sample.list.detail.list.router

import io.github.nakulov.strata.screen.news.NavigationNews

internal sealed interface ItemListNavigation : NavigationNews {

    data class OpenItem(
        val id: Int,
    ) : ItemListNavigation

    data object OpenFilter : ItemListNavigation
}
```

Создать `КОД/list/router/ItemListRouter.kt`:
```kotlin
package io.github.nakulov.strata.sample.list.detail.list.router

import io.github.nakulov.strata.navigation.NavigationResult
import io.github.nakulov.strata.navigation.command.IfExists
import io.github.nakulov.strata.navigation.command.NavigationCommand
import io.github.nakulov.strata.navigation.holder.Navigator
import io.github.nakulov.strata.sample.list.detail.api.model.FilterResult
import io.github.nakulov.strata.sample.list.detail.detail.router.ItemDetailRoute
import io.github.nakulov.strata.sample.list.detail.filter.router.ItemFilterRoute
import io.github.nakulov.strata.sample.list.detail.list.view.ItemListActions
import io.github.nakulov.strata.screen.log.StrataScreenLogger
import io.github.nakulov.strata.screen.news.Router

// Список меняет элемент через OnSelf, а фильтр открывает через OnTop: над списком на вершине стека открыт элемент, и
// он должен остаться. PopTo — тап по открытому элементу оставляет его как есть.
internal class ItemListRouter(
    private val navigator: Navigator,
    logger: StrataScreenLogger,
) : Router<ItemListNavigation, ItemListActions>(
    navigationClass = ItemListNavigation::class,
    logger = logger,
) {

    override fun onNavigation(news: ItemListNavigation) {
        when (news) {
            is ItemListNavigation.OpenItem -> openItem(news.id)
            is ItemListNavigation.OpenFilter -> openFilter()
        }
    }

    override fun onResult(result: NavigationResult, actions: ItemListActions) {
        when (result) {
            is FilterResult -> actions.applyFilter(result.filter)
            else -> super.onResult(result, actions)
        }
    }

    private fun openItem(id: Int) {
        val push = NavigationCommand.Push(route = ItemDetailRoute(id = id), ifExists = IfExists.PopTo)
        navigator.execute(NavigationCommand.OnSelf(command = push))
    }

    private fun openFilter() {
        navigator.execute(NavigationCommand.OnTop(push = NavigationCommand.Push(route = ItemFilterRoute)))
    }
}
```

Создать `КОД/list/view/ItemListActions.kt`:
```kotlin
package io.github.nakulov.strata.sample.list.detail.list.view

import io.github.nakulov.strata.sample.list.detail.api.model.ItemFilter
import io.github.nakulov.strata.screen.view.ViewActions

// Действия списка: View открывает элемент и фильтр, Router передаёт в них выбранный фильтр.
internal interface ItemListActions : ViewActions {

    fun openItem(id: Int)

    fun openFilter()

    fun applyFilter(filter: ItemFilter)
}
```
- [ ] 3. Запустить `./gradlew :sample:list-detail:desktopTest --tests '*ItemList*'` — `BUILD SUCCESSFUL`
- [ ] 4. Запустить `./gradlew :sample:list-detail:check` — `BUILD SUCCESSFUL`
- [ ] 5. Коммит: «Фича, Saver и Router списка»

### Задача 13: экран списка
- Создать: `КОД/list/ItemListScreen.kt` — сборка экрана
- Создать: `КОД/list/view/ItemListView.kt`, `view/model/ItemListViewState.kt` — отрисовка, номер открытого элемента из дерева
- Создать: `КОД/list/view/ItemRows.kt` — строки элементов, о навигации не знает
- Создать: `КОД/list/view/EmptyItem.kt` — перенос из `detail/`
- Создать: `КОД/list/viewmodel/ItemListViewModel.kt` — действия View в фичу
- Изменить: `КОД/ListDetailScreens.kt` — регистрация
- Удалить: `КОД/list/ItemList.kt`, `КОД/detail/EmptyItem.kt`

- [ ] 1. Тест: не применим новый — экран проверяют все сценарии `ListDetailScreensSpec`: подсветка, «назад», фильтр, убийство процесса
- [ ] 2. Минимальный код: экран и регистрация

Создать `КОД/list/view/model/ItemListViewState.kt`:
```kotlin
package io.github.nakulov.strata.sample.list.detail.list.view.model

import io.github.nakulov.strata.sample.list.detail.api.model.ItemFilter
import io.github.nakulov.strata.screen.view.ViewState

internal data class ItemListViewState(
    val title: String,
    val items: List<Int>,
    val filter: ItemFilter,
) : ViewState
```

Создать `КОД/list/view/ItemRows.kt`:
```kotlin
package io.github.nakulov.strata.sample.list.detail.list.view

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private const val ITEM_PADDING = 16
private const val ITEM_TITLE = "Открыть элемент "
private val SELECTED_COLOR = Color.LightGray

@Composable
internal fun ItemRows(
    items: List<Int>,
    openItemId: Int?,
    itemConsumer: (Int) -> Unit,
) {
    Column {
        items.forEach { id ->
            val isOpen = id == openItemId
            BasicText(
                text = ITEM_TITLE + id,
                modifier = Modifier.fillMaxWidth()
                    .background(if (isOpen) SELECTED_COLOR else Color.White)
                    .selectable(selected = isOpen, onClick = { itemConsumer(id) })
                    .padding(all = ITEM_PADDING.dp),
            )
        }
    }
}
```

Создать `КОД/list/view/EmptyItem.kt`:
```kotlin
package io.github.nakulov.strata.sample.list.detail.list.view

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

Создать `КОД/list/view/ItemListView.kt`:
```kotlin
package io.github.nakulov.strata.sample.list.detail.list.view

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
import io.github.nakulov.strata.navigation.host.LocalRoutesAbove
import io.github.nakulov.strata.sample.list.detail.detail.router.ItemDetailRoute
import io.github.nakulov.strata.sample.list.detail.filter.view.getFilterTitle
import io.github.nakulov.strata.sample.list.detail.list.view.model.ItemListViewState
import io.github.nakulov.strata.screen.news.NoEvents
import io.github.nakulov.strata.screen.view.StrataView

private const val ITEM_PADDING = 16
private const val FILTER_PREFIX = "Фильтр: "
private const val OPEN_FILTER = "Выбрать фильтр"

// Подсветка — из дерева: верна после «назад» и когда над элементом открыты настройки.
internal class ItemListView : StrataView<ItemListViewState, NoEvents, ItemListActions>() {

    @Composable
    override fun Content(state: ItemListViewState, actions: ItemListActions) {
        val openItem = LocalRoutesAbove.current
            .filterIsInstance<ItemDetailRoute>()
            .firstOrNull()
        Column(
            modifier = Modifier.fillMaxSize()
                .background(Color.White),
        ) {
            BasicText(text = state.title, modifier = Modifier.padding(all = ITEM_PADDING.dp))
            BasicText(
                text = FILTER_PREFIX + getFilterTitle(state.filter),
                modifier = Modifier.padding(all = ITEM_PADDING.dp),
            )
            BasicText(
                text = OPEN_FILTER,
                modifier = Modifier.clickable { actions.openFilter() }
                    .padding(all = ITEM_PADDING.dp),
            )
            ItemRows(
                items = state.items,
                openItemId = openItem?.id,
                itemConsumer = { id -> actions.openItem(id) },
            )
        }
    }
}
```

Создать `КОД/list/viewmodel/ItemListViewModel.kt`:
```kotlin
package io.github.nakulov.strata.sample.list.detail.list.viewmodel

import io.github.nakulov.strata.core.accept
import io.github.nakulov.strata.sample.list.detail.api.model.ItemFilter
import io.github.nakulov.strata.sample.list.detail.list.feature.list.ItemListFeature
import io.github.nakulov.strata.sample.list.detail.list.feature.list.model.ItemListAction
import io.github.nakulov.strata.sample.list.detail.list.router.ItemListRouter
import io.github.nakulov.strata.sample.list.detail.list.view.ItemListActions
import io.github.nakulov.strata.sample.list.detail.list.view.model.ItemListViewState
import io.github.nakulov.strata.screen.news.NoEvents
import io.github.nakulov.strata.screen.viewmodel.StrataViewModel
import io.github.nakulov.strata.screen.viewmodel.viewStateOf
import kotlinx.coroutines.flow.StateFlow

internal class ItemListViewModel(
    private val feature: ItemListFeature,
) : StrataViewModel<ItemListViewState, NoEvents, ItemListActions, ItemListRouter>(
    features = listOf(feature),
    eventClass = NoEvents::class,
),
    ItemListActions {

    override val viewState: StateFlow<ItemListViewState> = viewStateOf(feature) { state ->
        ItemListViewState(
            title = state.title,
            items = state.items,
            filter = state.filter,
        )
    }

    override val actions: ItemListActions
        get() = this

    override fun openItem(id: Int) {
        feature.accept(ItemListAction.OpenItem(id = id))
    }

    override fun openFilter() {
        feature.accept(ItemListAction.OpenFilter)
    }

    override fun applyFilter(filter: ItemFilter) {
        feature.accept(ItemListAction.ApplyFilter(filter = filter))
    }
}
```

Создать `КОД/list/ItemListScreen.kt`:
```kotlin
package io.github.nakulov.strata.sample.list.detail.list

import io.github.nakulov.strata.navigation.holder.Navigator
import io.github.nakulov.strata.sample.list.detail.list.feature.list.ItemListFeature
import io.github.nakulov.strata.sample.list.detail.list.router.ItemListRoute
import io.github.nakulov.strata.sample.list.detail.list.router.ItemListRouter
import io.github.nakulov.strata.sample.list.detail.list.view.ItemListActions
import io.github.nakulov.strata.sample.list.detail.list.view.ItemListView
import io.github.nakulov.strata.sample.list.detail.list.view.model.ItemListViewState
import io.github.nakulov.strata.sample.list.detail.list.viewmodel.ItemListViewModel
import io.github.nakulov.strata.screen.host.StrataScreen
import io.github.nakulov.strata.screen.log.StrataScreenLogger
import io.github.nakulov.strata.screen.news.NoEvents
import io.github.nakulov.strata.screen.view.StrataView

internal class ItemListScreen(
    private val route: ItemListRoute,
) : StrataScreen<ItemListViewState, NoEvents, ItemListActions, ItemListRouter, ItemListViewModel>(
    viewModelClass = ItemListViewModel::class,
) {

    override val view: StrataView<ItemListViewState, NoEvents, ItemListActions> = ItemListView()

    override fun createViewModel(): ItemListViewModel {
        return ItemListViewModel(ItemListFeature(route.title))
    }

    override fun createRouter(navigator: Navigator, logger: StrataScreenLogger): ItemListRouter {
        return ItemListRouter(navigator, logger)
    }
}
```

Заменить в `КОД/ListDetailScreens.kt`:
```kotlin
            ItemList(route.title)
```
на:
```kotlin
            val listScreen = remember { ItemListScreen(route) }
            listScreen.Content()
```

Заменить в `КОД/ListDetailScreens.kt`:
```kotlin
import io.github.nakulov.strata.sample.list.detail.detail.EmptyItem
import io.github.nakulov.strata.sample.list.detail.detail.ItemDetailScreen
```
на:
```kotlin
import io.github.nakulov.strata.sample.list.detail.detail.ItemDetailScreen
```

Заменить в `КОД/ListDetailScreens.kt`:
```kotlin
import io.github.nakulov.strata.sample.list.detail.list.ItemList
import io.github.nakulov.strata.sample.list.detail.list.router.ItemListRoute
```
на:
```kotlin
import io.github.nakulov.strata.sample.list.detail.list.ItemListScreen
import io.github.nakulov.strata.sample.list.detail.list.router.ItemListRoute
import io.github.nakulov.strata.sample.list.detail.list.view.EmptyItem
```

Удалить `КОД/list/ItemList.kt`

Удалить `КОД/detail/EmptyItem.kt`
- [ ] 3. Запустить `./gradlew :sample:list-detail:desktopTest --tests '*ListDetailScreensSpec*'` — `BUILD SUCCESSFUL`
- [ ] 4. Запустить `./gradlew :sample:list-detail:check` — `BUILD SUCCESSFUL`
- [ ] 5. Коммит: «Список работает на StrataScreen»

### Приёмка
- [ ] Запустить `./gradlew :sample:list-detail:check` — `BUILD SUCCESSFUL`
- [ ] Запустить `! grep -rqE "LocalNavigator|LocalResultReceiver" sample/list-detail/src/commonMain/kotlin/io/github/nakulov/strata/sample/list/detail/list` — код выхода 0
- [ ] Что даёт этот PR — проверено: результат фильтра принимает `ItemListRouter`
- [ ] Крайние случаи обработаны: чужой результат — предупреждение в лог; фильтр переживает убийство процесса

## PR 8: оболочка работает на `StrataContainerScreen`
**Объём:** `shell/` — экран-контейнер; ≈ 19 файлов

### Задача 14: фича и Router оболочки
- Создать: `КОД/shell/feature/shell/` — фича, Actor, действие, состояние, `TabItem`
- Создать: `КОД/shell/router/ListDetailShellNavigation.kt`, `ListDetailShellRouter.kt` — выбор вкладки
- Создать: `КОД/shell/view/ListDetailShellActions.kt` — действия экрана
- Создать: спеки фичи и Router

- [ ] 1. Тест: выбор вкладки — News, Router отправляет `SelectTab`

Создать `ТЕСТ/shell/feature/shell/ListDetailShellFeatureSpec.kt`:
```kotlin
package io.github.nakulov.strata.sample.list.detail.shell.feature.shell

import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.strata.core.accept
import io.github.nakulov.strata.core.test.test
import io.github.nakulov.strata.sample.list.detail.shell.feature.shell.model.ListDetailShellAction
import io.github.nakulov.strata.sample.list.detail.shell.feature.shell.model.ListDetailShellState
import io.github.nakulov.strata.sample.list.detail.shell.feature.shell.model.TabItem
import io.github.nakulov.strata.sample.list.detail.shell.router.ListDetailRoute
import io.github.nakulov.strata.sample.list.detail.shell.router.ListDetailShellNavigation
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
class ListDetailShellFeatureSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    val newsConsumer = mockk<(List<ListDetailShellNavigation>) -> Unit> {
        justRun { this@mockk(any()) }
    }
    val tabs = listOf(TabItem(title = "Вкладка", route = ListDetailRoute))
    val feature = ListDetailShellFeature(tabs)

    given(name = "выбрана вкладка") {
        `when` {
            runTest {
                feature.test(this) { news ->
                    accept(ListDetailShellAction.Select(tab = ListDetailRoute))
                    advanceUntilIdle()
                    newsConsumer(news)
                }
            }
            then {
                verifySequence { newsConsumer(listOf(ListDetailShellNavigation.SelectTab(tab = ListDetailRoute))) }
                feature.state
                    .value shouldBe ListDetailShellState(tabs = tabs)
            }
        }
    }
})
```

Создать `ТЕСТ/shell/router/ListDetailShellRouterSpec.kt`:
```kotlin
package io.github.nakulov.strata.sample.list.detail.shell.router

import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.strata.navigation.command.NavigationCommand
import io.github.nakulov.strata.navigation.test.RecordingNavigator
import io.github.nakulov.strata.screen.log.StrataScreenLogger
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.kotest.matchers.shouldBe
import io.mockk.mockk

class ListDetailShellRouterSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    // Мок без заглушек: предупреждение экрана роняет тест.
    val logger = mockk<StrataScreenLogger>()
    val navigator = RecordingNavigator()
    val router = ListDetailShellRouter(navigator, logger)

    given(name = "выбрана вкладка") {
        `when` {
            router.onNavigation(ListDetailShellNavigation.SelectTab(tab = ListDetailRoute))
            then {
                navigator.commands shouldBe listOf(NavigationCommand.SelectTab(tab = ListDetailRoute))
            }
        }
    }
})
```
- [ ] 2. Минимальный код: фича и Router

Создать `КОД/shell/feature/shell/model/TabItem.kt`:
```kotlin
package io.github.nakulov.strata.sample.list.detail.shell.feature.shell.model

import io.github.nakulov.strata.navigation.Route

// Route, а не маршрут списка: оболочка не зависит от экранов, которые стоят внутри неё.
internal data class TabItem(
    val title: String,
    val route: Route,
)
```

Создать `КОД/shell/feature/shell/model/ListDetailShellAction.kt`:
```kotlin
package io.github.nakulov.strata.sample.list.detail.shell.feature.shell.model

import io.github.nakulov.strata.core.action.Action
import io.github.nakulov.strata.core.action.Wish
import io.github.nakulov.strata.navigation.Route

internal sealed interface ListDetailShellAction : Action {

    data class Select(
        val tab: Route,
    ) : ListDetailShellAction,
        Wish
}
```

Создать `КОД/shell/feature/shell/model/ListDetailShellState.kt`:
```kotlin
package io.github.nakulov.strata.sample.list.detail.shell.feature.shell.model

// Не сохраняется: вкладки с надписями заданы при регистрации и не меняются.
internal data class ListDetailShellState(
    val tabs: List<TabItem>,
)
```

Создать `КОД/shell/feature/shell/ListDetailShellActor.kt`:
```kotlin
package io.github.nakulov.strata.sample.list.detail.shell.feature.shell

import io.github.nakulov.strata.core.actor.Actor
import io.github.nakulov.strata.core.actor.PassThroughHandler
import io.github.nakulov.strata.sample.list.detail.shell.feature.shell.model.ListDetailShellAction
import io.github.nakulov.strata.sample.list.detail.shell.feature.shell.model.ListDetailShellState

// Пример без загрузки: Effect — само действие.
internal class ListDetailShellActor : Actor<ListDetailShellAction, ListDetailShellState, ListDetailShellAction>() {

    init {
        handle<ListDetailShellAction.Select>(PassThroughHandler())
    }
}
```

Создать `КОД/shell/feature/shell/ListDetailShellFeature.kt`:
```kotlin
package io.github.nakulov.strata.sample.list.detail.shell.feature.shell

import io.github.nakulov.strata.core.Feature
import io.github.nakulov.strata.core.processor.Reaction
import io.github.nakulov.strata.sample.list.detail.shell.feature.shell.model.ListDetailShellAction
import io.github.nakulov.strata.sample.list.detail.shell.feature.shell.model.ListDetailShellState
import io.github.nakulov.strata.sample.list.detail.shell.feature.shell.model.TabItem
import io.github.nakulov.strata.sample.list.detail.shell.router.ListDetailShellNavigation

// Фича оболочки: выбор вкладки — News в Router. Активной вкладки в состоянии нет: ей владеет дерево навигации.
internal class ListDetailShellFeature(
    tabs: List<TabItem>,
) : Feature<ListDetailShellAction, ListDetailShellState, ListDetailShellAction, ListDetailShellNavigation>(
    initialState = ListDetailShellState(tabs = tabs),
    actor = ListDetailShellActor(),
    reducer = { state, _ -> state },
    postProcessor = { _, effect ->
        when (effect) {
            is ListDetailShellAction.Select -> listOf(
                Reaction.Out(news = ListDetailShellNavigation.SelectTab(tab = effect.tab)),
            )
        }
    },
)
```

Создать `КОД/shell/router/ListDetailShellNavigation.kt`:
```kotlin
package io.github.nakulov.strata.sample.list.detail.shell.router

import io.github.nakulov.strata.navigation.Route
import io.github.nakulov.strata.screen.news.NavigationNews

internal sealed interface ListDetailShellNavigation : NavigationNews {

    data class SelectTab(
        val tab: Route,
    ) : ListDetailShellNavigation
}
```

Создать `КОД/shell/router/ListDetailShellRouter.kt`:
```kotlin
package io.github.nakulov.strata.sample.list.detail.shell.router

import io.github.nakulov.strata.navigation.command.NavigationCommand
import io.github.nakulov.strata.navigation.holder.Navigator
import io.github.nakulov.strata.sample.list.detail.shell.view.ListDetailShellActions
import io.github.nakulov.strata.screen.log.StrataScreenLogger
import io.github.nakulov.strata.screen.news.Router

// Router оболочки: Navigator записи-контейнера выбирает вкладку; повторный выбор активной снимает её стек до списка.
internal class ListDetailShellRouter(
    private val navigator: Navigator,
    logger: StrataScreenLogger,
) : Router<ListDetailShellNavigation, ListDetailShellActions>(
    navigationClass = ListDetailShellNavigation::class,
    logger = logger,
) {

    override fun onNavigation(news: ListDetailShellNavigation) {
        when (news) {
            is ListDetailShellNavigation.SelectTab -> navigator.execute(NavigationCommand.SelectTab(tab = news.tab))
        }
    }
}
```

Создать `КОД/shell/view/ListDetailShellActions.kt`:
```kotlin
package io.github.nakulov.strata.sample.list.detail.shell.view

import io.github.nakulov.strata.navigation.Route
import io.github.nakulov.strata.screen.view.ViewActions

internal interface ListDetailShellActions : ViewActions {

    fun selectTab(tab: Route)
}
```
- [ ] 3. Запустить `./gradlew :sample:list-detail:desktopTest --tests '*ListDetailShell*'` — `BUILD SUCCESSFUL`
- [ ] 4. Запустить `./gradlew :sample:list-detail:check` — `BUILD SUCCESSFUL`
- [ ] 5. Коммит: «Фича и Router оболочки списка и детали»

### Задача 15: экран оболочки
- Создать: `КОД/shell/ListDetailShellScreen.kt` — сборка экрана-контейнера
- Создать: `КОД/shell/view/ListDetailShellView.kt`, `view/model/ListDetailShellViewState.kt` — место экрана и показ панели
- Создать: `КОД/shell/view/TabsPanel.kt` — панель вкладок
- Создать: `КОД/shell/viewmodel/ListDetailShellViewModel.kt` — действия View в фичу
- Создать: `ТЕСТ/shell/view/TabsPanelSpec.kt`, `TabsPanelSpecData.kt` — вкладка без надписи не показывается
- Изменить: `КОД/ListDetailScreens.kt` — один список `TabItem` на вкладки и надписи
- Изменить: `ТЕСТ/ListDetailScreensSpec.kt` — выбранная вкладка помечена
- Удалить: `КОД/shell/ListDetailShell.kt`

Поведение меняется: вкладка становится `selectable` с пометкой выбранной.

- [ ] 1. Падающий тест: после убийства процесса вторая вкладка помечена выбранной

Заменить в `ТЕСТ/ListDetailScreensSpec.kt`:
```kotlin
                runOnIdle { process.restart() }
                waitForIdle()
                then {
                    onNodeWithText(SECOND_LIST_TEXT).assertExists()
                }
```
на:
```kotlin
                runOnIdle { process.restart() }
                waitForIdle()
                then {
                    onNodeWithText(SECOND_LIST_TEXT).assertExists()
                    onNodeWithText(SECOND_TAB_TEXT).assertIsSelected()
                }
```
- [ ] 2. Запустить `./gradlew :sample:list-detail:desktopTest --tests '*ListDetailScreensSpec*'` — падает сценарий «вторая вкладка, затем процесс убит и восстановлен»: `Failed to assert the following: (Selected = 'true')`
- [ ] 3. Тест нового кода: панель не показывает вкладку без надписи (до шага 4 не компилируется — не запускать)

Создать `ТЕСТ/shell/view/TabsPanelSpecData.kt`:
```kotlin
package io.github.nakulov.strata.sample.list.detail.shell.view

import io.github.nakulov.strata.navigation.Route
import io.github.nakulov.strata.sample.list.detail.settings.router.ItemSettingsRoute
import io.github.nakulov.strata.sample.list.detail.shell.router.ListDetailRoute

const val TITLED_TAB = "Вкладка"

fun makePanelTabs(): List<Route> {
    return listOf(ListDetailRoute, ItemSettingsRoute)
}

// Надпись — только у первой вкладки.
fun makePanelTitles(): Map<Route, String> {
    return mapOf(ListDetailRoute to TITLED_TAB)
}
```

Создать `ТЕСТ/shell/view/TabsPanelSpec.kt`:
```kotlin
package io.github.nakulov.strata.sample.list.detail.shell.view

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.isSelectable
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.runComposeUiTest
import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.strata.navigation.Route
import io.github.nakulov.strata.sample.list.detail.shell.router.ListDetailRoute
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.mockk.mockk
import io.mockk.verifySequence

@OptIn(ExperimentalTestApi::class)
class TabsPanelSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    val tabConsumer = mockk<(Route) -> Unit>(relaxed = true)

    given(name = "у второй вкладки нет надписи") {
        `when` {
            runComposeUiTest {
                setContent {
                    TabsPanel(
                        tabs = makePanelTabs(),
                        activeTab = ListDetailRoute,
                        titles = makePanelTitles(),
                        tabConsumer = tabConsumer,
                    )
                }
                onNodeWithText(TITLED_TAB).performClick()
                waitForIdle()
                then {
                    onNodeWithText(TITLED_TAB).assertIsSelected()
                    onAllNodes(isSelectable()).assertCountEquals(expectedSize = 1)
                    verifySequence { tabConsumer(ListDetailRoute) }
                }
            }
        }
    }
})
```
- [ ] 4. Минимальный код: экран, панель и регистрация

Создать `КОД/shell/view/model/ListDetailShellViewState.kt`:
```kotlin
package io.github.nakulov.strata.sample.list.detail.shell.view.model

import io.github.nakulov.strata.navigation.Route
import io.github.nakulov.strata.screen.view.ViewState

// Только надписи: состав вкладок и активную View берёт из ContainerScope.
internal data class ListDetailShellViewState(
    val titles: Map<Route, String>,
) : ViewState
```

Создать `КОД/shell/view/TabsPanel.kt`:
```kotlin
package io.github.nakulov.strata.sample.list.detail.shell.view

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import io.github.nakulov.strata.navigation.Route

private const val TAB_PADDING = 16
private val PANEL_COLOR = Color.LightGray
private val ACTIVE_TAB_COLOR = Color.White

// Вкладка без надписи не показывается: она пришла из сохранённого дерева, а в примере её больше нет.
@Composable
internal fun TabsPanel(
    tabs: List<Route>,
    activeTab: Route,
    titles: Map<Route, String>,
    tabConsumer: (Route) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth()
            .background(PANEL_COLOR),
    ) {
        tabs.forEach { tab ->
            titles[tab]?.let { title ->
                TabButton(
                    title = title,
                    isActive = tab == activeTab,
                    onClickAction = { tabConsumer(tab) },
                )
            }
        }
    }
}

@Composable
private fun TabButton(
    title: String,
    isActive: Boolean,
    onClickAction: () -> Unit,
) {
    BasicText(
        text = title,
        modifier = Modifier.background(if (isActive) ACTIVE_TAB_COLOR else PANEL_COLOR)
            .selectable(
                selected = isActive,
                role = Role.Tab,
                onClick = onClickAction,
            )
            .padding(all = TAB_PADDING.dp),
    )
}
```

Создать `КОД/shell/view/ListDetailShellView.kt`:
```kotlin
package io.github.nakulov.strata.sample.list.detail.shell.view

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import io.github.nakulov.strata.navigation.host.containerPanel
import io.github.nakulov.strata.navigation.screen.ContainerScope
import io.github.nakulov.strata.sample.list.detail.shell.view.model.ListDetailShellViewState
import io.github.nakulov.strata.screen.news.NoEvents
import io.github.nakulov.strata.screen.view.StrataContainerView

// Панель вкладок видна, пока виден список: на узком окне открытый элемент занимает всё окно, и панель уезжает с ним.
internal class ListDetailShellView :
    StrataContainerView<ListDetailShellViewState, NoEvents, ListDetailShellActions>() {

    @Composable
    override fun Content(
        scope: ContainerScope,
        state: ListDetailShellViewState,
        actions: ListDetailShellActions,
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Box(modifier = Modifier.weight(weight = 1f)) {
                scope.Content()
            }
            if (scope.activeTab in scope.shownRoutes) {
                TabsPanel(
                    tabs = scope.tabs,
                    activeTab = scope.activeTab,
                    titles = state.titles,
                    tabConsumer = { tab -> actions.selectTab(tab) },
                    modifier = Modifier.containerPanel(scope),
                )
            }
        }
    }
}
```

Создать `КОД/shell/viewmodel/ListDetailShellViewModel.kt`:
```kotlin
package io.github.nakulov.strata.sample.list.detail.shell.viewmodel

import io.github.nakulov.strata.core.accept
import io.github.nakulov.strata.navigation.Route
import io.github.nakulov.strata.sample.list.detail.shell.feature.shell.ListDetailShellFeature
import io.github.nakulov.strata.sample.list.detail.shell.feature.shell.model.ListDetailShellAction
import io.github.nakulov.strata.sample.list.detail.shell.router.ListDetailShellRouter
import io.github.nakulov.strata.sample.list.detail.shell.view.ListDetailShellActions
import io.github.nakulov.strata.sample.list.detail.shell.view.model.ListDetailShellViewState
import io.github.nakulov.strata.screen.news.NoEvents
import io.github.nakulov.strata.screen.viewmodel.StrataViewModel
import io.github.nakulov.strata.screen.viewmodel.viewStateOf
import kotlinx.coroutines.flow.StateFlow

internal class ListDetailShellViewModel(
    private val feature: ListDetailShellFeature,
) : StrataViewModel<ListDetailShellViewState, NoEvents, ListDetailShellActions, ListDetailShellRouter>(
    features = listOf(feature),
    eventClass = NoEvents::class,
),
    ListDetailShellActions {

    override val viewState: StateFlow<ListDetailShellViewState> = viewStateOf(feature) { state ->
        ListDetailShellViewState(
            titles = state.tabs
                .associate { item -> item.route to item.title },
        )
    }

    override val actions: ListDetailShellActions
        get() = this

    override fun selectTab(tab: Route) {
        feature.accept(ListDetailShellAction.Select(tab = tab))
    }
}
```

Создать `КОД/shell/ListDetailShellScreen.kt`:
```kotlin
package io.github.nakulov.strata.sample.list.detail.shell

import io.github.nakulov.strata.navigation.holder.Navigator
import io.github.nakulov.strata.sample.list.detail.shell.feature.shell.ListDetailShellFeature
import io.github.nakulov.strata.sample.list.detail.shell.feature.shell.model.TabItem
import io.github.nakulov.strata.sample.list.detail.shell.router.ListDetailShellRouter
import io.github.nakulov.strata.sample.list.detail.shell.view.ListDetailShellActions
import io.github.nakulov.strata.sample.list.detail.shell.view.ListDetailShellView
import io.github.nakulov.strata.sample.list.detail.shell.view.model.ListDetailShellViewState
import io.github.nakulov.strata.sample.list.detail.shell.viewmodel.ListDetailShellViewModel
import io.github.nakulov.strata.screen.host.StrataContainerScreen
import io.github.nakulov.strata.screen.log.StrataScreenLogger
import io.github.nakulov.strata.screen.news.NoEvents
import io.github.nakulov.strata.screen.view.StrataContainerView

internal class ListDetailShellScreen(
    private val tabs: List<TabItem>,
) : StrataContainerScreen<
    ListDetailShellViewState,
    NoEvents,
    ListDetailShellActions,
    ListDetailShellRouter,
    ListDetailShellViewModel,
    >(
    viewModelClass = ListDetailShellViewModel::class,
) {

    override val view: StrataContainerView<ListDetailShellViewState, NoEvents, ListDetailShellActions> =
        ListDetailShellView()

    override fun createViewModel(): ListDetailShellViewModel {
        return ListDetailShellViewModel(ListDetailShellFeature(tabs))
    }

    override fun createRouter(navigator: Navigator, logger: StrataScreenLogger): ListDetailShellRouter {
        return ListDetailShellRouter(navigator, logger)
    }
}
```

Заменить в `КОД/ListDetailScreens.kt`:
```kotlin
private const val FIRST_TAB = "Первый список"
```
на:
```kotlin
private const val TAB_PREFIX = "Вкладка: "
private const val FIRST_TAB = "Первый список"
```

Заменить в `КОД/ListDetailScreens.kt`:
```kotlin
        createContainer(),
```
на:
```kotlin
        createContainer(listOf(createTabItem(FIRST_TAB), createTabItem(SECOND_TAB))),
```

Заменить в `КОД/ListDetailScreens.kt`:
```kotlin
private fun createContainer(): ScreenFactory<ListDetailRoute> {
    return container<ListDetailRoute>(
        tabsFunction = { _ -> listOf(ItemListRoute(title = FIRST_TAB), ItemListRoute(title = SECOND_TAB)) },
    ) { _, scope -> ListDetailShell(scope) }
}
```
на:
```kotlin
// Один список на вкладки контейнера и на надписи панели: разойтись они не могут.
private fun createContainer(tabs: List<TabItem>): ScreenFactory<ListDetailRoute> {
    return container<ListDetailRoute>(tabsFunction = { _ -> tabs.map { item -> item.route } }) { _, scope ->
        val shellScreen = remember { ListDetailShellScreen(tabs) }
        shellScreen.Content(scope)
    }
}

private fun createTabItem(title: String): TabItem {
    return TabItem(title = TAB_PREFIX + title, route = ItemListRoute(title = title))
}
```

Заменить в `КОД/ListDetailScreens.kt`:
```kotlin
import io.github.nakulov.strata.sample.list.detail.shell.ListDetailShell
```
на:
```kotlin
import io.github.nakulov.strata.sample.list.detail.shell.ListDetailShellScreen
import io.github.nakulov.strata.sample.list.detail.shell.feature.shell.model.TabItem
```

Удалить `КОД/shell/ListDetailShell.kt`
- [ ] 5. Запустить `./gradlew :sample:list-detail:desktopTest --tests '*TabsPanelSpec*' --tests '*ListDetailScreensSpec*'` — `BUILD SUCCESSFUL`
- [ ] 6. Запустить `./gradlew :sample:list-detail:check` — `BUILD SUCCESSFUL`
- [ ] 7. Коммит: «Оболочка списка и детали работает на StrataContainerScreen»

### Приёмка
- [ ] Запустить `./gradlew :sample:list-detail:check :sample:list-detail-api:check` — `BUILD SUCCESSFUL`
- [ ] Запустить `./gradlew :sample:app-android:check :sample:app-desktop:check` — `BUILD SUCCESSFUL`
- [ ] Запустить `! grep -rqE "LocalNavigator|LocalResultReceiver" sample/list-detail/src/commonMain` — код выхода 0
- [ ] Что даёт этот PR — проверено: вкладки и активная берутся из `scope`, надписи — из state фичи
- [ ] Крайние случаи обработаны: вкладка без надписи не показывается; на узком окне с элементом панели нет
- [ ] Критерии цели из «Обзора»:
  - [ ] своя фича у каждого из пяти экранов, переходы только через News — команда `grep` выше
  - [ ] 10 сценариев `ListDetailScreensSpec` зелёные
  - [ ] есть тесты фич, Router, `Saver`, панели и образцы JSON
  - [ ] `check` модулей и приложений проходит

## Открыто
- Нет.

## После завершения
- Ручная проверка, Android и десктоп: открыть «Пример: список и деталь», открыть элемент, прибавить счёт, открыть и закрыть настройки, выбрать фильтр, сменить вкладку — подсветка, счёт и надпись фильтра верны.
- Ручная проверка, десктоп: при открытом элементе сузить и расширить окно — счёт не сбрасывается, на узком окне панели вкладок нет.
- Ручная проверка, Android: открыть элемент на второй вкладке, прибавить счёт, повернуть экран, затем убить процесс (`adb shell am kill <пакет>` из фона) и вернуться — вкладка, элемент, счёт и фильтр на месте.
