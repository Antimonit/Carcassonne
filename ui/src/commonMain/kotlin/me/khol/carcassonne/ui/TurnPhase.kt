package me.khol.carcassonne.ui

import me.khol.carcassonne.ConfirmationAction
import me.khol.carcassonne.Coordinates
import me.khol.carcassonne.History
import me.khol.carcassonne.PlacedFigure
import me.khol.carcassonne.PlacedTile
import me.khol.carcassonne.RotatedElement
import me.khol.carcassonne.Tile

sealed interface TurnPhase {

    interface Undoable {

        fun undo(): TurnPhase
    }

    data class PlacingTile(
        val tile: Tile,
        val validTilePlacements: Map<Coordinates, List<PlacedTile>>,
        val placedTile: PlacedTile? = null,
    ) : TurnPhase, Undoable {

        init {
            check(placedTile == null || placedTile in validTilePlacements.getValue(placedTile.coordinates)) {
                "Can not place $tile as $placedTile. Can place only as $validTilePlacements."
            }
        }

        override fun undo(): TurnPhase = copy(placedTile = null)
    }

    data class PlacingFigure(
        val placedTile: PlacedTile,
        val validTilePlacements: Map<Coordinates, List<PlacedTile>>,
        val validFigurePlacements: Map<RotatedElement<*>, List<PlacedFigure>>,
        val placedFigure: PlacedFigure? = null,
        val confirmationActions: List<ConfirmationAction>,
    ) : TurnPhase, Undoable {

        init {
            val allElements = placedTile.rotatedTile.rotatedElements.all()
            check(validFigurePlacements.size == allElements.size) {
                "Element count in validElements (${validFigurePlacements.size}) and allElements (${allElements.size}) do not match."
            }
            check(validFigurePlacements.keys == allElements.toSet()) {
                "Elements in validFigurePlacements and allElements do not match."
            }
        }

        override fun undo(): TurnPhase =
            if (placedFigure != null) {
                copy(placedFigure = null)
            } else {
                PlacingTile(
                    tile = placedTile.rotatedTile.tile,
                    validTilePlacements = validTilePlacements,
                    placedTile = placedTile,
                )
            }
    }

    data class Scoring(
        val scoringEvent: History.Event.Scoring,
    ) : TurnPhase

    data object FinalScoring : TurnPhase
}
