package dk.benloesefugle.spil

/**
 * Spillet som almindelig tekst:
 * første linje er formatets version, derefter antal spillere, navnene, de nye krydser og til sidst én linje pr. tur.
 */
object Gemmeformat {
    private const val VERSION = "1"

    fun tilTekst(spil: Spil): String = buildList {
        add(VERSION)
        add(spil.navne.size.toString())
        spil.navne.forEach { add(it.replace('\n', ' ')) }
        add(spil.nye.joinToString(","))
        spil.ture.forEach { add("${it.spiller}:${it.krydser.joinToString(",")}") }
    }.joinToString("\n")

    /** Giver null, hvis teksten ikke er et gyldigt spil, så appen aldrig går ned på en ødelagt fil. */
    fun fraTekst(tekst: String): Spil? = runCatching {
        val linjer = tekst.split("\n")
        require(linjer[0] == VERSION)
        val antal = linjer[1].toInt()
        val efterNavne = 2 + antal
        Spil(
            navne = linjer.subList(2, efterNavne),
            nye = krydser(linjer[efterNavne]),
            ture = linjer.drop(efterNavne + 1).map {
                val (spiller, krydser) = it.split(":")
                Tur(spiller.toInt(), krydser(krydser))
            },
        )
    }.getOrNull()

    private fun krydser(tekst: String): Krydser = tekst.split(",").map { it.toInt() }
}
