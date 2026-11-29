package com.acpdk.mycheckcar.notes

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import com.acpdk.mycheckcar.messages.productMessages
import dev.acpdk.core.i18n.coreMessages
import dev.acpdk.core.navigation.Navigator
import dev.acpdk.core.shell.LocalAppScope
import dev.acpdk.core.shell.LocalToast
import dev.acpdk.kit.DkIcons
import dev.acpdk.kit.Field
import dev.acpdk.kit.IconBtn
import dev.acpdk.kit.Loading
import dev.acpdk.kit.Page
import kotlinx.coroutines.launch

@Composable
internal fun NoteScreen(model: NoteModel, restore: suspend (Note) -> Unit, navigator: Navigator) {
    val messages = productMessages()
    val undo = coreMessages().undo
    val toast = LocalToast.current
    val scope = LocalAppScope.current
    val state by model.state.collectAsState()
    val close = { model.close(navigator::back) }
    NavigationBackHandler(rememberNavigationEventState(NavigationEventInfo.None), onBackCompleted = close)
    Page(
        if (state.id == null) messages.noteNew else messages.note,
        close,
        actions = {
            IconBtn(DkIcons.Trash, messages.noteDelete, {
                model.delete { deleted ->
                    navigator.back()
                    if (deleted != null) toast.show(messages.noteDeleted, action = undo) { scope.launch { restore(deleted) } }
                }
            })
        },
    ) {
        if (state.loading) {
            Loading()
        } else {
            Field(messages.noteTitle, state.title, model::title)
            Field(messages.noteBody, state.body, model::body, singleLine = false)
        }
    }
}
