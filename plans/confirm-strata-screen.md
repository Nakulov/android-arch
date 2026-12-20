# Подтверждение оплаты работает на StrataScreen

**Цель:** экран подтверждения оплаты — `StrataScreen` со своей фичей: «Подробнее» раскрывает пояснение, «Скрыть» прячет.
**Архитектура:** экран `confirm/` повторяет по форме экран входа `sample/session/.../login/`: фича с `Saver`, ViewModel, View, `NoNavigationRouter`. Экраны собственного стека `PaymentActivity` перечисляет `createPaymentScreens()` в `main/`, её вызывают Activity и тесты.
**Стек:** Kotlin Multiplatform, Compose, Strata (`strata-core`, `strata-navigation`, `strata-screen`), kotlinx.serialization, Kotest, KotestKit, MockK.

Пути сокращены:
- `<main>` = `sample/payment/src/commonMain/kotlin/io/github/nakulov/strata/sample/payment`
- `<android>` = `sample/payment/src/androidMain/kotlin/io/github/nakulov/strata/sample/payment`
- `<test>` = `sample/payment/src/desktopTest/kotlin/io/github/nakulov/strata/sample/payment`

---

## Ограничения
- Не трогать: `<main>/main/view/PaymentView.kt` — кнопки «Оплатить» и «Отменить» остаются на панели.
- Не менять `@SerialName("payment")` у маршрута — имя лежит в сохранённом стеке пользователя.
- Не менять сценарии `PaymentViewSpec` — меняются только источник экранов и подмена `Dispatchers.Main`.
- Не снижать `coverageMinBound = 100`.
<!-- Упёрся в ограничение — остановись, новый круг обсуждения с пользователем. -->

## Обзор
- Что реализуется: экран подтверждения со своей фичей, регистрация экранов стека оплаты одной функцией.
- Какую проблему решает, что даёт: в модуле `sample/payment` остаётся один способ писать экран; настоящая регистрация экранов проверяется автотестами.
- Как встраивается: `PaymentActivity` открывает `ConfirmRoute` в своём стеке, панель `PaymentView` над ним не меняется.
- Критерии цели:
  - «Подробнее» раскрывает пояснение, «Скрыть» прячет;
  - раскрытое пояснение переживает убийство процесса;
  - `PaymentConfirm` и `PaymentRoute` в коде не осталось;
  - `./gradlew :sample:payment:check` зелёный, порог покрытия 100.

## Контекст
- Задействованные файлы:
  - `<main>/confirm/PaymentConfirm.kt` — нынешний composable с заголовком
  - `<main>/confirm/router/PaymentRoute.kt:9` — маршрут
  - `<android>/main/PaymentActivity.kt:28` — регистрация экрана
  - `<test>/main/view/PaymentViewSpecData.kt:13` — повтор регистрации в тесте
- Паттерны: `sample/session/src/commonMain/.../session/login/`, `SessionScreens.kt` и их тесты в `desktopTest`.
- Зависимости: `NoNavigationRouter`, `NoEvents`, `StrataScreen`, `viewStateOf` из `strata-screen`; `Saver`, `PassThroughHandler` из `strata-core`; `TestProcess`, `testNavigationHolder` из `strata-navigation-test`; `runScreenTest` из `strata-screen-test`.

## Структура файлов
Карта пакетов `:sample:payment`:
- `confirm` — экран подтверждения
- `confirm.feature.confirm` — поведение пояснения
- `confirm.feature.confirm.model` — данные фичи
- `confirm.feature.confirm.saving` — сохранение раскрытия
- `confirm.router` — маршрут экрана
- `confirm.view` — отрисовка экрана
- `confirm.view.model` — данные для отрисовки
- `confirm.viewmodel` — связь фичи с View
- `main` — Activity оплаты со своим стеком
- Источник структуры: `docs/project/screen-layout.md`

PR 1, отвечает за регистрацию экранов стека:
- Создать: `<main>/confirm/router/ConfirmRoute.kt` — маршрут подтверждения
- Удалить: `<main>/confirm/router/PaymentRoute.kt`
- Создать: `<test>/confirm/router/ConfirmRouteSpec.kt`, `ConfirmRouteSpecData.kt` — имя маршрута в сохранённом стеке
- Создать: `sample/payment/src/desktopTest/resources/payment/confirm_route.json` — образец маршрута
- Создать: `<main>/main/PaymentScreens.kt` — перечень экранов стека; вход: `createPaymentScreens(): Set<ScreenFactory<*>>`
- Изменить: `<android>/main/PaymentActivity.kt:28` — экраны из `createPaymentScreens()`
- Изменить: `<test>/main/view/PaymentViewSpec.kt:28`, `PaymentViewSpecData.kt:13` — экраны из `createPaymentScreens()`
- Изменить: `sample/payment/build.gradle.kts:19` и `:45` — зависимости теста маршрута, лишнее исключение покрытия
- Изменить: `docs/project/screen-layout.md:79` — где регистрируются экраны собственного стека Activity

