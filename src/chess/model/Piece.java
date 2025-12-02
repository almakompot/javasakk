package chess.model;

import java.io.Serializable;

/**
 * Ez az absztrakt ősosztály reprezentál egy általános sakkfigurát.
 * Tárolja a figura pozícióját (x, y), színét (fehér vagy fekete) és azt, hogy lépett-e már
 * (ami fontos a sáncolásnál és a gyalogoknál). Definiálja az alapvető metódusokat,
 * amelyeket minden figurának implementálnia kell, mint például a 'isValidMove'
 * (lépés érvényességének ellenőrzése) és a 'getType' (típus lekérdezése).
 * Kapcsolódik a 'Board' osztályhoz, mivel a lépések ellenőrzéséhez szüksége van a tábla aktuális állására.
 * Leszármazottai a konkrét figurák: 'King', 'Queen', 'Rook', 'Bishop', 'Knight', 'Pawn'.
 */
public abstract class Piece implements Serializable {
    private static final long serialVersionUID = 1L;

    protected int x;
    protected int y;
    protected boolean isWhite;
    protected boolean hasMoved = false;

    public Piece(int x, int y, boolean isWhite) {
        this.x = x;
        this.y = y;
        this.isWhite = isWhite;
    }

    public boolean hasMoved() { return hasMoved; }
    public void setHasMoved(boolean hasMoved) { this.hasMoved = hasMoved; }

    public int getX() { return x; }
    public int getY() { return y; }
    public boolean isWhite() { return isWhite; }

    public void setPosition(int x, int y) {
        this.x = x;
        this.y = y;
    }

    public abstract boolean isValidMove(Board board, int endX, int endY);
    
    public abstract String getType();
    
    /**
     * segédfüggvény annak ellenőrzésére, hogy ugyanoda lépünk-e vagy saját bábut ütünk-e (minden bábu esetén közös).
     */
    protected boolean isCommonValidMove(Board board, int endX, int endY) {
        if (endX == x && endY == y) return false; // nem léphetünk ugyanarra a mezőre
        if (endX < 0 || endX > 7 || endY < 0 || endY > 7) return false; // pályán kívülre nem léphetünk
        
        Piece destPiece = board.getPieceAt(endX, endY);
        if (destPiece != null && destPiece.isWhite() == this.isWhite) {
            return false; // nem üthetjük a saját bábunkat
        }
        return true;
    }
}