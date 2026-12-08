package me.khol.carcassonne

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class Engine(
    initialGame: Game,
    dispatcher: CoroutineDispatcher = Dispatchers.Default,
) {

    private val scope = CoroutineScope(Job() + dispatcher)
    private val turnMutex = Mutex()

    private val _game = MutableStateFlow(initialGame)
    val game: StateFlow<Game> = _game.asStateFlow()

    fun playTurn(
        placedTile: PlacedTile,
        placedFigure: PlacedFigure? = null,
        action: ConfirmationAction? = null,
    ) {
        scope.launch {
            turnMutex.withLock {
                if (_game.value.canPlayTurn(placedTile, placedFigure, action)) {
                    resolveTurn(placedTile, placedFigure, action)
                }
            }
        }
    }

    private fun Game.canPlayTurn(
        placedTile: PlacedTile,
        placedFigure: PlacedFigure?,
        action: ConfirmationAction?,
    ): Boolean {
        val turn = phase as? Phase.Turn ?: return false
        if (placedTile !in turn.validTilePlacements[placedTile.coordinates].orEmpty()) return false
        if (placedFigure != null && action != null) return false
        if (placedFigure != null) {
            val validFigurePlacements = board.validFigurePlacements(
                placedTile = placedTile,
                currentPlayer = currentPlayer,
                figureSupply = figureSupply,
            )
            if (validFigurePlacements.values.none { placedFigure in it }) return false
        }
        if (action != null && action !in confirmationActions()) return false
        return true
    }

    private suspend fun resolveTurn(
        placedTile: PlacedTile,
        placedFigure: PlacedFigure?,
        action: ConfirmationAction?,
    ) {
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

        if (action is ConfirmationAction.ScoreAbbot) {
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
                        Phase.Turn(
                            tile = nextTile,
                            validTilePlacements = it.board.validTilePlacements(nextTile),
                        )
                    }
                    ?: Phase.FinalScoring,
                currentPlayer = it.players.nextOf(it.currentPlayer),
            )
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
