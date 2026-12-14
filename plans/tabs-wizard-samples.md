# Примеры вкладок и мастера

**Цель:** запускаемые примеры «вкладки» и «мастер» — модули `:sample:tabs` и `:sample:wizard`, подключённые к `app-android` и `app-desktop`, с UI-тестами на десктопе.
**Архитектура:** общая настройка KMP-модуля выносится из `strata.library` в скрипт `strata.multiplatform`; на нём — плагин примеров `strata.sample.library` без публикации и контроля API. Каждый пример отдаёт `Set<ScreenFactory<*>>` и свой маршрут-контейнер; приложение добавляет фабрики в свой `Screens` и пункт на главный экран демо.
**Стек:** Kotlin Multiplatform (Android + десктоп), Compose Multiplatform, Strata (`strata-core`, `strata-navigation`, `strata-screen`), Kotest + KotestKit, `compose.ui.test`.

---

## Ограничения
- Не трогать: код `strata-*` (`strata-core`, `strata-navigation`, `strata-screen` и их `-test`) — он в других подзадачах #6.
- Примеры не зависят друг от друга, без предметной области (память «Нейтральные примеры»).
- Плагин примеров — без публикации и контроля API.
- `-Pstrata.useArtifacts` собирает и примеры на опубликованных `strata-*` (`substituteStrataArtifacts`).
<!-- Упёрся в ограничение — остановись, новый круг обсуждения с пользователем. -->

