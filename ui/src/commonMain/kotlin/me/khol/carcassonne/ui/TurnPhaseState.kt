package me.khol.carcassonne.ui

import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import me.khol.carcassonne.ConfirmationAction
import me.khol.carcassonne.Game
import me.khol.carcassonne.Phase
import me.khol.carcassonne.PlacedFigure
import me.khol.carcassonne.PlacedTile
import me.khol.carcassonne.confirmationActions
import me.khol.carcassonne.validFigurePlacements

/**
 * Holds the [phase] to show for the [game], along with what the current player picks for their
 * turn. Once they confirm the turn, it is handed over to [playTurn].
 *
 * Create a new one whenever the game changes.
 */
@Stable
class TurnPhaseState(
    private val game: Game,
    private val playTurn: (PlacedTile, PlacedFigure?, ConfirmationAction?) -> Unit,
) {

    var phase: TurnPhase by mutableStateOf(
        value = when (val gamePhase = game.phase) {
            is Phase.Turn -> TurnPhase.PlacingTile(
                tile = gamePhase.tile,
                validTilePlacements = gamePhase.validTilePlacements,
            )
            is Phase.Scoring -> TurnPhase.Scoring(
                scoringEvent = gamePhase.scoringEvent,
            )
            is Phase.FinalScoring -> TurnPhase.FinalScoring
        }
    )
        private set

    fun undo() {
        val phase = phase as? TurnPhase.Undoable ?: return
        this.phase = phase.undo()
    }

    fun placeTile(placedTile: PlacedTile) {
        val phase = phase as? TurnPhase.PlacingTile ?: return
        this.phase = phase.copy(placedTile = placedTile)
    }

    fun confirmTilePlacement() {
        val phase = phase as? TurnPhase.PlacingTile ?: return
        val placedTile = phase.placedTile ?: return
        this.phase = TurnPhase.PlacingFigure(
            placedTile = placedTile,
            validTilePlacements = phase.validTilePlacements,
            validFigurePlacements = game.board.validFigurePlacements(
                placedTile = placedTile,
                currentPlayer = game.currentPlayer,
                figureSupply = game.figureSupply,
            ),
            confirmationActions = game.confirmationActions(),
        )
    }

    fun placeFigure(placedFigure: PlacedFigure) {
        val phase = phase as? TurnPhase.PlacingFigure ?: return
        this.phase = phase.copy(placedFigure = placedFigure)
    }

    fun confirmFigurePlacement() {
        val phase = phase as? TurnPhase.PlacingFigure ?: return
        playTurn(phase.placedTile, phase.placedFigure, null)
    }

    fun confirmAction(action: ConfirmationAction) {
        val phase = phase as? TurnPhase.PlacingFigure ?: return
        playTurn(phase.placedTile, null, action)
    }
}
