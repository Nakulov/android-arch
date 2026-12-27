# У каждого стека свои экраны и общие объекты

**Цель:** приложение на Dagger собирает несколько стеков, у каждого — свои экраны и общие объекты, которые живут вместе с Activity или окном.
**Архитектура:** `strata-dagger-ksp` создаёт по компоненту Dagger на каждый стек. Стек и его общие объекты Strata держит в хранилище ViewModel владельца, рядом с навигацией. О закрытии стека общий объект узнаёт от `StackLifecycle`.
**Стек:** Kotlin 2.5.0 (KMP: android и desktop), Dagger 2.61, KSP 2.3.16, KotlinPoet 2.5.0, Compose MP 1.13.0, lifecycle 2.11.0, KotestKit 2.3.1, mockk 1.14.13.

---

## Ограничения
- Не трогать: `strata-dagger-gradle` — плагины подключают то же, что и раньше.
- Новых библиотечных модулей нет: всё про стек лежит в `strata-dagger` и `strata-dagger-ksp`.
- `strata-navigation` не знает о стеках Dagger: она получает только функцию с текстом ошибки.
- Оплата на Android и части Activity на Dagger — задача #277, здесь их нет.
- Чужие и старые версии KSP и Kotlin не поддерживаем.
- Отступление: `KT-TEST-6` — тестовый владелец окна вместо настоящего (`createStackOwner`, `StackWindow`, `createWindowOwner`, `TestWindows`): в CI нет экрана, настоящее окно там не открыть — согласовано: в плане, 2026-12-27.
<!-- Упёрся в ограничение — остановись, новый круг обсуждения с пользователем. -->

## Обзор
- Что реализуется: стек в `@ScreenEntry(stack = …)`, модули стека, общие объекты `@StackScope`, хранение стека у владельца, проверки при сборке и тексты при запуске; в магазине — «Новое окно» и «Касса».
- Какую проблему решает: сейчас стек один на приложение, его экраны после поворота создаются заново, а общий объект на несколько экранов положить некуда.
- Как встраивается: `StrataAppModule` остаётся единственным модулем, который подключает приложение. Меняется созданный код и способ получить стек: `getOrCreate(owner)` и `rememberStack(factory)` вместо `create()`.
- Критерии цели:
  - два стека собираются, у каждого свои экраны;
  - общий объект один на окно, переживает поворот и закрывается после экранов;
  - в магазине на desktop работают «Новое окно» и «Касса»;
  - `./gradlew build` проходит.

## Контекст
- Задействованные файлы:
  - `strata-dagger/src/commonMain/kotlin/io/github/nakulov/strata/dagger/stack/` — `MainStack`, `StackFactory`, `StrataStack`;
  - `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/code/AppFile.kt` и `app/AppGenerator.kt` — создают `StrataAppModule`;
  - `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/index/IndexReader.kt` — читает указатели подключённых модулей;
  - `strata-navigation/src/commonMain/kotlin/io/github/nakulov/strata/navigation/screen/Screens.kt` — текст про незарегистрированный экран.
- Паттерны: указатели в пакете `io.github.nakulov.strata.dagger.index`; спеки процессора через `compileEntry` и `compileWithLibrary`; экран магазина — как `sample/dagger/checkout`.
- Зависимости: #275 слита (`d61f93ef`). Весь код плана собран и проверен на копии репозитория, по одной ветке на блок.

## Структура файлов

Карта пакетов `sample/dagger/payment` (`io.github.nakulov.strata.sample.dagger.payment`):
- корень — стек кассы и объявления экранов
- `session` — сеанс у платёжного сервиса
- `title` — подписи, общие для двух экранов
- `main` — экран «Неоплаченные заказы», первый в кассе: `feature/unpaid`, `router`, `view`, `viewmodel`
- `confirm` — экран «Подтверждение»: `feature/confirm`, `router`, `view`, `viewmodel`
- Источник структуры: раздел банка `docs/architecture/strata/` — в документации проекта структуры нет

Карта новых пакетов в остальных модулях:
- `strata-dagger-ksp`, `container` — проверка «экран и его контейнер в одном стеке»
- `strata-dagger-ksp`, `stack` — чтение `@StackModules`
- `sample/dagger/app-desktop`, `window` — какие окна открыты
- `sample/dagger/app-desktop`, тесты, `fixture` — окна без экрана
- `strata-dagger`, тесты, `graph/home` и `graph/suggestions` — экраны тестового приложения
- Источник структуры: `COM-PKG` — в документации проекта структуры нет

Файлы по блокам; полные пути — в задачах:

- **PR 1** — `strata-dagger`: `StrataApp.kt`, `README.md`, тестовые `PlainTextView`, `graph/home/{HomeEntry,HomeViewModel}`, `ResultsAppComponent`; удалить `HomeScreenModule`; `strata-dagger-ksp`: `AppFile.kt`
- **PR 2** — `strata-dagger/stack`: создать `Stack`, `StackHolder`, `RememberStack`; изменить `MainStack`, `StackFactory`, `StrataStack`; `AppFile.kt`; `LaunchActivity`, `ShopApp`; проект пользователя `AppOwner`, `Main`; спеки
- **PR 3** — `strata-dagger/stack`: создать `StackLifecycle`, `StackScope`; изменить `StackHolder`, `StackFactory`; `ContainerStacks.kt` (KDoc); `AppFile.kt`, `StrataNames.kt`, `StrataTypes.kt`; проект пользователя `Main`; спеки
- **PR 4** — `ScreenEntry`, `ModuleIndex`; `strata-dagger-ksp`: создать `EntryStackReader`, `GetArgument`, `AppStack`, `CreateAppStacks`; изменить чтение объявления, указатель, `AppFile`, `AppGenerator`; `strata.generated.gradle.kts`; `CreateAppStacksSpec` и данные спек
- **PR 5** — `duplicate/{Declared,Duplicate,FindDuplicates}`, `RouteEntry`, `AppGenerator`; тестовый стек `graph/suggestions`; спеки
- **PR 6** — `StackModules`; `strata-dagger-ksp`: создать `StackModulesFile`, `StackModulesEntries`, `ReadClasses`; изменить `EntryModulesReader`, `CreateAppStacks`, `AppGenerator`, `ScreenEntryProcessor`, `StrataTypes`; спеки
- **PR 7** — `ModuleIndex`; `strata-dagger-ksp`: создать `container/{FindStrayScreens,StrayScreen}`; изменить указатель, `ScreenEntryReader`, `RouteEntry`, `AppGenerator`; спеки
- **PR 8** — `strata-dagger-ksp`: создать `FindEmptyStacks`, `FindHiddenStacks`, `FindStackScopeMessages`; изменить чтение своего класса экрана, `ScreenEntryReader`, `AppGenerator`; спеки
- **PR 9** — `Screens`; `strata-dagger/stack`: создать `MissingRoute`; изменить `StackFactory`, `StrataStack`; `AppFile`, `AppGenerator`; спеки
- **PR 10** — `strata-dagger-gradle-test`: проект пользователя с двумя стеками
- **PR 11** — `order-storage-api`, `order-storage`, `checkout`, `orders`: номер и оплата заказа
- **PR 12** — модуль `payment`: стек, сеанс, фича оплаты
- **PR 13** — `payment`: маршруты, экран «Подтверждение»
- **PR 14** — `payment`: экран «Неоплаченные заказы»
- **PR 15** — `app-desktop`: окна; корневой `README.md`

## Прогресс
- `[x]` — сразу после завершения; ➕ — новая задача (только с согласия пользователя); ⚠️ — проблема или блокер.
- Отклонение от объёма — обнови план. Всё — не молча: сообщай пользователю.
- План синхронен с фактической работой.
- ⚠️ Задача 8: дифф `CreateAppStacksSpec.kt` опирается на строку `library.outcome`, которой в спеке нет. Тест вставлен после `withGivens`, код — из плана; правки PR 6 перенесли его в `StackModulesEntriesSpec`.

## Обзор решения
- Подходы: из груминга — компонент Dagger на каждый стек, стек хранит Strata.
- Решения:
  - Стек лежит в ViewModel владельца под ключом с именем своего класса. Поэтому два разных стека одного владельца не путаются, а поворот отдаёт тот же стек.
  - Подписчики `onClose` вызываются следующей задачей главного потока. Хранилище отпускает ViewModel в порядке создания, стек создан раньше экранов; к следующей задаче отпущены и экраны. Порядок подтверждён тестом и опытом с окнами desktop. На Android он не проверялся: это ручная проверка до слияния long-ветки.
  - Маршруты в карте «маршрут → стеки» — строки: маршрут чужого модуля может быть `internal`. Если R8 переименует класс маршрута, текст ошибки назовёт экран необъявленным; сама ошибка останется.
  - Проверка «экран и контейнер в разных стеках» срабатывает, только если в стеке экрана такого контейнера нет, а в другом стеке он есть. Проверка одна — при сборке приложения: модуль с экраном может не видеть контейнер из другого модуля, а приложение видит все.
  - Номер заказа выдаёт хранилище: 1, 2, 3…
- Как вписывается в систему: граф «приложение → стек → экран → Router»; контракты остаются на уровне приложения, их видят все стеки.
- Обратная совместимость: не нужна — модуль в разработке. `StackFactory.create()` и публичный конструктор `StrataStack` уходят.
- Изменено при плане:
  - блоков PR — 15 вместо ≈ 11: в 20 файлов на PR вместе с тестами меньше не укладывается;
  - ошибка «экран и контейнер в разных стеках» — только при сборке приложения, на компоненте с `@StrataApp`. На груминге она была и на объявлении, если контейнер в том же модуле;
  - тесты двух окон магазина — без настоящих окон, на груминге были невидимые. В CI экрана нет, окно упало бы с `HeadlessException`. Вместо окон — два тестовых владельца с настоящим хранилищем ViewModel в одном UI-тесте; `Main` исключён из покрытия, окна и меню проверяются вручную до слияния long-ветки.
- Запасной: отдельная ViewModel, которую стек кладёт в хранилище при первой подписке, — переходим, если на Android подписчик сработает раньше экрана.
- Отклонено:
  - счётчик живых экранов через `ComponentHolder` — закрывает стек, когда закрыт последний экран, а не окно;
  - обёртка вокруг каждой `ScreenFactory` — сложнее и меняет чужие экраны;
  - `create()` без владельца, набор `AutoCloseable` через `@IntoSet`, экраны, собранные руками, — отклонены на груминге.

## Технические детали
- Созданный код приложения для стеков `MainStack` и `FilterStack`:
  - `MainStackComponent` и `FilterStackComponent` — `@Subcomponent` со `@StackScope`; фабрика принимает `StackLifecycle`;
  - `StrataAppModule.provideMainStack` и `provideFilterStack` отдают `StackFactory<…>`;
  - два стека с одним коротким именем в разных пакетах получают длинное имя: пакет вместе с классом.
- `@ModuleIndex`: к модулю, маршруту и имени объявления добавляются `stack`, `ownContainer`, `parentContainer`.
- Модули стека приложение подключает через `<Стек>Modules` — публичный модуль, который создаёт процессор: сами модули из `@StackModules` могут быть `internal`.
- Поток: `rememberStack` или `getOrCreate` → `StackLifecycle` → компонент стека → экраны → навигация. Общий объект создаётся при первом запросе.

## Состав работ
**Шаги реализации** (в этой кодовой базе):
- PR 1: экран попадает в приложение только через объявление
  - [x] Задача 1: Экран только через `@ScreenEntry`
  - [x] Приёмка
- PR 2: стек хранит Activity или окно
  - [x] Задача 2: `getOrCreate` и `rememberStack`
  - [x] Приёмка
- PR 3: общий объект живёт вместе со стеком
  - [x] Задача 3: `StackLifecycle`
  - [x] Задача 4: `@StackScope` и закрытие после экранов
  - [x] Приёмка
- PR 4: экран объявляют в своём стеке
  - [x] Задача 5: `@ScreenEntry(stack = …)` и компонент на стек
  - [x] Приёмка
- PR 5: один маршрут открывается в двух стеках
  - [x] Задача 6: Повтор маршрута ищется внутри стека
  - [x] Задача 7: Два стека в работающем графе
  - [x] Приёмка
- PR 6: у стека свои модули Dagger
  - [x] Задача 8: `@StackModules`
  - [x] Приёмка
- PR 7: экран и его контейнер — в одном стеке
  - [x] Задача 9: Ошибка про контейнер в другом стеке
  - [x] Приёмка
- PR 8: остальные ошибки стека видны при сборке
  - [x] Задача 10: `private`-стек и `@StackScope` на частях экрана
  - [x] Задача 11: Ошибки стека при сборке приложения
  - [x] Приёмка
- PR 9: при запуске понятно, почему экрана нет в стеке
  - [x] Задача 12: Свой текст ошибки у `Screens`
  - [x] Задача 13: Текст со стеком экрана
  - [x] Приёмка
- PR 10: стеки работают в проекте пользователя
  - [x] Задача 14: Два стека в проекте пользователя
  - [x] Приёмка
- PR 11: у заказа есть номер и оплата
  - [x] Задача 15: Номер и оплата заказа
  - [x] Приёмка
- PR 12: заказ оплачивается в сеансе кассы
  - [x] Задача 16: Модуль, стек и сеанс оплаты
  - [x] Задача 17: Оплата заказа в сеансе
  - [x] Приёмка
- PR 13: у кассы есть экран оплаты
  - [x] Задача 18: Маршруты кассы
  - [x] Задача 19: Экран «Подтверждение»
  - [x] Приёмка
- PR 14: неоплаченный заказ выбирают из списка
  - [x] Задача 20: Экран «Неоплаченные заказы»
  - [x] Приёмка
- PR 15: магазин на desktop открывает несколько окон
  - [x] Задача 21: Список открытых окон
  - [x] Задача 22: «Новое окно» и «Касса» в меню
  - [x] Приёмка

**После завершения** (внешнее, без чекбоксов):
- до слияния long-ветки: ручная проверка поворота и порядка закрытия на Android, окон и меню магазина на desktop — сценарии в конце плана

В блоках кода с `diff` строки с `-` — было, с `+` — стало; строки без знака — для поиска места. Новый файл показан целиком.

## PR 1: экран попадает в приложение только через объявление
**Объём:** `strata-dagger` и комментарий в `strata-dagger-ksp`; 7 файлов и один удалённый

### Задача 1: Экран только через `@ScreenEntry`
- Создать: `strata-dagger/src/desktopTest/kotlin/io/github/nakulov/strata/dagger/graph/PlainTextView.kt` — View тестового приложения, показывает текст
- Создать: `strata-dagger/src/desktopTest/kotlin/io/github/nakulov/strata/dagger/graph/home/HomeEntry.kt` — объявление первого экрана
- Создать: `strata-dagger/src/desktopTest/kotlin/io/github/nakulov/strata/dagger/graph/home/HomeViewModel.kt` — его состояние
- Изменить: `strata-dagger/src/desktopTest/kotlin/io/github/nakulov/strata/dagger/graph/ResultsAppComponent.kt:10` — без `HomeScreenModule`
- Удалить: `strata-dagger/src/desktopTest/kotlin/io/github/nakulov/strata/dagger/graph/HomeScreenModule.kt` — экран, собранный руками
- Изменить: `strata-dagger/src/commonMain/kotlin/io/github/nakulov/strata/dagger/app/StrataApp.kt:12` — KDoc без рецепта с `@IntoSet`
- Изменить: `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/code/AppFile.kt:60` — комментарий про экраны, собранные руками
- Изменить: `strata-dagger/README.md:252` — без раздела про `AboutModule`

Поведение библиотеки не меняется: тестовое приложение переходит с экрана, собранного руками, на объявление. Проверяют это готовые спеки `ResultsEntrySpec` и `StackFactorySpec`.

- [x] 1. Тестовое приложение: первый экран — объявлением

`PlainTextView.kt`:
```kotlin
package io.github.nakulov.strata.dagger.graph

import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import io.github.nakulov.strata.dagger.fixture.SearchViewState
import io.github.nakulov.strata.screen.news.NoEvents
import io.github.nakulov.strata.screen.view.NoActions
import io.github.nakulov.strata.screen.view.StrataView
import javax.inject.Inject

// Показывает текст состояния и никому не сообщает, что создана.
class PlainTextView
@Inject constructor() : StrataView<SearchViewState, NoEvents, NoActions>() {

    @Composable
    override fun Content(state: SearchViewState, actions: NoActions) {
        BasicText(text = state.query)
    }
}
```

`HomeEntry.kt`:
```kotlin
package io.github.nakulov.strata.dagger.graph.home

import io.github.nakulov.strata.dagger.entry.ScreenEntry
import io.github.nakulov.strata.dagger.entry.createScreenEntry
import io.github.nakulov.strata.dagger.fixture.SearchRoute
import io.github.nakulov.strata.dagger.graph.PlainTextView

@ScreenEntry
internal val homeEntry = createScreenEntry<SearchRoute.Home, PlainTextView, HomeViewModel>()
```

`HomeViewModel.kt`:
```kotlin
package io.github.nakulov.strata.dagger.graph.home

import io.github.nakulov.strata.dagger.fixture.SearchViewState
import io.github.nakulov.strata.screen.news.NoEvents
import io.github.nakulov.strata.screen.news.NoNavigationRouter
import io.github.nakulov.strata.screen.view.NoActions
import io.github.nakulov.strata.screen.viewmodel.StrataViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject

class HomeViewModel
@Inject constructor() : StrataViewModel<SearchViewState, NoEvents, NoActions, NoNavigationRouter>(
    features = emptyList(),
    eventClass = NoEvents::class,
) {

    override val viewState: StateFlow<SearchViewState> = MutableStateFlow(SearchViewState(query = "Поиск"))

    override val actions: NoActions = NoActions
}
```

`ResultsAppComponent.kt`:
```diff
 @StrataApp
-@Component(modules = [StrataAppModule::class, HomeScreenModule::class])
+@Component(modules = [StrataAppModule::class])
 interface ResultsAppComponent {
```

Файл `HomeScreenModule.kt` удалить.

- [x] 2. Убрать рецепт из документации и комментария

`StrataApp.kt`:
```diff
  * из всех модулей, которые оно видит. Новый экран попадает в приложение без правки компонента. В одном пакете
  * такой компонент один.
  *
- * Экран, собранный руками, кладут в граф через `@Provides @IntoSet` с типом `ScreenFactory<*>`.
- *
  * ### Пример
```

`AppFile.kt`:
```diff
-// Экраны, собранные руками, лежат в компоненте приложения: Dagger сам складывает их с экранами этого компонента.
 private fun createStackComponent(component: ClassName, screenModules: List<ClassName>): TypeSpec {
```

`strata-dagger/README.md` — убрать пример с `AboutModule` целиком:
````diff
 - В одном пакете — один компонент с `@StrataApp`: `StrataAppModule` создаётся в пакете компонента.
 
-Экран, собранный руками, приложение кладёт в граф само:
-
-```kotlin
-@Module
-object AboutModule {
-
-    @Provides
-    @IntoSet
-    fun provideAbout(): ScreenFactory<*> {
-        return screen<AboutRoute> { _ -> AboutContent() }
-    }
-}
-```
-
-Модуль подключают рядом: `@Component(modules = [StrataAppModule::class, AboutModule::class])`.
-
 ## Граф в тесте
````

Там же, под таблицей ошибок сборки:
```diff
-Объявляют ViewModel в её же модуле. Если экран собран руками или одна ViewModel нужна нескольким модулям, убери у неё
-`@Inject` и создавай её в `@Provides`. ViewModel из `commonMain` объявляй тоже в `commonMain`: с объявлением только в
+Объявляют ViewModel в её же модуле. Если одна ViewModel нужна нескольким модулям, убери у неё `@Inject` и создавай её в
+`@Provides`. ViewModel из `commonMain` объявляй тоже в `commonMain`: с объявлением только в
 `androidMain` сборка desktop упадёт.
 
 При сборке не видно, и ошибка появится только при запуске, если:
 
 - модуль экрана не подключён к приложению совсем;
-- маршрут экрана, собранного руками, повторяет объявленный;
 - у экрана нет объявления, а у его ViewModel нет `@Inject`;
```

- [x] 3. Запустить `./gradlew :strata-dagger:desktopTest --tests '*ResultsEntrySpec*'` — `BUILD SUCCESSFUL`
- [x] 4. Запустить `./gradlew :strata-dagger:check :strata-dagger-ksp:check` — `BUILD SUCCESSFUL`
- [x] 5. Коммит — «Экран попадает в приложение только через объявление»

### Приёмка
- [x] Запустить `./gradlew :strata-dagger:check :strata-dagger-ksp:check` — `BUILD SUCCESSFUL`
- [x] В README и KDoc нет способа собрать экран руками: `grep -rn "IntoSet\|собранн" strata-dagger/README.md strata-dagger/src/commonMain` ничего не находит про экраны приложения

## PR 2: стек хранит Activity или окно
**Объём:** `strata-dagger`, `AppFile.kt`, магазин и проект пользователя; 20 файлов

### Задача 2: `getOrCreate` и `rememberStack`
- Создать: `strata-dagger/src/commonMain/kotlin/io/github/nakulov/strata/dagger/stack/Stack.kt` — метка стека
- Создать: `strata-dagger/src/commonMain/kotlin/io/github/nakulov/strata/dagger/stack/StackHolder.kt` — держит стек в хранилище владельца; вход: `StackHolder(stack: StrataStack)`
- Создать: `strata-dagger/src/commonMain/kotlin/io/github/nakulov/strata/dagger/stack/RememberStack.kt` — стек в Compose; вход: `rememberStack(factory: StackFactory<*>): StrataStack`
- Изменить: `strata-dagger/src/commonMain/kotlin/io/github/nakulov/strata/dagger/stack/MainStack.kt` — наследует `Stack`
- Изменить: `strata-dagger/src/commonMain/kotlin/io/github/nakulov/strata/dagger/stack/StackFactory.kt` — `getOrCreate(owner)` вместо `create()`
- Изменить: `strata-dagger/src/commonMain/kotlin/io/github/nakulov/strata/dagger/stack/StrataStack.kt` — конструктор `internal`
- Изменить: `strata-dagger/api/android/strata-dagger.api`, `strata-dagger/api/desktop/strata-dagger.api` — создаёт команда
- Изменить: `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/code/AppFile.kt:47` — созданный код отдаёт новую фабрику
- Изменить: `sample/dagger/app-android/src/main/kotlin/io/github/nakulov/strata/sample/dagger/app/android/LaunchActivity.kt:30`, `sample/dagger/app-desktop/src/main/kotlin/io/github/nakulov/strata/sample/dagger/app/desktop/ShopApp.kt` — берут стек у владельца
- Создать: `strata-dagger-gradle-test/project/app-desktop/src/main/kotlin/user/app/AppOwner.kt` — владелец стека без окна
- Изменить: `strata-dagger-gradle-test/project/app-desktop/src/main/kotlin/user/app/Main.kt:10`, `strata-dagger-gradle-test/src/test/kotlin/io/github/nakulov/strata/dagger/gradle/test/UserProjectSpecData.kt:188` — `getOrCreate`
- Создать: `strata-dagger/src/desktopTest/kotlin/io/github/nakulov/strata/dagger/fixture/CreateStackOwner.kt` — владелец для тестов
- Создать: `strata-dagger/src/desktopTest/kotlin/io/github/nakulov/strata/dagger/stack/RememberStackSpec.kt` — стек в Compose
- Изменить: `strata-dagger/src/desktopTest/kotlin/io/github/nakulov/strata/dagger/stack/StackFactorySpec.kt`, `strata-dagger/src/desktopTest/kotlin/io/github/nakulov/strata/dagger/graph/ResultsEntrySpecData.kt`, `strata-dagger-ksp/src/test/kotlin/io/github/nakulov/strata/dagger/ksp/app/AppGeneratorSpecData.kt` — новый способ
- Изменить: `strata-dagger/README.md:227` — как взять стек

Новый код: `getOrCreate` на старом коде не компилируется, красного прогона нет.

- [x] 1. Тесты: тот же владелец — тот же стек, другой владелец — новый; `rememberStack` отдаёт стек своего окна, а вне окна — ошибка с подсказкой; текст созданного кода

`CreateStackOwner.kt`:
```kotlin
package io.github.nakulov.strata.dagger.fixture

import androidx.compose.ui.InternalComposeUiApi
import androidx.compose.ui.platform.DefaultArchitectureComponentsOwner
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.enableSavedStateHandles

// Исключение KT-TEST-6: владелец окна для теста — как у окна CMP, своё хранилище ViewModel и SavedStateRegistry.
// Lifecycle без проверки потока — тест не на главном.
@OptIn(InternalComposeUiApi::class)
fun createStackOwner(): ViewModelStoreOwner {
    val owner = DefaultArchitectureComponentsOwner(enforceMainThread = false)
    owner.enableSavedStateHandles()
    return owner
}
```

`RememberStackSpec.kt`:
```kotlin
package io.github.nakulov.strata.dagger.stack

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.HostDefaultProvider
import androidx.compose.runtime.LocalHostDefaultProvider
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.runComposeUiTest
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner
import io.github.nakulov.kotestkit.shouldThrowWithMessageTest
import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.strata.dagger.fixture.createStackOwner
import io.github.nakulov.strata.dagger.graph.makeAppComponent
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.kotest.matchers.collections.shouldContainExactly
import io.mockk.every
import io.mockk.mockk

@OptIn(ExperimentalTestApi::class)
class RememberStackSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    val factory = makeAppComponent(probe = mockk()).getMainStack()
    val owner = createStackOwner()
    val stacks = mutableListOf<StrataStack>()
    val host = mockk<HostDefaultProvider>()

    given(name = "содержимое окна") {
        `when` {
            runComposeUiTest {
                setContent {
                    CompositionLocalProvider(LocalViewModelStoreOwner provides owner) {
                        stacks += rememberStack(factory)
                    }
                }
                waitForIdle()
            }
            then {
                stacks shouldContainExactly listOf(factory.getOrCreate(owner))
            }
        }
    }

    // Владельца по умолчанию даёт сама сцена теста: без него она — как содержимое вне окна.
    shouldThrowWithMessageTest<IllegalStateException>(
        message = "Нет LocalViewModelStoreOwner: вызови rememberStack внутри setContent у Activity или внутри Window",
    ) {
        every { host.getHostDefault<ViewModelStoreOwner?>(any()) } returns null
        runComposeUiTest {
            setContent {
                CompositionLocalProvider(LocalHostDefaultProvider provides host) {
                    rememberStack(factory)
                }
            }
            waitForIdle()
        }
    }
})
```

`StackFactorySpec.kt`:
```diff
-import io.github.nakulov.strata.dagger.graph.makeMainStack
+import io.github.nakulov.strata.dagger.fixture.createStackOwner
+import io.github.nakulov.strata.dagger.graph.makeAppComponent
 import io.kotest.core.spec.IsolationMode
@@
     isolationMode = IsolationMode.InstancePerRoot
 
-    val mainStack = makeMainStack(probe = mockk())
-    val screens = mainStack.create()
-        .screens
+    val component = makeAppComponent(probe = mockk())
+    val owner = createStackOwner()
+    val stack = component.getMainStack()
+        .getOrCreate(owner)
 
     shouldReturnTest(
-        expected = beTheSameInstanceAs(screens).invert(),
-        options = TestOptions(name = "каждый стек — со своим набором экранов"),
+        expected = beTheSameInstanceAs(stack),
+        options = TestOptions(name = "тот же владелец, новая фабрика — тот же стек"),
     ) {
-        mainStack.create()
-            .screens
+        component.getMainStack()
+            .getOrCreate(owner)
+    }
+
+    shouldReturnTest(
+        expected = beTheSameInstanceAs(stack).invert(),
+        options = TestOptions(name = "другой владелец — новый стек"),
+    ) {
+        component.getMainStack()
+            .getOrCreate(owner = createStackOwner())
     }
 })
```

`ResultsEntrySpecData.kt`:
```diff
 import io.github.nakulov.strata.dagger.fixture.SearchRoute
-import io.github.nakulov.strata.dagger.stack.MainStack
-import io.github.nakulov.strata.dagger.stack.StackFactory
+import io.github.nakulov.strata.dagger.fixture.createStackOwner
 import io.github.nakulov.strata.navigation.holder.NavigationHolder
@@
 fun makeResultsHolder(probe: PartsProbe, logger: StrataNavigationLogger): NavigationHolder {
-    val stack = makeMainStack(probe).create()
+    val stack = makeAppComponent(probe).getMainStack()
+        .getOrCreate(owner = createStackOwner())
     return testNavigationHolder(
@@
-fun makeMainStack(probe: PartsProbe): StackFactory<MainStack> {
+fun makeAppComponent(probe: PartsProbe): ResultsAppComponent {
     return DaggerResultsAppComponent.factory()
         .create(probe)
-        .getMainStack()
 }
```

`AppGeneratorSpecData.kt` — в обоих ожидаемых текстах, `APP_MODULE_CODE` и `CONTRACTS_APP_MODULE_CODE`, убрать импорт и заменить строку функции:
```diff
-import io.github.nakulov.strata.dagger.stack.StrataStack
@@
-  public fun provideMainStack(components: MainStackComponent.Factory): StackFactory<MainStack> = StackFactory { StrataStack(components.create().screens()) }
+  public fun provideMainStack(components: MainStackComponent.Factory): StackFactory<MainStack> = StackFactory(MainStack::class) { components.create().screens() }
```

- [x] 2. Код библиотеки

`Stack.kt`:
```kotlin
package io.github.nakulov.strata.dagger.stack

/**
 * Метка стека экранов. Стек называет интерфейс, который её наследует, реализовывать его не нужно.
 *
 * ### Пример
 * ```
 * interface FilterStack : Stack
 * ```
 */
public interface Stack
```

`MainStack.kt`:
```diff
 /**
- * Основной стек приложения. Интерфейс только называет стек в типе [StackFactory], реализовывать его не нужно.
+ * Основной стек приложения. В него попадают экраны, у которых стек не указан.
  */
-public interface MainStack
+public interface MainStack : Stack
```

`StackHolder.kt`:
```kotlin
package io.github.nakulov.strata.dagger.stack

import androidx.lifecycle.ViewModel

// Держит стек в хранилище Activity или окна: поворот его не пересоздаёт.
internal class StackHolder(
    val stack: StrataStack,
) : ViewModel()
```

`StackFactory.kt` — новое содержимое файла:
```kotlin
package io.github.nakulov.strata.dagger.stack

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import io.github.nakulov.strata.dagger.StrataDaggerGeneratedApi
import io.github.nakulov.strata.navigation.screen.ScreenFactory
import kotlin.reflect.KClass

private const val STACK_KEY_PREFIX = "strata.dagger.stack."

/**
 * Даёт стек [STACK]. Фабрику даёт компонент приложения с `@StrataApp`.
 *
 * ### Как работает
 * У Activity или окна стек один. Поворот его не пересоздаёт, а закрытие Activity или окна отпускает. Другое окно
 * получает свой стек.
 *
 * ### Пример
 * ```
 * class MainActivity : ComponentActivity() {
 *
 *     private val screens: Screens by lazy {
 *         appComponent.getMainStack()
 *             .getOrCreate(owner = this)
 *             .screens
 *     }
 * }
 * ```
 *
 * @param STACK какой стек создаётся, например [MainStack]
 * @param stackClass класс стека: по его имени стек находят в хранилище владельца
 * @param factoriesSupplier создаёт экраны стека; вызывается один раз на стек
 */
public class StackFactory<STACK : Stack>
@StrataDaggerGeneratedApi
public constructor(
    private val stackClass: KClass<STACK>,
    private val factoriesSupplier: () -> Set<ScreenFactory<*>>,
) {

    /**
     * Даёт стек владельца [owner]. Первый вызов создаёт стек, следующие возвращают его же.
     *
     * @param owner Activity или окно, вместе с которым живёт стек
     * @return стек с готовым набором экранов
     */
    public fun getOrCreate(owner: ViewModelStoreOwner): StrataStack {
        val factory = viewModelFactory {
            initializer { createHolder() }
        }
        val provider = ViewModelProvider.create(owner, factory)
        val holder = provider[STACK_KEY_PREFIX + stackClass.qualifiedName, StackHolder::class]
        return holder.stack
    }

    private fun createHolder(): StackHolder {
        val stack = StrataStack(factories = factoriesSupplier())
        return StackHolder(stack)
    }
}
```

`StrataStack.kt`:
```diff
 package io.github.nakulov.strata.dagger.stack
 
-import io.github.nakulov.strata.dagger.StrataDaggerGeneratedApi
 import io.github.nakulov.strata.navigation.screen.ScreenFactory
 import io.github.nakulov.strata.navigation.screen.Screens
 
 /**
- * Один стек экранов. Его создаёт [StackFactory].
+ * Один стек экранов. Его даёт [StackFactory].
  *
  * ### Пример
  * ```
- * val stack = appComponent.getMainStack()
- *     .create()
+ * val stack = rememberStack(appComponent.getMainStack())
  * val screens = stack.screens
  * ```
- *
- * @param factories описания экранов, по одному на класс маршрута
- * @throws IllegalArgumentException если два экрана открываются одним маршрутом
  */
 public class StrataStack
-@StrataDaggerGeneratedApi
-public constructor(
+internal constructor(
     factories: Set<ScreenFactory<*>>,
 ) {
```

`RememberStack.kt`:
```kotlin
package io.github.nakulov.strata.dagger.stack

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner

private const val NO_OWNER =
    "Нет LocalViewModelStoreOwner: вызови rememberStack внутри setContent у Activity или внутри Window"

/**
 * Даёт стек окна, в котором вызвана. Повторный вызов в том же окне возвращает тот же стек.
 *
 * ### Когда
 * Экраны рисует Compose без своей Activity, например окно desktop. В Activity стек берут через
 * [StackFactory.getOrCreate].
 *
 * ### Пример
 * ```
 * val stack = rememberStack(appComponent.getMainStack())
 * val holder = rememberNavigationHolder(stack.screens, start = SearchRoute, logger = logger)
 * StrataNavHost(holder)
 * ```
 *
 * @param factory фабрика стека из компонента приложения
 * @return стек этого окна
 * @throws IllegalStateException если вызвана вне Activity и окна
 */
@Composable
public fun rememberStack(factory: StackFactory<*>): StrataStack {
    val owner = checkNotNull(LocalViewModelStoreOwner.current) { NO_OWNER }
    return factory.getOrCreate(owner)
}
```

