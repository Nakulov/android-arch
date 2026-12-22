# Чужая Activity — маршрут навигации

**Цель:** Router открывает чужую Activity обычной командой `Push` и получает её ответ в `onResult`, а `MainActivity` остаётся только местом сборки MVI.
**Архитектура:** Чужая Activity — запись стека с маршрутом `ResultRoute<O>`, на Android связанная с `ActivityResultContract` построителем `activity<R, O>(contract)`. Запись ничего не рисует (под ней виден открывший), один раз запускает Activity, её ответ закрывает только эту запись — результат идёт по общему пути `Pop`. Экран, открытый командой `Push` держателя, отдаёт результат хосту: он лежит в дереве (`NavigationState.hostResult`), `StrataActivity` передаёт его в `onResult` своего Router.
**Стек:** Kotlin Multiplatform, Compose Multiplatform, Navigation 3 (`OverlayScene`), kotlinx.serialization, Activity Result API (`rememberLauncherForActivityResult`), Kotest + KotestKit, MockK.

---

## Ограничения
- `Router` остаётся в commonMain: `ActivityResultContract` в Router не попадает — груминг #246.
- Фича-модули не зависят друг от друга (SCREEN-1): `sample/session` не зависит от `sample/payment`, `PaymentRoute` и `PaymentResult` — в `sample/session`, переходник к `PaymentContract` — в `sample/app-android`.
- Не трогать: `sample/payment/**` — контракт оплаты (`Long -> Long?`) и `PaymentActivity` остаются как есть.
- Без Robolectric: в `strata-navigation` и `strata-screen` UI-тесты Compose только на десктопе (`strata-navigation/build.gradle.kts:24`); склейка с Android исключается из Kover с причиной.
- Ручная проверка через adb: настройки эмулятора не менять без «да» пользователя.
<!-- Упёрся в ограничение — остановись, новый круг обсуждения с пользователем. -->

## Обзор
- Что реализуется: маршрут чужой Activity (`activity<R, O>(contract)` в androidMain `strata-navigation`), доставка результата экранов, открытых `Push` держателя, в Router Activity, перевод оплаты в сэмпле на маршрут.
- Какую проблему решает, что даёт: `MainActivity` сама регистрирует `registerForActivityResult(PaymentContract())` и зовёт `actions.applyPayment` в колбэке (`sample/app-android/.../MainActivity.kt:37`) — логика в месте сборки, результат идёт мимо `Router.onResult`. Router Activity результатов не получает вовсе: `ResultEffect` подключён только у экранов (`strata-screen/.../RememberConnectedViewModel.kt:61`). После задачи — один способ навигации (`Push`) и один путь результата (`onResult`); замена Activity на экран не меняет Router.
- Как встраивается: новая фабрика экрана в `Screens`, новая встроенная стратегия показа в `StrataNavHost`, поле `hostResult` в дереве (сохраняется кодеком), `StrataActivity` подключает приём результата хоста.
- Критерии цели:
  - в `MainActivity` нет лаунчера Activity Result API и логики — только сборка;
  - оплата открывается `holder.execute(Push(PaymentRoute(orderId)))`, ответ приходит в `SessionRouter.onResult` и уходит в `actions.applyPayment`;
  - ответ оплаты доходит после поворота и после убийства процесса во время оплаты;
  - `Replace` и `NewStack` на маршрут чужой Activity — `IllegalStateException`;
  - `check` модулей `strata-navigation`, `strata-screen`, `sample:session`, `sample:app-android` — зелёный.

## Контекст
- Задействованные файлы:
  - `strata-navigation/.../tree/NavigationState.kt:21` — дерево; сериализуется целиком (`NavigationStateCodec.kt`)
  - `strata-navigation/.../tree/StackEntry.kt:16` — `openerId`: кто получит результат записи
  - `strata-navigation/.../command/PopReducer.kt:61` — `dropAbove`: получатель — `openerId` нижней снятой записи или запись под ней
  - `strata-navigation/.../command/CommandReducer.kt:67` — `reduceAt`: разбор команд стека; `reduceFrom` отклоняет `StackCommand` от записи не на вершине (`:40-44`)
  - `strata-navigation/.../command/PushReducer.kt:24` — `pushAbove(target, command, boundaryIndex, openerId)`: Push с пометкой открывшего; ссылку получает последняя запись — новая, оставшаяся при `PopTo` или перенесённая при `MoveToTop`
  - `strata-navigation/.../holder/NavigationHolder.kt:70` — `execute` → `commandReducer.reduceAt(Root)`; `createNavigator`, `createResultReceiver`
  - `strata-navigation/.../host/HostEntryFactory.kt:44` — `CompositionLocalProvider` записи: навигатор, приёмник результата
  - `strata-navigation/.../host/CreateSceneStrategy.kt:9` — встроенная стратегия диалога перед стратегиями приложения
  - `strata-navigation/.../screen/ScreenFactory.kt:40` — публичное `presentation` фабрики
  - `strata-screen/.../host/StrataActivity.kt:142` — сборка в `onCreate`, `showContent` (`:198`)
  - `strata-screen/.../host/ResultEffect.kt:15` — забор результата, пока получатель виден
  - `strata-screen/.../news/Router.kt:52` — `onResult`
  - `sample/session/.../main/router/SessionRouter.kt`, `PaymentLauncher.kt` — Router Activity и интерфейс из #245
  - `sample/app-android/.../session/MainActivity.kt:37`, `navigation/DemoScreens.kt:22`
- Паттерны:
  - inline-построитель + `@PublishedApi internal` фабрика — `ScreenBuilder.kt:57` + `LambdaScreenFactory.kt:11`;
  - `Presentation` с ключом `NavMetadataKey` и своя `OverlayScene`-стратегия — `strata-navigation-material3/.../BottomSheetPresentation.kt`, `BottomSheetSceneStrategy.kt`, `BottomSheetScene.kt`;
  - `CompositionLocal` записи в пакете `screen` — `LocalParentStoreOwner`; пакет `screen` не зависит от `host` (`host` → `screen`); спека на `CompositionLocal` хоста — `LocalRoutesAboveSpec.kt`;
  - имитация убийства процесса в UI-тесте — `TestProcess` (`strata-navigation-test`), образец — `RememberContainerStatesSpec.kt:28`;
  - подмена lifecycle в UI-тесте — `LifecycleRegistry.createUnsafe` + `LocalLifecycleOwner provides`, образец — `VisibilityEffectSpec.kt:40`;
  - результат чужого экрана в спеке Router — `sample/counter/.../main/router/CounterForeignResult.kt`, `CounterRouterSpec.kt:44`; формат маршрута — `sample/session/.../login/router/LoginRouteSpec.kt`.
- Зависимости: `androidx.activity:activity-compose` — уже в каталоге (`libs.androidx.activity.compose`), в `strata-navigation` androidMain добавляется.
- Образцы `ItemListRouter.kt:32`, `CounterRouter.kt:28` (`when` с одним `is` и `else`) нарушают KT-FMT-9, пишем по банку — `if`/`else`. Образцы JSON в `codec/` (объекты в одну строку) нарушают JSON-FMT-1, новый образец пишем по банку. Ключи сохранённого дерева — snake_case, как весь формат (`opener_id`), а не lowerCamelCase JSON-FMT-3: формат уже сохраняется у пользователей, смена — отдельной задачей.
- `sample:session` — порог покрытия 100 (`sample/session/build.gradle.kts:32`).

## Структура файлов

**PR 1 — результат экрана, открытого Push держателя, ждёт хоста**
- Изменить: `strata-screen/src/commonTest/.../fixture/view/TestViewTexts.kt` — подпись кнопки «Открыть следующий»
- Изменить: `strata-screen/src/commonTest/.../fixture/view/TestView.kt:31` — кнопка открывает `Next` навигатором экрана
- Изменить: `strata-screen/src/commonTest/.../fixture/view/TestContainerView.kt:36` — кнопка открывает `Picker` навигатором контейнера
- Изменить: `strata-screen/src/desktopTest/.../host/StrataScreenSpec.kt:128` — `Next` открывает экран, а не держатель
- Изменить: `strata-screen/src/desktopTest/.../host/StrataContainerScreenSpec.kt:94` — `Picker` открывает контейнер, а не держатель
- Изменить: `strata-navigation/src/commonMain/.../tree/NavigationState.kt:21` — поле `hostResult`; вход: `hostResult: NavigationResult? = null`
- Изменить: `strata-navigation/src/commonTest/.../tree/NavigationStateCodecSpec.kt`, `NavigationStateCodecSpecData.kt`, создать `strata-navigation/src/commonTest/resources/codec/host_result_state.json` — `hostResult` сохраняется с деревом
- Изменить: `strata-navigation/src/commonMain/.../command/PopReducer.kt:22` — константа хоста, доставка результата хосту; вход: `PopReducer.HOST_OPENER_ID`
- Изменить: `strata-navigation/src/commonTest/.../command/PopReducerSpec.kt`, `PopReducerSpecData.kt` — результат хосту, замена незабранного
- Изменить: `strata-navigation/src/commonMain/.../command/CommandReducer.kt:67` — Push держателя открывает новую запись от имени хоста; вход: `reduceFromHost(state, command): Reduction`
- Изменить: `strata-navigation/src/commonTest/.../command/CommandReducerSpec.kt` — `reduceFromHost`: Push, Push в Sequence, Push на открытый экран, Pop
- Изменить: `strata-navigation/src/commonMain/.../tree/StackEntry.kt:16` — KDoc `openerId`: значение хоста
- Изменить: `strata-navigation/src/commonMain/.../holder/NavigationHolder.kt:70` — `execute` через `reduceFromHost`, приёмник результата хоста; вход: `createHostResultReceiver(): NavigationResultReceiver`
- Изменить: `strata-navigation/src/commonTest/.../holder/NavigationHolderSpec.kt`, `NavigationHolderSpecData.kt` — `execute`, приёмник хоста
- Изменить (порождённые): `strata-navigation/api/android/strata-navigation.api`, `strata-navigation/api/desktop/strata-navigation.api`
- ≈ 20 файлов

**PR 2 — Router Activity получает результат хоста**
- Создать: `strata-screen/src/commonMain/.../host/HostResultEffect.kt` — забор результата хоста, пока Activity видна; вход: `HostResultEffect(receiver, resultConsumer)`
- Создать: `strata-screen/src/desktopTest/.../host/HostResultEffectSpec.kt` — видна / в фоне
- Изменить: `strata-screen/src/androidMain/.../host/StrataActivity.kt:142,198` — подключение `HostResultEffect` к Router
- Изменить: `strata-screen/build.gradle.kts:56` — причина исключения `StrataActivity` из Kover: приём результата проверяет `HostResultEffectSpec`
- Изменить: `strata-screen/src/commonMain/.../news/Router.kt:46` — KDoc `onResult`: Router экрана и Router Activity
- Изменить: `strata-navigation/README.md:233` — раздел «Результат»: результат хоста
- Изменить: `strata-screen/README.md:308` — Router Activity получает `onResult`
- ≈ 7 файлов

**PR 3 — запись закрывается с результатом не только с вершины**
- Изменить: `strata-navigation/src/commonMain/.../command/PopReducer.kt` — снятие одной записи из середины стека; вход: `dropEntry(target, index, result): Reduction`
- Изменить: `strata-navigation/src/commonTest/.../command/PopReducerSpec.kt`, `PopReducerSpecData.kt` — запись под экранами, запись хоста
- Изменить: `strata-navigation/src/commonMain/.../command/CommandReducer.kt` — закрытие записи по id; вход: `closeEntry(state, entryId, result): Reduction`
- Изменить: `strata-navigation/src/commonTest/.../command/CommandReducerSpec.kt`, `CommandReducerSpecData.kt` — запись во вкладке, записи нет, запись первая
- Изменить: `strata-navigation/src/commonMain/.../holder/NavigationHolder.kt` — закрытие записи для композиции; вход: `createEntryCloseConsumer(entryId): (NavigationResult) -> Unit`
- Изменить: `strata-navigation/src/commonTest/.../holder/NavigationHolderSpec.kt` — закрытие записи с предупреждением в лог
- Создать: `strata-navigation/src/commonMain/.../screen/LocalEntryCloseConsumer.kt` — закрытие своей записи в композиции
- Изменить: `strata-navigation/src/commonMain/.../host/HostEntryFactory.kt:44` — даёт `LocalEntryCloseConsumer` записи
- Создать: `strata-navigation/src/desktopTest/.../screen/LocalEntryCloseConsumerSpec.kt`, `LocalEntryCloseConsumerSpecData.kt` — запись закрывает себя, вне хоста — ошибка
- ≈ 12 файлов

**PR 4 — чужая Activity открывается маршрутом**
- Создать: `strata-navigation/src/commonMain/.../screen/OutsidePresentation.kt` — метка записи чужой Activity
- Создать: `strata-navigation/src/commonMain/.../host/OutsideScene.kt` — сцена: запись поверх открывшего
- Создать: `strata-navigation/src/commonMain/.../host/OutsideSceneStrategy.kt` — выбор сцены по метке
- Изменить: `strata-navigation/src/commonMain/.../host/CreateSceneStrategy.kt:9` — встроенная стратегия чужой Activity
- Создать: `strata-navigation/src/desktopTest/.../host/OutsideSceneStrategySpec.kt`, `OutsideSceneStrategySpecData.kt` — открывший виден, запись одна
- Изменить: `strata-navigation/src/commonMain/.../command/PushReducer.kt:9` — `Replace`/`NewStack` на чужую Activity — ошибка; вход: `PushReducer(entryFactory, screens)`
- Изменить: `strata-navigation/src/commonMain/.../holder/CreateNavigationHolder.kt:34` — `PushReducer(entryFactory, screens)`
- Изменить: `strata-navigation/src/commonTest/.../command/PushReducerSpec.kt`, `PushReducerSpecData.kt` — `Replace`, `NewStack` с чужой Activity
- Изменить: `strata-navigation/src/commonMain/.../command/NavigationCommand.kt:54,80` — KDoc `Replace`, `NewStack`: ошибка на чужую Activity
- Изменить: `strata-navigation/src/commonMain/.../holder/NavigationHolder.kt:60` — `@throws` у `execute`
- Создать: `strata-navigation/src/commonMain/.../screen/OutsideLaunchEffect.kt` — запуск один раз за жизнь записи; вход: `OutsideLaunchEffect(launchAction)`
- Создать: `strata-navigation/src/desktopTest/.../screen/OutsideLaunchEffectSpec.kt` — запуск, без повтора после убийства процесса
- Создать: `strata-navigation/src/androidMain/.../screen/ActivityScreenFactory.kt` — фабрика записи чужой Activity
- Создать: `strata-navigation/src/androidMain/.../screen/ActivityBuilder.kt` — построитель; вход: `activity<R : ResultRoute<O>, O : NavigationResult>(contract: ActivityResultContract<R, O>): ScreenFactory<R>`
- Изменить: `strata-navigation/build.gradle.kts` — `activity-compose` в androidMain, исключение склейки из Kover
- Изменить (порождённый): `strata-navigation/api/android/strata-navigation.api`
- Изменить: `strata-navigation/README.md` — раздел «Чужая Activity»
- ≈ 19 файлов

