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
        action: TurnAction = TurnAction.None,
    ) {
        scope.launch {
            turnMutex.withLock {
                if (_game.value.canPlayTurn(placedTile, action)) {
                    resolveTurn(placedTile, action)
                }
            }
        }
    }

    private fun Game.canPlayTurn(
        placedTile: PlacedTile,
        action: TurnAction,
    ): Boolean {
        val turn = phase as? Phase.Turn ?: return false
        if (placedTile !in turn.validTilePlacements[placedTile.coordinates].orEmpty()) return false
        return when (action) {
            is TurnAction.None -> true
            is TurnAction.PlaceFigure -> {
                val validFigurePlacements = board.validFigurePlacements(
                    placedTile = placedTile,
                    currentPlayer = currentPlayer,
                    figureSupply = figureSupply,
                )
                validFigurePlacements.values.any { action.placedFigure in it }
            }
            is TurnAction.ScoreAbbot -> action in scoreAbbotActions()
        }
    }

    private suspend fun resolveTurn(
        placedTile: PlacedTile,
        action: TurnAction,
    ) {
        val placedFigure = (action as? TurnAction.PlaceFigure)?.placedFigure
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

        if (action is TurnAction.ScoreAbbot) {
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
