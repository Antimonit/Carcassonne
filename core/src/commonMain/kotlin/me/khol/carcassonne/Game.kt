package me.khol.carcassonne

import me.khol.carcassonne.figure.Abbot
import me.khol.carcassonne.figure.Figure
import me.khol.carcassonne.figure.Meeple
import me.khol.carcassonne.tiles.Tileset
import kotlin.random.Random

data class Game(
    val config: GameConfig,
    val state: GameState,
    val history: History,
) {

    val figureSupply: FigureSupply = state.board.figureSupply(
        players = config.players,
        maxFigureCounts = config.maxFigureCounts,
    )

    companion object {

        fun new(
            tilesets: List<Tileset>,
            startingTile: Tile,
            players: List<Player>,
            maxFigureCounts: Map<Figure, Int> = mapOf(
                Meeple to 7,
                Abbot to 1,
            ),
            random: Random = Random,
        ): Game {
            val tiles = tilesets.flatMap { tileSet ->
                tileSet.tileCounts.flatMap { tileCount ->
                    List(tileCount.count) {
                        tileCount.tile
                    }
                }
            }

            val remainingTiles = tiles.minus(startingTile).shuffled(random)
            val board = Board.starting(startingTile = startingTile)
            return Game(
                config = GameConfig(
                    players = players,
                    tiles = tiles,
                    maxFigureCounts = maxFigureCounts,
                ),
                state = GameState(
                    board = board,
                    scoreboard = Scoreboard(players),
                    remainingTiles = remainingTiles,
                    phase = remainingTiles.firstOrNull()?.let {
                        Phase.Turn(
                            tile = it,
                        )
                    } ?: Phase.FinalScoring,
                    currentPlayer = players.first(),
                ),
                history = History(events = emptyList()),
            )
        }
    }
}
