package dk.benloesefugle.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

/** En stor knap, hvor teksten selv bliver mindre, hvis der er for lidt plads. */
@Composable
fun StorKnap(
    tekst: String,
    vedTryk: () -> Unit,
    modifier: Modifier = Modifier,
    farve: Color = Farver.groen,
    stoersteTekst: TextUnit = 26.sp,
    aktiv: Boolean = true,
) {
    Button(
        onClick = vedTryk,
        modifier = modifier,
        enabled = aktiv,
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.buttonColors(containerColor = farve, contentColor = Color.White),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
    ) { Knaptekst(tekst, stoersteTekst) }
}

/** En rolig knap med kant til det, der ikke er det næste naturlige tryk. */
@Composable
fun StilleKnap(
    tekst: String,
    vedTryk: () -> Unit,
    modifier: Modifier = Modifier,
    stoersteTekst: TextUnit = 24.sp,
    aktiv: Boolean = true,
) {
    Button(
        onClick = vedTryk,
        modifier = modifier,
        enabled = aktiv,
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = Farver.flade,
            contentColor = Farver.tekst,
            disabledContainerColor = Color.Transparent,
            disabledContentColor = Farver.kant,
        ),
        border = BorderStroke(2.dp, if (aktiv) Farver.kant else Farver.lukket),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
    ) { Knaptekst(tekst, stoersteTekst) }
}

@Composable
private fun Knaptekst(tekst: String, stoerste: TextUnit) = Text(
    text = tekst,
    autoSize = TextAutoSize.StepBased(minFontSize = 12.sp, maxFontSize = stoerste, stepSize = 1.sp),
    fontWeight = FontWeight.Bold,
    textAlign = TextAlign.Center,
    maxLines = 2,
    lineHeight = 1.15.em,
)

@Composable
fun Bekraeft(
    titel: String,
    tekst: String,
    ja: String,
    nej: String,
    vedJa: () -> Unit,
    vedNej: () -> Unit,
) = AlertDialog(
    onDismissRequest = vedNej,
    title = { Text(titel, fontSize = 26.sp, fontWeight = FontWeight.Bold) },
    text = { Text(tekst, fontSize = 20.sp, lineHeight = 28.sp) },
    confirmButton = { StorKnap(ja, vedJa, Modifier.height(56.dp), stoersteTekst = 20.sp) },
    dismissButton = { StilleKnap(nej, vedNej, Modifier.height(56.dp), stoersteTekst = 20.sp) },
)

/**
 * Giver false et kort øjeblik efter, at [noegle] er ændret. Så rammer et dobbelttryk på "Godkend"
 * ikke også den knap, der lige er dukket op under fingeren.
 */
@Composable
fun klarTilTryk(noegle: Any?): Boolean {
    val klar = remember(noegle) { mutableStateOf(false) }
    LaunchedEffect(noegle) {
        delay(500)
        klar.value = true
    }
    return klar.value
}
