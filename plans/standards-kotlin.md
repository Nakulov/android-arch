# detekt и покрытие в сборке Strata

**Цель:** `./gradlew check` в сборке и CI проверяет `strata-*` и sample-десктоп detekt с правилами банка и порогом покрытия Kover через плагин `standards.kotlin` v1.3.0.
**Архитектура:** плагин стандарта — в каталоге версий и `apply false` в корне, как Kotlin и AGP (одна копия классов); `strata.library` и `strata.sample.desktop` применяют его по id; порог `coverageMinBound` задаёт каждый модуль. CI читает GitHub Packages токеном из секрета `GPR_KEY`.
**Стек:** Gradle 9 (Kotlin DSL, JDK 21), Kotlin 2.5.0 Multiplatform, AGP 9.5.3, `standards.kotlin` 1.3.0 (detekt, ktlint, Kover), GitHub Actions.

---

## Ограничения
- Не трогать: `sample/app-android/**`, `StrataSampleAndroidPlugin.kt` — `standards.kotlin` не поддерживает `com.android.application` (журнал груминга, пункт 3/5).
- Не коммитить пустой бейзлайн detekt (`detekt-baseline-*.xml`) — банк `docs/code-style/kotlin/README.md:48`: пустой удаляется.
- Публикация в `release.yml` (`ORG_GRADLE_PROJECT_GitHubPackages*`) остаётся на `github.token` — публикуем в свой репозиторий (пункт 4/5).
- PR из форка: секреты в CI пусты — `build` упадёт на разрешении `standards.kotlin`; форков у репозитория нет, в задачу не входит.
- Gradle — на JDK 21: плагин собран под JVM 21 (README стандарта, «Плагин Gradle `standards.kotlin`»); `gradle/gradle-daemon-jvm.properties` и CI (`build.yml:19-21`) это уже дают.
<!-- Упёрся в ограничение — остановись, новый круг обсуждения с пользователем. -->

## Обзор
- Что реализуется: подключение `standards.kotlin` v1.3.0 к библиотечным модулям (`strata.library`) и sample-десктопу (`strata.sample.desktop`), порог покрытия в каждом модуле, токен GitHub Packages в CI из секрета.
- Какую проблему решает, что даёт: сейчас `check` проверяет только сборку, тесты и дамп API — нарушения правил банка ловит только ревью. После задачи их ловит сборка локально и в CI, до кода #3–#10.
- Как встраивается: плагин стандарта применяется плагинами `build-logic` по id, как KMP и AGP; `check` получает `detektMain<Цель>` и `koverVerify` от самого плагина.
- Критерии цели:
  - `./gradlew check` — `BUILD SUCCESSFUL`;
  - `./gradlew check --dry-run`: у `:strata-core` — `detektMainDesktop`, `detektMainAndroid`, `koverVerify`; у `:sample:app-desktop` — `detektMain`, `detektTest`, `koverVerify`; простого `detekt` нет ни у одного;
  - нарушение в `strata-core/src/androidMain` роняет `check` на `detektMainAndroid`;
  - `:strata-core:detektBaselineMainAndroid` создаёт `detekt-baseline-mainAndroid.xml`, а не `detekt-baseline-main.xml`;
  - CI `check` зелёный с `gpr.key` из секрета `GPR_KEY`;
  - README «Настройка токена»: токен нужен и для `standards.kotlin`.

