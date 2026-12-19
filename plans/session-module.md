# Вход и сессия — в модуле sample/session на Strata

**Цель:** вход становится экраном на `StrataScreen`, а вход и сессия переезжают из `app-android` в модуль `sample/session`, где покрыты тестами.
**Архитектура:** новый KMP-модуль `sample/session` по образцу `sample/payment`: `main/` — сессия, `login/` — вход. Приложение собирает всё в `MainActivity` и передаёт модулю маршрут главного экрана, запуск оплаты и стратегии сцен.
**Стек:** Kotlin Multiplatform (Android, десктоп), Compose, Strata (`strata-core`, `strata-navigation`, `strata-screen`), Kotest с KotestKit, MockK.

---

## Ограничения
- Не трогать: `sample/app-android/src/main/kotlin/io/github/nakulov/strata/sample/app/android/navigation/DemoScreen.kt` и маршруты `DemoRoute`, кроме `Login`, — их убирает #175
- Не трогать: модули `strata-*` — всё нужное в библиотеке есть
- Не менять `@SerialName("login")` и поле `isSignedIn` — по ним восстанавливается сохранённое состояние
- Поведение сессии прежнее
- Порог покрытия `sample/session` — 100, без исключений
- Код — только `commonMain`: Android-кода в модуле нет, `MainActivity` остаётся в `app-android`
<!-- Упёрся в ограничение — остановись, новый круг обсуждения с пользователем. -->

## Обзор
- Что реализуется: экран входа с раскрываемым пояснением; модуль `sample/session` с входом и сессией; тесты обоих экранов
- Какую проблему решает, что даёт: `Login` — простой composable на общем `DemoScreen`, у `session` тестов нет, а в `app-android` их негде запустить
- Как встраивается: `app-android` зависит от `sample/session`, обратной зависимости нет; `main/` знает из `login/` только `LoginRoute`
- Критерии цели:
  - вход — `StrataScreen` со своей фичей: «Подробнее» раскрывает пояснение, «Скрыть» прячет
  - раскрытое пояснение переживает убийство процесса
  - вход и сессия лежат в `sample/session`, в `app-android` остаётся только `MainActivity`
  - `./gradlew :sample:session:check` зелёный с порогом покрытия 100
  - `app-android` собирается, ручная проверка на Android пройдена

## Контекст
- Задействованные файлы:
  - `sample/app-android/src/main/kotlin/io/github/nakulov/strata/sample/app/android/session/` — `MainActivity` и 14 файлов сессии
  - `sample/app-android/src/main/kotlin/io/github/nakulov/strata/sample/app/android/navigation/DemoRoute.kt:15-17`, `DemoScreens.kt:73-77` — нынешний вход
  - `settings.gradle.kts:73-87` — список модулей-примеров
- Паттерны:
  - сборка модуля с тестами — `sample/tabs/build.gradle.kts`, `sample/counter/build.gradle.kts`
  - регистрация экранов в `commonMain` и спека на неё — `WindowsScreens.kt`, `WindowsScreensSpec.kt`
  - фича с `Saver` и без отдельного Reducer — `SheetHomeFeature.kt`
  - экран без переходов — `NoNavigationRouter` (`strata-screen/src/commonMain/kotlin/io/github/nakulov/strata/screen/news/NoNavigationRouter.kt`)
  - убийство процесса в UI-тесте — `TestProcess` (`strata-navigation-test`)
  - JSON маршрута как в сохранённом дереве — `TabsRouteSpec.kt`, `makeRoutesJson()` в `TabsScreensSpecData.kt`
- Зависимости: #175 позже заменит `DemoRoute.Home`, который `MainActivity` передаёт в `SessionRouter`; #172 делает такую же фичу с пояснением

## Структура файлов
Сокращения путей:
- `<app>` = `sample/app-android/src/main/kotlin/io/github/nakulov/strata/sample/app/android`
- `<main>` = `sample/session/src/commonMain/kotlin/io/github/nakulov/strata/sample/session`
- `<test>` = `sample/session/src/desktopTest/kotlin/io/github/nakulov/strata/sample/session`

Карта пакетов `sample/session` (корень — `io.github.nakulov.strata.sample.session`):
- корень — регистрация экранов модуля
- `login` — экран входа
- `login.feature.login` — логика пояснения (`model` — её данные, `saving` — сохранение)
- `login.router` — маршрут входа
- `login.view` — отрисовка входа (`model` — её данные)
- `login.viewmodel` — связка фичи входа с View
- `main.feature.session` — логика сессии (`model` — её данные, `saving` — сохранение)
- `main.router` — переходы сессии
- `main.view` — отрисовка сессии (`model` — её данные)
- `main.viewmodel` — связка фичи сессии с View
- Источник структуры: `docs/project/screen-layout.md`

PR 1, маршрут входа:
- Изменить: `settings.gradle.kts:81` — подключает модуль `:sample:session`
- Создать: `sample/session/build.gradle.kts` — сборка модуля
- Создать: `<main>/login/router/LoginRoute.kt` — маршрут входа
- Создать: `<test>/login/router/LoginRouteSpec.kt`, `LoginRouteSpecData.kt`, `sample/session/src/desktopTest/resources/session/login_route.json` — формат маршрута в сохранённом дереве
- Изменить: `sample/app-android/build.gradle.kts` — зависимость от модуля
- Изменить: `<app>/navigation/DemoRoute.kt:15-17` — без `Login`
- Изменить: `<app>/navigation/DemoScreens.kt:73-77` — вход регистрируется на `LoginRoute`
- Изменить: `<app>/session/MainActivity.kt`, `<app>/session/router/SessionRouter.kt` — переход на `LoginRoute`

PR 2, экран входа:
- Изменить: `sample/session/build.gradle.kts` — зависимости экрана и его тестов
- Создать: `<main>/login/feature/login/LoginFeature.kt`, `LoginActor.kt` — логика пояснения
- Создать: `<main>/login/feature/login/model/LoginAction.kt`, `LoginState.kt` — данные фичи
- Создать: `<main>/login/feature/login/saving/LoginSaver.kt`, `LoginSaved.kt` — сохранение раскрытия
- Создать: `<test>/login/feature/login/LoginFeatureSpec.kt`, `<test>/login/feature/login/saving/LoginSaverSpec.kt` — фича и сохранение
- Создать: `<main>/login/view/LoginView.kt`, `LoginActions.kt`, `<main>/login/view/model/LoginViewState.kt` — отрисовка входа
- Создать: `<main>/login/viewmodel/LoginViewModel.kt` — связка фичи с View
- Создать: `<test>/login/viewmodel/LoginViewModelSpec.kt` — состояние View и восстановление
- Создать: `<main>/login/LoginScreen.kt` — сборка экрана входа
- Создать: `<main>/SessionScreens.kt` — `createSessionScreens(): Set<ScreenFactory<*>>`
- Создать: `<test>/SessionScreensSpec.kt`, `SessionScreensSpecData.kt` — вход целиком на десктопе
- Изменить: `<app>/navigation/DemoScreens.kt` — берёт экраны модуля

PR 3, сессия:
- Изменить: `sample/session/build.gradle.kts` — `strata-core` и `strata-screen` в API модуля
- Перенести из `<app>/session/` в `<main>/main/` только со сменой `package` и `import`: `view/SessionActions.kt`, `view/model/SessionViewState.kt`, `router/SessionNavigation.kt`, `router/PaymentLauncher.kt`, `feature/session/model/SessionAction.kt`, `feature/session/model/SessionState.kt`, `viewmodel/SessionViewModel.kt`
- Перенести с правками: `view/SessionView.kt` — стратегии сцен от приложения
- Перенести с правками: `router/SessionRouter.kt` — маршрут главного экрана от приложения
- Перенести с правками: `feature/session/SessionFeature.kt` — перенос строки объявления; `SessionActor.kt`, `SessionReducer.kt`, `saving/SessionSaver.kt`, `saving/SessionSaved.kt` — `internal`
- Создать: `<test>/main/view/SessionViewSpec.kt`, `SessionViewSpecData.kt` — панель, попап, стек под панелью
- Создать: `<test>/main/router/SessionRouterSpec.kt` — переходы сессии
- Создать: `<test>/main/feature/session/SessionFeatureSpec.kt`, `SessionFeatureSpecData.kt` — логика сессии
- Создать: `<test>/main/feature/session/saving/SessionSaverSpec.kt`, `SessionSaverSpecData.kt` — сохранение сессии
- Создать: `<test>/main/viewmodel/SessionViewModelSpec.kt`, `SessionViewModelSpecData.kt` — сессия с настоящими фичей и Router
- Изменить: `<app>/session/MainActivity.kt` — собирает сессию из модуля
- Изменить: `docs/project/screen-layout.md:77` — исключение SCREEN-2 для Activity приложения

## Прогресс
- `[x]` — сразу после завершения; ➕ — новая задача (только с согласия пользователя); ⚠️ — проблема или блокер.
- Отклонение от объёма — обнови план. Всё — не молча: сообщай пользователю.
- План синхронен с фактической работой.

