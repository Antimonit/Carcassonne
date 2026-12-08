package me.khol.carcassonne

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import me.khol.carcassonne.figure.Abbot

class Engine(
    initialGame: Game,
    dispatcher: CoroutineDispatcher = Dispatchers.Default,
) {

    private val scope = CoroutineScope(Job() + dispatcher)

    private val _game = MutableStateFlow(initialGame)
    val game: StateFlow<Game> = _game.asStateFlow()

    fun undo() {
        _game.update { game ->
            if (game.phase is Phase.Undoable) {
                game.copy(phase = game.phase.undo())
            } else {
                game
            }
        }
    }

    fun placeTile(placedTile: PlacedTile) {
        _game.update { game ->
            val phase = game.phase as? Phase.PlacingTile ?: return@update game
            game.copy(phase = phase.copy(placedTile = placedTile))
        }
    }

    fun confirmTilePlacement() {
        _game.update { game ->
            val phase = game.phase as? Phase.PlacingTile ?: return@update game
            val placedTile = phase.placedTile ?: return@update game
            val scoreAbbotActions =
                game.board.figures.values.flatten()
                    .filter { it.figure.player == game.currentPlayer }
                    .filter { it.figure.figure == Abbot }
                    .map { Phase.PlacingFigure.ConfirmationAction.ScoreAbbot(figure = it) }
            game.copy(
                phase = Phase.PlacingFigure(
                    placedTile = placedTile,
                    validTilePlacements = phase.validTilePlacements,
                    validFigurePlacements = game.board.validFigurePlacements(
                        placedTile = placedTile,
                        currentPlayer = game.currentPlayer,
                        figureSupply = game.figureSupply,
                    ),
                    confirmationActions = scoreAbbotActions,
                ),
            )
        }
    }

    fun placeFigure(placedFigure: PlacedFigure) {
        _game.update { game ->
            val phase = game.phase as? Phase.PlacingFigure ?: return@update game
            game.copy(phase = phase.copy(placedFigure = placedFigure))
        }
    }

    fun confirmFigurePlacement() {
        val phase = _game.value.phase as? Phase.PlacingFigure ?: return
        confirmTurn(
            placedTile = phase.placedTile,
            placedFigure = phase.placedFigure,
            action = null,
        )
    }

    fun confirmAction(action: Phase.PlacingFigure.ConfirmationAction) {
        val phase = _game.value.phase as? Phase.PlacingFigure ?: return
        confirmTurn(
            placedTile = phase.placedTile,
            placedFigure = null,
            action = action,
        )
    }

    private fun confirmTurn(
        placedTile: PlacedTile,
        placedFigure: PlacedFigure?,
        action: Phase.PlacingFigure.ConfirmationAction?,
    ) {
        scope.launch {
            var nextGame = _game.value.let { game ->
                val placedBoard = game.board.placeTile(
                    placedTile = placedTile,
                    placedFigures = listOfNotNull(placedFigure),
                )
                val tilePlacementEvent = History.Event.TilePlacement(
                    player = game.currentPlayer,
                    placedTile = placedTile,
                    placedFigure = placedFigure,
                    board = placedBoard.copy(),
                )
                game.copy(
                    board = placedBoard,
                    remainingTiles = game.remainingTiles.drop(1),
                    history = game.history.addEvent(tilePlacementEvent),
                )
            }

            if (action is Phase.PlacingFigure.ConfirmationAction.ScoreAbbot) {
                val feature = nextGame.board.allFeatures.find {
                    it.placedElements.contains(action.figure.placedElement)
                }

                feature?.let {
                    val scoringEvent = History.Event.Scoring(
                        triggerPlayer = nextGame.currentPlayer,
                        scoringPlayers = setOf(nextGame.currentPlayer),
                        feature = feature,
                        figures = setOf(action.figure),
                        points = feature.points(endGame = true)!!,
                        board = nextGame.board,
                    )
                    nextGame = nextGame.animateScoring(scoringEvent)
                }
            }

            // We need to process one event at the time since in some expansions
            // players might take actions during scoring that trigger changes on
            // the board, such as removing meeples.
            do {
                val scoringEvent = scoringEvent(
                    board = nextGame.board,
                    currentPlayer = nextGame.currentPlayer,
                )
                if (scoringEvent != null) {
                    nextGame = nextGame.animateScoring(scoringEvent)
                }
            } while (scoringEvent != null)

            _game.value = nextGame.let {
                it.copy(
                    phase = it.remainingTiles.firstOrNull()
                        ?.let { nextTile ->
                            Phase.PlacingTile(
                                tile = nextTile,
                                validTilePlacements = it.board.validTilePlacements(nextTile),
                            )
                        }
                        ?: Phase.FinalScoring,
                    currentPlayer = it.players.nextOf(it.currentPlayer),
                )
            }
        }
    }

    private suspend fun Game.animateScoring(scoringEvent: History.Event.Scoring): Game {
        _game.value = this.copy(
            phase = Phase.Scoring(scoringEvent),
        )
        delay(2500)
        return _game.value.let {
            it.copy(
                board = it.board.removeFigures(scoringEvent.figures),
                history = it.history.addEvent(scoringEvent),
                scoreboard = it.scoreboard.addScores(
                    players = scoringEvent.scoringPlayers,
                    points = scoringEvent.points,
                ),
            )
        }
    }
}

fun <T> List<T>.nextOf(current: T): T {
    require(current in this) { "Could not find $current in $this" }
    return this[(indexOf(current) + 1) % size]
}