## Контекст
- Задействованные файлы:
  - `gradle/libs.versions.toml` — версии и плагины, `[plugins]` — строки 21-32;
  - `build.gradle.kts:3-10` — плагины `apply false` на classpath корня;
  - `settings.gradle.kts:1-8` — `pluginManagement`, репозитории плагинов; образец репозитория GitHub Packages с `content` — `settings.gradle.kts:31-42`;
  - `build-logic/convention/src/main/kotlin/io/github/nakulov/strata/buildlogic/StrataLibraryPlugin.kt:14-22` — применение плагинов библиотечного модуля;
  - `build-logic/convention/src/main/kotlin/io/github/nakulov/strata/buildlogic/StrataSampleDesktopPlugin.kt:16-27` — применение плагинов десктоп-sample;
  - `build-logic/convention/src/main/kotlin/io/github/nakulov/strata/buildlogic/KotlinMultiplatform.kt:19-28` — цели `jvm("desktop")` и Android KMP-библиотеки;
  - `strata-core/build.gradle.kts` — модуль без исходников;
  - `sample/app-desktop/build.gradle.kts`, `sample/app-desktop/src/main/kotlin/io/github/nakulov/strata/sample/app/desktop/Main.kt` — точка входа `main()` с `application { }`;
  - `.github/workflows/build.yml:23-30`, `.github/workflows/release.yml:45-52` — `gpr.key` из `GITHUB_TOKEN`;
  - `README.md:6-21` — «Настройка токена», «Сборка».
- Паттерны: плагины `build-logic` применяют чужие плагины по id через `target.pluginManager.apply(<константа>)`, классы плагинов — на classpath корня (`build.gradle.kts:1-2`, `build-logic/convention/build.gradle.kts:6`).
- Зависимости: `standards.kotlin` 1.3.0 (Nakulov/engineering-standards, тег `v1.3.0`): `StandardsKotlinPlugin` подключается через `withPlugin` к `org.jetbrains.kotlin.jvm` и `org.jetbrains.kotlin.multiplatform`; в KMP `check` зависит от `detekt<Компиляция><Цель>` целей JVM и Android, бейзлайн — `detekt-baseline-<компиляция><Цель>.xml` (`MultiplatformTargets.kt`); без `standards { coverageMinBound }` — `GradleException` в `afterEvaluate` (`FindMissingSetup.kt`). Публикация: маркер — группа `standards.kotlin`, плагин и правила detekt — `io.github.nakulov.standards` (`gradle-plugin/conventions/build.gradle.kts` стандарта).

## Структура файлов
Подключает плагин стандарта к сборке:
- Изменить: `gradle/libs.versions.toml:7`, `:32` — версия `standards` и плагин `standards-kotlin`
- Изменить: `build.gradle.kts:1-10` — `standards.kotlin` на classpath корня (`apply false`)
- Изменить: `settings.gradle.kts:3-7` — репозиторий GitHub Packages стандарта в `pluginManagement`

Проверяет библиотечные модули:
- Изменить: `build-logic/convention/src/main/kotlin/io/github/nakulov/strata/buildlogic/StrataLibraryPlugin.kt:6-22` — применяет `standards.kotlin`
- Изменить: `strata-core/build.gradle.kts` — порог покрытия модуля

Проверяет sample-десктоп:
- Изменить: `build-logic/convention/src/main/kotlin/io/github/nakulov/strata/buildlogic/StrataSampleDesktopPlugin.kt:8-27` — применяет `standards.kotlin`
- Изменить: `sample/app-desktop/build.gradle.kts` — порог покрытия и исключение точки входа из Kover

Даёт токен GitHub Packages:
- Изменить: `.github/workflows/build.yml:23-30` — `gpr.key` из секрета `GPR_KEY`
- Изменить: `.github/workflows/release.yml:45-52` — `gpr.key` из секрета `GPR_KEY`
- Изменить: `README.md:6-21` — токен нужен и для `standards.kotlin`, секрет CI

≈ 10 файлов → 1 PR.

## Прогресс
- `[x]` — сразу после завершения; ➕ — новая задача (только с согласия пользователя); ⚠️ — проблема или блокер.
- Отклонение от объёма — обнови план. Всё — не молча: сообщай пользователю.
- План синхронен с фактической работой.

