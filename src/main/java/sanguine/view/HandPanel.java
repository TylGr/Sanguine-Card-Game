package sanguine.view;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;
import javax.swing.JPanel;
import sanguine.model.Card;
import sanguine.model.PlayerColor;
import sanguine.model.ReadonlySanguineModel;

/**
 *  A panel responsible for displaying a player's hand in the Sanguine game.
 */
public class HandPanel extends JPanel {
  private final ReadonlySanguineModel model;
  private final PlayerColor myColor;  // Add this field
  private Features features;
  private final double spacingRatio = 0.125;

  private int selectedCardIndex = -1;

  /**
   * Creates a hand panel for a specific player.
   *
   * @param model the game model
   * @param playerColor the color of the player whose hand to display
   */
  public HandPanel(ReadonlySanguineModel model, PlayerColor playerColor) {
    this.model = model;
    this.myColor = playerColor;
    setPreferredSize(new Dimension(800, 200));

    addMouseListener(new MouseAdapter() {
      @Override
      public void mousePressed(MouseEvent e) {
        handleClick(e.getX(), e.getY());
      }
    });
  }

  /**
   * Constructs a Hand panel.
   *
   * @param model used to render the player's hand.
   */
  public HandPanel(ReadonlySanguineModel model) {
    this.model = model;
    setPreferredSize(new Dimension(800, 200));

    addMouseListener(new MouseAdapter() {
      @Override
      public void mousePressed(MouseEvent e) {
        handleClick(e.getX(), e.getY());
      }
    });
    this.myColor = null;
  }

  public void setFeatures(Features features) {
    this.features = features;
  }

  /**
   * Checks if it's currently this player's turn.
   *
   * @return true if it's this player's turn
   */
  private boolean isMyTurn() {
    return model.getCurrentPlayer() == myColor;
  }

  private int calculateCardWidth() {
    if (!isMyTurn()) {
      return 80;
    }

    List<Card> hand = model.getCurrentPlayerHand();
    if (hand.isEmpty()) {
      return 80;
    }

    int panelWidth = getWidth();
    int numCards = hand.size();

    // Available width divided by (number of cards + spacing between them)
    int cardWidth = (int) (panelWidth / (numCards + (numCards - 1) * spacingRatio));

    cardWidth = Math.max(50, Math.min(cardWidth, 120));

    return cardWidth;
  }

  private int calculateCardHeight(int cardWidth) {
    double cardAspectRatio = 1.5;
    return (int) (cardWidth * cardAspectRatio);
  }

  private int calculateSpacing(int cardWidth) {
    return (int) (cardWidth * spacingRatio);
  }

  private void handleClick(int mouseX, int mouseY) {
    if (!isMyTurn()) {
      return;
    }

    List<Card> hand = model.getCurrentPlayerHand();
    if (hand.isEmpty()) {
      return;
    }

    int cardWidth = calculateCardWidth();
    int spacing = calculateSpacing(cardWidth);

    int totalCardsWidth = hand.size() * cardWidth + (hand.size() - 1) * spacing;
    int startX = (getWidth() - totalCardsWidth) / 2;

    int relativeX = mouseX - startX;

    int cardIndex = relativeX / (cardWidth + spacing);

    if (cardIndex >= 0 && cardIndex < hand.size() && relativeX >= 0) {
      if (selectedCardIndex == cardIndex) {
        selectedCardIndex = -1;
      } else {
        selectedCardIndex = cardIndex;
      }

      if (features != null && selectedCardIndex != -1) {
        features.handleCardClick(cardIndex, myColor);
      }

      repaint();
    }
  }

