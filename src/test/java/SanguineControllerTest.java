import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import java.util.List;
import org.junit.Test;
import sanguine.controller.ModelFeatures;
import sanguine.controller.SanguineController;
import sanguine.model.Card;
import sanguine.model.Cell;
import sanguine.model.PlayerColor;
import sanguine.model.SanguineModel;
import sanguine.view.Features;
import sanguine.view.GameView;

/**
 * Tests for SanguineController.
 */
public class SanguineControllerTest {

  /**
   * A fake implementation of SanguineModel used for testing the controller.
   */
  private static class FakeModel implements SanguineModel {

    ModelFeatures addedListener;

    boolean isGameOverResult = false;
    boolean isLegalMoveResult = true;
    boolean playCardResult = true;

    boolean passCalled = false;
    int passCallCount = 0;

    int isLegalMoveCallCount = 0;
    int playCardCallCount = 0;

    int lastRow = -1;
    int lastCol = -1;
    int lastCardIndex = -1;

    PlayerColor winner = null;
    java.util.Map<PlayerColor, Integer> scores =
        new java.util.EnumMap<>(PlayerColor.class);

    FakeModel() {
      scores.put(PlayerColor.RED, 0);
      scores.put(PlayerColor.BLUE, 0);
    }

    @Override
    public void addModelListener(ModelFeatures listener) {
      this.addedListener = listener;
    }

    @Override
    public void startGame() {

    }

    @Override
    public boolean isGameOver() {
      return isGameOverResult;
    }

    @Override
    public Cell[][] getBoard() {
      return new Cell[0][];
    }

    @Override
    public String getScoreSummary() {
      return "";
    }

    @Override
    public PlayerColor getCurrentPlayer() {
      return null;
    }

    @Override
    public List<Card> getCurrentPlayerHand() {
      return List.of();
    }

    @Override
    public int getCurrentPlayerDeckSize() {
      return 0;
    }

    @Override
    public boolean isLegalMove(int row, int col, int cardIndex) {
      isLegalMoveCallCount++;
      lastRow = row;
      lastCol = col;
      lastCardIndex = cardIndex;
      return isLegalMoveResult;
    }

    @Override
    public boolean playCard(int row, int col, int cardIndex) {
      playCardCallCount++;
      lastRow = row;
      lastCol = col;
      lastCardIndex = cardIndex;
      return playCardResult;
    }

    @Override
    public void pass() {
      passCalled = true;
      passCallCount++;
    }

    @Override
    public boolean hasValidMoves() {
      return false;
    }

    @Override
    public PlayerColor getWinner() {
      return winner;
    }

    @Override
    public int[] getBoardDimensions() {
      return new int[0];
    }

    @Override
    public int getRowScore(int row, PlayerColor player) {
      return 0;
    }

    @Override
    public int getPlayerScore(PlayerColor color) {
      Integer score = scores.get(color);
      return score == null ? 0 : score;
    }
  }

  /**
   * Fake GameView used to capture interactions from the controller.
   */
  private static class FakeView implements GameView {

    Features addedFeatures;
    int refreshCount = 0;
    String lastError = null;
    String lastGameOver = null;
    String lastTitle = null;
    boolean madeVisible = false;

    @Override
    public void refresh() {
      refreshCount++;
    }

    @Override
    public void makeVisible() {
      madeVisible = true;
    }

    @Override
    public void addFeatures(Features features) {
      this.addedFeatures = features;
    }

    @Override
    public void showError(String message) {
      this.lastError = message;
    }

    @Override
    public void showGameOver(String message) {
      this.lastGameOver = message;
    }

    @Override
    public void setTitle(String title) {
      this.lastTitle = title;
    }
  }

  //Constructor tests

  @Test(expected = IllegalArgumentException.class)
  public void testConstructorNullModelThrows() {
    new SanguineController(null, new FakeView(), PlayerColor.RED, false);
  }

  @Test(expected = IllegalArgumentException.class)
  public void testConstructorNullViewThrows() {
    new SanguineController(new FakeModel(), null, PlayerColor.RED, false);
  }

  @Test(expected = IllegalArgumentException.class)
  public void testConstructorNullPlayerColorThrows() {
    new SanguineController(new FakeModel(), new FakeView(), null, false);
  }

  @Test
  public void testConstructorRegistersListenerAndFeatures() {
    FakeModel model = new FakeModel();
    FakeView view = new FakeView();

    SanguineController controller =
        new SanguineController(model, view, PlayerColor.RED, false);

    assertSame("Controller should register itself as model listener",
        controller, model.addedListener);
    assertSame("Controller should register itself as view features",
        controller, view.addedFeatures);
  }

  // handleCardClick tests