## Обзор решения
- Подход и архитектура: из груминга (журнал `groom-21.md`, пункты 1/5–5/5). Подходы: из груминга — «`standards.kotlin` на classpath корня, порог в модуле, токен из секрета».
- Решения:
  - `standards.kotlin` — `apply false` в корне, применяется по id из `build-logic` — одна копия классов detekt, Kover и KGP на classpath (`build.gradle.kts:1-2`);
  - репозиторий стандарта — с `content { includeGroup }` на группы `standards.kotlin` и `io.github.nakulov.standards` — как KotestKit (`settings.gradle.kts:39-41`): другие плагины не ищутся в GitHub Packages, а плагин стандарта — не ищется в публичных репозиториях;
  - порог — в `build.gradle.kts` каждого модуля: модуль без порога падает на конфигурации — это напоминание для #3–#10;
  - `strata-core` без исходников — порог `100`: предположение для пустого модуля, замера нет — как Kover считает процент при нуле инструкций, проверяет шаг 4 задачи 2; первый код в #3 должен быть покрыт полностью или порог пересматривается с пользователем — см. «Открыто»;
  - sample-десктоп: точка входа исключена из Kover по точным именам — `MainKt`, лямбды `MainKt$*`, `ComposableSingletons$MainKt` (как в KT-TEST-7, без шаблона, который молча исключил бы будущий `FooMainKt`): `application { }` держит поток до закрытия окна, тест её не вызовет; остального кода нет — порог `100`, то же предположение, проверяет шаг 4 задачи 3;
  - CI — classic PAT `read:packages` в секрете `GPR_KEY` (README стандарта: «из секрета репозитория с токеном `read:packages`»); логин — `github.actor` (для GitHub Packages решает токен — предполагаю); CI падает с 401 на PR другого автора — логин владельца токена во второй секрет `GPR_USER`, решение — с пользователем.
- Как вписывается в систему: `./gradlew build` в CI уже включает `check` — отдельный шаг не нужен.
- Обратная совместимость: не нужна — меняется только сборка, публичный API не трогается.
- Запасной: два блока PR (PR 1 — подключение, `strata-core` и CI; PR 2 — sample-десктоп) — переходим, если detekt найдёт нарушения в `Main.kt` и объём превысит 10 файлов.
- Отклонено:
  - `implementation` плагина в `build-logic` — вторая копия классов: detekt и Kover в другом classloader, чем KGP, риск двух копий KGP;
  - общий порог в `strata.library` — равен худшему модулю, хорошо покрытый модуль теряет покрытие незаметно;
  - не подключать sample до поддержки обоих видов приложений — код, который уже можно проверить, остаётся без detekt;
  - `GITHUB_TOKEN` с доступом в настройках пакета — расходится с README стандарта, доступ Maven-реестра привязан к репозиторию (предполагаю).

## Технические детали
- Структуры данных и изменения: новых типов нет; `standards { coverageMinBound = Int }` — расширение `StandardsExtension` плагина стандарта, его аксессор генерируется в модулях, где плагин применён через `plugins { }` (транзитивно через `strata.library` / `strata.sample.desktop`).
- Параметры и форматы: версия `1.3.0`; секрет `GPR_KEY` — classic PAT с `read:packages`; бейзлайн KMP — `detekt-baseline-mainAndroid.xml`, `detekt-baseline-mainDesktop.xml`, `detekt-baseline-testDesktop.xml` (не коммитятся, пока пустые).
- Поток обработки: настройка модуля → `StrataLibraryPlugin` применяет KMP, AGP, `standards.kotlin` → `withPlugin(kotlin.multiplatform)` подключает detekt и Kover, `check` зависит от `detektMain<Цель>`, Kover ставит `koverVerify` → `afterEvaluate` проверяет цель JVM и порог.

## Состав работ
**Шаги реализации** (в этой кодовой базе):
- PR 1: сборка и CI проверяют Strata detekt и порогом покрытия стандарта
  - [x] Задача 1: плагин `standards.kotlin` доступен сборке
  - [x] Задача 2: `strata-core` под detekt и Kover
  - [ ] Задача 3: sample-десктоп под detekt и Kover
  - [ ] Задача 4: токен GitHub Packages из секрета в CI и README
  - [ ] Приёмка

**После завершения** (внешнее, без чекбоксов):
- секрет `GPR_KEY` в репозитории — пользователь, до проверки CI на PR;
- комментарий в Nakulov/engineering-standards#424 со ссылкой на PR #21 и результатом ручного критерия.

