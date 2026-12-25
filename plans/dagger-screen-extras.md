# Экран подключает свой класс, модули Dagger и контракт

**Цель:** объявление экрана на Dagger подключает свой класс экрана и модули одного экрана, а контракт попадает в приложение сам.
**Архитектура:** `strata-dagger` получает вторую форму объявления `createCustomScreenEntry`, параметр `modules` у `@ScreenEntry` и аннотацию `@ContractEntry`. `strata-dagger-ksp` читает обе формы в одну модель и создаёт код Dagger. Контракт находят по своему указателю и подключают в `StrataAppModule`.
**Стек:** Kotlin Multiplatform, Compose, Dagger 2.61, KSP2, KotlinPoet; тесты — Kotest, KotestKit, mockk, kctfork, Gradle TestKit.

---

## Ограничения
- Не трогать: `strata-core`, `strata-navigation`, `strata-screen` и Gradle-плагин Strata — решение груминга: ядро и плагин не меняются. Новых Gradle-модулей в проекте нет; `history-api` в PR 9 — модуль тестового проекта пользователя, а не библиотеки.
- Порог покрытия не снижаем (`KT-TEST-7`).
- До начала работы слита задача на переименование `screenEntry` → `createScreenEntry` (`KT-NAME-9`): план написан под новое имя. Не слита — остановись и сообщи.
- Набросок в `sample/dagger/orders/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/orders/OrdersScreens.kt` в рабочей копии — пользователя, в план не входит. Файл не в исходном виде — остановись и спроси.
- `./gradlew :strata-dagger:updateKotlinAbi` — отдельной командой: в одном запуске с `check` сборка падает.
- Отступлений нет.

## Обзор
- Что реализуется: свой класс экрана, модули Dagger одного экрана, контракт без ручного подключения.
- Какую проблему решает, что даёт: сейчас экрану нельзя дать своё поведение, зависимость одного экрана подключают ко всему приложению, а реализацию контракта приложение передаёт руками.
- Как встраивается: обычный экран по-прежнему объявляется `createScreenEntry`, его созданный код не меняется.
- Критерии цели:
  - экран со своим классом, в том числе через два базовых, открывается и получает зависимости из Dagger; после возврата на экран класс новый, ViewModel та же;
  - класс экрана без объявления, без `@Inject` или с `@ScreenScope` останавливает сборку ошибкой с текстом из задачи 3 на строке объявления или класса, в том числе при пересборке без `clean`;
  - модуль из `@ScreenEntry(modules = …)` видит только этот экран, приложение не правится;
  - контракт с `@ContractEntry` приходит в приложение из любого подключённого модуля сам; объявленный дважды — ошибка сборки, которая называет оба объявления;
  - в магазине нет `OrdersContractModule`, а `OrderFormatter` приходит из модуля экрана заказов;
  - проект пользователя с контрактом и своим классом собирается на Android и desktop, `@StrataApp` работает вместе с `dependencies`;
  - README `strata-dagger` описывает всё это и тексты ошибок.

## Контекст
- Задействованные файлы:
  - `strata-dagger/src/commonMain/kotlin/io/github/nakulov/strata/dagger/screen/InjectedScreen.kt`, `ScreenParts.kt` — база экрана, сейчас под `@StrataDaggerGeneratedApi`;
  - `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/ScreenEntryProcessor.kt` — вход процессора;
  - `…/ksp/entry/ScreenEntryReader.kt` — читает объявление; `…/ksp/code/` — создаёт код; `…/ksp/index/` — находит экраны подключённых модулей; `…/ksp/app/AppGenerator.kt` — собирает `StrataAppModule`;
  - `sample/dagger/` — магазин на Dagger; `strata-dagger-gradle-test/` — сборка проекта пользователя.
- Паттерны: чтение возвращает `Ready`/`Rejected`/`Unresolved` (`EntryReading`); ошибки модуля целиком — в конце сборки (`reportModule`); спека процессора компилирует текст через `compileEntry` и сверяет `outcome` и `files`.
- Зависимости: новых нет.

## Структура файлов
Карта пакетов `strata-dagger` (`io.github.nakulov.strata.dagger`):
- `contract` — объявление контракта

Карта пакетов `strata-dagger-ksp` (`io.github.nakulov.strata.dagger.ksp`):
- `contract` — путь контракта от `@ContractEntry` до его модуля Dagger
- `duplicate` — поиск повторных объявлений
- `forgotten` — классы без объявления экрана; сюда же переезжает `ForgottenViewModels` из `viewmodel`
- `injected` — поиск классов с `@Inject`
- Источник структуры: `COM-PKG` — в документации проекта структуры нет

Список файлов с зоной ответственности — в начале каждой задачи. По блокам:

| PR | Что в нём | Файлов |
|----|-----------|--------|
| 1 | `strata-dagger`: `entry`, `screen`, тестовый граф | 12 |
| 2 | `strata-dagger-ksp`: `entry`, `code`, `symbol`; спека экрана в `strata-dagger` | 20 |
| 3 | `strata-dagger-ksp`: `entry`, `forgotten`, `injected`, `symbol`; README | 20 |
| 4 | `modules` в `strata-dagger` и `strata-dagger-ksp`; `sample/dagger/orders`; README | 20 |
| 5 | `contract` в `strata-dagger` и `strata-dagger-ksp` | 19 |
| 6 | `index`, `app`, `code` в `strata-dagger-ksp`; README | 15 |
| 7 | `duplicate` в `strata-dagger-ksp`; README | 16 |
| 8 | `sample/dagger`, `build-logic` | 5 |
| 9 | `strata-dagger-gradle-test` | 15 |

Не считаются удалённые файлы и перенос, где меняется только `package`.

## Прогресс
- `[x]` — сразу после завершения; ➕ — новая задача (только с согласия пользователя); ⚠️ — проблема или блокер.
- Отклонение от объёма — обнови план. Всё — не молча: сообщай пользователю.
- План синхронен с фактической работой.

