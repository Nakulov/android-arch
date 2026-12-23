# Экран по объявлению собирает Dagger

**Цель:** `screenEntry<Route, View, ViewModel>()` с `@ScreenEntry` даёт модуль Dagger, который открывает экран.
**Архитектура:** `strata-dagger` — библиотека, которая собирает экран из частей графа и хранит компонент экрана рядом с его ViewModel. `strata-dagger-ksp` — процессор, который по объявлению печатает модуль Dagger. Ядро не меняется.
**Стек:** Kotlin 2.5.0 (KMP: Android и desktop), Compose Multiplatform 1.13.0, Dagger 2.61, KSP 2.3.16, KotlinPoet 2.5.0, kctfork 0.16.0

---

## Ограничения
- Не трогать: `strata-core`, `strata-navigation`, `strata-screen` — ядро не меняется (журнал #272, «Архитектура»)
- Не трогать: `sample/*` — пример на Dagger делает #281
- Не делать: `stack` (#276), `modules` и `customScreenEntry` (#274), Gradle-плагин (#280), понятные ошибки для `private` и `@ScreenScope` на View (#273)
<!-- Упёрся в ограничение — остановись, новый круг обсуждения с пользователем. -->

## Обзор
- Что реализуется: модули `strata-dagger` и `strata-dagger-ksp`, README с пометкой «в разработке».
- Какую проблему решает, что даёт: сейчас класс экрана, ViewModel, фичи и Router связывают руками, и зависимость фичи проходит через все слои. Теперь разработчик пишет одно объявление, остальное собирает Dagger.
- Как встраивается: созданный модуль кладёт `ScreenFactory` ядра в `Set<ScreenFactory<*>>`, приложение передаёт набор в `Screens(…)`.
- Критерии цели:
  - `screenEntry<Route, View, ViewModel>()` даёт модуль Dagger, который открывает экран
  - после пересоздания экрана компонент и ViewModel те же, а Router новый
  - `./gradlew build` проходит, нынешние семплы не изменены
  - Android-приложение на опубликованных артефактах с двумя модулями, в каждом свой `@Component` и экраны Strata, собирается (вручную, до слияния long-ветки)

## Контекст
- Задействованные файлы:
  - `strata-screen/src/commonMain/kotlin/io/github/nakulov/strata/screen/host/StrataScreen.kt` — базовый экран: `view`, `createViewModel()`, `createRouter(navigator, logger)`, `Content()`
  - `strata-navigation/src/commonMain/kotlin/io/github/nakulov/strata/navigation/screen/ScreenBuilder.kt` — `screen<R>` и `screen<R, O>`, их вызывает созданный код
  - `strata-navigation/src/commonMain/kotlin/io/github/nakulov/strata/navigation/screen/Screens.kt:61` — ошибка «Экран не зарегистрирован в Screens»
  - `strata-navigation/src/commonMain/kotlin/io/github/nakulov/strata/navigation/host/HostEntryFactory.kt` — новый навигатор записи, когда меняется стек над ней: Router создаётся заново и тогда
  - `build-logic/convention/src/main/kotlin/` — плагины `strata.library`, `strata.jvm.library`, `strata.compose`, `strata.serialization`
- Паттерны: `strata-detekt` — JVM-модуль, который знает классы ядра по полным именам, а тестируется на настоящих; `testNavigationHolder` — стек для UI-спек.
- Зависимости: груминг #279 (`plans/journal/groom-279.md`), эпик #272, общий эпик #10.
- Проверено до плана: весь код ниже собран в копии репозитория. `./gradlew build` зелёный, состояния после PR 1, PR 2 и PR 3 проходят `check` своих модулей сами по себе, Android-приложение собралось в APK и с `@Component` в каждой библиотеке, и с одним общим в `app`. На устройстве не запускалось.

## Структура файлов
Карта пакетов `strata-dagger` (`io.github.nakulov.strata.dagger`):
- корень — пометка API, которым пользуется только созданный код
- `entry` — объявление экрана
- `screen` — сборка экрана из частей графа
- `scope` — время жизни компонента экрана
- `fixture` (тесты) — экран поиска, общий для спек
- `graph` (тесты) — экран на настоящем графе Dagger

Карта пакетов `strata-dagger-ksp` (`io.github.nakulov.strata.dagger.ksp`):
- корень — вход KSP
- `entry` — чтение объявления в модель
- `code` — печать созданного кода
- `fixture` (тесты) — запуск компилятора

Источник структуры: груминг #279, «Архитектура»; чего там нет — `COM-PKG`: в документации проекта структуры нет.

Сборка:
- Изменить: `settings.gradle.kts:66` — оба модуля
- Изменить: `gradle/libs.versions.toml:21` — версии, библиотеки и плагины Dagger, KSP, KotlinPoet, kctfork
- Изменить: `build-logic/convention/build.gradle.kts:14` — плагин KSP доступен скриптам
- Создать: `build-logic/convention/src/main/kotlin/strata.ksp.gradle.kts` — подключение KSP
- Изменить: `detekt-project.yml:6` — оба модуля под правилами KDoc

`strata-dagger`, исходники — `src/commonMain/kotlin/io/github/nakulov/strata/dagger/`, тесты — `src/desktopTest/kotlin/io/github/nakulov/strata/dagger/`:
- Создать: `build.gradle.kts` — сборка модуля, Dagger запускается внутри
- Создать: `StrataDaggerGeneratedApi.kt` — пометка API созданного кода
- Создать: `screen/RouterFactory.kt` — создание Router; вход: `create(navigator, logger): ROUTER`
- Создать: `screen/ScreenParts.kt` — части экрана из графа
- Создать: `screen/InjectedScreen.kt` — база экрана на частях графа
- Создать: `screen/PlainScreen.kt` — экран без своего класса; вход: `plainScreen(viewModelClass, parts): StrataScreen`
- Создать: `screen/NoNavigationModule.kt` — Router для экрана без навигации
- Создать: `entry/ScreenEntry.kt` — аннотация объявления
- Создать: `entry/ScreenDeclaration.kt` — описание экрана
- Создать: `entry/ScreenEntryBuilder.kt` — функции объявления; вход: `screenEntry<R, V, VM>(…)`, `screenEntry<R, P, V, VM>(…, params)`
- Создать: `scope/ScreenScope.kt` — «один объект на экран»
- Создать: `scope/ComponentHolder.kt` — хранение компонента
- Создать: `scope/RememberInjectedScreen.kt` — экран из сохранённого компонента; вход: `rememberInjectedScreen(key, componentSupplier, screenFunction): SCREEN`
- Создать: `README.md` — как пользоваться
- Создать: `api/android/strata-dagger.api`, `api/desktop/strata-dagger.api` — дампы публичного API, их создаёт `updateLegacyAbi`
- Создать: тесты `screen/PlainScreenSpec.kt`, `screen/NoNavigationModuleSpec.kt`, `entry/ScreenEntryBuilderSpec.kt`, `scope/RememberInjectedScreenSpec.kt`, `scope/RememberInjectedScreenSpecData.kt`
- Создать: `fixture/` — `SearchViewState.kt`, `SearchRouter.kt`, `SearchView.kt`, `SearchViewModel.kt`, `SearchRoute.kt`, `SearchParams.kt`
- Создать: `graph/` — `PartsProbe.kt`, `ResultsSession.kt`, `ResultsView.kt`, `ResultsViewModel.kt`, `ResultsRouter.kt`, `ResultsEntry.kt`, `ResultsAppComponent.kt`, `ResultsEntrySpec.kt`, `ResultsEntrySpecData.kt`

`strata-dagger-ksp`, исходники — `src/main/kotlin/io/github/nakulov/strata/dagger/ksp/`, тесты — `src/test/kotlin/io/github/nakulov/strata/dagger/ksp/`:
- Создать: `build.gradle.kts` — сборка модуля
- Создать: `src/main/resources/META-INF/services/com.google.devtools.ksp.processing.SymbolProcessorProvider` — KSP находит процессор
- Создать: `ScreenEntryProcessorProvider.kt` — точка входа
- Создать: `ScreenEntryProcessor.kt` — проход по объявлениям
- Создать: `entry/ScreenEntryModel.kt` — модель объявления
- Создать: `entry/ScreenEntryReader.kt` — чтение объявления; вход: `read(property)`
- Создать: `entry/EntryReading.kt` — исход чтения
- Создать: `code/StrataNames.kt` — имена классов Strata
- Создать: `code/EntryNames.kt` — имена созданных классов
- Создать: `code/EntryFile.kt` — созданный файл; вход: `createEntryFile(entry): FileSpec`
- Создать: `code/ModuleCode.kt` — модуль экрана
- Создать: `code/ComponentCode.kt` — компоненты экрана и Router
- Создать: `code/RouterBindingsCode.kt` — модуль Router
- Создать: `api/strata-dagger-ksp.api` — дамп публичного API, его создаёт `updateLegacyAbi`
- Создать: тесты `ScreenEntryProcessorSpec.kt`, `ScreenEntryProcessorSpecData.kt`, `fixture/CompileEntry.kt`, `fixture/CompiledEntry.kt`, `fixture/OtherProcessor.kt`

## Прогресс
- `[x]` — сразу после завершения; ➕ — новая задача (только с согласия пользователя); ⚠️ — проблема или блокер.
- Отклонение от объёма — обнови план. Всё — не молча: сообщай пользователю.
- План синхронен с фактической работой.

## Обзор решения
- Подход и архитектура: из груминга — Dagger 2 с процессором на KSP.
- Решения:
  - у обычного экрана нет созданного класса: `plainScreen(VM::class, component.parts())` — процессору нужен только тип Router, остальные выводит компилятор
  - Dagger запускается в самой `strata-dagger` — `ScreenParts_Factory` публикуется с библиотекой и не повторяется в приложении с двумя `@Component`
  - модуль на каждое объявление: `historyEntry` → `HistoryEntryModule` — экраны одного файла могут уйти в разные стеки (#276)
  - `NoNavigationModule` лежит в библиотеке, а не создаётся у каждого экрана — он у всех одинаковый
  - `Dependencies(aggregating = true, …)` — найдено опытом: с `false` после правки одного файла с `@Component` сборка падает, «`ResultsEntryModule` could not be resolved»: KSP не показывает Dagger модуль, созданный раньше. Цена: объявления читаются при каждой правке модуля
  - `strata.ksp` исключает `build/generated` из detekt — найдено опытом: detekt проверяет и созданный код
- Отклонения от правил, утверждаются вместе с планом:
  - `@Suppress("AbstractClassCanBeConcreteClass")` на `InjectedScreen` — класс абстрактный намеренно: это база для экранов со своим кодом (#274)
  - `params` вместо имени с `…Function` (KT-NAME-11) — имя видит пользователь, согласовано на груминге
  - вложенный `Factory` в компоненте Dagger (KT-CLASS-9) — этого требует Dagger
  - `compileEntry` с логикой в тестах (KT-TEST-6) — результат компиляции целиком не сравнить: в нём папки запуска
  - `OtherProcessor` с логикой в тестах (KT-TEST-6) — мок не подойдёт: компилятору нужен настоящий файл
  - `graph/ResultsEntrySpec` — спека на весь путь экрана (KT-TEST-1): проверяется связка двух модулей, одного файла кода у неё нет
  - `StrataDaggerGeneratedApi` в корне модуля (COM-PKG-2) — пометка общая для `screen` и `scope`
- Как вписывается в систему: оба модуля публикуются вместе с остальными `strata-*`; до #280 KSP и процессор подключают руками.
- Обратная совместимость: не нужна — модули новые и помечены «в разработке».
- Запасной: нет — подход проверен сборкой целиком.
- Отклонено:
  - созданный класс экрана — процессор сам искал бы и печатал пять типов
  - `ScreenParts` без `@Inject` — одинаковая функция у каждого экрана
  - модуль на файл с объявлениями — в #276 его пришлось бы делить по стекам
  - `aggregating = false` — ломает повторную сборку
- Принятый минус: обновление Kotlin ждёт новую версию kctfork.

## Технические детали
- Структуры данных и изменения: по объявлению `searchEntry` создаётся один файл `SearchEntryModule.kt`:
  - `SearchEntryModule` — публичный, его вписывают в `@Component`
  - `SearchEntryBindings` — фабрика экрана в `Set<ScreenFactory<*>>`
  - `SearchEntryComponent` — `@Subcomponent` с `@ScreenScope`, отдаёт `parts()`, принимает `params`, если они есть
  - `SearchEntryRouterComponent`, `SearchEntryRouterBindings` — Router, `Navigator` и `StrataScreenLogger`; для `NoNavigationRouter` их нет
- Параметры и форматы: ключ компонента в хранилище — `strata.dagger.component.<полное имя объявления>`.
- Поток обработки: маршрут → фабрика → `params(route)` → компонент рядом с ViewModel → `parts()` → `plainScreen` → `Content()`.
- Тип Router процессор берёт из параметра `connect` у `StrataViewModel`, увиденного из ViewModel экрана: так работают и промежуточные базовые классы.

## Состав работ
**Шаги реализации** (в этой кодовой базе):
- PR 1: `strata-dagger` собирает экран из частей графа
  - [x] Задача 1: экран из частей графа
  - [x] Приёмка
- PR 2: экран описывается объявлением, а его компонент живёт вместе с ViewModel
  - [x] Задача 2: объявление экрана
  - [x] Задача 3: Router для экрана без навигации
  - [ ] Задача 4: компонент живёт вместе с ViewModel
  - [ ] Приёмка
- PR 3: процессор создаёт модуль Dagger по объявлению
  - [ ] Задача 5: процессор объявлений
  - [ ] Приёмка
- PR 4: экраном по объявлению можно пользоваться
  - [ ] Задача 6: ошибка на строке объявления и ожидание чужого типа
  - [ ] Задача 7: экран на настоящем графе
  - [ ] Задача 8: README
  - [ ] Приёмка

**После завершения** (внешнее, без чекбоксов):
- Android-приложение из двух модулей на артефактах из `~/.m2`

## PR 1: `strata-dagger` собирает экран из частей графа
**Объём:** сборка (6), `strata-dagger` — `StrataDaggerGeneratedApi` и `screen/` (5), спека и фикстуры (5), дампы API (2); ≈ 18 файлов

### Задача 1: экран из частей графа
Модуль, его код и спека — одним коммитом: порог покрытия 100 не пропустит модуль без спеки.

- Изменить: `settings.gradle.kts:66`, `gradle/libs.versions.toml:21`, `build-logic/convention/build.gradle.kts:14`, `detekt-project.yml:6`
- Создать: `build-logic/convention/src/main/kotlin/strata.ksp.gradle.kts`, `strata-dagger/build.gradle.kts`
- Создать: `StrataDaggerGeneratedApi.kt`, `screen/RouterFactory.kt`, `screen/ScreenParts.kt`, `screen/InjectedScreen.kt`, `screen/PlainScreen.kt`
- Создать: `fixture/SearchViewState.kt`, `fixture/SearchRouter.kt`, `fixture/SearchView.kt`, `fixture/SearchViewModel.kt`, `screen/PlainScreenSpec.kt`
- Создать: `api/android/strata-dagger.api`, `api/desktop/strata-dagger.api` — командой

- [x] 1. Сборка модуля.

  `settings.gradle.kts` — после `include(":strata-core-test")`:
  ```kotlin
  include(":strata-dagger")
  ```

  `gradle/libs.versions.toml` — в `[versions]` после `detekt = …`:
  ```toml
  ksp = "2.3.16"
  dagger = "2.61"
  ```
  в `[libraries]` после `detekt-test = …`:
  ```toml

  # Dagger (strata-dagger)
  dagger = { module = "com.google.dagger:dagger", version.ref = "dagger" }
  dagger-compiler = { module = "com.google.dagger:dagger-compiler", version.ref = "dagger" }
  ```
  в `[plugins]` после `standards-kotlin = …`:
  ```toml
  ksp = { id = "com.google.devtools.ksp", version.ref = "ksp" }
  ```
  и после `strata-serialization = …`:
  ```toml
  strata-ksp = { id = "strata.ksp" }
  ```

  `build-logic/convention/build.gradle.kts` — после `implementation(libs.plugins.standards.kotlin.toMarker())`:
  ```kotlin
      implementation(libs.plugins.ksp.toMarker())
  ```

  `detekt-project.yml` — после `- '**/strata-core/src/*Main/**'`:
  ```yaml
        - '**/strata-dagger/src/*Main/**'
  ```

  `build-logic/convention/src/main/kotlin/strata.ksp.gradle.kts`:
  ```kotlin
  import dev.detekt.gradle.Detekt

  // KSP: запускает процессоры, которые создают код при сборке. Сами процессоры модуль подключает к каждой цели
  // (`kspDesktop`, `kspAndroid`).
  plugins {
      id(/* id = */ "com.google.devtools.ksp")
  }

  // Созданный код никто не правит: стандарт проверяет только написанный.
  tasks.withType<Detekt>()
      .configureEach {
          exclude { element ->
              val file = element.file
              "/build/generated/" in file.invariantSeparatorsPath
          }
      }
  ```

  `strata-dagger/build.gradle.kts`:
  ```kotlin
  import com.android.build.api.dsl.KotlinMultiplatformAndroidLibraryTarget

  plugins {
      alias(libs.plugins.strata.library)
      alias(libs.plugins.strata.compose)
      alias(libs.plugins.strata.ksp)
  }

  kotlin {
      extensions.configure<KotlinMultiplatformAndroidLibraryTarget> {
          // Dagger создаёт фабрики на Java: без этого цель Android их не скомпилирует.
          withJava()
      }
      sourceSets {
          commonMain.dependencies {
              api(projects.strataScreen)
              api(libs.dagger)
          }
          getByName(/* name = */ "desktopTest").dependencies {
              implementation(libs.compose.foundation)
          }
      }
  }

  // Dagger запускается в самой библиотеке: фабрики её классов публикуются вместе с ней. Иначе каждый модуль с
  // @Component создал бы их заново, и приложение с двумя такими модулями не собралось бы — класс повторяется.
  dependencies {
      add(/* configurationName = */ "kspDesktop", libs.dagger.compiler)
      add(/* configurationName = */ "kspAndroid", libs.dagger.compiler)
  }

  // Порог — замер (KT-TEST-7): поднимается, не снижается.
  standards {
      coverageMinBound = 100
  }

  kover {
      reports {
          filters {
              excludes {
                  // Код создаёт Dagger: его проверяет сам Dagger.
                  classes(
                      "io.github.nakulov.strata.dagger.*_*Factory",
                      "io.github.nakulov.strata.dagger.*_*Factory\$*",
                  )
              }
          }
      }
  }
  ```

- [x] 2. Тест: View, ViewModel и Router экрана — из частей графа.

  `fixture/SearchViewState.kt`:
  ```kotlin
  package io.github.nakulov.strata.dagger.fixture

  import io.github.nakulov.strata.screen.view.ViewState

  data class SearchViewState(
      val query: String,
  ) : ViewState
  ```

  `fixture/SearchRouter.kt`:
  ```kotlin
  package io.github.nakulov.strata.dagger.fixture

  import io.github.nakulov.strata.screen.log.StrataScreenLogger
  import io.github.nakulov.strata.screen.news.NoNavigation
  import io.github.nakulov.strata.screen.news.Router
  import io.github.nakulov.strata.screen.view.NoActions

  class SearchRouter(
      logger: StrataScreenLogger,
  ) : Router<NoNavigation, NoActions>(
      navigationClass = NoNavigation::class,
      logger = logger,
  ) {

      override fun onNavigation(news: NoNavigation) {
          // У NoNavigation нет значений: вызвать функцию не с чем.
      }
  }
  ```

  `fixture/SearchView.kt`:
  ```kotlin
  package io.github.nakulov.strata.dagger.fixture

  import androidx.compose.foundation.text.BasicText
  import androidx.compose.runtime.Composable
  import io.github.nakulov.strata.screen.news.NoEvents
  import io.github.nakulov.strata.screen.view.NoActions
  import io.github.nakulov.strata.screen.view.StrataView

  class SearchView : StrataView<SearchViewState, NoEvents, NoActions>() {

      @Composable
      override fun Content(state: SearchViewState, actions: NoActions) {
          BasicText(text = state.query)
      }
  }
  ```

  `fixture/SearchViewModel.kt`:
  ```kotlin
  package io.github.nakulov.strata.dagger.fixture

  import io.github.nakulov.strata.screen.news.NoEvents
  import io.github.nakulov.strata.screen.view.NoActions
  import io.github.nakulov.strata.screen.viewmodel.StrataViewModel
  import kotlinx.coroutines.flow.MutableStateFlow
  import kotlinx.coroutines.flow.StateFlow

  // Без фич: проверяется, кто и когда создаёт части экрана, а не их логика.
  class SearchViewModel(
      query: String,
  ) : StrataViewModel<SearchViewState, NoEvents, NoActions, SearchRouter>(
      features = emptyList(),
      eventClass = NoEvents::class,
  ) {

      override val viewState: StateFlow<SearchViewState> = MutableStateFlow(SearchViewState(query = query))

      override val actions: NoActions = NoActions
  }
  ```

  `screen/PlainScreenSpec.kt`:
  ```kotlin
  package io.github.nakulov.strata.dagger.screen

  import io.github.nakulov.kotestkit.TestOptions
  import io.github.nakulov.kotestkit.shouldReturnTest
  import io.github.nakulov.strata.dagger.StrataDaggerGeneratedApi
  import io.github.nakulov.strata.dagger.fixture.SearchRouter
  import io.github.nakulov.strata.dagger.fixture.SearchView
  import io.github.nakulov.strata.dagger.fixture.SearchViewModel
  import io.github.nakulov.strata.navigation.holder.Navigator
  import io.github.nakulov.strata.screen.log.StrataScreenLogger
  import io.kotest.core.spec.IsolationMode
  import io.kotest.core.spec.style.BehaviorSpec
  import io.mockk.every
  import io.mockk.mockk
  import javax.inject.Provider

  @OptIn(StrataDaggerGeneratedApi::class)
  class PlainScreenSpec : BehaviorSpec({
      isolationMode = IsolationMode.InstancePerRoot

      val view = mockk<SearchView>()
      val viewModel = mockk<SearchViewModel>()
      val router = mockk<SearchRouter>()
      val navigator = mockk<Navigator>()
      val logger = mockk<StrataScreenLogger>()
      val viewModels = mockk<Provider<SearchViewModel>> {
          every { get() } returns viewModel
      }
      val routers = mockk<RouterFactory<SearchRouter>> {
          every { create(navigator, logger) } returns router
      }
      val parts = ScreenParts(
          view,
          viewModels,
          routers,
      )
      val screen = plainScreen(SearchViewModel::class, parts)

      shouldReturnTest(expected = view, options = TestOptions(name = "View — из частей")) {
          screen.view
      }
      shouldReturnTest(expected = viewModel, options = TestOptions(name = "ViewModel создаёт Dagger")) {
          screen.createViewModel()
      }
      shouldReturnTest(expected = router, options = TestOptions(name = "Router — с навигацией и логом экрана")) {
          screen.createRouter(navigator, logger)
      }
  })
  ```

- [x] 3. Минимальный код: части графа и экран на них.

  `StrataDaggerGeneratedApi.kt`:
  ```kotlin
  package io.github.nakulov.strata.dagger

  /**
   * Помечает то, чем пользуется только код, созданный `strata-dagger-ksp`. Приложение это не вызывает: в следующей
   * версии имена и параметры могут измениться вместе с созданным кодом.
   */
  @RequiresOptIn(
      message = "Только для кода, созданного strata-dagger-ksp",
      level = RequiresOptIn.Level.ERROR,
  )
  @Retention(AnnotationRetention.BINARY)
  @Target(AnnotationTarget.CLASS, AnnotationTarget.FUNCTION)
  public annotation class StrataDaggerGeneratedApi
  ```

  `screen/RouterFactory.kt`:
  ```kotlin
  package io.github.nakulov.strata.dagger.screen

  import io.github.nakulov.strata.dagger.StrataDaggerGeneratedApi
  import io.github.nakulov.strata.navigation.holder.Navigator
  import io.github.nakulov.strata.screen.log.StrataScreenLogger

  /**
   * Создаёт Router экрана. Навигацию и лог экран получает только при показе, поэтому Router нельзя создать вместе с
   * остальными частями экрана.
   *
   * @param ROUTER Router экрана
   */
  // Без out: с ним Dagger искал бы RouterFactory<? extends ROUTER>, а создан RouterFactory<ROUTER>.
  @StrataDaggerGeneratedApi
  public fun interface RouterFactory<ROUTER> {

      /**
       * Создаёт новый Router.
       *
       * @param navigator навигация этого экрана
       * @param logger лог экрана
       * @return новый Router
       */
      public fun create(navigator: Navigator, logger: StrataScreenLogger): ROUTER
  }
  ```

  `screen/ScreenParts.kt`:
  ```kotlin
  package io.github.nakulov.strata.dagger.screen

  import io.github.nakulov.strata.dagger.StrataDaggerGeneratedApi
  import javax.inject.Inject
  import javax.inject.Provider

  /**
   * Части экрана, которые создаёт Dagger: View, ViewModel и Router.
   *
   * @param V View экрана
   * @param VM ViewModel экрана
   * @param ROUTER Router экрана
   * @property view View; новая у каждого объекта частей
   * @property viewModels создаёт ViewModel; экран вызывает его один раз, пока он есть в стеке
   * @property routers создаёт Router при каждом появлении экрана
   */
  @StrataDaggerGeneratedApi
  public class ScreenParts<V, VM, ROUTER>
  @Inject constructor(
      internal val view: V,
      internal val viewModels: Provider<VM>,
      internal val routers: RouterFactory<ROUTER>,
  )
  ```

  `screen/InjectedScreen.kt`:
  ````kotlin
  package io.github.nakulov.strata.dagger.screen

  import io.github.nakulov.strata.dagger.StrataDaggerGeneratedApi
  import io.github.nakulov.strata.navigation.holder.Navigator
  import io.github.nakulov.strata.screen.host.StrataScreen
  import io.github.nakulov.strata.screen.log.StrataScreenLogger
  import io.github.nakulov.strata.screen.news.Router
  import io.github.nakulov.strata.screen.news.ViewNews
  import io.github.nakulov.strata.screen.view.StrataView
  import io.github.nakulov.strata.screen.view.ViewActions
  import io.github.nakulov.strata.screen.view.ViewState
  import io.github.nakulov.strata.screen.viewmodel.StrataViewModel
  import kotlin.reflect.KClass

  /**
   * Базовый класс экрана, части которого создаёт Dagger.
   *
   * ### Когда
   * Экрану мало готового [plainScreen]: у него есть свой код. Класс ещё может измениться вместе с созданным кодом,
   * поэтому наследнику нужен `@OptIn`.
   *
   * ### Как работает
   * View берётся из [ScreenParts] сразу. ViewModel и Router создаются, когда их просит [StrataScreen]: ViewModel — один
   * раз, пока экран есть в стеке, Router — при каждом появлении экрана.
   *
   * ### Пример
   * ```
   * @OptIn(StrataDaggerGeneratedApi::class)
   * class SearchScreen(
   *     parts: ScreenParts<SearchView, SearchViewModel, SearchRouter>,
   * ) : InjectedScreen<SearchViewState, SearchEvent, SearchActions, SearchRouter, SearchViewModel>(
   *     viewModelClass = SearchViewModel::class,
   *     parts = parts,
   * )
   * ```
   *
   * @param STATE состояние View
   * @param EVENT события View
   * @param ACTIONS действия экрана
   * @param ROUTER Router экрана
   * @param VM ViewModel экрана
   * @param viewModelClass класс [VM]: по нему ViewModel находят в хранилище
   * @param parts части экрана из Dagger
   */
  // Подавление согласовано в плане: класс абстрактный намеренно — это база для экранов со своим кодом, а готовый экран
  // даёт plainScreen.
  @Suppress("AbstractClassCanBeConcreteClass")
  @StrataDaggerGeneratedApi
  public abstract class InjectedScreen<
      STATE : ViewState,
      EVENT : ViewNews,
      ACTIONS : ViewActions,
      ROUTER : Router<*, ACTIONS>,
      VM : StrataViewModel<STATE, EVENT, ACTIONS, ROUTER>,
      >(
      viewModelClass: KClass<VM>,
      private val parts: ScreenParts<out StrataView<STATE, EVENT, ACTIONS>, VM, ROUTER>,
  ) : StrataScreen<STATE, EVENT, ACTIONS, ROUTER, VM>(viewModelClass) {

      final override val view: StrataView<STATE, EVENT, ACTIONS> = parts.view

      final override fun createViewModel(): VM {
          return parts.viewModels
              .get()
      }

      final override fun createRouter(navigator: Navigator, logger: StrataScreenLogger): ROUTER {
          return parts.routers
              .create(navigator, logger)
      }
  }
  ````

  `screen/PlainScreen.kt`:
  ````kotlin
  package io.github.nakulov.strata.dagger.screen

  import io.github.nakulov.strata.dagger.StrataDaggerGeneratedApi
  import io.github.nakulov.strata.screen.host.StrataScreen
  import io.github.nakulov.strata.screen.news.Router
  import io.github.nakulov.strata.screen.news.ViewNews
  import io.github.nakulov.strata.screen.view.StrataView
  import io.github.nakulov.strata.screen.view.ViewActions
  import io.github.nakulov.strata.screen.view.ViewState
  import io.github.nakulov.strata.screen.viewmodel.StrataViewModel
  import kotlin.reflect.KClass

  /**
   * Собирает экран без своего класса из частей, которые создал Dagger. Все типы, кроме частей, выводит компилятор.
   *
   * ### Пример
   * ```
   * plainScreen(SearchViewModel::class, component.parts()).Content()
   * ```
   *
   * @param STATE состояние View
   * @param EVENT события View
   * @param ACTIONS действия экрана
   * @param ROUTER Router экрана
   * @param VM ViewModel экрана
   * @param viewModelClass класс [VM]: по нему ViewModel находят в хранилище
   * @param parts части экрана из Dagger
   * @return новый экран
   */
  @StrataDaggerGeneratedApi
  public fun <
      STATE : ViewState,
      EVENT : ViewNews,
      ACTIONS : ViewActions,
      ROUTER : Router<*, ACTIONS>,
      VM : StrataViewModel<STATE, EVENT, ACTIONS, ROUTER>,
      > plainScreen(
      viewModelClass: KClass<VM>,
      parts: ScreenParts<out StrataView<STATE, EVENT, ACTIONS>, VM, ROUTER>,
  ): StrataScreen<STATE, EVENT, ACTIONS, ROUTER, VM> {
      // Своих отличий у экрана нет: InjectedScreen абстрактный, потому что от него наследуют экраны со своим кодом.
      return object : InjectedScreen<STATE, EVENT, ACTIONS, ROUTER, VM>(viewModelClass, parts) {}
  }
  ````

- [x] 4. Запустить `./gradlew :strata-dagger:desktopTest --tests '*PlainScreenSpec*'` — `BUILD SUCCESSFUL`
- [x] 5. Запустить `./gradlew :strata-dagger:updateLegacyAbi`, затем отдельной командой `./gradlew :strata-dagger:check` — `BUILD SUCCESSFUL`. Вместе их запускать нельзя: Gradle откажет из-за неявной зависимости. `ScreenParts_Factory` есть в дампе desktop; в дампе Android её нет, поэтому для Android — `ScreenParts_Factory.class` в `strata-dagger/build/intermediates/runtime_library_classes_jar/androidMain/bundleAndroidMainClassesToRuntimeJar/classes.jar` (`unzip -l`)
- [x] 6. Коммит — модуль, тест, код и дампы вместе

### Приёмка
- [x] Запустить `./gradlew :strata-dagger:check` — `BUILD SUCCESSFUL`
- [x] Запустить `./gradlew build` — `BUILD SUCCESSFUL`
- [x] Что даёт этот PR — проверено: `PlainScreenSpec` зелёная
- [x] Крайние случаи обработаны: `ScreenParts_Factory` собрана для обеих целей — есть в дампе desktop и в `classes.jar` Android (путь — в шаге 5 задачи 1)

## PR 2: экран описывается объявлением, а его компонент живёт вместе с ViewModel
**Объём:** `strata-dagger` — `entry/` (3), `scope/` (3), `NoNavigationModule` (1), спеки (4) и фикстуры (2), сборка (1), дампы API (2); ≈ 16 файлов

### Задача 2: объявление экрана
- Изменить: `strata-dagger/build.gradle.kts:3` — плагин сериализации для маршрутов в тестах
- Создать: `entry/ScreenEntry.kt`, `entry/ScreenDeclaration.kt`, `entry/ScreenEntryBuilder.kt`
- Создать: `fixture/SearchRoute.kt`, `fixture/SearchParams.kt`, `entry/ScreenEntryBuilderSpec.kt`
- Изменить: `api/android/strata-dagger.api`, `api/desktop/strata-dagger.api` — командой

- [x] 1. Тест: данные экрана строятся по маршруту, без `params` данных нет.

  `strata-dagger/build.gradle.kts` — в `plugins` после `alias(libs.plugins.strata.ksp)`:
  ```kotlin
      // Тесты объявляют маршруты (@Serializable).
      alias(libs.plugins.strata.serialization)
  ```

  `fixture/SearchRoute.kt`:
  ```kotlin
  package io.github.nakulov.strata.dagger.fixture

  import io.github.nakulov.strata.navigation.Route
  import kotlinx.serialization.SerialName
  import kotlinx.serialization.Serializable

  // Без @Serializable: родитель не корень сериализации — Screens сохраняет маршруты полиморфно по классам экранов.
  sealed interface SearchRoute : Route {

      @Serializable
      @SerialName("home")
      data object Home : SearchRoute

      @Serializable
      @SerialName("results")
      data class Results(
          @SerialName("query")
          val query: String,
      ) : SearchRoute
  }
  ```

  `fixture/SearchParams.kt`:
  ```kotlin
  package io.github.nakulov.strata.dagger.fixture

  data class SearchParams(
      val query: String,
  )
  ```

  `entry/ScreenEntryBuilderSpec.kt`:
  ```kotlin
  package io.github.nakulov.strata.dagger.entry

  import io.github.nakulov.kotestkit.TestOptions
  import io.github.nakulov.kotestkit.shouldReturnTest
  import io.github.nakulov.strata.dagger.fixture.SearchParams
  import io.github.nakulov.strata.dagger.fixture.SearchRoute
  import io.github.nakulov.strata.dagger.fixture.SearchView
  import io.github.nakulov.strata.dagger.fixture.SearchViewModel
  import io.kotest.core.spec.style.BehaviorSpec

  private const val QUERY = "kotlin"

  class ScreenEntryBuilderSpec : BehaviorSpec({
      shouldReturnTest(expected = Unit, options = TestOptions(name = "экран без данных")) {
          screenEntry<SearchRoute.Home, SearchView, SearchViewModel>().params(SearchRoute.Home)
      }
      shouldReturnTest(expected = SearchParams(query = QUERY), options = TestOptions(name = "данные из маршрута")) {
          val entry = screenEntry<SearchRoute.Results, SearchParams, SearchView, SearchViewModel>(
              params = { route -> SearchParams(query = route.query) },
          )
          entry.params(SearchRoute.Results(query = QUERY))
      }
  })
  ```

- [x] 2. Минимальный код: аннотация, описание экрана и две функции объявления.

  `entry/ScreenEntry.kt`:
  ````kotlin
  package io.github.nakulov.strata.dagger.entry

  /**
   * Помечает объявление экрана: по нему `strata-dagger-ksp` создаёт модуль Dagger, который открывает экран.
   *
   * ### Как работает
   * Ставится на свойство верхнего уровня, значение которого — [screenEntry]. Имя модуля — из имени свойства:
   * `searchEntry` → `SearchEntryModule`. Модуль подключают к компоненту приложения.
   *
   * ### Пример
   * ```
   * @ScreenEntry
   * internal val searchEntry = screenEntry<SearchRoute, SearchView, SearchViewModel>()
   *
   * @Component(modules = [SearchEntryModule::class])
   * interface AppComponent {
   *
   *     fun screens(): Set<ScreenFactory<*>>
   * }
   * ```
   */
  @Target(AnnotationTarget.PROPERTY)
  @Retention(AnnotationRetention.BINARY)
  public annotation class ScreenEntry
  ````

  `entry/ScreenDeclaration.kt`:
  ```kotlin
  package io.github.nakulov.strata.dagger.entry

  import io.github.nakulov.strata.navigation.Route
  import io.github.nakulov.strata.navigation.screen.Presentation
  import io.github.nakulov.strata.navigation.screen.StrataTransitions
  import io.github.nakulov.strata.screen.view.StrataView
  import io.github.nakulov.strata.screen.viewmodel.StrataViewModel

  /**
   * Объявление экрана: какой маршрут его открывает и из чего он состоит. Создаётся функцией [screenEntry].
   *
   * @param R маршрут экрана
   * @param P данные, которые экран получает при открытии; `Unit` — данных нет
   * @param V View экрана
   * @param VM ViewModel экрана
   * @property presentation как показать экран
   * @property transitions переход экрана; `null` — переход хоста
   * @property params строит данные экрана по маршруту
   */
  public class ScreenDeclaration<
      R : Route,
      P : Any,
      V : StrataView<*, *, *>,
      VM : StrataViewModel<*, *, *, *>,
      > internal constructor(
      public val presentation: Presentation,
      public val transitions: StrataTransitions?,
      public val params: (R) -> P,
  )
  ```

  `entry/ScreenEntryBuilder.kt`:
  ````kotlin
  package io.github.nakulov.strata.dagger.entry

  import io.github.nakulov.strata.navigation.Route
  import io.github.nakulov.strata.navigation.screen.FullScreenPresentation
  import io.github.nakulov.strata.navigation.screen.Presentation
  import io.github.nakulov.strata.navigation.screen.StrataTransitions
  import io.github.nakulov.strata.screen.view.StrataView
  import io.github.nakulov.strata.screen.viewmodel.StrataViewModel

  /**
   * Объявляет экран, которому при открытии не нужны данные.
   *
   * ### Когда
   * Экран открывается одинаково при любом маршруте. Если данные нужны, есть вариант с `params`.
   *
   * ### Пример
   * ```
   * @ScreenEntry
   * internal val searchEntry = screenEntry<SearchRoute, SearchView, SearchViewModel>()
   * ```
   *
   * @param R маршрут экрана, класс с `@Serializable`
   * @param V View экрана, класс с `@Inject`
   * @param VM ViewModel экрана, класс с `@Inject`
   * @param presentation как показать экран; по умолчанию — на всё окно
   * @param transitions переход, с которым экран открывается, закрывается и ведётся жестом «назад»; `null` — переход
   * хоста
   * @return объявление для [ScreenEntry]
   */
  public fun <R : Route, V : StrataView<*, *, *>, VM : StrataViewModel<*, *, *, *>> screenEntry(
      presentation: Presentation = FullScreenPresentation,
      transitions: StrataTransitions? = null,
  ): ScreenDeclaration<R, Unit, V, VM> {
      return ScreenDeclaration(
          presentation,
          transitions,
          params = { _ -> },
      )
  }

  /**
   * Объявляет экран, который при открытии получает данные [P].
   *
   * ### Когда
   * Экран показывает то, что указано в маршруте, например найденное с этим `id`. View, ViewModel и фичи получают [P]
   * через `@Inject`, а сам маршрут им не виден.
   *
   * ### Как работает
   * [params] вызывается, когда экран открывается, и ещё раз — после убийства процесса. Поэтому результат должен
   * зависеть только от маршрута.
   *
   * ### Пример
   * ```
   * @ScreenEntry
   * internal val foundItemEntry = screenEntry<FoundItemRoute, FoundItemParams, FoundItemView, FoundItemViewModel>(
   *     params = { route -> FoundItemParams(route.id) },
   * )
   * ```
   *
   * @param R маршрут экрана, класс с `@Serializable`
   * @param P данные экрана; свой класс, а не `String`: Dagger различает зависимости по типу
   * @param V View экрана, класс с `@Inject`
   * @param VM ViewModel экрана, класс с `@Inject`
   * @param presentation как показать экран; по умолчанию — на всё окно
   * @param transitions переход, с которым экран открывается, закрывается и ведётся жестом «назад»; `null` — переход
   * хоста
   * @param params строит данные экрана по маршруту
   * @return объявление для [ScreenEntry]
   */
  public fun <R : Route, P : Any, V : StrataView<*, *, *>, VM : StrataViewModel<*, *, *, *>> screenEntry(
      presentation: Presentation = FullScreenPresentation,
      transitions: StrataTransitions? = null,
      params: (R) -> P,
  ): ScreenDeclaration<R, P, V, VM> {
      return ScreenDeclaration(
          presentation,
          transitions,
          params,
      )
  }
  ````

- [x] 3. Запустить `./gradlew :strata-dagger:desktopTest --tests '*ScreenEntryBuilderSpec*'` — `BUILD SUCCESSFUL`
- [x] 4. Запустить `./gradlew :strata-dagger:updateLegacyAbi`, затем отдельно `./gradlew :strata-dagger:check` — `BUILD SUCCESSFUL`
- [x] 5. Коммит — тест, код и дампы вместе

### Задача 3: Router для экрана без навигации
- Создать: `screen/NoNavigationModule.kt`, `screen/NoNavigationModuleSpec.kt`
- Изменить: `api/android/strata-dagger.api`, `api/desktop/strata-dagger.api` — командой

- [x] 1. Тест: модуль даёт готовый `NoNavigationRouter`.

  `screen/NoNavigationModuleSpec.kt`:
  ```kotlin
  package io.github.nakulov.strata.dagger.screen

  import io.github.nakulov.kotestkit.TestOptions
  import io.github.nakulov.kotestkit.shouldReturnTest
  import io.github.nakulov.strata.dagger.StrataDaggerGeneratedApi
  import io.github.nakulov.strata.screen.news.NoNavigationRouter
  import io.kotest.core.spec.style.BehaviorSpec
  import io.mockk.mockk

  @OptIn(StrataDaggerGeneratedApi::class)
  class NoNavigationModuleSpec : BehaviorSpec({
      shouldReturnTest(expected = NoNavigationRouter::class, options = TestOptions(name = "готовый Router")) {
          NoNavigationModule.provideRouters()
              .create(navigator = mockk(), logger = mockk())::class
      }
  })
  ```

- [x] 2. Минимальный код: модуль Dagger.

  `screen/NoNavigationModule.kt`:
  ```kotlin
  package io.github.nakulov.strata.dagger.screen

  import dagger.Module
  import dagger.Provides
  import io.github.nakulov.strata.dagger.StrataDaggerGeneratedApi
  import io.github.nakulov.strata.screen.news.NoNavigationRouter

  /**
   * Модуль Dagger для экрана, который никуда не переходит: даёт фабрику готового [NoNavigationRouter]. Своего компонента
   * Router такому экрану не нужно.
   */
  @StrataDaggerGeneratedApi
  @Module
  public object NoNavigationModule {

      /**
       * Создаёт фабрику [NoNavigationRouter]. Навигация ему не нужна, берётся только лог экрана.
       *
       * @return фабрика Router
       */
      @Provides
      public fun provideRouters(): RouterFactory<NoNavigationRouter> {
          return RouterFactory { _, logger -> NoNavigationRouter(logger) }
      }
  }
  ```

- [x] 3. Запустить `./gradlew :strata-dagger:desktopTest --tests '*NoNavigationModuleSpec*'` — `BUILD SUCCESSFUL`
- [x] 4. Запустить `./gradlew :strata-dagger:updateLegacyAbi`, затем отдельно `./gradlew :strata-dagger:check` — `BUILD SUCCESSFUL`
- [x] 5. Коммит — тест, код и дампы вместе

### Задача 4: компонент живёт вместе с ViewModel
- Изменить: `strata-dagger/build.gradle.kts:21` — зависимости UI-спек
- Создать: `scope/ScreenScope.kt`, `scope/ComponentHolder.kt`, `scope/RememberInjectedScreen.kt`
- Создать: `scope/RememberInjectedScreenSpec.kt`, `scope/RememberInjectedScreenSpecData.kt`
- Изменить: `api/android/strata-dagger.api`, `api/desktop/strata-dagger.api` — командой

- [ ] 1. Тест: вернувшийся экран берёт прежний компонент, закрытый — отпускает, две записи одного маршрута его не делят.

  `strata-dagger/build.gradle.kts` — блок `getByName(/* name = */ "desktopTest")` целиком:
  ```kotlin
          // UI-тесты Compose — только на десктопе: Android host-тестам нужен Robolectric.
          getByName(/* name = */ "desktopTest").dependencies {
              implementation(projects.strataNavigationTest)
              implementation(libs.compose.foundation)
              implementation(libs.compose.ui.test)
              implementation(compose.desktop.currentOs)
          }
  ```

  `scope/RememberInjectedScreenSpecData.kt`:
  ```kotlin
  package io.github.nakulov.strata.dagger.scope

  import androidx.compose.foundation.text.BasicText
  import io.github.nakulov.strata.dagger.StrataDaggerGeneratedApi
  import io.github.nakulov.strata.dagger.fixture.SearchRoute
  import io.github.nakulov.strata.navigation.holder.NavigationHolder
  import io.github.nakulov.strata.navigation.log.StrataNavigationLogger
  import io.github.nakulov.strata.navigation.screen.Screens
  import io.github.nakulov.strata.navigation.screen.screen
  import io.github.nakulov.strata.navigation.test.testNavigationHolder

  const val RESULTS_COMPONENT = "компонент"
  const val RESULTS_TEXT = "Найденное"
  const val HOME_TEXT = "Поиск"

  // Компонент и экран — строки: проверяется, когда они создаются, а не что внутри.
  @OptIn(StrataDaggerGeneratedApi::class)
  fun makeSearchHolder(
      componentSupplier: () -> String,
      screenFunction: (String) -> String,
      logger: StrataNavigationLogger,
  ): NavigationHolder {
      return testNavigationHolder(
          Screens(
              setOf(
                  screen<SearchRoute.Home> { _ -> BasicText(text = HOME_TEXT) },
                  screen<SearchRoute.Results> { _ ->
                      val text = rememberInjectedScreen(
                          key = "results",
                          componentSupplier,
                          screenFunction,
                      )
                      BasicText(text)
                  },
              ),
          ),
          SearchRoute.Home,
          logger,
      )
  }

  fun makeResultsRoute(): SearchRoute.Results {
      return SearchRoute.Results(query = "kotlin")
  }
  ```

  `scope/RememberInjectedScreenSpec.kt`:
  ```kotlin
  package io.github.nakulov.strata.dagger.scope

  import androidx.compose.ui.test.ExperimentalTestApi
  import androidx.compose.ui.test.runComposeUiTest
  import io.github.nakulov.kotestkit.then
  import io.github.nakulov.kotestkit.`when`
  import io.github.nakulov.strata.dagger.fixture.SearchRoute
  import io.github.nakulov.strata.navigation.command.NavigationCommand
  import io.github.nakulov.strata.navigation.host.StrataNavHost
  import io.kotest.core.spec.IsolationMode
  import io.kotest.core.spec.style.BehaviorSpec
  import io.mockk.every
  import io.mockk.excludeRecords
  import io.mockk.mockk
  import io.mockk.verifySequence

  @OptIn(ExperimentalTestApi::class)
  class RememberInjectedScreenSpec : BehaviorSpec({
      isolationMode = IsolationMode.InstancePerRoot

      val componentSupplier = mockk<() -> String> {
          every { this@mockk.invoke() } returns RESULTS_COMPONENT
      }
      val screenFunction = mockk<(String) -> String> {
          every { this@mockk.invoke(RESULTS_COMPONENT) } returns RESULTS_TEXT
      }
      // Compose сравнивает лямбды через equals, это не создание экрана.
      excludeRecords {
          componentSupplier.equals(any())
          screenFunction.equals(any())
      }
      val holder = makeSearchHolder(
          componentSupplier,
          screenFunction,
          logger = mockk(relaxUnitFun = true),
      )

      given(name = "экран снова в композиции: переход на другой экран и возврат") {
          `when` {
              runComposeUiTest {
                  setContent { StrataNavHost(holder) }
                  holder.execute(NavigationCommand.Push(route = makeResultsRoute()))
                  waitForIdle()
                  holder.execute(NavigationCommand.Push(route = SearchRoute.Home))
                  waitForIdle()
                  holder.back()
                  waitForIdle()
              }
              then {
                  // Экран новый, компонент прежний.
                  verifySequence {
                      componentSupplier()
                      screenFunction(RESULTS_COMPONENT)
                      screenFunction(RESULTS_COMPONENT)
                  }
              }
          }
      }
      given(name = "экран закрыт и открыт заново") {
          `when` {
              runComposeUiTest {
                  setContent { StrataNavHost(holder) }
                  holder.execute(NavigationCommand.Push(route = makeResultsRoute()))
                  waitForIdle()
                  holder.back()
                  waitForIdle()
                  holder.execute(NavigationCommand.Push(route = makeResultsRoute()))
                  waitForIdle()
              }
              then {
                  verifySequence {
                      componentSupplier()
                      screenFunction(RESULTS_COMPONENT)
                      componentSupplier()
                      screenFunction(RESULTS_COMPONENT)
                  }
              }
          }
      }
      given(name = "две записи одного маршрута") {
          `when` {
              runComposeUiTest {
                  setContent { StrataNavHost(holder) }
                  holder.execute(NavigationCommand.Push(route = makeResultsRoute()))
                  waitForIdle()
                  holder.execute(NavigationCommand.Push(route = makeResultsRoute()))
                  waitForIdle()
              }
              then {
                  verifySequence {
                      componentSupplier()
                      screenFunction(RESULTS_COMPONENT)
                      componentSupplier()
                      screenFunction(RESULTS_COMPONENT)
                  }
              }
          }
      }
  })
  ```

- [ ] 2. Минимальный код: компонент лежит в хранилище ViewModel, экран создаётся в композиции.

  `scope/ScreenScope.kt`:
  ````kotlin
  package io.github.nakulov.strata.dagger.scope

  import javax.inject.Scope

  /**
   * Один объект на открытый экран: его получают все части этого экрана.
   *
   * ### Когда
   * Один и тот же объект нужен двум частям экрана, например двум фичам. На View и Router не ставится: они создаются
   * заново при каждом появлении экрана.
   *
   * ### Как работает
   * Объект живёт столько же, сколько ViewModel: поворот его не пересоздаёт, закрытие экрана отпускает. После убийства
   * процесса он создаётся с нуля. Тот же экран, открытый второй раз, получает свой объект.
   *
   * ### Пример
   * ```
   * @ScreenScope
   * class SearchSession
   * @Inject constructor()
   * ```
   */
  @Scope
  @Retention(AnnotationRetention.RUNTIME)
  public annotation class ScreenScope
  ````

  `scope/ComponentHolder.kt`:
  ```kotlin
  package io.github.nakulov.strata.dagger.scope

  import androidx.lifecycle.ViewModel

  // Держит компонент экрана в том же хранилище, что и ViewModel экрана: они живут одинаково.
  internal class ComponentHolder<COMPONENT : Any>(
      val component: COMPONENT,
  ) : ViewModel()
  ```

  `scope/RememberInjectedScreen.kt`:
  ````kotlin
  package io.github.nakulov.strata.dagger.scope

  import androidx.compose.runtime.Composable
  import androidx.compose.runtime.remember
  import androidx.lifecycle.viewmodel.compose.viewModel
  import io.github.nakulov.strata.dagger.StrataDaggerGeneratedApi

  private const val COMPONENT_KEY_PREFIX = "strata.dagger.component."

  /**
   * Создаёт экран из компонента Dagger и хранит компонент, пока экран есть в стеке.
   *
   * ### Как работает
   * Компонент лежит рядом с ViewModel экрана: поворот его не пересоздаёт. Сам экран вместе с View создаётся заново при
   * каждом появлении в композиции.
   *
   * ### Пример
   * ```
   * rememberInjectedScreen(
   *     key = "com.example.search.searchEntry",
   *     componentSupplier = { components.create() },
   *     screenFunction = { component -> plainScreen(SearchViewModel::class, component.parts()) },
   * ).Content()
   * ```
   *
   * @param COMPONENT компонент Dagger экрана
   * @param SCREEN экран
   * @param key полное имя объявления экрана: по нему компонент находят в хранилище
   * @param componentSupplier создаёт компонент; вызывается один раз, пока экран есть в стеке
   * @param screenFunction создаёт экран из компонента
   * @return экран; один и тот же, пока он в композиции
   */
  @StrataDaggerGeneratedApi
  @Composable
  public fun <COMPONENT : Any, SCREEN : Any> rememberInjectedScreen(
      key: String,
      componentSupplier: () -> COMPONENT,
      screenFunction: (COMPONENT) -> SCREEN,
  ): SCREEN {
      val holder = viewModel(key = COMPONENT_KEY_PREFIX + key) { ComponentHolder(componentSupplier()) }
      return remember(holder) { screenFunction(holder.component) }
  }
  ````

- [ ] 3. Запустить `./gradlew :strata-dagger:desktopTest --tests '*RememberInjectedScreenSpec*'` — `BUILD SUCCESSFUL`
- [ ] 4. Запустить `./gradlew :strata-dagger:updateLegacyAbi`, затем отдельно `./gradlew :strata-dagger:check` — `BUILD SUCCESSFUL`
- [ ] 5. Коммит — тест, код и дампы вместе

### Приёмка
- [ ] Запустить `./gradlew :strata-dagger:check` — `BUILD SUCCESSFUL`
- [ ] Запустить `./gradlew build` — `BUILD SUCCESSFUL`
- [ ] Что даёт этот PR — проверено: `ScreenEntryBuilderSpec` и `RememberInjectedScreenSpec` зелёные
- [ ] Крайние случаи обработаны: возврат на экран, закрытие, две записи одного маршрута

## PR 3: процессор создаёт модуль Dagger по объявлению
**Объём:** сборка (3), `strata-dagger-ksp` — сборка (1), код (10), ресурс (1), спека, её данные и фикстуры (4), дамп API (1); ≈ 20 файлов

### Задача 5: процессор объявлений
Чтение и печать — одним коммитом: их проверяет одна спека, а порог покрытия 100 не пропустит половину.

- Изменить: `settings.gradle.kts:67`, `gradle/libs.versions.toml:23`, `detekt-project.yml:7`
- Создать: `strata-dagger-ksp/build.gradle.kts`, ресурс `META-INF/services/…`
- Создать: `ScreenEntryProcessorProvider.kt`, `ScreenEntryProcessor.kt`, `entry/ScreenEntryModel.kt`, `entry/ScreenEntryReader.kt`, `code/StrataNames.kt`, `code/EntryNames.kt`, `code/EntryFile.kt`, `code/ModuleCode.kt`, `code/ComponentCode.kt`, `code/RouterBindingsCode.kt`
- Создать: `ScreenEntryProcessorSpec.kt`, `ScreenEntryProcessorSpecData.kt`, `fixture/CompileEntry.kt`, `fixture/CompiledEntry.kt`
- Создать: `api/strata-dagger-ksp.api` — командой

- [ ] 1. Сборка модуля.

  `settings.gradle.kts` — после `include(":strata-dagger")`:
  ```kotlin
  include(":strata-dagger-ksp")
  ```

  `gradle/libs.versions.toml` — в `[versions]` после `dagger = "2.61"`:
  ```toml
  kotlinpoet = "2.5.0"
  # Привязана к версии Kotlin: обновление Kotlin ждёт новую версию kctfork.
  kctfork = "0.16.0"
  ```
  в `[libraries]` комментарий `# Dagger (strata-dagger)` заменить на `# Dagger (strata-dagger, strata-dagger-ksp)`, после `dagger-compiler = …`:
  ```toml
  ksp-api = { module = "com.google.devtools.ksp:symbol-processing-api", version.ref = "ksp" }
  kotlinpoet-ksp = { module = "com.squareup:kotlinpoet-ksp", version.ref = "kotlinpoet" }
  kctfork-ksp = { module = "dev.zacsweers.kctfork:ksp", version.ref = "kctfork" }
  compose-compiler-plugin = { module = "org.jetbrains.kotlin:kotlin-compose-compiler-plugin-embeddable", version.ref = "kotlin" }
  ```

  `detekt-project.yml` — после `- '**/strata-dagger/src/*Main/**'`:
  ```yaml
        - '**/strata-dagger-ksp/src/main/**'
  ```

  `strata-dagger-ksp/build.gradle.kts`:
  ```kotlin
  import org.jetbrains.kotlin.gradle.dsl.abi.ExperimentalAbiValidation

  plugins {
      alias(libs.plugins.strata.jvm.library)
  }

  kotlin {
      // Публикуется и подключается потребителем: публичный API под контролем, как у strata.library.
      @OptIn(ExperimentalAbiValidation::class)
      abiValidation()
  }

  tasks.check {
      dependsOn("checkLegacyAbi")
  }

  dependencies {
      implementation(libs.ksp.api)
      implementation(libs.kotlinpoet.ksp)
      implementation(libs.dagger)
      // Созданный код — вход Dagger: потребитель подключает один strata-dagger-ksp, KSP находит оба процессора.
      implementation(libs.dagger.compiler)

      // Процессор ищет классы по полным именам: тесты на настоящей strata-dagger падают, если класс переименован.
      testImplementation(projects.strataDagger)
      testImplementation(libs.kctfork.ksp)
      testImplementation(libs.compose.compiler.plugin)
  }

  // Порог — замер (KT-TEST-7): поднимается, не снижается.
  standards {
      coverageMinBound = 100
  }

  kover {
      currentProject {
          instrumentation {
              // Тесты запускают компилятор Kotlin внутри JVM: с инструментированием он падает с ClassCastException.
              excludedClasses.add("org.jetbrains.kotlin.*")
          }
      }
  }
  ```

  `strata-dagger-ksp/src/main/resources/META-INF/services/com.google.devtools.ksp.processing.SymbolProcessorProvider`:
  ```
  io.github.nakulov.strata.dagger.ksp.ScreenEntryProcessorProvider
  ```

- [ ] 2. Тест: созданный код собирается с Dagger, у двух основных видов экрана сверяется текст, маршрут через `@Inject` и `@ScreenScope` на Router не собираются.

  `fixture/CompiledEntry.kt`:
  ```kotlin
  package io.github.nakulov.strata.dagger.ksp.fixture

  // outcome — код выхода и за ним ошибки без пути папки: сбой без сообщения не спутать с успехом.
  internal class CompiledEntry(
      val outcome: List<String>,
      val files: Map<String, String>,
  )
  ```

  `fixture/CompileEntry.kt`:
  ```kotlin
  package io.github.nakulov.strata.dagger.ksp.fixture

  import androidx.compose.compiler.plugins.kotlin.ComposePluginRegistrar
  import com.tschuchort.compiletesting.JvmCompilationResult
  import com.tschuchort.compiletesting.KotlinCompilation
  import com.tschuchort.compiletesting.SourceFile
  import com.tschuchort.compiletesting.configureKsp
  import com.tschuchort.compiletesting.kspSourcesDir
  import dagger.internal.codegen.KspComponentProcessor
  import io.github.nakulov.strata.dagger.ksp.ScreenEntryProcessorProvider
  import org.jetbrains.kotlin.compiler.plugin.ExperimentalCompilerApi

  private const val ERROR_PREFIX = "e: "
  private const val SOURCES_DIR = "/sources/"
  private const val KSP_FAILED = "e: Error occurred in KSP, check log for detail"

  // Исключение KT-TEST-6: результат компиляции не сравнить с ожидаемым целиком — в нём папки и классы запуска, поэтому
  // тесты сравнивают код выхода, строки ошибок и тексты созданных файлов.
  @OptIn(ExperimentalCompilerApi::class)
  internal fun compileEntry(vararg sources: String): CompiledEntry {
      val compilation = KotlinCompilation()
      compilation.sources = sources.mapIndexed { index, code -> SourceFile.kotlin(name = "Source$index.kt", code) }
      compilation.inheritClassPath = true
      compilation.jvmTarget = "17"
      compilation.compilerPluginRegistrars = listOf(ComposePluginRegistrar())
      compilation.configureKsp {
          symbolProcessorProviders += ScreenEntryProcessorProvider()
          symbolProcessorProviders += KspComponentProcessor.Provider()
      }
      val result = compilation.compile()
      val files = compilation.kspSourcesDir
          .walkTopDown()
          .filter { file -> file.isFile }
          .associate { file -> file.name to file.readText() }
      val exitCode = result.exitCode
      return CompiledEntry(outcome = listOf(exitCode.name) + result.findErrors(), files)
  }

  @OptIn(ExperimentalCompilerApi::class)
  private fun JvmCompilationResult.findErrors(): List<String> {
      return messages.lines()
          .filter { line -> line.startsWith(ERROR_PREFIX) && line != KSP_FAILED }
          .map { line -> line.substringAfterLast(SOURCES_DIR) }
  }
  ```

  `ScreenEntryProcessorSpec.kt`:
  ```kotlin
  package io.github.nakulov.strata.dagger.ksp

  import io.github.nakulov.kotestkit.TestOptions
  import io.github.nakulov.kotestkit.case
  import io.github.nakulov.kotestkit.shouldReturnTest
  import io.github.nakulov.kotestkit.withGivens
  import io.github.nakulov.strata.dagger.ksp.fixture.compileEntry
  import io.kotest.core.spec.style.BehaviorSpec

  class ScreenEntryProcessorSpec : BehaviorSpec({
      withGivens(
          nameFn = { case -> "созданный файл: ${case.arg1}" },
          case(
              arg1 = "SearchEntryModule.kt",
              arg2 = makePlainEntry(),
              arg3 = PLAIN_MODULE_CODE,
          ),
          case(
              arg1 = "FoundItemEntryModule.kt",
              arg2 = makeParamsEntry(),
              arg3 = PARAMS_MODULE_CODE,
          ),
      ) { fileName, entry, expected ->
          val compiled = compileEntry(SCREEN_CODE, entry)
          shouldReturnTest(expected = makeCompiled(), options = TestOptions(name = "собирается с Dagger")) {
              compiled.outcome
          }
          shouldReturnTest(expected, options = TestOptions(name = "текст")) {
              compiled.files[fileName]
          }
          // Фабрика приходит из strata-dagger: созданная заново повторилась бы в приложении из двух модулей.
          shouldReturnTest(expected = null, options = TestOptions(name = "без фабрики ScreenParts")) {
              compiled.files["ScreenParts_Factory.java"]
          }
      }

      withGivens(
          nameFn = { case -> "объявление: ${case.arg1}" },
          case(
              arg1 = "сложный тип в params",
              arg2 = makeComplexParamsEntry(),
              arg3 = makeCompiled(),
          ),
          case(
              arg1 = "экран с результатом",
              arg2 = makeResultEntry(),
              arg3 = makeCompiled(),
          ),
          case(
              arg1 = "два маршрута на один экран",
              arg2 = makeTwoRoutesEntry(),
              arg3 = makeCompiled(),
          ),
          case(
              arg1 = "Router — параметр базовой ViewModel",
              arg2 = makeBaseViewModelEntry(),
              arg3 = makeCompiled(),
          ),
          case(
              arg1 = "маршрут через @Inject",
              arg2 = makeRouteInjectedEntry(),
              arg3 = makeMissingRoute(),
          ),
          case(
              arg1 = "@ScreenScope на Router",
              arg2 = makeScopedRouterEntry(),
              arg3 = makeMissingRouterParts(),
          ),
      ) { _, entry, expected ->
          shouldReturnTest(expected) { compileEntry(SCREEN_CODE, entry).outcome }
      }
  })
  ```

  `ScreenEntryProcessorSpecData.kt`:
  ```kotlin
  package io.github.nakulov.strata.dagger.ksp

  const val COMPILED = "OK"

  // Экран поиска, общий для всех случаев: каждый случай добавляет своё объявление.
  const val SCREEN_CODE = """
  package search

  import androidx.compose.runtime.Composable
  import io.github.nakulov.strata.navigation.Route
  import io.github.nakulov.strata.navigation.holder.Navigator
  import io.github.nakulov.strata.screen.log.StrataScreenLogger
  import io.github.nakulov.strata.screen.news.NoEvents
  import io.github.nakulov.strata.screen.news.NoNavigation
  import io.github.nakulov.strata.screen.news.Router
  import io.github.nakulov.strata.screen.view.NoActions
  import io.github.nakulov.strata.screen.view.StrataView
  import io.github.nakulov.strata.screen.view.ViewState
  import io.github.nakulov.strata.screen.viewmodel.StrataViewModel
  import javax.inject.Inject
  import kotlinx.coroutines.flow.MutableStateFlow
  import kotlinx.coroutines.flow.StateFlow

  object SearchRoute : Route

  class SearchViewState : ViewState

  class SearchView @Inject constructor() : StrataView<SearchViewState, NoEvents, NoActions>() {

      @Composable
      override fun Content(state: SearchViewState, actions: NoActions) = Unit
  }

  class SearchRouter @Inject constructor(
      navigator: Navigator,
      logger: StrataScreenLogger,
  ) : Router<NoNavigation, NoActions>(NoNavigation::class, logger) {

      override fun onNavigation(news: NoNavigation) = Unit
  }

  class SearchViewModel @Inject constructor() : StrataViewModel<SearchViewState, NoEvents, NoActions, SearchRouter>(
      features = emptyList(),
      eventClass = NoEvents::class,
  ) {

      override val viewState: StateFlow<SearchViewState> = MutableStateFlow(SearchViewState())
      override val actions: NoActions = NoActions
  }
  """

  const val PLAIN_MODULE_CODE = """@file:OptIn(StrataDaggerGeneratedApi::class)

  package search

  import dagger.BindsInstance
  import dagger.Module
  import dagger.Provides
  import dagger.Subcomponent
  import dagger.multibindings.IntoSet
  import io.github.nakulov.strata.dagger.StrataDaggerGeneratedApi
  import io.github.nakulov.strata.dagger.scope.ScreenScope
  import io.github.nakulov.strata.dagger.scope.rememberInjectedScreen
  import io.github.nakulov.strata.dagger.screen.RouterFactory
  import io.github.nakulov.strata.dagger.screen.ScreenParts
  import io.github.nakulov.strata.dagger.screen.plainScreen
  import io.github.nakulov.strata.navigation.holder.Navigator
  import io.github.nakulov.strata.navigation.screen.ScreenFactory
  import io.github.nakulov.strata.navigation.screen.screen
  import io.github.nakulov.strata.screen.log.StrataScreenLogger
  import kotlin.OptIn

  @Module(includes = [SearchEntryBindings::class])
  public object SearchEntryModule

  @Module(subcomponents = [SearchEntryComponent::class])
  internal object SearchEntryBindings {
    @Provides
    @IntoSet
    public fun provideFactory(components: SearchEntryComponent.Factory): ScreenFactory<*> = screen<SearchRoute>(searchEntry.presentation, searchEntry.transitions) { route ->
      rememberInjectedScreen(
        key = "search.searchEntry",
        componentSupplier = { components.create() },
        screenFunction = { component -> plainScreen(SearchViewModel::class, component.parts()) },
      ).Content()
    }
  }

  @Subcomponent(modules = [SearchEntryRouterBindings::class])
  @ScreenScope
  internal interface SearchEntryComponent {
    public fun parts(): ScreenParts<SearchView, SearchViewModel, SearchRouter>

    @Subcomponent.Factory
    public interface Factory {
      public fun create(): SearchEntryComponent
    }
  }

  @Subcomponent
  internal interface SearchEntryRouterComponent {
    public fun router(): SearchRouter

    @Subcomponent.Factory
    public interface Factory {
      public fun create(@BindsInstance navigator: Navigator, @BindsInstance logger: StrataScreenLogger): SearchEntryRouterComponent
    }
  }

  @Module(subcomponents = [SearchEntryRouterComponent::class])
  internal object SearchEntryRouterBindings {
    @Provides
    public fun provideRouters(components: SearchEntryRouterComponent.Factory): RouterFactory<SearchRouter> = RouterFactory { navigator, logger -> components.create(navigator, logger).router() }
  }
  """

  const val PARAMS_MODULE_CODE = """@file:OptIn(StrataDaggerGeneratedApi::class)

  package search

  import dagger.BindsInstance
  import dagger.Module
  import dagger.Provides
  import dagger.Subcomponent
  import dagger.multibindings.IntoSet
  import io.github.nakulov.strata.dagger.StrataDaggerGeneratedApi
  import io.github.nakulov.strata.dagger.scope.ScreenScope
  import io.github.nakulov.strata.dagger.scope.rememberInjectedScreen
  import io.github.nakulov.strata.dagger.screen.NoNavigationModule
  import io.github.nakulov.strata.dagger.screen.ScreenParts
  import io.github.nakulov.strata.dagger.screen.plainScreen
  import io.github.nakulov.strata.navigation.screen.ScreenFactory
  import io.github.nakulov.strata.navigation.screen.screen
  import io.github.nakulov.strata.screen.news.NoNavigationRouter
  import kotlin.OptIn

  @Module(includes = [FoundItemEntryBindings::class])
  public object FoundItemEntryModule

  @Module(subcomponents = [FoundItemEntryComponent::class])
  internal object FoundItemEntryBindings {
    @Provides
    @IntoSet
    public fun provideFactory(components: FoundItemEntryComponent.Factory): ScreenFactory<*> = screen<FoundItemRoute>(foundItemEntry.presentation, foundItemEntry.transitions) { route ->
      rememberInjectedScreen(
        key = "search.foundItemEntry",
        componentSupplier = { components.create(foundItemEntry.params(route)) },
        screenFunction = { component -> plainScreen(FoundItemViewModel::class, component.parts()) },
      ).Content()
    }
  }

  @Subcomponent(modules = [NoNavigationModule::class])
  @ScreenScope
  internal interface FoundItemEntryComponent {
    public fun parts(): ScreenParts<SearchView, FoundItemViewModel, NoNavigationRouter>

    @Subcomponent.Factory
    public interface Factory {
      public fun create(@BindsInstance params: FoundItemParams): FoundItemEntryComponent
    }
  }
  """

  fun makeCompiled(): List<String> {
      return listOf(COMPILED)
  }

  fun makeMissingRoute(): List<String> {
      return listOf(
          "COMPILATION_ERROR",
          "Source1.kt:19: [Dagger/MissingBinding] search.ItemRoute cannot be provided without an @Inject constructor " +
              "or an @Provides-annotated method.",
      )
  }

  // Объект @ScreenScope создаёт компонент экрана, а навигация и лог есть только в компоненте Router.
  fun makeMissingRouterParts(): List<String> {
      return listOf(
          "COMPILATION_ERROR",
          "Source1.kt:19: [Dagger/MissingBinding] io.github.nakulov.strata.navigation.holder.Navigator cannot be " +
              "provided without an @Provides-annotated method.",
          "Source1.kt:19: [Dagger/MissingBinding] io.github.nakulov.strata.screen.log.StrataScreenLogger cannot be " +
              "provided without an @Provides-annotated method.",
      )
  }

  fun makePlainEntry(): String {
      return makeEntryCode(
          modules = "SearchEntryModule::class",
          code = "@ScreenEntry internal val searchEntry = screenEntry<SearchRoute, SearchView, SearchViewModel>()",
      )
  }

  // Экран без навигации с данными: у созданного кода нет компонента Router.
  fun makeParamsEntry(): String {
      return makeEntryCode(
          modules = "FoundItemEntryModule::class",
          code = """
              class FoundItemRoute(val id: Long) : Route
              class FoundItemParams(val id: Long)

              class FoundItemViewModel @Inject constructor(
                  params: FoundItemParams,
              ) : StrataViewModel<SearchViewState, NoEvents, NoActions, NoNavigationRouter>(
                  features = emptyList(),
                  eventClass = NoEvents::class,
              ) {
                  override val viewState: StateFlow<SearchViewState> = MutableStateFlow(SearchViewState())
                  override val actions: NoActions = NoActions
              }

              @ScreenEntry
              internal val foundItemEntry = screenEntry<FoundItemRoute, FoundItemParams, SearchView, FoundItemViewModel>(
                  params = { route -> FoundItemParams(route.id) },
              )
          """,
      )
  }

  fun makeComplexParamsEntry(): String {
      return makeEntryCode(
          modules = "FilterEntryModule::class",
          code = """
              class FilterRoute : Route
              open class Filter

              class FilterView @Inject constructor(
                  filters: Map<String, List<Filter>?>,
              ) : StrataView<SearchViewState, NoEvents, NoActions>() {
                  @Composable
                  override fun Content(state: SearchViewState, actions: NoActions) = Unit
              }

              @ScreenEntry
              internal val filterEntry =
                  screenEntry<FilterRoute, Map<String, List<Filter>?>, FilterView, SearchViewModel>(
                      params = { emptyMap() },
                  )
          """,
      )
  }

  fun makeResultEntry(): String {
      return makeEntryCode(
          modules = "PickerEntryModule::class",
          code = """
              class PickedItem : NavigationResult
              interface PickRoute : ResultRoute<PickedItem>
              class PickerRoute : PickRoute

              @ScreenEntry internal val pickerEntry = screenEntry<PickerRoute, SearchView, SearchViewModel>()
          """,
      )
  }

  fun makeTwoRoutesEntry(): String {
      return makeEntryCode(
          modules = "SearchEntryModule::class, HistoryEntryModule::class",
          code = """
              object HistoryRoute : Route

              @ScreenEntry internal val searchEntry = screenEntry<SearchRoute, SearchView, SearchViewModel>()
              @ScreenEntry internal val historyEntry = screenEntry<HistoryRoute, SearchView, SearchViewModel>()
          """,
      )
  }

  // Router виден только через параметр промежуточного класса.
  fun makeBaseViewModelEntry(): String {
      return makeEntryCode(
          modules = "BaseEntryModule::class",
          code = """
              class BaseRouter<A : ViewActions> @Inject constructor(
                  logger: StrataScreenLogger,
              ) : Router<NoNavigation, A>(NoNavigation::class, logger) {
                  override fun onNavigation(news: NoNavigation) = Unit
              }

              abstract class BaseViewModel<S : ViewState, A : ViewActions> : StrataViewModel<S, NoEvents, A, BaseRouter<A>>(
                  features = emptyList(),
                  eventClass = NoEvents::class,
              )

              class ItemViewModel @Inject constructor() : BaseViewModel<SearchViewState, NoActions>() {
                  override val viewState: StateFlow<SearchViewState> = MutableStateFlow(SearchViewState())
                  override val actions: NoActions = NoActions
              }

              @ScreenEntry internal val baseEntry = screenEntry<SearchRoute, SearchView, ItemViewModel>()
          """,
      )
  }

  fun makeRouteInjectedEntry(): String {
      return makeEntryCode(
          modules = "ItemEntryModule::class",
          code = """
              class ItemRoute(val id: Long) : Route

              class ItemView @Inject constructor(
                  route: ItemRoute,
              ) : StrataView<SearchViewState, NoEvents, NoActions>() {
                  @Composable
                  override fun Content(state: SearchViewState, actions: NoActions) = Unit
              }

              @ScreenEntry internal val itemEntry = screenEntry<ItemRoute, ItemView, SearchViewModel>()
          """,
      )
  }

  fun makeScopedRouterEntry(): String {
      return makeEntryCode(
          modules = "ScopedEntryModule::class",
          code = """
              @ScreenScope
              class ScopedRouter @Inject constructor(
                  navigator: Navigator,
                  logger: StrataScreenLogger,
              ) : Router<NoNavigation, NoActions>(NoNavigation::class, logger) {
                  override fun onNavigation(news: NoNavigation) = Unit
              }

              class ScopedViewModel @Inject constructor() :
                  StrataViewModel<SearchViewState, NoEvents, NoActions, ScopedRouter>(
                      features = emptyList(),
                      eventClass = NoEvents::class,
                  ) {
                  override val viewState: StateFlow<SearchViewState> = MutableStateFlow(SearchViewState())
                  override val actions: NoActions = NoActions
              }

              @ScreenEntry internal val scopedEntry = screenEntry<SearchRoute, SearchView, ScopedViewModel>()
          """,
      )
  }

  private fun makeEntryCode(modules: String, code: String): String {
      return """
          package search

          import androidx.compose.runtime.Composable
          import dagger.Component
          import io.github.nakulov.strata.dagger.entry.*
          import io.github.nakulov.strata.dagger.scope.ScreenScope
          import io.github.nakulov.strata.navigation.*
          import io.github.nakulov.strata.navigation.holder.Navigator
          import io.github.nakulov.strata.navigation.screen.ScreenFactory
          import io.github.nakulov.strata.screen.log.StrataScreenLogger
          import io.github.nakulov.strata.screen.news.*
          import io.github.nakulov.strata.screen.view.*
          import io.github.nakulov.strata.screen.viewmodel.StrataViewModel
          import javax.inject.Inject
          import kotlinx.coroutines.flow.MutableStateFlow
          import kotlinx.coroutines.flow.StateFlow

          @Component(modules = [$modules])
          interface AppComponent {
              fun screens(): Set<ScreenFactory<*>>
          }
          $code
      """
  }
  ```
  Блоки кода плана сдвинуты на два пробела из-за списка — в файлах этого сдвига нет. Здесь это важно: `PLAIN_MODULE_CODE` и `PARAMS_MODULE_CODE` сравниваются посимвольно.

- [ ] 3. Минимальный код: чтение объявления и печать модуля.

  `entry/ScreenEntryModel.kt`:
  ```kotlin
  package io.github.nakulov.strata.dagger.ksp.entry

  import com.squareup.kotlinpoet.ClassName
  import com.squareup.kotlinpoet.MemberName
  import com.squareup.kotlinpoet.TypeName

  // Объявление экрана: всё, что нужно для созданного кода. Дальше чтения типы KSP не идут.
  internal data class ScreenEntryModel(
      val property: MemberName,
      val route: TypeName,
      val isResultRoute: Boolean,
      val view: TypeName,
      val viewModel: ClassName,
      val router: TypeName,
      // null — экрану не нужны данные при открытии.
      val params: TypeName? = null,
  )
  ```

  `entry/ScreenEntryReader.kt`:
  ```kotlin
  package io.github.nakulov.strata.dagger.ksp.entry

  import com.google.devtools.ksp.getAllSuperTypes
  import com.google.devtools.ksp.symbol.KSClassDeclaration
  import com.google.devtools.ksp.symbol.KSPropertyDeclaration
  import com.google.devtools.ksp.symbol.KSType
  import com.squareup.kotlinpoet.MemberName
  import com.squareup.kotlinpoet.UNIT
  import com.squareup.kotlinpoet.ksp.toClassName
  import com.squareup.kotlinpoet.ksp.toTypeName

  private const val RESULT_ROUTE = "io.github.nakulov.strata.navigation.ResultRoute"
  private const val CONNECT = "connect"

  // Читает объявление `screenEntry<Route, Params, View, ViewModel>(…)` в модель.
  internal class ScreenEntryReader {

      fun read(property: KSPropertyDeclaration): ScreenEntryModel {
          // Порядок — как в ScreenDeclaration: маршрут, данные, View, ViewModel.
          val types = property.type
              .resolve()
              .arguments
              .map { argument -> requireNotNull(argument.type).resolve() }
          val route = types[0]
          val viewModel = types.last()
          return ScreenEntryModel(
              property = createPropertyName(property),
              route = route.toTypeName(),
              isResultRoute = isResultRoute(route),
              view = types[2].toTypeName(),
              viewModel = viewModel.toClassName(),
              router = getRouter(viewModel).toTypeName(),
              params = types[1].toTypeName()
                  .takeIf { type -> type != UNIT },
          )
      }

      private fun createPropertyName(property: KSPropertyDeclaration): MemberName {
          val packageName = property.packageName
          val simpleName = property.simpleName
          return MemberName(packageName.asString(), simpleName.asString())
      }

      private fun isResultRoute(route: KSType): Boolean {
          return (route.declaration as KSClassDeclaration).getAllSuperTypes()
              .any { type -> getName(type) == RESULT_ROUTE }
      }

      // Тип Router известен только StrataViewModel: параметр её функции connect, увиденный из ViewModel экрана. Так
      // параметры типа промежуточных базовых классов подставляет сам KSP.
      private fun getRouter(viewModel: KSType): KSType {
          val connect = (viewModel.declaration as KSClassDeclaration).getAllFunctions()
              .first { function ->
                  val name = function.simpleName
                  name.asString() == CONNECT
              }
          val router = connect.asMemberOf(viewModel)
              .parameterTypes
              .first()
          return requireNotNull(router)
      }

      private fun getName(type: KSType): String? {
          return type.declaration
              .qualifiedName
              ?.asString()
      }
  }
  ```

  `code/StrataNames.kt`:
  ```kotlin
  package io.github.nakulov.strata.dagger.ksp.code

  import com.squareup.kotlinpoet.ClassName
  import com.squareup.kotlinpoet.MemberName

  private const val DAGGER = "io.github.nakulov.strata.dagger"
  private const val DAGGER_SCOPE = "$DAGGER.scope"
  private const val DAGGER_SCREEN = "$DAGGER.screen"
  private const val NAVIGATION_HOLDER = "io.github.nakulov.strata.navigation.holder"
  private const val NAVIGATION_SCREEN = "io.github.nakulov.strata.navigation.screen"
  private const val SCREEN_LOG = "io.github.nakulov.strata.screen.log"
  private const val SCREEN_NEWS = "io.github.nakulov.strata.screen.news"

  // Классы Strata — по полным именам: процессор не зависит от библиотеки, её подключает модуль экрана.
  internal object StrataNames {

      val generatedApi = ClassName(DAGGER, "StrataDaggerGeneratedApi")
      val screenScope = ClassName(DAGGER_SCOPE, "ScreenScope")
      val rememberInjectedScreen = MemberName(DAGGER_SCOPE, simpleName = "rememberInjectedScreen")
      val screenParts = ClassName(DAGGER_SCREEN, "ScreenParts")
      val routerFactory = ClassName(DAGGER_SCREEN, "RouterFactory")
      val noNavigationModule = ClassName(DAGGER_SCREEN, "NoNavigationModule")
      val plainScreen = MemberName(DAGGER_SCREEN, simpleName = "plainScreen")
      val screenFactory = ClassName(NAVIGATION_SCREEN, "ScreenFactory")
      val screen = MemberName(NAVIGATION_SCREEN, simpleName = "screen")
      val navigator = ClassName(NAVIGATION_HOLDER, "Navigator")
      val logger = ClassName(SCREEN_LOG, "StrataScreenLogger")
      val noNavigationRouter = ClassName(SCREEN_NEWS, "NoNavigationRouter")
  }
  ```

  `code/EntryNames.kt`:
  ```kotlin
  package io.github.nakulov.strata.dagger.ksp.code

  import com.squareup.kotlinpoet.ClassName
  import com.squareup.kotlinpoet.MemberName

  // Фабрика внутри созданного компонента.
  internal const val FACTORY = "Factory"

  // Параметр, через который созданный модуль получает эту фабрику.
  internal const val COMPONENTS = "components"

  // Имена созданных классов — из имени объявления: `searchEntry` → `SearchEntryModule`.
  internal class EntryNames(
      property: MemberName,
  ) {

      private val prefix = property.simpleName
          .replaceFirstChar { char -> char.uppercase() }

      val module = ClassName(property.packageName, "${prefix}Module")
      val bindings = ClassName(property.packageName, "${prefix}Bindings")
      val component = ClassName(property.packageName, "${prefix}Component")
      val componentFactory: ClassName = component.nestedClass(FACTORY)
      val routerComponent = ClassName(property.packageName, "${prefix}RouterComponent")
      val routerComponentFactory: ClassName = routerComponent.nestedClass(FACTORY)
      val routerBindings = ClassName(property.packageName, "${prefix}RouterBindings")
  }
  ```

  `code/EntryFile.kt`:
  ```kotlin
  package io.github.nakulov.strata.dagger.ksp.code

  import com.squareup.kotlinpoet.AnnotationSpec
  import com.squareup.kotlinpoet.ClassName
  import com.squareup.kotlinpoet.FileSpec
  import io.github.nakulov.strata.dagger.ksp.entry.ScreenEntryModel

  // Весь созданный код одного объявления — один файл с именем модуля.
  internal fun createEntryFile(entry: ScreenEntryModel): FileSpec {
      val names = EntryNames(entry.property)
      // Имя, а не OptIn::class: компилятор не даёт ссылаться на OptIn как на класс.
      val optIn = AnnotationSpec.builder(ClassName(packageName = "kotlin", "OptIn"))
          .addMember(format = "%T::class", StrataNames.generatedApi)
          .build()
      val file = FileSpec.builder(names.module)
          .addAnnotation(optIn)
          .addType(createModule(names))
          .addType(createBindings(entry, names))
          .addType(createComponent(entry, names))
      if (entry.router != StrataNames.noNavigationRouter) {
          file.addType(createRouterComponent(entry, names))
              .addType(createRouterBindings(entry, names))
      }
      return file.build()
  }
  ```

  `code/ModuleCode.kt`:
  ```kotlin
  package io.github.nakulov.strata.dagger.ksp.code

  import com.squareup.kotlinpoet.AnnotationSpec
  import com.squareup.kotlinpoet.CodeBlock
  import com.squareup.kotlinpoet.FunSpec
  import com.squareup.kotlinpoet.KModifier
  import com.squareup.kotlinpoet.ParameterizedTypeName.Companion.parameterizedBy
  import com.squareup.kotlinpoet.STAR
  import com.squareup.kotlinpoet.TypeSpec
  import dagger.Module
  import dagger.Provides
  import dagger.multibindings.IntoSet
  import io.github.nakulov.strata.dagger.ksp.entry.ScreenEntryModel

  // Публичный модуль: только его пользователь видит и подключает к своему компоненту.
  internal fun createModule(names: EntryNames): TypeSpec {
      val module = AnnotationSpec.builder(Module::class)
          .addMember(format = "includes = [%T::class]", names.bindings)
          .build()
      return TypeSpec.objectBuilder(names.module)
          .addAnnotation(module)
          .build()
  }

  // Кладёт фабрику экрана в общий набор экранов приложения.
  internal fun createBindings(entry: ScreenEntryModel, names: EntryNames): TypeSpec {
      val module = AnnotationSpec.builder(Module::class)
          .addMember(format = "subcomponents = [%T::class]", names.component)
          .build()
      val screenFactory = StrataNames.screenFactory
          .parameterizedBy(STAR)
      val provideFactory = FunSpec.builder(name = "provideFactory")
          .addAnnotation(Provides::class)
          .addAnnotation(IntoSet::class)
          .addParameter(COMPONENTS, names.componentFactory)
          .returns(screenFactory)
          .addCode(createFactoryBody(entry))
          .build()
      return TypeSpec.objectBuilder(names.bindings)
          .addModifiers(KModifier.INTERNAL)
          .addAnnotation(module)
          .addFunction(provideFactory)
          .build()
  }

  // «·» — пробел, на котором KotlinPoet не переносит строку, «⇥» и «⇤» — отступ.
  private fun createFactoryBody(entry: ScreenEntryModel): CodeBlock {
      val property = entry.property
      // Тип результата компилятор выводит сам: из ResultRoute<…> маршрута.
      val resultArgument = if (entry.isResultRoute) ",·_" else ""
      val paramsArgument = if (entry.params == null) "" else "%entry:M.params(route)"
      val format = """
          |return·%screen:M<%route:T$resultArgument>(%entry:M.presentation,·%entry:M.transitions)·{·route·->
          |⇥%remember:M(
          |⇥key·=·%key:S,
          |componentSupplier·=·{·$COMPONENTS.create($paramsArgument)·},
          |screenFunction·=·{·component·->·%plainScreen:M(%viewModel:T::class,·component.parts())·},
          |⇤).Content()
          |⇤}
      """.trimMargin()
      val arguments = mapOf(
          "screen" to StrataNames.screen,
          "route" to entry.route,
          "entry" to property,
          "remember" to StrataNames.rememberInjectedScreen,
          "key" to property.canonicalName,
          "plainScreen" to StrataNames.plainScreen,
          "viewModel" to entry.viewModel,
      )
      return CodeBlock.builder()
          .addNamed(format, arguments)
          .build()
  }
  ```

  `code/ComponentCode.kt`:
  ```kotlin
  package io.github.nakulov.strata.dagger.ksp.code

  import com.squareup.kotlinpoet.AnnotationSpec
  import com.squareup.kotlinpoet.ClassName
  import com.squareup.kotlinpoet.FunSpec
  import com.squareup.kotlinpoet.KModifier
  import com.squareup.kotlinpoet.ParameterSpec
  import com.squareup.kotlinpoet.ParameterizedTypeName.Companion.parameterizedBy
  import com.squareup.kotlinpoet.TypeName
  import com.squareup.kotlinpoet.TypeSpec
  import dagger.BindsInstance
  import dagger.Subcomponent
  import io.github.nakulov.strata.dagger.ksp.entry.ScreenEntryModel

  // Компонент экрана: живёт вместе с ViewModel, данные экрана получает при создании.
  internal fun createComponent(entry: ScreenEntryModel, names: EntryNames): TypeSpec {
      val routerModule = if (entry.router == StrataNames.noNavigationRouter) {
          StrataNames.noNavigationModule
      } else {
          names.routerBindings
      }
      val subcomponent = AnnotationSpec.builder(Subcomponent::class)
          .addMember(format = "modules = [%T::class]", routerModule)
          .build()
      val parts = StrataNames.screenParts
          .parameterizedBy(
              entry.view,
              entry.viewModel,
              entry.router,
          )
      val params = entry.params
      val instances = listOfNotNull(params?.let { type -> "params" to type })
      val component = createSubcomponent(
          names.component,
          subcomponent,
          result = "parts" to parts,
      )
      return component.addAnnotation(StrataNames.screenScope)
          .addType(createFactory(names.component, instances))
          .build()
  }

  // Компонент Router: создаётся заново при каждом появлении экрана, навигацию и лог видит только он.
  internal fun createRouterComponent(entry: ScreenEntryModel, names: EntryNames): TypeSpec {
      val subcomponent = AnnotationSpec.builder(Subcomponent::class)
          .build()
      val instances = listOf("navigator" to StrataNames.navigator, "logger" to StrataNames.logger)
      val component = createSubcomponent(
          names.routerComponent,
          subcomponent,
          result = "router" to entry.router,
      )
      return component.addType(createFactory(names.routerComponent, instances))
          .build()
  }

  private fun createSubcomponent(
      name: ClassName,
      annotation: AnnotationSpec,
      result: Pair<String, TypeName>,
  ): TypeSpec.Builder {
      val (functionName, type) = result
      val function = FunSpec.builder(functionName)
          .addModifiers(KModifier.ABSTRACT)
          .returns(type)
          .build()
      return TypeSpec.interfaceBuilder(name)
          .addModifiers(KModifier.INTERNAL)
          .addAnnotation(annotation)
          .addFunction(function)
  }

  private fun createFactory(component: ClassName, instances: List<Pair<String, TypeName>>): TypeSpec {
      val parameters = instances.map { (name, type) ->
          ParameterSpec.builder(name, type)
              .addAnnotation(BindsInstance::class)
              .build()
      }
      val create = FunSpec.builder(name = "create")
          .addModifiers(KModifier.ABSTRACT)
          .addParameters(parameters)
          .returns(component)
          .build()
      return TypeSpec.interfaceBuilder(FACTORY)
          .addAnnotation(Subcomponent.Factory::class)
          .addFunction(create)
          .build()
  }
  ```

  `code/RouterBindingsCode.kt`:
  ```kotlin
  package io.github.nakulov.strata.dagger.ksp.code

  import com.squareup.kotlinpoet.AnnotationSpec
  import com.squareup.kotlinpoet.FunSpec
  import com.squareup.kotlinpoet.KModifier
  import com.squareup.kotlinpoet.ParameterizedTypeName.Companion.parameterizedBy
  import com.squareup.kotlinpoet.TypeSpec
  import dagger.Module
  import dagger.Provides
  import io.github.nakulov.strata.dagger.ksp.entry.ScreenEntryModel

  // Даёт частям экрана фабрику Router: каждый новый Router — из нового компонента.
  internal fun createRouterBindings(entry: ScreenEntryModel, names: EntryNames): TypeSpec {
      val module = AnnotationSpec.builder(Module::class)
          .addMember(format = "subcomponents = [%T::class]", names.routerComponent)
          .build()
      val routerFactory = StrataNames.routerFactory
          .parameterizedBy(entry.router)
      val provideRouters = FunSpec.builder(name = "provideRouters")
          .addAnnotation(Provides::class)
          .addParameter(COMPONENTS, names.routerComponentFactory)
          .returns(routerFactory)
          .addStatement(
              format = "return·%T·{·navigator,·logger·->·$COMPONENTS.create(navigator,·logger).router()·}",
              StrataNames.routerFactory,
          )
          .build()
      return TypeSpec.objectBuilder(names.routerBindings)
          .addModifiers(KModifier.INTERNAL)
          .addAnnotation(module)
          .addFunction(provideRouters)
          .build()
  }
  ```

  `ScreenEntryProcessor.kt`:
  ```kotlin
  package io.github.nakulov.strata.dagger.ksp

  import com.google.devtools.ksp.processing.CodeGenerator
  import com.google.devtools.ksp.processing.Dependencies
  import com.google.devtools.ksp.processing.Resolver
  import com.google.devtools.ksp.processing.SymbolProcessor
  import com.google.devtools.ksp.symbol.KSAnnotated
  import com.google.devtools.ksp.symbol.KSPropertyDeclaration
  import com.squareup.kotlinpoet.ksp.writeTo
  import io.github.nakulov.strata.dagger.ksp.code.createEntryFile
  import io.github.nakulov.strata.dagger.ksp.entry.ScreenEntryReader

  private const val SCREEN_ENTRY = "io.github.nakulov.strata.dagger.entry.ScreenEntry"

  internal class ScreenEntryProcessor(
      private val codeGenerator: CodeGenerator,
  ) : SymbolProcessor {

      private val reader = ScreenEntryReader()

      override fun process(resolver: Resolver): List<KSAnnotated> {
          resolver.getSymbolsWithAnnotation(SCREEN_ENTRY)
              .filterIsInstance<KSPropertyDeclaration>()
              .forEach { property -> generate(property) }
          return emptyList()
      }

      private fun generate(property: KSPropertyDeclaration) {
          val file = createEntryFile(reader.read(property))
          // aggregating: объявление читается при каждой правке модуля. Иначе после правки одного @Component KSP не
          // покажет Dagger созданный раньше модуль экрана, и сборка упадёт.
          val source = requireNotNull(property.containingFile)
          file.writeTo(codeGenerator, Dependencies(aggregating = true, source))
      }
  }
  ```

  `ScreenEntryProcessorProvider.kt`:
  ````kotlin
  package io.github.nakulov.strata.dagger.ksp

  import com.google.devtools.ksp.processing.SymbolProcessor
  import com.google.devtools.ksp.processing.SymbolProcessorEnvironment
  import com.google.devtools.ksp.processing.SymbolProcessorProvider

  /**
   * Точка входа процессора: KSP находит её сам, когда модуль подключает `strata-dagger-ksp`. По каждому объявлению с
   * `@ScreenEntry` процессор создаёт модуль Dagger, который открывает экран.
   *
   * ### Пример
   * ```
   * dependencies {
   *     ksp("io.github.nakulov.strata:strata-dagger-ksp:<версия>")
   * }
   * ```
   */
  public class ScreenEntryProcessorProvider : SymbolProcessorProvider {

      override fun create(environment: SymbolProcessorEnvironment): SymbolProcessor {
          return ScreenEntryProcessor(environment.codeGenerator)
      }
  }
  ````

- [ ] 4. Запустить `./gradlew :strata-dagger-ksp:test --tests '*ScreenEntryProcessorSpec*'` — `BUILD SUCCESSFUL`
- [ ] 5. Запустить `./gradlew :strata-dagger-ksp:updateLegacyAbi`, затем отдельно `./gradlew :strata-dagger-ksp:check` — `BUILD SUCCESSFUL`. В дампе — один публичный класс `ScreenEntryProcessorProvider`
- [ ] 6. Коммит — модуль, тест, код и дамп вместе

### Приёмка
- [ ] Запустить `./gradlew :strata-dagger-ksp:check` — `BUILD SUCCESSFUL`
- [ ] Запустить `./gradlew build` — `BUILD SUCCESSFUL`
- [ ] Что даёт этот PR — проверено: `ScreenEntryProcessorSpec` зелёная
- [ ] Крайние случаи обработаны: сложный тип в `params`, результат через промежуточный интерфейс, два маршрута на экран, Router через базовую ViewModel

## PR 4: экраном по объявлению можно пользоваться
**Объём:** `strata-dagger-ksp` — чтение и процессор (4), спека, её данные и фикстуры (4); `strata-dagger` — сборка (1), спека на графе (9), `README.md` (1); ≈ 19 файлов

### Задача 6: ошибка на строке объявления и ожидание чужого типа
- Создать: `entry/EntryReading.kt`, `fixture/OtherProcessor.kt`
- Изменить: `entry/ScreenEntryReader.kt`, `ScreenEntryProcessor.kt` — целиком; `ScreenEntryProcessorProvider.kt:21`
- Изменить: `fixture/CompileEntry.kt:25`, `ScreenEntryProcessorSpec.kt:57`, `ScreenEntryProcessorSpecData.kt` — перед `makeEntryCode`

- [ ] 1. Падающий тест: Router и базовая ViewModel от другого процессора, несуществующая ViewModel, `@ScreenEntry` на строке и внутри объекта.

  `fixture/OtherProcessor.kt`:
  ```kotlin
  package io.github.nakulov.strata.dagger.ksp.fixture

  import com.google.devtools.ksp.processing.CodeGenerator
  import com.google.devtools.ksp.processing.Dependencies
  import com.google.devtools.ksp.processing.Resolver
  import com.google.devtools.ksp.processing.SymbolProcessor
  import com.google.devtools.ksp.symbol.KSAnnotated

  private const val GENERATED_CODE = """
  package search

  import io.github.nakulov.strata.screen.log.StrataScreenLogger
  import io.github.nakulov.strata.screen.news.NoEvents
  import io.github.nakulov.strata.screen.news.NoNavigation
  import io.github.nakulov.strata.screen.news.Router
  import io.github.nakulov.strata.screen.view.NoActions
  import io.github.nakulov.strata.screen.viewmodel.StrataViewModel
  import javax.inject.Inject

  class GeneratedRouter @Inject constructor(
      logger: StrataScreenLogger,
  ) : Router<NoNavigation, NoActions>(NoNavigation::class, logger) {

      override fun onNavigation(news: NoNavigation) = Unit
  }

  abstract class GeneratedViewModel : StrataViewModel<SearchViewState, NoEvents, NoActions, SearchRouter>(
      features = emptyList(),
      eventClass = NoEvents::class,
  )
  """

  // Чужой процессор: создаёт Router и базовую ViewModel, которых ещё нет, когда объявление читается первый раз.
  // Исключение KT-TEST-6: мок не подойдёт — компилятору нужен настоящий файл, и создать его можно только один раз.
  internal class OtherProcessor(
      private val codeGenerator: CodeGenerator,
  ) : SymbolProcessor {

      private var isCreated = false

      override fun process(resolver: Resolver): List<KSAnnotated> {
          if (!isCreated) {
              isCreated = true
              codeGenerator.createNewFile(
                  dependencies = Dependencies(aggregating = false),
                  packageName = "search",
                  fileName = "GeneratedParts",
              )
                  .bufferedWriter()
                  .use { writer -> writer.write(GENERATED_CODE) }
          }
          return emptyList()
      }
  }
  ```

  `fixture/CompileEntry.kt` — импорт `com.google.devtools.ksp.processing.SymbolProcessorProvider` после `ComposePluginRegistrar`, в `configureKsp` после `KspComponentProcessor.Provider()`:
  ```kotlin
          symbolProcessorProviders += SymbolProcessorProvider { environment ->
              OtherProcessor(environment.codeGenerator)
          }
  ```

  `ScreenEntryProcessorSpec.kt` — перед случаем «маршрут через @Inject»:
  ```kotlin
          case(
              arg1 = "Router создаёт другой процессор",
              arg2 = makeGeneratedRouterEntry(),
              arg3 = makeCompiled(),
          ),
          case(
              arg1 = "базовую ViewModel создаёт другой процессор",
              arg2 = makeGeneratedViewModelEntry(),
              arg3 = makeCompiled(),
          ),
          case(
              arg1 = "ViewModel не существует",
              arg2 = makeMissingViewModelEntry(),
              arg3 = makeMissingViewModel(),
          ),
          case(
              arg1 = "@ScreenEntry на строке",
              arg2 = makeTextEntry(),
              arg3 = makeNotScreenEntry(),
          ),
          case(
              arg1 = "объявление внутри объекта",
              arg2 = makeNestedEntry(),
              arg3 = makeNotScreenEntry(),
          ),
  ```

  `ScreenEntryProcessorSpecData.kt` — перед `private fun makeEntryCode`:
  ```kotlin
  fun makeGeneratedRouterEntry(): String {
      return makeEntryCode(
          modules = "ItemEntryModule::class",
          code = """
              class ItemViewModel @Inject constructor() :
                  StrataViewModel<SearchViewState, NoEvents, NoActions, GeneratedRouter>(
                      features = emptyList(),
                      eventClass = NoEvents::class,
                  ) {
                  override val viewState: StateFlow<SearchViewState> = MutableStateFlow(SearchViewState())
                  override val actions: NoActions = NoActions
              }

              @ScreenEntry internal val itemEntry = screenEntry<SearchRoute, SearchView, ItemViewModel>()
          """,
      )
  }

  fun makeGeneratedViewModelEntry(): String {
      return makeEntryCode(
          modules = "ItemEntryModule::class",
          code = """
              class ItemViewModel @Inject constructor() : GeneratedViewModel() {
                  override val viewState: StateFlow<SearchViewState> = MutableStateFlow(SearchViewState())
                  override val actions: NoActions = NoActions
              }

              @ScreenEntry internal val itemEntry = screenEntry<SearchRoute, SearchView, ItemViewModel>()
          """,
      )
  }

  fun makeMissingViewModelEntry(): String {
      return makeWrongEntry(
          code = "@ScreenEntry val itemEntry = screenEntry<SearchRoute, SearchView, MissingViewModel>()",
      )
  }

  fun makeMissingViewModel(): List<String> {
      return listOf(
          "COMPILATION_ERROR",
          "Source1.kt:5:67 Unresolved reference 'MissingViewModel'.",
      )
  }

  fun makeTextEntry(): String {
      return makeWrongEntry(code = "@ScreenEntry val itemEntry = SearchRoute.toString()")
  }

  fun makeNestedEntry(): String {
      return makeWrongEntry(
          code = "object Entries { @ScreenEntry val item = screenEntry<SearchRoute, SearchView, SearchViewModel>() }",
      )
  }

  fun makeNotScreenEntry(): List<String> {
      return listOf(
          "COMPILATION_ERROR",
          "Source1.kt:5: @ScreenEntry ставится на свойство верхнего уровня со значением screenEntry<…>(…)",
      )
  }

  // Без компонента приложения: иначе к ошибке объявления добавилась бы ошибка Dagger о пустом наборе экранов.
  private fun makeWrongEntry(code: String): String {
      return """
          package search

          import io.github.nakulov.strata.dagger.entry.*

          $code
      """
  }
  ```

- [ ] 2. Запустить `./gradlew :strata-dagger-ksp:test --tests '*ScreenEntryProcessorSpec*'` — падают пять новых случаев: у первых четырёх `was:<["INTERNAL_ERROR"]>`, у «объявление внутри объекта» — `Unresolved reference 'item'` в созданном файле
- [ ] 3. Минимальный код: у чтения три исхода, ненайденный тип ждёт следующего прохода.

  `entry/EntryReading.kt`:
  ```kotlin
  package io.github.nakulov.strata.dagger.ksp.entry

  // Чем закончилось чтение объявления.
  internal sealed interface EntryReading {

      data class Ready(
          val entry: ScreenEntryModel,
      ) : EntryReading

      // Тип ещё не найден: его может создать другой процессор.
      data object Unresolved : EntryReading

      // Аннотация стоит не на объявлении экрана.
      data object NotScreenEntry : EntryReading
  }
  ```

  `entry/ScreenEntryReader.kt`:
  ```kotlin
  package io.github.nakulov.strata.dagger.ksp.entry

  import com.google.devtools.ksp.getAllSuperTypes
  import com.google.devtools.ksp.symbol.KSClassDeclaration
  import com.google.devtools.ksp.symbol.KSPropertyDeclaration
  import com.google.devtools.ksp.symbol.KSType
  import com.squareup.kotlinpoet.MemberName
  import com.squareup.kotlinpoet.UNIT
  import com.squareup.kotlinpoet.ksp.toClassName
  import com.squareup.kotlinpoet.ksp.toTypeName

  private const val SCREEN_DECLARATION = "io.github.nakulov.strata.dagger.entry.ScreenDeclaration"
  private const val RESULT_ROUTE = "io.github.nakulov.strata.navigation.ResultRoute"
  private const val CONNECT = "connect"

  // Читает объявление `screenEntry<Route, Params, View, ViewModel>(…)` в модель.
  internal class ScreenEntryReader {

      fun read(property: KSPropertyDeclaration): EntryReading {
          val declaration = property.type
              .resolve()
          if (isUnresolved(declaration)) return EntryReading.Unresolved
          if (!isScreenEntry(property, declaration)) return EntryReading.NotScreenEntry
          // Порядок — как в ScreenDeclaration: маршрут, данные, View, ViewModel.
          val types = declaration.arguments
              .map { argument -> requireNotNull(argument.type).resolve() }
          val router = findRouter(types.last())
          return if (router == null || isUnresolved(router)) {
              EntryReading.Unresolved
          } else {
              val entry = createModel(
                  property,
                  types,
                  router,
              )
              EntryReading.Ready(entry = entry)
          }
      }

      private fun createModel(
          property: KSPropertyDeclaration,
          types: List<KSType>,
          router: KSType,
      ): ScreenEntryModel {
          val route = types[0]
          return ScreenEntryModel(
              property = createPropertyName(property),
              route = route.toTypeName(),
              isResultRoute = isResultRoute(route),
              view = types[2].toTypeName(),
              viewModel = types.last()
                  .toClassName(),
              router = router.toTypeName(),
              params = types[1].toTypeName()
                  .takeIf { type -> type != UNIT },
          )
      }

      private fun createPropertyName(property: KSPropertyDeclaration): MemberName {
          val packageName = property.packageName
          val simpleName = property.simpleName
          return MemberName(packageName.asString(), simpleName.asString())
      }

      private fun isUnresolved(type: KSType): Boolean {
          return type.isError || type.arguments
              .mapNotNull { argument -> argument.type }
              .any { argumentType -> isUnresolved(argumentType.resolve()) }
      }

      private fun isScreenEntry(property: KSPropertyDeclaration, type: KSType): Boolean {
          return property.parentDeclaration == null && getName(type) == SCREEN_DECLARATION
      }

      private fun isResultRoute(route: KSType): Boolean {
          return (route.declaration as KSClassDeclaration).getAllSuperTypes()
              .any { type -> getName(type) == RESULT_ROUTE }
      }

      // Тип Router известен только StrataViewModel: параметр её функции connect, увиденный из ViewModel экрана. Так
      // параметры типа промежуточных базовых классов подставляет сам KSP. null — базовый класс ещё не создан.
      private fun findRouter(viewModel: KSType): KSType? {
          val connect = (viewModel.declaration as KSClassDeclaration).getAllFunctions()
              .firstOrNull { function ->
                  val name = function.simpleName
                  name.asString() == CONNECT
              }
          return connect?.asMemberOf(viewModel)
              ?.parameterTypes
              ?.first()
      }

      private fun getName(type: KSType): String? {
          return type.declaration
              .qualifiedName
              ?.asString()
      }
  }
  ```

  `ScreenEntryProcessor.kt`:
  ```kotlin
  package io.github.nakulov.strata.dagger.ksp

  import com.google.devtools.ksp.processing.CodeGenerator
  import com.google.devtools.ksp.processing.Dependencies
  import com.google.devtools.ksp.processing.KSPLogger
  import com.google.devtools.ksp.processing.Resolver
  import com.google.devtools.ksp.processing.SymbolProcessor
  import com.google.devtools.ksp.symbol.KSAnnotated
  import com.google.devtools.ksp.symbol.KSPropertyDeclaration
  import com.squareup.kotlinpoet.ksp.writeTo
  import io.github.nakulov.strata.dagger.ksp.code.createEntryFile
  import io.github.nakulov.strata.dagger.ksp.entry.EntryReading
  import io.github.nakulov.strata.dagger.ksp.entry.ScreenEntryModel
  import io.github.nakulov.strata.dagger.ksp.entry.ScreenEntryReader

  private const val SCREEN_ENTRY = "io.github.nakulov.strata.dagger.entry.ScreenEntry"
  private const val NOT_SCREEN_ENTRY = "@ScreenEntry ставится на свойство верхнего уровня со значением screenEntry<…>(…)"

  internal class ScreenEntryProcessor(
      private val codeGenerator: CodeGenerator,
      private val logger: KSPLogger,
  ) : SymbolProcessor {

      private val reader = ScreenEntryReader()

      // Возвращает объявления, у которых тип ещё не найден: KSP покажет их на следующем проходе. Тип не появился —
      // ошибку на исходной строке показывает компилятор.
      override fun process(resolver: Resolver): List<KSAnnotated> {
          return resolver.getSymbolsWithAnnotation(SCREEN_ENTRY)
              .filterIsInstance<KSPropertyDeclaration>()
              .filter { property -> processEntry(property) == EntryReading.Unresolved }
              .toList()
      }

      private fun processEntry(property: KSPropertyDeclaration): EntryReading {
          val reading = reader.read(property)
          when (reading) {
              is EntryReading.Ready -> generate(property, reading.entry)
              is EntryReading.NotScreenEntry -> logger.error(NOT_SCREEN_ENTRY, property)
              is EntryReading.Unresolved -> Unit
          }
          return reading
      }

      private fun generate(property: KSPropertyDeclaration, entry: ScreenEntryModel) {
          // aggregating: объявление читается при каждой правке модуля. Иначе после правки одного @Component KSP не
          // покажет Dagger созданный раньше модуль экрана, и сборка упадёт.
          val source = requireNotNull(property.containingFile)
          createEntryFile(entry).writeTo(codeGenerator, Dependencies(aggregating = true, source))
      }
  }
  ```

  `ScreenEntryProcessorProvider.kt` — тело `create`:
  ```kotlin
          return ScreenEntryProcessor(environment.codeGenerator, environment.logger)
  ```

- [ ] 4. Запустить `./gradlew :strata-dagger-ksp:test --tests '*ScreenEntryProcessorSpec*'` — `BUILD SUCCESSFUL`
- [ ] 5. Запустить `./gradlew :strata-dagger-ksp:check` — `BUILD SUCCESSFUL`: публичный API не изменился, дамп обновлять не надо
- [ ] 6. Коммит — тест и код вместе

### Задача 7: экран на настоящем графе
Код не меняется, это проверка обоих модулей вместе: объявление → созданный модуль → компонент приложения → показ.

- Изменить: `strata-dagger/build.gradle.kts:22` — `kotlinx-coroutines-test` и процессор для тестов
- Создать: `graph/PartsProbe.kt`, `graph/ResultsSession.kt`, `graph/ResultsView.kt`, `graph/ResultsViewModel.kt`, `graph/ResultsRouter.kt`, `graph/ResultsEntry.kt`, `graph/ResultsAppComponent.kt`
- Создать: `graph/ResultsEntrySpec.kt`, `graph/ResultsEntrySpecData.kt`

- [ ] 1. Подключить процессор к тестам. `strata-dagger/build.gradle.kts` — в `desktopTest` после `strataNavigationTest`:
  ```kotlin
              implementation(libs.kotlinx.coroutines.test)
  ```
  и в `dependencies` после `kspAndroid`:
  ```kotlin
      // Экран по объявлению, как у пользователя: этот процессор приносит и Dagger.
      add(/* configurationName = */ "kspDesktopTest", projects.strataDaggerKsp)
  ```

- [ ] 2. Тест: экран показывает данные из маршрута; после возврата общий объект и ViewModel прежние, View и Router новые.

  `graph/PartsProbe.kt`:
  ```kotlin
  package io.github.nakulov.strata.dagger.graph

  // Кому части экрана сообщают, что созданы: в спеке — мок.
  interface PartsProbe {

      fun onCreated(part: String)
  }
  ```

  `graph/ResultsSession.kt`:
  ```kotlin
  package io.github.nakulov.strata.dagger.graph

  import io.github.nakulov.strata.dagger.scope.ScreenScope
  import javax.inject.Inject

  // Общий объект экрана: создан один раз — значит, один и компонент.
  @ScreenScope
  class ResultsSession
  @Inject constructor(
      private val probe: PartsProbe,
  ) {

      init {
          probe.onCreated(SESSION_PART)
      }

      fun addPart(part: String) {
          probe.onCreated(part)
      }
  }
  ```

  `graph/ResultsView.kt`:
  ```kotlin
  package io.github.nakulov.strata.dagger.graph

  import androidx.compose.foundation.text.BasicText
  import androidx.compose.runtime.Composable
  import io.github.nakulov.strata.dagger.fixture.SearchViewState
  import io.github.nakulov.strata.screen.news.NoEvents
  import io.github.nakulov.strata.screen.view.NoActions
  import io.github.nakulov.strata.screen.view.StrataView
  import javax.inject.Inject

  // Показывает запрос из params.
  class ResultsView
  @Inject constructor(
      session: ResultsSession,
  ) : StrataView<SearchViewState, NoEvents, NoActions>() {

      init {
          session.addPart(VIEW_PART)
      }

      @Composable
      override fun Content(state: SearchViewState, actions: NoActions) {
          BasicText(text = state.query)
      }
  }
  ```

  `graph/ResultsViewModel.kt`:
  ```kotlin
  package io.github.nakulov.strata.dagger.graph

  import io.github.nakulov.strata.dagger.fixture.SearchParams
  import io.github.nakulov.strata.dagger.fixture.SearchViewState
  import io.github.nakulov.strata.screen.news.NoEvents
  import io.github.nakulov.strata.screen.view.NoActions
  import io.github.nakulov.strata.screen.viewmodel.StrataViewModel
  import kotlinx.coroutines.flow.MutableStateFlow
  import kotlinx.coroutines.flow.StateFlow
  import javax.inject.Inject

  class ResultsViewModel
  @Inject constructor(
      params: SearchParams,
      session: ResultsSession,
  ) : StrataViewModel<SearchViewState, NoEvents, NoActions, ResultsRouter>(
      features = emptyList(),
      eventClass = NoEvents::class,
  ) {

      override val viewState: StateFlow<SearchViewState> = MutableStateFlow(SearchViewState(query = params.query))

      override val actions: NoActions = NoActions

      init {
          session.addPart(VIEW_MODEL_PART)
      }
  }
  ```

  `graph/ResultsRouter.kt`:
  ```kotlin
  package io.github.nakulov.strata.dagger.graph

  import io.github.nakulov.strata.screen.log.StrataScreenLogger
  import io.github.nakulov.strata.screen.news.NoNavigation
  import io.github.nakulov.strata.screen.news.Router
  import io.github.nakulov.strata.screen.view.NoActions
  import javax.inject.Inject

  class ResultsRouter
  @Inject constructor(
      session: ResultsSession,
      logger: StrataScreenLogger,
  ) : Router<NoNavigation, NoActions>(
      navigationClass = NoNavigation::class,
      logger = logger,
  ) {

      init {
          session.addPart(ROUTER_PART)
      }

      override fun onNavigation(news: NoNavigation) {
          // У NoNavigation нет значений: вызвать функцию не с чем.
      }
  }
  ```

  `graph/ResultsEntry.kt`:
  ```kotlin
  package io.github.nakulov.strata.dagger.graph

  import io.github.nakulov.strata.dagger.entry.ScreenEntry
  import io.github.nakulov.strata.dagger.entry.screenEntry
  import io.github.nakulov.strata.dagger.fixture.SearchParams
  import io.github.nakulov.strata.dagger.fixture.SearchRoute

  @ScreenEntry
  internal val resultsEntry = screenEntry<SearchRoute.Results, SearchParams, ResultsView, ResultsViewModel>(
      params = { route -> SearchParams(query = route.query) },
  )
  ```

  `graph/ResultsAppComponent.kt`:
  ```kotlin
  package io.github.nakulov.strata.dagger.graph

  import dagger.BindsInstance
  import dagger.Component
  import io.github.nakulov.strata.navigation.screen.ScreenFactory

  @Component(modules = [ResultsEntryModule::class])
  interface ResultsAppComponent {

      fun screens(): Set<ScreenFactory<*>>

      // Вложенный вопреки KT-CLASS-9: Dagger требует объявлять фабрику внутри компонента.
      @Component.Factory
      interface Factory {

          fun create(@BindsInstance probe: PartsProbe): ResultsAppComponent
      }
  }
  ```

  `graph/ResultsEntrySpecData.kt`:
  ```kotlin
  package io.github.nakulov.strata.dagger.graph

  import androidx.compose.foundation.text.BasicText
  import io.github.nakulov.strata.dagger.fixture.SearchRoute
  import io.github.nakulov.strata.navigation.holder.NavigationHolder
  import io.github.nakulov.strata.navigation.log.StrataNavigationLogger
  import io.github.nakulov.strata.navigation.screen.Screens
  import io.github.nakulov.strata.navigation.screen.screen
  import io.github.nakulov.strata.navigation.test.testNavigationHolder

  const val QUERY = "kotlin"
  const val SESSION_PART = "общий объект"
  const val VIEW_PART = "View"
  const val VIEW_MODEL_PART = "ViewModel"
  const val ROUTER_PART = "Router"

  fun makeResultsHolder(probe: PartsProbe, logger: StrataNavigationLogger): NavigationHolder {
      val home = screen<SearchRoute.Home> { _ -> BasicText(text = "Поиск") }
      val injected = DaggerResultsAppComponent.factory()
          .create(probe)
          .screens()
      return testNavigationHolder(
          Screens(injected + home),
          SearchRoute.Home,
          logger,
      )
  }

  fun makeResultsRoute(): SearchRoute.Results {
      return SearchRoute.Results(query = QUERY)
  }
  ```

  `graph/ResultsEntrySpec.kt`:
  ```kotlin
  package io.github.nakulov.strata.dagger.graph

  import androidx.compose.ui.test.ExperimentalTestApi
  import androidx.compose.ui.test.assertIsDisplayed
  import androidx.compose.ui.test.onNodeWithText
  import androidx.compose.ui.test.runComposeUiTest
  import io.github.nakulov.kotestkit.then
  import io.github.nakulov.kotestkit.`when`
  import io.github.nakulov.strata.dagger.fixture.SearchRoute
  import io.github.nakulov.strata.navigation.command.NavigationCommand
  import io.github.nakulov.strata.navigation.host.StrataNavHost
  import io.kotest.core.spec.IsolationMode
  import io.kotest.core.spec.style.BehaviorSpec
  import io.mockk.mockk
  import io.mockk.verifySequence
  import kotlinx.coroutines.Dispatchers
  import kotlinx.coroutines.ExperimentalCoroutinesApi
  import kotlinx.coroutines.test.UnconfinedTestDispatcher
  import kotlinx.coroutines.test.resetMain
  import kotlinx.coroutines.test.setMain

  // Экран целиком, как у пользователя: объявление → созданный модуль → компонент приложения → показ.
  // Отступление от KT-TEST-1 согласовано в плане: проверяется связка двух модулей, одного файла кода у неё нет.
  @OptIn(ExperimentalTestApi::class, ExperimentalCoroutinesApi::class)
  class ResultsEntrySpec : BehaviorSpec({
      isolationMode = IsolationMode.InstancePerRoot
      Dispatchers.setMain(UnconfinedTestDispatcher())
      afterSpec { Dispatchers.resetMain() }

      val probe = mockk<PartsProbe>(relaxUnitFun = true)
      val holder = makeResultsHolder(probe, logger = mockk(relaxUnitFun = true))

      given(name = "экран открыт") {
          `when` {
              runComposeUiTest {
                  setContent { StrataNavHost(holder) }
                  holder.execute(NavigationCommand.Push(route = makeResultsRoute()))
                  waitForIdle()
                  then(name = "показывает данные из маршрута") {
                      onNodeWithText(QUERY).assertIsDisplayed()
                  }
              }
          }
      }
      given(name = "экран снова в композиции: переход на другой экран и возврат") {
          `when` {
              runComposeUiTest {
                  setContent { StrataNavHost(holder) }
                  holder.execute(NavigationCommand.Push(route = makeResultsRoute()))
                  waitForIdle()
                  holder.execute(NavigationCommand.Push(route = SearchRoute.Home))
                  waitForIdle()
                  holder.back()
                  waitForIdle()
              }
              then {
                  // Общий объект и ViewModel прежние, View и Router новые. Лишний Router в середине: ядро даёт экрану
                  // новый навигатор, когда над ним открывается другой.
                  verifySequence {
                      probe.onCreated(SESSION_PART)
                      probe.onCreated(VIEW_PART)
                      probe.onCreated(VIEW_MODEL_PART)
                      probe.onCreated(ROUTER_PART)
                      probe.onCreated(ROUTER_PART)
                      probe.onCreated(VIEW_PART)
                      probe.onCreated(ROUTER_PART)
                  }
              }
          }
      }
  })
  ```

- [ ] 3. Запустить `./gradlew :strata-dagger:desktopTest --tests '*ResultsEntrySpec*'` — `BUILD SUCCESSFUL`
- [ ] 4. Повторная сборка: добавить в `graph/ResultsAppComponent.kt` перед `@Component(modules` строку `// Проверка повторной сборки.`, запустить `./gradlew :strata-dagger:kspTestKotlinDesktop --no-build-cache` — `BUILD SUCCESSFUL`, без «`ResultsEntryModule` could not be resolved»; строку убрать
- [ ] 5. Запустить `./gradlew :strata-dagger:check` — `BUILD SUCCESSFUL`
- [ ] 6. Коммит — тест и сборка вместе

### Задача 8: README
Тест: не применим — текст, проверки языка тоже.

- Создать: `strata-dagger/README.md`

- [ ] 1. Написать `strata-dagger/README.md`:
  ````markdown
  # strata-dagger

  > **В разработке.** Модуль ещё меняется: подключай его, только чтобы попробовать.

  Экран Strata на Dagger 2. Экран объявляется одной строкой, а его View, ViewModel, фичи и Router создаёт Dagger:

  ```kotlin
  @ScreenEntry
  internal val searchEntry = screenEntry<SearchRoute, SearchView, SearchViewModel>()
  ```

  По объявлению `strata-dagger-ksp` при сборке создаёт модуль Dagger. Имя модуля — из имени объявления:
  `searchEntry` → `SearchEntryModule`.

  ## Подключение

  Нужны плагин KSP и два артефакта. Сам Dagger и его процессор приходят вместе с ними:

  ```kotlin
  plugins {
      id("com.google.devtools.ksp") version "<версия>"
  }

  dependencies {
      implementation("io.github.nakulov.strata:strata-dagger:<версия>")
      ksp("io.github.nakulov.strata:strata-dagger-ksp:<версия>")
  }
  ```

  В KMP-модуле процессор подключается к каждой цели: `kspAndroid`, `kspDesktop`. Модуль с экранами компилируется под JVM 17
  или новее: `kotlin { jvmToolchain(17) }`.

  Если проект проверяет detekt, исключи папку `build/generated`: созданный код под стиль проекта не подстраивается.

  ## Экран

  Части экрана получают зависимости через `@Inject`:

  ```kotlin
  class SearchViewModel
  @Inject constructor(
      queryFeature: QueryFeature,
  ) : StrataViewModel<SearchViewState, SearchEvent, SearchActions, SearchRouter>(
      features = listOf(queryFeature),
      eventClass = SearchEvent::class,
  )
  ```

  `Navigator` и `StrataScreenLogger` может получить только Router. Экрану без навигации свой Router не нужен: укажи во
  ViewModel `NoNavigationRouter`.

  Объявление — свойство верхнего уровня, `internal` или `public`. Экрану, который открывается по двум маршрутам, нужны два
  объявления.

  ## Данные из маршрута

  Сам маршрут частям экрана не виден. Нужное из него достаёт `params`:

  ```kotlin
  @ScreenEntry
  internal val foundItemEntry = screenEntry<FoundItemRoute, FoundItemParams, FoundItemView, FoundItemViewModel>(
      params = { route -> FoundItemParams(route.id) },
  )
  ```

  `FoundItemParams` получает любая часть экрана через `@Inject`. После убийства процесса `params` вызывается снова, поэтому
  результат должен зависеть только от маршрута.

  ## Компонент приложения

  Модуль каждого экрана вписывается в `@Component`, а набор экранов передаётся в `Screens`:

  ```kotlin
  @Component(modules = [SearchEntryModule::class, FoundItemEntryModule::class])
  interface AppComponent {

      fun screens(): Set<ScreenFactory<*>>
  }

  val screens = Screens(appComponent.screens())
  ```

  - Модуль не вписан — приложение соберётся, а переход на этот экран закончится ошибкой «Экран не зарегистрирован в
    Screens».
  - Компонент приложения создаётся один раз: в `Application` или в `main`, не в Activity.

  ## Сколько живут части экрана

  | Часть                                   | Поворот | Экран закрыт | Убийство процесса |
  |-----------------------------------------|---------|--------------|-------------------|
  | ViewModel, фичи, объекты `@ScreenScope` | те же   | отпускаются  | создаются с нуля  |
  | View, Router                            | новые   | отпускаются  | создаются с нуля  |

  `@ScreenScope` — один объект на весь экран, например общий для двух фич. На View и Router его не ставь. С Router сборка
  упадёт, а с View пройдёт, но View переживёт поворот и останется со старыми данными.
  ````
- [ ] 2. Коммит

### Приёмка
- [ ] Запустить `./gradlew :strata-dagger:check :strata-dagger-ksp:check` — `BUILD SUCCESSFUL`
- [ ] Запустить `./gradlew build` — `BUILD SUCCESSFUL`
- [ ] Что даёт этот PR — проверено: `ResultsEntrySpec` зелёная
- [ ] Крайние случаи обработаны: чужой тип, несуществующий тип, аннотация не на объявлении, правка одного файла с `@Component`
- [ ] Критерии цели из «Обзора» — по пунктам; последний — «После завершения»
- [ ] Документация: `strata-dagger/README.md`

## Открыто
- Нет

## После завершения
- Ручная проверка до слияния long-ветки: Android-приложение на опубликованных артефактах.
  1. `./gradlew publishToMavenLocal`.
  2. Во временной папке — проект: приложение `app` и библиотеки `search` и `history`. `compileSdk` 37.1, `jvmToolchain(17)`, KSP 2.3.16, артефакты Strata — из `mavenLocal()`. В каждой библиотеке — экран с `@ScreenEntry` и свой `@Component` с `fun screens(): Set<ScreenFactory<*>>`; `app` складывает оба набора в `Screens(…)`. Ещё один `@Component` — в самом `app`: он подключает `SearchEntryModule` и `HistoryEntryModule` из библиотек, как в README.
  3. `./gradlew :app:assembleDebug` — `BUILD SUCCESSFUL`, без `Duplicate class`; файла `ScreenParts_Factory` в папках `build` этого проекта нет.
- На устройстве поворот и убийство процесса проверяет #281.
