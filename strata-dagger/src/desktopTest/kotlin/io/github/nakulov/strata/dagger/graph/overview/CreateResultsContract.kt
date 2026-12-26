package io.github.nakulov.strata.dagger.graph.overview

import io.github.nakulov.strata.dagger.contract.ContractEntry
import io.github.nakulov.strata.dagger.fixture.SearchRoute

@ContractEntry
internal fun createResultsContract(): ResultsContract {
    return ResultsContract { query -> SearchRoute.Results(query = query) }
}
