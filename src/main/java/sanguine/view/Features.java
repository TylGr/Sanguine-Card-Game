package sanguine.view;

import sanguine.model.PlayerColor;

/**
 * The set of controller operations available to the Sanguine view.
 */
public interface Features {

  /**
   * Handles the event where a player clicks one of their cards.
   *
   * @param cardIndex the index of the clicked card
   * @param player the player who selected the card
   */
  void handleCardClick(int cardIndex, PlayerColor player);

  /**
   * Handles a click on a board cell. The controller uses the row and column
   * information to process movement, selection, or other board interactions.
   *
   * @param row the row of the clicked cell
   * @param col the column of the clicked cell
   */
  void handleCellClick(int row, int col);

  /**
   * Handles a confirmation action from the player.
   */
  void handleConfirm();

  /**
   * Handles the player's decision to pass their turn.
   */
  void handlePass();
}
