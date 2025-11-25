package test;

import chess.model.*;
import org.junit.Test;
import static org.junit.Assert.*;

public class PieceMovementTest {

    // --- King Tests ---
    @Test
    public void testKingStandardMove() {
        Board board = new Board();
        King king = new King(4, 4, true);
        board.setPieceAt(4, 4, king);

        assertTrue("King should move 1 step forward", king.isValidMove(board, 4, 3));
        assertTrue("King should move 1 step diagonal", king.isValidMove(board, 5, 5));
        assertTrue("King should move 1 step sideways", king.isValidMove(board, 5, 4));
        
        assertFalse("King cannot move 2 steps", king.isValidMove(board, 4, 2));
        assertFalse("King cannot move like knight", king.isValidMove(board, 5, 2));
    }

    // --- Queen Tests ---
    @Test
    public void testQueenMovement() {
        Board board = new Board();
        Queen queen = new Queen(3, 3, true);
        board.setPieceAt(3, 3, queen);

        // Diagonal
        assertTrue(queen.isValidMove(board, 0, 0));
        assertTrue(queen.isValidMove(board, 6, 6));
        
        // Straight
        assertTrue(queen.isValidMove(board, 3, 7));
        assertTrue(queen.isValidMove(board, 7, 3));
        
        // Invalid
        assertFalse(queen.isValidMove(board, 4, 5)); // Knight move
    }

    @Test
    public void testQueenBlocked() {
        Board board = new Board();
        Queen queen = new Queen(0, 0, true);
        board.setPieceAt(0, 0, queen);
        board.setPieceAt(0, 2, new Pawn(0, 2, true));

        assertFalse("Queen blocked vertically", queen.isValidMove(board, 0, 3));
        assertTrue("Queen moves up to block", queen.isValidMove(board, 0, 1));
    }

    // --- Bishop Tests ---
    @Test
    public void testBishopMovement() {
        Board board = new Board();
        Bishop bishop = new Bishop(2, 0, true);
        board.setPieceAt(2, 0, bishop);

        assertTrue(bishop.isValidMove(board, 0, 2));
        assertTrue(bishop.isValidMove(board, 4, 2));
        
        assertFalse("Bishop cannot move straight", bishop.isValidMove(board, 2, 1));
    }

    // --- Knight Tests ---
    @Test
    public void testKnightMovement() {
        Board board = new Board();
        Knight knight = new Knight(3, 3, true);
        board.setPieceAt(3, 3, knight);

        // All 8 L-shapes
        assertTrue(knight.isValidMove(board, 2, 1));
        assertTrue(knight.isValidMove(board, 4, 1));
        assertTrue(knight.isValidMove(board, 5, 2));
        assertTrue(knight.isValidMove(board, 5, 4));
        assertTrue(knight.isValidMove(board, 4, 5));
        assertTrue(knight.isValidMove(board, 2, 5));
        assertTrue(knight.isValidMove(board, 1, 4));
        assertTrue(knight.isValidMove(board, 1, 2));
        
        assertFalse("Knight cannot move straight", knight.isValidMove(board, 3, 4));
        assertFalse("Knight cannot move diagonal", knight.isValidMove(board, 4, 4));
    }

    @Test
    public void testKnightJumping() {
        Board board = new Board();
        Knight knight = new Knight(0, 0, true);
        board.setPieceAt(0, 0, knight);
        
        // Surround with pawns
        board.setPieceAt(0, 1, new Pawn(0, 1, true));
        board.setPieceAt(1, 0, new Pawn(1, 0, true));
        board.setPieceAt(1, 1, new Pawn(1, 1, true));
        
        assertTrue("Knight should jump over pieces", knight.isValidMove(board, 1, 2));
    }

    // --- Rook Tests ---
    @Test
    public void testRookMovement() {
        Board board = new Board();
        Rook rook = new Rook(0, 0, true);
        board.setPieceAt(0, 0, rook);

        assertTrue(rook.isValidMove(board, 0, 7));
        assertTrue(rook.isValidMove(board, 7, 0));
        
        assertFalse("Rook cannot move diagonal", rook.isValidMove(board, 1, 1));
    }

    // --- Pawn Tests ---
    @Test
    public void testPawnBasicMovement() {
        Board board = new Board();
        // White Pawn at (1, 6) moving up to (1, 5)
        Pawn whitePawn = new Pawn(1, 6, true);
        board.setPieceAt(1, 6, whitePawn);

        assertTrue("White Pawn moves forward", whitePawn.isValidMove(board, 1, 5));
        assertTrue("White Pawn moves double forward from start", whitePawn.isValidMove(board, 1, 4));
        assertFalse("White Pawn cannot move backwards", whitePawn.isValidMove(board, 1, 7));
        
        // Black Pawn at (1, 1) moving down to (1, 2)
        Pawn blackPawn = new Pawn(1, 1, false);
        board.setPieceAt(1, 1, blackPawn);
        
        assertTrue("Black Pawn moves forward", blackPawn.isValidMove(board, 1, 2));
        assertTrue("Black Pawn moves double forward from start", blackPawn.isValidMove(board, 1, 3));
        assertFalse("Black Pawn cannot move backwards", blackPawn.isValidMove(board, 1, 0));
    }

    @Test
    public void testPawnCapture() {
        Board board = new Board();
        Pawn whitePawn = new Pawn(4, 4, true);
        board.setPieceAt(4, 4, whitePawn);
        
        // Enemy piece diagonal
        board.setPieceAt(3, 3, new Pawn(3, 3, false)); // Top-Left relative to white pawn moving UP (-1 y)
        // Wait, White moves Y-1. So (4,4) -> (3,3) is X-1, Y-1. That is diagonal up-left.
        assertTrue("Pawn captures diagonal", whitePawn.isValidMove(board, 3, 3));
        
        // Enemy piece straight ahead (blocking)
        board.setPieceAt(4, 3, new Pawn(4, 3, false));
        assertFalse("Pawn cannot move forward if blocked", whitePawn.isValidMove(board, 4, 3));
        
        // Empty diagonal (cannot move unless en passant)
        assertFalse("Pawn cannot move diagonal without capture", whitePawn.isValidMove(board, 5, 3));
    }
}