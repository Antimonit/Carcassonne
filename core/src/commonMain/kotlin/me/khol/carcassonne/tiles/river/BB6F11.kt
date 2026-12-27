package me.khol.carcassonne.tiles.river

import me.khol.carcassonne.Tile
import me.khol.carcassonne.elements
import me.khol.carcassonne.field
import me.khol.carcassonne.river
import me.khol.carcassonne.road

val BB6F11 = Tile(
    name = "BB6F11",
    elements = elements {
        field { leftTop + topLeft }
        field { topRight + rightTop }
        field { rightBottom + bottomRight }
        field { leftBottom + bottomLeft }
        river { top + bottom }
        road { left + right }
    },
)

