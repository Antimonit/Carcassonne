package me.khol.carcassonne.ui

import me.khol.carcassonne.ConfirmationAction
import me.khol.carcassonne.Game
import me.khol.carcassonne.Phase
import me.khol.carcassonne.PlacedFigure
import me.khol.carcassonne.PlacedTile
import me.khol.carcassonne.Rotation
import me.khol.carcassonne.feature.placed
import me.khol.carcassonne.fixtures.PlayerFigures
import me.khol.carcassonne.fixtures.Players
import me.khol.carcassonne.placed
import me.khol.carcassonne.rotated
import me.khol.carcassonne.tiles.Tiles
import me.khol.carcassonne.tiles.basicTileset
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import me.khol.carcassonne.validTilePlacements

class TurnPhaseStateTest {

    private data class Turn(
        val placedTile: PlacedTile,
        val placedFigure: PlacedFigure?,
        val action: ConfirmationAction?,
    )

    private val tile = Tiles.Basic.D.tile
    private val placedTile = tile.rotated(Rotation.ROTATE_0).placed(1, 0)
    private val placedFigure = PlacedFigure(
        placedElement = Tiles.Basic.D.road.rotated(Rotation.ROTATE_0).placed(1, 0),
        figure = PlayerFigures.greenMeeple,
    )

    private val game = Game.new(
        tilesets = listOf(basicTileset),
        startingTile = tile,
        players = listOf(Players.green, Players.red),
    ).let { game ->
        game.copy(
            phase = Phase.Turn(
                tile = tile,
                validTilePlacements = game.board.validTilePlacements(tile),
            ),
        )
    }

    private val playedTurns = mutableListOf<Turn>()
    private val state = TurnPhaseState(
        game = game,
        playTurn = { placedTile, placedFigure, action ->
            playedTurns += Turn(placedTile, placedFigure, action)
        },
    )

    @Test
    fun `undo placing an unplaced tile has no effect`() {
        assertNull(assertIs<TurnPhase.PlacingTile>(state.phase).placedTile)
        state.undo()
        assertNull(assertIs<TurnPhase.PlacingTile>(state.phase).placedTile)
    }

    @Test
    fun `undo placing a placed tile`() {
        state.placeTile(placedTile)
        assertEquals(placedTile, assertIs<TurnPhase.PlacingTile>(state.phase).placedTile)
        state.undo()
        assertNull(assertIs<TurnPhase.PlacingTile>(state.phase).placedTile)
    }

    @Test
    fun `undo placing a meeple`() {
        state.placeTile(placedTile)
        state.confirmTilePlacement()
        state.placeFigure(placedFigure)
        assertNotNull(assertIs<TurnPhase.PlacingFigure>(state.phase).placedFigure)
        state.undo()
        assertNull(assertIs<TurnPhase.PlacingFigure>(state.phase).placedFigure)
        state.undo()
        assertNotNull(assertIs<TurnPhase.PlacingTile>(state.phase).placedTile)
        state.undo()
        assertNull(assertIs<TurnPhase.PlacingTile>(state.phase).placedTile)
    }

    @Test
    fun `nothing is played until the turn is confirmed`() {
        state.placeTile(placedTile)
        state.confirmTilePlacement()
        state.placeFigure(placedFigure)
        assertEquals(emptyList(), playedTurns)
    }

    @Test
    fun `confirming the figure placement plays the turn`() {
        state.placeTile(placedTile)
        state.confirmTilePlacement()
        state.placeFigure(placedFigure)
        state.confirmFigurePlacement()
        assertEquals(listOf(Turn(placedTile, placedFigure, action = null)), playedTurns)
    }

    @Test
    fun `skipping the figure placement plays the turn without a figure`() {
        state.placeTile(placedTile)
        state.confirmTilePlacement()
        state.confirmFigurePlacement()
        assertEquals(listOf(Turn(placedTile, placedFigure = null, action = null)), playedTurns)
    }
}
