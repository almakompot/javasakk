package test;

import chess.model.*;
import org.junit.Test;
import static org.junit.Assert.*;

public class CastlingTest {

    @Test
    // ellenőrzi a világos királyszárny sáncolást
    public void testWhiteKingsideCastling() {
        Game game = new Game();
        Board board = game.getBoard();
        board.clear();

        King king = new King(4, 7, true);
        Rook rook = new Rook(7, 7, true);
        board.setPieceAt(4, 7, king);
        board.setPieceAt(7, 7, rook);

        // sáncolás lépés
        assertTrue("White Kingside castling should be valid", game.makeMove(4, 7, 6, 7));
        
        // pozíciók ellenőrzése
        assertEquals("King should be at G1", king, board.getPieceAt(6, 7));
        assertEquals("Rook should be at F1", rook, board.getPieceAt(5, 7));
    }

    @Test
    // ellenőrzi a világos vezérszárny sáncolást
    public void testWhiteQueensideCastling() {
        Game game = new Game();
        Board board = game.getBoard();
        board.clear();

        King king = new King(4, 7, true);
        Rook rook = new Rook(0, 7, true);
        board.setPieceAt(4, 7, king);
        board.setPieceAt(0, 7, rook);

        // sáncolás lépés
        assertTrue("White Queenside castling should be valid", game.makeMove(4, 7, 2, 7));
        
        // pozíciók ellenőrzése
        assertEquals("King should be at C1", king, board.getPieceAt(2, 7));
        assertEquals("Rook should be at D1", rook, board.getPieceAt(3, 7));
    }

    @Test
    // ellenőrzi a sötét királyszárny sáncolást
    public void testBlackKingsideCastling() {
        Game game = new Game();
        Board board = game.getBoard();
        board.clear();
        
        // kör átadása sötétnek
        game.makeMove(0,0, 0,0); // hamis lépés a kör váltásához
        // a játék világossal kezdődik
        // felülírhatjuk az isWhiteTurn-t reflexióval vagy csak teszünk egy hamis lépést
        // egy hamis világos bábu beállítása és mozgatása
        board.setPieceAt(0, 5, new Pawn(0, 5, true));
        game.makeMove(0, 5, 0, 4);

        King king = new King(4, 0, false);
        Rook rook = new Rook(7, 0, false);
        board.setPieceAt(4, 0, king);
        board.setPieceAt(7, 0, rook);

        // sáncolás lépés
        assertTrue("Black Kingside castling should be valid", game.makeMove(4, 0, 6, 0));
        
        // pozíciók ellenőrzése
        assertEquals("King should be at G8", king, board.getPieceAt(6, 0));
        assertEquals("Rook should be at F8", rook, board.getPieceAt(5, 0));
    }

    @Test
    // ellenőrzi, hogy a sáncolás blokkolva van-e, ha útban van egy bábu
    public void testCastlingBlocked() {
        Game game = new Game();
        Board board = game.getBoard();
        board.clear();

        King king = new King(4, 7, true);
        Rook rook = new Rook(7, 7, true);
        board.setPieceAt(4, 7, king);
        board.setPieceAt(7, 7, rook);
        
        // blokkoló bábu
        board.setPieceAt(5, 7, new Bishop(5, 7, true));

        assertFalse("Castling blocked by piece", game.makeMove(4, 7, 6, 7));
    }

    @Test
    // ellenőrzi, hogy tilos-e sáncolni, ha a király sakkon haladna át
    public void testCastlingThroughCheck() {
        Game game = new Game();
        Board board = game.getBoard();
        board.clear();

        King king = new King(4, 7, true);
        Rook rook = new Rook(7, 7, true);
        board.setPieceAt(4, 7, king);
        board.setPieceAt(7, 7, rook);
        
        // sötét bástya támadja f1-et (ahol a király áthalad)
        board.setPieceAt(5, 0, new Rook(5, 0, false)); // az 5. oszlop az f
        // (0=a, 1=b, 2=c, 3=d, 4=e, 5=f, 6=g, 7=h)
        
        assertFalse("Cannot castle through check", game.makeMove(4, 7, 6, 7));
    }
    
    @Test
    // ellenőrzi, hogy tilos-e sáncolni, ha a király sakkban van
    public void testCastlingOutOfCheck() {
        Game game = new Game();
        Board board = game.getBoard();
        board.clear();

        King king = new King(4, 7, true);
        Rook rook = new Rook(7, 7, true);
        board.setPieceAt(4, 7, king);
        board.setPieceAt(7, 7, rook);
        
        // sötét bástya támadja e1-et (a király jelenlegi helye)
        board.setPieceAt(4, 0, new Rook(4, 0, false));
        
        assertFalse("Cannot castle out of check", game.makeMove(4, 7, 6, 7));
    }
    
    @Test
    // ellenőrzi, hogy tilos-e sáncolni, ha a király sakkba érkezne
    public void testCastlingIntoCheck() {
        Game game = new Game();
        Board board = game.getBoard();
        board.clear();

        King king = new King(4, 7, true);
        Rook rook = new Rook(7, 7, true);
        board.setPieceAt(4, 7, king);
        board.setPieceAt(7, 7, rook);
        
        // sötét bástya támadja g1-et (a király célmezője)
        board.setPieceAt(6, 0, new Rook(6, 0, false));
        
        assertFalse("Cannot castle into check", game.makeMove(4, 7, 6, 7));
    }

    @Test
    // ellenőrzi, hogy elveszik-e a sáncolás joga a király mozgatása után
    public void testCastlingRightsLostMovingKing() {
        Game game = new Game();
        Board board = game.getBoard();
        board.clear();

        King king = new King(4, 7, true);
        Rook rook = new Rook(7, 7, true);
        board.setPieceAt(4, 7, king);
        board.setPieceAt(7, 7, rook);

        // király mozgatása majd visszalépés
        game.makeMove(4, 7, 4, 6);
        
        // hamis sötét lépés
        board.setPieceAt(0, 1, new Pawn(0, 1, false));
        game.makeMove(0, 1, 0, 2);
        
        game.makeMove(4, 6, 4, 7);

        // hamis sötét lépés
        game.makeMove(0, 2, 0, 3);

        // sáncolás megkísérlése
        assertFalse("Castling lost after king move", game.makeMove(4, 7, 6, 7));
    }
    
    @Test
    // ellenőrzi, hogy elveszik-e a sáncolás joga a bástya mozgatása után
    public void testCastlingRightsLostMovingRook() {
        Game game = new Game();
        Board board = game.getBoard();
        board.clear();

        King king = new King(4, 7, true);
        Rook rook = new Rook(7, 7, true);
        board.setPieceAt(4, 7, king);
        board.setPieceAt(7, 7, rook);

        // bástya mozgatása majd visszalépés
        game.makeMove(7, 7, 7, 6);
        
        // hamis sötét lépés
        board.setPieceAt(0, 1, new Pawn(0, 1, false));
        game.makeMove(0, 1, 0, 2);
        
        game.makeMove(7, 6, 7, 7);

        // hamis sötét lépés
        game.makeMove(0, 2, 0, 3);

        // sáncolás megkísérlése
        assertFalse("Castling lost after rook move", game.makeMove(4, 7, 6, 7));
    }
}