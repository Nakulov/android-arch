import com.android.build.api.dsl.KotlinMultiplatformAndroidLibraryTarget
import dev.detekt.gradle.Detekt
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

// Соглашения ядра Strata проверяются на самих модулях и sample.
dependencies {
    detektPlugins(project(path = ":strata-detekt"))
}

// Правила проекта поверх стандарта: имена @Composable с заглавной и тестовые source set'ы KMP
// (`commonTest`, `desktopTest`), которые не попадают под маску `**/test/**` стандарта.
detekt {
    config.from(rootProject.file(/* path = */ "detekt-project.yml"))
}

// detekt складывает commonMain и платформенный набор в один модуль и считает верные пары expect/actual
// ошибками компилятора: https://github.com/detekt/detekt/issues/9602. Файлы с actual он не проверяет, поэтому
// в них — только вызов, без логики. Исправят в detekt — удали блок.
tasks.withType<Detekt>()
    .configureEach {
        exclude("**/*.desktop.kt", "**/*.android.kt")
    }
