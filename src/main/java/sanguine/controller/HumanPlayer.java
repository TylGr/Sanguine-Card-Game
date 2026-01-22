package sanguine.controller;

import sanguine.model.PlayerColor;
import sanguine.view.Features;

/**
 * Represents a human player in Sanguine. Human players interact with the game
 * through the view, so this class does not need to take any actions itself.
 * All player actions are handled by the controller responding to view events.
 */
public class HumanPlayer implements Features {
  private final PlayerColor color;

  /**
   * Creates a new human player with the specified color.
   *
   * @param color the player's color
   * @throws IllegalArgumentException if color is null
   */
  public HumanPlayer(PlayerColor color) {
    if (color == null) {
      throw new IllegalArgumentException("color cannot be null");
    }
    this.color = color;
  }

  /**
   * Gets this player's color.
   *
   * @return the player's color
   */
  public PlayerColor getColor() {
    return color;
  }

  // Human players don't need to implement these methods because
  // the view handles all the input directly

  @Override
  public void handleCardClick(int cardIndex, PlayerColor player) {
    // Human input is handled by the view, not the player
  }

  @Override
  public void handleCellClick(int row, int col) {
    // Human input is handled by the view, not the player
  }

  @Override
  public void handleConfirm() {
    // Human input is handled by the view, not the player
  }

  @Override
  public void handlePass() {
    // Human input is handled by the view, not the player
  }
}