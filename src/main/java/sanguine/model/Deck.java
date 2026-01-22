package sanguine.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Represents a deck of cards for a player in Sanguine.
 * The deck maintains an ordered list of cards tracking drawn cards with an index.
 * Cards are drawn in order from the deck without shuffling.
 * Implemented as an ArrayList of cards
 */
public class Deck {
  private final List<Card> cards;
  private int nextIndex = 0;


  /**
   * Creates a new deck with the given cards.
   *
   * @param cards the list of cards for this deck, must not be null or empty,
   *              and must not contain null entries
   * @throws IllegalArgumentException if cards is null, empty, or contains null entries
   */
  public Deck(List<Card> cards) {
    if (cards == null) {
      throw new IllegalArgumentException("cards list cannot be null");
    }
    if (cards.isEmpty()) {
      throw new IllegalArgumentException("deck cannot be empty");
    }

    for (int i = 0; i < cards.size(); i++) {
      if (cards.get(i) == null) {
        throw new IllegalArgumentException("deck cannot contain null cards at index " + i);
      }
    }

    this.cards = new ArrayList<>(cards);
  }

  /**
   * Gets the number of cards remaining to be drawn from this deck.
   *
   * @return the number of undrawn cards
   */
  public int remaining() {
    return cards.size() - nextIndex;
  }

  /**
   * Draws the next card from this deck. If no cards remain, returns null.
   *
   * @return the next card in the deck, or null if no cards remain
   */
  public Card draw() {
    if (nextIndex >= cards.size()) {
      return null;
    }
    return cards.get(nextIndex++);
  }

  /**
   * Gets a defensive copy of all cards in this deck, including already drawn cards.
   *
   * @return a new list containing all cards in the deck
   */
  public List<Card> getCards() {
    return new ArrayList<>(cards);
  }

  /**
   * Resets the deck to allow all cards to be drawn again. This sets the
   * draw position back to the beginning of the deck.
   */
  public void reset() {
    nextIndex = 0;
  }

  /**
   * Gets the total number of cards in this deck, including already drawn cards.
   *
   * @return the total size of the deck
   */
  public int size() {
    return cards.size();
  }

  /**
   * Returns a string representation of this deck showing remaining cards.
   *
   * @return a formatted string showing deck status and remaining card names
   */
  public String toString() {
    StringBuilder sb = new StringBuilder("Deck (" + remaining() + "/" + size() + " remaining)\n");
    for (int i = nextIndex; i < cards.size(); i++) {
      sb.append("  ").append(cards.get(i).getName()).append('\n');
    }
    if (remaining() == 0) {
      sb.append("  (deck exhausted)\n");
    }
    return sb.toString();
  }

  /**
   * Shuffles deck when player is created.
   */
  public void shuffle() {
    Collections.shuffle(cards);
    nextIndex = 0;
  }
}