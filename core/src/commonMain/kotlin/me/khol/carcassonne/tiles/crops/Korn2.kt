package me.khol.carcassonne.tiles.crops

import me.khol.carcassonne.Tile
import me.khol.carcassonne.cropCircle
import me.khol.carcassonne.elements
import me.khol.carcassonne.field
import me.khol.carcassonne.road

val Korn2 = Tile(
    name = "Korn2",
    elements = elements {
        field { leftBottom + bottomLeft }
        field { leftTop + topLeft + rightBottom + bottomRight }
        field { topRight + rightTop }
        road { top }
        road { right }
        road { left + bottom }
        cropCircle()
    },
)