**PR 5 — оплата в сэмпле открывается маршрутом**
- Создать: `sample/session/src/commonMain/.../main/router/PaymentRoute.kt` — маршрут оплаты
- Создать: `sample/session/src/commonMain/.../main/router/PaymentResult.kt` — ответ оплаты
- Изменить: `sample/session/src/commonMain/.../main/router/SessionRouter.kt` — `Push(PaymentRoute)`, `onResult`
- Удалить: `sample/session/src/commonMain/.../main/router/PaymentLauncher.kt`
- Создать: `sample/session/src/desktopTest/.../main/router/PaymentRouteSpec.kt`, `PaymentRouteSpecData.kt`, `sample/session/src/desktopTest/resources/session/payment_route.json` — формат маршрута в сохранённом дереве
- Создать: `sample/session/src/desktopTest/.../main/router/PaymentResultSpec.kt`, `PaymentResultSpecData.kt`, `sample/session/src/desktopTest/resources/session/payment_result.json` — формат результата в сохранённом дереве
- Изменить: `sample/session/src/desktopTest/.../main/router/SessionRouterSpec.kt` — переходы, ответ оплаты, чужой результат
- Создать: `sample/session/src/desktopTest/.../main/router/SessionRouterSpecData.kt`, `SessionForeignResult.kt` — предупреждение о чужом результате
- Изменить: `sample/session/src/desktopTest/.../main/viewmodel/SessionViewModelSpec.kt:13,35-41,114` — без `PaymentLauncher`, оплата — `Push`
- Создать: `sample/app-android/src/main/.../navigation/PaymentRouteContract.kt` — переходник маршрута к `PaymentContract`
- Изменить: `sample/app-android/src/main/.../navigation/DemoScreens.kt:22` — регистрация `activity<PaymentRoute, PaymentResult>`
- Изменить: `sample/app-android/src/main/.../session/MainActivity.kt:12,35-39,52` — без лаунчера
- Изменить: `docs/project/screen-layout.md:92` — SCREEN-4: маршрут и результат чужой Activity
- Изменить: `strata-screen/README.md:314` — вторая Activity открывается маршрутом
- ≈ 18 файлов (удалённый не считается)

## Прогресс
- `[x]` — сразу после завершения; ➕ — новая задача (только с согласия пользователя); ⚠️ — проблема или блокер.
- Отклонение от объёма — обнови план. Всё — не молча: сообщай пользователю.
- План синхронен с фактической работой.

## Обзор решения
- Подход и архитектура: из груминга — маршрут для чужой Activity (`PaymentRoute : ResultRoute<PaymentResult>`, `Push` + `onResult`; на Android маршрут связан с `ActivityResultContract` в `Screens`).
- Решения:
  - Пометка хоста — `openerId = PopReducer.HOST_OPENER_ID` (`"strata.host"`) у новой записи, открытой `Push` команды держателя, в том числе внутри `Sequence`, `OnRoot`, `OnChild` — изменено при плане: в груминге только `holder.execute(Push)`; иначе `holder.execute(Sequence(Push))` отдавал бы результат экрану под ним, а `holder.execute(Push)` — хосту. id записей — UUID, с `"strata.host"` не совпадают. Константа — в companion `PopReducer` рядом с `NOT_FOUND`, а не в `StackEntry`: companion у `@Serializable`-класса меняет сгенерированный доступ к `serializer()`.
  - Запись, которую `Push(ifExists = PopTo | MoveToTop)` держателя нашёл в стеке, хостовую ссылку не получает и сохраняет своего открывшего — ревью плана: иначе ссылка из уведомления увела бы результат у экрана, который его ждёт. Проверка — в `CommandReducer` до вызова редьюсера (новая запись → `pushAbove` с хостом, найденная → `push`).
  - Закрытие записи ответом — функция `holder.createEntryCloseConsumer(entryId)`, поданная в композицию `LocalEntryCloseConsumer`, — изменено при плане: в груминге «внутренняя команда». `NavigationCommand` — публичный `sealed`, внутренний наследник ломает `when` в коде приложений. `Pop` навигатора записи не годится: команда от записи не на вершине отклоняется (`CommandReducer.kt:40-44`), ответ потерялся бы.
  - Запись чужой Activity первая в стеке (стартовый маршрут) — ответ отклоняется с предупреждением, а не падает: снять единственную запись нельзя.
  - Запись чужой Activity узнаётся по `presentation is OutsidePresentation` — и в стратегии показа, и в `PushReducer`: отдельный признак фабрики дублировал бы тот же факт (ревью плана).
  - Однократный запуск — `OutsideLaunchEffect` в commonMain с флагом в `rememberSaveable`, проверка на десктопе с `TestProcess`; `ActivityScreenFactory` и `ActivityBuilder` исключены из Kover — изменено при плане: в груминге androidHostTest с подменённым `ActivityResultRegistry`, но UI-тестам Compose на Android нужен Robolectric (решение пользователя, этап 2).
  - `StrataActivity` без спеки: она уже исключена из Kover (`strata-screen/build.gradle.kts:56`); приём результата — в `HostResultEffect`, спека на десктопе — изменено при плане (в груминге androidHostTest `StrataActivity`).
  - `PaymentRoute`, `PaymentResult` — в `sample/session/.../main/router/` (SCREEN-4: то, через что Router выходит за стек), переходник `PaymentRouteContract` — в пакете `navigation` `sample/app-android`, рядом с `DemoScreens`, который его регистрирует (`session` уже импортирует `navigation` — обратный импорт дал бы цикл, COM-PKG-3) — изменено при плане: в груминге в `sample/payment`, это дало бы зависимость `session → payment` (SCREEN-1).
  - Спеки `strata-screen`, где держатель открывал экран и ждал результат на экране под ним (`StrataScreenSpec.kt:128`, `StrataContainerScreenSpec.kt:94`), открывают экран навигатором экрана — до смены поведения, первой задачей.
- Как вписывается в систему: `Push`, `PopReducer`, `entry.result`, `ResultEffect`, `Router.onResult` — существующие; новое — поле дерева, встроенная стратегия, фабрика в androidMain.
- Обратная совместимость: не нужна — библиотека не выпущена; поведенческое изменение ядра: результат экрана, открытого `Push` держателя, получает хост, а не экран под ним.
- Запасной: `ResultLauncher` в конструкторе Router, регистрация лаунчера в `StrataActivity` — переходим, если на устройстве ответ `rememberLauncherForActivityResult` в записи стека не доходит после убийства процесса.
- Отклонено:
  - `ResultLauncher` в конструкторе Router — контракт остаётся в `createRouter` у сборки, два способа «открыть с результатом» (`Push` и `launch`), замена Activity на экран меняет Router, десктопу нужна заглушка (груминг);
  - поле «ждёт результат» в `NavigationState` — вторая доставка рядом с `Pop`, новые ветки редьюсеров и кодека (груминг);
  - `registerOnResults(viewModel, activity)` в Router — Router переехал бы в androidMain и держал бы Activity, для `StrataScreen` не работает (груминг);
  - перенести `OpenPayment` в Router экрана — обход: Router Activity так и не получает результат (груминг);
  - внутренняя команда `NavigationCommand` для закрытия записи — публичный `sealed` (см. «Решения»);
  - признак `ScreenFactory.opensOutside` — второй признак того же факта, что `OutsidePresentation` (ревью плана);
  - androidHostTest фабрики с Robolectric — новая зависимость и медленный `check` (этап 2).

## Технические детали
- Структуры данных и изменения:
  - `NavigationState(root, hostResult: NavigationResult? = null)`, JSON-ключ `host_result`.
  - `OutsidePresentation` — `internal class`, ключ `companion object Key : NavMetadataKey<OutsidePresentation>`; её ставит только `ActivityScreenFactory`.
- Параметры и форматы:
  - в KMP-модулях задачи `test` нет: спеки commonTest и desktopTest идут в `desktopTest`, androidHostTest — в `testAndroidHostTest`; одна спека — `./gradlew :<модуль>:desktopTest --tests '*<Имя>Spec*'`;
  - публичный API модулей `strata-*` записан в дампах `api/*/<модуль>.api`; `check` сверяет их (`checkKotlinAbi`), после правки API — `./gradlew :<модуль>:updateKotlinAbi`, дампы — в том же коммите.
- Поток обработки:
  - открытие: News `OpenPayment` → `SessionRouter.onNavigation` → `holder.execute(Push(PaymentRoute(7)))` → `reduceFromHost` → `pushAbove(openerId = "strata.host")` → `OutsideSceneStrategy` рисует запись поверх открывшего → `ActivityScreenFactory.Content` → `OutsideLaunchEffect` → `launcher.launch(route)`;
  - ответ: `PaymentRouteContract.parseResult` → `LocalEntryCloseConsumer.current(result)` → `holder.createEntryCloseConsumer(id)` → `closeEntry` → `dropEntry` → `deliverTo("strata.host")` → `hostResult` → `HostResultEffect` (Activity STARTED) → `SessionRouter.onResult` → `actions.applyPayment`;
  - из экрана (`navigator.execute(Push(...))`) — тот же путь, результат в `entry.result` экрана;
  - поворот: стек в держателе, флаг в `rememberSaveable`, лаунчер регистрируется заново с тем же ключом; убийство процесса: запись и `openerId` — в сохранённом дереве, ответ — от `ActivityResultRegistry` по ключу, `hostResult` — в дереве.

## Состав работ
**Шаги реализации** (в этой кодовой базе):
- PR 1: результат экрана, открытого Push держателя, ждёт хоста
  - [x] Задача 1: спеки экрана открывают экраны навигатором экрана
  - [x] Задача 2: дерево хранит результат хоста
  - [x] Задача 3: снятие записи отдаёт результат хосту
  - [x] Задача 4: Push держателя открывает новую запись от имени хоста
  - [x] Задача 5: держатель отдаёт результат хоста
  - [x] Приёмка
- PR 2: Router Activity получает результат хоста
  - [x] Задача 6: результат хоста забирается, пока Activity видна
  - [x] Задача 7: StrataActivity передаёт результат хоста в Router
  - [x] Приёмка
- PR 3: запись закрывается с результатом не только с вершины
  - [x] Задача 8: снятие одной записи из середины стека
  - [x] Задача 9: закрытие записи по id
  - [x] Задача 10: запись закрывает себя из композиции
  - [x] Приёмка
- PR 4: чужая Activity открывается маршрутом
  - [x] Задача 11: запись чужой Activity показана поверх открывшего
  - [x] Задача 12: Replace и NewStack не кладут запись чужой Activity
  - [x] Задача 13: Activity запускается один раз за жизнь записи
  - [x] Задача 14: построитель activity<R, O>(contract)
  - [x] Приёмка
- PR 5: оплата в сэмпле открывается маршрутом
  - [x] Задача 15: SessionRouter открывает оплату маршрутом
  - [x] Задача 16: Android-приложение регистрирует оплату маршрутом
  - [x] Задача 17: документация раскладки и сэмпла
  - [x] Приёмка

**После завершения** (внешнее, без чекбоксов):
- Ручная проверка на эмуляторе — сценарии в разделе «После завершения».

## PR 1: результат экрана, открытого Push держателя, ждёт хоста
**Объём:** `strata-navigation` — дерево, редьюсеры, держатель, их спеки, дампы ABI; `strata-screen` — фикстуры и две спеки; ≈ 20 файлов

### Задача 1: спеки экрана открывают экраны навигатором экрана
- Изменить: `strata-screen/src/commonTest/kotlin/io/github/nakulov/strata/screen/fixture/view/TestViewTexts.kt` — подпись кнопки
- Изменить: `strata-screen/src/commonTest/kotlin/io/github/nakulov/strata/screen/fixture/view/TestView.kt:31` — кнопка `Next`
- Изменить: `strata-screen/src/commonTest/kotlin/io/github/nakulov/strata/screen/fixture/view/TestContainerView.kt:36` — кнопка `Picker`
- Изменить: `strata-screen/src/desktopTest/kotlin/io/github/nakulov/strata/screen/host/StrataScreenSpec.kt:128`
- Изменить: `strata-screen/src/desktopTest/kotlin/io/github/nakulov/strata/screen/host/StrataContainerScreenSpec.kt:94`

Правка только тестов, поведение кода не меняется: спеки зелёные до и после. Зачем: после задачи 4 результат экрана, открытого `holder.execute(Push)`, уходит хосту, и эти два случая перестали бы проверять доставку экрану.

- [x] 1. `TestViewTexts.kt` — после `SCREEN_OPEN_LABEL`:
  ```kotlin
  const val SCREEN_NEXT_LABEL = "Открыть следующий"
  ```
- [x] 2. `TestView.kt` — в `Column` после кнопки `SCREEN_OPEN_LABEL` и функция под `createOpenPicker`:
  ```kotlin
              BasicText(
                  text = SCREEN_NEXT_LABEL,
                  modifier = Modifier.clickable { actions.emit(createOpenNext()) },
              )
  ```
  ```kotlin
      private fun createOpenNext(): ScreenNews {
          return ScreenTestNews.Opened(command = NavigationCommand.Push(route = ScreenTestRoute.Next))
      }
  ```
- [x] 3. `TestContainerView.kt` — в `Column` после кнопки `CONTAINER_SELECT_LABEL` и функция под `createSelectSecondTab` (вкладки в `makeContainerHolder` — `BasicText`, подпись `SCREEN_OPEN_LABEL` не повторяется):
  ```kotlin
              BasicText(
                  text = SCREEN_OPEN_LABEL,
                  modifier = Modifier.clickable { actions.emit(createOpenPicker()) },
              )
  ```
  ```kotlin
      private fun createOpenPicker(): ScreenTestNews.Opened {
          return ScreenTestNews.Opened(command = NavigationCommand.Push(route = ScreenTestRoute.Picker))
      }
  ```
- [x] 4. `StrataScreenSpec.kt` — в given «результат полноэкранного экрана при возврате» строку 128 `holder.execute(NavigationCommand.Push(route = ScreenTestRoute.Next))` заменить (строки 154 и 198 не трогать — там результата нет):
  ```kotlin
                  onNodeWithText(SCREEN_NEXT_LABEL).performClick()
  ```
  импорт: `import io.github.nakulov.strata.screen.fixture.view.SCREEN_NEXT_LABEL`.
- [x] 5. `StrataContainerScreenSpec.kt` — в given «диалог над контейнером закрыт с результатом» строку 94 `holder.execute(NavigationCommand.Push(route = ScreenTestRoute.Picker))` заменить:
  ```kotlin
                  onNodeWithText(SCREEN_OPEN_LABEL).performClick()
  ```
  импорт: `import io.github.nakulov.strata.screen.fixture.view.SCREEN_OPEN_LABEL`.
- [x] 6. Запустить `./gradlew :strata-screen:desktopTest --tests '*StrataScreenSpec*' --tests '*StrataContainerScreenSpec*'` — `BUILD SUCCESSFUL`
- [x] 7. Запустить `./gradlew :strata-screen:check` — `BUILD SUCCESSFUL`
- [x] 8. Коммит

### Задача 2: дерево хранит результат хоста
- Изменить: `strata-navigation/src/commonMain/kotlin/io/github/nakulov/strata/navigation/tree/NavigationState.kt:21`
- Изменить: `strata-navigation/src/commonTest/kotlin/io/github/nakulov/strata/navigation/tree/NavigationStateCodecSpec.kt`, `NavigationStateCodecSpecData.kt`
- Создать: `strata-navigation/src/commonTest/resources/codec/host_result_state.json`
- Изменить (порождённые): `strata-navigation/api/android/strata-navigation.api`, `strata-navigation/api/desktop/strata-navigation.api`

