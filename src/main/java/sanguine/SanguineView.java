package sanguine;

import java.io.IOException;
import sanguine.controller.DeckReader;
import sanguine.controller.StubController;
import sanguine.model.Board;
import sanguine.model.Deck;
import sanguine.model.Player;
import sanguine.model.PlayerColor;
import sanguine.model.SanguineModel;
import sanguine.model.SanguineModelImpl;
import sanguine.view.Features;
import sanguine.view.GameView;
import sanguine.view.SanguineFrameView;

/**
 * Entry point for launching a standalone Sanguine game with a graphical view.
 */
public class SanguineView {

  /**
   * Launches the Sanguine game application.
   *
   * @param args command-line arguments
   */
  public static void main(String[] args) {
    try {
      Deck redDeck = DeckReader.readDeck("docs/example.deck");
      Deck blueDeck = DeckReader.readDeck("docs/example.deck");

      Board board = new Board(5, 7);

      Player red = new Player(PlayerColor.RED, redDeck, 5, false);
      Player blue = new Player(PlayerColor.BLUE, blueDeck, 5, false);

      SanguineModel model = new SanguineModelImpl(board, red, blue);

      GameView view = new SanguineFrameView(model);

      Features stub = new StubController();
      view.addFeatures(stub);

      view.makeVisible();

    } catch (IOException e) {
      System.err.println("Error loading deck: " + e.getMessage());
    }
  }
}

