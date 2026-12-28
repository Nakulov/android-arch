import com.google.devtools.ksp.gradle.KspAATask
import dev.detekt.gradle.Detekt
import kotlinx.kover.gradle.plugin.dsl.KoverProjectExtension

// Код, созданный при сборке: его никто не правит, поэтому стандарт проверяет только написанный. Подключают strata.ksp
// и модули с плагином io.github.nakulov.strata.dagger.
tasks.withType<Detekt>()
    .configureEach {
        exclude { element ->
            val file = element.file
            "/build/generated/" in file.invariantSeparatorsPath
        }
    }

// Android lint читает папку созданного кода, но KSP не ждёт: без порядка он падает, если KSP в этот момент её
// переписывает.
tasks.matching { task ->
    task.name
        .startsWith(prefix = "lintAnalyze")
}
    .configureEach { mustRunAfter(tasks.withType<KspAATask>()) }

// Kover подключает standards.kotlin.
pluginManager.withPlugin(/* id = */ "org.jetbrains.kotlinx.kover") {
    extensions.configure<KoverProjectExtension> {
        currentProject {
            sources {
                // Java в модулях нет: её создаёт только Dagger.
                excludeJava = true
            }
        }
        reports {
            filters {
                excludes {
                    // Kotlin создаёт strata-dagger-ksp: имена — по объявлению экрана, по функции контракта, по стеку и
                    // по @StrataApp.
                    classes(
                        "*ContractModule",
                        "*ContractBindings",
                        "*EntryModule",
                        "*EntryModule\$*",
                        "*EntryBindings",
                        "*EntryBindings\$*",
                        "*EntryComponent",
                        "*EntryComponent\$*",
                        "*.StrataAppModule",
                        "*.StrataAppModule\$*",
                        "*StackComponent",
                        "*StackComponent\$*",
                        "*StackModules",
                        // Указатели на модули и классы: имя — из имени класса, пакет у всех один.
                        "io.github.nakulov.strata.dagger.index.*",
                    )
                }
            }
        }
    }
}
