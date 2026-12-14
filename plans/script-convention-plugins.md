# Convention-плагины сборки скриптами

**Цель:** переписать пять convention-плагинов `strata.*` из классов `Plugin<Project>` в скриптовые плагины `*.gradle.kts`.
**Архитектура:** плоские скрипты в `build-logic/convention/src/main/kotlin/` без `package` — id равен имени файла. Чужие плагины (Kotlin, AGP, Compose, serialization, standards.kotlin) кладёт на classpath сам `build-logic` через маркеры в `implementation`, скрипты подключают их `plugins { id(...) }`, корневой `apply false` удаляется. Каталог в скриптах — типизированный `LibrariesForLibs`; в Kotlin остаётся только логика: `Namespace.kt`, `ArtifactSubstitution.kt`, `StrataBuild.kt`, `Libs.kt`.
**Стек:** Gradle 9.9.4, `kotlin-dsl` (precompiled script plugins), KGP 2.5.0, AGP 9.5.3, Compose Multiplatform 1.13.0, standards.kotlin 1.3.0 (detekt 2.0.0-alpha.6).

---

## Ограничения
- Не трогать: `strata-*/build.gradle.kts`, `sample/*/build.gradle.kts` — модули подключают плагины `alias(libs.plugins.strata.*)`, id не меняются (груминг, п.4).
- Не трогать: записи `strata-*` в `gradle/libs.versions.toml:63-67` — связь «имя скрипта — id в каталоге» держится на совпадении строк. Из toml удаляются только `android-gradle-plugin` и `kotlin-gradle-plugin` (строки 21–22): их заменяют маркеры (решение при плане).
- Тесты плагинов на Gradle TestKit — вне задачи (груминг, п.5): проверка — сборкой.
- PR сверх лимита 10 файлов (≈ 20, половина — удаления) — решение пользователя на этапе 2.

## Обзор
- Что реализуется: скрипты `strata.library`, `strata.compose`, `strata.serialization`, `strata.sample.android`, `strata.sample.desktop` вместо пяти классов и пяти из девяти вспомогательных файлов.
- Какую проблему решает, что даёт: связи плагинов видны в `plugins { id(...) }`, настройка — типизированным DSL (`kotlin { }`, `detekt { }`, `publishing { }`, `android { }`) прямо в скрипте; нет классов, регистрации и констант id.
- Как встраивается: `includeBuild("build-logic")` в `settings.gradle.kts:2` уже отдаёт плагины модулям; `kotlin-dsl` сам регистрирует скрипт как плагин с id по имени файла.
- Критерии цели:
  - `./gradlew build` зелёный (detekt, покрытие, `checkLegacyAbi`, `explicitApi`);
  - `./gradlew publishToMavenLocal` зелёный;
  - POM и состав публикации `strata-*` в `~/.m2` до и после совпадают;
  - `./gradlew :sample:app-desktop:build :sample:app-android:assembleDebug -Pstrata.useArtifacts` после `publishToMavenLocal` зелёный;
  - в выводе `./gradlew build` нет предупреждения KGP «loaded multiple times»;
  - в `build-logic` нет `Plugin<Project>` и блока `gradlePlugin`.

## Контекст
- Задействованные файлы:
  - `build-logic/convention/build.gradle.kts` — `compileOnly` Kotlin/AGP/detekt, `gradlePlugin { register(...) }` на 5 плагинов
  - `build-logic/settings.gradle.kts` — репозитории и каталог `libs` из `../gradle/libs.versions.toml`
  - `build-logic/convention/src/main/kotlin/io/github/nakulov/strata/buildlogic/*.kt` — 5 классов плагинов и 9 вспомогательных файлов (5 удаляются, 4 остаются)
  - `build.gradle.kts` — только блок `apply false` на 8 плагинов
  - `settings.gradle.kts:1-23` — `includeBuild("build-logic")`, репозиторий GitHub Packages для standards.kotlin с `gpr.*`
  - `.github/workflows/build.yml:28` — `gpr.*` пишутся в `~/.gradle/gradle.properties`: их видит и включённая сборка `build-logic`
- Паттерны: скриптовые плагины как в jisho `settings-plugin`; образец `build-logic` расходится с банком в `register(/* name = */ …)` и цепочках — пишем по банку (KT-FUN-4, KT-FMT-2).
- Зависимости: маркер плагина `<id>:<id>.gradle.plugin:<версия>` тянет сам плагин; `standards.kotlin` применяет detekt; класс `DetektExtension` для `detekt { }` — из `libs.detekt.gradle.plugin`.

