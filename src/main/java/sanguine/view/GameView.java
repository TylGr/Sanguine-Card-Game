package sanguine.view;

/**
 * Represents the view component for the Sanguine game.
 */
public interface GameView {

  /**
   * Refreshes the view to reflect the current state of the game.
   */
  void refresh();

  /**
   * Makes the view visible to the user.
   */
  void makeVisible();

  /**
   * Provides the view with the controller features it should use to forward
   * user actions.
   *
   * @param features the controller operations the view may invoke
   */
  void addFeatures(Features features);

  /**
   * Displays an error message to the user.
   *
   * @param message the error message to display
   */
  void showError(String message);

  /**
   * Displays a game-over message once the Sanguine game has ended.
   *
   * @param message the message describing the result of the game
   */
  void showGameOver(String message);

  /**
   * Sets the window title for the game view.
   *
   * @param title the title to be shown on the view's window frame
   */
  void setTitle(String title);
}
