package sanguine.model;


import java.util.ArrayList;
import java.util.List;

/**
 * Represents a player in the Sanguine game.
 * Each player has
 * - a color,
 * - a deck of cards to draw from,
 * - a hand of cards they can currently play.
 * Players draw cards from their deck and play cards from their hand during the game.
 */
public class Player {
  private final PlayerColor color;
  private final Deck deck;
  private final List<Card> hand;

  /**
   * Creates a new player with the specified color and deck, dealing an initial hand.
   * Cards are drawn from the deck in order to fill the initial hand size.
   *
   * @param color the player's color, must not be null
   * @param deck the deck to draw cards from, must not be null
   * @param handSize the initial number of cards to deal, must be non-negative
   *                 and not exceed available cards in deck
   * @throws IllegalArgumentException if any parameter is invalid
   */
  public Player(PlayerColor color, Deck deck, int handSize, boolean shuffle) {
    if (color == null) {
      throw new IllegalArgumentException("player color cannot be null");
    }
    if (deck == null) {
      throw new IllegalArgumentException("deck cannot be null");
    }
    if (handSize < 0) {
      throw new IllegalArgumentException("hand size cannot be negative: " + handSize);
    }
    if (handSize > deck.remaining()) {
      throw new IllegalArgumentException("hand size (" + handSize
          + ") exceeds available cards in deck (" + deck.remaining() + ")");
    }
    if (shuffle) {
      deck.shuffle();
    }

    this.color = color;
    this.deck = deck;
    this.hand = new ArrayList<>();

    for (int i = 0; i < handSize; i++) {
      Card card = deck.draw();
      if (card != null) {
        hand.add(card);
      }
    }
  }

  /**
   * Gets this player's color.
   *
   * @return the player's color (RED or BLUE)
   */
  public PlayerColor getColor() {
    return color;
  }

  /**
   * Gets a copy of this player's current hand.
   *
   * @return a list containing copies of all cards currently in hand
   */
  public List<Card> getHand() {
    return new ArrayList<>(hand);
  }

  /**
   * Draws a card from this player's deck and adds it to their hand.
   * If the deck is empty, no card is drawn and the hand remains unchanged.
   */
  public void draw() {
    Card card = deck.draw();
    if (card != null) {
      hand.add(card);
    }
  }

  /**
   * Plays a card from this player's hand at the specified index.
   * The card is removed from the hand and returned.
   *
   * @param index the index of the card to play
   * @return the card that was played
   * @throws IllegalArgumentException if index is out of bounds
   */
  public Card playCard(int index) {
    if (index < 0 || index >= hand.size()) {
      throw new IllegalArgumentException("invalid card index: " + index
          + " (hand size: " + hand.size() + ")");
    }
    return hand.remove(index);
  }

  /**
   * Gets the number of cards currently in this player's hand.
   *
   * @return the current hand size
   */
  public int getHandSize() {
    return hand.size();
  }

  /**
   * Checks if this player has any cards in their hand.
   *
   * @return true if the hand contains at least one card, false otherwise
   */
  public boolean hasCardsInHand() {
    return !hand.isEmpty();
  }

  /**
   * Gets the number of cards remaining in this player's deck.
   *
   * @return the number of undrawn cards in the deck
   */
  public int getRemainingDeckSize() {
    return deck.remaining();
  }

  /**
   * Returns a string representation of this player showing their color,
   * hand size, and remaining deck size.
   *
   * @return a string describing the player's current state
   */
  @Override
  public String toString() {
    return color + " Player: " + hand.size() + " cards in hand, "
        + deck.remaining() + " cards remaining in deck";
  }
}