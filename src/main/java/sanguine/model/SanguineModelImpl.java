package sanguine.model;


import java.util.ArrayList;
import java.util.List;
import sanguine.controller.ModelFeatures;

/**
 * Implementation of the Sanguine game model. This class manages the complete
 * game state including the board, players, turn management, and game rules.
 */
public class SanguineModelImpl implements SanguineModel {
  private final Board board;
  private final Player red;
  private final Player blue;
  private Player current;
  private boolean lastPlayerPassed;
  private final List<ModelFeatures> listeners;
  private boolean gameStarted;
  private boolean gameOver;

  // INVARIANT: board, red, blue, and current are not null; current is either red or blue;
  // lastPlayerPassed tracks if the previous turn was a pass (for consecutive pass detection)

  /**
   * Creates a new Sanguine game with the specified board and players.
   * The red player always goes first.
   *
   * @param board the game board, must not be null
   * @param red the red player, must not be null
   * @param blue the blue player, must not be null
   * @throws IllegalArgumentException if any parameter is null
   */
  public SanguineModelImpl(Board board, Player red, Player blue) {
    if (board == null) {
      throw new IllegalArgumentException("board cannot be null");
    }
    if (red == null) {
      throw new IllegalArgumentException("red player cannot be null");
    }
    if (blue == null) {
      throw new IllegalArgumentException("blue player cannot be null");
    }
    if (red.getColor() != PlayerColor.RED) {
      throw new IllegalArgumentException("red player must have RED color");
    }
    if (blue.getColor() != PlayerColor.BLUE) {
      throw new IllegalArgumentException("blue player must have BLUE color");
    }

    this.board = board;
    this.red = red;
    this.blue = blue;
    this.current = red;
    this.lastPlayerPassed = false;
    this.listeners = new ArrayList<>();
    this.gameStarted = false;
    this.gameOver = false;
  }

  @Override
  public void addModelListener(ModelFeatures listener) {
    if (listener == null) {
      throw new IllegalArgumentException("listener cannot be null");
    }
    listeners.add(listener);
  }

  @Override
  public void startGame() {
    if (gameStarted) {
      throw new IllegalStateException("game has already started");
    }
    gameStarted = true;
    notifyTurnChanged();
  }

  /**
   * Notifies all registered listeners that the turn has changed.
   */
  private void notifyTurnChanged() {
    for (ModelFeatures listener : listeners) {
      listener.onTurnChanged(current.getColor());
    }
  }

  /**
   * Notifies all registered listeners that the game has ended.
   */
  private void notifyGameOver() {
    for (ModelFeatures listener : listeners) {
      listener.onGameOver();
    }
  }

  @Override
  public boolean playCard(int row, int col, int cardIndex) {

    if (isGameOver()) {
      return false;
    }

    if (!board.inBounds(row, col)) {
      return false;
    }


    List<Card> hand = current.getHand();
    if (cardIndex < 0 || cardIndex >= hand.size()) {
      return false;
    }

    Cell targetCell = board.getCell(row, col);
    Card cardToPlay = hand.get(cardIndex);

    if (!canPlaceCard(targetCell, cardToPlay)) {
      return false;
    }

    Card playedCard = current.playCard(cardIndex);
    targetCell.placeCard((BasicCard) playedCard, current.getColor());

    applyInfluence(row, col, playedCard);

    switchTurns();
    lastPlayerPassed = false;

    // Notify listeners after the turn switches
    if (gameStarted) {
      notifyTurnChanged();
    }

    return true;
  }

  @Override
  public void pass() {
    if (gameOver) {
      return;
    }

    if (lastPlayerPassed) {
      gameOver = true;
      if (gameStarted) {
        notifyGameOver();
      }
      return;
    }

    lastPlayerPassed = true;

    switchTurns();

    if (gameStarted) {
      notifyTurnChanged();
    }
  }


  @Override
  public boolean isGameOver() {
    return gameOver;
  }

  @Override
  public Cell[][] getBoard() {
    return board.getCells();
  }

  @Override
  public String getScoreSummary() {
    StringBuilder summary = new StringBuilder();

    for (int row = 0; row < board.getRows(); row++) {
      int redScore = getRowScore(row, PlayerColor.RED);
      int blueScore = getRowScore(row, PlayerColor.BLUE);

      summary.append(redScore).append(" ");
      for (int col = 0; col < board.getCols(); col++) {
        Cell cell = board.getCell(row, col);
        if (cell.hasCard()) {
          if (cell.getOwner() == PlayerColor.RED) {
            summary.append("R");
          } else {
            summary.append("B");
          }
        } else if (cell.hasPawns()) {
          summary.append(cell.getPawnCount());
        } else {
          summary.append("_");
        }
      }
      summary.append(" ").append(blueScore);
      if (row < board.getRows() - 1) {
        summary.append("\n");
      }
    }

    return summary.toString();
  }

