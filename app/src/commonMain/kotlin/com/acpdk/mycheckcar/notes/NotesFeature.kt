package com.acpdk.mycheckcar.notes

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import com.acpdk.mycheckcar.messages.productMessages
import dev.acpdk.core.Feature
import dev.acpdk.core.View
import dev.acpdk.core.navigation.Navigator
import dev.acpdk.kit.DkIcons

public class NotesFeature(private val store: NotesStore) : Feature {
    override val views: List<View> = listOf(View(NotesRoute, DkIcons.Edit) { label() })

    override fun NavGraphBuilder.destinations(navigator: Navigator) {
        composable<NotesRoute> {
            NotesScreen(viewModel { NotesModel(store) }, navigator)
        }
        composable<NoteRoute> { entry ->
            val id = entry.toRoute<NoteRoute>().id?.let(::NoteId)
            NoteScreen(viewModel { NoteModel(store, id) }, store::restore, navigator)
        }
    }

    @Composable
    private fun label() = productMessages().notes
}