- [x] 1. Тест: образец с `host_result` разбирается и записывается.
  `NavigationStateCodecSpecData.kt` — константа к остальным и функция в конец:
  ```kotlin
  const val CODEC_HOST_RESULT_RESOURCE = "codec/host_result_state.json"
  ```
  ```kotlin
  // Результат экрана, открытого командой держателя, ждёт хоста: сохраняется с деревом.
  fun makeCodecHostResultState(): NavigationState {
      return NavigationState(
          root = listOf(StackEntry(id = HOME_ID, route = TestRoute.Home)),
          hostResult = TestResult.Picked(id = ITEM_KEY),
      )
  }
  ```
  `NavigationStateCodecSpec.kt` — в `withJson` после пары `CODEC_OPENER_RESOURCE`:
  ```kotlin
          shouldDecodeTest(resource = CODEC_HOST_RESULT_RESOURCE, expected = makeCodecHostResultState())
          shouldEncodeTest(value = makeCodecHostResultState(), resource = CODEC_HOST_RESULT_RESOURCE)
  ```
  `codec/host_result_state.json` (по JSON-FMT-1 — пара на строку; соседние образцы не образец):
  ```json
  {
    "root": [
      {
        "id": "home",
        "route": {
          "type": "home"
        }
      }
    ],
    "host_result": {
      "type": "picked",
      "id": 7
    }
  }
  ```
- [x] 2. Минимальный код: поле `hostResult` в `NavigationState.kt` — KDoc класса и конструктор:
  ```kotlin
   * @property root корневой стек снизу вверх; последняя запись — верхний экран
   * @property hostResult результат экрана, открытого командой `Push` держателя, который Router Activity или окна ещё
   * не забрал; `null` — результата нет
   * @throws IllegalArgumentException если [root] пуст
   */
  @Serializable
  public data class NavigationState(
      @SerialName("root")
      public val root: List<StackEntry>,
      @SerialName("host_result")
      public val hostResult: NavigationResult? = null,
  ) {
  ```
  импорт: `import io.github.nakulov.strata.navigation.NavigationResult`.
- [x] 3. Запустить `./gradlew :strata-navigation:updateKotlinAbi` — `BUILD SUCCESSFUL`, в дампах `api/android` и `api/desktop` новые `getHostResult`, `component2`, `copy`
- [x] 4. Запустить `./gradlew :strata-navigation:desktopTest --tests '*NavigationStateCodecSpec*'` — `BUILD SUCCESSFUL`
- [x] 5. Запустить `./gradlew :strata-navigation:check` — `BUILD SUCCESSFUL`
- [x] 6. Коммит — тест, код и дампы вместе

### Задача 3: снятие записи отдаёт результат хосту
- Изменить: `strata-navigation/src/commonMain/kotlin/io/github/nakulov/strata/navigation/command/PopReducer.kt:22`
- Изменить: `strata-navigation/src/commonTest/kotlin/io/github/nakulov/strata/navigation/command/PopReducerSpec.kt`, `PopReducerSpecData.kt`

Изменение поведения: запись с `openerId = "strata.host"` сейчас ищет открывшего в дереве и отдаёт результат с предупреждением `RESULT_OPENER_GONE`. Константа хоста нужна тесту — она вводится первым шагом.

- [x] 1. Константа хоста в companion `PopReducer` (тест без неё не компилируется; поведение не меняет):
  ```kotlin
      companion object {

          // Результат indexOf* для записи, которой нет в стеке; общий для редьюсеров стека.
          const val NOT_FOUND = -1

          // openerId записи, открытой командой держателя: результат получит хост — Router Activity или окна. id
          // записей — UUID, с этим значением они не совпадают.
          const val HOST_OPENER_ID = "strata.host"
      }
  ```
- [x] 2. Падающий тест.
  `PopReducerSpecData.kt` — константа к остальным и функции в конец (импорты `StackAddress`, `StackTarget`):
  ```kotlin
  const val HOST_RESULT_REPLACED_MESSAGE =
      "Новый результат заменил незабранный: Router Activity или окна не получил прошлый"
  ```
  ```kotlin
  // Выбор открыт командой держателя: его результат ждёт хоста, а не экрана под ним.
  fun makePopHostPickerStack(): List<StackEntry> {
      return listOf(makePopHomeEntry(), makePopOpenedPickerEntry(openerId = PopReducer.HOST_OPENER_ID))
  }

  internal fun makePopHostPickerTarget(): StackTarget {
      return makeRootTarget(makePopHostPickerStack())
  }

  internal fun makePopHostWaitingTarget(): StackTarget {
      return StackTarget(
          state = NavigationState(root = makePopHostPickerStack(), hostResult = makePopPickedResult()),
          address = StackAddress.Root,
      )
  }

  internal fun makePopHostDeliveredApplied(): Reduction {
      return Reduction.Applied(state = NavigationState(root = makePopHomeStack(), hostResult = makePopPickedResult()))
  }

  internal fun makePopHostReplacedApplied(): Reduction {
      return Reduction.Applied(
          state = NavigationState(root = makePopHomeStack(), hostResult = makePopPickedResult()),
          warnings = listOf(HOST_RESULT_REPLACED_MESSAGE),
      )
  }
  ```
  `PopReducerSpec.kt` — в конец спеки:
  ```kotlin
      withGivens(
          nameFn = { case -> "Pop экрана, открытого держателем: ${case.arg1}" },
          case(
              arg1 = "хост ничего не ждёт",
              arg2 = makePopHostPickerTarget(),
              arg3 = makePopHostDeliveredApplied(),
          ),
          case(
              arg1 = "поверх незабранного",
              arg2 = makePopHostWaitingTarget(),
              arg3 = makePopHostReplacedApplied(),
          ),
      ) { name, target, expected ->
          shouldReturnTest(expected, options = TestOptions(name)) {
              reducer.pop(target, makePopPickedResult())
          }
      }
  ```
- [x] 3. Запустить `./gradlew :strata-navigation:desktopTest --tests '*PopReducerSpec*'` — падает на проверке: `expected:<Applied(state=NavigationState(root=[…home…], hostResult=Picked(id=7)), warnings=[])> but was:<Applied(state=NavigationState(root=[…home…], hostResult=null), warnings=[Результат экрана, открытого OnTop: открывшего нет в дереве — результат не доставлен])>`
- [x] 4. Минимальный код в `PopReducer.kt`.
  Константа к остальным:
  ```kotlin
  private const val HOST_RESULT_REPLACED =
      "Новый результат заменил незабранный: Router Activity или окна не получил прошлый"
  ```
  Комментарий класса:
  ```kotlin
  // Команды, которые снимают записи; результат получает открывший (OnTop), хост (экран открыт Push держателя) или
  // запись, ставшая верхней, — он переживает убийство процесса вместе с деревом.
  ```
  Конец `dropAbove` — вместо `return deliverResult(…)`:
  ```kotlin
          val receiverId = entries[keptCount].openerId ?: entries[keptCount - 1].id
          return deliverTo(
              target.withEntries(entries.take(keptCount)),
              receiverId,
              result,
          )
      }

      private fun deliverTo(
          state: NavigationState,
          receiverId: String,
          result: NavigationResult,
      ): Reduction {
          return if (receiverId == HOST_OPENER_ID) {
              deliverHostResult(state, result)
          } else {
              deliverResult(
                  state,
                  receiverId,
                  result,
              )
          }
      }

      private fun deliverHostResult(state: NavigationState, result: NavigationResult): Reduction {
          val warnings = if (state.hostResult != null) listOf(HOST_RESULT_REPLACED) else emptyList()
          return Reduction.Applied(state = state.copy(hostResult = result), warnings = warnings)
      }
  ```
- [x] 5. Запустить `./gradlew :strata-navigation:desktopTest --tests '*PopReducerSpec*'` — `BUILD SUCCESSFUL`
- [x] 6. Запустить `./gradlew :strata-navigation:check` — `BUILD SUCCESSFUL`
- [x] 7. Коммит — тест и код вместе

### Задача 4: Push держателя открывает новую запись от имени хоста
- Изменить: `strata-navigation/src/commonMain/kotlin/io/github/nakulov/strata/navigation/command/CommandReducer.kt:67` — `reduceFromHost`, `reduceStack`, `push`, `reusesEntry`
- Изменить: `strata-navigation/src/commonMain/kotlin/io/github/nakulov/strata/navigation/holder/NavigationHolder.kt:70` — `execute`
- Изменить: `strata-navigation/src/commonMain/kotlin/io/github/nakulov/strata/navigation/tree/StackEntry.kt:16` — KDoc `openerId`
- Изменить: `strata-navigation/src/commonTest/kotlin/io/github/nakulov/strata/navigation/command/CommandReducerSpec.kt`
- Изменить: `strata-navigation/src/commonTest/kotlin/io/github/nakulov/strata/navigation/holder/NavigationHolderSpec.kt:45,57`, `NavigationHolderSpecData.kt`

Новый код (`reduceFromHost` нет — тест не компилируется).

- [x] 1. Тест.
  `CommandReducerSpec.kt` — после случая `"SelectTab"` (импорт `io.github.nakulov.strata.navigation.command.IfExists` не нужен — тот же пакет):
  ```kotlin
      shouldReturnTest(expected = makeFirstApplied(), options = TestOptions(name = "Push держателя — открывший хост")) {
          val command = NavigationCommand.Push(route = TestRoute.Picker)
          every {
              pushReducer.pushAbove(
                  target = makeCommandRootTarget(),
                  command = command,
                  boundaryIndex = PopReducer.NOT_FOUND,
                  openerId = PopReducer.HOST_OPENER_ID,
              )
          } returns makeFirstApplied()
          reducer.reduceFromHost(state, command)
      }
      shouldReturnTest(
          expected = makeFirstApplied(),
          options = TestOptions(name = "Push держателя внутри Sequence — открывший хост"),
      ) {
          val command = NavigationCommand.Push(route = TestRoute.Picker)
          every {
              pushReducer.pushAbove(
                  target = makeCommandRootTarget(),
                  command = command,
                  boundaryIndex = PopReducer.NOT_FOUND,
                  openerId = PopReducer.HOST_OPENER_ID,
              )
          } returns makeFirstApplied()
          reducer.reduceFromHost(state, NavigationCommand.Sequence(commands = listOf(command)))
      }
      shouldReturnTest(
          expected = makeFirstApplied(),
          options = TestOptions(name = "Push держателя на открытый экран — открывший прежний"),
      ) {
          // Home уже в корне: PopTo вернётся к нему, его результат по-прежнему ждёт тот, кто его открыл.
          val command = NavigationCommand.Push(route = TestRoute.Home, ifExists = IfExists.PopTo)
          every { pushReducer.push(makeCommandRootTarget(), command) } returns makeFirstApplied()
          reducer.reduceFromHost(state, command)
      }
      shouldReturnTest(expected = makeFirstApplied(), options = TestOptions(name = "Pop держателя — корневой стек")) {
          every { popReducer.pop(makeCommandRootTarget(), result = null) } returns makeFirstApplied()
          reducer.reduceFromHost(state, pop)
      }
  ```
  `NavigationHolderSpec.kt` — строки 45 и 57 (KT-FMT-12: в одну строку не помещаются):
  ```kotlin
          every {
              commandReducer.reduceFromHost(makeHolderStartState(), makeHolderCommand())
          } returns makeHolderApplied()
  ```
  ```kotlin
          every {
              commandReducer.reduceFromHost(makeHolderStartState(), makeHolderCommand())
          } returns makeHolderRejected()
  ```
  `NavigationHolderSpecData.kt` — удалить `makeHolderRootTarget()` и ставшие лишними импорты `StackAddress`, `StackTarget`.
- [x] 2. Минимальный код в `CommandReducer.kt` — вместо `reduceAt` и `reduceSequence`:
  ```kotlin
      // Команда держателя: новый экран, открытый ею, отдаёт результат хосту — Router Activity или окна.
      fun reduceFromHost(state: NavigationState, command: NavigationCommand.StackCommand): Reduction {
          return reduceStack(
              StackTarget(state = state, address = StackAddress.Root),
              command,
              isFromHost = true,
          )
      }

      fun reduceAt(target: StackTarget, command: NavigationCommand.StackCommand): Reduction {
          return reduceStack(
              target,
              command,
              isFromHost = false,
          )
      }

      // isFromHost — команда держателя: открытые ею новые экраны отдают результат хосту, а не записи под ними.
      private fun reduceStack(
          target: StackTarget,
          command: NavigationCommand.StackCommand,
          isFromHost: Boolean,
      ): Reduction {
          return when (command) {
              is NavigationCommand.Push -> push(
                  target,
                  command,
                  isFromHost,
              )

              is NavigationCommand.Replace -> pushReducer.replace(target, command)

              is NavigationCommand.NewStack -> pushReducer.newStack(target, command)

              is NavigationCommand.Pop -> popReducer.pop(target, command.result)

              is NavigationCommand.PopTo -> popReducer.popTo(target, command)

              is NavigationCommand.SelectTab -> tabReducer.selectTab(target, command.tab)

              is NavigationCommand.Sequence -> reduceSequence(
                  target,
                  command,
                  isFromHost,
              )

              is NavigationCommand.OnParent -> reduceStack(
                  findParent(target),
                  command.command,
                  isFromHost,
              )

              is NavigationCommand.OnRoot -> reduceStack(
                  target.copy(address = StackAddress.Root),
                  command.command,
                  isFromHost,
              )

              is NavigationCommand.OnChild -> reduceStack(
                  findChild(target),
                  command.command,
                  isFromHost,
              )
          }
      }

      // Ссылку на хоста получает только новая запись: pushAbove без границы кладёт так же, как push. Запись, которую
      // PopTo или MoveToTop нашли в стеке, сохраняет своего открывшего — её результат ждёт экран, который её открыл.
      private fun push(
          target: StackTarget,
          command: NavigationCommand.Push,
          isFromHost: Boolean,
      ): Reduction {
          if (!isFromHost || reusesEntry(target, command)) return pushReducer.push(target, command)
          return pushReducer.pushAbove(
              target = target,
              command = command,
              boundaryIndex = PopReducer.NOT_FOUND,
              openerId = PopReducer.HOST_OPENER_ID,
          )
      }

      private fun reusesEntry(target: StackTarget, command: NavigationCommand.Push): Boolean {
          if (command.ifExists == IfExists.Add) return false
          return target.entries.any { entry -> entry.route == command.route }
      }

      private fun reduceSequence(
          target: StackTarget,
          sequence: NavigationCommand.Sequence,
          isFromHost: Boolean,
      ): Reduction {
          val initial: Reduction = Reduction.Applied(state = target.state)
          val commands = sequence.commands
          return commands.fold(initial) { reduction, step ->
              when (reduction) {
                  is Reduction.Applied -> reduction.then(
                      reduceStack(
                          target.copy(state = reduction.state),
                          step,
                          isFromHost,
                      ),
                  )

                  is Reduction.Rejected -> reduction
              }
          }
      }
  ```
  `NavigationHolder.kt` — `execute` и его KDoc:
  ```kotlin
      /**
       * Выполняет команду приложения в корневом стеке: открыть экран по ссылке или уведомлению, сбросить стек после
       * выхода из аккаунта.
       *
       * ### Как работает
       * Результат нового экрана, открытого командой `Push`, получает не экран под ним, а Router Activity или окна.
       *
       * @param command команда; [NavigationCommand.OnSelf] и [NavigationCommand.OnTop] не подходят, им нужен
       * экран-источник
       * @return выполнена ли команда
       * @throws IllegalStateException если команде не подходит стек: например, `SelectTab`, когда на вершине не контейнер
       * @throws IllegalArgumentException если `NewStack` пуст или вкладки нет в контейнере
       */
      public fun execute(command: NavigationCommand.StackCommand): CommandResult {
          return update { current -> commandReducer.reduceFromHost(current, command) }
      }
  ```
  Импорты `StackAddress`, `StackTarget` в `NavigationHolder.kt` убрать, если больше не используются.
  `StackEntry.kt` — KDoc `openerId`:
  ```kotlin
   * @property openerId id записи, которая открыла эту командой `OnTop` и получит её результат. `strata.host` — экран
   * открыт командой `Push` держателя, результат получит Router Activity или окна. `null` — экран открыт обычной
   * командой экрана
  ```