PR 2, отвечает за экран подтверждения:
- Создать: `<main>/confirm/feature/confirm/ConfirmFeature.kt`, `ConfirmActor.kt` — раскрытие пояснения
- Создать: `<main>/confirm/feature/confirm/model/ConfirmAction.kt`, `ConfirmState.kt` — данные фичи
- Создать: `<main>/confirm/feature/confirm/saving/ConfirmSaver.kt`, `ConfirmSaved.kt` — сохранение раскрытия
- Создать: `<test>/confirm/feature/confirm/ConfirmFeatureSpec.kt`, `saving/ConfirmSaverSpec.kt` — фича, сохранение
- Создать: `<main>/confirm/view/ConfirmActions.kt`, `view/model/ConfirmViewState.kt` — вход View
- Создать: `<main>/confirm/viewmodel/ConfirmViewModel.kt` — связь фичи с View
- Создать: `<test>/confirm/viewmodel/ConfirmViewModelSpec.kt` — состояние экрана
- Создать: `<main>/confirm/view/ConfirmView.kt` — отрисовка
- Создать: `<main>/confirm/ConfirmScreen.kt` — сборка экрана
- Удалить: `<main>/confirm/PaymentConfirm.kt`
- Изменить: `<main>/main/PaymentScreens.kt` — `ConfirmScreen` вместо `PaymentConfirm`
- Создать: `<test>/main/PaymentScreensSpec.kt`, `PaymentScreensSpecData.kt` — экран в стеке
- Изменить: `<test>/main/view/PaymentViewSpec.kt` — подмена `Dispatchers.Main`
- Изменить: `sample/payment/build.gradle.kts:19` — зависимость `strataScreenTest`

## Прогресс
- `[x]` — сразу после завершения; ➕ — новая задача (только с согласия пользователя); ⚠️ — проблема или блокер.
- Отклонение от объёма — обнови план. Всё — не молча: сообщай пользователю.
- План синхронен с фактической работой.

