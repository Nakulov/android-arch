# Activity на механизме MVI Strata

**Цель:** база `StrataActivity : ComponentActivity` в `strata-screen/src/androidMain` подключает к Activity ту же связку MVI, что `StrataScreen` — экрану записи стека; sample Android работает на ней.
**Архитектура:** Activity — второй хост связки рядом со `StrataScreen`: в закрытом `onCreate` база создаёт держатель навигации, ViewModel в хранилище Activity, подключает её (`connect`) и internal-трекер видимости на lifecycle Activity, затем `setContent`. Порядок связки — internal `ActivityConnection` с Activity за обёрткой `ActivityPort`: host-тест без Robolectric. Вторая Activity открывается Activity Result API через интерфейс Router приложения, закрывается `ActivityCloser`.
**Стек:** Kotlin Multiplatform (androidMain), Compose, androidx.activity, androidx.lifecycle ViewModel/SavedStateHandle, androidx.startup, Kotest + KotestKit + MockK, Kover.

---

## Ограничения
- Не трогать: `strata-navigation/` — держатель вне композиции уже есть (`NavigationHolderProvider.kt:21`), команды корня — `NavigationHolder.execute`/`back` (`NavigationHolder.kt:48,61`).
- Видимость остаётся `internal`: `HideReasonSource`, `ActivityHideReasonSource`, `VisibilityTracker`, `StartedActivities` — без публичного API и opt-in.
- `onCreate` у `StrataActivity` — `final`; настройка наследника — хук `onActivityCreated`.
- Без Robolectric: логика связки — за обёрткой, host-тесты с моками.
- Порог покрытия `strata-screen` (99, `strata-screen/build.gradle.kts:36`) не снижается.
<!-- Упёрся в ограничение — остановись, новый круг обсуждения с пользователем. -->

## Обзор
- Что реализуется: `StrataActivity` и `ActivityCloser` в `strata-screen` (Android); sample — главная Activity на базе (фича сессии выбирает стек, попап глобальной ошибки) и вторая Activity оплаты со своим стеком и результатом.
- Какую проблему решает, что даёт: Activity больше не пишет связку руками — фичи, News, жизненный цикл, сохранение и видимость у неё те же, что у экрана.
- Как встраивается: `strata-screen` на Android получает класс базы; приложение наследует `StrataActivity`, View Activity рисует свой стек `StrataNavHost(holder)`, Router командует корнем держателя.
- Критерии цели:
  - `./gradlew build` — `BUILD SUCCESSFUL`: host-тесты связки (`ActivityConnectionSpec`) и закрытия (`ActivityCloserSpec`) зелёные, порог покрытия 99 держится, дамп API обновлён.
  - Sample Android на `StrataActivity`: стартовый стек сменяется по News фичи (`NewStack`), попап ошибки поверх стека, поворот и убийство процесса сохраняют стек и фичи, вторая Activity возвращает результат и отмену.

## Контекст
- Задействованные файлы:
  - `strata-screen/src/commonMain/.../host/StrataScreen.kt:32` — образец хоста: ViewModel, хранилище `SavedStateHolder`, Router, видимость, View.
  - `strata-screen/src/commonMain/.../viewmodel/StrataViewModel.kt:70,88,96` — `connect`, `dispatchVisible`, `dispatchHidden` под `@StrataScreenHostApi`.
  - `strata-screen/src/commonMain/.../visibility/VisibilityTracker.kt:9` — трекер: `enterComposition`, `onLifecycleEvent`; причина остановки — от `hostLifecycle` и источника.
  - `strata-screen/src/androidMain/.../visibility/ActivityHideReasonSource.kt:7`, `RememberHideReasonSource.android.kt:12` — источник причин и получение `StartedActivities` через `AppInitializer`.
  - `strata-screen/src/commonMain/.../host/SavedStateHolder.kt:8` — `SavedStateHandle` отдельной ViewModel.
  - `strata-screen/src/commonMain/.../log/PlatformLogger.kt:3` — `createPlatformLogger()`.
  - `strata-screen/src/commonMain/.../viewmodel/StrataScreenHostApi.kt:4` — KDoc и `message` упоминают модуль `strata-activity`.
  - `strata-screen/build.gradle.kts:17-20,39-58` — зависимости `androidMain`, исключения Kover.
  - `strata-screen/README.md:52` — упоминание `strata-activity`; раздела про Activity нет.
  - `strata-navigation/.../holder/NavigationHolderProvider.kt:21` — `navigationHolder(owner, screens, start, logger)`.
  - `sample/app-android/.../MainActivity.kt:14` — Activity с `rememberNavigationHolder` в композиции.
  - `sample/app-android/.../navigation/DemoScreens.kt:42`, `DemoRoute.kt:9`, `DemoScreen.kt:27` — экраны демо.
- Паттерны: фича sample — `counter/` (Feature, Actor с `Strategy.Sequential`, Reducer, News с маркерами, Router, ViewModel с журналом видимости, View); оболочка со своим стеком — `sample/wizard/.../WizardShellView.kt`; host-тест Android с моком `Activity` — `ActivityHideReasonSourceSpec.kt`; спека ViewModel с `Dispatchers.setMain` — `StrataViewModelSpec.kt:38-56`; фикстуры `TestViewModel`, `TestRouter`, `ScreenTestFeature` — `src/commonTest/.../fixture/`.
- Зависимости: `androidx.activity.compose` уже в `androidMain` как `implementation` (`build.gradle.kts:19`); `androidx.startup` — `implementation`.

## Структура файлов
Карта пакетов `strata-screen` (androidMain, androidHostTest):
- `io.github.nakulov.strata.screen.host` — хосты связки: `StrataActivity` рядом со `StrataScreen` из commonMain; `ActivityCloser`, `ActivityPort`, `ActivityConnection`, `ComponentActivityPort` меняются вместе со `StrataActivity`
- `io.github.nakulov.strata.screen.visibility` — видимость: общая функция источника причин Activity рядом с `ActivityHideReasonSource`
- Источник структуры: `COM-PKG` — в документации проекта структуры нет; пакеты уже есть, новых в модуле не создаём

Карта пакетов `sample/app-android`:
- `io.github.nakulov.strata.sample.app.android.session` — сессия главной Activity: фича, ViewModel, Router, View
- `io.github.nakulov.strata.sample.app.android.payment` — Activity оплаты со своей фичей и контрактом результата
- Источник структуры: `COM-PKG` — одна фича — один пакет, по образцу `counter/`; `MainActivity` — точка входа в корне (COM-PKG-2)

- Создать: `strata-screen/src/androidMain/kotlin/io/github/nakulov/strata/screen/host/ActivityCloser.kt` — закрытие Activity с результатом или отменой
- Создать: `strata-screen/src/androidHostTest/kotlin/io/github/nakulov/strata/screen/host/ActivityCloserSpec.kt` — `RESULT_CANCELED`/`RESULT_OK` и `finish`
- Создать: `strata-screen/src/androidMain/kotlin/io/github/nakulov/strata/screen/host/ActivityPort.kt` — Activity для связки; вход: `getSavedStateHandle(): SavedStateHandle`, `getHideReasonSource(): HideReasonSource`, `lifecycle: Lifecycle`, `observeLifecycle(eventConsumer: (Lifecycle.Event) -> Unit)`
- Создать: `strata-screen/src/androidMain/kotlin/io/github/nakulov/strata/screen/host/ActivityConnection.kt` — порядок связки Activity; вход: `connect(viewModel, router, logger, createdAction)`
- Создать: `strata-screen/src/androidHostTest/kotlin/io/github/nakulov/strata/screen/host/ActivityConnectionSpec.kt`, `ActivityConnectionSpecData.kt` — порядок, поворот, три причины скрытия
- Создать: `strata-screen/src/androidMain/kotlin/io/github/nakulov/strata/screen/visibility/CreateActivityHideReasonSource.kt` — источник причин скрытия Activity со счётом запущенных Activity из androidx.startup; вход: `createActivityHideReasonSource(activity: Activity): HideReasonSource`
- Изменить: `strata-screen/src/androidMain/kotlin/io/github/nakulov/strata/screen/visibility/RememberHideReasonSource.android.kt:12-18` — вызывает `createActivityHideReasonSource`
- Создать: `strata-screen/src/androidMain/kotlin/io/github/nakulov/strata/screen/host/ComponentActivityPort.kt` — `ActivityPort` над `ComponentActivity`
- Создать: `strata-screen/src/androidMain/kotlin/io/github/nakulov/strata/screen/host/StrataActivity.kt` — база Activity
- Изменить: `strata-screen/build.gradle.kts:19` — `androidx.activity.compose` → `api`; `:54` — исключение склейки Activity из Kover
- Изменить: `strata-screen/api/android/strata-screen.api` — дамп API (порождённый)
- Изменить: `strata-screen/src/commonMain/kotlin/io/github/nakulov/strata/screen/viewmodel/StrataScreenHostApi.kt:4-9` — `strata-activity` → `StrataActivity`
- Изменить: `strata-screen/README.md:52` и новый раздел «Activity» перед «Сохранение»
- Создать: `sample/app-android/src/main/kotlin/io/github/nakulov/strata/sample/app/android/session/` — фича сессии Activity: `SessionState.kt`, `SessionAction.kt`, `SessionActor.kt`, `SessionReducer.kt`, `SessionNews.kt`, `SessionNavigation.kt`, `SessionFeature.kt`, `SessionSaver.kt`, `SessionSaved.kt`, `SessionActions.kt`, `SessionViewModel.kt`, `SessionRouter.kt`, `SessionView.kt`; в PR 4 — `PaymentLauncher.kt`
- Изменить: `sample/app-android/.../MainActivity.kt` — целиком, на `StrataActivity`
- Изменить: `sample/app-android/.../navigation/DemoRoute.kt:13` — маршрут `Login`; `DemoScreens.kt:26,42-47` — экран входа
- Создать: `sample/app-android/src/main/kotlin/io/github/nakulov/strata/sample/app/android/payment/` — вторая Activity: `PaymentContract.kt`, `PaymentRoute.kt`, `PaymentAction.kt`, `PaymentActor.kt`, `PaymentNavigation.kt`, `PaymentFeature.kt`, `PaymentActions.kt`, `PaymentViewModel.kt`, `PaymentRouter.kt`, `PaymentView.kt`, `PaymentActivity.kt`
- Изменить: `sample/app-android/src/main/AndroidManifest.xml:12` — `PaymentActivity`

