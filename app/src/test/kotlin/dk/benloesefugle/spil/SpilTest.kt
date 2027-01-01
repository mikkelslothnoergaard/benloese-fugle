package dk.benloesefugle.spil

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

private const val ANNA = 0
private const val BO = 1
private const val CARL = 2

class SpilTest {
    private val spil = Spil.nyt(listOf("Anna", "Bo", "Carl"))

    private fun Spil.kryds(tal: Int, antal: Int = 1) = (1..antal).fold(this) { s, _ -> s.saetKryds(tal) }
    private fun Spil.ingenPoint() = godkend()

    /** Den aktuelle spiller lukker alt på én gang. Det kan ikke ske ved bordet, men reglerne er de samme. */
    private fun Spil.lukAlt() = (1..ANTAL_TAL).fold(this) { s, tal -> s.kryds(tal, FELTER) }.godkend()

    // Højst 5 krydser

    @Test
    fun `der kan hoejst vaere 5 krydser i en raekke`() {
        val fuld = spil.kryds(6, 9)
        assertEquals(5, fuld.nyeKrydser(ANNA, 6))
        assertSame(fuld, fuld.saetKryds(6))
    }

    @Test
    fun `graensen paa 5 gaelder godkendte og nye krydser tilsammen`() {
        val s = spil.kryds(6, 3).godkend().ingenPoint().ingenPoint().kryds(6, 4)
        assertEquals(3, s.godkendte(ANNA, 6))
        assertEquals(2, s.nyeKrydser(ANNA, 6))
    }

    // Lukning af tal

    @Test
    fun `et tal lukker ved 5 krydser og ikke foer`() {
        assertFalse(spil.kryds(6, 4).erLukket(ANNA, 6))
        assertTrue(spil.kryds(6, 5).erLukket(ANNA, 6))
        assertEquals(1, spil.kryds(6, 5).antalLukkede(ANNA))
    }

    @Test
    fun `et tal der er lukket hos en spiller er stadig aabent hos de andre`() {
        val s = spil.kryds(6, 5).godkend()
        assertTrue(s.erLukket(ANNA, 6))
        assertFalse(s.erLukket(BO, 6))
        assertFalse(s.erLukket(CARL, 6))
        assertEquals(1, s.kryds(6).nyeKrydser(BO, 6))
    }

    // Flere tal i samme tur

    @Test
    fun `flere tal i samme tur gemmes sammen`() {
        val s = spil.kryds(6, 3).kryds(2).kryds(12, 2).godkend()
        assertEquals(listOf(0, 1, 0, 0, 0, 3, 0, 0, 0, 0, 0, 2), (1..12).map { s.godkendte(ANNA, it) })
        assertEquals(1, s.ture.size)
    }

    @Test
    fun `et nyt kryds kan fjernes igen`() {
        val s = spil.kryds(6, 3).fjernKryds(6)
        assertEquals(2, s.nyeKrydser(ANNA, 6))
        assertFalse(s.fjernKryds(6).fjernKryds(6).harNyeKrydser)
    }

    @Test
    fun `godkendte krydser kan ikke fjernes`() {
        val s = spil.kryds(6, 3).godkend().ingenPoint().ingenPoint()
        assertEquals(ANNA, s.aktuel)
        assertSame(s, s.fjernKryds(6))
        assertEquals(3, s.godkendte(ANNA, 6))
    }

    // Turskifte og tur uden point

    @Test
    fun `turen gaar paa skift og begynder forfra`() {
        assertEquals(
            listOf(ANNA, BO, CARL, ANNA),
            generateSequence(spil) { it.kryds(1).godkend() }.take(4).map { it.aktuel }.toList(),
        )
    }

    @Test
    fun `nye krydser foelger ikke med til naeste spiller`() {
        val s = spil.kryds(6, 3).godkend()
        assertFalse(s.harNyeKrydser)
        assertEquals(0, s.godkendte(BO, 6))
    }

    @Test
    fun `en tur uden point giver ingen krydser men skifter tur`() {
        val s = spil.ingenPoint()
        assertEquals(BO, s.aktuel)
        assertEquals(INGEN_KRYDSER, s.ture.single().krydser)
        assertTrue((1..12).all { s.godkendte(ANNA, it) == 0 })
    }

    // Fortryd

    @Test
    fun `fortryd gaar tilbage til forrige spiller og fjerner turens krydser`() {
        val foer = spil.kryds(6, 2).godkend()
        val s = foer.kryds(3, 4).godkend().fortrydSidsteTur()
        assertEquals(BO, s.aktuel)
        assertEquals(0, s.godkendte(BO, 3))
        assertEquals(2, s.godkendte(ANNA, 6))
        assertEquals(foer, s)
    }

