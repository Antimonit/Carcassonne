package me.khol.carcassonne

import me.khol.carcassonne.figure.Abbot

/**
 * What a player does on their turn after placing the tile.
 */
sealed interface TurnAction {

    data object None : TurnAction

    data class PlaceFigure(
        val placedFigure: PlacedFigure,
    ) : TurnAction

    data class ScoreAbbot(
        val figure: PlacedFigure,
    ) : TurnAction
}

/**
 * The abbots the current player can score on their turn.
 */
fun Game.scoreAbbotActions(): List<TurnAction.ScoreAbbot> =
    board.figures.values.flatten()
        .filter { it.figure.player == currentPlayer }
        .filter { it.figure.figure == Abbot }
        .map { TurnAction.ScoreAbbot(figure = it) }
