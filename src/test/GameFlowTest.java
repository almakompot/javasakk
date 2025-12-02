package test;

import chess.model.*;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Stack;

public class GameFlowTest {

    @Test
    // ellenőrzi a játék kezdeti állapotát
    public void testInitialGameState() {
        Game game = new Game();
        assertTrue("White should start first", game.isWhiteTurn());
        assertEquals("History should be empty", 0, game.getMoveHistory().size());
        assertNotNull("Board should be initialized", game.getBoard());
    }

    @Test
    // ellenőrzi a körök váltakozását
    public void testTurnAlternation() {
        Game game = new Game();
        
        // világos gyalog lépése (0,6) -> (0,5)
        assertTrue(game.makeMove(0, 6, 0, 5));
        assertFalse("Should be Black's turn", game.isWhiteTurn());
        
        // sötét gyalog lépése (0,1) -> (0,2)
        assertTrue(game.makeMove(0, 1, 0, 2));
        assertTrue("Should be White's turn", game.isWhiteTurn());
    }

    @Test
    // ellenőrzi az érvénytelen lépéseket (nem a te köröd van)
    public void testInvalidTurnMove() {
        Game game = new Game();
        // sötét bábuval próbál lépni világos körében
        assertFalse("Black cannot move on White's turn", game.makeMove(0, 1, 0, 2));
        assertTrue("Turn should remain White", game.isWhiteTurn());
    }

    @Test
    // ellenőrzi a lépéselőzményeket
    public void testMoveHistory() {
        Game game = new Game();
        game.makeMove(0, 6, 0, 5);
        
        Stack<Move> history = game.getMoveHistory();
        assertEquals("History size 1", 1, history.size());
        
        Move move = history.peek();
        assertEquals(0, move.getStartX());
        assertEquals(6, move.getStartY());
        assertEquals(0, move.getEndX());
        assertEquals(5, move.getEndY());
        assertNull("No capture", move.getCapturedPiece());
    }
    
    @Test
    // ellenőrzi a tábla alaphelyzetbe állítását
    public void testBoardReset() {
        Game game = new Game();
        game.makeMove(0, 6, 0, 5); // lépés végrehajtása
        game.resetBoard();
        
        assertTrue("Turn reset to White", game.isWhiteTurn());
        assertEquals("History cleared", 0, game.getMoveHistory().size());
        
        Board board = game.getBoard();
        Piece p = board.getPieceAt(0, 6);
        assertNotNull("Pawn reset to start", p);
        assertTrue(p instanceof Pawn);
        assertTrue(p.isWhite());
    }
    
    @Test
    // ellenőrzi az ütés logikáját
    public void testCaptureLogic() {
        Game game = new Game();
        Board board = game.getBoard();
        
        // manuális ütés szituáció beállítása a teszteléshez
        // felülírjuk a standard tábla beállítást ehhez a teszthez
        // mivel a Game konstruktora újrainicializálja a táblát, utána módosíthatjuk
        
        board.clear();
        Pawn whitePawn = new Pawn(4, 4, true);
        Pawn blackPawn = new Pawn(3, 3, false);
        board.setPieceAt(4, 4, whitePawn);
        board.setPieceAt(3, 3, blackPawn);
        
        // kényszerített körök ha szükséges, de alapértelmezett a világos
        assertTrue(game.makeMove(4, 4, 3, 3));
        
        Stack<Move> history = game.getMoveHistory();
        Move move = history.peek();
        assertNotNull("Captured piece recorded", move.getCapturedPiece());
        assertEquals("Captured correct piece", blackPawn, move.getCapturedPiece());
        
        assertNull("Captured piece removed from board", board.getPieceAt(4, 4)); // régi hely üres
        assertEquals("Capturing piece moved", whitePawn, board.getPieceAt(3, 3));
    }
}