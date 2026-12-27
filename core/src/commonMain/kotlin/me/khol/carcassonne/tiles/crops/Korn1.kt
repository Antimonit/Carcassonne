package me.khol.carcassonne.tiles.crops

import me.khol.carcassonne.Tile
import me.khol.carcassonne.cropCircle
import me.khol.carcassonne.elements
import me.khol.carcassonne.field
import me.khol.carcassonne.road

val Korn1 = Tile(
    name = "Korn1",
    elements = elements {
        field { leftTop + top + rightTop }
        field { leftBottom + bottomLeft }
        field { rightBottom + bottomRight }
        road { right }
        road { left + bottom }
        cropCircle()
    },
)
