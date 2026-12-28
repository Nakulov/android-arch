# Activity целиком собирает Dagger

**Цель:** `@ActivityEntry` на Activity — и её ViewModel, Router, View и экраны стека создаёт Dagger, без ручной сборки.
**Архитектура:** граф вложен: приложение → стек → Activity → Router и View. Компонент Activity лежит в её хранилище ViewModel и переживает поворот, Router и View создаются заново на каждый `onCreate`. Фабрики всех Activity отдаёт компонент приложения, `Application` держит их через `InjectedApplication`.
**Стек:** Kotlin 2.5.0 (Multiplatform: Android и desktop), Dagger 2.61, KSP 2.3.16, KotlinPoet 2.5.0, Compose Multiplatform, AGP 9.5.3, Kotest + KotestKit, MockK, Kover, detekt.

---

## Ограничения
- Не трогать: `strata-core`, `strata-screen` — задача их не касается. Понадобится правка — остановиться и спросить.
- Из ядра меняется только `strata-navigation` — исключение из решения эпика #10 «существующие файлы ядра не меняются»: «да» пользователя, журнал груминга, 2026-12-28.
- Настройки эмулятора при ручной проверке не менять без вопроса.
- Старые версии KSP и Kotlin не поддерживать и не проверять.
- R8 и поиск фабрики по классу Activity — #278. Своя зависимость Activity через `@Inject` — #388.
- Отступление: `STRATA-SCREEN-4` — `PaymentRoute` и его объявление лежат в `payment`, а не в `router/` экрана, который его открывает: модуль сам открывает свою Activity через интерфейс из `payment-api` — согласовано: журнал груминга, 2026-12-28

## Обзор
- Что реализуется: `@ActivityEntry` и `InjectedActivity` в `strata-dagger`, их обработка в `strata-dagger-ksp`, маршрут в другую Activity (`createActivityRouteEntry`), закрытие чужой Activity без результата в `strata-navigation`. Магазин на Dagger переходит на них: `LaunchActivity`, новая `PaymentActivity`, кнопка «Оплатить» в «Заказах».
- Какую проблему решает, что даёт: ViewModel, Router, View и экраны стека в каждой Activity больше не создаются руками. Общий объект стека после поворота прежний.
- Как встраивается: как `@ScreenEntry` у экранов — объявление читает процессор, указатель на него находит приложение с `@StrataApp`.
- Критерии цели:
  - в `LaunchActivity` нет ручной сборки частей: только `@ActivityEntry` и `startRoute`;
  - общий объект стека после поворота прежний;
  - оплата из `PaymentActivity` видна в «Заказах»;
  - `./gradlew build` и магазин с `-Pstrata.useArtifacts` собираются.

## Контекст
- Задействованные файлы:
  - `strata-screen/src/androidMain/kotlin/io/github/nakulov/strata/screen/host/StrataActivity.kt` — база Activity: `createViewModel`, `createRouter`, `createView`, `screens`, `startRoute`; их закрывает `InjectedActivity`
  - `strata-dagger/src/commonMain/kotlin/io/github/nakulov/strata/dagger/stack/StackFactory.kt` — `getOrCreate(owner)`: стек в хранилище ViewModel владельца
  - `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/ScreenEntryProcessor.kt` — вход процессора
  - `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/code/AppFile.kt` — созданный `StrataAppModule`
  - `strata-navigation/src/androidMain/kotlin/io/github/nakulov/strata/navigation/screen/ActivityBuilder.kt` — `activity<R, O>(contract)`
  - `sample/dagger/` — магазин на Dagger
- Паттерны: объявление → модель → созданный файл + указатель в пакете `io.github.nakulov.strata.dagger.index`; фича магазина — `Actor` + `Feature` с `createReactions` (образец `sample/dagger/payment/.../main`).
- Зависимости: #274, #276, #325 — слиты. После этой задачи — #278, #388.

## Структура файлов
Карта пакетов `strata-dagger` (`androidMain`, `io.github.nakulov.strata.dagger`):
- `activity` — сборка Activity
- `entry` — объявления экранов и маршрутов в другую Activity
- `index` — указатели для приложения
- Источник структуры: `COM-PKG` — в документации проекта структуры нет

Карта пакетов `strata-dagger-ksp` (`io.github.nakulov.strata.dagger.ksp`):
- `activity` — чтение и код `@ActivityEntry`
- `injected` — классы с `@Inject`, которые должен кто-то использовать
- Источник структуры: `COM-PKG` — в документации проекта структуры нет

Карта пакетов `sample/dagger/payment-api` (`io.github.nakulov.strata.sample.dagger.payment.api`):
- корень — вход в оплату для других модулей
- Источник структуры: `COM-PKG` — в документации проекта структуры нет

Карта пакетов `sample/dagger/payment` (`io.github.nakulov.strata.sample.dagger.payment.activity`):
- корень — сама `PaymentActivity`
- `feature/payment` — фича Activity с её моделями
- `router` — переходы Activity и формат её `Intent`
- `view` — панель Activity
- `viewmodel` — ViewModel Activity
- Источник структуры: `COM-PKG` — в документации проекта структуры нет

Файлы — по блокам PR; номера строк — в задачах. Папка названа в начале строки, пути после двоеточия — от неё.

PR 1, закрытие чужой Activity без результата:
- Создать в `strata-navigation/src/androidMain/kotlin/io/github/nakulov/strata/navigation/screen/`: `PlainActivityScreenFactory.kt` — запуск Activity без результата
- Изменить в `strata-navigation/src/androidMain/kotlin/io/github/nakulov/strata/navigation/screen/`: `ActivityBuilder.kt` — вход: `activity<R>(intentFunction)`
- Изменить в `strata-navigation/src/commonMain/kotlin/io/github/nakulov/strata/navigation/`: `command/CommandReducer.kt`, `command/PopReducer.kt`, `holder/NavigationHolder.kt`, `screen/LocalEntryCloseConsumer.kt` — запись снимается и без результата
- Изменить в `strata-navigation/`: `README.md`, `build.gradle.kts`, `api/android/strata-navigation.api`
- Изменить в `strata-navigation/src/commonTest/kotlin/io/github/nakulov/strata/navigation/`: `command/CommandReducerSpecData.kt`, `command/PopReducerSpec.kt`, `host/HostEntryFactorySpec.kt`

PR 2, маршрут в другую Activity:
- Создать в `strata-dagger/src/androidMain/kotlin/io/github/nakulov/strata/dagger/entry/`: `ActivityRouteDeclaration.kt`, `ResultActivityRouteDeclaration.kt` — объявления; `CreateActivityRouteEntry.kt` — вход: `createActivityRouteEntry`
- Создать в `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/`: `entry/ActivityAnswer.kt`, `entry/ActivityRouteModel.kt`, `entry/ActivityRouteReader.kt` — чтение; `entry/FindPlaceMessages.kt` — ошибки места объявления; `code/ActivityRouteFile.kt` — созданный код
- Изменить в `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/`: `ScreenEntryProcessor.kt`, `entry/EntryReading.kt`, `entry/ScreenEntryReader.kt`, `code/StrataNames.kt`
- Создать: `build-logic/convention/src/main/kotlin/io/github/nakulov/strata/buildlogic/android/ExtractAarClasses.kt` — классы Android для тестов процессора
- Изменить: `strata-dagger/build.gradle.kts`, `strata-dagger-ksp/build.gradle.kts`, `strata-dagger/api/android/strata-dagger.api`
- Создать: `strata-dagger/src/androidHostTest/kotlin/io/github/nakulov/strata/dagger/entry/CreateActivityRouteEntrySpec.kt`
- Создать в `strata-dagger-ksp/src/test/kotlin/io/github/nakulov/strata/dagger/ksp/entry/`: `ActivityRouteReaderSpec.kt`, `ActivityRouteReaderSpecData.kt`
- Изменить: `strata-dagger-ksp/src/test/kotlin/io/github/nakulov/strata/dagger/ksp/fixture/CompileEntry.kt`

PR 3, указатели на классы с `@Inject`:
- Создать: `strata-dagger/src/commonMain/kotlin/io/github/nakulov/strata/dagger/index/InjectedIndex.kt` — указатель
- Изменить: `strata-dagger/src/commonMain/kotlin/io/github/nakulov/strata/dagger/index/ModuleIndex.kt` — `uses`
- Создать в `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/injected/`: `InjectedClass.kt` — запись о классе; `OwnInjectedClasses.kt` — классы модуля
- Изменить в `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/`: `ScreenEntryProcessor.kt`, `code/IndexFile.kt`, `code/StrataNames.kt`, `entry/ScreenContent.kt`
- Изменить: `build-logic/convention/src/main/kotlin/strata.generated.gradle.kts`, `strata-dagger/api/android/strata-dagger.api`, `strata-dagger/api/desktop/strata-dagger.api`
- Создать в `strata-dagger-ksp/src/test/kotlin/io/github/nakulov/strata/dagger/ksp/injected/`: `OwnInjectedClassesSpec.kt`, `OwnInjectedClassesSpecData.kt`
- Изменить: `strata-dagger-ksp/src/test/kotlin/io/github/nakulov/strata/dagger/ksp/ScreenEntryProcessorSpecData.kt`

PR 4, предупреждение о неиспользуемых классах:
- Создать: `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/injected/FindUnusedMessages.kt` — тексты предупреждений
- Изменить в `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/`: `ScreenEntryProcessor.kt`, `app/AppGenerator.kt`, `entry/EntryReading.kt`, `entry/ScreenEntryReader.kt`, `index/IndexReader.kt`, `index/IndexedModules.kt`, `injected/OwnInjectedClasses.kt`
- Удалить в `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/`: `code/ClassesFile.kt`, `forgotten/ForgottenClasses.kt`, `forgotten/ForgottenScreens.kt`, `forgotten/ForgottenViewModels.kt`, `injected/InjectedClasses.kt`
- Создать в `strata-dagger-ksp/src/test/kotlin/io/github/nakulov/strata/dagger/ksp/injected/`: `FindUnusedMessagesSpec.kt`, `FindUnusedMessagesSpecData.kt`
- Изменить: `strata-dagger-ksp/src/test/kotlin/io/github/nakulov/strata/dagger/ksp/fixture/CompileEntry.kt`
- Удалить в `strata-dagger-ksp/src/test/kotlin/io/github/nakulov/strata/dagger/ksp/forgotten/`: `ForgottenScreensSpec.kt`, `ForgottenScreensSpecData.kt`, `ForgottenViewModelsSpec.kt`, `ForgottenViewModelsSpecData.kt`
- Изменить в `strata-dagger-gradle-test/src/test/kotlin/io/github/nakulov/strata/dagger/gradle/test/`: `UserProject.kt`, `UserProjectSpec.kt`, `UserProjectSpecData.kt`

PR 5, компонент стека:
- Создать: `strata-dagger/src/commonMain/kotlin/io/github/nakulov/strata/dagger/stack/StackComponent.kt` — вход: `screens(): Set<ScreenFactory<*>>`
- Изменить в `strata-dagger/src/commonMain/kotlin/io/github/nakulov/strata/dagger/stack/`: `StackFactory.kt`, `StrataStack.kt`
- Изменить в `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/code/`: `AppFile.kt`, `StrataNames.kt`
- Изменить: `strata-dagger/api/android/strata-dagger.api`, `strata-dagger/api/desktop/strata-dagger.api`
- Изменить: `strata-dagger/src/desktopTest/kotlin/io/github/nakulov/strata/dagger/stack/StackFactorySpecData.kt`
- Изменить в `strata-dagger-ksp/src/test/kotlin/io/github/nakulov/strata/dagger/ksp/app/`: `AppGeneratorSpecData.kt`, `CreateAppStacksSpecData.kt`

PR 6, сборка Activity во время работы:
- Создать в `strata-dagger/src/androidMain/kotlin/io/github/nakulov/strata/dagger/activity/`: `ActivityEntry.kt` — аннотация; `InjectedActivity.kt` — базовый класс; `InjectedApplication.kt` — вход: `activityFactories`; `ActivityFactories.kt` — фабрики всех Activity; `GetActivityFactories.kt` — поиск графа; `RetainedActivity.kt` — что переживает поворот; `ActivityComponent.kt`, `ActivityComponentFactory.kt`, `ActivityRouterFactory.kt`, `ActivityStackComponent.kt`, `ActivityViewFactory.kt` — типы для созданного кода
- Изменить: `strata-dagger/build.gradle.kts`, `strata-dagger/api/android/strata-dagger.api`
- Создать в `strata-dagger/src/androidHostTest/kotlin/io/github/nakulov/strata/dagger/activity/`: `ActivityFactoriesSpec.kt`, `ActivityFactoriesSpecData.kt`, `GetActivityFactoriesSpec.kt`, `RetainedActivitySpec.kt`

PR 7, граф Activity:
- Создать: `strata-dagger/src/androidMain/kotlin/io/github/nakulov/strata/dagger/index/ActivityIndex.kt` — указатель
- Создать в `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/activity/`: `ActivityEntries.kt` — проходы процессора; `ActivityEntryModel.kt` — прочитанное; `ActivityEntryReader.kt` — чтение; `ActivityFile.kt` — созданный код; `ActivityNames.kt` — имена
- Изменить в `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/`: `ScreenEntryProcessor.kt`, `code/IndexFile.kt`, `code/StrataNames.kt`, `symbol/StrataTypes.kt`
- Изменить: `strata-dagger/api/android/strata-dagger.api`
- Создать в `strata-dagger-ksp/src/test/kotlin/io/github/nakulov/strata/dagger/ksp/activity/`: `ActivityEntriesSpec.kt`, `ActivityEntriesSpecData.kt`

PR 8, Activity в графе приложения:
- Создать в `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/`: `code/ActivityFactoriesCode.kt` — функция модуля; `index/IndexedActivity.kt` — Activity из указателя
- Изменить в `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/`: `ScreenEntryProcessor.kt`, `activity/ActivityEntries.kt`, `app/AppGenerator.kt`, `app/CreateAppStacks.kt`, `code/AppFile.kt`, `code/AppStack.kt`, `code/StrataNames.kt`, `index/IndexReader.kt`, `index/IndexedModules.kt`, `symbol/StrataTypes.kt`
- Создать в `strata-dagger-ksp/src/test/kotlin/io/github/nakulov/strata/dagger/ksp/code/`: `ActivityFactoriesCodeSpec.kt`, `ActivityFactoriesCodeSpecData.kt`
- Изменить: `strata-dagger-ksp/src/test/kotlin/io/github/nakulov/strata/dagger/ksp/fixture/CompileEntry.kt`

PR 9, ошибки объявления Activity:
- Создать в `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/`: `activity/ActivityParts.kt`, `activity/ActivityReading.kt` — итог чтения; `activity/FindActivityMessages.kt` — тексты; `entry/FindPrivateStackMessage.kt` — ошибка, общая с экраном; `symbol/FindChildClasses.kt` — наследники класса
- Изменить в `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/`: `ScreenEntryProcessor.kt`, `activity/ActivityEntries.kt`, `activity/ActivityEntryReader.kt`, `app/AppGenerator.kt`, `entry/FindPlaceMessages.kt`, `injected/InjectedClassFinder.kt`
- Изменить: `strata-dagger/README.md`, `strata-dagger/src/commonMain/kotlin/io/github/nakulov/strata/dagger/entry/ScreenEntry.kt` — документация
- Создать в `strata-dagger-ksp/src/test/kotlin/io/github/nakulov/strata/dagger/ksp/activity/`: `FindActivityMessagesSpec.kt`, `FindActivityMessagesSpecData.kt`

PR 10, `LaunchActivity`:
- Изменить в `sample/dagger/app-android/src/main/kotlin/io/github/nakulov/strata/sample/dagger/app/android/`: `AppComponent.kt`, `LaunchActivity.kt`, `ShopApplication.kt`
- Изменить: `sample/dagger/launch/build.gradle.kts`
- Изменить в `sample/dagger/launch/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/launch/main/`: `feature/launch/LaunchFeature.kt`, `view/LaunchView.kt`, `viewmodel/LaunchViewModel.kt`
- Создать в `strata-dagger-gradle-test/project/`: `app-android/src/main/kotlin/user/app/LaunchActivity.kt`, `home/src/androidMain/kotlin/user/home/launch/viewmodel/LaunchViewModel.kt` — Activity и ViewModel в разных модулях
- Изменить в `strata-dagger-gradle-test/project/`: `app-android/src/main/AndroidManifest.xml`, `home/src/commonMain/kotlin/user/home/main/router/HomeRoute.kt`
- Изменить в `strata-dagger-gradle-test/src/test/kotlin/io/github/nakulov/strata/dagger/gradle/test/`: `UserProjectSpec.kt`, `UserProjectSpecData.kt`

PR 11, первый экран кассы:
- Создать: `sample/dagger/payment/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/payment/CreatePaymentStartRoute.kt` — вход: `createPaymentStartRoute(orderId): Route`
- Изменить в `sample/dagger/payment/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/payment/`: `ConfirmEntry.kt`, `confirm/feature/confirm/model/ConfirmParams.kt`, `confirm/router/ConfirmRoute.kt`, `confirm/view/ConfirmView.kt`, `confirm/view/model/ConfirmViewState.kt`, `confirm/viewmodel/ConfirmViewModel.kt`, `main/router/UnpaidRouter.kt`
- Создать: `sample/dagger/payment/src/desktopTest/kotlin/io/github/nakulov/strata/sample/dagger/payment/CreatePaymentStartRouteSpec.kt`
- Изменить в `sample/dagger/payment/src/desktopTest/kotlin/io/github/nakulov/strata/sample/dagger/payment/`: `ConfirmEntrySpec.kt`, `confirm/feature/confirm/ConfirmFeatureSpec.kt`, `confirm/router/ConfirmRouteSpec.kt`, `main/router/UnpaidRouterSpec.kt`
- Изменить: `sample/dagger/payment/src/desktopTest/resources/payment/confirm_route.json`

PR 12, что видит код Android:
- Создать в `strata-dagger-gradle/src/main/kotlin/io/github/nakulov/strata/dagger/gradle/classpath/`: `OwnClasses.kt` — отбор своих классов; `ShowOwnInternals.kt` — `internal` своего модуля; `ShowTopLevelFunctions.kt` — функции верхнего уровня
- Изменить в `strata-dagger-gradle/src/main/kotlin/io/github/nakulov/strata/dagger/gradle/`: `StrataDaggerAppPlugin.kt`, `StrataDaggerPlugin.kt`, `module/AndroidModule.kt`, `module/CreateModuleCompilation.kt`, `module/ModuleCompilation.kt`
- Создать: `strata-dagger-gradle/src/test/kotlin/io/github/nakulov/strata/dagger/gradle/classpath/OwnClassesSpec.kt`
- Создать в `strata-dagger-gradle-test/project/`: `app-android/src/main/kotlin/user/app/CreateStartRoute.kt`, `app-android/src/test/kotlin/user/app/AppInternalsSpec.kt`, `home/src/androidHostTest/kotlin/user/home/HomeInternalsSpec.kt`, `home/src/androidHostTest/kotlin/user/home/HomeLibrariesSpec.kt`
- Изменить в `strata-dagger-gradle-test/project/`: `app-android/build.gradle.kts`, `app-android/src/main/kotlin/user/app/AppComponent.kt`, `app-android/src/main/kotlin/user/app/LaunchActivity.kt`, `home/build.gradle.kts`
- Изменить в `strata-dagger-gradle-test/src/test/kotlin/io/github/nakulov/strata/dagger/gradle/test/`: `UserProjectSpec.kt`, `UserProjectSpecData.kt`

PR 13, `PaymentActivity`:
- Создать в `sample/dagger/payment/src/androidMain/kotlin/io/github/nakulov/strata/sample/dagger/payment/activity/`: `PaymentActivity.kt`, `feature/payment/PaymentActor.kt`, `feature/payment/PaymentFeature.kt`, `feature/payment/model/PaymentAction.kt`, `feature/payment/model/PaymentParams.kt`, `router/PaymentIntentFormat.kt`, `router/PaymentNavigation.kt`, `router/PaymentRouter.kt`, `viewmodel/PaymentViewModel.kt`
- Создать в `sample/dagger/payment/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/payment/activity/view/`: `PaymentActions.kt`, `PaymentView.kt`, `model/PaymentViewState.kt`
- Создать: `sample/dagger/payment/src/androidMain/AndroidManifest.xml`
- Изменить: `sample/dagger/payment/build.gradle.kts`
- Создать в `sample/dagger/payment/src/androidHostTest/kotlin/io/github/nakulov/strata/sample/dagger/payment/activity/`: `router/PaymentIntentFormatSpec.kt`, `viewmodel/PaymentViewModelSpec.kt`
- Создать в `sample/dagger/payment/src/desktopTest/kotlin/io/github/nakulov/strata/sample/dagger/payment/activity/view/`: `PaymentViewSpec.kt`, `PaymentViewSpecData.kt`

PR 14, оплата на Android:
- Создать: `sample/dagger/payment-api/build.gradle.kts`, `sample/dagger/payment-api/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/payment/api/PaymentOpener.kt` — вход: `open(navigator, orderId)`
- Создать в `sample/dagger/payment/src/androidMain/kotlin/io/github/nakulov/strata/sample/dagger/payment/`: `ActivityPaymentModule.kt`, `PaymentRouteEntry.kt`, `activity/router/ActivityPaymentOpener.kt`, `activity/router/PaymentRoute.kt`
- Изменить: `settings.gradle.kts`, `sample/dagger/payment/build.gradle.kts`, `sample/dagger/app-android/build.gradle.kts`, `sample/dagger/app-android/src/main/kotlin/io/github/nakulov/strata/sample/dagger/app/android/AppComponent.kt`
- Создать в `sample/dagger/payment/src/androidHostTest/kotlin/io/github/nakulov/strata/sample/dagger/payment/`: `ActivityPaymentModuleSpec.kt`, `PaymentRouteEntrySpec.kt`, `activity/router/PaymentRouteSpec.kt`, `activity/router/PaymentRouteSpecData.kt`
- Создать: `sample/dagger/payment/src/androidHostTest/resources/payment/payment_route.json`

PR 15, оплата на desktop:
- Создать в `sample/dagger/app-desktop/src/main/kotlin/io/github/nakulov/strata/sample/dagger/app/desktop/window/`: `WindowContent.kt`, `WindowPaymentModule.kt`, `WindowPaymentOpener.kt`
- Изменить в `sample/dagger/app-desktop/src/main/kotlin/io/github/nakulov/strata/sample/dagger/app/desktop/`: `AppComponent.kt`, `Main.kt`, `PaymentApp.kt`, `window/OpenWindows.kt`
- Удалить: `sample/dagger/app-desktop/src/main/kotlin/io/github/nakulov/strata/sample/dagger/app/desktop/window/WindowKind.kt`
- Изменить: `sample/dagger/app-desktop/build.gradle.kts`
- Создать: `sample/dagger/app-desktop/src/test/kotlin/io/github/nakulov/strata/sample/dagger/app/desktop/window/WindowPaymentOpenerSpec.kt`
- Изменить в `sample/dagger/app-desktop/src/test/kotlin/io/github/nakulov/strata/sample/dagger/app/desktop/`: `PaymentAppSpec.kt`, `window/OpenWindowsSpec.kt`, `window/OpenWindowsSpecData.kt`

PR 16, кнопка «Оплатить»:
- Создать в `sample/dagger/orders/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/orders/main/`: `router/OrdersNavigation.kt`, `router/OrdersRouter.kt`, `view/OrdersActions.kt`
- Изменить в `sample/dagger/orders/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/orders/main/`: `feature/orders/OrdersActor.kt`, `feature/orders/OrdersFeature.kt`, `feature/orders/model/OrdersAction.kt`, `feature/orders/model/OrdersEffect.kt`, `view/OrdersView.kt`, `viewmodel/OrdersViewModel.kt`
- Изменить: `sample/dagger/orders/build.gradle.kts`, `README.md`
- Создать: `sample/dagger/orders/src/desktopTest/kotlin/io/github/nakulov/strata/sample/dagger/orders/main/router/OrdersRouterSpec.kt`
- Изменить в `sample/dagger/orders/src/desktopTest/kotlin/io/github/nakulov/strata/sample/dagger/orders/`: `OrdersScreensSpec.kt`, `OrdersScreensSpecData.kt`, `OrdersTestComponent.kt`, `main/feature/orders/OrdersFeatureSpec.kt`
- Изменить в `sample/dagger/app-desktop/src/test/kotlin/io/github/nakulov/strata/sample/dagger/app/desktop/`: `PaymentAppSpec.kt`, `PaymentAppSpecData.kt`

## Прогресс
- `[x]` — сразу после завершения; ➕ — новая задача (только с согласия пользователя); ⚠️ — проблема или блокер.
- Отклонение от объёма — обнови план. Всё — не молча: сообщай пользователю.
- План синхронен с фактической работой.

## Обзор решения
- Подходы: из груминга — «Activity целиком собирает Dagger».
- Подход и архитектура: `@ActivityEntry` на наследнике `InjectedActivity` → процессор создаёт модуль Activity и указатель на него → приложение с `@StrataApp` собирает фабрики всех Activity в `ActivityFactories` → `Application` отдаёт их через `InjectedApplication`.
- Решения:
  - View — шестым типом базы, а не в аннотации: чужую View не пропускает компилятор.
  - Компонент Activity лежит в её хранилище ViewModel: поворот его не пересоздаёт, общий объект стека прежний.
  - У Router и View по своему компоненту Dagger, новому на каждый `onCreate`: `ActivityCloser` видит только Router, `StackSlot` — только View. У ViewModel они удержали бы старую Activity.
  - О неиспользуемой ViewModel предупреждает приложение, а не модуль: Activity и её ViewModel могут лежать в разных модулях. Меняет решение #325.
  - Маршрут в другую Activity без результата не требует ни контракта, ни `ResultRoute`.
  - Чем открыть оплату, решает приложение через `PaymentOpener`: `OrdersRouter` один на обе платформы.
- Изменено при плане:
  - `createActivityRouteEntry` лежит в пакете `entry`, а не `activity`: рядом с `createScreenEntry`, по `COM-PKG` — «да» пользователя, 2026-12-28;
  - `createPaymentStartRoute(orderId)` — публичная, `ConfirmRoute` остаётся `internal`; ViewModel, фича и Router `PaymentActivity` — в `androidMain`, View с моделями — в `commonMain` ради UI-тестов — «да» пользователя, 2026-12-28;
  - добавлен PR 12: две ошибки `strata-dagger-gradle`, без него Android-тесты `payment` не компилируются — «да» пользователя, 2026-12-28;
  - 16 PR до 20 файлов вместо 10 — «да» пользователя, 2026-12-28.
- Как вписывается в систему: повторяет путь экрана — объявление, созданный модуль, указатель, `StrataAppModule`. Без Dagger по-прежнему наследуют `StrataActivity`.
- Обратная совместимость: не нужна — библиотекой пользуются только свои проекты. Меняются `StackFactory` (создаётся только из порождённого кода) и ошибка о забытом экране (становится предупреждением).
- Запасной: нет — подход собран и проверен на копии репозитория целиком.
- Отклонено:
  - только экраны стека из Dagger — остальное осталось бы руками в каждой Activity;
  - View в аннотации — чужую View ловит только процессор, части названы в двух местах;
  - только View и ViewModel в типах — `actions` в Activity без точного типа;
  - базовый класс `Application` — мешает своей базовой `Application`;
  - регистрация `install(component)` — глобальное состояние, тесты влияют друг на друга;
  - перенос `LaunchActivity` в `launch` — подгоняет код пользователя под ограничение проверки;
  - узнавать части Activity по `StackSlot` — отдельный случай для Activity, а правило должно быть одно;
  - убрать проверку ViewModel совсем — о забытом экране узнаешь только при переходе;
  - контракт готовым объектом в объявлении — зависимости ему не передать;
  - контракт и для Activity без результата — лишний класс и у пользователя, и внутри Strata: хватает готового `StartActivityForResult`;
  - свой `OrdersRouter` на платформу — два почти одинаковых класса;
  - кнопка «Оплатить» только на Android — общая View знала бы платформу.

## Технические детали
- Структуры данных и изменения:
  - `ActivityFactories` хранит `Map<String, StackFactory<*>>` — стек по полному имени класса Activity;
  - `ActivityStackComponent.getActivityFactories(): Map<Class<*>, ActivityComponentFactory>` — фабрики Activity одного стека, их собирает Dagger через `@IntoMap`;
  - `RetainedActivity(screens, component)` — ViewModel в хранилище Activity; Router и View создаёт заново на каждый вызов;
  - указатели `ActivityIndex`, `InjectedIndex` и `ModuleIndex.uses` — классы-аннотации в пакете `io.github.nakulov.strata.dagger.index`.
- Параметры и форматы:
  - `Intent` кассы: `orderId: Long`; маршруты в сохранённом дереве — `payment` (`orderId`) и `confirm` (`orderId`, `isOpenedFromList`);
  - созданный модуль `<Activity>EntryModule` публичный — его подключает приложение; остальной созданный код `internal`, поэтому сама Activity может быть `internal`.
- Поток обработки:
  1. `onCreate` → `getActivityFactories(application)` → `getOrCreate`: стек, затем `createParams(intent)` и компонент Activity.
  2. Компонент отдаёт ViewModel один раз; фабрики Router и View вызываются в каждом `onCreate`.
  3. Закрытие Activity: сначала её части, последним — стек.
  4. Убийство процесса: `createParams` вызывается снова с тем же `Intent`, стек экранов восстанавливает навигация.
  5. Оплата: «Оплатить» → `OrdersFeature` → `OrdersRouter` → `PaymentOpener` → `PaymentActivity` или окно; «Заказы» видят оплату по подписке на `OrderStorage`.

## Состав работ
**Шаги реализации** (в этой кодовой базе):
- PR 1: Activity без результата закрывает свою запись в стеке
  - [x] Задача 1: Запись чужой Activity снимается и без результата
  - [x] Задача 2: Построитель `activity<R>(intentFunction)`
  - [x] Приёмка
- PR 2: Маршрут в другую Activity объявляется через Dagger
  - [x] Задача 3: Функции `createActivityRouteEntry`
  - [x] Задача 4: Процессор читает маршрут в другую Activity
  - [x] Приёмка
- PR 3: Модуль записывает свои классы с `@Inject` в указатели
  - [x] Задача 5: Указатели на ViewModel и свои классы экрана
  - [x] Приёмка
- PR 4: О неиспользуемой ViewModel предупреждает приложение
  - [x] Задача 6: Сверка классов с `@Inject` в приложении
  - [x] Приёмка
- PR 5: Стек помнит свой компонент Dagger
  - [x] Задача 7: `StackComponent` вместо набора экранов
  - [x] Приёмка
- PR 6: `InjectedActivity` берёт свои части из `Application`
  - [x] Задача 8: Пакет `activity`
  - [x] Приёмка
- PR 7: `@ActivityEntry` создаёт граф Activity
  - [x] Задача 9: Чтение Activity и созданный граф
  - [x] Приёмка
- PR 8: Приложение отдаёт `ActivityFactories`
  - [x] Задача 10: Activity в `StrataAppModule`
  - [x] Приёмка
- PR 9: Ошибка в объявлении Activity видна на её строке
  - [ ] Задача 11: Ошибки объявления Activity
  - [ ] Приёмка
- PR 10: `LaunchActivity` магазина собирает Dagger
  - [ ] Задача 12: `LaunchActivity` без ручной сборки
  - [ ] Задача 13: Activity в проверочном проекте пользователя
  - [ ] Приёмка
- PR 11: Касса начинается с выбранного заказа
  - [ ] Задача 14: `createPaymentStartRoute`
  - [ ] Приёмка
- PR 12: Код Android с плагином видит всё, что видел без него
  - [ ] Задача 15: Android-тест видит `internal`-классы своего модуля
  - [ ] Задача 16: Код Android видит функции верхнего уровня из библиотек
  - [ ] Приёмка
- PR 13: `PaymentActivity` — касса одного заказа
  - [ ] Задача 17: `PaymentActivity` и её части
  - [ ] Приёмка
- PR 14: Приложение Android открывает оплату в `PaymentActivity`
  - [ ] Задача 18: Маршрут в `PaymentActivity` и `PaymentOpener`
  - [ ] Приёмка
- PR 15: Оплата на desktop открывает окно кассы с заказом
  - [ ] Задача 19: `OpenWindows` в графе и `WindowPaymentOpener`
  - [ ] Приёмка
- PR 16: «Оплатить» в «Заказах»
  - [ ] Задача 20: Кнопка «Оплатить» открывает кассу с заказом
  - [ ] Приёмка

**После завершения** (внешнее, без чекбоксов):
- ручная проверка оплаты, поворота и убийства процесса на Android — раздел «После завершения»

## PR 1: Activity без результата закрывает свою запись в стеке
**Объём:** `strata-navigation` — построитель `activity<R>(intentFunction)`; 12 файлов

### Задача 1: Запись чужой Activity снимается и без результата
- Изменить: `strata-navigation/src/commonMain/kotlin/io/github/nakulov/strata/navigation/command/PopReducer.kt:64` — `dropEntry` принимает `result: NavigationResult?`
- Изменить: `strata-navigation/src/commonMain/kotlin/io/github/nakulov/strata/navigation/command/CommandReducer.kt:21,70` — то же у `closeEntry`, тексты отказов
- Изменить: `strata-navigation/src/commonMain/kotlin/io/github/nakulov/strata/navigation/holder/NavigationHolder.kt:157`, `strata-navigation/src/commonMain/kotlin/io/github/nakulov/strata/navigation/screen/LocalEntryCloseConsumer.kt:8` — тип функции закрытия
- Изменить: `strata-navigation/src/commonTest/kotlin/io/github/nakulov/strata/navigation/command/PopReducerSpec.kt:158`, `strata-navigation/src/commonTest/kotlin/io/github/nakulov/strata/navigation/command/CommandReducerSpecData.kt:40`, `strata-navigation/src/commonTest/kotlin/io/github/nakulov/strata/navigation/host/HostEntryFactorySpec.kt:30` — случаи и тексты

Сигнатура меняется (`result = null`), на старом коде тест не компилируется — порядок как у нового кода.

- [x] 1. Тест: запись закрыта без результата — снята только она, получателя нет

`PopReducerSpec.kt`:
```diff
@@ -158,4 +158,17 @@ class PopReducerSpec : BehaviorSpec({
         }
     }
+    withGivens(
+        nameFn = { case -> "закрытие записи без результата: ${case.arg1}" },
+        case(arg1 = makePopHomePickerItemStack(), arg2 = makeApplied(makePopHomeItemStack())),
+        case(arg1 = makePopHostPickerStack(), arg2 = makeApplied(makePopHomeStack())),
+    ) { entries, expected ->
+        shouldReturnTest(expected) {
+            reducer.dropEntry(
+                target = makeRootTarget(entries),
+                index = POP_CLOSED_INDEX,
+                result = null,
+            )
+        }
+    }
     shouldThrowWithMessageTest<IllegalStateException>(
         message = POP_UNDECLARED_MESSAGE,
```
`CommandReducerSpecData.kt`:
```diff
@@ -40,6 +40,6 @@ const val ON_TOP_PARENT_AT_ROOT_MESSAGE = "OnTop(stack = Parent) в корнев
 const val ON_TOP_FEED_BOUNDARY = 0
 const val ON_TOP_TABS_BOUNDARY = 1
-const val CLOSED_ENTRY_GONE_MESSAGE = "Запись чужой Activity уже снята: результат не доставлен"
-const val CLOSED_ENTRY_FIRST_MESSAGE = "Запись чужой Activity — первая в стеке: снять её нельзя, результат не доставлен"
+const val CLOSED_ENTRY_GONE_MESSAGE = "Запись чужой Activity уже снята: её ответ не учтён"
+const val CLOSED_ENTRY_FIRST_MESSAGE = "Запись чужой Activity — первая в стеке: снять её нельзя, её ответ не учтён"
 const val CLOSED_ITEM_INDEX = 1
```
`HostEntryFactorySpec.kt`:
```diff
@@ -30,5 +30,5 @@ class HostEntryFactorySpec : BehaviorSpec({
     val navigator = mockk<Navigator>()
     val receiver = mockk<NavigationResultReceiver>()
-    val closeConsumer = mockk<(NavigationResult) -> Unit>()
+    val closeConsumer = mockk<(NavigationResult?) -> Unit>()
     val holder = mockk<NavigationHolder> {
         every { screens } returns makeEntryFactoryScreens()
```
- [x] 2. Минимальный код: `null` — Activity закрыта, результата нет

`PopReducer.kt`:
```diff
@@ -64,17 +64,19 @@ internal class PopReducer(
 
     // Снимает одну запись, где бы она ни была в стеке: экраны над ней остаются. Получатель — как у Pop: открывший,
-    // хост или запись под ней. Индекс 0 сюда не приходит: его отклоняет CommandReducer.closeEntry.
+    // хост или запись под ней. result = null — запись закрыта без результата, получать нечего. Индекс 0 сюда не
+    // приходит: его отклоняет CommandReducer.closeEntry.
     fun dropEntry(
         target: StackTarget,
         index: Int,
-        result: NavigationResult,
+        result: NavigationResult?,
     ): Reduction {
         val entries = target.entries
+        val state = target.withEntries(entries.filterIndexed { position, _ -> position != index })
+        if (result == null) return Reduction.Applied(state = state)
         val entry = entries[index]
         screens.requireDeclaredResult(entry.route, result)
         val receiverId = entry.openerId ?: entries[index - 1].id
-        val keptEntries = entries.filterIndexed { position, _ -> position != index }
         return deliverTo(
-            target.withEntries(keptEntries),
+            state,
             receiverId,
             result,
```
`CommandReducer.kt`:
```diff
@@ -21,7 +21,7 @@ private const val ON_TOP_ALREADY_OPEN =
     "OnTop от записи, открытый ею экран ещё не закрыт (двойной тап, другая кнопка, запоздалая команда)"
 private const val ON_TOP_PARENT_AT_ROOT = "OnTop(stack = Parent) в корневом стеке: у корня нет уровня выше"
-private const val CLOSED_ENTRY_GONE = "Запись чужой Activity уже снята: результат не доставлен"
+private const val CLOSED_ENTRY_GONE = "Запись чужой Activity уже снята: её ответ не учтён"
 private const val CLOSED_ENTRY_FIRST =
-    "Запись чужой Activity — первая в стеке: снять её нельзя, результат не доставлен"
+    "Запись чужой Activity — первая в стеке: снять её нельзя, её ответ не учтён"
 
 // Адрес определяется от источника один раз: шаги Sequence идут к нему, даже если PopTo снял сам источник.
@@ -70,9 +70,9 @@ internal class CommandReducer(
 
     // Ответ чужой Activity закрывает только её запись: экраны, открытые над ней (ссылка из onNewIntent), остаются.
-    // Запись уже снята (PopTo, «назад») — ответ опоздал.
+    // Запись уже снята (PopTo, «назад») — ответ опоздал. result = null — Activity закрыта, а результата у неё нет.
     fun closeEntry(
         state: NavigationState,
         entryId: String,
-        result: NavigationResult,
+        result: NavigationResult?,
     ): Reduction {
         val location = state.findLocation(entryId) ?: return Reduction.Rejected(warning = CLOSED_ENTRY_GONE)
```
`NavigationHolder.kt`:
```diff
@@ -157,7 +157,7 @@ public class NavigationHolder internal constructor(
     }
 
-    // Закрывает запись с результатом, где бы она ни была в стеке: так отвечает чужая Activity. Отказ пишется в лог,
-    // как у команды.
-    internal fun createEntryCloseConsumer(entryId: String): (NavigationResult) -> Unit {
+    // Закрывает запись, где бы она ни была в стеке: так отвечает чужая Activity; null — результата у неё нет. Отказ
+    // пишется в лог, как у команды.
+    internal fun createEntryCloseConsumer(entryId: String): (NavigationResult?) -> Unit {
         return { result ->
             update { current ->
```
`LocalEntryCloseConsumer.kt`:
```diff
@@ -8,5 +8,5 @@ private const val NO_CLOSE_CONSUMER =
     "Нет LocalEntryCloseConsumer: закрытие записи даёт StrataNavHost — экран вызван вне хоста"
 
-// Закрывает запись текущего экрана с результатом, где бы она ни была в стеке: так отвечает чужая Activity.
-internal val LocalEntryCloseConsumer: ProvidableCompositionLocal<(NavigationResult) -> Unit> =
+// Закрывает запись текущего экрана, где бы она ни была в стеке: так отвечает чужая Activity; null — результата нет.
+internal val LocalEntryCloseConsumer: ProvidableCompositionLocal<(NavigationResult?) -> Unit> =
     staticCompositionLocalOf { error(NO_CLOSE_CONSUMER) }
```
- [x] 3. Запустить `./gradlew :strata-navigation:desktopTest --tests '*PopReducerSpec*' --tests '*CommandReducerSpec*' --tests '*HostEntryFactorySpec*'` — `BUILD SUCCESSFUL`
- [x] 4. Запустить `./gradlew :strata-navigation:check` — `BUILD SUCCESSFUL`
- [x] 5. Коммит — тест и код вместе

### Задача 2: Построитель `activity<R>(intentFunction)`
- Создать: `strata-navigation/src/androidMain/kotlin/io/github/nakulov/strata/navigation/screen/PlainActivityScreenFactory.kt` — запуск Activity без результата
- Изменить: `strata-navigation/src/androidMain/kotlin/io/github/nakulov/strata/navigation/screen/ActivityBuilder.kt:1,39` — публичная функция
- Изменить: `strata-navigation/build.gradle.kts:60` — фабрика исключена из покрытия, как `ActivityScreenFactory`: настоящую Activity тесты не запускают
- Изменить: `strata-navigation/api/android/strata-navigation.api` — порождённый файл
- Изменить: `strata-navigation/README.md:293` — форма без ответа

- [x] 1. Тест: не применим — в фабрике только склейка с Activity Result API, а `rememberLauncherForActivityResult` в host-тестах без Robolectric не вызвать. Запуск один раз проверяет `OutsideLaunchEffectSpec`, закрытие записи без результата — тесты задачи 1. Вызов `intentFunction` тестом не закрыт: его проверяет ручной сценарий оплаты на Android из «После завершения»
- [x] 2. Минимальный код: фабрика, построитель

`PlainActivityScreenFactory.kt`:
```kotlin
package io.github.nakulov.strata.navigation.screen

import android.content.Context
import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import io.github.nakulov.strata.navigation.Route
import kotlinx.serialization.KSerializer
import kotlin.reflect.KClass

// @PublishedApi — её создаёт inline-построитель activity<R>(intentFunction) в коде приложения. Запись ничего не
// рисует: запускает Activity один раз, закрытая Activity снимает запись без результата. Запуск — через Activity Result
// API: только так Strata узнаёт, что Activity закрыта.
@PublishedApi
internal class PlainActivityScreenFactory<R : Route>(
    routeClass: KClass<R>,
    routeSerializer: KSerializer<R>,
    private val intentFunction: (Context, R) -> Intent,
) : ScreenFactory<R>(
    routeClass = routeClass,
    routeSerializer = routeSerializer,
    presentation = OutsidePresentation(),
) {

    @Composable
    override fun Content(route: R) {
        val context = LocalContext.current
        val closeConsumer = LocalEntryCloseConsumer.current
        val launcher = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { _ ->
            closeConsumer(/* result = */ null)
        }
        OutsideLaunchEffect { launcher.launch(intentFunction(context, route)) }
    }
}
```
`ActivityBuilder.kt`:
```diff
@@ -1,7 +1,10 @@
 package io.github.nakulov.strata.navigation.screen
 
+import android.content.Context
+import android.content.Intent
 import androidx.activity.result.contract.ActivityResultContract
 import io.github.nakulov.strata.navigation.NavigationResult
 import io.github.nakulov.strata.navigation.ResultRoute
+import io.github.nakulov.strata.navigation.Route
 import kotlinx.serialization.serializer
 
@@ -39,2 +42,33 @@ public inline fun <reified R : ResultRoute<O>, reified O : NavigationResult> act
     )
 }
+
+/**
+ * Описывает чужую Activity без результата как экран. Маршрут открывает эту Activity, а её закрытие возвращает к
+ * открывшему экрану.
+ *
+ * ### Когда
+ * От другой Activity не ждут ответа, например от настроек поиска. Нужен ответ — есть `activity` с контрактом.
+ *
+ * ### Как работает
+ * Запись в стеке ничего не рисует, под ней виден открывший экран. Activity запускается один раз. Поворот и убийство
+ * процесса запуск не повторяют. Закрытая Activity снимает только эту запись, `onResult` не вызывается. Такую запись
+ * кладут только `Push` и `OnTop`. Если Activity не найдена, запуск падает с `ActivityNotFoundException`.
+ *
+ * ### Пример
+ * ```
+ * activity<SearchSettingsRoute> { context, route ->
+ *     Intent(context, SearchSettingsActivity::class.java).putExtra(EXTRA_SECTION, route.section)
+ * }
+ * ```
+ *
+ * @param R маршрут
+ * @param intentFunction по контексту и маршруту возвращает `Intent` этой Activity
+ * @return фабрика для [Screens]
+ */
+public inline fun <reified R : Route> activity(noinline intentFunction: (Context, R) -> Intent): ScreenFactory<R> {
+    return PlainActivityScreenFactory(
+        routeClass = R::class,
+        routeSerializer = serializer<R>(),
+        intentFunction = intentFunction,
+    )
+}
```
`strata-navigation/build.gradle.kts`:
```diff
@@ -60,4 +60,6 @@ kover {
                     "io.github.nakulov.strata.navigation.screen.ActivityScreenFactory\$*",
                     "io.github.nakulov.strata.navigation.screen.ActivityBuilderKt",
+                    "io.github.nakulov.strata.navigation.screen.PlainActivityScreenFactory",
+                    "io.github.nakulov.strata.navigation.screen.PlainActivityScreenFactory\$*",
                 )
             }
```
После абзаца про `IllegalStateException` и перед «## Контракт экрана», `strata-navigation/README.md`:
````diff
@@ -293,4 +293,14 @@ ItemListView(
 `IllegalStateException`.
 
+Ответ не нужен (настройки поиска в своей Activity) — ни контракта, ни `ResultRoute`, только `Intent`:
+
+```kotlin
+activity<SearchSettingsRoute> { context, route ->
+    Intent(context, SearchSettingsActivity::class.java).putExtra(EXTRA_SECTION, route.section)
+}
+```
+
+Закрытая Activity возвращает к открывшему экрану, `onResult` не вызывается. Остальное — как у Activity с ответом.
+
 ## Контракт экрана
````
- [x] 3. Запустить `./gradlew :strata-navigation:updateLegacyAbi` — `BUILD SUCCESSFUL`; в `strata-navigation/api/android/strata-navigation.api` добавился `PlainActivityScreenFactory`, ничего не удалено
- [x] 4. Запустить `./gradlew :strata-navigation:check` — `BUILD SUCCESSFUL`
- [x] 5. Коммит

### Приёмка
- [x] Запустить `./gradlew :strata-navigation:check` — `BUILD SUCCESSFUL`
- [x] Что даёт этот PR — проверено: запись закрывается без результата, прежние случаи с результатом зелёные
- [x] Крайние случаи обработаны: запись уже снята; запись — первая в стеке
- [x] Документация: `strata-navigation/README.md`, KDoc

## PR 2: Маршрут в другую Activity объявляется через Dagger
**Объём:** `strata-dagger` — `createActivityRouteEntry` в двух формах; `strata-dagger-ksp` — их код и тесты на классах Android; 20 файлов

### Задача 3: Функции `createActivityRouteEntry`
- Создать: `strata-dagger/src/androidMain/kotlin/io/github/nakulov/strata/dagger/entry/ActivityRouteDeclaration.kt` — объявление без результата
- Создать: `strata-dagger/src/androidMain/kotlin/io/github/nakulov/strata/dagger/entry/ResultActivityRouteDeclaration.kt` — объявление с результатом
- Создать: `strata-dagger/src/androidMain/kotlin/io/github/nakulov/strata/dagger/entry/CreateActivityRouteEntry.kt` — публичные функции объявлений
- Изменить: `strata-dagger/api/android/strata-dagger.api` — порождённый файл
- Создать: `strata-dagger/src/androidHostTest/kotlin/io/github/nakulov/strata/dagger/entry/CreateActivityRouteEntrySpec.kt` — обе формы

- [x] 1. Тест: обе формы создают своё объявление

`CreateActivityRouteEntrySpec.kt`:
```kotlin
package io.github.nakulov.strata.dagger.entry

import android.content.Context
import android.content.Intent
import androidx.activity.result.contract.ActivityResultContract
import io.github.nakulov.kotestkit.TestOptions
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.strata.navigation.NavigationResult
import io.github.nakulov.strata.navigation.ResultRoute
import io.github.nakulov.strata.navigation.Route
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.kotest.matchers.types.beInstanceOf
import io.mockk.every
import io.mockk.mockk

class CreateActivityRouteEntrySpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    val context = mockk<Context>()
    val route = mockk<Route>()
    val intent = mockk<Intent>()
    val intentFunction = mockk<(Context, Route) -> Intent> {
        every { this@mockk(context, route) } returns intent
    }

    shouldReturnTest(expected = intent, options = TestOptions(name = "Intent из функции объявления")) {
        createActivityRouteEntry(intentFunction).intentFunction(context, route)
    }
    // Своих данных у объявления нет: типы сверяет компилятор, а читает процессор.
    shouldReturnTest(
        expected = beInstanceOf<ResultActivityRouteDeclaration<*, *, *>>(),
        options = TestOptions(name = "объявление с контрактом"),
    ) {
        createActivityRouteEntry<
            ResultRoute<NavigationResult>,
            NavigationResult,
            ActivityResultContract<ResultRoute<NavigationResult>, NavigationResult>,
            >()
    }
})
```
- [x] 2. Минимальный код: объявления и функции

`ActivityRouteDeclaration.kt`:
```kotlin
package io.github.nakulov.strata.dagger.entry

import android.content.Context
import android.content.Intent
import io.github.nakulov.strata.navigation.Route

/**
 * Объявление маршрута, который открывает другую Activity и не ждёт от неё результата. Создаётся функцией
 * [createActivityRouteEntry].
 *
 * @param R маршрут
 * @property intentFunction по контексту и маршруту возвращает `Intent` этой Activity
 */
public class ActivityRouteDeclaration<R : Route> internal constructor(
    public val intentFunction: (Context, R) -> Intent,
)
```
`ResultActivityRouteDeclaration.kt`:
```kotlin
package io.github.nakulov.strata.dagger.entry

import androidx.activity.result.contract.ActivityResultContract
import io.github.nakulov.strata.navigation.NavigationResult
import io.github.nakulov.strata.navigation.ResultRoute

/**
 * Объявление маршрута, который открывает другую Activity и ждёт от неё результат. Создаётся функцией
 * [createActivityRouteEntry]. Своих данных у объявления нет: всё нужное называют его типы.
 *
 * @param R маршрут
 * @param O тип результата
 * @param C контракт, который создаёт Dagger
 */
public class ResultActivityRouteDeclaration<
    R : ResultRoute<O>,
    O : NavigationResult,
    C : ActivityResultContract<R, O>,
    > internal constructor()
```
`CreateActivityRouteEntry.kt`:
```kotlin
package io.github.nakulov.strata.dagger.entry

import android.content.Context
import android.content.Intent
import androidx.activity.result.contract.ActivityResultContract
import io.github.nakulov.strata.navigation.NavigationResult
import io.github.nakulov.strata.navigation.ResultRoute
import io.github.nakulov.strata.navigation.Route

/**
 * Объявляет маршрут, который открывает другую Activity и не ждёт от неё результата.
 *
 * ### Когда
 * Экран открывает, например, настройки поиска в отдельной Activity. Нужен её ответ — есть вариант с контрактом.
 *
 * ### Как работает
 * Закрытая Activity возвращает к открывшему экрану, `onResult` его Router не вызывается.
 *
 * ### Пример
 * ```
 * @ScreenEntry
 * internal val searchSettingsEntry = createActivityRouteEntry<SearchSettingsRoute>(
 *     intentFunction = { context, _ -> Intent(context, SearchSettingsActivity::class.java) },
 * )
 * ```
 *
 * @param R маршрут, класс с `@Serializable`
 * @param intentFunction по контексту и маршруту возвращает `Intent` этой Activity
 * @return объявление для [ScreenEntry]
 */
public fun <R : Route> createActivityRouteEntry(intentFunction: (Context, R) -> Intent): ActivityRouteDeclaration<R> {
    return ActivityRouteDeclaration(intentFunction)
}

/**
 * Объявляет маршрут, который открывает другую Activity и возвращает её результат.
 *
 * ### Когда
 * Экран ждёт ответа другой Activity, например сканера штрихкода для поиска. Ответ приходит в `onResult` его Router.
 *
 * ### Как работает
 * Контракт [C] создаёт Dagger, поэтому у него могут быть зависимости. Объекты из `modules` в [ScreenEntry] видит только
 * он. Контракт один на стек, данные одного открытия в нём не хранят.
 *
 * ### Пример
 * ```
 * @ScreenEntry
 * internal val scanBarcodeEntry = createActivityRouteEntry<ScanBarcodeRoute, BarcodeResult, ScanBarcodeContract>()
 * ```
 *
 * @param R маршрут, класс с `@Serializable`; он же объявляет тип результата
 * @param O тип результата
 * @param C контракт Activity Result API, класс с `@Inject`
 * @return объявление для [ScreenEntry]
 */
public fun <
    R : ResultRoute<O>,
    O : NavigationResult,
    C : ActivityResultContract<R, O>,
    > createActivityRouteEntry(): ResultActivityRouteDeclaration<R, O, C> {
    return ResultActivityRouteDeclaration()
}
```
- [x] 3. Запустить `./gradlew :strata-dagger:updateLegacyAbi` — `BUILD SUCCESSFUL`; в `strata-dagger/api/android/strata-dagger.api` добавились `ActivityRouteDeclaration`, `CreateActivityRouteEntryKt`, `ResultActivityRouteDeclaration`, ничего не удалено
- [x] 4. Запустить `./gradlew :strata-dagger:testAndroidHostTest --tests '*CreateActivityRouteEntrySpec*'` — `BUILD SUCCESSFUL`
- [x] 5. Запустить `./gradlew :strata-dagger:check` — `BUILD SUCCESSFUL`
- [x] 6. Коммит — тест и код вместе

### Задача 4: Процессор читает маршрут в другую Activity
- Создать: `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/entry/ActivityAnswer.kt` — ответ другой Activity
- Создать: `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/entry/ActivityRouteModel.kt` — прочитанное объявление
- Создать: `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/entry/ActivityRouteReader.kt` — чтение; вход: `read(property, declaration): EntryReading`
- Создать: `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/entry/FindPlaceMessages.kt` — ошибки места объявления, общие с экраном
- Создать: `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/code/ActivityRouteFile.kt` — созданный код; вход: `createActivityRouteFile(entry, names): FileSpec`
- Изменить: `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/ScreenEntryProcessor.kt:9,127,138` — запись файла и указателя общая для экрана и маршрута
- Изменить: `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/entry/EntryReading.kt:8`, `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/entry/ScreenEntryReader.kt:1,29,39,53,87` — новый исход чтения
- Изменить: `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/code/StrataNames.kt:43` — имя `activity`
- Создать: `build-logic/convention/src/main/kotlin/io/github/nakulov/strata/buildlogic/android/ExtractAarClasses.kt` — классы из aar для тестов на JVM
- Изменить: `strata-dagger/build.gradle.kts:41` — отдаёт `android.jar` тестам процессора
- Изменить: `strata-dagger-ksp/build.gradle.kts:1,15,26` — classpath Android для тестов
- Изменить: `strata-dagger-ksp/src/test/kotlin/io/github/nakulov/strata/dagger/ksp/fixture/CompileEntry.kt:16,38,43` — `compileAndroid`
- Создать: `strata-dagger-ksp/src/test/kotlin/io/github/nakulov/strata/dagger/ksp/entry/ActivityRouteReaderSpec.kt`, `strata-dagger-ksp/src/test/kotlin/io/github/nakulov/strata/dagger/ksp/entry/ActivityRouteReaderSpecData.kt` — созданный код и ошибки

- [x] 1. Тест: код для обеих форм и три ошибки; к нему — компиляция на классах Android

`ActivityRouteReaderSpec.kt`:
```kotlin
package io.github.nakulov.strata.dagger.ksp.entry

import io.github.nakulov.kotestkit.TestOptions
import io.github.nakulov.kotestkit.case
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.kotestkit.withGivens
import io.github.nakulov.strata.dagger.ksp.SCREEN_CODE
import io.github.nakulov.strata.dagger.ksp.fixture.compileAndroid
import io.github.nakulov.strata.dagger.ksp.makeCompiled
import io.kotest.core.spec.style.BehaviorSpec

class ActivityRouteReaderSpec : BehaviorSpec({
    withGivens(
        nameFn = { case -> "маршрут в Activity ${case.arg1}" },
        case(
            arg1 = "без результата",
            arg2 = makePlainActivityRoute(),
            arg3 = PLAIN_ACTIVITY_CODE,
        ),
        case(
            arg1 = "с результатом",
            arg2 = makeResultActivityRoute(),
            arg3 = RESULT_ACTIVITY_CODE,
        ),
    ) { _, code, expected ->
        val compiled = compileAndroid(SCREEN_CODE, code)
        shouldReturnTest(expected = makeCompiled(), options = TestOptions(name = "собирается с Dagger")) {
            compiled.outcome
        }
        shouldReturnTest(expected, options = TestOptions(name = "текст модуля")) {
            compiled.files["ExternalEntryModule.kt"]
        }
    }
    withGivens(
        nameFn = { case -> "ошибка: ${case.arg1}" },
        case(
            arg1 = "объявление private",
            arg2 = makePrivateActivityRoute(),
            arg3 = makePrivateActivityRouteMessages(),
        ),
        case(
            arg1 = "modules без контракта",
            arg2 = makeUselessModulesRoute(),
            arg3 = makeUselessModulesMessages(),
        ),
        case(
            arg1 = "объявление внутри объекта",
            arg2 = makeNestedActivityRoute(),
            arg3 = makeNestedActivityRouteMessages(),
        ),
    ) { _, code, expected ->
        shouldReturnTest(expected) { compileAndroid(SCREEN_CODE, code).outcome }
    }
})
```
`ActivityRouteReaderSpecData.kt`:
```kotlin
package io.github.nakulov.strata.dagger.ksp.entry

import io.github.nakulov.strata.dagger.ksp.COMPILATION_ERROR

private const val PLAIN_DECLARATION = "createActivityRouteEntry<ExternalRoute>(intentFunction = { _, _ -> Intent() })"
private const val IMPORTS = """
package search

import android.content.Context
import android.content.Intent
import androidx.activity.result.contract.ActivityResultContract
import dagger.Component
import dagger.Module
import dagger.Provides
import io.github.nakulov.strata.dagger.app.StrataApp
import io.github.nakulov.strata.dagger.entry.ScreenEntry
import io.github.nakulov.strata.dagger.entry.createActivityRouteEntry
import io.github.nakulov.strata.dagger.stack.MainStack
import io.github.nakulov.strata.dagger.stack.StackFactory
import io.github.nakulov.strata.navigation.NavigationResult
import io.github.nakulov.strata.navigation.ResultRoute
import io.github.nakulov.strata.navigation.Route
import javax.inject.Inject
"""
private const val APP_CODE = """
@StrataApp
@Component(modules = [StrataAppModule::class])
interface AppComponent {
    fun stackFactory(): StackFactory<MainStack>
}
"""
private const val PLAIN_ROUTE_CODE = """
data object ExternalRoute : Route
"""

const val PLAIN_ACTIVITY_CODE = """@file:OptIn(StrataDaggerGeneratedApi::class)

package search

import dagger.Module
import dagger.Provides
import dagger.multibindings.IntoSet
import io.github.nakulov.strata.dagger.StrataDaggerGeneratedApi
import io.github.nakulov.strata.navigation.screen.ScreenFactory
import io.github.nakulov.strata.navigation.screen.activity
import kotlin.OptIn

@Module(includes = [ExternalEntryBindings::class])
public object ExternalEntryModule

@Module
internal object ExternalEntryBindings {
  @Provides
  @IntoSet
  public fun provideFactory(): ScreenFactory<*> = activity<ExternalRoute>(externalEntry.intentFunction)
}
"""

const val RESULT_ACTIVITY_CODE = """@file:OptIn(StrataDaggerGeneratedApi::class)

package search

import dagger.Module
import dagger.Provides
import dagger.Subcomponent
import dagger.multibindings.IntoSet
import io.github.nakulov.strata.dagger.StrataDaggerGeneratedApi
import io.github.nakulov.strata.navigation.screen.ScreenFactory
import io.github.nakulov.strata.navigation.screen.activity
import kotlin.OptIn

@Module(includes = [ExternalEntryBindings::class])
public object ExternalEntryModule

@Module(subcomponents = [ExternalEntryComponent::class])
internal object ExternalEntryBindings {
  @Provides
  @IntoSet
  public fun provideFactory(components: ExternalEntryComponent.Factory): ScreenFactory<*> = activity<ExternalRoute, Answer>(components.create().contract())
}

@Subcomponent(modules = [ParserModule::class])
internal interface ExternalEntryComponent {
  public fun contract(): ExternalContract

  @Subcomponent.Factory
  public interface Factory {
    public fun create(): ExternalEntryComponent
  }
}
"""

fun makePlainActivityRoute(): String {
    return IMPORTS + APP_CODE + PLAIN_ROUTE_CODE + "@ScreenEntry internal val externalEntry = $PLAIN_DECLARATION"
}

// Модуль контракта — из modules объявления: его видит только созданный компонент контракта.
fun makeResultActivityRoute(): String {
    return IMPORTS + APP_CODE + """
        data class Answer(val text: String) : NavigationResult

        data object ExternalRoute : ResultRoute<Answer>

        class Parser(val prefix: String)

        @Module
        internal object ParserModule {
            @Provides
            fun provideParser(): Parser = Parser(prefix = "")
        }

        class ExternalContract @Inject constructor(
            private val parser: Parser,
        ) : ActivityResultContract<ExternalRoute, Answer>() {
            override fun createIntent(context: Context, input: ExternalRoute): Intent = Intent()
            override fun parseResult(resultCode: Int, intent: Intent?): Answer = Answer(parser.prefix)
        }

        @ScreenEntry(modules = [ParserModule::class])
        internal val externalEntry = createActivityRouteEntry<ExternalRoute, Answer, ExternalContract>()
    """
}

fun makePrivateActivityRoute(): String {
    return IMPORTS + PLAIN_ROUTE_CODE + "@ScreenEntry private val externalEntry = $PLAIN_DECLARATION"
}

fun makeUselessModulesRoute(): String {
    return IMPORTS + PLAIN_ROUTE_CODE + """
        @Module
        internal object UselessModule

        @ScreenEntry(modules = [UselessModule::class])
        internal val externalEntry = $PLAIN_DECLARATION
    """
}

fun makeNestedActivityRoute(): String {
    return IMPORTS + PLAIN_ROUTE_CODE + """
        object Entries {
            @ScreenEntry
            internal val externalEntry = $PLAIN_DECLARATION
        }
    """
}

fun makePrivateActivityRouteMessages(): List<String> {
    return listOf(COMPILATION_ERROR, "Source1.kt:20: Объявление экрана не может быть private: сделай его internal")
}

fun makeUselessModulesMessages(): List<String> {
    return listOf(
        COMPILATION_ERROR,
        "Source1.kt:25: Убери modules: маршруту в Activity без результата Dagger ничего не создаёт",
    )
}

fun makeNestedActivityRouteMessages(): List<String> {
    return listOf(
        COMPILATION_ERROR,
        "Source1.kt:23: @ScreenEntry ставится на свойство верхнего уровня, значение которого создаёт функция " +
            "объявления экрана, например createScreenEntry<…>(…)",
    )
}
```
`CompileEntry.kt`:
```diff
@@ -16,4 +16,5 @@ import java.io.File
 private const val ERROR_PREFIX = "e: "
 private const val SOURCES_DIR = "/sources/"
+private const val ANDROID_CLASSPATH = "strata.androidClasspath"
 private const val KSP_FAILED = "e: Error occurred in KSP, check log for detail"
 
@@ -38,4 +39,16 @@ internal fun compileWithLibrary(
 }
 
+// Как compileEntry, но на классах Android вместо десктопных: объявления Activity есть только там.
+internal fun compileAndroid(vararg sources: String): CompiledEntry {
+    val classpath = System.getProperty(ANDROID_CLASSPATH)
+        .split(File.pathSeparator)
+        .map { path -> File(path) }
+    return compile(
+        sources.toList(),
+        classpath,
+        isDesktop = false,
+    )
+}
+
 @OptIn(ExperimentalCompilerApi::class)
 private fun compile(
@@ -43,8 +56,9 @@ private fun compile(
     classpath: List<File> = emptyList(),
     options: Map<String, String> = emptyMap(),
+    isDesktop: Boolean = true,
 ): CompiledEntry {
     val compilation = KotlinCompilation()
     compilation.sources = sources.mapIndexed { index, code -> SourceFile.kotlin(name = "Source$index.kt", code) }
-    compilation.inheritClassPath = true
+    compilation.inheritClassPath = isDesktop
     compilation.classpaths = classpath
     compilation.jvmTarget = "17"
```
`ExtractAarClasses.kt`:
```kotlin
package io.github.nakulov.strata.buildlogic.android

import org.gradle.api.artifacts.transform.InputArtifact
import org.gradle.api.artifacts.transform.TransformAction
import org.gradle.api.artifacts.transform.TransformOutputs
import org.gradle.api.artifacts.transform.TransformParameters
import org.gradle.api.file.FileSystemLocation
import org.gradle.api.provider.Provider
import org.gradle.api.tasks.PathSensitive
import org.gradle.api.tasks.PathSensitivity
import org.gradle.work.DisableCachingByDefault
import java.io.File
import java.util.zip.ZipFile

private const val CLASSES_JAR = "classes.jar"

/**
 * Достаёт классы из aar: модуль без плагина Android иначе не подключит Android-библиотеку.
 */
@DisableCachingByDefault(because = "Распаковать архив быстрее, чем достать его из кеша")
abstract class ExtractAarClasses : TransformAction<TransformParameters.None> {

    @get:InputArtifact
    @get:PathSensitive(PathSensitivity.NAME_ONLY)
    abstract val aar: Provider<FileSystemLocation>

    override fun transform(outputs: TransformOutputs) {
        val aarFile = aar.get().asFile
        val classesFile = outputs.file("${aarFile.nameWithoutExtension}.jar")
        ZipFile(aarFile).use { archive -> extractClasses(archive, classesFile) }
    }

    private fun extractClasses(archive: ZipFile, classesFile: File) {
        archive.getInputStream(archive.getEntry(CLASSES_JAR)).use { input ->
            classesFile.outputStream()
                .use { output -> input.copyTo(output) }
        }
    }
}
```
`strata-dagger/build.gradle.kts`:
```diff
@@ -41,4 +41,11 @@ dependencies {
 }
 
+// Классы самого Android. Берут тесты strata-dagger-ksp: без плагина Android им негде взять android.jar.
+val androidSdkClasses = configurations.consumable(/* name = */ "androidSdkClasses")
+val androidJar = androidComponents.sdkComponents
+    .bootClasspath
+    .map { files -> files.first() }
+artifacts.add(androidSdkClasses.name, androidJar)
+
 // Порог — замер (KT-TEST-7): поднимается, не снижается.
 standards {
```
`strata-dagger-ksp/build.gradle.kts`:
```diff
@@ -1,3 +1,7 @@
+import io.github.nakulov.strata.buildlogic.android.ExtractAarClasses
+import org.gradle.api.artifacts.type.ArtifactTypeDefinition.ARTIFACT_TYPE_ATTRIBUTE
+import org.gradle.api.artifacts.type.ArtifactTypeDefinition.JAR_TYPE
 import org.jetbrains.kotlin.gradle.dsl.abi.ExperimentalAbiValidation
+import org.jetbrains.kotlin.gradle.plugin.KotlinPlatformType
 
 plugins {
@@ -15,4 +19,20 @@ tasks.check {
 }
 
+// Классы strata-dagger для Android: объявления Activity есть только там, а тесты идут на JVM.
+val androidClasses = configurations.create(/* name = */ "androidClasses") {
+    isCanBeConsumed = false
+    attributes {
+        attribute(Usage.USAGE_ATTRIBUTE, objects.named(Usage.JAVA_RUNTIME))
+        attribute(KotlinPlatformType.attribute, KotlinPlatformType.androidJvm)
+        attribute(
+            TargetJvmEnvironment.TARGET_JVM_ENVIRONMENT_ATTRIBUTE,
+            objects.named(TargetJvmEnvironment.ANDROID),
+        )
+    }
+}
+val androidSdkClasses = configurations.create(/* name = */ "androidSdkClasses") {
+    isCanBeConsumed = false
+}
+
 dependencies {
     implementation(libs.ksp.api)
@@ -26,4 +46,24 @@ dependencies {
     testImplementation(libs.kctfork.ksp)
     testImplementation(libs.compose.compiler.plugin)
+    androidClasses(projects.strataDagger)
+    androidSdkClasses(project(path = ":strata-dagger", configuration = "androidSdkClasses"))
+    registerTransform(ExtractAarClasses::class) {
+        from.attribute(ARTIFACT_TYPE_ATTRIBUTE, "aar")
+        to.attribute(ARTIFACT_TYPE_ATTRIBUTE, JAR_TYPE)
+    }
+}
+
+tasks.test {
+    val libraryJars = androidClasses.incoming
+        .artifactView { attributes { attribute(ARTIFACT_TYPE_ATTRIBUTE, JAR_TYPE) } }
+        .files
+    val androidClasspath = files(libraryJars, androidSdkClasses)
+    inputs.files(androidClasspath)
+        .withPropertyName(/* propertyName = */ "androidClasspath")
+        .withNormalizer(ClasspathNormalizer::class)
+    // Путь к классам известен только перед запуском: сначала их собирает strata-dagger.
+    jvmArgumentProviders.add(
+        CommandLineArgumentProvider { listOf("-Dstrata.androidClasspath=${androidClasspath.asPath}") },
+    )
 }
```
- [x] 2. Минимальный код: чтение объявления и созданный модуль

`ActivityAnswer.kt`:
```kotlin
package io.github.nakulov.strata.dagger.ksp.entry

import com.squareup.kotlinpoet.TypeName

// Ответ другой Activity: тип результата и контракт, который его читает.
internal data class ActivityAnswer(
    val result: TypeName,
    val contract: TypeName,
)
```
`ActivityRouteModel.kt`:
```kotlin
package io.github.nakulov.strata.dagger.ksp.entry

import com.squareup.kotlinpoet.ClassName
import com.squareup.kotlinpoet.MemberName
import com.squareup.kotlinpoet.TypeName
import io.github.nakulov.strata.dagger.ksp.route.RouteEntry

// Маршрут в другую Activity: View и ViewModel у него нет, поэтому это не ScreenEntryModel.
internal data class ActivityRouteModel(
    val property: MemberName,
    val route: TypeName,
    val routeEntry: RouteEntry,
    // Модули Dagger, которые видит только контракт.
    val modules: List<ClassName>,
    // null — Activity открывают без результата.
    val answer: ActivityAnswer? = null,
)
```
`ActivityRouteReader.kt`:
```kotlin
package io.github.nakulov.strata.dagger.ksp.entry

import com.google.devtools.ksp.symbol.KSPropertyDeclaration
import com.google.devtools.ksp.symbol.KSType
import com.squareup.kotlinpoet.ksp.toClassName
import com.squareup.kotlinpoet.ksp.toTypeName
import io.github.nakulov.strata.dagger.ksp.route.RouteEntry
import io.github.nakulov.strata.dagger.ksp.symbol.expandAlias
import io.github.nakulov.strata.dagger.ksp.symbol.getQualifiedName
import io.github.nakulov.strata.dagger.ksp.symbol.toMemberName

private const val ACTIVITY_ROUTE_DECLARATION = "io.github.nakulov.strata.dagger.entry.ActivityRouteDeclaration"
private const val RESULT_ACTIVITY_ROUTE_DECLARATION =
    "io.github.nakulov.strata.dagger.entry.ResultActivityRouteDeclaration"
private const val UNUSED_MODULES =
    "Убери modules: маршруту в Activity без результата Dagger ничего не создаёт"

// Читает объявление маршрута в другую Activity. Согласие результата и контракта с маршрутом сверяет компилятор.
internal class ActivityRouteReader {

    private val modulesReader = EntryModulesReader()
    private val stackReader = EntryStackReader()

    fun isActivityRoute(declaration: KSType): Boolean {
        val name = declaration.getQualifiedName()
        return name == ACTIVITY_ROUTE_DECLARATION || name == RESULT_ACTIVITY_ROUTE_DECLARATION
    }

    // Порядок типов — как в классах объявлений: маршрут, результат, контракт.
    fun read(property: KSPropertyDeclaration, declaration: KSType): EntryReading {
        val modules = modulesReader.read(property)
        val stack = stackReader.read(property)
        if (modules == null || stack == null) return EntryReading.Unresolved
        val types = declaration.arguments
            .map { argument -> requireNotNull(argument.type).resolve() }
        val answer = findAnswer(types.drop(n = 1))
        val messages = findPlaceMessages(property, stack) +
            listOf(UNUSED_MODULES).filter { _ -> answer == null && modules.isNotEmpty() }
        if (messages.isNotEmpty()) return EntryReading.Rejected(messages = messages)
        val route = types.first()
            .expandAlias()
        val name = property.toMemberName()
        val entry = ActivityRouteModel(
            property = name,
            route = route.toTypeName(),
            routeEntry = RouteEntry(
                route = route.toClassName(),
                entry = name.canonicalName,
                stack = stack.toClassName(),
            ),
            modules = modules,
            answer = answer,
        )
        return EntryReading.ReadyActivityRoute(entry = entry)
    }

    private fun findAnswer(types: List<KSType>): ActivityAnswer? {
        if (types.isEmpty()) return null
        val (result, contract) = types.map { type -> type.toTypeName() }
        return ActivityAnswer(result = result, contract = contract)
    }
}
```
`FindPlaceMessages.kt`:
```kotlin
package io.github.nakulov.strata.dagger.ksp.entry

import com.google.devtools.ksp.isPrivate
import com.google.devtools.ksp.symbol.KSClassDeclaration
import com.google.devtools.ksp.symbol.KSPropertyDeclaration

private const val PRIVATE_ENTRY = "Объявление экрана не может быть private: сделай его internal"

// Ошибки места: видит ли созданный код объявление и его стек. Одни для экрана и для маршрута в другую Activity.
internal fun findPlaceMessages(property: KSPropertyDeclaration, stack: KSClassDeclaration): List<String> {
    val stackName = stack.simpleName
    return listOfNotNull(
        PRIVATE_ENTRY.takeIf { _ -> property.isPrivate() },
        "Стек ${stackName.asString()} не может быть private: приложение его не увидит, убери private"
            .takeIf { _ -> stack.isPrivate() },
    )
}
```
`ActivityRouteFile.kt`:
```kotlin
package io.github.nakulov.strata.dagger.ksp.code

import com.squareup.kotlinpoet.AnnotationSpec
import com.squareup.kotlinpoet.FileSpec
import com.squareup.kotlinpoet.FunSpec
import com.squareup.kotlinpoet.KModifier
import com.squareup.kotlinpoet.ParameterizedTypeName.Companion.parameterizedBy
import com.squareup.kotlinpoet.STAR
import com.squareup.kotlinpoet.TypeSpec
import com.squareup.kotlinpoet.joinToCode
import dagger.Module
import dagger.Provides
import dagger.Subcomponent
import dagger.multibindings.IntoSet
import io.github.nakulov.strata.dagger.ksp.entry.ActivityAnswer
import io.github.nakulov.strata.dagger.ksp.entry.ActivityRouteModel

// Функция созданного компонента, которая отдаёт контракт.
private const val CONTRACT = "contract"

// Созданный код маршрута в другую Activity. Контракт создаёт свой компонент: его модули остальной стек не видит.
internal fun createActivityRouteFile(entry: ActivityRouteModel, names: EntryNames): FileSpec {
    val file = FileSpec.builder(names.module)
        .addAnnotation(createGeneratedApiOptIn())
        .addType(createIncludingModule(names.module, listOf(names.bindings)))
    val answer = entry.answer
    if (answer == null) {
        file.addType(createPlainBindings(entry, names))
    } else {
        file.addType(
            createAnswerBindings(
                entry,
                answer,
                names,
            ),
        )
            .addType(
                createContractComponent(
                    entry,
                    answer,
                    names,
                ),
            )
    }
    return file.build()
}

private fun createPlainBindings(entry: ActivityRouteModel, names: EntryNames): TypeSpec {
    val provideFactory = createProvider()
        .addStatement(
            format = "return·%M<%T>(%M.intentFunction)",
            StrataNames.activity,
            entry.route,
            entry.property,
        )
        .build()
    val module = AnnotationSpec.builder(Module::class)
        .build()
    return createBindingsObject(
        names,
        module,
        provideFactory,
    )
}

private fun createAnswerBindings(
    entry: ActivityRouteModel,
    answer: ActivityAnswer,
    names: EntryNames,
): TypeSpec {
    val module = AnnotationSpec.builder(Module::class)
        .addMember(format = EntryNames.SUBCOMPONENTS_FORMAT, names.component)
        .build()
    val provideFactory = createProvider()
        .addParameter(EntryNames.COMPONENTS, names.componentFactory)
        .addStatement(
            format = "return·%M<%T,·%T>(${EntryNames.COMPONENTS}.${EntryNames.CREATE}().$CONTRACT())",
            StrataNames.activity,
            entry.route,
            answer.result,
        )
        .build()
    return createBindingsObject(
        names,
        module,
        provideFactory,
    )
}

private fun createProvider(): FunSpec.Builder {
    val screenFactory = StrataNames.screenFactory
        .parameterizedBy(STAR)
    return FunSpec.builder(name = "provideFactory")
        .addAnnotation(Provides::class)
        .addAnnotation(IntoSet::class)
        .returns(screenFactory)
}

private fun createBindingsObject(
    names: EntryNames,
    module: AnnotationSpec,
    provideFactory: FunSpec,
): TypeSpec {
    return TypeSpec.objectBuilder(names.bindings)
        .addModifiers(KModifier.INTERNAL)
        .addAnnotation(module)
        .addFunction(provideFactory)
        .build()
}

private fun createContractComponent(
    entry: ActivityRouteModel,
    answer: ActivityAnswer,
    names: EntryNames,
): TypeSpec {
    val modules = createModuleReferences(entry.modules)
        .joinToCode(prefix = "modules = [", suffix = "]")
    val subcomponent = AnnotationSpec.builder(Subcomponent::class)
        .addMember(modules)
        .build()
    val component = createSubcomponent(
        names.component,
        subcomponent,
        result = CONTRACT to answer.contract,
    )
    return component.addType(createFactory(names.component, instances = emptyList()))
        .build()
}
```
`StrataNames.kt`:
```diff
@@ -43,4 +43,5 @@ internal object StrataNames {
     val screen = MemberName(NAVIGATION_SCREEN, simpleName = "screen")
     val container = MemberName(NAVIGATION_SCREEN, simpleName = "container")
+    val activity = MemberName(NAVIGATION_SCREEN, simpleName = "activity")
     val navigator = ClassName(NAVIGATION_HOLDER, "Navigator")
     val logger = ClassName(SCREEN_LOG, "StrataScreenLogger")
```
`EntryReading.kt`:
```diff
@@ -8,4 +8,8 @@ internal sealed interface EntryReading {
     ) : EntryReading
 
+    data class ReadyActivityRoute(
+        val entry: ActivityRouteModel,
+    ) : EntryReading
+
     // Тип ещё не найден: его может создать другой процессор.
     data object Unresolved : EntryReading
```
`ScreenEntryReader.kt`:
```diff
@@ -1,5 +1,4 @@
 package io.github.nakulov.strata.dagger.ksp.entry
 
-import com.google.devtools.ksp.isPrivate
 import com.google.devtools.ksp.symbol.KSClassDeclaration
 import com.google.devtools.ksp.symbol.KSPropertyDeclaration
@@ -29,5 +28,4 @@ private const val RESULT_ROUTE = "io.github.nakulov.strata.navigation.ResultRout
 private const val NOT_SCREEN_ENTRY = "@ScreenEntry ставится на свойство верхнего уровня, значение которого создаёт " +
     "функция объявления экрана, например createScreenEntry<…>(…)"
-private const val PRIVATE_ENTRY = "Объявление экрана не может быть private: сделай его internal"
 
 // Маршрут и данные: они есть у всех форм объявления и стоят первыми.
@@ -39,4 +37,5 @@ internal class ScreenEntryReader {
     private val modulesReader = EntryModulesReader()
     private val stackReader = EntryStackReader()
+    private val activityRouteReader = ActivityRouteReader()
     private val contentReaders = mapOf(
         SCREEN_DECLARATION to PartsContentReader(VIEW),
@@ -53,4 +52,5 @@ internal class ScreenEntryReader {
             .resolve()
         if (declaration.isUnresolved()) return EntryReading.Unresolved
+        if (activityRouteReader.isActivityRoute(declaration)) return readActivityRoute(property, declaration)
         val contentReader = contentReaders[declaration.getQualifiedName()]
             ?: return EntryReading.Rejected(messages = listOf(NOT_SCREEN_ENTRY))
@@ -87,11 +87,13 @@ internal class ScreenEntryReader {
     ): List<String> {
         if (property.parentDeclaration != null) return listOf(NOT_SCREEN_ENTRY)
-        val stackName = stack.simpleName
-        val ownMessages = listOfNotNull(
-            PRIVATE_ENTRY.takeIf { _ -> property.isPrivate() },
-            "Стек ${stackName.asString()} не может быть private: приложение его не увидит, убери private"
-                .takeIf { _ -> stack.isPrivate() },
-        )
-        return ownMessages + reading.messages
+        return findPlaceMessages(property, stack) + reading.messages
+    }
+
+    private fun readActivityRoute(property: KSPropertyDeclaration, declaration: KSType): EntryReading {
+        return if (property.parentDeclaration == null) {
+            activityRouteReader.read(property, declaration)
+        } else {
+            EntryReading.Rejected(messages = listOf(NOT_SCREEN_ENTRY))
+        }
     }
 
```
`ScreenEntryProcessor.kt`:
```diff
@@ -9,11 +9,14 @@ import com.google.devtools.ksp.symbol.KSAnnotated
 import com.google.devtools.ksp.symbol.KSClassDeclaration
 import com.google.devtools.ksp.symbol.KSPropertyDeclaration
+import com.squareup.kotlinpoet.FileSpec
 import com.squareup.kotlinpoet.ksp.writeTo
 import io.github.nakulov.strata.dagger.ksp.app.AppGenerator
 import io.github.nakulov.strata.dagger.ksp.code.EntryNames
+import io.github.nakulov.strata.dagger.ksp.code.createActivityRouteFile
 import io.github.nakulov.strata.dagger.ksp.code.createEntryFile
 import io.github.nakulov.strata.dagger.ksp.code.createIndexFile
 import io.github.nakulov.strata.dagger.ksp.contract.ContractEntries
 import io.github.nakulov.strata.dagger.ksp.duplicate.OwnDeclarations
+import io.github.nakulov.strata.dagger.ksp.entry.ActivityRouteModel
 import io.github.nakulov.strata.dagger.ksp.entry.EntryReading
 import io.github.nakulov.strata.dagger.ksp.entry.ScreenEntryModel
@@ -22,4 +25,5 @@ import io.github.nakulov.strata.dagger.ksp.forgotten.ForgottenClasses
 import io.github.nakulov.strata.dagger.ksp.index.IndexedModules
 import io.github.nakulov.strata.dagger.ksp.index.IndexedScreen
+import io.github.nakulov.strata.dagger.ksp.route.RouteEntry
 import io.github.nakulov.strata.dagger.ksp.stack.StackModulesEntries
 import io.github.nakulov.strata.dagger.ksp.symbol.StrataTypes
@@ -127,4 +131,5 @@ internal class ScreenEntryProcessor(
         when (reading) {
             is EntryReading.Ready -> generate(property, reading.entry)
+            is EntryReading.ReadyActivityRoute -> generateActivityRoute(property, reading.entry)
             is EntryReading.Rejected -> reject(property, reading)
             is EntryReading.Unresolved -> Unit
@@ -138,15 +143,38 @@ internal class ScreenEntryProcessor(
 
     private fun generate(property: KSPropertyDeclaration, entry: ScreenEntryModel) {
+        val names = EntryNames(entry.property)
+        writeEntry(
+            property = property,
+            file = createEntryFile(entry, names),
+            names = names,
+            routeEntry = entry.routeEntry,
+        )
+        forgottenClasses.addDeclared(entry.content)
+    }
+
+    private fun generateActivityRoute(property: KSPropertyDeclaration, entry: ActivityRouteModel) {
+        val names = EntryNames(entry.property)
+        writeEntry(
+            property = property,
+            file = createActivityRouteFile(entry, names),
+            names = names,
+            routeEntry = entry.routeEntry,
+        )
+    }
+
+    private fun writeEntry(
+        property: KSPropertyDeclaration,
+        file: FileSpec,
+        names: EntryNames,
+        routeEntry: RouteEntry,
+    ) {
         // aggregating: объявление читается при каждой правке модуля. Иначе после правки одного @Component KSP не
         // покажет Dagger созданный раньше модуль экрана, и сборка упадёт.
         val source = requireNotNull(property.containingFile)
         val dependencies = Dependencies(aggregating = true, source)
-        val names = EntryNames(entry.property)
-        val routeEntry = entry.routeEntry
-        createEntryFile(entry, names).writeTo(codeGenerator, dependencies)
+        file.writeTo(codeGenerator, dependencies)
         createIndexFile(names.module, routeEntry).writeTo(codeGenerator, dependencies)
         ownScreens += IndexedScreen(module = names.module, routeEntry = routeEntry)
         ownDeclarations.add(routeEntry.declared)
-        forgottenClasses.addDeclared(entry.content)
     }
 }
```
- [x] 3. Запустить `./gradlew :strata-dagger-ksp:test --tests '*ActivityRouteReaderSpec*'` — `BUILD SUCCESSFUL`
- [x] 4. Запустить `./gradlew :strata-dagger-ksp:check` — `BUILD SUCCESSFUL`
- [x] 5. Коммит — тест и код вместе

### Приёмка
- [x] Запустить `./gradlew :strata-dagger:check :strata-dagger-ksp:check` — `BUILD SUCCESSFUL`
- [x] Что даёт этот PR — проверено: обе формы собираются с Dagger, текст модуля совпадает
- [x] Крайние случаи обработаны: `private`, `modules` без контракта, объявление внутри объекта
- [x] Документация: KDoc обеих форм; README `strata-dagger` — в PR 9, вместе с остальным про Activity

## PR 3: Модуль записывает свои классы с `@Inject` в указатели
**Объём:** `strata-dagger` — `InjectedIndex`, `ModuleIndex.uses`; `strata-dagger-ksp` — запись указателей; 14 файлов

### Задача 5: Указатели на ViewModel и свои классы экрана
- Создать: `strata-dagger/src/commonMain/kotlin/io/github/nakulov/strata/dagger/index/InjectedIndex.kt` — указатель на класс с `@Inject`
- Изменить: `strata-dagger/src/commonMain/kotlin/io/github/nakulov/strata/dagger/index/ModuleIndex.kt:18,29` — `uses`: классы, из которых собран экран
- Изменить: `strata-dagger/api/android/strata-dagger.api`, `strata-dagger/api/desktop/strata-dagger.api` — порождённые файлы
- Создать: `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/injected/InjectedClass.kt` — запись о классе
- Создать: `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/injected/OwnInjectedClasses.kt` — находит классы модуля; вход: `update(resolver)`
- Изменить: `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/code/IndexFile.kt:3,12,21,46` — код указателя
- Изменить: `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/code/StrataNames.kt:28` — имя `injectedIndex`
- Изменить: `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/entry/ScreenContent.kt:2,10,20` — `uses`
- Изменить: `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/ScreenEntryProcessor.kt:9,25,48,76,144` — вызовы
- Изменить: `build-logic/convention/src/main/kotlin/strata.generated.gradle.kts:49` — указатели не входят в покрытие: они созданы процессором
- Создать: `strata-dagger-ksp/src/test/kotlin/io/github/nakulov/strata/dagger/ksp/injected/OwnInjectedClassesSpec.kt`, `strata-dagger-ksp/src/test/kotlin/io/github/nakulov/strata/dagger/ksp/injected/OwnInjectedClassesSpecData.kt` — текст указателей
- Изменить: `strata-dagger-ksp/src/test/kotlin/io/github/nakulov/strata/dagger/ksp/ScreenEntryProcessorSpecData.kt:270` — `uses` в указателе экрана

- [x] 1. Тест: у ViewModel и своего класса экрана — свои указатели, указатель экрана называет использованные классы

`OwnInjectedClassesSpec.kt`:
```kotlin
package io.github.nakulov.strata.dagger.ksp.injected

import io.github.nakulov.kotestkit.case
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.kotestkit.withGivens
import io.github.nakulov.strata.dagger.ksp.SCREEN_CODE
import io.github.nakulov.strata.dagger.ksp.fixture.compileEntry
import io.kotest.core.spec.style.BehaviorSpec

class OwnInjectedClassesSpec : BehaviorSpec({
    val compiled = compileEntry(SCREEN_CODE, makeDeclaredScreen())

    withGivens(
        nameFn = { case -> "указатель: ${case.arg1}" },
        case(
            arg1 = "ViewModel",
            arg2 = "search_SearchViewModel.kt",
            arg3 = VIEW_MODEL_INDEX_CODE,
        ),
        case(
            arg1 = "свой класс экрана",
            arg2 = "search_SearchScreen.kt",
            arg3 = SCREEN_INDEX_CODE,
        ),
    ) { _, fileName, expected ->
        shouldReturnTest(expected) { compiled.files[fileName] }
    }
})
```
`OwnInjectedClassesSpecData.kt`:
```kotlin
package io.github.nakulov.strata.dagger.ksp.injected

import io.github.nakulov.strata.dagger.ksp.VIEW_MODEL_CODE

const val VIEW_MODEL_INDEX_CODE = """@file:OptIn(StrataDaggerGeneratedApi::class)

package io.github.nakulov.strata.dagger.index

import io.github.nakulov.strata.dagger.StrataDaggerGeneratedApi
import kotlin.OptIn

@InjectedIndex(
  name = "search.SearchViewModel",
  viewModel = "",
)
public object search_SearchViewModel
"""

const val SCREEN_INDEX_CODE = """@file:OptIn(StrataDaggerGeneratedApi::class)

package io.github.nakulov.strata.dagger.index

import io.github.nakulov.strata.dagger.StrataDaggerGeneratedApi
import kotlin.OptIn

@InjectedIndex(
  name = "search.SearchScreen",
  viewModel = "search.SearchViewModel",
)
public object search_SearchScreen
"""

fun makeDeclaredScreen(): String {
    return """
        package search

        import io.github.nakulov.strata.dagger.entry.*
        import io.github.nakulov.strata.dagger.screen.*
        import io.github.nakulov.strata.screen.news.NoEvents
        import io.github.nakulov.strata.screen.view.NoActions
        import javax.inject.Inject

        @ScreenEntry internal val searchEntry = createCustomScreenEntry<SearchRoute, SearchScreen>()

        class SearchScreen @Inject constructor(
            parts: ScreenParts<SearchView, SearchViewModel, SearchRouter>,
        ) : InjectedScreen<SearchViewState, NoEvents, NoActions, SearchRouter, SearchViewModel>(
            SearchViewModel::class,
            parts,
        )
        $VIEW_MODEL_CODE
    """
}
```
`ScreenEntryProcessorSpecData.kt`:
```diff
@@ -270,4 +270,5 @@ import search.SearchRoute
   ownContainer = "",
   parentContainer = "",
+  uses = ["search.SearchViewModel"],
 )
 public object search_SearchEntryModule
```
- [x] 2. Минимальный код: указатель и его запись

`InjectedIndex.kt`:
```kotlin
package io.github.nakulov.strata.dagger.index

import io.github.nakulov.strata.dagger.StrataDaggerGeneratedApi

/**
 * Указатель на класс, который Dagger создаёт для экрана: ViewModel или свой класс экрана. По указателям приложение
 * находит классы, которые никто не использует.
 *
 * ### Как работает
 * `strata-dagger-ksp` создаёт указатель для каждого такого класса с `@Inject`. Модуль сам ничего не проверяет:
 * объявление может лежать в другом модуле. Сверяет приложение, с классами из [ModuleIndex.uses].
 *
 * @property name полное имя класса, например `search.SearchViewModel`
 * @property viewModel полное имя ViewModel, если [name] — свой класс экрана; у самой ViewModel пусто
 */
@StrataDaggerGeneratedApi
@Target(AnnotationTarget.CLASS)
@Retention(AnnotationRetention.BINARY)
public annotation class InjectedIndex(
    val name: String,
    val viewModel: String,
)
```
`ModuleIndex.kt`:
```diff
@@ -18,4 +18,6 @@ import kotlin.reflect.KClass
  * @property ownContainer полное имя ViewModel контейнера, если экран сам контейнер; иначе пусто
  * @property parentContainer полное имя ViewModel контейнера, данные которого нужны экрану; иначе пусто
+ * @property uses полные имена классов, из которых собран экран: ViewModel и свой класс экрана. У маршрута в другую
+ * Activity пусто
  */
 @StrataDaggerGeneratedApi
@@ -29,3 +31,4 @@ public annotation class ModuleIndex(
     val ownContainer: String,
     val parentContainer: String,
+    val uses: Array<String>,
 )
```
`InjectedClass.kt`:
```kotlin
package io.github.nakulov.strata.dagger.ksp.injected

// Класс с @Inject, который должен использовать экран: name — полное имя. viewModel — полное имя ViewModel своего класса
// экрана; у самой ViewModel пусто.
internal data class InjectedClass(
    val name: String,
    val viewModel: String,
)
```
`OwnInjectedClasses.kt`:
```kotlin
package io.github.nakulov.strata.dagger.ksp.injected

import com.google.devtools.ksp.processing.CodeGenerator
import com.google.devtools.ksp.processing.Dependencies
import com.google.devtools.ksp.processing.Resolver
import com.google.devtools.ksp.symbol.KSClassDeclaration
import com.squareup.kotlinpoet.ClassName
import com.squareup.kotlinpoet.ksp.toClassName
import com.squareup.kotlinpoet.ksp.writeTo
import io.github.nakulov.strata.dagger.ksp.code.createInjectedIndexFile
import io.github.nakulov.strata.dagger.ksp.entry.CustomScreenTypesReader
import io.github.nakulov.strata.dagger.ksp.symbol.StrataTypes

// ViewModel и свои классы экранов с @Inject из самого модуля. Объявление может лежать в другом модуле, поэтому модуль
// их только записывает в указатели, а сверяет приложение.
internal class OwnInjectedClasses(
    private val codeGenerator: CodeGenerator,
) {

    private val viewModelFinder = InjectedClassFinder(StrataTypes.VIEW_MODEL)
    private val screenBases = listOf(StrataTypes.INJECTED_SCREEN, StrataTypes.INJECTED_CONTAINER_SCREEN)
    private val found = mutableSetOf<InjectedClass>()

    // Вызывается в каждом проходе: базовый класс мог создать другой процессор, тогда наследник виден только теперь.
    fun update(resolver: Resolver) {
        viewModelFinder.find(resolver)
            .forEach { viewModel -> add(viewModel, viewModel = null) }
        screenBases.forEach { base -> updateScreens(resolver, base) }
    }

    private fun updateScreens(resolver: Resolver, base: String) {
        val typesReader = CustomScreenTypesReader(base)
        InjectedClassFinder(base).find(resolver)
            .forEach { screen ->
                // Тип ещё не найден — класс запишется на следующем проходе: указатель создают один раз.
                typesReader.read(screen.asStarProjectedType())
                    ?.let { types -> add(screen, types.viewModel) }
            }
    }

    private fun add(declaration: KSClassDeclaration, viewModel: ClassName?) {
        val className = declaration.toClassName()
        val injected = InjectedClass(name = className.canonicalName, viewModel = viewModel?.canonicalName.orEmpty())
        if (found.add(injected)) {
            // aggregating: приложение сверяет классы при каждой правке, а KSP при пересборке показывает только
            // изменённые файлы и те, от которых зависят такие указатели.
            val source = requireNotNull(declaration.containingFile)
            val dependencies = Dependencies(aggregating = true, source)
            createInjectedIndexFile(className, viewModel).writeTo(codeGenerator, dependencies)
        }
    }
}
```
`IndexFile.kt`:
```diff
@@ -3,6 +3,8 @@ package io.github.nakulov.strata.dagger.ksp.code
 import com.squareup.kotlinpoet.AnnotationSpec
 import com.squareup.kotlinpoet.ClassName
+import com.squareup.kotlinpoet.CodeBlock
 import com.squareup.kotlinpoet.FileSpec
 import com.squareup.kotlinpoet.TypeSpec
+import com.squareup.kotlinpoet.joinToCode
 import io.github.nakulov.strata.dagger.ksp.route.RouteEntry
 
@@ -12,6 +14,11 @@ private const val MODULE_FORMAT = "module = %T::class"
 private const val ENTRY_FORMAT = "entry = %S"
 
-// Указатель на модуль экрана: по нему модуль находит приложение.
-internal fun createIndexFile(module: ClassName, routeEntry: RouteEntry): FileSpec {
+// Указатель на модуль экрана: по нему модуль находит приложение. uses — классы, из которых собран экран.
+internal fun createIndexFile(
+    module: ClassName,
+    routeEntry: RouteEntry,
+    uses: List<ClassName>,
+): FileSpec {
+    val usedNames = uses.map { used -> CodeBlock.of(format = "%S", used.canonicalName) }
     val annotation = AnnotationSpec.builder(StrataNames.moduleIndex)
         .addMember(MODULE_FORMAT, module)
@@ -21,4 +28,5 @@ internal fun createIndexFile(module: ClassName, routeEntry: RouteEntry): FileSpe
         .addMember(format = "ownContainer = %S", getContainerName(routeEntry.ownContainer))
         .addMember(format = "parentContainer = %S", getContainerName(routeEntry.parentContainer))
+        .addMember(usedNames.joinToCode(prefix = "uses = [", suffix = "]"))
         .build()
     return createFile(module, annotation)
@@ -46,8 +54,17 @@ internal fun createContractIndexFile(
 }
 
-// Пакет у всех указателей один, поэтому имя — из полного имени модуля. Подчёркивание удваивается, чтобы a.b_c и a_b.c
-// не дали одно имя.
-private fun createFile(module: ClassName, annotation: AnnotationSpec): FileSpec {
-    val name = module.canonicalName
+// Указатель на класс с @Inject: viewModel — ViewModel своего класса экрана, у самой ViewModel пусто.
+internal fun createInjectedIndexFile(injected: ClassName, viewModel: ClassName?): FileSpec {
+    val annotation = AnnotationSpec.builder(StrataNames.injectedIndex)
+        .addMember(format = "name = %S", injected.canonicalName)
+        .addMember(format = "viewModel = %S", viewModel?.canonicalName.orEmpty())
+        .build()
+    return createFile(injected, annotation)
+}
+
+// Пакет у всех указателей один, поэтому имя — из полного имени класса, на который он указывает. Подчёркивание
+// удваивается, чтобы a.b_c и a_b.c не дали одно имя.
+private fun createFile(target: ClassName, annotation: AnnotationSpec): FileSpec {
+    val name = target.canonicalName
         .replace(WORD_SEPARATOR, WORD_SEPARATOR + WORD_SEPARATOR)
         .replace(PACKAGE_SEPARATOR, WORD_SEPARATOR)
```
`StrataNames.kt`:
```diff
@@ -28,4 +28,5 @@ internal object StrataNames {
     val moduleIndex = ClassName(INDEX_PACKAGE, "ModuleIndex")
     val contractIndex = ClassName(INDEX_PACKAGE, "ContractIndex")
+    val injectedIndex = ClassName(INDEX_PACKAGE, "InjectedIndex")
     val mainStack = ClassName(DAGGER_STACK, "MainStack")
     val stackFactory = ClassName(DAGGER_STACK, "StackFactory")
```
`ScreenContent.kt`:
```diff
@@ -2,4 +2,5 @@ package io.github.nakulov.strata.dagger.ksp.entry
 
 import com.squareup.kotlinpoet.ClassName
+import com.squareup.kotlinpoet.ParameterizedTypeName
 import com.squareup.kotlinpoet.TypeName
 
@@ -10,9 +11,16 @@ internal sealed interface ScreenContent {
     val router: TypeName
 
+    // Классы, которые объявление использует: приложение не считает их забытыми.
+    val uses: List<ClassName>
+
     data class Parts(
         val view: TypeName,
         override val viewModel: ClassName,
         override val router: TypeName,
-    ) : ScreenContent
+    ) : ScreenContent {
+
+        override val uses: List<ClassName>
+            get() = listOf(viewModel)
+    }
 
     data class Custom(
@@ -20,4 +28,9 @@ internal sealed interface ScreenContent {
         override val viewModel: ClassName,
         override val router: TypeName,
-    ) : ScreenContent
+    ) : ScreenContent {
+
+        // Объявление называет экран вместе с параметрами типа, а сравниваются классы.
+        override val uses: List<ClassName>
+            get() = listOf(viewModel, (screen as? ParameterizedTypeName)?.rawType ?: screen as ClassName)
+    }
 }
```
`ScreenEntryProcessor.kt`:
```diff
@@ -9,4 +9,5 @@ import com.google.devtools.ksp.symbol.KSAnnotated
 import com.google.devtools.ksp.symbol.KSClassDeclaration
 import com.google.devtools.ksp.symbol.KSPropertyDeclaration
+import com.squareup.kotlinpoet.ClassName
 import com.squareup.kotlinpoet.FileSpec
 import com.squareup.kotlinpoet.ksp.writeTo
@@ -25,4 +26,5 @@ import io.github.nakulov.strata.dagger.ksp.forgotten.ForgottenClasses
 import io.github.nakulov.strata.dagger.ksp.index.IndexedModules
 import io.github.nakulov.strata.dagger.ksp.index.IndexedScreen
+import io.github.nakulov.strata.dagger.ksp.injected.OwnInjectedClasses
 import io.github.nakulov.strata.dagger.ksp.route.RouteEntry
 import io.github.nakulov.strata.dagger.ksp.stack.StackModulesEntries
@@ -48,4 +50,5 @@ internal class ScreenEntryProcessor(
     private val ownDeclarations = OwnDeclarations(logger)
     private val forgottenClasses = ForgottenClasses(codeGenerator, logger)
+    private val ownInjectedClasses = OwnInjectedClasses(codeGenerator)
     private val contractEntries = ContractEntries(
         codeGenerator,
@@ -76,4 +79,5 @@ internal class ScreenEntryProcessor(
             unresolvedStacks.associateWith { _ -> UNRESOLVED_STACK }
         ownDeclarations.updateDuplicates(resolver)
+        ownInjectedClasses.update(resolver)
         areEntriesRead = unresolvedEntries.isEmpty()
         if (areEntriesRead) {
@@ -144,4 +148,5 @@ internal class ScreenEntryProcessor(
     private fun generate(property: KSPropertyDeclaration, entry: ScreenEntryModel) {
         val names = EntryNames(entry.property)
+        val content = entry.content
         writeEntry(
             property = property,
@@ -149,6 +154,7 @@ internal class ScreenEntryProcessor(
             names = names,
             routeEntry = entry.routeEntry,
+            uses = content.uses,
         )
-        forgottenClasses.addDeclared(entry.content)
+        forgottenClasses.addDeclared(content)
     }
 
@@ -160,4 +166,5 @@ internal class ScreenEntryProcessor(
             names = names,
             routeEntry = entry.routeEntry,
+            uses = emptyList(),
         )
     }
@@ -168,4 +175,5 @@ internal class ScreenEntryProcessor(
         names: EntryNames,
         routeEntry: RouteEntry,
+        uses: List<ClassName>,
     ) {
         // aggregating: объявление читается при каждой правке модуля. Иначе после правки одного @Component KSP не
@@ -174,5 +182,10 @@ internal class ScreenEntryProcessor(
         val dependencies = Dependencies(aggregating = true, source)
         file.writeTo(codeGenerator, dependencies)
-        createIndexFile(names.module, routeEntry).writeTo(codeGenerator, dependencies)
+        val indexFile = createIndexFile(
+            names.module,
+            routeEntry,
+            uses,
+        )
+        indexFile.writeTo(codeGenerator, dependencies)
         ownScreens += IndexedScreen(module = names.module, routeEntry = routeEntry)
         ownDeclarations.add(routeEntry.declared)
```
`strata.generated.gradle.kts`:
```diff
@@ -49,4 +49,6 @@ pluginManager.withPlugin(/* id = */ "org.jetbrains.kotlinx.kover") {
                         "*StackComponent\$*",
                         "*StackModules",
+                        // Указатели на модули и классы: имя — из имени класса, пакет у всех один.
+                        "io.github.nakulov.strata.dagger.index.*",
                     )
                 }
```
- [x] 3. Запустить `./gradlew :strata-dagger:updateLegacyAbi` — `BUILD SUCCESSFUL`; в обоих `strata-dagger.api` добавились `InjectedIndex` и `ModuleIndex.uses ()`, ничего не удалено
- [x] 4. Запустить `./gradlew :strata-dagger-ksp:test --tests '*OwnInjectedClassesSpec*' --tests '*ScreenEntryProcessorSpec*'` — `BUILD SUCCESSFUL`
- [x] 5. Запустить `./gradlew :strata-dagger:check :strata-dagger-ksp:check` — `BUILD SUCCESSFUL`
- [x] 6. Коммит — тест и код вместе

### Приёмка
- [x] Запустить `./gradlew :strata-dagger:check :strata-dagger-ksp:check :sample:dagger:orders:check :sample:dagger:payment:check :sample:dagger:app-desktop:check` — `BUILD SUCCESSFUL`: указатели не снизили покрытие модулей магазина
- [x] Что даёт этот PR — проверено: указатель есть у каждой ViewModel и своего класса экрана с `@Inject`
- [x] Крайние случаи обработаны: базовый класс создаёт другой процессор — указатель появляется на следующем проходе

## PR 4: О неиспользуемой ViewModel предупреждает приложение
**Объём:** `strata-dagger-ksp` — сверка в приложении вместо ошибки в модуле; `strata-dagger-gradle-test` — пересборка; 14 файлов, ещё 9 удалены

### Задача 6: Сверка классов с `@Inject` в приложении
- Создать: `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/injected/FindUnusedMessages.kt` — вход: `findUnusedMessages(injected, used): List<String>`
- Изменить: `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/injected/OwnInjectedClasses.kt:18` — отдаёт найденные классы
- Изменить: `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/index/IndexedModules.kt:2`, `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/index/IndexReader.kt:4,20` — классы подключённых модулей
- Изменить: `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/app/AppGenerator.kt:7,33,51,57,75` — предупреждение на компоненте с `@StrataApp`
- Изменить: `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/ScreenEntryProcessor.kt:23,49,58,80,102,126,142,156,190`, `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/entry/EntryReading.kt:15`, `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/entry/ScreenEntryReader.kt:77` — прежняя проверка убрана
- Удалить: `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/forgotten/ForgottenClasses.kt`, `ForgottenScreens.kt`, `ForgottenViewModels.kt` в той же папке; `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/injected/InjectedClasses.kt`; `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/code/ClassesFile.kt`
- Удалить: `strata-dagger-ksp/src/test/kotlin/io/github/nakulov/strata/dagger/ksp/forgotten/ForgottenScreensSpec.kt`, `ForgottenScreensSpecData.kt`, `ForgottenViewModelsSpec.kt`, `ForgottenViewModelsSpecData.kt` в той же папке
- Изменить: `strata-dagger-ksp/src/test/kotlin/io/github/nakulov/strata/dagger/ksp/fixture/CompileEntry.kt:15,79` — спеки видят предупреждения процессоров
- Создать: `strata-dagger-ksp/src/test/kotlin/io/github/nakulov/strata/dagger/ksp/injected/FindUnusedMessagesSpec.kt`, `strata-dagger-ksp/src/test/kotlin/io/github/nakulov/strata/dagger/ksp/injected/FindUnusedMessagesSpecData.kt`
- Изменить: `strata-dagger-gradle-test/src/test/kotlin/io/github/nakulov/strata/dagger/gradle/test/UserProject.kt:14,80`, `UserProjectSpec.kt:102`, `UserProjectSpecData.kt:48,283,319,376` в той же папке — пересборка без `clean`

- [x] 1. Падающий тест: модуль без объявления собирается молча, предупреждает приложение

`FindUnusedMessagesSpec.kt`:
```kotlin
package io.github.nakulov.strata.dagger.ksp.injected

import io.github.nakulov.kotestkit.TestOptions
import io.github.nakulov.kotestkit.case
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.kotestkit.withGivens
import io.github.nakulov.strata.dagger.ksp.SCREEN_CODE
import io.github.nakulov.strata.dagger.ksp.fixture.compileEntry
import io.github.nakulov.strata.dagger.ksp.fixture.compileWithLibrary
import io.github.nakulov.strata.dagger.ksp.makeCompiled
import io.kotest.core.spec.style.BehaviorSpec

class FindUnusedMessagesSpec : BehaviorSpec({
    // Модуль с ViewModel и своим классом экрана без объявлений: один на все случаи, приложение его не меняет.
    val library = compileEntry(SCREEN_CODE, makeUndeclaredLibrary())

    // Объявить экран может другой модуль, поэтому сам модуль собирается молча.
    shouldReturnTest(expected = makeCompiled(), options = TestOptions(name = "модуль без объявлений")) {
        library.outcome
    }

    withGivens(
        nameFn = { case -> "классы подключённого модуля: ${case.arg1}" },
        // Об экране сообщение одно: о его ViewModel второго нет.
        case(
            arg1 = "никто не использует",
            arg2 = makeApp(),
            arg3 = makeUnusedLibraryWarnings(),
        ),
        case(
            arg1 = "объявило приложение",
            arg2 = makeDeclaringApp(),
            arg3 = makeCompiled(),
        ),
    ) { _, app, expected ->
        shouldReturnTest(expected) { compileWithLibrary(library, app).outcome }
    }

    withGivens(
        nameFn = { case -> "классы самого приложения: ${case.arg1}" },
        case(
            arg1 = "ViewModel никто не использует",
            arg2 = makeApp(code = ITEM_VIEW_MODEL),
            arg3 = makeItemWarning(),
        ),
        case(
            arg1 = "ViewModel с jakarta.inject.Inject никто не использует",
            arg2 = makeApp(code = JAKARTA_VIEW_MODEL),
            arg3 = makeItemWarning(),
        ),
        case(
            arg1 = "ViewModel внутри объекта никто не использует",
            arg2 = makeApp(code = "object Item { $ITEM_VIEW_MODEL }"),
            arg3 = makeItemWarning(),
        ),
        // Такая ViewModel найдена только на втором проходе, когда граф приложения уже собран.
        case(
            arg1 = "базовый класс ViewModel создаёт другой процессор",
            arg2 = makeApp(code = GENERATED_BASE_VIEW_MODEL),
            arg3 = makeItemWarning(),
        ),
        case(
            arg1 = "ViewModel без @Inject",
            arg2 = makeApp(code = MANUAL_VIEW_MODEL),
            arg3 = makeCompiled(),
        ),
        case(
            arg1 = "базовый класс экрана — abstract",
            arg2 = makeApp(code = ABSTRACT_SCREEN),
            arg3 = makeCompiled(),
        ),
        case(
            arg1 = "контейнер никто не использует",
            arg2 = makeApp(code = CONTAINER),
            arg3 = makeContainerWarning(),
        ),
    ) { _, app, expected ->
        shouldReturnTest(expected) { compileEntry(SCREEN_CODE, app).outcome }
    }
})
```
`FindUnusedMessagesSpecData.kt`:
```kotlin
package io.github.nakulov.strata.dagger.ksp.injected

import io.github.nakulov.strata.dagger.ksp.COMPILED
import io.github.nakulov.strata.dagger.ksp.CONTAINER_CODE
import io.github.nakulov.strata.dagger.ksp.HOME_VIEW_CODE
import io.github.nakulov.strata.dagger.ksp.VIEW_MODEL_CODE

private const val BASE_CLASS = "Если это базовый класс, убери @Inject"
private const val VIEW_MODEL_ADVICE = "никто не использует: добавь @ScreenEntry или @ActivityEntry. $BASE_CLASS"
private const val SCREEN_ADVICE = "никто не использует: добавь @ScreenEntry. $BASE_CLASS"
private const val SCREEN_PARTS = "parts: ScreenParts<SearchView, SearchViewModel, SearchRouter>"
private const val SCREEN_BASE =
    "InjectedScreen<SearchViewState, NoEvents, NoActions, SearchRouter, SearchViewModel>(SearchViewModel::class, parts)"
private const val VIEW_MODEL_BODY = """{
            override val viewState: StateFlow<SearchViewState> = MutableStateFlow(SearchViewState())
            override val actions: NoActions = NoActions
        }"""

const val ITEM_VIEW_MODEL = "class ItemViewModel @Inject constructor() : BaseViewModel()"
const val JAKARTA_VIEW_MODEL = "class ItemViewModel @jakarta.inject.Inject constructor() : BaseViewModel()"
const val MANUAL_VIEW_MODEL = "class ItemViewModel : BaseViewModel()"
const val GENERATED_BASE_VIEW_MODEL =
    "class ItemViewModel @Inject constructor() : GeneratedViewModel() $VIEW_MODEL_BODY"
const val ABSTRACT_SCREEN = """
        @ScreenEntry internal val searchEntry = createScreenEntry<SearchRoute, SearchView, SearchViewModel>()
        abstract class SearchScreen($SCREEN_PARTS) : $SCREEN_BASE
        $VIEW_MODEL_CODE"""
const val CONTAINER = """
        $CONTAINER_CODE
        $HOME_VIEW_CODE
        $VIEW_MODEL_CODE"""

fun makeUndeclaredLibrary(): String {
    return makeModuleCode(
        code = """
        class SearchScreen @Inject constructor($SCREEN_PARTS) : $SCREEN_BASE
        $VIEW_MODEL_CODE
        $ITEM_VIEW_MODEL""",
    )
}

fun makeApp(code: String = ""): String {
    return makeModuleCode(
        code = """@StrataApp @Component(modules = [StrataAppModule::class]) interface AppComponent {
            fun stackFactory(): StackFactory<MainStack>
        }
        $code""",
    )
}

fun makeDeclaringApp(): String {
    return makeApp(
        code = """
        object ItemRoute : Route
        @ScreenEntry internal val searchEntry = createCustomScreenEntry<SearchRoute, SearchScreen>()
        @ScreenEntry internal val itemEntry = createScreenEntry<ItemRoute, SearchView, ItemViewModel>()""",
    )
}

// Исходников модуля у приложения нет: предупреждения — на его компоненте.
fun makeUnusedLibraryWarnings(): List<String> {
    return listOf(
        COMPILED,
        "Source0.kt:18: ItemViewModel $VIEW_MODEL_ADVICE",
        "Source0.kt:18: SearchScreen $SCREEN_ADVICE",
    )
}

fun makeItemWarning(): List<String> {
    return listOf(COMPILED, "Source1.kt:18: ItemViewModel $VIEW_MODEL_ADVICE")
}

fun makeContainerWarning(): List<String> {
    return listOf(COMPILED, "Source1.kt:18: HomeScreen $SCREEN_ADVICE")
}

private fun makeModuleCode(code: String): String {
    return """
        package search

        import androidx.compose.runtime.Composable
        import dagger.Component
        import io.github.nakulov.strata.dagger.app.StrataApp
        import io.github.nakulov.strata.dagger.container.*
        import io.github.nakulov.strata.dagger.entry.*
        import io.github.nakulov.strata.dagger.screen.*
        import io.github.nakulov.strata.dagger.stack.*
        import io.github.nakulov.strata.navigation.Route
        import io.github.nakulov.strata.navigation.screen.ContainerScope
        import io.github.nakulov.strata.screen.news.*
        import io.github.nakulov.strata.screen.view.*
        import io.github.nakulov.strata.screen.viewmodel.StrataViewModel
        import javax.inject.Inject
        import kotlinx.coroutines.flow.*

        $code

        abstract class BaseViewModel : StrataViewModel<SearchViewState, NoEvents, NoActions, SearchRouter>(
            features = emptyList(),
            eventClass = NoEvents::class,
        ) $VIEW_MODEL_BODY
    """
}
```
`CompileEntry.kt`:
```diff
@@ -15,4 +15,5 @@ import java.io.File
 
 private const val ERROR_PREFIX = "e: "
+private const val KSP_WARNING_PREFIX = "w: [ksp] "
 private const val SOURCES_DIR = "/sources/"
 private const val ANDROID_CLASSPATH = "strata.androidClasspath"
@@ -79,5 +80,5 @@ private fun compile(
     val exitCode = result.exitCode
     return CompiledEntry(
-        outcome = listOf(exitCode.name) + result.findErrors(),
+        outcome = listOf(exitCode.name) + result.findProblems(),
         files,
         classpath = classpath + result.outputDirectory,
@@ -86,7 +87,13 @@ private fun compile(
 
 @OptIn(ExperimentalCompilerApi::class)
-private fun JvmCompilationResult.findErrors(): List<String> {
+private fun JvmCompilationResult.findProblems(): List<String> {
     return messages.lines()
-        .filter { line -> line.startsWith(ERROR_PREFIX) && line != KSP_FAILED }
+        .filter { line -> isProblem(line) }
         .map { line -> line.substringAfterLast(SOURCES_DIR) }
 }
+
+// Предупреждения — только процессоров: предупреждения компилятора о коде случая спекам не нужны.
+private fun isProblem(line: String): Boolean {
+    val isError = line.startsWith(ERROR_PREFIX) && line != KSP_FAILED
+    return isError || line.startsWith(KSP_WARNING_PREFIX)
+}
```
`UserProject.kt`:
```diff
@@ -14,4 +14,6 @@ private const val APP_PLUGIN = "io.github.nakulov.strata.dagger.app"
 private const val MODULE_PLUGIN = "io.github.nakulov.strata.dagger"
 private const val ERROR_PREFIX = "e: "
+private const val WARNING_PREFIX = "w: "
+private const val UNUSED_TEXT = "никто не использует"
 private const val SOURCES_DIR = "/kotlin/"
 
@@ -80,4 +82,14 @@ internal class UserProject(
     }
 
+    // Собирает проект и возвращает предупреждения о классах, которые никто не использует. Путь папки убран: она у
+    // каждого запуска своя.
+    fun findUnusedWarnings(arguments: List<String>): List<String> {
+        val result = createRunner(arguments).build()
+        return result.output
+            .lines()
+            .filter { line -> line.startsWith(WARNING_PREFIX) && UNUSED_TEXT in line }
+            .map { line -> line.substringAfterLast(SOURCES_DIR) }
+    }
+
     private fun createRunner(arguments: List<String>): GradleRunner {
         val root = getRepositoryRoot()
```
`UserProjectSpec.kt`:
```diff
@@ -102,14 +102,11 @@ class UserProjectSpec : BehaviorSpec({
     }
 
-    withGivens(
-        nameFn = { case -> "пересборка: ${case.arg1}" },
-        case(arg1 = "объявление удалено, ViewModel осталась", arg2 = makeDeletedEntry()),
-        case(arg1 = "повтор без правок", arg2 = emptyMap()),
-    ) { _, sources ->
+    // Экран лежит в search, а предупреждает приложение: его код не меняется.
+    given(name = "пересборка: объявление удалено, ViewModel осталась") {
+        rebuiltProject.replaceSources(makeDeletedEntry())
         `when` {
-            rebuiltProject.replaceSources(sources)
-            val errors = rebuiltProject.findStrataErrors(listOf(DESKTOP_RUN), text = "@ScreenEntry")
+            val warnings = rebuiltProject.findUnusedWarnings(listOf(DESKTOP_RUN))
             then {
-                errors shouldBe makeForgottenViewModel()
+                warnings shouldBe makeUnusedViewModel()
             }
         }
@@ -117,5 +114,5 @@ class UserProjectSpec : BehaviorSpec({
 
     withGivens(
-        nameFn = { case -> "пересборка после ошибки: ${case.arg1}" },
+        nameFn = { case -> "пересборка после предупреждения: ${case.arg1}" },
         case(
             arg1 = "объявление возвращено",
@@ -146,9 +143,4 @@ class UserProjectSpec : BehaviorSpec({
     withGivens(
         nameFn = { case -> "пересборка: ${case.arg1}" },
-        case(
-            arg1 = "объявление удалено, класс экрана остался",
-            arg2 = makeDeletedHistoryEntry(),
-            arg3 = makeForgottenScreen(),
-        ),
         case(
             arg1 = "у класса экрана убран @Inject",
@@ -190,7 +182,7 @@ class UserProjectSpec : BehaviorSpec({
         rebuiltProject.replaceSources(makeDeletedHomeEntry())
         `when` {
-            val errors = rebuiltProject.findStrataErrors(listOf(DESKTOP_RUN), text = "@ScreenEntry")
+            val warnings = rebuiltProject.findUnusedWarnings(listOf(DESKTOP_RUN))
             then {
-                errors shouldBe makeForgottenContainer()
+                warnings shouldBe makeUnusedContainer()
             }
         }
```
`UserProjectSpecData.kt`:
```diff
@@ -48,4 +48,7 @@ private const val HISTORY_SCREEN_PATH = "$HISTORY_SOURCES/main/HistoryScreen.kt"
 // Свойство historyEntry в HISTORY_ENTRY_CODE.
 private const val HISTORY_ENTRY_PLACE = "user/history/HistoryEntry.kt:8"
+
+// Компонент с @StrataApp: на нём стоят сообщения о подключённых модулях.
+private const val APP_COMPONENT_PLACE = "user/app/AppComponent.kt:11"
 private const val HOME_ENTRY_PATH = "home/src/commonMain/kotlin/user/home/HomeEntry.kt"
 private const val APP_SOURCES = "app-desktop/src/main/kotlin/user/app"
@@ -283,5 +286,5 @@ internal fun makeNoAndroidBuild(): UserBuild {
 fun makeAppPluginMissing(): List<String> {
     return listOf(
-        "user/app/AppComponent.kt:11: @StrataApp — только в модуле приложения: подключи к нему плагин " +
+        "$APP_COMPONENT_PLACE: @StrataApp — только в модуле приложения: подключи к нему плагин " +
             "io.github.nakulov.strata.dagger.app",
     )
@@ -319,20 +322,8 @@ fun makeDeletedScreen(): Map<String, String?> {
 }
 
-fun makeForgottenViewModel(): List<String> {
-    return listOf(
-        "user/search/filter/viewmodel/FilterViewModel.kt:12: Экран с FilterViewModel не объявлен: добавь " +
-            "@ScreenEntry с createScreenEntry<…, FilterViewModel>() или createContainerEntry<…, FilterViewModel>()",
-    )
-}
-
-fun makeDeletedHistoryEntry(): Map<String, String?> {
-    return mapOf(HISTORY_ENTRY_PATH to null)
-}
-
-// ViewModel забытого экрана отдельной ошибкой не показана: причина у них одна.
-fun makeForgottenScreen(): List<String> {
+fun makeUnusedViewModel(): List<String> {
     return listOf(
-        "user/history/main/HistoryScreen.kt:13: Экран HistoryScreen не объявлен: добавь @ScreenEntry с " +
-            "createCustomScreenEntry<…, HistoryScreen>(). Если это базовый класс, сделай его abstract",
+        "$APP_COMPONENT_PLACE: FilterViewModel никто не использует: добавь @ScreenEntry или @ActivityEntry. " +
+            "Если это базовый класс, убери @Inject",
     )
 }
@@ -376,8 +367,9 @@ fun makeReturnedHomeEntry(): Map<String, String?> {
 }
 
-fun makeForgottenContainer(): List<String> {
+// О ViewModel забытого контейнера второго предупреждения нет: причина у них одна.
+fun makeUnusedContainer(): List<String> {
     return listOf(
-        "user/home/main/HomeScreen.kt:13: Экран HomeScreen не объявлен: добавь @ScreenEntry с " +
-            "createCustomContainerEntry<…, HomeScreen>(). Если это базовый класс, сделай его abstract",
+        "$APP_COMPONENT_PLACE: HomeScreen никто не использует: добавь @ScreenEntry. Если это базовый класс, " +
+            "убери @Inject",
     )
 }
```
- [x] 2. Запустить `./gradlew :strata-dagger-ksp:test --tests '*FindUnusedMessagesSpec*'` — падает на проверке: «модуль без объявлений» ждёт `[OK]`, получает `COMPILATION_ERROR` и «Экран SearchScreen не объявлен…»
- [x] 3. Минимальный код: удалить девять файлов из списка выше, сверку перенести в приложение

`FindUnusedMessages.kt`:
```kotlin
package io.github.nakulov.strata.dagger.ksp.injected

// Сообщения о классах с @Inject, которых нет ни в одном объявлении приложения. used — полные имена классов из всех
// объявлений. Порядок — по имени: он не зависит от порядка модулей в classpath.
internal fun findUnusedMessages(injected: Set<InjectedClass>, used: Set<String>): List<String> {
    val unused = injected.filterNot { injectedClass -> injectedClass.name in used }
    // Забытый класс экрана и его ViewModel — одна причина, поэтому сообщение только об экране.
    val viewModelsOfUnused = unused.map { injectedClass -> injectedClass.viewModel }
        .toSet()
    return unused.filterNot { injectedClass -> injectedClass.name in viewModelsOfUnused }
        .sortedBy { injectedClass -> injectedClass.name }
        .map { injectedClass -> createMessage(injectedClass) }
}

private fun createMessage(injectedClass: InjectedClass): String {
    val name = injectedClass.name
        .substringAfterLast(delimiter = ".")
    val advice = if (injectedClass.viewModel.isEmpty()) "@ScreenEntry или @ActivityEntry" else "@ScreenEntry"
    return "$name никто не использует: добавь $advice. Если это базовый класс, убери @Inject"
}
```
`OwnInjectedClasses.kt`:
```diff
@@ -18,4 +18,7 @@ internal class OwnInjectedClasses(
 ) {
 
+    val classes: Set<InjectedClass>
+        get() = found.toSet()
+
     private val viewModelFinder = InjectedClassFinder(StrataTypes.VIEW_MODEL)
     private val screenBases = listOf(StrataTypes.INJECTED_SCREEN, StrataTypes.INJECTED_CONTAINER_SCREEN)
```
`IndexedModules.kt`:
```diff
@@ -2,10 +2,14 @@ package io.github.nakulov.strata.dagger.ksp.index
 
 import io.github.nakulov.strata.dagger.ksp.duplicate.Declared
+import io.github.nakulov.strata.dagger.ksp.injected.InjectedClass
 import io.github.nakulov.strata.dagger.ksp.route.RouteEntry
 
-// Всё, что попадает в приложение само: экраны и контракты.
+// Всё, что приложение знает о модулях: экраны и контракты попадают в него сами, а по классам с @Inject и полным именам
+// использованных классов оно находит забытые.
 internal data class IndexedModules(
     val screens: Set<IndexedScreen>,
     val contracts: Set<IndexedContract>,
+    val injected: Set<InjectedClass>,
+    val used: Set<String>,
 ) {
 
@@ -16,3 +20,12 @@ internal data class IndexedModules(
         get() = routeEntries.map { routeEntry -> routeEntry.declared } +
             contracts.map { contract -> contract.declared }
+
+    operator fun plus(other: IndexedModules): IndexedModules {
+        return IndexedModules(
+            screens = screens + other.screens,
+            contracts = contracts + other.contracts,
+            injected = injected + other.injected,
+            used = used + other.used,
+        )
+    }
 }
```
`IndexReader.kt`:
```diff
@@ -4,8 +4,10 @@ import com.google.devtools.ksp.KspExperimental
 import com.google.devtools.ksp.processing.Resolver
 import com.google.devtools.ksp.symbol.KSAnnotation
+import com.google.devtools.ksp.symbol.KSDeclaration
 import com.google.devtools.ksp.symbol.KSType
 import com.squareup.kotlinpoet.ClassName
 import com.squareup.kotlinpoet.ksp.toClassName
 import io.github.nakulov.strata.dagger.ksp.code.StrataNames
+import io.github.nakulov.strata.dagger.ksp.injected.InjectedClass
 import io.github.nakulov.strata.dagger.ksp.route.RouteEntry
 import io.github.nakulov.strata.dagger.ksp.symbol.findAnnotation
@@ -14,5 +16,5 @@ import io.github.nakulov.strata.dagger.ksp.symbol.getArgument
 private const val PACKAGE_SEPARATOR = "."
 
-// Находит экраны и контракты по указателям подключённых модулей.
+// Находит экраны, контракты и классы с @Inject по указателям подключённых модулей.
 internal class IndexReader {
 
@@ -20,15 +22,33 @@ internal class IndexReader {
     @OptIn(KspExperimental::class)
     fun read(resolver: Resolver): IndexedModules {
-        val moduleIndex = StrataNames.moduleIndex
-        val contractIndex = StrataNames.contractIndex
         val indexes = resolver.getDeclarationsFromPackage(StrataNames.INDEX_PACKAGE)
             .toList()
+        val screens = findAnnotations(indexes, StrataNames.moduleIndex)
         return IndexedModules(
-            screens = indexes.mapNotNull { index -> index.findAnnotation(moduleIndex.canonicalName) }
-                .map { annotation -> readScreen(annotation) }
+            screens = screens.map { annotation -> readScreen(annotation) }
                 .toSet(),
-            contracts = indexes.mapNotNull { index -> index.findAnnotation(contractIndex.canonicalName) }
+            contracts = findAnnotations(indexes, StrataNames.contractIndex)
                 .map { annotation -> readContract(annotation) }
                 .toSet(),
+            injected = findAnnotations(indexes, StrataNames.injectedIndex)
+                .map { annotation -> readInjected(annotation) }
+                .toSet(),
+            used = screens.flatMap { annotation -> readUses(annotation) }
+                .toSet(),
+        )
+    }
+
+    private fun findAnnotations(indexes: List<KSDeclaration>, name: ClassName): List<KSAnnotation> {
+        return indexes.mapNotNull { index -> index.findAnnotation(name.canonicalName) }
+    }
+
+    private fun readUses(annotation: KSAnnotation): List<String> {
+        return (annotation.getArgument(name = "uses") as List<*>).filterIsInstance<String>()
+    }
+
+    private fun readInjected(annotation: KSAnnotation): InjectedClass {
+        return InjectedClass(
+            name = annotation.getArgument(name = "name") as String,
+            viewModel = annotation.getArgument(name = "viewModel") as String,
         )
     }
```
`AppGenerator.kt`:
```diff
@@ -7,4 +7,5 @@ import com.google.devtools.ksp.processing.KSPLogger
 import com.google.devtools.ksp.processing.Resolver
 import com.google.devtools.ksp.symbol.KSClassDeclaration
+import com.google.devtools.ksp.symbol.KSName
 import com.squareup.kotlinpoet.ksp.writeTo
 import io.github.nakulov.strata.dagger.ksp.code.AppStack
@@ -15,4 +16,5 @@ import io.github.nakulov.strata.dagger.ksp.duplicate.findDuplicates
 import io.github.nakulov.strata.dagger.ksp.index.IndexReader
 import io.github.nakulov.strata.dagger.ksp.index.IndexedModules
+import io.github.nakulov.strata.dagger.ksp.injected.findUnusedMessages
 import io.github.nakulov.strata.dagger.ksp.route.RouteEntry
 
@@ -33,4 +35,9 @@ internal class AppGenerator(
     private val indexReader = IndexReader()
 
+    // Компонент, на котором стоят сообщения о подключённых модулях, и сами эти модули.
+    private var checkedApp: KSClassDeclaration? = null
+    private var checkedAppName: KSName? = null
+    private var connectedModules: IndexedModules? = null
+
     // own — экраны и контракты самого приложения: их указатели созданы в этой же сборке, и KSP показал бы их не сразу.
     fun generate(
@@ -51,4 +58,18 @@ internal class AppGenerator(
     }
 
+    // Вызывается в каждом проходе: компонент из прошлого прохода KSP показать уже не может и падает, даже если спросить
+    // только его имя. Поэтому имя запомнено заранее.
+    fun updateChecked(resolver: Resolver) {
+        checkedApp = checkedAppName?.let { name -> resolver.getClassDeclarationByName(name) }
+    }
+
+    // Вызывается в конце: класс приложения, чью базу создаёт другой процессор, виден только после сборки графа.
+    // Предупреждение, а не ошибка: ViewModel из commonMain может использовать приложение только одной платформы.
+    fun reportUnused(own: IndexedModules) {
+        val app = checkedApp ?: return
+        val all = connectedModules?.plus(own) ?: return
+        findUnusedMessages(all.injected, all.used).forEach { message -> logger.warn(message, app) }
+    }
+
     private fun generateApps(
         resolver: Resolver,
@@ -57,12 +78,9 @@ internal class AppGenerator(
     ) {
         val indexed = indexReader.read(resolver)
-        val connected = IndexedModules(
+        val connected = indexed.copy(
             screens = indexed.screens - own.screens,
             contracts = indexed.contracts - own.contracts,
         )
-        val all = IndexedModules(
-            screens = connected.screens + own.screens,
-            contracts = connected.contracts + own.contracts,
-        )
+        val all = connected + own
         val stacks = createAppStacks(resolver, all.screens)
         val stackMessages = findStackMessages(
@@ -75,4 +93,8 @@ internal class AppGenerator(
         // причина одна.
         messages.forEach { message -> logger.error(message, apps.first()) }
+        val firstApp = apps.first()
+        checkedApp = firstApp
+        checkedAppName = firstApp.qualifiedName
+        connectedModules = connected
         apps.groupBy { app -> getPackage(app) }
             .forEach { (packageName, samePackage) ->
```
`EntryReading.kt`:
```diff
@@ -15,9 +15,7 @@ internal sealed interface EntryReading {
     data object Unresolved : EntryReading
 
-    // В объявлении ошибки: messages — все сразу, чтобы не исправлять их по одной за сборку. content — чтобы не назвать
-    // его классы ещё и необъявленными; null — аннотация стоит не на объявлении экрана.
+    // В объявлении ошибки: messages — все сразу, чтобы не исправлять их по одной за сборку.
     data class Rejected(
         val messages: List<String>,
-        val content: ScreenContent? = null,
     ) : EntryReading
 }
```
`ScreenEntryReader.kt`:
```diff
@@ -77,5 +77,5 @@ internal class ScreenEntryReader {
             EntryReading.Ready(entry = entry)
         } else {
-            EntryReading.Rejected(messages = messages, content = reading.content)
+            EntryReading.Rejected(messages = messages)
         }
     }
```
`ScreenEntryProcessor.kt`:
```diff
@@ -23,5 +23,4 @@ import io.github.nakulov.strata.dagger.ksp.entry.EntryReading
 import io.github.nakulov.strata.dagger.ksp.entry.ScreenEntryModel
 import io.github.nakulov.strata.dagger.ksp.entry.ScreenEntryReader
-import io.github.nakulov.strata.dagger.ksp.forgotten.ForgottenClasses
 import io.github.nakulov.strata.dagger.ksp.index.IndexedModules
 import io.github.nakulov.strata.dagger.ksp.index.IndexedScreen
@@ -49,5 +48,4 @@ internal class ScreenEntryProcessor(
     )
     private val ownDeclarations = OwnDeclarations(logger)
-    private val forgottenClasses = ForgottenClasses(codeGenerator, logger)
     private val ownInjectedClasses = OwnInjectedClasses(codeGenerator)
     private val contractEntries = ContractEntries(
@@ -58,5 +56,7 @@ internal class ScreenEntryProcessor(
     private val stackModulesEntries = StackModulesEntries(codeGenerator, logger)
     private val ownScreens = mutableSetOf<IndexedScreen>()
-    private var areEntriesRead = false
+
+    // Полные имена классов из объявлений модуля.
+    private val usedClasses = mutableSetOf<String>()
 
     // Объявления экранов последнего прохода, у которых тип ещё не найден.
@@ -80,8 +80,5 @@ internal class ScreenEntryProcessor(
         ownDeclarations.updateDuplicates(resolver)
         ownInjectedClasses.update(resolver)
-        areEntriesRead = unresolvedEntries.isEmpty()
-        if (areEntriesRead) {
-            forgottenClasses.generateFiles()
-        }
+        appGenerator.updateChecked(resolver)
         val apps = resolver.getSymbolsWithAnnotation(STRATA_APP)
             .filterIsInstance<KSClassDeclaration>()
@@ -92,5 +89,5 @@ internal class ScreenEntryProcessor(
                 resolver,
                 apps,
-                own = IndexedModules(screens = ownScreens, contracts = contractEntries.contracts),
+                own = getOwnModules(),
             )
             emptyList()
@@ -102,20 +99,21 @@ internal class ScreenEntryProcessor(
     // Без этой ошибки пользователь увидел бы только сообщение Dagger, что StrataAppModule не найден.
     override fun finish() {
-        reportModule()
+        ownDeclarations.reportDuplicates()
         blockingEntries.forEach { (entry, message) -> logger.error(message, entry) }
+        appGenerator.reportUnused(getOwnModules())
     }
 
-    // Вместо finish, когда ошибка уже есть: остальные ошибки модуля показываем за ту же сборку.
-    override fun onError() {
-        reportModule()
+    private fun getOwnModules(): IndexedModules {
+        return IndexedModules(
+            screens = ownScreens,
+            contracts = contractEntries.contracts,
+            injected = ownInjectedClasses.classes,
+            used = usedClasses,
+        )
     }
 
-    // Проверки всего модуля — в конце: раньше прочитаны ещё не все объявления.
-    private fun reportModule() {
+    // Вместо finish, когда ошибка уже есть: остальные ошибки модуля показываем за ту же сборку.
+    override fun onError() {
         ownDeclarations.reportDuplicates()
-        // Объявление, тип которого не нашёлся, могло назвать любой класс: пока его не исправят, о забытых молчим.
-        if (areEntriesRead) {
-            forgottenClasses.report()
-        }
     }
 
@@ -126,5 +124,4 @@ internal class ScreenEntryProcessor(
             .associateWith { property -> reader.read(property) }
         readings.forEach { (property, reading) -> applyReading(property, reading) }
-        forgottenClasses.updateInjected(resolver)
         unresolvedEntries = readings.filterValues { reading -> reading == EntryReading.Unresolved }
             .keys
@@ -142,5 +139,4 @@ internal class ScreenEntryProcessor(
 
     private fun reject(property: KSPropertyDeclaration, reading: EntryReading.Rejected) {
-        reading.content?.let { content -> forgottenClasses.addDeclared(content) }
         reading.messages.forEach { message -> logger.error(message, property) }
     }
@@ -156,5 +152,4 @@ internal class ScreenEntryProcessor(
             uses = content.uses,
         )
-        forgottenClasses.addDeclared(content)
     }
 
@@ -190,4 +185,5 @@ internal class ScreenEntryProcessor(
         ownScreens += IndexedScreen(module = names.module, routeEntry = routeEntry)
         ownDeclarations.add(routeEntry.declared)
+        usedClasses += uses.map { used -> used.canonicalName }
     }
 }
```
- [x] 4. Запустить `./gradlew :strata-dagger-ksp:test --tests '*FindUnusedMessagesSpec*'` — `BUILD SUCCESSFUL`
- [x] 5. Запустить `./gradlew :strata-dagger-ksp:check :strata-dagger-gradle-test:check` — `BUILD SUCCESSFUL`
- [x] 6. Коммит — тест и код вместе

### Приёмка
- [x] Запустить `./gradlew :strata-dagger-ksp:check :strata-dagger-gradle-test:check` — `BUILD SUCCESSFUL`
- [x] Что даёт этот PR — проверено: ViewModel можно объявить в другом модуле, забытую называет приложение
- [x] Крайние случаи обработаны: базовый класс создаёт другой процессор; о забытом экране и его ViewModel сообщение одно
- [x] Документация: README `strata-dagger` — в PR 9

## PR 5: Стек помнит свой компонент Dagger
**Объём:** `strata-dagger` — `StackComponent`; `strata-dagger-ksp` — компонент стека наследует его; 10 файлов

### Задача 7: `StackComponent` вместо набора экранов
- Создать: `strata-dagger/src/commonMain/kotlin/io/github/nakulov/strata/dagger/stack/StackComponent.kt` — компонент одного стека; вход: `screens(): Set<ScreenFactory<*>>`
- Изменить: `strata-dagger/src/commonMain/kotlin/io/github/nakulov/strata/dagger/stack/StackFactory.kt:6,33,40,59` — создаёт компонент, а не экраны
- Изменить: `strata-dagger/src/commonMain/kotlin/io/github/nakulov/strata/dagger/stack/StrataStack.kt:1,13,23` — хранит компонент
- Изменить: `strata-dagger/api/android/strata-dagger.api`, `strata-dagger/api/desktop/strata-dagger.api` — порождённые файлы
- Изменить: `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/code/AppFile.kt:11,20,100,112`, `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/code/StrataNames.kt:30` — созданный код
- Изменить: `strata-dagger/src/desktopTest/kotlin/io/github/nakulov/strata/dagger/stack/StackFactorySpecData.kt:3,32` — фабрика из компонента
- Изменить: `strata-dagger-ksp/src/test/kotlin/io/github/nakulov/strata/dagger/ksp/app/AppGeneratorSpecData.kt:64`, `strata-dagger-ksp/src/test/kotlin/io/github/nakulov/strata/dagger/ksp/app/CreateAppStacksSpecData.kt:40` — ожидаемый текст

Рефакторинг: поведение стека прежнее, меняется сигнатура — порядок как у нового кода.

- [x] 1. Тест: прежние проверки под новую сигнатуру

`StackFactorySpecData.kt`:
```diff
@@ -3,4 +3,5 @@ package io.github.nakulov.strata.dagger.stack
 import io.github.nakulov.strata.dagger.StrataDaggerGeneratedApi
 import io.github.nakulov.strata.dagger.graph.SuggestionsStack
+import io.github.nakulov.strata.navigation.screen.ScreenFactory
 
 const val RESULTS_IN_MAIN_MESSAGE =
@@ -32,4 +33,7 @@ fun makeSameNameFactory(): StackFactory<SuggestionsStack> {
 @OptIn(StrataDaggerGeneratedApi::class)
 private fun makeSuggestionsFactory(resultsStacks: List<String>): StackFactory<SuggestionsStack> {
-    return StackFactory(SuggestionsStack::class, mapOf(RESULTS_ROUTE to resultsStacks)) { _ -> emptySet() }
+    val component = object : StackComponent {
+        override fun screens(): Set<ScreenFactory<*>> = emptySet()
+    }
+    return StackFactory(SuggestionsStack::class, mapOf(RESULTS_ROUTE to resultsStacks)) { _ -> component }
 }
```
`AppGeneratorSpecData.kt`:
```diff
@@ -64,13 +64,12 @@ import io.github.nakulov.strata.dagger.StrataDaggerGeneratedApi
 import io.github.nakulov.strata.dagger.stack.MainStack
 import io.github.nakulov.strata.dagger.stack.NoScreensModule
+import io.github.nakulov.strata.dagger.stack.StackComponent
 import io.github.nakulov.strata.dagger.stack.StackFactory
 import io.github.nakulov.strata.dagger.stack.StackLifecycle
 import io.github.nakulov.strata.dagger.stack.StackScope
-import io.github.nakulov.strata.navigation.screen.ScreenFactory
 import kotlin.OptIn
 import kotlin.String
 import kotlin.collections.List
 import kotlin.collections.Map
-import kotlin.collections.Set
 import search.SearchEntryModule
 
@@ -85,5 +84,5 @@ internal object StrataAppModule {
 
   @Provides
-  public fun provideMainStack(components: MainStackComponent.Factory): StackFactory<MainStack> = StackFactory(MainStack::class, stacksByRoute) { lifecycle -> components.create(lifecycle).screens() }
+  public fun provideMainStack(components: MainStackComponent.Factory): StackFactory<MainStack> = StackFactory(MainStack::class, stacksByRoute) { lifecycle -> components.create(lifecycle) }
 }
 
@@ -94,7 +93,5 @@ internal object StrataAppModule {
 ])
 @StackScope
-internal interface MainStackComponent {
-  public fun screens(): Set<ScreenFactory<*>>
-
+internal interface MainStackComponent : StackComponent {
   @Subcomponent.Factory
   public interface Factory {
@@ -115,13 +112,12 @@ import io.github.nakulov.strata.dagger.StrataDaggerGeneratedApi
 import io.github.nakulov.strata.dagger.stack.MainStack
 import io.github.nakulov.strata.dagger.stack.NoScreensModule
+import io.github.nakulov.strata.dagger.stack.StackComponent
 import io.github.nakulov.strata.dagger.stack.StackFactory
 import io.github.nakulov.strata.dagger.stack.StackLifecycle
 import io.github.nakulov.strata.dagger.stack.StackScope
-import io.github.nakulov.strata.navigation.screen.ScreenFactory
 import kotlin.OptIn
 import kotlin.String
 import kotlin.collections.List
 import kotlin.collections.Map
-import kotlin.collections.Set
 import orders.CreateHiddenContractModule
 import orders.CreateOrdersContractModule
@@ -141,5 +137,5 @@ internal object StrataAppModule {
 
   @Provides
-  public fun provideMainStack(components: MainStackComponent.Factory): StackFactory<MainStack> = StackFactory(MainStack::class, stacksByRoute) { lifecycle -> components.create(lifecycle).screens() }
+  public fun provideMainStack(components: MainStackComponent.Factory): StackFactory<MainStack> = StackFactory(MainStack::class, stacksByRoute) { lifecycle -> components.create(lifecycle) }
 }
 
@@ -148,7 +144,5 @@ internal object StrataAppModule {
 ])
 @StackScope
-internal interface MainStackComponent {
-  public fun screens(): Set<ScreenFactory<*>>
-
+internal interface MainStackComponent : StackComponent {
   @Subcomponent.Factory
   public interface Factory {
```
`CreateAppStacksSpecData.kt`:
```diff
@@ -40,13 +40,12 @@ import io.github.nakulov.strata.dagger.StrataDaggerGeneratedApi
 import io.github.nakulov.strata.dagger.stack.MainStack
 import io.github.nakulov.strata.dagger.stack.NoScreensModule
+import io.github.nakulov.strata.dagger.stack.StackComponent
 import io.github.nakulov.strata.dagger.stack.StackFactory
 import io.github.nakulov.strata.dagger.stack.StackLifecycle
 import io.github.nakulov.strata.dagger.stack.StackScope
-import io.github.nakulov.strata.navigation.screen.ScreenFactory
 import kotlin.OptIn
 import kotlin.String
 import kotlin.collections.List
 import kotlin.collections.Map
-import kotlin.collections.Set
 import search.FilterStack
 import search.FilterStackModules
@@ -64,8 +63,8 @@ internal object StrataAppModule {
 
   @Provides
-  public fun provideMainStack(components: MainStackComponent.Factory): StackFactory<MainStack> = StackFactory(MainStack::class, stacksByRoute) { lifecycle -> components.create(lifecycle).screens() }
+  public fun provideMainStack(components: MainStackComponent.Factory): StackFactory<MainStack> = StackFactory(MainStack::class, stacksByRoute) { lifecycle -> components.create(lifecycle) }
 
   @Provides
-  public fun provideFilterStack(components: FilterStackComponent.Factory): StackFactory<FilterStack> = StackFactory(FilterStack::class, stacksByRoute) { lifecycle -> components.create(lifecycle).screens() }
+  public fun provideFilterStack(components: FilterStackComponent.Factory): StackFactory<FilterStack> = StackFactory(FilterStack::class, stacksByRoute) { lifecycle -> components.create(lifecycle) }
 }
 
@@ -75,7 +74,5 @@ internal object StrataAppModule {
 ])
 @StackScope
-internal interface MainStackComponent {
-  public fun screens(): Set<ScreenFactory<*>>
-
+internal interface MainStackComponent : StackComponent {
   @Subcomponent.Factory
   public interface Factory {
@@ -91,7 +88,5 @@ internal interface MainStackComponent {
 ])
 @StackScope
-internal interface FilterStackComponent {
-  public fun screens(): Set<ScreenFactory<*>>
-
+internal interface FilterStackComponent : StackComponent {
   @Subcomponent.Factory
   public interface Factory {
@@ -112,13 +107,12 @@ import io.github.nakulov.strata.dagger.StrataDaggerGeneratedApi
 import io.github.nakulov.strata.dagger.stack.MainStack
 import io.github.nakulov.strata.dagger.stack.NoScreensModule
+import io.github.nakulov.strata.dagger.stack.StackComponent
 import io.github.nakulov.strata.dagger.stack.StackFactory
 import io.github.nakulov.strata.dagger.stack.StackLifecycle
 import io.github.nakulov.strata.dagger.stack.StackScope
-import io.github.nakulov.strata.navigation.screen.ScreenFactory
 import kotlin.OptIn
 import kotlin.String
 import kotlin.collections.List
 import kotlin.collections.Map
-import kotlin.collections.Set
 
 @Module(subcomponents = [
@@ -132,8 +126,8 @@ internal object StrataAppModule {
 
   @Provides
-  public fun provideSearchStacksFilterStack(components: SearchStacksFilterStackComponent.Factory): StackFactory<SearchStacks.Filter> = StackFactory(SearchStacks.Filter::class, stacksByRoute) { lifecycle -> components.create(lifecycle).screens() }
+  public fun provideSearchStacksFilterStack(components: SearchStacksFilterStackComponent.Factory): StackFactory<SearchStacks.Filter> = StackFactory(SearchStacks.Filter::class, stacksByRoute) { lifecycle -> components.create(lifecycle) }
 
   @Provides
-  public fun provideMainStack(components: MainStackComponent.Factory): StackFactory<MainStack> = StackFactory(MainStack::class, stacksByRoute) { lifecycle -> components.create(lifecycle).screens() }
+  public fun provideMainStack(components: MainStackComponent.Factory): StackFactory<MainStack> = StackFactory(MainStack::class, stacksByRoute) { lifecycle -> components.create(lifecycle) }
 }
 
@@ -144,7 +138,5 @@ internal object StrataAppModule {
 ])
 @StackScope
-internal interface SearchStacksFilterStackComponent {
-  public fun screens(): Set<ScreenFactory<*>>
-
+internal interface SearchStacksFilterStackComponent : StackComponent {
   @Subcomponent.Factory
   public interface Factory {
@@ -157,7 +149,5 @@ internal interface SearchStacksFilterStackComponent {
 ])
 @StackScope
-internal interface MainStackComponent {
-  public fun screens(): Set<ScreenFactory<*>>
-
+internal interface MainStackComponent : StackComponent {
   @Subcomponent.Factory
   public interface Factory {
```
- [x] 2. Минимальный код: компонент стека — отдельный тип, стек его хранит

`StackComponent.kt`:
```kotlin
package io.github.nakulov.strata.dagger.stack

import io.github.nakulov.strata.dagger.StrataDaggerGeneratedApi
import io.github.nakulov.strata.navigation.screen.ScreenFactory

/**
 * Компонент Dagger одного стека. От него наследует компонент, который создаёт `strata-dagger-ksp`.
 *
 * ### Как работает
 * Компонент живёт вместе со стеком. Всё, что из него берут, видит одни и те же объекты с [StackScope].
 */
@StrataDaggerGeneratedApi
public interface StackComponent {

    /**
     * Создаёт экраны стека.
     *
     * @return фабрики экранов; пусто, если экранов в стеке нет
     */
    public fun screens(): Set<ScreenFactory<*>>
}
```
`StackFactory.kt`:
```diff
@@ -6,5 +6,4 @@ import androidx.lifecycle.viewmodel.initializer
 import androidx.lifecycle.viewmodel.viewModelFactory
 import io.github.nakulov.strata.dagger.StrataDaggerGeneratedApi
-import io.github.nakulov.strata.navigation.screen.ScreenFactory
 import kotlin.reflect.KClass
 
@@ -33,6 +32,7 @@ private const val STACK_KEY_PREFIX = "strata.dagger.stack."
  * @param stackClass класс стека: по его имени стек находят в хранилище владельца
  * @param stacksByRoute полные имена стеков, в которых объявлен маршрут, по его полному имени
- * @param factoriesFunction создаёт экраны стека; вызывается один раз на стек
+ * @param componentFunction создаёт компонент Dagger стека; вызывается один раз на стек
  */
+@OptIn(StrataDaggerGeneratedApi::class)
 public class StackFactory<STACK : Stack>
 @StrataDaggerGeneratedApi
@@ -40,5 +40,5 @@ public constructor(
     private val stackClass: KClass<STACK>,
     private val stacksByRoute: Map<String, List<String>>,
-    private val factoriesFunction: (StackLifecycle) -> Set<ScreenFactory<*>>,
+    private val componentFunction: (StackLifecycle) -> StackComponent,
 ) {
 
@@ -59,5 +59,4 @@ public constructor(
     }
 
-    @OptIn(StrataDaggerGeneratedApi::class)
     private fun createHolder(): StackHolder {
         val lifecycle = StackLifecycle()
@@ -65,5 +64,5 @@ public constructor(
             .orEmpty()
         val stack = StrataStack(
-            factories = factoriesFunction(lifecycle),
+            component = componentFunction(lifecycle),
             missingRoute = MissingRoute(stackName, stacksByRoute),
         )
```
`StrataStack.kt`:
```diff
@@ -1,5 +1,5 @@
 package io.github.nakulov.strata.dagger.stack
 
-import io.github.nakulov.strata.navigation.screen.ScreenFactory
+import io.github.nakulov.strata.dagger.StrataDaggerGeneratedApi
 import io.github.nakulov.strata.navigation.screen.Screens
 
@@ -13,7 +13,8 @@ import io.github.nakulov.strata.navigation.screen.Screens
  * ```
  */
+@OptIn(StrataDaggerGeneratedApi::class)
 public class StrataStack
 internal constructor(
-    factories: Set<ScreenFactory<*>>,
+    internal val component: StackComponent,
     missingRoute: MissingRoute,
 ) {
@@ -23,5 +24,5 @@ internal constructor(
      */
     public val screens: Screens = Screens(
-        factories,
+        component.screens(),
         missingMessageFunction = { route -> missingRoute.createMessage(route) },
     )
```
`StrataNames.kt`:
```diff
@@ -30,4 +30,5 @@ internal object StrataNames {
     val injectedIndex = ClassName(INDEX_PACKAGE, "InjectedIndex")
     val mainStack = ClassName(DAGGER_STACK, "MainStack")
+    val stackComponent = ClassName(DAGGER_STACK, "StackComponent")
     val stackFactory = ClassName(DAGGER_STACK, "StackFactory")
     val stackLifecycle = ClassName(DAGGER_STACK, "StackLifecycle")
```
`AppFile.kt`:
```diff
@@ -11,6 +11,4 @@ import com.squareup.kotlinpoet.MAP
 import com.squareup.kotlinpoet.ParameterizedTypeName.Companion.parameterizedBy
 import com.squareup.kotlinpoet.PropertySpec
-import com.squareup.kotlinpoet.SET
-import com.squareup.kotlinpoet.STAR
 import com.squareup.kotlinpoet.STRING
 import com.squareup.kotlinpoet.TypeSpec
@@ -20,5 +18,4 @@ import dagger.Provides
 import dagger.Subcomponent
 
-private const val SCREENS = "screens"
 private const val LIFECYCLE = "lifecycle"
 private const val STACKS_BY_ROUTE = "stacksByRoute"
@@ -100,5 +97,5 @@ private fun createStackProvider(stack: AppStack, component: ClassName): FunSpec
         .addStatement(
             format = "return·%T(%T::class,·$STACKS_BY_ROUTE)·{·$LIFECYCLE·->·" +
-                "${EntryNames.COMPONENTS}.${EntryNames.CREATE}($LIFECYCLE).$SCREENS()·}",
+                "${EntryNames.COMPONENTS}.${EntryNames.CREATE}($LIFECYCLE)·}",
             StrataNames.stackFactory,
             stack.stack,
@@ -112,13 +109,10 @@ private fun createStackComponent(component: ClassName, stackModules: List<ClassN
         .addMember(modules)
         .build()
-    val screenFactory = StrataNames.screenFactory
-        .parameterizedBy(STAR)
-    val stackComponent = createSubcomponent(
-        component,
-        subcomponent,
-        result = SCREENS to SET.parameterizedBy(screenFactory),
-    )
     val instances = listOf(LIFECYCLE to StrataNames.stackLifecycle)
-    return stackComponent.addAnnotation(StrataNames.stackScope)
+    return TypeSpec.interfaceBuilder(component)
+        .addModifiers(KModifier.INTERNAL)
+        .addSuperinterface(StrataNames.stackComponent)
+        .addAnnotation(subcomponent)
+        .addAnnotation(StrataNames.stackScope)
         .addType(createFactory(component, instances))
         .build()
```
- [x] 3. Запустить `./gradlew :strata-dagger:updateLegacyAbi` — `BUILD SUCCESSFUL`; в обоих `strata-dagger.api` добавился `StackComponent`, ничего не удалено
- [x] 4. Запустить `./gradlew :strata-dagger:desktopTest --tests '*StackFactorySpec*' :strata-dagger-ksp:test --tests '*AppGeneratorSpec*' --tests '*CreateAppStacksSpec*'` — `BUILD SUCCESSFUL`
- [x] 5. Запустить `./gradlew :strata-dagger:check :strata-dagger-ksp:check` — `BUILD SUCCESSFUL`
- [x] 6. Коммит — тест и код вместе

### Приёмка
- [x] Запустить `./gradlew :strata-dagger:check :strata-dagger-ksp:check :sample:dagger:app-desktop:check :sample:dagger:app-android:assembleDebug` — `BUILD SUCCESSFUL`: магазин собирается с новым созданным кодом
- [x] Что даёт этот PR — проверено: `StrataStack` хранит компонент, экраны стека прежние
- [x] Крайние случаи обработаны: стек без экранов (`StackFactorySpec`)

## PR 6: `InjectedActivity` берёт свои части из `Application`
**Объём:** `strata-dagger` — пакет `activity`; 17 файлов

### Задача 8: Пакет `activity`
- Создать в `strata-dagger/src/androidMain/kotlin/io/github/nakulov/strata/dagger/activity/`: `ActivityEntry.kt` — аннотация; `InjectedActivity.kt` — базовый класс; `InjectedApplication.kt` — откуда Activity берёт граф; `ActivityFactories.kt` — фабрики всех Activity, вход: `getOrCreate(activityClass, owner, paramsSupplier)`; `RetainedActivity.kt` — что переживает поворот; `GetActivityFactories.kt` — поиск графа; `ActivityComponent.kt`, `ActivityComponentFactory.kt`, `ActivityRouterFactory.kt`, `ActivityViewFactory.kt`, `ActivityStackComponent.kt` — типы для созданного кода
- Изменить: `strata-dagger/build.gradle.kts:29,62` — `coroutines-test` в тестах Android, `InjectedActivity` исключена из покрытия
- Изменить: `strata-dagger/api/android/strata-dagger.api` — порождённый файл
- Создать в `strata-dagger/src/androidHostTest/kotlin/io/github/nakulov/strata/dagger/activity/`: `ActivityFactoriesSpec.kt`, `ActivityFactoriesSpecData.kt`, `GetActivityFactoriesSpec.kt`, `RetainedActivitySpec.kt`

- [x] 1. Тест: части прежние у того же владельца, Router и View после поворота новые, порядок закрытия, тексты ошибок

`ActivityFactoriesSpec.kt`:
```kotlin
package io.github.nakulov.strata.dagger.activity

import androidx.activity.ComponentActivity
import io.github.nakulov.kotestkit.TestOptions
import io.github.nakulov.kotestkit.case
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.kotestkit.shouldThrowWithMessageTest
import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.kotestkit.withGivens
import io.github.nakulov.strata.dagger.StrataDaggerGeneratedApi
import io.github.nakulov.strata.dagger.stack.MainStack
import io.github.nakulov.strata.dagger.stack.StackFactory
import io.github.nakulov.strata.dagger.stack.StackLifecycle
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.kotest.matchers.types.beTheSameInstanceAs
import io.mockk.every
import io.mockk.mockk
import io.mockk.slot
import io.mockk.verifySequence
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain

@OptIn(StrataDaggerGeneratedApi::class, ExperimentalCoroutinesApi::class)
class ActivityFactoriesSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    // Стек закрывается отдельной задачей главного потока: диспетчер выполняет её, только когда попросят.
    val mainDispatcher = StandardTestDispatcher()
    Dispatchers.setMain(mainDispatcher)
    afterSpec { Dispatchers.resetMain() }

    val activityClass = ComponentActivity::class.java
    val activityComponent = mockk<ActivityComponent<*, *, *>> {
        every { viewModel() } returns ACTIVITY_VIEW_MODEL
    }
    val componentFactory = mockk<ActivityComponentFactory> {
        every { create(ACTIVITY_PARAMS) } returns activityComponent
    }
    val stackComponent = mockk<ActivityStackComponent> {
        every { screens() } returns emptySet()
        every { activities() } returns mapOf(activityClass to componentFactory)
    }
    val lifecycle = slot<StackLifecycle>()
    val componentFunction = mockk<(StackLifecycle) -> ActivityStackComponent> {
        every { this@mockk(capture(lifecycle)) } returns stackComponent
    }
    val stackFactory = StackFactory(MainStack::class, stacksByRoute = emptyMap(), componentFunction)
    val factories = ActivityFactories(mapOf(activityClass.name to stackFactory))
    val paramsSupplier = mockk<() -> Any> {
        every { this@mockk() } returns ACTIVITY_PARAMS
    }
    val owner = makeOwner()
    val retained = factories.getOrCreate(
        activityClass,
        owner,
        paramsSupplier,
    )

    shouldReturnTest(expected = ACTIVITY_VIEW_MODEL, options = TestOptions(name = "ViewModel из компонента Activity")) {
        retained.createViewModel()
    }

    withGivens(
        nameFn = { case -> "повторный вызов: ${case.arg1}" },
        case(
            arg1 = "тот же владелец — части прежние",
            arg2 = owner,
            arg3 = beTheSameInstanceAs(retained),
        ),
        case(
            arg1 = "другой владелец — части новые",
            arg2 = makeOwner(),
            arg3 = beTheSameInstanceAs(retained).invert(),
        ),
    ) { name, partsOwner, expected ->
        shouldReturnTest(expected, options = TestOptions(name)) {
            factories.getOrCreate(
                activityClass,
                partsOwner,
                paramsSupplier,
            )
        }
    }

    given(name = "поворот: второй вызов у того же владельца") {
        `when` {
            factories.getOrCreate(
                activityClass,
                owner,
                paramsSupplier,
            )
            then {
                verifySequence {
                    paramsSupplier()
                    componentFactory.create(ACTIVITY_PARAMS)
                }
            }
        }
    }

    given(name = "Activity закрыта") {
        val releaseAction = mockk<(String) -> Unit>(relaxed = true)
        lifecycle.captured
            .onClose { releaseAction(STACK_PART) }
        retained.addCloseable { releaseAction(ACTIVITY_PART) }
        `when` {
            owner.viewModelStore
                .clear()
            mainDispatcher.scheduler
                .advanceUntilIdle()
            then {
                verifySequence {
                    releaseAction(ACTIVITY_PART)
                    releaseAction(STACK_PART)
                }
            }
        }
    }

    shouldThrowWithMessageTest<IllegalStateException>(
        message = "ComponentActivity нет в графе приложения: подключи к нему модуль, где она лежит",
    ) {
        ActivityFactories(emptyMap()).getOrCreate(
            activityClass,
            owner,
            paramsSupplier,
        )
    }
})
```
`ActivityFactoriesSpecData.kt`:
```kotlin
package io.github.nakulov.strata.dagger.activity

import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import io.mockk.every
import io.mockk.mockk

const val ACTIVITY_PARAMS = "данные Activity"
const val ACTIVITY_VIEW_MODEL = "ViewModel Activity"
const val ACTIVITY_PART = "Activity"
const val STACK_PART = "стек"

fun makeOwner(): ViewModelStoreOwner {
    val store = ViewModelStore()
    return mockk<ViewModelStoreOwner> {
        every { viewModelStore } returns store
    }
}
```
`GetActivityFactoriesSpec.kt`:
```kotlin
package io.github.nakulov.strata.dagger.activity

import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.kotestkit.shouldThrowWithMessageTest
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.mockk.every
import io.mockk.mockk

class GetActivityFactoriesSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    val factories = mockk<ActivityFactories>()
    val application = mockk<InjectedApplication> {
        every { activityFactories } returns factories
    }

    shouldReturnTest(expected = factories) {
        getActivityFactories(application)
    }
    // Строка вместо Application: настоящий в host-тесте не создать, а имя класса в тексте берётся так же.
    shouldThrowWithMessageTest<IllegalStateException>(
        message = "String не реализует InjectedApplication: добавь его и отдай activityFactories из компонента с " +
            "@StrataApp",
    ) {
        getActivityFactories(application = "")
    }
})
```
`RetainedActivitySpec.kt`:
```kotlin
package io.github.nakulov.strata.dagger.activity

import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.strata.dagger.StrataDaggerGeneratedApi
import io.github.nakulov.strata.navigation.holder.NavigationHolder
import io.github.nakulov.strata.navigation.screen.Screens
import io.github.nakulov.strata.screen.host.ActivityCloser
import io.github.nakulov.strata.screen.log.StrataScreenLogger
import io.github.nakulov.strata.screen.view.StackSlot
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.kotest.matchers.shouldBe
import io.mockk.every
import io.mockk.mockk

private const val FIRST_ROUTER = "Router до поворота"
private const val SECOND_ROUTER = "Router после поворота"
private const val FIRST_VIEW = "View до поворота"
private const val SECOND_VIEW = "View после поворота"

@OptIn(StrataDaggerGeneratedApi::class)
class RetainedActivitySpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    val holder = mockk<NavigationHolder>()
    val closer = mockk<ActivityCloser>()
    val logger = mockk<StrataScreenLogger>()
    val stack = mockk<StackSlot>()
    val routerFactory = mockk<ActivityRouterFactory<String>> {
        every {
            create(
                holder,
                closer,
                logger,
            )
        } returnsMany listOf(FIRST_ROUTER, SECOND_ROUTER)
    }
    val viewFactory = mockk<ActivityViewFactory<String>> {
        every { create(stack) } returnsMany listOf(FIRST_VIEW, SECOND_VIEW)
    }
    val component = mockk<ActivityComponent<String, String, String>> {
        every { routers() } returns routerFactory
        every { views() } returns viewFactory
    }
    val retained = RetainedActivity(screens = Screens(emptySet()), component = component)

    // Сохранённые Router и View удержали бы старую Activity.
    given(name = "Router и View созданы до поворота") {
        retained.createRouter(
            holder,
            closer,
            logger,
        )
        retained.createView(stack)
        `when` {
            val router = retained.createRouter(
                holder,
                closer,
                logger,
            )
            val view = retained.createView(stack)
            then {
                router shouldBe SECOND_ROUTER
                view shouldBe SECOND_VIEW
            }
        }
    }
})
```
- [x] 2. Минимальный код: пакет `activity` и настройки сборки

`strata-dagger/build.gradle.kts`:
```diff
@@ -29,4 +29,7 @@ kotlin {
             implementation(compose.desktop.currentOs)
         }
+        getByName(/* name = */ "androidHostTest").dependencies {
+            implementation(libs.kotlinx.coroutines.test)
+        }
     }
 }
@@ -62,4 +65,10 @@ kover {
                     "io.github.nakulov.strata.dagger.*_*Factory\$*",
                 )
+                // Точка входа Android: Activity создаёт система, а Robolectric в проекте нет. Поиск графа и хранение
+                // частей проверяют GetActivityFactoriesSpec и ActivityFactoriesSpec.
+                classes(
+                    "io.github.nakulov.strata.dagger.activity.InjectedActivity",
+                    "io.github.nakulov.strata.dagger.activity.InjectedActivity\$*",
+                )
             }
         }
```
`ActivityComponent.kt`:
```kotlin
package io.github.nakulov.strata.dagger.activity

import io.github.nakulov.strata.dagger.StrataDaggerGeneratedApi

/**
 * Компонент Dagger одной Activity. От него наследует компонент, который создаёт `strata-dagger-ksp`.
 *
 * ### Как работает
 * Компонент живёт вместе с ViewModel Activity. Router и View он сам не хранит, а отдаёт их фабрики: в каждом `onCreate`
 * они новые.
 *
 * @param V View Activity
 * @param VM ViewModel Activity
 * @param ROUTER Router Activity
 */
@StrataDaggerGeneratedApi
public interface ActivityComponent<V, VM, ROUTER> {

    /**
     * Создаёт ViewModel. Activity вызывает его один раз, поворот его не повторяет.
     *
     * @return новая ViewModel
     */
    public fun viewModel(): VM

    /**
     * Отдаёт фабрику Router.
     *
     * @return фабрика Router
     */
    public fun routers(): ActivityRouterFactory<ROUTER>

    /**
     * Отдаёт фабрику View.
     *
     * @return фабрика View
     */
    public fun views(): ActivityViewFactory<V>
}
```
`ActivityComponentFactory.kt`:
```kotlin
package io.github.nakulov.strata.dagger.activity

import io.github.nakulov.strata.dagger.StrataDaggerGeneratedApi

/**
 * Создаёт компонент одной Activity. Фабрику кладёт в граф стека код, созданный `strata-dagger-ksp`.
 */
@StrataDaggerGeneratedApi
public fun interface ActivityComponentFactory {

    /**
     * Создаёт новый компонент.
     *
     * @param params то, что вернула [InjectedActivity.createParams]
     * @return компонент Activity
     */
    public fun create(params: Any): ActivityComponent<*, *, *>
}
```
`ActivityEntry.kt`:
```kotlin
package io.github.nakulov.strata.dagger.activity

import io.github.nakulov.strata.dagger.stack.MainStack
import io.github.nakulov.strata.dagger.stack.Stack
import kotlin.reflect.KClass

/**
 * Помечает Activity, части которой создаёт Dagger. По ней `strata-dagger-ksp` создаёт граф Activity.
 *
 * ### Как работает
 * Ставится на класс, который наследует [InjectedActivity]. Приложение с `@StrataApp` находит его само, в каком бы
 * модуле он ни лежал. ViewModel, View и Router Activity видят общие объекты стека [stack] и объекты из [modules].
 *
 * ### Пример
 * ```
 * @ActivityEntry(stack = FilterStack::class, modules = [FilterFormatModule::class])
 * internal class FilterActivity :
 *     InjectedActivity<FilterViewState, NoEvents, FilterActions, FilterRouter, FilterView, FilterViewModel>(
 *         FilterViewModel::class,
 *     ) {
 *
 *     override val startRoute: Route = FilterRoute
 * }
 * ```
 *
 * @property stack стек, экраны которого открывает Activity; по умолчанию основной
 * @property modules модули Dagger, которые нужны только этой Activity; могут быть `internal`; по умолчанию своих
 * модулей у Activity нет
 */
@Target(AnnotationTarget.CLASS)
@Retention(AnnotationRetention.BINARY)
public annotation class ActivityEntry(
    val stack: KClass<out Stack> = MainStack::class,
    val modules: Array<KClass<*>> = [],
)
```
`ActivityFactories.kt`:
```kotlin
package io.github.nakulov.strata.dagger.activity

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import io.github.nakulov.strata.dagger.StrataDaggerGeneratedApi
import io.github.nakulov.strata.dagger.stack.StackFactory

/**
 * Фабрики всех Activity с [ActivityEntry]. Их отдаёт компонент приложения с `@StrataApp`, а берёт [InjectedActivity]
 * через [InjectedApplication].
 *
 * ### Пример
 * ```
 * @StrataApp
 * @Component(modules = [StrataAppModule::class])
 * interface AppComponent {
 *
 *     fun getActivityFactories(): ActivityFactories
 * }
 * ```
 *
 * @param stacksByActivity стек Activity по полному имени её класса
 */
@OptIn(StrataDaggerGeneratedApi::class)
public class ActivityFactories
@StrataDaggerGeneratedApi
public constructor(
    private val stacksByActivity: Map<String, StackFactory<*>>,
) {

    // Первый вызов у владельца создаёт стек и компонент Activity, следующие возвращают их же: поворот их не
    // пересоздаёт. Стек создан раньше компонента и отпускается последним.
    internal fun getOrCreate(
        activityClass: Class<*>,
        owner: ViewModelStoreOwner,
        paramsSupplier: () -> Any,
    ): RetainedActivity<*, *, *> {
        val stackFactory = checkNotNull(stacksByActivity[activityClass.name]) {
            "${activityClass.simpleName} нет в графе приложения: подключи к нему модуль, где она лежит"
        }
        val stack = stackFactory.getOrCreate(owner)
        val factory = viewModelFactory {
            initializer {
                val stackComponent = stack.component as ActivityStackComponent
                val componentFactory = stackComponent.activities()
                    .getValue(activityClass)
                RetainedActivity(screens = stack.screens, component = componentFactory.create(paramsSupplier()))
            }
        }
        return ViewModelProvider.create(owner, factory)
            .get(RetainedActivity::class)
    }
}
```
`ActivityRouterFactory.kt`:
```kotlin
package io.github.nakulov.strata.dagger.activity

import io.github.nakulov.strata.dagger.StrataDaggerGeneratedApi
import io.github.nakulov.strata.navigation.holder.NavigationHolder
import io.github.nakulov.strata.screen.host.ActivityCloser
import io.github.nakulov.strata.screen.log.StrataScreenLogger

/**
 * Создаёт Router Activity. Навигация, закрытие и лог появляются только в `onCreate`, поэтому Router нельзя создать
 * вместе с ViewModel.
 *
 * @param ROUTER Router Activity
 */
// Без out: с ним Dagger искал бы ActivityRouterFactory<? extends ROUTER>, а создан ActivityRouterFactory<ROUTER>.
@StrataDaggerGeneratedApi
public fun interface ActivityRouterFactory<ROUTER> {

    /**
     * Создаёт новый Router.
     *
     * @param holder навигация Activity: команды идут в корневой стек
     * @param closer закрывает эту Activity
     * @param logger лог Activity
     * @return новый Router
     */
    public fun create(
        holder: NavigationHolder,
        closer: ActivityCloser,
        logger: StrataScreenLogger,
    ): ROUTER
}
```
`ActivityStackComponent.kt`:
```kotlin
package io.github.nakulov.strata.dagger.activity

import io.github.nakulov.strata.dagger.StrataDaggerGeneratedApi
import io.github.nakulov.strata.dagger.stack.StackComponent

/**
 * Компонент Dagger стека, который открывает хотя бы одна Activity с [ActivityEntry]. От него наследует компонент,
 * который создаёт `strata-dagger-ksp`.
 */
@StrataDaggerGeneratedApi
public interface ActivityStackComponent : StackComponent {

    /**
     * Отдаёт фабрики Activity этого стека.
     *
     * @return фабрика компонента по классу Activity
     */
    public fun activities(): Map<Class<*>, ActivityComponentFactory>
}
```
`ActivityViewFactory.kt`:
```kotlin
package io.github.nakulov.strata.dagger.activity

import io.github.nakulov.strata.dagger.StrataDaggerGeneratedApi
import io.github.nakulov.strata.screen.view.StackSlot

/**
 * Создаёт View Activity. Место для стека экранов появляется только в `onCreate`, поэтому View нельзя создать вместе с
 * ViewModel.
 *
 * @param V View Activity
 */
// Без out — как у ActivityRouterFactory.
@StrataDaggerGeneratedApi
public fun interface ActivityViewFactory<V> {

    /**
     * Создаёт новую View.
     *
     * @param stack стек экранов Activity
     * @return новая View
     */
    public fun create(stack: StackSlot): V
}
```
`GetActivityFactories.kt`:
```kotlin
package io.github.nakulov.strata.dagger.activity

// Any, а не Application: настоящий Application в host-тестах не создать.
internal fun getActivityFactories(application: Any): ActivityFactories {
    val injected = checkNotNull(application as? InjectedApplication) {
        val name = application::class.simpleName
        "$name не реализует InjectedApplication: добавь его и отдай activityFactories из компонента с @StrataApp"
    }
    return injected.activityFactories
}
```
`InjectedActivity.kt`:
```kotlin
package io.github.nakulov.strata.dagger.activity

import android.content.Intent
import io.github.nakulov.strata.dagger.StrataDaggerGeneratedApi
import io.github.nakulov.strata.navigation.holder.NavigationHolder
import io.github.nakulov.strata.navigation.screen.Screens
import io.github.nakulov.strata.screen.host.ActivityCloser
import io.github.nakulov.strata.screen.host.StrataActivity
import io.github.nakulov.strata.screen.log.StrataScreenLogger
import io.github.nakulov.strata.screen.news.Router
import io.github.nakulov.strata.screen.news.ViewNews
import io.github.nakulov.strata.screen.view.StackSlot
import io.github.nakulov.strata.screen.view.StrataView
import io.github.nakulov.strata.screen.view.ViewActions
import io.github.nakulov.strata.screen.view.ViewState
import io.github.nakulov.strata.screen.viewmodel.StrataViewModel
import kotlin.reflect.KClass

/**
 * Базовый класс Activity, части которой создаёт Dagger: ViewModel, Router и View с `@Inject`.
 *
 * ### Когда
 * Экраны приложения собраны через `strata-dagger-ksp`. Без Dagger наследуют [StrataActivity].
 *
 * ### Как работает
 * На наследнике стоит [ActivityEntry], а `Application` приложения реализует [InjectedApplication]. Руками остаются
 * только [startRoute] и, если Activity нужны данные из `Intent`, [createParams].
 *
 * ViewModel, её фичи и общие объекты стека живут до закрытия Activity. Router и View новые в каждом `onCreate`, в том
 * числе после поворота. Только Router может получить через `@Inject` навигацию и [ActivityCloser], только View —
 * [StackSlot]: у ViewModel они удержали бы старую Activity после поворота.
 *
 * Наследовать можно через свои базовые классы. [ActivityEntry] нужен только последнему наследнику.
 *
 * ### Пример
 * ```
 * @ActivityEntry
 * class SearchActivity :
 *     InjectedActivity<SearchViewState, NoEvents, SearchActions, SearchRouter, SearchView, SearchViewModel>(
 *         SearchViewModel::class,
 *     ) {
 *
 *     override val startRoute: Route = SearchRoute
 *
 *     override fun createParams(intent: Intent): SearchParams = SearchParams(query = intent.dataString.orEmpty())
 * }
 * ```
 *
 * @param STATE состояние View
 * @param EVENT события View
 * @param ACTIONS действия Activity
 * @param ROUTER Router Activity
 * @param V View Activity
 * @param VM ViewModel Activity
 * @param viewModelClass класс [VM]: по нему ViewModel находят в хранилище
 */
@OptIn(StrataDaggerGeneratedApi::class)
public abstract class InjectedActivity<
    STATE : ViewState,
    EVENT : ViewNews,
    ACTIONS : ViewActions,
    ROUTER : Router<*, ACTIONS>,
    V : StrataView<STATE, EVENT, ACTIONS>,
    VM : StrataViewModel<STATE, EVENT, ACTIONS, ROUTER>,
    >(
    viewModelClass: KClass<VM>,
) : StrataActivity<STATE, EVENT, ACTIONS, ROUTER, VM>(viewModelClass) {

    final override val screens: Screens
        get() = retained.screens

    // Не раньше onCreate: в конструкторе у Activity ещё нет ни Application, ни Intent. Типы сверил процессор: компонент
    // создан по типам этого же класса.
    @Suppress("UNCHECKED_CAST")
    private val retained: RetainedActivity<V, VM, ROUTER> by lazy {
        val factories = getActivityFactories(application)
        val parts = factories.getOrCreate(activityClass = javaClass, owner = this) { createParams(intent) }
        parts as RetainedActivity<V, VM, ROUTER>
    }

    /**
     * Читает данные Activity из [intent]. Их получают через `@Inject` ViewModel, фичи, Router и View.
     *
     * ### Как работает
     * Вызывается один раз, до создания ViewModel. Поворот вызов не повторяет, а после убийства процесса он приходит
     * снова с тем же `Intent`. Новый `Intent` из `onNewIntent` сюда не попадает: его передают через `actions`.
     *
     * Наследник называет точный тип результата: по нему Dagger находит данные. Саму Activity в данные не кладут: после
     * поворота она осталась бы в памяти.
     *
     * @param intent с чем открыта Activity
     * @return данные Activity; по умолчанию их нет
     */
    protected open fun createParams(intent: Intent): Any {
        return Unit
    }

    final override fun createViewModel(): VM {
        return retained.createViewModel()
    }

    final override fun createRouter(
        holder: NavigationHolder,
        closer: ActivityCloser,
        logger: StrataScreenLogger,
    ): ROUTER {
        return retained.createRouter(
            holder,
            closer,
            logger,
        )
    }

    final override fun createView(stack: StackSlot): V {
        return retained.createView(stack)
    }
}
```
`InjectedApplication.kt`:
```kotlin
package io.github.nakulov.strata.dagger.activity

/**
 * Application, у которого [InjectedActivity] берёт свои части. Его реализует класс `Application` приложения.
 *
 * ### Как работает
 * Activity создаёт система, поэтому передать ей граф через конструктор нельзя. Activity находит его сама, через
 * `Application`.
 *
 * ### Пример
 * ```
 * class SearchApplication : Application(), InjectedApplication {
 *
 *     override val activityFactories: ActivityFactories by lazy {
 *         DaggerAppComponent.create()
 *             .getActivityFactories()
 *     }
 * }
 * ```
 */
public interface InjectedApplication {

    /**
     * Фабрики всех Activity приложения. Их отдаёт компонент с `@StrataApp`. Объект один на всё приложение.
     */
    public val activityFactories: ActivityFactories
}
```
`RetainedActivity.kt`:
```kotlin
package io.github.nakulov.strata.dagger.activity

import androidx.lifecycle.ViewModel
import io.github.nakulov.strata.dagger.StrataDaggerGeneratedApi
import io.github.nakulov.strata.navigation.holder.NavigationHolder
import io.github.nakulov.strata.navigation.screen.Screens
import io.github.nakulov.strata.screen.host.ActivityCloser
import io.github.nakulov.strata.screen.log.StrataScreenLogger
import io.github.nakulov.strata.screen.view.StackSlot

// То, что у Activity переживает поворот: экраны её стека и компонент, из которого она берёт свои части. Router и View
// здесь не хранятся, а создаются на каждый вызов: они держат Activity, которую поворот пересоздаёт.
@OptIn(StrataDaggerGeneratedApi::class)
internal class RetainedActivity<V, VM, ROUTER>(
    val screens: Screens,
    private val component: ActivityComponent<V, VM, ROUTER>,
) : ViewModel() {

    fun createViewModel(): VM {
        return component.viewModel()
    }

    fun createRouter(
        holder: NavigationHolder,
        closer: ActivityCloser,
        logger: StrataScreenLogger,
    ): ROUTER {
        return component.routers()
            .create(
                holder,
                closer,
                logger,
            )
    }

    fun createView(stack: StackSlot): V {
        return component.views()
            .create(stack)
    }
}
```
- [x] 3. Запустить `./gradlew :strata-dagger:updateLegacyAbi` — `BUILD SUCCESSFUL`; в `strata-dagger/api/android/strata-dagger.api` добавились девять типов пакета `activity` (все, кроме `GetActivityFactories` и `RetainedActivity`), ничего не удалено
- [x] 4. Запустить `./gradlew :strata-dagger:testAndroidHostTest --tests '*ActivityFactoriesSpec*' --tests '*RetainedActivitySpec*'` — `BUILD SUCCESSFUL`
- [x] 5. Запустить `./gradlew :strata-dagger:check` — `BUILD SUCCESSFUL`
- [x] 6. Коммит — тест и код вместе

### Приёмка
- [x] Запустить `./gradlew :strata-dagger:check` — `BUILD SUCCESSFUL`
- [x] Что даёт этот PR — проверено: повторный вызов у того же владельца отдаёт прежние части, а Router и View — новые
- [x] Крайние случаи обработаны: `Application` без `InjectedApplication`; Activity нет в графе; стек закрывается после частей Activity
- [x] Документация: KDoc пакета; README — в PR 9

## PR 7: `@ActivityEntry` создаёт граф Activity
**Объём:** `strata-dagger-ksp` — пакет `activity`; `strata-dagger` — `ActivityIndex`; 13 файлов

### Задача 9: Чтение Activity и созданный граф
- Создать в `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/activity/`: `ActivityEntries.kt` — проходы процессора, вход: `processNew(resolver)`; `ActivityEntryReader.kt` — чтение типов частей, вход: `read(activity): ActivityEntryModel?`; `ActivityEntryModel.kt` — прочитанное; `ActivityFile.kt` — созданный код, вход: `createActivityFile(entry, names): FileSpec`; `ActivityNames.kt` — имена созданных классов
- Создать: `strata-dagger/src/androidMain/kotlin/io/github/nakulov/strata/dagger/index/ActivityIndex.kt` — указатель на модуль Activity
- Изменить: `strata-dagger/api/android/strata-dagger.api` — порождённый файл
- Изменить: `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/code/IndexFile.kt:13,20` — код указателя
- Изменить: `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/code/StrataNames.kt:6,12,29,47`, `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/symbol/StrataTypes.kt:5` — имена
- Изменить: `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/ScreenEntryProcessor.kt:12,33,55,73` — вызов
- Создать: `strata-dagger-ksp/src/test/kotlin/io/github/nakulov/strata/dagger/ksp/activity/ActivityEntriesSpec.kt`, `strata-dagger-ksp/src/test/kotlin/io/github/nakulov/strata/dagger/ksp/activity/ActivityEntriesSpecData.kt`

- [x] 1. Тест: граф трёх видов Activity, указатель, тип из другого процессора

`ActivityEntriesSpec.kt`:
```kotlin
package io.github.nakulov.strata.dagger.ksp.activity

import io.github.nakulov.kotestkit.TestOptions
import io.github.nakulov.kotestkit.case
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.kotestkit.withGivens
import io.github.nakulov.strata.dagger.ksp.SCREEN_CODE
import io.github.nakulov.strata.dagger.ksp.fixture.compileAndroid
import io.github.nakulov.strata.dagger.ksp.makeCompiled
import io.kotest.core.spec.style.BehaviorSpec

class ActivityEntriesSpec : BehaviorSpec({
    withGivens(
        nameFn = { case -> "Activity ${case.arg1}" },
        case(
            arg1 = "с данными, своим Router и модулем",
            arg2 = makeFullActivity(),
            arg3 = FULL_ACTIVITY_CODE,
        ),
        case(
            arg1 = "без данных и переходов",
            arg2 = makePlainActivity(),
            arg3 = PLAIN_ACTIVITY_CODE,
        ),
        // Типы частей и данных называют базовые классы, а сам наследник пуст.
        case(
            arg1 = "через свои базовые классы и typealias",
            arg2 = makeInheritedActivity(),
            arg3 = FULL_ACTIVITY_CODE,
        ),
    ) { _, code, expected ->
        val compiled = compileAndroid(SCREEN_CODE, code)
        shouldReturnTest(expected = makeCompiled(), options = TestOptions(name = "собирается с Dagger")) {
            compiled.outcome
        }
        shouldReturnTest(expected, options = TestOptions(name = "текст модуля")) {
            compiled.files["MainActivityEntryModule.kt"]
        }
    }

    shouldReturnTest(expected = ACTIVITY_INDEX_CODE, options = TestOptions(name = "указатель")) {
        compileAndroid(SCREEN_CODE, makeFullActivity()).files["search_MainActivityEntryModule.kt"]
    }

    shouldReturnTest(
        expected = makeCompiled(),
        options = TestOptions(name = "тип данных создаёт другой процессор"),
    ) {
        compileAndroid(SCREEN_CODE, makeGeneratedParams()).outcome
    }
})
```
`ActivityEntriesSpecData.kt`:
```kotlin
package io.github.nakulov.strata.dagger.ksp.activity

const val FULL_ACTIVITY_CODE = """@file:OptIn(StrataDaggerGeneratedApi::class)

package search

import dagger.BindsInstance
import dagger.Module
import dagger.Provides
import dagger.Subcomponent
import dagger.multibindings.ClassKey
import dagger.multibindings.IntoMap
import io.github.nakulov.strata.dagger.StrataDaggerGeneratedApi
import io.github.nakulov.strata.dagger.activity.ActivityComponent
import io.github.nakulov.strata.dagger.activity.ActivityComponentFactory
import io.github.nakulov.strata.dagger.activity.ActivityRouterFactory
import io.github.nakulov.strata.dagger.activity.ActivityViewFactory
import io.github.nakulov.strata.dagger.scope.ScreenScope
import io.github.nakulov.strata.navigation.holder.NavigationHolder
import io.github.nakulov.strata.screen.host.ActivityCloser
import io.github.nakulov.strata.screen.log.StrataScreenLogger
import io.github.nakulov.strata.screen.view.StackSlot
import kotlin.OptIn

@Module(includes = [MainActivityEntryBindings::class])
public object MainActivityEntryModule

@Module(subcomponents = [MainActivityEntryComponent::class])
internal object MainActivityEntryBindings {
  @Provides
  @IntoMap
  @ClassKey(MainActivity::class)
  public fun provideFactory(components: MainActivityEntryComponent.Factory): ActivityComponentFactory = ActivityComponentFactory { params -> components.create(params as MainParams) }
}

@Subcomponent(modules = [MainActivityPartsEntryBindings::class, TitleModule::class])
@ScreenScope
internal interface MainActivityEntryComponent : ActivityComponent<MainView, MainViewModel, MainRouter> {
  @Subcomponent.Factory
  public interface Factory {
    public fun create(@BindsInstance params: MainParams): MainActivityEntryComponent
  }
}

@Module(subcomponents = [MainActivityRouterEntryComponent::class, MainActivityViewEntryComponent::class])
internal object MainActivityPartsEntryBindings {
  @Provides
  public fun provideRouters(components: MainActivityRouterEntryComponent.Factory): ActivityRouterFactory<MainRouter> = ActivityRouterFactory { holder, closer, logger -> components.create(holder, closer, logger).router() }

  @Provides
  public fun provideViews(components: MainActivityViewEntryComponent.Factory): ActivityViewFactory<MainView> = ActivityViewFactory { stack -> components.create(stack).view() }
}

@Subcomponent
internal interface MainActivityRouterEntryComponent {
  public fun router(): MainRouter

  @Subcomponent.Factory
  public interface Factory {
    public fun create(
      @BindsInstance holder: NavigationHolder,
      @BindsInstance closer: ActivityCloser,
      @BindsInstance logger: StrataScreenLogger,
    ): MainActivityRouterEntryComponent
  }
}

@Subcomponent
internal interface MainActivityViewEntryComponent {
  public fun view(): MainView

  @Subcomponent.Factory
  public interface Factory {
    public fun create(@BindsInstance stack: StackSlot): MainActivityViewEntryComponent
  }
}
"""

const val PLAIN_ACTIVITY_CODE = """@file:OptIn(StrataDaggerGeneratedApi::class)

package search

import dagger.BindsInstance
import dagger.Module
import dagger.Provides
import dagger.Subcomponent
import dagger.multibindings.ClassKey
import dagger.multibindings.IntoMap
import io.github.nakulov.strata.dagger.StrataDaggerGeneratedApi
import io.github.nakulov.strata.dagger.activity.ActivityComponent
import io.github.nakulov.strata.dagger.activity.ActivityComponentFactory
import io.github.nakulov.strata.dagger.activity.ActivityRouterFactory
import io.github.nakulov.strata.dagger.activity.ActivityViewFactory
import io.github.nakulov.strata.dagger.scope.ScreenScope
import io.github.nakulov.strata.screen.news.NoNavigationRouter
import io.github.nakulov.strata.screen.view.StackSlot
import kotlin.OptIn

@Module(includes = [MainActivityEntryBindings::class])
public object MainActivityEntryModule

@Module(subcomponents = [MainActivityEntryComponent::class])
internal object MainActivityEntryBindings {
  @Provides
  @IntoMap
  @ClassKey(MainActivity::class)
  public fun provideFactory(components: MainActivityEntryComponent.Factory): ActivityComponentFactory = ActivityComponentFactory { _ -> components.create() }
}

@Subcomponent(modules = [MainActivityPartsEntryBindings::class])
@ScreenScope
internal interface MainActivityEntryComponent : ActivityComponent<MainView, MainViewModel, NoNavigationRouter> {
  @Subcomponent.Factory
  public interface Factory {
    public fun create(): MainActivityEntryComponent
  }
}

@Module(subcomponents = [MainActivityViewEntryComponent::class])
internal object MainActivityPartsEntryBindings {
  @Provides
  public fun provideRouters(): ActivityRouterFactory<NoNavigationRouter> = ActivityRouterFactory { _, _, logger -> NoNavigationRouter(logger) }

  @Provides
  public fun provideViews(components: MainActivityViewEntryComponent.Factory): ActivityViewFactory<MainView> = ActivityViewFactory { stack -> components.create(stack).view() }
}

@Subcomponent
internal interface MainActivityViewEntryComponent {
  public fun view(): MainView

  @Subcomponent.Factory
  public interface Factory {
    public fun create(@BindsInstance stack: StackSlot): MainActivityViewEntryComponent
  }
}
"""

const val ACTIVITY_INDEX_CODE = """@file:OptIn(StrataDaggerGeneratedApi::class)

package io.github.nakulov.strata.dagger.index

import io.github.nakulov.strata.dagger.StrataDaggerGeneratedApi
import io.github.nakulov.strata.dagger.stack.MainStack
import kotlin.OptIn
import search.MainActivityEntryModule

@ActivityIndex(
  module = MainActivityEntryModule::class,
  activity = "search.MainActivity",
  stack = MainStack::class,
  uses = ["search.MainViewModel"],
)
public object search_MainActivityEntryModule
"""

private const val ACTIVITY_BASE =
    "InjectedActivity<SearchViewState, NoEvents, NoActions, MainRouter, MainView, MainViewModel>(MainViewModel::class)"
private const val START_ROUTE = "override val startRoute: Route = SearchRoute"
private const val CREATE_PARAMS =
    "override fun createParams(intent: Intent): MainParams = MainParams(intent.dataString.orEmpty())"

// Данные Activity просят ViewModel, Router и View: без них граф не собрался бы.
private const val FULL_PARTS = """
        class MainParams(val query: String)

        class MainRouter @Inject constructor(
            holder: NavigationHolder,
            closer: ActivityCloser,
            logger: StrataScreenLogger,
            params: MainParams,
        ) : Router<NoNavigation, NoActions>(NoNavigation::class, logger) {
            override fun onNavigation(news: NoNavigation) = Unit
        }

        class MainView @Inject constructor(
            private val stack: StackSlot,
            params: MainParams,
            title: String,
        ) : StrataView<SearchViewState, NoEvents, NoActions>() {
            @Composable
            override fun Content(state: SearchViewState, actions: NoActions) = stack.Content(Modifier)
        }

        @Module
        internal object TitleModule {
            @Provides
            fun provideTitle(params: MainParams): String = params.query
        }"""

fun makeFullActivity(): String {
    return makeActivityCode(
        router = "MainRouter",
        code = """$FULL_PARTS

        @ActivityEntry(modules = [TitleModule::class])
        internal class MainActivity : $ACTIVITY_BASE {
            $START_ROUTE
            $CREATE_PARAMS
        }""",
    )
}

fun makePlainActivity(): String {
    return makeActivityCode(
        router = "NoNavigationRouter",
        code = """
        class MainView @Inject constructor(
            private val stack: StackSlot,
        ) : StrataView<SearchViewState, NoEvents, NoActions>() {
            @Composable
            override fun Content(state: SearchViewState, actions: NoActions) = stack.Content(Modifier)
        }

        @ActivityEntry
        class MainActivity :
            InjectedActivity<SearchViewState, NoEvents, NoActions, NoNavigationRouter, MainView, MainViewModel>(
                MainViewModel::class,
            ) {
            $START_ROUTE
        }""",
    )
}

fun makeInheritedActivity(): String {
    return makeActivityCode(
        router = "MainRouter",
        code = """$FULL_PARTS

        typealias MainModel = MainViewModel

        abstract class ParamsActivity<P : Any, V : StrataView<SearchViewState, NoEvents, NoActions>> :
            InjectedActivity<SearchViewState, NoEvents, NoActions, MainRouter, V, MainModel>(MainModel::class) {
            $START_ROUTE
            abstract override fun createParams(intent: Intent): P
        }

        abstract class QueryActivity : ParamsActivity<MainParams, MainView>() {
            $CREATE_PARAMS
        }

        @ActivityEntry(modules = [TitleModule::class])
        class MainActivity : QueryActivity()""",
    )
}

// GeneratedState создаёт другой процессор: на первом проходе типа ещё нет.
fun makeGeneratedParams(): String {
    return makeActivityCode(
        router = "MainRouter",
        code = """$FULL_PARTS

        @ActivityEntry(modules = [TitleModule::class, StateModule::class])
        class MainActivity : $ACTIVITY_BASE {
            $START_ROUTE
            override fun createParams(intent: Intent): GeneratedState = GeneratedState()
        }

        @Module
        internal object StateModule {
            @Provides
            fun provideParams(state: GeneratedState): MainParams = MainParams(state.toString())
        }""",
    )
}

// Компонент стека здесь — сам корень: приложение с @StrataApp этой спеке не нужно.
private fun makeActivityCode(router: String, code: String): String {
    return """
        @file:OptIn(io.github.nakulov.strata.dagger.StrataDaggerGeneratedApi::class)

        package search

        import android.content.Intent
        import androidx.compose.runtime.Composable
        import androidx.compose.ui.Modifier
        import dagger.Component
        import dagger.Module
        import dagger.Provides
        import io.github.nakulov.strata.dagger.activity.*
        import io.github.nakulov.strata.dagger.stack.*
        import io.github.nakulov.strata.navigation.Route
        import io.github.nakulov.strata.navigation.holder.NavigationHolder
        import io.github.nakulov.strata.screen.host.ActivityCloser
        import io.github.nakulov.strata.screen.log.StrataScreenLogger
        import io.github.nakulov.strata.screen.news.*
        import io.github.nakulov.strata.screen.view.*
        import io.github.nakulov.strata.screen.viewmodel.StrataViewModel
        import javax.inject.Inject
        import kotlinx.coroutines.flow.MutableStateFlow

        @StackScope
        @Component(modules = [NoScreensModule::class, MainActivityEntryModule::class])
        interface TestStackComponent : ActivityStackComponent

        class MainViewModel @Inject constructor() : StrataViewModel<SearchViewState, NoEvents, NoActions, $router>(
            features = emptyList(),
            eventClass = NoEvents::class,
        ) {
            override val viewState = MutableStateFlow(SearchViewState())
            override val actions: NoActions = NoActions
        }
        $code
    """
}
```
- [x] 2. Минимальный код: указатель, чтение, созданный файл, вызов в процессоре

`ActivityIndex.kt`:
```kotlin
package io.github.nakulov.strata.dagger.index

import io.github.nakulov.strata.dagger.StrataDaggerGeneratedApi
import io.github.nakulov.strata.dagger.stack.Stack
import kotlin.reflect.KClass

/**
 * Указатель на модуль Dagger одной Activity. По указателям приложение находит Activity подключённых модулей.
 *
 * ### Как работает
 * `strata-dagger-ksp` создаёт указатель рядом с модулем Activity, в одном пакете с указателями экранов.
 *
 * @property module модуль Dagger, который отдаёт фабрику Activity
 * @property activity полное имя класса Activity, каким его знает JVM: сам класс может быть `internal`
 * @property stack стек, экраны которого открывает Activity
 * @property uses полные имена классов, из которых собрана Activity: её ViewModel
 */
@StrataDaggerGeneratedApi
@Target(AnnotationTarget.CLASS)
@Retention(AnnotationRetention.BINARY)
public annotation class ActivityIndex(
    val module: KClass<*>,
    val activity: String,
    val stack: KClass<out Stack>,
    val uses: Array<String>,
)
```
`StrataNames.kt`:
```diff
@@ -6,4 +6,5 @@ import io.github.nakulov.strata.dagger.ksp.symbol.StrataTypes
 
 private const val DAGGER = "io.github.nakulov.strata.dagger"
+private const val DAGGER_ACTIVITY = "$DAGGER.activity"
 private const val DAGGER_CONTAINER = "$DAGGER.container"
 private const val DAGGER_SCOPE = "$DAGGER.scope"
@@ -12,6 +13,8 @@ private const val DAGGER_STACK = "$DAGGER.stack"
 private const val NAVIGATION_HOLDER = "io.github.nakulov.strata.navigation.holder"
 private const val NAVIGATION_SCREEN = "io.github.nakulov.strata.navigation.screen"
+private const val SCREEN_HOST = "io.github.nakulov.strata.screen.host"
 private const val SCREEN_LOG = "io.github.nakulov.strata.screen.log"
 private const val SCREEN_NEWS = "io.github.nakulov.strata.screen.news"
+private const val SCREEN_VIEW = "io.github.nakulov.strata.screen.view"
 private const val SCREEN_VIEW_MODEL = "io.github.nakulov.strata.screen.viewmodel"
 
@@ -29,4 +32,9 @@ internal object StrataNames {
     val contractIndex = ClassName(INDEX_PACKAGE, "ContractIndex")
     val injectedIndex = ClassName(INDEX_PACKAGE, "InjectedIndex")
+    val activityIndex = ClassName(INDEX_PACKAGE, "ActivityIndex")
+    val activityComponent = ClassName(DAGGER_ACTIVITY, "ActivityComponent")
+    val activityComponentFactory = ClassName(DAGGER_ACTIVITY, "ActivityComponentFactory")
+    val activityRouterFactory = ClassName(DAGGER_ACTIVITY, "ActivityRouterFactory")
+    val activityViewFactory = ClassName(DAGGER_ACTIVITY, "ActivityViewFactory")
     val mainStack = ClassName(DAGGER_STACK, "MainStack")
     val stackComponent = ClassName(DAGGER_STACK, "StackComponent")
@@ -47,4 +55,7 @@ internal object StrataNames {
     val activity = MemberName(NAVIGATION_SCREEN, simpleName = "activity")
     val navigator = ClassName(NAVIGATION_HOLDER, "Navigator")
+    val navigationHolder = ClassName(NAVIGATION_HOLDER, "NavigationHolder")
+    val activityCloser = ClassName(SCREEN_HOST, "ActivityCloser")
+    val stackSlot = ClassName(SCREEN_VIEW, "StackSlot")
     val logger = ClassName(SCREEN_LOG, "StrataScreenLogger")
     val noNavigationRouter = ClassName(SCREEN_NEWS, "NoNavigationRouter")
```
`StrataTypes.kt`:
```diff
@@ -5,4 +5,6 @@ internal object StrataTypes {
 
     const val SCREEN_ENTRY = "io.github.nakulov.strata.dagger.entry.ScreenEntry"
+    const val ACTIVITY_ENTRY = "io.github.nakulov.strata.dagger.activity.ActivityEntry"
+    const val INJECTED_ACTIVITY = "io.github.nakulov.strata.dagger.activity.InjectedActivity"
     const val CONTRACT_ENTRY = "io.github.nakulov.strata.dagger.contract.ContractEntry"
     const val VIEW_MODEL = "io.github.nakulov.strata.screen.viewmodel.StrataViewModel"
```
`ActivityEntryModel.kt`:
```kotlin
package io.github.nakulov.strata.dagger.ksp.activity

import com.squareup.kotlinpoet.ClassName
import com.squareup.kotlinpoet.TypeName

// Activity с @ActivityEntry: всё, что нужно для созданного кода. Дальше чтения типы KSP не идут.
internal data class ActivityEntryModel(
    val activity: ClassName,
    val stack: ClassName,
    val view: TypeName,
    val viewModel: ClassName,
    val router: TypeName,
    // Модули Dagger, которые пользователь подключил только к этой Activity.
    val modules: List<ClassName>,
    // null — createParams не переопределена: данных у Activity нет.
    val params: TypeName? = null,
)
```
`ActivityNames.kt`:
```kotlin
package io.github.nakulov.strata.dagger.ksp.activity

import com.squareup.kotlinpoet.ClassName

// Имена созданных классов — из имени Activity: `SearchActivity` → `SearchActivityEntryModule`. Слово Entry — как у
// экранов: по нему созданный код исключают из покрытия.
internal class ActivityNames(
    private val activity: ClassName,
) {

    val module: ClassName = createName(suffix = "EntryModule")
    val bindings: ClassName = createName(suffix = "EntryBindings")
    val component: ClassName = createName(suffix = "EntryComponent")
    val partsBindings: ClassName = createName(suffix = "PartsEntryBindings")
    val routerComponent: ClassName = createName(suffix = "RouterEntryComponent")
    val viewComponent: ClassName = createName(suffix = "ViewEntryComponent")

    private fun createName(suffix: String): ClassName {
        val names = activity.simpleNames
        return ClassName(activity.packageName, names.joinToString(separator = "") + suffix)
    }
}
```
`ActivityEntryReader.kt`:
```kotlin
package io.github.nakulov.strata.dagger.ksp.activity

import com.google.devtools.ksp.symbol.KSClassDeclaration
import com.google.devtools.ksp.symbol.KSType
import com.squareup.kotlinpoet.ANY
import com.squareup.kotlinpoet.TypeName
import com.squareup.kotlinpoet.UNIT
import com.squareup.kotlinpoet.ksp.toClassName
import com.squareup.kotlinpoet.ksp.toTypeName
import io.github.nakulov.strata.dagger.ksp.symbol.StrataTypes
import io.github.nakulov.strata.dagger.ksp.symbol.expandAlias
import io.github.nakulov.strata.dagger.ksp.symbol.findAnnotation
import io.github.nakulov.strata.dagger.ksp.symbol.findSuperClass
import io.github.nakulov.strata.dagger.ksp.symbol.getArgument
import io.github.nakulov.strata.dagger.ksp.symbol.getFunction
import io.github.nakulov.strata.dagger.ksp.symbol.isUnresolved
import io.github.nakulov.strata.dagger.ksp.symbol.readClasses

private const val CREATE_PARAMS = "createParams"

// Читает класс с @ActivityEntry в модель. Типы частей — результаты функций InjectedActivity, увиденных из наследника:
// параметры типа промежуточных базовых классов подставляет сам KSP.
internal class ActivityEntryReader {

    // null — один из типов ещё не найден.
    fun read(activity: KSClassDeclaration): ActivityEntryModel? {
        val annotation = requireNotNull(activity.findAnnotation(StrataTypes.ACTIVITY_ENTRY))
        val modules = annotation.readClasses(name = "modules")
        val stack = annotation.getArgument(name = "stack") as? KSType
        val base = activity.findSuperClass(StrataTypes.INJECTED_ACTIVITY)
        if (modules == null || stack == null || base == null) return null
        val activityType = activity.asStarProjectedType()
        val (view, viewModel, router) = listOf("createView", "createViewModel", "createRouter")
            .map { name ->
                readResult(
                    base,
                    name,
                    activityType,
                )
            }
        val params = readParams(activity, activityType)
        if (listOf(stack, view, viewModel, router, params).any { type -> type.isUnresolved() }) return null
        return ActivityEntryModel(
            activity = activity.toClassName(),
            stack = stack.expandAlias()
                .toClassName(),
            view = view.toTypeName(),
            viewModel = viewModel.expandAlias()
                .toClassName(),
            router = router.expandAlias()
                .toTypeName(),
            modules = modules,
            params = findParamsName(params),
        )
    }

    private fun readResult(
        base: KSClassDeclaration,
        name: String,
        activity: KSType,
    ): KSType {
        val function = base.getFunction(name, activity)
        return requireNotNull(function.returnType)
    }

    // Тип данных называет сам наследник или его базовый класс: у InjectedActivity он ещё Any.
    private fun readParams(activity: KSClassDeclaration, activityType: KSType): KSType {
        val function = activity.getAllFunctions()
            .first { function ->
                val simpleName = function.simpleName
                simpleName.asString() == CREATE_PARAMS
            }
        return requireNotNull(function.asMemberOf(activityType).returnType)
    }

    private fun findParamsName(params: KSType): TypeName? {
        return params.expandAlias()
            .toTypeName()
            .takeIf { type -> type != UNIT && type != ANY }
    }
}
```
`ActivityFile.kt`:
```kotlin
package io.github.nakulov.strata.dagger.ksp.activity

import com.squareup.kotlinpoet.AnnotationSpec
import com.squareup.kotlinpoet.ClassName
import com.squareup.kotlinpoet.CodeBlock
import com.squareup.kotlinpoet.FileSpec
import com.squareup.kotlinpoet.FunSpec
import com.squareup.kotlinpoet.KModifier
import com.squareup.kotlinpoet.ParameterizedTypeName.Companion.parameterizedBy
import com.squareup.kotlinpoet.TypeName
import com.squareup.kotlinpoet.TypeSpec
import com.squareup.kotlinpoet.joinToCode
import dagger.Module
import dagger.Provides
import dagger.Subcomponent
import dagger.multibindings.ClassKey
import dagger.multibindings.IntoMap
import io.github.nakulov.strata.dagger.ksp.code.EntryNames
import io.github.nakulov.strata.dagger.ksp.code.StrataNames
import io.github.nakulov.strata.dagger.ksp.code.createFactory
import io.github.nakulov.strata.dagger.ksp.code.createGeneratedApiOptIn
import io.github.nakulov.strata.dagger.ksp.code.createIncludingModule
import io.github.nakulov.strata.dagger.ksp.code.createModuleReferences
import io.github.nakulov.strata.dagger.ksp.code.createSubcomponent

private const val VIEW = "view"

// Весь созданный код одной Activity — один файл с именем модуля.
internal fun createActivityFile(entry: ActivityEntryModel, names: ActivityNames): FileSpec {
    val file = FileSpec.builder(names.module)
        .addAnnotation(createGeneratedApiOptIn())
        .addType(createIncludingModule(names.module, listOf(names.bindings)))
        .addType(createBindings(entry, names))
        .addType(createComponent(entry, names))
        .addType(createPartsBindings(entry, names))
    if (entry.hasRouterComponent) {
        file.addType(createRouterComponent(entry, names))
    }
    return file.addType(createViewComponent(entry, names))
        .build()
}

// Готовый NoNavigationRouter Dagger не создаёт: навигация ему не нужна, хватает лога.
private val ActivityEntryModel.hasRouterComponent: Boolean
    get() = router != StrataNames.noNavigationRouter

// Кладёт фабрику компонента в граф стека.
private fun createBindings(entry: ActivityEntryModel, names: ActivityNames): TypeSpec {
    val key = AnnotationSpec.builder(ClassKey::class)
        .addMember(format = "%T::class", entry.activity)
        .build()
    val provideFactory = FunSpec.builder(name = "provideFactory")
        .addAnnotation(Provides::class)
        .addAnnotation(IntoMap::class)
        .addAnnotation(key)
        .addParameter(EntryNames.COMPONENTS, names.component.nestedClass(EntryNames.FACTORY))
        .returns(StrataNames.activityComponentFactory)
        .addCode(createFactoryBody(entry.params))
        .build()
    return createBindingsObject(
        names.bindings,
        subcomponents = listOf(names.component),
        functions = listOf(provideFactory),
    )
}

private fun createFactoryBody(params: TypeName?): CodeBlock {
    val create = "${EntryNames.COMPONENTS}.${EntryNames.CREATE}"
    return if (params == null) {
        CodeBlock.of(format = "return·%T·{·_·->·$create()·}\n", StrataNames.activityComponentFactory)
    } else {
        CodeBlock.of(
            format = "return·%T·{·params·->·$create(params·as·%T)·}\n",
            StrataNames.activityComponentFactory,
            params,
        )
    }
}

// Компонент Activity: живёт вместе с её ViewModel, данные из Intent получает при создании.
private fun createComponent(entry: ActivityEntryModel, names: ActivityNames): TypeSpec {
    val modules = createModuleReferences(listOf(names.partsBindings) + entry.modules)
        .joinToCode(prefix = "modules = [", suffix = "]")
    val subcomponent = AnnotationSpec.builder(Subcomponent::class)
        .addMember(modules)
        .build()
    val activityComponent = StrataNames.activityComponent
        .parameterizedBy(
            entry.view,
            entry.viewModel,
            entry.router,
        )
    val params = entry.params
    val instances = listOfNotNull(params?.let { type -> "params" to type })
    return TypeSpec.interfaceBuilder(names.component)
        .addModifiers(KModifier.INTERNAL)
        .addSuperinterface(activityComponent)
        .addAnnotation(subcomponent)
        .addAnnotation(StrataNames.screenScope)
        .addType(createFactory(names.component, instances))
        .build()
}

// Фабрики Router и View: каждый новый — из нового компонента.
private fun createPartsBindings(entry: ActivityEntryModel, names: ActivityNames): TypeSpec {
    val routerComponents = listOf(names.routerComponent).filter { _ -> entry.hasRouterComponent }
    return createBindingsObject(
        names.partsBindings,
        subcomponents = routerComponents + names.viewComponent,
        functions = listOf(createRoutersFunction(entry, names), createViewsFunction(entry, names)),
    )
}

private fun createRoutersFunction(entry: ActivityEntryModel, names: ActivityNames): FunSpec {
    val function = FunSpec.builder(name = "provideRouters")
        .addAnnotation(Provides::class)
        .returns(StrataNames.activityRouterFactory.parameterizedBy(entry.router))
    if (entry.hasRouterComponent) {
        function.addParameter(EntryNames.COMPONENTS, names.routerComponent.nestedClass(EntryNames.FACTORY))
            .addStatement(
                format = "return·%T·{·holder,·closer,·logger·->·${EntryNames.COMPONENTS}.${EntryNames.CREATE}" +
                    "(holder,·closer,·logger).${EntryNames.ROUTER}()·}",
                StrataNames.activityRouterFactory,
            )
    } else {
        function.addStatement(
            format = "return·%T·{·_,·_,·logger·->·%T(logger)·}",
            StrataNames.activityRouterFactory,
            StrataNames.noNavigationRouter,
        )
    }
    return function.build()
}

private fun createViewsFunction(entry: ActivityEntryModel, names: ActivityNames): FunSpec {
    return FunSpec.builder(name = "provideViews")
        .addAnnotation(Provides::class)
        .addParameter(EntryNames.COMPONENTS, names.viewComponent.nestedClass(EntryNames.FACTORY))
        .returns(StrataNames.activityViewFactory.parameterizedBy(entry.view))
        .addStatement(
            format = "return·%T·{·stack·->·${EntryNames.COMPONENTS}.${EntryNames.CREATE}(stack).$VIEW()·}",
            StrataNames.activityViewFactory,
        )
        .build()
}

// Навигацию, закрытие и лог видит только Router: у ViewModel они удержали бы старую Activity после поворота.
private fun createRouterComponent(entry: ActivityEntryModel, names: ActivityNames): TypeSpec {
    return createPartComponent(
        names.routerComponent,
        result = EntryNames.ROUTER to entry.router,
        instances = listOf(
            "holder" to StrataNames.navigationHolder,
            "closer" to StrataNames.activityCloser,
            "logger" to StrataNames.logger,
        ),
    )
}

// Место для стека экранов видит только View — по той же причине.
private fun createViewComponent(entry: ActivityEntryModel, names: ActivityNames): TypeSpec {
    return createPartComponent(
        names.viewComponent,
        result = VIEW to entry.view,
        instances = listOf("stack" to StrataNames.stackSlot),
    )
}

private fun createPartComponent(
    name: ClassName,
    result: Pair<String, TypeName>,
    instances: List<Pair<String, TypeName>>,
): TypeSpec {
    val subcomponent = AnnotationSpec.builder(Subcomponent::class)
        .build()
    val component = createSubcomponent(
        name,
        subcomponent,
        result,
    )
    return component.addType(createFactory(name, instances))
        .build()
}

private fun createBindingsObject(
    name: ClassName,
    subcomponents: List<ClassName>,
    functions: List<FunSpec>,
): TypeSpec {
    val references = createModuleReferences(subcomponents)
        .joinToCode(prefix = "subcomponents = [", suffix = "]")
    val module = AnnotationSpec.builder(Module::class)
        .addMember(references)
        .build()
    return TypeSpec.objectBuilder(name)
        .addModifiers(KModifier.INTERNAL)
        .addAnnotation(module)
        .addFunctions(functions)
        .build()
}
```
`ActivityEntries.kt`:
```kotlin
package io.github.nakulov.strata.dagger.ksp.activity

import com.google.devtools.ksp.processing.CodeGenerator
import com.google.devtools.ksp.processing.Dependencies
import com.google.devtools.ksp.processing.Resolver
import com.google.devtools.ksp.symbol.KSClassDeclaration
import com.squareup.kotlinpoet.ksp.writeTo
import io.github.nakulov.strata.dagger.ksp.code.createActivityIndexFile
import io.github.nakulov.strata.dagger.ksp.symbol.StrataTypes

// Activity самого модуля: для каждого класса с @ActivityEntry создаёт граф и указатель.
internal class ActivityEntries(
    private val codeGenerator: CodeGenerator,
) {

    // Классы последнего прохода, у которых один из типов ещё не найден: KSP покажет их на следующем.
    val unresolved: List<KSClassDeclaration>
        get() = unresolvedClasses

    private val reader = ActivityEntryReader()
    private var unresolvedClasses = emptyList<KSClassDeclaration>()

    // Создаёт код объявлений этого прохода.
    fun processNew(resolver: Resolver) {
        val entries = resolver.getSymbolsWithAnnotation(StrataTypes.ACTIVITY_ENTRY)
            .filterIsInstance<KSClassDeclaration>()
            .associateWith { activity -> reader.read(activity) }
        entries.forEach { (activity, entry) -> entry?.let { ready -> generate(activity, ready) } }
        unresolvedClasses = entries.filterValues { entry -> entry == null }
            .keys
            .toList()
    }

    private fun generate(activity: KSClassDeclaration, entry: ActivityEntryModel) {
        // aggregating — как у модуля экрана: иначе после правки одного @Component Dagger не увидит созданный модуль.
        val source = requireNotNull(activity.containingFile)
        val dependencies = Dependencies(aggregating = true, source)
        val names = ActivityNames(entry.activity)
        val indexFile = createActivityIndexFile(
            module = names.module,
            activity = entry.activity,
            stack = entry.stack,
            uses = listOf(entry.viewModel),
        )
        createActivityFile(entry, names).writeTo(codeGenerator, dependencies)
        indexFile.writeTo(codeGenerator, dependencies)
    }
}
```
`IndexFile.kt`:
```diff
@@ -13,4 +13,5 @@ private const val WORD_SEPARATOR = "_"
 private const val MODULE_FORMAT = "module = %T::class"
 private const val ENTRY_FORMAT = "entry = %S"
+private const val STACK_FORMAT = "stack = %T::class"
 
 // Указатель на модуль экрана: по нему модуль находит приложение. uses — классы, из которых собран экран.
@@ -20,17 +21,38 @@ internal fun createIndexFile(
     uses: List<ClassName>,
 ): FileSpec {
-    val usedNames = uses.map { used -> CodeBlock.of(format = "%S", used.canonicalName) }
     val annotation = AnnotationSpec.builder(StrataNames.moduleIndex)
         .addMember(MODULE_FORMAT, module)
         .addMember(format = "route = %T::class", routeEntry.route)
         .addMember(ENTRY_FORMAT, routeEntry.entry)
-        .addMember(format = "stack = %T::class", routeEntry.stack)
+        .addMember(STACK_FORMAT, routeEntry.stack)
         .addMember(format = "ownContainer = %S", getContainerName(routeEntry.ownContainer))
         .addMember(format = "parentContainer = %S", getContainerName(routeEntry.parentContainer))
-        .addMember(usedNames.joinToCode(prefix = "uses = [", suffix = "]"))
+        .addMember(createUses(uses))
         .build()
     return createFile(module, annotation)
 }
 
+// Указатель на модуль Activity: activity — сам класс, uses — классы, из которых она собрана.
+internal fun createActivityIndexFile(
+    module: ClassName,
+    activity: ClassName,
+    stack: ClassName,
+    uses: List<ClassName>,
+): FileSpec {
+    val annotation = AnnotationSpec.builder(StrataNames.activityIndex)
+        .addMember(MODULE_FORMAT, module)
+        // Имя для JVM: по нему Activity ищет себя при запуске.
+        .addMember(format = "activity = %S", activity.reflectionName())
+        .addMember(STACK_FORMAT, stack)
+        .addMember(createUses(uses))
+        .build()
+    return createFile(module, annotation)
+}
+
+private fun createUses(uses: List<ClassName>): CodeBlock {
+    return uses.map { used -> CodeBlock.of(format = "%S", used.canonicalName) }
+        .joinToCode(prefix = "uses = [", suffix = "]")
+}
+
 // Аннотация не хранит null: нет контейнера — пустая строка. Вложенный класс отделён знаком $: по точкам IndexReader не
 // отличил бы внешний класс от пакета.
```
`ScreenEntryProcessor.kt`:
```diff
@@ -12,4 +12,5 @@ import com.squareup.kotlinpoet.ClassName
 import com.squareup.kotlinpoet.FileSpec
 import com.squareup.kotlinpoet.ksp.writeTo
+import io.github.nakulov.strata.dagger.ksp.activity.ActivityEntries
 import io.github.nakulov.strata.dagger.ksp.app.AppGenerator
 import io.github.nakulov.strata.dagger.ksp.code.EntryNames
@@ -33,4 +34,5 @@ private const val STRATA_APP = "io.github.nakulov.strata.dagger.app.StrataApp"
 private const val UNRESOLVED_ENTRY = "Тип в объявлении экрана не найден, поэтому StrataAppModule не создан"
 private const val UNRESOLVED_CONTRACT = "Тип контракта не найден, поэтому StrataAppModule не создан"
+private const val UNRESOLVED_ACTIVITY = "Тип в объявлении Activity не найден, поэтому StrataAppModule не создан"
 private const val UNRESOLVED_STACK = "Модуль из @StackModules не найден, поэтому StrataAppModule не создан"
 
@@ -55,4 +57,5 @@ internal class ScreenEntryProcessor(
     )
     private val stackModulesEntries = StackModulesEntries(codeGenerator, logger)
+    private val activityEntries = ActivityEntries(codeGenerator)
     private val ownScreens = mutableSetOf<IndexedScreen>()
 
@@ -73,9 +76,12 @@ internal class ScreenEntryProcessor(
         contractEntries.processNew(resolver)
         stackModulesEntries.processNew(resolver)
+        activityEntries.processNew(resolver)
         val unresolvedContracts = contractEntries.unresolved
         val unresolvedStacks = stackModulesEntries.unresolved
         val unresolved = unresolvedEntries.associateWith { _ -> UNRESOLVED_ENTRY } +
             unresolvedContracts.associateWith { _ -> UNRESOLVED_CONTRACT } +
-            unresolvedStacks.associateWith { _ -> UNRESOLVED_STACK }
+            unresolvedStacks.associateWith { _ -> UNRESOLVED_STACK } +
+            activityEntries.unresolved
+                .associateWith { _ -> UNRESOLVED_ACTIVITY }
         ownDeclarations.updateDuplicates(resolver)
         ownInjectedClasses.update(resolver)
```
- [x] 3. Запустить `./gradlew :strata-dagger:updateLegacyAbi` — `BUILD SUCCESSFUL`; в `strata-dagger/api/android/strata-dagger.api` добавился `ActivityIndex`, ничего не удалено
- [x] 4. Запустить `./gradlew :strata-dagger-ksp:test --tests '*ActivityEntriesSpec*'` — `BUILD SUCCESSFUL`
- [x] 5. Запустить `./gradlew :strata-dagger:check :strata-dagger-ksp:check` — `BUILD SUCCESSFUL`
- [x] 6. Коммит — тест и код вместе

### Приёмка
- [x] Запустить `./gradlew :strata-dagger:check :strata-dagger-ksp:check` — `BUILD SUCCESSFUL`
- [x] Что даёт этот PR — проверено: граф собирается с Dagger, `ActivityCloser` видит только Router, `StackSlot` — только View
- [x] Крайние случаи обработаны: свои базовые классы и `typealias`; тип данных создаёт другой процессор; Activity без данных и переходов

## PR 8: Приложение отдаёт `ActivityFactories`
**Объём:** `strata-dagger-ksp` — сборка Activity в граф приложения; 15 файлов

### Задача 10: Activity в `StrataAppModule`
- Создать: `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/index/IndexedActivity.kt` — Activity из указателя
- Создать: `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/code/ActivityFactoriesCode.kt` — функция модуля; вход: `createActivityFactoriesProvider(stacks): FunSpec`
- Изменить: `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/index/IndexReader.kt:16,25,31,47`, `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/index/IndexedModules.kt:5,25` — чтение указателей
- Изменить: `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/activity/ActivityEntries.kt:7,14,19,45`, `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/ScreenEntryProcessor.kt:114` — Activity самого приложения
- Изменить: `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/app/CreateAppStacks.kt:7,13,27`, `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/code/AppStack.kt:3` — Activity стека
- Изменить: `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/app/AppGenerator.kt:18,81,112,167`, `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/code/AppFile.kt:22,35,47,104` — созданный код
- Изменить: `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/code/StrataNames.kt:35`, `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/symbol/StrataTypes.kt:7` — имена
- Изменить: `strata-dagger-ksp/src/test/kotlin/io/github/nakulov/strata/dagger/ksp/fixture/CompileEntry.kt:52` — Android с подключённым модулем
- Создать: `strata-dagger-ksp/src/test/kotlin/io/github/nakulov/strata/dagger/ksp/code/ActivityFactoriesCodeSpec.kt`, `strata-dagger-ksp/src/test/kotlin/io/github/nakulov/strata/dagger/ksp/code/ActivityFactoriesCodeSpecData.kt`

- [x] 1. Тест: Activity из модуля и из приложения, приложение без Activity

`CompileEntry.kt`:
```diff
@@ -52,4 +52,13 @@ internal fun compileAndroid(vararg sources: String): CompiledEntry {
 }
 
+// Как compileAndroid, но с собранным раньше модулем в classpath; классы Android в нём уже есть.
+internal fun compileAndroidWithLibrary(library: CompiledEntry, vararg sources: String): CompiledEntry {
+    return compile(
+        sources.toList(),
+        library.classpath,
+        isDesktop = false,
+    )
+}
+
 @OptIn(ExperimentalCompilerApi::class)
 private fun compile(
```
`ActivityFactoriesCodeSpec.kt`:
```kotlin
package io.github.nakulov.strata.dagger.ksp.code

import io.github.nakulov.kotestkit.TestOptions
import io.github.nakulov.kotestkit.case
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.kotestkit.withGivens
import io.github.nakulov.strata.dagger.ksp.SCREEN_CODE
import io.github.nakulov.strata.dagger.ksp.fixture.compileAndroid
import io.github.nakulov.strata.dagger.ksp.fixture.compileAndroidWithLibrary
import io.github.nakulov.strata.dagger.ksp.makeCompiled
import io.kotest.core.spec.style.BehaviorSpec

class ActivityFactoriesCodeSpec : BehaviorSpec({
    // Модуль с internal Activity в своём стеке: приложение видит только её модуль Dagger.
    val library = compileAndroid(SCREEN_CODE, makeActivityLibrary())

    shouldReturnTest(expected = makeCompiled(), options = TestOptions(name = "модуль с Activity собирается")) {
        library.outcome
    }

    withGivens(
        nameFn = { case -> "приложение на Android: ${case.arg1}" },
        // ViewModel своей Activity лежит в подключённом модуле: приложение не считает её забытой.
        case(
            arg1 = "Activity в подключённом модуле и в самом приложении",
            arg2 = compileAndroidWithLibrary(library, makeActivitiesApp()),
            arg3 = ACTIVITIES_MODULE_CODE,
        ),
        case(
            arg1 = "без Activity",
            arg2 = compileAndroid(SCREEN_CODE, makeNoActivitiesApp()),
            arg3 = NO_ACTIVITIES_MODULE_CODE,
        ),
    ) { _, app, expected ->
        shouldReturnTest(expected = makeCompiled(), options = TestOptions(name = "собирается с Dagger")) {
            app.outcome
        }
        shouldReturnTest(expected, options = TestOptions(name = "текст StrataAppModule")) {
            app.files["StrataAppModule.kt"]
        }
    }
})
```
`ActivityFactoriesCodeSpecData.kt`:
```kotlin
package io.github.nakulov.strata.dagger.ksp.code

import io.github.nakulov.strata.dagger.ksp.VIEW_MODEL_CODE

const val ACTIVITIES_MODULE_CODE = """@file:OptIn(StrataDaggerGeneratedApi::class)

package app

import dagger.BindsInstance
import dagger.Module
import dagger.Provides
import dagger.Subcomponent
import io.github.nakulov.strata.dagger.StrataDaggerGeneratedApi
import io.github.nakulov.strata.dagger.activity.ActivityFactories
import io.github.nakulov.strata.dagger.activity.ActivityStackComponent
import io.github.nakulov.strata.dagger.stack.MainStack
import io.github.nakulov.strata.dagger.stack.NoScreensModule
import io.github.nakulov.strata.dagger.stack.StackFactory
import io.github.nakulov.strata.dagger.stack.StackLifecycle
import io.github.nakulov.strata.dagger.stack.StackScope
import kotlin.OptIn
import kotlin.String
import kotlin.collections.List
import kotlin.collections.Map
import search.FilterActivityEntryModule
import search.FilterStack
import search.SearchEntryModule

@Module(subcomponents = [
  MainStackComponent::class,
  FilterStackComponent::class,
])
internal object StrataAppModule {
  private val stacksByRoute: Map<String, List<String>> = mapOf(
        "search.SearchRoute" to listOf("search.FilterStack"),
      )

  @Provides
  public fun provideMainStack(components: MainStackComponent.Factory): StackFactory<MainStack> = StackFactory(MainStack::class, stacksByRoute) { lifecycle -> components.create(lifecycle) }

  @Provides
  public fun provideFilterStack(components: FilterStackComponent.Factory): StackFactory<FilterStack> = StackFactory(FilterStack::class, stacksByRoute) { lifecycle -> components.create(lifecycle) }

  @Provides
  public fun provideActivityFactories(mainStack: StackFactory<MainStack>, filterStack: StackFactory<FilterStack>): ActivityFactories = ActivityFactories(mapOf(
    "app.MainActivity" to mainStack,
    "search.FilterActivity" to filterStack,
  ))
}

@Subcomponent(modules = [
  NoScreensModule::class,
  MainActivityEntryModule::class,
])
@StackScope
internal interface MainStackComponent : ActivityStackComponent {
  @Subcomponent.Factory
  public interface Factory {
    public fun create(@BindsInstance lifecycle: StackLifecycle): MainStackComponent
  }
}

@Subcomponent(modules = [
  NoScreensModule::class,
  SearchEntryModule::class,
  FilterActivityEntryModule::class,
])
@StackScope
internal interface FilterStackComponent : ActivityStackComponent {
  @Subcomponent.Factory
  public interface Factory {
    public fun create(@BindsInstance lifecycle: StackLifecycle): FilterStackComponent
  }
}
"""

const val NO_ACTIVITIES_MODULE_CODE = """@file:OptIn(StrataDaggerGeneratedApi::class)

package app

import dagger.BindsInstance
import dagger.Module
import dagger.Provides
import dagger.Subcomponent
import io.github.nakulov.strata.dagger.StrataDaggerGeneratedApi
import io.github.nakulov.strata.dagger.activity.ActivityFactories
import io.github.nakulov.strata.dagger.stack.MainStack
import io.github.nakulov.strata.dagger.stack.NoScreensModule
import io.github.nakulov.strata.dagger.stack.StackComponent
import io.github.nakulov.strata.dagger.stack.StackFactory
import io.github.nakulov.strata.dagger.stack.StackLifecycle
import io.github.nakulov.strata.dagger.stack.StackScope
import kotlin.OptIn
import kotlin.String
import kotlin.collections.List
import kotlin.collections.Map

@Module(subcomponents = [
  MainStackComponent::class,
])
internal object StrataAppModule {
  private val stacksByRoute: Map<String, List<String>> = emptyMap()

  @Provides
  public fun provideMainStack(components: MainStackComponent.Factory): StackFactory<MainStack> = StackFactory(MainStack::class, stacksByRoute) { lifecycle -> components.create(lifecycle) }

  @Provides
  public fun provideActivityFactories(): ActivityFactories = ActivityFactories(emptyMap())
}

@Subcomponent(modules = [
  NoScreensModule::class,
])
@StackScope
internal interface MainStackComponent : StackComponent {
  @Subcomponent.Factory
  public interface Factory {
    public fun create(@BindsInstance lifecycle: StackLifecycle): MainStackComponent
  }
}
"""

fun makeActivityLibrary(): String {
    return """
        package search

        $ACTIVITY_IMPORTS

        interface FilterStack : Stack

        @ScreenEntry(stack = FilterStack::class)
        internal val searchEntry = createScreenEntry<SearchRoute, SearchView, SearchViewModel>()
        $VIEW_MODEL_CODE

        class ActivityView @Inject constructor(
            private val stack: StackSlot,
        ) : StrataView<SearchViewState, NoEvents, NoActions>() {
            @Composable
            override fun Content(state: SearchViewState, actions: NoActions) = stack.Content(Modifier)
        }
        ${makeViewModelCode(name = "FilterViewModel")}
        ${makeViewModelCode(name = "MainViewModel")}
        ${makeActivityClass(name = "Filter", annotation = "@ActivityEntry(stack = FilterStack::class)")}
    """
}

fun makeActivitiesApp(): String {
    return """
        package app

        $ACTIVITY_IMPORTS
        import search.*

        $APP_COMPONENT_CODE
        ${makeActivityClass(name = "Main", annotation = "@ActivityEntry")}
    """
}

fun makeNoActivitiesApp(): String {
    return """
        package app

        import dagger.Component
        import io.github.nakulov.strata.dagger.activity.*
        import io.github.nakulov.strata.dagger.app.StrataApp

        $APP_COMPONENT_CODE
    """
}

private const val APP_COMPONENT_CODE = """
        @StrataApp
        @Component(modules = [StrataAppModule::class])
        interface AppComponent {
            fun getActivityFactories(): ActivityFactories
        }"""

private const val ACTIVITY_IMPORTS = """
        import androidx.compose.runtime.Composable
        import androidx.compose.ui.Modifier
        import dagger.Component
        import io.github.nakulov.strata.dagger.activity.*
        import io.github.nakulov.strata.dagger.app.StrataApp
        import io.github.nakulov.strata.dagger.entry.*
        import io.github.nakulov.strata.dagger.stack.*
        import io.github.nakulov.strata.navigation.Route
        import io.github.nakulov.strata.screen.news.*
        import io.github.nakulov.strata.screen.view.*
        import io.github.nakulov.strata.screen.viewmodel.StrataViewModel
        import javax.inject.Inject
        import kotlinx.coroutines.flow.MutableStateFlow"""

private fun makeViewModelCode(name: String): String {
    return """
        class $name @Inject constructor() : StrataViewModel<SearchViewState, NoEvents, NoActions, NoNavigationRouter>(
            features = emptyList(),
            eventClass = NoEvents::class,
        ) {
            override val viewState = MutableStateFlow(SearchViewState())
            override val actions: NoActions = NoActions
        }"""
}

private fun makeActivityClass(name: String, annotation: String): String {
    val viewModel = "${name}ViewModel"
    return """
        $annotation
        internal class ${name}Activity :
            InjectedActivity<SearchViewState, NoEvents, NoActions, NoNavigationRouter, ActivityView, $viewModel>(
                $viewModel::class,
            ) {
            override val startRoute: Route = SearchRoute
        }"""
}
```
- [x] 2. Минимальный код: указатели Activity попадают в стеки и в `ActivityFactories`

`IndexedActivity.kt`:
```kotlin
package io.github.nakulov.strata.dagger.ksp.index

import com.squareup.kotlinpoet.ClassName

// Activity, какой её знает указатель: модуль Dagger, имя класса для JVM и стек.
internal data class IndexedActivity(
    val module: ClassName,
    val activity: String,
    val stack: ClassName,
)
```
`IndexedModules.kt`:
```diff
@@ -5,9 +5,10 @@ import io.github.nakulov.strata.dagger.ksp.injected.InjectedClass
 import io.github.nakulov.strata.dagger.ksp.route.RouteEntry
 
-// Всё, что приложение знает о модулях: экраны и контракты попадают в него сами, а по классам с @Inject и полным именам
-// использованных классов оно находит забытые.
+// Всё, что приложение знает о модулях: экраны, контракты и Activity попадают в него сами, а по классам с @Inject и
+// полным именам использованных классов оно находит забытые.
 internal data class IndexedModules(
     val screens: Set<IndexedScreen>,
     val contracts: Set<IndexedContract>,
+    val activities: Set<IndexedActivity>,
     val injected: Set<InjectedClass>,
     val used: Set<String>,
@@ -25,4 +26,5 @@ internal data class IndexedModules(
             screens = screens + other.screens,
             contracts = contracts + other.contracts,
+            activities = activities + other.activities,
             injected = injected + other.injected,
             used = used + other.used,
```
`IndexReader.kt`:
```diff
@@ -16,5 +16,5 @@ import io.github.nakulov.strata.dagger.ksp.symbol.getArgument
 private const val PACKAGE_SEPARATOR = "."
 
-// Находит экраны, контракты и классы с @Inject по указателям подключённых модулей.
+// Находит экраны, контракты, Activity и классы с @Inject по указателям подключённых модулей.
 internal class IndexReader {
 
@@ -25,4 +25,5 @@ internal class IndexReader {
             .toList()
         val screens = findAnnotations(indexes, StrataNames.moduleIndex)
+        val activities = findAnnotations(indexes, StrataNames.activityIndex)
         return IndexedModules(
             screens = screens.map { annotation -> readScreen(annotation) }
@@ -31,8 +32,10 @@ internal class IndexReader {
                 .map { annotation -> readContract(annotation) }
                 .toSet(),
+            activities = activities.map { annotation -> readActivity(annotation) }
+                .toSet(),
             injected = findAnnotations(indexes, StrataNames.injectedIndex)
                 .map { annotation -> readInjected(annotation) }
                 .toSet(),
-            used = screens.flatMap { annotation -> readUses(annotation) }
+            used = (screens + activities).flatMap { annotation -> readUses(annotation) }
                 .toSet(),
         )
@@ -47,4 +50,12 @@ internal class IndexReader {
     }
 
+    private fun readActivity(annotation: KSAnnotation): IndexedActivity {
+        return IndexedActivity(
+            module = readClass(annotation, name = "module"),
+            activity = annotation.getArgument(name = "activity") as String,
+            stack = readClass(annotation, name = "stack"),
+        )
+    }
+
     private fun readInjected(annotation: KSAnnotation): InjectedClass {
         return InjectedClass(
```
`ActivityEntries.kt`:
```diff
@@ -7,4 +7,5 @@ import com.google.devtools.ksp.symbol.KSClassDeclaration
 import com.squareup.kotlinpoet.ksp.writeTo
 import io.github.nakulov.strata.dagger.ksp.code.createActivityIndexFile
+import io.github.nakulov.strata.dagger.ksp.index.IndexedActivity
 import io.github.nakulov.strata.dagger.ksp.symbol.StrataTypes
 
@@ -14,4 +15,11 @@ internal class ActivityEntries(
 ) {
 
+    val activities: Set<IndexedActivity>
+        get() = ownActivities
+
+    // Полные имена классов, из которых собраны Activity.
+    val usedClasses: Set<String>
+        get() = ownUsedClasses
+
     // Классы последнего прохода, у которых один из типов ещё не найден: KSP покажет их на следующем.
     val unresolved: List<KSClassDeclaration>
@@ -19,4 +27,6 @@ internal class ActivityEntries(
 
     private val reader = ActivityEntryReader()
+    private val ownActivities = mutableSetOf<IndexedActivity>()
+    private val ownUsedClasses = mutableSetOf<String>()
     private var unresolvedClasses = emptyList<KSClassDeclaration>()
 
@@ -45,4 +55,12 @@ internal class ActivityEntries(
         createActivityFile(entry, names).writeTo(codeGenerator, dependencies)
         indexFile.writeTo(codeGenerator, dependencies)
+        val viewModel = entry.viewModel
+        ownUsedClasses += viewModel.canonicalName
+        ownActivities += IndexedActivity(
+            module = names.module,
+            activity = entry.activity
+                .reflectionName(),
+            stack = entry.stack,
+        )
     }
 }
```
`ScreenEntryProcessor.kt`:
```diff
@@ -114,6 +114,7 @@ internal class ScreenEntryProcessor(
             screens = ownScreens,
             contracts = contractEntries.contracts,
+            activities = activityEntries.activities,
             injected = ownInjectedClasses.classes,
-            used = usedClasses,
+            used = usedClasses + activityEntries.usedClasses,
         )
     }
```
`StrataTypes.kt`:
```diff
@@ -7,4 +7,5 @@ internal object StrataTypes {
     const val ACTIVITY_ENTRY = "io.github.nakulov.strata.dagger.activity.ActivityEntry"
     const val INJECTED_ACTIVITY = "io.github.nakulov.strata.dagger.activity.InjectedActivity"
+    const val ACTIVITY_FACTORIES = "io.github.nakulov.strata.dagger.activity.ActivityFactories"
     const val CONTRACT_ENTRY = "io.github.nakulov.strata.dagger.contract.ContractEntry"
     const val VIEW_MODEL = "io.github.nakulov.strata.screen.viewmodel.StrataViewModel"
```
`StrataNames.kt`:
```diff
@@ -35,4 +35,6 @@ internal object StrataNames {
     val activityComponent = ClassName(DAGGER_ACTIVITY, "ActivityComponent")
     val activityComponentFactory = ClassName(DAGGER_ACTIVITY, "ActivityComponentFactory")
+    val activityFactories = ClassName.bestGuess(StrataTypes.ACTIVITY_FACTORIES)
+    val activityStackComponent = ClassName(DAGGER_ACTIVITY, "ActivityStackComponent")
     val activityRouterFactory = ClassName(DAGGER_ACTIVITY, "ActivityRouterFactory")
     val activityViewFactory = ClassName(DAGGER_ACTIVITY, "ActivityViewFactory")
```
`AppStack.kt`:
```diff
@@ -3,8 +3,10 @@ package io.github.nakulov.strata.dagger.ksp.code
 import com.squareup.kotlinpoet.ClassName
 
-// Стек приложения: name — основа имён созданного кода, modules — модули его компонента по порядку.
+// Стек приложения: name — основа имён созданного кода, modules — модули его компонента по порядку, activities —
+// полные имена Activity, которые его открывают.
 internal data class AppStack(
     val stack: ClassName,
     val name: String,
     val modules: List<ClassName>,
+    val activities: List<String>,
 )
```
`CreateAppStacks.kt`:
```diff
@@ -7,5 +7,5 @@ import io.github.nakulov.strata.dagger.ksp.code.AppStack
 import io.github.nakulov.strata.dagger.ksp.code.StrataNames
 import io.github.nakulov.strata.dagger.ksp.code.getStackModulesName
-import io.github.nakulov.strata.dagger.ksp.index.IndexedScreen
+import io.github.nakulov.strata.dagger.ksp.index.IndexedModules
 import io.github.nakulov.strata.dagger.ksp.symbol.StrataTypes
 import io.github.nakulov.strata.dagger.ksp.symbol.hasAnnotation
@@ -13,12 +13,16 @@ import io.github.nakulov.strata.dagger.ksp.symbol.hasAnnotation
 private const val STACK_SUFFIX = "Stack"
 
-// Стеки, у которых есть экраны, и основной — всегда. Порядок — по имени: созданный код не зависит от порядка модулей в
-// classpath.
-internal fun createAppStacks(resolver: Resolver, screens: Set<IndexedScreen>): List<AppStack> {
-    val screensByStack = screens.groupBy { screen ->
-        val entry = screen.routeEntry
-        entry.stack
-    }
-    val stacks = (screensByStack.keys + StrataNames.mainStack).sorted()
+// Стеки, у которых есть экраны или Activity, и основной — всегда. Порядок — по имени: созданный код не зависит от
+// порядка модулей в classpath.
+internal fun createAppStacks(resolver: Resolver, indexed: IndexedModules): List<AppStack> {
+    val screensByStack = indexed.screens
+        .groupBy { screen ->
+            val entry = screen.routeEntry
+            entry.stack
+        }
+    val activitiesByStack = indexed.activities
+        .sortedBy { activity -> activity.activity }
+        .groupBy { activity -> activity.stack }
+    val stacks = (screensByStack.keys + activitiesByStack.keys + StrataNames.mainStack).sorted()
     val shortNames = stacks.map { stack -> createShortName(stack) }
     return stacks.map { stack ->
@@ -27,9 +31,12 @@ internal fun createAppStacks(resolver: Resolver, screens: Set<IndexedScreen>): L
             .map { screen -> screen.module }
             .sorted()
+        val activities = activitiesByStack[stack].orEmpty()
         AppStack(
             stack = stack,
             name = shortName.takeIf { _ -> shortNames.count { name -> name == shortName } == 1 }
                 ?: createLongName(stack),
-            modules = findStackModules(resolver, stack) + screenModules,
+            modules = findStackModules(resolver, stack) + screenModules +
+                activities.map { activity -> activity.module },
+            activities = activities.map { activity -> activity.activity },
         )
     }
```
`ActivityFactoriesCode.kt`:
```kotlin
package io.github.nakulov.strata.dagger.ksp.code

import com.squareup.kotlinpoet.CodeBlock
import com.squareup.kotlinpoet.FunSpec
import com.squareup.kotlinpoet.ParameterSpec
import com.squareup.kotlinpoet.ParameterizedTypeName.Companion.parameterizedBy
import com.squareup.kotlinpoet.joinToCode
import dagger.Provides

// Отдаёт ActivityFactories: какая Activity какой стек открывает. Имена, а не классы: Activity чужого модуля может быть
// internal.
internal fun createActivityFactoriesProvider(stacks: List<AppStack>): FunSpec {
    val usedStacks = stacks.filter { stack -> stack.activities.isNotEmpty() }
    val parameters = usedStacks.map { stack ->
        ParameterSpec(getParameterName(stack), StrataNames.stackFactory.parameterizedBy(stack.stack))
    }
    val entries = usedStacks.flatMap { stack ->
        stack.activities.map { activity ->
            CodeBlock.of(
                format = "%S to %N",
                activity,
                getParameterName(stack),
            )
        }
    }
    val map = if (entries.isEmpty()) {
        CodeBlock.of(format = "emptyMap()")
    } else {
        entries.joinToCode(
            separator = ",\n",
            prefix = "mapOf(\n⇥",
            suffix = ",\n⇤)",
        )
    }
    return FunSpec.builder(name = "provideActivityFactories")
        .addAnnotation(Provides::class)
        .addParameters(parameters)
        .returns(StrataNames.activityFactories)
        .addStatement(
            format = "return·%T(%L)",
            StrataNames.activityFactories,
            map,
        )
        .build()
}

private fun getParameterName(stack: AppStack): String {
    return stack.name
        .replaceFirstChar { char -> char.lowercase() }
}
```
`AppFile.kt`:
```diff
@@ -22,5 +22,5 @@ private const val STACKS_BY_ROUTE = "stacksByRoute"
 
 // Граф приложения: модуль, который подключает пользователь, и по компоненту на стек. stacksByRoute — полные имена
-// стеков по полному имени маршрута.
+// стеков по полному имени маршрута. isAndroid — на desktop классов Activity нет, и их фабрик граф не отдаёт.
 internal fun createAppFile(
     packageName: String,
@@ -28,4 +28,5 @@ internal fun createAppFile(
     contractModules: List<ClassName>,
     stacksByRoute: Map<String, List<String>>,
+    isAndroid: Boolean,
 ): FileSpec {
     val componentByStack = stacks.associateWith { stack -> ClassName(packageName, stack.name + "Component") }
@@ -35,8 +36,11 @@ internal fun createAppFile(
         stacksByRoute,
     )
+    if (isAndroid) {
+        appModule.addFunction(createActivityFactoriesProvider(stacks))
+    }
     return FileSpec.builder(ClassName(packageName, StrataNames.APP_MODULE))
         .addAnnotation(createGeneratedApiOptIn())
-        .addType(appModule)
-        .addTypes(componentByStack.map { (stack, component) -> createStackComponent(component, stack.modules) })
+        .addType(appModule.build())
+        .addTypes(componentByStack.map { (stack, component) -> createStackComponent(component, stack) })
         .build()
 }
@@ -47,5 +51,5 @@ private fun createAppModule(
     contractModules: List<ClassName>,
     stacksByRoute: Map<String, List<String>>,
-): TypeSpec {
+): TypeSpec.Builder {
     val components = componentByStack.values
     val module = AnnotationSpec.builder(Module::class)
@@ -59,5 +63,4 @@ private fun createAppModule(
         .addProperty(createStacksProperty(stacksByRoute))
         .addFunctions(componentByStack.map { (stack, component) -> createStackProvider(stack, component) })
-        .build()
 }
 
@@ -104,6 +107,7 @@ private fun createStackProvider(stack: AppStack, component: ClassName): FunSpec
 }
 
-private fun createStackComponent(component: ClassName, stackModules: List<ClassName>): TypeSpec {
-    val modules = createModuleList(name = "modules", modules = listOf(StrataNames.noScreensModule) + stackModules)
+private fun createStackComponent(component: ClassName, stack: AppStack): TypeSpec {
+    val base = if (stack.activities.isEmpty()) StrataNames.stackComponent else StrataNames.activityStackComponent
+    val modules = createModuleList(name = "modules", modules = listOf(StrataNames.noScreensModule) + stack.modules)
     val subcomponent = AnnotationSpec.builder(Subcomponent::class)
         .addMember(modules)
@@ -112,5 +116,5 @@ private fun createStackComponent(component: ClassName, stackModules: List<ClassN
     return TypeSpec.interfaceBuilder(component)
         .addModifiers(KModifier.INTERNAL)
-        .addSuperinterface(StrataNames.stackComponent)
+        .addSuperinterface(base)
         .addAnnotation(subcomponent)
         .addAnnotation(StrataNames.stackScope)
```
`AppGenerator.kt`:
```diff
@@ -18,4 +18,5 @@ import io.github.nakulov.strata.dagger.ksp.index.IndexedModules
 import io.github.nakulov.strata.dagger.ksp.injected.findUnusedMessages
 import io.github.nakulov.strata.dagger.ksp.route.RouteEntry
+import io.github.nakulov.strata.dagger.ksp.symbol.StrataTypes
 
 private const val APP_PLUGIN_OPTION = "strata.dagger.appPlugin"
@@ -81,11 +82,11 @@ internal class AppGenerator(
             screens = indexed.screens - own.screens,
             contracts = indexed.contracts - own.contracts,
+            activities = indexed.activities - own.activities,
         )
         val all = connected + own
-        val stacks = createAppStacks(resolver, all.screens)
-        val stackMessages = findStackMessages(
+        val stacks = createAppStacks(resolver, all)
+        val messages = findAppDuplicates(connected, own) + findStackMessages(
             resolver,
             all,
             stacks,
         )
-        val messages = findAppDuplicates(connected, own) + stackMessages
@@ -112,4 +113,5 @@ internal class AppGenerator(
                         modules = all,
                         stacks = stacks,
+                        isAndroid = resolver.getClassDeclarationByName(StrataTypes.ACTIVITY_FACTORIES) != null,
                     )
                 }
@@ -167,4 +170,5 @@ internal class AppGenerator(
         modules: IndexedModules,
         stacks: List<AppStack>,
+        isAndroid: Boolean,
     ) {
         // Порядок — по имени: созданный код не зависит от порядка модулей в classpath.
@@ -176,4 +180,5 @@ internal class AppGenerator(
                 .sorted(),
             stacksByRoute = createStacksByRoute(modules.routeEntries),
+            isAndroid = isAndroid,
         )
         // aggregating: новый экран или контракт меняет StrataAppModule, хотя сам компонент не правили.
```
- [x] 3. Запустить `./gradlew :strata-dagger-ksp:test --tests '*ActivityFactoriesCodeSpec*'` — `BUILD SUCCESSFUL`
- [x] 4. Запустить `./gradlew :strata-dagger-ksp:check` — `BUILD SUCCESSFUL`: на desktop созданный код прежний (`AppGeneratorSpec`)
- [x] 5. Коммит — тест и код вместе

### Приёмка
- [x] Запустить `./gradlew :strata-dagger-ksp:check` — `BUILD SUCCESSFUL`
- [x] Что даёт этот PR — проверено: приложение находит `internal` Activity подключённого модуля и свою
- [x] Крайние случаи обработаны: приложение без Activity; ViewModel Activity лежит в другом модуле и не считается забытой

## PR 9: Ошибка в объявлении Activity видна на её строке
**Объём:** `strata-dagger-ksp` — сообщения; `strata-dagger` — README; 15 файлов

### Задача 11: Ошибки объявления Activity
- Создать в `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/activity/`: `ActivityReading.kt` — исход чтения; `ActivityParts.kt` — типы частей; `FindActivityMessages.kt` — ошибки, вход: `findActivityMessages(activity, stack, parts): List<String>`
- Создать: `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/entry/FindPrivateStackMessage.kt` — ошибка, общая для экрана и Activity
- Создать: `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/symbol/FindChildClasses.kt` — наследники класса в модуле; вход: `Resolver.findChildClasses(baseName)`
- Изменить: `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/activity/ActivityEntryReader.kt:1,23,61,71,79`, `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/activity/ActivityEntries.kt:3,29` — отказы вместо `null`
- Изменить: `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/ScreenEntryProcessor.kt:57` — логгер
- Изменить: `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/entry/FindPlaceMessages.kt:9`, `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/injected/InjectedClassFinder.kt:1,15` — вызывают общие функции
- Изменить: `strata-dagger-ksp/src/main/kotlin/io/github/nakulov/strata/dagger/ksp/app/AppGenerator.kt:105,146,152` — стек Activity без экранов
- Создать: `strata-dagger-ksp/src/test/kotlin/io/github/nakulov/strata/dagger/ksp/activity/FindActivityMessagesSpec.kt`, `strata-dagger-ksp/src/test/kotlin/io/github/nakulov/strata/dagger/ksp/activity/FindActivityMessagesSpecData.kt`
- Изменить: `strata-dagger/README.md:228,249,349,368` — Activity, маршрут в другую Activity, ошибки
- Изменить: `strata-dagger/src/commonMain/kotlin/io/github/nakulov/strata/dagger/entry/ScreenEntry.kt:11` — KDoc

- [ ] 1. Падающий тест: шесть ошибок и два случая без ошибки

`FindActivityMessagesSpec.kt`:
```kotlin
package io.github.nakulov.strata.dagger.ksp.activity

import io.github.nakulov.kotestkit.case
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.kotestkit.withGivens
import io.github.nakulov.strata.dagger.ksp.SCREEN_CODE
import io.github.nakulov.strata.dagger.ksp.fixture.compileAndroid
import io.github.nakulov.strata.dagger.ksp.makeCompiled
import io.kotest.core.spec.style.BehaviorSpec

class FindActivityMessagesSpec : BehaviorSpec({
    withGivens(
        nameFn = { case -> "Activity с ошибкой: ${case.arg1}" },
        case(
            arg1 = "нет @ActivityEntry",
            arg2 = makeForgottenActivity(),
            arg3 = makeForgottenActivityError(),
        ),
        case(
            arg1 = "@ActivityEntry не на наследнике InjectedActivity",
            arg2 = makeNotActivity(),
            arg3 = makeNotActivityError(),
        ),
        case(
            arg1 = "@ActivityEntry на абстрактной базе",
            arg2 = makeAbstractActivity(),
            arg3 = makeAbstractActivityError(),
        ),
        // Все ошибки сразу: иначе их пришлось бы исправлять по одной за сборку.
        case(
            arg1 = "private класс и стек, @ScreenScope на View, @StackScope на частях",
            arg2 = makeMistakenActivity(),
            arg3 = makeMistakenActivityErrors(),
        ),
        case(
            arg1 = "приложению: в стеке Activity нет экранов",
            arg2 = makeEmptyStackActivity(),
            arg3 = makeEmptyStackActivityErrors(),
        ),
        case(
            arg1 = "приложению: стек Activity не найден",
            arg2 = makeMissingStackActivity(),
            arg3 = makeMissingStackActivityErrors(),
        ),
    ) { _, code, expected ->
        shouldReturnTest(expected) { compileAndroid(SCREEN_CODE, code).outcome }
    }

    withGivens(
        nameFn = { case -> "ошибки нет: ${case.arg1}" },
        case(arg1 = "абстрактная база без @ActivityEntry", arg2 = makeBaseActivity()),
        case(arg1 = "обычная Activity без InjectedActivity", arg2 = makePlainAndroidActivity()),
    ) { _, code ->
        shouldReturnTest(expected = makeCompiled()) { compileAndroid(SCREEN_CODE, code).outcome }
    }
})
```
`FindActivityMessagesSpecData.kt`:
```kotlin
package io.github.nakulov.strata.dagger.ksp.activity

import io.github.nakulov.strata.dagger.ksp.COMPILATION_ERROR

private const val ACTIVITY_PLACE = "Source1.kt:18"
private const val APP_PLACE = "Source1.kt:20"
private const val APP_MODULE_UNRESOLVED_TEXT = "e: [ksp] ComponentProcessingStep was unable to process " +
    "'search.AppComponent' because 'StrataAppModule' could not be resolved."
private const val IMPORTS = """
        import androidx.compose.runtime.Composable
        import dagger.Component
        import io.github.nakulov.strata.dagger.activity.*
        import io.github.nakulov.strata.dagger.app.StrataApp
        import io.github.nakulov.strata.dagger.scope.ScreenScope
        import io.github.nakulov.strata.dagger.stack.*
        import io.github.nakulov.strata.navigation.Route
        import io.github.nakulov.strata.screen.log.StrataScreenLogger
        import io.github.nakulov.strata.screen.news.*
        import io.github.nakulov.strata.screen.view.*
        import io.github.nakulov.strata.screen.viewmodel.StrataViewModel
        import javax.inject.Inject
        import kotlinx.coroutines.flow.MutableStateFlow"""
private const val ACTIVITY_BASE =
    "InjectedActivity<SearchViewState, NoEvents, NoActions, MainRouter, MainView, MainViewModel>(MainViewModel::class)"
private const val START_ROUTE = "override val startRoute: Route = SearchRoute"

fun makeForgottenActivity(): String {
    return makeCode(code = "class MainActivity : $ACTIVITY_BASE { $START_ROUTE }")
}

fun makeForgottenActivityError(): List<String> {
    return listOf(
        COMPILATION_ERROR,
        "$ACTIVITY_PLACE: Добавь @ActivityEntry классу MainActivity: части Activity создаёт Dagger",
    )
}

fun makeNotActivity(): String {
    return makeCode(code = "@ActivityEntry class SearchHelper")
}

fun makeNotActivityError(): List<String> {
    return listOf(
        COMPILATION_ERROR,
        "$ACTIVITY_PLACE: @ActivityEntry ставится на Activity: унаследуй SearchHelper от InjectedActivity",
    )
}

fun makeAbstractActivity(): String {
    return makeCode(code = "@ActivityEntry abstract class BaseActivity : $ACTIVITY_BASE")
}

fun makeAbstractActivityError(): List<String> {
    return listOf(
        COMPILATION_ERROR,
        "$ACTIVITY_PLACE: @ActivityEntry ставится на саму Activity, а не на базовый класс: убери её с BaseActivity",
    )
}

fun makeMistakenActivity(): String {
    return makeCode(
        code = """@ActivityEntry(stack = FilterStack::class) private class MainActivity : $ACTIVITY_BASE { $START_ROUTE }
        private interface FilterStack : Stack""",
        viewScope = "@ScreenScope",
        partScope = "@StackScope",
    )
}

fun makeMistakenActivityErrors(): List<String> {
    return listOf(
        COMPILATION_ERROR,
        "$ACTIVITY_PLACE: MainActivity не может быть private: сделай её internal",
        "$ACTIVITY_PLACE: Стек FilterStack не может быть private: приложение его не увидит, убери private",
        "$ACTIVITY_PLACE: Убери @ScreenScope с MainView: View переживёт поворот и останется со старыми данными",
        "$ACTIVITY_PLACE: Убери @StackScope с MainViewModel: один объект достался бы всем экранам стека",
        "$ACTIVITY_PLACE: Убери @StackScope с MainRouter: один объект достался бы всем экранам стека",
    )
}

// Без StrataAppModule в modules: иначе добавилась бы ошибка Dagger о ненайденном модуле.
fun makeEmptyStackActivity(): String {
    return makeCode(
        code = """@StrataApp
        @Component
        interface AppComponent

        @ActivityEntry(stack = FilterStack::class)
        class MainActivity : $ACTIVITY_BASE { $START_ROUTE }
        interface FilterStack : Stack""",
    )
}

fun makeEmptyStackActivityErrors(): List<String> {
    return listOf(
        COMPILATION_ERROR,
        "$APP_PLACE: В FilterStack нет экранов: добавь @ScreenEntry(stack = FilterStack::class) или подключи " +
            "модуль с ними",
    )
}

fun makeMissingStackActivity(): String {
    return makeCode(
        code = """@ActivityEntry(stack = MissingStack::class) class MainActivity : $ACTIVITY_BASE { $START_ROUTE }

        @StrataApp
        @Component(modules = [StrataAppModule::class])
        interface AppComponent""",
    )
}

fun makeMissingStackActivityErrors(): List<String> {
    return listOf(
        COMPILATION_ERROR,
        "$ACTIVITY_PLACE: Тип в объявлении Activity не найден, поэтому StrataAppModule не создан",
        APP_MODULE_UNRESOLVED_TEXT,
    )
}

fun makeBaseActivity(): String {
    return makeCode(code = "abstract class BaseActivity : $ACTIVITY_BASE")
}

fun makePlainAndroidActivity(): String {
    return makeCode(code = "class AboutActivity : android.app.Activity()")
}

// Проверяемый код — первым после импортов: место ошибки у всех случаев одно.
private fun makeCode(
    code: String,
    viewScope: String = "",
    partScope: String = "",
): String {
    return """
        package search

        $IMPORTS

        $code

        $viewScope
        class MainView @Inject constructor() : StrataView<SearchViewState, NoEvents, NoActions>() {
            @Composable
            override fun Content(state: SearchViewState, actions: NoActions) = Unit
        }

        $partScope
        class MainRouter @Inject constructor(
            logger: StrataScreenLogger,
        ) : Router<NoNavigation, NoActions>(NoNavigation::class, logger) {
            override fun onNavigation(news: NoNavigation) = Unit
        }

        $partScope
        class MainViewModel @Inject constructor() : StrataViewModel<SearchViewState, NoEvents, NoActions, MainRouter>(
            features = emptyList(),
            eventClass = NoEvents::class,
        ) {
            override val viewState = MutableStateFlow(SearchViewState())
            override val actions: NoActions = NoActions
        }
    """
}
```
- [ ] 2. Запустить `./gradlew :strata-dagger-ksp:test --tests '*FindActivityMessagesSpec*'` — падает на проверке: «нет @ActivityEntry» ждёт `COMPILATION_ERROR` и «Добавь @ActivityEntry классу MainActivity…», получает `[OK]`
- [ ] 3. Минимальный код: чтение возвращает исход, сообщения — на строке класса

`ActivityReading.kt`:
```kotlin
package io.github.nakulov.strata.dagger.ksp.activity

// Чем закончилось чтение класса с @ActivityEntry.
internal sealed interface ActivityReading {

    data class Ready(
        val entry: ActivityEntryModel,
    ) : ActivityReading

    // Тип ещё не найден: его может создать другой процессор.
    data object Unresolved : ActivityReading

    data class Rejected(
        val messages: List<String>,
    ) : ActivityReading
}
```
`ActivityParts.kt`:
```kotlin
package io.github.nakulov.strata.dagger.ksp.activity

import com.google.devtools.ksp.symbol.KSType

// Типы частей, из которых собрана Activity.
internal data class ActivityParts(
    val view: KSType,
    val viewModel: KSType,
    val router: KSType,
)
```
`FindActivityMessages.kt`:
```kotlin
package io.github.nakulov.strata.dagger.ksp.activity

import com.google.devtools.ksp.isPrivate
import com.google.devtools.ksp.symbol.KSClassDeclaration
import io.github.nakulov.strata.dagger.ksp.entry.findPrivateStackMessage
import io.github.nakulov.strata.dagger.ksp.entry.findScopedViewMessage
import io.github.nakulov.strata.dagger.ksp.entry.findStackScopeMessages

// Ошибки в объявлении Activity, все типы которого известны. Чужую View ловит компилятор: её связывает InjectedActivity.
internal fun findActivityMessages(
    activity: KSClassDeclaration,
    stack: KSClassDeclaration,
    parts: ActivityParts,
): List<String> {
    val name = activity.simpleName
    return listOfNotNull(
        "${name.asString()} не может быть private: сделай её internal"
            .takeIf { _ -> activity.isPrivate() },
        findPrivateStackMessage(stack),
        findScopedViewMessage(parts.view),
    ) + findStackScopeMessages(parts = listOf(parts.view, parts.viewModel, parts.router))
}
```
`FindPrivateStackMessage.kt`:
```kotlin
package io.github.nakulov.strata.dagger.ksp.entry

import com.google.devtools.ksp.isPrivate
import com.google.devtools.ksp.symbol.KSClassDeclaration

// null — приложение видит стек. Ошибка одна у экрана, маршрута в другую Activity и самой Activity.
internal fun findPrivateStackMessage(stack: KSClassDeclaration): String? {
    val name = stack.simpleName
    return "Стек ${name.asString()} не может быть private: приложение его не увидит, убери private"
        .takeIf { _ -> stack.isPrivate() }
}
```
`FindPlaceMessages.kt`:
```diff
@@ -9,9 +9,7 @@ private const val PRIVATE_ENTRY = "Объявление экрана не мож
 // Ошибки места: видит ли созданный код объявление и его стек. Одни для экрана и для маршрута в другую Activity.
 internal fun findPlaceMessages(property: KSPropertyDeclaration, stack: KSClassDeclaration): List<String> {
-    val stackName = stack.simpleName
     return listOfNotNull(
         PRIVATE_ENTRY.takeIf { _ -> property.isPrivate() },
-        "Стек ${stackName.asString()} не может быть private: приложение его не увидит, убери private"
-            .takeIf { _ -> stack.isPrivate() },
+        findPrivateStackMessage(stack),
     )
 }
```
`FindChildClasses.kt`:
```kotlin
package io.github.nakulov.strata.dagger.ksp.symbol

import com.google.devtools.ksp.isAbstract
import com.google.devtools.ksp.processing.Resolver
import com.google.devtools.ksp.symbol.KSClassDeclaration
import com.google.devtools.ksp.symbol.KSDeclarationContainer

// Классы модуля, в том числе вложенные, которые наследуют baseName. Абстрактный — база для других, его здесь нет.
internal fun Resolver.findChildClasses(baseName: String): Sequence<KSClassDeclaration> {
    return getAllFiles().flatMap { file -> findClasses(file) }
        .filter { declaration -> !declaration.isAbstract() && declaration.findSuperClass(baseName) != null }
}

private fun findClasses(container: KSDeclarationContainer): Sequence<KSClassDeclaration> {
    return container.declarations
        .filterIsInstance<KSClassDeclaration>()
        .flatMap { declaration -> sequenceOf(declaration) + findClasses(declaration) }
}
```
`InjectedClassFinder.kt`:
```diff
@@ -1,13 +1,11 @@
 package io.github.nakulov.strata.dagger.ksp.injected
 
-import com.google.devtools.ksp.isAbstract
 import com.google.devtools.ksp.processing.Resolver
 import com.google.devtools.ksp.symbol.KSClassDeclaration
-import com.google.devtools.ksp.symbol.KSDeclarationContainer
-import io.github.nakulov.strata.dagger.ksp.symbol.findSuperClass
+import io.github.nakulov.strata.dagger.ksp.symbol.findChildClasses
 import io.github.nakulov.strata.dagger.ksp.symbol.isInjected
 
-// Находит наследников baseName, которые создаёт Dagger. Без @Inject на конструкторе их собирают руками, а
-// абстрактный класс — база для других: объявлять их не нужно.
+// Находит наследников baseName, которые создаёт Dagger. Без @Inject на конструкторе их собирают руками: объявлять их не
+// нужно.
 internal class InjectedClassFinder(
     private val baseName: String,
@@ -15,18 +13,7 @@ internal class InjectedClassFinder(
 
     fun find(resolver: Resolver): List<KSClassDeclaration> {
-        return resolver.getAllFiles()
-            .flatMap { file -> findClasses(file) }
-            .filter { declaration -> isInjectedChild(declaration) }
+        return resolver.findChildClasses(baseName)
+            .filter { declaration -> declaration.isInjected() }
             .toList()
     }
-
-    private fun findClasses(container: KSDeclarationContainer): Sequence<KSClassDeclaration> {
-        return container.declarations
-            .filterIsInstance<KSClassDeclaration>()
-            .flatMap { declaration -> sequenceOf(declaration) + findClasses(declaration) }
-    }
-
-    private fun isInjectedChild(declaration: KSClassDeclaration): Boolean {
-        return !declaration.isAbstract() && declaration.isInjected() && declaration.findSuperClass(baseName) != null
-    }
 }
```
`ActivityEntryReader.kt`:
```diff
@@ -1,7 +1,10 @@
 package io.github.nakulov.strata.dagger.ksp.activity
 
+import com.google.devtools.ksp.getAllSuperTypes
+import com.google.devtools.ksp.isAbstract
 import com.google.devtools.ksp.symbol.KSClassDeclaration
 import com.google.devtools.ksp.symbol.KSType
 import com.squareup.kotlinpoet.ANY
+import com.squareup.kotlinpoet.ClassName
 import com.squareup.kotlinpoet.TypeName
 import com.squareup.kotlinpoet.UNIT
@@ -23,34 +26,53 @@ private const val CREATE_PARAMS = "createParams"
 internal class ActivityEntryReader {
 
-    // null — один из типов ещё не найден.
-    fun read(activity: KSClassDeclaration): ActivityEntryModel? {
+    fun read(activity: KSClassDeclaration): ActivityReading {
+        val simpleName = activity.simpleName
+        val name = simpleName.asString()
+        val base = activity.findSuperClass(StrataTypes.INJECTED_ACTIVITY)
+        return when {
+            activity.getAllSuperTypes().any { type -> type.isUnresolved() } -> ActivityReading.Unresolved
+
+            base == null -> reject(message = "@ActivityEntry ставится на Activity: унаследуй $name от InjectedActivity")
+
+            activity.isAbstract() ->
+                reject(message = "@ActivityEntry ставится на саму Activity, а не на базовый класс: убери её с $name")
+
+            else -> readParts(activity, base)
+        }
+    }
+
+    private fun reject(message: String): ActivityReading {
+        return ActivityReading.Rejected(messages = listOf(message))
+    }
+
+    private fun readParts(activity: KSClassDeclaration, base: KSClassDeclaration): ActivityReading {
         val annotation = requireNotNull(activity.findAnnotation(StrataTypes.ACTIVITY_ENTRY))
         val modules = annotation.readClasses(name = "modules")
         val stack = annotation.getArgument(name = "stack") as? KSType
-        val base = activity.findSuperClass(StrataTypes.INJECTED_ACTIVITY)
-        if (modules == null || stack == null || base == null) return null
+        val params = readParams(activity)
+        val isUnresolved = listOfNotNull(stack, params).any { type -> type.isUnresolved() }
+        if (modules == null || stack == null || isUnresolved) return ActivityReading.Unresolved
+        val stackClass = stack.expandAlias()
+            .declaration as KSClassDeclaration
         val activityType = activity.asStarProjectedType()
-        val (view, viewModel, router) = listOf("createView", "createViewModel", "createRouter")
-            .map { name ->
-                readResult(
-                    base,
-                    name,
-                    activityType,
-                )
-            }
-        val params = readParams(activity, activityType)
-        if (listOf(stack, view, viewModel, router, params).any { type -> type.isUnresolved() }) return null
-        return ActivityEntryModel(
-            activity = activity.toClassName(),
-            stack = stack.expandAlias()
-                .toClassName(),
-            view = view.toTypeName(),
-            viewModel = viewModel.expandAlias()
-                .toClassName(),
-            router = router.expandAlias()
-                .toTypeName(),
+        val parts = ActivityParts(
+            view = readResult(base, name = "createView", activityType),
+            viewModel = readResult(base, name = "createViewModel", activityType),
+            router = readResult(base, name = "createRouter", activityType),
+        )
+        val messages = findActivityMessages(
+            activity,
+            stackClass,
+            parts,
+        )
+        if (messages.isNotEmpty()) return ActivityReading.Rejected(messages = messages)
+        val entry = createModel(
+            activity = activity,
+            stack = stackClass.toClassName(),
+            parts = parts,
             modules = modules,
             params = findParamsName(params),
         )
+        return ActivityReading.Ready(entry = entry)
     }
 
@@ -61,9 +83,9 @@ internal class ActivityEntryReader {
     ): KSType {
         val function = base.getFunction(name, activity)
-        return requireNotNull(function.returnType)
+        return requireNotNull(function.returnType).expandAlias()
     }
 
     // Тип данных называет сам наследник или его базовый класс: у InjectedActivity он ещё Any.
-    private fun readParams(activity: KSClassDeclaration, activityType: KSType): KSType {
+    private fun readParams(activity: KSClassDeclaration): KSType {
         val function = activity.getAllFunctions()
             .first { function ->
@@ -71,5 +93,5 @@ internal class ActivityEntryReader {
                 simpleName.asString() == CREATE_PARAMS
             }
-        return requireNotNull(function.asMemberOf(activityType).returnType)
+        return requireNotNull(function.asMemberOf(activity.asStarProjectedType()).returnType)
     }
 
@@ -79,3 +101,24 @@ internal class ActivityEntryReader {
             .takeIf { type -> type != UNIT && type != ANY }
     }
+
+    private fun createModel(
+        activity: KSClassDeclaration,
+        stack: ClassName,
+        parts: ActivityParts,
+        modules: List<ClassName>,
+        params: TypeName?,
+    ): ActivityEntryModel {
+        return ActivityEntryModel(
+            activity = activity.toClassName(),
+            stack = stack,
+            view = parts.view
+                .toTypeName(),
+            viewModel = parts.viewModel
+                .toClassName(),
+            router = parts.router
+                .toTypeName(),
+            modules = modules,
+            params = params,
+        )
+    }
 }
```
`ActivityEntries.kt`:
```diff
@@ -3,14 +3,20 @@ package io.github.nakulov.strata.dagger.ksp.activity
 import com.google.devtools.ksp.processing.CodeGenerator
 import com.google.devtools.ksp.processing.Dependencies
+import com.google.devtools.ksp.processing.KSPLogger
 import com.google.devtools.ksp.processing.Resolver
 import com.google.devtools.ksp.symbol.KSClassDeclaration
+import com.squareup.kotlinpoet.ClassName
+import com.squareup.kotlinpoet.ksp.toClassName
 import com.squareup.kotlinpoet.ksp.writeTo
 import io.github.nakulov.strata.dagger.ksp.code.createActivityIndexFile
 import io.github.nakulov.strata.dagger.ksp.index.IndexedActivity
 import io.github.nakulov.strata.dagger.ksp.symbol.StrataTypes
+import io.github.nakulov.strata.dagger.ksp.symbol.findChildClasses
+import io.github.nakulov.strata.dagger.ksp.symbol.hasAnnotation
 
 // Activity самого модуля: для каждого класса с @ActivityEntry создаёт граф и указатель.
 internal class ActivityEntries(
     private val codeGenerator: CodeGenerator,
+    private val logger: KSPLogger,
 ) {
 
@@ -29,15 +35,37 @@ internal class ActivityEntries(
     private val ownActivities = mutableSetOf<IndexedActivity>()
     private val ownUsedClasses = mutableSetOf<String>()
+    private val forgottenActivities = mutableSetOf<ClassName>()
     private var unresolvedClasses = emptyList<KSClassDeclaration>()
 
     // Создаёт код объявлений этого прохода.
     fun processNew(resolver: Resolver) {
-        val entries = resolver.getSymbolsWithAnnotation(StrataTypes.ACTIVITY_ENTRY)
+        val readings = resolver.getSymbolsWithAnnotation(StrataTypes.ACTIVITY_ENTRY)
             .filterIsInstance<KSClassDeclaration>()
             .associateWith { activity -> reader.read(activity) }
-        entries.forEach { (activity, entry) -> entry?.let { ready -> generate(activity, ready) } }
-        unresolvedClasses = entries.filterValues { entry -> entry == null }
+        readings.forEach { (activity, reading) -> applyReading(activity, reading) }
+        unresolvedClasses = readings.filterValues { reading -> reading == ActivityReading.Unresolved }
             .keys
             .toList()
+        reportForgotten(resolver)
+    }
+
+    private fun applyReading(activity: KSClassDeclaration, reading: ActivityReading) {
+        when (reading) {
+            is ActivityReading.Ready -> generate(activity, reading.entry)
+            is ActivityReading.Rejected -> reading.messages.forEach { message -> logger.error(message, activity) }
+            is ActivityReading.Unresolved -> Unit
+        }
+    }
+
+    // Каждую Activity — один раз: базовый класс мог создать другой процессор, поэтому ищем в каждом проходе.
+    private fun reportForgotten(resolver: Resolver) {
+        resolver.findChildClasses(StrataTypes.INJECTED_ACTIVITY)
+            .filterNot { activity -> activity.hasAnnotation(StrataTypes.ACTIVITY_ENTRY) }
+            .filter { activity -> forgottenActivities.add(activity.toClassName()) }
+            .forEach { activity ->
+                val name = activity.simpleName
+                val message = "Добавь @ActivityEntry классу ${name.asString()}: части Activity создаёт Dagger"
+                logger.error(message, activity)
+            }
     }
 
```
`ScreenEntryProcessor.kt`:
```diff
@@ -57,5 +57,5 @@ internal class ScreenEntryProcessor(
     )
     private val stackModulesEntries = StackModulesEntries(codeGenerator, logger)
-    private val activityEntries = ActivityEntries(codeGenerator)
+    private val activityEntries = ActivityEntries(codeGenerator, logger)
     private val ownScreens = mutableSetOf<IndexedScreen>()
 
```
`AppGenerator.kt`:
```diff
@@ -105,5 +105,5 @@ internal class AppGenerator(
                     packageName = packageName,
                     apps = samePackage,
-                    stacks = stacks,
+                    modules = all,
                 )
                 errors.forEach { error -> logger.error(error, samePackage.last()) }
@@ -146,5 +146,5 @@ internal class AppGenerator(
         packageName: String,
         apps: List<KSClassDeclaration>,
-        stacks: List<AppStack>,
+        modules: IndexedModules,
     ): List<String> {
         val existing = resolver.getClassDeclarationByName(name = "$packageName.${StrataNames.APP_MODULE}")
@@ -152,12 +152,19 @@ internal class AppGenerator(
             listOf(APP_MODULE_EXISTS)
         } else {
-            findEmptyStackMessages(apps.first(), stacks)
+            findEmptyStackMessages(apps.first(), modules)
         }
     }
 
-    private fun findEmptyStackMessages(app: KSClassDeclaration, stacks: List<AppStack>): List<String> {
-        val known = stacks.map { stack -> stack.stack }
-            .toSet()
-        return findEmptyStacks(app, known).map { stack ->
+    // Стек просит сам компонент или Activity: ей нужен экран для startRoute.
+    private fun findEmptyStackMessages(app: KSClassDeclaration, modules: IndexedModules): List<String> {
+        val known = modules.routeEntries
+            .map { routeEntry -> routeEntry.stack }
+            .toSet() + StrataNames.mainStack
+        val activityStacks = modules.activities
+            .map { activity -> activity.stack }
+            .filterNot { stack -> stack in known }
+            .sorted()
+        val emptyStacks = (findEmptyStacks(app, known) + activityStacks).distinct()
+        return emptyStacks.map { stack ->
             val name = stack.simpleName
             "В $name нет экранов: добавь @ScreenEntry(stack = $name::class) или подключи модуль с ними"
```
- [ ] 4. Документация: README и KDoc

`strata-dagger/README.md`:
````diff
@@ -228,15 +228,6 @@ interface AppComponent {
 ```
 
-Стек хранит его владелец — Activity или окно: повторный вызов отдаёт тот же стек, поворот его не меняет. В Activity:
-
-```kotlin
-private val screens: Screens by lazy {
-    appComponent.getMainStack()
-        .getOrCreate(owner = this)
-        .screens
-}
-```
-
-В Compose, например в окне desktop:
+Стек хранит его владелец — Activity или окно: повторный вызов отдаёт тот же стек, поворот его не меняет.
+[Activity на Dagger](#activity) находит свой стек сама. В Compose, например в окне desktop:
 
 ```kotlin
@@ -249,5 +240,83 @@ StrataNavHost(rememberNavigationHolder(stack.screens, SearchRoute))
   экран закончится ошибкой «Экран не объявлен ни в одном стеке».
 - В одном пакете — один компонент с `@StrataApp`: `StrataAppModule` создаётся в пакете компонента.
-- `getOrCreate` вызывают в главном потоке.
+- Activity без `InjectedActivity` берёт экраны через `getMainStack().getOrCreate(owner = this).screens` — в главном
+  потоке и не раньше `onCreate`.
+
+## Activity
+
+ViewModel, Router и View самой Activity тоже создаёт Dagger:
+
+```kotlin
+@ActivityEntry
+class SearchActivity :
+    InjectedActivity<SearchViewState, NoEvents, SearchActions, SearchRouter, SearchView, SearchViewModel>(
+        SearchViewModel::class,
+    ) {
+
+    override val startRoute: Route = SearchRoute
+}
+```
+
+Граф Activity получает из `Application`. Компонент отдаёт `ActivityFactories`, а `Application` реализует
+`InjectedApplication`:
+
+```kotlin
+@StrataApp
+@Component(modules = [StrataAppModule::class])
+interface AppComponent {
+
+    fun getActivityFactories(): ActivityFactories
+}
+
+class SearchApplication : Application(), InjectedApplication {
+
+    override val activityFactories: ActivityFactories by lazy {
+        DaggerAppComponent.create()
+            .getActivityFactories()
+    }
+}
+```
+
+- Activity может лежать в любом модуле, а её ViewModel — в другом. Модуль подключается к приложению как модуль экранов.
+- Экраны Activity — из стека, названного в `@ActivityEntry(stack = FilterStack::class)`, по умолчанию из `MainStack`.
+- Навигацию и `ActivityCloser` получает через `@Inject` только Router, `StackSlot` — только View.
+- Модуль Dagger, нужный одной Activity, называют в `@ActivityEntry(modules = […])`.
+- Свои базовые классы — `abstract`. `@ActivityEntry` ставят только на последнего наследника.
+
+Данные из `Intent` достаёт `createParams`. Их получает через `@Inject` любая часть Activity:
+
+```kotlin
+override fun createParams(intent: Intent): SearchParams {
+    return SearchParams(query = intent.dataString.orEmpty())
+}
+```
+
+- Первый маршрут зависит от `Intent` — пиши `startRoute` через `by lazy` или `get()`: в обычном `val` `intent` ещё пуст.
+- `onNewIntent` не вызывает `createParams` снова. Новое из `Intent` передай через `actions`.
+- Саму Activity в данные не клади: после поворота она осталась бы в памяти.
+
+## Маршрут в другую Activity
+
+Маршрут может открывать не экран, а Activity — свою или чужую:
+
+```kotlin
+@ScreenEntry
+internal val settingsEntry = createActivityRouteEntry<SettingsRoute>(
+    intentFunction = { context, _ -> Intent(context, SettingsActivity::class.java) },
+)
+```
+
+Когда Activity закроют, стек вернётся на прежний экран. Результата здесь нет, и `onResult` не вызывается. Activity
+с результатом объявляют через `ActivityResultContract`, его создаёт Dagger:
+
+```kotlin
+class ScanContract
+@Inject constructor() : ActivityResultContract<ScanRoute, ScanResult>()
+
+@ScreenEntry
+internal val scanEntry = createActivityRouteEntry<ScanRoute, ScanResult, ScanContract>()
+```
+
+Объявление лежит в `androidMain`.
 
 ## Несколько стеков
@@ -349,6 +418,9 @@ interface SearchTestComponent {
 | `В FilterStack нет экранов`                         | добавь `@ScreenEntry(stack = FilterStack::class)` или подключи модуль с такими экранами |
 | `Модуль из @StackModules не найден`                 | исправь ошибку компилятора в этом стеке                               |
-| `Экран с SearchViewModel не объявлен`               | добавь объявление; у базового класса убери `@Inject`                  |
-| `Экран SearchScreen не объявлен`                    | добавь объявление; базовый класс сделай `abstract`                    |
+| `Добавь @ActivityEntry классу SearchActivity`       | поставь аннотацию; базовый класс сделай `abstract`                    |
+| `@ActivityEntry ставится на Activity`               | унаследуй класс от `InjectedActivity`                                 |
+| `@ActivityEntry ставится на саму Activity`          | перенеси аннотацию с базового класса на наследника                    |
+| `SearchActivity не может быть private`              | сделай её `internal`: её читает созданный код                         |
+| `Тип в объявлении Activity не найден`               | исправь ошибку компилятора в этом классе                              |
 | `Добавь @Inject конструктору SearchScreen`          | поставь `@Inject`: свой класс экрана создаёт Dagger                   |
 | `Убери @ScreenScope с SearchScreen`                 | убери аннотацию: экран создаётся заново при каждом повороте           |
@@ -368,10 +440,13 @@ interface SearchTestComponent {
 Рядом может быть сообщение Dagger о том, что `StrataAppModule` не найден. Это следствие: сначала исправь ошибку Strata.
 
-Объявляют ViewModel в её же модуле. Если одна ViewModel нужна нескольким модулям, убери у неё `@Inject` и создавай её в
-`@Provides`. ViewModel из `commonMain` объявляй тоже в `commonMain`: с объявлением только в
-`androidMain` сборка desktop упадёт.
+О ViewModel и своём классе экрана с `@Inject`, которые нигде не объявлены, приложение предупреждает:
+«SearchViewModel никто не использует». Сборка при этом проходит: ViewModel из `commonMain` может быть нужна приложению
+только одной платформы. Добавь `@ScreenEntry` или `@ActivityEntry` в любом модуле приложения. Базовому классу `@Inject`
+не нужен.
 
 При сборке не видно, и ошибка появится только при запуске, если:
 
+- `Application` не реализует `InjectedApplication`;
+- модуль с Activity не подключён к приложению;
 - модуль экрана не подключён к приложению совсем;
 - экран открыт не в своём стеке;
````
`ScreenEntry.kt`:
```diff
@@ -11,5 +11,6 @@ import kotlin.reflect.KClass
  * Ставится на свойство верхнего уровня. Его значение создаёт функция объявления: [createScreenEntry] для экрана,
  * [createContainerEntry] для контейнера, [createCustomScreenEntry] и [createCustomContainerEntry] — для них же со своим
- * классом, [createNestedScreenEntry] и [createCustomNestedScreenEntry] — для экрана с данными своего контейнера.
+ * классом, [createNestedScreenEntry] и [createCustomNestedScreenEntry] — для экрана с данными своего контейнера. На
+ * Android есть ещё `createActivityRouteEntry` — для маршрута, который открывает другую Activity.
  *
  * Имя модуля — из имени свойства: `searchEntry` → `SearchEntryModule`. В компонент приложения с `@StrataApp` модуль
```
- [ ] 5. Запустить `./gradlew :strata-dagger-ksp:test --tests '*FindActivityMessagesSpec*'` — `BUILD SUCCESSFUL`
- [ ] 6. Запустить `./gradlew :strata-dagger-ksp:check :strata-dagger:check` — `BUILD SUCCESSFUL`
- [ ] 7. Коммит — тест и код вместе

### Приёмка
- [ ] Запустить `./gradlew :strata-dagger-ksp:check :strata-dagger:check` — `BUILD SUCCESSFUL`
- [ ] Что даёт этот PR — проверено: каждая ошибка стоит на строке класса или компонента приложения
- [ ] Крайние случаи обработаны: несколько ошибок показаны сразу; абстрактная база и обычная Activity — без ошибок
- [ ] Документация: `strata-dagger/README.md`, KDoc `ScreenEntry`

## PR 10: `LaunchActivity` магазина собирает Dagger
**Объём:** `sample/dagger/launch`, `sample/dagger/app-android` — магазин; `strata-dagger-gradle-test` — проект пользователя; 13 файлов

### Задача 12: `LaunchActivity` без ручной сборки
- Изменить: `sample/dagger/launch/build.gradle.kts:1,6` — плагины Dagger и созданного кода
- Изменить: `sample/dagger/launch/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/launch/main/feature/launch/LaunchFeature.kt:5`, `sample/dagger/launch/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/launch/main/view/LaunchView.kt:9`, `sample/dagger/launch/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/launch/main/viewmodel/LaunchViewModel.kt:9` — `@Inject`
- Изменить: `sample/dagger/app-android/src/main/kotlin/io/github/nakulov/strata/sample/dagger/app/android/AppComponent.kt:2,20` — отдаёт `ActivityFactories`
- Изменить: `sample/dagger/app-android/src/main/kotlin/io/github/nakulov/strata/sample/dagger/app/android/ShopApplication.kt:2` — реализует `InjectedApplication`
- Изменить: `sample/dagger/app-android/src/main/kotlin/io/github/nakulov/strata/sample/dagger/app/android/LaunchActivity.kt:1` — остаётся только первый маршрут

Рефакторинг без новой логики: связи проверяет Dagger при сборке, поведение частей — прежние спеки `launch`.

- [ ] 1. Тест: прежние спеки `sample/dagger/launch` без правок
- [ ] 2. Минимальный код: части создаёт Dagger

`sample/dagger/launch/build.gradle.kts`:
```diff
@@ -1,4 +1,6 @@
 plugins {
     alias(libs.plugins.strata.sample.library)
+    alias(libs.plugins.strata.generated)
+    alias(libs.plugins.strata.dagger)
 }
 
@@ -6,5 +8,5 @@ kotlin {
     sourceSets {
         commonMain.dependencies {
-            // Базовые классы частей — в API модуля: приложение собирает их в своей Activity.
+            // Базовые классы частей — в API модуля: приложение называет их в своей Activity.
             api(projects.strataCore)
             api(projects.strataScreen)
```
`LaunchFeature.kt`:
```diff
@@ -5,7 +5,9 @@ import io.github.nakulov.strata.sample.dagger.launch.main.feature.launch.model.L
 import io.github.nakulov.strata.sample.dagger.launch.main.feature.launch.model.LaunchState
 import io.github.nakulov.strata.screen.news.NoNavigation
+import javax.inject.Inject
 
 // Пустая: своей логики у Activity магазина нет, всё содержимое — на экранах стека.
-class LaunchFeature :
+class LaunchFeature
+@Inject constructor() :
     Feature<LaunchAction, LaunchState, LaunchAction, NoNavigation>(
         initialState = LaunchState,
```
`LaunchView.kt`:
```diff
@@ -9,7 +9,9 @@ import io.github.nakulov.strata.screen.view.NoActions
 import io.github.nakulov.strata.screen.view.StackSlot
 import io.github.nakulov.strata.screen.view.StrataView
+import javax.inject.Inject
 
 // Рисует только стек: всё содержимое — на экранах.
-class LaunchView(
+class LaunchView
+@Inject constructor(
     private val stack: StackSlot,
 ) : StrataView<LaunchViewState, NoEvents, NoActions>() {
```
`LaunchViewModel.kt`:
```diff
@@ -9,6 +9,8 @@ import io.github.nakulov.strata.screen.viewmodel.StrataViewModel
 import io.github.nakulov.strata.screen.viewmodel.viewStateOf
 import kotlinx.coroutines.flow.StateFlow
+import javax.inject.Inject
 
-class LaunchViewModel(
+class LaunchViewModel
+@Inject constructor(
     feature: LaunchFeature,
 ) : StrataViewModel<LaunchViewState, NoEvents, NoActions, NoNavigationRouter>(
```
`AppComponent.kt`:
```diff
@@ -2,7 +2,6 @@ package io.github.nakulov.strata.sample.dagger.app.android
 
 import dagger.Component
+import io.github.nakulov.strata.dagger.activity.ActivityFactories
 import io.github.nakulov.strata.dagger.app.StrataApp
-import io.github.nakulov.strata.dagger.stack.MainStack
-import io.github.nakulov.strata.dagger.stack.StackFactory
 import io.github.nakulov.strata.sample.dagger.order.storage.OrderStorageModule
 import io.github.nakulov.strata.sample.dagger.products.ProductsModule
@@ -20,4 +19,4 @@ import javax.inject.Singleton
 internal interface AppComponent {
 
-    fun getMainStack(): StackFactory<MainStack>
+    fun getActivityFactories(): ActivityFactories
 }
```
`ShopApplication.kt`:
```diff
@@ -2,8 +2,15 @@ package io.github.nakulov.strata.sample.dagger.app.android
 
 import android.app.Application
+import io.github.nakulov.strata.dagger.activity.ActivityFactories
+import io.github.nakulov.strata.dagger.activity.InjectedApplication
 
-// Компонент — один на приложение, поэтому живёт здесь, а не в Activity: её пересоздаёт поворот.
-class ShopApplication : Application() {
+// Граф — один на приложение, поэтому живёт здесь, а не в Activity: её пересоздаёт поворот.
+class ShopApplication :
+    Application(),
+    InjectedApplication {
 
-    internal val component: AppComponent by lazy { DaggerAppComponent.create() }
+    override val activityFactories: ActivityFactories by lazy {
+        DaggerAppComponent.create()
+            .getActivityFactories()
+    }
 }
```
`LaunchActivity.kt`:
```diff
@@ -1,51 +1,22 @@
 package io.github.nakulov.strata.sample.dagger.app.android
 
+import io.github.nakulov.strata.dagger.activity.ActivityEntry
+import io.github.nakulov.strata.dagger.activity.InjectedActivity
 import io.github.nakulov.strata.navigation.Route
-import io.github.nakulov.strata.navigation.holder.NavigationHolder
-import io.github.nakulov.strata.navigation.screen.Screens
 import io.github.nakulov.strata.sample.dagger.home.main.router.HomeRoute
-import io.github.nakulov.strata.sample.dagger.launch.main.feature.launch.LaunchFeature
 import io.github.nakulov.strata.sample.dagger.launch.main.view.LaunchView
 import io.github.nakulov.strata.sample.dagger.launch.main.view.model.LaunchViewState
 import io.github.nakulov.strata.sample.dagger.launch.main.viewmodel.LaunchViewModel
-import io.github.nakulov.strata.screen.host.ActivityCloser
-import io.github.nakulov.strata.screen.host.StrataActivity
-import io.github.nakulov.strata.screen.log.StrataScreenLogger
 import io.github.nakulov.strata.screen.news.NoEvents
 import io.github.nakulov.strata.screen.news.NoNavigationRouter
 import io.github.nakulov.strata.screen.view.NoActions
-import io.github.nakulov.strata.screen.view.StackSlot
-import io.github.nakulov.strata.screen.view.StrataView
 
-// Только открывает стек. Экраны собирает Dagger, а свои части — руками, до задачи #277.
+// Только открывает стек: все части, как и экраны, создаёт Dagger.
+@ActivityEntry
 class LaunchActivity :
-    StrataActivity<LaunchViewState, NoEvents, NoActions, NoNavigationRouter, LaunchViewModel>(
+    InjectedActivity<LaunchViewState, NoEvents, NoActions, NoNavigationRouter, LaunchView, LaunchViewModel>(
         viewModelClass = LaunchViewModel::class,
     ) {
 
-    // by lazy: Application у Activity появляется после конструктора.
-    override val screens: Screens by lazy {
-        (application as ShopApplication).component
-            .getMainStack()
-            .getOrCreate(owner = this)
-            .screens
-    }
-
     override val startRoute: Route = HomeRoute
-
-    override fun createViewModel(): LaunchViewModel {
-        return LaunchViewModel(LaunchFeature())
-    }
-
-    override fun createRouter(
-        holder: NavigationHolder,
-        closer: ActivityCloser,
-        logger: StrataScreenLogger,
-    ): NoNavigationRouter {
-        return NoNavigationRouter(logger)
-    }
-
-    override fun createView(stack: StackSlot): StrataView<LaunchViewState, NoEvents, NoActions> {
-        return LaunchView(stack)
-    }
 }
```
- [ ] 3. Запустить `./gradlew :sample:dagger:launch:check :sample:dagger:app-android:assembleDebug` — `BUILD SUCCESSFUL`
- [ ] 4. Запустить `./gradlew :sample:dagger:app-android:check` — `BUILD SUCCESSFUL`
- [ ] 5. Коммит

### Задача 13: Activity в проверочном проекте пользователя
- Создать: `strata-dagger-gradle-test/project/app-android/src/main/kotlin/user/app/LaunchActivity.kt` — Activity приложения
- Создать: `strata-dagger-gradle-test/project/home/src/androidMain/kotlin/user/home/launch/viewmodel/LaunchViewModel.kt` — её ViewModel в другом модуле
- Изменить: `strata-dagger-gradle-test/project/home/src/commonMain/kotlin/user/home/main/router/HomeRoute.kt:5` — маршрут виден приложению
- Изменить: `strata-dagger-gradle-test/project/app-android/src/main/AndroidManifest.xml:3` — пояснение
- Изменить: `strata-dagger-gradle-test/src/test/kotlin/io/github/nakulov/strata/dagger/gradle/test/UserProjectSpec.kt:48`, `strata-dagger-gradle-test/src/test/kotlin/io/github/nakulov/strata/dagger/gradle/test/UserProjectSpecData.kt:54,230,359` — случаи пересборки

Новый код: проверяется пересборка без `clean`, сам процессор уже готов.

- [ ] 1. Тест: `@ActivityEntry` убран; Activity удалена, а ViewModel осталась

`UserProjectSpec.kt`:
```diff
@@ -48,4 +48,26 @@ class UserProjectSpec : BehaviorSpec({
     }
 
+    // Папка та же, что у первых сборок: Android-приложение в ней уже собрано, пересборка идёт без clean.
+    given(name = "пересборка: у Activity убран @ActivityEntry") {
+        project.replaceSources(makeForgottenActivity())
+        `when` {
+            val errors = project.findStrataErrors(listOf(ANDROID_ASSEMBLE), text = "Activity")
+            then {
+                errors shouldBe makeForgottenActivityError()
+            }
+        }
+    }
+
+    // ViewModel лежит в home, а предупреждает приложение.
+    given(name = "пересборка: Activity удалена, её ViewModel осталась") {
+        project.replaceSources(makeDeletedActivity())
+        `when` {
+            val warnings = project.findUnusedWarnings(listOf(ANDROID_ASSEMBLE))
+            then {
+                warnings shouldBe makeUnusedActivityViewModel()
+            }
+        }
+    }
+
     given(name = "приложение с плагином модуля экранов") {
         wrongProject.replaceAppPlugin()
```
`UserProjectSpecData.kt`:
```diff
@@ -54,4 +54,27 @@ private const val HOME_ENTRY_PATH = "home/src/commonMain/kotlin/user/home/HomeEn
 private const val APP_SOURCES = "app-desktop/src/main/kotlin/user/app"
 
+private const val ACTIVITY_PATH = "app-android/src/main/kotlin/user/app/LaunchActivity.kt"
+
+// Как в самом проекте, но без @ActivityEntry.
+private const val FORGOTTEN_ACTIVITY_CODE = """package user.app
+
+import io.github.nakulov.strata.dagger.activity.InjectedActivity
+import io.github.nakulov.strata.navigation.Route
+import io.github.nakulov.strata.screen.news.*
+import io.github.nakulov.strata.screen.view.NoActions
+import user.home.launch.viewmodel.LaunchViewModel
+import user.home.main.router.HomeRoute
+import user.shared.PlainView
+import user.shared.PlainViewState
+
+class LaunchActivity :
+    InjectedActivity<PlainViewState, NoEvents, NoActions, NoNavigationRouter, PlainView, LaunchViewModel>(
+        LaunchViewModel::class,
+    ) {
+
+    override val startRoute: Route = HomeRoute
+}
+"""
+
 private const val HISTORY_ENTRY_CODE = """package user.history
 
@@ -230,4 +253,5 @@ internal fun makeAppsBuild(): UserBuild {
             "HomeEntryModule::class,",
             "SearchEntryModule::class,",
+            "LaunchActivityEntryModule::class,",
             "SuggestEntryModule::class,",
         ),
@@ -359,4 +383,24 @@ fun makeScopedScreenError(): List<String> {
 }
 
+fun makeForgottenActivity(): Map<String, String?> {
+    return mapOf(ACTIVITY_PATH to FORGOTTEN_ACTIVITY_CODE)
+}
+
+fun makeForgottenActivityError(): List<String> {
+    val message = "Добавь @ActivityEntry классу LaunchActivity: части Activity создаёт Dagger"
+    return listOf(element = "user/app/LaunchActivity.kt:12: $message")
+}
+
+fun makeDeletedActivity(): Map<String, String?> {
+    return mapOf(ACTIVITY_PATH to null)
+}
+
+fun makeUnusedActivityViewModel(): List<String> {
+    return listOf(
+        "$APP_COMPONENT_PLACE: LaunchViewModel никто не использует: добавь @ScreenEntry или @ActivityEntry. " +
+            "Если это базовый класс, убери @Inject",
+    )
+}
+
 fun makeDeletedHomeEntry(): Map<String, String?> {
     return mapOf(HOME_ENTRY_PATH to null)
```
- [ ] 2. Минимальный код: Activity и её ViewModel в проекте пользователя

`LaunchActivity.kt`:
```kotlin
package user.app

import io.github.nakulov.strata.dagger.activity.ActivityEntry
import io.github.nakulov.strata.dagger.activity.InjectedActivity
import io.github.nakulov.strata.navigation.Route
import io.github.nakulov.strata.screen.news.NoEvents
import io.github.nakulov.strata.screen.news.NoNavigationRouter
import io.github.nakulov.strata.screen.view.NoActions
import user.home.launch.viewmodel.LaunchViewModel
import user.home.main.router.HomeRoute
import user.shared.PlainView
import user.shared.PlainViewState

@ActivityEntry
class LaunchActivity :
    InjectedActivity<PlainViewState, NoEvents, NoActions, NoNavigationRouter, PlainView, LaunchViewModel>(
        LaunchViewModel::class,
    ) {

    override val startRoute: Route = HomeRoute
}
```
`LaunchViewModel.kt`:
```kotlin
package user.home.launch.viewmodel

import io.github.nakulov.strata.screen.news.NoEvents
import io.github.nakulov.strata.screen.news.NoNavigationRouter
import io.github.nakulov.strata.screen.view.NoActions
import io.github.nakulov.strata.screen.viewmodel.StrataViewModel
import io.github.nakulov.strata.screen.viewmodel.viewStateOf
import kotlinx.coroutines.flow.StateFlow
import user.shared.PlainViewState
import user.shared.feature.plain.PlainFeature
import javax.inject.Inject

// ViewModel для Activity из модуля приложения. Лежит в androidMain: desktop-приложение предупредило бы, что её никто
// не использует.
class LaunchViewModel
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
`HomeRoute.kt`:
```diff
@@ -5,3 +5,3 @@ import kotlinx.serialization.Serializable
 
 @Serializable
-internal data object HomeRoute : Route
+data object HomeRoute : Route
```
`AndroidManifest.xml`:
```diff
@@ -1,4 +1,5 @@
 <?xml version="1.0" encoding="utf-8"?>
 <manifest xmlns:android="http://schemas.android.com/apk/res/android">
+    <!-- Без LaunchActivity: приложение не запускают, а тест удаляет её класс между сборками. -->
     <application />
 </manifest>
```
- [ ] 3. Запустить `./gradlew :strata-dagger-gradle-test:test --tests '*UserProjectSpec*'` — `BUILD SUCCESSFUL`
- [ ] 4. Запустить `./gradlew :strata-dagger-gradle-test:check` — `BUILD SUCCESSFUL`
- [ ] 5. Коммит — тест и код вместе

### Приёмка
- [ ] Запустить `./gradlew :sample:dagger:launch:check :sample:dagger:app-android:check :sample:dagger:app-android:assembleDebug :strata-dagger-gradle-test:check` — `BUILD SUCCESSFUL`
- [ ] Что даёт этот PR — проверено: в `LaunchActivity` остался только `startRoute`
- [ ] Крайние случаи обработаны: пересборка без `clean` видит убранную аннотацию и удалённую Activity

## PR 11: Касса начинается с выбранного заказа
**Объём:** `sample/dagger/payment` — первый маршрут кассы; 14 файлов

### Задача 14: `createPaymentStartRoute`
- Создать: `sample/dagger/payment/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/payment/CreatePaymentStartRoute.kt` — вход: `createPaymentStartRoute(orderId): Route`
- Изменить в `sample/dagger/payment/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/payment/`: `ConfirmEntry.kt:10`, `confirm/feature/confirm/model/ConfirmParams.kt:1`, `confirm/router/ConfirmRoute.kt:5`, `main/router/UnpaidRouter.kt:17` — маршрут помнит, открыт ли он из списка; `confirm/view/ConfirmView.kt:34`, `confirm/view/model/ConfirmViewState.kt:6`, `confirm/viewmodel/ConfirmViewModel.kt:4,17,25` — «Назад» только из списка
- Создать: `sample/dagger/payment/src/desktopTest/kotlin/io/github/nakulov/strata/sample/dagger/payment/CreatePaymentStartRouteSpec.kt`
- Изменить в `sample/dagger/payment/src/desktopTest/`: `kotlin/io/github/nakulov/strata/sample/dagger/payment/ConfirmEntrySpec.kt:50,74,99`, `kotlin/io/github/nakulov/strata/sample/dagger/payment/confirm/feature/confirm/ConfirmFeatureSpec.kt:40`, `kotlin/io/github/nakulov/strata/sample/dagger/payment/confirm/router/ConfirmRouteSpec.kt:6`, `kotlin/io/github/nakulov/strata/sample/dagger/payment/main/router/UnpaidRouterSpec.kt:22`, `resources/payment/confirm_route.json:1`

Меняется конструктор маршрута, старый тест не компилируется — порядок как у нового кода.

- [ ] 1. Тест: касса с заказа — без «Назад», из списка — с ним

`CreatePaymentStartRouteSpec.kt`:
```kotlin
package io.github.nakulov.strata.sample.dagger.payment

import io.github.nakulov.kotestkit.TestOptions
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.strata.sample.dagger.payment.confirm.router.ConfirmRoute
import io.kotest.core.spec.style.BehaviorSpec

class CreatePaymentStartRouteSpec : BehaviorSpec({
    shouldReturnTest(
        expected = ConfirmRoute(orderId = 5, isOpenedFromList = false),
        options = TestOptions(name = "касса начинается с подтверждения заказа"),
    ) {
        createPaymentStartRoute(orderId = 5)
    }
})
```
`ConfirmEntrySpec.kt`:
```diff
@@ -50,5 +50,5 @@ class ConfirmEntrySpec : BehaviorSpec({
     val holder = testNavigationHolder(
         Screens(component.screens()),
-        ConfirmRoute(orderId = KETTLE_ORDER_ID),
+        createPaymentStartRoute(KETTLE_ORDER_ID),
         mockk<StrataNavigationLogger>(),
     )
@@ -74,9 +74,23 @@ class ConfirmEntrySpec : BehaviorSpec({
     }
 
+    given(name = "касса начата с заказа") {
+        `when` {
+            runComposeUiTest {
+                setContent { StrataNavHost(holder) }
+                waitForIdle()
+                then {
+                    onNodeWithText(KETTLE_TEXT).assertExists()
+                    onNodeWithText(BACK_TEXT).assertDoesNotExist()
+                }
+            }
+        }
+    }
+
     given(name = "поверх открыт другой заказ, затем — «Назад»") {
+        val route = ConfirmRoute(orderId = MUG_ORDER_ID, isOpenedFromList = true)
         `when` {
             runComposeUiTest {
                 setContent { StrataNavHost(holder) }
-                runOnIdle { holder.execute(NavigationCommand.Push(route = ConfirmRoute(orderId = MUG_ORDER_ID))) }
+                runOnIdle { holder.execute(NavigationCommand.Push(route = route)) }
                 waitForIdle()
                 onNodeWithText(MUG_TEXT).assertExists()
@@ -99,6 +113,6 @@ class ConfirmEntrySpec : BehaviorSpec({
                 waitForIdle()
                 then {
+                    onNodeWithText(SESSION_TEXT).assertExists()
                     onNodeWithText(PAY_TEXT).assertDoesNotExist()
-                    onNodeWithText(BACK_TEXT).assertExists()
                 }
             }
```
`ConfirmFeatureSpec.kt`:
```diff
@@ -40,5 +40,5 @@ class ConfirmFeatureSpec : BehaviorSpec({
     }
     val actor = ConfirmActor(
-        ConfirmParams(orderId = KETTLE_ORDER_ID),
+        ConfirmParams(orderId = KETTLE_ORDER_ID, isOpenedFromList = true),
         storage,
         session,
```
`ConfirmRouteSpec.kt`:
```diff
@@ -6,5 +6,5 @@ import io.kotest.core.spec.style.BehaviorSpec
 
 class ConfirmRouteSpec : BehaviorSpec({
-    val route = ConfirmRoute(orderId = 2)
+    val route = ConfirmRoute(orderId = 2, isOpenedFromList = true)
 
     // Маршрут лежит в сохранённом дереве: смена имени сбросила бы начатую оплату.
```
`UnpaidRouterSpec.kt`:
```diff
@@ -22,5 +22,6 @@ class UnpaidRouterSpec : BehaviorSpec({
             router.onNavigation(UnpaidNavigation.OpenConfirm(orderId = 5))
             then {
-                navigator.commands shouldBe listOf(NavigationCommand.Push(route = ConfirmRoute(orderId = 5)))
+                val route = ConfirmRoute(orderId = 5, isOpenedFromList = true)
+                navigator.commands shouldBe listOf(NavigationCommand.Push(route = route))
             }
         }
```
`confirm_route.json`:
```diff
@@ -1,4 +1,5 @@
 {
   "type": "confirm",
-  "orderId": 2
+  "orderId": 2,
+  "isOpenedFromList": true
 }
```
- [ ] 2. Минимальный код: признак в маршруте, кнопка по признаку

`CreatePaymentStartRoute.kt`:
```kotlin
package io.github.nakulov.strata.sample.dagger.payment

import io.github.nakulov.strata.navigation.Route
import io.github.nakulov.strata.sample.dagger.payment.confirm.router.ConfirmRoute

/** Первый экран кассы, когда заказ уже выбран: сразу подтверждение оплаты, без списка. */
fun createPaymentStartRoute(orderId: Long): Route {
    return ConfirmRoute(orderId = orderId, isOpenedFromList = false)
}
```
`ConfirmEntry.kt`:
```diff
@@ -10,4 +10,6 @@ import io.github.nakulov.strata.sample.dagger.payment.confirm.viewmodel.ConfirmV
 @ScreenEntry(stack = PaymentStack::class)
 internal val confirmEntry = createScreenEntry<ConfirmRoute, ConfirmParams, ConfirmView, ConfirmViewModel>(
-    paramsFunction = { route -> ConfirmParams(orderId = route.orderId) },
+    paramsFunction = { route ->
+        ConfirmParams(orderId = route.orderId, isOpenedFromList = route.isOpenedFromList)
+    },
 )
```
`ConfirmParams.kt`:
```diff
@@ -1,6 +1,7 @@
 package io.github.nakulov.strata.sample.dagger.payment.confirm.feature.confirm.model
 
-// Что фиче нужно из маршрута: сам маршрут она не видит.
+// Что экрану нужно из маршрута: сам маршрут ни фича, ни ViewModel не видят.
 internal data class ConfirmParams(
     val orderId: Long,
+    val isOpenedFromList: Boolean,
 )
```
`ConfirmRoute.kt`:
```diff
@@ -5,4 +5,5 @@ import kotlinx.serialization.SerialName
 import kotlinx.serialization.Serializable
 
+// isOpenedFromList = false — экран первый в стеке: возвращаться некуда, кнопки «Назад» на нём нет.
 @Serializable
 @SerialName("confirm")
@@ -10,3 +11,5 @@ internal data class ConfirmRoute(
     @SerialName("orderId")
     val orderId: Long,
+    @SerialName("isOpenedFromList")
+    val isOpenedFromList: Boolean,
 ) : Route
```
`ConfirmView.kt`:
```diff
@@ -34,5 +34,7 @@ internal class ConfirmView
                 state.order
                     ?.let { order -> Order(order, actions) }
-                TextButton(onClick = { actions.close() }) { Text(text = BACK) }
+                if (state.isBackShown) {
+                    TextButton(onClick = { actions.close() }) { Text(text = BACK) }
+                }
             }
         }
```
`ConfirmViewState.kt`:
```diff
@@ -6,4 +6,5 @@ import io.github.nakulov.strata.screen.view.ViewState
 internal data class ConfirmViewState(
     val sessionId: Long,
+    val isBackShown: Boolean,
     val order: OrderModel? = null,
 ) : ViewState
```
`ConfirmViewModel.kt`:
```diff
@@ -4,4 +4,5 @@ import io.github.nakulov.strata.core.accept
 import io.github.nakulov.strata.sample.dagger.payment.confirm.feature.confirm.ConfirmFeature
 import io.github.nakulov.strata.sample.dagger.payment.confirm.feature.confirm.model.ConfirmAction
+import io.github.nakulov.strata.sample.dagger.payment.confirm.feature.confirm.model.ConfirmParams
 import io.github.nakulov.strata.sample.dagger.payment.confirm.router.ConfirmRouter
 import io.github.nakulov.strata.sample.dagger.payment.confirm.view.ConfirmActions
@@ -17,4 +18,5 @@ internal class ConfirmViewModel
 @Inject constructor(
     private val feature: ConfirmFeature,
+    params: ConfirmParams,
     session: PaymentSession,
 ) : StrataViewModel<ConfirmViewState, NoEvents, ConfirmActions, ConfirmRouter>(
@@ -25,5 +27,9 @@ internal class ConfirmViewModel
 
     override val viewState: StateFlow<ConfirmViewState> = viewStateOf(feature) { state ->
-        ConfirmViewState(sessionId = session.id, order = state.order)
+        ConfirmViewState(
+            sessionId = session.id,
+            isBackShown = params.isOpenedFromList,
+            order = state.order,
+        )
     }
 
```
`UnpaidRouter.kt`:
```diff
@@ -17,7 +17,11 @@ internal class UnpaidRouter
     override fun onNavigation(news: UnpaidNavigation) {
         when (news) {
-            is UnpaidNavigation.OpenConfirm ->
-                navigator.execute(NavigationCommand.Push(route = ConfirmRoute(orderId = news.orderId)))
+            is UnpaidNavigation.OpenConfirm -> openConfirm(news.orderId)
         }
     }
+
+    private fun openConfirm(orderId: Long) {
+        val route = ConfirmRoute(orderId = orderId, isOpenedFromList = true)
+        navigator.execute(NavigationCommand.Push(route = route))
+    }
 }
```
- [ ] 3. Запустить `./gradlew :sample:dagger:payment:desktopTest` — `BUILD SUCCESSFUL`
- [ ] 4. Запустить `./gradlew :sample:dagger:payment:check` — `BUILD SUCCESSFUL`
- [ ] 5. Коммит — тест и код вместе

### Приёмка
- [ ] Запустить `./gradlew :sample:dagger:payment:check :sample:dagger:app-desktop:check` — `BUILD SUCCESSFUL`
- [ ] Что даёт этот PR — проверено: первый экран кассы — подтверждение выбранного заказа
- [ ] Крайние случаи обработаны: на первом экране нет «Назад», после списка — есть

## PR 12: Код Android с плагином видит всё, что видел без него
**Объём:** `strata-dagger-gradle` — путь компиляции Android; `strata-dagger-gradle-test` — проект пользователя; 19 файлов

Нужен до `PaymentActivity`: её Android-тесты обращаются к `internal`-классам `payment` и к `runScreenTest`. Причина обеих ошибок одна: `showRuntimeDependencies` отдаёт компилятору вариант зависимостей для запуска (`Usage = JAVA_RUNTIME`).

### Задача 15: Android-тест видит `internal`-классы своего модуля
- Создать: `strata-dagger-gradle/src/main/kotlin/io/github/nakulov/strata/dagger/gradle/classpath/OwnClasses.kt` — отбор классов своего модуля; вход: `isSatisfiedBy(element: File): Boolean`
- Создать: `strata-dagger-gradle/src/main/kotlin/io/github/nakulov/strata/dagger/gradle/classpath/ShowOwnInternals.kt` — вход: `Project.showOwnInternals(compileTaskName)`
- Изменить в `strata-dagger-gradle/src/main/kotlin/io/github/nakulov/strata/dagger/gradle/`: `StrataDaggerPlugin.kt:3,57` — вызов; `module/ModuleCompilation.kt:1`, `module/AndroidModule.kt:6,41`, `module/CreateModuleCompilation.kt:8` — имя задачи компилятора
- Создать: `strata-dagger-gradle/src/test/kotlin/io/github/nakulov/strata/dagger/gradle/classpath/OwnClassesSpec.kt`
- Создать: `strata-dagger-gradle-test/project/app-android/src/test/kotlin/user/app/AppInternalsSpec.kt`, `strata-dagger-gradle-test/project/home/src/androidHostTest/kotlin/user/home/HomeInternalsSpec.kt` — тесты в проекте пользователя
- Изменить: `strata-dagger-gradle-test/project/app-android/build.gradle.kts:22`, `strata-dagger-gradle-test/project/home/build.gradle.kts:1,8,15` — тесты Android включены
- Изменить: `strata-dagger-gradle-test/project/app-android/src/main/kotlin/user/app/AppComponent.kt:9` — `internal`
- Изменить: `strata-dagger-gradle-test/src/test/kotlin/io/github/nakulov/strata/dagger/gradle/test/UserProjectSpec.kt:20`, `strata-dagger-gradle-test/src/test/kotlin/io/github/nakulov/strata/dagger/gradle/test/UserProjectSpecData.kt:228,242` — запускает эти тесты

- [ ] 1. Падающий тест: Android-тесты проекта пользователя обращаются к `internal`-классам своих модулей

`AppInternalsSpec.kt`:
```kotlin
package user.app

import io.github.nakulov.kotestkit.TestOptions
import io.github.nakulov.kotestkit.shouldReturnTest
import io.kotest.core.spec.style.BehaviorSpec

// Тест приложения видит его internal-классы: иначе он не скомпилируется.
class AppInternalsSpec : BehaviorSpec({
    shouldReturnTest(expected = "AppComponent", options = TestOptions(name = "internal-класс приложения виден")) {
        AppComponent::class.simpleName
    }
})
```
`HomeInternalsSpec.kt`:
```kotlin
package user.home

import io.github.nakulov.kotestkit.TestOptions
import io.github.nakulov.kotestkit.shouldReturnTest
import io.kotest.core.spec.style.BehaviorSpec
import user.home.main.view.HomeView

// Android-тест модуля видит его internal-классы: иначе он не скомпилируется.
class HomeInternalsSpec : BehaviorSpec({
    shouldReturnTest(expected = "HomeView", options = TestOptions(name = "internal-класс модуля виден")) {
        HomeView::class.simpleName
    }
})
```
`strata-dagger-gradle-test/project/app-android/build.gradle.kts`:
```diff
@@ -22,3 +22,9 @@ dependencies {
     implementation(project(path = ":home"))
     implementation(project(path = ":search"))
+    testImplementation(libs.kotestkit)
 }
+
+tasks.withType<Test>()
+    .configureEach {
+        useJUnitPlatform()
+    }
```
`strata-dagger-gradle-test/project/home/build.gradle.kts`:
```diff
@@ -1,2 +1,4 @@
+import com.android.build.api.dsl.KotlinMultiplatformAndroidLibraryTarget
+
 plugins {
     id(/* id = */ "org.jetbrains.kotlin.multiplatform")
@@ -8,4 +10,6 @@ plugins {
 
 kotlin {
+    targets.withType<KotlinMultiplatformAndroidLibraryTarget>()
+        .configureEach { withHostTest {} }
     sourceSets {
         commonMain.dependencies {
@@ -15,4 +19,12 @@ kotlin {
             implementation(project(path = ":history-api"))
         }
+        getByName(/* name = */ "androidHostTest").dependencies {
+            implementation(libs.kotestkit)
+        }
     }
 }
+
+tasks.withType<Test>()
+    .configureEach {
+        useJUnitPlatform()
+    }
```
`AppComponent.kt`:
```diff
@@ -9,5 +9,5 @@ import user.shared.SuggestStack
 @StrataApp
 @Component(modules = [StrataAppModule::class])
-interface AppComponent {
+internal interface AppComponent {
 
     fun getMainStack(): StackFactory<MainStack>
```
`UserProjectSpec.kt`:
```diff
@@ -20,4 +20,5 @@ class UserProjectSpec : BehaviorSpec({
         // Одна сборка на все приложения: модули собираются один раз. Android-приложение падает с Duplicate class,
         // если модули создали один и тот же класс, а тест search — если граф в тесте не видит зависимостей history.
+        // Android-тесты home и приложения не скомпилируются, если не видят internal-классы своего модуля.
         case(
             arg1 = "приложения и тест модуля экранов",
```
`UserProjectSpecData.kt`:
```diff
@@ -228,4 +228,6 @@ fun makeAppTasks(): List<String> {
         DESKTOP_RUN,
         ":search:desktopTest",
+        ":home:testAndroidHostTest",
+        ":app-android:testDebugUnitTest",
     )
 }
@@ -242,9 +244,5 @@ fun makeNoAndroidTasks(): List<String> {
 internal fun makeAppsBuild(): UserBuild {
     return UserBuild(
-        outcomes = listOf(
-            SUCCESS,
-            SUCCESS,
-            SUCCESS,
-        ),
+        outcomes = List(size = 5) { SUCCESS },
         androidModules = listOf(
             "CreateHistoryContractModule::class,",
```
- [ ] 2. Запустить `./gradlew :strata-dagger-gradle-test:test --tests '*UserProjectSpec*'` — падает: сборка проекта пользователя остановлена на `Execution failed for task ':home:compileAndroidHostTest'`, `Cannot access 'class HomeView : …': it is internal in file`. Сам `UserProjectSpec` компилируется: не проходит его проверка сборки
- [ ] 3. Минимальный код: классы своего модуля — в `friendPaths`, со своим тестом

`OwnClassesSpec.kt`:
```kotlin
package io.github.nakulov.strata.dagger.gradle.classpath

import io.github.nakulov.kotestkit.case
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.kotestkit.withGivens
import io.kotest.core.spec.style.BehaviorSpec
import java.io.File

class OwnClassesSpec : BehaviorSpec({
    val ownClasses = OwnClasses(buildDirectory = File(/* pathname = */ "/user/search/build"))

    withGivens(
        nameFn = { case -> "файл: ${case.arg1}" },
        case(arg1 = "/user/search/build/intermediates/classes.jar", arg2 = true),
        case(arg1 = "/user/search-api/build/intermediates/classes.jar", arg2 = false),
        // Имя папки начинается так же, но это другая папка.
        case(arg1 = "/user/search/build-cache/classes.jar", arg2 = false),
    ) { path, expected ->
        shouldReturnTest(expected) { ownClasses.isSatisfiedBy(File(path)) }
    }
})
```
`OwnClasses.kt`:
```kotlin
package io.github.nakulov.strata.dagger.gradle.classpath

import org.gradle.api.specs.Spec
import java.io.File

// Отбирает из зависимостей теста классы его же модуля: они лежат в папке сборки модуля.
internal class OwnClasses(
    private val buildDirectory: File,
) : Spec<File> {

    override fun isSatisfiedBy(element: File): Boolean {
        return element.startsWith(buildDirectory)
    }
}
```
`ShowOwnInternals.kt`:
```kotlin
package io.github.nakulov.strata.dagger.gradle.classpath

import org.gradle.api.Project
import org.jetbrains.kotlin.gradle.tasks.KotlinJvmCompile

// Возвращает тесту internal-классы его модуля. После showRuntimeDependencies Android-плагин отдаёт тесту другой jar с
// классами модуля, и Kotlin уже не считает их своими.
internal fun Project.showOwnInternals(compileTaskName: String) {
    val ownClasses = OwnClasses(
        layout.buildDirectory
            .get()
            .asFile,
    )
    tasks.withType(KotlinJvmCompile::class.java)
        .matching { task -> task.name == compileTaskName }
        .configureEach { task ->
            val classes = task.libraries
                .filter(ownClasses)
            task.friendPaths
                .from(classes)
        }
}
```
`ModuleCompilation.kt`:
```diff
@@ -1,7 +1,9 @@
 package io.github.nakulov.strata.dagger.gradle.module
 
-// Одна компиляция модуля: конфигурация Gradle, из которой компилятор берёт зависимости, и задача KSP перед ним.
+// Одна компиляция модуля: конфигурация Gradle, из которой компилятор берёт зависимости, задача самого компилятора и
+// задача KSP перед ним.
 internal data class ModuleCompilation(
     val classpathName: String,
+    val compileTaskName: String,
     val processorTaskName: String,
     val isTest: Boolean,
```
`AndroidModule.kt`:
```diff
@@ -6,4 +6,6 @@ import com.android.build.api.variant.Variant
 import org.gradle.api.Project
 
+private const val TASK_SUBJECT = "Kotlin"
+
 // Приложение или библиотека Android: Kotlin встроен в Android-плагин.
 internal class AndroidModule(
@@ -41,6 +43,7 @@ internal class AndroidModule(
         return ModuleCompilation(
             classpathName = configuration.name,
-            // kspDebugKotlin, kspDebugUnitTestKotlin.
-            processorTaskName = component.computeTaskName(KotlinModule.KSP, subject = "Kotlin"),
+            // compileDebugKotlin, compileDebugUnitTestKotlin; у KSP — kspDebugKotlin, kspDebugUnitTestKotlin.
+            compileTaskName = component.computeTaskName(action = "compile", TASK_SUBJECT),
+            processorTaskName = component.computeTaskName(KotlinModule.KSP, TASK_SUBJECT),
             isTest = isTest,
         )
```
`CreateModuleCompilation.kt`:
```diff
@@ -8,4 +8,5 @@ internal fun createModuleCompilation(compilation: KotlinCompilation<*>): ModuleC
     return ModuleCompilation(
         classpathName = compilation.compileDependencyConfigurationName,
+        compileTaskName = compileTaskName,
         processorTaskName = compileTaskName.replaceFirst(oldValue = "compile", KotlinModule.KSP),
         isTest = isTest(compilation),
```
`StrataDaggerPlugin.kt`:
```diff
@@ -3,4 +3,5 @@ package io.github.nakulov.strata.dagger.gradle
 import com.google.devtools.ksp.gradle.KspAATask
 import io.github.nakulov.strata.dagger.gradle.artifact.StrataArtifacts
+import io.github.nakulov.strata.dagger.gradle.classpath.showOwnInternals
 import io.github.nakulov.strata.dagger.gradle.classpath.showRuntimeDependencies
 import io.github.nakulov.strata.dagger.gradle.module.KotlinModule
@@ -57,4 +58,5 @@ public class StrataDaggerPlugin : Plugin<Project> {
             if (compilation.isTest) {
                 project.showRuntimeDependencies(compilation.classpathName)
+                project.showOwnInternals(compilation.compileTaskName)
             } else {
                 addAppPluginMissingArgument(project, compilation.processorTaskName)
```
- [ ] 4. Запустить `./gradlew :strata-dagger-gradle:test --tests '*OwnClassesSpec*' :strata-dagger-gradle-test:test --tests '*UserProjectSpec*'` — `BUILD SUCCESSFUL`
- [ ] 5. Запустить `./gradlew :strata-dagger-gradle:check :strata-dagger-gradle-test:check` — `BUILD SUCCESSFUL`
- [ ] 6. Коммит — тест и код вместе

### Задача 16: Код Android видит функции верхнего уровня из библиотек
- Создать: `strata-dagger-gradle/src/main/kotlin/io/github/nakulov/strata/dagger/gradle/classpath/ShowTopLevelFunctions.kt` — вход: `Project.showTopLevelFunctions(configurationName, compileTaskName)`
- Изменить в `strata-dagger-gradle/src/main/kotlin/io/github/nakulov/strata/dagger/gradle/`: `StrataDaggerPlugin.kt:5,58`, `StrataDaggerAppPlugin.kt:2,38` — вызов
- Создать: `strata-dagger-gradle-test/project/app-android/src/main/kotlin/user/app/CreateStartRoute.kt` — функция верхнего уровня в коде приложения
- Изменить: `strata-dagger-gradle-test/project/app-android/src/main/kotlin/user/app/LaunchActivity.kt:8,18` — вызывает её
- Создать: `strata-dagger-gradle-test/project/home/src/androidHostTest/kotlin/user/home/HomeLibrariesSpec.kt` — то же в тесте модуля
- Изменить: `strata-dagger-gradle-test/src/test/kotlin/io/github/nakulov/strata/dagger/gradle/test/UserProjectSpec.kt:20` — пояснение

- [ ] 1. Падающий тест: приложение и Android-тест вызывают `createRoute()` из `strata-navigation`

`CreateStartRoute.kt`:
```kotlin
package user.app

import io.github.nakulov.strata.navigation.Route
import io.github.nakulov.strata.navigation.contract.ScreenContract
import io.github.nakulov.strata.navigation.contract.createRoute
import user.home.main.router.HomeRoute

// createRoute() — функция верхнего уровня из библиотеки Android: приложение должно её видеть.
internal fun createStartRoute(): Route {
    val contract = ScreenContract<Unit> { _ -> HomeRoute }
    return contract.createRoute()
}
```
`LaunchActivity.kt`:
```diff
@@ -8,5 +8,4 @@ import io.github.nakulov.strata.screen.news.NoNavigationRouter
 import io.github.nakulov.strata.screen.view.NoActions
 import user.home.launch.viewmodel.LaunchViewModel
-import user.home.main.router.HomeRoute
 import user.shared.PlainView
 import user.shared.PlainViewState
@@ -18,4 +17,4 @@ class LaunchActivity :
     ) {
 
-    override val startRoute: Route = HomeRoute
+    override val startRoute: Route = createStartRoute()
 }
```
`HomeLibrariesSpec.kt`:
```kotlin
package user.home

import io.github.nakulov.kotestkit.TestOptions
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.strata.navigation.contract.ScreenContract
import io.github.nakulov.strata.navigation.contract.createRoute
import io.kotest.core.spec.style.BehaviorSpec
import user.home.main.router.HomeRoute

// Android-тест видит функции верхнего уровня из библиотек Android: иначе он не скомпилируется.
class HomeLibrariesSpec : BehaviorSpec({
    val contract = ScreenContract<Unit> { _ -> HomeRoute }

    shouldReturnTest(expected = HomeRoute, options = TestOptions(name = "функция верхнего уровня видна")) {
        contract.createRoute()
    }
})
```
`UserProjectSpec.kt`:
```diff
@@ -20,5 +20,6 @@ class UserProjectSpec : BehaviorSpec({
         // Одна сборка на все приложения: модули собираются один раз. Android-приложение падает с Duplicate class,
         // если модули создали один и тот же класс, а тест search — если граф в тесте не видит зависимостей history.
-        // Android-тесты home и приложения не скомпилируются, если не видят internal-классы своего модуля.
+        // Android-тесты home и приложения не скомпилируются, если не видят internal-классы своего модуля, а само
+        // приложение и тест home — если не видят функции верхнего уровня из библиотек Android.
         case(
             arg1 = "приложения и тест модуля экранов",
```
- [ ] 2. Запустить `./gradlew :strata-dagger-gradle-test:test --tests '*UserProjectSpec*'` — падает: сборка проекта пользователя остановлена на `Unresolved reference 'createRoute'` в `:home:compileAndroidHostTest` и `:app-android:compileDebugKotlin`
- [ ] 3. Минимальный код: рядом с вариантом для запуска — вариант для сборки

`ShowTopLevelFunctions.kt`:
```kotlin
package io.github.nakulov.strata.dagger.gradle.classpath

import org.gradle.api.Project
import org.gradle.api.artifacts.type.ArtifactTypeDefinition
import org.gradle.api.attributes.Usage
import org.gradle.api.file.FileCollection
import org.jetbrains.kotlin.gradle.tasks.KotlinJvmCompile

private const val ANDROID_CLASSES = "android-classes-jar"

// Возвращает компилятору функции верхнего уровня из библиотек Android. В варианте для запуска Android-плагин убирает
// из jar их список (META-INF/*.kotlin_module), поэтому рядом нужен и вариант для сборки.
internal fun Project.showTopLevelFunctions(configurationName: String, compileTaskName: String) {
    tasks.withType(KotlinJvmCompile::class.java)
        .matching { task -> task.name == compileTaskName }
        .configureEach { task ->
            task.libraries
                .from(findApiClasses(configurationName))
        }
}

// lenient — не у каждой зависимости есть классы Android в варианте для сборки: такие пропускаются.
private fun Project.findApiClasses(configurationName: String): FileCollection {
    val api = objects.named(Usage::class.java, Usage.JAVA_API)
    return configurations.getByName(configurationName)
        .incoming
        .artifactView { view ->
            view.withVariantReselection()
            view.lenient(/* lenient = */ true)
            view.attributes
                .attribute(Usage.USAGE_ATTRIBUTE, api)
                .attribute(ArtifactTypeDefinition.ARTIFACT_TYPE_ATTRIBUTE, ANDROID_CLASSES)
        }
        .files
}
```
`StrataDaggerAppPlugin.kt`:
```diff
@@ -2,4 +2,5 @@ package io.github.nakulov.strata.dagger.gradle
 
 import io.github.nakulov.strata.dagger.gradle.classpath.showRuntimeDependencies
+import io.github.nakulov.strata.dagger.gradle.classpath.showTopLevelFunctions
 import io.github.nakulov.strata.dagger.gradle.module.ModuleCompilation
 import io.github.nakulov.strata.dagger.gradle.module.onKotlinModule
@@ -38,4 +39,5 @@ public class StrataDaggerAppPlugin : Plugin<Project> {
         if (compilation.isTest) return
         project.showRuntimeDependencies(compilation.classpathName)
+        project.showTopLevelFunctions(compilation.classpathName, compilation.compileTaskName)
     }
 }
```
`StrataDaggerPlugin.kt`:
```diff
@@ -5,4 +5,5 @@ import io.github.nakulov.strata.dagger.gradle.artifact.StrataArtifacts
 import io.github.nakulov.strata.dagger.gradle.classpath.showOwnInternals
 import io.github.nakulov.strata.dagger.gradle.classpath.showRuntimeDependencies
+import io.github.nakulov.strata.dagger.gradle.classpath.showTopLevelFunctions
 import io.github.nakulov.strata.dagger.gradle.module.KotlinModule
 import io.github.nakulov.strata.dagger.gradle.module.onKotlinModule
@@ -58,4 +59,5 @@ public class StrataDaggerPlugin : Plugin<Project> {
             if (compilation.isTest) {
                 project.showRuntimeDependencies(compilation.classpathName)
+                project.showTopLevelFunctions(compilation.classpathName, compilation.compileTaskName)
                 project.showOwnInternals(compilation.compileTaskName)
             } else {
```
- [ ] 4. Запустить `./gradlew :strata-dagger-gradle-test:test --tests '*UserProjectSpec*'` — `BUILD SUCCESSFUL`
- [ ] 5. Запустить `./gradlew :strata-dagger-gradle:check :strata-dagger-gradle-test:check` — `BUILD SUCCESSFUL`
- [ ] 6. Коммит — тест и код вместе

### Приёмка
- [ ] Запустить `./gradlew :strata-dagger-gradle:check :strata-dagger-gradle-test:check :sample:dagger:app-android:check` — `BUILD SUCCESSFUL`
- [ ] Что даёт этот PR — проверено: проект пользователя с плагином собирает Android-тесты с `internal`-классами
- [ ] Крайние случаи обработаны: папка `build-cache` и соседний модуль `search-api` — не свои классы

## PR 13: `PaymentActivity` — касса одного заказа
**Объём:** `sample/dagger/payment` — пакет `activity`; 18 файлов

### Задача 17: `PaymentActivity` и её части
- Создать в `sample/dagger/payment/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/payment/activity/view/`: `PaymentActions.kt`, `PaymentView.kt`, `model/PaymentViewState.kt` — панель над стеком кассы
- Создать в `sample/dagger/payment/src/androidMain/kotlin/io/github/nakulov/strata/sample/dagger/payment/activity/`: `PaymentActivity.kt` — сама Activity; `feature/payment/PaymentFeature.kt`, `feature/payment/PaymentActor.kt`, `feature/payment/model/PaymentAction.kt` — фича панели; `feature/payment/model/PaymentParams.kt` — данные Activity из `Intent`; `router/PaymentRouter.kt`, `router/PaymentNavigation.kt` — закрытие Activity; `router/PaymentIntentFormat.kt` — номер заказа в `Intent`; `viewmodel/PaymentViewModel.kt`
- Создать: `sample/dagger/payment/src/androidMain/AndroidManifest.xml` — объявление Activity
- Изменить: `sample/dagger/payment/build.gradle.kts:26,33` — тесты Android, `PaymentActivity` исключена из покрытия
- Создать: `sample/dagger/payment/src/desktopTest/kotlin/io/github/nakulov/strata/sample/dagger/payment/activity/view/PaymentViewSpec.kt`, `sample/dagger/payment/src/desktopTest/kotlin/io/github/nakulov/strata/sample/dagger/payment/activity/view/PaymentViewSpecData.kt` — панель
- Создать в `sample/dagger/payment/src/androidHostTest/kotlin/io/github/nakulov/strata/sample/dagger/payment/activity/`: `viewmodel/PaymentViewModelSpec.kt` — путь «Закрыть», `router/PaymentIntentFormatSpec.kt` — `Intent`

- [ ] 1. Тест: «Закрыть» закрывает Activity, номер заказа читается из `Intent`, под панелью — стек

`PaymentViewModelSpec.kt`:
```kotlin
package io.github.nakulov.strata.sample.dagger.payment.activity.viewmodel

import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.strata.sample.dagger.payment.activity.feature.payment.PaymentActor
import io.github.nakulov.strata.sample.dagger.payment.activity.feature.payment.PaymentFeature
import io.github.nakulov.strata.sample.dagger.payment.activity.feature.payment.model.PaymentParams
import io.github.nakulov.strata.sample.dagger.payment.activity.router.PaymentRouter
import io.github.nakulov.strata.sample.dagger.payment.activity.view.model.PaymentViewState
import io.github.nakulov.strata.screen.host.ActivityCloser
import io.github.nakulov.strata.screen.log.StrataScreenLogger
import io.github.nakulov.strata.screen.test.runScreenTest
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.kotest.matchers.shouldBe
import io.mockk.mockk
import io.mockk.verifySequence

class PaymentViewModelSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    // Мок без заглушек: предупреждение экрана роняет тест.
    val logger = mockk<StrataScreenLogger>()
    val closer = mockk<ActivityCloser>(relaxUnitFun = true)
    val router = PaymentRouter(closer, logger)

    // Весь путь панели: действие → фича → Router → закрытие Activity.
    given(name = "касса заказа 5 открыта, нажато «Закрыть»") {
        `when` {
            val snapshot = runScreenTest(
                router = router,
                logger = logger,
                viewModelSupplier = {
                    PaymentViewModel(PaymentFeature(PaymentActor()), PaymentParams(orderId = 5))
                },
            ) {
                create()
                viewModel.actions
                    .close()
            }
            then {
                snapshot.viewState shouldBe PaymentViewState(orderId = 5)
                verifySequence { closer.close() }
            }
        }
    }
})
```
`PaymentIntentFormatSpec.kt`:
```kotlin
package io.github.nakulov.strata.sample.dagger.payment.activity.router

import android.content.Intent
import io.github.nakulov.kotestkit.TestOptions
import io.github.nakulov.kotestkit.shouldReturnTest
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.mockk.every
import io.mockk.mockk

private const val ORDER_ID_KEY = "orderId"
private const val MISSING_ORDER_ID = 0L
private const val INTENT_ORDER_ID = 5L

class PaymentIntentFormatSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    val intent = mockk<Intent>()

    shouldReturnTest(expected = intent, options = TestOptions(name = "номер заказа записан")) {
        every { intent.putExtra(ORDER_ID_KEY, INTENT_ORDER_ID) } returns intent
        PaymentIntentFormat.putOrderId(intent, INTENT_ORDER_ID)
    }

    shouldReturnTest(expected = INTENT_ORDER_ID, options = TestOptions(name = "номер заказа прочитан")) {
        every { intent.getLongExtra(ORDER_ID_KEY, MISSING_ORDER_ID) } returns INTENT_ORDER_ID
        PaymentIntentFormat.getOrderId(intent)
    }
})
```
`PaymentViewSpec.kt`:
```kotlin
package io.github.nakulov.strata.sample.dagger.payment.activity.view

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.runComposeUiTest
import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.strata.sample.dagger.payment.activity.view.model.PaymentViewState
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.mockk.excludeRecords
import io.mockk.mockk
import io.mockk.verifySequence

@OptIn(ExperimentalTestApi::class)
class PaymentViewSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    val actions = mockk<PaymentActions>(relaxUnitFun = true)
    // Действия — параметр composable: Compose сравнивает их equals, это не вызов действия.
    excludeRecords { actions.equals(any()) }
    val view = PaymentView(makeStackSlot())

    given(name = "касса заказа 5 показана, нажато «Закрыть»") {
        `when` {
            runComposeUiTest {
                setContent { view.Content(PaymentViewState(orderId = 5), actions) }
                onNodeWithText(CLOSE_TEXT).performClick()
                waitForIdle()
                then {
                    onNodeWithText(ORDER_TEXT).assertExists()
                    onNodeWithText(STACK_TEXT).assertExists()
                    verifySequence { actions.close() }
                }
            }
        }
    }
})
```
`PaymentViewSpecData.kt`:
```kotlin
package io.github.nakulov.strata.sample.dagger.payment.activity.view

import androidx.compose.foundation.text.BasicText
import io.github.nakulov.strata.screen.view.StackSlot

const val ORDER_TEXT = "Заказ №5"
const val CLOSE_TEXT = "Закрыть"
const val STACK_TEXT = "Стек кассы"

// Своя реализация вместо мока — TEST-1: содержимое composable-области мок не нарисует.
fun makeStackSlot(): StackSlot {
    return StackSlot { modifier -> BasicText(text = STACK_TEXT, modifier = modifier) }
}
```
- [ ] 2. Минимальный код: Activity и её части

`sample/dagger/payment/build.gradle.kts`:
```diff
@@ -26,4 +26,7 @@ kotlin {
             implementation(compose.desktop.currentOs)
         }
+        getByName(/* name = */ "androidHostTest").dependencies {
+            implementation(projects.strataScreenTest)
+        }
     }
 }
@@ -33,2 +36,13 @@ standards {
     coverageMinBound = 100
 }
+
+kover {
+    reports {
+        filters {
+            excludes {
+                // Точка входа Android: Activity создаёт система, в host-тестах без Robolectric её не вызвать.
+                classes("io.github.nakulov.strata.sample.dagger.payment.activity.PaymentActivity")
+            }
+        }
+    }
+}
```
`AndroidManifest.xml`:
```xml
<?xml version="1.0" encoding="utf-8"?>
<manifest xmlns:android="http://schemas.android.com/apk/res/android">

    <application>
        <activity
            android:name=".activity.PaymentActivity"
            android:exported="false" />
    </application>
</manifest>
```
`PaymentActivity.kt`:
```kotlin
package io.github.nakulov.strata.sample.dagger.payment.activity

import android.content.Intent
import io.github.nakulov.strata.dagger.activity.ActivityEntry
import io.github.nakulov.strata.dagger.activity.InjectedActivity
import io.github.nakulov.strata.navigation.Route
import io.github.nakulov.strata.sample.dagger.payment.PaymentStack
import io.github.nakulov.strata.sample.dagger.payment.activity.feature.payment.model.PaymentParams
import io.github.nakulov.strata.sample.dagger.payment.activity.router.PaymentIntentFormat
import io.github.nakulov.strata.sample.dagger.payment.activity.router.PaymentRouter
import io.github.nakulov.strata.sample.dagger.payment.activity.view.PaymentActions
import io.github.nakulov.strata.sample.dagger.payment.activity.view.PaymentView
import io.github.nakulov.strata.sample.dagger.payment.activity.view.model.PaymentViewState
import io.github.nakulov.strata.sample.dagger.payment.activity.viewmodel.PaymentViewModel
import io.github.nakulov.strata.sample.dagger.payment.createPaymentStartRoute
import io.github.nakulov.strata.screen.news.NoEvents

// Касса одного заказа. Результат не возвращает: оплаченный заказ отмечен в хранилище, «Заказы» на него подписаны.
@ActivityEntry(stack = PaymentStack::class)
internal class PaymentActivity :
    InjectedActivity<PaymentViewState, NoEvents, PaymentActions, PaymentRouter, PaymentView, PaymentViewModel>(
        viewModelClass = PaymentViewModel::class,
    ) {

    // get(), а не значение: в конструкторе Activity её Intent ещё нет.
    override val startRoute: Route
        get() = createPaymentStartRoute(PaymentIntentFormat.getOrderId(intent))

    override fun createParams(intent: Intent): PaymentParams {
        return PaymentParams(orderId = PaymentIntentFormat.getOrderId(intent))
    }
}
```
`PaymentActor.kt`:
```kotlin
package io.github.nakulov.strata.sample.dagger.payment.activity.feature.payment

import io.github.nakulov.strata.core.actor.Actor
import io.github.nakulov.strata.core.actor.PassThroughHandler
import io.github.nakulov.strata.sample.dagger.payment.activity.feature.payment.model.PaymentAction
import javax.inject.Inject

// Без загрузки: Effect — само действие.
internal class PaymentActor
@Inject constructor() : Actor<PaymentAction, Unit, PaymentAction>() {

    init {
        handle<PaymentAction.Close>(PassThroughHandler())
    }
}
```
`PaymentFeature.kt`:
```kotlin
package io.github.nakulov.strata.sample.dagger.payment.activity.feature.payment

import io.github.nakulov.strata.core.Feature
import io.github.nakulov.strata.core.processor.createReactions
import io.github.nakulov.strata.sample.dagger.payment.activity.feature.payment.model.PaymentAction
import io.github.nakulov.strata.sample.dagger.payment.activity.router.PaymentNavigation
import javax.inject.Inject

// Состояния у панели нет: номер заказа не меняется, а оплачивает его экран под ней.
internal class PaymentFeature
@Inject constructor(
    actor: PaymentActor,
) : Feature<PaymentAction, Unit, PaymentAction, PaymentNavigation>(
    initialState = Unit,
    actor = actor,
    reducer = { state, _ -> state },
    preProcessor = createReactions {
        on<PaymentAction.Close> { _, _ -> out(PaymentNavigation.Closed) }
    },
)
```
`PaymentAction.kt`:
```kotlin
package io.github.nakulov.strata.sample.dagger.payment.activity.feature.payment.model

import io.github.nakulov.strata.core.action.Action
import io.github.nakulov.strata.core.action.Wish

internal sealed interface PaymentAction : Action {

    data object Close : PaymentAction, Wish
}
```
`PaymentIntentFormat.kt`:
```kotlin
package io.github.nakulov.strata.sample.dagger.payment.activity.router

import android.content.Intent

private const val ORDER_ID = "orderId"
private const val NO_ORDER = 0L

// С чем открывают PaymentActivity: номер заказа.
internal object PaymentIntentFormat {

    fun putOrderId(intent: Intent, orderId: Long): Intent {
        return intent.putExtra(ORDER_ID, orderId)
    }

    fun getOrderId(intent: Intent): Long {
        return intent.getLongExtra(ORDER_ID, NO_ORDER)
    }
}
```
`PaymentNavigation.kt`:
```kotlin
package io.github.nakulov.strata.sample.dagger.payment.activity.router

import io.github.nakulov.strata.screen.news.NavigationNews

internal sealed interface PaymentNavigation : NavigationNews {

    data object Closed : PaymentNavigation
}
```
`PaymentRouter.kt`:
```kotlin
package io.github.nakulov.strata.sample.dagger.payment.activity.router

import io.github.nakulov.strata.sample.dagger.payment.activity.view.PaymentActions
import io.github.nakulov.strata.screen.host.ActivityCloser
import io.github.nakulov.strata.screen.log.StrataScreenLogger
import io.github.nakulov.strata.screen.news.Router
import javax.inject.Inject

// Закрывает саму Activity, а не экран её стека. closer новый в каждом onCreate, как и Router.
internal class PaymentRouter
@Inject constructor(
    private val closer: ActivityCloser,
    logger: StrataScreenLogger,
) : Router<PaymentNavigation, PaymentActions>(navigationClass = PaymentNavigation::class, logger) {

    override fun onNavigation(news: PaymentNavigation) {
        when (news) {
            is PaymentNavigation.Closed -> closer.close()
        }
    }
}
```
`PaymentViewModel.kt`:
```kotlin
package io.github.nakulov.strata.sample.dagger.payment.activity.viewmodel

import io.github.nakulov.strata.core.accept
import io.github.nakulov.strata.sample.dagger.payment.activity.feature.payment.PaymentFeature
import io.github.nakulov.strata.sample.dagger.payment.activity.feature.payment.model.PaymentAction
import io.github.nakulov.strata.sample.dagger.payment.activity.feature.payment.model.PaymentParams
import io.github.nakulov.strata.sample.dagger.payment.activity.router.PaymentRouter
import io.github.nakulov.strata.sample.dagger.payment.activity.view.PaymentActions
import io.github.nakulov.strata.sample.dagger.payment.activity.view.model.PaymentViewState
import io.github.nakulov.strata.screen.news.NoEvents
import io.github.nakulov.strata.screen.viewmodel.StrataViewModel
import io.github.nakulov.strata.screen.viewmodel.viewStateOf
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject

internal class PaymentViewModel
@Inject constructor(
    private val feature: PaymentFeature,
    params: PaymentParams,
) : StrataViewModel<PaymentViewState, NoEvents, PaymentActions, PaymentRouter>(
    features = listOf(feature),
    eventClass = NoEvents::class,
),
    PaymentActions {

    override val viewState: StateFlow<PaymentViewState> = viewStateOf(feature) { _ ->
        PaymentViewState(orderId = params.orderId)
    }

    override val actions: PaymentActions
        get() = this

    override fun close() {
        feature.accept(PaymentAction.Close)
    }
}
```
`PaymentParams.kt`:
```kotlin
package io.github.nakulov.strata.sample.dagger.payment.activity.feature.payment.model

// Что Activity нужно из Intent: сам Intent ни фича, ни ViewModel не видят.
internal data class PaymentParams(
    val orderId: Long,
)
```
`PaymentActions.kt`:
```kotlin
package io.github.nakulov.strata.sample.dagger.payment.activity.view

import io.github.nakulov.strata.screen.view.ViewActions

internal interface PaymentActions : ViewActions {

    fun close()
}
```
`PaymentView.kt`:
```kotlin
package io.github.nakulov.strata.sample.dagger.payment.activity.view

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import io.github.nakulov.strata.sample.dagger.payment.activity.view.model.PaymentViewState
import io.github.nakulov.strata.screen.news.NoEvents
import io.github.nakulov.strata.screen.view.StackSlot
import io.github.nakulov.strata.screen.view.StrataView
import javax.inject.Inject

private const val ORDER_PREFIX = "Заказ №"
private const val CLOSE = "Закрыть"

// Панель PaymentActivity и стек кассы под ней. Лежит в commonMain ради UI-тестов: они есть только на desktop.
internal class PaymentView
@Inject constructor(
    private val stack: StackSlot,
) : StrataView<PaymentViewState, NoEvents, PaymentActions>() {

    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    override fun Content(state: PaymentViewState, actions: PaymentActions) {
        Column(modifier = Modifier.fillMaxSize()) {
            TopAppBar(
                title = { Text(text = ORDER_PREFIX + state.orderId) },
                actions = { TextButton(onClick = { actions.close() }) { Text(text = CLOSE) } },
            )
            stack.Content(modifier = Modifier.weight(weight = 1f))
        }
    }
}
```
`PaymentViewState.kt`:
```kotlin
package io.github.nakulov.strata.sample.dagger.payment.activity.view.model

import io.github.nakulov.strata.screen.view.ViewState

internal data class PaymentViewState(
    val orderId: Long,
) : ViewState
```
- [ ] 3. Запустить `./gradlew :sample:dagger:payment:desktopTest --tests '*PaymentViewSpec*' :sample:dagger:payment:testAndroidHostTest` — `BUILD SUCCESSFUL`
- [ ] 4. Запустить `./gradlew :sample:dagger:payment:check` — `BUILD SUCCESSFUL`
- [ ] 5. Коммит — тест и код вместе

### Приёмка
- [ ] Запустить `./gradlew :sample:dagger:payment:check` — `BUILD SUCCESSFUL`
- [ ] Что даёт этот PR — проверено: «Закрыть» проходит путь от панели до `ActivityCloser`
- [ ] Крайние случаи обработаны: `startRoute` читает `Intent` не в конструкторе

## PR 14: Приложение Android открывает оплату в `PaymentActivity`
**Объём:** `sample/dagger/payment-api`, `sample/dagger/payment`, `sample/dagger/app-android` — `PaymentOpener` и маршрут; 15 файлов

### Задача 18: Маршрут в `PaymentActivity` и `PaymentOpener`
- Создать: `sample/dagger/payment-api/build.gradle.kts`, `sample/dagger/payment-api/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/payment/api/PaymentOpener.kt` — вход: `open(navigator, orderId)`
- Изменить: `settings.gradle.kts:94` — новый модуль
- Создать в `sample/dagger/payment/src/androidMain/kotlin/io/github/nakulov/strata/sample/dagger/payment/`: `ActivityPaymentModule.kt` — модуль Dagger; `PaymentRouteEntry.kt` — объявление маршрута; `activity/router/PaymentRoute.kt` — маршрут; `activity/router/ActivityPaymentOpener.kt` — открывает его
- Изменить: `sample/dagger/payment/build.gradle.kts:16,27` — зависимости Android
- Изменить: `sample/dagger/app-android/build.gradle.kts:14`, `sample/dagger/app-android/src/main/kotlin/io/github/nakulov/strata/sample/dagger/app/android/AppComponent.kt:5,13` — касса в приложении
- Создать в `sample/dagger/payment/src/androidHostTest/`: `kotlin/io/github/nakulov/strata/sample/dagger/payment/ActivityPaymentModuleSpec.kt`, `kotlin/io/github/nakulov/strata/sample/dagger/payment/PaymentRouteEntrySpec.kt`, `kotlin/io/github/nakulov/strata/sample/dagger/payment/activity/router/PaymentRouteSpec.kt`, `kotlin/io/github/nakulov/strata/sample/dagger/payment/activity/router/PaymentRouteSpecData.kt`, `resources/payment/payment_route.json`

- [ ] 1. Тест: команда открытия, номер заказа в `Intent`, маршрут в JSON

`ActivityPaymentModuleSpec.kt`:
```kotlin
package io.github.nakulov.strata.sample.dagger.payment

import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.strata.navigation.command.NavigationCommand
import io.github.nakulov.strata.navigation.test.RecordingNavigator
import io.github.nakulov.strata.sample.dagger.payment.activity.router.PaymentRoute
import io.kotest.core.spec.style.BehaviorSpec
import io.kotest.matchers.shouldBe

class ActivityPaymentModuleSpec : BehaviorSpec({
    given(name = "открыта оплата заказа 5") {
        val navigator = RecordingNavigator()
        val opener = ActivityPaymentModule.providePaymentOpener()
        `when` {
            opener.open(navigator, orderId = 5)
            then {
                navigator.commands shouldBe listOf(NavigationCommand.Push(route = PaymentRoute(orderId = 5)))
            }
        }
    }
})
```
`PaymentRouteEntrySpec.kt`:
```kotlin
package io.github.nakulov.strata.sample.dagger.payment

import android.content.Context
import android.content.Intent
import io.github.nakulov.kotestkit.TestOptions
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.strata.sample.dagger.payment.activity.router.PaymentRoute
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkConstructor

private const val ORDER_ID_KEY = "orderId"
private const val INTENT_ORDER_ID = 5L

class PaymentRouteEntrySpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    given(name = "конструктор Intent подменён") {
        val paymentIntent = mockk<Intent>()
        mockkConstructor(Intent::class) {
            every { anyConstructed<Intent>().putExtra(ORDER_ID_KEY, INTENT_ORDER_ID) } returns paymentIntent
            shouldReturnTest(expected = paymentIntent, options = TestOptions(name = "в Intent — номер заказа")) {
                paymentRouteEntry.intentFunction(mockk<Context>(), PaymentRoute(orderId = INTENT_ORDER_ID))
            }
        }
    }
})
```
`PaymentRouteSpec.kt`:
```kotlin
package io.github.nakulov.strata.sample.dagger.payment.activity.router

import io.github.nakulov.kotestkit.serialization.withJson
import io.github.nakulov.strata.navigation.Route
import io.kotest.core.spec.style.BehaviorSpec

class PaymentRouteSpec : BehaviorSpec({
    val route = PaymentRoute(orderId = 5)

    // Маршрут лежит в сохранённом дереве: смена имени сбросила бы стек пользователя.
    withJson(json = makePaymentRouteJson()) {
        shouldDecodeTest<Route>(resource = PAYMENT_ROUTE_RESOURCE, expected = route)
        shouldEncodeTest<Route>(value = route, resource = PAYMENT_ROUTE_RESOURCE)
    }
})
```
`PaymentRouteSpecData.kt`:
```kotlin
package io.github.nakulov.strata.sample.dagger.payment.activity.router

import io.github.nakulov.kotestkit.serialization.DefaultTestJson
import io.github.nakulov.strata.navigation.Route
import kotlinx.serialization.json.Json
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.polymorphic
import kotlinx.serialization.modules.subclass

const val PAYMENT_ROUTE_RESOURCE = "payment/payment_route.json"

// Как в сохранённом дереве: маршрут — полиморфный Route, его имя — в поле type.
fun makePaymentRouteJson(): Json {
    return Json(DefaultTestJson) {
        serializersModule = SerializersModule {
            polymorphic(Route::class) {
                subclass(PaymentRoute::class)
            }
        }
    }
}
```
`payment_route.json`:
```json
{
  "type": "payment",
  "orderId": 5
}
```
- [ ] 2. Минимальный код: модуль API, маршрут, модуль Dagger

`settings.gradle.kts`:
```diff
@@ -94,4 +94,5 @@ include(":sample:dagger:orders")
 include(":sample:dagger:orders-api")
 include(":sample:dagger:payment")
+include(":sample:dagger:payment-api")
 include(":sample:dagger:products")
 include(":sample:dagger:products-api")
```
`sample/dagger/payment-api/build.gradle.kts`:
```kotlin
plugins {
    alias(libs.plugins.strata.sample.library)
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            // Navigator — параметр PaymentOpener: вызывающий видит его через api этого модуля.
            api(projects.strataNavigation)
        }
    }
}

// Порог — замер (KT-TEST-7): в модуле только интерфейс, спек нет.
standards {
    coverageMinBound = 0
}
```
`PaymentOpener.kt`:
```kotlin
package io.github.nakulov.strata.sample.dagger.payment.api

import io.github.nakulov.strata.navigation.holder.Navigator

/**
 * Открывает оплату заказа. Чем она открывается, решает приложение: на Android это отдельная Activity, на desktop —
 * окно кассы.
 */
fun interface PaymentOpener {

    /**
     * Открывает оплату заказа [orderId]. Команда навигации, если она нужна, идёт в [navigator] открывшего экрана.
     */
    fun open(navigator: Navigator, orderId: Long)
}
```
`sample/dagger/payment/build.gradle.kts`:
```diff
@@ -16,4 +16,8 @@ kotlin {
             implementation(libs.compose.material3)
         }
+        androidMain.dependencies {
+            // PaymentOpener нужен графу приложения: его отдаёт ActivityPaymentModule.
+            api(projects.sample.dagger.paymentApi)
+        }
         // UI-тесты Compose — только на десктопе: Android host-тестам нужен Robolectric.
         getByName(/* name = */ "desktopTest").dependencies {
@@ -27,5 +31,8 @@ kotlin {
         }
         getByName(/* name = */ "androidHostTest").dependencies {
+            implementation(projects.strataNavigationTest)
             implementation(projects.strataScreenTest)
+            implementation(libs.kotestkit.serialization)
+            implementation(libs.kotlinx.serialization.json)
         }
     }
```
`PaymentRoute.kt`:
```kotlin
package io.github.nakulov.strata.sample.dagger.payment.activity.router

import io.github.nakulov.strata.navigation.Route
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// Маршрут самой PaymentActivity: лежит в стеке того, кто её открыл.
@Serializable
@SerialName("payment")
internal data class PaymentRoute(
    @SerialName("orderId")
    val orderId: Long,
) : Route
```
`ActivityPaymentOpener.kt`:
```kotlin
package io.github.nakulov.strata.sample.dagger.payment.activity.router

import io.github.nakulov.strata.navigation.command.NavigationCommand
import io.github.nakulov.strata.navigation.holder.Navigator
import io.github.nakulov.strata.sample.dagger.payment.api.PaymentOpener

// Оплата на Android — отдельная Activity поверх экрана, который её открыл.
internal class ActivityPaymentOpener : PaymentOpener {

    override fun open(navigator: Navigator, orderId: Long) {
        navigator.execute(NavigationCommand.Push(route = PaymentRoute(orderId = orderId)))
    }
}
```
`ActivityPaymentModule.kt`:
```kotlin
package io.github.nakulov.strata.sample.dagger.payment

import dagger.Module
import dagger.Provides
import io.github.nakulov.strata.sample.dagger.payment.activity.router.ActivityPaymentOpener
import io.github.nakulov.strata.sample.dagger.payment.api.PaymentOpener

/** Открывает оплату в отдельной Activity. Модуль подключает приложение: на desktop оплата открывается иначе. */
@Module
object ActivityPaymentModule {

    @Provides
    fun providePaymentOpener(): PaymentOpener {
        return ActivityPaymentOpener()
    }
}
```
`PaymentRouteEntry.kt`:
```kotlin
package io.github.nakulov.strata.sample.dagger.payment

import android.content.Intent
import io.github.nakulov.strata.dagger.entry.ScreenEntry
import io.github.nakulov.strata.dagger.entry.createActivityRouteEntry
import io.github.nakulov.strata.sample.dagger.payment.activity.PaymentActivity
import io.github.nakulov.strata.sample.dagger.payment.activity.router.PaymentIntentFormat
import io.github.nakulov.strata.sample.dagger.payment.activity.router.PaymentRoute

// Стек — основной: PaymentActivity открывают экраны магазина, а не кассы.
@ScreenEntry
internal val paymentRouteEntry = createActivityRouteEntry<PaymentRoute>(
    intentFunction = { context, route ->
        PaymentIntentFormat.putOrderId(Intent(context, PaymentActivity::class.java), route.orderId)
    },
)
```
`sample/dagger/app-android/build.gradle.kts`:
```diff
@@ -14,4 +14,5 @@ dependencies {
     implementation(projects.sample.dagger.orders)
     implementation(projects.sample.dagger.orderStorage)
+    implementation(projects.sample.dagger.payment)
     implementation(projects.sample.dagger.products)
     implementation(libs.androidx.activity.compose)
```
`AppComponent.kt`:
```diff
@@ -5,4 +5,5 @@ import io.github.nakulov.strata.dagger.activity.ActivityFactories
 import io.github.nakulov.strata.dagger.app.StrataApp
 import io.github.nakulov.strata.sample.dagger.order.storage.OrderStorageModule
+import io.github.nakulov.strata.sample.dagger.payment.ActivityPaymentModule
 import io.github.nakulov.strata.sample.dagger.products.ProductsModule
 import javax.inject.Singleton
@@ -13,4 +14,5 @@ import javax.inject.Singleton
     modules = [
         StrataAppModule::class,
+        ActivityPaymentModule::class,
         OrderStorageModule::class,
         ProductsModule::class,
```
- [ ] 3. Запустить `./gradlew :sample:dagger:payment:testAndroidHostTest` — `BUILD SUCCESSFUL`
- [ ] 4. Запустить `./gradlew :sample:dagger:payment:check :sample:dagger:payment-api:check :sample:dagger:app-android:check :sample:dagger:app-android:assembleDebug` — `BUILD SUCCESSFUL`
- [ ] 5. Коммит — тест и код вместе

### Приёмка
- [ ] Запустить `./gradlew :sample:dagger:payment:check :sample:dagger:payment-api:check :sample:dagger:app-android:check :sample:dagger:app-android:assembleDebug :sample:dagger:app-desktop:check` — `BUILD SUCCESSFUL`
- [ ] Что даёт этот PR — проверено: `PaymentOpener` кладёт `PaymentRoute` в стек открывшего экрана
- [ ] Крайние случаи обработаны: имя маршрута в сохранённом дереве закреплено тестом

## PR 15: Оплата на desktop открывает окно кассы с заказом
**Объём:** `sample/dagger/app-desktop` — окна в графе; 12 файлов, ещё 1 удалён

### Задача 19: `OpenWindows` в графе и `WindowPaymentOpener`
- Создать в `sample/dagger/app-desktop/src/main/kotlin/io/github/nakulov/strata/sample/dagger/app/desktop/window/`: `WindowContent.kt` — что показывает окно; `WindowPaymentOpener.kt` — открывает окно кассы; `WindowPaymentModule.kt` — связь с `PaymentOpener`
- Удалить: `sample/dagger/app-desktop/src/main/kotlin/io/github/nakulov/strata/sample/dagger/app/desktop/window/WindowKind.kt`
- Изменить в `sample/dagger/app-desktop/src/main/kotlin/io/github/nakulov/strata/sample/dagger/app/desktop/`: `window/OpenWindows.kt:2`, `AppComponent.kt:5,17,24`, `Main.kt:3,19,37`, `PaymentApp.kt:3`
- Изменить: `sample/dagger/app-desktop/build.gradle.kts:13` — `payment-api`, `mockk`
- Создать: `sample/dagger/app-desktop/src/test/kotlin/io/github/nakulov/strata/sample/dagger/app/desktop/window/WindowPaymentOpenerSpec.kt`
- Изменить в `sample/dagger/app-desktop/src/test/kotlin/io/github/nakulov/strata/sample/dagger/app/desktop/`: `PaymentAppSpec.kt:11,22`, `window/OpenWindowsSpec.kt:20,31`, `window/OpenWindowsSpecData.kt:1`

- [ ] 1. Тест: оплата открывает окно с заказом, окна помнят содержимое

`WindowPaymentOpenerSpec.kt`:
```kotlin
package io.github.nakulov.strata.sample.dagger.app.desktop.window

import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.strata.navigation.holder.Navigator
import io.github.nakulov.strata.sample.dagger.payment.createPaymentStartRoute
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.mockk.justRun
import io.mockk.mockk
import io.mockk.verifySequence

class WindowPaymentOpenerSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    given(name = "открыта оплата заказа 5") {
        val openWindows = mockk<OpenWindows> {
            justRun { open(any()) }
        }
        // Мок без заглушек: команда навигации уронила бы тест.
        val navigator = mockk<Navigator>()
        val opener = WindowPaymentOpener(openWindows)
        `when` {
            opener.open(navigator, orderId = 5)
            then {
                verifySequence {
                    openWindows.open(WindowContent.Payment(startRoute = createPaymentStartRoute(orderId = 5)))
                }
            }
        }
    }
})
```
`PaymentAppSpec.kt`:
```diff
@@ -11,4 +11,5 @@ import io.github.nakulov.kotestkit.`when`
 import io.github.nakulov.strata.sample.dagger.app.desktop.fixture.TestWindows
 import io.github.nakulov.strata.sample.dagger.app.desktop.fixture.createWindowOwner
+import io.github.nakulov.strata.sample.dagger.payment.main.router.UnpaidRoute
 import io.kotest.core.spec.IsolationMode
 import io.kotest.core.spec.style.BehaviorSpec
@@ -22,5 +23,5 @@ class PaymentAppSpec : BehaviorSpec({
     val firstPayment = createWindowOwner()
     val shopAction: @Composable () -> Unit = { ShopApp(component) }
-    val paymentAction: @Composable () -> Unit = { PaymentApp(component) }
+    val paymentAction: @Composable () -> Unit = { PaymentApp(component, UnpaidRoute) }
     val windows = mutableStateMapOf(createWindowOwner() to shopAction, firstPayment to paymentAction)
 
```
`OpenWindowsSpec.kt`:
```diff
@@ -20,6 +20,6 @@ class OpenWindowsSpec : BehaviorSpec({
     given(name = "открыты второе окно магазина и касса") {
         `when` {
-            openWindows.open(WindowKind.SHOP)
-            openWindows.open(WindowKind.PAYMENT)
+            openWindows.open(WindowContent.Shop)
+            openWindows.open(makePayment())
             then {
                 openWindows.windows shouldBe makeThreeWindows()
@@ -31,7 +31,7 @@ class OpenWindowsSpec : BehaviorSpec({
     given(name = "касса закрыта и открыта снова") {
         `when` {
-            openWindows.open(WindowKind.PAYMENT)
+            openWindows.open(makePayment())
             openWindows.close(id = 1)
-            openWindows.open(WindowKind.PAYMENT)
+            openWindows.open(makePayment())
             then {
                 openWindows.windows shouldBe makeReopenedPayment()
```
`OpenWindowsSpecData.kt`:
```diff
@@ -1,17 +1,23 @@
 package io.github.nakulov.strata.sample.dagger.app.desktop.window
 
-internal fun makeShopWindow(): Map<Int, WindowKind> {
-    return mapOf(0 to WindowKind.SHOP)
+import io.github.nakulov.strata.sample.dagger.payment.main.router.UnpaidRoute
+
+internal fun makePayment(): WindowContent {
+    return WindowContent.Payment(startRoute = UnpaidRoute)
+}
+
+internal fun makeShopWindow(): Map<Int, WindowContent> {
+    return mapOf(0 to WindowContent.Shop)
 }
 
-internal fun makeThreeWindows(): Map<Int, WindowKind> {
+internal fun makeThreeWindows(): Map<Int, WindowContent> {
     return mapOf(
-        0 to WindowKind.SHOP,
-        1 to WindowKind.SHOP,
-        2 to WindowKind.PAYMENT,
+        0 to WindowContent.Shop,
+        1 to WindowContent.Shop,
+        2 to makePayment(),
     )
 }
 
-internal fun makeReopenedPayment(): Map<Int, WindowKind> {
-    return mapOf(0 to WindowKind.SHOP, 2 to WindowKind.PAYMENT)
+internal fun makeReopenedPayment(): Map<Int, WindowContent> {
+    return mapOf(0 to WindowContent.Shop, 2 to makePayment())
 }
```
- [ ] 2. Минимальный код: окно хранит первый маршрут кассы, `WindowKind.kt` удалён

`sample/dagger/app-desktop/build.gradle.kts`:
```diff
@@ -13,8 +13,10 @@ dependencies {
     implementation(projects.sample.dagger.orderStorage)
     implementation(projects.sample.dagger.payment)
+    implementation(projects.sample.dagger.paymentApi)
     implementation(projects.sample.dagger.products)
     implementation(compose.desktop.currentOs)
     implementation(libs.kotlinx.coroutines.swing)
     testImplementation(libs.compose.ui.test)
+    testImplementation(libs.mockk)
 }
 
```
`WindowContent.kt`:
```kotlin
package io.github.nakulov.strata.sample.dagger.app.desktop.window

import io.github.nakulov.strata.navigation.Route

// Что показывает окно: от этого зависит, какой стек оно просит.
internal sealed interface WindowContent {

    data object Shop : WindowContent

    // startRoute — первый экран кассы: список неоплаченных или сразу один заказ.
    data class Payment(
        val startRoute: Route,
    ) : WindowContent
}
```
`OpenWindows.kt`:
```diff
@@ -2,23 +2,28 @@ package io.github.nakulov.strata.sample.dagger.app.desktop.window
 
 import androidx.compose.runtime.mutableStateMapOf
+import javax.inject.Inject
+import javax.inject.Singleton
 
 // Открытые окна приложения: Main рисует Window на каждое. Сначала открыто одно окно магазина. Ключ — номер открытия:
 // два окна магазина — разные окна. Карта — snapshot: Main перерисовывает окна при открытии и закрытии.
-internal class OpenWindows {
+// Один на приложение и лежит в графе: окна открывает не только меню, но и экран — через PaymentOpener.
+@Singleton
+internal class OpenWindows
+@Inject constructor() {
 
-    val windows: Map<Int, WindowKind>
-        get() = kindsById.toMap()
+    val windows: Map<Int, WindowContent>
+        get() = contentById.toMap()
 
-    private val kindsById = mutableStateMapOf(0 to WindowKind.SHOP)
+    private val contentById = mutableStateMapOf<Int, WindowContent>(0 to WindowContent.Shop)
 
     private var nextId = 1
 
-    fun open(kind: WindowKind) {
-        kindsById[nextId] = kind
+    fun open(content: WindowContent) {
+        contentById[nextId] = content
         nextId += 1
     }
 
     fun close(id: Int) {
-        kindsById.remove(id)
+        contentById.remove(id)
     }
 }
```
`WindowPaymentOpener.kt`:
```kotlin
package io.github.nakulov.strata.sample.dagger.app.desktop.window

import io.github.nakulov.strata.navigation.holder.Navigator
import io.github.nakulov.strata.sample.dagger.payment.api.PaymentOpener
import io.github.nakulov.strata.sample.dagger.payment.createPaymentStartRoute
import javax.inject.Inject

// Оплата на desktop — новое окно кассы с этим заказом. navigator не нужен: окно открывается мимо стека.
internal class WindowPaymentOpener
@Inject constructor(
    private val openWindows: OpenWindows,
) : PaymentOpener {

    override fun open(navigator: Navigator, orderId: Long) {
        openWindows.open(WindowContent.Payment(startRoute = createPaymentStartRoute(orderId)))
    }
}
```
`WindowPaymentModule.kt`:
```kotlin
package io.github.nakulov.strata.sample.dagger.app.desktop.window

import dagger.Binds
import dagger.Module
import io.github.nakulov.strata.sample.dagger.payment.api.PaymentOpener

@Module
internal interface WindowPaymentModule {

    @Binds
    fun bindPaymentOpener(opener: WindowPaymentOpener): PaymentOpener
}
```
`AppComponent.kt`:
```diff
@@ -5,4 +5,6 @@ import io.github.nakulov.strata.dagger.app.StrataApp
 import io.github.nakulov.strata.dagger.stack.MainStack
 import io.github.nakulov.strata.dagger.stack.StackFactory
+import io.github.nakulov.strata.sample.dagger.app.desktop.window.OpenWindows
+import io.github.nakulov.strata.sample.dagger.app.desktop.window.WindowPaymentModule
 import io.github.nakulov.strata.sample.dagger.order.storage.OrderStorageModule
 import io.github.nakulov.strata.sample.dagger.payment.PaymentStack
@@ -17,4 +19,5 @@ import javax.inject.Singleton
         OrderStorageModule::class,
         ProductsModule::class,
+        WindowPaymentModule::class,
     ],
 )
@@ -24,3 +27,5 @@ internal interface AppComponent {
 
     fun getPaymentStack(): StackFactory<PaymentStack>
+
+    fun getOpenWindows(): OpenWindows
 }
```
`Main.kt`:
```diff
@@ -3,10 +3,10 @@ package io.github.nakulov.strata.sample.dagger.app.desktop
 import androidx.compose.runtime.Composable
 import androidx.compose.runtime.key
-import androidx.compose.runtime.remember
 import androidx.compose.ui.window.MenuBar
 import androidx.compose.ui.window.Window
 import androidx.compose.ui.window.application
 import io.github.nakulov.strata.sample.dagger.app.desktop.window.OpenWindows
-import io.github.nakulov.strata.sample.dagger.app.desktop.window.WindowKind
+import io.github.nakulov.strata.sample.dagger.app.desktop.window.WindowContent
+import io.github.nakulov.strata.sample.dagger.payment.main.router.UnpaidRoute
 
 private const val SHOP_TITLE = "Strata Dagger"
@@ -19,11 +19,11 @@ private const val PAYMENT = "Касса"
 fun main() {
     val component = DaggerAppComponent.create()
+    val openWindows = component.getOpenWindows()
     application {
-        val openWindows = remember { OpenWindows() }
-        for ((id, kind) in openWindows.windows) {
+        for ((id, content) in openWindows.windows) {
             key(id) {
                 AppWindow(
                     id = id,
-                    kind = kind,
+                    content = content,
                     component = component,
                     openWindows = openWindows,
@@ -37,22 +37,22 @@ fun main() {
 private fun AppWindow(
     id: Int,
-    kind: WindowKind,
+    content: WindowContent,
     component: AppComponent,
     openWindows: OpenWindows,
 ) {
-    val title = when (kind) {
-        WindowKind.SHOP -> SHOP_TITLE
-        WindowKind.PAYMENT -> PAYMENT_TITLE
+    val title = when (content) {
+        is WindowContent.Shop -> SHOP_TITLE
+        is WindowContent.Payment -> PAYMENT_TITLE
     }
     Window(onCloseRequest = { openWindows.close(id) }, title = title) {
         MenuBar {
             Menu(text = WINDOW_MENU) {
-                Item(text = NEW_WINDOW, onClick = { openWindows.open(WindowKind.SHOP) })
-                Item(text = PAYMENT, onClick = { openWindows.open(WindowKind.PAYMENT) })
+                Item(text = NEW_WINDOW, onClick = { openWindows.open(WindowContent.Shop) })
+                Item(text = PAYMENT, onClick = { openWindows.open(WindowContent.Payment(startRoute = UnpaidRoute)) })
             }
         }
-        when (kind) {
-            WindowKind.SHOP -> ShopApp(component)
-            WindowKind.PAYMENT -> PaymentApp(component)
+        when (content) {
+            is WindowContent.Shop -> ShopApp(component)
+            is WindowContent.Payment -> PaymentApp(component, content.startRoute)
         }
     }
```
`PaymentApp.kt`:
```diff
@@ -3,12 +3,12 @@ package io.github.nakulov.strata.sample.dagger.app.desktop
 import androidx.compose.runtime.Composable
 import io.github.nakulov.strata.dagger.stack.rememberStack
+import io.github.nakulov.strata.navigation.Route
 import io.github.nakulov.strata.navigation.host.StrataNavHost
 import io.github.nakulov.strata.navigation.host.rememberNavigationHolder
-import io.github.nakulov.strata.sample.dagger.payment.main.router.UnpaidRoute
 
 // Содержимое окна кассы. У каждой кассы свой стек, а с ним и свой сеанс оплаты.
 @Composable
-internal fun PaymentApp(component: AppComponent) {
+internal fun PaymentApp(component: AppComponent, startRoute: Route) {
     val stack = rememberStack(component.getPaymentStack())
-    StrataNavHost(rememberNavigationHolder(stack.screens, UnpaidRoute))
+    StrataNavHost(rememberNavigationHolder(stack.screens, startRoute))
 }
```
- [ ] 3. Запустить `./gradlew :sample:dagger:app-desktop:test` — `BUILD SUCCESSFUL`
- [ ] 4. Запустить `./gradlew :sample:dagger:app-desktop:check` — `BUILD SUCCESSFUL`
- [ ] 5. Коммит — тест и код вместе

### Приёмка
- [ ] Запустить `./gradlew :sample:dagger:app-desktop:check` — `BUILD SUCCESSFUL`
- [ ] Что даёт этот PR — проверено: `PaymentOpener` на desktop открывает окно кассы с заказом
- [ ] Крайние случаи обработаны: касса закрыта и открыта снова — окно новое

## PR 16: «Оплатить» в «Заказах»
**Объём:** `sample/dagger/orders` — кнопка и Router; `README.md`; 18 файлов

### Задача 20: Кнопка «Оплатить» открывает кассу с заказом
- Создать в `sample/dagger/orders/src/commonMain/kotlin/io/github/nakulov/strata/sample/dagger/orders/main/`: `router/OrdersNavigation.kt`, `router/OrdersRouter.kt` — просит `PaymentOpener`; `view/OrdersActions.kt` — действие «оплатить»
- Изменить там же: `feature/orders/OrdersActor.kt:7,22`, `feature/orders/OrdersFeature.kt:2,11,17`, `feature/orders/model/OrdersAction.kt:7`, `feature/orders/model/OrdersEffect.kt:8`, `view/OrdersView.kt:1,16,23,42,48`, `viewmodel/OrdersViewModel.kt:4,16,25`
- Изменить: `sample/dagger/orders/build.gradle.kts:15` — `payment-api`
- Создать: `sample/dagger/orders/src/desktopTest/kotlin/io/github/nakulov/strata/sample/dagger/orders/main/router/OrdersRouterSpec.kt`
- Изменить в `sample/dagger/orders/src/desktopTest/kotlin/io/github/nakulov/strata/sample/dagger/orders/`: `OrdersScreensSpec.kt:3,13,34,58`, `OrdersScreensSpecData.kt:7`, `OrdersTestComponent.kt:5,18`, `main/feature/orders/OrdersFeatureSpec.kt:10,47`
- Изменить в `sample/dagger/app-desktop/src/test/kotlin/io/github/nakulov/strata/sample/dagger/app/desktop/`: `PaymentAppSpec.kt:11,45`, `PaymentAppSpecData.kt:1,7` — весь путь на desktop
- Изменить: `README.md:73` — раздел «Магазин на Dagger»

- [ ] 1. Тест: кнопка только у неоплаченного, Router просит `PaymentOpener`, окно кассы открывается с заказом

`OrdersRouterSpec.kt`:
```kotlin
package io.github.nakulov.strata.sample.dagger.orders.main.router

import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.strata.navigation.holder.Navigator
import io.github.nakulov.strata.sample.dagger.payment.api.PaymentOpener
import io.github.nakulov.strata.screen.log.StrataScreenLogger
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.mockk.justRun
import io.mockk.mockk
import io.mockk.verifySequence

class OrdersRouterSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    val navigator = mockk<Navigator>()
    val opener = mockk<PaymentOpener> {
        justRun { open(any(), any()) }
    }
    val router = OrdersRouter(
        navigator,
        opener,
        mockk<StrataScreenLogger>(),
    )

    given(name = "нажата оплата заказа 5") {
        `when` {
            router.onNavigation(OrdersNavigation.OpenPayment(orderId = 5))
            then {
                verifySequence { opener.open(navigator, orderId = 5) }
            }
        }
    }
})
```
`OrdersFeatureSpec.kt`:
```diff
@@ -10,9 +10,12 @@ import io.github.nakulov.strata.sample.dagger.order.storage.api.OrderStorage
 import io.github.nakulov.strata.sample.dagger.orders.main.feature.orders.model.OrdersAction
 import io.github.nakulov.strata.sample.dagger.orders.main.feature.orders.model.OrdersState
+import io.github.nakulov.strata.sample.dagger.orders.main.router.OrdersNavigation
 import io.kotest.core.spec.IsolationMode
 import io.kotest.core.spec.style.BehaviorSpec
 import io.kotest.matchers.shouldBe
 import io.mockk.every
+import io.mockk.justRun
 import io.mockk.mockk
+import io.mockk.verifySequence
 import kotlinx.coroutines.ExperimentalCoroutinesApi
 import kotlinx.coroutines.flow.asFlow
@@ -47,3 +50,23 @@ class OrdersFeatureSpec : BehaviorSpec({
         }
     }
+
+    given(name = "нажата оплата заказа 5") {
+        val newsConsumer = mockk<(List<OrdersNavigation>) -> Unit> {
+            justRun { this@mockk(any()) }
+        }
+        `when` {
+            runTest {
+                feature.test(this) { news ->
+                    accept(OrdersAction.OpenPayment(orderId = 5))
+                    advanceUntilIdle()
+                    newsConsumer(news)
+                }
+            }
+            then {
+                verifySequence { newsConsumer(listOf(OrdersNavigation.OpenPayment(orderId = 5))) }
+                feature.state
+                    .value shouldBe OrdersState(orders = emptyList())
+            }
+        }
+    }
 })
```
`OrdersTestComponent.kt`:
```diff
@@ -5,6 +5,7 @@ import dagger.Component
 import io.github.nakulov.strata.navigation.screen.ScreenFactory
 import io.github.nakulov.strata.sample.dagger.order.storage.api.OrderStorage
+import io.github.nakulov.strata.sample.dagger.payment.api.PaymentOpener
 
-// Маленький граф одного экрана: вместо хранилища приложения — то, что передаст тест.
+// Маленький граф одного экрана: вместо хранилища и открытия оплаты из приложения — то, что передаст тест.
 @Component(modules = [OrdersEntryModule::class])
 internal interface OrdersTestComponent {
@@ -18,4 +19,6 @@ internal interface OrdersTestComponent {
             @BindsInstance
             storage: OrderStorage,
+            @BindsInstance
+            paymentOpener: PaymentOpener,
         ): OrdersTestComponent
     }
```
`OrdersScreensSpec.kt`:
```diff
@@ -3,4 +3,5 @@ package io.github.nakulov.strata.sample.dagger.orders
 import androidx.compose.ui.test.ExperimentalTestApi
 import androidx.compose.ui.test.onNodeWithText
+import androidx.compose.ui.test.performClick
 import androidx.compose.ui.test.runComposeUiTest
 import io.github.nakulov.kotestkit.then
@@ -13,8 +14,11 @@ import io.github.nakulov.strata.sample.dagger.order.storage.api.OrderStorage
 import io.github.nakulov.strata.sample.dagger.order.storage.api.model.OrderModel
 import io.github.nakulov.strata.sample.dagger.orders.main.router.OrdersRoute
+import io.github.nakulov.strata.sample.dagger.payment.api.PaymentOpener
 import io.kotest.core.spec.IsolationMode
 import io.kotest.core.spec.style.BehaviorSpec
 import io.mockk.every
+import io.mockk.justRun
 import io.mockk.mockk
+import io.mockk.verifySequence
 import kotlinx.coroutines.Dispatchers
 import kotlinx.coroutines.ExperimentalCoroutinesApi
@@ -34,6 +38,9 @@ class OrdersScreensSpec : BehaviorSpec({
 
     val storage = mockk<OrderStorage>()
+    val opener = mockk<PaymentOpener> {
+        justRun { open(any(), any()) }
+    }
     val component = DaggerOrdersTestComponent.factory()
-        .create(storage)
+        .create(storage, opener)
     // Мок без заглушек: предупреждение держателя роняет тест.
     val holder = testNavigationHolder(
@@ -58,4 +65,19 @@ class OrdersScreensSpec : BehaviorSpec({
     }
 
+    // Кнопка в списке одна: второй заказ уже оплачен.
+    given(name = "нажато «Оплатить»") {
+        every { storage.observeOrders() } returns flowOf(makeTwoOrders())
+        `when` {
+            runComposeUiTest {
+                setContent { StrataNavHost(holder) }
+                onNodeWithText(PAY_TEXT).performClick()
+                waitForIdle()
+                then {
+                    verifySequence { opener.open(any(), KETTLE_ORDER_ID) }
+                }
+            }
+        }
+    }
+
     given(name = "заказов ещё не было") {
         every { storage.observeOrders() } returns flowOf(emptyList())
```
`OrdersScreensSpecData.kt`:
```diff
@@ -7,9 +7,11 @@ const val KETTLE_ORDER_TEXT = "Чайник × 3, курьер"
 const val MUG_ORDER_TEXT = "Кружка × 1, самовывоз, оплачен"
 const val NO_ORDERS_TEXT = "Заказов пока нет"
+const val PAY_TEXT = "Оплатить"
+const val KETTLE_ORDER_ID = 1L
 
 fun makeTwoOrders(): List<OrderModel> {
     return listOf(
         OrderModel(
-            id = 1,
+            id = KETTLE_ORDER_ID,
             productName = "Чайник",
             quantity = 3,
```
`PaymentAppSpec.kt`:
```diff
@@ -11,7 +11,9 @@ import io.github.nakulov.kotestkit.`when`
 import io.github.nakulov.strata.sample.dagger.app.desktop.fixture.TestWindows
 import io.github.nakulov.strata.sample.dagger.app.desktop.fixture.createWindowOwner
+import io.github.nakulov.strata.sample.dagger.payment.createPaymentStartRoute
 import io.github.nakulov.strata.sample.dagger.payment.main.router.UnpaidRoute
 import io.kotest.core.spec.IsolationMode
 import io.kotest.core.spec.style.BehaviorSpec
+import io.kotest.matchers.shouldBe
 
 // Граф настоящий: два стека приложения, общее хранилище заказов и сеанс у каждой кассы.
@@ -45,4 +47,30 @@ class PaymentAppSpec : BehaviorSpec({
     }
 
+    // Окно рисует Main, здесь — тест: с тем же маршрутом, что и в списке окон.
+    given(name = "«Оплатить» нажато в «Заказах»") {
+        windows -= firstPayment
+        `when` {
+            runComposeUiTest {
+                setContent { TestWindows(windows) }
+                orderKettle()
+                onSection(ORDERS_TITLE).performClick()
+                waitForIdle()
+                onNodeWithText(PAY_TEXT).performClick()
+                waitForIdle()
+                runOnIdle {
+                    windows[createWindowOwner()] = { PaymentApp(component, createPaymentStartRoute(KETTLE_ORDER_ID)) }
+                }
+                waitForIdle()
+                then {
+                    component.getOpenWindows()
+                        .windows shouldBe makeOpenedPayment()
+                    onNodeWithText(FIRST_SESSION_TEXT).assertExists()
+                    onNodeWithText(UNPAID_KETTLE_TEXT).assertExists()
+                    onNodeWithText(BACK_TEXT).assertDoesNotExist()
+                }
+            }
+        }
+    }
+
     given(name = "открыты две кассы, первая закрыта") {
         `when` {
```
`PaymentAppSpecData.kt`:
```diff
@@ -1,4 +1,7 @@
 package io.github.nakulov.strata.sample.dagger.app.desktop
 
+import io.github.nakulov.strata.sample.dagger.app.desktop.window.WindowContent
+import io.github.nakulov.strata.sample.dagger.payment.createPaymentStartRoute
+
 const val UNPAID_KETTLE_TEXT = "Чайник × 1"
 const val PAID_KETTLE_TEXT = "Чайник × 1, самовывоз, оплачен"
@@ -7,2 +10,10 @@ const val PAID_TEXT = "Оплачено"
 const val FIRST_SESSION_TEXT = "Сеанс 1"
 const val SECOND_SESSION_TEXT = "Сеанс 2"
+const val KETTLE_ORDER_ID = 1L
+
+internal fun makeOpenedPayment(): Map<Int, WindowContent> {
+    return mapOf(
+        0 to WindowContent.Shop,
+        1 to WindowContent.Payment(startRoute = createPaymentStartRoute(KETTLE_ORDER_ID)),
+    )
+}
```
- [ ] 2. Минимальный код: действие → фича → Router → `PaymentOpener`

`sample/dagger/orders/build.gradle.kts`:
```diff
@@ -15,4 +15,5 @@ kotlin {
             implementation(projects.strataScreen)
             implementation(projects.sample.dagger.orderStorageApi)
+            implementation(projects.sample.dagger.paymentApi)
             implementation(libs.compose.foundation)
             implementation(libs.compose.material3)
```
`OrdersNavigation.kt`:
```kotlin
package io.github.nakulov.strata.sample.dagger.orders.main.router

import io.github.nakulov.strata.screen.news.NavigationNews

internal sealed interface OrdersNavigation : NavigationNews {

    data class OpenPayment(
        val orderId: Long,
    ) : OrdersNavigation
}
```
`OrdersRouter.kt`:
```kotlin
package io.github.nakulov.strata.sample.dagger.orders.main.router

import io.github.nakulov.strata.navigation.holder.Navigator
import io.github.nakulov.strata.sample.dagger.orders.main.view.OrdersActions
import io.github.nakulov.strata.sample.dagger.payment.api.PaymentOpener
import io.github.nakulov.strata.screen.log.StrataScreenLogger
import io.github.nakulov.strata.screen.news.Router
import javax.inject.Inject

// Чем открывается оплата — отдельной Activity или окном, решает приложение: Router у платформ один.
internal class OrdersRouter
@Inject constructor(
    private val navigator: Navigator,
    private val paymentOpener: PaymentOpener,
    logger: StrataScreenLogger,
) : Router<OrdersNavigation, OrdersActions>(navigationClass = OrdersNavigation::class, logger) {

    override fun onNavigation(news: OrdersNavigation) {
        when (news) {
            is OrdersNavigation.OpenPayment -> paymentOpener.open(navigator, news.orderId)
        }
    }
}
```
`OrdersActions.kt`:
```kotlin
package io.github.nakulov.strata.sample.dagger.orders.main.view

import io.github.nakulov.strata.screen.view.ViewActions

internal interface OrdersActions : ViewActions {

    fun pay(orderId: Long)
}
```
`OrdersAction.kt`:
```diff
@@ -7,3 +7,8 @@ internal sealed interface OrdersAction : Action {
 
     data object Observe : OrdersAction, Wish
+
+    data class OpenPayment(
+        val orderId: Long,
+    ) : OrdersAction,
+        Wish
 }
```
`OrdersEffect.kt`:
```diff
@@ -8,3 +8,7 @@ internal sealed interface OrdersEffect {
         val orders: List<OrderModel>,
     ) : OrdersEffect
+
+    data class PaymentOpened(
+        val orderId: Long,
+    ) : OrdersEffect
 }
```
`OrdersActor.kt`:
```diff
@@ -7,4 +7,5 @@ import io.github.nakulov.strata.sample.dagger.orders.main.feature.orders.model.O
 import io.github.nakulov.strata.sample.dagger.orders.main.feature.orders.model.OrdersEffect
 import io.github.nakulov.strata.sample.dagger.orders.main.feature.orders.model.OrdersState
+import kotlinx.coroutines.flow.flowOf
 import kotlinx.coroutines.flow.map
 import javax.inject.Inject
@@ -22,4 +23,7 @@ internal class OrdersActor
                 .map { orders -> OrdersEffect.Loaded(orders = orders) }
         }
+        on<OrdersAction.OpenPayment>(Strategy.Sequential, errorFunction = { _ -> null }) { open, _ ->
+            flowOf(OrdersEffect.PaymentOpened(orderId = open.orderId))
+        }
     }
 }
```
`OrdersFeature.kt`:
```diff
@@ -2,8 +2,9 @@ package io.github.nakulov.strata.sample.dagger.orders.main.feature.orders
 
 import io.github.nakulov.strata.core.Feature
+import io.github.nakulov.strata.core.processor.createReactions
 import io.github.nakulov.strata.sample.dagger.orders.main.feature.orders.model.OrdersAction
 import io.github.nakulov.strata.sample.dagger.orders.main.feature.orders.model.OrdersEffect
 import io.github.nakulov.strata.sample.dagger.orders.main.feature.orders.model.OrdersState
-import io.github.nakulov.strata.screen.news.NoNavigation
+import io.github.nakulov.strata.sample.dagger.orders.main.router.OrdersNavigation
 import javax.inject.Inject
 
@@ -11,5 +12,5 @@ internal class OrdersFeature
 @Inject constructor(
     actor: OrdersActor,
-) : Feature<OrdersAction, OrdersState, OrdersEffect, NoNavigation>(
+) : Feature<OrdersAction, OrdersState, OrdersEffect, OrdersNavigation>(
     initialState = OrdersState(orders = emptyList()),
     actor = actor,
@@ -17,5 +18,9 @@ internal class OrdersFeature
         when (effect) {
             is OrdersEffect.Loaded -> state.copy(orders = effect.orders)
+            is OrdersEffect.PaymentOpened -> state
         }
     },
+    preProcessor = createReactions {
+        on<OrdersEffect.PaymentOpened> { effect, _ -> out(OrdersNavigation.OpenPayment(orderId = effect.orderId)) }
+    },
 )
```
`OrdersView.kt`:
```diff
@@ -1,4 +1,5 @@
 package io.github.nakulov.strata.sample.dagger.orders.main.view
 
+import androidx.compose.foundation.layout.Column
 import androidx.compose.foundation.layout.PaddingValues
 import androidx.compose.foundation.layout.fillMaxSize
@@ -6,4 +7,5 @@ import androidx.compose.foundation.layout.padding
 import androidx.compose.foundation.lazy.LazyColumn
 import androidx.compose.foundation.lazy.items
+import androidx.compose.material3.Button
 import androidx.compose.material3.ExperimentalMaterial3Api
 import androidx.compose.material3.Scaffold
@@ -16,5 +18,4 @@ import io.github.nakulov.strata.sample.dagger.order.storage.api.model.OrderModel
 import io.github.nakulov.strata.sample.dagger.orders.main.view.model.OrdersViewState
 import io.github.nakulov.strata.screen.news.NoEvents
-import io.github.nakulov.strata.screen.view.NoActions
 import io.github.nakulov.strata.screen.view.StrataView
 import javax.inject.Inject
@@ -23,14 +24,15 @@ private const val SCREEN_PADDING = 16
 private const val TITLE = "Заказы"
 private const val NO_ORDERS = "Заказов пока нет"
+private const val PAY = "Оплатить"
 
-// В панели только заголовок: своего Router у экрана нет, назад возвращает система.
+// В панели только заголовок: назад возвращает система.
 internal class OrdersView
 @Inject constructor(
     private val orderFormatter: OrderFormatter,
-) : StrataView<OrdersViewState, NoEvents, NoActions>() {
+) : StrataView<OrdersViewState, NoEvents, OrdersActions>() {
 
     @OptIn(ExperimentalMaterial3Api::class)
     @Composable
-    override fun Content(state: OrdersViewState, actions: NoActions) {
+    override fun Content(state: OrdersViewState, actions: OrdersActions) {
         val orders = state.orders
         Scaffold(topBar = { TopAppBar(title = { Text(text = TITLE) }) }) { padding ->
@@ -42,5 +44,9 @@ internal class OrdersView
                 )
             } else {
-                OrderList(orders, padding)
+                OrderList(
+                    orders,
+                    padding,
+                    actions,
+                )
             }
         }
@@ -48,11 +54,20 @@ internal class OrdersView
 
     @Composable
-    private fun OrderList(orders: List<OrderModel>, padding: PaddingValues) {
+    private fun OrderList(
+        orders: List<OrderModel>,
+        padding: PaddingValues,
+        actions: OrdersActions,
+    ) {
         LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = padding) {
-            items(orders) { order ->
-                Text(
-                    text = orderFormatter.createLine(order),
-                    modifier = Modifier.padding(all = SCREEN_PADDING.dp),
-                )
+            items(orders) { order -> Order(order, actions) }
+        }
+    }
+
+    @Composable
+    private fun Order(order: OrderModel, actions: OrdersActions) {
+        Column(modifier = Modifier.padding(all = SCREEN_PADDING.dp)) {
+            Text(text = orderFormatter.createLine(order))
+            if (!order.isPaid) {
+                Button(onClick = { actions.pay(order.id) }) { Text(text = PAY) }
             }
         }
```
`OrdersViewModel.kt`:
```diff
@@ -4,8 +4,8 @@ import io.github.nakulov.strata.core.accept
 import io.github.nakulov.strata.sample.dagger.orders.main.feature.orders.OrdersFeature
 import io.github.nakulov.strata.sample.dagger.orders.main.feature.orders.model.OrdersAction
+import io.github.nakulov.strata.sample.dagger.orders.main.router.OrdersRouter
+import io.github.nakulov.strata.sample.dagger.orders.main.view.OrdersActions
 import io.github.nakulov.strata.sample.dagger.orders.main.view.model.OrdersViewState
 import io.github.nakulov.strata.screen.news.NoEvents
-import io.github.nakulov.strata.screen.news.NoNavigationRouter
-import io.github.nakulov.strata.screen.view.NoActions
 import io.github.nakulov.strata.screen.viewmodel.StrataViewModel
 import io.github.nakulov.strata.screen.viewmodel.viewStateOf
@@ -16,8 +16,9 @@ internal class OrdersViewModel
 @Inject constructor(
     private val feature: OrdersFeature,
-) : StrataViewModel<OrdersViewState, NoEvents, NoActions, NoNavigationRouter>(
+) : StrataViewModel<OrdersViewState, NoEvents, OrdersActions, OrdersRouter>(
     features = listOf(feature),
     eventClass = NoEvents::class,
-) {
+),
+    OrdersActions {
 
     override val viewState: StateFlow<OrdersViewState> = viewStateOf(feature) { state ->
@@ -25,9 +26,14 @@ internal class OrdersViewModel
     }
 
-    override val actions: NoActions = NoActions
+    override val actions: OrdersActions
+        get() = this
 
-    // Подписка, а не разовая загрузка: история живёт в своём стеке, а заказ оформляют в другом.
+    // Подписка, а не разовая загрузка: заказ оформляют в другом стеке, а оплачивают в другой Activity или окне.
     override fun onCreate() {
         feature.accept(OrdersAction.Observe)
     }
+
+    override fun pay(orderId: Long) {
+        feature.accept(OrdersAction.OpenPayment(orderId = orderId))
+    }
 }
```
- [ ] 3. Документация — `README.md`:
```diff
@@ -73,4 +73,8 @@ dependencies {
 - касса — модуль `payment` со своим стеком `PaymentStack`. Сеанс оплаты один на её окно: номер одинаков на обоих экранах,
   а у второй кассы он другой. Оплаченный заказ отмечен в «Заказах»;
+- «Оплатить» в «Заказах» открывает кассу с этим заказом: на Android — `PaymentActivity`, на desktop — новое окно. Router
+  «Заказов» один и просит об этом `PaymentOpener`, а чем открыть, решает приложение;
+- Android: части `LaunchActivity` и `PaymentActivity` создаёт Dagger. Стек у них разный, а сеанс оплаты переживает
+  поворот;
 - карточка получает номер товара через `ProductParams`;
 - после поворота на месте всё, после убийства процесса — открытые экраны, количество на карточке и способ доставки.
```
- [ ] 4. Запустить `./gradlew :sample:dagger:orders:desktopTest :sample:dagger:app-desktop:test` — `BUILD SUCCESSFUL`
- [ ] 5. Запустить `./gradlew :sample:dagger:orders:check :sample:dagger:app-desktop:check :sample:dagger:app-android:check` — `BUILD SUCCESSFUL`
- [ ] 6. Коммит — тест и код вместе

### Приёмка
- [ ] Запустить `./gradlew build` — `BUILD SUCCESSFUL`
- [ ] Запустить `./gradlew publishToMavenLocal` — `BUILD SUCCESSFUL`: артефакты для следующей строки
- [ ] Запустить `./gradlew -Pstrata.useArtifacts :sample:dagger:app-android:assembleDebug :sample:dagger:app-android:testDebugUnitTest :sample:dagger:app-desktop:test :sample:dagger:payment:allTests :sample:dagger:orders:allTests` — `BUILD SUCCESSFUL`: магазин собирается из артефактов
- [ ] Что даёт этот PR — проверено: «Оплатить» на desktop открывает окно кассы с заказом
- [ ] Крайние случаи обработаны: у оплаченного заказа кнопки нет
- [ ] Критерий цели: в `LaunchActivity` нет ручной сборки частей
- [ ] Критерий цели: общий объект стека прежний после поворота — `ActivityFactoriesSpec`; на устройстве — «После завершения»
- [ ] Критерий цели: оплата видна в «Заказах» — подписка на хранилище; на устройстве — «После завершения»
- [ ] Критерий цели: `./gradlew build` и магазин с `-Pstrata.useArtifacts` собираются — строки выше
- [ ] Документация: `README.md`

## Открыто
- Нет.

## После завершения
Ручная проверка магазина на Android (`./gradlew :sample:dagger:app-android:installDebug`), настройки эмулятора не менять:
- Оплата видна в заказах: оформить заказ → «Заказы» → «Оплатить» → оплатить. Ожидается: касса закрывается кнопкой «Закрыть», в «Заказах» у заказа «оплачен», кнопки «Оплатить» нет.
- Поворот с открытой оплатой: номер сеанса оплаты прежний, номер заказа в панели прежний, «Закрыть» работает.
- Новый экран после поворота: повернуть магазин, открыть карточку товара и «Заказы». Ожидается: экраны открываются, данные прежние.
- «Закрыть» и системный «назад» в кассе: открыты «Заказы», повторное «Оплатить» снова открывает кассу.
- Убийство процесса с открытой оплатой: свернуть приложение, `adb shell am kill io.github.nakulov.strata.sample.dagger.app.android`, вернуться. Ожидается: касса с тем же заказом, после «Закрыть» — «Заказы».

Другие задачи: #278 — R8 и поиск фабрики по классу Activity; #388 — своя зависимость Activity через `@Inject`.
