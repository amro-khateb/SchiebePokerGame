package service

import entity.SchiebePokerGame

/**
 * The root service class is responsible for managing services and the entity layer reference.
 * This class acts as a central hub for every other service within the application.
 *
 */
class RootService {

    val gameService = GameService(this)
    val playerActionService = PlayerActionService(this)

    /**
     * the currently active game. can be "null", if no game has started yet
     */
    var currentGame : SchiebePokerGame? = null

    /**
     * Adds the provided [newRefreshable] to all services connected
     * to this root service
     * @param newRefreshable to add the refreshable
     */
    fun addRefreshable(newRefreshable: Refreshable) {
        gameService.addRefreshable(newRefreshable)
        playerActionService.addRefreshable(newRefreshable)
    }
    /**
     * Adds each of the provided [newRefreshables] to all services
     * connected to this root service
     * @param newRefreshables to add the refreshable
     */
    fun addRefreshables(vararg newRefreshables: Refreshable) {
        newRefreshables.forEach { addRefreshable(it) }
    }
}