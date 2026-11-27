package dev.acpdk.kit

import androidx.compose.runtime.Composable

/** «Reducir movimiento» del sistema (Android: animaciones desactivadas; iOS: Reducir movimiento). */
@Composable
expect fun systemReduceMotion(): Boolean
