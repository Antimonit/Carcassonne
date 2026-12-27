package me.khol.carcassonne.tiles.inns

import me.khol.carcassonne.Boon
import me.khol.carcassonne.Tile
import me.khol.carcassonne.city
import me.khol.carcassonne.elements
import me.khol.carcassonne.field
import me.khol.carcassonne.road

val EL = Tile(
    name = "EL",
    elements = elements {
        val city = city(Boon.City.CoatOfArms) { left + top }
        road(Boon.Road.Inn) { right + bottom }
        field(city) { rightTop + bottomLeft }
        field { rightBottom + bottomRight }
    },
)
