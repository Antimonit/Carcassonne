package me.khol.carcassonne.tiles.inns

import me.khol.carcassonne.Boon
import me.khol.carcassonne.Tile
import me.khol.carcassonne.city
import me.khol.carcassonne.elements
import me.khol.carcassonne.field

val EP = Tile(
    name = "EP",
    elements = elements {
        val cityTopRight = city(Boon.City.CoatOfArms) { top + right }
        val cityLeft = city { left }
        field(cityTopRight, cityLeft) { bottom }
    },
)
