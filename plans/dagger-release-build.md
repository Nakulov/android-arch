# Приложение на Dagger работает в релизной сборке

**Цель:** релиз с R8 ведёт себя как отладочная сборка, а по README можно с нуля дойти до экрана, который собирается в релизе.
**Архитектура:** `strata-dagger` и `strata-screen` публикуют вместе с Android-частью правила R8 «не переименовывать» для маршрутов, стеков и фич. Правила держит тест на проекте пользователя с опубликованными модулями. Магазин собирает релиз с R8 всегда.
**Стек:** R8 из Android Gradle Plugin 9.5.3, Gradle TestKit, Kotest с KotestKit.

---

## Ограничения
- Не трогать: код модулей `strata-*/src/**`, кроме тестового `strata-dagger-gradle-test`, и дампы публичного API `*.api` — решение груминга: в библиотеке меняются только правила R8, сборка и документация.
- Не трогать: `sample/app-android` — решение груминга: релиз с R8 нужен только магазину на Dagger.
- В `sample/dagger/app-android` и `strata-dagger-gradle-test/project/app-android` нет своих правил R8: понадобились — значит, их не хватает в библиотеке, чинить там. Причина в чужой библиотеке — вопрос пользователю.
- Настройки эмулятора `Device34` не менять без вопроса пользователю.

## Обзор
- Что реализуется: правила R8 в двух модулях, релиз магазина с R8, тест «релиз с R8», правки трёх README.
- Какую проблему решает, что даёт: R8 переименовывает маршруты и стеки, и ошибка об экране из чужого стека называет не ту причину. Фичи он сливает в один класс, а от имени класса зависит ключ сохранённого состояния.
- Как встраивается: правила лежат в AAR, приложение получает их вместе с библиотекой, ничего не подключая.
- Критерии цели:
  - случай «релиз с R8» в `UserProjectSpec` зелёный, а без любого из трёх правил падает;
  - `./gradlew build` собирает релиз магазина с R8;
  - релиз магазина собирается и на опубликованных артефактах;
  - семь ручных проверок релиза на `Device34` пройдены;
  - README `strata-dagger` ведёт от подключения до экрана и релиза: пробелы, найденные проходом с нуля, закрыты.

## Контекст
- Задействованные файлы:
  - `strata-dagger/src/commonMain/kotlin/io/github/nakulov/strata/dagger/stack/MissingRoute.kt:17` — ищет стеки по полному имени маршрута;
  - `strata-dagger/src/commonMain/kotlin/io/github/nakulov/strata/dagger/stack/StackFactory.kt:63` — имя стека для ошибки;
  - `strata-screen/src/commonMain/kotlin/io/github/nakulov/strata/screen/saving/FeatureStorage.kt:45` — ключ сохранения из полного имени фичи;
  - `strata-dagger-gradle-test/project/app-android` — приложение проекта пользователя, его собирает `UserProjectSpec`.
- Паттерны: `UserProject` переводит вывод сборки в сравнимый вид — исключение KT-TEST-6 названо в самом файле; ожидаемое — функции `make…` в `UserProjectSpecData.kt`.
- Зависимости: `strata-dagger` зависит от `strata-screen` через `api`, поэтому приложение на Dagger получает оба набора правил.
- Опыты при плане (2026-12-30, на копии):
  - без точки входа в манифесте R8 удаляет весь код проекта пользователя — проверять нечего. Поэтому нужны `SearchApplication` и манифест релиза;
  - с правилами имена настоящие; без правил `SearchRoute` → `p60`, `MainStack` → `wt`, `PlainFeature` → `d10`;
  - правила есть в `proguard.txt` опубликованных AAR; релиз магазина собирается и из исходников, и с `-Pstrata.useArtifacts`;
  - весь код задач 1 и 2 собран, `UserProjectSpec` прошла: 21 случай, около двух минут вместе с публикацией модулей;
  - проход по README с нуля: агент видел только README модулей и артефакты, собрал приложение в debug и release. Найденные пробелы закрывает задача 3; код примеров из неё собран отдельным модулем.

## Структура файлов
Правила R8 библиотеки:
- Создать: `strata-dagger/consumer-rules.pro` — имена маршрутов и стеков в релизе приложения
- Изменить: `strata-dagger/build.gradle.kts:12` — публикует правила
- Создать: `strata-screen/consumer-rules.pro` — имена фич в релизе приложения
- Изменить: `strata-screen/build.gradle.kts:1` — публикует правила