- [x] 3. Запустить `./gradlew :strata-navigation:desktopTest --tests '*CommandReducerSpec*' --tests '*NavigationHolderSpec*'` — `BUILD SUCCESSFUL`
- [x] 4. Запустить `./gradlew :strata-navigation:check` — `BUILD SUCCESSFUL` (публичный API не меняется — дампы те же)
- [x] 5. Коммит — тест и код вместе

### Задача 5: держатель отдаёт результат хоста
- Изменить: `strata-navigation/src/commonMain/kotlin/io/github/nakulov/strata/navigation/holder/NavigationHolder.kt` — `createHostResultReceiver`, `takeHostResult`
- Изменить: `strata-navigation/src/commonTest/kotlin/io/github/nakulov/strata/navigation/holder/NavigationHolderSpec.kt`, `NavigationHolderSpecData.kt`
- Изменить (порождённые): `strata-navigation/api/android/strata-navigation.api`, `strata-navigation/api/desktop/strata-navigation.api`

Новый код. Один given на оба свойства приёмника: класс спеки около 190 строк, лимит KT-CLASS-10 — 250, задачи 5 и 9 вместе добавляют около 45.

- [x] 1. Тест.
  `NavigationHolderSpecData.kt` — в конец:
  ```kotlin
  fun makeHolderHostResultState(): NavigationState {
      return NavigationState(
          root = listOf(StackEntry(id = HOLDER_HOME_ID, route = TestRoute.Home)),
          hostResult = makeHolderPickedResult(),
      )
  }
  ```
  `NavigationHolderSpec.kt` — перед `shouldReturnTest(expected = HOLDER_ENCODED)`:
  ```kotlin
      given(name = "результат хоста забирают дважды") {
          val hostHolder = NavigationHolder(
              screens = screens,
              initialState = makeHolderHostResultState(),
              commandReducer = commandReducer,
              backReducer = backReducer,
              codec = codec,
              logger = logger,
          )
          val receiver = hostHolder.createHostResultReceiver()
          `when` {
              val isPendingBefore = receiver.hasPendingResult
                  .first()
              val first = receiver.takeResult()
              val second = receiver.takeResult()
              val isPendingAfter = receiver.hasPendingResult
                  .first()
              then {
                  isPendingBefore shouldBe true
                  first shouldBe makeHolderPickedResult()
                  second shouldBe null
                  isPendingAfter shouldBe false
              }
          }
      }
  ```
- [x] 2. Минимальный код в `NavigationHolder.kt`.
  KDoc `execute`, раздел «Как работает»:
  ```kotlin
       * Результат нового экрана, открытого командой `Push`, получает не экран под ним, а Router Activity или окна. Его
       * отдаёт [createHostResultReceiver].
  ```
  После `back()`:
  ```kotlin
      /**
       * Создаёт приёмник результата экранов, открытых командой `Push` в [execute].
       *
       * ### Когда
       * Activity или окно передают результат своему Router. `StrataActivity` из `strata-screen` делает это сама.
       *
       * @return приёмник; незабранный результат в нём переживает поворот и убийство процесса
       */
      public fun createHostResultReceiver(): NavigationResultReceiver {
          return object : NavigationResultReceiver {

              override val hasPendingResult: Flow<Boolean> = state.map { current -> current.hostResult != null }
                  .distinctUntilChanged()

              override fun takeResult(): NavigationResult? {
                  return this@NavigationHolder.takeHostResult()
              }
          }
      }
  ```
  После `takeResult(entryId)`:
  ```kotlin
      private fun takeHostResult(): NavigationResult? {
          var result: NavigationResult? = null
          mutableState.update { current ->
              val taken = current.hostResult
              result = taken
              if (taken == null) current else current.copy(hostResult = null)
          }
          return result
      }
  ```
- [x] 3. Запустить `./gradlew :strata-navigation:updateKotlinAbi` — `BUILD SUCCESSFUL`, в дампах новый `createHostResultReceiver`
- [x] 4. Запустить `./gradlew :strata-navigation:desktopTest --tests '*NavigationHolderSpec*'` — `BUILD SUCCESSFUL`
- [x] 5. Запустить `./gradlew :strata-navigation:check` — `BUILD SUCCESSFUL`
- [x] 6. Коммит — тест, код и дампы вместе

### Приёмка
- [x] Запустить `./gradlew :strata-navigation:check :strata-screen:check` — `BUILD SUCCESSFUL`
- [x] Что даёт этот PR — проверено: результат нового экрана, открытого `holder.execute(Push)` (и внутри `Sequence`), лежит в `hostResult`, приёмник хоста отдаёт его один раз; результат экрана, открытого навигатором экрана, — экрану под ним
- [x] Крайние случаи обработаны: новый результат хоста поверх незабранного — предупреждение; `Push(PopTo | MoveToTop)` держателя на открытый экран не меняет его открывшего; `hostResult` переживает кодек

## PR 2: Router Activity получает результат хоста
**Объём:** `strata-screen` — эффект, его спека, `StrataActivity`, KDoc `Router`, исключение Kover, README; `strata-navigation/README.md`; ≈ 7 файлов

### Задача 6: результат хоста забирается, пока Activity видна
- Создать: `strata-screen/src/commonMain/kotlin/io/github/nakulov/strata/screen/host/HostResultEffect.kt`
- Создать: `strata-screen/src/desktopTest/kotlin/io/github/nakulov/strata/screen/host/HostResultEffectSpec.kt`

Новый код.

- [x] 1. Тест `HostResultEffectSpec.kt`:
  ```kotlin
  package io.github.nakulov.strata.screen.host

  import androidx.compose.runtime.CompositionLocalProvider
  import androidx.compose.ui.test.ExperimentalTestApi
  import androidx.compose.ui.test.runComposeUiTest
  import androidx.lifecycle.Lifecycle
  import androidx.lifecycle.LifecycleOwner
  import androidx.lifecycle.LifecycleRegistry
  import androidx.lifecycle.compose.LocalLifecycleOwner
  import io.github.nakulov.kotestkit.then
  import io.github.nakulov.kotestkit.`when`
  import io.github.nakulov.strata.navigation.NavigationResult
  import io.github.nakulov.strata.navigation.holder.NavigationResultReceiver
  import io.kotest.core.spec.IsolationMode
  import io.kotest.core.spec.style.BehaviorSpec
  import io.mockk.confirmVerified
  import io.mockk.every
  import io.mockk.excludeRecords
  import io.mockk.mockk
  import io.mockk.verify
  import io.mockk.verifySequence
  import kotlinx.coroutines.flow.flowOf

  @OptIn(ExperimentalTestApi::class)
  class HostResultEffectSpec : BehaviorSpec({
      isolationMode = IsolationMode.InstancePerRoot

      val result = mockk<NavigationResult>()
      val receiver = mockk<NavigationResultReceiver> {
          every { hasPendingResult } returns flowOf(value = true)
          every { takeResult() } returns result
      }
      val resultConsumer = mockk<(NavigationResult) -> Unit>(relaxed = true)
      // Потребитель — значение rememberUpdatedState: Compose сравнивает его equals, это не вызов потребителя.
      excludeRecords { resultConsumer.equals(any()) }
      val hostOwner = mockk<LifecycleOwner>()
      val hostLifecycle = LifecycleRegistry.createUnsafe(hostOwner)

      given(name = "Activity видна, результат ждёт") {
          every { hostOwner.lifecycle } returns hostLifecycle
          hostLifecycle.currentState = Lifecycle.State.STARTED
          `when` {
              runComposeUiTest {
                  setContent {
                      CompositionLocalProvider(LocalLifecycleOwner provides hostOwner) {
                          HostResultEffect(receiver = receiver, resultConsumer = resultConsumer)
                      }
                  }
                  waitForIdle()
              }
              then {
                  verifySequence { resultConsumer(result) }
              }
          }
      }
      given(name = "Activity в фоне, результат ждёт") {
          every { hostOwner.lifecycle } returns hostLifecycle
          hostLifecycle.currentState = Lifecycle.State.CREATED
          `when` {
              runComposeUiTest {
                  setContent {
                      CompositionLocalProvider(LocalLifecycleOwner provides hostOwner) {
                          HostResultEffect(receiver = receiver, resultConsumer = resultConsumer)
                      }
                  }
                  waitForIdle()
              }
              then {
                  // Результат остаётся в дереве: его заберёт возврат Activity.
                  verify(exactly = 0) { receiver.takeResult() }
                  confirmVerified(resultConsumer)
              }
          }
      }
  })
  ```
- [x] 2. Минимальный код `HostResultEffect.kt`:
  ```kotlin
  package io.github.nakulov.strata.screen.host

  import androidx.compose.runtime.Composable
  import androidx.compose.runtime.getValue
  import androidx.lifecycle.Lifecycle
  import androidx.lifecycle.compose.LocalLifecycleOwner
  import androidx.lifecycle.compose.currentStateAsState
  import io.github.nakulov.strata.navigation.NavigationResult
  import io.github.nakulov.strata.navigation.holder.NavigationResultReceiver

  // Результат экрана, открытого Push держателя, получает Router Activity или окна, пока они видны: lifecycle не ниже
  // STARTED. В фоне результат ждёт в дереве, как у скрытого экрана.
  @Composable
  internal fun HostResultEffect(receiver: NavigationResultReceiver, resultConsumer: (NavigationResult) -> Unit) {
      val lifecycleState by LocalLifecycleOwner.current
          .lifecycle
          .currentStateAsState()
      ResultEffect(
          isVisible = lifecycleState.isAtLeast(Lifecycle.State.STARTED),
          receiver = receiver,
          resultConsumer = resultConsumer,
      )
  }
  ```
- [x] 3. Запустить `./gradlew :strata-screen:desktopTest --tests '*HostResultEffectSpec*'` — `BUILD SUCCESSFUL`
- [x] 4. Запустить `./gradlew :strata-screen:check` — `BUILD SUCCESSFUL`
- [x] 5. Коммит — тест и код вместе

### Задача 7: StrataActivity передаёт результат хоста в Router
- Изменить: `strata-screen/src/androidMain/kotlin/io/github/nakulov/strata/screen/host/StrataActivity.kt:142,198` — `onCreate`, `showContent`, KDoc
- Изменить: `strata-screen/build.gradle.kts:56` — причина исключения `StrataActivity`
- Изменить: `strata-screen/src/commonMain/kotlin/io/github/nakulov/strata/screen/news/Router.kt:46` — KDoc `onResult`
- Изменить: `strata-navigation/README.md:233` — раздел «Результат»
- Изменить: `strata-screen/README.md:308`

Тест: не применим — `StrataActivity` создаёт система, без Robolectric её `onCreate` и `setContent` на хосте не вызвать, класс исключён из Kover (`strata-screen/build.gradle.kts:56`); приём результата проверяет `HostResultEffectSpec` (задача 6), путь целиком — ручная проверка после PR 5.

- [x] 1. `StrataActivity.kt` — в `onCreate` вызов `showContent(view)` в `createdAction` заменить:
  ```kotlin
              createdAction = {
                  showContent(
                      view,
                      holder.createHostResultReceiver(),
                      router,
                  )
                  onActivityCreated(savedInstanceState)
              },
  ```
  `showContent`:
  ```kotlin
      @OptIn(StrataScreenHostApi::class)
      private fun showContent(
          view: StrataView<STATE, EVENT, ACTIONS>,
          hostReceiver: NavigationResultReceiver,
          router: ROUTER,
      ) {
          setContent {
              CompositionLocalProvider(LocalStrataScreenLogger provides screenLogger) {
                  HostResultEffect(receiver = hostReceiver) { result -> router.onResult(result, viewModel.actions) }
                  view.Render(
                      viewState = viewModel.viewState,
                      events = viewModel.events,
                      actions = viewModel.actions,
                  )
              }
          }
      }
  ```
  импорт: `import io.github.nakulov.strata.navigation.holder.NavigationResultReceiver`.
  KDoc класса, «### Как работает», после «Router отправляет команды в корневой стек.»:
  ```kotlin
   * Результат экрана, открытого командой `Push`, приходит в `onResult` Router Activity, пока Activity видна.
  ```
  KDoc `actions`:
  ```kotlin
      /**
       * Действия Activity для кода вне View. Доступны после `onCreate`.
       */
  ```
- [x] 2. `strata-screen/build.gradle.kts` — комментарий над исключением `StrataActivity`:
  ```kotlin
                  // Точка входа Android: Activity создаёт система, onCreate и setContent в host-тестах без Robolectric
                  // не вызвать. Порядок связки и видимость проверяет ActivityConnectionSpec, закрытие — ActivityCloserSpec,
                  // приём результата хоста — HostResultEffectSpec.
  ```
- [x] 3. `Router.kt` — KDoc `onResult`:
  ```kotlin
      /**
       * Получает результат закрытого экрана. Router экрана получает его, когда экран виден. Router Activity получает
       * результат экранов, открытых её командой `Push`, когда видна Activity. Вызывается один раз на результат.
       * Реализация по умолчанию пишет предупреждение в лог: результат никто не обработал.
       *
       * @param result результат из команды `Pop(result = …)`
       * @param actions действия экрана или Activity, в которые результат передают дальше
       */
  ```
- [x] 4. `strata-navigation/README.md` — в конец раздела «## Результат» абзац:
  ```markdown
  Экран, открытый командой `Push` держателя (`holder.execute`, в том числе внутри `Sequence`), отдаёт результат не
  экрану под ним, а хосту — Activity или окну: `holder.createHostResultReceiver()`. `StrataActivity` передаёт его в
  `onResult` своего Router сама. Незабранный результат хоста тоже переживает убийство процесса. Экран, который `Push`
  с `PopTo` или `MoveToTop` нашёл в стеке, отдаёт результат прежнему получателю.
  ```
- [x] 5. `strata-screen/README.md:308` — пункт про Router Activity:
  ```markdown
  - Router Activity командует корнем держателя: `holder.execute(NavigationCommand.NewStack(…))`. Записи у Activity
    нет — `OnSelf` не компилируется. Результат экрана, открытого `Push` так, приходит в `onResult` Router Activity,
    пока Activity видна.
  ```
- [x] 6. Запустить `./gradlew :strata-screen:check` — `BUILD SUCCESSFUL`
- [x] 7. Коммит

### Приёмка
- [x] Запустить `./gradlew :strata-navigation:check :strata-screen:check` — `BUILD SUCCESSFUL`
- [x] Что даёт этот PR — проверено: `StrataActivity` подключает приём результата хоста к `onResult` своего Router
- [x] Крайние случаи обработаны: Activity в фоне — результат ждёт в дереве
- [x] Документация: `strata-navigation/README.md` («Результат»), `strata-screen/README.md` (Router Activity)

## PR 3: запись закрывается с результатом не только с вершины
**Объём:** `strata-navigation` — `PopReducer`, `CommandReducer`, `NavigationHolder`, закрытие в композиции и их спеки; ≈ 12 файлов

### Задача 8: снятие одной записи из середины стека
- Изменить: `strata-navigation/src/commonMain/kotlin/io/github/nakulov/strata/navigation/command/PopReducer.kt` — `dropEntry`
- Изменить: `strata-navigation/src/commonTest/kotlin/io/github/nakulov/strata/navigation/command/PopReducerSpec.kt`, `PopReducerSpecData.kt`

