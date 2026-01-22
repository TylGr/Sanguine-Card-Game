# Overview 
Sanguine is a turn based card game where each player plays cards that influence the board and their subsequent plays
Each player has a deck of cards with influence patterns that affect how teh board looks. When a card is played, it 
places pawns on teh board corresponding to its influence pattern, so that the player can play cards next turn. 
Basic knowledge of the game is needed in order to play, however it is fairly easy to learn by playing. 

The code is laid out in the model-view-control pattern to keep things separate and able ot change in the future without 
breaking everything. The model is the main completed part of this code, where the board can be any size as long as it 
fits the validation rules, the amount of columns must be greater than 1 and odd, however the rows just must be greater 
than one. Cards must just follow the format specified. 

# Quick Start - Command Line

Run the game with the following command:
```bash
 java -jar  f25-hw07-groups-group-Tyler-Ignacio.jar 
```

**Arguments:**
- `rows` - Number of rows on the board (positive integer)
- `cols` - Number of columns on the board (odd integer > 1)
- `red-deck` - Path to Red player's deck configuration file
- `blue-deck` - Path to Blue player's deck configuration file
- `red-player` - Red player type: `human`, `strategy1`, `strategy2`
- `blue-player` - Blue player type: `human`, `strategy1`, `strategy2`

**Player Types:**
- `human` - Human player (mouse and keyboard control)
- `strategy1` - AI using FillFirst strategy (plays first available card in first available position)
- `strategy2` - AI using MaximizeRowScore strategy (tries to win rows by score)

**Example:**
```bash
 java -jar  f25-hw07-groups-group-Tyler-Ignacio.jar 5 11 docs/red.config docs/blue.config human strategy1
```

 # Key Components
  ### Model
  - The SanguineModel interface and its implementation SanguineModelImpl is the core game rules. 
  This component orchestrates player turns, validates moves, applies card influence effects, and determines game 
  outcomes. It acts as the central authority for all game state changes and rule enforcement.
  ### File
  - The DeckReader is driven by external configuration files to populate the game with cards. 
  This component translates human-readable deck configurations into playable card objects, enabling easy customization 
  and testing of different game setups.

  ### Controller
- `SanguineController`: Coordinates between model, view, and player
  - Listens to view events (card clicks, cell clicks, confirm, pass)
  - Listens to model events (turn changes, game over)
  - Validates moves before sending them to the model
  - Handles both human and AI players
  - Updates window title to show turn status

### Players
- `HumanPlayer`: Represents a human player (uses view for input)
- `MachinePlayer`: Represents an AI player (uses strategy to choose moves)
  - Automatically computes and executes moves when it's their turn
  - Can use different strategies for different play styles

### Textual View
- A simple view that shows _ for empty cells , an integer of 1, 2, or 3 for the number of pawns on the board, 
R for a card owned by the red player , and B for a card owned by the blue player. 

### GUI
- shows the deck, board and scores as images that are much more informative than the textual view

- EX:   
`2 RR__3 0`   
`0 2__1B 1`  
`0 11_1B 3`

#  Key Subcomponents
### Game Entities

- SanguineModel: Central game coordinator that manages turns, validates moves, and applies game rules
- Board: Represents the rectangular playing field consisting of cells arranged in rows and columns
- Player: Represents each participant with their color, deck, and hand of cards
- Cell: Individual board positions that can contain pawns, cards, or be empty
- Card/BasicCard: Game pieces with names, costs, values, and 5x5 influence grids

### Game Data

- Deck: Ordered collection of cards that players draw from during gameplay
- PlayerColor: Enumeration defining the two player types (RED/BLUE)
- DeckReader: Utility for parsing deck configuration files into playable decks

# Package Structure
- src/main/java/sanguine/
    - /model -> Core game logic and data structures
      - SanguineModel.java -> Interface that contains just the mutation methods
      - SanguineModelImpl.java  -> Game logic implementation  
      - Board.java -> Game board representation
      - Player.java -> Player state management 
      - Card.java -> Card interface
      - BasicCard.java -> Standard card implementation
      - Cell.java -> Individual board cell  
      - Deck.java -> Card collection for players  
      - PlayerColor.java -> Player color enumeration
      - ReadOnlySanguineModel.java -> Contains just the observation methids
    - /controller -> talks to the model and the view to actually play the game
      - StubController.java -> Stub right now that just prints information
      - DeckReader.java -> Configuration file parser 
    - /view -> how the client sees the game
      - BoardPanel.java -> Lays out the board
      - Features.java -> features of each panel
      - HandPanel.java -> Lays out the players hand
      - IGameView.java -> Interface for pubsub
      - SanguineFrameView.java  -> Frame 
      - TextualView.java -> Text view from assingment 5
    - /strategies
      - FillFirstStrategy.java -> Fills the first available spot with the first available card
      - MaximizeRowScoreStrategy.java -> Tries to take over a row score
      - Move -> Class that just defines moves as cardIndex row and col so strategies just tell the controller what to do 
      - SanguineStrategy -> Interface 

  - Sanguine.java    # Main class demonstrating functionality 
  - SanguineView.java # starts a GUI view game of sanguine

  # Changes for Part 2
  - We actually had all the methods necessary but some where implemented as private helpers so I just made them public and added them to the interface
  - These were canPlaceCard() and getRowScore()

  # Changes for Part 3
- Added **ModelFeatures** interface for model event notifications
  - `onTurnChanged(PlayerColor)` - notifies when active player changes
  - `onGameOver()` - notifies when game ends
- Added listener support to model via `addModelListener()` and `startGame()`
- Created **SanguineController** class
  - Implements both `Features` and `ModelFeatures` interfaces
  - Coordinates between model, view, and player
  - Validates moves before sending to model
  - Tracks selections (card and cell) before confirmation
  - Updates view state based on turn changes
  - Displays game over messages with scores
- Created **Player implementations**
  - `HumanPlayer`: Uses view for input (placeholder implementation)
  - `MachinePlayer`: Uses strategy to automatically compute moves
- Updated **SanguineModel** implementation
  - Added `gameOver` flag to properly track game completion
  - Calls `notifyGameOver()` when both players pass
  - Calls `notifyTurnChanged()` after each turn switch
- Updated **View interfaces and implementations**
  - Added `showError()` method to display error messages
  - Added `showGameOver()` method to display game results
  - Added `setTitle()` method to update window titles
  - `HandPanel` now takes player color and only shows cards during that player's turn
  - Window titles show turn status: "(YOUR TURN)" or "(Waiting...)"
- Created **SanguineGame** main class
  - Parses command-line arguments for game configuration
  - Creates two views (one per player) positioned side-by-side
  - Creates appropriate player types (human or AI)
  - Wires controllers to both model and view
  - Supports any combination of human and AI players
- Added `hasValidMoves()` to `ReadonlySanguineModel` interface for AI players
- Fixed game over detection to use explicit flag instead of checking conditions


  ## Controller stuff
  - enter is to confirm a move
  - p is to pass