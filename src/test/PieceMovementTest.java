package test;

import chess.model.*;
import org.junit.Test;
import static org.junit.Assert.*;

public class PieceMovementTest {

    // --- király tesztek ---
    @Test
    // ellenőrzi a király alapvető mozgását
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

    // --- vezér tesztek ---
    @Test
    // ellenőrzi a vezér mozgását
    public void testQueenMovement() {
        Board board = new Board();
        Queen queen = new Queen(3, 3, true);
        board.setPieceAt(3, 3, queen);

        // átlós
        assertTrue(queen.isValidMove(board, 0, 0));
        assertTrue(queen.isValidMove(board, 6, 6));
        
        // egyenes
        assertTrue(queen.isValidMove(board, 3, 7));
        assertTrue(queen.isValidMove(board, 7, 3));
        
        // érvénytelen
        assertFalse(queen.isValidMove(board, 4, 5)); // huszár lépés
    }

    @Test
    // ellenőrzi, hogy a vezér blokkolva van-e
    public void testQueenBlocked() {
        Board board = new Board();
        Queen queen = new Queen(0, 0, true);
        board.setPieceAt(0, 0, queen);
        board.setPieceAt(0, 2, new Pawn(0, 2, true));

        assertFalse("Queen blocked vertically", queen.isValidMove(board, 0, 3));
        assertTrue("Queen moves up to block", queen.isValidMove(board, 0, 1));
    }

    // --- futó tesztek ---
    @Test
    // ellenőrzi a futó mozgását
    public void testBishopMovement() {
        Board board = new Board();
        Bishop bishop = new Bishop(2, 0, true);
        board.setPieceAt(2, 0, bishop);

        assertTrue(bishop.isValidMove(board, 0, 2));
        assertTrue(bishop.isValidMove(board, 4, 2));
        
        assertFalse("Bishop cannot move straight", bishop.isValidMove(board, 2, 1));
    }

    // --- huszár tesztek ---
    @Test
    // ellenőrzi a huszár mozgását
    public void testKnightMovement() {
        Board board = new Board();
        Knight knight = new Knight(3, 3, true);
        board.setPieceAt(3, 3, knight);

        // minden 8 L-alak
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
    // ellenőrzi a huszár ugrását
    public void testKnightJumping() {
        Board board = new Board();
        Knight knight = new Knight(0, 0, true);
        board.setPieceAt(0, 0, knight);
        
        // körülvéve gyalogokkal
        board.setPieceAt(0, 1, new Pawn(0, 1, true));
        board.setPieceAt(1, 0, new Pawn(1, 0, true));
        board.setPieceAt(1, 1, new Pawn(1, 1, true));
        
        assertTrue("Knight should jump over pieces", knight.isValidMove(board, 1, 2));
    }

    // --- bástya tesztek ---
    @Test
    // ellenőrzi a bástya mozgását
    public void testRookMovement() {
        Board board = new Board();
        Rook rook = new Rook(0, 0, true);
        board.setPieceAt(0, 0, rook);

        assertTrue(rook.isValidMove(board, 0, 7));
        assertTrue(rook.isValidMove(board, 7, 0));
        
        assertFalse("Rook cannot move diagonal", rook.isValidMove(board, 1, 1));
    }

    // --- gyalog tesztek ---
    @Test
    // ellenőrzi a gyalog alapvető mozgását
    public void testPawnBasicMovement() {
        Board board = new Board();
        // világos gyalog az (1, 6)-on, felfelé mozog (1, 5)-re
        Pawn whitePawn = new Pawn(1, 6, true);
        board.setPieceAt(1, 6, whitePawn);

        assertTrue("White Pawn moves forward", whitePawn.isValidMove(board, 1, 5));
        assertTrue("White Pawn moves double forward from start", whitePawn.isValidMove(board, 1, 4));
        assertFalse("White Pawn cannot move backwards", whitePawn.isValidMove(board, 1, 7));
        
        // sötét gyalog az (1, 1)-en, lefelé mozog (1, 2)-re
        Pawn blackPawn = new Pawn(1, 1, false);
        board.setPieceAt(1, 1, blackPawn);
        
        assertTrue("Black Pawn moves forward", blackPawn.isValidMove(board, 1, 2));
        assertTrue("Black Pawn moves double forward from start", blackPawn.isValidMove(board, 1, 3));
        assertFalse("Black Pawn cannot move backwards", blackPawn.isValidMove(board, 1, 0));
    }

    @Test
    // ellenőrzi a gyalog ütését
    public void testPawnCapture() {
        Board board = new Board();
        Pawn whitePawn = new Pawn(4, 4, true);
        board.setPieceAt(4, 4, whitePawn);
        
        // ellenséges bábu átlósan
        board.setPieceAt(3, 3, new Pawn(3, 3, false)); // balra fent a felfelé mozgó világos gyaloghoz képest (-1 y)
        // várj, a világos y-1-gyel mozog. tehát (4,4) -> (3,3) az x-1, y-1. ez balra fel átlós.
        assertTrue("Pawn captures diagonal", whitePawn.isValidMove(board, 3, 3));
        
        // ellenséges bábu egyenesen előtte (blokkol)
        board.setPieceAt(4, 3, new Pawn(4, 3, false));
        assertFalse("Pawn cannot move forward if blocked", whitePawn.isValidMove(board, 4, 3));
        
        // üres átló (nem léphet, kivéve en passant)
        assertFalse("Pawn cannot move diagonal without capture", whitePawn.isValidMove(board, 5, 3));
    }
}