## Структура файлов
- Изменить: `build-logic/settings.gradle.kts:2-6` — репозиторий GitHub Packages для standards.kotlin
- Изменить: `build-logic/convention/build.gradle.kts` — маркеры плагинов и классы каталога в `implementation`, блок `gradlePlugin` удаляется
- Удалить: `build.gradle.kts` — в нём только `apply false`, плагины даёт `build-logic`
- Изменить: `gradle/libs.versions.toml:21-22` — удалить `android-gradle-plugin` и `kotlin-gradle-plugin`: их заменяют маркеры
- Изменить: `build-logic/convention/src/main/kotlin/io/github/nakulov/strata/buildlogic/Libs.kt` — `Project.libs` типа `LibrariesForLibs`; вход: `internal val Project.libs: LibrariesForLibs`
- Создать: `build-logic/convention/src/main/kotlin/strata.compose.gradle.kts` — Compose в библиотечном модуле
- Создать: `build-logic/convention/src/main/kotlin/strata.serialization.gradle.kts` — компилятор kotlinx.serialization
- Создать: `build-logic/convention/src/main/kotlin/strata.library.gradle.kts` — библиотечный модуль `strata-*`
- Создать: `build-logic/convention/src/main/kotlin/strata.sample.android.gradle.kts` — Android-приложение sample
- Создать: `build-logic/convention/src/main/kotlin/strata.sample.desktop.gradle.kts` — десктоп-приложение sample
- Изменить (временно, удаляется в задаче 4): `build-logic/convention/src/main/kotlin/io/github/nakulov/strata/buildlogic/StrataSampleDesktopPlugin.kt:13,31-32` — `libs.kotestkit` вместо `findLibrary`: `Libs.kt` меняет тип в задаче 3
- Удалить (`build-logic/convention/src/main/kotlin/io/github/nakulov/strata/buildlogic/`): `StrataComposePlugin.kt`, `StrataSerializationPlugin.kt`, `StrataLibraryPlugin.kt`, `StrataSampleAndroidPlugin.kt`, `StrataSampleDesktopPlugin.kt`, `KotlinMultiplatform.kt`, `PublicApi.kt`, `Publishing.kt`, `Detekt.kt`, `ComposeCompiler.kt`
- Без изменений: `Namespace.kt`, `ArtifactSubstitution.kt`, `StrataBuild.kt` — скрипты импортируют их `internal`-декларации (тот же модуль `convention`)

## Прогресс
- `[x]` — сразу после завершения; ➕ — новая задача (только с согласия пользователя); ⚠️ — проблема или блокер.
- Отклонение от объёма — обнови план. Всё — не молча: сообщай пользователю.
- План синхронен с фактической работой.

## Обзор решения
- Подход и архитектура: из груминга — плоские скрипты по нынешним id, плагины через `implementation`, типизированный каталог.
- Решения:
  - маркеры плагинов строятся из `libs.plugins.*` функцией `toMarker()` в `convention/build.gradle.kts` — один способ для всех 8 плагинов, версии из одного каталога, без новых записей в toml; ставшие лишними `android-gradle-plugin` и `kotlin-gradle-plugin` удаляются;
  - переход по одному плагину за задачу: классы и скрипты уживаются, после каждой задачи сборка зелёная;
  - строка detekt и `useJUnitPlatform()` дублируются в `strata.library` и `strata.sample.desktop` — осознанно (груминг, п.3);
  - `id(...)` и `uri(...)` — Java-методы: литерал с комментарием `/* имя = */` (KT-FUN-4).
- Как вписывается в систему: модули не меняются — `alias(libs.plugins.strata.*)` находит скрипт по id.
- Обратная совместимость: не нужна — id и публикуемые артефакты прежние, меняется только устройство `build-logic`.
- Запасной: `Libs.kt` со строками `findLibrary` — переходим, если `LibrariesForLibs` не загружается в скриптах (ошибка класса каталога при сборке модуля).
- Отклонено:
  - `apply false` в корне как страховка — риск нескольких копий KGP не подтверждён, jisho работает без него;
  - `pluginManager.apply` в скриптах — нет `plugins { }` и accessor'ов, цель не достигается;
  - `Libs.kt` со строками — опечатка в имени видна только при сборке модуля;
  - строка каталога в каждом скрипте, как в jisho, — то же плюс повтор имени каталога;
  - слои как в jisho — 4 лишних id без возможности сделать их внутренними;
  - скрипты, вызывающие `configureX()` — `detekt { }` не в скрипте, цель не достигнута;
  - `id("strata.*")` в модулях без каталога — смешение `alias`/`id` и повтор строк в 8 модулях.