Проверка на проекте пользователя:
- Изменить: `strata-dagger-gradle-test/project/app-android/build.gradle.kts:11` — релиз с R8
- Создать: `strata-dagger-gradle-test/project/app-android/src/release/AndroidManifest.xml` — точка входа релиза
- Создать: `strata-dagger-gradle-test/project/app-android/src/main/kotlin/user/app/SearchApplication.kt` — граф приложения для Activity
- Изменить: `strata-dagger-gradle-test/project/app-android/src/main/kotlin/user/app/AppComponent.kt:12` — отдаёт `ActivityFactories`
- Изменить: `strata-dagger-gradle-test/src/test/kotlin/io/github/nakulov/strata/dagger/gradle/test/UserProject.kt` — читает имена из карты R8; вход: `findReleaseNames(classes: List<String>): List<String>`
- Изменить: `strata-dagger-gradle-test/src/test/kotlin/io/github/nakulov/strata/dagger/gradle/test/UserProjectSpec.kt:51` — случай «релиз с R8»
- Изменить: `strata-dagger-gradle-test/src/test/kotlin/io/github/nakulov/strata/dagger/gradle/test/UserProjectSpecData.kt` — ожидаемые имена, место Android-компонента

Релиз магазина:
- Изменить: `sample/dagger/app-android/build.gradle.kts:7` — релиз с R8 и отладочной подписью

Документация:
- Изменить: `strata-dagger/README.md` — путь от подключения до релиза
- Изменить: `strata-screen/README.md` — ссылка на Dagger, навигация из фичи, имя фичи в релизе
- Изменить: `README.md:61` — как поставить релиз магазина

## Прогресс
- `[x]` — сразу после завершения; ➕ — новая задача (только с согласия пользователя); ⚠️ — проблема или блокер.
- Отклонение от объёма — обнови план. Всё — не молча: сообщай пользователю.
- План синхронен с фактической работой.

## Обзор решения
- Подходы: из груминга — «библиотека публикует правила R8».
- Решения:
  - `-keepnames`, а не `-keep`: неиспользуемый экран R8 по-прежнему удаляет, а используемый не переименовывает и не сливает с другим классом;
  - правило для фич — в `strata-screen`, хотя `Feature` лежит в `strata-core`: на имени держится `FeatureStorage`, а он в `strata-screen`;
  - точка входа — только в манифесте релиза: другой случай спеки удаляет `LaunchActivity` между отладочными сборками;
  - тест сравнивает имена из карты R8: запустить Android-приложение в нём нельзя.
- Как вписывается в систему: новый случай идёт на уже собранном `project` сразу после первой сборки, модули заново не собираются.
- Обратная совместимость: не нужна — публичный API и ключи сохранения прежние.
- Запасной: правила в файле приложения по README — переходим, если AGP перестанет публиковать правила из KMP-модуля.
- Отклонено:
  - искать экран по классу — ошибка назвала бы классы короткими именами;
  - правила пишет пользователь по README — кто не прочитал, получит неверную ошибку;
  - ключ фичи из имени сохраняемой модели — новый публичный API, прежнее состояние не найдётся;
  - параметр-ключ у каждой фичи — лишний код в каждой фиче;
  - проверять только магазином — потерянное при публикации правило CI не заметит;
  - проверять только тестом — запустить релиз на устройстве не на чем;
  - собирать примеры README в CI — пропущенный шаг не заметит, а тесту нужна логика разбора README.

## Технические детали
- Карта R8 — `app-android/build/outputs/mapping/release/mapping.txt`, строка класса: `user.search.SearchRoute -> user.search.SearchRoute:`. Строки членов класса начинаются с отступа, поэтому поиск по началу строки их не берёт.
- Журнал груминга предупреждал, что после одной `minifyReleaseWithR8` карта в `outputs` остаётся старой. В проекте пользователя это не так: на опыте повторная сборка обновила именно её. К тому же тест собирает релиз один раз в новой папке, старой карты там нет.
- Задача сборки в тесте — `:app-android:minifyReleaseWithR8`: APK и подпись тесту не нужны.
- Новый импорт в Android-`AppComponent` сдвигает объявление компонента с 11-й строки на 12-ю. У desktop-компонента место прежнее, поэтому констант две.
- Имя пакета магазина на устройстве — `io.github.nakulov.strata.sample.dagger.app.android`.

