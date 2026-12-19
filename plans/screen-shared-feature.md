# Экран Strata без переходов и экран на общей фиче контейнера

**Цель:** описать экран без переходов без своего Router, а экран внутри контейнера — на фиче контейнера.
**Архитектура:** в `strata-screen` появляются пустой тип навигации `NoNavigation` и готовый `NoNavigationRouter` (`Router<NoNavigation, Any>`). `StrataViewModel` получает параметр `sharedFeatures` — фичи контейнера, которые экран только читает; все восемь `viewStateOf` принимают `FeatureHandle`. Правило «у каждого экрана есть фича» — SCREEN-9.
**Стек:** Kotlin Multiplatform, Compose Multiplatform, kotlinx.coroutines, Kotest + KotestKit, MockK.

---

## Ограничения
- Не трогать: `sample/` — сэмплы переводят другие подзадачи #145.
- Новых зависимостей у `strata-screen` нет.
- Порог покрытия `coverageMinBound = 99` (`strata-screen/build.gradle.kts`) не снижается.
<!-- Упёрся в ограничение — остановись, новый круг обсуждения с пользователем. -->

## Обзор
- Что реализуется: `NoNavigation`, `NoNavigationRouter`, параметр `sharedFeatures`, `viewStateOf` для `FeatureHandle`, правило SCREEN-9.
- Какую проблему решает, что даёт: экрану без переходов сейчас нужен свой пустой тип навигации и пустой Router; шаг мастера не может построить `viewState` из фичи оболочки.
- Как встраивается: пустые типы — рядом с `NoEvents` в `news/`; `sharedFeatures` по умолчанию пуст, существующие экраны не меняются.
- Критерии цели:
  - К1. Экран без переходов со своими действиями открывается с `NoNavigationRouter`, действие меняет состояние.
  - К2. Чужая News у `NoNavigationRouter` — ошибка с текстом, результат сверху — предупреждение в лог.
  - К3. `viewStateOf` принимает свои и общие фичи вместе и только общие; изменение общей фичи доходит до `viewState`.
  - К4. Фичи нет ни в `features`, ни в `sharedFeatures` — `IllegalArgumentException` с текстом при создании.
  - К5. `connect` не запускает общую фичу и не забирает её News.
  - К6. SCREEN-9 записано, из SCREEN-1 убрано «у экрана одна или несколько MVI-фич»; README описывает оба случая.
  - К7. `./gradlew check` зелёный, `sample/` не изменён.

## Контекст
- Задействованные файлы (`…` — `kotlin/io/github/nakulov/strata/screen`):
  - `strata-screen/src/commonMain/…/news/Router.kt:14` — `Router<NAV : NavigationNews, in ACTIONS>`, `dispatch` и `onResult`
  - `strata-screen/src/commonMain/…/news/NoEvents.kt:8` — образец пустого типа
  - `strata-screen/src/commonMain/…/viewmodel/StrataViewModel.kt:44,169` — `features`, `requireFeatures`
  - `strata-screen/src/commonMain/…/viewmodel/StateSource.kt:12,17` — источники состояния
  - `strata-screen/src/commonMain/…/viewmodel/ViewStateOf.kt` — восемь перегрузок
  - `strata-core/src/commonMain/kotlin/io/github/nakulov/strata/core/Feature.kt:40` — `Feature` уже наследует `FeatureHandle<ACTION, STATE>`
- Паттерны: тесты экрана — `StrataScreenSpec`, тестовая фича — `ScreenTestFeature` (настоящая `Feature`).
- Зависимости: PR 2 использует `NoNavigationRouter` из PR 1.

## Структура файлов
Новых пакетов нет. `main` — `strata-screen/src/commonMain/kotlin/io/github/nakulov/strata/screen`, `common` — `strata-screen/src/commonTest/kotlin/io/github/nakulov/strata/screen`, `desktop` — `strata-screen/src/desktopTest/kotlin/io/github/nakulov/strata/screen`.

PR 1 — экран без переходов:
- Создать: `main/news/NoNavigation.kt` — тип навигации экрана без переходов
- Создать: `main/news/NoNavigationRouter.kt` — Router такого экрана; вход: `NoNavigationRouter(logger: StrataScreenLogger)`
- Создать: `common/news/NoNavigationRouterSpec.kt`, `common/news/NoNavigationRouterSpecData.kt` — чужая News, результат сверху
- Создать: `common/fixture/viewmodel/NoNavigationActions.kt` — действия тестового экрана
- Создать: `common/fixture/viewmodel/NoNavigationViewModel.kt` — ViewModel тестового экрана
- Создать: `common/fixture/view/NoNavigationView.kt` — View тестового экрана
- Создать: `common/fixture/view/NoNavigationScreen.kt` — тестовый экран
- Изменить: `desktop/host/StrataScreenSpec.kt:187`, `desktop/host/StrataScreenSpecData.kt:20,45` — экран без переходов открывается
- Изменить: `strata-screen/README.md:103` — экран без переходов
- Изменить: `strata-screen/api/android/strata-screen.api`, `strata-screen/api/desktop/strata-screen.api` — порождённые
- Изменить, только если не прошёл порог покрытия (задача 1, шаг 5): `strata-screen/build.gradle.kts` — исключение `NoNavigationRouter` из отчёта

