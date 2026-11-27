package dev.acpdk.core.navigation

import androidx.navigation.NavController

internal class ControllerNavigator(private val controller: NavController) : Navigator {
    override fun open(route: Route) = controller.navigate(route)

    override fun switchTo(route: Route) =
        controller.navigate(route) {
            popUpTo(controller.graph.id) { inclusive = true }
            launchSingleTop = true
        }

    override fun back() {
        controller.navigateUp()
    }
}
