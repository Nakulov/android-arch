import org.jetbrains.kotlin.gradle.dsl.abi.ExperimentalAbiValidation
import java.util.Properties

plugins {
    `java-gradle-plugin`
    alias(libs.plugins.strata.jvm)
    alias(libs.plugins.strata.publishing)
}

// -Pversion доходит сюда сам, а gradle.properties корня — нет: у отдельной сборки свои свойства.
if (version == Project.DEFAULT_VERSION) {
    val propertiesFile = layout.projectDirectory
        .file(/* path = */ "../gradle.properties")
    val rootProperties = providers.fileContents(propertiesFile)
        .asText
        .map { text ->
            val properties = Properties()
            properties.load(text.reader())
            properties
        }
    version = rootProperties.get()
        .getProperty(/* key = */ "version")
}

kotlin {
    explicitApi()
    // Плагин подключает потребитель: публичный API под контролем, как у strata.library.
    @OptIn(ExperimentalAbiValidation::class)
    abiValidation()
}

java {
    withSourcesJar()
}

tasks.check {
    dependsOn("checkLegacyAbi")
}

gradlePlugin {
    plugins {
        create(/* name = */ "strataDagger") {
            id = "io.github.nakulov.strata.dagger"
            implementationClass = "io.github.nakulov.strata.dagger.gradle.StrataDaggerPlugin"
        }
        create(/* name = */ "strataDaggerApp") {
            id = "io.github.nakulov.strata.dagger.app"
            implementationClass = "io.github.nakulov.strata.dagger.gradle.StrataDaggerAppPlugin"
        }
    }
}

// Плагин подключает strata-dagger и процессор своей версии: он узнаёт её из этого файла.
val pluginVersion = version.toString()
val versionDirectory: Provider<Directory> = layout.buildDirectory
    .dir(/* path = */ "generated/version")
val writeVersion = tasks.register<WriteProperties>(/* name = */ "writeVersion") {
    destinationFile = versionDirectory.map { directory ->
        directory.file(/* path = */ "strata-dagger-gradle.properties")
    }
    property(/* name = */ "version", pluginVersion)
}

sourceSets.main {
    resources.srcDir(files(versionDirectory).builtBy(writeVersion))
}

dependencies {
    // KSP приносит плагин: пользователь его не подключает.
    implementation(libs.ksp.gradle.plugin)
    // Kotlin и Android-плагин даёт проект пользователя.
    compileOnly(libs.kotlin.gradle.plugin)
    compileOnly(libs.android.gradle.plugin)

    testImplementation(libs.kotlin.gradle.plugin)
    testImplementation(libs.android.gradle.plugin)
}

// Порог — замер (KT-TEST-7): поднимается, не снижается.
standards {
    coverageMinBound = 100
}