## Обзор решения
- Подходы: из груминга — отдельная форма объявления для своего класса, `modules` в `@ScreenEntry`, `@ContractEntry` с указателем контракта.
- Решения:
  - свой класс — наследник `InjectedScreen`, прямо или через свои базовые классы: нельзя запрещать базовые классы экранов;
  - ViewModel и Router своего класса процессор берёт из `InjectedScreen`, поэтому объявление называет только маршрут и класс;
  - модули экрана попадают в `@Subcomponent` экрана, их ошибки показывает Dagger;
  - контракт подключается на уровне приложения, а не стека: иначе другие стеки (#276) его не увидят;
  - повторы маршрутов и контрактов ищет один код: пакет `duplicate` заменяет `OwnRoutes`.
- Изменено при плане (согласовано с пользователем 2026-12-25):
  - `@ContractEntry` ставится на функцию, а не на свойство (`STRATA-SCREEN-1`); текст ошибки и пример другие, поведение то же;
  - `customScreenEntry` → `createCustomScreenEntry`, `screenEntry` → `createScreenEntry` (`KT-NAME-9`), второе — отдельной задачей до #274;
  - тест `@StrataApp` с `dependencies` — через `builder()`, без `@Component.Factory` (`KT-CLASS-9`);
  - 9 PR вместо 6: лимит — 20 файлов;
  - после ревью плана: свой класс экрана может иметь параметр типа, `ForgottenViewModels` переезжает в пакет `forgotten`, код контракта — в пакет `contract`.
- Как вписывается в систему: созданный код обычного экрана прежний, это проверяют существующие спеки.
- Обратная совместимость: не нужна — библиотекой пользуются только свои проекты.
- Запасной: нет — подход проверен прототипом.
- Отклонено: общая View вместо своего класса — запрещает базовые классы экрана; `@ScreenEntry(route = …)` на классе — показ, переход и `params` в аннотацию не помещаются; `@Subcomponent` экрана пишет пользователь — возвращает повторяющийся код.

## Технические детали
- Поток открытия: маршрут → `params` → компонент экрана → `screen()` (свой класс) или `parts()` (обычный экран) → View, ViewModel, Router.
- Модель объявления: `ScreenEntryModel(property, route, isResultRoute, routeEntry, content, params, modules)`; `content` — `ScreenContent.Parts` или `ScreenContent.Custom`.
- Контракт: функция `createOrdersContract` → публичный `CreateOrdersContractModule` и `internal` `CreateOrdersContractBindings`, указатель `@ContractIndex` в пакете `io.github.nakulov.strata.dagger.index`.
- Объявление с типом, который ещё создаёт другой процессор, откладывается до следующего прохода KSP.

## Состав работ
**Шаги реализации** (в этой кодовой базе):
- PR 1: свой класс экрана можно объявить
  - [x] Задача 1: `createCustomScreenEntry` и открытый `InjectedScreen`
  - [x] Приёмка
- PR 2: процессор создаёт экран со своим классом
  - [x] Задача 2: чтение второй формы объявления
  - [x] Приёмка
- PR 3: ошибки своего класса видны при сборке
  - [x] Задача 3: ошибки класса и его объявления
  - [x] Приёмка
- PR 4: зависимость подключается к одному экрану
  - [x] Задача 4: `modules` в `@ScreenEntry`
  - [x] Задача 5: `OrderFormatter` в магазине
  - [x] Приёмка
- PR 5: функция с `@ContractEntry` создаёт модуль Dagger
  - [x] Задача 6: чтение и модуль контракта
  - [x] Приёмка
- PR 6: контракт попадает в приложение сам
  - [x] Задача 7: указатель контракта и `StrataAppModule`
  - [x] Приёмка
- PR 7: повтор контракта останавливает сборку
  - [x] Задача 8: общий поиск повторов
  - [x] Приёмка
- PR 8: приложения магазина не подключают контракт руками
  - [x] Задача 9: `@ContractEntry` в магазине
  - [x] Приёмка
- PR 9: проект пользователя собирается с контрактом и своим классом экрана
  - [x] Задача 10: контракт, свой класс и `dependencies` в проекте пользователя
  - [ ] Приёмка

**После завершения** (внешнее, без чекбоксов):
- ручная проверка магазина на Android и сборка магазина с опубликованными артефактами

## PR 1: свой класс экрана можно объявить
**Объём:** `strata-dagger` — функция объявления и открытая база экрана; 12 файлов

### Задача 1: `createCustomScreenEntry` и открытый `InjectedScreen`
- Создать: `strata-dagger/src/commonMain/kotlin/io/github/nakulov/strata/dagger/entry/CustomScreenDeclaration.kt` — объявление экрана со своим классом
- Создать: `strata-dagger/src/commonMain/kotlin/io/github/nakulov/strata/dagger/entry/CustomScreenEntryBuilder.kt` — функции объявления; вход: `createCustomScreenEntry<R, S>(presentation, transitions)`, `createCustomScreenEntry<R, P, S>(presentation, transitions, params)`
- Изменить: `strata-dagger/src/commonMain/kotlin/io/github/nakulov/strata/dagger/entry/ScreenEntry.kt:7` — KDoc называет обе формы
- Изменить: `strata-dagger/src/commonMain/kotlin/io/github/nakulov/strata/dagger/screen/InjectedScreen.kt:16` — наследнику не нужен `@OptIn`
- Изменить: `strata-dagger/src/commonMain/kotlin/io/github/nakulov/strata/dagger/screen/ScreenParts.kt:8` — тип открыт, под `@StrataDaggerGeneratedApi` только конструктор
- Изменить командой: `strata-dagger/api/android/strata-dagger.api`, `strata-dagger/api/desktop/strata-dagger.api` — порождённые файлы API
- Создать: `strata-dagger/src/desktopTest/kotlin/io/github/nakulov/strata/dagger/entry/CustomScreenEntryBuilderSpec.kt` — данные, показ и переход объявления
- Создать: `strata-dagger/src/desktopTest/kotlin/io/github/nakulov/strata/dagger/graph/AppScreen.kt`, `ListScreen.kt`, `SuggestionsScreen.kt` — экран с двумя базовыми классами
- Изменить: `strata-dagger/src/desktopTest/kotlin/io/github/nakulov/strata/dagger/graph/ResultsEntrySpecData.kt:11` — `SCREEN_PART`

- [x] 1. Тест: объявление отдаёт данные, показ и переход

`CustomScreenEntryBuilderSpec.kt`:
```kotlin
package io.github.nakulov.strata.dagger.entry

import io.github.nakulov.kotestkit.TestOptions
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.strata.dagger.fixture.SearchParams
import io.github.nakulov.strata.dagger.fixture.SearchRoute
import io.github.nakulov.strata.dagger.graph.SuggestionsScreen
import io.github.nakulov.strata.navigation.screen.DialogPresentation
import io.github.nakulov.strata.navigation.screen.StrataTransitions
import io.kotest.core.spec.style.BehaviorSpec

class CustomScreenEntryBuilderSpec : BehaviorSpec({
    shouldReturnTest(expected = Unit, options = TestOptions(name = "экран без данных")) {
        createCustomScreenEntry<SearchRoute.Home, SuggestionsScreen>().params(SearchRoute.Home)
    }
    shouldReturnTest(expected = SearchParams(query = QUERY), options = TestOptions(name = "данные из маршрута")) {
        val entry = createCustomScreenEntry<SearchRoute.Results, SearchParams, SuggestionsScreen>(
            params = { route -> SearchParams(query = route.query) },
        )
        entry.params(SearchRoute.Results(query = QUERY))
    }
    given(name = "экран без данных со своими показом и переходом") {
        val entry = createCustomScreenEntry<SearchRoute.Home, SuggestionsScreen>(
            presentation = DialogPresentation(),
            transitions = StrataTransitions.default,
        )
        shouldReturnTest(expected = DialogPresentation(), options = TestOptions(name = "показ")) {
            entry.presentation
        }
        shouldReturnTest(expected = StrataTransitions.default, options = TestOptions(name = "переход")) {
            entry.transitions
        }
    }
    given(name = "экран с данными со своими показом и переходом") {
        val entry = createCustomScreenEntry<SearchRoute.Results, SearchParams, SuggestionsScreen>(
            presentation = DialogPresentation(),
            transitions = StrataTransitions.default,
            params = { route -> SearchParams(query = route.query) },
        )
        shouldReturnTest(expected = DialogPresentation(), options = TestOptions(name = "показ")) {
            entry.presentation
        }
        shouldReturnTest(expected = StrataTransitions.default, options = TestOptions(name = "переход")) {
            entry.transitions
        }
    }
})
```

`QUERY` уже есть в пакете спеки: им пользуется `ScreenEntryBuilderSpec`.

`AppScreen.kt`:
```kotlin
package io.github.nakulov.strata.dagger.graph

import io.github.nakulov.strata.dagger.fixture.SearchViewState
import io.github.nakulov.strata.dagger.screen.InjectedScreen
import io.github.nakulov.strata.dagger.screen.ScreenParts
import io.github.nakulov.strata.screen.news.NoEvents
import io.github.nakulov.strata.screen.news.Router
import io.github.nakulov.strata.screen.view.NoActions
import io.github.nakulov.strata.screen.view.StrataView
import io.github.nakulov.strata.screen.viewmodel.StrataViewModel
import kotlin.reflect.KClass

// Базовый класс всех экранов приложения: зависимость приходит от последнего наследника.
open class AppScreen<
    ROUTER : Router<*, NoActions>,
    VM : StrataViewModel<SearchViewState, NoEvents, NoActions, ROUTER>,
    >(
    viewModelClass: KClass<VM>,
    parts: ScreenParts<out StrataView<SearchViewState, NoEvents, NoActions>, VM, ROUTER>,
    session: ResultsSession,
) : InjectedScreen<SearchViewState, NoEvents, NoActions, ROUTER, VM>(viewModelClass, parts) {

    init {
        session.addPart(SCREEN_PART)
    }
}
```

`ListScreen.kt`:
```kotlin
package io.github.nakulov.strata.dagger.graph

import io.github.nakulov.strata.dagger.fixture.SearchViewState
import io.github.nakulov.strata.dagger.screen.ScreenParts
import io.github.nakulov.strata.screen.news.NoEvents
import io.github.nakulov.strata.screen.view.NoActions
import io.github.nakulov.strata.screen.viewmodel.StrataViewModel
import kotlin.reflect.KClass

// Второй уровень: базовый класс экранов со списком.
open class ListScreen<VM : StrataViewModel<SearchViewState, NoEvents, NoActions, ResultsRouter>>(
    viewModelClass: KClass<VM>,
    parts: ScreenParts<ResultsView, VM, ResultsRouter>,
    session: ResultsSession,
) : AppScreen<ResultsRouter, VM>(
    viewModelClass,
    parts,
    session,
)
```

`SuggestionsScreen.kt`:
```kotlin
package io.github.nakulov.strata.dagger.graph

import io.github.nakulov.strata.dagger.screen.ScreenParts
import javax.inject.Inject

class SuggestionsScreen
@Inject constructor(
    parts: ScreenParts<ResultsView, ResultsViewModel, ResultsRouter>,
    session: ResultsSession,
) : ListScreen<ResultsViewModel>(
    ResultsViewModel::class,
    parts,
    session,
)
```

`ResultsEntrySpecData.kt` — новая константа:
```diff
 const val SESSION_PART = "общий объект"
+const val SCREEN_PART = "класс экрана"
 const val VIEW_PART = "View"
```

- [x] 2. Минимальный код: объявление и открытая база

`CustomScreenDeclaration.kt`:
```kotlin
package io.github.nakulov.strata.dagger.entry

import io.github.nakulov.strata.dagger.screen.InjectedScreen
import io.github.nakulov.strata.navigation.Route
import io.github.nakulov.strata.navigation.screen.Presentation
import io.github.nakulov.strata.navigation.screen.StrataTransitions

/**
 * Объявление экрана со своим классом говорит, какой маршрут его открывает и какой класс его показывает. Создаётся
 * функцией [createCustomScreenEntry].
 *
 * @param R маршрут экрана
 * @param P данные, которые экран получает при открытии; `Unit` — данных нет
 * @param S класс экрана
 * @property presentation как показать экран
 * @property transitions переход экрана; `null` — переход хоста
 * @property params строит данные экрана по маршруту
 */
public class CustomScreenDeclaration<
    R : Route,
    P : Any,
    S : InjectedScreen<*, *, *, *, *>,
    > internal constructor(
    public val presentation: Presentation,
    public val transitions: StrataTransitions?,
    public val params: (R) -> P,
)
```

`CustomScreenEntryBuilder.kt`:
````kotlin
package io.github.nakulov.strata.dagger.entry

import io.github.nakulov.strata.dagger.screen.InjectedScreen
import io.github.nakulov.strata.navigation.Route
import io.github.nakulov.strata.navigation.screen.FullScreenPresentation
import io.github.nakulov.strata.navigation.screen.Presentation
import io.github.nakulov.strata.navigation.screen.StrataTransitions

/**
 * Объявляет экран со своим классом, которому при открытии не нужны данные.
 *
 * ### Когда
 * У экрана есть свой код или общий с другими экранами базовый класс. Экрану без своего кода класс не нужен.
 *
 * ### Пример
 * ```
 * @ScreenEntry
 * internal val searchEntry = createCustomScreenEntry<SearchRoute, SearchScreen>()
 * ```
 *
 * @param R маршрут экрана, класс с `@Serializable`
 * @param S класс экрана с `@Inject`, наследник [InjectedScreen]
 * @param presentation как показать экран; по умолчанию — на всё окно
 * @param transitions переход, с которым экран открывается, закрывается и ведётся жестом «назад»; `null` — переход
 * хоста
 * @return объявление для [ScreenEntry]
 */
public fun <R : Route, S : InjectedScreen<*, *, *, *, *>> createCustomScreenEntry(
    presentation: Presentation = FullScreenPresentation,
    transitions: StrataTransitions? = null,
): CustomScreenDeclaration<R, Unit, S> {
    return CustomScreenDeclaration(
        presentation,
        transitions,
        params = { _ -> },
    )
}

/**
 * Объявляет экран со своим классом, который при открытии получает данные [P].
 *
 * ### Как работает
 * [params] вызывается, когда экран открывается, и ещё раз — после убийства процесса. Поэтому результат должен
 * зависеть только от маршрута. Данные получают через `@Inject` и класс экрана, и его части.
 *
 * ### Пример
 * ```
 * @ScreenEntry
 * internal val foundItemEntry = createCustomScreenEntry<FoundItemRoute, FoundItemParams, FoundItemScreen>(
 *     params = { route -> FoundItemParams(route.id) },
 * )
 * ```
 *
 * @param R маршрут экрана, класс с `@Serializable`
 * @param P данные экрана; свой класс, а не `String`: Dagger различает зависимости по типу
 * @param S класс экрана с `@Inject`, наследник [InjectedScreen]
 * @param presentation как показать экран; по умолчанию — на всё окно
 * @param transitions переход, с которым экран открывается, закрывается и ведётся жестом «назад»; `null` — переход
 * хоста
 * @param params строит данные экрана по маршруту
 * @return объявление для [ScreenEntry]
 */
public fun <R : Route, P : Any, S : InjectedScreen<*, *, *, *, *>> createCustomScreenEntry(
    presentation: Presentation = FullScreenPresentation,
    transitions: StrataTransitions? = null,
    params: (R) -> P,
): CustomScreenDeclaration<R, P, S> {
    return CustomScreenDeclaration(
        presentation,
        transitions,
        params,
    )
}
````

`ScreenEntry.kt`:
```diff
- * Ставится на свойство верхнего уровня, значение которого — [createScreenEntry]. Имя модуля — из имени свойства:
- * `searchEntry` → `SearchEntryModule`. В компонент приложения с `@StrataApp` модуль попадает сам.
+ * Ставится на свойство верхнего уровня, значение которого — [createScreenEntry] или [createCustomScreenEntry]. Имя
+ * модуля — из имени свойства: `searchEntry` → `SearchEntryModule`. В компонент приложения с `@StrataApp` модуль
+ * попадает сам.
```

`InjectedScreen.kt`:
````diff
  * ### Когда
- * У экрана есть свой код, поэтому готового [plainScreen] ему мало. Класс ещё может измениться вместе с созданным
- * кодом, поэтому наследнику нужен `@OptIn`.
+ * У экрана есть свой код или общий с другими экранами базовый класс. Экрану без своего кода класс не нужен.
  *
  * ### Как работает
- * View берётся из [ScreenParts] сразу. ViewModel и Router создаются, когда их просит [StrataScreen]. ViewModel
- * создаётся один раз, пока экран есть в стеке. Router создаётся при каждом появлении экрана.
+ * Объект экрана создаётся заново при каждом появлении экрана, в том числе после поворота. Поэтому состояние в его
+ * полях не хранят, а код в `init` может сработать несколько раз. View берётся из [ScreenParts] сразу. ViewModel и
+ * Router создаются, когда их просит [StrataScreen]. ViewModel создаётся один раз, пока экран есть в стеке. Router
+ * создаётся при каждом появлении экрана.
+ *
+ * Наследовать можно через свои базовые классы. `@Inject` нужен только последнему наследнику.
  *
  * ### Пример
  * ```
- * @OptIn(StrataDaggerGeneratedApi::class)
- * class SearchScreen(
+ * class SearchScreen
+ * @Inject constructor(
  *     parts: ScreenParts<SearchView, SearchViewModel, SearchRouter>,
+ *     analytics: Analytics,
  * ) : InjectedScreen<SearchViewState, SearchEvent, SearchActions, SearchRouter, SearchViewModel>(
  *     viewModelClass = SearchViewModel::class,
  *     parts = parts,
- * )
+ * ) {
+ *
+ *     init {
+ *         analytics.onScreenShown(name = "search")
+ *     }
+ * }
  * ```
@@ аннотация класса @@
 @Suppress("AbstractClassCanBeConcreteClass")
-@StrataDaggerGeneratedApi
+@OptIn(StrataDaggerGeneratedApi::class)
 public abstract class InjectedScreen<
````

`ScreenParts.kt`:
````diff
 /**
- * Части экрана, которые создаёт Dagger: View, ViewModel и Router.
+ * Части экрана, которые создаёт Dagger: View, ViewModel и Router. Свой класс экрана получает их через `@Inject` и
+ * передаёт в [InjectedScreen].
  *
  * ### Пример
  * ```
- * @OptIn(StrataDaggerGeneratedApi::class)
- * @Subcomponent
- * interface SearchComponent {
- *
- *     fun parts(): ScreenParts<SearchView, SearchViewModel, SearchRouter>
- * }
- *
- * plainScreen(SearchViewModel::class, component.parts()).Content()
+ * class SearchScreen
+ * @Inject constructor(
+ *     parts: ScreenParts<SearchView, SearchViewModel, SearchRouter>,
+ * ) : InjectedScreen<SearchViewState, SearchEvent, SearchActions, SearchRouter, SearchViewModel>(
+ *     viewModelClass = SearchViewModel::class,
+ *     parts = parts,
+ * )
  * ```
@@ аннотации класса и конструктора @@
-@StrataDaggerGeneratedApi
+@OptIn(StrataDaggerGeneratedApi::class)
 public class ScreenParts<V, VM, ROUTER>
-@Inject constructor(
+@Inject
+@StrataDaggerGeneratedApi
+constructor(
     internal val view: V,
````

- [x] 3. Обновить файлы API: `./gradlew :strata-dagger:updateKotlinAbi` — `BUILD SUCCESSFUL`; в обоих `strata-dagger.api` появились `CustomScreenDeclaration` и `CustomScreenEntryBuilderKt`
- [x] 4. Запустить `./gradlew :strata-dagger:desktopTest --tests '*CustomScreenEntryBuilderSpec*'` — `BUILD SUCCESSFUL`
- [x] 5. Запустить `./gradlew :strata-dagger:check` — `BUILD SUCCESSFUL`
- [x] 6. Коммит — тест, код и файлы API вместе: «Экран со своим классом можно объявить»

### Приёмка
- [x] Запустить `./gradlew :strata-dagger:check :strata-dagger-ksp:check` — `BUILD SUCCESSFUL`
- [x] Что даёт этот PR — проверено: `createCustomScreenEntry` принимает экран с двумя базовыми классами, `@OptIn` наследнику не нужен
- [x] Крайние случаи обработаны: экран без данных и с данными, свои показ и переход

## PR 2: процессор создаёт экран со своим классом
**Объём:** `strata-dagger-ksp` — чтение и созданный код второй формы, спека экрана в `strata-dagger`; 20 файлов

### Задача 2: чтение второй формы объявления
Основные файлы — в `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/`:
- Создать: `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/entry/ScreenContent.kt` — что создаёт компонент экрана
- Создать: `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/entry/ContentReading.kt` — прочитанное содержимое и ошибки в нём
- Создать: `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/entry/ContentReader.kt` — общий вход читателей; `read(types: List<KSType>): ContentReading?`
- Создать: `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/entry/PartsContentReader.kt` — читает View и ViewModel обычного экрана
- Создать: `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/entry/CustomContentReader.kt` — читает свой класс экрана
- Создать: `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/entry/CustomScreenTypes.kt` — ViewModel и Router своего класса
- Создать: `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/entry/CustomScreenTypesReader.kt` — находит их в `InjectedScreen`; вход: `read(screen: KSType): CustomScreenTypes?`
- Изменить: `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/entry/ScreenEntryModel.kt:15` — `content` вместо View, ViewModel и Router
- Изменить: `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/entry/ScreenEntryReader.kt` — выбирает читателя по форме объявления
- Изменить: `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/entry/EntryMistakes.kt` — только ошибки View и ViewModel
- Изменить: `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/symbol/StrataTypes.kt:6` — `INJECTED_SCREEN`
- Изменить: `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/code/EntryNames.kt:21` — `SCREEN`
- Изменить: `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/code/ComponentCode.kt:25` — компонент отдаёт `screen()` или `parts()`
- Изменить: `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/code/ModuleCode.kt:52` — фабрика показывает `screen()` или `plainScreen`
- Создать: `strata-dagger-ksp/src/test/kotlin/io/github/nakulov/strata/dagger/ksp/entry/CustomContentReaderSpec.kt`, `CustomContentReaderSpecData.kt` — случаи своего класса
- Изменить: `strata-dagger-ksp/src/test/kotlin/io/github/nakulov/strata/dagger/ksp/ScreenEntryProcessorSpecData.kt:529` — текст ошибки
- Изменить: `strata-dagger/src/desktopTest/kotlin/io/github/nakulov/strata/dagger/fixture/SearchRoute.kt:19` — маршрут `Suggestions`
- Создать: `strata-dagger/src/desktopTest/kotlin/io/github/nakulov/strata/dagger/graph/SuggestionsEntry.kt` — объявление экрана со своим классом
- Создать: `strata-dagger/src/desktopTest/kotlin/io/github/nakulov/strata/dagger/screen/InjectedScreenSpec.kt` — экран открывается и пересоздаётся

- [x] 1. Падающий тест: экран со своим классом собирается с Dagger

`CustomContentReaderSpec.kt`:
```kotlin
package io.github.nakulov.strata.dagger.ksp.entry

import io.github.nakulov.kotestkit.TestOptions
import io.github.nakulov.kotestkit.case
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.kotestkit.withGivens
import io.github.nakulov.strata.dagger.ksp.SCREEN_CODE
import io.github.nakulov.strata.dagger.ksp.fixture.compileEntry
import io.github.nakulov.strata.dagger.ksp.makeCompiled
import io.kotest.core.spec.style.BehaviorSpec

class CustomContentReaderSpec : BehaviorSpec({
    withGivens(
        nameFn = { case -> "свой класс экрана: ${case.arg1}" },
        case(arg1 = "с данными из маршрута", arg2 = makeParamsScreen()),
        case(arg1 = "с результатом", arg2 = makeResultScreen()),
        case(arg1 = "без навигации", arg2 = makeNoNavigationScreen()),
        case(arg1 = "через два базовых класса", arg2 = makeTwoBasesScreen()),
        case(arg1 = "через typealias", arg2 = makeAliasScreen()),
        case(arg1 = "с параметром типа", arg2 = makeGenericScreen()),
        case(arg1 = "Router создаёт другой процессор", arg2 = makeGeneratedRouterScreen()),
    ) { _, code ->
        shouldReturnTest(expected = makeCompiled()) { compileEntry(SCREEN_CODE, code).outcome }
    }

    given(name = "экран без данных") {
        val compiled = compileEntry(SCREEN_CODE, makeCustomScreen())
        shouldReturnTest(expected = makeCompiled(), options = TestOptions(name = "собирается с Dagger")) {
            compiled.outcome
        }
        shouldReturnTest(expected = CUSTOM_MODULE_CODE, options = TestOptions(name = "текст")) {
            compiled.files["SearchEntryModule.kt"]
        }
    }
})
```

`CustomContentReaderSpecData.kt`:
```kotlin
package io.github.nakulov.strata.dagger.ksp.entry

import io.github.nakulov.strata.dagger.ksp.VIEW_MODEL_CODE

private const val SEARCH_MODULE = "SearchEntryModule::class"
private const val SEARCH_ROUTER = "SearchRouter"
private const val SEARCH_ENTRY =
    "@ScreenEntry internal val searchEntry = createCustomScreenEntry<SearchRoute, SearchScreen>()"
private const val SEARCH_SCREEN_CODE = """
        class Analytics @Inject constructor()

        class SearchScreen @Inject constructor(
            parts: ScreenParts<SearchView, SearchViewModel, SearchRouter>,
            analytics: Analytics,
        ) : InjectedScreen<SearchViewState, NoEvents, NoActions, SearchRouter, SearchViewModel>(
            SearchViewModel::class,
            parts,
        )
"""

const val CUSTOM_MODULE_CODE = """@file:OptIn(StrataDaggerGeneratedApi::class)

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
      screenFunction = { component -> component.screen() },
    ).Content()
  }
}

@Subcomponent(modules = [SearchEntryRouterBindings::class])
@ScreenScope
internal interface SearchEntryComponent {
  public fun screen(): SearchScreen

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

fun makeCustomScreen(): String {
    return makeScreenCode(
        module = SEARCH_MODULE,
        code = """$SEARCH_ENTRY
        $SEARCH_SCREEN_CODE
        $VIEW_MODEL_CODE""",
    )
}

// Данные получает сам класс экрана.
fun makeParamsScreen(): String {
    return makeScreenCode(
        module = "ItemEntryModule::class",
        code = """
        class ItemRoute(val id: Long) : Route
        class ItemParams(val id: Long)

        class ItemScreen @Inject constructor(
            parts: ScreenParts<SearchView, SearchViewModel, SearchRouter>,
            params: ItemParams,
        ) : InjectedScreen<SearchViewState, NoEvents, NoActions, SearchRouter, SearchViewModel>(
            SearchViewModel::class,
            parts,
        )

        @ScreenEntry internal val itemEntry = createCustomScreenEntry<ItemRoute, ItemParams, ItemScreen>(
            params = { route -> ItemParams(route.id) },
        )
        $VIEW_MODEL_CODE""",
    )
}

fun makeResultScreen(): String {
    return makeScreenCode(
        module = "PickerEntryModule::class",
        code = """
        class PickedItem : NavigationResult
        class PickerRoute : ResultRoute<PickedItem>

        @ScreenEntry internal val pickerEntry = createCustomScreenEntry<PickerRoute, SearchScreen>()
        $SEARCH_SCREEN_CODE
        $VIEW_MODEL_CODE""",
    )
}

fun makeNoNavigationScreen(): String {
    return makeItemScreen(router = "NoNavigationRouter")
}

fun makeGeneratedRouterScreen(): String {
    return makeItemScreen(router = "GeneratedRouter")
}

// Базовые классы свои, @Inject — только у последнего. Типы ViewModel и Router видны через параметры баз.
fun makeTwoBasesScreen(): String {
    return makeScreenCode(
        module = SEARCH_MODULE,
        code = """
        abstract class AppScreen<S : ViewState, R : Router<*, NoActions>, VM : StrataViewModel<S, NoEvents, NoActions, R>>(
            viewModelClass: KClass<VM>,
            parts: ScreenParts<out StrataView<S, NoEvents, NoActions>, VM, R>,
        ) : InjectedScreen<S, NoEvents, NoActions, R, VM>(viewModelClass, parts)

        abstract class ListScreen<VM : StrataViewModel<SearchViewState, NoEvents, NoActions, SearchRouter>>(
            viewModelClass: KClass<VM>,
            parts: ScreenParts<SearchView, VM, SearchRouter>,
        ) : AppScreen<SearchViewState, SearchRouter, VM>(viewModelClass, parts)

        class SearchScreen @Inject constructor(
            parts: ScreenParts<SearchView, SearchViewModel, SearchRouter>,
        ) : ListScreen<SearchViewModel>(SearchViewModel::class, parts)

        $SEARCH_ENTRY
        $VIEW_MODEL_CODE""",
    )
}

fun makeAliasScreen(): String {
    return makeScreenCode(
        module = SEARCH_MODULE,
        code = """
        typealias AliasScreen = SearchScreen
        typealias AliasViewModel = SearchViewModel

        class SearchScreen @Inject constructor(
            parts: ScreenParts<SearchView, SearchViewModel, SearchRouter>,
        ) : InjectedScreen<SearchViewState, NoEvents, NoActions, $SEARCH_ROUTER, AliasViewModel>(
            SearchViewModel::class,
            parts,
        )

        @ScreenEntry internal val searchEntry = createCustomScreenEntry<SearchRoute, AliasScreen>()
        $VIEW_MODEL_CODE""",
    )
}

fun makeGenericScreen(): String {
    return makeScreenCode(
        module = SEARCH_MODULE,
        code = """
        class Analytics @Inject constructor()

        class SearchScreen<T : Any> @Inject constructor(
            parts: ScreenParts<SearchView, SearchViewModel, SearchRouter>,
            tracker: T,
        ) : InjectedScreen<SearchViewState, NoEvents, NoActions, SearchRouter, SearchViewModel>(
            SearchViewModel::class,
            parts,
        )

        @ScreenEntry internal val searchEntry = createCustomScreenEntry<SearchRoute, SearchScreen<Analytics>>()
        $VIEW_MODEL_CODE""",
    )
}

private fun makeItemScreen(router: String): String {
    return makeScreenCode(
        module = "ItemEntryModule::class",
        code = """
        class ItemViewModel @Inject constructor() :
            StrataViewModel<SearchViewState, NoEvents, NoActions, $router>(
                features = emptyList(),
                eventClass = NoEvents::class,
            ) {
            override val viewState: StateFlow<SearchViewState> = MutableStateFlow(SearchViewState())
            override val actions: NoActions = NoActions
        }

        class ItemScreen @Inject constructor(
            parts: ScreenParts<SearchView, ItemViewModel, $router>,
        ) : InjectedScreen<SearchViewState, NoEvents, NoActions, $router, ItemViewModel>(
            ItemViewModel::class,
            parts,
        )

        @ScreenEntry internal val itemEntry = createCustomScreenEntry<SearchRoute, ItemScreen>()
        """,
    )
}

private fun makeScreenCode(module: String, code: String): String {
    return """
        package search

        import dagger.Component
        import io.github.nakulov.strata.dagger.entry.*
        import io.github.nakulov.strata.dagger.screen.*
        import io.github.nakulov.strata.navigation.*
        import io.github.nakulov.strata.navigation.screen.ScreenFactory
        import io.github.nakulov.strata.screen.news.*
        import io.github.nakulov.strata.screen.view.*
        import io.github.nakulov.strata.screen.viewmodel.StrataViewModel
        import javax.inject.Inject
        import kotlin.reflect.KClass
        import kotlinx.coroutines.flow.MutableStateFlow
        import kotlinx.coroutines.flow.StateFlow

        @Component(modules = [$module])
        interface AppComponent {
            fun screens(): Set<ScreenFactory<*>>
        }

        $code
    """
}
```

`ScreenEntryProcessorSpecData.kt`, функция `makeNotScreenEntry`:
```diff
         COMPILATION_ERROR,
-        "Source1.kt:5: @ScreenEntry ставится на свойство верхнего уровня со значением createScreenEntry<…>(…)",
+        "Source1.kt:5: @ScreenEntry ставится на свойство верхнего уровня со значением createScreenEntry<…>(…) или " +
+            "createCustomScreenEntry<…>(…)",
     )
```

Спека экрана на desktop: класс с двумя базовыми открывается, при возврате создаётся заново.

`SearchRoute.kt` — новый маршрут после `Results`:
```diff
         val query: String,
     ) : SearchRoute
+
+    @Serializable
+    @SerialName("suggestions")
+    data class Suggestions(
+        @SerialName("query")
+        val query: String,
+    ) : SearchRoute
 }
```

`SuggestionsEntry.kt`:
```kotlin
package io.github.nakulov.strata.dagger.graph

import io.github.nakulov.strata.dagger.entry.ScreenEntry
import io.github.nakulov.strata.dagger.entry.createCustomScreenEntry
import io.github.nakulov.strata.dagger.fixture.SearchParams
import io.github.nakulov.strata.dagger.fixture.SearchRoute

@ScreenEntry
internal val suggestionsEntry = createCustomScreenEntry<SearchRoute.Suggestions, SearchParams, SuggestionsScreen>(
    params = { route -> SearchParams(query = route.query) },
)
```

`InjectedScreenSpec.kt`:
```kotlin
package io.github.nakulov.strata.dagger.screen

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.runComposeUiTest
import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.strata.dagger.fixture.SearchRoute
import io.github.nakulov.strata.dagger.graph.PartsProbe
import io.github.nakulov.strata.dagger.graph.QUERY
import io.github.nakulov.strata.dagger.graph.ROUTER_PART
import io.github.nakulov.strata.dagger.graph.SCREEN_PART
import io.github.nakulov.strata.dagger.graph.SESSION_PART
import io.github.nakulov.strata.dagger.graph.VIEW_MODEL_PART
import io.github.nakulov.strata.dagger.graph.VIEW_PART
import io.github.nakulov.strata.dagger.graph.makeResultsHolder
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

// Экран со своим классом: до InjectedScreen у него два базовых класса, зависимость получает из Dagger.
@OptIn(ExperimentalTestApi::class, ExperimentalCoroutinesApi::class)
class InjectedScreenSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot
    Dispatchers.setMain(UnconfinedTestDispatcher())
    afterSpec { Dispatchers.resetMain() }

    val probe = mockk<PartsProbe>(relaxUnitFun = true)
    val holder = makeResultsHolder(probe, logger = mockk(relaxUnitFun = true))

    given(name = "экран открыт") {
        `when` {
            runComposeUiTest {
                setContent { StrataNavHost(holder) }
                holder.execute(NavigationCommand.Push(route = SearchRoute.Suggestions(query = QUERY)))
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
                holder.execute(NavigationCommand.Push(route = SearchRoute.Suggestions(query = QUERY)))
                waitForIdle()
                holder.execute(NavigationCommand.Push(route = SearchRoute.Home))
                waitForIdle()
                holder.back()
                waitForIdle()
            }
            then {
                // Класс экрана, View и Router новые, общий объект и ViewModel прежние.
                verifySequence {
                    probe.onCreated(SESSION_PART)
                    probe.onCreated(VIEW_PART)
                    probe.onCreated(SCREEN_PART)
                    probe.onCreated(VIEW_MODEL_PART)
                    probe.onCreated(ROUTER_PART)
                    probe.onCreated(ROUTER_PART)
                    probe.onCreated(VIEW_PART)
                    probe.onCreated(SCREEN_PART)
                    probe.onCreated(ROUTER_PART)
                }
            }
        }
    }
})
```

- [x] 2. Запустить `./gradlew :strata-dagger-ksp:test --tests '*CustomContentReaderSpec*' --tests '*ScreenEntryProcessorSpec*' :strata-dagger:desktopTest --tests '*InjectedScreenSpec*' --continue` — падают обе задачи:
  - `:strata-dagger-ksp:test` — на проверке, 11 случаев: 9 в `CustomContentReaderSpec` — вместо успешной сборки ошибка «@ScreenEntry ставится на свойство верхнего уровня со значением createScreenEntry<…>(…)»; 2 в `ScreenEntryProcessorSpec` («на строке», «внутри объекта») — приходит прежний текст этой ошибки;
  - `:strata-dagger:kspTestKotlinDesktop` — та же ошибка на `SuggestionsEntry.kt:9`: процессор ещё не знает вторую форму, поэтому до самой спеки дело не доходит
- [x] 3. Минимальный код: чтение обеих форм в одну модель

`ScreenContent.kt`:
```kotlin
package io.github.nakulov.strata.dagger.ksp.entry

import com.squareup.kotlinpoet.ClassName
import com.squareup.kotlinpoet.TypeName

// Что создаёт компонент экрана: части, из которых экран соберёт plainScreen, или готовый экран своего класса.
internal sealed interface ScreenContent {

    val viewModel: ClassName
    val router: TypeName

    data class Parts(
        val view: TypeName,
        override val viewModel: ClassName,
        override val router: TypeName,
    ) : ScreenContent

    data class Custom(
        val screen: TypeName,
        override val viewModel: ClassName,
        override val router: TypeName,
    ) : ScreenContent
}
```

`ContentReading.kt`:
```kotlin
package io.github.nakulov.strata.dagger.ksp.entry

// Прочитанное содержимое экрана и ошибки в нём: пусто — ошибок нет.
internal data class ContentReading(
    val content: ScreenContent,
    val messages: List<String>,
)
```

`ContentReader.kt`:
```kotlin
package io.github.nakulov.strata.dagger.ksp.entry

import com.google.devtools.ksp.symbol.KSType

// Читает содержимое экрана: у каждой формы объявления — свой читатель.
internal fun interface ContentReader {

    // types — типы объявления после маршрута и данных. null — один из типов ещё не найден.
    fun read(types: List<KSType>): ContentReading?
}
```

`PartsContentReader.kt`:
```kotlin
package io.github.nakulov.strata.dagger.ksp.entry

import com.google.devtools.ksp.symbol.KSType
import com.squareup.kotlinpoet.ksp.toClassName
import com.squareup.kotlinpoet.ksp.toTypeName
import io.github.nakulov.strata.dagger.ksp.symbol.expandAlias

// Экран без своего класса: объявление называет View и ViewModel.
internal class PartsContentReader : ContentReader {

    private val typesReader = ScreenTypesReader()
    private val mistakes = EntryMistakes()

    override fun read(types: List<KSType>): ContentReading? {
        val view = types.first()
            .expandAlias()
        val viewModel = types.last()
            .expandAlias()
        val screenTypes = typesReader.read(view, viewModel) ?: return null
        val content = ScreenContent.Parts(
            view = types.first()
                .toTypeName(),
            viewModel = viewModel.toClassName(),
            router = screenTypes.router
                .toTypeName(),
        )
        val messages = mistakes.find(
            view,
            viewModel,
            screenTypes,
        )
        return ContentReading(content = content, messages = messages)
    }
}
```

`CustomContentReader.kt`:
```kotlin
package io.github.nakulov.strata.dagger.ksp.entry

import com.google.devtools.ksp.symbol.KSType
import com.squareup.kotlinpoet.ksp.toTypeName
import io.github.nakulov.strata.dagger.ksp.symbol.expandAlias

// Экран со своим классом: объявление называет только класс.
internal class CustomContentReader : ContentReader {

    private val typesReader = CustomScreenTypesReader()

    override fun read(types: List<KSType>): ContentReading? {
        val screen = types.single()
            .expandAlias()
        val screenTypes = typesReader.read(screen) ?: return null
        val content = ScreenContent.Custom(
            screen = screen.toTypeName(),
            viewModel = screenTypes.viewModel,
            router = screenTypes.router,
        )
        return ContentReading(content = content, messages = emptyList())
    }
}
```

`CustomScreenTypes.kt`:
```kotlin
package io.github.nakulov.strata.dagger.ksp.entry

import com.squareup.kotlinpoet.ClassName
import com.squareup.kotlinpoet.TypeName

// Типы, с которыми класс экрана наследует InjectedScreen.
internal data class CustomScreenTypes(
    val viewModel: ClassName,
    val router: TypeName,
)
```

`CustomScreenTypesReader.kt`:
```kotlin
package io.github.nakulov.strata.dagger.ksp.entry

import com.google.devtools.ksp.getDeclaredFunctions
import com.google.devtools.ksp.symbol.KSClassDeclaration
import com.google.devtools.ksp.symbol.KSType
import com.squareup.kotlinpoet.ksp.toClassName
import com.squareup.kotlinpoet.ksp.toTypeName
import io.github.nakulov.strata.dagger.ksp.symbol.StrataTypes
import io.github.nakulov.strata.dagger.ksp.symbol.expandAlias
import io.github.nakulov.strata.dagger.ksp.symbol.findSuperClass
import io.github.nakulov.strata.dagger.ksp.symbol.isUnresolved

// Как и у ScreenTypesReader, параметры типа промежуточных базовых классов подставляет сам KSP.
internal class CustomScreenTypesReader {

    // null — базовый класс или один из типов ещё не найден.
    fun read(screen: KSType): CustomScreenTypes? {
        val declaration = screen.declaration as KSClassDeclaration
        val base = declaration.findSuperClass(StrataTypes.INJECTED_SCREEN) ?: return null
        val viewModel = readResult(
            screen,
            base,
            name = "createViewModel",
        )
        val router = readResult(
            screen,
            base,
            name = "createRouter",
        )
        if (viewModel.isUnresolved() || router.isUnresolved()) return null
        val viewModelClass = viewModel.expandAlias()
            .declaration as KSClassDeclaration
        return CustomScreenTypes(viewModel = viewModelClass.toClassName(), router = router.toTypeName())
    }

    private fun readResult(
        screen: KSType,
        base: KSClassDeclaration,
        name: String,
    ): KSType {
        val function = base.getDeclaredFunctions()
            .first { function ->
                val simpleName = function.simpleName
                simpleName.asString() == name
            }
            .asMemberOf(screen)
        return requireNotNull(function.returnType)
    }
}
```

`ScreenEntryModel.kt`:
```diff
     val routeEntry: RouteEntry,
-    val view: TypeName,
-    val viewModel: ClassName,
-    val router: TypeName,
+    val content: ScreenContent,
     // null — экрану не нужны данные при открытии.
     val params: TypeName? = null,
-)
+) {
+
+    // ViewModel и Router есть у экрана в любой форме объявления.
+    val viewModel: ClassName
+        get() = content.viewModel
+    val router: TypeName
+        get() = content.router
+}
```

`EntryMistakes.kt`:
```diff
-import com.google.devtools.ksp.isPrivate
-import com.google.devtools.ksp.symbol.KSPropertyDeclaration
 import com.google.devtools.ksp.symbol.KSType
 import com.squareup.kotlinpoet.ksp.toTypeName
 import io.github.nakulov.strata.dagger.ksp.symbol.StrataTypes
 import io.github.nakulov.strata.dagger.ksp.symbol.hasAnnotation
 
-private const val PRIVATE_ENTRY = "Объявление экрана не может быть private: сделай его internal"
-
-// Находит ошибки объявления, все типы которого известны.
+// Находит ошибки в View и ViewModel объявления, все типы которого известны.
 internal class EntryMistakes {
 
     fun find(
-        property: KSPropertyDeclaration,
         view: KSType,
         viewModel: KSType,
         types: ScreenTypes,
@@ список сообщений @@
         return listOfNotNull(
-            PRIVATE_ENTRY.takeIf { _ -> property.isPrivate() },
             "$viewName не подходит к ${getSimpleName(viewModel)}: ${differences.joinToString()}"
```

`ScreenEntryReader.kt`:
```diff
+import com.google.devtools.ksp.isPrivate
 import com.google.devtools.ksp.symbol.KSClassDeclaration
@@ константы и класс @@
 private const val SCREEN_DECLARATION = "io.github.nakulov.strata.dagger.entry.ScreenDeclaration"
+private const val CUSTOM_SCREEN_DECLARATION = "io.github.nakulov.strata.dagger.entry.CustomScreenDeclaration"
 private const val RESULT_ROUTE = "io.github.nakulov.strata.navigation.ResultRoute"
-private const val NOT_SCREEN_ENTRY =
-    "@ScreenEntry ставится на свойство верхнего уровня со значением createScreenEntry<…>(…)"
+private const val NOT_SCREEN_ENTRY = "@ScreenEntry ставится на свойство верхнего уровня со значением " +
+    "createScreenEntry<…>(…) или createCustomScreenEntry<…>(…)"
+private const val PRIVATE_ENTRY = "Объявление экрана не может быть private: сделай его internal"
 
-// Читает объявление `createScreenEntry<Route, Params, View, ViewModel>(…)` в модель.
+// Маршрут и данные: они есть у обеих форм объявления и стоят первыми.
+private const val COMMON_ARGUMENTS = 2
+
+// Читает объявление экрана в модель: `createScreenEntry<…>(…)` или `createCustomScreenEntry<…>(…)`.
 internal class ScreenEntryReader {
 
-    private val typesReader = ScreenTypesReader()
-    private val mistakes = EntryMistakes()
+    private val contentReaders = mapOf(
+        SCREEN_DECLARATION to PartsContentReader(),
+        CUSTOM_SCREEN_DECLARATION to CustomContentReader(),
+    )
 
     fun read(property: KSPropertyDeclaration): EntryReading {
         val declaration = property.type
             .resolve()
         if (declaration.isUnresolved()) return EntryReading.Unresolved
-        if (!isScreenDeclaration(declaration)) return EntryReading.Rejected(messages = listOf(NOT_SCREEN_ENTRY))
-        // Порядок — как в ScreenDeclaration: маршрут, данные, View, ViewModel.
+        val contentReader = contentReaders[getQualifiedName(declaration)]
+            ?: return EntryReading.Rejected(messages = listOf(NOT_SCREEN_ENTRY))
+        // Порядок — как в классах объявлений: маршрут, данные, содержимое экрана.
         val arguments = declaration.arguments
             .map { argument -> requireNotNull(argument.type).resolve() }
-        val view = arguments[2].expandAlias()
-        val viewModel = arguments.last()
-            .expandAlias()
-        if (property.parentDeclaration != null) return createRejected(listOf(NOT_SCREEN_ENTRY), viewModel)
-        val types = typesReader.read(view, viewModel) ?: return EntryReading.Unresolved
-        val messages = mistakes.find(
-            property = property,
-            view = view,
-            viewModel = viewModel,
-            types = types,
-        )
+        val reading = contentReader.read(arguments.drop(COMMON_ARGUMENTS)) ?: return EntryReading.Unresolved
+        val content = reading.content
+        val messages = findMessages(property, reading)
         return if (messages.isEmpty()) {
             val entry = createModel(
                 property,
                 arguments,
-                types.router,
+                content,
             )
             EntryReading.Ready(entry = entry)
         } else {
-            createRejected(messages, viewModel)
+            EntryReading.Rejected(messages = messages, viewModel = content.viewModel)
         }
     }
 
-    private fun createRejected(messages: List<String>, viewModel: KSType): EntryReading {
-        return EntryReading.Rejected(messages = messages, viewModel = viewModel.toClassName())
+    private fun findMessages(property: KSPropertyDeclaration, reading: ContentReading): List<String> {
+        if (property.parentDeclaration != null) return listOf(NOT_SCREEN_ENTRY)
+        val privateMessage = PRIVATE_ENTRY.takeIf { _ -> property.isPrivate() }
+        return listOfNotNull(privateMessage) + reading.messages
     }
 
     private fun createModel(
         property: KSPropertyDeclaration,
         arguments: List<KSType>,
-        router: KSType,
+        content: ScreenContent,
     ): ScreenEntryModel {
         val route = arguments.first()
             .expandAlias()
         val name = createPropertyName(property)
         return ScreenEntryModel(
             property = name,
             route = route.toTypeName(),
             isResultRoute = (route.declaration as KSClassDeclaration).findSuperClass(RESULT_ROUTE) != null,
             routeEntry = RouteEntry(route = route.toClassName(), entry = name.canonicalName),
-            view = arguments[2].toTypeName(),
-            viewModel = arguments.last()
-                .expandAlias()
-                .toClassName(),
-            router = router.toTypeName(),
+            content = content,
             params = arguments[1].toTypeName()
                 .takeIf { type -> type != UNIT },
         )
     }
 
     private fun createPropertyName(property: KSPropertyDeclaration): MemberName {
         val packageName = property.packageName
         val simpleName = property.simpleName
         return MemberName(packageName.asString(), simpleName.asString())
     }
 
-    private fun isScreenDeclaration(type: KSType): Boolean {
+    private fun getQualifiedName(type: KSType): String? {
         return type.declaration
             .qualifiedName
-            ?.asString() == SCREEN_DECLARATION
+            ?.asString()
     }
 }
```

`StrataTypes.kt`:
```diff
     const val VIEW_MODEL = "io.github.nakulov.strata.screen.viewmodel.StrataViewModel"
+    const val INJECTED_SCREEN = "io.github.nakulov.strata.dagger.screen.InjectedScreen"
     const val SCREEN_SCOPE = "io.github.nakulov.strata.dagger.scope.ScreenScope"
```

`EntryNames.kt`:
```diff
         const val PARTS = "parts"
+        const val SCREEN = "screen"
         const val ROUTER = "router"
```

`ComponentCode.kt`:
```diff
+import io.github.nakulov.strata.dagger.ksp.entry.ScreenContent
 import io.github.nakulov.strata.dagger.ksp.entry.ScreenEntryModel
@@ функция createComponent @@
         .build()
-    val parts = StrataNames.screenParts
-        .parameterizedBy(
-            entry.view,
-            entry.viewModel,
-            entry.router,
-        )
     val params = entry.params
     val instances = listOfNotNull(params?.let { type -> "params" to type })
     val component = createSubcomponent(
         names.component,
         subcomponent,
-        result = EntryNames.PARTS to parts,
+        result = createContentResult(entry.content),
     )
     return component.addAnnotation(StrataNames.screenScope)
         .addType(createFactory(names.component, instances))
         .build()
 }
 
+// Имя и тип функции, через которую компонент отдаёт содержимое экрана.
+private fun createContentResult(content: ScreenContent): Pair<String, TypeName> {
+    return when (content) {
+        is ScreenContent.Parts -> EntryNames.PARTS to createPartsType(content)
+        is ScreenContent.Custom -> EntryNames.SCREEN to content.screen
+    }
+}
+
+private fun createPartsType(content: ScreenContent.Parts): TypeName {
+    return StrataNames.screenParts
+        .parameterizedBy(
+            content.view,
+            content.viewModel,
+            content.router,
+        )
+}
+
 // Компонент Router: создаётся заново при каждом появлении экрана, навигацию и лог видит только он.
```

`ModuleCode.kt`:
```diff
+import io.github.nakulov.strata.dagger.ksp.entry.ScreenContent
 import io.github.nakulov.strata.dagger.ksp.entry.ScreenEntryModel
@@ функция createFactoryBody @@
     val paramsArgument = if (entry.params == null) "" else "%entry:M.params(route)"
+    val screen = when (entry.content) {
+        is ScreenContent.Parts -> "%plainScreen:M(%viewModel:T::class,·component.${EntryNames.PARTS}())"
+        is ScreenContent.Custom -> "component.${EntryNames.SCREEN}()"
+    }
     val format = """
         |return·%screen:M<%route:T$resultArgument>(%entry:M.presentation,·%entry:M.transitions)·{·route·->
         |⇥%remember:M(
         |⇥key·=·%key:S,
         |componentSupplier·=·{·${EntryNames.COMPONENTS}.${EntryNames.CREATE}($paramsArgument)·},
-        |screenFunction·=·{·component·->·%plainScreen:M(%viewModel:T::class,·component.${EntryNames.PARTS}())·},
+        |screenFunction·=·{·component·->·$screen·},
         |⇤).Content()
```

- [x] 4. Запустить `./gradlew :strata-dagger-ksp:test --tests '*CustomContentReaderSpec*' :strata-dagger:desktopTest --tests '*InjectedScreenSpec*'` — `BUILD SUCCESSFUL`
- [x] 5. Запустить `./gradlew :strata-dagger-ksp:check :strata-dagger:check` — `BUILD SUCCESSFUL`
- [x] 6. Коммит — тест и код вместе: «Процессор создаёт экран со своим классом»

### Приёмка
- [x] Запустить `./gradlew :strata-dagger-ksp:check :strata-dagger:check` — `BUILD SUCCESSFUL`
- [x] Что даёт этот PR — проверено: экран со своим классом собирается с Dagger и открывается на desktop
- [x] Крайние случаи обработаны: данные из маршрута, результат, без навигации, два базовых класса, `typealias`, класс с параметром типа, Router из другого процессора

## PR 3: ошибки своего класса видны при сборке
**Объём:** `strata-dagger-ksp` — ошибки класса и класс без объявления, README; 20 файлов, ещё 2 удаляются

### Задача 3: ошибки класса и его объявления
- Создать: `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/symbol/IsInjected.kt` — создаёт ли класс Dagger; вход: `KSClassDeclaration.isInjected(): Boolean`
- Создать: `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/symbol/GetShortName.kt` — имя класса для ошибок; вход: `KSType.getShortName(): String`
- Создать: `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/entry/FindScopedViewMessage.kt` — ошибка `@ScreenScope` на View, общая для обеих форм
- Создать: `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/entry/CustomScreenMistakes.kt` — ошибки объявленного класса
- Создать: `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/injected/InjectedClassFinder.kt` — ищет наследников с `@Inject`
- Создать: `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/injected/InjectedClasses.kt` — хранит найденные классы и возвращает их в пересборку
- Создать: `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/code/ClassesFile.kt` — сводный файл классов
- Создать: `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/forgotten/ForgottenScreens.kt` — классы экранов без объявления
- Создать: `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/forgotten/ForgottenClasses.kt` — забытые ViewModel и экраны вместе: одна причина — одна ошибка
- Перенести: `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/viewmodel/ForgottenViewModels.kt` → `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/forgotten/ForgottenViewModels.kt` — и поиск через `InjectedClasses`
- Перенести: `strata-dagger-ksp/src/test/kotlin/io/github/nakulov/strata/dagger/ksp/viewmodel/ForgottenViewModelsSpec.kt`, `ForgottenViewModelsSpecData.kt` → `strata-dagger-ksp/src/test/kotlin/io/github/nakulov/strata/dagger/ksp/forgotten/` — меняется только `package`, в лимит PR не входят
- Изменить: `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/entry/EntryMistakes.kt` — общие функции имени и ошибки View
- Изменить: `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/entry/CustomContentReader.kt` — отдаёт ошибки класса
- Изменить: `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/entry/EntryReading.kt:14` — `Rejected` хранит содержимое
- Изменить: `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/entry/ScreenEntryReader.kt` — передаёт содержимое в `Rejected`
- Изменить: `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/ScreenEntryProcessor.kt` — `ForgottenClasses` вместо `ForgottenViewModels`
- Удалить: `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/code/ViewModelsFile.kt`, `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/viewmodel/InjectedViewModelFinder.kt` — их заменили `ClassesFile` и `InjectedClassFinder`
- Создать: `strata-dagger-ksp/src/test/kotlin/io/github/nakulov/strata/dagger/ksp/entry/CustomScreenMistakesSpec.kt`, `CustomScreenMistakesSpecData.kt` — ошибки объявленного класса
- Создать: `strata-dagger-ksp/src/test/kotlin/io/github/nakulov/strata/dagger/ksp/forgotten/ForgottenScreensSpec.kt`, `ForgottenScreensSpecData.kt` — класс без объявления
- Изменить: `strata-dagger/README.md` — раздел «Свой класс экрана», ошибки, время жизни

- [x] 1. Падающие тесты: ошибки объявленного класса и класса без объявления

`CustomScreenMistakesSpec.kt`:
```kotlin
package io.github.nakulov.strata.dagger.ksp.entry

import io.github.nakulov.kotestkit.case
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.kotestkit.withGivens
import io.github.nakulov.strata.dagger.ksp.SCREEN_CODE
import io.github.nakulov.strata.dagger.ksp.fixture.compileEntry
import io.kotest.core.spec.style.BehaviorSpec

class CustomScreenMistakesSpec : BehaviorSpec({
    withGivens(
        nameFn = { case -> "свой класс экрана: ${case.arg1}" },
        case(
            arg1 = "без @Inject",
            arg2 = makeManualScreen(),
            arg3 = makeManualScreenError(),
        ),
        case(
            arg1 = "с @ScreenScope",
            arg2 = makeScopedScreen(),
            arg3 = makeScopedScreenError(),
        ),
        case(
            arg1 = "с @ScreenScope на View",
            arg2 = makeScopedViewScreen(),
            arg3 = makeScopedViewScreenError(),
        ),
        // Все ошибки сразу: иначе их пришлось бы исправлять по одной за сборку.
        case(
            arg1 = "private-объявление, без @Inject и с @ScreenScope",
            arg2 = makeMistakenScreen(),
            arg3 = makeMistakenScreenErrors(),
        ),
        // Причину называет Dagger: частей экрана у класса нет.
        case(
            arg1 = "части экрана приходят не из Dagger",
            arg2 = makeNoPartsScreen(),
            arg3 = makeNoPartsScreenError(),
        ),
    ) { _, code, expected ->
        shouldReturnTest(expected) { compileEntry(SCREEN_CODE, code).outcome }
    }
})
```

`CustomScreenMistakesSpecData.kt`:
```kotlin
package io.github.nakulov.strata.dagger.ksp.entry

import io.github.nakulov.strata.dagger.ksp.COMPILATION_ERROR
import io.github.nakulov.strata.dagger.ksp.VIEW_MODEL_CODE

// Первая строка кода случая в makeScreenCode.
private const val ENTRY_PLACE = "Source1.kt:12"
private const val NO_INJECT_ERROR = "$ENTRY_PLACE: Добавь @Inject конструктору SearchScreen: экран создаёт Dagger"
private const val SCOPED_SCREEN_ERROR =
    "$ENTRY_PLACE: Убери @ScreenScope с SearchScreen: экран переживёт поворот вместе со старой View"
private const val ENTRY =
    "@ScreenEntry internal val searchEntry = createCustomScreenEntry<SearchRoute, SearchScreen>()"
private const val PARTS = "parts: ScreenParts<SearchView, SearchViewModel, SearchRouter>"
private const val BASE =
    "InjectedScreen<SearchViewState, NoEvents, NoActions, SearchRouter, SearchViewModel>(SearchViewModel::class, parts)"

fun makeManualScreen(): String {
    return makeScreenCode(
        code = """$ENTRY
        class SearchScreen($PARTS) : $BASE""",
    )
}

fun makeManualScreenError(): List<String> {
    return listOf(COMPILATION_ERROR, NO_INJECT_ERROR)
}

fun makeScopedScreen(): String {
    return makeScreenCode(
        code = """$ENTRY
        @ScreenScope class SearchScreen @Inject constructor($PARTS) : $BASE""",
    )
}

fun makeScopedScreenError(): List<String> {
    return listOf(COMPILATION_ERROR, SCOPED_SCREEN_ERROR)
}

fun makeScopedViewScreen(): String {
    return makeScreenCode(
        code = """$ENTRY
        class SearchScreen @Inject constructor(
            parts: ScreenParts<ScopedView, SearchViewModel, SearchRouter>,
        ) : $BASE

        @ScreenScope
        class ScopedView @Inject constructor() : StrataView<SearchViewState, NoEvents, NoActions>() {
            @Composable
            override fun Content(state: SearchViewState, actions: NoActions) = Unit
        }""",
    )
}

fun makeScopedViewScreenError(): List<String> {
    return listOf(
        COMPILATION_ERROR,
        "$ENTRY_PLACE: Убери @ScreenScope с ScopedView: View переживёт поворот и останется со старыми данными",
    )
}

fun makeMistakenScreen(): String {
    return makeScreenCode(
        code = """@ScreenEntry private val searchEntry = createCustomScreenEntry<SearchRoute, SearchScreen>()
        @ScreenScope class SearchScreen($PARTS) : $BASE""",
    )
}

fun makeMistakenScreenErrors(): List<String> {
    return listOf(
        COMPILATION_ERROR,
        "$ENTRY_PLACE: Объявление экрана не может быть private: сделай его internal",
        NO_INJECT_ERROR,
        SCOPED_SCREEN_ERROR,
    )
}

fun makeNoPartsScreen(): String {
    return makeScreenCode(
        code = """$ENTRY
        class PartsHolder($PARTS) { val value = parts }
        class SearchScreen @Inject constructor(holder: PartsHolder) :
            InjectedScreen<SearchViewState, NoEvents, NoActions, SearchRouter, SearchViewModel>(
                SearchViewModel::class,
                holder.value,
            )
        @dagger.Component(modules = [SearchEntryModule::class])
        interface AppComponent {
            fun screens(): Set<io.github.nakulov.strata.navigation.screen.ScreenFactory<*>>
        }""",
    )
}

fun makeNoPartsScreenError(): List<String> {
    return listOf(
        COMPILATION_ERROR,
        "Source1.kt:20: [Dagger/MissingBinding] search.PartsHolder cannot be provided without an @Inject constructor " +
            "or an @Provides-annotated method.",
    )
}

// Без компонента приложения: иначе к ошибке объявления добавилась бы ошибка Dagger о ненайденном модуле экрана.
private fun makeScreenCode(code: String): String {
    return """
        package search

        import androidx.compose.runtime.Composable
        import io.github.nakulov.strata.dagger.entry.*
        import io.github.nakulov.strata.dagger.scope.ScreenScope
        import io.github.nakulov.strata.dagger.screen.*
        import io.github.nakulov.strata.screen.news.*
        import io.github.nakulov.strata.screen.view.*
        import io.github.nakulov.strata.screen.viewmodel.StrataViewModel
        import javax.inject.Inject
        import kotlinx.coroutines.flow.*
        $code
        $VIEW_MODEL_CODE
    """
}
```

`ForgottenScreensSpec.kt`:
```kotlin
package io.github.nakulov.strata.dagger.ksp.forgotten

import io.github.nakulov.kotestkit.TestOptions
import io.github.nakulov.kotestkit.case
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.kotestkit.withGivens
import io.github.nakulov.strata.dagger.ksp.SCREEN_CODE
import io.github.nakulov.strata.dagger.ksp.fixture.compileEntry
import io.github.nakulov.strata.dagger.ksp.makeCompiled
import io.kotest.core.spec.style.BehaviorSpec

class ForgottenScreensSpec : BehaviorSpec({
    withGivens(
        nameFn = { case -> "класс экрана: ${case.arg1}" },
        // Ошибка одна: о ViewModel этого экрана второго сообщения нет.
        case(
            arg1 = "без объявления",
            arg2 = makeForgottenScreen(),
            arg3 = makeForgottenScreenError(),
        ),
        case(
            arg1 = "без объявления, а его View и ViewModel объявлены без класса",
            arg2 = makeUnusedScreen(),
            arg3 = makeUnusedScreenError(),
        ),
        case(
            arg1 = "без объявления и без @Inject",
            arg2 = makeManualScreen(),
            arg3 = makeCompiled(),
        ),
        case(
            arg1 = "abstract без объявления",
            arg2 = makeBaseScreen(),
            arg3 = makeCompiled(),
        ),
        case(
            arg1 = "open с параметром типа, без объявления",
            arg2 = makeOpenBaseScreen(),
            arg3 = makeUnusedScreenError(),
        ),
        // Одна причина — одно сообщение.
        case(
            arg1 = "в объявлении с ошибкой",
            arg2 = makeRejectedScreen(),
            arg3 = makeRejectedScreenError(),
        ),
        // О ненайденной ViewModel сообщает сам Dagger.
        case(
            arg1 = "без объявления, ViewModel не найдена",
            arg2 = makeUnresolvedScreen(),
            arg3 = makeUnresolvedScreenError(),
        ),
    ) { _, code, expected ->
        shouldReturnTest(expected) { compileEntry(SCREEN_CODE, code).outcome }
    }

    shouldReturnTest(expected = SCREENS_CODE, options = TestOptions(name = "сводный файл называет класс экрана")) {
        compileEntry(SCREEN_CODE, makeDeclaredScreen()).files["StrataScreens.kt"]
    }
})
```

`ForgottenScreensSpecData.kt`:
```kotlin
package io.github.nakulov.strata.dagger.ksp.forgotten

import io.github.nakulov.strata.dagger.ksp.COMPILATION_ERROR
import io.github.nakulov.strata.dagger.ksp.VIEW_MODEL_CODE

private const val FORGOTTEN = "Экран SearchScreen не объявлен: добавь @ScreenEntry с " +
    "createCustomScreenEntry<…, SearchScreen>(). Если это базовый класс, сделай его abstract"
private const val PLAIN_ENTRY =
    "@ScreenEntry internal val searchEntry = createScreenEntry<SearchRoute, SearchView, SearchViewModel>()"
private const val PARAMETERS = "parts: ScreenParts<SearchView, SearchViewModel, SearchRouter>"
private const val BASE =
    "InjectedScreen<SearchViewState, NoEvents, NoActions, SearchRouter, SearchViewModel>(SearchViewModel::class, parts)"
private const val SCREEN = "class SearchScreen @Inject constructor($PARAMETERS) : $BASE"

const val SCREENS_CODE = """// search.SearchScreen
package io.github.nakulov.strata.dagger.index

"""

fun makeForgottenScreen(): String {
    return makeScreenCode(code = SCREEN)
}

fun makeForgottenScreenError(): List<String> {
    return listOf(COMPILATION_ERROR, "Source1.kt:11: $FORGOTTEN")
}

fun makeUnusedScreen(): String {
    return makeScreenCode(
        code = """$PLAIN_ENTRY
        $SCREEN""",
    )
}

fun makeUnusedScreenError(): List<String> {
    return listOf(COMPILATION_ERROR, "Source1.kt:12: $FORGOTTEN")
}

fun makeManualScreen(): String {
    return makeScreenCode(
        code = """$PLAIN_ENTRY
        class SearchScreen($PARAMETERS) : $BASE""",
    )
}

fun makeBaseScreen(): String {
    return makeScreenCode(
        code = """$PLAIN_ENTRY
        abstract class SearchScreen($PARAMETERS) : $BASE""",
    )
}

// ViewModel этого класса — параметр типа, а не класс.
fun makeOpenBaseScreen(): String {
    return makeScreenCode(
        code = """$PLAIN_ENTRY
        open class SearchScreen<VM : StrataViewModel<SearchViewState, NoEvents, NoActions, SearchRouter>>
        @Inject constructor(
            viewModelClass: kotlin.reflect.KClass<VM>,
            parts: ScreenParts<SearchView, VM, SearchRouter>,
        ) : InjectedScreen<SearchViewState, NoEvents, NoActions, SearchRouter, VM>(viewModelClass, parts)""",
    )
}

fun makeRejectedScreen(): String {
    return makeScreenCode(
        code = """@ScreenEntry private val searchEntry = createCustomScreenEntry<SearchRoute, SearchScreen>()
        $SCREEN""",
    )
}

fun makeRejectedScreenError(): List<String> {
    return listOf(
        COMPILATION_ERROR,
        "Source1.kt:11: Объявление экрана не может быть private: сделай его internal",
    )
}

fun makeUnresolvedScreen(): String {
    return makeScreenCode(
        code = """$PLAIN_ENTRY
        class SearchScreen @Inject constructor(parts: ScreenParts<SearchView, MissingViewModel, SearchRouter>) :
            InjectedScreen<SearchViewState, NoEvents, NoActions, SearchRouter, MissingViewModel>(
                MissingViewModel::class,
                parts,
            )""",
    )
}

fun makeUnresolvedScreenError(): List<String> {
    return listOf(
        COMPILATION_ERROR,
        "Source1.kt:12: $FORGOTTEN",
        "e: [ksp] InjectProcessingStep was unable to process 'SearchScreen(io.github.nakulov.strata.dagger.screen." +
            "ScreenParts<search.SearchView,MissingViewModel,search.SearchRouter>)' because 'MissingViewModel' could " +
            "not be resolved.",
    )
}

fun makeDeclaredScreen(): String {
    return makeScreenCode(
        code = """@ScreenEntry internal val searchEntry = createCustomScreenEntry<SearchRoute, SearchScreen>()
        $SCREEN""",
    )
}

private fun makeScreenCode(code: String): String {
    return """
        package search

        import io.github.nakulov.strata.dagger.entry.*
        import io.github.nakulov.strata.dagger.screen.*
        import io.github.nakulov.strata.screen.news.*
        import io.github.nakulov.strata.screen.view.*
        import io.github.nakulov.strata.screen.viewmodel.StrataViewModel
        import javax.inject.Inject
        import kotlinx.coroutines.flow.*

        $code
        $VIEW_MODEL_CODE
    """
}
```

- [x] 2. Запустить `./gradlew :strata-dagger-ksp:test --tests '*CustomScreenMistakesSpec*' --tests '*ForgottenScreensSpec*'` — падает на проверке, что приходит вместо ожидаемого:
  - «без @Inject», «с @ScreenScope», «с @ScreenScope на View», «без объявления, а его View и ViewModel объявлены без класса» — `but was:<["OK"]>`;
  - «private-объявление, без @Inject и с @ScreenScope» — только ошибка о `private`;
  - «без объявления» — «Экран с SearchViewModel не объявлен: добавь @ScreenEntry с createScreenEntry<…, SearchViewModel>()»;
  - «без объявления, ViewModel не найдена» — только строка `InjectProcessingStep`;
  - «open с параметром типа, без объявления» — `but was:<["OK"]>`;
  - «сводный файл называет класс экрана» — файла нет, `null`
- [x] 3. Минимальный код: ошибки объявленного класса

`IsInjected.kt`:
```kotlin
package io.github.nakulov.strata.dagger.ksp.symbol

import com.google.devtools.ksp.getConstructors
import com.google.devtools.ksp.symbol.KSClassDeclaration

// Dagger принимает обе аннотации.
private const val JAVAX_INJECT = "javax.inject.Inject"
private const val JAKARTA_INJECT = "jakarta.inject.Inject"

// Класс создаёт Dagger: на одном из конструкторов есть @Inject.
internal fun KSClassDeclaration.isInjected(): Boolean {
    return getConstructors().any { constructor ->
        constructor.hasAnnotation(JAVAX_INJECT) || constructor.hasAnnotation(JAKARTA_INJECT)
    }
}
```

`GetShortName.kt`:
```kotlin
package io.github.nakulov.strata.dagger.ksp.symbol

import com.google.devtools.ksp.symbol.KSType

// Имя класса без пакета — для текста ошибок.
internal fun KSType.getShortName(): String {
    return declaration.simpleName
        .asString()
}
```

`FindScopedViewMessage.kt`:
```kotlin
package io.github.nakulov.strata.dagger.ksp.entry

import com.google.devtools.ksp.symbol.KSType
import io.github.nakulov.strata.dagger.ksp.symbol.StrataTypes
import io.github.nakulov.strata.dagger.ksp.symbol.getShortName
import io.github.nakulov.strata.dagger.ksp.symbol.hasAnnotation

// null — у View нет @ScreenScope. Ошибка одна у обеих форм объявления.
internal fun findScopedViewMessage(view: KSType): String? {
    val viewClass = view.declaration
    return "Убери @ScreenScope с ${view.getShortName()}: View переживёт поворот и останется со старыми данными"
        .takeIf { _ -> viewClass.hasAnnotation(StrataTypes.SCREEN_SCOPE) }
}
```

`CustomScreenMistakes.kt`:
```kotlin
package io.github.nakulov.strata.dagger.ksp.entry

import com.google.devtools.ksp.getConstructors
import com.google.devtools.ksp.symbol.KSClassDeclaration
import com.google.devtools.ksp.symbol.KSType
import io.github.nakulov.strata.dagger.ksp.symbol.StrataTypes
import io.github.nakulov.strata.dagger.ksp.symbol.expandAlias
import io.github.nakulov.strata.dagger.ksp.symbol.getShortName
import io.github.nakulov.strata.dagger.ksp.symbol.hasAnnotation
import io.github.nakulov.strata.dagger.ksp.symbol.isInjected

private const val SCREEN_PARTS = "io.github.nakulov.strata.dagger.screen.ScreenParts"

// Находит ошибки в своём классе экрана. Типы частей сверяет компилятор: их связывает InjectedScreen.
internal class CustomScreenMistakes {

    fun find(screen: KSType): List<String> {
        val name = screen.getShortName()
        val screenClass = screen.declaration as KSClassDeclaration
        return listOfNotNull(
            "Добавь @Inject конструктору $name: экран создаёт Dagger"
                .takeIf { _ -> !screenClass.isInjected() },
            "Убери @ScreenScope с $name: экран переживёт поворот вместе со старой View"
                .takeIf { _ -> screenClass.hasAnnotation(StrataTypes.SCREEN_SCOPE) },
            findView(screenClass)?.let { view -> findScopedViewMessage(view) },
        )
    }

    // InjectedScreen знает только StrataView<…>. Сам класс View виден в частях, которые экран просит у Dagger.
    private fun findView(screenClass: KSClassDeclaration): KSType? {
        val parts = screenClass.getConstructors()
            .flatMap { constructor -> constructor.parameters }
            .map { parameter -> parameter.type }
            .map { reference -> reference.resolve() }
            .map { type -> type.expandAlias() }
            .firstOrNull { type -> isScreenParts(type) }
        val view = parts?.let { type -> type.arguments.first() }
        return view?.type
            ?.resolve()
            ?.expandAlias()
    }

    private fun isScreenParts(type: KSType): Boolean {
        return type.declaration
            .qualifiedName
            ?.asString() == SCREEN_PARTS
    }
}
```

`CustomContentReader.kt`:
```diff
     private val typesReader = CustomScreenTypesReader()
+    private val mistakes = CustomScreenMistakes()
@@ функция read @@
-        return ContentReading(content = content, messages = emptyList())
+        return ContentReading(content = content, messages = mistakes.find(screen))
```

`EntryMistakes.kt`:
```diff
 import com.google.devtools.ksp.symbol.KSType
 import com.squareup.kotlinpoet.ksp.toTypeName
-import io.github.nakulov.strata.dagger.ksp.symbol.StrataTypes
-import io.github.nakulov.strata.dagger.ksp.symbol.hasAnnotation
+import io.github.nakulov.strata.dagger.ksp.symbol.getShortName
@@ функция find @@
         val differences = findDifferences(types.view, types.viewModel)
-        val viewName = getSimpleName(view)
-        val viewClass = view.declaration
         return listOfNotNull(
-            "$viewName не подходит к ${getSimpleName(viewModel)}: ${differences.joinToString()}"
+            "${view.getShortName()} не подходит к ${viewModel.getShortName()}: ${differences.joinToString()}"
                 .takeIf { _ -> differences.isNotEmpty() },
-            "Убери @ScreenScope с $viewName: View переживёт поворот и останется со старыми данными"
-                .takeIf { _ -> viewClass.hasAnnotation(StrataTypes.SCREEN_SCOPE) },
+            findScopedViewMessage(view),
         )
     }
@@ сравнение типов, до конца файла @@
         if (view.isAssignableFrom(viewModel) && viewModel.isAssignableFrom(view)) return null
-        val viewName = getSimpleName(view)
-        val viewModelName = getSimpleName(viewModel)
+        val viewName = view.getShortName()
+        val viewModelName = viewModel.getShortName()
         // Короткие имена совпали — разница в пакете или в параметре типа, её видно только в полном имени.
         return if (viewName == viewModelName) {
             "разные $name — ${view.toTypeName()} и ${viewModel.toTypeName()}"
         } else {
             "разные $name — $viewName и $viewModelName"
         }
     }
-
-    private fun getSimpleName(type: KSType): String {
-        return type.declaration
-            .simpleName
-            .asString()
-    }
 }
```

`EntryReading.kt`:
```diff
-import com.squareup.kotlinpoet.ClassName
-
 // Чем закончилось чтение объявления.
@@ класс Rejected @@
-    // В объявлении ошибки: messages — все сразу, чтобы не исправлять их по одной за сборку. viewModel — чтобы не
-    // назвать её экран ещё и необъявленным; null — аннотация стоит не на объявлении экрана.
+    // В объявлении ошибки: messages — все сразу, чтобы не исправлять их по одной за сборку. content — чтобы не назвать
+    // его классы ещё и необъявленными; null — аннотация стоит не на объявлении экрана.
     data class Rejected(
         val messages: List<String>,
-        val viewModel: ClassName? = null,
+        val content: ScreenContent? = null,
     ) : EntryReading
```

`ScreenEntryReader.kt`:
```diff
-            EntryReading.Rejected(messages = messages, viewModel = content.viewModel)
+            EntryReading.Rejected(messages = messages, content = content)
```

- [x] 4. Минимальный код: классы экранов без объявления

Удалить `code/ViewModelsFile.kt` и `viewmodel/InjectedViewModelFinder.kt`.

`ClassesFile.kt`:
```kotlin
package io.github.nakulov.strata.dagger.ksp.code

import com.squareup.kotlinpoet.ClassName
import com.squareup.kotlinpoet.FileSpec

// Файл Kotlin без классов, а не ресурс: ресурс с одним именем из двух модулей не дал бы собрать Android-приложение.
// Комментарий перечисляет классы, которые KSP при пересборке заново показывает процессору.
internal fun createClassesFile(fileName: String, classes: List<ClassName>): FileSpec {
    val names = classes.joinToString(separator = "\n") { className -> className.canonicalName }
    return FileSpec.builder(StrataNames.INDEX_PACKAGE, fileName)
        .addFileComment(format = "%L", names)
        .build()
}
```

`InjectedClassFinder.kt`:
```kotlin
package io.github.nakulov.strata.dagger.ksp.injected

import com.google.devtools.ksp.isAbstract
import com.google.devtools.ksp.processing.Resolver
import com.google.devtools.ksp.symbol.KSClassDeclaration
import com.google.devtools.ksp.symbol.KSDeclarationContainer
import io.github.nakulov.strata.dagger.ksp.symbol.findSuperClass
import io.github.nakulov.strata.dagger.ksp.symbol.isInjected

// Находит наследников baseName, которые создаёт Dagger. Без @Inject на конструкторе их собирают руками, а
// абстрактный класс — база для других: объявлять их не нужно.
internal class InjectedClassFinder(
    private val baseName: String,
) {

    fun find(resolver: Resolver): List<KSClassDeclaration> {
        return resolver.getAllFiles()
            .flatMap { file -> findClasses(file) }
            .filter { declaration -> isInjectedChild(declaration) }
            .toList()
    }

    private fun findClasses(container: KSDeclarationContainer): Sequence<KSClassDeclaration> {
        return container.declarations
            .filterIsInstance<KSClassDeclaration>()
            .flatMap { declaration -> sequenceOf(declaration) + findClasses(declaration) }
    }

    private fun isInjectedChild(declaration: KSClassDeclaration): Boolean {
        return !declaration.isAbstract() && declaration.isInjected() && declaration.findSuperClass(baseName) != null
    }
}
```

`InjectedClasses.kt`:
```kotlin
package io.github.nakulov.strata.dagger.ksp.injected

import com.google.devtools.ksp.processing.CodeGenerator
import com.google.devtools.ksp.processing.Dependencies
import com.google.devtools.ksp.processing.Resolver
import com.google.devtools.ksp.symbol.KSClassDeclaration
import com.squareup.kotlinpoet.ksp.toClassName
import com.squareup.kotlinpoet.ksp.writeTo
import io.github.nakulov.strata.dagger.ksp.code.createClassesFile

// Наследники baseName с @Inject из самого модуля. fileName — сводный файл, который возвращает их в каждую пересборку.
internal class InjectedClasses(
    private val codeGenerator: CodeGenerator,
    baseName: String,
    private val fileName: String,
) {

    var declarations = emptyList<KSClassDeclaration>()
        private set

    private val finder = InjectedClassFinder(baseName)
    private var hasClassesFile = false

    // Вызывается в каждом проходе: класс из прошлого прохода KSP показать уже не может и падает.
    fun update(resolver: Resolver) {
        declarations = finder.find(resolver)
    }

    // При пересборке KSP показывает только изменённые файлы. Файл, который зависит от всех этих классов, возвращает их
    // в каждую пересборку: иначе удалённое объявление осталось бы незамеченным. Вызывается, когда прочитаны все
    // объявления: до этого не найден класс, чей базовый класс создаёт другой процессор.
    fun generateFile() {
        if (declarations.isEmpty() || hasClassesFile) return
        hasClassesFile = true
        val sources = declarations.mapNotNull { declaration -> declaration.containingFile }
            .distinct()
        val dependencies = Dependencies(aggregating = true, sources = sources.toTypedArray())
        val names = declarations.map { declaration -> declaration.toClassName() }
            .sorted()
        createClassesFile(fileName, names).writeTo(codeGenerator, dependencies)
    }
}
```

`ForgottenScreens.kt`:
```kotlin
package io.github.nakulov.strata.dagger.ksp.forgotten

import com.google.devtools.ksp.processing.CodeGenerator
import com.google.devtools.ksp.processing.KSPLogger
import com.google.devtools.ksp.processing.Resolver
import com.google.devtools.ksp.symbol.KSClassDeclaration
import com.squareup.kotlinpoet.ClassName
import com.squareup.kotlinpoet.ParameterizedTypeName
import com.squareup.kotlinpoet.TypeName
import com.squareup.kotlinpoet.ksp.toClassName
import io.github.nakulov.strata.dagger.ksp.entry.CustomScreenTypesReader
import io.github.nakulov.strata.dagger.ksp.injected.InjectedClasses
import io.github.nakulov.strata.dagger.ksp.symbol.StrataTypes

// Классы экранов с @Inject, которые не называет ни одно объявление модуля: такой класс молча не использовался бы, даже
// если экран с теми же View и ViewModel объявлен без него.
internal class ForgottenScreens(
    codeGenerator: CodeGenerator,
    private val logger: KSPLogger,
) {

    private val typesReader = CustomScreenTypesReader()
    private val injected = InjectedClasses(
        codeGenerator,
        StrataTypes.INJECTED_SCREEN,
        fileName = "StrataScreens",
    )
    private val declared = mutableSetOf<TypeName>()
    private var viewModels = emptyMap<ClassName, ClassName>()

    // Объявление называет экран вместе с параметрами типа, а сравниваются классы.
    fun addDeclared(screen: TypeName) {
        declared += (screen as? ParameterizedTypeName)?.rawType ?: screen
    }

    fun updateInjected(resolver: Resolver) {
        injected.update(resolver)
        viewModels = injected.declarations
            .mapNotNull { screen ->
                val types = typesReader.read(screen.asStarProjectedType())
                types?.let { found -> screen.toClassName() to found.viewModel }
            }
            .toMap()
    }

    fun generateFile() {
        injected.generateFile()
    }

    // ViewModel забытых экранов: причина у них одна с экраном, второе сообщение о ней не нужно.
    fun findViewModels(): List<ClassName> {
        return findForgotten().mapNotNull { screen -> viewModels[screen.toClassName()] }
    }

    fun report() {
        findForgotten().forEach { screen -> logger.error(createMessage(screen), screen) }
    }

    private fun findForgotten(): List<KSClassDeclaration> {
        return injected.declarations
            .filterNot { screen -> screen.toClassName() in declared }
    }

    private fun createMessage(screen: KSClassDeclaration): String {
        val name = screen.simpleName
            .asString()
        return "Экран $name не объявлен: добавь @ScreenEntry с createCustomScreenEntry<…, $name>(). " +
            "Если это базовый класс, сделай его abstract"
    }
}
```

`ForgottenClasses.kt`:
```kotlin
package io.github.nakulov.strata.dagger.ksp.forgotten

import com.google.devtools.ksp.processing.CodeGenerator
import com.google.devtools.ksp.processing.KSPLogger
import com.google.devtools.ksp.processing.Resolver
import io.github.nakulov.strata.dagger.ksp.entry.ScreenContent

// Классы модуля, которые должно назвать объявление экрана: ViewModel и свои классы экранов.
internal class ForgottenClasses(
    codeGenerator: CodeGenerator,
    logger: KSPLogger,
) {

    private val viewModels = ForgottenViewModels(codeGenerator, logger)
    private val screens = ForgottenScreens(codeGenerator, logger)

    fun addDeclared(content: ScreenContent) {
        viewModels.addDeclared(content.viewModel)
        if (content is ScreenContent.Custom) {
            screens.addDeclared(content.screen)
        }
    }

    // Вызывается в каждом проходе: класс из прошлого прохода KSP показать уже не может и падает.
    fun updateInjected(resolver: Resolver) {
        viewModels.updateInjected(resolver)
        screens.updateInjected(resolver)
    }

    // Вызывается, когда прочитаны все объявления.
    fun generateFiles() {
        viewModels.generateFile()
        screens.generateFile()
    }

    // Класс экрана без объявления и его ViewModel — одна причина, поэтому сообщение только об экране.
    fun report() {
        screens.findViewModels()
            .forEach { viewModel -> viewModels.addDeclared(viewModel) }
        screens.report()
        viewModels.report()
    }
}
```

`ForgottenViewModels.kt` — перенести из `viewmodel/` в `forgotten/` вместе с `ForgottenViewModelsSpec.kt` и `ForgottenViewModelsSpecData.kt`; в спеке и её данных меняется только `package`, той же строкой:
```diff
-package io.github.nakulov.strata.dagger.ksp.viewmodel
+package io.github.nakulov.strata.dagger.ksp.forgotten
 
 import com.google.devtools.ksp.processing.CodeGenerator
-import com.google.devtools.ksp.processing.Dependencies
 import com.google.devtools.ksp.processing.KSPLogger
@@ импорты KotlinPoet и свои @@
 import com.squareup.kotlinpoet.ksp.toClassName
-import com.squareup.kotlinpoet.ksp.writeTo
-import io.github.nakulov.strata.dagger.ksp.code.createViewModelsFile
+import io.github.nakulov.strata.dagger.ksp.injected.InjectedClasses
+import io.github.nakulov.strata.dagger.ksp.symbol.StrataTypes
 
 // ViewModel с @Inject, которые не называет ни одно объявление модуля: их экран молча не попал бы в приложение.
 internal class ForgottenViewModels(
-    private val codeGenerator: CodeGenerator,
+    codeGenerator: CodeGenerator,
     private val logger: KSPLogger,
 ) {
 
-    private val finder = InjectedViewModelFinder()
+    private val injected = InjectedClasses(
+        codeGenerator,
+        StrataTypes.VIEW_MODEL,
+        fileName = "StrataViewModels",
+    )
     private val declared = mutableSetOf<ClassName>()
-    private var injected = emptyList<KSClassDeclaration>()
-    private var hasViewModelsFile = false
 
     fun addDeclared(viewModel: ClassName) {
         declared += viewModel
     }
 
-    // Вызывается в каждом проходе: класс из прошлого прохода KSP показать уже не может и падает.
     fun updateInjected(resolver: Resolver) {
-        injected = finder.find(resolver)
+        injected.update(resolver)
     }
 
-    // При пересборке KSP показывает только изменённые файлы. Файл, который зависит от всех ViewModel, возвращает их в
-    // каждую пересборку: иначе удалённое объявление осталось бы незамеченным. Вызывается, когда прочитаны все
-    // объявления: до этого не найдена ViewModel, чей базовый класс создаёт другой процессор.
     fun generateFile() {
-        if (injected.isEmpty() || hasViewModelsFile) return
-        hasViewModelsFile = true
-        val sources = injected.mapNotNull { viewModel -> viewModel.containingFile }
-            .distinct()
-        val dependencies = Dependencies(aggregating = true, sources = sources.toTypedArray())
-        val names = injected.map { viewModel -> viewModel.toClassName() }
-            .sorted()
-        createViewModelsFile(names).writeTo(codeGenerator, dependencies)
+        injected.generateFile()
     }
 
     fun report() {
-        injected.filterNot { viewModel -> viewModel.toClassName() in declared }
+        injected.declarations
+            .filterNot { viewModel -> viewModel.toClassName() in declared }
             .forEach { viewModel -> logger.error(createMessage(viewModel), viewModel) }
     }
```

`ScreenEntryProcessor.kt`:
```diff
 import io.github.nakulov.strata.dagger.ksp.entry.ScreenEntryReader
+import io.github.nakulov.strata.dagger.ksp.forgotten.ForgottenClasses
 import io.github.nakulov.strata.dagger.ksp.index.IndexedScreen
 import io.github.nakulov.strata.dagger.ksp.route.OwnRoutes
-import io.github.nakulov.strata.dagger.ksp.viewmodel.ForgottenViewModels
@@ поля @@
     private val ownRoutes = OwnRoutes(logger)
-    private val forgottenViewModels = ForgottenViewModels(codeGenerator, logger)
+    private val forgottenClasses = ForgottenClasses(codeGenerator, logger)
@@ функция process @@
         ownRoutes.updateDuplicates(resolver)
-        forgottenViewModels.updateInjected(resolver)
+        forgottenClasses.updateInjected(resolver)
@@ функция process, ветка areEntriesRead @@
         return if (areEntriesRead) {
-            forgottenViewModels.generateFile()
+            forgottenClasses.generateFiles()
             appGenerator.generate(
@@ функция reportModule @@
         ownRoutes.reportDuplicates()
-        // Объявление, тип которого не нашёлся, могло назвать любую ViewModel: пока его не исправят, о забытых молчим.
+        // Объявление, тип которого не нашёлся, могло назвать любой класс: пока его не исправят, о забытых молчим.
         if (areEntriesRead) {
-            forgottenViewModels.report()
+            forgottenClasses.report()
         }
@@ функция reject @@
-        reading.viewModel?.let { viewModel -> forgottenViewModels.addDeclared(viewModel) }
+        reading.content?.let { content -> forgottenClasses.addDeclared(content) }
@@ функция generate @@
         ownRoutes.add(entry.routeEntry)
-        forgottenViewModels.addDeclared(entry.viewModel)
+        forgottenClasses.addDeclared(entry.content)
```

- [x] 5. README `strata-dagger/README.md`

Перед разделом «Компонент приложения»:
````markdown
## Свой класс экрана

Нужен, когда у экрана есть свой код или общий с другими экранами базовый класс. Экрану без своего кода хватает
`createScreenEntry`.

```kotlin
class SearchScreen
@Inject constructor(
    parts: ScreenParts<SearchView, SearchViewModel, SearchRouter>,
    analytics: Analytics,
) : InjectedScreen<SearchViewState, SearchEvent, SearchActions, SearchRouter, SearchViewModel>(
    viewModelClass = SearchViewModel::class,
    parts = parts,
) {

    init {
        analytics.onScreenShown(name = "search")
    }
}

@ScreenEntry
internal val searchEntry = createCustomScreenEntry<SearchRoute, SearchScreen>()
```

- Данные из маршрута — вторым типом и `params`, как у `createScreenEntry`.
- Объект класса создаётся заново при повороте и при возврате на экран. Состояние в его полях не храни: ему место во
  ViewModel. Код в `init` может сработать несколько раз.
- Базовых классов может быть несколько. `@Inject` нужен только последнему, базовые — `abstract`.

````

Таблица ошибок:
```diff
-| `@ScreenEntry ставится на свойство верхнего уровня` | вынеси объявление из класса; его значение — `createScreenEntry<…>(…)` |
+| `@ScreenEntry ставится на свойство верхнего уровня` | вынеси объявление из класса; его значение — `createScreenEntry<…>(…)` или `createCustomScreenEntry<…>(…)` |
@@ та же таблица, строка о забытой ViewModel @@
 | `Экран с SearchViewModel не объявлен`               | добавь объявление; у базового класса убери `@Inject`                  |
+| `Экран SearchScreen не объявлен`                    | добавь объявление; базовый класс сделай `abstract`                    |
+| `Добавь @Inject конструктору SearchScreen`          | поставь `@Inject`: свой класс экрана создаёт Dagger                   |
+| `Убери @ScreenScope с SearchScreen`                 | убери аннотацию: экран создаётся заново при каждом повороте           |
```

Таблица времени жизни:
```diff
-| View, Router                            | новые   | отпускаются  | создаются с нуля  |
+| View, Router, свой класс экрана         | новые   | отпускаются  | создаются с нуля  |
```

- [x] 6. Запустить `./gradlew :strata-dagger-ksp:test --tests '*CustomScreenMistakesSpec*' --tests '*ForgottenScreensSpec*'` — `BUILD SUCCESSFUL`
- [x] 7. Запустить `./gradlew :strata-dagger-ksp:check` — `BUILD SUCCESSFUL`
- [x] 8. Коммит — тест, код и README вместе: «Ошибки своего класса экрана видны при сборке»

### Приёмка
- [x] Запустить `./gradlew :strata-dagger-ksp:check :strata-dagger:check` — `BUILD SUCCESSFUL`
- [x] Что даёт этот PR — проверено: забытый класс, нет `@Inject`, `@ScreenScope` — каждая ошибка на своей строке
- [x] Крайние случаи обработаны: класс без `@Inject` и `abstract` ошибок не дают; `open` с параметром типа — даёт; о ViewModel забытого экрана второго сообщения нет
- [x] Документация: `strata-dagger/README.md`

## PR 4: зависимость подключается к одному экрану
**Объём:** `modules` в `@ScreenEntry`, процессор, экран заказов в магазине, README; 20 файлов

### Задача 4: `modules` в `@ScreenEntry`
- Изменить: `strata-dagger/src/commonMain/kotlin/io/github/nakulov/strata/dagger/entry/ScreenEntry.kt` — параметр `modules`
- Изменить командой: `strata-dagger/api/android/strata-dagger.api`, `strata-dagger/api/desktop/strata-dagger.api` — порождённые файлы API
- Создать: `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/symbol/FindAnnotation.kt` — находит аннотацию по имени; вход: `KSAnnotated.findAnnotation(name: String): KSAnnotation?`
- Изменить: `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/symbol/HasAnnotation.kt:6` — через `findAnnotation`
- Изменить: `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/symbol/StrataTypes.kt:6` — `SCREEN_ENTRY`
- Создать: `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/entry/EntryModulesReader.kt` — читает `modules`; вход: `read(property: KSPropertyDeclaration): List<ClassName>?`
- Изменить: `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/entry/ScreenEntryModel.kt` — поле `modules`
- Изменить: `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/entry/ScreenEntryReader.kt` — передаёт модули в модель
- Изменить: `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/code/ComponentCode.kt` — модули в компоненте экрана
- Изменить: `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/ScreenEntryProcessor.kt:22` — константа уходит в `StrataTypes`
- Создать: `strata-dagger-ksp/src/test/kotlin/io/github/nakulov/strata/dagger/ksp/entry/EntryModulesReaderSpec.kt`, `EntryModulesReaderSpecData.kt` — случаи модулей экрана
- Изменить: `strata-dagger-ksp/src/test/kotlin/io/github/nakulov/strata/dagger/ksp/fixture/OtherProcessor.kt:9` — модуль, который создаёт другой процессор
- Изменить: `strata-dagger/README.md` — раздел «Модули экрана»

- [x] 1. Падающий тест: модуль из `modules` видит только его экран

`EntryModulesReaderSpec.kt`:
```kotlin
package io.github.nakulov.strata.dagger.ksp.entry

import io.github.nakulov.kotestkit.case
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.kotestkit.withGivens
import io.github.nakulov.strata.dagger.ksp.SCREEN_CODE
import io.github.nakulov.strata.dagger.ksp.fixture.compileEntry
import io.github.nakulov.strata.dagger.ksp.makeCompiled
import io.kotest.core.spec.style.BehaviorSpec

class EntryModulesReaderSpec : BehaviorSpec({
    withGivens(
        nameFn = { case -> "модули экрана: ${case.arg1}" },
        case(
            arg1 = "два internal, зависимости получают View и Router",
            arg2 = makeTwoModulesEntry(),
            arg3 = makeCompiled(),
        ),
        case(
            arg1 = "у экрана со своим классом",
            arg2 = makeCustomScreenModulesEntry(),
            arg3 = makeCompiled(),
        ),
        case(
            arg1 = "через typealias",
            arg2 = makeAliasModuleEntry(),
            arg3 = makeCompiled(),
        ),
        case(
            arg1 = "модуль создаёт другой процессор",
            arg2 = makeGeneratedModuleEntry(),
            arg3 = makeCompiled(),
        ),
        case(
            arg1 = "второй экран не видит модуль первого",
            arg2 = makeForeignModuleEntry(),
            arg3 = makeForeignModuleError(),
        ),
        case(
            arg1 = "модуля не существует",
            arg2 = makeMissingModuleEntry(),
            arg3 = makeMissingModuleError(),
        ),
    ) { _, code, expected ->
        shouldReturnTest(expected) { compileEntry(SCREEN_CODE, code).outcome }
    }
})
```

`EntryModulesReaderSpecData.kt`:
```kotlin
package io.github.nakulov.strata.dagger.ksp.entry

import io.github.nakulov.strata.dagger.ksp.COMPILATION_ERROR
import io.github.nakulov.strata.dagger.ksp.VIEW_MODEL_CODE

private const val TITLE_ENTRY = "TitleEntryModule::class"
private const val TITLE_MODULE = """
        @Module
        internal object TitleModule {
            @Provides
            fun provideTitle(): String = "title"
        }
"""

// String без модуля Dagger создать не может: экран собирается, только если модуль подключён.
private const val TITLE_VIEW = """
        class TitleView @Inject constructor(
            title: String,
        ) : StrataView<SearchViewState, NoEvents, NoActions>() {
            @Composable
            override fun Content(state: SearchViewState, actions: NoActions) = Unit
        }
"""

fun makeTwoModulesEntry(): String {
    return makeModulesCode(
        modules = TITLE_ENTRY,
        code = """
        @ScreenEntry(modules = [TitleModule::class, CountModule::class])
        internal val titleEntry = createScreenEntry<SearchRoute, TitleView, CountViewModel>()

        @Module
        internal object CountModule {
            @Provides
            fun provideCount(): Int = 1
        }

        class CountRouter @Inject constructor(
            count: Int,
            logger: StrataScreenLogger,
        ) : Router<NoNavigation, NoActions>(NoNavigation::class, logger) {
            override fun onNavigation(news: NoNavigation) = Unit
        }

        class CountViewModel @Inject constructor() :
            StrataViewModel<SearchViewState, NoEvents, NoActions, CountRouter>(
                features = emptyList(),
                eventClass = NoEvents::class,
            ) {
            override val viewState: StateFlow<SearchViewState> = MutableStateFlow(SearchViewState())
            override val actions: NoActions = NoActions
        }
        $TITLE_MODULE
        $TITLE_VIEW""",
    )
}

fun makeCustomScreenModulesEntry(): String {
    return makeModulesCode(
        modules = TITLE_ENTRY,
        code = """
        @ScreenEntry(modules = [TitleModule::class])
        internal val titleEntry = createCustomScreenEntry<SearchRoute, TitleScreen>()

        class TitleScreen @Inject constructor(
            parts: ScreenParts<SearchView, SearchViewModel, SearchRouter>,
            title: String,
        ) : InjectedScreen<SearchViewState, NoEvents, NoActions, SearchRouter, SearchViewModel>(
            SearchViewModel::class,
            parts,
        )
        $TITLE_MODULE
        $VIEW_MODEL_CODE""",
    )
}

fun makeAliasModuleEntry(): String {
    return makeTitleCode(
        module = "AliasModule",
        code = """
        internal typealias AliasModule = TitleModule
        $TITLE_MODULE""",
    )
}

fun makeGeneratedModuleEntry(): String {
    return makeTitleCode(module = "GeneratedModule", code = "")
}

fun makeForeignModuleEntry(): String {
    return makeModulesCode(
        modules = "SearchEntryModule::class, TitleEntryModule::class",
        code = """
        object TitleRoute : Route

        @ScreenEntry(modules = [TitleModule::class])
        internal val searchEntry = createScreenEntry<SearchRoute, SearchView, SearchViewModel>()
        @ScreenEntry
        internal val titleEntry = createScreenEntry<TitleRoute, TitleView, SearchViewModel>()
        $TITLE_MODULE
        $TITLE_VIEW
        $VIEW_MODEL_CODE""",
    )
}

fun makeForeignModuleError(): List<String> {
    return listOf(
        COMPILATION_ERROR,
        "Source1.kt:20: [Dagger/MissingBinding] java.lang.String cannot be provided without an @Inject constructor " +
            "or an @Provides-annotated method.",
    )
}

// Без компонента приложения: иначе добавилась бы ошибка Dagger о ненайденном модуле экрана.
fun makeMissingModuleEntry(): String {
    return """
        package search

        import io.github.nakulov.strata.dagger.entry.*

        @ScreenEntry(modules = [MissingModule::class])
        internal val searchEntry = createScreenEntry<SearchRoute, SearchView, SearchViewModel>()
        $VIEW_MODEL_CODE"""
}

fun makeMissingModuleError(): List<String> {
    return listOf(COMPILATION_ERROR, "Source1.kt:5:33 Unresolved reference 'MissingModule'.")
}

private fun makeTitleCode(module: String, code: String): String {
    return makeModulesCode(
        modules = TITLE_ENTRY,
        code = """
        @ScreenEntry(modules = [$module::class])
        internal val titleEntry = createScreenEntry<SearchRoute, TitleView, SearchViewModel>()
        $code
        $TITLE_VIEW
        $VIEW_MODEL_CODE""",
    )
}

private fun makeModulesCode(modules: String, code: String): String {
    return """
        package search

        import androidx.compose.runtime.Composable
        import dagger.Component
        import dagger.Module
        import dagger.Provides
        import io.github.nakulov.strata.dagger.entry.*
        import io.github.nakulov.strata.dagger.screen.*
        import io.github.nakulov.strata.navigation.Route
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

`OtherProcessor.kt`:
```diff
 package search
 
+import dagger.Module
+import dagger.Provides
 import io.github.nakulov.strata.screen.log.StrataScreenLogger
@@ после GeneratedState @@
 class GeneratedState : ViewState
 
+@Module
+object GeneratedModule {
+
+    @Provides
+    fun provideTitle(): String = "title"
+}
+
 abstract class GeneratedViewModel : StrataViewModel<SearchViewState, NoEvents, NoActions, SearchRouter>(
@@ комментарий класса @@
-// Чужой процессор: создаёт Router, состояние и базовую ViewModel, которых ещё нет, когда объявление читается
-// первый раз.
+// Чужой процессор: создаёт Router, состояние, модуль Dagger и базовую ViewModel, которых ещё нет, когда объявление
+// читается первый раз.
```

- [x] 2. Запустить `./gradlew :strata-dagger-ksp:test --tests '*EntryModulesReaderSpec*'` — падает на проверке, 5 случаев: `expected:<["OK"]> but was:<["COMPILATION_ERROR", "… [Dagger/MissingBinding] java.lang.String cannot be provided …"]>`, а у ненайденного модуля лишняя строка `No parameter with name 'modules' found.`; случай «второй экран не видит модуль первого» зелёный и на старом коде
- [x] 3. Минимальный код: параметр аннотации и модули в компоненте экрана

`ScreenEntry.kt`:
````diff
 package io.github.nakulov.strata.dagger.entry
 
+import kotlin.reflect.KClass
+
 /**
@@ KDoc и класс @@
  * попадает сам.
  *
+ * Объекты из [modules] видит только этот экран: его View, ViewModel, Router и свой класс. Созданный модулем объект
+ * с `@ScreenScope` живёт, пока экран есть в стеке. Тот же модуль у другого экрана создаст свои объекты.
+ *
  * ### Пример
  * ```
- * @ScreenEntry
+ * @ScreenEntry(modules = [SearchFormatModule::class])
  * internal val searchEntry = createScreenEntry<SearchRoute, SearchView, SearchViewModel>()
  * ```
+ *
+ * @property modules модули Dagger, которые нужны только этому экрану; могут быть `internal`
  */
 @Target(AnnotationTarget.PROPERTY)
 @Retention(AnnotationRetention.BINARY)
-public annotation class ScreenEntry
+public annotation class ScreenEntry(
+    val modules: Array<KClass<*>> = [],
+)
````

`FindAnnotation.kt`:
```kotlin
package io.github.nakulov.strata.dagger.ksp.symbol

import com.google.devtools.ksp.symbol.KSAnnotated
import com.google.devtools.ksp.symbol.KSAnnotation

// name — полное имя аннотации.
internal fun KSAnnotated.findAnnotation(name: String): KSAnnotation? {
    return annotations.firstOrNull { annotation ->
        val type = annotation.annotationType
            .resolve()
        val qualifiedName = type.declaration
            .qualifiedName
        qualifiedName?.asString() == name
    }
}
```

`HasAnnotation.kt`:
```diff
 internal fun KSAnnotated.hasAnnotation(name: String): Boolean {
-    return annotations.map { annotation -> annotation.annotationType }
-        .map { reference -> reference.resolve() }
-        .map { type -> type.declaration }
-        .any { declaration ->
-            val qualifiedName = declaration.qualifiedName
-            qualifiedName?.asString() == name
-        }
+    return findAnnotation(name) != null
 }
```

`StrataTypes.kt`:
```diff
 internal object StrataTypes {
 
+    const val SCREEN_ENTRY = "io.github.nakulov.strata.dagger.entry.ScreenEntry"
     const val VIEW_MODEL = "io.github.nakulov.strata.screen.viewmodel.StrataViewModel"
```

`EntryModulesReader.kt`:
```kotlin
package io.github.nakulov.strata.dagger.ksp.entry

import com.google.devtools.ksp.symbol.KSPropertyDeclaration
import com.google.devtools.ksp.symbol.KSType
import com.squareup.kotlinpoet.ClassName
import com.squareup.kotlinpoet.ksp.toClassName
import io.github.nakulov.strata.dagger.ksp.symbol.StrataTypes
import io.github.nakulov.strata.dagger.ksp.symbol.expandAlias
import io.github.nakulov.strata.dagger.ksp.symbol.findAnnotation
import io.github.nakulov.strata.dagger.ksp.symbol.isUnresolved

// Читает modules из @ScreenEntry. Подходит ли класс Dagger, проверяет сам Dagger.
internal class EntryModulesReader {

    // null — один из модулей ещё не найден.
    fun read(property: KSPropertyDeclaration): List<ClassName>? {
        val annotation = requireNotNull(property.findAnnotation(StrataTypes.SCREEN_ENTRY))
        // Аргумент у аннотации один.
        val argument = annotation.arguments
            .single()
        val modules = (argument.value as List<*>).map { module -> module as? KSType }
        if (modules.any { module -> module == null || module.isUnresolved() }) return null
        return modules.filterNotNull()
            .map { module -> module.expandAlias() }
            .map { module -> module.toClassName() }
    }
}
```

`ScreenEntryModel.kt`:
```diff
     val content: ScreenContent,
+    // Модули Dagger, которые пользователь подключил только к этому экрану.
+    val modules: List<ClassName>,
     // null — экрану не нужны данные при открытии.
     val params: TypeName? = null,
 ) {
```

`ScreenEntryReader.kt`:
```diff
+import com.squareup.kotlinpoet.ClassName
 import com.squareup.kotlinpoet.MemberName
@@ поля @@
 internal class ScreenEntryReader {
 
+    private val modulesReader = EntryModulesReader()
     private val contentReaders = mapOf(
@@ функция read @@
         val reading = contentReader.read(arguments.drop(COMMON_ARGUMENTS)) ?: return EntryReading.Unresolved
-        val content = reading.content
+        val modules = modulesReader.read(property) ?: return EntryReading.Unresolved
         val messages = findMessages(property, reading)
         return if (messages.isEmpty()) {
             val entry = createModel(
-                property,
-                arguments,
-                content,
+                property = property,
+                arguments = arguments,
+                content = reading.content,
+                modules = modules,
             )
             EntryReading.Ready(entry = entry)
         } else {
-            EntryReading.Rejected(messages = messages, content = content)
+            EntryReading.Rejected(messages = messages, content = reading.content)
         }
@@ функция createModel @@
         content: ScreenContent,
+        modules: List<ClassName>,
     ): ScreenEntryModel {
@@ создание ScreenEntryModel @@
             content = content,
+            modules = modules,
             params = arguments[1].toTypeName()
```

`ComponentCode.kt`:
```diff
 import com.squareup.kotlinpoet.ClassName
+import com.squareup.kotlinpoet.CodeBlock
 import com.squareup.kotlinpoet.FunSpec
@@ последние импорты KotlinPoet @@
 import com.squareup.kotlinpoet.TypeSpec
+import com.squareup.kotlinpoet.joinToCode
 import dagger.BindsInstance
@@ функция createComponent @@
         names.routerBindings
     }
+    val modules = (listOf(routerModule) + entry.modules)
+        .map { module -> CodeBlock.of(format = "%T::class", module) }
+        .joinToCode(prefix = "modules = [", suffix = "]")
     val subcomponent = AnnotationSpec.builder(Subcomponent::class)
-        .addMember(format = "modules = [%T::class]", routerModule)
+        .addMember(modules)
         .build()
```

`ScreenEntryProcessor.kt`:
```diff
 import io.github.nakulov.strata.dagger.ksp.route.OwnRoutes
+import io.github.nakulov.strata.dagger.ksp.symbol.StrataTypes
 
-private const val SCREEN_ENTRY = "io.github.nakulov.strata.dagger.entry.ScreenEntry"
 private const val STRATA_APP = "io.github.nakulov.strata.dagger.app.StrataApp"
@@ функция process @@
-        val readings = resolver.getSymbolsWithAnnotation(SCREEN_ENTRY)
+        val readings = resolver.getSymbolsWithAnnotation(StrataTypes.SCREEN_ENTRY)
```

- [x] 4. Обновить файлы API: `./gradlew :strata-dagger:updateKotlinAbi` — `BUILD SUCCESSFUL`; у `ScreenEntry` в обоих `strata-dagger.api` появилась строка `public abstract fun modules ()[Ljava/lang/Class;`
- [x] 5. README `strata-dagger/README.md`, перед разделом «Компонент приложения»
````markdown
## Модули экрана

Зависимость, которую Dagger не создаст сам, отдаёт модуль. Если она нужна одному экрану, назови модуль в объявлении:

```kotlin
@ScreenEntry(modules = [SearchFormatModule::class])
internal val searchEntry = createScreenEntry<SearchRoute, SearchView, SearchViewModel>()
```

Что где подключать:

| Зависимость                                       | Где                                                     |
|---------------------------------------------------|---------------------------------------------------------|
| База, HTTP-клиент, всё общее для экранов          | `modules` компонента приложения                         |
| Нужна одному экрану                               | `modules` в `@ScreenEntry`                              |
| Данные из маршрута                                | `params` объявления                                     |
| Два разных объекта одного типа, например клиента  | свой `@Qualifier` у каждого                             |

- Модуль, названный у двух экранов, даёт каждому свои объекты. Один объект на оба экрана — в компоненте приложения.
- Один объект на экран — `@ScreenScope` у функции модуля.
- Подменить такой модуль в тесте нельзя: он часть экрана. Зависимость, которую тест подменяет, подключай в компоненте.

````
- [x] 6. Запустить `./gradlew :strata-dagger-ksp:test --tests '*EntryModulesReaderSpec*'` — `BUILD SUCCESSFUL`
- [x] 7. Запустить `./gradlew :strata-dagger:check :strata-dagger-ksp:check` — `BUILD SUCCESSFUL`
- [x] 8. Коммит — тест, код, файлы API и README вместе: «Модули Dagger подключаются к одному экрану»

### Задача 5: `OrderFormatter` в магазине
- Создать: `sample/dagger/orders/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/orders/main/view/OrderFormatter.kt` — строка заказа; вход: `createLine(order: OrderModel): String`
- Создать: `sample/dagger/orders/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/orders/main/view/OrderFormatterModule.kt` — модуль экрана заказов
- Изменить: `sample/dagger/orders/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/orders/main/view/OrdersView.kt:25` — строку создаёт `OrderFormatter`
- Изменить: `sample/dagger/orders/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/orders/OrdersScreens.kt:9` — `modules` в объявлении
- Создать: `sample/dagger/orders/src/desktopTest/kotlin/io/github/nakulov/strata/sample/dagger/orders/main/view/OrderFormatterSpec.kt` — строка заказа

- [x] 1. Тест: строка заказа — товар и количество через разделитель

`OrderFormatterSpec.kt`:
```kotlin
package io.github.nakulov.strata.sample.dagger.orders.main.view

import io.github.nakulov.kotestkit.TestOptions
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.strata.sample.dagger.order.storage.api.model.OrderModel
import io.kotest.core.spec.style.BehaviorSpec

class OrderFormatterSpec : BehaviorSpec({
    shouldReturnTest(expected = "Чайник, 2", options = TestOptions(name = "товар и количество через разделитель")) {
        OrderFormatter(separator = ", ").createLine(order = OrderModel(productName = "Чайник", quantity = 2))
    }
})
```

- [x] 2. Минимальный код: форматирование в модуле экрана

`OrderFormatter.kt`:
```kotlin
package io.github.nakulov.strata.sample.dagger.orders.main.view

import io.github.nakulov.strata.sample.dagger.order.storage.api.model.OrderModel

// Строка заказа: «Чайник × 2».
internal class OrderFormatter(
    private val separator: String,
) {

    fun createLine(order: OrderModel): String {
        return order.productName + separator + order.quantity
    }
}
```

`OrderFormatterModule.kt`:
```kotlin
package io.github.nakulov.strata.sample.dagger.orders.main.view

import dagger.Module
import dagger.Provides

private const val QUANTITY_SEPARATOR = " × "

// Модуль одного экрана: разделитель — строка, без модуля Dagger её не создаст.
@Module
internal object OrderFormatterModule {

    @Provides
    fun provideOrderFormatter(): OrderFormatter {
        return OrderFormatter(separator = QUANTITY_SEPARATOR)
    }
}
```

`OrdersView.kt`:
```diff
 private const val NO_ORDERS = "Заказов пока нет"
-private const val QUANTITY_SEPARATOR = " × "
 
 // В панели только заголовок: своего Router у экрана нет, назад возвращает система.
 internal class OrdersView
-@Inject constructor() : StrataView<OrdersViewState, NoEvents, NoActions>() {
+@Inject constructor(
+    private val orderFormatter: OrderFormatter,
+) : StrataView<OrdersViewState, NoEvents, NoActions>() {
@@ строка списка @@
                 Text(
-                    text = order.productName + QUANTITY_SEPARATOR + order.quantity,
+                    text = orderFormatter.createLine(order),
                     modifier = Modifier.padding(all = SCREEN_PADDING.dp),
```

`OrdersScreens.kt`:
```diff
 import io.github.nakulov.strata.sample.dagger.orders.main.router.OrdersRoute
+import io.github.nakulov.strata.sample.dagger.orders.main.view.OrderFormatterModule
 import io.github.nakulov.strata.sample.dagger.orders.main.view.OrdersView
 import io.github.nakulov.strata.sample.dagger.orders.main.viewmodel.OrdersViewModel
 
-@ScreenEntry
+@ScreenEntry(modules = [OrderFormatterModule::class])
 internal val ordersEntry = createScreenEntry<OrdersRoute, OrdersView, OrdersViewModel>()
```

- [x] 3. Запустить `./gradlew :sample:dagger:orders:desktopTest --tests '*OrderFormatterSpec*'` — `BUILD SUCCESSFUL`
- [x] 4. Запустить `./gradlew :sample:dagger:orders:check` — `BUILD SUCCESSFUL`
- [x] 5. Коммит — тест и код вместе: «Экран заказов в магазине подключает свой модуль Dagger»

### Приёмка
- [x] Запустить `./gradlew :strata-dagger:check :strata-dagger-ksp:check :sample:dagger:orders:check :sample:dagger:app-desktop:check` — `BUILD SUCCESSFUL`
- [x] Что даёт этот PR — проверено: экран заказов получает `OrderFormatter` из своего модуля, приложения магазина не правились
- [x] Крайние случаи обработаны: два модуля, свой класс экрана, `typealias`, модуль из другого процессора, модуль чужого экрана не виден
- [x] Документация: `strata-dagger/README.md`

## PR 5: функция с `@ContractEntry` создаёт модуль Dagger
**Объём:** `contract` в `strata-dagger` и `strata-dagger-ksp`; 19 файлов

### Задача 6: чтение и модуль контракта
- Создать: `strata-dagger/src/commonMain/kotlin/io/github/nakulov/strata/dagger/contract/ContractEntry.kt` — аннотация контракта
- Изменить командой: `strata-dagger/api/android/strata-dagger.api`, `strata-dagger/api/desktop/strata-dagger.api` — порождённые файлы API
- Создать: `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/contract/ContractEntryModel.kt` — прочитанное объявление
- Создать: `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/contract/ContractReading.kt` — чем закончилось чтение
- Создать: `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/contract/ContractEntryReader.kt` — читает функцию; вход: `read(function: KSFunctionDeclaration): ContractReading`
- Создать: `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/contract/ContractNames.kt` — имена созданных классов
- Создать: `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/contract/ContractFile.kt` — созданный файл контракта
- Создать: `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/code/IncludingModuleCode.kt` — публичный модуль, общий для экрана и контракта
- Изменить: `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/code/ModuleCode.kt:15` — без `createModule`
- Изменить: `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/code/EntryFile.kt:10` — `createIncludingModule`
- Изменить: `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/symbol/StrataTypes.kt` — `CONTRACT_ENTRY`
- Создать: `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/contract/ContractEntries.kt` — контракты модуля; вход: `processNew(resolver: Resolver): List<KSFunctionDeclaration>`
- Изменить: `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/ScreenEntryProcessor.kt` — читает контракты
- Создать: `strata-dagger-ksp/src/test/kotlin/io/github/nakulov/strata/dagger/ksp/contract/ContractEntryReaderSpec.kt`, `ContractEntryReaderSpecData.kt` — ошибки объявления
- Создать: `strata-dagger-ksp/src/test/kotlin/io/github/nakulov/strata/dagger/ksp/contract/ContractEntriesSpec.kt`, `ContractEntriesSpecData.kt` — созданный модуль
- Изменить: `strata-dagger-ksp/src/test/kotlin/io/github/nakulov/strata/dagger/ksp/fixture/OtherProcessor.kt` — контракт, который создаёт другой процессор

- [x] 1. Тест: ошибки объявления и созданный модуль

`ContractEntryReaderSpec.kt`:
```kotlin
package io.github.nakulov.strata.dagger.ksp.contract

import io.github.nakulov.kotestkit.case
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.kotestkit.withGivens
import io.github.nakulov.strata.dagger.ksp.fixture.compileEntry
import io.kotest.core.spec.style.BehaviorSpec

class ContractEntryReaderSpec : BehaviorSpec({
    withGivens(
        nameFn = { case -> "@ContractEntry: ${case.arg1}" },
        case(
            arg1 = "на функции с другим результатом",
            arg2 = makeTextContract(),
            arg3 = makeNotContractError(),
        ),
        case(
            arg1 = "на функции без результата",
            arg2 = makeUnitContract(),
            arg3 = makeNotContractError(),
        ),
        case(
            arg1 = "на функции с параметром",
            arg2 = makeParameterContract(),
            arg3 = makeNotContractError(),
        ),
        case(
            arg1 = "на функции с параметром типа",
            arg2 = makeGenericContract(),
            arg3 = makeNotContractError(),
        ),
        case(
            arg1 = "на функции-расширении",
            arg2 = makeExtensionContract(),
            arg3 = makeNotContractError(),
        ),
        case(
            arg1 = "на функции внутри объекта",
            arg2 = makeNestedContract(),
            arg3 = makeNotContractError(),
        ),
        case(
            arg1 = "контракт может быть null",
            arg2 = makeNullableContract(),
            arg3 = makeNotContractError(),
        ),
        case(
            arg1 = "на private-функции",
            arg2 = makePrivateContract(),
            arg3 = makePrivateContractError(),
        ),
    ) { _, code, expected ->
        shouldReturnTest(expected) { compileEntry(code).outcome }
    }
})
```

`ContractEntryReaderSpecData.kt`:
```kotlin
package io.github.nakulov.strata.dagger.ksp.contract

import io.github.nakulov.strata.dagger.ksp.COMPILATION_ERROR

private const val ENTRY_PLACE = "Source0.kt:9"
private const val RESULT = "OrdersContract = OrdersContract { _ -> OrdersRoute }"

fun makeTextContract(): String {
    return makeContractCode(function = "@ContractEntry fun createOrdersContract(): String = \"\"")
}

fun makeUnitContract(): String {
    return makeContractCode(function = "@ContractEntry fun createOrdersContract() = Unit")
}

fun makeParameterContract(): String {
    return makeContractCode(function = "@ContractEntry fun createOrdersContract(tab: Int): $RESULT")
}

fun makeGenericContract(): String {
    return makeContractCode(function = "@ContractEntry fun <T> createOrdersContract(): $RESULT")
}

fun makeExtensionContract(): String {
    return makeContractCode(function = "@ContractEntry fun String.createOrdersContract(): $RESULT")
}

fun makeNestedContract(): String {
    return makeContractCode(function = "object Contracts { @ContractEntry fun createOrdersContract(): $RESULT }")
}

fun makeNullableContract(): String {
    return makeContractCode(function = "@ContractEntry fun createOrdersContract(): OrdersContract? = null")
}

fun makeNotContractError(): List<String> {
    return listOf(
        COMPILATION_ERROR,
        "$ENTRY_PLACE: @ContractEntry ставится на функцию верхнего уровня без параметров с результатом ScreenContract",
    )
}

fun makePrivateContract(): String {
    return makeContractCode(function = "@ContractEntry private fun createOrdersContract(): $RESULT")
}

fun makePrivateContractError(): List<String> {
    return listOf(COMPILATION_ERROR, "$ENTRY_PLACE: Контракт не может быть private: сделай его internal")
}

private fun makeContractCode(function: String): String {
    return """
        package orders

        import io.github.nakulov.strata.dagger.contract.ContractEntry
        import io.github.nakulov.strata.navigation.Route
        import io.github.nakulov.strata.navigation.contract.ScreenContract

        object OrdersRoute : Route
        fun interface OrdersContract : ScreenContract<Unit>
        $function
    """
}
```

`ContractEntriesSpec.kt`:
```kotlin
package io.github.nakulov.strata.dagger.ksp.contract

import io.github.nakulov.kotestkit.TestOptions
import io.github.nakulov.kotestkit.case
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.kotestkit.withGivens
import io.github.nakulov.strata.dagger.ksp.SCREEN_CODE
import io.github.nakulov.strata.dagger.ksp.fixture.compileEntry
import io.github.nakulov.strata.dagger.ksp.makeCompiled
import io.kotest.core.spec.style.BehaviorSpec

class ContractEntriesSpec : BehaviorSpec({
    // Модуль с двумя контрактами, один из них — internal.
    val library = compileEntry(SCREEN_CODE, CONTRACT_LIBRARY_CODE)

    given(name = "контракт в модуле экрана") {
        shouldReturnTest(expected = makeCompiled(), options = TestOptions(name = "модуль собирается")) {
            library.outcome
        }
        shouldReturnTest(expected = CONTRACT_MODULE_CODE, options = TestOptions(name = "созданный модуль Dagger")) {
            library.files["CreateOrdersContractModule.kt"]
        }
    }

    withGivens(
        nameFn = { case -> "компонент получает контракт: ${case.arg1}" },
        case(arg1 = "с входом", arg2 = makeInputContract()),
        case(arg1 = "с результатом", arg2 = makeResultContract()),
        case(arg1 = "сам ScreenContract", arg2 = makeBareContract()),
        case(arg1 = "через typealias", arg2 = makeAliasContract()),
        case(arg1 = "тип создаёт другой процессор", arg2 = makeGeneratedContract()),
    ) { _, code ->
        shouldReturnTest(expected = makeCompiled()) { compileEntry(SCREEN_CODE, code).outcome }
    }
})
```

`ContractEntriesSpecData.kt`:
```kotlin
package io.github.nakulov.strata.dagger.ksp.contract

const val CONTRACT_LIBRARY_CODE = """
package orders

import io.github.nakulov.strata.dagger.contract.ContractEntry
import io.github.nakulov.strata.navigation.Route
import io.github.nakulov.strata.navigation.contract.ScreenContract

internal object OrdersRoute : Route

fun interface OrdersContract : ScreenContract<Unit>

@ContractEntry
internal fun createOrdersContract(): OrdersContract = OrdersContract { _ -> OrdersRoute }

// Контракт виден только своему модулю: приложение его подключает, но получить не может.
internal fun interface HiddenContract : ScreenContract<Unit>

@ContractEntry
internal fun createHiddenContract(): HiddenContract = HiddenContract { _ -> OrdersRoute }
"""

const val CONTRACT_MODULE_CODE = """package orders

import dagger.Module
import dagger.Provides

@Module(includes = [CreateOrdersContractBindings::class])
public object CreateOrdersContractModule

@Module
internal object CreateOrdersContractBindings {
  @Provides
  public fun provideContract(): OrdersContract = createOrdersContract()
}
"""

fun makeInputContract(): String {
    return makeContractComponent(
        contract = "ItemContract",
        code = """
        class ItemInput(val id: Long)
        class ItemDetailsRoute(val id: Long) : Route
        fun interface ItemContract : ScreenContract<ItemInput>

        @ContractEntry
        internal fun createItemContract(): ItemContract = ItemContract { input -> ItemDetailsRoute(input.id) }
        """,
    )
}

fun makeResultContract(): String {
    return makeContractComponent(
        contract = "PickerContract",
        code = """
        class PickedItem : NavigationResult
        object PickerRoute : ResultRoute<PickedItem>
        fun interface PickerContract : ResultScreenContract<Unit, PickedItem>

        @ContractEntry
        internal fun createItemContract(): PickerContract = PickerContract { _ -> PickerRoute }
        """,
    )
}

fun makeBareContract(): String {
    return makeContractComponent(
        contract = "ScreenContract<String>",
        code = """
        @ContractEntry
        internal fun createItemContract(): ScreenContract<String> = ScreenContract { _ -> ItemRoute }
        """,
    )
}

fun makeAliasContract(): String {
    return makeContractComponent(
        contract = "ItemContract",
        code = """
        fun interface ItemContract : ScreenContract<Unit>
        typealias AliasContract = ItemContract

        @ContractEntry
        internal fun createItemContract(): AliasContract = ItemContract { _ -> ItemRoute }
        """,
    )
}

fun makeGeneratedContract(): String {
    return makeContractComponent(
        contract = "search.GeneratedContract",
        code = """
        @ContractEntry
        internal fun createItemContract(): search.GeneratedContract = search.GeneratedContract { _ -> ItemRoute }
        """,
    )
}

// Модуль контракта подключён руками: компонент проверяет, что Dagger отдаёт контракт нужного типа.
private fun makeContractComponent(contract: String, code: String): String {
    return """
        package app

        import dagger.Component
        import io.github.nakulov.strata.dagger.contract.ContractEntry
        import io.github.nakulov.strata.navigation.*
        import io.github.nakulov.strata.navigation.contract.*

        object ItemRoute : Route

        @Component(modules = [CreateItemContractModule::class])
        interface ContractComponent {
            fun getContract(): $contract
        }
        $code
    """
}
```

`OtherProcessor.kt`:
```diff
 import dagger.Provides
+import io.github.nakulov.strata.navigation.contract.ScreenContract
 import io.github.nakulov.strata.screen.log.StrataScreenLogger
@@ после GeneratedState @@
 class GeneratedState : ViewState
 
+fun interface GeneratedContract : ScreenContract<Unit>
+
 @Module
@@ комментарий класса @@
-// Чужой процессор: создаёт Router, состояние, модуль Dagger и базовую ViewModel, которых ещё нет, когда объявление
-// читается первый раз.
+// Чужой процессор: создаёт Router, состояние, контракт, модуль Dagger и базовую ViewModel, которых ещё нет, когда
+// объявление читается первый раз.
```

- [x] 2. Минимальный код: аннотация, чтение и созданный модуль

`ContractEntry.kt`:
````kotlin
package io.github.nakulov.strata.dagger.contract

import io.github.nakulov.strata.navigation.contract.ScreenContract

/**
 * Помечает функцию, которая создаёт контракт экрана. По ней `strata-dagger-ksp` создаёт модуль Dagger, который
 * отдаёт контракт приложению.
 *
 * ### Когда
 * Экран открывают из другого модуля через [ScreenContract]. Контракту нужна зависимость — вместо аннотации пишут
 * обычный модуль Dagger и подключают его к приложению.
 *
 * ### Как работает
 * Ставится на функцию верхнего уровня без параметров. Имя модуля — из имени функции: `createFilterContract` →
 * `CreateFilterContractModule`. В компонент приложения с `@StrataApp` модуль попадает сам, и контракт получает любой
 * экран. Один контракт объявляют один раз.
 *
 * Есть ли у маршрута из контракта экран, при сборке не проверяется: без экрана ошибка будет при переходе.
 *
 * ### Пример
 * ```
 * @ContractEntry
 * internal fun createFilterContract(): FilterContract {
 *     return FilterContract { input -> FilterRoute(input.category) }
 * }
 * ```
 */
@Target(AnnotationTarget.FUNCTION)
@Retention(AnnotationRetention.BINARY)
public annotation class ContractEntry
````

`ContractEntryModel.kt`:
```kotlin
package io.github.nakulov.strata.dagger.ksp.contract

import com.squareup.kotlinpoet.MemberName
import com.squareup.kotlinpoet.TypeName

// Объявление контракта: функция и тип, который она создаёт. Дальше чтения типы KSP не идут.
internal data class ContractEntryModel(
    val function: MemberName,
    val contract: TypeName,
)
```

`ContractReading.kt`:
```kotlin
package io.github.nakulov.strata.dagger.ksp.contract

// Чем закончилось чтение объявления контракта.
internal sealed interface ContractReading {

    data class Ready(
        val entry: ContractEntryModel,
    ) : ContractReading

    // Тип ещё не найден: его может создать другой процессор.
    data object Unresolved : ContractReading

    data class Rejected(
        val message: String,
    ) : ContractReading
}
```

`ContractEntryReader.kt`:
```kotlin
package io.github.nakulov.strata.dagger.ksp.contract

import com.google.devtools.ksp.isPrivate
import com.google.devtools.ksp.symbol.FunctionKind
import com.google.devtools.ksp.symbol.KSClassDeclaration
import com.google.devtools.ksp.symbol.KSFunctionDeclaration
import com.google.devtools.ksp.symbol.KSType
import com.squareup.kotlinpoet.MemberName
import com.squareup.kotlinpoet.ksp.toTypeName
import io.github.nakulov.strata.dagger.ksp.symbol.expandAlias
import io.github.nakulov.strata.dagger.ksp.symbol.findSuperClass
import io.github.nakulov.strata.dagger.ksp.symbol.isUnresolved

private const val SCREEN_CONTRACT = "io.github.nakulov.strata.navigation.contract.ScreenContract"
private const val NOT_CONTRACT_ENTRY =
    "@ContractEntry ставится на функцию верхнего уровня без параметров с результатом ScreenContract"
private const val PRIVATE_ENTRY = "Контракт не может быть private: сделай его internal"

// Читает функцию с @ContractEntry в модель.
internal class ContractEntryReader {

    fun read(function: KSFunctionDeclaration): ContractReading {
        val contract = requireNotNull(function.returnType).resolve()
        if (contract.isUnresolved()) return ContractReading.Unresolved
        val message = findMessage(function, contract)
        return if (message == null) {
            val packageName = function.packageName
            val simpleName = function.simpleName
            val entry = ContractEntryModel(
                function = MemberName(packageName.asString(), simpleName.asString()),
                contract = contract.expandAlias()
                    .toTypeName(),
            )
            ContractReading.Ready(entry = entry)
        } else {
            ContractReading.Rejected(message = message)
        }
    }

    private fun findMessage(function: KSFunctionDeclaration, contract: KSType): String? {
        return when {
            !isPlainFunction(function) || !isContract(contract) -> NOT_CONTRACT_ENTRY
            function.isPrivate() -> PRIVATE_ENTRY
            else -> null
        }
    }

    // Созданный модуль вызывает функцию без аргументов: получателя и параметров типа взять неоткуда.
    private fun isPlainFunction(function: KSFunctionDeclaration): Boolean {
        return function.functionKind == FunctionKind.TOP_LEVEL &&
            function.parameters.isEmpty() &&
            function.typeParameters.isEmpty() &&
            function.extensionReceiver == null
    }

    private fun isContract(type: KSType): Boolean {
        val expanded = type.expandAlias()
        val declaration = expanded.declaration as? KSClassDeclaration ?: return false
        val name = declaration.qualifiedName
        val isScreenContract = name?.asString() == SCREEN_CONTRACT
        val isNullable = type.isMarkedNullable || expanded.isMarkedNullable
        return !isNullable && (isScreenContract || declaration.findSuperClass(SCREEN_CONTRACT) != null)
    }
}
```

`ContractNames.kt`:
```kotlin
package io.github.nakulov.strata.dagger.ksp.contract

import com.squareup.kotlinpoet.ClassName
import com.squareup.kotlinpoet.MemberName

// Имена созданных классов — из имени функции: `createOrdersContract` → `CreateOrdersContractModule`.
internal class ContractNames(
    private val function: MemberName,
) {

    val module = ClassName(function.packageName, "${prefix}Module")
    val bindings = ClassName(function.packageName, "${prefix}Bindings")

    // Без поля хранения: свойства выше читают prefix уже при инициализации.
    private val prefix: String
        get() = function.simpleName
            .replaceFirstChar { char -> char.uppercase() }
}
```

`IncludingModuleCode.kt`:
```kotlin
package io.github.nakulov.strata.dagger.ksp.code

import com.squareup.kotlinpoet.AnnotationSpec
import com.squareup.kotlinpoet.ClassName
import com.squareup.kotlinpoet.TypeSpec
import dagger.Module

// Публичный модуль: только его пользователь видит и подключает к своему компоненту.
internal fun createIncludingModule(name: ClassName, bindings: ClassName): TypeSpec {
    val module = AnnotationSpec.builder(Module::class)
        .addMember(format = "includes = [%T::class]", bindings)
        .build()
    return TypeSpec.objectBuilder(name)
        .addAnnotation(module)
        .build()
}
```

`ContractFile.kt`:
```kotlin
package io.github.nakulov.strata.dagger.ksp.contract

import com.squareup.kotlinpoet.AnnotationSpec
import com.squareup.kotlinpoet.FileSpec
import com.squareup.kotlinpoet.FunSpec
import com.squareup.kotlinpoet.KModifier
import com.squareup.kotlinpoet.TypeSpec
import dagger.Module
import dagger.Provides
import io.github.nakulov.strata.dagger.ksp.code.createIncludingModule

// Публичный модуль видит приложение, а контракт отдаёт внутренний: тип контракта может быть internal.
internal fun createContractFile(entry: ContractEntryModel, names: ContractNames): FileSpec {
    return FileSpec.builder(names.module)
        .addType(createIncludingModule(names.module, names.bindings))
        .addType(createContractBindings(entry, names))
        .build()
}

private fun createContractBindings(entry: ContractEntryModel, names: ContractNames): TypeSpec {
    val module = AnnotationSpec.builder(Module::class)
        .build()
    val provideContract = FunSpec.builder(name = "provideContract")
        .addAnnotation(Provides::class)
        .returns(entry.contract)
        .addStatement(format = "return·%M()", entry.function)
        .build()
    return TypeSpec.objectBuilder(names.bindings)
        .addModifiers(KModifier.INTERNAL)
        .addAnnotation(module)
        .addFunction(provideContract)
        .build()
}
```

`ModuleCode.kt` — убрать `createModule`, её заменила `createIncludingModule`:
```diff
-// Публичный модуль: только его пользователь видит и подключает к своему компоненту.
-internal fun createModule(names: EntryNames): TypeSpec {
-    val module = AnnotationSpec.builder(Module::class)
-        .addMember(format = "includes = [%T::class]", names.bindings)
-        .build()
-    return TypeSpec.objectBuilder(names.module)
-        .addAnnotation(module)
-        .build()
-}
-
 // Кладёт фабрику экрана в общий набор экранов приложения.
```

`EntryFile.kt`:
```diff
-        .addType(createModule(names))
+        .addType(createIncludingModule(names.module, names.bindings))
```

`StrataTypes.kt`:
```diff
     const val SCREEN_ENTRY = "io.github.nakulov.strata.dagger.entry.ScreenEntry"
+    const val CONTRACT_ENTRY = "io.github.nakulov.strata.dagger.contract.ContractEntry"
```

`ContractEntries.kt`:
```kotlin
package io.github.nakulov.strata.dagger.ksp.contract

import com.google.devtools.ksp.processing.CodeGenerator
import com.google.devtools.ksp.processing.Dependencies
import com.google.devtools.ksp.processing.KSPLogger
import com.google.devtools.ksp.processing.Resolver
import com.google.devtools.ksp.symbol.KSFunctionDeclaration
import com.squareup.kotlinpoet.ksp.writeTo
import io.github.nakulov.strata.dagger.ksp.symbol.StrataTypes

// Контракты самого модуля: для каждого объявления создаёт модуль Dagger.
internal class ContractEntries(
    private val codeGenerator: CodeGenerator,
    private val logger: KSPLogger,
) {

    private val reader = ContractEntryReader()

    // Создаёт код объявлений этого прохода. Возвращает те, тип которых ещё не найден: KSP покажет их на следующем.
    fun processNew(resolver: Resolver): List<KSFunctionDeclaration> {
        val readings = resolver.getSymbolsWithAnnotation(StrataTypes.CONTRACT_ENTRY)
            .filterIsInstance<KSFunctionDeclaration>()
            .associateWith { function -> reader.read(function) }
        readings.forEach { (function, reading) -> applyReading(function, reading) }
        return readings.filterValues { reading -> reading == ContractReading.Unresolved }
            .keys
            .toList()
    }

    private fun applyReading(function: KSFunctionDeclaration, reading: ContractReading) {
        when (reading) {
            is ContractReading.Ready -> generate(function, reading.entry)
            is ContractReading.Rejected -> logger.error(reading.message, function)
            is ContractReading.Unresolved -> Unit
        }
    }

    private fun generate(function: KSFunctionDeclaration, entry: ContractEntryModel) {
        // aggregating — как у модуля экрана: иначе после правки одного @Component Dagger не увидит созданный модуль.
        val source = requireNotNull(function.containingFile)
        val dependencies = Dependencies(aggregating = true, source)
        val names = ContractNames(entry.function)
        createContractFile(entry, names).writeTo(codeGenerator, dependencies)
    }
}
```

`ScreenEntryProcessor.kt`:
```diff
+import io.github.nakulov.strata.dagger.ksp.contract.ContractEntries
 import io.github.nakulov.strata.dagger.ksp.entry.EntryReading
@@ поля @@
     private val forgottenClasses = ForgottenClasses(codeGenerator, logger)
+    private val contractEntries = ContractEntries(codeGenerator, logger)
@@ функция process @@
             .keys
             .toList()
+        val unresolvedContracts = contractEntries.processNew(resolver)
         areEntriesRead = unresolved.isEmpty()
@@ конец функции process @@
                 ownScreens,
             )
-            emptyList()
+            unresolvedContracts
         } else {
-            unresolved + apps
+            unresolved + unresolvedContracts + apps
         }
```

- [x] 3. Обновить файлы API: `./gradlew :strata-dagger:updateKotlinAbi` — `BUILD SUCCESSFUL`; в обоих `strata-dagger.api` появился `ContractEntry`
- [x] 4. Запустить `./gradlew :strata-dagger-ksp:test --tests '*ContractEntryReaderSpec*' --tests '*ContractEntriesSpec*'` — `BUILD SUCCESSFUL`
- [x] 5. Запустить `./gradlew :strata-dagger:check :strata-dagger-ksp:check` — `BUILD SUCCESSFUL`
- [x] 6. Коммит — тест, код и файлы API вместе: «Функция с @ContractEntry создаёт модуль Dagger»

### Приёмка
- [x] Запустить `./gradlew :strata-dagger:check :strata-dagger-ksp:check` — `BUILD SUCCESSFUL`
- [x] Что даёт этот PR — проверено: компонент, который подключил `CreateItemContractModule`, получает контракт
- [x] Крайние случаи обработаны: вход, результат, сам `ScreenContract`, `typealias`, тип из другого процессора; семь неверных мест аннотации и `private`

## PR 6: контракт попадает в приложение сам
**Объём:** указатель контракта, чтение указателей, `StrataAppModule`, README; 15 файлов

### Задача 7: указатель контракта и `StrataAppModule`
- Создать: `strata-dagger/src/commonMain/kotlin/io/github/nakulov/strata/dagger/index/ContractIndex.kt` — указатель на модуль контракта
- Изменить командой: `strata-dagger/api/android/strata-dagger.api`, `strata-dagger/api/desktop/strata-dagger.api` — порождённые файлы API
- Создать: `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/index/IndexedContract.kt` — контракт, каким его знает указатель
- Создать: `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/index/IndexedModules.kt` — экраны и контракты для приложения
- Изменить: `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/index/IndexReader.kt` — читает оба вида указателей; вход: `read(resolver: Resolver): IndexedModules`
- Изменить: `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/code/IndexFile.kt` — `createContractIndexFile`
- Изменить: `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/code/StrataNames.kt:19` — имя `ContractIndex`
- Изменить: `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/code/AppFile.kt` — контракты в `includes` модуля приложения
- Изменить: `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/app/AppGenerator.kt` — принимает `IndexedModules`
- Изменить: `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/contract/ContractEntries.kt` — создаёт указатель, помнит контракты модуля
- Изменить: `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/ScreenEntryProcessor.kt` — приложение ждёт и контракты
- Изменить: `strata-dagger-ksp/src/test/kotlin/io/github/nakulov/strata/dagger/ksp/contract/ContractEntriesSpec.kt`, `ContractEntriesSpecData.kt` — указатель и приложение
- Изменить: `strata-dagger/README.md` — раздел «Контракты», ошибки контракта

- [x] 1. Падающий тест: указатель создан, приложение получает свой и подключённый контракт

`ContractEntriesSpec.kt`:
```diff
 import io.github.nakulov.strata.dagger.ksp.fixture.compileEntry
+import io.github.nakulov.strata.dagger.ksp.fixture.compileWithLibrary
 import io.kotest.core.spec.style.BehaviorSpec
@@ конец первого given, новые случаи @@
         shouldReturnTest(expected = CONTRACT_MODULE_CODE, options = TestOptions(name = "созданный модуль Dagger")) {
             library.files["CreateOrdersContractModule.kt"]
         }
+        shouldReturnTest(expected = CONTRACT_INDEX_CODE, options = TestOptions(name = "указатель")) {
+            library.files["orders_CreateOrdersContractModule.kt"]
+        }
+    }
+
+    given(name = "приложение со своим контрактом и подключённым") {
+        val app = compileWithLibrary(library, makeContractsApp())
+        shouldReturnTest(expected = makeCompiled(), options = TestOptions(name = "собирается с Dagger")) {
+            app.outcome
+        }
+        shouldReturnTest(expected = CONTRACTS_APP_MODULE_CODE, options = TestOptions(name = "текст StrataAppModule")) {
+            app.files["StrataAppModule.kt"]
+        }
+    }
+
+    withGivens(
+        nameFn = { case -> "контракт приложения: ${case.arg1}" },
+        case(
+            arg1 = "тип создаёт другой процессор",
+            arg2 = makeGeneratedContractApp(),
+            arg3 = makeCompiled(),
+        ),
+        case(
+            arg1 = "тип не найден",
+            arg2 = makeMissingContractApp(),
+            arg3 = makeMissingContractError(),
+        ),
+    ) { _, code, expected ->
+        shouldReturnTest(expected) { compileEntry(SCREEN_CODE, code).outcome }
     }
```

`ContractEntriesSpecData.kt` — импорт после строки `package`:
```diff
 package io.github.nakulov.strata.dagger.ksp.contract
 
+import io.github.nakulov.strata.dagger.ksp.COMPILATION_ERROR
+
 const val CONTRACT_LIBRARY_CODE = """
```

`ContractEntriesSpecData.kt` — между `CONTRACT_MODULE_CODE` и `makeInputContract`:
```kotlin
const val CONTRACT_INDEX_CODE = """@file:OptIn(StrataDaggerGeneratedApi::class)

package io.github.nakulov.strata.dagger.index

import io.github.nakulov.strata.dagger.StrataDaggerGeneratedApi
import kotlin.OptIn
import orders.CreateOrdersContractModule

@ContractIndex(
  module = CreateOrdersContractModule::class,
  contract = "orders.OrdersContract",
  entry = "orders.createOrdersContract",
)
public object orders_CreateOrdersContractModule
"""

const val CONTRACTS_APP_MODULE_CODE = """@file:OptIn(StrataDaggerGeneratedApi::class)

package app

import dagger.Module
import dagger.Provides
import dagger.Subcomponent
import io.github.nakulov.strata.dagger.StrataDaggerGeneratedApi
import io.github.nakulov.strata.dagger.stack.MainStack
import io.github.nakulov.strata.dagger.stack.NoScreensModule
import io.github.nakulov.strata.dagger.stack.StackFactory
import io.github.nakulov.strata.dagger.stack.StrataStack
import io.github.nakulov.strata.navigation.screen.ScreenFactory
import kotlin.OptIn
import kotlin.collections.Set
import orders.CreateHiddenContractModule
import orders.CreateOrdersContractModule

@Module(
  subcomponents = [MainStackComponent::class],
  includes = [
    CreateItemContractModule::class,
    CreateHiddenContractModule::class,
    CreateOrdersContractModule::class,
  ],
)
internal object StrataAppModule {
  @Provides
  public fun provideMainStack(components: MainStackComponent.Factory): StackFactory<MainStack> = StackFactory { StrataStack(components.create().screens()) }
}

@Subcomponent(modules = [
  NoScreensModule::class,
])
internal interface MainStackComponent {
  public fun screens(): Set<ScreenFactory<*>>

  @Subcomponent.Factory
  public interface Factory {
    public fun create(): MainStackComponent
  }
}
"""

fun makeContractsApp(): String {
    return makeContractApp(
        contract = "orders.OrdersContract",
        code = """
        fun interface ItemContract : ScreenContract<Unit>

        @ContractEntry
        internal fun createItemContract(): ItemContract = ItemContract { _ -> ItemRoute }
        """,
    )
}

fun makeGeneratedContractApp(): String {
    return makeContractApp(
        contract = "search.GeneratedContract",
        code = """
        @ContractEntry
        internal fun createItemContract(): search.GeneratedContract = search.GeneratedContract { _ -> ItemRoute }
        """,
    )
}

fun makeMissingContractApp(): String {
    return makeContractApp(
        contract = "Any",
        code = """
        @ContractEntry
        internal fun createItemContract(): MissingContract = MissingContract { _ -> ItemRoute }
        """,
    )
}

// Причина — первой: сообщение Dagger о ненайденном StrataAppModule — только её следствие.
fun makeMissingContractError(): List<String> {
    return listOf(
        COMPILATION_ERROR,
        "Source1.kt:18: Тип контракта не найден, поэтому StrataAppModule не создан",
        "e: [ksp] ComponentProcessingStep was unable to process 'app.AppComponent' because 'StrataAppModule' " +
            "could not be resolved.",
    )
}
```

В том же файле перед `makeContractComponent` и её комментарием:
```kotlin
// Приложение: модули контрактов StrataAppModule подключает сам.
private fun makeContractApp(contract: String, code: String): String {
    return """
        package app

        import dagger.Component
        import io.github.nakulov.strata.dagger.app.StrataApp
        import io.github.nakulov.strata.dagger.contract.ContractEntry
        import io.github.nakulov.strata.navigation.*
        import io.github.nakulov.strata.navigation.contract.*

        object ItemRoute : Route

        @StrataApp
        @Component(modules = [StrataAppModule::class])
        interface AppComponent {
            fun getContract(): $contract
        }
        $code
    """
}
```

- [x] 2. Запустить `./gradlew :strata-dagger-ksp:test --tests '*ContractEntriesSpec*'` — падает на проверке: указателя `orders_CreateOrdersContractModule.kt` нет (`null`), приложению не хватает `OrdersContract` (`[Dagger/MissingBinding]`)
- [x] 3. Минимальный код: указатель, чтение и модуль приложения

`ContractIndex.kt`:
```kotlin
package io.github.nakulov.strata.dagger.index

import io.github.nakulov.strata.dagger.StrataDaggerGeneratedApi
import kotlin.reflect.KClass

/**
 * Указатель на модуль Dagger одного контракта. По указателям приложение находит контракты подключённых модулей.
 *
 * ### Как работает
 * `strata-dagger-ksp` создаёт указатель рядом с модулем контракта, в одном пакете с указателями экранов. По
 * [contract] приложение при сборке находит контракт, который объявлен дважды.
 *
 * @property module модуль Dagger, который отдаёт контракт
 * @property contract полный тип контракта вместе с параметрами типа, например `filter.api.FilterContract`
 * @property entry полное имя функции с `@ContractEntry`, например `filter.createFilterContract`; его называет текст
 * ошибки
 */
@StrataDaggerGeneratedApi
@Target(AnnotationTarget.CLASS)
@Retention(AnnotationRetention.BINARY)
public annotation class ContractIndex(
    val module: KClass<*>,
    val contract: String,
    val entry: String,
)
```

`IndexedContract.kt`:
```kotlin
package io.github.nakulov.strata.dagger.ksp.index

import com.squareup.kotlinpoet.ClassName

// Контракт, каким его знает указатель: модуль Dagger, полный тип контракта и имя функции, которая его создаёт.
internal data class IndexedContract(
    val module: ClassName,
    val contract: String,
    val entry: String,
)
```

`IndexedModules.kt`:
```kotlin
package io.github.nakulov.strata.dagger.ksp.index

// Всё, что попадает в приложение само: экраны и контракты.
internal data class IndexedModules(
    val screens: Set<IndexedScreen>,
    val contracts: Set<IndexedContract>,
)
```

`IndexReader.kt`:
```diff
 import io.github.nakulov.strata.dagger.ksp.route.RouteEntry
+import io.github.nakulov.strata.dagger.ksp.symbol.findAnnotation
 
-// Находит экраны по указателям подключённых модулей.
+// Находит экраны и контракты по указателям подключённых модулей.
 internal class IndexReader {
 
     // Чтение пакета в KSP помечено экспериментальным: другого способа найти классы подключённых модулей у него нет.
     @OptIn(KspExperimental::class)
-    fun readScreens(resolver: Resolver): List<IndexedScreen> {
-        return resolver.getDeclarationsFromPackage(StrataNames.INDEX_PACKAGE)
-            .flatMap { declaration -> declaration.annotations }
-            .filter { annotation -> isModuleIndex(annotation) }
-            .map { annotation -> readScreen(annotation) }
-            .toList()
-    }
-
-    private fun isModuleIndex(annotation: KSAnnotation): Boolean {
+    fun read(resolver: Resolver): IndexedModules {
         val moduleIndex = StrataNames.moduleIndex
-        val type = annotation.annotationType
-        return type.resolve()
-            .declaration
-            .qualifiedName
-            ?.asString() == moduleIndex.canonicalName
+        val contractIndex = StrataNames.contractIndex
+        val indexes = resolver.getDeclarationsFromPackage(StrataNames.INDEX_PACKAGE)
+            .toList()
+        return IndexedModules(
+            screens = indexes.mapNotNull { index -> index.findAnnotation(moduleIndex.canonicalName) }
+                .map { annotation -> readScreen(annotation) }
+                .toSet(),
+            contracts = indexes.mapNotNull { index -> index.findAnnotation(contractIndex.canonicalName) }
+                .map { annotation -> readContract(annotation) }
+                .toSet(),
+        )
     }
@@ после readScreen @@
             routeEntry = RouteEntry(route = (route as KSType).toClassName(), entry = entry as String),
         )
     }
+
+    // Порядок — как в ContractIndex: модуль, контракт, имя объявления.
+    private fun readContract(annotation: KSAnnotation): IndexedContract {
+        val (module, contract, entry) = annotation.arguments
+            .map { argument -> argument.value }
+        return IndexedContract(
+            module = (module as KSType).toClassName(),
+            contract = contract as String,
+            entry = entry as String,
+        )
+    }
 }
```

`IndexFile.kt`:
```diff
 private const val WORD_SEPARATOR = "_"
+private const val MODULE_FORMAT = "module = %T::class"
+private const val ENTRY_FORMAT = "entry = %S"
 
-// Указатель на модуль экрана: по нему модуль находит приложение. Пакет у всех указателей один, поэтому имя — из
-// полного имени модуля. Подчёркивание удваивается, чтобы a.b_c и a_b.c не дали одно имя.
+// Указатель на модуль экрана: по нему модуль находит приложение.
 internal fun createIndexFile(module: ClassName, routeEntry: RouteEntry): FileSpec {
-    val name = module.canonicalName
-        .replace(WORD_SEPARATOR, WORD_SEPARATOR + WORD_SEPARATOR)
-        .replace(PACKAGE_SEPARATOR, WORD_SEPARATOR)
     val annotation = AnnotationSpec.builder(StrataNames.moduleIndex)
-        .addMember(format = "module = %T::class", module)
+        .addMember(MODULE_FORMAT, module)
         .addMember(format = "route = %T::class", routeEntry.route)
-        .addMember(format = "entry = %S", routeEntry.entry)
+        .addMember(ENTRY_FORMAT, routeEntry.entry)
+        .build()
+    return createFile(module, annotation)
+}
+
+// Указатель на модуль контракта: contract — полный тип, entry — полное имя функции.
+internal fun createContractIndexFile(
+    module: ClassName,
+    contract: String,
+    entry: String,
+): FileSpec {
+    val annotation = AnnotationSpec.builder(StrataNames.contractIndex)
+        .addMember(MODULE_FORMAT, module)
+        .addMember(format = "contract = %S", contract)
+        .addMember(ENTRY_FORMAT, entry)
         .build()
+    return createFile(module, annotation)
+}
+
+// Пакет у всех указателей один, поэтому имя — из полного имени модуля. Подчёркивание удваивается, чтобы a.b_c и a_b.c
+// не дали одно имя.
+private fun createFile(module: ClassName, annotation: AnnotationSpec): FileSpec {
+    val name = module.canonicalName
+        .replace(WORD_SEPARATOR, WORD_SEPARATOR + WORD_SEPARATOR)
+        .replace(PACKAGE_SEPARATOR, WORD_SEPARATOR)
     val index = TypeSpec.objectBuilder(name)
```

`StrataNames.kt`:
```diff
-    // Общий пакет указателей всех модулей: по нему приложение находит экраны.
+    // Общий пакет указателей всех модулей: по нему приложение находит экраны и контракты.
     const val INDEX_PACKAGE = "$DAGGER.index"
@@ имена классов @@
     val moduleIndex = ClassName(INDEX_PACKAGE, "ModuleIndex")
+    val contractIndex = ClassName(INDEX_PACKAGE, "ContractIndex")
```

`AppFile.kt`:
```diff
-// Граф экранов приложения: модуль, который подключает пользователь, и компонент основного стека.
-internal fun createAppFile(packageName: String, screenModules: List<ClassName>): FileSpec {
+// Граф приложения: модуль, который подключает пользователь, и компонент основного стека.
+internal fun createAppFile(
+    packageName: String,
+    screenModules: List<ClassName>,
+    contractModules: List<ClassName>,
+): FileSpec {
     val component = ClassName(packageName, "MainStackComponent")
     return FileSpec.builder(ClassName(packageName, StrataNames.APP_MODULE))
         .addAnnotation(createGeneratedApiOptIn())
-        .addType(createAppModule(component))
+        .addType(createAppModule(component, contractModules))
         .addType(createStackComponent(component, screenModules))
         .build()
 }
 
-private fun createAppModule(component: ClassName): TypeSpec {
+// Контракты — на уровне приложения, а не в компоненте стека: их видят экраны всех стеков.
+private fun createAppModule(component: ClassName, contractModules: List<ClassName>): TypeSpec {
     val module = AnnotationSpec.builder(Module::class)
         .addMember(format = EntryNames.SUBCOMPONENTS_FORMAT, component)
-        .build()
+    if (contractModules.isNotEmpty()) {
+        module.addMember(createModuleList(name = "includes", contractModules))
+    }
     val stackFactory = StrataNames.stackFactory
@@ конец createAppModule @@
         .addModifiers(KModifier.INTERNAL)
-        .addAnnotation(module)
+        .addAnnotation(module.build())
         .addFunction(provideMainStack)
@@ функция createStackComponent @@
 private fun createStackComponent(component: ClassName, screenModules: List<ClassName>): TypeSpec {
-    val screens = listOf(StrataNames.noScreensModule) + screenModules
-    val modules = screens.map { module -> CodeBlock.of(format = "%T::class", module) }
-        .joinToCode(
-            separator = ",\n",
-            prefix = "modules = [\n⇥",
-            suffix = ",\n⇤]",
-        )
+    val modules = createModuleList(name = "modules", modules = listOf(StrataNames.noScreensModule) + screenModules)
     val subcomponent = AnnotationSpec.builder(Subcomponent::class)
@@ конец файла @@
     return stackComponent.addType(createFactory(component, instances = emptyList()))
         .build()
 }
+
+// Аргумент аннотации со списком модулей — по модулю на строку.
+private fun createModuleList(name: String, modules: List<ClassName>): CodeBlock {
+    return modules.map { module -> CodeBlock.of(format = "%T::class", module) }
+        .joinToCode(
+            separator = ",\n",
+            prefix = "$name = [\n⇥",
+            suffix = ",\n⇤]",
+        )
+}
```

`AppGenerator.kt`:
```diff
-import com.squareup.kotlinpoet.ClassName
 import com.squareup.kotlinpoet.ksp.writeTo
@@ свои импорты @@
 import io.github.nakulov.strata.dagger.ksp.index.IndexReader
+import io.github.nakulov.strata.dagger.ksp.index.IndexedModules
 import io.github.nakulov.strata.dagger.ksp.index.IndexedScreen
@@ функция generate @@
-    // ownScreens — экраны самого приложения: их указатели созданы в этой же сборке, и KSP показал бы их не сразу.
+    // own — экраны и контракты самого приложения: их указатели созданы в этой же сборке, и KSP показал бы их не сразу.
     fun generate(
         resolver: Resolver,
         apps: List<KSClassDeclaration>,
-        ownScreens: Set<IndexedScreen>,
+        own: IndexedModules,
     ) {
         if (apps.isEmpty()) return
-        val connectedScreens = indexReader.readScreens(resolver) - ownScreens
-        val duplicates = findDuplicates(connectedScreens, ownScreens)
+        val indexed = indexReader.read(resolver)
+        val connected = IndexedModules(
+            screens = indexed.screens - own.screens,
+            contracts = indexed.contracts - own.contracts,
+        )
+        val duplicates = findDuplicates(connected.screens, own.screens)
         // Исходников подключённых модулей здесь нет, поэтому ошибка — на компоненте. Компонентов несколько — на первом:
         // причина одна.
         duplicates.forEach { duplicate -> logger.error(duplicate.message, apps.first()) }
-        // Порядок — по имени: созданный код не зависит от порядка модулей в classpath.
-        val screenModules = (connectedScreens + ownScreens).map { screen -> screen.module }
-            .sorted()
+        val all = IndexedModules(
+            screens = connected.screens + own.screens,
+            contracts = connected.contracts + own.contracts,
+        )
@@ вызов generateApp @@
                     generateApp(
                         samePackage.first(),
                         packageName,
-                        screenModules,
+                        all,
                     )
@@ функция findDuplicates @@
     private fun findDuplicates(
-        connectedScreens: List<IndexedScreen>,
+        connectedScreens: Set<IndexedScreen>,
         ownScreens: Set<IndexedScreen>,
@@ функция generateApp @@
     private fun generateApp(
         app: KSClassDeclaration,
         packageName: String,
-        screenModules: List<ClassName>,
+        modules: IndexedModules,
     ) {
-        // aggregating: новый экран меняет StrataAppModule, хотя сам компонент не правили.
+        // Порядок — по имени: созданный код не зависит от порядка модулей в classpath.
+        val file = createAppFile(
+            packageName = packageName,
+            screenModules = modules.screens
+                .map { screen -> screen.module }
+                .sorted(),
+            contractModules = modules.contracts
+                .map { contract -> contract.module }
+                .sorted(),
+        )
+        // aggregating: новый экран или контракт меняет StrataAppModule, хотя сам компонент не правили.
         val source = requireNotNull(app.containingFile)
-        createAppFile(packageName, screenModules).writeTo(codeGenerator, Dependencies(aggregating = true, source))
+        file.writeTo(codeGenerator, Dependencies(aggregating = true, source))
     }
```

`ContractEntries.kt`:
```diff
 import com.squareup.kotlinpoet.ksp.writeTo
+import io.github.nakulov.strata.dagger.ksp.code.createContractIndexFile
+import io.github.nakulov.strata.dagger.ksp.index.IndexedContract
 import io.github.nakulov.strata.dagger.ksp.symbol.StrataTypes
 
-// Контракты самого модуля: для каждого объявления создаёт модуль Dagger.
+// Контракты самого модуля: для каждого объявления создаёт модуль Dagger и указатель.
 internal class ContractEntries(
     private val codeGenerator: CodeGenerator,
     private val logger: KSPLogger,
 ) {
 
+    val contracts: Set<IndexedContract>
+        get() = ownContracts
+
     private val reader = ContractEntryReader()
+    private val ownContracts = mutableSetOf<IndexedContract>()
@@ функция generate @@
-        val names = ContractNames(entry.function)
+        val (contractFunction, contract) = entry
+        val names = ContractNames(contractFunction)
+        val ownContract = IndexedContract(
+            module = names.module,
+            contract = contract.toString(),
+            entry = contractFunction.canonicalName,
+        )
+        val indexFile = createContractIndexFile(
+            ownContract.module,
+            ownContract.contract,
+            ownContract.entry,
+        )
         createContractFile(entry, names).writeTo(codeGenerator, dependencies)
+        indexFile.writeTo(codeGenerator, dependencies)
+        ownContracts += ownContract
     }
```

`ScreenEntryProcessor.kt`:
```diff
+import io.github.nakulov.strata.dagger.ksp.index.IndexedModules
 import io.github.nakulov.strata.dagger.ksp.index.IndexedScreen
@@ константы @@
 private const val UNRESOLVED_ENTRY = "Тип в объявлении экрана не найден, поэтому StrataAppModule не создан"
+private const val UNRESOLVED_CONTRACT = "Тип контракта не найден, поэтому StrataAppModule не создан"
@@ поле blockingEntries и функция process @@
-    // Объявления, из-за которых приложение ещё не собрано.
-    private var blockingEntries = emptyList<KSPropertyDeclaration>()
+    // Объявления, из-за которых приложение ещё не собрано, и сообщение о каждом.
+    private var blockingEntries: Map<out KSAnnotated, String> = emptyMap()
 
     // Возвращает объявления, у которых тип ещё не найден: KSP покажет их на следующем проходе. Тип не появился —
-    // ошибку на исходной строке показывает компилятор. Приложение ждёт вместе с ними: иначе экран в него не попал бы.
+    // ошибку на исходной строке показывает компилятор. Приложение ждёт вместе с ними: иначе экран или контракт в него
+    // не попал бы.
     override fun process(resolver: Resolver): List<KSAnnotated> {
-        val readings = resolver.getSymbolsWithAnnotation(StrataTypes.SCREEN_ENTRY)
-            .filterIsInstance<KSPropertyDeclaration>()
-            .associateWith { property -> reader.read(property) }
-        readings.forEach { (property, reading) -> applyReading(property, reading) }
-        ownRoutes.updateDuplicates(resolver)
-        forgottenClasses.updateInjected(resolver)
-        val unresolved = readings.filterValues { reading -> reading == EntryReading.Unresolved }
-            .keys
-            .toList()
-        val unresolvedContracts = contractEntries.processNew(resolver)
-        areEntriesRead = unresolved.isEmpty()
+        val unresolvedEntries = processEntries(resolver)
+        val unresolved = unresolvedEntries.associateWith { _ -> UNRESOLVED_ENTRY } +
+            contractEntries.processNew(resolver)
+                .associateWith { _ -> UNRESOLVED_CONTRACT }
+        areEntriesRead = unresolvedEntries.isEmpty()
+        if (areEntriesRead) {
+            forgottenClasses.generateFiles()
+        }
         val apps = resolver.getSymbolsWithAnnotation(STRATA_APP)
             .filterIsInstance<KSClassDeclaration>()
             .toList()
-        blockingEntries = if (apps.isEmpty()) emptyList() else unresolved
-        return if (areEntriesRead) {
-            forgottenClasses.generateFiles()
+        blockingEntries = if (apps.isEmpty()) emptyMap() else unresolved
+        return if (unresolved.isEmpty()) {
             appGenerator.generate(
                 resolver,
                 apps,
-                ownScreens,
+                own = IndexedModules(screens = ownScreens, contracts = contractEntries.contracts),
             )
-            unresolvedContracts
+            emptyList()
         } else {
-            unresolved + unresolvedContracts + apps
+            (unresolved.keys + apps).toList()
         }
     }
@@ функция finish @@
         reportModule()
-        blockingEntries.forEach { property -> logger.error(UNRESOLVED_ENTRY, property) }
+        blockingEntries.forEach { (entry, message) -> logger.error(message, entry) }
     }
@@ перед функцией applyReading @@
+    // Создаёт код экранов этого прохода. Возвращает объявления, у которых тип ещё не найден.
+    private fun processEntries(resolver: Resolver): List<KSPropertyDeclaration> {
+        val readings = resolver.getSymbolsWithAnnotation(StrataTypes.SCREEN_ENTRY)
+            .filterIsInstance<KSPropertyDeclaration>()
+            .associateWith { property -> reader.read(property) }
+        readings.forEach { (property, reading) -> applyReading(property, reading) }
+        ownRoutes.updateDuplicates(resolver)
+        forgottenClasses.updateInjected(resolver)
+        return readings.filterValues { reading -> reading == EntryReading.Unresolved }
+            .keys
+            .toList()
+    }
+
     private fun applyReading(property: KSPropertyDeclaration, reading: EntryReading) {
```

- [x] 4. Обновить файлы API: `./gradlew :strata-dagger:updateKotlinAbi` — `BUILD SUCCESSFUL`; в обоих `strata-dagger.api` появился `ContractIndex`
- [x] 5. README `strata-dagger/README.md`

Перед разделом «Компонент приложения»:
````markdown
## Контракты

Экран открывают из другого модуля через `ScreenContract`. Функция с `@ContractEntry` кладёт контракт в граф приложения
сама:

```kotlin
@ContractEntry
internal fun createSearchContract(): SearchContract {
    return SearchContract { _ -> SearchRoute }
}
```

Модуль, который открывает экран, получает `SearchContract` через `@Inject` и о модуле экрана не знает.

- Контракт без объявленного экрана соберётся, а переход закончится ошибкой «Экран не зарегистрирован в Screens».
- Контракту нужна зависимость из графа — вместо `@ContractEntry` напиши обычный модуль с `@Provides` и подключи его к
  компоненту приложения.

````

Таблица ошибок:
```diff
 | `Убери @ScreenScope с SearchScreen`                 | убери аннотацию: экран создаётся заново при каждом повороте           |
+| `@ContractEntry ставится на функцию верхнего уровня`| вынеси функцию из класса, убери параметры, верни `ScreenContract`     |
+| `Контракт не может быть private`                    | сделай функцию `internal`: её вызывает созданный код                  |
 | `Тип в объявлении экрана не найден`                 | исправь ошибку компилятора в этом объявлении                          |
+| `Тип контракта не найден`                           | исправь ошибку компилятора в этой функции                             |
```

- [x] 6. Запустить `./gradlew :strata-dagger-ksp:test --tests '*ContractEntriesSpec*'` — `BUILD SUCCESSFUL`
- [x] 7. Запустить `./gradlew :strata-dagger:check :strata-dagger-ksp:check` — `BUILD SUCCESSFUL`
- [x] 8. Коммит — тест, код, файлы API и README вместе: «Контракт с @ContractEntry попадает в приложение сам»

### Приёмка
- [x] Запустить `./gradlew :strata-dagger:check :strata-dagger-ksp:check :sample:dagger:app-desktop:check` — `BUILD SUCCESSFUL`
- [x] Что даёт этот PR — проверено: `StrataAppModule` подключает контракты самого приложения и его модулей
- [x] Крайние случаи обработаны: `internal`-контракт чужого модуля, тип из другого процессора, тип не найден
- [x] Документация: `strata-dagger/README.md`

## PR 7: повтор контракта останавливает сборку
**Объём:** `strata-dagger-ksp` — общий поиск повторов, README; 16 файлов, ещё 3 удаляются

### Задача 8: общий поиск повторов
- Создать: `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/duplicate/DeclaredKind.kt` — маршрут или контракт
- Создать: `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/duplicate/Declared.kt` — что объявлено и где
- Создать: `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/duplicate/Duplicate.kt` — повтор и текст ошибки
- Создать: `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/duplicate/FindDuplicates.kt` — находит повторы; вход: `findDuplicates(declared: List<Declared>): List<Duplicate>`
- Создать: `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/duplicate/OwnDeclarations.kt` — повторы внутри модуля
- Изменить: `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/route/RouteEntry.kt`, `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/index/IndexedContract.kt`, `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/index/IndexedModules.kt` — свойство `declared`
- Изменить: `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/app/AppGenerator.kt` — повторы между модулями
- Изменить: `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/contract/ContractEntries.kt`, `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/ScreenEntryProcessor.kt` — `OwnDeclarations` вместо `OwnRoutes`
- Удалить: `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/route/OwnRoutes.kt`, `FindDuplicateRoutes.kt`, `DuplicateRoute.kt` — их заменил пакет `duplicate`
- Перенести с правками: `strata-dagger-ksp/src/test/kotlin/io/github/nakulov/strata/dagger/ksp/route/OwnRoutesSpec.kt`, `OwnRoutesSpecData.kt` → `strata-dagger-ksp/src/test/kotlin/io/github/nakulov/strata/dagger/ksp/duplicate/OwnDeclarationsSpec.kt`, `OwnDeclarationsSpecData.kt` — повтор контракта в модуле
- Изменить: `strata-dagger-ksp/src/test/kotlin/io/github/nakulov/strata/dagger/ksp/app/AppGeneratorSpec.kt:105`, `AppGeneratorSpecData.kt` — повтор контракта между модулями
- Изменить: `strata-dagger/README.md` — ошибка повтора

- [x] 1. Падающие тесты: контракт объявлен дважды в модуле и в двух модулях

Перенести файлы: `git mv` каждого в пакет `duplicate`, остальные случаи маршрутов — без изменений.

`OwnDeclarationsSpec.kt` (бывший `OwnRoutesSpec.kt`):
```diff
-package io.github.nakulov.strata.dagger.ksp.route
+package io.github.nakulov.strata.dagger.ksp.duplicate
@@ класс @@
-class OwnRoutesSpec : BehaviorSpec({
+class OwnDeclarationsSpec : BehaviorSpec({
@@ последний случай withGivens @@
             arg2 = makeInternalRouteEntry(),
             arg3 = makeCompiled(),
         ),
+        // Ошибка — на функции с аннотацией, а не на её перегрузке с параметром.
+        case(
+            arg1 = "контракт объявлен дважды",
+            arg2 = makeTwiceContract(),
+            arg3 = makeTwiceContractError(),
+        ),
+        case(
+            arg1 = "контракты с разным параметром типа",
+            arg2 = makeOtherArgumentContracts(),
+            arg3 = makeCompiled(),
+        ),
     ) { _, entries, expected ->
```

`OwnDeclarationsSpecData.kt` (бывший `OwnRoutesSpecData.kt`) — пакет `io.github.nakulov.strata.dagger.ksp.duplicate`, перед `makeEntries` и её комментарием:
```kotlin
fun makeTwiceContract(): String {
    return makeContracts(
        code = """@ContractEntry internal fun createItemContract(): ItemContract = ItemContract { _ -> SearchRoute }
        internal fun createPromoContract(route: Route): ItemContract = ItemContract { _ -> route }
        @ContractEntry internal fun createPromoContract(): ItemContract = ItemContract { _ -> SearchRoute }

        fun interface ItemContract : ScreenContract<Unit>
        """,
    )
}

fun makeTwiceContractError(): List<String> {
    return listOf(
        COMPILATION_ERROR,
        "Source1.kt:9: Контракт search.ItemContract объявлен дважды: search.createItemContract и " +
            "search.createPromoContract. Оставь одно объявление",
    )
}

fun makeOtherArgumentContracts(): String {
    return makeContracts(
        code = """@ContractEntry
        internal fun createTextContract(): ScreenContract<String> = ScreenContract { _ -> SearchRoute }
        @ContractEntry
        internal fun createNumberContract(): ScreenContract<Int> = ScreenContract { _ -> SearchRoute }
        """,
    )
}

private fun makeContracts(code: String): String {
    return """
        package search

        import io.github.nakulov.strata.dagger.contract.ContractEntry
        import io.github.nakulov.strata.navigation.Route
        import io.github.nakulov.strata.navigation.contract.ScreenContract

        $code
    """
}
```

`AppGeneratorSpec.kt`:
```diff
             arg5 = makeOwnRepeat(),
         ),
+        case(
+            arg1 = "контракт объявлен в двух подключённых модулях",
+            arg2 = compileWithLibrary(compileEntry(SCREEN_CODE, CONTRACT_CODE), PROMO_CONTRACT_CODE),
+            arg3 = BARE_APP_CODE,
+            arg4 = emptyMap(),
+            arg5 = makeContractRepeat(),
+        ),
         case(
             arg1 = "плагин .app не подключён",
```

`AppGeneratorSpecData.kt` — константы перед `APP_MODULE_CODE`, функция после `makeOwnRepeat`:
```kotlin
const val CONTRACT_CODE = """
package orders

import io.github.nakulov.strata.dagger.contract.ContractEntry
import io.github.nakulov.strata.navigation.Route
import io.github.nakulov.strata.navigation.contract.ScreenContract

object OrdersRoute : Route

fun interface OrdersContract : ScreenContract<Unit>

@ContractEntry internal fun createOrdersContract(): OrdersContract = OrdersContract { _ -> OrdersRoute }
"""

const val PROMO_CONTRACT_CODE = """
package promo

import io.github.nakulov.strata.dagger.contract.ContractEntry
import orders.*

@ContractEntry internal fun createPromoContract(): OrdersContract = OrdersContract { _ -> OrdersRoute }
"""
```
```kotlin
fun makeContractRepeat(): List<String> {
    return listOf(
        COMPILATION_ERROR,
        "Source0.kt:8: Контракт orders.OrdersContract объявлен дважды: orders.createOrdersContract и " +
            "promo.createPromoContract. Оставь одно объявление",
    )
}
```

- [x] 2. Запустить `./gradlew :strata-dagger-ksp:test --tests '*OwnDeclarationsSpec*' --tests '*AppGeneratorSpec*'` — падает на проверке, 2 случая: ожидается «Контракт … объявлен дважды», а приходит `but was:<["OK"]>` — повтор проходит молча и в модуле, и в приложении; случаи маршрутов зелёные
- [x] 3. Минимальный код: один поиск для маршрутов и контрактов

Удалить `route/OwnRoutes.kt`, `route/FindDuplicateRoutes.kt`, `route/DuplicateRoute.kt`.

`DeclaredKind.kt`:
```kotlin
package io.github.nakulov.strata.dagger.ksp.duplicate

// Что можно объявить только один раз. title — как это называет текст ошибки.
internal enum class DeclaredKind(
    val title: String,
) {
    ROUTE(title = "Маршрут"),
    CONTRACT(title = "Контракт"),
}
```

`Declared.kt`:
```kotlin
package io.github.nakulov.strata.dagger.ksp.duplicate

// Что объявлено и где: name — полное имя маршрута или контракта, entry — объявления, например `search.searchEntry`.
internal data class Declared(
    val kind: DeclaredKind,
    val name: String,
    val entry: String,
)
```

`Duplicate.kt` (тело `message` — из `DuplicateRoute.kt`, меняются имена и начало текста):
```diff
-package io.github.nakulov.strata.dagger.ksp.route
+package io.github.nakulov.strata.dagger.ksp.duplicate
 
-// Маршрут, который объявлен больше одного раза: entries — все его объявления.
-internal data class DuplicateRoute(
-    val route: String,
+// Маршрут или контракт, который объявлен больше одного раза: entries — все его объявления.
+internal data class Duplicate(
+    val kind: DeclaredKind,
+    val name: String,
     val entries: List<String>,
 ) {
@@ свойство message @@
-            return "Маршрут $route объявлен $places. Оставь одно объявление"
+            return "${kind.title} $name объявлен $places. Оставь одно объявление"
```

`FindDuplicates.kt`:
```kotlin
package io.github.nakulov.strata.dagger.ksp.duplicate

// Сравниваются полные имена: классы с одним коротким именем в разных пакетах — разные.
internal fun findDuplicates(declared: List<Declared>): List<Duplicate> {
    return declared.groupBy { declaration -> declaration.kind to declaration.name }
        .filterValues { same -> same.size > 1 }
        .map { (key, same) ->
            val (kind, name) = key
            Duplicate(
                kind = kind,
                name = name,
                entries = same.map { declaration -> declaration.entry },
            )
        }
}
```

`OwnDeclarations.kt`:
```kotlin
package io.github.nakulov.strata.dagger.ksp.duplicate

import com.google.devtools.ksp.KspExperimental
import com.google.devtools.ksp.processing.KSPLogger
import com.google.devtools.ksp.processing.Resolver
import com.google.devtools.ksp.symbol.KSDeclaration
import com.google.devtools.ksp.symbol.KSName
import io.github.nakulov.strata.dagger.ksp.symbol.StrataTypes
import io.github.nakulov.strata.dagger.ksp.symbol.hasAnnotation

// Маршруты и контракты, объявленные в самом модуле: их повтор показывает модуль, не дожидаясь сборки приложения.
internal class OwnDeclarations(
    private val logger: KSPLogger,
) {

    private val declarations = mutableListOf<Declared>()
    private var duplicates = emptyMap<Duplicate, KSDeclaration?>()

    fun add(declared: Declared) {
        declarations += declared
    }

    // Вызывается в конце каждого прохода: объявление из прошлого прохода KSP показать уже не может и падает.
    // Ошибка — на втором объявлении: первое появилось раньше и, скорее всего, верное.
    fun updateDuplicates(resolver: Resolver) {
        duplicates = findDuplicates(declarations)
            .associateWith { duplicate -> findSecond(resolver, duplicate) }
    }

    fun reportDuplicates() {
        duplicates.forEach { (duplicate, declaration) -> logger.error(duplicate.message, declaration) }
    }

    // Поиск по имени в KSP помечен экспериментальным: другого способа найти в новом проходе объявление, прочитанное
    // раньше, у него нет.
    @OptIn(KspExperimental::class)
    private fun findSecond(resolver: Resolver, duplicate: Duplicate): KSDeclaration? {
        val name = resolver.getKSNameFromString(duplicate.entries[1])
        return when (duplicate.kind) {
            DeclaredKind.ROUTE -> resolver.getPropertyDeclarationByName(name, includeTopLevel = true)
            DeclaredKind.CONTRACT -> findContractFunction(resolver, name)
        }
    }

    // У функции может быть перегрузка с параметрами: объявление — та, что с аннотацией.
    @OptIn(KspExperimental::class)
    private fun findContractFunction(resolver: Resolver, name: KSName): KSDeclaration? {
        return resolver.getFunctionDeclarationsByName(name, includeTopLevel = true)
            .firstOrNull { function -> function.hasAnnotation(StrataTypes.CONTRACT_ENTRY) }
    }
}
```

`RouteEntry.kt`:
```diff
 import com.squareup.kotlinpoet.ClassName
+import io.github.nakulov.strata.dagger.ksp.duplicate.Declared
+import io.github.nakulov.strata.dagger.ksp.duplicate.DeclaredKind
@@ класс @@
     val route: ClassName,
     val entry: String,
-)
+) {
+
+    val declared: Declared
+        get() = Declared(
+            kind = DeclaredKind.ROUTE,
+            name = route.canonicalName,
+            entry = entry,
+        )
+}
```

`IndexedContract.kt`:
```diff
 import com.squareup.kotlinpoet.ClassName
+import io.github.nakulov.strata.dagger.ksp.duplicate.Declared
+import io.github.nakulov.strata.dagger.ksp.duplicate.DeclaredKind
@@ класс @@
     val contract: String,
     val entry: String,
-)
+) {
+
+    val declared: Declared
+        get() = Declared(
+            kind = DeclaredKind.CONTRACT,
+            name = contract,
+            entry = entry,
+        )
+}
```

`IndexedModules.kt`:
```diff
 package io.github.nakulov.strata.dagger.ksp.index
 
+import io.github.nakulov.strata.dagger.ksp.duplicate.Declared
+
 // Всё, что попадает в приложение само: экраны и контракты.
 internal data class IndexedModules(
     val screens: Set<IndexedScreen>,
     val contracts: Set<IndexedContract>,
-)
+) {
+
+    val declared: List<Declared>
+        get() = screens.map { screen -> screen.routeEntry }
+            .map { routeEntry -> routeEntry.declared } + contracts.map { contract -> contract.declared }
+}
```

`AppGenerator.kt`:
```diff
+import io.github.nakulov.strata.dagger.ksp.duplicate.Duplicate
+import io.github.nakulov.strata.dagger.ksp.duplicate.findDuplicates
 import io.github.nakulov.strata.dagger.ksp.index.IndexReader
 import io.github.nakulov.strata.dagger.ksp.index.IndexedModules
-import io.github.nakulov.strata.dagger.ksp.index.IndexedScreen
-import io.github.nakulov.strata.dagger.ksp.route.DuplicateRoute
-import io.github.nakulov.strata.dagger.ksp.route.findDuplicateRoutes
@@ функция generate @@
-        val duplicates = findDuplicates(connected.screens, own.screens)
+        val duplicates = findAppDuplicates(connected, own)
@@ функция findDuplicates @@
-    private fun findDuplicates(
-        connectedScreens: Set<IndexedScreen>,
-        ownScreens: Set<IndexedScreen>,
-    ): List<DuplicateRoute> {
+    private fun findAppDuplicates(connected: IndexedModules, own: IndexedModules): List<Duplicate> {
         // Повтор внутри самого приложения уже показан на строке объявления.
-        val ownRouteEntries = ownScreens.map { screen -> screen.routeEntry }
-            .distinctBy { routeEntry -> routeEntry.route }
-        val routeEntries = connectedScreens.map { screen -> screen.routeEntry } + ownRouteEntries
-        return findDuplicateRoutes(routeEntries.sortedBy { routeEntry -> routeEntry.entry })
+        val ownDeclared = own.declared
+            .distinctBy { declared -> declared.kind to declared.name }
+        val allDeclared = connected.declared + ownDeclared
+        return findDuplicates(allDeclared.sortedBy { declared -> declared.entry })
     }
```

`ContractEntries.kt`:
```diff
+import io.github.nakulov.strata.dagger.ksp.duplicate.OwnDeclarations
 import io.github.nakulov.strata.dagger.ksp.index.IndexedContract
@@ конструктор @@
     private val codeGenerator: CodeGenerator,
     private val logger: KSPLogger,
+    private val ownDeclarations: OwnDeclarations,
 ) {
@@ функция generate @@
         ownContracts += ownContract
+        ownDeclarations.add(ownContract.declared)
     }
```

`ScreenEntryProcessor.kt`:
```diff
+import io.github.nakulov.strata.dagger.ksp.duplicate.OwnDeclarations
 import io.github.nakulov.strata.dagger.ksp.entry.EntryReading
@@ импорты route и symbol @@
-import io.github.nakulov.strata.dagger.ksp.route.OwnRoutes
 import io.github.nakulov.strata.dagger.ksp.symbol.StrataTypes
@@ поля @@
-    private val ownRoutes = OwnRoutes(logger)
+    private val ownDeclarations = OwnDeclarations(logger)
     private val forgottenClasses = ForgottenClasses(codeGenerator, logger)
-    private val contractEntries = ContractEntries(codeGenerator, logger)
+    private val contractEntries = ContractEntries(
+        codeGenerator,
+        logger,
+        ownDeclarations,
+    )
@@ функция process @@
                 .associateWith { _ -> UNRESOLVED_CONTRACT }
+        ownDeclarations.updateDuplicates(resolver)
         areEntriesRead = unresolvedEntries.isEmpty()
@@ функция reportModule @@
-        ownRoutes.reportDuplicates()
+        ownDeclarations.reportDuplicates()
@@ функция processEntries @@
         readings.forEach { (property, reading) -> applyReading(property, reading) }
-        ownRoutes.updateDuplicates(resolver)
         forgottenClasses.updateInjected(resolver)
@@ функция generate @@
         val names = EntryNames(entry.property)
+        val routeEntry = entry.routeEntry
         createEntryFile(entry, names).writeTo(codeGenerator, dependencies)
-        createIndexFile(names.module, entry.routeEntry).writeTo(codeGenerator, dependencies)
-        ownScreens += IndexedScreen(module = names.module, routeEntry = entry.routeEntry)
-        ownRoutes.add(entry.routeEntry)
+        createIndexFile(names.module, routeEntry).writeTo(codeGenerator, dependencies)
+        ownScreens += IndexedScreen(module = names.module, routeEntry = routeEntry)
+        ownDeclarations.add(routeEntry.declared)
         forgottenClasses.addDeclared(entry.content)
```

- [x] 4. README `strata-dagger/README.md`
```diff
 | `Контракт не может быть private`                    | сделай функцию `internal`: её вызывает созданный код                  |
+| `Контракт orders.OrdersContract объявлен дважды`    | оставь одну функцию: все они названы в тексте ошибки                  |
@@ под таблицей ошибок @@
-Маршрут, объявленный в двух модулях, видит только приложение: сборка модулей пройдёт, а ошибка появится на компоненте с
-`@StrataApp`.
+Маршрут или контракт, объявленный в двух модулях, видит только приложение: сборка модулей пройдёт, а ошибка появится на
+компоненте с `@StrataApp`.
```

- [x] 5. Запустить `./gradlew :strata-dagger-ksp:test --tests '*OwnDeclarationsSpec*' --tests '*AppGeneratorSpec*'` — `BUILD SUCCESSFUL`
- [x] 6. Запустить `./gradlew :strata-dagger-ksp:check` — `BUILD SUCCESSFUL`
- [x] 7. Коммит — тест, код и README вместе: «Повтор контракта останавливает сборку»

### Приёмка
- [x] Запустить `./gradlew :strata-dagger-ksp:check` — `BUILD SUCCESSFUL`
- [x] Что даёт этот PR — проверено: повтор в модуле — ошибка на втором объявлении, между модулями — на компоненте приложения
- [x] Крайние случаи обработаны: перегрузка функции, один контракт с разными параметрами типа, прежние случаи маршрутов
- [x] Документация: `strata-dagger/README.md`

## PR 8: приложения магазина не подключают контракт руками
**Объём:** `sample/dagger` и исключения покрытия; 5 файлов, ещё 2 удаляются

### Задача 9: `@ContractEntry` в магазине
- Изменить: `sample/dagger/orders/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/orders/CreateOrdersContract.kt` — функция `internal` с аннотацией
- Изменить: `sample/dagger/orders/build.gradle.kts:11` — комментарий о причине `api`
- Изменить: `sample/dagger/app-android/src/main/kotlin/io/github/nakulov/strata/sample/dagger/app/android/AppComponent.kt:17`, `sample/dagger/app-desktop/src/main/kotlin/io/github/nakulov/strata/sample/dagger/app/desktop/AppComponent.kt:17` — без `OrdersContractModule`
- Удалить: `sample/dagger/app-android/src/main/kotlin/io/github/nakulov/strata/sample/dagger/app/android/OrdersContractModule.kt`, `sample/dagger/app-desktop/src/main/kotlin/io/github/nakulov/strata/sample/dagger/app/desktop/OrdersContractModule.kt`
- Изменить: `build-logic/convention/src/main/kotlin/strata.generated.gradle.kts:35` — созданные классы контракта не входят в покрытие

- [x] 1. Тест: новый не нужен — поведение магазина прежнее; граф без контракта не соберётся: Dagger остановит сборку приложения
- [x] 2. Минимальный код: контракт объявляет модуль заказов

`CreateOrdersContract.kt`:
```diff
 package io.github.nakulov.strata.sample.dagger.orders
 
+import io.github.nakulov.strata.dagger.contract.ContractEntry
 import io.github.nakulov.strata.sample.dagger.orders.api.OrdersContract
 import io.github.nakulov.strata.sample.dagger.orders.main.router.OrdersRoute
 
-/** Контракт истории заказов: приложение кладёт его в граф, а получает его модуль, который открывает заказы. */
-fun createOrdersContract(): OrdersContract {
+// В граф приложения контракт попадает сам, а получает его модуль, который открывает заказы.
+@ContractEntry
+internal fun createOrdersContract(): OrdersContract {
     return OrdersContract { _ -> OrdersRoute }
 }
```

`sample/dagger/orders/build.gradle.kts`:
```diff
-            // OrdersContract — в сигнатуре createOrdersContract().
+            // OrdersContract нужен графу приложения: его отдаёт созданный CreateOrdersContractBindings.
             api(projects.sample.dagger.ordersApi)
```

Оба `AppComponent.kt`:
```diff
         OrderStorageModule::class,
-        OrdersContractModule::class,
         ProductsModule::class,
```

Удалить оба `OrdersContractModule.kt`.

`strata.generated.gradle.kts`:
```diff
-                    // Kotlin создаёт strata-dagger-ksp: имена — по объявлению экрана и по @StrataApp.
+                    // Kotlin создаёт strata-dagger-ksp: имена — по объявлению экрана, по функции контракта и по
+                    // @StrataApp.
                     classes(
+                        "*ContractModule",
+                        "*ContractBindings",
                         "*EntryModule",
```

- [x] 3. Запустить `./gradlew :sample:dagger:orders:check :sample:dagger:app-desktop:check :sample:dagger:app-android:check` — `BUILD SUCCESSFUL`
- [x] 4. Коммит: «Контракт заказов в магазине попадает в граф сам»

### Приёмка
- [x] Запустить `./gradlew build` — `BUILD SUCCESSFUL`
- [x] Что даёт этот PR — проверено: `OrdersContractModule` нет ни в одном приложении, каталог получает `OrdersContract`
- [x] Крайние случаи обработаны: созданные классы контракта не снижают покрытие `sample:dagger:orders`

## PR 9: проект пользователя собирается с контрактом и своим классом экрана
**Объём:** `strata-dagger-gradle-test` — проект пользователя и его тест; 15 файлов

### Задача 10: контракт, свой класс и `dependencies` в проекте пользователя
- Создать: `strata-dagger-gradle-test/project/history-api/build.gradle.kts` — модуль контракта
- Создать: `strata-dagger-gradle-test/project/history-api/src/commonMain/kotlin/user/history/api/HistoryContract.kt` — контракт истории
- Создать: `strata-dagger-gradle-test/project/history/src/commonMain/kotlin/user/history/CreateHistoryContract.kt` — объявление контракта
- Создать: `strata-dagger-gradle-test/project/history/src/commonMain/kotlin/user/history/main/HistoryScreen.kt` — свой класс экрана
- Изменить: `strata-dagger-gradle-test/project/history/src/commonMain/kotlin/user/history/HistoryEntry.kt` — `createCustomScreenEntry`
- Изменить: `strata-dagger-gradle-test/project/history/build.gradle.kts:12`, `strata-dagger-gradle-test/project/app-desktop/build.gradle.kts:19`, `strata-dagger-gradle-test/project/build.gradle.kts:22`, `strata-dagger-gradle-test/project/settings.gradle.kts:61` — подключают `history-api`
- Изменить: `strata-dagger-gradle-test/project/app-desktop/src/main/kotlin/user/app/Main.kt`, `strata-dagger-gradle-test/project/app-desktop/src/main/kotlin/user/app/RoutesComponent.kt` — печатают маршрут контракта
- Изменить: `strata-dagger-gradle-test/src/test/kotlin/io/github/nakulov/strata/dagger/gradle/test/UserBuild.kt`, `strata-dagger-gradle-test/src/test/kotlin/io/github/nakulov/strata/dagger/gradle/test/UserProject.kt` — итог сборки с контрактами
- Изменить: `strata-dagger-gradle-test/src/test/kotlin/io/github/nakulov/strata/dagger/gradle/test/UserProjectSpec.kt:135`, `strata-dagger-gradle-test/src/test/kotlin/io/github/nakulov/strata/dagger/gradle/test/UserProjectSpecData.kt` — новые случаи

- [x] 1. Тест: контракт в обоих приложениях, забытый экран, `dependencies` компонента

`UserBuild.kt`:
```kotlin
package io.github.nakulov.strata.dagger.gradle.test

// Итог сборки проекта пользователя: исходы названных задач, модули экранов и контрактов из StrataAppModule
// Android-приложения и то, что запущенное desktop-приложение нашло в своём графе: маршруты экранов стека и маршруты
// контрактов. Приложения в сборке нет — список пуст.
internal data class UserBuild(
    val outcomes: List<String>,
    val androidModules: List<String>,
    val desktopRoutes: List<String>,
    val contractRoutes: List<String>,
)
```

`UserProject.kt`:
```diff
 private const val ROUTE_PREFIX = "route: "
+private const val CONTRACT_PREFIX = "contract: "
@@ после констант @@
 private const val SOURCES_DIR = "/kotlin/"
 
+// Модули экранов и контрактов в списках созданного StrataAppModule.
+private val MODULE_SUFFIXES = listOf("EntryModule::class,", "ContractModule::class,")
+
 // Исключение KT-TEST-6: настоящую сборку Gradle не подменить, а её вывод не сравнить целиком — в нём пути и время.
-// Поэтому тесты сравнивают исходы задач и экраны приложений. Android-приложение в тесте не запустить: его экраны — из
-// созданного StrataAppModule. source — папка модуля, из которой копируется проект.
+// Поэтому тесты сравнивают исходы задач, экраны и контракты приложений. Android-приложение в тесте не запустить: его
+// экраны и контракты — из созданного StrataAppModule. source — папка модуля, из которой копируется проект.
@@ создание UserBuild @@
             outcomes = outcomes,
-            androidScreens = findAndroidScreens(arguments),
-            desktopRoutes = findDesktopRoutes(result),
+            androidModules = findAndroidModules(arguments),
+            desktopRoutes = findPrinted(result, ROUTE_PREFIX),
+            contractRoutes = findPrinted(result, CONTRACT_PREFIX),
         )
@@ функции findAndroidScreens и findDesktopRoutes @@
-    private fun findAndroidScreens(arguments: List<String>): List<String> {
+    private fun findAndroidModules(arguments: List<String>): List<String> {
         // Файл остаётся от прошлой сборки той же папки: читать его можно, только если приложение собирали сейчас.
         if (ANDROID_ASSEMBLE !in arguments) return emptyList()
         return directory.resolve(ANDROID_MODULE_PATH)
             .readLines()
-            .filter { line -> line.endsWith(suffix = "EntryModule::class,") }
+            .filter { line -> MODULE_SUFFIXES.any { suffix -> line.endsWith(suffix) } }
             .map { line -> line.trim() }
     }
 
-    private fun findDesktopRoutes(result: BuildResult): List<String> {
+    private fun findPrinted(result: BuildResult, prefix: String): List<String> {
         return result.output
             .lines()
-            .filter { line -> line.startsWith(ROUTE_PREFIX) }
-            .map { line -> line.removePrefix(ROUTE_PREFIX) }
+            .filter { line -> line.startsWith(prefix) }
+            .map { line -> line.removePrefix(prefix) }
     }
```

`UserProjectSpec.kt` — в конец, после последнего `given`:
```diff
             }
         }
     }
+
+    given(name = "пересборка: объявление удалено, класс экрана остался") {
+        rebuiltProject.replaceSources(makeDeletedHistoryEntry())
+        `when` {
+            val errors = rebuiltProject.findStrataErrors(listOf(DESKTOP_RUN), text = "@ScreenEntry")
+            then {
+                errors shouldBe makeForgottenScreen()
+            }
+        }
+    }
+
+    withGivens(
+        nameFn = { case -> "пересборка своего класса: ${case.arg1}" },
+        case(
+            arg1 = "объявление возвращено",
+            arg2 = makeRestoredHistoryEntry(),
+        ),
+        case(
+            arg1 = "класс экрана получает объект из dependencies компонента",
+            arg2 = makeComponentDependency(),
+        ),
+    ) { _, sources ->
+        `when` {
+            rebuiltProject.replaceSources(sources)
+            val build = rebuiltProject.createBuild(listOf(DESKTOP_RUN))
+            then {
+                build shouldBe makeDesktopBuild(HISTORY_ROUTE, SEARCH_ROUTE)
+            }
+        }
+    }
 })
```

`UserProjectSpecData.kt` — исходники перед `makeAppTasks`:
```kotlin
private const val HISTORY_SOURCES = "history/src/commonMain/kotlin/user/history"
private const val HISTORY_ENTRY_PATH = "$HISTORY_SOURCES/HistoryEntry.kt"
private const val APP_SOURCES = "app-desktop/src/main/kotlin/user/app"

private const val HISTORY_ENTRY_CODE = """package user.history

import io.github.nakulov.strata.dagger.entry.ScreenEntry
import io.github.nakulov.strata.dagger.entry.createCustomScreenEntry
import user.history.main.HistoryScreen

@ScreenEntry
internal val historyEntry = createCustomScreenEntry<HistoryRoute, HistoryScreen>()
"""

private const val USER_SESSION_CODE = """package user.shared

class UserSession
"""

private const val SESSION_SCREEN_CODE = """package user.history.main

import io.github.nakulov.strata.dagger.screen.InjectedScreen
import io.github.nakulov.strata.dagger.screen.ScreenParts
import io.github.nakulov.strata.screen.news.NoEvents
import io.github.nakulov.strata.screen.news.NoNavigationRouter
import io.github.nakulov.strata.screen.view.NoActions
import user.history.main.viewmodel.HistoryViewModel
import user.shared.PlainView
import user.shared.PlainViewState
import user.shared.UserSession
import javax.inject.Inject

internal class HistoryScreen
@Inject constructor(
    parts: ScreenParts<PlainView, HistoryViewModel, NoNavigationRouter>,
    val session: UserSession,
) : InjectedScreen<PlainViewState, NoEvents, NoActions, NoNavigationRouter, HistoryViewModel>(
    HistoryViewModel::class,
    parts,
)
"""

private const val SESSION_COMPONENT_CODE = """package user.app

import dagger.Component
import user.shared.UserSession

@Component(modules = [SessionModule::class])
interface SessionComponent {

    fun session(): UserSession
}
"""

private const val SESSION_MODULE_CODE = """package user.app

import dagger.Module
import dagger.Provides
import user.shared.UserSession

@Module
object SessionModule {

    @Provides
    fun provideSession(): UserSession = UserSession()
}
"""

private const val SESSION_APP_CODE = """package user.app

import dagger.Component
import io.github.nakulov.strata.dagger.app.StrataApp
import io.github.nakulov.strata.dagger.stack.MainStack
import io.github.nakulov.strata.dagger.stack.StackFactory

@StrataApp
@Component(modules = [StrataAppModule::class], dependencies = [SessionComponent::class])
interface AppComponent {

    fun getMainStack(): StackFactory<MainStack>
}
"""

private const val SESSION_ROUTES_CODE = """package user.app

import dagger.Component
import user.history.api.HistoryContract

@Component(modules = [StrataAppModule::class], dependencies = [SessionComponent::class])
internal interface RoutesComponent {

    fun stackComponents(): MainStackComponent.Factory

    fun historyContract(): HistoryContract
}
"""

private const val SESSION_MAIN_CODE = """package user.app

import io.github.nakulov.strata.navigation.contract.createRoute

fun main() {
    val session = DaggerSessionComponent.create()
    DaggerAppComponent.builder()
        .sessionComponent(session)
        .build()
        .getMainStack()
        .create()
        .screens
    val routes = DaggerRoutesComponent.builder()
        .sessionComponent(session)
        .build()
    routes.stackComponents()
        .create()
        .screens()
        .map { factory -> factory.routeClass }
        .mapNotNull { routeClass -> routeClass.simpleName }
        .sorted()
        .forEach { route -> println("route: " + route) }
    val contractRoute = routes.historyContract()
        .createRoute()
    println("contract: " + contractRoute)
}
"""
```

`UserProjectSpecData.kt` — ожидания:
```diff
@@ функция makeAppsBuild @@
-        androidScreens = listOf("HistoryEntryModule::class,", "SearchEntryModule::class,"),
+        androidModules = listOf(
+            "CreateHistoryContractModule::class,",
+            "HistoryEntryModule::class,",
+            "SearchEntryModule::class,",
+        ),
         desktopRoutes = listOf(HISTORY_ROUTE, SEARCH_ROUTE),
+        contractRoutes = listOf(HISTORY_ROUTE),
     )
@@ функция makeDesktopBuild @@
-        androidScreens = emptyList(),
+        androidModules = emptyList(),
         desktopRoutes = routes.toList(),
+        contractRoutes = listOf(HISTORY_ROUTE),
     )
@@ функция makeNoAndroidBuild @@
-        androidScreens = emptyList(),
+        androidModules = emptyList(),
         desktopRoutes = emptyList(),
+        contractRoutes = emptyList(),
     )
@@ после функции makeForgottenViewModel @@
+fun makeDeletedHistoryEntry(): Map<String, String?> {
+    return mapOf(HISTORY_ENTRY_PATH to null)
+}
+
+// ViewModel забытого экрана отдельной ошибкой не показана: причина у них одна.
+fun makeForgottenScreen(): List<String> {
+    return listOf(
+        "user/history/main/HistoryScreen.kt:13: Экран HistoryScreen не объявлен: добавь @ScreenEntry с " +
+            "createCustomScreenEntry<…, HistoryScreen>(). Если это базовый класс, сделай его abstract",
+    )
+}
+
+fun makeRestoredHistoryEntry(): Map<String, String?> {
+    return mapOf(HISTORY_ENTRY_PATH to HISTORY_ENTRY_CODE)
+}
+
+// HistoryScreen просит UserSession, а отдаёт его только SessionComponent: без dependencies граф не соберётся.
+fun makeComponentDependency(): Map<String, String?> {
+    return mapOf(
+        "shared/src/commonMain/kotlin/user/shared/UserSession.kt" to USER_SESSION_CODE,
+        "$HISTORY_SOURCES/main/HistoryScreen.kt" to SESSION_SCREEN_CODE,
+        "$APP_SOURCES/SessionModule.kt" to SESSION_MODULE_CODE,
+        "$APP_SOURCES/SessionComponent.kt" to SESSION_COMPONENT_CODE,
+        "$APP_SOURCES/AppComponent.kt" to SESSION_APP_CODE,
+        "$APP_SOURCES/RoutesComponent.kt" to SESSION_ROUTES_CODE,
+        "$APP_SOURCES/Main.kt" to SESSION_MAIN_CODE,
+    )
+}
+
 private fun makeRouteCode(route: String): String {
```

- [x] 2. Минимальный код: проект пользователя с контрактом и своим классом экрана

`history-api/build.gradle.kts`:
```kotlin
plugins {
    id(/* id = */ "org.jetbrains.kotlin.multiplatform")
    id(/* id = */ "com.android.kotlin.multiplatform.library")
    id(/* id = */ "org.jetbrains.kotlin.plugin.compose")
    id(/* id = */ "io.github.nakulov.strata.dagger")
}
```

`HistoryContract.kt`:
```kotlin
package user.history.api

import io.github.nakulov.strata.navigation.contract.ScreenContract

fun interface HistoryContract : ScreenContract<Unit>
```

`CreateHistoryContract.kt`:
```kotlin
package user.history

import io.github.nakulov.strata.dagger.contract.ContractEntry
import user.history.api.HistoryContract

@ContractEntry
internal fun createHistoryContract(): HistoryContract {
    return HistoryContract { _ -> HistoryRoute }
}
```

`HistoryScreen.kt`:
```kotlin
package user.history.main

import io.github.nakulov.strata.dagger.screen.InjectedScreen
import io.github.nakulov.strata.dagger.screen.ScreenParts
import io.github.nakulov.strata.screen.news.NoEvents
import io.github.nakulov.strata.screen.news.NoNavigationRouter
import io.github.nakulov.strata.screen.view.NoActions
import user.history.main.viewmodel.HistoryViewModel
import user.shared.PlainView
import user.shared.PlainViewState
import javax.inject.Inject

internal class HistoryScreen
@Inject constructor(
    parts: ScreenParts<PlainView, HistoryViewModel, NoNavigationRouter>,
) : InjectedScreen<PlainViewState, NoEvents, NoActions, NoNavigationRouter, HistoryViewModel>(
    HistoryViewModel::class,
    parts,
)
```

`HistoryEntry.kt`:
```kotlin
package user.history

import io.github.nakulov.strata.dagger.entry.ScreenEntry
import io.github.nakulov.strata.dagger.entry.createCustomScreenEntry
import user.history.main.HistoryScreen

@ScreenEntry
internal val historyEntry = createCustomScreenEntry<HistoryRoute, HistoryScreen>()
```

`history/build.gradle.kts`:
```diff
             implementation(project(path = ":shared"))
+            implementation(project(path = ":history-api"))
```

`app-desktop/build.gradle.kts`:
```diff
     implementation(project(path = ":search"))
+    // Только контракт: сам модуль history приложение не подключает.
+    implementation(project(path = ":history-api"))
```

`project/build.gradle.kts` — дефис в `namespace` недопустим:
```diff
-                    namespace = "user.${project.name}"
+                    val packageName = project.name
+                        .replace(oldChar = '-', newChar = '.')
+                    namespace = "user.$packageName"
```

`settings.gradle.kts`:
```diff
 include(":history")
+include(":history-api")
```

`Main.kt`:
```kotlin
package user.app

import io.github.nakulov.strata.navigation.contract.createRoute

// Граф создаётся по-настоящему: набор экранов собирается без ошибки о повторе маршрута. Маршруты набора и маршрут
// контракта сравнивает тест.
fun main() {
    DaggerAppComponent.create()
        .getMainStack()
        .create()
        .screens
    val routes = DaggerRoutesComponent.create()
    routes.stackComponents()
        .create()
        .screens()
        .mapNotNull { factory -> factory.routeClass.simpleName }
        .sorted()
        .forEach { route -> println(message = "route: $route") }
    val contractRoute = routes.historyContract()
        .createRoute()
    println(message = "contract: $contractRoute")
}
```

`RoutesComponent.kt`:
```kotlin
package user.app

import dagger.Component
import user.history.api.HistoryContract

// Только для проверки: набор экранов, из которого собран стек, и контракт. Сам стек их не показывает.
@Component(modules = [StrataAppModule::class])
internal interface RoutesComponent {

    fun stackComponents(): MainStackComponent.Factory

    fun historyContract(): HistoryContract
}
```

- [x] 3. Запустить `./gradlew :strata-dagger-gradle-test:test --tests '*UserProjectSpec*'` — `BUILD SUCCESSFUL`
- [x] 4. Запустить `./gradlew :strata-dagger-gradle-test:check` — `BUILD SUCCESSFUL`
- [x] 5. Коммит — тест и проект вместе: «Проект пользователя собирается с контрактом и своим классом экрана»

### Приёмка
- [ ] Запустить `./gradlew build` — `BUILD SUCCESSFUL`
- [ ] Что даёт этот PR — проверено: контракт есть в Android- и desktop-приложении, `history` приложение напрямую не подключает
- [ ] Крайние случаи обработаны: объявление удалено и возвращено при пересборке, класс экрана получает объект из `dependencies`
- [ ] Критерии цели из «Обзора» — по пунктам

## Открыто
Нет.

## После завершения
- Ручная проверка на Android: запустить `sample/dagger/app-android`, каталог → заказы → поворот → назад. Заказы открываются через контракт, строка вида «Чайник × 2», после поворота экран на месте, «назад» возвращает в каталог.
- Магазин на опубликованных артефактах: опубликовать Strata в `~/.m2` и собрать магазин с `-Pstrata.useArtifacts` — `BUILD SUCCESSFUL`. Запускает пользователь.