## Технические детали
- Структуры данных и изменения: `Project.libs` меняет тип `VersionCatalog` → `LibrariesForLibs`; вызовы `findLibrary("kotestkit").get()` → `libs.kotestkit`.
- Параметры и форматы: маркер — `"${pluginId}:${pluginId}.gradle.plugin:${version.requiredVersion}"`; классы каталога — `libs.javaClass.superclass.protectionDomain.codeSource.location` (сгенерированный класс Gradle: может сломаться при обновлении Gradle — принятый риск груминга).
- Поток обработки: модуль `alias(libs.plugins.strata.library)` → id `strata.library` → скрипт из `build-logic` → `plugins { id("org.jetbrains.kotlin.multiplatform") … }` с classpath `build-logic` → настройка блоками DSL.
- `kotlin { }` в `strata.sample.android` — расширение `KotlinAndroidProjectExtension` встроенного в AGP 9 Kotlin; если accessor не сгенерирован (`Unresolved reference: kotlin`) — `extensions.configure<KotlinAndroidProjectExtension> { jvmToolchain(StrataBuild.JVM_VERSION) }` с импортом `org.jetbrains.kotlin.gradle.dsl.KotlinAndroidProjectExtension`.

## Состав работ
**Шаги реализации** (в этой кодовой базе):
- PR 1: convention-плагины — скрипты `*.gradle.kts`
  - [ ] Задача 1: Плагины на classpath из build-logic
  - [ ] Задача 2: strata.compose и strata.serialization скриптами
  - [ ] Задача 3: strata.library скриптом с типизированным каталогом
  - [ ] Задача 4: Плагины приложений sample скриптами
  - [ ] Приёмка

**После завершения** (внешнее, без чекбоксов):
- Сверка публикации `strata-*` в `~/.m2` до/после и сборка sample на артефактах — раздел «После завершения».

## PR 1: convention-плагины — скрипты `*.gradle.kts`
**Объём:** `build-logic/convention` — 5 скриптов, 10 удалённых `.kt`, `Libs.kt`, `build.gradle.kts`; `build-logic/settings.gradle.kts`; корневой `build.gradle.kts`; `gradle/libs.versions.toml`; ≈ 20 файлов

### Задача 1: Плагины на classpath из build-logic
- Изменить: `build-logic/settings.gradle.kts:2-6` — репозиторий GitHub Packages
- Изменить: `build-logic/convention/build.gradle.kts:5-10` — маркеры в `implementation` вместо `compileOnly`
- Удалить: `build.gradle.kts`
- Изменить: `gradle/libs.versions.toml:21-22` — удалить записи, которые заменили маркеры

- [ ] 1. Тест: не применим — поведение сборки без Gradle TestKit (вне задачи); проверка — сборка шага 3: классы плагинов подключают чужие плагины по id уже с classpath `build-logic`.
- [ ] 2. Код.
  `build-logic/settings.gradle.kts` — блок `repositories` (строки 2–6) целиком:
  ```kotlin
      repositories {
          google()
          mavenCentral()
          gradlePluginPortal()
          // standards.kotlin публикуется только в GitHub Packages: без gpr.user/gpr.key не скачать.
          maven {
              url = uri(/* path = */ "https://maven.pkg.github.com/Nakulov/engineering-standards")
              credentials {
                  username = providers.gradleProperty(/* propertyName = */ "gpr.user")
                      .orNull
                  password = providers.gradleProperty(/* propertyName = */ "gpr.key")
                      .orNull
              }
              // Маркер плагина — группа standards.kotlin, сам плагин и правила detekt — io.github.nakulov.standards.
              content {
                  includeGroup(/* group = */ "standards.kotlin")
                  includeGroup(/* group = */ "io.github.nakulov.standards")
              }
          }
      }
  ```
  `build-logic/convention/build.gradle.kts` — блок `dependencies` (строки 5–10) заменить, функцию — в конец файла (после `gradlePlugin`):
  ```kotlin
  dependencies {
      // Скрипты подключают плагины по id без версии: классы и версии даёт build-logic, а не корень сборки.
      implementation(libs.plugins.kotlin.multiplatform.toMarker())
      implementation(libs.plugins.kotlin.jvm.toMarker())
      implementation(libs.plugins.kotlin.compose.toMarker())
      implementation(libs.plugins.kotlin.serialization.toMarker())
      implementation(libs.plugins.android.kotlin.multiplatform.library.toMarker())
      implementation(libs.plugins.android.application.toMarker())
      implementation(libs.plugins.compose.multiplatform.toMarker())
      implementation(libs.plugins.standards.kotlin.toMarker())
      // detekt применяет standards.kotlin; класс DetektExtension нужен для `detekt { }` в скриптах.
      implementation(libs.detekt.gradle.plugin)
  }
  ```
  ```kotlin
  // Маркер `<id>:<id>.gradle.plugin` — артефакт, по которому Gradle находит плагин по id.
  fun Provider<PluginDependency>.toMarker(): Provider<String> = map { plugin ->
      "${plugin.pluginId}:${plugin.pluginId}.gradle.plugin:${plugin.version.requiredVersion}"
  }
  ```
  Корневой `build.gradle.kts` — удалить (`git rm build.gradle.kts`): в нём только `apply false`.
  `gradle/libs.versions.toml` — удалить строки 21–22, раздел `# Build logic` становится:
  ```toml
  # Build logic
  detekt-gradle-plugin = { module = "dev.detekt:detekt-gradle-plugin", version.ref = "detekt" }
  ```
