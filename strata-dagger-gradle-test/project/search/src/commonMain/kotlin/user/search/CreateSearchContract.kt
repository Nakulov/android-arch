package user.search

import io.github.nakulov.strata.dagger.contract.ContractEntry
import user.search.api.SearchContract

@ContractEntry
internal fun createSearchContract(): SearchContract {
    return SearchContract { _ -> SearchRoute }
}
