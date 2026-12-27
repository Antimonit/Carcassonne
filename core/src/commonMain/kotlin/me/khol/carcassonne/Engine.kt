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
                val state = _game.value.state
                val turn = state.turn
                if (turn != null && state.canPlayTurn(turn, placedTile, action)) {
                    resolveTurn(turn, placedTile, action)
                }
            }
        }
    }

    private fun GameState.canPlayTurn(
        turn: Turn,
        placedTile: PlacedTile,
        action: TurnAction,
    ): Boolean {
        if (turn.scoring != null) return false
        val validTilePlacements = board.validTilePlacements(turn.tile).values.flatten()
        if (placedTile !in validTilePlacements) return false
        val validTurnActions = turnActions(placedTile)
        return action in validTurnActions
    }

    private suspend fun resolveTurn(
        turn: Turn,
        placedTile: PlacedTile,
        action: TurnAction,
    ) {
        val placedFigure = (action as? TurnAction.PlaceFigure)?.placedFigure
        var nextGame = _game.value.let { game ->
            val state = game.state
            val placedBoard = state.board.placeTile(
                placedTile = placedTile,
                placedFigures = listOfNotNull(placedFigure),
            )
            val tilePlacementEvent = History.Event.TilePlacement(
                player = turn.player,
                placedTile = placedTile,
                placedFigure = placedFigure,
                board = placedBoard.copy(),
            )
            game.copy(
                state = state.copy(
                    board = placedBoard,
                    remainingTiles = state.remainingTiles.drop(1),
                ),
                history = game.history.addEvent(tilePlacementEvent),
            )
        }

        if (action is TurnAction.ScoreAbbot) {
            val feature = nextGame.state.board.elementToFeature(action.figure.placedElement)

            val scoringEvent = History.Event.Scoring(
                triggerPlayer = turn.player,
                scoringPlayers = setOf(turn.player),
                feature = feature,
                figures = setOf(action.figure),
                points = feature.points(endGame = true)!!,
                board = nextGame.state.board,
            )
            nextGame = nextGame.animateScoring(scoringEvent)
        }

        // We need to process one event at the time since in some expansions
        // players might take actions during scoring that trigger changes on
        // the board, such as removing meeples.
        do {
            val scoringEvent = scoringEvent(
                board = nextGame.state.board,
                currentPlayer = turn.player,
            )
            if (scoringEvent != null) {
                nextGame = nextGame.animateScoring(scoringEvent)
            }
        } while (scoringEvent != null)

        _game.value = nextGame.let { game ->
            val state = game.state
            game.copy(
                state = state.copy(
                    turn = state.remainingTiles.firstOrNull()?.let { nextTile ->
                        Turn(
                            player = state.config.players.nextOf(turn.player),
                            tile = nextTile,
                        )
                    },
                ),
            )
        }
    }

    private suspend fun Game.animateScoring(scoringEvent: History.Event.Scoring): Game {
        _game.value = this.copy(
            state = state.copy(
                turn = state.turn?.copy(scoring = scoringEvent),
            ),
        )
        delay(2500)
        return _game.value.let {
            it.copy(
                state = it.state.copy(
                    board = it.state.board.removeFigures(scoringEvent.figures),
                    scoreboard = it.state.scoreboard.addScores(
                        players = scoringEvent.scoringPlayers,
                        points = scoringEvent.points,
                    ),
                ),
                history = it.history.addEvent(scoringEvent),
            )
        }
    }
}

fun <T> List<T>.nextOf(current: T): T {
    require(current in this) { "Could not find $current in $this" }
    return this[(indexOf(current) + 1) % size]
}