PR 2 — экран на общей фиче:
- Изменить: `main/viewmodel/StrataViewModel.kt:31,44,169` — параметр `sharedFeatures`, проверка фич
- Изменить: `main/viewmodel/StateSource.kt:9,12,17` — источники — `FeatureHandle`
- Изменить: `main/viewmodel/ViewStateOf.kt` — параметры перегрузок — `FeatureHandle`
- Создать: `desktop/viewmodel/SharedFeatureViewModel.kt` — тестовая ViewModel экрана в контейнере
- Изменить: `desktop/viewmodel/ViewStateOfSpec.kt:31,113`, `desktop/viewmodel/ViewStateOfSpecData.kt:20` — свои и общие фичи, забытая фича
- Изменить: `desktop/viewmodel/StrataViewModelSpec.kt:189` — общую фичу экран не запускает, её News не забирает
- Изменить: `strata-screen/README.md:37,40,162` — `sharedFeatures`
- Изменить: `docs/project/screen-layout.md:69,118` — SCREEN-1, SCREEN-9
- Изменить: `strata-screen/api/android/strata-screen.api`, `strata-screen/api/desktop/strata-screen.api` — порождённые

## Прогресс
- `[x]` — сразу после завершения; ➕ — новая задача (только с согласия пользователя); ⚠️ — проблема или блокер.
- Отклонение от объёма — обнови план. Всё — не молча: сообщай пользователю.
- План синхронен с фактической работой.

## Обзор решения
- Подходы: из груминга — `NoNavigation` + `NoNavigationRouter` и параметр `sharedFeatures`.
- Решения:
  - `NoNavigationRouter` — `Router<NoNavigation, Any>`: `ACTIONS` у `Router` контравариантен (`in`), поэтому один класс подходит к любым действиям.
  - Общую фичу запускает, сохраняет и разводит её News только контейнер: второй `start` упал бы, вторая подписка забирала бы News.
  - `sharedFeatures` — между `features` и `eventClass`, по умолчанию пуст; `features` обязателен.
  - В тексте ошибки о забытой фиче — имена классов вместо `toString()` с хешем объекта: текст понятен и проверяется тестом дословно.
- Как вписывается в систему: `news/` и `viewmodel/` — существующие пакеты, зависимостей между пакетами не прибавляется.
- Обратная совместимость: исходный код экранов с именованными аргументами (все вызовы в проекте) не меняется; двоичная не сохраняется — сигнатуры `viewStateOf` и конструктора в описании API другие, потребители пересобираются.
- Отклонено:
  - одна перегрузка `viewStateOf` для одного `FeatureHandle` — шаг со своей и общей фичей писал бы `combine` и `stateIn` вручную
  - `FeatureHandle` во всех перегрузках без `sharedFeatures` — пропала бы проверка забытой фичи
  - свой пустой Router у каждого экрана — классы без поведения скопируют как образец
  - уточнить строку в SCREEN-1 вместо SCREEN-9 — правило о границах модуля, на ревью сослаться неудобно
  - ошибка в `StrataViewModel`, если фич нет, — в чужом приложении статичный экран без фичи допустим
  - проверка при `connect`, что общая фича запущена, — новый признак в `FeatureHandle` и зависимость от порядка подключения

## Технические детали
- Ошибка чужой News: `NoNavigationRouter принимает NoNavigation, пришла …` (`Router.dispatch`).
- Ошибка забытой фичи: `<ViewModel>: фичи не в features и не в sharedFeatures — [<классы фич>]`.
- Поток данных: фича контейнера → `state` → `viewStateOf` в `viewModelScope` экрана → `viewState`. Wish экрана до запуска фичи ждёт в её очереди.
- Описание API обновляет `./gradlew :strata-screen:updateLegacyAbi`, сверяет `checkLegacyAbi` внутри `check` (`build-logic/convention/src/main/kotlin/strata.library.gradle.kts:21`).

## Состав работ
**Шаги реализации** (в этой кодовой базе):
- PR 1: экран без переходов обходится без своего Router
  - [x] Задача 1: `NoNavigation` и `NoNavigationRouter`
  - [x] Задача 2: экран без переходов в README
  - [ ] Приёмка
- PR 2: экран внутри контейнера строит состояние из общей фичи
  - [ ] Задача 3: `sharedFeatures` и `viewStateOf` для `FeatureHandle`
  - [ ] Задача 4: общая фича в README и SCREEN-9
  - [ ] Приёмка

