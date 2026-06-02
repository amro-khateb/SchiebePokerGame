package entity

import kotlin.test.*

/**
 * test for schiebepokergame entity, focusing on initialization, player participation, and card pile management
 */
class SchiebePokerGameTest {

    /**
     * verifies that the game starts with correct initial values and that
     * all card piles and log are properly initialized
     */
    @Test
    fun testGameInitializationState () {

        val player1 = Player(name = "amro")
        val player2 = Player(name = "alice")

        // create the game object
        val game = SchiebePokerGame(
            currentPlayer = 0,
            gameRound = 1,
            currentRound = 1,
            players = mutableListOf(player1, player2)
        )

        // testing if values have correctly stored
        assertEquals(0, game.currentPlayer, "the current player should be 0")
        assertEquals(1, game.gameRound, "game should start at round 1")
        assertEquals(2, game.players.size, "there should be 2 players in the list")

        assertEquals(0, game.countAction, "initial countAction should be 0")
        assertTrue(game.moveLog.isEmpty(), "move log should be empty at the start")
    }

    /**
     * this test checks if the game data updates correctly when we manually add actions and cards, and
     * we want to make sure that:
     * 1) the action counter increases properly
     * 2) the game log correctly saves what happened
     * 3) new cards are successfully added to the draw pile
     * this is like checking if the game state saves the notes we write in it
     */
    @Test
    fun testAddingActionAndCards(){
        val game = SchiebePokerGame(0,1,1)

        game.countAction = 1
        game.moveLog.add("player 0 drew a card")

        val card = Card(suit = CardSuit.HEARTS, value = CardValue.KING)
        game.drawPile.add(card)

        /** testing updating the data */
        assertEquals(1, game.countAction)
        assertEquals(1, game.moveLog.size)
        assertEquals("player 0 drew a card", game.moveLog[0])
        assertEquals(1, game.drawPile.size)
    }
}