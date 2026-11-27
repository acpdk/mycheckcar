package dev.acpdk.core.shell

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dev.acpdk.core.i18n.coreMessages
import dev.acpdk.core.navigation.Route
import dev.acpdk.core.navigation.SettingsRoute
import dev.acpdk.kit.Bar
import dev.acpdk.kit.BtnSize
import dev.acpdk.kit.DkButton
import dev.acpdk.kit.DkIcons
import dev.acpdk.kit.DkSpace
import dev.acpdk.kit.DkTheme
import dev.acpdk.kit.Fab
import dev.acpdk.kit.IconBtn
import dev.acpdk.kit.NavItem
import kotlinx.coroutines.launch

@Composable
public fun ViewFrame(
    current: Route,
    primary: PrimaryAction? = null,
    actions: @Composable RowScope.() -> Unit = {},
    content: @Composable () -> Unit,
) {
    val shell = LocalShell.current
    val messages = coreMessages()
    val drawer = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val views = shell.product.views
    val drawerContent: @Composable () -> Unit = {
        ModalDrawerSheet(Modifier.padding(end = DkSpace.s8), drawerContainerColor = DkTheme.colors.surface) {
            Column(Modifier.statusBarsPadding().padding(DkSpace.s3), Arrangement.spacedBy(DkSpace.s1)) {
                views.forEach { view ->
                    NavItem(view.icon, view.label(), view.route == current, {
                        scope.launch { drawer.close() }
                        if (view.route != current) shell.navigator.switchTo(view.route)
                    })
                }
            }
        }
    }
    ModalNavigationDrawer(drawerContent, drawerState = drawer, gesturesEnabled = views.size > 1) {
        BoxWithConstraints(Modifier.fillMaxSize().background(DkTheme.colors.bg)) {
            val narrow = maxWidth < NARROW
            Column(Modifier.fillMaxSize()) {
                Bar(shell.product.brand, onMenu = if (views.size > 1) ({ scope.launch { drawer.open() } }) else null) {
                    if (primary != null && !narrow) DkButton(primary.label, primary.onClick, icon = primary.icon, size = BtnSize.Md)
                    actions()
                    IconBtn(DkIcons.Gear, messages.settings, { shell.navigator.open(SettingsRoute) })
                }
                Box(Modifier.weight(1f)) { content() }
            }
            if (primary != null && narrow) {
                Box(Modifier.align(Alignment.BottomEnd).navigationBarsPadding().padding(DkSpace.s4)) {
                    Fab(primary.label, primary.icon, primary.onClick)
                }
            }
        }
    }
}

private val NARROW = 600.dp