## PR 1: сборка и CI проверяют Strata detekt и порогом покрытия стандарта
**Объём:** каталог версий, корневые `build.gradle.kts` и `settings.gradle.kts`, `StrataLibraryPlugin.kt`, `StrataSampleDesktopPlugin.kt`, `strata-core/build.gradle.kts`, `sample/app-desktop/build.gradle.kts`, `build.yml`, `release.yml`, `README.md`; ≈ 10 файлов

### Задача 1: плагин `standards.kotlin` доступен сборке
- Изменить: `gradle/libs.versions.toml:7`, `:32` — версия и плагин
- Изменить: `build.gradle.kts:1-10` — `apply false`
- Изменить: `settings.gradle.kts:3-7` — репозиторий стандарта

Тест: не применим — настройка сборки без логики; проверка — разрешение плагина при настройке (`apply false` скачивает маркер и плагин).
Проверки языка: `./gradlew check` в этой задаче не меняется — плагин ещё не применён ни к одному модулю.

- [x] 1. `gradle/libs.versions.toml`: после строки `androidx-activity = "1.13.0"` (`:7`) добавить версию, в конец `[plugins]` перед комментарием плагинов `build-logic` (`:29`) — плагин:
  ```toml
  [versions]
  # Последние стабильные на 2026-12-12; совместимость Kotlin ↔ AGP ↔ Gradle проверена сборкой (#2).
  kotlin = "2.5.0"
  agp = "9.5.3"
  kotestkit = "2.3.1"
  compose-multiplatform = "1.13.0"
  androidx-activity = "1.13.0"
  standards = "1.3.0"
  ```
  ```toml
  compose-multiplatform = { id = "org.jetbrains.compose", version.ref = "compose-multiplatform" }
  standards-kotlin = { id = "standards.kotlin", version.ref = "standards" }

  # Плагины build-logic: версии нет — их даёт includeBuild("build-logic").
  ```
- [x] 2. `build.gradle.kts` целиком:
  ```kotlin
  // Плагины build-logic подключают Kotlin, AGP, Compose и standards.kotlin по id: их классы должны быть на classpath
  // корня, иначе каждый модуль загрузит свою копию плагина.
  plugins {
      alias(libs.plugins.kotlin.multiplatform) apply false
      alias(libs.plugins.android.kotlin.multiplatform.library) apply false
      alias(libs.plugins.android.application) apply false
      alias(libs.plugins.kotlin.jvm) apply false
      alias(libs.plugins.kotlin.compose) apply false
      alias(libs.plugins.compose.multiplatform) apply false
      alias(libs.plugins.standards.kotlin) apply false
  }
  ```
- [x] 3. `settings.gradle.kts`: блок `pluginManagement` (`:1-8`) целиком:
  ```kotlin
  pluginManagement {
      includeBuild(/* rootProject = */ "build-logic")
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
  }
  ```
- [x] 4. Запустить `./gradlew help` — `BUILD SUCCESSFUL`; падение — ошибка разрешения плагина `standards.kotlin` (401 или нет учётных данных — нет `gpr.user`/`gpr.key` в `~/.gradle/gradle.properties`; «not found» — нет репозитория в `pluginManagement`).
- [x] 5. Запустить `./gradlew check` — `BUILD SUCCESSFUL` (сборка как до задачи).
- [x] 6. Коммит «Плагин standards.kotlin доступен сборке» — три файла.

### Задача 2: `strata-core` под detekt и Kover
- Изменить: `build-logic/convention/src/main/kotlin/io/github/nakulov/strata/buildlogic/StrataLibraryPlugin.kt:6-22` — применяет `standards.kotlin`
- Изменить: `strata-core/build.gradle.kts` — порог покрытия

Тест: не применим — плагин `build-logic` без своей логики (применение плагина по id), тестов `build-logic` в проекте нет; проверка — граф и прогон `check` модуля. Плагин и порог — в одной задаче: плагин без порога роняет настройку модуля (`FindMissingSetup.kt` стандарта).

