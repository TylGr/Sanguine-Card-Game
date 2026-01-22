import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.List;
import org.junit.Before;
import org.junit.Test;
import sanguine.controller.DeckReader;
import sanguine.model.BasicCard;
import sanguine.model.Board;
import sanguine.model.Card;
import sanguine.model.Deck;
import sanguine.model.Player;
import sanguine.model.PlayerColor;
import sanguine.model.SanguineModel;
import sanguine.model.SanguineModelImpl;
import sanguine.strategies.FillFirstStrategy;
import sanguine.strategies.MaximizeRowScoreStrategy;
import sanguine.strategies.Move;
import sanguine.strategies.SanguineStrategy;

/**
 * Tests for the FillFirstStrategy and MaximizeRowScoreStrategy.
 * Demonstrates correct tie-breaking and move selection behavior.
 */
public class StrategyTest {

  private BasicCard card1;
  private BasicCard card2;
  private BasicCard card3;

  /**
   * Set up for testing.
   */
  @Before
  public void setUp() {
    char[][] influence1 = {
        {'X', 'X', 'I', 'X', 'X'},
        {'X', 'X', 'I', 'X', 'X'},
        {'I', 'I', 'C', 'I', 'I'},
        {'X', 'X', 'I', 'X', 'X'},
        {'X', 'X', 'I', 'X', 'X'}
    };

    char[][] influence2 = {
        {'X', 'X', 'X', 'X', 'X'},
        {'X', 'I', 'I', 'I', 'X'},
        {'X', 'I', 'C', 'I', 'X'},
        {'X', 'I', 'I', 'I', 'X'},
        {'X', 'X', 'X', 'X', 'X'}
    };

    char[][] influence3 = {
        {'I', 'I', 'I', 'I', 'I'},
        {'I', 'I', 'I', 'I', 'I'},
        {'I', 'I', 'C', 'I', 'I'},
        {'I', 'I', 'I', 'I', 'I'},
        {'I', 'I', 'I', 'I', 'I'}
    };

    card1 = new BasicCard("Card1", 1, 3, influence1);
    card2 = new BasicCard("Card2", 2, 5, influence2);
    card3 = new BasicCard("Card3", 1, 2, influence3);
  }


  @Test
  public void testFillFirstChoosesFirstValidMove() {

    List<Card> redCards = new ArrayList<>();
    redCards.add(card1);
    redCards.add(card2);
    Deck redDeck = new Deck(redCards);

    List<Card> blueCards = new ArrayList<>();
    blueCards.add(card3);
    Deck blueDeck = new Deck(blueCards);

    Player red = new Player(PlayerColor.RED, redDeck, 2, false);
    Player blue = new Player(PlayerColor.BLUE, blueDeck, 1, false);

    Board board = new Board(3, 3);

    SanguineModel model = new SanguineModelImpl(board, red, blue);

    SanguineStrategy fillFirst = new FillFirstStrategy();
    Move move = fillFirst.chooseMove(model);

    assertNotNull("FillFirst should find a valid move", move);
    assertEquals("Should choose first card in hand", 0, move.getCardIndex());
    assertEquals("Should choose first row", 0, move.getRow());
    assertEquals("Should choose first column with red pawns", 0, move.getCol());
  }

  @Test
  public void testFillFirstWithMultipleCardsAndPositions() {

    List<Card> redCards = new ArrayList<>();
    redCards.add(card2);
    redCards.add(card1);
    redCards.add(card3);
    Deck redDeck = new Deck(redCards);

    List<Card> blueCards = new ArrayList<>();
    blueCards.add(card1);
    Deck blueDeck = new Deck(blueCards);

    Player red = new Player(PlayerColor.RED, redDeck, 3, false);
    Player blue = new Player(PlayerColor.BLUE, blueDeck, 1, false);

    Board board = new Board(3, 5);

    SanguineModel model = new SanguineModelImpl(board, red, blue);

    SanguineStrategy fillFirst = new FillFirstStrategy();
    Move move = fillFirst.chooseMove(model);

    assertNotNull("FillFirst should find a valid move", move);
    assertEquals("Should skip card2 and choose card1", 1, move.getCardIndex());
    assertEquals("Should choose first row", 0, move.getRow());
    assertEquals("Should choose first valid column", 0, move.getCol());
  }

