package me.khol.carcassonne.tiles.basic

import me.khol.carcassonne.Element.*
import me.khol.carcassonne.Tile
import me.khol.carcassonne.add
import me.khol.carcassonne.elements

object H {

    val cityTop = City { top }
    val cityBottom = City { bottom }
    val field = Field(cityTop, cityBottom) { left + right }

    val tile = Tile(
        name = "H",
        elements = elements {
            add(cityTop)
            add(cityBottom)
            add(field)
        },
    )
}

object H_G {

    val garden = Garden
    val cityTop = City { top }
    val cityBottom = City { bottom }
    val field = Field(cityTop, cityBottom) { left + right }

    val tile = Tile(
        name = "H_G",
        elements = elements {
            add(garden)
            add(cityTop)
            add(cityBottom)
            add(field)
        },
    )
}