**После завершения** (внешнее, без чекбоксов): нет.

## PR 1: экран без переходов обходится без своего Router
**Объём:** `NoNavigation`, `NoNavigationRouter`, их тесты и фикстуры, README, описание API; ≈ 13 файлов

### Задача 1: `NoNavigation` и `NoNavigationRouter`
- Создать: `main/news/NoNavigation.kt`, `main/news/NoNavigationRouter.kt`
- Создать: `common/news/NoNavigationRouterSpec.kt`, `common/news/NoNavigationRouterSpecData.kt`
- Создать: `common/fixture/viewmodel/NoNavigationActions.kt`, `common/fixture/viewmodel/NoNavigationViewModel.kt`, `common/fixture/view/NoNavigationView.kt`, `common/fixture/view/NoNavigationScreen.kt`
- Изменить: `desktop/host/StrataScreenSpec.kt`, `desktop/host/StrataScreenSpecData.kt`
- Изменить: `strata-screen/api/android/strata-screen.api`, `strata-screen/api/desktop/strata-screen.api`
- Изменить, только если не прошёл порог покрытия (шаг 5): `strata-screen/build.gradle.kts`

- [x] 1. Тесты: чужая News, результат сверху, экран без переходов меняет состояние

  `common/news/NoNavigationRouterSpecData.kt`:
  ```kotlin
  package io.github.nakulov.strata.screen.news

  const val NO_NAVIGATION_STRAY_COUNT = 2
  const val NO_NAVIGATION_RESULT_COUNT = 3
  const val NO_NAVIGATION_STRAY_NEWS = "NoNavigationRouter принимает NoNavigation, пришла Stray(count=2)"
  const val NO_NAVIGATION_UNHANDLED_RESULT = "NoNavigationRouter: результат не обработан — ScreenTestResult(count=3)"
  ```

  `common/news/NoNavigationRouterSpec.kt`:
  ```kotlin
  package io.github.nakulov.strata.screen.news

  import io.github.nakulov.kotestkit.shouldThrowWithMessageTest
  import io.github.nakulov.kotestkit.then
  import io.github.nakulov.kotestkit.`when`
  import io.github.nakulov.strata.screen.fixture.feature.ScreenTestNews
  import io.github.nakulov.strata.screen.fixture.news.ScreenTestResult
  import io.github.nakulov.strata.screen.log.StrataScreenLogger
  import io.github.nakulov.strata.screen.view.NoActions
  import io.kotest.core.spec.IsolationMode
  import io.kotest.core.spec.style.BehaviorSpec
  import io.mockk.mockk
  import io.mockk.verifySequence

  class NoNavigationRouterSpec : BehaviorSpec({
      isolationMode = IsolationMode.InstancePerRoot

      val logger = mockk<StrataScreenLogger>(relaxUnitFun = true)
      val router = NoNavigationRouter(logger)

      shouldThrowWithMessageTest<IllegalStateException>(message = NO_NAVIGATION_STRAY_NEWS) {
          router.dispatch(ScreenTestNews.Stray(count = NO_NAVIGATION_STRAY_COUNT))
      }
      given(name = "результат экрана сверху") {
          `when` {
              router.onResult(ScreenTestResult(count = NO_NAVIGATION_RESULT_COUNT), NoActions)
              then {
                  verifySequence { logger.warn(NO_NAVIGATION_UNHANDLED_RESULT) }
              }
          }
      }
  })
  ```

  `common/fixture/viewmodel/NoNavigationActions.kt`:
  ```kotlin
  package io.github.nakulov.strata.screen.fixture.viewmodel

  import io.github.nakulov.strata.screen.view.ViewActions

  interface NoNavigationActions : ViewActions {

      fun changeCount(value: Int)
  }
  ```

  `common/fixture/viewmodel/NoNavigationViewModel.kt`:
  ```kotlin
  package io.github.nakulov.strata.screen.fixture.viewmodel

  import io.github.nakulov.strata.core.accept
  import io.github.nakulov.strata.screen.fixture.feature.ScreenTestAction
  import io.github.nakulov.strata.screen.fixture.feature.ScreenTestFeature
  import io.github.nakulov.strata.screen.news.NoEvents
  import io.github.nakulov.strata.screen.news.NoNavigationRouter
  import io.github.nakulov.strata.screen.viewmodel.StrataViewModel
  import io.github.nakulov.strata.screen.viewmodel.viewStateOf
  import kotlinx.coroutines.flow.StateFlow

  // Экран без переходов, но со своими действиями: готовый Router подходит к любому типу действий.
  class NoNavigationViewModel(
      private val feature: ScreenTestFeature,
  ) : StrataViewModel<TestViewState, NoEvents, NoNavigationActions, NoNavigationRouter>(
      features = listOf(feature),
      eventClass = NoEvents::class,
  ),
      NoNavigationActions {

      override val viewState: StateFlow<TestViewState> = viewStateOf(feature) { count -> TestViewState(count = count) }

      override val actions: NoNavigationActions
          get() = this

      override fun changeCount(value: Int) {
          feature.accept(ScreenTestAction.Count(value = value))
      }
  }
  ```

  `common/fixture/view/NoNavigationView.kt`:
  ```kotlin
  package io.github.nakulov.strata.screen.fixture.view

  import androidx.compose.foundation.clickable
  import androidx.compose.foundation.text.BasicText
  import androidx.compose.runtime.Composable
  import androidx.compose.ui.Modifier
  import io.github.nakulov.strata.screen.fixture.viewmodel.NoNavigationActions
  import io.github.nakulov.strata.screen.fixture.viewmodel.TestViewState
  import io.github.nakulov.strata.screen.news.NoEvents
  import io.github.nakulov.strata.screen.view.StrataView

  class NoNavigationView(
      private val nextCount: Int,
  ) : StrataView<TestViewState, NoEvents, NoNavigationActions>() {

      @Composable
      override fun Content(state: TestViewState, actions: NoNavigationActions) {
          BasicText(
              text = SCREEN_COUNT_PREFIX + state.count,
              modifier = Modifier.clickable { actions.changeCount(nextCount) },
          )
      }
  }
  ```

  `common/fixture/view/NoNavigationScreen.kt`:
  ```kotlin
  package io.github.nakulov.strata.screen.fixture.view

  import io.github.nakulov.strata.navigation.holder.Navigator
  import io.github.nakulov.strata.screen.fixture.feature.ScreenTestFeature
  import io.github.nakulov.strata.screen.fixture.viewmodel.NoNavigationActions
  import io.github.nakulov.strata.screen.fixture.viewmodel.NoNavigationViewModel
  import io.github.nakulov.strata.screen.fixture.viewmodel.TestViewState
  import io.github.nakulov.strata.screen.host.StrataScreen
  import io.github.nakulov.strata.screen.log.StrataScreenLogger
  import io.github.nakulov.strata.screen.news.NoEvents
  import io.github.nakulov.strata.screen.news.NoNavigationRouter
  import io.github.nakulov.strata.screen.view.StrataView

  class NoNavigationScreen(
      private val feature: ScreenTestFeature,
      nextCount: Int,
  ) : StrataScreen<TestViewState, NoEvents, NoNavigationActions, NoNavigationRouter, NoNavigationViewModel>(
      viewModelClass = NoNavigationViewModel::class,
  ) {

      override val view: StrataView<TestViewState, NoEvents, NoNavigationActions> = NoNavigationView(nextCount)

      override fun createViewModel(): NoNavigationViewModel {
          return NoNavigationViewModel(feature)
      }

      override fun createRouter(navigator: Navigator, logger: StrataScreenLogger): NoNavigationRouter {
          return NoNavigationRouter(logger)
      }
  }
  ```

  `desktop/host/StrataScreenSpecData.kt` — импорт `io.github.nakulov.strata.screen.fixture.view.NoNavigationScreen` перед импортом `ScreenTestRoute`; константа перед `SCREEN_FEATURE_KEY`; функция перед `makeProbedTestHolder`:
  ```kotlin
  const val SCREEN_INITIAL_TEXT = "Счёт: 4"
  ```
  ```kotlin
  fun makeNoNavigationHolder(
      homeScreen: NoNavigationScreen,
      navigationLogger: StrataNavigationLogger,
  ): NavigationHolder {
      return testNavigationHolder(
          makeScreens { homeScreen.Content() },
          ScreenTestRoute.Home,
          navigationLogger,
      )
  }
  ```

  `desktop/host/StrataScreenSpec.kt` — импорты по алфавиту: `io.github.nakulov.strata.screen.fixture.feature.ScreenTestFeature`, `io.github.nakulov.strata.screen.fixture.view.NoNavigationScreen`, `io.kotest.matchers.shouldBe`; случай перед `given(name = "хранилище записи с фичами экрана")`:
  ```kotlin
      given(name = "действие экрана без переходов меняет состояние") {
          val feature = ScreenTestFeature(initialCount = SCREEN_INITIAL_COUNT)
          val holder = makeNoNavigationHolder(
              NoNavigationScreen(feature, nextCount = SCREEN_RESULT_COUNT),
              navigationLogger,
          )
          `when` {
              runComposeUiTest {
                  setTestHost(holder, logger, isShown)
                  onNodeWithText(SCREEN_INITIAL_TEXT).performClick()
                  waitForIdle()
                  isShown.value = false
                  waitForIdle()
              }
              then {
                  feature.state
                      .value shouldBe SCREEN_RESULT_COUNT
                  confirmVerified(logger)
              }
          }
      }
  ```
