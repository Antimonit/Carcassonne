package me.khol.carcassonne.tiles.inns

import me.khol.carcassonne.Tile
import me.khol.carcassonne.city
import me.khol.carcassonne.elements
import me.khol.carcassonne.field
import me.khol.carcassonne.road

val EJ = Tile(
    name = "EJ",
    elements = elements {
        val city = city { top }
        road { bottom }
        field(city) { right + bottomRight }
        field(city) { left + bottomLeft }
    },
)
