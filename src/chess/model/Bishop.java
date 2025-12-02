package chess.model;

/**
 * a futó (Bishop) osztálya
 * a 'Piece' osztályból származik
 * átlósan léphet bármennyit 
 * használja a 'Board' osztály 'isPathClear' metódusát
 */
public class Bishop extends Piece {
    private static final long serialVersionUID = 1L;

    public Bishop(int x, int y, boolean isWhite) {
        super(x, y, isWhite);
    }

    @Override
    public boolean isValidMove(Board board, int endX, int endY) {
        if (!isCommonValidMove(board, endX, endY)) return false;

        int dx = Math.abs(x - endX);
        int dy = Math.abs(y - endY);

        // átlósan kell mozognia
        if (dx != dy) return false;

        return board.isPathClear(x, y, endX, endY);
    }

    @Override
    public String getType() {
        return "Bishop";
    }
}