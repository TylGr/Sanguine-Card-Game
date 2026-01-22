package sanguine.model;

import java.util.List;

/**
 * To represent a sanguine model.
 */
public interface ReadonlySanguineModel {

  /**
   * Checks if the game has ended. The game ends when both players
   * pass their turns consecutively.
   *
   * @return true if the game is over, false if play can continue
   */
  boolean isGameOver();

  /**
   * Gets a copy of the current board state as a 2D array of cells.
   *
   * @return a 2D array representing the current state of all board cells
   */
  Cell[][] getBoard();

  /**
   * Generates a textual summary of the scoring for each row, showing
   * each player's row-score (sum of card values) and indicating which
   * player wins each row.
   *
   * @return a formatted string describing the current row scores
   */
  String getScoreSummary();

  /**
   * Gets the color of the player whose turn it currently is.
   *
   * @return the current player's color
   */
  PlayerColor getCurrentPlayer();

  /**
   * Gets the current player's hand of cards.
   *
   * @return a copy of the current player's hand
   */
  List<Card> getCurrentPlayerHand();

  /**
   * Gets the number of cards remaining in the current player's deck.
   *
   * @return the number of undrawn cards for the current player
   */
  int getCurrentPlayerDeckSize();

  /**
   * Calculates the total score for the specified player based on row wins.
   * For each row, the player with the higher row-score gets points equal
   * to their row-score. Tied rows award no points to either player.
   *
   * @param player the player color to calculate score for
   * @return the total score for the specified player
   */
  int getPlayerScore(PlayerColor player);

  /**
   * Determines the winner of the game based on total scores.
   * The player with the higher total score wins. If scores are tied,
   * the game is a draw.
   *
   * @return the winning player's color, or null if the game is a tie
   * @throws IllegalStateException if the game is not yet over
   */
  PlayerColor getWinner();

  /**
   * Gets the dimensions of the game board.
   *
   * @return an array where [0] is rows and [1] is columns
   */
  int[] getBoardDimensions();

  /**
   * Calculates the score for a specific row and player.
   *
   * @param row the row to score
   * @param player the player to calculate score for
   * @return the sum of card values for the player in that row
   */
  int getRowScore(int row, PlayerColor player);

  /**
   * Checks if it would be legal for the current player to play the specified
   * card at the given board coordinates.
   *
   * @param row the board row (0-indexed)
   * @param col the board column (0-indexed)
   * @param cardIndex the index of the card in the current player's hand (0-indexed)
   * @return true if the move would be legal, false otherwise
   */
  boolean isLegalMove(int row, int col, int cardIndex);

  /**
   * Checks if the current player has any valid moves available.
   * A valid move exists if the player has at least one card that
   * can be legally placed on at least one cell they own.
   *
   * @return true if the current player can make at least one legal move
   */
  boolean hasValidMoves();
}
