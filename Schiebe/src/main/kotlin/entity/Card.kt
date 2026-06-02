package entity
/**
 * represent a standard playing card using in the game
 *
 * a card is defined by the combination of its rank value and its suit
 *
 * @property value the "cardvalue" indicating the rank of the card
 * @property suit the "suitvalue" indicating the suit of the card
 */
data class Card(val value: CardValue, val suit: CardSuit) {

    /**
     * Returns a string representation of the card.
     *
     * @return The string representation of the card
     */
    override fun toString() = "$suit $value"
}