- [x] 1. `StrataLibraryPlugin.kt` целиком:
  ```kotlin
  package io.github.nakulov.strata.buildlogic

  import org.gradle.api.Plugin
  import org.gradle.api.Project

  private const val KOTLIN_MULTIPLATFORM_PLUGIN = "org.jetbrains.kotlin.multiplatform"
  private const val ANDROID_LIBRARY_PLUGIN = "com.android.kotlin.multiplatform.library"
  private const val STANDARDS_PLUGIN = "standards.kotlin"

  /**
   * Плагин библиотечного модуля `strata-*`: KMP-цели Android и десктоп, контроль публичного API, публикация,
   * detekt и порог покрытия стандарта. Порог `standards { coverageMinBound }` задаёт модуль.
   */
  class StrataLibraryPlugin : Plugin<Project> {

      override fun apply(target: Project) {
          target.pluginManager
              .apply(KOTLIN_MULTIPLATFORM_PLUGIN)
          target.pluginManager
              .apply(ANDROID_LIBRARY_PLUGIN)
          target.pluginManager
              .apply(STANDARDS_PLUGIN)
          target.configureKotlinMultiplatform()
          target.configurePublicApi()
          target.configurePublishing()
      }
  }
  ```
- [x] 2. `strata-core/build.gradle.kts` целиком:
  ```kotlin
  plugins {
      alias(libs.plugins.strata.library)
  }

  // Исходников пока нет: замерять нечего, порог — 100 (KT-TEST-7).
  standards {
      coverageMinBound = 100
  }
  ```
- [x] 3. Запустить `./gradlew :strata-core:check --dry-run` — в выводе строки `:strata-core:detektMainDesktop SKIPPED`, `:strata-core:detektMainAndroid SKIPPED`, `:strata-core:koverVerify SKIPPED`; строки `:strata-core:detekt SKIPPED` нет. Падение `standards.kotlin: задайте порог покрытия` — шаг 2 не применился.
- [x] 4. Запустить `./gradlew :strata-core:check` — `BUILD SUCCESSFUL`. Падает `koverVerify` на пустом модуле (порог 100 не принят) — ⚠️ остановиться: значение порога пустого модуля решает пользователь (груминг, пункт 2/5).
- [x] 5. Проверить `git status --short` — файлов `strata-core/detekt-baseline-*.xml` нет.
- [x] 6. Коммит «strata-core проверяется detekt и порогом покрытия» — два файла.

### Задача 3: sample-десктоп под detekt и Kover
- Изменить: `build-logic/convention/src/main/kotlin/io/github/nakulov/strata/buildlogic/StrataSampleDesktopPlugin.kt:8-27` — применяет `standards.kotlin`
- Изменить: `sample/app-desktop/build.gradle.kts` — порог и исключение точки входа

Тест: не применим — как в задаче 2; проверка — граф и прогон `check` модуля.

- [ ] 1. `StrataSampleDesktopPlugin.kt` целиком:
  ```kotlin
  package io.github.nakulov.strata.buildlogic

  import org.gradle.api.Plugin
  import org.gradle.api.Project
  import org.gradle.kotlin.dsl.configure
  import org.jetbrains.kotlin.gradle.dsl.KotlinJvmProjectExtension

  private const val KOTLIN_JVM_PLUGIN = "org.jetbrains.kotlin.jvm"
  private const val COMPOSE_MULTIPLATFORM_PLUGIN = "org.jetbrains.compose"
  private const val STANDARDS_PLUGIN = "standards.kotlin"

  /**
   * Плагин десктоп-приложения sample: Kotlin JVM, Compose Desktop, detekt и порог покрытия стандарта;
   * главный класс задаёт модуль в `compose.desktop`, порог — в `standards { coverageMinBound }`.
   */
  class StrataSampleDesktopPlugin : Plugin<Project> {

      override fun apply(target: Project) {
          target.pluginManager
              .apply(KOTLIN_JVM_PLUGIN)
          target.pluginManager
              .apply(COMPOSE_MULTIPLATFORM_PLUGIN)
          target.pluginManager
              .apply(STANDARDS_PLUGIN)
          target.applyComposeCompiler()
          target.extensions
              .configure<KotlinJvmProjectExtension> {
                  jvmToolchain(StrataBuild.JVM_VERSION)
              }
          target.substituteStrataArtifacts()
      }
  }
  ```
