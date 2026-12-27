package me.khol.carcassonne

import app.cash.turbine.test
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestDispatcher
import kotlinx.coroutines.test.runTest
import me.khol.carcassonne.feature.City
import me.khol.carcassonne.feature.Road
import me.khol.carcassonne.feature.placed
import me.khol.carcassonne.figure.Abbot
import me.khol.carcassonne.fixtures.PlayerFigures
import me.khol.carcassonne.fixtures.Players
import me.khol.carcassonne.tiles.Tiles
import me.khol.carcassonne.tiles.basicTileset
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertNotNull

class EngineTest {

    private val dispatcher: TestDispatcher = StandardTestDispatcher()

    val playerRed = Players.red
    val playerGreen = Players.green

    private fun engine(vararg remainingTiles: Tile): Engine {
        val game = Game.new(
            tilesets = listOf(basicTileset),
            startingTile = Tiles.Basic.D.tile,
            players = listOf(playerRed, playerGreen)
        )
        val firstTile = remainingTiles.first()
        return Engine(
            initialGame = game.copy(
                state = game.state.copy(
                    remainingTiles = remainingTiles.toList(),
                    turn = Turn(
                        player = playerRed,
                        tile = firstTile,
                    ),
                ),
            ),
            dispatcher = dispatcher,
        )
    }

    @Test
    fun `placing a tile changes the current player`() = runTest(dispatcher) {
        val engine = engine(Tiles.Basic.D.tile, Tiles.Basic.D.tile, Tiles.Basic.D.tile)
        assertEquals(playerRed, engine.game.value.state.turn?.player)
        val tile = Tiles.Basic.D.tile.rotated(Rotation.ROTATE_0)
        engine.playTurn(
            placedTile = tile.placed(1, 0)
        )
        testScheduler.runCurrent()
        assertEquals(playerGreen, engine.game.value.state.turn?.player)
        engine.playTurn(
            placedTile = tile.placed(2, 0)
        )
        testScheduler.runCurrent()
        assertEquals(playerRed, engine.game.value.state.turn?.player)
    }

    @Test
    fun `a turn confirmed twice is played once`() = runTest(dispatcher) {
        val engine = engine(Tiles.Basic.D.tile, Tiles.Basic.D.tile, Tiles.Basic.D.tile)
        val placedTile = Tiles.Basic.D.tile.rotated(Rotation.ROTATE_0).placed(1, 0)
        engine.playTurn(placedTile = placedTile)
        engine.playTurn(placedTile = placedTile)
        testScheduler.runCurrent()
        assertEquals(playerGreen, engine.game.value.state.turn?.player)
        assertEquals(1, engine.game.value.history.events.size)
    }

    @Test
    fun `a turn with a tile other than the drawn one is ignored`() = runTest(dispatcher) {
        val engine = engine(Tiles.Basic.D.tile, Tiles.Basic.D.tile)
        val game = engine.game.value
        engine.playTurn(placedTile = Tiles.Basic.L.tile.rotated(Rotation.ROTATE_270).placed(-1, 0))
        testScheduler.runCurrent()
        assertEquals(game, engine.game.value)
    }

    @Test
    fun `a turn with a tile that does not match its neighbors is ignored`() = runTest(dispatcher) {
        val engine = engine(Tiles.Basic.A.tile, Tiles.Basic.D.tile)
        val game = engine.game.value
        engine.playTurn(placedTile = Tiles.Basic.A.tile.rotated(Rotation.ROTATE_0).placed(1, 0))
        testScheduler.runCurrent()
        assertEquals(game, engine.game.value)
    }

    @Test
    fun `a turn with a figure of another player is ignored`() = runTest(dispatcher) {
        val engine = engine(Tiles.Basic.D.tile, Tiles.Basic.D.tile)
        val game = engine.game.value
        engine.playTurn(
            placedTile = Tiles.Basic.D.tile.rotated(Rotation.ROTATE_0).placed(1, 0),
            action = TurnAction.PlaceFigure(
                placedFigure = PlacedFigure(
                    placedElement = Tiles.Basic.D.road.rotated(Rotation.ROTATE_0).placed(1, 0),
                    figure = PlayerFigures.greenMeeple,
                ),
            ),
        )
        testScheduler.runCurrent()
        assertEquals(game, engine.game.value)
    }

