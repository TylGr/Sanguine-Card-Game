package sanguine.strategies;

import java.util.List;
import sanguine.model.Card;
import sanguine.model.ReadonlySanguineModel;

/**
 * Fill First strategy: Choose the first card and location that can be played.
 * This strategy iterates through cards in hand order (0 to n-1), and for each card,
 * iterates through board positions from top-left to bottom-right (row by row, then
 * column by column within each row). Returns the first valid move found.
 */
public class FillFirstStrategy implements SanguineStrategy {

  @Override
  public Move chooseMove(ReadonlySanguineModel model) {
    List<Card> hand = model.getCurrentPlayerHand();
    int[] dims = model.getBoardDimensions();
    int rows = dims[0];
    int cols = dims[1];

    for (int cardIndex = 0; cardIndex < hand.size(); cardIndex++) {
      for (int row = 0; row < rows; row++) {
        for (int col = 0; col < cols; col++) {
          if (model.isLegalMove(row, col, cardIndex)) {
            return new Move(cardIndex, row, col);
          }
        }
      }
    }

    return null;
  }
}