package test;

import chess.model.*;
import org.junit.Test;
import static org.junit.Assert.*;

public class SpecialRulesTest {

    @Test
    public void testEnPassantWhite() {
        Board board = new Board();
        
        // 1. Setup: White pawn at (3, 3), Black pawn at (4, 1)
        Pawn whitePawn = new Pawn(3, 3, true); // Row 3 (0-based from top? No, Row 0 is top, 7 is bottom)
        // White pawns start at row 6. Moving up decreases Y.
        // So row 3 is correct for "has moved forward 3 steps".
        
        // Setup Black pawn at start pos to do double jump
        Pawn blackPawn = new Pawn(4, 1, false); 
        
        board.setPieceAt(3, 3, whitePawn);
        board.setPieceAt(4, 1, blackPawn);
        
        // 2. Black pawn moves double step (4,1 -> 4,3) landing next to white pawn
        // We need to simulate this via Game or manually setting last move
        board.setPieceAt(4, 3, blackPawn);
        board.removePieceAt(4, 1);
        Move lastMove = new Move(4, 1, 4, 3, null);
        board.setLastMove(lastMove);
        
        // 3. White pawn should be able to capture en passant to (4, 2)
        assertTrue("White should be able to capture en passant", 
                   whitePawn.isValidMove(board, 4, 2));
    }

    @Test
    public void testEnPassantBlack() {
        Board board = new Board();
        
        // Black pawn at (4, 4)
        Pawn blackPawn = new Pawn(4, 4, false);
        board.setPieceAt(4, 4, blackPawn);
        
        // White pawn moves double step from (3, 6) to (3, 4)
        Pawn whitePawn = new Pawn(3, 6, true);
        board.setPieceAt(3, 6, whitePawn);
        
        // Move white pawn
        board.setPieceAt(3, 4, whitePawn);
        board.removePieceAt(3, 6);
        Move lastMove = new Move(3, 6, 3, 4, null);
        board.setLastMove(lastMove);
        
        // Black pawn should capture to (3, 5)
        // Black moves down (+1 Y). Diagonal capture from (4,4) to (3,5).
        assertTrue("Black should be able to capture en passant", 
                   blackPawn.isValidMove(board, 3, 5));
    }

    @Test
    public void testEnPassantExpired() {
        Board board = new Board();
        
        Pawn whitePawn = new Pawn(3, 3, true);
        Pawn blackPawn = new Pawn(4, 3, false); // Already moved
        
        board.setPieceAt(3, 3, whitePawn);
        board.setPieceAt(4, 3, blackPawn);
        
        // Last move was NOT the double step of the black pawn adjacent
        // Maybe it was some other move
        Move lastMove = new Move(0, 0, 0, 1, null);
        board.setLastMove(lastMove);
        
        assertFalse("En Passant should only be valid immediately after double step", 
                    whitePawn.isValidMove(board, 4, 2));
    }

    @Test
    public void testEnPassantWhiteG5H5() {
        Board board = new Board();
        
        // 1. Setup: White pawn at G5 (6, 3)
        // Rank 5 corresponds to index 3 (since 0 is top/Rank 8, 7 is bottom/Rank 1)
        // G is index 6
        Pawn whitePawn = new Pawn(6, 3, true);
        board.setPieceAt(6, 3, whitePawn);
        
        // 2. Black pawn just moved double step to H5 (7, 3)
        // Origin was H7 (7, 1)
        Pawn blackPawn = new Pawn(7, 3, false);
        board.setPieceAt(7, 3, blackPawn);
        
        // Set the last move to represent the black pawn's double step
        Move lastMove = new Move(7, 1, 7, 3, null);
        board.setLastMove(lastMove);
        
        // 3. White pawn captures en passant to H6 (7, 2)
        // Moving to H6 means x=7, y=2 (since white moves up, decreasing y index)
        assertTrue("White pawn at G5 should be able to capture en passant to H6",
                   whitePawn.isValidMove(board, 7, 2));
    }

    @Test
    public void testEnPassantRealGameScenario() {
        Game game = new Game();
        
        // 1. White: g2 -> g4 (6,6 -> 6,4)
        assertTrue(game.makeMove(6, 6, 6, 4));
        
        // 2. Black: a7 -> a6 (0,1 -> 0,2) - waiting move
        assertTrue(game.makeMove(0, 1, 0, 2));
        
        // 3. White: g4 -> g5 (6,4 -> 6,3)
        assertTrue(game.makeMove(6, 4, 6, 3));
        
        // 4. Black: h7 -> h5 (7,1 -> 7,3) - Double step
        assertTrue(game.makeMove(7, 1, 7, 3));
        
        // Check if last move is recorded correctly
        Move last = game.getBoard().getLastMove();
        assertEquals(7, last.getStartX());
        assertEquals(1, last.getStartY());
        assertEquals(7, last.getEndX());
        assertEquals(3, last.getEndY());
        
        // 5. White attempts En Passant: g5 -> h6 (6,3 -> 7,2)
        // Note: White moves UP (decreasing Y). Target is (7, 2).
        assertTrue("En Passant move should be valid", game.makeMove(6, 3, 7, 2));
        
        // Verify capture
        assertNull(game.getBoard().getPieceAt(7, 3)); // Black pawn should be gone
        assertNotNull(game.getBoard().getPieceAt(7, 2)); // White pawn should be there
    }

