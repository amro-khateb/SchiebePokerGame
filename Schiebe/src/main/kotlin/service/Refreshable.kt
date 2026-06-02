package service

/**
 * This interface provides a mechanism for the service layer classes to communicate
 * (usually to the GUI classes) that certain changes have been made to the entity
 * layer, so that the user interface can be updated accordingly.
 *
 * Default (empty) implementations are provided for all methods, so that implementing
 * GUI classes only need to react to events relevant to them.
 *
 * @see AbstractRefreshingService
 */
interface Refreshable {

    /**
     * called immediately after a new game has been set up and started.
     * should refresh the entier UI to show initial hands, stacks...
     */
    fun refreshAfterGameStart() {}

    /**
     * called at the beginning of a new turn.
     * should update UI elements to reflect whose turn it is
     */
    fun refreshAfterTurnStart() {}

    /**
     * called at the very end of a turn, before thr next player starts
     */
    fun refreshAfterTurnEnd() {}

    /**
     * called when the game finished (when the last player do the last action in the last round)
     * should display the final results (scours) of each player and the winner
//     * @param playerScore the score of players after finish the game
     */
    fun refreshAfterGameEnd() {}

    /**
     * called when the draw stack becomes empty and is refilled from the discard pile
     */
    fun refreshAfterRefillStack() {}

    /**
     * called after a player performs a specific action (like pushing or swapping cards)
     * inside their turn, but the turn hasn't ended yet
     * should update the displayed cards to reflect the action
     */
    fun refreshAfterAction() {}


}