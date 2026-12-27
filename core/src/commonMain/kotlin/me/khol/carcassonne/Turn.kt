package me.khol.carcassonne

/**
 * The turn in progress: [player] places the drawn [tile]. While a feature is being scored,
 * [scoring] holds it.
 */
data class Turn(
    val player: Player,
    val tile: Tile,
    val scoring: History.Event.Scoring? = null,
)
