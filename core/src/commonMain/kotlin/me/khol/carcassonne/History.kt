package me.khol.carcassonne

import me.khol.carcassonne.feature.Feature

data class History(
    val events: List<Event>,
) {

    fun addEvent(event: Event): History =
        copy(events = events + event)

    sealed interface Event {

        val board: Board

        data class TilePlacement(
            val player: Player,
            val placedTile: PlacedTile,
            val placedFigure: PlacedFigure?,
            override val board: Board,
        ) : Event

        data class Scoring(
            val triggerPlayer: Player,
            val scoringPlayers: Set<Player>,
            val feature: Feature,
            val figures: Set<PlacedFigure>,
            val points: Int,
            override val board: Board,
        ) : Event
    }
}
