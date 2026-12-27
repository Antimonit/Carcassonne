package me.khol.carcassonne.tiles.basic

import me.khol.carcassonne.Element.*
import me.khol.carcassonne.Tile
import me.khol.carcassonne.add
import me.khol.carcassonne.elements

object I {

    val cityLeft = City { left }
    val cityTop = City { top }
    val field = Field(cityLeft, cityTop) { right + bottom }

    val tile = Tile(
        name = "I",
        elements = elements {
            add(cityLeft)
            add(cityTop)
            add(field)
        },
    )
}

object I_G {

    val garden = Garden
    val cityLeft = City { left }
    val cityTop = City { top }
    val field = Field(cityLeft, cityTop) { right + bottom }

    val tile = Tile(
        name = "I_G",
        elements = elements {
            add(garden)
            add(cityLeft)
            add(cityTop)
            add(field)
        },
    )
}