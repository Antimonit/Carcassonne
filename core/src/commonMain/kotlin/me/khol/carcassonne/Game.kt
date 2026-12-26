package me.khol.carcassonne

import me.khol.carcassonne.figure.Abbot
import me.khol.carcassonne.figure.Figure
import me.khol.carcassonne.figure.Meeple
import me.khol.carcassonne.tiles.Tileset
import kotlin.random.Random

data class Game(
    val config: GameConfig,
    val remainingTiles: List<Tile>,
    val board: Board,
    val phase: Phase,
    val history: History,
    val scoreboard: Scoreboard,
    val currentPlayer: Player,
) {

    val figureSupply: FigureSupply = board.figureSupply(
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
                remainingTiles = remainingTiles,
                board = board,
                phase = remainingTiles.firstOrNull()?.let {
                    Phase.Turn(
                        tile = it,
                    )
                } ?: Phase.FinalScoring,
                history = History(events = emptyList()),
                scoreboard = Scoreboard(players),
                currentPlayer = players.first(),
            )
        }
    }

    fun remainingBoardSpaceCounts(): Map<Coordinates, Int> {
        return board.openSpaces.associateWith { centerSpace ->
            remainingTiles.count { tile ->
                board.validTileRotations(centerSpace, tile).isNotEmpty()
            }
        }
    }
}