- [ ] 3. Запустить `./gradlew build` — `BUILD SUCCESSFUL`; падение `Plugin [id: '…'] was not found` — маркер не на classpath `build-logic`.
- [ ] 4. Проверки языка: `./gradlew build` шага 3 включает `check` всех модулей (detekt, покрытие); `build-logic` под detekt стандарта не входит — `standards.kotlin` в нём не применён.
- [ ] 5. Коммит: «Плагины сборки на classpath из build-logic»

### Задача 2: strata.compose и strata.serialization скриптами
- Создать: `build-logic/convention/src/main/kotlin/strata.compose.gradle.kts` — Compose в библиотечном модуле
- Создать: `build-logic/convention/src/main/kotlin/strata.serialization.gradle.kts` — компилятор kotlinx.serialization
- Удалить: `StrataComposePlugin.kt`, `StrataSerializationPlugin.kt`
- Изменить: `build-logic/convention/build.gradle.kts:19-28` — удалить `register("strataCompose")` и `register("strataSerialization")`

- [ ] 1. Тест: не применим — как в задаче 1; проверка — сборка модулей с `alias(libs.plugins.strata.compose)` и `strata.serialization` (`strata-navigation`, `strata-screen`).
- [ ] 2. Код.
  `strata.compose.gradle.kts`:
  ```kotlin
  // Compose в библиотечном модуле: компилятор Compose и Compose Multiplatform. Подключается модулем, которому нужен Compose, —
  // strata.library Compose не включает.
  plugins {
      id(/* id = */ "org.jetbrains.kotlin.plugin.compose")
      id(/* id = */ "org.jetbrains.compose")
  }
  ```
  `strata.serialization.gradle.kts`:
  ```kotlin
  // Компилятор kotlinx.serialization (`@Serializable`). Зависимости библиотек сериализации модуль объявляет сам.
  plugins {
      id(/* id = */ "org.jetbrains.kotlin.plugin.serialization")
  }
  ```
  Удалить `StrataComposePlugin.kt`, `StrataSerializationPlugin.kt` и в `convention/build.gradle.kts` блоки `register(/* name = */ "strataCompose") { … }` и `register(/* name = */ "strataSerialization") { … }`. `ComposeCompiler.kt` остаётся до задачи 4 — его вызывают классы sample.
- [ ] 3. Запустить `./gradlew build` — `BUILD SUCCESSFUL`; падение `Plugin [id: 'strata.compose'] was not found` — имя скрипта расходится с id в каталоге.
- [ ] 4. Проверки языка — как в задаче 1, шаг 4.
- [ ] 5. Коммит: «strata.compose и strata.serialization — скриптами»

### Задача 3: strata.library скриптом с типизированным каталогом
- Создать: `build-logic/convention/src/main/kotlin/strata.library.gradle.kts` — библиотечный модуль `strata-*`
- Изменить: `Libs.kt` — `Project.libs` типа `LibrariesForLibs`
- Изменить: `StrataSampleDesktopPlugin.kt:13,31-32` — `libs.kotestkit` вместо `findLibrary` (класс удаляется в задаче 4)
- Изменить: `build-logic/convention/build.gradle.kts` — классы каталога в `implementation`, удалить `register("strataLibrary")`
- Удалить: `StrataLibraryPlugin.kt`, `KotlinMultiplatform.kt`, `PublicApi.kt`, `Publishing.kt`

