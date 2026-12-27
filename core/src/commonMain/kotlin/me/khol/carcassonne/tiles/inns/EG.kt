package me.khol.carcassonne.tiles.inns

import me.khol.carcassonne.Tile
import me.khol.carcassonne.city
import me.khol.carcassonne.elements
import me.khol.carcassonne.field

val EG = Tile(
    name = "EG",
    elements = elements {
        val city = city { left }
        field(city) { top }
        field(city) { right + bottom }
    },
)
