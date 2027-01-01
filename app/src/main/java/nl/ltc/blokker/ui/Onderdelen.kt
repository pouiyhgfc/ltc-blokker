package nl.ltc.blokker.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import nl.ltc.blokker.R
import nl.ltc.blokker.ui.theme.LtcKleuren

@Composable
fun Kop(tekst: String) = Text(
    tekst,
    Modifier.padding(start = 4.dp, top = 22.dp, bottom = 8.dp).semantics { heading() },
    style = MaterialTheme.typography.titleLarge,
)

@Composable
fun Vlak(inhoud: @Composable ColumnScope.() -> Unit) = Column(
    Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(LtcKleuren.vlak2),
    content = inhoud,
)

@Composable
fun Rij(modifier: Modifier = Modifier, inhoud: @Composable RowScope.() -> Unit) = Row(
    modifier.fillMaxWidth().heightIn(min = 60.dp).padding(horizontal = 16.dp, vertical = 10.dp),
    horizontalArrangement = Arrangement.spacedBy(14.dp),
    verticalAlignment = Alignment.CenterVertically,
    content = inhoud,
)

@Composable
fun RowScope.Tekst(titel: String, uitleg: String? = null) = Column(Modifier.weight(1f)) {
    Text(titel, style = MaterialTheme.typography.titleMedium)
    if (uitleg != null) Text(uitleg, style = MaterialTheme.typography.bodyMedium, color = LtcKleuren.neutraal)
}

@Composable
fun SchakelRij(titel: String, uitleg: String?, aan: Boolean, zet: (Boolean) -> Unit) =
    Rij(Modifier.toggleable(aan, role = Role.Switch, onValueChange = zet)) {
        Tekst(titel, uitleg)
        Switch(
            aan, null,
            colors = SwitchDefaults.colors(
                uncheckedTrackColor = LtcKleuren.vlak4, uncheckedThumbColor = LtcKleuren.neutraal, uncheckedBorderColor = LtcKleuren.vlak4,
            ),
        )
    }

@Composable
fun DoorRij(titel: String, uitleg: String?, klik: () -> Unit) = Rij(Modifier.clickable(role = Role.Button, onClick = klik)) {
    Tekst(titel, uitleg)
    Icon(painterResource(R.drawable.ic_verder), null, Modifier.size(22.dp), tint = LtcKleuren.neutraal)
}

@Composable
fun Knop(tekst: String, klik: () -> Unit) = Text(
    tekst,
    Modifier.clip(RoundedCornerShape(24.dp)).background(LtcKleuren.accent).clickable(role = Role.Button, onClick = klik)
        .heightIn(min = 48.dp).padding(horizontal = 18.dp, vertical = 14.dp),
    style = MaterialTheme.typography.labelLarge, color = LtcKleuren.vlak0,
)

@Composable
fun StilleKnop(tekst: String, klik: () -> Unit) = Text(
    tekst,
    Modifier.clip(RoundedCornerShape(24.dp)).background(LtcKleuren.vlak4).clickable(role = Role.Button, onClick = klik)
        .heightIn(min = 48.dp).padding(horizontal = 18.dp, vertical = 14.dp),
    style = MaterialTheme.typography.labelLarge,
)

@Composable
fun Balk(titel: String, terug: () -> Unit) = Row(
    Modifier.fillMaxWidth().padding(top = 8.dp, bottom = 8.dp), verticalAlignment = Alignment.CenterVertically,
) {
    IconButton(terug) { Icon(painterResource(R.drawable.ic_terug), "Back") }
    Text(titel, Modifier.padding(start = 4.dp), style = MaterialTheme.typography.headlineSmall)
}
