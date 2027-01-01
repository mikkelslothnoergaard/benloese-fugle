package dk.benloesefugle.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import dk.benloesefugle.spil.ANTAL_TAL
import dk.benloesefugle.spil.FELTER
import dk.benloesefugle.spil.Spil

/** En spillers plade: 12 rækker fordelt på én eller to kolonner, så de altid fylder pladsen ud. */
@Composable
fun Plade(
    spil: Spil,
    spiller: Int,
    kanAendres: Boolean,
    kolonner: Int,
    vedKryds: (Int) -> Unit,
    vedFjern: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(modifier, Arrangement.spacedBy(16.dp)) {
        (1..ANTAL_TAL).chunked(ANTAL_TAL / kolonner).forEach { kolonne ->
            Column(Modifier.weight(1f).fillMaxHeight(), Arrangement.spacedBy(4.dp)) {
                kolonne.forEach { tal ->
                    Talraekke(
                        tal = tal,
                        godkendte = spil.godkendte(spiller, tal),
                        nye = spil.nyeKrydser(spiller, tal),
                        lukket = spil.erLukket(spiller, tal),
                        kanAendres = kanAendres,
                        vedKryds = { vedKryds(tal) },
                        vedFjern = { vedFjern(tal) },
                        modifier = Modifier.weight(1f).fillMaxWidth(),
                    )
                }
            }
        }
    }
}

@Composable
private fun Talraekke(
    tal: Int,
    godkendte: Int,
    nye: Int,
    lukket: Boolean,
    kanAendres: Boolean,
    vedKryds: () -> Unit,
    vedFjern: () -> Unit,
    modifier: Modifier,
) {
    val beskrivelse = "Tallet $tal, ${godkendte + nye} af $FELTER krydser" + if (lukket) ", lukket" else ""
    Row(
        modifier
            .clip(RoundedCornerShape(10.dp))
            .background(if (lukket) Farver.lukket else Farver.flade)
            .testTag("tal$tal")
            .clickable(enabled = kanAendres && !lukket, onClickLabel = "Sæt kryds", onClick = vedKryds)
            .semantics { contentDescription = beskrivelse }
            .padding(2.dp),
        Arrangement.spacedBy(4.dp),
        Alignment.CenterVertically,
    ) {
        BoxWithConstraints(
            Modifier.weight(1.1f).fillMaxHeight().padding(vertical = 1.dp)
                .background(if (lukket) Color.Transparent else Farver.talflade, RoundedCornerShape(8.dp)),
            Alignment.Center,
        ) {
            val hoejde = minOf(maxHeight * 0.66f, maxWidth * 0.66f, 64.dp)
            Text(
                "$tal",
                fontSize = with(LocalDensity.current) { hoejde.toSp() },
                fontWeight = FontWeight.Bold,
                color = if (lukket) Farver.lukketTekst else Farver.tekst,
                maxLines = 1,
                softWrap = false,
            )
        }
        repeat(FELTER) { felt ->
            val erNyt = felt in godkendte until godkendte + nye
            val form = RoundedCornerShape(8.dp)
            Box(
                Modifier.weight(1f).fillMaxHeight().padding(vertical = 1.dp).clip(form)
                    .background(
                        when {
                            erNyt -> Farver.nytFelt
                            lukket -> Color.Transparent
                            else -> Farver.baggrund
                        },
                    )
                    .border(if (erNyt) 2.dp else 1.dp, if (erNyt) Farver.nyt else Farver.kant, form)
                    .then(
                        if (erNyt && kanAendres) {
                            Modifier.testTag("nyt$tal-${felt + 1}")
                                .clickable(onClickLabel = "Fjern kryds", onClick = vedFjern)
                                .semantics { contentDescription = "Nyt kryds ved $tal" }
                        } else Modifier,
                    )
                    .drawBehind {
                        when {
                            erNyt -> kryds(Farver.nyt)
                            felt < godkendte -> kryds(if (lukket) Farver.lukketTekst else Farver.blaa)
                        }
                    },
            )
        }
        Box(Modifier.weight(0.8f).fillMaxHeight().drawBehind { if (lukket) flueben(Farver.groen) })
    }
}

private fun DrawScope.kryds(farve: Color) {
    val r = size.minDimension * 0.30f
    val tykkelse = size.minDimension * 0.13f
    drawLine(farve, center + Offset(-r, -r), center + Offset(r, r), tykkelse, StrokeCap.Round)
    drawLine(farve, center + Offset(r, -r), center + Offset(-r, r), tykkelse, StrokeCap.Round)
}

private fun DrawScope.flueben(farve: Color) {
    val s = size.minDimension
    val tykkelse = s * 0.13f
    val bund = center + Offset(-s * 0.08f, s * 0.24f)
    drawLine(farve, center + Offset(-s * 0.30f, 0f), bund, tykkelse, StrokeCap.Round)
    drawLine(farve, bund, center + Offset(s * 0.32f, -s * 0.24f), tykkelse, StrokeCap.Round)
}
