package dk.benloesefugle.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dk.benloesefugle.spil.Spil

private const val LAENGSTE_NAVN = 20

@Composable
fun NavneSkaerm(
    antal: Int,
    sidsteNavne: List<String>,
    vedStart: (List<String>) -> Unit,
    vedTilbage: () -> Unit,
) {
    var navne by rememberSaveable { mutableStateOf(List(antal) { sidsteNavne.getOrElse(it) { "" } }) }

    @Composable
    fun Felter(modifier: Modifier) = Column(
        modifier.widthIn(max = 640.dp).verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        navne.forEachIndexed { i, navn ->
            OutlinedTextField(
                value = navn,
                onValueChange = { nyt ->
                    navne = navne.mapIndexed { j, gammelt -> if (i == j) nyt.take(LAENGSTE_NAVN) else gammelt }
                },
                modifier = Modifier.fillMaxWidth().testTag("navn${i + 1}"),
                textStyle = TextStyle(fontSize = 24.sp),
                prefix = { Text("${i + 1}.  ", fontSize = 24.sp, fontWeight = FontWeight.Bold) },
                placeholder = { Text(Spil.standardnavn(i), fontSize = 24.sp, color = Farver.lukketTekst) },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Farver.flade,
                    unfocusedContainerColor = Farver.flade,
                ),
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Words,
                    autoCorrectEnabled = false,
                    imeAction = if (i == antal - 1) ImeAction.Done else ImeAction.Next,
                ),
            )
        }
    }

    @Composable
    fun Overskrift() = Column(Modifier.widthIn(max = 640.dp).fillMaxWidth()) {
        Text("Hvem spiller?", fontSize = 32.sp, fontWeight = FontWeight.Bold)
        Text("Øverst begynder.", fontSize = 20.sp)
    }

    BoxWithConstraints(Modifier.fillMaxSize().padding(16.dp), contentAlignment = Alignment.TopCenter) {
        if (maxWidth > maxHeight) {
            Row(horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                Felter(Modifier.weight(1.6f).fillMaxHeight())
                Column(Modifier.weight(1f).fillMaxHeight().widthIn(max = 420.dp), Arrangement.spacedBy(12.dp)) {
                    Overskrift()
                    StorKnap("Start spil", { vedStart(navne) }, Modifier.fillMaxWidth().height(72.dp))
                    StilleKnap("Tilbage", vedTilbage, Modifier.fillMaxWidth().height(56.dp))
                }
            }
        } else {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Overskrift()
                Felter(Modifier.weight(1f, fill = false))
                Row(Modifier.widthIn(max = 640.dp), Arrangement.spacedBy(12.dp)) {
                    StilleKnap("Tilbage", vedTilbage, Modifier.weight(1f).height(72.dp))
                    StorKnap("Start spil", { vedStart(navne) }, Modifier.weight(2f).height(72.dp))
                }
            }
        }
    }
}
