package sanguine.model;

/**
 * Represents the game board for Sanguine. The board is a rectangular grid of cells
 * where players can place cards. The board dimensions must have positive
 * rows and odd columns greater than 1.
 * The board is represented with a 2D array, making it intuitive to traverse and use
 */
public class Board {
  private final int rows;
  private final int cols;
  private final Cell[][] cells;

  /**
   * Creates a new board with the specified dimensions and initializes it for gameplay.
   * The first column will contain red pawns and the last column will contain blue pawns.
   *
   * @param rows the number of rows, must be positive
   * @param cols the number of columns, must be odd and greater than 1
   * @throws IllegalArgumentException if dimensions are invalid
   */
  public Board(int rows, int cols) {
    if (rows <= 0) {
      throw new IllegalArgumentException("rows must be positive, got: " + rows);
    }
    if (cols <= 1) {
      throw new IllegalArgumentException("cols must be greater than 1, got: " + cols);
    }
    if (cols % 2 == 0) {
      throw new IllegalArgumentException("cols must be odd, got: " + cols);
    }

    this.rows = rows;
    this.cols = cols;
    this.cells = new Cell[rows][cols];
    initializeBoard();
  }

  /**
   * Initializes the board by creating all cells and placing initial pawns on either end of the
   * board.
   */
  private void initializeBoard() {
    for (int r = 0; r < rows; r++) {
      for (int c = 0; c < cols; c++) {
        cells[r][c] = new Cell();
      }
    }

    for (int r = 0; r < rows; r++) {
      cells[r][0].addPawn(PlayerColor.RED);
    }

    for (int r = 0; r < rows; r++) {
      cells[r][cols - 1].addPawn(PlayerColor.BLUE);
    }
  }

  /**
   * Gets the number of rows on this board.
   *
   * @return the number of rows
   */
  public int getRows() {
    return rows;
  }

  /**
   * Gets the number of columns on this board.
   *
   * @return the number of columns
   */
  public int getCols() {
    return cols;
  }

  /**
   * Gets the cell at the specified coordinates.
   *
   * @param row the row coordinate (0-indexed)
   * @param col the column coordinate (0-indexed)
   * @return the cell at the given position
   * @throws IllegalArgumentException if coordinates are out of bounds
   */
  public Cell getCell(int row, int col) {
    if (row < 0 || row >= rows || col < 0 || col >= cols) {
      throw new IllegalArgumentException(
          "(" + row + "," + col + ") out of bounds for "
              + rows + "x" + cols + " board");
    }
    return cells[row][col];
  }

  /**
   * Checks if the given coordinates are within the board boundaries.
   *
   * @param r the row coordinate
   * @param c the column coordinate
   * @return true if the coordinates are valid, false otherwise
   */
  public boolean inBounds(int r, int c) {
    return r >= 0 && r < rows && c >= 0 && c < cols;
  }

  /**
   * Gets a copy of the entire board as a 2D array of cells.
   *
   * @return a 2D array copy of all cells on the board
   */
  public Cell[][] getCells() {
    Cell[][] copy = new Cell[rows][cols];
    for (int r = 0; r < rows; r++) {
      for (int c = 0; c < cols; c++) {
        copy[r][c] = cells[r][c];
      }
    }
    return copy;
  }
}