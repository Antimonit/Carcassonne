package me.khol.carcassonne.tiles.river

import me.khol.carcassonne.Tile
import me.khol.carcassonne.elements
import me.khol.carcassonne.field
import me.khol.carcassonne.river

val BB6F6 = Tile(
    name = "BB6F6",
    elements = elements {
        field { topLeft + left + bottomLeft }
        field { topRight + right + bottomRight }
        river { top + bottom }
    },
)