`AppFile.kt`:
```diff
         .addStatement(
-            format = "return·%T·{·%T(${EntryNames.COMPONENTS}.${EntryNames.CREATE}().$SCREENS())·}",
+            format = "return·%T(%T::class)·{·${EntryNames.COMPONENTS}.${EntryNames.CREATE}().$SCREENS()·}",
             StrataNames.stackFactory,
-            StrataNames.strataStack,
+            StrataNames.mainStack,
         )
```

- [x] 3. Перевести на новый способ магазин и проект пользователя

`LaunchActivity.kt`:
```diff
             .getMainStack()
-            .create()
+            .getOrCreate(owner = this)
             .screens
```

`ShopApp.kt`:
```diff
 import androidx.compose.runtime.Composable
-import androidx.compose.runtime.remember
+import io.github.nakulov.strata.dagger.stack.rememberStack
 import io.github.nakulov.strata.navigation.host.StrataNavHost
 import io.github.nakulov.strata.navigation.host.rememberNavigationHolder
 import io.github.nakulov.strata.sample.dagger.home.main.router.HomeRoute
 
-// Содержимое окна магазина. Каждый create() даёт новый стек, поэтому экраны окна помнит remember.
+// Содержимое окна магазина. Стек хранит окно: у каждого окна он свой.
 @Composable
 internal fun ShopApp(component: AppComponent) {
-    val screens = remember {
-        component.getMainStack()
-            .create()
-            .screens
-    }
-    StrataNavHost(rememberNavigationHolder(screens, HomeRoute))
+    val stack = rememberStack(component.getMainStack())
+    StrataNavHost(rememberNavigationHolder(stack.screens, HomeRoute))
 }
```

`AppOwner.kt`:
```kotlin
package user.app

import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner

// Владелец стека вместо окна: приложение ничего не показывает.
class AppOwner : ViewModelStoreOwner {

    override val viewModelStore = ViewModelStore()
}
```

`Main.kt` проекта пользователя и `SESSION_MAIN_CODE` в `UserProjectSpecData.kt` — одна и та же правка:
```diff
         .getMainStack()
-        .create()
-        .screens
+        .getOrCreate(AppOwner())
```

- [x] 4. README `strata-dagger`
````diff
-Каждый `create()` даёт новый стек, поэтому его экраны хранят. В Activity:
+Стек хранит его владелец — Activity или окно: повторный вызов отдаёт тот же стек, поворот его не меняет. В Activity:
 
 ```kotlin
 private val screens: Screens by lazy {
     appComponent.getMainStack()
-        .create()
+        .getOrCreate(owner = this)
         .screens
 }
 ```
 
-В окне desktop:
+В Compose, например в окне desktop:
 
 ```kotlin
-val screens = remember {
-    appComponent.getMainStack()
-        .create()
-        .screens
-}
+val stack = rememberStack(appComponent.getMainStack())
+StrataNavHost(rememberNavigationHolder(stack.screens, SearchRoute))
 ```
@@
 - В одном пакете — один компонент с `@StrataApp`: `StrataAppModule` создаётся в пакете компонента.
+- `getOrCreate` вызывают в главном потоке.
````

- [x] 5. Запустить `./gradlew :strata-dagger:updateKotlinAbi` — `BUILD SUCCESSFUL`; в `api/*/strata-dagger.api` появились `Stack`, `RememberStackKt` и `StackFactory.getOrCreate`, пропал `StackFactory.create`
- [x] 6. Запустить `./gradlew :strata-dagger:desktopTest --tests '*StackFactorySpec*' --tests '*RememberStackSpec*'` — `BUILD SUCCESSFUL`
- [x] 7. Запустить `./gradlew :strata-dagger:check :strata-dagger-ksp:check :sample:dagger:app-desktop:check :sample:dagger:app-android:check` — `BUILD SUCCESSFUL`
- [x] 8. Коммит — «Стек хранит Activity или окно»

### Приёмка
- [x] Запустить `./gradlew :strata-dagger:check :strata-dagger-ksp:check :strata-dagger-gradle-test:check :sample:dagger:app-desktop:check :sample:dagger:app-android:check` — `BUILD SUCCESSFUL`
- [x] Два вызова `getOrCreate` у одного владельца дают один стек, у разных — разные: `StackFactorySpec`
- [x] `rememberStack` вне окна называет причину: `RememberStackSpec`
- [x] Публичного `create()` и конструктора `StrataStack` в `api/*/strata-dagger.api` нет

## PR 3: общий объект живёт вместе со стеком
**Объём:** `strata-dagger`, компонент стека в `strata-dagger-ksp`, проект пользователя; 18 файлов

### Задача 3: `StackLifecycle`
- Создать: `strata-dagger/src/commonMain/kotlin/io/github/nakulov/strata/dagger/stack/StackLifecycle.kt` — сообщает о закрытии стека; вход: `onClose(closeAction: () -> Unit)`, `internal close()`
- Создать: `strata-dagger/src/desktopTest/kotlin/io/github/nakulov/strata/dagger/stack/StackLifecycleSpec.kt`, `StackLifecycleSpecData.kt` — порядок, один раз, подписка на закрытый
- Изменить: `strata-dagger/src/desktopTest/kotlin/io/github/nakulov/strata/dagger/graph/PartsProbe.kt` — `onReleased`
- Изменить: `strata-dagger/api/android/strata-dagger.api`, `strata-dagger/api/desktop/strata-dagger.api` — создаёт команда

- [x] 1. Тест: два подписчика вызваны по порядку и один раз; подписка на закрытый стек срабатывает сразу; ошибка подписчика не прячется

`PartsProbe.kt`:
```diff
-// Кому части экрана сообщают, что созданы: в спеке — мок.
+// Кому части экрана и общие объекты сообщают, что созданы и отпущены: в спеке — мок.
 interface PartsProbe {
 
     fun onCreated(part: String)
+
+    fun onReleased(part: String)
 }
```

`StackLifecycleSpecData.kt`:
```kotlin
package io.github.nakulov.strata.dagger.stack

const val FIRST_PART = "первый"
const val SECOND_PART = "второй"
const val CLOSE_ERROR = "сеанс не закрылся"
```

`StackLifecycleSpec.kt`:
```kotlin
package io.github.nakulov.strata.dagger.stack

import io.github.nakulov.kotestkit.shouldThrowWithMessageTest
import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.strata.dagger.StrataDaggerGeneratedApi
import io.github.nakulov.strata.dagger.graph.PartsProbe
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.mockk.mockk
import io.mockk.verifySequence

@OptIn(StrataDaggerGeneratedApi::class)
class StackLifecycleSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    val probe = mockk<PartsProbe>(relaxUnitFun = true)
    val lifecycle = StackLifecycle()

    given(name = "два подписчика, стек закрыт дважды") {
        lifecycle.onClose { probe.onReleased(FIRST_PART) }
        lifecycle.onClose { probe.onReleased(SECOND_PART) }
        `when` {
            lifecycle.close()
            lifecycle.close()
            then {
                verifySequence {
                    probe.onReleased(FIRST_PART)
                    probe.onReleased(SECOND_PART)
                }
            }
        }
    }

    given(name = "подписка на закрытый стек") {
        lifecycle.close()
        `when` {
            lifecycle.onClose { probe.onReleased(FIRST_PART) }
            then {
                verifySequence { probe.onReleased(FIRST_PART) }
            }
        }
    }

    // Ошибку подписчика стек не прячет: приложение падает на ней, а не живёт с незакрытым объектом.
    shouldThrowWithMessageTest<IllegalStateException>(message = CLOSE_ERROR) {
        lifecycle.onClose { error(CLOSE_ERROR) }
        lifecycle.close()
    }
})
```

- [x] 2. Минимальный код

`StackLifecycle.kt`:
```kotlin
package io.github.nakulov.strata.dagger.stack

import io.github.nakulov.strata.dagger.StrataDaggerGeneratedApi

/**
 * Сообщает общему объекту стека, что стек закрыт. Объект получает его через `@Inject`.
 *
 * ### Как работает
 * Стек закрыт, когда закрыты его Activity или окно. Поворот стек не закрывает. Подписчики вызываются после того, как
 * отпущены все экраны стека, в порядке подписки и один раз. При убийстве процесса они не вызываются.
 *
 * ### Пример
 * ```
 * @StackScope
 * class SearchSession
 * @Inject constructor(
 *     lifecycle: StackLifecycle,
 *     connection: SearchConnection,
 * ) {
 *
 *     init {
 *         lifecycle.onClose { connection.close() }
 *     }
 * }
 * ```
 */
public class StackLifecycle
@StrataDaggerGeneratedApi
public constructor() {

    private val closeActions = mutableListOf<() -> Unit>()

    private var isClosed = false

    /**
     * Подписывает на закрытие стека. Вызывается на главном потоке.
     *
     * ### Пример
     * ```
     * lifecycle.onClose { connection.close() }
     * ```
     *
     * @param closeAction что сделать при закрытии; если стек уже закрыт, вызывается сразу
     */
    public fun onClose(closeAction: () -> Unit) {
        if (isClosed) {
            closeAction()
        } else {
            closeActions += closeAction
        }
    }

    internal fun close() {
        isClosed = true
        closeActions.forEach { closeAction -> closeAction() }
        closeActions.clear()
    }
}
```

- [x] 3. Запустить `./gradlew :strata-dagger:updateKotlinAbi` — `BUILD SUCCESSFUL`; в `api/*/strata-dagger.api` появился `StackLifecycle`
- [x] 4. Запустить `./gradlew :strata-dagger:desktopTest --tests '*StackLifecycleSpec*'` — `BUILD SUCCESSFUL`
- [x] 5. Запустить `./gradlew :strata-dagger:check` — `BUILD SUCCESSFUL`
- [x] 6. Коммит — «StackLifecycle сообщает о закрытии стека»

### Задача 4: `@StackScope` и закрытие после экранов
- Создать: `strata-dagger/src/commonMain/kotlin/io/github/nakulov/strata/dagger/stack/StackScope.kt` — один объект на стек
- Изменить: `strata-dagger/src/commonMain/kotlin/io/github/nakulov/strata/dagger/stack/StackHolder.kt` — закрывает `StackLifecycle`; вход: `StackHolder(stack, lifecycle)`
- Изменить: `strata-dagger/src/commonMain/kotlin/io/github/nakulov/strata/dagger/stack/StackFactory.kt:34` — `factoriesFunction: (StackLifecycle) -> Set<ScreenFactory<*>>`
- Изменить: `strata-dagger/src/commonMain/kotlin/io/github/nakulov/strata/dagger/container/ContainerStacks.kt:13` — KDoc: виден граф стека
- Изменить: `strata-dagger/api/android/strata-dagger.api`, `strata-dagger/api/desktop/strata-dagger.api` — создаёт команда
- Изменить: `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/code/AppFile.kt`, `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/code/StrataNames.kt:32`, `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/symbol/StrataTypes.kt:12` — компонент стека со `@StackScope` и `StackLifecycle`
- Создать: `strata-dagger/src/desktopTest/kotlin/io/github/nakulov/strata/dagger/stack/StackHolderSpec.kt` — порядок закрытия
- Изменить: `strata-dagger-ksp/src/test/kotlin/io/github/nakulov/strata/dagger/ksp/app/AppGeneratorSpecData.kt` — текст созданного кода
- Изменить: `strata-dagger-gradle-test/project/app-desktop/src/main/kotlin/user/app/Main.kt`, `strata-dagger-gradle-test/src/test/kotlin/io/github/nakulov/strata/dagger/gradle/test/UserProjectSpecData.kt:177` — фабрика компонента стека принимает `StackLifecycle`
- Изменить: `strata-dagger/README.md` — раздел «Общие объекты стека»

Новый код: спека передаёт в `StackHolder` второй параметр и на старом коде не компилируется, красного прогона нет.

- [x] 1. Тесты: подписчик вызван после экранов; текст созданного кода

`StackHolderSpec.kt`:
```kotlin
package io.github.nakulov.strata.dagger.stack

import androidx.lifecycle.ViewModelStore
import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.strata.dagger.StrataDaggerGeneratedApi
import io.github.nakulov.strata.dagger.graph.PartsProbe
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.mockk.mockk
import io.mockk.verifySequence
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain

@OptIn(StrataDaggerGeneratedApi::class, ExperimentalCoroutinesApi::class)
class StackHolderSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot
    val dispatcher = StandardTestDispatcher()
    Dispatchers.setMain(dispatcher)
    afterSpec { Dispatchers.resetMain() }

    val probe = mockk<PartsProbe>(relaxUnitFun = true)
    val lifecycle = StackLifecycle()
    val store = ViewModelStore()

    // Подписчик ждёт следующей задачи главного потока: к ней хранилище отпустило и экраны.
    given(name = "хранилище отпустило стек") {
        lifecycle.onClose { probe.onReleased(FIRST_PART) }
        store.put(key = "stack", viewModel = StackHolder(stack = mockk(), lifecycle = lifecycle))
        `when` {
            store.clear()
            probe.onReleased(SECOND_PART)
            dispatcher.scheduler
                .runCurrent()
            then {
                verifySequence {
                    probe.onReleased(SECOND_PART)
                    probe.onReleased(FIRST_PART)
                }
            }
        }
    }
})
```

`AppGeneratorSpecData.kt` — в обоих ожидаемых текстах, `APP_MODULE_CODE` и `CONTRACTS_APP_MODULE_CODE`, одинаково:
```diff
+import dagger.BindsInstance
 import dagger.Module
@@
 import io.github.nakulov.strata.dagger.stack.StackFactory
+import io.github.nakulov.strata.dagger.stack.StackLifecycle
+import io.github.nakulov.strata.dagger.stack.StackScope
 import io.github.nakulov.strata.navigation.screen.ScreenFactory
@@
-  public fun provideMainStack(components: MainStackComponent.Factory): StackFactory<MainStack> = StackFactory(MainStack::class) { components.create().screens() }
+  public fun provideMainStack(components: MainStackComponent.Factory): StackFactory<MainStack> = StackFactory(MainStack::class) { lifecycle -> components.create(lifecycle).screens() }
@@
 ])
+@StackScope
 internal interface MainStackComponent {
@@
-    public fun create(): MainStackComponent
+    public fun create(@BindsInstance lifecycle: StackLifecycle): MainStackComponent
```

- [x] 2. Код библиотеки

`StackScope.kt`:
```kotlin
package io.github.nakulov.strata.dagger.stack

import javax.inject.Scope

/**
 * Один объект на стек. Его получают все экраны этого стека.
 *
 * ### Когда
 * Один и тот же объект нужен нескольким экранам стека, например общий сеанс. На View, ViewModel, Router и свой класс
 * экрана не ставится: они принадлежат одному экрану.
 *
 * ### Как работает
 * Объект создаётся, когда его впервые попросят, и живёт до закрытия Activity или окна. Поворот его не пересоздаёт.
 * После убийства процесса он создаётся с нуля. Другое окно получает свой объект.
 *
 * ### Пример
 * ```
 * @StackScope
 * class SearchSession
 * @Inject constructor()
 * ```
 */
@Scope
@Retention(AnnotationRetention.RUNTIME)
public annotation class StackScope
```

`StackHolder.kt` — новое содержимое файла:
```kotlin
package io.github.nakulov.strata.dagger.stack

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

// Держит стек в хранилище Activity или окна: поворот его не пересоздаёт.
internal class StackHolder(
    val stack: StrataStack,
    private val lifecycle: StackLifecycle,
) : ViewModel() {

    // Хранилище отпускает ViewModel в порядке создания, а стек создан раньше экранов. Main, а не Main.immediate:
    // подписчики ждут следующей задачи главного потока, когда хранилище уже отпустило и экраны.
    override fun onCleared() {
        CoroutineScope(Dispatchers.Main).launch { lifecycle.close() }
    }
}
```

`StackFactory.kt`:
```diff
- * @param factoriesSupplier создаёт экраны стека; вызывается один раз на стек
+ * @param factoriesFunction создаёт экраны стека; вызывается один раз на стек
  */
 public class StackFactory<STACK : Stack>
 @StrataDaggerGeneratedApi
 public constructor(
     private val stackClass: KClass<STACK>,
-    private val factoriesSupplier: () -> Set<ScreenFactory<*>>,
+    private val factoriesFunction: (StackLifecycle) -> Set<ScreenFactory<*>>,
 ) {
@@
+    @OptIn(StrataDaggerGeneratedApi::class)
     private fun createHolder(): StackHolder {
-        val stack = StrataStack(factories = factoriesSupplier())
-        return StackHolder(stack)
+        val lifecycle = StackLifecycle()
+        val stack = StrataStack(factories = factoriesFunction(lifecycle))
+        return StackHolder(stack, lifecycle)
     }
```

`ContainerStacks.kt`:
```diff
- * Dagger создаёт объект вместе с набором экранов, раньше самого контейнера. Поэтому ему доступно только то, что есть в
- * графе приложения: ни данных из `paramsFunction`, ни модулей из [io.github.nakulov.strata.dagger.entry.ScreenEntry].
- * Состояние в нём не хранят: после поворота объект может быть другим.
+ * Dagger создаёт объект вместе с набором экранов, раньше самого контейнера. Поэтому ему доступны граф приложения и
+ * общие объекты своего [стека][io.github.nakulov.strata.dagger.stack.Stack], но не данные из `paramsFunction` и не
+ * модули из [io.github.nakulov.strata.dagger.entry.ScreenEntry]. Состояние в нём не хранят: у навигации и у фичи
+ * объекты разные.
```

- [x] 3. Код процессора

`StrataTypes.kt`:
```diff
     const val SCREEN_SCOPE = "io.github.nakulov.strata.dagger.scope.ScreenScope"
+    const val STACK_SCOPE = "io.github.nakulov.strata.dagger.stack.StackScope"
 }
```

`StrataNames.kt`:
```diff
     val stackFactory = ClassName(DAGGER_STACK, "StackFactory")
-    val strataStack = ClassName(DAGGER_STACK, "StrataStack")
+    val stackLifecycle = ClassName(DAGGER_STACK, "StackLifecycle")
+    val stackScope = ClassName.bestGuess(StrataTypes.STACK_SCOPE)
     val noScreensModule = ClassName(DAGGER_STACK, "NoScreensModule")
```

`AppFile.kt`:
```diff
 private const val SCREENS = "screens"
+private const val LIFECYCLE = "lifecycle"
@@
         .addStatement(
-            format = "return·%T(%T::class)·{·${EntryNames.COMPONENTS}.${EntryNames.CREATE}().$SCREENS()·}",
+            format = "return·%T(%T::class)·{·$LIFECYCLE·->·" +
+                "${EntryNames.COMPONENTS}.${EntryNames.CREATE}($LIFECYCLE).$SCREENS()·}",
             StrataNames.stackFactory,
             StrataNames.mainStack,
         )
@@
         result = SCREENS to SET.parameterizedBy(screenFactory),
     )
-    return stackComponent.addType(createFactory(component, instances = emptyList()))
+    val instances = listOf(LIFECYCLE to StrataNames.stackLifecycle)
+    return stackComponent.addAnnotation(StrataNames.stackScope)
+        .addType(createFactory(component, instances))
         .build()
 }
```

- [x] 4. Проект пользователя: фабрика компонента стека принимает `StackLifecycle`

`Main.kt`:
```diff
+import io.github.nakulov.strata.dagger.StrataDaggerGeneratedApi
+import io.github.nakulov.strata.dagger.stack.StackLifecycle
 import io.github.nakulov.strata.navigation.contract.createRoute
 
 // Граф создаётся по-настоящему: набор экранов собирается без ошибки о повторе маршрута. Маршруты набора и маршрут
 // контракта сравнивает тест.
+@OptIn(StrataDaggerGeneratedApi::class)
 fun main() {
@@
     routes.stackComponents()
-        .create()
+        .create(StackLifecycle())
         .screens()
```

`UserProjectSpecData.kt`, `SESSION_MAIN_CODE`:
```diff
 private const val SESSION_MAIN_CODE = """package user.app
 
+import io.github.nakulov.strata.dagger.StrataDaggerGeneratedApi
+import io.github.nakulov.strata.dagger.stack.StackLifecycle
 import io.github.nakulov.strata.navigation.contract.createRoute
 
+@OptIn(StrataDaggerGeneratedApi::class)
 fun main() {
@@
     routes.getStackComponents()
-        .create()
+        .create(StackLifecycle())
         .screens()
```

- [x] 5. README `strata-dagger`

В разделе про контейнер:
```diff
-- `HomeStacks` создаётся раньше контейнера и видит только граф приложения: ни данных из `paramsFunction`, ни модулей из
-  `@ScreenEntry`. Маршрут контейнера приходит параметром.
+- `HomeStacks` создаётся раньше контейнера. Он видит граф приложения и [общие объекты](#общие-объекты-стека) своего
+  стека, но не данные из `paramsFunction` и не модули из `@ScreenEntry`. Маршрут контейнера приходит параметром.
```

Новый раздел — перед «Граф в тесте»:
````markdown
## Общие объекты стека

Объект, один на все экраны стека, помечают `@StackScope`. Например, сеанс поиска с сервером:

```kotlin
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

Любой экран стека получает его через `@Inject`. Объект создаётся, когда его впервые попросят, и у каждого окна он свой.

`onClose` вызывается один раз, когда закрыты Activity или окно, и уже после экранов: их фичи не обратятся к закрытому
объекту. Поворот его не вызывает, убийство процесса — тоже. Стек уже закрыт — действие выполнится сразу.

- После убийства процесса объект создаётся с нуля: он должен уметь начать заново. Важное сохраняет фича через `Saver`,
  а не `onClose`.
- Объект не держит Activity и её `Context`: он переживает поворот, а Activity — нет.
- Данные одного экрана в общий объект не кладут: ими владеет фича экрана.
- Экран на `onClose` не подписывается: он остался бы в памяти до закрытия стека. Своё он освобождает во ViewModel.
- Объект, один на всё приложение, помечают `@Singleton`.
````

В конец файла, после строки про `@ScreenScope`:
```markdown

[Общие объекты стека](#общие-объекты-стека) живут дольше: закрытый экран их не отпускает, их отпускает закрытие Activity
или окна.
```

- [x] 6. Запустить `./gradlew :strata-dagger:updateKotlinAbi` — `BUILD SUCCESSFUL`; в `api/*/strata-dagger.api` появился `StackScope`
- [x] 7. Запустить `./gradlew :strata-dagger:desktopTest --tests '*StackHolderSpec*'` — `BUILD SUCCESSFUL`
- [x] 8. Запустить `./gradlew :strata-dagger:check :strata-dagger-ksp:check` — `BUILD SUCCESSFUL`
- [x] 9. Коммит — «Общий объект живёт вместе со стеком»

### Приёмка
- [x] Запустить `./gradlew :strata-dagger:check :strata-dagger-ksp:check :strata-dagger-gradle-test:check :sample:dagger:app-desktop:check` — `BUILD SUCCESSFUL`
- [x] Подписчик `onClose` вызывается после экранов и один раз: `StackHolderSpec`, `StackLifecycleSpec`

## PR 4: экран объявляют в своём стеке
**Объём:** `strata-dagger` (аннотации), `strata-dagger-ksp`, исключения покрытия; 20 файлов

### Задача 5: `@ScreenEntry(stack = …)` и компонент на стек
- Изменить: `strata-dagger/src/commonMain/kotlin/io/github/nakulov/strata/dagger/entry/ScreenEntry.kt:25` — параметр `stack`
- Изменить: `strata-dagger/src/commonMain/kotlin/io/github/nakulov/strata/dagger/index/ModuleIndex.kt:20` — параметр `stack`
- Изменить: `strata-dagger/api/android/strata-dagger.api`, `strata-dagger/api/desktop/strata-dagger.api` — создаёт команда
- Создать: `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/symbol/GetArgument.kt` — аргумент аннотации по имени; вход: `KSAnnotation.getArgument(name: String): Any?`
- Создать: `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/entry/EntryStackReader.kt` — читает стек объявления; вход: `read(property): KSClassDeclaration?`
- Создать: `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/code/AppStack.kt` — стек приложения для созданного кода
- Создать: `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/app/CreateAppStacks.kt` — раскладывает экраны по стекам; вход: `createAppStacks(screens: Set<IndexedScreen>): List<AppStack>`
- Изменить: `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/route/RouteEntry.kt:8` — поле `stack`
- Изменить: `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/entry/EntryModulesReader.kt:16`, `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/entry/ScreenEntryReader.kt:39` — читают аргументы по имени
- Изменить: `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/code/IndexFile.kt:19`, `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/index/IndexReader.kt:32` — стек в указателе
- Изменить: `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/code/AppFile.kt`, `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/app/AppGenerator.kt:98` — компонент на каждый стек
- Изменить: `build-logic/convention/src/main/kotlin/strata.generated.gradle.kts:35` — созданный код любого стека вне покрытия
- Создать: `strata-dagger-ksp/src/test/kotlin/io/github/nakulov/strata/dagger/ksp/app/CreateAppStacksSpec.kt`, `CreateAppStacksSpecData.kt` — приложение с двумя стеками
- Изменить: `strata-dagger-ksp/src/test/kotlin/io/github/nakulov/strata/dagger/ksp/ScreenEntryProcessorSpecData.kt:257`, `strata-dagger-ksp/src/test/kotlin/io/github/nakulov/strata/dagger/ksp/app/AppGeneratorSpecData.kt:70` — текст созданного кода

- [x] 1. Падающий тест: модуль и приложение с двумя стеками собираются; два стека с одним именем не мешают друг другу

`CreateAppStacksSpec.kt`:
```kotlin
package io.github.nakulov.strata.dagger.ksp.app

import io.github.nakulov.kotestkit.TestOptions
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.strata.dagger.ksp.SCREEN_CODE
import io.github.nakulov.strata.dagger.ksp.fixture.compileEntry
import io.github.nakulov.strata.dagger.ksp.fixture.compileWithLibrary
import io.github.nakulov.strata.dagger.ksp.makeCompiled
import io.kotest.core.spec.style.BehaviorSpec

class CreateAppStacksSpec : BehaviorSpec({
    // Модуль со своим стеком, подключённый к приложению.
    val library = compileEntry(SCREEN_CODE, STACK_LIBRARY_CODE)

    shouldReturnTest(expected = makeCompiled(), options = TestOptions(name = "модуль со стеком собирается")) {
        library.outcome
    }

    given(name = "приложение с двумя стеками") {
        val app = compileWithLibrary(library, makeTwoStacksApp())
        shouldReturnTest(expected = makeCompiled(), options = TestOptions(name = "собирается с Dagger")) {
            app.outcome
        }
        shouldReturnTest(expected = TWO_STACKS_MODULE_CODE, options = TestOptions(name = "текст StrataAppModule")) {
            app.files["StrataAppModule.kt"]
        }
    }

    shouldReturnTest(
        expected = makeCompiled(),
        options = TestOptions(name = "два стека с одним именем в разных пакетах"),
    ) {
        compileWithLibrary(library, makeSameNameStacksApp()).outcome
    }
})
```

`CreateAppStacksSpecData.kt`:
```kotlin
package io.github.nakulov.strata.dagger.ksp.app

import io.github.nakulov.strata.dagger.ksp.VIEW_MODEL_CODE

// Стек с общим объектом: экран SearchRoute объявлен в нём.
const val STACK_LIBRARY_CODE = """
package search

import io.github.nakulov.strata.dagger.entry.*
import io.github.nakulov.strata.dagger.stack.*
import javax.inject.Inject

interface FilterStack : Stack

@StackScope
class FilterSession @Inject constructor(lifecycle: StackLifecycle)

@ScreenEntry(stack = FilterStack::class)
internal val searchEntry = createScreenEntry<SearchRoute, SearchView, SearchViewModel>()
$VIEW_MODEL_CODE"""

const val TWO_STACKS_MODULE_CODE = """@file:OptIn(StrataDaggerGeneratedApi::class)

package app

import dagger.BindsInstance
import dagger.Module
import dagger.Provides
import dagger.Subcomponent
import io.github.nakulov.strata.dagger.StrataDaggerGeneratedApi
import io.github.nakulov.strata.dagger.stack.MainStack
import io.github.nakulov.strata.dagger.stack.NoScreensModule
import io.github.nakulov.strata.dagger.stack.StackFactory
import io.github.nakulov.strata.dagger.stack.StackLifecycle
import io.github.nakulov.strata.dagger.stack.StackScope
import io.github.nakulov.strata.navigation.screen.ScreenFactory
import kotlin.OptIn
import kotlin.collections.Set
import search.FilterStack
import search.SearchEntryModule

@Module(subcomponents = [
  MainStackComponent::class,
  FilterStackComponent::class,
])
internal object StrataAppModule {
  @Provides
  public fun provideMainStack(components: MainStackComponent.Factory): StackFactory<MainStack> = StackFactory(MainStack::class) { lifecycle -> components.create(lifecycle).screens() }

  @Provides
  public fun provideFilterStack(components: FilterStackComponent.Factory): StackFactory<FilterStack> = StackFactory(FilterStack::class) { lifecycle -> components.create(lifecycle).screens() }
}

@Subcomponent(modules = [
  NoScreensModule::class,
  MainEntryModule::class,
])
@StackScope
internal interface MainStackComponent {
  public fun screens(): Set<ScreenFactory<*>>

  @Subcomponent.Factory
  public interface Factory {
    public fun create(@BindsInstance lifecycle: StackLifecycle): MainStackComponent
  }
}

@Subcomponent(modules = [
  NoScreensModule::class,
  TitleEntryModule::class,
  SearchEntryModule::class,
])
@StackScope
internal interface FilterStackComponent {
  public fun screens(): Set<ScreenFactory<*>>

  @Subcomponent.Factory
  public interface Factory {
    public fun create(@BindsInstance lifecycle: StackLifecycle): FilterStackComponent
  }
}
"""

fun makeTwoStacksApp(): String {
    return makeStacksApp(
        functions = "fun getFilterStack(): StackFactory<FilterStack>",
        code = """
        class TitleView @Inject constructor(val session: FilterSession) :
            StrataView<SearchViewState, NoEvents, NoActions>() {
            @Composable
            override fun Content(state: SearchViewState, actions: NoActions) = Unit
        }
        object MainRoute : Route
        object TitleRoute : Route

        @ScreenEntry
        internal val mainEntry = createScreenEntry<MainRoute, SearchView, SearchViewModel>()

        @ScreenEntry(stack = FilterStack::class)
        internal val titleEntry = createScreenEntry<TitleRoute, TitleView, SearchViewModel>()
        """,
    )
}

fun makeSameNameStacksApp(): String {
    return makeStacksApp(
        functions = """
            fun getFilterStack(): StackFactory<search.FilterStack>
            fun getOwnFilterStack(): StackFactory<app.FilterStack>
        """,
        code = """
        interface FilterStack : Stack
        object MainRoute : Route

        @ScreenEntry(stack = app.FilterStack::class)
        internal val mainEntry = createScreenEntry<MainRoute, SearchView, SearchViewModel>()
        """,
    )
}

private fun makeStacksApp(code: String, functions: String): String {
    return """
        package app

        import androidx.compose.runtime.Composable
        import dagger.Component
        import io.github.nakulov.strata.dagger.app.StrataApp
        import io.github.nakulov.strata.dagger.entry.*
        import io.github.nakulov.strata.dagger.stack.*
        import io.github.nakulov.strata.navigation.Route
        import io.github.nakulov.strata.screen.news.*
        import io.github.nakulov.strata.screen.view.*
        import javax.inject.Inject
        import search.*

        @StrataApp
        @Component(modules = [StrataAppModule::class])
        interface AppComponent {
            fun getMainStack(): StackFactory<MainStack>
            $functions
        }
        $code
    """
}
```

`ScreenEntryProcessorSpecData.kt`, `INDEX_CODE`:
```diff
 import io.github.nakulov.strata.dagger.StrataDaggerGeneratedApi
+import io.github.nakulov.strata.dagger.stack.MainStack
 import kotlin.OptIn
@@
   entry = "search.searchEntry",
+  stack = MainStack::class,
 )
 public object search_SearchEntryModule
```

`AppGeneratorSpecData.kt`, `APP_MODULE_CODE`:
```diff
-@Module(subcomponents = [MainStackComponent::class])
+@Module(subcomponents = [
+  MainStackComponent::class,
+])
 internal object StrataAppModule {
```
и `CONTRACTS_APP_MODULE_CODE`:
```diff
 @Module(
-  subcomponents = [MainStackComponent::class],
+  subcomponents = [
+    MainStackComponent::class,
+  ],
   includes = [
```

- [x] 2. Запустить `./gradlew :strata-dagger-ksp:test --tests '*CreateAppStacksSpec*'` — падает на проверке «модуль со стеком собирается»: у `@ScreenEntry` ещё нет параметра `stack`, вместо собранного модуля — ошибка компиляции
- [x] 3. Аннотации в `strata-dagger`

`ScreenEntry.kt`:
```diff
 package io.github.nakulov.strata.dagger.entry
 
+import io.github.nakulov.strata.dagger.stack.MainStack
+import io.github.nakulov.strata.dagger.stack.Stack
 import kotlin.reflect.KClass
@@
  * @property modules модули Dagger, которые нужны только этому экрану; могут быть `internal`; по умолчанию своих модулей
  * у экрана нет
+ * @property stack стек, в котором открывается экран; по умолчанию основной. Один маршрут можно объявить в нескольких
+ * стеках, по одному объявлению на стек
  */
 @Target(AnnotationTarget.PROPERTY)
 @Retention(AnnotationRetention.BINARY)
 public annotation class ScreenEntry(
     val modules: Array<KClass<*>> = [],
+    val stack: KClass<out Stack> = MainStack::class,
 )
```

`ModuleIndex.kt`:
```diff
 import io.github.nakulov.strata.dagger.StrataDaggerGeneratedApi
+import io.github.nakulov.strata.dagger.stack.Stack
 import kotlin.reflect.KClass
@@
  * @property entry полное имя свойства с `@ScreenEntry`, например `search.searchEntry`; его называет текст ошибки
+ * @property stack стек экрана
  */
@@
     val entry: String,
+    val stack: KClass<out Stack>,
 )
```

- [x] 4. Процессор: прочитать стек объявления и записать его в указатель

`GetArgument.kt`:
```kotlin
package io.github.nakulov.strata.dagger.ksp.symbol

import com.google.devtools.ksp.symbol.KSAnnotation

// Значение аргумента name; не указан — значение по умолчанию.
internal fun KSAnnotation.getArgument(name: String): Any? {
    val argument = arguments.first { argument -> argument.name?.asString() == name }
    return argument.value
}
```

`EntryStackReader.kt`:
```kotlin
package io.github.nakulov.strata.dagger.ksp.entry