## Обзор
- Что реализуется: плагин сборки модулей-примеров; пример «вкладки» — контейнер с двумя вкладками, панелью и диалогом из вкладки; пример «мастер» — контейнер с тремя шагами на общей фиче, второй шаг — диалог, результат — экрану под мастером; пункты «Пример: вкладки» и «Пример: мастер» на главном экране демо Android и десктопа.
- Какую проблему решает, что даёт: анимацию панели, predictive back внутри вкладки, диалог из вкладки и мастер с общей фичей можно проверить руками на устройстве и окне, а поведение дерева — UI-тестами.
- Как встраивается: модули `sample/tabs`, `sample/wizard` по формату каталога (`groom-1.md` п. 9/9); каталога ещё нет (#11) — приложения подключают фабрики сами.
- Критерии цели:
  - `./gradlew check` — `BUILD SUCCESSFUL`;
  - UI-тест «вкладки»: фоновая вкладка сохраняет счётчик; повторный тап по вкладке снимает её стек; «назад» с нестартовой вкладки — стартовая; диалог из вкладки поверх оболочки;
  - UI-тест «мастер»: шаги делят состояние общей фичи; шаг-диалог видит ViewModel контейнера; `Pop(result)` отдаёт результат экрану под мастером;
  - главный экран демо открывает оба примера (Android и десктоп).

## Контекст
- Задействованные файлы:
  - `build-logic/convention/src/main/kotlin/strata.library.gradle.kts` — KMP-цели, Kotest, detekt проекта вместе с публикацией и ABI;
  - `build-logic/convention/src/main/kotlin/strata.compose.gradle.kts` — компилятор Compose и Compose Multiplatform;
  - `build-logic/convention/src/main/kotlin/io/github/nakulov/strata/buildlogic/publishing/ArtifactSubstitution.kt` — `substituteStrataArtifacts()`;
  - `build-logic/convention/src/main/kotlin/io/github/nakulov/strata/buildlogic/config/Namespace.kt` — `createNamespace()`: `:sample:tabs` → `io.github.nakulov.strata.sample.tabs`;
  - `gradle/libs.versions.toml:61-65` — алиасы плагинов build-logic;
  - `settings.gradle.kts:65-72` — модули;
  - `sample/app-desktop/.../navigation/DemoScreens.kt`, `sample/app-android/.../navigation/DemoScreens.kt` — `Screens` демо и главный экран;
  - `sample/app-desktop/src/test/.../DemoAppSpec.kt` — UI-тест демо.
- API библиотеки:
  - `container<R>(tabsFunction, result, contentConsumer)` — `strata-navigation/.../screen/ContainerBuilder.kt:15`;
  - `ContainerScope` (`tabs`, `activeTab`, `Content()`) — `screen/ContainerScope.kt`; `Modifier.containerPanel(scope)` — `host/ContainerPanel.kt:13`;
  - `screen<R> { route, parent -> }` — `screen/ScreenBuilder.kt:28`; `NavigationCommand.OnChild`, `SelectTab`, `Pop(result)` — `command/NavigationCommand.kt`;
  - `NavigationHolder.back()` — `holder/NavigationHolder.kt:55`; `testNavigationHolder(screens, start, logger)` — `strata-navigation-test/.../TestNavigationHolder.kt:15`; `RecordingNavigator` — `strata-navigation-test/.../RecordingNavigator.kt:11`;
  - `StrataScreen`, `StrataView`, `StrataViewModel`, `Router`, `viewStateOf`, `ViewModelStoreOwner.requireViewModel()` — `strata-screen`; `runScreenTest` — `strata-screen-test/.../RunScreenTest.kt`;
  - `Feature`, `FeatureHandle`, `accept`, `Actor`, `Reaction`, `Saver`, `Reducer` (`fun interface`) — `strata-core`; `Feature.test(scope)` — `strata-core-test/.../FeatureTest.kt`.
- Паттерны:
  - оболочка без логики — простой composable (README `strata-navigation`, «Контейнер»); оболочка с общей фичей — `StrataScreen` в записи-контейнера (README `strata-screen`, «Контейнер с общей фичей»);
  - фича-пример без загрузки — `CounterActor`/`CounterFeature` в `sample/app-android/.../counter/`; экран демо — `DemoScreen`;
  - UI-тест хоста — `runComposeUiTest` + `testNavigationHolder` + `StrataNavHost`, как `strata-navigation/src/desktopTest/.../StrataNavHostSpec.kt`;
  - тест фичи — `feature.test(this) { news -> … }` + мок `newsConsumer`, как `strata-core-test/.../FeatureTestSpec.kt:28`.
- Образец `sample/app-android/.../counter/CounterView.kt:31-34` (`Modifier` с первым звеном на новой строке) нарушает KT-FMT-2 — пишем по банку: первое звено на строке с `Modifier`.
- Образец `sample/app-android/.../counter/CounterFeature.kt:12` (`Reaction.Out(…)` без имени аргумента) нарушает KT-CLASS-8 — пишем по банку: `Reaction.Out(news = …)`.
- UI-тест с `StrataScreen` на десктопе подменяет `Dispatchers.Main` — как `strata-screen/src/desktopTest/.../host/StrataScreenSpec.kt:37-40`.
- Зависимости: `strata-*` — проектами (`projects.strataNavigation` …), с `-Pstrata.useArtifacts` — из `mavenLocal`.

## Структура файлов

Отвечает за общую сборку KMP-модуля:
- Создать: `build-logic/convention/src/main/kotlin/strata.multiplatform.gradle.kts` — KMP-модуль Strata: цели Android и десктоп, Kotest на JUnit Platform, detekt проекта, порог покрытия стандарта
- Изменить: `build-logic/convention/src/main/kotlin/strata.library.gradle.kts` — применяет `strata.multiplatform`, остаются публикация и контроль API

Отвечает за сборку модуля-примера:
- Создать: `build-logic/convention/src/main/kotlin/strata.sample.library.gradle.kts` — модуль-пример: `strata.multiplatform` + `strata.compose` + `substituteStrataArtifacts()`
- Изменить: `gradle/libs.versions.toml:65` — алиас `strata-sample-library`
- Изменить: `settings.gradle.kts:72` — `include(":sample:tabs")`, `include(":sample:wizard")`

Пример «вкладки» (`sample/tabs/src/commonMain/kotlin/io/github/nakulov/strata/sample/tabs/`):
- Создать: `sample/tabs/build.gradle.kts` — зависимости и порог покрытия модуля
- Создать: `TabsRoute.kt` — маршруты: контейнер, страница вкладки, заметка; вход — `TabsRoute.Container`
- Создать: `TabsScreens.kt` — фабрики примера; вход: `createTabsScreens(): Set<ScreenFactory<*>>`
- Создать: `TabsShell.kt` — оболочка: экран вкладки и панель вкладок
- Создать: `TabPage.kt` — страница вкладки: счётчик `rememberSaveable`, переход вглубь, заметка
- Создать: `NoteDialog.kt` — диалог из вкладки
- Создать: `sample/tabs/src/desktopTest/.../TabsScreensSpec.kt`, `TabsScreensSpecData.kt` — UI-тест примера

Пример «мастер», общая фича (`sample/wizard/src/commonMain/kotlin/io/github/nakulov/strata/sample/wizard/`):
- Создать: `sample/wizard/build.gradle.kts` — зависимости и порог покрытия модуля
- Создать: `WizardRoute.kt` — маршруты: контейнер и три шага; вход — `WizardRoute.Container`
- Создать: `WizardAction.kt` — Wish шагов: отметка, переход, завершение
- Создать: `WizardState.kt` — состояние общей фичи, оно же сохраняемая модель
- Создать: `WizardNavigation.kt` — News навигации общей фичи
- Создать: `WizardActor.kt` — обработчики действий без загрузки
- Создать: `WizardFeature.kt` — общая фича шагов
- Создать: `WizardSaver.kt` — сохранение состояния общей фичи
- Создать: `sample/wizard/src/desktopTest/.../WizardFeatureSpec.kt` — тест фичи

Пример «мастер», оболочка без UI:
- Создать: `WizardResult.kt` — результат мастера экрану под ним; вход — `WizardResult(marks)`
- Создать: `WizardViewModel.kt` — ViewModel оболочки: общая фича и её `FeatureHandle` для шагов
- Создать: `WizardRouter.kt` — Router оболочки: шаг — `OnChild(Push)`, завершение — `Pop(result)`
- Создать: `sample/wizard/src/desktopTest/.../WizardViewModelSpec.kt` — сценарий ViewModel с Router

Пример «мастер», экраны:
- Создать: `WizardShellView.kt` — View оболочки: заголовок со счётом общей фичи
- Создать: `WizardShellScreen.kt` — `StrataScreen` оболочки
- Создать: `WizardShell.kt` — оболочка-контейнер: заголовок-панель и шаг
- Создать: `WizardStep.kt` — шаг мастера на `FeatureHandle` общей фичи
- Создать: `WizardScreens.kt` — фабрики примера; вход: `createWizardScreens(): Set<ScreenFactory<*>>`
- Создать: `sample/wizard/src/desktopTest/.../WizardScreensSpec.kt`, `WizardScreensSpecData.kt` — UI-тест примера
- Создать: `sample/wizard/src/desktopTest/.../HostTestRoute.kt`, `ResultTestScreen.kt` — экран под мастером для UI-теста

Подключение к приложениям:
- Изменить: `sample/app-desktop/build.gradle.kts:6` — зависимости на примеры
- Изменить: `sample/app-desktop/src/main/kotlin/io/github/nakulov/strata/sample/app/desktop/navigation/DemoScreens.kt:20-35` — фабрики примеров и пункты главного экрана
- Изменить: `sample/app-desktop/src/test/kotlin/io/github/nakulov/strata/sample/app/desktop/DemoAppSpec.kt`, `DemoAppSpecData.kt` — пункты открывают примеры
- Изменить: `sample/app-android/build.gradle.kts:9` — зависимости на примеры
- Изменить: `sample/app-android/src/main/kotlin/io/github/nakulov/strata/sample/app/android/navigation/DemoScreens.kt:24-46` — фабрики примеров и пункты главного экрана

## Прогресс
- `[x]` — сразу после завершения; ➕ — новая задача (только с согласия пользователя); ⚠️ — проблема или блокер.
- Отклонение от объёма — обнови план. Всё — не молча: сообщай пользователю.
- План синхронен с фактической работой.

## Обзор решения
- Подход и архитектура: из груминга (#70, решения 1–6; #6 п. 1/6) — каждый пример своим модулем, плагин `strata.sample.library`, модуль отдаёт фабрики и маршрут, UI-тест в `desktopTest`.
- Решения:
  - общая настройка KMP — скрипт `strata.multiplatform`, его применяют `strata.library` и `strata.sample.library` — без двух копий одной настройки (этап 2, «Объём»);
  - плагин — скрипт `strata.sample.library.gradle.kts`, а не класс `StrataSampleLibraryPlugin.kt` и функции `configureKotlinMultiplatform`/`applyCompose*` из задачи #70: после #66 плагины build-logic — скрипты, таких функций нет — изменено при плане;
  - шаг мастера — composable на `FeatureHandle` из ViewModel оболочки (`parent.requireViewModel<WizardViewModel>().handle`), без своей ViewModel: решение 5 требует `requireViewModel` и `FeatureHandle`, своя ViewModel шага — ещё 4 файла (Actions, ViewModel, Router, View) без нового для проверки;
  - тексты шагов содержат заголовок шага («Шаг 1 · отметить»): шаг под диалогом остаётся в дереве семантики, одинаковые тексты двух шагов UI-тест не различил бы;
  - `@SerialName` маршрутов примеров — с префиксом модуля (`tabs_page`, `wizard_first`): `Screens` приложения сохраняет маршруты всех модулей полиморфно, имена не должны совпасть;
  - редьюсер мастера — лямбдой в `WizardFeature` (`Reducer` — `fun interface`): три ветки, как `postProcessor` в `CounterFeature`;
  - «назад» в UI-теста вкладок — `holder.back()`: тот же вызов, что делает обработчик «назад» хоста (README `strata-navigation`, «Держатель и хост»); Esc `runComposeUiTest` в диспетчер не передаёт (`strata-navigation/src/desktopTest/.../HostBackInput.kt`).
- Как вписывается в систему: модули `:sample:*` в формате каталога `groom-1.md` п. 9/9; приложения зависят от примеров, примеры — только от `strata-*`.
- Обратная совместимость: нужна для `strata.library` — модули `strata-*` собираются, как раньше (`./gradlew check` без изменений модулей).
- Запасной: функция `configureStrataMultiplatform()` в `buildlogic/config/`, которую вызывают оба скрипта, — переходим, если скрипт `strata.library` не получает аксессоры `kotlin { }` после `id("strata.multiplatform")`.
- Отклонено:
  - дублировать настройку KMP в `strata.sample.library` — две копии расходятся;
  - пример внутри нынешнего `sample`, как в #5 — переделка в #11 (груминг #6);
  - без примеров — ручную проверку UI негде сделать до #11 (груминг #6);
  - своя ViewModel у шага мастера, как в README `strata-screen` — +4 файла на шаг-экран, связку «контейнер — шаг» проверяет и шаг на `FeatureHandle`.

## Технические детали
- Структуры данных:
  - `TabsRoute`: `Container` (`tabs`), `Page(title: String, depth: Int)` (`tabs_page`), `Note` (`tabs_note`); вкладки — `Page("Первая", 0)`, `Page("Вторая", 0)`;
  - `WizardRoute`: `Container` (`wizard`), `First`, `Second` (диалог), `Third` (`wizard_first` … `wizard_third`);
  - `WizardAction`: `Mark`, `Open(step: WizardRoute)`, `Finish` — все `Wish`;
  - `WizardState(marks: Int)` — `@Serializable`, сохраняется `WizardSaver` как есть;
  - `WizardNavigation`: `OpenStep(step)`, `Finished(marks)` — `NavigationNews`;
  - `WizardResult(marks: Int)` — `@Serializable` `NavigationResult`, `@SerialName("wizard_result")`.
- Поток мастера: шаг → `handle.accept(Wish)` → `WizardFeature` → News `WizardNavigation` → `WizardRouter` (Navigator записи-контейнера) → `OnChild(Push(step))` или `Pop(result = WizardResult(marks))`.
- ViewModel оболочки создаёт `WizardShellScreen.Content()` в хранилище записи-контейнера; в `WizardShell` заголовок рисуется до `scope.Content()` — ViewModel создана раньше, чем шаг её достаёт.
- Видимость: всё внутри модулей — `internal`, кроме маршрутов, `WizardResult`, `createTabsScreens`, `createWizardScreens` (KT-CLASS-6).
- Порог покрытия модуля (KT-TEST-7): ставится `100`, прогон `check`; падение `koverVerify` с `lines covered percentage is <N>` — порог = `<N>` с округлением вниз.

## Состав работ
**Шаги реализации** (в этой кодовой базе):
- PR 1: общая сборка KMP-модуля и плагин модулей-примеров
  - [x] Задача 1: скрипт `strata.multiplatform`, `strata.library` на нём
  - [x] Задача 2: плагин `strata.sample.library`
  - [x] Приёмка
- PR 2: пример «вкладки»
  - [x] Задача 3: модуль `:sample:tabs`
  - [x] Приёмка
- PR 3: общая фича мастера
  - [x] Задача 4: модуль `:sample:wizard` с общей фичей
  - [x] Приёмка
- PR 4: ViewModel мастера ведёт шаги
  - [x] Задача 5: ViewModel и Router оболочки
  - [x] Приёмка
- PR 5: мастер на экране
  - [x] Задача 6: оболочка, шаги и фабрики мастера
  - [x] Приёмка
- PR 6: примеры на главном экране демо
  - [ ] Задача 7: подключение к `app-desktop`
  - [ ] Задача 8: подключение к `app-android`
  - [ ] Задача 9: стандарты 1.4.0
  - [ ] Приёмка

**После завершения** (внешнее, без чекбоксов):
- ручная проверка на Android и десктопе — раздел «После завершения»;
- отметить ручные критерии в задаче #70.

## PR 1: общая сборка KMP-модуля и плагин модулей-примеров
**Объём:** `strata.multiplatform.gradle.kts`, `strata.library.gradle.kts`, `strata.sample.library.gradle.kts`, `libs.versions.toml`; ≈ 4 файла

### Задача 1: скрипт `strata.multiplatform`, `strata.library` на нём
- Создать: `build-logic/convention/src/main/kotlin/strata.multiplatform.gradle.kts` — KMP-модуль Strata
- Изменить: `build-logic/convention/src/main/kotlin/strata.library.gradle.kts` — применяет `strata.multiplatform`

Рефакторинг без изменения поведения. Тест: не применим — настройка сборки без логики; проверка — `check` всех модулей `strata-*` на новом скрипте.

- [x] 1. Создать `strata.multiplatform.gradle.kts`:
```kotlin
import com.android.build.api.dsl.KotlinMultiplatformAndroidLibraryTarget
import io.github.nakulov.strata.buildlogic.config.StrataBuild
import io.github.nakulov.strata.buildlogic.config.createNamespace
import io.github.nakulov.strata.buildlogic.config.libs

// KMP-модуль Strata: цели Android и десктоп, тесты Kotest на JUnit Platform, detekt с правилами проекта
// (detekt-project.yml) и порог покрытия стандарта. Порог `standards { coverageMinBound }` задаёт модуль.
// Применяют strata.library и strata.sample.library.
plugins {
    id(/* id = */ "org.jetbrains.kotlin.multiplatform")
    id(/* id = */ "com.android.kotlin.multiplatform.library")
    id(/* id = */ "standards.kotlin")
}

kotlin {
    jvmToolchain(StrataBuild.JVM_VERSION)
    jvm(name = "desktop")
    extensions.configure<KotlinMultiplatformAndroidLibraryTarget> {
        namespace = createNamespace()
        compileSdk {
            version = release(StrataBuild.ANDROID_COMPILE_SDK) {
                minorApiLevel = StrataBuild.ANDROID_COMPILE_SDK_MINOR
            }
        }
        minSdk = StrataBuild.ANDROID_MIN_SDK
        // commonTest идёт и на Android JVM: код androidMain выполняется в тестах и входит в порог покрытия.
        withHostTest {
            // Неподменённый вызов Android API в тесте падает: Android API — только за internal-обёрткой,
            // тест мокает обёртку.
            isReturnDefaultValues = false
        }
    }
    sourceSets {
        commonTest.dependencies {
            implementation(libs.kotestkit)
            implementation(libs.mockk)
        }
    }
}

// Kotest — на JUnit Platform: и тесты desktop, и host-тесты Android.
tasks.withType<Test>()
    .configureEach {
        useJUnitPlatform()
    }

// Правила проекта поверх стандарта: имена @Composable с заглавной и тестовые source set'ы KMP
// (`commonTest`, `desktopTest`), которые не попадают под маску `**/test/**` стандарта.
detekt {
    config.from(rootProject.file(/* path = */ "detekt-project.yml"))
}
```
- [x] 2. Заменить `strata.library.gradle.kts` целиком:
```kotlin
import io.github.nakulov.strata.buildlogic.config.StrataBuild
import org.jetbrains.kotlin.gradle.dsl.abi.ExperimentalAbiValidation

