package me.khol.carcassonne.tiles.river

import me.khol.carcassonne.Tile
import me.khol.carcassonne.elements
import me.khol.carcassonne.field
import me.khol.carcassonne.river
import me.khol.carcassonne.riverStart

val BB6F1 = Tile(
    name = "BB6F1",
    elements = elements {
        field { all }
        river { bottom }
        riverStart()
    },
)