import com.google.devtools.ksp.symbol.KSClassDeclaration
import com.google.devtools.ksp.symbol.KSPropertyDeclaration
import com.google.devtools.ksp.symbol.KSType
import io.github.nakulov.strata.dagger.ksp.symbol.StrataTypes
import io.github.nakulov.strata.dagger.ksp.symbol.expandAlias
import io.github.nakulov.strata.dagger.ksp.symbol.findAnnotation
import io.github.nakulov.strata.dagger.ksp.symbol.getArgument
import io.github.nakulov.strata.dagger.ksp.symbol.isUnresolved

// Читает stack из @ScreenEntry. Что это стек, проверяет компилятор: чужой класс не подходит по типу.
internal class EntryStackReader {

    // null — стек ещё не найден.
    fun read(property: KSPropertyDeclaration): KSClassDeclaration? {
        val annotation = requireNotNull(property.findAnnotation(StrataTypes.SCREEN_ENTRY))
        val stack = annotation.getArgument(name = "stack") as? KSType
        if (stack == null || stack.isUnresolved()) return null
        return stack.expandAlias()
            .declaration as KSClassDeclaration
    }
}
```

`EntryModulesReader.kt`:
```diff
 import io.github.nakulov.strata.dagger.ksp.symbol.findAnnotation
+import io.github.nakulov.strata.dagger.ksp.symbol.getArgument
 import io.github.nakulov.strata.dagger.ksp.symbol.isUnresolved
@@
         val annotation = requireNotNull(property.findAnnotation(StrataTypes.SCREEN_ENTRY))
-        // Аргумент у аннотации один.
-        val argument = annotation.arguments
-            .single()
-        val modules = (argument.value as List<*>).map { module -> module as? KSType }
+        val modules = (annotation.getArgument(name = "modules") as List<*>).map { module -> module as? KSType }
         if (modules.any { module -> module == null || module.isUnresolved() }) return null
```

`RouteEntry.kt`:
```diff
 internal data class RouteEntry(
     val route: ClassName,
     val entry: String,
+    val stack: ClassName,
 ) {
```

`ScreenEntryReader.kt`:
```diff
     private val modulesReader = EntryModulesReader()
+    private val stackReader = EntryStackReader()
@@
         val reading = contentReader.read(arguments.drop(COMMON_ARGUMENTS)) ?: return EntryReading.Unresolved
-        val modules = modulesReader.read(property) ?: return EntryReading.Unresolved
+        val modules = modulesReader.read(property)
+        val stack = stackReader.read(property)
+        if (modules == null || stack == null) return EntryReading.Unresolved
         val messages = findMessages(property, reading)
@@
                 reading = reading,
                 modules = modules,
+                stack = stack.toClassName(),
             )
@@
         reading: ContentReading,
         modules: List<ClassName>,
+        stack: ClassName,
     ): ScreenEntryModel {
         val route = arguments.first()
             .expandAlias()
         val name = property.toMemberName()
+        val routeEntry = RouteEntry(
+            route = route.toClassName(),
+            entry = name.canonicalName,
+            stack = stack,
+        )
         return ScreenEntryModel(
             property = name,
             route = route.toTypeName(),
             isResultRoute = (route.declaration as KSClassDeclaration).findSuperClass(RESULT_ROUTE) != null,
-            routeEntry = RouteEntry(route = route.toClassName(), entry = name.canonicalName),
+            routeEntry = routeEntry,
             kind = reading.kind,
```

`IndexFile.kt`:
```diff
         .addMember(ENTRY_FORMAT, routeEntry.entry)
+        .addMember(format = "stack = %T::class", routeEntry.stack)
         .build()
```

`IndexReader.kt`:
```diff
 import com.google.devtools.ksp.symbol.KSType
+import com.squareup.kotlinpoet.ClassName
 import com.squareup.kotlinpoet.ksp.toClassName
 import io.github.nakulov.strata.dagger.ksp.code.StrataNames
 import io.github.nakulov.strata.dagger.ksp.route.RouteEntry
 import io.github.nakulov.strata.dagger.ksp.symbol.findAnnotation
+import io.github.nakulov.strata.dagger.ksp.symbol.getArgument
@@
-    // Порядок — как в ModuleIndex: модуль, маршрут, имя объявления.
     private fun readScreen(annotation: KSAnnotation): IndexedScreen {
-        val (module, route, entry) = annotation.arguments
-            .map { argument -> argument.value }
-        return IndexedScreen(
-            module = (module as KSType).toClassName(),
-            routeEntry = RouteEntry(route = (route as KSType).toClassName(), entry = entry as String),
+        val routeEntry = RouteEntry(
+            route = readClass(annotation, name = "route"),
+            entry = annotation.getArgument(name = "entry") as String,
+            stack = readClass(annotation, name = "stack"),
         )
+        return IndexedScreen(module = readClass(annotation, name = "module"), routeEntry = routeEntry)
+    }
+
+    private fun readClass(annotation: KSAnnotation, name: String): ClassName {
+        return (annotation.getArgument(name) as KSType).toClassName()
     }
```

- [x] 5. Процессор: компонент на каждый стек

`AppStack.kt`:
```kotlin
package io.github.nakulov.strata.dagger.ksp.code

import com.squareup.kotlinpoet.ClassName

// Стек приложения: name — основа имён созданного кода, modules — модули его компонента по порядку.
internal data class AppStack(
    val stack: ClassName,
    val name: String,
    val modules: List<ClassName>,
)
```

`CreateAppStacks.kt`:
```kotlin
package io.github.nakulov.strata.dagger.ksp.app

import com.squareup.kotlinpoet.ClassName
import io.github.nakulov.strata.dagger.ksp.code.AppStack
import io.github.nakulov.strata.dagger.ksp.code.StrataNames
import io.github.nakulov.strata.dagger.ksp.index.IndexedScreen

private const val STACK_SUFFIX = "Stack"

// Стеки, у которых есть экраны, и основной — всегда. Порядок — по имени: созданный код не зависит от порядка модулей в
// classpath.
internal fun createAppStacks(screens: Set<IndexedScreen>): List<AppStack> {
    val screensByStack = screens.groupBy { screen -> screen.routeEntry.stack }
    val stacks = (screensByStack.keys + StrataNames.mainStack).sorted()
    val shortNames = stacks.map { stack -> createShortName(stack) }
    return stacks.map { stack ->
        val shortName = createShortName(stack)
        AppStack(
            stack = stack,
            name = shortName.takeIf { _ -> shortNames.count { name -> name == shortName } == 1 }
                ?: createLongName(stack),
            modules = screensByStack[stack].orEmpty()
                .map { screen -> screen.module }
                .sorted(),
        )
    }
}

// Имя всегда кончается на Stack: по нему созданный код исключают из покрытия.
private fun createShortName(stack: ClassName): String {
    val names = stack.simpleNames
    return names.joinToString(separator = "")
        .removeSuffix(STACK_SUFFIX) + STACK_SUFFIX
}

// Два стека с одним коротким именем в разных пакетах: имя — из полного.
private fun createLongName(stack: ClassName): String {
    val packageName = stack.packageName
    val prefix = packageName.split(".")
        .joinToString(separator = "") { word -> word.replaceFirstChar { char -> char.uppercase() } }
    return prefix + createShortName(stack)
}
```

`AppFile.kt`:
```diff
-// Граф приложения: модуль, который подключает пользователь, и компонент основного стека.
+// Граф приложения: модуль, который подключает пользователь, и по компоненту на стек.
 internal fun createAppFile(
     packageName: String,
-    screenModules: List<ClassName>,
+    stacks: List<AppStack>,
     contractModules: List<ClassName>,
 ): FileSpec {
-    val component = ClassName(packageName, "MainStackComponent")
+    val componentByStack = stacks.associateWith { stack -> ClassName(packageName, stack.name + "Component") }
     return FileSpec.builder(ClassName(packageName, StrataNames.APP_MODULE))
         .addAnnotation(createGeneratedApiOptIn())
-        .addType(createAppModule(component, contractModules))
-        .addType(createStackComponent(component, screenModules))
+        .addType(createAppModule(componentByStack, contractModules))
+        .addTypes(componentByStack.map { (stack, component) -> createStackComponent(component, stack.modules) })
         .build()
 }
 
 // Контракты — на уровне приложения, а не в компоненте стека: их видят экраны всех стеков.
-private fun createAppModule(component: ClassName, contractModules: List<ClassName>): TypeSpec {
+private fun createAppModule(componentByStack: Map<AppStack, ClassName>, contractModules: List<ClassName>): TypeSpec {
     val module = AnnotationSpec.builder(Module::class)
-        .addMember(format = EntryNames.SUBCOMPONENTS_FORMAT, component)
+        .addMember(createModuleList(name = "subcomponents", modules = componentByStack.values.toList()))
     if (contractModules.isNotEmpty()) {
         module.addMember(createModuleList(name = "includes", contractModules))
     }
+    return TypeSpec.objectBuilder(StrataNames.APP_MODULE)
+        .addModifiers(KModifier.INTERNAL)
+        .addAnnotation(module.build())
+        .addFunctions(componentByStack.map { (stack, component) -> createStackProvider(stack, component) })
+        .build()
+}
+
+private fun createStackProvider(stack: AppStack, component: ClassName): FunSpec {
     val stackFactory = StrataNames.stackFactory
-        .parameterizedBy(StrataNames.mainStack)
-    val provideMainStack = FunSpec.builder(name = "provideMainStack")
+        .parameterizedBy(stack.stack)
+    return FunSpec.builder(name = "provide${stack.name}")
         .addAnnotation(Provides::class)
         .addParameter(EntryNames.COMPONENTS, component.nestedClass(EntryNames.FACTORY))
         .returns(stackFactory)
@@
             StrataNames.stackFactory,
-            StrataNames.mainStack,
+            stack.stack,
         )
         .build()
-    return TypeSpec.objectBuilder(StrataNames.APP_MODULE)
-        .addModifiers(KModifier.INTERNAL)
-        .addAnnotation(module.build())
-        .addFunction(provideMainStack)
-        .build()
 }
 
-private fun createStackComponent(component: ClassName, screenModules: List<ClassName>): TypeSpec {
-    val modules = createModuleList(name = "modules", modules = listOf(StrataNames.noScreensModule) + screenModules)
+private fun createStackComponent(component: ClassName, stackModules: List<ClassName>): TypeSpec {
+    val modules = createModuleList(name = "modules", modules = listOf(StrataNames.noScreensModule) + stackModules)
     val subcomponent = AnnotationSpec.builder(Subcomponent::class)
```

`AppGenerator.kt`:
```diff
         val file = createAppFile(
             packageName,
-            screenModules = modules.screens
-                .map { screen -> screen.module }
-                .sorted(),
+            stacks = createAppStacks(modules.screens),
             contractModules = modules.contracts
```

`strata.generated.gradle.kts`:
```diff
-                    // Kotlin создаёт strata-dagger-ksp: имена — по объявлению экрана, по функции контракта и по
-                    // @StrataApp.
+                    // Kotlin создаёт strata-dagger-ksp: имена — по объявлению экрана, по функции контракта, по стеку и
+                    // по @StrataApp.
@@
                         "*.StrataAppModule\$*",
-                        "*.MainStackComponent",
-                        "*.MainStackComponent\$*",
+                        "*StackComponent",
+                        "*StackComponent\$*",
+                        "*StackModules",
                     )
```

- [x] 6. Запустить `./gradlew :strata-dagger:updateKotlinAbi` — `BUILD SUCCESSFUL`; в `api/*/strata-dagger.api` у `ScreenEntry` и `ModuleIndex` появился `stack`
- [x] 7. Запустить `./gradlew :strata-dagger-ksp:test --tests '*CreateAppStacksSpec*' --tests '*AppGeneratorSpec*' --tests '*ScreenEntryProcessorSpec*'` — `BUILD SUCCESSFUL`
- [x] 8. Запустить `./gradlew :strata-dagger:check :strata-dagger-ksp:check` — `BUILD SUCCESSFUL`
- [x] 9. Коммит — «Экран объявляют в своём стеке»

### Приёмка
- [x] Запустить `./gradlew :strata-dagger:check :strata-dagger-ksp:check :strata-dagger-gradle-test:check :sample:dagger:app-desktop:check` — `BUILD SUCCESSFUL`
- [x] Экран без `stack` остаётся в `MainStack`, приложение без своих стеков получает один `MainStackComponent`: `AppGeneratorSpec`

## PR 5: один маршрут открывается в двух стеках
**Объём:** поиск повторов в `strata-dagger-ksp`, тестовое приложение `strata-dagger`; 19 файлов

### Задача 6: Повтор маршрута ищется внутри стека
- Изменить: `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/duplicate/Declared.kt` — стек и ключ повтора
- Изменить: `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/duplicate/Duplicate.kt`, `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/duplicate/FindDuplicates.kt` — повтор внутри стека, стек в тексте
- Изменить: `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/route/RouteEntry.kt:14`, `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/app/AppGenerator.kt:75` — передают стек
- Изменить: `strata-dagger-ksp/src/test/kotlin/io/github/nakulov/strata/dagger/ksp/app/CreateAppStacksSpec.kt`, `CreateAppStacksSpecData.kt`, `AppGeneratorSpec.kt`, `AppGeneratorSpecData.kt`, `strata-dagger-ksp/src/test/kotlin/io/github/nakulov/strata/dagger/ksp/duplicate/OwnDeclarationsSpecData.kt` — случаи и тексты

- [x] 1. Падающий тест: `SearchRoute` в двух стеках собирается, дважды в одном — ошибка с именем стека

`CreateAppStacksSpec.kt`:
```diff
-    given(name = "приложение с двумя стеками") {
+    given(name = "приложение с двумя стеками и маршрутом в обоих") {
```

`CreateAppStacksSpecData.kt`:
```diff
-        object MainRoute : Route
         object TitleRoute : Route
 
         @ScreenEntry
-        internal val mainEntry = createScreenEntry<MainRoute, SearchView, SearchViewModel>()
+        internal val mainEntry = createScreenEntry<SearchRoute, SearchView, SearchViewModel>()
@@
         interface FilterStack : Stack
-        object MainRoute : Route
 
         @ScreenEntry(stack = app.FilterStack::class)
-        internal val mainEntry = createScreenEntry<MainRoute, SearchView, SearchViewModel>()
+        internal val mainEntry = createScreenEntry<SearchRoute, SearchView, SearchViewModel>()
         """,
```

`AppGeneratorSpec.kt` — случай в `withGivens`:
```diff
             arg5 = makeRepeatedRoute(),
         ),
+        case(
+            arg1 = "маршрут объявлен в одном стеке, не основном, в модуле и в приложении",
+            arg2 = compileEntry(SCREEN_CODE, STACK_LIBRARY_CODE),
+            arg3 = makeRepeatedStackApp(),
+            arg4 = emptyMap(),
+            arg5 = makeRepeatedStack(),
+        ),
         case(
             arg1 = "маршрут объявлен в двух подключённых модулях и в приложении",
```

`AppGeneratorSpecData.kt`:
```diff
 private const val MODULES_REPEAT_TEXT =
-    "Маршрут search.SearchRoute объявлен дважды: promo.promoEntry и search.searchEntry. Оставь одно объявление"
+    "Маршрут search.SearchRoute объявлен в MainStack дважды: promo.promoEntry и search.searchEntry. " +
+        "Оставь одно объявление"
@@
-        "Source0.kt:11: Маршрут search.SearchRoute объявлен дважды: app.homeEntry и search.searchEntry. " +
+        "Source0.kt:11: Маршрут search.SearchRoute объявлен в MainStack дважды: app.homeEntry и search.searchEntry. " +
             "Оставь одно объявление",
     )
 }
 
+fun makeRepeatedStackApp(): String {
+    return makeBareEntryApp(
+        code = """@ScreenEntry(stack = FilterStack::class)
+        internal val homeEntry = createScreenEntry<SearchRoute, SearchView, SearchViewModel>()
+        """,
+    )
+}
+
+fun makeRepeatedStack(): List<String> {
+    return listOf(
+        COMPILATION_ERROR,
+        "Source0.kt:11: Маршрут search.SearchRoute объявлен в FilterStack дважды: app.homeEntry и " +
+            "search.searchEntry. Оставь одно объявление",
+    )
+}
+
 fun makeThreeRepeats(): List<String> {
@@
-        "Source0.kt:11: Маршрут search.SearchRoute объявлен несколько раз: app.homeEntry, promo.promoEntry, " +
-            "search.searchEntry. Оставь одно объявление",
+        "Source0.kt:11: Маршрут search.SearchRoute объявлен в MainStack несколько раз: app.homeEntry, " +
+            "promo.promoEntry, search.searchEntry. Оставь одно объявление",
@@
-        "Source0.kt:15: Маршрут app.HistoryRoute объявлен дважды: app.historyEntry и app.recentEntry. " +
+        "Source0.kt:15: Маршрут app.HistoryRoute объявлен в MainStack дважды: app.historyEntry и app.recentEntry. " +
             "Оставь одно объявление",
```

`OwnDeclarationsSpecData.kt`:
```diff
 private const val TWICE_TEXT =
-    "Source1.kt:12: Маршрут search.SearchRoute объявлен дважды: search.searchEntry и search.promoEntry. " +
-        "Оставь одно объявление"
+    "Source1.kt:12: Маршрут search.SearchRoute объявлен в MainStack дважды: search.searchEntry и " +
+        "search.promoEntry. Оставь одно объявление"
@@
-        "Source1.kt:12: Маршрут search.SearchRoute объявлен несколько раз: search.searchEntry, search.promoEntry, " +
-            "search.saleEntry. Оставь одно объявление",
+        "Source1.kt:12: Маршрут search.SearchRoute объявлен в MainStack несколько раз: search.searchEntry, " +
+            "search.promoEntry, search.saleEntry. Оставь одно объявление",
@@
-        "Source1.kt:14: Маршрут search.ItemRoute объявлен дважды: search.itemEntry и search.saleEntry. " +
+        "Source1.kt:14: Маршрут search.ItemRoute объявлен в MainStack дважды: search.itemEntry и search.saleEntry. " +
             "Оставь одно объявление",
@@
-        "Source1.kt:11: Маршрут search.SearchRoute объявлен дважды: search.searchEntry и search.lateEntry. " +
-            "Оставь одно объявление",
+        "Source1.kt:11: Маршрут search.SearchRoute объявлен в MainStack дважды: search.searchEntry и " +
+            "search.lateEntry. Оставь одно объявление",
```

- [x] 2. Запустить `./gradlew :strata-dagger-ksp:test --tests '*CreateAppStacksSpec*' --tests '*AppGeneratorSpec*' --tests '*OwnDeclarationsSpec*'` — падает: приложение с маршрутом в двух стеках не собирается, в текстах повтора нет «в MainStack»
- [x] 3. Минимальный код

`Declared.kt` — новое содержимое файла:
```kotlin
package io.github.nakulov.strata.dagger.ksp.duplicate

import com.squareup.kotlinpoet.ClassName

// Что объявлено и где: name — полное имя маршрута или контракта, entry — объявления, например `search.searchEntry`.
internal data class Declared(
    val kind: DeclaredKind,
    val name: String,
    val entry: String,
    // null — у контракта: он один на приложение, а не на стек.
    val stack: ClassName? = null,
) {

    // Одинаковый ключ у двух объявлений — повтор: один маршрут в разных стеках не повтор.
    val key: Triple<DeclaredKind, String, ClassName?>
        get() = Triple(kind, name, stack)
}
```

`Duplicate.kt`:
```diff
 package io.github.nakulov.strata.dagger.ksp.duplicate
 
+import com.squareup.kotlinpoet.ClassName
+
 // Маршрут или контракт, который объявлен больше одного раза: entries — все его объявления.
 internal data class Duplicate(
     val kind: DeclaredKind,
     val name: String,
     val entries: List<String>,
+    // null — у контракта.
+    val stack: ClassName? = null,
 ) {
@@
-            return "${kind.title} $name объявлен $places. Оставь одно объявление"
+            val stackPlace = stack?.let { stackClass -> "в ${stackClass.simpleName} " }
+                .orEmpty()
+            return "${kind.title} $name объявлен $stackPlace$places. Оставь одно объявление"
         }
```

`FindDuplicates.kt` — новое содержимое файла:
```kotlin
package io.github.nakulov.strata.dagger.ksp.duplicate

// Сравниваются полные имена: классы с одним коротким именем в разных пакетах — разные.
internal fun findDuplicates(declared: List<Declared>): List<Duplicate> {
    return declared.groupBy { declaration -> declaration.key }
        .values
        .filter { same -> same.size > 1 }
        .map { same ->
            val first = same.first()
            Duplicate(
                kind = first.kind,
                name = first.name,
                entries = same.map { declaration -> declaration.entry },
                stack = first.stack,
            )
        }
}
```

`RouteEntry.kt`:
```diff
             name = route.canonicalName,
             entry = entry,
+            stack = stack,
         )
```

`AppGenerator.kt`:
```diff
         val ownDeclared = own.declared
-            .distinctBy { declared -> declared.kind to declared.name }
+            .distinctBy { declared -> declared.key }
```

- [x] 4. Запустить `./gradlew :strata-dagger-ksp:test --tests '*CreateAppStacksSpec*' --tests '*OwnDeclarationsSpec*' --tests '*AppGeneratorSpec*'` — `BUILD SUCCESSFUL`
- [x] 5. Запустить `./gradlew :strata-dagger-ksp:check` — `BUILD SUCCESSFUL`
- [x] 6. Коммит — «Повтор маршрута ищется внутри стека»

### Задача 7: Два стека в работающем графе
- Создать: `strata-dagger/src/desktopTest/kotlin/io/github/nakulov/strata/dagger/graph/suggestions/SuggestionsStack.kt` — второй стек тестового приложения
- Создать: там же `SuggestionsSession.kt` — его общий объект, `SuggestionsViewModel.kt`, `SuggestionsEntry.kt` — его экран, `StackWindow.kt` — окно со своим владельцем
- Изменить: `strata-dagger/src/desktopTest/kotlin/io/github/nakulov/strata/dagger/stack/RememberStackSpec.kt` — порядок закрытия и пересоздание содержимого
- Изменить: `strata-dagger/src/desktopTest/kotlin/io/github/nakulov/strata/dagger/graph/ResultsAppComponent.kt` — `getSuggestionsStack()`
- Изменить: `strata-dagger/src/desktopTest/kotlin/io/github/nakulov/strata/dagger/stack/StackFactorySpec.kt` — два стека у одного владельца
- Изменить: `strata-dagger/README.md` — раздел «Несколько стеков»

Кода библиотеки в задаче нет: спеки проверяют на настоящем графе то, что сделали задачи 2–6.

- [x] 1. Тестовый стек

`SuggestionsStack.kt`:
```kotlin
package io.github.nakulov.strata.dagger.graph.suggestions

import io.github.nakulov.strata.dagger.stack.Stack

interface SuggestionsStack : Stack
```

`SuggestionsSession.kt`:
```kotlin
package io.github.nakulov.strata.dagger.graph.suggestions

import io.github.nakulov.strata.dagger.graph.PartsProbe
import io.github.nakulov.strata.dagger.graph.SESSION_PART
import io.github.nakulov.strata.dagger.stack.StackLifecycle
import io.github.nakulov.strata.dagger.stack.StackScope
import javax.inject.Inject

// Общий объект стека: один на все его экраны.
@StackScope
class SuggestionsSession
@Inject constructor(
    probe: PartsProbe,
    lifecycle: StackLifecycle,
) {

    init {
        probe.onCreated(SESSION_PART)
        lifecycle.onClose { probe.onReleased(SESSION_PART) }
    }
}
```

`SuggestionsViewModel.kt`:
```kotlin
package io.github.nakulov.strata.dagger.graph.suggestions

import io.github.nakulov.strata.dagger.fixture.SearchViewState
import io.github.nakulov.strata.dagger.graph.PartsProbe
import io.github.nakulov.strata.dagger.graph.VIEW_MODEL_PART
import io.github.nakulov.strata.screen.news.NoEvents
import io.github.nakulov.strata.screen.news.NoNavigationRouter
import io.github.nakulov.strata.screen.view.NoActions
import io.github.nakulov.strata.screen.viewmodel.StrataViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject

// session: ViewModel получает общий объект стека, а не создаёт свой.
class SuggestionsViewModel
@Inject constructor(
    private val probe: PartsProbe,
    val session: SuggestionsSession,
) : StrataViewModel<SearchViewState, NoEvents, NoActions, NoNavigationRouter>(
    features = emptyList(),
    eventClass = NoEvents::class,
) {

    override val viewState: StateFlow<SearchViewState> = MutableStateFlow(SearchViewState(query = "Подсказки"))

    override val actions: NoActions = NoActions

    init {
        probe.onCreated(VIEW_MODEL_PART)
    }

    override fun onCleared() {
        probe.onReleased(VIEW_MODEL_PART)
    }
}
```

`SuggestionsEntry.kt`:
```kotlin
package io.github.nakulov.strata.dagger.graph.suggestions

import io.github.nakulov.strata.dagger.entry.ScreenEntry
import io.github.nakulov.strata.dagger.entry.createScreenEntry
import io.github.nakulov.strata.dagger.fixture.SearchRoute
import io.github.nakulov.strata.dagger.graph.PlainTextView

@ScreenEntry(stack = SuggestionsStack::class)
internal val suggestionsEntry =
    createScreenEntry<SearchRoute.Suggestions, PlainTextView, SuggestionsViewModel>()
```

`StackWindow.kt`:
```kotlin
package io.github.nakulov.strata.dagger.graph.suggestions

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner
import io.github.nakulov.strata.dagger.fixture.SearchRoute
import io.github.nakulov.strata.dagger.graph.ResultsAppComponent
import io.github.nakulov.strata.dagger.stack.rememberStack
import io.github.nakulov.strata.navigation.host.StrataNavHost
import io.github.nakulov.strata.navigation.host.rememberNavigationHolder

// Исключение KT-TEST-6: окно со своим владельцем, как у пользователя. Стек просят раньше навигации — при этом порядке
// хранилище отпускает его раньше экранов.
@Composable
fun StackWindow(owner: ViewModelStoreOwner, component: ResultsAppComponent) {
    CompositionLocalProvider(LocalViewModelStoreOwner provides owner) {
        val stack = rememberStack(component.getSuggestionsStack())
        StrataNavHost(rememberNavigationHolder(stack.screens, SearchRoute.Suggestions(query = "k")))
    }
}
```

`ResultsAppComponent.kt`:
```diff
 import io.github.nakulov.strata.dagger.app.StrataApp
+import io.github.nakulov.strata.dagger.graph.suggestions.SuggestionsStack
 import io.github.nakulov.strata.dagger.stack.MainStack
@@
     fun getMainStack(): StackFactory<MainStack>
 
+    fun getSuggestionsStack(): StackFactory<SuggestionsStack>
+
```

- [x] 2. Тесты: закрытое окно отпускает сначала экран, потом общий объект; содержимое, созданное заново, получает тот же объект; два стека у одного владельца — разные

`RememberStackSpec.kt`:
```diff
 import androidx.compose.runtime.LocalHostDefaultProvider
+import androidx.compose.runtime.mutableStateOf
 import androidx.compose.ui.test.ExperimentalTestApi
@@
 import io.github.nakulov.strata.dagger.fixture.createStackOwner
+import io.github.nakulov.strata.dagger.graph.PartsProbe
+import io.github.nakulov.strata.dagger.graph.SESSION_PART
+import io.github.nakulov.strata.dagger.graph.VIEW_MODEL_PART
 import io.github.nakulov.strata.dagger.graph.makeAppComponent
+import io.github.nakulov.strata.dagger.graph.suggestions.StackWindow
 import io.kotest.core.spec.IsolationMode
@@
 import io.mockk.mockk
+import io.mockk.verifySequence
+import kotlinx.coroutines.Dispatchers
+import kotlinx.coroutines.ExperimentalCoroutinesApi
+import kotlinx.coroutines.test.StandardTestDispatcher
+import kotlinx.coroutines.test.resetMain
+import kotlinx.coroutines.test.setMain
 
-@OptIn(ExperimentalTestApi::class)
+@OptIn(ExperimentalTestApi::class, ExperimentalCoroutinesApi::class)
 class RememberStackSpec : BehaviorSpec({
     isolationMode = IsolationMode.InstancePerRoot
+    // Standard, а не Unconfined: подписчики onClose ждут следующей задачи главного потока, как в приложении.
+    val dispatcher = StandardTestDispatcher()
+    Dispatchers.setMain(dispatcher)
+    afterSpec { Dispatchers.resetMain() }
 
-    val factory = makeAppComponent(probe = mockk()).getMainStack()
+    val probe = mockk<PartsProbe>(relaxUnitFun = true)
+    val component = makeAppComponent(probe)
+    val factory = component.getMainStack()
     val owner = createStackOwner()
     val stacks = mutableListOf<StrataStack>()
     val host = mockk<HostDefaultProvider>()
+    val isOpen = mutableStateOf(value = true)
 
     given(name = "содержимое окна") {
@@
         }
     }
 
+    given(name = "окно с общим объектом закрыто") {
+        `when` {
+            runComposeUiTest {
+                setContent {
+                    if (isOpen.value) {
+                        StackWindow(owner, component)
+                    }
+                }
+                waitForIdle()
+                isOpen.value = false
+                waitForIdle()
+                runOnIdle {
+                    owner.viewModelStore
+                        .clear()
+                }
+                dispatcher.scheduler
+                    .runCurrent()
+            }
+            then {
+                verifySequence {
+                    probe.onCreated(SESSION_PART)
+                    probe.onCreated(VIEW_MODEL_PART)
+                    probe.onReleased(VIEW_MODEL_PART)
+                    probe.onReleased(SESSION_PART)
+                }
+            }
+        }
+    }
+
+    given(name = "содержимое окна создано заново при живом владельце") {
+        `when` {
+            runComposeUiTest {
+                setContent {
+                    if (isOpen.value) {
+                        StackWindow(owner, component)
+                    }
+                }
+                waitForIdle()
+                isOpen.value = false
+                waitForIdle()
+                isOpen.value = true
+                waitForIdle()
+                // Открытое содержимое не даёт runComposeUiTest закончиться: планировщик у него общий с Main.
+                isOpen.value = false
+                waitForIdle()
+                dispatcher.scheduler
+                    .runCurrent()
+            }
+            then {
+                // Общий объект один и не закрыт. ViewModel экрана навигация отпускает вместе с содержимым: это не
+                // поворот Activity.
+                verifySequence {
+                    probe.onCreated(SESSION_PART)
+                    probe.onCreated(VIEW_MODEL_PART)
+                    probe.onReleased(VIEW_MODEL_PART)
+                    probe.onCreated(VIEW_MODEL_PART)
+                    probe.onReleased(VIEW_MODEL_PART)
+                }
+            }
+        }
+    }
+
     // Владельца по умолчанию даёт сама сцена теста: без него она — как содержимое вне окна.
```

`StackFactorySpec.kt` — ещё один случай, последним в спеке:
```diff
             .getOrCreate(owner = createStackOwner())
     }
+
+    shouldReturnTest(
+        expected = beTheSameInstanceAs(stack).invert(),
+        options = TestOptions(name = "другой стек у того же владельца"),
+    ) {
+        component.getSuggestionsStack()
+            .getOrCreate(owner)
+    }
 })
```

- [x] 3. README `strata-dagger`

Новый раздел — перед «Общие объекты стека»:
````markdown
## Несколько стеков

Стек — набор экранов, которые открываются в одном окне или Activity. Экраны без указания стека лежат в основном,
`MainStack`. Другому окну со своими экранами нужен свой стек:

```kotlin
interface FilterStack : Stack

@ScreenEntry(stack = FilterStack::class)
internal val filterEntry = createScreenEntry<FilterRoute, FilterView, FilterViewModel>()
```

Приложение просит его у компонента рядом с основным и открывает так же:

```kotlin
fun getFilterStack(): StackFactory<FilterStack>
```

- У каждого окна свой экземпляр стека: два окна с `MainStack` ходят по экранам независимо.
- Экран, который нужен в двух стеках, объявляют дважды: маршрут один, а `stack` разный. Дважды в одном стеке — ошибка
  сборки.
- Первый маршрут стека пишет приложение, когда создаёт навигацию.
````

Правки в других местах:
```diff
-- Объект, один на всё приложение, помечают `@Singleton`.
+- Экран другого стека получит свой, второй объект, и ошибки не будет. Объект, один на всё приложение, помечают
+  `@Singleton`.
@@
-| `Маршрут search.SearchRoute объявлен дважды`        | оставь одно объявление: все они названы в тексте ошибки               |
+| `Маршрут search.SearchRoute объявлен в MainStack дважды` | оставь одно объявление: все они названы в тексте ошибки          |
```

- [x] 4. Запустить `./gradlew :strata-dagger:desktopTest --tests '*RememberStackSpec*' --tests '*StackFactorySpec*'` — `BUILD SUCCESSFUL`
- [x] 5. Запустить `./gradlew :strata-dagger:check` — `BUILD SUCCESSFUL`
- [x] 6. Коммит — «Один маршрут открывается в двух стеках»

### Приёмка
- [x] Запустить `./gradlew :strata-dagger:check :strata-dagger-ksp:check` — `BUILD SUCCESSFUL`
- [x] Два стека собираются со своими экранами, общий объект закрывается после экрана: `CreateAppStacksSpec`, `RememberStackSpec`

## PR 6: у стека свои модули Dagger
**Объём:** `StackModules` в `strata-dagger`, созданный модуль стека в `strata-dagger-ksp`; 16 файлов

### Задача 8: `@StackModules`
- Создать: `strata-dagger/src/commonMain/kotlin/io/github/nakulov/strata/dagger/stack/StackModules.kt` — подключает модули к стеку
- Изменить: `strata-dagger/api/android/strata-dagger.api`, `strata-dagger/api/desktop/strata-dagger.api` — создаёт команда
- Создать: `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/symbol/ReadClasses.kt` — список классов из аннотации; вход: `KSAnnotation.readClasses(name: String): List<ClassName>?`
- Создать: `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/code/StackModulesFile.kt` — текст модуля `<Стек>Modules`; вход: `createStackModulesFile(stack, modules)`, `getStackModulesName(stack)`
- Создать: `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/stack/StackModulesEntries.kt` — находит `@StackModules` модуля; вход: `processNew(resolver)`, `unresolved`
- Изменить: `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/entry/EntryModulesReader.kt`, `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/app/CreateAppStacks.kt`, `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/app/AppGenerator.kt`, `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/ScreenEntryProcessor.kt`, `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/symbol/StrataTypes.kt` — подключают модуль стека
- Создать: `strata-dagger-ksp/src/test/kotlin/io/github/nakulov/strata/dagger/ksp/stack/StackModulesEntriesSpec.kt`, `StackModulesEntriesSpecData.kt` — ошибка и пустой список
- Изменить: `strata-dagger-ksp/src/test/kotlin/io/github/nakulov/strata/dagger/ksp/app/CreateAppStacksSpec.kt`, `CreateAppStacksSpecData.kt` — стек с `internal`-модулем
- Изменить: `strata-dagger/README.md` — модули стека

- [x] 1. Падающий тест: `internal`-модуль стека доходит до приложения; `@StackModules` не на стеке — ошибка; без модулей собирается

`StackModulesEntriesSpec.kt`:
```kotlin
package io.github.nakulov.strata.dagger.ksp.stack

import io.github.nakulov.kotestkit.case
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.kotestkit.withGivens
import io.github.nakulov.strata.dagger.ksp.SCREEN_CODE
import io.github.nakulov.strata.dagger.ksp.fixture.compileEntry
import io.github.nakulov.strata.dagger.ksp.makeCompiled
import io.kotest.core.spec.style.BehaviorSpec

class StackModulesEntriesSpec : BehaviorSpec({
    withGivens(
        nameFn = { case -> "стек: ${case.arg1}" },
        case(
            arg1 = "@StackModules не на стеке",
            arg2 = NOT_STACK_CODE,
            arg3 = makeNotStack(),
        ),
        case(
            arg1 = "@StackModules без модулей",
            arg2 = NO_MODULES_CODE,
            arg3 = makeCompiled(),
        ),
    ) { _, code, expected ->
        shouldReturnTest(expected) { compileEntry(SCREEN_CODE, code).outcome }
    }
})
```

`StackModulesEntriesSpecData.kt`:
```kotlin
package io.github.nakulov.strata.dagger.ksp.stack

import io.github.nakulov.strata.dagger.ksp.COMPILATION_ERROR

const val NOT_STACK_CODE = """
package search

import io.github.nakulov.strata.dagger.stack.*

@StackModules
interface FilterStack
"""

const val NO_MODULES_CODE = """
package search

import io.github.nakulov.strata.dagger.stack.*

@StackModules
interface FilterStack : Stack
"""

fun makeNotStack(): List<String> {
    return listOf(
        COMPILATION_ERROR,
        "Source1.kt:6: @StackModules ставится на стек: унаследуй FilterStack от Stack",
    )
}
```

`CreateAppStacksSpec.kt`:
```diff
         library.outcome
     }
+    shouldReturnTest(expected = STACK_MODULES_CODE, options = TestOptions(name = "модуль с модулями стека")) {
+        library.files["FilterStackModules.kt"]
+    }
```

`CreateAppStacksSpecData.kt`:
```diff
-// Стек с общим объектом: экран SearchRoute объявлен в нём.
+// Стек с общим объектом и internal-модулем: экран SearchRoute объявлен в нём.
 const val STACK_LIBRARY_CODE = """
 package search
 
+import dagger.Module
+import dagger.Provides
 import io.github.nakulov.strata.dagger.entry.*
 import io.github.nakulov.strata.dagger.stack.*
 import javax.inject.Inject
 
+@StackModules(TitleModule::class)
 interface FilterStack : Stack
 
+@Module
+internal object TitleModule {
+    @Provides
+    fun provideTitle(): String = "title"
+}
+
 @StackScope
-class FilterSession @Inject constructor(lifecycle: StackLifecycle)
+class FilterSession @Inject constructor(lifecycle: StackLifecycle, val title: String)
 
 @ScreenEntry(stack = FilterStack::class)
 internal val searchEntry = createScreenEntry<SearchRoute, SearchView, SearchViewModel>()
 $VIEW_MODEL_CODE"""
 
+const val STACK_MODULES_CODE = """package search
+
+import dagger.Module
+
+@Module(includes = [TitleModule::class])
+public object FilterStackModules
+"""
+
@@
 import search.FilterStack
+import search.FilterStackModules
 import search.SearchEntryModule
@@
 @Subcomponent(modules = [
   NoScreensModule::class,
+  FilterStackModules::class,
   TitleEntryModule::class,
```

- [x] 2. Запустить `./gradlew :strata-dagger-ksp:test --tests '*CreateAppStacksSpec*' --tests '*StackModulesEntriesSpec*'` — падает на проверке «модуль со стеком собирается»: аннотации `StackModules` ещё нет, вместо собранного модуля — ошибка компиляции
- [x] 3. Аннотация `StackModules.kt`
```kotlin
package io.github.nakulov.strata.dagger.stack

import kotlin.reflect.KClass

/**
 * Подключает модули Dagger к одному стеку. Их объекты видят только экраны этого стека.
 *
 * ### Как работает
 * Ставится на интерфейс, который наследует [Stack]. Объект с [StackScope] один на стек. Модули основного стека
 * подключает само приложение.
 *
 * ### Пример
 * ```
 * @StackModules(FilterStorageModule::class)
 * interface FilterStack : Stack
 * ```
 *
 * @property modules модули Dagger, которые нужны только этому стеку; могут быть `internal`
 */
@Target(AnnotationTarget.CLASS)
@Retention(AnnotationRetention.BINARY)
public annotation class StackModules(
    vararg val modules: KClass<*>,
)
```

- [x] 4. Код процессора

`StrataTypes.kt`:
```diff
     const val SCREEN_SCOPE = "io.github.nakulov.strata.dagger.scope.ScreenScope"
+    const val STACK = "io.github.nakulov.strata.dagger.stack.Stack"
+    const val STACK_MODULES = "io.github.nakulov.strata.dagger.stack.StackModules"
     const val STACK_SCOPE = "io.github.nakulov.strata.dagger.stack.StackScope"
```

`ReadClasses.kt`:
```kotlin
package io.github.nakulov.strata.dagger.ksp.symbol

import com.google.devtools.ksp.symbol.KSAnnotation
import com.google.devtools.ksp.symbol.KSType
import com.squareup.kotlinpoet.ClassName
import com.squareup.kotlinpoet.ksp.toClassName

// Список классов из аргумента name. null — один из классов ещё не найден.
internal fun KSAnnotation.readClasses(name: String): List<ClassName>? {
    val classes = (getArgument(name) as List<*>).map { value -> value as? KSType }
    if (classes.any { type -> type == null || type.isUnresolved() }) return null
    return classes.filterNotNull()
        .map { type -> type.expandAlias() }
        .map { type -> type.toClassName() }
}
```

`EntryModulesReader.kt` — новое содержимое файла:
```kotlin
package io.github.nakulov.strata.dagger.ksp.entry

import com.google.devtools.ksp.symbol.KSPropertyDeclaration
import com.squareup.kotlinpoet.ClassName
import io.github.nakulov.strata.dagger.ksp.symbol.StrataTypes
import io.github.nakulov.strata.dagger.ksp.symbol.findAnnotation
import io.github.nakulov.strata.dagger.ksp.symbol.readClasses

// Читает modules из @ScreenEntry. Подходит ли класс Dagger, проверяет сам Dagger.
internal class EntryModulesReader {

    // null — один из модулей ещё не найден.
    fun read(property: KSPropertyDeclaration): List<ClassName>? {
        val annotation = requireNotNull(property.findAnnotation(StrataTypes.SCREEN_ENTRY))
        return annotation.readClasses(name = "modules")
    }
}
```

`StackModulesFile.kt`:
```kotlin
package io.github.nakulov.strata.dagger.ksp.code

import com.squareup.kotlinpoet.AnnotationSpec
import com.squareup.kotlinpoet.ClassName
import com.squareup.kotlinpoet.FileSpec
import com.squareup.kotlinpoet.TypeSpec
import com.squareup.kotlinpoet.joinToCode
import dagger.Module

// Модуль Dagger с модулями одного стека: `FilterStack` → `FilterStackModules`. Его подключает приложение, поэтому сами
// модули стека могут быть internal.
internal fun createStackModulesFile(stack: ClassName, modules: List<ClassName>): FileSpec {
    val includes = createModuleReferences(modules)
        .joinToCode(prefix = "includes = [", suffix = "]")
    val annotation = AnnotationSpec.builder(Module::class)
        .addMember(includes)
        .build()
    val name = getStackModulesName(stack)
    val module = TypeSpec.objectBuilder(name)
        .addAnnotation(annotation)
        .build()
    return FileSpec.builder(name)
        .addType(module)
        .build()
}

internal fun getStackModulesName(stack: ClassName): ClassName {
    val names = stack.simpleNames
    return ClassName(stack.packageName, names.joinToString(separator = "") + "Modules")
}
```

`StackModulesEntries.kt`:
```kotlin
package io.github.nakulov.strata.dagger.ksp.stack

import com.google.devtools.ksp.processing.CodeGenerator
import com.google.devtools.ksp.processing.Dependencies
import com.google.devtools.ksp.processing.KSPLogger
import com.google.devtools.ksp.processing.Resolver
import com.google.devtools.ksp.symbol.KSClassDeclaration
import com.squareup.kotlinpoet.ClassName
import com.squareup.kotlinpoet.ksp.toClassName
import com.squareup.kotlinpoet.ksp.writeTo
import io.github.nakulov.strata.dagger.ksp.code.createStackModulesFile
import io.github.nakulov.strata.dagger.ksp.symbol.StrataTypes
import io.github.nakulov.strata.dagger.ksp.symbol.findAnnotation
import io.github.nakulov.strata.dagger.ksp.symbol.findSuperClass
import io.github.nakulov.strata.dagger.ksp.symbol.readClasses

// Стеки самого модуля с @StackModules: для каждого создаёт модуль Dagger, который подключит приложение.
internal class StackModulesEntries(
    private val codeGenerator: CodeGenerator,
    private val logger: KSPLogger,
) {

    // Стеки последнего прохода, модуль которых ещё не найден: KSP покажет их на следующем.
    val unresolved: List<KSClassDeclaration>
        get() = unresolvedStacks

    private var unresolvedStacks = emptyList<KSClassDeclaration>()

    // Создаёт код стеков этого прохода.
    fun processNew(resolver: Resolver) {
        val (stacks, others) = resolver.getSymbolsWithAnnotation(StrataTypes.STACK_MODULES)
            .filterIsInstance<KSClassDeclaration>()
            .partition { declaration -> declaration.findSuperClass(StrataTypes.STACK) != null }
        others.forEach { declaration -> logger.error(createNotStackMessage(declaration), declaration) }
        val modulesByStack = stacks.associateWith { stack -> readModules(stack) }
        modulesByStack.forEach { (stack, modules) ->
            modules?.let { found -> generate(stack, found) }
        }
        unresolvedStacks = stacks.filter { stack -> modulesByStack[stack] == null }
    }

    // null — один из модулей ещё не найден.
    private fun readModules(stack: KSClassDeclaration): List<ClassName>? {
        val annotation = requireNotNull(stack.findAnnotation(StrataTypes.STACK_MODULES))
        return annotation.readClasses(name = "modules")
    }

    private fun generate(stack: KSClassDeclaration, modules: List<ClassName>) {
        // aggregating — как у модуля экрана: иначе после правки одного @Component Dagger не увидит созданный модуль.
        val source = requireNotNull(stack.containingFile)
        val dependencies = Dependencies(aggregating = true, source)
        createStackModulesFile(stack.toClassName(), modules).writeTo(codeGenerator, dependencies)
    }

    private fun createNotStackMessage(declaration: KSClassDeclaration): String {
        val name = declaration.simpleName
        return "@StackModules ставится на стек: унаследуй ${name.asString()} от Stack"
    }
}
```

`CreateAppStacks.kt`:
```diff
 package io.github.nakulov.strata.dagger.ksp.app
 
+import com.google.devtools.ksp.getClassDeclarationByName
+import com.google.devtools.ksp.processing.Resolver
 import com.squareup.kotlinpoet.ClassName
 import io.github.nakulov.strata.dagger.ksp.code.AppStack
 import io.github.nakulov.strata.dagger.ksp.code.StrataNames
+import io.github.nakulov.strata.dagger.ksp.code.getStackModulesName
 import io.github.nakulov.strata.dagger.ksp.index.IndexedScreen
+import io.github.nakulov.strata.dagger.ksp.symbol.StrataTypes
+import io.github.nakulov.strata.dagger.ksp.symbol.hasAnnotation
@@
-internal fun createAppStacks(screens: Set<IndexedScreen>): List<AppStack> {
+internal fun createAppStacks(resolver: Resolver, screens: Set<IndexedScreen>): List<AppStack> {
@@
         val shortName = createShortName(stack)
+        val screenModules = screensByStack[stack].orEmpty()
+            .map { screen -> screen.module }
+            .sorted()
         AppStack(
             stack = stack,
             name = shortName.takeIf { _ -> shortNames.count { name -> name == shortName } == 1 }
                 ?: createLongName(stack),
-            modules = screensByStack[stack].orEmpty()
-                .map { screen -> screen.module }
-                .sorted(),
+            modules = findStackModules(resolver, stack) + screenModules,
         )
     }
 }
 
+private fun findStackModules(resolver: Resolver, stack: ClassName): List<ClassName> {
+    val declaration = requireNotNull(resolver.getClassDeclarationByName(stack.canonicalName))
+    return listOf(getStackModulesName(stack)).filter { _ -> declaration.hasAnnotation(StrataTypes.STACK_MODULES) }
+}
+
```

`AppGenerator.kt` — про плагин `.app` ошибка теперь раньше чтения стеков: без плагина модуль, где объявлен стек, процессору не виден, и вместо понятной ошибки он бы упал:
```diff
 import com.squareup.kotlinpoet.ksp.writeTo
+import io.github.nakulov.strata.dagger.ksp.code.AppStack
 import io.github.nakulov.strata.dagger.ksp.code.StrataNames
@@
-        if (apps.isEmpty()) return
+        if (options[APP_PLUGIN_OPTION] == MISSING) {
+            // До чтения стеков: без плагина модуль, где объявлен стек, может быть не виден.
+            apps.forEach { app -> logger.error(APP_PLUGIN_MISSING, app) }
+        } else if (apps.isNotEmpty()) {
+            generateApps(
+                resolver,
+                apps,
+                own,
+            )
+        }
+    }
+
+    private fun generateApps(
+        resolver: Resolver,
+        apps: List<KSClassDeclaration>,
+        own: IndexedModules,
+    ) {
         val indexed = indexReader.read(resolver)
@@
             contracts = connected.contracts + own.contracts,
         )
+        val stacks = createAppStacks(resolver, all.screens)
         apps.groupBy { app -> getPackage(app) }
@@
                     generateApp(
-                        samePackage.first(),
-                        packageName,
-                        all,
+                        app = samePackage.first(),
+                        packageName = packageName,
+                        modules = all,
+                        stacks = stacks,
                     )
@@
-        return when {
-            options[APP_PLUGIN_OPTION] == MISSING -> APP_PLUGIN_MISSING
-            existing != null || apps.size > 1 -> APP_MODULE_EXISTS
-            else -> null
-        }
+        return APP_MODULE_EXISTS.takeIf { _ -> existing != null || apps.size > 1 }
     }
@@
         packageName: String,
         modules: IndexedModules,
+        stacks: List<AppStack>,
     ) {
@@
             packageName,
-            stacks = createAppStacks(modules.screens),
+            stacks = stacks,
```

`ScreenEntryProcessor.kt`:
```diff
 import io.github.nakulov.strata.dagger.ksp.index.IndexedScreen
+import io.github.nakulov.strata.dagger.ksp.stack.StackModulesEntries
 import io.github.nakulov.strata.dagger.ksp.symbol.StrataTypes
@@
 private const val UNRESOLVED_CONTRACT = "Тип контракта не найден, поэтому StrataAppModule не создан"
+private const val UNRESOLVED_STACK = "Модуль из @StackModules не найден, поэтому StrataAppModule не создан"
@@
         ownDeclarations,
     )
+    private val stackModulesEntries = StackModulesEntries(codeGenerator, logger)
     private val ownScreens = mutableSetOf<IndexedScreen>()
@@
         contractEntries.processNew(resolver)
+        stackModulesEntries.processNew(resolver)
         val unresolvedContracts = contractEntries.unresolved
+        val unresolvedStacks = stackModulesEntries.unresolved
         val unresolved = unresolvedEntries.associateWith { _ -> UNRESOLVED_ENTRY } +
-            unresolvedContracts.associateWith { _ -> UNRESOLVED_CONTRACT }
+            unresolvedContracts.associateWith { _ -> UNRESOLVED_CONTRACT } +
+            unresolvedStacks.associateWith { _ -> UNRESOLVED_STACK }
```

- [x] 5. README `strata-dagger`
```diff
 | База, HTTP-клиент, всё общее для экранов          | `modules` компонента приложения                         |
+| Нужна экранам одного стека                        | `@StackModules` на этом стеке                           |
 | Нужна одному экрану                               | `modules` в `@ScreenEntry`                              |
@@
-- Модуль, названный у двух экранов, даёт каждому свои объекты. Один объект на оба экрана — в компоненте приложения.
+- Модуль, названный у двух экранов, даёт каждому свои объекты. Один объект на оба экрана — в компоненте приложения или
+  [в стеке](#общие-объекты-стека).
@@
 | `Маршрут search.SearchRoute объявлен в MainStack дважды` | оставь одно объявление: все они названы в тексте ошибки          |
+| `@StackModules ставится на стек`                    | унаследуй интерфейс от `Stack`                                        |
+| `Модуль из @StackModules не найден`                 | исправь ошибку компилятора в этом стеке                               |
```

В «Общие объекты стека», после абзаца про `onClose`:
````markdown
Зависимость, которую Dagger не создаст сам, отдаёт модуль стека:

```kotlin
@StackModules(SearchClientModule::class)
interface FilterStack : Stack
```

Модули основного стека подключают в компоненте приложения. Зависимость общего объекта другого стека держи в его
`@StackModules`, а не в компоненте: тогда экран чужого стека, который попросит этот объект, не соберётся.
````

Там же, последний пункт списка:
```diff
-- Экран другого стека получит свой, второй объект, и ошибки не будет. Объект, один на всё приложение, помечают
-  `@Singleton`.
+- Все зависимости объекта Dagger создаёт и без `@StackModules` — экран другого стека получит свой, второй объект, и
+  ошибки не будет. Объект, один на всё приложение, помечают `@Singleton`.
```

- [x] 6. Запустить `./gradlew :strata-dagger:updateKotlinAbi` — `BUILD SUCCESSFUL`; в `api/*/strata-dagger.api` появился `StackModules`
- [x] 7. Запустить `./gradlew :strata-dagger-ksp:test --tests '*CreateAppStacksSpec*' --tests '*StackModulesEntriesSpec*' --tests '*AppGeneratorSpec*'` — `BUILD SUCCESSFUL`
- [x] 8. Запустить `./gradlew :strata-dagger:check :strata-dagger-ksp:check` — `BUILD SUCCESSFUL`
- [x] 9. Коммит — «У стека свои модули Dagger»

### Приёмка
- [x] Запустить `./gradlew :strata-dagger:check :strata-dagger-ksp:check` — `BUILD SUCCESSFUL`
- [x] `internal`-модуль стека из подключённого модуля доходит до приложения: `CreateAppStacksSpec`

## PR 7: экран и его контейнер — в одном стеке
**Объём:** указатель и проверка в `strata-dagger-ksp`; 14 файлов

### Задача 9: Ошибка про контейнер в другом стеке
- Изменить: `strata-dagger/src/commonMain/kotlin/io/github/nakulov/strata/dagger/index/ModuleIndex.kt` — `ownContainer`, `parentContainer`
- Изменить: `strata-dagger/api/android/strata-dagger.api`, `strata-dagger/api/desktop/strata-dagger.api` — создаёт команда
- Создать: `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/container/StrayScreen.kt` — экран без своего контейнера и текст ошибки
- Создать: `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/container/FindStrayScreens.kt` — поиск; вход: `findStrayScreens(screens: List<RouteEntry>): List<StrayScreen>`
- Изменить: `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/route/RouteEntry.kt`, `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/entry/ScreenEntryReader.kt`, `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/code/IndexFile.kt`, `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/index/IndexReader.kt`, `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/index/IndexedModules.kt` — контейнер в указателе
- Изменить: `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/app/AppGenerator.kt` — показывает ошибку при сборке приложения
- Создать: `strata-dagger-ksp/src/test/kotlin/io/github/nakulov/strata/dagger/ksp/container/FindStrayScreensSpec.kt`, `FindStrayScreensSpecData.kt` — модуль и приложение
- Изменить: `strata-dagger-ksp/src/test/kotlin/io/github/nakulov/strata/dagger/ksp/ScreenEntryProcessorSpecData.kt` — текст указателя

- [x] 1. Падающий тест: модуль, где контейнер лежит в другом стеке, сам собирается, а приложение с ним — нет; если контейнер в стеке экрана объявил другой модуль, приложение собирается

`FindStrayScreensSpec.kt`:
```kotlin
package io.github.nakulov.strata.dagger.ksp.container

import io.github.nakulov.kotestkit.TestOptions
import io.github.nakulov.kotestkit.case
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.kotestkit.withGivens
import io.github.nakulov.strata.dagger.ksp.SCREEN_CODE
import io.github.nakulov.strata.dagger.ksp.fixture.compileEntry
import io.github.nakulov.strata.dagger.ksp.fixture.compileWithLibrary
import io.github.nakulov.strata.dagger.ksp.makeCompiled
import io.kotest.core.spec.style.BehaviorSpec

class FindStrayScreensSpec : BehaviorSpec({
    // Модуль, где экран объявлен в основном стеке, а его контейнер — в FilterStack.
    val library = compileEntry(SCREEN_CODE, STRAY_LIBRARY_CODE)

    // Контейнер нужного стека может объявить другой модуль: пока приложение не собрано, это не ошибка.
    shouldReturnTest(expected = makeCompiled(), options = TestOptions(name = "сам модуль собирается")) {
        library.outcome
    }

    withGivens(
        nameFn = { case -> "контейнер в стеке экрана: ${case.arg1}" },
        case(
            arg1 = "не объявлен",
            arg2 = STRAY_APP_CODE,
            arg3 = makeStrayScreen(),
        ),
        case(
            arg1 = "объявлен в другом модуле",
            arg2 = CONTAINER_APP_CODE,
            arg3 = makeCompiled(),
        ),
    ) { _, app, expected ->
        shouldReturnTest(expected) { compileWithLibrary(library, app).outcome }
    }
})
```

`FindStrayScreensSpecData.kt`:
```kotlin
package io.github.nakulov.strata.dagger.ksp.container

import io.github.nakulov.strata.dagger.ksp.COMPILATION_ERROR
import io.github.nakulov.strata.dagger.ksp.CONTAINER_CODE
import io.github.nakulov.strata.dagger.ksp.HOME_VIEW_CODE
import io.github.nakulov.strata.dagger.ksp.SEARCH_STACKS_CODE
import io.github.nakulov.strata.dagger.ksp.VIEW_MODEL_CODE

const val STRAY_LIBRARY_CODE = """
package search

import androidx.compose.runtime.Composable
import io.github.nakulov.strata.dagger.container.*
import io.github.nakulov.strata.dagger.entry.*
import io.github.nakulov.strata.dagger.screen.*
import io.github.nakulov.strata.dagger.stack.*
import io.github.nakulov.strata.navigation.Route
import io.github.nakulov.strata.navigation.screen.ContainerScope
import io.github.nakulov.strata.screen.news.*
import io.github.nakulov.strata.screen.view.*
import javax.inject.Inject

interface FilterStack : Stack
object HomeRoute : Route
object ItemRoute : Route
class ItemParams(val title: String)

@ScreenEntry(stack = FilterStack::class)
internal val homeEntry = createCustomContainerEntry<HomeRoute, HomeStacks, HomeScreen>()

@ScreenEntry
internal val itemEntry =
    createNestedScreenEntry<ItemRoute, SearchViewModel, ItemParams, SearchView, SearchViewModel>(
        paramsFunction = { _, _ -> ItemParams(title = "title") },
    )
$SEARCH_STACKS_CODE
$HOME_VIEW_CODE
$CONTAINER_CODE
$VIEW_MODEL_CODE"""

// Без StrataAppModule в modules: к ошибке стека не добавляются ошибки Dagger.
const val STRAY_APP_CODE = """
package app

import dagger.Component
import io.github.nakulov.strata.dagger.app.StrataApp

@StrataApp
@Component
interface AppComponent
"""

const val CONTAINER_APP_CODE = """
package app

import dagger.Component
import io.github.nakulov.strata.dagger.app.StrataApp
import io.github.nakulov.strata.dagger.entry.*
import io.github.nakulov.strata.dagger.stack.*
import search.*

@StrataApp
@Component(modules = [StrataAppModule::class])
interface AppComponent {
    fun getMainStack(): StackFactory<MainStack>
}

@ScreenEntry
internal val mainHomeEntry = createCustomContainerEntry<HomeRoute, HomeStacks, HomeScreen>()
"""

fun makeStrayScreen(): List<String> {
    return listOf(
        COMPILATION_ERROR,
        "Source0.kt:8: Экран ItemRoute объявлен в MainStack, а его контейнер с SearchViewModel — в FilterStack: " +
            "укажи один стек",
    )
}
```

`ScreenEntryProcessorSpecData.kt`, `INDEX_CODE`:
```diff
   stack = MainStack::class,
+  ownContainer = "",
+  parentContainer = "",
 )
```

- [x] 2. Запустить `./gradlew :strata-dagger-ksp:test --tests '*FindStrayScreensSpec*'` — падает: в случае «не объявлен» приложение собирается, ошибки про контейнер нет
- [x] 3. Контейнер в указателе

`ModuleIndex.kt`:
```diff
  * @property stack стек экрана
+ * @property ownContainer полное имя ViewModel контейнера, если экран сам контейнер; иначе пусто
+ * @property parentContainer полное имя ViewModel контейнера, данные которого нужны экрану; иначе пусто
  */
@@
     val stack: KClass<out Stack>,
+    val ownContainer: String,
+    val parentContainer: String,
 )
```

`RouteEntry.kt`:
```diff
     val stack: ClassName,
+    // Полное имя ViewModel контейнера: своей, если экран сам контейнер, и той, данные которой экрану нужны.
+    val ownContainer: String? = null,
+    val parentContainer: String? = null,
 ) {
```

`ScreenEntryReader.kt`:
```diff
         val name = property.toMemberName()
+        val kind = reading.kind
         val routeEntry = RouteEntry(
             route = route.toClassName(),
             entry = name.canonicalName,
             stack = stack,
+            ownContainer = reading.content
+                .viewModel
+                .canonicalName
+                .takeIf { _ -> kind is ScreenKind.Container },
+            parentContainer = (kind as? ScreenKind.Nested)?.containerViewModel
+                ?.canonicalName,
         )
@@
             routeEntry = routeEntry,
-            kind = reading.kind,
+            kind = kind,
```

`IndexFile.kt`:
```diff
         .addMember(format = "stack = %T::class", routeEntry.stack)
+        // Аннотация не хранит null: нет контейнера — пустая строка.
+        .addMember(format = "ownContainer = %S", routeEntry.ownContainer.orEmpty())
+        .addMember(format = "parentContainer = %S", routeEntry.parentContainer.orEmpty())
         .build()
```

`IndexReader.kt`:
```diff
             stack = readClass(annotation, name = "stack"),
+            ownContainer = findContainer(annotation, name = "ownContainer"),
+            parentContainer = findContainer(annotation, name = "parentContainer"),
         )
@@
         return (annotation.getArgument(name) as KSType).toClassName()
     }
 
