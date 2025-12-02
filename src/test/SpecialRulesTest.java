package test;

import chess.model.*;
import org.junit.Test;
import static org.junit.Assert.*;

public class SpecialRulesTest {

    @Test
    // ellenőrzi a menet közbeni ütést (en passant) világosra
    public void testEnPassantWhite() {
        Board board = new Board();
        
        // 1. beállítás: világos gyalog a (3, 3)-on, sötét gyalog a (4, 1)-en
        Pawn whitePawn = new Pawn(3, 3, true); // 3. sor (0-tól fentről? nem, a 0 a teteje, 7 az alja)
        // a világos gyalogok a 6. sorról indulnak. felfelé mozogva csökken az y.
        // tehát a 3. sor helyes az "előre lépett 3-at" állapothoz.
        
        // sötét gyalog beállítása a kezdőpozícióba a dupla lépéshez
        Pawn blackPawn = new Pawn(4, 1, false);
        
        board.setPieceAt(3, 3, whitePawn);
        board.setPieceAt(4, 1, blackPawn);
        
        // 2. a sötét gyalog duplát lép (4,1 -> 4,3) a világos gyalog mellé érkezve
        // ezt szimulálnunk kell a Game-en keresztül vagy kézzel beállítani az utolsó lépést
        board.setPieceAt(4, 3, blackPawn);
        board.removePieceAt(4, 1);
        Move lastMove = new Move(4, 1, 4, 3, null);
        board.setLastMove(lastMove);
        
        // 3. a világos gyalognak képesnek kell lennie en passant ütésre a (4, 2)-re
        assertTrue("White should be able to capture en passant",
                   whitePawn.isValidMove(board, 4, 2));
    }

    @Test
    // ellenőrzi a menet közbeni ütést (en passant) sötétre
    public void testEnPassantBlack() {
        Board board = new Board();
        
        // sötét gyalog a (4, 4)-en
        Pawn blackPawn = new Pawn(4, 4, false);
        board.setPieceAt(4, 4, blackPawn);
        
        // a világos gyalog duplát lép (3, 6)-ról (3, 4)-re
        Pawn whitePawn = new Pawn(3, 6, true);
        board.setPieceAt(3, 6, whitePawn);
        
        // világos gyalog mozgatása
        board.setPieceAt(3, 4, whitePawn);
        board.removePieceAt(3, 6);
        Move lastMove = new Move(3, 6, 3, 4, null);
        board.setLastMove(lastMove);
        
        // a sötét gyalognak ütnie kell a (3, 5)-re
        // sötét lefelé mozog (+1 y). átlós ütés (4,4)-ről (3,5)-re.
        assertTrue("Black should be able to capture en passant",
                   blackPawn.isValidMove(board, 3, 5));
    }

    @Test
    // ellenőrzi a lejárt en passant lehetőséget
    public void testEnPassantExpired() {
        Board board = new Board();
        
        Pawn whitePawn = new Pawn(3, 3, true);
        Pawn blackPawn = new Pawn(4, 3, false); // már lépett
        
        board.setPieceAt(3, 3, whitePawn);
        board.setPieceAt(4, 3, blackPawn);
        
        // az utolsó lépés NEM a szomszédos sötét gyalog dupla lépése volt
        // talán valami más lépés volt
        Move lastMove = new Move(0, 0, 0, 1, null);
        board.setLastMove(lastMove);
        
        assertFalse("En Passant should only be valid immediately after double step",
                    whitePawn.isValidMove(board, 4, 2));
    }

    @Test
    // ellenőrzi a g5h5 en passant szituációt
    public void testEnPassantWhiteG5H5() {
        Board board = new Board();
        
        // 1. beállítás: világos gyalog a g5-ön (6, 3)
        // az 5. sor a 3-as indexnek felel meg (mivel 0 a teteje/8. sor, 7 az alja/1. sor)
        // a g a 6-os index
        Pawn whitePawn = new Pawn(6, 3, true);
        board.setPieceAt(6, 3, whitePawn);
        
        // 2. a sötét gyalog éppen duplát lépett h5-re (7, 3)
        // az eredet a h7 (7, 1) volt
        Pawn blackPawn = new Pawn(7, 3, false);
        board.setPieceAt(7, 3, blackPawn);
        
        // az utolsó lépés beállítása a sötét gyalog dupla lépésének reprezentálására
        Move lastMove = new Move(7, 1, 7, 3, null);
        board.setLastMove(lastMove);
        
        // 3. a világos gyalog en passant üt a h6-ra (7, 2)
        // a h6-ra lépés azt jelenti, hogy x=7, y=2 (mivel a világos felfelé mozog, csökkentve az y indexet)
        assertTrue("White pawn at G5 should be able to capture en passant to H6",
                   whitePawn.isValidMove(board, 7, 2));
    }

