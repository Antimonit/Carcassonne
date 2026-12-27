package me.khol.carcassonne.tiles.river

import me.khol.carcassonne.Tile
import me.khol.carcassonne.elements
import me.khol.carcassonne.field
import me.khol.carcassonne.river

val BB6F7 = Tile(
    name = "BB6F7",
    elements = elements {
        field { topLeft + leftTop }
        field { topRight + right + bottom + leftBottom }
        river { top + left }
    },
)