+    // Пустая строка в указателе — контейнера нет.
+    private fun findContainer(annotation: KSAnnotation, name: String): String? {
+        val container = annotation.getArgument(name) as String
+        return container.takeIf { value -> value.isNotEmpty() }
+    }
+
```

`IndexedModules.kt`:
```diff
 import io.github.nakulov.strata.dagger.ksp.duplicate.Declared
+import io.github.nakulov.strata.dagger.ksp.route.RouteEntry
@@
-    val declared: List<Declared>
+    val routeEntries: List<RouteEntry>
         get() = screens.map { screen -> screen.routeEntry }
-            .map { routeEntry -> routeEntry.declared } + contracts.map { contract -> contract.declared }
+
+    val declared: List<Declared>
+        get() = routeEntries.map { routeEntry -> routeEntry.declared } +
+            contracts.map { contract -> contract.declared }
 }
```

- [x] 4. Проверка

`StrayScreen.kt`:
```kotlin
package io.github.nakulov.strata.dagger.ksp.container

import com.squareup.kotlinpoet.ClassName
import io.github.nakulov.strata.dagger.ksp.route.RouteEntry

// Экран, которому нужны данные контейнера, а контейнер есть только в других стеках: containerStacks. container —
// полное имя ViewModel контейнера.
internal data class StrayScreen(
    val screen: RouteEntry,
    val container: String,
    val containerStacks: List<ClassName>,
) {

    val message: String
        get() {
            val containerName = container.substringAfterLast(delimiter = ".")
            val stacks = containerStacks.joinToString { stack -> stack.simpleName }
            return "Экран ${screen.route.simpleName} объявлен в ${screen.stack.simpleName}, а его контейнер с " +
                "$containerName — в $stacks: укажи один стек"
        }
}
```

`FindStrayScreens.kt`:
```kotlin
package io.github.nakulov.strata.dagger.ksp.container

import io.github.nakulov.strata.dagger.ksp.route.RouteEntry

// Контейнера нет ни в одном стеке — не ошибка стека: его модуль может быть ещё не подключён.
internal fun findStrayScreens(screens: List<RouteEntry>): List<StrayScreen> {
    val stacksByContainer = screens.filter { screen -> screen.ownContainer != null }
        .groupBy(
            keySelector = { screen -> screen.ownContainer },
            valueTransform = { screen -> screen.stack },
        )
    return screens.mapNotNull { screen ->
        screen.parentContainer?.let { container ->
            val stacks = stacksByContainer[container].orEmpty()
            val stray = StrayScreen(
                screen = screen,
                container = container,
                containerStacks = stacks.distinct()
                    .sorted(),
            )
            stray.takeIf { _ -> stacks.isNotEmpty() && screen.stack !in stacks }
        }
    }
}
```

`AppGenerator.kt`:
```diff
-import io.github.nakulov.strata.dagger.ksp.duplicate.Duplicate
+import io.github.nakulov.strata.dagger.ksp.container.findStrayScreens
 import io.github.nakulov.strata.dagger.ksp.duplicate.findDuplicates
@@
-        val duplicates = findAppDuplicates(connected, own)
-        // Исходников подключённых модулей здесь нет, поэтому ошибка — на компоненте. Компонентов несколько — на первом:
-        // причина одна.
-        duplicates.forEach { duplicate -> logger.error(duplicate.message, apps.first()) }
         val all = IndexedModules(
             screens = connected.screens + own.screens,
             contracts = connected.contracts + own.contracts,
         )
         val stacks = createAppStacks(resolver, all.screens)
