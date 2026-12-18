package io.github.nakulov.strata.navigation.adaptive.scene

import io.github.nakulov.kotestkit.case
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.kotestkit.withGivens
import io.github.nakulov.strata.navigation.adaptive.presentation.DetailPanePresentation
import io.github.nakulov.strata.navigation.adaptive.presentation.ListPanePresentation
import io.github.nakulov.strata.navigation.screen.FullScreenPresentation
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec

class FindListDetailPanesSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    val presentation = ListPanePresentation {}
    val mail = makePaneEntry(key = "Почта", presentation)
    val archive = makePaneEntry(key = "Архив", presentation)
    val firstLetter = makePaneEntry(key = "Письмо 1", DetailPanePresentation)
    val secondLetter = makePaneEntry(key = "Письмо 2", DetailPanePresentation)
    val search = makePaneEntry(key = "Поиск", FullScreenPresentation)
    val rootLetter = makeRootPaneEntry(key = "Письмо в корне", DetailPanePresentation)

    withGivens(
        nameFn = { case -> case.arg1 },
        case(
            arg1 = "пустой список записей",
            arg2 = emptyList(),
            arg3 = null,
        ),
        case(
            arg1 = "список — он и заглушка",
            arg2 = listOf(mail),
            arg3 = ListDetailPanes(list = mail, presentation = presentation),
        ),
        case(
            arg1 = "деталь над списком",
            arg2 = listOf(mail, firstLetter),
            arg3 = ListDetailPanes(
                list = mail,
                presentation = presentation,
                detail = firstLetter,
            ),
        ),
        case(
            arg1 = "деталь над деталью — верхняя",
            arg2 = listOf(
                mail,
                firstLetter,
                secondLetter,
            ),
            arg3 = ListDetailPanes(
                list = mail,
                presentation = presentation,
                detail = secondLetter,
            ),
        ),
        case(
            arg1 = "второй список со своей деталью",
            arg2 = listOf(
                mail,
                firstLetter,
                archive,
                secondLetter,
            ),
            arg3 = ListDetailPanes(
                list = archive,
                presentation = presentation,
                detail = secondLetter,
            ),
        ),
        case(
            arg1 = "второй список без детали — заглушка, а не чужая деталь",
            arg2 = listOf(
                mail,
                firstLetter,
                archive,
            ),
            arg3 = ListDetailPanes(list = archive, presentation = presentation),
        ),
        case(
            arg1 = "между списком и деталью обычный экран",
            arg2 = listOf(
                mail,
                search,
                firstLetter,
            ),
            arg3 = null,
        ),
        case(
            arg1 = "деталь без списка",
            arg2 = listOf(firstLetter),
            arg3 = null,
        ),
        case(
            arg1 = "обычный экран над деталью",
            arg2 = listOf(
                mail,
                firstLetter,
                search,
            ),
            arg3 = null,
        ),
        case(
            arg1 = "список и деталь из разных стеков",
            arg2 = listOf(mail, rootLetter),
            arg3 = null,
        ),
        case(
            arg1 = "под деталью корня — деталь и список вкладки",
            arg2 = listOf(
                mail,
                firstLetter,
                rootLetter,
            ),
            arg3 = null,
        ),
    ) { _, entries, expected ->
        shouldReturnTest(expected) {
            findListDetailPanes(entries)
        }
    }
})
