package dk.benloesefugle

import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import dk.benloesefugle.spil.Spil
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Viser appen i forskellige skærmstørrelser, gemmer billeder i build/skaermbilleder og tjekker,
 * at hele pladen og knapperne er på skærmen uden at scrolle.
 */
abstract class LayoutTest(private val navn: String, private val mindsteRaekke: Int) {
    @get:Rule
    val app = createAndroidComposeRule<MainActivity>()

    private fun spil(vararg navne: String) = navne.size.let { antal ->
        // Et spil, der er godt i gang, med lukkede tal og halvfulde rækker.
        var s = Spil.nyt(navne.toList())
        repeat(antal * 9) { tur ->
            val tal = (tur * 5 + tur / antal) % 12 + 1
            repeat(tur % 4 + 1) { s = s.saetKryds(tal) }
            s = s.saetKryds(tal % 12 + 1).godkend()
        }
        s
    }

    private fun tjekSpilskaerm(hovedknap: String) {
        val skaerm = app.onRoot().ramme()
        val taethed = app.density.density
        val rammer = (1..12).map { app.onNodeWithTag("tal$it").ramme() } +
            app.onNodeWithText(hovedknap).ramme() + app.onNodeWithText("Fortryd sidste tur").ramme()
        rammer.forEach { assertTrue("$it er uden for $skaerm", skaerm.indeholder(it)) }
        rammer.forEachIndexed { i, a ->
            rammer.drop(i + 1).forEach { b -> assertTrue("$a og $b overlapper", !a.overlaps(b)) }
        }
        rammer.take(12).forEach {
            assertTrue("Rækken er kun ${it.height / taethed} dp høj", it.height / taethed >= mindsteRaekke)
        }
        app.onAllNodes(hasScrollAction()).assertCountEquals(0)
    }

    private fun Rect.indeholder(r: Rect) =
        r.width > 0 && r.height > 0 && r.left >= left && r.top >= top && r.right <= right && r.bottom <= bottom

    @Test
    fun `fire spillere`() {
        app.aabn(spil("Anna", "Bo", "Christian", "Dorthe"))
        tjekSpilskaerm("Ingen point, næste spiller")
        app.tjekAtTekstenErHel()
        app.billede("$navn-1-ingen-point")
        (1..12).filter { app.erAaben(it) }.take(3).forEachIndexed { i, tal -> app.trykTal(tal, i + 1) }
        tjekSpilskaerm("Godkend")
        app.tjekAtTekstenErHel()
        app.billede("$navn-2-nye-krydser")
        app.onNodeWithTag("spiller3").performClick()
        app.vent()
        app.tjekAtTekstenErHel()
        app.billede("$navn-3-kun-visning")
    }

    @Test
    fun `otte spillere med lange navne`() {
        app.aabn(spil("Anna-Margrethe", "Bo", "Christian den Fjerde", "Dorthe", "Emil", "Frederikke", "Gunnar", "Hans Jørgen"))
        tjekSpilskaerm("Ingen point, næste spiller")
        app.tjekAtTekstenErHel()
        app.billede("$navn-4-otte-spillere")
    }

    @Test
    fun `start navne og resultat`() {
        app.tjekAtTekstenErHel()
        app.billede("$navn-5-start")
        app.trykPaa("8")
        app.tjekAtTekstenErHel()
        app.billede("$navn-6-navne")
        val slut = generateSequence(Spil.nyt(List(8) { if (it == 2) "Christian den Fjerde" else "" })) { s ->
            (1..12).fold(s) { a, tal -> (1..5).fold(a) { b, _ -> b.saetKryds(tal) } }.godkend()
        }.first { it.erSlut }
        app.aabn(slut, "Vis sidste resultat")
        val skaerm = app.onRoot().ramme()
        (1..8).forEach { assertTrue(skaerm.indeholder(app.onNodeWithTag("plads$it").ramme())) }
        listOf("Nyt spil, samme spillere", "Nyt spil", "Fortryd sidste tur").forEach {
            assertTrue(it, skaerm.indeholder(app.onNodeWithText(it).ramme()))
        }
        app.tjekAtTekstenErHel()
        app.billede("$navn-7-resultat")
    }

    @Test
    fun `besked og bekraeftelser`() {
        val naestenFaerdig = Spil.nyt(listOf("Christian den Fjerde", "Bo", "Carl"))
        app.aabn((1..12).fold(naestenFaerdig) { s, tal -> (1..5).fold(s) { a, _ -> a.saetKryds(tal) } })
        app.trykPaa("Godkend")
        app.tjekAtTekstenErHel()
        app.billede("$navn-8-besked")
        app.onNodeWithTag("besked").performClick()
        app.trykPaa("Afslut")
        app.tjekAtTekstenErHel()
        app.billede("$navn-9-afslut")
        app.onAllNodesWithText("Afslut")[1].performClick()
        app.vent()
        app.tjekAtTekstenErHel()
        app.billede("$navn-10-start-med-gemt-spil")
        app.trykPaa("3")
        app.trykPaa("Start spil")
        app.tjekAtTekstenErHel()
        app.billede("$navn-11-overskriv")
    }
}

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w800dp-h1280dp-port-hdpi")
class TabletStaaendeTest : LayoutTest("tablet-staaende", 60)

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w1280dp-h800dp-land-hdpi")
class TabletLiggendeTest : LayoutTest("tablet-liggende", 60)

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w384dp-h832dp-port-xhdpi")
class TelefonStaaendeTest : LayoutTest("telefon-staaende", 40)

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w832dp-h384dp-land-xhdpi")
class TelefonLiggendeTest : LayoutTest("telefon-liggende", 40)

/** En lille, ældre telefon. Her må rækkerne gerne være lavere, men alt skal stadig være på skærmen. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h640dp-port-xhdpi")
class LilleTelefonTest : LayoutTest("lille-telefon", 26)
