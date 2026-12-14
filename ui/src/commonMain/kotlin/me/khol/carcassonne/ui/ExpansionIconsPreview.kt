package me.khol.carcassonne.ui

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import me.khol.carcassonne.ui.generated.resources.Res
import me.khol.carcassonne.ui.generated.resources.ic_expansion_abbey_mayor
import me.khol.carcassonne.ui.generated.resources.ic_expansion_abbot
import me.khol.carcassonne.ui.generated.resources.ic_expansion_base_set
import me.khol.carcassonne.ui.generated.resources.ic_expansion_bridges_castles_bazaars
import me.khol.carcassonne.ui.generated.resources.ic_expansion_corn_circles
import me.khol.carcassonne.ui.generated.resources.ic_expansion_ferries
import me.khol.carcassonne.ui.generated.resources.ic_expansion_flier
import me.khol.carcassonne.ui.generated.resources.ic_expansion_gold_mines
import me.khol.carcassonne.ui.generated.resources.ic_expansion_inns_cathedrals
import me.khol.carcassonne.ui.generated.resources.ic_expansion_mage_witch
import me.khol.carcassonne.ui.generated.resources.ic_expansion_meeple_large
import me.khol.carcassonne.ui.generated.resources.ic_expansion_messengers
import me.khol.carcassonne.ui.generated.resources.ic_expansion_princess_dragon
import me.khol.carcassonne.ui.generated.resources.ic_expansion_river
import me.khol.carcassonne.ui.generated.resources.ic_expansion_robbers
import me.khol.carcassonne.ui.generated.resources.ic_expansion_traders_builders
import org.jetbrains.compose.resources.painterResource

@Preview
@Composable
private fun ExpansionIconsPreview() {
    val icons = listOf(
        "Base set" to Res.drawable.ic_expansion_base_set,
        "River" to Res.drawable.ic_expansion_river,
        "Abbot" to Res.drawable.ic_expansion_abbot,
        "Inns & Cathedrals" to Res.drawable.ic_expansion_inns_cathedrals,
        "Large meeple" to Res.drawable.ic_expansion_meeple_large,
        "Traders & Builders" to Res.drawable.ic_expansion_traders_builders,
        "Princess & Dragon" to Res.drawable.ic_expansion_princess_dragon,
        "Abbey & Mayor" to Res.drawable.ic_expansion_abbey_mayor,
        "Bridges, Castles & Bazaars" to Res.drawable.ic_expansion_bridges_castles_bazaars,
        "Flier" to Res.drawable.ic_expansion_flier,
        "Messengers" to Res.drawable.ic_expansion_messengers,
        "Ferries" to Res.drawable.ic_expansion_ferries,
        "Gold mines" to Res.drawable.ic_expansion_gold_mines,
        "Mage & Witch" to Res.drawable.ic_expansion_mage_witch,
        "Robbers" to Res.drawable.ic_expansion_robbers,
        "Corn circles" to Res.drawable.ic_expansion_corn_circles,
    )
    MaterialTheme {
        Surface {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.padding(16.dp),
            ) {
                icons.forEach { [name, icon] ->
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.width(64.dp),
                    ) {
                        Icon(
                            painter = painterResource(icon),
                            contentDescription = name,
                            modifier = Modifier
                                .border(1.dp, Color.Red)
                                .padding(8.dp)
                                .size(48.dp),
                        )
                        Text(
                            text = name,
                            style = MaterialTheme.typography.labelSmall,
                            textAlign = TextAlign.Center,
                        )
                    }
                }
            }
        }
    }
}