- [ ] 1. Тест: не применим — как в задаче 1; проверка — `build` и `publishToMavenLocal` шесть модулей `strata-*`.
- [ ] 2. Код.
  `build-logic/convention/build.gradle.kts` — в конец блока `dependencies`:
  ```kotlin
      // Типизированный каталог в скриптах (`libs.kotestkit`): приём опирается на сгенерированный класс Gradle
      // и может сломаться при обновлении Gradle — опечатка в имени библиотеки зато видна при компиляции build-logic.
      val catalogClasses = libs.javaClass
          .superclass
          .protectionDomain
          .codeSource
          .location
      implementation(files(catalogClasses))
  ```
  и удалить блок `register(/* name = */ "strataLibrary") { … }`.

  `Libs.kt` целиком:
  ```kotlin
  package io.github.nakulov.strata.buildlogic

  import org.gradle.accessors.dm.LibrariesForLibs
  import org.gradle.api.Project
  import org.gradle.kotlin.dsl.the

  // Скриптовым плагинам Gradle не генерирует accessor `libs`, как build.gradle.kts модуля: каталог — по его типу.
  internal val Project.libs: LibrariesForLibs
      get() = the<LibrariesForLibs>()
  ```
  `StrataSampleDesktopPlugin.kt` — удалить `private const val KOTESTKIT = "kotestkit"` (строка 13), строки 31–32 заменить:
  ```kotlin
          target.dependencies
              .add(TEST_IMPLEMENTATION, target.libs.kotestkit)
  ```
  `strata.library.gradle.kts`:
  ```kotlin
  import com.android.build.api.dsl.KotlinMultiplatformAndroidLibraryTarget
  import io.github.nakulov.strata.buildlogic.StrataBuild
  import io.github.nakulov.strata.buildlogic.createNamespace
  import io.github.nakulov.strata.buildlogic.libs
  import org.jetbrains.kotlin.gradle.dsl.abi.ExperimentalAbiValidation

  // Библиотечный модуль strata-*: KMP-цели Android и десктоп, контроль публичного API, публикация,
  // detekt с правилами проекта (detekt-project.yml) и порог покрытия стандарта. Порог `standards { coverageMinBound }` задаёт модуль.
  plugins {
      id(/* id = */ "org.jetbrains.kotlin.multiplatform")
      id(/* id = */ "com.android.kotlin.multiplatform.library")
      id(/* id = */ "standards.kotlin")
      `maven-publish`
  }

  group = StrataBuild.GROUP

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
              // Неподменённый вызов Android API в тесте падает: заглушка — только явная (mockkStatic).
              isReturnDefaultValues = false
          }
      }
      explicitApi()
      // Валидация ABI в KGP экспериментальная; отдельный binary-compatibility-validator отклонён — развитие ушло в KGP.
      @OptIn(ExperimentalAbiValidation::class)
      abiValidation()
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

  tasks.check {
      dependsOn("checkLegacyAbi")
  }

  // Правила проекта поверх стандарта: имена @Composable с заглавной и тестовые source set'ы KMP
  // (`commonTest`, `desktopTest`), которые не попадают под маску `**/test/**` стандарта.
  detekt {
      config.from(rootProject.file(/* path = */ "detekt-project.yml"))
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
  Удалить `StrataLibraryPlugin.kt`, `KotlinMultiplatform.kt`, `PublicApi.kt`, `Publishing.kt`.
- [ ] 3. Запустить `./gradlew build publishToMavenLocal` — `BUILD SUCCESSFUL`; падение `Unresolved reference: kotestkit` или `LibrariesForLibs` не найден — классы каталога не на classpath (см. «Запасной»).
- [ ] 4. Проверки языка — как в задаче 1, шаг 4.
- [ ] 5. Коммит: «strata.library — скриптом, каталог libs типизирован»

### Задача 4: Плагины приложений sample скриптами
- Создать: `build-logic/convention/src/main/kotlin/strata.sample.android.gradle.kts` — Android-приложение sample
- Создать: `build-logic/convention/src/main/kotlin/strata.sample.desktop.gradle.kts` — десктоп-приложение sample
- Удалить: `StrataSampleAndroidPlugin.kt`, `StrataSampleDesktopPlugin.kt`, `Detekt.kt`, `ComposeCompiler.kt`
- Изменить: `build-logic/convention/build.gradle.kts` — удалить блок `gradlePlugin` целиком

