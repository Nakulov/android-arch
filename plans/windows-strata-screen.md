# Пример окон на StrataScreen

**Цель:** главный экран, страница и диалог примера окон — три `StrataScreen` с фичами; текст поля переживает убийство процесса с первого кадра.
**Архитектура:** у каждого экрана своя папка (`main/`, `page/`, `dialog/`) с фичей, Router и View; переходы — только через News фичи. `strata-screen` восстанавливает фичи при создании ViewModel, до первой отрисовки, а запускает их, как раньше, в эффекте подключения.
**Стек:** Kotlin Multiplatform, Compose Multiplatform, Strata (`strata-core`, `strata-screen`, `strata-navigation`), Kotest, mockk.

---

## Ограничения
- Имена `windows_home` и `windows_page` в `@SerialName` не меняются — иначе сохранённый стек не прочитается.
- Публичны только `createWindowsScreens`, `WindowsRoute`, `WindowOpener` — остальное внутреннее дело модуля.
- Не трогать: `strata-navigation/` — задача его не касается.
- Порог покрытия 100 в `sample/windows/build.gradle.kts` и `sample/app-desktop/build.gradle.kts` не снижать (KT-TEST-7).
- PR 4 и PR 5 не начинать, пока #167 не влита в `dev`, а `dev` — в long-ветку этой задачи: PR 4 правит файл, который создаёт #167.
<!-- Упёрся в ограничение — остановись, новый круг обсуждения с пользователем. -->

## Обзор
- Что реализуется: три экрана примера окон на Strata и восстановление фич до первого кадра в `strata-screen`.
- Какую проблему решает, что даёт: сейчас состояние живёт в composable, диалог показан вторым способом, а `PageViewModel` — обычная ViewModel. После задачи пример показывает один способ делать экраны.
- Как встраивается: приложение по-прежнему берёт экраны из `createWindowsScreens(opener, logger)`; маршрут входа — `WindowsRoute` вместо `WindowsRoute.Home`.
- Критерии цели:
  - главный экран, страница и диалог — `StrataScreen` с фичами, переходы — через News;
  - после убийства процесса поле в первом же кадре показывает введённый текст;
  - прежние UI-сценарии и `check` модулей зелёные.

## Контекст
- Задействованные файлы:
  - `sample/windows/src/commonMain/kotlin/io/github/nakulov/strata/sample/windows/` — `WindowsHome.kt`, `WindowsPage.kt`, `PageViewModel.kt`, `WindowsRoute.kt`, `WindowOpener.kt`, `WindowsScreens.kt`
  - `sample/app-desktop/` — открывает окна примера; спеки окон используют маршрут страницы примера
  - `strata-screen/src/commonMain/kotlin/io/github/nakulov/strata/screen/viewmodel/StrataViewModel.kt` — подключение экрана: восстановление, запуск фич, `onCreate`
  - `strata-screen/src/commonMain/kotlin/io/github/nakulov/strata/screen/host/RememberConnectedViewModel.kt` — общая часть хостов, появляется с #167
