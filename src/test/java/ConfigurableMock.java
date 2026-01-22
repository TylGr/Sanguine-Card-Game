
import java.util.List;
import sanguine.model.Card;
import sanguine.model.Cell;
import sanguine.model.PlayerColor;
import sanguine.model.ReadonlySanguineModel;
import sanguine.model.SanguineModel;

/**
 * Mock that can be configured to return specific values for testing.
 * Used to force strategies into specific situations.
 */
public class ConfigurableMock implements ReadonlySanguineModel {
  private ReadonlySanguineModel delegate;
  private Integer forcedRowScore = null;
  private PlayerColor forcedRowScorePlayer = null;
  private Integer forcedRowScoreRow = null;
  private Boolean forcedLegalityResult = null;
  private Integer forcedLegalityRow = null;
  private Integer forcedLegalityCol = null;

  /**
   * Constructs a ConfigurableMock for the Sanguine model.
   *
   * @param model sanguinemodel used for mock behaviour
   */
  public ConfigurableMock(SanguineModel model) {
  }

  /**
   * Forces getRowScore to return a specific value for a specific row and player.
   */
  public void forceRowScore(int row, PlayerColor player, int score) {
    this.forcedRowScoreRow = row;
    this.forcedRowScorePlayer = player;
    this.forcedRowScore = score;
  }

  /**
   * Forces isLegalMove to return a specific value for a specific coordinate.
   */
  public void forceLegality(int row, int col, boolean legal) {
    this.forcedLegalityRow = row;
    this.forcedLegalityCol = col;
    this.forcedLegalityResult = legal;
  }

  /**
   * Clears all forced values.
   */
  public void clearForced() {
    forcedRowScore = null;
    forcedRowScorePlayer = null;
    forcedRowScoreRow = null;
    forcedLegalityResult = null;
    forcedLegalityRow = null;
    forcedLegalityCol = null;
  }

  @Override
  public int getRowScore(int row, PlayerColor player) {
    if (forcedRowScore != null && row == forcedRowScoreRow && player == forcedRowScorePlayer) {
      return forcedRowScore;
    }
    return delegate.getRowScore(row, player);
  }

  @Override
  public boolean isLegalMove(int row, int col, int cardIndex) {
    if (forcedLegalityResult != null && row == forcedLegalityRow && col == forcedLegalityCol) {
      return forcedLegalityResult;
    }
    return delegate.isLegalMove(row, col, cardIndex);
  }

  @Override
  public boolean hasValidMoves() {
    return false;
  }

  @Override
  public boolean isGameOver() {
    return delegate.isGameOver();
  }

  @Override
  public Cell[][] getBoard() {
    return delegate.getBoard();
  }

  @Override
  public String getScoreSummary() {
    return delegate.getScoreSummary();
  }

  @Override
  public PlayerColor getCurrentPlayer() {
    return delegate.getCurrentPlayer();
  }

  @Override
  public List<Card> getCurrentPlayerHand() {
    return delegate.getCurrentPlayerHand();
  }

  @Override
  public int getCurrentPlayerDeckSize() {
    return delegate.getCurrentPlayerDeckSize();
  }

  @Override
  public int getPlayerScore(PlayerColor player) {
    return delegate.getPlayerScore(player);
  }

  @Override
  public PlayerColor getWinner() {
    return delegate.getWinner();
  }

  @Override
  public int[] getBoardDimensions() {
    return delegate.getBoardDimensions();
  }
}