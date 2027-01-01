package dk.benloesefugle.spil

const val ANTAL_TAL = 12
const val FELTER = 5
const val MINDST_SPILLERE = 2
const val FLEST_SPILLERE = 8

/** Antal krydser ved hvert tal. Plads 0 er tallet 1, plads 11 er tallet 12. */
typealias Krydser = List<Int>

val INGEN_KRYDSER: Krydser = List(ANTAL_TAL) { 0 }

/** En godkendt tur. En tur uden point har ingen krydser, men er stadig en tur. */
data class Tur(val spiller: Int, val krydser: Krydser)

/**
 * Hele spillet: navnene, de godkendte ture og de nye krydser, der endnu ikke er godkendt.
 *
 * Plader, placeringer og hvis tur det er, regnes altid ud fra turene. Derfor er det at fortryde
 * bare at fjerne den sidste tur, og det virker lige så mange gange, der er ture.
 *
 * Klassen kender intet til Android eller skærmbilleder.
 */
data class Spil(
    val navne: List<String>,
    val ture: List<Tur> = emptyList(),
    val nye: Krydser = INGEN_KRYDSER,
) {
    init {
        require(navne.size in MINDST_SPILLERE..FLEST_SPILLERE) { "Forkert antal spillere" }
        require(nye.size == ANTAL_TAL && ture.all { it.krydser.size == ANTAL_TAL && it.spiller in navne.indices })
    }

    /** De godkendte krydser for hver spiller. */
    private val plader: List<Krydser> = navne.indices.map { spiller ->
        ture.filter { it.spiller == spiller }.fold(INGEN_KRYDSER) { sum, tur -> sum.lagtTil(tur.krydser) }
    }

    /** Spillerne i den rækkefølge, de blev færdige. Når kun én mangler, får den spiller sidstepladsen. */
    val placeringer: List<Int> = buildList {
        val sidsteTur = navne.indices.associateWith { spiller -> ture.indexOfLast { it.spiller == spiller } }
        addAll(navne.indices.filter { harFuldPlade(it) }.sortedBy { sidsteTur.getValue(it) })
        if (size == navne.size - 1) add(navne.indices.first { it !in this })
    }

    val erSlut: Boolean = placeringer.size == navne.size

    /** Den spiller, der har turen, eller null når spillet er slut. Færdige spillere springes over. */
    val aktuel: Int? = if (erSlut) null else {
        val forrige = ture.lastOrNull()?.spiller ?: -1
        (1..navne.size).map { (forrige + it) % navne.size }.first { !harFuldPlade(it) }
    }

    val harNyeKrydser: Boolean get() = nye.any { it > 0 }
    val kanFortryde: Boolean get() = ture.isNotEmpty()

    private fun harFuldPlade(spiller: Int) = plader[spiller].all { it == FELTER }

    fun godkendte(spiller: Int, tal: Int): Int = plader[spiller][tal - 1]

    fun nyeKrydser(spiller: Int, tal: Int): Int = if (spiller == aktuel) nye[tal - 1] else 0

    /** Et tal er lukket med 5 krydser, også hvis nogle af dem er nye og endnu kan fjernes. */
    fun erLukket(spiller: Int, tal: Int): Boolean =
        godkendte(spiller, tal) + nyeKrydser(spiller, tal) >= FELTER

    fun antalLukkede(spiller: Int): Int = (1..ANTAL_TAL).count { erLukket(spiller, it) }

    /** Sætter ét nyt kryds ved tallet. Er tallet lukket, sker der ingenting. */
    fun saetKryds(tal: Int): Spil {
        val spiller = aktuel ?: return this
        return if (erLukket(spiller, tal)) this else medNye(tal, +1)
    }

    /** Fjerner ét nyt kryds ved tallet. Godkendte krydser røres aldrig. */
    fun fjernKryds(tal: Int): Spil = if (nye[tal - 1] == 0) this else medNye(tal, -1)

    /** Gemmer turen, også når den er uden point, og giver turen videre. */
    fun godkend(): Spil {
        val spiller = aktuel ?: return this
        return copy(ture = ture + Tur(spiller, nye), nye = INGEN_KRYDSER)
    }

    /** Går tilbage til den forrige spiller og fjerner den turs krydser. */
    fun fortrydSidsteTur(): Spil =
        if (ture.isEmpty()) this else copy(ture = ture.dropLast(1), nye = INGEN_KRYDSER)

    private fun medNye(tal: Int, aendring: Int) =
        copy(nye = nye.mapIndexed { i, antal -> if (i == tal - 1) antal + aendring else antal })

    private fun Krydser.lagtTil(andre: Krydser): Krydser = zip(andre) { a, b -> a + b }

    companion object {
        /** Starter et nyt spil. Et tomt navn bliver til "Spiller 1" osv. */
        fun nyt(navne: List<String>) =
            Spil(navne.mapIndexed { i, navn -> navn.trim().ifEmpty { standardnavn(i) } })

        fun standardnavn(spiller: Int) = "Spiller ${spiller + 1}"
    }
}
