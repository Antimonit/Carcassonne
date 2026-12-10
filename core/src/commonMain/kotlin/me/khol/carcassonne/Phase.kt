package me.khol.carcassonne

sealed interface Phase {

    data class Turn(
        val tile: Tile,
    ) : Phase

    data class Scoring(
        val scoringEvent: History.Event.Scoring,
    ) : Phase

    data object FinalScoring : Phase
}