// Библиотечный модуль strata-*: KMP-модуль Strata (strata.multiplatform), контроль публичного API и публикация.
// Порог покрытия `standards { coverageMinBound }` задаёт модуль.
plugins {
    id(/* id = */ "strata.multiplatform")
    `maven-publish`
}

group = StrataBuild.GROUP

kotlin {
    explicitApi()
    // Валидация ABI в KGP экспериментальная; отдельный binary-compatibility-validator отклонён — развитие ушло в KGP.
    @OptIn(ExperimentalAbiValidation::class)
    abiValidation()
}

tasks.check {
    dependsOn("checkLegacyAbi")
}

// KMP сам создаёт публикацию на каждую цель (strata-core-android, strata-core-desktop) и корневую с метаданными.
publishing {
    publications.withType<MavenPublication>()
        .configureEach {
            pom {
                name = project.name
                url = "https://github.com/Nakulov/android-arch"
            }
        }
    repositories {
        maven {
            name = "GitHubPackages"
            url = uri(/* path = */ "https://maven.pkg.github.com/Nakulov/android-arch")
            // Логин и токен — свойства GitHubPackagesUsername / GitHubPackagesPassword, нужны только при publish.
            credentials(PasswordCredentials::class)
        }
    }
}
```
- [x] 3. Запустить `./gradlew check` — `BUILD SUCCESSFUL`. Падает `Unresolved reference: kotlin` в `strata.library.gradle.kts` — аксессоры не сгенерированы: переход на запасной вариант (`Обзор решения`), ⚠️ и сообщить пользователю.
- [x] 4. Запустить `./gradlew publishToMavenLocal` — `BUILD SUCCESSFUL`: публикация не сломана переносом.
- [x] 5. Коммит — «Общий скрипт KMP-модуля strata.multiplatform».

### Задача 2: плагин `strata.sample.library`
- Создать: `build-logic/convention/src/main/kotlin/strata.sample.library.gradle.kts` — модуль-пример
- Изменить: `gradle/libs.versions.toml:65` — алиас плагина

Тест: не применим — настройка сборки без логики; модуль на плагине и его тест — задача 3.

- [x] 1. Создать `strata.sample.library.gradle.kts`:
```kotlin
import io.github.nakulov.strata.buildlogic.publishing.substituteStrataArtifacts

// Модуль-пример sample/*: KMP-модуль Strata (strata.multiplatform) с Compose (strata.compose), без публикации и
// контроля API. С -Pstrata.useArtifacts пример собирается на опубликованных strata-*.
plugins {
    id(/* id = */ "strata.multiplatform")
    id(/* id = */ "strata.compose")
}

substituteStrataArtifacts()
```
- [x] 2. В `gradle/libs.versions.toml` после строки 65 (`strata-sample-desktop`):
```toml
strata-sample-library = { id = "strata.sample.library" }
```
- [x] 3. Запустить `./gradlew check` — `BUILD SUCCESSFUL` (build-logic компилирует новый скрипт).
- [x] 4. Коммит — «Плагин модулей-примеров strata.sample.library».

### Приёмка
- [x] Запустить `./gradlew check` — `BUILD SUCCESSFUL`
- [x] Что даёт этот PR — `strata-*` собираются на `strata.multiplatform`, плагин примеров компилируется
- [x] Крайние случаи обработаны: `publishToMavenLocal` проходит

## PR 2: пример «вкладки»
**Объём:** `settings.gradle.kts`, `sample/tabs/` — 6 файлов кода и сборки, 2 теста; ≈ 9 файлов

### Задача 3: модуль `:sample:tabs`
- Изменить: `settings.gradle.kts:72` — модуль
- Создать: `sample/tabs/build.gradle.kts`, `TabsRoute.kt`, `TabsScreens.kt`, `TabsShell.kt`, `TabPage.kt`, `NoteDialog.kt` — пример
- Создать: `sample/tabs/src/desktopTest/kotlin/io/github/nakulov/strata/sample/tabs/TabsScreensSpec.kt`, `TabsScreensSpecData.kt` — UI-тест

Новый код. Пути кода — `sample/tabs/src/commonMain/kotlin/io/github/nakulov/strata/sample/tabs/`.

- [x] 1. Тест. `TabsScreensSpecData.kt`:
```kotlin
package io.github.nakulov.strata.sample.tabs

const val FIRST_TAB_TEXT = "Первая"
const val SECOND_TAB_TEXT = "Вторая"
const val FIRST_ROOT_TEXT = "Первая · глубина 0"
const val FIRST_DEEPER_TEXT = "Первая · глубина 1"
const val SECOND_ROOT_TEXT = "Вторая · глубина 0"
const val INCREMENT_TEXT = "Плюс один"
const val COUNT_ONE_TEXT = "Счёт: 1"
const val DEEPER_TEXT = "Глубже"
const val OPEN_NOTE_TEXT = "Заметка"
const val NOTE_TEXT = "Заметка поверх вкладок"
const val CLOSE_NOTE_TEXT = "Закрыть"
```
`TabsScreensSpec.kt`:
```kotlin
package io.github.nakulov.strata.sample.tabs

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
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.mockk.mockk

@OptIn(ExperimentalTestApi::class)
class TabsScreensSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    // Мок без заглушек: предупреждение держателя роняет тест.
    val logger = mockk<StrataNavigationLogger>()
    val holder = testNavigationHolder(
        Screens(createTabsScreens()),
        TabsRoute.Container,
        logger,
    )

    given(name = "счёт в первой вкладке, переход во вторую и обратно") {
        `when` {
            runComposeUiTest {
                setContent { StrataNavHost(holder) }
                onNodeWithText(INCREMENT_TEXT).performClick()
                onNodeWithText(SECOND_TAB_TEXT).performClick()
                onNodeWithText(FIRST_TAB_TEXT).performClick()
                waitForIdle()
                then {
                    onNodeWithText(FIRST_ROOT_TEXT).assertExists()
                    onNodeWithText(COUNT_ONE_TEXT).assertExists()
                }
            }
        }
    }

    given(name = "переход вглубь и повторный тап по активной вкладке") {
        `when` {
            runComposeUiTest {
                setContent { StrataNavHost(holder) }
                onNodeWithText(DEEPER_TEXT).performClick()
                onNodeWithText(FIRST_TAB_TEXT).performClick()
                waitForIdle()
                then {
                    onNodeWithText(FIRST_ROOT_TEXT).assertExists()
                    onNodeWithText(FIRST_DEEPER_TEXT).assertDoesNotExist()
                }
            }
        }
    }

    given(name = "«назад» на корне нестартовой вкладки") {
        `when` {
            runComposeUiTest {
                setContent { StrataNavHost(holder) }
                onNodeWithText(SECOND_TAB_TEXT).performClick()
                runOnIdle { holder.back() }
                waitForIdle()
                then {
                    onNodeWithText(FIRST_ROOT_TEXT).assertExists()
                    onNodeWithText(SECOND_ROOT_TEXT).assertDoesNotExist()
                }
            }
        }
    }

    given(name = "заметка из вкладки") {
        `when` {
            runComposeUiTest {
                setContent { StrataNavHost(holder) }
                onNodeWithText(OPEN_NOTE_TEXT).performClick()
                waitForIdle()
                then {
                    onNodeWithText(NOTE_TEXT).assertExists()
                    onNodeWithText(SECOND_TAB_TEXT).assertExists()
                }
            }
        }
    }

    given(name = "заметка закрыта") {
        `when` {
            runComposeUiTest {
                setContent { StrataNavHost(holder) }
                onNodeWithText(OPEN_NOTE_TEXT).performClick()
                onNodeWithText(CLOSE_NOTE_TEXT).performClick()
                waitForIdle()
                then {
                    onNodeWithText(NOTE_TEXT).assertDoesNotExist()
                    onNodeWithText(FIRST_ROOT_TEXT).assertExists()
                }
            }
        }
    }
})
```
- [x] 2. Минимальный код. `settings.gradle.kts` — после строки 72:
```kotlin
include(":sample:tabs")
```
`sample/tabs/build.gradle.kts`:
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
            implementation(libs.compose.foundation)
        }
        // UI-тесты Compose — только на десктопе: Android host-тестам нужен Robolectric.
        getByName(/* name = */ "desktopTest").dependencies {
            implementation(projects.strataNavigationTest)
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
`TabsRoute.kt`:
```kotlin
package io.github.nakulov.strata.sample.tabs

