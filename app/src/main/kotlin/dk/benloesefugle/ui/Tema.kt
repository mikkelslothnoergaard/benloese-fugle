package dk.benloesefugle.ui

import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density

object Farver {
    val baggrund = Color(0xFFF4F6F2)
    val flade = Color.White
    val tekst = Color(0xFF17201B)
    val kant = Color(0xFF8A948E)
    val groen = Color(0xFF1B5E3A)
    val blaa = Color(0xFF1D3557)
    val talflade = Color(0xFFDFE7F1)
    val nyt = Color(0xFFB93A06)
    val nytFelt = Color(0xFFFFE3D1)
    val lukket = Color(0xFFD3D8D5)
    val lukketTekst = Color(0xFF4A524E)
}

@Composable
fun Tema(indhold: @Composable () -> Unit) {
    val skaerm = LocalDensity.current
    // Teksten er stor i forvejen. Meget forstørret systemtekst ville skubbe pladen ud af skærmen.
    val density = Density(skaerm.density, skaerm.fontScale.coerceAtMost(1.15f))
    CompositionLocalProvider(LocalDensity provides density) {
        MaterialTheme(
            colorScheme = lightColorScheme(
                primary = Farver.groen,
                onPrimary = Color.White,
                background = Farver.baggrund,
                onBackground = Farver.tekst,
                surface = Farver.flade,
                onSurface = Farver.tekst,
                onSurfaceVariant = Farver.tekst,
                surfaceContainerHigh = Farver.flade,
                outline = Farver.kant,
            ),
        ) {
            CompositionLocalProvider(LocalContentColor provides Farver.tekst, content = indhold)
        }
    }
}
