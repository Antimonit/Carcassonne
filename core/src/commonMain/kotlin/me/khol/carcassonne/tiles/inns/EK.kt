package me.khol.carcassonne.tiles.inns

import me.khol.carcassonne.Boon
import me.khol.carcassonne.Tile
import me.khol.carcassonne.city
import me.khol.carcassonne.elements

val EK = Tile(
    name = "EK",
    elements = elements {
        city(Boon.City.Cathedral) { all }
    },
)
