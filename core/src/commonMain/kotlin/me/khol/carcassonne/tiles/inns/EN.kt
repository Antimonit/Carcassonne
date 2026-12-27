package me.khol.carcassonne.tiles.inns

import me.khol.carcassonne.Boon
import me.khol.carcassonne.Tile
import me.khol.carcassonne.city
import me.khol.carcassonne.elements
import me.khol.carcassonne.field
import me.khol.carcassonne.road

val EN = Tile(
    name = "EN",
    elements = elements {
        val city = city { left + top }
        road(Boon.Road.Inn) { bottom }
        field(city) { right + bottomRight }
        field(city) { bottomLeft }
    },
)