- [x] 2. Минимальный код: пустой тип навигации и его Router

  `main/news/NoNavigation.kt`:
  ```kotlin
  package io.github.nakulov.strata.screen.news

  /**
   * Навигация экрана, который никуда не переходит: Router такого экрана — [NoNavigationRouter]. Значений нет — фича
   * не может отправить `NoNavigation` как News.
   */
  public sealed interface NoNavigation : NavigationNews
  ```

  `main/news/NoNavigationRouter.kt`:
  ```kotlin
  package io.github.nakulov.strata.screen.news

  import io.github.nakulov.strata.screen.log.StrataScreenLogger

  /**
   * Router экрана, который никуда не переходит; подходит к любым действиям экрана. `NavigationNews` от фичи — ошибка,
   * результат экрана сверху — предупреждение в лог. Экран ждёт результат — нужен свой `Router<NoNavigation, …>`
   * с `onResult`.
   */
  public class NoNavigationRouter(
      logger: StrataScreenLogger,
  ) : Router<NoNavigation, Any>(
      navigationClass = NoNavigation::class,
      logger = logger,
  ) {

      override fun onNavigation(news: NoNavigation) {
          // У NoNavigation нет значений: вызвать функцию не с чем.
      }
  }
  ```
- [x] 3. Обновить описание API: `./gradlew :strata-screen:updateLegacyAbi` — `BUILD SUCCESSFUL`, в обоих файлах `strata-screen/api/*/strata-screen.api` появились `NoNavigation` и `NoNavigationRouter`
- [x] 4. Запустить `./gradlew :strata-screen:desktopTest --tests '*NoNavigationRouterSpec*' --tests '*StrataScreenSpec*'` — `BUILD SUCCESSFUL`
- [x] 5. Запустить `./gradlew :strata-screen:check` — `BUILD SUCCESSFUL`

  Порог покрытия должен пройти: на копии проекта с кодом обоих PR — 99,48 % при пороге 99. Только если упал именно `koverVerify` модуля `strata-screen` — в `strata-screen/build.gradle.kts`, в конец блока `excludes`, добавить исключение (согласовано на груминге) и запустить снова; порог не снижать:
  ```kotlin
                  // onNavigation вызвать нельзя: у NoNavigation нет значений. Ошибку чужой News и результат сверху
                  // проверяет NoNavigationRouterSpec.
                  classes("io.github.nakulov.strata.screen.news.NoNavigationRouter")
  ```
