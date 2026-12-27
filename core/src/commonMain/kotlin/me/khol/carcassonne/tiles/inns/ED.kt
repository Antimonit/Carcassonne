package me.khol.carcassonne.tiles.inns

import me.khol.carcassonne.Tile
import me.khol.carcassonne.elements
import me.khol.carcassonne.field
import me.khol.carcassonne.monastery
import me.khol.carcassonne.road

val ED = Tile(
    name = "ED",
    elements = elements {
        road { right }
        road { left }
        field { leftTop + top + rightTop }
        field { leftBottom + bottom + rightBottom }
        monastery()
    },
)
