package dk.benloesefugle

import android.view.WindowManager
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import dk.benloesefugle.spil.FELTER
import dk.benloesefugle.spil.Spil
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Kører den rigtige app og trykker sig igennem den. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w800dp-h1280dp-port-hdpi")
class ForloebTest {
    @get:Rule
    val app = createAndroidComposeRule<MainActivity>()

    private fun startSpil(vararg navne: String) {
        app.trykPaa(navne.size.toString())
        navne.forEachIndexed { i, navn -> if (navn.isNotEmpty()) app.onNodeWithTag("navn${i + 1}").performTextInput(navn) }
        app.trykPaa("Start spil")
    }

    private fun gemt() = lager().hentSpil()!!

    @Test
    @Config(sdk = [26, 35])
    fun `fra start til resultat og nyt spil med samme spillere`() {
        app.onAllNodesWithText("Fortsæt spil").assertCountEquals(0)
        startSpil("Anna", "", "Carl")
        assertEquals(listOf("Anna", "Spiller 2", "Carl"), gemt().navne)
        app.onNodeWithTag("navn").assertTextContains("Anna")

        app.trykPaa("Ingen point, næste spiller")
        app.onNodeWithTag("navn").assertTextContains("Spiller 2")
        (1..12).forEach { app.trykTal(it, FELTER) }
        app.trykPaa("Godkend")
        app.onNodeWithText("Spiller 2 er færdig og får 1. pladsen!").assertIsDisplayed()
        app.onAllNodesWithTag("besked").assertCountEquals(1)
        app.mainClock.advanceTimeBy(4000)
        app.onAllNodesWithTag("besked").assertCountEquals(0)

        app.onNodeWithTag("navn").assertTextContains("Carl")
        (1..12).forEach { app.trykTal(it, FELTER) }
        app.trykPaa("Godkend")
        app.onNodeWithText("1. plads   Spiller 2").assertIsDisplayed()
        app.onNodeWithText("2. plads   Carl").assertIsDisplayed()
        app.onNodeWithText("3. plads   Anna").assertIsDisplayed()

        app.trykPaa("Fortryd sidste tur")
        app.onNodeWithTag("navn").assertTextContains("Carl")
        (1..12).forEach { app.trykTal(it, FELTER) }
        app.trykPaa("Godkend")

        app.trykPaa("Nyt spil, samme spillere")
        assertEquals(Spil.nyt(listOf("Anna", "", "Carl")), gemt())
        app.onNodeWithTag("navn").assertTextContains("Anna")
    }

    @Test
    fun `tryk saetter kryds og tryk paa et nyt kryds fjerner det`() {
        startSpil("Anna", "Bo")
        app.trykTal(6, 3)
        assertEquals(3, gemt().nyeKrydser(0, 6))
        app.onNodeWithTag("nyt6-2").performClick()
        assertEquals(2, gemt().nyeKrydser(0, 6))
        app.trykTal(6, 3)
        assertEquals(5, gemt().nyeKrydser(0, 6))
        app.onNodeWithTag("tal6").assertIsNotEnabled()
        // Rækken er lukket, men et nyt kryds kan stadig fortrydes, indtil turen er godkendt.
        app.onNodeWithTag("nyt6-5").performClick()
        assertEquals(4, gemt().nyeKrydser(0, 6))
        app.trykPaa("Godkend")
        app.trykPaa("Ingen point, næste spiller")
        app.onAllNodesWithTag("nyt6-4").assertCountEquals(0)
        app.onNodeWithTag("tal6").assertIsEnabled()
    }

    @Test
    fun `dobbelttryk paa Godkend springer ikke den naeste spiller over`() {
        startSpil("Anna", "Bo", "Carl")
        app.trykTal(6)
        app.onNodeWithText("Godkend").performClick()
        app.waitForIdle()
        app.onNodeWithText("Ingen point, næste spiller").performClick()
        app.vent()
        assertEquals(1, gemt().ture.size)
        app.onNodeWithTag("navn").assertTextContains("Bo")
    }

    @Test
    fun `andres plader kan ses men ikke aendres`() {
        startSpil("Anna", "Bo")
        app.trykTal(6, 2)
        app.trykPaa("Godkend")
        app.onNodeWithTag("spiller1").performClick()
        app.vent()
        app.onNodeWithTag("navn").assertTextContains("Anna")
        app.onNodeWithText("Kun visning").assertIsDisplayed()
        app.onNodeWithTag("tal6").assertIsNotEnabled()
        app.onNodeWithText("Fortryd sidste tur").assertIsNotEnabled()
        app.trykTal(6)
        assertEquals(2, gemt().godkendte(0, 6))
        assertTrue(!gemt().harNyeKrydser)
        app.trykPaa("Tilbage til Bo")
        app.onNodeWithTag("navn").assertTextContains("Bo")
        app.onNodeWithTag("tal6").assertIsEnabled()
    }

    @Test
    fun `spillet overlever rotation og genstart midt i en tur`() {
        startSpil("Anna", "Bo")
        app.trykTal(6, 2)
        app.activityRule.scenario.recreate()
        app.vent()
        app.onNodeWithTag("navn").assertTextContains("Anna")
        app.onNodeWithTag("nyt6-2").assertExists()

        app.aabnIgen()
        app.trykPaa("Fortsæt spil")
        app.onNodeWithTag("nyt6-2").assertExists()
        app.trykPaa("Godkend")
        assertEquals(2, gemt().godkendte(0, 6))
    }

    @Test
    fun `der spoerges foer et spil afsluttes eller overskrives`() {
        startSpil("Anna", "Bo")
        app.trykTal(6)
        app.trykPaa("Afslut")
        app.onNodeWithText("Afslut spillet?").assertExists()
        app.trykPaa("Spil videre")
        app.onNodeWithTag("nyt6-1").assertExists()

        app.activityRule.scenario.onActivity { it.onBackPressedDispatcher.onBackPressed() }
        app.vent()
        app.onNodeWithText("Afslut spillet?").assertExists()
        app.trykPaa("Spil videre")

        app.trykPaa("Afslut")
        app.onAllNodesWithText("Afslut")[1].performClick()
        app.vent()
        app.onNodeWithText("Hvor mange spillere?").assertIsDisplayed()

        // Navnene fra sidste spil står der i forvejen, og et tomt felt bliver til "Spiller 3".
        app.trykPaa("3")
        app.onNodeWithTag("navn2").assertTextContains("Bo")
        app.trykPaa("Start spil")
        app.onNodeWithText("Slet det gamle spil?").assertExists()
        app.trykPaa("Annuller")
        assertEquals(1, gemt().nyeKrydser(0, 6))
        app.trykPaa("Start spil")
        app.trykPaa("Start nyt spil")
        assertEquals(Spil.nyt(listOf("Anna", "Bo", "")), gemt())
    }

    @Test
    fun `skaermen holdes taendt og appen har ikke netadgang`() {
        app.activityRule.scenario.onActivity {
            assertTrue(it.window.attributes.flags and WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON != 0)
            val info = it.packageManager.getPackageInfo(it.packageName, android.content.pm.PackageManager.GET_PERMISSIONS)
            assertTrue(info.requestedPermissions.orEmpty().none { p -> p.startsWith("android.permission.") })
        }
    }
}
