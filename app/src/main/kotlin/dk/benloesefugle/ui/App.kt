package dk.benloesefugle.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import dk.benloesefugle.Lager
import dk.benloesefugle.spil.Spil

private enum class Skaerm { START, NAVNE, SPIL }

@Composable
fun App(lager: Lager) {
    var spil by remember { mutableStateOf(lager.hentSpil()) }
    var skaerm by rememberSaveable { mutableStateOf(Skaerm.START) }
    var antal by rememberSaveable { mutableIntStateOf(2) }
    var besked by rememberSaveable { mutableStateOf<String?>(null) }
    // Navnene til et nyt spil, der venter på, at man bekræfter, at det gamle må slettes.
    var venter by rememberSaveable { mutableStateOf<List<String>?>(null) }

    fun opdater(nyt: Spil) {
        if (nyt == spil) return
        lager.gemSpil(nyt)
        spil = nyt
    }

    fun start(navne: List<String>) {
        lager.gemNavne(navne)
        opdater(Spil.nyt(navne))
        venter = null
        besked = null
        skaerm = Skaerm.SPIL
    }

    Box(Modifier.fillMaxSize().background(Farver.baggrund).safeDrawingPadding()) {
        val gemt = spil
        when {
            skaerm == Skaerm.NAVNE -> {
                BackHandler { skaerm = Skaerm.START }
                NavneSkaerm(
                    antal = antal,
                    sidsteNavne = remember { lager.hentNavne() },
                    vedStart = { if (gemt == null || gemt.erSlut) start(it) else venter = it },
                    vedTilbage = { skaerm = Skaerm.START },
                )
            }

            skaerm == Skaerm.SPIL && gemt != null && gemt.erSlut -> {
                BackHandler { skaerm = Skaerm.START }
                ResultatSkaerm(
                    spil = gemt,
                    vedSammeSpillere = { start(lager.hentNavne()) },
                    vedNytSpil = { skaerm = Skaerm.START },
                    vedFortryd = { opdater(gemt.fortrydSidsteTur()) },
                )
            }

            skaerm == Skaerm.SPIL && gemt != null -> SpilSkaerm(
                spil = gemt,
                besked = besked,
                vedBeskedLukket = { besked = null },
                vedKryds = { opdater(gemt.saetKryds(it)) },
                vedFjern = { opdater(gemt.fjernKryds(it)) },
                vedGodkend = {
                    val efter = gemt.godkend()
                    if (efter.placeringer.size > gemt.placeringer.size && !efter.erSlut) {
                        val plads = efter.placeringer.size
                        besked = "${efter.navne[efter.placeringer.last()]} er færdig og får $plads. pladsen!"
                    }
                    opdater(efter)
                },
                vedFortryd = { opdater(gemt.fortrydSidsteTur()) },
                vedAfslut = { skaerm = Skaerm.START },
            )

            else -> StartSkaerm(
                gemt = gemt,
                vedAntal = { antal = it; skaerm = Skaerm.NAVNE },
                vedFortsaet = { skaerm = Skaerm.SPIL },
            )
        }

        venter?.let { navne ->
            Bekraeft(
                titel = "Slet det gamle spil?",
                tekst = "Der er et spil i gang. Det bliver slettet, hvis du starter et nyt.",
                ja = "Start nyt spil",
                nej = "Annuller",
                vedJa = { start(navne) },
                vedNej = { venter = null },
            )
        }
    }
}