Новый код.

- [x] 1. Тест.
  `PopReducerSpecData.kt` — константа к остальным и функция в конец:
  ```kotlin
  const val POP_CLOSED_INDEX = 1
  ```
  ```kotlin
  // Над выбором открыт ещё один экран (ссылка из onNewIntent): закрытие выбора его не снимает.
  fun makePopHomePickerItemStack(): List<StackEntry> {
      return listOf(
          makePopHomeEntry(),
          makePopPickerEntry(),
          makePopItemEntry(),
      )
  }
  ```
  `PopReducerSpec.kt` — в конец спеки:
  ```kotlin
      withGivens(
          nameFn = { case -> "закрытие записи: ${case.arg1}" },
          case(arg1 = makePopHomePickerItemStack(), arg2 = makeApplied(makePopHomeWithResultItemStack())),
          case(arg1 = makePopHostPickerStack(), arg2 = makePopHostDeliveredApplied()),
      ) { entries, expected ->
          shouldReturnTest(expected) {
              reducer.dropEntry(
                  target = makeRootTarget(entries),
                  index = POP_CLOSED_INDEX,
                  result = makePopPickedResult(),
              )
          }
      }
  ```
- [x] 2. Минимальный код в `PopReducer.kt` — после `popTo`:
  ```kotlin
      // Снимает одну запись, где бы она ни была в стеке: экраны над ней остаются. Получатель — как у Pop: открывший,
      // хост или запись под ней. Индекс 0 сюда не приходит: его отклоняет CommandReducer.closeEntry.
      fun dropEntry(
          target: StackTarget,
          index: Int,
          result: NavigationResult,
      ): Reduction {
          val entries = target.entries
          val entry = entries[index]
          screens.requireDeclaredResult(entry.route, result)
          val receiverId = entry.openerId ?: entries[index - 1].id
          val keptEntries = entries.filterIndexed { position, _ -> position != index }
          return deliverTo(
              target.withEntries(keptEntries),
              receiverId,
              result,
          )
      }
  ```
- [x] 3. Запустить `./gradlew :strata-navigation:desktopTest --tests '*PopReducerSpec*'` — `BUILD SUCCESSFUL`
- [x] 4. Запустить `./gradlew :strata-navigation:check` — `BUILD SUCCESSFUL`
- [x] 5. Коммит — тест и код вместе

### Задача 9: закрытие записи по id
- Изменить: `strata-navigation/src/commonMain/kotlin/io/github/nakulov/strata/navigation/command/CommandReducer.kt` — `closeEntry`
- Изменить: `strata-navigation/src/commonMain/kotlin/io/github/nakulov/strata/navigation/holder/NavigationHolder.kt` — `createEntryCloseConsumer`
- Изменить: `strata-navigation/src/commonTest/kotlin/io/github/nakulov/strata/navigation/command/CommandReducerSpec.kt`, `CommandReducerSpecData.kt`
- Изменить: `strata-navigation/src/commonTest/kotlin/io/github/nakulov/strata/navigation/holder/NavigationHolderSpec.kt`

Новый код.

- [x] 1. Тест.
  `CommandReducerSpecData.kt` — константы к остальным и функция в конец (импорт `io.github.nakulov.strata.navigation.TestResult`):
  ```kotlin
  const val CLOSED_ENTRY_GONE_MESSAGE = "Запись чужой Activity уже снята: результат не доставлен"
  const val CLOSED_ENTRY_FIRST_MESSAGE = "Запись чужой Activity — первая в стеке: снять её нельзя, результат не доставлен"
  const val CLOSED_ITEM_INDEX = 1
  ```
  ```kotlin
  fun makeCommandPickedResult(): TestResult {
      return TestResult.Picked(id = ITEM_KEY)
  }
  ```
  `CommandReducerSpec.kt` — в конец спеки (`state` — `makeCommandTreeState()` спеки, `ITEM_ID` в ней — второй во вкладке ленты; импорты `io.github.nakulov.strata.navigation.ITEM_ID`, `io.github.nakulov.strata.navigation.HOME_ID`, если их ещё нет):
  ```kotlin
      shouldReturnTest(expected = makeFirstApplied(), options = TestOptions(name = "закрытие записи во вкладке")) {
          every {
              popReducer.dropEntry(
                  target = makeCommandFeedTarget(),
                  index = CLOSED_ITEM_INDEX,
                  result = makeCommandPickedResult(),
              )
          } returns makeFirstApplied()
          reducer.closeEntry(
              state,
              ITEM_ID,
              makeCommandPickedResult(),
          )
      }
      withGivens(
          nameFn = { case -> "закрытие записи: ${case.arg1}" },
          case(arg1 = COMMAND_MISSING_ID, arg2 = makeRejected(CLOSED_ENTRY_GONE_MESSAGE)),
          case(arg1 = HOME_ID, arg2 = makeRejected(CLOSED_ENTRY_FIRST_MESSAGE)),
      ) { entryId, expected ->
          shouldReturnTest(expected) {
              reducer.closeEntry(
                  state,
                  entryId,
                  makeCommandPickedResult(),
              )
          }
      }
  ```
  `NavigationHolderSpec.kt` — перед `shouldReturnTest(expected = HOLDER_ENCODED)`:
  ```kotlin
      given(name = "запись закрыта с результатом") {
          every {
              commandReducer.closeEntry(
                  makeHolderStartState(),
                  HOLDER_TOP_ID,
                  makeHolderPickedResult(),
              )
          } returns makeHolderApplied()
          `when` {
              holder.createEntryCloseConsumer(HOLDER_TOP_ID)
                  .invoke(makeHolderPickedResult())
              then {
                  holder.state
                      .value shouldBe makeHolderNextState()
                  verifySequence { logger.warn(HOLDER_WARNING) }
              }
          }
      }
  ```
- [x] 2. Минимальный код.
  `CommandReducer.kt` — константы к остальным и функция после `reduceFrom` (импорт `io.github.nakulov.strata.navigation.NavigationResult`):
  ```kotlin
  private const val CLOSED_ENTRY_GONE = "Запись чужой Activity уже снята: результат не доставлен"
  private const val CLOSED_ENTRY_FIRST =
      "Запись чужой Activity — первая в стеке: снять её нельзя, результат не доставлен"
  ```
  ```kotlin
      // Ответ чужой Activity закрывает только её запись: экраны, открытые над ней (ссылка из onNewIntent), остаются.
      // Запись уже снята (PopTo, «назад») — ответ опоздал.
      fun closeEntry(
          state: NavigationState,
          entryId: String,
          result: NavigationResult,
      ): Reduction {
          val location = state.findLocation(entryId) ?: return Reduction.Rejected(warning = CLOSED_ENTRY_GONE)
          val target = StackTarget(state = state, address = location.address)
          val index = target.entries.indexOfFirst { entry -> entry.id == entryId }
          if (index == 0) return Reduction.Rejected(warning = CLOSED_ENTRY_FIRST)
          return popReducer.dropEntry(
              target = target,
              index = index,
              result = result,
          )
      }
  ```
  `NavigationHolder.kt` — после `createResultReceiver`:
  ```kotlin
      // Закрывает запись с результатом, где бы она ни была в стеке: так отвечает чужая Activity. Отказ пишется в лог,
      // как у команды.
      internal fun createEntryCloseConsumer(entryId: String): (NavigationResult) -> Unit {
          return { result ->
              update { current ->
                  commandReducer.closeEntry(
                      current,
                      entryId,
                      result,
                  )
              }
          }
      }
  ```
- [x] 3. Запустить `./gradlew :strata-navigation:desktopTest --tests '*CommandReducerSpec*' --tests '*NavigationHolderSpec*'` — `BUILD SUCCESSFUL`
- [x] 4. Запустить `./gradlew :strata-navigation:check` — `BUILD SUCCESSFUL`
- [x] 5. Коммит — тест и код вместе

### Задача 10: запись закрывает себя из композиции
- Создать: `strata-navigation/src/commonMain/kotlin/io/github/nakulov/strata/navigation/screen/LocalEntryCloseConsumer.kt`
- Изменить: `strata-navigation/src/commonMain/kotlin/io/github/nakulov/strata/navigation/host/HostEntryFactory.kt:44`
- Создать: `strata-navigation/src/desktopTest/kotlin/io/github/nakulov/strata/navigation/screen/LocalEntryCloseConsumerSpec.kt`, `LocalEntryCloseConsumerSpecData.kt`

Новый код (`LocalEntryCloseConsumer` нет — тест не компилируется).

- [x] 1. Тест.
  `LocalEntryCloseConsumerSpecData.kt`:
  ```kotlin
  package io.github.nakulov.strata.navigation.screen

  import androidx.compose.foundation.clickable
  import androidx.compose.foundation.text.BasicText
  import androidx.compose.ui.Modifier
  import io.github.nakulov.strata.navigation.ITEM_KEY
  import io.github.nakulov.strata.navigation.TestResult
  import io.github.nakulov.strata.navigation.TestRoute
  import io.github.nakulov.strata.navigation.tree.NavigationState
  import io.github.nakulov.strata.navigation.tree.StackEntry

  const val CLOSE_HOME_TEXT = "Главный"
  const val CLOSE_PICKER_TEXT = "Ответить"
  const val NO_CLOSE_CONSUMER_MESSAGE =
      "Нет LocalEntryCloseConsumer: закрытие записи даёт StrataNavHost — экран вызван вне хоста"

  // Выбор — диалог: касание закрывает его запись ответом, как это делает чужая Activity.
  fun makeCloseScreens(): Screens {
      return Screens(
          setOf(
              screen<TestRoute.Home> { _ -> BasicText(text = CLOSE_HOME_TEXT) },
              screen<TestRoute.Picker, TestResult>(presentation = DialogPresentation()) { _ ->
                  val closeConsumer = LocalEntryCloseConsumer.current
                  BasicText(
                      text = CLOSE_PICKER_TEXT,
                      modifier = Modifier.clickable { closeConsumer(makeClosePickedResult()) },
                  )
              },
          ),
      )
  }

  fun makeClosePickedResult(): TestResult {
      return TestResult.Picked(id = ITEM_KEY)
  }

  // Выбор открыт командой держателя: ответ снял его запись и ждёт хоста.
  fun makeCloseAnsweredState(homeEntryId: String): NavigationState {
      return NavigationState(
          root = listOf(StackEntry(id = homeEntryId, route = TestRoute.Home)),
          hostResult = makeClosePickedResult(),
      )
  }
  ```
  `LocalEntryCloseConsumerSpec.kt`:
  ```kotlin
  package io.github.nakulov.strata.navigation.screen

  import androidx.compose.ui.test.ExperimentalTestApi
  import androidx.compose.ui.test.onNodeWithText
  import androidx.compose.ui.test.performClick
  import androidx.compose.ui.test.runComposeUiTest
  import io.github.nakulov.kotestkit.shouldThrowWithMessageTest
  import io.github.nakulov.kotestkit.then
  import io.github.nakulov.kotestkit.`when`
  import io.github.nakulov.strata.navigation.StrataNavigationTestApi
  import io.github.nakulov.strata.navigation.TestRoute
  import io.github.nakulov.strata.navigation.command.NavigationCommand
  import io.github.nakulov.strata.navigation.holder.createDetachedNavigationHolder
  import io.github.nakulov.strata.navigation.host.StrataNavHost
  import io.github.nakulov.strata.navigation.log.StrataNavigationLogger
  import io.kotest.core.spec.IsolationMode
  import io.kotest.core.spec.style.BehaviorSpec
  import io.kotest.matchers.shouldBe
  import io.mockk.mockk

  @OptIn(ExperimentalTestApi::class, StrataNavigationTestApi::class)
  class LocalEntryCloseConsumerSpec : BehaviorSpec({
      isolationMode = IsolationMode.InstancePerRoot

      // Мок без заглушек: предупреждение держателя роняет тест.
      val logger = mockk<StrataNavigationLogger>()
      val holder = createDetachedNavigationHolder(
          makeCloseScreens(),
          TestRoute.Home,
          logger,
      )

      given(name = "запись закрыта ответом из своей композиции") {
          `when` {
              runComposeUiTest {
                  setContent { StrataNavHost(holder) }
                  runOnIdle { holder.execute(NavigationCommand.Push(route = TestRoute.Picker)) }
                  onNodeWithText(CLOSE_PICKER_TEXT).performClick()
                  waitForIdle()
              }
              then {
                  // id записи главного выдаёт держатель: проверяется, что выбор снят, а ответ ждёт хоста.
                  val state = holder.state
                      .value
                  state shouldBe makeCloseAnsweredState(
                      state.root
                          .first()
                          .id,
                  )
              }
          }
      }
      shouldThrowWithMessageTest<IllegalStateException>(message = NO_CLOSE_CONSUMER_MESSAGE) {
          runComposeUiTest {
              setContent { LocalEntryCloseConsumer.current }
          }
      }
  })
  ```
- [x] 2. Минимальный код.
  `LocalEntryCloseConsumer.kt` (пакет `screen`, как `LocalParentStoreOwner`: `host` зависит от `screen`, не наоборот):
  ```kotlin
  package io.github.nakulov.strata.navigation.screen

  import androidx.compose.runtime.ProvidableCompositionLocal
  import androidx.compose.runtime.staticCompositionLocalOf
  import io.github.nakulov.strata.navigation.NavigationResult

  private const val NO_CLOSE_CONSUMER =
      "Нет LocalEntryCloseConsumer: закрытие записи даёт StrataNavHost — экран вызван вне хоста"

  // Закрывает запись текущего экрана с результатом, где бы она ни была в стеке: так отвечает чужая Activity.
  internal val LocalEntryCloseConsumer: ProvidableCompositionLocal<(NavigationResult) -> Unit> =
      staticCompositionLocalOf { error(NO_CLOSE_CONSUMER) }
  ```
  `HostEntryFactory.kt` — после `val receiver = holder.createResultReceiver(entry.id)`:
  ```kotlin
          val closeConsumer = holder.createEntryCloseConsumer(entry.id)
  ```
  в `CompositionLocalProvider` после `LocalResultReceiver provides receiver,`:
  ```kotlin
                  LocalEntryCloseConsumer provides closeConsumer,
  ```
  импорт: `import io.github.nakulov.strata.navigation.screen.LocalEntryCloseConsumer`.
  `HostEntryFactorySpec.kt` (`commonTest`) — мок держателя отвечает и на новый вызов (импорт `io.github.nakulov.strata.navigation.NavigationResult`): значение — `val closeConsumer = mockk<(NavigationResult) -> Unit>()` выше мока держателя, заглушки — в блоке мока и в `withGivens`:
  ```kotlin
          every { createEntryCloseConsumer(ENTRY_FACTORY_ID) } returns closeConsumer
  ```
  ```kotlin
          every { holder.createEntryCloseConsumer(entry.id) } returns closeConsumer
  ```
- [x] 3. Запустить `./gradlew :strata-navigation:desktopTest --tests '*LocalEntryCloseConsumerSpec*' --tests '*StrataNavHostSpec*'` — `BUILD SUCCESSFUL`
- [x] 4. Запустить `./gradlew :strata-navigation:check` — `BUILD SUCCESSFUL`
- [x] 5. Коммит — тест и код вместе

### Приёмка
- [x] Запустить `./gradlew :strata-navigation:check` — `BUILD SUCCESSFUL`
- [x] Что даёт этот PR — проверено: запись снимается по id с результатом из своей композиции, экраны над ней остаются, результат — открывшему, хосту или записи под ней
- [x] Крайние случаи обработаны: записи нет — отказ с предупреждением; запись первая в стеке — отказ с предупреждением; вне хоста — ошибка с причиной

