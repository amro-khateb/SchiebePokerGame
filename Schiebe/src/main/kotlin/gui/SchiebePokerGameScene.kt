package gui

import service.RootService
import tools.aqua.bgw.core.BoardGameScene
import tools.aqua.bgw.visual.ImageVisual
import entity.*
import service.*
import tools.aqua.bgw.components.container.CardStack
import tools.aqua.bgw.components.container.LinearLayout
import tools.aqua.bgw.components.gamecomponentviews.CardView
import tools.aqua.bgw.components.uicomponents.Button
import tools.aqua.bgw.components.uicomponents.Label
import tools.aqua.bgw.components.uicomponents.TextArea
import tools.aqua.bgw.core.Alignment
import tools.aqua.bgw.core.Color
import tools.aqua.bgw.util.Font
import tools.aqua.bgw.visual.ColorVisual

/**
 * this class is the main game screen where the actual poker game happens
 * it shows the table, the cards, and the buttons for the players
 * this screen allow us to do the following actions or events:
 * shows cards: it displays the 3 cards in the center and the cards in each player's hand
 * player actions: it has buttons for shifting cards left/right and swapping cards
 * updates the UI: it changes the images and text whenever a player makes a move
 * multiple players: it automatically moves the seats for 2, 3, or 4 players
 */
