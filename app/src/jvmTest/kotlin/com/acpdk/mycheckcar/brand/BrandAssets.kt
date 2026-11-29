package com.acpdk.mycheckcar.brand

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.ImageComposeScene
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.acpdk.mycheckcar.ProductConfig
import dev.acpdk.kit.DkLight
import dev.acpdk.kit.DkDark
import dev.acpdk.kit.DkTheme
import dev.acpdk.kit.Seal
import dev.acpdk.kit.Strong
import dev.acpdk.kit.Tema
import org.jetbrains.skia.EncodedImageFormat
import java.awt.image.BufferedImage
import java.io.File
import javax.imageio.ImageIO

private val brand = ProductConfig.brand
private const val LETTERS = 0.36f
private const val ADAPTIVE_CANVAS = 108f
private const val ADAPTIVE_VISIBLE = 72f
private const val FRAMES = 8
private const val FRAME_PAUSE = 60L
private val DENSITIES = mapOf("mdpi" to 1f, "hdpi" to 1.5f, "xhdpi" to 2f, "xxhdpi" to 3f, "xxxhdpi" to 4f)

fun main(args: Array<String>) {
    val root = File(args.single())
    val res = root.resolve("androidApp/src/main/res")
    DENSITIES.forEach { (name, scale) ->
        val size = (ADAPTIVE_CANVAS * scale).toInt()
        png(size, size, res.resolve("mipmap-$name/ic_launcher_foreground.png")) {
            Letters(ADAPTIVE_VISIBLE * scale * LETTERS, DkLight.onSeal)
        }
    }
    res.resolve("mipmap-anydpi-v26/ic_launcher.xml").write(ADAPTIVE_ICON)
    res.resolve("values/brand.xml").write(colors(DkLight.bg, brand.light))
    res.resolve("values-night/brand.xml").write(colors(DkDark.bg, brand.light))
    val icon = root.resolve("iosApp/Assets.xcassets/AppIcon.appiconset/icon-1024.png")
    png(ICON, ICON, icon) { Box(Modifier.fillMaxSize().background(brand.light)) { Letters(ICON * LETTERS, DkLight.onSeal) } }
    opaque(icon)
    root.resolve("iosApp/Assets.xcassets/Contents.json").write(CATALOG)
    root.resolve("iosApp/Assets.xcassets/AppIcon.appiconset/Contents.json").write(APP_ICON)
    root.resolve("iosApp/Assets.xcassets/LaunchBackground.colorset/Contents.json").write(launch(DkLight.bg, DkDark.bg))
    val store = root.resolve("store")
    icon.copyTo(store.resolve("app-store-icon-1024.png"), overwrite = true)
    png(PLAY_ICON, PLAY_ICON, store.resolve("play-icon-512.png")) {
        Box(Modifier.fillMaxSize().background(brand.light)) { Letters(PLAY_ICON * LETTERS, DkLight.onSeal) }
    }
    png(FEATURE_WIDTH, FEATURE_HEIGHT, store.resolve("play-feature-graphic.png")) { FeatureGraphic() }
    println("Brand assets written for ${brand.name}")
}

@Composable
private fun Letters(size: Float, color: Color) {
    Box(Modifier.fillMaxSize(), Alignment.Center) {
        Text(brand.letters, fontSize = size.sp, lineHeight = size.sp, fontWeight = Strong, letterSpacing = (-0.01).em, color = color)
    }
}

@Composable
private fun FeatureGraphic() {
    val spacing = Arrangement.spacedBy(48.dp, Alignment.CenterHorizontally)
    Row(Modifier.fillMaxSize().background(DkLight.bg), spacing, Alignment.CenterVertically) {
        Seal(brand.letters, color = brand.light, size = 180.dp)
        Text(brand.name, fontSize = 112.sp, fontWeight = Strong, letterSpacing = (-0.02).em, color = DkLight.text)
    }
}

private fun png(width: Int, height: Int, file: File, content: @Composable () -> Unit) {
    val scene = ImageComposeScene(width, height, Density(1f)) { DkTheme(tema = Tema.Claro) { content() } }
    try {
        var image = scene.render()
        repeat(FRAMES) { frame ->
            Thread.sleep(FRAME_PAUSE)
            image = scene.render((frame + 1) * FRAME_NANOS)
        }
        val data = image.encodeToData(EncodedImageFormat.PNG) ?: error("Could not encode ${file.name}")
        file.parentFile.mkdirs()
        file.writeBytes(data.bytes)
    } finally {
        scene.close()
    }
}

private fun opaque(file: File) {
    val source = ImageIO.read(file)
    val flat = BufferedImage(source.width, source.height, BufferedImage.TYPE_INT_RGB)
    flat.createGraphics().apply {
        drawImage(source, 0, 0, null)
        dispose()
    }
    ImageIO.write(flat, "png", file)
}

private fun File.write(text: String) {
    parentFile.mkdirs()
    writeText(text)
}

private fun hex(color: Color): String = "#%06X".format(color.toArgb() and RGB)

private fun component(value: Float): String = "%.3f".format(java.util.Locale.ROOT, value)

private fun colors(window: Color, icon: Color): String =
    """
    |<?xml version="1.0" encoding="utf-8"?>
    |<resources>
    |    <color name="window_background">${hex(window)}</color>
    |    <color name="ic_launcher_background">${hex(icon)}</color>
    |</resources>
    |""".trimMargin()

private fun srgb(color: Color): String =
    """{ "color-space" : "srgb", "components" : { "alpha" : "1.000", "red" : "${component(color.red)}", "green" : "${component(color.green)}", "blue" : "${component(color.blue)}" } }"""

private fun launch(light: Color, dark: Color): String =
    """
    |{
    |  "colors" : [
    |    { "idiom" : "universal", "color" : ${srgb(light)} },
    |    { "idiom" : "universal", "appearances" : [ { "appearance" : "luminosity", "value" : "dark" } ], "color" : ${srgb(dark)} }
    |  ],
    |  "info" : { "author" : "xcode", "version" : 1 }
    |}
    |""".trimMargin()

private const val ICON = 1024
private const val PLAY_ICON = 512
private const val FEATURE_WIDTH = 1024
private const val FEATURE_HEIGHT = 500
private const val FRAME_NANOS = 16_000_000L
private const val RGB = 0xFFFFFF

private val ADAPTIVE_ICON =
    """
    |<?xml version="1.0" encoding="utf-8"?>
    |<adaptive-icon xmlns:android="http://schemas.android.com/apk/res/android">
    |    <background android:drawable="@color/ic_launcher_background" />
    |    <foreground android:drawable="@mipmap/ic_launcher_foreground" />
    |    <monochrome android:drawable="@mipmap/ic_launcher_foreground" />
    |</adaptive-icon>
    |""".trimMargin()

private val CATALOG =
    """
    |{
    |  "info" : { "author" : "xcode", "version" : 1 }
    |}
    |""".trimMargin()

private val APP_ICON =
    """
    |{
    |  "images" : [
    |    { "filename" : "icon-1024.png", "idiom" : "universal", "platform" : "ios", "size" : "1024x1024" }
    |  ],
    |  "info" : { "author" : "xcode", "version" : 1 }
    |}
    |""".trimMargin()
