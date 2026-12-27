package me.khol.carcassonne.tiles.crops

import me.khol.carcassonne.Tile
import me.khol.carcassonne.city
import me.khol.carcassonne.cropCircle
import me.khol.carcassonne.elements

val Korn6 = Tile(
    name = "Korn6",
    elements = elements {
        city { left + top }
        city { right + bottom }
        cropCircle()
    },
)