- [x] 6. Коммит — тест, код и описание API вместе

### Задача 2: экран без переходов в README
- Изменить: `strata-screen/README.md:103` — раздел «Router»

Тест: не применим — текст документации.

- [x] 1. После абзаца «Результат экрана сверху…», который заканчивается строкой «Activity и `actions`: после поворота экран создаёт новый.», добавить:
  ````markdown

  Экран никуда не переходит — свой Router не нужен, готовый `NoNavigationRouter` подходит к любым действиям:

  ```kotlin
  override fun createRouter(navigator: Navigator, logger: StrataScreenLogger): NoNavigationRouter {
      return NoNavigationRouter(logger)
  }
  ```

  `NavigationNews` от фичи такого экрана — ошибка, результат экрана сверху — предупреждение в лог. Экран без переходов
  ждёт результат — свой `Router<NoNavigation, SearchActions>(NoNavigation::class, logger)` с `onResult`.
  ````
- [x] 2. Коммит

### Приёмка
- [ ] Запустить `./gradlew check` — `BUILD SUCCESSFUL`
- [ ] Запустить `git diff --quiet origin/dev...HEAD -- sample` — код выхода 0: сэмплы не изменены
- [ ] Что даёт этот PR — проверено: К1, К2
- [ ] Крайние случаи обработаны: чужая News, результат сверху
- [ ] Документация: раздел «Router» в `strata-screen/README.md`

## PR 2: экран внутри контейнера строит состояние из общей фичи
**Объём:** `StrataViewModel`, `StateSource`, `ViewStateOf`, их тесты, README, `screen-layout.md`, описание API; ≈ 11 файлов

### Задача 3: `sharedFeatures` и `viewStateOf` для `FeatureHandle`
- Изменить: `main/viewmodel/StrataViewModel.kt`, `main/viewmodel/StateSource.kt`, `main/viewmodel/ViewStateOf.kt`
- Создать: `desktop/viewmodel/SharedFeatureViewModel.kt`
- Изменить: `desktop/viewmodel/ViewStateOfSpec.kt`, `desktop/viewmodel/ViewStateOfSpecData.kt`, `desktop/viewmodel/StrataViewModelSpec.kt`
- Изменить: `strata-screen/api/android/strata-screen.api`, `strata-screen/api/desktop/strata-screen.api`

