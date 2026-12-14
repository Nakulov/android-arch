import io.github.nakulov.strata.buildlogic.publishing.substituteStrataArtifacts

// Модуль-пример sample/*: KMP-модуль Strata (strata.multiplatform) с Compose (strata.compose), без публикации и
// контроля API. С -Pstrata.useArtifacts пример собирается на опубликованных strata-*.
plugins {
    id(/* id = */ "strata.multiplatform")
    id(/* id = */ "strata.compose")
}

substituteStrataArtifacts()
