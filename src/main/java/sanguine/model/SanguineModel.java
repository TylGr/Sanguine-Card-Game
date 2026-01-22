package sanguine.model;

import sanguine.controller.ModelFeatures;

/**
 * This represents the core game logic and state management for sanguine The model handles
 * player turns, card placement with influence effects, scoring, and game termination.
 * The game proceeds in turns where players can either play a card or pass. The game ends
 * when both players pass consecutively, and the winner is determined by row scoring.
 */
public interface SanguineModel extends ReadonlySanguineModel {
  /**
   * Attempts to place a card from the current player's hand at the specified
   * board coordinates. The placement is only successful if:
   * - The coordinates are valid
   * - The cell contains pawns owned by the current player
   * - The cell has enough pawns to cover the card's cost
   * - The card index is valid
   * If placement is successful, the card's influence is applied to the board
   * and the turn advances to the other player.
   *
   * @param row the board row (0-indexed)
   * @param col the board column (0-indexed)
   * @param cardIndex the index of the card in the current player's hand (0-indexed)
   * @return true if the card was successfully placed, false otherwise
   */
  boolean playCard(int row, int col, int cardIndex);

  /**
   * The current player passes their turn without playing a card.
   * The turn advances to the other player.
   */
  void pass();

  /**
   * Checks if the current player has any valid moves available.
   * A valid move exists if the player has at least one card that
   * can be legally placed on at least one cell they own.
   *
   * @return true if the current player can make at least one legal move
   */
  boolean hasValidMoves();

  /**
   * Registers a listener that will receive notifications about changes in the
   * Sanguine game model.
   *
   * @param listener the model listener to add
   */
  void addModelListener(ModelFeatures listener);

  /**
   * Begins the Sanguine game. This method initializes any required state and
   * triggers the model and controller workflow that drives gameplay.
   */
  void startGame();
}