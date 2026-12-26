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
fun Game.turnActions(placedTile: PlacedTile): List<TurnAction> =
    listOf(TurnAction.None) + placeFigureActions(placedTile) + scoreAbbotActions()

private fun Game.placeFigureActions(placedTile: PlacedTile): List<TurnAction.PlaceFigure> =
    state.board.validFigurePlacements(
        placedTile = placedTile,
        currentPlayer = state.currentPlayer,
        figureSupply = figureSupply,
    ).values.flatten()
        .map { TurnAction.PlaceFigure(placedFigure = it) }

private fun Game.scoreAbbotActions(): List<TurnAction.ScoreAbbot> =
    state.board.figures.values.flatten()
        .filter { it.figure.player == state.currentPlayer }
        .filter { it.figure.figure == Abbot }
        .map { TurnAction.ScoreAbbot(figure = it) }
