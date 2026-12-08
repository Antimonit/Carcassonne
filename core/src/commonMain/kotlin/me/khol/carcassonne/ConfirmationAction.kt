package me.khol.carcassonne

import me.khol.carcassonne.figure.Abbot

/**
 * What a player can do on their turn in place of placing a figure.
 */
sealed interface ConfirmationAction {

    data class ScoreAbbot(
        val figure: PlacedFigure,
    ) : ConfirmationAction
}

/**
 * The actions the current player can choose from on their turn.
 */
fun Game.confirmationActions(): List<ConfirmationAction> =
    board.figures.values.flatten()
        .filter { it.figure.player == currentPlayer }
        .filter { it.figure.figure == Abbot }
        .map { ConfirmationAction.ScoreAbbot(figure = it) }