    @Test
    fun `fortryd virker flere gange i traek helt til start`() {
        val s = spil.kryds(1).godkend().ingenPoint().kryds(3).godkend().kryds(4).godkend()
        val tilbage = generateSequence(s) { it.fortrydSidsteTur() }.take(5).toList()
        assertEquals(listOf(BO, ANNA, CARL, BO, ANNA), tilbage.map { it.aktuel })
        assertEquals(spil, tilbage.last())
        assertFalse(spil.kanFortryde)
        assertSame(spil, spil.fortrydSidsteTur())
    }

    @Test
    fun `fortryd aabner et lukket tal igen`() {
        val s = spil.kryds(6, 5).godkend().fortrydSidsteTur()
        assertFalse(s.erLukket(ANNA, 6))
    }

    @Test
    fun `fortryd virker efter at spillet er slut og fjerner placeringerne`() {
        val naestenSlut = spil.lukAlt()
        val slut = naestenSlut.lukAlt()
        assertTrue(slut.erSlut)
        val s = slut.fortrydSidsteTur()
        assertEquals(naestenSlut, s)
        assertFalse(s.erSlut)
        assertEquals(BO, s.aktuel)
        assertEquals(listOf(ANNA), s.placeringer)
        assertEquals(emptyList<Int>(), s.fortrydSidsteTur().placeringer)
        assertEquals(ANNA, s.fortrydSidsteTur().aktuel)
    }

    // Spring over færdige spillere

    @Test
    fun `faerdige spillere springes over`() {
        val s = spil.lukAlt()
        assertEquals(
            listOf(BO, CARL, BO, CARL),
            generateSequence(s) { it.ingenPoint() }.take(4).map { it.aktuel }.toList(),
        )
    }

    @Test
    fun `fortryd gaar forbi en faerdig spiller tilbage til den der havde turen`() {
        val s = spil.lukAlt().ingenPoint().ingenPoint()
        assertEquals(BO, s.aktuel)
        assertEquals(CARL, s.fortrydSidsteTur().aktuel)
    }

    // Placeringer

    @Test
    fun `man er foerst faerdig naar turen er godkendt`() {
        val fuld = (1..ANTAL_TAL).fold(spil) { s, tal -> s.kryds(tal, FELTER) }
        assertEquals(12, fuld.antalLukkede(ANNA))
        assertEquals(emptyList<Int>(), fuld.placeringer)
        assertEquals(ANNA, fuld.aktuel)
        assertEquals(listOf(ANNA), fuld.godkend().placeringer)
    }

    @Test
    fun `11 lukkede tal er ikke nok`() {
        val s = (1..11).fold(spil) { s, tal -> s.kryds(tal, FELTER) }.kryds(12, 4).godkend()
        assertEquals(emptyList<Int>(), s.placeringer)
    }

    @Test
    fun `placeringer foelger raekkefoelgen og den sidste faar sidstepladsen`() {
        val s = spil.ingenPoint().lukAlt().ingenPoint().ingenPoint()
        assertEquals(listOf(BO), s.placeringer)
        assertEquals(CARL, s.aktuel)
        val slut = s.lukAlt()
        assertEquals(listOf(BO, CARL, ANNA), slut.placeringer)
        assertTrue(slut.erSlut)
        assertNull(slut.aktuel)
        assertSame(slut, slut.saetKryds(1))
        assertSame(slut, slut.godkend())
    }

    @Test
    fun `med to spillere slutter spillet naar den foerste er faerdig`() {
        val s = Spil.nyt(listOf("Anna", "Bo")).ingenPoint().lukAlt()
        assertTrue(s.erSlut)
        assertEquals(listOf(BO, ANNA), s.placeringer)
    }

    @Test
    fun `otte spillere faar hver sin plads`() {
        val slut = generateSequence(Spil.nyt(List(8) { "" })) { it.lukAlt() }.first { it.erSlut }
        assertEquals((0..7).toList(), slut.placeringer)
        assertEquals(7, slut.ture.size)
    }

    // Navne og gemning

    @Test
    fun `tomme navne bliver til Spiller og nummer`() {
        assertEquals(listOf("Spiller 1", "Bo", "Spiller 3"), Spil.nyt(listOf("", " Bo ", "  ")).navne)
    }

    @Test
    fun `et gemt spil er helt det samme naar det hentes`() {
        val s = spil.kryds(6, 3).kryds(1).godkend().ingenPoint().kryds(12, 2)
        assertEquals(s, Gemmeformat.fraTekst(Gemmeformat.tilTekst(s)))
        assertEquals(spil, Gemmeformat.fraTekst(Gemmeformat.tilTekst(spil)))
        val slut = spil.lukAlt().lukAlt()
        assertEquals(slut, Gemmeformat.fraTekst(Gemmeformat.tilTekst(slut)))
    }

    @Test
    fun `en oedelagt fil giver intet spil i stedet for et nedbrud`() {
        val hel = Gemmeformat.tilTekst(spil.kryds(6).godkend())
        listOf("", "1", "2\n3", "vrøvl", hel.dropLast(4), hel.replace("0:", "9:")).forEach {
            assertNull(it, Gemmeformat.fraTekst(it))
        }
    }
}
