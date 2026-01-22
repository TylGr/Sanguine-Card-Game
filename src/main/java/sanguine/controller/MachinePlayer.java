package sanguine.controller;

import java.util.ArrayList;
import java.util.List;
import sanguine.model.PlayerColor;
import sanguine.model.ReadonlySanguineModel;
import sanguine.strategies.Move;
import sanguine.strategies.SanguineStrategy;
import sanguine.view.Features;

/**
 * Represents a machine (AI) player in Sanguine. Machine players use a strategy
 * to compute their moves and then publish player action events to notify their
 * controller of their chosen move.
 */
public class MachinePlayer implements Features, ModelFeatures {
  private final PlayerColor color;
  private final SanguineStrategy strategy;
  private final List<Features> listeners;
  private ReadonlySanguineModel model;

  /**
   * Creates a new machine player with the specified color and strategy.
   *
   * @param color the player's color
   * @param strategy the strategy to use for choosing moves
   * @throws IllegalArgumentException if color or strategy is null
   */
  public MachinePlayer(PlayerColor color, SanguineStrategy strategy) {
    if (color == null) {
      throw new IllegalArgumentException("color cannot be null");
    }
    if (strategy == null) {
      throw new IllegalArgumentException("strategy cannot be null");
    }
    this.color = color;
    this.strategy = strategy;
    this.listeners = new ArrayList<>();
  }

  /**
   * Gets this player's color.
   *
   * @return the player's color
   */
  public PlayerColor getColor() {
    return color;
  }

  /**
   * Sets the model for this machine player to use when computing moves.
   *
   * @param model the game model
   * @throws IllegalArgumentException if model is null
   */
  public void setModel(ReadonlySanguineModel model) {
    if (model == null) {
      throw new IllegalArgumentException("model cannot be null");
    }
    this.model = model;
  }

  /**
   * Adds a listener to be notified of this player's actions.
   *
   * @param listener the listener to add
   * @throws IllegalArgumentException if listener is null
   */
  public void addFeaturesListener(Features listener) {
    if (listener == null) {
      throw new IllegalArgumentException("listener cannot be null");
    }
    listeners.add(listener);
  }


  @Override
  public void onTurnChanged(PlayerColor currentPlayer) {
    if (currentPlayer == color && model != null) {
      computeAndExecuteMove();
    }
  }


  @Override
  public void onGameOver() {
    // Machine player doesn't need to do anything when game ends
  }



  @Override
  public void handleCardClick(int cardIndex, PlayerColor player) {
    // Not used by machine players
  }

  @Override
  public void handleCellClick(int row, int col) {
    // Not used by machine players
  }

  @Override
  public void handleConfirm() {
    // Not used by machine players
  }

  @Override
  public void handlePass() {
    // Not used by machine players
  }

  /**
   * Computes a move using the strategy and notifies listeners to execute it.
   */
  private void computeAndExecuteMove() {
    boolean hasValidMoves = model.hasValidMoves();

    if (!hasValidMoves) {
      notifyPass();
      return;
    }

    Move move = strategy.chooseMove(model);

    if (move == null) {
      notifyPass();
    } else {
      notifyCardClick(move.getCardIndex());
      notifyCellClick(move.getRow(), move.getCol());
      notifyConfirm();
    }
  }

  /**
   * Notifies all listeners of a card click.
   */
  private void notifyCardClick(int cardIndex) {
    for (Features listener : listeners) {
      listener.handleCardClick(cardIndex, color);
    }
  }

  /**
   * Notifies all listeners of a cell click.
   */
  private void notifyCellClick(int row, int col) {
    for (Features listener : listeners) {
      listener.handleCellClick(row, col);
    }
  }

  /**
   * Notifies all listeners of a confirm action.
   */
  private void notifyConfirm() {
    for (Features listener : listeners) {
      listener.handleConfirm();
    }
  }

  /**
   * Notifies all listeners of a pass action.
   */
  private void notifyPass() {
    for (Features listener : listeners) {
      listener.handlePass();
    }
  }
}