import com.android.build.api.dsl.KotlinMultiplatformAndroidLibraryTarget
import io.github.nakulov.strata.buildlogic.config.StrataBuild
import io.github.nakulov.strata.buildlogic.config.createNamespace
import io.github.nakulov.strata.buildlogic.config.libs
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
            // Неподменённый вызов Android API в тесте падает: Android API — только за internal-обёрткой,
            // тест мокает обёртку.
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