  @Test
  public void testFillFirstReturnsNullWhenNoMovesAvailable() {
    Board board = new Board(2, 3);

    board.getCell(0, 0).placeCard(card1, PlayerColor.BLUE);
    board.getCell(1, 0).placeCard(card2, PlayerColor.BLUE);

    List<Card> redCards = new ArrayList<>();
    redCards.add(card1);
    Deck redDeck = new Deck(redCards);

    List<Card> blueCards = new ArrayList<>();
    blueCards.add(card3);
    Deck blueDeck = new Deck(blueCards);

    Player red = new Player(PlayerColor.RED, redDeck, 1, false);
    Player blue = new Player(PlayerColor.BLUE, blueDeck, 1, false);

    SanguineModel model = new SanguineModelImpl(board, red, blue);

    SanguineStrategy fillFirst = new FillFirstStrategy();
    Move move = fillFirst.chooseMove(model);

    assertNull("FillFirst should return null when no moves available", move);
  }


  @Test
  public void testMaximizeRowScoreChoosesMoveThatWinsRow() {
    Board board = new Board(3, 5);

    board.getCell(0, 4).placeCard(card2, PlayerColor.BLUE);

    List<Card> redCards = new ArrayList<>();
    redCards.add(card1);
    redCards.add(card2);
    redCards.add(new BasicCard("BigCard", 1, 6, card1.getInfluence())); // value 6 - wins!
    Deck redDeck = new Deck(redCards);

    List<Card> blueCards = new ArrayList<>();
    blueCards.add(card3);
    Deck blueDeck = new Deck(blueCards);

    Player red = new Player(PlayerColor.RED, redDeck, 3, false);
    Player blue = new Player(PlayerColor.BLUE, blueDeck, 1, false);

    SanguineModel model = new SanguineModelImpl(board, red, blue);

    SanguineStrategy maxRowScore = new MaximizeRowScoreStrategy();
    Move move = maxRowScore.chooseMove(model);

    assertNotNull("MaximizeRowScore should find a move", move);
    assertEquals("Should choose the card that wins row 0", 2, move.getCardIndex());
    assertEquals("Should target row 0", 0, move.getRow());
    assertEquals("Should place in first valid column of row 0", 0, move.getCol());
  }

  @Test
  public void testMaximizeRowScoreSkipsRowsAlreadyWinning() {
    Board board = new Board(3, 5);

    board.getCell(0, 0).placeCard(card2, PlayerColor.RED);
    board.getCell(1, 4).placeCard(card1, PlayerColor.BLUE);

    List<Card> redCards = new ArrayList<>();
    redCards.add(new BasicCard("WinRow1", 1, 4, card1.getInfluence()));
    Deck redDeck = new Deck(redCards);

    List<Card> blueCards = new ArrayList<>();
    blueCards.add(card3);
    Deck blueDeck = new Deck(blueCards);

    Player red = new Player(PlayerColor.RED, redDeck, 1, false);
    Player blue = new Player(PlayerColor.BLUE, blueDeck, 1, false);

    SanguineModel model = new SanguineModelImpl(board, red, blue);

    board.getCell(1, 0).addPawn(PlayerColor.RED);

    SanguineStrategy maxRowScore = new MaximizeRowScoreStrategy();
    Move move = maxRowScore.chooseMove(model);

    assertNotNull("MaximizeRowScore should find a move", move);
    assertEquals("Should target row 1 (skip row 0 which is already won)", 1, move.getRow());
  }

  @Test
  public void testMaximizeRowScoreTieBreakingByCardIndex() {
    Board board = new Board(2, 5);

    // Blue has value 3 in row 0
    board.getCell(0, 4).placeCard(card1, PlayerColor.BLUE);

    List<Card> redCards = new ArrayList<>();
    redCards.add(new BasicCard("Win1", 1, 4, card1.getInfluence()));
    redCards.add(new BasicCard("Win2", 1, 5, card1.getInfluence()));
    Deck redDeck = new Deck(redCards);

    List<Card> blueCards = new ArrayList<>();
    blueCards.add(card3);
    Deck blueDeck = new Deck(blueCards);

    Player red = new Player(PlayerColor.RED, redDeck, 2, false);
    Player blue = new Player(PlayerColor.BLUE, blueDeck, 1, false);

    SanguineModel model = new SanguineModelImpl(board, red, blue);

    SanguineStrategy maxRowScore = new MaximizeRowScoreStrategy();
    Move move = maxRowScore.chooseMove(model);

    assertNotNull("MaximizeRowScore should find a move", move);
    assertEquals("Should choose first card that wins (index 0)", 0, move.getCardIndex());
  }