import io.github.nakulov.strata.navigation.Route
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// Без @Serializable у родителя: Screens сохраняет маршруты полиморфно по классам экранов. Имена — с префиксом
// модуля: Screens приложения держит маршруты всех примеров.
sealed interface TabsRoute : Route {

    @Serializable
    @SerialName("tabs")
    data object Container : TabsRoute

    @Serializable
    @SerialName("tabs_page")
    data class Page(
        @SerialName("title")
        val title: String,
        @SerialName("depth")
        val depth: Int,
    ) : TabsRoute

    @Serializable
    @SerialName("tabs_note")
    data object Note : TabsRoute
}
```
`TabsScreens.kt`:
```kotlin
package io.github.nakulov.strata.sample.tabs

import io.github.nakulov.strata.navigation.screen.DialogPresentation
import io.github.nakulov.strata.navigation.screen.ScreenFactory
import io.github.nakulov.strata.navigation.screen.container
import io.github.nakulov.strata.navigation.screen.screen

private const val FIRST_TAB = "Первая"
private const val SECOND_TAB = "Вторая"
private const val ROOT_DEPTH = 0

/**
 * Экраны примера «вкладки» для `Screens` приложения; пример открывается маршрутом [TabsRoute.Container]: две вкладки
 * со своими стеками, панель вкладок и диалог из вкладки.
 */
fun createTabsScreens(): Set<ScreenFactory<*>> {
    return setOf(
        createContainer(),
        screen<TabsRoute.Page> { route -> TabPage(route) },
        screen<TabsRoute.Note>(presentation = DialogPresentation()) { _ -> NoteDialog() },
    )
}

private fun createContainer(): ScreenFactory<TabsRoute.Container> {
    return container<TabsRoute.Container>(
        tabsFunction = { _ ->
            listOf(
                TabsRoute.Page(title = FIRST_TAB, depth = ROOT_DEPTH),
                TabsRoute.Page(title = SECOND_TAB, depth = ROOT_DEPTH),
            )
        },
    ) { _, scope -> TabsShell(scope) }
}
```
`TabsShell.kt`:
```kotlin
package io.github.nakulov.strata.sample.tabs

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import io.github.nakulov.strata.navigation.Route
import io.github.nakulov.strata.navigation.command.NavigationCommand
import io.github.nakulov.strata.navigation.host.LocalNavigator
import io.github.nakulov.strata.navigation.host.containerPanel
import io.github.nakulov.strata.navigation.screen.ContainerScope

private const val TAB_PADDING = 16
private val PANEL_COLOR = Color.LightGray
private val ACTIVE_TAB_COLOR = Color.White

// Оболочка без логики — простой composable: вкладки и активная — из дерева (scope), выбор вкладки — Navigator
// записи-контейнера; повторный тап по активной снимает её стек. Панель помечена containerPanel — стоит на месте.
@Composable
internal fun TabsShell(scope: ContainerScope) {
    val navigator = LocalNavigator.current
    Column(modifier = Modifier.fillMaxSize()) {
        Box(modifier = Modifier.weight(weight = 1f)) {
            scope.Content()
        }
        Row(
            modifier = Modifier.containerPanel(scope)
                .fillMaxWidth()
                .background(PANEL_COLOR),
        ) {
            scope.tabs
                .forEach { tab ->
                    val tabColor = if (tab == scope.activeTab) ACTIVE_TAB_COLOR else PANEL_COLOR
                    BasicText(
                        text = getTabTitle(tab),
                        modifier = Modifier.background(tabColor)
                            .clickable { navigator.execute(NavigationCommand.SelectTab(tab = tab)) }
                            .padding(all = TAB_PADDING.dp),
                    )
                }
        }
    }
}

private fun getTabTitle(tab: Route): String {
    return if (tab is TabsRoute.Page) tab.title else ""
}
```
`TabPage.kt`:
```kotlin
package io.github.nakulov.strata.sample.tabs

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import io.github.nakulov.strata.navigation.command.NavigationCommand
import io.github.nakulov.strata.navigation.host.LocalNavigator

private const val SCREEN_PADDING = 16
private const val DEPTH_SEPARATOR = " · глубина "
private const val COUNT_PREFIX = "Счёт: "
private const val INCREMENT = "Плюс один"
private const val DEEPER = "Глубже"
private const val OPEN_NOTE = "Заметка"

// Страница вкладки: счёт — в rememberSaveable, фоновая вкладка возвращается с ним; «Глубже» кладёт страницу в стек
// вкладки, «Заметка» открывает диалог поверх оболочки.
@Composable
internal fun TabPage(route: TabsRoute.Page) {
    val navigator = LocalNavigator.current
    var count by rememberSaveable { mutableIntStateOf(value = 0) }
    Column(
        modifier = Modifier.fillMaxSize()
            .background(Color.White)
            .padding(all = SCREEN_PADDING.dp),
    ) {
        BasicText(text = route.title + DEPTH_SEPARATOR + route.depth)
        BasicText(text = COUNT_PREFIX + count)
        BasicText(text = INCREMENT, modifier = Modifier.clickable { count++ })
        BasicText(
            text = DEEPER,
            modifier = Modifier.clickable {
                navigator.execute(NavigationCommand.Push(route = route.copy(depth = route.depth + 1)))
            },
        )
        BasicText(
            text = OPEN_NOTE,
            modifier = Modifier.clickable { navigator.execute(NavigationCommand.Push(route = TabsRoute.Note)) },
        )
    }
}
```
`NoteDialog.kt`:
```kotlin
package io.github.nakulov.strata.sample.tabs

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import io.github.nakulov.strata.navigation.command.NavigationCommand
import io.github.nakulov.strata.navigation.host.LocalNavigator

private const val DIALOG_PADDING = 16
private const val NOTE = "Заметка поверх вкладок"
private const val CLOSE = "Закрыть"

// Диалог из вкладки: хост рисует его поверх оболочки, панель вкладок под ним.
@Composable
internal fun NoteDialog() {
    val navigator = LocalNavigator.current
    Column(
        modifier = Modifier.background(Color.White)
            .padding(all = DIALOG_PADDING.dp),
    ) {
        BasicText(text = NOTE)
        BasicText(text = CLOSE, modifier = Modifier.clickable { navigator.execute(NavigationCommand.Pop()) })
    }
}
```
- [x] 3. Запустить `./gradlew :sample:tabs:desktopTest --tests '*TabsScreensSpec*'` — `BUILD SUCCESSFUL`.
- [x] 4. Запустить `./gradlew :sample:tabs:check` — `BUILD SUCCESSFUL`. Падает `koverVerify` с `lines covered percentage is <N>` — `coverageMinBound = <N>` с округлением вниз, прогон снова.
- [x] 5. Коммит — тест и код вместе: «Пример «вкладки»».

### Приёмка
- [x] Запустить `./gradlew check` — `BUILD SUCCESSFUL`
- [x] Что даёт этот PR — пример «вкладки» собирается на Android и десктопе, UI-тест зелёный
- [x] Крайние случаи обработаны: повторный тап, «назад» с нестартовой вкладки, закрытие диалога
- [x] Запустить `./gradlew check -Pstrata.useArtifacts` после `./gradlew publishToMavenLocal` — `BUILD SUCCESSFUL`

## PR 3: общая фича мастера
**Объём:** `settings.gradle.kts`, `sample/wizard/` — 8 файлов кода и сборки, 1 тест; ≈ 10 файлов

### Задача 4: модуль `:sample:wizard` с общей фичей
- Изменить: `settings.gradle.kts` — модуль
- Создать: `sample/wizard/build.gradle.kts`, `WizardRoute.kt`, `WizardAction.kt`, `WizardState.kt`, `WizardNavigation.kt`, `WizardActor.kt`, `WizardFeature.kt`, `WizardSaver.kt`
- Создать: `sample/wizard/src/desktopTest/kotlin/io/github/nakulov/strata/sample/wizard/WizardFeatureSpec.kt` — тест фичи

Новый код. Пути кода — `sample/wizard/src/commonMain/kotlin/io/github/nakulov/strata/sample/wizard/`.

- [x] 1. Тест `WizardFeatureSpec.kt`:
```kotlin
package io.github.nakulov.strata.sample.wizard

