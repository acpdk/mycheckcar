package com.acpdk.mycheckcar.log

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import com.acpdk.mycheckcar.car.Category
import com.acpdk.mycheckcar.car.EntryKind
import com.acpdk.mycheckcar.garage.GarageStore
import com.acpdk.mycheckcar.messages.productMessages
import dev.acpdk.core.navigation.Navigator
import dev.acpdk.kit.ConfirmSheet
import dev.acpdk.kit.DkIcons
import dev.acpdk.kit.Group
import dev.acpdk.kit.MenuItem
import dev.acpdk.kit.MenuSheet
import dev.acpdk.kit.Page
import dev.acpdk.kit.PromptSheet
import dev.acpdk.kit.infoRow
import dev.acpdk.kit.linkRow
import kotlinx.coroutines.launch

@Composable
internal fun CategoriesScreen(store: GarageStore, navigator: Navigator) {
    val m = productMessages()
    val scope = rememberCoroutineScope()
    val categories by store.categories.collectAsState(emptyList())
    var chosen by remember { mutableStateOf<Category?>(null) }
    var renaming by remember { mutableStateOf<Category?>(null) }
    var deleting by remember { mutableStateOf<Category?>(null) }
    Page(m.categories, navigator::back) {
        if (categories.isEmpty()) {
            Group(hint = m.categoriesHint) { infoRow(m.categoriesEmpty) }
        }
        listOf(EntryKind.Service to m.entryService, EntryKind.Expense to m.entryExpense).forEach { (kind, title) ->
            val own = categories.filter { it.kind == kind }
            if (own.isNotEmpty()) {
                Group(title) { own.forEach { category -> linkRow(category.name) { chosen = category } } }
            }
        }
    }
    chosen?.let { category ->
        MenuSheet(
            listOf(
                MenuItem(m.categoryRename, DkIcons.Edit) { renaming = category },
                MenuItem(m.categoryDelete, DkIcons.Trash, danger = true) { deleting = category },
            ),
        ) { chosen = null }
    }
    renaming?.let { category ->
        PromptSheet(
            m.categoryRename,
            m.categoryName,
            m.save,
            { name -> scope.launch { store.rename(category, name) } },
            { renaming = null },
            value = category.name,
        )
    }
    deleting?.let { category ->
        ConfirmSheet(
            m.categoryDeleteTitle,
            m.categoryDeleteText,
            m.categoryDelete,
            { scope.launch { store.delete(category) } },
            { deleting = null },
            danger = true,
        )
    }
}
