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
        return attemptMove(startX, startY, endX, endY, true);
    }

    private boolean attemptMove(int startX, int startY, int endX, int endY, boolean commit) {
        Piece piece = board.getPieceAt(startX, startY);
        
        if (piece == null) {
            System.out.println("DEBUG: attemptMove failed - piece is null at " + startX + "," + startY);
            return false;
        }
        if (piece.isWhite() != isWhiteTurn) return false;
        
        // Basic validation (includes geometry and path clear for castling)
        if (!piece.isValidMove(board, endX, endY)) return false;

        boolean isCastling = false;
        Piece rook = null;
        int rookStartX = -1;
        int rookEndX = -1;

        // Castling specific checks
        if (piece instanceof King && Math.abs(startX - endX) == 2) {
            isCastling = true;
            
            // 1. Cannot castle out of check
            if (isInCheck(isWhiteTurn)) return false;
            
            // 2. Cannot pass through check
            int midX = (startX + endX) / 2;
            if (isSquareUnderAttack(midX, startY, isWhiteTurn)) return false;
            
            // 3. Cannot castle into check (checked effectively by final isInCheck, but explicit here)
            if (isSquareUnderAttack(endX, endY, isWhiteTurn)) return false;

            // Identify Rook for move
            rookStartX = (endX > startX) ? 7 : 0;
            rookEndX = (endX > startX) ? endX - 1 : endX + 1;
            rook = board.getPieceAt(rookStartX, startY);
        }

        // Capture state for undo
        Piece captured = board.getPieceAt(endX, endY);
        boolean originalHasMoved = piece.hasMoved();
        boolean rookOriginalHasMoved = (rook != null) ? rook.hasMoved() : false;

        // Check for En Passant Capture
        boolean isEnPassant = false;
        if (piece.getType().equals("Pawn") && captured == null && startX != endX) {
             // It's a diagonal move to an empty square by a pawn -> En Passant
             isEnPassant = true;
             // The captured pawn is at (endX, startY)
             captured = board.removePieceAt(endX, startY);
        }

        // Execute Move tentatively
        board.setPieceAt(endX, endY, piece);
        board.removePieceAt(startX, startY);
        piece.setHasMoved(true);

        if (isCastling) {
            board.setPieceAt(rookEndX, startY, rook);
            board.removePieceAt(rookStartX, startY);
            rook.setHasMoved(true);
        }
        
        // Check if this move leaves the king in check
        if (isInCheck(isWhiteTurn)) {
            // Undo move
            board.setPieceAt(startX, startY, piece);
            if (isEnPassant) {
                board.removePieceAt(endX, endY); // The pawn moved here
                board.setPieceAt(endX, startY, captured); // Put the captured pawn back
            } else {
                board.setPieceAt(endX, endY, captured);
            }
            piece.setHasMoved(originalHasMoved);
            
            if (isCastling) {
                board.setPieceAt(rookStartX, startY, rook);
                board.removePieceAt(rookEndX, startY);
                rook.setHasMoved(rookOriginalHasMoved);
            }
            return false;
        }

        Move move = new Move(startX, startY, endX, endY, captured);
        // this check fixed en passant: if not checked, then uncomitted moves would interfere with the lastMove check of the enpassant validation
        if (commit) {
             board.setLastMove(move);
        }
        
        if (commit) {
            // Check if the move puts the opponent in check
            if (isInCheck(!isWhiteTurn)) {
                move.setCheck(true);
            }
            moveHistory.push(move);
            isWhiteTurn = !isWhiteTurn;
        } else {
            // Undo move if not committing
            board.setPieceAt(startX, startY, piece);
            if (isEnPassant) {
                board.removePieceAt(endX, endY);
                board.setPieceAt(endX, startY, captured);
            } else {
                board.setPieceAt(endX, endY, captured);
            }
            piece.setHasMoved(originalHasMoved);
            
            if (isCastling) {
                board.setPieceAt(rookStartX, startY, rook);
                board.removePieceAt(rookEndX, startY);
                rook.setHasMoved(rookOriginalHasMoved);
            }
        }
        return true;
    }

    public boolean hasLegalMoves(boolean isWhite) {
        for (int startX = 0; startX < 8; startX++) {
            for (int startY = 0; startY < 8; startY++) {
                Piece p = board.getPieceAt(startX, startY);
                if (p != null && p.isWhite() == isWhite) {
                    for (int endX = 0; endX < 8; endX++) {
                        for (int endY = 0; endY < 8; endY++) {
                            // Try all possible moves.
                            // attemptMove handles validation and check constraints
                            // We pass commit=false to just check validity
                            if (attemptMove(startX, startY, endX, endY, false)) {
                                return true;
                            }
                        }
                    }
                }
            }
        }
        return false;
    }

    public boolean isCheckmate() {
        return isInCheck(isWhiteTurn) && !hasLegalMoves(isWhiteTurn);
    }

    public boolean isStalemate() {
        return !isInCheck(isWhiteTurn) && !hasLegalMoves(isWhiteTurn);
    }

    public boolean isInCheck(boolean isWhite) {
        // Find King
        int kingX = -1, kingY = -1;
        for (int i = 0; i < 8; i++) {
            for (int j = 0; j < 8; j++) {
                Piece p = board.getPieceAt(i, j);
                if (p != null && p instanceof King && p.isWhite() == isWhite) {
                    kingX = p.getX();
                    kingY = p.getY();
                    break;
                }
            }
        }

        if (kingX == -1) return false; // Should not happen

        return isSquareUnderAttack(kingX, kingY, isWhite);
    }

    public boolean isSquareUnderAttack(int x, int y, boolean isWhiteTarget) {
        for (int i = 0; i < 8; i++) {
            for (int j = 0; j < 8; j++) {
                Piece p = board.getPieceAt(i, j);
                if (p != null && p.isWhite() != isWhiteTarget) {
                    if (p instanceof Pawn) {
                        // Pawn attacks diagonals
                        int direction = p.isWhite() ? -1 : 1; // White attacks up (-1), Black down (+1)
                        // Attack squares are x +/- 1, y + direction
                        if (p.getY() + direction == y && Math.abs(p.getX() - x) == 1) {
                            return true;
                        }
                    } else {
                        // For other pieces, if they can move to the square, they are attacking it
                        // Note: This assumes isValidMove handles "path clear" logic correctly, which it does.
                        // It also handles "cannot capture own piece", but here we are checking attack on empty square or friendly square (if King moves there)
                        // actually isValidMove returns false if target has friend.
                        // But here we want to know if it attacks the SQUARE.
                        // If the square has a piece of the same color as attacker, isValidMove returns false.
                        // But for isSquareUnderAttack, we want to know if it is threatened.
                        // So we temporarily empty the square if it has a piece? No, that's complex.
                        // Let's look at isCommonValidMove logic.
                        // It blocks friendly fire.
                        // BUT checking if a square is attacked usually implies "can I capture there?"
                        // If the square is empty (e.g. passing square for castling), isValidMove works.
                        // If the square has the King (checking check), King is enemy of attacker, so isValidMove works.
                        // So simply:
                        if (p.isValidMove(board, x, y)) {
                            return true;
                        }
                    }
                }
            }
        }
        return false;
    }
}