package sanguine.model;

/**
 * Represents a single cell on the Sanguine game board. Each cell can contain
 * either pawns (1-3) owned by a player, a card owned by a player, or be empty.
 * Cells with cards cannot have pawns.
 */
public class Cell {
  private int pawnCount;
  private PlayerColor owner;
  private Card card;

  /**
   * Creates a new empty cell with no pawns, no card, and no owner.
   */
  public Cell() {
    this.pawnCount = 0;
    this.owner = null;
    this.card = null;
  }

  /**
   * Checks if this cell contains a card.
   *
   * @return true if this cell has a card, false otherwise
   */
  public boolean hasCard() {
    return card != null;
  }

  /**
   * Checks if this cell contains any pawns.
   *
   * @return true if this cell has at least one pawn, false otherwise
   */
  public boolean hasPawns() {
    return pawnCount > 0;
  }

  /**
   * Places a card in this cell, removing any existing pawns and setting
   * the owner to the specified color.
   *
   * @param c the card to place, must not be null
   * @param color the player color that owns this card, must not be null
   * @throws IllegalArgumentException if card or color is null
   */
  public void placeCard(BasicCard c, PlayerColor color) {
    if (c == null) {
      throw new IllegalArgumentException("card cannot be null");
    }
    if (color == null) {
      throw new IllegalArgumentException("color cannot be null");
    }

    this.card = c;
    this.owner = color;
    this.pawnCount = 0; // Cards replace pawns
  }

  /**
   * Adds a pawn of the specified color to this cell according to influence rules:
   * - If cell has a card, no effect (cards block influence).
   * - If cell is empty, add 1 pawn of the given color
   * - If cell has pawns of the same color, add 1 pawn (max 3 total)
   * - If cell has pawns of different color, flip the color but keep pawn count
   *
   * @param color the color of the pawn to add, must not be null
   * @throws IllegalArgumentException if color is null
   */
  public void addPawn(PlayerColor color) {
    if (color == null) {
      throw new IllegalArgumentException("color cannot be null");
    }

    if (card != null) {
      return;
    }

    if (owner == null) {
      owner = color;
      pawnCount = 1;
    } else if (owner == color) {
      if (pawnCount < 3) {
        pawnCount++;
      }
    } else {
      owner = color;
    }
  }


  /**
   * Gets the owner of this cell.
   *
   * @return the player color that owns this cell, or null if empty
   */
  public PlayerColor getOwner() {
    return owner;
  }

  /**
   * Gets the number of pawns in this cell.
   *
   * @return the pawn count (0-3), or 0 if cell contains a card
   */
  public int getPawnCount() {
    return pawnCount;
  }

  /**
   * Gets the card in this cell.
   *
   * @return the card in this cell, or null if no card
   */
  public Card getCard() {
    return card;
  }

  /**
   * Returns a string representation of this cell for textual display.
   * Format:
   *
   * @return a string representation of this cell's contents
   */
  public String toString() {
    if (card != null) {
      return "C(" + owner.toString().charAt(0) + ")";
    }
    if (pawnCount > 0) {
      return owner.toString().charAt(0) + "(" + pawnCount + ")";
    }
    return ".";
  }
}