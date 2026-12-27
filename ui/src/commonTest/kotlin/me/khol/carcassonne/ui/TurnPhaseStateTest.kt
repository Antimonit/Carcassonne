package me.khol.carcassonne.ui

import me.khol.carcassonne.Game
import me.khol.carcassonne.PlacedFigure
import me.khol.carcassonne.PlacedTile
import me.khol.carcassonne.Rotation
import me.khol.carcassonne.TurnAction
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

class TurnPhaseStateTest {

    private data class PlayedTurn(
        val placedTile: PlacedTile,
        val action: TurnAction,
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
            state = game.state.copy(
                turn = game.state.turn?.copy(
                    tile = tile,
                ),
            ),
        )
    }

    private val playedTurns = mutableListOf<PlayedTurn>()
    private val state = TurnPhaseState(
        state = game.state,
        playTurn = { placedTile, action ->
            playedTurns += PlayedTurn(placedTile, action)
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
        assertEquals(listOf(PlayedTurn(placedTile, TurnAction.PlaceFigure(placedFigure))), playedTurns)
    }

    @Test
    fun `skipping the figure placement plays the turn without a figure`() {
        state.placeTile(placedTile)
        state.confirmTilePlacement()
        state.confirmFigurePlacement()
        assertEquals(listOf(PlayedTurn(placedTile, TurnAction.None)), playedTurns)
    }
}
