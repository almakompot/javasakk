# Java Chess Game

A simple chess game implementation in Java.

## Project Structure

- `src/chess/model`: Game logic and data structures (Board, Piece, Game, etc.)
- `src/chess/view`: GUI components (ChessFrame, BoardPanel)
- `src/chess/controller`: Game controller
- `src/chess/util`: Utility classes
- `src/test`: Unit tests

## Testing

This project uses JUnit 4 for unit testing. The necessary libraries are included in the `lib` directory.

### Prerequisites

- Java Development Kit (JDK) installed
- JUnit 4.13.2 and Hamcrest Core 1.3 (included in `lib/`)

### Running Tests

To run the tests, open a terminal in the project root directory.

**1. Compile the tests:**

```bash
javac -cp "lib/junit-4.13.2.jar;lib/hamcrest-core-1.3.jar;src" -d bin src/test/ChessTests.java src/chess/model/*.java
```

**2. Run the tests:**

```bash
java -cp "lib/junit-4.13.2.jar;lib/hamcrest-core-1.3.jar;bin" org.junit.runner.JUnitCore test.ChessTests