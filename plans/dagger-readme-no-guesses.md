# По README strata-dagger экран на Dagger собирается без догадок

**Цель:** по `strata-dagger/README.md` приложение на Dagger собирается и работает без догадок об именах, пакетах и строках сборки.
**Архитектура:** меняется документация: в примерах появляются импорты, основной путь от подключения до Activity состоит из целых файлов. Код и публичный API Strata не меняются.
**Стек:** Kotlin 2.5.0, Android-плагин 9.5.3, Compose 1.13.0, Dagger 2.61, KSP 2.3.16.

---

## Ограничения
- Не трогать: код и публичный API `strata-*` — ошибка библиотеки, найденная по README, показывается пользователю, README под неё не подгоняется (журнал #409, пункт 6)
- Не трогать: `strata-core/README.md`, `strata-screen/README.md`, `strata-navigation/README.md` — недостающее пишется в `strata-dagger/README.md`
- Не трогать: `sample/windows/**/WindowsView.kt`, `PaneTestScreen.kt` — устаревший `BasicTextField` остаётся (пользователь, 2026-12-30)
- Временный проект и проект прохода — во временной папке, не в репозитории
- Настройки эмулятора не менять

## Обзор
- Что реализуется: правка `strata-dagger/README.md` и комментарии к номерам, которые он повторяет, в `StrataBuild.kt` и `gradle/libs.versions.toml`
- Какую проблему решает, что даёт: проход по README 2026-12-30 дал 11 догадок, часть из них роняла сборку. От этого зависит критерий эпика #10
- Как встраивается: порядок разделов README прежний
- Критерии цели:
  - код README дословно совпадает с кодом плана, который собран во временном проекте
  - свежий агент по README и артефактам собирает `assembleDebug` и `assembleRelease` без блокирующих догадок
  - на `Device34` в релизе работают переход через контракт и «назад», включённый переключатель переживает `adb shell am kill`

## Контекст
- Задействованные файлы:
  - `strata-dagger/README.md` — номера строк в плане на `99eece9a`
  - `build-logic/convention/src/main/kotlin/io/github/nakulov/strata/buildlogic/config/StrataBuild.kt:8` — `compileSdk` и `minSdk` модулей Strata
- Паттерны: `sample/dagger/catalog/**/product/router/ProductRouter.kt` — Router с контрактом; `sample/dagger/catalog/**/saving/ProductSaver.kt` — `Saver`; `sample/dagger/launch/**` — пустая фича Activity
- Зависимости: нет

## Структура файлов
- Изменить: `strata-dagger/README.md` — примеры и требования к проекту
- Изменить: `build-logic/convention/src/main/kotlin/io/github/nakulov/strata/buildlogic/config/StrataBuild.kt:8` — комментарии, что номера SDK повторяет README
- Изменить: `gradle/libs.versions.toml:3` — комментарий, что номера Kotlin, Android-плагина и Compose повторяет README

## Прогресс
- Номера строк README — на `99eece9a`; после первой правки они сдвигаются, поэтому место ищи по тексту и заголовку раздела.
- `[x]` — сразу после завершения; ➕ — новая задача (только с согласия пользователя); ⚠️ — проблема или блокер.
- Отклонение от объёма — обнови план. Всё — не молча: сообщай пользователю.
- План синхронен с фактической работой.

## Обзор решения
- Подходы: из груминга — «импорты в каждом примере, основной путь целыми файлами»
- Решения:
  - каждый пример Kotlin начинается с импортов из Strata, Dagger и Android — рецепт копируется целиком; свои классы не импортируются, продолжение соседнего блока показывает только новые импорты
  - первый экран — переключатель с `SearchSaver` вместо поля ввода: текст из фичи отстаёт от быстрого ввода, а `BasicTextField` устарел
  - поле состояния — `isInStockOnly`, а не `inStockOnly` из груминга — KT-NAME-7; изменено при плане, 2026-12-30
  - код README — по кодстайлу Kotlin, включая файлы сборки: литералы с именем параметра (KT-FUN-4), `CategoryParams` по KT-FMT-1, `getScreens()` по KT-NAME-9; изменено при плане, 2026-12-30 (груминг: у остальных рецептов — только импорты)
  - комментарий и у `ANDROID_MIN_SDK`: README называет оба номера; добавлено при плане, 2026-12-30
  - README называет версии Kotlin и Android-плагина, комментарий о них — в `gradle/libs.versions.toml`: без номеров их пришлось бы угадывать; добавлено по ревью плана, 2026-12-30; номер Compose — в том же комментарии: README называет и его, добавлено по ревью кода, 2026-12-30
  - один `AppComponent` на README — второй в том же пакете даёт ошибку сборки
  - у `LaunchActivity` пустая `LaunchFeature` — STRATA-SCREEN-8
- Как вписывается в систему: README остаётся единственной документацией `strata-dagger`
- Обратная совместимость: не нужна — код не меняется
- Запасной: нет — вариант один, меняется текст
- Отклонено:
  - таблица «имя → пакет» — рецепт не скопировать целиком, функции-расширения легко пропустить
  - импорты только в местах из #409 — в остальных рецептах их по-прежнему нет
  - `TextFieldState` в первом экране — три понятия Compose не про Strata, текст хранится дважды
  - требования к SDK только списком — не видно, куда вписать строку
  - два куска `AppComponent` с пометкой «тот же» — копируют оба
  - пустой список догадок как критерий — у каждого нового агента свои вопросы

## Технические детали
- Структуры данных и изменения: нет
- Параметры и форматы: `compileSdk` 37.1, `minSdk` 24 — как в `StrataBuild.kt:8`
- Поток обработки: нет
- Проверено опытом при плане, 2026-12-30, на артефактах `publishToMavenLocal` с `99eece9a`: блоки кода этого плана извлечены во временный проект и собраны
  - основной путь — `assembleDebug` и `assembleRelease` с R8; Android-цель в KMP-модуле задаёт блок `android { }` внутри `kotlin { }`
  - рецепты — `assembleDebug` вместе с графом Dagger; классы, которых нет в README, заменены заглушками. У `SearchViewModel` из «Экрана» и у `ScanContract` тело дописано: в README это фрагменты
  - релиз на `Device34` — переход через контракт и «назад» работают, переключатель пережил `am kill`
  - без импорта `@StrataApp` — только `'StrataAppModule' could not be resolved`; без плагина `.app` — `Unresolved reference 'dagger'` на каждом импорте, поэтому в совете только импорт

## Состав работ
**Шаги реализации** (в этой кодовой базе):
- PR 1: README `strata-dagger` ведёт от подключения до работающего приложения
  - [x] Задача 1: Номера версий связаны с README
  - [x] Задача 2: Подключение показывает файлы сборки целиком
  - [x] Задача 3: Первый экран — переключатель с сохранением
  - [x] Задача 4: Контракты показывают переход целиком
  - [x] Задача 5: Один компонент приложения и запуск Activity
  - [x] Задача 6: Импорты в остальных рецептах
  - [x] Приёмка

## PR 1: README `strata-dagger` ведёт от подключения до работающего приложения
**Объём:** `strata-dagger/README.md` — примеры; `StrataBuild.kt`, `gradle/libs.versions.toml` — комментарии, что номера повторяет README; ≈ 3 файла

### Задача 1: Номера версий связаны с README
- Изменить: `build-logic/convention/src/main/kotlin/io/github/nakulov/strata/buildlogic/config/StrataBuild.kt:8` — `compileSdk` и `minSdk`
- Изменить: `gradle/libs.versions.toml:3` — Kotlin, Android-плагин и Compose

Тест: не применим — меняются только комментарии.

- [x] 1. Заменить строки 8–12:
  ```text
      // Номера compileSdk и minSdk повторяет strata-dagger/README.md: их требует Compose, меняются вместе с ним.
      const val ANDROID_COMPILE_SDK = 37
      const val ANDROID_COMPILE_SDK_MINOR = 1
      // Приложения sample тестируются на последней платформе — без минорной версии.
      const val ANDROID_TARGET_SDK = 37
      // Номер — и в strata-dagger/README.md.
      const val ANDROID_MIN_SDK = 24
  ```
- [x] 2. В `gradle/libs.versions.toml` перед строкой 3 (`kotlin = "2.5.0"`) вставить строку:
  ```text
  # Номера kotlin, agp и compose-multiplatform — и в strata-dagger/README.md.
  ```
- [x] 3. Запустить `./gradlew :strata-dagger:compileKotlinDesktop` — `BUILD SUCCESSFUL`: build-logic и каталог версий читаются
- [x] 4. Коммит

### Задача 2: Подключение показывает файлы сборки целиком
- Изменить: `strata-dagger/README.md:3` — вступление
- Изменить: `strata-dagger/README.md:16` — раздел «Подключение»

Тест: не применим — документация. Код проверен сборкой при плане.

- [x] 1. Блок кода во вступлении (строки 5–8) заменить на:

```kotlin
import io.github.nakulov.strata.dagger.entry.ScreenEntry
import io.github.nakulov.strata.dagger.entry.createScreenEntry

@ScreenEntry
internal val searchEntry = createScreenEntry<SearchRoute, SearchView, SearchViewModel>()
```

- [x] 2. Строки 18–39 (от «Модулю экранов нужен один плагин.» до пункта про плагины Kotlin включительно) заменить на:

````markdown
Модулю экранов нужен один плагин Strata. Библиотеку, KSP, Dagger и его процессор он подключает сам — ко всем платформам
и к тестам. `build.gradle.kts` модуля целиком:

```kotlin
plugins {
    id(/* id = */ "org.jetbrains.kotlin.multiplatform") version "<версия Kotlin>"
    id(/* id = */ "org.jetbrains.kotlin.plugin.compose") version "<версия Kotlin>"
    id(/* id = */ "org.jetbrains.kotlin.plugin.serialization") version "<версия Kotlin>"
    id(/* id = */ "com.android.kotlin.multiplatform.library") version "<версия Android-плагина>"
    id(/* id = */ "io.github.nakulov.strata.dagger") version "<версия Strata>"
}

kotlin {
    jvmToolchain(jdkVersion = 17)
    jvm(name = "desktop")
    android {
        namespace = "com.example.search"
        compileSdk {
            version = release(version = 37) { minorApiLevel = 1 }
        }
        minSdk = 24
    }
    sourceSets {
        commonMain.dependencies {
            implementation(dependencyNotation = "org.jetbrains.compose.foundation:foundation:<версия Compose>")
        }
    }
}
```

Модулю приложения — другой:

```kotlin
plugins {
    id(/* id = */ "com.android.application") version "<версия Android-плагина>"
    id(/* id = */ "org.jetbrains.kotlin.plugin.compose") version "<версия Kotlin>"
    id(/* id = */ "io.github.nakulov.strata.dagger.app") version "<версия Strata>"
}

android {
    namespace = "com.example.app"
    compileSdk {
        version = release(version = 37) { minorApiLevel = 1 }
    }
    defaultConfig {
        applicationId = "com.example.app"
        minSdk = 24
    }
}

kotlin {
    jvmToolchain(jdkVersion = 17)
}

dependencies {
    implementation(project(path = ":search"))
}
```

- `compileSdk` — не ниже 37.1, `minSdk` — не ниже 24: этого требует Compose 1.13.0, на котором собрана Strata.
  Платформу 37.1 Android-плагин скачает сам.
- Strata собрана на Kotlin 2.5.0 и Android-плагине 9.5.3.
- `org.jetbrains.kotlin.plugin.compose` нужен для View, `org.jetbrains.kotlin.plugin.serialization` — для маршрутов
  и `Saver`. Приложению нужен первый, если View его Activity лежит в нём.
````

- [x] 3. Строку 45 заменить на:

```markdown
- Модуль с экранами компилируется под JVM 17 или новее: `kotlin { jvmToolchain(jdkVersion = 17) }`.
```

- [x] 4. Коммит

### Задача 3: Первый экран — переключатель с сохранением
- Изменить: `strata-dagger/README.md:49` — раздел «Первый экран целиком»

Тест: не применим — документация. Код проверен сборкой при плане.

- [x] 1. Строку 51 заменить на:

```markdown
Экран поиска с переключателем «Только в наличии». Фича сохраняет его через `Saver`, поэтому он переживает и убийство
процесса. Классы показаны одним блоком, в проекте у каждого свой файл. Импортов своих классов в примерах нет: они
зависят от твоих пакетов. Фича:
```

- [x] 2. Блок кода фичи (строки 53–101) заменить на:

```kotlin
import io.github.nakulov.strata.core.Feature
import io.github.nakulov.strata.core.Reducer
import io.github.nakulov.strata.core.action.Action
import io.github.nakulov.strata.core.action.Wish
import io.github.nakulov.strata.core.actor.Actor
import io.github.nakulov.strata.core.actor.PassThroughHandler
import io.github.nakulov.strata.core.saving.Saver
import io.github.nakulov.strata.screen.news.NoNavigation
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.serializer
import javax.inject.Inject

data class SearchState(
    val isInStockOnly: Boolean = false,
)

sealed interface SearchAction : Action {

    data object ToggleInStock : SearchAction, Wish
}

class SearchActor
@Inject constructor() : Actor<SearchAction, SearchState, SearchAction>() {

    init {
        handle<SearchAction.ToggleInStock>(PassThroughHandler())
    }
}

class SearchReducer
@Inject constructor() : Reducer<SearchState, SearchAction> {

    override fun reduce(state: SearchState, effect: SearchAction): SearchState {
        return when (effect) {
            is SearchAction.ToggleInStock -> state.copy(isInStockOnly = !state.isInStockOnly)
        }
    }
}

@Serializable
data class SearchSaved(
    @SerialName("is_in_stock_only")
    val isInStockOnly: Boolean,
)

class SearchSaver
@Inject constructor() : Saver<SearchState, SearchSaved>(serializer<SearchSaved>()) {

    override fun save(state: SearchState): SearchSaved {
        return SearchSaved(isInStockOnly = state.isInStockOnly)
    }

    override fun restore(initial: SearchState, saved: SearchSaved): SearchState {
        return initial.copy(isInStockOnly = saved.isInStockOnly)
    }
}

class SearchFeature
@Inject constructor(
    actor: SearchActor,
    reducer: SearchReducer,
    saver: SearchSaver,
) : Feature<SearchAction, SearchState, SearchAction, NoNavigation>(
    initialState = SearchState(),
    actor = actor,
    reducer = reducer,
    saver = saver,
)
```

- [x] 3. Блок кода экрана (строки 105–165) заменить на:

```kotlin
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import io.github.nakulov.strata.core.accept
import io.github.nakulov.strata.dagger.entry.ScreenEntry
import io.github.nakulov.strata.dagger.entry.createScreenEntry
import io.github.nakulov.strata.navigation.Route
import io.github.nakulov.strata.screen.news.NoEvents
import io.github.nakulov.strata.screen.news.NoNavigationRouter
import io.github.nakulov.strata.screen.view.StrataView
import io.github.nakulov.strata.screen.view.ViewActions
import io.github.nakulov.strata.screen.view.ViewState
import io.github.nakulov.strata.screen.viewmodel.StrataViewModel
import io.github.nakulov.strata.screen.viewmodel.viewStateOf
import kotlinx.coroutines.flow.StateFlow
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import javax.inject.Inject

@Serializable
@SerialName("search")
data object SearchRoute : Route

data class SearchViewState(
    val isInStockOnly: Boolean,
) : ViewState

interface SearchActions : ViewActions {

    fun toggleInStock()
}

class SearchViewModel
@Inject constructor(
    private val search: SearchFeature,
) : StrataViewModel<SearchViewState, NoEvents, SearchActions, NoNavigationRouter>(
    features = listOf(search),
    eventClass = NoEvents::class,
),
    SearchActions {

    override val viewState: StateFlow<SearchViewState> = viewStateOf(search) { state ->
        SearchViewState(isInStockOnly = state.isInStockOnly)
    }

    override val actions: SearchActions
        get() = this

    override fun toggleInStock() {
        search.accept(SearchAction.ToggleInStock)
    }
}

class SearchView
@Inject constructor() : StrataView<SearchViewState, NoEvents, SearchActions>() {

    @Composable
    override fun Content(state: SearchViewState, actions: SearchActions) {
        val answer = if (state.isInStockOnly) "да" else "нет"
        BasicText(
            text = "Только в наличии: $answer",
            modifier = Modifier.safeDrawingPadding()
                .clickable { actions.toggleInStock() },
        )
    }
}

@ScreenEntry
internal val searchEntry = createScreenEntry<SearchRoute, SearchView, SearchViewModel>()
```

- [x] 4. Строку 171 заменить на:

```markdown
Дальше экрану нужны [компонент приложения](#компонент-приложения) и [Activity](#activity). Этому экрану хватит
`LaunchActivity` из конца раздела об Activity.
```

- [x] 5. Коммит

### Задача 4: Контракты показывают переход целиком
- Изменить: `strata-dagger/README.md:323` — раздел «Контракты»

Тест: не применим — документация. Код проверен сборкой при плане.

- [x] 1. Блок `@ContractEntry` (строки 328–333) заменить на:

```kotlin
import io.github.nakulov.strata.dagger.contract.ContractEntry

@ContractEntry
internal fun createSearchContract(): SearchContract {
    return SearchContract { _ -> SearchRoute }
}
```

- [x] 2. Строки 337–349 (от «Поэтому интерфейс контракта» до конца блока `SearchContract`) заменить на:

````markdown
Поэтому интерфейс контракта лежит в отдельном api-модуле. Плагин Strata ему не нужен, только навигация:

```kotlin
plugins {
    id(/* id = */ "org.jetbrains.kotlin.multiplatform") version "<версия Kotlin>"
    id(/* id = */ "com.android.kotlin.multiplatform.library") version "<версия Android-плагина>"
}

kotlin {
    jvmToolchain(jdkVersion = 17)
    jvm(name = "desktop")
    android {
        namespace = "com.example.search.api"
        compileSdk {
            version = release(version = 37) { minorApiLevel = 1 }
        }
        minSdk = 24
    }
    sourceSets {
        commonMain.dependencies {
            api(dependencyNotation = "io.github.nakulov.strata:strata-navigation:<версия Strata>")
        }
    }
}
```

```kotlin
import io.github.nakulov.strata.navigation.contract.ScreenContract

fun interface SearchContract : ScreenContract<Unit>
```

Модуль экрана и модуль, который его открывает, подключают api-модуль:
`commonMain.dependencies { implementation(project(path = ":search-api")) }`.

Например, каталог открывает поиск. Действие доходит до `preProcessor` фичи, он отправляет News, а Router по ней
открывает маршрут из контракта:

```kotlin
import io.github.nakulov.strata.core.Feature
import io.github.nakulov.strata.core.action.Action
import io.github.nakulov.strata.core.action.Wish
import io.github.nakulov.strata.core.actor.Actor
import io.github.nakulov.strata.core.actor.PassThroughHandler
import io.github.nakulov.strata.core.processor.createReactions
import io.github.nakulov.strata.navigation.command.NavigationCommand
import io.github.nakulov.strata.navigation.contract.createRoute
import io.github.nakulov.strata.navigation.holder.Navigator
import io.github.nakulov.strata.screen.log.StrataScreenLogger
import io.github.nakulov.strata.screen.news.NavigationNews
import io.github.nakulov.strata.screen.news.Router
import io.github.nakulov.strata.screen.view.ViewActions
import javax.inject.Inject

data object CatalogState

sealed interface CatalogAction : Action {

    data object OpenSearch : CatalogAction, Wish
}

sealed interface CatalogNavigation : NavigationNews {

    data object OpenSearch : CatalogNavigation
}

class CatalogActor
@Inject constructor() : Actor<CatalogAction, CatalogState, CatalogAction>() {

    init {
        handle<CatalogAction.OpenSearch>(PassThroughHandler())
    }
}

class CatalogFeature
@Inject constructor(
    actor: CatalogActor,
) : Feature<CatalogAction, CatalogState, CatalogAction, CatalogNavigation>(
    initialState = CatalogState,
    actor = actor,
    reducer = { state, _ -> state },
    preProcessor = createReactions {
        on<CatalogAction.OpenSearch> { _, _ -> out(CatalogNavigation.OpenSearch) }
    },
)

interface CatalogActions : ViewActions {

    fun openSearch()
}

class CatalogRouter
@Inject constructor(
    private val navigator: Navigator,
    private val search: SearchContract,
    logger: StrataScreenLogger,
) : Router<CatalogNavigation, CatalogActions>(navigationClass = CatalogNavigation::class, logger) {

    override fun onNavigation(news: CatalogNavigation) {
        when (news) {
            is CatalogNavigation.OpenSearch -> {
                navigator.execute(NavigationCommand.Push(route = search.createRoute()))
            }
        }
    }
}
```

Остальное — как у [первого экрана](#первый-экран-целиком), только вместо `NoNavigationRouter` стоит `CatalogRouter`:

```kotlin
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import io.github.nakulov.strata.core.accept
import io.github.nakulov.strata.dagger.entry.ScreenEntry
import io.github.nakulov.strata.dagger.entry.createScreenEntry
import io.github.nakulov.strata.navigation.Route
import io.github.nakulov.strata.screen.news.NoEvents
import io.github.nakulov.strata.screen.view.StrataView
import io.github.nakulov.strata.screen.view.ViewState
import io.github.nakulov.strata.screen.viewmodel.StrataViewModel
import io.github.nakulov.strata.screen.viewmodel.viewStateOf
import kotlinx.coroutines.flow.StateFlow
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import javax.inject.Inject

@Serializable
@SerialName("catalog")
data object CatalogRoute : Route

data object CatalogViewState : ViewState

class CatalogViewModel
@Inject constructor(
    private val catalog: CatalogFeature,
) : StrataViewModel<CatalogViewState, NoEvents, CatalogActions, CatalogRouter>(
    features = listOf(catalog),
    eventClass = NoEvents::class,
),
    CatalogActions {

    override val viewState: StateFlow<CatalogViewState> = viewStateOf(catalog) { _ -> CatalogViewState }

    override val actions: CatalogActions
        get() = this

    override fun openSearch() {
        catalog.accept(CatalogAction.OpenSearch)
    }
}

class CatalogView
@Inject constructor() : StrataView<CatalogViewState, NoEvents, CatalogActions>() {

    @Composable
    override fun Content(state: CatalogViewState, actions: CatalogActions) {
        BasicText(
            text = "Открыть поиск",
            modifier = Modifier.safeDrawingPadding()
                .clickable { actions.openSearch() },
        )
    }
}

@ScreenEntry
internal val catalogEntry = createScreenEntry<CatalogRoute, CatalogView, CatalogViewModel>()
```

Приложение подключает оба модуля экранов: `implementation(project(path = ":catalog"))` и
`implementation(project(path = ":search"))`.
````

- [x] 3. Коммит

### Задача 5: Один компонент приложения и запуск Activity
- Изменить: `strata-dagger/README.md:358` — раздел «Компонент приложения»
- Изменить: `strata-dagger/README.md:387` — раздел «Activity»
- Изменить: `strata-dagger/README.md:691` — совет об ошибке Dagger

Тест: не применим — документация. Код проверен сборкой при плане.

- [x] 1. Строки 363–378 (от блока `AppComponent` до конца блока `rememberStack`) заменить на:

````markdown
```kotlin
import dagger.Component
import io.github.nakulov.strata.dagger.activity.ActivityFactories
import io.github.nakulov.strata.dagger.app.StrataApp

@StrataApp
@Component(modules = [StrataAppModule::class])
interface AppComponent {

    fun getActivityFactories(): ActivityFactories
}
```

`StrataAppModule` создаётся в пакете компонента, импорт ему не нужен. Методы компонента зависят от того, чем приложение
открывает экраны. Нужны несколько — добавь их в тот же компонент:

| Чем открываются экраны                                   | Метод компонента                                  |
|----------------------------------------------------------|---------------------------------------------------|
| [Activity на Dagger](#activity)                          | `fun getActivityFactories(): ActivityFactories`   |
| Окно desktop, Compose или Activity без `InjectedActivity` | `fun getMainStack(): StackFactory<MainStack>`     |
| [Другой стек](#несколько-стеков), например `FilterStack` | `fun getFilterStack(): StackFactory<FilterStack>` |

`StackFactory` и `MainStack` лежат в `io.github.nakulov.strata.dagger.stack`.

Стек хранит его владелец — Activity или окно: повторный вызов отдаёт тот же стек, поворот его не меняет.
[Activity на Dagger](#activity) находит свой стек сама. В Compose, например в окне desktop:

```kotlin
import io.github.nakulov.strata.dagger.stack.rememberStack
import io.github.nakulov.strata.navigation.host.StrataNavHost
import io.github.nakulov.strata.navigation.host.rememberNavigationHolder

val stack = rememberStack(appComponent.getMainStack())
StrataNavHost(rememberNavigationHolder(stack.screens, SearchRoute))
```
````

- [x] 2. Строки 389–400 (от «ViewModel, Router и View самой Activity» до конца блока первой `SearchActivity`) заменить на текст и блок:

```markdown
ViewModel, Router и View самой Activity тоже создаёт Dagger. `Search…` в примерах ниже — части самой Activity, а не
[первого экрана](#первый-экран-целиком): у неё свой `SearchRouter`, а `SearchView` получает `StackSlot` и рисует в нём
стек. Нужно только показать стек — возьми `LaunchActivity` из конца раздела.
```

```kotlin
import io.github.nakulov.strata.dagger.activity.ActivityEntry
import io.github.nakulov.strata.dagger.activity.InjectedActivity
import io.github.nakulov.strata.navigation.Route
import io.github.nakulov.strata.screen.news.NoEvents

@ActivityEntry
class SearchActivity :
    InjectedActivity<SearchViewState, NoEvents, SearchActions, SearchRouter, SearchView, SearchViewModel>(
        SearchViewModel::class,
    ) {

    override val startRoute: Route = SearchRoute
}
```

- [x] 3. Строки 402–420 (от «Граф Activity получает» до конца блока `SearchApplication`) заменить на:

````markdown
Граф Activity получает из `Application`. [Компонент приложения](#компонент-приложения) отдаёт `ActivityFactories`,
а `Application` реализует `InjectedApplication`:

```kotlin
import android.app.Application
import io.github.nakulov.strata.dagger.activity.ActivityFactories
import io.github.nakulov.strata.dagger.activity.InjectedApplication

class SearchApplication :
    Application(),
    InjectedApplication {

    override val activityFactories: ActivityFactories by lazy {
        DaggerAppComponent.create()
            .getActivityFactories()
    }
}
```

`Application` и Activity, с которой начинается приложение, указывают в `AndroidManifest.xml`:

```xml
<manifest xmlns:android="http://schemas.android.com/apk/res/android">
    <application android:name=".SearchApplication">
        <activity
            android:name=".LaunchActivity"
            android:exported="true">
            <intent-filter>
                <action android:name="android.intent.action.MAIN" />
                <category android:name="android.intent.category.LAUNCHER" />
            </intent-filter>
        </activity>
    </application>
</manifest>
```
````

- [x] 4. Блок `createParams` (строки 430–434) заменить на:

```kotlin
import android.content.Intent

override fun createParams(intent: Intent): SearchParams {
    return SearchParams(
        query = intent.dataString
            .orEmpty(),
    )
}
```

- [x] 5. Блок второй `SearchActivity` (строки 443–456) заменить на:

```kotlin
import io.github.nakulov.strata.dagger.activity.ActivityEntry
import io.github.nakulov.strata.dagger.activity.InjectedActivity
import io.github.nakulov.strata.navigation.Route
import io.github.nakulov.strata.navigation.contract.createRoute
import io.github.nakulov.strata.screen.news.NoEvents
import javax.inject.Inject

@ActivityEntry
class SearchActivity :
    InjectedActivity<SearchViewState, NoEvents, SearchActions, SearchRouter, SearchView, SearchViewModel>(
        SearchViewModel::class,
    ) {

    override val startRoute: Route
        get() = search.createRoute()

    @Inject
    lateinit var search: SearchContract
}
```

- [x] 6. Строки 464–514 (от «Activity, у которой нет своего состояния» до конца блока `LaunchActivity`) заменить на:

````markdown
Activity, у которой нет своего состояния, только показывает стек. View, ViewModel и фича ей всё равно нужны, фича —
пустая:

```kotlin
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import io.github.nakulov.strata.core.Feature
import io.github.nakulov.strata.core.action.Action
import io.github.nakulov.strata.core.actor.Actor
import io.github.nakulov.strata.dagger.activity.ActivityEntry
import io.github.nakulov.strata.dagger.activity.InjectedActivity
import io.github.nakulov.strata.navigation.Route
import io.github.nakulov.strata.screen.news.NoEvents
import io.github.nakulov.strata.screen.news.NoNavigation
import io.github.nakulov.strata.screen.news.NoNavigationRouter
import io.github.nakulov.strata.screen.view.NoActions
import io.github.nakulov.strata.screen.view.StackSlot
import io.github.nakulov.strata.screen.view.StrataView
import io.github.nakulov.strata.screen.view.ViewState
import io.github.nakulov.strata.screen.viewmodel.StrataViewModel
import io.github.nakulov.strata.screen.viewmodel.viewStateOf
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject

data object LaunchState

sealed interface LaunchAction : Action

class LaunchActor
@Inject constructor() : Actor<LaunchAction, LaunchState, LaunchAction>()

class LaunchFeature
@Inject constructor(
    actor: LaunchActor,
) : Feature<LaunchAction, LaunchState, LaunchAction, NoNavigation>(
    initialState = LaunchState,
    actor = actor,
    reducer = { state, _ -> state },
)

data object LaunchViewState : ViewState

class LaunchViewModel
@Inject constructor(
    launch: LaunchFeature,
) : StrataViewModel<LaunchViewState, NoEvents, NoActions, NoNavigationRouter>(
    features = listOf(launch),
    eventClass = NoEvents::class,
) {

    override val viewState: StateFlow<LaunchViewState> = viewStateOf(launch) { _ -> LaunchViewState }

    override val actions: NoActions = NoActions
}

class LaunchView
@Inject constructor(
    private val stack: StackSlot,
) : StrataView<LaunchViewState, NoEvents, NoActions>() {

    @Composable
    override fun Content(state: LaunchViewState, actions: NoActions) {
        stack.Content(Modifier)
    }
}

@ActivityEntry
class LaunchActivity :
    InjectedActivity<LaunchViewState, NoEvents, NoActions, NoNavigationRouter, LaunchView, LaunchViewModel>(
        LaunchViewModel::class,
    ) {

    override val startRoute: Route = SearchRoute
}
```
````

- [x] 7. Строку 691 заменить на:

```markdown
Рядом может быть сообщение Dagger о том, что `StrataAppModule` не найден. Это следствие: сначала исправь ошибку Strata.
Ошибки Strata в выводе нет — проверь импорт `@StrataApp`: без него Strata компонент не видит.
```

- [x] 8. Коммит

### Задача 6: Импорты в остальных рецептах
- Изменить: `strata-dagger/README.md:177` — «Экран», «Данные из маршрута», «Свой класс экрана», «Контейнер», «Экран с данными контейнера», «Модули экрана»
- Изменить: `strata-dagger/README.md:520` — «Маршрут в другую Activity», «Несколько стеков», «Общие объекты стека», «Граф в тесте», «Релизная сборка»

Тест: не применим — документация. Код проверен сборкой при плане.

Блок в README заменить на блок из шага. Меняются импорты, а в шагах 6, 12 и 13 — ещё и запись по кодстайлу Kotlin.

- [x] 1. «Экран» (строки 177–185):

```kotlin
import io.github.nakulov.strata.screen.viewmodel.StrataViewModel
import javax.inject.Inject

class SearchViewModel
@Inject constructor(
    queryFeature: QueryFeature,
) : StrataViewModel<SearchViewState, SearchEvent, SearchActions, SearchRouter>(
    features = listOf(queryFeature),
    eventClass = SearchEvent::class,
)
```

- [x] 2. «Данные из маршрута» (строки 197–202):

```kotlin
import io.github.nakulov.strata.dagger.entry.ScreenEntry
import io.github.nakulov.strata.dagger.entry.createScreenEntry

@ScreenEntry
internal val foundItemEntry = createScreenEntry<FoundItemRoute, FoundItemParams, FoundItemView, FoundItemViewModel>(
    paramsFunction = { route -> FoundItemParams(route.id) },
)
```

- [x] 3. «Свой класс экрана» (строки 212–229):

```kotlin
import io.github.nakulov.strata.dagger.entry.ScreenEntry
import io.github.nakulov.strata.dagger.entry.createCustomScreenEntry
import io.github.nakulov.strata.dagger.screen.InjectedScreen
import io.github.nakulov.strata.dagger.screen.ScreenParts
import javax.inject.Inject

class SearchScreen
@Inject constructor(
    parts: ScreenParts<SearchView, SearchViewModel, SearchRouter>,
    analytics: Analytics,
) : InjectedScreen<SearchViewState, SearchEvent, SearchActions, SearchRouter, SearchViewModel>(
    viewModelClass = SearchViewModel::class,
    parts,
) {

    init {
        analytics.onScreenShown(name = "search")
    }
}

@ScreenEntry
internal val searchEntry = createCustomScreenEntry<SearchRoute, SearchScreen>()
```

- [x] 4. «Контейнер», первый блок (строки 241–255):

```kotlin
import io.github.nakulov.strata.dagger.container.ContainerStacks
import io.github.nakulov.strata.dagger.entry.ScreenEntry
import io.github.nakulov.strata.dagger.entry.createContainerEntry
import io.github.nakulov.strata.navigation.Route
import io.github.nakulov.strata.navigation.contract.createRoute
import javax.inject.Inject

class HomeStacks
@Inject constructor(
    private val search: SearchContract,
    private val favorites: FavoritesContract,
) : ContainerStacks<HomeRoute> {

    override fun createStartRoutes(route: HomeRoute): List<Route> {
        return listOf(search.createRoute(), favorites.createRoute())
    }
}

@ScreenEntry
internal val homeEntry = createContainerEntry<HomeRoute, HomeStacks, HomeView, HomeViewModel>()
```

- [x] 5. «Контейнер», второй блок (строки 272–275):

```kotlin
import io.github.nakulov.strata.dagger.entry.ScreenEntry
import io.github.nakulov.strata.dagger.entry.createCustomContainerEntry

@ScreenEntry
internal val homeEntry = createCustomContainerEntry<HomeRoute, HomeStacks, HomeScreen>()
```

- [x] 6. «Экран с данными контейнера» (строки 281–289):

```kotlin
import io.github.nakulov.strata.core.FeatureHandle
import io.github.nakulov.strata.dagger.entry.ScreenEntry
import io.github.nakulov.strata.dagger.entry.createNestedScreenEntry

class CategoryParams(
    val handle: FeatureHandle<FilterAction, FilterState>,
)

@ScreenEntry
internal val categoryEntry =
    createNestedScreenEntry<CategoryRoute, FilterViewModel, CategoryParams, CategoryView, CategoryViewModel>(
        paramsFunction = { _, filter -> CategoryParams(filter.handle) },
    )
```

- [x] 7. «Модули экрана» (строки 303–306):

```kotlin
import io.github.nakulov.strata.dagger.entry.ScreenEntry
import io.github.nakulov.strata.dagger.entry.createScreenEntry

@ScreenEntry(modules = [SearchFormatModule::class])
internal val searchEntry = createScreenEntry<SearchRoute, SearchView, SearchViewModel>()
```

- [x] 8. «Маршрут в другую Activity», первый блок (строки 520–525):

```kotlin
import android.content.Intent
import io.github.nakulov.strata.dagger.entry.ScreenEntry
import io.github.nakulov.strata.dagger.entry.createActivityRouteEntry

@ScreenEntry
internal val settingsEntry = createActivityRouteEntry<SettingsRoute>(
    intentFunction = { context, _ -> Intent(context, SettingsActivity::class.java) },
)
```

- [x] 9. «Маршрут в другую Activity», второй блок (строки 530–536):

```kotlin
import androidx.activity.result.contract.ActivityResultContract
import io.github.nakulov.strata.dagger.entry.ScreenEntry
import io.github.nakulov.strata.dagger.entry.createActivityRouteEntry
import javax.inject.Inject

class ScanContract
@Inject constructor() : ActivityResultContract<ScanRoute, ScanResult>()

@ScreenEntry
internal val scanEntry = createActivityRouteEntry<ScanRoute, ScanResult, ScanContract>()
```

- [x] 10. «Несколько стеков», оба блока (строки 545–550 и 554–556), фраза между ними остаётся:

```kotlin
import io.github.nakulov.strata.dagger.entry.ScreenEntry
import io.github.nakulov.strata.dagger.entry.createScreenEntry
import io.github.nakulov.strata.dagger.stack.Stack

interface FilterStack : Stack

@ScreenEntry(stack = FilterStack::class)
internal val filterEntry = createScreenEntry<FilterRoute, FilterView, FilterViewModel>()
```

```kotlin
import io.github.nakulov.strata.dagger.stack.StackFactory

fun getFilterStack(): StackFactory<FilterStack>
```

- [x] 11. «Общие объекты стека», оба блока (строки 570–582 и 591–594):

```kotlin
import io.github.nakulov.strata.dagger.stack.StackLifecycle
import io.github.nakulov.strata.dagger.stack.StackScope
import javax.inject.Inject

@StackScope
class SearchSession
@Inject constructor(
    private val client: SearchClient,
    lifecycle: StackLifecycle,
) {

    init {
        lifecycle.onClose { client.disconnect() }
    }
}
```

```kotlin
import io.github.nakulov.strata.dagger.stack.Stack
import io.github.nakulov.strata.dagger.stack.StackModules

@StackModules(SearchClientModule::class)
interface FilterStack : Stack
```

- [x] 12. «Граф в тесте» (строки 612–618):

```kotlin
import dagger.Component
import io.github.nakulov.strata.navigation.screen.ScreenFactory

@Component(modules = [SearchEntryModule::class])
interface SearchTestComponent {

    fun getScreens(): Set<ScreenFactory<*>>
}
```

- [x] 13. «Релизная сборка» (строки 624–633):

```kotlin
android {
    buildTypes {
        release {
            isMinifyEnabled = true
            proguardFiles(getDefaultProguardFile(/* name = */ "proguard-android-optimize.txt"))
        }
    }
}
```

- [x] 14. Коммит

### Приёмка
- [x] Запустить `./gradlew build` — `BUILD SUCCESSFUL`
- [x] Запустить `./gradlew publishToMavenLocal` — `BUILD SUCCESSFUL`
- [x] Каждый блок кода и текст из задач 2–6 стоит в `strata-dagger/README.md` дословно, соседние абзацы не задеты — сверить `git diff 99eece9a -- strata-dagger/README.md` с планом
- [x] Ссылки внутри `strata-dagger/README.md` ведут на существующие заголовки
- [x] ✋ вручную, до слияния: проход свежего агента по README — «После завершения», пункт 1 — ✋ вручную: не автоматизируется, проверяет человек
- [x] ✋ вручную, до слияния: релиз из прохода на `Device34` — «После завершения», пункт 2 — ✋ вручную: не автоматизируется, проверяет человек
- [x] Критерии цели из «Обзора» — по пунктам: первый выполнен, второй и третий ещё не проверены — ✋ вручную: не автоматизируется, проверяет человек

## Открыто
- Нет

## После завершения
Оба пункта — до слияния PR, из сессии пользователя.

1. Проход с нуля. Свежий агент в пустой временной папке видит только README модулей и артефакты из `~/.m2`. Задание: KMP-модуль поиска, модуль каталога с Router и контрактом, api-модуль, приложение с Activity, второй стек, релиз с R8; `assembleDebug` и `assembleRelease`; каждую догадку записать со строкой README.
   - Блокирует: сборка упала; приложение ведёт себя не так, как обещает README; имени, пакета, строки сборки или шага в README нет, и агент взял его из артефактов, памяти или перебором.
   - Не блокирует: просьба подробнее, выбор из двух рабочих способов, вопросы про Gradle, Compose и Dagger вообще — записать в PR.
   - Спорное решает пользователь. Есть блокирующее — правка в том же PR и новый проход с нуля.
2. `Device34`, релиз из прохода, настройки эмулятора не менять. Приложение оба раза открывать ярлыком: после `am start` без категории LAUNCHER ярлык ставит поверх вторую Activity, и кажется, что состояние потеряно.
   - приложение открывается на первом экране;
   - переход в поиск через контракт и «назад» работают;
   - включить переключатель, свернуть приложение, `adb shell am kill <applicationId>`, вернуться из недавних — переключатель включён.