  @Test
  public void testMaximizeRowScoreTieBreakingByPosition() {
    Board board = new Board(2, 5);

    board.getCell(0, 4).placeCard(new BasicCard("B", 1, 2, card1.getInfluence()),
        PlayerColor.BLUE);

    board.getCell(0, 0).addPawn(PlayerColor.RED);
    board.getCell(0, 1).addPawn(PlayerColor.RED);

    List<Card> redCards = new ArrayList<>();
    redCards.add(card1);
    Deck redDeck = new Deck(redCards);

    List<Card> blueCards = new ArrayList<>();
    blueCards.add(card3);
    Deck blueDeck = new Deck(blueCards);

    Player red = new Player(PlayerColor.RED, redDeck, 1, false);
    Player blue = new Player(PlayerColor.BLUE, blueDeck, 1, false);

    SanguineModel model = new SanguineModelImpl(board, red, blue);

    SanguineStrategy maxRowScore = new MaximizeRowScoreStrategy();
    Move move = maxRowScore.chooseMove(model);

    assertNotNull("MaximizeRowScore should find a move", move);
    assertEquals("Should target row 0", 0, move.getRow());
    assertEquals("Should choose leftmost valid column", 0, move.getCol());
  }

  @Test
  public void testMaximizeRowScoreReturnsNullWhenCannotWinAnyRow() {
    Board board = new Board(3, 5);

    board.getCell(0, 4).placeCard(
        new BasicCard("B1", 1, 10, card1.getInfluence()), PlayerColor.BLUE);
    board.getCell(1, 4).placeCard(
        new BasicCard("B2", 1, 10, card1.getInfluence()), PlayerColor.BLUE);
    board.getCell(2, 4).placeCard(
        new BasicCard("B3", 1, 10, card1.getInfluence()), PlayerColor.BLUE);

    List<Card> redCards = new ArrayList<>();
    redCards.add(card1);
    redCards.add(card3);
    Deck redDeck = new Deck(redCards);

    List<Card> blueCards = new ArrayList<>();
    blueCards.add(card2);
    Deck blueDeck = new Deck(blueCards);

    Player red = new Player(PlayerColor.RED, redDeck, 2, false);
    Player blue = new Player(PlayerColor.BLUE, blueDeck, 1, false);

    SanguineModel model = new SanguineModelImpl(board, red, blue);

    SanguineStrategy maxRowScore = new MaximizeRowScoreStrategy();
    Move move = maxRowScore.chooseMove(model);

    assertNull("MaximizeRowScore should return null when cannot win any row", move);
  }

  @Test
  public void testMaximizeRowScoreConsidersRowsTopToBottom() {
    Board board = new Board(3, 5);

    board.getCell(0, 4).placeCard(card1, PlayerColor.BLUE);
    board.getCell(2, 4).placeCard(card1, PlayerColor.BLUE);

    List<Card> redCards = new ArrayList<>();
    redCards.add(new BasicCard("WinRow", 1, 4, card1.getInfluence()));
    Deck redDeck = new Deck(redCards);

    List<Card> blueCards = new ArrayList<>();
    blueCards.add(card3);
    Deck blueDeck = new Deck(blueCards);

    Player red = new Player(PlayerColor.RED, redDeck, 1, false);
    Player blue = new Player(PlayerColor.BLUE, blueDeck, 1, false);

    SanguineModel model = new SanguineModelImpl(board, red, blue);

    board.getCell(0, 0).addPawn(PlayerColor.RED);
    board.getCell(2, 0).addPawn(PlayerColor.RED);

    SanguineStrategy maxRowScore = new MaximizeRowScoreStrategy();
    Move move = maxRowScore.chooseMove(model);

    assertNotNull("MaximizeRowScore should find a move", move);
    assertEquals("Should choose row 0 (top row) over row 2", 0, move.getRow());
  }

  @Test
  public void testFillFirstChecksInCorrectOrder() {

    List<Card> redCards = new ArrayList<>();
    redCards.add(card1);
    redCards.add(card2);
    Deck redDeck = new Deck(redCards);

    List<Card> blueCards = new ArrayList<>();
    blueCards.add(card3);
    Deck blueDeck = new Deck(blueCards);

    Player red = new Player(PlayerColor.RED, redDeck, 2, false);
    Player blue = new Player(PlayerColor.BLUE, blueDeck, 1, false);

    Board board = new Board(3, 3);

    SanguineModel model = new SanguineModelImpl(board, red, blue);

    CoordinateTranscriptMock mock = new CoordinateTranscriptMock(model);

    SanguineStrategy fillFirst = new FillFirstStrategy();
    Move move = fillFirst.chooseMove(mock);

    List<String> transcript = mock.getTranscript();

    assertTrue("Should check row 0, col 0 first",
        transcript.contains("isLegalMove(row=0, col=0, cardIndex=0)"));

    int firstCard0Check = -1;
    int firstCard1Check = -1;

    for (int i = 0; i < transcript.size(); i++) {
      if (transcript.get(i).contains("cardIndex=0") && firstCard0Check == -1) {
        firstCard0Check = i;
      }
      if (transcript.get(i).contains("cardIndex=1") && firstCard1Check == -1) {
        firstCard1Check = i;
      }
    }

    assertTrue("Should check card 0 before card 1",
        firstCard0Check < firstCard1Check || firstCard1Check == -1);
  }

