package me.khol.carcassonne.ui

import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import me.khol.carcassonne.Game
import me.khol.carcassonne.Phase
import me.khol.carcassonne.PlacedFigure
import me.khol.carcassonne.PlacedTile
import me.khol.carcassonne.TurnAction
import me.khol.carcassonne.turnActions
import me.khol.carcassonne.validFigurePlacements
import me.khol.carcassonne.validTilePlacements

/**
 * Holds the [phase] to show for the [game], along with what the current player picks for their
 * turn. Once they confirm the turn, it is handed over to [playTurn].
 *
 * Create a new one whenever the game changes.
 */
@Stable
class TurnPhaseState(
    private val game: Game,
    private val playTurn: (PlacedTile, TurnAction) -> Unit,
) {

    var phase: TurnPhase by mutableStateOf(
        value = when (val gamePhase = game.state.phase) {
            is Phase.Turn -> TurnPhase.PlacingTile(
                tile = gamePhase.tile,
                validTilePlacements = game.state.board.validTilePlacements(gamePhase.tile),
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
            validFigurePlacements = game.state.board.validFigurePlacements(
                placedTile = placedTile,
                currentPlayer = game.state.currentPlayer,
                figureSupply = game.figureSupply,
            ),
            turnActions = game.turnActions(placedTile),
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