import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.strata.core.accept
import io.github.nakulov.strata.core.test.test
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
class WizardFeatureSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    val newsConsumer = mockk<(List<WizardNavigation>) -> Unit> {
        justRun { this@mockk(any()) }
    }
    val feature = WizardFeature()

    given(name = "шаг отметил") {
        `when` {
            runTest {
                feature.test(this) { news ->
                    accept(WizardAction.Mark)
                    advanceUntilIdle()
                    newsConsumer(news)
                }
            }
            then {
                verifySequence { newsConsumer(emptyList()) }
                feature.state
                    .value shouldBe WizardState(marks = 1)
            }
        }
    }

    given(name = "шаг открыл следующий") {
        `when` {
            runTest {
                feature.test(this) { news ->
                    accept(WizardAction.Open(step = WizardRoute.Second))
                    advanceUntilIdle()
                    newsConsumer(news)
                }
            }
            then {
                verifySequence { newsConsumer(listOf(WizardNavigation.OpenStep(step = WizardRoute.Second))) }
            }
        }
    }

    given(name = "шаг отметил и завершил мастер") {
        `when` {
            runTest {
                feature.test(this) { news ->
                    accept(WizardAction.Mark)
                    accept(WizardAction.Finish)
                    advanceUntilIdle()
                    newsConsumer(news)
                }
            }
            then {
                verifySequence { newsConsumer(listOf(WizardNavigation.Finished(marks = 1))) }
            }
        }
    }
})
```
- [x] 2. Минимальный код. `settings.gradle.kts` — после `include(":sample:tabs")`:
```kotlin
include(":sample:wizard")
```
`sample/wizard/build.gradle.kts`:
```kotlin
plugins {
    alias(libs.plugins.strata.sample.library)
    alias(libs.plugins.strata.serialization)
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            // ScreenFactory, Route и NavigationResult — в API модуля: приложение кладёт фабрики в свой Screens.
            api(projects.strataNavigation)
            implementation(projects.strataCore)
            implementation(projects.strataScreen)
        }
        getByName(/* name = */ "desktopTest").dependencies {
            implementation(projects.strataCoreTest)
            implementation(libs.kotlinx.coroutines.test)
        }
    }
}

// Порог — замер (KT-TEST-7): поднимается каждым блоком, не снижается.
standards {
    coverageMinBound = 100
}
```
`WizardRoute.kt`:
```kotlin
package io.github.nakulov.strata.sample.wizard

import io.github.nakulov.strata.navigation.Route
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// Без @Serializable у родителя: Screens сохраняет маршруты полиморфно по классам экранов. Имена — с префиксом
// модуля: Screens приложения держит маршруты всех примеров.
sealed interface WizardRoute : Route {

    @Serializable
    @SerialName("wizard")
    data object Container : WizardRoute

    @Serializable
    @SerialName("wizard_first")
    data object First : WizardRoute

    @Serializable
    @SerialName("wizard_second")
    data object Second : WizardRoute

    @Serializable
    @SerialName("wizard_third")
    data object Third : WizardRoute
}
```
`WizardAction.kt`:
```kotlin
package io.github.nakulov.strata.sample.wizard

import io.github.nakulov.strata.core.action.Action
import io.github.nakulov.strata.core.action.Wish

internal sealed interface WizardAction : Action {

    data object Mark : WizardAction, Wish

    data class Open(
        val step: WizardRoute,
    ) : WizardAction,
        Wish

    data object Finish : WizardAction, Wish
}
```
`WizardState.kt`:
```kotlin
package io.github.nakulov.strata.sample.wizard

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// Состояние — и сохраняемая модель: в нём только счёт отметок, переводить нечего.
@Serializable
internal data class WizardState(
    @SerialName("marks")
    val marks: Int,
)
```
`WizardNavigation.kt`:
```kotlin
package io.github.nakulov.strata.sample.wizard

import io.github.nakulov.strata.screen.news.NavigationNews

internal sealed interface WizardNavigation : NavigationNews {

    data class OpenStep(
        val step: WizardRoute,
    ) : WizardNavigation

    data class Finished(
        val marks: Int,
    ) : WizardNavigation
}
```
`WizardActor.kt`:
```kotlin
package io.github.nakulov.strata.sample.wizard

import io.github.nakulov.strata.core.actor.Actor
import io.github.nakulov.strata.core.actor.Strategy
import kotlinx.coroutines.flow.flowOf

// Пример без загрузки: Effect — само действие.
internal class WizardActor : Actor<WizardAction, WizardState, WizardAction>() {

    init {
        on<WizardAction.Mark>(
            strategy = Strategy.Sequential,
            errorFunction = { _ -> null },
        ) { action, _ -> flowOf(action) }
        on<WizardAction.Open>(
            strategy = Strategy.Sequential,
            errorFunction = { _ -> null },
        ) { action, _ -> flowOf(action) }
        on<WizardAction.Finish>(
            strategy = Strategy.Sequential,
            errorFunction = { _ -> null },
        ) { action, _ -> flowOf(action) }
    }
}
```
`WizardFeature.kt`:
```kotlin
package io.github.nakulov.strata.sample.wizard

import io.github.nakulov.strata.core.Feature
import io.github.nakulov.strata.core.processor.Reaction

// Общая фича шагов мастера: живёт во ViewModel оболочки, шаги видят её как FeatureHandle; переход и завершение —
// News в Router оболочки.
internal class WizardFeature :
    Feature<WizardAction, WizardState, WizardAction, WizardNavigation>(
        initialState = WizardState(marks = 0),
        actor = WizardActor(),
        reducer = { state, effect ->
            when (effect) {
                is WizardAction.Mark -> state.copy(marks = state.marks + 1)
                is WizardAction.Open -> state
                is WizardAction.Finish -> state
            }
        },
        postProcessor = { state, effect ->
            when (effect) {
                is WizardAction.Open -> listOf(Reaction.Out(news = WizardNavigation.OpenStep(step = effect.step)))
                is WizardAction.Finish -> listOf(Reaction.Out(news = WizardNavigation.Finished(marks = state.marks)))
                is WizardAction.Mark -> emptyList()
            }
        },
        saver = WizardSaver(),
    )
```
`WizardSaver.kt`:
```kotlin
package io.github.nakulov.strata.sample.wizard

import io.github.nakulov.strata.core.saving.Saver
import kotlinx.serialization.serializer

// Состояние сохраняется как есть: после убийства процесса шаг мастера видит прежний счёт.
internal class WizardSaver : Saver<WizardState, WizardState>(serializer<WizardState>()) {

    override fun save(state: WizardState): WizardState {
        return state
    }

    override fun restore(initial: WizardState, saved: WizardState): WizardState {
        return saved
    }
}
```
- [x] 3. Запустить `./gradlew :sample:wizard:desktopTest --tests '*WizardFeatureSpec*'` — `BUILD SUCCESSFUL`.
- [x] 4. Запустить `./gradlew :sample:wizard:check` — `BUILD SUCCESSFUL`. Падает `koverVerify` с `lines covered percentage is <N>` — `coverageMinBound = <N>` с округлением вниз, прогон снова.
- [x] 5. Коммит — тест и код вместе: «Общая фича мастера».

### Приёмка
- [x] Запустить `./gradlew check` — `BUILD SUCCESSFUL`
- [x] Что даёт этот PR — общая фича отмечает, переводит к шагу и завершает мастер
- [x] Крайние случаи обработаны: завершение отдаёт накопленный счёт

## PR 4: ViewModel мастера ведёт шаги
**Объём:** `sample/wizard/` — сборка, 3 файла кода, 1 тест; ≈ 5 файлов

### Задача 5: ViewModel и Router оболочки
- Изменить: `sample/wizard/build.gradle.kts` — тестовые зависимости `strata-screen-test`, `strata-navigation-test`
- Создать: `WizardResult.kt`, `WizardViewModel.kt`, `WizardRouter.kt`
- Создать: `sample/wizard/src/desktopTest/kotlin/io/github/nakulov/strata/sample/wizard/WizardViewModelSpec.kt` — сценарий ViewModel с Router

Новый код.

- [x] 1. Тест `WizardViewModelSpec.kt`:
```kotlin
package io.github.nakulov.strata.sample.wizard

import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.strata.core.accept
import io.github.nakulov.strata.navigation.command.NavigationCommand
import io.github.nakulov.strata.navigation.test.RecordingNavigator
import io.github.nakulov.strata.screen.log.StrataScreenLogger
import io.github.nakulov.strata.screen.test.runScreenTest
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.kotest.matchers.shouldBe
import io.mockk.mockk

class WizardViewModelSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    // Мок без заглушек: предупреждение экрана роняет тест.
    val logger = mockk<StrataScreenLogger>()
    val navigator = RecordingNavigator()
    val router = WizardRouter(navigator, logger)

    given(name = "шаг отметил и открыл следующий") {
        `when` {
            val snapshot = runScreenTest(
                router = router,
                logger = logger,
                viewModelSupplier = { WizardViewModel(WizardFeature()) },
            ) {
                create()
                viewModel.handle
                    .accept(WizardAction.Mark)
                viewModel.handle
                    .accept(WizardAction.Open(step = WizardRoute.Second))
            }
            then {
                snapshot.viewState shouldBe WizardState(marks = 1)
                navigator.commands shouldBe listOf(
                    NavigationCommand.OnChild(command = NavigationCommand.Push(route = WizardRoute.Second)),
                )
            }
        }
    }

    given(name = "шаг отметил и завершил мастер") {
        `when` {
            runScreenTest(
                router = router,
                logger = logger,
                viewModelSupplier = { WizardViewModel(WizardFeature()) },
            ) {
                create()
                viewModel.handle
                    .accept(WizardAction.Mark)
                viewModel.handle
                    .accept(WizardAction.Finish)
            }
            then {
                navigator.commands shouldBe listOf(NavigationCommand.Pop(result = WizardResult(marks = 1)))
            }
        }
    }

    given(name = "убийство процесса после отметки") {
        `when` {
            val snapshot = runScreenTest(
                router = router,
                logger = logger,
                viewModelSupplier = { WizardViewModel(WizardFeature()) },
            ) {
                create()
                viewModel.handle
                    .accept(WizardAction.Mark)
                saveAndRecreate()
            }
            then {
                snapshot.viewState shouldBe WizardState(marks = 1)
            }
        }
    }
})
```
- [x] 2. Минимальный код. `sample/wizard/build.gradle.kts` — блок `desktopTest`:
```kotlin
        getByName(/* name = */ "desktopTest").dependencies {
            implementation(projects.strataCoreTest)
            implementation(projects.strataScreenTest)
            implementation(projects.strataNavigationTest)
            implementation(libs.kotlinx.coroutines.test)
        }
```
`WizardResult.kt`:
```kotlin
package io.github.nakulov.strata.sample.wizard

import io.github.nakulov.strata.navigation.NavigationResult
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** Результат мастера экрану под ним: сколько отметок сделали шаги. */
@Serializable
@SerialName("wizard_result")
data class WizardResult(
    @SerialName("marks")
    val marks: Int,
) : NavigationResult
```
`WizardViewModel.kt`:
```kotlin
package io.github.nakulov.strata.sample.wizard

import io.github.nakulov.strata.core.FeatureHandle
import io.github.nakulov.strata.screen.viewmodel.StrataViewModel
import io.github.nakulov.strata.screen.viewmodel.viewStateOf
import kotlinx.coroutines.flow.StateFlow

// ViewModel оболочки мастера в хранилище записи-контейнера: держит общую фичу, шаги берут её как FeatureHandle.
internal class WizardViewModel(
    private val feature: WizardFeature,
) : StrataViewModel<WizardState, Nothing, Unit, WizardRouter>(
    features = listOf(feature),
    eventClass = Nothing::class,
) {

    override val viewState: StateFlow<WizardState> = viewStateOf(feature) { state -> state }

    // Своих действий у оболочки нет: шаги работают с фичей через handle.
    override val actions: Unit
        get() = Unit

    val handle: FeatureHandle<WizardAction, WizardState>
        get() = feature
}
```
`WizardRouter.kt`:
```kotlin
package io.github.nakulov.strata.sample.wizard

import io.github.nakulov.strata.navigation.command.NavigationCommand
import io.github.nakulov.strata.navigation.holder.Navigator
import io.github.nakulov.strata.screen.log.StrataScreenLogger
import io.github.nakulov.strata.screen.news.Router

// Router оболочки: Navigator записи-контейнера кладёт шаг в стек мастера и снимает мастер с результатом.
internal class WizardRouter(
    private val navigator: Navigator,
    logger: StrataScreenLogger,
) : Router<WizardNavigation, Unit>(
    navigationClass = WizardNavigation::class,
    logger = logger,
) {

    override fun onNavigation(news: WizardNavigation) {
        when (news) {
            is WizardNavigation.OpenStep -> openStep(news.step)
            is WizardNavigation.Finished -> finish(news.marks)
        }
    }

    private fun openStep(step: WizardRoute) {
        navigator.execute(NavigationCommand.OnChild(command = NavigationCommand.Push(route = step)))
    }

    private fun finish(marks: Int) {
        navigator.execute(NavigationCommand.Pop(result = WizardResult(marks = marks)))
    }
}
```
- [x] 3. Запустить `./gradlew :sample:wizard:desktopTest --tests '*WizardViewModelSpec*'` — `BUILD SUCCESSFUL`.
- [x] 4. Запустить `./gradlew :sample:wizard:check` — `BUILD SUCCESSFUL`; порог — замер, как в задаче 4, только вверх.
- [x] 5. Коммит — тест и код вместе: «ViewModel и Router оболочки мастера».

### Приёмка
- [x] Запустить `./gradlew check` — `BUILD SUCCESSFUL`
- [x] Что даёт этот PR — ViewModel оболочки переводит News общей фичи в команды шага и завершения
- [x] Крайние случаи обработаны: счёт переживает убийство процесса

## PR 5: мастер на экране
**Объём:** `sample/wizard/` — сборка, 5 файлов кода, 4 файла теста; ≈ 10 файлов

### Задача 6: оболочка, шаги и фабрики мастера
- Изменить: `sample/wizard/build.gradle.kts` — Compose Foundation, UI-тесты
- Создать: `WizardShellView.kt`, `WizardShellScreen.kt`, `WizardShell.kt`, `WizardStep.kt`, `WizardScreens.kt`
- Создать: `sample/wizard/src/desktopTest/kotlin/io/github/nakulov/strata/sample/wizard/WizardScreensSpec.kt`, `WizardScreensSpecData.kt`, `HostTestRoute.kt`, `ResultTestScreen.kt`

Новый код.

- [x] 1. Тест. `HostTestRoute.kt`:
```kotlin
package io.github.nakulov.strata.sample.wizard

import io.github.nakulov.strata.navigation.Route
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// Маршрут экрана под мастером в UI-тесте: мастер отдаёт ему результат.
@Serializable
@SerialName("wizard_test_host")
internal data object HostTestRoute : Route
```
`ResultTestScreen.kt`:
```kotlin
package io.github.nakulov.strata.sample.wizard

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import io.github.nakulov.strata.navigation.NavigationResult
import io.github.nakulov.strata.navigation.command.NavigationCommand
import io.github.nakulov.strata.navigation.host.LocalNavigator
import io.github.nakulov.strata.navigation.host.LocalResultReceiver

private const val RESULT_PREFIX = "Результат: "

// Фикстура UI-теста: экран под мастером — открывает мастер и по клику показывает забранный результат. Надписи —
// константы спеки: тест жмёт их же.
@Composable
internal fun ResultTestScreen() {
    val navigator = LocalNavigator.current
    val receiver = LocalResultReceiver.current
    var result by remember { mutableStateOf<NavigationResult?>(value = null) }
    Column {
        BasicText(
            text = OPEN_WIZARD_TEXT,
            modifier = Modifier.clickable { navigator.execute(NavigationCommand.Push(route = WizardRoute.Container)) },
        )
        BasicText(text = TAKE_RESULT_TEXT, modifier = Modifier.clickable { result = receiver.takeResult() })
        BasicText(text = RESULT_PREFIX + result)
    }
}
```
`WizardScreensSpecData.kt`:
```kotlin
package io.github.nakulov.strata.sample.wizard