## Прогресс
- `[x]` — сразу после завершения; ➕ — новая задача (только с согласия пользователя); ⚠️ — проблема или блокер.
- Отклонение от объёма — обнови план. Всё — не молча: сообщай пользователю.
- План синхронен с фактической работой.

## Обзор решения
- Подход и архитектура: из груминга — Activity как хост связки, форма — базовый класс `StrataActivity : ComponentActivity`.
- Решения:
  - Связка — в `onCreate`, не в композиции: News и ссылки (#37) работают с первого `onCreate`, Activity — корень своего дерева.
  - Порядок связки — `ActivityConnection` с `ActivityPort`: host-тест порядка без Robolectric; `StrataActivity` и `ComponentActivityPort` — склейка с системными вызовами, исключены из Kover как точка входа Android (KT-TEST-7), порядок и видимость проверяет `ActivityConnectionSpec` с настоящими `VisibilityTracker` и `TestViewModel`.
  - Трекер видимости — `enterComposition()` сразу: View Activity в композиции всю её жизнь, видимость меняет lifecycle Activity; `hostLifecycle` — lifecycle самой Activity, остановку объясняет `ActivityHideReasonSource`.
  - `screens`, `startRoute`, `create*`, `screenLogger`, `actions` — `protected`: Activity создаёт система, снаружи их никто не вызывает (KT-CLASS-6 по смыслу).
  - `actions` — `protected` у базы: колбэк лаунчера второй Activity отдаёт результат в действия ViewModel.
  - `androidx.activity.compose` → `api`: `ComponentActivity` — супертип публичного класса модуля; с `implementation` потребитель на артефактах не видит супертип.
  - Источник причин Activity — общая `createActivityHideReasonSource(activity)` в `visibility`, её вызывают `RememberHideReasonSource.android.kt` и `ComponentActivityPort` (по ревью плана): путь получения `StartedActivities` — в одном месте; функция — склейка с `AppInitializer`, исключена из Kover, как `RememberHideReasonSource_androidKt`.
  - Имена аргументов — по KT-FUN-5 и KT-FUN-9: больше трёх — все с именами (`connect` в спеке и в `StrataActivity`), до трёх — только объясняющие (`paymentLauncher =`); образец `StrataScreen.kt:98-102` (`router = router`) нарушает KT-FUN-9, пишем по банку.
  - `ActivityCloser` — в пакете `host`, а не в отдельном (изменено при плане): открытие второй Activity Strata не оборачивает, в пакете остался бы один файл — COM-PKG-1; closer меняется вместе с `StrataActivity`.
  - Новый случай `VisibilityTrackerSpec` из груминга не пишем (изменено при плане): «в композиции всегда, `hostLifecycle` — сама Activity» проверяет `ActivityConnectionSpec` на настоящем трекере — три причины и поворот.
  - Sample — 4 блока вместо 3 (изменено при плане, согласовано): вторая Activity и её открытие из главной не влезают в лимит 20 одним блоком.
  - Попап ошибки — поле состояния фичи сессии, View рисует его поверх стека: экраны под ним не получают `onHidden` (решение груминга).
  - Стартовый стек: `startRoute = Login`, вход и выход фичи — News → `NewStack`; после убийства процесса дерево и `isSignedIn` восстанавливаются, News не повторяются. Чтение токена при холодном старте — не в демо.
- Как вписывается в систему: `strata-screen` — хосты связки `StrataScreen` (commonMain) и `StrataActivity` (androidMain); десктоп `StrataActivity` не получает.
- Обратная совместимость: не нужна — API только добавляется; `strata-activity` не публиковался.
- Запасной: хост отдельным объектом `strataActivityHost(activity, …)` — переходим, если `final override fun onCreate` в базовом классе ломает наследников с другой базой (например, Dagger-база #10 требует своего `onCreate`).
- Отклонено:
  - отдельный модуль `strata-activity` — публичный API видимости ради соседа, отдельная конвенция сборки;
  - `StrataActivity : FragmentActivity` — биометрия работает от `ComponentActivity`, лишняя зависимость;
  - открытый `onCreate` с требованием в KDoc — ошибка ловится только глазами;
  - подключение в композиции — ссылки до первой композиции копить, провайдер лога выше `setContent` поставить некуда;
  - Robolectric — логика вынесена за обёртку.

## Технические детали
- Структуры данных и изменения: `StrataActivity<STATE, EVENT : ViewNews, ACTIONS, ROUTER : Router<*, ACTIONS>, VM : StrataViewModel<STATE, EVENT, ACTIONS, ROUTER>>(viewModelClass: KClass<VM>)`; `ActivityCloser` — `close()`, `close(resultIntent: Intent)`.
- Параметры и форматы: результат второй Activity — формат контракта приложения (`PaymentContract`: вход — `Long` заказа, результат — `Long?` оплаченного заказа, отмена — `null`).
- Поток обработки (`onCreate`): `super.onCreate` → `navigationHolder(this, screens, startRoute)` → ViewModel в хранилище Activity → `createRouter(holder, ActivityCloser(this), screenLogger)` → `createView(holder)` → `ActivityConnection.connect`: `viewModel.connect(handle, router, logger)` → трекер (`enterComposition`, подписка на lifecycle) → `createdAction`: `setContent { LocalStrataScreenLogger provides screenLogger { view.Render(…) } }` → `onActivityCreated(savedInstanceState)`. Поворот: старая Activity — `ON_STOP` → `onHidden(ConfigurationChange)`; новая — та же ViewModel, `connect` подменяет Router, `ON_START` → `onVisible(ConfigurationChange)`.

## Состав работ
**Шаги реализации** (в этой кодовой базе):
- PR 1: база Activity в `strata-screen`
  - [x] Задача 1: `ActivityCloser` — закрытие с результатом
  - [x] Задача 2: `ActivityConnection` — порядок связки
  - [x] Задача 3: `StrataActivity` — база Activity
  - [x] Задача 4: документация модуля
  - [x] Приёмка
- PR 2: главная Activity sample на `StrataActivity`
  - [x] Задача 5: фича сессии
  - [x] Задача 6: ViewModel, Router и View сессии
  - [x] Задача 7: `MainActivity` на базе, экран входа
  - [x] Приёмка
- PR 3: Activity оплаты закрывается с результатом
  - [x] Задача 8: фича оплаты
  - [x] Задача 9: `PaymentActivity` и контракт
  - [x] Приёмка
- PR 4: главная Activity открывает оплату
  - [x] Задача 10: открытие оплаты и результат в действия сессии
  - [x] Приёмка

**После завершения** (внешнее, без чекбоксов):
- Ручная проверка sample Android на устройстве — раздел «После завершения».
- Заголовок #35 — без `strata-activity`: «Activity на механизме MVI Strata».

## PR 1: база Activity в `strata-screen`
**Объём:** `strata-screen/src/androidMain/.../host/` — база, связка, закрытие; `visibility/` — общий источник причин Activity; спеки в `androidHostTest`; `build.gradle.kts`, дамп API, README, KDoc opt-in; ≈ 14 файлов

### Задача 1: `ActivityCloser` — закрытие с результатом
- Создать: `strata-screen/src/androidMain/kotlin/io/github/nakulov/strata/screen/host/ActivityCloser.kt` — закрытие Activity с результатом или отменой
- Создать: `strata-screen/src/androidHostTest/kotlin/io/github/nakulov/strata/screen/host/ActivityCloserSpec.kt` — коды результата и `finish`
- Изменить: `strata-screen/api/android/strata-screen.api` — дамп API (порождённый)

- [x] 1. Тест: закрытие без результата и с результатом
  ```kotlin
  package io.github.nakulov.strata.screen.host

  import android.app.Activity
  import android.content.Intent
  import io.github.nakulov.kotestkit.then
  import io.github.nakulov.kotestkit.`when`
  import io.kotest.core.spec.IsolationMode
  import io.kotest.core.spec.style.BehaviorSpec
  import io.mockk.justRun
  import io.mockk.mockk
  import io.mockk.verifySequence

  class ActivityCloserSpec : BehaviorSpec({
      isolationMode = IsolationMode.InstancePerRoot

      val activity = mockk<Activity> {
          justRun { setResult(any()) }
          justRun { setResult(any(), any()) }
          justRun { finish() }
      }
      val resultIntent = mockk<Intent>()
      val closer = ActivityCloser(activity)

      given(name = "закрытие без результата") {
          `when` {
              closer.close()
              then {
                  verifySequence {
                      activity.setResult(Activity.RESULT_CANCELED)
                      activity.finish()
                  }
              }
          }
      }
      given(name = "закрытие с результатом") {
          `when` {
              closer.close(resultIntent)
              then {
                  verifySequence {
                      activity.setResult(Activity.RESULT_OK, resultIntent)
                      activity.finish()
                  }
              }
          }
      }
  })
  ```
- [x] 2. Минимальный код: `ActivityCloser`
  ```kotlin
  package io.github.nakulov.strata.screen.host

  import android.app.Activity
  import android.content.Intent

  /**
   * Закрытие Activity из её Router: [close] без данных — отмена (`RESULT_CANCELED`), с данными — результат
   * (`RESULT_OK`). Формат данных — контракт приложения (`ActivityResultContract`), Strata его не задаёт.
   * `StrataActivity` создаёт closer заново в каждом `onCreate` и передаёт в `createRouter`: после поворота Router и
   * closer — новые, со ссылкой на новую Activity.
   */
  public class ActivityCloser internal constructor(
      private val activity: Activity,
  ) {

      /** Отмена: открывшая Activity получает `RESULT_CANCELED`. */
      public fun close() {
          activity.setResult(Activity.RESULT_CANCELED)
          activity.finish()
      }

      /** Результат [resultIntent]: открывшая Activity получает `RESULT_OK` и данные. */
      public fun close(resultIntent: Intent) {
          activity.setResult(Activity.RESULT_OK, resultIntent)
          activity.finish()
      }
  }
  ```
- [x] 3. Запустить `./gradlew :strata-screen:testAndroidHostTest --tests '*ActivityCloserSpec*'` — `BUILD SUCCESSFUL`
- [x] 4. Запустить `./gradlew :strata-screen:updateLegacyAbi` — `BUILD SUCCESSFUL`; в `strata-screen/api/android/strata-screen.api` появился `ActivityCloser`
- [x] 5. Запустить `./gradlew :strata-screen:check` — `BUILD SUCCESSFUL`
- [x] 6. Коммит — тест, код и дамп вместе: «Закрытие Activity с результатом — ActivityCloser»

### Задача 2: `ActivityConnection` — порядок связки
- Создать: `strata-screen/src/androidMain/kotlin/io/github/nakulov/strata/screen/host/ActivityPort.kt` — Activity для связки
- Создать: `strata-screen/src/androidMain/kotlin/io/github/nakulov/strata/screen/host/ActivityConnection.kt` — порядок связки
- Создать: `strata-screen/src/androidHostTest/kotlin/io/github/nakulov/strata/screen/host/ActivityConnectionSpec.kt` — холодный старт, порядок связки, поворот, три причины скрытия
- Создать: `strata-screen/src/androidHostTest/kotlin/io/github/nakulov/strata/screen/host/ActivityConnectionSpecData.kt` — счёт фичи

Фикстуры `TestViewModel`, `TestRouter`, `ScreenTestFeature`, `ScreenTestEvents` — из `src/commonTest/.../fixture/`: `androidHostTest` видит `commonTest` по иерархии KMP (предполагаю; не видит — ⚠️, вопрос пользователю, копировать фикстуры не решать молча).

- [x] 1. Тест: данные спеки
  ```kotlin
  package io.github.nakulov.strata.screen.host

  const val CONNECTION_INITIAL_COUNT = 3
  ```
- [x] 2. Тест: спека связки
  ```kotlin
  package io.github.nakulov.strata.screen.host

  import androidx.lifecycle.Lifecycle
  import androidx.lifecycle.SavedStateHandle
  import io.github.nakulov.kotestkit.case
  import io.github.nakulov.kotestkit.then
  import io.github.nakulov.kotestkit.`when`
  import io.github.nakulov.kotestkit.withGivens
  import io.github.nakulov.strata.navigation.command.CommandResult
  import io.github.nakulov.strata.navigation.command.NavigationCommand
  import io.github.nakulov.strata.navigation.holder.Navigator
  import io.github.nakulov.strata.screen.fixture.feature.ScreenTestFeature
  import io.github.nakulov.strata.screen.fixture.feature.ScreenTestNews
  import io.github.nakulov.strata.screen.fixture.news.TestRouter
  import io.github.nakulov.strata.screen.fixture.viewmodel.ScreenTestEvents
  import io.github.nakulov.strata.screen.fixture.viewmodel.TestViewModel
  import io.github.nakulov.strata.screen.log.StrataScreenLogger
  import io.github.nakulov.strata.screen.viewmodel.VisibilityReason
  import io.github.nakulov.strata.screen.visibility.HideReasonSource
  import io.kotest.core.spec.IsolationMode
  import io.kotest.core.spec.style.BehaviorSpec
  import io.mockk.confirmVerified
  import io.mockk.every
  import io.mockk.justRun
  import io.mockk.mockk
  import io.mockk.slot
  import io.mockk.verifySequence
  import kotlinx.coroutines.Dispatchers
  import kotlinx.coroutines.ExperimentalCoroutinesApi
  import kotlinx.coroutines.test.UnconfinedTestDispatcher
  import kotlinx.coroutines.test.resetMain
  import kotlinx.coroutines.test.setMain

  @OptIn(ExperimentalCoroutinesApi::class)
  class ActivityConnectionSpec : BehaviorSpec({
      isolationMode = IsolationMode.InstancePerRoot

      // viewModelScope работает на Dispatchers.Main: подмена — до создания ViewModel в теле спеки.
      Dispatchers.setMain(UnconfinedTestDispatcher())
      afterSpec { Dispatchers.resetMain() }

      val events = mockk<ScreenTestEvents>(relaxUnitFun = true)
      val logger = mockk<StrataScreenLogger>()
      val navigator = mockk<Navigator>()
      val reasonSource = mockk<HideReasonSource>()
      // Lifecycle Activity меняет состояние до рассылки: на ON_STOP Activity уже не STARTED.
      val hostLifecycle = mockk<Lifecycle> {
          every { currentState } returns Lifecycle.State.CREATED
      }
      val lifecycleConsumer = slot<(Lifecycle.Event) -> Unit>()
      val port = mockk<ActivityPort> {
          every { getSavedStateHandle() } returns SavedStateHandle()
          every { getHideReasonSource() } returns reasonSource
          every { lifecycle } returns hostLifecycle
          justRun { observeLifecycle(capture(lifecycleConsumer)) }
      }
      val createdAction = mockk<() -> Unit>(relaxed = true)
      val viewModel = TestViewModel(ScreenTestFeature(initialCount = CONNECTION_INITIAL_COUNT), events)
      val connection = ActivityConnection(port)

      given(name = "холодный старт") {
          `when` {
              connection.connect(
                  viewModel = viewModel,
                  router = TestRouter(navigator, logger),
                  logger = logger,
                  createdAction = createdAction,
              )
              lifecycleConsumer.captured(Lifecycle.Event.ON_START)
              then {
                  verifySequence {
                      events.onCreate(count = CONNECTION_INITIAL_COUNT)
                      events.onVisible(VisibilityReason.Navigation)
                  }
              }
          }
      }
      given(name = "порядок связки") {
          `when` {
              connection.connect(
                  viewModel = viewModel,
                  router = TestRouter(navigator, logger),
                  logger = logger,
                  createdAction = createdAction,
              )
              then {
                  verifySequence {
                      port.getSavedStateHandle()
                      port.getHideReasonSource()
                      port.lifecycle
                      port.observeLifecycle(any())
                      createdAction()
                  }
              }
          }
      }
      given(name = "поворот") {
          val rotatedNavigator = mockk<Navigator> {
              every { execute(NavigationCommand.Pop()) } returns CommandResult.Executed
          }
          val rotatedConsumer = slot<(Lifecycle.Event) -> Unit>()
          val rotatedPort = mockk<ActivityPort> {
              every { getSavedStateHandle() } returns SavedStateHandle()
              every { getHideReasonSource() } returns reasonSource
              every { lifecycle } returns hostLifecycle
              justRun { observeLifecycle(capture(rotatedConsumer)) }
          }
          every { reasonSource.getStopReason() } returns VisibilityReason.ConfigurationChange
          connection.connect(
              viewModel = viewModel,
              router = TestRouter(navigator, logger),
              logger = logger,
              createdAction = createdAction,
          )
          lifecycleConsumer.captured(Lifecycle.Event.ON_START)
          lifecycleConsumer.captured(Lifecycle.Event.ON_STOP)
          `when` {
              ActivityConnection(rotatedPort).connect(
                  viewModel = viewModel,
                  router = TestRouter(rotatedNavigator, logger),
                  logger = logger,
                  createdAction = createdAction,
              )
              rotatedConsumer.captured(Lifecycle.Event.ON_START)
              viewModel.emit(ScreenTestNews.Opened(command = NavigationCommand.Pop()))
              then {
                  verifySequence {
                      events.onCreate(count = CONNECTION_INITIAL_COUNT)
                      events.onVisible(VisibilityReason.Navigation)
                      events.onHidden(VisibilityReason.ConfigurationChange)
                      events.onVisible(VisibilityReason.ConfigurationChange)
                      rotatedNavigator.execute(NavigationCommand.Pop())
                  }
                  confirmVerified(navigator)
              }
          }
      }
      withGivens(
          nameFn = { case -> "Activity остановлена: ${case.arg1}" },
          case(arg1 = VisibilityReason.Navigation),
          case(arg1 = VisibilityReason.AppForeground),
          case(arg1 = VisibilityReason.ConfigurationChange),
      ) { reason ->
          every { reasonSource.getStopReason() } returns reason
          `when` {
              connection.connect(
                  viewModel = viewModel,
                  router = TestRouter(navigator, logger),
                  logger = logger,
                  createdAction = createdAction,
              )
              lifecycleConsumer.captured(Lifecycle.Event.ON_START)
              lifecycleConsumer.captured(Lifecycle.Event.ON_STOP)
              then {
                  verifySequence {
                      events.onCreate(count = CONNECTION_INITIAL_COUNT)
                      events.onVisible(VisibilityReason.Navigation)
                      events.onHidden(reason)
                  }
              }
          }
      }
  })
  ```
- [x] 3. Минимальный код: `ActivityPort`
  ```kotlin
  package io.github.nakulov.strata.screen.host

  import androidx.lifecycle.Lifecycle
  import androidx.lifecycle.SavedStateHandle
  import io.github.nakulov.strata.screen.visibility.HideReasonSource

  // Activity для связки: хранилище фич, lifecycle и причины скрытия — только здесь; связка проверяется без Activity.
  internal interface ActivityPort {

      val lifecycle: Lifecycle

      fun getSavedStateHandle(): SavedStateHandle

      fun getHideReasonSource(): HideReasonSource

      fun observeLifecycle(eventConsumer: (Lifecycle.Event) -> Unit)
  }
  ```
- [x] 4. Минимальный код: `ActivityConnection`
  ```kotlin
  package io.github.nakulov.strata.screen.host

  import io.github.nakulov.strata.screen.log.StrataScreenLogger
  import io.github.nakulov.strata.screen.news.Router
  import io.github.nakulov.strata.screen.viewmodel.StrataScreenHostApi
  import io.github.nakulov.strata.screen.viewmodel.StrataViewModel
  import io.github.nakulov.strata.screen.visibility.VisibilityTracker

  // Связка Activity по порядку: ViewModel (восстановление, запуск фич, onCreate) → видимость на lifecycle Activity →
  // createdAction (контент и хук наследника). Видимость подключается после connect: onCreate раньше onVisible.
  @OptIn(StrataScreenHostApi::class)
  internal class ActivityConnection(
      private val port: ActivityPort,
  ) {

      fun <ACTIONS, ROUTER : Router<*, ACTIONS>> connect(
          viewModel: StrataViewModel<*, *, ACTIONS, ROUTER>,
          router: ROUTER,
          logger: StrataScreenLogger,
          createdAction: () -> Unit,
      ) {
          viewModel.connect(
              port.getSavedStateHandle(),
              router,
              logger,
          )
          val tracker = VisibilityTracker(
              reasonSource = port.getHideReasonSource(),
              hostLifecycle = port.lifecycle,
              visibleAction = { viewModel.dispatchVisible() },
              hiddenConsumer = { reason -> viewModel.dispatchHidden(reason) },
          )
          // View Activity в композиции всю её жизнь: видимость меняет только lifecycle Activity.
          tracker.enterComposition()
          port.observeLifecycle { event -> tracker.onLifecycleEvent(event) }
          createdAction()
      }
  }
  ```
- [x] 5. Запустить `./gradlew :strata-screen:testAndroidHostTest --tests '*ActivityConnectionSpec*'` — `BUILD SUCCESSFUL`
- [x] 6. Запустить `./gradlew :strata-screen:check` — `BUILD SUCCESSFUL`
- [x] 7. Коммит — тест и код вместе: «Порядок связки Activity — ActivityConnection»

### Задача 3: `StrataActivity` — база Activity
- Создать: `strata-screen/src/androidMain/kotlin/io/github/nakulov/strata/screen/visibility/CreateActivityHideReasonSource.kt` — источник причин скрытия Activity
- Изменить: `strata-screen/src/androidMain/kotlin/io/github/nakulov/strata/screen/visibility/RememberHideReasonSource.android.kt:12-18` — вызывает `createActivityHideReasonSource`
- Создать: `strata-screen/src/androidMain/kotlin/io/github/nakulov/strata/screen/host/ComponentActivityPort.kt` — `ActivityPort` над `ComponentActivity`
- Создать: `strata-screen/src/androidMain/kotlin/io/github/nakulov/strata/screen/host/StrataActivity.kt` — база Activity
- Изменить: `strata-screen/build.gradle.kts:19` — `api(libs.androidx.activity.compose)`; `:54` — исключение Kover
- Изменить: `strata-screen/api/android/strata-screen.api` — дамп API (порождённый)

Тест: не применим — склейка с системными вызовами (`ViewModelProvider`, `AppInitializer`, `setContent`), Activity создаёт система; порядок связки и видимость проверяет `ActivityConnectionSpec` (задача 2), источник причин — `ActivityHideReasonSourceSpec`, работу целиком — sample (PR 2–4, ручная проверка).

- [x] 1. Код: `CreateActivityHideReasonSource.kt`
  ```kotlin
  package io.github.nakulov.strata.screen.visibility

  import android.app.Activity
  import androidx.startup.AppInitializer

  // Счёт запущенных Activity — тот же экземпляр, что создал androidx.startup при запуске процесса; источник один для
  // экрана записи и для StrataActivity.
  internal fun createActivityHideReasonSource(activity: Activity): HideReasonSource {
      val startedActivities = AppInitializer.getInstance(activity)
          .initializeComponent(StartedActivitiesInitializer::class.java)
      return ActivityHideReasonSource(activity, startedActivities)
  }
  ```
- [x] 2. `RememberHideReasonSource.android.kt` — целиком:
  ```kotlin
  package io.github.nakulov.strata.screen.visibility

  import androidx.activity.compose.LocalActivity
  import androidx.compose.runtime.Composable
  import androidx.compose.runtime.remember

  private const val NO_ACTIVITY = "Нет LocalActivity: экран Strata на Android рисуется внутри Activity"

  @Composable
  internal actual fun rememberHideReasonSource(): HideReasonSource {
      val activity = checkNotNull(LocalActivity.current) { NO_ACTIVITY }
      return remember(activity) { createActivityHideReasonSource(activity) }
  }
  ```
- [x] 3. Код: `ComponentActivityPort`
  ```kotlin
  package io.github.nakulov.strata.screen.host

  import androidx.activity.ComponentActivity
  import androidx.lifecycle.Lifecycle
  import androidx.lifecycle.LifecycleEventObserver
  import androidx.lifecycle.SavedStateHandle
  import androidx.lifecycle.ViewModelProvider
  import androidx.lifecycle.createSavedStateHandle
  import androidx.lifecycle.viewmodel.initializer
  import androidx.lifecycle.viewmodel.viewModelFactory
  import io.github.nakulov.strata.screen.visibility.HideReasonSource
  import io.github.nakulov.strata.screen.visibility.createActivityHideReasonSource

  // Обёртка над ComponentActivity для связки: системные вызовы — только здесь.
  internal class ComponentActivityPort(
      private val activity: ComponentActivity,
  ) : ActivityPort {

      override val lifecycle: Lifecycle
          get() = activity.lifecycle

      // createSavedStateHandle работает только в фабрике ViewModel — хранилище фич берётся отдельной ViewModel
      // Activity, как у экрана записи.
      override fun getSavedStateHandle(): SavedStateHandle {
          val factory = viewModelFactory { initializer { SavedStateHolder(createSavedStateHandle()) } }
          return ViewModelProvider.create(activity, factory)
              .get(SavedStateHolder::class)
              .handle
      }

      override fun getHideReasonSource(): HideReasonSource {
          return createActivityHideReasonSource(activity)
      }

      override fun observeLifecycle(eventConsumer: (Lifecycle.Event) -> Unit) {
          activity.lifecycle.addObserver(LifecycleEventObserver { _, event -> eventConsumer(event) })
      }
  }
  ```
- [x] 4. Код: `StrataActivity`
  ```kotlin
  package io.github.nakulov.strata.screen.host

  import android.os.Bundle
  import androidx.activity.ComponentActivity
  import androidx.activity.compose.setContent
  import androidx.compose.runtime.CompositionLocalProvider
  import androidx.lifecycle.ViewModelProvider
  import androidx.lifecycle.viewmodel.viewModelFactory
  import io.github.nakulov.strata.navigation.Route
  import io.github.nakulov.strata.navigation.holder.NavigationHolder
  import io.github.nakulov.strata.navigation.holder.navigationHolder
  import io.github.nakulov.strata.navigation.screen.Screens
  import io.github.nakulov.strata.screen.log.LocalStrataScreenLogger
  import io.github.nakulov.strata.screen.log.StrataScreenLogger
  import io.github.nakulov.strata.screen.log.createPlatformLogger
  import io.github.nakulov.strata.screen.news.Router
  import io.github.nakulov.strata.screen.news.ViewNews
  import io.github.nakulov.strata.screen.view.StrataView
  import io.github.nakulov.strata.screen.viewmodel.StrataScreenHostApi
  import io.github.nakulov.strata.screen.viewmodel.StrataViewModel
  import kotlin.reflect.KClass

  /**
   * База Activity: в `onCreate` создаёт держатель навигации [screens] со стартом [startRoute], ViewModel в хранилище
   * Activity, подключает к ней хранилище состояния, Router и лог [screenLogger], сообщает ей о видимости Activity и
   * рисует View. Связка — до первой композиции: News работают с первого `onCreate`. View рисует стек сама —
   * `StrataNavHost(holder)` внутри `Content`; Router командует корнем — `holder.execute(NewStack(…))`.
   * [viewModelClass] — ключ ViewModel в хранилище Activity: `SessionViewModel::class`.
   */
  public abstract class StrataActivity<
      STATE,
      EVENT : ViewNews,
      ACTIONS,
      ROUTER : Router<*, ACTIONS>,
      VM : StrataViewModel<STATE, EVENT, ACTIONS, ROUTER>,
      >(
      private val viewModelClass: KClass<VM>,
  ) : ComponentActivity() {

      /**
       * Лог Activity: ViewModel и Router Activity, экраны стека — через `LocalStrataScreenLogger`. По умолчанию — лог
       * платформы.
       */
      protected open val screenLogger: StrataScreenLogger = createPlatformLogger()

      /** Экраны стека Activity. */
      protected abstract val screens: Screens

      /** Первый маршрут стека; после убийства процесса берётся сохранённое дерево. */
      protected abstract val startRoute: Route

      /** Действия ViewModel Activity — для колбэков вне View (результат лаунчера); доступны после `onCreate`. */
      protected val actions: ACTIONS
          get() = viewModel.actions

      private lateinit var viewModel: VM

      /** ViewModel Activity с фичами; вызывается один раз за жизнь ViewModel — поворот её не пересоздаёт. */
      protected abstract fun createViewModel(): VM

      /** Router с держателем, закрытием Activity и логом; создаётся заново в каждом `onCreate` — после поворота тоже. */
      protected abstract fun createRouter(
          holder: NavigationHolder,
          closer: ActivityCloser,
          logger: StrataScreenLogger,
      ): ROUTER

      /** View Activity; стек рисует сама — `StrataNavHost(holder)` внутри `Content`. */
      protected abstract fun createView(holder: NavigationHolder): StrataView<STATE, EVENT, ACTIONS>

      // Закрыт: свой setContent без связки дал бы пустой экран без падения; настройка наследника — onActivityCreated.
      final override fun onCreate(savedInstanceState: Bundle?) {
          super.onCreate(savedInstanceState)
          val holder = navigationHolder(
              this,
              screens,
              startRoute,
          )
          viewModel = createActivityViewModel()
          val router = createRouter(
              holder,
              ActivityCloser(this),
              screenLogger,
          )
          val view = createView(holder)
          ActivityConnection(ComponentActivityPort(this)).connect(
              viewModel = viewModel,
              router = router,
              logger = screenLogger,
              createdAction = {
                  showContent(view)
                  onActivityCreated(savedInstanceState)
              },
          )
      }

      /** Настройка наследника после связки и `setContent`: `enableEdgeToEdge()`, подписки окна. */
      protected open fun onActivityCreated(savedInstanceState: Bundle?) {
          // Activity без своей настройки делать нечего.
      }

      private fun createActivityViewModel(): VM {
          val factory = viewModelFactory { addInitializer(viewModelClass) { createViewModel() } }
          return ViewModelProvider.create(this, factory)
              .get(viewModelClass)
      }

      @OptIn(StrataScreenHostApi::class)
      private fun showContent(view: StrataView<STATE, EVENT, ACTIONS>) {
          setContent {
              CompositionLocalProvider(LocalStrataScreenLogger provides screenLogger) {
                  view.Render(
                      viewState = viewModel.viewState,
                      events = viewModel.events,
                      actions = viewModel.actions,
                  )
              }
          }
      }
  }
  ```
- [x] 5. `strata-screen/build.gradle.kts:17-20` — зависимость `androidMain`:
  ```kotlin
          androidMain.dependencies {
              implementation(libs.androidx.startup.runtime)
              // StrataActivity наследует ComponentActivity: супертип публичного класса модуля нужен потребителю.
              api(libs.androidx.activity.compose)
          }
  ```
- [x] 6. `strata-screen/build.gradle.kts:54` — после блока `StderrLogger`/`AndroidLogger`, внутри `excludes { … }`:
  ```kotlin
                  // Точка входа Android: Activity создаёт система, onCreate и setContent в host-тестах без Robolectric
                  // не вызвать. Порядок связки и видимость проверяет ActivityConnectionSpec, закрытие — ActivityCloserSpec.
                  classes(
                      "io.github.nakulov.strata.screen.host.StrataActivity",
                      "io.github.nakulov.strata.screen.host.StrataActivity\$*",
                      "io.github.nakulov.strata.screen.host.ComponentActivityPort",
                      "io.github.nakulov.strata.screen.host.ComponentActivityPort\$*",
                  )
                  // Склейка с AppInitializer: счёт Activity создаёт androidx.startup; источник проверяет
                  // ActivityHideReasonSourceSpec, регистрацию — StartedActivitiesInitializerSpec.
                  classes("io.github.nakulov.strata.screen.visibility.CreateActivityHideReasonSourceKt")
  ```
- [x] 7. Запустить `./gradlew :strata-screen:updateLegacyAbi` — `BUILD SUCCESSFUL`; в `strata-screen/api/android/strata-screen.api` появился `StrataActivity`
- [x] 8. Запустить `./gradlew :strata-screen:check` — `BUILD SUCCESSFUL` (detekt, порог покрытия 99, `apiCheck`)
- [x] 9. Коммит — код, сборка и дамп вместе: «База Activity — StrataActivity»

### Задача 4: документация модуля
- Изменить: `strata-screen/src/commonMain/kotlin/io/github/nakulov/strata/screen/viewmodel/StrataScreenHostApi.kt:4-9` — хост `StrataActivity` вместо модуля `strata-activity`
- Изменить: `strata-screen/README.md:52` — то же; новый раздел «Activity» перед «## Сохранение» (`:160`)

Тест: не применим — текст KDoc и README без логики.

- [x] 1. `StrataScreenHostApi.kt:4-9`:
  ```kotlin
  /**
   * Согласие на служебные вызовы хоста экрана: подключение ViewModel, видимость, события View. Их вызывает хост —
   * `StrataScreen`, `StrataActivity`, сценарий `strata-screen-test`; код экрана их не вызывает.
   */
  @RequiresOptIn(
      message = "Служебный вызов хоста экрана: StrataScreen, StrataActivity, strata-screen-test",
      level = RequiresOptIn.Level.ERROR,
  )
  ```
- [x] 2. `README.md:52`: «`StrataScreen`, `strata-activity`, `strata-screen-test`» → «`StrataScreen`, `StrataActivity`, `strata-screen-test`»
- [x] 3. `README.md` — перед «## Сохранение»:
  ````markdown
  ## Activity

  `StrataActivity` (только Android) — второй хост той же связки: ViewModel, Router и View те же, что у экрана. В
  `onCreate` база создаёт держатель навигации `navigationHolder(this, screens, startRoute)` и ViewModel в хранилище
  Activity и подключает их до первой композиции: News работают с первого `onCreate`. View Activity рисует стек сама.

  ```kotlin
  class MainActivity : StrataActivity<SessionState, Nothing, SessionActions, SessionRouter, SessionViewModel>(
      viewModelClass = SessionViewModel::class,
  ) {

      override val screens: Screens = createAppScreens()
      override val startRoute: Route = AppRoute.Login

      override fun createViewModel(): SessionViewModel {
          return SessionViewModel(SessionFeature(repository))
      }

      override fun createRouter(
          holder: NavigationHolder,
          closer: ActivityCloser,
          logger: StrataScreenLogger,
      ): SessionRouter {
          return SessionRouter(holder, logger)
      }

      override fun createView(holder: NavigationHolder): StrataView<SessionState, Nothing, SessionActions> {
          return SessionView(holder) // StrataNavHost(holder) внутри Content
      }
  }
  ```

  - Router Activity командует корнем держателя: `holder.execute(NavigationCommand.NewStack(…))`. Записи у Activity
    нет — `OnSelf` не компилируется.
  - `onCreate` закрыт: своя настройка — `onActivityCreated(savedInstanceState)`, после связки (`enableEdgeToEdge()`).
  - Лог — `screenLogger`; база отдаёт его экранам стека через `LocalStrataScreenLogger`.
  - Видимость Activity — её lifecycle: причины те же, `onVisible` после поворота получает `ConfigurationChange`.
  - Глобальная ошибка — поле состояния фичи Activity: View рисует попап поверх стека, экраны под ним видны.
  - Вторая Activity: открывает приложение — Router просит через свой интерфейс (`PaymentLauncher.open(order)`),
    транспорт — Activity Result API, результат — в колбэке лаунчера в `actions`. Закрывает её Router через
    `ActivityCloser`: `close()` — отмена, `close(resultIntent)` — результат; формат `resultIntent` — контракт
    приложения.
  ````
- [x] 4. Запустить `./gradlew :strata-screen:check` — `BUILD SUCCESSFUL`
- [x] 5. Коммит: «Документация StrataActivity»

### Приёмка
- [x] Запустить `./gradlew build` — `BUILD SUCCESSFUL`
- [x] Что даёт этот PR — база Activity в `strata-screen` собирается, спеки связки и закрытия зелёные
- [x] Крайние случаи обработаны: поворот (та же ViewModel, новый Router), три причины скрытия, отмена и результат
- [x] Документация: README `strata-screen` — раздел «Activity»

## PR 2: главная Activity sample на `StrataActivity`
**Объём:** `sample/app-android/.../session/` — фича сессии, ViewModel, Router, View; `MainActivity.kt`, `DemoRoute.kt`, `DemoScreens.kt`; ≈ 16 файлов

Тесты sample: не применимы — в `sample/app-android` нет тестовой сборки (`build.gradle.kts` без test-зависимостей), заводить её — вне задачи; проверка — сборка и ручная проверка на устройстве. Проверки языка — `./gradlew :sample:app-android:check`.

### Задача 5: фича сессии
- Создать в `sample/app-android/src/main/kotlin/io/github/nakulov/strata/sample/app/android/session/`: `SessionState.kt`, `SessionAction.kt`, `SessionActor.kt`, `SessionReducer.kt`, `SessionNavigation.kt`, `SessionNews.kt`, `SessionSaved.kt`, `SessionSaver.kt`, `SessionFeature.kt` — вход и выход, ошибка, журнал видимости

- [x] 1. Код: `SessionState.kt`
  ```kotlin
  package io.github.nakulov.strata.sample.app.android.session

  data class SessionState(
      val isSignedIn: Boolean,
      val history: List<String>,
      val error: String? = null,
  )
  ```
- [x] 2. Код: `SessionAction.kt`
  ```kotlin
  package io.github.nakulov.strata.sample.app.android.session

  import io.github.nakulov.strata.core.action.Action
  import io.github.nakulov.strata.core.action.Wish

  sealed interface SessionAction : Action {

      data object SignIn : SessionAction, Wish

      data object SignOut : SessionAction, Wish

      data class ShowError(
          val message: String,
      ) : SessionAction, Wish

      data object DismissError : SessionAction, Wish

      data class Record(
          val entry: String,
      ) : SessionAction, Wish
  }
  ```
- [x] 3. Код: `SessionActor.kt`
  ```kotlin
  package io.github.nakulov.strata.sample.app.android.session

  import io.github.nakulov.strata.core.actor.Actor
  import io.github.nakulov.strata.core.actor.Strategy
  import kotlinx.coroutines.flow.flowOf

  // Демо без загрузки: Effect — само действие.
  class SessionActor : Actor<SessionAction, SessionState, SessionAction>() {

      init {
          on<SessionAction.SignIn>(
              strategy = Strategy.Sequential,
              errorFunction = { _ -> null },
          ) { action, _ -> flowOf(action) }
          on<SessionAction.SignOut>(
              strategy = Strategy.Sequential,
              errorFunction = { _ -> null },
          ) { action, _ -> flowOf(action) }
          on<SessionAction.ShowError>(
              strategy = Strategy.Sequential,
              errorFunction = { _ -> null },
          ) { action, _ -> flowOf(action) }
          on<SessionAction.DismissError>(
              strategy = Strategy.Sequential,
              errorFunction = { _ -> null },
          ) { action, _ -> flowOf(action) }
          on<SessionAction.Record>(
              strategy = Strategy.Sequential,
              errorFunction = { _ -> null },
          ) { action, _ -> flowOf(action) }
      }
  }
  ```
- [x] 4. Код: `SessionReducer.kt`
  ```kotlin
  package io.github.nakulov.strata.sample.app.android.session

  import io.github.nakulov.strata.core.Reducer

  object SessionReducer : Reducer<SessionState, SessionAction> {

      override fun reduce(state: SessionState, effect: SessionAction): SessionState {
          return when (effect) {
              is SessionAction.SignIn -> state.copy(isSignedIn = true)
              is SessionAction.SignOut -> state.copy(isSignedIn = false)
              is SessionAction.ShowError -> state.copy(error = effect.message)
              is SessionAction.DismissError -> state.copy(error = null)
              is SessionAction.Record -> state.copy(history = state.history + effect.entry)
          }
      }
  }
  ```
- [x] 5. Код: `SessionNavigation.kt` и `SessionNews.kt`
  ```kotlin
  package io.github.nakulov.strata.sample.app.android.session

  import io.github.nakulov.strata.screen.news.NavigationNews

  sealed interface SessionNavigation : NavigationNews
  ```
  ```kotlin
  package io.github.nakulov.strata.sample.app.android.session

  sealed interface SessionNews {

      data object OpenHome : SessionNews, SessionNavigation

      data object OpenLogin : SessionNews, SessionNavigation
  }
  ```
- [x] 6. Код: `SessionSaved.kt` и `SessionSaver.kt`
  ```kotlin
  package io.github.nakulov.strata.sample.app.android.session

  import kotlinx.serialization.SerialName
  import kotlinx.serialization.Serializable

  @Serializable
  data class SessionSaved(
      @SerialName("isSignedIn")
      val isSignedIn: Boolean,
  )
  ```
  ```kotlin
  package io.github.nakulov.strata.sample.app.android.session

  import io.github.nakulov.strata.core.saving.Saver
  import kotlinx.serialization.serializer

  // Журнал и ошибка не сохраняются: после убийства процесса — только вход; дерево стека хранит держатель.
  class SessionSaver : Saver<SessionState, SessionSaved>(serializer<SessionSaved>()) {

      override fun save(state: SessionState): SessionSaved {
          return SessionSaved(isSignedIn = state.isSignedIn)
      }

      override fun restore(initial: SessionState, saved: SessionSaved): SessionState {
          return initial.copy(isSignedIn = saved.isSignedIn)
      }
  }
  ```
- [x] 7. Код: `SessionFeature.kt`
  ```kotlin
  package io.github.nakulov.strata.sample.app.android.session

  import io.github.nakulov.strata.core.Feature
  import io.github.nakulov.strata.core.processor.Reaction

  // Сессия Activity: вход и выход меняют стек целиком (News → NewStack), ошибка — попап поверх стека.
  class SessionFeature : Feature<SessionAction, SessionState, SessionAction, SessionNews>(
      initialState = SessionState(isSignedIn = false, history = emptyList()),
      actor = SessionActor(),
      reducer = SessionReducer,
      postProcessor = { _, effect ->
          when (effect) {
              is SessionAction.SignIn -> listOf(Reaction.Out(SessionNews.OpenHome))
              is SessionAction.SignOut -> listOf(Reaction.Out(SessionNews.OpenLogin))
              else -> emptyList()
          }
      },
      saver = SessionSaver(),
  )
  ```
- [x] 8. Запустить `./gradlew :sample:app-android:assembleDebug` — `BUILD SUCCESSFUL`
- [x] 9. Запустить `./gradlew :sample:app-android:check` — `BUILD SUCCESSFUL`
- [x] 10. Коммит: «Фича сессии главной Activity sample»

### Задача 6: ViewModel, Router и View сессии
- Создать в `.../session/`: `SessionActions.kt`, `SessionViewModel.kt`, `SessionRouter.kt`, `SessionView.kt`
- Изменить: `sample/app-android/.../navigation/DemoRoute.kt:13` — маршрут `Login`: на него ссылается `SessionRouter`; экран входа регистрирует задача 7

- [x] 1. `DemoRoute.kt` — после `Home`:
  ```kotlin

      @Serializable
      @SerialName("login")
      data object Login : DemoRoute
  ```
- [x] 2. Код: `SessionActions.kt`
  ```kotlin
  package io.github.nakulov.strata.sample.app.android.session

  interface SessionActions {

      fun signIn()

      fun signOut()

      fun showError()

      fun dismissError()
  }
  ```
- [x] 3. Код: `SessionViewModel.kt`
  ```kotlin
  package io.github.nakulov.strata.sample.app.android.session

  import io.github.nakulov.strata.core.accept
  import io.github.nakulov.strata.screen.viewmodel.StrataViewModel
  import io.github.nakulov.strata.screen.viewmodel.VisibilityReason
  import io.github.nakulov.strata.screen.viewmodel.viewStateOf
  import kotlinx.coroutines.flow.StateFlow

  private const val ERROR_MESSAGE = "Сервис недоступен — попробуйте позже"

  // Журнал видимости Activity — для ручной проверки причин onCreate / onVisible / onHidden на устройстве.
  class SessionViewModel(
      private val feature: SessionFeature,
  ) : StrataViewModel<SessionState, Nothing, SessionActions, SessionRouter>(
      features = listOf(feature),
      eventClass = Nothing::class,
  ),
      SessionActions {

      override val viewState: StateFlow<SessionState> = viewStateOf(feature) { state -> state }

      override val actions: SessionActions
          get() = this

      override fun signIn() {
          feature.accept(SessionAction.SignIn)
      }

      override fun signOut() {
          feature.accept(SessionAction.SignOut)
      }

      override fun showError() {
          feature.accept(SessionAction.ShowError(message = ERROR_MESSAGE))
      }

      override fun dismissError() {
          feature.accept(SessionAction.DismissError)
      }

      override fun onCreate() {
          feature.accept(SessionAction.Record(entry = "onCreate"))
      }

      override fun onVisible(reason: VisibilityReason) {
          feature.accept(SessionAction.Record(entry = "onVisible($reason)"))
      }

      override fun onHidden(reason: VisibilityReason) {
          feature.accept(SessionAction.Record(entry = "onHidden($reason)"))
      }
  }
  ```
- [x] 4. Код: `SessionRouter.kt`
  ```kotlin
  package io.github.nakulov.strata.sample.app.android.session

  import io.github.nakulov.strata.navigation.command.NavigationCommand
  import io.github.nakulov.strata.navigation.holder.NavigationHolder
  import io.github.nakulov.strata.sample.app.android.navigation.DemoRoute
  import io.github.nakulov.strata.screen.log.StrataScreenLogger
  import io.github.nakulov.strata.screen.news.Router

  // Router Activity: записи стека у неё нет — команды идут корню держателя.
  class SessionRouter(
      private val holder: NavigationHolder,
      logger: StrataScreenLogger,
  ) : Router<SessionNavigation, SessionActions>(
      navigationClass = SessionNavigation::class,
      logger = logger,
  ) {

      override fun onNavigation(news: SessionNavigation) {
          when (news) {
              is SessionNews.OpenHome -> holder.execute(NavigationCommand.NewStack(routes = listOf(DemoRoute.Home)))
              is SessionNews.OpenLogin -> holder.execute(NavigationCommand.NewStack(routes = listOf(DemoRoute.Login)))
          }
      }
  }
  ```
- [x] 5. Код: `SessionView.kt`
  ```kotlin
  package io.github.nakulov.strata.sample.app.android.session

  import androidx.compose.foundation.background
  import androidx.compose.foundation.clickable
  import androidx.compose.foundation.layout.Arrangement
  import androidx.compose.foundation.layout.Box
  import androidx.compose.foundation.layout.Column
  import androidx.compose.foundation.layout.Row
  import androidx.compose.foundation.layout.fillMaxSize
  import androidx.compose.foundation.layout.padding
  import androidx.compose.foundation.text.BasicText
  import androidx.compose.runtime.Composable
  import androidx.compose.ui.Alignment
  import androidx.compose.ui.Modifier
  import androidx.compose.ui.graphics.Color
  import androidx.compose.ui.unit.dp
  import io.github.nakulov.strata.navigation.adaptive.scene.rememberListDetailStrategy
  import io.github.nakulov.strata.navigation.holder.NavigationHolder
  import io.github.nakulov.strata.navigation.host.StrataNavHost
  import io.github.nakulov.strata.navigation.material3.scene.rememberBottomSheetStrategy
  import io.github.nakulov.strata.screen.view.StrataView

  private const val BAR_PADDING = 8
  private const val POPUP_PADDING = 24
  private const val SCRIM_ALPHA = 0.5f
  private const val SIGN_IN = "Войти"
  private const val SIGN_OUT = "Выйти"
  private const val SHOW_ERROR = "Показать ошибку"
  private const val DISMISS_ERROR = "Закрыть"

  // View Activity: панель сессии и журнал, стек под ними, попап ошибки поверх всего. Попап — не запись стека:
  // экраны под ним видны и onHidden не получают; касание вне попапа закрывает его.
  class SessionView(
      private val holder: NavigationHolder,
  ) : StrataView<SessionState, Nothing, SessionActions>() {

      @Composable
      override fun Content(state: SessionState, actions: SessionActions) {
          Box(modifier = Modifier.fillMaxSize()) {
              Column(modifier = Modifier.fillMaxSize()) {
                  SessionBar(state, actions)
                  StrataNavHost(
                      holder = holder,
                      modifier = Modifier.weight(weight = 1f),
                      sceneStrategies = listOf(rememberListDetailStrategy(), rememberBottomSheetStrategy()),
                  )
              }
              state.error?.let { message -> ErrorPopup(message, actions) }
          }
      }

      @Composable
      private fun SessionBar(state: SessionState, actions: SessionActions) {
          Column(
              modifier = Modifier.background(Color.LightGray)
                  .padding(all = BAR_PADDING.dp),
          ) {
              Row(horizontalArrangement = Arrangement.spacedBy(BAR_PADDING.dp)) {
                  if (state.isSignedIn) {
                      BasicText(text = SIGN_OUT, modifier = Modifier.clickable { actions.signOut() })
                  } else {
                      BasicText(text = SIGN_IN, modifier = Modifier.clickable { actions.signIn() })
                  }
                  BasicText(text = SHOW_ERROR, modifier = Modifier.clickable { actions.showError() })
              }
              state.history.forEach { entry -> BasicText(text = entry) }
          }
      }

      @Composable
      private fun ErrorPopup(message: String, actions: SessionActions) {
          Box(
              modifier = Modifier.fillMaxSize()
                  .background(Color.Black.copy(alpha = SCRIM_ALPHA))
                  .clickable { actions.dismissError() },
              contentAlignment = Alignment.Center,
          ) {
              Column(
                  modifier = Modifier.background(Color.White)
                      .padding(all = POPUP_PADDING.dp),
              ) {
                  BasicText(text = message)
                  BasicText(text = DISMISS_ERROR, modifier = Modifier.clickable { actions.dismissError() })
              }
          }
      }
  }
  ```
- [x] 6. Запустить `./gradlew :sample:app-android:assembleDebug` — `BUILD SUCCESSFUL`
- [x] 7. Запустить `./gradlew :sample:app-android:check` — `BUILD SUCCESSFUL`
- [x] 8. Коммит: «ViewModel, Router и View сессии sample»

### Задача 7: `MainActivity` на базе, экран входа
- Изменить: `sample/app-android/.../MainActivity.kt` — целиком
- Изменить: `sample/app-android/.../navigation/DemoScreens.kt:26,42-47` — экран входа

- [x] 1. `DemoScreens.kt` — константа после `HOME_TITLE` (`:26`), фабрика в `demoScreens` (`:42-47`) и функция после `createHomeScreen`:
  ```kotlin
  private const val LOGIN_TITLE = "Вход: кнопка «Войти» на панели сверху"
  ```
  ```kotlin
      val demoScreens: Set<ScreenFactory<*>> = setOf(
          createLoginScreen(),
          createHomeScreen(),
          createItemScreen(),
          createPickerScreen(),
          createCounterScreen(),
      )
  ```
  ```kotlin
  private fun createLoginScreen(): ScreenFactory<DemoRoute.Login> {
      return screen<DemoRoute.Login> { _ ->
          DemoScreen(title = LOGIN_TITLE, actions = emptyMap())
      }
  }
  ```
- [x] 2. `MainActivity.kt` — целиком:
  ```kotlin
  package io.github.nakulov.strata.sample.app.android

  import io.github.nakulov.strata.navigation.Route
  import io.github.nakulov.strata.navigation.holder.NavigationHolder
  import io.github.nakulov.strata.navigation.screen.Screens
  import io.github.nakulov.strata.sample.app.android.navigation.DemoRoute
  import io.github.nakulov.strata.sample.app.android.navigation.createDemoScreens
  import io.github.nakulov.strata.sample.app.android.session.SessionActions
  import io.github.nakulov.strata.sample.app.android.session.SessionFeature
  import io.github.nakulov.strata.sample.app.android.session.SessionRouter
  import io.github.nakulov.strata.sample.app.android.session.SessionState
  import io.github.nakulov.strata.sample.app.android.session.SessionView
  import io.github.nakulov.strata.sample.app.android.session.SessionViewModel
  import io.github.nakulov.strata.screen.host.ActivityCloser
  import io.github.nakulov.strata.screen.host.StrataActivity
  import io.github.nakulov.strata.screen.log.StrataScreenLogger
  import io.github.nakulov.strata.screen.view.StrataView

  // Каталог примеров — задача #11; пока Activity показывает демо навигации под панелью сессии.
  class MainActivity : StrataActivity<SessionState, Nothing, SessionActions, SessionRouter, SessionViewModel>(
      viewModelClass = SessionViewModel::class,
  ) {

      override val screens: Screens = createDemoScreens()
      override val startRoute: Route = DemoRoute.Login

      override fun createViewModel(): SessionViewModel {
          return SessionViewModel(SessionFeature())
      }

      override fun createRouter(
          holder: NavigationHolder,
          closer: ActivityCloser,
          logger: StrataScreenLogger,
      ): SessionRouter {
          return SessionRouter(holder, logger)
      }

      override fun createView(holder: NavigationHolder): StrataView<SessionState, Nothing, SessionActions> {
          return SessionView(holder)
      }
  }
  ```
- [x] 3. Запустить `./gradlew :sample:app-android:assembleDebug` — `BUILD SUCCESSFUL`
- [x] 4. Запустить `./gradlew :sample:app-android:check` — `BUILD SUCCESSFUL`
- [x] 5. Коммит: «MainActivity sample на StrataActivity»

### Приёмка
- [x] Запустить `./gradlew build` — `BUILD SUCCESSFUL`
- [x] Что даёт этот PR — главная Activity на базе: вход и выход меняют стек, ошибка — попап поверх стека
- [x] Крайние случаи обработаны: убийство процесса — вход и дерево восстановлены, News не повторяются

## PR 3: Activity оплаты закрывается с результатом
**Объём:** `sample/app-android/.../payment/` — фича, Activity, контракт, Router, View; `AndroidManifest.xml`; ≈ 12 файлов

### Задача 8: фича оплаты
- Создать в `sample/app-android/src/main/kotlin/io/github/nakulov/strata/sample/app/android/payment/`: `PaymentAction.kt`, `PaymentActor.kt`, `PaymentNavigation.kt`, `PaymentFeature.kt`

- [x] 1. Код: `PaymentAction.kt`
  ```kotlin
  package io.github.nakulov.strata.sample.app.android.payment

  import io.github.nakulov.strata.core.action.Action
  import io.github.nakulov.strata.core.action.Wish

  sealed interface PaymentAction : Action {

      data object Pay : PaymentAction, Wish

      data object Cancel : PaymentAction, Wish
  }
  ```
- [x] 2. Код: `PaymentActor.kt`
  ```kotlin
  package io.github.nakulov.strata.sample.app.android.payment

  import io.github.nakulov.strata.core.actor.Actor
  import io.github.nakulov.strata.core.actor.Strategy
  import kotlinx.coroutines.flow.flowOf

  // Демо без оплаты: Effect — само действие.
  class PaymentActor : Actor<PaymentAction, Long, PaymentAction>() {

      init {
          on<PaymentAction.Pay>(
              strategy = Strategy.Sequential,
              errorFunction = { _ -> null },
          ) { action, _ -> flowOf(action) }
          on<PaymentAction.Cancel>(
              strategy = Strategy.Sequential,
              errorFunction = { _ -> null },
          ) { action, _ -> flowOf(action) }
      }
  }
  ```
- [x] 3. Код: `PaymentNavigation.kt`
  ```kotlin
  package io.github.nakulov.strata.sample.app.android.payment

  import io.github.nakulov.strata.screen.news.NavigationNews

  sealed interface PaymentNavigation : NavigationNews {

      data class Paid(
          val orderId: Long,
      ) : PaymentNavigation

      data object Cancelled : PaymentNavigation
  }
  ```
- [x] 4. Код: `PaymentFeature.kt`
  ```kotlin
  package io.github.nakulov.strata.sample.app.android.payment

  import io.github.nakulov.strata.core.Feature
  import io.github.nakulov.strata.core.processor.Reaction

  // Состояние — номер заказа из Intent: Intent система хранит сама, сохранять фичу не нужно.
  class PaymentFeature(
      orderId: Long,
  ) : Feature<PaymentAction, Long, PaymentAction, PaymentNavigation>(
      initialState = orderId,
      actor = PaymentActor(),
      reducer = { state, _ -> state },
      postProcessor = { state, effect ->
          when (effect) {
              is PaymentAction.Pay -> listOf(Reaction.Out(PaymentNavigation.Paid(orderId = state)))
              is PaymentAction.Cancel -> listOf(Reaction.Out(PaymentNavigation.Cancelled))
          }
      },
  )
  ```
- [x] 5. Запустить `./gradlew :sample:app-android:assembleDebug` — `BUILD SUCCESSFUL`
- [x] 6. Запустить `./gradlew :sample:app-android:check` — `BUILD SUCCESSFUL`
- [x] 7. Коммит: «Фича оплаты sample»

### Задача 9: `PaymentActivity` и контракт
- Создать в `.../payment/`: `PaymentContract.kt`, `PaymentRoute.kt`, `PaymentActions.kt`, `PaymentViewModel.kt`, `PaymentRouter.kt`, `PaymentView.kt`, `PaymentActivity.kt`
- Изменить: `sample/app-android/src/main/AndroidManifest.xml:12` — `PaymentActivity`

- [x] 1. Код: `PaymentContract.kt`
  ```kotlin
  package io.github.nakulov.strata.sample.app.android.payment

  import android.app.Activity
  import android.content.Context
  import android.content.Intent
  import androidx.activity.result.contract.ActivityResultContract

  private const val ORDER_ID = "orderId"
  private const val PAID_ORDER_ID = "paidOrderId"
  private const val NO_ORDER = 0L

  // Формат обмена с Activity оплаты — контракт приложения: вход — номер заказа, результат — номер оплаченного заказа,
  // отмена и «назад» — null.
  class PaymentContract : ActivityResultContract<Long, Long?>() {

      companion object {

          fun createPaidIntent(orderId: Long): Intent {
              return Intent().putExtra(PAID_ORDER_ID, orderId)
          }

          fun getOrderId(intent: Intent): Long {
              return intent.getLongExtra(ORDER_ID, NO_ORDER)
          }
      }

      override fun createIntent(context: Context, input: Long): Intent {
          return Intent(context, PaymentActivity::class.java).putExtra(ORDER_ID, input)
      }

      override fun parseResult(resultCode: Int, intent: Intent?): Long? {
          if (resultCode != Activity.RESULT_OK) return null
          return intent?.getLongExtra(PAID_ORDER_ID, NO_ORDER)
      }
  }
  ```
- [x] 2. Код: `PaymentRoute.kt`
  ```kotlin
  package io.github.nakulov.strata.sample.app.android.payment

  import io.github.nakulov.strata.navigation.Route
  import kotlinx.serialization.SerialName
  import kotlinx.serialization.Serializable

  @Serializable
  @SerialName("payment")
  data object PaymentRoute : Route
  ```
- [x] 3. Код: `PaymentActions.kt`
  ```kotlin
  package io.github.nakulov.strata.sample.app.android.payment

  interface PaymentActions {

      fun pay()

      fun cancel()
  }
  ```
- [x] 4. Код: `PaymentViewModel.kt`
  ```kotlin
  package io.github.nakulov.strata.sample.app.android.payment

  import io.github.nakulov.strata.core.accept
  import io.github.nakulov.strata.screen.viewmodel.StrataViewModel
  import io.github.nakulov.strata.screen.viewmodel.viewStateOf
  import kotlinx.coroutines.flow.StateFlow

  class PaymentViewModel(
      private val feature: PaymentFeature,
  ) : StrataViewModel<Long, Nothing, PaymentActions, PaymentRouter>(
      features = listOf(feature),
      eventClass = Nothing::class,
  ),
      PaymentActions {

      override val viewState: StateFlow<Long> = viewStateOf(feature) { orderId -> orderId }

      override val actions: PaymentActions
          get() = this

      override fun pay() {
          feature.accept(PaymentAction.Pay)
      }

      override fun cancel() {
          feature.accept(PaymentAction.Cancel)
      }
  }
  ```
- [x] 5. Код: `PaymentRouter.kt`
  ```kotlin
  package io.github.nakulov.strata.sample.app.android.payment

  import io.github.nakulov.strata.screen.host.ActivityCloser
  import io.github.nakulov.strata.screen.log.StrataScreenLogger
  import io.github.nakulov.strata.screen.news.Router

  // Закрытие с результатом — через ActivityCloser: closer приходит заново с Router в каждом onCreate.
  class PaymentRouter(
      private val closer: ActivityCloser,
      logger: StrataScreenLogger,
  ) : Router<PaymentNavigation, PaymentActions>(
      navigationClass = PaymentNavigation::class,
      logger = logger,
  ) {

      override fun onNavigation(news: PaymentNavigation) {
          when (news) {
              is PaymentNavigation.Paid -> closer.close(PaymentContract.createPaidIntent(news.orderId))
              is PaymentNavigation.Cancelled -> closer.close()
          }
      }
  }
  ```
- [x] 6. Код: `PaymentView.kt`
  ```kotlin
  package io.github.nakulov.strata.sample.app.android.payment

  import androidx.compose.foundation.background
  import androidx.compose.foundation.clickable
  import androidx.compose.foundation.layout.Arrangement
  import androidx.compose.foundation.layout.Column
  import androidx.compose.foundation.layout.Row
  import androidx.compose.foundation.layout.fillMaxSize
  import androidx.compose.foundation.layout.padding
  import androidx.compose.foundation.text.BasicText
  import androidx.compose.runtime.Composable
  import androidx.compose.ui.Modifier
  import androidx.compose.ui.graphics.Color
  import androidx.compose.ui.unit.dp
  import io.github.nakulov.strata.navigation.holder.NavigationHolder
  import io.github.nakulov.strata.navigation.host.StrataNavHost
  import io.github.nakulov.strata.screen.view.StrataView

  private const val BAR_PADDING = 8
  private const val ORDER_PREFIX = "Заказ №"
  private const val PAY = "Оплатить"
  private const val CANCEL = "Отменить"

  // View Activity оплаты: панель заказа, свой стек под ней.
  class PaymentView(
      private val holder: NavigationHolder,
  ) : StrataView<Long, Nothing, PaymentActions>() {

      @Composable
      override fun Content(state: Long, actions: PaymentActions) {
          Column(modifier = Modifier.fillMaxSize()) {
              Row(
                  modifier = Modifier.background(Color.LightGray)
                      .padding(all = BAR_PADDING.dp),
                  horizontalArrangement = Arrangement.spacedBy(BAR_PADDING.dp),
              ) {
                  BasicText(text = ORDER_PREFIX + state)
                  BasicText(text = PAY, modifier = Modifier.clickable { actions.pay() })
                  BasicText(text = CANCEL, modifier = Modifier.clickable { actions.cancel() })
              }
              StrataNavHost(holder = holder, modifier = Modifier.weight(weight = 1f))
          }
      }
  }
  ```
- [x] 7. Код: `PaymentActivity.kt`
  ```kotlin
  package io.github.nakulov.strata.sample.app.android.payment

  import io.github.nakulov.strata.navigation.Route
  import io.github.nakulov.strata.navigation.holder.NavigationHolder
  import io.github.nakulov.strata.navigation.screen.Screens
  import io.github.nakulov.strata.navigation.screen.screen
  import io.github.nakulov.strata.sample.app.android.navigation.DemoScreen
  import io.github.nakulov.strata.screen.host.ActivityCloser
  import io.github.nakulov.strata.screen.host.StrataActivity
  import io.github.nakulov.strata.screen.log.StrataScreenLogger
  import io.github.nakulov.strata.screen.view.StrataView

  private const val CONFIRM_TITLE = "Подтвердите оплату на панели сверху"

  // Вторая Activity со своим стеком: открывается контрактом PaymentContract, закрывается с результатом через Router.
  class PaymentActivity : StrataActivity<Long, Nothing, PaymentActions, PaymentRouter, PaymentViewModel>(
      viewModelClass = PaymentViewModel::class,
  ) {

      override val screens: Screens = Screens(
          setOf(screen<PaymentRoute> { _ -> DemoScreen(title = CONFIRM_TITLE, actions = emptyMap()) }),
      )
      override val startRoute: Route = PaymentRoute

      override fun createViewModel(): PaymentViewModel {
          return PaymentViewModel(PaymentFeature(orderId = PaymentContract.getOrderId(intent)))
      }

      override fun createRouter(
          holder: NavigationHolder,
          closer: ActivityCloser,
          logger: StrataScreenLogger,
      ): PaymentRouter {
          return PaymentRouter(closer, logger)
      }

      override fun createView(holder: NavigationHolder): StrataView<Long, Nothing, PaymentActions> {
          return PaymentView(holder)
      }
  }
  ```
- [x] 8. `AndroidManifest.xml` — после `</activity>` главной (`:12`):
  ```xml
          <activity
              android:name=".payment.PaymentActivity"
              android:exported="false" />
  ```
- [x] 9. Запустить `./gradlew :sample:app-android:assembleDebug` — `BUILD SUCCESSFUL`
- [x] 10. Запустить `./gradlew :sample:app-android:check` — `BUILD SUCCESSFUL`
- [x] 11. Коммит: «Activity оплаты sample с результатом»

### Приёмка
- [x] Запустить `./gradlew build` — `BUILD SUCCESSFUL`
- [x] Что даёт этот PR — Activity оплаты со своим стеком собирается, закрывается `ActivityCloser` с результатом или отменой
- [x] Крайние случаи обработаны: «назад» на корне стека оплаты — системное закрытие, контракт даёт `null`

## PR 4: главная Activity открывает оплату
**Объём:** `sample/app-android/.../session/` — `PaymentLauncher`, правки фичи, ViewModel, Router, View; `MainActivity.kt`; ≈ 11 файлов

### Задача 10: открытие оплаты и результат в действия сессии
- Создать: `.../session/PaymentLauncher.kt` — просьба Router открыть оплату
- Изменить: `.../session/SessionAction.kt`, `SessionActor.kt`, `SessionReducer.kt`, `SessionNews.kt`, `SessionFeature.kt` — действие `Pay` и News `OpenPayment`
- Изменить: `.../session/SessionActions.kt`, `SessionViewModel.kt` — `pay()`, `applyPayment(paidOrderId)`
- Изменить: `.../session/SessionRouter.kt` — `PaymentLauncher` в конструктор
- Изменить: `.../session/SessionView.kt` — кнопка оплаты
- Изменить: `.../MainActivity.kt` — лаунчер Activity Result API

- [x] 1. Код: `PaymentLauncher.kt`
  ```kotlin
  package io.github.nakulov.strata.sample.app.android.session

  // Открытие Activity оплаты: Router просит, Activity реализует лаунчером Activity Result API — навигация Activity
  // не знает.
  fun interface PaymentLauncher {

      fun open(orderId: Long)
  }
  ```
- [x] 2. `SessionAction.kt` — после `Record`:
  ```kotlin

      data class Pay(
          val orderId: Long,
      ) : SessionAction, Wish
  ```
- [x] 3. `SessionActor.kt` — в конце `init`:
  ```kotlin
          on<SessionAction.Pay>(
              strategy = Strategy.Sequential,
              errorFunction = { _ -> null },
          ) { action, _ -> flowOf(action) }
  ```
- [x] 4. `SessionReducer.kt` — ветка `when`:
  ```kotlin
              is SessionAction.Pay -> state
  ```
- [x] 5. `SessionNews.kt` — после `OpenLogin`:
  ```kotlin

      data class OpenPayment(
          val orderId: Long,
      ) : SessionNews, SessionNavigation
  ```
- [x] 6. `SessionFeature.kt` — ветка `postProcessor` перед `else`:
  ```kotlin
              is SessionAction.Pay -> listOf(Reaction.Out(SessionNews.OpenPayment(orderId = effect.orderId)))
  ```
- [x] 7. `SessionActions.kt` — после `dismissError()`:
  ```kotlin

      fun pay()

      fun applyPayment(paidOrderId: Long?)
  ```
- [x] 8. `SessionViewModel.kt` — константы после `ERROR_MESSAGE` и функции после `dismissError()`:
  ```kotlin
  private const val DEMO_ORDER_ID = 7L
  private const val PAID_PREFIX = "оплачен заказ "
  private const val PAYMENT_CANCELLED = "оплата отменена"
  ```
  ```kotlin
      override fun pay() {
          feature.accept(SessionAction.Pay(orderId = DEMO_ORDER_ID))
      }

      // Результат — в журнал рядом с onVisible: на устройстве видно, что пришло раньше.
      override fun applyPayment(paidOrderId: Long?) {
          val entry = paidOrderId?.let { orderId -> PAID_PREFIX + orderId } ?: PAYMENT_CANCELLED
          feature.accept(SessionAction.Record(entry = entry))
      }
  ```
- [x] 9. `SessionRouter.kt` — конструктор и ветка `when`:
  ```kotlin
  class SessionRouter(
      private val holder: NavigationHolder,
      private val paymentLauncher: PaymentLauncher,
      logger: StrataScreenLogger,
  ) : Router<SessionNavigation, SessionActions>(
  ```
  ```kotlin
              is SessionNews.OpenPayment -> paymentLauncher.open(news.orderId)
  ```
- [x] 10. `SessionView.kt` — константа и кнопка в `Row` панели после «Показать ошибку»:
  ```kotlin
  private const val PAY = "Оплатить заказ"
  ```
  ```kotlin
                  BasicText(text = PAY, modifier = Modifier.clickable { actions.pay() })
  ```
- [x] 11. `MainActivity.kt` — импорт `io.github.nakulov.strata.sample.app.android.payment.PaymentContract`, лаунчер после `startRoute` и Router:
  ```kotlin
      // Лаунчер регистрируется до STARTED — полем; результат после убийства процесса приходит после onCreate, когда
      // actions уже доступны.
      private val paymentLauncher = registerForActivityResult(PaymentContract()) { paidOrderId ->
          actions.applyPayment(paidOrderId)
      }
  ```
  ```kotlin
      override fun createRouter(
          holder: NavigationHolder,
          closer: ActivityCloser,
          logger: StrataScreenLogger,
      ): SessionRouter {
          return SessionRouter(
              holder,
              paymentLauncher = { orderId -> paymentLauncher.launch(orderId) },
              logger,
          )
      }
  ```
- [x] 12. Запустить `./gradlew :sample:app-android:assembleDebug` — `BUILD SUCCESSFUL`
- [x] 13. Запустить `./gradlew :sample:app-android:check` — `BUILD SUCCESSFUL`
- [x] 14. Коммит: «Главная Activity sample открывает оплату и получает результат»

### Приёмка
- [x] Запустить `./gradlew build` — `BUILD SUCCESSFUL`
- [x] Что даёт этот PR — главная Activity открывает оплату через `PaymentLauncher`, результат и отмена попадают в журнал сессии
- [x] Крайние случаи обработаны: отмена и «назад» в оплате — «оплата отменена»
- [x] Последний блок: критерии цели из «Обзора» — по пунктам

## Открыто
- Единый путь результата второй Activity через `Router.onResult` того, кто открыл, — пользователь — позже, вне этой задачи (после выпуска меняет API).
<!-- Дошёл до этого места — остановись и спроси. -->

## После завершения
- Ручная проверка sample Android на устройстве:
  1. Холодный старт — экран «Вход», журнал: `onCreate`, `onVisible(Navigation)`.
  2. «Войти» — стек сменился на главный демо (`NewStack`), кнопка «Выйти»; «Выйти» — снова «Вход».
  3. Войти, открыть «Пример: вкладки», «Показать ошибку» — попап поверх вкладок; журнал без `onHidden`; «Закрыть» и касание вне попапа закрывают.
  4. Поворот — стек и вход на месте, журнал: `onHidden(ConfigurationChange)`, `onVisible(ConfigurationChange)`, без второго `onCreate`.
  5. Убийство процесса («Don't keep activities» или `adb shell am kill`) — стек и вход восстановлены, журнал начинается с `onCreate`.
  6. «Оплатить заказ» — Activity оплаты «Заказ №7»; «Оплатить» — назад в главную, журнал: `onHidden(Navigation)`, `onVisible(Navigation)` и «оплачен заказ 7»; записать порядок результата и `onVisible`.
  7. Снова оплата — «Отменить», затем ещё раз — системное «назад»: оба раза «оплата отменена».
  8. «Назад» на корне главной — приложение закрывается системой; свернуть и вернуть — `onHidden(AppForeground)`, `onVisible(AppForeground)`.
- Заголовок #35: «Activity на механизме MVI Strata» — без модуля `strata-activity`.