  @Override
  public PlayerColor getCurrentPlayer() {
    return current.getColor();
  }

  @Override
  public List<Card> getCurrentPlayerHand() {
    return current.getHand();
  }

  @Override
  public int getCurrentPlayerDeckSize() {
    return current.getRemainingDeckSize();
  }

  @Override
  public int getPlayerScore(PlayerColor player) {
    int totalScore = 0;

    for (int row = 0; row < board.getRows(); row++) {
      int redRowScore = getRowScore(row, PlayerColor.RED);
      int blueRowScore = getRowScore(row, PlayerColor.BLUE);

      if (player == PlayerColor.RED && redRowScore > blueRowScore) {
        totalScore += redRowScore;
      } else if (player == PlayerColor.BLUE && blueRowScore > redRowScore) {
        totalScore += blueRowScore;
      }
    }
    return totalScore;
  }

  @Override
  public PlayerColor getWinner() {
    if (!isGameOver()) {
      throw new IllegalStateException("game is not yet over");
    }

    int redScore = getPlayerScore(PlayerColor.RED);
    int blueScore = getPlayerScore(PlayerColor.BLUE);

    if (redScore > blueScore) {
      return PlayerColor.RED;
    } else if (blueScore > redScore) {
      return PlayerColor.BLUE;
    } else {
      return null;
    }
  }

  @Override
  public int[] getBoardDimensions() {
    return new int[]{board.getRows(), board.getCols()};
  }

  @Override
  public boolean hasValidMoves() {
    List<Card> hand = current.getHand();
    for (int cardIndex = 0; cardIndex < hand.size(); cardIndex++) {
      Card card = hand.get(cardIndex);
      for (int row = 0; row < board.getRows(); row++) {
        for (int col = 0; col < board.getCols(); col++) {
          Cell cell = board.getCell(row, col);
          if (canPlaceCard(cell, card)) {
            return true;
          }
        }
      }
    }

    return false;
  }

  @Override
  public int getRowScore(int row, PlayerColor player) {
    int score = 0;
    for (int col = 0; col < board.getCols(); col++) {
      Cell cell = board.getCell(row, col);
      if (cell.hasCard() && cell.getOwner() == player) {
        score += cell.getCard().getValue();
      }
    }
    return score;
  }

  @Override
  public boolean isLegalMove(int row, int col, int cardIndex) {
    if (!board.inBounds(row, col)) {
      return false;
    }

    List<Card> hand = current.getHand();
    if (cardIndex < 0 || cardIndex >= hand.size()) {
      return false;
    }

    Cell targetCell = board.getCell(row, col);
    Card card = hand.get(cardIndex);

    return canPlaceCard(targetCell, card);
  }


  /**
   * Checks if a card can be legally placed on the specified cell.
   *
   * @param cell the target cell
   * @param card the card to place
   * @return true if the placement is legal
   */
  private boolean canPlaceCard(Cell cell, Card card) {
    return cell.hasPawns()
        && cell.getOwner() == current.getColor()
        && cell.getPawnCount() >= card.getCost();
  }

  /**
   * Switches the current player to the other player and draws a card
   * for the new current player if available.
   */
  private void switchTurns() {
    if (current == red) {
      current = blue;
    } else {
      current = red;
    }
    current.draw();
  }

  /**
   * Applies the influence effect of a played card to the board.
   *
   * @param cardRow the row where the card was placed
   * @param cardCol the column where the card was placed
   * @param card the card that was played
   */
  private void applyInfluence(int cardRow, int cardCol, Card card) {
    char[][] influence = card.getInfluence();

    if (current.getColor() == PlayerColor.BLUE) {
      influence = mirrorInfluence(influence);
    }

    for (int dr = -2; dr <= 2; dr++) {
      for (int dc = -2; dc <= 2; dc++) {
        int influenceRow = dr + 2;
        int influenceCol = dc + 2;

        if (influence[influenceRow][influenceCol] == 'I') {
          int targetRow = cardRow + dr;
          int targetCol = cardCol + dc;

          if (board.inBounds(targetRow, targetCol)) {
            Cell targetCell = board.getCell(targetRow, targetCol);
            targetCell.addPawn(current.getColor());
          }
        }
      }
    }
  }

  /**
   * Mirrors an influence grid horizontally for blue player cards.
   *
   * @param original the original influence grid
   * @return a horizontally mirrored copy of the influence grid
   */
  private char[][] mirrorInfluence(char[][] original) {
    char[][] mirrored = new char[5][5];
    for (int row = 0; row < 5; row++) {
      for (int col = 0; col < 5; col++) {
        mirrored[row][col] = original[row][4 - col];
      }
    }
    return mirrored;
  }
}