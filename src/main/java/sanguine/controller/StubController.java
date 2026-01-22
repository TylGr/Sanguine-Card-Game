package sanguine.controller;

import sanguine.model.PlayerColor;
import sanguine.view.Features;

/**
 * A stub controller for the Sanguine game.
 */
public class StubController implements Features {
  @Override
  public void handleCardClick(int cardIndex, PlayerColor player) {
    System.out.println("Card clicked: index " + cardIndex
        + ", player " + player);
  }

  @Override
  public void handleCellClick(int row, int col) {
    System.out.println("Cell clicked: (" + row + ", " + col + ")");
  }

  @Override
  public void handleConfirm() {
    System.out.println("Confirm pressed");
  }

  @Override
  public void handlePass() {
    System.out.println("Pass pressed");
  }
}