- [ ] 1. Тесты: свои и общие фичи вместе, только общие, забытая фича, общую фичу экран не запускает и News не забирает

  `desktop/viewmodel/SharedFeatureViewModel.kt`:
  ```kotlin
  package io.github.nakulov.strata.screen.viewmodel

  import io.github.nakulov.strata.core.Feature
  import io.github.nakulov.strata.core.FeatureHandle
  import io.github.nakulov.strata.screen.news.NoEvents
  import io.github.nakulov.strata.screen.news.NoNavigationRouter
  import io.github.nakulov.strata.screen.news.ScreenNews
  import io.github.nakulov.strata.screen.view.NoActions
  import kotlinx.coroutines.flow.StateFlow

  // Экран внутри контейнера: состояние View — из своих фич (registered) и фич контейнера (shared).
  class SharedFeatureViewModel(
      registered: List<Feature<*, *, *, out ScreenNews>>,
      shared: List<FeatureHandle<*, *>>,
      feature1: FeatureHandle<*, Int>,
      feature2: FeatureHandle<*, Int>,
  ) : StrataViewModel<ArityViewState, NoEvents, NoActions, NoNavigationRouter>(
      features = registered,
      sharedFeatures = shared,
      eventClass = NoEvents::class,
  ) {

      override val viewState: StateFlow<ArityViewState> = viewStateOf(feature1, feature2) { value1, value2 ->
          ArityViewState(values = "$value1$value2")
      }

      override val actions: NoActions = NoActions
  }
  ```

  `desktop/viewmodel/ViewStateOfSpecData.kt` — в конец:
  ```kotlin
  const val SHARED_CHANGED_STATE = "180"
  const val SHARED_MISSING_FEATURE =
      "SharedFeatureViewModel: фичи не в features и не в sharedFeatures — [ScreenTestFeature]"
  ```

  `desktop/viewmodel/ViewStateOfSpec.kt` — импорты по алфавиту: `io.github.nakulov.kotestkit.TestOptions`, `io.github.nakulov.kotestkit.shouldThrowWithMessageTest`, `kotlinx.coroutines.CoroutineScope`, `kotlinx.coroutines.cancel`. Строку `afterSpec { Dispatchers.resetMain() }` заменить на:
  ```kotlin
      val containerScope = CoroutineScope(UnconfinedTestDispatcher())
      afterSpec {
          containerScope.cancel()
          Dispatchers.resetMain()
      }
  ```
  В конец спеки, после `shouldThrowExactlyTest<IllegalArgumentException> { … }`:
  ```kotlin
      withGivens(
          nameFn = { case -> "состояние экрана в контейнере: ${case.arg1}" },
          case(arg1 = "своя и общая фича", arg2 = listOf(feature1), arg3 = listOf(feature2)),
          case(arg1 = "только общие фичи", arg2 = emptyList(), arg3 = listOf(feature1, feature2)),
      ) { name, registered, shared ->
          shouldReturnTest(ArityViewState(values = ARITY_STATE_2), options = TestOptions(name)) {
              val step = SharedFeatureViewModel(
                  registered = registered,
                  shared = shared,
                  feature1 = feature1,
                  feature2 = feature2,
              )
              step.viewState
                  .value
          }
      }
      given(name = "изменилось состояние общей фичи") {
          val step = SharedFeatureViewModel(
              registered = listOf(feature1),
              shared = listOf(feature2),
              feature1 = feature1,
              feature2 = feature2,
          )
          // Общую фичу запускает контейнер, а не экран.
          feature2.start(containerScope)
          `when` {
              feature2.accept(ScreenTestAction.Count(value = ARITY_CHANGED_VALUE))
              then {
                  step.viewState
                      .value shouldBe ArityViewState(values = SHARED_CHANGED_STATE)
              }
          }
      }
      shouldThrowWithMessageTest<IllegalArgumentException>(message = SHARED_MISSING_FEATURE) {
          SharedFeatureViewModel(
              registered = listOf(feature1),
              shared = listOf(feature2),
              feature1 = feature1,
              feature2 = feature3,
          )
      }
  ```

  `desktop/viewmodel/StrataViewModelSpec.kt` — импорты по алфавиту: `io.github.nakulov.strata.screen.news.NoNavigationRouter`, `io.github.nakulov.strata.screen.news.ScreenNews`, `kotlinx.coroutines.CoroutineScope`, `kotlinx.coroutines.flow.launchIn`, `kotlinx.coroutines.flow.onEach`; случаи перед комментарием «Ошибка в корутине viewModelScope приходит в runTest…»:
  ```kotlin
      given(name = "общую фичу при подключении экран не запускает") {
          val shared = ScreenTestFeature(initialCount = VIEW_MODEL_INITIAL_COUNT)
          val step = SharedFeatureViewModel(
              registered = listOf(feature),
              shared = listOf(shared),
              feature1 = feature,
              feature2 = shared,
          )
          `when` {
              step.connect(
                  handle = SavedStateHandle(),
                  router = NoNavigationRouter(logger),
                  logger = logger,
              )
              shared.accept(ScreenTestAction.Count(value = VIEW_MODEL_SAVED_COUNT))
              then {
                  // Wish ждёт в очереди, пока фичу не запустит контейнер.
                  shared.state
                      .value shouldBe VIEW_MODEL_INITIAL_COUNT
              }
          }
      }
      given(name = "News общей фичи остаются контейнеру") {
          val newsConsumer = mockk<(ScreenNews) -> Unit>(relaxed = true)
          val containerScope = CoroutineScope(UnconfinedTestDispatcher())
          val shared = ScreenTestFeature(initialCount = VIEW_MODEL_INITIAL_COUNT)
          val step = SharedFeatureViewModel(
              registered = emptyList(),
              shared = listOf(shared),
              feature1 = shared,
              feature2 = shared,
          )
          shared.start(containerScope)
          `when` {
              step.connect(
                  handle = SavedStateHandle(),
                  router = NoNavigationRouter(logger),
                  logger = logger,
              )
              shared.accept(ScreenTestAction.Emit(ScreenTestNews.Stray(count = VIEW_MODEL_COUNTED_COUNT)))
              // Контейнер подписан после экрана: подписка экрана забрала бы News раньше.
              shared.news
                  .onEach { news -> newsConsumer(news) }
                  .launchIn(containerScope)
              containerScope.cancel()
              then {
                  verifySequence { newsConsumer(ScreenTestNews.Stray(count = VIEW_MODEL_COUNTED_COUNT)) }
              }
          }
      }
  ```