### Ручные проверки релиза
Эмулятор `Device34`, установка — `./gradlew :sample:dagger:app-android:installRelease`. Временные правки проверок 5–7 — только в `LaunchActivity.kt` магазина, в коммит не идут.

1. Каталог → товар → оформление, оба шага → заказ виден в «Заказах».
2. «Оплатить» в «Заказах» → `PaymentActivity` → оплатить → закрыть: заказ отмечен оплаченным.
3. Поворот на карточке товара и в кассе: экран и данные на месте.
4. Количество 3 на карточке, свернуть, `adb shell am kill io.github.nakulov.strata.sample.dagger.app.android`, вернуться из списка недавних: карточка открыта, количество 3.
5. Количество 3 на карточке, свернуть, поставить поверх сборку с полем из проверки 6, вернуться: приложение не упало, количество 3. Android сам не сохранил состояние — не ошибка: записать как факт, правило для фич остаётся.
6. Временно в класс `LaunchActivity` добавить поле и обращение к нему. В `adb logcat -s Strata278` строка «каталог: …» есть при запуске и после поворота:
   ```kotlin
   import android.os.Bundle
   import android.util.Log
   import io.github.nakulov.strata.navigation.contract.createRoute
   import io.github.nakulov.strata.sample.dagger.catalog.api.CatalogContract
   import javax.inject.Inject

   @Inject
   lateinit var catalog: CatalogContract

   override fun onActivityCreated(savedInstanceState: Bundle?) {
       Log.i("Strata278", "каталог: ${catalog.createRoute()}")
   }
   ```
7. Временно открыть экран кассы из основного стека: `override val startRoute: Route = createPaymentStartRoute(orderId = 1)`, импорт `io.github.nakulov.strata.sample.dagger.payment.createPaymentStartRoute`. Приложение падает с текстом «Экран ConfirmRoute объявлен в PaymentStack, а открыт в MainStack…».

После проверок вернуть `LaunchActivity.kt`: `git diff` по файлу пуст. Релиз упал из-за R8 — чинить правилом в библиотеке, не в магазине.

### Повторный проход по README
Проход с нуля сделан при плане, код примеров собран. Здесь проверяются только исправленные места.

- Кто: свежий агент без истории сессии. Видит README модулей `strata-*` и артефакты из `publishToMavenLocal`, код Strata не открывает. Проект — во временной папке, устройства не трогает.
- Что проходит: «Подключение» с плагинами Kotlin → «Первый экран целиком» → api-модуль контракта → Activity, которая только показывает стек → «Релизная сборка».
- Готово: `assembleDebug` и `assembleRelease` собираются, список мест, где пришлось догадываться, пуст.
- Нашёл пробел — правка README в этом же PR: `/execute 278 dagger-release-build --fixes`. Упёрся в ошибку библиотеки — README не подгонять, показать пользователю.

## Состав работ
**Шаги реализации** (в этой кодовой базе):
- PR 1: приложение на Dagger доходит от подключения до работающего релиза
  - [x] Задача 1: Имена маршрутов, стеков и фич сохраняются в релизе
  - [x] Задача 2: Магазин собирает релиз с R8
  - [x] Задача 3: README ведёт от подключения до релиза
  - [x] Приёмка

**После завершения** (внешнее, без чекбоксов):
- сверить критерии готовности эпика #10: #278 — последняя его подзадача

## PR 1: приложение на Dagger доходит от подключения до работающего релиза
**Объём:** правила R8 `strata-dagger` и `strata-screen`, случай «релиз с R8» в `strata-dagger-gradle-test`, релиз `sample/dagger/app-android`, три README; ≈ 15 файлов

