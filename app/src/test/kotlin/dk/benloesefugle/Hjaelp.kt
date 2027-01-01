package dk.benloesefugle

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.compose.ui.platform.ViewRootForTest
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.test.junit4.AndroidComposeTestRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.isRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.click
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.rules.ActivityScenarioRule
import dk.benloesefugle.spil.Spil
import java.io.File
import org.junit.Assert.assertFalse

typealias Regel = AndroidComposeTestRule<ActivityScenarioRule<MainActivity>, MainActivity>

fun lager() = Lager(ApplicationProvider.getApplicationContext<Context>())

/** Venter, til knapperne igen tager imod tryk efter et turskifte. */
fun Regel.vent() {
    waitForIdle()
    mainClock.advanceTimeBy(600)
    waitForIdle()
}

fun Regel.trykPaa(tekst: String) {
    onNodeWithText(tekst).performClick()
    vent()
}

/** Trykker på selve tallet i venstre side af rækken. */
fun Regel.trykTal(tal: Int, gange: Int = 1) = repeat(gange) {
    onNodeWithTag("tal$tal").performTouchInput { click(percentOffset(0.05f, 0.5f)) }
    waitForIdle()
}

/** Viser et gemt spil, som om appen lige var åbnet. */
fun Regel.aabn(spil: Spil, fortsaet: String = "Fortsæt spil") {
    lager().gemSpil(spil)
    lager().gemNavne(spil.navne)
    aabnIgen()
    trykPaa(fortsaet)
}

fun Regel.billede(navn: String) {
    val mappe = File(System.getProperty("skaermbilleder")!!).apply { mkdirs() }
    waitForIdle()
    val visning = (onAllNodes(isRoot()).fetchSemanticsNodes().last().root as ViewRootForTest).view.rootView
    val bitmap = Bitmap.createBitmap(visning.width, visning.height, Bitmap.Config.ARGB_8888)
    runOnUiThread { visning.draw(Canvas(bitmap)) }
    File(mappe, "$navn.png").outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
}

fun SemanticsNodeInteraction.ramme() = fetchSemanticsNode().boundsInRoot

/** Lukker appen helt og åbner den igen. */
fun Regel.aabnIgen() {
    activityRule.scenario.close()
    ActivityScenario.launch(MainActivity::class.java)
    vent()
}

fun Regel.erAaben(tal: Int): Boolean = lager().hentSpil()!!.let { !it.erLukket(it.aktuel!!, tal) }

/** Tjekker, at ingen tekst på skærmen er skåret af, hverken i højden eller bredden. */
fun Regel.tjekAtTekstenErHel() {
    val harTekst = SemanticsMatcher.keyIsDefined(SemanticsActions.GetTextLayoutResult)
    onAllNodes(harTekst, useUnmergedTree = true).fetchSemanticsNodes().forEach { node ->
        val layout = mutableListOf<TextLayoutResult>()
        runOnUiThread { node.config[SemanticsActions.GetTextLayoutResult].action!!(layout) }
        // Måler linjerne selv: hasVisualOverflow slår også ud, når teksten bare kunne have fået mere plads.
        layout.forEach {
            val linjer = 0 until it.lineCount
            val forHoej = it.multiParagraph.height > it.size.height + 1
            val forBred = linjer.maxOf { n -> it.getLineRight(n) - it.getLineLeft(n) } > it.size.width + 1
            val manglerTekst = it.getLineEnd(it.lineCount - 1) < it.layoutInput.text.length
            val tekst = it.layoutInput.text
            val skrift = it.layoutInput.style.fontSize
            val linjehoejde = with(density) { skrift.toPx() } * 0.95f
            val forTaet = linjer.drop(1).any { n -> it.getLineBaseline(n) - it.getLineBaseline(n - 1) < linjehoejde }
            assertFalse("Linjerne ligger oven i hinanden: $tekst", forTaet)
            assertFalse("Teksten er skåret af: $tekst", forHoej || forBred || manglerTekst)
        }
    }
}
