package io.github.nakulov.strata.dagger.ksp.activity

import com.squareup.kotlinpoet.ClassName
import com.squareup.kotlinpoet.TypeName

// Activity с @ActivityEntry: всё, что нужно для созданного кода. Дальше чтения типы KSP не идут.
internal data class ActivityEntryModel(
    val activity: ClassName,
    val stack: ClassName,
    val view: TypeName,
    val viewModel: ClassName,
    val router: TypeName,
    // Модули Dagger, которые пользователь подключил только к этой Activity.
    val modules: List<ClassName>,
    // null — createParams не переопределена: данных у Activity нет.
    val params: TypeName? = null,
)
