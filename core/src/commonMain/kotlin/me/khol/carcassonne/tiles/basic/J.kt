package me.khol.carcassonne.tiles.basic

import me.khol.carcassonne.Element.*
import me.khol.carcassonne.Tile
import me.khol.carcassonne.add
import me.khol.carcassonne.elements

object J {

    val city = City { top }
    val fieldTop = Field(city) { left + bottomLeft + rightTop }
    val fieldBottom = Field { bottomRight + rightBottom }
    val road = Road { bottom + right }

    val tile = Tile(
        name = "J",
        elements = elements {
            add(city)
            add(fieldTop)
            add(fieldBottom)
            add(road)
        },
    )
}
