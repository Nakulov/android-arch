package user.app

import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner

// Владелец стека вместо окна: приложение ничего не показывает.
class AppOwner : ViewModelStoreOwner {

    override val viewModelStore = ViewModelStore()
}
