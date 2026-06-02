package gui

import tools.aqua.bgw.core.MenuScene
import tools.aqua.bgw.core.Alignment
import tools.aqua.bgw.core.Color
import tools.aqua.bgw.components.layoutviews.Pane
import tools.aqua.bgw.components.uicomponents.Button
import tools.aqua.bgw.components.uicomponents.Label
import tools.aqua.bgw.components.uicomponents.UIComponent
import service.RootService
import service.Refreshable
import tools.aqua.bgw.util.Font
import tools.aqua.bgw.visual.ColorVisual
import tools.aqua.bgw.visual.ImageVisual

/**
 * This class represents a "waiting screen" that appears between player turns, and it is used to
 * stops the action so players can switch seats and then tells the next player which round is starting
 * and then wait for the next player to click "continue" before showing the game cards
 * @param rootService The main service that connects the logic to this screen.
 */

class IntermissionScene(private val rootService: RootService) :
    MenuScene(2100, 1080, background = ImageVisual("background.png")), Refreshable {

    companion object {
        private val CHAMPAGNE_GOLD = Color(0xF4E2B8)
        private val METALLIC_GOLD = Color(0xC7A44C)
        private val RICH_RED_TINT = Color(74, 4, 4, 145)
        private val PANEL_COLOR = Color(18, 18, 18, 210)
        private val BUTTON_FILL = Color(8, 8, 8, 235)
        private const val FONT_FAMILY = "Montserrat"
    }

    private val backgroundTint = Label(
        width = 2100,
        height = 1080,
        posX = 0,
        posY = 0,
        text = "",
        visual = ColorVisual(RICH_RED_TINT)
    )

    private val contentPane = Pane<UIComponent>(
        width = 900,
        height = 420,
        posX = 2100 / 2 - 900 / 2,
        posY = 1080 / 2 - 420 / 2,
        visual = ColorVisual(PANEL_COLOR)
    )

    private val messageLabel = Label(
        width = 900,
        height = 100,
        posX = 0,
        posY = 40,
        text = "TURN COMPLETE",
        alignment = Alignment.CENTER,
        font = Font(size = 42, color = CHAMPAGNE_GOLD, family = FONT_FAMILY, fontWeight = Font.FontWeight.BOLD)
    )

    private val roundInfoLabel = Label(
        width = 900,
        height = 80,
        posX = 0,
        posY = 150,
        text = "",
        alignment = Alignment.CENTER,
        font = Font(size = 28, color = CHAMPAGNE_GOLD, family = FONT_FAMILY)
    )

    private val nextPlayerLabel = Label(
        width = 900,
        height = 80,
        posX = 0,
        posY = 225,
        text = "",
        alignment = Alignment.CENTER,
        font = Font(size = 34, color = CHAMPAGNE_GOLD, family = FONT_FAMILY, fontWeight = Font.FontWeight.BOLD)
    )

    private val continueButtonFrame = Label(
        width = 328,
        height = 68,
        posX = 900 / 2 - 328 / 2,
        posY = 316,
        text = "",
        visual = ColorVisual(METALLIC_GOLD)
    )

    private val continueButton = Button(
        width = 320,
        height = 60,
        posX = 900 / 2 - 320 / 2,
        posY = 320,
        text = "CONTINUE"
    ).apply {
        visual = ColorVisual(BUTTON_FILL)
        font = Font(size = 24, color = CHAMPAGNE_GOLD, family = FONT_FAMILY, fontWeight = Font.FontWeight.BOLD)
        onMouseClicked = {
            rootService.gameService.startTurn()
        }
    }

    /**
     * this part sets up the screen when it is first created,
     * and it uses [addComponents] to put the message, round info, and the
     * "continue" button onto the screen so the player can see them
     */
    init {
        opacity = 0.9
        contentPane.addAll(messageLabel, roundInfoLabel, nextPlayerLabel, continueButtonFrame, continueButton)
        addComponents(backgroundTint, contentPane)
    }

    /**
     * this function runs after a player finishes their turn, and it does 2 things:
     * 1) check game: makes sure there is a game currently running
     * 2) update text: changes the text on the screen to show which round just finished and which one is starting now
     */
    override fun refreshAfterTurnEnd() {
        val game = rootService.currentGame
        if (game != null) {
            roundInfoLabel.text = "Your turn in this round is complete"
            val nextPlayer = game.players[game.currentPlayer].name
            nextPlayerLabel.text = "NEXT PLAYER: $nextPlayer"
        }
    }
}
