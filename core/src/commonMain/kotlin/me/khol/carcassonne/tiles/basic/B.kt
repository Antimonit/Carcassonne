package me.khol.carcassonne.tiles.basic

import me.khol.carcassonne.Element.*
import me.khol.carcassonne.Tile
import me.khol.carcassonne.add
import me.khol.carcassonne.elements

object B {
    val field = Field { all }
    val monastery = Monastery

    val tile = Tile(
        name = "B",
        elements = elements {
            add(field)
            add(monastery)
        },
    )
}
