package me.khol.carcassonne.tiles.inns

import me.khol.carcassonne.Boon
import me.khol.carcassonne.Tile
import me.khol.carcassonne.elements
import me.khol.carcassonne.field
import me.khol.carcassonne.road

val EA = Tile(
    name = "EA",
    elements = elements {
        road(Boon.Road.Inn) { bottom + left }
        field { leftBottom + bottomLeft }
        field { leftTop + top + right + bottomRight }
    },
)
