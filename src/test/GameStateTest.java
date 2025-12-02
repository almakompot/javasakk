package test;

import chess.model.*;
import org.junit.Test;
import static org.junit.Assert.*;

public class GameStateTest {

    @Test
    // ellenőrzi a sakk felismerését
    public void testCheckDetection() {
        Game game = new Game();
        Board board = game.getBoard();
        board.clear();

        King whiteKing = new King(4, 7, true);
        board.setPieceAt(4, 7, whiteKing);

        // kezdetben nincs sakk
        assertFalse(game.isInCheck(true));

        // támadó bástya hozzáadása
        board.setPieceAt(4, 0, new Rook(4, 0, false));
        assertTrue("King should be in check from Rook", game.isInCheck(true));
    }

    @Test
    // ellenőrzi, hogy a lekötött bábu nem mozoghat, ha ezzel sakkot okozna
    public void testPinnedPieceCannotMove() {
        Game game = new Game();
        Board board = game.getBoard();
        board.clear();

        // lekötés beállítása: bástya (sötét) -> bástya (világos) -> király (világos)
        King whiteKing = new King(4, 7, true);
        Rook whiteRook = new Rook(4, 6, true); // királyt védő
        Rook blackRook = new Rook(4, 0, false); // támadó

        board.setPieceAt(4, 7, whiteKing);
        board.setPieceAt(4, 6, whiteRook);
        board.setPieceAt(4, 0, blackRook);

        // próbáljuk mozgatni a világos bástyát vízszintesen (királyt felfedve)
        assertFalse("Pinned rook cannot move sideways", game.makeMove(4, 6, 5, 6));

        // próbáljuk mozgatni a világos bástyát függőlegesen (védelmet fenntartva)
        assertTrue("Pinned rook can move along attack line", game.makeMove(4, 6, 4, 5));
    }

    @Test
    // ellenőrzi a matt helyzetet
    public void testCheckmate() {
        Game game = new Game();
        Board board = game.getBoard();
        board.clear();

        // bolondmatt minta (egyszerűsítve)
        // király a h1-en, gyalogok által bezárva a g2, h2-n
        // sötét vezér a h4-en? nem, egyszerűbb beállítás.
        // király a 0,0-n. saját bábuk veszik körül. bástya támadja.
        
        King king = new King(0, 0, true);
        board.setPieceAt(0, 0, king);
        
        // menekülő mezők blokkolása
        board.setPieceAt(1, 0, new Pawn(1, 0, true));
        // board.setPieceAt(0, 1, new Pawn(0, 1, true)); // ELTÁVOLÍTVA: ez blokkolta a sakkot!
        board.setPieceAt(1, 1, new Pawn(1, 1, true));
        
        // támadó
        Rook enemy = new Rook(0, 7, false);
        board.setPieceAt(0, 7, enemy); // 0. oszlopot támadja

        assertTrue("Should be Checkmate", game.isCheckmate());
        assertFalse("Should not be Stalemate", game.isStalemate());
    }

    @Test
    // ellenőrzi a patt helyzetet
    public void testStalemate() {
        Game game = new Game();
        Board board = game.getBoard();
        board.clear();

        // király a sarokban, nincs sakkban, de nincs lépése.
        King king = new King(0, 0, true);
        board.setPieceAt(0, 0, king);
        
        // menekülő mezők blokkolása ellenséges bábukkal
        // egyszerűbb: király a h8-on (7,0). ellenséges király az f7-en (5,1)?
        // használjunk bástyákat a bezáráshoz.
        
        // király a 0,0-n
        // ellenséges bástya az 1,7-en (támadja az 1. oszlopot)
        // ellenséges bástya a 7,1-en (támadja az 1. sort)
        // király NINCS sakkban a 0,0-n.
        // király nem léphet a 0,1-re (támadja a 7,1 bástya)
        // király nem léphet az 1,0-ra (támadja az 1,7 bástya)
        // király nem léphet az 1,1-re (mindkettő támadja)
        
        board.setPieceAt(1, 7, new Rook(1, 7, false));
        board.setPieceAt(7, 1, new Rook(7, 1, false));
        
        assertFalse("King not in check", game.isInCheck(true));
        assertFalse("King has no moves", game.hasLegalMoves(true));
        
        assertTrue("Should be Stalemate", game.isStalemate());
        assertFalse("Should not be Checkmate", game.isCheckmate());
    }
    
    @Test
    // ellenőrzi a matt elkerülését ütéssel
    public void testCheckmateAvoidance() {
        Game game = new Game();
        Board board = game.getBoard();
        board.clear();

        // király sakkban, de leütheti a támadót
        King king = new King(0, 0, true);
        board.setPieceAt(0, 0, king);
        
        Rook attacker = new Rook(0, 1, false); // szomszédos sakk
        board.setPieceAt(0, 1, attacker);
        
        assertTrue("In Check", game.isInCheck(true));
        assertFalse("Not Checkmate (can capture)", game.isCheckmate());
        
        // ütés
        assertTrue(game.makeMove(0, 0, 0, 1));
    }
    
    @Test
    // ellenőrzi a matt elkerülését blokkolással
    public void testCheckmateAvoidanceByBlocking() {
        Game game = new Game();
        Board board = game.getBoard();
        board.clear();

        // király sakkban távolról
        King king = new King(0, 0, true);
        board.setPieceAt(0, 0, king);
        
        Rook attacker = new Rook(0, 7, false);
        board.setPieceAt(0, 7, attacker);
        
        // szövetséges bástya blokkolhat a 0,2-n
        Rook ally = new Rook(1, 2, true);
        board.setPieceAt(1, 2, ally);
        
        assertTrue("In Check", game.isInCheck(true));
        assertFalse("Not Checkmate (can block)", game.isCheckmate());
        
        // blokkolás
        assertTrue(game.makeMove(1, 2, 0, 2));
        assertFalse("No longer in Check", game.isInCheck(true));
    }
}