### Задача 1: Имена маршрутов, стеков и фич сохраняются в релизе
- Создать: `strata-dagger/consumer-rules.pro`, `strata-screen/consumer-rules.pro` — правила R8
- Изменить: `strata-dagger/build.gradle.kts:12`, `strata-screen/build.gradle.kts:1` — публикация правил
- Создать: `strata-dagger-gradle-test/project/app-android/src/release/AndroidManifest.xml`, `strata-dagger-gradle-test/project/app-android/src/main/kotlin/user/app/SearchApplication.kt` — точка входа релиза
- Изменить: `strata-dagger-gradle-test/project/app-android/build.gradle.kts:11`, `strata-dagger-gradle-test/project/app-android/src/main/kotlin/user/app/AppComponent.kt:12` — релиз с R8, фабрики Activity
- Изменить: `UserProject.kt`, `UserProjectSpec.kt`, `UserProjectSpecData.kt` в `strata-dagger-gradle-test/src/test/kotlin/io/github/nakulov/strata/dagger/gradle/test/` — случай «релиз с R8»

- [x] 1. Падающий тест: релиз проекта пользователя сохраняет имена маршрута, стека и фичи

  `strata-dagger-gradle-test/project/app-android/build.gradle.kts` — в блок `android`, после `defaultConfig { … }`:
  ```kotlin
      buildTypes {
          // Своих правил R8 нет: тест проверяет те, что пришли с библиотекой.
          release {
              isMinifyEnabled = true
              proguardFiles(getDefaultProguardFile(/* name = */ "proguard-android-optimize.txt"))
          }
      }
  ```

  `strata-dagger-gradle-test/project/app-android/src/release/AndroidManifest.xml` — новый:
  ```xml
  <?xml version="1.0" encoding="utf-8"?>
  <manifest xmlns:android="http://schemas.android.com/apk/res/android">
      <!-- Точка входа нужна релизу: R8 удаляет всё, до чего из неё не дойти. В общем манифесте её нет: тест удаляет класс
           LaunchActivity между отладочными сборками. -->
      <application android:name="user.app.SearchApplication">
          <activity
              android:name="user.app.LaunchActivity"
              android:exported="true" />
      </application>
  </manifest>
  ```

  `strata-dagger-gradle-test/project/app-android/src/main/kotlin/user/app/SearchApplication.kt` — новый:
  ```kotlin
  package user.app

  import android.app.Application
  import io.github.nakulov.strata.dagger.activity.ActivityFactories
  import io.github.nakulov.strata.dagger.activity.InjectedApplication

  // Из манифеста релиза R8 приходит сюда, а отсюда — в граф: без Application экраны никто не использует.
  internal class SearchApplication :
      Application(),
      InjectedApplication {

      override val activityFactories: ActivityFactories by lazy {
          DaggerAppComponent.create()
              .getActivityFactories()
      }
  }
  ```

  `strata-dagger-gradle-test/project/app-android/src/main/kotlin/user/app/AppComponent.kt` — целиком:
  ```kotlin
  package user.app

  import dagger.Component
  import io.github.nakulov.strata.dagger.activity.ActivityFactories
  import io.github.nakulov.strata.dagger.app.StrataApp
  import io.github.nakulov.strata.dagger.stack.MainStack
  import io.github.nakulov.strata.dagger.stack.StackFactory
  import user.shared.SuggestStack

  @StrataApp
  @Component(modules = [StrataAppModule::class])
  internal interface AppComponent {

      fun getMainStack(): StackFactory<MainStack>

      fun getSuggestStack(): StackFactory<SuggestStack>

      fun getActivityFactories(): ActivityFactories
  }
  ```

  `UserProject.kt` — константы, перед `ROUTE_PREFIX`:
  ```kotlin
  private const val RELEASE_MINIFY = ":app-android:minifyReleaseWithR8"
  private const val MAPPING_PATH = "app-android/build/outputs/mapping/release/mapping.txt"
  private const val MAPPING_ARROW = " -> "
  ```
  `UserProject.kt` — функции, перед комментарием «Путь папки убран: она у каждого запуска своя.»:
  ```kotlin
      // Собирает релиз с R8 и возвращает имена классов classes в нём — из карты R8. Удалённого класса в списке нет.
      fun findReleaseNames(classes: List<String>): List<String> {
          createRunner(listOf(RELEASE_MINIFY)).build()
          val lines = directory.resolve(MAPPING_PATH)
              .readLines()
          return classes.flatMap { name -> findMappedNames(lines, prefix = name + MAPPING_ARROW) }
      }

      // Строка класса в карте: `исходное имя -> имя в релизе:`.
      private fun findMappedNames(lines: List<String>, prefix: String): List<String> {
          return lines.filter { line -> line.startsWith(prefix) }
              .map { line -> line.removeSurrounding(prefix, suffix = ":") }
      }
  ```

  `UserProjectSpec.kt` — после первого `withGivens`, перед комментарием «Перед каждым случаем с Activity проект собирается без ошибки»:
  ```kotlin
      // Своих правил R8 у проекта нет: имена держат правила, опубликованные вместе с библиотекой.
      given(name = "релиз с R8") {
          `when` {
              val names = project.findReleaseNames(makeNamedClasses())
              then {
                  names shouldBe makeNamedClasses()
              }
          }
      }
  ```

  `UserProjectSpecData.kt` — вместо комментария и константы `APP_COMPONENT_PLACE`:
  ```kotlin
  // Компоненты с @StrataApp, desktop и Android: на них стоят сообщения о подключённых модулях.
  private const val APP_COMPONENT_PLACE = "user/app/AppComponent.kt:11"
  private const val ANDROID_COMPONENT_PLACE = "user/app/AppComponent.kt:12"
  ```
  `UserProjectSpecData.kt` — перед `makeProfileBuild()`:
  ```kotlin
  // Классы, на именах которых держится библиотека: маршрут, стек и фича. По одному на каждое правило R8.
  fun makeNamedClasses(): List<String> {
      return listOf(
          "user.search.SearchRoute",
          "io.github.nakulov.strata.dagger.stack.MainStack",
          "user.shared.feature.plain.PlainFeature",
      )
  }
  ```
  `UserProjectSpecData.kt` — `makeUnusedActivityViewModel()`:
  ```kotlin
  fun makeUnusedActivityViewModel(): List<String> {
      return listOf(element = "$ANDROID_COMPONENT_PLACE: LaunchViewModel $VIEW_MODEL_ADVICE")
  }
  ```
