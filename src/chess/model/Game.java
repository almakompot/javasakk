package chess.model;

import java.io.Serializable;
import java.util.Stack;

/**
 * a játék fő logikáját összefogó osztály
 * tárolja a táblát ('Board'), a lépéstörténetet ('moveHistory') meg hogy kinek a köre van ('isWhiteTurn')
 * játékmenet vezérléséért felelős:
 * - tábla init ('resetBoard')
 * - lépésvalidáció és végrehajtása ('makeMove', 'attemptMove')
 * - sakk ('isInCheck'), matt ('isCheckmate'), patt ('isStalemate'), sáncolás, en passant kezelése
 * ez az osztály kb egy hidat képez a (GameController) és az alacsonyabb szintű dolgok (tábla, bábuk) között
 */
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

        // fekete bábuk felhelyezése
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

        // fehér bábuk felhelyezése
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

    /**
     * megkísérel egy lépést végrehajtani a táblán.
     * ellenőrzi a lépés érvényességét, kezeli a sáncolást és az en passant-t.
     * ha a 'commit' igaz, a lépés véglegesítésre kerül, ellenkező esetben visszavonja (validációhoz).
     */
    private boolean attemptMove(int startX, int startY, int endX, int endY, boolean commit) {
        Piece piece = board.getPieceAt(startX, startY);
        
        if (piece == null) {
            System.out.println("DEBUG: attemptMove failed - piece is null at " + startX + "," + startY);
            return false;
        }
        if (piece.isWhite() != isWhiteTurn) return false;
        
        // alapvető ellenőrzés (geometria és tiszta út sáncoláshoz)
        if (!piece.isValidMove(board, endX, endY)) return false;

        boolean isCastling = false;
        Piece rook = null;
        int rookStartX = -1;
        int rookEndX = -1;

        // sáncolás specifikus ellenőrzések
        if (piece instanceof King && Math.abs(startX - endX) == 2) {
            isCastling = true;
            
            // 1. nem lehet sáncolni sakkból
            if (isInCheck(isWhiteTurn)) return false;
            
            // 2. nem lehet átmenni sakkon
            int midX = (startX + endX) / 2;
            if (isSquareUnderAttack(midX, startY, isWhiteTurn)) return false;
            
            // 3. nem lehet sakkba sáncolni (a végső isInCheck is ellenőrzi, de itt explicit)
            if (isSquareUnderAttack(endX, endY, isWhiteTurn)) return false;

            // bástya azonosítása a lépéshez
            rookStartX = (endX > startX) ? 7 : 0;
            rookEndX = (endX > startX) ? endX - 1 : endX + 1;
            rook = board.getPieceAt(rookStartX, startY);
        }

        // állapot mentése visszavonáshoz
        Piece captured = board.getPieceAt(endX, endY);
        boolean originalHasMoved = piece.hasMoved();
        boolean rookOriginalHasMoved = (rook != null) ? rook.hasMoved() : false;

        // en passant ütés ellenőrzése
        boolean isEnPassant = false;
        if (piece.getType().equals("Pawn") && captured == null && startX != endX) {
             // átlós lépés üres mezőre gyaloggal -> en passant
             isEnPassant = true;
             // az ütött gyalog az (endX, startY) pozícióban van
             captured = board.removePieceAt(endX, startY);
        }

        // lépés végrehajtása próbaképpen
        board.setPieceAt(endX, endY, piece);
        board.removePieceAt(startX, startY);
        piece.setHasMoved(true);

        if (isCastling) {
            board.setPieceAt(rookEndX, startY, rook);
            board.removePieceAt(rookStartX, startY);
            rook.setHasMoved(true);
        }
        
        // ellenőrizzük, hogy a lépés után a király sakkban marad-e
        if (isInCheck(isWhiteTurn)) {
            undoMove(startX, startY, endX, endY, piece, captured, isEnPassant, isCastling, rook, rookStartX, rookEndX, originalHasMoved, rookOriginalHasMoved);
            return false;
        }

        Move move = new Move(startX, startY, endX, endY, captured);
        // ez az ellenőrzés javította az en passant-t: ha nincs ellenőrizve, akkor a nem véglegesített lépések bezavarnának az en passant validáció utolsó lépésének ellenőrzésébe
        if (commit) {
             board.setLastMove(move);
        }
        
        if (commit) {
            // ellenőrizzük, hogy a lépés sakkot ad-e az ellenfélnek
            if (isInCheck(!isWhiteTurn)) {
                move.setCheck(true);
            }
            moveHistory.push(move);
            isWhiteTurn = !isWhiteTurn;
        } else {
            undoMove(startX, startY, endX, endY, piece, captured, isEnPassant, isCastling, rook, rookStartX, rookEndX, originalHasMoved, rookOriginalHasMoved);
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
                            // összes lehetséges lépés kipróbálása.
                            // az attemptMove kezeli a validációt és a sakk szabályokat
                            // commit=false paraméterrel hívjuk meg, hogy csak az érvényességet ellenőrizzük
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
        // király megkeresése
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
    private void undoMove(int startX, int startY, int endX, int endY, Piece piece, Piece captured,
                          boolean isEnPassant, boolean isCastling, Piece rook,
                          int rookStartX, int rookEndX,
                          boolean originalHasMoved, boolean rookOriginalHasMoved) {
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
}