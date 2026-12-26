# Вкладки и мастер собирает Dagger

**Цель:** контейнер и экран с данными контейнера объявляются для Dagger одним объявлением, без своего класса, и магазин `sample/dagger` работает на них.
**Архитектура:** стеки контейнера описывает класс `ContainerStacks`, который создаёт граф приложения. Процессор KSP читает новые формы объявлений в прежнюю модель экрана, меняется только созданная фабрика. Шаги мастера берут общую фичу у ViewModel ближайшего контейнера через `paramsFunction`.
**Стек:** Kotlin Multiplatform (Android, desktop), Compose, Dagger, KSP, KotlinPoet, Kotest, kctfork

---

## Ограничения
- Не трогать: `strata-navigation`, `strata-core` и весь `strata-screen`, кроме `RequireViewModel.kt` с его тестом, — API ядра уже изменено в #340
- Не трогать: `strata-dagger-gradle`, `ScreenParts`, `RouterFactory`, `@ScreenScope` — решение груминга: контейнеру хватает их как есть
- Не создавать новых библиотечных модулей; новые модули — только в `sample/dagger` и в проекте пользователя `strata-dagger-gradle-test/project`
- Отступление: `KT-DOC-7` — `@Suppress("AbstractClassCanBeConcreteClass")` на `InjectedContainerScreen`: класс намеренно абстрактный, хотя абстрактных членов у него нет, — это база для контейнеров со своим кодом, как `InjectedScreen` для экранов — согласовано: в плане, 2026-12-26
- Отступление: `STRATA-SCREEN-4` — маршруты шагов `DeliveryRoute` и `ReviewRoute` лежат в `main/router` контейнера, а не в папках шагов: шаги открывает контейнер, а зависеть от шагов ему запрещает `STRATA-SCREEN-8` — согласовано: в плане, 2026-12-26

## Обзор
- Что реализуется: `createContainerEntry`, `createCustomContainerEntry`, `createNestedScreenEntry`, `createCustomNestedScreenEntry`; ошибки сборки для них; магазин с разделами и оформлением заказа
- Какую проблему решает, что даёт: вкладки и мастер больше не собирают руками — хватает одного объявления, как у обычного экрана
- Как встраивается: новые формы читаются в ту же модель `ScreenEntryModel`; компоненты Dagger, указатели, проверка повтора маршрута и сборка приложения не меняются
- Критерии цели:
  - контейнер и экран с данными контейнера объявляются для Dagger одним объявлением, без своего класса
  - `./gradlew build` проходит
  - на Android и desktop работают два стека и оформление заказа

## Контекст
- Задействованные файлы: `strata-dagger/src/commonMain/kotlin/io/github/nakulov/strata/dagger/entry/` — формы объявлений; `strata-dagger/src/commonMain/kotlin/io/github/nakulov/strata/dagger/screen/InjectedScreen.kt:56` — образец базового класса; `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/` — процессор; `strata-screen/src/commonMain/kotlin/io/github/nakulov/strata/screen/viewmodel/RequireViewModel.kt` — поиск ViewModel контейнера; `sample/tabs`, `sample/wizard` — те же экраны без Dagger
- Паттерны: пара форм «короткая и со своим классом», как `createScreenEntry` и `createCustomScreenEntry`; контракты экранов через `@ContractEntry`; модуль экрана по `STRATA-SCREEN`
- Зависимости: #340 влита в `dev` (коммит 8ba1b3d2), от неё идёт ветка плана
- Проверка кода плана: весь код написан и проверен во временной копии `dev`. Проверки изменённых модулей прошли на каждом блоке, полный `./gradlew build` — на последнем; причины падений в блоках 2, 6, 7, 12 и 19 взяты из прогона новых тестов на коде до блока. Не проверялись: сборка на опубликованных артефактах и ручные сценарии на Android

## Структура файлов
Карта пакетов `strata-dagger` (`io.github.nakulov.strata.dagger`):
- `container` — контейнер, который собирает Dagger
- Источник структуры: `COM-PKG` — в документации проекта структуры нет

Карта пакетов `sample/dagger/home` (`…sample.dagger.home`):
- корень — объявление экрана для Dagger
- `main.router` — маршрут, разделы и переходы главного экрана
- `main.feature.home` — выбор раздела
- `main.viewmodel` — связь фичи с View
- `main.view` — показ панели разделов
- Источник структуры: `STRATA-SCREEN` — в документации проекта структуры нет

Карта пакетов `sample/dagger/checkout` (`…sample.dagger.checkout`):
- корень — объявления экранов и контракт для Dagger
- `main` — контейнер оформления: `router` (вместе с маршрутами шагов), `feature.checkout`, `viewmodel`, `view`
- `delivery` — шаг выбора доставки
- `review` — шаг проверки заказа
- Источник структуры: `STRATA-SCREEN` — в документации проекта структуры нет

Карта пакетов `sample/dagger/catalog-api`, `sample/dagger/checkout-api`:
- `api` — контракт экрана для других модулей
- `api.model` — вход и результат контракта
- Источник структуры: `COM-PKG` — в документации проекта структуры нет

Карта пакетов проекта пользователя, модули `home` и `search-api`:
- `user.home` — объявление контейнера, `user.home.main` — его экран
- `user.search.api` — контракт поиска
- Источник структуры: `STRATA-SCREEN`, как у соседних модулей `history` и `search`

Строки «Изменить» указывают место первой правки в файле до этого PR.

PR 1 — Контейнер собирается из частей Dagger:
- Создать: `strata-dagger/src/commonMain/kotlin/io/github/nakulov/strata/dagger/container/ContainerStacks.kt` — первые экраны стеков по маршруту контейнера; вход: `createStartRoutes(route: R): List<Route>`
- Создать: `strata-dagger/src/commonMain/kotlin/io/github/nakulov/strata/dagger/container/InjectedContainerScreen.kt` — базовый класс контейнера, который создаёт Dagger; вход: `ScreenParts`
- Создать: `strata-dagger/src/commonMain/kotlin/io/github/nakulov/strata/dagger/container/CreatePlainContainerScreen.kt` — контейнер без своего класса для созданного кода; вход: `createPlainContainerScreen(viewModelClass, parts)`
- Создать: `strata-dagger/src/desktopTest/kotlin/io/github/nakulov/strata/dagger/container/CreatePlainContainerScreenSpec.kt` — `view`, `createViewModel`, `createRouter` берутся из `ScreenParts`
- Создать: `strata-dagger/src/desktopTest/kotlin/io/github/nakulov/strata/dagger/fixture/SearchContainerView.kt` — View контейнера для тестов модуля
- Изменить: `strata-dagger/api/android/strata-dagger.api` — дамп публичного API для Android, порождает команда
- Изменить: `strata-dagger/api/desktop/strata-dagger.api` — дамп публичного API для desktop, порождает команда

PR 2 — Контейнер объявляется через `createContainerEntry`:
- Изменить: `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/code/EntryNames.kt:18` — имя параметра `stacks` в созданном модуле
- Создать: `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/code/FactoryCode.kt` — код фабрики экрана: регистрация в навигации
- Изменить: `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/code/ModuleCode.kt:4` — модуль Dagger экрана: фабрика вынесена, стеки приходят параметром
- Изменить: `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/code/StrataNames.kt:7` — имена `container` и `createPlainContainerScreen`
- Создать: `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/entry/ContainerContentReader.kt` — чтение класса стеков из объявления контейнера
- Изменить: `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/entry/ContentReading.kt:6` — вид экрана в результате чтения
- Изменить: `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/entry/PartsContentReader.kt:8` — базовый класс View параметром
- Изменить: `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/entry/ScreenEntryModel.kt:14` — вид экрана в модели
- Изменить: `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/entry/ScreenEntryReader.kt:19` — выбор чтения по форме объявления: добавлен контейнер
- Создать: `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/entry/ScreenKind.kt` — вид экрана для навигации
- Изменить: `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/entry/ScreenTypesReader.kt:11` — состояние и действия View контейнера: область перед ними пропускается
- Изменить: `strata-dagger-ksp/src/test/kotlin/io/github/nakulov/strata/dagger/ksp/ScreenEntryProcessorSpecData.kt:529` — новый текст ошибки о месте `@ScreenEntry`
- Создать: `strata-dagger-ksp/src/test/kotlin/io/github/nakulov/strata/dagger/ksp/entry/ContainerContentReaderSpec.kt` — созданный код контейнера
- Создать: `strata-dagger-ksp/src/test/kotlin/io/github/nakulov/strata/dagger/ksp/entry/ContainerContentReaderSpecData.kt` — исходники и ожидаемый код контейнеров
- Изменить: `strata-dagger/api/android/strata-dagger.api` — дамп публичного API для Android, порождает команда
- Изменить: `strata-dagger/api/desktop/strata-dagger.api` — дамп публичного API для desktop, порождает команда
- Создать: `strata-dagger/src/commonMain/kotlin/io/github/nakulov/strata/dagger/entry/ContainerDeclaration.kt` — значение объявления контейнера
- Создать: `strata-dagger/src/commonMain/kotlin/io/github/nakulov/strata/dagger/entry/CreateContainerEntry.kt` — функции `createContainerEntry` — с данными и без
- Изменить: `strata-dagger/src/commonMain/kotlin/io/github/nakulov/strata/dagger/entry/ScreenEntry.kt:9` — KDoc: какие функции создают объявление
- Создать: `strata-dagger/src/desktopTest/kotlin/io/github/nakulov/strata/dagger/entry/CreateContainerEntrySpec.kt` — значения объявления контейнера

PR 3 — Контейнер берёт стеки из графа приложения:
- Изменить: `strata-dagger/README.md:109` — раздел «Контейнер»
- Изменить: `strata-dagger/src/desktopTest/kotlin/io/github/nakulov/strata/dagger/entry/CreateContainerEntrySpec.kt:2` — контейнер в графе: стеки, показ, пересоздание
- Создать: `strata-dagger/src/desktopTest/kotlin/io/github/nakulov/strata/dagger/entry/CreateContainerEntrySpecData.kt` — заголовок контейнера
- Изменить: `strata-dagger/src/desktopTest/kotlin/io/github/nakulov/strata/dagger/fixture/SearchRoute.kt:13` — маршрут контейнера для тестов
- Создать: `strata-dagger/src/desktopTest/kotlin/io/github/nakulov/strata/dagger/graph/overview/CreateResultsContract.kt` — контракт экрана внутри контейнера
- Создать: `strata-dagger/src/desktopTest/kotlin/io/github/nakulov/strata/dagger/graph/overview/OverviewEntry.kt` — объявление контейнера
- Создать: `strata-dagger/src/desktopTest/kotlin/io/github/nakulov/strata/dagger/graph/overview/OverviewStacks.kt` — стеки контейнера из контракта
- Создать: `strata-dagger/src/desktopTest/kotlin/io/github/nakulov/strata/dagger/graph/overview/OverviewView.kt` — View контейнера
- Создать: `strata-dagger/src/desktopTest/kotlin/io/github/nakulov/strata/dagger/graph/overview/OverviewViewModel.kt` — ViewModel контейнера
- Создать: `strata-dagger/src/desktopTest/kotlin/io/github/nakulov/strata/dagger/graph/overview/ResultsContract.kt` — контракт, который получает класс стеков

PR 4 — Контейнер объявляется со своим классом:
- Изменить: `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/entry/CustomContentReader.kt:7` — базовый класс экрана параметром
- Изменить: `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/entry/CustomScreenTypesReader.kt:7` — поиск типов от переданного базового класса
- Изменить: `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/entry/ScreenEntryReader.kt:11` — форма объявления контейнера со своим классом
- Изменить: `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/forgotten/ForgottenScreens.kt:22` — базовый класс экрана — явно
- Изменить: `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/symbol/StrataTypes.kt:9` — имя `InjectedContainerScreen`
- Изменить: `strata-dagger-ksp/src/test/kotlin/io/github/nakulov/strata/dagger/ksp/entry/CustomContentReaderSpec.kt:25` — созданный код и ошибки своего класса контейнера
- Изменить: `strata-dagger-ksp/src/test/kotlin/io/github/nakulov/strata/dagger/ksp/entry/CustomContentReaderSpecData.kt:2` — исходники контейнеров и ожидаемый код
- Изменить: `strata-dagger/README.md:143` — свой класс контейнера
- Изменить: `strata-dagger/api/android/strata-dagger.api` — дамп публичного API для Android, порождает команда
- Изменить: `strata-dagger/api/desktop/strata-dagger.api` — дамп публичного API для desktop, порождает команда
- Создать: `strata-dagger/src/commonMain/kotlin/io/github/nakulov/strata/dagger/entry/CreateCustomContainerEntry.kt` — функции `createCustomContainerEntry` — с данными и без
- Создать: `strata-dagger/src/commonMain/kotlin/io/github/nakulov/strata/dagger/entry/CustomContainerDeclaration.kt` — значение объявления контейнера со своим классом
- Изменить: `strata-dagger/src/commonMain/kotlin/io/github/nakulov/strata/dagger/entry/ScreenEntry.kt:10` — KDoc: ещё одна функция объявления
- Создать: `strata-dagger/src/desktopTest/kotlin/io/github/nakulov/strata/dagger/entry/CreateCustomContainerEntrySpec.kt` — значения объявления и свой класс в графе приложения
- Изменить: `strata-dagger/src/desktopTest/kotlin/io/github/nakulov/strata/dagger/fixture/SearchRoute.kt:18` — маршрут контейнера со своим классом
- Создать: `strata-dagger/src/desktopTest/kotlin/io/github/nakulov/strata/dagger/graph/sections/AppContainerScreen.kt` — базовый класс контейнеров пользователя
- Создать: `strata-dagger/src/desktopTest/kotlin/io/github/nakulov/strata/dagger/graph/sections/SectionsEntry.kt` — объявление контейнера со своим классом
- Создать: `strata-dagger/src/desktopTest/kotlin/io/github/nakulov/strata/dagger/graph/sections/SectionsScreen.kt` — свой класс контейнера
- Создать: `strata-dagger/src/desktopTest/kotlin/io/github/nakulov/strata/dagger/graph/sections/SectionsStacks.kt` — стеки этого контейнера

PR 5 — Экран объявляется с данными контейнера:
- Изменить: `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/code/FactoryCode.kt:11` — фабрика экрана с ViewModel контейнера
- Изменить: `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/code/ModuleCode.kt:41` — параметры модуля для нового вида экрана
- Изменить: `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/code/StrataNames.kt:15` — имя `requireViewModel`
- Создать: `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/entry/NestedContentReader.kt` — чтение ViewModel контейнера из объявления
- Изменить: `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/entry/ScreenEntryReader.kt:22` — две формы экрана с данными контейнера
- Изменить: `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/entry/ScreenKind.kt:2` — вид «экран внутри контейнера»
- Создать: `strata-dagger-ksp/src/test/kotlin/io/github/nakulov/strata/dagger/ksp/entry/NestedContentReaderSpec.kt` — созданный код экранов с данными контейнера
- Создать: `strata-dagger-ksp/src/test/kotlin/io/github/nakulov/strata/dagger/ksp/entry/NestedContentReaderSpecData.kt` — исходники и ожидаемый код
- Изменить: `strata-dagger/api/android/strata-dagger.api` — дамп публичного API для Android, порождает команда
- Изменить: `strata-dagger/api/desktop/strata-dagger.api` — дамп публичного API для desktop, порождает команда
- Создать: `strata-dagger/src/commonMain/kotlin/io/github/nakulov/strata/dagger/entry/CreateCustomNestedScreenEntry.kt` — объявление со своим классом экрана
- Создать: `strata-dagger/src/commonMain/kotlin/io/github/nakulov/strata/dagger/entry/CreateNestedScreenEntry.kt` — объявление с View и ViewModel
- Создать: `strata-dagger/src/commonMain/kotlin/io/github/nakulov/strata/dagger/entry/CustomNestedScreenDeclaration.kt` — значение объявления со своим классом
- Создать: `strata-dagger/src/commonMain/kotlin/io/github/nakulov/strata/dagger/entry/NestedScreenDeclaration.kt` — значение объявления с View и ViewModel
- Изменить: `strata-dagger/src/commonMain/kotlin/io/github/nakulov/strata/dagger/entry/ScreenEntry.kt:11` — KDoc: функции экрана с данными контейнера
- Создать: `strata-dagger/src/desktopTest/kotlin/io/github/nakulov/strata/dagger/entry/CreateCustomNestedScreenEntrySpec.kt` — значения объявления со своим классом
- Создать: `strata-dagger/src/desktopTest/kotlin/io/github/nakulov/strata/dagger/entry/CreateNestedScreenEntrySpec.kt` — значения объявления с View и ViewModel

PR 6 — Экран в чужом контейнере получает понятную ошибку:
- Изменить: `strata-dagger/README.md:151` — раздел «Экран с данными контейнера»
- Изменить: `strata-dagger/src/desktopTest/kotlin/io/github/nakulov/strata/dagger/entry/CreateNestedScreenEntrySpec.kt:2` — данные своего контейнера и ошибка в чужом
- Создать: `strata-dagger/src/desktopTest/kotlin/io/github/nakulov/strata/dagger/entry/CreateNestedScreenEntrySpecData.kt` — надпись с данными контейнера, текст ошибки
- Изменить: `strata-dagger/src/desktopTest/kotlin/io/github/nakulov/strata/dagger/fixture/SearchRoute.kt:23` — маршруты экранов внутри контейнера
- Создать: `strata-dagger/src/desktopTest/kotlin/io/github/nakulov/strata/dagger/graph/overview/LostEntry.kt` — экран, открытый в чужом контейнере
- Изменить: `strata-dagger/src/desktopTest/kotlin/io/github/nakulov/strata/dagger/graph/overview/OverviewViewModel.kt:2` — данные, которые берёт вложенный экран
- Создать: `strata-dagger/src/desktopTest/kotlin/io/github/nakulov/strata/dagger/graph/overview/SummaryEntry.kt` — экран с данными контейнера
- Изменить: `strata-screen/src/commonMain/kotlin/io/github/nakulov/strata/screen/viewmodel/RequireViewModel.kt:9` — текст ошибки
- Изменить: `strata-screen/src/commonTest/kotlin/io/github/nakulov/strata/screen/viewmodel/RequireViewModelSpec.kt:32` — проверка нового текста
- Изменить: `strata-screen/src/commonTest/kotlin/io/github/nakulov/strata/screen/viewmodel/RequireViewModelSpecData.kt:3` — новый текст

PR 7 — Ошибки в объявлении контейнера останавливают сборку:
- Изменить: `strata-dagger-gradle-test/src/test/kotlin/io/github/nakulov/strata/dagger/gradle/test/UserProjectSpecData.kt:288` — новый совет для забытой ViewModel
- Изменить: `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/entry/ContainerContentReader.kt:11` — ошибки класса стеков в сообщениях объявления
- Создать: `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/entry/StacksMistakes.kt` — ошибки в классе стеков
- Изменить: `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/forgotten/ForgottenClasses.kt:6` — забытые экраны и забытые контейнеры
- Изменить: `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/forgotten/ForgottenScreens.kt:13` — базовый класс и функция объявления параметрами
- Изменить: `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/forgotten/ForgottenViewModels.kt:47` — совет с обеими функциями объявления
- Создать: `strata-dagger-ksp/src/test/kotlin/io/github/nakulov/strata/dagger/ksp/entry/StacksMistakesSpec.kt` — ошибки класса стеков
- Создать: `strata-dagger-ksp/src/test/kotlin/io/github/nakulov/strata/dagger/ksp/entry/StacksMistakesSpecData.kt` — исходники и тексты ошибок
- Изменить: `strata-dagger-ksp/src/test/kotlin/io/github/nakulov/strata/dagger/ksp/forgotten/ForgottenScreensSpec.kt:56` — контейнер без объявления
- Изменить: `strata-dagger-ksp/src/test/kotlin/io/github/nakulov/strata/dagger/ksp/forgotten/ForgottenScreensSpecData.kt:14` — исходники контейнеров и тексты ошибок
- Изменить: `strata-dagger-ksp/src/test/kotlin/io/github/nakulov/strata/dagger/ksp/forgotten/ForgottenViewModelsSpecData.kt:7` — новый текст совета
- Изменить: `strata-dagger/README.md:295` — строки таблицы ошибок

PR 8 — Проект пользователя собирает контейнер из экранов других модулей:
- Изменить: `strata-dagger-gradle-test/project/app-android/build.gradle.kts:21` — подключён `home`
- Изменить: `strata-dagger-gradle-test/project/app-desktop/build.gradle.kts:18` — подключён `home`
- Создать: `strata-dagger-gradle-test/project/home/build.gradle.kts` — сборка модуля контейнера
- Создать: `strata-dagger-gradle-test/project/home/src/commonMain/kotlin/user/home/HomeEntry.kt` — объявление контейнера со своим классом
- Создать: `strata-dagger-gradle-test/project/home/src/commonMain/kotlin/user/home/main/HomeScreen.kt` — свой класс контейнера
- Создать: `strata-dagger-gradle-test/project/home/src/commonMain/kotlin/user/home/main/router/HomeRoute.kt` — маршрут контейнера
- Создать: `strata-dagger-gradle-test/project/home/src/commonMain/kotlin/user/home/main/router/HomeStacks.kt` — стеки из двух контрактов
- Создать: `strata-dagger-gradle-test/project/home/src/commonMain/kotlin/user/home/main/view/HomeView.kt` — View контейнера
- Создать: `strata-dagger-gradle-test/project/home/src/commonMain/kotlin/user/home/main/viewmodel/HomeViewModel.kt` — ViewModel контейнера
- Создать: `strata-dagger-gradle-test/project/search-api/build.gradle.kts` — сборка модуля контракта
- Создать: `strata-dagger-gradle-test/project/search-api/src/commonMain/kotlin/user/search/api/SearchContract.kt` — контракт экрана поиска
- Изменить: `strata-dagger-gradle-test/project/search/build.gradle.kts:14` — зависимость от `search-api`
- Создать: `strata-dagger-gradle-test/project/search/src/commonMain/kotlin/user/search/CreateSearchContract.kt` — контракт в графе приложения
- Изменить: `strata-dagger-gradle-test/project/settings.gradle.kts:59` — два новых модуля
- Изменить: `strata-dagger-gradle-test/src/test/kotlin/io/github/nakulov/strata/dagger/gradle/test/UserProjectSpec.kt:67` — сборки с контейнером и пересборка его объявления
- Изменить: `strata-dagger-gradle-test/src/test/kotlin/io/github/nakulov/strata/dagger/gradle/test/UserProjectSpecData.kt:7` — ожидаемые маршруты, исходник объявления, текст ошибки

PR 9 — Открытая история заказов обновляется сама:
- Изменить: `sample/dagger/order-storage-api/build.gradle.kts:5` — корутины в API модуля
- Изменить: `sample/dagger/order-storage-api/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/order/storage/api/OrderStorage.kt:3` — заказы потоком; вход: `observeOrders(): Flow<List<OrderModel>>`
- Изменить: `sample/dagger/order-storage/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/order/storage/MemoryOrderStorage.kt:4` — заказы в `MutableStateFlow`
- Изменить: `sample/dagger/order-storage/src/desktopTest/kotlin/io/github/nakulov/strata/sample/dagger/order/storage/MemoryOrderStorageSpec.kt:9` — поток заказов
- Изменить: `sample/dagger/orders/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/orders/main/feature/orders/OrdersActor.kt:9` — подписка на заказы
- Изменить: `sample/dagger/orders/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/orders/main/feature/orders/model/OrdersAction.kt:8` — действие подписки вместо загрузки
- Изменить: `sample/dagger/orders/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/orders/main/viewmodel/OrdersViewModel.kt:29` — подписка при создании
- Изменить: `sample/dagger/orders/src/desktopTest/kotlin/io/github/nakulov/strata/sample/dagger/orders/OrdersScreensSpec.kt:12` — история с обновлением
- Изменить: `sample/dagger/orders/src/desktopTest/kotlin/io/github/nakulov/strata/sample/dagger/orders/main/feature/orders/OrdersFeatureSpec.kt:17` — два списка подряд

PR 10 — Каталог открывается из другого модуля контрактом:
- Создать: `sample/dagger/catalog-api/build.gradle.kts` — сборка модуля контракта
- Создать: `sample/dagger/catalog-api/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/catalog/api/CatalogContract.kt` — контракт каталога
- Изменить: `sample/dagger/catalog/build.gradle.kts:10` — зависимость от `catalog-api`
- Создать: `sample/dagger/catalog/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/catalog/CreateCatalogContract.kt` — контракт в графе приложения
- Создать: `sample/dagger/catalog/src/desktopTest/kotlin/io/github/nakulov/strata/sample/dagger/catalog/CreateCatalogContractSpec.kt` — маршрут контракта
- Изменить: `settings.gradle.kts:85` — модуль `catalog-api`

PR 11 — Разделы магазина живут в одном контейнере:
- Создать: `sample/dagger/home/build.gradle.kts` — сборка модуля
- Создать: `sample/dagger/home/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/home/HomeScreens.kt` — объявление контейнера
- Создать: `sample/dagger/home/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/home/main/feature/home/HomeActor.kt` — работа по действиям панели
- Создать: `sample/dagger/home/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/home/main/feature/home/HomeFeature.kt` — фича разделов: состояние и новости
- Создать: `sample/dagger/home/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/home/main/feature/home/model/HomeAction.kt` — действия панели
- Создать: `sample/dagger/home/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/home/main/feature/home/model/HomeState.kt` — разделы в состоянии
- Создать: `sample/dagger/home/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/home/main/router/HomeNavigation.kt` — новость о выборе раздела
- Создать: `sample/dagger/home/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/home/main/router/HomeRoute.kt` — маршрут главного экрана
- Создать: `sample/dagger/home/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/home/main/router/HomeRouter.kt` — переключение стека
- Создать: `sample/dagger/home/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/home/main/router/HomeSection.kt` — раздел: подпись с маршрутом
- Создать: `sample/dagger/home/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/home/main/router/HomeStacks.kt` — разделы из контрактов — стеки контейнера
- Создать: `sample/dagger/home/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/home/main/view/HomeActions.kt` — действия View
- Создать: `sample/dagger/home/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/home/main/view/HomeView.kt` — панель разделов вокруг активного стека
- Создать: `sample/dagger/home/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/home/main/view/model/HomeViewState.kt` — состояние View
- Создать: `sample/dagger/home/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/home/main/viewmodel/HomeViewModel.kt` — связь фичи с View
- Создать: `sample/dagger/home/src/desktopTest/kotlin/io/github/nakulov/strata/sample/dagger/home/HomeScreensSpec.kt` — переключение разделов в UI
- Создать: `sample/dagger/home/src/desktopTest/kotlin/io/github/nakulov/strata/sample/dagger/home/HomeScreensSpecData.kt` — надписи и набор экранов
- Создать: `sample/dagger/home/src/desktopTest/kotlin/io/github/nakulov/strata/sample/dagger/home/HomeTestComponent.kt` — граф модуля для теста
- Создать: `sample/dagger/home/src/desktopTest/kotlin/io/github/nakulov/strata/sample/dagger/home/SectionTestRoute.kt` — маршрут экрана раздела в тесте
- Изменить: `settings.gradle.kts:86` — модуль `home`

PR 12 — Магазин начинает с разделов:
- Изменить: `README.md:56` — разделы магазина
- Изменить: `sample/dagger/app-android/build.gradle.kts:10` — подключён `home`
- Изменить: `sample/dagger/app-android/src/main/kotlin/io/github/nakulov/strata/sample/dagger/app/android/LaunchActivity.kt:6` — первый экран — `HomeRoute`
- Изменить: `sample/dagger/app-desktop/build.gradle.kts:9` — подключён `home`
- Изменить: `sample/dagger/app-desktop/src/main/kotlin/io/github/nakulov/strata/sample/dagger/app/desktop/ShopApp.kt:7` — первый экран — `HomeRoute`
- Создать: `sample/dagger/app-desktop/src/test/kotlin/io/github/nakulov/strata/sample/dagger/app/desktop/OnSection.kt` — поиск раздела на панели в тестах
- Изменить: `sample/dagger/app-desktop/src/test/kotlin/io/github/nakulov/strata/sample/dagger/app/desktop/ShopAppSpec.kt:12` — магазин с разделами
- Изменить: `sample/dagger/app-desktop/src/test/kotlin/io/github/nakulov/strata/sample/dagger/app/desktop/ShopAppSpecData.kt:9` — названия разделов
- Изменить: `sample/dagger/catalog-api/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/catalog/api/CatalogContract.kt:5` — KDoc: маршрут каталога скрыт
- Изменить: `sample/dagger/catalog/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/catalog/main/router/CatalogRoute.kt:7` — маршрут виден только модулю
- Создать: `sample/dagger/home/src/desktopTest/kotlin/io/github/nakulov/strata/sample/dagger/home/main/router/HomeRouteSpec.kt` — имя маршрута в сохранённом дереве
- Создать: `sample/dagger/home/src/desktopTest/kotlin/io/github/nakulov/strata/sample/dagger/home/main/router/HomeRouteSpecData.kt` — ресурс и `Json` теста
- Создать: `sample/dagger/home/src/desktopTest/resources/home/home_route.json` — сохранённый маршрут

PR 13 — Каталог не знает о заказах:
- Изменить: `sample/dagger/catalog/build.gradle.kts:17` — без `orders-api`
- Изменить: `sample/dagger/catalog/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/catalog/main/feature/catalog/CatalogActor.kt:25` — без действия «Заказы»
- Изменить: `sample/dagger/catalog/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/catalog/main/feature/catalog/CatalogFeature.kt:21` — без новости «Заказы»
- Изменить: `sample/dagger/catalog/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/catalog/main/feature/catalog/model/CatalogAction.kt:14` — без действия «Заказы»
- Изменить: `sample/dagger/catalog/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/catalog/main/feature/catalog/model/CatalogEffect.kt:14` — без эффекта «Заказы»
- Изменить: `sample/dagger/catalog/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/catalog/main/router/CatalogNavigation.kt:10` — без новости «Заказы»
- Изменить: `sample/dagger/catalog/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/catalog/main/router/CatalogRouter.kt:4` — без контракта заказов
- Изменить: `sample/dagger/catalog/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/catalog/main/view/CatalogActions.kt:8` — без действия «Заказы»
- Изменить: `sample/dagger/catalog/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/catalog/main/view/CatalogView.kt:12` — без кнопки
- Изменить: `sample/dagger/catalog/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/catalog/main/viewmodel/CatalogViewModel.kt:38` — без действия «Заказы»
- Изменить: `sample/dagger/catalog/src/desktopTest/kotlin/io/github/nakulov/strata/sample/dagger/catalog/CatalogScreensSpec.kt:18` — без перехода в заказы
- Изменить: `sample/dagger/catalog/src/desktopTest/kotlin/io/github/nakulov/strata/sample/dagger/catalog/CatalogScreensSpecData.kt:11` — без надписи «Заказы»
- Изменить: `sample/dagger/catalog/src/desktopTest/kotlin/io/github/nakulov/strata/sample/dagger/catalog/CatalogTestComponent.kt:7` — граф без контракта заказов
- Изменить: `sample/dagger/catalog/src/desktopTest/kotlin/io/github/nakulov/strata/sample/dagger/catalog/main/feature/catalog/CatalogFeatureSpec.kt:3` — без случая «Заказы»
- Изменить: `sample/dagger/catalog/src/desktopTest/kotlin/io/github/nakulov/strata/sample/dagger/catalog/main/router/CatalogRouterSpec.kt:3` — без случая «Заказы»

PR 14 — Заказ помнит способ доставки:
- Изменить: `sample/dagger/app-desktop/src/test/kotlin/io/github/nakulov/strata/sample/dagger/app/desktop/ShopAppSpecData.kt:10` — строка заказа с доставкой
- Изменить: `sample/dagger/catalog/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/catalog/product/feature/product/ProductActor.kt:9` — заказ с карточки — самовывоз
- Изменить: `sample/dagger/catalog/src/desktopTest/kotlin/io/github/nakulov/strata/sample/dagger/catalog/CatalogScreensSpecData.kt:2` — заказ с доставкой
- Изменить: `sample/dagger/catalog/src/desktopTest/kotlin/io/github/nakulov/strata/sample/dagger/catalog/product/feature/product/ProductFeatureSpecData.kt:2` — заказ с доставкой
- Изменить: `sample/dagger/order-storage-api/build.gradle.kts:3` — сериализация способа доставки
- Создать: `sample/dagger/order-storage-api/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/order/storage/api/model/DeliveryModel.kt` — способы доставки с именами для сохранения
- Изменить: `sample/dagger/order-storage-api/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/order/storage/api/model/OrderModel.kt:5` — поле `delivery`
- Изменить: `sample/dagger/order-storage/src/desktopTest/kotlin/io/github/nakulov/strata/sample/dagger/order/storage/MemoryOrderStorageSpecData.kt:2` — заказы с доставкой
- Изменить: `sample/dagger/orders/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/orders/main/view/OrderFormatter.kt:2` — способ доставки в строке заказа
- Изменить: `sample/dagger/orders/src/desktopTest/kotlin/io/github/nakulov/strata/sample/dagger/orders/OrdersScreensSpecData.kt:2` — строки и заказы с доставкой
- Изменить: `sample/dagger/orders/src/desktopTest/kotlin/io/github/nakulov/strata/sample/dagger/orders/main/feature/orders/OrdersFeatureSpecData.kt:2` — заказы с доставкой
- Изменить: `sample/dagger/orders/src/desktopTest/kotlin/io/github/nakulov/strata/sample/dagger/orders/main/view/OrderFormatterSpec.kt:3` — строка для каждого способа доставки
- Создать: `sample/dagger/orders/src/desktopTest/kotlin/io/github/nakulov/strata/sample/dagger/orders/main/view/OrderFormatterSpecData.kt` — заказ для проверки строки

PR 15 — Оформление открывается контрактом:
- Создать: `sample/dagger/checkout-api/build.gradle.kts` — сборка модуля; порог покрытия — замер, 25
- Создать: `sample/dagger/checkout-api/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/checkout/api/CheckoutContract.kt` — контракт оформления
- Создать: `sample/dagger/checkout-api/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/checkout/api/model/CheckoutInput.kt` — что оформляют
- Создать: `sample/dagger/checkout-api/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/checkout/api/model/CheckoutResult.kt` — результат: заказ сохранён
- Создать: `sample/dagger/checkout-api/src/desktopTest/kotlin/io/github/nakulov/strata/sample/dagger/checkout/api/model/CheckoutResultSpec.kt` — сохранение результата
- Создать: `sample/dagger/checkout-api/src/desktopTest/kotlin/io/github/nakulov/strata/sample/dagger/checkout/api/model/CheckoutResultSpecData.kt` — путь ресурса
- Создать: `sample/dagger/checkout-api/src/desktopTest/resources/checkout/checkout_result.json` — сохранённый результат
- Создать: `sample/dagger/checkout/build.gradle.kts` — сборка модуля оформления; порог покрытия — замер, 71
- Создать: `sample/dagger/checkout/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/checkout/CreateCheckoutContract.kt` — контракт в графе приложения
- Создать: `sample/dagger/checkout/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/checkout/main/router/CheckoutRoute.kt` — маршрут оформления
- Создать: `sample/dagger/checkout/src/desktopTest/kotlin/io/github/nakulov/strata/sample/dagger/checkout/CreateCheckoutContractSpec.kt` — маршрут контракта
- Создать: `sample/dagger/checkout/src/desktopTest/kotlin/io/github/nakulov/strata/sample/dagger/checkout/main/router/CheckoutRouteSpec.kt` — имя маршрута в сохранённом дереве
- Создать: `sample/dagger/checkout/src/desktopTest/kotlin/io/github/nakulov/strata/sample/dagger/checkout/main/router/CheckoutRouteSpecData.kt` — ресурс и `Json` теста
- Создать: `sample/dagger/checkout/src/desktopTest/resources/checkout/checkout_route.json` — сохранённый маршрут
- Изменить: `settings.gradle.kts:86` — модули `checkout` и `checkout-api`

PR 16 — Оформление ведёт одна фича:
- Изменить: `sample/dagger/checkout/build.gradle.kts:12` — зависимости фичи и экранов; порог покрытия — замер, 97
- Создать: `sample/dagger/checkout/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/checkout/main/feature/checkout/CheckoutActor.kt` — работа по действиям: товар, заказ
- Создать: `sample/dagger/checkout/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/checkout/main/feature/checkout/CheckoutFeature.kt` — состояние оформления и новости
- Создать: `sample/dagger/checkout/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/checkout/main/feature/checkout/model/CheckoutAction.kt` — действия шагов
- Создать: `sample/dagger/checkout/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/checkout/main/feature/checkout/model/CheckoutEffect.kt` — итоги действий
- Создать: `sample/dagger/checkout/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/checkout/main/feature/checkout/model/CheckoutParams.kt` — товар с количеством
- Создать: `sample/dagger/checkout/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/checkout/main/feature/checkout/model/CheckoutState.kt` — состояние оформления
- Создать: `sample/dagger/checkout/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/checkout/main/feature/checkout/saving/CheckoutSaved.kt` — сохраняемая часть состояния
- Создать: `sample/dagger/checkout/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/checkout/main/feature/checkout/saving/CheckoutSaver.kt` — сохранение выбора доставки
- Создать: `sample/dagger/checkout/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/checkout/main/router/CheckoutNavigation.kt` — новости о переходах
- Создать: `sample/dagger/checkout/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/checkout/main/router/CheckoutRouter.kt` — переходы между шагами с закрытием оформления
- Создать: `sample/dagger/checkout/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/checkout/main/router/ReviewRoute.kt` — маршрут шага «Проверка»
- Создать: `sample/dagger/checkout/src/desktopTest/kotlin/io/github/nakulov/strata/sample/dagger/checkout/main/feature/checkout/CheckoutFeatureSpec.kt` — действия фичи и повторный заказ
- Создать: `sample/dagger/checkout/src/desktopTest/kotlin/io/github/nakulov/strata/sample/dagger/checkout/main/feature/checkout/CheckoutFeatureSpecData.kt` — товар и заказ
- Создать: `sample/dagger/checkout/src/desktopTest/kotlin/io/github/nakulov/strata/sample/dagger/checkout/main/feature/checkout/saving/CheckoutSaverSpec.kt` — сохранение и формат
- Создать: `sample/dagger/checkout/src/desktopTest/kotlin/io/github/nakulov/strata/sample/dagger/checkout/main/feature/checkout/saving/CheckoutSaverSpecData.kt` — пути ресурсов
- Создать: `sample/dagger/checkout/src/desktopTest/kotlin/io/github/nakulov/strata/sample/dagger/checkout/main/router/CheckoutRouterSpec.kt` — команда на каждую новость
- Создать: `sample/dagger/checkout/src/desktopTest/resources/checkout/checkout_saved_courier.json` — сохранённое состояние с курьером
- Создать: `sample/dagger/checkout/src/desktopTest/resources/checkout/checkout_saved_pickup.json` — сохранённое состояние с самовывозом

PR 17 — Оформление открывается на шаге доставки:
- Изменить: `sample/dagger/checkout/build.gradle.kts:34` — порог покрытия — 100
- Создать: `sample/dagger/checkout/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/checkout/CheckoutScreens.kt` — объявления экранов модуля
- Создать: `sample/dagger/checkout/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/checkout/delivery/view/DeliveryActions.kt` — действия шага
- Создать: `sample/dagger/checkout/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/checkout/delivery/view/DeliveryView.kt` — выбор способа доставки
- Создать: `sample/dagger/checkout/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/checkout/delivery/view/model/DeliveryViewState.kt` — выбранный способ
- Создать: `sample/dagger/checkout/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/checkout/delivery/viewmodel/DeliveryParams.kt` — фича контейнера для шага
- Создать: `sample/dagger/checkout/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/checkout/delivery/viewmodel/DeliveryViewModel.kt` — связь шага с общей фичей
- Создать: `sample/dagger/checkout/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/checkout/main/router/CheckoutStacks.kt` — один стек, первый экран — доставка
- Создать: `sample/dagger/checkout/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/checkout/main/router/DeliveryRoute.kt` — маршрут шага «Доставка»
- Создать: `sample/dagger/checkout/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/checkout/main/view/CheckoutView.kt` — заголовок над шагами
- Создать: `sample/dagger/checkout/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/checkout/main/view/CreateDeliveryTitle.kt` — подпись способа доставки
- Создать: `sample/dagger/checkout/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/checkout/main/view/model/CheckoutViewState.kt` — товар с количеством
- Создать: `sample/dagger/checkout/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/checkout/main/viewmodel/CheckoutViewModel.kt` — владелец общей фичи
- Создать: `sample/dagger/checkout/src/desktopTest/kotlin/io/github/nakulov/strata/sample/dagger/checkout/CheckoutScreensSpec.kt` — оформление в UI
- Создать: `sample/dagger/checkout/src/desktopTest/kotlin/io/github/nakulov/strata/sample/dagger/checkout/CheckoutScreensSpecData.kt` — надписи и товар
- Создать: `sample/dagger/checkout/src/desktopTest/kotlin/io/github/nakulov/strata/sample/dagger/checkout/CheckoutTestComponent.kt` — граф модуля для теста
- Создать: `sample/dagger/checkout/src/desktopTest/kotlin/io/github/nakulov/strata/sample/dagger/checkout/HostTestRoute.kt` — маршрут экрана под оформлением
- Создать: `sample/dagger/checkout/src/desktopTest/kotlin/io/github/nakulov/strata/sample/dagger/checkout/main/router/DeliveryRouteSpec.kt` — имя маршрута в сохранённом дереве
- Создать: `sample/dagger/checkout/src/desktopTest/kotlin/io/github/nakulov/strata/sample/dagger/checkout/main/router/DeliveryRouteSpecData.kt` — ресурс и `Json` теста
- Создать: `sample/dagger/checkout/src/desktopTest/resources/checkout/delivery_route.json` — сохранённый маршрут

PR 18 — Заказ проверяется перед оформлением:
- Изменить: `sample/dagger/app-android/build.gradle.kts:10` — подключён `checkout`
- Изменить: `sample/dagger/app-desktop/build.gradle.kts:9` — подключён `checkout`
- Изменить: `sample/dagger/checkout/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/checkout/CheckoutScreens.kt:12` — объявление шага «Проверка»
- Изменить: `sample/dagger/checkout/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/checkout/delivery/view/DeliveryActions.kt:9` — действие «Дальше»
- Изменить: `sample/dagger/checkout/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/checkout/delivery/view/DeliveryView.kt:8` — кнопка «Дальше»
- Изменить: `sample/dagger/checkout/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/checkout/delivery/viewmodel/DeliveryViewModel.kt:38` — переход к проверке
- Создать: `sample/dagger/checkout/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/checkout/review/view/ReviewActions.kt` — действия шага
- Создать: `sample/dagger/checkout/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/checkout/review/view/ReviewView.kt` — проверка заказа
- Создать: `sample/dagger/checkout/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/checkout/review/view/model/ReviewViewState.kt` — способ доставки на проверке
- Создать: `sample/dagger/checkout/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/checkout/review/viewmodel/ReviewParams.kt` — фича контейнера для шага
- Создать: `sample/dagger/checkout/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/checkout/review/viewmodel/ReviewViewModel.kt` — связь шага с общей фичей
- Изменить: `sample/dagger/checkout/src/desktopTest/kotlin/io/github/nakulov/strata/sample/dagger/checkout/CheckoutScreensSpec.kt:13` — оба шага, возврат, заказ, восстановление
- Изменить: `sample/dagger/checkout/src/desktopTest/kotlin/io/github/nakulov/strata/sample/dagger/checkout/CheckoutScreensSpecData.kt:2` — надписи второго шага и заказ
- Изменить: `sample/dagger/checkout/src/desktopTest/kotlin/io/github/nakulov/strata/sample/dagger/checkout/CheckoutTestComponent.kt:10` — граф с шагом «Проверка»
- Создать: `sample/dagger/checkout/src/desktopTest/kotlin/io/github/nakulov/strata/sample/dagger/checkout/main/router/ReviewRouteSpec.kt` — имя маршрута в сохранённом дереве
- Создать: `sample/dagger/checkout/src/desktopTest/kotlin/io/github/nakulov/strata/sample/dagger/checkout/main/router/ReviewRouteSpecData.kt` — ресурс и `Json` теста
- Создать: `sample/dagger/checkout/src/desktopTest/resources/checkout/review_route.json` — сохранённый маршрут

PR 19 — Заказ с карточки проходит через оформление:
- Изменить: `README.md:56` — оформление в описании магазина
- Изменить: `sample/dagger/app-desktop/src/test/kotlin/io/github/nakulov/strata/sample/dagger/app/desktop/ShopAppSpec.kt:54` — заказ через оформление
- Изменить: `sample/dagger/app-desktop/src/test/kotlin/io/github/nakulov/strata/sample/dagger/app/desktop/ShopAppSpecData.kt:4` — надписи оформления
- Изменить: `sample/dagger/catalog/build.gradle.kts:16` — `checkout-api` вместо `order-storage-api`
- Изменить: `sample/dagger/catalog/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/catalog/product/feature/product/ProductActor.kt:9` — запрос оформления вместо сохранения заказа
- Изменить: `sample/dagger/catalog/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/catalog/product/feature/product/ProductFeature.kt:24` — новость об открытии оформления
- Изменить: `sample/dagger/catalog/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/catalog/product/feature/product/model/ProductAction.kt:15` — действие «показать, что заказ оформлен»
- Изменить: `sample/dagger/catalog/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/catalog/product/feature/product/model/ProductEffect.kt:14` — эффект запроса оформления
- Изменить: `sample/dagger/catalog/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/catalog/product/router/ProductNavigation.kt:6` — новость об открытии оформления
- Изменить: `sample/dagger/catalog/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/catalog/product/router/ProductRouter.kt:2` — открытие оформления с приёмом результата
- Изменить: `sample/dagger/catalog/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/catalog/product/view/ProductActions.kt:12` — `showOrdered`
- Изменить: `sample/dagger/catalog/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/catalog/product/viewmodel/ProductViewModel.kt:50` — `showOrdered`
- Изменить: `sample/dagger/catalog/src/desktopTest/kotlin/io/github/nakulov/strata/sample/dagger/catalog/CatalogScreensSpec.kt:2` — заказ через экран вместо оформления
- Изменить: `sample/dagger/catalog/src/desktopTest/kotlin/io/github/nakulov/strata/sample/dagger/catalog/CatalogScreensSpecData.kt:3` — надпись тестового оформления
- Изменить: `sample/dagger/catalog/src/desktopTest/kotlin/io/github/nakulov/strata/sample/dagger/catalog/CatalogTestComponent.kt:6` — граф с контрактом оформления
- Создать: `sample/dagger/catalog/src/desktopTest/kotlin/io/github/nakulov/strata/sample/dagger/catalog/CheckoutTestRoute.kt` — маршрут вместо оформления в тестах
- Изменить: `sample/dagger/catalog/src/desktopTest/kotlin/io/github/nakulov/strata/sample/dagger/catalog/product/feature/product/ProductFeatureSpec.kt:14` — запрос оформления и показ результата
- Изменить: `sample/dagger/catalog/src/desktopTest/kotlin/io/github/nakulov/strata/sample/dagger/catalog/product/feature/product/ProductFeatureSpecData.kt:3` — товар без заказа
- Изменить: `sample/dagger/catalog/src/desktopTest/kotlin/io/github/nakulov/strata/sample/dagger/catalog/product/router/ProductRouterSpec.kt:2` — команды и результаты карточки

## Прогресс
- `[x]` — сразу после завершения; ➕ — новая задача (только с согласия пользователя); ⚠️ — проблема или блокер.
- Отклонение от объёма — обнови план. Всё — не молча: сообщай пользователю.
- План синхронен с фактической работой.

## Обзор решения
- Подходы: из груминга — «стеки контейнера описывает класс, который создаёт Dagger»
- Подход и архитектура: Dagger создаёт `HomeStacks` вместе с набором экранов → навигация берёт у него первые экраны стеков → компонент контейнера → ViewModel, Router, View → вложенный экран. Экран с данными контейнера получает ViewModel ближайшего контейнера в `paramsFunction`
- Решения:
  - стеки описывает класс `ContainerStacks`, а не параметр объявления — первые экраны лежат в других модулях, их маршруты дают контракты, а контракт приходит из Dagger только в конструктор
  - `stackBack` — параметр объявления рядом с `transitions`, по умолчанию `StackBack.ToStart` — это свойство контейнера, а не состава стеков
  - вид экрана (`ScreenKind`) отделён от содержимого (`ScreenContent`) — от вида зависит только фабрика, поэтому компоненты и проверки не удваиваются
  - экран с данными контейнера — отдельные функции, а не ещё один параметр `createScreenEntry` — тип ViewModel контейнера проверяет компилятор
  - карточка открывает оформление через `OnTop` в корневом стеке — иначе результат достался бы контейнеру `home`, а не карточке
  - шаги оформления не имеют своих фич — выбор и переходы ведёт общая фича контейнера, поэтому выбор переживает возврат
- Как вписывается в систему: рядом с прежними формами, прежние объявления не меняются
- Обратная совместимость: нужна только для объявлений экранов — их код и созданные для них модули прежние. `OrderStorage.getOrders` и `CatalogRoute` меняются без совместимости: это пример, а не библиотека
- Запасной: контейнер собирается руками в своём модуле Dagger, фабрика принимает контракт в конструкторе (опыт груминга, магазин с ним собрался) — переходим, если процессор не сможет прочитать новую форму
- Отклонено: короткая форма со `startRouteFunction` — годится только мастеру, при переезде первого экрана объявление переписывают
- Отклонено: компонент шага внутри компонента контейнера — шагу доступно всё содержимое контейнера, процессор сложнее
- Отклонено: два вида контейнера, простой и с вкладками — базовые классы и формы объявления удваиваются
- Отклонено: общий базовый класс экрана и контейнера — ядро его не даёт (#274)
- Отклонено: результат шага контейнеру без закрытия шага — случай закрывает обычный результат
- Отклонено: `stackBack` свойством `ContainerStacks` — класс стеков отвечает только за первые экраны

## Технические детали
- Структуры данных и изменения: `ScreenKind` — `Plain`, `Container(stacks)` и экран внутри контейнера; `OrderModel` получает `delivery: DeliveryModel`; `OrderStorage.observeOrders(): Flow<List<OrderModel>>` вместо `getOrders()`
- Параметры и форматы: имена маршрутов в сохранённом дереве — `home`, `checkout`, `checkout_delivery`, `checkout_review`, результат — `checkout_result`; их формат держат тесты с JSON
- Поток обработки: карточка → `CheckoutContract` → контейнер оформления поверх панели → общая фича → заказ в `OrderStorage` → `CheckoutResult` карточке, история обновляется через поток
- Восстановление: стеки — из сохранённого дерева, `ContainerStacks` не спрашивают; выбор доставки возвращает `CheckoutSaver`

## Состав работ
**Шаги реализации** (в этой кодовой базе). Блок — один PR и одна задача: порог покрытия 100 не даёт влить код отдельно от его тестов, а тесты блока проверяют его целиком.
- PR 1: Контейнер собирается из частей Dagger
  - [x] Задача 1: базовый класс контейнера и описание его стеков
  - [x] Приёмка
- PR 2: Контейнер объявляется через `createContainerEntry`
  - [x] Задача 2: функция объявления контейнера и созданный для неё код
  - [x] Приёмка
- PR 3: Контейнер берёт стеки из графа приложения
  - [x] Задача 3: контейнер с двумя стеками на настоящем графе Dagger
  - [x] Приёмка
- PR 4: Контейнер объявляется со своим классом
  - [x] Задача 4: функция `createCustomContainerEntry`
  - [x] Приёмка
- PR 5: Экран объявляется с данными контейнера
  - [x] Задача 5: функции `createNestedScreenEntry` и `createCustomNestedScreenEntry`
  - [x] Приёмка
- PR 6: Экран в чужом контейнере получает понятную ошибку
  - [x] Задача 6: текст ошибки ядра и экран с данными контейнера на настоящем графе
  - [x] Приёмка
- PR 7: Ошибки в объявлении контейнера останавливают сборку
  - [x] Задача 7: проверки класса стеков и забытые классы контейнеров
  - [x] Приёмка
- PR 8: Проект пользователя собирает контейнер из экранов других модулей
  - [x] Задача 8: модуль `home` в проекте пользователя
  - [x] Приёмка
- PR 9: Открытая история заказов обновляется сама
  - [x] Задача 9: хранилище заказов отдаёт поток
  - [x] Приёмка
- PR 10: Каталог открывается из другого модуля контрактом
  - [x] Задача 10: модуль `catalog-api` с контрактом каталога
  - [x] Приёмка
- PR 11: Разделы магазина живут в одном контейнере
  - [x] Задача 11: модуль `home` — контейнер с двумя стеками и панелью
  - [x] Приёмка
- PR 12: Магазин начинает с разделов
  - [x] Задача 12: оба приложения открывают `HomeRoute`
  - [x] Приёмка
- PR 13: Каталог не знает о заказах
  - [x] Задача 13: удалить из каталога кнопку «Заказы»
  - [x] Приёмка
- PR 14: Заказ помнит способ доставки
  - [x] Задача 14: способ доставки в модели заказа и в истории
  - [x] Приёмка
- PR 15: Оформление открывается контрактом
  - [x] Задача 15: контракт оформления с его маршрутом
  - [x] Приёмка
- PR 16: Оформление ведёт одна фича
  - [x] Задача 16: фича оформления: выбор доставки, шаги, заказ
  - [x] Приёмка
- PR 17: Оформление открывается на шаге доставки
  - [x] Задача 17: контейнер оформления и шаг «Доставка»
  - [x] Приёмка
- PR 18: Заказ проверяется перед оформлением
  - [x] Задача 18: шаг «Проверка»
  - [x] Приёмка
- PR 19: Заказ с карточки проходит через оформление
  - [x] Задача 19: карточка открывает оформление и показывает его результат
  - [x] Приёмка

**После завершения** (внешнее, без чекбоксов):
- ручная проверка на Android — сценарии в конце плана
- оглавление правил банка про Strata: предложить задачу в engineering-standards, если новые функции должны быть названы в правилах

## PR 1: Контейнер собирается из частей Dagger
**Объём:** `strata-dagger/container` — классы, на которых стоит контейнер; ≈ 7 файлов

### Задача 1: базовый класс контейнера и описание его стеков
- Создать: `strata-dagger/src/commonMain/kotlin/io/github/nakulov/strata/dagger/container/ContainerStacks.kt` — первые экраны стеков по маршруту контейнера; вход: `createStartRoutes(route: R): List<Route>`
- Создать: `strata-dagger/src/commonMain/kotlin/io/github/nakulov/strata/dagger/container/InjectedContainerScreen.kt` — базовый класс контейнера, который создаёт Dagger; вход: `ScreenParts`
- Создать: `strata-dagger/src/commonMain/kotlin/io/github/nakulov/strata/dagger/container/CreatePlainContainerScreen.kt` — контейнер без своего класса для созданного кода; вход: `createPlainContainerScreen(viewModelClass, parts)`
- Создать: `strata-dagger/src/desktopTest/kotlin/io/github/nakulov/strata/dagger/container/CreatePlainContainerScreenSpec.kt` — `view`, `createViewModel`, `createRouter` берутся из `ScreenParts`
- Создать: `strata-dagger/src/desktopTest/kotlin/io/github/nakulov/strata/dagger/fixture/SearchContainerView.kt` — View контейнера для тестов модуля
- Изменить: `strata-dagger/api/android/strata-dagger.api` — дамп публичного API для Android, порождает команда
- Изменить: `strata-dagger/api/desktop/strata-dagger.api` — дамп публичного API для desktop, порождает команда

- [x] 1. Тест: View — из частей, ViewModel создаёт Dagger, Router получает навигацию и лог контейнера; показ и пересоздание проверяет PR 3 — на настоящем графе

`strata-dagger/src/desktopTest/kotlin/io/github/nakulov/strata/dagger/container/CreatePlainContainerScreenSpec.kt`:

```kotlin
package io.github.nakulov.strata.dagger.container

import io.github.nakulov.kotestkit.TestOptions
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.strata.dagger.StrataDaggerGeneratedApi
import io.github.nakulov.strata.dagger.fixture.SearchContainerView
import io.github.nakulov.strata.dagger.fixture.SearchRouter
import io.github.nakulov.strata.dagger.fixture.SearchViewModel
import io.github.nakulov.strata.dagger.screen.RouterFactory
import io.github.nakulov.strata.dagger.screen.ScreenParts
import io.github.nakulov.strata.navigation.holder.Navigator
import io.github.nakulov.strata.screen.log.StrataScreenLogger
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.mockk.every
import io.mockk.mockk
import javax.inject.Provider

@OptIn(StrataDaggerGeneratedApi::class)
class CreatePlainContainerScreenSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    val view = mockk<SearchContainerView>()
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
    val screen = createPlainContainerScreen(SearchViewModel::class, parts)

    shouldReturnTest(expected = view, options = TestOptions(name = "View — из частей")) {
        screen.view
    }
    shouldReturnTest(expected = viewModel, options = TestOptions(name = "ViewModel создаёт Dagger")) {
        screen.createViewModel()
    }
    shouldReturnTest(expected = router, options = TestOptions(name = "Router — с навигацией и логом контейнера")) {
        screen.createRouter(navigator, logger)
    }
})
```

`strata-dagger/src/desktopTest/kotlin/io/github/nakulov/strata/dagger/fixture/SearchContainerView.kt`:

```kotlin
package io.github.nakulov.strata.dagger.fixture

import androidx.compose.runtime.Composable
import io.github.nakulov.strata.navigation.screen.ContainerScope
import io.github.nakulov.strata.screen.news.NoEvents
import io.github.nakulov.strata.screen.view.NoActions
import io.github.nakulov.strata.screen.view.StrataContainerView

class SearchContainerView : StrataContainerView<SearchViewState, NoEvents, NoActions>() {

    @Composable
    override fun Content(
        scope: ContainerScope,
        state: SearchViewState,
        actions: NoActions,
    ) {
        scope.Content()
    }
}
```

- [x] 2. Минимальный код: `ContainerStacks`, `InjectedContainerScreen`, `createPlainContainerScreen`

`strata-dagger/src/commonMain/kotlin/io/github/nakulov/strata/dagger/container/ContainerStacks.kt`:

````kotlin
package io.github.nakulov.strata.dagger.container

import io.github.nakulov.strata.navigation.Route

/**
 * Говорит, какие стеки есть у контейнера и с какого экрана начинается каждый.
 *
 * ### Когда
 * Класс нужен каждому контейнеру, который объявлен для Dagger. Первые экраны стеков обычно лежат в других модулях, и
 * их маршруты дают контракты: класс получает их через `@Inject`.
 *
 * ### Как работает
 * Dagger создаёт объект вместе с набором экранов, раньше самого контейнера. Поэтому ему доступно только то, что есть в
 * графе приложения: ни данных из `paramsFunction`, ни модулей из [io.github.nakulov.strata.dagger.entry.ScreenEntry].
 * Состояние в нём не хранят: после поворота объект может быть другим.
 *
 * ### Пример
 * ```
 * class HomeStacks
 * @Inject constructor(
 *     private val search: SearchContract,
 *     private val favorites: FavoritesContract,
 * ) : ContainerStacks<HomeRoute> {
 *
 *     override fun createStartRoutes(route: HomeRoute): List<Route> {
 *         return listOf(search.createRoute(), favorites.createRoute())
 *     }
 * }
 * ```
 *
 * @param R маршрут контейнера
 */
public interface ContainerStacks<R : Route> {

    /**
     * Возвращает маршруты первых экранов, по одному на стек. Вызывается, когда контейнер открывается. После убийства
     * процесса стеки восстанавливаются сами, без этой функции.
     *
     * @param route маршрут контейнера
     * @return маршруты без повторов, хотя бы один; первый стек — стартовый
     */
    public fun createStartRoutes(route: R): List<Route>
}
````

`strata-dagger/src/commonMain/kotlin/io/github/nakulov/strata/dagger/container/InjectedContainerScreen.kt`:

````kotlin
package io.github.nakulov.strata.dagger.container

import io.github.nakulov.strata.dagger.StrataDaggerGeneratedApi
import io.github.nakulov.strata.dagger.screen.ScreenParts
import io.github.nakulov.strata.navigation.holder.Navigator
import io.github.nakulov.strata.screen.host.StrataContainerScreen
import io.github.nakulov.strata.screen.log.StrataScreenLogger
import io.github.nakulov.strata.screen.news.Router
import io.github.nakulov.strata.screen.news.ViewNews
import io.github.nakulov.strata.screen.view.StrataContainerView
import io.github.nakulov.strata.screen.view.ViewActions
import io.github.nakulov.strata.screen.view.ViewState
import io.github.nakulov.strata.screen.viewmodel.StrataViewModel
import kotlin.reflect.KClass

/**
 * Базовый класс контейнера, части которого создаёт Dagger.
 *
 * ### Когда
 * У контейнера есть свой код или общий с другими контейнерами базовый класс. Контейнеру без своего кода класс не нужен.
 *
 * ### Как работает
 * Объект контейнера создаётся заново при каждом появлении контейнера, в том числе после поворота. Поэтому состояние в
 * его полях не хранят, а код в `init` может сработать несколько раз. View берётся из [ScreenParts] сразу. ViewModel и
 * Router создаются, когда их просит [StrataContainerScreen]. ViewModel создаётся один раз, пока контейнер есть в стеке.
 * Router создаётся при каждом появлении контейнера.
 *
 * Наследовать можно через свои базовые классы. `@Inject` нужен только последнему наследнику.
 *
 * ### Пример
 * ```
 * class HomeScreen
 * @Inject constructor(
 *     parts: ScreenParts<HomeView, HomeViewModel, HomeRouter>,
 *     analytics: Analytics,
 * ) : InjectedContainerScreen<HomeViewState, NoEvents, HomeActions, HomeRouter, HomeViewModel>(
 *     viewModelClass = HomeViewModel::class,
 *     parts,
 * ) {
 *
 *     init {
 *         analytics.onScreenShown(name = "home")
 *     }
 * }
 * ```
 *
 * @param STATE состояние View
 * @param EVENT события View
 * @param ACTIONS действия контейнера
 * @param ROUTER Router контейнера
 * @param VM ViewModel контейнера
 * @param viewModelClass класс [VM]: по нему ViewModel находят в хранилище
 * @param parts части контейнера из Dagger
 */
// Подавление согласовано в плане: класс абстрактный намеренно — это база для контейнеров со своим кодом, а готовый
// контейнер даёт createPlainContainerScreen.
@Suppress("AbstractClassCanBeConcreteClass")
@OptIn(StrataDaggerGeneratedApi::class)
public abstract class InjectedContainerScreen<
    STATE : ViewState,
    EVENT : ViewNews,
    ACTIONS : ViewActions,
    ROUTER : Router<*, ACTIONS>,
    VM : StrataViewModel<STATE, EVENT, ACTIONS, ROUTER>,
    >(
    viewModelClass: KClass<VM>,
    private val parts: ScreenParts<out StrataContainerView<STATE, EVENT, ACTIONS>, VM, ROUTER>,
) : StrataContainerScreen<STATE, EVENT, ACTIONS, ROUTER, VM>(viewModelClass) {

    final override val view: StrataContainerView<STATE, EVENT, ACTIONS> = parts.view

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

`strata-dagger/src/commonMain/kotlin/io/github/nakulov/strata/dagger/container/CreatePlainContainerScreen.kt`:

````kotlin
package io.github.nakulov.strata.dagger.container

import io.github.nakulov.strata.dagger.StrataDaggerGeneratedApi
import io.github.nakulov.strata.dagger.screen.ScreenParts
import io.github.nakulov.strata.screen.host.StrataContainerScreen
import io.github.nakulov.strata.screen.news.Router
import io.github.nakulov.strata.screen.news.ViewNews
import io.github.nakulov.strata.screen.view.StrataContainerView
import io.github.nakulov.strata.screen.view.ViewActions
import io.github.nakulov.strata.screen.view.ViewState
import io.github.nakulov.strata.screen.viewmodel.StrataViewModel
import kotlin.reflect.KClass

/**
 * Собирает контейнер без своего класса из частей, которые создал Dagger. Все типы, кроме частей, выводит компилятор.
 *
 * ### Пример
 * ```
 * createPlainContainerScreen(HomeViewModel::class, component.parts()).Content(scope)
 * ```
 *
 * @param STATE состояние View
 * @param EVENT события View
 * @param ACTIONS действия контейнера
 * @param ROUTER Router контейнера
 * @param VM ViewModel контейнера
 * @param viewModelClass класс [VM]: по нему ViewModel находят в хранилище
 * @param parts части контейнера из Dagger
 * @return новый контейнер
 */
@StrataDaggerGeneratedApi
public fun <
    STATE : ViewState,
    EVENT : ViewNews,
    ACTIONS : ViewActions,
    ROUTER : Router<*, ACTIONS>,
    VM : StrataViewModel<STATE, EVENT, ACTIONS, ROUTER>,
    > createPlainContainerScreen(
    viewModelClass: KClass<VM>,
    parts: ScreenParts<out StrataContainerView<STATE, EVENT, ACTIONS>, VM, ROUTER>,
): StrataContainerScreen<STATE, EVENT, ACTIONS, ROUTER, VM> {
    // Своих отличий у контейнера нет: InjectedContainerScreen абстрактный, потому что от него наследуют контейнеры со
    // своим кодом.
    return object : InjectedContainerScreen<STATE, EVENT, ACTIONS, ROUTER, VM>(viewModelClass, parts) {}
}
````

- [x] 3. Запустить `./gradlew :strata-dagger:desktopTest --tests '*CreatePlainContainerScreenSpec*'` — `BUILD SUCCESSFUL`

- [x] 4. Обновить дамп API отдельной командой: в одной сборке с `check` она падает. Запустить `./gradlew :strata-dagger:updateLegacyAbi` — `BUILD SUCCESSFUL`, изменены оба файла `strata-dagger/api/*/strata-dagger.api`

- [x] 5. Проверки языка: запустить `./gradlew :strata-dagger:check` — `BUILD SUCCESSFUL`

- [x] 6. Коммит «Собрать контейнер из частей Dagger» — тест и код вместе

### Приёмка
- [x] Запустить `./gradlew build` — `BUILD SUCCESSFUL`, код выхода 0
- [x] Контейнер без своего класса собирается из `ScreenParts` — `CreatePlainContainerScreenSpec`
- [x] `@Suppress("AbstractClassCanBeConcreteClass")` стоит только на `InjectedContainerScreen` и с причиной

## PR 2: Контейнер объявляется через `createContainerEntry`
**Объём:** `strata-dagger/entry` — функция; `strata-dagger-ksp` — чтение объявления и фабрика; ≈ 20 файлов

### Задача 2: функция объявления контейнера и созданный для неё код
- Изменить: `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/code/EntryNames.kt:18` — имя параметра `stacks` в созданном модуле
- Создать: `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/code/FactoryCode.kt` — код фабрики экрана: регистрация в навигации
- Изменить: `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/code/ModuleCode.kt:4` — модуль Dagger экрана: фабрика вынесена, стеки приходят параметром
- Изменить: `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/code/StrataNames.kt:7` — имена `container` и `createPlainContainerScreen`
- Создать: `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/entry/ContainerContentReader.kt` — чтение класса стеков из объявления контейнера
- Изменить: `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/entry/ContentReading.kt:6` — вид экрана в результате чтения
- Изменить: `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/entry/PartsContentReader.kt:8` — базовый класс View параметром
- Изменить: `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/entry/ScreenEntryModel.kt:14` — вид экрана в модели
- Изменить: `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/entry/ScreenEntryReader.kt:19` — выбор чтения по форме объявления: добавлен контейнер
- Создать: `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/entry/ScreenKind.kt` — вид экрана для навигации
- Изменить: `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/entry/ScreenTypesReader.kt:11` — состояние и действия View контейнера: область перед ними пропускается
- Изменить: `strata-dagger-ksp/src/test/kotlin/io/github/nakulov/strata/dagger/ksp/ScreenEntryProcessorSpecData.kt:529` — новый текст ошибки о месте `@ScreenEntry`
- Создать: `strata-dagger-ksp/src/test/kotlin/io/github/nakulov/strata/dagger/ksp/entry/ContainerContentReaderSpec.kt` — созданный код контейнера
- Создать: `strata-dagger-ksp/src/test/kotlin/io/github/nakulov/strata/dagger/ksp/entry/ContainerContentReaderSpecData.kt` — исходники и ожидаемый код контейнеров
- Изменить: `strata-dagger/api/android/strata-dagger.api` — дамп публичного API для Android, порождает команда
- Изменить: `strata-dagger/api/desktop/strata-dagger.api` — дамп публичного API для desktop, порождает команда
- Создать: `strata-dagger/src/commonMain/kotlin/io/github/nakulov/strata/dagger/entry/ContainerDeclaration.kt` — значение объявления контейнера
- Создать: `strata-dagger/src/commonMain/kotlin/io/github/nakulov/strata/dagger/entry/CreateContainerEntry.kt` — функции `createContainerEntry` — с данными и без
- Изменить: `strata-dagger/src/commonMain/kotlin/io/github/nakulov/strata/dagger/entry/ScreenEntry.kt:9` — KDoc: какие функции создают объявление
- Создать: `strata-dagger/src/desktopTest/kotlin/io/github/nakulov/strata/dagger/entry/CreateContainerEntrySpec.kt` — значения объявления контейнера

- [x] 1. Падающий тест: контейнер без данных, с `paramsFunction`, с результатом, без навигации, с `modules`; View не от той ViewModel; `@ScreenScope` на View; значения объявления; новый текст ошибки о месте `@ScreenEntry`

`strata-dagger-ksp/src/test/kotlin/io/github/nakulov/strata/dagger/ksp/ScreenEntryProcessorSpecData.kt` — правка:

```diff
@@ -526,8 +526,8 @@ fun makeNestedEntry(): String {
 fun makeNotScreenEntry(): List<String> {
     return listOf(
         COMPILATION_ERROR,
-        "Source1.kt:5: @ScreenEntry ставится на свойство верхнего уровня со значением createScreenEntry<…>(…) или " +
-            "createCustomScreenEntry<…>(…)",
+        "Source1.kt:5: @ScreenEntry ставится на свойство верхнего уровня, значение которого создаёт функция " +
+            "объявления экрана, например createScreenEntry<…>(…)",
     )
 }
 
```

`strata-dagger-ksp/src/test/kotlin/io/github/nakulov/strata/dagger/ksp/entry/ContainerContentReaderSpec.kt`:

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

class ContainerContentReaderSpec : BehaviorSpec({
    withGivens(
        nameFn = { case -> "контейнер: ${case.arg1}" },
        case(arg1 = "с данными из маршрута", arg2 = makeParamsContainer()),
        case(arg1 = "с результатом", arg2 = makeResultContainer()),
        case(arg1 = "без навигации", arg2 = makeNoNavigationContainer()),
        case(arg1 = "со своим модулем", arg2 = makeModulesContainer()),
        case(arg1 = "стеки через typealias", arg2 = makeAliasContainer()),
    ) { _, code ->
        shouldReturnTest(expected = makeCompiled()) { compileEntry(SCREEN_CODE, code).outcome }
    }

    // Проверка View и ViewModel та же, что у экрана: здесь — что контейнер через неё проходит.
    withGivens(
        nameFn = { case -> "ошибка контейнера: ${case.arg1}" },
        case(
            arg1 = "View не подходит к ViewModel",
            arg2 = makeOtherViewContainer(),
            arg3 = makeOtherViewContainerError(),
        ),
        case(
            arg1 = "@ScreenScope на View",
            arg2 = makeScopedViewContainer(),
            arg3 = makeScopedViewContainerError(),
        ),
    ) { _, code, expected ->
        shouldReturnTest(expected) { compileEntry(SCREEN_CODE, code).outcome }
    }

    given(name = "контейнер без данных") {
        val compiled = compileEntry(SCREEN_CODE, makePlainContainer())
        shouldReturnTest(expected = makeCompiled(), options = TestOptions(name = "собирается с Dagger")) {
            compiled.outcome
        }
        shouldReturnTest(expected = CONTAINER_MODULE_CODE, options = TestOptions(name = "текст")) {
            compiled.files["HomeEntryModule.kt"]
        }
    }
})
```

`strata-dagger-ksp/src/test/kotlin/io/github/nakulov/strata/dagger/ksp/entry/ContainerContentReaderSpecData.kt`:

```kotlin
package io.github.nakulov.strata.dagger.ksp.entry

import io.github.nakulov.strata.dagger.ksp.COMPILATION_ERROR
import io.github.nakulov.strata.dagger.ksp.VIEW_MODEL_CODE

// Первая строка кода случая в makeSourceCode.
private const val ENTRY_PLACE = "Source1.kt:19"
private const val PLAIN_ENTRY =
    "@ScreenEntry internal val homeEntry = createContainerEntry<HomeRoute, HomeStacks, HomeView, SearchViewModel>()"

// Первый экран стека приходит из контракта: без графа приложения такие стеки не создать.
private const val HOME_STACKS_CODE = """
        class HomeStacks @Inject constructor(private val search: SearchContract) : ContainerStacks<HomeRoute> {
            override fun createStartRoutes(route: HomeRoute): List<Route> = listOf(search.createRoute())
        }
"""
private const val HOME_VIEW_CODE = """
        class HomeView @Inject constructor() : StrataContainerView<SearchViewState, NoEvents, NoActions>() {
            @Composable
            override fun Content(scope: ContainerScope, state: SearchViewState, actions: NoActions) = Unit
        }
"""

const val CONTAINER_MODULE_CODE = """@file:OptIn(StrataDaggerGeneratedApi::class)

package search

import dagger.BindsInstance
import dagger.Module
import dagger.Provides
import dagger.Subcomponent
import dagger.multibindings.IntoSet
import io.github.nakulov.strata.dagger.StrataDaggerGeneratedApi
import io.github.nakulov.strata.dagger.container.createPlainContainerScreen
import io.github.nakulov.strata.dagger.scope.ScreenScope
import io.github.nakulov.strata.dagger.scope.rememberInjectedScreen
import io.github.nakulov.strata.dagger.screen.RouterFactory
import io.github.nakulov.strata.dagger.screen.ScreenParts
import io.github.nakulov.strata.navigation.holder.Navigator
import io.github.nakulov.strata.navigation.screen.ScreenFactory
import io.github.nakulov.strata.navigation.screen.container
import io.github.nakulov.strata.screen.log.StrataScreenLogger
import kotlin.OptIn

@Module(includes = [HomeEntryBindings::class])
public object HomeEntryModule

@Module(subcomponents = [HomeEntryComponent::class])
internal object HomeEntryBindings {
  @Provides
  @IntoSet
  public fun provideFactory(components: HomeEntryComponent.Factory, stacks: HomeStacks): ScreenFactory<*> = container<HomeRoute>(
    stacksFunction = { route -> stacks.createStartRoutes(route) },
    stackBack = homeEntry.stackBack,
    transitions = homeEntry.transitions,
  ) { route, scope ->
    rememberInjectedScreen(
      key = "search.homeEntry",
      componentSupplier = { components.create() },
      screenFunction = { component -> createPlainContainerScreen(SearchViewModel::class, component.parts()) },
    ).Content(scope)
  }
}

@Subcomponent(modules = [HomeEntryRouterBindings::class])
@ScreenScope
internal interface HomeEntryComponent {
  public fun parts(): ScreenParts<HomeView, SearchViewModel, SearchRouter>

  @Subcomponent.Factory
  public interface Factory {
    public fun create(): HomeEntryComponent
  }
}

@Subcomponent
internal interface HomeEntryRouterComponent {
  public fun router(): SearchRouter

  @Subcomponent.Factory
  public interface Factory {
    public fun create(@BindsInstance navigator: Navigator, @BindsInstance logger: StrataScreenLogger): HomeEntryRouterComponent
  }
}

@Module(subcomponents = [HomeEntryRouterComponent::class])
internal object HomeEntryRouterBindings {
  @Provides
  public fun provideRouters(components: HomeEntryRouterComponent.Factory): RouterFactory<SearchRouter> = RouterFactory { navigator, logger -> components.create(navigator, logger).router() }
}
"""

fun makePlainContainer(): String {
    return makeContainerCode(
        code = """
        class HomeRoute : Route

        @ScreenEntry
        internal val homeEntry = createContainerEntry<HomeRoute, HomeStacks, HomeView, SearchViewModel>()
        $HOME_STACKS_CODE
        $HOME_VIEW_CODE
        $VIEW_MODEL_CODE""",
    )
}

// Данные получает View, а стеки берут маршрут параметром функции.
fun makeParamsContainer(): String {
    return makeContainerCode(
        code = """
        class HomeRoute(val title: String) : Route
        class HomeParams(val title: String)

        @ScreenEntry
        internal val homeEntry = createContainerEntry<HomeRoute, HomeStacks, HomeParams, ParamsView, SearchViewModel>(
            stackBack = StackBack.Close,
            paramsFunction = { route -> HomeParams(route.title) },
        )

        class ParamsView @Inject constructor(
            params: HomeParams,
        ) : StrataContainerView<SearchViewState, NoEvents, NoActions>() {
            @Composable
            override fun Content(scope: ContainerScope, state: SearchViewState, actions: NoActions) = Unit
        }
        $HOME_STACKS_CODE
        $VIEW_MODEL_CODE""",
    )
}

fun makeResultContainer(): String {
    return makeContainerCode(
        code = """
        class PickedItem : NavigationResult
        class HomeRoute : ResultRoute<PickedItem>

        @ScreenEntry
        internal val homeEntry = createContainerEntry<HomeRoute, HomeStacks, HomeView, SearchViewModel>()
        $HOME_STACKS_CODE
        $HOME_VIEW_CODE
        $VIEW_MODEL_CODE""",
    )
}

fun makeNoNavigationContainer(): String {
    return makeContainerCode(
        code = """
        class HomeRoute : Route

        class HomeViewModel @Inject constructor() :
            StrataViewModel<SearchViewState, NoEvents, NoActions, NoNavigationRouter>(
                features = emptyList(),
                eventClass = NoEvents::class,
            ) {
            override val viewState: StateFlow<SearchViewState> = MutableStateFlow(SearchViewState())
            override val actions: NoActions = NoActions
        }

        @ScreenEntry
        internal val homeEntry = createContainerEntry<HomeRoute, HomeStacks, HomeView, HomeViewModel>()
        $HOME_STACKS_CODE
        $HOME_VIEW_CODE""",
    )
}

// String без модуля Dagger создать не может: контейнер собирается, только если модуль подключён.
fun makeModulesContainer(): String {
    return makeContainerCode(
        code = """
        class HomeRoute : Route

        @Module
        internal object TitleModule {
            @Provides
            fun provideTitle(): String = "title"
        }

        class TitleView @Inject constructor(
            title: String,
        ) : StrataContainerView<SearchViewState, NoEvents, NoActions>() {
            @Composable
            override fun Content(scope: ContainerScope, state: SearchViewState, actions: NoActions) = Unit
        }

        @ScreenEntry(modules = [TitleModule::class])
        internal val homeEntry = createContainerEntry<HomeRoute, HomeStacks, TitleView, SearchViewModel>()
        $HOME_STACKS_CODE
        $VIEW_MODEL_CODE""",
    )
}

fun makeAliasContainer(): String {
    return makeContainerCode(
        code = """
        class HomeRoute : Route
        typealias AliasStacks = HomeStacks

        @ScreenEntry
        internal val homeEntry = createContainerEntry<HomeRoute, AliasStacks, HomeView, SearchViewModel>()
        $HOME_STACKS_CODE
        $HOME_VIEW_CODE
        $VIEW_MODEL_CODE""",
    )
}

fun makeOtherViewContainer(): String {
    return makeMistakenCode(
        code = """
        class OtherViewState : ViewState
        class HomeView @Inject constructor() : StrataContainerView<OtherViewState, NoEvents, NoActions>() {
            @Composable
            override fun Content(scope: ContainerScope, state: OtherViewState, actions: NoActions) = Unit
        }""",
    )
}

fun makeOtherViewContainerError(): List<String> {
    return listOf(
        COMPILATION_ERROR,
        "$ENTRY_PLACE: HomeView не подходит к SearchViewModel: разные состояния — OtherViewState и SearchViewState",
    )
}

fun makeScopedViewContainer(): String {
    return makeMistakenCode(code = "@ScreenScope $HOME_VIEW_CODE")
}

fun makeScopedViewContainerError(): List<String> {
    return listOf(
        COMPILATION_ERROR,
        "$ENTRY_PLACE: Убери @ScreenScope с HomeView: View переживёт поворот и останется со старыми данными",
    )
}

private fun makeContainerCode(code: String): String {
    return makeSourceCode(
        code = """
        @Module
        object ContractModule {
            @Provides
            fun provideSearch(): SearchContract = SearchContract { SearchRoute }
        }

        @Component(modules = [HomeEntryModule::class, ContractModule::class])
        interface AppComponent {
            fun screens(): Set<ScreenFactory<*>>
        }
        $code""",
    )
}

// Без компонента приложения: иначе к ошибке объявления добавилась бы ошибка Dagger о ненайденном модуле экрана.
private fun makeMistakenCode(code: String): String {
    return makeSourceCode(
        code = """$PLAIN_ENTRY
        class HomeRoute : Route
        $HOME_STACKS_CODE
        $code
        $VIEW_MODEL_CODE""",
    )
}

private fun makeSourceCode(code: String): String {
    return """
        package search

        import androidx.compose.runtime.Composable
        import dagger.Component
        import dagger.Module
        import dagger.Provides
        import io.github.nakulov.strata.dagger.container.*
        import io.github.nakulov.strata.dagger.entry.*
        import io.github.nakulov.strata.dagger.scope.ScreenScope
        import io.github.nakulov.strata.navigation.*
        import io.github.nakulov.strata.navigation.contract.*
        import io.github.nakulov.strata.navigation.screen.*
        import io.github.nakulov.strata.screen.news.*
        import io.github.nakulov.strata.screen.view.*
        import io.github.nakulov.strata.screen.viewmodel.StrataViewModel
        import javax.inject.Inject
        import kotlinx.coroutines.flow.MutableStateFlow
        import kotlinx.coroutines.flow.StateFlow
        $code

        fun interface SearchContract : ScreenContract<Unit>
    """
}
```

`strata-dagger/src/desktopTest/kotlin/io/github/nakulov/strata/dagger/entry/CreateContainerEntrySpec.kt`:

```kotlin
package io.github.nakulov.strata.dagger.entry

import io.github.nakulov.kotestkit.TestOptions
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.strata.dagger.container.ContainerStacks
import io.github.nakulov.strata.dagger.fixture.SearchContainerView
import io.github.nakulov.strata.dagger.fixture.SearchParams
import io.github.nakulov.strata.dagger.fixture.SearchRoute
import io.github.nakulov.strata.dagger.fixture.SearchViewModel
import io.github.nakulov.strata.navigation.screen.StackBack
import io.github.nakulov.strata.navigation.screen.StrataTransitions
import io.kotest.core.spec.style.BehaviorSpec

// Стеки — сам ContainerStacks: объявлению нужен только их тип.
class CreateContainerEntrySpec : BehaviorSpec({
    given(name = "контейнер без данных и настроек") {
        val entry = createContainerEntry<
            SearchRoute.Home,
            ContainerStacks<SearchRoute.Home>,
            SearchContainerView,
            SearchViewModel,
            >()
        shouldReturnTest(expected = Unit, options = TestOptions(name = "данных нет")) {
            entry.paramsFunction(SearchRoute.Home)
        }
        shouldReturnTest(expected = StackBack.ToStart, options = TestOptions(name = "«назад» — на первый стек")) {
            entry.stackBack
        }
        shouldReturnTest(expected = null, options = TestOptions(name = "переход хоста")) {
            entry.transitions
        }
    }
    given(name = "контейнер без данных со своими «назад» и переходом") {
        val entry = createContainerEntry<
            SearchRoute.Home,
            ContainerStacks<SearchRoute.Home>,
            SearchContainerView,
            SearchViewModel,
            >(stackBack = StackBack.Close, transitions = StrataTransitions.default)
        shouldReturnTest(expected = StackBack.Close, options = TestOptions(name = "«назад»")) {
            entry.stackBack
        }
        shouldReturnTest(expected = StrataTransitions.default, options = TestOptions(name = "переход")) {
            entry.transitions
        }
    }
    given(name = "контейнер с данными без настроек") {
        val entry = createContainerEntry<
            SearchRoute.Results,
            ContainerStacks<SearchRoute.Results>,
            SearchParams,
            SearchContainerView,
            SearchViewModel,
            >(paramsFunction = { route -> SearchParams(query = route.query) })
        shouldReturnTest(expected = SearchParams(query = QUERY), options = TestOptions(name = "данные из маршрута")) {
            entry.paramsFunction(SearchRoute.Results(query = QUERY))
        }
        shouldReturnTest(expected = StackBack.ToStart, options = TestOptions(name = "«назад» — на первый стек")) {
            entry.stackBack
        }
        shouldReturnTest(expected = null, options = TestOptions(name = "переход хоста")) {
            entry.transitions
        }
    }
    given(name = "контейнер с данными со своими «назад» и переходом") {
        val entry = createContainerEntry<
            SearchRoute.Results,
            ContainerStacks<SearchRoute.Results>,
            SearchParams,
            SearchContainerView,
            SearchViewModel,
            >(
            stackBack = StackBack.Close,
            transitions = StrataTransitions.default,
            paramsFunction = { route -> SearchParams(query = route.query) },
        )
        shouldReturnTest(expected = StackBack.Close, options = TestOptions(name = "«назад»")) {
            entry.stackBack
        }
        shouldReturnTest(expected = StrataTransitions.default, options = TestOptions(name = "переход")) {
            entry.transitions
        }
    }
})
```

- [x] 2. Запустить `./gradlew :strata-dagger-ksp:test --tests '*ScreenEntryProcessorSpec*' --tests '*ContainerContentReaderSpec*'` — падает: 11 случаев на сравнении ошибок сборки, например `Element differ at index: [1] expected:<…"@ScreenEntry ставится на свойство верхнего уровня, значение которого создаёт функция объявления экрана, например createScreenEntry<…>(…)"> but was:<…"@ScreenEntry ставится на свойство верхнего уровня со значением createScreenEntry<…>(…) или createCustomScreenEntry<…>(…)">`. `CreateContainerEntrySpec` в этот прогон не входит: до появления функции она не компилируется

- [x] 3. Минимальный код: объявление, чтение в модель с видом экрана, фабрика `container<…>`

`strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/code/EntryNames.kt` — правка:

```diff
@@ -16,6 +16,9 @@ internal class EntryNames(
         // Параметр, через который созданный модуль получает эту фабрику.
         const val COMPONENTS = "components"
 
+        // Параметр, через который модуль контейнера получает его стеки.
+        const val STACKS = "stacks"
+
         // Функции созданных компонентов и их фабрик: объявляются в одном файле созданного кода, вызываются в другом.
         const val CREATE = "create"
         const val PARTS = "parts"
```

`strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/code/FactoryCode.kt`:

```kotlin
package io.github.nakulov.strata.dagger.ksp.code

import com.squareup.kotlinpoet.CodeBlock
import io.github.nakulov.strata.dagger.ksp.entry.ScreenContent
import io.github.nakulov.strata.dagger.ksp.entry.ScreenEntryModel
import io.github.nakulov.strata.dagger.ksp.entry.ScreenKind

// Фабрика экрана: регистрация в навигации, а внутри — экран из компонента Dagger.
// «·» — пробел, на котором KotlinPoet не переносит строку, «⇥» и «⇤» — отступ.
internal fun createFactoryBody(entry: ScreenEntryModel): CodeBlock {
    val paramsArgument = if (entry.params == null) "" else "%entry:M.paramsFunction(route)"
    val contentArgument = if (entry.kind is ScreenKind.Container) "scope" else ""
    val format = """
        |return·${createRegistration(entry)}
        |⇥%remember:M(
        |⇥key·=·%key:S,
        |componentSupplier·=·{·${EntryNames.COMPONENTS}.${EntryNames.CREATE}($paramsArgument)·},
        |screenFunction·=·{·component·->·${createScreen(entry.content)}·},
        |⇤).Content($contentArgument)
        |⇤}
    """.trimMargin()
    return CodeBlock.builder()
        .addNamed(format, createArguments(entry))
        .build()
}

private fun createRegistration(entry: ScreenEntryModel): String {
    // Тип результата компилятор выводит сам: из ResultRoute<…> маршрута.
    val resultArgument = if (entry.isResultRoute) ",·_" else ""
    val types = "<%route:T$resultArgument>"
    return when (entry.kind) {
        is ScreenKind.Plain -> "%screen:M$types(%entry:M.presentation,·%entry:M.transitions)·{·route·->"

        is ScreenKind.Container -> """
            |%container:M$types(
            |⇥stacksFunction·=·{·route·->·${EntryNames.STACKS}.createStartRoutes(route)·},
            |stackBack·=·%entry:M.stackBack,
            |transitions·=·%entry:M.transitions,
            |⇤)·{·route,·scope·->
        """.trimMargin()
    }
}

// Свой класс экрана Dagger создаёт сам, остальные собирает из частей библиотека.
private fun createScreen(content: ScreenContent): String {
    return when (content) {
        is ScreenContent.Parts -> "%plainScreen:M(%viewModel:T::class,·component.${EntryNames.PARTS}())"
        is ScreenContent.Custom -> "component.${EntryNames.SCREEN}()"
    }
}

private fun createArguments(entry: ScreenEntryModel): Map<String, Any> {
    val property = entry.property
    val plainScreen = if (entry.kind is ScreenKind.Container) {
        StrataNames.createPlainContainerScreen
    } else {
        StrataNames.plainScreen
    }
    return mapOf(
        "screen" to StrataNames.screen,
        "container" to StrataNames.container,
        "route" to entry.route,
        "entry" to property,
        "remember" to StrataNames.rememberInjectedScreen,
        "key" to property.canonicalName,
        "plainScreen" to plainScreen,
        "viewModel" to entry.viewModel,
    )
}
```

`strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/code/ModuleCode.kt` — правка:

```diff
@@ -1,17 +1,17 @@
 package io.github.nakulov.strata.dagger.ksp.code
 
 import com.squareup.kotlinpoet.AnnotationSpec
-import com.squareup.kotlinpoet.CodeBlock
 import com.squareup.kotlinpoet.FunSpec
 import com.squareup.kotlinpoet.KModifier
+import com.squareup.kotlinpoet.ParameterSpec
 import com.squareup.kotlinpoet.ParameterizedTypeName.Companion.parameterizedBy
 import com.squareup.kotlinpoet.STAR
 import com.squareup.kotlinpoet.TypeSpec
 import dagger.Module
 import dagger.Provides
 import dagger.multibindings.IntoSet
-import io.github.nakulov.strata.dagger.ksp.entry.ScreenContent
 import io.github.nakulov.strata.dagger.ksp.entry.ScreenEntryModel
+import io.github.nakulov.strata.dagger.ksp.entry.ScreenKind
 
 // Кладёт фабрику экрана в общий набор экранов приложения.
 internal fun createBindings(entry: ScreenEntryModel, names: EntryNames): TypeSpec {
@@ -24,6 +24,7 @@ internal fun createBindings(entry: ScreenEntryModel, names: EntryNames): TypeSpe
         .addAnnotation(Provides::class)
         .addAnnotation(IntoSet::class)
         .addParameter(EntryNames.COMPONENTS, names.componentFactory)
+        .addParameters(createStacksParameters(entry.kind))
         .returns(screenFactory)
         .addCode(createFactoryBody(entry))
         .build()
@@ -34,35 +35,10 @@ internal fun createBindings(entry: ScreenEntryModel, names: EntryNames): TypeSpe
         .build()
 }
 
-// «·» — пробел, на котором KotlinPoet не переносит строку, «⇥» и «⇤» — отступ.
-private fun createFactoryBody(entry: ScreenEntryModel): CodeBlock {
-    val property = entry.property
-    // Тип результата компилятор выводит сам: из ResultRoute<…> маршрута.
-    val resultArgument = if (entry.isResultRoute) ",·_" else ""
-    val paramsArgument = if (entry.params == null) "" else "%entry:M.paramsFunction(route)"
-    val screen = when (entry.content) {
-        is ScreenContent.Parts -> "%plainScreen:M(%viewModel:T::class,·component.${EntryNames.PARTS}())"
-        is ScreenContent.Custom -> "component.${EntryNames.SCREEN}()"
+// Стеки нужны навигации раньше, чем открыт контейнер, поэтому их отдаёт граф приложения, а не компонент экрана.
+private fun createStacksParameters(kind: ScreenKind): List<ParameterSpec> {
+    return when (kind) {
+        is ScreenKind.Plain -> emptyList()
+        is ScreenKind.Container -> listOf(ParameterSpec(EntryNames.STACKS, kind.stacks))
     }
-    val format = """
-        |return·%screen:M<%route:T$resultArgument>(%entry:M.presentation,·%entry:M.transitions)·{·route·->
-        |⇥%remember:M(
-        |⇥key·=·%key:S,
-        |componentSupplier·=·{·${EntryNames.COMPONENTS}.${EntryNames.CREATE}($paramsArgument)·},
-        |screenFunction·=·{·component·->·$screen·},
-        |⇤).Content()
-        |⇤}
-    """.trimMargin()
-    val arguments = mapOf(
-        "screen" to StrataNames.screen,
-        "route" to entry.route,
-        "entry" to property,
-        "remember" to StrataNames.rememberInjectedScreen,
-        "key" to property.canonicalName,
-        "plainScreen" to StrataNames.plainScreen,
-        "viewModel" to entry.viewModel,
-    )
-    return CodeBlock.builder()
-        .addNamed(format, arguments)
-        .build()
 }
```

`strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/code/StrataNames.kt` — правка:

```diff
@@ -5,6 +5,7 @@ import com.squareup.kotlinpoet.MemberName
 import io.github.nakulov.strata.dagger.ksp.symbol.StrataTypes
 
 private const val DAGGER = "io.github.nakulov.strata.dagger"
+private const val DAGGER_CONTAINER = "$DAGGER.container"
 private const val DAGGER_SCOPE = "$DAGGER.scope"
 private const val DAGGER_SCREEN = "$DAGGER.screen"
 private const val DAGGER_STACK = "$DAGGER.stack"
@@ -35,8 +36,10 @@ internal object StrataNames {
     val routerFactory = ClassName(DAGGER_SCREEN, "RouterFactory")
     val noNavigationModule = ClassName(DAGGER_SCREEN, "NoNavigationModule")
     val plainScreen = MemberName(DAGGER_SCREEN, simpleName = "plainScreen")
+    val createPlainContainerScreen = MemberName(DAGGER_CONTAINER, simpleName = "createPlainContainerScreen")
     val screenFactory = ClassName(NAVIGATION_SCREEN, "ScreenFactory")
     val screen = MemberName(NAVIGATION_SCREEN, simpleName = "screen")
+    val container = MemberName(NAVIGATION_SCREEN, simpleName = "container")
     val navigator = ClassName(NAVIGATION_HOLDER, "Navigator")
     val logger = ClassName(SCREEN_LOG, "StrataScreenLogger")
     val noNavigationRouter = ClassName(SCREEN_NEWS, "NoNavigationRouter")
```

`strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/entry/ContainerContentReader.kt`:

```kotlin
package io.github.nakulov.strata.dagger.ksp.entry

import com.google.devtools.ksp.symbol.KSType
import com.squareup.kotlinpoet.ksp.toTypeName
import io.github.nakulov.strata.dagger.ksp.symbol.expandAlias

// Контейнер: первым объявление называет класс стеков, остальное — как у экрана, его читает contentReader.
internal class ContainerContentReader(
    private val contentReader: ContentReader,
) : ContentReader {

    override fun read(types: List<KSType>): ContentReading? {
        val stacks = types.first()
            .expandAlias()
        val reading = contentReader.read(types.drop(n = 1))
        return reading?.copy(kind = ScreenKind.Container(stacks = stacks.toTypeName()))
    }
}
```

`strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/entry/ContentReading.kt` — правка:

```diff
@@ -4,4 +4,5 @@ package io.github.nakulov.strata.dagger.ksp.entry
 internal data class ContentReading(
     val content: ScreenContent,
     val messages: List<String>,
+    val kind: ScreenKind = ScreenKind.Plain,
 )
```

`strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/entry/PartsContentReader.kt` — правка:

```diff
@@ -5,10 +5,12 @@ import com.squareup.kotlinpoet.ksp.toClassName
 import com.squareup.kotlinpoet.ksp.toTypeName
 import io.github.nakulov.strata.dagger.ksp.symbol.expandAlias
 
-// Экран без своего класса: объявление называет View и ViewModel.
-internal class PartsContentReader : ContentReader {
+// Экран без своего класса: объявление называет View и ViewModel. viewBase — базовый класс View: у контейнера он свой.
+internal class PartsContentReader(
+    viewBase: String,
+) : ContentReader {
 
-    private val typesReader = ScreenTypesReader()
+    private val typesReader = ScreenTypesReader(viewBase)
     private val mistakes = EntryMistakes()
 
     override fun read(types: List<KSType>): ContentReading? {
```

`strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/entry/ScreenEntryModel.kt` — правка:

```diff
@@ -12,6 +12,7 @@ internal data class ScreenEntryModel(
     val isResultRoute: Boolean,
     // Тот же маршрут для поиска повторов: класс без параметров типа.
     val routeEntry: RouteEntry,
+    val kind: ScreenKind,
     val content: ScreenContent,
     // Модули Dagger, которые пользователь подключил только к этому экрану.
     val modules: List<ClassName>,
```

`strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/entry/ScreenEntryReader.kt` — правка:

```diff
@@ -17,21 +17,25 @@ import io.github.nakulov.strata.dagger.ksp.symbol.toMemberName
 
 private const val SCREEN_DECLARATION = "io.github.nakulov.strata.dagger.entry.ScreenDeclaration"
 private const val CUSTOM_SCREEN_DECLARATION = "io.github.nakulov.strata.dagger.entry.CustomScreenDeclaration"
+private const val CONTAINER_DECLARATION = "io.github.nakulov.strata.dagger.entry.ContainerDeclaration"
+private const val VIEW = "io.github.nakulov.strata.screen.view.StrataView"
+private const val CONTAINER_VIEW = "io.github.nakulov.strata.screen.view.StrataContainerView"
 private const val RESULT_ROUTE = "io.github.nakulov.strata.navigation.ResultRoute"
-private const val NOT_SCREEN_ENTRY = "@ScreenEntry ставится на свойство верхнего уровня со значением " +
-    "createScreenEntry<…>(…) или createCustomScreenEntry<…>(…)"
+private const val NOT_SCREEN_ENTRY = "@ScreenEntry ставится на свойство верхнего уровня, значение которого создаёт " +
+    "функция объявления экрана, например createScreenEntry<…>(…)"
 private const val PRIVATE_ENTRY = "Объявление экрана не может быть private: сделай его internal"
 
-// Маршрут и данные: они есть у обеих форм объявления и стоят первыми.
+// Маршрут и данные: они есть у всех форм объявления и стоят первыми.
 private const val COMMON_ARGUMENTS = 2
 
-// Читает объявление экрана в модель: `createScreenEntry<…>(…)` или `createCustomScreenEntry<…>(…)`.
+// Читает объявление экрана в модель. Форму объявления называет класс его значения.
 internal class ScreenEntryReader {
 
     private val modulesReader = EntryModulesReader()
     private val contentReaders = mapOf(
-        SCREEN_DECLARATION to PartsContentReader(),
+        SCREEN_DECLARATION to PartsContentReader(VIEW),
         CUSTOM_SCREEN_DECLARATION to CustomContentReader(),
+        CONTAINER_DECLARATION to ContainerContentReader(PartsContentReader(CONTAINER_VIEW)),
     )
 
     fun read(property: KSPropertyDeclaration): EntryReading {
@@ -50,7 +54,7 @@ internal class ScreenEntryReader {
             val entry = createModel(
                 property = property,
                 arguments = arguments,
-                content = reading.content,
+                reading = reading,
                 modules = modules,
             )
             EntryReading.Ready(entry = entry)
@@ -68,7 +72,7 @@ internal class ScreenEntryReader {
     private fun createModel(
         property: KSPropertyDeclaration,
         arguments: List<KSType>,
-        content: ScreenContent,
+        reading: ContentReading,
         modules: List<ClassName>,
     ): ScreenEntryModel {
         val route = arguments.first()
@@ -79,7 +83,8 @@ internal class ScreenEntryReader {
             route = route.toTypeName(),
             isResultRoute = (route.declaration as KSClassDeclaration).findSuperClass(RESULT_ROUTE) != null,
             routeEntry = RouteEntry(route = route.toClassName(), entry = name.canonicalName),
-            content = content,
+            kind = reading.kind,
+            content = reading.content,
             modules = modules,
             params = arguments[1].toTypeName()
                 .takeIf { type -> type != UNIT },
```

`strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/entry/ScreenKind.kt`:

```kotlin
package io.github.nakulov.strata.dagger.ksp.entry

import com.squareup.kotlinpoet.TypeName

// Чем экран объявлен для навигации: от этого зависит только его фабрика. Содержимое — в ScreenContent.
internal sealed interface ScreenKind {

    data object Plain : ScreenKind

    // Экран, внутри которого открываются другие: stacks — класс, который называет их первые экраны.
    data class Container(
        val stacks: TypeName,
    ) : ScreenKind
}
```

`strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/entry/ScreenTypesReader.kt` — правка:

```diff
@@ -8,20 +8,23 @@ import io.github.nakulov.strata.dagger.ksp.symbol.findSuperClass
 import io.github.nakulov.strata.dagger.ksp.symbol.getFunction
 import io.github.nakulov.strata.dagger.ksp.symbol.isUnresolved
 
-private const val VIEW = "io.github.nakulov.strata.screen.view.StrataView"
+// Последние параметры Content у любой View: состояние и действия. У контейнера перед ними его область.
+private const val CONTENT_TYPES = 2
 
 // Типы известны только базовым классам Strata: это параметры их функций и типы свойств, увиденные из класса экрана.
 // Так параметры типа промежуточных базовых классов подставляет сам KSP. Ищутся члены самого базового класса: у класса
-// экрана могут быть свои с тем же именем.
-internal class ScreenTypesReader {
+// экрана могут быть свои с тем же именем. viewBase — базовый класс View.
+internal class ScreenTypesReader(
+    private val viewBase: String,
+) {
 
     // null — базовый класс или один из типов ещё не найден.
     fun read(view: KSType, viewModel: KSType): ScreenTypes? {
-        val viewBase = findBase(view, VIEW)
+        val viewBaseClass = findBase(view, viewBase)
         val viewModelBase = findBase(viewModel, StrataTypes.VIEW_MODEL)
-        if (viewBase == null || viewModelBase == null) return null
+        if (viewBaseClass == null || viewModelBase == null) return null
         val types = ScreenTypes(
-            view = readView(view, viewBase),
+            view = readView(view, viewBaseClass),
             viewModel = readViewModel(viewModel, viewModelBase),
             router = readParameters(
                 viewModel,
@@ -38,6 +41,7 @@ internal class ScreenTypesReader {
             base,
             name = "Content",
         )
+            .takeLast(CONTENT_TYPES)
         val event = readParameters(
             view,
             base,
```

`strata-dagger/src/commonMain/kotlin/io/github/nakulov/strata/dagger/entry/ContainerDeclaration.kt`:

```kotlin
package io.github.nakulov.strata.dagger.entry

import io.github.nakulov.strata.dagger.container.ContainerStacks
import io.github.nakulov.strata.navigation.Route
import io.github.nakulov.strata.navigation.screen.StackBack
import io.github.nakulov.strata.navigation.screen.StrataTransitions
import io.github.nakulov.strata.screen.view.StrataContainerView
import io.github.nakulov.strata.screen.viewmodel.StrataViewModel

/**
 * Объявление контейнера говорит, какой маршрут его открывает, какие в нём стеки и из чего он состоит. Создаётся
 * функцией [createContainerEntry].
 *
 * @param R маршрут контейнера
 * @param P данные, которые контейнер получает при открытии; `Unit` — данных нет
 * @param S стеки контейнера
 * @param V View контейнера
 * @param VM ViewModel контейнера
 * @property stackBack куда ведёт «назад» с первого экрана не первого стека
 * @property transitions переход контейнера; `null` — переход хоста
 * @property paramsFunction строит данные контейнера по маршруту
 */
public class ContainerDeclaration<
    R : Route,
    P : Any,
    S : ContainerStacks<R>,
    V : StrataContainerView<*, *, *>,
    VM : StrataViewModel<*, *, *, *>,
    > internal constructor(
    public val stackBack: StackBack,
    public val transitions: StrataTransitions?,
    public val paramsFunction: (R) -> P,
)
```

`strata-dagger/src/commonMain/kotlin/io/github/nakulov/strata/dagger/entry/CreateContainerEntry.kt`:

````kotlin
package io.github.nakulov.strata.dagger.entry

import io.github.nakulov.strata.dagger.container.ContainerStacks
import io.github.nakulov.strata.navigation.Route
import io.github.nakulov.strata.navigation.screen.StackBack
import io.github.nakulov.strata.navigation.screen.StrataTransitions
import io.github.nakulov.strata.screen.view.StrataContainerView
import io.github.nakulov.strata.screen.viewmodel.StrataViewModel

/**
 * Объявляет контейнер, которому при открытии не нужны данные: экран, внутри которого открываются другие экраны.
 *
 * ### Когда
 * Нужны вкладки с общей панелью, список разделов или мастер. Экраны внутри контейнера объявляются отдельно.
 *
 * ### Пример
 * ```
 * @ScreenEntry
 * internal val homeEntry = createContainerEntry<HomeRoute, HomeStacks, HomeView, HomeViewModel>()
 * ```
 *
 * @param R маршрут контейнера, класс с `@Serializable`
 * @param S стеки контейнера, класс с `@Inject`
 * @param V View контейнера, класс с `@Inject`
 * @param VM ViewModel контейнера, класс с `@Inject`
 * @param stackBack куда ведёт «назад» с первого экрана не первого стека; по умолчанию — на первый стек
 * @param transitions переход, с которым контейнер открывается, закрывается и ведётся жестом «назад»; `null` — переход
 * хоста
 * @return объявление для [ScreenEntry]
 */
public fun <
    R : Route,
    S : ContainerStacks<R>,
    V : StrataContainerView<*, *, *>,
    VM : StrataViewModel<*, *, *, *>,
    > createContainerEntry(
    stackBack: StackBack = StackBack.ToStart,
    transitions: StrataTransitions? = null,
): ContainerDeclaration<R, Unit, S, V, VM> {
    return ContainerDeclaration(
        stackBack,
        transitions,
        paramsFunction = { _ -> },
    )
}

/**
 * Объявляет контейнер, который при открытии получает данные [P].
 *
 * ### Когда
 * Контейнеру нужно то, что указано в его маршруте. View, ViewModel и фичи контейнера получают [P] через `@Inject`, а
 * сам маршрут им не виден. Стеки [P] не получают: они созданы раньше, маршрут им передаёт `createStartRoutes`.
 *
 * ### Как работает
 * [paramsFunction] вызывается, когда контейнер открывается, и ещё раз — после убийства процесса. Поэтому результат
 * должен зависеть только от маршрута.
 *
 * ### Пример
 * ```
 * @ScreenEntry
 * internal val filterEntry =
 *     createContainerEntry<FilterRoute, FilterStacks, FilterParams, FilterView, FilterViewModel>(
 *         paramsFunction = { route -> FilterParams(route.category) },
 *     )
 * ```
 *
 * @param R маршрут контейнера, класс с `@Serializable`
 * @param S стеки контейнера, класс с `@Inject`
 * @param P данные контейнера; свой класс, а не `String`: Dagger различает зависимости по типу
 * @param V View контейнера, класс с `@Inject`
 * @param VM ViewModel контейнера, класс с `@Inject`
 * @param stackBack куда ведёт «назад» с первого экрана не первого стека; по умолчанию — на первый стек
 * @param transitions переход, с которым контейнер открывается, закрывается и ведётся жестом «назад»; `null` — переход
 * хоста
 * @param paramsFunction строит данные контейнера по маршруту
 * @return объявление для [ScreenEntry]
 */
public fun <
    R : Route,
    S : ContainerStacks<R>,
    P : Any,
    V : StrataContainerView<*, *, *>,
    VM : StrataViewModel<*, *, *, *>,
    > createContainerEntry(
    stackBack: StackBack = StackBack.ToStart,
    transitions: StrataTransitions? = null,
    paramsFunction: (R) -> P,
): ContainerDeclaration<R, P, S, V, VM> {
    return ContainerDeclaration(
        stackBack,
        transitions,
        paramsFunction,
    )
}
````

`strata-dagger/src/commonMain/kotlin/io/github/nakulov/strata/dagger/entry/ScreenEntry.kt` — правка:

```diff
@@ -6,9 +6,9 @@ import kotlin.reflect.KClass
  * Помечает объявление экрана. По нему `strata-dagger-ksp` создаёт модуль Dagger, который открывает экран.
  *
  * ### Как работает
- * Ставится на свойство верхнего уровня, значение которого — [createScreenEntry] или [createCustomScreenEntry]. Имя
- * модуля — из имени свойства: `searchEntry` → `SearchEntryModule`. В компонент приложения с `@StrataApp` модуль
- * попадает сам.
+ * Ставится на свойство верхнего уровня. Его значение создаёт функция объявления: [createScreenEntry] для экрана,
+ * [createContainerEntry] для контейнера, [createCustomScreenEntry] для экрана со своим классом. Имя модуля — из имени
+ * свойства: `searchEntry` → `SearchEntryModule`. В компонент приложения с `@StrataApp` модуль попадает сам.
  *
  * Объекты из [modules] видит только этот экран: его View, ViewModel, Router и свой класс. Созданный модулем объект
  * с `@ScreenScope` живёт, пока экран есть в стеке. Тот же модуль у другого экрана создаст свои объекты.
```

- [x] 4. Запустить `./gradlew :strata-dagger:desktopTest --tests '*CreateContainerEntrySpec*' :strata-dagger-ksp:test --tests '*ScreenEntryProcessorSpec*' --tests '*ContainerContentReaderSpec*'` — `BUILD SUCCESSFUL`

- [x] 5. Обновить дамп API отдельной командой: в одной сборке с `check` она падает. Запустить `./gradlew :strata-dagger:updateLegacyAbi` — `BUILD SUCCESSFUL`, изменены оба файла `strata-dagger/api/*/strata-dagger.api`

- [x] 6. Проверки языка: запустить `./gradlew :strata-dagger:check :strata-dagger-ksp:check` — `BUILD SUCCESSFUL`

- [x] 7. Коммит «Объявить контейнер через createContainerEntry» — тест и код вместе

### Приёмка
- [x] Запустить `./gradlew build` — `BUILD SUCCESSFUL`, код выхода 0
- [x] Объявление `createContainerEntry<R, S, V, VM>()` даёт рабочий модуль — `ContainerContentReaderSpec`
- [x] `stackBack` — параметр объявления рядом с `transitions`, по умолчанию `StackBack.ToStart`
- [x] Созданный код обычных экранов не изменился: прежние спеки процессора зелёные

## PR 3: Контейнер берёт стеки из графа приложения
**Объём:** UI-тест `strata-dagger` и раздел README; ≈ 10 файлов

### Задача 3: контейнер с двумя стеками на настоящем графе Dagger
- Изменить: `strata-dagger/README.md:109` — раздел «Контейнер»
- Изменить: `strata-dagger/src/desktopTest/kotlin/io/github/nakulov/strata/dagger/entry/CreateContainerEntrySpec.kt:2` — контейнер в графе: стеки, показ, пересоздание
- Создать: `strata-dagger/src/desktopTest/kotlin/io/github/nakulov/strata/dagger/entry/CreateContainerEntrySpecData.kt` — заголовок контейнера
- Изменить: `strata-dagger/src/desktopTest/kotlin/io/github/nakulov/strata/dagger/fixture/SearchRoute.kt:13` — маршрут контейнера для тестов
- Создать: `strata-dagger/src/desktopTest/kotlin/io/github/nakulov/strata/dagger/graph/overview/CreateResultsContract.kt` — контракт экрана внутри контейнера
- Создать: `strata-dagger/src/desktopTest/kotlin/io/github/nakulov/strata/dagger/graph/overview/OverviewEntry.kt` — объявление контейнера
- Создать: `strata-dagger/src/desktopTest/kotlin/io/github/nakulov/strata/dagger/graph/overview/OverviewStacks.kt` — стеки контейнера из контракта
- Создать: `strata-dagger/src/desktopTest/kotlin/io/github/nakulov/strata/dagger/graph/overview/OverviewView.kt` — View контейнера
- Создать: `strata-dagger/src/desktopTest/kotlin/io/github/nakulov/strata/dagger/graph/overview/OverviewViewModel.kt` — ViewModel контейнера
- Создать: `strata-dagger/src/desktopTest/kotlin/io/github/nakulov/strata/dagger/graph/overview/ResultsContract.kt` — контракт, который получает класс стеков

- [x] 1. Тест: `OverviewStacks` получает контракт через `@Inject`, стек из контракта открывается под заголовком контейнера; после возврата на контейнер ViewModel прежняя, View и Router новые

`strata-dagger/src/desktopTest/kotlin/io/github/nakulov/strata/dagger/entry/CreateContainerEntrySpec.kt` — правка:

```diff
@@ -1,18 +1,91 @@
 package io.github.nakulov.strata.dagger.entry
 
+import androidx.compose.ui.test.ExperimentalTestApi
+import androidx.compose.ui.test.assertIsDisplayed
+import androidx.compose.ui.test.onNodeWithText
+import androidx.compose.ui.test.runComposeUiTest
 import io.github.nakulov.kotestkit.TestOptions
 import io.github.nakulov.kotestkit.shouldReturnTest
+import io.github.nakulov.kotestkit.then
+import io.github.nakulov.kotestkit.`when`
 import io.github.nakulov.strata.dagger.container.ContainerStacks
 import io.github.nakulov.strata.dagger.fixture.SearchContainerView
 import io.github.nakulov.strata.dagger.fixture.SearchParams
 import io.github.nakulov.strata.dagger.fixture.SearchRoute
 import io.github.nakulov.strata.dagger.fixture.SearchViewModel
+import io.github.nakulov.strata.dagger.graph.PartsProbe
+import io.github.nakulov.strata.dagger.graph.ROUTER_PART
+import io.github.nakulov.strata.dagger.graph.SESSION_PART
+import io.github.nakulov.strata.dagger.graph.VIEW_MODEL_PART
+import io.github.nakulov.strata.dagger.graph.VIEW_PART
+import io.github.nakulov.strata.dagger.graph.makeResultsHolder
+import io.github.nakulov.strata.dagger.graph.makeResultsRoute
+import io.github.nakulov.strata.navigation.command.NavigationCommand
+import io.github.nakulov.strata.navigation.host.StrataNavHost
 import io.github.nakulov.strata.navigation.screen.StackBack
 import io.github.nakulov.strata.navigation.screen.StrataTransitions
+import io.kotest.core.spec.IsolationMode
 import io.kotest.core.spec.style.BehaviorSpec
+import io.mockk.mockk
+import io.mockk.verifySequence
+import kotlinx.coroutines.Dispatchers
+import kotlinx.coroutines.ExperimentalCoroutinesApi
+import kotlinx.coroutines.test.UnconfinedTestDispatcher
+import kotlinx.coroutines.test.resetMain
+import kotlinx.coroutines.test.setMain
 
-// Стеки — сам ContainerStacks: объявлению нужен только их тип.
+// Значения объявления: стеки — сам ContainerStacks, нужен только их тип. Показ — overviewEntry, как у пользователя:
+// объявление → созданный модуль → компонент приложения.
+@OptIn(ExperimentalTestApi::class, ExperimentalCoroutinesApi::class)
 class CreateContainerEntrySpec : BehaviorSpec({
+    isolationMode = IsolationMode.InstancePerRoot
+    Dispatchers.setMain(UnconfinedTestDispatcher())
+    afterSpec { Dispatchers.resetMain() }
+
+    val probe = mockk<PartsProbe>(relaxUnitFun = true)
+    val holder = makeResultsHolder(probe, logger = mockk(relaxUnitFun = true))
+
+    given(name = "контейнер открыт, выбран стек из контракта") {
+        val results = makeResultsRoute()
+        `when` {
+            runComposeUiTest {
+                setContent { StrataNavHost(holder) }
+                holder.execute(NavigationCommand.Push(route = SearchRoute.Overview))
+                waitForIdle()
+                holder.execute(NavigationCommand.SelectStack(stack = results))
+                waitForIdle()
+                then(name = "под заголовком контейнера — экран этого стека") {
+                    onNodeWithText(OVERVIEW_TITLE).assertIsDisplayed()
+                    onNodeWithText(results.query).assertIsDisplayed()
+                }
+            }
+        }
+    }
+    given(name = "контейнер снова в композиции: переход на другой экран и возврат") {
+        `when` {
+            runComposeUiTest {
+                setContent { StrataNavHost(holder) }
+                holder.execute(NavigationCommand.Push(route = SearchRoute.Overview))
+                waitForIdle()
+                holder.execute(NavigationCommand.Push(route = SearchRoute.Home))
+                waitForIdle()
+                holder.back()
+                waitForIdle()
+            }
+            then {
+                // Общий объект и ViewModel прежние, View и Router новые — как у экрана в ResultsEntrySpec.
+                verifySequence {
+                    probe.onCreated(SESSION_PART)
+                    probe.onCreated(VIEW_PART)
+                    probe.onCreated(VIEW_MODEL_PART)
+                    probe.onCreated(ROUTER_PART)
+                    probe.onCreated(ROUTER_PART)
+                    probe.onCreated(VIEW_PART)
+                    probe.onCreated(ROUTER_PART)
+                }
+            }
+        }
+    }
     given(name = "контейнер без данных и настроек") {
         val entry = createContainerEntry<
             SearchRoute.Home,
```

`strata-dagger/src/desktopTest/kotlin/io/github/nakulov/strata/dagger/entry/CreateContainerEntrySpecData.kt`:

```kotlin
package io.github.nakulov.strata.dagger.entry

const val OVERVIEW_TITLE = "Обзор"
```

`strata-dagger/src/desktopTest/kotlin/io/github/nakulov/strata/dagger/fixture/SearchRoute.kt` — правка:

```diff
@@ -11,6 +11,11 @@ sealed interface SearchRoute : Route {
     @SerialName("home")
     data object Home : SearchRoute
 
+    // Контейнер.
+    @Serializable
+    @SerialName("overview")
+    data object Overview : SearchRoute
+
     @Serializable
     @SerialName("results")
     data class Results(
```

`strata-dagger/src/desktopTest/kotlin/io/github/nakulov/strata/dagger/graph/overview/CreateResultsContract.kt`:

```kotlin
package io.github.nakulov.strata.dagger.graph.overview

import io.github.nakulov.strata.dagger.contract.ContractEntry
import io.github.nakulov.strata.dagger.fixture.SearchRoute

@ContractEntry
internal fun createResultsContract(): ResultsContract {
    return ResultsContract { query -> SearchRoute.Results(query = query) }
}
```

`strata-dagger/src/desktopTest/kotlin/io/github/nakulov/strata/dagger/graph/overview/OverviewEntry.kt`:

```kotlin
package io.github.nakulov.strata.dagger.graph.overview

import io.github.nakulov.strata.dagger.entry.ScreenEntry
import io.github.nakulov.strata.dagger.entry.createContainerEntry
import io.github.nakulov.strata.dagger.fixture.SearchRoute

@ScreenEntry
internal val overviewEntry =
    createContainerEntry<SearchRoute.Overview, OverviewStacks, OverviewView, OverviewViewModel>()
```

`strata-dagger/src/desktopTest/kotlin/io/github/nakulov/strata/dagger/graph/overview/OverviewStacks.kt`:

```kotlin
package io.github.nakulov.strata.dagger.graph.overview

import io.github.nakulov.strata.dagger.container.ContainerStacks
import io.github.nakulov.strata.dagger.fixture.SearchRoute
import io.github.nakulov.strata.dagger.graph.QUERY
import io.github.nakulov.strata.navigation.Route
import javax.inject.Inject

class OverviewStacks
@Inject constructor(
    private val results: ResultsContract,
) : ContainerStacks<SearchRoute.Overview> {

    override fun createStartRoutes(route: SearchRoute.Overview): List<Route> {
        return listOf(SearchRoute.Home, results.createRoute(QUERY))
    }
}
```

`strata-dagger/src/desktopTest/kotlin/io/github/nakulov/strata/dagger/graph/overview/OverviewView.kt`:

```kotlin
package io.github.nakulov.strata.dagger.graph.overview

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import io.github.nakulov.strata.dagger.fixture.SearchViewState
import io.github.nakulov.strata.dagger.graph.ResultsSession
import io.github.nakulov.strata.dagger.graph.VIEW_PART
import io.github.nakulov.strata.navigation.screen.ContainerScope
import io.github.nakulov.strata.screen.news.NoEvents
import io.github.nakulov.strata.screen.view.NoActions
import io.github.nakulov.strata.screen.view.StrataContainerView
import javax.inject.Inject

// Заголовок контейнера, под ним — экран активного стека.
class OverviewView
@Inject constructor(
    session: ResultsSession,
) : StrataContainerView<SearchViewState, NoEvents, NoActions>() {

    init {
        session.addPart(VIEW_PART)
    }

    @Composable
    override fun Content(
        scope: ContainerScope,
        state: SearchViewState,
        actions: NoActions,
    ) {
        Column {
            BasicText(text = state.query)
            scope.Content()
        }
    }
}
```

`strata-dagger/src/desktopTest/kotlin/io/github/nakulov/strata/dagger/graph/overview/OverviewViewModel.kt`:

```kotlin
package io.github.nakulov.strata.dagger.graph.overview

import io.github.nakulov.strata.dagger.entry.OVERVIEW_TITLE
import io.github.nakulov.strata.dagger.fixture.SearchViewState
import io.github.nakulov.strata.dagger.graph.ResultsRouter
import io.github.nakulov.strata.dagger.graph.ResultsSession
import io.github.nakulov.strata.dagger.graph.VIEW_MODEL_PART
import io.github.nakulov.strata.screen.news.NoEvents
import io.github.nakulov.strata.screen.view.NoActions
import io.github.nakulov.strata.screen.viewmodel.StrataViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject

class OverviewViewModel
@Inject constructor(
    session: ResultsSession,
) : StrataViewModel<SearchViewState, NoEvents, NoActions, ResultsRouter>(
    features = emptyList(),
    eventClass = NoEvents::class,
) {

    override val viewState: StateFlow<SearchViewState> = MutableStateFlow(SearchViewState(query = OVERVIEW_TITLE))

    override val actions: NoActions = NoActions

    init {
        session.addPart(VIEW_MODEL_PART)
    }
}
```

`strata-dagger/src/desktopTest/kotlin/io/github/nakulov/strata/dagger/graph/overview/ResultsContract.kt`:

```kotlin
package io.github.nakulov.strata.dagger.graph.overview

import io.github.nakulov.strata.navigation.contract.ScreenContract

// Вход — запрос. Маршрут результатов контейнер узнаёт только отсюда, как из чужого модуля.
fun interface ResultsContract : ScreenContract<String>
```

- [x] 2. Минимальный код: раздел README «Контейнер»: стеки, данные, `stackBack`, ограничения `HomeStacks`

`strata-dagger/README.md` — правка:

````diff
@@ -107,6 +107,40 @@ internal val searchEntry = createCustomScreenEntry<SearchRoute, SearchScreen>()
   ViewModel. Код в `init` может сработать несколько раз.
 - Базовых классов может быть несколько. `@Inject` нужен только последнему, базовые — `abstract`.
 
+## Контейнер
+
+Контейнер — экран, внутри которого открываются другие экраны: вкладки с общей панелью, список разделов, мастер. Внутри
+один или несколько стеков, и с какого экрана начинается каждый, говорит класс стеков:
+
+```kotlin
+class HomeStacks
+@Inject constructor(
+    private val search: SearchContract,
+    private val favorites: FavoritesContract,
+) : ContainerStacks<HomeRoute> {
+
+    override fun createStartRoutes(route: HomeRoute): List<Route> {
+        return listOf(search.createRoute(), favorites.createRoute())
+    }
+}
+
+@ScreenEntry
+internal val homeEntry = createContainerEntry<HomeRoute, HomeStacks, HomeView, HomeViewModel>()
+```
+
+`HomeView` наследует `StrataContainerView`: рисует панель, а экран активного стека показывает там, где вызван
+`scope.Content()`. Экраны внутри контейнера объявляются как обычно, в своих модулях. Их маршруты контейнер узнаёт из
+[контрактов](#контракты).
+
+- `HomeStacks` создаётся раньше контейнера и видит только граф приложения: ни данных из `paramsFunction`, ни модулей из
+  `@ScreenEntry`. Маршрут контейнера приходит параметром.
+- Состояние в `HomeStacks` не храни: у навигации и у фичи, которая получила его через `@Inject`, объекты разные.
+- Данные из маршрута — третьим типом, после стеков, и `paramsFunction`.
+- `stackBack` говорит, куда ведёт «назад» с первого экрана не первого стека: на первый стек (`StackBack.ToStart`, так по
+  умолчанию) или закрывает контейнер (`StackBack.Close`).
+- После убийства процесса стеки восстанавливаются сами, `HomeStacks` не спрашивают. Поэтому после обновления приложения
+  восстановленный контейнер показывает прежний состав стеков, пока его не закроют.
+
 ## Модули экрана
 
 Зависимость, которую Dagger не создаст сам, отдаёт модуль. Если она нужна одному экрану, назови модуль в объявлении:
@@ -220,7 +254,7 @@ interface SearchTestComponent {
 
 | Ошибка                                              | Что исправить                                                         |
 |-----------------------------------------------------|-----------------------------------------------------------------------|
-| `@ScreenEntry ставится на свойство верхнего уровня` | вынеси объявление из класса; его значение — `createScreenEntry<…>(…)` или `createCustomScreenEntry<…>(…)` |
+| `@ScreenEntry ставится на свойство верхнего уровня` | вынеси объявление из класса; его значение создаёт функция, например `createScreenEntry<…>(…)` |
 | `Объявление экрана не может быть private`           | сделай его `internal`: его читает созданный код                       |
 | `SearchView не подходит к SearchViewModel`          | укажи View и ViewModel одни и те же состояние, события и действия     |
 | `Убери @ScreenScope с SearchView`                   | убери аннотацию: View создаётся заново при каждом повороте            |
````

- [x] 3. Запустить `./gradlew :strata-dagger:desktopTest --tests '*CreateContainerEntrySpec*'` — `BUILD SUCCESSFUL`

- [x] 4. Проверки языка: запустить `./gradlew :strata-dagger:check` — `BUILD SUCCESSFUL`

- [x] 5. Коммит «Проверить контейнер в графе приложения и описать в README» — тест и код вместе

### Приёмка
- [x] Запустить `./gradlew build` — `BUILD SUCCESSFUL`, код выхода 0
- [x] Класс стеков получает контракт другого экрана из Dagger — `CreateContainerEntrySpec`
- [x] README называет ограничения `HomeStacks`: видит только граф приложения, состояние не хранит, состав стеков после обновления

## PR 4: Контейнер объявляется со своим классом
**Объём:** `strata-dagger/entry`, чтение своего класса в процессоре, README; ≈ 19 файлов

### Задача 4: функция `createCustomContainerEntry`
- Изменить: `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/entry/CustomContentReader.kt:7` — базовый класс экрана параметром
- Изменить: `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/entry/CustomScreenTypesReader.kt:7` — поиск типов от переданного базового класса
- Изменить: `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/entry/ScreenEntryReader.kt:11` — форма объявления контейнера со своим классом
- Изменить: `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/forgotten/ForgottenScreens.kt:22` — базовый класс экрана — явно
- Изменить: `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/symbol/StrataTypes.kt:9` — имя `InjectedContainerScreen`
- Изменить: `strata-dagger-ksp/src/test/kotlin/io/github/nakulov/strata/dagger/ksp/entry/CustomContentReaderSpec.kt:25` — созданный код и ошибки своего класса контейнера
- Изменить: `strata-dagger-ksp/src/test/kotlin/io/github/nakulov/strata/dagger/ksp/entry/CustomContentReaderSpecData.kt:2` — исходники контейнеров и ожидаемый код
- Изменить: `strata-dagger/README.md:143` — свой класс контейнера
- Изменить: `strata-dagger/api/android/strata-dagger.api` — дамп публичного API для Android, порождает команда
- Изменить: `strata-dagger/api/desktop/strata-dagger.api` — дамп публичного API для desktop, порождает команда
- Создать: `strata-dagger/src/commonMain/kotlin/io/github/nakulov/strata/dagger/entry/CreateCustomContainerEntry.kt` — функции `createCustomContainerEntry` — с данными и без
- Создать: `strata-dagger/src/commonMain/kotlin/io/github/nakulov/strata/dagger/entry/CustomContainerDeclaration.kt` — значение объявления контейнера со своим классом
- Изменить: `strata-dagger/src/commonMain/kotlin/io/github/nakulov/strata/dagger/entry/ScreenEntry.kt:10` — KDoc: ещё одна функция объявления
- Создать: `strata-dagger/src/desktopTest/kotlin/io/github/nakulov/strata/dagger/entry/CreateCustomContainerEntrySpec.kt` — значения объявления и свой класс в графе приложения
- Изменить: `strata-dagger/src/desktopTest/kotlin/io/github/nakulov/strata/dagger/fixture/SearchRoute.kt:18` — маршрут контейнера со своим классом
- Создать: `strata-dagger/src/desktopTest/kotlin/io/github/nakulov/strata/dagger/graph/sections/AppContainerScreen.kt` — базовый класс контейнеров пользователя
- Создать: `strata-dagger/src/desktopTest/kotlin/io/github/nakulov/strata/dagger/graph/sections/SectionsEntry.kt` — объявление контейнера со своим классом
- Создать: `strata-dagger/src/desktopTest/kotlin/io/github/nakulov/strata/dagger/graph/sections/SectionsScreen.kt` — свой класс контейнера
- Создать: `strata-dagger/src/desktopTest/kotlin/io/github/nakulov/strata/dagger/graph/sections/SectionsStacks.kt` — стеки этого контейнера

- [x] 1. Тест: свой класс контейнера с данными, с результатом, с базовым классом пользователя; `@ScreenScope` и забытый `@Inject` на нём; после возврата на контейнер ViewModel прежняя; значения объявления

`strata-dagger-ksp/src/test/kotlin/io/github/nakulov/strata/dagger/ksp/entry/CustomContentReaderSpec.kt` — правка:

```diff
@@ -23,6 +23,43 @@ class CustomContentReaderSpec : BehaviorSpec({
         shouldReturnTest(expected = makeCompiled()) { compileEntry(SCREEN_CODE, code).outcome }
     }
 
+    withGivens(
+        nameFn = { case -> "свой класс контейнера: ${case.arg1}" },
+        case(
+            arg1 = "без данных",
+            arg2 = makeCustomContainer(),
+            arg3 = makeCompiled(),
+        ),
+        case(
+            arg1 = "с данными из маршрута",
+            arg2 = makeParamsCustomContainer(),
+            arg3 = makeCompiled(),
+        ),
+        case(
+            arg1 = "с результатом",
+            arg2 = makeResultCustomContainer(),
+            arg3 = makeCompiled(),
+        ),
+        case(
+            arg1 = "через базовый класс",
+            arg2 = makeBaseCustomContainer(),
+            arg3 = makeCompiled(),
+        ),
+        // Проверка класса та же, что у экрана: здесь — что контейнер через неё проходит.
+        case(
+            arg1 = "без @Inject",
+            arg2 = makeManualContainer(),
+            arg3 = makeManualContainerError(),
+        ),
+        case(
+            arg1 = "с @ScreenScope",
+            arg2 = makeScopedContainer(),
+            arg3 = makeScopedContainerError(),
+        ),
+    ) { _, code, expected ->
+        shouldReturnTest(expected) { compileEntry(SCREEN_CODE, code).outcome }
+    }
+
     given(name = "экран без данных") {
         val compiled = compileEntry(SCREEN_CODE, makeCustomScreen())
         shouldReturnTest(expected = makeCompiled(), options = TestOptions(name = "собирается с Dagger")) {
```

`strata-dagger-ksp/src/test/kotlin/io/github/nakulov/strata/dagger/ksp/entry/CustomContentReaderSpecData.kt` — правка:

```diff
@@ -1,5 +1,6 @@
 package io.github.nakulov.strata.dagger.ksp.entry
 
+import io.github.nakulov.strata.dagger.ksp.COMPILATION_ERROR
 import io.github.nakulov.strata.dagger.ksp.VIEW_MODEL_CODE
 
 private const val SEARCH_MODULE = "SearchEntryModule::class"
@@ -18,6 +19,23 @@ private const val SEARCH_SCREEN_CODE = """
         )
 """
 
+// Первая строка кода случая в makeContainerCode.
+private const val CONTAINER_PLACE = "Source1.kt:18"
+private const val CONTAINER_ROUTE_CODE = "class HomeRoute : Route"
+private const val CONTAINER_ENTRY =
+    "@ScreenEntry internal val homeEntry = createCustomContainerEntry<HomeRoute, HomeStacks, HomeScreen>()"
+private const val CONTAINER_PARTS = "parts: ScreenParts<HomeView, SearchViewModel, SearchRouter>"
+private const val CONTAINER_BASE =
+    "InjectedContainerScreen<SearchViewState, NoEvents, NoActions, SearchRouter, SearchViewModel>(" +
+        "SearchViewModel::class, parts)"
+private const val CONTAINER_CODE = "class HomeScreen @Inject constructor($CONTAINER_PARTS) : $CONTAINER_BASE"
+private const val CONTAINER_APP_CODE = """
+        @Component(modules = [HomeEntryModule::class])
+        interface AppComponent {
+            fun screens(): Set<ScreenFactory<*>>
+        }
+"""
+
 const val CUSTOM_MODULE_CODE = """@file:OptIn(StrataDaggerGeneratedApi::class)
 
 package search
@@ -196,6 +214,123 @@ fun makeGenericScreen(): String {
     )
 }
 
+fun makeCustomContainer(): String {
+    return makeContainerCode(
+        code = """$CONTAINER_ENTRY
+        $CONTAINER_ROUTE_CODE
+        $CONTAINER_CODE
+        $CONTAINER_APP_CODE""",
+    )
+}
+
+// Данные получает сам класс контейнера.
+fun makeParamsCustomContainer(): String {
+    return makeContainerCode(
+        code = """
+        class HomeRoute(val title: String) : Route
+        class HomeParams(val title: String)
+        class HomeScreen @Inject constructor($CONTAINER_PARTS, params: HomeParams) : $CONTAINER_BASE
+
+        @ScreenEntry
+        internal val homeEntry = createCustomContainerEntry<HomeRoute, HomeStacks, HomeParams, HomeScreen>(
+            stackBack = StackBack.Close,
+            paramsFunction = { route -> HomeParams(route.title) },
+        )
+        $CONTAINER_APP_CODE""",
+    )
+}
+
+fun makeResultCustomContainer(): String {
+    return makeContainerCode(
+        code = """$CONTAINER_ENTRY
+        class PickedItem : NavigationResult
+        class HomeRoute : ResultRoute<PickedItem>
+        $CONTAINER_CODE
+        $CONTAINER_APP_CODE""",
+    )
+}
+
+// Базовый класс свой, @Inject — только у последнего. Типы ViewModel и Router видны через параметры базы.
+fun makeBaseCustomContainer(): String {
+    return makeContainerCode(
+        code = """$CONTAINER_ENTRY
+        $CONTAINER_ROUTE_CODE
+
+        abstract class AppContainerScreen<
+            R : Router<*, NoActions>,
+            VM : StrataViewModel<SearchViewState, NoEvents, NoActions, R>,
+        >(
+            viewModelClass: KClass<VM>,
+            parts: ScreenParts<out StrataContainerView<SearchViewState, NoEvents, NoActions>, VM, R>,
+        ) : InjectedContainerScreen<SearchViewState, NoEvents, NoActions, R, VM>(viewModelClass, parts)
+
+        class HomeScreen @Inject constructor($CONTAINER_PARTS) :
+            AppContainerScreen<SearchRouter, SearchViewModel>(SearchViewModel::class, parts)
+        $CONTAINER_APP_CODE""",
+    )
+}
+
+// Без компонента приложения: иначе к ошибке объявления добавилась бы ошибка Dagger о ненайденном модуле экрана.
+fun makeManualContainer(): String {
+    return makeContainerCode(
+        code = """$CONTAINER_ENTRY
+        $CONTAINER_ROUTE_CODE
+        class HomeScreen($CONTAINER_PARTS) : $CONTAINER_BASE""",
+    )
+}
+
+fun makeManualContainerError(): List<String> {
+    return listOf(COMPILATION_ERROR, "$CONTAINER_PLACE: Добавь @Inject конструктору HomeScreen: экран создаёт Dagger")
+}
+
+fun makeScopedContainer(): String {
+    return makeContainerCode(
+        code = """$CONTAINER_ENTRY
+        $CONTAINER_ROUTE_CODE
+        @ScreenScope $CONTAINER_CODE""",
+    )
+}
+
+fun makeScopedContainerError(): List<String> {
+    return listOf(
+        COMPILATION_ERROR,
+        "$CONTAINER_PLACE: Убери @ScreenScope с HomeScreen: экран переживёт поворот вместе со старой View",
+    )
+}
+
+private fun makeContainerCode(code: String): String {
+    return """
+        package search
+
+        import androidx.compose.runtime.Composable
+        import dagger.Component
+        import io.github.nakulov.strata.dagger.container.*
+        import io.github.nakulov.strata.dagger.entry.*
+        import io.github.nakulov.strata.dagger.scope.ScreenScope
+        import io.github.nakulov.strata.dagger.screen.*
+        import io.github.nakulov.strata.navigation.*
+        import io.github.nakulov.strata.navigation.screen.*
+        import io.github.nakulov.strata.screen.news.*
+        import io.github.nakulov.strata.screen.view.*
+        import io.github.nakulov.strata.screen.viewmodel.StrataViewModel
+        import javax.inject.Inject
+        import kotlin.reflect.KClass
+        import kotlinx.coroutines.flow.MutableStateFlow
+        import kotlinx.coroutines.flow.StateFlow
+        $code
+        $VIEW_MODEL_CODE
+
+        class HomeStacks @Inject constructor() : ContainerStacks<HomeRoute> {
+            override fun createStartRoutes(route: HomeRoute): List<Route> = listOf(SearchRoute)
+        }
+
+        class HomeView @Inject constructor() : StrataContainerView<SearchViewState, NoEvents, NoActions>() {
+            @Composable
+            override fun Content(scope: ContainerScope, state: SearchViewState, actions: NoActions) = Unit
+        }
+    """
+}
+
 private fun makeItemScreen(router: String): String {
     return makeScreenCode(
         module = ITEM_MODULE,
```

`strata-dagger/src/desktopTest/kotlin/io/github/nakulov/strata/dagger/entry/CreateCustomContainerEntrySpec.kt`:

```kotlin
package io.github.nakulov.strata.dagger.entry

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.runComposeUiTest
import io.github.nakulov.kotestkit.TestOptions
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.strata.dagger.container.ContainerStacks
import io.github.nakulov.strata.dagger.container.InjectedContainerScreen
import io.github.nakulov.strata.dagger.fixture.SearchParams
import io.github.nakulov.strata.dagger.fixture.SearchRoute
import io.github.nakulov.strata.dagger.graph.PartsProbe
import io.github.nakulov.strata.dagger.graph.ROUTER_PART
import io.github.nakulov.strata.dagger.graph.SCREEN_PART
import io.github.nakulov.strata.dagger.graph.SESSION_PART
import io.github.nakulov.strata.dagger.graph.VIEW_MODEL_PART
import io.github.nakulov.strata.dagger.graph.VIEW_PART
import io.github.nakulov.strata.dagger.graph.makeResultsHolder
import io.github.nakulov.strata.navigation.command.NavigationCommand
import io.github.nakulov.strata.navigation.host.StrataNavHost
import io.github.nakulov.strata.navigation.screen.StackBack
import io.github.nakulov.strata.navigation.screen.StrataTransitions
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.mockk.mockk
import io.mockk.verifySequence
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain

// Значения объявления: стеки и класс контейнера — сами базовые типы, нужны только типы. Показ — sectionsEntry, как у
// пользователя: объявление → созданный модуль → компонент приложения.
@OptIn(ExperimentalTestApi::class, ExperimentalCoroutinesApi::class)
class CreateCustomContainerEntrySpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot
    Dispatchers.setMain(UnconfinedTestDispatcher())
    afterSpec { Dispatchers.resetMain() }

    val probe = mockk<PartsProbe>(relaxUnitFun = true)
    val holder = makeResultsHolder(probe, logger = mockk(relaxUnitFun = true))

    given(name = "контейнер снова в композиции: переход на другой экран и возврат") {
        `when` {
            runComposeUiTest {
                setContent { StrataNavHost(holder) }
                holder.execute(NavigationCommand.Push(route = SearchRoute.Sections))
                waitForIdle()
                holder.execute(NavigationCommand.Push(route = SearchRoute.Home))
                waitForIdle()
                holder.back()
                waitForIdle()
            }
            then {
                // Класс контейнера новый вместе с View и Router, ViewModel прежняя.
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
    given(name = "контейнер без данных и настроек") {
        val entry = createCustomContainerEntry<
            SearchRoute.Home,
            ContainerStacks<SearchRoute.Home>,
            InjectedContainerScreen<*, *, *, *, *>,
            >()
        shouldReturnTest(expected = Unit, options = TestOptions(name = "данных нет")) {
            entry.paramsFunction(SearchRoute.Home)
        }
        shouldReturnTest(expected = StackBack.ToStart, options = TestOptions(name = "«назад» — на первый стек")) {
            entry.stackBack
        }
        shouldReturnTest(expected = null, options = TestOptions(name = "переход хоста")) {
            entry.transitions
        }
    }
    given(name = "контейнер без данных со своими «назад» и переходом") {
        val entry = createCustomContainerEntry<
            SearchRoute.Home,
            ContainerStacks<SearchRoute.Home>,
            InjectedContainerScreen<*, *, *, *, *>,
            >(stackBack = StackBack.Close, transitions = StrataTransitions.default)
        shouldReturnTest(expected = StackBack.Close, options = TestOptions(name = "«назад»")) {
            entry.stackBack
        }
        shouldReturnTest(expected = StrataTransitions.default, options = TestOptions(name = "переход")) {
            entry.transitions
        }
    }
    given(name = "контейнер с данными без настроек") {
        val entry = createCustomContainerEntry<
            SearchRoute.Results,
            ContainerStacks<SearchRoute.Results>,
            SearchParams,
            InjectedContainerScreen<*, *, *, *, *>,
            >(paramsFunction = { route -> SearchParams(query = route.query) })
        shouldReturnTest(expected = SearchParams(query = QUERY), options = TestOptions(name = "данные из маршрута")) {
            entry.paramsFunction(SearchRoute.Results(query = QUERY))
        }
        shouldReturnTest(expected = StackBack.ToStart, options = TestOptions(name = "«назад» — на первый стек")) {
            entry.stackBack
        }
        shouldReturnTest(expected = null, options = TestOptions(name = "переход хоста")) {
            entry.transitions
        }
    }
    given(name = "контейнер с данными со своими «назад» и переходом") {
        val entry = createCustomContainerEntry<
            SearchRoute.Results,
            ContainerStacks<SearchRoute.Results>,
            SearchParams,
            InjectedContainerScreen<*, *, *, *, *>,
            >(
            stackBack = StackBack.Close,
            transitions = StrataTransitions.default,
            paramsFunction = { route -> SearchParams(query = route.query) },
        )
        shouldReturnTest(expected = StackBack.Close, options = TestOptions(name = "«назад»")) {
            entry.stackBack
        }
        shouldReturnTest(expected = StrataTransitions.default, options = TestOptions(name = "переход")) {
            entry.transitions
        }
    }
})
```

`strata-dagger/src/desktopTest/kotlin/io/github/nakulov/strata/dagger/fixture/SearchRoute.kt` — правка:

```diff
@@ -16,6 +16,11 @@ sealed interface SearchRoute : Route {
     @SerialName("overview")
     data object Overview : SearchRoute
 
+    // Контейнер со своим классом.
+    @Serializable
+    @SerialName("sections")
+    data object Sections : SearchRoute
+
     @Serializable
     @SerialName("results")
     data class Results(
```

`strata-dagger/src/desktopTest/kotlin/io/github/nakulov/strata/dagger/graph/sections/AppContainerScreen.kt`:

```kotlin
package io.github.nakulov.strata.dagger.graph.sections

import io.github.nakulov.strata.dagger.container.InjectedContainerScreen
import io.github.nakulov.strata.dagger.fixture.SearchViewState
import io.github.nakulov.strata.dagger.graph.ResultsSession
import io.github.nakulov.strata.dagger.graph.SCREEN_PART
import io.github.nakulov.strata.dagger.screen.ScreenParts
import io.github.nakulov.strata.screen.news.NoEvents
import io.github.nakulov.strata.screen.news.Router
import io.github.nakulov.strata.screen.view.NoActions
import io.github.nakulov.strata.screen.view.StrataContainerView
import io.github.nakulov.strata.screen.viewmodel.StrataViewModel
import kotlin.reflect.KClass

// Базовый класс всех контейнеров приложения: зависимость приходит от последнего наследника.
open class AppContainerScreen<
    ROUTER : Router<*, NoActions>,
    VM : StrataViewModel<SearchViewState, NoEvents, NoActions, ROUTER>,
    >(
    viewModelClass: KClass<VM>,
    parts: ScreenParts<out StrataContainerView<SearchViewState, NoEvents, NoActions>, VM, ROUTER>,
    session: ResultsSession,
) : InjectedContainerScreen<SearchViewState, NoEvents, NoActions, ROUTER, VM>(viewModelClass, parts) {

    init {
        session.addPart(SCREEN_PART)
    }
}
```

`strata-dagger/src/desktopTest/kotlin/io/github/nakulov/strata/dagger/graph/sections/SectionsEntry.kt`:

```kotlin
package io.github.nakulov.strata.dagger.graph.sections

import io.github.nakulov.strata.dagger.entry.ScreenEntry
import io.github.nakulov.strata.dagger.entry.createCustomContainerEntry
import io.github.nakulov.strata.dagger.fixture.SearchRoute

@ScreenEntry
internal val sectionsEntry = createCustomContainerEntry<SearchRoute.Sections, SectionsStacks, SectionsScreen>()
```

`strata-dagger/src/desktopTest/kotlin/io/github/nakulov/strata/dagger/graph/sections/SectionsScreen.kt`:

```kotlin
package io.github.nakulov.strata.dagger.graph.sections

import io.github.nakulov.strata.dagger.graph.ResultsRouter
import io.github.nakulov.strata.dagger.graph.ResultsSession
import io.github.nakulov.strata.dagger.graph.overview.OverviewView
import io.github.nakulov.strata.dagger.graph.overview.OverviewViewModel
import io.github.nakulov.strata.dagger.screen.ScreenParts
import javax.inject.Inject

class SectionsScreen
@Inject constructor(
    parts: ScreenParts<OverviewView, OverviewViewModel, ResultsRouter>,
    session: ResultsSession,
) : AppContainerScreen<ResultsRouter, OverviewViewModel>(
    OverviewViewModel::class,
    parts,
    session,
)
```

`strata-dagger/src/desktopTest/kotlin/io/github/nakulov/strata/dagger/graph/sections/SectionsStacks.kt`:

```kotlin
package io.github.nakulov.strata.dagger.graph.sections

import io.github.nakulov.strata.dagger.container.ContainerStacks
import io.github.nakulov.strata.dagger.fixture.SearchRoute
import io.github.nakulov.strata.navigation.Route
import javax.inject.Inject

class SectionsStacks
@Inject constructor() : ContainerStacks<SearchRoute.Sections> {

    override fun createStartRoutes(route: SearchRoute.Sections): List<Route> {
        return listOf(SearchRoute.Home)
    }
}
```

- [x] 2. Минимальный код: объявление и базовый класс экрана параметром чтения

`strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/entry/CustomContentReader.kt` — правка:

```diff
@@ -4,10 +4,12 @@ import com.google.devtools.ksp.symbol.KSType
 import com.squareup.kotlinpoet.ksp.toTypeName
 import io.github.nakulov.strata.dagger.ksp.symbol.expandAlias
 
-// Экран со своим классом: объявление называет только класс.
-internal class CustomContentReader : ContentReader {
+// Экран со своим классом: объявление называет только класс. screenBase — базовый класс: у контейнера он свой.
+internal class CustomContentReader(
+    screenBase: String,
+) : ContentReader {
 
-    private val typesReader = CustomScreenTypesReader()
+    private val typesReader = CustomScreenTypesReader(screenBase)
     private val mistakes = CustomScreenMistakes()
 
     override fun read(types: List<KSType>): ContentReading? {
```

`strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/entry/CustomScreenTypesReader.kt` — правка:

```diff
@@ -4,19 +4,21 @@ import com.google.devtools.ksp.symbol.KSClassDeclaration
 import com.google.devtools.ksp.symbol.KSType
 import com.squareup.kotlinpoet.ksp.toClassName
 import com.squareup.kotlinpoet.ksp.toTypeName
-import io.github.nakulov.strata.dagger.ksp.symbol.StrataTypes
 import io.github.nakulov.strata.dagger.ksp.symbol.expandAlias
 import io.github.nakulov.strata.dagger.ksp.symbol.findSuperClass
 import io.github.nakulov.strata.dagger.ksp.symbol.getFunction
 import io.github.nakulov.strata.dagger.ksp.symbol.isUnresolved
 
-// Как и у ScreenTypesReader, параметры типа промежуточных базовых классов подставляет сам KSP.
-internal class CustomScreenTypesReader {
+// Как и у ScreenTypesReader, параметры типа промежуточных базовых классов подставляет сам KSP. screenBase — базовый
+// класс Strata: у экрана и у контейнера он разный, а функции частей называются одинаково.
+internal class CustomScreenTypesReader(
+    private val screenBase: String,
+) {
 
     // null — базовый класс или один из типов ещё не найден.
     fun read(screen: KSType): CustomScreenTypes? {
         val declaration = screen.declaration as KSClassDeclaration
-        val base = declaration.findSuperClass(StrataTypes.INJECTED_SCREEN) ?: return null
+        val base = declaration.findSuperClass(screenBase) ?: return null
         val viewModel = readResult(
             screen,
             base,
```

`strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/entry/ScreenEntryReader.kt` — правка:

```diff
@@ -9,6 +9,7 @@ import com.squareup.kotlinpoet.UNIT
 import com.squareup.kotlinpoet.ksp.toClassName
 import com.squareup.kotlinpoet.ksp.toTypeName
 import io.github.nakulov.strata.dagger.ksp.route.RouteEntry
+import io.github.nakulov.strata.dagger.ksp.symbol.StrataTypes
 import io.github.nakulov.strata.dagger.ksp.symbol.expandAlias
 import io.github.nakulov.strata.dagger.ksp.symbol.findSuperClass
 import io.github.nakulov.strata.dagger.ksp.symbol.getQualifiedName
@@ -18,6 +19,7 @@ import io.github.nakulov.strata.dagger.ksp.symbol.toMemberName
 private const val SCREEN_DECLARATION = "io.github.nakulov.strata.dagger.entry.ScreenDeclaration"
 private const val CUSTOM_SCREEN_DECLARATION = "io.github.nakulov.strata.dagger.entry.CustomScreenDeclaration"
 private const val CONTAINER_DECLARATION = "io.github.nakulov.strata.dagger.entry.ContainerDeclaration"
+private const val CUSTOM_CONTAINER_DECLARATION = "io.github.nakulov.strata.dagger.entry.CustomContainerDeclaration"
 private const val VIEW = "io.github.nakulov.strata.screen.view.StrataView"
 private const val CONTAINER_VIEW = "io.github.nakulov.strata.screen.view.StrataContainerView"
 private const val RESULT_ROUTE = "io.github.nakulov.strata.navigation.ResultRoute"
@@ -34,8 +36,10 @@ internal class ScreenEntryReader {
     private val modulesReader = EntryModulesReader()
     private val contentReaders = mapOf(
         SCREEN_DECLARATION to PartsContentReader(VIEW),
-        CUSTOM_SCREEN_DECLARATION to CustomContentReader(),
+        CUSTOM_SCREEN_DECLARATION to CustomContentReader(StrataTypes.INJECTED_SCREEN),
         CONTAINER_DECLARATION to ContainerContentReader(PartsContentReader(CONTAINER_VIEW)),
+        CUSTOM_CONTAINER_DECLARATION to
+            ContainerContentReader(CustomContentReader(StrataTypes.INJECTED_CONTAINER_SCREEN)),
     )
 
     fun read(property: KSPropertyDeclaration): EntryReading {
```

`strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/forgotten/ForgottenScreens.kt` — правка:

```diff
@@ -19,7 +19,7 @@ internal class ForgottenScreens(
     private val logger: KSPLogger,
 ) {
 
-    private val typesReader = CustomScreenTypesReader()
+    private val typesReader = CustomScreenTypesReader(StrataTypes.INJECTED_SCREEN)
     private val injected = InjectedClasses(
         codeGenerator,
         StrataTypes.INJECTED_SCREEN,
```

`strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/symbol/StrataTypes.kt` — правка:

```diff
@@ -7,6 +7,7 @@ internal object StrataTypes {
     const val CONTRACT_ENTRY = "io.github.nakulov.strata.dagger.contract.ContractEntry"
     const val VIEW_MODEL = "io.github.nakulov.strata.screen.viewmodel.StrataViewModel"
     const val INJECTED_SCREEN = "io.github.nakulov.strata.dagger.screen.InjectedScreen"
+    const val INJECTED_CONTAINER_SCREEN = "io.github.nakulov.strata.dagger.container.InjectedContainerScreen"
     const val SCREEN_PARTS = "io.github.nakulov.strata.dagger.screen.ScreenParts"
     const val SCREEN_SCOPE = "io.github.nakulov.strata.dagger.scope.ScreenScope"
 }
```

`strata-dagger/README.md` — правка:

````diff
@@ -141,6 +141,14 @@ internal val homeEntry = createContainerEntry<HomeRoute, HomeStacks, HomeView, H
 - После убийства процесса стеки восстанавливаются сами, `HomeStacks` не спрашивают. Поэтому после обновления приложения
   восстановленный контейнер показывает прежний состав стеков, пока его не закроют.
 
+Контейнеру со своим кодом нужен свой класс — наследник `InjectedContainerScreen`. Объявляет его
+`createCustomContainerEntry`, а всё остальное — как у [своего класса экрана](#свой-класс-экрана):
+
+```kotlin
+@ScreenEntry
+internal val homeEntry = createCustomContainerEntry<HomeRoute, HomeStacks, HomeScreen>()
+```
+
 ## Модули экрана
 
 Зависимость, которую Dagger не создаст сам, отдаёт модуль. Если она нужна одному экрану, назови модуль в объявлении:
````

`strata-dagger/src/commonMain/kotlin/io/github/nakulov/strata/dagger/entry/CreateCustomContainerEntry.kt`:

````kotlin
package io.github.nakulov.strata.dagger.entry

import io.github.nakulov.strata.dagger.container.ContainerStacks
import io.github.nakulov.strata.dagger.container.InjectedContainerScreen
import io.github.nakulov.strata.navigation.Route
import io.github.nakulov.strata.navigation.screen.StackBack
import io.github.nakulov.strata.navigation.screen.StrataTransitions

/**
 * Объявляет контейнер со своим классом, которому при открытии не нужны данные.
 *
 * ### Когда
 * У контейнера есть свой код или общий с другими контейнерами базовый класс. Контейнеру без своего кода класс не нужен.
 *
 * ### Пример
 * ```
 * @ScreenEntry
 * internal val homeEntry = createCustomContainerEntry<HomeRoute, HomeStacks, HomeScreen>()
 * ```
 *
 * @param R маршрут контейнера, класс с `@Serializable`
 * @param S стеки контейнера, класс с `@Inject`
 * @param C класс контейнера с `@Inject`, наследник [InjectedContainerScreen]
 * @param stackBack куда ведёт «назад» с первого экрана не первого стека; по умолчанию — на первый стек
 * @param transitions переход, с которым контейнер открывается, закрывается и ведётся жестом «назад»; `null` — переход
 * хоста
 * @return объявление для [ScreenEntry]
 */
public fun <
    R : Route,
    S : ContainerStacks<R>,
    C : InjectedContainerScreen<*, *, *, *, *>,
    > createCustomContainerEntry(
    stackBack: StackBack = StackBack.ToStart,
    transitions: StrataTransitions? = null,
): CustomContainerDeclaration<R, Unit, S, C> {
    return CustomContainerDeclaration(
        stackBack,
        transitions,
        paramsFunction = { _ -> },
    )
}

/**
 * Объявляет контейнер со своим классом, который при открытии получает данные [P].
 *
 * ### Как работает
 * [paramsFunction] вызывается, когда контейнер открывается, и ещё раз — после убийства процесса. Поэтому результат
 * должен зависеть только от маршрута. Данные получают через `@Inject` и класс контейнера, и его части. Стеки [P] не
 * получают: они созданы раньше, маршрут им передаёт `createStartRoutes`.
 *
 * ### Пример
 * ```
 * @ScreenEntry
 * internal val filterEntry = createCustomContainerEntry<FilterRoute, FilterStacks, FilterParams, FilterScreen>(
 *     paramsFunction = { route -> FilterParams(route.category) },
 * )
 * ```
 *
 * @param R маршрут контейнера, класс с `@Serializable`
 * @param S стеки контейнера, класс с `@Inject`
 * @param P данные контейнера; свой класс, а не `String`: Dagger различает зависимости по типу
 * @param C класс контейнера с `@Inject`, наследник [InjectedContainerScreen]
 * @param stackBack куда ведёт «назад» с первого экрана не первого стека; по умолчанию — на первый стек
 * @param transitions переход, с которым контейнер открывается, закрывается и ведётся жестом «назад»; `null` — переход
 * хоста
 * @param paramsFunction строит данные контейнера по маршруту
 * @return объявление для [ScreenEntry]
 */
public fun <
    R : Route,
    S : ContainerStacks<R>,
    P : Any,
    C : InjectedContainerScreen<*, *, *, *, *>,
    > createCustomContainerEntry(
    stackBack: StackBack = StackBack.ToStart,
    transitions: StrataTransitions? = null,
    paramsFunction: (R) -> P,
): CustomContainerDeclaration<R, P, S, C> {
    return CustomContainerDeclaration(
        stackBack,
        transitions,
        paramsFunction,
    )
}
````

`strata-dagger/src/commonMain/kotlin/io/github/nakulov/strata/dagger/entry/CustomContainerDeclaration.kt`:

```kotlin
package io.github.nakulov.strata.dagger.entry

import io.github.nakulov.strata.dagger.container.ContainerStacks
import io.github.nakulov.strata.dagger.container.InjectedContainerScreen
import io.github.nakulov.strata.navigation.Route
import io.github.nakulov.strata.navigation.screen.StackBack
import io.github.nakulov.strata.navigation.screen.StrataTransitions

/**
 * Объявление контейнера со своим классом говорит, какой маршрут его открывает, какие в нём стеки и какой класс его
 * показывает. Создаётся функцией [createCustomContainerEntry].
 *
 * @param R маршрут контейнера
 * @param P данные, которые контейнер получает при открытии; `Unit` — данных нет
 * @param S стеки контейнера
 * @param C класс контейнера
 * @property stackBack куда ведёт «назад» с первого экрана не первого стека
 * @property transitions переход контейнера; `null` — переход хоста
 * @property paramsFunction строит данные контейнера по маршруту
 */
public class CustomContainerDeclaration<
    R : Route,
    P : Any,
    S : ContainerStacks<R>,
    C : InjectedContainerScreen<*, *, *, *, *>,
    > internal constructor(
    public val stackBack: StackBack,
    public val transitions: StrataTransitions?,
    public val paramsFunction: (R) -> P,
)
```

`strata-dagger/src/commonMain/kotlin/io/github/nakulov/strata/dagger/entry/ScreenEntry.kt` — правка:

```diff
@@ -7,8 +7,9 @@ import kotlin.reflect.KClass
  *
  * ### Как работает
  * Ставится на свойство верхнего уровня. Его значение создаёт функция объявления: [createScreenEntry] для экрана,
- * [createContainerEntry] для контейнера, [createCustomScreenEntry] для экрана со своим классом. Имя модуля — из имени
- * свойства: `searchEntry` → `SearchEntryModule`. В компонент приложения с `@StrataApp` модуль попадает сам.
+ * [createContainerEntry] для контейнера, [createCustomScreenEntry] и [createCustomContainerEntry] — для них же со своим
+ * классом. Имя модуля — из имени свойства: `searchEntry` → `SearchEntryModule`. В компонент приложения с `@StrataApp`
+ * модуль попадает сам.
  *
  * Объекты из [modules] видит только этот экран: его View, ViewModel, Router и свой класс. Созданный модулем объект
  * с `@ScreenScope` живёт, пока экран есть в стеке. Тот же модуль у другого экрана создаст свои объекты.
```

- [x] 3. Запустить `./gradlew :strata-dagger:desktopTest --tests '*CustomContainerEntrySpec*' :strata-dagger-ksp:test --tests '*CustomContentReaderSpec*'` — `BUILD SUCCESSFUL`

- [x] 4. Обновить дамп API отдельной командой: в одной сборке с `check` она падает. Запустить `./gradlew :strata-dagger:updateLegacyAbi` — `BUILD SUCCESSFUL`, изменены оба файла `strata-dagger/api/*/strata-dagger.api`

- [x] 5. Проверки языка: запустить `./gradlew :strata-dagger:check :strata-dagger-ksp:check` — `BUILD SUCCESSFUL`

- [x] 6. Коммит «Дать контейнеру свой класс» — тест и код вместе

### Приёмка
- [x] Запустить `./gradlew build` — `BUILD SUCCESSFUL`, код выхода 0
- [x] Свой класс с базовым классом пользователя работает в графе — `CreateCustomContainerEntrySpec`
- [x] Ошибки своего класса названы на строке объявления — `CustomContentReaderSpec`

## PR 5: Экран объявляется с данными контейнера
**Объём:** `strata-dagger/entry` — функции; `strata-dagger-ksp` — чтение и фабрика с ViewModel контейнера; ≈ 17 файлов

### Задача 5: функции `createNestedScreenEntry` и `createCustomNestedScreenEntry`
- Изменить: `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/code/FactoryCode.kt:11` — фабрика экрана с ViewModel контейнера
- Изменить: `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/code/ModuleCode.kt:41` — параметры модуля для нового вида экрана
- Изменить: `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/code/StrataNames.kt:15` — имя `requireViewModel`
- Создать: `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/entry/NestedContentReader.kt` — чтение ViewModel контейнера из объявления
- Изменить: `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/entry/ScreenEntryReader.kt:22` — две формы экрана с данными контейнера
- Изменить: `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/entry/ScreenKind.kt:2` — вид «экран внутри контейнера»
- Создать: `strata-dagger-ksp/src/test/kotlin/io/github/nakulov/strata/dagger/ksp/entry/NestedContentReaderSpec.kt` — созданный код экранов с данными контейнера
- Создать: `strata-dagger-ksp/src/test/kotlin/io/github/nakulov/strata/dagger/ksp/entry/NestedContentReaderSpecData.kt` — исходники и ожидаемый код
- Изменить: `strata-dagger/api/android/strata-dagger.api` — дамп публичного API для Android, порождает команда
- Изменить: `strata-dagger/api/desktop/strata-dagger.api` — дамп публичного API для desktop, порождает команда
- Создать: `strata-dagger/src/commonMain/kotlin/io/github/nakulov/strata/dagger/entry/CreateCustomNestedScreenEntry.kt` — объявление со своим классом экрана
- Создать: `strata-dagger/src/commonMain/kotlin/io/github/nakulov/strata/dagger/entry/CreateNestedScreenEntry.kt` — объявление с View и ViewModel
- Создать: `strata-dagger/src/commonMain/kotlin/io/github/nakulov/strata/dagger/entry/CustomNestedScreenDeclaration.kt` — значение объявления со своим классом
- Создать: `strata-dagger/src/commonMain/kotlin/io/github/nakulov/strata/dagger/entry/NestedScreenDeclaration.kt` — значение объявления с View и ViewModel
- Изменить: `strata-dagger/src/commonMain/kotlin/io/github/nakulov/strata/dagger/entry/ScreenEntry.kt:11` — KDoc: функции экрана с данными контейнера
- Создать: `strata-dagger/src/desktopTest/kotlin/io/github/nakulov/strata/dagger/entry/CreateCustomNestedScreenEntrySpec.kt` — значения объявления со своим классом
- Создать: `strata-dagger/src/desktopTest/kotlin/io/github/nakulov/strata/dagger/entry/CreateNestedScreenEntrySpec.kt` — значения объявления с View и ViewModel

- [x] 1. Тест: экран с данными контейнера: обычный, с результатом, со своим классом; значения объявлений

`strata-dagger-ksp/src/test/kotlin/io/github/nakulov/strata/dagger/ksp/entry/NestedContentReaderSpec.kt`:

```kotlin
package io.github.nakulov.strata.dagger.ksp.entry

import io.github.nakulov.kotestkit.case
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.kotestkit.withGivens
import io.github.nakulov.strata.dagger.ksp.SCREEN_CODE
import io.github.nakulov.strata.dagger.ksp.fixture.compileEntry
import io.github.nakulov.strata.dagger.ksp.makeCompiled
import io.kotest.core.spec.style.BehaviorSpec

class NestedContentReaderSpec : BehaviorSpec({
    withGivens(
        nameFn = { case -> "экран с ViewModel контейнера: ${case.arg1}" },
        case(arg1 = "из View и ViewModel", arg2 = makeNestedScreen()),
        case(arg1 = "с результатом", arg2 = makeResultNestedScreen()),
        case(arg1 = "со своим классом", arg2 = makeCustomNestedScreen()),
        case(arg1 = "ViewModel контейнера через typealias", arg2 = makeAliasNestedScreen()),
    ) { _, code ->
        shouldReturnTest(expected = makeCompiled()) { compileEntry(SCREEN_CODE, code).outcome }
    }
})
```

`strata-dagger-ksp/src/test/kotlin/io/github/nakulov/strata/dagger/ksp/entry/NestedContentReaderSpecData.kt`:

```kotlin
package io.github.nakulov.strata.dagger.ksp.entry

import io.github.nakulov.strata.dagger.ksp.VIEW_MODEL_CODE

private const val PLAIN_ROUTE_CODE = "class CategoryRoute(val id: Long) : Route"
private const val NESTED_ENTRY_CODE = """
        @ScreenEntry
        internal val categoryEntry =
            createNestedScreenEntry<CategoryRoute, FilterViewModel, CategoryParams, SearchView, SearchViewModel>(
                paramsFunction = { route, filter -> CategoryParams(filter.title) },
            )
"""

fun makeNestedScreen(): String {
    return makeNestedCode(
        code = """
        $PLAIN_ROUTE_CODE
        $NESTED_ENTRY_CODE""",
    )
}

fun makeResultNestedScreen(): String {
    return makeNestedCode(
        code = """
        class PickedItem : NavigationResult
        class CategoryRoute : ResultRoute<PickedItem>
        $NESTED_ENTRY_CODE""",
    )
}

fun makeAliasNestedScreen(): String {
    return makeNestedCode(
        code = """
        $PLAIN_ROUTE_CODE
        typealias AliasViewModel = FilterViewModel

        @ScreenEntry
        internal val categoryEntry =
            createNestedScreenEntry<CategoryRoute, AliasViewModel, CategoryParams, SearchView, SearchViewModel>(
                paramsFunction = { _, filter -> CategoryParams(filter.title) },
            )""",
    )
}

// Данные контейнера получает сам класс экрана.
fun makeCustomNestedScreen(): String {
    return makeNestedCode(
        code = """
        $PLAIN_ROUTE_CODE

        class CategoryScreen @Inject constructor(
            parts: ScreenParts<SearchView, SearchViewModel, SearchRouter>,
            params: CategoryParams,
        ) : InjectedScreen<SearchViewState, NoEvents, NoActions, SearchRouter, SearchViewModel>(
            SearchViewModel::class,
            parts,
        )

        @ScreenEntry
        internal val categoryEntry =
            createCustomNestedScreenEntry<CategoryRoute, FilterViewModel, CategoryParams, CategoryScreen>(
                paramsFunction = { _, filter -> CategoryParams(filter.title) },
            )""",
    )
}

// FilterViewModel без @Inject: её контейнер в этом коде не объявлен.
private fun makeNestedCode(code: String): String {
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
        import kotlinx.coroutines.flow.MutableStateFlow
        import kotlinx.coroutines.flow.StateFlow

        class CategoryParams(val title: String)

        class FilterViewModel : StrataViewModel<SearchViewState, NoEvents, NoActions, NoNavigationRouter>(
            features = emptyList(),
            eventClass = NoEvents::class,
        ) {
            val title = "title"
            override val viewState: StateFlow<SearchViewState> = MutableStateFlow(SearchViewState())
            override val actions: NoActions = NoActions
        }

        @Component(modules = [CategoryEntryModule::class])
        interface AppComponent {
            fun screens(): Set<ScreenFactory<*>>
        }
        $code
        $VIEW_MODEL_CODE
    """
}
```

`strata-dagger/src/desktopTest/kotlin/io/github/nakulov/strata/dagger/entry/CreateCustomNestedScreenEntrySpec.kt`:

```kotlin
package io.github.nakulov.strata.dagger.entry

import io.github.nakulov.kotestkit.TestOptions
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.strata.dagger.fixture.SearchParams
import io.github.nakulov.strata.dagger.fixture.SearchRoute
import io.github.nakulov.strata.dagger.fixture.SearchViewModel
import io.github.nakulov.strata.navigation.screen.DialogPresentation
import io.github.nakulov.strata.navigation.screen.FullScreenPresentation
import io.github.nakulov.strata.navigation.screen.StrataTransitions
import io.kotest.core.spec.style.BehaviorSpec
import io.mockk.mockk

class CreateCustomNestedScreenEntrySpec : BehaviorSpec({
    given(name = "экран без настроек") {
        val entry = createCustomNestedScreenEntry<SearchRoute.Results, SearchViewModel, SearchParams, SearchScreen>(
            paramsFunction = { route, _ -> SearchParams(query = route.query) },
        )
        shouldReturnTest(expected = SearchParams(query = QUERY), options = TestOptions(name = "данные из маршрута")) {
            entry.paramsFunction(SearchRoute.Results(query = QUERY), mockk())
        }
        shouldReturnTest(expected = FullScreenPresentation, options = TestOptions(name = "показ на всё окно")) {
            entry.presentation
        }
        shouldReturnTest(expected = null, options = TestOptions(name = "переход хоста")) {
            entry.transitions
        }
    }
    given(name = "экран со своими показом и переходом") {
        val entry = createCustomNestedScreenEntry<SearchRoute.Results, SearchViewModel, SearchParams, SearchScreen>(
            presentation = DialogPresentation(),
            transitions = StrataTransitions.default,
            paramsFunction = { route, _ -> SearchParams(query = route.query) },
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

`strata-dagger/src/desktopTest/kotlin/io/github/nakulov/strata/dagger/entry/CreateNestedScreenEntrySpec.kt`:

```kotlin
package io.github.nakulov.strata.dagger.entry

import io.github.nakulov.kotestkit.TestOptions
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.strata.dagger.fixture.SearchParams
import io.github.nakulov.strata.dagger.fixture.SearchRoute
import io.github.nakulov.strata.dagger.fixture.SearchView
import io.github.nakulov.strata.dagger.fixture.SearchViewModel
import io.github.nakulov.strata.navigation.screen.DialogPresentation
import io.github.nakulov.strata.navigation.screen.FullScreenPresentation
import io.github.nakulov.strata.navigation.screen.StrataTransitions
import io.kotest.core.spec.style.BehaviorSpec
import io.mockk.mockk

class CreateNestedScreenEntrySpec : BehaviorSpec({
    given(name = "экран без настроек") {
        val entry =
            createNestedScreenEntry<SearchRoute.Results, SearchViewModel, SearchParams, SearchView, SearchViewModel>(
                paramsFunction = { route, _ -> SearchParams(query = route.query) },
            )
        shouldReturnTest(expected = SearchParams(query = QUERY), options = TestOptions(name = "данные из маршрута")) {
            entry.paramsFunction(SearchRoute.Results(query = QUERY), mockk())
        }
        shouldReturnTest(expected = FullScreenPresentation, options = TestOptions(name = "показ на всё окно")) {
            entry.presentation
        }
        shouldReturnTest(expected = null, options = TestOptions(name = "переход хоста")) {
            entry.transitions
        }
    }
    given(name = "экран со своими показом и переходом") {
        val entry =
            createNestedScreenEntry<SearchRoute.Results, SearchViewModel, SearchParams, SearchView, SearchViewModel>(
                presentation = DialogPresentation(),
                transitions = StrataTransitions.default,
                paramsFunction = { route, _ -> SearchParams(query = route.query) },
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

- [x] 2. Минимальный код: `paramsFunction` получает маршрут и ViewModel ближайшего контейнера

`strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/code/FactoryCode.kt` — правка:

```diff
@@ -8,7 +8,7 @@ import io.github.nakulov.strata.dagger.ksp.entry.ScreenKind
 // Фабрика экрана: регистрация в навигации, а внутри — экран из компонента Dagger.
 // «·» — пробел, на котором KotlinPoet не переносит строку, «⇥» и «⇤» — отступ.
 internal fun createFactoryBody(entry: ScreenEntryModel): CodeBlock {
-    val paramsArgument = if (entry.params == null) "" else "%entry:M.paramsFunction(route)"
+    val paramsArgument = if (entry.params == null) "" else createParams(entry.kind)
     val contentArgument = if (entry.kind is ScreenKind.Container) "scope" else ""
     val format = """
         |return·${createRegistration(entry)}
@@ -24,12 +24,25 @@ internal fun createFactoryBody(entry: ScreenEntryModel): CodeBlock {
         .build()
 }
 
+// ViewModel контейнера экран внутри него берёт из хранилища контейнера: компонент Dagger о ней не знает.
+private fun createParams(kind: ScreenKind): String {
+    return when (kind) {
+        is ScreenKind.Plain, is ScreenKind.Container -> "%entry:M.paramsFunction(route)"
+
+        is ScreenKind.Nested ->
+            "%entry:M.paramsFunction(route,·parent.%requireViewModel:M<%containerViewModel:T>())"
+    }
+}
+
 private fun createRegistration(entry: ScreenEntryModel): String {
     // Тип результата компилятор выводит сам: из ResultRoute<…> маршрута.
     val resultArgument = if (entry.isResultRoute) ",·_" else ""
     val types = "<%route:T$resultArgument>"
+    val screen = "%screen:M$types(%entry:M.presentation,·%entry:M.transitions)"
     return when (entry.kind) {
-        is ScreenKind.Plain -> "%screen:M$types(%entry:M.presentation,·%entry:M.transitions)·{·route·->"
+        is ScreenKind.Plain -> "$screen·{·route·->"
+
+        is ScreenKind.Nested -> "$screen·{·route,·parent·->"
 
         is ScreenKind.Container -> """
             |%container:M$types(
@@ -51,17 +64,24 @@ private fun createScreen(content: ScreenContent): String {
 
 private fun createArguments(entry: ScreenEntryModel): Map<String, Any> {
     val property = entry.property
-    val plainScreen = if (entry.kind is ScreenKind.Container) {
+    val kind = entry.kind
+    val plainScreen = if (kind is ScreenKind.Container) {
         StrataNames.createPlainContainerScreen
     } else {
         StrataNames.plainScreen
     }
+    val nestedArguments = if (kind is ScreenKind.Nested) {
+        mapOf("containerViewModel" to kind.containerViewModel)
+    } else {
+        emptyMap()
+    }
-    return mapOf(
+    return nestedArguments + mapOf(
         "screen" to StrataNames.screen,
         "container" to StrataNames.container,
         "route" to entry.route,
         "entry" to property,
         "remember" to StrataNames.rememberInjectedScreen,
+        "requireViewModel" to StrataNames.requireViewModel,
         "key" to property.canonicalName,
         "plainScreen" to plainScreen,
         "viewModel" to entry.viewModel,
```

`strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/code/ModuleCode.kt` — правка:

```diff
@@ -39,6 +39,7 @@ internal fun createBindings(entry: ScreenEntryModel, names: EntryNames): TypeSpe
 private fun createStacksParameters(kind: ScreenKind): List<ParameterSpec> {
     return when (kind) {
         is ScreenKind.Plain -> emptyList()
+        is ScreenKind.Nested -> emptyList()
         is ScreenKind.Container -> listOf(ParameterSpec(EntryNames.STACKS, kind.stacks))
     }
 }
```

`strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/code/StrataNames.kt` — правка:

```diff
@@ -13,6 +13,7 @@ private const val NAVIGATION_HOLDER = "io.github.nakulov.strata.navigation.holde
 private const val NAVIGATION_SCREEN = "io.github.nakulov.strata.navigation.screen"
 private const val SCREEN_LOG = "io.github.nakulov.strata.screen.log"
 private const val SCREEN_NEWS = "io.github.nakulov.strata.screen.news"
+private const val SCREEN_VIEW_MODEL = "io.github.nakulov.strata.screen.viewmodel"
 
 // Классы Strata — по полным именам: процессор не зависит от библиотеки, её подключает модуль экрана.
 internal object StrataNames {
@@ -43,4 +44,9 @@ internal object StrataNames {
     val navigator = ClassName(NAVIGATION_HOLDER, "Navigator")
     val logger = ClassName(SCREEN_LOG, "StrataScreenLogger")
     val noNavigationRouter = ClassName(SCREEN_NEWS, "NoNavigationRouter")
+    val requireViewModel = MemberName(
+        SCREEN_VIEW_MODEL,
+        simpleName = "requireViewModel",
+        isExtension = true,
+    )
 }
```

`strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/entry/NestedContentReader.kt`:

```kotlin
package io.github.nakulov.strata.dagger.ksp.entry

import com.google.devtools.ksp.symbol.KSClassDeclaration
import com.google.devtools.ksp.symbol.KSType
import com.squareup.kotlinpoet.ksp.toClassName
import io.github.nakulov.strata.dagger.ksp.symbol.expandAlias

// Экран внутри контейнера: первой объявление называет ViewModel контейнера, остальное — как у экрана, его читает
// contentReader.
internal class NestedContentReader(
    private val contentReader: ContentReader,
) : ContentReader {

    override fun read(types: List<KSType>): ContentReading? {
        val containerViewModel = types.first()
            .expandAlias()
            .declaration as KSClassDeclaration
        val reading = contentReader.read(types.drop(n = 1))
        return reading?.copy(kind = ScreenKind.Nested(containerViewModel = containerViewModel.toClassName()))
    }
}
```

`strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/entry/ScreenEntryReader.kt` — правка:

```diff
@@ -20,6 +20,9 @@ private const val SCREEN_DECLARATION = "io.github.nakulov.strata.dagger.entry.Sc
 private const val CUSTOM_SCREEN_DECLARATION = "io.github.nakulov.strata.dagger.entry.CustomScreenDeclaration"
 private const val CONTAINER_DECLARATION = "io.github.nakulov.strata.dagger.entry.ContainerDeclaration"
 private const val CUSTOM_CONTAINER_DECLARATION = "io.github.nakulov.strata.dagger.entry.CustomContainerDeclaration"
+private const val NESTED_SCREEN_DECLARATION = "io.github.nakulov.strata.dagger.entry.NestedScreenDeclaration"
+private const val CUSTOM_NESTED_SCREEN_DECLARATION =
+    "io.github.nakulov.strata.dagger.entry.CustomNestedScreenDeclaration"
 private const val VIEW = "io.github.nakulov.strata.screen.view.StrataView"
 private const val CONTAINER_VIEW = "io.github.nakulov.strata.screen.view.StrataContainerView"
 private const val RESULT_ROUTE = "io.github.nakulov.strata.navigation.ResultRoute"
@@ -40,6 +43,8 @@ internal class ScreenEntryReader {
         CONTAINER_DECLARATION to ContainerContentReader(PartsContentReader(CONTAINER_VIEW)),
         CUSTOM_CONTAINER_DECLARATION to
             ContainerContentReader(CustomContentReader(StrataTypes.INJECTED_CONTAINER_SCREEN)),
+        NESTED_SCREEN_DECLARATION to NestedContentReader(PartsContentReader(VIEW)),
+        CUSTOM_NESTED_SCREEN_DECLARATION to NestedContentReader(CustomContentReader(StrataTypes.INJECTED_SCREEN)),
     )
 
     fun read(property: KSPropertyDeclaration): EntryReading {
```

`strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/entry/ScreenKind.kt` — правка:

```diff
@@ -1,5 +1,6 @@
 package io.github.nakulov.strata.dagger.ksp.entry
 
+import com.squareup.kotlinpoet.ClassName
 import com.squareup.kotlinpoet.TypeName
 
 // Чем экран объявлен для навигации: от этого зависит только его фабрика. Содержимое — в ScreenContent.
@@ -11,4 +12,9 @@ internal sealed interface ScreenKind {
     data class Container(
         val stacks: TypeName,
     ) : ScreenKind
+
+    // Экран внутри контейнера, который берёт данные у его ViewModel.
+    data class Nested(
+        val containerViewModel: ClassName,
+    ) : ScreenKind
 }
```

`strata-dagger/src/commonMain/kotlin/io/github/nakulov/strata/dagger/entry/CreateCustomNestedScreenEntry.kt`:

````kotlin
package io.github.nakulov.strata.dagger.entry

import io.github.nakulov.strata.dagger.screen.InjectedScreen
import io.github.nakulov.strata.navigation.Route
import io.github.nakulov.strata.navigation.screen.FullScreenPresentation
import io.github.nakulov.strata.navigation.screen.Presentation
import io.github.nakulov.strata.navigation.screen.StrataTransitions
import io.github.nakulov.strata.screen.viewmodel.StrataViewModel

/**
 * Объявляет экран со своим классом внутри контейнера, который берёт данные у ViewModel этого контейнера.
 *
 * ### Когда
 * То же, что [createNestedScreenEntry], но у экрана есть свой код или общий с другими экранами базовый класс.
 *
 * ### Как работает
 * [paramsFunction] вызывается, когда экран открывается, и ещё раз — после убийства процесса. Контейнер — ближайший, в
 * котором открыт экран. Открыть такой экран в другом контейнере или вне контейнера — ошибка [IllegalStateException].
 *
 * ### Пример
 * ```
 * @ScreenEntry
 * internal val categoryEntry =
 *     createCustomNestedScreenEntry<CategoryRoute, FilterViewModel, CategoryParams, CategoryScreen>(
 *         paramsFunction = { _, filter -> CategoryParams(filter.handle) },
 *     )
 * ```
 *
 * @param R маршрут экрана, класс с `@Serializable`
 * @param CVM ViewModel контейнера
 * @param P данные экрана; свой класс, а не `String`: Dagger различает зависимости по типу
 * @param S класс экрана с `@Inject`, наследник [InjectedScreen]
 * @param presentation как показать экран; по умолчанию — на всё окно
 * @param transitions переход, с которым экран открывается, закрывается и ведётся жестом «назад»; `null` — переход
 * хоста
 * @param paramsFunction строит данные экрана по маршруту и ViewModel контейнера
 * @return объявление для [ScreenEntry]
 */
public fun <
    R : Route,
    CVM : StrataViewModel<*, *, *, *>,
    P : Any,
    S : InjectedScreen<*, *, *, *, *>,
    > createCustomNestedScreenEntry(
    presentation: Presentation = FullScreenPresentation,
    transitions: StrataTransitions? = null,
    paramsFunction: (R, CVM) -> P,
): CustomNestedScreenDeclaration<R, P, CVM, S> {
    return CustomNestedScreenDeclaration(
        presentation,
        transitions,
        paramsFunction,
    )
}
````

`strata-dagger/src/commonMain/kotlin/io/github/nakulov/strata/dagger/entry/CreateNestedScreenEntry.kt`:

````kotlin
package io.github.nakulov.strata.dagger.entry

import io.github.nakulov.strata.navigation.Route
import io.github.nakulov.strata.navigation.screen.FullScreenPresentation
import io.github.nakulov.strata.navigation.screen.Presentation
import io.github.nakulov.strata.navigation.screen.StrataTransitions
import io.github.nakulov.strata.screen.view.StrataView
import io.github.nakulov.strata.screen.viewmodel.StrataViewModel

/**
 * Объявляет экран внутри контейнера, который берёт данные у ViewModel этого контейнера.
 *
 * ### Когда
 * Шаги мастера или вкладки работают с общей фичей контейнера. Экрану, которому от контейнера ничего не нужно, хватает
 * [createScreenEntry].
 *
 * ### Как работает
 * [paramsFunction] вызывается, когда экран открывается, и ещё раз — после убийства процесса. Контейнер — ближайший, в
 * котором открыт экран. Его ViewModel к этому времени уже создана, и живёт она дольше экрана. Открыть такой экран в
 * другом контейнере или вне контейнера — ошибка [IllegalStateException].
 *
 * ### Пример
 * ```
 * @ScreenEntry
 * internal val categoryEntry =
 *     createNestedScreenEntry<CategoryRoute, FilterViewModel, CategoryParams, CategoryView, CategoryViewModel>(
 *         paramsFunction = { _, filter -> CategoryParams(filter.handle) },
 *     )
 * ```
 *
 * @param R маршрут экрана, класс с `@Serializable`
 * @param CVM ViewModel контейнера
 * @param P данные экрана; свой класс, а не `String`: Dagger различает зависимости по типу
 * @param V View экрана, класс с `@Inject`
 * @param VM ViewModel экрана, класс с `@Inject`
 * @param presentation как показать экран; по умолчанию — на всё окно
 * @param transitions переход, с которым экран открывается, закрывается и ведётся жестом «назад»; `null` — переход
 * хоста
 * @param paramsFunction строит данные экрана по маршруту и ViewModel контейнера
 * @return объявление для [ScreenEntry]
 */
public fun <
    R : Route,
    CVM : StrataViewModel<*, *, *, *>,
    P : Any,
    V : StrataView<*, *, *>,
    VM : StrataViewModel<*, *, *, *>,
    > createNestedScreenEntry(
    presentation: Presentation = FullScreenPresentation,
    transitions: StrataTransitions? = null,
    paramsFunction: (R, CVM) -> P,
): NestedScreenDeclaration<R, P, CVM, V, VM> {
    return NestedScreenDeclaration(
        presentation,
        transitions,
        paramsFunction,
    )
}
````

`strata-dagger/src/commonMain/kotlin/io/github/nakulov/strata/dagger/entry/CustomNestedScreenDeclaration.kt`:

```kotlin
package io.github.nakulov.strata.dagger.entry

import io.github.nakulov.strata.dagger.screen.InjectedScreen
import io.github.nakulov.strata.navigation.Route
import io.github.nakulov.strata.navigation.screen.Presentation
import io.github.nakulov.strata.navigation.screen.StrataTransitions
import io.github.nakulov.strata.screen.viewmodel.StrataViewModel

/**
 * Объявление экрана со своим классом, который берёт данные у ViewModel своего контейнера. Создаётся функцией
 * [createCustomNestedScreenEntry].
 *
 * @param R маршрут экрана
 * @param P данные, которые экран получает при открытии
 * @param CVM ViewModel контейнера
 * @param S класс экрана
 * @property presentation как показать экран
 * @property transitions переход экрана; `null` — переход хоста
 * @property paramsFunction строит данные экрана по маршруту и ViewModel контейнера
 */
public class CustomNestedScreenDeclaration<
    R : Route,
    P : Any,
    CVM : StrataViewModel<*, *, *, *>,
    S : InjectedScreen<*, *, *, *, *>,
    > internal constructor(
    public val presentation: Presentation,
    public val transitions: StrataTransitions?,
    public val paramsFunction: (R, CVM) -> P,
)
```

`strata-dagger/src/commonMain/kotlin/io/github/nakulov/strata/dagger/entry/NestedScreenDeclaration.kt`:

```kotlin
package io.github.nakulov.strata.dagger.entry

import io.github.nakulov.strata.navigation.Route
import io.github.nakulov.strata.navigation.screen.Presentation
import io.github.nakulov.strata.navigation.screen.StrataTransitions
import io.github.nakulov.strata.screen.view.StrataView
import io.github.nakulov.strata.screen.viewmodel.StrataViewModel

/**
 * Объявление экрана, который берёт данные у ViewModel своего контейнера. Создаётся функцией [createNestedScreenEntry].
 *
 * @param R маршрут экрана
 * @param P данные, которые экран получает при открытии
 * @param CVM ViewModel контейнера
 * @param V View экрана
 * @param VM ViewModel экрана
 * @property presentation как показать экран
 * @property transitions переход экрана; `null` — переход хоста
 * @property paramsFunction строит данные экрана по маршруту и ViewModel контейнера
 */
public class NestedScreenDeclaration<
    R : Route,
    P : Any,
    CVM : StrataViewModel<*, *, *, *>,
    V : StrataView<*, *, *>,
    VM : StrataViewModel<*, *, *, *>,
    > internal constructor(
    public val presentation: Presentation,
    public val transitions: StrataTransitions?,
    public val paramsFunction: (R, CVM) -> P,
)
```

`strata-dagger/src/commonMain/kotlin/io/github/nakulov/strata/dagger/entry/ScreenEntry.kt` — правка:

```diff
@@ -8,8 +8,10 @@ import kotlin.reflect.KClass
  * ### Как работает
  * Ставится на свойство верхнего уровня. Его значение создаёт функция объявления: [createScreenEntry] для экрана,
  * [createContainerEntry] для контейнера, [createCustomScreenEntry] и [createCustomContainerEntry] — для них же со своим
- * классом. Имя модуля — из имени свойства: `searchEntry` → `SearchEntryModule`. В компонент приложения с `@StrataApp`
- * модуль попадает сам.
+ * классом, [createNestedScreenEntry] и [createCustomNestedScreenEntry] — для экрана с данными своего контейнера.
+ *
+ * Имя модуля — из имени свойства: `searchEntry` → `SearchEntryModule`. В компонент приложения с `@StrataApp` модуль
+ * попадает сам.
  *
  * Объекты из [modules] видит только этот экран: его View, ViewModel, Router и свой класс. Созданный модулем объект
  * с `@ScreenScope` живёт, пока экран есть в стеке. Тот же модуль у другого экрана создаст свои объекты.
```

- [x] 3. Запустить `./gradlew :strata-dagger:desktopTest --tests '*NestedScreenEntrySpec*' :strata-dagger-ksp:test --tests '*NestedContentReaderSpec*'` — `BUILD SUCCESSFUL`

- [x] 4. Обновить дамп API отдельной командой: в одной сборке с `check` она падает. Запустить `./gradlew :strata-dagger:updateLegacyAbi` — `BUILD SUCCESSFUL`, изменены оба файла `strata-dagger/api/*/strata-dagger.api`

- [x] 5. Проверки языка: запустить `./gradlew :strata-dagger:check :strata-dagger-ksp:check` — `BUILD SUCCESSFUL`

- [x] 6. Коммит «Объявить экран с данными контейнера» — тест и код вместе

### Приёмка
- [x] Запустить `./gradlew build` — `BUILD SUCCESSFUL`, код выхода 0
- [x] Созданный код сам находит ViewModel контейнера и отдаёт её в `paramsFunction` — `NestedContentReaderSpec`
- [x] Компонент экрана не вложен в компонент контейнера

## PR 6: Экран в чужом контейнере получает понятную ошибку
**Объём:** `strata-screen/RequireViewModel.kt`, UI-тест `strata-dagger`, README; ≈ 10 файлов

### Задача 6: текст ошибки ядра и экран с данными контейнера на настоящем графе
- Изменить: `strata-dagger/README.md:151` — раздел «Экран с данными контейнера»
- Изменить: `strata-dagger/src/desktopTest/kotlin/io/github/nakulov/strata/dagger/entry/CreateNestedScreenEntrySpec.kt:2` — данные своего контейнера и ошибка в чужом
- Создать: `strata-dagger/src/desktopTest/kotlin/io/github/nakulov/strata/dagger/entry/CreateNestedScreenEntrySpecData.kt` — надпись с данными контейнера, текст ошибки
- Изменить: `strata-dagger/src/desktopTest/kotlin/io/github/nakulov/strata/dagger/fixture/SearchRoute.kt:23` — маршруты экранов внутри контейнера
- Создать: `strata-dagger/src/desktopTest/kotlin/io/github/nakulov/strata/dagger/graph/overview/LostEntry.kt` — экран, открытый в чужом контейнере
- Изменить: `strata-dagger/src/desktopTest/kotlin/io/github/nakulov/strata/dagger/graph/overview/OverviewViewModel.kt:2` — данные, которые берёт вложенный экран
- Создать: `strata-dagger/src/desktopTest/kotlin/io/github/nakulov/strata/dagger/graph/overview/SummaryEntry.kt` — экран с данными контейнера
- Изменить: `strata-screen/src/commonMain/kotlin/io/github/nakulov/strata/screen/viewmodel/RequireViewModel.kt:9` — текст ошибки
- Изменить: `strata-screen/src/commonTest/kotlin/io/github/nakulov/strata/screen/viewmodel/RequireViewModelSpec.kt:32` — проверка нового текста
- Изменить: `strata-screen/src/commonTest/kotlin/io/github/nakulov/strata/screen/viewmodel/RequireViewModelSpecData.kt:3` — новый текст

- [x] 1. Падающий тест: ViewModel нет в ближайшем контейнере — новый текст; экран показывает данные своего контейнера

`strata-dagger/src/desktopTest/kotlin/io/github/nakulov/strata/dagger/entry/CreateNestedScreenEntrySpec.kt` — правка:

```diff
@@ -1,18 +1,67 @@
 package io.github.nakulov.strata.dagger.entry
 
+import androidx.compose.ui.test.ExperimentalTestApi
+import androidx.compose.ui.test.assertIsDisplayed
+import androidx.compose.ui.test.onNodeWithText
+import androidx.compose.ui.test.runComposeUiTest
 import io.github.nakulov.kotestkit.TestOptions
 import io.github.nakulov.kotestkit.shouldReturnTest
+import io.github.nakulov.kotestkit.shouldThrowWithMessageTest
+import io.github.nakulov.kotestkit.then
+import io.github.nakulov.kotestkit.`when`
 import io.github.nakulov.strata.dagger.fixture.SearchParams
 import io.github.nakulov.strata.dagger.fixture.SearchRoute
 import io.github.nakulov.strata.dagger.fixture.SearchView
 import io.github.nakulov.strata.dagger.fixture.SearchViewModel
+import io.github.nakulov.strata.dagger.graph.makeResultsHolder
+import io.github.nakulov.strata.navigation.command.NavigationCommand
+import io.github.nakulov.strata.navigation.host.StrataNavHost
 import io.github.nakulov.strata.navigation.screen.DialogPresentation
 import io.github.nakulov.strata.navigation.screen.FullScreenPresentation
 import io.github.nakulov.strata.navigation.screen.StrataTransitions
+import io.kotest.core.spec.IsolationMode
 import io.kotest.core.spec.style.BehaviorSpec
 import io.mockk.mockk
+import kotlinx.coroutines.Dispatchers
+import kotlinx.coroutines.ExperimentalCoroutinesApi
+import kotlinx.coroutines.test.UnconfinedTestDispatcher
+import kotlinx.coroutines.test.resetMain
+import kotlinx.coroutines.test.setMain
 
+// Показ — summaryEntry и lostEntry, как у пользователя: объявление → созданный модуль → компонент приложения.
+@OptIn(ExperimentalTestApi::class, ExperimentalCoroutinesApi::class)
 class CreateNestedScreenEntrySpec : BehaviorSpec({
+    isolationMode = IsolationMode.InstancePerRoot
+    Dispatchers.setMain(UnconfinedTestDispatcher())
+    afterSpec { Dispatchers.resetMain() }
+
+    val holder = makeResultsHolder(probe = mockk(relaxUnitFun = true), logger = mockk(relaxUnitFun = true))
+
+    given(name = "экран открыт в своём контейнере") {
+        `when` {
+            runComposeUiTest {
+                setContent { StrataNavHost(holder) }
+                holder.execute(NavigationCommand.Push(route = SearchRoute.Overview))
+                waitForIdle()
+                holder.execute(NavigationCommand.OnChild(NavigationCommand.Push(route = SearchRoute.Summary)))
+                waitForIdle()
+                then(name = "показывает данные из ViewModel контейнера") {
+                    onNodeWithText(OVERVIEW_SUMMARY).assertIsDisplayed()
+                }
+            }
+        }
+    }
+    given(name = "экран открыт в чужом контейнере") {
+        shouldThrowWithMessageTest<IllegalStateException>(message = LOST_MESSAGE) {
+            runComposeUiTest {
+                setContent { StrataNavHost(holder) }
+                holder.execute(NavigationCommand.Push(route = SearchRoute.Overview))
+                waitForIdle()
+                holder.execute(NavigationCommand.OnChild(NavigationCommand.Push(route = SearchRoute.Lost)))
+                waitForIdle()
+            }
+        }
+    }
     given(name = "экран без настроек") {
         val entry =
             createNestedScreenEntry<SearchRoute.Results, SearchViewModel, SearchParams, SearchView, SearchViewModel>(
```

`strata-dagger/src/desktopTest/kotlin/io/github/nakulov/strata/dagger/entry/CreateNestedScreenEntrySpecData.kt`:

```kotlin
package io.github.nakulov.strata.dagger.entry

const val OVERVIEW_SUMMARY = "Итоги"
const val LOST_MESSAGE =
    "ResultsViewModel не найдена в ближайшем контейнере: открой экран внутри контейнера с этой ViewModel"
```

`strata-dagger/src/desktopTest/kotlin/io/github/nakulov/strata/dagger/fixture/SearchRoute.kt` — правка:

```diff
@@ -21,6 +21,16 @@ sealed interface SearchRoute : Route {
     @SerialName("sections")
     data object Sections : SearchRoute
 
+    // Экран, которому нужны данные контейнера Overview.
+    @Serializable
+    @SerialName("summary")
+    data object Summary : SearchRoute
+
+    // Экран, которому нужны данные контейнера, а такого контейнера нет.
+    @Serializable
+    @SerialName("lost")
+    data object Lost : SearchRoute
+
     @Serializable
     @SerialName("results")
     data class Results(
```

`strata-dagger/src/desktopTest/kotlin/io/github/nakulov/strata/dagger/graph/overview/LostEntry.kt`:

```kotlin
package io.github.nakulov.strata.dagger.graph.overview

import io.github.nakulov.strata.dagger.entry.ScreenEntry
import io.github.nakulov.strata.dagger.entry.createNestedScreenEntry
import io.github.nakulov.strata.dagger.fixture.SearchParams
import io.github.nakulov.strata.dagger.fixture.SearchRoute
import io.github.nakulov.strata.dagger.graph.QUERY
import io.github.nakulov.strata.dagger.graph.ResultsView
import io.github.nakulov.strata.dagger.graph.ResultsViewModel

// ResultsViewModel — ViewModel обычного экрана: ни в одном контейнере её нет.
@ScreenEntry
internal val lostEntry =
    createNestedScreenEntry<SearchRoute.Lost, ResultsViewModel, SearchParams, ResultsView, ResultsViewModel>(
        paramsFunction = { _, _ -> SearchParams(query = QUERY) },
    )
```

`strata-dagger/src/desktopTest/kotlin/io/github/nakulov/strata/dagger/graph/overview/OverviewViewModel.kt` — правка:

```diff
@@ -1,5 +1,6 @@
 package io.github.nakulov.strata.dagger.graph.overview
 
+import io.github.nakulov.strata.dagger.entry.OVERVIEW_SUMMARY
 import io.github.nakulov.strata.dagger.entry.OVERVIEW_TITLE
 import io.github.nakulov.strata.dagger.fixture.SearchViewState
 import io.github.nakulov.strata.dagger.graph.ResultsRouter
@@ -20,6 +21,8 @@ class OverviewViewModel
     eventClass = NoEvents::class,
 ) {
 
+    val summary = OVERVIEW_SUMMARY
+
     override val viewState: StateFlow<SearchViewState> = MutableStateFlow(SearchViewState(query = OVERVIEW_TITLE))
 
     override val actions: NoActions = NoActions
```

`strata-dagger/src/desktopTest/kotlin/io/github/nakulov/strata/dagger/graph/overview/SummaryEntry.kt`:

```kotlin
package io.github.nakulov.strata.dagger.graph.overview

import io.github.nakulov.strata.dagger.entry.ScreenEntry
import io.github.nakulov.strata.dagger.entry.createNestedScreenEntry
import io.github.nakulov.strata.dagger.fixture.SearchParams
import io.github.nakulov.strata.dagger.fixture.SearchRoute
import io.github.nakulov.strata.dagger.graph.ResultsView
import io.github.nakulov.strata.dagger.graph.ResultsViewModel

// Экран показывает то, что взял у ViewModel контейнера.
@ScreenEntry
internal val summaryEntry =
    createNestedScreenEntry<SearchRoute.Summary, OverviewViewModel, SearchParams, ResultsView, ResultsViewModel>(
        paramsFunction = { _, overview -> SearchParams(query = overview.summary) },
    )
```

`strata-screen/src/commonTest/kotlin/io/github/nakulov/strata/screen/viewmodel/RequireViewModelSpec.kt` — правка:

```diff
@@ -29,7 +29,7 @@ class RequireViewModelSpec : BehaviorSpec({
             owner.requireViewModel<ContainerTestViewModel>()
         }
     }
-    shouldThrowWithMessageTest<IllegalStateException>(message = NOT_CREATED_MESSAGE) {
+    shouldThrowWithMessageTest<IllegalStateException>(message = NOT_FOUND_MESSAGE) {
         owner.requireViewModel<ContainerTestViewModel>()
     }
 })
```

`strata-screen/src/commonTest/kotlin/io/github/nakulov/strata/screen/viewmodel/RequireViewModelSpecData.kt` — правка:

```diff
@@ -1,3 +1,4 @@
 package io.github.nakulov.strata.screen.viewmodel
 
-const val NOT_CREATED_MESSAGE = "ViewModel контейнера не создана: оболочка мастера — StrataContainerScreen"
+const val NOT_FOUND_MESSAGE =
+    "ContainerTestViewModel не найдена в ближайшем контейнере: открой экран внутри контейнера с этой ViewModel"
```

- [x] 2. Запустить `./gradlew :strata-screen:desktopTest --tests '*RequireViewModelSpec*'` — падает: `Unexpected exception message: expected:<"ContainerTestViewModel не найдена в ближайшем контейнере: открой экран внутри контейнера с этой ViewModel"> but was:<"ViewModel контейнера не создана: оболочка мастера — StrataContainerScreen">`

- [x] 3. Минимальный код: новый текст в `RequireViewModel.kt`; раздел README «Экран с данными контейнера»

`strata-dagger/README.md` — правка:

````diff
@@ -149,6 +149,28 @@ internal val homeEntry = createContainerEntry<HomeRoute, HomeStacks, HomeView, H
 internal val homeEntry = createCustomContainerEntry<HomeRoute, HomeStacks, HomeScreen>()
 ```
 
+## Экран с данными контейнера
+
+Шаги мастера работают с одной фичей, и живёт она в контейнере. Экран берёт её у ViewModel контейнера:
+
+```kotlin
+class CategoryParams(val handle: FeatureHandle<FilterAction, FilterState>)
+
+@ScreenEntry
+internal val categoryEntry =
+    createNestedScreenEntry<CategoryRoute, FilterViewModel, CategoryParams, CategoryView, CategoryViewModel>(
+        paramsFunction = { _, filter -> CategoryParams(filter.handle) },
+    )
+```
+
+`FilterViewModel` — ViewModel контейнера. `CategoryParams` экран получает через `@Inject`, как обычные
+[данные из маршрута](#данные-из-маршрута). Экрану со своим классом — `createCustomNestedScreenEntry`.
+
+- Контейнер — ближайший, в котором открыт экран. Открыть экран в другом контейнере — ошибка при показе: «FilterViewModel
+  не найдена в ближайшем контейнере».
+- Экрану, которому от контейнера ничего не нужно, хватает `createScreenEntry`: внутри контейнера он работает так же, как
+  вне его.
+
 ## Модули экрана
 
 Зависимость, которую Dagger не создаст сам, отдаёт модуль. Если она нужна одному экрану, назови модуль в объявлении:
@@ -293,7 +315,8 @@ interface SearchTestComponent {
 - модуль экрана не подключён к приложению совсем;
 - маршрут экрана, собранного руками, повторяет объявленный;
 - у экрана нет объявления, а у его ViewModel нет `@Inject`;
-- экран открывается по двум маршрутам, а объявлен один.
+- экран открывается по двум маршрутам, а объявлен один;
+- экран с данными контейнера открыт в другом контейнере.
 
 ## Сколько живут части экрана
 
````

`strata-screen/src/commonMain/kotlin/io/github/nakulov/strata/screen/viewmodel/RequireViewModel.kt` — правка:

```diff
@@ -6,7 +6,8 @@ import androidx.lifecycle.ViewModelStoreOwner
 import androidx.lifecycle.viewmodel.CreationExtras
 import kotlin.reflect.KClass
 
-private const val NOT_CREATED = "ViewModel контейнера не создана: оболочка мастера — StrataContainerScreen"
+private const val NOT_FOUND =
+    "не найдена в ближайшем контейнере: открой экран внутри контейнера с этой ViewModel"
 
 /**
  * Достаёт ViewModel, которую уже создал владелец хранилища. Сама её не создаёт.
@@ -36,7 +37,7 @@ public inline fun <reified VM : ViewModel> ViewModelStoreOwner.requireViewModel(
 internal fun <VM : ViewModel> ViewModelStoreOwner.requireViewModel(viewModelClass: KClass<VM>): VM {
     val refusingFactory = object : ViewModelProvider.Factory {
         override fun <T : ViewModel> create(modelClass: KClass<T>, extras: CreationExtras): T {
-            error(NOT_CREATED)
+            error(message = "${modelClass.simpleName} $NOT_FOUND")
         }
     }
     return ViewModelProvider.create(viewModelStore, refusingFactory)
```

- [x] 4. Запустить `./gradlew :strata-screen:desktopTest --tests '*RequireViewModelSpec*' :strata-dagger:desktopTest --tests '*CreateNestedScreenEntrySpec*'` — `BUILD SUCCESSFUL`

- [x] 5. Проверки языка: запустить `./gradlew :strata-screen:check :strata-dagger:check` — `BUILD SUCCESSFUL`

- [x] 6. Коммит «Показать данные контейнера на экране и назвать чужой контейнер» — тест и код вместе

### Приёмка
- [x] Запустить `./gradlew build` — `BUILD SUCCESSFUL`, код выхода 0
- [x] Экран берёт данные у ViewModel контейнера, в чужом контейнере — новый текст — `CreateNestedScreenEntrySpec`
- [x] В ядре изменены только `RequireViewModel.kt` и его тест

## PR 7: Ошибки в объявлении контейнера останавливают сборку
**Объём:** `strata-dagger-ksp` — проверки; README — таблица ошибок; ≈ 12 файлов

### Задача 7: проверки класса стеков и забытые классы контейнеров
- Изменить: `strata-dagger-gradle-test/src/test/kotlin/io/github/nakulov/strata/dagger/gradle/test/UserProjectSpecData.kt:288` — новый совет для забытой ViewModel
- Изменить: `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/entry/ContainerContentReader.kt:11` — ошибки класса стеков в сообщениях объявления
- Создать: `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/entry/StacksMistakes.kt` — ошибки в классе стеков
- Изменить: `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/forgotten/ForgottenClasses.kt:6` — забытые экраны и забытые контейнеры
- Изменить: `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/forgotten/ForgottenScreens.kt:13` — базовый класс и функция объявления параметрами
- Изменить: `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/forgotten/ForgottenViewModels.kt:47` — совет с обеими функциями объявления
- Создать: `strata-dagger-ksp/src/test/kotlin/io/github/nakulov/strata/dagger/ksp/entry/StacksMistakesSpec.kt` — ошибки класса стеков
- Создать: `strata-dagger-ksp/src/test/kotlin/io/github/nakulov/strata/dagger/ksp/entry/StacksMistakesSpecData.kt` — исходники и тексты ошибок
- Изменить: `strata-dagger-ksp/src/test/kotlin/io/github/nakulov/strata/dagger/ksp/forgotten/ForgottenScreensSpec.kt:56` — контейнер без объявления
- Изменить: `strata-dagger-ksp/src/test/kotlin/io/github/nakulov/strata/dagger/ksp/forgotten/ForgottenScreensSpecData.kt:14` — исходники контейнеров и тексты ошибок
- Изменить: `strata-dagger-ksp/src/test/kotlin/io/github/nakulov/strata/dagger/ksp/forgotten/ForgottenViewModelsSpecData.kt:7` — новый текст совета
- Изменить: `strata-dagger/README.md:295` — строки таблицы ошибок

- [x] 1. Падающий тест: класс стеков без `@Inject` или с `@ScreenScope`; свой класс контейнера без объявления; совет для забытой ViewModel называет обе функции

`strata-dagger-gradle-test/src/test/kotlin/io/github/nakulov/strata/dagger/gradle/test/UserProjectSpecData.kt` — правка:

```diff
@@ -285,7 +285,7 @@ fun makeDeletedScreen(): Map<String, String?> {
 fun makeForgottenViewModel(): List<String> {
     return listOf(
         "user/search/filter/viewmodel/FilterViewModel.kt:12: Экран с FilterViewModel не объявлен: добавь " +
-            "@ScreenEntry с createScreenEntry<…, FilterViewModel>()",
+            "@ScreenEntry с createScreenEntry<…, FilterViewModel>() или createContainerEntry<…, FilterViewModel>()",
     )
 }
 
```

`strata-dagger-ksp/src/test/kotlin/io/github/nakulov/strata/dagger/ksp/entry/StacksMistakesSpec.kt`:

```kotlin
package io.github.nakulov.strata.dagger.ksp.entry

import io.github.nakulov.kotestkit.case
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.kotestkit.withGivens
import io.github.nakulov.strata.dagger.ksp.SCREEN_CODE
import io.github.nakulov.strata.dagger.ksp.fixture.compileEntry
import io.kotest.core.spec.style.BehaviorSpec

class StacksMistakesSpec : BehaviorSpec({
    withGivens(
        nameFn = { case -> "класс стеков: ${case.arg1}" },
        case(
            arg1 = "без @Inject",
            arg2 = makeManualStacks(),
            arg3 = makeManualStacksError(),
        ),
        case(
            arg1 = "с @ScreenScope",
            arg2 = makeScopedStacks(),
            arg3 = makeScopedStacksError(),
        ),
        // Все ошибки сразу: иначе их пришлось бы исправлять по одной за сборку.
        case(
            arg1 = "без @Inject вместе со своим классом контейнера",
            arg2 = makeMistakenContainer(),
            arg3 = makeMistakenContainerErrors(),
        ),
    ) { _, code, expected ->
        shouldReturnTest(expected) { compileEntry(SCREEN_CODE, code).outcome }
    }
})
```

`strata-dagger-ksp/src/test/kotlin/io/github/nakulov/strata/dagger/ksp/entry/StacksMistakesSpecData.kt`:

```kotlin
package io.github.nakulov.strata.dagger.ksp.entry

import io.github.nakulov.strata.dagger.ksp.COMPILATION_ERROR
import io.github.nakulov.strata.dagger.ksp.VIEW_MODEL_CODE

// Первая строка кода случая в makeContainerCode.
private const val ENTRY_PLACE = "Source1.kt:15"
private const val NO_STACKS_INJECT_ERROR =
    "$ENTRY_PLACE: Добавь @Inject конструктору HomeStacks: стеки создаёт Dagger"
private const val PLAIN_ENTRY =
    "@ScreenEntry internal val homeEntry = createContainerEntry<HomeRoute, HomeStacks, HomeView, SearchViewModel>()"
private const val CUSTOM_ENTRY =
    "@ScreenEntry internal val homeEntry = createCustomContainerEntry<HomeRoute, HomeStacks, HomeScreen>()"
private const val MANUAL_STACKS = "class HomeStacks : HomeStacksBase()"

fun makeManualStacks(): String {
    return makeContainerCode(
        code = """$PLAIN_ENTRY
        $MANUAL_STACKS""",
    )
}

fun makeManualStacksError(): List<String> {
    return listOf(COMPILATION_ERROR, NO_STACKS_INJECT_ERROR)
}

fun makeScopedStacks(): String {
    return makeContainerCode(
        code = """$PLAIN_ENTRY
        @ScreenScope class HomeStacks @Inject constructor() : HomeStacksBase()""",
    )
}

fun makeScopedStacksError(): List<String> {
    return listOf(
        COMPILATION_ERROR,
        "$ENTRY_PLACE: Убери @ScreenScope с HomeStacks: стеки нужны раньше, чем создан экран",
    )
}

fun makeMistakenContainer(): String {
    return makeContainerCode(
        code = """$CUSTOM_ENTRY
        $MANUAL_STACKS
        class HomeScreen(parts: ScreenParts<HomeView, SearchViewModel, SearchRouter>) :
            InjectedContainerScreen<SearchViewState, NoEvents, NoActions, SearchRouter, SearchViewModel>(
                SearchViewModel::class,
                parts,
            )""",
    )
}

fun makeMistakenContainerErrors(): List<String> {
    return listOf(
        COMPILATION_ERROR,
        NO_STACKS_INJECT_ERROR,
        "$ENTRY_PLACE: Добавь @Inject конструктору HomeScreen: экран создаёт Dagger",
    )
}

// Без компонента приложения: иначе к ошибке объявления добавилась бы ошибка Dagger о ненайденном модуле экрана.
private fun makeContainerCode(code: String): String {
    return """
        package search

        import androidx.compose.runtime.Composable
        import io.github.nakulov.strata.dagger.container.*
        import io.github.nakulov.strata.dagger.entry.*
        import io.github.nakulov.strata.dagger.scope.ScreenScope
        import io.github.nakulov.strata.dagger.screen.*
        import io.github.nakulov.strata.navigation.Route
        import io.github.nakulov.strata.navigation.screen.ContainerScope
        import io.github.nakulov.strata.screen.news.*
        import io.github.nakulov.strata.screen.view.*
        import io.github.nakulov.strata.screen.viewmodel.StrataViewModel
        import javax.inject.Inject
        import kotlinx.coroutines.flow.*
        $code
        $VIEW_MODEL_CODE

        class HomeRoute : Route

        abstract class HomeStacksBase : ContainerStacks<HomeRoute> {
            override fun createStartRoutes(route: HomeRoute): List<Route> = listOf(SearchRoute)
        }

        class HomeView @Inject constructor() : StrataContainerView<SearchViewState, NoEvents, NoActions>() {
            @Composable
            override fun Content(scope: ContainerScope, state: SearchViewState, actions: NoActions) = Unit
        }
    """
}
```

`strata-dagger-ksp/src/test/kotlin/io/github/nakulov/strata/dagger/ksp/forgotten/ForgottenScreensSpec.kt` — правка:

```diff
@@ -54,7 +54,34 @@ class ForgottenScreensSpec : BehaviorSpec({
         shouldReturnTest(expected) { compileEntry(SCREEN_CODE, code).outcome }
     }
 
+    // Контейнеры — второй набор ForgottenClasses. Остальные случаи у них общие с экранами.
+    withGivens(
+        nameFn = { case -> "класс контейнера: ${case.arg1}" },
+        // Ошибка одна: о ViewModel этого контейнера второго сообщения нет.
+        case(
+            arg1 = "без объявления",
+            arg2 = makeForgottenContainer(),
+            arg3 = makeForgottenContainerError(),
+        ),
+        case(
+            arg1 = "abstract без объявления",
+            arg2 = makeBaseContainer(),
+            arg3 = makeCompiled(),
+        ),
+        case(
+            arg1 = "объявлен",
+            arg2 = makeDeclaredContainer(),
+            arg3 = makeCompiled(),
+        ),
+    ) { _, code, expected ->
+        shouldReturnTest(expected) { compileEntry(SCREEN_CODE, code).outcome }
+    }
+
     shouldReturnTest(expected = SCREENS_CODE, options = TestOptions(name = "сводный файл называет класс экрана")) {
         compileEntry(SCREEN_CODE, makeDeclaredScreen()).files["StrataScreens.kt"]
     }
+
+    shouldReturnTest(expected = CONTAINERS_CODE, options = TestOptions(name = "сводный файл называет контейнер")) {
+        compileEntry(SCREEN_CODE, makeDeclaredContainer()).files["StrataContainers.kt"]
+    }
 })
```

`strata-dagger-ksp/src/test/kotlin/io/github/nakulov/strata/dagger/ksp/forgotten/ForgottenScreensSpecData.kt` — правка:

```diff
@@ -12,11 +12,22 @@ private const val BASE =
     "InjectedScreen<SearchViewState, NoEvents, NoActions, SearchRouter, SearchViewModel>(SearchViewModel::class, parts)"
 private const val SCREEN = "class SearchScreen @Inject constructor($PARAMETERS) : $BASE"
 
+private const val CONTAINER_PARAMETERS = "parts: ScreenParts<HomeView, SearchViewModel, SearchRouter>"
+private const val CONTAINER_BASE =
+    "InjectedContainerScreen<SearchViewState, NoEvents, NoActions, SearchRouter, SearchViewModel>(" +
+        "SearchViewModel::class, parts)"
+private const val CONTAINER = "class HomeScreen @Inject constructor($CONTAINER_PARAMETERS) : $CONTAINER_BASE"
+
 const val SCREENS_CODE = """// search.SearchScreen
 package io.github.nakulov.strata.dagger.index
 
 """
 
+const val CONTAINERS_CODE = """// search.HomeScreen
+package io.github.nakulov.strata.dagger.index
+
+"""
+
 fun makeForgottenScreen(): String {
     return makeScreenCode(code = SCREEN)
 }
@@ -104,6 +115,66 @@ fun makeDeclaredScreen(): String {
     )
 }
 
+fun makeForgottenContainer(): String {
+    return makeContainerCode(code = CONTAINER)
+}
+
+fun makeForgottenContainerError(): List<String> {
+    return listOf(
+        COMPILATION_ERROR,
+        "Source1.kt:14: Экран HomeScreen не объявлен: добавь @ScreenEntry с " +
+            "createCustomContainerEntry<…, HomeScreen>(). Если это базовый класс, сделай его abstract",
+    )
+}
+
+fun makeBaseContainer(): String {
+    return makeContainerCode(
+        code = """
+        @ScreenEntry
+        internal val homeEntry = createContainerEntry<HomeRoute, HomeStacks, HomeView, SearchViewModel>()
+        abstract class HomeScreen($CONTAINER_PARAMETERS) : $CONTAINER_BASE""",
+    )
+}
+
+fun makeDeclaredContainer(): String {
+    return makeContainerCode(
+        code = """
+        @ScreenEntry internal val homeEntry = createCustomContainerEntry<HomeRoute, HomeStacks, HomeScreen>()
+        $CONTAINER""",
+    )
+}
+
+private fun makeContainerCode(code: String): String {
+    return """
+        package search
+
+        import androidx.compose.runtime.Composable
+        import io.github.nakulov.strata.dagger.container.*
+        import io.github.nakulov.strata.dagger.entry.*
+        import io.github.nakulov.strata.dagger.screen.*
+        import io.github.nakulov.strata.navigation.Route
+        import io.github.nakulov.strata.navigation.screen.ContainerScope
+        import io.github.nakulov.strata.screen.news.*
+        import io.github.nakulov.strata.screen.view.*
+        import io.github.nakulov.strata.screen.viewmodel.StrataViewModel
+        import javax.inject.Inject
+        import kotlinx.coroutines.flow.*
+        $code
+        $VIEW_MODEL_CODE
+
+        class HomeRoute : Route
+
+        class HomeStacks @Inject constructor() : ContainerStacks<HomeRoute> {
+            override fun createStartRoutes(route: HomeRoute): List<Route> = listOf(SearchRoute)
+        }
+
+        class HomeView @Inject constructor() : StrataContainerView<SearchViewState, NoEvents, NoActions>() {
+            @Composable
+            override fun Content(scope: ContainerScope, state: SearchViewState, actions: NoActions) = Unit
+        }
+    """
+}
+
 private fun makeScreenCode(code: String): String {
     return """
         package search
```

`strata-dagger-ksp/src/test/kotlin/io/github/nakulov/strata/dagger/ksp/forgotten/ForgottenViewModelsSpecData.kt` — правка:

```diff
@@ -4,11 +4,11 @@ import io.github.nakulov.strata.dagger.ksp.COMPILATION_ERROR
 
 // Первая строка кода случая в makeModuleCode.
 private const val CODE_PLACE = "Source1.kt:11"
-private const val ITEM_FORGOTTEN =
-    "Экран с ItemViewModel не объявлен: добавь @ScreenEntry с createScreenEntry<…, ItemViewModel>()"
+private const val ITEM_FORGOTTEN = "Экран с ItemViewModel не объявлен: добавь @ScreenEntry с " +
+    "createScreenEntry<…, ItemViewModel>() или createContainerEntry<…, ItemViewModel>()"
 private const val ITEM_ERROR = "$CODE_PLACE: $ITEM_FORGOTTEN"
-private const val PROMO_FORGOTTEN =
-    "Экран с PromoViewModel не объявлен: добавь @ScreenEntry с createScreenEntry<…, PromoViewModel>()"
+private const val PROMO_FORGOTTEN = "Экран с PromoViewModel не объявлен: добавь @ScreenEntry с " +
+    "createScreenEntry<…, PromoViewModel>() или createContainerEntry<…, PromoViewModel>()"
 private const val PRIVATE_ERROR = "$CODE_PLACE: Объявление экрана не может быть private: сделай его internal"
 
 const val VIEW_MODELS_CODE = """// search.ItemViewModel
```

- [x] 2. Запустить `./gradlew :strata-dagger-ksp:test --tests '*StacksMistakesSpec*' --tests '*Forgotten*'` — падает: 12 случаев на сравнении ошибок сборки, например «Element differ at index: [1]», ожидалось «Source1.kt:14: Экран HomeScreen не объявлен: добавь @ScreenEntry с createCustomContainerEntry<…, HomeScreen>()…»

- [x] 3. Минимальный код: `StacksMistakes` и поиск забытых классов отдельно для экранов и контейнеров

`strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/entry/ContainerContentReader.kt` — правка:

```diff
@@ -9,10 +9,15 @@ internal class ContainerContentReader(
     private val contentReader: ContentReader,
 ) : ContentReader {
 
+    private val mistakes = StacksMistakes()
+
     override fun read(types: List<KSType>): ContentReading? {
         val stacks = types.first()
             .expandAlias()
-        val reading = contentReader.read(types.drop(n = 1))
-        return reading?.copy(kind = ScreenKind.Container(stacks = stacks.toTypeName()))
+        val reading = contentReader.read(types.drop(n = 1)) ?: return null
+        return reading.copy(
+            kind = ScreenKind.Container(stacks = stacks.toTypeName()),
+            messages = mistakes.find(stacks) + reading.messages,
+        )
     }
 }
```

`strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/entry/StacksMistakes.kt`:

```kotlin
package io.github.nakulov.strata.dagger.ksp.entry

import com.google.devtools.ksp.symbol.KSClassDeclaration
import com.google.devtools.ksp.symbol.KSType
import io.github.nakulov.strata.dagger.ksp.symbol.StrataTypes
import io.github.nakulov.strata.dagger.ksp.symbol.getShortName
import io.github.nakulov.strata.dagger.ksp.symbol.hasAnnotation
import io.github.nakulov.strata.dagger.ksp.symbol.isInjected

// Находит ошибки в классе стеков контейнера. Маршрут стеков сверяет компилятор: его связывает ContainerStacks.
internal class StacksMistakes {

    fun find(stacks: KSType): List<String> {
        val name = stacks.getShortName()
        val stacksClass = stacks.declaration as KSClassDeclaration
        return listOfNotNull(
            "Добавь @Inject конструктору $name: стеки создаёт Dagger"
                .takeIf { _ -> !stacksClass.isInjected() },
            "Убери @ScreenScope с $name: стеки нужны раньше, чем создан экран"
                .takeIf { _ -> stacksClass.hasAnnotation(StrataTypes.SCREEN_SCOPE) },
        )
    }
}
```

`strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/forgotten/ForgottenClasses.kt` — правка:

```diff
@@ -4,40 +4,56 @@ import com.google.devtools.ksp.processing.CodeGenerator
 import com.google.devtools.ksp.processing.KSPLogger
 import com.google.devtools.ksp.processing.Resolver
 import io.github.nakulov.strata.dagger.ksp.entry.ScreenContent
+import io.github.nakulov.strata.dagger.ksp.symbol.StrataTypes
 
-// Классы модуля, которые должно назвать объявление экрана: ViewModel и свои классы экранов.
+// Классы модуля, которые должно назвать объявление экрана: ViewModel и свои классы экранов и контейнеров.
 internal class ForgottenClasses(
     codeGenerator: CodeGenerator,
     logger: KSPLogger,
 ) {
 
     private val viewModels = ForgottenViewModels(codeGenerator, logger)
-    private val screens = ForgottenScreens(codeGenerator, logger)
+    private val screens = listOf(
+        ForgottenScreens(
+            codeGenerator = codeGenerator,
+            logger = logger,
+            screenBase = StrataTypes.INJECTED_SCREEN,
+            fileName = "StrataScreens",
+            entryFunction = "createCustomScreenEntry",
+        ),
+        ForgottenScreens(
+            codeGenerator = codeGenerator,
+            logger = logger,
+            screenBase = StrataTypes.INJECTED_CONTAINER_SCREEN,
+            fileName = "StrataContainers",
+            entryFunction = "createCustomContainerEntry",
+        ),
+    )
 
     fun addDeclared(content: ScreenContent) {
         viewModels.addDeclared(content.viewModel)
         if (content is ScreenContent.Custom) {
-            screens.addDeclared(content.screen)
+            screens.forEach { forgotten -> forgotten.addDeclared(content.screen) }
         }
     }
 
     // Вызывается в каждом проходе: класс из прошлого прохода KSP показать уже не может и падает.
     fun updateInjected(resolver: Resolver) {
         viewModels.updateInjected(resolver)
-        screens.updateInjected(resolver)
+        screens.forEach { forgotten -> forgotten.updateInjected(resolver) }
     }
 
     // Вызывается, когда прочитаны все объявления.
     fun generateFiles() {
         viewModels.generateFile()
-        screens.generateFile()
+        screens.forEach { forgotten -> forgotten.generateFile() }
     }
 
     // Класс экрана без объявления и его ViewModel — одна причина, поэтому сообщение только об экране.
     fun report() {
-        screens.findViewModels()
+        screens.flatMap { forgotten -> forgotten.findViewModels() }
             .forEach { viewModel -> viewModels.addDeclared(viewModel) }
-        screens.report()
+        screens.forEach { forgotten -> forgotten.report() }
         viewModels.report()
     }
 }
```

`strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/forgotten/ForgottenScreens.kt` — правка:

```diff
@@ -10,20 +10,23 @@ import com.squareup.kotlinpoet.TypeName
 import com.squareup.kotlinpoet.ksp.toClassName
 import io.github.nakulov.strata.dagger.ksp.entry.CustomScreenTypesReader
 import io.github.nakulov.strata.dagger.ksp.injected.InjectedClasses
-import io.github.nakulov.strata.dagger.ksp.symbol.StrataTypes
 
 // Классы экранов с @Inject, которые не называет ни одно объявление модуля: такой класс молча не использовался бы, даже
-// если экран с теми же View и ViewModel объявлен без него.
+// если экран с теми же View и ViewModel объявлен без него. screenBase — базовый класс Strata: у экрана и у контейнера
+// он разный, а entryFunction — функция, которой такой класс объявляют.
 internal class ForgottenScreens(
     codeGenerator: CodeGenerator,
     private val logger: KSPLogger,
+    screenBase: String,
+    fileName: String,
+    private val entryFunction: String,
 ) {
 
-    private val typesReader = CustomScreenTypesReader(StrataTypes.INJECTED_SCREEN)
+    private val typesReader = CustomScreenTypesReader(screenBase)
     private val injected = InjectedClasses(
         codeGenerator,
-        StrataTypes.INJECTED_SCREEN,
-        fileName = "StrataScreens",
+        screenBase,
+        fileName,
     )
     private val declared = mutableSetOf<TypeName>()
     private var viewModels = emptyMap<ClassName, ClassName>()
@@ -64,7 +67,7 @@ internal class ForgottenScreens(
     private fun createMessage(screen: KSClassDeclaration): String {
         val name = screen.simpleName
             .asString()
-        return "Экран $name не объявлен: добавь @ScreenEntry с createCustomScreenEntry<…, $name>(). " +
+        return "Экран $name не объявлен: добавь @ScreenEntry с $entryFunction<…, $name>(). " +
             "Если это базовый класс, сделай его abstract"
     }
 }
```

`strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/forgotten/ForgottenViewModels.kt` — правка:

```diff
@@ -44,7 +44,8 @@ internal class ForgottenViewModels(
     private fun createMessage(viewModel: KSClassDeclaration): String {
         val name = viewModel.simpleName
             .asString()
-        val message = "Экран с $name не объявлен: добавь @ScreenEntry с createScreenEntry<…, $name>()"
+        val message = "Экран с $name не объявлен: добавь @ScreenEntry с createScreenEntry<…, $name>() или " +
+            "createContainerEntry<…, $name>()"
         return if (Modifier.OPEN in viewModel.modifiers) {
             "$message. Если это базовый класс, убери @Inject"
         } else {
```

`strata-dagger/README.md` — правка:

```diff
@@ -293,6 +293,8 @@ interface SearchTestComponent {
 | `Экран SearchScreen не объявлен`                    | добавь объявление; базовый класс сделай `abstract`                    |
 | `Добавь @Inject конструктору SearchScreen`          | поставь `@Inject`: свой класс экрана создаёт Dagger                   |
 | `Убери @ScreenScope с SearchScreen`                 | убери аннотацию: экран создаётся заново при каждом повороте           |
+| `Добавь @Inject конструктору HomeStacks`            | поставь `@Inject`: стеки контейнера создаёт Dagger                    |
+| `Убери @ScreenScope с HomeStacks`                   | убери аннотацию: стеки создаются раньше контейнера                    |
 | `@ContractEntry ставится на функцию верхнего уровня`| вынеси функцию из класса, убери параметры, верни `ScreenContract`     |
 | `Контракт не может быть private`                    | сделай функцию `internal`: её вызывает созданный код                  |
 | `Контракт orders.OrdersContract объявлен дважды`    | оставь одну функцию: все они названы в тексте ошибки                  |
```

- [x] 4. Запустить `./gradlew :strata-dagger-ksp:test --tests '*StacksMistakesSpec*' --tests '*Forgotten*'` — `BUILD SUCCESSFUL`

- [x] 5. Проверки языка: запустить `./gradlew :strata-dagger-ksp:check :strata-dagger:check :strata-dagger-gradle-test:check` — `BUILD SUCCESSFUL`

- [x] 6. Коммит «Останавливать сборку на ошибках в объявлении контейнера» — тест и код вместе

### Приёмка
- [x] Запустить `./gradlew build` — `BUILD SUCCESSFUL`, код выхода 0
- [x] Каждая ошибка сборки из решения 3 груминга есть в тестах с текстом и строкой
- [x] О забытом контейнере — одно сообщение: его ViewModel забытой не называется

## PR 8: Проект пользователя собирает контейнер из экранов других модулей
**Объём:** `strata-dagger-gradle-test` — проект пользователя и его спека; ≈ 16 файлов

### Задача 8: модуль `home` в проекте пользователя
- Изменить: `strata-dagger-gradle-test/project/app-android/build.gradle.kts:21` — подключён `home`
- Изменить: `strata-dagger-gradle-test/project/app-desktop/build.gradle.kts:18` — подключён `home`
- Создать: `strata-dagger-gradle-test/project/home/build.gradle.kts` — сборка модуля контейнера
- Создать: `strata-dagger-gradle-test/project/home/src/commonMain/kotlin/user/home/HomeEntry.kt` — объявление контейнера со своим классом
- Создать: `strata-dagger-gradle-test/project/home/src/commonMain/kotlin/user/home/main/HomeScreen.kt` — свой класс контейнера
- Создать: `strata-dagger-gradle-test/project/home/src/commonMain/kotlin/user/home/main/router/HomeRoute.kt` — маршрут контейнера
- Создать: `strata-dagger-gradle-test/project/home/src/commonMain/kotlin/user/home/main/router/HomeStacks.kt` — стеки из двух контрактов
- Создать: `strata-dagger-gradle-test/project/home/src/commonMain/kotlin/user/home/main/view/HomeView.kt` — View контейнера
- Создать: `strata-dagger-gradle-test/project/home/src/commonMain/kotlin/user/home/main/viewmodel/HomeViewModel.kt` — ViewModel контейнера
- Создать: `strata-dagger-gradle-test/project/search-api/build.gradle.kts` — сборка модуля контракта
- Создать: `strata-dagger-gradle-test/project/search-api/src/commonMain/kotlin/user/search/api/SearchContract.kt` — контракт экрана поиска
- Изменить: `strata-dagger-gradle-test/project/search/build.gradle.kts:14` — зависимость от `search-api`
- Создать: `strata-dagger-gradle-test/project/search/src/commonMain/kotlin/user/search/CreateSearchContract.kt` — контракт в графе приложения
- Изменить: `strata-dagger-gradle-test/project/settings.gradle.kts:59` — два новых модуля
- Изменить: `strata-dagger-gradle-test/src/test/kotlin/io/github/nakulov/strata/dagger/gradle/test/UserProjectSpec.kt:67` — сборки с контейнером и пересборка его объявления
- Изменить: `strata-dagger-gradle-test/src/test/kotlin/io/github/nakulov/strata/dagger/gradle/test/UserProjectSpecData.kt:7` — ожидаемые маршруты, исходник объявления, текст ошибки

- [x] 1. Тест: контейнер есть в сборках Android и desktop; объявление контейнера удалено — ошибка, возвращено — сборка без `clean`

`strata-dagger-gradle-test/src/test/kotlin/io/github/nakulov/strata/dagger/gradle/test/UserProjectSpec.kt` — правка:

```diff
@@ -64,7 +64,11 @@ class UserProjectSpec : BehaviorSpec({
         case(
             arg1 = "первая сборка",
             arg2 = emptyMap(),
-            arg3 = makeDesktopBuild(HISTORY_ROUTE, SEARCH_ROUTE),
+            arg3 = makeDesktopBuild(
+                HISTORY_ROUTE,
+                HOME_ROUTE,
+                SEARCH_ROUTE,
+            ),
         ),
         case(
             arg1 = "экран добавлен",
@@ -72,6 +76,7 @@ class UserProjectSpec : BehaviorSpec({
             arg3 = makeDesktopBuild(
                 FILTER_ROUTE,
                 HISTORY_ROUTE,
+                HOME_ROUTE,
                 SEARCH_ROUTE,
             ),
         ),
@@ -80,6 +85,7 @@ class UserProjectSpec : BehaviorSpec({
             arg2 = makeChangedRoute(),
             arg3 = makeDesktopBuild(
                 HISTORY_ROUTE,
+                HOME_ROUTE,
                 RECENT_ROUTE,
                 SEARCH_ROUTE,
             ),
@@ -116,13 +122,18 @@ class UserProjectSpec : BehaviorSpec({
             arg3 = makeDesktopBuild(
                 FILTER_ROUTE,
                 HISTORY_ROUTE,
+                HOME_ROUTE,
                 SEARCH_ROUTE,
             ),
         ),
         case(
             arg1 = "экран удалён целиком",
             arg2 = makeDeletedScreen(),
-            arg3 = makeDesktopBuild(HISTORY_ROUTE, SEARCH_ROUTE),
+            arg3 = makeDesktopBuild(
+                HISTORY_ROUTE,
+                HOME_ROUTE,
+                SEARCH_ROUTE,
+            ),
         ),
     ) { _, sources, expected ->
         `when` {
@@ -173,7 +184,26 @@ class UserProjectSpec : BehaviorSpec({
             rebuiltProject.replaceSources(sources)
             val build = rebuiltProject.createBuild(listOf(DESKTOP_RUN))
             then {
-                build shouldBe makeDesktopBuild(HISTORY_ROUTE, SEARCH_ROUTE)
+                build shouldBe makeHomeBuild()
+            }
+        }
+    }
+
+    given(name = "пересборка: объявление контейнера удалено, его класс остался") {
+        rebuiltProject.replaceSources(makeDeletedHomeEntry())
+        `when` {
+            val errors = rebuiltProject.findStrataErrors(listOf(DESKTOP_RUN), text = "@ScreenEntry")
+            then {
+                errors shouldBe makeForgottenContainer()
+            }
+        }
+    }
+    given(name = "пересборка: объявление контейнера возвращено") {
+        rebuiltProject.replaceSources(makeReturnedHomeEntry())
+        `when` {
+            val build = rebuiltProject.createBuild(listOf(DESKTOP_RUN))
+            then {
+                build shouldBe makeHomeBuild()
             }
         }
     }
```

`strata-dagger-gradle-test/src/test/kotlin/io/github/nakulov/strata/dagger/gradle/test/UserProjectSpecData.kt` — правка:

```diff
@@ -5,6 +5,7 @@ const val DESKTOP_PROJECT_DIR = "desktop-project"
 const val ANDROID_ASSEMBLE = ":app-android:assembleDebug"
 const val DESKTOP_RUN = ":app-desktop:run"
 const val HISTORY_ROUTE = "HistoryRoute"
+const val HOME_ROUTE = "HomeRoute"
 const val SEARCH_ROUTE = "SearchRoute"
 const val FILTER_ROUTE = "FilterRoute"
 const val RECENT_ROUTE = "RecentRoute"
@@ -46,6 +47,7 @@ private const val HISTORY_SCREEN_PATH = "$HISTORY_SOURCES/main/HistoryScreen.kt"
 
 // Свойство historyEntry в HISTORY_ENTRY_CODE.
 private const val HISTORY_ENTRY_PLACE = "user/history/HistoryEntry.kt:8"
+private const val HOME_ENTRY_PATH = "home/src/commonMain/kotlin/user/home/HomeEntry.kt"
 private const val APP_SOURCES = "app-desktop/src/main/kotlin/user/app"
 
 private const val HISTORY_ENTRY_CODE = """package user.history
@@ -58,6 +60,18 @@ import user.history.main.HistoryScreen
 internal val historyEntry = createCustomScreenEntry<HistoryRoute, HistoryScreen>()
 """
 
+private const val HOME_ENTRY_CODE = """package user.home
+
+import io.github.nakulov.strata.dagger.entry.ScreenEntry
+import io.github.nakulov.strata.dagger.entry.createCustomContainerEntry
+import user.home.main.HomeScreen
+import user.home.main.router.HomeRoute
+import user.home.main.router.HomeStacks
+
+@ScreenEntry
+internal val homeEntry = createCustomContainerEntry<HomeRoute, HomeStacks, HomeScreen>()
+"""
+
 private const val ARCHIVE_ROUTE_CODE = """package user.history
 
 import io.github.nakulov.strata.navigation.Route
@@ -215,10 +229,16 @@ internal fun makeAppsBuild(): UserBuild {
         ),
         androidModules = listOf(
             "CreateHistoryContractModule::class,",
+            "CreateSearchContractModule::class,",
             "HistoryEntryModule::class,",
+            "HomeEntryModule::class,",
             "SearchEntryModule::class,",
         ),
-        desktopRoutes = listOf(HISTORY_ROUTE, SEARCH_ROUTE),
+        desktopRoutes = listOf(
+            HISTORY_ROUTE,
+            HOME_ROUTE,
+            SEARCH_ROUTE,
+        ),
         contractRoutes = listOf(HISTORY_ROUTE),
     )
 }
@@ -226,11 +246,20 @@ internal fun makeAppsBuild(): UserBuild {
 internal fun makeProfileBuild(): UserBuild {
     return makeDesktopBuild(
         HISTORY_ROUTE,
+        HOME_ROUTE,
         "ProfileRoute",
         SEARCH_ROUTE,
     )
 }
 
+internal fun makeHomeBuild(): UserBuild {
+    return makeDesktopBuild(
+        HISTORY_ROUTE,
+        HOME_ROUTE,
+        SEARCH_ROUTE,
+    )
+}
+
 internal fun makeDesktopBuild(vararg routes: String): UserBuild {
     return UserBuild(
         outcomes = listOf(SUCCESS),
@@ -331,6 +360,21 @@ fun makeScopedScreenError(): List<String> {
     )
 }
 
+fun makeDeletedHomeEntry(): Map<String, String?> {
+    return mapOf(HOME_ENTRY_PATH to null)
+}
+
+fun makeReturnedHomeEntry(): Map<String, String?> {
+    return mapOf(HOME_ENTRY_PATH to HOME_ENTRY_CODE)
+}
+
+fun makeForgottenContainer(): List<String> {
+    return listOf(
+        "user/home/main/HomeScreen.kt:13: Экран HomeScreen не объявлен: добавь @ScreenEntry с " +
+            "createCustomContainerEntry<…, HomeScreen>(). Если это базовый класс, сделай его abstract",
+    )
+}
+
 fun makeReplacedContract(): Map<String, String?> {
     return mapOf(
         "$HISTORY_SOURCES/CreateHistoryContract.kt" to null,
@@ -344,7 +388,11 @@ internal fun makeReplacedContractBuild(): UserBuild {
     return UserBuild(
         outcomes = listOf(SUCCESS),
         androidModules = emptyList(),
-        desktopRoutes = listOf(HISTORY_ROUTE, SEARCH_ROUTE),
+        desktopRoutes = listOf(
+            HISTORY_ROUTE,
+            HOME_ROUTE,
+            SEARCH_ROUTE,
+        ),
         contractRoutes = listOf(element = "ArchiveRoute"),
     )
 }
```

- [x] 2. Минимальный код: модули `home` и `search-api` проекта пользователя

`strata-dagger-gradle-test/project/app-android/build.gradle.kts` — правка:

```diff
@@ -19,5 +19,6 @@ kotlin {
 }
 
 dependencies {
+    implementation(project(path = ":home"))
     implementation(project(path = ":search"))
 }
```

`strata-dagger-gradle-test/project/app-desktop/build.gradle.kts` — правка:

```diff
@@ -16,6 +16,7 @@ application {
 val withProfile: Provider<String> = providers.gradleProperty(/* propertyName = */ "withProfile")
 
 dependencies {
+    implementation(project(path = ":home"))
     implementation(project(path = ":search"))
     // Только контракт: сам модуль history приложение не подключает.
     implementation(project(path = ":history-api"))
```

`strata-dagger-gradle-test/project/home/build.gradle.kts`:

```kotlin
plugins {
    id(/* id = */ "org.jetbrains.kotlin.multiplatform")
    id(/* id = */ "com.android.kotlin.multiplatform.library")
    id(/* id = */ "org.jetbrains.kotlin.plugin.compose")
    id(/* id = */ "org.jetbrains.kotlin.plugin.serialization")
    id(/* id = */ "io.github.nakulov.strata.dagger")
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(project(path = ":shared"))
            // Только контракты: самих модулей search и history контейнер не видит.
            implementation(project(path = ":search-api"))
            implementation(project(path = ":history-api"))
        }
    }
}
```

`strata-dagger-gradle-test/project/home/src/commonMain/kotlin/user/home/HomeEntry.kt`:

```kotlin
package user.home

import io.github.nakulov.strata.dagger.entry.ScreenEntry
import io.github.nakulov.strata.dagger.entry.createCustomContainerEntry
import user.home.main.HomeScreen
import user.home.main.router.HomeRoute
import user.home.main.router.HomeStacks

@ScreenEntry
internal val homeEntry = createCustomContainerEntry<HomeRoute, HomeStacks, HomeScreen>()
```

`strata-dagger-gradle-test/project/home/src/commonMain/kotlin/user/home/main/HomeScreen.kt`:

```kotlin
package user.home.main

import io.github.nakulov.strata.dagger.container.InjectedContainerScreen
import io.github.nakulov.strata.dagger.screen.ScreenParts
import io.github.nakulov.strata.screen.news.NoEvents
import io.github.nakulov.strata.screen.news.NoNavigationRouter
import io.github.nakulov.strata.screen.view.NoActions
import user.home.main.view.HomeView
import user.home.main.viewmodel.HomeViewModel
import user.shared.PlainViewState
import javax.inject.Inject

internal class HomeScreen
@Inject constructor(
    parts: ScreenParts<HomeView, HomeViewModel, NoNavigationRouter>,
) : InjectedContainerScreen<PlainViewState, NoEvents, NoActions, NoNavigationRouter, HomeViewModel>(
    HomeViewModel::class,
    parts,
)
```

`strata-dagger-gradle-test/project/home/src/commonMain/kotlin/user/home/main/router/HomeRoute.kt`:

```kotlin
package user.home.main.router

import io.github.nakulov.strata.navigation.Route
import kotlinx.serialization.Serializable

@Serializable
internal data object HomeRoute : Route
```

`strata-dagger-gradle-test/project/home/src/commonMain/kotlin/user/home/main/router/HomeStacks.kt`:

```kotlin
package user.home.main.router

import io.github.nakulov.strata.dagger.container.ContainerStacks
import io.github.nakulov.strata.navigation.Route
import io.github.nakulov.strata.navigation.contract.createRoute
import user.history.api.HistoryContract
import user.search.api.SearchContract
import javax.inject.Inject

// Первые экраны обоих стеков — из других модулей: граф соберётся, только если приложение видит оба контракта.
internal class HomeStacks
@Inject constructor(
    private val search: SearchContract,
    private val history: HistoryContract,
) : ContainerStacks<HomeRoute> {

    override fun createStartRoutes(route: HomeRoute): List<Route> {
        return listOf(search.createRoute(), history.createRoute())
    }
}
```

`strata-dagger-gradle-test/project/home/src/commonMain/kotlin/user/home/main/view/HomeView.kt`:

```kotlin
package user.home.main.view

import androidx.compose.runtime.Composable
import io.github.nakulov.strata.navigation.screen.ContainerScope
import io.github.nakulov.strata.screen.news.NoEvents
import io.github.nakulov.strata.screen.view.NoActions
import io.github.nakulov.strata.screen.view.StrataContainerView
import user.shared.PlainViewState
import javax.inject.Inject

internal class HomeView
@Inject constructor() : StrataContainerView<PlainViewState, NoEvents, NoActions>() {

    @Composable
    override fun Content(
        scope: ContainerScope,
        state: PlainViewState,
        actions: NoActions,
    ) {
        scope.Content()
    }
}
```

`strata-dagger-gradle-test/project/home/src/commonMain/kotlin/user/home/main/viewmodel/HomeViewModel.kt`:

```kotlin
package user.home.main.viewmodel

import io.github.nakulov.strata.screen.news.NoEvents
import io.github.nakulov.strata.screen.news.NoNavigationRouter
import io.github.nakulov.strata.screen.view.NoActions
import io.github.nakulov.strata.screen.viewmodel.StrataViewModel
import io.github.nakulov.strata.screen.viewmodel.viewStateOf
import kotlinx.coroutines.flow.StateFlow
import user.shared.PlainViewState
import user.shared.feature.plain.PlainFeature
import javax.inject.Inject

internal class HomeViewModel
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

`strata-dagger-gradle-test/project/search-api/build.gradle.kts`:

```kotlin
plugins {
    id(/* id = */ "org.jetbrains.kotlin.multiplatform")
    id(/* id = */ "com.android.kotlin.multiplatform.library")
    id(/* id = */ "org.jetbrains.kotlin.plugin.compose")
    id(/* id = */ "io.github.nakulov.strata.dagger")
}
```

`strata-dagger-gradle-test/project/search-api/src/commonMain/kotlin/user/search/api/SearchContract.kt`:

```kotlin
package user.search.api

import io.github.nakulov.strata.navigation.contract.ScreenContract

fun interface SearchContract : ScreenContract<Unit>
```

`strata-dagger-gradle-test/project/search/build.gradle.kts` — правка:

```diff
@@ -12,6 +12,7 @@ kotlin {
             // Спрятаны от приложений: собрать граф им даёт плагин .app.
             implementation(project(path = ":shared"))
             implementation(project(path = ":history"))
+            implementation(project(path = ":search-api"))
         }
         getByName(/* name = */ "desktopTest").dependencies {
             implementation(libs.kotestkit)
```

`strata-dagger-gradle-test/project/search/src/commonMain/kotlin/user/search/CreateSearchContract.kt`:

```kotlin
package user.search

import io.github.nakulov.strata.dagger.contract.ContractEntry
import user.search.api.SearchContract

@ContractEntry
internal fun createSearchContract(): SearchContract {
    return SearchContract { _ -> SearchRoute }
}
```

`strata-dagger-gradle-test/project/settings.gradle.kts` — правка:

```diff
@@ -57,7 +57,9 @@ dependencyResolutionManagement {
 rootProject.name = "strata-dagger-user"
 
 include(":shared")
+include(":home")
 include(":search")
+include(":search-api")
 include(":history")
 include(":history-api")
 include(":profile")
```

- [x] 3. Запустить `./gradlew :strata-dagger-gradle-test:test --tests '*UserProjectSpec*'` — `BUILD SUCCESSFUL`

- [x] 4. Проверки языка: запустить `./gradlew :strata-dagger-gradle-test:check` — `BUILD SUCCESSFUL`

- [x] 5. Коммит «Собрать у пользователя контейнер из экранов других модулей» — тест и код вместе

### Приёмка
- [x] Запустить `./gradlew build` — `BUILD SUCCESSFUL`, код выхода 0
- [x] Стеки контейнера — из двух других модулей, их маршруты `home` не видит
- [x] Пересборка без `clean` замечает и удаление, и возврат объявления

## PR 9: Открытая история заказов обновляется сама
**Объём:** `order-storage-api`, `order-storage`, `orders`; ≈ 9 файлов

### Задача 9: хранилище заказов отдаёт поток
- Изменить: `sample/dagger/order-storage-api/build.gradle.kts:5` — корутины в API модуля
- Изменить: `sample/dagger/order-storage-api/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/order/storage/api/OrderStorage.kt:3` — заказы потоком; вход: `observeOrders(): Flow<List<OrderModel>>`
- Изменить: `sample/dagger/order-storage/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/order/storage/MemoryOrderStorage.kt:4` — заказы в `MutableStateFlow`
- Изменить: `sample/dagger/order-storage/src/desktopTest/kotlin/io/github/nakulov/strata/sample/dagger/order/storage/MemoryOrderStorageSpec.kt:9` — поток заказов
- Изменить: `sample/dagger/orders/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/orders/main/feature/orders/OrdersActor.kt:9` — подписка на заказы
- Изменить: `sample/dagger/orders/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/orders/main/feature/orders/model/OrdersAction.kt:8` — действие подписки вместо загрузки
- Изменить: `sample/dagger/orders/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/orders/main/viewmodel/OrdersViewModel.kt:29` — подписка при создании
- Изменить: `sample/dagger/orders/src/desktopTest/kotlin/io/github/nakulov/strata/sample/dagger/orders/OrdersScreensSpec.kt:12` — история с обновлением
- Изменить: `sample/dagger/orders/src/desktopTest/kotlin/io/github/nakulov/strata/sample/dagger/orders/main/feature/orders/OrdersFeatureSpec.kt:17` — два списка подряд

- [x] 1. Тест: новый заказ приходит подписчику; открытая история показывает его без повторного открытия

`sample/dagger/order-storage/src/desktopTest/kotlin/io/github/nakulov/strata/sample/dagger/order/storage/MemoryOrderStorageSpec.kt` — правка:

```diff
@@ -7,6 +7,7 @@ import io.github.nakulov.kotestkit.`when`
 import io.kotest.core.spec.IsolationMode
 import io.kotest.core.spec.style.BehaviorSpec
 import io.kotest.matchers.shouldBe
+import kotlinx.coroutines.flow.first
 
 class MemoryOrderStorageSpec : BehaviorSpec({
     isolationMode = IsolationMode.InstancePerRoot
@@ -14,16 +15,19 @@ class MemoryOrderStorageSpec : BehaviorSpec({
     val storage = MemoryOrderStorage()
 
     shouldReturnTest(expected = emptyList(), options = TestOptions(name = "заказов ещё нет")) {
-        storage.getOrders()
+        storage.observeOrders()
+            .first()
     }
 
     given(name = "два одинаковых заказа и ещё один") {
+        // Поток взят до заказов: открытая история получает их без нового запроса.
+        val orders = storage.observeOrders()
         `when` {
             storage.addOrder(makeKettleOrder())
             storage.addOrder(makeKettleOrder())
             storage.addOrder(makeMugOrder())
             then {
-                storage.getOrders() shouldBe makeThreeOrders()
+                orders.first() shouldBe makeThreeOrders()
             }
         }
     }
```

`sample/dagger/orders/src/desktopTest/kotlin/io/github/nakulov/strata/sample/dagger/orders/OrdersScreensSpec.kt` — правка:

```diff
@@ -10,6 +10,7 @@ import io.github.nakulov.strata.navigation.log.StrataNavigationLogger
 import io.github.nakulov.strata.navigation.screen.Screens
 import io.github.nakulov.strata.navigation.test.testNavigationHolder
 import io.github.nakulov.strata.sample.dagger.order.storage.api.OrderStorage
+import io.github.nakulov.strata.sample.dagger.order.storage.api.model.OrderModel
 import io.github.nakulov.strata.sample.dagger.orders.main.router.OrdersRoute
 import io.kotest.core.spec.IsolationMode
 import io.kotest.core.spec.style.BehaviorSpec
@@ -17,6 +18,8 @@ import io.mockk.every
 import io.mockk.mockk
 import kotlinx.coroutines.Dispatchers
 import kotlinx.coroutines.ExperimentalCoroutinesApi
+import kotlinx.coroutines.flow.MutableStateFlow
+import kotlinx.coroutines.flow.flowOf
 import kotlinx.coroutines.test.UnconfinedTestDispatcher
 import kotlinx.coroutines.test.resetMain
 import kotlinx.coroutines.test.setMain
@@ -40,7 +43,7 @@ class OrdersScreensSpec : BehaviorSpec({
     )
 
     given(name = "в хранилище два заказа") {
-        every { storage.getOrders() } returns makeTwoOrders()
+        every { storage.observeOrders() } returns flowOf(makeTwoOrders())
         `when` {
             runComposeUiTest {
                 setContent { StrataNavHost(holder) }
@@ -55,7 +58,7 @@ class OrdersScreensSpec : BehaviorSpec({
     }
 
     given(name = "заказов ещё не было") {
-        every { storage.getOrders() } returns emptyList()
+        every { storage.observeOrders() } returns flowOf(emptyList())
         `when` {
             runComposeUiTest {
                 setContent { StrataNavHost(holder) }
@@ -66,4 +69,21 @@ class OrdersScreensSpec : BehaviorSpec({
             }
         }
     }
+
+    given(name = "заказы оформлены, пока история открыта") {
+        val orders = MutableStateFlow<List<OrderModel>>(emptyList())
+        every { storage.observeOrders() } returns orders
+        `when` {
+            runComposeUiTest {
+                setContent { StrataNavHost(holder) }
+                waitForIdle()
+                orders.value = makeTwoOrders()
+                waitForIdle()
+                then {
+                    onNodeWithText(MUG_ORDER_TEXT).assertExists()
+                    onNodeWithText(NO_ORDERS_TEXT).assertDoesNotExist()
+                }
+            }
+        }
+    }
 })
```

`sample/dagger/orders/src/desktopTest/kotlin/io/github/nakulov/strata/sample/dagger/orders/main/feature/orders/OrdersFeatureSpec.kt` — правка:

```diff
@@ -15,6 +15,7 @@ import io.kotest.matchers.shouldBe
 import io.mockk.every
 import io.mockk.mockk
 import kotlinx.coroutines.ExperimentalCoroutinesApi
+import kotlinx.coroutines.flow.asFlow
 import kotlinx.coroutines.test.advanceUntilIdle
 import kotlinx.coroutines.test.runTest
 
@@ -26,21 +27,22 @@ class OrdersFeatureSpec : BehaviorSpec({
     val feature = OrdersFeature(OrdersActor(storage))
 
     withGivens(
-        nameFn = { case -> "загрузка: ${case.arg1}" },
-        case(arg1 = makeKettleOrders()),
-        case(arg1 = emptyList()),
-    ) { orders ->
-        every { storage.getOrders() } returns orders
+        nameFn = { case -> "хранилище отдало по очереди: ${case.arg1}" },
+        case(arg1 = listOf(emptyList()), arg2 = OrdersState(orders = emptyList())),
+        case(arg1 = listOf(makeKettleOrders()), arg2 = OrdersState(orders = makeKettleOrders())),
+        case(arg1 = listOf(emptyList(), makeKettleOrders()), arg2 = OrdersState(orders = makeKettleOrders())),
+    ) { orders, expected ->
+        every { storage.observeOrders() } returns orders.asFlow()
         `when` {
             runTest {
                 feature.test(this) { _ ->
-                    accept(OrdersAction.Load)
+                    accept(OrdersAction.Observe)
                     advanceUntilIdle()
                 }
             }
             then {
                 feature.state
-                    .value shouldBe OrdersState(orders = orders)
+                    .value shouldBe expected
             }
         }
     }
```

- [x] 2. Минимальный код: `observeOrders()` вместо `getOrders()` и подписка в `OrdersActor`

`sample/dagger/order-storage-api/build.gradle.kts` — правка:

```diff
@@ -3,6 +3,15 @@ plugins {
     alias(libs.plugins.strata.multiplatform)
 }
 
+kotlin {
+    sourceSets {
+        commonMain.dependencies {
+            // Flow — в сигнатуре OrderStorage.
+            api(libs.kotlinx.coroutines.core)
+        }
+    }
+}
+
 // Порог — замер (KT-TEST-7): в модуле только интерфейс и модель, спек нет.
 standards {
     coverageMinBound = 0
```

`sample/dagger/order-storage-api/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/order/storage/api/OrderStorage.kt` — правка:

```diff
@@ -1,12 +1,13 @@
 package io.github.nakulov.strata.sample.dagger.order.storage.api
 
 import io.github.nakulov.strata.sample.dagger.order.storage.api.model.OrderModel
+import kotlinx.coroutines.flow.Flow
 
-/** Заказы магазина. В приложении хранилище одно: карточка товара пишет в него, а история заказов читает. */
+/** Заказы магазина. Хранилище в приложении одно: заказ, добавленный одним экраном, открытая история видит сразу. */
 interface OrderStorage {
 
-    /** Заказы в том порядке, в котором их оформили. */
-    fun getOrders(): List<OrderModel>
+    /** Заказы в том порядке, в котором их оформили: сначала нынешние, затем весь список после каждого нового. */
+    fun observeOrders(): Flow<List<OrderModel>>
 
     fun addOrder(order: OrderModel)
 }
```

`sample/dagger/order-storage/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/order/storage/MemoryOrderStorage.kt` — правка:

```diff
@@ -2,24 +2,28 @@ package io.github.nakulov.strata.sample.dagger.order.storage
 
 import io.github.nakulov.strata.sample.dagger.order.storage.api.OrderStorage
 import io.github.nakulov.strata.sample.dagger.order.storage.api.model.OrderModel
+import kotlinx.coroutines.flow.Flow
+import kotlinx.coroutines.flow.MutableStateFlow
+import kotlinx.coroutines.flow.asStateFlow
+import kotlinx.coroutines.flow.update
 import javax.inject.Inject
 import javax.inject.Singleton
 
 /**
  * Пример без базы данных: заказы в памяти, после убийства процесса их нет. `@Singleton` — одно хранилище на всё
- * приложение. Экраны обращаются к нему только из главного потока.
+ * приложение: заказ, добавленный одним экраном, видят остальные.
  */
 @Singleton
 class MemoryOrderStorage
 @Inject constructor() : OrderStorage {
 
-    private val orders = mutableListOf<OrderModel>()
+    private val orders = MutableStateFlow<List<OrderModel>>(emptyList())
 
-    override fun getOrders(): List<OrderModel> {
-        return orders.toList()
+    override fun observeOrders(): Flow<List<OrderModel>> {
+        return orders.asStateFlow()
     }
 
     override fun addOrder(order: OrderModel) {
-        orders.add(order)
+        orders.update { saved -> saved + order }
     }
 }
```

`sample/dagger/orders/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/orders/main/feature/orders/OrdersActor.kt` — правка:

```diff
@@ -6,7 +6,7 @@ import io.github.nakulov.strata.sample.dagger.order.storage.api.OrderStorage
 import io.github.nakulov.strata.sample.dagger.orders.main.feature.orders.model.OrdersAction
 import io.github.nakulov.strata.sample.dagger.orders.main.feature.orders.model.OrdersEffect
 import io.github.nakulov.strata.sample.dagger.orders.main.feature.orders.model.OrdersState
-import kotlinx.coroutines.flow.flowOf
+import kotlinx.coroutines.flow.map
 import javax.inject.Inject
 
 // Хранилище — зависимость приложения: Dagger передаёт её сразу сюда, минуя ViewModel и экран.
@@ -17,8 +17,9 @@ internal class OrdersActor
 
     init {
         // Данные в памяти: ошибка здесь — ошибка в коде, приложение падает.
-        on<OrdersAction.Load>(Strategy.Latest, errorFunction = { _ -> null }) { _, _ ->
-            flowOf(OrdersEffect.Loaded(orders = storage.getOrders()))
+        on<OrdersAction.Observe>(Strategy.Latest, errorFunction = { _ -> null }) { _, _ ->
+            storage.observeOrders()
+                .map { orders -> OrdersEffect.Loaded(orders = orders) }
         }
     }
 }
```

`sample/dagger/orders/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/orders/main/feature/orders/model/OrdersAction.kt` — правка:

```diff
@@ -5,5 +5,5 @@ import io.github.nakulov.strata.core.action.Wish
 
 internal sealed interface OrdersAction : Action {
 
-    data object Load : OrdersAction, Wish
+    data object Observe : OrdersAction, Wish
 }
```

`sample/dagger/orders/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/orders/main/viewmodel/OrdersViewModel.kt` — правка:

```diff
@@ -26,8 +26,8 @@ internal class OrdersViewModel
 
     override val actions: NoActions = NoActions
 
-    // Один раз при открытии: пока история открыта, новый заказ оформить негде.
+    // Подписка, а не разовая загрузка: история живёт в своём стеке, а заказ оформляют в другом.
     override fun onCreate() {
-        feature.accept(OrdersAction.Load)
+        feature.accept(OrdersAction.Observe)
     }
 }
```

- [x] 3. Запустить `./gradlew :sample:dagger:order-storage:desktopTest :sample:dagger:orders:desktopTest` — `BUILD SUCCESSFUL`

- [x] 4. Проверки языка: запустить `./gradlew :sample:dagger:order-storage-api:check :sample:dagger:order-storage:check :sample:dagger:orders:check` — `BUILD SUCCESSFUL`

- [x] 5. Коммит «Обновлять открытую историю заказов» — тест и код вместе

### Приёмка
- [x] Запустить `./gradlew build` — `BUILD SUCCESSFUL`, код выхода 0
- [x] Заказ, добавленный при открытой истории, виден сразу — `OrdersScreensSpec`

## PR 10: Каталог открывается из другого модуля контрактом
**Объём:** `catalog-api` и контракт в `catalog`; ≈ 6 файлов

### Задача 10: модуль `catalog-api` с контрактом каталога
- Создать: `sample/dagger/catalog-api/build.gradle.kts` — сборка модуля контракта
- Создать: `sample/dagger/catalog-api/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/catalog/api/CatalogContract.kt` — контракт каталога
- Изменить: `sample/dagger/catalog/build.gradle.kts:10` — зависимость от `catalog-api`
- Создать: `sample/dagger/catalog/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/catalog/CreateCatalogContract.kt` — контракт в графе приложения
- Создать: `sample/dagger/catalog/src/desktopTest/kotlin/io/github/nakulov/strata/sample/dagger/catalog/CreateCatalogContractSpec.kt` — маршрут контракта
- Изменить: `settings.gradle.kts:85` — модуль `catalog-api`

- [x] 1. Тест: контракт ведёт на каталог

`sample/dagger/catalog/src/desktopTest/kotlin/io/github/nakulov/strata/sample/dagger/catalog/CreateCatalogContractSpec.kt`:

```kotlin
package io.github.nakulov.strata.sample.dagger.catalog

import io.github.nakulov.kotestkit.TestOptions
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.strata.navigation.contract.createRoute
import io.github.nakulov.strata.sample.dagger.catalog.main.router.CatalogRoute
import io.kotest.core.spec.style.BehaviorSpec

class CreateCatalogContractSpec : BehaviorSpec({
    shouldReturnTest(expected = CatalogRoute, options = TestOptions(name = "контракт ведёт в каталог")) {
        createCatalogContract().createRoute()
    }
})
```

- [x] 2. Минимальный код: `CatalogContract` и `createCatalogContract`

`sample/dagger/catalog-api/build.gradle.kts`:

```kotlin
plugins {
    alias(libs.plugins.strata.sample.library)
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            // Контракт наследует базу навигации: вызывающий видит её через api этого модуля.
            api(projects.strataNavigation)
        }
    }
}

// Порог — замер (KT-TEST-7): в модуле только интерфейс, спек нет.
standards {
    coverageMinBound = 0
}
```

`sample/dagger/catalog-api/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/catalog/api/CatalogContract.kt`:

```kotlin
package io.github.nakulov.strata.sample.dagger.catalog.api

import io.github.nakulov.strata.navigation.contract.ScreenContract

/** Открытие каталога из другого модуля: сам маршрут — в `sample:dagger:catalog`. */
fun interface CatalogContract : ScreenContract<Unit>
```

`sample/dagger/catalog/build.gradle.kts` — правка:

```diff
@@ -8,6 +8,8 @@ plugins {
 kotlin {
     sourceSets {
         commonMain.dependencies {
+            // CatalogContract нужен графу приложения: его отдаёт созданный CreateCatalogContractBindings.
+            api(projects.sample.dagger.catalogApi)
             implementation(projects.strataCore)
             implementation(projects.strataNavigation)
             implementation(projects.strataScreen)
```

`sample/dagger/catalog/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/catalog/CreateCatalogContract.kt`:

```kotlin
package io.github.nakulov.strata.sample.dagger.catalog

import io.github.nakulov.strata.dagger.contract.ContractEntry
import io.github.nakulov.strata.sample.dagger.catalog.api.CatalogContract
import io.github.nakulov.strata.sample.dagger.catalog.main.router.CatalogRoute

// В граф приложения контракт попадает сам, а получает его модуль, который открывает каталог.
@ContractEntry
internal fun createCatalogContract(): CatalogContract {
    return CatalogContract { _ -> CatalogRoute }
}
```

`settings.gradle.kts` — правка:

```diff
@@ -83,6 +83,7 @@ include(":sample:counter-api")
 include(":sample:dagger:app-android")
 include(":sample:dagger:app-desktop")
 include(":sample:dagger:catalog")
+include(":sample:dagger:catalog-api")
 include(":sample:dagger:launch")
 include(":sample:dagger:order-storage")
 include(":sample:dagger:order-storage-api")
```

- [x] 3. Запустить `./gradlew :sample:dagger:catalog:desktopTest --tests '*CreateCatalogContractSpec*'` — `BUILD SUCCESSFUL`

- [x] 4. Проверки языка: запустить `./gradlew :sample:dagger:catalog-api:check :sample:dagger:catalog:check` — `BUILD SUCCESSFUL`

- [x] 5. Коммит «Открывать каталог из другого модуля контрактом» — тест и код вместе

### Приёмка
- [x] Запустить `./gradlew build` — `BUILD SUCCESSFUL`, код выхода 0
- [x] Контракт попадает в граф приложения сам, через `@ContractEntry`

## PR 11: Разделы магазина живут в одном контейнере
**Объём:** новый модуль `sample/dagger/home`; ≈ 20 файлов

### Задача 11: модуль `home` — контейнер с двумя стеками и панелью
- Создать: `sample/dagger/home/build.gradle.kts` — сборка модуля
- Создать: `sample/dagger/home/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/home/HomeScreens.kt` — объявление контейнера
- Создать: `sample/dagger/home/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/home/main/feature/home/HomeActor.kt` — работа по действиям панели
- Создать: `sample/dagger/home/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/home/main/feature/home/HomeFeature.kt` — фича разделов: состояние и новости
- Создать: `sample/dagger/home/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/home/main/feature/home/model/HomeAction.kt` — действия панели
- Создать: `sample/dagger/home/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/home/main/feature/home/model/HomeState.kt` — разделы в состоянии
- Создать: `sample/dagger/home/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/home/main/router/HomeNavigation.kt` — новость о выборе раздела
- Создать: `sample/dagger/home/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/home/main/router/HomeRoute.kt` — маршрут главного экрана
- Создать: `sample/dagger/home/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/home/main/router/HomeRouter.kt` — переключение стека
- Создать: `sample/dagger/home/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/home/main/router/HomeSection.kt` — раздел: подпись с маршрутом
- Создать: `sample/dagger/home/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/home/main/router/HomeStacks.kt` — разделы из контрактов — стеки контейнера
- Создать: `sample/dagger/home/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/home/main/view/HomeActions.kt` — действия View
- Создать: `sample/dagger/home/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/home/main/view/HomeView.kt` — панель разделов вокруг активного стека
- Создать: `sample/dagger/home/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/home/main/view/model/HomeViewState.kt` — состояние View
- Создать: `sample/dagger/home/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/home/main/viewmodel/HomeViewModel.kt` — связь фичи с View
- Создать: `sample/dagger/home/src/desktopTest/kotlin/io/github/nakulov/strata/sample/dagger/home/HomeScreensSpec.kt` — переключение разделов в UI
- Создать: `sample/dagger/home/src/desktopTest/kotlin/io/github/nakulov/strata/sample/dagger/home/HomeScreensSpecData.kt` — надписи и набор экранов
- Создать: `sample/dagger/home/src/desktopTest/kotlin/io/github/nakulov/strata/sample/dagger/home/HomeTestComponent.kt` — граф модуля для теста
- Создать: `sample/dagger/home/src/desktopTest/kotlin/io/github/nakulov/strata/sample/dagger/home/SectionTestRoute.kt` — маршрут экрана раздела в тесте
- Изменить: `settings.gradle.kts:86` — модуль `home`

- [x] 1. Тест: первый раздел открыт; переключение разделов; экран раздела остаётся открытым; повторный выбор раздела возвращает на его первый экран; раздел исчез после обновления приложения — на панели его нет

`sample/dagger/home/src/desktopTest/kotlin/io/github/nakulov/strata/sample/dagger/home/HomeScreensSpec.kt`:

```kotlin
package io.github.nakulov.strata.sample.dagger.home

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.runComposeUiTest
import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.strata.navigation.command.NavigationCommand
import io.github.nakulov.strata.navigation.host.StrataNavHost
import io.github.nakulov.strata.navigation.host.rememberNavigationHolder
import io.github.nakulov.strata.navigation.log.StrataNavigationLogger
import io.github.nakulov.strata.navigation.test.process.TestProcess
import io.github.nakulov.strata.navigation.test.testNavigationHolder
import io.github.nakulov.strata.sample.dagger.catalog.api.CatalogContract
import io.github.nakulov.strata.sample.dagger.home.main.router.HomeRoute
import io.github.nakulov.strata.sample.dagger.orders.api.OrdersContract
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalTestApi::class, ExperimentalCoroutinesApi::class)
class HomeScreensSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    // Main нужен StrataView и viewModelScope; на десктопе его нет — подмена до теста.
    Dispatchers.setMain(UnconfinedTestDispatcher())
    afterSpec { Dispatchers.resetMain() }

    val catalog = mockk<CatalogContract> {
        every { createRoute(Unit) } returns SectionTestRoute(text = CATALOG_TEXT)
    }
    val orders = mockk<OrdersContract> {
        every { createRoute(Unit) } returns SectionTestRoute(text = ORDERS_TEXT)
    }
    // Мок без заглушек: предупреждение держателя роняет тест.
    val logger = mockk<StrataNavigationLogger>()
    val holder = testNavigationHolder(
        makeScreens(catalog, orders),
        HomeRoute,
        logger,
    )

    given(name = "магазин открыт") {
        `when` {
            runComposeUiTest {
                setContent { StrataNavHost(holder) }
                waitForIdle()
                then {
                    onNodeWithText(CATALOG_TEXT).assertExists()
                    onNodeWithText(CATALOG_TITLE).assertIsSelected()
                    onNodeWithText(ORDERS_TITLE).assertIsNotSelected()
                }
            }
        }
    }

    given(name = "на панели выбраны «Заказы»") {
        `when` {
            runComposeUiTest {
                setContent { StrataNavHost(holder) }
                onNodeWithText(ORDERS_TITLE).performClick()
                waitForIdle()
                then {
                    onNodeWithText(ORDERS_TEXT).assertExists()
                    onNodeWithText(CATALOG_TEXT).assertDoesNotExist()
                    onNodeWithText(ORDERS_TITLE).assertIsSelected()
                }
            }
        }
    }

    given(name = "в каталоге открыт товар, «Каталог» выбран повторно") {
        val product = NavigationCommand.Push(route = SectionTestRoute(text = PRODUCT_TEXT))
        `when` {
            runComposeUiTest {
                setContent { StrataNavHost(holder) }
                runOnIdle { holder.execute(NavigationCommand.OnChild(command = product)) }
                onNodeWithText(PRODUCT_TEXT).assertExists()
                onNodeWithText(CATALOG_TITLE).performClick()
                waitForIdle()
                then {
                    onNodeWithText(CATALOG_TEXT).assertExists()
                    onNodeWithText(PRODUCT_TEXT).assertDoesNotExist()
                }
            }
        }
    }

    given(name = "приложение обновили: раздела из сохранённого дерева больше нет") {
        val removed = mockk<OrdersContract> {
            every { createRoute(Unit) } returns SectionTestRoute(text = REMOVED_TEXT)
        }
        var screens = makeScreens(catalog, orders = removed)
        val process = TestProcess()
        `when` {
            runComposeUiTest {
                setContent {
                    process.Content {
                        StrataNavHost(
                            rememberNavigationHolder(
                                screens,
                                HomeRoute,
                                logger,
                            ),
                        )
                    }
                }
                onNodeWithText(ORDERS_TITLE).assertExists()
                runOnIdle {
                    screens = makeScreens(catalog, orders)
                    process.restart()
                }
                waitForIdle()
                then(name = "панель показывает только известные разделы") {
                    onNodeWithText(CATALOG_TITLE).assertIsSelected()
                    onNodeWithText(ORDERS_TITLE).assertDoesNotExist()
                }
            }
        }
    }

    given(name = "в каталоге открыт товар, затем «Заказы» и снова «Каталог»") {
        val product = NavigationCommand.Push(route = SectionTestRoute(text = PRODUCT_TEXT))
        `when` {
            runComposeUiTest {
                setContent { StrataNavHost(holder) }
                runOnIdle { holder.execute(NavigationCommand.OnChild(command = product)) }
                onNodeWithText(ORDERS_TITLE).performClick()
                onNodeWithText(CATALOG_TITLE).performClick()
                waitForIdle()
                then {
                    onNodeWithText(PRODUCT_TEXT).assertExists()
                    onNodeWithText(CATALOG_TEXT).assertDoesNotExist()
                }
            }
        }
    }
})
```

`sample/dagger/home/src/desktopTest/kotlin/io/github/nakulov/strata/sample/dagger/home/HomeScreensSpecData.kt`:

```kotlin
package io.github.nakulov.strata.sample.dagger.home

import androidx.compose.material3.Text
import io.github.nakulov.strata.navigation.screen.Screens
import io.github.nakulov.strata.navigation.screen.screen
import io.github.nakulov.strata.sample.dagger.catalog.api.CatalogContract
import io.github.nakulov.strata.sample.dagger.orders.api.OrdersContract

const val CATALOG_TITLE = "Каталог"
const val ORDERS_TITLE = "Заказы"
const val CATALOG_TEXT = "Экран каталога"
const val PRODUCT_TEXT = "Экран товара"
const val ORDERS_TEXT = "Экран заказов"
const val REMOVED_TEXT = "Экран из прошлой версии"

fun makeScreens(catalog: CatalogContract, orders: OrdersContract): Screens {
    val component = DaggerHomeTestComponent.factory()
        .create(catalog, orders)
    return Screens(component.screens() + screen<SectionTestRoute> { route -> Text(text = route.text) })
}
```

`sample/dagger/home/src/desktopTest/kotlin/io/github/nakulov/strata/sample/dagger/home/HomeTestComponent.kt`:

```kotlin
package io.github.nakulov.strata.sample.dagger.home

import dagger.BindsInstance
import dagger.Component
import io.github.nakulov.strata.navigation.screen.ScreenFactory
import io.github.nakulov.strata.sample.dagger.catalog.api.CatalogContract
import io.github.nakulov.strata.sample.dagger.orders.api.OrdersContract

// Маленький граф одного контейнера: вместо разделов приложения — контракты, которые передаст тест.
@Component(modules = [HomeEntryModule::class])
internal interface HomeTestComponent {

    fun screens(): Set<ScreenFactory<*>>

    @Component.Factory
    interface Factory {

        fun create(
            @BindsInstance
            catalog: CatalogContract,
            @BindsInstance
            orders: OrdersContract,
        ): HomeTestComponent
    }
}
```

`sample/dagger/home/src/desktopTest/kotlin/io/github/nakulov/strata/sample/dagger/home/SectionTestRoute.kt`:

```kotlin
package io.github.nakulov.strata.sample.dagger.home

import io.github.nakulov.strata.navigation.Route
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// Маршрут экрана раздела в UI-тесте: настоящие разделы — в других модулях, экран показывает text.
@Serializable
@SerialName("home_test_section")
internal data class SectionTestRoute(
    @SerialName("text")
    val text: String,
) : Route
```

- [x] 2. Минимальный код: контейнер, фича выбора раздела, панель внизу

`sample/dagger/home/build.gradle.kts`:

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
            // Только контракты разделов: самих модулей catalog и orders контейнер не видит.
            implementation(projects.sample.dagger.catalogApi)
            implementation(projects.sample.dagger.ordersApi)
            implementation(libs.compose.foundation)
            implementation(libs.compose.material3)
        }
        // UI-тесты Compose — только на десктопе: Android host-тестам нужен Robolectric.
        getByName(/* name = */ "desktopTest").dependencies {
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

`sample/dagger/home/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/home/HomeScreens.kt`:

```kotlin
package io.github.nakulov.strata.sample.dagger.home

import io.github.nakulov.strata.dagger.entry.ScreenEntry
import io.github.nakulov.strata.dagger.entry.createContainerEntry
import io.github.nakulov.strata.sample.dagger.home.main.router.HomeRoute
import io.github.nakulov.strata.sample.dagger.home.main.router.HomeStacks
import io.github.nakulov.strata.sample.dagger.home.main.view.HomeView
import io.github.nakulov.strata.sample.dagger.home.main.viewmodel.HomeViewModel

@ScreenEntry
internal val homeEntry = createContainerEntry<HomeRoute, HomeStacks, HomeView, HomeViewModel>()
```

`sample/dagger/home/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/home/main/feature/home/HomeActor.kt`:

```kotlin
package io.github.nakulov.strata.sample.dagger.home.main.feature.home

import io.github.nakulov.strata.core.actor.Actor
import io.github.nakulov.strata.core.actor.PassThroughHandler
import io.github.nakulov.strata.sample.dagger.home.main.feature.home.model.HomeAction
import io.github.nakulov.strata.sample.dagger.home.main.feature.home.model.HomeState
import javax.inject.Inject

// Загружать нечего: Effect — само действие.
internal class HomeActor
@Inject constructor() : Actor<HomeAction, HomeState, HomeAction>() {

    init {
        handle<HomeAction.Select>(PassThroughHandler())
    }
}
```

`sample/dagger/home/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/home/main/feature/home/HomeFeature.kt`:

```kotlin
package io.github.nakulov.strata.sample.dagger.home.main.feature.home

import io.github.nakulov.strata.core.Feature
import io.github.nakulov.strata.core.processor.createReactions
import io.github.nakulov.strata.sample.dagger.home.main.feature.home.model.HomeAction
import io.github.nakulov.strata.sample.dagger.home.main.feature.home.model.HomeState
import io.github.nakulov.strata.sample.dagger.home.main.router.HomeNavigation
import io.github.nakulov.strata.sample.dagger.home.main.router.HomeStacks
import javax.inject.Inject

internal class HomeFeature
@Inject constructor(
    actor: HomeActor,
    stacks: HomeStacks,
) : Feature<HomeAction, HomeState, HomeAction, HomeNavigation>(
    initialState = HomeState(sections = stacks.sections),
    actor = actor,
    reducer = { state, _ -> state },
    preProcessor = createReactions {
        on<HomeAction.Select> { select, _ -> out(HomeNavigation.SelectSection(route = select.route)) }
    },
)
```

`sample/dagger/home/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/home/main/feature/home/model/HomeAction.kt`:

```kotlin
package io.github.nakulov.strata.sample.dagger.home.main.feature.home.model

import io.github.nakulov.strata.core.action.Action
import io.github.nakulov.strata.core.action.Wish
import io.github.nakulov.strata.navigation.Route

internal sealed interface HomeAction : Action {

    data class Select(
        val route: Route,
    ) : HomeAction,
        Wish
}
```

`sample/dagger/home/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/home/main/feature/home/model/HomeState.kt`:

```kotlin
package io.github.nakulov.strata.sample.dagger.home.main.feature.home.model

import io.github.nakulov.strata.sample.dagger.home.main.router.HomeSection

// Не сохраняется: разделы заданы кодом. Открытого раздела здесь нет — им владеет навигация.
internal data class HomeState(
    val sections: List<HomeSection>,
)
```

`sample/dagger/home/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/home/main/router/HomeNavigation.kt`:

```kotlin
package io.github.nakulov.strata.sample.dagger.home.main.router

import io.github.nakulov.strata.navigation.Route
import io.github.nakulov.strata.screen.news.NavigationNews

internal sealed interface HomeNavigation : NavigationNews {

    data class SelectSection(
        val route: Route,
    ) : HomeNavigation
}
```

`sample/dagger/home/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/home/main/router/HomeRoute.kt`:

```kotlin
package io.github.nakulov.strata.sample.dagger.home.main.router

import io.github.nakulov.strata.navigation.Route
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** Маршрут главного экрана с разделами магазина: с него приложение начинает работу. */
@Serializable
@SerialName("home")
data object HomeRoute : Route
```

`sample/dagger/home/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/home/main/router/HomeRouter.kt`:

```kotlin
package io.github.nakulov.strata.sample.dagger.home.main.router

import io.github.nakulov.strata.navigation.command.NavigationCommand
import io.github.nakulov.strata.navigation.holder.Navigator
import io.github.nakulov.strata.sample.dagger.home.main.view.HomeActions
import io.github.nakulov.strata.screen.log.StrataScreenLogger
import io.github.nakulov.strata.screen.news.Router
import javax.inject.Inject

// Повторный выбор открытого раздела снимает его стек до первого экрана: так работает SelectStack.
internal class HomeRouter
@Inject constructor(
    private val navigator: Navigator,
    logger: StrataScreenLogger,
) : Router<HomeNavigation, HomeActions>(navigationClass = HomeNavigation::class, logger) {

    override fun onNavigation(news: HomeNavigation) {
        when (news) {
            is HomeNavigation.SelectSection -> navigator.execute(NavigationCommand.SelectStack(stack = news.route))
        }
    }
}
```

`sample/dagger/home/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/home/main/router/HomeSection.kt`:

```kotlin
package io.github.nakulov.strata.sample.dagger.home.main.router

import io.github.nakulov.strata.navigation.Route

// Route, а не маршрут каталога: маршруты разделов — internal в своих модулях.
internal data class HomeSection(
    val title: String,
    val route: Route,
)
```

`sample/dagger/home/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/home/main/router/HomeStacks.kt`:

```kotlin
package io.github.nakulov.strata.sample.dagger.home.main.router

import io.github.nakulov.strata.dagger.container.ContainerStacks
import io.github.nakulov.strata.navigation.Route
import io.github.nakulov.strata.navigation.contract.createRoute
import io.github.nakulov.strata.sample.dagger.catalog.api.CatalogContract
import io.github.nakulov.strata.sample.dagger.orders.api.OrdersContract
import javax.inject.Inject

private const val CATALOG = "Каталог"
private const val ORDERS = "Заказы"

// Один список разделов на стеки контейнера и на подписи панели: разойтись они не могут.
internal class HomeStacks
@Inject constructor(
    catalog: CatalogContract,
    orders: OrdersContract,
) : ContainerStacks<HomeRoute> {

    val sections: List<HomeSection> = listOf(
        HomeSection(title = CATALOG, route = catalog.createRoute()),
        HomeSection(title = ORDERS, route = orders.createRoute()),
    )

    override fun createStartRoutes(route: HomeRoute): List<Route> {
        return sections.map { section -> section.route }
    }
}
```

`sample/dagger/home/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/home/main/view/HomeActions.kt`:

```kotlin
package io.github.nakulov.strata.sample.dagger.home.main.view

import io.github.nakulov.strata.navigation.Route
import io.github.nakulov.strata.screen.view.ViewActions

internal interface HomeActions : ViewActions {

    fun selectSection(route: Route)
}
```

`sample/dagger/home/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/home/main/view/HomeView.kt`:

```kotlin
package io.github.nakulov.strata.sample.dagger.home.main.view

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.github.nakulov.strata.navigation.host.containerPanel
import io.github.nakulov.strata.navigation.screen.ContainerScope
import io.github.nakulov.strata.sample.dagger.home.main.view.model.HomeViewState
import io.github.nakulov.strata.screen.news.NoEvents
import io.github.nakulov.strata.screen.view.StrataContainerView
import javax.inject.Inject

// Панель разделов внизу помечена containerPanel — стоит на месте при переходах.
internal class HomeView
@Inject constructor() : StrataContainerView<HomeViewState, NoEvents, HomeActions>() {

    @Composable
    override fun Content(
        scope: ContainerScope,
        state: HomeViewState,
        actions: HomeActions,
    ) {
        Scaffold(
            bottomBar = {
                Sections(
                    scope,
                    state,
                    actions,
                )
            },
            // Отступ от строки состояния делает экран раздела: у него своя верхняя панель.
            contentWindowInsets = WindowInsets(0.dp),
        ) { padding ->
            Box(
                modifier = Modifier.padding(padding)
                    .consumeWindowInsets(padding),
            ) {
                scope.Content()
            }
        }
    }

    // Стек без подписи не показывается: он пришёл из сохранённого дерева, а раздела в приложении больше нет.
    @Composable
    private fun Sections(
        scope: ContainerScope,
        state: HomeViewState,
        actions: HomeActions,
    ) {
        NavigationBar(modifier = Modifier.containerPanel(scope)) {
            scope.stacks.forEach { stack ->
                state.titles[stack]?.let { title ->
                    NavigationBarItem(
                        selected = stack == scope.activeStack,
                        onClick = { actions.selectSection(stack) },
                        icon = {},
                        label = { Text(text = title) },
                    )
                }
            }
        }
    }
}
```

`sample/dagger/home/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/home/main/view/model/HomeViewState.kt`:

```kotlin
package io.github.nakulov.strata.sample.dagger.home.main.view.model

import io.github.nakulov.strata.navigation.Route
import io.github.nakulov.strata.screen.view.ViewState

// Только подписи: стеки и открытый из них View берёт из ContainerScope.
internal data class HomeViewState(
    val titles: Map<Route, String>,
) : ViewState
```

`sample/dagger/home/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/home/main/viewmodel/HomeViewModel.kt`:

```kotlin
package io.github.nakulov.strata.sample.dagger.home.main.viewmodel

import io.github.nakulov.strata.core.accept
import io.github.nakulov.strata.navigation.Route
import io.github.nakulov.strata.sample.dagger.home.main.feature.home.HomeFeature
import io.github.nakulov.strata.sample.dagger.home.main.feature.home.model.HomeAction
import io.github.nakulov.strata.sample.dagger.home.main.router.HomeRouter
import io.github.nakulov.strata.sample.dagger.home.main.view.HomeActions
import io.github.nakulov.strata.sample.dagger.home.main.view.model.HomeViewState
import io.github.nakulov.strata.screen.news.NoEvents
import io.github.nakulov.strata.screen.viewmodel.StrataViewModel
import io.github.nakulov.strata.screen.viewmodel.viewStateOf
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject

internal class HomeViewModel
@Inject constructor(
    private val feature: HomeFeature,
) : StrataViewModel<HomeViewState, NoEvents, HomeActions, HomeRouter>(
    features = listOf(feature),
    eventClass = NoEvents::class,
),
    HomeActions {

    override val viewState: StateFlow<HomeViewState> = viewStateOf(feature) { state ->
        HomeViewState(
            titles = state.sections
                .associate { section -> section.route to section.title },
        )
    }

    override val actions: HomeActions
        get() = this

    override fun selectSection(route: Route) {
        feature.accept(HomeAction.Select(route = route))
    }
}
```

`settings.gradle.kts` — правка:

```diff
@@ -84,6 +84,7 @@ include(":sample:dagger:app-android")
 include(":sample:dagger:app-desktop")
 include(":sample:dagger:catalog")
 include(":sample:dagger:catalog-api")
+include(":sample:dagger:home")
 include(":sample:dagger:launch")
 include(":sample:dagger:order-storage")
 include(":sample:dagger:order-storage-api")
```

- [x] 3. Запустить `./gradlew :sample:dagger:home:desktopTest --tests '*HomeScreensSpec*'` — `BUILD SUCCESSFUL`

- [x] 4. Проверки языка: запустить `./gradlew :sample:dagger:home:check` — `BUILD SUCCESSFUL`

- [x] 5. Коммит «Собрать разделы магазина в контейнер home» — тест и код вместе

### Приёмка
- [x] Запустить `./gradlew build` — `BUILD SUCCESSFUL`, код выхода 0
- [x] `home` зависит только от `catalog-api` и `orders-api`, модулей разделов не видит

## PR 12: Магазин начинает с разделов
**Объём:** `app-android`, `app-desktop`, README; `CatalogRoute` становится `internal`; ≈ 13 файлов

### Задача 12: оба приложения открывают `HomeRoute`
- Изменить: `README.md:56` — разделы магазина
- Изменить: `sample/dagger/app-android/build.gradle.kts:10` — подключён `home`
- Изменить: `sample/dagger/app-android/src/main/kotlin/io/github/nakulov/strata/sample/dagger/app/android/LaunchActivity.kt:6` — первый экран — `HomeRoute`
- Изменить: `sample/dagger/app-desktop/build.gradle.kts:9` — подключён `home`
- Изменить: `sample/dagger/app-desktop/src/main/kotlin/io/github/nakulov/strata/sample/dagger/app/desktop/ShopApp.kt:7` — первый экран — `HomeRoute`
- Создать: `sample/dagger/app-desktop/src/test/kotlin/io/github/nakulov/strata/sample/dagger/app/desktop/OnSection.kt` — поиск раздела на панели в тестах
- Изменить: `sample/dagger/app-desktop/src/test/kotlin/io/github/nakulov/strata/sample/dagger/app/desktop/ShopAppSpec.kt:12` — магазин с разделами
- Изменить: `sample/dagger/app-desktop/src/test/kotlin/io/github/nakulov/strata/sample/dagger/app/desktop/ShopAppSpecData.kt:9` — названия разделов
- Изменить: `sample/dagger/catalog-api/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/catalog/api/CatalogContract.kt:5` — KDoc: маршрут каталога скрыт
- Изменить: `sample/dagger/catalog/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/catalog/main/router/CatalogRoute.kt:7` — маршрут виден только модулю
- Создать: `sample/dagger/home/src/desktopTest/kotlin/io/github/nakulov/strata/sample/dagger/home/main/router/HomeRouteSpec.kt` — имя маршрута в сохранённом дереве
- Создать: `sample/dagger/home/src/desktopTest/kotlin/io/github/nakulov/strata/sample/dagger/home/main/router/HomeRouteSpecData.kt` — ресурс и `Json` теста
- Создать: `sample/dagger/home/src/desktopTest/resources/home/home_route.json` — сохранённый маршрут

- [x] 1. Падающий тест: карточка остаётся открытой при переходе в «Заказы» и обратно; заказ виден в открытых раньше «Заказах»

`sample/dagger/app-desktop/src/test/kotlin/io/github/nakulov/strata/sample/dagger/app/desktop/OnSection.kt`:

```kotlin
package io.github.nakulov.strata.sample.dagger.app.desktop

import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isSelectable

// Раздел на нижней панели: тот же текст стоит и в заголовке самого раздела.
@OptIn(ExperimentalTestApi::class)
fun ComposeUiTest.onSection(title: String): SemanticsNodeInteraction {
    return onNode(hasText(title) and isSelectable())
}
```

`sample/dagger/app-desktop/src/test/kotlin/io/github/nakulov/strata/sample/dagger/app/desktop/ShopAppSpec.kt` — правка:

```diff
@@ -9,7 +9,7 @@ import io.github.nakulov.kotestkit.`when`
 import io.kotest.core.spec.IsolationMode
 import io.kotest.core.spec.style.BehaviorSpec
 
-// Граф настоящий: проверяется, что приложение собрало экраны, хранилища и контракт вместе.
+// Граф настоящий: проверяется, что приложение собрало экраны, хранилища и контракты вместе.
 @OptIn(ExperimentalTestApi::class)
 class ShopAppSpec : BehaviorSpec({
     isolationMode = IsolationMode.InstancePerRoot
@@ -27,37 +27,44 @@ class ShopAppSpec : BehaviorSpec({
                 waitForIdle()
                 then {
                     onNodeWithText(ORDER_TEXT).assertDoesNotExist()
-                    onNodeWithText(CATALOG_TITLE).assertExists()
+                    onNodeWithText(KETTLE_TEXT).assertExists()
                 }
             }
         }
     }
 
-    given(name = "«Заказы» открыты до первого заказа") {
+    given(name = "карточка открыта, затем «Заказы» и снова «Каталог»") {
         `when` {
             runComposeUiTest {
                 setContent { ShopApp(component) }
-                onNodeWithText(ORDERS_TEXT).performClick()
+                onNodeWithText(KETTLE_TEXT).performClick()
+                waitForIdle()
+                onSection(ORDERS_TITLE).performClick()
+                waitForIdle()
+                onNodeWithText(NO_ORDERS_TEXT).assertExists()
+                onSection(CATALOG_TITLE).performClick()
                 waitForIdle()
                 then {
-                    onNodeWithText(NO_ORDERS_TEXT).assertExists()
+                    onNodeWithText(ORDER_TEXT).assertExists()
                 }
             }
         }
     }
 
-    given(name = "заказаны три чайника") {
+    given(name = "«Заказы» уже открывали, затем заказаны три чайника") {
         `when` {
             runComposeUiTest {
                 setContent { ShopApp(component) }
+                onSection(ORDERS_TITLE).performClick()
+                waitForIdle()
+                onSection(CATALOG_TITLE).performClick()
+                waitForIdle()
                 onNodeWithText(KETTLE_TEXT).performClick()
                 waitForIdle()
                 onNodeWithText(INCREASE_TEXT).performClick()
                 onNodeWithText(INCREASE_TEXT).performClick()
                 onNodeWithText(ORDER_TEXT).performClick()
-                onNodeWithText(BACK_TEXT).performClick()
-                waitForIdle()
-                onNodeWithText(ORDERS_TEXT).performClick()
+                onSection(ORDERS_TITLE).performClick()
                 waitForIdle()
                 then {
                     onNodeWithText(THREE_KETTLES_TEXT).assertExists()
```

`sample/dagger/app-desktop/src/test/kotlin/io/github/nakulov/strata/sample/dagger/app/desktop/ShopAppSpecData.kt` — правка:

```diff
@@ -6,5 +6,5 @@ const val INCREASE_TEXT = "+"
 const val KETTLE_TEXT = "Чайник"
 const val NO_ORDERS_TEXT = "Заказов пока нет"
 const val ORDER_TEXT = "Заказать"
-const val ORDERS_TEXT = "Заказы"
+const val ORDERS_TITLE = "Заказы"
 const val THREE_KETTLES_TEXT = "Чайник × 3"
```

`sample/dagger/home/src/desktopTest/kotlin/io/github/nakulov/strata/sample/dagger/home/main/router/HomeRouteSpec.kt`:

```kotlin
package io.github.nakulov.strata.sample.dagger.home.main.router

import io.github.nakulov.kotestkit.serialization.withJson
import io.github.nakulov.strata.navigation.Route
import io.kotest.core.spec.style.BehaviorSpec

class HomeRouteSpec : BehaviorSpec({
    // Маршрут лежит в сохранённом дереве: смена имени сбросила бы стеки пользователя.
    withJson(json = makeHomeRouteJson()) {
        shouldDecodeTest<Route>(resource = HOME_ROUTE_RESOURCE, expected = HomeRoute)
        shouldEncodeTest<Route>(value = HomeRoute, resource = HOME_ROUTE_RESOURCE)
    }
})
```

`sample/dagger/home/src/desktopTest/kotlin/io/github/nakulov/strata/sample/dagger/home/main/router/HomeRouteSpecData.kt`:

```kotlin
package io.github.nakulov.strata.sample.dagger.home.main.router

import io.github.nakulov.kotestkit.serialization.DefaultTestJson
import io.github.nakulov.strata.navigation.Route
import kotlinx.serialization.json.Json
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.polymorphic
import kotlinx.serialization.modules.subclass

const val HOME_ROUTE_RESOURCE = "home/home_route.json"

// Как в сохранённом дереве: маршрут — полиморфный Route, его имя — в поле type.
fun makeHomeRouteJson(): Json {
    return Json(DefaultTestJson) {
        serializersModule = SerializersModule {
            polymorphic(Route::class) {
                subclass(HomeRoute::class)
            }
        }
    }
}
```

`sample/dagger/home/src/desktopTest/resources/home/home_route.json`:

```json
{
  "type": "home"
}
```

- [x] 2. Запустить `./gradlew :sample:dagger:app-desktop:test --tests '*ShopAppSpec*'` — падает: `Failed to inject mouse input. Reason: Expected exactly '1' node but could not find any node that satisfies: ((Text + InputText + EditableText contains 'Заказы' …) && (Selected is defined))` — панели разделов ещё нет, падают 2 случая из 3

- [x] 3. Минимальный код: первый экран приложений — `HomeRoute`

`README.md` — правка:

```diff
@@ -53,16 +53,18 @@ dependencies {
 
 ## Магазин на Dagger
 
-Пример `strata-dagger` — в `sample/dagger`: каталог, карточка товара и история заказов. Экраны общие для Android и
-desktop, у каждого приложения свой `AppComponent`.
+Пример `strata-dagger` — в `sample/dagger`: два раздела с панелью внизу — каталог с карточкой товара и история заказов.
+Экраны общие для Android и desktop, у каждого приложения свой `AppComponent`.
 
 - desktop — `./gradlew :sample:dagger:app-desktop:run`
 - Android — `./gradlew :sample:dagger:app-android:installDebug`, приложение «Strata Dagger»
 
 На что смотреть:
 
-- карточка пишет заказ в `OrderStorage`, история читает его: модули не знают друг о друге, хранилище им даёт Dagger;
-- каталог открывает заказы через `OrdersContract`, а карточка получает номер товара через `ProductParams`;
+- контейнер `home` берёт первые экраны разделов у `CatalogContract` и `OrdersContract`: модулей разделов он не видит;
+- карточка пишет заказ в `OrderStorage`, открытая история видит его сразу: модули не знают друг о друге, хранилище им
+  даёт Dagger;
+- карточка получает номер товара через `ProductParams`;
 - после поворота на месте всё, после убийства процесса — открытые экраны и количество на карточке. Заказы лежат в
   памяти, поэтому пропадают.
 
```

`sample/dagger/app-android/build.gradle.kts` — правка:

```diff
@@ -8,6 +8,7 @@ dependencies {
     implementation(projects.strataNavigation)
     implementation(projects.strataScreen)
     implementation(projects.sample.dagger.catalog)
+    implementation(projects.sample.dagger.home)
     implementation(projects.sample.dagger.launch)
     implementation(projects.sample.dagger.orders)
     implementation(projects.sample.dagger.orderStorage)
```

`sample/dagger/app-android/src/main/kotlin/io/github/nakulov/strata/sample/dagger/app/android/LaunchActivity.kt` — правка:

```diff
@@ -3,7 +3,7 @@ package io.github.nakulov.strata.sample.dagger.app.android
 import io.github.nakulov.strata.navigation.Route
 import io.github.nakulov.strata.navigation.holder.NavigationHolder
 import io.github.nakulov.strata.navigation.screen.Screens
-import io.github.nakulov.strata.sample.dagger.catalog.main.router.CatalogRoute
+import io.github.nakulov.strata.sample.dagger.home.main.router.HomeRoute
 import io.github.nakulov.strata.sample.dagger.launch.main.feature.launch.LaunchFeature
 import io.github.nakulov.strata.sample.dagger.launch.main.view.LaunchView
 import io.github.nakulov.strata.sample.dagger.launch.main.view.model.LaunchViewState
@@ -31,7 +31,7 @@ class LaunchActivity :
             .screens
     }
 
-    override val startRoute: Route = CatalogRoute
+    override val startRoute: Route = HomeRoute
 
     override fun createViewModel(): LaunchViewModel {
         return LaunchViewModel(LaunchFeature())
```

`sample/dagger/app-desktop/build.gradle.kts` — правка:

```diff
@@ -7,6 +7,7 @@ plugins {
 dependencies {
     implementation(projects.strataNavigation)
     implementation(projects.sample.dagger.catalog)
+    implementation(projects.sample.dagger.home)
     implementation(projects.sample.dagger.orders)
     implementation(projects.sample.dagger.orderStorage)
     implementation(projects.sample.dagger.products)
```

`sample/dagger/app-desktop/src/main/kotlin/io/github/nakulov/strata/sample/dagger/app/desktop/ShopApp.kt` — правка:

```diff
@@ -4,7 +4,7 @@ import androidx.compose.runtime.Composable
 import androidx.compose.runtime.remember
 import io.github.nakulov.strata.navigation.host.StrataNavHost
 import io.github.nakulov.strata.navigation.host.rememberNavigationHolder
-import io.github.nakulov.strata.sample.dagger.catalog.main.router.CatalogRoute
+import io.github.nakulov.strata.sample.dagger.home.main.router.HomeRoute
 
 // Содержимое окна магазина. Каждый create() даёт новый стек, поэтому экраны окна помнит remember.
 @Composable
@@ -14,5 +14,5 @@ internal fun ShopApp(component: AppComponent) {
             .create()
             .screens
     }
-    StrataNavHost(rememberNavigationHolder(screens, CatalogRoute))
+    StrataNavHost(rememberNavigationHolder(screens, HomeRoute))
 }
```

`sample/dagger/catalog-api/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/catalog/api/CatalogContract.kt` — правка:

```diff
@@ -2,5 +2,5 @@ package io.github.nakulov.strata.sample.dagger.catalog.api
 
 import io.github.nakulov.strata.navigation.contract.ScreenContract
 
-/** Открытие каталога из другого модуля: сам маршрут — в `sample:dagger:catalog`. */
+/** Открытие каталога из другого модуля: сам маршрут — `internal` в `sample:dagger:catalog`. */
 fun interface CatalogContract : ScreenContract<Unit>
```

`sample/dagger/catalog/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/catalog/main/router/CatalogRoute.kt` — правка:

```diff
@@ -4,7 +4,6 @@ import io.github.nakulov.strata.navigation.Route
 import kotlinx.serialization.SerialName
 import kotlinx.serialization.Serializable
 
-/** Маршрут каталога: с него приложение начинает работу. */
 @Serializable
 @SerialName("catalog")
-data object CatalogRoute : Route
+internal data object CatalogRoute : Route
```

- [x] 4. Запустить `./gradlew :sample:dagger:app-desktop:test --tests '*ShopAppSpec*'` — `BUILD SUCCESSFUL`

- [x] 5. Проверки языка: запустить `./gradlew :sample:dagger:home:check :sample:dagger:catalog-api:check :sample:dagger:catalog:check :sample:dagger:app-desktop:check :sample:dagger:app-android:check` — `BUILD SUCCESSFUL`

- [x] 6. Коммит «Начинать магазин с разделов» — тест и код вместе

### Приёмка
- [x] Запустить `./gradlew build` — `BUILD SUCCESSFUL`, код выхода 0
- [x] На Android и desktop работают два стека — `ShopAppSpec`, `:sample:dagger:app-android:assembleDebug`
- [x] Документация: раздел README «Магазин на Dagger» рассказывает о `home`

## PR 13: Каталог не знает о заказах
**Объём:** `catalog` — кнопка и всё, что её обслуживало; ≈ 15 файлов

### Задача 13: удалить из каталога кнопку «Заказы»
- Изменить: `sample/dagger/catalog/build.gradle.kts:17` — без `orders-api`
- Изменить: `sample/dagger/catalog/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/catalog/main/feature/catalog/CatalogActor.kt:25` — без действия «Заказы»
- Изменить: `sample/dagger/catalog/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/catalog/main/feature/catalog/CatalogFeature.kt:21` — без новости «Заказы»
- Изменить: `sample/dagger/catalog/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/catalog/main/feature/catalog/model/CatalogAction.kt:14` — без действия «Заказы»
- Изменить: `sample/dagger/catalog/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/catalog/main/feature/catalog/model/CatalogEffect.kt:14` — без эффекта «Заказы»
- Изменить: `sample/dagger/catalog/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/catalog/main/router/CatalogNavigation.kt:10` — без новости «Заказы»
- Изменить: `sample/dagger/catalog/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/catalog/main/router/CatalogRouter.kt:4` — без контракта заказов
- Изменить: `sample/dagger/catalog/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/catalog/main/view/CatalogActions.kt:8` — без действия «Заказы»
- Изменить: `sample/dagger/catalog/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/catalog/main/view/CatalogView.kt:12` — без кнопки
- Изменить: `sample/dagger/catalog/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/catalog/main/viewmodel/CatalogViewModel.kt:38` — без действия «Заказы»
- Изменить: `sample/dagger/catalog/src/desktopTest/kotlin/io/github/nakulov/strata/sample/dagger/catalog/CatalogScreensSpec.kt:18` — без перехода в заказы
- Изменить: `sample/dagger/catalog/src/desktopTest/kotlin/io/github/nakulov/strata/sample/dagger/catalog/CatalogScreensSpecData.kt:11` — без надписи «Заказы»
- Изменить: `sample/dagger/catalog/src/desktopTest/kotlin/io/github/nakulov/strata/sample/dagger/catalog/CatalogTestComponent.kt:7` — граф без контракта заказов
- Изменить: `sample/dagger/catalog/src/desktopTest/kotlin/io/github/nakulov/strata/sample/dagger/catalog/main/feature/catalog/CatalogFeatureSpec.kt:3` — без случая «Заказы»
- Изменить: `sample/dagger/catalog/src/desktopTest/kotlin/io/github/nakulov/strata/sample/dagger/catalog/main/router/CatalogRouterSpec.kt:3` — без случая «Заказы»

- [x] 1. Тест: прежние проверки каталога без перехода в заказы

`sample/dagger/catalog/src/desktopTest/kotlin/io/github/nakulov/strata/sample/dagger/catalog/CatalogScreensSpec.kt` — правка:

```diff
@@ -15,9 +15,7 @@ import io.github.nakulov.strata.navigation.screen.Screens
 import io.github.nakulov.strata.navigation.test.process.TestProcess
 import io.github.nakulov.strata.navigation.test.testNavigationHolder
 import io.github.nakulov.strata.sample.dagger.catalog.main.router.CatalogRoute
-import io.github.nakulov.strata.sample.dagger.catalog.product.router.ProductRoute
 import io.github.nakulov.strata.sample.dagger.order.storage.api.OrderStorage
-import io.github.nakulov.strata.sample.dagger.orders.api.OrdersContract
 import io.github.nakulov.strata.sample.dagger.products.api.ProductStorage
 import io.kotest.core.spec.IsolationMode
 import io.kotest.core.spec.style.BehaviorSpec
@@ -46,16 +44,8 @@ class CatalogScreensSpec : BehaviorSpec({
     val orders = mockk<OrderStorage> {
         justRun { addOrder(any()) }
     }
-    // Экрана заказов в этом модуле нет: контракт теста ведёт на карточку, по ней виден переход.
-    val contract = mockk<OrdersContract> {
-        every { createRoute(Unit) } returns ProductRoute(id = MUG_ID)
-    }
     val component = DaggerCatalogTestComponent.factory()
-        .create(
-            products,
-            orders,
-            contract,
-        )
+        .create(products, orders)
     // Мок без заглушек: предупреждение держателя роняет тест.
     val logger = mockk<StrataNavigationLogger>()
     val holder = testNavigationHolder(
@@ -91,19 +81,6 @@ class CatalogScreensSpec : BehaviorSpec({
         }
     }
 
-    given(name = "«Заказы» нажаты в каталоге") {
-        `when` {
-            runComposeUiTest {
-                setContent { StrataNavHost(holder) }
-                onNodeWithText(ORDERS_TEXT).performClick()
-                waitForIdle()
-                then {
-                    onNodeWithText(MUG_DESCRIPTION).assertExists()
-                }
-            }
-        }
-    }
-
     given(name = "количество меняли на карточке") {
         `when` {
             runComposeUiTest {
```

`sample/dagger/catalog/src/desktopTest/kotlin/io/github/nakulov/strata/sample/dagger/catalog/CatalogScreensSpecData.kt` — правка:

```diff
@@ -8,7 +8,6 @@ const val DECREASE_TEXT = "−"
 const val INCREASE_TEXT = "+"
 const val ORDER_TEXT = "Заказать"
 const val ORDERED_TEXT = "Заказ оформлен"
-const val ORDERS_TEXT = "Заказы"
 private const val KETTLE_ID = 1L
 const val KETTLE_NAME = "Чайник"
 private const val KETTLE_DESCRIPTION = "Кипятит литр воды"
```

`sample/dagger/catalog/src/desktopTest/kotlin/io/github/nakulov/strata/sample/dagger/catalog/CatalogTestComponent.kt` — правка:

```diff
@@ -4,7 +4,6 @@ import dagger.BindsInstance
 import dagger.Component
 import io.github.nakulov.strata.navigation.screen.ScreenFactory
 import io.github.nakulov.strata.sample.dagger.order.storage.api.OrderStorage
-import io.github.nakulov.strata.sample.dagger.orders.api.OrdersContract
 import io.github.nakulov.strata.sample.dagger.products.api.ProductStorage
 
 // Маленький граф экранов модуля: вместо зависимостей приложения — то, что передаст тест.
@@ -21,8 +20,6 @@ internal interface CatalogTestComponent {
             products: ProductStorage,
             @BindsInstance
             orders: OrderStorage,
-            @BindsInstance
-            contract: OrdersContract,
         ): CatalogTestComponent
     }
 }
```

`sample/dagger/catalog/src/desktopTest/kotlin/io/github/nakulov/strata/sample/dagger/catalog/main/feature/catalog/CatalogFeatureSpec.kt` — правка:

```diff
@@ -1,9 +1,7 @@
 package io.github.nakulov.strata.sample.dagger.catalog.main.feature.catalog
 
-import io.github.nakulov.kotestkit.case
 import io.github.nakulov.kotestkit.then
 import io.github.nakulov.kotestkit.`when`
-import io.github.nakulov.kotestkit.withGivens
 import io.github.nakulov.strata.core.accept
 import io.github.nakulov.strata.core.test.test
 import io.github.nakulov.strata.sample.dagger.catalog.main.feature.catalog.model.CatalogAction
@@ -50,21 +48,17 @@ class CatalogFeatureSpec : BehaviorSpec({
         }
     }
 
-    withGivens(
-        nameFn = { case -> "переход: ${case.arg1}" },
-        case(arg1 = CatalogAction.OpenProduct(id = 2), arg2 = CatalogNavigation.OpenProduct(id = 2)),
-        case(arg1 = CatalogAction.OpenOrders, arg2 = CatalogNavigation.OpenOrders),
-    ) { action, navigation ->
+    given(name = "товар выбран") {
         `when` {
             runTest {
                 feature.test(this) { news ->
-                    accept(action)
+                    accept(CatalogAction.OpenProduct(id = 2))
                     advanceUntilIdle()
                     newsConsumer(news)
                 }
             }
             then {
-                verifySequence { newsConsumer(listOf(navigation)) }
+                verifySequence { newsConsumer(listOf(CatalogNavigation.OpenProduct(id = 2))) }
                 feature.state
                     .value shouldBe CatalogState(products = emptyList())
             }
```

`sample/dagger/catalog/src/desktopTest/kotlin/io/github/nakulov/strata/sample/dagger/catalog/main/router/CatalogRouterSpec.kt` — правка:

```diff
@@ -1,44 +1,27 @@
 package io.github.nakulov.strata.sample.dagger.catalog.main.router
 
-import io.github.nakulov.kotestkit.case
 import io.github.nakulov.kotestkit.then
 import io.github.nakulov.kotestkit.`when`
-import io.github.nakulov.kotestkit.withGivens
-import io.github.nakulov.strata.navigation.Route
 import io.github.nakulov.strata.navigation.command.NavigationCommand
 import io.github.nakulov.strata.navigation.test.RecordingNavigator
 import io.github.nakulov.strata.sample.dagger.catalog.product.router.ProductRoute
-import io.github.nakulov.strata.sample.dagger.orders.api.OrdersContract
 import io.github.nakulov.strata.screen.log.StrataScreenLogger
 import io.kotest.core.spec.IsolationMode
 import io.kotest.core.spec.style.BehaviorSpec
 import io.kotest.matchers.shouldBe
-import io.mockk.every
 import io.mockk.mockk
 
 class CatalogRouterSpec : BehaviorSpec({
     isolationMode = IsolationMode.InstancePerRoot
 
-    val ordersRoute = mockk<Route>()
-    val orders = mockk<OrdersContract> {
-        every { createRoute(Unit) } returns ordersRoute
-    }
     val navigator = RecordingNavigator()
-    val router = CatalogRouter(
-        navigator,
-        orders,
-        mockk<StrataScreenLogger>(),
-    )
+    val router = CatalogRouter(navigator, mockk<StrataScreenLogger>())
 
-    withGivens(
-        nameFn = { case -> "новость: ${case.arg1}" },
-        case(arg1 = CatalogNavigation.OpenProduct(id = 2), arg2 = ProductRoute(id = 2)),
-        case(arg1 = CatalogNavigation.OpenOrders, arg2 = ordersRoute),
-    ) { news, route ->
+    given(name = "открыта карточка товара") {
         `when` {
-            router.onNavigation(news)
+            router.onNavigation(CatalogNavigation.OpenProduct(id = 2))
             then {
-                navigator.commands shouldBe listOf(NavigationCommand.Push(route = route))
+                navigator.commands shouldBe listOf(NavigationCommand.Push(route = ProductRoute(id = 2)))
             }
         }
     }
```

- [x] 2. Минимальный код: удаление кнопки, действия, новости и зависимости от `orders-api`

`sample/dagger/catalog/build.gradle.kts` — правка:

```diff
@@ -14,7 +14,6 @@ kotlin {
             implementation(projects.strataNavigation)
             implementation(projects.strataScreen)
             implementation(projects.sample.dagger.orderStorageApi)
-            implementation(projects.sample.dagger.ordersApi)
             implementation(projects.sample.dagger.productsApi)
             implementation(libs.compose.foundation)
             implementation(libs.compose.material3)
```

`sample/dagger/catalog/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/catalog/main/feature/catalog/CatalogActor.kt` — правка:

```diff
@@ -22,8 +22,5 @@ internal class CatalogActor
         on<CatalogAction.OpenProduct>(Strategy.Sequential, errorFunction = { _ -> null }) { action, _ ->
             flowOf(CatalogEffect.ProductOpened(id = action.id))
         }
-        on<CatalogAction.OpenOrders>(Strategy.Sequential, errorFunction = { _ -> null }) { _, _ ->
-            flowOf(CatalogEffect.OrdersOpened)
-        }
     }
 }
```

`sample/dagger/catalog/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/catalog/main/feature/catalog/CatalogFeature.kt` — правка:

```diff
@@ -18,11 +18,9 @@ internal class CatalogFeature
         when (effect) {
             is CatalogEffect.Loaded -> state.copy(products = effect.products)
             is CatalogEffect.ProductOpened -> state
-            is CatalogEffect.OrdersOpened -> state
         }
     },
     preProcessor = createReactions {
         on<CatalogEffect.ProductOpened> { opened, _ -> out(CatalogNavigation.OpenProduct(id = opened.id)) }
-        on<CatalogEffect.OrdersOpened> { _, _ -> out(CatalogNavigation.OpenOrders) }
     },
 )
```

`sample/dagger/catalog/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/catalog/main/feature/catalog/model/CatalogAction.kt` — правка:

```diff
@@ -11,6 +11,4 @@ internal sealed interface CatalogAction : Action {
         val id: Long,
     ) : CatalogAction,
         Wish
-
-    data object OpenOrders : CatalogAction, Wish
 }
```

`sample/dagger/catalog/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/catalog/main/feature/catalog/model/CatalogEffect.kt` — правка:

```diff
@@ -11,6 +11,4 @@ internal sealed interface CatalogEffect {
     data class ProductOpened(
         val id: Long,
     ) : CatalogEffect
-
-    data object OrdersOpened : CatalogEffect
 }
```

`sample/dagger/catalog/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/catalog/main/router/CatalogNavigation.kt` — правка:

```diff
@@ -7,6 +7,4 @@ internal sealed interface CatalogNavigation : NavigationNews {
     data class OpenProduct(
         val id: Long,
     ) : CatalogNavigation
-
-    data object OpenOrders : CatalogNavigation
 }
```

`sample/dagger/catalog/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/catalog/main/router/CatalogRouter.kt` — правка:

```diff
@@ -1,20 +1,17 @@
 package io.github.nakulov.strata.sample.dagger.catalog.main.router
 
 import io.github.nakulov.strata.navigation.command.NavigationCommand
-import io.github.nakulov.strata.navigation.contract.createRoute
 import io.github.nakulov.strata.navigation.holder.Navigator
 import io.github.nakulov.strata.sample.dagger.catalog.main.view.CatalogActions
 import io.github.nakulov.strata.sample.dagger.catalog.product.router.ProductRoute
-import io.github.nakulov.strata.sample.dagger.orders.api.OrdersContract
 import io.github.nakulov.strata.screen.log.StrataScreenLogger
 import io.github.nakulov.strata.screen.news.Router
 import javax.inject.Inject
 
-// Карточка — экран этого модуля, её маршрут виден; заказы — другой модуль, их маршрут даёт контракт.
+// Карточка — экран этого модуля, поэтому её маршрут виден без контракта.
 internal class CatalogRouter
 @Inject constructor(
     private val navigator: Navigator,
-    private val orders: OrdersContract,
     logger: StrataScreenLogger,
 ) : Router<CatalogNavigation, CatalogActions>(navigationClass = CatalogNavigation::class, logger) {
 
@@ -22,8 +19,6 @@ internal class CatalogRouter
         when (news) {
             is CatalogNavigation.OpenProduct ->
                 navigator.execute(NavigationCommand.Push(route = ProductRoute(id = news.id)))
-
-            is CatalogNavigation.OpenOrders -> navigator.execute(NavigationCommand.Push(route = orders.createRoute()))
         }
     }
 }
```

`sample/dagger/catalog/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/catalog/main/view/CatalogActions.kt` — правка:

```diff
@@ -5,6 +5,4 @@ import io.github.nakulov.strata.screen.view.ViewActions
 internal interface CatalogActions : ViewActions {
 
     fun openProduct(id: Long)
-
-    fun openOrders()
 }
```

`sample/dagger/catalog/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/catalog/main/view/CatalogView.kt` — правка:

```diff
@@ -9,7 +9,6 @@ import androidx.compose.material3.Card
 import androidx.compose.material3.ExperimentalMaterial3Api
 import androidx.compose.material3.Scaffold
 import androidx.compose.material3.Text
-import androidx.compose.material3.TextButton
 import androidx.compose.material3.TopAppBar
 import androidx.compose.runtime.Composable
 import androidx.compose.ui.Modifier
@@ -22,7 +21,6 @@ import javax.inject.Inject
 
 private const val CARD_MARGIN = 8
 private const val CARD_PADDING = 16
-private const val ORDERS = "Заказы"
 private const val TITLE = "Каталог"
 
 internal class CatalogView
@@ -31,14 +29,7 @@ internal class CatalogView
     @OptIn(ExperimentalMaterial3Api::class)
     @Composable
     override fun Content(state: CatalogViewState, actions: CatalogActions) {
-        Scaffold(
-            topBar = {
-                TopAppBar(
-                    title = { Text(text = TITLE) },
-                    actions = { TextButton(onClick = { actions.openOrders() }) { Text(text = ORDERS) } },
-                )
-            },
-        ) { padding ->
+        Scaffold(topBar = { TopAppBar(title = { Text(text = TITLE) }) }) { padding ->
             LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = padding) {
                 items(state.products) { product -> ProductItem(product, actions) }
             }
```

`sample/dagger/catalog/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/catalog/main/viewmodel/CatalogViewModel.kt` — правка:

```diff
@@ -35,8 +35,4 @@ internal class CatalogViewModel
     override fun openProduct(id: Long) {
         feature.accept(CatalogAction.OpenProduct(id = id))
     }
-
-    override fun openOrders() {
-        feature.accept(CatalogAction.OpenOrders)
-    }
 }
```

- [x] 3. Запустить `./gradlew :sample:dagger:catalog:desktopTest` — `BUILD SUCCESSFUL`

- [x] 4. Проверки языка: запустить `./gradlew :sample:dagger:catalog:check :sample:dagger:app-desktop:check` — `BUILD SUCCESSFUL`

- [x] 5. Коммит «Убрать из каталога переход к заказам» — тест и код вместе

### Приёмка
- [x] Запустить `./gradlew build` — `BUILD SUCCESSFUL`, код выхода 0
- [x] `catalog` не зависит от `orders-api`, в «Заказы» ведёт только панель

## PR 14: Заказ помнит способ доставки
**Объём:** `order-storage-api` — модель; `orders` — показ; остальное — вызовы; ≈ 13 файлов

### Задача 14: способ доставки в модели заказа и в истории
- Изменить: `sample/dagger/app-desktop/src/test/kotlin/io/github/nakulov/strata/sample/dagger/app/desktop/ShopAppSpecData.kt:10` — строка заказа с доставкой
- Изменить: `sample/dagger/catalog/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/catalog/product/feature/product/ProductActor.kt:9` — заказ с карточки — самовывоз
- Изменить: `sample/dagger/catalog/src/desktopTest/kotlin/io/github/nakulov/strata/sample/dagger/catalog/CatalogScreensSpecData.kt:2` — заказ с доставкой
- Изменить: `sample/dagger/catalog/src/desktopTest/kotlin/io/github/nakulov/strata/sample/dagger/catalog/product/feature/product/ProductFeatureSpecData.kt:2` — заказ с доставкой
- Изменить: `sample/dagger/order-storage-api/build.gradle.kts:3` — сериализация способа доставки
- Создать: `sample/dagger/order-storage-api/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/order/storage/api/model/DeliveryModel.kt` — способы доставки с именами для сохранения
- Изменить: `sample/dagger/order-storage-api/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/order/storage/api/model/OrderModel.kt:5` — поле `delivery`
- Изменить: `sample/dagger/order-storage/src/desktopTest/kotlin/io/github/nakulov/strata/sample/dagger/order/storage/MemoryOrderStorageSpecData.kt:2` — заказы с доставкой
- Изменить: `sample/dagger/orders/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/orders/main/view/OrderFormatter.kt:2` — способ доставки в строке заказа
- Изменить: `sample/dagger/orders/src/desktopTest/kotlin/io/github/nakulov/strata/sample/dagger/orders/OrdersScreensSpecData.kt:2` — строки и заказы с доставкой
- Изменить: `sample/dagger/orders/src/desktopTest/kotlin/io/github/nakulov/strata/sample/dagger/orders/main/feature/orders/OrdersFeatureSpecData.kt:2` — заказы с доставкой
- Изменить: `sample/dagger/orders/src/desktopTest/kotlin/io/github/nakulov/strata/sample/dagger/orders/main/view/OrderFormatterSpec.kt:3` — строка для каждого способа доставки
- Создать: `sample/dagger/orders/src/desktopTest/kotlin/io/github/nakulov/strata/sample/dagger/orders/main/view/OrderFormatterSpecData.kt` — заказ для проверки строки

- [x] 1. Тест: строка заказа с самовывозом и с курьером

`sample/dagger/app-desktop/src/test/kotlin/io/github/nakulov/strata/sample/dagger/app/desktop/ShopAppSpecData.kt` — правка:

```diff
@@ -7,4 +7,4 @@ const val KETTLE_TEXT = "Чайник"
 const val NO_ORDERS_TEXT = "Заказов пока нет"
 const val ORDER_TEXT = "Заказать"
 const val ORDERS_TITLE = "Заказы"
-const val THREE_KETTLES_TEXT = "Чайник × 3"
+const val THREE_KETTLES_TEXT = "Чайник × 3, самовывоз"
```

`sample/dagger/catalog/src/desktopTest/kotlin/io/github/nakulov/strata/sample/dagger/catalog/CatalogScreensSpecData.kt` — правка:

```diff
@@ -1,5 +1,6 @@
 package io.github.nakulov.strata.sample.dagger.catalog
 
+import io.github.nakulov.strata.sample.dagger.order.storage.api.model.DeliveryModel
 import io.github.nakulov.strata.sample.dagger.order.storage.api.model.OrderModel
 import io.github.nakulov.strata.sample.dagger.products.api.model.ProductModel
 
@@ -36,5 +37,9 @@ fun makeMug(): ProductModel {
 }
 
 fun makeMugOrder(): OrderModel {
-    return OrderModel(productName = MUG_NAME, quantity = 1)
+    return OrderModel(
+        productName = MUG_NAME,
+        quantity = 1,
+        delivery = DeliveryModel.PICKUP,
+    )
 }
```

`sample/dagger/catalog/src/desktopTest/kotlin/io/github/nakulov/strata/sample/dagger/catalog/product/feature/product/ProductFeatureSpecData.kt` — правка:

```diff
@@ -1,5 +1,6 @@
 package io.github.nakulov.strata.sample.dagger.catalog.product.feature.product
 
+import io.github.nakulov.strata.sample.dagger.order.storage.api.model.DeliveryModel
 import io.github.nakulov.strata.sample.dagger.order.storage.api.model.OrderModel
 import io.github.nakulov.strata.sample.dagger.products.api.model.ProductModel
 
@@ -15,5 +16,9 @@ fun makeMug(): ProductModel {
 }
 
 fun makeMugOrder(): OrderModel {
-    return OrderModel(productName = MUG_NAME, quantity = 2)
+    return OrderModel(
+        productName = MUG_NAME,
+        quantity = 2,
+        delivery = DeliveryModel.PICKUP,
+    )
 }
```

`sample/dagger/order-storage/src/desktopTest/kotlin/io/github/nakulov/strata/sample/dagger/order/storage/MemoryOrderStorageSpecData.kt` — правка:

```diff
@@ -1,13 +1,22 @@
 package io.github.nakulov.strata.sample.dagger.order.storage
 
+import io.github.nakulov.strata.sample.dagger.order.storage.api.model.DeliveryModel
 import io.github.nakulov.strata.sample.dagger.order.storage.api.model.OrderModel
 
 fun makeKettleOrder(): OrderModel {
-    return OrderModel(productName = "Чайник", quantity = 3)
+    return OrderModel(
+        productName = "Чайник",
+        quantity = 3,
+        delivery = DeliveryModel.COURIER,
+    )
 }
 
 fun makeMugOrder(): OrderModel {
-    return OrderModel(productName = "Кружка", quantity = 1)
+    return OrderModel(
+        productName = "Кружка",
+        quantity = 1,
+        delivery = DeliveryModel.PICKUP,
+    )
 }
 
 fun makeThreeOrders(): List<OrderModel> {
```

`sample/dagger/orders/src/desktopTest/kotlin/io/github/nakulov/strata/sample/dagger/orders/OrdersScreensSpecData.kt` — правка:

```diff
@@ -1,14 +1,23 @@
 package io.github.nakulov.strata.sample.dagger.orders
 
+import io.github.nakulov.strata.sample.dagger.order.storage.api.model.DeliveryModel
 import io.github.nakulov.strata.sample.dagger.order.storage.api.model.OrderModel
 
-const val KETTLE_ORDER_TEXT = "Чайник × 3"
-const val MUG_ORDER_TEXT = "Кружка × 1"
+const val KETTLE_ORDER_TEXT = "Чайник × 3, курьер"
+const val MUG_ORDER_TEXT = "Кружка × 1, самовывоз"
 const val NO_ORDERS_TEXT = "Заказов пока нет"
 
 fun makeTwoOrders(): List<OrderModel> {
     return listOf(
-        OrderModel(productName = "Чайник", quantity = 3),
-        OrderModel(productName = "Кружка", quantity = 1),
+        OrderModel(
+            productName = "Чайник",
+            quantity = 3,
+            delivery = DeliveryModel.COURIER,
+        ),
+        OrderModel(
+            productName = "Кружка",
+            quantity = 1,
+            delivery = DeliveryModel.PICKUP,
+        ),
     )
 }
```

`sample/dagger/orders/src/desktopTest/kotlin/io/github/nakulov/strata/sample/dagger/orders/main/feature/orders/OrdersFeatureSpecData.kt` — правка:

```diff
@@ -1,7 +1,14 @@
 package io.github.nakulov.strata.sample.dagger.orders.main.feature.orders
 
+import io.github.nakulov.strata.sample.dagger.order.storage.api.model.DeliveryModel
 import io.github.nakulov.strata.sample.dagger.order.storage.api.model.OrderModel
 
 fun makeKettleOrders(): List<OrderModel> {
-    return listOf(OrderModel(productName = "Чайник", quantity = 3))
+    return listOf(
+        OrderModel(
+            productName = "Чайник",
+            quantity = 3,
+            delivery = DeliveryModel.PICKUP,
+        ),
+    )
 }
```

`sample/dagger/orders/src/desktopTest/kotlin/io/github/nakulov/strata/sample/dagger/orders/main/view/OrderFormatterSpec.kt` — правка:

```diff
@@ -1,12 +1,19 @@
 package io.github.nakulov.strata.sample.dagger.orders.main.view
 
-import io.github.nakulov.kotestkit.TestOptions
+import io.github.nakulov.kotestkit.case
 import io.github.nakulov.kotestkit.shouldReturnTest
-import io.github.nakulov.strata.sample.dagger.order.storage.api.model.OrderModel
+import io.github.nakulov.kotestkit.withGivens
+import io.github.nakulov.strata.sample.dagger.order.storage.api.model.DeliveryModel
 import io.kotest.core.spec.style.BehaviorSpec
 
 class OrderFormatterSpec : BehaviorSpec({
-    shouldReturnTest(expected = "Чайник, 2", options = TestOptions(name = "товар и количество через разделитель")) {
-        OrderFormatter(separator = ", ").createLine(OrderModel(productName = "Чайник", quantity = 2))
+    val formatter = OrderFormatter(separator = " — ")
+
+    withGivens(
+        nameFn = { case -> "доставка: ${case.arg1}" },
+        case(arg1 = DeliveryModel.PICKUP, arg2 = "Чайник — 2, самовывоз"),
+        case(arg1 = DeliveryModel.COURIER, arg2 = "Чайник — 2, курьер"),
+    ) { delivery, expected ->
+        shouldReturnTest(expected) { formatter.createLine(makeKettleOrder(delivery)) }
     }
 })
```

`sample/dagger/orders/src/desktopTest/kotlin/io/github/nakulov/strata/sample/dagger/orders/main/view/OrderFormatterSpecData.kt`:

```kotlin
package io.github.nakulov.strata.sample.dagger.orders.main.view

import io.github.nakulov.strata.sample.dagger.order.storage.api.model.DeliveryModel
import io.github.nakulov.strata.sample.dagger.order.storage.api.model.OrderModel

fun makeKettleOrder(delivery: DeliveryModel): OrderModel {
    return OrderModel(
        productName = "Чайник",
        quantity = 2,
        delivery = delivery,
    )
}
```

- [x] 2. Минимальный код: `DeliveryModel`, поле `OrderModel.delivery`; карточка до появления оформления передаёт самовывоз

`sample/dagger/catalog/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/catalog/product/feature/product/ProductActor.kt` — правка:

```diff
@@ -7,6 +7,7 @@ import io.github.nakulov.strata.sample.dagger.catalog.product.feature.product.mo
 import io.github.nakulov.strata.sample.dagger.catalog.product.feature.product.model.ProductParams
 import io.github.nakulov.strata.sample.dagger.catalog.product.feature.product.model.ProductState
 import io.github.nakulov.strata.sample.dagger.order.storage.api.OrderStorage
+import io.github.nakulov.strata.sample.dagger.order.storage.api.model.DeliveryModel
 import io.github.nakulov.strata.sample.dagger.order.storage.api.model.OrderModel
 import io.github.nakulov.strata.sample.dagger.products.api.ProductStorage
 import kotlinx.coroutines.flow.flowOf
@@ -42,6 +43,13 @@ internal class ProductActor
 
     private fun addOrder(quantity: Int) {
         val product = products.getProduct(params.id)
-        orders.addOrder(OrderModel(productName = product.name, quantity = quantity))
+        // Выбора доставки на карточке нет: заказ с неё забирают сами.
+        orders.addOrder(
+            OrderModel(
+                productName = product.name,
+                quantity = quantity,
+                delivery = DeliveryModel.PICKUP,
+            ),
+        )
     }
 }
```

`sample/dagger/order-storage-api/build.gradle.kts` — правка:

```diff
@@ -1,6 +1,8 @@
 plugins {
     // Без strata.sample.library: экранов в модуле нет, Compose ему не нужен.
     alias(libs.plugins.strata.multiplatform)
+    // Выбор доставки экраны сохраняют в своём состоянии.
+    alias(libs.plugins.strata.serialization)
 }
 
 kotlin {
@@ -8,6 +10,8 @@ kotlin {
         commonMain.dependencies {
             // Flow — в сигнатуре OrderStorage.
             api(libs.kotlinx.coroutines.core)
+            // KSerializer — в созданной сериализации DeliveryModel.
+            api(libs.kotlinx.serialization.core)
         }
     }
 }
```

`sample/dagger/order-storage-api/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/order/storage/api/model/DeliveryModel.kt`:

```kotlin
package io.github.nakulov.strata.sample.dagger.order.storage.api.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** Как покупатель получит заказ: заберёт сам или дождётся курьера. */
@Serializable
enum class DeliveryModel {

    @SerialName("PICKUP")
    PICKUP,

    @SerialName("COURIER")
    COURIER,
}
```

`sample/dagger/order-storage-api/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/order/storage/api/model/OrderModel.kt` — правка:

```diff
@@ -3,4 +3,5 @@ package io.github.nakulov.strata.sample.dagger.order.storage.api.model
 data class OrderModel(
     val productName: String,
     val quantity: Int,
+    val delivery: DeliveryModel,
 )
```

`sample/dagger/orders/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/orders/main/view/OrderFormatter.kt` — правка:

```diff
@@ -1,13 +1,26 @@
 package io.github.nakulov.strata.sample.dagger.orders.main.view
 
+import io.github.nakulov.strata.sample.dagger.order.storage.api.model.DeliveryModel
 import io.github.nakulov.strata.sample.dagger.order.storage.api.model.OrderModel
 
-// Строка заказа: «Чайник × 2».
+private const val DELIVERY_SEPARATOR = ", "
+private const val PICKUP = "самовывоз"
+private const val COURIER = "курьер"
+
+// Строка заказа: «Чайник × 2, самовывоз».
 internal class OrderFormatter(
     private val separator: String,
 ) {
 
     fun createLine(order: OrderModel): String {
-        return order.productName + separator + order.quantity
+        val delivery = createDelivery(order.delivery)
+        return order.productName + separator + order.quantity + DELIVERY_SEPARATOR + delivery
+    }
+
+    private fun createDelivery(delivery: DeliveryModel): String {
+        return when (delivery) {
+            DeliveryModel.PICKUP -> PICKUP
+            DeliveryModel.COURIER -> COURIER
+        }
     }
 }
```

- [x] 3. Запустить `./gradlew :sample:dagger:orders:desktopTest --tests '*OrderFormatterSpec*'` — `BUILD SUCCESSFUL`

- [x] 4. Проверки языка: запустить `./gradlew :sample:dagger:order-storage-api:check :sample:dagger:order-storage:check :sample:dagger:orders:check :sample:dagger:catalog:check :sample:dagger:app-desktop:check` — `BUILD SUCCESSFUL`

- [x] 5. Коммит «Хранить в заказе способ доставки» — тест и код вместе

### Приёмка
- [x] Запустить `./gradlew build` — `BUILD SUCCESSFUL`, код выхода 0
- [x] История показывает способ доставки: «Чайник × 3, курьер»

## PR 15: Оформление открывается контрактом
**Объём:** новые модули `sample/dagger/checkout-api` и `sample/dagger/checkout`, пока без экранов; ≈ 15 файлов

### Задача 15: контракт оформления с его маршрутом
- Создать: `sample/dagger/checkout-api/build.gradle.kts` — сборка модуля; порог покрытия — замер, 25
- Создать: `sample/dagger/checkout-api/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/checkout/api/CheckoutContract.kt` — контракт оформления
- Создать: `sample/dagger/checkout-api/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/checkout/api/model/CheckoutInput.kt` — что оформляют
- Создать: `sample/dagger/checkout-api/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/checkout/api/model/CheckoutResult.kt` — результат: заказ сохранён
- Создать: `sample/dagger/checkout-api/src/desktopTest/kotlin/io/github/nakulov/strata/sample/dagger/checkout/api/model/CheckoutResultSpec.kt` — сохранение результата
- Создать: `sample/dagger/checkout-api/src/desktopTest/kotlin/io/github/nakulov/strata/sample/dagger/checkout/api/model/CheckoutResultSpecData.kt` — путь ресурса
- Создать: `sample/dagger/checkout-api/src/desktopTest/resources/checkout/checkout_result.json` — сохранённый результат
- Создать: `sample/dagger/checkout/build.gradle.kts` — сборка модуля оформления; порог покрытия — замер, 71
- Создать: `sample/dagger/checkout/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/checkout/CreateCheckoutContract.kt` — контракт в графе приложения
- Создать: `sample/dagger/checkout/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/checkout/main/router/CheckoutRoute.kt` — маршрут оформления
- Создать: `sample/dagger/checkout/src/desktopTest/kotlin/io/github/nakulov/strata/sample/dagger/checkout/CreateCheckoutContractSpec.kt` — маршрут контракта
- Создать: `sample/dagger/checkout/src/desktopTest/kotlin/io/github/nakulov/strata/sample/dagger/checkout/main/router/CheckoutRouteSpec.kt` — имя маршрута в сохранённом дереве
- Создать: `sample/dagger/checkout/src/desktopTest/kotlin/io/github/nakulov/strata/sample/dagger/checkout/main/router/CheckoutRouteSpecData.kt` — ресурс и `Json` теста
- Создать: `sample/dagger/checkout/src/desktopTest/resources/checkout/checkout_route.json` — сохранённый маршрут
- Изменить: `settings.gradle.kts:86` — модули `checkout` и `checkout-api`

- [x] 1. Тест: контракт ведёт на оформление; имена маршрута и результата в сохранённом дереве

`sample/dagger/checkout-api/src/desktopTest/kotlin/io/github/nakulov/strata/sample/dagger/checkout/api/model/CheckoutResultSpec.kt`:

```kotlin
package io.github.nakulov.strata.sample.dagger.checkout.api.model

import io.github.nakulov.kotestkit.serialization.withJson
import io.github.nakulov.strata.navigation.NavigationResult
import io.kotest.core.spec.style.BehaviorSpec

class CheckoutResultSpec : BehaviorSpec({
    // Незабранный результат попадает в сохранённое дерево: образец ловит смену формата.
    withJson(json = makeCheckoutResultJson()) {
        shouldDecodeTest<NavigationResult>(resource = CHECKOUT_RESULT_RESOURCE, expected = CheckoutResult)
        shouldEncodeTest<NavigationResult>(value = CheckoutResult, resource = CHECKOUT_RESULT_RESOURCE)
    }
})
```

`sample/dagger/checkout-api/src/desktopTest/kotlin/io/github/nakulov/strata/sample/dagger/checkout/api/model/CheckoutResultSpecData.kt`:

```kotlin
package io.github.nakulov.strata.sample.dagger.checkout.api.model

import io.github.nakulov.kotestkit.serialization.DefaultTestJson
import io.github.nakulov.strata.navigation.NavigationResult
import kotlinx.serialization.json.Json
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.polymorphic
import kotlinx.serialization.modules.subclass

const val CHECKOUT_RESULT_RESOURCE = "checkout/checkout_result.json"

// Как в сохранённом дереве: результат — полиморфный NavigationResult, его имя — в поле type.
fun makeCheckoutResultJson(): Json {
    return Json(DefaultTestJson) {
        serializersModule = SerializersModule {
            polymorphic(NavigationResult::class) {
                subclass(CheckoutResult::class)
            }
        }
    }
}
```

`sample/dagger/checkout-api/src/desktopTest/resources/checkout/checkout_result.json`:

```json
{
  "type": "checkout_result"
}
```

`sample/dagger/checkout/src/desktopTest/kotlin/io/github/nakulov/strata/sample/dagger/checkout/CreateCheckoutContractSpec.kt`:

```kotlin
package io.github.nakulov.strata.sample.dagger.checkout

import io.github.nakulov.kotestkit.TestOptions
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.strata.sample.dagger.checkout.api.model.CheckoutInput
import io.github.nakulov.strata.sample.dagger.checkout.main.router.CheckoutRoute
import io.kotest.core.spec.style.BehaviorSpec

class CreateCheckoutContractSpec : BehaviorSpec({
    shouldReturnTest(
        expected = CheckoutRoute(productId = 1, quantity = 3),
        options = TestOptions(name = "контракт ведёт на оформление товара"),
    ) {
        createCheckoutContract().createRoute(CheckoutInput(productId = 1, quantity = 3))
    }
})
```

`sample/dagger/checkout/src/desktopTest/kotlin/io/github/nakulov/strata/sample/dagger/checkout/main/router/CheckoutRouteSpec.kt`:

```kotlin
package io.github.nakulov.strata.sample.dagger.checkout.main.router

import io.github.nakulov.kotestkit.serialization.withJson
import io.github.nakulov.strata.navigation.Route
import io.kotest.core.spec.style.BehaviorSpec

class CheckoutRouteSpec : BehaviorSpec({
    val route = CheckoutRoute(productId = 1, quantity = 3)

    // Маршрут лежит в сохранённом дереве: смена имени сбросила бы начатое оформление.
    withJson(json = makeCheckoutRouteJson()) {
        shouldDecodeTest<Route>(resource = CHECKOUT_ROUTE_RESOURCE, expected = route)
        shouldEncodeTest<Route>(value = route, resource = CHECKOUT_ROUTE_RESOURCE)
    }
})
```

`sample/dagger/checkout/src/desktopTest/kotlin/io/github/nakulov/strata/sample/dagger/checkout/main/router/CheckoutRouteSpecData.kt`:

```kotlin
package io.github.nakulov.strata.sample.dagger.checkout.main.router

import io.github.nakulov.kotestkit.serialization.DefaultTestJson
import io.github.nakulov.strata.navigation.Route
import kotlinx.serialization.json.Json
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.polymorphic
import kotlinx.serialization.modules.subclass

const val CHECKOUT_ROUTE_RESOURCE = "checkout/checkout_route.json"

// Как в сохранённом дереве: маршрут — полиморфный Route, его имя — в поле type.
fun makeCheckoutRouteJson(): Json {
    return Json(DefaultTestJson) {
        serializersModule = SerializersModule {
            polymorphic(Route::class) {
                subclass(CheckoutRoute::class)
            }
        }
    }
}
```

`sample/dagger/checkout/src/desktopTest/resources/checkout/checkout_route.json`:

```json
{
  "type": "checkout",
  "productId": 1,
  "quantity": 3
}
```

- [x] 2. Минимальный код: `CheckoutContract`, `CheckoutInput`, `CheckoutResult` и `createCheckoutContract` с `CheckoutRoute`

`sample/dagger/checkout-api/build.gradle.kts`:

```kotlin
plugins {
    alias(libs.plugins.strata.sample.library)
    alias(libs.plugins.strata.serialization)
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            // Контракт и результат наследуют базу навигации: вызывающий видит её через api этого модуля.
            api(projects.strataNavigation)
        }
        getByName(/* name = */ "desktopTest").dependencies {
            implementation(libs.kotestkit.serialization)
            implementation(libs.kotlinx.serialization.json)
        }
    }
}

// Порог — замер (KT-TEST-7): поднимается, не снижается. Не покрыт CheckoutInput: в нём только поля.
standards {
    coverageMinBound = 25
}
```

`sample/dagger/checkout-api/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/checkout/api/CheckoutContract.kt`:

```kotlin
package io.github.nakulov.strata.sample.dagger.checkout.api

import io.github.nakulov.strata.navigation.contract.ResultScreenContract
import io.github.nakulov.strata.sample.dagger.checkout.api.model.CheckoutInput
import io.github.nakulov.strata.sample.dagger.checkout.api.model.CheckoutResult

/**
 * Открытие оформления заказа из другого модуля: сам маршрут — `internal` в `sample:dagger:checkout`. Когда заказ
 * сохранён, [CheckoutResult] приходит в `Router.onResult` открывшего экрана; закрыли без заказа — не приходит ничего.
 */
fun interface CheckoutContract : ResultScreenContract<CheckoutInput, CheckoutResult>
```

`sample/dagger/checkout-api/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/checkout/api/model/CheckoutInput.kt`:

```kotlin
package io.github.nakulov.strata.sample.dagger.checkout.api.model

/** Что оформляют: товар с номером [productId] в количестве [quantity]. */
data class CheckoutInput(
    val productId: Long,
    val quantity: Int,
)
```

`sample/dagger/checkout-api/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/checkout/api/model/CheckoutResult.kt`:

```kotlin
package io.github.nakulov.strata.sample.dagger.checkout.api.model

import io.github.nakulov.strata.navigation.NavigationResult
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** Результат оформления экрану, который его открыл: заказ сохранён. */
@Serializable
@SerialName("checkout_result")
data object CheckoutResult : NavigationResult
```

`sample/dagger/checkout/build.gradle.kts`:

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
            // CheckoutContract нужен графу приложения: его отдаёт созданный CreateCheckoutContractBindings.
            api(projects.sample.dagger.checkoutApi)
            implementation(projects.strataNavigation)
        }
        getByName(/* name = */ "desktopTest").dependencies {
            implementation(libs.kotestkit.serialization)
            implementation(libs.kotlinx.serialization.json)
        }
    }
}

// Порог — замер (KT-TEST-7): поднимается, не снижается. Поля CheckoutRoute прочитает экран оформления.
standards {
    coverageMinBound = 71
}
```

`sample/dagger/checkout/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/checkout/CreateCheckoutContract.kt`:

```kotlin
package io.github.nakulov.strata.sample.dagger.checkout

import io.github.nakulov.strata.dagger.contract.ContractEntry
import io.github.nakulov.strata.sample.dagger.checkout.api.CheckoutContract
import io.github.nakulov.strata.sample.dagger.checkout.main.router.CheckoutRoute

// В граф приложения контракт попадает сам, а получает его модуль, который открывает оформление.
@ContractEntry
internal fun createCheckoutContract(): CheckoutContract {
    return CheckoutContract { input -> CheckoutRoute(productId = input.productId, quantity = input.quantity) }
}
```

`sample/dagger/checkout/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/checkout/main/router/CheckoutRoute.kt`:

```kotlin
package io.github.nakulov.strata.sample.dagger.checkout.main.router

import io.github.nakulov.strata.navigation.ResultRoute
import io.github.nakulov.strata.sample.dagger.checkout.api.model.CheckoutResult
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
@SerialName("checkout")
internal data class CheckoutRoute(
    @SerialName("productId")
    val productId: Long,
    @SerialName("quantity")
    val quantity: Int,
) : ResultRoute<CheckoutResult>
```

`settings.gradle.kts` — правка:

```diff
@@ -84,6 +84,8 @@ include(":sample:dagger:app-android")
 include(":sample:dagger:app-desktop")
 include(":sample:dagger:catalog")
 include(":sample:dagger:catalog-api")
+include(":sample:dagger:checkout")
+include(":sample:dagger:checkout-api")
 include(":sample:dagger:home")
 include(":sample:dagger:launch")
 include(":sample:dagger:order-storage")
```

- [x] 3. Запустить `./gradlew :sample:dagger:checkout-api:desktopTest :sample:dagger:checkout:desktopTest` — `BUILD SUCCESSFUL`

- [x] 4. Проверки языка: запустить `./gradlew :sample:dagger:checkout-api:check :sample:dagger:checkout:check` — `BUILD SUCCESSFUL`

- [x] 5. Коммит «Описать открытие оформления контрактом» — тест и код вместе

### Приёмка
- [x] Запустить `./gradlew build` — `BUILD SUCCESSFUL`, код выхода 0
- [x] Вход контракта — номер товара с количеством, результат — `CheckoutResult`
- [x] Контракт ведёт на `CheckoutRoute` — `CreateCheckoutContractSpec`

## PR 16: Оформление ведёт одна фича
**Объём:** `checkout` — фича с переходами, пока без экранов; ≈ 19 файлов

### Задача 16: фича оформления: выбор доставки, шаги, заказ
- Изменить: `sample/dagger/checkout/build.gradle.kts:12` — зависимости фичи и экранов; порог покрытия — замер, 97
- Создать: `sample/dagger/checkout/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/checkout/main/feature/checkout/CheckoutActor.kt` — работа по действиям: товар, заказ
- Создать: `sample/dagger/checkout/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/checkout/main/feature/checkout/CheckoutFeature.kt` — состояние оформления и новости
- Создать: `sample/dagger/checkout/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/checkout/main/feature/checkout/model/CheckoutAction.kt` — действия шагов
- Создать: `sample/dagger/checkout/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/checkout/main/feature/checkout/model/CheckoutEffect.kt` — итоги действий
- Создать: `sample/dagger/checkout/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/checkout/main/feature/checkout/model/CheckoutParams.kt` — товар с количеством
- Создать: `sample/dagger/checkout/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/checkout/main/feature/checkout/model/CheckoutState.kt` — состояние оформления
- Создать: `sample/dagger/checkout/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/checkout/main/feature/checkout/saving/CheckoutSaved.kt` — сохраняемая часть состояния
- Создать: `sample/dagger/checkout/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/checkout/main/feature/checkout/saving/CheckoutSaver.kt` — сохранение выбора доставки
- Создать: `sample/dagger/checkout/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/checkout/main/router/CheckoutNavigation.kt` — новости о переходах
- Создать: `sample/dagger/checkout/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/checkout/main/router/CheckoutRouter.kt` — переходы между шагами с закрытием оформления
- Создать: `sample/dagger/checkout/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/checkout/main/router/ReviewRoute.kt` — маршрут шага «Проверка»
- Создать: `sample/dagger/checkout/src/desktopTest/kotlin/io/github/nakulov/strata/sample/dagger/checkout/main/feature/checkout/CheckoutFeatureSpec.kt` — действия фичи и повторный заказ
- Создать: `sample/dagger/checkout/src/desktopTest/kotlin/io/github/nakulov/strata/sample/dagger/checkout/main/feature/checkout/CheckoutFeatureSpecData.kt` — товар и заказ
- Создать: `sample/dagger/checkout/src/desktopTest/kotlin/io/github/nakulov/strata/sample/dagger/checkout/main/feature/checkout/saving/CheckoutSaverSpec.kt` — сохранение и формат
- Создать: `sample/dagger/checkout/src/desktopTest/kotlin/io/github/nakulov/strata/sample/dagger/checkout/main/feature/checkout/saving/CheckoutSaverSpecData.kt` — пути ресурсов
- Создать: `sample/dagger/checkout/src/desktopTest/kotlin/io/github/nakulov/strata/sample/dagger/checkout/main/router/CheckoutRouterSpec.kt` — команда на каждую новость
- Создать: `sample/dagger/checkout/src/desktopTest/resources/checkout/checkout_saved_courier.json` — сохранённое состояние с курьером
- Создать: `sample/dagger/checkout/src/desktopTest/resources/checkout/checkout_saved_pickup.json` — сохранённое состояние с самовывозом

- [x] 1. Тест: каждое действие — новость и состояние; второе «Оформить» не создаёт второй заказ; сохранение обоих способов доставки; команда навигации на каждую новость

`sample/dagger/checkout/src/desktopTest/kotlin/io/github/nakulov/strata/sample/dagger/checkout/main/feature/checkout/CheckoutFeatureSpec.kt`:

```kotlin
package io.github.nakulov.strata.sample.dagger.checkout.main.feature.checkout

import io.github.nakulov.kotestkit.case
import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.kotestkit.withGivens
import io.github.nakulov.strata.core.accept
import io.github.nakulov.strata.core.test.test
import io.github.nakulov.strata.sample.dagger.checkout.main.feature.checkout.model.CheckoutAction
import io.github.nakulov.strata.sample.dagger.checkout.main.feature.checkout.model.CheckoutParams
import io.github.nakulov.strata.sample.dagger.checkout.main.feature.checkout.model.CheckoutState
import io.github.nakulov.strata.sample.dagger.checkout.main.router.CheckoutNavigation
import io.github.nakulov.strata.sample.dagger.order.storage.api.OrderStorage
import io.github.nakulov.strata.sample.dagger.order.storage.api.model.DeliveryModel
import io.github.nakulov.strata.sample.dagger.products.api.ProductStorage
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.kotest.matchers.shouldBe
import io.mockk.every
import io.mockk.justRun
import io.mockk.mockk
import io.mockk.verifySequence
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest

@OptIn(ExperimentalCoroutinesApi::class)
class CheckoutFeatureSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    val newsConsumer = mockk<(List<CheckoutNavigation>) -> Unit> {
        justRun { this@mockk(any()) }
    }
    val products = mockk<ProductStorage> {
        every { getProduct(KETTLE_ID) } returns makeKettle()
    }
    val orders = mockk<OrderStorage> {
        justRun { addOrder(any()) }
    }
    val params = CheckoutParams(productId = KETTLE_ID, quantity = 3)
    val actor = CheckoutActor(
        params,
        products,
        orders,
    )
    val feature = CheckoutFeature(params, actor)

    withGivens(
        nameFn = { case -> "действие: ${case.arg1}" },
        case(
            arg1 = CheckoutAction.Load,
            arg2 = emptyList(),
            arg3 = CheckoutState(quantity = 3, product = makeKettle()),
        ),
        case(
            arg1 = CheckoutAction.SelectDelivery(delivery = DeliveryModel.COURIER),
            arg2 = emptyList(),
            arg3 = CheckoutState(quantity = 3, delivery = DeliveryModel.COURIER),
        ),
        case(
            arg1 = CheckoutAction.OpenReview,
            arg2 = listOf(CheckoutNavigation.OpenReview),
            arg3 = CheckoutState(quantity = 3),
        ),
        case(
            arg1 = CheckoutAction.ReturnToDelivery,
            arg2 = listOf(CheckoutNavigation.ReturnToDelivery),
            arg3 = CheckoutState(quantity = 3),
        ),
        case(
            arg1 = CheckoutAction.Close,
            arg2 = listOf(CheckoutNavigation.Closed),
            arg3 = CheckoutState(quantity = 3),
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

    // Второе нажатие успевает прийти до закрытия экрана.
    given(name = "выбран курьер, «Оформить» нажато дважды") {
        `when` {
            runTest {
                feature.test(this) { news ->
                    accept(CheckoutAction.SelectDelivery(delivery = DeliveryModel.COURIER))
                    advanceUntilIdle()
                    accept(CheckoutAction.Order)
                    advanceUntilIdle()
                    accept(CheckoutAction.Order)
                    advanceUntilIdle()
                    newsConsumer(news)
                }
            }
            then {
                verifySequence { orders.addOrder(makeCourierOrder()) }
                verifySequence { newsConsumer(listOf(CheckoutNavigation.Finished)) }
            }
        }
    }
})
```

`sample/dagger/checkout/src/desktopTest/kotlin/io/github/nakulov/strata/sample/dagger/checkout/main/feature/checkout/CheckoutFeatureSpecData.kt`:

```kotlin
package io.github.nakulov.strata.sample.dagger.checkout.main.feature.checkout

import io.github.nakulov.strata.sample.dagger.order.storage.api.model.DeliveryModel
import io.github.nakulov.strata.sample.dagger.order.storage.api.model.OrderModel
import io.github.nakulov.strata.sample.dagger.products.api.model.ProductModel

const val KETTLE_ID = 1L
private const val KETTLE_NAME = "Чайник"

fun makeKettle(): ProductModel {
    return ProductModel(
        id = KETTLE_ID,
        name = KETTLE_NAME,
        description = "Кипятит литр воды",
    )
}

fun makeCourierOrder(): OrderModel {
    return OrderModel(
        productName = KETTLE_NAME,
        quantity = 3,
        delivery = DeliveryModel.COURIER,
    )
}
```

`sample/dagger/checkout/src/desktopTest/kotlin/io/github/nakulov/strata/sample/dagger/checkout/main/feature/checkout/saving/CheckoutSaverSpec.kt`:

```kotlin
package io.github.nakulov.strata.sample.dagger.checkout.main.feature.checkout.saving

import io.github.nakulov.kotestkit.TestOptions
import io.github.nakulov.kotestkit.serialization.withJson
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.strata.sample.dagger.checkout.main.feature.checkout.model.CheckoutState
import io.github.nakulov.strata.sample.dagger.order.storage.api.model.DeliveryModel
import io.kotest.core.spec.style.BehaviorSpec

class CheckoutSaverSpec : BehaviorSpec({
    val saver = CheckoutSaver()
    val courier = CheckoutSaved(delivery = DeliveryModel.COURIER)
    val pickup = CheckoutSaved(delivery = DeliveryModel.PICKUP)

    shouldReturnTest(expected = courier, options = TestOptions(name = "save отдаёт только способ доставки")) {
        saver.save(CheckoutState(quantity = 3, delivery = DeliveryModel.COURIER))
    }

    shouldReturnTest(
        expected = CheckoutState(quantity = 3, delivery = DeliveryModel.COURIER),
        options = TestOptions(name = "restore берёт доставку, количество — из начального состояния"),
    ) {
        saver.restore(initial = CheckoutState(quantity = 3), saved = courier)
    }

    // Сохранённое состояние переживает смену версии: смена имени поля или способа доставки потеряла бы выбор.
    withJson {
        shouldDecodeTest(resource = COURIER_SAVED_RESOURCE, expected = courier)
        shouldEncodeTest(value = courier, resource = COURIER_SAVED_RESOURCE)
        shouldDecodeTest(resource = PICKUP_SAVED_RESOURCE, expected = pickup)
        shouldEncodeTest(value = pickup, resource = PICKUP_SAVED_RESOURCE)
    }
})
```

`sample/dagger/checkout/src/desktopTest/kotlin/io/github/nakulov/strata/sample/dagger/checkout/main/feature/checkout/saving/CheckoutSaverSpecData.kt`:

```kotlin
package io.github.nakulov.strata.sample.dagger.checkout.main.feature.checkout.saving

const val COURIER_SAVED_RESOURCE = "checkout/checkout_saved_courier.json"
const val PICKUP_SAVED_RESOURCE = "checkout/checkout_saved_pickup.json"
```

`sample/dagger/checkout/src/desktopTest/kotlin/io/github/nakulov/strata/sample/dagger/checkout/main/router/CheckoutRouterSpec.kt`:

```kotlin
package io.github.nakulov.strata.sample.dagger.checkout.main.router

import io.github.nakulov.kotestkit.case
import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.kotestkit.withGivens
import io.github.nakulov.strata.navigation.command.NavigationCommand
import io.github.nakulov.strata.navigation.test.RecordingNavigator
import io.github.nakulov.strata.sample.dagger.checkout.api.model.CheckoutResult
import io.github.nakulov.strata.screen.log.StrataScreenLogger
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.kotest.matchers.shouldBe
import io.mockk.mockk

class CheckoutRouterSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    val navigator = RecordingNavigator()
    val router = CheckoutRouter(navigator, mockk<StrataScreenLogger>())

    withGivens(
        nameFn = { case -> "новость: ${case.arg1}" },
        case(
            arg1 = CheckoutNavigation.OpenReview,
            arg2 = NavigationCommand.OnChild(command = NavigationCommand.Push(route = ReviewRoute)),
        ),
        case(
            arg1 = CheckoutNavigation.ReturnToDelivery,
            arg2 = NavigationCommand.OnChild(command = NavigationCommand.Pop()),
        ),
        case(arg1 = CheckoutNavigation.Finished, arg2 = NavigationCommand.Pop(result = CheckoutResult)),
        case(arg1 = CheckoutNavigation.Closed, arg2 = NavigationCommand.Pop()),
    ) { news, command ->
        `when` {
            router.onNavigation(news)
            then {
                navigator.commands shouldBe listOf(command)
            }
        }
    }
})
```

`sample/dagger/checkout/src/desktopTest/resources/checkout/checkout_saved_courier.json`:

```json
{
  "delivery": "COURIER"
}
```

`sample/dagger/checkout/src/desktopTest/resources/checkout/checkout_saved_pickup.json`:

```json
{
  "delivery": "PICKUP"
}
```

- [x] 2. Минимальный код: `CheckoutActor`, `CheckoutFeature`, `CheckoutSaver`, `CheckoutRouter`; маршрут шага «Проверка»

`sample/dagger/checkout/build.gradle.kts` — правка:

```diff
@@ -10,16 +10,28 @@ kotlin {
         commonMain.dependencies {
             // CheckoutContract нужен графу приложения: его отдаёт созданный CreateCheckoutContractBindings.
             api(projects.sample.dagger.checkoutApi)
+            implementation(projects.strataCore)
             implementation(projects.strataNavigation)
+            implementation(projects.strataScreen)
+            implementation(projects.sample.dagger.orderStorageApi)
+            implementation(projects.sample.dagger.productsApi)
+            implementation(libs.compose.foundation)
+            implementation(libs.compose.material3)
         }
+        // UI-тесты Compose — только на десктопе: Android host-тестам нужен Robolectric.
         getByName(/* name = */ "desktopTest").dependencies {
+            implementation(projects.strataCoreTest)
+            implementation(projects.strataNavigationTest)
             implementation(libs.kotestkit.serialization)
+            implementation(libs.kotlinx.coroutines.test)
             implementation(libs.kotlinx.serialization.json)
+            implementation(libs.compose.ui.test)
+            implementation(compose.desktop.currentOs)
         }
     }
 }
 
 // Порог — замер (KT-TEST-7): поднимается, не снижается. Поля CheckoutRoute прочитает экран оформления.
 standards {
-    coverageMinBound = 71
+    coverageMinBound = 97
 }
```

`sample/dagger/checkout/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/checkout/main/feature/checkout/CheckoutActor.kt`:

```kotlin
package io.github.nakulov.strata.sample.dagger.checkout.main.feature.checkout

import io.github.nakulov.strata.core.actor.Actor
import io.github.nakulov.strata.core.actor.Strategy
import io.github.nakulov.strata.sample.dagger.checkout.main.feature.checkout.model.CheckoutAction
import io.github.nakulov.strata.sample.dagger.checkout.main.feature.checkout.model.CheckoutEffect
import io.github.nakulov.strata.sample.dagger.checkout.main.feature.checkout.model.CheckoutParams
import io.github.nakulov.strata.sample.dagger.checkout.main.feature.checkout.model.CheckoutState
import io.github.nakulov.strata.sample.dagger.order.storage.api.OrderStorage
import io.github.nakulov.strata.sample.dagger.order.storage.api.model.OrderModel
import io.github.nakulov.strata.sample.dagger.products.api.ProductStorage
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.flowOf
import javax.inject.Inject

internal class CheckoutActor
@Inject constructor(
    private val params: CheckoutParams,
    private val products: ProductStorage,
    private val orders: OrderStorage,
) : Actor<CheckoutAction, CheckoutState, CheckoutEffect>() {

    init {
        // Данные в памяти: ошибка здесь — ошибка в коде, приложение падает.
        on<CheckoutAction.Load>(Strategy.Latest, errorFunction = { _ -> null }) { _, _ ->
            flowOf(CheckoutEffect.Loaded(product = products.getProduct(params.productId)))
        }
        on<CheckoutAction.SelectDelivery>(Strategy.Sequential, errorFunction = { _ -> null }) { select, _ ->
            flowOf(CheckoutEffect.DeliverySelected(delivery = select.delivery))
        }
        on<CheckoutAction.OpenReview>(Strategy.Sequential, errorFunction = { _ -> null }) { _, _ ->
            flowOf(CheckoutEffect.ReviewOpened)
        }
        on<CheckoutAction.ReturnToDelivery>(Strategy.Sequential, errorFunction = { _ -> null }) { _, _ ->
            flowOf(CheckoutEffect.DeliveryReturned)
        }
        on<CheckoutAction.Order>(Strategy.Sequential, errorFunction = { _ -> null }) { _, state -> createOrder(state) }
        on<CheckoutAction.Close>(Strategy.Sequential, errorFunction = { _ -> null }) { _, _ ->
            flowOf(CheckoutEffect.Closed)
        }
    }

    private fun createOrder(state: CheckoutState): Flow<CheckoutEffect> {
        if (state.isOrdered) return emptyFlow()
        val product = products.getProduct(params.productId)
        orders.addOrder(
            OrderModel(
                productName = product.name,
                quantity = state.quantity,
                delivery = state.delivery,
            ),
        )
        return flowOf(CheckoutEffect.Ordered)
    }
}
```

`sample/dagger/checkout/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/checkout/main/feature/checkout/CheckoutFeature.kt`:

```kotlin
package io.github.nakulov.strata.sample.dagger.checkout.main.feature.checkout

import io.github.nakulov.strata.core.Feature
import io.github.nakulov.strata.core.processor.createReactions
import io.github.nakulov.strata.sample.dagger.checkout.main.feature.checkout.model.CheckoutAction
import io.github.nakulov.strata.sample.dagger.checkout.main.feature.checkout.model.CheckoutEffect
import io.github.nakulov.strata.sample.dagger.checkout.main.feature.checkout.model.CheckoutParams
import io.github.nakulov.strata.sample.dagger.checkout.main.feature.checkout.model.CheckoutState
import io.github.nakulov.strata.sample.dagger.checkout.main.feature.checkout.saving.CheckoutSaver
import io.github.nakulov.strata.sample.dagger.checkout.main.router.CheckoutNavigation
import javax.inject.Inject

// Общая фича шагов: живёт во ViewModel контейнера, шаги получают её как FeatureHandle.
internal class CheckoutFeature
@Inject constructor(
    params: CheckoutParams,
    actor: CheckoutActor,
) : Feature<CheckoutAction, CheckoutState, CheckoutEffect, CheckoutNavigation>(
    initialState = CheckoutState(quantity = params.quantity),
    actor = actor,
    reducer = { state, effect ->
        when (effect) {
            is CheckoutEffect.Loaded -> state.copy(product = effect.product)
            is CheckoutEffect.DeliverySelected -> state.copy(delivery = effect.delivery)
            is CheckoutEffect.ReviewOpened -> state
            is CheckoutEffect.DeliveryReturned -> state
            is CheckoutEffect.Ordered -> state.copy(isOrdered = true)
            is CheckoutEffect.Closed -> state
        }
    },
    preProcessor = createReactions {
        on<CheckoutEffect.ReviewOpened> { _, _ -> out(CheckoutNavigation.OpenReview) }
        on<CheckoutEffect.DeliveryReturned> { _, _ -> out(CheckoutNavigation.ReturnToDelivery) }
        on<CheckoutEffect.Ordered> { _, _ -> out(CheckoutNavigation.Finished) }
        on<CheckoutEffect.Closed> { _, _ -> out(CheckoutNavigation.Closed) }
    },
    saver = CheckoutSaver(),
)
```

`sample/dagger/checkout/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/checkout/main/feature/checkout/model/CheckoutAction.kt`:

```kotlin
package io.github.nakulov.strata.sample.dagger.checkout.main.feature.checkout.model

import io.github.nakulov.strata.core.action.Action
import io.github.nakulov.strata.core.action.Wish
import io.github.nakulov.strata.sample.dagger.order.storage.api.model.DeliveryModel

internal sealed interface CheckoutAction : Action {

    data object Load : CheckoutAction, Wish

    data class SelectDelivery(
        val delivery: DeliveryModel,
    ) : CheckoutAction,
        Wish

    data object OpenReview : CheckoutAction, Wish

    data object ReturnToDelivery : CheckoutAction, Wish

    data object Order : CheckoutAction, Wish

    data object Close : CheckoutAction, Wish
}
```

`sample/dagger/checkout/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/checkout/main/feature/checkout/model/CheckoutEffect.kt`:

```kotlin
package io.github.nakulov.strata.sample.dagger.checkout.main.feature.checkout.model

import io.github.nakulov.strata.sample.dagger.order.storage.api.model.DeliveryModel
import io.github.nakulov.strata.sample.dagger.products.api.model.ProductModel

internal sealed interface CheckoutEffect {

    data class Loaded(
        val product: ProductModel,
    ) : CheckoutEffect

    data class DeliverySelected(
        val delivery: DeliveryModel,
    ) : CheckoutEffect

    data object ReviewOpened : CheckoutEffect

    data object DeliveryReturned : CheckoutEffect

    data object Ordered : CheckoutEffect

    data object Closed : CheckoutEffect
}
```

`sample/dagger/checkout/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/checkout/main/feature/checkout/model/CheckoutParams.kt`:

```kotlin
package io.github.nakulov.strata.sample.dagger.checkout.main.feature.checkout.model

// Что фиче нужно из маршрута: сам маршрут она не видит.
internal data class CheckoutParams(
    val productId: Long,
    val quantity: Int,
)
```

`sample/dagger/checkout/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/checkout/main/feature/checkout/model/CheckoutState.kt`:

```kotlin
package io.github.nakulov.strata.sample.dagger.checkout.main.feature.checkout.model

import io.github.nakulov.strata.sample.dagger.order.storage.api.model.DeliveryModel
import io.github.nakulov.strata.sample.dagger.products.api.model.ProductModel

// product = null — товар ещё не загружен. isOrdered — заказ уже сохранён: второе нажатие не сохранит его ещё раз.
internal data class CheckoutState(
    val quantity: Int,
    val delivery: DeliveryModel = DeliveryModel.PICKUP,
    val isOrdered: Boolean = false,
    val product: ProductModel? = null,
)
```

`sample/dagger/checkout/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/checkout/main/feature/checkout/saving/CheckoutSaved.kt`:

```kotlin
package io.github.nakulov.strata.sample.dagger.checkout.main.feature.checkout.saving

import io.github.nakulov.strata.sample.dagger.order.storage.api.model.DeliveryModel
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class CheckoutSaved(
    @SerialName("delivery")
    val delivery: DeliveryModel,
)
```

`sample/dagger/checkout/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/checkout/main/feature/checkout/saving/CheckoutSaver.kt`:

```kotlin
package io.github.nakulov.strata.sample.dagger.checkout.main.feature.checkout.saving

import io.github.nakulov.strata.core.saving.Saver
import io.github.nakulov.strata.sample.dagger.checkout.main.feature.checkout.model.CheckoutState
import kotlinx.serialization.serializer

// Сохраняется только выбор пользователя: количество приходит из маршрута, товар снова даёт хранилище.
internal class CheckoutSaver : Saver<CheckoutState, CheckoutSaved>(serializer<CheckoutSaved>()) {

    override fun save(state: CheckoutState): CheckoutSaved {
        return CheckoutSaved(delivery = state.delivery)
    }

    override fun restore(initial: CheckoutState, saved: CheckoutSaved): CheckoutState {
        return initial.copy(delivery = saved.delivery)
    }
}
```

`sample/dagger/checkout/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/checkout/main/router/CheckoutNavigation.kt`:

```kotlin
package io.github.nakulov.strata.sample.dagger.checkout.main.router

import io.github.nakulov.strata.screen.news.NavigationNews

internal sealed interface CheckoutNavigation : NavigationNews {

    data object OpenReview : CheckoutNavigation

    data object ReturnToDelivery : CheckoutNavigation

    data object Finished : CheckoutNavigation

    data object Closed : CheckoutNavigation
}
```

`sample/dagger/checkout/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/checkout/main/router/CheckoutRouter.kt`:

```kotlin
package io.github.nakulov.strata.sample.dagger.checkout.main.router

import io.github.nakulov.strata.navigation.command.NavigationCommand
import io.github.nakulov.strata.navigation.holder.Navigator
import io.github.nakulov.strata.sample.dagger.checkout.api.model.CheckoutResult
import io.github.nakulov.strata.screen.log.StrataScreenLogger
import io.github.nakulov.strata.screen.news.Router
import io.github.nakulov.strata.screen.view.NoActions
import javax.inject.Inject

// Переходы всех шагов ведёт контейнер: OnChild — внутри оформления, Pop — закрыть его целиком.
internal class CheckoutRouter
@Inject constructor(
    private val navigator: Navigator,
    logger: StrataScreenLogger,
) : Router<CheckoutNavigation, NoActions>(navigationClass = CheckoutNavigation::class, logger) {

    override fun onNavigation(news: CheckoutNavigation) {
        val command = when (news) {
            is CheckoutNavigation.OpenReview ->
                NavigationCommand.OnChild(command = NavigationCommand.Push(route = ReviewRoute))

            is CheckoutNavigation.ReturnToDelivery -> NavigationCommand.OnChild(command = NavigationCommand.Pop())

            is CheckoutNavigation.Finished -> NavigationCommand.Pop(result = CheckoutResult)

            is CheckoutNavigation.Closed -> NavigationCommand.Pop()
        }
        navigator.execute(command)
    }
}
```

`sample/dagger/checkout/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/checkout/main/router/ReviewRoute.kt`:

```kotlin
package io.github.nakulov.strata.sample.dagger.checkout.main.router

import io.github.nakulov.strata.navigation.Route
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// У контейнера, а не в review/router: отступление от STRATA-SCREEN-4 согласовано в плане. Шаг открывает контейнер, а
// зависеть от шагов он не может (STRATA-SCREEN-8).
@Serializable
@SerialName("checkout_review")
internal data object ReviewRoute : Route
```

- [x] 3. Запустить `./gradlew :sample:dagger:checkout:desktopTest` — `BUILD SUCCESSFUL`

- [x] 4. Проверки языка: запустить `./gradlew :sample:dagger:checkout:check` — `BUILD SUCCESSFUL`

- [x] 5. Коммит «Вести оформление заказа одной фичей» — тест и код вместе

### Приёмка
- [x] Запустить `./gradlew build` — `BUILD SUCCESSFUL`, код выхода 0
- [x] Повторное «Оформить» до закрытия экрана второй заказ не сохраняет — `CheckoutFeatureSpec`
- [x] Выбранная доставка сохраняется и восстанавливается — `CheckoutSaverSpec`

## PR 17: Оформление открывается на шаге доставки
**Объём:** `checkout` — контейнер с одним стеком, первый шаг; ≈ 20 файлов

### Задача 17: контейнер оформления и шаг «Доставка»
- Изменить: `sample/dagger/checkout/build.gradle.kts:34` — порог покрытия — 100
- Создать: `sample/dagger/checkout/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/checkout/CheckoutScreens.kt` — объявления экранов модуля
- Создать: `sample/dagger/checkout/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/checkout/delivery/view/DeliveryActions.kt` — действия шага
- Создать: `sample/dagger/checkout/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/checkout/delivery/view/DeliveryView.kt` — выбор способа доставки
- Создать: `sample/dagger/checkout/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/checkout/delivery/view/model/DeliveryViewState.kt` — выбранный способ
- Создать: `sample/dagger/checkout/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/checkout/delivery/viewmodel/DeliveryParams.kt` — фича контейнера для шага
- Создать: `sample/dagger/checkout/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/checkout/delivery/viewmodel/DeliveryViewModel.kt` — связь шага с общей фичей
- Создать: `sample/dagger/checkout/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/checkout/main/router/CheckoutStacks.kt` — один стек, первый экран — доставка
- Создать: `sample/dagger/checkout/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/checkout/main/router/DeliveryRoute.kt` — маршрут шага «Доставка»
- Создать: `sample/dagger/checkout/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/checkout/main/view/CheckoutView.kt` — заголовок над шагами
- Создать: `sample/dagger/checkout/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/checkout/main/view/CreateDeliveryTitle.kt` — подпись способа доставки
- Создать: `sample/dagger/checkout/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/checkout/main/view/model/CheckoutViewState.kt` — товар с количеством
- Создать: `sample/dagger/checkout/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/checkout/main/viewmodel/CheckoutViewModel.kt` — владелец общей фичи
- Создать: `sample/dagger/checkout/src/desktopTest/kotlin/io/github/nakulov/strata/sample/dagger/checkout/CheckoutScreensSpec.kt` — оформление в UI
- Создать: `sample/dagger/checkout/src/desktopTest/kotlin/io/github/nakulov/strata/sample/dagger/checkout/CheckoutScreensSpecData.kt` — надписи и товар
- Создать: `sample/dagger/checkout/src/desktopTest/kotlin/io/github/nakulov/strata/sample/dagger/checkout/CheckoutTestComponent.kt` — граф модуля для теста
- Создать: `sample/dagger/checkout/src/desktopTest/kotlin/io/github/nakulov/strata/sample/dagger/checkout/HostTestRoute.kt` — маршрут экрана под оформлением
- Создать: `sample/dagger/checkout/src/desktopTest/kotlin/io/github/nakulov/strata/sample/dagger/checkout/main/router/DeliveryRouteSpec.kt` — имя маршрута в сохранённом дереве
- Создать: `sample/dagger/checkout/src/desktopTest/kotlin/io/github/nakulov/strata/sample/dagger/checkout/main/router/DeliveryRouteSpecData.kt` — ресурс и `Json` теста
- Создать: `sample/dagger/checkout/src/desktopTest/resources/checkout/delivery_route.json` — сохранённый маршрут

- [x] 1. Тест: заголовок и самовывоз при открытии; выбор курьера; «Отмена» закрывает оформление; имя маршрута шага

`sample/dagger/checkout/src/desktopTest/kotlin/io/github/nakulov/strata/sample/dagger/checkout/CheckoutScreensSpec.kt`:

```kotlin
package io.github.nakulov.strata.sample.dagger.checkout

import androidx.compose.material3.Text
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.runComposeUiTest
import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.strata.navigation.command.NavigationCommand
import io.github.nakulov.strata.navigation.host.StrataNavHost
import io.github.nakulov.strata.navigation.log.StrataNavigationLogger
import io.github.nakulov.strata.navigation.screen.Screens
import io.github.nakulov.strata.navigation.screen.screen
import io.github.nakulov.strata.navigation.test.testNavigationHolder
import io.github.nakulov.strata.sample.dagger.checkout.main.router.CheckoutRoute
import io.github.nakulov.strata.sample.dagger.order.storage.api.OrderStorage
import io.github.nakulov.strata.sample.dagger.products.api.ProductStorage
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalTestApi::class, ExperimentalCoroutinesApi::class)
class CheckoutScreensSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    // Main нужен StrataView и viewModelScope; на десктопе его нет — подмена до теста.
    Dispatchers.setMain(UnconfinedTestDispatcher())
    afterSpec { Dispatchers.resetMain() }

    val products = mockk<ProductStorage> {
        every { getProduct(KETTLE_ID) } returns makeKettle()
    }
    val orders = mockk<OrderStorage>()
    val component = DaggerCheckoutTestComponent.factory()
        .create(products, orders)
    // Мок без заглушек: предупреждение держателя роняет тест.
    val holder = testNavigationHolder(
        Screens(component.screens() + screen<HostTestRoute> { _ -> Text(text = HOST_TEXT) }),
        HostTestRoute,
        mockk<StrataNavigationLogger>(),
    )
    val openCheckout = NavigationCommand.Push(route = CheckoutRoute(productId = KETTLE_ID, quantity = 3))

    given(name = "оформление открыто") {
        `when` {
            runComposeUiTest {
                setContent { StrataNavHost(holder) }
                runOnIdle { holder.execute(openCheckout) }
                waitForIdle()
                then {
                    onNodeWithText(CHECKOUT_TITLE).assertExists()
                    onNodeWithText(PICKUP_TEXT).assertIsSelected()
                    onNodeWithText(COURIER_TEXT).assertIsNotSelected()
                }
            }
        }
    }

    given(name = "выбран курьер") {
        `when` {
            runComposeUiTest {
                setContent { StrataNavHost(holder) }
                runOnIdle { holder.execute(openCheckout) }
                onNodeWithText(COURIER_TEXT).performClick()
                waitForIdle()
                then {
                    onNodeWithText(COURIER_TEXT).assertIsSelected()
                    onNodeWithText(PICKUP_TEXT).assertIsNotSelected()
                }
            }
        }
    }

    given(name = "«Отмена» на первом шаге") {
        `when` {
            runComposeUiTest {
                setContent { StrataNavHost(holder) }
                runOnIdle { holder.execute(openCheckout) }
                onNodeWithText(CLOSE_TEXT).performClick()
                waitForIdle()
                then {
                    onNodeWithText(CHECKOUT_TITLE).assertDoesNotExist()
                    onNodeWithText(HOST_TEXT).assertExists()
                }
            }
        }
    }
})
```

`sample/dagger/checkout/src/desktopTest/kotlin/io/github/nakulov/strata/sample/dagger/checkout/CheckoutScreensSpecData.kt`:

```kotlin
package io.github.nakulov.strata.sample.dagger.checkout

import io.github.nakulov.strata.sample.dagger.products.api.model.ProductModel

const val HOST_TEXT = "Экран под оформлением"
const val CHECKOUT_TITLE = "Чайник × 3"
const val PICKUP_TEXT = "Самовывоз"
const val COURIER_TEXT = "Курьер"
const val CLOSE_TEXT = "Отмена"
const val KETTLE_ID = 1L

fun makeKettle(): ProductModel {
    return ProductModel(
        id = KETTLE_ID,
        name = "Чайник",
        description = "Кипятит литр воды",
    )
}
```

`sample/dagger/checkout/src/desktopTest/kotlin/io/github/nakulov/strata/sample/dagger/checkout/CheckoutTestComponent.kt`:

```kotlin
package io.github.nakulov.strata.sample.dagger.checkout

import dagger.BindsInstance
import dagger.Component
import io.github.nakulov.strata.navigation.screen.ScreenFactory
import io.github.nakulov.strata.sample.dagger.order.storage.api.OrderStorage
import io.github.nakulov.strata.sample.dagger.products.api.ProductStorage

// Маленький граф экранов модуля: вместо хранилищ приложения — то, что передаст тест.
@Component(modules = [CheckoutEntryModule::class, DeliveryEntryModule::class])
internal interface CheckoutTestComponent {

    fun screens(): Set<ScreenFactory<*>>

    @Component.Factory
    interface Factory {

        fun create(
            @BindsInstance
            products: ProductStorage,
            @BindsInstance
            orders: OrderStorage,
        ): CheckoutTestComponent
    }
}
```

`sample/dagger/checkout/src/desktopTest/kotlin/io/github/nakulov/strata/sample/dagger/checkout/HostTestRoute.kt`:

```kotlin
package io.github.nakulov.strata.sample.dagger.checkout

import io.github.nakulov.strata.navigation.Route
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// Маршрут экрана под оформлением в UI-тесте: он виден, когда оформление закрыто.
@Serializable
@SerialName("checkout_test_host")
internal data object HostTestRoute : Route
```

`sample/dagger/checkout/src/desktopTest/kotlin/io/github/nakulov/strata/sample/dagger/checkout/main/router/DeliveryRouteSpec.kt`:

```kotlin
package io.github.nakulov.strata.sample.dagger.checkout.main.router

import io.github.nakulov.kotestkit.serialization.withJson
import io.github.nakulov.strata.navigation.Route
import io.kotest.core.spec.style.BehaviorSpec

class DeliveryRouteSpec : BehaviorSpec({
    // Маршрут лежит в сохранённом дереве: смена имени сбросила бы начатое оформление.
    withJson(json = makeDeliveryRouteJson()) {
        shouldDecodeTest<Route>(resource = DELIVERY_ROUTE_RESOURCE, expected = DeliveryRoute)
        shouldEncodeTest<Route>(value = DeliveryRoute, resource = DELIVERY_ROUTE_RESOURCE)
    }
})
```

`sample/dagger/checkout/src/desktopTest/kotlin/io/github/nakulov/strata/sample/dagger/checkout/main/router/DeliveryRouteSpecData.kt`:

```kotlin
package io.github.nakulov.strata.sample.dagger.checkout.main.router

import io.github.nakulov.kotestkit.serialization.DefaultTestJson
import io.github.nakulov.strata.navigation.Route
import kotlinx.serialization.json.Json
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.polymorphic
import kotlinx.serialization.modules.subclass

const val DELIVERY_ROUTE_RESOURCE = "checkout/delivery_route.json"

// Как в сохранённом дереве: маршрут — полиморфный Route, его имя — в поле type.
fun makeDeliveryRouteJson(): Json {
    return Json(DefaultTestJson) {
        serializersModule = SerializersModule {
            polymorphic(Route::class) {
                subclass(DeliveryRoute::class)
            }
        }
    }
}
```

`sample/dagger/checkout/src/desktopTest/resources/checkout/delivery_route.json`:

```json
{
  "type": "checkout_delivery"
}
```

- [x] 2. Минимальный код: `createContainerEntry` с данными и `createNestedScreenEntry` для шага

`sample/dagger/checkout/build.gradle.kts` — правка:

```diff
@@ -31,7 +31,7 @@ kotlin {
     }
 }
 
-// Порог — замер (KT-TEST-7): поднимается, не снижается. Поля CheckoutRoute прочитает экран оформления.
+// Порог — замер (KT-TEST-7): поднимается, не снижается.
 standards {
-    coverageMinBound = 97
+    coverageMinBound = 100
 }
```

`sample/dagger/checkout/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/checkout/CheckoutScreens.kt`:

```kotlin
package io.github.nakulov.strata.sample.dagger.checkout

import io.github.nakulov.strata.dagger.entry.ScreenEntry
import io.github.nakulov.strata.dagger.entry.createContainerEntry
import io.github.nakulov.strata.dagger.entry.createNestedScreenEntry
import io.github.nakulov.strata.sample.dagger.checkout.delivery.view.DeliveryView
import io.github.nakulov.strata.sample.dagger.checkout.delivery.viewmodel.DeliveryParams
import io.github.nakulov.strata.sample.dagger.checkout.delivery.viewmodel.DeliveryViewModel
import io.github.nakulov.strata.sample.dagger.checkout.main.feature.checkout.model.CheckoutParams
import io.github.nakulov.strata.sample.dagger.checkout.main.router.CheckoutRoute
import io.github.nakulov.strata.sample.dagger.checkout.main.router.CheckoutStacks
import io.github.nakulov.strata.sample.dagger.checkout.main.router.DeliveryRoute
import io.github.nakulov.strata.sample.dagger.checkout.main.view.CheckoutView
import io.github.nakulov.strata.sample.dagger.checkout.main.viewmodel.CheckoutViewModel

@ScreenEntry
internal val checkoutEntry =
    createContainerEntry<CheckoutRoute, CheckoutStacks, CheckoutParams, CheckoutView, CheckoutViewModel>(
        paramsFunction = { route -> CheckoutParams(productId = route.productId, quantity = route.quantity) },
    )

@ScreenEntry
internal val deliveryEntry =
    createNestedScreenEntry<DeliveryRoute, CheckoutViewModel, DeliveryParams, DeliveryView, DeliveryViewModel>(
        paramsFunction = { _, checkout -> DeliveryParams(checkout = checkout.handle) },
    )
```

`sample/dagger/checkout/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/checkout/delivery/view/DeliveryActions.kt`:

```kotlin
package io.github.nakulov.strata.sample.dagger.checkout.delivery.view

import io.github.nakulov.strata.sample.dagger.order.storage.api.model.DeliveryModel
import io.github.nakulov.strata.screen.view.ViewActions

internal interface DeliveryActions : ViewActions {

    fun select(delivery: DeliveryModel)

    fun close()
}
```

`sample/dagger/checkout/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/checkout/delivery/view/DeliveryView.kt`:

```kotlin
package io.github.nakulov.strata.sample.dagger.checkout.delivery.view

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import io.github.nakulov.strata.sample.dagger.checkout.delivery.view.model.DeliveryViewState
import io.github.nakulov.strata.sample.dagger.checkout.main.view.createDeliveryTitle
import io.github.nakulov.strata.sample.dagger.order.storage.api.model.DeliveryModel
import io.github.nakulov.strata.screen.news.NoEvents
import io.github.nakulov.strata.screen.view.StrataView
import javax.inject.Inject

private const val SCREEN_PADDING = 16
private const val CLOSE = "Отмена"

internal class DeliveryView
@Inject constructor() : StrataView<DeliveryViewState, NoEvents, DeliveryActions>() {

    @Composable
    override fun Content(state: DeliveryViewState, actions: DeliveryActions) {
        Surface(modifier = Modifier.fillMaxSize()) {
            Column(modifier = Modifier.padding(all = SCREEN_PADDING.dp)) {
                DeliveryModel.entries.forEach { delivery ->
                    DeliveryItem(
                        delivery = delivery,
                        isSelected = delivery == state.selected,
                        onClickAction = { actions.select(delivery) },
                    )
                }
                TextButton(onClick = { actions.close() }) { Text(text = CLOSE) }
            }
        }
    }

    @Composable
    private fun DeliveryItem(
        delivery: DeliveryModel,
        isSelected: Boolean,
        onClickAction: () -> Unit,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth()
                .selectable(
                    selected = isSelected,
                    role = Role.RadioButton,
                    onClick = onClickAction,
                ),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // Нажимается вся строка, поэтому у самого переключателя обработчика нет.
            RadioButton(selected = isSelected, onClick = null)
            Text(text = createDeliveryTitle(delivery), modifier = Modifier.padding(all = SCREEN_PADDING.dp))
        }
    }
}
```

`sample/dagger/checkout/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/checkout/delivery/view/model/DeliveryViewState.kt`:

```kotlin
package io.github.nakulov.strata.sample.dagger.checkout.delivery.view.model

import io.github.nakulov.strata.sample.dagger.order.storage.api.model.DeliveryModel
import io.github.nakulov.strata.screen.view.ViewState

internal data class DeliveryViewState(
    val selected: DeliveryModel,
) : ViewState
```

`sample/dagger/checkout/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/checkout/delivery/viewmodel/DeliveryParams.kt`:

```kotlin
package io.github.nakulov.strata.sample.dagger.checkout.delivery.viewmodel

import io.github.nakulov.strata.core.FeatureHandle
import io.github.nakulov.strata.sample.dagger.checkout.main.feature.checkout.model.CheckoutAction
import io.github.nakulov.strata.sample.dagger.checkout.main.feature.checkout.model.CheckoutState

// Что шагу нужно от контейнера: сам контейнер и его ViewModel шаг не видит.
internal data class DeliveryParams(
    val checkout: FeatureHandle<CheckoutAction, CheckoutState>,
)
```

`sample/dagger/checkout/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/checkout/delivery/viewmodel/DeliveryViewModel.kt`:

```kotlin
package io.github.nakulov.strata.sample.dagger.checkout.delivery.viewmodel

import io.github.nakulov.strata.core.accept
import io.github.nakulov.strata.sample.dagger.checkout.delivery.view.DeliveryActions
import io.github.nakulov.strata.sample.dagger.checkout.delivery.view.model.DeliveryViewState
import io.github.nakulov.strata.sample.dagger.checkout.main.feature.checkout.model.CheckoutAction
import io.github.nakulov.strata.sample.dagger.order.storage.api.model.DeliveryModel
import io.github.nakulov.strata.screen.news.NoEvents
import io.github.nakulov.strata.screen.news.NoNavigationRouter
import io.github.nakulov.strata.screen.viewmodel.StrataViewModel
import io.github.nakulov.strata.screen.viewmodel.viewStateOf
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject

// Своей фичи у шага нет: выбор и переходы — у общей фичи оформления.
internal class DeliveryViewModel
@Inject constructor(
    params: DeliveryParams,
) : StrataViewModel<DeliveryViewState, NoEvents, DeliveryActions, NoNavigationRouter>(
    features = emptyList(),
    sharedFeatures = listOf(params.checkout),
    eventClass = NoEvents::class,
),
    DeliveryActions {

    override val viewState: StateFlow<DeliveryViewState> = viewStateOf(params.checkout) { state ->
        DeliveryViewState(selected = state.delivery)
    }

    override val actions: DeliveryActions
        get() = this

    private val checkout = params.checkout

    override fun select(delivery: DeliveryModel) {
        checkout.accept(CheckoutAction.SelectDelivery(delivery = delivery))
    }

    override fun close() {
        checkout.accept(CheckoutAction.Close)
    }
}
```

`sample/dagger/checkout/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/checkout/main/router/CheckoutStacks.kt`:

```kotlin
package io.github.nakulov.strata.sample.dagger.checkout.main.router

import io.github.nakulov.strata.dagger.container.ContainerStacks
import io.github.nakulov.strata.navigation.Route
import javax.inject.Inject

// Стек один: шаги ложатся в него друг на друга, и «назад» ведёт по ним.
internal class CheckoutStacks
@Inject constructor() : ContainerStacks<CheckoutRoute> {

    override fun createStartRoutes(route: CheckoutRoute): List<Route> {
        return listOf(DeliveryRoute)
    }
}
```

`sample/dagger/checkout/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/checkout/main/router/DeliveryRoute.kt`:

```kotlin
package io.github.nakulov.strata.sample.dagger.checkout.main.router

import io.github.nakulov.strata.navigation.Route
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// У контейнера, а не в delivery/router: отступление от STRATA-SCREEN-4 согласовано в плане. Шаг открывает контейнер, а
// зависеть от шагов он не может (STRATA-SCREEN-8).
@Serializable
@SerialName("checkout_delivery")
internal data object DeliveryRoute : Route
```

`sample/dagger/checkout/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/checkout/main/view/CheckoutView.kt`:

```kotlin
package io.github.nakulov.strata.sample.dagger.checkout.main.view

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import io.github.nakulov.strata.navigation.host.containerPanel
import io.github.nakulov.strata.navigation.screen.ContainerScope
import io.github.nakulov.strata.sample.dagger.checkout.main.view.model.CheckoutViewState
import io.github.nakulov.strata.screen.news.NoEvents
import io.github.nakulov.strata.screen.view.NoActions
import io.github.nakulov.strata.screen.view.StrataContainerView
import javax.inject.Inject

private const val QUANTITY_SEPARATOR = " × "

// Что оформляют — в заголовке: он помечен containerPanel и стоит на месте, пока под ним сменяются шаги.
internal class CheckoutView
@Inject constructor() : StrataContainerView<CheckoutViewState, NoEvents, NoActions>() {

    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    override fun Content(
        scope: ContainerScope,
        state: CheckoutViewState,
        actions: NoActions,
    ) {
        Scaffold(
            topBar = { TopAppBar(title = { Title(state) }, modifier = Modifier.containerPanel(scope)) },
        ) { padding ->
            Box(modifier = Modifier.padding(padding)) {
                scope.Content()
            }
        }
    }

    @Composable
    private fun Title(state: CheckoutViewState) {
        state.productName?.let { name -> Text(text = name + QUANTITY_SEPARATOR + state.quantity) }
    }
}
```

`sample/dagger/checkout/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/checkout/main/view/CreateDeliveryTitle.kt`:

```kotlin
package io.github.nakulov.strata.sample.dagger.checkout.main.view

import io.github.nakulov.strata.sample.dagger.order.storage.api.model.DeliveryModel

private const val PICKUP = "Самовывоз"
private const val COURIER = "Курьер"

// Одна подпись на все шаги: что выбрали, то и увидят перед заказом.
internal fun createDeliveryTitle(delivery: DeliveryModel): String {
    return when (delivery) {
        DeliveryModel.PICKUP -> PICKUP
        DeliveryModel.COURIER -> COURIER
    }
}
```

`sample/dagger/checkout/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/checkout/main/view/model/CheckoutViewState.kt`:

```kotlin
package io.github.nakulov.strata.sample.dagger.checkout.main.view.model

import io.github.nakulov.strata.screen.view.ViewState

internal data class CheckoutViewState(
    val quantity: Int,
    val productName: String? = null,
) : ViewState
```

`sample/dagger/checkout/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/checkout/main/viewmodel/CheckoutViewModel.kt`:

```kotlin
package io.github.nakulov.strata.sample.dagger.checkout.main.viewmodel

import io.github.nakulov.strata.core.FeatureHandle
import io.github.nakulov.strata.core.accept
import io.github.nakulov.strata.sample.dagger.checkout.main.feature.checkout.CheckoutFeature
import io.github.nakulov.strata.sample.dagger.checkout.main.feature.checkout.model.CheckoutAction
import io.github.nakulov.strata.sample.dagger.checkout.main.feature.checkout.model.CheckoutState
import io.github.nakulov.strata.sample.dagger.checkout.main.router.CheckoutRouter
import io.github.nakulov.strata.sample.dagger.checkout.main.view.model.CheckoutViewState
import io.github.nakulov.strata.screen.news.NoEvents
import io.github.nakulov.strata.screen.view.NoActions
import io.github.nakulov.strata.screen.viewmodel.StrataViewModel
import io.github.nakulov.strata.screen.viewmodel.viewStateOf
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject

// Держит общую фичу шагов: пока оформление открыто, она одна на все шаги.
internal class CheckoutViewModel
@Inject constructor(
    private val feature: CheckoutFeature,
) : StrataViewModel<CheckoutViewState, NoEvents, NoActions, CheckoutRouter>(
    features = listOf(feature),
    eventClass = NoEvents::class,
) {

    override val viewState: StateFlow<CheckoutViewState> = viewStateOf(feature) { state ->
        CheckoutViewState(quantity = state.quantity, productName = state.product?.name)
    }

    // Своих действий у контейнера нет: шаги работают с фичей через handle.
    override val actions: NoActions = NoActions

    val handle: FeatureHandle<CheckoutAction, CheckoutState>
        get() = feature

    override fun onCreate() {
        feature.accept(CheckoutAction.Load)
    }
}
```

- [x] 3. Запустить `./gradlew :sample:dagger:checkout:desktopTest --tests '*CheckoutScreensSpec*' --tests '*DeliveryRouteSpec*'` — `BUILD SUCCESSFUL`

- [x] 4. Проверки языка: запустить `./gradlew :sample:dagger:checkout:check` — `BUILD SUCCESSFUL`

- [x] 5. Коммит «Открывать оформление на шаге доставки» — тест и код вместе

### Приёмка
- [x] Запустить `./gradlew build` — `BUILD SUCCESSFUL`, код выхода 0
- [x] Шаг берёт фичу у контейнера через `createNestedScreenEntry` и своей фичи не создаёт

## PR 18: Заказ проверяется перед оформлением
**Объём:** `checkout` — второй шаг; приложения подключают модуль; ≈ 17 файлов

### Задача 18: шаг «Проверка»
- Изменить: `sample/dagger/app-android/build.gradle.kts:10` — подключён `checkout`
- Изменить: `sample/dagger/app-desktop/build.gradle.kts:9` — подключён `checkout`
- Изменить: `sample/dagger/checkout/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/checkout/CheckoutScreens.kt:12` — объявление шага «Проверка»
- Изменить: `sample/dagger/checkout/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/checkout/delivery/view/DeliveryActions.kt:9` — действие «Дальше»
- Изменить: `sample/dagger/checkout/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/checkout/delivery/view/DeliveryView.kt:8` — кнопка «Дальше»
- Изменить: `sample/dagger/checkout/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/checkout/delivery/viewmodel/DeliveryViewModel.kt:38` — переход к проверке
- Создать: `sample/dagger/checkout/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/checkout/review/view/ReviewActions.kt` — действия шага
- Создать: `sample/dagger/checkout/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/checkout/review/view/ReviewView.kt` — проверка заказа
- Создать: `sample/dagger/checkout/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/checkout/review/view/model/ReviewViewState.kt` — способ доставки на проверке
- Создать: `sample/dagger/checkout/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/checkout/review/viewmodel/ReviewParams.kt` — фича контейнера для шага
- Создать: `sample/dagger/checkout/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/checkout/review/viewmodel/ReviewViewModel.kt` — связь шага с общей фичей
- Изменить: `sample/dagger/checkout/src/desktopTest/kotlin/io/github/nakulov/strata/sample/dagger/checkout/CheckoutScreensSpec.kt:13` — оба шага, возврат, заказ, восстановление
- Изменить: `sample/dagger/checkout/src/desktopTest/kotlin/io/github/nakulov/strata/sample/dagger/checkout/CheckoutScreensSpecData.kt:2` — надписи второго шага и заказ
- Изменить: `sample/dagger/checkout/src/desktopTest/kotlin/io/github/nakulov/strata/sample/dagger/checkout/CheckoutTestComponent.kt:10` — граф с шагом «Проверка»
- Создать: `sample/dagger/checkout/src/desktopTest/kotlin/io/github/nakulov/strata/sample/dagger/checkout/main/router/ReviewRouteSpec.kt` — имя маршрута в сохранённом дереве
- Создать: `sample/dagger/checkout/src/desktopTest/kotlin/io/github/nakulov/strata/sample/dagger/checkout/main/router/ReviewRouteSpecData.kt` — ресурс и `Json` теста
- Создать: `sample/dagger/checkout/src/desktopTest/resources/checkout/review_route.json` — сохранённый маршрут

- [x] 1. Тест: «Назад» с проверки — выбор сохранён; оформление до конца; восстановление на втором шаге; имя маршрута шага

`sample/dagger/checkout/src/desktopTest/kotlin/io/github/nakulov/strata/sample/dagger/checkout/CheckoutScreensSpec.kt` — правка:

```diff
@@ -11,9 +11,11 @@ import io.github.nakulov.kotestkit.then
 import io.github.nakulov.kotestkit.`when`
 import io.github.nakulov.strata.navigation.command.NavigationCommand
 import io.github.nakulov.strata.navigation.host.StrataNavHost
+import io.github.nakulov.strata.navigation.host.rememberNavigationHolder
 import io.github.nakulov.strata.navigation.log.StrataNavigationLogger
 import io.github.nakulov.strata.navigation.screen.Screens
 import io.github.nakulov.strata.navigation.screen.screen
+import io.github.nakulov.strata.navigation.test.process.TestProcess
 import io.github.nakulov.strata.navigation.test.testNavigationHolder
 import io.github.nakulov.strata.sample.dagger.checkout.main.router.CheckoutRoute
 import io.github.nakulov.strata.sample.dagger.order.storage.api.OrderStorage
@@ -21,7 +23,9 @@ import io.github.nakulov.strata.sample.dagger.products.api.ProductStorage
 import io.kotest.core.spec.IsolationMode
 import io.kotest.core.spec.style.BehaviorSpec
 import io.mockk.every
+import io.mockk.justRun
 import io.mockk.mockk
+import io.mockk.verifySequence
 import kotlinx.coroutines.Dispatchers
 import kotlinx.coroutines.ExperimentalCoroutinesApi
 import kotlinx.coroutines.test.UnconfinedTestDispatcher
@@ -39,16 +43,21 @@ class CheckoutScreensSpec : BehaviorSpec({
     val products = mockk<ProductStorage> {
         every { getProduct(KETTLE_ID) } returns makeKettle()
     }
-    val orders = mockk<OrderStorage>()
+    val orders = mockk<OrderStorage> {
+        justRun { addOrder(any()) }
+    }
     val component = DaggerCheckoutTestComponent.factory()
         .create(products, orders)
     // Мок без заглушек: предупреждение держателя роняет тест.
+    val logger = mockk<StrataNavigationLogger>()
+    val screens = Screens(component.screens() + screen<HostTestRoute> { _ -> Text(text = HOST_TEXT) })
     val holder = testNavigationHolder(
-        Screens(component.screens() + screen<HostTestRoute> { _ -> Text(text = HOST_TEXT) }),
+        screens,
         HostTestRoute,
-        mockk<StrataNavigationLogger>(),
+        logger,
     )
-    val openCheckout = NavigationCommand.Push(route = CheckoutRoute(productId = KETTLE_ID, quantity = 3))
+    val checkoutRoute = CheckoutRoute(productId = KETTLE_ID, quantity = 3)
+    val openCheckout = NavigationCommand.Push(route = checkoutRoute)
 
     given(name = "оформление открыто") {
         `when` {
@@ -65,12 +74,31 @@ class CheckoutScreensSpec : BehaviorSpec({
         }
     }
 
-    given(name = "выбран курьер") {
+    given(name = "«Отмена» на первом шаге") {
+        `when` {
+            runComposeUiTest {
+                setContent { StrataNavHost(holder) }
+                runOnIdle { holder.execute(openCheckout) }
+                onNodeWithText(CLOSE_TEXT).performClick()
+                waitForIdle()
+                then {
+                    onNodeWithText(CHECKOUT_TITLE).assertDoesNotExist()
+                    onNodeWithText(HOST_TEXT).assertExists()
+                }
+            }
+        }
+    }
+
+    given(name = "выбран курьер, «Дальше» и «Назад»") {
         `when` {
             runComposeUiTest {
                 setContent { StrataNavHost(holder) }
                 runOnIdle { holder.execute(openCheckout) }
                 onNodeWithText(COURIER_TEXT).performClick()
+                onNodeWithText(NEXT_TEXT).performClick()
+                waitForIdle()
+                onNodeWithText(REVIEW_COURIER_TEXT).assertExists()
+                onNodeWithText(BACK_TEXT).performClick()
                 waitForIdle()
                 then {
                     onNodeWithText(COURIER_TEXT).assertIsSelected()
@@ -80,16 +108,46 @@ class CheckoutScreensSpec : BehaviorSpec({
         }
     }
 
-    given(name = "«Отмена» на первом шаге") {
+    given(name = "выбран курьер, заказ оформлен") {
         `when` {
             runComposeUiTest {
                 setContent { StrataNavHost(holder) }
                 runOnIdle { holder.execute(openCheckout) }
-                onNodeWithText(CLOSE_TEXT).performClick()
+                onNodeWithText(COURIER_TEXT).performClick()
+                onNodeWithText(NEXT_TEXT).performClick()
+                onNodeWithText(ORDER_TEXT).performClick()
                 waitForIdle()
                 then {
-                    onNodeWithText(CHECKOUT_TITLE).assertDoesNotExist()
                     onNodeWithText(HOST_TEXT).assertExists()
+                    onNodeWithText(CHECKOUT_TITLE).assertDoesNotExist()
+                    verifySequence { orders.addOrder(makeKettleOrder()) }
+                }
+            }
+        }
+    }
+
+    given(name = "процесс убит и восстановлен на втором шаге") {
+        val process = TestProcess()
+        `when` {
+            runComposeUiTest {
+                setContent {
+                    process.Content {
+                        StrataNavHost(
+                            rememberNavigationHolder(
+                                screens,
+                                checkoutRoute,
+                                logger,
+                            ),
+                        )
+                    }
+                }
+                onNodeWithText(COURIER_TEXT).performClick()
+                onNodeWithText(NEXT_TEXT).performClick()
+                runOnIdle { process.restart() }
+                waitForIdle()
+                then {
+                    onNodeWithText(CHECKOUT_TITLE).assertExists()
+                    onNodeWithText(REVIEW_COURIER_TEXT).assertExists()
                 }
             }
         }
```

`sample/dagger/checkout/src/desktopTest/kotlin/io/github/nakulov/strata/sample/dagger/checkout/CheckoutScreensSpecData.kt` — правка:

```diff
@@ -1,5 +1,7 @@
 package io.github.nakulov.strata.sample.dagger.checkout
 
+import io.github.nakulov.strata.sample.dagger.order.storage.api.model.DeliveryModel
+import io.github.nakulov.strata.sample.dagger.order.storage.api.model.OrderModel
 import io.github.nakulov.strata.sample.dagger.products.api.model.ProductModel
 
 const val HOST_TEXT = "Экран под оформлением"
@@ -7,8 +9,20 @@ const val CHECKOUT_TITLE = "Чайник × 3"
 const val PICKUP_TEXT = "Самовывоз"
 const val COURIER_TEXT = "Курьер"
 const val CLOSE_TEXT = "Отмена"
+const val NEXT_TEXT = "Дальше"
+const val REVIEW_COURIER_TEXT = "Доставка: Курьер"
+const val BACK_TEXT = "Назад"
+const val ORDER_TEXT = "Оформить"
 const val KETTLE_ID = 1L
 
+fun makeKettleOrder(): OrderModel {
+    return OrderModel(
+        productName = "Чайник",
+        quantity = 3,
+        delivery = DeliveryModel.COURIER,
+    )
+}
+
 fun makeKettle(): ProductModel {
     return ProductModel(
         id = KETTLE_ID,
```

`sample/dagger/checkout/src/desktopTest/kotlin/io/github/nakulov/strata/sample/dagger/checkout/CheckoutTestComponent.kt` — правка:

```diff
@@ -7,7 +7,13 @@ import io.github.nakulov.strata.sample.dagger.order.storage.api.OrderStorage
 import io.github.nakulov.strata.sample.dagger.products.api.ProductStorage
 
 // Маленький граф экранов модуля: вместо хранилищ приложения — то, что передаст тест.
-@Component(modules = [CheckoutEntryModule::class, DeliveryEntryModule::class])
+@Component(
+    modules = [
+        CheckoutEntryModule::class,
+        DeliveryEntryModule::class,
+        ReviewEntryModule::class,
+    ],
+)
 internal interface CheckoutTestComponent {
 
     fun screens(): Set<ScreenFactory<*>>
```

`sample/dagger/checkout/src/desktopTest/kotlin/io/github/nakulov/strata/sample/dagger/checkout/main/router/ReviewRouteSpec.kt`:

```kotlin
package io.github.nakulov.strata.sample.dagger.checkout.main.router

import io.github.nakulov.kotestkit.serialization.withJson
import io.github.nakulov.strata.navigation.Route
import io.kotest.core.spec.style.BehaviorSpec

class ReviewRouteSpec : BehaviorSpec({
    // Маршрут лежит в сохранённом дереве: смена имени сбросила бы начатое оформление.
    withJson(json = makeReviewRouteJson()) {
        shouldDecodeTest<Route>(resource = REVIEW_ROUTE_RESOURCE, expected = ReviewRoute)
        shouldEncodeTest<Route>(value = ReviewRoute, resource = REVIEW_ROUTE_RESOURCE)
    }
})
```

`sample/dagger/checkout/src/desktopTest/kotlin/io/github/nakulov/strata/sample/dagger/checkout/main/router/ReviewRouteSpecData.kt`:

```kotlin
package io.github.nakulov.strata.sample.dagger.checkout.main.router

import io.github.nakulov.kotestkit.serialization.DefaultTestJson
import io.github.nakulov.strata.navigation.Route
import kotlinx.serialization.json.Json
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.polymorphic
import kotlinx.serialization.modules.subclass

const val REVIEW_ROUTE_RESOURCE = "checkout/review_route.json"

// Как в сохранённом дереве: маршрут — полиморфный Route, его имя — в поле type.
fun makeReviewRouteJson(): Json {
    return Json(DefaultTestJson) {
        serializersModule = SerializersModule {
            polymorphic(Route::class) {
                subclass(ReviewRoute::class)
            }
        }
    }
}
```

`sample/dagger/checkout/src/desktopTest/resources/checkout/review_route.json`:

```json
{
  "type": "checkout_review"
}
```

- [x] 2. Минимальный код: экран проверки, кнопка «Дальше», `checkout` в сборках приложений

`sample/dagger/app-android/build.gradle.kts` — правка:

```diff
@@ -8,6 +8,7 @@ dependencies {
     implementation(projects.strataNavigation)
     implementation(projects.strataScreen)
     implementation(projects.sample.dagger.catalog)
+    implementation(projects.sample.dagger.checkout)
     implementation(projects.sample.dagger.home)
     implementation(projects.sample.dagger.launch)
     implementation(projects.sample.dagger.orders)
```

`sample/dagger/app-desktop/build.gradle.kts` — правка:

```diff
@@ -7,6 +7,7 @@ plugins {
 dependencies {
     implementation(projects.strataNavigation)
     implementation(projects.sample.dagger.catalog)
+    implementation(projects.sample.dagger.checkout)
     implementation(projects.sample.dagger.home)
     implementation(projects.sample.dagger.orders)
     implementation(projects.sample.dagger.orderStorage)
```

`sample/dagger/checkout/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/checkout/CheckoutScreens.kt` — правка:

```diff
@@ -10,8 +10,12 @@ import io.github.nakulov.strata.sample.dagger.checkout.main.feature.checkout.mod
 import io.github.nakulov.strata.sample.dagger.checkout.main.router.CheckoutRoute
 import io.github.nakulov.strata.sample.dagger.checkout.main.router.CheckoutStacks
 import io.github.nakulov.strata.sample.dagger.checkout.main.router.DeliveryRoute
+import io.github.nakulov.strata.sample.dagger.checkout.main.router.ReviewRoute
 import io.github.nakulov.strata.sample.dagger.checkout.main.view.CheckoutView
 import io.github.nakulov.strata.sample.dagger.checkout.main.viewmodel.CheckoutViewModel
+import io.github.nakulov.strata.sample.dagger.checkout.review.view.ReviewView
+import io.github.nakulov.strata.sample.dagger.checkout.review.viewmodel.ReviewParams
+import io.github.nakulov.strata.sample.dagger.checkout.review.viewmodel.ReviewViewModel
 
 @ScreenEntry
 internal val checkoutEntry =
@@ -24,3 +28,9 @@ internal val deliveryEntry =
     createNestedScreenEntry<DeliveryRoute, CheckoutViewModel, DeliveryParams, DeliveryView, DeliveryViewModel>(
         paramsFunction = { _, checkout -> DeliveryParams(checkout = checkout.handle) },
     )
+
+@ScreenEntry
+internal val reviewEntry =
+    createNestedScreenEntry<ReviewRoute, CheckoutViewModel, ReviewParams, ReviewView, ReviewViewModel>(
+        paramsFunction = { _, checkout -> ReviewParams(checkout = checkout.handle) },
+    )
```

`sample/dagger/checkout/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/checkout/delivery/view/DeliveryActions.kt` — правка:

```diff
@@ -7,5 +7,7 @@ internal interface DeliveryActions : ViewActions {
 
     fun select(delivery: DeliveryModel)
 
+    fun goNext()
+
     fun close()
 }
```

`sample/dagger/checkout/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/checkout/delivery/view/DeliveryView.kt` — правка:

```diff
@@ -6,6 +6,7 @@ import androidx.compose.foundation.layout.fillMaxSize
 import androidx.compose.foundation.layout.fillMaxWidth
 import androidx.compose.foundation.layout.padding
 import androidx.compose.foundation.selection.selectable
+import androidx.compose.material3.Button
 import androidx.compose.material3.RadioButton
 import androidx.compose.material3.Surface
 import androidx.compose.material3.Text
@@ -24,6 +25,7 @@ import javax.inject.Inject
 
 private const val SCREEN_PADDING = 16
 private const val CLOSE = "Отмена"
+private const val NEXT = "Дальше"
 
 internal class DeliveryView
 @Inject constructor() : StrataView<DeliveryViewState, NoEvents, DeliveryActions>() {
@@ -39,7 +41,10 @@ internal class DeliveryView
                         onClickAction = { actions.select(delivery) },
                     )
                 }
-                TextButton(onClick = { actions.close() }) { Text(text = CLOSE) }
+                Row {
+                    TextButton(onClick = { actions.close() }) { Text(text = CLOSE) }
+                    Button(onClick = { actions.goNext() }) { Text(text = NEXT) }
+                }
             }
         }
     }
```

`sample/dagger/checkout/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/checkout/delivery/viewmodel/DeliveryViewModel.kt` — правка:

```diff
@@ -36,6 +36,10 @@ internal class DeliveryViewModel
         checkout.accept(CheckoutAction.SelectDelivery(delivery = delivery))
     }
 
+    override fun goNext() {
+        checkout.accept(CheckoutAction.OpenReview)
+    }
+
     override fun close() {
         checkout.accept(CheckoutAction.Close)
     }
```

`sample/dagger/checkout/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/checkout/review/view/ReviewActions.kt`:

```kotlin
package io.github.nakulov.strata.sample.dagger.checkout.review.view

import io.github.nakulov.strata.screen.view.ViewActions

internal interface ReviewActions : ViewActions {

    fun goBack()

    fun order()
}
```

`sample/dagger/checkout/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/checkout/review/view/ReviewView.kt`:

```kotlin
package io.github.nakulov.strata.sample.dagger.checkout.review.view

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.github.nakulov.strata.sample.dagger.checkout.main.view.createDeliveryTitle
import io.github.nakulov.strata.sample.dagger.checkout.review.view.model.ReviewViewState
import io.github.nakulov.strata.screen.news.NoEvents
import io.github.nakulov.strata.screen.view.StrataView
import javax.inject.Inject

private const val SCREEN_PADDING = 16
private const val DELIVERY_PREFIX = "Доставка: "
private const val BACK = "Назад"
private const val ORDER = "Оформить"

internal class ReviewView
@Inject constructor() : StrataView<ReviewViewState, NoEvents, ReviewActions>() {

    @Composable
    override fun Content(state: ReviewViewState, actions: ReviewActions) {
        Surface(modifier = Modifier.fillMaxSize()) {
            Column(modifier = Modifier.padding(all = SCREEN_PADDING.dp)) {
                Text(text = DELIVERY_PREFIX + createDeliveryTitle(state.delivery))
                Row {
                    TextButton(onClick = { actions.goBack() }) { Text(text = BACK) }
                    Button(onClick = { actions.order() }) { Text(text = ORDER) }
                }
            }
        }
    }
}
```

`sample/dagger/checkout/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/checkout/review/view/model/ReviewViewState.kt`:

```kotlin
package io.github.nakulov.strata.sample.dagger.checkout.review.view.model

import io.github.nakulov.strata.sample.dagger.order.storage.api.model.DeliveryModel
import io.github.nakulov.strata.screen.view.ViewState

internal data class ReviewViewState(
    val delivery: DeliveryModel,
) : ViewState
```

`sample/dagger/checkout/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/checkout/review/viewmodel/ReviewParams.kt`:

```kotlin
package io.github.nakulov.strata.sample.dagger.checkout.review.viewmodel

import io.github.nakulov.strata.core.FeatureHandle
import io.github.nakulov.strata.sample.dagger.checkout.main.feature.checkout.model.CheckoutAction
import io.github.nakulov.strata.sample.dagger.checkout.main.feature.checkout.model.CheckoutState

// Что шагу нужно от контейнера: сам контейнер и его ViewModel шаг не видит.
internal data class ReviewParams(
    val checkout: FeatureHandle<CheckoutAction, CheckoutState>,
)
```

`sample/dagger/checkout/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/checkout/review/viewmodel/ReviewViewModel.kt`:

```kotlin
package io.github.nakulov.strata.sample.dagger.checkout.review.viewmodel

import io.github.nakulov.strata.core.accept
import io.github.nakulov.strata.sample.dagger.checkout.main.feature.checkout.model.CheckoutAction
import io.github.nakulov.strata.sample.dagger.checkout.review.view.ReviewActions
import io.github.nakulov.strata.sample.dagger.checkout.review.view.model.ReviewViewState
import io.github.nakulov.strata.screen.news.NoEvents
import io.github.nakulov.strata.screen.news.NoNavigationRouter
import io.github.nakulov.strata.screen.viewmodel.StrataViewModel
import io.github.nakulov.strata.screen.viewmodel.viewStateOf
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject

// Своей фичи у шага нет: заказ и переходы — у общей фичи оформления.
internal class ReviewViewModel
@Inject constructor(
    params: ReviewParams,
) : StrataViewModel<ReviewViewState, NoEvents, ReviewActions, NoNavigationRouter>(
    features = emptyList(),
    sharedFeatures = listOf(params.checkout),
    eventClass = NoEvents::class,
),
    ReviewActions {

    override val viewState: StateFlow<ReviewViewState> = viewStateOf(params.checkout) { state ->
        ReviewViewState(delivery = state.delivery)
    }

    override val actions: ReviewActions
        get() = this

    private val checkout = params.checkout

    override fun goBack() {
        checkout.accept(CheckoutAction.ReturnToDelivery)
    }

    override fun order() {
        checkout.accept(CheckoutAction.Order)
    }
}
```

- [x] 3. Запустить `./gradlew :sample:dagger:checkout:desktopTest --tests '*CheckoutScreensSpec*' --tests '*ReviewRouteSpec*'` — `BUILD SUCCESSFUL`

- [x] 4. Проверки языка: запустить `./gradlew :sample:dagger:checkout:check :sample:dagger:app-desktop:check :sample:dagger:app-android:check` — `BUILD SUCCESSFUL`

- [x] 5. Коммит «Проверять заказ перед оформлением» — тест и код вместе

### Приёмка
- [x] Запустить `./gradlew build` — `BUILD SUCCESSFUL`, код выхода 0
- [x] «Назад» с проверки на доставку сохраняет выбор — `CheckoutScreensSpec`
- [x] После убийства процесса открыт второй шаг с тем же выбором — `CheckoutScreensSpec`

## PR 19: Заказ с карточки проходит через оформление
**Объём:** `catalog` — карточка; `app-desktop` — тест магазина; README; ≈ 19 файлов

### Задача 19: карточка открывает оформление и показывает его результат
- Изменить: `README.md:56` — оформление в описании магазина
- Изменить: `sample/dagger/app-desktop/src/test/kotlin/io/github/nakulov/strata/sample/dagger/app/desktop/ShopAppSpec.kt:54` — заказ через оформление
- Изменить: `sample/dagger/app-desktop/src/test/kotlin/io/github/nakulov/strata/sample/dagger/app/desktop/ShopAppSpecData.kt:4` — надписи оформления
- Изменить: `sample/dagger/catalog/build.gradle.kts:16` — `checkout-api` вместо `order-storage-api`
- Изменить: `sample/dagger/catalog/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/catalog/product/feature/product/ProductActor.kt:9` — запрос оформления вместо сохранения заказа
- Изменить: `sample/dagger/catalog/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/catalog/product/feature/product/ProductFeature.kt:24` — новость об открытии оформления
- Изменить: `sample/dagger/catalog/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/catalog/product/feature/product/model/ProductAction.kt:15` — действие «показать, что заказ оформлен»
- Изменить: `sample/dagger/catalog/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/catalog/product/feature/product/model/ProductEffect.kt:14` — эффект запроса оформления
- Изменить: `sample/dagger/catalog/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/catalog/product/router/ProductNavigation.kt:6` — новость об открытии оформления
- Изменить: `sample/dagger/catalog/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/catalog/product/router/ProductRouter.kt:2` — открытие оформления с приёмом результата
- Изменить: `sample/dagger/catalog/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/catalog/product/view/ProductActions.kt:12` — `showOrdered`
- Изменить: `sample/dagger/catalog/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/catalog/product/viewmodel/ProductViewModel.kt:50` — `showOrdered`
- Изменить: `sample/dagger/catalog/src/desktopTest/kotlin/io/github/nakulov/strata/sample/dagger/catalog/CatalogScreensSpec.kt:2` — заказ через экран вместо оформления
- Изменить: `sample/dagger/catalog/src/desktopTest/kotlin/io/github/nakulov/strata/sample/dagger/catalog/CatalogScreensSpecData.kt:3` — надпись тестового оформления
- Изменить: `sample/dagger/catalog/src/desktopTest/kotlin/io/github/nakulov/strata/sample/dagger/catalog/CatalogTestComponent.kt:6` — граф с контрактом оформления
- Создать: `sample/dagger/catalog/src/desktopTest/kotlin/io/github/nakulov/strata/sample/dagger/catalog/CheckoutTestRoute.kt` — маршрут вместо оформления в тестах
- Изменить: `sample/dagger/catalog/src/desktopTest/kotlin/io/github/nakulov/strata/sample/dagger/catalog/product/feature/product/ProductFeatureSpec.kt:14` — запрос оформления и показ результата
- Изменить: `sample/dagger/catalog/src/desktopTest/kotlin/io/github/nakulov/strata/sample/dagger/catalog/product/feature/product/ProductFeatureSpecData.kt:3` — товар без заказа
- Изменить: `sample/dagger/catalog/src/desktopTest/kotlin/io/github/nakulov/strata/sample/dagger/catalog/product/router/ProductRouterSpec.kt:2` — команды и результаты карточки

- [x] 1. Падающий тест: «Заказать» открывает оформление в корневом стеке; результат — «Заказ оформлен»; чужой результат — предупреждение; магазин: заказ с курьером виден в открытых раньше «Заказах»

`sample/dagger/app-desktop/src/test/kotlin/io/github/nakulov/strata/sample/dagger/app/desktop/ShopAppSpec.kt` — правка:

```diff
@@ -51,7 +51,7 @@ class ShopAppSpec : BehaviorSpec({
         }
     }
 
-    given(name = "«Заказы» уже открывали, затем заказаны три чайника") {
+    given(name = "«Заказы» уже открывали, затем оформлены три чайника с курьером") {
         `when` {
             runComposeUiTest {
                 setContent { ShopApp(component) }
@@ -64,6 +64,13 @@ class ShopAppSpec : BehaviorSpec({
                 onNodeWithText(INCREASE_TEXT).performClick()
                 onNodeWithText(INCREASE_TEXT).performClick()
                 onNodeWithText(ORDER_TEXT).performClick()
+                waitForIdle()
+                onNodeWithText(COURIER_TEXT).performClick()
+                onNodeWithText(NEXT_TEXT).performClick()
+                waitForIdle()
+                onNodeWithText(FINISH_TEXT).performClick()
+                waitForIdle()
+                onNodeWithText(ORDERED_TEXT).assertExists()
                 onSection(ORDERS_TITLE).performClick()
                 waitForIdle()
                 then {
```

`sample/dagger/app-desktop/src/test/kotlin/io/github/nakulov/strata/sample/dagger/app/desktop/ShopAppSpecData.kt` — правка:

```diff
@@ -2,9 +2,13 @@ package io.github.nakulov.strata.sample.dagger.app.desktop
 
 const val BACK_TEXT = "Назад"
 const val CATALOG_TITLE = "Каталог"
+const val COURIER_TEXT = "Курьер"
+const val FINISH_TEXT = "Оформить"
 const val INCREASE_TEXT = "+"
 const val KETTLE_TEXT = "Чайник"
+const val NEXT_TEXT = "Дальше"
 const val NO_ORDERS_TEXT = "Заказов пока нет"
 const val ORDER_TEXT = "Заказать"
+const val ORDERED_TEXT = "Заказ оформлен"
 const val ORDERS_TITLE = "Заказы"
-const val THREE_KETTLES_TEXT = "Чайник × 3, самовывоз"
+const val THREE_KETTLES_TEXT = "Чайник × 3, курьер"
```

`sample/dagger/catalog/src/desktopTest/kotlin/io/github/nakulov/strata/sample/dagger/catalog/CatalogScreensSpec.kt` — правка:

```diff
@@ -1,5 +1,7 @@
 package io.github.nakulov.strata.sample.dagger.catalog
 
+import androidx.compose.material3.Text
+import androidx.compose.material3.TextButton
 import androidx.compose.ui.test.ExperimentalTestApi
 import androidx.compose.ui.test.assertIsEnabled
 import androidx.compose.ui.test.assertIsNotEnabled
@@ -8,21 +10,24 @@ import androidx.compose.ui.test.performClick
 import androidx.compose.ui.test.runComposeUiTest
 import io.github.nakulov.kotestkit.then
 import io.github.nakulov.kotestkit.`when`
+import io.github.nakulov.strata.navigation.command.NavigationCommand
+import io.github.nakulov.strata.navigation.host.LocalNavigator
 import io.github.nakulov.strata.navigation.host.StrataNavHost
 import io.github.nakulov.strata.navigation.host.rememberNavigationHolder
 import io.github.nakulov.strata.navigation.log.StrataNavigationLogger
 import io.github.nakulov.strata.navigation.screen.Screens
+import io.github.nakulov.strata.navigation.screen.screen
 import io.github.nakulov.strata.navigation.test.process.TestProcess
 import io.github.nakulov.strata.navigation.test.testNavigationHolder
 import io.github.nakulov.strata.sample.dagger.catalog.main.router.CatalogRoute
-import io.github.nakulov.strata.sample.dagger.order.storage.api.OrderStorage
+import io.github.nakulov.strata.sample.dagger.checkout.api.CheckoutContract
+import io.github.nakulov.strata.sample.dagger.checkout.api.model.CheckoutInput
+import io.github.nakulov.strata.sample.dagger.checkout.api.model.CheckoutResult
 import io.github.nakulov.strata.sample.dagger.products.api.ProductStorage
 import io.kotest.core.spec.IsolationMode
 import io.kotest.core.spec.style.BehaviorSpec
 import io.mockk.every
-import io.mockk.justRun
 import io.mockk.mockk
-import io.mockk.verifySequence
 import kotlinx.coroutines.Dispatchers
 import kotlinx.coroutines.ExperimentalCoroutinesApi
 import kotlinx.coroutines.test.UnconfinedTestDispatcher
@@ -41,15 +46,22 @@ class CatalogScreensSpec : BehaviorSpec({
         every { getProducts() } returns makeProducts()
         every { getProduct(MUG_ID) } returns makeMug()
     }
-    val orders = mockk<OrderStorage> {
-        justRun { addOrder(any()) }
+    val checkout = mockk<CheckoutContract> {
+        every { createRoute(CheckoutInput(productId = MUG_ID, quantity = 1)) } returns CheckoutTestRoute
     }
     val component = DaggerCatalogTestComponent.factory()
-        .create(products, orders)
+        .create(products, checkout)
+    // Вместо оформления — экран, который сразу отдаёт результат.
+    val checkoutScreen = screen<CheckoutTestRoute, CheckoutResult> { _ ->
+        val navigator = LocalNavigator.current
+        TextButton(onClick = { navigator.execute(NavigationCommand.Pop(result = CheckoutResult)) }) {
+            Text(text = FINISH_CHECKOUT_TEXT)
+        }
+    }
     // Мок без заглушек: предупреждение держателя роняет тест.
     val logger = mockk<StrataNavigationLogger>()
     val holder = testNavigationHolder(
-        Screens(component.screens()),
+        Screens(component.screens() + checkoutScreen),
         CatalogRoute,
         logger,
     )
@@ -137,10 +149,11 @@ class CatalogScreensSpec : BehaviorSpec({
                 waitForIdle()
                 onNodeWithText(ORDER_TEXT).performClick()
                 waitForIdle()
+                onNodeWithText(FINISH_CHECKOUT_TEXT).performClick()
+                waitForIdle()
                 then {
                     onNodeWithText(ORDERED_TEXT).assertExists()
                     onNodeWithText(MUG_DESCRIPTION).assertExists()
-                    verifySequence { orders.addOrder(makeMugOrder()) }
                 }
             }
         }
```

`sample/dagger/catalog/src/desktopTest/kotlin/io/github/nakulov/strata/sample/dagger/catalog/CatalogScreensSpecData.kt` — правка:

```diff
@@ -1,7 +1,5 @@
 package io.github.nakulov.strata.sample.dagger.catalog
 
-import io.github.nakulov.strata.sample.dagger.order.storage.api.model.DeliveryModel
-import io.github.nakulov.strata.sample.dagger.order.storage.api.model.OrderModel
 import io.github.nakulov.strata.sample.dagger.products.api.model.ProductModel
 
 const val BACK_TEXT = "Назад"
@@ -9,6 +7,7 @@ const val DECREASE_TEXT = "−"
 const val INCREASE_TEXT = "+"
 const val ORDER_TEXT = "Заказать"
 const val ORDERED_TEXT = "Заказ оформлен"
+const val FINISH_CHECKOUT_TEXT = "Завершить оформление"
 private const val KETTLE_ID = 1L
 const val KETTLE_NAME = "Чайник"
 private const val KETTLE_DESCRIPTION = "Кипятит литр воды"
@@ -35,11 +34,3 @@ fun makeMug(): ProductModel {
         description = MUG_DESCRIPTION,
     )
 }
-
-fun makeMugOrder(): OrderModel {
-    return OrderModel(
-        productName = MUG_NAME,
-        quantity = 1,
-        delivery = DeliveryModel.PICKUP,
-    )
-}
```

`sample/dagger/catalog/src/desktopTest/kotlin/io/github/nakulov/strata/sample/dagger/catalog/CatalogTestComponent.kt` — правка:

```diff
@@ -3,7 +3,7 @@ package io.github.nakulov.strata.sample.dagger.catalog
 import dagger.BindsInstance
 import dagger.Component
 import io.github.nakulov.strata.navigation.screen.ScreenFactory
-import io.github.nakulov.strata.sample.dagger.order.storage.api.OrderStorage
+import io.github.nakulov.strata.sample.dagger.checkout.api.CheckoutContract
 import io.github.nakulov.strata.sample.dagger.products.api.ProductStorage
 
 // Маленький граф экранов модуля: вместо зависимостей приложения — то, что передаст тест.
@@ -19,7 +19,7 @@ internal interface CatalogTestComponent {
             @BindsInstance
             products: ProductStorage,
             @BindsInstance
-            orders: OrderStorage,
+            checkout: CheckoutContract,
         ): CatalogTestComponent
     }
 }
```

`sample/dagger/catalog/src/desktopTest/kotlin/io/github/nakulov/strata/sample/dagger/catalog/CheckoutTestRoute.kt`:

```kotlin
package io.github.nakulov.strata.sample.dagger.catalog

import io.github.nakulov.strata.navigation.ResultRoute
import io.github.nakulov.strata.sample.dagger.checkout.api.model.CheckoutResult
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// Вместо маршрута оформления: сам модуль checkout каталог не видит.
@Serializable
@SerialName("catalog_test_checkout")
internal data object CheckoutTestRoute : ResultRoute<CheckoutResult>
```

`sample/dagger/catalog/src/desktopTest/kotlin/io/github/nakulov/strata/sample/dagger/catalog/product/feature/product/ProductFeatureSpec.kt` — правка:

```diff
@@ -11,7 +11,6 @@ import io.github.nakulov.strata.sample.dagger.catalog.product.feature.product.mo
 import io.github.nakulov.strata.sample.dagger.catalog.product.feature.product.model.ProductState
 import io.github.nakulov.strata.sample.dagger.catalog.product.router.ProductNavigation
 import io.github.nakulov.strata.sample.dagger.catalog.product.view.model.ProductEvent
-import io.github.nakulov.strata.sample.dagger.order.storage.api.OrderStorage
 import io.github.nakulov.strata.sample.dagger.products.api.ProductStorage
 import io.github.nakulov.strata.screen.news.ScreenNews
 import io.kotest.core.spec.IsolationMode
@@ -35,15 +34,7 @@ class ProductFeatureSpec : BehaviorSpec({
     val products = mockk<ProductStorage> {
         every { getProduct(MUG_ID) } returns makeMug()
     }
-    val orders = mockk<OrderStorage> {
-        justRun { addOrder(any()) }
-    }
-    val actor = ProductActor(
-        ProductParams(id = MUG_ID),
-        products,
-        orders,
-    )
-    val feature = ProductFeature(actor)
+    val feature = ProductFeature(ProductActor(ProductParams(id = MUG_ID), products))
 
     withGivens(
         nameFn = { case -> "действия: ${case.arg1}" },
@@ -68,6 +59,11 @@ class ProductFeatureSpec : BehaviorSpec({
             arg2 = emptyList(),
             arg3 = ProductState(quantity = 1),
         ),
+        case(
+            arg1 = listOf(ProductAction.ShowOrdered),
+            arg2 = listOf(ProductEvent.Ordered),
+            arg3 = ProductState(),
+        ),
         case(
             arg1 = listOf(ProductAction.Close),
             arg2 = listOf(ProductNavigation.Closed),
@@ -102,8 +98,9 @@ class ProductFeatureSpec : BehaviorSpec({
                 }
             }
             then {
-                verifySequence { orders.addOrder(makeMugOrder()) }
-                verifySequence { newsConsumer(listOf(ProductEvent.Ordered)) }
+                verifySequence {
+                    newsConsumer(listOf(ProductNavigation.OpenCheckout(productId = MUG_ID, quantity = 2)))
+                }
                 feature.state
                     .value shouldBe ProductState(quantity = 2)
             }
```

`sample/dagger/catalog/src/desktopTest/kotlin/io/github/nakulov/strata/sample/dagger/catalog/product/feature/product/ProductFeatureSpecData.kt` — правка:

```diff
@@ -1,24 +1,13 @@
 package io.github.nakulov.strata.sample.dagger.catalog.product.feature.product
 
-import io.github.nakulov.strata.sample.dagger.order.storage.api.model.DeliveryModel
-import io.github.nakulov.strata.sample.dagger.order.storage.api.model.OrderModel
 import io.github.nakulov.strata.sample.dagger.products.api.model.ProductModel
 
 const val MUG_ID = 2L
-private const val MUG_NAME = "Кружка"
 
 fun makeMug(): ProductModel {
     return ProductModel(
         id = MUG_ID,
-        name = MUG_NAME,
+        name = "Кружка",
         description = "Держит чай тёплым",
     )
 }
-
-fun makeMugOrder(): OrderModel {
-    return OrderModel(
-        productName = MUG_NAME,
-        quantity = 2,
-        delivery = DeliveryModel.PICKUP,
-    )
-}
```

`sample/dagger/catalog/src/desktopTest/kotlin/io/github/nakulov/strata/sample/dagger/catalog/product/router/ProductRouterSpec.kt` — правка:

```diff
@@ -1,26 +1,76 @@
 package io.github.nakulov.strata.sample.dagger.catalog.product.router
 
+import io.github.nakulov.kotestkit.case
 import io.github.nakulov.kotestkit.then
 import io.github.nakulov.kotestkit.`when`
+import io.github.nakulov.kotestkit.withGivens
+import io.github.nakulov.strata.navigation.NavigationResult
 import io.github.nakulov.strata.navigation.command.NavigationCommand
+import io.github.nakulov.strata.navigation.command.TargetStack
 import io.github.nakulov.strata.navigation.test.RecordingNavigator
+import io.github.nakulov.strata.sample.dagger.catalog.CheckoutTestRoute
+import io.github.nakulov.strata.sample.dagger.catalog.product.view.ProductActions
+import io.github.nakulov.strata.sample.dagger.checkout.api.CheckoutContract
+import io.github.nakulov.strata.sample.dagger.checkout.api.model.CheckoutInput
+import io.github.nakulov.strata.sample.dagger.checkout.api.model.CheckoutResult
 import io.github.nakulov.strata.screen.log.StrataScreenLogger
 import io.kotest.core.spec.IsolationMode
 import io.kotest.core.spec.style.BehaviorSpec
 import io.kotest.matchers.shouldBe
+import io.mockk.confirmVerified
+import io.mockk.every
 import io.mockk.mockk
+import io.mockk.verifySequence
 
 class ProductRouterSpec : BehaviorSpec({
     isolationMode = IsolationMode.InstancePerRoot
 
+    val logger = mockk<StrataScreenLogger>(relaxUnitFun = true)
+    val actions = mockk<ProductActions>(relaxUnitFun = true)
+    val checkout = mockk<CheckoutContract> {
+        every { createRoute(CheckoutInput(productId = 2, quantity = 3)) } returns CheckoutTestRoute
+    }
     val navigator = RecordingNavigator()
-    val router = ProductRouter(navigator, mockk<StrataScreenLogger>())
+    val router = ProductRouter(
+        navigator,
+        checkout,
+        logger,
+    )
+
+    withGivens(
+        nameFn = { case -> "новость: ${case.arg1}" },
+        case(
+            arg1 = ProductNavigation.OpenCheckout(productId = 2, quantity = 3),
+            arg2 = NavigationCommand.OnTop(
+                push = NavigationCommand.Push(route = CheckoutTestRoute),
+                stack = TargetStack.Root,
+            ),
+        ),
+        case(arg1 = ProductNavigation.Closed, arg2 = NavigationCommand.Pop()),
+    ) { news, command ->
+        `when` {
+            router.onNavigation(news)
+            then {
+                navigator.commands shouldBe listOf(command)
+            }
+        }
+    }
+
+    given(name = "заказ оформлен") {
+        `when` {
+            router.onResult(CheckoutResult, actions)
+            then {
+                verifySequence { actions.showOrdered() }
+            }
+        }
+    }
 
-    given(name = "карточка закрыта") {
+    given(name = "результат чужого экрана") {
         `when` {
-            router.onNavigation(ProductNavigation.Closed)
+            router.onResult(mockk<NavigationResult>(), actions)
             then {
-                navigator.commands shouldBe listOf(NavigationCommand.Pop())
+                verifySequence { logger.warn(message = any()) }
+                confirmVerified(actions)
             }
         }
     }
```

- [x] 2. Запустить `./gradlew :sample:dagger:app-desktop:test --tests '*ShopAppSpec*'` — падает: `Failed to inject mouse input. Reason: Expected exactly '1' node but could not find any node that satisfies: (Text + InputText + EditableText contains 'Курьер' (ignoreCase: false))` — «Заказать» ещё не открывает оформление, падает 1 случай из 3. Спеки `catalog` в этот прогон не входят: без новых действий они не компилируются

- [x] 3. Минимальный код: `CheckoutContract` вместо `OrderStorage`, `OnTop` в корневой стек, `onResult`

`README.md` — правка:

```diff
@@ -53,7 +53,8 @@ dependencies {
 
 ## Магазин на Dagger
 
-Пример `strata-dagger` — в `sample/dagger`: два раздела с панелью внизу — каталог с карточкой товара и история заказов.
+Пример `strata-dagger` — в `sample/dagger`: каталог с карточкой товара и история заказов — два раздела с панелью
+внизу, оформление заказа по шагам — на всё окно.
 Экраны общие для Android и desktop, у каждого приложения свой `AppComponent`.
 
 - desktop — `./gradlew :sample:dagger:app-desktop:run`
@@ -62,11 +63,14 @@ dependencies {
 На что смотреть:
 
 - контейнер `home` берёт первые экраны разделов у `CatalogContract` и `OrdersContract`: модулей разделов он не видит;
-- карточка пишет заказ в `OrderStorage`, открытая история видит его сразу: модули не знают друг о друге, хранилище им
-  даёт Dagger;
+- карточка открывает оформление через `CheckoutContract` поверх панели разделов и получает `CheckoutResult`;
+- оформление — контейнер `checkout` с двумя шагами: доставка и проверка. Шаги берут у него общую фичу через
+  `createNestedScreenEntry`, поэтому выбор не теряется при возврате на первый шаг;
+- оформление пишет заказ в `OrderStorage`, открытая история видит его сразу: модули не знают друг о друге, хранилище
+  им даёт Dagger;
 - карточка получает номер товара через `ProductParams`;
-- после поворота на месте всё, после убийства процесса — открытые экраны и количество на карточке. Заказы лежат в
-  памяти, поэтому пропадают.
+- после поворота на месте всё, после убийства процесса — открытые экраны, количество на карточке и способ доставки.
+  Заказы лежат в памяти, поэтому пропадают.
 
 ## Sample на опубликованных артефактах
 
```

`sample/dagger/catalog/build.gradle.kts` — правка:

```diff
@@ -13,7 +13,7 @@ kotlin {
             implementation(projects.strataCore)
             implementation(projects.strataNavigation)
             implementation(projects.strataScreen)
-            implementation(projects.sample.dagger.orderStorageApi)
+            implementation(projects.sample.dagger.checkoutApi)
             implementation(projects.sample.dagger.productsApi)
             implementation(libs.compose.foundation)
             implementation(libs.compose.material3)
```

`sample/dagger/catalog/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/catalog/product/feature/product/ProductActor.kt` — правка:

```diff
@@ -6,19 +6,15 @@ import io.github.nakulov.strata.sample.dagger.catalog.product.feature.product.mo
 import io.github.nakulov.strata.sample.dagger.catalog.product.feature.product.model.ProductEffect
 import io.github.nakulov.strata.sample.dagger.catalog.product.feature.product.model.ProductParams
 import io.github.nakulov.strata.sample.dagger.catalog.product.feature.product.model.ProductState
-import io.github.nakulov.strata.sample.dagger.order.storage.api.OrderStorage
-import io.github.nakulov.strata.sample.dagger.order.storage.api.model.DeliveryModel
-import io.github.nakulov.strata.sample.dagger.order.storage.api.model.OrderModel
 import io.github.nakulov.strata.sample.dagger.products.api.ProductStorage
 import kotlinx.coroutines.flow.flowOf
 import javax.inject.Inject
 
-// Dagger собирает части из двух мест: params — данные этого экрана, хранилища — зависимости приложения.
+// Dagger собирает части из двух мест: params — данные этого экрана, хранилище — зависимость приложения.
 internal class ProductActor
 @Inject constructor(
     private val params: ProductParams,
     private val products: ProductStorage,
-    private val orders: OrderStorage,
 ) : Actor<ProductAction, ProductState, ProductEffect>() {
 
     init {
@@ -33,23 +29,13 @@ internal class ProductActor
             flowOf(ProductEffect.Decreased)
         }
         on<ProductAction.Order>(Strategy.Sequential, errorFunction = { _ -> null }) { _, state ->
-            addOrder(state.quantity)
+            flowOf(ProductEffect.CheckoutRequested(productId = params.id, quantity = state.quantity))
+        }
+        on<ProductAction.ShowOrdered>(Strategy.Sequential, errorFunction = { _ -> null }) { _, _ ->
             flowOf(ProductEffect.Ordered)
         }
         on<ProductAction.Close>(Strategy.Sequential, errorFunction = { _ -> null }) { _, _ ->
             flowOf(ProductEffect.Closed)
         }
     }
-
-    private fun addOrder(quantity: Int) {
-        val product = products.getProduct(params.id)
-        // Выбора доставки на карточке нет: заказ с неё забирают сами.
-        orders.addOrder(
-            OrderModel(
-                productName = product.name,
-                quantity = quantity,
-                delivery = DeliveryModel.PICKUP,
-            ),
-        )
-    }
 }
```

`sample/dagger/catalog/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/catalog/product/feature/product/ProductFeature.kt` — правка:

```diff
@@ -22,11 +22,15 @@ internal class ProductFeature
             is ProductEffect.Loaded -> state.copy(product = effect.product)
             is ProductEffect.Increased -> state.copy(quantity = state.quantity + 1)
             is ProductEffect.Decreased -> createDecreasedState(state)
+            is ProductEffect.CheckoutRequested -> state
             is ProductEffect.Ordered -> state
             is ProductEffect.Closed -> state
         }
     },
     preProcessor = createReactions {
+        on<ProductEffect.CheckoutRequested> { effect, _ ->
+            out(ProductNavigation.OpenCheckout(productId = effect.productId, quantity = effect.quantity))
+        }
         on<ProductEffect.Closed> { _, _ -> out(ProductNavigation.Closed) }
     },
     postProcessor = createReactions {
```

`sample/dagger/catalog/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/catalog/product/feature/product/model/ProductAction.kt` — правка:

```diff
@@ -13,5 +13,7 @@ internal sealed interface ProductAction : Action {
 
     data object Order : ProductAction, Wish
 
+    data object ShowOrdered : ProductAction, Wish
+
     data object Close : ProductAction, Wish
 }
```

`sample/dagger/catalog/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/catalog/product/feature/product/model/ProductEffect.kt` — правка:

```diff
@@ -12,6 +12,11 @@ internal sealed interface ProductEffect {
 
     data object Decreased : ProductEffect
 
+    data class CheckoutRequested(
+        val productId: Long,
+        val quantity: Int,
+    ) : ProductEffect
+
     data object Ordered : ProductEffect
 
     data object Closed : ProductEffect
```

`sample/dagger/catalog/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/catalog/product/router/ProductNavigation.kt` — правка:

```diff
@@ -4,5 +4,10 @@ import io.github.nakulov.strata.screen.news.NavigationNews
 
 internal sealed interface ProductNavigation : NavigationNews {
 
+    data class OpenCheckout(
+        val productId: Long,
+        val quantity: Int,
+    ) : ProductNavigation
+
     data object Closed : ProductNavigation
 }
```

`sample/dagger/catalog/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/catalog/product/router/ProductRouter.kt` — правка:

```diff
@@ -1,21 +1,44 @@
 package io.github.nakulov.strata.sample.dagger.catalog.product.router
 
+import io.github.nakulov.strata.navigation.NavigationResult
 import io.github.nakulov.strata.navigation.command.NavigationCommand
+import io.github.nakulov.strata.navigation.command.TargetStack
 import io.github.nakulov.strata.navigation.holder.Navigator
 import io.github.nakulov.strata.sample.dagger.catalog.product.view.ProductActions
+import io.github.nakulov.strata.sample.dagger.checkout.api.CheckoutContract
+import io.github.nakulov.strata.sample.dagger.checkout.api.model.CheckoutInput
+import io.github.nakulov.strata.sample.dagger.checkout.api.model.CheckoutResult
 import io.github.nakulov.strata.screen.log.StrataScreenLogger
 import io.github.nakulov.strata.screen.news.Router
 import javax.inject.Inject
 
+// Оформление занимает всё окно, поэтому открывается в корневом стеке. OnTop — чтобы результат пришёл карточке: Push из
+// корневого стека отдал бы его контейнеру разделов.
 internal class ProductRouter
 @Inject constructor(
     private val navigator: Navigator,
+    private val checkout: CheckoutContract,
     logger: StrataScreenLogger,
 ) : Router<ProductNavigation, ProductActions>(navigationClass = ProductNavigation::class, logger) {
 
     override fun onNavigation(news: ProductNavigation) {
         when (news) {
+            is ProductNavigation.OpenCheckout -> openCheckout(news)
             is ProductNavigation.Closed -> navigator.execute(NavigationCommand.Pop())
         }
     }
+
+    override fun onResult(result: NavigationResult, actions: ProductActions) {
+        if (result is CheckoutResult) {
+            actions.showOrdered()
+        } else {
+            super.onResult(result, actions)
+        }
+    }
+
+    private fun openCheckout(news: ProductNavigation.OpenCheckout) {
+        val input = CheckoutInput(productId = news.productId, quantity = news.quantity)
+        val push = NavigationCommand.Push(route = checkout.createRoute(input))
+        navigator.execute(NavigationCommand.OnTop(push = push, stack = TargetStack.Root))
+    }
 }
```

`sample/dagger/catalog/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/catalog/product/view/ProductActions.kt` — правка:

```diff
@@ -10,5 +10,7 @@ internal interface ProductActions : ViewActions {
 
     fun order()
 
+    fun showOrdered()
+
     fun close()
 }
```

`sample/dagger/catalog/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/catalog/product/viewmodel/ProductViewModel.kt` — правка:

```diff
@@ -48,6 +48,10 @@ internal class ProductViewModel
         feature.accept(ProductAction.Order)
     }
 
+    override fun showOrdered() {
+        feature.accept(ProductAction.ShowOrdered)
+    }
+
     override fun close() {
         feature.accept(ProductAction.Close)
     }
```

- [x] 4. Запустить `./gradlew :sample:dagger:catalog:desktopTest :sample:dagger:app-desktop:test` — `BUILD SUCCESSFUL`

- [x] 5. Проверки языка: запустить `./gradlew :sample:dagger:catalog:check :sample:dagger:app-desktop:check` — `BUILD SUCCESSFUL`

- [x] 6. Коммит «Оформлять заказ с карточки товара» — тест и код вместе

### Приёмка
- [x] Запустить `./gradlew build` — `BUILD SUCCESSFUL`, код выхода 0
- [x] Запустить `./gradlew publishToMavenLocal` — `BUILD SUCCESSFUL`
- [x] Запустить `./gradlew :sample:dagger:app-desktop:check -Pstrata.useArtifacts` — `BUILD SUCCESSFUL`, магазин собран на опубликованных артефактах
- [x] Критерий цели: контейнер и экран с данными контейнера объявляются одним объявлением, без своего класса — `HomeScreens.kt`, `CheckoutScreens.kt`
- [x] Критерий цели: `./gradlew build` проходит
- [x] Критерий цели: на Android и desktop работают два стека и оформление — `ShopAppSpec`, ручная проверка из «После завершения» — ✋ вручную: Android не автоматизируется, проверяет человек
- [x] Документация: README «Магазин на Dagger» рассказывает об оформлении, README `strata-dagger` — о контейнере

## Открыто
- Нет

## После завершения
Настройки эмулятора без вопроса пользователю не менять. Приложение — `./gradlew :sample:dagger:app-android:installDebug`, «Strata Dagger».
- Ручная проверка, поворот: карточка → «Заказать» → «Курьер» → «Дальше» → повернуть экран. Ожидание: открыт шаг «Проверка», доставка — «Курьер»
- Ручная проверка, убийство процесса: на том же шаге свернуть приложение, завершить процесс, вернуться из списка недавних. Ожидание: открыт шаг «Проверка», доставка — «Курьер»
- Ручная проверка, жест «назад»: с «Проверки» жест возвращает на «Доставку» с сохранённым выбором, с «Доставки» — закрывает оформление, карточка на месте, «Заказ оформлен» не показан
- Ручная проверка, разделы: открыть карточку, перейти в «Заказы» и обратно в «Каталог». Ожидание: карточка осталась открытой