- [x] 2. Запустить `./gradlew :strata-dagger-gradle-test:test --tests '*UserProjectSpec*'` — падает один случай, «релиз с R8»: вместо трёх полных имён пришли короткие, например `p60`, `wt`, `d10` (сами буквы могут быть другими)
- [x] 3. Минимальный код: правила R8 и их публикация

  `strata-dagger/consumer-rules.pro` — новый:
  ```proguard
  # Ошибка об экране из чужого стека ищет маршрут по полному имени и называет стеки (MissingRoute). Без правил R8
  # переименует их, и в релизе ошибка назовёт не ту причину.
  -keepnames class * implements io.github.nakulov.strata.navigation.Route
  -keepnames class * implements io.github.nakulov.strata.dagger.stack.Stack
  ```

  `strata-screen/consumer-rules.pro` — новый:
  ```proguard
  # Ключ сохранения фичи — полное имя её класса (FeatureStorage). Без правила R8 сливает фичи в один класс, а имена
  # меняет от сборки к сборке: после обновления приложения сохранённое состояние не нашлось бы.
  -keepnames class * extends io.github.nakulov.strata.core.Feature
  ```

  `strata-dagger/build.gradle.kts` — в блоке `extensions.configure<KotlinMultiplatformAndroidLibraryTarget>`, после `withJava()`:
  ```kotlin
          optimization {
              consumerKeepRules.publish = true
              consumerKeepRules.file(/* path = */ "consumer-rules.pro")
          }
  ```

  `strata-screen/build.gradle.kts` — импорт первой строкой файла, за ним пустая строка:
  ```kotlin
  import com.android.build.api.dsl.KotlinMultiplatformAndroidLibraryTarget
  ```
  и первым в блоке `kotlin`, перед `sourceSets`:
  ```kotlin
      extensions.configure<KotlinMultiplatformAndroidLibraryTarget> {
          optimization {
              consumerKeepRules.publish = true
              consumerKeepRules.file(/* path = */ "consumer-rules.pro")
          }
      }
  ```
- [x] 4. Запустить `./gradlew :strata-dagger-gradle-test:test --tests '*UserProjectSpec*'` — `BUILD SUCCESSFUL`
- [x] 5. Проверить, что тест держит каждое правило. По очереди убрать строку `-keepnames` для `Route`, для `Stack`, для `Feature`. Каждый раз запустить команду шага 4: падает «релиз с R8», не своё имя — соответственно у `SearchRoute`, `MainStack`, `PlainFeature`. Вернуть все три строки
- [x] 6. Запустить `./gradlew :strata-dagger-gradle-test:check :strata-dagger:check :strata-screen:check --parallel` — `BUILD SUCCESSFUL`
- [x] 7. Коммит — тест, правила и сборка вместе

