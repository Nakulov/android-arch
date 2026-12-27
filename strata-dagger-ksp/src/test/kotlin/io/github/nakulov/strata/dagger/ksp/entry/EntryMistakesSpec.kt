package io.github.nakulov.strata.dagger.ksp.entry

import io.github.nakulov.kotestkit.TestOptions
import io.github.nakulov.kotestkit.case
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.kotestkit.withGivens
import io.github.nakulov.strata.dagger.ksp.SCREEN_CODE
import io.github.nakulov.strata.dagger.ksp.fixture.compileEntry
import io.github.nakulov.strata.dagger.ksp.fixture.compileWithLibrary
import io.github.nakulov.strata.dagger.ksp.makeCompiled
import io.kotest.core.spec.style.BehaviorSpec

class EntryMistakesSpec : BehaviorSpec({
    withGivens(
        nameFn = { case -> "объявление: ${case.arg1}" },
        case(
            arg1 = "private",
            arg2 = makePrivateEntry(),
            arg3 = makePrivateError(),
        ),
        case(
            arg1 = "стек private",
            arg2 = makePrivateStackEntry(),
            arg3 = makePrivateStackError(),
        ),
        case(
            arg1 = "у View другое состояние",
            arg2 = makeOtherStateEntry(),
            arg3 = makeOtherStateError(),
        ),
        case(
            arg1 = "у View другие события",
            arg2 = makeOtherEventEntry(),
            arg3 = makeOtherEventError(),
        ),
        case(
            arg1 = "у View другие действия",
            arg2 = makeOtherActionsEntry(),
            arg3 = makeOtherActionsError(),
        ),
        case(
            arg1 = "у View всё другое",
            arg2 = makeOtherViewEntry(),
            arg3 = makeOtherViewError(),
        ),
        case(
            arg1 = "состояния с одним именем, одно вложенное",
            arg2 = makeSameNameEntry(),
            arg3 = makeSameNameError(),
        ),
        case(
            arg1 = "состояния одного класса с разным параметром типа",
            arg2 = makeOtherArgumentEntry(),
            arg3 = makeOtherArgumentError(),
        ),
        // Наследник подходит только в одну сторону, поэтому сравнение проверяется в обе.
        case(
            arg1 = "состояние View — базовое для состояния ViewModel",
            arg2 = makeBaseViewStateEntry(),
            arg3 = makeBaseViewStateError(),
        ),
        case(
            arg1 = "состояние ViewModel — базовое для состояния View",
            arg2 = makeChildViewStateEntry(),
            arg3 = makeChildViewStateError(),
        ),
        case(
            arg1 = "@ScreenScope на View",
            arg2 = makeScopedViewEntry(),
            arg3 = makeScopedViewError(),
        ),
        // Все ошибки сразу: иначе их пришлось бы исправлять по одной за сборку.
        case(
            arg1 = "private и @ScreenScope на View",
            arg2 = makePrivateScopedEntry(),
            arg3 = makePrivateScopedError(),
        ),
        case(
            arg1 = "@StackScope на View, ViewModel и Router",
            arg2 = makeStackScopedEntry(),
            arg3 = makeStackScopedError(),
        ),
        case(
            arg1 = "состояние через typealias",
            arg2 = makeAliasStateEntry(),
            arg3 = makeCompiled(),
        ),
        case(
            arg1 = "состояние создаёт другой процессор",
            arg2 = makeGeneratedStateEntry(),
            arg3 = makeCompiled(),
        ),
    ) { _, entry, expected ->
        shouldReturnTest(expected) { compileEntry(SCREEN_CODE, entry).outcome }
    }

    shouldReturnTest(
        expected = makeCompiled(),
        options = TestOptions(name = "типовой экран с базовыми классами из другого модуля"),
    ) {
        // Без SCREEN_CODE не соберётся код чужого процессора из фикстуры.
        val library = compileEntry(SCREEN_CODE, BASE_CODE)
        compileWithLibrary(library, TYPICAL_ENTRY_CODE).outcome
    }
})
