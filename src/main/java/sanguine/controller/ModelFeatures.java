package sanguine.controller;

import sanguine.model.PlayerColor;

/**
 * A collection of callback methods.
 */
public interface ModelFeatures {

  /**
   * The active player has changed.
   *
   * @param currentPlayer representing the player whose turn it is now.
   */
  void onTurnChanged(PlayerColor currentPlayer);

  /**
   * The game has ended.
   */
  void onGameOver();
}