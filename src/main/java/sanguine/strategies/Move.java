package sanguine.strategies;

import java.util.Objects;

/**
 * Represents a move in Sanguine: a card from the hand and a board location.
 */
public class Move {
  private final int cardIndex;
  private final int row;
  private final int col;

  /**
   * Creates a new move.
   *
   * @param cardIndex the index of the card in the player's hand
   * @param row       the target row on the board
   * @param col       the target column on the board
   */
  public Move(int cardIndex, int row, int col) {
    this.cardIndex = cardIndex;
    this.row = row;
    this.col = col;
  }

  /**
   * Gets the card index for this move.
   *
   * @return the index of the card in the player's hand
   */
  public int getCardIndex() {
    return cardIndex;
  }

  /**
   * Gets the row coordinate for this move.
   *
   * @return the target row
   */
  public int getRow() {
    return row;
  }

  /**
   * Gets the column coordinate for this move.
   *
   * @return the target column
   */
  public int getCol() {
    return col;
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    Move move = (Move) o;
    return cardIndex == move.cardIndex && row == move.row && col == move.col;
  }

  @Override
  public int hashCode() {
    return Objects.hash(cardIndex, row, col);
  }

  @Override
  public String toString() {
    return "Move{cardIndex=" + cardIndex + ", row=" + row + ", col=" + col + "}";
  }
}