## Обзор решения
- Подходы: из груминга — KMP-модуль `sample/session` по образцу `sample/payment`
- Решения:
  - сначала маршрут входа, потом экран, потом сессия — `SessionRouter` зависит от `LoginRoute`, обратной зависимости нет, поэтому каждый PR собирается сам
  - сессия переносится по пакетам справа налево по SCREEN-7: `view` → `router` → `feature` → `viewmodel` — после каждой задачи проект собирается, а перенесённое сразу покрыто тестами
  - `SessionView` получает `sceneStrategiesSupplier: @Composable () -> List<SceneStrategy<Route>>` — `rememberListDetailStrategy()` вызывается только в композиции, а `MainActivity.createView` — обычная функция
  - `SessionRouter` получает `homeRoute: Route` — модуль не знает экранов приложения
  - публичны типы, которые берёт `MainActivity`, и типы в их сигнатурах; остальное `internal` (KT-CLASS-6)
  - Reducer входа — лямбда в `LoginFeature`, как в `SheetHomeFeature`: действие одно
  - UI-тест входа — `SessionScreensSpec`, а не `LoginScreenSpec` из груминга: тест вызывает `createSessionScreens()`, спека называется по файлу вызова (KT-TEST-1) — изменено при плане
- Как вписывается в систему: модуль-пример рядом с остальными, плагин `strata.sample.library` даёт detekt, тесты и порог покрытия
- Обратная совместимость: нужна для сохранённого состояния — имена `login` и `isSignedIn` прежние
- Запасной: нет — образец `sample/payment` уже работает
- Отклонено: остаться в `app-android` и подключить Robolectric — второй способ UI-тестов в проекте, работа с Kotest и AGP 9 не проверена
- Отклонено: не сохранять `isHintShown` — экран восстанавливается не полностью, по коду не видно, решение это или забытый `Saver`

## Технические детали
- Структуры данных: `LoginState(isHintShown = false)`, `LoginSaved(isHintShown)`, `LoginViewState(isHintShown)`; действие одно — `LoginAction.ToggleHint`; News нет
- Формат: маршрут входа в сохранённом дереве — `{"type": "login"}`
- Поток входа: касание «Подробнее» → `LoginActions.toggleHint()` → `LoginFeature` → `LoginViewState` → `LoginView`
- Поток сессии: «Войти» → `SessionNavigation.OpenHome` → `SessionRouter` → `NewStack(homeRoute)`; «Выйти» → `NewStack(LoginRoute)`. `NewStack` создаёт новую запись, поэтому пояснение после выхода свёрнуто
- Тесты запускает задача `desktopTest`: у KMP-модуля нет задачи `test` из раздела «Проверка» банка
- `app-android` не подключён к detekt и тестам: плагин `strata.sample.android` их не применяет. Проверка правок в нём — сборка

## Состав работ
**Шаги реализации** (в этой кодовой базе):
- PR 1: маршрут входа живёт в модуле `sample/session`
  - [x] Задача 1: Модуль `sample/session` с маршрутом входа
  - [x] Задача 2: Приложение открывает вход по `LoginRoute`
  - [ ] Приёмка
- PR 2: вход — экран на `StrataScreen`
  - [ ] Задача 3: Фича входа с сохранением
  - [ ] Задача 4: ViewModel входа
  - [ ] Задача 5: Экран входа в приложении
  - [ ] Приёмка
- PR 3: сессия живёт в модуле `sample/session`
  - [ ] Задача 6: View сессии
  - [ ] Задача 7: Router сессии
  - [ ] Задача 8: Фича сессии
  - [ ] Задача 9: ViewModel сессии
  - [ ] Задача 10: Исключение для Activity приложения в SCREEN-2
  - [ ] Приёмка

**После завершения** (внешнее, без чекбоксов):
- ручная проверка на Android — раздел «После завершения» в конце плана

## PR 1: маршрут входа живёт в модуле `sample/session`
**Объём:** `settings.gradle.kts`, `sample/session/` — модуль с маршрутом; `sample/app-android/` — переход на него; ≈ 11 файлов

### Задача 1: Модуль `sample/session` с маршрутом входа
- Изменить: `settings.gradle.kts:81` — подключает модуль
- Создать: `sample/session/build.gradle.kts` — сборка модуля
- Создать: `<main>/login/router/LoginRoute.kt` — маршрут входа
- Создать: `<test>/login/router/LoginRouteSpec.kt`, `LoginRouteSpecData.kt`, `sample/session/src/desktopTest/resources/session/login_route.json` — формат маршрута