## PR 4: чужая Activity открывается маршрутом
**Объём:** `strata-navigation` — показ, правило `Replace`/`NewStack`, однократный запуск, построитель в androidMain, сборка, дамп ABI, README; ≈ 19 файлов

### Задача 11: запись чужой Activity показана поверх открывшего
- Создать: `strata-navigation/src/commonMain/kotlin/io/github/nakulov/strata/navigation/screen/OutsidePresentation.kt`
- Создать: `strata-navigation/src/commonMain/kotlin/io/github/nakulov/strata/navigation/host/OutsideScene.kt`
- Создать: `strata-navigation/src/commonMain/kotlin/io/github/nakulov/strata/navigation/host/OutsideSceneStrategy.kt`
- Изменить: `strata-navigation/src/commonMain/kotlin/io/github/nakulov/strata/navigation/host/CreateSceneStrategy.kt:9`
- Создать: `strata-navigation/src/desktopTest/kotlin/io/github/nakulov/strata/navigation/host/OutsideSceneStrategySpec.kt`, `OutsideSceneStrategySpecData.kt`

Новый код.

- [x] 1. Тест.
  `OutsideSceneStrategySpecData.kt`:
  ```kotlin
  package io.github.nakulov.strata.navigation.host

  import androidx.compose.foundation.text.BasicText
  import io.github.nakulov.strata.navigation.StrataNavigationTestApi
  import io.github.nakulov.strata.navigation.TestResult
  import io.github.nakulov.strata.navigation.TestRoute
  import io.github.nakulov.strata.navigation.holder.NavigationHolder
  import io.github.nakulov.strata.navigation.holder.createDetachedNavigationHolder
  import io.github.nakulov.strata.navigation.log.StrataNavigationLogger
  import io.github.nakulov.strata.navigation.screen.OutsidePresentation
  import io.github.nakulov.strata.navigation.screen.Screens
  import io.github.nakulov.strata.navigation.screen.screen

  const val OUTSIDE_HOME_TEXT = "Главный"
  const val OUTSIDE_TEXT = "Чужая Activity"

  // Picker в спеке — запись чужой Activity: метка показа та же, что у activity<R, O>.
  @OptIn(StrataNavigationTestApi::class)
  fun makeOutsideHolder(start: TestRoute, logger: StrataNavigationLogger): NavigationHolder {
      return createDetachedNavigationHolder(
          Screens(
              setOf(
                  screen<TestRoute.Home> { _ -> BasicText(text = OUTSIDE_HOME_TEXT) },
                  screen<TestRoute.Picker, TestResult>(presentation = OutsidePresentation()) { _ ->
                      BasicText(text = OUTSIDE_TEXT)
                  },
              ),
          ),
          start,
          logger,
      )
  }
  ```
  `OutsideSceneStrategySpec.kt`:
  ```kotlin
  package io.github.nakulov.strata.navigation.host

  import androidx.compose.ui.test.ExperimentalTestApi
  import androidx.compose.ui.test.onNodeWithText
  import androidx.compose.ui.test.runComposeUiTest
  import io.github.nakulov.kotestkit.then
  import io.github.nakulov.kotestkit.`when`
  import io.github.nakulov.strata.navigation.TestRoute
  import io.github.nakulov.strata.navigation.command.NavigationCommand
  import io.github.nakulov.strata.navigation.log.StrataNavigationLogger
  import io.kotest.core.spec.IsolationMode
  import io.kotest.core.spec.style.BehaviorSpec
  import io.mockk.mockk

  @OptIn(ExperimentalTestApi::class)
  class OutsideSceneStrategySpec : BehaviorSpec({
      isolationMode = IsolationMode.InstancePerRoot

      // Мок без заглушек: предупреждение держателя роняет тест.
      val logger = mockk<StrataNavigationLogger>()

      given(name = "запись чужой Activity над экраном") {
          val holder = makeOutsideHolder(TestRoute.Home, logger)
          `when` {
              runComposeUiTest {
                  setContent { StrataNavHost(holder) }
                  runOnIdle { holder.execute(NavigationCommand.Push(route = TestRoute.Picker)) }
                  waitForIdle()
                  then {
                      // Открывший остаётся на экране: на всё окно он ушёл бы после перехода.
                      onNodeWithText(OUTSIDE_HOME_TEXT).assertExists()
                      onNodeWithText(OUTSIDE_TEXT).assertExists()
                  }
              }
          }
      }
      given(name = "запись чужой Activity одна в стеке") {
          val holder = makeOutsideHolder(TestRoute.Picker, logger)
          `when` {
              runComposeUiTest {
                  setContent { StrataNavHost(holder) }
                  waitForIdle()
                  then {
                      onNodeWithText(OUTSIDE_TEXT).assertExists()
                  }
              }
          }
      }
  })
  ```
- [x] 2. Минимальный код.
  `OutsidePresentation.kt`:
  ```kotlin
  package io.github.nakulov.strata.navigation.screen

  import androidx.navigation3.runtime.NavMetadataKey
  import androidx.navigation3.runtime.metadata

  // Запись чужой Activity ничего не рисует, под ней остаётся виден открывший: пока Activity открывается и после её
  // ответа не мелькает пустой экран. Рисует её OutsideSceneStrategy хоста; по ней же PushReducer узнаёт такую запись.
  internal class OutsidePresentation : Presentation {

      // По ключу стратегия узнаёт запись чужой Activity.
      companion object Key : NavMetadataKey<OutsidePresentation>

      override val metadata: Map<String, Any>
          get() = metadata { put(Key, this@OutsidePresentation) }
  }
  ```
  `OutsideScene.kt`:
  ```kotlin
  package io.github.nakulov.strata.navigation.host

  import androidx.compose.runtime.Composable
  import androidx.navigation3.runtime.NavEntry
  import androidx.navigation3.scene.OverlayScene
  import io.github.nakulov.strata.navigation.Route

  // Запись чужой Activity поверх предыдущих: её содержимое только запускает Activity, предыдущие остаются видны.
  internal class OutsideScene(
      entry: NavEntry<Route>,
      override val previousEntries: List<NavEntry<Route>>,
  ) : OverlayScene<Route> {

      override val key: Any = entry.contentKey
      override val entries: List<NavEntry<Route>> = listOf(entry)
      override val overlaidEntries: List<NavEntry<Route>> = previousEntries
      override val content: @Composable () -> Unit = { entry.Content() }
  }
  ```
  `OutsideSceneStrategy.kt`:
  ```kotlin
  package io.github.nakulov.strata.navigation.host

  import androidx.navigation3.runtime.NavEntry
  import androidx.navigation3.runtime.get
  import androidx.navigation3.scene.Scene
  import androidx.navigation3.scene.SceneStrategy
  import androidx.navigation3.scene.SceneStrategyScope
  import io.github.nakulov.strata.navigation.Route
  import io.github.nakulov.strata.navigation.screen.OutsidePresentation

  // Верхнюю запись чужой Activity показывает поверх остальных. Под ней должен быть экран — этого требует OverlayScene:
  // единственная запись стека показывается на всё окно следующей стратегией.
  internal class OutsideSceneStrategy : SceneStrategy<Route> {

      override fun SceneStrategyScope<Route>.calculateScene(entries: List<NavEntry<Route>>): Scene<Route>? {
          val previousEntries = entries.dropLast(n = 1)
          if (previousEntries.isEmpty()) return null
          val entry = entries.last()
          return entry.metadata[OutsidePresentation.Key]?.let { _ -> OutsideScene(entry, previousEntries) }
      }
  }
  ```
  `CreateSceneStrategy.kt`:
  ```kotlin
  // Диалог и чужая Activity — первыми: их записи показываются поверх при любых своих стратегиях; остальное — стратегии
  // приложения по порядку, затем экран целиком (стратегия NavDisplay по умолчанию).
  internal fun createSceneStrategy(strategies: List<SceneStrategy<Route>>): SceneStrategy<Route> {
      val dialogStrategy: SceneStrategy<Route> = DialogSceneStrategy()
      val builtInStrategy = dialogStrategy then OutsideSceneStrategy()
      return strategies.fold(builtInStrategy) { combined, strategy -> combined then strategy }
  }
  ```
- [x] 3. Запустить `./gradlew :strata-navigation:desktopTest --tests '*OutsideSceneStrategySpec*' --tests '*StrataNavHostSpec*'` — `BUILD SUCCESSFUL`
- [x] 4. Запустить `./gradlew :strata-navigation:check` — `BUILD SUCCESSFUL`
- [x] 5. Коммит — тест и код вместе

### Задача 12: Replace и NewStack не кладут запись чужой Activity
- Изменить: `strata-navigation/src/commonMain/kotlin/io/github/nakulov/strata/navigation/command/PushReducer.kt:9`
- Изменить: `strata-navigation/src/commonMain/kotlin/io/github/nakulov/strata/navigation/holder/CreateNavigationHolder.kt:34`
- Изменить: `strata-navigation/src/commonTest/kotlin/io/github/nakulov/strata/navigation/command/PushReducerSpec.kt`, `PushReducerSpecData.kt`
- Изменить: `strata-navigation/src/commonMain/kotlin/io/github/nakulov/strata/navigation/command/NavigationCommand.kt:54,80` — KDoc `Replace`, `NewStack`
- Изменить: `strata-navigation/src/commonMain/kotlin/io/github/nakulov/strata/navigation/holder/NavigationHolder.kt:60` — `@throws` у `execute`

Новый код (конструктор `PushReducer(entryFactory, screens)` — тест не компилируется).

- [x] 1. Тест.
  `PushReducerSpecData.kt` — константы к остальным и функция в конец:
  ```kotlin
  const val OUTSIDE_REPLACED_MESSAGE =
      "Replace на чужую Activity: её запись кладёт только Push — над экраном, который ждёт ответ"
  const val OUTSIDE_NEW_STACK_MESSAGE =
      "NewStack с чужой Activity: её запись кладёт только Push — над экраном, который ждёт ответ"
  ```
  ```kotlin
  // Profile в спеке — чужая Activity.
  fun makePushOutsideNewStack(): NavigationCommand.NewStack {
      return NavigationCommand.NewStack(routes = listOf(TestRoute.Home, TestRoute.Profile))
  }
  ```
  `PushReducerSpec.kt` — моки и конструктор (импорты `io.github.nakulov.strata.navigation.screen.FullScreenPresentation`, `io.github.nakulov.strata.navigation.screen.OutsidePresentation`, `io.github.nakulov.strata.navigation.screen.ScreenFactory`, `io.github.nakulov.strata.navigation.screen.Screens`):
  ```kotlin
      val insideFactory = mockk<ScreenFactory<*>> {
          every { presentation } returns FullScreenPresentation
      }
      val outsideFactory = mockk<ScreenFactory<*>> {
          every { presentation } returns OutsidePresentation()
      }
      // Profile в спеке — чужая Activity.
      val screens = mockk<Screens> {
          every { requireFactory(TestRoute.Home) } returns insideFactory
          every { requireFactory(TestRoute.Picker) } returns insideFactory
          every { requireFactory(makePushItemRoute()) } returns insideFactory
          every { requireFactory(TestRoute.Profile) } returns outsideFactory
      }
      val reducer = PushReducer(entryFactory, screens)
  ```
  в конец спеки:
  ```kotlin
      shouldThrowWithMessageTest<IllegalStateException>(message = OUTSIDE_REPLACED_MESSAGE) {
          reducer.replace(makeRootTarget(makePushHomeItemStack()), NavigationCommand.Replace(route = TestRoute.Profile))
      }
      shouldThrowWithMessageTest<IllegalStateException>(message = OUTSIDE_NEW_STACK_MESSAGE) {
          reducer.newStack(makeRootTarget(makePushHomeItemStack()), makePushOutsideNewStack())
      }
  ```
- [x] 2. Минимальный код.
  `PushReducer.kt` — константы к остальным, конструктор, проверки, функция (импорты `io.github.nakulov.strata.navigation.Route`, `io.github.nakulov.strata.navigation.screen.OutsidePresentation`, `io.github.nakulov.strata.navigation.screen.Screens`):
  ```kotlin
  private const val OUTSIDE_REPLACED =
      "Replace на чужую Activity: её запись кладёт только Push — над экраном, который ждёт ответ"
  private const val OUTSIDE_NEW_STACK =
      "NewStack с чужой Activity: её запись кладёт только Push — над экраном, который ждёт ответ"

  // Команды, которые кладут записи; новая запись — всегда из EntryFactory, со своим id и ViewModel.
  internal class PushReducer(
      private val entryFactory: EntryFactory,
      private val screens: Screens,
  ) {
  ```
  первой строкой `replace`:
  ```kotlin
          check(!isOutside(command.route)) { OUTSIDE_REPLACED }
  ```
  в `newStack` после `require(routes.isNotEmpty())`:
  ```kotlin
          check(routes.none { route -> isOutside(route) }) { OUTSIDE_NEW_STACK }
  ```
  перед `createPushedEntries`:
  ```kotlin
      // Запись чужой Activity ждёт ответа для экрана под ней: Replace и NewStack её бы осиротили.
      private fun isOutside(route: Route): Boolean {
          return screens.requireFactory(route).presentation is OutsidePresentation
      }
  ```
  `CreateNavigationHolder.kt:34`:
  ```kotlin
              pushReducer = PushReducer(entryFactory, screens),
  ```
  `NavigationCommand.kt` — KDoc `Replace`:
  ```kotlin
      /**
       * Заменяет верхний экран новым. У нового своя ViewModel. Чужую Activity (`activity<R, O>`) так не открыть —
       * ошибка [IllegalStateException] при выполнении: её открывает только `Push`.
       *
       * @property route маршрут нового экрана
       */
  ```
  KDoc `NewStack`:
  ```kotlin
      /**
       * Заменяет весь стек новыми экранами. Пустой список — ошибка [IllegalArgumentException] при выполнении. Маршрут
       * чужой Activity (`activity<R, O>`) в списке — ошибка [IllegalStateException]: её открывает только `Push`.
       *
       * @property routes маршруты снизу вверх, хотя бы один
       */
  ```
  `NavigationHolder.kt` — `@throws IllegalStateException` у `execute`:
  ```kotlin
       * @throws IllegalStateException если команде не подходит стек: например, `SelectTab`, когда на вершине не
       * контейнер. Или `Replace` либо `NewStack` открывают чужую Activity
  ```
- [x] 3. Запустить `./gradlew :strata-navigation:desktopTest --tests '*PushReducerSpec*' --tests '*CreateNavigationHolderSpec*'` — `BUILD SUCCESSFUL`
- [x] 4. Запустить `./gradlew :strata-navigation:check` — `BUILD SUCCESSFUL` (публичный API не меняется — дампы те же)
- [x] 5. Коммит — тест и код вместе

### Задача 13: Activity запускается один раз за жизнь записи
- Создать: `strata-navigation/src/commonMain/kotlin/io/github/nakulov/strata/navigation/screen/OutsideLaunchEffect.kt`
- Создать: `strata-navigation/src/desktopTest/kotlin/io/github/nakulov/strata/navigation/screen/OutsideLaunchEffectSpec.kt`

Новый код.

