package me.khol.carcassonne.tiles.inns

import me.khol.carcassonne.Tile
import me.khol.carcassonne.city
import me.khol.carcassonne.elements
import me.khol.carcassonne.field

val EO = Tile(
    name = "EO",
    elements = elements {
        val cityTop = city { top }
        val cityRight = city { right }
        val cityLeft = city { left }
        field(cityTop, cityRight, cityLeft) { bottom }
    },
)
