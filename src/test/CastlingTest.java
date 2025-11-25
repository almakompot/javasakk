package test;

import chess.model.*;
import org.junit.Test;
import static org.junit.Assert.*;

public class CastlingTest {

    @Test
    public void testWhiteKingsideCastling() {
        Game game = new Game();
        Board board = game.getBoard();
        board.clear();

        King king = new King(4, 7, true);
        Rook rook = new Rook(7, 7, true);
        board.setPieceAt(4, 7, king);
        board.setPieceAt(7, 7, rook);

        // Castling move
        assertTrue("White Kingside castling should be valid", game.makeMove(4, 7, 6, 7));
        
        // Verify positions
        assertEquals("King should be at G1", king, board.getPieceAt(6, 7));
        assertEquals("Rook should be at F1", rook, board.getPieceAt(5, 7));
    }

    @Test
    public void testWhiteQueensideCastling() {
        Game game = new Game();
        Board board = game.getBoard();
        board.clear();

        King king = new King(4, 7, true);
        Rook rook = new Rook(0, 7, true);
        board.setPieceAt(4, 7, king);
        board.setPieceAt(0, 7, rook);

        // Castling move
        assertTrue("White Queenside castling should be valid", game.makeMove(4, 7, 2, 7));
        
        // Verify positions
        assertEquals("King should be at C1", king, board.getPieceAt(2, 7));
        assertEquals("Rook should be at D1", rook, board.getPieceAt(3, 7));
    }

    @Test
    public void testBlackKingsideCastling() {
        Game game = new Game();
        Board board = game.getBoard();
        board.clear();
        
        // Set turn to Black
        game.makeMove(0,0, 0,0); // Invalid move to init maybe? No, easier to just toggle turn if exposed or use fake move.
        // Actually game starts White. 
        // We can override isWhiteTurn via reflection or just make a dummy move.
        // Let's setup a dummy white piece and move it.
        board.setPieceAt(0, 5, new Pawn(0, 5, true));
        game.makeMove(0, 5, 0, 4);

        King king = new King(4, 0, false);
        Rook rook = new Rook(7, 0, false);
        board.setPieceAt(4, 0, king);
        board.setPieceAt(7, 0, rook);

        // Castling move
        assertTrue("Black Kingside castling should be valid", game.makeMove(4, 0, 6, 0));
        
        // Verify positions
        assertEquals("King should be at G8", king, board.getPieceAt(6, 0));
        assertEquals("Rook should be at F8", rook, board.getPieceAt(5, 0));
    }

    @Test
    public void testCastlingBlocked() {
        Game game = new Game();
        Board board = game.getBoard();
        board.clear();

        King king = new King(4, 7, true);
        Rook rook = new Rook(7, 7, true);
        board.setPieceAt(4, 7, king);
        board.setPieceAt(7, 7, rook);
        
        // Blocker
        board.setPieceAt(5, 7, new Bishop(5, 7, true));

        assertFalse("Castling blocked by piece", game.makeMove(4, 7, 6, 7));
    }

    @Test
    public void testCastlingThroughCheck() {
        Game game = new Game();
        Board board = game.getBoard();
        board.clear();

        King king = new King(4, 7, true);
        Rook rook = new Rook(7, 7, true);
        board.setPieceAt(4, 7, king);
        board.setPieceAt(7, 7, rook);
        
        // Black Rook attacking F1 (the square King crosses)
        board.setPieceAt(5, 0, new Rook(5, 0, false)); // Column 5 is F. 
        // (0=A, 1=B, 2=C, 3=D, 4=E, 5=F, 6=G, 7=H)
        
        assertFalse("Cannot castle through check", game.makeMove(4, 7, 6, 7));
    }
    
    @Test
    public void testCastlingOutOfCheck() {
        Game game = new Game();
        Board board = game.getBoard();
        board.clear();

        King king = new King(4, 7, true);
        Rook rook = new Rook(7, 7, true);
        board.setPieceAt(4, 7, king);
        board.setPieceAt(7, 7, rook);
        
        // Black Rook attacking E1 (King's current square)
        board.setPieceAt(4, 0, new Rook(4, 0, false)); 
        
        assertFalse("Cannot castle out of check", game.makeMove(4, 7, 6, 7));
    }
    
    @Test
    public void testCastlingIntoCheck() {
        Game game = new Game();
        Board board = game.getBoard();
        board.clear();

        King king = new King(4, 7, true);
        Rook rook = new Rook(7, 7, true);
        board.setPieceAt(4, 7, king);
        board.setPieceAt(7, 7, rook);
        
        // Black Rook attacking G1 (King's dest square)
        board.setPieceAt(6, 0, new Rook(6, 0, false)); 
        
        assertFalse("Cannot castle into check", game.makeMove(4, 7, 6, 7));
    }

    @Test
    public void testCastlingRightsLostMovingKing() {
        Game game = new Game();
        Board board = game.getBoard();
        board.clear();

        King king = new King(4, 7, true);
        Rook rook = new Rook(7, 7, true);
        board.setPieceAt(4, 7, king);
        board.setPieceAt(7, 7, rook);

        // Move King then move back
        game.makeMove(4, 7, 4, 6);
        
        // Dummy black move
        board.setPieceAt(0, 1, new Pawn(0, 1, false));
        game.makeMove(0, 1, 0, 2);
        
        game.makeMove(4, 6, 4, 7);

        // Dummy black move
        game.makeMove(0, 2, 0, 3);

        // Try castling
        assertFalse("Castling lost after king move", game.makeMove(4, 7, 6, 7));
    }
    
    @Test
    public void testCastlingRightsLostMovingRook() {
        Game game = new Game();
        Board board = game.getBoard();
        board.clear();

        King king = new King(4, 7, true);
        Rook rook = new Rook(7, 7, true);
        board.setPieceAt(4, 7, king);
        board.setPieceAt(7, 7, rook);

        // Move Rook then move back
        game.makeMove(7, 7, 7, 6);
        
        // Dummy black move
        board.setPieceAt(0, 1, new Pawn(0, 1, false));
        game.makeMove(0, 1, 0, 2);
        
        game.makeMove(7, 6, 7, 7);

        // Dummy black move
        game.makeMove(0, 2, 0, 3);

        // Try castling
        assertFalse("Castling lost after rook move", game.makeMove(4, 7, 6, 7));
    }
}