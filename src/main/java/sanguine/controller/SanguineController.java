package sanguine.controller;

import sanguine.model.PlayerColor;
import sanguine.model.SanguineModel;
import sanguine.view.Features;
import sanguine.view.GameView;

/**
 * Controller for a Sanguine game player. Coordinates between the model,
 * view, and player on behalf of one player. Handles user input from the view,
 * validates moves, and updates the view when the game state changes.
 */
public class SanguineController implements Features, ModelFeatures {
  private final SanguineModel model;
  private final GameView view;
  private final PlayerColor myColor;
  private final boolean isMachinePlayer;

  private int selectedCardIndex = -1;
  private int selectedRow = -1;
  private int selectedCol = -1;
  private boolean isMyTurn = false;

  /**
   * Creates a new controller for a specific player.
   *
   * @param model the game model
   * @param view the view for this player
   * @param playerColor the color of the player this controller manages
   * @param isMachinePlayer true if this is a machine player, false if human
   * @throws IllegalArgumentException if any parameter is null
   */
  public SanguineController(SanguineModel model, GameView view,
                            PlayerColor playerColor, boolean isMachinePlayer) {
    if (model == null) {
      throw new IllegalArgumentException("model cannot be null");
    }
    if (view == null) {
      throw new IllegalArgumentException("view cannot be null");
    }
    if (playerColor == null) {
      throw new IllegalArgumentException("playerColor cannot be null");
    }

    this.model = model;
    this.view = view;
    this.myColor = playerColor;
    this.isMachinePlayer = isMachinePlayer;

    model.addModelListener(this);
    view.addFeatures(this);
  }


  @Override
  public void handleCardClick(int cardIndex, PlayerColor player) {
    if (player != myColor) {
      return;
    }

    if (!isMachinePlayer && !isMyTurn) {
      return;
    }

    if (selectedCardIndex == cardIndex) {
      selectedCardIndex = -1;
    } else {
      selectedCardIndex = cardIndex;
    }

    view.refresh();
  }

  @Override
  public void handleCellClick(int row, int col) {
    if (!isMachinePlayer && !isMyTurn) {
      return;
    }

    if (selectedRow == row && selectedCol == col) {
      selectedRow = -1;
      selectedCol = -1;
    } else {
      selectedRow = row;
      selectedCol = col;
    }

    view.refresh();
  }

  @Override
  public void handleConfirm() {
    if (!isMachinePlayer && !isMyTurn) {
      return;
    }

    if (model.isGameOver()) {
      return;
    }

    if (selectedCardIndex == -1) {
      view.showError("Please select a card from your hand first.");
      return;
    }

    if (selectedRow == -1 || selectedCol == -1) {
      view.showError("Please select a cell on the board first.");
      return;
    }

    if (!model.isLegalMove(selectedRow, selectedCol, selectedCardIndex)) {
      view.showError("Invalid move. You must select a cell with enough of your pawns to "
          + "play this card.");
      return;
    }

    boolean success = model.playCard(selectedRow, selectedCol, selectedCardIndex);

    if (success) {
      clearSelections();
      view.refresh();
    } else {
      view.showError("Move failed. Please try again.");
    }
  }

  @Override
  public void handlePass() {

    if (!isMachinePlayer && !isMyTurn) {
      return;
    }

    if (model.isGameOver()) {
      return;
    }

    clearSelections();

    model.pass();

    view.refresh();

  }


  @Override
  public void onTurnChanged(PlayerColor currentPlayer) {
    isMyTurn = (currentPlayer == myColor);
    clearSelections();

    if (isMyTurn) {
      view.setTitle("Sanguine - " + myColor + " Player (YOUR TURN)");
    } else {
      view.setTitle("Sanguine - " + myColor + " Player (Waiting...)");
    }

    view.refresh();
  }

  @Override
  public void onGameOver() {

    isMyTurn = false;

    clearSelections();

    PlayerColor winner = model.getWinner();

    if (winner == null) {
      System.out.println("Showing tie message");
      view.showGameOver("Game Over! It's a tie!\n"
          + "RED score: " + model.getPlayerScore(PlayerColor.RED) + "\n"
          + "BLUE score: " + model.getPlayerScore(PlayerColor.BLUE));
    } else {
      int winningScore = model.getPlayerScore(winner);
      System.out.println("Showing winner message for " + winner);
      view.showGameOver("Game Over! " + winner + " wins!\n"
          + "Winning score: " + winningScore + "\n"
          + "RED score: " + model.getPlayerScore(PlayerColor.RED) + "\n"
          + "BLUE score: " + model.getPlayerScore(PlayerColor.BLUE));
    }

    view.refresh();
  }

  /**
   * Clears all current selections.
   */
  private void clearSelections() {
    selectedCardIndex = -1;
    selectedRow = -1;
    selectedCol = -1;
  }
}