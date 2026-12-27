package me.khol.carcassonne.tiles.basic

import me.khol.carcassonne.Boon
import me.khol.carcassonne.Element.*
import me.khol.carcassonne.Tile
import me.khol.carcassonne.add
import me.khol.carcassonne.elements

object S {

    val city = City(Boon.City.CoatOfArms) { top + right + left }
    val fieldLeft = Field(city) { bottomLeft }
    val fieldRight = Field(city) { bottomRight }
    val road = Road { bottom }

    val tile = Tile(
        name = "S",
        elements = elements {
            add(city)
            add(fieldLeft)
            add(fieldRight)
            add(road)
        },
    )
}