- [x] 1. Тест `OutsideLaunchEffectSpec.kt`:
  ```kotlin
  package io.github.nakulov.strata.navigation.screen

  import androidx.compose.ui.test.ExperimentalTestApi
  import androidx.compose.ui.test.runComposeUiTest
  import io.github.nakulov.kotestkit.then
  import io.github.nakulov.kotestkit.`when`
  import io.github.nakulov.strata.navigation.test.process.TestProcess
  import io.kotest.core.spec.IsolationMode
  import io.kotest.core.spec.style.BehaviorSpec
  import io.mockk.excludeRecords
  import io.mockk.mockk
  import io.mockk.verifySequence

  @OptIn(ExperimentalTestApi::class)
  class OutsideLaunchEffectSpec : BehaviorSpec({
      isolationMode = IsolationMode.InstancePerRoot

      val launchAction = mockk<() -> Unit>(relaxed = true)
      // Действие — значение rememberUpdatedState: Compose сравнивает его equals, это не вызов действия.
      excludeRecords { launchAction.equals(any()) }
      val process = TestProcess()

      given(name = "запись показана") {
          `when` {
              runComposeUiTest {
                  setContent { process.Content { OutsideLaunchEffect(launchAction) } }
                  waitForIdle()
              }
              then {
                  verifySequence { launchAction() }
              }
          }
      }
      given(name = "процесс убит после запуска") {
          `when` {
              runComposeUiTest {
                  setContent { process.Content { OutsideLaunchEffect(launchAction) } }
                  runOnIdle { process.restart() }
                  waitForIdle()
              }
              then {
                  // Ответ придёт в восстановленный лаунчер: второго запуска нет.
                  verifySequence { launchAction() }
              }
          }
      }
  })
  ```
- [x] 2. Минимальный код `OutsideLaunchEffect.kt`:
  ```kotlin
  package io.github.nakulov.strata.navigation.screen

  import androidx.compose.runtime.Composable
  import androidx.compose.runtime.LaunchedEffect
  import androidx.compose.runtime.getValue
  import androidx.compose.runtime.mutableStateOf
  import androidx.compose.runtime.rememberUpdatedState
  import androidx.compose.runtime.saveable.rememberSaveable
  import androidx.compose.runtime.setValue

  // Запускает чужую Activity один раз за жизнь записи. Флаг — в rememberSaveable записи: поворот и убийство процесса
  // запуск не повторяют, ответ придёт в восстановленный лаунчер. Запуск — в корутине эффекта: лаунчер к этому времени
  // уже зарегистрирован эффектом rememberLauncherForActivityResult.
  @Composable
  internal fun OutsideLaunchEffect(launchAction: () -> Unit) {
      var isLaunched by rememberSaveable { mutableStateOf(value = false) }
      val currentLaunchAction by rememberUpdatedState(launchAction)
      LaunchedEffect(Unit) {
          if (isLaunched) return@LaunchedEffect
          isLaunched = true
          currentLaunchAction()
      }
  }
  ```
- [x] 3. Запустить `./gradlew :strata-navigation:desktopTest --tests '*OutsideLaunchEffectSpec*'` — `BUILD SUCCESSFUL`
- [x] 4. Запустить `./gradlew :strata-navigation:check` — `BUILD SUCCESSFUL`
- [x] 5. Коммит — тест и код вместе

### Задача 14: построитель activity<R, O>(contract)
- Создать: `strata-navigation/src/androidMain/kotlin/io/github/nakulov/strata/navigation/screen/ActivityScreenFactory.kt`
- Создать: `strata-navigation/src/androidMain/kotlin/io/github/nakulov/strata/navigation/screen/ActivityBuilder.kt`
- Изменить: `strata-navigation/build.gradle.kts` — зависимость, исключение из Kover
- Изменить (порождённый): `strata-navigation/api/android/strata-navigation.api`
- Изменить: `strata-navigation/README.md` — раздел «Чужая Activity»

Тест: не применим — склейка с Activity Result API: `rememberLauncherForActivityResult` без Robolectric на хосте не вызвать (решение пользователя, этап 2); классы исключаются из Kover. Логику проверяют: запуск один раз — `OutsideLaunchEffectSpec` (задача 13), закрытие записи — `LocalEntryCloseConsumerSpec`, `NavigationHolderSpec`, `CommandReducerSpec`, `PopReducerSpec` (задачи 8–10), показ — `OutsideSceneStrategySpec` (задача 11), `Replace`/`NewStack` — `PushReducerSpec` (задача 12); путь целиком — ручная проверка после PR 5.

- [x] 1. `build.gradle.kts` — в `sourceSets` после `commonMain.dependencies { … }` (`api`: `ActivityResultContract` — в публичной сигнатуре `activity`):
  ```kotlin
          androidMain.dependencies {
              api(libs.androidx.activity.compose)
          }
  ```
  в `classes(…)` исключений Kover — отдельным вызовом после обёрток:
  ```kotlin
                  // Склейка с Activity Result API: rememberLauncherForActivityResult в host-тестах без Robolectric не
                  // вызвать. Запуск один раз проверяет OutsideLaunchEffectSpec, закрытие записи — LocalEntryCloseConsumerSpec.
                  classes(
                      "io.github.nakulov.strata.navigation.screen.ActivityScreenFactory",
                      "io.github.nakulov.strata.navigation.screen.ActivityScreenFactory\$*",
                      "io.github.nakulov.strata.navigation.screen.ActivityBuilderKt",
                  )
  ```
- [x] 2. `ActivityScreenFactory.kt`:
  ```kotlin
  package io.github.nakulov.strata.navigation.screen

  import androidx.activity.compose.rememberLauncherForActivityResult
  import androidx.activity.result.contract.ActivityResultContract
  import androidx.compose.runtime.Composable
  import io.github.nakulov.strata.navigation.NavigationResult
  import io.github.nakulov.strata.navigation.ResultRoute
  import kotlinx.serialization.KSerializer
  import kotlin.reflect.KClass

  // @PublishedApi — её создаёт inline-построитель activity<R, O>(contract) в коде приложения. Запись ничего не рисует:
  // запускает Activity один раз, ответ закрывает запись и уходит открывшему.
  @PublishedApi
  internal class ActivityScreenFactory<R : ResultRoute<O>, O : NavigationResult>(
      routeClass: KClass<R>,
      routeSerializer: KSerializer<R>,
      resultType: ResultType<O>,
      private val contract: ActivityResultContract<R, O>,
  ) : ScreenFactory<R>(
      routeClass = routeClass,
      routeSerializer = routeSerializer,
      presentation = OutsidePresentation(),
      resultType = resultType,
  ) {

      @Composable
      override fun Content(route: R) {
          val closeConsumer = LocalEntryCloseConsumer.current
          val launcher = rememberLauncherForActivityResult(contract) { result -> closeConsumer(result) }
          OutsideLaunchEffect { launcher.launch(route) }
      }
  }
  ```
- [x] 3. `ActivityBuilder.kt`:
  ```kotlin
  package io.github.nakulov.strata.navigation.screen

  import androidx.activity.result.contract.ActivityResultContract
  import io.github.nakulov.strata.navigation.NavigationResult
  import io.github.nakulov.strata.navigation.ResultRoute
  import kotlinx.serialization.serializer

  /**
   * Описывает чужую Activity как экран: маршрут открывает её, ответ возвращается результатом.
   *
   * ### Когда
   * Экран ждёт ответа другой Activity: сканер штрихкода для поиска, выбор файла. Router открывает её командой `Push` и
   * получает ответ в `onResult`, как результат экрана.
   *
   * ### Как работает
   * Запись в стеке ничего не рисует, под ней виден открывший экран. Activity запускается один раз. Поворот и убийство
   * процесса запуск не повторяют. Ответ закрывает только эту запись, экраны над ней остаются. Отмену контракт тоже
   * возвращает результатом. Такую запись кладут только `Push` и `OnTop`. Если Activity не найдена, запуск падает с
   * `ActivityNotFoundException`. Ожидаемый отказ контракт возвращает из `getSynchronousResult`.
   *
   * ### Пример
   * ```
   * activity<ScanBarcodeRoute, BarcodeResult>(ScanBarcodeContract())
   * ```
   *
   * @param R маршрут; он же объявляет тип результата
   * @param O тип результата; должен совпадать с типом в маршруте и контракте, иначе код не скомпилируется
   * @param contract контракт Activity Result API: маршрут — вход, результат — ответ Activity, в том числе отмена
   * @return фабрика для [Screens]
   */
  public inline fun <reified R : ResultRoute<O>, reified O : NavigationResult> activity(
      contract: ActivityResultContract<R, O>,
  ): ScreenFactory<R> {
      return ActivityScreenFactory(
          routeClass = R::class,
          routeSerializer = serializer<R>(),
          resultType = ResultType.of<O>(),
          contract = contract,
      )
  }
  ```
- [x] 4. Запустить `./gradlew :strata-navigation:updateKotlinAbi` — `BUILD SUCCESSFUL`, в `api/android` новые `activity` и `ActivityScreenFactory`; `api/desktop` без изменений
- [x] 5. `strata-navigation/README.md` — после раздела «## Результат», перед «## Контракт экрана»:
  ```markdown
  ## Чужая Activity

  Другая Activity, от которой ждут ответа (сканер штрихкода для поиска, выбор файла), — тоже маршрут:
  `data class ScanBarcodeRoute(val hint: String) : AppRoute, ResultRoute<BarcodeResult>`. На Android её регистрируют
  `activity<ScanBarcodeRoute, BarcodeResult>(ScanBarcodeContract())`, где контракт —
  `ActivityResultContract<ScanBarcodeRoute, BarcodeResult>`. Router открывает её `Push`, ответ приходит в `onResult`,
  как результат экрана. Router не знает, экран это или Activity, и остаётся в общем коде.

  Запись ничего не рисует, под ней виден открывший. Activity запускается один раз. Поворот и убийство процесса запуск
  не повторяют, ответ придёт после восстановления. Ответ снимает только эту запись. Экраны, открытые над ней (ссылка
  из `onNewIntent`), остаются. Отмена — тоже результат: тип ответа контракта не nullable. Если запись уже снята
  (`PopTo`, «назад»), ответ отбрасывается с предупреждением. `Replace` и `NewStack` на такой маршрут —
  `IllegalStateException`.
  ```
- [x] 6. Запустить `./gradlew :strata-navigation:check` — `BUILD SUCCESSFUL`
- [x] 7. Коммит — код, сборка, дамп и README вместе

### Приёмка
- [x] Запустить `./gradlew :strata-navigation:check :strata-screen:check` — `BUILD SUCCESSFUL`
- [x] Что даёт этот PR — проверено: `activity<R, O>(contract)` регистрирует маршрут чужой Activity, запись показана поверх открывшего, запускает Activity один раз, ответ закрывает запись
- [x] Крайние случаи обработаны: `Replace`/`NewStack` — `IllegalStateException`; запись одна в стеке — на всё окно
- [x] Документация: `strata-navigation/README.md` — «Чужая Activity»; KDoc `Replace`, `NewStack`, `execute`

## PR 5: оплата в сэмпле открывается маршрутом
**Объём:** `sample/session` — маршрут, результат, Router, их спеки; `sample/app-android` — переходник, регистрация, `MainActivity`; `docs/project/screen-layout.md`, `strata-screen/README.md`; ≈ 18 файлов

### Задача 15: SessionRouter открывает оплату маршрутом
- Создать: `sample/session/src/commonMain/kotlin/io/github/nakulov/strata/sample/session/main/router/PaymentRoute.kt`
- Создать: `sample/session/src/commonMain/kotlin/io/github/nakulov/strata/sample/session/main/router/PaymentResult.kt`
- Изменить: `sample/session/src/commonMain/kotlin/io/github/nakulov/strata/sample/session/main/router/SessionRouter.kt`
- Удалить: `sample/session/src/commonMain/kotlin/io/github/nakulov/strata/sample/session/main/router/PaymentLauncher.kt`
- Создать: `sample/session/src/desktopTest/kotlin/io/github/nakulov/strata/sample/session/main/router/PaymentRouteSpec.kt`, `PaymentRouteSpecData.kt`, `sample/session/src/desktopTest/resources/session/payment_route.json`
- Создать: `sample/session/src/desktopTest/kotlin/io/github/nakulov/strata/sample/session/main/router/PaymentResultSpec.kt`, `PaymentResultSpecData.kt`, `sample/session/src/desktopTest/resources/session/payment_result.json`
- Изменить: `sample/session/src/desktopTest/kotlin/io/github/nakulov/strata/sample/session/main/router/SessionRouterSpec.kt`
- Создать: `sample/session/src/desktopTest/kotlin/io/github/nakulov/strata/sample/session/main/router/SessionRouterSpecData.kt`, `SessionForeignResult.kt`
- Изменить: `sample/session/src/desktopTest/kotlin/io/github/nakulov/strata/sample/session/main/viewmodel/SessionViewModelSpec.kt:13,35-41,114`

Новый код (`PaymentRoute`, `PaymentResult` нет — тест не компилируется). Порог покрытия модуля — 100: каждая ветка `onResult` и сериализаторы маршрута и результата — под тестом.

