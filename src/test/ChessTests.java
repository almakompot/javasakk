package test;

import chess.model.*;
import org.junit.Test;
import static org.junit.Assert.*;

public class ChessTests {

    // --- Board Tests ---

    @Test
    public void testBoardInitialization() {
        Board board = new Board();
        assertNull(board.getPieceAt(0, 0)); // Should be empty initially
    }

    @Test
    public void testSetAndGetPiece() {
        Board board = new Board();
        Piece rook = new Rook(0, 0, true);
        board.setPieceAt(0, 0, rook);
        assertEquals(rook, board.getPieceAt(0, 0));
    }

    @Test
    public void testRemovePiece() {
        Board board = new Board();
        Piece rook = new Rook(0, 0, true);
        board.setPieceAt(0, 0, rook);
        Piece removed = board.removePieceAt(0, 0);
        assertEquals(rook, removed);
        assertNull(board.getPieceAt(0, 0));
    }

    @Test
    public void testPathClear() {
        Board board = new Board();
        // 0,0 to 0,3. Path is 0,1 and 0,2.
        assertTrue(board.isPathClear(0, 0, 0, 3));
        
        board.setPieceAt(0, 1, new Pawn(0, 1, true));
        assertFalse(board.isPathClear(0, 0, 0, 3));
    }

    // --- Piece Tests (Pawn & Rook) ---

    @Test
    public void testPawnMoveForward() {
        Board board = new Board();
        Pawn pawn = new Pawn(0, 6, true); // White pawn at start
        board.setPieceAt(0, 6, pawn);
        
        // Move forward 1
        assertTrue(pawn.isValidMove(board, 0, 5));
        
        // Move forward 2 (initial)
        assertTrue(pawn.isValidMove(board, 0, 4));
        
        // Move sideways (invalid)
        assertFalse(pawn.isValidMove(board, 1, 6));
    }

    @Test
    public void testPawnCapture() {
        Board board = new Board();
        Pawn whitePawn = new Pawn(0, 6, true);
        Pawn blackPawn = new Pawn(1, 5, false);
        board.setPieceAt(0, 6, whitePawn);
        board.setPieceAt(1, 5, blackPawn);
        
        // Capture diagonal
        assertTrue(whitePawn.isValidMove(board, 1, 5));
    }
    
    @Test
    public void testRookMove() {
        Board board = new Board();
        Rook rook = new Rook(4, 4, true);
        board.setPieceAt(4, 4, rook);
        
        // Valid moves
        assertTrue(rook.isValidMove(board, 4, 0)); // Vertical
        assertTrue(rook.isValidMove(board, 7, 4)); // Horizontal
        
        // Invalid move (diagonal)
        assertFalse(rook.isValidMove(board, 5, 5));
    }

    // --- Game Tests ---

    @Test
    public void testGameTurnSwitch() {
        Game game = new Game();
        assertTrue(game.isWhiteTurn());
        
        // Move white pawn
        game.makeMove(0, 6, 0, 5);
        
        assertFalse(game.isWhiteTurn());
    }

    @Test
    public void testMoveHistoryTracking() {
        Game game = new Game();
        game.makeMove(0, 6, 0, 5);
        
        assertEquals(1, game.getMoveHistory().size());
        Move lastMove = game.getMoveHistory().peek();
        assertEquals(0, lastMove.getStartX());
        assertEquals(6, lastMove.getStartY());
    }

    @Test
    public void testInvalidTurnMove() {
        Game game = new Game();
        // Try moving black piece first
        boolean success = game.makeMove(0, 1, 0, 2);
        assertFalse(success);
    }
}