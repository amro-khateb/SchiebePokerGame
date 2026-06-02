package gui

import service.*
import tools.aqua.bgw.util.Font
import tools.aqua.bgw.components.uicomponents.Label
import tools.aqua.bgw.core.MenuScene
import tools.aqua.bgw.visual.ColorVisual
import service.RootService
import tools.aqua.bgw.components.layoutviews.Pane
import tools.aqua.bgw.components.uicomponents.Button
import tools.aqua.bgw.components.uicomponents.TextField
import tools.aqua.bgw.components.uicomponents.UIComponent
import tools.aqua.bgw.core.Alignment
import tools.aqua.bgw.core.Color
import kotlin.system.exitProcess

/**
 * this class creates the menu screen where players start a new game, and it's make the user able to set the game by:
 * set names, add/remove player/ set rounds and starting the game
 */

class NewGameMenuScene(private val rootService: RootService) : MenuScene(2100, 1080,
    background = ColorVisual(Color(0x4A0404))), Refreshable {

    companion object {
        private val MATTE_BACKGROUND = Color(0x4A0404)
        private val PANEL_BACKGROUND = Color(0x1A1A1A)
        private val CHAMPAGNE_GOLD = Color(0xF4E2B8)
        private val METALLIC_GOLD = Color(0xC7A44C)
        private val POLISHED_GOLD = Color(0xD4AF37)
        private val BRIGHT_GOLD = Color(0xE6C76A)
        private val FIELD_BACKGROUND = Color(0x241818)
        private const val FONT_FAMILY = "Montserrat"
    }

    private val contentPane = Pane<UIComponent>(
        width = 700,
        height = 900,
        posX = 2100 / 2 - 700 / 2,
        posY = 1080 / 2 - 900 / 2,
        visual = ColorVisual(PANEL_BACKGROUND)
    )

    // This label is used to display the title of the scene
    private val titleLabel = Label(
        text = "Schiebe Poker Game",
        width = 700,
        height = 100,
        posX = 0,
        posY = 38,
        alignment = Alignment.CENTER,
        font = Font(34, CHAMPAGNE_GOLD, FONT_FAMILY, fontWeight = Font.FontWeight.BOLD)
    )

    private val playerDefaultInputFrame = Label(
        width = 610,
        height = 83,
        posX = 45,
        posY = 146,
        text = "",
        visual = ColorVisual(METALLIC_GOLD)
    )

    // This text field is used to enter the name of the first player (default)
    private val playerDefaultInput = TextField(
        prompt = "Name",
        width = 600,
        height = 75,
        posX = 50,
        posY = 150,
        font = Font(24, CHAMPAGNE_GOLD, FONT_FAMILY, fontWeight = Font.FontWeight.BOLD),
        visual = ColorVisual(FIELD_BACKGROUND),
    )

    // This button is used to remove the first player (default)
    private val playerRemove = Button(
        width = 75,
        height = 75,
        posX = 575,
        posY = 150,
        font = Font(35, Color.BLACK, FONT_FAMILY, fontWeight = Font.FontWeight.BOLD),
        text = "-"
    ).applyButtonTheme()
        .apply {
        onMouseClicked = {
            removePlayer(0)
        }
    }

    // This button is used to add a new player
    private val playerAdd = Button(
        width = 75,
        height = 75,
        posX = 305,
        posY = 265,
        font = Font(35, Color.BLACK, FONT_FAMILY, fontWeight = Font.FontWeight.BOLD),
        text = "+"
    ).applyButtonTheme()
        .apply {
        // When the button is clicked, a new player is added
        onMouseClicked = {
            addPlayer()
        }
    }

    // Group all player inputs and remove buttons in lists to easily manage them
    private val playerInputFrames = mutableListOf(playerDefaultInputFrame)
    private val playerInputs = mutableListOf(playerDefaultInput)
    private val playerRemoves = mutableListOf(playerRemove)
    private var selectedRounds = 2

    // This button is used to exit the application
    private val exitButton = Button(
        text = "QUIT",
        width = 280,
        height = 60,
        posX = 50,
        posY = 790,
        font = Font(22, Color.BLACK, FONT_FAMILY, fontWeight = Font.FontWeight.BOLD)
    ).applyButtonTheme()
        .apply {
        onMouseClicked = {
            exitProcess(0)
        }
    }

    private val roundsLabel = Label(
        text = "Rounds:",
        width = 140,
        height = 90,
        posX = 82,
        posY = 660,
        alignment = Alignment.CENTER_RIGHT,
        font = Font(28, CHAMPAGNE_GOLD, FONT_FAMILY, fontWeight = Font.FontWeight.BOLD)
    )

    private val roundButtons = listOf(
        createRoundButton(2, 242, 650),
        createRoundButton(3, 312, 650),
        createRoundButton(4, 382, 650),
        createRoundButton(5, 242, 720),
        createRoundButton(6, 312, 720),
        createRoundButton(7, 382, 720)
    )

    private val startButton = Button(
        text = "START",
        width = 280,
        height = 60,
        posX = 370,
        posY = 790,
        font = Font(22, Color.BLACK, FONT_FAMILY, fontWeight = Font.FontWeight.BOLD)
    ).applyButtonTheme()
        .apply {
        onMouseClicked = {
            val playerNames = playerInputs.filter { it.text.isNotBlank() }.map { it.text }
            if (playerNames.size in 2..4) {
                rootService.gameService.createGame(playerNames, selectedRounds)
            }
        }
    }

    /** Initialize the scene by setting the background color and adding all components to the content pane */
    init {
        background = ColorVisual(MATTE_BACKGROUND)
        contentPane.addAll(
            titleLabel, playerDefaultInputFrame, playerDefaultInput, playerRemove, playerAdd, startButton,
            roundsLabel, exitButton
        )
        contentPane.addAll(*roundButtons.toTypedArray())
        updateRoundButtonSelection()
        addComponents(contentPane)
    }

    private fun createRoundButton(round: Int, posX: Int, posY: Int): Button =
        Button(
            text = round.toString(),
            width = 60,
            height = 60,
            posX = posX,
            posY = posY,
            font = Font(24, Color.BLACK, FONT_FAMILY, fontWeight = Font.FontWeight.BOLD)
        ).applyButtonTheme()
            .apply {
            onMouseClicked = {
                selectedRounds = round
                updateRoundButtonSelection()
            }
        }

    private fun updateRoundButtonSelection() {
        roundButtons.forEach { button ->
            val isSelected = button.text == selectedRounds.toString()
            button.visual = if (isSelected) {
                ColorVisual(BRIGHT_GOLD)
            } else {
                ColorVisual(POLISHED_GOLD)
            }
        }
    }

    private fun Button.applyButtonTheme(): Button = apply {
        visual = ColorVisual(POLISHED_GOLD)
    }

    /**
     * adds a new player input field and remove button to the scene
     */
    private fun addPlayer() {
        // Disallow adding more than four players
        if (playerInputs.size >= 4) return

        // Get the current index of the player input field to be created
        val currentI = playerInputs.size

        val newPlayerInputFrame = Label(
            width = 610,
            height = 83,
            posX = 45,
            posY = 146 + 100 * playerInputs.size,
            text = "",
            visual = ColorVisual(METALLIC_GOLD)
        )

        // Create a new player input field
        val newPlayerInput = TextField(
            prompt = "Name",
            width = 600,
            height = 75,
            posX = 50,
            posY = 150 + 100 * playerInputs.size,
            font = Font(24, CHAMPAGNE_GOLD, FONT_FAMILY, fontWeight = Font.FontWeight.BOLD),
            visual = ColorVisual(FIELD_BACKGROUND),
        )


        // Create a new remove button for the player input field
        val newPlayerRemove = Button(
            width = 75,
            height = 75,
            posX = 575,
            posY = 150 + 100 * playerInputs.size,
            font = Font(35, Color.BLACK, FONT_FAMILY, fontWeight = Font.FontWeight.BOLD),
            text = "-"
        ).applyButtonTheme()
            .apply {
            // When the button is clicked, the player input field is removed
            onMouseClicked = {
                removePlayer(currentI)
            }
        }

        // Add the new player input field and remove button to the scene and the lists
        contentPane.add(newPlayerInputFrame)
        contentPane.add(newPlayerInput)
        contentPane.add(newPlayerRemove)
        playerInputFrames.add(newPlayerInputFrame)
        playerInputs.add(newPlayerInput)
        playerRemoves.add(newPlayerRemove)

        // Move the add player button down by 100 pixels
        playerAdd.posY += 100
    }

    /**
     * Removes the player input field and remove button at the given index.
     *
     * @param index The index of the player input field and remove button to be removed
     */
    private fun removePlayer(index: Int) {
        // Disallow removing the last player remaining
        if (playerInputs.size > 2) {
            // Remove the player input field and remove button at the given index
            contentPane.remove(playerInputFrames[index])
            contentPane.remove(playerInputs[index])
            contentPane.remove(playerRemoves[index])
            playerInputFrames.removeAt(index)
            playerInputs.removeAt(index)
            playerRemoves.removeAt(index)

            // Iterate over all player input fields and remove buttons after the removed index
            // Move them up by 100 pixels to fill the gap
            // Update the on click event of the remove buttons to remove the correct player
            for (i in index until playerInputs.size) {
                playerInputFrames[i].posY -= 100
                playerInputs[i].posY -= 100
                playerRemoves[i].posY -= 100
                playerRemoves[i].onMouseClicked = {
                    removePlayer(i)
                }
            }

            // Move the add player button up by 100 pixels
            playerAdd.posY -= 100
        }
    }
}