## Обзор решения
- Подходы: из груминга — копия фичи входа по форме, регистрация в `main/`.
- Решения:
  - `createPaymentScreens()` в `main/PaymentScreens.kt` — экраны стека перечисляет его владелец, зависимость одна: `main → confirm`.
  - `PaymentRoute` → `ConfirmRoute`, имя `payment` в стеке прежнее — имена экрана единообразны, сохранённый стек читается.
  - `ConfirmSaver` — раскрытие выбрал пользователь, решение совпадает с экраном входа (#171).
  - `NoNavigationRouter` — экран никуда не переходит (SCREEN-9).
  - Два PR — ≈ 26 файлов не помещаются в лимит 20 (изменено при плане: на груминге размер не считали).
- Как вписывается в систему: снаружи модуля не меняется ничего — все новые классы `internal`.
- Обратная совместимость: нужна для сохранённого стека — имя маршрута закрепляет `ConfirmRouteSpec`.
- Запасной: нет — образец `login` уже работает на тех же классах.
- Отклонено:
  - регистрация в корне модуля — цикл «корень ↔ `main`» через `PaymentContract`;
  - `createConfirmScreens()` в `confirm/` — со вторым экраном регистрация расползётся по папкам;
  - регистрация в `PaymentActivity` — тесты её повторяют, настоящая не проверена;
  - имя `PaymentRoute` — выглядит парой к `PaymentRouter`, который относится к панели;
  - общая фича `sample/hint` — совпало поведение, а не смысл;
  - текст про фичи экрана и панели — уводит от смысла примера;
  - один PR — больше лимита.

## Технические детали
- Структуры данных: `ConfirmState(isHintShown = false)`, `ConfirmSaved(isHintShown)`, `ConfirmViewState(isHintShown)`.
- Форматы: маршрут — `{"type": "payment"}`; сохранение — поле `isHintShown`.
- Поток: нажатие → `ConfirmActions.toggleHint()` → `ConfirmAction.ToggleHint` → reducer переключает `isHintShown` → `ConfirmViewState` → View.
- Тесты модуля KMP запускает `desktopTest`, а не `test` из таблицы банка.

## Состав работ
**Шаги реализации** (в этой кодовой базе):
- PR 1: экраны стека оплаты регистрирует `createPaymentScreens()`
  - [x] Задача 1: маршрут подтверждения — `ConfirmRoute`
  - [x] Задача 2: регистрация экранов — `createPaymentScreens()`
  - [x] Приёмка
- PR 2: подтверждение оплаты — `StrataScreen` с пояснением
  - [x] Задача 3: фича пояснения с сохранением
  - [x] Задача 4: ViewModel экрана
  - [ ] Задача 5: экран подтверждения в стеке
  - [ ] Приёмка

**После завершения** (внешнее, без чекбоксов):
- ручная проверка на Android — раздел «После завершения» в конце

## PR 1: экраны стека оплаты регистрирует `createPaymentScreens()`
**Объём:** маршрут с тестом, `PaymentScreens.kt`, `PaymentActivity.kt`, тест панели, `build.gradle.kts`, `screen-layout.md`; ≈ 10 файлов

### Задача 1: маршрут подтверждения — `ConfirmRoute`
- Создать: `<main>/confirm/router/ConfirmRoute.kt` — маршрут подтверждения
- Удалить: `<main>/confirm/router/PaymentRoute.kt`
- Создать: `<test>/confirm/router/ConfirmRouteSpec.kt`, `ConfirmRouteSpecData.kt` — имя маршрута в стеке
- Создать: `sample/payment/src/desktopTest/resources/payment/confirm_route.json` — образец
- Изменить: `<android>/main/PaymentActivity.kt:8`, `:28`, `:29`; `<test>/main/view/PaymentViewSpec.kt:11`, `:30`; `<test>/main/view/PaymentViewSpecData.kt:6`, `:14` — новое имя
- Изменить: `sample/payment/build.gradle.kts:19` — зависимости теста

- [x] 1. Тест: маршрут читается из сохранённого стека и пишется под именем `payment`

  `sample/payment/src/desktopTest/resources/payment/confirm_route.json`:
  ```json
  {
    "type": "payment"
  }
  ```

  `ConfirmRouteSpecData.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.payment.confirm.router

  import io.github.nakulov.kotestkit.serialization.DefaultTestJson
  import io.github.nakulov.strata.navigation.Route
  import kotlinx.serialization.json.Json
  import kotlinx.serialization.modules.SerializersModule
  import kotlinx.serialization.modules.polymorphic
  import kotlinx.serialization.modules.subclass

  const val CONFIRM_ROUTE_RESOURCE = "payment/confirm_route.json"

  // Как в сохранённом дереве: маршрут — полиморфный Route, его имя — в поле type.
  fun makeConfirmRouteJson(): Json {
      return Json(DefaultTestJson) {
          serializersModule = SerializersModule {
              polymorphic(Route::class) {
                  subclass(ConfirmRoute::class)
              }
          }
      }
  }
  ```

  `ConfirmRouteSpec.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.payment.confirm.router

  import io.github.nakulov.kotestkit.serialization.withJson
  import io.github.nakulov.strata.navigation.Route
  import io.kotest.core.spec.style.BehaviorSpec

  class ConfirmRouteSpec : BehaviorSpec({
      // Маршрут лежит в сохранённом дереве: смена имени сбросила бы стек пользователя.
      withJson(json = makeConfirmRouteJson()) {
          shouldDecodeTest<Route>(resource = CONFIRM_ROUTE_RESOURCE, expected = ConfirmRoute)
          shouldEncodeTest<Route>(value = ConfirmRoute, resource = CONFIRM_ROUTE_RESOURCE)
      }
  })
  ```

  `build.gradle.kts`, зависимости `desktopTest` целиком:
  ```kotlin
          getByName(/* name = */ "desktopTest").dependencies {
              implementation(projects.strataCoreTest)
              implementation(projects.strataNavigationTest)
              implementation(libs.kotestkit.serialization)
              implementation(libs.kotlinx.coroutines.test)
              implementation(libs.kotlinx.serialization.json)
              implementation(libs.compose.ui.test)
              implementation(compose.desktop.currentOs)
          }
  ```
- [x] 2. Минимальный код: удалить `PaymentRoute.kt` (`git rm <путь>`), создать `ConfirmRoute.kt`
  ```kotlin
  package io.github.nakulov.strata.sample.payment.confirm.router

  import io.github.nakulov.strata.navigation.Route
  import kotlinx.serialization.SerialName
  import kotlinx.serialization.Serializable

  @Serializable
  @SerialName("payment")
  internal data object ConfirmRoute : Route
  ```
  В `PaymentActivity.kt`, `PaymentViewSpec.kt` и `PaymentViewSpecData.kt` заменить `PaymentRoute` на `ConfirmRoute` — в импорте и в коде. Импорт во всех трёх файлах:
  ```kotlin
  import io.github.nakulov.strata.sample.payment.confirm.router.ConfirmRoute
  ```
  `PaymentActivity.kt:28`:
  ```kotlin
      override val screens: Screens = Screens(setOf(screen<ConfirmRoute> { _ -> PaymentConfirm() }))
      override val startRoute: Route = ConfirmRoute
  ```
  `PaymentViewSpec.kt:28`:
  ```kotlin
      val holder = testNavigationHolder(
          makeConfirmScreens(),
          ConfirmRoute,
          logger,
      )
  ```
  `PaymentViewSpecData.kt:13`:
  ```kotlin
  fun makeConfirmScreens(): Screens {
      return Screens(setOf(screen<ConfirmRoute> { _ -> PaymentConfirm() }))
  }
  ```
- [x] 3. Запустить `./gradlew :sample:payment:desktopTest --tests '*ConfirmRouteSpec*' --tests '*PaymentViewSpec*'` — `BUILD SUCCESSFUL`
- [x] 4. Запустить `./gradlew :sample:payment:check` — `BUILD SUCCESSFUL`
- [x] 5. Коммит «Маршрут подтверждения оплаты — ConfirmRoute» — тест и код вместе

### Задача 2: регистрация экранов — `createPaymentScreens()`
- Создать: `<main>/main/PaymentScreens.kt` — перечень экранов стека
- Изменить: `<android>/main/PaymentActivity.kt:28` — экраны из функции
- Изменить: `<test>/main/view/PaymentViewSpec.kt:28`, `PaymentViewSpecData.kt:13` — экраны из функции
- Изменить: `sample/payment/build.gradle.kts:45` — убрать исключение
- Изменить: `docs/project/screen-layout.md:79` — дополнить SCREEN-2

- [x] 1. Тест: оба сценария `PaymentViewSpec` работают на настоящей регистрации

  `PaymentViewSpec.kt` — добавить импорты и заменить `holder`:
  ```kotlin
  import io.github.nakulov.strata.navigation.screen.Screens
  import io.github.nakulov.strata.sample.payment.main.createPaymentScreens
  ```
  ```kotlin
      val holder = testNavigationHolder(
          Screens(createPaymentScreens()),
          ConfirmRoute,
          logger,
      )
  ```
  `PaymentViewSpecData.kt` целиком:
  ```kotlin
  package io.github.nakulov.strata.sample.payment.main.view

  const val ORDER_TEXT = "Заказ №7"
  const val PAY_TEXT = "Оплатить"
  const val CANCEL_TEXT = "Отменить"
  const val CONFIRM_TEXT = "Подтвердите оплату на панели сверху"
  ```
- [x] 2. Минимальный код: функция регистрации, Activity вызывает её

  `PaymentScreens.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.payment.main

  import io.github.nakulov.strata.navigation.screen.ScreenFactory
  import io.github.nakulov.strata.navigation.screen.screen
  import io.github.nakulov.strata.sample.payment.confirm.PaymentConfirm
  import io.github.nakulov.strata.sample.payment.confirm.router.ConfirmRoute

  // Экраны собственного стека PaymentActivity: приложение их не регистрирует.
  internal fun createPaymentScreens(): Set<ScreenFactory<*>> {
      return setOf(screen<ConfirmRoute> { _ -> PaymentConfirm() })
  }
  ```
  `PaymentActivity.kt` — строка `screens`; импорты `navigation.screen.screen` и `confirm.PaymentConfirm` удалить:
  ```kotlin
      override val screens: Screens = Screens(createPaymentScreens())
  ```
  `build.gradle.kts` — исключения покрытия; лямбды с composable в `PaymentActivity.kt` больше нет, класс `ComposableSingletons` не создаётся:
  ```kotlin
                  classes(
                      "io.github.nakulov.strata.sample.payment.main.PaymentActivity",
                      "io.github.nakulov.strata.sample.payment.main.PaymentActivity\$*",
                  )
  ```
  `docs/project/screen-layout.md` — строка в конец списка SCREEN-2, после «Экран в шторке или диалоге…»:
  ```markdown
  - Экраны собственного стека Activity регистрирует `internal createXScreens()` в папке этой Activity: приложение её не вызывает, а в корне модуля она дала бы цикл с `ActivityResultContract`.
  ```
- [x] 3. Запустить `./gradlew :sample:payment:desktopTest --tests '*PaymentViewSpec*'` — `BUILD SUCCESSFUL`
- [x] 4. Запустить `./gradlew :sample:payment:check` — `BUILD SUCCESSFUL`; порог покрытия держится без исключения
- [x] 5. Коммит «Экраны стека оплаты регистрирует createPaymentScreens» — тест и код вместе

### Приёмка
- [x] Запустить `./gradlew :sample:payment:check` — `BUILD SUCCESSFUL`
- [x] Что даёт этот PR — проверено: `PaymentActivity` и `PaymentViewSpec` берут экраны из `createPaymentScreens()`
- [x] Крайние случаи обработаны: сохранённый стек с именем `payment` читается (`ConfirmRouteSpec`)
- [x] Документация: SCREEN-2 в `docs/project/screen-layout.md` дополнено

## PR 2: подтверждение оплаты — `StrataScreen` с пояснением
**Объём:** фича, ViewModel, View и экран в `confirm/`, регистрация, тесты, `build.gradle.kts`; ≈ 19 файлов

### Задача 3: фича пояснения с сохранением
- Создать: `<main>/confirm/feature/confirm/ConfirmFeature.kt`, `ConfirmActor.kt` — раскрытие пояснения
- Создать: `<main>/confirm/feature/confirm/model/ConfirmAction.kt`, `ConfirmState.kt` — данные фичи
- Создать: `<main>/confirm/feature/confirm/saving/ConfirmSaver.kt`, `ConfirmSaved.kt` — сохранение раскрытия
- Создать: `<test>/confirm/feature/confirm/ConfirmFeatureSpec.kt` — раскрыть, спрятать
- Создать: `<test>/confirm/feature/confirm/saving/ConfirmSaverSpec.kt` — сохранить, восстановить

- [x] 1. Тест: пояснение раскрывается и прячется, раскрытие сохраняется

  `ConfirmFeatureSpec.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.payment.confirm.feature.confirm

  import io.github.nakulov.kotestkit.then
  import io.github.nakulov.kotestkit.`when`
  import io.github.nakulov.strata.core.accept
  import io.github.nakulov.strata.core.test.test
  import io.github.nakulov.strata.sample.payment.confirm.feature.confirm.model.ConfirmAction
  import io.github.nakulov.strata.sample.payment.confirm.feature.confirm.model.ConfirmState
  import io.kotest.core.spec.IsolationMode
  import io.kotest.core.spec.style.BehaviorSpec
  import io.kotest.matchers.shouldBe
  import kotlinx.coroutines.ExperimentalCoroutinesApi
  import kotlinx.coroutines.test.advanceUntilIdle
  import kotlinx.coroutines.test.runTest

  @OptIn(ExperimentalCoroutinesApi::class)
  class ConfirmFeatureSpec : BehaviorSpec({
      isolationMode = IsolationMode.InstancePerRoot

      val feature = ConfirmFeature()

      given(name = "пояснение раскрыто") {
          `when` {
              runTest {
                  feature.test(this) { _ ->
                      accept(ConfirmAction.ToggleHint)
                      advanceUntilIdle()
                  }
              }
              then {
                  feature.state
                      .value shouldBe ConfirmState(isHintShown = true)
              }
          }
      }

      given(name = "пояснение раскрыто и спрятано") {
          `when` {
              runTest {
                  feature.test(this) { _ ->
                      accept(ConfirmAction.ToggleHint)
                      accept(ConfirmAction.ToggleHint)
                      advanceUntilIdle()
                  }
              }
              then {
                  feature.state
                      .value shouldBe ConfirmState(isHintShown = false)
              }
          }
      }
  })
  ```

  `ConfirmSaverSpec.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.payment.confirm.feature.confirm.saving

  import io.github.nakulov.kotestkit.TestOptions
  import io.github.nakulov.kotestkit.shouldReturnTest
  import io.github.nakulov.strata.sample.payment.confirm.feature.confirm.model.ConfirmState
  import io.kotest.core.spec.style.BehaviorSpec

  class ConfirmSaverSpec : BehaviorSpec({
      val saver = ConfirmSaver()

      shouldReturnTest(
          expected = ConfirmSaved(isHintShown = true),
          options = TestOptions(name = "save отдаёт раскрытие пояснения"),
      ) {
          saver.save(ConfirmState(isHintShown = true))
      }

      shouldReturnTest(
          expected = ConfirmState(isHintShown = true),
          options = TestOptions(name = "restore берёт сохранённое раскрытие"),
      ) {
          saver.restore(
              initial = ConfirmState(isHintShown = false),
              saved = ConfirmSaved(isHintShown = true),
          )
      }
  })
  ```
- [x] 2. Минимальный код: фича, её данные и сохранение

  `model/ConfirmAction.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.payment.confirm.feature.confirm.model

  import io.github.nakulov.strata.core.action.Action
  import io.github.nakulov.strata.core.action.Wish

  internal sealed interface ConfirmAction : Action {

      data object ToggleHint : ConfirmAction, Wish
  }
  ```
  `model/ConfirmState.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.payment.confirm.feature.confirm.model

  internal data class ConfirmState(
      val isHintShown: Boolean = false,
  )
  ```
  `ConfirmActor.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.payment.confirm.feature.confirm

  import io.github.nakulov.strata.core.actor.Actor
  import io.github.nakulov.strata.core.actor.PassThroughHandler
  import io.github.nakulov.strata.sample.payment.confirm.feature.confirm.model.ConfirmAction
  import io.github.nakulov.strata.sample.payment.confirm.feature.confirm.model.ConfirmState

  // Пример без загрузки: Effect — само действие.
  internal class ConfirmActor : Actor<ConfirmAction, ConfirmState, ConfirmAction>() {

      init {
          handle<ConfirmAction.ToggleHint>(PassThroughHandler())
      }
  }
  ```
  `saving/ConfirmSaved.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.payment.confirm.feature.confirm.saving

  import kotlinx.serialization.SerialName
  import kotlinx.serialization.Serializable

  @Serializable
  internal data class ConfirmSaved(
      @SerialName("isHintShown")
      val isHintShown: Boolean,
  )
  ```
  `saving/ConfirmSaver.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.payment.confirm.feature.confirm.saving

  import io.github.nakulov.strata.core.saving.Saver
  import io.github.nakulov.strata.sample.payment.confirm.feature.confirm.model.ConfirmState
  import kotlinx.serialization.serializer

  // Раскрытие выбрал пользователь: после убийства процесса экран такой, каким его оставили.
  internal class ConfirmSaver : Saver<ConfirmState, ConfirmSaved>(serializer<ConfirmSaved>()) {

      override fun save(state: ConfirmState): ConfirmSaved {
          return ConfirmSaved(isHintShown = state.isHintShown)
      }

      override fun restore(initial: ConfirmState, saved: ConfirmSaved): ConfirmState {
          return initial.copy(isHintShown = saved.isHintShown)
      }
  }
  ```
  `ConfirmFeature.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.payment.confirm.feature.confirm

  import io.github.nakulov.strata.core.Feature
  import io.github.nakulov.strata.sample.payment.confirm.feature.confirm.model.ConfirmAction
  import io.github.nakulov.strata.sample.payment.confirm.feature.confirm.model.ConfirmState
  import io.github.nakulov.strata.sample.payment.confirm.feature.confirm.saving.ConfirmSaver
  import io.github.nakulov.strata.screen.news.NoNavigation

  // Фича подтверждения: раскрывает и прячет пояснение. Переходов нет — «Оплатить» и «Отменить» нажимают на панели.
  internal class ConfirmFeature :
      Feature<ConfirmAction, ConfirmState, ConfirmAction, NoNavigation>(
          initialState = ConfirmState(),
          actor = ConfirmActor(),
          reducer = { state, effect ->
              when (effect) {
                  is ConfirmAction.ToggleHint -> state.copy(isHintShown = !state.isHintShown)
              }
          },
          saver = ConfirmSaver(),
      )
  ```
- [x] 3. Запустить `./gradlew :sample:payment:desktopTest --tests '*ConfirmFeatureSpec*' --tests '*ConfirmSaverSpec*'` — `BUILD SUCCESSFUL`
- [x] 4. Запустить `./gradlew :sample:payment:check` — `BUILD SUCCESSFUL`
- [x] 5. Коммит «Фича подтверждения оплаты раскрывает пояснение» — тест и код вместе

### Задача 4: ViewModel экрана
- Создать: `<main>/confirm/view/ConfirmActions.kt` — действия View
- Создать: `<main>/confirm/view/model/ConfirmViewState.kt` — состояние View
- Создать: `<main>/confirm/viewmodel/ConfirmViewModel.kt` — связь фичи с View
- Создать: `<test>/confirm/viewmodel/ConfirmViewModelSpec.kt` — состояние экрана
- Изменить: `sample/payment/build.gradle.kts:19` — зависимость `strataScreenTest`

- [x] 1. Тест: начальное состояние, раскрытие, раскрытие после убийства процесса

  `build.gradle.kts`, зависимости `desktopTest` — после `strataNavigationTest`:
  ```kotlin
              implementation(projects.strataScreenTest)
  ```
  `ConfirmViewModelSpec.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.payment.confirm.viewmodel

  import io.github.nakulov.kotestkit.then
  import io.github.nakulov.kotestkit.`when`
  import io.github.nakulov.strata.sample.payment.confirm.feature.confirm.ConfirmFeature
  import io.github.nakulov.strata.sample.payment.confirm.view.model.ConfirmViewState
  import io.github.nakulov.strata.screen.log.StrataScreenLogger
  import io.github.nakulov.strata.screen.news.NoNavigationRouter
  import io.github.nakulov.strata.screen.test.runScreenTest
  import io.kotest.core.spec.IsolationMode
  import io.kotest.core.spec.style.BehaviorSpec
  import io.kotest.matchers.shouldBe
  import io.mockk.mockk

  class ConfirmViewModelSpec : BehaviorSpec({
      isolationMode = IsolationMode.InstancePerRoot

      // Мок без заглушек: предупреждение экрана роняет тест.
      val logger = mockk<StrataScreenLogger>()
      val router = NoNavigationRouter(logger)

      given(name = "экран открыт") {
          `when` {
              val snapshot = runScreenTest(
                  router = router,
                  logger = logger,
                  viewModelSupplier = { ConfirmViewModel(ConfirmFeature()) },
              ) {
                  create()
              }
              then {
                  snapshot.viewState shouldBe ConfirmViewState(isHintShown = false)
              }
          }
      }

      given(name = "пояснение раскрыто") {
          `when` {
              val snapshot = runScreenTest(
                  router = router,
                  logger = logger,
                  viewModelSupplier = { ConfirmViewModel(ConfirmFeature()) },
              ) {
                  create()
                  viewModel.actions
                      .toggleHint()
              }
              then {
                  snapshot.viewState shouldBe ConfirmViewState(isHintShown = true)
              }
          }
      }

      given(name = "убийство процесса с раскрытым пояснением") {
          `when` {
              val snapshot = runScreenTest(
                  router = router,
                  logger = logger,
                  viewModelSupplier = { ConfirmViewModel(ConfirmFeature()) },
              ) {
                  create()
                  viewModel.actions
                      .toggleHint()
                  saveAndRecreate()
              }
              then {
                  snapshot.viewState shouldBe ConfirmViewState(isHintShown = true)
              }
          }
      }
  })
  ```
- [x] 2. Минимальный код: вход View и ViewModel

  `view/ConfirmActions.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.payment.confirm.view

  import io.github.nakulov.strata.screen.view.ViewActions

  internal interface ConfirmActions : ViewActions {

      fun toggleHint()
  }
  ```
  `view/model/ConfirmViewState.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.payment.confirm.view.model

  import io.github.nakulov.strata.screen.view.ViewState

  internal data class ConfirmViewState(
      val isHintShown: Boolean,
  ) : ViewState
  ```
  `viewmodel/ConfirmViewModel.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.payment.confirm.viewmodel

  import io.github.nakulov.strata.core.accept
  import io.github.nakulov.strata.sample.payment.confirm.feature.confirm.ConfirmFeature
  import io.github.nakulov.strata.sample.payment.confirm.feature.confirm.model.ConfirmAction
  import io.github.nakulov.strata.sample.payment.confirm.view.ConfirmActions
  import io.github.nakulov.strata.sample.payment.confirm.view.model.ConfirmViewState
  import io.github.nakulov.strata.screen.news.NoEvents
  import io.github.nakulov.strata.screen.news.NoNavigationRouter
  import io.github.nakulov.strata.screen.viewmodel.StrataViewModel
  import io.github.nakulov.strata.screen.viewmodel.viewStateOf
  import kotlinx.coroutines.flow.StateFlow

  internal class ConfirmViewModel(
      private val feature: ConfirmFeature,
  ) : StrataViewModel<ConfirmViewState, NoEvents, ConfirmActions, NoNavigationRouter>(
      features = listOf(feature),
      eventClass = NoEvents::class,
  ),
      ConfirmActions {

      override val viewState: StateFlow<ConfirmViewState> = viewStateOf(feature) { state ->
          ConfirmViewState(isHintShown = state.isHintShown)
      }

      override val actions: ConfirmActions
          get() = this

      override fun toggleHint() {
          feature.accept(ConfirmAction.ToggleHint)
      }
  }
  ```
- [x] 3. Запустить `./gradlew :sample:payment:desktopTest --tests '*ConfirmViewModelSpec*'` — `BUILD SUCCESSFUL`
- [x] 4. Запустить `./gradlew :sample:payment:check` — `BUILD SUCCESSFUL`
- [x] 5. Коммит «ViewModel экрана подтверждения оплаты» — тест и код вместе

### Задача 5: экран подтверждения в стеке
- Создать: `<main>/confirm/view/ConfirmView.kt` — отрисовка
- Создать: `<main>/confirm/ConfirmScreen.kt` — сборка экрана
- Удалить: `<main>/confirm/PaymentConfirm.kt`
- Изменить: `<main>/main/PaymentScreens.kt` — `ConfirmScreen` вместо `PaymentConfirm`
- Создать: `<test>/main/PaymentScreensSpec.kt`, `PaymentScreensSpecData.kt` — экран в стеке
- Изменить: `<test>/main/view/PaymentViewSpec.kt` — подмена `Dispatchers.Main`

- [ ] 1. Падающий тест: раскрыть, спрятать, восстановить после убийства процесса

  `PaymentScreensSpecData.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.payment.main

  const val CONFIRM_TITLE_TEXT = "Подтвердите оплату на панели сверху"
  const val SHOW_HINT_TEXT = "Подробнее"
  const val HIDE_HINT_TEXT = "Скрыть"
  const val HINT_TEXT = "Пример второй Activity: у неё свой стек, а результат она возвращает тому, кто её открыл. " +
      "«Оплатить» вернёт номер заказа, «Отменить» и «назад» — ничего"
  ```
  `PaymentScreensSpec.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.payment.main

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
  import io.github.nakulov.strata.sample.payment.confirm.router.ConfirmRoute
  import io.kotest.core.spec.IsolationMode
  import io.kotest.core.spec.style.BehaviorSpec
  import io.mockk.mockk
  import kotlinx.coroutines.Dispatchers
  import kotlinx.coroutines.ExperimentalCoroutinesApi
  import kotlinx.coroutines.test.UnconfinedTestDispatcher
  import kotlinx.coroutines.test.resetMain
  import kotlinx.coroutines.test.setMain

  @OptIn(ExperimentalTestApi::class, ExperimentalCoroutinesApi::class)
  class PaymentScreensSpec : BehaviorSpec({
      isolationMode = IsolationMode.InstancePerRoot

      // Main нужен StrataView и viewModelScope; на десктопе его нет — подмена до теста.
      Dispatchers.setMain(UnconfinedTestDispatcher())
      afterSpec { Dispatchers.resetMain() }

      // Мок без заглушек: предупреждение держателя роняет тест.
      val logger = mockk<StrataNavigationLogger>()
      val holder = testNavigationHolder(
          Screens(createPaymentScreens()),
          ConfirmRoute,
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
                      onNodeWithText(CONFIRM_TITLE_TEXT).assertExists()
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
                                  Screens(createPaymentScreens()),
                                  ConfirmRoute,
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
- [ ] 2. Запустить `./gradlew :sample:payment:desktopTest --tests '*PaymentScreensSpec*'` — падает все три случая: на экране нет узла с текстом «Подробнее» (`could not find any node that satisfies: (Text + EditableText contains 'Подробнее' …)`)
- [ ] 3. Минимальный код: View, экран, регистрация; `PaymentConfirm.kt` удалить (`git rm <путь>`)

  `confirm/view/ConfirmView.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.payment.confirm.view

  import androidx.compose.foundation.background
  import androidx.compose.foundation.clickable
  import androidx.compose.foundation.layout.Column
  import androidx.compose.foundation.layout.padding
  import androidx.compose.foundation.text.BasicText
  import androidx.compose.runtime.Composable
  import androidx.compose.ui.Modifier
  import androidx.compose.ui.graphics.Color
  import androidx.compose.ui.unit.dp
  import io.github.nakulov.strata.sample.payment.confirm.view.model.ConfirmViewState
  import io.github.nakulov.strata.screen.news.NoEvents
  import io.github.nakulov.strata.screen.view.StrataView

  private const val SCREEN_PADDING = 16
  private const val TITLE = "Подтвердите оплату на панели сверху"
  private const val SHOW_HINT = "Подробнее"
  private const val HIDE_HINT = "Скрыть"
  private const val HINT = "Пример второй Activity: у неё свой стек, а результат она возвращает тому, кто её открыл. " +
      "«Оплатить» вернёт номер заказа, «Отменить» и «назад» — ничего"

  internal class ConfirmView : StrataView<ConfirmViewState, NoEvents, ConfirmActions>() {

      @Composable
      override fun Content(state: ConfirmViewState, actions: ConfirmActions) {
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
  `confirm/ConfirmScreen.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.payment.confirm

  import io.github.nakulov.strata.navigation.holder.Navigator
  import io.github.nakulov.strata.sample.payment.confirm.feature.confirm.ConfirmFeature
  import io.github.nakulov.strata.sample.payment.confirm.view.ConfirmActions
  import io.github.nakulov.strata.sample.payment.confirm.view.ConfirmView
  import io.github.nakulov.strata.sample.payment.confirm.view.model.ConfirmViewState
  import io.github.nakulov.strata.sample.payment.confirm.viewmodel.ConfirmViewModel
  import io.github.nakulov.strata.screen.host.StrataScreen
  import io.github.nakulov.strata.screen.log.StrataScreenLogger
  import io.github.nakulov.strata.screen.news.NoEvents
  import io.github.nakulov.strata.screen.news.NoNavigationRouter
  import io.github.nakulov.strata.screen.view.StrataView

  // Экран в стеке Activity оплаты: кнопки — на панели PaymentView над ним.
  internal class ConfirmScreen :
      StrataScreen<ConfirmViewState, NoEvents, ConfirmActions, NoNavigationRouter, ConfirmViewModel>(
          viewModelClass = ConfirmViewModel::class,
      ) {

      override val view: StrataView<ConfirmViewState, NoEvents, ConfirmActions> = ConfirmView()

      override fun createViewModel(): ConfirmViewModel {
          return ConfirmViewModel(ConfirmFeature())
      }

      override fun createRouter(navigator: Navigator, logger: StrataScreenLogger): NoNavigationRouter {
          return NoNavigationRouter(logger)
      }
  }
  ```
  `main/PaymentScreens.kt` целиком:
  ```kotlin
  package io.github.nakulov.strata.sample.payment.main

  import androidx.compose.runtime.remember
  import io.github.nakulov.strata.navigation.screen.ScreenFactory
  import io.github.nakulov.strata.navigation.screen.screen
  import io.github.nakulov.strata.sample.payment.confirm.ConfirmScreen
  import io.github.nakulov.strata.sample.payment.confirm.router.ConfirmRoute

  // Экраны собственного стека PaymentActivity: приложение их не регистрирует.
  internal fun createPaymentScreens(): Set<ScreenFactory<*>> {
      return setOf(
          screen<ConfirmRoute> { _ ->
              val confirmScreen = remember { ConfirmScreen() }
              confirmScreen.Content()
          },
      )
  }
  ```
  `PaymentViewSpec.kt` — экран в стеке теперь со своей ViewModel, ей нужен `Dispatchers.Main`. Добавить импорты:
  ```kotlin
  import kotlinx.coroutines.Dispatchers
  import kotlinx.coroutines.ExperimentalCoroutinesApi
  import kotlinx.coroutines.test.UnconfinedTestDispatcher
  import kotlinx.coroutines.test.resetMain
  import kotlinx.coroutines.test.setMain
  ```
  Начало спеки, до `val actions`:
  ```kotlin
  @OptIn(ExperimentalTestApi::class, ExperimentalCoroutinesApi::class)
  class PaymentViewSpec : BehaviorSpec({
      isolationMode = IsolationMode.InstancePerRoot

      // Main нужен StrataView и viewModelScope; на десктопе его нет — подмена до теста.
      Dispatchers.setMain(UnconfinedTestDispatcher())
      afterSpec { Dispatchers.resetMain() }

  ```
- [ ] 4. Запустить `./gradlew :sample:payment:desktopTest --tests '*PaymentScreensSpec*' --tests '*PaymentViewSpec*'` — `BUILD SUCCESSFUL`
- [ ] 5. Запустить `./gradlew :sample:payment:check` — `BUILD SUCCESSFUL`
- [ ] 6. Коммит «Подтверждение оплаты — экран Strata с пояснением» — тест и код вместе

### Приёмка
- [ ] Запустить `./gradlew :sample:payment:check` — `BUILD SUCCESSFUL`
- [ ] Что даёт этот PR — проверено: `PaymentScreensSpec` раскрывает и прячет пояснение
- [ ] Крайние случаи обработаны: раскрытое пояснение после убийства процесса (`PaymentScreensSpec`, `ConfirmViewModelSpec`)
- [ ] Критерии цели из «Обзора» — по пунктам; `grep -rnE "PaymentConfirm\b|PaymentRoute\b" sample/payment/src` ничего не находит

## Открыто
- Нет.

## После завершения
- Ручная проверка на Android, пример сессии → открыть оплату заказа:
  - «Оплатить» — Activity закрылась, вернулся номер заказа; «Отменить» и «назад» — закрылась без результата;
  - «Подробнее», поворот экрана — пояснение осталось раскрытым;
  - «Подробнее», убийство процесса в фоне, возврат — пояснение раскрыто, «Оплатить» возвращает правильный номер заказа.