- [ ] 2. `sample/app-desktop/build.gradle.kts` целиком:
  ```kotlin
  plugins {
      alias(libs.plugins.strata.sample.desktop)
  }

  dependencies {
      implementation(projects.strataCore)
      implementation(compose.desktop.currentOs)
      implementation(libs.compose.foundation)
  }

  compose.desktop {
      application {
          mainClass = "io.github.nakulov.strata.sample.app.desktop.MainKt"
      }
  }

  // Кроме точки входа кода нет: замерять нечего, порог — 100 (KT-TEST-7).
  standards {
      coverageMinBound = 100
  }

  kover {
      reports {
          filters {
              excludes {
                  // Точка входа: application { } держит поток до закрытия окна, в тестах её не вызвать.
                  classes(
                      "io.github.nakulov.strata.sample.app.desktop.MainKt",
                      "io.github.nakulov.strata.sample.app.desktop.MainKt\$*",
                      "io.github.nakulov.strata.sample.app.desktop.ComposableSingletons\$MainKt",
                  )
              }
          }
      }
  }
  ```
- [ ] 3. Запустить `./gradlew :sample:app-desktop:check --dry-run` — строки `:sample:app-desktop:detektMain SKIPPED`, `:sample:app-desktop:detektTest SKIPPED`, `:sample:app-desktop:koverVerify SKIPPED`; строки `:sample:app-desktop:detekt SKIPPED` нет.
- [ ] 4. Запустить `./gradlew :sample:app-desktop:check` — `BUILD SUCCESSFUL`. Падает `koverVerify` — в `build/reports/kover/html` найти неисключённый класс точки входа: другое имя класса Compose — поправить список `classes(…)` и сообщить пользователю; падает при нуле классов (порог 100 не принят) — ⚠️ остановиться, как в задаче 2. Падает `detektMain` на `Main.kt` — ⚠️ остановиться: исправление по правилу — одиннадцатый файл, переход на запасной вариант (два блока) решает пользователь.
- [ ] 5. Проверить `git status --short` — файлов `sample/app-desktop/detekt-baseline-*.xml` нет.
- [ ] 6. Коммит «sample-десктоп проверяется detekt и порогом покрытия» — два файла.

### Задача 4: токен GitHub Packages из секрета в CI и README
- Изменить: `.github/workflows/build.yml:23-30` — `gpr.key` из `secrets.GPR_KEY`
- Изменить: `.github/workflows/release.yml:45-52` — `gpr.key` из `secrets.GPR_KEY`
- Изменить: `README.md:6-21` — токен для `standards.kotlin`, секрет CI

Тест: не применим — YAML и текст без логики проекта; проверка — CI на PR (Приёмка), секрет создаёт пользователь.
Проверки языка: не применимы — нет Kotlin.

- [ ] 1. `.github/workflows/build.yml`, шаг «Учётные данные GitHub Packages» (`:23-30`):
  ```yaml
        - name: Учётные данные GitHub Packages
          # KotestKit и standards.kotlin — в GitHub Packages других репозиториев: их читает classic-токен
          # с read:packages из секрета GPR_KEY (README стандарта). На чистом раннере ~/.gradle ещё нет.
          run: |
            mkdir -p ~/.gradle
            printf 'gpr.user=%s\ngpr.key=%s\n' "$GPR_USER" "$GPR_KEY" >> ~/.gradle/gradle.properties
          env:
            GPR_USER: ${{ github.actor }}
            GPR_KEY: ${{ secrets.GPR_KEY }}
  ```
