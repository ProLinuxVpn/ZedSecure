package com.prolinux.vpn.ui.theme

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

object ProLinuxGradients {
    val connected: Brush
        get() = Brush.linearGradient(
            colors = listOf(ProLinuxViolet, ProLinuxHotPink, ProLinuxTeal),
            start = Offset(0f, 0f),
            end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY),
        )

    private val sessionPalettes: List<List<Color>> = listOf(
        listOf(ProLinuxViolet, ProLinuxHotPink, ProLinuxTeal),
        listOf(ProLinuxDeepViolet, ProLinuxViolet, ProLinuxCyan),
        listOf(ProLinuxHotPink, ProLinuxViolet, ProLinuxCyan),
        listOf(ProLinuxViolet, ProLinuxCyan, ProLinuxTeal),
        listOf(ProLinuxDeepViolet, ProLinuxHotPink, ProLinuxViolet),
    )

    fun forSession(sessionId: Int): Brush = Brush.linearGradient(
        colors = paletteFor(sessionId),
        start = Offset(0f, 0f),
        end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY),
    )

    private fun paletteFor(sessionId: Int): List<Color> =
        sessionPalettes[((sessionId % sessionPalettes.size) + sessionPalettes.size) % sessionPalettes.size]

    fun connectedStops(sessionId: Int): List<Color> =
        listOf(ProLinuxDeepViolet) + paletteFor(sessionId)

    val connectingStops: List<Color> = listOf(ProLinuxDeepViolet, ProLinuxViolet, ProLinuxHotPink)

    val idle: Brush
        get() = Brush.linearGradient(
            colors = listOf(ProLinuxDeepViolet, ProLinuxViolet, ProLinuxHotPink.copy(alpha = 0.7f)),
            start = Offset(0f, 0f),
            end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY),
        )

    val connecting: Brush
        get() = Brush.linearGradient(
            colors = listOf(ProLinuxViolet, ProLinuxCyan, ProLinuxTeal),
            start = Offset(0f, 0f),
            end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY),
        )
}