    @Test
    fun `a turn scoring an abbot that is not on the board is ignored`() = runTest(dispatcher) {
        val engine = engine(Tiles.Basic.D.tile, Tiles.Basic.D.tile)
        val game = engine.game.value
        engine.playTurn(
            placedTile = Tiles.Basic.D.tile.rotated(Rotation.ROTATE_0).placed(1, 0),
            action = TurnAction.ScoreAbbot(
                figure = PlacedFigure(
                    placedElement = Tiles.Basic.A.monastery.rotated(Rotation.ROTATE_0).placed(5, 5),
                    figure = PlayerFigure(figure = Abbot, player = playerRed),
                ),
            ),
        )
        testScheduler.runCurrent()
        assertEquals(game, engine.game.value)
    }

    @Test
    fun `placing a tile scores all features`() = runTest(dispatcher) {
        val tileL = Tiles.Basic.L.tile.rotated(Rotation.ROTATE_270)
        val tileP = Tiles.Basic.P.tile.rotated(Rotation.ROTATE_180)
        val engine = engine(
            Tiles.Basic.L.tile,
            Tiles.Basic.P.tile,
            Tiles.Basic.P.tile,
            Tiles.Basic.L.tile,
            Tiles.Basic.D.tile,
        )

        engine.game.test {
            awaitItem()

            engine.playTurn(
                placedTile = tileL.placed(-1, 0)
            )
            awaitItem()

            val greenFigure = PlacedFigure(
                placedElement = Tiles.Basic.P.road.rotated(Rotation.ROTATE_180).placed(1, 0),
                figure = PlayerFigures.greenMeeple,
            )
            engine.playTurn(
                placedTile = tileP.placed(1, 0),
                action = TurnAction.PlaceFigure(greenFigure),
            )
            awaitItem()

            val redFigure = PlacedFigure(
                placedElement = Tiles.Basic.P.city.rotated(Rotation.ROTATE_180).placed(0, -1),
                figure = PlayerFigures.redMeeple,
            )
            engine.playTurn(
                placedTile = tileP.placed(0, -1),
                action = TurnAction.PlaceFigure(redFigure),
            )
            with(awaitItem()) {
                assertNull(state.turn!!.scoring)
                assertIs<History.Event.TilePlacement>(history.events.last())
            }
            expectNoEvents()

            // This tile placement triggers scoring for two players for two separate features.
            engine.playTurn(
                placedTile = tileL.placed(1, -1)
            )

            // Zoom on to the green player scoring but do not update scoreboard or history yet.
            with(awaitItem()) {
                val scoring = assertNotNull(state.turn!!.scoring)
                assertContains(scoring.scoringPlayers, Players.green)
                assertIs<Road>(scoring.feature)

                assertEquals(0, state.scoreboard.getScore(Players.red))
                assertEquals(0, state.scoreboard.getScore(Players.green))

                assertIs<History.Event.TilePlacement>(history.events.last())

                assertEquals(listOf(greenFigure), state.board.figures.getValue(Coordinates(1, 0)))
                assertEquals(listOf(redFigure), state.board.figures.getValue(Coordinates(0, -1)))
            }

            // Wait for the first scoring to end, update scoreboard and history, and
            // immediately proceed to zoom on the red player scoring.
            with(awaitItem()) {
                val scoring = assertNotNull(state.turn!!.scoring)
                assertContains(scoring.scoringPlayers, Players.red)
                assertIs<City>(scoring.feature)

                assertEquals(0, state.scoreboard.getScore(Players.red))
                assertEquals(4, state.scoreboard.getScore(Players.green))

                val event = history.events.last()
                assertIs<History.Event.Scoring>(event)
                assertEquals(2, event.board.figures.values.flatten().size)

                assertEquals(emptyList(), state.board.figures.getValue(Coordinates(1, 0)))
                assertEquals(listOf(redFigure), state.board.figures.getValue(Coordinates(0, -1)))
            }

            // Wait for the second scoring to end, update scoreboard and history, and
            // proceed with placing tile.
            with(awaitItem()) {
                assertNull(state.turn!!.scoring)

                assertEquals(6, state.scoreboard.getScore(Players.red))
                assertEquals(4, state.scoreboard.getScore(Players.green))

                val event = history.events.last()
                assertIs<History.Event.Scoring>(event)
                assertEquals(1, event.board.figures.values.flatten().size)

                assertEquals(emptyList(), state.board.figures.getValue(Coordinates(1, 0)))
                assertEquals(emptyList(), state.board.figures.getValue(Coordinates(0, -1)))
            }
        }
    }
}