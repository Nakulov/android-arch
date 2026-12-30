import com.android.build.api.dsl.KotlinMultiplatformAndroidLibraryTarget

plugins {
    alias(libs.plugins.strata.library)
    alias(libs.plugins.strata.compose)
    alias(libs.plugins.strata.ksp)
    // Тесты объявляют маршруты (@Serializable).
    alias(libs.plugins.strata.serialization)
}

kotlin {
    extensions.configure<KotlinMultiplatformAndroidLibraryTarget> {
        // Dagger создаёт фабрики на Java: без этого цель Android их не скомпилирует.
        withJava()
        optimization {
            consumerKeepRules.publish = true
            consumerKeepRules.file(/* path = */ "consumer-rules.pro")
        }
    }
    sourceSets {
        commonMain.dependencies {
            api(projects.strataScreen)
            api(libs.dagger)
        }
        // UI-тесты Compose — только на десктопе: Android host-тестам нужен Robolectric.
        getByName(/* name = */ "desktopTest").dependencies {
            implementation(projects.strataNavigationTest)
            implementation(libs.kotlinx.coroutines.test)
            // Настоящий Main: у тестового Main.immediate не отличается от Main.
            implementation(libs.kotlinx.coroutines.swing)
            implementation(libs.compose.foundation)
            implementation(libs.compose.ui.test)
            implementation(compose.desktop.currentOs)
        }
        getByName(/* name = */ "androidHostTest").dependencies {
            implementation(libs.kotlinx.coroutines.test)
        }
    }
}

// Dagger запускается в самой библиотеке: фабрики её классов публикуются вместе с ней. Иначе каждый модуль с
// @Component создал бы их заново, и приложение с двумя такими модулями не собралось бы — класс повторяется.
dependencies {
    add(/* configurationName = */ "kspDesktop", libs.dagger.compiler)
    add(/* configurationName = */ "kspAndroid", libs.dagger.compiler)
    // Экран по объявлению, как у пользователя: этот процессор приносит и Dagger.
    add(/* configurationName = */ "kspDesktopTest", projects.strataDaggerKsp)
}

// Классы самого Android. Берут тесты strata-dagger-ksp: без плагина Android им негде взять android.jar.
val androidSdkClasses = configurations.consumable(/* name = */ "androidSdkClasses")
val androidJar = androidComponents.sdkComponents
    .bootClasspath
    .map { files -> files.first() }
artifacts.add(androidSdkClasses.name, androidJar)

// Порог — замер (KT-TEST-7): поднимается, не снижается.
standards {
    coverageMinBound = 100
}

kover {
    reports {
        filters {
            excludes {
                // Код создаёт Dagger: его проверяет сам Dagger.
                classes(
                    "io.github.nakulov.strata.dagger.*_*Factory",
                    "io.github.nakulov.strata.dagger.*_*Factory\$*",
                )
                // Точка входа Android: Activity создаёт система, а Robolectric в проекте нет. Поиск графа и хранение
                // частей проверяют GetActivityFactoriesSpec и ActivityFactoriesSpec.
                classes(
                    "io.github.nakulov.strata.dagger.activity.InjectedActivity",
                    "io.github.nakulov.strata.dagger.activity.InjectedActivity\$*",
                )
            }
        }
    }
}