- [ ] 2. `.github/workflows/release.yml`, шаг «Учётные данные GitHub Packages» (`:45-52`); шаг «Публикация» не меняется — `github.token`:
  ```yaml
        # Проектное: KotestKit и standards.kotlin — из GitHub Packages других репозиториев, токен — из секрета GPR_KEY.
        # На чистом раннере ~/.gradle ещё нет.
        - name: Учётные данные GitHub Packages
          run: |
            mkdir -p ~/.gradle
            printf 'gpr.user=%s\ngpr.key=%s\n' "$GPR_USER" "$GPR_KEY" >> ~/.gradle/gradle.properties
          env:
            GPR_USER: ${{ github.actor }}
            GPR_KEY: ${{ secrets.GPR_KEY }}
  ```
- [ ] 3. `README.md`, разделы «Настройка токена» и «Сборка» (`:6-21`):
  ````markdown
  ## Настройка токена

  Сборка скачивает из GitHub Packages KotestKit и плагин проверок `standards.kotlin` (detekt и порог покрытия), а GitHub
  Packages отдаёт пакеты только по токену.

  1. Создай classic-токен GitHub с правом `read:packages`.
  2. Добавь в `~/.gradle/gradle.properties`:
     ```properties
     gpr.user=<логин GitHub>
     gpr.key=<токен>
     ```

  В CI тот же токен — секрет репозитория `GPR_KEY`.

  ## Сборка

  - `./gradlew build` — сборка и проверки всех модулей: тесты, detekt, порог покрытия, дамп публичного API.
  - `./gradlew :<модуль>:updateLegacyAbi` — обновить дамп API после изменения публичного API модуля.
  - `./gradlew publishToMavenLocal` — публикация в `~/.m2` версией `0.0.0-SNAPSHOT`.
  ````
- [ ] 4. Проверить `git diff .github` — меняются только строки `GPR_KEY` и комментарии шагов; `ORG_GRADLE_PROJECT_GitHubPackagesPassword: ${{ github.token }}` на месте.
- [ ] 5. Коммит «Токен GitHub Packages в CI — из секрета GPR_KEY» — три файла.

### Приёмка
- [ ] Запустить `./gradlew check` — `BUILD SUCCESSFUL`
- [ ] Запустить `./gradlew check --dry-run` — задачи из «Критериев цели» у `:strata-core` и `:sample:app-desktop`, простого `detekt` нет; у `:sample:app-android` задач detekt нет
- [ ] Крайний случай — нарушение в Android-исходниках: создать `strata-core/src/androidMain/kotlin/io/github/nakulov/strata/core/Probe.kt` с текстом `package io.github.nakulov.strata.core` и строкой `import java.io.*`; `./gradlew :strata-core:check` — падает на `:strata-core:detektMainAndroid` с `WildcardImport`; файл удалить, `git status --short` — пусто
- [ ] Крайний случай — бейзлайн цели: `./gradlew :strata-core:detektBaselineMainAndroid` — создан `strata-core/detekt-baseline-mainAndroid.xml`, `detekt-baseline-main.xml` нет; файл удалить (пустой не коммитится, банк `README.md:48`)
- [ ] CI `build` на PR зелёный с `gpr.key` из `GPR_KEY` (секрет создан пользователем — «Открыто»); 401 — ⚠️ остановиться: логин владельца токена во второй секрет `GPR_USER` («Обзор решения»), решает пользователь
- [ ] Последний блок: критерии цели из «Обзора» — по пунктам
- [ ] Документация: `README.md` — «Настройка токена» и «Сборка» (задача 4)

## Открыто
- Секрет `GPR_KEY` (classic PAT `read:packages`) в репозитории — пользователь — до проверки CI на PR.
- Порог `strata-core` = 100 до первого кода: в #3 первый код покрывается полностью или начальный замер с кодом согласуется заново — пользователь — до плана #3.

## После завершения
- Ручная проверка: секрет `GPR_KEY` создан (Settings → Secrets and variables → Actions); CI `build` на PR зелёный.
- Комментарий в Nakulov/engineering-standards#424: ссылка на PR #21; KMP-модуль `strata-core` проходит `check`, `detektMainAndroid` ловит нарушение в `androidMain`, `detektBaselineMainAndroid` создаёт `detekt-baseline-mainAndroid.xml`.
