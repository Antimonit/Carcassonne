package me.khol.carcassonne

data class GameState(
    val config: GameConfig,
    val board: Board,
    val scoreboard: Scoreboard,
    val remainingTiles: List<Tile>,
    val phase: Phase,
    val currentPlayer: Player,
) {

    val figureSupply: FigureSupply by lazy {
        board.figureSupply(
            players = config.players,
            maxFigureCounts = config.maxFigureCounts,
        )
    }

    fun remainingBoardSpaceCounts(): Map<Coordinates, Int> {
        return board.openSpaces.associateWith { centerSpace ->
            remainingTiles.count { tile ->
                board.validTileRotations(centerSpace, tile).isNotEmpty()
            }
        }
    }
}
