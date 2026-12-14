package gg.techinfo.p56.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val Clair = lightColorScheme(primary = Bleu, secondary = Vert,
    background = Fond, surface = Fond, onPrimary = Color.White,
    primaryContainer = Color(0xFFC9EAF7), onPrimaryContainer = Color(0xFF073849),
    secondaryContainer = Color(0xFFD2EFDE), onSecondaryContainer = Color(0xFF173F2D))
private val Sombre = darkColorScheme(primary = BleuClair, secondary = VertClair,
    background = FondSombre, surface = FondSombre, onPrimary = Color(0xFF003545),
    primaryContainer = Color(0xFF084B60), onPrimaryContainer = Color(0xFFC9EAF7),
    secondaryContainer = Color(0xFF21513B), onSecondaryContainer = Color(0xFFD2EFDE))

@Composable
fun ProjetVideTheme(darkTheme: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = if (darkTheme) Sombre else Clair, typography = Typography, content = content)
}
