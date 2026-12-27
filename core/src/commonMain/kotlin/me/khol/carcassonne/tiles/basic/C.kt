package me.khol.carcassonne.tiles.basic

import me.khol.carcassonne.Element.*
import me.khol.carcassonne.Boon
import me.khol.carcassonne.Tile
import me.khol.carcassonne.add
import me.khol.carcassonne.elements

object C {

    val city = City(Boon.City.CoatOfArms) { all }

    val tile = Tile(
        name = "C",
        elements = elements {
            add(city)
        },
    )
}
