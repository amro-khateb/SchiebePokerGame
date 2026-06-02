package entity

/**
 * represents the main stat of a schiebepoker game session
 *
 * this entity tracks the progression of the game, including players,
 * rounds, and the various card piles used during gameplay
 *
 * @property currentPlayer the index or ID of the player whose turn it is
 * @property gameRound the current overall game round number
 * @property currentRound a specific round within the game phase
 * @property players a list of "player" objects participating in the game (2-4)
 * @property centerCards the list of "card" objects currently placed in the center of the table
 * @property drawPile thr stack of "card" objects available for players to drow from
 * @property discardPile the stack of "card" objects that have been played or discarded
 * @property countAction a counter tracking the number of actions performed in the current turn
 * @property moveLog a mutable list of strings where each string represents a recorded action or event in the game
 * @property playerScores a mutable list containing the final game results/ranking
 */

class SchiebePokerGame(var currentPlayer: Int,
                       var gameRound: Int,
                       var currentRound: Int,
                       val players: MutableList<Player> = mutableListOf(),
                       var centerCards: MutableList<Card> = mutableListOf(),
                       var drawPile: MutableList<Card> = mutableListOf(),
                       var discardPile: MutableList<Card> = mutableListOf(),
                       var playerScores: MutableList<Triple<Int, Int, String>> = mutableListOf())
{
    var countAction: Int = 0
    val moveLog: MutableList<String> = mutableListOf()
}
