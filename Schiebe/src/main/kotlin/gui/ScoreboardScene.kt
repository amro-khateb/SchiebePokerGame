package gui

import entity.Card
import entity.CardSuit
import entity.PokerHandRank
import service.Refreshable
import service.RootService
import tools.aqua.bgw.components.layoutviews.Pane
import tools.aqua.bgw.components.uicomponents.Button
import tools.aqua.bgw.components.uicomponents.Label
import tools.aqua.bgw.components.uicomponents.UIComponent
import tools.aqua.bgw.core.Alignment
import tools.aqua.bgw.core.Color
import tools.aqua.bgw.core.MenuScene
import tools.aqua.bgw.util.Font
import tools.aqua.bgw.visual.ColorVisual

/**
 * this class is the "end screen" or "scoreboard" that shows when the game is over
 * it's do the following:
 * 1) it lists all players from first place to last place
 * 2) it shows the rank, name, and final points for everyone
 * 3) it has a button to let players start a new game easily
 */
class ScoreboardScene(
    private val rootService: RootService,
    private val onRestart: () -> Unit,
    private val onQuit: () -> Unit
) : MenuScene(2100, 1080), Refreshable {

    companion object {
        private val DEEP_RED_OVERLAY = Color(74, 4, 4, 72)
        private val PANEL_BORDER = Color(0xC7A44C)
        private val PANEL_FILL = Color(24, 24, 24, 214)
        private val CHAMPAGNE_GOLD = Color(0xF4E2B8)
        private val METALLIC_GOLD = Color(0xD4AF37)
        private val SOFT_WHITE = Color(0xF5F2EB)
        private val BUTTON_FILL = Color(12, 12, 12, 236)
        private val ROW_FILL = Color(34, 34, 34, 180)
        private val CARD_FILL = Color(245, 242, 235, 232)
        private val CARD_TEXT_DARK = Color(0x1A1A1A)
        private val HEART_RED = Color(0xA32020)
        private const val FONT_FAMILY = "Montserrat"
    }

    private val backgroundTint = Label(
        width = 2100,
        height = 1080,
        posX = 0,
        posY = 0,
        text = "",
        visual = ColorVisual(DEEP_RED_OVERLAY)
    )

    private val containerFrame = Label(
        width = 848,
        height = 668,
        posX = 2100 / 2 - 848 / 2,
        posY = 1080 / 2 - 668 / 2,
        text = "",
        visual = ColorVisual(PANEL_BORDER)
    )

    private val contentPane = Pane<UIComponent>(
        width = 840,
        height = 660,
        posX = 2100 / 2 - 840 / 2,
        posY = 1080 / 2 - 660 / 2,
        visual = ColorVisual(PANEL_FILL)
    )

    private val titleLabel = Label(
        text = "FINAL RESULTS",
        width = 840,
        height = 80,
        posX = 0,
        posY = 24,
        alignment = Alignment.CENTER,
        font = Font(34, CHAMPAGNE_GOLD, FONT_FAMILY, fontWeight = Font.FontWeight.BOLD)
    )

    private val subtitleLabel = Label(
        text = "Rank   Player   Score   Final Hand",
        width = 760,
        height = 44,
        posX = 40,
        posY = 94,
        alignment = Alignment.CENTER_LEFT,
        font = Font(20, CHAMPAGNE_GOLD, FONT_FAMILY, fontWeight = Font.FontWeight.BOLD)
    )

    private val restartButtonFrame = Label(
        width = 288,
        height = 68,
        posX = 840 / 2 - 288 - 12,
        posY = 576,
        text = "",
        visual = ColorVisual(METALLIC_GOLD)
    )

    private val restartButton = Button(
        text = "RESTART",
        width = 270,
        height = 60,
        posX = 840 / 2 - 280 - 12,
        posY = 580,
        font = Font(22, CHAMPAGNE_GOLD, FONT_FAMILY, fontWeight = Font.FontWeight.BOLD)
    ).apply {
        visual = ColorVisual(BUTTON_FILL)
        onMouseClicked = { onRestart() }
    }

    private val quitButtonFrame = Label(
        width = 288,
        height = 68,
        posX = 840 / 2 + 12,
        posY = 576,
        text = "",
        visual = ColorVisual(METALLIC_GOLD)
    )

    private val quitButton = Button(
        text = "QUIT",
        width = 280,
        height = 60,
        posX = 840 / 2 + 16,
        posY = 580,
        font = Font(22, CHAMPAGNE_GOLD, FONT_FAMILY, fontWeight = Font.FontWeight.BOLD)
    ).apply {
        visual = ColorVisual(BUTTON_FILL)
        onMouseClicked = { onQuit() }
    }

    private val dynamicComponents = mutableListOf<UIComponent>()

    init {
        background = ColorVisual(Color(26, 26, 26, 220))
        contentPane.addAll(
            titleLabel,
            subtitleLabel,
            restartButtonFrame,
            restartButton,
            quitButtonFrame,
            quitButton
        )
        addComponents(backgroundTint, containerFrame, contentPane)
    }

    override fun refreshAfterGameEnd() {
        val game = rootService.currentGame
        checkNotNull(game) { "there is no running game" }

        dynamicComponents.forEach(contentPane::remove)
        dynamicComponents.clear()

        val playersByName = game.players.associateBy { it.name }

        game.playerScores.forEachIndexed { index, (rank, score, name) ->
            val player = playersByName[name]
            val cards = if (player == null) emptyList() else player.openCards + player.hiddenCards
            val handRankText = if (score in PokerHandRank.entries.indices) {
                PokerHandRank.entries[score].name.replace("_", " ")
            } else {
                "UNKNOWN"
            }
            dynamicComponents += createScoreRow(index, rank, name, score, handRankText, cards)
        }

        contentPane.addAll(*dynamicComponents.toTypedArray())
    }

    private fun createScoreRow(
        rowIndex: Int,
        rank: Int,
        playerName: String,
        score: Int,
        handRankText: String,
        cards: List<Card>
    ): List<UIComponent> {
        val rowTop = 152 + rowIndex * 96
        val components = mutableListOf<UIComponent>()

        components += Label(
            width = 760,
            height = 78,
            posX = 40,
            posY = rowTop,
            text = "",
            visual = ColorVisual(ROW_FILL)
        )

        components += Label(
            width = 86,
            height = 54,
            posX = 54,
            posY = rowTop + 12,
            text = rankIcon(rank),
            alignment = Alignment.CENTER,
            font = Font(26, METALLIC_GOLD, FONT_FAMILY, fontWeight = Font.FontWeight.BOLD)
        )

        components += Label(
            width = 58,
            height = 54,
            posX = 118,
            posY = rowTop + 12,
            text = rank.toString(),
            alignment = Alignment.CENTER_LEFT,
            font = Font(24, CHAMPAGNE_GOLD, FONT_FAMILY, fontWeight = Font.FontWeight.BOLD)
        )

        components += Label(
            width = 182,
            height = 54,
            posX = 176,
            posY = rowTop + 12,
            text = playerName,
            alignment = Alignment.CENTER_LEFT,
            font = Font(24, SOFT_WHITE, FONT_FAMILY, fontWeight = Font.FontWeight.BOLD)
        )

        components += Label(
            width = 74,
            height = 54,
            posX = 348,
            posY = rowTop + 12,
            text = score.toString(),
            alignment = Alignment.CENTER_LEFT,
            font = Font(22, CHAMPAGNE_GOLD, FONT_FAMILY, fontWeight = Font.FontWeight.BOLD)
        )

        components += Label(
            width = 110,
            height = 54,
            posX = 418,
            posY = rowTop + 12,
            text = handRankText,
            alignment = Alignment.CENTER_LEFT,
            font = Font(18, CHAMPAGNE_GOLD, FONT_FAMILY)
        )

        cards.take(5).forEachIndexed { cardIndex, card ->
            components += createCardFrame(rowTop, cardIndex)
            components += createCardLabel(card, rowTop, cardIndex)
        }

        return components
    }

    private fun createCardFrame(rowTop: Int, cardIndex: Int): Label =
        Label(
            width = 52,
            height = 66,
            posX = 548 + cardIndex * 46,
            posY = rowTop + 6,
            text = "",
            visual = ColorVisual(METALLIC_GOLD)
        )

    private fun createCardLabel(card: Card, rowTop: Int, cardIndex: Int): Label {
        val cardColor = when (card.suit) {
            CardSuit.HEARTS, CardSuit.DIAMONDS -> HEART_RED
            CardSuit.CLUBS, CardSuit.SPADES -> CARD_TEXT_DARK
        }

        return Label(
            width = 46,
            height = 60,
            posX = 551 + cardIndex * 46,
            posY = rowTop + 9,
            text = "${card.value}\n${suitText(card.suit)}",
            alignment = Alignment.CENTER,
            font = Font(16, cardColor, FONT_FAMILY, fontWeight = Font.FontWeight.BOLD),
            visual = ColorVisual(CARD_FILL)
        )
    }

    private fun rankIcon(rank: Int): String = if (rank == 1) "★" else "◎"

    private fun suitText(suit: CardSuit): String = when (suit) {
        CardSuit.CLUBS -> "C"
        CardSuit.SPADES -> "S"
        CardSuit.HEARTS -> "H"
        CardSuit.DIAMONDS -> "D"
    }
}
