package service

import kotlin.*

/**
 * service responsible for handling player actions during the game
 * @param rootService reference to the root service
 */

class PlayerActionService(private val rootService: RootService) : AbstractRefreshingService() {

    /**
     * performs a push action to the left and then the cards in the center shifted to the left,
     * and leftmost goes to discard, and the rightmost filled from drow pile
     * @throws IllegalArgumentException the player can't make more than 2 actions
     */
    fun pushLeft() {
        val game = rootService.currentGame ?: return
        val player = game.players[game.currentPlayer]

        require(game.countAction < 2) {"Player has already performed 2 actions this turn"}

        /** check if draw pile needs refilling */
        if (game.drawPile.isEmpty()) {
            rootService.gameService.refillDrawStack()
        }

        /** push left: leftmost card to discard, shift others left, new card from draw on right */
        val leftMostCard = game.centerCards.removeAt(0)
        game.discardPile.add(0, leftMostCard) /** add first */

        val newCard = game.drawPile.removeFirst()
        game.centerCards.add(newCard)

        game.countAction++

        /** save and present in thr Logger the actions that have been applied */
        rootService.gameService.createLogEntry ("${player.name} pushed cards to the left")

        /** check if turn is completed */
        if (game.countAction == 2) {
            rootService.gameService.endTurn()
        }
        onAllRefreshables { refreshAfterAction() }
    }

    /**
     * performs a push action to the right and then the cards in the center shifted to the right,
     * and rightmost filled from draw stack
     * @throws IllegalArgumentException the player can't make more than 2 actions
     */
    fun pushRight() {

        /** can i make it global? */
        val game = rootService.currentGame ?: return
        val player = game.players[game.currentPlayer]

        require(game.countAction < 2) {"Player has already performed 2 actions this turn"}

        /** check if draw pile needs refilling */
        if (game.drawPile.isEmpty()) {
            rootService.gameService.refillDrawStack()
        }

        /** push right: rightmost card to discard, shift others right, new card from draw on left */
        val rightMostCard = game.centerCards.removeAt(2)
        game.discardPile.add(0, rightMostCard) /** add first*/

        /** draw new card and insert at the beginning */
        val newCard = game.drawPile.removeFirst()
        game.centerCards.add(0, newCard)

        game.countAction++

        /** save and present in thr Logger the actions that have been applied */
        rootService.gameService.createLogEntry ("${player.name} pushed cards to the right")

        if (game.countAction == 2) {
            rootService.gameService.endTurn()
        }
        onAllRefreshables { refreshAfterAction() }
    }


    /**
     * performs a "swap nothing" action (pass)
     * @throws IllegalArgumentException the player can't make more than 2 actions
     */

    fun swapNothing() {

        val game = rootService.currentGame ?: return
        val player = game.players[game.currentPlayer]

        require(game.countAction < 2) {"Player has already performed 2 actions this turn"}

        game.countAction++

        /** save and present in thr Logger the actions that have been applied */
        rootService.gameService.createLogEntry ("${player.name} chose not to swap any cards")

        if (game.countAction == 2) {
            rootService.gameService.endTurn()
        }
        onAllRefreshables { refreshAfterAction() }
    }

    /**
     * swaps one card between player's cards and center cards
     * @param playerCardIdx index of player's card to swap (0-2)
     * @param sharedCardIdx index of center card to swap (0-2)
     * @throws IllegalArgumentException the player can't make more than 2 actions
     * @throws playerCardIdx the player should choose one of the 3 cards in his hand (index 0..2)
     * @throws sharedCardIdx player should choose one of the 3 cards in the center (index 0..2)
     */
    fun swapOneCard(playerCardIdx: Int, sharedCardIdx: Int) {

        val game = rootService.currentGame ?: return
        val player = game.players[game.currentPlayer]

        /** checking if the player can do more actions and the chosen
         * card from the player in the hand and in the center (boolean ture/false)
         */
        require(game.countAction < 2) {"Player has already performed 2 actions this turn"}
        require(playerCardIdx in 0..2) {"player card index must be 0-2"}
        require(sharedCardIdx in 0..2) {"center card index must be 0-2"}

        val tempCard  = player.openCards[playerCardIdx]
        player.openCards[playerCardIdx] = game.centerCards[sharedCardIdx]
        game.centerCards[sharedCardIdx] = tempCard

        game.countAction++

        /** determine position description for log */
        val playerPosition = when (playerCardIdx) {
            0 -> "left"
            1 -> "middle"
            else -> "right"
        }
        val centerPosition = when (sharedCardIdx) {
            0 -> "left"
            1 -> "middle"
            else -> "right"
        }

        rootService.gameService.createLogEntry(
            "${player.name} swapped their $playerPosition open card with $centerPosition center card")

        if (game.countAction == 2) {
            rootService.gameService.endTurn()
        }
        onAllRefreshables { refreshAfterAction() }
    }

    /**
     * swaps all three of player's open cards with all three center cards
     * @throws IllegalArgumentException the player can't make more than 2 actions
     */
    fun swapAllCards() {

        val game = rootService.currentGame ?: return
        val player = game.players[game.currentPlayer]

        require(game.countAction < 2) {"Player has already performed 2 actions this turn"}

        /** swap all cards */
        for (i in 0..2) {
            val tempCard = player.openCards[i]
            player.openCards[i] = game.centerCards[i]
            game.centerCards[i] = tempCard
        }

        game.countAction++

        rootService.gameService.createLogEntry(
            "${player.name} swapped all cards")

        /** check if turn is completed */
        if (game.countAction == 2) {
            rootService.gameService.endTurn()
        }
        onAllRefreshables { refreshAfterAction() }
    }
}