package io.github.nakulov.strata.sample.dagger.catalog

import io.github.nakulov.strata.dagger.contract.ContractEntry
import io.github.nakulov.strata.sample.dagger.catalog.api.CatalogContract
import io.github.nakulov.strata.sample.dagger.catalog.main.router.CatalogRoute

// В граф приложения контракт попадает сам, а получает его модуль, который открывает каталог.
@ContractEntry
internal fun createCatalogContract(): CatalogContract {
    return CatalogContract { _ -> CatalogRoute }
}