- [x] 1. Тест.
  `SessionForeignResult.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.session.main.router

  import io.github.nakulov.strata.navigation.NavigationResult

  // Результат чужого экрана: Router сессии его не разбирает и пишет предупреждение.
  internal data object SessionForeignResult : NavigationResult
  ```
  `SessionRouterSpecData.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.session.main.router

  const val SESSION_UNHANDLED_MESSAGE = "SessionRouter: результат не обработан — SessionForeignResult"
  ```
  `SessionRouterSpec.kt` целиком:
  ```kotlin
  package io.github.nakulov.strata.sample.session.main.router

  import io.github.nakulov.kotestkit.case
  import io.github.nakulov.kotestkit.then
  import io.github.nakulov.kotestkit.`when`
  import io.github.nakulov.kotestkit.withGivens
  import io.github.nakulov.strata.navigation.Route
  import io.github.nakulov.strata.navigation.command.CommandResult
  import io.github.nakulov.strata.navigation.command.NavigationCommand
  import io.github.nakulov.strata.navigation.holder.NavigationHolder
  import io.github.nakulov.strata.sample.session.login.router.LoginRoute
  import io.github.nakulov.strata.sample.session.main.view.SessionActions
  import io.github.nakulov.strata.screen.log.StrataScreenLogger
  import io.kotest.core.spec.IsolationMode
  import io.kotest.core.spec.style.BehaviorSpec
  import io.mockk.confirmVerified
  import io.mockk.every
  import io.mockk.justRun
  import io.mockk.mockk
  import io.mockk.verifySequence

  class SessionRouterSpec : BehaviorSpec({
      isolationMode = IsolationMode.InstancePerRoot

      // Мок без заглушек, кроме ожидаемого предупреждения: лишнее предупреждение роняет тест.
      val logger = mockk<StrataScreenLogger> {
          justRun { warn(message = SESSION_UNHANDLED_MESSAGE) }
      }
      val homeRoute = mockk<Route>()
      val holder = mockk<NavigationHolder> {
          every { execute(any()) } returns CommandResult.Executed
      }
      val actions = mockk<SessionActions>(relaxUnitFun = true)
      val router = SessionRouter(
          holder = holder,
          homeRoute = homeRoute,
          logger = logger,
      )

      withGivens(
          nameFn = { case -> "переход: ${case.arg1}" },
          case(arg1 = SessionNavigation.OpenHome, arg2 = NavigationCommand.NewStack(routes = listOf(homeRoute))),
          case(arg1 = SessionNavigation.OpenLogin, arg2 = NavigationCommand.NewStack(routes = listOf(LoginRoute))),
          case(
              arg1 = SessionNavigation.OpenPayment(orderId = 7L),
              arg2 = NavigationCommand.Push(route = PaymentRoute(orderId = 7L)),
          ),
      ) { navigation, expected ->
          `when` {
              router.onNavigation(navigation)
              then {
                  verifySequence { holder.execute(expected) }
              }
          }
      }
      withGivens(
          nameFn = { case -> "ответ оплаты: ${case.arg1}" },
          case(arg1 = PaymentResult(paidOrderId = 7L), arg2 = 7L),
          case(arg1 = PaymentResult(paidOrderId = null), arg2 = null),
      ) { result, expected ->
          `when` {
              router.onResult(result, actions)
              then {
                  verifySequence { actions.applyPayment(paidOrderId = expected) }
              }
          }
      }
      given(name = "результат чужого экрана") {
          `when` {
              router.onResult(SessionForeignResult, actions)
              then {
                  verifySequence { logger.warn(message = SESSION_UNHANDLED_MESSAGE) }
                  confirmVerified(actions)
              }
          }
      }
  })
  ```
  `PaymentRouteSpecData.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.session.main.router

  import io.github.nakulov.kotestkit.serialization.DefaultTestJson
  import io.github.nakulov.strata.navigation.Route
  import kotlinx.serialization.json.Json
  import kotlinx.serialization.modules.SerializersModule
  import kotlinx.serialization.modules.polymorphic
  import kotlinx.serialization.modules.subclass

  const val PAYMENT_ROUTE_RESOURCE = "session/payment_route.json"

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

  fun makePaymentRoute(): PaymentRoute {
      return PaymentRoute(orderId = 7L)
  }
  ```
  `PaymentRouteSpec.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.session.main.router

  import io.github.nakulov.kotestkit.TestOptions
  import io.github.nakulov.kotestkit.serialization.withJson
  import io.github.nakulov.kotestkit.shouldReturnTest
  import io.github.nakulov.strata.navigation.Route
  import io.kotest.core.spec.style.BehaviorSpec

  class PaymentRouteSpec : BehaviorSpec({
      // Маршрут лежит в сохранённом дереве, пока открыта оплата: смена имени сбросила бы стек пользователя.
      withJson(json = makePaymentRouteJson()) {
          shouldDecodeTest<Route>(resource = PAYMENT_ROUTE_RESOURCE, expected = makePaymentRoute())
          shouldEncodeTest<Route>(value = makePaymentRoute(), resource = PAYMENT_ROUTE_RESOURCE)
      }
      // Номер заказа читает переходник приложения, чтобы открыть оплату именно этого заказа.
      shouldReturnTest(expected = 7L, options = TestOptions(name = "номер заказа маршрута оплаты")) {
          makePaymentRoute().orderId
      }
  })
  ```
  `session/payment_route.json`:
  ```json
  {
    "type": "payment",
    "order_id": 7
  }
  ```
  `PaymentResultSpecData.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.session.main.router

  import io.github.nakulov.kotestkit.serialization.DefaultTestJson
  import io.github.nakulov.strata.navigation.NavigationResult
  import kotlinx.serialization.json.Json
  import kotlinx.serialization.modules.SerializersModule
  import kotlinx.serialization.modules.polymorphic
  import kotlinx.serialization.modules.subclass

  const val PAYMENT_RESULT_RESOURCE = "session/payment_result.json"

  // Как в сохранённом дереве: результат — полиморфный NavigationResult, его имя — в поле type.
  fun makePaymentResultJson(): Json {
      return Json(DefaultTestJson) {
          serializersModule = SerializersModule {
              polymorphic(NavigationResult::class) {
                  subclass(PaymentResult::class)
              }
          }
      }
  }

  fun makePaymentResult(): PaymentResult {
      return PaymentResult(paidOrderId = 7L)
  }
  ```
  `PaymentResultSpec.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.session.main.router

  import io.github.nakulov.kotestkit.serialization.withJson
  import io.github.nakulov.strata.navigation.NavigationResult
  import io.kotest.core.spec.style.BehaviorSpec

  class PaymentResultSpec : BehaviorSpec({
      // Незабранный ответ лежит в сохранённом дереве: смена имени потеряла бы его после убийства процесса.
      withJson(json = makePaymentResultJson()) {
          shouldDecodeTest<NavigationResult>(resource = PAYMENT_RESULT_RESOURCE, expected = makePaymentResult())
          shouldEncodeTest<NavigationResult>(value = makePaymentResult(), resource = PAYMENT_RESULT_RESOURCE)
      }
  })
  ```
  `session/payment_result.json`:
  ```json
  {
    "type": "payment_result",
    "paid_order_id": 7
  }
  ```
  `SessionViewModelSpec.kt` — удалить импорт `PaymentLauncher`, строку `val paymentLauncher = mockk<PaymentLauncher>(relaxUnitFun = true)` и аргумент `paymentLauncher = paymentLauncher,`; в given «нажато „Оплатить заказ“» строку 114 `verifySequence { paymentLauncher.open(orderId = 7L) }` заменить:
  ```kotlin
                  verifySequence { holder.execute(NavigationCommand.Push(route = PaymentRoute(orderId = 7L))) }
  ```
  импорт: `import io.github.nakulov.strata.sample.session.main.router.PaymentRoute`.
- [x] 2. Минимальный код.
  `PaymentRoute.kt`:
  ```kotlin
  package io.github.nakulov.strata.sample.session.main.router

  import io.github.nakulov.strata.navigation.ResultRoute
  import kotlinx.serialization.SerialName
  import kotlinx.serialization.Serializable

  /** Маршрут оплаты заказа: открывает Activity оплаты, её ответ получает Router сессии. */
  @Serializable
  @SerialName("payment")
  data class PaymentRoute(
      @SerialName("order_id")
      val orderId: Long,
  ) : ResultRoute<PaymentResult>
  ```
  `PaymentResult.kt` (без значения по умолчанию: ответ всегда несёт поле, лишней ветки конструктора под порогом 100 нет):
  ```kotlin
  package io.github.nakulov.strata.sample.session.main.router

  import io.github.nakulov.strata.navigation.NavigationResult
  import kotlinx.serialization.SerialName
  import kotlinx.serialization.Serializable

  /** Ответ оплаты: номер оплаченного заказа; `null` — оплату отменили или вернулись «назад». */
  @Serializable
  @SerialName("payment_result")
  data class PaymentResult(
      @SerialName("paid_order_id")
      val paidOrderId: Long?,
  ) : NavigationResult
  ```
  `SessionRouter.kt` целиком:
  ```kotlin
  package io.github.nakulov.strata.sample.session.main.router

  import io.github.nakulov.strata.navigation.NavigationResult
  import io.github.nakulov.strata.navigation.Route
  import io.github.nakulov.strata.navigation.command.NavigationCommand
  import io.github.nakulov.strata.navigation.holder.NavigationHolder
  import io.github.nakulov.strata.sample.session.login.router.LoginRoute
  import io.github.nakulov.strata.sample.session.main.view.SessionActions
  import io.github.nakulov.strata.screen.log.StrataScreenLogger
  import io.github.nakulov.strata.screen.news.Router

  // Router Activity: записи стека у неё нет — команды идут корню держателя, результаты экранов и Activity, открытых
  // её Push, приходят в onResult. Главный экран передаёт приложение: модуль его экранов не знает.
  class SessionRouter(
      private val holder: NavigationHolder,
      private val homeRoute: Route,
      logger: StrataScreenLogger,
  ) : Router<SessionNavigation, SessionActions>(
      navigationClass = SessionNavigation::class,
      logger = logger,
  ) {

      override fun onNavigation(news: SessionNavigation) {
          when (news) {
              is SessionNavigation.OpenHome -> openStack(homeRoute)
              is SessionNavigation.OpenLogin -> openStack(LoginRoute)
              is SessionNavigation.OpenPayment -> openPayment(news.orderId)
          }
      }

      override fun onResult(result: NavigationResult, actions: SessionActions) {
          if (result is PaymentResult) {
              actions.applyPayment(result.paidOrderId)
          } else {
              super.onResult(result, actions)
          }
      }

      private fun openStack(route: Route) {
          holder.execute(NavigationCommand.NewStack(routes = listOf(route)))
      }

      private fun openPayment(orderId: Long) {
          holder.execute(NavigationCommand.Push(route = PaymentRoute(orderId = orderId)))
      }
  }
  ```
  Удалить `PaymentLauncher.kt`.
- [x] 3. Запустить `./gradlew :sample:session:desktopTest --tests '*SessionRouterSpec*' --tests '*SessionViewModelSpec*' --tests '*PaymentRouteSpec*' --tests '*PaymentResultSpec*'` — `BUILD SUCCESSFUL`
- [x] 4. Запустить `./gradlew :sample:session:check` — `BUILD SUCCESSFUL`
- [x] 5. Коммит — тест и код вместе (`app-android` до задачи 16 не собирается: `MainActivity` передаёт удалённый `paymentLauncher`; блок целиком собирается после задачи 16)

### Задача 16: Android-приложение регистрирует оплату маршрутом
- Создать: `sample/app-android/src/main/kotlin/io/github/nakulov/strata/sample/app/android/navigation/PaymentRouteContract.kt`
- Изменить: `sample/app-android/src/main/kotlin/io/github/nakulov/strata/sample/app/android/navigation/DemoScreens.kt:22`
- Изменить: `sample/app-android/src/main/kotlin/io/github/nakulov/strata/sample/app/android/session/MainActivity.kt:12,35-39,52`

Тест: не применим — в `sample/app-android` нет тестового набора; переходник только переводит типы и делегирует `PaymentContract`, у которого есть `PaymentContractSpec`; путь целиком — ручная проверка на эмуляторе.

- [x] 1. `PaymentRouteContract.kt` (пакет `navigation`, рядом с регистрацией: `session` уже импортирует `navigation`, обратный импорт дал бы цикл — COM-PKG-3):
  ```kotlin
  package io.github.nakulov.strata.sample.app.android.navigation

  import android.content.Context
  import android.content.Intent
  import androidx.activity.result.contract.ActivityResultContract
  import io.github.nakulov.strata.sample.payment.PaymentContract
  import io.github.nakulov.strata.sample.session.main.router.PaymentResult
  import io.github.nakulov.strata.sample.session.main.router.PaymentRoute

  // Оплата знает только номер заказа, сессия — свой маршрут и результат. Фича-модули друг от друга не зависят
  // (SCREEN-1), поэтому их сводит приложение.
  internal class PaymentRouteContract : ActivityResultContract<PaymentRoute, PaymentResult>() {

      private val paymentContract = PaymentContract()

      override fun createIntent(context: Context, input: PaymentRoute): Intent {
          return paymentContract.createIntent(context, input.orderId)
      }

      override fun parseResult(resultCode: Int, intent: Intent?): PaymentResult {
          return PaymentResult(paidOrderId = paymentContract.parseResult(resultCode, intent))
      }
  }
  ```
- [x] 2. `DemoScreens.kt` — в `createDemoScreens` вместо `return Screens(…)`:
  ```kotlin
      // Чужие Activity — только в Android-приложении: общий код сессии видит лишь маршрут оплаты.
      val activityScreens = setOf(activity<PaymentRoute, PaymentResult>(contract = PaymentRouteContract()))
      return Screens(createHomeScreens(createHomeItems()) + sampleScreens + moduleScreens + activityScreens)
  ```
  импорты: `io.github.nakulov.strata.navigation.screen.activity`, `io.github.nakulov.strata.sample.session.main.router.PaymentResult`, `io.github.nakulov.strata.sample.session.main.router.PaymentRoute`.
- [x] 3. `MainActivity.kt` — удалить импорт `io.github.nakulov.strata.sample.payment.PaymentContract`, поле `paymentLauncher` с комментарием над ним (строки 35–39) и аргумент `paymentLauncher = { orderId -> paymentLauncher.launch(orderId) },` в `createRouter`.
- [x] 4. Запустить `./gradlew :sample:app-android:check` — `BUILD SUCCESSFUL`
- [x] 5. Коммит

### Задача 17: документация раскладки и сэмпла
- Изменить: `docs/project/screen-layout.md:92` — SCREEN-4
- Изменить: `strata-screen/README.md:314` — пункт «Вторая Activity»

Тест: не применим — текст документации.

- [x] 1. `docs/project/screen-layout.md` — в SCREEN-4 пункт «Здесь же то, через что Router выходит за пределы стека…» заменить:
  ```markdown
  - Здесь же то, через что Router выходит за пределы стека: маршрут и результат чужой Activity (`ResultRoute` и `NavigationResult`), формат её `Intent`. `ActivityResultContract` для маршрута регистрирует модуль, который собирает экраны, — `activity<R, O>(contract)`.
  ```
- [x] 2. `strata-screen/README.md` — пункт «Вторая Activity» заменить:
  ```markdown
  - Вторая Activity — маршрут: Router открывает её `Push(PaymentRoute(order))`, ответ приходит в `onResult` Router
    Activity (`strata-navigation`, «Чужая Activity»). Закрывает её Router через `ActivityCloser`: `close()` —
    отмена, `close(resultIntent)` — результат; формат `resultIntent` — контракт приложения.
  ```
- [x] 3. Коммит

### Приёмка
- [x] Запустить `./gradlew :strata-navigation:check :strata-screen:check :sample:session:check :sample:app-android:check` — `BUILD SUCCESSFUL`
- [x] Что даёт этот PR — проверено: `MainActivity` без лаунчера, `SessionRouter` открывает оплату `Push(PaymentRoute)` и получает `PaymentResult` в `onResult`
- [x] Крайние случаи обработаны: отмена оплаты — `PaymentResult(paidOrderId = null)` → `applyPayment(null)`; чужой результат — предупреждение по умолчанию
- [x] Последний блок: критерии цели из «Обзора» — по пунктам; доставка ответа после поворота и убийства процесса — ✋ вручную: нужен эмулятор, проверяет человек (сценарии 3 и 4 из «После завершения»)
- [x] Документация: `docs/project/screen-layout.md` (SCREEN-4), `strata-screen/README.md`

## Открыто
- Ответ Activity, пока её запись закрыта полноэкранным экраном (ссылка из `onNewIntent`): запись не в композиции, лаунчер снят с регистрации; предполагаю, ответ ждёт в `ActivityResultRegistry` и придёт, когда экраны сверху закроют — пользователь — после ручной проверки (сценарий 5): подтвердится — фраза в README «Чужая Activity» и KDoc `activity` через PR («Решено в работе»); не подтвердится — новый круг обсуждения дизайна.

## После завершения
- Ручная проверка на эмуляторе, приложение `sample/app-android` (пакет `io.github.nakulov.strata.sample.app.android`), настройки эмулятора не меняются:
  1. Войти, нажать оплату — открывается `PaymentActivity`, под ней на миг виден главный экран, а не пустой; оплатить — в истории сессии оплаченный заказ.
  2. Открыть оплату, нажать «назад» или отменить — в истории отмена (`applyPayment(null)`), запись оплаты снята.
  3. Открыть оплату, повернуть экран в `PaymentActivity` и вернуться с оплатой — ответ дошёл, оплата не открылась второй раз.
  4. Убийство процесса во время оплаты: открыть оплату, свернуть приложение кнопкой «Домой», выполнить `adb shell am kill io.github.nakulov.strata.sample.app.android`, вернуться в приложение из списка недавних и оплатить — ответ дошёл после пересоздания `MainActivity`, оплата не открылась второй раз.
  5. Ответ под другим экраном: открыть оплату, пока она открыта, отправить приложению ссылку на полноэкранный экран (`onNewIntent`), оплатить, затем закрыть открытый ссылкой экран — записать, когда пришёл ответ (сразу, после закрытия экрана или не пришёл); итог — в «Открыто».