  @Test
  public void testHandleCardClickIgnoredForOtherPlayer() {
    FakeModel model = new FakeModel();
    FakeView view = new FakeView();

    SanguineController controller =
        new SanguineController(model, view, PlayerColor.RED, false);

    // Make it RED's turn, so only mismatch is player
    controller.onTurnChanged(PlayerColor.RED);
    int beforeRefresh = view.refreshCount;

    controller.handleCardClick(0, PlayerColor.BLUE);

    assertEquals("Should not refresh when other player clicks",
        beforeRefresh, view.refreshCount);
  }

  @Test
  public void testHandleCardClickIgnoredWhenNotMyTurnHuman() {
    FakeModel model = new FakeModel();
    FakeView view = new FakeView();

    // isMachinePlayer = false
    SanguineController controller =
        new SanguineController(model, view, PlayerColor.RED, false);

    int beforeRefresh = view.refreshCount;
    controller.handleCardClick(0, PlayerColor.RED);

    assertEquals("Human controller should not react when it's not their turn",
        beforeRefresh, view.refreshCount);
  }

  @Test
  public void testHandleCardClickTogglesSelectionAndRefreshes() {
    FakeModel model = new FakeModel();
    FakeView view = new FakeView();

    SanguineController controller =
        new SanguineController(model, view, PlayerColor.RED, false);

    controller.onTurnChanged(PlayerColor.RED);

    int before = view.refreshCount;
    controller.handleCardClick(1, PlayerColor.RED);
    assertEquals(before + 1, view.refreshCount);

    // Clicking same card index should deselect it and refresh again
    controller.handleCardClick(1, PlayerColor.RED);
    assertEquals(before + 2, view.refreshCount);
  }

  // handleCellClick tests

  @Test
  public void testHandleCellClickIgnoredWhenNotMyTurnHuman() {
    FakeModel model = new FakeModel();
    FakeView view = new FakeView();

    SanguineController controller =
        new SanguineController(model, view, PlayerColor.RED, false);

    int before = view.refreshCount;
    controller.handleCellClick(2, 3);
    assertEquals("No refresh if it's not our turn", before, view.refreshCount);
  }

  @Test
  public void testHandleCellClickTogglesSelectionAndRefreshes() {
    FakeModel model = new FakeModel();
    FakeView view = new FakeView();

    SanguineController controller =
        new SanguineController(model, view, PlayerColor.RED, false);

    controller.onTurnChanged(PlayerColor.RED);

    int before = view.refreshCount;
    controller.handleCellClick(2, 3);
    assertEquals(before + 1, view.refreshCount);

    // Clicking same cell should deselect it (still refresh)
    controller.handleCellClick(2, 3);
    assertEquals(before + 2, view.refreshCount);
  }

  //handleConfirm tests

  @Test
  public void testHandleConfirmIgnoredWhenNotMyTurnHuman() {
    FakeModel model = new FakeModel();
    FakeView view = new FakeView();

    SanguineController controller =
        new SanguineController(model, view, PlayerColor.RED, false);

    controller.handleConfirm();
    // Just checking it doesn't crash; no state change expected
    assertNull(view.lastError);
    assertEquals(0, model.isLegalMoveCallCount);
  }

  @Test
  public void testHandleConfirmIgnoredWhenGameOver() {
    FakeModel model = new FakeModel();
    FakeView view = new FakeView();
    model.isGameOverResult = true;

    SanguineController controller =
        new SanguineController(model, view, PlayerColor.RED, false);

    controller.onTurnChanged(PlayerColor.RED);

    controller.handleCardClick(0, PlayerColor.RED);
    controller.handleCellClick(1, 1);

    int beforeLegal = model.isLegalMoveCallCount;
    controller.handleConfirm();

    assertEquals("No legal-move check when game is over",
        beforeLegal, model.isLegalMoveCallCount);
  }

  @Test
  public void testHandleConfirmNoCardSelectedShowsError() {
    FakeModel model = new FakeModel();
    FakeView view = new FakeView();

    SanguineController controller =
        new SanguineController(model, view, PlayerColor.RED, false);

    controller.onTurnChanged(PlayerColor.RED);

    controller.handleConfirm();

    assertEquals("Please select a card from your hand first.", view.lastError);
  }

  @Test
  public void testHandleConfirmCardSelectedButNoCellShowsError() {
    FakeModel model = new FakeModel();
    FakeView view = new FakeView();

    SanguineController controller =
        new SanguineController(model, view, PlayerColor.RED, false);

    controller.onTurnChanged(PlayerColor.RED);

    controller.handleCardClick(1, PlayerColor.RED);
    controller.handleConfirm();

    assertEquals("Please select a cell on the board first.", view.lastError);
  }

  @Test
  public void testHandleConfirmIllegalMoveShowsError() {
    FakeModel model = new FakeModel();
    FakeView view = new FakeView();
    model.isLegalMoveResult = false;

    SanguineController controller =
        new SanguineController(model, view, PlayerColor.RED, false);

    controller.onTurnChanged(PlayerColor.RED);

    // Select card and cell
    controller.handleCardClick(0, PlayerColor.RED);
    controller.handleCellClick(1, 1);

    controller.handleConfirm();

    assertEquals(
        "Invalid move. You must select a cell with enough of your pawns to play this card.",
        view.lastError);
    assertEquals(0, model.playCardCallCount);
  }