+        // Контейнер ищут среди экранов всего приложения: в стеке экрана его мог объявить другой модуль.
+        val strayMessages = findStrayScreens(all.routeEntries).map { stray -> stray.message }
+        val messages = findAppDuplicates(connected, own) + strayMessages
+        // Исходников подключённых модулей здесь нет, поэтому ошибка — на компоненте. Компонентов несколько — на первом:
+        // причина одна.
+        messages.forEach { message -> logger.error(message, apps.first()) }
@@
-                } else if (duplicates.isEmpty()) {
+                } else if (messages.isEmpty()) {
@@
-    private fun findAppDuplicates(connected: IndexedModules, own: IndexedModules): List<Duplicate> {
+    private fun findAppDuplicates(connected: IndexedModules, own: IndexedModules): List<String> {
@@
         return findDuplicates(allDeclared.sortedBy { declared -> declared.entry })
+            .map { duplicate -> duplicate.message }
     }
```

- [x] 5. Запустить `./gradlew :strata-dagger:updateKotlinAbi` — `BUILD SUCCESSFUL`; в `api/*/strata-dagger.api` у `ModuleIndex` появились `ownContainer` и `parentContainer`
- [x] 6. Запустить `./gradlew :strata-dagger-ksp:test --tests '*FindStrayScreensSpec*' --tests '*ScreenEntryProcessorSpec*' --tests '*AppGeneratorSpec*'` — `BUILD SUCCESSFUL`
- [x] 7. Запустить `./gradlew :strata-dagger:check :strata-dagger-ksp:check` — `BUILD SUCCESSFUL`
- [x] 8. Коммит — «Экран и его контейнер лежат в одном стеке»

### Приёмка
- [x] Запустить `./gradlew :strata-dagger:check :strata-dagger-ksp:check :sample:dagger:app-desktop:check` — `BUILD SUCCESSFUL`
- [x] Ложных ошибок нет: модуль сам собирается, а контейнер в стеке экрана может объявить другой модуль — `FindStrayScreensSpec`

## PR 8: остальные ошибки стека видны при сборке
**Объём:** `strata-dagger-ksp` и таблица ошибок в README; 20 файлов

### Задача 10: `private`-стек и `@StackScope` на частях экрана
- Создать: `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/entry/FindStackScopeMessages.kt` — `@StackScope` на частях экрана; вход: `findStackScopeMessages(parts: List<KSType>): List<String>`
- Изменить: `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/entry/EntryMistakes.kt:17`, `CustomScreenMistakes.kt`, `CustomScreenTypes.kt`, `CustomScreenTypesReader.kt:32`, `CustomContentReader.kt:21` (тот же пакет `entry`) — проверка частей в обоих видах экранов
- Изменить: `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/entry/ScreenEntryReader.kt:61` — стек `private`
- Изменить: `strata-dagger-ksp/src/test/kotlin/io/github/nakulov/strata/dagger/ksp/entry/EntryMistakesSpec.kt`, `EntryMistakesSpecData.kt`, `CustomScreenMistakesSpec.kt`, `CustomScreenMistakesSpecData.kt` — случаи; новые импорты сдвигают строки в ожидаемых ошибках

- [x] 1. Падающий тест: `private`-стек; `@StackScope` на View, ViewModel, Router и на своём классе экрана

`EntryMistakesSpec.kt`:
```diff
             arg2 = makePrivateEntry(),
             arg3 = makePrivateError(),
         ),
+        case(
+            arg1 = "стек private",
+            arg2 = makePrivateStackEntry(),
+            arg3 = makePrivateStackError(),
+        ),
         case(
             arg1 = "у View другое состояние",
@@
             arg2 = makePrivateScopedEntry(),
             arg3 = makePrivateScopedError(),
         ),
+        case(
+            arg1 = "@StackScope на View, ViewModel и Router",
+            arg2 = makeStackScopedEntry(),
+            arg3 = makeStackScopedError(),
+        ),
         case(
             arg1 = "состояние через typealias",
```

`EntryMistakesSpecData.kt`:
```diff
 private const val STATES_MISMATCH_TEXT = "ItemView не подходит к ItemViewModel: разные состояния"
-private const val ENTRY_PLACE = "Source1.kt:12"
+private const val STACK_SCOPE_REASON = "один объект достался бы всем экранам стека"
+private const val ENTRY_PLACE = "Source1.kt:14"
 private const val GENERATED_STATE = "GeneratedState"
@@
     return makeError(PRIVATE_TEXT)
 }
 
+fun makePrivateStackEntry(): String {
+    return makeMistakenEntry(
+        code = """@ScreenEntry(stack = FilterStack::class) internal val searchEntry =
+            createScreenEntry<SearchRoute, SearchView, SearchViewModel>()
+
+        private interface FilterStack : Stack
+        """,
+    )
+}
+
+fun makePrivateStackError(): List<String> {
+    return makeError(text = "Стек FilterStack не может быть private: приложение его не увидит, убери private")
+}
+
 fun makeOtherStateEntry(): String {
@@
     )
 }
 
+fun makeStackScopedEntry(): String {
+    return makeEntryCode(
+        code = """@ScreenEntry internal val itemEntry = createScreenEntry<SearchRoute, ItemView, ItemViewModel>()
+
+        @StackScope
+        class ItemView @Inject constructor() : StrataView<SearchViewState, NoEvents, NoActions>() {
+            @Composable
+            override fun Content(state: SearchViewState, actions: NoActions) = Unit
+        }
+
+        @StackScope
+        class ItemRouter @Inject constructor(logger: StrataScreenLogger) :
+            Router<NoNavigation, NoActions>(NoNavigation::class, logger) {
+            override fun onNavigation(news: NoNavigation) = Unit
+        }
+
+        @StackScope
+        class ItemViewModel @Inject constructor() :
+            StrataViewModel<SearchViewState, NoEvents, NoActions, ItemRouter>(
+                features = emptyList(),
+                eventClass = NoEvents::class,
+            ) {
+            override val viewState: StateFlow<SearchViewState> = MutableStateFlow(SearchViewState())
+            override val actions: NoActions = NoActions
+        }
+        """,
+    )
+}
+
+fun makeStackScopedError(): List<String> {
+    return listOf(
+        COMPILATION_ERROR,
+        "$ENTRY_PLACE: Убери @StackScope с ItemView: $STACK_SCOPE_REASON",
+        "$ENTRY_PLACE: Убери @StackScope с ItemViewModel: $STACK_SCOPE_REASON",
+        "$ENTRY_PLACE: Убери @StackScope с ItemRouter: $STACK_SCOPE_REASON",
+    )
+}
+
 fun makeAliasStateEntry(): String {
@@
         import io.github.nakulov.strata.dagger.scope.ScreenScope
+        import io.github.nakulov.strata.dagger.stack.*
+        import io.github.nakulov.strata.screen.log.StrataScreenLogger
         import io.github.nakulov.strata.screen.news.*
```

`CustomScreenMistakesSpec.kt`:
```diff
             arg2 = makeScopedViewScreen(),
             arg3 = makeScopedViewScreenError(),
         ),
+        case(
+            arg1 = "с @StackScope",
+            arg2 = makeStackScopedScreen(),
+            arg3 = makeStackScopedScreenError(),
+        ),
         // Все ошибки сразу: иначе их пришлось бы исправлять по одной за сборку.
```

`CustomScreenMistakesSpecData.kt`:
```diff
 // Первая строка кода случая в makeScreenCode.
-private const val ENTRY_PLACE = "Source1.kt:12"
+private const val ENTRY_PLACE = "Source1.kt:13"
@@
     )
 }
 
+fun makeStackScopedScreen(): String {
+    return makeScreenCode(
+        code = """$ENTRY
+        @StackScope class SearchScreen @Inject constructor($PARTS) : $BASE""",
+    )
+}
+
+fun makeStackScopedScreenError(): List<String> {
+    return listOf(
+        COMPILATION_ERROR,
+        "$ENTRY_PLACE: Убери @StackScope с SearchScreen: один объект достался бы всем экранам стека",
+    )
+}
+
 fun makeMistakenScreen(): String {
@@
-        "Source1.kt:20: [Dagger/MissingBinding] search.PartsHolder cannot be provided without an @Inject constructor " +
+        "Source1.kt:21: [Dagger/MissingBinding] search.PartsHolder cannot be provided without an @Inject constructor " +
             "or an @Provides-annotated method.",
@@
         import io.github.nakulov.strata.dagger.screen.*
+        import io.github.nakulov.strata.dagger.stack.*
         import io.github.nakulov.strata.screen.news.*
```

- [x] 2. Запустить `./gradlew :strata-dagger-ksp:test --tests '*EntryMistakesSpec*' --tests '*CustomScreenMistakesSpec*'` — падает: в трёх новых случаях нет ожидаемых текстов про `private` и `@StackScope`
- [x] 3. Минимальный код

`FindStackScopeMessages.kt`:
```kotlin
package io.github.nakulov.strata.dagger.ksp.entry

import com.google.devtools.ksp.symbol.KSType
import io.github.nakulov.strata.dagger.ksp.symbol.StrataTypes
import io.github.nakulov.strata.dagger.ksp.symbol.expandAlias
import io.github.nakulov.strata.dagger.ksp.symbol.getShortName
import io.github.nakulov.strata.dagger.ksp.symbol.hasAnnotation

// parts — классы, которые принадлежат одному экрану. С @StackScope Dagger отдал бы один объект всем экранам стека.
internal fun findStackScopeMessages(parts: List<KSType>): List<String> {
    return parts.map { part -> part.expandAlias() }
        .filter { part ->
            val declaration = part.declaration
            declaration.hasAnnotation(StrataTypes.STACK_SCOPE)
        }
        .map { part -> "Убери @StackScope с ${part.getShortName()}: один объект достался бы всем экранам стека" }
}
```

`EntryMistakes.kt`:
```diff
         val differences = findDifferences(types.view, types.viewModel)
+        val parts = listOf(
+            view,
+            viewModel,
+            types.router,
+        )
         return listOfNotNull(
@@
             findScopedViewMessage(view),
-        )
+        ) + findStackScopeMessages(parts)
     }
```

`CustomScreenTypes.kt` — новое содержимое файла:
```kotlin
package io.github.nakulov.strata.dagger.ksp.entry

import com.google.devtools.ksp.symbol.KSType
import com.squareup.kotlinpoet.ClassName
import com.squareup.kotlinpoet.TypeName

// Типы, с которыми класс экрана наследует InjectedScreen. parts — те же ViewModel и Router для проверки аннотаций.
internal data class CustomScreenTypes(
    val viewModel: ClassName,
    val router: TypeName,
    val parts: List<KSType>,
)
```

`CustomScreenTypesReader.kt`:
```diff
-        return CustomScreenTypes(viewModel = viewModelClass.toClassName(), router = router.toTypeName())
+        return CustomScreenTypes(
+            viewModel = viewModelClass.toClassName(),
+            router = router.toTypeName(),
+            parts = listOf(viewModel, router),
+        )
```

`CustomContentReader.kt`:
```diff
-        return ContentReading(content = content, messages = mistakes.find(screen))
+        return ContentReading(content = content, messages = mistakes.find(screen, screenTypes.parts))
```

`CustomScreenMistakes.kt`:
```diff
-    fun find(screen: KSType): List<String> {
+    // parts — ViewModel и Router экрана.
+    fun find(screen: KSType, parts: List<KSType>): List<String> {
         val name = screen.getShortName()
         val screenClass = screen.declaration as KSClassDeclaration
+        val view = findView(screenClass)
         return listOfNotNull(
@@
-            findView(screenClass)?.let { view -> findScopedViewMessage(view) },
-        )
+            view?.let { type -> findScopedViewMessage(type) },
+        ) + findStackScopeMessages(parts = listOfNotNull(screen, view) + parts)
     }
```

`ScreenEntryReader.kt`:
```diff
-        val messages = findMessages(property, reading)
+        val messages = findMessages(
+            property,
+            stack,
+            reading,
+        )
@@
-    private fun findMessages(property: KSPropertyDeclaration, reading: ContentReading): List<String> {
+    private fun findMessages(
+        property: KSPropertyDeclaration,
+        stack: KSClassDeclaration,
+        reading: ContentReading,
+    ): List<String> {
         if (property.parentDeclaration != null) return listOf(NOT_SCREEN_ENTRY)
-        val privateMessage = PRIVATE_ENTRY.takeIf { _ -> property.isPrivate() }
-        return listOfNotNull(privateMessage) + reading.messages
+        val ownMessages = listOfNotNull(
+            PRIVATE_ENTRY.takeIf { _ -> property.isPrivate() },
+            "Стек ${stack.simpleName.asString()} не может быть private: приложение его не увидит, убери private"
+                .takeIf { _ -> stack.isPrivate() },
+        )
+        return ownMessages + reading.messages
     }
```

- [x] 4. Запустить `./gradlew :strata-dagger-ksp:test --tests '*EntryMistakesSpec*' --tests '*CustomScreenMistakesSpec*'` — `BUILD SUCCESSFUL`
- [x] 5. Запустить `./gradlew :strata-dagger-ksp:check` — `BUILD SUCCESSFUL`
- [x] 6. Коммит — «Стек private и @StackScope на частях экрана — ошибки сборки»

### Задача 11: Ошибки стека при сборке приложения
- Создать: `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/app/FindHiddenStacks.kt` — `internal`-стеки подключённых модулей; вход: `findHiddenStacks(resolver: Resolver, stacks: List<AppStack>): List<ClassName>`
- Создать: `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/app/FindEmptyStacks.kt` — стеки без экранов, которые просит компонент; вход: `findEmptyStacks(app: KSClassDeclaration, known: Set<ClassName>): List<ClassName>`
- Изменить: `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/app/AppGenerator.kt` — показывает ошибки
- Изменить: `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/symbol/StrataTypes.kt` — `STACK_FACTORY`
- Создать: `strata-dagger-ksp/src/test/kotlin/io/github/nakulov/strata/dagger/ksp/app/FindEmptyStacksSpec.kt`, `FindEmptyStacksSpecData.kt` — стек без экранов
- Создать: `strata-dagger-ksp/src/test/kotlin/io/github/nakulov/strata/dagger/ksp/app/FindHiddenStacksSpec.kt`, `FindHiddenStacksSpecData.kt` — `internal`-стек
- Изменить: `strata-dagger/README.md` — таблица ошибок и ограничения стека

- [x] 1. Падающий тест: компонент просит `StackFactory<EmptyStack>`, экранов в нём нет; `internal`-стек подключённого модуля — ошибка, а самого приложения — нет

`FindEmptyStacksSpec.kt`:
```kotlin
package io.github.nakulov.strata.dagger.ksp.app

import io.github.nakulov.kotestkit.TestOptions
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.strata.dagger.ksp.SCREEN_CODE
import io.github.nakulov.strata.dagger.ksp.fixture.compileEntry
import io.kotest.core.spec.style.BehaviorSpec

class FindEmptyStacksSpec : BehaviorSpec({
    shouldReturnTest(
        expected = makeEmptyStack(),
        options = TestOptions(name = "компонент просит стек без экранов"),
    ) {
        compileEntry(SCREEN_CODE, EMPTY_STACK_APP_CODE).outcome
    }
})
```

`FindEmptyStacksSpecData.kt`:
```kotlin
package io.github.nakulov.strata.dagger.ksp.app

import io.github.nakulov.strata.dagger.ksp.COMPILATION_ERROR

// Без StrataAppModule в modules, как BARE_APP_CODE: иначе добавилась бы ошибка Dagger о ненайденном модуле.
const val EMPTY_STACK_APP_CODE = """
package app

import dagger.Component
import io.github.nakulov.strata.dagger.app.StrataApp
import io.github.nakulov.strata.dagger.stack.*

interface EmptyStack : Stack

@StrataApp
@Component
interface AppComponent {
    fun getEmptyStack(): StackFactory<EmptyStack>
}
"""

fun makeEmptyStack(): List<String> {
    return listOf(
        COMPILATION_ERROR,
        "Source1.kt:11: В EmptyStack нет экранов: добавь @ScreenEntry(stack = EmptyStack::class) или подключи " +
            "модуль с ними",
        "Source1.kt:11: [Dagger/MissingBinding] io.github.nakulov.strata.dagger.stack.StackFactory<app.EmptyStack> " +
            "cannot be provided without an @Inject constructor or an @Provides-annotated method.",
    )
}
```

`FindHiddenStacksSpec.kt`:
```kotlin
package io.github.nakulov.strata.dagger.ksp.app

import io.github.nakulov.kotestkit.TestOptions
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.strata.dagger.ksp.SCREEN_CODE
import io.github.nakulov.strata.dagger.ksp.fixture.compileEntry
import io.github.nakulov.strata.dagger.ksp.fixture.compileWithLibrary
import io.github.nakulov.strata.dagger.ksp.makeCompiled
import io.kotest.core.spec.style.BehaviorSpec

class FindHiddenStacksSpec : BehaviorSpec({
    shouldReturnTest(
        expected = makeHiddenStack(),
        options = TestOptions(name = "internal-стек подключённого модуля"),
    ) {
        val library = compileEntry(SCREEN_CODE, HIDDEN_STACK_CODE)
        compileWithLibrary(library, BARE_APP_CODE).outcome
    }

    shouldReturnTest(expected = makeCompiled(), options = TestOptions(name = "internal-стек самого приложения")) {
        val app = compileEntry(
            SCREEN_CODE,
            HIDDEN_STACK_CODE,
            EMPTY_APP_CODE,
        )
        app.outcome
    }
})
```

`FindHiddenStacksSpecData.kt`:
```kotlin
package io.github.nakulov.strata.dagger.ksp.app

import io.github.nakulov.strata.dagger.ksp.COMPILATION_ERROR
import io.github.nakulov.strata.dagger.ksp.VIEW_MODEL_CODE

const val HIDDEN_STACK_CODE = """
package search

import io.github.nakulov.strata.dagger.entry.*
import io.github.nakulov.strata.dagger.stack.*

internal interface FilterStack : Stack

@ScreenEntry(stack = FilterStack::class)
internal val searchEntry = createScreenEntry<SearchRoute, SearchView, SearchViewModel>()
$VIEW_MODEL_CODE"""

fun makeHiddenStack(): List<String> {
    return listOf(
        COMPILATION_ERROR,
        "Source0.kt:8: Стек FilterStack — internal в подключённом модуле: приложение его не увидит, убери internal",
    )
}
```

- [x] 2. Запустить `./gradlew :strata-dagger-ksp:test --tests '*FindEmptyStacksSpec*' --tests '*FindHiddenStacksSpec*'` — падает: у стека без экранов есть только ошибка Dagger, у `internal`-стека подключённого модуля нет текста про `internal`
- [x] 3. Минимальный код

`StrataTypes.kt`:
```diff
     const val STACK = "io.github.nakulov.strata.dagger.stack.Stack"
+    const val STACK_FACTORY = "io.github.nakulov.strata.dagger.stack.StackFactory"
     const val STACK_MODULES = "io.github.nakulov.strata.dagger.stack.StackModules"
```

`FindEmptyStacks.kt`:
```kotlin
package io.github.nakulov.strata.dagger.ksp.app

import com.google.devtools.ksp.symbol.KSClassDeclaration
import com.google.devtools.ksp.symbol.KSType
import com.squareup.kotlinpoet.ClassName
import com.squareup.kotlinpoet.ksp.toClassName
import io.github.nakulov.strata.dagger.ksp.symbol.StrataTypes
import io.github.nakulov.strata.dagger.ksp.symbol.expandAlias
import io.github.nakulov.strata.dagger.ksp.symbol.getQualifiedName

// Стеки, фабрику которых просит компонент приложения, а экранов в них нет. known — стеки с экранами и основной.
internal fun findEmptyStacks(app: KSClassDeclaration, known: Set<ClassName>): List<ClassName> {
    val functionTypes = app.getAllFunctions()
        .mapNotNull { function -> function.returnType }
    val propertyTypes = app.getAllProperties()
        .map { property -> property.type }
    return (functionTypes + propertyTypes).map { reference -> reference.resolve() }
        .map { type -> type.expandAlias() }
        .filter { type -> type.getQualifiedName() == StrataTypes.STACK_FACTORY }
        .mapNotNull { type -> findStack(type) }
        .filterNot { stack -> stack in known }
        .distinct()
        .toList()
}

private fun findStack(factory: KSType): ClassName? {
    val argument = factory.arguments
        .single()
    val stack = argument.type
        ?.resolve()
        ?.expandAlias()
    val declaration = stack?.declaration as? KSClassDeclaration
    return declaration?.toClassName()
}
```

`FindHiddenStacks.kt`:
```kotlin
package io.github.nakulov.strata.dagger.ksp.app

import com.google.devtools.ksp.getClassDeclarationByName
import com.google.devtools.ksp.isInternal
import com.google.devtools.ksp.processing.Resolver
import com.squareup.kotlinpoet.ClassName
import io.github.nakulov.strata.dagger.ksp.code.AppStack

// internal-стеки подключённых модулей: созданный код называет стек по имени, а приложение его не видит. У стека из
// самого приложения есть исходный файл: такому стеку internal не мешает.
internal fun findHiddenStacks(resolver: Resolver, stacks: List<AppStack>): List<ClassName> {
    return stacks.map { stack -> stack.stack }
        .filter { stack ->
            val declaration = requireNotNull(resolver.getClassDeclarationByName(stack.canonicalName))
            declaration.isInternal() && declaration.containingFile == null
        }
}
```

`AppGenerator.kt`:
```diff
         val stacks = createAppStacks(resolver, all.screens)
-        // Контейнер ищут среди экранов всего приложения: в стеке экрана его мог объявить другой модуль.
-        val strayMessages = findStrayScreens(all.routeEntries).map { stray -> stray.message }
-        val messages = findAppDuplicates(connected, own) + strayMessages
+        val stackMessages = findStackMessages(
+            resolver,
+            all,
+            stacks,
+        )
+        val messages = findAppDuplicates(connected, own) + stackMessages
@@
-                val error = findError(
-                    resolver,
-                    packageName,
-                    samePackage,
+                val errors = findErrors(
+                    resolver = resolver,
+                    packageName = packageName,
+                    apps = samePackage,
+                    stacks = stacks,
                 )
-                if (error != null) {
-                    logger.error(error, samePackage.last())
-                } else if (messages.isEmpty()) {
+                errors.forEach { error -> logger.error(error, samePackage.last()) }
+                if (errors.isEmpty() && messages.isEmpty()) {
                     generateApp(
@@
-    private fun findError(
+    private fun findStackMessages(
+        resolver: Resolver,
+        all: IndexedModules,
+        stacks: List<AppStack>,
+    ): List<String> {
+        val hiddenMessages = findHiddenStacks(resolver, stacks).map { stack ->
+            "Стек ${stack.simpleName} — internal в подключённом модуле: приложение его не увидит, убери internal"
+        }
+        // Контейнер ищут среди экранов всего приложения: в стеке экрана его мог объявить другой модуль.
+        val strayMessages = findStrayScreens(all.routeEntries).map { stray -> stray.message }
+        return hiddenMessages + strayMessages
+    }
+
+    private fun findErrors(
         resolver: Resolver,
         packageName: String,
         apps: List<KSClassDeclaration>,
-    ): String? {
+        stacks: List<AppStack>,
+    ): List<String> {
         val existing = resolver.getClassDeclarationByName(name = "$packageName.${StrataNames.APP_MODULE}")
-        return APP_MODULE_EXISTS.takeIf { _ -> existing != null || apps.size > 1 }
+        return if (existing != null || apps.size > 1) {
+            listOf(APP_MODULE_EXISTS)
+        } else {
+            createEmptyMessages(apps.first(), stacks)
+        }
+    }
+
+    private fun createEmptyMessages(app: KSClassDeclaration, stacks: List<AppStack>): List<String> {
+        val known = stacks.map { stack -> stack.stack }
+            .toSet()
+        return findEmptyStacks(app, known).map { stack ->
+            val name = stack.simpleName
+            "В $name нет экранов: добавь @ScreenEntry(stack = $name::class) или подключи модуль с ними"
+        }
     }
```

- [x] 4. README `strata-dagger`
```diff
   сборки.
+- Контейнер и экраны с его данными — в одном стеке. Иначе сборка упадёт.
 - Первый маршрут стека пишет приложение, когда создаёт навигацию.
@@
   ошибки не будет. Объект, один на всё приложение, помечают `@Singleton`.
+- На ViewModel, View, Router и свой класс экрана `@StackScope` не ставят: сборка упадёт.
@@
 | `Маршрут search.SearchRoute объявлен в MainStack дважды` | оставь одно объявление: все они названы в тексте ошибки          |
+| `Стек FilterStack не может быть private`            | сделай его `public`: его видит приложение                             |
+| `Стек FilterStack — internal в подключённом модуле` | сделай его `public`; `internal` можно только стеку самого приложения  |
 | `@StackModules ставится на стек`                    | унаследуй интерфейс от `Stack`                                        |
+| `Убери @StackScope с SearchViewModel`               | убери аннотацию: один объект достался бы всем экранам стека           |
+| `Экран ItemRoute объявлен в MainStack, а его контейнер с FilterViewModel — в FilterStack` | укажи экрану и контейнеру один стек |
+| `В FilterStack нет экранов`                         | добавь `@ScreenEntry(stack = FilterStack::class)` или подключи модуль с такими экранами |
 | `Модуль из @StackModules не найден`                 | исправь ошибку компилятора в этом стеке                               |
@@
 Маршрут или контракт, объявленный в двух модулях, видит только приложение: сборка модулей пройдёт, а ошибка появится на
-компоненте с `@StrataApp`.
+компоненте с `@StrataApp`. Так же проверяется, что контейнер есть в стеке экрана: его мог объявить другой модуль.
```

- [x] 5. Запустить `./gradlew :strata-dagger-ksp:test --tests '*FindEmptyStacksSpec*' --tests '*FindHiddenStacksSpec*' --tests '*AppGeneratorSpec*'` — `BUILD SUCCESSFUL`
- [x] 6. Запустить `./gradlew :strata-dagger-ksp:check` — `BUILD SUCCESSFUL`
- [x] 7. Коммит — «Ошибки стека видны при сборке приложения»

### Приёмка
- [x] Запустить `./gradlew :strata-dagger-ksp:check :strata-dagger-gradle-test:check :sample:dagger:app-desktop:check` — `BUILD SUCCESSFUL`
- [x] Каждая ошибка из таблицы README про стек проверена текстом и строкой: `StackModulesEntriesSpec`, `FindStrayScreensSpec`, `EntryMistakesSpec`, `CustomScreenMistakesSpec`, `FindEmptyStacksSpec`, `FindHiddenStacksSpec`

## PR 9: при запуске понятно, почему экрана нет в стеке
**Объём:** `Screens` в `strata-navigation`, `strata-dagger`, карта маршрутов в `strata-dagger-ksp`; 19 файлов

### Задача 12: Свой текст ошибки у `Screens`
- Изменить: `strata-navigation/src/commonMain/kotlin/io/github/nakulov/strata/navigation/screen/Screens.kt:37` — `missingMessageFunction`
- Изменить: `strata-navigation/api/android/strata-navigation.api`, `strata-navigation/api/desktop/strata-navigation.api` — создаёт команда
- Изменить: `strata-navigation/src/commonTest/kotlin/io/github/nakulov/strata/navigation/screen/ScreensSpec.kt:22`, `ScreensSpecData.kt` — текст с пояснением

Новый код: параметра ещё нет, спека на старом коде не компилируется, красного прогона нет. Прежний текст без пояснения проверяет готовый случай спеки.

- [x] 1. Тест: текст даёт тот, кто собрал экраны

`ScreensSpec.kt`:
```diff
         screens.requireFactory(makeScreensItemRoute())
     }
+    // Пояснение даёт тот, кто собрал экраны: ядро не знает, почему экрана нет.
+    shouldThrowWithMessageTest<IllegalStateException>(message = EXPLAINED_ITEM_MESSAGE) {
+        makeExplainedScreens().requireFactory(makeScreensItemRoute())
+    }
```

`ScreensSpecData.kt`:
```diff
 const val UNREGISTERED_ITEM_MESSAGE = "Экран не зарегистрирован в Screens: Item"
+const val EXPLAINED_ITEM_MESSAGE = "Экран Item не подключён к приложению"
@@
     return Screens(setOf(makeHomeScreen(), makePickerScreen()))
 }
 
+fun makeExplainedScreens(): Screens {
+    return Screens(
+        factories = setOf(makeHomeScreen()),
+        missingMessageFunction = { route -> "Экран ${route::class.simpleName} не подключён к приложению" },
+    )
+}
+
```

- [x] 2. Минимальный код, `Screens.kt`:
```diff
  * @param factories описания экранов, по одному на класс маршрута
+ * @param missingMessageFunction текст ошибки для маршрута, экрана которого здесь нет; по умолчанию текст называет
+ * только маршрут
  * @throws IllegalArgumentException если класс маршрута повторяется
  */
 public class Screens(
     factories: Set<ScreenFactory<*>>,
+    private val missingMessageFunction: ((Route) -> String)? = null,
 ) {
@@
     internal fun requireFactory(route: Route): ScreenFactory<*> {
-        return checkNotNull(factoryByRoute[route::class]) { UNREGISTERED_ROUTE + route::class.simpleName }
+        return checkNotNull(factoryByRoute[route::class]) {
+            missingMessageFunction?.invoke(route) ?: (UNREGISTERED_ROUTE + route::class.simpleName)
+        }
     }
```

- [x] 3. Запустить `./gradlew :strata-navigation:updateKotlinAbi` — `BUILD SUCCESSFUL`; в `api/*/strata-navigation.api` у конструктора `Screens` появился второй параметр
- [x] 4. Запустить `./gradlew :strata-navigation:desktopTest --tests '*ScreensSpec*'` — `BUILD SUCCESSFUL`
- [x] 5. Запустить `./gradlew :strata-navigation:check` — `BUILD SUCCESSFUL`
- [x] 6. Коммит — «Screens принимает свой текст ошибки»

### Задача 13: Текст со стеком экрана
- Создать: `strata-dagger/src/commonMain/kotlin/io/github/nakulov/strata/dagger/stack/MissingRoute.kt` — текст ошибки; вход: `createMessage(route: Route): String`
- Изменить: `strata-dagger/src/commonMain/kotlin/io/github/nakulov/strata/dagger/stack/StackFactory.kt`, `strata-dagger/src/commonMain/kotlin/io/github/nakulov/strata/dagger/stack/StrataStack.kt` — передают карту маршрутов
- Изменить: `strata-dagger/src/commonMain/kotlin/io/github/nakulov/strata/dagger/app/StrataApp.kt` — KDoc про стеки
- Изменить: `strata-dagger/api/android/strata-dagger.api`, `strata-dagger/api/desktop/strata-dagger.api` — создаёт команда
- Изменить: `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/code/AppFile.kt`, `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/app/AppGenerator.kt` — `stacksByRoute` в созданном коде
- Изменить: `strata-dagger/src/desktopTest/kotlin/io/github/nakulov/strata/dagger/fixture/SearchRoute.kt:31` — маршрут без экрана
- Изменить: `strata-dagger/src/desktopTest/kotlin/io/github/nakulov/strata/dagger/stack/StackFactorySpec.kt`; создать рядом `StackFactorySpecData.kt` — оба текста
- Изменить: `strata-dagger-ksp/src/test/kotlin/io/github/nakulov/strata/dagger/ksp/app/AppGeneratorSpecData.kt`, `CreateAppStacksSpecData.kt` — текст созданного кода
- Изменить: `strata-dagger/README.md` — тексты ошибок

- [x] 1. Падающий тест: маршрут объявлен в другом стеке; маршрут не объявлен нигде

`SearchRoute.kt`:
```diff
     data object Lost : SearchRoute
 
+    // Экрана у маршрута нет ни в одном стеке.
+    @Serializable
+    @SerialName("undeclared")
+    data object Undeclared : SearchRoute
+
```

`StackFactorySpecData.kt`:
```kotlin
package io.github.nakulov.strata.dagger.stack

const val RESULTS_IN_MAIN_MESSAGE =
    "Экран Results объявлен в MainStack, а открыт в SuggestionsStack: открой его в MainStack или объяви и в " +
        "SuggestionsStack"
const val UNDECLARED_MESSAGE =
    "Экран Undeclared не объявлен ни в одном стеке: добавь @ScreenEntry или подключи его модуль к приложению"
```

`StackFactorySpec.kt`:
```diff
 import io.github.nakulov.kotestkit.TestOptions
+import io.github.nakulov.kotestkit.case
 import io.github.nakulov.kotestkit.shouldReturnTest
+import io.github.nakulov.kotestkit.shouldThrowWithMessageTest
+import io.github.nakulov.kotestkit.withGivens
+import io.github.nakulov.strata.dagger.fixture.SearchRoute
 import io.github.nakulov.strata.dagger.fixture.createStackOwner
 import io.github.nakulov.strata.dagger.graph.makeAppComponent
+import io.github.nakulov.strata.dagger.graph.makeResultsRoute
+import io.github.nakulov.strata.navigation.test.testNavigationHolder
@@
         component.getSuggestionsStack()
             .getOrCreate(owner)
     }
+
+    withGivens(
+        nameFn = { case -> "маршрут, которого нет в стеке: ${case.arg1}" },
+        case(
+            arg1 = "объявлен в другом стеке",
+            arg2 = makeResultsRoute(),
+            arg3 = RESULTS_IN_MAIN_MESSAGE,
+        ),
+        case(
+            arg1 = "не объявлен",
+            arg2 = SearchRoute.Undeclared,
+            arg3 = UNDECLARED_MESSAGE,
+        ),
+    ) { _, route, message ->
+        shouldThrowWithMessageTest<IllegalStateException>(message) {
+            val suggestions = component.getSuggestionsStack()
+                .getOrCreate(owner)
+            testNavigationHolder(
+                suggestions.screens,
+                route,
+                logger = mockk(),
+            )
+        }
+    }
 })
```

`AppGeneratorSpecData.kt`, `APP_MODULE_CODE`:
```diff
 import kotlin.OptIn
+import kotlin.String
+import kotlin.collections.List
+import kotlin.collections.Map
 import kotlin.collections.Set
@@
 internal object StrataAppModule {
+  private val stacksByRoute: Map<String, List<String>> = mapOf(
+        "app.HistoryRoute" to listOf("MainStack"),
+        "search.SearchRoute" to listOf("MainStack"),
+      )
+
   @Provides
-  public fun provideMainStack(components: MainStackComponent.Factory): StackFactory<MainStack> = StackFactory(MainStack::class) { lifecycle -> components.create(lifecycle).screens() }
+  public fun provideMainStack(components: MainStackComponent.Factory): StackFactory<MainStack> = StackFactory(MainStack::class, stacksByRoute) { lifecycle -> components.create(lifecycle).screens() }
 }
```
`CONTRACTS_APP_MODULE_CODE` — те же три импорта, та же строка функции, а поле:
```diff
 internal object StrataAppModule {
+  private val stacksByRoute: Map<String, List<String>> = emptyMap()
+
   @Provides
```

`CreateAppStacksSpecData.kt`, `TWO_STACKS_MODULE_CODE`:
```diff
 import kotlin.OptIn
+import kotlin.String
+import kotlin.collections.List
+import kotlin.collections.Map
 import kotlin.collections.Set
@@
 internal object StrataAppModule {
+  private val stacksByRoute: Map<String, List<String>> = mapOf(
+        "app.TitleRoute" to listOf("FilterStack"),
+        "search.SearchRoute" to listOf("MainStack", "FilterStack"),
+      )
+
   @Provides
-  public fun provideMainStack(components: MainStackComponent.Factory): StackFactory<MainStack> = StackFactory(MainStack::class) { lifecycle -> components.create(lifecycle).screens() }
+  public fun provideMainStack(components: MainStackComponent.Factory): StackFactory<MainStack> = StackFactory(MainStack::class, stacksByRoute) { lifecycle -> components.create(lifecycle).screens() }
 
   @Provides
-  public fun provideFilterStack(components: FilterStackComponent.Factory): StackFactory<FilterStack> = StackFactory(FilterStack::class) { lifecycle -> components.create(lifecycle).screens() }
+  public fun provideFilterStack(components: FilterStackComponent.Factory): StackFactory<FilterStack> = StackFactory(FilterStack::class, stacksByRoute) { lifecycle -> components.create(lifecycle).screens() }
 }
```

- [x] 2. Запустить `./gradlew :strata-dagger:desktopTest --tests '*StackFactorySpec*'` — падает на тексте: вместо «Экран Results объявлен в MainStack…» приходит «Экран не зарегистрирован в Screens: Results»
- [x] 3. Минимальный код

`MissingRoute.kt`:
```kotlin
package io.github.nakulov.strata.dagger.stack

import io.github.nakulov.strata.navigation.Route

// Объясняет, почему в стеке stackName нет экрана: объявлен в других стеках или не объявлен вовсе.
internal class MissingRoute(
    private val stackName: String,
    private val stacksByRoute: Map<String, List<String>>,
) {

    fun createMessage(route: Route): String {
        val routeClass = route::class
        val routeName = routeClass.simpleName
        val stacks = stacksByRoute[routeClass.qualifiedName]
            ?.joinToString()
        return if (stacks == null) {
            "Экран $routeName не объявлен ни в одном стеке: добавь @ScreenEntry или подключи его модуль к приложению"
        } else {
            "Экран $routeName объявлен в $stacks, а открыт в $stackName: открой его в $stacks или объяви и в $stackName"
        }
    }
}
```

`StrataStack.kt`:
```diff
 internal constructor(
     factories: Set<ScreenFactory<*>>,
+    missingRoute: MissingRoute,
 ) {
@@
-    public val screens: Screens = Screens(factories)
+    public val screens: Screens = Screens(
+        factories = factories,
+        missingMessageFunction = { route -> missingRoute.createMessage(route) },
+    )
 }
```

`StackFactory.kt`:
```diff
  * @param stackClass класс стека: по его имени стек находят в хранилище владельца
+ * @param stacksByRoute короткие имена стеков, в которых объявлен маршрут, по его полному имени
  * @param factoriesFunction создаёт экраны стека; вызывается один раз на стек
@@
     private val stackClass: KClass<STACK>,
+    private val stacksByRoute: Map<String, List<String>>,
     private val factoriesFunction: (StackLifecycle) -> Set<ScreenFactory<*>>,
@@
-        val stack = StrataStack(factories = factoriesFunction(lifecycle))
+        val stack = StrataStack(
+            factories = factoriesFunction(lifecycle),
+            missingRoute = MissingRoute(stackName = stackClass.simpleName.orEmpty(), stacksByRoute = stacksByRoute),
+        )
         return StackHolder(stack, lifecycle)
```

`StrataApp.kt`:
```diff
  * такой компонент один.
  *
+ * Компонент отдаёт [io.github.nakulov.strata.dagger.stack.StackFactory] каждого стека, который приложение открывает
+ * само. Стеки `StrataAppModule` узнаёт из `@ScreenEntry`.
+ *
  * ### Пример
```

`AppFile.kt`:
```diff
 import com.squareup.kotlinpoet.KModifier
+import com.squareup.kotlinpoet.LIST
+import com.squareup.kotlinpoet.MAP
 import com.squareup.kotlinpoet.ParameterizedTypeName.Companion.parameterizedBy
+import com.squareup.kotlinpoet.PropertySpec
 import com.squareup.kotlinpoet.SET
 import com.squareup.kotlinpoet.STAR
+import com.squareup.kotlinpoet.STRING
 import com.squareup.kotlinpoet.TypeSpec
@@
 private const val LIFECYCLE = "lifecycle"
+private const val STACKS_BY_ROUTE = "stacksByRoute"
 
-// Граф приложения: модуль, который подключает пользователь, и по компоненту на стек.
+// Граф приложения: модуль, который подключает пользователь, и по компоненту на стек. stacksByRoute — короткие имена
+// стеков по полному имени маршрута.
 internal fun createAppFile(
     packageName: String,
     stacks: List<AppStack>,
     contractModules: List<ClassName>,
+    stacksByRoute: Map<String, List<String>>,
 ): FileSpec {
     val componentByStack = stacks.associateWith { stack -> ClassName(packageName, stack.name + "Component") }
+    val appModule = createAppModule(
+        componentByStack,
+        contractModules,
+        stacksByRoute,
+    )
     return FileSpec.builder(ClassName(packageName, StrataNames.APP_MODULE))
         .addAnnotation(createGeneratedApiOptIn())
-        .addType(createAppModule(componentByStack, contractModules))
+        .addType(appModule)
@@
-private fun createAppModule(componentByStack: Map<AppStack, ClassName>, contractModules: List<ClassName>): TypeSpec {
+private fun createAppModule(
+    componentByStack: Map<AppStack, ClassName>,
+    contractModules: List<ClassName>,
+    stacksByRoute: Map<String, List<String>>,
+): TypeSpec {
@@
         .addAnnotation(module.build())
+        .addProperty(createStacksProperty(stacksByRoute))
         .addFunctions(componentByStack.map { (stack, component) -> createStackProvider(stack, component) })
         .build()
 }
 
+// Имена, а не классы: маршрут чужого модуля может быть internal.
+private fun createStacksProperty(stacksByRoute: Map<String, List<String>>): PropertySpec {
+    val type = MAP.parameterizedBy(STRING, LIST.parameterizedBy(STRING))
+    val entries = stacksByRoute.map { (route, stacks) ->
+        val names = stacks.map { stack -> CodeBlock.of(format = "%S", stack) }
+        CodeBlock.of(format = "%S to listOf(%L)", route, names.joinToCode())
+    }
+    val value = if (entries.isEmpty()) {
+        CodeBlock.of(format = "emptyMap()")
+    } else {
+        entries.joinToCode(
+            separator = ",\n",
+            prefix = "mapOf(\n⇥",
+            suffix = ",\n⇤)",
+        )
+    }
+    return PropertySpec.builder(STACKS_BY_ROUTE, type)
+        .addModifiers(KModifier.PRIVATE)
+        .initializer(value)
+        .build()
+}
+
@@
-            format = "return·%T(%T::class)·{·$LIFECYCLE·->·" +
+            format = "return·%T(%T::class,·$STACKS_BY_ROUTE)·{·$LIFECYCLE·->·" +
```

`AppGenerator.kt`:
```diff
 import io.github.nakulov.strata.dagger.ksp.index.IndexedModules
+import io.github.nakulov.strata.dagger.ksp.route.RouteEntry
@@
         val file = createAppFile(
-            packageName,
+            packageName = packageName,
             stacks = stacks,
             contractModules = modules.contracts
                 .map { contract -> contract.module }
                 .sorted(),
+            stacksByRoute = createStacksByRoute(modules.routeEntries),
         )
@@
         file.writeTo(codeGenerator, Dependencies(aggregating = true, source))
     }
 
+    private fun createStacksByRoute(screens: List<RouteEntry>): Map<String, List<String>> {
+        return screens.sortedWith(compareBy({ screen -> screen.route }, { screen -> screen.stack }))
+            .groupBy(
+                keySelector = { screen -> screen.route.canonicalName },
+                valueTransform = { screen -> screen.stack.simpleName },
+            )
+    }
+
```

- [x] 4. README `strata-dagger`
```diff
-- Контракт без объявленного экрана соберётся, а переход закончится ошибкой «Экран не зарегистрирован в Screens».
+- Контракт без объявленного экрана соберётся, а переход закончится ошибкой «Экран SearchRoute не объявлен ни в одном
+  стеке».
@@
-  экран закончится ошибкой «Экран не зарегистрирован в Screens».
+  экран закончится ошибкой «Экран не объявлен ни в одном стеке».
@@
   сборки.
+- Перейти на экран другого стека нельзя: при запуске будет ошибка «Экран FilterRoute объявлен в FilterStack, а открыт в
+  MainStack».
 - Контейнер и экраны с его данными — в одном стеке. Иначе сборка упадёт.
@@
 - модуль экрана не подключён к приложению совсем;
+- экран открыт не в своём стеке;
```

- [x] 5. Запустить `./gradlew :strata-dagger:updateKotlinAbi` — `BUILD SUCCESSFUL`; в `api/*/strata-dagger.api` у конструктора `StackFactory` появился параметр `Map`
- [x] 6. Запустить `./gradlew :strata-dagger:desktopTest --tests '*StackFactorySpec*'` — `BUILD SUCCESSFUL`
- [x] 7. Запустить `./gradlew :strata-dagger-ksp:test --tests '*AppGeneratorSpec*' --tests '*CreateAppStacksSpec*'` — `BUILD SUCCESSFUL`
- [x] 8. Запустить `./gradlew :strata-dagger:check :strata-dagger-ksp:check` — `BUILD SUCCESSFUL`
- [x] 9. Коммит — «Ошибка при запуске называет стек экрана»

### Приёмка
- [x] Запустить `./gradlew :strata-navigation:check :strata-dagger:check :strata-dagger-ksp:check :strata-dagger-gradle-test:check :sample:dagger:app-desktop:check` — `BUILD SUCCESSFUL`
- [x] Без Dagger текст прежний: `ScreensSpec`, случай без пояснения

## PR 10: стеки работают в проекте пользователя
**Объём:** `strata-dagger-gradle-test`; 11 файлов

### Задача 14: Два стека в проекте пользователя
Все пути — от `strata-dagger-gradle-test/`.
- Создать: `project/shared/src/commonMain/kotlin/user/shared/SuggestStack.kt` — второй стек, отдельно от экранов
- Создать: `project/search/src/commonMain/kotlin/user/search/SuggestEntry.kt` — его экран в другом модуле
- Изменить: `project/app-android/src/main/kotlin/user/app/AppComponent.kt`, `project/app-desktop/src/main/kotlin/user/app/AppComponent.kt` — `getSuggestStack()`
- Создать: `project/app-desktop/src/main/kotlin/user/app/PrintRoutes.kt` — печатает маршруты обоих стеков; вход: `printRoutes(routes: RoutesComponent)`
- Изменить: `project/app-desktop/src/main/kotlin/user/app/Main.kt`, `project/app-desktop/src/main/kotlin/user/app/RoutesComponent.kt` — оба стека
- Изменить: `src/test/kotlin/io/github/nakulov/strata/dagger/gradle/test/UserBuild.kt`, `UserProject.kt`, `UserProjectSpec.kt`, `UserProjectSpecData.kt` (там же) — маршруты второго стека и перенос экрана

Код библиотеки не меняется: тест проверяет готовое на настоящей сборке, Android и desktop.

- [x] 1. Проект пользователя: второй стек с тем же маршрутом

`SuggestStack.kt`:
```kotlin
package user.shared

import io.github.nakulov.strata.dagger.stack.Stack

interface SuggestStack : Stack
```

`SuggestEntry.kt`:
```kotlin
package user.search

import io.github.nakulov.strata.dagger.entry.ScreenEntry
import io.github.nakulov.strata.dagger.entry.createScreenEntry
import user.search.main.viewmodel.SearchViewModel
import user.shared.PlainView
import user.shared.SuggestStack

// Тот же маршрут, что у searchEntry: в разных стеках это не повтор. Стек объявлен в другом модуле.
@ScreenEntry(stack = SuggestStack::class)
internal val suggestEntry = createScreenEntry<SearchRoute, PlainView, SearchViewModel>()
```

Оба `AppComponent.kt` — одинаково:
```diff
 import io.github.nakulov.strata.dagger.stack.StackFactory
+import user.shared.SuggestStack
@@
     fun getMainStack(): StackFactory<MainStack>
+
+    fun getSuggestStack(): StackFactory<SuggestStack>
 }
```

`RoutesComponent.kt`:
```diff
-// Только для проверки: набор экранов, из которого собран стек, и контракт. Сам стек их не показывает.
+// Только для проверки: наборы экранов, из которых собраны стеки, и контракт. Сами стеки их не показывают.
 @Component(modules = [StrataAppModule::class])
 internal interface RoutesComponent {
 
-    fun stackComponents(): MainStackComponent.Factory
+    fun getMainComponents(): MainStackComponent.Factory
+
+    fun getSuggestComponents(): SuggestStackComponent.Factory
```

`PrintRoutes.kt`:
```kotlin
package user.app

import io.github.nakulov.strata.dagger.StrataDaggerGeneratedApi
import io.github.nakulov.strata.dagger.stack.StackLifecycle
import io.github.nakulov.strata.navigation.contract.createRoute
import io.github.nakulov.strata.navigation.screen.ScreenFactory

// Маршруты обоих стеков и маршрут контракта: их сравнивает тест.
@OptIn(StrataDaggerGeneratedApi::class)
internal fun printRoutes(routes: RoutesComponent) {
    val mainComponent = routes.getMainComponents()
        .create(StackLifecycle())
    val suggestComponent = routes.getSuggestComponents()
        .create(StackLifecycle())
    printScreens(prefix = "route", mainComponent.screens())
    printScreens(prefix = "suggest", suggestComponent.screens())
    val contractRoute = routes.getHistoryContract()
        .createRoute()
    println(message = "contract: $contractRoute")
}

private fun printScreens(prefix: String, screens: Set<ScreenFactory<*>>) {
    screens.mapNotNull { factory -> factory.routeClass.simpleName }
        .sorted()
        .forEach { route -> println(message = "$prefix: $route") }
}
```

`Main.kt` — новое содержимое файла:
```kotlin
package user.app

// Граф создаётся по-настоящему: оба стека собираются без ошибки о повторе маршрута.
fun main() {
    val component = DaggerAppComponent.create()
    val owner = AppOwner()
    component.getMainStack()
        .getOrCreate(owner)
    component.getSuggestStack()
        .getOrCreate(owner)
    printRoutes(DaggerRoutesComponent.create())
}
```

- [x] 2. Тест: маршруты каждого стека; экран, перенесённый в другой стек, переезжает без `clean`

`UserBuild.kt`:
```diff
-// Android-приложения и то, что запущенное desktop-приложение нашло в своём графе: маршруты экранов стека и маршруты
-// контрактов. Приложения в сборке нет — список пуст.
+// Android-приложения и то, что запущенное desktop-приложение нашло в своём графе: маршруты экранов основного стека,
+// маршруты стека SuggestStack и маршруты контрактов. Приложения в сборке нет — список пуст.
@@
     val desktopRoutes: List<String>,
+    val suggestRoutes: List<String>,
     val contractRoutes: List<String>,
```

`UserProject.kt`:
```diff
 private const val ROUTE_PREFIX = "route: "
+private const val SUGGEST_PREFIX = "suggest: "
@@
             desktopRoutes = findPrinted(result, ROUTE_PREFIX),
+            suggestRoutes = findPrinted(result, SUGGEST_PREFIX),
```

`UserProjectSpec.kt`:
```diff
                 SEARCH_ROUTE,
             ),
         ),
+        case(
+            arg1 = "экран перенесён в другой стек",
+            arg2 = makeMovedScreen(),
+            arg3 = makeMovedScreenBuild(),
+        ),
     ) { _, sources, expected ->
```

`UserProjectSpecData.kt` — `SESSION_APP_CODE` (первые два места) и `SESSION_ROUTES_CODE` (третье):
```diff
 import io.github.nakulov.strata.dagger.stack.StackFactory
+import user.shared.SuggestStack
@@
     fun getMainStack(): StackFactory<MainStack>
+
+    fun getSuggestStack(): StackFactory<SuggestStack>
 }
