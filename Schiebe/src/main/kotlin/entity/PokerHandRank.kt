package entity

/**
 * Represents the ranking of poker hands in the game.
 *
 * The elements are ordered by their strength from weakest ([HIGH_CARD])
 * to strongest ([ROYAL_FLUSH]). This order allows using the "ordinal"
 * property to compare hand strengths.
 */

enum class PokerHandRank {
    HIGH_CARD,
    ONE_PAIR,
    TWO_PAIR,
    THREE_OF_A_KIND,
    STRAIGHT,
    FLUSH,
    FULL_HOUSE,
    FOUR_OF_A_KIND,
    STRAIGHT_FLUSH,
    ROYAL_FLUSH
}