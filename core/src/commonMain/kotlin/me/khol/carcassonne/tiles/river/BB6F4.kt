package me.khol.carcassonne.tiles.river

import me.khol.carcassonne.Tile
import me.khol.carcassonne.elements
import me.khol.carcassonne.field
import me.khol.carcassonne.river

val BB6F4 = Tile(
    name = "BB6F4",
    elements = elements {
        field { leftTop + top + rightTop }
        field { rightBottom + bottom + leftBottom }
        river { left + right }
    },
)
