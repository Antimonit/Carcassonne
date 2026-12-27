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
fun GameState.turnActions(placedTile: PlacedTile): List<TurnAction> {
    val player = turn?.player ?: return emptyList()
    return listOf(TurnAction.None) + placeFigureActions(placedTile, player) + scoreAbbotActions(player)
}

private fun GameState.placeFigureActions(placedTile: PlacedTile, player: Player): List<TurnAction.PlaceFigure> =
    board.validFigurePlacements(
        placedTile = placedTile,
        currentPlayer = player,
        figureSupply = figureSupply,
    ).values.flatten()
        .map { TurnAction.PlaceFigure(placedFigure = it) }

private fun GameState.scoreAbbotActions(player: Player): List<TurnAction.ScoreAbbot> =
    board.figures.values.flatten()
        .filter { it.figure.player == player }
        .filter { it.figure.figure == Abbot }
        .map { TurnAction.ScoreAbbot(figure = it) }