- [ ] 2. Минимальный код: `sharedFeatures`, источники и перегрузки — `FeatureHandle`

  `main/viewmodel/StrataViewModel.kt` — импорт `io.github.nakulov.strata.core.FeatureHandle` после `Feature`. KDoc класса, было:
  ```kotlin
   * каждом показе и скрытии экрана. [eventClass] — тип событий View: `SearchEvent::class`, без событий —
  ```
  стало:
  ```kotlin
   * каждом показе и скрытии экрана. [sharedFeatures] — только фичи, которыми владеет контейнер: экран читает их
   * состояние и отправляет им Wish, а запускает, сохраняет их и разводит их News ViewModel контейнера; своя фича в
   * этом списке не запустится. [eventClass] — тип событий View: `SearchEvent::class`, без событий —
  ```
  Параметры конструктора:
  ```kotlin
      private val features: List<Feature<*, *, *, out ScreenNews>>,
      private val sharedFeatures: List<FeatureHandle<*, *>> = emptyList(),
      private val eventClass: KClass<EVENT>,
  ```
  Функция `requireFeatures` целиком:
  ```kotlin
      private fun requireFeatures(used: List<FeatureHandle<*, *>>) {
          val available = features + sharedFeatures
          val missing = used.filterNot { feature -> feature in available }
              .map { feature -> feature::class.simpleName }
          require(missing.isEmpty()) {
              "${this::class.simpleName}: фичи не в features и не в sharedFeatures — $missing"
          }
      }
  ```

  `main/viewmodel/StateSource.kt` — импорт `Feature` заменить на `io.github.nakulov.strata.core.FeatureHandle`; комментарий и начало класса:
  ```kotlin
  // Состояние фич для viewStateOf: поток, текущее значение и фичи-источники. Текущее значение — начальное состояние
  // View без ожидания первого элемента; фичи — для проверки, что они из features или sharedFeatures ViewModel.
  // Сочетания по две и по три дают любое число фич до восьми — типизированно, без приведений.
  internal class StateSource<T>(
      val features: List<FeatureHandle<*, *>>,
      val flow: Flow<T>,
      private val valueSupplier: () -> T,
  ) {

      constructor(feature: FeatureHandle<*, T>) : this(
  ```

  `main/viewmodel/ViewStateOf.kt` — импорт `Feature` заменить на `io.github.nakulov.strata.core.FeatureHandle`; во всех восьми перегрузках тип параметра `Feature<*, S1, *, *>` … `Feature<*, S8, *, *>` заменить на `FeatureHandle<*, S1>` … `FeatureHandle<*, S8>`, тела не меняются. KDoc первой перегрузки:
  ```kotlin
  /**
   * Состояние View из состояния фичи: `override val viewState = viewStateOf(search) { state -> mapper.map(state) }`.
   * Начальное значение — из текущего состояния, дальше — при каждом изменении. Фичи — свои (`features`) и общие от
   * контейнера (`sharedFeatures`) в любом сочетании; фичи нет ни в одном списке ViewModel —
   * [IllegalArgumentException] при создании.
   */
  public fun <S1, VS : ViewState> StrataViewModel<*, *, *, *>.viewStateOf(
      feature1: FeatureHandle<*, S1>,
      mapFunction: (S1) -> VS,
  ): StateFlow<VS> {
  ```
