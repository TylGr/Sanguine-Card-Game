package sanguine.view;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.JPanel;
import sanguine.model.Cell;
import sanguine.model.PlayerColor;
import sanguine.model.ReadonlySanguineModel;

/**
 * To represent a Board Panel.
 */
public class BoardPanel extends JPanel {
  private ReadonlySanguineModel model;
  private Features features;
  private int selectedRow = -1;
  private int selectedCol = -1;

  /**
   * Constructs a board panel.
   *
   * @param model the model used to render the board state.
   */
  public BoardPanel(ReadonlySanguineModel model) {
    this.model = model;

    addMouseListener(new MouseAdapter() {
      @Override
      public void mousePressed(MouseEvent e) {
        handleClick(e.getX(), e.getY());
      }
    });
  }

  public void setFeatures(Features features) {
    this.features = features;
  }

  private void handleClick(int mouseX, int mouseY) {
    int[] dims = model.getBoardDimensions();

    // Calculate current cell size based on panel dimensions
    int panelWidth = getWidth();
    int panelHeight = getHeight();
    int currentCellSize = panelHeight / dims[0];
    int currentScoreWidth = (panelWidth - (dims[1] * currentCellSize)) / 2;

    // Adjust for score column offset
    int adjustedX = mouseX - currentScoreWidth;

    // Convert mouse coordinates to board coordinates
    int col = adjustedX / currentCellSize;
    int row = mouseY / currentCellSize;

    // Check if click is within board bounds
    if (row >= 0 && row < dims[0] && col >= 0 && col < dims[1]) {
      if (selectedRow == row && selectedCol == col) {
        selectedRow = -1;
        selectedCol = -1;
      } else {
        selectedRow = row;
        selectedCol = col;
      }

      if (features != null && selectedRow != -1) {
        features.handleCellClick(row, col);
      }
      repaint();
    }
  }

  @Override
  protected void paintComponent(Graphics g) {
    super.paintComponent(g);

    Cell[][] board = model.getBoard();
    int rows = board.length;
    int cols = board[0].length;

    // Calculate dynamic sizes based on current panel dimensions
    int panelWidth = getWidth();
    int panelHeight = getHeight();
    int cellSize = panelHeight / rows;
    int scoreWidth = (panelWidth - (cols * cellSize)) / 2;

    // Draw row scores and cells
    for (int row = 0; row < rows; row++) {
      int redScore = calculateRowScore(board, row, PlayerColor.RED);
      int blueScore = calculateRowScore(board, row, PlayerColor.BLUE);

      // Draw red score on the left blue on the right
      drawRowScore(g, redScore, blueScore, row, true, cellSize, scoreWidth);
      drawRowScore(g, blueScore, redScore, row, false, cellSize, scoreWidth);

      for (int col = 0; col < cols; col++) {
        drawCell(g, board[row][col], row, col,
            row == selectedRow && col == selectedCol, cellSize, scoreWidth);
      }
    }
  }

  /**
   * Draws a row score on one side of the board.
   *
   * @param g the graphics context
   * @param score the score to display
   * @param opponentScore the opponent's score for this row
   * @param row the row number
   * @param isLeft true if drawing on left side (red), false for right side (blue)
   * @param cellSize the current cell size
   * @param scoreWidth the current score column width
   */
  private void drawRowScore(Graphics g, int score, int opponentScore,
                            int row, boolean isLeft, int cellSize, int scoreWidth) {
    int fontSize = Math.max(12, cellSize / 3);
    g.setFont(new Font("Arial", Font.BOLD, fontSize));
    String scoreText = String.valueOf(score);
    int stringWidth = g.getFontMetrics().stringWidth(scoreText);

    int centerX;
    if (isLeft) {
      centerX = (scoreWidth - stringWidth) / 2;
    } else {
      int rightColumnStart = model.getBoardDimensions()[1] * cellSize + scoreWidth;
      centerX = rightColumnStart + (scoreWidth - stringWidth) / 2;
    }

    // Center vertically in the cell
    int y = row * cellSize + cellSize / 2 + fontSize / 3;

    // Determine if this score should be highlighted
    boolean isWinning = score > opponentScore;
    if (isWinning) {
      if (isLeft) {
        g.setColor(Color.RED);
      } else {
        g.setColor(Color.BLUE);
      }
    } else {
      g.setColor(Color.GRAY);
    }

    Font originalFont = g.getFont();

    g.drawString(scoreText, centerX, y);
    g.setFont(originalFont);
  }

  /**
   * Calculates the row score for a specific player.
   */
  private int calculateRowScore(Cell[][] board, int row, PlayerColor player) {
    int score = 0;
    for (int col = 0; col < board[row].length; col++) {
      Cell cell = board[row][col];
      if (cell.hasCard() && cell.getOwner() == player) {
        score += cell.getCard().getValue();
      }
    }
    return score;
  }

  private void drawCell(Graphics g, Cell cell, int row, int col, boolean selected,
                        int cellSize, int scoreWidth) {
    // Offset x by scoreWidth
    int x = col * cellSize + scoreWidth;
    int y = row * cellSize;

    // Highlight if selected
    if (selected) {
      g.setColor(Color.YELLOW);
      g.fillRect(x, y, cellSize, cellSize);
    }

    // Draw cell border
    g.setColor(Color.BLACK);
    g.drawRect(x, y, cellSize, cellSize);

    // Draw contents
    if (cell.hasCard()) {
      drawCard(g, cell, x, y, cellSize);
    } else if (cell.hasPawns()) {
      drawPawns(g, cell, x, y, cellSize);
    }
  }

  private void drawPawns(Graphics g, Cell cell, int x, int y, int cellSize) {
    // Set color
    if (cell.getOwner() == PlayerColor.RED) {
      g.setColor(Color.RED);
    } else {
      g.setColor(Color.BLUE);
    }

    // Scale font
    Font originalFont = g.getFont();
    int fontSize = Math.max(12, cellSize / 3);
    g.setFont(new Font("Arial", Font.PLAIN, fontSize));

    // Draw pawn count as text
    String pawnText = String.valueOf(cell.getPawnCount());
    int stringWidth = g.getFontMetrics().stringWidth(pawnText);
    g.drawString(pawnText, x + (cellSize - stringWidth) / 2,
        y + cellSize / 2 + fontSize / 3);

    g.setFont(originalFont);
  }

  private void drawCard(Graphics g, Cell cell, int x, int y, int cellSize) {
    // Draw card background
    if (cell.getOwner() == PlayerColor.RED) {
      g.setColor(new Color(255, 200, 200));
    } else {
      g.setColor(new Color(200, 200, 255));
    }
    g.fillRect(x + 2, y + 2, cellSize - 4, cellSize - 4);

    // Draw card value
    g.setColor(Color.BLACK);
    Font originalFont = g.getFont();
    int fontSize = Math.max(12, cellSize / 3);
    g.setFont(new Font("Arial", Font.BOLD, fontSize));

    String value = String.valueOf(cell.getCard().getValue());
    int stringWidth = g.getFontMetrics().stringWidth(value);
    g.drawString(value, x + (cellSize - stringWidth) / 2,
        y + cellSize / 2 + fontSize / 3);

    g.setFont(originalFont);
  }
}