  @Override
  protected void paintComponent(Graphics g) {
    super.paintComponent(g);

    if (!isMyTurn()) {
      drawWaitingMessage(g);
      return;
    }

    List<Card> hand = model.getCurrentPlayerHand();
    if (hand.isEmpty()) {
      drawNoCardsMessage(g);
      return;
    }

    int cardWidth = calculateCardWidth();
    int cardHeight = calculateCardHeight(cardWidth);
    int spacing = calculateSpacing(cardWidth);

    int totalCardsWidth = hand.size() * cardWidth + (hand.size() - 1) * spacing;

    int startX = (getWidth() - totalCardsWidth) / 2;

    for (int i = 0; i < hand.size(); i++) {
      drawCard(g, hand.get(i), i, i == selectedCardIndex, startX, cardWidth, cardHeight, spacing);
    }
  }

  /**
   * Draws a message indicating the player is waiting for their turn.
   */
  private void drawWaitingMessage(Graphics g) {
    g.setColor(Color.GRAY);
    g.setFont(new Font("Arial", Font.BOLD, 24));
    String message = "Waiting for your turn...";
    int stringWidth = g.getFontMetrics().stringWidth(message);
    int x = (getWidth() - stringWidth) / 2;
    int y = getHeight() / 2;
    g.drawString(message, x, y);
  }

  /**
   * Draws a message indicating the player has no cards.
   */
  private void drawNoCardsMessage(Graphics g) {
    g.setColor(Color.GRAY);
    g.setFont(new Font("Arial", Font.PLAIN, 18));
    String message = "No cards in hand";
    int stringWidth = g.getFontMetrics().stringWidth(message);
    int x = (getWidth() - stringWidth) / 2;
    int y = getHeight() / 2;
    g.drawString(message, x, y);
  }

  private void drawCard(Graphics g, Card card, int index, boolean selected,
                        int startX, int cardWidth, int cardHeight, int spacing) {
    int x = startX + index * (cardWidth + spacing);
    int y = (getHeight() - cardHeight) / 2;

    // Draw card background based on my color
    if (myColor == PlayerColor.RED) {
      g.setColor(new Color(191, 60, 60));
    } else {
      g.setColor(new Color(61, 61, 195));
    }
    g.fillRect(x, y, cardWidth, cardHeight);

    if (selected) {
      g.setColor(Color.YELLOW);
      g.drawRect(x - 2, y - 2, cardWidth + 4, cardHeight + 4);
      g.drawRect(x - 3, y - 3, cardWidth + 6, cardHeight + 6);
    }

    g.setColor(Color.BLACK);
    g.drawRect(x, y, cardWidth, cardHeight);

    int fontSize = Math.max(8, cardWidth / 8);
    g.setFont(g.getFont().deriveFont((float) fontSize));

    int textX = x + cardWidth / 16;
    int textY = y + fontSize + 5;
    int lineSpacing = fontSize + 3;

    g.drawString(card.getName(), textX, textY);
    g.drawString("Cost: " + card.getCost(), textX, textY + lineSpacing);
    g.drawString("Value: " + card.getValue(), textX, textY + lineSpacing * 2);

    int gridStartY = textY + lineSpacing * 3;
    drawInfluenceGrid(g, card, textX, gridStartY, cardWidth);
  }

  private void drawInfluenceGrid(Graphics g, Card card, int startX, int startY, int cardWidth) {
    char[][] influence = card.getInfluence();

    // Mirror for blue player
    if (myColor == PlayerColor.BLUE) {
      influence = mirrorInfluence(influence);
    }

    int cellSize = Math.max(4, cardWidth / 10);

    for (int row = 0; row < 5; row++) {
      for (int col = 0; col < 5; col++) {
        int x = startX + col * cellSize;
        int y = startY + row * cellSize;

        if (influence[row][col] == 'I') {
          g.fillRect(x, y, cellSize - 1, cellSize - 1);
        } else if (influence[row][col] == 'C') {
          g.setColor(Color.RED);
          g.fillRect(x, y, cellSize - 1, cellSize - 1);
          g.setColor(Color.BLACK);
        }
      }
    }
  }

  private char[][] mirrorInfluence(char[][] original) {
    char[][] mirrored = new char[5][5];
    for (int row = 0; row < 5; row++) {
      for (int col = 0; col < 5; col++) {
        mirrored[row][col] = original[row][4 - col];
      }
    }
    return mirrored;
  }
}