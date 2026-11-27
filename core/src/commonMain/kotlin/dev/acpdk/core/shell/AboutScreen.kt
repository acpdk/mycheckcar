package dev.acpdk.core.shell

import androidx.compose.runtime.Composable
import dev.acpdk.core.AppInfo
import dev.acpdk.core.navigation.Navigator
import dev.acpdk.kit.AboutPage
import dev.acpdk.kit.DkBrand
import dev.acpdk.kit.DkTheme

@Composable
internal fun AboutScreen(brand: DkBrand, info: AppInfo, navigator: Navigator) =
    AboutPage(brand, info.id, info.version, navigator::back, privacy = DkTheme.strings.privacyLocal)