  @Test
  public void generateTranscriptFiles() throws IOException, FileNotFoundException {
    // Setup a more interesting board configuration
    Board board = new Board(3, 5);
    Deck redDeck = DeckReader.readDeck("docs/example.deck");
    Deck blueDeck = DeckReader.readDeck("docs/example.deck");
    Player red = new Player(PlayerColor.RED, redDeck, 5, false);
    Player blue = new Player(PlayerColor.BLUE, blueDeck, 5, false);
    SanguineModel model = new SanguineModelImpl(board, red, blue);

    board.getCell(0, 0).placeCard(card3, PlayerColor.BLUE);
    board.getCell(1, 0).placeCard(card2, PlayerColor.BLUE);

    board.getCell(2, 0).addPawn(PlayerColor.RED);
    board.getCell(2, 0).addPawn(PlayerColor.RED);

    board.getCell(0, 4).placeCard(card1, PlayerColor.BLUE);
    board.getCell(1, 4).placeCard(
        new BasicCard("BigBlue", 1, 7, card1.getInfluence()),
        PlayerColor.BLUE);

    CoordinateTranscriptMock mock1 = new CoordinateTranscriptMock(model);
    SanguineStrategy fillFirst = new FillFirstStrategy();
    Move move1 = fillFirst.chooseMove(mock1);

    try (PrintWriter writer = new PrintWriter("strategy-transcript-first.txt")) {
      writer.println("=== FillFirstStrategy on 3x5 board with obstacles ===");
      writer.println("Board setup:");
      writer.println("  - Row 0: Blue card at (0,0), Blue card value 3 at (0,4)");
      writer.println("  - Row 1: Blue card at (1,0), Blue card value 7 at (1,4)");
      writer.println("  - Row 2: Red has 3 pawns at (2,0), Blue has 1 pawn at (2,4)");
      writer.println();
      writer.println("Strategy should check cells in order:");
      writer.println("  Card 0: (0,0)[blocked], (0,1), (0,2), ...");
      writer.println("  Will need to check multiple positions before finding valid move");
      writer.println();
      writer.println("=== Transcript ===");

      for (String line : mock1.getTranscript()) {
        writer.println(line);
      }

      writer.println();
      writer.println("=== Result ===");
      writer.println("Chose: " + move1);
      if (move1 != null) {
        writer.println("This was the first legal position found.");
      }
    }

    CoordinateTranscriptMock mock2 = new CoordinateTranscriptMock(model);
    SanguineStrategy maxScore = new MaximizeRowScoreStrategy();
    Move move2 = maxScore.chooseMove(mock2);

    try (PrintWriter writer = new PrintWriter("strategy-transcript-score.txt")) {
      writer.println("=== MaximizeRowScoreStrategy on 3x5 board with row competition ===");
      writer.println("Board setup:");
      writer.println("  - Row 0: Blue score = 3, Red score = 0 (Blue winning)");
      writer.println("  - Row 1: Blue score = 7, Red score = 0 (Blue winning strongly)");
      writer.println("  - Row 2: Blue score = 0, Red score = 0 (Tied)");
      writer.println();
      writer.println("Strategy should:");
      writer.println("  1. Check row 0 scores (Blue: 3, Red: 0)");
      writer.println("  2. Try to find card that makes Red score > 3");
      writer.println("  3. If no card works, move to row 1");
      writer.println("  4. Check row 1 scores (Blue: 7, Red: 0)");
      writer.println("  5. Try to find card that makes Red score > 7");
      writer.println("  6. And so on...");
      writer.println();
      writer.println("=== Transcript ===");

      for (String line : mock2.getTranscript()) {
        writer.println(line);
      }

      writer.println();
      writer.println("=== Result ===");
      writer.println("Chose: " + move2);
      if (move2 != null) {
        writer.println("This position allows Red to win row " + move2.getRow());
      } else {
        writer.println("No move found that wins any row");
      }
    }

    System.out.println("Generated strategy-transcript-first.txt");
    System.out.println("Generated strategy-transcript-score.txt");
  }
}