- [ ] 3. Обновить описание API: `./gradlew :strata-screen:updateLegacyAbi` — `BUILD SUCCESSFUL`, в обоих файлах `strata-screen/api/*/strata-screen.api` `viewStateOf` принимает `FeatureHandle`
- [ ] 4. Запустить `./gradlew :strata-screen:desktopTest --tests '*ViewStateOfSpec*' --tests '*StrataViewModelSpec*'` — `BUILD SUCCESSFUL`
- [ ] 5. Запустить `./gradlew :strata-screen:check` — `BUILD SUCCESSFUL`
- [ ] 6. Коммит — тест, код и описание API вместе

### Задача 4: общая фича в README и SCREEN-9
- Изменить: `strata-screen/README.md:37,40,162`
- Изменить: `docs/project/screen-layout.md:69,118`

Тест: не применим — текст документации.

- [ ] 1. `strata-screen/README.md` — пункт `features`, было:
  ```markdown
  - `features` — фичи экрана: библиотека восстанавливает их после убийства процесса, запускает в `viewModelScope` и
    сохраняет; фича не из `features` в `viewStateOf` — ошибка при создании.
  ```
  стало:
  ```markdown
  - `features` — фичи экрана: библиотека восстанавливает их после убийства процесса, запускает в `viewModelScope` и
    сохраняет.
  - `sharedFeatures` — общие фичи контейнера, по умолчанию пусто. Экран читает их состояние и отправляет им Wish;
    запускает, сохраняет их и разводит их News только ViewModel контейнера. Своя фича здесь не запустится — её место в
    `features`.
  ```
- [ ] 2. `strata-screen/README.md` — пункт `viewStateOf`, в конец строки добавить: « Фичи — из `features` и `sharedFeatures` в любом сочетании; фичи нет ни в одном списке — ошибка при создании.»
- [ ] 3. `strata-screen/README.md`, «Контейнер с общей фичей» — после блока кода с `screen<AppRoute.EditStep>` добавить:
  ````markdown

  ViewModel шага объявляет общую фичу в `sharedFeatures`; своих фич у шага нет — `features` пуст:

  ```kotlin
  class EditStepViewModel(
      private val edit: FeatureHandle<EditAction, EditState>,
      mapper: EditStepViewStateMapper,
  ) : StrataViewModel<EditStepViewState, NoEvents, EditStepActions, NoNavigationRouter>(
      features = emptyList(),
      sharedFeatures = listOf(edit),
      eventClass = NoEvents::class,
  ), EditStepActions {

      override val viewState = viewStateOf(edit) { state -> mapper.map(state) }
      override val actions: EditStepActions get() = this

      override fun next() {
          edit.accept(EditAction.Next)
      }
  }
  ```

  Переход ведёт Router оболочки по News общей фичи, поэтому Router шага — `NoNavigationRouter`.
  ````
- [ ] 4. `docs/project/screen-layout.md`, SCREEN-1 — было: «- В модуле один или несколько экранов этой фичи, у экрана одна или несколько MVI-фич.», стало: «- В модуле один или несколько экранов этой фичи.»
- [ ] 5. `docs/project/screen-layout.md` — в конец файла:
  ```markdown

  ### SCREEN-9. У каждого экрана есть хотя бы одна MVI-фича
  Почему: логика и переходы экрана идут одним путём — через фичу, а не мимо неё во ViewModel.
  Проверка: ревью
  - Фича своя (`features`) или общая от контейнера (`sharedFeatures`): шаг мастера без своих данных работает на фиче оболочки.
  - Общая фича лежит у контейнера, в его `feature/<имя>/`. Вложенный экран зависит от контейнера, контейнер от него — нет.
  - Экран никуда не переходит — фича всё равно есть, Router — `NoNavigationRouter`.
  ```
- [ ] 6. Коммит

### Приёмка
- [ ] Запустить `./gradlew check` — `BUILD SUCCESSFUL`
- [ ] Запустить `git diff --quiet origin/dev...HEAD -- sample` — код выхода 0: сэмплы не изменены
- [ ] Что даёт этот PR — проверено: К3, К4, К5
- [ ] Крайние случаи обработаны: только общие фичи, забытая фича, общая фича ещё не запущена
- [ ] Критерии цели из «Обзора» — по пунктам К1–К7
- [ ] Документация: `strata-screen/README.md`, `docs/project/screen-layout.md`

## Открыто
- Нет.

## После завершения
- Ручных проверок нет: сэмплы не меняются, поведение проверяют тесты.
