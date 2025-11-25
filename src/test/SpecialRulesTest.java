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
}