- [ ] 1. Тест: не применим — как в задаче 1; проверка — сборка `:sample:app-android` и `:sample:app-desktop`.
- [ ] 2. Код.
  `strata.sample.android.gradle.kts`:
  ```kotlin
  import io.github.nakulov.strata.buildlogic.StrataBuild
  import io.github.nakulov.strata.buildlogic.createNamespace
  import io.github.nakulov.strata.buildlogic.substituteStrataArtifacts

  // Android-приложение sample с Compose: Kotlin встроен в AGP 9, отдельный плагин Kotlin не применяется.
  plugins {
      id(/* id = */ "com.android.application")
      id(/* id = */ "org.jetbrains.kotlin.plugin.compose")
  }

  android {
      namespace = createNamespace()
      compileSdk {
          version = release(StrataBuild.ANDROID_COMPILE_SDK) {
              minorApiLevel = StrataBuild.ANDROID_COMPILE_SDK_MINOR
          }
      }
      defaultConfig {
          applicationId = createNamespace()
          minSdk = StrataBuild.ANDROID_MIN_SDK
          targetSdk = StrataBuild.ANDROID_TARGET_SDK
      }
  }

  kotlin {
      jvmToolchain(StrataBuild.JVM_VERSION)
  }

  substituteStrataArtifacts()
  ```
  `strata.sample.desktop.gradle.kts`:
  ```kotlin
  import io.github.nakulov.strata.buildlogic.StrataBuild
  import io.github.nakulov.strata.buildlogic.libs
  import io.github.nakulov.strata.buildlogic.substituteStrataArtifacts

  // Десктоп-приложение sample: Kotlin JVM, Compose Desktop, detekt с правилами проекта, тесты Kotest на JUnit Platform
  // и порог покрытия стандарта; главный класс задаёт модуль в `compose.desktop`, порог — в `standards { coverageMinBound }`.
  plugins {
      id(/* id = */ "org.jetbrains.kotlin.jvm")
      id(/* id = */ "org.jetbrains.compose")
      id(/* id = */ "standards.kotlin")
      id(/* id = */ "org.jetbrains.kotlin.plugin.compose")
  }

  kotlin {
      jvmToolchain(StrataBuild.JVM_VERSION)
  }

  dependencies {
      testImplementation(libs.kotestkit)
  }

  tasks.withType<Test>()
      .configureEach {
          useJUnitPlatform()
      }

  // Правила проекта поверх стандарта — как в strata.library: имена @Composable с заглавной.
  detekt {
      config.from(rootProject.file(/* path = */ "detekt-project.yml"))
  }

  substituteStrataArtifacts()
  ```
  Удалить `StrataSampleAndroidPlugin.kt`, `StrataSampleDesktopPlugin.kt`, `Detekt.kt`, `ComposeCompiler.kt` и в `convention/build.gradle.kts` блок `gradlePlugin { … }` целиком. В `buildlogic/` остаются `ArtifactSubstitution.kt`, `Libs.kt`, `Namespace.kt`, `StrataBuild.kt`.
- [ ] 3. Запустить `./gradlew build` — `BUILD SUCCESSFUL`; падение `Unresolved reference: kotlin` в `strata.sample.android` — см. «Технические детали», замена на `extensions.configure<KotlinAndroidProjectExtension>`.
- [ ] 4. Проверки языка — как в задаче 1, шаг 4.
- [ ] 5. Коммит: «Плагины sample — скриптами, gradlePlugin удалён»

### Приёмка
- [ ] Запустить `./gradlew build publishToMavenLocal` — `BUILD SUCCESSFUL`
- [ ] Что даёт этот PR — проверено: `grep -rn "Plugin<Project>\|gradlePlugin" build-logic` — пусто; `ls build-logic/convention/src/main/kotlin` — пять `strata.*.gradle.kts` и папка `io`
- [ ] Крайние случаи обработаны: `./gradlew build --rerun-tasks` — в выводе нет «loaded multiple times»; `./gradlew :sample:app-desktop:build :sample:app-android:assembleDebug -Pstrata.useArtifacts` — `BUILD SUCCESSFUL`
- [ ] Последний блок: критерии цели из «Обзора» — по пунктам (POM — «После завершения»)

## Открыто
- —

## После завершения
- Ручная проверка публикации: на `dev` — `./gradlew publishToMavenLocal`, скопировать `~/.m2/repository/io/github/nakulov/strata` в сторону; на ветке задачи — снова `publishToMavenLocal`; `diff -r` копий по `*.pom` и списку файлов — без отличий (кроме меток времени).
