package dev.acpdk.core.shell

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.intl.Locale
import androidx.compose.ui.unit.dp
import androidx.navigation.NavBackStackEntry
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import dev.acpdk.core.AppInfo
import dev.acpdk.core.GateState
import dev.acpdk.core.Product
import dev.acpdk.core.i18n.Language
import dev.acpdk.core.i18n.LanguageChoice
import dev.acpdk.core.i18n.LocalLanguage
import dev.acpdk.core.i18n.kitStrings
import dev.acpdk.core.links.Links
import dev.acpdk.core.navigation.AboutRoute
import dev.acpdk.core.navigation.ControllerNavigator
import dev.acpdk.core.navigation.LicencesRoute
import dev.acpdk.core.navigation.Route
import dev.acpdk.core.navigation.SettingsRoute
import dev.acpdk.core.storage.Preferences
import dev.acpdk.kit.DkMotion
import dev.acpdk.kit.DkTheme
import dev.acpdk.kit.Loading
import dev.acpdk.kit.Tema
import dev.acpdk.kit.ToastHost
import dev.acpdk.kit.rememberToastState
import kotlinx.coroutines.launch

@Composable
public fun AppShell(product: Product, preferences: Preferences, info: AppInfo, links: Links) {
    val theme by preferences.value(ShellPreferences.theme).collectAsState(Tema.Sistema)
    val choice by preferences.value(ShellPreferences.language).collectAsState(LanguageChoice.System)
    val toast = rememberToastState()
    val scope = rememberCoroutineScope()
    CompositionLocalProvider(
        LocalLanguage provides Language.of(choice, Locale.current.language),
        LocalToast provides toast,
        LocalAppScope provides scope,
        LocalBrand provides product.brand,
        LocalLegal provides product.legal,
    ) {
        DkTheme(tema = theme, strings = kitStrings()) {
            // Edge to edge, adjustResize no longer shrinks the window: without this the keyboard
            // covers the bottom of every form, Save included, and it cannot be scrolled into view.
            Box(Modifier.fillMaxSize().background(DkTheme.colors.bg).imePadding()) {
                val pending = remember { mutableStateOf<Route?>(null) }
                Gated(product, links, pending) {
                    Main(
                        product,
                        pending,
                        info,
                        theme,
                        choice,
                        onTheme = { scope.launch { preferences.set(ShellPreferences.theme, it) } },
                        onLanguage = { scope.launch { preferences.set(ShellPreferences.language, it) } },
                    )
                }
                product.features.forEach { it.Overlay() }
                ToastHost(toast, Modifier.align(Alignment.BottomStart).navigationBarsPadding())
            }
        }
    }
}

@Composable
private fun Gated(product: Product, links: Links, pending: MutableState<Route?>, open: @Composable () -> Unit) {
    val gates = remember(product) { product.features.mapNotNull { it.gate } }
    val states = gates.map { it.state.collectAsState().value }
    LaunchedEffect(product) { product.features.forEach { launch { it.start() } } }
    LaunchedEffect(product, links) {
        links.incoming.collect { link ->
            if (product.features.none { it.handle(link) }) {
                product.features.firstNotNullOfOrNull { it.route(link) }?.let { pending.value = it }
            }
        }
    }
    val closed = gates.getOrNull(states.indexOfFirst { it == GateState.Closed })
    when {
        states.any { it == GateState.Checking } -> Box(Modifier.fillMaxSize(), Alignment.Center) { Loading() }
        closed != null -> closed.Closed()
        else -> open()
    }
}

@Composable
private fun Main(
    product: Product,
    pending: MutableState<Route?>,
    info: AppInfo,
    theme: Tema,
    choice: LanguageChoice,
    onTheme: (Tema) -> Unit,
    onLanguage: (LanguageChoice) -> Unit,
) {
    val controller = rememberNavController()
    val navigator = remember(controller) { ControllerNavigator(controller) }
    val route = pending.value
    LaunchedEffect(route) {
        if (route != null) {
            navigator.open(route)
            pending.value = null
        }
    }
    val shift = with(LocalDensity.current) { SHIFT.roundToPx() }
    CompositionLocalProvider(LocalShell provides Shell(product, navigator)) {
        NavHost(
            controller,
            startDestination = product.views.first().route,
            enterTransition = { enter(shift) },
            exitTransition = { leave(0) },
            popEnterTransition = { enter(0) },
            popExitTransition = { leave(shift) },
        ) {
            product.features.forEach { feature -> with(feature) { destinations(navigator) } }
            composable<SettingsRoute> {
                SettingsScreen(product, navigator, theme, choice, onTheme, onLanguage)
            }
            composable<AboutRoute> { AboutScreen(product, info, navigator) }
            composable<LicencesRoute> { LicencesScreen(product.licences, navigator) }
        }
    }
}

private val SHIFT = 24.dp

private fun AnimatedContentTransitionScope<NavBackStackEntry>.enter(shift: Int): EnterTransition =
    slideInHorizontally(tween(DkMotion.SLOW, easing = DkMotion.easeOut)) { shift } +
        fadeIn(tween(DkMotion.SLOW, easing = DkMotion.easeOut))

private fun AnimatedContentTransitionScope<NavBackStackEntry>.leave(shift: Int): ExitTransition =
    slideOutHorizontally(tween(DkMotion.BASE, easing = DkMotion.easeIn)) { shift } +
        fadeOut(tween(DkMotion.BASE, easing = DkMotion.easeIn))
