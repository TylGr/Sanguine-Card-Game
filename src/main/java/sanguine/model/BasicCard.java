package sanguine.model;

import java.util.Arrays;
import java.util.Objects;

/**
 * Implementation of a basic card in the Sanguine game.
 * Each card has a name, cost in pawns to play, value score, and a 5x5 influence grid.
 * The influence grid is a 2D array of characters C (Card), X (No influence), I (Influence)
 */
public class BasicCard implements Card {
  private final String name;
  private final int cost;
  private final int value;
  private final char[][] influence;

  /**
   * Creates a new BasicCard with the given properties.
   *
   * @param name the name of the card, must not be null
   * @param cost the cost to play the card, must be 1, 2, or 3
   * @param value the value score of the card, must be positive
   * @param influence the 5x5 influence grid, must contain exactly one 'C' at [2][2]
   * @throws IllegalArgumentException if any parameter violates the constraints
   */
  public BasicCard(String name, int cost, int value, char[][] influence) {
    if (name == null) {
      throw new IllegalArgumentException("name cannot be null");
    }
    if (cost < 1 || cost > 3) {
      throw new IllegalArgumentException("cost must be 1, 2, or 3");
    }
    if (value <= 0) {
      throw new IllegalArgumentException("value must be positive");
    }
    if (influence == null || influence.length != 5) {
      throw new IllegalArgumentException("influence grid must be 5x5");
    }
    for (int r = 0; r < 5; r++) {
      if (influence[r] == null || influence[r].length != 5) {
        throw new IllegalArgumentException("influence grid must be 5x5");
      }
    }

    validateInfluenceGrid(influence);

    this.name = name;
    this.cost = cost;
    this.value = value;
    this.influence = new char[5][5];
    for (int r = 0; r < 5; r++) {
      System.arraycopy(influence[r], 0, this.influence[r], 0, 5);
    }
  }

  /**
   * Validates that the influence grid contains only valid characters ('X', 'I', 'C')
   * and has exactly one 'C' at the center position [2][2].
   *
   * @param influence the influence grid to validate
   * @throws IllegalArgumentException if validation fails
   */
  private void validateInfluenceGrid(char[][] influence) {
    boolean foundCenter = false;
    for (int r = 0; r < 5; r++) {
      for (int c = 0; c < 5; c++) {
        char ch = influence[r][c];
        if (ch != 'X' && ch != 'I' && ch != 'C') {
          throw new IllegalArgumentException(
              "influence grid must contain only 'X', 'I', or 'C' characters");
        }
        if (ch == 'C') {
          if (r != 2 || c != 2) {
            throw new IllegalArgumentException(
                "center 'C' must be at position [2][2], found at [" + r + "][" + c + "]");
          }
          if (foundCenter) {
            throw new IllegalArgumentException(
                "influence grid must contain exactly one 'C'");
          }
          foundCenter = true;
        }
      }
    }
    if (!foundCenter) {
      throw new IllegalArgumentException(
          "influence grid must contain exactly one 'C' at [2][2]");
    }
  }

  @Override
  public String getName() {
    return name;
  }

  @Override
  public int getCost() {
    return cost;
  }

  @Override
  public int getValue() {
    return value;
  }

  @Override
  public char[][] getInfluence() {
    char[][] copy = new char[5][5];
    for (int r = 0; r < 5; r++) {
      System.arraycopy(influence[r], 0, copy[r], 0, 5);
    }
    return copy;
  }

  /**
   * Returns a string representation of this card including its properties
   * and influence grid.
   *
   * @return a formatted string showing the card's details
   */
  @Override
  public String toString() {
    StringBuilder sb = new StringBuilder(name + " (cost " + cost + ", value " + value + ")\n");
    for (char[] row : influence) {
      sb.append(new String(row)).append('\n');
    }
    return sb.toString();
  }

  /**
   * Checks equality based on all card properties.
   *
   * @param o the object to compare with
   * @return true if all properties are equal
   */
  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    BasicCard that = (BasicCard) o;
    if (cost != that.cost) {
      return false;
    }
    if (value != that.value) {
      return false;
    }
    if (!Arrays.deepEquals(influence, that.influence)) {
      return false;
    }
    return name.equals(that.name);
  }

  /**
   * Generates hash code based on card properties.
   *
   * @return the hash code
   */
  @Override
  public int hashCode() {
    return Objects.hash(name, cost, value);
  }
}