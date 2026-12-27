package me.khol.carcassonne.tiles.river

import me.khol.carcassonne.Tile
import me.khol.carcassonne.elements
import me.khol.carcassonne.field
import me.khol.carcassonne.monastery
import me.khol.carcassonne.river
import me.khol.carcassonne.road

val BB6F8 = Tile(
    name = "BB6F8",
    elements = elements {
        field { leftTop + top + rightTop }
        field { leftBottom + bottomLeft }
        field { rightBottom + bottomRight }
        river { left + right }
        road { bottom }
        monastery()
    },
)
