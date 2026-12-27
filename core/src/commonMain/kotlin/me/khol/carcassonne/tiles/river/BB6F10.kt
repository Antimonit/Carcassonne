package me.khol.carcassonne.tiles.river

import me.khol.carcassonne.Tile
import me.khol.carcassonne.elements
import me.khol.carcassonne.field
import me.khol.carcassonne.garden
import me.khol.carcassonne.river

val BB6F10 = Tile(
    name = "BB6F10",
    elements = elements {
        field { rightTop + bottomLeft + left + top }
        field { bottomRight + rightBottom }
        river { right + bottom }
        garden()
    },
)
