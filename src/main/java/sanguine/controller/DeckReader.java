package sanguine.controller;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;
import sanguine.model.BasicCard;
import sanguine.model.Card;
import sanguine.model.Deck;

/**
 * Utility class for reading deck configuration files and constructing Deck objects.
 */
public class DeckReader {

  /**
   * Reads a deck configuration file and constructs a Deck containing all parsed cards.
   *
   * @param path path to the deck file
   * @return a Deck containing all parsed cards in file order
   * @throws IOException if the file cannot be read, doesn't exist, or contains invalid format
   */
  public static Deck readDeck(String path) throws IOException {
    List<Card> cards = new ArrayList<>();
    Map<String, Integer> cardCounts = new HashMap<>();
    File file = new File(path);

    if (!file.exists()) {
      throw new IOException("Deck file does not exist: " + path);
    }

    try (Scanner scanner = new Scanner(file)) {
      int cardNumber = 0;

      while (scanner.hasNext()) {
        cardNumber++;
        Card card = parseCard(scanner, cardNumber);

        String cardName = card.getName();
        cardCounts.put(cardName, cardCounts.getOrDefault(cardName, 0) + 1);
        if (cardCounts.get(cardName) > 2) {
          throw new IOException(cardName + " appears more than 2 times in deck. ");
        }
        cards.add(card);
      }
    }

    if (cards.isEmpty()) {
      throw new IOException("No cards found in deck file: " + path);
    }

    return new Deck(cards);
  }

  /**
   * Parses a single card from the scanner starting at the current position.
   *
   * @param scanner the scanner positioned at the start of a card definition
   * @param cardNumber the card number being parsed
   * @return a BasicCard parsed from the file
   * @throws IOException if the card format is invalid
   */
  private static Card parseCard(Scanner scanner, int cardNumber) throws IOException {
    if (!scanner.hasNext()) {
      throw new IOException("Unexpected end of file while reading card #" + cardNumber);
    }
    String name = scanner.next();

    if (name.contains(" ")) {
      throw new IOException(
          "Card name cannot contain spaces: " + name);
    }

    if (!scanner.hasNextInt()) {
      throw new IOException("Expected integer cost after card name " + name);
    }
    int cost = scanner.nextInt();
    if (cost < 1 || cost > 3) {
      throw new IOException("Invalid cost for card " + name);
    }

    if (!scanner.hasNextInt()) {
      throw new IOException("Expected integer value after cost for " + name);
    }
    int value = scanner.nextInt();
    if (value <= 0) {
      throw new IOException("Invalid value for card " + name);
    }

    char[][] grid = parseInfluenceGrid(scanner, name, cardNumber);

    return new BasicCard(name, cost, value, grid);
  }

  /**
   * Parses the 5x5 influence grid for a card.
   *
   * @param scanner the scanner to read from
   * @param cardName the name of the card being parsed
   * @param cardNumber the card number being parsed
   * @return a 5x5 char array representing the influence grid
   * @throws IOException if the grid format is invalid
   */
  private static char[][] parseInfluenceGrid(Scanner scanner, String cardName, int cardNumber)
      throws IOException {
    char[][] grid = new char[5][5];
    boolean foundCenter = false;

    for (int row = 0; row < 5; row++) {
      if (!scanner.hasNext()) {
        throw new IOException("Unexpected end of file while reading influence grid row "
            + (row + 1) + " for card " + cardName);
      }

      String line = scanner.next();
      if (line.length() != 5) {
        throw new IOException(
            "Influence grid row " + (row + 1) + " must be exactly 5 characters for card "
                + cardName);
      }

      for (int col = 0; col < 5; col++) {
        char ch = line.charAt(col);

        if (ch != 'X' && ch != 'I' && ch != 'C') {
          throw new IOException("Invalid influence character '" + ch + "' at row " + (row + 1)
              + ", column " + (col + 1) + " in card " + cardName);
        }

        if (ch == 'C') {
          if (row != 2 || col != 2) {
            throw new IOException("Center 'C' must be at row 3, column 3 (middle) for card '"
                + cardName + "'. Found at row " + (row + 1) + ", column " + (col + 1));
          }
          if (foundCenter) {
            throw new IOException("Multiple 'C' characters found in influence grid for card "
                + cardName);
          }
          foundCenter = true;
        }

        grid[row][col] = ch;
      }
    }

    if (!foundCenter) {
      throw new IOException("Missing center 'C' at row 3, column 3 in influence grid for card "
          + cardName);
    }

    return grid;
  }
}