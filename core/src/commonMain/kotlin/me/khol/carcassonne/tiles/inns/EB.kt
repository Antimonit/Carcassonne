package me.khol.carcassonne.tiles.inns

import me.khol.carcassonne.Boon
import me.khol.carcassonne.Tile
import me.khol.carcassonne.elements
import me.khol.carcassonne.field
import me.khol.carcassonne.garden
import me.khol.carcassonne.road

val EB = Tile(
    name = "EB",
    elements = elements {
        road(Boon.Road.Inn) { right + left }
        field { leftTop + top + rightTop }
        field { leftBottom + bottom + rightBottom }
        garden()
    },
)
