package sanguine;

import java.io.IOException;
import sanguine.controller.DeckReader;
import sanguine.controller.MachinePlayer;
import sanguine.controller.SanguineController;
import sanguine.model.Board;
import sanguine.model.Deck;
import sanguine.model.Player;
import sanguine.model.PlayerColor;
import sanguine.model.SanguineModel;
import sanguine.model.SanguineModelImpl;
import sanguine.strategies.FillFirstStrategy;
import sanguine.strategies.MaximizeRowScoreStrategy;
import sanguine.strategies.SanguineStrategy;
import sanguine.view.SanguineFrameView;

/**
 * Main class for running a complete Sanguine game with two players.
 * Supports both human and machine players with configurable strategies.
 *
 * <p>Command-line usage:
 * java -jar sanguine.jar [rows] [cols] [red-deck-path] [blue-deck-path] [red-player] [blue-player]
 *
 * <p>Arguments:
 * <ul>
 *   <li>rows: Number of rows on the board (positive integer)</li>
 *   <li>cols: Number of columns on the board (odd integer greater than 1)</li>
 *   <li>red-deck-path: Path to the deck configuration file for Red player</li>
 *   <li>blue-deck-path: Path to the deck configuration file for Blue player</li>
 *   <li>red-player: Player type for Red - "human", "strategy1", "strategy2", or "strategy3"</li>
 *   <li>blue-player: Player type for Blue - "human", "strategy1", "strategy2", or "strategy3"</li>
 * </ul>
 *
 * <p>Player types:
 * <ul>
 *   <li>"human": Human player using mouse and keyboard input</li>
 *   <li>"strategy1": Machine player using FillFirst strategy</li>
 *   <li>"strategy2": Machine player using MaximizeRowScore strategy</li>
 *   <li>"strategy3": Machine player using [your third strategy] strategy</li>
 * </ul>
 *
 * <p>Example:
 * {@code java -jar sanguine.jar 5 11 docs/red.config docs/blue.config human strategy1}
 */
public final class SanguineGame {

  /**
   * Main entry point for the Sanguine game.
   *
   * @param args command-line arguments as described in class documentation
   */
  public static void main(String[] args) {
    if (args.length != 6) {
      printUsage();
      return;
    }

    try {
      int rows = Integer.parseInt(args[0]);
      int cols = Integer.parseInt(args[1]);

      String redDeckPath = args[2];
      String blueDeckPath = args[3];

      String redPlayerType = args[4];
      String bluePlayerType = args[5];

      runGame(rows, cols, redDeckPath, blueDeckPath, redPlayerType, bluePlayerType);

    } catch (NumberFormatException e) {
      System.err.println("Error: Rows and columns must be valid integers.");
      System.err.println("You provided: rows=" + args[0] + ", cols=" + args[1]);
      printUsage();
    } catch (IOException e) {
      System.err.println("Error reading deck file: " + e.getMessage());
    } catch (IllegalArgumentException e) {
      System.err.println("Error: " + e.getMessage());
      printUsage();
    } catch (Exception e) {
      System.err.println("Unexpected error: " + e.getMessage());
      e.printStackTrace();
    }
  }

