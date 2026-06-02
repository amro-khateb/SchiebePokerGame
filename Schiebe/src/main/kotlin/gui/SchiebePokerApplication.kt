package gui

import tools.aqua.bgw.core.BoardGameApplication
import service.*
import tools.aqua.bgw.core.WindowMode

/**
 * this is the main class for the schiebePoker game. it is like the "boss" of the app that holds everything together
 * this class allow to the program to do the following:
 * 1) setup: it creates the game logic (rootService) and all the screens (scenes)
 * 2) connect: it connects the logic to the screens so they can talk to each other
 * 3) show screens: it shows the Start Menu when you open the app
 * 4) change Scenes: it hides the menu when the game starts and shows the scoreboard when the game ends
 */
class SchiebePokerApplication : BoardGameApplication("SchiebePoker", 2100, 1080,
    WindowMode.FULLSCREEN
), Refreshable {

    private val rootService = RootService()
    private val gameScene = SchiebePokerGameScene(rootService)
    private val newGameMenuScene: NewGameMenuScene = NewGameMenuScene(rootService)

    private val scoreboardScene = ScoreboardScene(
        rootService, onRestart = {
            showGameScene(gameScene)
            showMenuScene(newGameMenuScene)
        },
        onQuit = { exit() }
    )

    private val intermissionScene = IntermissionScene(rootService)

    init {
        rootService.addRefreshables(
            this, gameScene, scoreboardScene, intermissionScene, newGameMenuScene
        )
    }

    private val schiebePokerGameScene = SchiebePokerGameScene(rootService)

    init {
        rootService.gameService.addRefreshable(
            this
        )
        rootService.gameService.addRefreshable(
            gameScene
        )
        rootService.gameService.addRefreshable(
            intermissionScene
        )
        rootService.gameService.addRefreshable(
            newGameMenuScene
        )
        rootService.gameService.addRefreshable(
            schiebePokerGameScene
        )
        rootService.gameService.addRefreshable(
            scoreboardScene
        )

        rootService.playerActionService.addRefreshable(
            this
        )
        rootService.playerActionService.addRefreshable(
            gameScene
        )
        rootService.playerActionService.addRefreshable(
            intermissionScene
        )
        rootService.playerActionService.addRefreshable(
            newGameMenuScene
        )
        rootService.playerActionService.addRefreshable(
            schiebePokerGameScene
        )
        rootService.playerActionService.addRefreshable(
            scoreboardScene
        )

        rootService.gameService.startTurn()
        this.showGameScene(gameScene)
        this.showMenuScene(newGameMenuScene)
    }

    override fun refreshAfterGameStart() {
        hideMenuScene()
    }

    override fun refreshAfterGameEnd() {
        showMenuScene(scoreboardScene)
    }

    override fun refreshAfterTurnEnd() {
        showMenuScene(intermissionScene)
    }

    override fun refreshAfterTurnStart() {
        hideMenuScene()
        showGameScene(gameScene)
    }
}