const val OPEN_WIZARD_TEXT = "Открыть мастер"
const val TAKE_RESULT_TEXT = "Забрать результат"
const val FIRST_MARK_TEXT = "Шаг 1 · отметить"
const val FIRST_NEXT_TEXT = "Шаг 1 · далее"
const val SECOND_MARK_TEXT = "Шаг 2 · отметить"
const val SECOND_NEXT_TEXT = "Шаг 2 · далее"
const val SECOND_MARKS_ONE_TEXT = "Шаг 2 · отметок: 1"
const val THIRD_MARKS_ONE_TEXT = "Шаг 3 · отметок: 1"
const val THIRD_FINISH_TEXT = "Шаг 3 · готово"
const val HEADER_MARKS_ONE_TEXT = "Мастер · отметок: 1"
const val RESULT_TEXT = "Результат: WizardResult(marks=1)"
```
`WizardScreensSpec.kt`:
```kotlin
package io.github.nakulov.strata.sample.wizard

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.runComposeUiTest
import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.strata.navigation.host.StrataNavHost
import io.github.nakulov.strata.navigation.log.StrataNavigationLogger
import io.github.nakulov.strata.navigation.screen.Screens
import io.github.nakulov.strata.navigation.screen.screen
import io.github.nakulov.strata.navigation.test.testNavigationHolder
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalTestApi::class, ExperimentalCoroutinesApi::class)
class WizardScreensSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    // Main нужен StrataView оболочки (события на Dispatchers.Main.immediate) и viewModelScope; на десктопе его нет —
    // подмена до теста, как в StrataScreenSpec.
    Dispatchers.setMain(UnconfinedTestDispatcher())
    afterSpec { Dispatchers.resetMain() }

    // Мок без заглушек: предупреждение держателя роняет тест.
    val logger = mockk<StrataNavigationLogger>()
    val holder = testNavigationHolder(
        Screens(createWizardScreens() + screen<HostTestRoute> { _ -> ResultTestScreen() }),
        HostTestRoute,
        logger,
    )

    given(name = "отметка на первом шаге, переход к третьему через шаг-диалог") {
        `when` {
            runComposeUiTest {
                setContent { StrataNavHost(holder) }
                onNodeWithText(OPEN_WIZARD_TEXT).performClick()
                onNodeWithText(FIRST_MARK_TEXT).performClick()
                onNodeWithText(FIRST_NEXT_TEXT).performClick()
                onNodeWithText(SECOND_NEXT_TEXT).performClick()
                waitForIdle()
                then {
                    onNodeWithText(THIRD_MARKS_ONE_TEXT).assertExists()
                    onNodeWithText(HEADER_MARKS_ONE_TEXT).assertExists()
                }
            }
        }
    }

    given(name = "отметка в шаге-диалоге") {
        `when` {
            runComposeUiTest {
                setContent { StrataNavHost(holder) }
                onNodeWithText(OPEN_WIZARD_TEXT).performClick()
                onNodeWithText(FIRST_NEXT_TEXT).performClick()
                onNodeWithText(SECOND_MARK_TEXT).performClick()
                waitForIdle()
                then {
                    onNodeWithText(SECOND_MARKS_ONE_TEXT).assertExists()
                    onNodeWithText(HEADER_MARKS_ONE_TEXT).assertExists()
                }
            }
        }
    }

    given(name = "мастер завершён, экран под ним забирает результат") {
        `when` {
            runComposeUiTest {
                setContent { StrataNavHost(holder) }
                onNodeWithText(OPEN_WIZARD_TEXT).performClick()
                onNodeWithText(FIRST_MARK_TEXT).performClick()
                onNodeWithText(FIRST_NEXT_TEXT).performClick()
                onNodeWithText(SECOND_NEXT_TEXT).performClick()
                onNodeWithText(THIRD_FINISH_TEXT).performClick()
                onNodeWithText(TAKE_RESULT_TEXT).performClick()
                waitForIdle()
                then {
                    onNodeWithText(RESULT_TEXT).assertExists()
                    onNodeWithText(HEADER_MARKS_ONE_TEXT).assertDoesNotExist()
                }
            }
        }
    }
})
```
- [x] 2. Минимальный код. `sample/wizard/build.gradle.kts` — в `commonMain` строка `implementation(libs.compose.foundation)`, блок `desktopTest`:
```kotlin
        // UI-тесты Compose — только на десктопе: Android host-тестам нужен Robolectric.
        getByName(/* name = */ "desktopTest").dependencies {
            implementation(projects.strataCoreTest)
            implementation(projects.strataScreenTest)
            implementation(projects.strataNavigationTest)
            implementation(libs.kotlinx.coroutines.test)
            implementation(libs.compose.ui.test)
            implementation(compose.desktop.currentOs)
        }
```
`WizardShellView.kt`:
```kotlin
package io.github.nakulov.strata.sample.wizard

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import io.github.nakulov.strata.screen.view.StrataView

private const val HEADER_PADDING = 16
private const val MARKS_PREFIX = "Мастер · отметок: "

// Заголовок мастера: счёт общей фичи — шаги меняют его, оболочка показывает.
internal class WizardShellView : StrataView<WizardState, Nothing, Unit>() {

    @Composable
    override fun Content(state: WizardState, actions: Unit) {
        BasicText(
            text = MARKS_PREFIX + state.marks,
            modifier = Modifier.fillMaxWidth()
                .background(Color.LightGray)
                .padding(all = HEADER_PADDING.dp),
        )
    }
}
```
`WizardShellScreen.kt`:
```kotlin
package io.github.nakulov.strata.sample.wizard

import io.github.nakulov.strata.navigation.holder.Navigator
import io.github.nakulov.strata.screen.host.StrataScreen
import io.github.nakulov.strata.screen.log.StrataScreenLogger
import io.github.nakulov.strata.screen.view.StrataView

// Экран оболочки мастера: создаёт WizardViewModel в хранилище записи-контейнера, Router ведёт шаги.
internal class WizardShellScreen :
    StrataScreen<WizardState, Nothing, Unit, WizardRouter, WizardViewModel>(
        viewModelClass = WizardViewModel::class,
    ) {

    override val view: StrataView<WizardState, Nothing, Unit> = WizardShellView()

    override fun createViewModel(): WizardViewModel {
        return WizardViewModel(WizardFeature())
    }

    override fun createRouter(navigator: Navigator, logger: StrataScreenLogger): WizardRouter {
        return WizardRouter(navigator, logger)
    }
}
```
`WizardShell.kt`:
```kotlin
package io.github.nakulov.strata.sample.wizard

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import io.github.nakulov.strata.navigation.host.containerPanel
import io.github.nakulov.strata.navigation.screen.ContainerScope

// Оболочка мастера: заголовок — экран оболочки, панель на месте при переходах шагов; под ним — шаг. Заголовок
// рисуется раньше шага: ViewModel оболочки создана до того, как шаг её достаёт.
@Composable
internal fun WizardShell(scope: ContainerScope) {
    val shellScreen = remember { WizardShellScreen() }
    Column(
        modifier = Modifier.fillMaxSize()
            .background(Color.White),
    ) {
        Box(modifier = Modifier.containerPanel(scope)) {
            shellScreen.Content()
        }
        Box(modifier = Modifier.weight(weight = 1f)) {
            scope.Content()
        }
    }
}
```
`WizardStep.kt`:
```kotlin
package io.github.nakulov.strata.sample.wizard

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.nakulov.strata.core.FeatureHandle
import io.github.nakulov.strata.core.accept
import io.github.nakulov.strata.screen.viewmodel.requireViewModel

private const val STEP_PADDING = 16
private const val MARKS_SEPARATOR = " · отметок: "
private const val MARK_SUFFIX = " · отметить"
private const val NEXT_SUFFIX = " · далее"
private const val FINISH_SUFFIX = " · готово"

// Шаг мастера: общую фичу берёт у ViewModel оболочки из parent как FeatureHandle, своей ViewModel нет.
// next — шаг после этого; null — шаг последний и завершает мастер.
// Тексты — с заголовком шага: шаг под диалогом остаётся на экране.
@Composable
internal fun WizardStep(
    title: String,
    next: WizardRoute?,
    parent: ViewModelStoreOwner,
) {
    val handle = remember(parent) {
        parent.requireViewModel<WizardViewModel>()
            .handle
    }
    val state by handle.state
        .collectAsStateWithLifecycle()
    val nextSuffix = if (next == null) FINISH_SUFFIX else NEXT_SUFFIX
    Column(
        modifier = Modifier.background(Color.White)
            .padding(all = STEP_PADDING.dp),
    ) {
        BasicText(text = title)
        BasicText(text = title + MARKS_SEPARATOR + state.marks)
        BasicText(text = title + MARK_SUFFIX, modifier = Modifier.clickable { handle.accept(WizardAction.Mark) })
        BasicText(text = title + nextSuffix, modifier = Modifier.clickable { goNext(handle, next) })
    }
}

private fun goNext(handle: FeatureHandle<WizardAction, WizardState>, next: WizardRoute?) {
    if (next == null) {
        handle.accept(WizardAction.Finish)
    } else {
        handle.accept(WizardAction.Open(step = next))
    }
}
```
`WizardScreens.kt`:
```kotlin
package io.github.nakulov.strata.sample.wizard

import io.github.nakulov.strata.navigation.screen.DialogPresentation
import io.github.nakulov.strata.navigation.screen.ResultType
import io.github.nakulov.strata.navigation.screen.ScreenFactory
import io.github.nakulov.strata.navigation.screen.container
import io.github.nakulov.strata.navigation.screen.screen

private const val FIRST_TITLE = "Шаг 1"
private const val SECOND_TITLE = "Шаг 2"
private const val THIRD_TITLE = "Шаг 3"

/**
 * Экраны примера «мастер» для `Screens` приложения; пример открывается маршрутом [WizardRoute.Container] и
 * закрывается результатом [WizardResult] экрану под ним: три шага на общей фиче, второй — диалог.
 */
fun createWizardScreens(): Set<ScreenFactory<*>> {
    return setOf(
        createContainer(),
        screen<WizardRoute.First> { _, parent ->
            WizardStep(
                title = FIRST_TITLE,
                next = WizardRoute.Second,
                parent = parent,
            )
        },
        screen<WizardRoute.Second>(presentation = DialogPresentation()) { _, parent ->
            WizardStep(
                title = SECOND_TITLE,
                next = WizardRoute.Third,
                parent = parent,
            )
        },
        screen<WizardRoute.Third> { _, parent ->
            WizardStep(
                title = THIRD_TITLE,
                next = null,
                parent = parent,
            )
        },
    )
}

