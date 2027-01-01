package dk.benloesefugle.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dk.benloesefugle.spil.Spil
import kotlinx.coroutines.delay

/** Spillet, mens det er i gang. Alt er på skærmen på én gang, så man aldrig skal scrolle. */
@Composable
fun SpilSkaerm(
    spil: Spil,
    besked: String?,
    vedBeskedLukket: () -> Unit,
    vedKryds: (Int) -> Unit,
    vedFjern: (Int) -> Unit,
    vedGodkend: () -> Unit,
    vedFortryd: () -> Unit,
    vedAfslut: () -> Unit,
) {
    val aktuel = spil.aktuel ?: return
    val klar = klarTilTryk(spil.ture.size)
    // Den plade, man kigger på. Den nulstilles, når turen skifter.
    var vist by rememberSaveable(spil.ture.size) { mutableStateOf(aktuel) }
    var spoerg by rememberSaveable { mutableStateOf(false) }
    val egenPlade = vist == aktuel

    BackHandler { if (egenPlade) spoerg = true else vist = aktuel }

    @Composable
    fun Navn(modifier: Modifier, placering: Alignment) = Box(modifier, placering) {
        Text(
            spil.navne[vist],
            Modifier.testTag("navn"),
            autoSize = TextAutoSize.StepBased(minFontSize = 14.sp, maxFontSize = 56.sp, stepSize = 1.sp),
            fontWeight = FontWeight.Bold,
            color = if (egenPlade) Farver.blaa else Farver.lukketTekst,
            maxLines = 1,
        )
    }

    @Composable
    fun KunVisning() {
        if (!egenPlade) Text("Kun visning", fontSize = 18.sp, color = Farver.lukketTekst)
    }

    @Composable
    fun Hovedknap(modifier: Modifier) = when {
        !egenPlade -> StorKnap("Tilbage til ${spil.navne[aktuel]}", { vist = aktuel }, modifier, farve = Farver.blaa)
        spil.harNyeKrydser -> StorKnap("Godkend", { if (klar) vedGodkend() }, modifier, stoersteTekst = 34.sp)
        else -> StorKnap("Ingen point, næste spiller", { if (klar) vedGodkend() }, modifier, farve = Farver.lukketTekst)
    }

    @Composable
    fun Fortryd(modifier: Modifier) =
        StilleKnap("Fortryd sidste tur", { if (klar) vedFortryd() }, modifier, aktiv = spil.kanFortryde && egenPlade)

    @Composable
    fun Afslut(modifier: Modifier) = StilleKnap("Afslut", { spoerg = true }, modifier, stoersteTekst = 20.sp)

    BoxWithConstraints(Modifier.fillMaxSize()) {
        val liggende = maxWidth > maxHeight
        val stor = minOf(maxWidth, maxHeight) >= 560.dp
        val luft = if (stor) 12.dp else 6.dp

        Column(Modifier.fillMaxSize().padding(luft), Arrangement.spacedBy(luft)) {
            Spillerlinje(spil, vist, stor) { vist = it }
            if (liggende) {
                Row(Modifier.weight(1f), Arrangement.spacedBy(luft * 2)) {
                    Plade(spil, vist, egenPlade, 2, vedKryds, vedFjern, Modifier.weight(1f).fillMaxHeight())
                    Column(
                        Modifier.width(if (stor) 280.dp else 190.dp).fillMaxHeight(),
                        Arrangement.spacedBy(luft),
                    ) {
                        Navn(Modifier.fillMaxWidth().weight(1f), Alignment.BottomStart)
                        KunVisning()
                        Hovedknap(Modifier.fillMaxWidth().height(if (stor) 140.dp else 84.dp))
                        Spacer(Modifier.height(if (stor) 24.dp else 0.dp))
                        Fortryd(Modifier.fillMaxWidth().height(if (stor) 72.dp else 52.dp))
                        Afslut(Modifier.fillMaxWidth().height(if (stor) 56.dp else 48.dp))
                    }
                }
            } else {
                Row(
                    Modifier.fillMaxWidth().height(if (stor) 72.dp else 48.dp),
                    Arrangement.spacedBy(12.dp),
                    Alignment.CenterVertically,
                ) {
                    Navn(Modifier.weight(1f).fillMaxHeight(), Alignment.CenterStart)
                    KunVisning()
                    Afslut(Modifier.fillMaxHeight())
                }
                Plade(spil, vist, egenPlade, 1, vedKryds, vedFjern, Modifier.weight(1f).fillMaxWidth())
                Row(Modifier.fillMaxWidth().height(if (stor) 96.dp else 64.dp), Arrangement.spacedBy(12.dp)) {
                    Fortryd(Modifier.weight(1f).fillMaxHeight())
                    Hovedknap(Modifier.weight(2f).fillMaxHeight())
                }
            }
        }
        if (besked != null) Besked(besked, vedBeskedLukket)
    }

    if (spoerg) Bekraeft(
        titel = "Afslut spillet?",
        tekst = "Spillet er gemt. Du kan fortsætte det fra startskærmen.",
        ja = "Afslut",
        nej = "Spil videre",
        vedJa = { spoerg = false; vedAfslut() },
        vedNej = { spoerg = false },
    )
}

