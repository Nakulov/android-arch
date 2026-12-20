# Главный экран сэмплов общий для обоих приложений

**Цель:** главный экран сэмплов живёт в одном модуле `:sample:home` на StrataScreen, и оба приложения показывают его со своим списком пунктов.
**Архитектура:** новый KMP-модуль с одним экраном `main/` и одной MVI-фичей. Список пунктов передаёт приложение через `createHomeScreens(items)`. Нажатие идёт через фичу: `openItem(id)` → News → Router → `Push`.
**Стек:** Kotlin Multiplatform, Compose Foundation, strata-core, strata-screen, strata-navigation; тесты — Kotest, KotestKit, MockK.

---

## Ограничения
- Не трогать: `strata-*` — задача про сэмплы, нужное API уже есть
- Не трогать: `sample/session` — `SessionRouter` уже принимает `homeRoute`
- `@SerialName("home")` у маршрута не меняется — имя лежит в сохранённом дереве (эпик #145, 6/7)
- `:sample:home` не зависит от других примеров, они от него тоже (груминг, секция 1/5)
- Шесть сценариев пунктов в `DemoAppSpec` не меняются (груминг, секция 5/5)
- Пороги покрытия не снижаются (KT-TEST-7)
<!-- Упёрся в ограничение — остановись, новый круг обсуждения с пользователем. -->

## Обзор
- Что реализуется: модуль `:sample:home`; `DemoScreens.kt` каждого приложения собирает свои пункты и передаёт их модулю.
- Какую проблему решает, что даёт: `Home`, `Item`, `Picker`, `DemoRoute`, `DemoResult` и `DemoScreen` лежали двумя копиями и без MVI; остаётся один экран, устроенный как остальные примеры.
- Как встраивается: `createHomeScreens(items)` отдаёт фабрики для `Screens`, как `createSheetScreens()`; `HomeRoute` — стартовый маршрут десктопа и `homeRoute` сессии Android.
- Критерии цели:
  - в `sample/` нет `DemoRoute`, `DemoResult` и `DemoScreen`
  - шесть сценариев пунктов в `DemoAppSpec` проходят без правок
  - Android-приложение собирается
  - повтор id в списке пунктов — понятная ошибка при создании экранов

## Контекст
- Задействованные файлы:
  - `sample/app-android/src/main/kotlin/io/github/nakulov/strata/sample/app/android/navigation/DemoScreens.kt`, `sample/app-desktop/src/main/kotlin/io/github/nakulov/strata/sample/app/desktop/navigation/DemoScreens.kt` — список пунктов и регистрация экранов
  - `sample/app-android/src/main/kotlin/io/github/nakulov/strata/sample/app/android/session/MainActivity.kt:49` — `homeRoute = DemoRoute.Home`
  - `sample/app-desktop/src/main/kotlin/io/github/nakulov/strata/sample/app/desktop/DemoApp.kt:15` — стартовый маршрут
  - `sample/app-desktop/src/test/kotlin/io/github/nakulov/strata/sample/app/desktop/DemoAppSpec.kt` — сценарии пунктов
- Паттерны: экран — `sample/sheet/.../sheet/home/`, раскладка — `docs/project/screen-layout.md`, образец JSON маршрута — `sample/session/.../login/router/LoginRouteSpec.kt`, класс mapper — `strata-screen/README.md:11`.
- Зависимости: `PassThroughHandler` (`strata-core/.../actor/PassThroughHandler.kt:31`), `PostProcessor` (`strata-core/.../processor/PostProcessor.kt:34`), `viewStateOf` (`strata-screen/.../viewmodel/ViewStateOf.kt:28`), `RecordingNavigator` и `testNavigationHolder` (`strata-navigation-test`).

## Структура файлов
Карта пакетов `:sample:home` (корень — `io.github.nakulov.strata.sample.home`):
- корень — регистрация экранов модуля
- `main` — сборка экрана
- `main.feature.home` — логика списка пунктов
- `main.feature.home.model` — данные фичи
- `main.router` — навигация экрана
- `main.viewmodel` — связь фичи с View
- `main.viewmodel.mapper` — перевод состояния фичи в состояние View
- `main.view` — показ экрана
- `main.view.model` — данные View
- Источник структуры: `docs/project/screen-layout.md`

Сокращения: `home/` — `sample/home/src/commonMain/kotlin/io/github/nakulov/strata/sample/home/`, `home-test/` — `sample/home/src/desktopTest/kotlin/io/github/nakulov/strata/sample/home/`, `android/` — `sample/app-android/src/main/kotlin/io/github/nakulov/strata/sample/app/android/`, `desktop/` — `sample/app-desktop/src/main/kotlin/io/github/nakulov/strata/sample/app/desktop/`, `desktop-test/` — `sample/app-desktop/src/test/kotlin/io/github/nakulov/strata/sample/app/desktop/`.

Отвечает за сборку модуля:
- Создать: `sample/home/build.gradle.kts` — зависимости модуля
- Изменить: `settings.gradle.kts:76` — подключение `:sample:home`

Отвечает за логику списка пунктов:
- Создать: `home/main/feature/home/model/HomeItem.kt` — пункт списка; публичный: `HomeItem(id: String, title: String, route: Route)`
- Создать: `home/main/feature/home/model/HomeState.kt` — состояние фичи
- Создать: `home/main/feature/home/model/HomeAction.kt` — действия фичи
- Создать: `home/main/feature/home/HomeActor.kt` — передача действий в Effect
- Создать: `home/main/feature/home/HomeFeature.kt` — поиск маршрута пункта по id; вход: `HomeFeature(items: List<HomeItem>)`
- Создать: `home-test/main/feature/home/HomeFeatureSpec.kt`, `HomeFeatureSpecData.kt` — нажатие на пункт отправляет его маршрут
- Создать: `home-test/HomeTestRoute.kt` — маршрут пункта в тестах модуля

Отвечает за навигацию экрана:
- Создать: `home/main/router/HomeRoute.kt` — маршрут экрана; публичный
- Создать: `home/main/router/HomeNavigation.kt` — News навигации
- Создать: `home/main/router/HomeRouter.kt` — перевод News в команды навигации
- Создать: `home-test/main/router/HomeRouteSpec.kt`, `HomeRouteSpecData.kt`, `sample/home/src/desktopTest/resources/home/home_route.json` — формат маршрута в сохранённом дереве
- Создать: `home-test/main/router/HomeRouterSpec.kt` — команда `Push`

Отвечает за показ экрана:
- Создать: `home/main/view/HomeActions.kt` — действия View; вход: `openItem(id: String)`
- Создать: `home/main/view/HomeView.kt` — заголовок со списком пунктов
- Создать: `home/main/view/model/HomeViewState.kt` — состояние View
- Создать: `home/main/view/model/HomeItemViewState.kt` — строка списка
- Создать: `home/main/viewmodel/HomeViewModel.kt` — связь фичи с View
- Создать: `home/main/viewmodel/mapper/HomeViewStateMapper.kt` — перевод состояния; вход: `map(state: HomeState): HomeViewState`
- Создать: `home-test/main/viewmodel/mapper/HomeViewStateMapperSpec.kt`, `HomeViewStateMapperSpecData.kt` — перевод списка
- Создать: `home/main/HomeScreen.kt` — сборка экрана
- Создать: `home/HomeScreens.kt` — регистрация экранов; публичный вход: `createHomeScreens(items: List<HomeItem>): Set<ScreenFactory<*>>`
- Создать: `home-test/HomeScreensSpec.kt`, `HomeScreensSpecData.kt` — список на экране, переход по нажатию, повтор id

Отвечает за состав приложений:
- Изменить: `desktop/navigation/DemoScreens.kt`, `android/navigation/DemoScreens.kt` — пункты и экраны приложения
- Изменить: `desktop/DemoApp.kt:15` — стартовый маршрут
- Изменить: `android/session/MainActivity.kt:49` — маршрут после входа
- Изменить: `sample/app-desktop/build.gradle.kts`, `sample/app-android/build.gradle.kts` — зависимости
- Изменить: `desktop-test/DemoAppSpec.kt`, `DemoAppSpecData.kt` — без сценария «демо навигации»
- Удалить: `desktop/navigation/` и `android/navigation/` — `DemoRoute.kt`, `DemoResult.kt`, `DemoScreen.kt`
- Удалить: `sample/app-desktop/src/test/resources/demo/item_route.json`, `picked_result.json`

## Прогресс
- `[x]` — сразу после завершения; ➕ — новая задача (только с согласия пользователя); ⚠️ — проблема или блокер.
- Отклонение от объёма — обнови план. Всё — не молча: сообщай пользователю.
- План синхронен с фактической работой.

## Обзор решения
- Подходы: из груминга — свой модуль `:sample:home`, список передаёт приложение.
- Решения:
  - у пункта есть id, у View своя модель строки без маршрута — `Route` до View не доходит (SCREEN-7)
  - список идёт в начальное состояние фичи, не в `HomeRoute` — маршрут сохраняется с деревом и вернул бы старый список
  - повтор id проверяет `createHomeScreens` — на Android фича создаётся только после входа, а так ошибка видна при запуске
  - пункт ищется через `first { }` — id не из списка бывает только при ошибке в коде, и она не должна пройти молча
  - `Saver` и события не нужны — список задаёт приложение, экран ничего не накапливает
- Как вписывается в систему: ещё один модуль-пример рядом с `sheet`, `tabs`, `wizard`.
- Обратная совместимость: нужна только для имени маршрута `home`. Старое дерево с `item` или `picker` библиотека не восстановит и начнёт со стартового экрана (`CreateNavigationHolder.kt:45-54`).
- Запасной: нет — подход единственный после груминга.
- Отклонено:
  - общий модуль `sample/app-common` со списком пунктов — состав приложения виден в двух местах
  - View отправляет номер пункта — номер ломается при изменении списка
  - `openItem(route)` — View может отправить маршрут не из списка
  - один `HomeItem` в `view/model/` — приложение зависит от слоя View

## Технические детали
- Структуры данных: `HomeItem(id, title, route)` → `HomeState(items)` → `HomeViewState(items: List<HomeItemViewState(id, title)>)`.
- Параметры и форматы: id пунктов — `tabs`, `wizard`, `modules`, `sheet`, `list_detail`; только Android — `counter`, только десктоп — `windows`. JSON маршрута — `{"type": "home"}`.
- Поток обработки: `openItem(id)` → `HomeAction.OpenItem(id)` → `PassThroughHandler` → `PostProcessor` находит пункт в `state.items` → `HomeNavigation.OpenRoute(route)` → `HomeRouter` → `NavigationCommand.Push(route)`.
- С экрана уходят «Открыть элемент 1», «Выбрать в диалоге», «Забрать результат», «Результат: …»; остальные надписи и порядок прежние.

## Состав работ
**Шаги реализации** (в этой кодовой базе):
- PR 1: нажатие на пункт главного экрана открывает его маршрут
  - [x] Задача 1: модуль с маршрутом главного экрана
  - [x] Задача 2: фича находит маршрут пункта по id
  - [x] Задача 3: Router открывает маршрут пункта
  - [x] Приёмка
- PR 2: экран показывает список пунктов, который передало приложение
  - [ ] Задача 4: состояние фичи переводится в состояние View
  - [ ] Задача 5: экран со списком пунктов
  - [ ] Приёмка
- PR 3: оба приложения открывают общий главный экран
  - [ ] Задача 6: десктоп-приложение на общем главном экране
  - [ ] Задача 7: Android-приложение на общем главном экране
  - [ ] Приёмка

**После завершения** (внешнее, без чекбоксов):
- ручной проход обоих приложений и комментарий в #11 — раздел «После завершения» в конце плана

## PR 1: нажатие на пункт главного экрана открывает его маршрут
**Объём:** `sample/home` — сборка, фича и Router с тестами; `settings.gradle.kts` — подключение модуля; ≈ 18 файлов

### Задача 1: модуль с маршрутом главного экрана
- Создать: `sample/home/build.gradle.kts` — зависимости модуля
- Изменить: `settings.gradle.kts:76` — подключение модуля
- Создать: `home/main/router/HomeRoute.kt` — маршрут экрана
- Создать: `home-test/main/router/HomeRouteSpec.kt`, `HomeRouteSpecData.kt`, `sample/home/src/desktopTest/resources/home/home_route.json` — формат маршрута

- [x] 1. Тест: маршрут читается из образца и пишется в него

`sample/home/src/desktopTest/resources/home/home_route.json`:
```json
{
  "type": "home"
}
```

`sample/home/src/desktopTest/kotlin/io/github/nakulov/strata/sample/home/main/router/HomeRouteSpecData.kt`:
```kotlin
package io.github.nakulov.strata.sample.home.main.router

import io.github.nakulov.kotestkit.serialization.DefaultTestJson
import io.github.nakulov.strata.navigation.Route
import kotlinx.serialization.json.Json
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.polymorphic
import kotlinx.serialization.modules.subclass

const val HOME_ROUTE_RESOURCE = "home/home_route.json"

// Как в сохранённом дереве: маршрут — полиморфный Route, его имя — в поле type.
fun makeHomeRouteJson(): Json {
    return Json(DefaultTestJson) {
        serializersModule = SerializersModule {
            polymorphic(Route::class) {
                subclass(HomeRoute::class)
            }
        }
    }
}
```

`sample/home/src/desktopTest/kotlin/io/github/nakulov/strata/sample/home/main/router/HomeRouteSpec.kt`:
```kotlin
package io.github.nakulov.strata.sample.home.main.router

import io.github.nakulov.kotestkit.serialization.withJson
import io.github.nakulov.strata.navigation.Route
import io.kotest.core.spec.style.BehaviorSpec

class HomeRouteSpec : BehaviorSpec({
    // Маршрут лежит в сохранённом дереве: смена имени сбросила бы стек пользователя.
    withJson(json = makeHomeRouteJson()) {
        shouldDecodeTest<Route>(resource = HOME_ROUTE_RESOURCE, expected = HomeRoute)
        shouldEncodeTest<Route>(value = HomeRoute, resource = HOME_ROUTE_RESOURCE)
    }
})
```

- [x] 2. Минимальный код: модуль и маршрут

В `settings.gradle.kts` после `include(":sample:counter-api")` (строка 76) добавить строку:
```text
include(":sample:home")
```

`sample/home/build.gradle.kts`:
```kotlin
plugins {
    alias(libs.plugins.strata.sample.library)
    alias(libs.plugins.strata.serialization)
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            // ScreenFactory и Route — в API модуля: приложение кладёт фабрики в свой Screens и даёт маршруты пунктов.
            api(projects.strataNavigation)
            implementation(projects.strataCore)
            implementation(projects.strataScreen)
        }
        getByName(/* name = */ "desktopTest").dependencies {
            implementation(projects.strataCoreTest)
            implementation(projects.strataNavigationTest)
            implementation(libs.kotestkit.serialization)
            implementation(libs.kotlinx.coroutines.test)
            implementation(libs.kotlinx.serialization.json)
        }
    }
}

// Порог — замер (KT-TEST-7): поднимается, не снижается.
standards {
    coverageMinBound = 100
}
```

`sample/home/src/commonMain/kotlin/io/github/nakulov/strata/sample/home/main/router/HomeRoute.kt`:
```kotlin
package io.github.nakulov.strata.sample.home.main.router

import io.github.nakulov.strata.navigation.Route
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** Маршрут главного экрана сэмплов: список примеров, который передало приложение. */
@Serializable
@SerialName("home")
data object HomeRoute : Route
```

- [x] 3. Запустить `./gradlew :sample:home:desktopTest --tests '*HomeRouteSpec*'` — `BUILD SUCCESSFUL`
- [x] 4. Запустить `./gradlew :sample:home:check` — `BUILD SUCCESSFUL`
- [x] 5. Коммит — «Модуль sample/home с маршрутом главного экрана»

### Задача 2: фича находит маршрут пункта по id
- Создать: `home/main/feature/home/model/HomeItem.kt` — пункт списка
- Создать: `home/main/feature/home/model/HomeState.kt` — состояние фичи
- Создать: `home/main/feature/home/model/HomeAction.kt` — действия фичи
- Создать: `home/main/router/HomeNavigation.kt` — News навигации
- Создать: `home/main/feature/home/HomeActor.kt` — передача действий в Effect
- Создать: `home/main/feature/home/HomeFeature.kt` — поиск маршрута пункта
- Создать: `home-test/HomeTestRoute.kt` — маршрут пункта в тестах
- Создать: `home-test/main/feature/home/HomeFeatureSpec.kt`, `HomeFeatureSpecData.kt` — нажатие на пункт

- [x] 1. Тест: нажат второй пункт из двух — уходит его маршрут, состояние прежнее

`sample/home/src/desktopTest/kotlin/io/github/nakulov/strata/sample/home/HomeTestRoute.kt`:
```kotlin
package io.github.nakulov.strata.sample.home

import io.github.nakulov.strata.navigation.Route
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** Маршрут пункта в тестах: модуль не зависит от примеров, которые открывает. */
@Serializable
@SerialName("test_home_item")
data class HomeTestRoute(
    @SerialName("number")
    val number: Int,
) : Route
```

`sample/home/src/desktopTest/kotlin/io/github/nakulov/strata/sample/home/main/feature/home/HomeFeatureSpecData.kt`:
```kotlin
package io.github.nakulov.strata.sample.home.main.feature.home

import io.github.nakulov.strata.sample.home.HomeTestRoute
import io.github.nakulov.strata.sample.home.main.feature.home.model.HomeItem

const val SECOND_ITEM_ID = "second"

fun makeFeatureItems(): List<HomeItem> {
    return listOf(
        HomeItem(
            id = "first",
            title = "Первый",
            route = HomeTestRoute(number = 1),
        ),
        HomeItem(
            id = SECOND_ITEM_ID,
            title = "Второй",
            route = HomeTestRoute(number = 2),
        ),
    )
}
```

`sample/home/src/desktopTest/kotlin/io/github/nakulov/strata/sample/home/main/feature/home/HomeFeatureSpec.kt`:
```kotlin
package io.github.nakulov.strata.sample.home.main.feature.home

import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.strata.core.accept
import io.github.nakulov.strata.core.test.test
import io.github.nakulov.strata.sample.home.HomeTestRoute
import io.github.nakulov.strata.sample.home.main.feature.home.model.HomeAction
import io.github.nakulov.strata.sample.home.main.feature.home.model.HomeState
import io.github.nakulov.strata.sample.home.main.router.HomeNavigation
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
class HomeFeatureSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    val newsConsumer = mockk<(List<HomeNavigation>) -> Unit> {
        justRun { this@mockk(any()) }
    }
    val feature = HomeFeature(makeFeatureItems())

    given(name = "нажат второй пункт") {
        `when` {
            runTest {
                feature.test(this) { news ->
                    accept(HomeAction.OpenItem(id = SECOND_ITEM_ID))
                    advanceUntilIdle()
                    newsConsumer(news)
                }
            }
            then {
                verifySequence {
                    newsConsumer(listOf(HomeNavigation.OpenRoute(route = HomeTestRoute(number = 2))))
                }
                feature.state
                    .value shouldBe HomeState(items = makeFeatureItems())
            }
        }
    }
})
```

- [x] 2. Минимальный код: модель, News и фича

`sample/home/src/commonMain/kotlin/io/github/nakulov/strata/sample/home/main/feature/home/model/HomeItem.kt`:
```kotlin
package io.github.nakulov.strata.sample.home.main.feature.home.model

import io.github.nakulov.strata.navigation.Route

/**
 * Пункт главного экрана: надпись и пример, который она открывает.
 *
 * @property id отличает пункт от остальных в списке; повтор — ошибка `createHomeScreens`
 * @property title надпись на экране
 * @property route экран примера; приложение регистрирует его в своём `Screens`
 */
data class HomeItem(
    val id: String,
    val title: String,
    val route: Route,
)
```

`sample/home/src/commonMain/kotlin/io/github/nakulov/strata/sample/home/main/feature/home/model/HomeState.kt`:
```kotlin
package io.github.nakulov.strata.sample.home.main.feature.home.model

// Список задаёт приложение, на экране он не меняется.
internal data class HomeState(
    val items: List<HomeItem>,
)
```

`sample/home/src/commonMain/kotlin/io/github/nakulov/strata/sample/home/main/feature/home/model/HomeAction.kt`:
```kotlin
package io.github.nakulov.strata.sample.home.main.feature.home.model

import io.github.nakulov.strata.core.action.Action
import io.github.nakulov.strata.core.action.Wish

internal sealed interface HomeAction : Action {

    data class OpenItem(
        val id: String,
    ) : HomeAction,
        Wish
}
```

`sample/home/src/commonMain/kotlin/io/github/nakulov/strata/sample/home/main/router/HomeNavigation.kt`:
```kotlin
package io.github.nakulov.strata.sample.home.main.router

import io.github.nakulov.strata.navigation.Route
import io.github.nakulov.strata.screen.news.NavigationNews

internal sealed interface HomeNavigation : NavigationNews {

    data class OpenRoute(
        val route: Route,
    ) : HomeNavigation
}
```

`sample/home/src/commonMain/kotlin/io/github/nakulov/strata/sample/home/main/feature/home/HomeActor.kt`:
```kotlin
package io.github.nakulov.strata.sample.home.main.feature.home

import io.github.nakulov.strata.core.actor.Actor
import io.github.nakulov.strata.core.actor.PassThroughHandler
import io.github.nakulov.strata.sample.home.main.feature.home.model.HomeAction
import io.github.nakulov.strata.sample.home.main.feature.home.model.HomeState

// Экран без загрузки: Effect — само действие.
internal class HomeActor : Actor<HomeAction, HomeState, HomeAction>() {

    init {
        handle<HomeAction.OpenItem>(PassThroughHandler())
    }
}
```

`sample/home/src/commonMain/kotlin/io/github/nakulov/strata/sample/home/main/feature/home/HomeFeature.kt`:
```kotlin
package io.github.nakulov.strata.sample.home.main.feature.home

import io.github.nakulov.strata.core.Feature
import io.github.nakulov.strata.core.processor.Reaction
import io.github.nakulov.strata.sample.home.main.feature.home.model.HomeAction
import io.github.nakulov.strata.sample.home.main.feature.home.model.HomeItem
import io.github.nakulov.strata.sample.home.main.feature.home.model.HomeState
import io.github.nakulov.strata.sample.home.main.router.HomeNavigation

// Фича главного экрана: по id пункта находит маршрут; переход — News в Router.
internal class HomeFeature(
    items: List<HomeItem>,
) : Feature<HomeAction, HomeState, HomeAction, HomeNavigation>(
    initialState = HomeState(items = items),
    actor = HomeActor(),
    reducer = { state, _ -> state },
    postProcessor = { state, effect ->
        when (effect) {
            is HomeAction.OpenItem -> {
                // first, а не find: id не из списка — ошибка в коде, молча она не проходит.
                val openedItem = state.items
                    .first { item -> item.id == effect.id }
                listOf(Reaction.Out(news = HomeNavigation.OpenRoute(route = openedItem.route)))
            }
        }
    },
)
```

- [x] 3. Запустить `./gradlew :sample:home:desktopTest --tests '*HomeFeatureSpec*'` — `BUILD SUCCESSFUL`
- [x] 4. Запустить `./gradlew :sample:home:check` — `BUILD SUCCESSFUL`
- [x] 5. Коммит — «Фича главного экрана находит маршрут пункта по id»

### Задача 3: Router открывает маршрут пункта
- Создать: `home/main/view/HomeActions.kt` — действия View; нужны типу `Router`
- Создать: `home/main/router/HomeRouter.kt` — перевод News в команды навигации
- Создать: `home-test/main/router/HomeRouterSpec.kt` — команда `Push`

- [x] 1. Тест: News с маршрутом — команда `Push` с ним

`sample/home/src/desktopTest/kotlin/io/github/nakulov/strata/sample/home/main/router/HomeRouterSpec.kt`:
```kotlin
package io.github.nakulov.strata.sample.home.main.router

import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.strata.navigation.command.NavigationCommand
import io.github.nakulov.strata.navigation.test.RecordingNavigator
import io.github.nakulov.strata.sample.home.HomeTestRoute
import io.github.nakulov.strata.screen.log.StrataScreenLogger
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.kotest.matchers.shouldBe
import io.mockk.mockk

class HomeRouterSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    val navigator = RecordingNavigator()
    // Мок без заглушек: предупреждение Router роняет тест.
    val router = HomeRouter(navigator, mockk<StrataScreenLogger>())

    given(name = "открыт пункт") {
        `when` {
            router.onNavigation(HomeNavigation.OpenRoute(route = HomeTestRoute(number = 1)))
            then {
                navigator.commands shouldBe listOf(NavigationCommand.Push(route = HomeTestRoute(number = 1)))
            }
        }
    }
})
```

- [x] 2. Минимальный код: действия View и Router

`sample/home/src/commonMain/kotlin/io/github/nakulov/strata/sample/home/main/view/HomeActions.kt`:
```kotlin
package io.github.nakulov.strata.sample.home.main.view

import io.github.nakulov.strata.screen.view.ViewActions

internal interface HomeActions : ViewActions {

    fun openItem(id: String)
}
```

`sample/home/src/commonMain/kotlin/io/github/nakulov/strata/sample/home/main/router/HomeRouter.kt`:
```kotlin
package io.github.nakulov.strata.sample.home.main.router

import io.github.nakulov.strata.navigation.command.NavigationCommand
import io.github.nakulov.strata.navigation.holder.Navigator
import io.github.nakulov.strata.sample.home.main.view.HomeActions
import io.github.nakulov.strata.screen.log.StrataScreenLogger
import io.github.nakulov.strata.screen.news.Router

// Router главного экрана: открывает пример; результатов от примеров экран не ждёт.
internal class HomeRouter(
    private val navigator: Navigator,
    logger: StrataScreenLogger,
) : Router<HomeNavigation, HomeActions>(
    navigationClass = HomeNavigation::class,
    logger = logger,
) {

    override fun onNavigation(news: HomeNavigation) {
        when (news) {
            is HomeNavigation.OpenRoute -> navigator.execute(NavigationCommand.Push(route = news.route))
        }
    }
}
```

- [x] 3. Запустить `./gradlew :sample:home:desktopTest --tests '*HomeRouterSpec*'` — `BUILD SUCCESSFUL`
- [x] 4. Запустить `./gradlew :sample:home:check` — `BUILD SUCCESSFUL`
- [x] 5. Коммит — «Router главного экрана открывает маршрут пункта»

### Приёмка
- [x] Запустить `./gradlew build` — `BUILD SUCCESSFUL`
- [x] Что даёт этот PR — проверено: `HomeFeatureSpec` и `HomeRouterSpec` вместе ведут от id пункта до `Push`
- [x] Крайние случаи обработаны: пунктов больше одного — уходит маршрут нажатого

## PR 2: экран показывает список пунктов, который передало приложение
**Объём:** `sample/home` — View, ViewModel и регистрация экрана с тестами; ≈ 12 файлов

### Задача 4: состояние фичи переводится в состояние View
- Создать: `home/main/view/model/HomeItemViewState.kt` — строка списка
- Создать: `home/main/view/model/HomeViewState.kt` — состояние View
- Создать: `home/main/viewmodel/mapper/HomeViewStateMapper.kt` — перевод состояния
- Создать: `home-test/main/viewmodel/mapper/HomeViewStateMapperSpec.kt`, `HomeViewStateMapperSpecData.kt` — перевод списка

- [ ] 1. Тест: пункты переводятся в строки без маршрута в том же порядке

`sample/home/src/desktopTest/kotlin/io/github/nakulov/strata/sample/home/main/viewmodel/mapper/HomeViewStateMapperSpecData.kt`:
```kotlin
package io.github.nakulov.strata.sample.home.main.viewmodel.mapper

import io.github.nakulov.strata.sample.home.HomeTestRoute
import io.github.nakulov.strata.sample.home.main.feature.home.model.HomeItem
import io.github.nakulov.strata.sample.home.main.feature.home.model.HomeState
import io.github.nakulov.strata.sample.home.main.view.model.HomeItemViewState
import io.github.nakulov.strata.sample.home.main.view.model.HomeViewState

private const val FIRST_ID = "first"
private const val FIRST_TITLE = "Первый"
private const val SECOND_ID = "second"
private const val SECOND_TITLE = "Второй"

internal fun makeTwoItemsState(): HomeState {
    return HomeState(
        items = listOf(
            HomeItem(
                id = FIRST_ID,
                title = FIRST_TITLE,
                route = HomeTestRoute(number = 1),
            ),
            HomeItem(
                id = SECOND_ID,
                title = SECOND_TITLE,
                route = HomeTestRoute(number = 2),
            ),
        ),
    )
}

internal fun makeTwoItemsViewState(): HomeViewState {
    return HomeViewState(
        items = listOf(
            HomeItemViewState(id = FIRST_ID, title = FIRST_TITLE),
            HomeItemViewState(id = SECOND_ID, title = SECOND_TITLE),
        ),
    )
}
```

`sample/home/src/desktopTest/kotlin/io/github/nakulov/strata/sample/home/main/viewmodel/mapper/HomeViewStateMapperSpec.kt`:
```kotlin
package io.github.nakulov.strata.sample.home.main.viewmodel.mapper

import io.github.nakulov.kotestkit.TestOptions
import io.github.nakulov.kotestkit.shouldReturnTest
import io.kotest.core.spec.style.BehaviorSpec

class HomeViewStateMapperSpec : BehaviorSpec({
    shouldReturnTest(expected = makeTwoItemsViewState(), options = TestOptions(name = "два пункта")) {
        HomeViewStateMapper().map(makeTwoItemsState())
    }
})
```

- [ ] 2. Минимальный код: модели View и mapper

`sample/home/src/commonMain/kotlin/io/github/nakulov/strata/sample/home/main/view/model/HomeItemViewState.kt`:
```kotlin
package io.github.nakulov.strata.sample.home.main.view.model

// Строка списка: маршрут пункта View не знает, нажатие отправляет id.
internal data class HomeItemViewState(
    val id: String,
    val title: String,
)
```

`sample/home/src/commonMain/kotlin/io/github/nakulov/strata/sample/home/main/view/model/HomeViewState.kt`:
```kotlin
package io.github.nakulov.strata.sample.home.main.view.model

import io.github.nakulov.strata.screen.view.ViewState

internal data class HomeViewState(
    val items: List<HomeItemViewState>,
) : ViewState
```

`sample/home/src/commonMain/kotlin/io/github/nakulov/strata/sample/home/main/viewmodel/mapper/HomeViewStateMapper.kt`:
```kotlin
package io.github.nakulov.strata.sample.home.main.viewmodel.mapper

import io.github.nakulov.strata.sample.home.main.feature.home.model.HomeState
import io.github.nakulov.strata.sample.home.main.view.model.HomeItemViewState
import io.github.nakulov.strata.sample.home.main.view.model.HomeViewState

internal class HomeViewStateMapper {

    fun map(state: HomeState): HomeViewState {
        val items = state.items
            .map { item -> HomeItemViewState(id = item.id, title = item.title) }
        return HomeViewState(items = items)
    }
}
```

- [ ] 3. Запустить `./gradlew :sample:home:desktopTest --tests '*HomeViewStateMapperSpec*'` — `BUILD SUCCESSFUL`
- [ ] 4. Запустить `./gradlew :sample:home:check` — `BUILD SUCCESSFUL`
- [ ] 5. Коммит — «Состояние главного экрана переводится в строки списка»

### Задача 5: экран со списком пунктов
- Изменить: `sample/home/build.gradle.kts` — Compose Foundation и UI-тесты
- Создать: `home/main/view/HomeView.kt` — заголовок со списком пунктов
- Создать: `home/main/viewmodel/HomeViewModel.kt` — связь фичи с View
- Создать: `home/main/HomeScreen.kt` — сборка экрана
- Создать: `home/HomeScreens.kt` — регистрация экранов
- Создать: `home-test/HomeScreensSpec.kt`, `HomeScreensSpecData.kt` — экран целиком

- [ ] 1. Тест: пункты видны, нажатие открывает экран пункта, повтор id — ошибка

`sample/home/src/desktopTest/kotlin/io/github/nakulov/strata/sample/home/HomeScreensSpecData.kt`:
```kotlin
package io.github.nakulov.strata.sample.home

import androidx.compose.foundation.text.BasicText
import io.github.nakulov.strata.navigation.screen.Screens
import io.github.nakulov.strata.navigation.screen.screen
import io.github.nakulov.strata.sample.home.main.feature.home.model.HomeItem

const val HOME_TITLE_TEXT = "Главный"
const val FIRST_ITEM_TEXT = "Первый пример"
const val SECOND_ITEM_TEXT = "Второй пример"
const val SECOND_SCREEN_TEXT = "Экран 2"
const val REPEATED_IDS_MESSAGE = "Повторяются id пунктов: first"

private const val FIRST_ITEM_ID = "first"

fun makeHomeTestScreens(): Screens {
    return Screens(
        createHomeScreens(makeScreenItems(secondId = "second")) +
            screen<HomeTestRoute> { route -> BasicText(text = "Экран ${route.number}") },
    )
}

fun makeRepeatedItems(): List<HomeItem> {
    return makeScreenItems(secondId = FIRST_ITEM_ID)
}

private fun makeScreenItems(secondId: String): List<HomeItem> {
    return listOf(
        HomeItem(
            id = FIRST_ITEM_ID,
            title = FIRST_ITEM_TEXT,
            route = HomeTestRoute(number = 1),
        ),
        HomeItem(
            id = secondId,
            title = SECOND_ITEM_TEXT,
            route = HomeTestRoute(number = 2),
        ),
    )
}
```

`sample/home/src/desktopTest/kotlin/io/github/nakulov/strata/sample/home/HomeScreensSpec.kt`:
```kotlin
package io.github.nakulov.strata.sample.home

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.runComposeUiTest
import io.github.nakulov.kotestkit.shouldThrowWithMessageTest
import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.strata.navigation.host.StrataNavHost
import io.github.nakulov.strata.navigation.log.StrataNavigationLogger
import io.github.nakulov.strata.navigation.test.testNavigationHolder
import io.github.nakulov.strata.sample.home.main.router.HomeRoute
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalTestApi::class, ExperimentalCoroutinesApi::class)
class HomeScreensSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    // Main нужен StrataView и viewModelScope; на десктопе его нет — подмена до теста.
    Dispatchers.setMain(UnconfinedTestDispatcher())
    afterSpec { Dispatchers.resetMain() }

    // Мок без заглушек: предупреждение держателя роняет тест.
    val holder = testNavigationHolder(
        makeHomeTestScreens(),
        HomeRoute,
        mockk<StrataNavigationLogger>(),
    )

    given(name = "главный экран открыт") {
        `when` {
            runComposeUiTest {
                setContent { StrataNavHost(holder) }
                waitForIdle()
                then {
                    onNodeWithText(HOME_TITLE_TEXT).assertExists()
                    onNodeWithText(FIRST_ITEM_TEXT).assertExists()
                    onNodeWithText(SECOND_ITEM_TEXT).assertExists()
                }
            }
        }
    }

    given(name = "нажат второй пункт") {
        `when` {
            runComposeUiTest {
                setContent { StrataNavHost(holder) }
                onNodeWithText(SECOND_ITEM_TEXT).performClick()
                waitForIdle()
                then {
                    onNodeWithText(SECOND_SCREEN_TEXT).assertExists()
                    onNodeWithText(HOME_TITLE_TEXT).assertDoesNotExist()
                }
            }
        }
    }

    shouldThrowWithMessageTest<IllegalArgumentException>(message = REPEATED_IDS_MESSAGE) {
        createHomeScreens(makeRepeatedItems())
    }
})
```

- [ ] 2. Минимальный код: View, ViewModel, экран и его регистрация

`sample/home/build.gradle.kts` — целиком:
```kotlin
plugins {
    alias(libs.plugins.strata.sample.library)
    alias(libs.plugins.strata.serialization)
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            // ScreenFactory и Route — в API модуля: приложение кладёт фабрики в свой Screens и даёт маршруты пунктов.
            api(projects.strataNavigation)
            implementation(projects.strataCore)
            implementation(projects.strataScreen)
            implementation(libs.compose.foundation)
        }
        // UI-тесты Compose — только на десктопе: Android host-тестам нужен Robolectric.
        getByName(/* name = */ "desktopTest").dependencies {
            implementation(projects.strataCoreTest)
            implementation(projects.strataNavigationTest)
            implementation(libs.kotestkit.serialization)
            implementation(libs.kotlinx.coroutines.test)
            implementation(libs.kotlinx.serialization.json)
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

`sample/home/src/commonMain/kotlin/io/github/nakulov/strata/sample/home/main/view/HomeView.kt`:
```kotlin
package io.github.nakulov.strata.sample.home.main.view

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
import io.github.nakulov.strata.sample.home.main.view.model.HomeViewState
import io.github.nakulov.strata.screen.news.NoEvents
import io.github.nakulov.strata.screen.view.StrataView

private const val SCREEN_PADDING = 16
private const val TITLE = "Главный"

internal class HomeView : StrataView<HomeViewState, NoEvents, HomeActions>() {

    @Composable
    override fun Content(state: HomeViewState, actions: HomeActions) {
        Column(
            modifier = Modifier.fillMaxSize()
                .background(Color.White)
                .padding(all = SCREEN_PADDING.dp),
        ) {
            BasicText(text = TITLE)
            state.items
                .forEach { item ->
                    BasicText(text = item.title, modifier = Modifier.clickable { actions.openItem(item.id) })
                }
        }
    }
}
```

`sample/home/src/commonMain/kotlin/io/github/nakulov/strata/sample/home/main/viewmodel/HomeViewModel.kt`:
```kotlin
package io.github.nakulov.strata.sample.home.main.viewmodel

import io.github.nakulov.strata.core.accept
import io.github.nakulov.strata.sample.home.main.feature.home.HomeFeature
import io.github.nakulov.strata.sample.home.main.feature.home.model.HomeAction
import io.github.nakulov.strata.sample.home.main.router.HomeRouter
import io.github.nakulov.strata.sample.home.main.view.HomeActions
import io.github.nakulov.strata.sample.home.main.view.model.HomeViewState
import io.github.nakulov.strata.sample.home.main.viewmodel.mapper.HomeViewStateMapper
import io.github.nakulov.strata.screen.news.NoEvents
import io.github.nakulov.strata.screen.viewmodel.StrataViewModel
import io.github.nakulov.strata.screen.viewmodel.viewStateOf
import kotlinx.coroutines.flow.StateFlow

internal class HomeViewModel(
    private val feature: HomeFeature,
    mapper: HomeViewStateMapper,
) : StrataViewModel<HomeViewState, NoEvents, HomeActions, HomeRouter>(
    features = listOf(feature),
    eventClass = NoEvents::class,
),
    HomeActions {

    override val viewState: StateFlow<HomeViewState> = viewStateOf(feature) { state -> mapper.map(state) }

    override val actions: HomeActions
        get() = this

    override fun openItem(id: String) {
        feature.accept(HomeAction.OpenItem(id = id))
    }
}
```

`sample/home/src/commonMain/kotlin/io/github/nakulov/strata/sample/home/main/HomeScreen.kt`:
```kotlin
package io.github.nakulov.strata.sample.home.main

import io.github.nakulov.strata.navigation.holder.Navigator
import io.github.nakulov.strata.sample.home.main.feature.home.HomeFeature
import io.github.nakulov.strata.sample.home.main.feature.home.model.HomeItem
import io.github.nakulov.strata.sample.home.main.router.HomeRouter
import io.github.nakulov.strata.sample.home.main.view.HomeActions
import io.github.nakulov.strata.sample.home.main.view.HomeView
import io.github.nakulov.strata.sample.home.main.view.model.HomeViewState
import io.github.nakulov.strata.sample.home.main.viewmodel.HomeViewModel
import io.github.nakulov.strata.sample.home.main.viewmodel.mapper.HomeViewStateMapper
import io.github.nakulov.strata.screen.host.StrataScreen
import io.github.nakulov.strata.screen.log.StrataScreenLogger
import io.github.nakulov.strata.screen.news.NoEvents
import io.github.nakulov.strata.screen.view.StrataView

internal class HomeScreen(
    private val items: List<HomeItem>,
) : StrataScreen<HomeViewState, NoEvents, HomeActions, HomeRouter, HomeViewModel>(
    viewModelClass = HomeViewModel::class,
) {

    override val view: StrataView<HomeViewState, NoEvents, HomeActions> = HomeView()

    override fun createViewModel(): HomeViewModel {
        return HomeViewModel(HomeFeature(items), HomeViewStateMapper())
    }

    override fun createRouter(navigator: Navigator, logger: StrataScreenLogger): HomeRouter {
        return HomeRouter(navigator, logger)
    }
}
```

`sample/home/src/commonMain/kotlin/io/github/nakulov/strata/sample/home/HomeScreens.kt`:
```kotlin
package io.github.nakulov.strata.sample.home

import androidx.compose.runtime.remember
import io.github.nakulov.strata.navigation.screen.ScreenFactory
import io.github.nakulov.strata.navigation.screen.screen
import io.github.nakulov.strata.sample.home.main.HomeScreen
import io.github.nakulov.strata.sample.home.main.feature.home.model.HomeItem
import io.github.nakulov.strata.sample.home.main.router.HomeRoute

/**
 * Главный экран сэмплов для `Screens` приложения; открывается маршрутом [HomeRoute].
 *
 * @param items пункты по порядку показа; маршрут каждого приложение регистрирует само
 * @throws IllegalArgumentException если id пунктов повторяются
 */
fun createHomeScreens(items: List<HomeItem>): Set<ScreenFactory<*>> {
    val repeatedIds = items.groupBy { item -> item.id }
        .filterValues { sameId -> sameId.size > 1 }
        .keys
    require(repeatedIds.isEmpty()) { "Повторяются id пунктов: ${repeatedIds.joinToString()}" }
    return setOf(
        screen<HomeRoute> { _ ->
            val homeScreen = remember { HomeScreen(items) }
            homeScreen.Content()
        },
    )
}
```

- [ ] 3. Запустить `./gradlew :sample:home:desktopTest --tests '*HomeScreensSpec*'` — `BUILD SUCCESSFUL`
- [ ] 4. Запустить `./gradlew :sample:home:check` — `BUILD SUCCESSFUL`
- [ ] 5. Коммит — «Главный экран показывает пункты приложения»

### Приёмка
- [ ] Запустить `./gradlew build` — `BUILD SUCCESSFUL`
- [ ] Что даёт этот PR — проверено: `HomeScreensSpec` показывает переданные пункты и открывает нажатый
- [ ] Крайние случаи обработаны: повтор id — ошибка «Повторяются id пунктов: …»

## PR 3: оба приложения открывают общий главный экран
**Объём:** `sample/app-desktop`, `sample/app-android` — пункты, стартовый маршрут, зависимости; ≈ 8 файлов и 8 удалённых

### Задача 6: десктоп-приложение на общем главном экране
- Изменить: `sample/app-desktop/build.gradle.kts:11,21-22` — зависимость от `:sample:home`, без тестовых зависимостей JSON
- Изменить: `desktop/navigation/DemoScreens.kt` — пункты десктопа и `createHomeScreens`
- Изменить: `desktop/DemoApp.kt:15` — стартовый маршрут
- Удалить: `desktop/navigation/DemoRoute.kt`, `DemoResult.kt`, `DemoScreen.kt`
- Изменить: `desktop-test/DemoAppSpec.kt:27-44,132-138` — без сценария «демо навигации» и `withJson`
- Изменить: `desktop-test/DemoAppSpecData.kt` — без констант удалённого сценария
- Удалить: `sample/app-desktop/src/test/resources/demo/item_route.json`, `picked_result.json`

Рефакторинг: поведение держат шесть сценариев пунктов, их код не меняется.

- [ ] 1. Тест: убрать сценарий удалённых экранов

В `sample/app-desktop/src/test/kotlin/io/github/nakulov/strata/sample/app/desktop/DemoAppSpec.kt` удалить:
- блок `given(name = "демо навигации") { … }` (строки 27–44) с пустой строкой после него
- комментарий «Маршрут и результат попадают в сохранённое дерево…» и блок `withJson { … }` (строки 132–138) с пустой строкой перед ними
- импорты `io.github.nakulov.kotestkit.serialization.withJson`, `….navigation.DemoResult`, `….navigation.DemoRoute`

В `sample/app-desktop/src/test/kotlin/io/github/nakulov/strata/sample/app/desktop/DemoAppSpecData.kt` удалить константы `OPEN_ITEM`, `ITEM_TITLE`, `BACK`, `OPEN_PICKER`, `PICK`, `TAKE_RESULT`, `TAKEN_RESULT`, `ITEM_ID`, `PICKED_ID`, `ITEM_ROUTE_RESOURCE`, `PICKED_RESULT_RESOURCE`. `OPEN_FIRST_ITEM` и `OPENED_ITEM` остаются: это пример «список и деталь».

Удалить файлы `sample/app-desktop/src/test/resources/demo/item_route.json` и `sample/app-desktop/src/test/resources/demo/picked_result.json`.

- [ ] 2. Минимальный код: пункты десктопа и общий экран

В `sample/app-desktop/build.gradle.kts`:
- перед `implementation(projects.sample.listDetail)` добавить `implementation(projects.sample.home)`
- удалить `testImplementation(libs.kotestkit.serialization)` и `testImplementation(libs.kotlinx.serialization.json)`: JSON в спеках приложения больше нет; плагин `strata.serialization` остаётся — он нужен `WindowTestRoute`

В `sample/app-desktop/src/main/kotlin/io/github/nakulov/strata/sample/app/desktop/DemoApp.kt`:
- импорт `io.github.nakulov.strata.sample.app.desktop.navigation.DemoRoute` → `io.github.nakulov.strata.sample.home.main.router.HomeRoute`
- `rememberNavigationHolder(screens, DemoRoute.Home)` → `rememberNavigationHolder(screens, HomeRoute)`

`sample/app-desktop/src/main/kotlin/io/github/nakulov/strata/sample/app/desktop/navigation/DemoScreens.kt` — целиком:
```kotlin
package io.github.nakulov.strata.sample.app.desktop.navigation

import io.github.nakulov.strata.navigation.log.StrataNavigationLogger
import io.github.nakulov.strata.navigation.screen.Screens
import io.github.nakulov.strata.sample.home.createHomeScreens
import io.github.nakulov.strata.sample.home.main.feature.home.model.HomeItem
import io.github.nakulov.strata.sample.list.detail.createListDetailScreens
import io.github.nakulov.strata.sample.list.detail.shell.router.ListDetailRoute
import io.github.nakulov.strata.sample.palette.createPaletteScreens
import io.github.nakulov.strata.sample.palette.main.router.PaletteRoute
import io.github.nakulov.strata.sample.picker.createPickerContract
import io.github.nakulov.strata.sample.picker.createPickerScreens
import io.github.nakulov.strata.sample.sheet.createSheetScreens
import io.github.nakulov.strata.sample.sheet.home.router.SheetHomeRoute
import io.github.nakulov.strata.sample.tabs.createTabsScreens
import io.github.nakulov.strata.sample.tabs.shell.router.TabsRoute
import io.github.nakulov.strata.sample.windows.createWindowsScreens
import io.github.nakulov.strata.sample.windows.main.router.WindowOpener
import io.github.nakulov.strata.sample.windows.main.router.WindowsRoute
import io.github.nakulov.strata.sample.wizard.createWizardScreens
import io.github.nakulov.strata.sample.wizard.shell.router.WizardRoute

// opener открывает окна примера «окна»; logger — куда страницы этого примера пишут очистку своих ViewModel.
fun createDemoScreens(opener: WindowOpener, logger: StrataNavigationLogger): Screens {
    // Контракт выбора приложение собирает само: палитра видит только api выбора.
    val moduleScreens = createPickerScreens() + createPaletteScreens(createPickerContract())
    val sampleScreens = createTabsScreens() + createWizardScreens() + createSheetScreens() +
        createListDetailScreens() + createWindowsScreens(opener, logger)
    return Screens(createHomeScreens(createHomeItems()) + sampleScreens + moduleScreens)
}

private fun createHomeItems(): List<HomeItem> {
    return listOf(
        HomeItem(
            id = "tabs",
            title = "Пример: вкладки",
            route = TabsRoute,
        ),
        HomeItem(
            id = "wizard",
            title = "Пример: мастер",
            route = WizardRoute,
        ),
        HomeItem(
            id = "modules",
            title = "Пример: между модулями",
            route = PaletteRoute,
        ),
        HomeItem(
            id = "sheet",
            title = "Пример: sheet",
            route = SheetHomeRoute,
        ),
        HomeItem(
            id = "list_detail",
            title = "Пример: список и деталь",
            route = ListDetailRoute,
        ),
        HomeItem(
            id = "windows",
            title = "Пример: окна",
            route = WindowsRoute,
        ),
    )
}
```

Удалить файлы `DemoRoute.kt`, `DemoResult.kt`, `DemoScreen.kt` в `sample/app-desktop/src/main/kotlin/io/github/nakulov/strata/sample/app/desktop/navigation/`.

- [ ] 3. Запустить `./gradlew :sample:app-desktop:test --tests '*DemoAppSpec*'` — `BUILD SUCCESSFUL`
- [ ] 4. Запустить `./gradlew :sample:app-desktop:check` — `BUILD SUCCESSFUL`
- [ ] 5. Коммит — «Десктоп-приложение открывает общий главный экран»

### Задача 7: Android-приложение на общем главном экране
- Изменить: `sample/app-android/build.gradle.kts:3,13,22` — зависимость от `:sample:home`, без сериализации и Foundation
- Изменить: `android/navigation/DemoScreens.kt` — пункты Android и `createHomeScreens`
- Изменить: `android/session/MainActivity.kt:49` — маршрут после входа
- Удалить: `android/navigation/DemoRoute.kt`, `DemoResult.kt`, `DemoScreen.kt`

- [ ] 1. Тест: не применим — в `app-android` нет тестов, состав пунктов по решению груминга (секция 5/5) закрывают сборка и ручной проход
- [ ] 2. Код: пункты Android и общий экран

В `sample/app-android/build.gradle.kts`:
- перед `implementation(projects.sample.listDetail)` добавить `implementation(projects.sample.home)`
- удалить `alias(libs.plugins.strata.serialization)`: своих маршрутов у приложения больше нет
- удалить `implementation(libs.compose.foundation)`: своей вёрстки у приложения больше нет

В `sample/app-android/src/main/kotlin/io/github/nakulov/strata/sample/app/android/session/MainActivity.kt`:
- удалить импорт `io.github.nakulov.strata.sample.app.android.navigation.DemoRoute`
- после импорта `….sample.app.android.navigation.createDemoScreens` добавить `import io.github.nakulov.strata.sample.home.main.router.HomeRoute`
- `homeRoute = DemoRoute.Home,` → `homeRoute = HomeRoute,`
- комментарий над классом: «пока Activity показывает демо навигации под панелью сессии» → «пока Activity показывает список примеров под панелью сессии»

`sample/app-android/src/main/kotlin/io/github/nakulov/strata/sample/app/android/navigation/DemoScreens.kt` — целиком:
```kotlin
package io.github.nakulov.strata.sample.app.android.navigation

import io.github.nakulov.strata.navigation.screen.Screens
import io.github.nakulov.strata.sample.counter.createCounterScreens
import io.github.nakulov.strata.sample.counter.main.router.CounterRoute
import io.github.nakulov.strata.sample.home.createHomeScreens
import io.github.nakulov.strata.sample.home.main.feature.home.model.HomeItem
import io.github.nakulov.strata.sample.list.detail.createListDetailScreens
import io.github.nakulov.strata.sample.list.detail.shell.router.ListDetailRoute
import io.github.nakulov.strata.sample.palette.createPaletteScreens
import io.github.nakulov.strata.sample.palette.main.router.PaletteRoute
import io.github.nakulov.strata.sample.picker.createPickerContract
import io.github.nakulov.strata.sample.picker.createPickerScreens
import io.github.nakulov.strata.sample.session.createSessionScreens
import io.github.nakulov.strata.sample.sheet.createSheetScreens
import io.github.nakulov.strata.sample.sheet.home.router.SheetHomeRoute
import io.github.nakulov.strata.sample.tabs.createTabsScreens
import io.github.nakulov.strata.sample.tabs.shell.router.TabsRoute
import io.github.nakulov.strata.sample.wizard.createWizardScreens
import io.github.nakulov.strata.sample.wizard.shell.router.WizardRoute

fun createDemoScreens(): Screens {
    // Контракт выбора приложение собирает само: палитра видит только api выбора.
    val moduleScreens = createPickerScreens() + createPaletteScreens(createPickerContract()) + createCounterScreens()
    val sampleScreens = createTabsScreens() + createWizardScreens() + createSheetScreens() +
        createListDetailScreens() + createSessionScreens()
    return Screens(createHomeScreens(createHomeItems()) + sampleScreens + moduleScreens)
}

private fun createHomeItems(): List<HomeItem> {
    return listOf(
        HomeItem(
            id = "counter",
            title = "Экран Strata: счётчик",
            route = CounterRoute,
        ),
        HomeItem(
            id = "tabs",
            title = "Пример: вкладки",
            route = TabsRoute,
        ),
        HomeItem(
            id = "wizard",
            title = "Пример: мастер",
            route = WizardRoute,
        ),
        HomeItem(
            id = "modules",
            title = "Пример: между модулями",
            route = PaletteRoute,
        ),
        HomeItem(
            id = "sheet",
            title = "Пример: sheet",
            route = SheetHomeRoute,
        ),
        HomeItem(
            id = "list_detail",
            title = "Пример: список и деталь",
            route = ListDetailRoute,
        ),
    )
}
```

Удалить файлы `DemoRoute.kt`, `DemoResult.kt`, `DemoScreen.kt` в `sample/app-android/src/main/kotlin/io/github/nakulov/strata/sample/app/android/navigation/`.

- [ ] 3. Запустить `./gradlew :sample:app-android:assembleDebug` — `BUILD SUCCESSFUL`
- [ ] 4. Запустить `./gradlew :sample:app-android:check` — `BUILD SUCCESSFUL`
- [ ] 5. Коммит — «Android-приложение открывает общий главный экран»

### Приёмка
- [ ] Запустить `./gradlew build` — `BUILD SUCCESSFUL`
- [ ] Запустить `! grep -rqE "DemoRoute|DemoResult|DemoScreen\b" sample --include="*.kt"` — код выхода 0: копий не осталось
- [ ] Что даёт этот PR — проверено: сценарии пунктов `DemoAppSpec` начинаются с общего экрана
- [ ] Крайние случаи обработаны: id пунктов в списке каждого приложения разные
- [ ] Критерии цели из «Обзора» — по пунктам

## Открыто
- нет

## После завершения
- Ручная проверка Android: войти; открыть каждый из шести пунктов и вернуться — снова виден список. На главном экране повернуть устройство, затем убить процесс и вернуться в приложение — список на месте.
- Ручная проверка десктопа (`./gradlew :sample:app-desktop:run`): открыть каждый из шести пунктов и вернуться — снова виден список.
- Комментарий в #11: список пунктов и регистрация общих экранов остаются в каждом приложении (решено в #175); общий модуль приложений, если нужен, обсуждать в #11.
