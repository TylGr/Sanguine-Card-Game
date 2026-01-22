package sanguine.strategies;

import sanguine.model.ReadonlySanguineModel;

/**
 * Represents a strategy for choosing moves in the Sanguine game.
 * A strategy examines the current game state and decides which card
 * to play and where to place it.
 */
public interface SanguineStrategy {

  /**
   * Chooses a move for the current player based on this strategy.
   * Returns a Move object containing the card index and board position,
   * or null if no valid move exists (indicating the player should pass).
   *
   * @param model the current game state (read-only)
   * @return a Move representing the chosen card and location, or null if no move exists
   */
  Move chooseMove(ReadonlySanguineModel model);
}