@@
-    fun getStackComponents(): MainStackComponent.Factory
+    fun getMainComponents(): MainStackComponent.Factory
+
+    fun getSuggestComponents(): SuggestStackComponent.Factory
```
`SESSION_MAIN_CODE`:
```diff
 private const val SESSION_MAIN_CODE = """package user.app
 
-import io.github.nakulov.strata.dagger.StrataDaggerGeneratedApi
-import io.github.nakulov.strata.dagger.stack.StackLifecycle
-import io.github.nakulov.strata.navigation.contract.createRoute
-
-@OptIn(StrataDaggerGeneratedApi::class)
 fun main() {
     val session = DaggerSessionComponent.create()
-    DaggerAppComponent.builder()
+    val component = DaggerAppComponent.builder()
         .sessionComponent(session)
         .build()
-        .getMainStack()
+    component.getMainStack()
         .getOrCreate(AppOwner())
     val routes = DaggerRoutesComponent.builder()
         .sessionComponent(session)
         .build()
-    routes.getStackComponents()
-        .create(StackLifecycle())
-        .screens()
-        .map { factory -> factory.routeClass }
-        .mapNotNull { routeClass -> routeClass.simpleName }
-        .sorted()
-        .forEach { route -> println("route: " + route) }
-    val contractRoute = routes.getHistoryContract()
-        .createRoute()
-    println("contract: " + contractRoute)
+    printRoutes(routes)
 }
 """
```
Ожидания сборок:
```diff
             "SearchEntryModule::class,",
+            "SuggestEntryModule::class,",
         ),
         desktopRoutes = listOf(
             HISTORY_ROUTE,
             HOME_ROUTE,
             SEARCH_ROUTE,
         ),
+        suggestRoutes = listOf(SEARCH_ROUTE),
         contractRoutes = listOf(HISTORY_ROUTE),
@@
         desktopRoutes = routes.toList(),
+        suggestRoutes = listOf(SEARCH_ROUTE),
         contractRoutes = listOf(HISTORY_ROUTE),
     )
 }
 
+// Экран ушёл из основного стека в SuggestStack: чистой сборки для этого не нужно.
+internal fun makeMovedScreenBuild(): UserBuild {
+    return makeHomeBuild().copy(suggestRoutes = listOf(RECENT_ROUTE, SEARCH_ROUTE))
+}
+
 internal fun makeNoAndroidBuild(): UserBuild {
@@
         desktopRoutes = emptyList(),
+        suggestRoutes = emptyList(),
         contractRoutes = emptyList(),
@@
-        "user/app/AppComponent.kt:10: @StrataApp — только в модуле приложения: подключи к нему плагин " +
+        "user/app/AppComponent.kt:11: @StrataApp — только в модуле приложения: подключи к нему плагин " +
@@
     return mapOf(FILTER_ENTRY_PATH to makeFilterEntry(RECENT_ROUTE))
 }
 
+fun makeMovedScreen(): Map<String, String?> {
+    val entry = makeFilterEntry(RECENT_ROUTE, annotation = "@ScreenEntry(stack = user.shared.SuggestStack::class)")
+    return mapOf(FILTER_ENTRY_PATH to entry)
+}
+
@@
             SEARCH_ROUTE,
         ),
+        suggestRoutes = listOf(SEARCH_ROUTE),
         contractRoutes = listOf(element = "ArchiveRoute"),
@@
-private fun makeFilterEntry(route: String): String {
+private fun makeFilterEntry(route: String, annotation: String = "@ScreenEntry"): String {
@@
-@ScreenEntry
+$annotation
 internal val filterEntry = createScreenEntry<$route, PlainView, FilterViewModel>()
```

- [x] 3. Запустить `./gradlew :strata-dagger-gradle-test:test --tests '*UserProjectSpec*'` — `BUILD SUCCESSFUL`
- [x] 4. Запустить `./gradlew :strata-dagger-gradle-test:check` — `BUILD SUCCESSFUL`
- [x] 5. Коммит — «Проект пользователя собирает два стека»

### Приёмка
- [x] Запустить `./gradlew :strata-dagger-gradle-test:check` — `BUILD SUCCESSFUL`
- [x] Экран, перенесённый в другой стек, переезжает без `clean`: `UserProjectSpec`, «экран перенесён в другой стек»

## PR 11: у заказа есть номер и оплата
**Объём:** `sample/dagger`: `order-storage-api`, `order-storage`, `checkout`, `orders`; 14 файлов

### Задача 15: Номер и оплата заказа
Исходники — в `src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/…`, тесты — в `src/desktopTest/kotlin/io/github/nakulov/strata/sample/dagger/…` своего модуля.
- Создать: `sample/dagger/order-storage-api/…/order/storage/api/model/NewOrderModel.kt` — заказ без номера
- Изменить: `sample/dagger/order-storage-api/…/order/storage/api/model/OrderModel.kt`, `sample/dagger/order-storage-api/…/order/storage/api/OrderStorage.kt` — номер, признак оплаты, `markPaid`
- Изменить: `sample/dagger/order-storage/…/order/storage/MemoryOrderStorage.kt`, спека `MemoryOrderStorageSpec.kt`, `MemoryOrderStorageSpecData.kt` — выдаёт номера и отмечает оплату
- Изменить: `sample/dagger/checkout/…/checkout/main/feature/checkout/CheckoutActor.kt:52`; тестовые `CheckoutEntrySpecData.kt`, `main/feature/checkout/CheckoutFeatureSpecData.kt` — отдаёт `NewOrderModel`
- Изменить: `sample/dagger/orders/…/orders/main/view/OrderFormatter.kt`, спека `OrderFormatterSpec.kt`, `OrderFormatterSpecData.kt`; тестовые `OrdersScreensSpecData.kt`, `main/feature/orders/OrdersFeatureSpecData.kt` — «оплачен» в строке заказа

Новый код: меняются типы, спеки на старом коде не компилируются, красного прогона нет.

- [x] 1. Тесты: номера 1, 2, 3; из двух одинаковых заказов оплачен один; «оплачен» в строке

`MemoryOrderStorageSpec.kt`:
```diff
 import io.github.nakulov.kotestkit.TestOptions
+import io.github.nakulov.kotestkit.case
 import io.github.nakulov.kotestkit.shouldReturnTest
 import io.github.nakulov.kotestkit.then
 import io.github.nakulov.kotestkit.`when`
+import io.github.nakulov.kotestkit.withGivens
@@
-                storage.addOrder(makeKettleOrder())
-                storage.addOrder(makeKettleOrder())
-                storage.addOrder(makeMugOrder())
+                storage.addOrder(makeNewKettle())
+                storage.addOrder(makeNewKettle())
+                storage.addOrder(makeNewMug())
@@
         }
     }
+
+    withGivens(
+        nameFn = { case -> "из двух одинаковых заказов оплачен номер ${case.arg1}" },
+        case(arg1 = 2L, arg2 = makeSecondPaid()),
+        case(arg1 = 3L, arg2 = makeNonePaid()),
+    ) { orderId, expected ->
+        storage.addOrder(makeNewKettle())
+        storage.addOrder(makeNewKettle())
+        `when` {
+            storage.markPaid(orderId)
+            val orders = storage.observeOrders()
+                .first()
+            then {
+                orders shouldBe expected
+            }
+        }
+    }
 })
```

`MemoryOrderStorageSpecData.kt` — новое содержимое файла:
```kotlin
package io.github.nakulov.strata.sample.dagger.order.storage

import io.github.nakulov.strata.sample.dagger.order.storage.api.model.DeliveryModel
import io.github.nakulov.strata.sample.dagger.order.storage.api.model.NewOrderModel
import io.github.nakulov.strata.sample.dagger.order.storage.api.model.OrderModel

private const val KETTLE = "Чайник"
private const val MUG = "Кружка"

fun makeNewKettle(): NewOrderModel {
    return NewOrderModel(
        productName = KETTLE,
        quantity = 3,
        delivery = DeliveryModel.COURIER,
    )
}

fun makeNewMug(): NewOrderModel {
    return NewOrderModel(
        productName = MUG,
        quantity = 1,
        delivery = DeliveryModel.PICKUP,
    )
}

fun makeReceivedOrders(): List<List<OrderModel>> {
    return listOf(
        emptyList(),
        listOf(makeKettleOrder(id = 1)),
        listOf(makeKettleOrder(id = 1), makeKettleOrder(id = 2)),
        makeThreeOrders(),
    )
}

fun makeSecondPaid(): List<OrderModel> {
    return listOf(makeKettleOrder(id = 1), makeKettleOrder(id = 2, isPaid = true))
}

fun makeNonePaid(): List<OrderModel> {
    return listOf(makeKettleOrder(id = 1), makeKettleOrder(id = 2))
}

private fun makeThreeOrders(): List<OrderModel> {
    return listOf(
        makeKettleOrder(id = 1),
        makeKettleOrder(id = 2),
        OrderModel(
            id = 3,
            productName = MUG,
            quantity = 1,
            delivery = DeliveryModel.PICKUP,
            isPaid = false,
        ),
    )
}

private fun makeKettleOrder(id: Long, isPaid: Boolean = false): OrderModel {
    return OrderModel(
        id = id,
        productName = KETTLE,
        quantity = 3,
        delivery = DeliveryModel.COURIER,
        isPaid = isPaid,
    )
}
```

`OrderFormatterSpec.kt`:
```diff
-        nameFn = { case -> "доставка: ${case.arg1}" },
-        case(arg1 = DeliveryModel.PICKUP, arg2 = "Чайник — 2, самовывоз"),
-        case(arg1 = DeliveryModel.COURIER, arg2 = "Чайник — 2, курьер"),
-    ) { delivery, expected ->
-        shouldReturnTest(expected) { formatter.createLine(makeKettleOrder(delivery)) }
+        nameFn = { case -> "доставка: ${case.arg1}, оплачен: ${case.arg2}" },
+        case(
+            arg1 = DeliveryModel.PICKUP,
+            arg2 = false,
+            arg3 = "Чайник — 2, самовывоз",
+        ),
+        case(
+            arg1 = DeliveryModel.COURIER,
+            arg2 = false,
+            arg3 = "Чайник — 2, курьер",
+        ),
+        case(
+            arg1 = DeliveryModel.COURIER,
+            arg2 = true,
+            arg3 = "Чайник — 2, курьер, оплачен",
+        ),
+    ) { delivery, isPaid, expected ->
+        shouldReturnTest(expected) { formatter.createLine(makeKettleOrder(delivery, isPaid)) }
     }