- [x] 1. Подключить модуль. В `settings.gradle.kts` после `include(":sample:picker-api")`:
  ```kotlin
  include(":sample:session")
  ```
  `sample/session/build.gradle.kts`:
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
          }
          getByName(/* name = */ "desktopTest").dependencies {
              implementation(libs.kotestkit.serialization)
              implementation(libs.kotlinx.serialization.json)
          }
      }
  }

  // Порог — замер (KT-TEST-7): поднимается, не снижается.
  standards {
      coverageMinBound = 100
  }
  ```
- [x] 2. Тест: маршрут читается и пишется под прежним именем.
  `login_route.json`:
  ```json
  {
    "type": "login"
  }
  ```
  `LoginRouteSpecData.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.session.login.router

  import io.github.nakulov.kotestkit.serialization.DefaultTestJson
  import io.github.nakulov.strata.navigation.Route
  import kotlinx.serialization.json.Json
  import kotlinx.serialization.modules.SerializersModule
  import kotlinx.serialization.modules.polymorphic
  import kotlinx.serialization.modules.subclass

  const val LOGIN_ROUTE_RESOURCE = "session/login_route.json"

  // Как в сохранённом дереве: маршрут — полиморфный Route, его имя — в поле type.
  fun makeLoginRouteJson(): Json {
      return Json(DefaultTestJson) {
          serializersModule = SerializersModule {
              polymorphic(Route::class) {
                  subclass(LoginRoute::class)
              }
          }
      }
  }
  ```
  `LoginRouteSpec.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.session.login.router

  import io.github.nakulov.kotestkit.serialization.withJson
  import io.github.nakulov.strata.navigation.Route
  import io.kotest.core.spec.style.BehaviorSpec

  class LoginRouteSpec : BehaviorSpec({
      // Маршрут лежит в сохранённом дереве: смена имени сбросила бы стек пользователя.
      withJson(json = makeLoginRouteJson()) {
          shouldDecodeTest<Route>(resource = LOGIN_ROUTE_RESOURCE, expected = LoginRoute)
          shouldEncodeTest<Route>(value = LoginRoute, resource = LOGIN_ROUTE_RESOURCE)
      }
  })
  ```
- [x] 3. Минимальный код: `LoginRoute.kt`
  ```kotlin
  package io.github.nakulov.strata.sample.session.login.router

  import io.github.nakulov.strata.navigation.Route
  import kotlinx.serialization.SerialName
  import kotlinx.serialization.Serializable

  /** Маршрут входа: с него приложение начинает работу, на него возвращает выход из сессии. */
  @Serializable
  @SerialName("login")
  data object LoginRoute : Route
  ```
- [x] 4. Запустить `./gradlew :sample:session:desktopTest --tests '*LoginRouteSpec*'` — `BUILD SUCCESSFUL`
- [x] 5. Запустить `./gradlew :sample:session:check` — `BUILD SUCCESSFUL`
- [x] 6. Коммит — модуль, маршрут и тест вместе

### Задача 2: Приложение открывает вход по `LoginRoute`
- Изменить: `sample/app-android/build.gradle.kts` — зависимость от модуля
- Изменить: `<app>/navigation/DemoRoute.kt:15-17` — без `Login`
- Изменить: `<app>/navigation/DemoScreens.kt:73-77` — вход регистрируется на `LoginRoute`
- Изменить: `<app>/session/MainActivity.kt`, `<app>/session/router/SessionRouter.kt` — переход на `LoginRoute`

Тест: не применим — логика не меняется, тестов в `app-android` нет; формат маршрута проверяет `LoginRouteSpec`.

- [x] 1. В `sample/app-android/build.gradle.kts` после `implementation(projects.sample.payment)`:
  ```kotlin
  implementation(projects.sample.session)
  ```
- [x] 2. В `DemoRoute.kt` удалить строки 15–18: `Login` с аннотациями и пустую строку после него
- [x] 3. В `DemoScreens.kt` добавить импорт между `sample.picker.createPickerScreens` и `sample.sheet.createSheetScreens` и заменить `createLoginScreen()`:
  ```kotlin
  import io.github.nakulov.strata.sample.session.login.router.LoginRoute
  ```
  ```kotlin
  private fun createLoginScreen(): ScreenFactory<LoginRoute> {
      return screen<LoginRoute> { _ ->
          DemoScreen(title = LOGIN_TITLE, actions = emptyMap())
      }
  }
  ```
- [x] 4. В `MainActivity.kt` убрать импорт `DemoRoute`, добавить импорт `LoginRoute` после `sample.payment.PaymentContract` и заменить стартовый маршрут:
  ```kotlin
  import io.github.nakulov.strata.sample.session.login.router.LoginRoute
  ```
  ```kotlin
  override val startRoute: Route = LoginRoute
  ```
- [x] 5. В `SessionRouter.kt` добавить тот же импорт после `sample.app.android.session.view.SessionActions` и заменить ветку:
  ```kotlin
  is SessionNavigation.OpenLogin -> holder.execute(NavigationCommand.NewStack(routes = listOf(LoginRoute)))
  ```
- [x] 6. Запустить `./gradlew :sample:app-android:assembleDebug` — `BUILD SUCCESSFUL`
- [x] 7. Коммит

### Приёмка
- [ ] Запустить `./gradlew :sample:session:check :sample:app-android:assembleDebug` — `BUILD SUCCESSFUL`
- [ ] Что даёт этот PR — проверено: маршрут входа объявлен только в `sample/session`
- [ ] Крайние случаи обработаны: имя маршрута в JSON прежнее — `login`

## PR 2: вход — экран на `StrataScreen`
**Объём:** `sample/session/` — экран входа с тестами; `DemoScreens.kt` — регистрация; ≈ 19 файлов

### Задача 3: Фича входа с сохранением
- Изменить: `sample/session/build.gradle.kts` — зависимости фичи и её тестов
- Создать: `<main>/login/feature/login/LoginFeature.kt`, `LoginActor.kt` — логика пояснения
- Создать: `<main>/login/feature/login/model/LoginAction.kt`, `LoginState.kt` — данные фичи
- Создать: `<main>/login/feature/login/saving/LoginSaver.kt`, `LoginSaved.kt` — сохранение раскрытия
- Создать: `<test>/login/feature/login/LoginFeatureSpec.kt`, `<test>/login/feature/login/saving/LoginSaverSpec.kt` — фича и сохранение

- [ ] 1. Зависимости в `sample/session/build.gradle.kts`: блок `sourceSets` целиком
  ```kotlin
  sourceSets {
      commonMain.dependencies {
          // ScreenFactory и Route — в API модуля: приложение кладёт фабрики в свой Screens.
          api(projects.strataNavigation)
          implementation(projects.strataCore)
          implementation(projects.strataScreen)
      }
      getByName(/* name = */ "desktopTest").dependencies {
          implementation(projects.strataCoreTest)
          implementation(libs.kotestkit.serialization)
          implementation(libs.kotlinx.coroutines.test)
          implementation(libs.kotlinx.serialization.json)
      }
  }
  ```
- [ ] 2. Тесты: пояснение раскрывается, прячется, сохраняется.
  `LoginFeatureSpec.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.session.login.feature.login

  import io.github.nakulov.kotestkit.then
  import io.github.nakulov.kotestkit.`when`
  import io.github.nakulov.strata.core.accept
  import io.github.nakulov.strata.core.test.test
  import io.github.nakulov.strata.sample.session.login.feature.login.model.LoginAction
  import io.github.nakulov.strata.sample.session.login.feature.login.model.LoginState
  import io.kotest.core.spec.IsolationMode
  import io.kotest.core.spec.style.BehaviorSpec
  import io.kotest.matchers.shouldBe
  import kotlinx.coroutines.ExperimentalCoroutinesApi
  import kotlinx.coroutines.test.advanceUntilIdle
  import kotlinx.coroutines.test.runTest

  @OptIn(ExperimentalCoroutinesApi::class)
  class LoginFeatureSpec : BehaviorSpec({
      isolationMode = IsolationMode.InstancePerRoot

      val feature = LoginFeature()

      given(name = "пояснение раскрыто") {
          `when` {
              runTest {
                  feature.test(this) { _ ->
                      accept(LoginAction.ToggleHint)
                      advanceUntilIdle()
                  }
              }
              then {
                  feature.state
                      .value shouldBe LoginState(isHintShown = true)
              }
          }
      }

      given(name = "пояснение раскрыто и спрятано") {
          `when` {
              runTest {
                  feature.test(this) { _ ->
                      accept(LoginAction.ToggleHint)
                      accept(LoginAction.ToggleHint)
                      advanceUntilIdle()
                  }
              }
              then {
                  feature.state
                      .value shouldBe LoginState(isHintShown = false)
              }
          }
      }
  })
  ```
  `LoginSaverSpec.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.session.login.feature.login.saving

  import io.github.nakulov.kotestkit.TestOptions
  import io.github.nakulov.kotestkit.shouldReturnTest
  import io.github.nakulov.strata.sample.session.login.feature.login.model.LoginState
  import io.kotest.core.spec.style.BehaviorSpec

  class LoginSaverSpec : BehaviorSpec({
      val saver = LoginSaver()

      shouldReturnTest(
          expected = LoginSaved(isHintShown = true),
          options = TestOptions(name = "save отдаёт раскрытие пояснения"),
      ) {
          saver.save(LoginState(isHintShown = true))
      }

      shouldReturnTest(
          expected = LoginState(isHintShown = true),
          options = TestOptions(name = "restore берёт сохранённое раскрытие"),
      ) {
          saver.restore(
              initial = LoginState(isHintShown = false),
              saved = LoginSaved(isHintShown = true),
          )
      }
  })
  ```
- [ ] 3. Минимальный код.
  `LoginAction.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.session.login.feature.login.model

  import io.github.nakulov.strata.core.action.Action
  import io.github.nakulov.strata.core.action.Wish

  internal sealed interface LoginAction : Action {

      data object ToggleHint : LoginAction, Wish
  }
  ```
  `LoginState.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.session.login.feature.login.model

  internal data class LoginState(
      val isHintShown: Boolean = false,
  )
  ```
  `LoginSaved.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.session.login.feature.login.saving

  import kotlinx.serialization.SerialName
  import kotlinx.serialization.Serializable

  @Serializable
  internal data class LoginSaved(
      @SerialName("isHintShown")
      val isHintShown: Boolean,
  )
  ```
  `LoginSaver.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.session.login.feature.login.saving

  import io.github.nakulov.strata.core.saving.Saver
  import io.github.nakulov.strata.sample.session.login.feature.login.model.LoginState
  import kotlinx.serialization.serializer

  // Раскрытие выбрал пользователь: после убийства процесса экран такой, каким его оставили.
  internal class LoginSaver : Saver<LoginState, LoginSaved>(serializer<LoginSaved>()) {

      override fun save(state: LoginState): LoginSaved {
          return LoginSaved(isHintShown = state.isHintShown)
      }

      override fun restore(initial: LoginState, saved: LoginSaved): LoginState {
          return initial.copy(isHintShown = saved.isHintShown)
      }
  }
  ```
  `LoginActor.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.session.login.feature.login

  import io.github.nakulov.strata.core.actor.Actor
  import io.github.nakulov.strata.core.actor.PassThroughHandler
  import io.github.nakulov.strata.sample.session.login.feature.login.model.LoginAction
  import io.github.nakulov.strata.sample.session.login.feature.login.model.LoginState

  // Пример без загрузки: Effect — само действие.
  internal class LoginActor : Actor<LoginAction, LoginState, LoginAction>() {

      init {
          handle<LoginAction.ToggleHint>(PassThroughHandler())
      }
  }
  ```
  `LoginFeature.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.session.login.feature.login

  import io.github.nakulov.strata.core.Feature
  import io.github.nakulov.strata.sample.session.login.feature.login.model.LoginAction
  import io.github.nakulov.strata.sample.session.login.feature.login.model.LoginState
  import io.github.nakulov.strata.sample.session.login.feature.login.saving.LoginSaver
  import io.github.nakulov.strata.screen.news.NoNavigation

  // Фича входа: раскрывает и прячет пояснение. Переходов нет — «Войти» нажимают на панели сессии.
  internal class LoginFeature :
      Feature<LoginAction, LoginState, LoginAction, NoNavigation>(
          initialState = LoginState(),
          actor = LoginActor(),
          reducer = { state, effect ->
              when (effect) {
                  is LoginAction.ToggleHint -> state.copy(isHintShown = !state.isHintShown)
              }
          },
          saver = LoginSaver(),
      )
  ```
- [ ] 4. Запустить `./gradlew :sample:session:desktopTest --tests '*LoginFeatureSpec*' --tests '*LoginSaverSpec*'` — `BUILD SUCCESSFUL`
- [ ] 5. Запустить `./gradlew :sample:session:check` — `BUILD SUCCESSFUL`
- [ ] 6. Коммит — тесты и код вместе

### Задача 4: ViewModel входа
- Изменить: `sample/session/build.gradle.kts` — `strata-screen-test`
- Создать: `<main>/login/view/LoginActions.kt` — действия экрана
- Создать: `<main>/login/view/model/LoginViewState.kt` — состояние View
- Создать: `<main>/login/viewmodel/LoginViewModel.kt` — связка фичи с View
- Создать: `<test>/login/viewmodel/LoginViewModelSpec.kt` — состояние View и восстановление

- [ ] 1. В `desktopTest` файла `sample/session/build.gradle.kts` после `implementation(projects.strataCoreTest)`:
  ```kotlin
  implementation(projects.strataScreenTest)
  ```
- [ ] 2. Тест: пояснение видно во View и переживает убийство процесса
  ```kotlin
  package io.github.nakulov.strata.sample.session.login.viewmodel

  import io.github.nakulov.kotestkit.then
  import io.github.nakulov.kotestkit.`when`
  import io.github.nakulov.strata.sample.session.login.feature.login.LoginFeature
  import io.github.nakulov.strata.sample.session.login.view.model.LoginViewState
  import io.github.nakulov.strata.screen.log.StrataScreenLogger
  import io.github.nakulov.strata.screen.news.NoNavigationRouter
  import io.github.nakulov.strata.screen.test.runScreenTest
  import io.kotest.core.spec.IsolationMode
  import io.kotest.core.spec.style.BehaviorSpec
  import io.kotest.matchers.shouldBe
  import io.mockk.mockk

  class LoginViewModelSpec : BehaviorSpec({
      isolationMode = IsolationMode.InstancePerRoot

      // Мок без заглушек: предупреждение экрана роняет тест.
      val logger = mockk<StrataScreenLogger>()
      val router = NoNavigationRouter(logger)

      given(name = "экран открыт") {
          `when` {
              val snapshot = runScreenTest(
                  router = router,
                  logger = logger,
                  viewModelSupplier = { LoginViewModel(LoginFeature()) },
              ) {
                  create()
              }
              then {
                  snapshot.viewState shouldBe LoginViewState(isHintShown = false)
              }
          }
      }

      given(name = "пояснение раскрыто") {
          `when` {
              val snapshot = runScreenTest(
                  router = router,
                  logger = logger,
                  viewModelSupplier = { LoginViewModel(LoginFeature()) },
              ) {
                  create()
                  viewModel.actions
                      .toggleHint()
              }
              then {
                  snapshot.viewState shouldBe LoginViewState(isHintShown = true)
              }
          }
      }

      given(name = "убийство процесса с раскрытым пояснением") {
          `when` {
              val snapshot = runScreenTest(
                  router = router,
                  logger = logger,
                  viewModelSupplier = { LoginViewModel(LoginFeature()) },
              ) {
                  create()
                  viewModel.actions
                      .toggleHint()
                  saveAndRecreate()
              }
              then {
                  snapshot.viewState shouldBe LoginViewState(isHintShown = true)
              }
          }
      }
  })
  ```
- [ ] 3. Минимальный код.
  `LoginActions.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.session.login.view

  import io.github.nakulov.strata.screen.view.ViewActions

  internal interface LoginActions : ViewActions {

      fun toggleHint()
  }
  ```
  `LoginViewState.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.session.login.view.model

  import io.github.nakulov.strata.screen.view.ViewState

  internal data class LoginViewState(
      val isHintShown: Boolean,
  ) : ViewState
  ```
  `LoginViewModel.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.session.login.viewmodel

  import io.github.nakulov.strata.core.accept
  import io.github.nakulov.strata.sample.session.login.feature.login.LoginFeature
  import io.github.nakulov.strata.sample.session.login.feature.login.model.LoginAction
  import io.github.nakulov.strata.sample.session.login.view.LoginActions
  import io.github.nakulov.strata.sample.session.login.view.model.LoginViewState
  import io.github.nakulov.strata.screen.news.NoEvents
  import io.github.nakulov.strata.screen.news.NoNavigationRouter
  import io.github.nakulov.strata.screen.viewmodel.StrataViewModel
  import io.github.nakulov.strata.screen.viewmodel.viewStateOf
  import kotlinx.coroutines.flow.StateFlow

  internal class LoginViewModel(
      private val feature: LoginFeature,
  ) : StrataViewModel<LoginViewState, NoEvents, LoginActions, NoNavigationRouter>(
      features = listOf(feature),
      eventClass = NoEvents::class,
  ),
      LoginActions {

      override val viewState: StateFlow<LoginViewState> = viewStateOf(feature) { state ->
          LoginViewState(isHintShown = state.isHintShown)
      }

      override val actions: LoginActions
          get() = this

      override fun toggleHint() {
          feature.accept(LoginAction.ToggleHint)
      }
  }
  ```
- [ ] 4. Запустить `./gradlew :sample:session:desktopTest --tests '*LoginViewModelSpec*'` — `BUILD SUCCESSFUL`
- [ ] 5. Запустить `./gradlew :sample:session:check` — `BUILD SUCCESSFUL`
- [ ] 6. Коммит — тест и код вместе

### Задача 5: Экран входа в приложении
- Изменить: `sample/session/build.gradle.kts` — Compose и UI-тесты
- Создать: `<main>/login/view/LoginView.kt` — отрисовка входа
- Создать: `<main>/login/LoginScreen.kt` — сборка экрана входа
- Создать: `<main>/SessionScreens.kt` — регистрация экранов модуля
- Создать: `<test>/SessionScreensSpec.kt`, `SessionScreensSpecData.kt` — вход целиком на десктопе
- Изменить: `<app>/navigation/DemoScreens.kt` — берёт экраны модуля

- [ ] 1. Зависимости в `sample/session/build.gradle.kts`: блок `sourceSets` целиком
  ```kotlin
  sourceSets {
      commonMain.dependencies {
          // ScreenFactory и Route — в API модуля: приложение кладёт фабрики в свой Screens.
          api(projects.strataNavigation)
          implementation(projects.strataCore)
          implementation(projects.strataScreen)
          implementation(libs.compose.foundation)
      }
      // UI-тесты Compose — только на десктопе: Android host-тестам нужен Robolectric.
      getByName(/* name = */ "desktopTest").dependencies {
          implementation(projects.strataCoreTest)
          implementation(projects.strataScreenTest)
          implementation(projects.strataNavigationTest)
          implementation(libs.kotestkit.serialization)
          implementation(libs.kotlinx.coroutines.test)
          implementation(libs.kotlinx.serialization.json)
          implementation(libs.compose.ui.test)
          implementation(compose.desktop.currentOs)
      }
  }
  ```
- [ ] 2. Тесты: раскрыть, спрятать, восстановить после убийства процесса.
  `SessionScreensSpecData.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.session

  const val LOGIN_TITLE_TEXT = "Вход: кнопка «Войти» на панели сверху"
  const val SHOW_HINT_TEXT = "Подробнее"
  const val HIDE_HINT_TEXT = "Скрыть"
  const val HINT_TEXT = "Вход — часть сессии: «Войти» меняет стек целиком, «назад» сюда не вернёт"
  ```
  `SessionScreensSpec.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.session

  import androidx.compose.ui.test.ExperimentalTestApi
  import androidx.compose.ui.test.onNodeWithText
  import androidx.compose.ui.test.performClick
  import androidx.compose.ui.test.runComposeUiTest
  import io.github.nakulov.kotestkit.then
  import io.github.nakulov.kotestkit.`when`
  import io.github.nakulov.strata.navigation.host.StrataNavHost
  import io.github.nakulov.strata.navigation.host.rememberNavigationHolder
  import io.github.nakulov.strata.navigation.log.StrataNavigationLogger
  import io.github.nakulov.strata.navigation.screen.Screens
  import io.github.nakulov.strata.navigation.test.process.TestProcess
  import io.github.nakulov.strata.navigation.test.testNavigationHolder
  import io.github.nakulov.strata.sample.session.login.router.LoginRoute
  import io.kotest.core.spec.IsolationMode
  import io.kotest.core.spec.style.BehaviorSpec
  import io.mockk.mockk
  import kotlinx.coroutines.Dispatchers
  import kotlinx.coroutines.ExperimentalCoroutinesApi
  import kotlinx.coroutines.test.UnconfinedTestDispatcher
  import kotlinx.coroutines.test.resetMain
  import kotlinx.coroutines.test.setMain

  @OptIn(ExperimentalTestApi::class, ExperimentalCoroutinesApi::class)
  class SessionScreensSpec : BehaviorSpec({
      isolationMode = IsolationMode.InstancePerRoot

      // Main нужен StrataView и viewModelScope; на десктопе его нет — подмена до теста, как в CounterScreenSpec.
      Dispatchers.setMain(UnconfinedTestDispatcher())
      afterSpec { Dispatchers.resetMain() }

      // Мок без заглушек: предупреждение держателя роняет тест.
      val logger = mockk<StrataNavigationLogger>()
      val holder = testNavigationHolder(
          Screens(createSessionScreens()),
          LoginRoute,
          logger,
      )

      given(name = "пояснение раскрыто") {
          `when` {
              runComposeUiTest {
                  setContent { StrataNavHost(holder) }
                  onNodeWithText(HINT_TEXT).assertDoesNotExist()
                  onNodeWithText(SHOW_HINT_TEXT).performClick()
                  waitForIdle()
                  then {
                      onNodeWithText(LOGIN_TITLE_TEXT).assertExists()
                      onNodeWithText(HINT_TEXT).assertExists()
                      onNodeWithText(SHOW_HINT_TEXT).assertDoesNotExist()
                  }
              }
          }
      }

      given(name = "пояснение раскрыто и спрятано") {
          `when` {
              runComposeUiTest {
                  setContent { StrataNavHost(holder) }
                  onNodeWithText(SHOW_HINT_TEXT).performClick()
                  waitForIdle()
                  onNodeWithText(HIDE_HINT_TEXT).performClick()
                  waitForIdle()
                  then {
                      onNodeWithText(HINT_TEXT).assertDoesNotExist()
                      onNodeWithText(SHOW_HINT_TEXT).assertExists()
                  }
              }
          }
      }

      given(name = "раскрытое пояснение после убийства процесса") {
          val process = TestProcess()
          `when` {
              runComposeUiTest {
                  setContent {
                      process.Content {
                          StrataNavHost(
                              rememberNavigationHolder(
                                  Screens(createSessionScreens()),
                                  LoginRoute,
                                  logger,
                              ),
                          )
                      }
                  }
                  onNodeWithText(SHOW_HINT_TEXT).performClick()
                  runOnIdle { process.restart() }
                  waitForIdle()
                  then {
                      onNodeWithText(HINT_TEXT).assertExists()
                  }
              }
          }
      }
  })
  ```
- [ ] 3. Минимальный код.
  `LoginView.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.session.login.view

  import androidx.compose.foundation.background
  import androidx.compose.foundation.clickable
  import androidx.compose.foundation.layout.Column
  import androidx.compose.foundation.layout.padding
  import androidx.compose.foundation.text.BasicText
  import androidx.compose.runtime.Composable
  import androidx.compose.ui.Modifier
  import androidx.compose.ui.graphics.Color
  import androidx.compose.ui.unit.dp
  import io.github.nakulov.strata.sample.session.login.view.model.LoginViewState
  import io.github.nakulov.strata.screen.news.NoEvents
  import io.github.nakulov.strata.screen.view.StrataView

  private const val SCREEN_PADDING = 16
  private const val TITLE = "Вход: кнопка «Войти» на панели сверху"
  private const val SHOW_HINT = "Подробнее"
  private const val HIDE_HINT = "Скрыть"
  private const val HINT = "Вход — часть сессии: «Войти» меняет стек целиком, «назад» сюда не вернёт"

  internal class LoginView : StrataView<LoginViewState, NoEvents, LoginActions>() {

      @Composable
      override fun Content(state: LoginViewState, actions: LoginActions) {
          val toggleLabel = if (state.isHintShown) HIDE_HINT else SHOW_HINT
          Column(
              modifier = Modifier.background(Color.White)
                  .padding(all = SCREEN_PADDING.dp),
          ) {
              BasicText(text = TITLE)
              BasicText(text = toggleLabel, modifier = Modifier.clickable { actions.toggleHint() })
              if (state.isHintShown) {
                  BasicText(text = HINT)
              }
          }
      }
  }
  ```
  `LoginScreen.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.session.login

  import io.github.nakulov.strata.navigation.holder.Navigator
  import io.github.nakulov.strata.sample.session.login.feature.login.LoginFeature
  import io.github.nakulov.strata.sample.session.login.view.LoginActions
  import io.github.nakulov.strata.sample.session.login.view.LoginView
  import io.github.nakulov.strata.sample.session.login.view.model.LoginViewState
  import io.github.nakulov.strata.sample.session.login.viewmodel.LoginViewModel
  import io.github.nakulov.strata.screen.host.StrataScreen
  import io.github.nakulov.strata.screen.log.StrataScreenLogger
  import io.github.nakulov.strata.screen.news.NoEvents
  import io.github.nakulov.strata.screen.news.NoNavigationRouter
  import io.github.nakulov.strata.screen.view.StrataView

  internal class LoginScreen :
      StrataScreen<LoginViewState, NoEvents, LoginActions, NoNavigationRouter, LoginViewModel>(
          viewModelClass = LoginViewModel::class,
      ) {

      override val view: StrataView<LoginViewState, NoEvents, LoginActions> = LoginView()

      override fun createViewModel(): LoginViewModel {
          return LoginViewModel(LoginFeature())
      }

      override fun createRouter(navigator: Navigator, logger: StrataScreenLogger): NoNavigationRouter {
          return NoNavigationRouter(logger)
      }
  }
  ```
  `SessionScreens.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.session

  import androidx.compose.runtime.remember
  import io.github.nakulov.strata.navigation.screen.ScreenFactory
  import io.github.nakulov.strata.navigation.screen.screen
  import io.github.nakulov.strata.sample.session.login.LoginScreen
  import io.github.nakulov.strata.sample.session.login.router.LoginRoute

  /**
   * Экраны сессии для `Screens` приложения: вход открывается маршрутом [LoginRoute]. Панель с кнопкой «Войти»
   * показывает Activity приложения над стеком.
   */
  fun createSessionScreens(): Set<ScreenFactory<*>> {
      return setOf(
          screen<LoginRoute> { _ ->
              val loginScreen = remember { LoginScreen() }
              loginScreen.Content()
          },
      )
  }
  ```
- [ ] 4. Запустить `./gradlew :sample:session:desktopTest --tests '*SessionScreensSpec*'` — `BUILD SUCCESSFUL`
- [ ] 5. Подключить экран в `DemoScreens.kt`: удалить `LOGIN_TITLE`, функцию `createLoginScreen()`, её вызов в `demoScreens` и импорт `LoginRoute`; на место импорта — `createSessionScreens`:
  ```kotlin
  import io.github.nakulov.strata.sample.session.createSessionScreens
  ```
  ```kotlin
  val sampleScreens = createTabsScreens() + createWizardScreens() + createSheetScreens() +
      createListDetailScreens() + createSessionScreens()
  ```
- [ ] 6. Запустить `./gradlew :sample:session:check :sample:app-android:assembleDebug` — `BUILD SUCCESSFUL`
- [ ] 7. Коммит — тесты и код вместе

### Приёмка
- [ ] Запустить `./gradlew :sample:session:check :sample:app-android:assembleDebug` — `BUILD SUCCESSFUL`
- [ ] Что даёт этот PR — проверено: приложение открывает вход из `createSessionScreens()`
- [ ] Крайние случаи обработаны: повторное касание прячет пояснение; убийство процесса сохраняет раскрытие

## PR 3: сессия живёт в модуле `sample/session`
**Объём:** 14 файлов сессии из `app-android` (7 — без правок, в лимит не входят), тесты, `MainActivity.kt`, `screen-layout.md`; ≈ 19 файлов

Правило переноса для задач 6–9:
- файлы переносит `git mv`: история сохраняется;
- в перенесённых файлах и в оставшихся файлах `app-android` префикс `io.github.nakulov.strata.sample.app.android.session.` перенесённого пакета меняется на `io.github.nakulov.strata.sample.session.main.` в `package` и `import`; сама `MainActivity` свой `package` не меняет;
- импорты — по алфавиту, иначе detekt (`ImportOrdering`) роняет `check`.

### Задача 6: View сессии
- Изменить: `sample/session/build.gradle.kts` — `strata-core` и `strata-screen` в API модуля
- Перенести: `<app>/session/view/` → `<main>/main/view/` — `SessionActions.kt`, `SessionView.kt`, `model/SessionViewState.kt`
- Изменить: `<app>/session/MainActivity.kt` — стратегии сцен; `<app>/session/router/SessionRouter.kt`, `<app>/session/viewmodel/SessionViewModel.kt` — импорты
- Создать: `<test>/main/view/SessionViewSpec.kt`, `SessionViewSpecData.kt` — панель, попап, стек под панелью

- [ ] 1. В `commonMain` файла `sample/session/build.gradle.kts` заменить три строки зависимостей Strata:
  ```kotlin
  // ScreenFactory, Route и базовые классы сессии — в API модуля: приложение кладёт фабрики в свой Screens и
  // собирает сессию в своей Activity.
  api(projects.strataCore)
  api(projects.strataNavigation)
  api(projects.strataScreen)
  ```
- [ ] 2. Тест под новую сигнатуру `SessionView`.
  `SessionViewSpecData.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.session.main.view

  import io.github.nakulov.strata.sample.session.main.view.model.SessionViewState

  const val SIGN_IN_TEXT = "Войти"
  const val SIGN_OUT_TEXT = "Выйти"
  const val SHOW_ERROR_TEXT = "Показать ошибку"
  const val PAY_TEXT = "Оплатить заказ"
  const val DISMISS_ERROR_TEXT = "Закрыть"
  const val CREATED_ENTRY = "onCreate"
  const val ERROR_TEXT = "Сбой"
  const val LOGIN_TITLE_TEXT = "Вход: кнопка «Войти» на панели сверху"

  fun makeSignedOutViewState(): SessionViewState {
      return SessionViewState(isSignedIn = false, history = listOf(CREATED_ENTRY))
  }

  fun makeSignedInViewState(): SessionViewState {
      return SessionViewState(isSignedIn = true, history = emptyList())
  }

  fun makeErrorViewState(): SessionViewState {
      return SessionViewState(
          isSignedIn = false,
          history = emptyList(),
          error = ERROR_TEXT,
      )
  }
  ```
  `SessionViewSpec.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.session.main.view

  import androidx.compose.ui.geometry.Offset
  import androidx.compose.ui.test.ExperimentalTestApi
  import androidx.compose.ui.test.click
  import androidx.compose.ui.test.onNodeWithText
  import androidx.compose.ui.test.onRoot
  import androidx.compose.ui.test.performClick
  import androidx.compose.ui.test.performTouchInput
  import androidx.compose.ui.test.runComposeUiTest
  import io.github.nakulov.kotestkit.then
  import io.github.nakulov.kotestkit.`when`
  import io.github.nakulov.strata.navigation.log.StrataNavigationLogger
  import io.github.nakulov.strata.navigation.screen.Screens
  import io.github.nakulov.strata.navigation.test.testNavigationHolder
  import io.github.nakulov.strata.sample.session.createSessionScreens
  import io.github.nakulov.strata.sample.session.login.router.LoginRoute
  import io.kotest.core.spec.IsolationMode
  import io.kotest.core.spec.style.BehaviorSpec
  import io.mockk.excludeRecords
  import io.mockk.mockk
  import io.mockk.verifySequence
  import kotlinx.coroutines.Dispatchers
  import kotlinx.coroutines.ExperimentalCoroutinesApi
  import kotlinx.coroutines.test.UnconfinedTestDispatcher
  import kotlinx.coroutines.test.resetMain
  import kotlinx.coroutines.test.setMain

  @OptIn(ExperimentalTestApi::class, ExperimentalCoroutinesApi::class)
  class SessionViewSpec : BehaviorSpec({
      isolationMode = IsolationMode.InstancePerRoot

      // Main нужен экрану входа под панелью; на десктопе его нет — подмена до теста, как в CounterScreenSpec.
      Dispatchers.setMain(UnconfinedTestDispatcher())
      afterSpec { Dispatchers.resetMain() }

      val actions = mockk<SessionActions>(relaxUnitFun = true)
      // Действия — параметр composable: Compose сравнивает их equals, это не вызов действия.
      excludeRecords { actions.equals(any()) }
      // Мок без заглушек: предупреждение держателя роняет тест.
      val logger = mockk<StrataNavigationLogger>()
      val holder = testNavigationHolder(
          Screens(createSessionScreens()),
          LoginRoute,
          logger,
      )
      val view = SessionView(holder, sceneStrategiesSupplier = { emptyList() })

      given(name = "вход не выполнен, нажато «Войти»") {
          `when` {
              runComposeUiTest {
                  setContent { view.Content(makeSignedOutViewState(), actions) }
                  onNodeWithText(SIGN_IN_TEXT).performClick()
                  waitForIdle()
                  then {
                      onNodeWithText(SIGN_OUT_TEXT).assertDoesNotExist()
                      onNodeWithText(CREATED_ENTRY).assertExists()
                      onNodeWithText(LOGIN_TITLE_TEXT).assertExists()
                      verifySequence { actions.signIn() }
                  }
              }
          }
      }

      given(name = "вход выполнен, нажато «Выйти»") {
          `when` {
              runComposeUiTest {
                  setContent { view.Content(makeSignedInViewState(), actions) }
                  onNodeWithText(SIGN_OUT_TEXT).performClick()
                  waitForIdle()
                  then {
                      onNodeWithText(SIGN_IN_TEXT).assertDoesNotExist()
                      verifySequence { actions.signOut() }
                  }
              }
          }
      }

      given(name = "нажаты «Показать ошибку» и «Оплатить заказ»") {
          `when` {
              runComposeUiTest {
                  setContent { view.Content(makeSignedInViewState(), actions) }
                  onNodeWithText(SHOW_ERROR_TEXT).performClick()
                  onNodeWithText(PAY_TEXT).performClick()
                  waitForIdle()
                  then {
                      onNodeWithText(DISMISS_ERROR_TEXT).assertDoesNotExist()
                      verifySequence {
                          actions.showError()
                          actions.pay()
                      }
                  }
              }
          }
      }

      given(name = "попап ошибки закрыт кнопкой") {
          `when` {
              runComposeUiTest {
                  setContent { view.Content(makeErrorViewState(), actions) }
                  onNodeWithText(DISMISS_ERROR_TEXT).performClick()
                  waitForIdle()
                  then {
                      onNodeWithText(ERROR_TEXT).assertExists()
                      onNodeWithText(LOGIN_TITLE_TEXT).assertExists()
                      verifySequence { actions.dismissError() }
                  }
              }
          }
      }

      given(name = "попап ошибки закрыт касанием вне него") {
          `when` {
              runComposeUiTest {
                  setContent { view.Content(makeErrorViewState(), actions) }
                  onRoot().performTouchInput { click(position = Offset.Zero) }
                  waitForIdle()
                  then {
                      verifySequence { actions.dismissError() }
                  }
              }
          }
      }
  })
  ```
- [ ] 3. Перенести файлы — по одной команде:
  - `mkdir -p sample/session/src/commonMain/kotlin/io/github/nakulov/strata/sample/session/main`
  - `git mv sample/app-android/src/main/kotlin/io/github/nakulov/strata/sample/app/android/session/view sample/session/src/commonMain/kotlin/io/github/nakulov/strata/sample/session/main/view`
- [ ] 4. Сменить `package` и `import` по правилу переноса: `SessionActions.kt`, `SessionView.kt`, `SessionViewState.kt`, а в `app-android` — импорты `SessionActions`, `SessionView`, `SessionViewState` в `MainActivity.kt`, `SessionRouter.kt`, `SessionViewModel.kt`
- [ ] 5. Стратегии сцен — от приложения. В `SessionView.kt` удалить импорты `rememberListDetailStrategy` и `rememberBottomSheetStrategy`, добавить импорты, заменить конструктор и вызов `StrataNavHost`:
  ```kotlin
  import androidx.navigation3.scene.SceneStrategy
  import io.github.nakulov.strata.navigation.Route
  ```
  ```kotlin
  // View Activity: панель сессии и журнал, стек под ними, попап ошибки поверх всего. Попап — не запись стека:
  // экраны под ним видны и onHidden не получают; касание вне попапа закрывает его. Стратегии сцен передаёт
  // приложение: они нужны его экранам, а не сессии.
  class SessionView(
      private val holder: NavigationHolder,
      private val sceneStrategiesSupplier: @Composable () -> List<SceneStrategy<Route>>,
  ) : StrataView<SessionViewState, NoEvents, SessionActions>() {
  ```
  ```kotlin
  StrataNavHost(
      holder,
      modifier = Modifier.weight(weight = 1f),
      sceneStrategies = sceneStrategiesSupplier(),
  )
  ```
  В `MainActivity.kt` добавить импорты и заменить `createView`:
  ```kotlin
  import io.github.nakulov.strata.navigation.adaptive.scene.rememberListDetailStrategy
  import io.github.nakulov.strata.navigation.material3.scene.rememberBottomSheetStrategy
  ```
  ```kotlin
  override fun createView(holder: NavigationHolder): StrataView<SessionViewState, NoEvents, SessionActions> {
      return SessionView(
          holder,
          sceneStrategiesSupplier = { listOf(rememberListDetailStrategy(), rememberBottomSheetStrategy()) },
      )
  }
  ```
- [ ] 6. Запустить `./gradlew :sample:session:desktopTest --tests '*SessionViewSpec*'` — `BUILD SUCCESSFUL`
- [ ] 7. Запустить `./gradlew :sample:session:check :sample:app-android:assembleDebug` — `BUILD SUCCESSFUL`
- [ ] 8. Коммит — тесты и код вместе

### Задача 7: Router сессии
- Перенести: `<app>/session/router/` → `<main>/main/router/` — `SessionRouter.kt`, `SessionNavigation.kt`, `PaymentLauncher.kt`
- Изменить: `<app>/session/MainActivity.kt` — маршрут главного экрана; `<app>/session/feature/session/SessionFeature.kt`, `<app>/session/viewmodel/SessionViewModel.kt` — импорты
- Создать: `<test>/main/router/SessionRouterSpec.kt` — переходы сессии

- [ ] 1. Тест под новую сигнатуру `SessionRouter`
  ```kotlin
  package io.github.nakulov.strata.sample.session.main.router

  import io.github.nakulov.kotestkit.case
  import io.github.nakulov.kotestkit.then
  import io.github.nakulov.kotestkit.`when`
  import io.github.nakulov.kotestkit.withGivens
  import io.github.nakulov.strata.navigation.Route
  import io.github.nakulov.strata.navigation.command.CommandResult
  import io.github.nakulov.strata.navigation.command.NavigationCommand
  import io.github.nakulov.strata.navigation.holder.NavigationHolder
  import io.github.nakulov.strata.sample.session.login.router.LoginRoute
  import io.github.nakulov.strata.screen.log.StrataScreenLogger
  import io.kotest.core.spec.IsolationMode
  import io.kotest.core.spec.style.BehaviorSpec
  import io.mockk.confirmVerified
  import io.mockk.every
  import io.mockk.mockk
  import io.mockk.verifySequence

  class SessionRouterSpec : BehaviorSpec({
      isolationMode = IsolationMode.InstancePerRoot

      // Мок без заглушек: предупреждение экрана роняет тест.
      val logger = mockk<StrataScreenLogger>()
      val homeRoute = mockk<Route>()
      val holder = mockk<NavigationHolder> {
          every { execute(any()) } returns CommandResult.Executed
      }
      val paymentLauncher = mockk<PaymentLauncher>(relaxUnitFun = true)
      val router = SessionRouter(
          holder = holder,
          homeRoute = homeRoute,
          paymentLauncher = paymentLauncher,
          logger = logger,
      )

      withGivens(
          nameFn = { case -> "переход: ${case.arg1}" },
          case(arg1 = SessionNavigation.OpenHome, arg2 = homeRoute),
          case(arg1 = SessionNavigation.OpenLogin, arg2 = LoginRoute),
      ) { navigation, expected ->
          `when` {
              router.onNavigation(navigation)
              then {
                  verifySequence { holder.execute(NavigationCommand.NewStack(routes = listOf(expected))) }
                  confirmVerified(paymentLauncher)
              }
          }
      }

      given(name = "открыта оплата") {
          `when` {
              router.onNavigation(SessionNavigation.OpenPayment(orderId = 7L))
              then {
                  verifySequence { paymentLauncher.open(orderId = 7L) }
                  confirmVerified(holder)
              }
          }
      }
  })
  ```
- [ ] 2. Перенести файлы: `git mv sample/app-android/src/main/kotlin/io/github/nakulov/strata/sample/app/android/session/router sample/session/src/commonMain/kotlin/io/github/nakulov/strata/sample/session/main/router`
- [ ] 3. Сменить `package` и `import` по правилу переноса: `SessionNavigation.kt`, `PaymentLauncher.kt`, а в `app-android` — импорты `SessionNavigation` в `SessionFeature.kt`, `SessionRouter` в `SessionViewModel.kt` и `MainActivity.kt`
- [ ] 4. `SessionRouter.kt` целиком:
  ```kotlin
  package io.github.nakulov.strata.sample.session.main.router

  import io.github.nakulov.strata.navigation.Route
  import io.github.nakulov.strata.navigation.command.NavigationCommand
  import io.github.nakulov.strata.navigation.holder.NavigationHolder
  import io.github.nakulov.strata.sample.session.login.router.LoginRoute
  import io.github.nakulov.strata.sample.session.main.view.SessionActions
  import io.github.nakulov.strata.screen.log.StrataScreenLogger
  import io.github.nakulov.strata.screen.news.Router

  // Router Activity: записи стека у неё нет — команды идут корню держателя. Главный экран передаёт приложение: модуль
  // его экранов не знает.
  class SessionRouter(
      private val holder: NavigationHolder,
      private val homeRoute: Route,
      private val paymentLauncher: PaymentLauncher,
      logger: StrataScreenLogger,
  ) : Router<SessionNavigation, SessionActions>(
      navigationClass = SessionNavigation::class,
      logger = logger,
  ) {

      override fun onNavigation(news: SessionNavigation) {
          when (news) {
              is SessionNavigation.OpenHome -> openStack(homeRoute)
              is SessionNavigation.OpenLogin -> openStack(LoginRoute)
              is SessionNavigation.OpenPayment -> paymentLauncher.open(news.orderId)
          }
      }

      private fun openStack(route: Route) {
          holder.execute(NavigationCommand.NewStack(routes = listOf(route)))
      }
  }
  ```
  В `MainActivity.kt` вернуть импорт `io.github.nakulov.strata.sample.app.android.navigation.DemoRoute` и заменить вызов:
  ```kotlin
  return SessionRouter(
      holder = holder,
      homeRoute = DemoRoute.Home,
      paymentLauncher = { orderId -> paymentLauncher.launch(orderId) },
      logger = logger,
  )
  ```
- [ ] 5. Запустить `./gradlew :sample:session:desktopTest --tests '*SessionRouterSpec*'` — `BUILD SUCCESSFUL`
- [ ] 6. Запустить `./gradlew :sample:session:check :sample:app-android:assembleDebug` — `BUILD SUCCESSFUL`
- [ ] 7. Коммит — тест и код вместе

### Задача 8: Фича сессии
- Перенести: `<app>/session/feature/` → `<main>/main/feature/` — 7 файлов `feature/session/`
- Изменить: `<app>/session/viewmodel/SessionViewModel.kt`, `<app>/session/MainActivity.kt` — импорты
- Создать: `<test>/main/feature/session/SessionFeatureSpec.kt`, `SessionFeatureSpecData.kt` — логика сессии
- Создать: `<test>/main/feature/session/saving/SessionSaverSpec.kt`, `SessionSaverSpecData.kt` — сохранение сессии

- [ ] 1. Тесты.
  `SessionFeatureSpecData.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.session.main.feature.session

  const val CREATED_ENTRY = "onCreate"
  const val ERROR_TEXT = "Сбой"
  ```
  `SessionFeatureSpec.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.session.main.feature.session

  import io.github.nakulov.kotestkit.case
  import io.github.nakulov.kotestkit.then
  import io.github.nakulov.kotestkit.`when`
  import io.github.nakulov.kotestkit.withGivens
  import io.github.nakulov.strata.core.accept
  import io.github.nakulov.strata.core.test.test
  import io.github.nakulov.strata.sample.session.main.feature.session.model.SessionAction
  import io.github.nakulov.strata.sample.session.main.feature.session.model.SessionState
  import io.github.nakulov.strata.sample.session.main.router.SessionNavigation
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
  class SessionFeatureSpec : BehaviorSpec({
      isolationMode = IsolationMode.InstancePerRoot

      val newsConsumer = mockk<(List<SessionNavigation>) -> Unit> {
          justRun { this@mockk(any()) }
      }
      val feature = SessionFeature()

      withGivens(
          nameFn = { case -> "переход по действию: ${case.arg1}" },
          case(arg1 = SessionAction.SignIn, arg2 = SessionNavigation.OpenHome),
          case(arg1 = SessionAction.SignOut, arg2 = SessionNavigation.OpenLogin),
          case(arg1 = SessionAction.Pay(orderId = 7L), arg2 = SessionNavigation.OpenPayment(orderId = 7L)),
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

      withGivens(
          nameFn = { case -> "состояние после действия: ${case.arg1}" },
          case(
              arg1 = SessionAction.SignIn,
              arg2 = SessionState(isSignedIn = true, history = emptyList()),
          ),
          case(
              arg1 = SessionAction.ShowError(message = ERROR_TEXT),
              arg2 = SessionState(
                  isSignedIn = false,
                  history = emptyList(),
                  error = ERROR_TEXT,
              ),
          ),
          case(
              arg1 = SessionAction.Record(entry = CREATED_ENTRY),
              arg2 = SessionState(isSignedIn = false, history = listOf(CREATED_ENTRY)),
          ),
          case(
              arg1 = SessionAction.Pay(orderId = 7L),
              arg2 = SessionState(isSignedIn = false, history = emptyList()),
          ),
      ) { action, expected ->
          `when` {
              runTest {
                  feature.test(this) { _ ->
                      accept(action)
                      advanceUntilIdle()
                  }
              }
              then {
                  feature.state
                      .value shouldBe expected
              }
          }
      }

      given(name = "вход, затем выход") {
          `when` {
              runTest {
                  feature.test(this) { _ ->
                      accept(SessionAction.SignIn)
                      accept(SessionAction.SignOut)
                      advanceUntilIdle()
                  }
              }
              then {
                  feature.state
                      .value shouldBe SessionState(isSignedIn = false, history = emptyList())
              }
          }
      }

      given(name = "ошибка показана и закрыта") {
          `when` {
              runTest {
                  feature.test(this) { news ->
                      accept(SessionAction.ShowError(message = ERROR_TEXT))
                      accept(SessionAction.DismissError)
                      advanceUntilIdle()
                      newsConsumer(news)
                  }
              }
              then {
                  verifySequence { newsConsumer(emptyList()) }
                  feature.state
                      .value shouldBe SessionState(isSignedIn = false, history = emptyList())
              }
          }
      }
  })
  ```
  `SessionSaverSpecData.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.session.main.feature.session.saving

  const val CREATED_ENTRY = "onCreate"
  const val ERROR_TEXT = "Сбой"
  ```
  `SessionSaverSpec.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.session.main.feature.session.saving

  import io.github.nakulov.kotestkit.TestOptions
  import io.github.nakulov.kotestkit.shouldReturnTest
  import io.github.nakulov.strata.sample.session.main.feature.session.model.SessionState
  import io.kotest.core.spec.style.BehaviorSpec

  class SessionSaverSpec : BehaviorSpec({
      val saver = SessionSaver()

      shouldReturnTest(
          expected = SessionSaved(isSignedIn = true),
          options = TestOptions(name = "save отдаёт только вход"),
      ) {
          saver.save(
              SessionState(
                  isSignedIn = true,
                  history = listOf(CREATED_ENTRY),
                  error = ERROR_TEXT,
              ),
          )
      }

      shouldReturnTest(
          expected = SessionState(isSignedIn = true, history = emptyList()),
          options = TestOptions(name = "restore берёт сохранённый вход"),
      ) {
          saver.restore(
              initial = SessionState(isSignedIn = false, history = emptyList()),
              saved = SessionSaved(isSignedIn = true),
          )
      }
  })
  ```
- [ ] 2. Перенести файлы: `git mv sample/app-android/src/main/kotlin/io/github/nakulov/strata/sample/app/android/session/feature sample/session/src/commonMain/kotlin/io/github/nakulov/strata/sample/session/main/feature`
- [ ] 3. Сменить `package` и `import` по правилу переноса во всех 7 файлах, а в `app-android` — импорты `SessionFeature`, `SessionAction` в `SessionViewModel.kt` и `SessionFeature` в `MainActivity.kt`
- [ ] 4. Сузить видимость — первые строки объявлений:
  ```kotlin
  internal class SessionActor : Actor<SessionAction, SessionState, SessionAction>() {
  ```
  ```kotlin
  internal object SessionReducer : Reducer<SessionState, SessionAction> {
  ```
  ```kotlin
  internal class SessionSaver : Saver<SessionState, SessionSaved>(serializer<SessionSaved>()) {
  ```
  ```kotlin
  internal data class SessionSaved(
  ```
  В `SessionFeature.kt` объявление — в форме, которую требует detekt (`ClassSignature`), как в `SheetHomeFeature.kt`:
  ```kotlin
  // Сессия Activity: вход и выход меняют стек целиком (News → NewStack), ошибка — попап поверх стека.
  class SessionFeature :
      Feature<SessionAction, SessionState, SessionAction, SessionNavigation>(
          initialState = SessionState(isSignedIn = false, history = emptyList()),
          actor = SessionActor(),
          reducer = SessionReducer,
          postProcessor = { _, effect ->
              when (effect) {
                  is SessionAction.SignIn -> listOf(Reaction.Out(news = SessionNavigation.OpenHome))
                  is SessionAction.SignOut -> listOf(Reaction.Out(news = SessionNavigation.OpenLogin))
                  is SessionAction.Pay -> listOf(Reaction.Out(SessionNavigation.OpenPayment(orderId = effect.orderId)))
                  else -> emptyList()
              }
          },
          saver = SessionSaver(),
      )
  ```
- [ ] 5. Запустить `./gradlew :sample:session:desktopTest --tests '*SessionFeatureSpec*' --tests '*SessionSaverSpec*'` — `BUILD SUCCESSFUL`
- [ ] 6. Запустить `./gradlew :sample:session:check :sample:app-android:assembleDebug` — `BUILD SUCCESSFUL`
- [ ] 7. Коммит — тесты и код вместе

### Задача 9: ViewModel сессии
- Перенести: `<app>/session/viewmodel/` → `<main>/main/viewmodel/` — `SessionViewModel.kt`
- Изменить: `<app>/session/MainActivity.kt` — импорт
- Создать: `<test>/main/viewmodel/SessionViewModelSpec.kt`, `SessionViewModelSpecData.kt` — сессия с настоящими фичей и Router

- [ ] 1. Тест: вход и выход, попап, оплата, видимость, убийство процесса.
  `SessionViewModelSpecData.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.session.main.viewmodel

  const val CREATED_ENTRY = "onCreate"
  ```
  `SessionViewModelSpec.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.session.main.viewmodel

  import io.github.nakulov.kotestkit.case
  import io.github.nakulov.kotestkit.then
  import io.github.nakulov.kotestkit.`when`
  import io.github.nakulov.kotestkit.withGivens
  import io.github.nakulov.strata.navigation.Route
  import io.github.nakulov.strata.navigation.command.CommandResult
  import io.github.nakulov.strata.navigation.command.NavigationCommand
  import io.github.nakulov.strata.navigation.holder.NavigationHolder
  import io.github.nakulov.strata.sample.session.login.router.LoginRoute
  import io.github.nakulov.strata.sample.session.main.feature.session.SessionFeature
  import io.github.nakulov.strata.sample.session.main.router.PaymentLauncher
  import io.github.nakulov.strata.sample.session.main.router.SessionRouter
  import io.github.nakulov.strata.sample.session.main.view.model.SessionViewState
  import io.github.nakulov.strata.screen.log.StrataScreenLogger
  import io.github.nakulov.strata.screen.test.runScreenTest
  import io.github.nakulov.strata.screen.viewmodel.VisibilityReason
  import io.kotest.core.spec.IsolationMode
  import io.kotest.core.spec.style.BehaviorSpec
  import io.kotest.matchers.shouldBe
  import io.mockk.every
  import io.mockk.mockk
  import io.mockk.verifySequence

  class SessionViewModelSpec : BehaviorSpec({
      isolationMode = IsolationMode.InstancePerRoot

      // Мок без заглушек: предупреждение экрана роняет тест.
      val logger = mockk<StrataScreenLogger>()
      val homeRoute = mockk<Route>()
      val holder = mockk<NavigationHolder> {
          every { execute(any()) } returns CommandResult.Executed
      }
      val paymentLauncher = mockk<PaymentLauncher>(relaxUnitFun = true)
      val router = SessionRouter(
          holder = holder,
          homeRoute = homeRoute,
          paymentLauncher = paymentLauncher,
          logger = logger,
      )

      given(name = "вход, затем выход") {
          `when` {
              val snapshot = runScreenTest(
                  router = router,
                  logger = logger,
                  viewModelSupplier = { SessionViewModel(SessionFeature()) },
              ) {
                  create()
                  viewModel.actions
                      .signIn()
                  viewModel.actions
                      .signOut()
              }
              then {
                  snapshot.viewState shouldBe SessionViewState(isSignedIn = false, history = listOf(CREATED_ENTRY))
                  verifySequence {
                      holder.execute(NavigationCommand.NewStack(routes = listOf(homeRoute)))
                      holder.execute(NavigationCommand.NewStack(routes = listOf(LoginRoute)))
                  }
              }
          }
      }

      given(name = "ошибка показана") {
          `when` {
              val snapshot = runScreenTest(
                  router = router,
                  logger = logger,
                  viewModelSupplier = { SessionViewModel(SessionFeature()) },
              ) {
                  create()
                  viewModel.showError()
              }
              then {
                  snapshot.viewState shouldBe SessionViewState(
                      isSignedIn = false,
                      history = listOf(CREATED_ENTRY),
                      error = "Сервис недоступен — попробуйте позже",
                  )
              }
          }
      }

      given(name = "ошибка показана и закрыта") {
          `when` {
              val snapshot = runScreenTest(
                  router = router,
                  logger = logger,
                  viewModelSupplier = { SessionViewModel(SessionFeature()) },
              ) {
                  create()
                  viewModel.showError()
                  viewModel.dismissError()
              }
              then {
                  snapshot.viewState shouldBe SessionViewState(isSignedIn = false, history = listOf(CREATED_ENTRY))
              }
          }
      }

      given(name = "нажато «Оплатить заказ»") {
          `when` {
              runScreenTest(
                  router = router,
                  logger = logger,
                  viewModelSupplier = { SessionViewModel(SessionFeature()) },
              ) {
                  create()
                  viewModel.pay()
              }
              then {
                  verifySequence { paymentLauncher.open(orderId = 7L) }
              }
          }
      }

      withGivens(
          nameFn = { case -> "результат оплаты: ${case.arg1}" },
          case(arg1 = 7L, arg2 = "оплачен заказ 7"),
          case(arg1 = null, arg2 = "оплата отменена"),
      ) { paidOrderId, expected ->
          `when` {
              val snapshot = runScreenTest(
                  router = router,
                  logger = logger,
                  viewModelSupplier = { SessionViewModel(SessionFeature()) },
              ) {
                  create()
                  viewModel.applyPayment(paidOrderId)
              }
              then {
                  snapshot.viewState shouldBe SessionViewState(
                      isSignedIn = false,
                      history = listOf(CREATED_ENTRY, expected),
                  )
              }
          }
      }

      given(name = "экран показан и скрыт") {
          `when` {
              val snapshot = runScreenTest(
                  router = router,
                  logger = logger,
                  viewModelSupplier = { SessionViewModel(SessionFeature()) },
              ) {
                  create()
                  visible()
                  hidden(VisibilityReason.AppForeground)
              }
              then {
                  snapshot.viewState shouldBe SessionViewState(
                      isSignedIn = false,
                      history = listOf(
                          CREATED_ENTRY,
                          "onVisible(Navigation)",
                          "onHidden(AppForeground)",
                      ),
                  )
              }
          }
      }

      given(name = "убийство процесса после входа") {
          `when` {
              val snapshot = runScreenTest(
                  router = router,
                  logger = logger,
                  viewModelSupplier = { SessionViewModel(SessionFeature()) },
              ) {
                  create()
                  viewModel.signIn()
                  saveAndRecreate()
              }
              then {
                  // Журнал начинается заново: сохраняется только вход.
                  snapshot.viewState shouldBe SessionViewState(isSignedIn = true, history = listOf(CREATED_ENTRY))
              }
          }
      }
  })
  ```
- [ ] 2. Перенести файл: `git mv sample/app-android/src/main/kotlin/io/github/nakulov/strata/sample/app/android/session/viewmodel sample/session/src/commonMain/kotlin/io/github/nakulov/strata/sample/session/main/viewmodel`
- [ ] 3. Сменить `package` в `SessionViewModel.kt` и импорт `SessionViewModel` в `MainActivity.kt` по правилу переноса
- [ ] 4. Запустить `./gradlew :sample:session:desktopTest --tests '*SessionViewModelSpec*'` — `BUILD SUCCESSFUL`
- [ ] 5. Запустить `./gradlew :sample:session:check :sample:app-android:assembleDebug` — `BUILD SUCCESSFUL`
- [ ] 6. Коммит — тест и код вместе

### Задача 10: Исключение для Activity приложения в SCREEN-2
- Изменить: `docs/project/screen-layout.md:77` — где лежит Activity, которая собирает экраны всего приложения

Тест: не применим — документация.

- [ ] 1. В SCREEN-2 после пункта «В корне папки — `Screen` или `Activity`…» добавить пункт:
  ```markdown
  - Исключение — Activity, которая собирает экраны всего приложения: она лежит в модуле приложения, а фича, Router, View и ViewModel её экрана — в фича-модуле. Иначе фича-модуль зависел бы от остальных (SCREEN-1).
  ```
- [ ] 2. Коммит

### Приёмка
- [ ] Запустить `./gradlew :sample:session:check :sample:app-android:assembleDebug` — `BUILD SUCCESSFUL`
- [ ] Что даёт этот PR — проверено: в `<app>/session/` остался только `MainActivity.kt`
- [ ] Крайние случаи обработаны: отмена оплаты, касание вне попапа, убийство процесса после входа
- [ ] Критерии цели из «Обзора» — по пунктам; ручная проверка — в «После завершения»
- [ ] Документация: `docs/project/screen-layout.md` — исключение SCREEN-2 на месте

## Открыто
- Нет

## После завершения
Ручная проверка `app-android` на Android: связку `MainActivity` автотесты не проверяют.
- Вход и выход: «Войти» открывает главный экран, «Выйти» возвращает вход со свёрнутым пояснением
- «Назад» после входа закрывает приложение, а не возвращает на вход
- Оплата и отмена: в журнале панели появляется «оплачен заказ 7» и «оплата отменена»
- Поворот и убийство процесса с раскрытым пояснением: пояснение остаётся раскрытым
- Пример «список и деталь» на широком экране: две панели рядом
- Пример sheet: экран открывается шторкой, а не на всё окно
