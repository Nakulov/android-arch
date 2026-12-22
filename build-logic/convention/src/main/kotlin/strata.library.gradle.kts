import org.jetbrains.kotlin.gradle.dsl.abi.ExperimentalAbiValidation

// Библиотечный модуль strata-*: KMP-модуль Strata (strata.multiplatform), контроль публичного API и публикация
// (strata.publishing). KMP сам создаёт публикацию на каждую цель (strata-core-android, strata-core-desktop)
// и корневую с метаданными. Порог покрытия `standards { coverageMinBound }` задаёт модуль.
plugins {
    id(/* id = */ "strata.multiplatform")
    id(/* id = */ "strata.publishing")
}

kotlin {
    explicitApi()
    // Валидация ABI в KGP экспериментальная; отдельный binary-compatibility-validator отклонён — развитие ушло в KGP.
    @OptIn(ExperimentalAbiValidation::class)
    abiValidation()
}

tasks.check {
    dependsOn("checkLegacyAbi")
}
