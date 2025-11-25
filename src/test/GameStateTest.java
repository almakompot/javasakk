package test;

import chess.model.*;
import org.junit.Test;
import static org.junit.Assert.*;

public class GameStateTest {

    @Test
    public void testCheckDetection() {
        Game game = new Game();
        Board board = game.getBoard();
        board.clear();

        King whiteKing = new King(4, 7, true);
        board.setPieceAt(4, 7, whiteKing);

        // No check initially
        assertFalse(game.isInCheck(true));

        // Add attacking Rook
        board.setPieceAt(4, 0, new Rook(4, 0, false));
        assertTrue("King should be in check from Rook", game.isInCheck(true));
    }

    @Test
    public void testPinnedPieceCannotMove() {
        Game game = new Game();
        Board board = game.getBoard();
        board.clear();

        // Setup pin: Rook (Black) -> Rook (White) -> King (White)
        King whiteKing = new King(4, 7, true);
        Rook whiteRook = new Rook(4, 6, true); // Shielding king
        Rook blackRook = new Rook(4, 0, false); // Attacker

        board.setPieceAt(4, 7, whiteKing);
        board.setPieceAt(4, 6, whiteRook);
        board.setPieceAt(4, 0, blackRook);

        // Try moving white rook horizontally (exposing King)
        assertFalse("Pinned rook cannot move sideways", game.makeMove(4, 6, 5, 6));

        // Try moving white rook vertically (maintaining shield)
        assertTrue("Pinned rook can move along attack line", game.makeMove(4, 6, 4, 5));
    }

    @Test
    public void testCheckmate() {
        Game game = new Game();
        Board board = game.getBoard();
        board.clear();

        // Fool's Mate pattern (simplified)
        // White King at H1, trapped by pawns at G2, H2
        // Black Queen at H4? No, simpler setup.
        // King at 0,0. Surrounded by own pieces. Attacked by Rook.
        
        King king = new King(0, 0, true);
        board.setPieceAt(0, 0, king);
        
        // Block escape squares
        board.setPieceAt(1, 0, new Pawn(1, 0, true));
        // board.setPieceAt(0, 1, new Pawn(0, 1, true)); // REMOVED: This was blocking the check!
        board.setPieceAt(1, 1, new Pawn(1, 1, true));
        
        // Attacker
        Rook enemy = new Rook(0, 7, false);
        board.setPieceAt(0, 7, enemy); // Attacks file 0

        assertTrue("Should be Checkmate", game.isCheckmate());
        assertFalse("Should not be Stalemate", game.isStalemate());
    }

    @Test
    public void testStalemate() {
        Game game = new Game();
        Board board = game.getBoard();
        board.clear();

        // King at corner, not in check, but no moves.
        King king = new King(0, 0, true);
        board.setPieceAt(0, 0, king);
        
        // Block escape squares with enemy pieces that are defended or don't attack king
        // Actually simpler: King at H8 (7,0). Enemy King at F7 (5,1)? 
        // Let's use Rooks to box in.
        
        // King at 0,0
        // Enemy Rook at 1,7 (Attacks col 1)
        // Enemy Rook at 7,1 (Attacks row 1)
        // King is NOT in check at 0,0.
        // King cannot move to 0,1 (attacked by 7,1 rook)
        // King cannot move to 1,0 (attacked by 1,7 rook)
        // King cannot move to 1,1 (attacked by both)
        
        board.setPieceAt(1, 7, new Rook(1, 7, false));
        board.setPieceAt(7, 1, new Rook(7, 1, false));
        
        assertFalse("King not in check", game.isInCheck(true));
        assertFalse("King has no moves", game.hasLegalMoves(true));
        
        assertTrue("Should be Stalemate", game.isStalemate());
        assertFalse("Should not be Checkmate", game.isCheckmate());
    }
    
    @Test
    public void testCheckmateAvoidance() {
        Game game = new Game();
        Board board = game.getBoard();
        board.clear();

        // King in check, but can capture attacker
        King king = new King(0, 0, true);
        board.setPieceAt(0, 0, king);
        
        Rook attacker = new Rook(0, 1, false); // Adjacent check
        board.setPieceAt(0, 1, attacker);
        
        assertTrue("In Check", game.isInCheck(true));
        assertFalse("Not Checkmate (can capture)", game.isCheckmate());
        
        // Capture
        assertTrue(game.makeMove(0, 0, 0, 1));
    }
    
    @Test
    public void testCheckmateAvoidanceByBlocking() {
        Game game = new Game();
        Board board = game.getBoard();
        board.clear();

        // King in check from distance
        King king = new King(0, 0, true);
        board.setPieceAt(0, 0, king);
        
        Rook attacker = new Rook(0, 7, false); 
        board.setPieceAt(0, 7, attacker);
        
        // Ally Rook can block at 0,2
        Rook ally = new Rook(1, 2, true);
        board.setPieceAt(1, 2, ally);
        
        assertTrue("In Check", game.isInCheck(true));
        assertFalse("Not Checkmate (can block)", game.isCheckmate());
        
        // Block
        assertTrue(game.makeMove(1, 2, 0, 2));
        assertFalse("No longer in Check", game.isInCheck(true));
    }
}