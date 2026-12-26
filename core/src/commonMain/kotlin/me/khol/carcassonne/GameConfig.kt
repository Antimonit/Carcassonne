package me.khol.carcassonne

import me.khol.carcassonne.figure.Figure

data class GameConfig(
    val players: List<Player>,
    val tiles: List<Tile>,
    val maxFigureCounts: Map<Figure, Int>,
)
