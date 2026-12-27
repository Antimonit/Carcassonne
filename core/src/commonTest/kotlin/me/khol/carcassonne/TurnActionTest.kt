package me.khol.carcassonne

import me.khol.carcassonne.feature.placed
import me.khol.carcassonne.figure.Abbot
import me.khol.carcassonne.fixtures.PlayerFigures
import me.khol.carcassonne.fixtures.Players
import me.khol.carcassonne.tiles.Tiles
import me.khol.carcassonne.tiles.basicTileset
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertFalse

class TurnActionTest {

    private val state = Game.new(
        tilesets = listOf(basicTileset),
        startingTile = Tiles.Basic.D.tile,
        players = listOf(Players.red, Players.green),
    ).state
    private val placedTile = Tiles.Basic.D.tile.rotated(Rotation.ROTATE_0).placed(1, 0)

    private fun meepleOnRoad(figure: PlayerFigure) = TurnAction.PlaceFigure(
        placedFigure = PlacedFigure(
            placedElement = Tiles.Basic.D.road.rotated(Rotation.ROTATE_0).placed(1, 0),
            figure = figure,
        ),
    )

    @Test
    fun `placing the tile without any action is always possible`() {
        assertContains(state.turnActions(placedTile), TurnAction.None)
    }

    @Test
    fun `the current player can place their figure on the placed tile`() {
        val turnActions = state.turnActions(placedTile)
        assertContains(turnActions, meepleOnRoad(PlayerFigures.redMeeple))
        assertFalse(meepleOnRoad(PlayerFigures.greenMeeple) in turnActions)
    }

    @Test
    fun `the current player can score their abbot that is on the board`() {
        val abbot = PlacedFigure(
            placedElement = Tiles.Basic.A.monastery.rotated(Rotation.ROTATE_0).placed(0, 1),
            figure = PlayerFigure(figure = Abbot, player = Players.red),
        )
        assertEquals(emptyList(), state.turnActions(placedTile).filterIsInstance<TurnAction.ScoreAbbot>())

        val stateWithAbbot = state.copy(
            board = state.board.placeTile(
                placedTile = Tiles.Basic.A.tile.rotated(Rotation.ROTATE_0).placed(0, 1),
                placedFigures = listOf(abbot),
            ),
        )
        assertContains(stateWithAbbot.turnActions(placedTile), TurnAction.ScoreAbbot(figure = abbot))
        assertFalse(
            TurnAction.ScoreAbbot(figure = abbot) in stateWithAbbot.copy(turn = state.turn?.copy(player = Players.green)).turnActions(placedTile)
        )
    }
}