    @Test
    // ellenőrzi az en passant-t valós játék forgatókönyvben
    public void testEnPassantRealGameScenario() {
        Game game = new Game();
        
        // 1. világos: g2 -> g4 (6,6 -> 6,4)
        assertTrue(game.makeMove(6, 6, 6, 4));
        
        // 2. sötét: a7 -> a6 (0,1 -> 0,2) - várakozó lépés
        assertTrue(game.makeMove(0, 1, 0, 2));
        
        // 3. világos: g4 -> g5 (6,4 -> 6,3)
        assertTrue(game.makeMove(6, 4, 6, 3));
        
        // 4. sötét: h7 -> h5 (7,1 -> 7,3) - dupla lépés
        assertTrue(game.makeMove(7, 1, 7, 3));
        
        // ellenőrzi, hogy az utolsó lépés helyesen van-e rögzítve
        Move last = game.getBoard().getLastMove();
        assertEquals(7, last.getStartX());
        assertEquals(1, last.getStartY());
        assertEquals(7, last.getEndX());
        assertEquals(3, last.getEndY());
        
        // 5. világos en passant-t kísérel meg: g5 -> h6 (6,3 -> 7,2)
        // megjegyzés: a világos FELFELÉ mozog (csökkenő Y). a cél (7, 2).
        assertTrue("En Passant move should be valid", game.makeMove(6, 3, 7, 2));
        
        // ütés ellenőrzése
        assertNull(game.getBoard().getPieceAt(7, 3)); // sötét gyalognak el kell tűnnie
        assertNotNull(game.getBoard().getPieceAt(7, 2)); // világos gyalognak ott kell lennie
    }

    @Test
    // ellenőrzi az en passant feltételeinek részleteit
    public void testEnPassantConditionDetails() {
        Board board = new Board();
        Pawn whitePawn = new Pawn(6, 3, true); // g5
        Pawn blackPawn = new Pawn(7, 3, false); // h5
        
        board.setPieceAt(6, 3, whitePawn);
        board.setPieceAt(7, 3, blackPawn);
        
        Move lastMove = new Move(7, 1, 7, 3, null);
        board.setLastMove(lastMove);
        
        // előfeltételek hibakeresése az isValidMove-hoz
        Piece lastMovedPiece = board.getPieceAt(lastMove.getEndX(), lastMove.getEndY());
        assertNotNull("Last moved piece should be found at dest", lastMovedPiece);
        assertEquals("Last moved piece should be Pawn", "Pawn", lastMovedPiece.getType());
        assertEquals("Double step should be 2", 2, Math.abs(lastMove.getStartY() - lastMove.getEndY()));
        assertEquals("End X should match target file", 7, lastMove.getEndX());
        assertEquals("End Y should match current rank", 3, lastMove.getEndY());
        
        assertTrue("isValidMove should return true", whitePawn.isValidMove(board, 7, 2));
    }

    @Test
    // ellenőrzi az en passant-t a bal szélen
    public void testEnPassantLeftEdgeSequence() {
        Game game = new Game();
        
        // 1. világos a2 -> a4 (0,6 -> 0,4)
        assertTrue("Move 1 White", game.makeMove(0, 6, 0, 4));
        
        // 2. sötét a7 -> a6 (0,1 -> 0,2)
        assertTrue("Move 1 Black", game.makeMove(0, 1, 0, 2));
        
        // 3. világos a4 -> a5 (0,4 -> 0,3)
        assertTrue("Move 2 White", game.makeMove(0, 4, 0, 3));
        
        // 4. sötét b7 -> b5 (1,1 -> 1,3) - dupla lépés az a5 mellett
        assertTrue("Move 2 Black", game.makeMove(1, 1, 1, 3));
        
        // 5. világos en passant-t kísérel meg: a5 -> b6 (0,3 -> 1,2)
        // a cél x=1, y=2
        assertTrue("En Passant a5->b6 should be valid", game.makeMove(0, 3, 1, 2));
        
        // ütés ellenőrzése
        assertNull("Black pawn at b5 should be gone", game.getBoard().getPieceAt(1, 3));
        assertNotNull("White pawn should be at b6", game.getBoard().getPieceAt(1, 2));
    }

    @Test
    // ellenőrzi az en passant-t egy pontos képernyőkép forgatókönyv alapján
    public void testEnPassantExactScreenshotScenario() {
        Game game = new Game();
        
        // 1. világos: g2 -> g4
        assertTrue(game.makeMove(6, 6, 6, 4));
        
        // 1. sötét: g7 -> g6
        assertTrue(game.makeMove(6, 1, 6, 2));
        
        // 2. világos: g4 -> g5
        assertTrue(game.makeMove(6, 4, 6, 3));
        
        // 2. sötét: h7 -> h5
        assertTrue(game.makeMove(7, 1, 7, 3));
        
        // tábla állapotának ellenőrzése
        Board board = game.getBoard();
        // világos gyalog a g5-ön (6, 3)
        Piece whitePawn = board.getPieceAt(6, 3);
        assertNotNull(whitePawn);
        assertEquals("Pawn", whitePawn.getType());
        assertTrue(whitePawn.isWhite());
        
        // sötét gyalog a h5-ön (7, 3)
        Piece blackPawnH5 = board.getPieceAt(7, 3);
        assertNotNull(blackPawnH5);
        assertEquals("Pawn", blackPawnH5.getType());
        assertFalse(blackPawnH5.isWhite());
        
        // sötét gyalog a g6-on (6, 2)
        Piece blackPawnG6 = board.getPieceAt(6, 2);
        assertNotNull(blackPawnG6);
        assertEquals("Pawn", blackPawnG6.getType());
        assertFalse(blackPawnG6.isWhite());
        
        // utolsó lépés ellenőrzése h7 -> h5
        Move lastMove = board.getLastMove();
        assertEquals(7, lastMove.getStartX()); // h
        assertEquals(1, lastMove.getStartY()); // 7
        assertEquals(7, lastMove.getEndX());   // h
        assertEquals(3, lastMove.getEndY());   // 5
        
        // 3. világos en passant-t kísérel meg: g5 -> h6 (6, 3 -> 7, 2)
        assertTrue("En Passant should be valid in screenshot scenario",
                   game.makeMove(6, 3, 7, 2));
    }
}