private fun createContainer(): ScreenFactory<WizardRoute.Container> {
    return container<WizardRoute.Container>(
        tabsFunction = { _ -> listOf(WizardRoute.First) },
        result = ResultType.of<WizardResult>(),
    ) { _, scope -> WizardShell(scope) }
}
```
- [x] 3. Запустить `./gradlew :sample:wizard:desktopTest --tests '*WizardScreensSpec*'` — `BUILD SUCCESSFUL`.
- [x] 4. Запустить `./gradlew :sample:wizard:check` — `BUILD SUCCESSFUL`; порог — замер, как в задаче 4, только вверх.
- [x] 5. Коммит — тест и код вместе: «Мастер на экране: оболочка, шаги, фабрики».

### Приёмка
- [x] Запустить `./gradlew check` — `BUILD SUCCESSFUL`
- [x] Что даёт этот PR — пример «мастер» собирается на Android и десктопе, UI-тест зелёный
- [x] Крайние случаи обработаны: шаг-диалог видит ViewModel контейнера, завершение снимает мастер с результатом
- [x] Запустить `./gradlew check -Pstrata.useArtifacts` после `./gradlew publishToMavenLocal` — `BUILD SUCCESSFUL`

## PR 6: примеры на главном экране демо
**Объём:** `sample/app-desktop/` — 4 файла, `sample/app-android/` — 2 файла, `gradle/libs.versions.toml`; ≈ 7 файлов

### Задача 7: подключение к `app-desktop`
- Изменить: `sample/app-desktop/build.gradle.kts:6` — зависимости на примеры
- Изменить: `sample/app-desktop/src/main/kotlin/io/github/nakulov/strata/sample/app/desktop/navigation/DemoScreens.kt:20-35` — фабрики примеров и пункты главного экрана
- Изменить: `sample/app-desktop/src/test/kotlin/io/github/nakulov/strata/sample/app/desktop/DemoAppSpec.kt`, `DemoAppSpecData.kt` — пункты открывают примеры

Изменение поведения.

- [ ] 1. Падающий тест. `DemoAppSpecData.kt` — дописать:
```kotlin
const val OPEN_TABS_SAMPLE = "Пример: вкладки"
const val FIRST_TAB = "Первая"
const val OPEN_WIZARD_SAMPLE = "Пример: мастер"
const val FIRST_STEP = "Шаг 1"
```
`DemoAppSpec.kt` — после `given(name = "демо навигации")`:
```kotlin
    given(name = "пункт «Пример: вкладки»") {
        `when` {
            runComposeUiTest {
                setContent { DemoApp() }
                onNodeWithText(OPEN_TABS_SAMPLE).performClick()
                waitForIdle()
                then {
                    onNodeWithText(FIRST_TAB).assertExists()
                }
            }
        }
    }

    given(name = "пункт «Пример: мастер»") {
        `when` {
            runComposeUiTest {
                setContent { DemoApp() }
                onNodeWithText(OPEN_WIZARD_SAMPLE).performClick()
                waitForIdle()
                then {
                    onNodeWithText(FIRST_STEP).assertExists()
                }
            }
        }
    }
```
- [ ] 2. Запустить `./gradlew :sample:app-desktop:test --tests '*DemoAppSpec*'` — падает: `Failed to inject touch input. Reason: Expected exactly '1' node but could not find any node that satisfies: (Text + InputText + EditableText contains 'Пример: вкладки' …)`. Упал иначе (в том числе на компиляции) — разобраться до кода.
- [ ] 3. Минимальный код. `sample/app-desktop/build.gradle.kts` — в `dependencies` после `implementation(projects.strataNavigation)`:
```kotlin
    implementation(projects.sample.tabs)
    implementation(projects.sample.wizard)
```
`DemoScreens.kt` (десктоп) — импорты и константы:
```kotlin
import io.github.nakulov.strata.sample.tabs.TabsRoute
import io.github.nakulov.strata.sample.tabs.createTabsScreens
import io.github.nakulov.strata.sample.wizard.WizardRoute
import io.github.nakulov.strata.sample.wizard.createWizardScreens
```
```kotlin
private const val OPEN_TABS_SAMPLE = "Пример: вкладки"
private const val OPEN_WIZARD_SAMPLE = "Пример: мастер"
```
`createDemoScreens` и `createHomeScreen` заменить:
```kotlin
fun createDemoScreens(): Screens {
    // Тип — явно: фабрики демо и примеров — одно множество ScreenFactory<*>.
    val demoScreens: Set<ScreenFactory<*>> = setOf(
        createHomeScreen(),
        createItemScreen(),
        createPickerScreen(),
    )
    return Screens(demoScreens + createTabsScreens() + createWizardScreens())
}

private fun createHomeScreen(): ScreenFactory<DemoRoute.Home> {
    return screen<DemoRoute.Home> { _ ->
        DemoScreen(
            title = HOME_TITLE,
            actions = mapOf(
                OPEN_ITEM + ITEM_ID to NavigationCommand.Push(route = DemoRoute.Item(id = ITEM_ID)),
                OPEN_PICKER to NavigationCommand.Push(route = DemoRoute.Picker),
                OPEN_TABS_SAMPLE to NavigationCommand.Push(route = TabsRoute.Container),
                OPEN_WIZARD_SAMPLE to NavigationCommand.Push(route = WizardRoute.Container),
            ),
        )
    }
}
```
- [ ] 4. Запустить `./gradlew :sample:app-desktop:test --tests '*DemoAppSpec*'` — `BUILD SUCCESSFUL`.
- [ ] 5. Запустить `./gradlew :sample:app-desktop:check` — `BUILD SUCCESSFUL` (порог 100 держится).
- [ ] 6. Коммит — тест и код вместе: «Примеры на главном экране десктопа».

### Задача 8: подключение к `app-android`
- Изменить: `sample/app-android/build.gradle.kts:9` — зависимости на примеры
- Изменить: `sample/app-android/src/main/kotlin/io/github/nakulov/strata/sample/app/android/navigation/DemoScreens.kt:24-46` — фабрики примеров и пункты главного экрана

Тест: не применим — у `app-android` нет тестов, Compose UI на Android проверяется вручную («После завершения»); поведение пунктов проверяет `DemoAppSpec` десктопа (задача 7).

- [ ] 1. `sample/app-android/build.gradle.kts` — в `dependencies` после `implementation(projects.strataScreen)`:
```kotlin
    implementation(projects.sample.tabs)
    implementation(projects.sample.wizard)
```
- [ ] 2. `DemoScreens.kt` (Android) — импорты и константы, как в задаче 7; `createDemoScreens` и `createHomeScreen` заменить:
```kotlin
fun createDemoScreens(): Screens {
    // Тип — явно: фабрики демо и примеров — одно множество ScreenFactory<*>.
    val demoScreens: Set<ScreenFactory<*>> = setOf(
        createHomeScreen(),
        createItemScreen(),
        createPickerScreen(),
        createCounterScreen(),
    )
    return Screens(demoScreens + createTabsScreens() + createWizardScreens())
}

private fun createHomeScreen(): ScreenFactory<DemoRoute.Home> {
    return screen<DemoRoute.Home> { _ ->
        DemoScreen(
            title = HOME_TITLE,
            actions = mapOf(
                OPEN_ITEM + ITEM_ID to NavigationCommand.Push(route = DemoRoute.Item(id = ITEM_ID)),
                OPEN_PICKER to NavigationCommand.Push(route = DemoRoute.Picker),
                OPEN_COUNTER to NavigationCommand.Push(route = DemoRoute.Counter),
                OPEN_TABS_SAMPLE to NavigationCommand.Push(route = TabsRoute.Container),
                OPEN_WIZARD_SAMPLE to NavigationCommand.Push(route = WizardRoute.Container),
            ),
        )
    }
}
```
- [ ] 3. Запустить `./gradlew :sample:app-android:check` — `BUILD SUCCESSFUL`.
- [ ] 4. Коммит — «Примеры на главном экране Android».

### Задача 9: стандарты 1.4.0
- Изменить: `gradle/libs.versions.toml:9` — версия `standards`
- Изменить: `gradle/libs.versions.toml:16-17` — версия `detekt` и комментарий сверки

Тест: не применим — меняется только версия сборки; проверяет `./gradlew check`.

- [ ] 1. `gradle/libs.versions.toml` — `standards = "1.4.0"`; в комментарии над `detekt` — `conventions:1.4.0`.
- [ ] 2. Сверить `detekt`: версия `dev.detekt:detekt-gradle-plugin` в выводе `./gradlew -p build-logic dependencies --configuration runtimeClasspath`. Отличается от `detekt` в `libs.versions.toml` — поставить её.
- [ ] 3. Запустить `./gradlew check` — `BUILD SUCCESSFUL`. Упал на новых правилах стандартов — исправить код по правилу, в бейзлайн не добавлять.
- [ ] 4. Коммит — «Стандарты 1.4.0».

### Приёмка
- [ ] Запустить `./gradlew check` — `BUILD SUCCESSFUL`
- [ ] Что даёт этот PR — оба приложения открывают примеры с главного экрана
- [ ] Крайние случаи обработаны: `@SerialName` маршрутов примеров не совпадают с маршрутами демо (`Screens` создаётся без ошибки — `DemoAppSpec`)
- [ ] Последний блок: критерии цели из «Обзора» — по пунктам
- [ ] Запустить `./gradlew check -Pstrata.useArtifacts` после `./gradlew publishToMavenLocal` — `BUILD SUCCESSFUL`

## Открыто
- Нет.

## После завершения
- Ручная проверка, Android и десктоп: «Пример: вкладки» → смена вкладки, «Глубже», «назад» (жест на Android) — панель вкладок не двигается, анимируется только страница.
- Android: predictive back внутри вкладки после «Глубже» — предпросмотр предыдущей страницы вкладки.
- Android: поворот и убийство процесса (`adb shell am kill` в фоне) на «вкладках» — вкладки, их стеки и счёт восстанавливаются; на шаге 3 «мастера» — шаг и «Мастер · отметок» восстанавливаются.
- «Пример: мастер» → три шага → «Шаг 3 · готово» → «Забрать результат» на главном — `Результат: WizardResult(marks=…)`.