- Паттерны: экраны `main/` и `picker/` модуля `sample/counter`; раскладка — `docs/project/screen-layout.md`.
- Зависимости: PR 1–3 — от `dev`; PR 4–5 — после #167.
- Проверено опытом: весь код плана собран в отдельной копии на коммите `f3d0b82` (#167, PR 1). В ней проходит `./gradlew check` всего проекта, а `:sample:windows:check` проходил и на состояниях после PR 1, 2 и 3. Тест задачи 6 без исправления падал. Отдельно не собирались: состояния после задач 1 и 3 и PR 1–3 на самом `dev` — там `strata-screen` ещё без #167.

## Структура файлов
Карта пакетов `sample/windows` (корень — `io.github.nakulov.strata.sample.windows`):
- `(корень)` — регистрация экранов
- `handler` — обработчик действий без загрузки, общий для трёх экранов
- `main` — сборка главного экрана
- `main.feature.windows` (+ `model`, `saving`) — фича главного экрана
- `main.router` — навигация главного экрана
- `main.viewmodel` — ViewModel главного экрана
- `main.view` (+ `model`) — отрисовка главного экрана
- `page`, `page.feature.page` (+ `model`), `page.router`, `page.viewmodel`, `page.view` (+ `model`) — то же для страницы
- `dialog`, `dialog.feature.dialog` (+ `model`), `dialog.router`, `dialog.viewmodel`, `dialog.view` (+ `model`) — то же для диалога
- Источник структуры: `docs/project/screen-layout.md`; для `handler` — `COM-PKG`: в документации проекта нет места для кода, общего для экранов модуля

Ниже `W` = `sample/windows/src/commonMain/kotlin/io/github/nakulov/strata/sample/windows`, `WT` = `sample/windows/src/desktopTest/kotlin/io/github/nakulov/strata/sample/windows`, `D` = `sample/app-desktop/src/main/kotlin/io/github/nakulov/strata/sample/app/desktop`, `DT` = `sample/app-desktop/src/test/kotlin/io/github/nakulov/strata/sample/app/desktop`, `S` = `strata-screen/src/commonMain/kotlin/io/github/nakulov/strata/screen`, `SC` = `strata-screen/src/commonTest/kotlin/io/github/nakulov/strata/screen`, `ST` = `strata-screen/src/desktopTest/kotlin/io/github/nakulov/strata/screen`.

Отвечает за окна в тестах приложения (PR 1):
- Создать: `DT/WindowTestRoute.kt` — маршрут страницы в окне теста
- Создать: `DT/WindowTestScreen.kt` — экран этой страницы
- Изменить: `DT/WindowContentSpec.kt`, `DT/WindowContentSpecData.kt`, `DT/OpenWindowsSpec.kt`, `DT/OpenWindowsSpecData.kt` — свой маршрут вместо маршрута примера

Отвечает за маршруты примера (PR 1):
- Создать: `W/main/router/WindowsRoute.kt` — маршрут главного экрана
- Перенести: `W/WindowOpener.kt` → `W/main/router/WindowOpener.kt` — меняется только `package`
- Создать: `W/page/router/PageRoute.kt` — маршрут страницы
- Удалить: `W/WindowsRoute.kt`
- Изменить: `W/WindowsScreens.kt`, `W/WindowsHome.kt`, `W/WindowsPage.kt`, `sample/windows/build.gradle.kts`, `D/OpenWindows.kt:5`, `D/navigation/DemoScreens.kt:19`
- Создать: `WT/main/router/WindowsRouteSpec.kt`, `WT/page/router/PageRouteSpec.kt`, `WT/page/router/PageRouteSpecData.kt`, `sample/windows/src/desktopTest/resources/windows/page_route.json` — имена и формат маршрутов
- Изменить: `WT/WindowsScreensSpec.kt`, `DT/DemoAppSpec.kt:14`

Отвечает за действия без загрузки (PR 2):
- Создать: `W/handler/PassThroughHandler.kt` — вход: `PassThroughHandler<A : Action>() : Handler<A, Any, A>`
- Создать: `WT/handler/PassThroughHandlerSpec.kt`

Отвечает за страницу (PR 2):
- Создать: `W/page/PageScreen.kt`, `W/page/feature/page/{PageFeature,PageActor}.kt`, `W/page/feature/page/model/{PageAction,PageState}.kt`, `W/page/router/{PageNavigation,PageRouter}.kt`, `W/page/viewmodel/PageViewModel.kt`, `W/page/view/{PageView,PageActions}.kt`, `W/page/view/model/PageViewState.kt`
- Удалить: `W/WindowsPage.kt`, `W/PageViewModel.kt`
- Изменить: `W/WindowsScreens.kt`, `sample/windows/build.gradle.kts`, `WT/WindowsScreensSpec.kt`
- Создать: `WT/page/feature/page/PageFeatureSpec.kt`, `WT/page/router/PageRouterSpec.kt`

Отвечает за диалог (PR 3):
- Создать: `W/dialog/DialogScreen.kt`, `W/dialog/feature/dialog/{DialogFeature,DialogActor}.kt`, `W/dialog/feature/dialog/model/{DialogAction,DialogState}.kt`, `W/dialog/router/{DialogRoute,DialogNavigation,DialogRouter}.kt`, `W/dialog/viewmodel/DialogViewModel.kt`, `W/dialog/view/{DialogView,DialogActions}.kt`, `W/dialog/view/model/DialogViewState.kt`
- Изменить: `W/WindowsScreens.kt`, `W/WindowsHome.kt`, `WT/WindowsScreensSpec.kt`, `WT/WindowsScreensSpecData.kt`
- Создать: `WT/dialog/feature/dialog/DialogFeatureSpec.kt`, `WT/dialog/router/{DialogRouteSpec,DialogRouterSpec}.kt`

Отвечает за восстановление до первого кадра (PR 4):
- Изменить: `S/viewmodel/StrataViewModel.kt` — входы: `restore(handle: SavedStateHandle)`, `connect(router: ROUTER, logger: StrataScreenLogger)`
- Изменить: `S/host/RememberConnectedViewModel.kt`, `strata-screen/src/androidMain/kotlin/io/github/nakulov/strata/screen/host/ActivityConnection.kt`, `strata-screen-test/src/commonMain/kotlin/io/github/nakulov/strata/screen/test/ScreenTestScope.kt` — два вызова вместо одного
- Изменить: `strata-screen/README.md`; порождённые — `strata-screen/api/android/strata-screen.api`, `strata-screen/api/desktop/strata-screen.api`
- Создать: `ST/host/TestProcess.kt` — процесс приложения в тесте
- Изменить: `SC/fixture/view/TestView.kt`, `SC/fixture/view/TestViewTexts.kt`, `ST/host/StrataScreenSpec.kt`, `ST/host/StrataScreenSpecData.kt`, `ST/viewmodel/StrataViewModelSpec.kt`, `ST/viewmodel/StrataViewModelSpecData.kt`, `ST/viewmodel/ViewStateOfSpec.kt`

Отвечает за главный экран (PR 5):
- Создать: `W/main/WindowsScreen.kt`, `W/main/feature/windows/{WindowsFeature,WindowsActor,WindowsReducer}.kt`, `W/main/feature/windows/model/{WindowsAction,WindowsState}.kt`, `W/main/feature/windows/saving/{WindowsSaver,WindowsSaved}.kt`, `W/main/router/{WindowsNavigation,WindowsRouter}.kt`, `W/main/viewmodel/WindowsViewModel.kt`, `W/main/view/{WindowsView,WindowsActions}.kt`, `W/main/view/model/WindowsViewState.kt`
- Удалить: `W/WindowsHome.kt`
- Изменить: `W/WindowsScreens.kt`, `WT/WindowsScreensSpec.kt`
- Создать: `WT/TestProcess.kt`, `WT/main/feature/windows/WindowsFeatureSpec.kt`, `WT/main/feature/windows/saving/WindowsSaverSpec.kt`, `WT/main/router/WindowsRouterSpec.kt`

## Прогресс
- `[x]` — сразу после завершения; ➕ — новая задача (только с согласия пользователя); ⚠️ — проблема или блокер.
- Отклонение от объёма — обнови план. Всё — не молча: сообщай пользователю.
- План синхронен с фактической работой.

## Обзор решения
- Подход и архитектура: из груминга — по пунктам (`plans/journal/groom-168.md`).
- Решения:
  - Номер следующей страницы считает фича — Router только открывает то, что ему сказали.
  - Поле берёт `state.text` один раз и дальше ведёт текст и курсор само — текст, вернувшийся из фичи, отстаёт от быстрого ввода и сбивает курсор.
  - Восстановление — в фабрике ViewModel, запуск фич и `onCreate` — в эффекте: до кадра нужно только состояние.
  - `connect` без `restore` падает с понятным сообщением — иначе фичи молча перестали бы сохраняться.
  - **Изменено при плане:** 5 PR вместо 4 — свои маршруты и тестовые экраны вынесены в PR 1, иначе блок со страницей больше 20 файлов.
  - **Изменено при плане:** действия без загрузки ведёт `PassThroughHandler` вместо `passThrough()` с `errorFunction = { _ -> null }`, как в `CounterActor`. Лямбду `errorFunction` тест не достаёт: замер дал 98,9 % при пороге 100. У обработчика `onError` проверяет своя спека.
  - **Изменено при плане:** у `WindowsRoute` и `DialogRoute` полей нет, поэтому вместо JSON спека сверяет имя в сохранённом дереве; JSON — у `PageRoute`.
  - `TestProcess` есть в двух модулях: тестовые файлы между модулями не видны, а публичный API в `strata-screen-test` ради двух спек лишний. `StateRestorationTester` из Compose на десктопе не реализован (CMP-7992).
- Как вписывается в систему: `app-desktop` меняет импорты и `WindowsRoute.Home` → `WindowsRoute`.
- Обратная совместимость: сохранённый стек читается — имена маршрутов прежние. Сигнатура `connect` меняется: это служебный вызов под `@StrataScreenHostApi`, код экранов его не вызывает.
- Запасной: нет — исправление в `strata-screen` уже проверено опытом.
- Отклонено: `rememberSaveable` для текста — текст хранился бы в двух местах; ключ восстановления в state — обход библиотеки на каждом экране с вводом; публичный `PageRoute` — маршрут открыт только ради тестов; весь `connect` во время отрисовки — Compose может её отбросить; не рисовать View до подключения — пустой кадр при каждом открытии; вся #168 после #167 — страница и диалог ждут без причины; исправление в `dev` до #167 — переносить руками в новый файл; номер страницы считает Router — логика в Router.

## Технические детали
- Структуры данных и изменения: `WindowsState(text)` + `WindowsSaved(text)`; `PageState(number)` и `DialogState(text)` не сохраняются.
- Параметры и форматы: маршруты `windows_home`, `windows_page` (`number`), `windows_dialog`.
- Поток обработки:
  - ввод → поле → `changeText` → `ChangeText` → `state.text` → `WindowsSaver`;
  - «Открыть страницу» → `OpenPage` → News `OpenPage(1)` → `Push(PageRoute(1))`; «Дальше» → News `OpenPage(number + 1)` → `Push`;
  - «Новое окно» → News `OpenWindow(1)` → `opener.open(PageRoute(1))`;
  - «Показать диалог» → News `OpenDialog` → `Push(DialogRoute)`; «Закрыть» → News `Closed` → `Pop()`; Esc и касание вне — навигация, мимо фичи.

## Состав работ
**Шаги реализации** (в этой кодовой базе):
- PR 1: свой маршрут у каждого экрана
  - [x] Задача 1: тесты окон на своём маршруте
  - [x] Задача 2: маршруты главного экрана и страницы
  - [x] Приёмка
- PR 2: страница на StrataScreen
  - [x] Задача 3: обработчик действий без загрузки
  - [x] Задача 4: страница — экран с фичей
  - [ ] Приёмка
- PR 3: диалог на StrataScreen
  - [ ] Задача 5: диалог — экран с фичей
  - [ ] Приёмка
- PR 4: восстановление фич до первого кадра
  - [ ] Задача 6: `restore` отдельно от `connect`
  - [ ] Приёмка
- PR 5: главный экран на StrataScreen
  - [ ] Задача 7: главный экран — экран с фичей
  - [ ] Приёмка

**После завершения** (внешнее, без чекбоксов):
- ручная проверка на десктопе — раздел «После завершения»

## PR 1: свой маршрут у каждого экрана
**Объём:** маршруты по папкам экранов, спеки `app-desktop` без маршрута примера; ≈ 20 файлов

### Задача 1: тесты окон на своём маршруте
- Создать: `DT/WindowTestRoute.kt`, `DT/WindowTestScreen.kt`
- Изменить: `DT/WindowContentSpec.kt`, `DT/WindowContentSpecData.kt`, `DT/OpenWindowsSpec.kt`, `DT/OpenWindowsSpecData.kt`

Рефакторинг тестов: сценарии и проверки прежние.

- [x] 1. Маршрут `DT/WindowTestRoute.kt`:

```kotlin
package io.github.nakulov.strata.sample.app.desktop

import io.github.nakulov.strata.navigation.Route
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** Страница в окне теста: спеки окон проверяют код приложения и от примера «окна» не зависят. */
@Serializable
@SerialName("test_window_page")
data class WindowTestRoute(
    @SerialName("number")
    val number: Int,
) : Route
```

- [x] 2. Экран `DT/WindowTestScreen.kt`:

```kotlin
package io.github.nakulov.strata.sample.app.desktop

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import io.github.nakulov.strata.navigation.command.NavigationCommand
import io.github.nakulov.strata.navigation.host.LocalNavigator

/** Экран [WindowTestRoute]: номер страницы и переход на следующую в том же окне. */
@Composable
fun WindowTestScreen(route: WindowTestRoute) {
    val navigator = LocalNavigator.current
    Column {
        BasicText(text = PAGE_TITLE_PREFIX + route.number)
        BasicText(
            text = PAGE_NEXT,
            modifier = Modifier.clickable {
                navigator.execute(NavigationCommand.Push(route = WindowTestRoute(number = route.number + 1)))
            },
        )
    }
}
```

- [x] 3. Данные `DT/WindowContentSpecData.kt` — файл целиком:

```kotlin
package io.github.nakulov.strata.sample.app.desktop

import io.github.nakulov.strata.navigation.screen.Screens
import io.github.nakulov.strata.navigation.screen.screen

const val PAGE_TITLE_PREFIX = "Страница "
const val PAGE_NEXT = "Дальше"
const val FIRST_PAGE_TITLE = "Страница 1"
const val SECOND_PAGE_TITLE = "Страница 2"

fun makeWindowTestScreens(): Screens {
    return Screens(setOf(screen<WindowTestRoute> { route -> WindowTestScreen(route) }))
}
```

- [x] 4. Спеки:
  - `DT/WindowContentSpec.kt`: удалить импорты `StrataNavigationLogger`, `Screens`, `WindowOpener`, `WindowsRoute`, `createWindowsScreens`; строки `val opener…`, `val pageLogger…`, `val screens…` заменить на `val screens = makeWindowTestScreens()`; `WindowsRoute.Page(number = 1)` → `WindowTestRoute(number = 1)` в двух местах.
  - `DT/OpenWindowsSpec.kt` и `DT/OpenWindowsSpecData.kt`: удалить импорт `WindowsRoute`; `WindowsRoute.Page(number = 1)` → `WindowTestRoute(number = 1)` везде.
- [x] 5. Запустить `./gradlew :sample:app-desktop:check` — `BUILD SUCCESSFUL`
- [x] 6. Коммит — «Тесты окон — на своём маршруте»

### Задача 2: маршруты главного экрана и страницы
- Создать: `W/main/router/WindowsRoute.kt`, `W/page/router/PageRoute.kt`; перенести `WindowOpener.kt`; удалить `W/WindowsRoute.kt`
- Изменить: `W/WindowsScreens.kt`, `W/WindowsHome.kt`, `W/WindowsPage.kt`, `sample/windows/build.gradle.kts`, `D/OpenWindows.kt:5`, `D/navigation/DemoScreens.kt:19`, `DT/DemoAppSpec.kt:14`, `WT/WindowsScreensSpec.kt`
- Создать: `WT/main/router/WindowsRouteSpec.kt`, `WT/page/router/PageRouteSpec.kt`, `WT/page/router/PageRouteSpecData.kt`, `sample/windows/src/desktopTest/resources/windows/page_route.json`

- [x] 1. Тесты маршрутов. `sample/windows/build.gradle.kts` — в зависимости `desktopTest` после `implementation(projects.strataNavigationTest)`:

```kotlin
            implementation(libs.kotestkit.serialization)
            implementation(libs.kotlinx.serialization.json)
```

`WT/main/router/WindowsRouteSpec.kt`:

```kotlin
package io.github.nakulov.strata.sample.windows.main.router

import io.github.nakulov.kotestkit.shouldReturnTest
import io.kotest.core.spec.style.BehaviorSpec
import kotlinx.serialization.serializer

// Маршрут лежит в сохранённом дереве: смена имени сбросила бы стек пользователя.
class WindowsRouteSpec : BehaviorSpec({
    shouldReturnTest(expected = "windows_home") {
        val descriptor = serializer<WindowsRoute>().descriptor
        descriptor.serialName
    }
})
```

`WT/page/router/PageRouteSpec.kt`:

```kotlin
package io.github.nakulov.strata.sample.windows.page.router

import io.github.nakulov.kotestkit.serialization.withJson
import io.github.nakulov.kotestkit.shouldReturnTest
import io.kotest.core.spec.style.BehaviorSpec
import kotlinx.serialization.serializer

// Маршрут лежит в сохранённом дереве: смена имени или поля сбросила бы стек пользователя.
class PageRouteSpec : BehaviorSpec({
    shouldReturnTest(expected = "windows_page") {
        val descriptor = serializer<PageRoute>().descriptor
        descriptor.serialName
    }

    withJson {
        shouldDecodeTest(resource = PAGE_ROUTE_RESOURCE, expected = PageRoute(number = 2))
        shouldEncodeTest(value = PageRoute(number = 2), resource = PAGE_ROUTE_RESOURCE)
    }
})
```

`WT/page/router/PageRouteSpecData.kt`:

```kotlin
package io.github.nakulov.strata.sample.windows.page.router

const val PAGE_ROUTE_RESOURCE = "windows/page_route.json"
```

`sample/windows/src/desktopTest/resources/windows/page_route.json`:

```json
{
  "number": 2
}
```

- [x] 2. Код. `W/main/router/WindowsRoute.kt`:

```kotlin
package io.github.nakulov.strata.sample.windows.main.router

import io.github.nakulov.strata.navigation.Route
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** Маршрут примера «окна»: главный экран, с него открываются диалог, страница и новое окно. */
@Serializable
@SerialName("windows_home")
data object WindowsRoute : Route
```

`W/page/router/PageRoute.kt`:

```kotlin
package io.github.nakulov.strata.sample.windows.page.router

import io.github.nakulov.strata.navigation.Route
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// Страница стека окна; с неё же начинается стек нового окна.
@Serializable
@SerialName("windows_page")
internal data class PageRoute(
    @SerialName("number")
    val number: Int,
) : Route
```

`WindowOpener.kt` — перенести `git mv` в `W/main/router/`, строка `package` → `package io.github.nakulov.strata.sample.windows.main.router`. `W/WindowsRoute.kt` удалить.

`W/WindowsScreens.kt` — файл целиком:

```kotlin
package io.github.nakulov.strata.sample.windows

import io.github.nakulov.strata.navigation.log.StrataNavigationLogger
import io.github.nakulov.strata.navigation.screen.ScreenFactory
import io.github.nakulov.strata.navigation.screen.screen
import io.github.nakulov.strata.sample.windows.main.router.WindowOpener
import io.github.nakulov.strata.sample.windows.main.router.WindowsRoute
import io.github.nakulov.strata.sample.windows.page.router.PageRoute

/**
 * Экраны примера «окна» для `Screens` приложения: пример открывается маршрутом [WindowsRoute]. Новое окно открывает
 * [opener] приложения; страницы пишут очистку своих ViewModel в [logger].
 */
fun createWindowsScreens(opener: WindowOpener, logger: StrataNavigationLogger): Set<ScreenFactory<*>> {
    return setOf(
        screen<WindowsRoute> { _ -> WindowsHome(opener) },
        screen<PageRoute> { route -> WindowsPage(route, logger) },
    )
}
```

- [x] 3. Места использования:
  - `W/WindowsHome.kt`: `WindowsRoute.Page(` → `PageRoute(` в двух местах; после импорта `LocalNavigator` — импорты `io.github.nakulov.strata.sample.windows.main.router.WindowOpener` и `io.github.nakulov.strata.sample.windows.page.router.PageRoute`.
  - `W/WindowsPage.kt`: параметр `route: WindowsRoute.Page` → `route: PageRoute`; `WindowsRoute.Page(number = …)` → `PageRoute(number = …)`; после импорта `StrataNavigationLogger` — импорт `io.github.nakulov.strata.sample.windows.page.router.PageRoute`.
  - `D/OpenWindows.kt:5` и `DT/DemoAppSpec.kt:14`: импорт → `io.github.nakulov.strata.sample.windows.main.router.WindowOpener`.
  - `D/navigation/DemoScreens.kt:19`: импорты `WindowOpener`, `WindowsRoute`, `createWindowsScreens` → в таком порядке:

```kotlin
import io.github.nakulov.strata.sample.windows.createWindowsScreens
import io.github.nakulov.strata.sample.windows.main.router.WindowOpener
import io.github.nakulov.strata.sample.windows.main.router.WindowsRoute
```

  - там же `NavigationCommand.Push(route = WindowsRoute.Home)` → `NavigationCommand.Push(route = WindowsRoute)`.
  - `WT/WindowsScreensSpec.kt`: `WindowsRoute.Home` → `WindowsRoute`; `WindowsRoute.Page(` → `PageRoute(`; после импорта `testNavigationHolder` — импорты `…windows.main.router.WindowOpener`, `…windows.main.router.WindowsRoute`, `…windows.page.router.PageRoute`.
- [x] 4. Запустить `./gradlew :sample:windows:desktopTest --tests "*RouteSpec*"` — `BUILD SUCCESSFUL`
- [x] 5. Запустить `./gradlew :sample:windows:check :sample:app-desktop:check` — `BUILD SUCCESSFUL`
- [x] 6. Коммит — «У главного экрана и страницы окон — свои маршруты»

### Приёмка
- [x] Запустить `./gradlew :sample:windows:check :sample:app-desktop:check` — `BUILD SUCCESSFUL`
- [x] Что даёт этот PR — проверено: общего маршрута на модуль нет, `PageRoute` — `internal`
- [x] Крайние случаи обработаны: имена `windows_home` и `windows_page` прежние — сверяют спеки

## PR 2: страница на StrataScreen
**Объём:** папка `page/`, общий обработчик; ≈ 18 файлов

### Задача 3: обработчик действий без загрузки
- Создать: `W/handler/PassThroughHandler.kt`, `WT/handler/PassThroughHandlerSpec.kt`
- Изменить: `sample/windows/build.gradle.kts` — `strata-core`

- [x] 1. Тест `WT/handler/PassThroughHandlerSpec.kt`:

```kotlin
package io.github.nakulov.strata.sample.windows.handler

import io.github.nakulov.kotestkit.TestOptions
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.strata.core.action.Action
import io.kotest.core.spec.style.BehaviorSpec
import io.mockk.mockk
import kotlinx.coroutines.flow.toList

class PassThroughHandlerSpec : BehaviorSpec({
    val action = mockk<Action>()
    val handler = PassThroughHandler<Action>()

    shouldReturnTest(expected = listOf(action), options = TestOptions(name = "handle отдаёт само действие")) {
        handler.handle(action = action, state = Unit)
            .toList()
    }

    shouldReturnTest(expected = null, options = TestOptions(name = "onError не прячет ошибку")) {
        handler.onError(action = action, error = IllegalStateException(/* message = */ "сбой"))
    }
})
```

- [x] 2. Код. `sample/windows/build.gradle.kts` — в `commonMain` после `api(projects.strataNavigation)`:

```kotlin
            implementation(projects.strataCore)
```

`W/handler/PassThroughHandler.kt`:

```kotlin
package io.github.nakulov.strata.sample.windows.handler

import io.github.nakulov.strata.core.action.Action
import io.github.nakulov.strata.core.actor.Handler
import io.github.nakulov.strata.core.actor.Strategy
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

// Демо без загрузки: Effect — само действие. Один обработчик на все экраны модуля.
internal class PassThroughHandler<A : Action> : Handler<A, Any, A>(strategy = Strategy.Sequential) {

    override fun handle(action: A, state: Any): Flow<A> {
        return flowOf(action)
    }

    // Без загрузки ошибок не ждём: null роняет приложение, а не прячет ошибку.
    override fun onError(action: A, error: Throwable): A? {
        return null
    }
}
```

- [x] 3. Запустить `./gradlew :sample:windows:desktopTest --tests "*PassThroughHandlerSpec*"` — `BUILD SUCCESSFUL`
- [x] 4. Запустить `./gradlew :sample:windows:check` — `BUILD SUCCESSFUL`
- [x] 5. Коммит — «Обработчик действий без загрузки в примере окон»

### Задача 4: страница — экран с фичей
- Создать: файлы `W/page/…` из карты, `WT/page/feature/page/PageFeatureSpec.kt`, `WT/page/router/PageRouterSpec.kt`
- Изменить: `W/WindowsScreens.kt`, `sample/windows/build.gradle.kts`, `WT/WindowsScreensSpec.kt`
- Удалить: `W/WindowsPage.kt`, `W/PageViewModel.kt`

Одной задачей: экран без регистрации не покрыт тестами, `check` упал бы на пороге 100.

- [x] 1. Тесты. `sample/windows/build.gradle.kts`: в `commonMain` после `strataCore` — `implementation(projects.strataScreen)`; в `desktopTest` перед `strataNavigationTest` — `implementation(projects.strataCoreTest)`, перед `kotlinx.serialization.json` — `implementation(libs.kotlinx.coroutines.test)`.

`WT/page/feature/page/PageFeatureSpec.kt`:

```kotlin
package io.github.nakulov.strata.sample.windows.page.feature.page

import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.strata.core.accept
import io.github.nakulov.strata.core.test.test
import io.github.nakulov.strata.sample.windows.page.feature.page.model.PageAction
import io.github.nakulov.strata.sample.windows.page.feature.page.model.PageState
import io.github.nakulov.strata.sample.windows.page.router.PageNavigation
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
class PageFeatureSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    val newsConsumer = mockk<(List<PageNavigation>) -> Unit> {
        justRun { this@mockk(any()) }
    }
    val feature = PageFeature(number = 2)

    given(name = "открыта следующая страница") {
        `when` {
            runTest {
                feature.test(this) { news ->
                    accept(PageAction.OpenNext)
                    advanceUntilIdle()
                    newsConsumer(news)
                }
            }
            then {
                verifySequence { newsConsumer(listOf(PageNavigation.OpenPage(number = 3))) }
                feature.state
                    .value shouldBe PageState(number = 2)
            }
        }
    }
})
```

`WT/page/router/PageRouterSpec.kt`:

```kotlin
package io.github.nakulov.strata.sample.windows.page.router

import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.strata.navigation.command.NavigationCommand
import io.github.nakulov.strata.navigation.test.RecordingNavigator
import io.github.nakulov.strata.screen.log.StrataScreenLogger
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.kotest.matchers.shouldBe
import io.mockk.mockk

class PageRouterSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    // Мок без заглушек: предупреждение экрана роняет тест.
    val logger = mockk<StrataScreenLogger>()
    val navigator = RecordingNavigator()
    val router = PageRouter(navigator, logger)

    given(name = "открыта страница") {
        `when` {
            router.onNavigation(PageNavigation.OpenPage(number = 3))
            then {
                navigator.commands shouldBe listOf(NavigationCommand.Push(route = PageRoute(number = 3)))
            }
        }
    }
})
```

`WT/WindowsScreensSpec.kt` — начало класса; сценарии и проверки не меняются. Импорты: `kotlinx.coroutines.Dispatchers`, `kotlinx.coroutines.ExperimentalCoroutinesApi`, `kotlinx.coroutines.test.UnconfinedTestDispatcher`, `kotlinx.coroutines.test.resetMain`, `kotlinx.coroutines.test.setMain`.

```kotlin
@OptIn(ExperimentalTestApi::class, ExperimentalCoroutinesApi::class)
class WindowsScreensSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    // Main нужен StrataView и viewModelScope; на десктопе его нет — подмена до теста, как в CounterScreenSpec.
    Dispatchers.setMain(UnconfinedTestDispatcher())
    afterSpec { Dispatchers.resetMain() }
```

- [x] 2. Фича. `W/page/feature/page/model/PageAction.kt`:

```kotlin
package io.github.nakulov.strata.sample.windows.page.feature.page.model

import io.github.nakulov.strata.core.action.Action
import io.github.nakulov.strata.core.action.Wish

internal sealed interface PageAction : Action {

    data object OpenNext : PageAction, Wish
}
```

`W/page/feature/page/model/PageState.kt`:

```kotlin
package io.github.nakulov.strata.sample.windows.page.feature.page.model

// Не сохраняется: номер приходит из маршрута, а маршрут лежит в сохранённом дереве.
internal data class PageState(
    val number: Int,
)
```

`W/page/feature/page/PageActor.kt`:

```kotlin
package io.github.nakulov.strata.sample.windows.page.feature.page

import io.github.nakulov.strata.core.actor.Actor
import io.github.nakulov.strata.sample.windows.handler.PassThroughHandler
import io.github.nakulov.strata.sample.windows.page.feature.page.model.PageAction
import io.github.nakulov.strata.sample.windows.page.feature.page.model.PageState

internal class PageActor : Actor<PageAction, PageState, PageAction>() {

    init {
        handle(PassThroughHandler<PageAction.OpenNext>())
    }
}
```

`W/page/feature/page/PageFeature.kt`:

```kotlin
package io.github.nakulov.strata.sample.windows.page.feature.page

import io.github.nakulov.strata.core.Feature
import io.github.nakulov.strata.core.processor.Reaction
import io.github.nakulov.strata.sample.windows.page.feature.page.model.PageAction
import io.github.nakulov.strata.sample.windows.page.feature.page.model.PageState
import io.github.nakulov.strata.sample.windows.page.router.PageNavigation

// Номер следующей страницы считает фича: Router только открывает то, что ему сказали.
internal class PageFeature(
    number: Int,
) : Feature<PageAction, PageState, PageAction, PageNavigation>(
    initialState = PageState(number = number),
    actor = PageActor(),
    reducer = { state, _ -> state },
    postProcessor = { state, effect ->
        when (effect) {
            is PageAction.OpenNext -> listOf(Reaction.Out(news = PageNavigation.OpenPage(number = state.number + 1)))
        }
    },
)
```

- [x] 3. Навигация и View. `W/page/router/PageNavigation.kt`:

```kotlin
package io.github.nakulov.strata.sample.windows.page.router

import io.github.nakulov.strata.screen.news.NavigationNews

internal sealed interface PageNavigation : NavigationNews {

    data class OpenPage(
        val number: Int,
    ) : PageNavigation
}
```

`W/page/router/PageRouter.kt`:

```kotlin
package io.github.nakulov.strata.sample.windows.page.router

import io.github.nakulov.strata.navigation.command.NavigationCommand
import io.github.nakulov.strata.navigation.holder.Navigator
import io.github.nakulov.strata.sample.windows.page.view.PageActions
import io.github.nakulov.strata.screen.log.StrataScreenLogger
import io.github.nakulov.strata.screen.news.Router

// Router страницы: следующая страница — в том же окне.
internal class PageRouter(
    private val navigator: Navigator,
    logger: StrataScreenLogger,
) : Router<PageNavigation, PageActions>(
    navigationClass = PageNavigation::class,
    logger = logger,
) {

    override fun onNavigation(news: PageNavigation) {
        when (news) {
            is PageNavigation.OpenPage -> openPage(news.number)
        }
    }

    private fun openPage(number: Int) {
        navigator.execute(NavigationCommand.Push(route = PageRoute(number = number)))
    }
}
```

`W/page/view/PageActions.kt`:

```kotlin
package io.github.nakulov.strata.sample.windows.page.view

import io.github.nakulov.strata.screen.view.ViewActions

internal interface PageActions : ViewActions {

    fun openNext()
}
```

`W/page/view/model/PageViewState.kt`:

```kotlin
package io.github.nakulov.strata.sample.windows.page.view.model

import io.github.nakulov.strata.screen.view.ViewState

internal data class PageViewState(
    val number: Int,
) : ViewState
```

`W/page/view/PageView.kt`:

```kotlin
package io.github.nakulov.strata.sample.windows.page.view

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import io.github.nakulov.strata.sample.windows.page.view.model.PageViewState
import io.github.nakulov.strata.screen.news.NoEvents
import io.github.nakulov.strata.screen.view.StrataView

private const val SCREEN_PADDING = 16
private const val PAGE_PREFIX = "Страница "
private const val NEXT = "Дальше"

internal class PageView : StrataView<PageViewState, NoEvents, PageActions>() {

    @Composable
    override fun Content(state: PageViewState, actions: PageActions) {
        Column(
            modifier = Modifier.background(Color.White)
                .padding(all = SCREEN_PADDING.dp),
        ) {
            BasicText(text = PAGE_PREFIX + state.number)
            BasicText(text = NEXT, modifier = Modifier.clickable { actions.openNext() })
        }
    }
}
```

- [x] 4. Сборка экрана. `W/page/viewmodel/PageViewModel.kt`:

```kotlin
package io.github.nakulov.strata.sample.windows.page.viewmodel

import io.github.nakulov.strata.core.accept
import io.github.nakulov.strata.navigation.log.StrataNavigationLogger
import io.github.nakulov.strata.sample.windows.page.feature.page.PageFeature
import io.github.nakulov.strata.sample.windows.page.feature.page.model.PageAction
import io.github.nakulov.strata.sample.windows.page.router.PageRouter
import io.github.nakulov.strata.sample.windows.page.view.PageActions
import io.github.nakulov.strata.sample.windows.page.view.model.PageViewState
import io.github.nakulov.strata.screen.news.NoEvents
import io.github.nakulov.strata.screen.viewmodel.StrataViewModel
import io.github.nakulov.strata.screen.viewmodel.viewStateOf
import kotlinx.coroutines.flow.StateFlow

private const val CLEARED_PREFIX = "Очищена ViewModel страницы "

// Очистка видна в логе: по ней вручную проверяется, что закрытое окно освобождает ViewModel своих экранов.
internal class PageViewModel(
    private val number: Int,
    private val feature: PageFeature,
    private val logger: StrataNavigationLogger,
) : StrataViewModel<PageViewState, NoEvents, PageActions, PageRouter>(
    features = listOf(feature),
    eventClass = NoEvents::class,
),
    PageActions {

    override val viewState: StateFlow<PageViewState> = viewStateOf(feature) { state ->
        PageViewState(number = state.number)
    }

    override val actions: PageActions
        get() = this

    override fun openNext() {
        feature.accept(PageAction.OpenNext)
    }

    override fun onCleared() {
        logger.warn(CLEARED_PREFIX + number)
    }
}
```

`W/page/PageScreen.kt`:

```kotlin
package io.github.nakulov.strata.sample.windows.page

import io.github.nakulov.strata.navigation.holder.Navigator
import io.github.nakulov.strata.navigation.log.StrataNavigationLogger
import io.github.nakulov.strata.sample.windows.page.feature.page.PageFeature
import io.github.nakulov.strata.sample.windows.page.router.PageRoute
import io.github.nakulov.strata.sample.windows.page.router.PageRouter
import io.github.nakulov.strata.sample.windows.page.view.PageActions
import io.github.nakulov.strata.sample.windows.page.view.PageView
import io.github.nakulov.strata.sample.windows.page.view.model.PageViewState
import io.github.nakulov.strata.sample.windows.page.viewmodel.PageViewModel
import io.github.nakulov.strata.screen.host.StrataScreen
import io.github.nakulov.strata.screen.log.StrataScreenLogger
import io.github.nakulov.strata.screen.news.NoEvents
import io.github.nakulov.strata.screen.view.StrataView

// pageLogger — лог приложения для очистки страниц; logger в createRouter — лог библиотеки.
internal class PageScreen(
    private val route: PageRoute,
    private val pageLogger: StrataNavigationLogger,
) : StrataScreen<PageViewState, NoEvents, PageActions, PageRouter, PageViewModel>(
    viewModelClass = PageViewModel::class,
) {

    override val view: StrataView<PageViewState, NoEvents, PageActions> = PageView()

    override fun createViewModel(): PageViewModel {
        return PageViewModel(
            number = route.number,
            feature = PageFeature(route.number),
            logger = pageLogger,
        )
    }

    override fun createRouter(navigator: Navigator, logger: StrataScreenLogger): PageRouter {
        return PageRouter(navigator, logger)
    }
}
```

`W/WindowsScreens.kt` — импорты `androidx.compose.runtime.remember`, `io.github.nakulov.strata.sample.windows.page.PageScreen`; регистрация страницы:

```kotlin
        screen<PageRoute> { route ->
            val pageScreen = remember { PageScreen(route, logger) }
            pageScreen.Content()
        },
```

Удалить `W/WindowsPage.kt` и `W/PageViewModel.kt`.

- [x] 5. Запустить `./gradlew :sample:windows:check` — `BUILD SUCCESSFUL`
- [x] 6. Коммит — «Страница окна — экран Strata с фичей»

### Приёмка
- [ ] Запустить `./gradlew :sample:windows:check :sample:app-desktop:check` — `BUILD SUCCESSFUL`
- [ ] Что даёт этот PR — проверено: сценарии «страница и следующая страница» и «страница закрыта «назад»» зелёные без правок в их шагах
- [ ] Крайние случаи обработаны: очистка страницы пишется в лог приложения

## PR 3: диалог на StrataScreen
**Объём:** папка `dialog/`; ≈ 19 файлов

### Задача 5: диалог — экран с фичей
- Создать: файлы `W/dialog/…` из карты и их спеки
- Изменить: `W/WindowsScreens.kt`, `W/WindowsHome.kt`, `WT/WindowsScreensSpec.kt`, `WT/WindowsScreensSpecData.kt`

Одной задачей — причина та же, что в задаче 4. До PR 5 `WindowsHome` открывает диалог через `Navigator`.

- [ ] 1. Тесты. `WT/dialog/feature/dialog/DialogFeatureSpec.kt`:

```kotlin
package io.github.nakulov.strata.sample.windows.dialog.feature.dialog

import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.strata.core.accept
import io.github.nakulov.strata.core.test.test
import io.github.nakulov.strata.sample.windows.dialog.feature.dialog.model.DialogAction
import io.github.nakulov.strata.sample.windows.dialog.router.DialogNavigation
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.mockk.justRun
import io.mockk.mockk
import io.mockk.verifySequence
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest

@OptIn(ExperimentalCoroutinesApi::class)
class DialogFeatureSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    val newsConsumer = mockk<(List<DialogNavigation>) -> Unit> {
        justRun { this@mockk(any()) }
    }
    val feature = DialogFeature()

    given(name = "диалог закрыт кнопкой") {
        `when` {
            runTest {
                feature.test(this) { news ->
                    accept(DialogAction.Close)
                    advanceUntilIdle()
                    newsConsumer(news)
                }
            }
            then {
                verifySequence { newsConsumer(listOf(DialogNavigation.Closed)) }
            }
        }
    }
})
```

`WT/dialog/router/DialogRouterSpec.kt`:

```kotlin
package io.github.nakulov.strata.sample.windows.dialog.router

import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.strata.navigation.command.NavigationCommand
import io.github.nakulov.strata.navigation.test.RecordingNavigator
import io.github.nakulov.strata.screen.log.StrataScreenLogger
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.kotest.matchers.shouldBe
import io.mockk.mockk

class DialogRouterSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    // Мок без заглушек: предупреждение экрана роняет тест.
    val logger = mockk<StrataScreenLogger>()
    val navigator = RecordingNavigator()
    val router = DialogRouter(navigator, logger)

    given(name = "диалог закрыт") {
        `when` {
            router.onNavigation(DialogNavigation.Closed)
            then {
                navigator.commands shouldBe listOf(NavigationCommand.Pop())
            }
        }
    }
})
```

`WT/dialog/router/DialogRouteSpec.kt`:

```kotlin
package io.github.nakulov.strata.sample.windows.dialog.router

import io.github.nakulov.kotestkit.shouldReturnTest
import io.kotest.core.spec.style.BehaviorSpec
import kotlinx.serialization.serializer

// Маршрут лежит в сохранённом дереве: смена имени сбросила бы стек пользователя.
class DialogRouteSpec : BehaviorSpec({
    shouldReturnTest(expected = "windows_dialog") {
        val descriptor = serializer<DialogRoute>().descriptor
        descriptor.serialName
    }
})
```

`WT/WindowsScreensSpecData.kt` — после `DIALOG_TEXT`:

```kotlin
const val CLOSE_TEXT = "Закрыть"
```

`WT/WindowsScreensSpec.kt` — перед сценарием «текст в поле ввода»:

```kotlin
    given(name = "диалог закрыт кнопкой") {
        `when` {
            runComposeUiTest {
                setContent { StrataNavHost(holder) }
                onNodeWithText(SHOW_DIALOG_TEXT).performClick()
                onNodeWithText(CLOSE_TEXT).performClick()
                waitForIdle()
                then {
                    onNodeWithText(DIALOG_TEXT).assertDoesNotExist()
                    onNodeWithText(SHOW_DIALOG_TEXT).assertExists()
                }
            }
        }
    }
```

- [ ] 2. Фича. `W/dialog/feature/dialog/model/DialogAction.kt`:

```kotlin
package io.github.nakulov.strata.sample.windows.dialog.feature.dialog.model

import io.github.nakulov.strata.core.action.Action
import io.github.nakulov.strata.core.action.Wish

internal sealed interface DialogAction : Action {

    data object Close : DialogAction, Wish
}
```

`W/dialog/feature/dialog/model/DialogState.kt`:

```kotlin
package io.github.nakulov.strata.sample.windows.dialog.feature.dialog.model

// Не сохраняется: текст задан фичей и не меняется.
internal data class DialogState(
    val text: String,
)
```

`W/dialog/feature/dialog/DialogActor.kt`:

```kotlin
package io.github.nakulov.strata.sample.windows.dialog.feature.dialog

import io.github.nakulov.strata.core.actor.Actor
import io.github.nakulov.strata.sample.windows.dialog.feature.dialog.model.DialogAction
import io.github.nakulov.strata.sample.windows.dialog.feature.dialog.model.DialogState
import io.github.nakulov.strata.sample.windows.handler.PassThroughHandler

internal class DialogActor : Actor<DialogAction, DialogState, DialogAction>() {

    init {
        handle(PassThroughHandler<DialogAction.Close>())
    }
}
```

`W/dialog/feature/dialog/DialogFeature.kt`:

```kotlin
package io.github.nakulov.strata.sample.windows.dialog.feature.dialog

import io.github.nakulov.strata.core.Feature
import io.github.nakulov.strata.core.processor.Reaction
import io.github.nakulov.strata.sample.windows.dialog.feature.dialog.model.DialogAction
import io.github.nakulov.strata.sample.windows.dialog.feature.dialog.model.DialogState
import io.github.nakulov.strata.sample.windows.dialog.router.DialogNavigation

private const val INITIAL_TEXT = "Esc закрывает только диалог"

// Фича диалога: закрытие кнопкой — News в Router. Esc и касание вне диалога закрывает навигация, мимо фичи.
internal class DialogFeature :
    Feature<DialogAction, DialogState, DialogAction, DialogNavigation>(
        initialState = DialogState(text = INITIAL_TEXT),
        actor = DialogActor(),
        reducer = { state, _ -> state },
        postProcessor = { _, effect ->
            when (effect) {
                is DialogAction.Close -> listOf(Reaction.Out(news = DialogNavigation.Closed))
            }
        },
    )
```

- [ ] 3. Навигация и View. `W/dialog/router/DialogRoute.kt`:

```kotlin
package io.github.nakulov.strata.sample.windows.dialog.router

import io.github.nakulov.strata.navigation.Route
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
@SerialName("windows_dialog")
internal data object DialogRoute : Route
```

`W/dialog/router/DialogNavigation.kt`:

```kotlin
package io.github.nakulov.strata.sample.windows.dialog.router

import io.github.nakulov.strata.screen.news.NavigationNews

internal sealed interface DialogNavigation : NavigationNews {

    data object Closed : DialogNavigation
}
```

`W/dialog/router/DialogRouter.kt`:

```kotlin
package io.github.nakulov.strata.sample.windows.dialog.router

import io.github.nakulov.strata.navigation.command.NavigationCommand
import io.github.nakulov.strata.navigation.holder.Navigator
import io.github.nakulov.strata.sample.windows.dialog.view.DialogActions
import io.github.nakulov.strata.screen.log.StrataScreenLogger
import io.github.nakulov.strata.screen.news.Router

// Router диалога: снимает свою запись стека, результата у диалога нет.
internal class DialogRouter(
    private val navigator: Navigator,
    logger: StrataScreenLogger,
) : Router<DialogNavigation, DialogActions>(
    navigationClass = DialogNavigation::class,
    logger = logger,
) {

    override fun onNavigation(news: DialogNavigation) {
        when (news) {
            is DialogNavigation.Closed -> navigator.execute(NavigationCommand.Pop())
        }
    }
}
```

`W/dialog/view/DialogActions.kt`:

```kotlin
package io.github.nakulov.strata.sample.windows.dialog.view

import io.github.nakulov.strata.screen.view.ViewActions

internal interface DialogActions : ViewActions {

    fun close()
}
```

`W/dialog/view/model/DialogViewState.kt`:

```kotlin
package io.github.nakulov.strata.sample.windows.dialog.view.model

import io.github.nakulov.strata.screen.view.ViewState

internal data class DialogViewState(
    val text: String,
) : ViewState
```

`W/dialog/view/DialogView.kt`:

```kotlin
package io.github.nakulov.strata.sample.windows.dialog.view

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import io.github.nakulov.strata.sample.windows.dialog.view.model.DialogViewState
import io.github.nakulov.strata.screen.news.NoEvents
import io.github.nakulov.strata.screen.view.StrataView

private const val SCREEN_PADDING = 16
private const val CLOSE = "Закрыть"

// Фон свой: DialogPresentation показывает содержимое без подложки.
internal class DialogView : StrataView<DialogViewState, NoEvents, DialogActions>() {

    @Composable
    override fun Content(state: DialogViewState, actions: DialogActions) {
        Column(
            modifier = Modifier.background(Color.White)
                .padding(all = SCREEN_PADDING.dp),
        ) {
            BasicText(text = state.text)
            BasicText(text = CLOSE, modifier = Modifier.clickable { actions.close() })
        }
    }
}
```

- [ ] 4. Сборка экрана. `W/dialog/viewmodel/DialogViewModel.kt`:

```kotlin
package io.github.nakulov.strata.sample.windows.dialog.viewmodel

import io.github.nakulov.strata.core.accept
import io.github.nakulov.strata.sample.windows.dialog.feature.dialog.DialogFeature
import io.github.nakulov.strata.sample.windows.dialog.feature.dialog.model.DialogAction
import io.github.nakulov.strata.sample.windows.dialog.router.DialogRouter
import io.github.nakulov.strata.sample.windows.dialog.view.DialogActions
import io.github.nakulov.strata.sample.windows.dialog.view.model.DialogViewState
import io.github.nakulov.strata.screen.news.NoEvents
import io.github.nakulov.strata.screen.viewmodel.StrataViewModel
import io.github.nakulov.strata.screen.viewmodel.viewStateOf
import kotlinx.coroutines.flow.StateFlow

internal class DialogViewModel(
    private val feature: DialogFeature,
) : StrataViewModel<DialogViewState, NoEvents, DialogActions, DialogRouter>(
    features = listOf(feature),
    eventClass = NoEvents::class,
),
    DialogActions {

    override val viewState: StateFlow<DialogViewState> = viewStateOf(feature) { state ->
        DialogViewState(text = state.text)
    }

    override val actions: DialogActions
        get() = this

    override fun close() {
        feature.accept(DialogAction.Close)
    }
}
```

`W/dialog/DialogScreen.kt`:

```kotlin
package io.github.nakulov.strata.sample.windows.dialog

import io.github.nakulov.strata.navigation.holder.Navigator
import io.github.nakulov.strata.sample.windows.dialog.feature.dialog.DialogFeature
import io.github.nakulov.strata.sample.windows.dialog.router.DialogRouter
import io.github.nakulov.strata.sample.windows.dialog.view.DialogActions
import io.github.nakulov.strata.sample.windows.dialog.view.DialogView
import io.github.nakulov.strata.sample.windows.dialog.view.model.DialogViewState
import io.github.nakulov.strata.sample.windows.dialog.viewmodel.DialogViewModel
import io.github.nakulov.strata.screen.host.StrataScreen
import io.github.nakulov.strata.screen.log.StrataScreenLogger
import io.github.nakulov.strata.screen.news.NoEvents
import io.github.nakulov.strata.screen.view.StrataView

internal class DialogScreen :
    StrataScreen<DialogViewState, NoEvents, DialogActions, DialogRouter, DialogViewModel>(
        viewModelClass = DialogViewModel::class,
    ) {

    override val view: StrataView<DialogViewState, NoEvents, DialogActions> = DialogView()

    override fun createViewModel(): DialogViewModel {
        return DialogViewModel(DialogFeature())
    }

    override fun createRouter(navigator: Navigator, logger: StrataScreenLogger): DialogRouter {
        return DialogRouter(navigator, logger)
    }
}
```

`W/WindowsScreens.kt` — импорты `io.github.nakulov.strata.navigation.screen.DialogPresentation`, `io.github.nakulov.strata.sample.windows.dialog.DialogScreen`, `io.github.nakulov.strata.sample.windows.dialog.router.DialogRoute`; после страницы:

```kotlin
        screen<DialogRoute>(presentation = DialogPresentation()) { _ ->
            val dialogScreen = remember { DialogScreen() }
            dialogScreen.Content()
        },
```

`W/WindowsHome.kt`: удалить `isDialogShown`, блок `if (isDialogShown) { … }`, константу `DIALOG_TEXT`, импорты `remember` и `Dialog`; добавить импорт `io.github.nakulov.strata.sample.windows.dialog.router.DialogRoute`. Комментарий и кнопка:

```kotlin
// Главный экран примера: поле ввода и диалог — для ручной проверки Esc; страница в этом окне и новое окно со своим
// стеком.
```

```kotlin
        BasicText(
            text = SHOW_DIALOG,
            modifier = Modifier.clickable { navigator.execute(NavigationCommand.Push(route = DialogRoute)) },
        )
```

- [ ] 5. Запустить `./gradlew :sample:windows:check` — `BUILD SUCCESSFUL`
- [ ] 6. Коммит — «Диалог примера окон — экран Strata с фичей»

### Приёмка
- [ ] Запустить `./gradlew :sample:windows:check :sample:app-desktop:check` — `BUILD SUCCESSFUL`
- [ ] Что даёт этот PR — проверено: обычного Compose `Dialog` в `sample/windows` нет
- [ ] Крайние случаи обработаны: касание вне диалога закрывает только диалог — прежний сценарий зелёный

## PR 4: восстановление фич до первого кадра
**Объём:** `strata-screen` и `strata-screen-test`; ≈ 15 файлов

### Задача 6: `restore` отдельно от `connect`
- Изменить: `S/viewmodel/StrataViewModel.kt`, `S/host/RememberConnectedViewModel.kt`, `strata-screen/src/androidMain/kotlin/io/github/nakulov/strata/screen/host/ActivityConnection.kt`, `strata-screen-test/src/commonMain/kotlin/io/github/nakulov/strata/screen/test/ScreenTestScope.kt`, `strata-screen/README.md`, дампы `strata-screen/api/`
- Создать: `ST/host/TestProcess.kt`
- Изменить тесты: `SC/fixture/view/TestView.kt`, `SC/fixture/view/TestViewTexts.kt`, `ST/host/StrataScreenSpec.kt`, `ST/host/StrataScreenSpecData.kt`, `ST/viewmodel/StrataViewModelSpec.kt`, `ST/viewmodel/StrataViewModelSpecData.kt`, `ST/viewmodel/ViewStateOfSpec.kt`

До начала: `git ls-files strata-screen/src/commonMain/kotlin/io/github/nakulov/strata/screen/host/RememberConnectedViewModel.kt` печатает путь. Вывод пустой — #167 ещё нет в ветке: остановись и спроси пользователя, самому `dev` не вливать.

- [ ] 1. Падающий тест. `ST/host/TestProcess.kt`:

```kotlin
package io.github.nakulov.strata.screen.host

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.saveable.LocalSaveableStateRegistry
import androidx.compose.runtime.saveable.SaveableStateRegistry
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner

// Исключение KT-TEST-6: процесс приложения в тесте — своё хранилище ViewModel и сохранённое состояние. Перезапуск
// отдаёт новому процессу только сохранённое, как система после убийства процесса. StateRestorationTester из Compose
// на десктопе не реализован (CMP-7992).
class TestProcess(
    saved: Map<String, List<Any?>>,
) : ViewModelStoreOwner {

    override val viewModelStore: ViewModelStore = ViewModelStore()

    private val registry = SaveableStateRegistry(restoredValues = saved, canBeSaved = { _ -> true })

    @Composable
    fun Content(content: @Composable () -> Unit) {
        CompositionLocalProvider(
            LocalViewModelStoreOwner provides this,
            LocalSaveableStateRegistry provides registry,
        ) {
            content()
        }
    }

    fun restart(): TestProcess {
        return TestProcess(saved = registry.performSave())
    }
}
```

`SC/fixture/view/TestViewTexts.kt` — после `SCREEN_COUNT_PREFIX`:

```kotlin
const val SCREEN_FIRST_COUNT_PREFIX = "Первый кадр: "
```

`SC/fixture/view/TestView.kt` — импорт `androidx.compose.runtime.remember`; начало `Content`:

```kotlin
        // Как поле ввода: значение берётся из состояния один раз, в первом кадре.
        val firstCount = remember { state.count }
        Column {
            BasicText(text = SCREEN_FIRST_COUNT_PREFIX + firstCount)
            BasicText(text = SCREEN_COUNT_PREFIX + state.count)
```

`ST/host/StrataScreenSpecData.kt` — импорт `androidx.compose.runtime.State`; константы рядом с `SCREEN_INITIAL_COUNT` и `SCREEN_INITIAL_TEXT`, функции — после `makeTestScreen` и `makeTestHolder`:

```kotlin
const val SCREEN_SAVED_COUNT = 7
const val SCREEN_SAVED_TEXT = "Счёт: 7"
const val SCREEN_FIRST_SAVED_TEXT = "Первый кадр: 7"

fun makeSavedTestScreen(events: ScreenTestEvents): TestScreen {
    return TestScreen(
        events = events,
        initialCount = SCREEN_SAVED_COUNT,
        newsOnHidden = null,
    )
}

// Экран — из State: после «убийства процесса» запись та же, а экран создаётся заново.
fun makeProcessTestHolder(homeScreen: State<TestScreen>, navigationLogger: StrataNavigationLogger): NavigationHolder {
    return testNavigationHolder(
        makeScreens {
            homeScreen.value
                .Content()
        },
        ScreenTestRoute.Home,
        navigationLogger,
    )
}
```

`ST/host/StrataScreenSpec.kt` — после сценария «экран открыт и снят»:

```kotlin
    given(name = "первый кадр после убийства процесса") {
        val homeScreen = mutableStateOf(makeSavedTestScreen(events))
        val holder = makeProcessTestHolder(homeScreen, navigationLogger)
        val firstProcess = TestProcess(saved = emptyMap())
        val process = mutableStateOf<TestProcess?>(firstProcess)
        `when` {
            runComposeUiTest {
                setContent {
                    process.value
                        ?.Content {
                            TestHost(
                                holder = holder,
                                logger = logger,
                                isShown = true,
                            )
                        }
                }
                waitForIdle()
                val secondProcess = firstProcess.restart()
                // Пауза между процессами: без неё Compose оставил бы состояние первого.
                process.value = null
                waitForIdle()
                homeScreen.value = makeTestScreen(events)
                process.value = secondProcess
                waitForIdle()
                then {
                    onNodeWithText(SCREEN_SAVED_TEXT).assertExists()
                    onNodeWithText(SCREEN_FIRST_SAVED_TEXT).assertExists()
                }
            }
        }
    }
```

- [ ] 2. Запустить `./gradlew :strata-screen:desktopTest --tests "*StrataScreenSpec*"` — падает: `AssertionError` в сценарии «первый кадр после убийства процесса» на строке с `SCREEN_FIRST_SAVED_TEXT`; строка с `SCREEN_SAVED_TEXT` проходит
- [ ] 3. Остальные спеки — под новую сигнатуру; до кода шага 4 они не компилируются, отдельно не запускать:
  - `ST/viewmodel/StrataViewModelSpecData.kt` — после `VIEW_MODEL_FOREIGN_COUNT`: `const val VIEW_MODEL_NOT_RESTORED = "TestViewModel: connect до restore"`.
  - `ST/viewmodel/StrataViewModelSpec.kt` — импорт `io.github.nakulov.strata.screen.fixture.viewmodel.TestViewState`. Каждый вызов `<vm>.connect(handle = SavedStateHandle(), router = <router>, logger = logger)` → две строки: `<vm>.restore(SavedStateHandle())` и `<vm>.connect(<router>, logger)`. Исключения: второй `connect` сценария с `nextNavigator` — только `viewModel.connect(TestRouter(nextNavigator, logger), logger)`; сценарий восстановления — ниже.
  - `ST/viewmodel/ViewStateOfSpec.kt:89` — та же замена.
  - Сценарий восстановления: вместо `source.connect(…)` — `source.restore(sourceHandle)`; конец сценария и новый случай после него:

```kotlin
            viewModel.restore(restoredHandle)
            val restoredState = viewModel.viewState
                .value
            viewModel.connect(router, logger)
            then {
                // Состояние View восстановлено до подключения: его видит первый кадр.
                restoredState shouldBe TestViewState(count = VIEW_MODEL_SAVED_COUNT)
                verifySequence { events.onCreate(count = VIEW_MODEL_SAVED_COUNT) }
            }
        }
    }
    shouldThrowWithMessageTest<IllegalStateException>(message = VIEW_MODEL_NOT_RESTORED) {
        viewModel.connect(router, logger)
    }
```

- [ ] 4. Код. `S/viewmodel/StrataViewModel.kt` — поле перед `isConnected` и два метода вместо прежнего `connect`:

```kotlin
    private var isRestored = false
```

```kotlin
    /**
     * Восстанавливает фичи после убийства процесса и дальше сохраняет их в [handle]. Вызывается до первой отрисовки,
     * чтобы View сразу получила восстановленное состояние. Повторный вызов, например после поворота, ничего не делает.
     *
     * @param handle хранилище, из которого восстанавливаются и в которое сохраняются фичи
     */
    @StrataScreenHostApi
    public fun restore(handle: SavedStateHandle) {
        if (isRestored) return
        isRestored = true
        val storage = FeatureStorage(handle)
        storage.restore(features)
        storage.register(features)
    }

    /**
     * Подключает экран. Первый вызов запускает фичи, затем вызывает [onCreate]. Повторный, например после поворота,
     * только заменяет Router.
     *
     * @param router Router, который теперь получает [NavigationNews]
     * @param logger лог экрана; действует лог первого подключения
     * @throws IllegalStateException если фичи ещё не восстановлены через [restore]
     */
    @StrataScreenHostApi
    public fun connect(router: ROUTER, logger: StrataScreenLogger) {
        check(isRestored) { "${this::class.simpleName}: connect до restore" }
        this.router = router
        if (isConnected) return
        isConnected = true
        this.logger = logger
        features.forEach { feature -> start(feature) }
        onCreate()
    }
```

KDoc класса, раздел «Как работает», первый абзац:

```kotlin
 * Фичи из [features] восстанавливаются после убийства процесса до первой отрисовки. При первом подключении экрана они
 * запускаются в `viewModelScope`, затем вызывается [onCreate]. [NavigationNews] уходят в Router, [ViewNews] — во View,
 * [FeatureNews] — в [onNews]. Дальше [onVisible] и [onHidden] вызываются при каждом показе и скрытии экрана.
```

`S/host/RememberConnectedViewModel.kt` — начало `rememberConnectedViewModel`:

```kotlin
    val storage = viewModel { SavedStateHolder(createSavedStateHandle()) }
    // Восстановление — в фабрике, а не в эффекте подключения: View читает состояние уже в первом кадре.
    val factory = remember {
        viewModelFactory {
            addInitializer(viewModelClass) {
                val createdViewModel = viewModelSupplier()
                createdViewModel.restore(storage.handle)
                createdViewModel
            }
        }
    }
    val screenViewModel = viewModel(modelClass = viewModelClass, factory = factory)
```

Там же в `rememberConnectedRouter` удалить строку `val storage = …`; вызов в `DisposableEffect`:

```kotlin
        screenViewModel.connect(router, logger)
```

`ActivityConnection.kt` — вместо `viewModel.connect(port.getSavedStateHandle(), router, logger)`:

```kotlin
        viewModel.restore(port.getSavedStateHandle())
        viewModel.connect(router, logger)
```

`ScreenTestScope.kt` — `create()`:

```kotlin
    /**
     * Открывает экран: восстанавливает и запускает фичи, затем вызывает `onCreate` у ViewModel.
     */
    public fun create() {
        viewModel.restore(handle)
        viewModel.connect(router, logger)
    }
```

- [ ] 5. README:
  - `strata-screen/README.md:54` — абзац о служебных вызовах целиком:

```markdown
Служебные вызовы ViewModel (`restore`, `connect`, `dispatchVisible`, `dispatchHidden`, `events`) помечены
`@StrataScreenHostApi`: их вызывает хост экрана — `StrataScreen`, `StrataContainerScreen`, `StrataActivity`,
`strata-screen-test`; код экрана их не вызывает.
```

  - `strata-screen/README.md:320` — «новая ViewModel восстанавливает фичи до запуска и получает `onCreate()`» → «новая ViewModel восстанавливает фичи до первой отрисовки: View сразу показывает сохранённое. Затем фичи запускаются, и ViewModel получает `onCreate()`».
- [ ] 6. Запустить `./gradlew :strata-screen:updateKotlinAbi` — код выхода 0; в обоих дампах `connect` без `SavedStateHandle` и новая строка `restore (Landroidx/lifecycle/SavedStateHandle;)V`
- [ ] 7. Запустить `./gradlew :strata-screen:check :strata-screen-test:check` — `BUILD SUCCESSFUL`
- [ ] 8. Коммит — «Фичи восстанавливаются до первого кадра экрана»; дампы — в том же коммите

### Приёмка
- [ ] Запустить `./gradlew check` — `BUILD SUCCESSFUL`: `strata-screen` используют все примеры
- [ ] Что даёт этот PR — проверено: тест первого кадра падал до исправления и проходит после
- [ ] Крайние случаи обработаны: повторный `restore` (поворот) ничего не делает; `connect` до `restore` падает с сообщением; `onCreate` по-прежнему раньше `onVisible`
- [ ] Документация: `strata-screen/README.md` — служебные вызовы и «Сохранение»

## PR 5: главный экран на StrataScreen
**Объём:** папка `main/`; ≈ 20 файлов

### Задача 7: главный экран — экран с фичей
- Создать: файлы `W/main/…` из карты, `WT/TestProcess.kt`, три спеки
- Изменить: `W/WindowsScreens.kt`, `WT/WindowsScreensSpec.kt`
- Удалить: `W/WindowsHome.kt`

Одной задачей — причина та же, что в задаче 4. Блок ровно на лимите: новый файл сюда не добавлять, не хватает — спросить пользователя.

- [ ] 1. Тесты. `WT/TestProcess.kt` — код как в задаче 6, первая строка `package io.github.nakulov.strata.sample.windows`.

`WT/main/feature/windows/WindowsFeatureSpec.kt`:

```kotlin
package io.github.nakulov.strata.sample.windows.main.feature.windows

import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.strata.core.accept
import io.github.nakulov.strata.core.test.test
import io.github.nakulov.strata.sample.windows.main.feature.windows.model.WindowsAction
import io.github.nakulov.strata.sample.windows.main.feature.windows.model.WindowsState
import io.github.nakulov.strata.sample.windows.main.router.WindowsNavigation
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
class WindowsFeatureSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    val newsConsumer = mockk<(List<WindowsNavigation>) -> Unit> {
        justRun { this@mockk(any()) }
    }
    val feature = WindowsFeature()

    given(name = "текст изменён дважды") {
        `when` {
            runTest {
                feature.test(this) { news ->
                    accept(WindowsAction.ChangeText(text = "Т"))
                    accept(WindowsAction.ChangeText(text = "Те"))
                    advanceUntilIdle()
                    newsConsumer(news)
                }
            }
            then {
                verifySequence { newsConsumer(emptyList()) }
                feature.state
                    .value shouldBe WindowsState(text = "Те")
            }
        }
    }

    given(name = "открыты диалог, страница и новое окно") {
        `when` {
            runTest {
                feature.test(this) { news ->
                    accept(WindowsAction.ShowDialog)
                    advanceUntilIdle()
                    accept(WindowsAction.OpenPage)
                    advanceUntilIdle()
                    accept(WindowsAction.OpenWindow)
                    advanceUntilIdle()
                    newsConsumer(news)
                }
            }
            then {
                verifySequence {
                    newsConsumer(
                        listOf(
                            WindowsNavigation.OpenDialog,
                            WindowsNavigation.OpenPage(number = 1),
                            WindowsNavigation.OpenWindow(number = 1),
                        ),
                    )
                }
            }
        }
    }
})
```

`WT/main/feature/windows/saving/WindowsSaverSpec.kt`:

```kotlin
package io.github.nakulov.strata.sample.windows.main.feature.windows.saving

import io.github.nakulov.kotestkit.case
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.kotestkit.withGivens
import io.github.nakulov.strata.sample.windows.INPUT_HINT_TEXT
import io.github.nakulov.strata.sample.windows.TYPED_TEXT
import io.github.nakulov.strata.sample.windows.main.feature.windows.model.WindowsState
import io.kotest.core.spec.style.BehaviorSpec

class WindowsSaverSpec : BehaviorSpec({
    val saver = WindowsSaver()

    shouldReturnTest(expected = WindowsSaved(text = TYPED_TEXT)) {
        saver.save(WindowsState(text = TYPED_TEXT))
    }

    // Пустая строка — обычное значение: подсказка вместо неё не возвращается.
    withGivens(
        nameFn = { case -> "сохранён текст «${case.arg1}»" },
        case(arg1 = TYPED_TEXT, arg2 = WindowsState(text = TYPED_TEXT)),
        case(arg1 = "", arg2 = WindowsState(text = "")),
    ) { savedText, expected ->
        shouldReturnTest(expected) {
            saver.restore(initial = WindowsState(text = INPUT_HINT_TEXT), saved = WindowsSaved(text = savedText))
        }
    }
})
```

`TYPED_TEXT` и `INPUT_HINT_TEXT` — из `WT/WindowsScreensSpecData.kt`: общие для спек модуля, как `CREATED_ENTRY` в `sample/counter`; свой файл данных вывел бы блок за лимит.

`WT/main/router/WindowsRouterSpec.kt`:

```kotlin
package io.github.nakulov.strata.sample.windows.main.router

import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.strata.navigation.command.NavigationCommand
import io.github.nakulov.strata.navigation.test.RecordingNavigator
import io.github.nakulov.strata.sample.windows.dialog.router.DialogRoute
import io.github.nakulov.strata.sample.windows.page.router.PageRoute
import io.github.nakulov.strata.screen.log.StrataScreenLogger
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.kotest.matchers.shouldBe
import io.mockk.confirmVerified
import io.mockk.mockk
import io.mockk.verifySequence

class WindowsRouterSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    // Мок без заглушек: предупреждение экрана роняет тест.
    val logger = mockk<StrataScreenLogger>()
    val opener = mockk<WindowOpener>(relaxUnitFun = true)
    val navigator = RecordingNavigator()
    val router = WindowsRouter(
        navigator,
        opener,
        logger,
    )

    given(name = "открыт диалог") {
        `when` {
            router.onNavigation(WindowsNavigation.OpenDialog)
            then {
                navigator.commands shouldBe listOf(NavigationCommand.Push(route = DialogRoute))
                confirmVerified(opener)
            }
        }
    }

    given(name = "открыта страница") {
        `when` {
            router.onNavigation(WindowsNavigation.OpenPage(number = 1))
            then {
                navigator.commands shouldBe listOf(NavigationCommand.Push(route = PageRoute(number = 1)))
                confirmVerified(opener)
            }
        }
    }

    given(name = "открыто новое окно") {
        `when` {
            router.onNavigation(WindowsNavigation.OpenWindow(number = 1))
            then {
                verifySequence { opener.open(PageRoute(number = 1)) }
                navigator.commands shouldBe emptyList()
            }
        }
    }
})
```

`WT/WindowsScreensSpec.kt` — импорт `androidx.compose.runtime.mutableStateOf`; в конец спеки:

```kotlin
    given(name = "текст в поле после возврата со страницы") {
        `when` {
            runComposeUiTest {
                setContent { StrataNavHost(holder) }
                onNodeWithText(INPUT_HINT_TEXT).performTextReplacement(TYPED_TEXT)
                onNodeWithText(OPEN_PAGE_TEXT).performClick()
                waitForIdle()
                holder.back()
                waitForIdle()
                then {
                    onNodeWithText(TYPED_TEXT).assertExists()
                }
            }
        }
    }

    given(name = "текст в поле после убийства процесса") {
        val firstProcess = TestProcess(saved = emptyMap())
        val process = mutableStateOf<TestProcess?>(firstProcess)
        `when` {
            runComposeUiTest {
                setContent {
                    process.value
                        ?.Content { StrataNavHost(holder) }
                }
                onNodeWithText(INPUT_HINT_TEXT).performTextReplacement(TYPED_TEXT)
                waitForIdle()
                val secondProcess = firstProcess.restart()
                // Пауза между процессами: без неё Compose оставил бы состояние первого.
                process.value = null
                waitForIdle()
                process.value = secondProcess
                waitForIdle()
                then {
                    onNodeWithText(TYPED_TEXT).assertExists()
                }
            }
        }
    }
```

- [ ] 2. Фича. `W/main/feature/windows/model/WindowsAction.kt`:

```kotlin
package io.github.nakulov.strata.sample.windows.main.feature.windows.model

import io.github.nakulov.strata.core.action.Action
import io.github.nakulov.strata.core.action.Wish

internal sealed interface WindowsAction : Action {

    data class ChangeText(
        val text: String,
    ) : WindowsAction,
        Wish

    data object ShowDialog : WindowsAction, Wish

    data object OpenPage : WindowsAction, Wish

    data object OpenWindow : WindowsAction, Wish
}
```

`W/main/feature/windows/model/WindowsState.kt`:

```kotlin
package io.github.nakulov.strata.sample.windows.main.feature.windows.model

internal data class WindowsState(
    val text: String,
)
```

`W/main/feature/windows/saving/WindowsSaved.kt`:

```kotlin
package io.github.nakulov.strata.sample.windows.main.feature.windows.saving

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class WindowsSaved(
    @SerialName("text")
    val text: String,
)
```

`W/main/feature/windows/saving/WindowsSaver.kt`:

```kotlin
package io.github.nakulov.strata.sample.windows.main.feature.windows.saving

import io.github.nakulov.strata.core.saving.Saver
import io.github.nakulov.strata.sample.windows.main.feature.windows.model.WindowsState
import kotlinx.serialization.serializer

// Пустая строка — обычное значение: после убийства процесса подсказка в очищенное поле не возвращается.
internal class WindowsSaver : Saver<WindowsState, WindowsSaved>(serializer<WindowsSaved>()) {

    override fun save(state: WindowsState): WindowsSaved {
        return WindowsSaved(text = state.text)
    }

    override fun restore(initial: WindowsState, saved: WindowsSaved): WindowsState {
        return initial.copy(text = saved.text)
    }
}
```

`W/main/feature/windows/WindowsActor.kt`:

```kotlin
package io.github.nakulov.strata.sample.windows.main.feature.windows

import io.github.nakulov.strata.core.actor.Actor
import io.github.nakulov.strata.sample.windows.handler.PassThroughHandler
import io.github.nakulov.strata.sample.windows.main.feature.windows.model.WindowsAction
import io.github.nakulov.strata.sample.windows.main.feature.windows.model.WindowsState

internal class WindowsActor : Actor<WindowsAction, WindowsState, WindowsAction>() {

    init {
        handle(PassThroughHandler<WindowsAction.ChangeText>())
        handle(PassThroughHandler<WindowsAction.ShowDialog>())
        handle(PassThroughHandler<WindowsAction.OpenPage>())
        handle(PassThroughHandler<WindowsAction.OpenWindow>())
    }
}
```

`W/main/feature/windows/WindowsReducer.kt`:

```kotlin
package io.github.nakulov.strata.sample.windows.main.feature.windows

import io.github.nakulov.strata.core.Reducer
import io.github.nakulov.strata.sample.windows.main.feature.windows.model.WindowsAction
import io.github.nakulov.strata.sample.windows.main.feature.windows.model.WindowsState

internal object WindowsReducer : Reducer<WindowsState, WindowsAction> {

    override fun reduce(state: WindowsState, effect: WindowsAction): WindowsState {
        return when (effect) {
            is WindowsAction.ChangeText -> state.copy(text = effect.text)
            is WindowsAction.ShowDialog -> state
            is WindowsAction.OpenPage -> state
            is WindowsAction.OpenWindow -> state
        }
    }
}
```

`W/main/feature/windows/WindowsFeature.kt`:

```kotlin
package io.github.nakulov.strata.sample.windows.main.feature.windows

import io.github.nakulov.strata.core.Feature
import io.github.nakulov.strata.core.processor.Reaction
import io.github.nakulov.strata.sample.windows.main.feature.windows.model.WindowsAction
import io.github.nakulov.strata.sample.windows.main.feature.windows.model.WindowsState
import io.github.nakulov.strata.sample.windows.main.feature.windows.saving.WindowsSaver
import io.github.nakulov.strata.sample.windows.main.router.WindowsNavigation

private const val INITIAL_TEXT = "Esc в поле ввода не уводит назад"
private const val FIRST_PAGE = 1

// Фича главного экрана: хранит текст поля ввода; диалог, страница и новое окно — News в Router.
internal class WindowsFeature :
    Feature<WindowsAction, WindowsState, WindowsAction, WindowsNavigation>(
        initialState = WindowsState(text = INITIAL_TEXT),
        actor = WindowsActor(),
        reducer = WindowsReducer,
        postProcessor = { _, effect ->
            when (effect) {
                is WindowsAction.ChangeText -> emptyList()

                is WindowsAction.ShowDialog -> listOf(Reaction.Out(news = WindowsNavigation.OpenDialog))

                is WindowsAction.OpenPage ->
                    listOf(Reaction.Out(news = WindowsNavigation.OpenPage(number = FIRST_PAGE)))

                is WindowsAction.OpenWindow ->
                    listOf(Reaction.Out(news = WindowsNavigation.OpenWindow(number = FIRST_PAGE)))
            }
        },
        saver = WindowsSaver(),
    )
```

- [ ] 3. Навигация и View. `W/main/router/WindowsNavigation.kt`:

```kotlin
package io.github.nakulov.strata.sample.windows.main.router

import io.github.nakulov.strata.screen.news.NavigationNews

internal sealed interface WindowsNavigation : NavigationNews {

    data object OpenDialog : WindowsNavigation

    data class OpenPage(
        val number: Int,
    ) : WindowsNavigation

    data class OpenWindow(
        val number: Int,
    ) : WindowsNavigation
}
```

`W/main/router/WindowsRouter.kt`:

```kotlin
package io.github.nakulov.strata.sample.windows.main.router

import io.github.nakulov.strata.navigation.command.NavigationCommand
import io.github.nakulov.strata.navigation.holder.Navigator
import io.github.nakulov.strata.sample.windows.dialog.router.DialogRoute
import io.github.nakulov.strata.sample.windows.main.view.WindowsActions
import io.github.nakulov.strata.sample.windows.page.router.PageRoute
import io.github.nakulov.strata.screen.log.StrataScreenLogger
import io.github.nakulov.strata.screen.news.Router

// Router главного экрана: диалог и страница — в стек этого окна, новое окно — через opener приложения, мимо стека.
internal class WindowsRouter(
    private val navigator: Navigator,
    private val opener: WindowOpener,
    logger: StrataScreenLogger,
) : Router<WindowsNavigation, WindowsActions>(
    navigationClass = WindowsNavigation::class,
    logger = logger,
) {

    override fun onNavigation(news: WindowsNavigation) {
        when (news) {
            is WindowsNavigation.OpenDialog -> navigator.execute(NavigationCommand.Push(route = DialogRoute))
            is WindowsNavigation.OpenPage -> openPage(news.number)
            is WindowsNavigation.OpenWindow -> opener.open(PageRoute(number = news.number))
        }
    }

    private fun openPage(number: Int) {
        navigator.execute(NavigationCommand.Push(route = PageRoute(number = number)))
    }
}
```

`W/main/view/WindowsActions.kt`:

```kotlin
package io.github.nakulov.strata.sample.windows.main.view

import io.github.nakulov.strata.screen.view.ViewActions

internal interface WindowsActions : ViewActions {

    fun changeText(text: String)

    fun showDialog()

    fun openPage()

    fun openWindow()
}
```

`W/main/view/model/WindowsViewState.kt`:

```kotlin
package io.github.nakulov.strata.sample.windows.main.view.model

import io.github.nakulov.strata.screen.view.ViewState

internal data class WindowsViewState(
    val text: String,
) : ViewState
```

`W/main/view/WindowsView.kt`:

```kotlin
package io.github.nakulov.strata.sample.windows.main.view

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import io.github.nakulov.strata.sample.windows.main.view.model.WindowsViewState
import io.github.nakulov.strata.screen.news.NoEvents
import io.github.nakulov.strata.screen.view.StrataView

private const val SCREEN_PADDING = 16
private const val TITLE = "Окна и Esc"
private const val SHOW_DIALOG = "Показать диалог"
private const val OPEN_PAGE = "Открыть страницу"
private const val OPEN_WINDOW = "Новое окно"

internal class WindowsView : StrataView<WindowsViewState, NoEvents, WindowsActions>() {

    @Composable
    override fun Content(state: WindowsViewState, actions: WindowsActions) {
        // Текст и курсор ведёт само поле: state берётся один раз, в первом кадре. Текст, вернувшийся из фичи, отстаёт
        // от быстрого ввода и сбивал бы курсор.
        var input by remember {
            mutableStateOf(
                value = TextFieldValue(text = state.text, selection = TextRange(index = state.text.length)),
            )
        }
        Column(
            modifier = Modifier.background(Color.White)
                .padding(all = SCREEN_PADDING.dp),
        ) {
            BasicText(text = TITLE)
            BasicTextField(
                value = input,
                onValueChange = { value ->
                    input = value
                    actions.changeText(value.text)
                },
            )
            BasicText(text = SHOW_DIALOG, modifier = Modifier.clickable { actions.showDialog() })
            BasicText(text = OPEN_PAGE, modifier = Modifier.clickable { actions.openPage() })
            BasicText(text = OPEN_WINDOW, modifier = Modifier.clickable { actions.openWindow() })
        }
    }
}
```

- [ ] 4. Сборка экрана. `W/main/viewmodel/WindowsViewModel.kt`:

```kotlin
package io.github.nakulov.strata.sample.windows.main.viewmodel

import io.github.nakulov.strata.core.accept
import io.github.nakulov.strata.sample.windows.main.feature.windows.WindowsFeature
import io.github.nakulov.strata.sample.windows.main.feature.windows.model.WindowsAction
import io.github.nakulov.strata.sample.windows.main.router.WindowsRouter
import io.github.nakulov.strata.sample.windows.main.view.WindowsActions
import io.github.nakulov.strata.sample.windows.main.view.model.WindowsViewState
import io.github.nakulov.strata.screen.news.NoEvents
import io.github.nakulov.strata.screen.viewmodel.StrataViewModel
import io.github.nakulov.strata.screen.viewmodel.viewStateOf
import kotlinx.coroutines.flow.StateFlow

internal class WindowsViewModel(
    private val feature: WindowsFeature,
) : StrataViewModel<WindowsViewState, NoEvents, WindowsActions, WindowsRouter>(
    features = listOf(feature),
    eventClass = NoEvents::class,
),
    WindowsActions {

    override val viewState: StateFlow<WindowsViewState> = viewStateOf(feature) { state ->
        WindowsViewState(text = state.text)
    }

    override val actions: WindowsActions
        get() = this

    override fun changeText(text: String) {
        feature.accept(WindowsAction.ChangeText(text = text))
    }

    override fun showDialog() {
        feature.accept(WindowsAction.ShowDialog)
    }

    override fun openPage() {
        feature.accept(WindowsAction.OpenPage)
    }

    override fun openWindow() {
        feature.accept(WindowsAction.OpenWindow)
    }
}
```

`W/main/WindowsScreen.kt`:

```kotlin
package io.github.nakulov.strata.sample.windows.main

import io.github.nakulov.strata.navigation.holder.Navigator
import io.github.nakulov.strata.sample.windows.main.feature.windows.WindowsFeature
import io.github.nakulov.strata.sample.windows.main.router.WindowOpener
import io.github.nakulov.strata.sample.windows.main.router.WindowsRouter
import io.github.nakulov.strata.sample.windows.main.view.WindowsActions
import io.github.nakulov.strata.sample.windows.main.view.WindowsView
import io.github.nakulov.strata.sample.windows.main.view.model.WindowsViewState
import io.github.nakulov.strata.sample.windows.main.viewmodel.WindowsViewModel
import io.github.nakulov.strata.screen.host.StrataScreen
import io.github.nakulov.strata.screen.log.StrataScreenLogger
import io.github.nakulov.strata.screen.news.NoEvents
import io.github.nakulov.strata.screen.view.StrataView

// Поле ввода и диалог — для ручной проверки Esc; страница в этом окне и новое окно со своим стеком.
internal class WindowsScreen(
    private val opener: WindowOpener,
) : StrataScreen<WindowsViewState, NoEvents, WindowsActions, WindowsRouter, WindowsViewModel>(
    viewModelClass = WindowsViewModel::class,
) {

    override val view: StrataView<WindowsViewState, NoEvents, WindowsActions> = WindowsView()

    override fun createViewModel(): WindowsViewModel {
        return WindowsViewModel(WindowsFeature())
    }

    override fun createRouter(navigator: Navigator, logger: StrataScreenLogger): WindowsRouter {
        return WindowsRouter(
            navigator,
            opener,
            logger,
        )
    }
}
```

`W/WindowsScreens.kt` — импорт `io.github.nakulov.strata.sample.windows.main.WindowsScreen`; регистрация главного экрана:

```kotlin
        screen<WindowsRoute> { _ ->
            val windowsScreen = remember { WindowsScreen(opener) }
            windowsScreen.Content()
        },
```

Удалить `W/WindowsHome.kt`.

- [ ] 5. Запустить `./gradlew :sample:windows:check` — `BUILD SUCCESSFUL`
- [ ] 6. Коммит — «Главный экран примера окон — экран Strata с фичей»

### Приёмка
- [ ] Запустить `./gradlew check` — `BUILD SUCCESSFUL`
- [ ] Что даёт этот PR — проверено: в корне `W` только `WindowsScreens.kt`, состояния в composable нет, кроме текста и курсора поля
- [ ] Крайние случаи обработаны: пустая строка сохраняется как есть; «Новое окно» идёт в `opener`, а не в стек
- [ ] Критерии цели:
  - [ ] три экрана — `StrataScreen` с фичами, переходы через News
  - [ ] сценарий «текст в поле после убийства процесса» зелёный
  - [ ] прежние сценарии `WindowsScreensSpec` и `check` зелёные

## Открыто
- нет

## После завершения
- Ручная проверка на десктопе, `./gradlew :sample:app-desktop:run`, пункт «Пример: окна»:
  - быстро набрать текст и вставить буквы в середину — буквы не теряются, курсор не прыгает;
  - Esc в поле — экран не закрылся; «Показать диалог» → Esc — закрылся только диалог;
  - «Новое окно» → «Дальше» → Esc дважды — окно закрыто, в логе «Очищена ViewModel страницы 2» и «Очищена ViewModel страницы 1».
