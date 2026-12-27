package me.khol.carcassonne.tiles.crops

import me.khol.carcassonne.Tile
import me.khol.carcassonne.city
import me.khol.carcassonne.cropCircle
import me.khol.carcassonne.elements
import me.khol.carcassonne.field

val Korn5 = Tile(
    name = "Korn5",
    elements = elements {
        val cityTop = city { top }
        val cityBottom = city { bottom }
        field(cityTop, cityBottom) { left }
        field(cityTop, cityBottom) { right }
        cropCircle()
    },
)
