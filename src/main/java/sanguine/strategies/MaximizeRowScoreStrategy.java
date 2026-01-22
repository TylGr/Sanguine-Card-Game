package sanguine.strategies;

import java.util.List;
import sanguine.model.Card;
import sanguine.model.PlayerColor;
import sanguine.model.ReadonlySanguineModel;

/**
 * Maximize Row Score strategy: Choose a card and location that allows the current
 * player to win a particular row by making their row-score higher than the opponent's.
 * Visits rows from top to bottom. For each row where the current player has a lower or
 * equal row-score than their opponent, finds the first card and location that would
 * increase their row-score to be greater than the opponent's. If no such move exists
 * for a row, moves to the next row. If no move is found after checking all rows,
 * returns null (player should pass).
 */
public class MaximizeRowScoreStrategy implements SanguineStrategy {

  @Override
  public Move chooseMove(ReadonlySanguineModel model) {
    PlayerColor currentPlayer = model.getCurrentPlayer();
    PlayerColor opponent = (currentPlayer == PlayerColor.RED)
        ? PlayerColor.BLUE : PlayerColor.RED;

    List<Card> hand = model.getCurrentPlayerHand();
    int[] dims = model.getBoardDimensions();
    int rows = dims[0];
    int cols = dims[1];

    // Visit rows from top to bottom
    for (int targetRow = 0; targetRow < rows; targetRow++) {
      int currentRowScore = model.getRowScore(targetRow, currentPlayer);
      int opponentRowScore = model.getRowScore(targetRow, opponent);

      // Only consider rows where we're not already winning
      if (currentRowScore <= opponentRowScore) {
        // Try each card in hand order
        for (int cardIndex = 0; cardIndex < hand.size(); cardIndex++) {
          Card card = hand.get(cardIndex);

          // Try each column in the target row
          for (int col = 0; col < cols; col++) {
            if (model.isLegalMove(targetRow, col, cardIndex)) {
              int newRowScore = currentRowScore + card.getValue();
              if (newRowScore > opponentRowScore) {
                return new Move(cardIndex, targetRow, col);
              }
            }
          }
        }
      }
    }

    return null;
  }
}