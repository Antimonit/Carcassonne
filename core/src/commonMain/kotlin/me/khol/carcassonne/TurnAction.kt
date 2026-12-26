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
 * The actions the current player can choose from after placing the drawn tile as [placedTile].
 */
fun GameState.turnActions(placedTile: PlacedTile): List<TurnAction> =
    listOf(TurnAction.None) + placeFigureActions(placedTile) + scoreAbbotActions()

private fun GameState.placeFigureActions(placedTile: PlacedTile): List<TurnAction.PlaceFigure> =
    board.validFigurePlacements(
        placedTile = placedTile,
        currentPlayer = currentPlayer,
        figureSupply = figureSupply,
    ).values.flatten()
        .map { TurnAction.PlaceFigure(placedFigure = it) }

private fun GameState.scoreAbbotActions(): List<TurnAction.ScoreAbbot> =
    board.figures.values.flatten()
        .filter { it.figure.player == currentPlayer }
        .filter { it.figure.figure == Abbot }
        .map { TurnAction.ScoreAbbot(figure = it) }
