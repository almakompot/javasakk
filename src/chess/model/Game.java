package chess.model;

import java.io.Serializable;
import java.util.Stack;

public class Game implements Serializable {
    private static final long serialVersionUID = 1L;

    private Board board;
    private boolean isWhiteTurn;
    private Stack<Move> moveHistory;

    public Game() {
        board = new Board();
        moveHistory = new Stack<>();
        isWhiteTurn = true;
        resetBoard();
    }

    public void resetBoard() {
        board.clear();
        isWhiteTurn = true;
        moveHistory.clear();

        // Setup Black Pieces
        board.setPieceAt(0, 0, new Rook(0, 0, false));
        board.setPieceAt(1, 0, new Knight(1, 0, false));
        board.setPieceAt(2, 0, new Bishop(2, 0, false));
        board.setPieceAt(3, 0, new Queen(3, 0, false));
        board.setPieceAt(4, 0, new King(4, 0, false));
        board.setPieceAt(5, 0, new Bishop(5, 0, false));
        board.setPieceAt(6, 0, new Knight(6, 0, false));
        board.setPieceAt(7, 0, new Rook(7, 0, false));
        for (int i = 0; i < 8; i++) {
            board.setPieceAt(i, 1, new Pawn(i, 1, false));
        }

        // Setup White Pieces
        board.setPieceAt(0, 7, new Rook(0, 7, true));
        board.setPieceAt(1, 7, new Knight(1, 7, true));
        board.setPieceAt(2, 7, new Bishop(2, 7, true));
        board.setPieceAt(3, 7, new Queen(3, 7, true));
        board.setPieceAt(4, 7, new King(4, 7, true));
        board.setPieceAt(5, 7, new Bishop(5, 7, true));
        board.setPieceAt(6, 7, new Knight(6, 7, true));
        board.setPieceAt(7, 7, new Rook(7, 7, true));
        for (int i = 0; i < 8; i++) {
            board.setPieceAt(i, 6, new Pawn(i, 6, true));
        }
    }

    public Board getBoard() {
        return board;
    }

    public boolean isWhiteTurn() {
        return isWhiteTurn;
    }
    
    public Stack<Move> getMoveHistory() {
        return moveHistory;
    }

    public boolean makeMove(int startX, int startY, int endX, int endY) {
        Piece piece = board.getPieceAt(startX, startY);
        
        if (piece == null) return false;
        if (piece.isWhite() != isWhiteTurn) return false;
        if (!piece.isValidMove(board, endX, endY)) return false;

        // Execute Move
        Piece captured = board.getPieceAt(endX, endY);
        
        // Check for En Passant Capture
        if (piece.getType().equals("Pawn") && captured == null && startX != endX) {
             // It's a diagonal move to an empty square by a pawn -> En Passant
             // The captured pawn is at (endX, startY)
             captured = board.removePieceAt(endX, startY);
        }

        board.setPieceAt(endX, endY, piece);
        board.removePieceAt(startX, startY);
        
        Move move = new Move(startX, startY, endX, endY, captured);
        moveHistory.push(move);
        board.setLastMove(move);
        
        isWhiteTurn = !isWhiteTurn;
        return true;
    }
}