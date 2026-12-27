package me.khol.carcassonne.tiles.crops

import me.khol.carcassonne.Tile
import me.khol.carcassonne.city
import me.khol.carcassonne.cropCircle
import me.khol.carcassonne.elements
import me.khol.carcassonne.field
import me.khol.carcassonne.road

val Korn4 = Tile(
    name = "Korn4",
    elements = elements {
        val city = city { top }
        field(city) { leftTop + rightTop }
        field { leftBottom + rightBottom + bottom }
        road { left }
        road { right }
        cropCircle()
    },
)
