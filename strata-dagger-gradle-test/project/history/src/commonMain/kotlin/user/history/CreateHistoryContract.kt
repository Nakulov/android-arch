package user.history

import io.github.nakulov.strata.dagger.contract.ContractEntry
import user.history.api.HistoryContract

@ContractEntry
internal fun createHistoryContract(): HistoryContract {
    return HistoryContract { _ -> HistoryRoute }
}
