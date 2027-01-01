package dk.benloesefugle.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.coerceAtMost
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dk.benloesefugle.spil.FLEST_SPILLERE
import dk.benloesefugle.spil.MINDST_SPILLERE
import dk.benloesefugle.spil.Spil

@Composable
fun StartSkaerm(gemt: Spil?, vedAntal: (Int) -> Unit, vedFortsaet: () -> Unit) {
    BoxWithConstraints(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        val prRaekke = if (maxWidth > maxHeight) 7 else 4
        val mellemrum = 12.dp
        val knap = ((maxWidth - 32.dp - mellemrum * (prRaekke - 1)) / prRaekke).coerceAtMost(128.dp)
        val lav = maxHeight < 480.dp
        Column(
            Modifier.verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(mellemrum),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text("Benløse fugle", fontSize = if (lav) 32.sp else 48.sp, fontWeight = FontWeight.Bold, color = Farver.groen)
            Text("Hvor mange spillere?", fontSize = if (lav) 24.sp else 32.sp, textAlign = TextAlign.Center)
            Spacer(Modifier.height(if (lav) 0.dp else 16.dp))
            (MINDST_SPILLERE..FLEST_SPILLERE).chunked(prRaekke).forEach { raekke ->
                Row(horizontalArrangement = Arrangement.spacedBy(mellemrum)) {
                    raekke.forEach { antal ->
                        StorKnap(
                            antal.toString(), { vedAntal(antal) },
                            Modifier.size(knap), farve = Farver.blaa, stoersteTekst = 52.sp,
                        )
                    }
                }
            }
            if (gemt != null) {
                Spacer(Modifier.height(if (lav) 0.dp else 24.dp))
                StorKnap(
                    if (gemt.erSlut) "Vis sidste resultat" else "Fortsæt spil", vedFortsaet,
                    Modifier.width(320.dp).height(if (lav) 64.dp else 80.dp),
                )
            }
        }
    }
}
