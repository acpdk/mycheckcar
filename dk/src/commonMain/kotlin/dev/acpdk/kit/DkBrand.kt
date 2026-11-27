package dev.acpdk.kit

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.Color

/** Marca de una app: nombre, letras del sello y color en claro y oscuro. `family` es el prefijo del logotipo
 *  («DK» en las apps DK; `null` en una app a medida, que muestra solo su nombre). Las apps DK usan `DkApp.X.brand`. */
@Immutable
data class DkBrand(val name: String, val letters: String, val light: Color, val dark: Color, val family: String? = "DK") {
    val color: Color @Composable @ReadOnlyComposable get() = if (DkTheme.colors.dark) dark else light
    val fullName: String get() = family?.let { "$it $name" } ?: name
}

/** La marca de una app DK (`DkApp` se genera desde tokens.json). */
val DkApp.brand: DkBrand get() = DkBrand(producto, sello, claro, oscuro)