### Задача 2: Магазин собирает релиз с R8
- Изменить: `sample/dagger/app-android/build.gradle.kts:7` — релиз с R8 и отладочной подписью

Тест: не применим — в модуле только сборка; имена в релизе проверяет случай «релиз с R8» из задачи 1.

- [x] 1. `sample/dagger/app-android/build.gradle.kts` — между `plugins { … }` и `dependencies { … }`:
  ```kotlin
  android {
      buildTypes {
          // Релиз — как у пользователя: с R8. Своих правил нет: понадобились — их не хватает в библиотеке.
          release {
              isMinifyEnabled = true
              proguardFiles(getDefaultProguardFile(/* name = */ "proguard-android-optimize.txt"))
              // Отладочный ключ: релиз ставится на устройство без своего хранилища ключей.
              signingConfig = signingConfigs.getByName(/* name = */ "debug")
          }
      }
  }
  ```
- [x] 2. Запустить `./gradlew :sample:dagger:app-android:assembleRelease` — `BUILD SUCCESSFUL`, есть `sample/dagger/app-android/build/outputs/apk/release/app-android-release.apk`
- [x] 3. Запустить `grep "PaymentStack " sample/dagger/app-android/build/outputs/mapping/release/mapping.txt` — слева и справа от стрелки одно имя `io.github.nakulov.strata.sample.dagger.payment.PaymentStack`
- [x] 4. Запустить `./gradlew :sample:dagger:app-android:check` — `BUILD SUCCESSFUL`
- [x] 5. Коммит

### Задача 3: README ведёт от подключения до релиза
- Изменить: `strata-dagger/README.md` — плагины Kotlin, первый экран целиком, api-модуль контракта, Activity без своего состояния, релизная сборка
- Изменить: `strata-screen/README.md` — ссылка на Dagger, навигация из фичи, имя фичи в релизе
- Изменить: `README.md:61` — как поставить релиз магазина

Тест: не применим — документация; код примеров собран при плане.

- [x] 1. `strata-dagger/README.md` — удалить строку `> **В разработке.** Модуль ещё меняется: подключай его, только чтобы попробовать.` и пустую строку после неё
- [x] 2. `strata-dagger/README.md`, «Подключение» — первыми пунктами списка, перед «Плагины работают в Kotlin Multiplatform…»:
  ```markdown
  - Модулю экранов нужны ещё два плагина Kotlin, версия у них — как у самого Kotlin: `org.jetbrains.kotlin.plugin.compose`
    для View и `org.jetbrains.kotlin.plugin.serialization` для маршрутов и `Saver`. Приложению нужен первый, если View его
    Activity лежит в нём.
  - Библиотеку UI, например `org.jetbrains.compose.foundation:foundation`, модуль подключает сам.
  ```
