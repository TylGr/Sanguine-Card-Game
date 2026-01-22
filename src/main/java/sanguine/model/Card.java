package sanguine.model;

/**
 * Represents a card in the model, made this interface in case we would
 * want to make different types of cards with other implementations later.
 */
public interface Card {

  /**
   * Gets the name of this card.
   *
   * @return the name of this card
   */
  String getName();

  /**
   * Gets the cost to play this card.
   *
   * @return the cost in pawns (1-3)
   */
  int getCost();

  /**
   * Gets the value score of this card.
   *
   * @return the positive value score used for row scoring
   */
  int getValue();

  /**
   * Gets a copy of the influence grid.
   *
   * @return a 5x5 char array representing the influence pattern
   */
  char[][] getInfluence();
}