  @Test
  public void testHandleConfirmPlayCardFailsShowsError() {
    FakeModel model = new FakeModel();
    FakeView view = new FakeView();
    model.isLegalMoveResult = true;
    model.playCardResult = false;

    SanguineController controller =
        new SanguineController(model, view, PlayerColor.RED, false);

    controller.onTurnChanged(PlayerColor.RED);

    controller.handleCardClick(0, PlayerColor.RED);
    controller.handleCellClick(1, 1);

    controller.handleConfirm();

    assertEquals("Move failed. Please try again.", view.lastError);
    assertEquals(1, model.playCardCallCount);
  }

  @Test
  public void testHandleConfirmSuccessfulMoveClearsAndRefreshes() {
    FakeModel model = new FakeModel();
    FakeView view = new FakeView();
    model.isLegalMoveResult = true;
    model.playCardResult = true;

    SanguineController controller =
        new SanguineController(model, view, PlayerColor.RED, false);

    controller.onTurnChanged(PlayerColor.RED);

    controller.handleCardClick(0, PlayerColor.RED);
    controller.handleCellClick(2, 3);

    int beforeRefresh = view.refreshCount;
    controller.handleConfirm();
    assertEquals(beforeRefresh + 1, view.refreshCount);
    assertEquals(1, model.playCardCallCount);
    assertEquals(2, model.lastRow);
    assertEquals(3, model.lastCol);
    assertEquals(0, model.lastCardIndex);


    controller.handleConfirm();
    assertEquals("Please select a card from your hand first.", view.lastError);
  }


  // handlePass tests

  @Test
  public void testHandlePassIgnoredWhenNotMyTurnHuman() {
    FakeModel model = new FakeModel();
    FakeView view = new FakeView();

    SanguineController controller =
        new SanguineController(model, view, PlayerColor.RED, false);

    controller.handlePass();

    assertFalse(model.passCalled);
  }

  @Test
  public void testHandlePassIgnoredWhenGameOver() {
    FakeModel model = new FakeModel();
    FakeView view = new FakeView();
    model.isGameOverResult = true;

    SanguineController controller =
        new SanguineController(model, view, PlayerColor.RED, false);

    controller.onTurnChanged(PlayerColor.RED);

    controller.handlePass();
    assertFalse("Pass should not be called after game is over", model.passCalled);
  }

  @Test
  public void testHandlePassCallsModelAndRefreshes() {
    FakeModel model = new FakeModel();
    FakeView view = new FakeView();

    SanguineController controller =
        new SanguineController(model, view, PlayerColor.RED, false);

    controller.onTurnChanged(PlayerColor.RED);

    int beforeRefresh = view.refreshCount;
    controller.handlePass();

    assertTrue(model.passCalled);
    assertEquals(beforeRefresh + 1, view.refreshCount);
  }

  // onTurnChanged tests

  @Test
  public void testOnTurnChangedUpdatesTitleAndRefreshes() {
    FakeModel model = new FakeModel();
    FakeView view = new FakeView();

    SanguineController controller =
        new SanguineController(model, view, PlayerColor.RED, false);

    int before = view.refreshCount;
    controller.onTurnChanged(PlayerColor.RED);
    assertEquals(before + 1, view.refreshCount);
    assertNotNull(view.lastTitle);
    assertTrue(view.lastTitle.contains("YOUR TURN"));


    controller.onTurnChanged(PlayerColor.BLUE);
    assertNotNull(view.lastTitle);
    assertTrue(view.lastTitle.contains("Waiting"));
  }

  // onGameOver tests

  @Test
  public void testOnGameOverTieMessage() {
    FakeModel model = new FakeModel();
    model.winner = null;
    model.scores.put(PlayerColor.RED, 10);
    model.scores.put(PlayerColor.BLUE, 10);

    FakeView view = new FakeView();
    SanguineController controller =
        new SanguineController(model, view, PlayerColor.RED, false);

    controller.onGameOver();

    String expected = "Game Over! It's a tie!\n"
        + "RED score: 10\n"
        + "BLUE score: 10";

    assertEquals(expected, view.lastGameOver);
  }

  @Test
  public void testOnGameOverWinnerMessage() {
    FakeModel model = new FakeModel();
    model.winner = PlayerColor.BLUE;
    model.scores.put(PlayerColor.RED, 5);
    model.scores.put(PlayerColor.BLUE, 12);
    FakeView view = new FakeView();

    SanguineController controller =
        new SanguineController(model, view, PlayerColor.RED, false);

    controller.onGameOver();

    String expected = "Game Over! BLUE wins!\n"
        + "Winning score: 12\n"
        + "RED score: 5\n"
        + "BLUE score: 12";

    assertEquals(expected, view.lastGameOver);
  }
}