```

`OrderFormatterSpecData.kt`:
```diff
-fun makeKettleOrder(delivery: DeliveryModel): OrderModel {
+fun makeKettleOrder(delivery: DeliveryModel, isPaid: Boolean): OrderModel {
     return OrderModel(
+        id = 1,
         productName = "Чайник",
         quantity = 2,
         delivery = delivery,
+        isPaid = isPaid,
     )
 }
```

`OrdersScreensSpecData.kt`:
```diff
-const val MUG_ORDER_TEXT = "Кружка × 1, самовывоз"
+const val MUG_ORDER_TEXT = "Кружка × 1, самовывоз, оплачен"
@@
         OrderModel(
+            id = 1,
             productName = "Чайник",
             quantity = 3,
             delivery = DeliveryModel.COURIER,
+            isPaid = false,
         ),
         OrderModel(
+            id = 2,
             productName = "Кружка",
             quantity = 1,
             delivery = DeliveryModel.PICKUP,
+            isPaid = true,
         ),
```

`OrdersFeatureSpecData.kt`:
```diff
         OrderModel(
+            id = 1,
             productName = "Чайник",
             quantity = 3,
             delivery = DeliveryModel.PICKUP,
+            isPaid = false,
         ),
```

`CheckoutEntrySpecData.kt` и `CheckoutFeatureSpecData.kt` — импорт, тип и вызов `OrderModel` заменить на `NewOrderModel`:
```diff
-import io.github.nakulov.strata.sample.dagger.order.storage.api.model.OrderModel
+import io.github.nakulov.strata.sample.dagger.order.storage.api.model.NewOrderModel
@@
-fun makeKettleOrder(): OrderModel {
-    return OrderModel(
+fun makeKettleOrder(): NewOrderModel {
+    return NewOrderModel(
@@
-fun makeCourierOrder(): OrderModel {
-    return OrderModel(
+fun makeCourierOrder(): NewOrderModel {
+    return NewOrderModel(
```

- [x] 2. Минимальный код

`NewOrderModel.kt`:
```kotlin
package io.github.nakulov.strata.sample.dagger.order.storage.api.model

/** Заказ, который ещё не сохранён: номер ему выдаст хранилище. */
data class NewOrderModel(
    val productName: String,
    val quantity: Int,
    val delivery: DeliveryModel,
)
```

`OrderModel.kt`:
```diff
 data class OrderModel(
+    val id: Long,
     val productName: String,
     val quantity: Int,
     val delivery: DeliveryModel,
+    val isPaid: Boolean,
 )
```

`OrderStorage.kt` — новое содержимое файла:
```kotlin
package io.github.nakulov.strata.sample.dagger.order.storage.api

import io.github.nakulov.strata.sample.dagger.order.storage.api.model.NewOrderModel
import io.github.nakulov.strata.sample.dagger.order.storage.api.model.OrderModel
import kotlinx.coroutines.flow.Flow

/** Заказы магазина. Хранилище в приложении одно: заказ, добавленный одним экраном, открытая история видит сразу. */
interface OrderStorage {

    /** Заказы в том порядке, в котором их оформили: сначала нынешние, затем весь список после каждой перемены. */
    fun observeOrders(): Flow<List<OrderModel>>

    /** Сохраняет неоплаченный заказ и выдаёт ему номер: 1, 2, 3… */
    fun addOrder(order: NewOrderModel)

    /** Отмечает заказ с номером [orderId] оплаченным. Заказа с таким номером нет — ничего не меняется. */
    fun markPaid(orderId: Long)
}
```

`MemoryOrderStorage.kt`:
```diff
 import io.github.nakulov.strata.sample.dagger.order.storage.api.OrderStorage
+import io.github.nakulov.strata.sample.dagger.order.storage.api.model.NewOrderModel
 import io.github.nakulov.strata.sample.dagger.order.storage.api.model.OrderModel
@@
-    override fun addOrder(order: OrderModel) {
-        orders.update { saved -> saved + order }
+    override fun addOrder(order: NewOrderModel) {
+        orders.update { saved -> saved + createOrder(order, id = saved.size + 1L) }
+    }
+
+    override fun markPaid(orderId: Long) {
+        orders.update { saved ->
+            saved.map { order ->
+                if (order.id == orderId) {
+                    order.copy(isPaid = true)
+                } else {
+                    order
+                }
+            }
+        }
+    }
+
+    // Заказы не удаляются, поэтому номер — место в списке.
+    private fun createOrder(order: NewOrderModel, id: Long): OrderModel {
+        return OrderModel(
+            id = id,
+            productName = order.productName,
+            quantity = order.quantity,
+            delivery = order.delivery,
+            isPaid = false,
+        )
     }
 }
```

`CheckoutActor.kt`:
```diff
-import io.github.nakulov.strata.sample.dagger.order.storage.api.model.OrderModel
+import io.github.nakulov.strata.sample.dagger.order.storage.api.model.NewOrderModel
@@
         orders.addOrder(
-            OrderModel(
+            NewOrderModel(
```

`OrderFormatter.kt`:
```diff
-private const val DELIVERY_SEPARATOR = ", "
+private const val PART_SEPARATOR = ", "
 private const val PICKUP = "самовывоз"
 private const val COURIER = "курьер"
+private const val PAID = "оплачен"
 
-// Строка заказа: «Чайник × 2, самовывоз».
+// Строка заказа: «Чайник × 2, самовывоз», у оплаченного — «Чайник × 2, самовывоз, оплачен».
@@
-        val delivery = createDelivery(order.delivery)
-        return order.productName + separator + order.quantity + DELIVERY_SEPARATOR + delivery
+        val parts = listOf(order.productName + separator + order.quantity, createDelivery(order.delivery))
+        val paidParts = if (order.isPaid) parts + PAID else parts
+        return paidParts.joinToString(PART_SEPARATOR)
     }
```

- [x] 3. Запустить `./gradlew :sample:dagger:order-storage:desktopTest --tests '*MemoryOrderStorageSpec*'` — `BUILD SUCCESSFUL`
- [x] 4. Запустить `./gradlew :sample:dagger:orders:desktopTest --tests '*OrderFormatterSpec*'` — `BUILD SUCCESSFUL`
- [x] 5. Запустить `./gradlew :sample:dagger:order-storage-api:check :sample:dagger:order-storage:check :sample:dagger:checkout:check :sample:dagger:orders:check` — `BUILD SUCCESSFUL`
- [x] 6. Коммит — «У заказа есть номер и признак оплаты»

### Приёмка
- [x] Запустить `./gradlew :sample:dagger:order-storage:check :sample:dagger:checkout:check :sample:dagger:orders:check :sample:dagger:app-desktop:check :sample:dagger:app-android:check` — `BUILD SUCCESSFUL`
- [x] Одинаковые заказы различаются номером: `MemoryOrderStorageSpec`

## PR 12: заказ оплачивается в сеансе кассы
**Объём:** новый модуль `sample/dagger/payment`: стек, сеанс, фича оплаты; 18 файлов

В задачах 16–20 исходники лежат в `sample/dagger/payment/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/payment/`, тесты — в `sample/dagger/payment/src/desktopTest/kotlin/io/github/nakulov/strata/sample/dagger/payment/`. Ниже — пути от этих папок.

### Задача 16: Модуль, стек и сеанс оплаты
- Изменить: `settings.gradle.kts:95` — новый модуль
- Создать: `sample/dagger/payment/build.gradle.kts` — сборка модуля
- Создать: `PaymentStack.kt` — стек кассы
- Создать: `session/PaymentGateway.kt` — платёжный сервис; вход: `openSession()`, `pay(sessionId, orderId)`, `closeSession(sessionId)`
- Создать: `session/DemoPaymentGateway.kt` — ненастоящий сервис; `session/PaymentGatewayModule.kt` — отдаёт его стеку
- Создать: `session/PaymentSession.kt` — сеанс, один на стек; вход: `id`, `pay(orderId)`
- Создать: тесты `session/DemoPaymentGatewaySpec.kt`, `session/PaymentSessionSpec.kt` — номера сеансов, закрытие вместе со стеком

- [x] 1. Модуль

`settings.gradle.kts`:
```diff
 include(":sample:dagger:orders-api")
+include(":sample:dagger:payment")
 include(":sample:dagger:products")
```

`build.gradle.kts`:
```kotlin
plugins {
    alias(libs.plugins.strata.sample.library)
    alias(libs.plugins.strata.serialization)
    alias(libs.plugins.strata.generated)
    alias(libs.plugins.strata.dagger)
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(projects.strataCore)
            implementation(projects.strataNavigation)
            implementation(projects.strataScreen)
            implementation(projects.sample.dagger.orderStorageApi)
            implementation(libs.compose.foundation)
            implementation(libs.compose.material3)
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

- [x] 2. Тесты: у сеансов разные номера, в закрытом сеансе оплаты нет; сеанс закрывается вместе со стеком

`DemoPaymentGatewaySpec.kt`:
```kotlin
package io.github.nakulov.strata.sample.dagger.payment.session

import io.github.nakulov.kotestkit.TestOptions
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.kotestkit.shouldThrowWithMessageTest
import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.kotest.matchers.shouldBe

class DemoPaymentGatewaySpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    val gateway = DemoPaymentGateway()
    val firstId = gateway.openSession()
    val secondId = gateway.openSession()

    shouldReturnTest(expected = listOf(1L, 2L), options = TestOptions(name = "у сеансов разные номера")) {
        listOf(firstId, secondId)
    }

    given(name = "первый сеанс закрыт, второй открыт") {
        `when` {
            gateway.closeSession(firstId)
            val payment = gateway.pay(secondId, orderId = 5)
            then {
                payment shouldBe Unit
            }
        }
    }

    shouldThrowWithMessageTest<IllegalStateException>(message = "Сеанс 1 закрыт: заказ 5 не оплачен") {
        gateway.closeSession(firstId)
        gateway.pay(firstId, orderId = 5)
    }
})
```

`PaymentSessionSpec.kt`:
```kotlin
package io.github.nakulov.strata.sample.dagger.payment.session

import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.strata.dagger.stack.StackLifecycle
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.mockk.every
import io.mockk.justRun
import io.mockk.mockk
import io.mockk.slot
import io.mockk.verifySequence

class PaymentSessionSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    val sessionId = 7L
    val closeAction = slot<() -> Unit>()
    val lifecycle = mockk<StackLifecycle> {
        justRun { onClose(capture(closeAction)) }
    }
    val gateway = mockk<PaymentGateway> {
        every { openSession() } returns sessionId
        justRun { pay(any(), any()) }
        justRun { closeSession(any()) }
    }
    val session = PaymentSession(gateway, lifecycle)

    given(name = "заказ оплачен") {
        `when` {
            session.pay(orderId = 5)
            then {
                verifySequence {
                    gateway.openSession()
                    gateway.pay(sessionId, orderId = 5)
                }
            }
        }
    }

    given(name = "стек закрыт") {
        `when` {
            closeAction.captured()
            then {
                verifySequence {
                    gateway.openSession()
                    gateway.closeSession(sessionId)
                }
            }
        }
    }
})
```

- [x] 3. Код

`PaymentGateway.kt`:
```kotlin
package io.github.nakulov.strata.sample.dagger.payment.session

// Платёжный сервис. Оплатить можно только в открытом сеансе.
internal interface PaymentGateway {

    // Открывает сеанс и возвращает его номер.
    fun openSession(): Long

    fun pay(sessionId: Long, orderId: Long)

    fun closeSession(sessionId: Long)
}
```

`DemoPaymentGateway.kt`:
```kotlin
package io.github.nakulov.strata.sample.dagger.payment.session

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.flow.updateAndGet
import javax.inject.Inject
import javax.inject.Singleton

// Ненастоящий сервис: денег не списывает, только помнит открытые сеансы. Как и настоящий, он один на всё приложение,
// поэтому у двух касс разные номера сеансов.
@Singleton
internal class DemoPaymentGateway
@Inject constructor() : PaymentGateway {

    private val lastSessionId = MutableStateFlow(value = 0L)
    private val openSessionIds = MutableStateFlow<Set<Long>>(emptySet())

    override fun openSession(): Long {
        val sessionId = lastSessionId.updateAndGet { last -> last + 1 }
        openSessionIds.update { opened -> opened + sessionId }
        return sessionId
    }

    override fun pay(sessionId: Long, orderId: Long) {
        check(sessionId in openSessionIds.value) { "Сеанс $sessionId закрыт: заказ $orderId не оплачен" }
    }

    override fun closeSession(sessionId: Long) {
        openSessionIds.update { opened -> opened - sessionId }
    }
}
```

`PaymentGatewayModule.kt`:
```kotlin
package io.github.nakulov.strata.sample.dagger.payment.session

import dagger.Binds
import dagger.Module

// Подключён к стеку кассы через @StackModules: остальные стеки приложения платёжного сервиса не видят.
@Module
internal interface PaymentGatewayModule {

    @Binds
    fun bindPaymentGateway(gateway: DemoPaymentGateway): PaymentGateway
}
```

`PaymentSession.kt`:
```kotlin
package io.github.nakulov.strata.sample.dagger.payment.session

import io.github.nakulov.strata.dagger.stack.StackLifecycle
import io.github.nakulov.strata.dagger.stack.StackScope
import javax.inject.Inject

// Общий объект стека: один на все экраны кассы. Сеанс закрывается вместе с окном, уже после экранов.
@StackScope
internal class PaymentSession
@Inject constructor(
    private val gateway: PaymentGateway,
    lifecycle: StackLifecycle,
) {

    val id: Long = gateway.openSession()

    init {
        lifecycle.onClose { gateway.closeSession(id) }
    }

    fun pay(orderId: Long) {
        gateway.pay(sessionId = id, orderId)
    }
}
```

`PaymentStack.kt`:
```kotlin
package io.github.nakulov.strata.sample.dagger.payment

import io.github.nakulov.strata.dagger.stack.Stack
import io.github.nakulov.strata.dagger.stack.StackModules
import io.github.nakulov.strata.sample.dagger.payment.session.PaymentGatewayModule

/** Стек кассы: свои экраны и один сеанс оплаты на окно. */
@StackModules(PaymentGatewayModule::class)
interface PaymentStack : Stack
```

- [x] 4. Запустить `./gradlew :sample:dagger:payment:desktopTest --tests '*DemoPaymentGatewaySpec*' --tests '*PaymentSessionSpec*'` — `BUILD SUCCESSFUL`
- [x] 5. Запустить `./gradlew :sample:dagger:payment:check` — `BUILD SUCCESSFUL`
- [x] 6. Коммит — «У кассы свой стек и сеанс оплаты»

### Задача 17: Оплата заказа в сеансе
- Создать: `confirm/feature/confirm/ConfirmActor.kt`, `confirm/feature/confirm/ConfirmFeature.kt` — оплата одного заказа; вход: `ConfirmAction.Observe`, `Pay`, `Close`
- Создать: `confirm/feature/confirm/model/` — `ConfirmAction.kt`, `ConfirmEffect.kt`, `ConfirmParams.kt`, `ConfirmState.kt` — модели фичи
- Создать: `confirm/router/ConfirmNavigation.kt` — переход, который просит фича
- Создать: тест `confirm/feature/confirm/ConfirmFeatureSpec.kt`, данные `ConfirmFeatureSpecData.kt` — загрузка, переход и двойное нажатие

- [x] 1. Тест: заказ загружен по номеру; «Закрыть» отдаёт переход; двойное нажатие «Оплатить» платит один раз

`ConfirmFeatureSpecData.kt`:
```kotlin
package io.github.nakulov.strata.sample.dagger.payment.confirm.feature.confirm

import io.github.nakulov.strata.sample.dagger.order.storage.api.model.DeliveryModel
import io.github.nakulov.strata.sample.dagger.order.storage.api.model.OrderModel

const val KETTLE_ORDER_ID = 2L

fun makeKettleOrder(): OrderModel {
    return OrderModel(
        id = KETTLE_ORDER_ID,
        productName = "Чайник",
        quantity = 3,
        delivery = DeliveryModel.COURIER,
        isPaid = false,
    )
}

fun makePaidMugOrder(): OrderModel {
    return OrderModel(
        id = 1,
        productName = "Кружка",
        quantity = 1,
        delivery = DeliveryModel.PICKUP,
        isPaid = true,
    )
}
```

`ConfirmFeatureSpec.kt`:
```kotlin
package io.github.nakulov.strata.sample.dagger.payment.confirm.feature.confirm

import io.github.nakulov.kotestkit.case
import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.kotestkit.withGivens
import io.github.nakulov.strata.core.accept
import io.github.nakulov.strata.core.test.test
import io.github.nakulov.strata.sample.dagger.order.storage.api.OrderStorage
import io.github.nakulov.strata.sample.dagger.payment.confirm.feature.confirm.model.ConfirmAction
import io.github.nakulov.strata.sample.dagger.payment.confirm.feature.confirm.model.ConfirmParams
import io.github.nakulov.strata.sample.dagger.payment.confirm.feature.confirm.model.ConfirmState
import io.github.nakulov.strata.sample.dagger.payment.confirm.router.ConfirmNavigation
import io.github.nakulov.strata.sample.dagger.payment.session.PaymentSession
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.kotest.matchers.shouldBe
import io.mockk.every
import io.mockk.justRun
import io.mockk.mockk
import io.mockk.verifySequence
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest

@OptIn(ExperimentalCoroutinesApi::class)
class ConfirmFeatureSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    val newsConsumer = mockk<(List<ConfirmNavigation>) -> Unit> {
        justRun { this@mockk(any()) }
    }
    val storage = mockk<OrderStorage> {
        every { observeOrders() } returns flowOf(listOf(makePaidMugOrder(), makeKettleOrder()))
        justRun { markPaid(any()) }
    }
    val session = mockk<PaymentSession> {
        justRun { pay(any()) }
    }
    val actor = ConfirmActor(
        ConfirmParams(orderId = KETTLE_ORDER_ID),
        storage,
        session,
    )
    val feature = ConfirmFeature(actor)

    withGivens(
        nameFn = { case -> "действие: ${case.arg1}" },
        case(
            arg1 = ConfirmAction.Observe,
            arg2 = emptyList(),
            arg3 = ConfirmState(order = makeKettleOrder()),
        ),
        case(
            arg1 = ConfirmAction.Close,
            arg2 = listOf(ConfirmNavigation.Closed),
            arg3 = ConfirmState(),
        ),
    ) { action, expectedNews, expectedState ->
        `when` {
            runTest {
                feature.test(this) { news ->
                    accept(action)
                    advanceUntilIdle()
                    newsConsumer(news)
                }
            }
            then {
                verifySequence { newsConsumer(expectedNews) }
                feature.state
                    .value shouldBe expectedState
            }
        }
    }

    // Второе нажатие приходит раньше, чем обработано первое.
    given(name = "«Оплатить» нажато дважды подряд") {
        `when` {
            runTest {
                feature.test(this) { _ ->
                    accept(ConfirmAction.Pay)
                    accept(ConfirmAction.Pay)
                    advanceUntilIdle()
                }
            }
            then {
                verifySequence {
                    session.pay(KETTLE_ORDER_ID)
                    storage.markPaid(KETTLE_ORDER_ID)
                }
            }
        }
    }
})
```

- [x] 2. Код

`ConfirmNavigation.kt`:
```kotlin
package io.github.nakulov.strata.sample.dagger.payment.confirm.router

import io.github.nakulov.strata.screen.news.NavigationNews

internal sealed interface ConfirmNavigation : NavigationNews {

    data object Closed : ConfirmNavigation
}
```

`ConfirmAction.kt`:
```kotlin
package io.github.nakulov.strata.sample.dagger.payment.confirm.feature.confirm.model

import io.github.nakulov.strata.core.action.Action
import io.github.nakulov.strata.core.action.Internal
import io.github.nakulov.strata.core.action.Wish

internal sealed interface ConfirmAction : Action {

    data object Observe : ConfirmAction, Wish

    data object Pay : ConfirmAction, Wish

    data object SendPayment : ConfirmAction, Internal

    data object Close : ConfirmAction, Wish
}
```

`ConfirmEffect.kt`:
```kotlin
package io.github.nakulov.strata.sample.dagger.payment.confirm.feature.confirm.model

import io.github.nakulov.strata.sample.dagger.order.storage.api.model.OrderModel

internal sealed interface ConfirmEffect {

    data class Loaded(
        val order: OrderModel? = null,
    ) : ConfirmEffect

    data object PaymentRequested : ConfirmEffect

    data object Paid : ConfirmEffect

    data object Closed : ConfirmEffect
}
```

`ConfirmParams.kt`:
```kotlin
package io.github.nakulov.strata.sample.dagger.payment.confirm.feature.confirm.model

// Что фиче нужно из маршрута: сам маршрут она не видит.
internal data class ConfirmParams(
    val orderId: Long,
)
```

`ConfirmState.kt`:
```kotlin
package io.github.nakulov.strata.sample.dagger.payment.confirm.feature.confirm.model

import io.github.nakulov.strata.sample.dagger.order.storage.api.model.OrderModel

// order = null — заказ ещё не загружен или его нет. isPaymentSent — оплата уже отправлена: второе нажатие не отправит
// её ещё раз.
internal data class ConfirmState(
    val isPaymentSent: Boolean = false,
    val order: OrderModel? = null,
)
```

`ConfirmActor.kt`:
```kotlin
package io.github.nakulov.strata.sample.dagger.payment.confirm.feature.confirm

import io.github.nakulov.strata.core.actor.Actor
import io.github.nakulov.strata.core.actor.Strategy
import io.github.nakulov.strata.sample.dagger.order.storage.api.OrderStorage
import io.github.nakulov.strata.sample.dagger.payment.confirm.feature.confirm.model.ConfirmAction
import io.github.nakulov.strata.sample.dagger.payment.confirm.feature.confirm.model.ConfirmEffect
import io.github.nakulov.strata.sample.dagger.payment.confirm.feature.confirm.model.ConfirmParams
import io.github.nakulov.strata.sample.dagger.payment.confirm.feature.confirm.model.ConfirmState
import io.github.nakulov.strata.sample.dagger.payment.session.PaymentSession
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import javax.inject.Inject

internal class ConfirmActor
@Inject constructor(
    private val params: ConfirmParams,
    private val storage: OrderStorage,
    private val session: PaymentSession,
) : Actor<ConfirmAction, ConfirmState, ConfirmEffect>() {

    init {
        // Данные в памяти, а сервис ненастоящий: ошибка здесь — ошибка в коде, приложение падает.
        // Подписка, а не разовая загрузка: заказ могли оплатить в другой кассе.
        on<ConfirmAction.Observe>(Strategy.Latest, errorFunction = { _ -> null }) { _, _ ->
            storage.observeOrders()
                .map { orders -> ConfirmEffect.Loaded(order = orders.find { order -> order.id == params.orderId }) }
        }
        // Состояние здесь — на момент приёма действия, второе нажатие по нему не отличить: повтор отсекает фича.
        on<ConfirmAction.Pay>(Strategy.Sequential, errorFunction = { _ -> null }) { _, _ ->
            flowOf(ConfirmEffect.PaymentRequested)
        }
        on<ConfirmAction.SendPayment>(Strategy.Sequential, errorFunction = { _ -> null }) { _, _ ->
            session.pay(params.orderId)
            storage.markPaid(params.orderId)
            flowOf(ConfirmEffect.Paid)
        }
        on<ConfirmAction.Close>(Strategy.Sequential, errorFunction = { _ -> null }) { _, _ ->
            flowOf(ConfirmEffect.Closed)
        }
    }
}
```

`ConfirmFeature.kt`:
```kotlin
package io.github.nakulov.strata.sample.dagger.payment.confirm.feature.confirm

import io.github.nakulov.strata.core.Feature
import io.github.nakulov.strata.core.processor.createReactions
import io.github.nakulov.strata.core.processor.next
import io.github.nakulov.strata.sample.dagger.payment.confirm.feature.confirm.model.ConfirmAction
import io.github.nakulov.strata.sample.dagger.payment.confirm.feature.confirm.model.ConfirmEffect
import io.github.nakulov.strata.sample.dagger.payment.confirm.feature.confirm.model.ConfirmState
import io.github.nakulov.strata.sample.dagger.payment.confirm.router.ConfirmNavigation
import javax.inject.Inject

internal class ConfirmFeature
@Inject constructor(
    actor: ConfirmActor,
) : Feature<ConfirmAction, ConfirmState, ConfirmEffect, ConfirmNavigation>(
    initialState = ConfirmState(),
    actor = actor,
    reducer = { state, effect ->
        when (effect) {
            is ConfirmEffect.Loaded -> state.copy(order = effect.order)
            is ConfirmEffect.PaymentRequested -> state.copy(isPaymentSent = true)
            is ConfirmEffect.Paid -> state
            is ConfirmEffect.Closed -> state
        }
    },
    preProcessor = createReactions {
        on<ConfirmEffect.PaymentRequested> { _, state ->
            if (!state.isPaymentSent) {
                next(ConfirmAction.SendPayment)
            }
        }
        on<ConfirmEffect.Closed> { _, _ -> out(ConfirmNavigation.Closed) }
    },
)
```

- [x] 3. Запустить `./gradlew :sample:dagger:payment:desktopTest --tests '*ConfirmFeatureSpec*'` — `BUILD SUCCESSFUL`
- [x] 4. Запустить `./gradlew :sample:dagger:payment:check` — `BUILD SUCCESSFUL`
- [x] 5. Коммит — «Заказ оплачивается в сеансе кассы»

### Приёмка
- [x] Запустить `./gradlew :sample:dagger:payment:check` — `BUILD SUCCESSFUL`
- [x] Двойное нажатие платит один раз, закрытый сеанс не принимает оплату: `ConfirmFeatureSpec`, `DemoPaymentGatewaySpec`

## PR 13: у кассы есть экран оплаты
**Объём:** `sample/dagger/payment`: маршруты и экран «Подтверждение»; 20 файлов

### Задача 18: Маршруты кассы
- Создать: `confirm/router/ConfirmRoute.kt`, `main/router/UnpaidRoute.kt` — маршруты двух экранов
- Создать: `confirm/router/ConfirmRouter.kt` — закрывает экран; `confirm/view/ConfirmActions.kt` — действия экрана
- Создать: тесты `confirm/router/ConfirmRouteSpec.kt`, `main/router/UnpaidRouteSpec.kt`, `confirm/router/ConfirmRouterSpec.kt`; данные `confirm/router/ConfirmRouteSpecData.kt`, `main/router/UnpaidRouteSpecData.kt` — JSON сохранённого дерева
- Создать: `sample/dagger/payment/src/desktopTest/resources/payment/confirm_route.json`, `sample/dagger/payment/src/desktopTest/resources/payment/unpaid_route.json` — сохранённые маршруты

- [x] 1. Тесты: маршрут читается из сохранённого дерева и пишется в него; закрытие — `Pop`

`confirm_route.json`:
```json
{
  "type": "confirm",
  "orderId": 2
}
```

`unpaid_route.json`:
```json
{
  "type": "unpaid"
}
```

`ConfirmRouteSpecData.kt`:
```kotlin
package io.github.nakulov.strata.sample.dagger.payment.confirm.router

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
package io.github.nakulov.strata.sample.dagger.payment.confirm.router

import io.github.nakulov.kotestkit.serialization.withJson
import io.github.nakulov.strata.navigation.Route
import io.kotest.core.spec.style.BehaviorSpec

class ConfirmRouteSpec : BehaviorSpec({
    val route = ConfirmRoute(orderId = 2)

    // Маршрут лежит в сохранённом дереве: смена имени сбросила бы начатую оплату.
    withJson(json = makeConfirmRouteJson()) {
        shouldDecodeTest<Route>(resource = CONFIRM_ROUTE_RESOURCE, expected = route)
        shouldEncodeTest<Route>(value = route, resource = CONFIRM_ROUTE_RESOURCE)
    }
})
```

`UnpaidRouteSpecData.kt`:
```kotlin
package io.github.nakulov.strata.sample.dagger.payment.main.router

import io.github.nakulov.kotestkit.serialization.DefaultTestJson
import io.github.nakulov.strata.navigation.Route
import kotlinx.serialization.json.Json
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.polymorphic
import kotlinx.serialization.modules.subclass

const val UNPAID_ROUTE_RESOURCE = "payment/unpaid_route.json"

// Как в сохранённом дереве: маршрут — полиморфный Route, его имя — в поле type.
fun makeUnpaidRouteJson(): Json {
    return Json(DefaultTestJson) {
        serializersModule = SerializersModule {
            polymorphic(Route::class) {
                subclass(UnpaidRoute::class)
            }
        }
    }
}
```

`UnpaidRouteSpec.kt`:
```kotlin
package io.github.nakulov.strata.sample.dagger.payment.main.router

import io.github.nakulov.kotestkit.serialization.withJson
import io.github.nakulov.strata.navigation.Route
import io.kotest.core.spec.style.BehaviorSpec

class UnpaidRouteSpec : BehaviorSpec({
    // Маршрут лежит в сохранённом дереве: смена имени сбросила бы стек пользователя.
    withJson(json = makeUnpaidRouteJson()) {
        shouldDecodeTest<Route>(resource = UNPAID_ROUTE_RESOURCE, expected = UnpaidRoute)
        shouldEncodeTest<Route>(value = UnpaidRoute, resource = UNPAID_ROUTE_RESOURCE)
    }
})
```

`ConfirmRouterSpec.kt`:
```kotlin
package io.github.nakulov.strata.sample.dagger.payment.confirm.router

import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.strata.navigation.command.NavigationCommand
import io.github.nakulov.strata.navigation.test.RecordingNavigator
import io.github.nakulov.strata.screen.log.StrataScreenLogger
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.kotest.matchers.shouldBe
import io.mockk.mockk

class ConfirmRouterSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    val navigator = RecordingNavigator()
    val router = ConfirmRouter(navigator, mockk<StrataScreenLogger>())

    given(name = "экран закрыт") {
        `when` {
            router.onNavigation(ConfirmNavigation.Closed)
            then {
                navigator.commands shouldBe listOf(NavigationCommand.Pop())
            }
        }
    }
})
```

- [x] 2. Код

`ConfirmRoute.kt`:
```kotlin
package io.github.nakulov.strata.sample.dagger.payment.confirm.router

import io.github.nakulov.strata.navigation.Route
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
@SerialName("confirm")
internal data class ConfirmRoute(
    @SerialName("orderId")
    val orderId: Long,
) : Route
```

`UnpaidRoute.kt`:
```kotlin
package io.github.nakulov.strata.sample.dagger.payment.main.router

import io.github.nakulov.strata.navigation.Route
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** Неоплаченные заказы — первый экран кассы: с него приложение начинает её окно. */
@Serializable
@SerialName("unpaid")
data object UnpaidRoute : Route
```

`ConfirmActions.kt`:
```kotlin
package io.github.nakulov.strata.sample.dagger.payment.confirm.view

import io.github.nakulov.strata.screen.view.ViewActions

internal interface ConfirmActions : ViewActions {

    fun pay()

    fun close()
}
```

`ConfirmRouter.kt`:
```kotlin
package io.github.nakulov.strata.sample.dagger.payment.confirm.router

import io.github.nakulov.strata.navigation.command.NavigationCommand
import io.github.nakulov.strata.navigation.holder.Navigator
import io.github.nakulov.strata.sample.dagger.payment.confirm.view.ConfirmActions
import io.github.nakulov.strata.screen.log.StrataScreenLogger
import io.github.nakulov.strata.screen.news.Router
import javax.inject.Inject

internal class ConfirmRouter
@Inject constructor(
    private val navigator: Navigator,
    logger: StrataScreenLogger,
) : Router<ConfirmNavigation, ConfirmActions>(navigationClass = ConfirmNavigation::class, logger) {

    override fun onNavigation(news: ConfirmNavigation) {
        when (news) {
            is ConfirmNavigation.Closed -> navigator.execute(NavigationCommand.Pop())
        }
    }
}
```

- [x] 3. Запустить `./gradlew :sample:dagger:payment:desktopTest --tests '*ConfirmRouteSpec*' --tests '*UnpaidRouteSpec*' --tests '*ConfirmRouterSpec*'` — `BUILD SUCCESSFUL`
- [x] 4. Коммит — «У экранов кассы есть маршруты»

### Задача 19: Экран «Подтверждение»
- Создать: `ConfirmEntry.kt` — объявление экрана в стеке кассы
- Создать: `confirm/view/ConfirmView.kt`, `confirm/view/model/ConfirmViewState.kt`, `confirm/viewmodel/ConfirmViewModel.kt` — экран
- Создать: `title/CreateOrderTitle.kt`, `title/CreateSessionTitle.kt` — подписи, общие с экраном задачи 20
- Создать: тест `ConfirmEntrySpec.kt`, данные `ConfirmEntrySpecData.kt`, граф `PaymentTestComponent.kt` — экран в навигации

- [x] 1. Тест: оплата, «Назад», заказа больше нет

`ConfirmEntrySpecData.kt`:
```kotlin
package io.github.nakulov.strata.sample.dagger.payment

import io.github.nakulov.strata.sample.dagger.order.storage.api.model.DeliveryModel
import io.github.nakulov.strata.sample.dagger.order.storage.api.model.OrderModel

const val SESSION_TEXT = "Сеанс 7"
const val KETTLE_TEXT = "Чайник × 3"
const val MUG_TEXT = "Кружка × 1"
const val PAY_TEXT = "Оплатить"
const val PAID_TEXT = "Оплачено"
const val BACK_TEXT = "Назад"
const val KETTLE_ORDER_ID = 2L

fun makeKettleOrder(isPaid: Boolean = false): OrderModel {
    return OrderModel(
        id = KETTLE_ORDER_ID,
        productName = "Чайник",
        quantity = 3,
        delivery = DeliveryModel.COURIER,
        isPaid = isPaid,
    )
}

fun makePaidMugOrder(): OrderModel {
    return OrderModel(
        id = 1,
        productName = "Кружка",
        quantity = 1,
        delivery = DeliveryModel.PICKUP,
        isPaid = true,
    )
}
```

`PaymentTestComponent.kt`:
```kotlin
package io.github.nakulov.strata.sample.dagger.payment

import dagger.BindsInstance
import dagger.Component
import io.github.nakulov.strata.navigation.screen.ScreenFactory
import io.github.nakulov.strata.sample.dagger.order.storage.api.OrderStorage
import io.github.nakulov.strata.sample.dagger.payment.session.PaymentSession

// Маленький граф экранов кассы: вместо хранилища приложения и сеанса стека — то, что передаст тест.
@Component(modules = [ConfirmEntryModule::class])
internal interface PaymentTestComponent {

    fun screens(): Set<ScreenFactory<*>>

    @Component.Factory
    interface Factory {

        fun create(
            @BindsInstance
            storage: OrderStorage,
            @BindsInstance
            session: PaymentSession,
        ): PaymentTestComponent
    }
}
```

`ConfirmEntrySpec.kt`:
```kotlin
package io.github.nakulov.strata.sample.dagger.payment

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.runComposeUiTest
import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.strata.navigation.command.NavigationCommand
import io.github.nakulov.strata.navigation.host.StrataNavHost
import io.github.nakulov.strata.navigation.log.StrataNavigationLogger
import io.github.nakulov.strata.navigation.screen.Screens
import io.github.nakulov.strata.navigation.test.testNavigationHolder
import io.github.nakulov.strata.sample.dagger.order.storage.api.OrderStorage
import io.github.nakulov.strata.sample.dagger.payment.confirm.router.ConfirmRoute
import io.github.nakulov.strata.sample.dagger.payment.session.PaymentSession
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.mockk.every
import io.mockk.justRun
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalTestApi::class, ExperimentalCoroutinesApi::class)
class ConfirmEntrySpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    // Main нужен StrataView и viewModelScope; на десктопе его нет — подмена до теста.
    Dispatchers.setMain(UnconfinedTestDispatcher())
    afterSpec { Dispatchers.resetMain() }

    val orders = MutableStateFlow(listOf(makePaidMugOrder(), makeKettleOrder()))
    val storage = mockk<OrderStorage> {
        every { observeOrders() } returns orders
        every { markPaid(KETTLE_ORDER_ID) } answers {
            orders.value = listOf(makePaidMugOrder(), makeKettleOrder(isPaid = true))
        }
    }
    val session = mockk<PaymentSession> {
        every { id } returns 7
        justRun { pay(any()) }
    }
    val component = DaggerPaymentTestComponent.factory()
        .create(storage, session)
    // Мок без заглушек: предупреждение держателя роняет тест.
    val holder = testNavigationHolder(
        Screens(component.screens()),
        ConfirmRoute(orderId = KETTLE_ORDER_ID),
        mockk<StrataNavigationLogger>(),
    )

    given(name = "заказ оплачен") {
        `when` {
            runComposeUiTest {
                setContent { StrataNavHost(holder) }
                onNodeWithText(PAY_TEXT).performClick()
                waitForIdle()
                then {
                    onNodeWithText(SESSION_TEXT).assertExists()
                    onNodeWithText(KETTLE_TEXT).assertExists()
                    onNodeWithText(PAID_TEXT).assertExists()
                    onNodeWithText(PAY_TEXT).assertDoesNotExist()
                }
            }
        }
    }

    given(name = "поверх открыт другой заказ, затем — «Назад»") {
        `when` {
            runComposeUiTest {
                setContent { StrataNavHost(holder) }
                runOnIdle { holder.execute(NavigationCommand.Push(route = ConfirmRoute(orderId = 1))) }
                waitForIdle()
                onNodeWithText(BACK_TEXT).performClick()
                waitForIdle()
                then {
                    onNodeWithText(KETTLE_TEXT).assertExists()
                    onNodeWithText(MUG_TEXT).assertDoesNotExist()
                }
            }
        }
    }

    // Как после убийства процесса: маршрут восстановлен, а заказов в памяти уже нет.
    given(name = "открытого заказа больше нет") {
        `when` {
            runComposeUiTest {
                setContent { StrataNavHost(holder) }
                orders.value = emptyList()
                waitForIdle()
                then {
                    onNodeWithText(PAY_TEXT).assertDoesNotExist()
                    onNodeWithText(BACK_TEXT).assertExists()
                }
            }
        }
    }
})
```

- [x] 2. Код

`CreateOrderTitle.kt`:
```kotlin
package io.github.nakulov.strata.sample.dagger.payment.title

import io.github.nakulov.strata.sample.dagger.order.storage.api.model.OrderModel

private const val QUANTITY_SEPARATOR = " × "

// Что выбрали в списке, то и увидят перед оплатой.
internal fun createOrderTitle(order: OrderModel): String {
    return order.productName + QUANTITY_SEPARATOR + order.quantity
}
```

`CreateSessionTitle.kt`:
```kotlin
package io.github.nakulov.strata.sample.dagger.payment.title

private const val SESSION_PREFIX = "Сеанс "

// Одна подпись на оба экрана кассы: по номеру видно, что сеанс у них общий.
internal fun createSessionTitle(sessionId: Long): String {
    return SESSION_PREFIX + sessionId
}
```

`ConfirmViewState.kt`:
```kotlin
package io.github.nakulov.strata.sample.dagger.payment.confirm.view.model

import io.github.nakulov.strata.sample.dagger.order.storage.api.model.OrderModel
import io.github.nakulov.strata.screen.view.ViewState

internal data class ConfirmViewState(
    val sessionId: Long,
    val order: OrderModel? = null,
) : ViewState
```

`ConfirmView.kt`:
```kotlin
package io.github.nakulov.strata.sample.dagger.payment.confirm.view

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.github.nakulov.strata.sample.dagger.order.storage.api.model.OrderModel
import io.github.nakulov.strata.sample.dagger.payment.confirm.view.model.ConfirmViewState
import io.github.nakulov.strata.sample.dagger.payment.title.createOrderTitle
import io.github.nakulov.strata.sample.dagger.payment.title.createSessionTitle
import io.github.nakulov.strata.screen.news.NoEvents
import io.github.nakulov.strata.screen.view.StrataView
import javax.inject.Inject

private const val SCREEN_PADDING = 16
private const val PAY = "Оплатить"
private const val PAID = "Оплачено"
private const val BACK = "Назад"

internal class ConfirmView
@Inject constructor() : StrataView<ConfirmViewState, NoEvents, ConfirmActions>() {

    @Composable
    override fun Content(state: ConfirmViewState, actions: ConfirmActions) {
        Surface(modifier = Modifier.fillMaxSize()) {
            Column(modifier = Modifier.padding(all = SCREEN_PADDING.dp)) {
                Text(text = createSessionTitle(state.sessionId))
                state.order
                    ?.let { order -> Order(order, actions) }
                TextButton(onClick = { actions.close() }) { Text(text = BACK) }
            }
        }
    }

    @Composable
    private fun Order(order: OrderModel, actions: ConfirmActions) {
        Text(text = createOrderTitle(order))
        if (order.isPaid) {
            Text(text = PAID)
        } else {
            Button(onClick = { actions.pay() }) { Text(text = PAY) }
        }
    }
}
```

`ConfirmViewModel.kt`:
```kotlin
package io.github.nakulov.strata.sample.dagger.payment.confirm.viewmodel

import io.github.nakulov.strata.core.accept
import io.github.nakulov.strata.sample.dagger.payment.confirm.feature.confirm.ConfirmFeature
import io.github.nakulov.strata.sample.dagger.payment.confirm.feature.confirm.model.ConfirmAction
import io.github.nakulov.strata.sample.dagger.payment.confirm.router.ConfirmRouter
import io.github.nakulov.strata.sample.dagger.payment.confirm.view.ConfirmActions
import io.github.nakulov.strata.sample.dagger.payment.confirm.view.model.ConfirmViewState
import io.github.nakulov.strata.sample.dagger.payment.session.PaymentSession
import io.github.nakulov.strata.screen.news.NoEvents
import io.github.nakulov.strata.screen.viewmodel.StrataViewModel
import io.github.nakulov.strata.screen.viewmodel.viewStateOf
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject

internal class ConfirmViewModel
@Inject constructor(
    private val feature: ConfirmFeature,
    session: PaymentSession,
) : StrataViewModel<ConfirmViewState, NoEvents, ConfirmActions, ConfirmRouter>(
    features = listOf(feature),
    eventClass = NoEvents::class,
),
    ConfirmActions {

    override val viewState: StateFlow<ConfirmViewState> = viewStateOf(feature) { state ->
        ConfirmViewState(sessionId = session.id, order = state.order)
    }

    override val actions: ConfirmActions
        get() = this

    override fun onCreate() {
        feature.accept(ConfirmAction.Observe)
    }

    override fun pay() {
        feature.accept(ConfirmAction.Pay)
    }

    override fun close() {
        feature.accept(ConfirmAction.Close)
    }
}
```

`ConfirmEntry.kt`:
```kotlin
package io.github.nakulov.strata.sample.dagger.payment

import io.github.nakulov.strata.dagger.entry.ScreenEntry
import io.github.nakulov.strata.dagger.entry.createScreenEntry
import io.github.nakulov.strata.sample.dagger.payment.confirm.feature.confirm.model.ConfirmParams
import io.github.nakulov.strata.sample.dagger.payment.confirm.router.ConfirmRoute
import io.github.nakulov.strata.sample.dagger.payment.confirm.view.ConfirmView
import io.github.nakulov.strata.sample.dagger.payment.confirm.viewmodel.ConfirmViewModel

@ScreenEntry(stack = PaymentStack::class)
internal val confirmEntry = createScreenEntry<ConfirmRoute, ConfirmParams, ConfirmView, ConfirmViewModel>(
    paramsFunction = { route -> ConfirmParams(orderId = route.orderId) },
)
```

- [x] 3. Запустить `./gradlew :sample:dagger:payment:desktopTest --tests '*ConfirmEntrySpec*'` — `BUILD SUCCESSFUL`
- [x] 4. Запустить `./gradlew :sample:dagger:payment:check` — `BUILD SUCCESSFUL`
- [x] 5. Коммит — «Экран подтверждения оплачивает заказ»

### Приёмка
- [x] Запустить `./gradlew :sample:dagger:payment:check` — `BUILD SUCCESSFUL`
- [x] Заказа уже нет — экран открыт, кнопки «Оплатить» нет: `ConfirmEntrySpec`

## PR 14: неоплаченный заказ выбирают из списка
**Объём:** `sample/dagger/payment`: экран «Неоплаченные заказы»; 18 файлов

### Задача 20: Экран «Неоплаченные заказы»
- Создать: `UnpaidEntry.kt` — объявление экрана в стеке кассы
- Создать: `main/feature/unpaid/UnpaidActor.kt`, `main/feature/unpaid/UnpaidFeature.kt`; `main/feature/unpaid/model/` — `UnpaidAction.kt`, `UnpaidEffect.kt`, `UnpaidState.kt` — список заказов
- Создать: `main/router/UnpaidNavigation.kt`, `main/router/UnpaidRouter.kt` — открывает «Подтверждение»
- Создать: `main/view/UnpaidActions.kt`, `main/view/UnpaidView.kt`, `main/view/model/UnpaidViewState.kt`, `main/viewmodel/UnpaidViewModel.kt` — экран
- Создать: тесты `main/feature/unpaid/UnpaidFeatureSpec.kt`, данные `UnpaidFeatureSpecData.kt`; `main/router/UnpaidRouterSpec.kt`
- Создать: тест `UnpaidEntrySpec.kt`, данные `UnpaidEntrySpecData.kt` — список в навигации
- Изменить: `PaymentTestComponent.kt` — второй экран в графе

- [x] 1. Тесты: в списке нет оплаченных; выбор открывает подтверждение с тем же сеансом; оплаченный заказ уходит из списка

`UnpaidFeatureSpecData.kt`:
```kotlin
package io.github.nakulov.strata.sample.dagger.payment.main.feature.unpaid

import io.github.nakulov.strata.sample.dagger.order.storage.api.model.DeliveryModel
import io.github.nakulov.strata.sample.dagger.order.storage.api.model.OrderModel

const val KETTLE_ORDER_ID = 2L

fun makeKettleOrder(): OrderModel {
    return OrderModel(
        id = KETTLE_ORDER_ID,
        productName = "Чайник",
        quantity = 3,
        delivery = DeliveryModel.COURIER,
        isPaid = false,
    )
}

fun makePaidMugOrder(): OrderModel {
    return OrderModel(
        id = 1,
        productName = "Кружка",
        quantity = 1,
        delivery = DeliveryModel.PICKUP,
        isPaid = true,
    )
}
```

`UnpaidFeatureSpec.kt`:
```kotlin
package io.github.nakulov.strata.sample.dagger.payment.main.feature.unpaid

import io.github.nakulov.kotestkit.case
import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.kotestkit.withGivens
import io.github.nakulov.strata.core.accept
import io.github.nakulov.strata.core.test.test
import io.github.nakulov.strata.sample.dagger.order.storage.api.OrderStorage
import io.github.nakulov.strata.sample.dagger.payment.main.feature.unpaid.model.UnpaidAction
import io.github.nakulov.strata.sample.dagger.payment.main.feature.unpaid.model.UnpaidState
import io.github.nakulov.strata.sample.dagger.payment.main.router.UnpaidNavigation
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.kotest.matchers.shouldBe
import io.mockk.every
import io.mockk.justRun
import io.mockk.mockk
import io.mockk.verifySequence
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest

@OptIn(ExperimentalCoroutinesApi::class)
class UnpaidFeatureSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    val newsConsumer = mockk<(List<UnpaidNavigation>) -> Unit> {
        justRun { this@mockk(any()) }
    }
    val storage = mockk<OrderStorage> {
        every { observeOrders() } returns flowOf(listOf(makePaidMugOrder(), makeKettleOrder()))
    }
    val feature = UnpaidFeature(UnpaidActor(storage))

    withGivens(
        nameFn = { case -> "действие: ${case.arg1}" },
        case(
            arg1 = UnpaidAction.Observe,
            arg2 = emptyList(),
            arg3 = UnpaidState(orders = listOf(makeKettleOrder())),
        ),
        case(
            arg1 = UnpaidAction.OpenOrder(orderId = KETTLE_ORDER_ID),
            arg2 = listOf(UnpaidNavigation.OpenConfirm(orderId = KETTLE_ORDER_ID)),
            arg3 = UnpaidState(orders = emptyList()),
        ),
    ) { action, expectedNews, expectedState ->
        `when` {
            runTest {
                feature.test(this) { news ->
                    accept(action)
                    advanceUntilIdle()
                    newsConsumer(news)
                }
            }
            then {
                verifySequence { newsConsumer(expectedNews) }
                feature.state
                    .value shouldBe expectedState
            }
        }
    }
})
```

`UnpaidRouterSpec.kt`:
```kotlin
package io.github.nakulov.strata.sample.dagger.payment.main.router

import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.strata.navigation.command.NavigationCommand
import io.github.nakulov.strata.navigation.test.RecordingNavigator
import io.github.nakulov.strata.sample.dagger.payment.confirm.router.ConfirmRoute
import io.github.nakulov.strata.screen.log.StrataScreenLogger
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.kotest.matchers.shouldBe
import io.mockk.mockk

class UnpaidRouterSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    val navigator = RecordingNavigator()
    val router = UnpaidRouter(navigator, mockk<StrataScreenLogger>())

    given(name = "выбран заказ 5") {
        `when` {
            router.onNavigation(UnpaidNavigation.OpenConfirm(orderId = 5))
            then {
                navigator.commands shouldBe listOf(NavigationCommand.Push(route = ConfirmRoute(orderId = 5)))
            }
        }
    }
})
```

`UnpaidEntrySpecData.kt`:
```kotlin
package io.github.nakulov.strata.sample.dagger.payment

const val NO_ORDERS_TEXT = "Неоплаченных заказов нет"
```

`PaymentTestComponent.kt`:
```diff
-@Component(modules = [ConfirmEntryModule::class])
+@Component(modules = [UnpaidEntryModule::class, ConfirmEntryModule::class])
```

`UnpaidEntrySpec.kt`:
```kotlin
package io.github.nakulov.strata.sample.dagger.payment

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.runComposeUiTest
import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.strata.navigation.host.StrataNavHost
import io.github.nakulov.strata.navigation.log.StrataNavigationLogger
import io.github.nakulov.strata.navigation.screen.Screens
import io.github.nakulov.strata.navigation.test.testNavigationHolder
import io.github.nakulov.strata.sample.dagger.order.storage.api.OrderStorage
import io.github.nakulov.strata.sample.dagger.payment.main.router.UnpaidRoute
import io.github.nakulov.strata.sample.dagger.payment.session.PaymentSession
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalTestApi::class, ExperimentalCoroutinesApi::class)
class UnpaidEntrySpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    // Main нужен StrataView и viewModelScope; на десктопе его нет — подмена до теста.
    Dispatchers.setMain(UnconfinedTestDispatcher())
    afterSpec { Dispatchers.resetMain() }

    val orders = MutableStateFlow(listOf(makePaidMugOrder(), makeKettleOrder()))
    val storage = mockk<OrderStorage> {
        every { observeOrders() } returns orders
    }
    val session = mockk<PaymentSession> {
        every { id } returns 7
    }
    val component = DaggerPaymentTestComponent.factory()
        .create(storage, session)
    // Мок без заглушек: предупреждение держателя роняет тест.
    val holder = testNavigationHolder(
        Screens(component.screens()),
        UnpaidRoute,
        mockk<StrataNavigationLogger>(),
    )

    given(name = "один из двух заказов уже оплачен") {
        `when` {
            runComposeUiTest {
                setContent { StrataNavHost(holder) }
                waitForIdle()
                then {
                    onNodeWithText(SESSION_TEXT).assertExists()
                    onNodeWithText(KETTLE_TEXT).assertExists()
                    onNodeWithText(MUG_TEXT).assertDoesNotExist()
                }
            }
        }
    }

    given(name = "заказ выбран") {
        `when` {
            runComposeUiTest {
                setContent { StrataNavHost(holder) }
                onNodeWithText(KETTLE_TEXT).performClick()
                waitForIdle()
                then {
                    onNodeWithText(SESSION_TEXT).assertExists()
                    onNodeWithText(PAY_TEXT).assertExists()
                }
            }
        }
    }

    given(name = "последний неоплаченный заказ оплачен") {
        `when` {
            runComposeUiTest {
                setContent { StrataNavHost(holder) }
                orders.value = listOf(makePaidMugOrder(), makeKettleOrder(isPaid = true))
                waitForIdle()
                then {
                    onNodeWithText(NO_ORDERS_TEXT).assertExists()
                    onNodeWithText(KETTLE_TEXT).assertDoesNotExist()
                }
            }
        }
    }
})
```

- [x] 2. Код

`UnpaidAction.kt`:
```kotlin
package io.github.nakulov.strata.sample.dagger.payment.main.feature.unpaid.model

import io.github.nakulov.strata.core.action.Action
import io.github.nakulov.strata.core.action.Wish

internal sealed interface UnpaidAction : Action {

    data object Observe : UnpaidAction, Wish

    data class OpenOrder(
        val orderId: Long,
    ) : UnpaidAction,
        Wish
}
```

`UnpaidEffect.kt`:
```kotlin
package io.github.nakulov.strata.sample.dagger.payment.main.feature.unpaid.model

import io.github.nakulov.strata.sample.dagger.order.storage.api.model.OrderModel

internal sealed interface UnpaidEffect {

    data class Loaded(
        val orders: List<OrderModel>,
    ) : UnpaidEffect

    data class OrderOpened(
        val orderId: Long,
    ) : UnpaidEffect
}
```

`UnpaidState.kt`:
```kotlin
package io.github.nakulov.strata.sample.dagger.payment.main.feature.unpaid.model

import io.github.nakulov.strata.sample.dagger.order.storage.api.model.OrderModel

internal data class UnpaidState(
    val orders: List<OrderModel>,
)
```

`UnpaidActor.kt`:
```kotlin
package io.github.nakulov.strata.sample.dagger.payment.main.feature.unpaid

import io.github.nakulov.strata.core.actor.Actor
import io.github.nakulov.strata.core.actor.Strategy
import io.github.nakulov.strata.sample.dagger.order.storage.api.OrderStorage
import io.github.nakulov.strata.sample.dagger.payment.main.feature.unpaid.model.UnpaidAction
import io.github.nakulov.strata.sample.dagger.payment.main.feature.unpaid.model.UnpaidEffect
import io.github.nakulov.strata.sample.dagger.payment.main.feature.unpaid.model.UnpaidState
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import javax.inject.Inject

internal class UnpaidActor
@Inject constructor(
    private val storage: OrderStorage,
) : Actor<UnpaidAction, UnpaidState, UnpaidEffect>() {

    init {
        // Данные в памяти: ошибка здесь — ошибка в коде, приложение падает.
        on<UnpaidAction.Observe>(Strategy.Latest, errorFunction = { _ -> null }) { _, _ ->
            storage.observeOrders()
                .map { orders -> UnpaidEffect.Loaded(orders = orders.filterNot { order -> order.isPaid }) }
        }
        on<UnpaidAction.OpenOrder>(Strategy.Sequential, errorFunction = { _ -> null }) { open, _ ->
            flowOf(UnpaidEffect.OrderOpened(orderId = open.orderId))
        }
    }
}
```

`UnpaidFeature.kt`:
```kotlin
package io.github.nakulov.strata.sample.dagger.payment.main.feature.unpaid

import io.github.nakulov.strata.core.Feature
import io.github.nakulov.strata.core.processor.createReactions
import io.github.nakulov.strata.sample.dagger.payment.main.feature.unpaid.model.UnpaidAction
import io.github.nakulov.strata.sample.dagger.payment.main.feature.unpaid.model.UnpaidEffect
import io.github.nakulov.strata.sample.dagger.payment.main.feature.unpaid.model.UnpaidState
import io.github.nakulov.strata.sample.dagger.payment.main.router.UnpaidNavigation
import javax.inject.Inject

internal class UnpaidFeature
@Inject constructor(
    actor: UnpaidActor,
) : Feature<UnpaidAction, UnpaidState, UnpaidEffect, UnpaidNavigation>(
    initialState = UnpaidState(orders = emptyList()),
    actor = actor,
    reducer = { state, effect ->
        when (effect) {
            is UnpaidEffect.Loaded -> state.copy(orders = effect.orders)
            is UnpaidEffect.OrderOpened -> state
        }
    },
    preProcessor = createReactions {
        on<UnpaidEffect.OrderOpened> { effect, _ -> out(UnpaidNavigation.OpenConfirm(orderId = effect.orderId)) }
    },
)
```

`UnpaidNavigation.kt`:
```kotlin
package io.github.nakulov.strata.sample.dagger.payment.main.router

import io.github.nakulov.strata.screen.news.NavigationNews

internal sealed interface UnpaidNavigation : NavigationNews {

    data class OpenConfirm(
        val orderId: Long,
    ) : UnpaidNavigation
}
```

`UnpaidRouter.kt`:
```kotlin
package io.github.nakulov.strata.sample.dagger.payment.main.router

import io.github.nakulov.strata.navigation.command.NavigationCommand
import io.github.nakulov.strata.navigation.holder.Navigator
import io.github.nakulov.strata.sample.dagger.payment.confirm.router.ConfirmRoute
import io.github.nakulov.strata.sample.dagger.payment.main.view.UnpaidActions
import io.github.nakulov.strata.screen.log.StrataScreenLogger
import io.github.nakulov.strata.screen.news.Router
import javax.inject.Inject

internal class UnpaidRouter
@Inject constructor(
    private val navigator: Navigator,
    logger: StrataScreenLogger,
) : Router<UnpaidNavigation, UnpaidActions>(navigationClass = UnpaidNavigation::class, logger) {

    override fun onNavigation(news: UnpaidNavigation) {
        when (news) {
            is UnpaidNavigation.OpenConfirm ->
                navigator.execute(NavigationCommand.Push(route = ConfirmRoute(orderId = news.orderId)))
        }
    }
}
```

`UnpaidActions.kt`:
```kotlin
package io.github.nakulov.strata.sample.dagger.payment.main.view

import io.github.nakulov.strata.screen.view.ViewActions

internal interface UnpaidActions : ViewActions {

    fun openOrder(orderId: Long)
}
```

`UnpaidViewState.kt`:
```kotlin
package io.github.nakulov.strata.sample.dagger.payment.main.view.model

import io.github.nakulov.strata.sample.dagger.order.storage.api.model.OrderModel
import io.github.nakulov.strata.screen.view.ViewState

internal data class UnpaidViewState(
    val sessionId: Long,
    val orders: List<OrderModel>,
) : ViewState
```

`UnpaidView.kt`:
```kotlin
package io.github.nakulov.strata.sample.dagger.payment.main.view

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.github.nakulov.strata.sample.dagger.order.storage.api.model.OrderModel
import io.github.nakulov.strata.sample.dagger.payment.main.view.model.UnpaidViewState
import io.github.nakulov.strata.sample.dagger.payment.title.createOrderTitle
import io.github.nakulov.strata.sample.dagger.payment.title.createSessionTitle
import io.github.nakulov.strata.screen.news.NoEvents
import io.github.nakulov.strata.screen.view.StrataView
import javax.inject.Inject

private const val SCREEN_PADDING = 16
private const val TITLE = "Касса"
private const val NO_ORDERS = "Неоплаченных заказов нет"

internal class UnpaidView
@Inject constructor() : StrataView<UnpaidViewState, NoEvents, UnpaidActions>() {

    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    override fun Content(state: UnpaidViewState, actions: UnpaidActions) {
        Scaffold(topBar = { TopAppBar(title = { Text(text = TITLE) }) }) { padding ->
            Column(modifier = Modifier.padding(padding)) {
                PaddedText(text = createSessionTitle(state.sessionId))
                if (state.orders.isEmpty()) {
                    PaddedText(text = NO_ORDERS)
                } else {
                    OrderList(state.orders, actions)
                }
            }
        }
    }

    @Composable
    private fun OrderList(orders: List<OrderModel>, actions: UnpaidActions) {
        LazyColumn {
            items(orders, key = { order -> order.id }) { order ->
                PaddedText(
                    text = createOrderTitle(order),
                    modifier = Modifier.fillMaxWidth()
                        .clickable { actions.openOrder(order.id) },
                )
            }
        }
    }

    @Composable
    private fun PaddedText(text: String, modifier: Modifier = Modifier) {
        Text(text = text, modifier = modifier.padding(all = SCREEN_PADDING.dp))
    }
}
```

`UnpaidViewModel.kt`:
```kotlin
package io.github.nakulov.strata.sample.dagger.payment.main.viewmodel

import io.github.nakulov.strata.core.accept
import io.github.nakulov.strata.sample.dagger.payment.main.feature.unpaid.UnpaidFeature
import io.github.nakulov.strata.sample.dagger.payment.main.feature.unpaid.model.UnpaidAction
import io.github.nakulov.strata.sample.dagger.payment.main.router.UnpaidRouter
import io.github.nakulov.strata.sample.dagger.payment.main.view.UnpaidActions
import io.github.nakulov.strata.sample.dagger.payment.main.view.model.UnpaidViewState
import io.github.nakulov.strata.sample.dagger.payment.session.PaymentSession
import io.github.nakulov.strata.screen.news.NoEvents
import io.github.nakulov.strata.screen.viewmodel.StrataViewModel
import io.github.nakulov.strata.screen.viewmodel.viewStateOf
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject

internal class UnpaidViewModel
@Inject constructor(
    private val feature: UnpaidFeature,
    session: PaymentSession,
) : StrataViewModel<UnpaidViewState, NoEvents, UnpaidActions, UnpaidRouter>(
    features = listOf(feature),
    eventClass = NoEvents::class,
),
    UnpaidActions {

    override val viewState: StateFlow<UnpaidViewState> = viewStateOf(feature) { state ->
        UnpaidViewState(sessionId = session.id, orders = state.orders)
    }

    override val actions: UnpaidActions
        get() = this

    override fun onCreate() {
        feature.accept(UnpaidAction.Observe)
    }

    override fun openOrder(orderId: Long) {
        feature.accept(UnpaidAction.OpenOrder(orderId = orderId))
    }
}
```

`UnpaidEntry.kt`:
```kotlin
package io.github.nakulov.strata.sample.dagger.payment

import io.github.nakulov.strata.dagger.entry.ScreenEntry
import io.github.nakulov.strata.dagger.entry.createScreenEntry
import io.github.nakulov.strata.sample.dagger.payment.main.router.UnpaidRoute
import io.github.nakulov.strata.sample.dagger.payment.main.view.UnpaidView
import io.github.nakulov.strata.sample.dagger.payment.main.viewmodel.UnpaidViewModel

@ScreenEntry(stack = PaymentStack::class)
internal val unpaidEntry = createScreenEntry<UnpaidRoute, UnpaidView, UnpaidViewModel>()
```

- [x] 3. Запустить `./gradlew :sample:dagger:payment:desktopTest --tests '*UnpaidFeatureSpec*' --tests '*UnpaidRouterSpec*' --tests '*UnpaidEntrySpec*' --tests '*ConfirmEntrySpec*'` — `BUILD SUCCESSFUL`
- [x] 4. Запустить `./gradlew :sample:dagger:payment:check` — `BUILD SUCCESSFUL`
- [x] 5. Коммит — «Касса показывает неоплаченные заказы»

### Приёмка
- [x] Запустить `./gradlew :sample:dagger:payment:check` — `BUILD SUCCESSFUL`
- [x] Номер сеанса одинаков на обоих экранах, оплаченный заказ уходит из списка: `UnpaidEntrySpec`

## PR 15: магазин на desktop открывает несколько окон
**Объём:** `sample/dagger/app-desktop` и корневой `README.md`; 14 файлов

Исходники — в `sample/dagger/app-desktop/src/main/kotlin/io/github/nakulov/strata/sample/dagger/app/desktop/`, тесты — в `sample/dagger/app-desktop/src/test/kotlin/io/github/nakulov/strata/sample/dagger/app/desktop/`. Ниже — пути от этих папок.

### Задача 21: Список открытых окон
- Создать: `window/WindowKind.kt` — что показывает окно
- Создать: `window/OpenWindows.kt` — открытые окна; вход: `windows: Map<Int, WindowKind>`, `open(kind)`, `close(id)`
- Создать: тест `window/OpenWindowsSpec.kt`, данные `window/OpenWindowsSpecData.kt`

- [x] 1. Тест: сначала один магазин; два окна магазина — разные; номер закрытого окна не повторяется

`OpenWindowsSpecData.kt`:
```kotlin
package io.github.nakulov.strata.sample.dagger.app.desktop.window

internal fun makeShopWindow(): Map<Int, WindowKind> {
    return mapOf(0 to WindowKind.SHOP)
}

internal fun makeThreeWindows(): Map<Int, WindowKind> {
    return mapOf(
        0 to WindowKind.SHOP,
        1 to WindowKind.SHOP,
        2 to WindowKind.PAYMENT,
    )
}

internal fun makeReopenedPayment(): Map<Int, WindowKind> {
    return mapOf(0 to WindowKind.SHOP, 2 to WindowKind.PAYMENT)
}
```

`OpenWindowsSpec.kt`:
```kotlin
package io.github.nakulov.strata.sample.dagger.app.desktop.window

import io.github.nakulov.kotestkit.TestOptions
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.kotest.matchers.shouldBe

class OpenWindowsSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    val openWindows = OpenWindows()

    shouldReturnTest(expected = makeShopWindow(), options = TestOptions(name = "сначала открыт магазин")) {
        openWindows.windows
    }

    given(name = "открыты второе окно магазина и касса") {
        `when` {
            openWindows.open(WindowKind.SHOP)
            openWindows.open(WindowKind.PAYMENT)
            then {
                openWindows.windows shouldBe makeThreeWindows()
            }
        }
    }

    // Номер закрытого окна не повторяется: новое окно не получит чужой стек.
    given(name = "касса закрыта и открыта снова") {
        `when` {
            openWindows.open(WindowKind.PAYMENT)
            openWindows.close(id = 1)
            openWindows.open(WindowKind.PAYMENT)
            then {
                openWindows.windows shouldBe makeReopenedPayment()
            }
        }
    }
})
```

- [x] 2. Код

`WindowKind.kt`:
```kotlin
package io.github.nakulov.strata.sample.dagger.app.desktop.window

// Что показывает окно: от этого зависит, какой стек оно просит.
internal enum class WindowKind {
    SHOP,
    PAYMENT,
}
```

`OpenWindows.kt`:
```kotlin
package io.github.nakulov.strata.sample.dagger.app.desktop.window

import androidx.compose.runtime.mutableStateMapOf

// Открытые окна приложения: Main рисует Window на каждое. Сначала открыто одно окно магазина. Ключ — номер открытия:
// два окна магазина — разные окна. Карта — snapshot: Main перерисовывает окна при открытии и закрытии.
internal class OpenWindows {

    val windows: Map<Int, WindowKind>
        get() = kindsById.toMap()

    private val kindsById = mutableStateMapOf(0 to WindowKind.SHOP)

    private var nextId = 1

    fun open(kind: WindowKind) {
        kindsById[nextId] = kind
        nextId += 1
    }

    fun close(id: Int) {
        kindsById.remove(id)
    }
}
```

- [x] 3. Запустить `./gradlew :sample:dagger:app-desktop:test --tests '*OpenWindowsSpec*'` — `BUILD SUCCESSFUL`
- [x] 4. Запустить `./gradlew :sample:dagger:app-desktop:check` — `BUILD SUCCESSFUL`
- [x] 5. Коммит — «Магазин помнит открытые окна»

### Задача 22: «Новое окно» и «Касса» в меню
- Изменить: `sample/dagger/app-desktop/build.gradle.kts:14` — модуль кассы
- Изменить: `AppComponent.kt` — `getPaymentStack()`
- Создать: `PaymentApp.kt` — содержимое окна кассы; вход: `PaymentApp(component: AppComponent)`
- Изменить: `Main.kt` — окно на каждый элемент списка и меню «Окно»
- Создать: тест `PaymentAppSpec.kt`, данные `PaymentAppSpecData.kt`, шаги `OrderKettle.kt`
- Создать: тестовые `fixture/CreateWindowOwner.kt`, `fixture/TestWindows.kt` — окна без экрана
- Изменить: `README.md` (корневой) — что показывает магазин

- [x] 1. Тест: заказ из магазина оплачен в кассе и отмечен в «Заказах»; у двух касс разные сеансы, закрытие одной не мешает другой

`CreateWindowOwner.kt`:
```kotlin
package io.github.nakulov.strata.sample.dagger.app.desktop.fixture

import androidx.compose.ui.InternalComposeUiApi
import androidx.compose.ui.platform.DefaultArchitectureComponentsOwner
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.enableSavedStateHandles

// Исключение KT-TEST-6: владелец окна для теста — как у окна CMP, своё хранилище ViewModel и SavedStateRegistry.
// Lifecycle без проверки потока — тест не на главном.
@OptIn(InternalComposeUiApi::class)
fun createWindowOwner(): ViewModelStoreOwner {
    val owner = DefaultArchitectureComponentsOwner(enforceMainThread = false)
    owner.enableSavedStateHandles()
    return owner
}
```

`TestWindows.kt`:
```kotlin
package io.github.nakulov.strata.sample.dagger.app.desktop.fixture

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.key
import androidx.compose.ui.Modifier
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner

// Исключение KT-TEST-6: окна рядом в одной композиции, у каждого свой владелец. Настоящему Window нужен экран, а в CI
// его нет.
@Composable
fun TestWindows(windows: Map<ViewModelStoreOwner, @Composable () -> Unit>) {
    Row {
        windows.forEach { (owner, content) ->
            key(owner) {
                Box(modifier = Modifier.weight(weight = 1f)) {
                    CompositionLocalProvider(LocalViewModelStoreOwner provides owner) { content() }
                }
            }
        }
    }
}
```

`OrderKettle.kt`:
```kotlin
package io.github.nakulov.strata.sample.dagger.app.desktop

import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick

// Оформляет один чайник с самовывозом в открытом окне магазина.
@OptIn(ExperimentalTestApi::class)
fun ComposeUiTest.orderKettle() {
    onNodeWithText(KETTLE_TEXT).performClick()
    waitForIdle()
    onNodeWithText(ORDER_TEXT).performClick()
    waitForIdle()
    onNodeWithText(NEXT_TEXT).performClick()
    waitForIdle()
    onNodeWithText(FINISH_TEXT).performClick()
    waitForIdle()
}
```

`PaymentAppSpecData.kt`:
```kotlin
package io.github.nakulov.strata.sample.dagger.app.desktop

const val UNPAID_KETTLE_TEXT = "Чайник × 1"
const val PAID_KETTLE_TEXT = "Чайник × 1, самовывоз, оплачен"
const val PAY_TEXT = "Оплатить"
const val PAID_TEXT = "Оплачено"
const val FIRST_SESSION_TEXT = "Сеанс 1"
const val SECOND_SESSION_TEXT = "Сеанс 2"
```

`PaymentAppSpec.kt`:
```kotlin
package io.github.nakulov.strata.sample.dagger.app.desktop

import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.runComposeUiTest
import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.strata.sample.dagger.app.desktop.fixture.TestWindows
import io.github.nakulov.strata.sample.dagger.app.desktop.fixture.createWindowOwner
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec

// Граф настоящий: два стека приложения, общее хранилище заказов и сеанс у каждой кассы.
@OptIn(ExperimentalTestApi::class)
class PaymentAppSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    val component = DaggerAppComponent.create()
    val firstPayment = createWindowOwner()
    val shop: @Composable () -> Unit = { ShopApp(component) }
    val payment: @Composable () -> Unit = { PaymentApp(component) }
    val windows = mutableStateMapOf(createWindowOwner() to shop, firstPayment to payment)

    given(name = "заказ из окна магазина оплачен в кассе") {
        `when` {
            runComposeUiTest {
                setContent { TestWindows(windows) }
                orderKettle()
                onNodeWithText(UNPAID_KETTLE_TEXT).performClick()
                waitForIdle()
                onNodeWithText(PAY_TEXT).performClick()
                waitForIdle()
                onSection(ORDERS_TITLE).performClick()
                waitForIdle()
                then {
                    onNodeWithText(PAID_TEXT).assertExists()
                    onNodeWithText(PAID_KETTLE_TEXT).assertExists()
                }
            }
        }
    }

    given(name = "открыты две кассы, первая закрыта") {
        `when` {
            runComposeUiTest {
                setContent { TestWindows(windows) }
                orderKettle()
                onNodeWithText(FIRST_SESSION_TEXT).assertExists()
                runOnIdle { windows[createWindowOwner()] = payment }
                onNodeWithText(SECOND_SESSION_TEXT).assertExists()
                runOnIdle { windows -= firstPayment }
                runOnIdle {
                    firstPayment.viewModelStore
                        .clear()
                }
                onNodeWithText(UNPAID_KETTLE_TEXT).performClick()
                waitForIdle()
                onNodeWithText(PAY_TEXT).performClick()
                waitForIdle()
                then {
                    onNodeWithText(FIRST_SESSION_TEXT).assertDoesNotExist()
                    onNodeWithText(SECOND_SESSION_TEXT).assertExists()
                    onNodeWithText(PAID_TEXT).assertExists()
                }
            }
        }
    }
})
```

- [x] 2. Код

`sample/dagger/app-desktop/build.gradle.kts`:
```diff
     implementation(projects.sample.dagger.orderStorage)
+    implementation(projects.sample.dagger.payment)
     implementation(projects.sample.dagger.products)
```

`AppComponent.kt`:
```diff
 import io.github.nakulov.strata.sample.dagger.order.storage.OrderStorageModule
+import io.github.nakulov.strata.sample.dagger.payment.PaymentStack
 import io.github.nakulov.strata.sample.dagger.products.ProductsModule
@@
     fun getMainStack(): StackFactory<MainStack>
+
+    fun getPaymentStack(): StackFactory<PaymentStack>
 }
```

`PaymentApp.kt`:
```kotlin
package io.github.nakulov.strata.sample.dagger.app.desktop

import androidx.compose.runtime.Composable
import io.github.nakulov.strata.dagger.stack.rememberStack
import io.github.nakulov.strata.navigation.host.StrataNavHost
import io.github.nakulov.strata.navigation.host.rememberNavigationHolder
import io.github.nakulov.strata.sample.dagger.payment.main.router.UnpaidRoute

// Содержимое окна кассы. У каждой кассы свой стек, а с ним и свой сеанс оплаты.
@Composable
internal fun PaymentApp(component: AppComponent) {
    val stack = rememberStack(component.getPaymentStack())
    StrataNavHost(rememberNavigationHolder(stack.screens, UnpaidRoute))
}
```

`Main.kt` — новое содержимое файла:
```kotlin
package io.github.nakulov.strata.sample.dagger.app.desktop

import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.window.MenuBar
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import io.github.nakulov.strata.sample.dagger.app.desktop.window.OpenWindows
import io.github.nakulov.strata.sample.dagger.app.desktop.window.WindowKind

private const val SHOP_TITLE = "Strata Dagger"
private const val PAYMENT_TITLE = "Strata Dagger — касса"
private const val WINDOW_MENU = "Окно"
private const val NEW_WINDOW = "Новое окно"
private const val PAYMENT = "Касса"

// Компонент — один на приложение, поэтому создаётся до окон. Закрыто последнее окно — приложение завершается само.
fun main() {
    val component = DaggerAppComponent.create()
    application {
        val openWindows = remember { OpenWindows() }
        for ((id, kind) in openWindows.windows) {
            key(id) {
                AppWindow(
                    id = id,
                    kind = kind,
                    component = component,
                    openWindows = openWindows,
                )
            }
        }
    }
}

@Composable
private fun AppWindow(
    id: Int,
    kind: WindowKind,
    component: AppComponent,
    openWindows: OpenWindows,
) {
    val title = when (kind) {
        WindowKind.SHOP -> SHOP_TITLE
        WindowKind.PAYMENT -> PAYMENT_TITLE
    }
    Window(onCloseRequest = { openWindows.close(id) }, title = title) {
        MenuBar {
            Menu(text = WINDOW_MENU) {
                Item(text = NEW_WINDOW, onClick = { openWindows.open(WindowKind.SHOP) })
                Item(text = PAYMENT, onClick = { openWindows.open(WindowKind.PAYMENT) })
            }
        }
        when (kind) {
            WindowKind.SHOP -> ShopApp(component)
            WindowKind.PAYMENT -> PaymentApp(component)
        }
    }
}
```

- [x] 3. Корневой `README.md`
```diff
   им даёт Dagger;
+- desktop: в меню «Окно» — «Новое окно» и «Касса». У каждого окна свой стек, а заказы общие: оформленный в одном окне
+  виден в «Заказах» другого;
+- касса — модуль `payment` со своим стеком `PaymentStack`. Сеанс оплаты один на её окно: номер одинаков на обоих экранах,
+  а у второй кассы он другой. Оплаченный заказ отмечен в «Заказах»;
 - карточка получает номер товара через `ProductParams`;
```

- [x] 4. Запустить `./gradlew :sample:dagger:app-desktop:test --tests '*PaymentAppSpec*'` — `BUILD SUCCESSFUL`
- [x] 5. Запустить `./gradlew :sample:dagger:app-desktop:check` — `BUILD SUCCESSFUL`
- [x] 6. Коммит — «Магазин на desktop открывает новое окно и кассу»

### Приёмка
- [x] Запустить `./gradlew build` — `BUILD SUCCESSFUL`
- [x] Два стека собираются, у каждого свои экраны: `CreateAppStacksSpec`, `UserProjectSpec`
- [x] Общий объект один на окно и переживает повторный запрос стека: `StackFactorySpec`, `RememberStackSpec`
- [x] Общий объект закрывается после экранов: `RememberStackSpec`
- [x] «Новое окно» и «Касса»: `PaymentAppSpec`, `OpenWindowsSpec`
- [x] Документация: README `strata-dagger` и корневой описывают стеки, `create()` в них нет

## Открыто
- Нет.

## После завершения
До слияния long-ветки в `dev`, вручную:
- Поворот на Android. Открыть магазин на Dagger, оформить заказ до шага доставки, повернуть экран. Ожидание: тот же шаг, тот же выбор. Настройки эмулятора менять только с согласия пользователя.
- Порядок закрытия на Android. Временно, без коммита: общий объект `@StackScope` с записью в лог из `onClose` и запись из `onCleared` ViewModel экрана; закрыть Activity кнопкой «Назад». Ожидание: сначала экраны, потом `onClose`. Иначе — запасной вариант из «Обзора решения».
- Окна на desktop: `./gradlew :sample:dagger:app-desktop:run`. Меню «Окно» → «Новое окно»: второй магазин начинает с первого экрана, заказ из одного окна виден в «Заказах» другого. Меню → «Касса» дважды: сеансы 1 и 2. Закрыть первую кассу, оплатить во второй: заказ отмечен «оплачен» в обоих магазинах. Закрыть все окна: приложение завершилось.
- Магазин на опубликованных артефактах: `./gradlew publishToMavenLocal`, затем `./gradlew :sample:dagger:app-desktop:run -Pstrata.useArtifacts`. Ожидание: магазин открылся, «Касса» из меню работает.

После слияния: поворот и убийство процесса с открытой оплатой — задача #277.
