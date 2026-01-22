package sanguine.view;

import sanguine.model.Cell;
import sanguine.model.PlayerColor;
import sanguine.model.SanguineModel;

/**
 * Simple textual view for rendering the Sanguine game state.
 * Displays the board with row scores in the format specified by the assignment.
 */
public class TextualView {

  /**
   * Renders the game state as a textual representation.
   * Format: "redScore boardRow blueScore" for each row
   *
   * @param game the game model to render
   * @return a string representation of the current game state
   */
  public String render(SanguineModel game) {
    StringBuilder result = new StringBuilder();
    Cell[][] board = game.getBoard();
    int[] dimensions = game.getBoardDimensions();
    int rows = dimensions[0];
    int cols = dimensions[1];

    for (int row = 0; row < rows; row++) {
      int redRowScore = calculateRowScore(board, row, PlayerColor.RED);
      int blueRowScore = calculateRowScore(board, row, PlayerColor.BLUE);

      result.append(redRowScore).append(" ");

      for (int col = 0; col < cols; col++) {
        Cell cell = board[row][col];
        if (cell.hasCard()) {
          result.append(cell.getOwner() == PlayerColor.RED ? "R" : "B");
        } else if (cell.hasPawns()) {
          result.append(cell.getPawnCount());
        } else {
          result.append("_");
        }
      }

      result.append(" ").append(blueRowScore);

      if (row < rows - 1) {
        result.append("\n");
      }
    }

    return result.toString();
  }

  /**
   * Calculates the row score for a specific player.
   *
   * @param board the game board
   * @param row the row to calculate score for
   * @param player the player to calculate score for
   * @return the sum of card values for the player in that row
   */
  private int calculateRowScore(Cell[][] board, int row, PlayerColor player) {
    int score = 0;
    for (int col = 0; col < board[row].length; col++) {
      Cell cell = board[row][col];
      if (cell.hasCard() && cell.getOwner() == player) {
        score += cell.getCard().getValue();
      }
    }
    return score;
  }
}