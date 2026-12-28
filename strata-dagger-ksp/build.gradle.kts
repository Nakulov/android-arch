import io.github.nakulov.strata.buildlogic.android.ExtractAarClasses
import org.gradle.api.artifacts.type.ArtifactTypeDefinition.ARTIFACT_TYPE_ATTRIBUTE
import org.gradle.api.artifacts.type.ArtifactTypeDefinition.JAR_TYPE
import org.jetbrains.kotlin.gradle.dsl.abi.ExperimentalAbiValidation
import org.jetbrains.kotlin.gradle.plugin.KotlinPlatformType

plugins {
    alias(libs.plugins.strata.jvm.library)
}

kotlin {
    // Публикуется и подключается потребителем: публичный API под контролем, как у strata.library.
    @OptIn(ExperimentalAbiValidation::class)
    abiValidation()
}

tasks.check {
    dependsOn("checkLegacyAbi")
}

// Классы strata-dagger для Android: объявления Activity есть только там, а тесты идут на JVM.
val androidClasses = configurations.create(/* name = */ "androidClasses") {
    isCanBeConsumed = false
    attributes {
        attribute(Usage.USAGE_ATTRIBUTE, objects.named(Usage.JAVA_RUNTIME))
        attribute(KotlinPlatformType.attribute, KotlinPlatformType.androidJvm)
        attribute(
            TargetJvmEnvironment.TARGET_JVM_ENVIRONMENT_ATTRIBUTE,
            objects.named(TargetJvmEnvironment.ANDROID),
        )
    }
}
val androidSdkClasses = configurations.create(/* name = */ "androidSdkClasses") {
    isCanBeConsumed = false
}

dependencies {
    implementation(libs.ksp.api)
    implementation(libs.kotlinpoet.ksp)
    implementation(libs.dagger)
    // Созданный код — вход Dagger: потребитель подключает один strata-dagger-ksp, KSP находит оба процессора.
    implementation(libs.dagger.compiler)

    // Процессор ищет классы по полным именам: тесты на настоящей strata-dagger падают, если класс переименован.
    testImplementation(projects.strataDagger)
    testImplementation(libs.kctfork.ksp)
    testImplementation(libs.compose.compiler.plugin)
    androidClasses(projects.strataDagger)
    androidSdkClasses(project(path = ":strata-dagger", configuration = "androidSdkClasses"))
    registerTransform(ExtractAarClasses::class) {
        from.attribute(ARTIFACT_TYPE_ATTRIBUTE, /* value = */ "aar")
        to.attribute(ARTIFACT_TYPE_ATTRIBUTE, JAR_TYPE)
    }
}

tasks.test {
    val libraryJars = androidClasses.incoming
        .artifactView { attributes { attribute(ARTIFACT_TYPE_ATTRIBUTE, JAR_TYPE) } }
        .files
    val androidClasspath = files(libraryJars, androidSdkClasses)
    inputs.files(androidClasspath)
        .withPropertyName(/* propertyName = */ "androidClasspath")
        .withNormalizer(ClasspathNormalizer::class)
    // Путь к классам известен только перед запуском: сначала их собирает strata-dagger.
    jvmArgumentProviders.add(
        CommandLineArgumentProvider { listOf("-Dstrata.androidClasspath=${androidClasspath.asPath}") },
    )
}

// Порог — замер (KT-TEST-7): поднимается, не снижается.
standards {
    coverageMinBound = 100
}

kover {
    currentProject {
        instrumentation {
            // Тесты запускают компилятор Kotlin внутри JVM: с инструментированием он падает с ClassCastException.
            excludedClasses.add("org.jetbrains.kotlin.*")
        }
    }
}
