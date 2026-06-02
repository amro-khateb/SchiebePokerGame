package entity

import kotlin.test.*

/**
 * tests for the player entity, focusing on name assignment and card association
 */
class PlayerTest {

    /**
     * verifies that the player name is correctly assigned and card collections are initialized
     */

    @Test
    fun playerNameAndAssignment() {
        val playerName = "amro"
        val player = Player(playerName)

        assertEquals(playerName, player.name)
        assertNotNull(player.hiddenCards)
        assertNotNull(player.openCards)

    }
}