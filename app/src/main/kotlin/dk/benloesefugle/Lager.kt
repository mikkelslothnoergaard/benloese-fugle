package dk.benloesefugle

import android.annotation.SuppressLint
import android.content.Context
import dk.benloesefugle.spil.Gemmeformat
import dk.benloesefugle.spil.Spil

/** Gemmer spillet og de sidst brugte navne på selve tabletten eller telefonen. */
class Lager(context: Context) {
    private val fil = context.getSharedPreferences("benloese-fugle", Context.MODE_PRIVATE)

    fun hentSpil(): Spil? = fil.getString(SPIL, null)?.let(Gemmeformat::fraTekst)

    fun gemSpil(spil: Spil) = gem(SPIL, Gemmeformat.tilTekst(spil))

    /** Navnene, som de blev skrevet i sidste spil. Tomme felter er stadig tomme. */
    fun hentNavne(): List<String> = fil.getString(NAVNE, null)?.split("\n").orEmpty()

    fun gemNavne(navne: List<String>) = gem(NAVNE, navne.joinToString("\n"))

    // commit() venter, til det er skrevet. Så går intet tabt, selv om strømmen forsvinder lige efter et tryk.
    @SuppressLint("ApplySharedPref", "UseKtx")
    private fun gem(noegle: String, tekst: String) {
        fil.edit().putString(noegle, tekst).commit()
    }

    private companion object {
        const val SPIL = "spil"
        const val NAVNE = "navne"
    }
}
