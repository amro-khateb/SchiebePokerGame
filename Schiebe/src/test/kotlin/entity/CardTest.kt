package entity

import kotlin.test.*

/**
 * test for card entity to ensure data integrity of suits and values
 */

class CardTest {

    /**
     * verifies that the card correctly holds the assigned "cardSuit" and "cardValue"
     */

    @Test
    fun holdsCorrectValues() {
        val suit = CardSuit.SPADES
        val value = CardValue.ACE
        val card = Card(suit = suit, value = value)

        assertEquals(suit, card.suit, "the card suit should be SPADES")
        assertEquals(value, card.value, "the card value should be ACE")
    }
}