class SchiebePokerGameScene(private val rootService: RootService) :
    BoardGameScene(SCENE_WIDTH, SCENE_HEIGHT, background = ImageVisual("background.png")), Refreshable {

    companion object {
        private const val BASE_WIDTH = 1200
        private const val BASE_HEIGHT = 800
        private const val SCENE_WIDTH = 2100
        private const val SCENE_HEIGHT = 1080
        private val UNIFORM_SCALE = minOf(
            SCENE_WIDTH.toDouble() / BASE_WIDTH,
            SCENE_HEIGHT.toDouble() / BASE_HEIGHT
        )
    }

    private fun scaledX(value: Int): Int = value * SCENE_WIDTH / BASE_WIDTH
    private fun scaledY(value: Int): Int = value * SCENE_HEIGHT / BASE_HEIGHT
    private fun scaledWidth(value: Int): Int = scaledX(value)
    private fun scaledHeight(value: Int): Int = scaledY(value)
    private fun scaledFont(value: Int): Int = (value * UNIFORM_SCALE).toInt()
    private fun scaledCardScale(value: Double): Double = value * UNIFORM_SCALE

    private var centerCards = 0 /** center cards */
    private var openHandCards = 0 /** player hand cards */
    private val cardImageLoader = CardImageLoader()
    private var chosenCardDeck = false /** when card in the center clicked */
    private var chosenCardActive = false /** when card in the player hand clicked */
    private var isClickedSdCard1 = false /** center cards */
    private var isClickedSdCard2 = false /** center cards */
    private var isClickedSdCard3 = false /** center cards */
    private var isClickedActivePlayerCard1 = false /** player cards */
    private var isClickedActivePlayerCard2 = false /** player cards */
    private var isClickedActivePlayerCard3 = false /** player cards */

    val game = rootService.currentGame

    private val pushLeftButton = Label(
        posY = scaledY(325),
        posX = scaledX(325),
        width = scaledWidth(100),
        height = scaledHeight(90),
        visual = ImageVisual("pushLeftArrow.png")
    ).apply {
        onMouseClicked = {
            rootService.playerActionService.pushLeft()
            enableCards() /** make the disabled cards clickable (hand and center cards)*/
        }
    }

    private val pushRightButton: Label = Label(
        posY = scaledY(325),
        posX = scaledX(770),
        width = scaledWidth(100),
        height = scaledHeight(90),
        visual = ImageVisual("pushRightArrow.png")
    ).apply {
        onMouseClicked = {
            rootService.playerActionService.pushRight()
            enableCards()
        }
    }

    private val swapOneCard: Button = Button(
        posY = scaledY(660),
        posX = scaledX(1030),
        width = scaledWidth(170),
        height = scaledHeight(25),
        text = "Swap One"
    ).apply {
        onMouseClicked = {
            if (chosenCardDeck && chosenCardActive) {
                rootService.playerActionService.swapOneCard(openHandCards, centerCards)
            }
        }
    }

    private val swapAllButton: Button = Button(
        posY = scaledY(690),
        posX = scaledX(1030),
        width = scaledWidth(170),
        height = scaledHeight(25),
        text = "Swap All"
    ).apply {
        onMouseClicked = {
            if (!chosenCardDeck && !chosenCardActive) {
                rootService.playerActionService.swapAllCards()
            }
        }
    }

    private val swapNothingButton: Button = Button(
        posY = scaledY(720),
        posX = scaledX(1030),
        width = scaledWidth(170),
        height = scaledHeight(25),
        text = "Swap Nothing"
    ).apply {
        onMouseClicked = {
            disableCards()
            rootService.gameService.endTurn()
        }
    }

    private val quitButton = Button(
        posY = scaledY(750),
        posX = scaledX(1030),
        width = scaledWidth(170),
        height = scaledHeight(25),
        text = "End Game"
    ).apply {
        onMouseClicked = {
            rootService.gameService.endGame()
        }
    }

    /** pushing the center cards from the center to left/right */
    private val pushingCenterCard1 = CardView(
        posX = scaledX(410),
        posY = scaledY(270),
        front = cardImageLoader.backImage
    ).apply {
        this.scale(scaledCardScale(0.6))
        this.showFront()
        this.onMouseClicked = {
            if (isClickedSdCard1) {
                this.scale(scaledCardScale(0.6))
                chosenCardDeck = false
                isClickedSdCard1 = false
            } else {
                centerCards = 0
                this.scale(scaledCardScale(0.7))
                pushingCenterCard2.scale(scaledCardScale(0.6))
                pushingCenterCard3.scale(scaledCardScale(0.6))
                chosenCardDeck = true
                isClickedSdCard1 = true
                isClickedSdCard2 = false
                isClickedSdCard3 = false
            }
        }
    }

    private val pushingCenterCard2: CardView = CardView(
        posX = scaledX(540),
        posY = scaledY(270),
        front = cardImageLoader.frontImageFor(CardSuit.DIAMONDS, CardValue.ACE)
    ).apply {
        this.scale(scaledCardScale(0.6))
        this.showFront()
        onMouseClicked =
            {
                if (isClickedSdCard2) {
                    this.scale(scaledCardScale(0.6))
                    chosenCardDeck = false
                    isClickedSdCard2 = false
                } else {
                    this.scale(scaledCardScale(0.7))
                    centerCards = 1
                    pushingCenterCard1.scale(scaledCardScale(0.6))
                    pushingCenterCard3.scale(scaledCardScale(0.6))
                    chosenCardDeck = true
                    isClickedSdCard2 = true
                    isClickedSdCard1 = false
                    isClickedSdCard3 = false
                }
            }
    }

    private val pushingCenterCard3: CardView = CardView(
        posX = scaledX(660),
        posY = scaledY(270),
        front = cardImageLoader.backImage
    ).apply {
        this.showFront()
        this.scale(scaledCardScale(0.6))
        onMouseClicked =
            {
                if (isClickedSdCard3) {
                    this.scale(scaledCardScale(0.6))
                    chosenCardDeck = false
                    isClickedSdCard3 = false
                } else {
                    this.scale(scaledCardScale(0.7))
                    centerCards = 2
                    pushingCenterCard1.scale(scaledCardScale(0.6))
                    pushingCenterCard2.scale(scaledCardScale(0.6))
                    chosenCardDeck = true
                    isClickedSdCard3 = true
                    isClickedSdCard1 = false
                    isClickedSdCard2 = false
                }
            }
    }

    /** draw stack... one hidden card*/
    private val card4 = CardView(
        posX = scaledX(650),
        posY = scaledY(250),
        front = cardImageLoader.backImage
    ).apply {
        this.scale(scaledCardScale(0.6))
        this.showBack()
    }

    private val roundCountLabel: Label = Label(
        height = scaledHeight(200),
        width = scaledWidth(300),
        posX = scaledX(-10),
        posY = scaledY(-25),
        text = "test:",
            font = Font(size = scaledFont(25), color = Color.ORANGE, fontWeight = Font.FontWeight.BOLD)
    )

    private val leftPlayerLabel: Label = Label(
        height = scaledHeight(200),
        width = scaledWidth(300),
        posX = scaledX(0),
        posY = scaledY(100),
        text = "Active Player:",
        font = Font(size = scaledFont(25), color = Color.ORANGE, fontWeight = Font.FontWeight.BOLD)
    )

    private val leftPlayerCard1 = CardView(
        posX = scaledX(120),
        posY = scaledY(185),
        front = cardImageLoader.frontImageFor(CardSuit.HEARTS, CardValue.KING)
    ).apply {
        this.showFront()
        this.scale(scaledCardScale(0.55))
        this.rotation = 90.0
    }

    private val leftPlayerCard2 = CardView(
        posX = scaledX(120),
        posY = scaledY(275),
        front = cardImageLoader.frontImageFor(CardSuit.HEARTS, CardValue.KING)
    ).apply {
        this.showFront()
        this.scale(scaledCardScale(0.55))
        this.rotation = 90.0
    }

    private val leftPlayerCard3 = CardView(
        posX = scaledX(120),
        posY = scaledY(365),
        front = cardImageLoader.frontImageFor(CardSuit.HEARTS, CardValue.KING)
    ).apply {
        this.showFront()
        this.scale(scaledCardScale(0.55))
        this.rotation = 90.0
    }

    private val rightPlayerLabel: Label = Label(
        height = scaledHeight(200),
        width = scaledWidth(300),
        posX = scaledX(840),
        posY = scaledY(420),
        text = "Active Player:",
        font = Font(size = scaledFont(25), color = Color.ORANGE, fontWeight = Font.FontWeight.BOLD)
    )

    private val rightPlayerCard1 = CardView(
        posX = scaledX(950),
        posY = scaledY(185),
        front = cardImageLoader.frontImageFor(CardSuit.HEARTS, CardValue.KING)
    ).apply {
        this.showFront()
        this.scale(scaledCardScale(0.55))
        this.rotation = 90.0
    }

    private val rightPlayerCard2 = CardView(
        posX = scaledX(950),
        posY = scaledY(275),
        front = cardImageLoader.frontImageFor(CardSuit.HEARTS, CardValue.KING)
    ).apply {
        this.showFront()
        this.scale(scaledCardScale(0.55))
        this.rotation = 90.0
    }

    private val rightPlayerCard3 = CardView(
        posX = scaledX(950),
        posY = scaledY(365),
        front = cardImageLoader.frontImageFor(CardSuit.HEARTS, CardValue.KING)
    ).apply {
        this.showFront()
        this.scale(scaledCardScale(0.55))
        this.rotation = 90.0
    }

    private val topPlayerLabel: Label = Label(
        height = scaledHeight(200),
        width = scaledWidth(300),
        posX = scaledX(580),
        posY = scaledY(40),
        text = "Active Player:",
        font = Font(size = scaledFont(25), color = Color.ORANGE, fontWeight = Font.FontWeight.BOLD)
    )

    private val topPlayerCard1 = CardView(
        posX = scaledX(630),
        posY = scaledY(70),
        front = cardImageLoader.frontImageFor(CardSuit.HEARTS, CardValue.KING)
    ).apply {
        this.scale(scaledCardScale(0.55))
        this.showFront()
    }

    private val topPlayerCard2 = CardView(
        posX = scaledX(540),
        posY = scaledY(70),
        front = cardImageLoader.frontImageFor(CardSuit.HEARTS, CardValue.KING)
    ).apply {
        this.showFront()
        this.scale(scaledCardScale(0.55))
    }

    private val topPlayerCard3 = CardView(
        posX = scaledX(450),
        posY = scaledY(70),
        front = cardImageLoader.frontImageFor(CardSuit.HEARTS, CardValue.KING)
    ).apply {
        this.showFront()
        this.scale(scaledCardScale(0.55))
    }

    private val currentPlayerLabel = Label(
        height = scaledHeight(200),
        width = scaledWidth(200),
        posX = scaledX(250),
        posY = scaledY(600),
        text = "Active Player:",
        font = Font(size = scaledFont(25), color = Color.ORANGE, fontWeight = Font.FontWeight.BOLD)
    )

    private val currentPlayerNameLabel = Label(
        height = scaledHeight(200),
        width = scaledWidth(200),
        posX = scaledX(250),
        posY = scaledY(650),
        text = "Active Player",
        font = Font(size = scaledFont(25), color = Color.ORANGE, fontWeight = Font.FontWeight.BOLD)
    )

    private val moveLogTitle = Label(
        width = scaledWidth(280),
        height = scaledHeight(40),
        posX = scaledX(920),
        posY = scaledY(0),
        text = "GAME HISTORY",
        alignment = Alignment.CENTER,
        font = Font(size = scaledFont(18), color = Color.WHITE, fontWeight = Font.FontWeight.BOLD),
        visual = ColorVisual(Color(0x20282D))
    )

    private val moveLogLabel = TextArea(
        width = scaledWidth(280),
        height = scaledHeight(160),
        posX = scaledX(920),
        posY = scaledY(40),
        text = "",
        font = Font(size = scaledFont(14), color = Color(0xFFFFFF), family = "Arial"),
        visual = ColorVisual(Color(0x20282D))
    )

    /** first open card for the current player */
    private val currentPlayerCard1 = CardView(
        posX = scaledX(450),
        posY = scaledY(465),
        front = cardImageLoader.backImage
    ).apply {
        this.scale(scaledCardScale(0.55))
        this.showFront()
        onMouseClicked = {
            if (isClickedActivePlayerCard1) {
                this.scale(scaledCardScale(0.55))
                chosenCardActive = false
                isClickedActivePlayerCard1 = false
            } else {
                openHandCards = 0
                this.scale(scaledCardScale(0.65))
                currentPlayerCard2.scale(scaledCardScale(0.55))
                currentPlayerCard3.scale(scaledCardScale(0.55))
                chosenCardActive = true
                isClickedActivePlayerCard1 = true
                isClickedActivePlayerCard2 = false
                isClickedActivePlayerCard3 = false
            }
        }
    }

    private val currentPlayerCard2: CardView = CardView(
        posX = scaledX(540),
        posY = scaledY(465),
        front = cardImageLoader.frontImageFor(CardSuit.HEARTS, CardValue.KING)
    ).apply {
        this.scale(scaledCardScale(0.55))
        this.showFront()
        onMouseClicked = {
            if (isClickedActivePlayerCard2) {
                this.scale(scaledCardScale(0.55))
                chosenCardActive = false
                isClickedActivePlayerCard2 = false
            } else {
                openHandCards = 1
                this.scale(scaledCardScale(0.65))
                currentPlayerCard1.scale(scaledCardScale(0.55))
                currentPlayerCard3.scale(scaledCardScale(0.55))
                chosenCardActive = true
                isClickedActivePlayerCard2 = true
                isClickedActivePlayerCard1 = false
                isClickedActivePlayerCard3 = false
            }
        }
    }

    private val currentPlayerCard3: CardView = CardView(
        posX = scaledX(630),
        posY = scaledY(465),
        front = cardImageLoader.frontImageFor(CardSuit.HEARTS, CardValue.KING)
    ).apply {
        this.scale(scaledCardScale(0.55))
        this.showFront()
        onMouseClicked = {
            if (isClickedActivePlayerCard3) {
                this.scale(scaledCardScale(0.55))
                chosenCardActive = false
                isClickedActivePlayerCard3 = false
            } else {
                openHandCards = 2
                this.scale(scaledCardScale(0.65))
                currentPlayerCard1.scale(scaledCardScale(0.55))
                currentPlayerCard2.scale(scaledCardScale(0.55))
                chosenCardActive = true
                isClickedActivePlayerCard3 = true
                isClickedActivePlayerCard1 = false
                isClickedActivePlayerCard2 = false
            }
        }
    }

    /** first hidden card for current player */
    private val hiddenActivePlayerCard1 = CardView(
        posX = scaledX(490),
        posY = scaledY(615),
        front = cardImageLoader.backImage
    ).apply {
        this.scale(scaledCardScale(0.55))
        this.showBack()
        onMousePressed = {
            this.showFront()
        }
        onMouseReleased = {
            this.showBack()
        }
    }

    private val hiddenActivePlayerCard2 = CardView(
        posX = scaledX(590),
        posY = scaledY(615),
        front = cardImageLoader.backImage
    ).apply {
        this.scale(scaledCardScale(0.55))
        this.showBack()
        onMousePressed = {
            this.showFront()
        }
        onMouseReleased = {
            this.showBack()
        }
    }

    private val drawPile: CardStack<CardView> = CardStack<CardView>(
        height = scaledHeight(200),
        width = scaledWidth(130),
        posX = scaledX(800),
        posY = scaledY(70),
    ).apply {
        this.push(card4)
    }

    private val drawPileLabel = CardView(
        height = scaledHeight(100),
        width = scaledWidth(60),
        posX = scaledX(800),
        posY = scaledY(200),
        front = cardImageLoader.backImage
    )

    /**
     * to sort the cards of player who didn't play right now without needing to set posX/Y for
     * each paper... 0--> cards next to each other, -50--> making sure that the cards will be in the top edge
     * */
    private val linearLayoutTopPlayer = LinearLayout<CardView>(
        posX = scaledX(500),
        posY = scaledY(-30),
        spacing = 0,
        width = scaledWidth(200),
        height = scaledHeight(200)
    )

    private val linearLayoutLeftPlayer = LinearLayout<CardView>(
        posX = scaledX(-80),
        posY = scaledY(250),
        spacing = 0,
        width = scaledWidth(200),
        height = scaledHeight(250),
    ).apply {
        this.rotation = 90.0
    }

    private val linearLayoutRightPlayer = LinearLayout<CardView>(
        posX = scaledX(1000),
        posY = scaledY(250),
        spacing = 0,
        width = scaledWidth(200),
        height = scaledHeight(250)
    ).apply { this.rotation = 90.0 }

    private val discardPileCard = CardView(
        height = scaledHeight(200),
        width = scaledWidth(120),
        posX = scaledX(270),
        posY = scaledY(465),
        front = cardImageLoader.blankImage
    ).apply {
        this.scale(scaledCardScale(0.5))
        this.showFront()
    }

    private fun resetSelectionState() {
        chosenCardDeck = false
        chosenCardActive = false
        isClickedSdCard1 = false
        isClickedSdCard2 = false
        isClickedSdCard3 = false
        isClickedActivePlayerCard1 = false
        isClickedActivePlayerCard2 = false
        isClickedActivePlayerCard3 = false
    }

    private fun updateHeader(game: SchiebePokerGame) {
        currentPlayerNameLabel.text = game.players[game.currentPlayer].name
        roundCountLabel.text = "Round Number: ${game.currentRound}/${game.gameRound}"
        updateMoveLog(game)
    }

    private fun updateCenterCards(game: SchiebePokerGame) {
        pushingCenterCard1.apply {
            scale(scaledCardScale(0.6))
            frontVisual = cardImageLoader.frontImageFor(game.centerCards[0].suit, game.centerCards[0].value)
            showFront()
        }
        pushingCenterCard2.apply {
            scale(scaledCardScale(0.6))
            frontVisual = cardImageLoader.frontImageFor(game.centerCards[1].suit, game.centerCards[1].value)
            showFront()
        }
        pushingCenterCard3.apply {
            scale(scaledCardScale(0.6))
            frontVisual = cardImageLoader.frontImageFor(game.centerCards[2].suit, game.centerCards[2].value)
            showFront()
        }
    }

    private fun updateCurrentPlayerCards(game: SchiebePokerGame) {
        currentPlayerCard1.apply {
            scale(scaledCardScale(0.55))
            frontVisual = cardImageLoader.frontImageFor(
                game.players[game.currentPlayer].openCards[0].suit,
                game.players[game.currentPlayer].openCards[0].value
            )
            showFront()
        }
        currentPlayerCard2.apply {
            scale(scaledCardScale(0.55))
            frontVisual = cardImageLoader.frontImageFor(
                game.players[game.currentPlayer].openCards[1].suit,
                game.players[game.currentPlayer].openCards[1].value
            )
            showFront()
        }
        currentPlayerCard3.apply {
            scale(scaledCardScale(0.55))
            frontVisual = cardImageLoader.frontImageFor(
                game.players[game.currentPlayer].openCards[2].suit,
                game.players[game.currentPlayer].openCards[2].value
            )
            showFront()
        }

        hiddenActivePlayerCard1.frontVisual = cardImageLoader.frontImageFor(
            game.players[game.currentPlayer].hiddenCards[0].suit,
            game.players[game.currentPlayer].hiddenCards[0].value
        )
        hiddenActivePlayerCard2.frontVisual = cardImageLoader.frontImageFor(
            game.players[game.currentPlayer].hiddenCards[1].suit,
            game.players[game.currentPlayer].hiddenCards[1].value
        )
    }

    private fun updateOtherPlayers() {
        val game = rootService.currentGame
        checkNotNull(game) { "No game is currently running" }

        when (game.players.size) {
            2 -> {
                topPlayerCard1.apply {
                    frontVisual =
                        cardImageLoader.frontImageFor(
                            game.players[(game.currentPlayer + 1) % game.players.size].openCards[0].suit,
                            game.players[(game.currentPlayer + 1) % game.players.size].openCards[0].value
                        )
                    this.showFront()
                }

                topPlayerCard2.apply {
                    frontVisual =
                        cardImageLoader.frontImageFor(
                            game.players[(game.currentPlayer + 1) % game.players.size].openCards[1].suit,
                            game.players[(game.currentPlayer + 1) % game.players.size].openCards[1].value
                        )
                    this.showFront()
                }

                topPlayerCard3.apply {
                    frontVisual =
                        cardImageLoader.frontImageFor(
                            game.players[(game.currentPlayer + 1) % game.players.size].openCards[2].suit,
                            game.players[(game.currentPlayer + 1) % game.players.size].openCards[2].value
                        )
                    this.showFront()
                }

                topPlayerLabel.text = game.players[(game.currentPlayer + 1) % game.players.size].name
            }

            3 -> {
                topPlayerCard1.apply {
                    frontVisual =
                        cardImageLoader.frontImageFor(
                            game.players[(game.currentPlayer + 2) % game.players.size].openCards[0].suit,
                            game.players[(game.currentPlayer + 2) % game.players.size].openCards[0].value
                        )
                    this.showFront()
                }

                topPlayerCard2.apply {
                    frontVisual =
                        cardImageLoader.frontImageFor(
                            game.players[(game.currentPlayer + 2) % game.players.size].openCards[1].suit,
                            game.players[(game.currentPlayer + 2) % game.players.size].openCards[1].value
                        )
                    this.showFront()
                }

                topPlayerCard3.apply {
                    frontVisual =
                        cardImageLoader.frontImageFor(
                            game.players[(game.currentPlayer + 2) % game.players.size].openCards[2].suit,
                            game.players[(game.currentPlayer + 2) % game.players.size].openCards[2].value
                        )
                    this.showFront()
                }

                leftPlayerCard1.apply {
                    frontVisual =
                        cardImageLoader.frontImageFor(
                            game.players[(game.currentPlayer + 1) % game.players.size].openCards[0].suit,
                            game.players[(game.currentPlayer + 1) % game.players.size].openCards[0].value
                        )
                    this.showFront()
                }

                leftPlayerCard2.apply {
                    frontVisual =
                        cardImageLoader.frontImageFor(
                            game.players[(game.currentPlayer + 1) % game.players.size].openCards[1].suit,
                            game.players[(game.currentPlayer + 1) % game.players.size].openCards[1].value
                        )
                    this.showFront()
                }

                leftPlayerCard3.apply {
                    frontVisual =
                        cardImageLoader.frontImageFor(
                            game.players[(game.currentPlayer + 1) % game.players.size].openCards[2].suit,
                            game.players[(game.currentPlayer + 1) % game.players.size].openCards[2].value
                        )
                    this.showFront()
                }

                topPlayerLabel.text = game.players[(game.currentPlayer + 2) % game.players.size].name

                leftPlayerLabel.text = game.players[(game.currentPlayer + 1) % game.players.size].name
            }

            4 -> {
                topPlayerCard1.apply {
                    frontVisual =
                        cardImageLoader.frontImageFor(
                            game.players[(game.currentPlayer + 2) % game.players.size].openCards[0].suit,
                            game.players[(game.currentPlayer + 2) % game.players.size].openCards[0].value
                        )
                    this.showFront()
                }

                topPlayerCard2.apply {
                    frontVisual =
                        cardImageLoader.frontImageFor(
                            game.players[(game.currentPlayer + 2) % game.players.size].openCards[1].suit,
                            game.players[(game.currentPlayer + 2) % game.players.size].openCards[1].value
                        )
                    this.showFront()
                }

                topPlayerCard3.apply {
                    frontVisual =
                        cardImageLoader.frontImageFor(
                            game.players[(game.currentPlayer + 2) % game.players.size].openCards[2].suit,
                            game.players[(game.currentPlayer + 2) % game.players.size].openCards[2].value
                        )
                    this.showFront()
                }

                leftPlayerCard1.apply {
                    frontVisual =
                        cardImageLoader.frontImageFor(
                            game.players[(game.currentPlayer + 1) % game.players.size].openCards[0].suit,
                            game.players[(game.currentPlayer + 1) % game.players.size].openCards[0].value
                        )
                    this.showFront()
                }

                leftPlayerCard2.apply {
                    frontVisual =
                        cardImageLoader.frontImageFor(
                            game.players[(game.currentPlayer + 1) % game.players.size].openCards[1].suit,
                            game.players[(game.currentPlayer + 1) % game.players.size].openCards[1].value
                        )
                    this.showFront()
                }

                leftPlayerCard3.apply {
                    frontVisual =
                        cardImageLoader.frontImageFor(
                            game.players[(game.currentPlayer + 1) % game.players.size].openCards[2].suit,
                            game.players[(game.currentPlayer + 1) % game.players.size].openCards[2].value
                        )
                    this.showFront()
                }

                rightPlayerCard1.apply {
                    frontVisual =
                        cardImageLoader.frontImageFor(
                            game.players[((game.currentPlayer + 3) % game.players.size)].openCards[2].suit,
                            game.players[((game.currentPlayer + 3) % game.players.size)].openCards[2].value
                        )
                    this.showFront()
                }

                rightPlayerCard2.apply {
                    frontVisual =
                        cardImageLoader.frontImageFor(
                            game.players[(game.currentPlayer + 3) % game.players.size].openCards[1].suit,
                            game.players[(game.currentPlayer + 3) % game.players.size].openCards[1].value
                        )
                    this.showFront()
                }

                rightPlayerCard3.apply {
                    frontVisual =
                        cardImageLoader.frontImageFor(
                            game.players[(game.currentPlayer + 3) % game.players.size].openCards[0].suit,
                            game.players[(game.currentPlayer + 3) % game.players.size].openCards[0].value
                        )
                    this.showFront()
                }

                topPlayerLabel.text = game.players[(game.currentPlayer + 2) % game.players.size].name
                leftPlayerLabel.text = game.players[(game.currentPlayer + 1) % game.players.size].name
                rightPlayerLabel.text = game.players[(game.currentPlayer + 3) % game.players.size].name
            }
        }
    }

    private fun refreshScene() {
        val game = rootService.currentGame
        checkNotNull(game) { "No game is currently running" }
        resetSelectionState()
        updateHeader(game)
        updateCenterCards(game)
        updateCurrentPlayerCards(game)
        updateOtherPlayers()
    }

    private fun configurePlayerLayout(playerCount: Int) {
        val game = rootService.currentGame
        checkNotNull(game) { "No game is currently running" }
        when (playerCount) {
            3 -> {
                removeComponents(
                    leftPlayerCard1, leftPlayerCard2, leftPlayerCard3, linearLayoutLeftPlayer,
                    rightPlayerCard1, rightPlayerCard2, rightPlayerCard3, linearLayoutRightPlayer,
                    currentPlayerLabel, leftPlayerLabel, rightPlayerLabel, topPlayerLabel, currentPlayerNameLabel
                )
                addComponents(
                    leftPlayerCard1, leftPlayerCard2, leftPlayerCard3, linearLayoutLeftPlayer,
                    currentPlayerLabel, leftPlayerLabel, topPlayerLabel, currentPlayerNameLabel
                )
            }

            4 -> {
                removeComponents(
                    leftPlayerCard1, leftPlayerCard2, leftPlayerCard3, linearLayoutLeftPlayer,
                    rightPlayerCard1, rightPlayerCard2, rightPlayerCard3, linearLayoutRightPlayer,
                    currentPlayerLabel, leftPlayerLabel, rightPlayerLabel, topPlayerLabel, currentPlayerNameLabel
                )
                addComponents(
                    rightPlayerCard1, rightPlayerCard2, rightPlayerCard3, linearLayoutRightPlayer,
                    leftPlayerCard1, leftPlayerCard2, leftPlayerCard3, linearLayoutLeftPlayer,
                    currentPlayerLabel, leftPlayerLabel, rightPlayerLabel, topPlayerLabel, currentPlayerNameLabel
                )
            }

            else -> {
                removeComponents(
                    topPlayerCard1, topPlayerCard2, topPlayerCard3, currentPlayerLabel, leftPlayerLabel,
                    rightPlayerLabel, topPlayerLabel, currentPlayerCard1, currentPlayerCard2,  currentPlayerCard3,
                    hiddenActivePlayerCard1, hiddenActivePlayerCard2, linearLayoutTopPlayer, leftPlayerCard1,
                    leftPlayerCard2, leftPlayerCard3, linearLayoutLeftPlayer, rightPlayerCard1, rightPlayerCard2,
                    rightPlayerCard3, linearLayoutRightPlayer, currentPlayerNameLabel
                )
                addComponents(
                    topPlayerCard1, topPlayerCard2, topPlayerCard3, currentPlayerLabel, topPlayerLabel,
                    currentPlayerCard1, currentPlayerCard2, currentPlayerCard3, hiddenActivePlayerCard1,
                    hiddenActivePlayerCard2, linearLayoutTopPlayer, currentPlayerNameLabel
                )
            }
        }
    }

    override fun refreshAfterGameStart() {
        val game = rootService.currentGame
        checkNotNull(game) { "No game is running" }
        refreshScene()
        disableCards()
        configurePlayerLayout(game.players.size)
    }

    private fun updateMoveLog(game: SchiebePokerGame) {
        val entries = game.moveLog.takeLast(10)
        moveLogLabel.text = entries.joinToString("\n").trimEnd()
    }

    override fun refreshAfterTurnStart() {
        refreshScene()
        enableCards()
    }

    private fun disableCards() {
        pushingCenterCard1.isDisabled = true
        pushingCenterCard2.isDisabled = true
        pushingCenterCard3.isDisabled = true
        currentPlayerCard1.isDisabled = true
        currentPlayerCard2.isDisabled = true
        currentPlayerCard3.isDisabled = true
    }

    private fun enableCards() {
        pushingCenterCard1.isDisabled = false
        pushingCenterCard2.isDisabled = false
        pushingCenterCard3.isDisabled = false
        currentPlayerCard1.isDisabled = false
        currentPlayerCard2.isDisabled = false
        currentPlayerCard3.isDisabled = false
    }


    /**
     * this function updates the screen after the player does something (like swap or shift)
     * it does the following:
     * 1) takes sure the game is actually running
     * 2) if there are cards in the discard pile, it shows the last card on top so players can see it
     * 3) calls the main refresh function to update all other cards and names on the table
     */
    override fun refreshAfterAction() {
        val game = rootService.currentGame
        checkNotNull(game) { "No game is currently running" }

        if (game.discardPile.isNotEmpty()) {
            discardPileCard.apply {
                frontVisual = cardImageLoader.frontImageFor(
                    game.discardPile.first().suit,
                    game.discardPile.first().value
                )
                this.showFront()
            }
        }
        refreshScene()
    }

    /**
     * this function runs automatically when a player's turn is finished,
     * and it does the following:
     * 1) it calls the [refreshScene] function to show the new cards and the next player's name
     * 2) it makes sure the screen is ready for the next person to play
     */
    override fun refreshAfterTurnEnd() {
        refreshScene()
        disableCards()
    }

    init {
        linearLayoutRightPlayer.addAll(
            CardView(front = cardImageLoader.backImage).apply { scale(scaledCardScale(0.4)) },
            CardView(front = cardImageLoader.backImage).apply { scale(scaledCardScale(0.4)) }
        )
        linearLayoutLeftPlayer.addAll(
            CardView(front = cardImageLoader.backImage).apply { scale(scaledCardScale(0.4)) },
            CardView(front = cardImageLoader.backImage).apply { scale(scaledCardScale(0.4)) }
        )
        linearLayoutTopPlayer.addAll(
            CardView(front = cardImageLoader.backImage).apply { scale(scaledCardScale(0.4)) },
            CardView(front = cardImageLoader.backImage).apply { scale(scaledCardScale(0.4)) }
        )

        addComponents(
            roundCountLabel,
            moveLogTitle,
            moveLogLabel,
            pushLeftButton,
            pushRightButton,
            swapOneCard,
            swapAllButton,
            swapNothingButton,
            quitButton,
            currentPlayerLabel,
            topPlayerCard1, topPlayerCard2, topPlayerCard3,
            currentPlayerCard1, currentPlayerCard2, currentPlayerCard3,
            hiddenActivePlayerCard1, hiddenActivePlayerCard2,
            linearLayoutTopPlayer,
            pushingCenterCard2, pushingCenterCard1, pushingCenterCard3,
            drawPile,
            discardPileCard,
            drawPileLabel
        )
    }
}
