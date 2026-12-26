package me.khol.carcassonne

data class GameState(
    val board: Board,
    val scoreboard: Scoreboard,
    val remainingTiles: List<Tile>,
    val phase: Phase,
    val currentPlayer: Player,
) {

    fun remainingBoardSpaceCounts(): Map<Coordinates, Int> {
        return board.openSpaces.associateWith { centerSpace ->
            remainingTiles.count { tile ->
                board.validTileRotations(centerSpace, tile).isNotEmpty()
            }
        }
    }
}
