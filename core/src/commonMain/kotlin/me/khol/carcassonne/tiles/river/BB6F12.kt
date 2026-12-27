package me.khol.carcassonne.tiles.river

import me.khol.carcassonne.Tile
import me.khol.carcassonne.elements
import me.khol.carcassonne.field
import me.khol.carcassonne.river
import me.khol.carcassonne.riverEnd

val BB6F12 = Tile(
    name = "BB6F12",
    elements = elements {
        field { all }
        river { bottom }
        riverEnd()
    },
)
