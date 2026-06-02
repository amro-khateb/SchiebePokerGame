package service

import entity.*
import kotlin.random.Random

/**
 * service responsible for manging the cores game logic,
 * including the came creation, turn management, and overall game flow
 * @param rootService reference to the root service for each accessing other services
 */
class GameService(private val rootService: RootService): AbstractRefreshingService() {

    /**
     * create a log entry for game events
     * @param message the message to be logged
     */
    fun createLogEntry(message: String) {

        val game = rootService.currentGame ?: return
        game.moveLog.add(message)
    }

    /**
     * creates a new game with the specified players and number of rounds
     * @param playerNames list of player names who joined thr game
     * @param gameRound number of rounds to be played (2-7)
     * @throws gameRound when total number rounds less than 2 or bigger than 7
     */
    fun createGame(playerNames: List<String>, gameRound: Int) {

        require(gameRound in 2..7) { "number of rounds must be between 2 and 7" }

        /** creat new game instance */
        val game = SchiebePokerGame(
            gameRound = gameRound,
            currentPlayer = 0,
            currentRound = 1
        )

        playerNames.forEach { name -> game.players.add(Player(name)) }

        /** set as current game */
        rootService.currentGame = game

        setUpCards()

        /** set random starting player */
        game.currentPlayer = Random.nextInt(game.players.size)

        createLogEntry("GAME STARTED")
        onAllRefreshables { refreshAfterGameStart() }

        startTurn()
    }

    /**
     * sets up initial cards for all players
     * creat a draw stack and deals cards to players and center
     */
    private fun setUpCards() {

        val game = rootService.currentGame ?: return

        createDrawStack()

        /** the next 3: deal the hidden and open cards for each player in addition to thr center cards */
        game.players.forEach { player ->
            repeat(2) {
                player.hiddenCards.add(game.drawPile.removeFirst())
            }
        }

        game.players.forEach { player ->
            repeat(3) {
                player.openCards.add(game.drawPile.removeFirst())
            }
        }

        repeat(3) {
            game.centerCards.add(game.drawPile.removeFirst())
        }
    }

    /**
     * creates the initial draw stack for the game
     * creates a standard 52 card deck and shuffles it
     */
    private fun createDrawStack() {

        val game = rootService.currentGame ?: return
        val deck = mutableListOf<Card>()

        /** creat all 52 cards */
        for (suit in CardSuit.entries) {
            for (value in CardValue.entries) {
                deck.add(Card(value, suit))
            }
        }

        deck.shuffle()

        /** add draw pile */
        game.drawPile.clear()
        game.drawPile.addAll(deck)
    }

    /**
     * start a new turn for the current player
     * reset the action counter for the new turn player (current player)
     */
    fun startTurn() {

        val game = rootService.currentGame ?: return
        game.countAction = 0

        createLogEntry("${game.players[game.currentPlayer].name}´s turn started")
        onAllRefreshables { refreshAfterTurnStart() }
    }

    /**
     * ends the current turn and moves to the next player
     * checks if round is complete and handles round transitions
     */
    fun endTurn() {

        val game = rootService.currentGame ?: return

        /** move to the next player */
        game.currentPlayer = (game.currentPlayer + 1) % game.players.size
        game.countAction = 0
        /** check round completions after we have gone through all players */
        if (game.currentPlayer == 0) {
            /** assuming starting player was 0 for first round*/
            if (game.currentRound < game.gameRound) {
                game.currentRound++
                createLogEntry("round ${game.currentRound - 1} completed. starting round ${game.currentRound}")
            } else {
                endGame()
                return
            }
        }
        onAllRefreshables { refreshAfterTurnEnd() }
    }

    /**
     * refills the draw stack from the discard pile when it becomes empty
     * shuffles the discard pile to creat a new draw stack
     */
    fun refillDrawStack() {

        val game = rootService.currentGame ?: return

        if (game.drawPile.isEmpty() && game.discardPile.isNotEmpty()) {
            val shuffledDiscard = game.discardPile.shuffled()
            game.drawPile.clear()
            game.drawPile.addAll(shuffledDiscard)
            game.discardPile.clear()

            createLogEntry("draw stack refilled from discard pile")
            onAllRefreshables { refreshAfterRefillStack() }
        }
    }

    /** ends the current game and calculates final scores */
    fun endGame() {
        val game = rootService.currentGame ?: return
        calculateScore()
        createLogEntry("GAME ENDED")

        /** sorting the players descending and then determining the winner */

        if (game.players.isNotEmpty()) {
            game.players.first()
        }
        onAllRefreshables { refreshAfterGameEnd() }
    }

    /**
     * evaluates a list of 5 cards to determine the strongest poker hand rank.
     * @param cards A list of exactly 5 "Card" objects to be analyzed.
     * @return The [PokerHandRank] representing the strength of the hand.
     * @throws IllegalArgumentException if the number of cards is not exactly 5.
     */
    private fun evaluatePokerHand(cards: List<Card>): PokerHandRank {
        require(cards.size == 5) { "player must have 5 cards" }

        val isFlush = cards.all { it.suit == cards[0].suit }
        val sortedByValue = cards.sortedBy { it.value.ordinal }
        val isStraight = (0..3).all {
            sortedByValue[it + 1].value.ordinal - sortedByValue[it].value.ordinal == 1
        }

        /** check for special case: A,2,3,4,5 straight */
        val isAceLowStraight = sortedByValue.map { it.value } == listOf(
            CardValue.TWO, CardValue.THREE, CardValue.FOUR, CardValue.FIVE, CardValue.ACE
        )

        val straight = isStraight || isAceLowStraight

        /** count frequencies of each value */
        val valueCounts = cards.groupingBy { it.value }.eachCount()
        val counts = valueCounts.values.sortedDescending()

        return when {
            straight && isFlush && sortedByValue.last().value == CardValue.ACE && !isAceLowStraight ->
                PokerHandRank.ROYAL_FLUSH

            straight && isFlush -> PokerHandRank.STRAIGHT_FLUSH
            counts.contains(4) -> PokerHandRank.FOUR_OF_A_KIND
            counts.contains(3) && counts.contains(2) -> PokerHandRank.FULL_HOUSE
            isFlush -> PokerHandRank.FLUSH
            straight -> PokerHandRank.STRAIGHT
            counts.contains(3) -> PokerHandRank.THREE_OF_A_KIND
            counts.count { it == 2 } == 2 -> PokerHandRank.TWO_PAIR
            counts.contains(2) -> PokerHandRank.ONE_PAIR

            else ->
                PokerHandRank.HIGH_CARD
        }
    }

    /**
     * calculates the score of all players based on poker hand rankings. and called when game ended
     */
    private fun calculateScore() {

        val game = rootService.currentGame ?: return

        val ranked = game.players.map { player ->
            val allCards = player.hiddenCards + player.openCards
            val handRank = evaluatePokerHand(allCards)

            createLogEntry("${player.name} has: $handRank")


            player to handRank
        }.sortedByDescending { it.second.ordinal }

        game.playerScores.clear()
        ranked.forEachIndexed { index, (player, handRank) ->
            game.playerScores.add(Triple(index + 1, handRank.ordinal, player.name))
        }
    }
}
