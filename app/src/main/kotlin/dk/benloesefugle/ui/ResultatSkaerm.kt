package dk.benloesefugle.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dk.benloesefugle.spil.Spil

@Composable
fun ResultatSkaerm(
    spil: Spil,
    vedSammeSpillere: () -> Unit,
    vedNytSpil: () -> Unit,
    vedFortryd: () -> Unit,
) {
    val klar = klarTilTryk(spil.ture.size)

    @Composable
    fun Placeringer(modifier: Modifier) = Column(modifier, Arrangement.spacedBy(8.dp)) {
        Text("Resultat", fontSize = 36.sp, fontWeight = FontWeight.Bold)
        spil.placeringer.forEachIndexed { i, spiller ->
            val vinder = i == 0
            BoxWithConstraints(
                Modifier.weight(1f, fill = false).heightIn(max = 88.dp).fillMaxHeight().fillMaxWidth()
                    .background(if (vinder) Farver.groen else Farver.flade, RoundedCornerShape(12.dp))
                    .padding(horizontal = 16.dp).testTag("plads${i + 1}"),
                Alignment.CenterStart,
            ) {
                val hoejde = minOf(maxHeight * 0.6f, maxWidth * 0.075f, 34.dp)
                Text(
                    "${i + 1}. plads   ${spil.navne[spiller]}",
                    fontSize = with(LocalDensity.current) { hoejde.toSp() },
                    color = if (vinder) Color.White else Farver.tekst,
                    fontWeight = if (vinder) FontWeight.Bold else FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }

    @Composable
    fun Knapper(modifier: Modifier) = Column(modifier, Arrangement.spacedBy(12.dp)) {
        StorKnap("Nyt spil, samme spillere", { if (klar) vedSammeSpillere() }, Modifier.fillMaxWidth().height(72.dp))
        StorKnap("Nyt spil", { if (klar) vedNytSpil() }, Modifier.fillMaxWidth().height(64.dp), farve = Farver.blaa)
        StilleKnap("Fortryd sidste tur", { if (klar) vedFortryd() }, Modifier.fillMaxWidth().height(56.dp))
    }

    BoxWithConstraints(Modifier.fillMaxSize().padding(16.dp), contentAlignment = Alignment.TopCenter) {
        if (maxWidth > maxHeight) {
            Row(horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                Placeringer(Modifier.weight(1.6f).fillMaxHeight())
                Knapper(Modifier.weight(1f).widthIn(max = 420.dp))
            }
        } else {
            Column(Modifier.widthIn(max = 640.dp), Arrangement.spacedBy(16.dp)) {
                Placeringer(Modifier.weight(1f))
                Knapper(Modifier)
            }
        }
    }
}
