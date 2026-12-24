# Ошибка в объявлении экрана останавливает сборку

**Цель:** ошибка в объявлении экрана на Dagger останавливает сборку и говорит, что исправить (#273).
**Архитектура:** проверяет сам процессор `strata-dagger-ksp`. Ошибки одного объявления — при чтении, повторы маршрута и забытые ViewModel — в конце прохода по модулю, повторы между модулями — при сборке приложения, по указателям `@ModuleIndex`. Пустой сводный файл возвращает процессору все ViewModel при пересборке.
**Стек:** Kotlin, KSP 2.3.16, KotlinPoet, Dagger 2.61; тесты — KotestKit, kctfork, Gradle TestKit.

---

## Ограничения
- Не трогать: `strata-core/`, `strata-screen/`, `strata-navigation/`, `strata-dagger-gradle/` — проверки нужны только процессору (груминг #273, «Архитектура»)
- Не трогать: `sample/dagger/` — магазин проходит новые проверки без правок, это часть критерия цели
- Без новых модулей и зависимостей (груминг #273, «Архитектура» и «Тестирование»)
- Только ошибки: без предупреждений и без настройки, которая проверку отключает (груминг #273, «Обработка ошибок»)
- Покрытие `strata-dagger` и `strata-dagger-ksp` — 100 %; у публичного API — KDoc (`docs/project/kdoc.md`)
- Только версии Kotlin и KSP этого проекта
- Новый код — нейтральные примеры: поиск, история, фильтр
<!-- Упёрся в ограничение — остановись, новый круг обсуждения с пользователем. -->

## Обзор
- Что реализуется: пять проверок процессора. `private`-объявление; View не подходит к ViewModel; `@ScreenScope` на View; маршрут объявлен дважды в модуле и между модулями; ViewModel с `@Inject` без объявления.
- Какую проблему решает, что даёт: сейчас забытый экран молча пропадает из графа, и приложение падает при переходе, а остальные ошибки видны в созданном коде, а не в своём. После — ошибка на строке пользователя с готовым исправлением.
- Как встраивается: код пользователя и вызовы не меняются. В `@ModuleIndex`, которую пишет только процессор, появляются поля `route` и `entry`.
- Критерии цели:
  - тексты и строки всех ошибок проверены спеками kctfork
  - пересборка проверена спекой TestKit: удалённое объявление — ошибка, возвращённое — собирается без `clean`
  - магазин `sample/dagger` собирается без правок

## Контекст
- Задействованные файлы:
  - `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/ScreenEntryProcessor.kt` — проход KSP, показывает ошибки
  - `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/entry/ScreenEntryReader.kt` — объявление → модель
  - `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/app/AppGenerator.kt` — `StrataAppModule` приложения
  - `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/index/IndexReader.kt`, `code/IndexFile.kt` — чтение и запись указателей
  - `strata-dagger-gradle-test/` — сборка настоящего проекта через TestKit
- Паттерны:
  - ошибка — `logger.error(текст, узел)`: узел даёт файл и строку
  - типы базового класса — через `asMemberOf`: параметры типа промежуточных классов подставляет KSP
  - спеки — `withGivens` + `case` + `shouldReturnTest`, данные — в `<Имя>SpecData.kt`
- Зависимости: новых нет
- Процессоры фичи (`preProcessor`, `postProcessor`): план их не реализует. `PlainFeature` из PR 4 ни на что не реагирует, оба параметра остаются `null` (`strata-core/src/commonMain/kotlin/io/github/nakulov/strata/core/Feature.kt:68`). План сверен с `dev` после #305, где появились `createReactions { }` и `ReactionProcessor`
- Подходы: из груминга — проверяет сам процессор

Поведение KSP, на которое опирается код (проверено запуском):
- Узел прошлого прохода в `finish()` показать нельзя: KSP падает с `INTERNAL_ERROR`. Поэтому узлы для поздних ошибок ищутся заново в каждом проходе.
- `onError()` вызывается вместо `finish()`, если ошибка уже есть.
- При пересборке `getAllFiles()` отдаёт только изменённые файлы и файлы, от которых зависит aggregating-вывод.

## Структура файлов
Карта пакетов `strata-dagger-ksp`, корень — `io.github.nakulov.strata.dagger.ksp`:
- `symbol` — вопросы к узлам KSP, которые нужны нескольким пакетам
- `route` — поиск повторов маршрута
- `viewmodel` — поиск ViewModel без объявления
- Источник структуры: `COM-PKG` — в документации проекта структуры нет; состав `route` и `viewmodel` — груминг #273, «Архитектура»

Карта пакетов `strata-dagger-gradle-test/project`:
- `user.shared.feature.plain` — пустая фича тестовых экранов
- `user.<модуль>.main.viewmodel` — ViewModel экрана модуля
- Источник структуры: `STRATA-SCREEN` банка

Сокращения: `KSP/` = `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/`, `KSPT/` = `strata-dagger-ksp/src/test/kotlin/io/github/nakulov/strata/dagger/ksp/`, `TK/` = `strata-dagger-gradle-test/src/test/kotlin/io/github/nakulov/strata/dagger/gradle/test/`, `PRJ/` = `strata-dagger-gradle-test/project/`.

Вопросы к узлам KSP (PR 1):
- Создать: `KSP/symbol/ExpandAlias.kt` — раскрывает `typealias`; вход: `KSType.expandAlias(): KSType`
- Создать: `KSP/symbol/IsUnresolved.kt` — тип ещё не найден; вход: `KSType.isUnresolved(): Boolean`
- Создать: `KSP/symbol/FindSuperClass.kt` — базовый класс по имени; вход: `KSClassDeclaration.findSuperClass(name): KSClassDeclaration?`
- Создать: `KSP/symbol/HasAnnotation.kt` — аннотация по имени; вход: `KSAnnotated.hasAnnotation(name): Boolean`
- Создать: `KSP/symbol/StrataTypes.kt` — полные имена классов Strata, нужные нескольким пакетам
- Изменить: `KSP/code/StrataNames.kt:30` — имя `ScreenScope` берёт оттуда же

Ошибки одного объявления (PR 1):
- Создать: `KSP/entry/PartTypes.kt` — состояние, события и действия одной части экрана
- Создать: `KSP/entry/ScreenTypes.kt` — типы View, ViewModel и Router экрана
- Создать: `KSP/entry/ScreenTypesReader.kt` — читает их из базовых классов; вход: `read(view, viewModel): ScreenTypes?`
- Создать: `KSP/entry/EntryMistakes.kt` — тексты ошибок объявления; вход: `find(property, view, viewModel, types): List<String>`
- Изменить: `KSP/entry/EntryReading.kt:13` — `NotScreenEntry` → `Rejected(messages)`; в PR 5 ещё `viewModel`
- Изменить: `KSP/entry/ScreenEntryReader.kt` — вызывает чтение типов и проверки
- Изменить: `KSP/ScreenEntryProcessor.kt:77` — показывает все ошибки объявления
- Создать: `KSPT/entry/EntryMistakesSpec.kt`, `EntryMistakesSpecData.kt` — каждая ошибка и случаи без ошибки
- Изменить: `KSPT/fixture/OtherProcessor.kt` — чужой процессор создаёт ещё и состояние

Повтор маршрута в модуле (PR 2):
- Создать: `KSP/route/RouteEntry.kt` — маршрут и имя его объявления
- Создать: `KSP/route/DuplicateRoute.kt` — повтор и текст ошибки
- Создать: `KSP/route/FindDuplicateRoutes.kt` — вход: `findDuplicateRoutes(entries): List<DuplicateRoute>`
- Создать: `KSP/route/OwnRoutes.kt` — повторы в самом модуле; вход: `add(route)`, `updateDuplicates(resolver)`, `reportDuplicates()`
- Изменить: `KSP/entry/ScreenEntryModel.kt:11` — поле `routeEntry`
- Изменить: `KSP/entry/ScreenEntryReader.kt`, `KSP/ScreenEntryProcessor.kt`
- Создать: `KSPT/route/OwnRoutesSpec.kt`, `OwnRoutesSpecData.kt` — повторы в модуле

Повтор маршрута между модулями (PR 3):
- Изменить: `strata-dagger/src/commonMain/kotlin/io/github/nakulov/strata/dagger/index/ModuleIndex.kt:18` — поля `route` и `entry`
- Изменить: `strata-dagger/api/android/strata-dagger.api:24`, `strata-dagger/api/desktop/strata-dagger.api:24` — порождённый снимок ABI
- Создать: `KSP/index/IndexedScreen.kt` — экран из указателя
- Изменить: `KSP/index/IndexReader.kt` — вход: `readScreens(resolver): List<IndexedScreen>`
- Изменить: `KSP/code/IndexFile.kt:13` — вход: `createIndexFile(module, route): FileSpec`
- Изменить: `KSP/app/AppGenerator.kt:32` — ищет повторы до создания `StrataAppModule`
- Изменить: `KSP/ScreenEntryProcessor.kt` — передаёт экраны с маршрутами
- Изменить: `KSPT/app/AppGeneratorSpec.kt:72`, `AppGeneratorSpecData.kt` — повторы между модулями и с приложением
- Изменить: `KSPT/ScreenEntryProcessorSpecData.kt:239` — новый вид указателя
- Изменить: `KSPT/fixture/CompiledEntry.kt`, `CompileEntry.kt` — приложение видит модули модуля
- Изменить: `KSPT/route/OwnRoutesSpec.kt`, `OwnRoutesSpecData.kt` — `internal`-маршрут в публичном указателе

ViewModel тестового проекта (PR 4):
- Создать: `PRJ/shared/src/commonMain/kotlin/user/shared/feature/plain/PlainFeature.kt`, `PlainActor.kt`, `model/PlainAction.kt`, `model/PlainState.kt` — пустая фича
- Создать: `PRJ/search/src/commonMain/kotlin/user/search/main/viewmodel/SearchViewModel.kt`, `PRJ/history/src/commonMain/kotlin/user/history/main/viewmodel/HistoryViewModel.kt`, `PRJ/profile/src/commonMain/kotlin/user/profile/main/viewmodel/ProfileViewModel.kt` — своя ViewModel в каждом модуле
- Изменить: `SearchEntry.kt`, `HistoryEntry.kt`, `ProfileEntry.kt` тех же модулей — объявляют свою ViewModel
- Удалить: `PRJ/shared/src/commonMain/kotlin/user/shared/PlainViewModel.kt`

Забытая ViewModel (PR 5):
- Создать: `KSP/viewmodel/InjectedViewModelFinder.kt` — ViewModel модуля с `@Inject`; вход: `find(resolver): List<KSClassDeclaration>`
- Создать: `KSP/viewmodel/ForgottenViewModels.kt` — те из них, которых нет в объявлениях; вход: `addDeclared(viewModel)`, `updateInjected(resolver)`, `generateFile()`, `report()`
- Создать: `KSP/code/ViewModelsFile.kt` — сводный файл; вход: `createViewModelsFile(viewModels): FileSpec`
- Изменить: `KSP/entry/EntryReading.kt`, `KSP/entry/ScreenEntryReader.kt`, `KSP/ScreenEntryProcessor.kt`
- Создать: `KSPT/viewmodel/ForgottenViewModelsSpec.kt`, `ForgottenViewModelsSpecData.kt`
- Изменить: `KSPT/ScreenEntryProcessorSpecData.kt`, `KSPT/entry/EntryMistakesSpecData.kt`, `KSPT/route/OwnRoutesSpecData.kt`, `KSPT/app/AppGeneratorSpecData.kt` — `SearchViewModel` есть только там, где её объявляют
- Изменить: `TK/UserProject.kt`, `TK/UserProjectSpec.kt`, `TK/UserProjectSpecData.kt` — пересборка

Документация:
- Изменить: `strata-dagger/README.md:136`, `:155` — раздел «Ошибки сборки», по частям в PR 1, 2, 3 и 5

## Прогресс
- `[x]` — сразу после завершения; ➕ — новая задача (только с согласия пользователя); ⚠️ — проблема или блокер.
- Отклонение от объёма — обнови план. Всё — не молча: сообщай пользователю.
- План синхронен с фактической работой.

## Обзор решения
- Подход и архитектура: чтение объявления возвращает готовое объявление, «тип ещё не найден» или ошибки с текстом. Проверки всего модуля копят данные в проходах, а показывают ошибки в `finish()` или `onError()`: раньше прочитаны ещё не все объявления.
- Решения:
  - типы берутся из членов базовых классов: у View — `Content` и `onEvent`, у ViewModel — `viewState`, `events`, `actions`, `connect`. Так база экрана может лежать в другом модуле и иметь свои параметры типа
  - типы сравниваются `isAssignableFrom` в обе стороны, а не `==`: тип через `typealias` — тот же тип
  - все ошибки объявления — за одну сборку, иначе их исправляют по одной
  - повтор в модуле — на втором объявлении, между модулями — на первом компоненте с `@StrataApp`: исходников модулей там нет
  - маршруты сравниваются по полному имени: одинаковые короткие имена в разных пакетах — разные маршруты
  - сводный файл — Kotlin-файл без классов: ресурс с одним именем из двух модулей не дал бы собрать Android-приложение
  - сводный файл создаётся, когда прочитаны все объявления, а не в первом проходе: раньше не найдена ViewModel, чей базовый класс создаёт другой процессор. Комментарий файла перечисляет ViewModel — по нему это проверяет спека
  - тип объявления не найден — о забытых ViewModel молчим: это объявление могло назвать любую из них
  - `SearchViewModel` в тестовых данных отделена от `SCREEN_CODE` только в PR 5: до проверки забытых ViewModel это не нужно
- Как вписывается в систему: ядро, Gradle-плагин и код пользователя не меняются
- Обратная совместимость: не нужна — модуль в разработке, `@ModuleIndex` пишет только процессор; приложение и модули собираются одной версией
- Запасной: проверка в приложении по указателям — переходим, если сводный файл заметно замедлит сборку большого модуля
- Отклонено:
  - проверка забытых ViewModel в приложении — модуль экрана собрался бы, у ошибки нет строки в исходнике, нужна лишняя публичная аннотация
  - любая ViewModel без объявления, даже без `@Inject` — ложные ошибки у собранных руками
  - проверка «приложение не видит модуль» — плагин `.app` уже показывает приложению зависимости зависимостей; модуль, не подключённый совсем, при сборке не найти
  - имена созданных модулей Dagger в тексте повтора — в исходниках их нет

## Технические детали
- Структуры данных и изменения:
  - `EntryReading.Rejected(messages: List<String>, viewModel: ClassName?)` вместо `NotScreenEntry`
  - `RouteEntry(route: ClassName, entry: String)`, `IndexedScreen(module: ClassName, route: RouteEntry)`
  - `@ModuleIndex(module: KClass<*>, route: KClass<*>, entry: String)`
- Тексты ошибок:
  - «Объявление экрана не может быть private: сделай его internal»
  - «OtherView не подходит к SearchViewModel: разные состояния — OtherState и SearchViewState, разные события — …, разные действия — …». Короткие имена совпали — в тексте полные
  - «Убери @ScreenScope с SearchView: View переживёт поворот и останется со старыми данными»
  - «Маршрут search.SearchRoute объявлен дважды: a.aEntry и b.bEntry. Оставь одно объявление»; объявлений три и больше — «объявлен несколько раз: a.aEntry, b.bEntry, c.cEntry»
  - «Экран с SearchViewModel не объявлен: добавь @ScreenEntry со screenEntry<…, SearchViewModel>()»; у `open` ещё «. Если это базовый класс, убери @Inject»
- Поток обработки: объявления прочитаны → ошибки объявлений сразу → маршруты и ViewModel накоплены → последний проход → повторы, затем забытые ViewModel → в приложении повторы между модулями, без них создаётся `StrataAppModule`

## Состав работ
**Шаги реализации** (в этой кодовой базе):
- PR 1: ошибка внутри одного объявления останавливает сборку
  - [x] Задача 1: Ошибки одного объявления
  - [x] Задача 2: Таблица ошибок в README
  - [x] Приёмка
- PR 2: повтор маршрута в одном модуле останавливает сборку
  - [x] Задача 3: Повтор маршрута в модуле
  - [x] Приёмка
- PR 3: повтор маршрута в разных модулях останавливает сборку приложения
  - [x] Задача 4: Повтор маршрута между модулями
  - [x] Приёмка
- PR 4: у каждого экрана тестового проекта своя ViewModel
  - [x] Задача 5: ViewModel по модулям
  - [x] Приёмка
- PR 5: экран без объявления останавливает сборку
  - [x] Задача 6: Забытая ViewModel
  - [x] Задача 7: Пересборка
  - [ ] Приёмка

**После завершения** (внешнее, без чекбоксов):
- клик по ошибке в IDE ведёт на строку ViewModel

## PR 1: Ошибка внутри одного объявления останавливает сборку
**Объём:** `strata-dagger-ksp` — чтение типов, проверки и спека; `strata-dagger/README.md` — таблица ошибок; ≈ 17 файлов

### Задача 1: Ошибки одного объявления
- Создать: `KSP/symbol/ExpandAlias.kt`, `IsUnresolved.kt`, `FindSuperClass.kt`, `HasAnnotation.kt` — вопросы к узлам KSP
- Создать: `KSP/symbol/StrataTypes.kt` — общие имена классов Strata
- Изменить: `KSP/code/StrataNames.kt:4,30` — имя `ScreenScope` из `StrataTypes`
- Создать: `KSP/entry/PartTypes.kt`, `ScreenTypes.kt`, `ScreenTypesReader.kt` — типы частей экрана
- Создать: `KSP/entry/EntryMistakes.kt` — тексты ошибок
- Изменить: `KSP/entry/EntryReading.kt:13`, `KSP/entry/ScreenEntryReader.kt`, `KSP/ScreenEntryProcessor.kt:23,77`
- Создать: `KSPT/entry/EntryMistakesSpec.kt`, `EntryMistakesSpecData.kt` — каждая ошибка и случаи без ошибки
- Изменить: `KSPT/fixture/OtherProcessor.kt:17,26` — состояние от чужого процессора

- [x] 1. Падающий тест: каждая ошибка объявления, две сразу и три случая без ошибки

  `KSPT/entry/EntryMistakesSpec.kt`:
```kotlin
package io.github.nakulov.strata.dagger.ksp.entry

import io.github.nakulov.kotestkit.TestOptions
import io.github.nakulov.kotestkit.case
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.kotestkit.withGivens
import io.github.nakulov.strata.dagger.ksp.SCREEN_CODE
import io.github.nakulov.strata.dagger.ksp.fixture.compileApp
import io.github.nakulov.strata.dagger.ksp.fixture.compileEntry
import io.github.nakulov.strata.dagger.ksp.makeCompiled
import io.kotest.core.spec.style.BehaviorSpec

class EntryMistakesSpec : BehaviorSpec({
    withGivens(
        nameFn = { case -> "объявление: ${case.arg1}" },
        case(
            arg1 = "private",
            arg2 = makePrivateEntry(),
            arg3 = makePrivateError(),
        ),
        case(
            arg1 = "у View другое состояние",
            arg2 = makeOtherStateEntry(),
            arg3 = makeOtherStateError(),
        ),
        case(
            arg1 = "у View другие события",
            arg2 = makeOtherEventEntry(),
            arg3 = makeOtherEventError(),
        ),
        case(
            arg1 = "у View другие действия",
            arg2 = makeOtherActionsEntry(),
            arg3 = makeOtherActionsError(),
        ),
        case(
            arg1 = "у View всё другое",
            arg2 = makeOtherViewEntry(),
            arg3 = makeOtherViewError(),
        ),
        case(
            arg1 = "состояния с одним именем в разных пакетах",
            arg2 = makeSameNameEntry(),
            arg3 = makeSameNameError(),
        ),
        case(
            arg1 = "@ScreenScope на View",
            arg2 = makeScopedViewEntry(),
            arg3 = makeScopedViewError(),
        ),
        // Все ошибки сразу: иначе их пришлось бы исправлять по одной за сборку.
        case(
            arg1 = "private и @ScreenScope на View",
            arg2 = makePrivateScopedEntry(),
            arg3 = makePrivateScopedError(),
        ),
        case(
            arg1 = "состояние через typealias",
            arg2 = makeAliasStateEntry(),
            arg3 = makeCompiled(),
        ),
        case(
            arg1 = "состояние создаёт другой процессор",
            arg2 = makeGeneratedStateEntry(),
            arg3 = makeCompiled(),
        ),
    ) { _, entry, expected ->
        shouldReturnTest(expected) { compileEntry(SCREEN_CODE, entry).outcome }
    }

    shouldReturnTest(
        expected = makeCompiled(),
        options = TestOptions(name = "типовой экран с базовыми классами из другого модуля"),
    ) {
        // Без SCREEN_CODE не соберётся код чужого процессора из фикстуры.
        val library = compileEntry(SCREEN_CODE, BASE_CODE)
        compileApp(library, TYPICAL_ENTRY_CODE).outcome
    }
})
```

  `KSPT/entry/EntryMistakesSpecData.kt`:
```kotlin
package io.github.nakulov.strata.dagger.ksp.entry

import io.github.nakulov.strata.dagger.ksp.COMPILATION_ERROR

private const val PRIVATE_TEXT = "Объявление экрана не может быть private: сделай его internal"
private const val SCOPED_VIEW_TEXT =
    "Убери @ScreenScope с ScopedView: View переживёт поворот и останется со старыми данными"
private const val SCOPED_VIEW_CODE = """
        @ScreenScope
        class ScopedView @Inject constructor() : StrataView<SearchViewState, NoEvents, NoActions>() {
            @Composable
            override fun Content(state: SearchViewState, actions: NoActions) = Unit
        }
"""

// Базовые классы типовых экранов в своём модуле: @Inject — только у наследников.
const val BASE_CODE = """
package base

import androidx.compose.runtime.Composable
import io.github.nakulov.strata.screen.news.NoEvents
import io.github.nakulov.strata.screen.news.NoNavigationRouter
import io.github.nakulov.strata.screen.view.NoActions
import io.github.nakulov.strata.screen.view.StrataView
import io.github.nakulov.strata.screen.view.ViewState
import io.github.nakulov.strata.screen.viewmodel.StrataViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class ListState<T>(val items: List<T>) : ViewState

abstract class ListView<T> : StrataView<ListState<T>, NoEvents, NoActions>() {
    @Composable
    override fun Content(state: ListState<T>, actions: NoActions) = Unit
}

open class ListViewModel<T> : StrataViewModel<ListState<T>, NoEvents, NoActions, NoNavigationRouter>(
    features = emptyList(),
    eventClass = NoEvents::class,
) {
    override val viewState: StateFlow<ListState<T>> = MutableStateFlow(ListState(emptyList()))
    override val actions: NoActions = NoActions
}
"""

const val TYPICAL_ENTRY_CODE = """
package items

import base.ListView
import base.ListViewModel
import dagger.Component
import io.github.nakulov.strata.dagger.entry.*
import io.github.nakulov.strata.navigation.Route
import io.github.nakulov.strata.navigation.screen.ScreenFactory
import javax.inject.Inject

object ItemsRoute : Route
class ItemsView @Inject constructor() : ListView<String>()
class ItemsViewModel @Inject constructor() : ListViewModel<String>()

@ScreenEntry internal val itemsEntry = screenEntry<ItemsRoute, ItemsView, ItemsViewModel>()

@Component(modules = [ItemsEntryModule::class])
interface AppComponent {
    fun screens(): Set<ScreenFactory<*>>
}
"""

fun makePrivateEntry(): String {
    return makeMistakenEntry(
        code = "@ScreenEntry private val searchEntry = screenEntry<SearchRoute, SearchView, SearchViewModel>()",
    )
}

fun makePrivateError(): List<String> {
    return makeError(PRIVATE_TEXT)
}

fun makeOtherStateEntry(): String {
    return makeOtherPartEntry(
        state = "OtherState",
        event = "NoEvents",
        actions = "NoActions",
    )
}

fun makeOtherStateError(): List<String> {
    return makeError(
        text = "OtherView не подходит к SearchViewModel: разные состояния — OtherState и SearchViewState",
    )
}

fun makeOtherEventEntry(): String {
    return makeOtherPartEntry(
        state = "SearchViewState",
        event = "OtherEvent",
        actions = "NoActions",
    )
}

fun makeOtherEventError(): List<String> {
    return makeError(text = "OtherView не подходит к SearchViewModel: разные события — OtherEvent и NoEvents")
}

fun makeOtherActionsEntry(): String {
    return makeOtherPartEntry(
        state = "SearchViewState",
        event = "NoEvents",
        actions = "OtherActions",
    )
}

fun makeOtherActionsError(): List<String> {
    return makeError(text = "OtherView не подходит к SearchViewModel: разные действия — OtherActions и NoActions")
}

fun makeOtherViewEntry(): String {
    return makeOtherPartEntry(
        state = "OtherState",
        event = "OtherEvent",
        actions = "OtherActions",
    )
}

fun makeOtherViewError(): List<String> {
    return makeError(
        text = "OtherView не подходит к SearchViewModel: разные состояния — OtherState и SearchViewState, " +
            "разные события — OtherEvent и NoEvents, разные действия — OtherActions и NoActions",
    )
}

// Вложенный SearchViewState: короткое имя то же, а тип другой.
fun makeSameNameEntry(): String {
    return makeOtherPartEntry(
        state = "Other.SearchViewState",
        event = "NoEvents",
        actions = "NoActions",
    )
}

fun makeSameNameError(): List<String> {
    return makeError(
        text = "OtherView не подходит к SearchViewModel: разные состояния — search.Other.SearchViewState и " +
            "search.SearchViewState",
    )
}

fun makeScopedViewEntry(): String {
    return makeMistakenEntry(
        code = """@ScreenEntry internal val searchEntry = screenEntry<SearchRoute, ScopedView, SearchViewModel>()
        $SCOPED_VIEW_CODE""",
    )
}

fun makeScopedViewError(): List<String> {
    return makeError(SCOPED_VIEW_TEXT)
}

fun makePrivateScopedEntry(): String {
    return makeMistakenEntry(
        code = """@ScreenEntry private val searchEntry = screenEntry<SearchRoute, ScopedView, SearchViewModel>()
        $SCOPED_VIEW_CODE""",
    )
}

fun makePrivateScopedError(): List<String> {
    return listOf(
        COMPILATION_ERROR,
        "Source1.kt:12: $PRIVATE_TEXT",
        "Source1.kt:12: $SCOPED_VIEW_TEXT",
    )
}

fun makeAliasStateEntry(): String {
    return makeOtherPartEntry(
        state = "AliasState",
        event = "NoEvents",
        actions = "NoActions",
    )
}

fun makeGeneratedStateEntry(): String {
    return makeMistakenEntry(
        code = """@ScreenEntry internal val itemEntry = screenEntry<SearchRoute, ItemView, ItemViewModel>()

        class ItemView @Inject constructor() : StrataView<GeneratedState, NoEvents, NoActions>() {
            @Composable
            override fun Content(state: GeneratedState, actions: NoActions) = Unit
        }

        class ItemViewModel @Inject constructor() :
            StrataViewModel<GeneratedState, NoEvents, NoActions, SearchRouter>(
                features = emptyList(),
                eventClass = NoEvents::class,
            ) {
            override val viewState: StateFlow<GeneratedState> = MutableStateFlow(GeneratedState())
            override val actions: NoActions = NoActions
        }
        """,
    )
}

private fun makeError(text: String): List<String> {
    return listOf(COMPILATION_ERROR, "Source1.kt:12: $text")
}

private fun makeOtherPartEntry(
    state: String,
    event: String,
    actions: String,
): String {
    return makeMistakenEntry(
        code = """@ScreenEntry internal val searchEntry = screenEntry<SearchRoute, OtherView, SearchViewModel>()

        class OtherState : ViewState
        interface OtherEvent : ViewNews
        interface OtherActions : ViewActions
        object Other { class SearchViewState : ViewState }
        typealias AliasState = SearchViewState

        class OtherView @Inject constructor() : StrataView<$state, $event, $actions>() {
            @Composable
            override fun Content(state: $state, actions: $actions) = Unit
        }
        """,
    )
}

// Без компонента приложения: иначе к ошибке объявления добавилась бы ошибка Dagger о ненайденном модуле экрана.
private fun makeMistakenEntry(code: String): String {
    return """
        package search

        import androidx.compose.runtime.Composable
        import io.github.nakulov.strata.dagger.entry.*
        import io.github.nakulov.strata.dagger.scope.ScreenScope
        import io.github.nakulov.strata.screen.news.*
        import io.github.nakulov.strata.screen.view.*
        import io.github.nakulov.strata.screen.viewmodel.StrataViewModel
        import javax.inject.Inject
        import kotlinx.coroutines.flow.*

        $code
    """
}
```

  `KSPT/fixture/OtherProcessor.kt` — код, который создаёт чужой процессор:
```diff
 import io.github.nakulov.strata.screen.view.NoActions
+import io.github.nakulov.strata.screen.view.ViewState
 import io.github.nakulov.strata.screen.viewmodel.StrataViewModel
 import javax.inject.Inject
@@
     override fun onNavigation(news: NoNavigation) = Unit
 }
 
+class GeneratedState : ViewState
+
 abstract class GeneratedViewModel : StrataViewModel<SearchViewState, NoEvents, NoActions, SearchRouter>(
```

- [x] 2. Запустить `./gradlew :strata-dagger-ksp:test --tests '*EntryMistakesSpec*'` — падает: 8 случаев. У `@ScreenScope` — `expected:<["COMPILATION_ERROR", "Source1.kt:12: Убери @ScreenScope с ScopedView: …"]> but was:<["OK"]>`; у остальных вместо нашего текста — ошибка в созданном `SearchEntryModule.kt`: `Cannot access 'val searchEntry…'` или `Argument type mismatch`. Три случая без ошибки зелёные

- [x] 3. Минимальный код: чтение типов, проверки, показ всех ошибок объявления

  `KSP/symbol/ExpandAlias.kt`:
```kotlin
package io.github.nakulov.strata.dagger.ksp.symbol

import com.google.devtools.ksp.symbol.KSType
import com.google.devtools.ksp.symbol.KSTypeAlias

// Тип, записанный через typealias, сам не класс: его объявление — псевдоним.
internal fun KSType.expandAlias(): KSType {
    val alias = declaration as? KSTypeAlias ?: return this
    return alias.type
        .resolve()
        .expandAlias()
}
```

  `KSP/symbol/IsUnresolved.kt`:
```kotlin
package io.github.nakulov.strata.dagger.ksp.symbol

import com.google.devtools.ksp.symbol.KSType

// Сам тип или один из его параметров ещё не найден: его может создать другой процессор.
internal fun KSType.isUnresolved(): Boolean {
    val expanded = expandAlias()
    return expanded.isError || expanded.arguments
        .mapNotNull { argument -> argument.type }
        .any { argumentType ->
            argumentType.resolve()
                .isUnresolved()
        }
}
```

  `KSP/symbol/FindSuperClass.kt`:
```kotlin
package io.github.nakulov.strata.dagger.ksp.symbol

import com.google.devtools.ksp.getAllSuperTypes
import com.google.devtools.ksp.symbol.KSClassDeclaration

// Базовый класс или интерфейс с полным именем name на любом уровне. null — класс от него не наследует.
internal fun KSClassDeclaration.findSuperClass(name: String): KSClassDeclaration? {
    return getAllSuperTypes().map { type -> type.declaration }
        .filterIsInstance<KSClassDeclaration>()
        .firstOrNull { declaration ->
            val qualifiedName = declaration.qualifiedName
            qualifiedName?.asString() == name
        }
}
```

  `KSP/symbol/HasAnnotation.kt`:
```kotlin
package io.github.nakulov.strata.dagger.ksp.symbol

import com.google.devtools.ksp.symbol.KSAnnotated

// name — полное имя аннотации.
internal fun KSAnnotated.hasAnnotation(name: String): Boolean {
    return annotations.map { annotation -> annotation.annotationType }
        .map { reference -> reference.resolve() }
        .map { type -> type.declaration }
        .any { declaration ->
            val qualifiedName = declaration.qualifiedName
            qualifiedName?.asString() == name
        }
}
```

  `KSP/symbol/StrataTypes.kt`:
```kotlin
package io.github.nakulov.strata.dagger.ksp.symbol

// Полные имена классов Strata, которые нужны нескольким пакетам процессора.
internal object StrataTypes {

    const val VIEW_MODEL = "io.github.nakulov.strata.screen.viewmodel.StrataViewModel"
    const val SCREEN_SCOPE = "io.github.nakulov.strata.dagger.scope.ScreenScope"
}
```

  `KSP/code/StrataNames.kt`:
```diff
 import com.squareup.kotlinpoet.MemberName
+import io.github.nakulov.strata.dagger.ksp.symbol.StrataTypes
@@
-    val screenScope = ClassName(DAGGER_SCOPE, "ScreenScope")
+    val screenScope = ClassName.bestGuess(StrataTypes.SCREEN_SCOPE)
```

  `KSP/entry/PartTypes.kt`:
```kotlin
package io.github.nakulov.strata.dagger.ksp.entry

import com.google.devtools.ksp.symbol.KSType

// Типы, которыми View и ViewModel связаны друг с другом: у одного экрана они совпадают.
internal data class PartTypes(
    val state: KSType,
    val event: KSType,
    val actions: KSType,
)
```

  `KSP/entry/ScreenTypes.kt`:
```kotlin
package io.github.nakulov.strata.dagger.ksp.entry

import com.google.devtools.ksp.symbol.KSType

// Типы, с которыми View и ViewModel экрана наследуют базовые классы Strata.
internal data class ScreenTypes(
    val view: PartTypes,
    val viewModel: PartTypes,
    val router: KSType,
)
```

  `KSP/entry/ScreenTypesReader.kt`:
```kotlin
package io.github.nakulov.strata.dagger.ksp.entry

import com.google.devtools.ksp.getDeclaredFunctions
import com.google.devtools.ksp.getDeclaredProperties
import com.google.devtools.ksp.symbol.KSClassDeclaration
import com.google.devtools.ksp.symbol.KSType
import io.github.nakulov.strata.dagger.ksp.symbol.StrataTypes
import io.github.nakulov.strata.dagger.ksp.symbol.findSuperClass
import io.github.nakulov.strata.dagger.ksp.symbol.isUnresolved

private const val VIEW = "io.github.nakulov.strata.screen.view.StrataView"

// Типы известны только базовым классам Strata: это параметры их функций и типы свойств, увиденные из класса экрана.
// Так параметры типа промежуточных базовых классов подставляет сам KSP. Ищутся члены самого базового класса: у класса
// экрана могут быть свои с тем же именем.
internal class ScreenTypesReader {

    // null — базовый класс или один из типов ещё не найден.
    fun read(view: KSType, viewModel: KSType): ScreenTypes? {
        val viewBase = findBase(view, VIEW)
        val viewModelBase = findBase(viewModel, StrataTypes.VIEW_MODEL)
        if (viewBase == null || viewModelBase == null) return null
        val types = ScreenTypes(
            view = readView(view, viewBase),
            viewModel = readViewModel(viewModel, viewModelBase),
            router = readParameters(
                viewModel,
                viewModelBase,
                name = "connect",
            ).first(),
        )
        return types.takeIf { found -> isResolved(found) }
    }

    private fun readView(view: KSType, base: KSClassDeclaration): PartTypes {
        val content = readParameters(
            view,
            base,
            name = "Content",
        )
        val event = readParameters(
            view,
            base,
            name = "onEvent",
        )
        return PartTypes(
            state = content.first(),
            event = event.first(),
            actions = content.last(),
        )
    }

    // viewState и events — потоки: нужный тип — их параметр.
    private fun readViewModel(viewModel: KSType, base: KSClassDeclaration): PartTypes {
        val viewState = readProperty(
            viewModel,
            base,
            name = "viewState",
        )
        val events = readProperty(
            viewModel,
            base,
            name = "events",
        )
        return PartTypes(
            state = readArgument(viewState),
            event = readArgument(events),
            actions = readProperty(
                viewModel,
                base,
                name = "actions",
            ),
        )
    }

    private fun findBase(part: KSType, name: String): KSClassDeclaration? {
        return (part.declaration as KSClassDeclaration).findSuperClass(name)
    }

    private fun readParameters(
        part: KSType,
        base: KSClassDeclaration,
        name: String,
    ): List<KSType> {
        return base.getDeclaredFunctions()
            .first { function ->
                val simpleName = function.simpleName
                simpleName.asString() == name
            }
            .asMemberOf(part)
            .parameterTypes
            .map { type -> requireNotNull(type) }
    }

    private fun readProperty(
        part: KSType,
        base: KSClassDeclaration,
        name: String,
    ): KSType {
        return base.getDeclaredProperties()
            .first { property ->
                val simpleName = property.simpleName
                simpleName.asString() == name
            }
            .asMemberOf(part)
    }

    private fun readArgument(type: KSType): KSType {
        val argument = type.arguments
            .first()
        return requireNotNull(argument.type).resolve()
    }

    private fun isResolved(types: ScreenTypes): Boolean {
        val partTypes = listOf(types.view, types.viewModel).flatMap { part ->
            listOf(
                part.state,
                part.event,
                part.actions,
            )
        }
        return (partTypes + types.router).none { type -> type.isUnresolved() }
    }
}
```

  `KSP/entry/EntryMistakes.kt`:
```kotlin
package io.github.nakulov.strata.dagger.ksp.entry

import com.google.devtools.ksp.isPrivate
import com.google.devtools.ksp.symbol.KSPropertyDeclaration
import com.google.devtools.ksp.symbol.KSType
import com.squareup.kotlinpoet.ksp.toTypeName
import io.github.nakulov.strata.dagger.ksp.symbol.StrataTypes
import io.github.nakulov.strata.dagger.ksp.symbol.hasAnnotation

private const val PRIVATE_ENTRY = "Объявление экрана не может быть private: сделай его internal"

// Находит ошибки объявления, все типы которого известны.
internal class EntryMistakes {

    fun find(
        property: KSPropertyDeclaration,
        view: KSType,
        viewModel: KSType,
        types: ScreenTypes,
    ): List<String> {
        val differences = findDifferences(types.view, types.viewModel)
        val viewName = getSimpleName(view)
        val viewClass = view.declaration
        return listOfNotNull(
            PRIVATE_ENTRY.takeIf { _ -> property.isPrivate() },
            "$viewName не подходит к ${getSimpleName(viewModel)}: ${differences.joinToString()}"
                .takeIf { _ -> differences.isNotEmpty() },
            "Убери @ScreenScope с $viewName: View переживёт поворот и останется со старыми данными"
                .takeIf { _ -> viewClass.hasAnnotation(StrataTypes.SCREEN_SCOPE) },
        )
    }

    private fun findDifferences(view: PartTypes, viewModel: PartTypes): List<String> {
        return listOfNotNull(
            findDifference(
                name = "состояния",
                view.state,
                viewModel.state,
            ),
            findDifference(
                name = "события",
                view.event,
                viewModel.event,
            ),
            findDifference(
                name = "действия",
                view.actions,
                viewModel.actions,
            ),
        )
    }

    private fun findDifference(
        name: String,
        view: KSType,
        viewModel: KSType,
    ): String? {
        // Сравнение в обе стороны, а не ==: тип через typealias — тот же тип.
        if (view.isAssignableFrom(viewModel) && viewModel.isAssignableFrom(view)) return null
        val viewName = getSimpleName(view)
        val viewModelName = getSimpleName(viewModel)
        // Короткие имена совпали — разница в пакете или в параметре типа, её видно только в полном имени.
        return if (viewName == viewModelName) {
            "разные $name — ${view.toTypeName()} и ${viewModel.toTypeName()}"
        } else {
            "разные $name — $viewName и $viewModelName"
        }
    }

    private fun getSimpleName(type: KSType): String {
        return type.declaration
            .simpleName
            .asString()
    }
}
```

  `KSP/entry/EntryReading.kt`:
```diff
-    // Аннотация стоит не на объявлении экрана.
-    data object NotScreenEntry : EntryReading
+    // В объявлении ошибки: messages — все сразу, чтобы не исправлять их по одной за сборку.
+    data class Rejected(
+        val messages: List<String>,
+    ) : EntryReading
 }
```

  `KSP/entry/ScreenEntryReader.kt` — целиком:
```kotlin
package io.github.nakulov.strata.dagger.ksp.entry

import com.google.devtools.ksp.symbol.KSClassDeclaration
import com.google.devtools.ksp.symbol.KSPropertyDeclaration
import com.google.devtools.ksp.symbol.KSType
import com.squareup.kotlinpoet.MemberName
import com.squareup.kotlinpoet.UNIT
import com.squareup.kotlinpoet.ksp.toClassName
import com.squareup.kotlinpoet.ksp.toTypeName
import io.github.nakulov.strata.dagger.ksp.symbol.expandAlias
import io.github.nakulov.strata.dagger.ksp.symbol.findSuperClass
import io.github.nakulov.strata.dagger.ksp.symbol.isUnresolved

private const val SCREEN_DECLARATION = "io.github.nakulov.strata.dagger.entry.ScreenDeclaration"
private const val RESULT_ROUTE = "io.github.nakulov.strata.navigation.ResultRoute"
private const val NOT_SCREEN_ENTRY = "@ScreenEntry ставится на свойство верхнего уровня со значением screenEntry<…>(…)"

// Читает объявление `screenEntry<Route, Params, View, ViewModel>(…)` в модель.
internal class ScreenEntryReader {

    private val typesReader = ScreenTypesReader()
    private val mistakes = EntryMistakes()

    fun read(property: KSPropertyDeclaration): EntryReading {
        val declaration = property.type
            .resolve()
        if (declaration.isUnresolved()) return EntryReading.Unresolved
        if (!isScreenEntry(property, declaration)) return EntryReading.Rejected(messages = listOf(NOT_SCREEN_ENTRY))
        // Порядок — как в ScreenDeclaration: маршрут, данные, View, ViewModel.
        val arguments = declaration.arguments
            .map { argument -> requireNotNull(argument.type).resolve() }
        val view = arguments[2].expandAlias()
        val viewModel = arguments.last()
            .expandAlias()
        val types = typesReader.read(view, viewModel) ?: return EntryReading.Unresolved
        val messages = mistakes.find(
            property = property,
            view = view,
            viewModel = viewModel,
            types = types,
        )
        return if (messages.isEmpty()) {
            val entry = createModel(
                property,
                arguments,
                types.router,
            )
            EntryReading.Ready(entry = entry)
        } else {
            EntryReading.Rejected(messages = messages)
        }
    }

    private fun createModel(
        property: KSPropertyDeclaration,
        arguments: List<KSType>,
        router: KSType,
    ): ScreenEntryModel {
        val route = arguments.first()
            .expandAlias()
        return ScreenEntryModel(
            property = createPropertyName(property),
            route = route.toTypeName(),
            isResultRoute = (route.declaration as KSClassDeclaration).findSuperClass(RESULT_ROUTE) != null,
            view = arguments[2].toTypeName(),
            viewModel = arguments.last()
                .expandAlias()
                .toClassName(),
            router = router.toTypeName(),
            params = arguments[1].toTypeName()
                .takeIf { type -> type != UNIT },
        )
    }

    private fun createPropertyName(property: KSPropertyDeclaration): MemberName {
        val packageName = property.packageName
        val simpleName = property.simpleName
        return MemberName(packageName.asString(), simpleName.asString())
    }

    private fun isScreenEntry(property: KSPropertyDeclaration, type: KSType): Boolean {
        val name = type.declaration
            .qualifiedName
        return property.parentDeclaration == null && name?.asString() == SCREEN_DECLARATION
    }
}
```

  `KSP/ScreenEntryProcessor.kt`:
```diff
 private const val STRATA_APP = "io.github.nakulov.strata.dagger.app.StrataApp"
-private const val NOT_SCREEN_ENTRY = "@ScreenEntry ставится на свойство верхнего уровня со значением screenEntry<…>(…)"
 private const val UNRESOLVED_ENTRY = "Тип в объявлении экрана не найден, поэтому StrataAppModule не создан"
@@
             is EntryReading.Ready -> generate(property, reading.entry)
-            is EntryReading.NotScreenEntry -> logger.error(NOT_SCREEN_ENTRY, property)
+            is EntryReading.Rejected -> reading.messages.forEach { message -> logger.error(message, property) }
             is EntryReading.Unresolved -> Unit
```

- [x] 4. Запустить `./gradlew :strata-dagger-ksp:test --tests '*EntryMistakesSpec*'` — `BUILD SUCCESSFUL`
- [x] 5. Запустить `./gradlew :strata-dagger-ksp:check` — `BUILD SUCCESSFUL`
- [x] 6. Коммит — тест и код вместе: «Ошибка в объявлении экрана видна на его строке»

### Задача 2: Таблица ошибок в README
- Изменить: `strata-dagger/README.md:146,155` — раздел «Ошибки сборки» и абзац о `@ScreenScope`

- [x] 1. Тест: не применим — текст без логики
- [x] 2. Раздел — перед «Сколько живут части экрана», после примера `SearchTestComponent`:
```markdown
## Ошибки сборки

Ошибку в объявлении сборка показывает на строке объявления, ошибку приложения — на компоненте с `@StrataApp`:

| Ошибка                                              | Что исправить                                                         |
|-----------------------------------------------------|-----------------------------------------------------------------------|
| `@ScreenEntry ставится на свойство верхнего уровня` | вынеси объявление из класса; его значение — `screenEntry<…>(…)`       |
| `Объявление экрана не может быть private`           | сделай его `internal`: его читает созданный код                       |
| `SearchView не подходит к SearchViewModel`          | укажи View и ViewModel одни и те же состояние, события и действия     |
| `Убери @ScreenScope с SearchView`                   | убери аннотацию: View создаётся заново при каждом повороте            |
| `Тип в объявлении экрана не найден`                 | исправь ошибку компилятора в этом объявлении                          |
| `@StrataApp — только в модуле приложения`           | подключи приложению плагин `io.github.nakulov.strata.dagger.app`      |
| `StrataAppModule в этом пакете уже есть`            | перенеси второй компонент с `@StrataApp` в другой пакет               |

Рядом может быть сообщение Dagger о том, что `StrataAppModule` не найден. Это следствие: сначала исправь ошибку Strata.

```
- [x] 3. Последний абзац файла:
```diff
-`@ScreenScope` — один объект на весь экран, например общий для двух фич. На View и Router его не ставь. С Router сборка
-упадёт, а с View пройдёт, но View переживёт поворот и останется со старыми данными.
+`@ScreenScope` — один объект на весь экран, например общий для двух фич. На View и Router его не ставь: сборка упадёт.
```
- [x] 4. Коммит: «README перечисляет ошибки сборки экранов»

### Приёмка
- [x] Запустить `./gradlew :strata-dagger-ksp:check` — `BUILD SUCCESSFUL`
- [x] Запустить `./gradlew :sample:dagger:app-desktop:check :sample:dagger:app-android:assembleDebug` — `BUILD SUCCESSFUL`, магазин без правок
- [x] Что даёт этот PR — проверено: `private`, чужая View и `@ScreenScope` на View — ошибка на строке объявления
- [x] Крайние случаи обработаны: две ошибки сразу, `typealias`, тип от чужого процессора, базовые классы из другого модуля

## PR 2: Повтор маршрута в одном модуле останавливает сборку
**Объём:** `strata-dagger-ksp` — пакет `route` и спека; `strata-dagger/README.md` — строка таблицы; ≈ 10 файлов

### Задача 3: Повтор маршрута в модуле
- Создать: `KSP/route/RouteEntry.kt`, `DuplicateRoute.kt`, `FindDuplicateRoutes.kt`, `OwnRoutes.kt` — поиск повторов
- Изменить: `KSP/entry/ScreenEntryModel.kt:11`, `KSP/entry/ScreenEntryReader.kt`, `KSP/ScreenEntryProcessor.kt`
- Создать: `KSPT/route/OwnRoutesSpec.kt`, `OwnRoutesSpecData.kt` — повторы в модуле
- Изменить: `strata-dagger/README.md` — строка таблицы

- [x] 1. Падающий тест: два и три объявления, объявление с поздним типом, повтор рядом с другой ошибкой, одинаковые короткие имена

  `KSPT/route/OwnRoutesSpec.kt`:
```kotlin
package io.github.nakulov.strata.dagger.ksp.route

import io.github.nakulov.kotestkit.case
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.kotestkit.withGivens
import io.github.nakulov.strata.dagger.ksp.SCREEN_CODE
import io.github.nakulov.strata.dagger.ksp.fixture.compileEntry
import io.github.nakulov.strata.dagger.ksp.makeCompiled
import io.kotest.core.spec.style.BehaviorSpec

class OwnRoutesSpec : BehaviorSpec({
    withGivens(
        nameFn = { case -> "объявления модуля: ${case.arg1}" },
        case(
            arg1 = "маршрут объявлен дважды",
            arg2 = makeTwiceEntries(),
            arg3 = makeTwiceError(),
        ),
        case(
            arg1 = "маршрут объявлен трижды",
            arg2 = makeThriceEntries(),
            arg3 = makeThriceError(),
        ),
        case(
            arg1 = "тип второго объявления создаёт другой процессор",
            arg2 = makeLateEntries(),
            arg3 = makeLateError(),
        ),
        // Ошибка одного объявления не прячет повтор маршрута у других.
        case(
            arg1 = "маршрут объявлен дважды, рядом private",
            arg2 = makePrivateNearbyEntries(),
            arg3 = makePrivateNearbyError(),
        ),
        case(
            arg1 = "маршруты с одним именем в разных пакетах",
            arg2 = makeSameNameEntries(),
            arg3 = makeCompiled(),
        ),
    ) { _, entries, expected ->
        shouldReturnTest(expected) { compileEntry(SCREEN_CODE, entries).outcome }
    }
})
```

  `KSPT/route/OwnRoutesSpecData.kt`:
```kotlin
package io.github.nakulov.strata.dagger.ksp.route

import io.github.nakulov.strata.dagger.ksp.COMPILATION_ERROR

fun makeTwiceEntries(): String {
    return makeEntries(
        code = """@ScreenEntry internal val searchEntry = screenEntry<SearchRoute, SearchView, SearchViewModel>()
        @ScreenEntry internal val promoEntry = screenEntry<SearchRoute, SearchView, SearchViewModel>()
        """,
    )
}

fun makeTwiceError(): List<String> {
    return listOf(
        COMPILATION_ERROR,
        "Source1.kt:12: Маршрут search.SearchRoute объявлен дважды: search.searchEntry и search.promoEntry. " +
            "Оставь одно объявление",
    )
}

fun makeThriceEntries(): String {
    return makeEntries(
        code = """@ScreenEntry internal val searchEntry = screenEntry<SearchRoute, SearchView, SearchViewModel>()
        @ScreenEntry internal val promoEntry = screenEntry<SearchRoute, SearchView, SearchViewModel>()
        @ScreenEntry internal val saleEntry = screenEntry<SearchRoute, SearchView, SearchViewModel>()
        """,
    )
}

fun makeThriceError(): List<String> {
    return listOf(
        COMPILATION_ERROR,
        "Source1.kt:12: Маршрут search.SearchRoute объявлен несколько раз: search.searchEntry, search.promoEntry, " +
            "search.saleEntry. Оставь одно объявление",
    )
}

// lateEntry читается вторым, хотя в файле стоит первым: до этого нет GeneratedRouter.
fun makeLateEntries(): String {
    return makeEntries(
        code = """@ScreenEntry internal val lateEntry = screenEntry<SearchRoute, SearchView, LateViewModel>()
        @ScreenEntry internal val searchEntry = screenEntry<SearchRoute, SearchView, SearchViewModel>()

        class LateViewModel @Inject constructor() :
            StrataViewModel<SearchViewState, NoEvents, NoActions, GeneratedRouter>(
                features = emptyList(),
                eventClass = NoEvents::class,
            ) {
            override val viewState: StateFlow<SearchViewState> = MutableStateFlow(SearchViewState())
            override val actions: NoActions = NoActions
        }
        """,
    )
}

fun makeLateError(): List<String> {
    return listOf(
        COMPILATION_ERROR,
        "Source1.kt:11: Маршрут search.SearchRoute объявлен дважды: search.searchEntry и search.lateEntry. " +
            "Оставь одно объявление",
    )
}

fun makePrivateNearbyEntries(): String {
    return makeEntries(
        code = """@ScreenEntry internal val searchEntry = screenEntry<SearchRoute, SearchView, SearchViewModel>()
        @ScreenEntry internal val promoEntry = screenEntry<SearchRoute, SearchView, SearchViewModel>()
        @ScreenEntry private val itemEntry = screenEntry<ItemRoute, SearchView, SearchViewModel>()

        object ItemRoute : Route
        """,
    )
}

fun makePrivateNearbyError(): List<String> {
    return listOf(
        COMPILATION_ERROR,
        "Source1.kt:13: Объявление экрана не может быть private: сделай его internal",
        "Source1.kt:12: Маршрут search.SearchRoute объявлен дважды: search.searchEntry и search.promoEntry. " +
            "Оставь одно объявление",
    )
}

// Вложенный SearchRoute: короткое имя то же, а класс другой.
fun makeSameNameEntries(): String {
    return makeEntries(
        code = """@ScreenEntry internal val searchEntry = screenEntry<SearchRoute, SearchView, SearchViewModel>()
        @ScreenEntry internal val promoEntry = screenEntry<Promo.SearchRoute, SearchView, SearchViewModel>()

        object Promo { object SearchRoute : Route }
        """,
    )
}

// Без компонента приложения: повтор показывает сам модуль.
private fun makeEntries(code: String): String {
    return """
        package search

        import io.github.nakulov.strata.dagger.entry.*
        import io.github.nakulov.strata.navigation.Route
        import io.github.nakulov.strata.screen.news.NoEvents
        import io.github.nakulov.strata.screen.view.NoActions
        import io.github.nakulov.strata.screen.viewmodel.StrataViewModel
        import javax.inject.Inject
        import kotlinx.coroutines.flow.*

        $code
    """
}
```

- [x] 2. Запустить `./gradlew :strata-dagger-ksp:test --tests '*OwnRoutesSpec*'` — падает: 4 случая. У повторов — `expected:<["COMPILATION_ERROR", "Source1.kt:12: Маршрут search.SearchRoute объявлен дважды: …"]> but was:<["OK"]>`; рядом с `private` — `Missing elements from index 2`

- [x] 3. Минимальный код: маршрут в модели, поиск повторов, показ в конце

  `KSP/route/RouteEntry.kt`:
```kotlin
package io.github.nakulov.strata.dagger.ksp.route

import com.squareup.kotlinpoet.ClassName

// Какой маршрут объявлен и где: entry — полное имя объявления, например `search.searchEntry`.
internal data class RouteEntry(
    val route: ClassName,
    val entry: String,
)
```

  `KSP/route/DuplicateRoute.kt`:
```kotlin
package io.github.nakulov.strata.dagger.ksp.route

// Маршрут, который объявлен больше одного раза: entries — все его объявления.
internal data class DuplicateRoute(
    val route: String,
    val entries: List<String>,
) {

    val message: String
        get() {
            val places = if (entries.size == 2) {
                "дважды: ${entries.joinToString(separator = " и ")}"
            } else {
                "несколько раз: ${entries.joinToString()}"
            }
            return "Маршрут $route объявлен $places. Оставь одно объявление"
        }
}
```

  `KSP/route/FindDuplicateRoutes.kt`:
```kotlin
package io.github.nakulov.strata.dagger.ksp.route

// Маршруты сравниваются по полному имени: классы с одним коротким именем в разных пакетах — разные маршруты.
internal fun findDuplicateRoutes(entries: List<RouteEntry>): List<DuplicateRoute> {
    return entries.groupBy { entry ->
        val route = entry.route
        route.canonicalName
    }
        .filterValues { sameRoute -> sameRoute.size > 1 }
        .map { (route, sameRoute) ->
            DuplicateRoute(route = route, entries = sameRoute.map { entry -> entry.entry })
        }
}
```

  `KSP/route/OwnRoutes.kt`:
```kotlin
package io.github.nakulov.strata.dagger.ksp.route

import com.google.devtools.ksp.KspExperimental
import com.google.devtools.ksp.processing.KSPLogger
import com.google.devtools.ksp.processing.Resolver
import com.google.devtools.ksp.symbol.KSPropertyDeclaration

// Маршруты, объявленные в самом модуле: их повтор показывает модуль, не дожидаясь сборки приложения.
internal class OwnRoutes(
    private val logger: KSPLogger,
) {

    private val routes = mutableListOf<RouteEntry>()
    private var duplicates = emptyMap<DuplicateRoute, KSPropertyDeclaration?>()

    fun add(route: RouteEntry) {
        routes += route
    }

    // Вызывается в конце каждого прохода: объявление из прошлого прохода KSP показать уже не может и падает.
    // Ошибка — на втором объявлении: первое появилось раньше и, скорее всего, верное.
    @OptIn(KspExperimental::class)
    fun updateDuplicates(resolver: Resolver) {
        duplicates = findDuplicateRoutes(routes).associateWith { duplicate ->
            val name = resolver.getKSNameFromString(duplicate.entries[1])
            resolver.getPropertyDeclarationByName(name, includeTopLevel = true)
        }
    }

    fun reportDuplicates() {
        duplicates.forEach { (duplicate, property) -> logger.error(duplicate.message, property) }
    }
}
```

  `KSP/entry/ScreenEntryModel.kt`:
```diff
 import com.squareup.kotlinpoet.TypeName
+import io.github.nakulov.strata.dagger.ksp.route.RouteEntry
@@
     val isResultRoute: Boolean,
+    // Тот же маршрут для поиска повторов: класс без параметров типа.
+    val routeEntry: RouteEntry,
     val view: TypeName,
```

  `KSP/entry/ScreenEntryReader.kt`:
```diff
 import com.squareup.kotlinpoet.ksp.toTypeName
+import io.github.nakulov.strata.dagger.ksp.route.RouteEntry
 import io.github.nakulov.strata.dagger.ksp.symbol.expandAlias
@@
             .expandAlias()
+        val name = createPropertyName(property)
         return ScreenEntryModel(
-            property = createPropertyName(property),
+            property = name,
             route = route.toTypeName(),
             isResultRoute = (route.declaration as KSClassDeclaration).findSuperClass(RESULT_ROUTE) != null,
+            routeEntry = RouteEntry(route = route.toClassName(), entry = name.canonicalName),
             view = arguments[2].toTypeName(),
```

  `KSP/ScreenEntryProcessor.kt`:
```diff
 import io.github.nakulov.strata.dagger.ksp.entry.ScreenEntryReader
+import io.github.nakulov.strata.dagger.ksp.route.OwnRoutes
@@
+    private val ownRoutes = OwnRoutes(logger)
     private val ownModules = mutableSetOf<ClassName>()
@@
         readings.forEach { (property, reading) -> applyReading(property, reading) }
+        ownRoutes.updateDuplicates(resolver)
@@
     override fun finish() {
+        ownRoutes.reportDuplicates()
         blockingEntries.forEach { property -> logger.error(UNRESOLVED_ENTRY, property) }
     }
 
+    // Вместо finish, когда ошибка уже есть: остальные ошибки модуля показываем за ту же сборку.
+    override fun onError() {
+        ownRoutes.reportDuplicates()
+    }
+
     private fun applyReading(property: KSPropertyDeclaration, reading: EntryReading) {
@@
         ownModules += names.module
+        ownRoutes.add(entry.routeEntry)
     }
```

- [x] 4. README, раздел «Ошибки сборки» — строка таблицы после «Убери @ScreenScope…»:
```markdown
| `Маршрут search.SearchRoute объявлен дважды`        | оставь одно объявление: все они названы в тексте ошибки               |
```
- [x] 5. Запустить `./gradlew :strata-dagger-ksp:test --tests '*OwnRoutesSpec*'` — `BUILD SUCCESSFUL`
- [x] 6. Запустить `./gradlew :strata-dagger-ksp:check` — `BUILD SUCCESSFUL`
- [x] 7. Коммит — тест и код вместе: «Маршрут, объявленный в модуле дважды, останавливает сборку»

### Приёмка
- [x] Запустить `./gradlew :strata-dagger-ksp:check` — `BUILD SUCCESSFUL`
- [x] Что даёт этот PR — проверено: второе объявление маршрута — ошибка на его строке
- [x] Крайние случаи обработаны: три объявления, объявление из позднего прохода, другая ошибка рядом, одинаковые короткие имена

## PR 3: Повтор маршрута в разных модулях останавливает сборку приложения
**Объём:** `strata-dagger` — поля указателя и снимок ABI; `strata-dagger-ksp` — указатели, приложение и спеки; README — абзац; ≈ 16 файлов

### Задача 4: Повтор маршрута между модулями
- Изменить: `strata-dagger/src/commonMain/kotlin/io/github/nakulov/strata/dagger/index/ModuleIndex.kt:11,18` — поля и KDoc
- Изменить: `strata-dagger/api/android/strata-dagger.api`, `strata-dagger/api/desktop/strata-dagger.api` — порождённые
- Создать: `KSP/index/IndexedScreen.kt` — экран из указателя
- Изменить: `KSP/index/IndexReader.kt`, `KSP/code/IndexFile.kt:13`, `KSP/app/AppGenerator.kt:32`, `KSP/ScreenEntryProcessor.kt`
- Изменить: `KSPT/app/AppGeneratorSpec.kt:72`, `AppGeneratorSpecData.kt`, `KSPT/ScreenEntryProcessorSpecData.kt:239`, `KSPT/route/OwnRoutesSpec.kt`, `OwnRoutesSpecData.kt`
- Изменить: `KSPT/fixture/CompiledEntry.kt`, `CompileEntry.kt` — приложение видит модули модуля
- Изменить: `strata-dagger/README.md` — где показана ошибка

- [x] 1. Падающий тест: повтор в двух модулях, в модуле и приложении, в трёх местах, внутри приложения; новый вид указателя

  `KSPT/fixture/CompiledEntry.kt`:
```diff
-// outcome — код выхода и за ним ошибки без пути папки: сбой без сообщения не спутать с успехом.
+// outcome — код выхода и за ним ошибки без пути папки: сбой без сообщения не спутать с успехом. classpath — классы
+// самого модуля и всех, что он подключил: так их видит следующий.
 internal class CompiledEntry(
     val outcome: List<String>,
     val files: Map<String, String>,
-    val classesDir: File,
+    val classpath: List<File>,
 )
```

  `KSPT/fixture/CompileEntry.kt`:
```diff
         listOf(app),
-        listOf(library.classesDir),
+        library.classpath,
         options,
@@
         files,
-        classesDir = result.outputDirectory,
+        classpath = classpath + result.outputDirectory,
     )
```

  `KSPT/app/AppGeneratorSpec.kt` — перед случаем «плагин .app не подключён»:
```diff
+        case(
+            arg1 = "маршрут объявлен в двух подключённых модулях",
+            arg2 = compileApp(library, PROMO_CODE),
+            arg3 = BARE_APP_CODE,
+            arg4 = emptyMap(),
+            arg5 = makeModulesRepeat(),
+        ),
+        case(
+            arg1 = "маршрут объявлен в модуле и в приложении",
+            arg2 = library,
+            arg3 = makeRepeatedRouteApp(),
+            arg4 = emptyMap(),
+            arg5 = makeRepeatedRoute(),
+        ),
+        case(
+            arg1 = "маршрут объявлен в двух подключённых модулях и в приложении",
+            arg2 = compileApp(library, PROMO_CODE),
+            arg3 = makeRepeatedRouteApp(),
+            arg4 = emptyMap(),
+            arg5 = makeThreeRepeats(),
+        ),
+        // Повтор внутри приложения — одна ошибка на объявлении, без второй на компоненте.
+        case(
+            arg1 = "маршрут объявлен дважды в самом приложении",
+            arg2 = library,
+            arg3 = makeOwnRepeatApp(),
+            arg4 = emptyMap(),
+            arg5 = makeOwnRepeat(),
+        ),
         case(
             arg1 = "плагин .app не подключён",
```

  `KSPT/app/AppGeneratorSpecData.kt` — после `LIBRARY_CODE`:
```kotlin
const val PROMO_CODE = """
package promo

import io.github.nakulov.strata.dagger.entry.*
import search.*

@ScreenEntry internal val promoEntry = screenEntry<SearchRoute, SearchView, SearchViewModel>()
"""
```
  там же, перед `makeAppPluginMissing`:
```kotlin
fun makeModulesRepeat(): List<String> {
    return listOf(
        COMPILATION_ERROR,
        "Source0.kt:8: Маршрут search.SearchRoute объявлен дважды: promo.promoEntry и search.searchEntry. " +
            "Оставь одно объявление",
    )
}

fun makeRepeatedRouteApp(): String {
    return makeBareEntryApp(
        code = "@ScreenEntry internal val homeEntry = screenEntry<SearchRoute, SearchView, SearchViewModel>()",
    )
}

fun makeRepeatedRoute(): List<String> {
    return listOf(
        COMPILATION_ERROR,
        "Source0.kt:11: Маршрут search.SearchRoute объявлен дважды: app.homeEntry и search.searchEntry. " +
            "Оставь одно объявление",
    )
}

fun makeThreeRepeats(): List<String> {
    return listOf(
        COMPILATION_ERROR,
        "Source0.kt:11: Маршрут search.SearchRoute объявлен несколько раз: app.homeEntry, promo.promoEntry, " +
            "search.searchEntry. Оставь одно объявление",
    )
}

fun makeOwnRepeatApp(): String {
    return makeBareEntryApp(
        code = """object HistoryRoute : Route
        @ScreenEntry internal val historyEntry = screenEntry<HistoryRoute, SearchView, SearchViewModel>()
        @ScreenEntry internal val recentEntry = screenEntry<HistoryRoute, SearchView, SearchViewModel>()
        """,
    )
}

fun makeOwnRepeat(): List<String> {
    return listOf(
        COMPILATION_ERROR,
        "Source0.kt:15: Маршрут app.HistoryRoute объявлен дважды: app.historyEntry и app.recentEntry. " +
            "Оставь одно объявление",
    )
}
```
  там же, перед `private fun makeAppCode`:
```kotlin
// Без StrataAppModule в modules, как BARE_APP_CODE: к ошибке маршрута не добавляются ошибки Dagger.
private fun makeBareEntryApp(code: String): String {
    return """
        package app

        import dagger.Component
        import io.github.nakulov.strata.dagger.app.StrataApp
        import io.github.nakulov.strata.dagger.entry.*
        import io.github.nakulov.strata.navigation.Route
        import search.*

        @StrataApp
        @Component
        interface AppComponent

        $code
    """
}
```

  `KSPT/ScreenEntryProcessorSpecData.kt`, `INDEX_CODE`:
```diff
 import search.SearchEntryModule
+import search.SearchRoute
 
-@ModuleIndex(module = SearchEntryModule::class)
+@ModuleIndex(
+  module = SearchEntryModule::class,
+  route = SearchRoute::class,
+  entry = "search.searchEntry",
+)
 public object search_SearchEntryModule
```

  `KSPT/route/OwnRoutesSpec.kt` — последний случай:
```diff
             arg2 = makeSameNameEntries(),
             arg3 = makeCompiled(),
         ),
+        case(
+            arg1 = "маршрут internal",
+            arg2 = makeInternalRouteEntry(),
+            arg3 = makeCompiled(),
+        ),
     ) { _, entries, expected ->
```

  `KSPT/route/OwnRoutesSpecData.kt` — перед `private fun makeEntries` с его комментарием:
```kotlin
// Указатель публичный, а маршрут — нет.
fun makeInternalRouteEntry(): String {
    return makeEntries(
        code = """@ScreenEntry internal val itemEntry = screenEntry<ItemRoute, SearchView, SearchViewModel>()

        internal object ItemRoute : Route
        """,
    )
}
```

- [x] 2. Запустить `./gradlew :strata-dagger-ksp:test` — падает: 4 случая. Три повтора между модулями — `expected:<["COMPILATION_ERROR", "Source0.kt:8: Маршрут search.SearchRoute объявлен дважды: …"]> but was:<["OK"]>`; указатель — `Contents did not match exactly`. Повтор внутри приложения и `internal`-маршрут уже зелёные

- [x] 3. Минимальный код: поля указателя, чтение экранов, проверка в приложении

  `strata-dagger/src/commonMain/kotlin/io/github/nakulov/strata/dagger/index/ModuleIndex.kt`:
```diff
- * приложению не нужно знать пакеты экранов.
+ * приложению не нужно знать пакеты экранов. По [route] приложение при сборке находит маршрут, который объявлен дважды.
  *
  * @property module модуль Dagger, который открывает экран
+ * @property route маршрут экрана
+ * @property entry полное имя свойства с `@ScreenEntry`, например `search.searchEntry`; его называет текст ошибки
  */
@@
     val module: KClass<*>,
+    val route: KClass<*>,
+    val entry: String,
 )
```

  `KSP/index/IndexedScreen.kt`:
```kotlin
package io.github.nakulov.strata.dagger.ksp.index

import com.squareup.kotlinpoet.ClassName
import io.github.nakulov.strata.dagger.ksp.route.RouteEntry

// Экран, каким его знает указатель: модуль Dagger и объявленный маршрут.
internal data class IndexedScreen(
    val module: ClassName,
    val route: RouteEntry,
)
```

  `KSP/index/IndexReader.kt`:
```diff
-import com.squareup.kotlinpoet.ClassName
 import com.squareup.kotlinpoet.ksp.toClassName
 import io.github.nakulov.strata.dagger.ksp.code.StrataNames
+import io.github.nakulov.strata.dagger.ksp.route.RouteEntry
 
-// Находит модули экранов по указателям подключённых модулей.
+// Находит экраны по указателям подключённых модулей.
@@
-    fun readModules(resolver: Resolver): List<ClassName> {
+    fun readScreens(resolver: Resolver): List<IndexedScreen> {
@@
-            .map { annotation -> readModule(annotation) }
+            .map { annotation -> readScreen(annotation) }
             .toList()
@@
-    private fun readModule(annotation: KSAnnotation): ClassName {
-        val module = annotation.arguments
-            .first()
-            .value as KSType
-        return module.toClassName()
+    // Порядок — как в ModuleIndex: модуль, маршрут, имя объявления.
+    private fun readScreen(annotation: KSAnnotation): IndexedScreen {
+        val (module, route, entry) = annotation.arguments
+            .map { argument -> argument.value }
+        return IndexedScreen(
+            module = (module as KSType).toClassName(),
+            route = RouteEntry(route = (route as KSType).toClassName(), entry = entry as String),
+        )
     }
```

  `KSP/code/IndexFile.kt`:
```diff
 import com.squareup.kotlinpoet.TypeSpec
+import io.github.nakulov.strata.dagger.ksp.route.RouteEntry
@@
-internal fun createIndexFile(module: ClassName): FileSpec {
+internal fun createIndexFile(module: ClassName, route: RouteEntry): FileSpec {
@@
         .addMember(format = "module = %T::class", module)
+        .addMember(format = "route = %T::class", route.route)
+        .addMember(format = "entry = %S", route.entry)
         .build()
```

  `KSP/app/AppGenerator.kt`:
```diff
 import io.github.nakulov.strata.dagger.ksp.index.IndexReader
+import io.github.nakulov.strata.dagger.ksp.index.IndexedScreen
+import io.github.nakulov.strata.dagger.ksp.route.findDuplicateRoutes
@@
-    // ownModules — экраны самого приложения: их указатели созданы в этой же сборке, и KSP показал бы их не сразу.
+    // ownScreens — экраны самого приложения: их указатели созданы в этой же сборке, и KSP показал бы их не сразу.
     fun generate(
         resolver: Resolver,
         apps: List<KSClassDeclaration>,
-        ownModules: Set<ClassName>,
+        ownScreens: Set<IndexedScreen>,
     ) {
         if (apps.isEmpty()) return
+        val connectedScreens = indexReader.readScreens(resolver) - ownScreens
+        val hasDuplicates = reportDuplicates(
+            apps.first(),
+            connectedScreens,
+            ownScreens,
+        )
         // Порядок — по имени: созданный код не зависит от порядка модулей в classpath.
-        val screenModules = (indexReader.readModules(resolver) + ownModules).distinct()
+        val screenModules = (connectedScreens + ownScreens).map { screen -> screen.module }
             .sorted()
@@
-                if (error == null) {
+                if (error != null) {
+                    logger.error(error, samePackage.last())
+                } else if (!hasDuplicates) {
                     generateApp(
                         samePackage.first(),
                         packageName,
                         screenModules,
                     )
-                } else {
-                    logger.error(error, samePackage.last())
                 }
             }
     }
 
+    // Исходников подключённых модулей здесь нет, поэтому ошибка — на компоненте. Компонентов несколько — на первом:
+    // причина одна.
+    private fun reportDuplicates(
+        app: KSClassDeclaration,
+        connectedScreens: List<IndexedScreen>,
+        ownScreens: Set<IndexedScreen>,
+    ): Boolean {
+        // Повтор внутри самого приложения уже показан на строке объявления.
+        val ownRoutes = ownScreens.map { screen -> screen.route }
+            .distinctBy { route -> route.route }
+        val routes = connectedScreens.map { screen -> screen.route } + ownRoutes
+        val duplicates = findDuplicateRoutes(routes.sortedBy { route -> route.entry })
+        duplicates.forEach { duplicate -> logger.error(duplicate.message, app) }
+        return duplicates.isNotEmpty()
+    }
+
     private fun findError(
```
  Импорт `ClassName` остаётся: он нужен `generateApp`.

  `KSP/ScreenEntryProcessor.kt`:
```diff
-import com.squareup.kotlinpoet.ClassName
 import com.squareup.kotlinpoet.ksp.writeTo
@@
 import io.github.nakulov.strata.dagger.ksp.entry.ScreenEntryReader
+import io.github.nakulov.strata.dagger.ksp.index.IndexedScreen
 import io.github.nakulov.strata.dagger.ksp.route.OwnRoutes
@@
-    private val ownModules = mutableSetOf<ClassName>()
+    private val ownScreens = mutableSetOf<IndexedScreen>()
@@
                 apps,
-                ownModules,
+                ownScreens,
             )
@@
-        createIndexFile(names.module).writeTo(codeGenerator, dependencies)
-        ownModules += names.module
+        createIndexFile(names.module, entry.routeEntry).writeTo(codeGenerator, dependencies)
+        ownScreens += IndexedScreen(module = names.module, route = entry.routeEntry)
         ownRoutes.add(entry.routeEntry)
```

- [x] 4. README, раздел «Ошибки сборки» — абзац сразу после таблицы:
```markdown
Маршрут, объявленный в двух модулях, видит только приложение: сборка модулей пройдёт, а ошибка появится на компоненте с
`@StrataApp`.

```
- [x] 5. Запустить `./gradlew :strata-dagger:updateKotlinAbi` — `BUILD SUCCESSFUL`; в обоих `strata-dagger.api` у `ModuleIndex` появились `entry ()Ljava/lang/String;` и `route ()Ljava/lang/Class;`. Отдельной командой: в одном вызове с `check` Gradle её не пускает
- [x] 6. Запустить `./gradlew :strata-dagger-ksp:check :strata-dagger:check` — `BUILD SUCCESSFUL`
- [x] 7. Коммит — тест, код и снимки ABI вместе: «Маршрут, объявленный в двух модулях, останавливает сборку приложения»

### Приёмка
- [x] Запустить `./gradlew :strata-dagger-ksp:check` — `BUILD SUCCESSFUL`
- [x] Запустить `./gradlew :strata-dagger:check` — `BUILD SUCCESSFUL`
- [x] Запустить `./gradlew :strata-dagger-gradle-test:check` — `BUILD SUCCESSFUL`
- [x] Что даёт этот PR — проверено: ошибка на компоненте называет оба объявления
- [x] Крайние случаи обработаны: три объявления, повтор внутри приложения без второго сообщения, `internal`-маршрут

## PR 4: У каждого экрана тестового проекта своя ViewModel
**Объём:** `strata-dagger-gradle-test/project` — фича в `shared`, ViewModel и объявления трёх модулей; ≈ 10 файлов и один удалённый

Общая `PlainViewModel` лежит в `shared`, а объявлена в других модулях. Проверка PR 5 сочла бы её забытой.

### Задача 5: ViewModel по модулям
- Создать: `PRJ/shared/src/commonMain/kotlin/user/shared/feature/plain/PlainFeature.kt`, `PlainActor.kt`, `model/PlainAction.kt`, `model/PlainState.kt` — пустая фича
- Создать: `PRJ/search/src/commonMain/kotlin/user/search/main/viewmodel/SearchViewModel.kt`, `PRJ/history/src/commonMain/kotlin/user/history/main/viewmodel/HistoryViewModel.kt`, `PRJ/profile/src/commonMain/kotlin/user/profile/main/viewmodel/ProfileViewModel.kt`
- Изменить: `PRJ/search/src/commonMain/kotlin/user/search/SearchEntry.kt`, `PRJ/history/src/commonMain/kotlin/user/history/HistoryEntry.kt`, `PRJ/profile/src/commonMain/kotlin/user/profile/ProfileEntry.kt`
- Удалить: `PRJ/shared/src/commonMain/kotlin/user/shared/PlainViewModel.kt`

- [x] 1. Тест: новый не нужен — поведение не меняется, прежние проверки держит `TK/UserProjectSpec.kt`: приложения собираются и видят те же экраны
- [x] 2. Минимальный код: фича, три ViewModel, три объявления

  `PRJ/shared/src/commonMain/kotlin/user/shared/feature/plain/model/PlainAction.kt`:
```kotlin
package user.shared.feature.plain.model

import io.github.nakulov.strata.core.action.Action

// Действий нет: экраны проекта пустые.
sealed interface PlainAction : Action
```

  `PRJ/shared/src/commonMain/kotlin/user/shared/feature/plain/model/PlainState.kt`:
```kotlin
package user.shared.feature.plain.model

data object PlainState
```

  `PRJ/shared/src/commonMain/kotlin/user/shared/feature/plain/PlainActor.kt`:
```kotlin
package user.shared.feature.plain

import io.github.nakulov.strata.core.actor.Actor
import user.shared.feature.plain.model.PlainAction
import user.shared.feature.plain.model.PlainState

// Обработчиков нет, потому что нет действий.
internal class PlainActor : Actor<PlainAction, PlainState, PlainAction>()
```

  `PRJ/shared/src/commonMain/kotlin/user/shared/feature/plain/PlainFeature.kt`:
```kotlin
package user.shared.feature.plain

import io.github.nakulov.strata.core.Feature
import io.github.nakulov.strata.screen.news.NoNavigation
import user.shared.feature.plain.model.PlainAction
import user.shared.feature.plain.model.PlainState
import javax.inject.Inject

// Пустая: тесты проверяют сборку графа, а не логику экрана.
class PlainFeature
@Inject constructor() :
    Feature<PlainAction, PlainState, PlainAction, NoNavigation>(
        initialState = PlainState,
        actor = PlainActor(),
        reducer = { state, _ -> state },
    )
```

  `PRJ/search/src/commonMain/kotlin/user/search/main/viewmodel/SearchViewModel.kt`:
```kotlin
package user.search.main.viewmodel

import io.github.nakulov.strata.screen.news.NoEvents
import io.github.nakulov.strata.screen.news.NoNavigationRouter
import io.github.nakulov.strata.screen.view.NoActions
import io.github.nakulov.strata.screen.viewmodel.StrataViewModel
import io.github.nakulov.strata.screen.viewmodel.viewStateOf
import kotlinx.coroutines.flow.StateFlow
import user.shared.PlainViewState
import user.shared.feature.plain.PlainFeature
import javax.inject.Inject

internal class SearchViewModel
@Inject constructor(
    feature: PlainFeature,
) : StrataViewModel<PlainViewState, NoEvents, NoActions, NoNavigationRouter>(
    features = listOf(feature),
    eventClass = NoEvents::class,
) {

    override val viewState: StateFlow<PlainViewState> = viewStateOf(feature) { _ -> PlainViewState() }
    override val actions: NoActions = NoActions
}
```

  `PRJ/history/src/commonMain/kotlin/user/history/main/viewmodel/HistoryViewModel.kt`:
```kotlin
package user.history.main.viewmodel

import io.github.nakulov.strata.screen.news.NoEvents
import io.github.nakulov.strata.screen.news.NoNavigationRouter
import io.github.nakulov.strata.screen.view.NoActions
import io.github.nakulov.strata.screen.viewmodel.StrataViewModel
import io.github.nakulov.strata.screen.viewmodel.viewStateOf
import kotlinx.coroutines.flow.StateFlow
import user.shared.PlainViewState
import user.shared.feature.plain.PlainFeature
import javax.inject.Inject

internal class HistoryViewModel
@Inject constructor(
    feature: PlainFeature,
) : StrataViewModel<PlainViewState, NoEvents, NoActions, NoNavigationRouter>(
    features = listOf(feature),
    eventClass = NoEvents::class,
) {

    override val viewState: StateFlow<PlainViewState> = viewStateOf(feature) { _ -> PlainViewState() }
    override val actions: NoActions = NoActions
}
```

  `PRJ/profile/src/commonMain/kotlin/user/profile/main/viewmodel/ProfileViewModel.kt`:
```kotlin
package user.profile.main.viewmodel

import io.github.nakulov.strata.screen.news.NoEvents
import io.github.nakulov.strata.screen.news.NoNavigationRouter
import io.github.nakulov.strata.screen.view.NoActions
import io.github.nakulov.strata.screen.viewmodel.StrataViewModel
import io.github.nakulov.strata.screen.viewmodel.viewStateOf
import kotlinx.coroutines.flow.StateFlow
import user.shared.PlainViewState
import user.shared.feature.plain.PlainFeature
import javax.inject.Inject

internal class ProfileViewModel
@Inject constructor(
    feature: PlainFeature,
) : StrataViewModel<PlainViewState, NoEvents, NoActions, NoNavigationRouter>(
    features = listOf(feature),
    eventClass = NoEvents::class,
) {

    override val viewState: StateFlow<PlainViewState> = viewStateOf(feature) { _ -> PlainViewState() }
    override val actions: NoActions = NoActions
}
```

  `SearchEntry.kt`:
```diff
+import user.search.main.viewmodel.SearchViewModel
 import user.shared.PlainView
-import user.shared.PlainViewModel
 
 @ScreenEntry
-internal val searchEntry = screenEntry<SearchRoute, PlainView, PlainViewModel>()
+internal val searchEntry = screenEntry<SearchRoute, PlainView, SearchViewModel>()
```

  `HistoryEntry.kt`:
```diff
+import user.history.main.viewmodel.HistoryViewModel
 import user.shared.PlainView
-import user.shared.PlainViewModel
 
 @ScreenEntry
-internal val historyEntry = screenEntry<HistoryRoute, PlainView, PlainViewModel>()
+internal val historyEntry = screenEntry<HistoryRoute, PlainView, HistoryViewModel>()
```

  `ProfileEntry.kt`:
```diff
+import user.profile.main.viewmodel.ProfileViewModel
 import user.shared.PlainView
-import user.shared.PlainViewModel
 
 @ScreenEntry
-internal val profileEntry = screenEntry<ProfileRoute, PlainView, PlainViewModel>()
+internal val profileEntry = screenEntry<ProfileRoute, PlainView, ProfileViewModel>()
```

- [x] 3. Удалить `PRJ/shared/src/commonMain/kotlin/user/shared/PlainViewModel.kt`
- [x] 4. Запустить `./gradlew :strata-dagger-gradle-test:check` — `BUILD SUCCESSFUL`
- [x] 5. Коммит: «У экранов тестового проекта свои ViewModel»

### Приёмка
- [x] Запустить `./gradlew :strata-dagger-gradle-test:check` — `BUILD SUCCESSFUL`
- [x] Что даёт этот PR — проверено: `PlainViewModel` в `strata-dagger-gradle-test` больше нет
- [x] Крайние случаи обработаны: проект без Android (`desktop-project`) не менялся и собирается

## PR 5: Экран без объявления останавливает сборку
**Объём:** `strata-dagger-ksp` — пакет `viewmodel`, сводный файл и спеки; `strata-dagger-gradle-test` — пересборка; README — строка и ограничения; ≈ 16 файлов

### Задача 6: Забытая ViewModel
- Создать: `KSP/viewmodel/InjectedViewModelFinder.kt`, `ForgottenViewModels.kt`, `KSP/code/ViewModelsFile.kt`
- Изменить: `KSP/entry/EntryReading.kt`, `KSP/entry/ScreenEntryReader.kt`, `KSP/ScreenEntryProcessor.kt`
- Создать: `KSPT/viewmodel/ForgottenViewModelsSpec.kt`, `ForgottenViewModelsSpecData.kt`
- Изменить: `KSPT/ScreenEntryProcessorSpecData.kt`, `KSPT/entry/EntryMistakesSpecData.kt`, `KSPT/route/OwnRoutesSpecData.kt`, `KSPT/app/AppGeneratorSpecData.kt` — `SearchViewModel` только там, где её объявляют
- Изменить: `strata-dagger/README.md` — строка таблицы и ограничения

- [x] 1. Падающий тест: обычная, `open`, наследник, вложенная, две забытые; четыре случая без нашей ошибки или без второго сообщения; сводный файл называет и ViewModel, чей базовый класс создаёт другой процессор

  `KSPT/viewmodel/ForgottenViewModelsSpec.kt`:
```kotlin
package io.github.nakulov.strata.dagger.ksp.viewmodel

import io.github.nakulov.kotestkit.TestOptions
import io.github.nakulov.kotestkit.case
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.kotestkit.withGivens
import io.github.nakulov.strata.dagger.ksp.SCREEN_CODE
import io.github.nakulov.strata.dagger.ksp.fixture.compileEntry
import io.github.nakulov.strata.dagger.ksp.makeCompiled
import io.kotest.core.spec.style.BehaviorSpec

class ForgottenViewModelsSpec : BehaviorSpec({
    withGivens(
        nameFn = { case -> "ViewModel модуля: ${case.arg1}" },
        case(
            arg1 = "без объявления",
            arg2 = makeForgotten(),
            arg3 = makeForgottenError(),
        ),
        case(
            arg1 = "open без объявления",
            arg2 = makeOpenForgotten(),
            arg3 = makeOpenForgottenError(),
        ),
        case(
            arg1 = "наследник базовой без объявления",
            arg2 = makeForgottenChild(),
            arg3 = makeForgottenChildError(),
        ),
        case(
            arg1 = "внутри объекта, без объявления",
            arg2 = makeNestedForgotten(),
            arg3 = makeNestedForgottenError(),
        ),
        case(
            arg1 = "две без объявления",
            arg2 = makeTwoForgotten(),
            arg3 = makeTwoForgottenErrors(),
        ),
        case(
            arg1 = "без @Inject",
            arg2 = makeManual(),
            arg3 = makeCompiled(),
        ),
        // О @Inject на абстрактном классе сообщает сам Dagger.
        case(
            arg1 = "abstract с @Inject",
            arg2 = makeAbstractInjected(),
            arg3 = makeAbstractInjectedError(),
        ),
        // Одна причина — одно сообщение.
        case(
            arg1 = "в объявлении с ошибкой",
            arg2 = makeRejectedEntry(),
            arg3 = makeRejectedEntryError(),
        ),
        case(
            arg1 = "без объявления, а в соседнем объявлении тип не найден",
            arg2 = makeUnresolvedNearby(),
            arg3 = makeUnresolvedNearbyError(),
        ),
    ) { _, code, expected ->
        shouldReturnTest(expected) { compileEntry(SCREEN_CODE, code).outcome }
    }

    // ItemViewModel найдена только на втором проходе: её базовый класс создаёт другой процессор.
    shouldReturnTest(expected = VIEW_MODELS_CODE, options = TestOptions(name = "сводный файл называет все ViewModel")) {
        compileEntry(SCREEN_CODE, makeLateViewModel()).files["StrataViewModels.kt"]
    }
})
```

  `KSPT/viewmodel/ForgottenViewModelsSpecData.kt`:
```kotlin
package io.github.nakulov.strata.dagger.ksp.viewmodel

import io.github.nakulov.strata.dagger.ksp.COMPILATION_ERROR

private const val ITEM_FORGOTTEN =
    "Экран с ItemViewModel не объявлен: добавь @ScreenEntry со screenEntry<…, ItemViewModel>()"

const val VIEW_MODELS_CODE = """// search.ItemViewModel
// search.SearchViewModel
package io.github.nakulov.strata.dagger.index

"""

fun makeForgotten(): String {
    return makeModuleCode(code = "class ItemViewModel @Inject constructor() : BaseViewModel()")
}

fun makeForgottenError(): List<String> {
    return listOf(COMPILATION_ERROR, "Source1.kt:11: $ITEM_FORGOTTEN")
}

fun makeOpenForgotten(): String {
    return makeModuleCode(code = "open class ItemViewModel @Inject constructor() : BaseViewModel()")
}

fun makeOpenForgottenError(): List<String> {
    return listOf(COMPILATION_ERROR, "Source1.kt:11: $ITEM_FORGOTTEN. Если это базовый класс, убери @Inject")
}

fun makeForgottenChild(): String {
    return makeModuleCode(
        code = """open class ListViewModel : BaseViewModel()
        class ItemViewModel @Inject constructor() : ListViewModel()
        """,
    )
}

fun makeForgottenChildError(): List<String> {
    return listOf(COMPILATION_ERROR, "Source1.kt:12: $ITEM_FORGOTTEN")
}

fun makeNestedForgotten(): String {
    return makeModuleCode(code = "object Item { class ItemViewModel @Inject constructor() : BaseViewModel() }")
}

fun makeNestedForgottenError(): List<String> {
    return listOf(COMPILATION_ERROR, "Source1.kt:11: $ITEM_FORGOTTEN")
}

fun makeTwoForgotten(): String {
    return makeModuleCode(
        code = """class ItemViewModel @Inject constructor() : BaseViewModel()
        class PromoViewModel @Inject constructor() : BaseViewModel()
        """,
    )
}

fun makeTwoForgottenErrors(): List<String> {
    return listOf(
        COMPILATION_ERROR,
        "Source1.kt:11: $ITEM_FORGOTTEN",
        "Source1.kt:12: Экран с PromoViewModel не объявлен: добавь @ScreenEntry со screenEntry<…, PromoViewModel>()",
    )
}

fun makeManual(): String {
    return makeModuleCode(code = "class ItemViewModel : BaseViewModel()")
}

fun makeAbstractInjected(): String {
    return makeModuleCode(code = "abstract class ItemViewModel @Inject constructor() : BaseViewModel()")
}

fun makeAbstractInjectedError(): List<String> {
    return listOf(
        COMPILATION_ERROR,
        "Source1.kt:11: @Inject is nonsense on the constructor of an abstract class",
    )
}

fun makeRejectedEntry(): String {
    return makeModuleCode(
        code = """@ScreenEntry private val itemEntry = screenEntry<SearchRoute, SearchView, ItemViewModel>()
        class ItemViewModel @Inject constructor() : BaseViewModel()
        """,
    )
}

fun makeRejectedEntryError(): List<String> {
    return listOf(COMPILATION_ERROR, "Source1.kt:11: Объявление экрана не может быть private: сделай его internal")
}

fun makeUnresolvedNearby(): String {
    return makeModuleCode(
        code = """@ScreenEntry internal val itemEntry = screenEntry<SearchRoute, SearchView, MissingViewModel>()
        class ItemViewModel @Inject constructor() : BaseViewModel()
        """,
    )
}

fun makeUnresolvedNearbyError(): List<String> {
    return listOf(COMPILATION_ERROR, "Source1.kt:11:76 Unresolved reference 'MissingViewModel'.")
}

fun makeLateViewModel(): String {
    return makeModuleCode(
        code = """@ScreenEntry internal val searchEntry = screenEntry<SearchRoute, SearchView, SearchViewModel>()
        @ScreenEntry internal val itemEntry = screenEntry<ItemRoute, SearchView, ItemViewModel>()

        object ItemRoute : io.github.nakulov.strata.navigation.Route
        class SearchViewModel @Inject constructor() : BaseViewModel()
        class ItemViewModel @Inject constructor() : GeneratedViewModel() {
            override val viewState: StateFlow<SearchViewState> = MutableStateFlow(SearchViewState())
            override val actions: NoActions = NoActions
        }
        """,
    )
}

private fun makeModuleCode(code: String): String {
    return """
        package search

        import io.github.nakulov.strata.dagger.entry.*
        import io.github.nakulov.strata.screen.news.*
        import io.github.nakulov.strata.screen.view.NoActions
        import io.github.nakulov.strata.screen.viewmodel.StrataViewModel
        import javax.inject.Inject
        import kotlinx.coroutines.flow.MutableStateFlow
        import kotlinx.coroutines.flow.StateFlow

        $code

        abstract class BaseViewModel : StrataViewModel<SearchViewState, NoEvents, NoActions, SearchRouter>(
            features = emptyList(),
            eventClass = NoEvents::class,
        ) {
            override val viewState: StateFlow<SearchViewState> = MutableStateFlow(SearchViewState())
            override val actions: NoActions = NoActions
        }
    """
}
```

  `KSPT/ScreenEntryProcessorSpecData.kt` — `SearchViewModel` уходит из `SCREEN_CODE` в `VIEW_MODEL_CODE`:
```diff
 import io.github.nakulov.strata.screen.view.ViewState
-import io.github.nakulov.strata.screen.viewmodel.StrataViewModel
 import javax.inject.Inject
-import kotlinx.coroutines.flow.MutableStateFlow
-import kotlinx.coroutines.flow.StateFlow
@@
     override fun onNavigation(news: NoNavigation) = Unit
 }
+"""
 
-class SearchViewModel @Inject constructor() : StrataViewModel<SearchViewState, NoEvents, NoActions, SearchRouter>(
+// ViewModel экрана поиска — отдельно: процессор требует объявить её в том же модуле, поэтому её добавляет только код,
+// который её объявляет. Полные имена вместо импортов: она дописывается в конец чужого файла.
+const val VIEW_MODEL_CODE = """
+class SearchViewModel @javax.inject.Inject constructor() : io.github.nakulov.strata.screen.viewmodel.StrataViewModel<
+    SearchViewState,
+    io.github.nakulov.strata.screen.news.NoEvents,
+    io.github.nakulov.strata.screen.view.NoActions,
+    SearchRouter,
+>(
     features = emptyList(),
-    eventClass = NoEvents::class,
+    eventClass = io.github.nakulov.strata.screen.news.NoEvents::class,
 ) {
 
-    override val viewState: StateFlow<SearchViewState> = MutableStateFlow(SearchViewState())
-    override val actions: NoActions = NoActions
+    override val viewState = kotlinx.coroutines.flow.MutableStateFlow(SearchViewState())
+    override val actions = io.github.nakulov.strata.screen.view.NoActions
 }
 """
```
  там же — в функциях `makePlainEntry`, `makeComplexParamsEntry`, `makeResultEntry`, `makeTwoRoutesEntry`, `makeRouteInjectedEntry`, `makeAliasEntry` вызов `makeEntryCode(` заменить на `makeSearchEntryCode(`, а в конце файла:
```diff
 fun makeNestedEntry(): String {
     return makeWrongEntry(
-        code = "object Entries { @ScreenEntry val item = screenEntry<SearchRoute, SearchView, SearchViewModel>() }",
+        code = """object Entries { @ScreenEntry val item = screenEntry<SearchRoute, SearchView, SearchViewModel>() }
+        $VIEW_MODEL_CODE""",
     )
 }
@@
+// Объявление с SearchViewModel.
+private fun makeSearchEntryCode(modules: String, code: String): String {
+    return makeEntryCode(modules, code = "$code\n$VIEW_MODEL_CODE")
+}
+
 private fun makeEntryCode(modules: String, code: String): String {
```

  `KSPT/entry/EntryMistakesSpecData.kt`:
```diff
 import io.github.nakulov.strata.dagger.ksp.COMPILATION_ERROR
+import io.github.nakulov.strata.dagger.ksp.VIEW_MODEL_CODE
@@
 fun makeGeneratedStateEntry(): String {
-    return makeMistakenEntry(
+    return makeEntryCode(
@@
-// Без компонента приложения: иначе к ошибке объявления добавилась бы ошибка Dagger о ненайденном модуле экрана.
 private fun makeMistakenEntry(code: String): String {
+    return makeEntryCode(code = "$code\n$VIEW_MODEL_CODE")
+}
+
+// Без компонента приложения: иначе к ошибке объявления добавилась бы ошибка Dagger о ненайденном модуле экрана.
+private fun makeEntryCode(code: String): String {
     return """
```

  `KSPT/route/OwnRoutesSpecData.kt`:
```diff
 import io.github.nakulov.strata.dagger.ksp.COMPILATION_ERROR
+import io.github.nakulov.strata.dagger.ksp.VIEW_MODEL_CODE
@@
         $code
+        $VIEW_MODEL_CODE
     """
```

  `KSPT/app/AppGeneratorSpecData.kt`:
```diff
 import io.github.nakulov.strata.dagger.ksp.COMPILATION_ERROR
+import io.github.nakulov.strata.dagger.ksp.VIEW_MODEL_CODE
@@
 @ScreenEntry internal val searchEntry = screenEntry<SearchRoute, SearchView, SearchViewModel>()
-"""
+$VIEW_MODEL_CODE"""
```

- [x] 2. Запустить `./gradlew :strata-dagger-ksp:test` — падает: 6 случаев `ForgottenViewModelsSpec`. У пяти — `expected:<["COMPILATION_ERROR", "Source1.kt:11: Экран с ItemViewModel не объявлен: …"]> but was:<["OK"]>`, у сводного файла — вместо текста `null`. Остальные спеки зелёные: перенос `SearchViewModel` ничего не сломал

- [x] 3. Минимальный код: поиск ViewModel, сводный файл, ViewModel в отклонённом объявлении

  `KSP/viewmodel/InjectedViewModelFinder.kt`:
```kotlin
package io.github.nakulov.strata.dagger.ksp.viewmodel

import com.google.devtools.ksp.getConstructors
import com.google.devtools.ksp.isAbstract
import com.google.devtools.ksp.processing.Resolver
import com.google.devtools.ksp.symbol.KSClassDeclaration
import com.google.devtools.ksp.symbol.KSDeclarationContainer
import io.github.nakulov.strata.dagger.ksp.symbol.StrataTypes
import io.github.nakulov.strata.dagger.ksp.symbol.findSuperClass
import io.github.nakulov.strata.dagger.ksp.symbol.hasAnnotation

private const val INJECT = "javax.inject.Inject"

// Находит ViewModel модуля, которые создаёт Dagger. Без @Inject на конструкторе её собирают руками, а абстрактная —
// база для других: объявлять их не нужно.
internal class InjectedViewModelFinder {

    fun find(resolver: Resolver): List<KSClassDeclaration> {
        return resolver.getAllFiles()
            .flatMap { file -> findClasses(file) }
            .filter { declaration -> isInjectedViewModel(declaration) }
            .toList()
    }

    private fun findClasses(container: KSDeclarationContainer): Sequence<KSClassDeclaration> {
        return container.declarations
            .filterIsInstance<KSClassDeclaration>()
            .flatMap { declaration -> sequenceOf(declaration) + findClasses(declaration) }
    }

    private fun isInjectedViewModel(declaration: KSClassDeclaration): Boolean {
        val constructors = declaration.getConstructors()
        return !declaration.isAbstract() &&
            constructors.any { constructor -> constructor.hasAnnotation(INJECT) } &&
            declaration.findSuperClass(StrataTypes.VIEW_MODEL) != null
    }
}
```

  `KSP/viewmodel/ForgottenViewModels.kt`:
```kotlin
package io.github.nakulov.strata.dagger.ksp.viewmodel

import com.google.devtools.ksp.processing.CodeGenerator
import com.google.devtools.ksp.processing.Dependencies
import com.google.devtools.ksp.processing.KSPLogger
import com.google.devtools.ksp.processing.Resolver
import com.google.devtools.ksp.symbol.KSClassDeclaration
import com.google.devtools.ksp.symbol.Modifier
import com.squareup.kotlinpoet.ClassName
import com.squareup.kotlinpoet.ksp.toClassName
import com.squareup.kotlinpoet.ksp.writeTo
import io.github.nakulov.strata.dagger.ksp.code.createViewModelsFile

// ViewModel с @Inject, которые не называет ни одно объявление модуля: их экран молча не попал бы в приложение.
internal class ForgottenViewModels(
    private val codeGenerator: CodeGenerator,
    private val logger: KSPLogger,
) {

    private val finder = InjectedViewModelFinder()
    private val declared = mutableSetOf<ClassName>()
    private var injected = emptyList<KSClassDeclaration>()
    private var hasViewModelsFile = false

    fun addDeclared(viewModel: ClassName) {
        declared += viewModel
    }

    // Вызывается в каждом проходе: класс из прошлого прохода KSP показать уже не может и падает.
    fun updateInjected(resolver: Resolver) {
        injected = finder.find(resolver)
    }

    // При пересборке KSP показывает только изменённые файлы. Файл, который зависит от всех ViewModel, возвращает их в
    // каждую пересборку: иначе удалённое объявление осталось бы незамеченным. Вызывается, когда прочитаны все
    // объявления: до этого не найдена ViewModel, чей базовый класс создаёт другой процессор.
    fun generateFile() {
        if (injected.isEmpty() || hasViewModelsFile) return
        hasViewModelsFile = true
        val sources = injected.mapNotNull { viewModel -> viewModel.containingFile }
            .distinct()
        val dependencies = Dependencies(aggregating = true, sources = sources.toTypedArray())
        val names = injected.map { viewModel -> viewModel.toClassName() }
            .sorted()
        createViewModelsFile(names).writeTo(codeGenerator, dependencies)
    }

    fun report() {
        injected.filterNot { viewModel -> viewModel.toClassName() in declared }
            .forEach { viewModel -> logger.error(createMessage(viewModel), viewModel) }
    }

    private fun createMessage(viewModel: KSClassDeclaration): String {
        val name = viewModel.simpleName
            .asString()
        val message = "Экран с $name не объявлен: добавь @ScreenEntry со screenEntry<…, $name>()"
        return if (Modifier.OPEN in viewModel.modifiers) {
            "$message. Если это базовый класс, убери @Inject"
        } else {
            message
        }
    }
}
```

  `KSP/code/ViewModelsFile.kt`:
```kotlin
package io.github.nakulov.strata.dagger.ksp.code

import com.squareup.kotlinpoet.ClassName
import com.squareup.kotlinpoet.FileSpec

private const val FILE_NAME = "StrataViewModels"

// Файл Kotlin без классов, а не ресурс: ресурс с одним именем из двух модулей не дал бы собрать Android-приложение.
// Комментарий перечисляет ViewModel, которые KSP при пересборке заново показывает процессору.
internal fun createViewModelsFile(viewModels: List<ClassName>): FileSpec {
    val names = viewModels.joinToString(separator = "\n") { viewModel -> viewModel.canonicalName }
    return FileSpec.builder(StrataNames.INDEX_PACKAGE, FILE_NAME)
        .addFileComment(format = "%L", names)
        .build()
}
```

  `KSP/entry/EntryReading.kt`:
```diff
 package io.github.nakulov.strata.dagger.ksp.entry
 
+import com.squareup.kotlinpoet.ClassName
+
 // Чем закончилось чтение объявления.
@@
-    // В объявлении ошибки: messages — все сразу, чтобы не исправлять их по одной за сборку.
+    // В объявлении ошибки: messages — все сразу, чтобы не исправлять их по одной за сборку. viewModel — чтобы не
+    // назвать её экран ещё и необъявленным; null — аннотация стоит не на объявлении экрана.
     data class Rejected(
         val messages: List<String>,
+        val viewModel: ClassName? = null,
     ) : EntryReading
```

  `KSP/entry/ScreenEntryReader.kt`:
```diff
-        if (!isScreenEntry(property, declaration)) return EntryReading.Rejected(messages = listOf(NOT_SCREEN_ENTRY))
+        if (!isScreenDeclaration(declaration)) return EntryReading.Rejected(messages = listOf(NOT_SCREEN_ENTRY))
@@
         val viewModel = arguments.last()
             .expandAlias()
+        if (property.parentDeclaration != null) return createRejected(listOf(NOT_SCREEN_ENTRY), viewModel)
         val types = typesReader.read(view, viewModel) ?: return EntryReading.Unresolved
@@
         } else {
-            EntryReading.Rejected(messages = messages)
+            createRejected(messages, viewModel)
         }
     }
 
+    private fun createRejected(messages: List<String>, viewModel: KSType): EntryReading {
+        return EntryReading.Rejected(messages = messages, viewModel = viewModel.toClassName())
+    }
+
     private fun createModel(
@@
-    private fun isScreenEntry(property: KSPropertyDeclaration, type: KSType): Boolean {
-        val name = type.declaration
+    private fun isScreenDeclaration(type: KSType): Boolean {
+        return type.declaration
             .qualifiedName
-        return property.parentDeclaration == null && name?.asString() == SCREEN_DECLARATION
+            ?.asString() == SCREEN_DECLARATION
     }
```

  `KSP/ScreenEntryProcessor.kt` — целиком:
```kotlin
package io.github.nakulov.strata.dagger.ksp

import com.google.devtools.ksp.processing.CodeGenerator
import com.google.devtools.ksp.processing.Dependencies
import com.google.devtools.ksp.processing.KSPLogger
import com.google.devtools.ksp.processing.Resolver
import com.google.devtools.ksp.processing.SymbolProcessor
import com.google.devtools.ksp.symbol.KSAnnotated
import com.google.devtools.ksp.symbol.KSClassDeclaration
import com.google.devtools.ksp.symbol.KSPropertyDeclaration
import com.squareup.kotlinpoet.ksp.writeTo
import io.github.nakulov.strata.dagger.ksp.app.AppGenerator
import io.github.nakulov.strata.dagger.ksp.code.EntryNames
import io.github.nakulov.strata.dagger.ksp.code.createEntryFile
import io.github.nakulov.strata.dagger.ksp.code.createIndexFile
import io.github.nakulov.strata.dagger.ksp.entry.EntryReading
import io.github.nakulov.strata.dagger.ksp.entry.ScreenEntryModel
import io.github.nakulov.strata.dagger.ksp.entry.ScreenEntryReader
import io.github.nakulov.strata.dagger.ksp.index.IndexedScreen
import io.github.nakulov.strata.dagger.ksp.route.OwnRoutes
import io.github.nakulov.strata.dagger.ksp.viewmodel.ForgottenViewModels

private const val SCREEN_ENTRY = "io.github.nakulov.strata.dagger.entry.ScreenEntry"
private const val STRATA_APP = "io.github.nakulov.strata.dagger.app.StrataApp"
private const val UNRESOLVED_ENTRY = "Тип в объявлении экрана не найден, поэтому StrataAppModule не создан"

internal class ScreenEntryProcessor(
    private val codeGenerator: CodeGenerator,
    private val logger: KSPLogger,
    options: Map<String, String>,
) : SymbolProcessor {

    private val reader = ScreenEntryReader()
    private val appGenerator = AppGenerator(
        codeGenerator,
        logger,
        options,
    )
    private val ownRoutes = OwnRoutes(logger)
    private val forgottenViewModels = ForgottenViewModels(codeGenerator, logger)
    private val ownScreens = mutableSetOf<IndexedScreen>()
    private var areEntriesRead = false

    // Объявления, из-за которых приложение ещё не собрано.
    private var blockingEntries = emptyList<KSPropertyDeclaration>()

    // Возвращает объявления, у которых тип ещё не найден: KSP покажет их на следующем проходе. Тип не появился —
    // ошибку на исходной строке показывает компилятор. Приложение ждёт вместе с ними: иначе экран в него не попал бы.
    override fun process(resolver: Resolver): List<KSAnnotated> {
        val readings = resolver.getSymbolsWithAnnotation(SCREEN_ENTRY)
            .filterIsInstance<KSPropertyDeclaration>()
            .associateWith { property -> reader.read(property) }
        readings.forEach { (property, reading) -> applyReading(property, reading) }
        ownRoutes.updateDuplicates(resolver)
        forgottenViewModels.updateInjected(resolver)
        val unresolved = readings.filterValues { reading -> reading == EntryReading.Unresolved }
            .keys
            .toList()
        areEntriesRead = unresolved.isEmpty()
        val apps = resolver.getSymbolsWithAnnotation(STRATA_APP)
            .filterIsInstance<KSClassDeclaration>()
            .toList()
        blockingEntries = if (apps.isEmpty()) emptyList() else unresolved
        return if (areEntriesRead) {
            forgottenViewModels.generateFile()
            appGenerator.generate(
                resolver,
                apps,
                ownScreens,
            )
            emptyList()
        } else {
            unresolved + apps
        }
    }

    // Без этой ошибки пользователь увидел бы только сообщение Dagger, что StrataAppModule не найден.
    override fun finish() {
        reportModule()
        blockingEntries.forEach { property -> logger.error(UNRESOLVED_ENTRY, property) }
    }

    // Вместо finish, когда ошибка уже есть: остальные ошибки модуля показываем за ту же сборку.
    override fun onError() {
        reportModule()
    }

    // Проверки всего модуля — в конце: раньше прочитаны ещё не все объявления.
    private fun reportModule() {
        ownRoutes.reportDuplicates()
        // Объявление, тип которого не нашёлся, могло назвать любую ViewModel: пока его не исправят, о забытых молчим.
        if (areEntriesRead) {
            forgottenViewModels.report()
        }
    }

    private fun applyReading(property: KSPropertyDeclaration, reading: EntryReading) {
        when (reading) {
            is EntryReading.Ready -> generate(property, reading.entry)
            is EntryReading.Rejected -> reject(property, reading)
            is EntryReading.Unresolved -> Unit
        }
    }

    private fun reject(property: KSPropertyDeclaration, reading: EntryReading.Rejected) {
        reading.viewModel?.let { viewModel -> forgottenViewModels.addDeclared(viewModel) }
        reading.messages.forEach { message -> logger.error(message, property) }
    }

    private fun generate(property: KSPropertyDeclaration, entry: ScreenEntryModel) {
        // aggregating: объявление читается при каждой правке модуля. Иначе после правки одного @Component KSP не
        // покажет Dagger созданный раньше модуль экрана, и сборка упадёт.
        val source = requireNotNull(property.containingFile)
        val dependencies = Dependencies(aggregating = true, source)
        val names = EntryNames(entry.property)
        createEntryFile(entry, names).writeTo(codeGenerator, dependencies)
        createIndexFile(names.module, entry.routeEntry).writeTo(codeGenerator, dependencies)
        ownScreens += IndexedScreen(module = names.module, route = entry.routeEntry)
        ownRoutes.add(entry.routeEntry)
        forgottenViewModels.addDeclared(entry.viewModel)
    }
}
```

- [x] 4. README, раздел «Ошибки сборки» — строка таблицы после «Маршрут … объявлен дважды»:
```markdown
| `Экран с SearchViewModel не объявлен`               | добавь объявление; у базового класса убери `@Inject`                  |
```
  и в конец раздела, после абзаца о сообщении Dagger:
```markdown
Объявляют ViewModel в её же модуле. Если экран собран руками или одна ViewModel нужна нескольким модулям, убери у неё
`@Inject` и создавай её в `@Provides`. ViewModel из `commonMain` объявляй тоже в `commonMain`: с объявлением только в
`androidMain` сборка desktop упадёт.

При сборке не видно, и ошибка появится только при запуске, если:

- модуль экрана не подключён к приложению совсем;
- маршрут экрана, собранного руками, повторяет объявленный;
- у экрана нет объявления, а у его ViewModel нет `@Inject`;
- экран открывается по двум маршрутам, а объявлен один.

```
- [x] 5. Запустить `./gradlew :strata-dagger-ksp:test --tests '*ForgottenViewModelsSpec*'` — `BUILD SUCCESSFUL`
- [x] 6. Запустить `./gradlew :strata-dagger-ksp:check` — `BUILD SUCCESSFUL`
- [x] 7. Коммит — тест и код вместе: «ViewModel без объявления экрана останавливает сборку»

### Задача 7: Пересборка
- Изменить: `TK/UserProject.kt:14,40,53` — правка исходников между сборками, текст искомой ошибки
- Изменить: `TK/UserProjectSpec.kt:14,52`, `TK/UserProjectSpecData.kt` — сборки подряд в одной папке

Код задачи 6 уже есть, поэтому шаги — как у нового кода. На процессоре без задачи 6 два случая с ошибкой падают с `UnexpectedBuildSuccess` — проверено при подготовке плана.

- [x] 1. Тест: экран добавлен → маршрут изменён → объявление удалено → повтор без правок → объявление возвращено → экран удалён

  `TK/UserProjectSpec.kt`:
```diff
     val wrongProject = UserProject(directory = tempdir(), PROJECT_DIR)
+    val rebuiltProject = UserProject(directory = tempdir(), PROJECT_DIR)
     val desktopProject = UserProject(directory = tempdir(), DESKTOP_PROJECT_DIR)
@@
-            val errors = wrongProject.findStrataErrors(listOf(DESKTOP_RUN))
+            val errors = wrongProject.findStrataErrors(listOf(DESKTOP_RUN), text = "@StrataApp")
             then {
                 errors shouldBe makeAppPluginMissing()
             }
         }
     }
+
+    // Пересборка: все случаи ниже — подряд в одной папке, каждый начинается с результата предыдущего. KSP показывает
+    // процессору только изменённые файлы, поэтому на чистой сборке этих ошибок не увидеть.
+    withGivens(
+        nameFn = { case -> "пересборка: ${case.arg1}" },
+        case(
+            arg1 = "первая сборка",
+            arg2 = emptyMap(),
+            arg3 = makeDesktopBuild(HISTORY_ROUTE, SEARCH_ROUTE),
+        ),
+        case(
+            arg1 = "экран добавлен",
+            arg2 = makeAddedScreen(),
+            arg3 = makeDesktopBuild(
+                FILTER_ROUTE,
+                HISTORY_ROUTE,
+                SEARCH_ROUTE,
+            ),
+        ),
+        case(
+            arg1 = "маршрут объявления изменён",
+            arg2 = makeChangedRoute(),
+            arg3 = makeDesktopBuild(
+                HISTORY_ROUTE,
+                RECENT_ROUTE,
+                SEARCH_ROUTE,
+            ),
+        ),
+    ) { _, sources, expected ->
+        `when` {
+            rebuiltProject.replaceSources(sources)
+            val build = rebuiltProject.createBuild(listOf(DESKTOP_RUN))
+            then {
+                build shouldBe expected
+            }
+        }
+    }
+
+    withGivens(
+        nameFn = { case -> "пересборка: ${case.arg1}" },
+        case(arg1 = "объявление удалено, ViewModel осталась", arg2 = makeDeletedEntry()),
+        case(arg1 = "повтор без правок", arg2 = emptyMap()),
+    ) { _, sources ->
+        `when` {
+            rebuiltProject.replaceSources(sources)
+            val errors = rebuiltProject.findStrataErrors(listOf(DESKTOP_RUN), text = "@ScreenEntry")
+            then {
+                errors shouldBe makeForgottenViewModel()
+            }
+        }
+    }
+
+    withGivens(
+        nameFn = { case -> "пересборка после ошибки: ${case.arg1}" },
+        case(
+            arg1 = "объявление возвращено",
+            arg2 = makeAddedScreen(),
+            arg3 = makeDesktopBuild(
+                FILTER_ROUTE,
+                HISTORY_ROUTE,
+                SEARCH_ROUTE,
+            ),
+        ),
+        case(
+            arg1 = "экран удалён целиком",
+            arg2 = makeDeletedScreen(),
+            arg3 = makeDesktopBuild(HISTORY_ROUTE, SEARCH_ROUTE),
+        ),
+    ) { _, sources, expected ->
+        `when` {
+            rebuiltProject.replaceSources(sources)
+            val build = rebuiltProject.createBuild(listOf(DESKTOP_RUN))
+            then {
+                build shouldBe expected
+            }
+        }
+    }
 })
```

  `TK/UserProjectSpecData.kt`:
```diff
 const val DESKTOP_RUN = ":app-desktop:run"
+const val HISTORY_ROUTE = "HistoryRoute"
+const val SEARCH_ROUTE = "SearchRoute"
+const val FILTER_ROUTE = "FilterRoute"
+const val RECENT_ROUTE = "RecentRoute"
 private const val SUCCESS = "SUCCESS"
-private const val HISTORY_ROUTE = "HistoryRoute"
-private const val SEARCH_ROUTE = "SearchRoute"
+private const val FILTER_ENTRY_PATH = "search/src/commonMain/kotlin/user/search/FilterEntry.kt"
+private const val FILTER_SCREEN_PATH = "search/src/commonMain/kotlin/user/search/FilterScreen.kt"
+
+// Второй экран модуля search. Маршрута два: объявление переключается с одного на другой.
+private const val FILTER_SCREEN_CODE = """package user.search
+
+import io.github.nakulov.strata.navigation.Route
+import io.github.nakulov.strata.screen.news.NoEvents
+import io.github.nakulov.strata.screen.news.NoNavigationRouter
+import io.github.nakulov.strata.screen.view.NoActions
+import io.github.nakulov.strata.screen.viewmodel.StrataViewModel
+import io.github.nakulov.strata.screen.viewmodel.viewStateOf
+import kotlinx.serialization.Serializable
+import user.shared.PlainViewState
+import user.shared.feature.plain.PlainFeature
+import javax.inject.Inject
+
+@Serializable
+data object FilterRoute : Route
+
+@Serializable
+data object RecentRoute : Route
+
+internal class FilterViewModel
+@Inject constructor(
+    feature: PlainFeature,
+) : StrataViewModel<PlainViewState, NoEvents, NoActions, NoNavigationRouter>(
+    features = listOf(feature),
+    eventClass = NoEvents::class,
+) {
+
+    override val viewState = viewStateOf(feature) { _ -> PlainViewState() }
+    override val actions: NoActions = NoActions
+}
+"""
@@
 internal fun makeProfileBuild(): UserBuild {
+    return makeDesktopBuild(
+        HISTORY_ROUTE,
+        "ProfileRoute",
+        SEARCH_ROUTE,
+    )
+}
+
+internal fun makeDesktopBuild(vararg routes: String): UserBuild {
     return UserBuild(
         outcomes = listOf(SUCCESS),
         androidScreens = emptyList(),
-        desktopRoutes = listOf(
-            HISTORY_ROUTE,
-            "ProfileRoute",
-            SEARCH_ROUTE,
-        ),
+        desktopRoutes = routes.toList(),
     )
 }
```
  и в конец файла:
```kotlin

fun makeAddedScreen(): Map<String, String?> {
    return mapOf(FILTER_SCREEN_PATH to FILTER_SCREEN_CODE, FILTER_ENTRY_PATH to makeFilterEntry(FILTER_ROUTE))
}

fun makeChangedRoute(): Map<String, String?> {
    return mapOf(FILTER_ENTRY_PATH to makeFilterEntry(RECENT_ROUTE))
}

fun makeDeletedEntry(): Map<String, String?> {
    return mapOf(FILTER_ENTRY_PATH to null)
}

fun makeDeletedScreen(): Map<String, String?> {
    return mapOf(FILTER_SCREEN_PATH to null, FILTER_ENTRY_PATH to null)
}

fun makeForgottenViewModel(): List<String> {
    return listOf(
        "user/search/FilterScreen.kt:20: Экран с FilterViewModel не объявлен: добавь @ScreenEntry со " +
            "screenEntry<…, FilterViewModel>()",
    )
}

private fun makeFilterEntry(route: String): String {
    return """package user.search

import io.github.nakulov.strata.dagger.entry.ScreenEntry
import io.github.nakulov.strata.dagger.entry.screenEntry
import user.shared.PlainView

@ScreenEntry
internal val filterEntry = screenEntry<$route, PlainView, FilterViewModel>()
"""
}
```

- [x] 2. Минимальный код: `TK/UserProject.kt`
```diff
 private const val ERROR_PREFIX = "e: "
-private const val STRATA_APP = "@StrataApp"
 private const val SOURCES_DIR = "/kotlin/"
@@
+    // Правка исходников между сборками: путь от корня проекта → новый текст, null — удалить файл.
+    fun replaceSources(sources: Map<String, String?>) {
+        sources.forEach { (path, text) ->
+            val file = directory.resolve(path)
+            if (text == null) {
+                file.delete()
+            } else {
+                file.writeText(text)
+            }
+        }
+    }
+
     // Собирает проект. Аргументы — задачи, как в командной строке Gradle, и свойства `-P`.
@@
-    // Собирает проект, который не должен собраться. Возвращает только ошибки процессора Strata: рядом Dagger пишет
-    // свои — о том, что StrataAppModule не создан. Путь папки убран: она у каждого запуска своя.
-    fun findStrataErrors(arguments: List<String>): List<String> {
+    // Собирает проект, который не должен собраться. Возвращает только ошибки процессора Strata, их отличает text: рядом
+    // Dagger пишет свои — о том, что StrataAppModule не создан. Путь папки убран: она у каждого запуска своя.
+    fun findStrataErrors(arguments: List<String>, text: String): List<String> {
@@
-            .filter { line -> line.startsWith(ERROR_PREFIX) && STRATA_APP in line }
+            .filter { line -> line.startsWith(ERROR_PREFIX) && text in line }
```
- [x] 3. Запустить `./gradlew :strata-dagger-gradle-test:test --tests '*UserProjectSpec*'` — `BUILD SUCCESSFUL`
- [x] 4. Запустить `./gradlew :strata-dagger-gradle-test:check` — `BUILD SUCCESSFUL`
- [x] 5. Коммит — тест и код вместе: «Проверка забытого экрана работает и при пересборке»

### Приёмка
- [ ] Запустить `./gradlew :strata-dagger-ksp:check` — `BUILD SUCCESSFUL`
- [ ] Запустить `./gradlew :strata-dagger-gradle-test:check` — `BUILD SUCCESSFUL`
- [ ] Запустить `./gradlew build` — `BUILD SUCCESSFUL`: весь проект, магазин в `sample/dagger` без правок
- [ ] Что даёт этот PR — проверено: удалили объявление, ViewModel осталась — сборка упала; вернули — собралась без `clean`
- [ ] Крайние случаи обработаны: `open` и `abstract` базы, ViewModel без `@Inject`, вложенная, объявление с ошибкой, тип не найден
- [ ] Критерии цели из «Обзора»:
  - [ ] тексты и строки всех ошибок проверены спеками kctfork: `EntryMistakesSpec`, `OwnRoutesSpec`, `AppGeneratorSpec`, `ForgottenViewModelsSpec`
  - [ ] пересборка проверена спекой TestKit: `UserProjectSpec`
  - [ ] в `sample/dagger` нет изменений за все пять PR
- [ ] Документация: в `strata-dagger/README.md` есть все девять текстов ошибок процессора

## Открыто
- нет

## После завершения
- Ручная проверка: в Android Studio удалить `@ScreenEntry`-объявление любого экрана магазина и собрать `:sample:dagger:app-desktop`. В окне Build клик по ошибке «Экран с … не объявлен» открывает файл ViewModel на её строке. Затем вернуть объявление