  /**
   * Creates and runs a Sanguine game with the specified configuration.
   *
   * @param rows number of rows on the board
   * @param cols number of columns on the board
   * @param redDeckPath path to Red's deck file
   * @param blueDeckPath path to Blue's deck file
   * @param redPlayerType type of Red player ("human" or strategy name)
   * @param bluePlayerType type of Blue player ("human" or strategy name)
   * @throws IOException if deck files cannot be read
   * @throws IllegalArgumentException if parameters are invalid
   */
  private static void runGame(int rows, int cols, String redDeckPath, String blueDeckPath,
                              String redPlayerType, String bluePlayerType) throws IOException {

    Deck redDeck = DeckReader.readDeck(redDeckPath);
    Deck blueDeck = DeckReader.readDeck(blueDeckPath);

    Board board = new Board(rows, cols);

    Player redPlayer = new Player(PlayerColor.RED, redDeck, 5, false);
    Player bluePlayer = new Player(PlayerColor.BLUE, blueDeck, 5, false);

    SanguineModel model = new SanguineModelImpl(board, redPlayer, bluePlayer);

    SanguineFrameView redView = new SanguineFrameView(model, PlayerColor.RED);
    SanguineFrameView blueView = new SanguineFrameView(model, PlayerColor.BLUE);

    redView.setLocation(50, 50);
    redView.setTitle("Sanguine - RED Player");
    blueView.setLocation(700, 50);
    blueView.setTitle("Sanguine - BLUE Player");

    SanguineController redController = new SanguineController(
        model, redView, PlayerColor.RED, !redPlayerType.equalsIgnoreCase("human"));
    SanguineController blueController = new SanguineController(
        model, blueView, PlayerColor.BLUE, !bluePlayerType.equalsIgnoreCase("human"));

    setupPlayer(redPlayerType, PlayerColor.RED, model, redController);
    setupPlayer(bluePlayerType, PlayerColor.BLUE, model, blueController);

    redView.makeVisible();
    blueView.makeVisible();

    model.startGame();
  }

  /**
   * Sets up a player based on the type string. If it's a machine player,
   * wires it to the model and controller.
   *
   * @param playerType the type of player ("human", "strategy1", "strategy2", "strategy3")
   * @param color the player's color
   * @param model the game model
   * @param controller the controller for this player
   * @throws IllegalArgumentException if playerType is not recognized
   */
  private static void setupPlayer(String playerType, PlayerColor color,
                                  SanguineModel model, SanguineController controller) {
    switch (playerType.toLowerCase()) {
      case "human":
        // Human players don't need additional setup
        // The controller listens to the view directly
        break;

      case "strategy1":
        setupMachinePlayer(new FillFirstStrategy(), color, model, controller);
        break;

      case "strategy2":
        setupMachinePlayer(new MaximizeRowScoreStrategy(), color, model, controller);
        break;

      default:
        throw new IllegalArgumentException(
            "Invalid player type: " + playerType
                + ". Must be 'human', 'strategy1', 'strategy2', or 'strategy3'");
    }
  }

  /**
   * Sets up a machine player with the given strategy and wires it to the model and controller.
   *
   * @param strategy the strategy for the machine player
   * @param color the player's color
   * @param model the game model
   * @param controller the controller for this player
   */
  private static void setupMachinePlayer(SanguineStrategy strategy, PlayerColor color,
                                         SanguineModel model, SanguineController controller) {
    MachinePlayer machinePlayer = new MachinePlayer(color, strategy);
    machinePlayer.setModel(model);
    machinePlayer.addFeaturesListener(controller);
    model.addModelListener(machinePlayer);
  }

  /**
   * Prints usage information to the console.
   */
  private static void printUsage() {
    System.out.println();
    System.out.println("Usage: java -jar sanguine.jar <rows> <cols> <red-deck> <blue-deck> "
        + "<red-player> <blue-player>");
    System.out.println();
    System.out.println("Arguments:");
    System.out.println("  rows         - Number of rows on the board (positive integer)");
    System.out.println("  cols         - Number of columns on the board (odd integer > 1)");
    System.out.println("  red-deck     - Path to Red player's deck configuration file");
    System.out.println("  blue-deck    - Path to Blue player's deck configuration file");
    System.out.println("  red-player   - Red player type: human, strategy1, strategy2, strategy3");
    System.out.println("  blue-player  - Blue player type: human, strategy1, strategy2, "
        + "strategy3");
    System.out.println();
    System.out.println("Player types:");
    System.out.println("  human      - Human player (mouse and keyboard control)");
    System.out.println("  strategy1  - AI using FillFirst strategy");
    System.out.println("  strategy2  - AI using MaximizeRowScore strategy");
    System.out.println("  strategy3  - AI using [third strategy]");
    System.out.println();
    System.out.println("Example:");
    System.out.println("  java -jar sanguine.jar 5 11 docs/red.config docs/blue.config human "
        + "strategy1");
    System.out.println();
  }
}