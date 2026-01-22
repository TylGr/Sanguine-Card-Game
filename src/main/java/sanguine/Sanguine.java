package sanguine;


import java.io.IOException;
import sanguine.controller.DeckReader;
import sanguine.model.Board;
import sanguine.model.Card;
import sanguine.model.Deck;
import sanguine.model.Player;
import sanguine.model.PlayerColor;
import sanguine.model.SanguineModel;
import sanguine.model.SanguineModelImpl;
import sanguine.view.TextualView;


/**
 * Main class for demonstrating Sanguine game functionality.
 * This class creates a game with a 3x5 board where both players use the same deck
 * and automatically plays until no more cards can be placed.
 */
public class Sanguine {

  /**
   * Main method to run a demonstration game of Sanguine.
   * In this method both players use the same deck.
   *
   * @param args command line arguments, expects args[0] to be the path to deck config file
   */
  public static void main(String[] args) {
    if (args.length == 0) {
      System.out.println("Usage: java sanguine.Sanguine <deck-config-file-path>");
      System.out.println("Please provide the path to a deck configuration file.");
      return;
    }

    String deckPath = args[0];

    try {
      Deck deck = DeckReader.readDeck(deckPath);

      if (deck.size() < 15) {
        System.out.println("Error: Deck must contain at least 15 cards for a 3x5 board.");
        System.out.println("Found only " + deck.size() + " cards in deck.");
        return;
      }

      Board board = new Board(3, 5);

      Player redPlayer = new Player(PlayerColor.RED, deck, 5, false);

      deck.reset();
      Player bluePlayer = new Player(PlayerColor.BLUE, deck, 5, false);

      SanguineModel game = new SanguineModelImpl(board, redPlayer, bluePlayer);

      TextualView view = new TextualView();

      System.out.println("Starting Sanguine game on 3x5 board");
      System.out.println("Both players start with 5 cards in hand");
      System.out.println("Initial board state:");
      System.out.println(view.render(game));
      System.out.println();

      int turnCount = 0;
      while (!game.isGameOver()) {
        turnCount++;
        PlayerColor currentPlayer = game.getCurrentPlayer();

        System.out.println("Turn " + turnCount + " - " + currentPlayer + " player's turn");

        boolean cardPlayed = tryToPlayCard(game);

        if (!cardPlayed) {
          System.out.println(currentPlayer + " player passes (no valid moves)");
          game.pass();
        }

        System.out.println(view.render(game));
        System.out.println();
      }

      System.out.println("Game Over!");
      System.out.println("Final Score Summary:");
      System.out.println(game.getScoreSummary());
      System.out.println();

      PlayerColor winner = game.getWinner();
      if (winner != null) {
        System.out.println("Winner: " + winner + " player!");
        System.out.println(winner + " total score: " + game.getPlayerScore(winner));
      } else {
        System.out.println("Game ended in a tie!");
      }

      System.out.println("RED total score: " + game.getPlayerScore(PlayerColor.RED));
      System.out.println("BLUE total score: " + game.getPlayerScore(PlayerColor.BLUE));

    } catch (IOException e) {
      System.out.println("Error reading deck file: " + e.getMessage());
      System.out.println("Please check that the file exists and is properly formatted.");
    } catch (Exception e) {
      System.out.println("Error during game execution: " + e.getMessage());
    }
  }

  /**
   * Attempts to play a card for the current player.
   * Tries each card in the player's hand on each valid cell until a successful placement.
   *
   * @param game the game model
   * @return true if a card was successfully played, false otherwise
   */
  private static boolean tryToPlayCard(SanguineModel game) {
    if (!game.hasValidMoves()) {
      return false;
    }

    PlayerColor currentPlayer = game.getCurrentPlayer();

    int[] dimensions = game.getBoardDimensions();
    int rows = dimensions[0];
    int cols = dimensions[1];
    int handSize = game.getCurrentPlayerHand().size();

    for (int cardIndex = 0; cardIndex < handSize; cardIndex++) {
      Card cardToPlay = game.getCurrentPlayerHand().get(cardIndex);

      for (int row = 0; row < rows; row++) {
        for (int col = 0; col < cols; col++) {
          if (game.playCard(row, col, cardIndex)) {
            System.out.println(currentPlayer + " player plays "
                + cardToPlay.getName() + " at position (" + row + "," + col + ")");
            return true;
          }
        }
      }
    }
    return false;
  }
}
