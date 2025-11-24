# Java Chess Game

A simple Chess game implementation in Java using Swing for the GUI.

## Project Structure

The project follows the MVC (Model-View-Controller) pattern:

- **src/chess/model**: Contains the game logic and data structures.
  - `Game`: Manages the game state, turns, and move validation.
  - `Board`: Represents the chess board and piece placement.
  - `Piece` and subclasses (King, Queen, Rook, Bishop, Knight, Pawn): Define piece behavior and movement rules.
- **src/chess/view**: Contains the GUI components.
  - `ChessFrame`: The main window of the application.
  - `BoardPanel`: Renders the chess board and handles user input.
  - `HistoryPanel`: Displays the history of moves.
- **src/chess/controller**:
  - `GameController`: Bridges the model and view.

## Features

- Standard chess rules and piece movements.
- Turn-based gameplay.
- Move validation (including check detection).
- Move history tracking.
- GUI interface.

## How to Run

Compile the source code and run the `ChessFrame` (assuming it contains the main method, or check for the entry point).

```bash
javac src/chess/**/*.java
java -cp src chess.view.ChessFrame
```
*(Note: You may need to adjust the classpath depending on your setup)*

## Recent Updates

- **Fixed Critical Bug in Check Detection**: Resolved an issue where a player could make a move that left their King in check (specifically in "revealed check" scenarios). The game now correctly validates that any move made must not result in the current player's King being under attack.