    @Test
    public void testEnPassantConditionDetails() {
        Board board = new Board();
        Pawn whitePawn = new Pawn(6, 3, true); // G5
        Pawn blackPawn = new Pawn(7, 3, false); // H5
        
        board.setPieceAt(6, 3, whitePawn);
        board.setPieceAt(7, 3, blackPawn);
        
        Move lastMove = new Move(7, 1, 7, 3, null);
        board.setLastMove(lastMove);
        
        // Debugging preconditions for isValidMove
        Piece lastMovedPiece = board.getPieceAt(lastMove.getEndX(), lastMove.getEndY());
        assertNotNull("Last moved piece should be found at dest", lastMovedPiece);
        assertEquals("Last moved piece should be Pawn", "Pawn", lastMovedPiece.getType());
        assertEquals("Double step should be 2", 2, Math.abs(lastMove.getStartY() - lastMove.getEndY()));
        assertEquals("End X should match target file", 7, lastMove.getEndX());
        assertEquals("End Y should match current rank", 3, lastMove.getEndY());
        
        assertTrue("isValidMove should return true", whitePawn.isValidMove(board, 7, 2));
    }

    @Test
    public void testEnPassantLeftEdgeSequence() {
        Game game = new Game();
        
        // 1. White a2 -> a4 (0,6 -> 0,4)
        assertTrue("Move 1 White", game.makeMove(0, 6, 0, 4));
        
        // 2. Black a7 -> a6 (0,1 -> 0,2)
        assertTrue("Move 1 Black", game.makeMove(0, 1, 0, 2));
        
        // 3. White a4 -> a5 (0,4 -> 0,3)
        assertTrue("Move 2 White", game.makeMove(0, 4, 0, 3));
        
        // 4. Black b7 -> b5 (1,1 -> 1,3) - Double step adjacent to a5
        assertTrue("Move 2 Black", game.makeMove(1, 1, 1, 3));
        
        // 5. White attempts En Passant: a5 -> b6 (0,3 -> 1,2)
        // Target is x=1, y=2
        assertTrue("En Passant a5->b6 should be valid", game.makeMove(0, 3, 1, 2));
        
        // Verify capture
        assertNull("Black pawn at b5 should be gone", game.getBoard().getPieceAt(1, 3));
        assertNotNull("White pawn should be at b6", game.getBoard().getPieceAt(1, 2));
    }

    @Test
    public void testEnPassantExactScreenshotScenario() {
        Game game = new Game();
        
        // 1. White: g2 -> g4
        assertTrue(game.makeMove(6, 6, 6, 4));
        
        // 1. Black: g7 -> g6
        assertTrue(game.makeMove(6, 1, 6, 2));
        
        // 2. White: g4 -> g5
        assertTrue(game.makeMove(6, 4, 6, 3));
        
        // 2. Black: h7 -> h5
        assertTrue(game.makeMove(7, 1, 7, 3));
        
        // Verify board state
        Board board = game.getBoard();
        // White Pawn at G5 (6, 3)
        Piece whitePawn = board.getPieceAt(6, 3);
        assertNotNull(whitePawn);
        assertEquals("Pawn", whitePawn.getType());
        assertTrue(whitePawn.isWhite());
        
        // Black Pawn at H5 (7, 3)
        Piece blackPawnH5 = board.getPieceAt(7, 3);
        assertNotNull(blackPawnH5);
        assertEquals("Pawn", blackPawnH5.getType());
        assertFalse(blackPawnH5.isWhite());
        
        // Black Pawn at G6 (6, 2)
        Piece blackPawnG6 = board.getPieceAt(6, 2);
        assertNotNull(blackPawnG6);
        assertEquals("Pawn", blackPawnG6.getType());
        assertFalse(blackPawnG6.isWhite());
        
        // Verify Last Move is H7 -> H5
        Move lastMove = board.getLastMove();
        assertEquals(7, lastMove.getStartX()); // H
        assertEquals(1, lastMove.getStartY()); // 7
        assertEquals(7, lastMove.getEndX());   // H
        assertEquals(3, lastMove.getEndY());   // 5
        
        // 3. White attempts En Passant: g5 -> h6 (6, 3 -> 7, 2)
        assertTrue("En Passant should be valid in screenshot scenario",
                   game.makeMove(6, 3, 7, 2));
    }
}