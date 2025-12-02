package chess.model;

import java.io.Serializable;

/**
 * egy sakk-lépés adatait tároló osztály
 * rögzíti a lépés kezdő- és végpontját, valamint az esetlegesen leütött bábut ('capturedPiece')
 * jelzi, ha a lépés sakkot ('isCheck') vagy mattot ('isCheckmate') eredményezett
 * ezeket az objektumokat tárolja a 'Game' a lépéstörténetben, és ezek jelennek meg a HistoryPanel-en
 */
public class Move implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private int startX;
    private int startY;
    private int endX;
    private int endY;
    private Piece capturedPiece;
    private boolean isCheck;
    private boolean isCheckmate;

    public Move(int startX, int startY, int endX, int endY, Piece capturedPiece) {
        this.startX = startX;
        this.startY = startY;
        this.endX = endX;
        this.endY = endY;
        this.capturedPiece = capturedPiece;
    }

    public int getStartX() { return startX; }
    public int getStartY() { return startY; }
    public int getEndX() { return endX; }
    public int getEndY() { return endY; }
    public Piece getCapturedPiece() { return capturedPiece; }

    public boolean isCheck() { return isCheck; }
    public void setCheck(boolean check) { isCheck = check; }

    public boolean isCheckmate() { return isCheckmate; }
    public void setCheckmate(boolean checkmate) { isCheckmate = checkmate; }

    @Override
    public String toString() {
        String cols = "abcdefgh";
        return String.format("%s%d -> %s%d", 
            cols.charAt(startX), 8 - startY, 
            cols.charAt(endX), 8 - endY);
    }
}