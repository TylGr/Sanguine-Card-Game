
import java.util.ArrayList;
import java.util.List;
import sanguine.model.Card;
import sanguine.model.Cell;
import sanguine.model.PlayerColor;
import sanguine.model.ReadonlySanguineModel;

/**
 * Mock that records which coordinates were inspected by a strategy.
 * Used to verify strategies check locations in the correct order.
 */
public class CoordinateTranscriptMock implements ReadonlySanguineModel {
  private final ReadonlySanguineModel delegate;
  private final List<String> transcript;

  /**
   * Constructor.
   *
   * @param delegate underlying ReadonlySanguineModel
   */
  public CoordinateTranscriptMock(ReadonlySanguineModel delegate) {
    this.delegate = delegate;
    this.transcript = new ArrayList<>();
  }

  /**
   * Gets the transcript of all coordinates checked.
   */
  public List<String> getTranscript() {
    return new ArrayList<>(transcript);
  }

  /**
   * Clears the transcript.
   */
  public void clearTranscript() {
    transcript.clear();
  }

  @Override
  public boolean isLegalMove(int row, int col, int cardIndex) {
    // Record this coordinate was checked
    transcript.add("isLegalMove(row=" + row + ", col=" + col + ", cardIndex=" + cardIndex + ")");
    return delegate.isLegalMove(row, col, cardIndex);
  }

  @Override
  public boolean hasValidMoves() {
    return false;
  }

  @Override
  public int getRowScore(int row, PlayerColor player) {
    // Record this row was scored
    transcript.add("getRowScore(row=" + row + ", player=" + player + ")");
    return delegate.getRowScore(row, player);
  }

  // Delegate all other methods without recording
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