/** Den smalle linje øverst, fx "Anna 4/12". Med mange spillere på en smal skærm bliver den til to linjer. */
@Composable
private fun Spillerlinje(spil: Spil, vist: Int, stor: Boolean, vedValg: (Int) -> Unit) {
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val antal = spil.navne.size
        val mindsteBredde: Dp = if (stor) 120.dp else 84.dp
        val prLinje = if (maxWidth / antal >= mindsteBredde) antal else (antal + 1) / 2
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            spil.navne.indices.chunked(prLinje).forEach { linje ->
                Row(Modifier.height(if (stor) 48.dp else 40.dp), Arrangement.spacedBy(4.dp)) {
                    linje.forEach { spiller ->
                        val aktuel = spiller == spil.aktuel
                        val form = RoundedCornerShape(10.dp)
                        val baggrund = when {
                            aktuel -> Farver.blaa
                            spiller == vist -> Farver.lukket
                            else -> Farver.flade
                        }
                        Row(
                            Modifier.weight(1f).fillMaxHeight().background(baggrund, form)
                                .clickable(onClickLabel = "Vis pladen") { vedValg(spiller) }
                                .padding(horizontal = 4.dp).testTag("spiller${spiller + 1}"),
                            Arrangement.Center,
                            Alignment.CenterVertically,
                        ) {
                            val farve = if (aktuel) Color.White else Farver.tekst
                            val skrift = if (stor) 20.sp else 14.sp
                            Text(
                                spil.navne[spiller], Modifier.weight(1f, fill = false),
                                color = farve, fontSize = skrift, maxLines = 1, overflow = TextOverflow.Ellipsis,
                                fontWeight = if (aktuel) FontWeight.Bold else FontWeight.Normal,
                            )
                            Text(
                                " ${spil.antalLukkede(spiller)}/12",
                                color = farve, fontSize = skrift, maxLines = 1, fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                    repeat(prLinje - linje.size) { Spacer(Modifier.weight(1f)) }
                }
            }
        }
    }
}

/** Viser kort, at en spiller er færdig. Forsvinder af sig selv eller ved et tryk. */
@Composable
private fun Besked(tekst: String, vedLukket: () -> Unit) {
    LaunchedEffect(tekst) {
        delay(3500)
        vedLukket()
    }
    Box(
        Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.45f)).testTag("besked")
            .clickable(remember { MutableInteractionSource() }, indication = null, onClick = vedLukket),
        Alignment.Center,
    ) {
        Text(
            tekst,
            Modifier.padding(24.dp).widthIn(max = 640.dp)
                .background(Farver.groen, RoundedCornerShape(24.dp)).padding(32.dp),
            color = Color.White,
            fontSize = 36.sp,
            lineHeight = 44.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
        )
    }
}
