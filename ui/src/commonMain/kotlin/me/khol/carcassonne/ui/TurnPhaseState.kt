package me.khol.carcassonne.ui

import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import me.khol.carcassonne.GameState
import me.khol.carcassonne.PlacedFigure
import me.khol.carcassonne.PlacedTile
import me.khol.carcassonne.TurnAction
import me.khol.carcassonne.turnActions
import me.khol.carcassonne.validFigurePlacements
import me.khol.carcassonne.validTilePlacements

/**
 * Holds the [phase] to show for the [state], along with what the current player picks for their
 * turn. Once they confirm the turn, it is handed over to [playTurn].
 *
 * Create a new one whenever the game changes.
 */
@Stable
class TurnPhaseState(
    private val state: GameState,
    private val playTurn: (PlacedTile, TurnAction) -> Unit,
) {

    var phase: TurnPhase by mutableStateOf(
        value = run {
            val turn = state.turn
            val scoring = turn?.scoring
            when {
                turn == null -> TurnPhase.FinalScoring
                scoring != null -> TurnPhase.Scoring(
                    scoringEvent = scoring,
                )
                else -> TurnPhase.PlacingTile(
                    tile = turn.tile,
                    validTilePlacements = state.board.validTilePlacements(turn.tile),
                )
            }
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
        val turn = state.turn ?: return
        this.phase = TurnPhase.PlacingFigure(
            placedTile = placedTile,
            validTilePlacements = phase.validTilePlacements,
            validFigurePlacements = state.board.validFigurePlacements(
                placedTile = placedTile,
                currentPlayer = turn.player,
                figureSupply = state.figureSupply,
            ),
            turnActions = state.turnActions(placedTile),
        )
    }

    fun placeFigure(placedFigure: PlacedFigure) {
        val phase = phase as? TurnPhase.PlacingFigure ?: return
        this.phase = phase.copy(placedFigure = placedFigure)
    }

    fun confirmFigurePlacement() {
        val phase = phase as? TurnPhase.PlacingFigure ?: return
        val action = phase.placedFigure?.let(TurnAction::PlaceFigure) ?: TurnAction.None
        playTurn(phase.placedTile, action)
    }

    fun confirmAction(action: TurnAction) {
        val phase = phase as? TurnPhase.PlacingFigure ?: return
        playTurn(phase.placedTile, action)
    }
}
