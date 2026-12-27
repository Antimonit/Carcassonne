package me.khol.carcassonne.tiles.inns

import me.khol.carcassonne.Tile
import me.khol.carcassonne.city
import me.khol.carcassonne.elements
import me.khol.carcassonne.field
import me.khol.carcassonne.road

val EF = Tile(
    name = "EF",
    elements = elements {
        val city = city { left + top }
        road { right }
        field(city) { rightTop }
        field(city) { rightBottom + bottom }
    },
)
