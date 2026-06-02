package entity

/**
 * represents the player within the schiebepoker game
 *
 * each player manages a set of hidden and open cards and tracks there current intended action for the turn
 *
 * @property name the unique identifier or display name of the player
 * @property hiddenCards a collection of "card" objects held privately by the players
 * @property openCards a collection of "card" objects held by the player that are visible to others
 */

data class Player(val name: String) {
    var hiddenCards: MutableList<Card> = mutableListOf()
    var openCards: MutableList<Card> = mutableListOf()
}
