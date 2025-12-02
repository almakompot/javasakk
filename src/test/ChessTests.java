package test;

import chess.model.*;
import org.junit.Test;
import static org.junit.Assert.*;

public class ChessTests {

    // --- tábla tesztek ---

    @Test
    // ellenőrzi a tábla inicializálását
    public void testBoardInitialization() {
        Board board = new Board();
        assertNull(board.getPieceAt(0, 0)); // kezdetben üresnek kell lennie
    }

    @Test
    // ellenőrzi a bábu elhelyezését és lekérdezését
    public void testSetAndGetPiece() {
        Board board = new Board();
        Piece rook = new Rook(0, 0, true);
        board.setPieceAt(0, 0, rook);
        assertEquals(rook, board.getPieceAt(0, 0));
    }

    @Test
    // ellenőrzi a bábu eltávolítását
    public void testRemovePiece() {
        Board board = new Board();
        Piece rook = new Rook(0, 0, true);
        board.setPieceAt(0, 0, rook);
        Piece removed = board.removePieceAt(0, 0);
        assertEquals(rook, removed);
        assertNull(board.getPieceAt(0, 0));
    }

    @Test
    // ellenőrzi, hogy az út tiszta-e két mező között
    public void testPathClear() {
        Board board = new Board();
        // 0,0-tól 0,3-ig. út a 0,1 és 0,2
        assertTrue(board.isPathClear(0, 0, 0, 3));
        
        board.setPieceAt(0, 1, new Pawn(0, 1, true));
        assertFalse(board.isPathClear(0, 0, 0, 3));
    }

    // --- bábu tesztek (gyalog és bástya) ---

    @Test
    // ellenőrzi a gyalog előre mozgását
    public void testPawnMoveForward() {
        Board board = new Board();
        Pawn pawn = new Pawn(0, 6, true); // világos gyalog kezdőpozícióban
        board.setPieceAt(0, 6, pawn);
        
        // 1 lépés előre
        assertTrue(pawn.isValidMove(board, 0, 5));
        
        // 2 lépés előre (induláskor)
        assertTrue(pawn.isValidMove(board, 0, 4));
        
        // oldalra lépés (érvénytelen)
        assertFalse(pawn.isValidMove(board, 1, 6));
    }

    @Test
    // ellenőrzi a gyalog ütését
    public void testPawnCapture() {
        Board board = new Board();
        Pawn whitePawn = new Pawn(0, 6, true);
        Pawn blackPawn = new Pawn(1, 5, false);
        board.setPieceAt(0, 6, whitePawn);
        board.setPieceAt(1, 5, blackPawn);
        
        // átlós ütés
        assertTrue(whitePawn.isValidMove(board, 1, 5));
    }
    
    @Test
    // ellenőrzi a bástya mozgását
    public void testRookMove() {
        Board board = new Board();
        Rook rook = new Rook(4, 4, true);
        board.setPieceAt(4, 4, rook);
        
        // érvényes lépések
        assertTrue(rook.isValidMove(board, 4, 0)); // függőleges
        assertTrue(rook.isValidMove(board, 7, 4)); // vízszintes
        
        // érvénytelen lépés (átlós)
        assertFalse(rook.isValidMove(board, 5, 5));
    }

    // --- játék tesztek ---

    @Test
    // ellenőrzi a körök váltakozását
    public void testGameTurnSwitch() {
        Game game = new Game();
        assertTrue(game.isWhiteTurn());
        
        // világos gyalog lépése
        game.makeMove(0, 6, 0, 5);
        
        assertFalse(game.isWhiteTurn());
    }

    @Test
    // ellenőrzi a lépéselőzmények követését
    public void testMoveHistoryTracking() {
        Game game = new Game();
        game.makeMove(0, 6, 0, 5);
        
        assertEquals(1, game.getMoveHistory().size());
        Move lastMove = game.getMoveHistory().peek();
        assertEquals(0, lastMove.getStartX());
        assertEquals(6, lastMove.getStartY());
    }

    @Test
    // ellenőrzi, hogy nem lehet-e lépni, ha nem a te köröd van
    public void testInvalidTurnMove() {
        Game game = new Game();
        // sötét bábuval próbál lépni először
        boolean success = game.makeMove(0, 1, 0, 2);
        assertFalse(success);
    }
}