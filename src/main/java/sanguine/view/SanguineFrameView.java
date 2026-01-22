package sanguine.view;

import java.awt.BorderLayout;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import javax.swing.JFrame;
import sanguine.model.PlayerColor;
import sanguine.model.ReadonlySanguineModel;

/**
 * A JFrame-based view for the Sanguine game.
 */
public class SanguineFrameView extends JFrame implements GameView {
  private final BoardPanel boardPanel;
  private final HandPanel handPanel;
  private Features features;

  /**
   * Constructs a new Sanguine game.
   *
   * @param model the read-only Sanguine model.
   */
  public SanguineFrameView(ReadonlySanguineModel model) {

    // Basic frame setup
    setTitle("Sanguine Game");
    setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    setLayout(new BorderLayout());

    // Create and add panels
    boardPanel = new BoardPanel(model);
    handPanel = new HandPanel(model);

    add(boardPanel, BorderLayout.CENTER);
    add(handPanel, BorderLayout.SOUTH);

    // Add key listener to the frame
    addKeyListener(new KeyAdapter() {
      @Override
      public void keyPressed(KeyEvent e) {
        handleKeyPress(e);
      }
    });

    setFocusable(true);
    requestFocusInWindow();

    pack();
    setSize(1200, 900);
  }

  /**
   * Constructs a new Sanguine frame view.
   *
   * @param model the read-only Sanguine model
   * @param playerColor the player associated with this view
   */
  public SanguineFrameView(ReadonlySanguineModel model, PlayerColor playerColor) {
    // Basic frame setup
    setTitle("Sanguine Game - " + playerColor + " Player");
    setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    setLayout(new BorderLayout());

    // Create and add panels, passing playerColor to HandPanel
    boardPanel = new BoardPanel(model);
    handPanel = new HandPanel(model, playerColor);

    add(boardPanel, BorderLayout.CENTER);
    add(handPanel, BorderLayout.SOUTH);

    // Add key listener to the frame
    addKeyListener(new KeyAdapter() {
      @Override
      public void keyPressed(KeyEvent e) {
        handleKeyPress(e);
      }
    });

    setFocusable(true);
    requestFocusInWindow();

    pack();
    setSize(1200, 900);
  }

  /**
   * Handles keyboard input from the user.
   * ENTER = confirm move
   * P = pass turn
   */
  private void handleKeyPress(KeyEvent e) {
    if (features == null) {
      return;
    }

    if (e.getKeyCode() == KeyEvent.VK_ENTER) {
      features.handleConfirm();
    } else if (e.getKeyCode() == KeyEvent.VK_P) {
      features.handlePass();
    }
  }

  @Override
  public void addFeatures(Features features) {
    this.features = features;
    boardPanel.setFeatures(features);
    handPanel.setFeatures(features);
  }

  @Override
  public void refresh() {
    boardPanel.repaint();
    handPanel.repaint();
  }

  @Override
  public void makeVisible() {
    setVisible(true);
    requestFocusInWindow();
  }

  @Override
  public void showError(String message) {
    javax.swing.JOptionPane.showMessageDialog(
        this,
        message,
        "Error",
        javax.swing.JOptionPane.ERROR_MESSAGE
    );
  }

  @Override
  public void showGameOver(String message) {
    javax.swing.JOptionPane.showMessageDialog(
        this,
        message,
        "Game Over",
        javax.swing.JOptionPane.INFORMATION_MESSAGE
    );
  }

  @Override
  public void setTitle(String title) {
    super.setTitle(title);
  }
}