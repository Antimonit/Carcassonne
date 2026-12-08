package me.khol.carcassonne

sealed interface Phase {

    data class Turn(
        val tile: Tile,
        val validTilePlacements: Map<Coordinates, List<PlacedTile>>,
    ) : Phase

    data class Scoring(
        val scoringEvent: History.Event.Scoring,
    ) : Phase

    data object FinalScoring : Phase
}