- [x] 3. `strata-dagger/README.md` — новый раздел между «Подключение» и «Экран»:
  ````markdown
  ## Первый экран целиком

  Строка поиска, которая помнит введённое. Фича:

  ```kotlin
  import io.github.nakulov.strata.core.Feature
  import io.github.nakulov.strata.core.Reducer
  import io.github.nakulov.strata.core.action.Action
  import io.github.nakulov.strata.core.action.Wish
  import io.github.nakulov.strata.core.actor.Actor
  import io.github.nakulov.strata.core.actor.PassThroughHandler
  import io.github.nakulov.strata.screen.news.NoNavigation
  import javax.inject.Inject

  data class SearchState(
      val query: String = "",
  )

  sealed interface SearchAction : Action {

      data class ChangeQuery(
          val query: String,
      ) : SearchAction, Wish
  }

  class SearchActor
  @Inject constructor() : Actor<SearchAction, SearchState, SearchAction>() {

      init {
          handle<SearchAction.ChangeQuery>(PassThroughHandler())
      }
  }

  object SearchReducer : Reducer<SearchState, SearchAction> {

      override fun reduce(state: SearchState, effect: SearchAction): SearchState {
          return when (effect) {
              is SearchAction.ChangeQuery -> state.copy(query = effect.query)
          }
      }
  }

  class SearchFeature
  @Inject constructor(
      actor: SearchActor,
  ) : Feature<SearchAction, SearchState, SearchAction, NoNavigation>(
      initialState = SearchState(),
      actor = actor,
      reducer = SearchReducer,
  )
  ```

  Маршрут, ViewModel, View и объявление:

  ```kotlin
  import androidx.compose.foundation.text.BasicTextField
  import androidx.compose.runtime.Composable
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
  import kotlinx.serialization.SerialName
  import kotlinx.serialization.Serializable
  import javax.inject.Inject

  @Serializable
  @SerialName("search")
  data object SearchRoute : Route

  data class SearchViewState(
      val query: String,
  ) : ViewState

  interface SearchActions : ViewActions {

      fun changeQuery(query: String)
  }

  class SearchViewModel
  @Inject constructor(
      private val search: SearchFeature,
  ) : StrataViewModel<SearchViewState, NoEvents, SearchActions, NoNavigationRouter>(
      features = listOf(search),
      eventClass = NoEvents::class,
  ), SearchActions {

      override val viewState = viewStateOf(search) { state -> SearchViewState(query = state.query) }

      override val actions: SearchActions
          get() = this

      override fun changeQuery(query: String) {
          search.accept(SearchAction.ChangeQuery(query))
      }
  }

  class SearchView
  @Inject constructor() : StrataView<SearchViewState, NoEvents, SearchActions>() {

      @Composable
      override fun Content(state: SearchViewState, actions: SearchActions) {
          BasicTextField(value = state.query, onValueChange = { query -> actions.changeQuery(query) })
      }
  }

  @ScreenEntry
  internal val searchEntry = createScreenEntry<SearchRoute, SearchView, SearchViewModel>()
  ```

  - `accept` и `viewStateOf` — функции-расширения: без импорта компилятор их не найдёт.
  - Фиче без News тип News всё равно нужен — `NoNavigation`.
  - Что умеет каждая часть — в [strata-core](../strata-core/README.md) и [strata-screen](../strata-screen/README.md).

  Дальше экрану нужны [компонент приложения](#компонент-приложения) и [Activity](#activity).
  ````
- [x] 4. `strata-dagger/README.md`, «Контракты» — после строки «Модуль, который открывает экран, получает `SearchContract` через `@Inject` и о модуле экрана не знает.»:
  ````markdown

  Поэтому интерфейс контракта лежит в отдельном api-модуле. Плагин Strata ему не нужен, только навигация:

  ```kotlin
  dependencies {
      api("io.github.nakulov.strata:strata-navigation:<версия>")
  }
  ```

  ```kotlin
  import io.github.nakulov.strata.navigation.contract.ScreenContract

  fun interface SearchContract : ScreenContract<Unit>
  ```
  ````
  и последним пунктом списка раздела:
  ```markdown
  - Маршрут контракта без параметра — `search.createRoute()`. Это функция-расширение из
    `io.github.nakulov.strata.navigation.contract`: без импорта компилятор пишет «No value passed for parameter 'input'».
  ```
- [x] 5. `strata-dagger/README.md`, «Activity» — в конец раздела, перед «Маршрут в другую Activity»:
  ````markdown
  Activity, у которой нет своего состояния, только показывает стек. View и ViewModel ей всё равно нужны:

  ```kotlin
  import androidx.compose.runtime.Composable
  import androidx.compose.ui.Modifier
  import io.github.nakulov.strata.dagger.activity.ActivityEntry
  import io.github.nakulov.strata.dagger.activity.InjectedActivity
  import io.github.nakulov.strata.navigation.Route
  import io.github.nakulov.strata.screen.news.NoEvents
  import io.github.nakulov.strata.screen.news.NoNavigationRouter
  import io.github.nakulov.strata.screen.view.NoActions
  import io.github.nakulov.strata.screen.view.StackSlot
  import io.github.nakulov.strata.screen.view.StrataView
  import io.github.nakulov.strata.screen.view.ViewState
  import io.github.nakulov.strata.screen.viewmodel.StrataViewModel
  import kotlinx.coroutines.flow.MutableStateFlow
  import kotlinx.coroutines.flow.StateFlow
  import javax.inject.Inject

  data object LaunchViewState : ViewState

  class LaunchViewModel
  @Inject constructor() : StrataViewModel<LaunchViewState, NoEvents, NoActions, NoNavigationRouter>(
      features = emptyList(),
      eventClass = NoEvents::class,
  ) {

      override val viewState: StateFlow<LaunchViewState> = MutableStateFlow(LaunchViewState)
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
- [x] 6. `strata-dagger/README.md` — новый раздел между «Граф в тесте» и «Ошибки сборки»:
  ````markdown
  ## Релизная сборка

  R8 включается как в любом Android-приложении. Правила для Strata писать не нужно: они приходят вместе с библиотекой.

  ```kotlin
  android {
      buildTypes {
          release {
              isMinifyEnabled = true
              proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"))
          }
      }
  }
  ```

  Маршруты, стеки и фичи сохраняют в релизе свои имена: по ним ошибка называет экран и стек, а фича находит сохранённое
  состояние. Остальные классы R8 переименовывает, поэтому ViewModel и Router в логах релиза — под короткими именами.

  Проект отключает правила библиотек — добавь эти три в свой файл правил:

  ```proguard
  -keepnames class * implements io.github.nakulov.strata.navigation.Route
  -keepnames class * implements io.github.nakulov.strata.dagger.stack.Stack
  -keepnames class * extends io.github.nakulov.strata.core.Feature
  ```
  ````
- [x] 7. `strata-screen/README.md` — после первого абзаца, перед «ViewModel»:
  ```markdown
  Проект на Dagger — начни с [strata-dagger](../strata-dagger/README.md): части экрана, которые здесь создаются руками, там
  создаёт Dagger.
  ```
- [x] 8. `strata-screen/README.md`, «News» — между списком получателей и абзацем «Фича с News разных получателей…»:
  ````markdown
  Переход из фичи. `Open` — и действие, и Effect: `data class Open(val id: Long) : SearchAction, SearchEffect, Wish`,
  обработчик у него готовый — `handle<SearchAction.Open>(PassThroughHandler())`. Навигацию отправляет `preProcessor`:

  ```kotlin
  class SearchFeature(
      actor: SearchActor,
  ) : Feature<SearchAction, SearchState, SearchEffect, SearchNavigation>(
      initialState = SearchState(),
      actor = actor,
      reducer = SearchReducer,
      preProcessor = createReactions {
          on<SearchAction.Open> { open, _ -> out(SearchNavigation.OpenItem(open.id)) }
      },
  )
  ```
  ````
- [x] 9. `strata-screen/README.md`, «Сохранение» — вторым абзацем раздела:
  ```markdown
  Имя класса фичи R8 в релизе не меняет: правило приходит вместе с библиотекой. Переименуешь или перенесёшь класс сам —
  сохранённое под прежним ключом состояние не найдётся, и фича начнёт с начального.
  ```
- [x] 10. `README.md`, «Магазин на Dagger» — после пункта `- Android — ./gradlew :sample:dagger:app-android:installDebug…`:
  ```markdown
  - Android, релиз с R8 — `./gradlew :sample:dagger:app-android:installRelease`. Подписан отладочным ключом, поэтому
    ставится поверх отладочного
  ```
- [x] 11. Коммит

### Приёмка
- [x] Запустить `./gradlew build` — `BUILD SUCCESSFUL`
- [x] Запустить `./gradlew publishToMavenLocal` — `BUILD SUCCESSFUL`
- [x] Запустить `./gradlew :sample:dagger:app-android:assembleRelease -Pstrata.useArtifacts` — `BUILD SUCCESSFUL`: правила пришли из опубликованных артефактов
- [x] Семь ручных проверок релиза на `Device34` — «Технические детали», «Ручные проверки релиза»; до слияния, проверяет человек — ✋ вручную: не автоматизируется, проверяет человек
- [x] Повторный проход по исправленным местам README — «Технические детали», «Повторный проход по README»; до слияния, запускает человек — ✋ вручную: не автоматизируется, проверяет человек
- [x] В выводе `git diff origin/dev --name-only` нет `*.api`, `sample/app-android/` и `strata-*/src/`, кроме `strata-dagger-gradle-test/src/test/`
- [x] В `strata-dagger/README.md` нет «В разработке», ссылки на новые разделы открываются
- [x] Критерии цели из «Обзора» — по пунктам — ✋ вручную: первые три выполнены; проверки на `Device34` и проход по README проверяет человек

## Открыто
- Нет

## После завершения
- Сверить критерии готовности эпика #10: #278 — последняя его подзадача
